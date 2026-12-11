package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.*;
import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import com.smartstreamlabs.deepfreeze.forge.ForgeBlocks;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import com.smartstreamlabs.deepfreeze.phase4.*;
import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import java.nio.file.*;
import java.util.*;

/** Private file-triggered observer only. Never packaged in the distributed mod.
 * It never disconnects, stops the client or changes a world on disk. */
public final class PortClientQa {
 private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
 private static boolean disabled,audited;private static int warmup,delay;
 private static JsonObject job;
 private static final ArrayList<Double> frames=new ArrayList<>();
 private static long lastFrame,end;
 public static void tick(){
  if(disabled)return;Minecraft mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.getConnection()==null)return;
  try{
   if(!audited&&++warmup>100){audited=true;write(Path.of("port-client-audit.json"),audit(mc));}
   Path request=Path.of("port-client.request.json");
   if(job==null&&Files.isRegularFile(request)){job=JsonParser.parseString(Files.readString(request)).getAsJsonObject();Files.delete(request);delay=10;
    String action=job.get("action").getAsString();
    if(action.equals("inventory"))mc.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player,mc.level.enabledFeatures(),true));
    if(action.equals("spawn_eggs")){
     var screen=new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player,mc.level.enabledFeatures(),true);mc.setScreen(screen);
     var select=Arrays.stream(screen.getClass().getDeclaredMethods()).filter(m->m.getReturnType()==void.class&&Arrays.equals(m.getParameterTypes(),new Class<?>[]{CreativeModeTab.class})).findFirst().orElseThrow();
     select.setAccessible(true);select.invoke(screen,BuiltInRegistries.CREATIVE_MODE_TAB.get(CreativeModeTabs.SPAWN_EGGS));
    }
    if(action.equals("close_screen"))mc.setScreen(null);
    if(action.equals("throw")){ItemStack ball=new ItemStack(GameplayContent.ICE_BALL.get(),16);mc.player.getInventory().selected=0;mc.player.getInventory().setItem(0,ball);mc.gameMode.handleCreativeModeItemAdd(ball,36);mc.gameMode.useItem(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND);mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);}
    if(action.equals("menu")){BlockPos pos=new BlockPos(job.get("x").getAsInt(),job.get("y").getAsInt(),job.get("z").getAsInt());mc.gameMode.useItemOn(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),Direction.UP,pos,false));}
    if(action.equals("frames")){frames.clear();lastFrame=0;end=System.nanoTime()+job.get("seconds").getAsLong()*1_000_000_000L;}
   }
   if(job==null||--delay>0||job.get("action").getAsString().equals("frames")&&System.nanoTime()<end)return;
   JsonObject result=snapshot(mc);result.addProperty("id",job.get("id").getAsString());
   if(job.get("action").getAsString().equals("frames")){var sorted=new ArrayList<>(frames);Collections.sort(sorted);result.addProperty("frames",frames.size());if(!frames.isEmpty()){result.addProperty("mean_ms",frames.stream().mapToDouble(Double::doubleValue).average().orElseThrow());result.addProperty("p95_ms",sorted.get(Math.min(sorted.size()-1,(int)(sorted.size()*.95))));result.addProperty("fps",1000/frames.stream().mapToDouble(Double::doubleValue).average().orElseThrow());}}
   if(job.has("screenshot")){try(var image=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(Path.of(job.get("screenshot").getAsString()));}}
   write(Path.of("port-client-results",job.get("id").getAsString()+".json"),result);
   if(job.get("action").getAsString().equals("stop"))disabled=true;job=null;
  }catch(Throwable failure){try{JsonObject result=new JsonObject();result.addProperty("error",failure.toString());write(Path.of("port-client-error.json"),result);}catch(Exception ignored){}failure.printStackTrace();job=null;}
 }
 public static void frame(){if(disabled||job==null||!job.get("action").getAsString().equals("frames"))return;long now=System.nanoTime();if(lastFrame!=0)frames.add((now-lastFrame)/1e6);lastFrame=now;}
 private static void write(Path file,JsonObject result)throws java.io.IOException{if(file.getParent()!=null)Files.createDirectories(file.getParent());Files.writeString(file,JSON.toJson(result));}
 private static void require(boolean value,String label){if(!value)throw new AssertionError(label);}
 private static net.minecraft.client.color.item.ItemColors itemColors(Minecraft mc){
  try{for(var field:Minecraft.class.getDeclaredFields())if(field.getType()==net.minecraft.client.color.item.ItemColors.class){field.setAccessible(true);return (net.minecraft.client.color.item.ItemColors)field.get(mc);}}
  catch(IllegalAccessException failure){throw new IllegalStateException(failure);}throw new IllegalStateException("native ItemColors field absent");
 }
 private static JsonObject audit(Minecraft mc){
  int states=0,quads=0,items=0,sounds=0,itemQuads=0,tintedItemQuads=0,spawnEggQuads=0;var ids=new HashSet<String>();var colors=itemColors(mc);
  for(var row:NamespaceIds.ENTRIES){String registry=row.registry().toString();
   if(registry.equals("minecraft:block"))for(var state:BuiltInRegistries.BLOCK.get(row.newId()).getStateDefinition().getPossibleStates()){
    BakedModel model=mc.getBlockRenderer().getBlockModel(state);require(model!=mc.getModelManager().getMissingModel(),"missing state model "+state);
    for(int face=-1;face<6;face++)for(BakedQuad quad:model.getQuads(state,face<0?null:Direction.values()[face],RandomSource.create(0))){require(!quad.getSprite().contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation()),"missing sprite "+state);quads++;}states++;
   }
   if(registry.equals("minecraft:item")&&ids.add(row.newId().toString())){var stack=new ItemStack(BuiltInRegistries.ITEM.get(row.newId()));var itemModel=mc.getItemRenderer().getModel(stack,mc.level,mc.player,0);require(itemModel!=mc.getModelManager().getMissingModel(),"missing item "+row.newId());require(stack.getTooltipLines(Item.TooltipContext.of(mc.level),mc.player,TooltipFlag.Default.ADVANCED).stream().anyMatch(line->line.getString().contains(row.newId().toString())),"missing advanced registry tooltip "+row.newId());
    for(int face=-1;face<6;face++)for(BakedQuad quad:itemModel.getQuads(null,face<0?null:Direction.values()[face],RandomSource.create(0))){itemQuads++;require(!quad.getSprite().contents().name().equals(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation()),"missing item sprite "+row.newId());if(quad.isTinted()){int color=colors.getColor(stack,quad.getTintIndex());require((color>>>24)!=0,"invisible item tint "+row.newId()+" layer "+quad.getTintIndex());tintedItemQuads++;}if(stack.is(GameplayContent.FROSTBITE_EGG.get())||stack.is(Phase4Content.SULFUR_EGG.get()))spawnEggQuads++;}
    if(stack.is(GameplayContent.FROSTBITE_EGG.get())||stack.is(Phase4Content.SULFUR_EGG.get()))require(colors.getColor(stack,0)==0xFFFFFFFF,"spawn egg must preserve original pixels with opaque white tint "+row.newId());items++;}
   if(registry.equals("minecraft:sound_event")){require(mc.getSoundManager().getSoundEvent(row.newId())!=null,"missing sound "+row.newId());sounds++;}
  }
  var baby=GameplayContent.FROSTBITE.get().create(mc.level);baby.setBaby(true);var model=new com.smartstreamlabs.deepfreeze.client.FrostbiteModel(mc.getEntityModels().bakeLayer(com.smartstreamlabs.deepfreeze.client.FrostbiteRenderer.BABY));
  for(int frame=0;frame<20;frame++){model.prepareMobModel(baby,frame,.7F,0);model.setupAnim(baby,frame,.7F,frame,20,10);require(Math.abs(model.head.y-15.25F)<.001&&Math.abs(model.body.y-17.5F)<.001&&Math.abs(model.rightArm.y-15.5F)<.001&&Math.abs(model.rightLeg.y-20)<.001,"baby walking pivot "+frame);}
  for(var def:DecorativeBlocks.ALL){String key="block.minecraft."+def.id();require(!Component.translatable(key).getString().equals(key),"missing translation "+key);}
  require(spawnEggQuads>0&&tintedItemQuads>0,"actual tinted spawn-egg item geometry inspected");
  JsonObject result=snapshot(mc);result.addProperty("status","PASS");result.addProperty("block_states",states);result.addProperty("quads",quads);result.addProperty("items_and_advanced_tooltips",items);result.addProperty("item_quads",itemQuads);result.addProperty("tinted_item_quads_with_nonzero_alpha",tintedItemQuads);result.addProperty("spawn_egg_quads",spawnEggQuads);result.addProperty("spawn_egg_argb","FFFFFFFF");result.addProperty("sounds",sounds);result.addProperty("baby_animation_frames",20);return result;
 }
 private static JsonObject snapshot(Minecraft mc){JsonObject out=new JsonObject();out.addProperty("connected",mc.getConnection().getConnection().isConnected());out.addProperty("screen",mc.screen==null?"none":mc.screen.getClass().getName());out.addProperty("menu",mc.player.containerMenu.getClass().getName());out.addProperty("fps",mc.getFps());out.addProperty("used_heap_bytes",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());out.addProperty("biome",mc.level.getBiome(mc.player.blockPosition()).unwrapKey().orElseThrow().location().toString());JsonArray entities=new JsonArray();for(Entity e:mc.level.entitiesForRendering())if(e instanceof Frostbite||e instanceof SulfurCube||e instanceof IceBall||e instanceof LivingEntity living&&living.hasEffect(GameplayContent.FREEZING.holder())){JsonObject row=new JsonObject();row.addProperty("id",e.getId());row.addProperty("type",BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString());row.addProperty("width",e.getBbWidth());row.addProperty("height",e.getBbHeight());if(e instanceof LivingEntity l){row.addProperty("baby",l.isBaby());row.addProperty("frozen_ticks",l.getTicksFrozen());row.addProperty("freezing",l.hasEffect(GameplayContent.FREEZING.holder()));}if(e instanceof SulfurCube c)row.addProperty("absorbed",c.absorbed().toString());entities.add(row);}out.add("entities",entities);return out;}
 private PortClientQa(){}
}
