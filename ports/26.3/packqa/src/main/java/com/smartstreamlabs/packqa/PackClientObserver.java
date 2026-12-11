package com.smartstreamlabs.packqa;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.core.Direction;

/** Private instrumentation shared by unchanged pack baseline and modded client.
 * No dependency on Deep Freeze classes, no content registrations, no exit calls. */
public final class PackClientObserver {
 private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
 private static boolean expected,audited,disabled;private static int ticks,delay;private static long end;
 private static JsonObject job;private static final List<Integer> fps=new ArrayList<>();
 private static java.util.concurrent.CompletableFuture<JsonObject> serverJob;
 public static void initialize(boolean deepFreeze){expected=deepFreeze;}
 public static void tick(){
  if(disabled||++ticks%20!=0)return;var mc=Minecraft.getInstance();
  try{
   if(ticks==100)write("packqa-ready.json",snapshot(mc));
   if(mc.level!=null&&mc.player!=null&&ticks>160&&!audited){audited=true;write("packqa-model-audit.json",audit(mc));}
   if(job==null&&Files.isRegularFile(Path.of("packqa.request.json"))){job=JsonParser.parseString(Files.readString(Path.of("packqa.request.json"))).getAsJsonObject();Files.delete(Path.of("packqa.request.json"));delay=2;
    String action=job.get("action").getAsString();
    if(action.equals("inventory")){var screen=new CreativeModeInventoryScreen(mc.player,mc.level.enabledFeatures(),true);mc.gui.setScreen(screen);
     if(job.has("tab")){var tab=BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.withDefaultNamespace(job.get("tab").getAsString()));var select=Arrays.stream(screen.getClass().getDeclaredMethods()).filter(m->m.getReturnType()==void.class&&Arrays.equals(m.getParameterTypes(),new Class<?>[]{CreativeModeTab.class})).findFirst().orElseThrow();select.setAccessible(true);select.invoke(screen,tab);}}
    if(action.equals("close_screen"))mc.gui.setScreen(null);
    if(action.equals("commands")){
     var server=mc.getSingleplayerServer();check(server!=null,"commands require disposable integrated test world");
     var commands=job.getAsJsonArray("commands").deepCopy();
     serverJob=server.submit(()->{var result=new JsonObject();var rows=new JsonArray();
      for(var entry:commands){String command=entry.getAsString();var row=new JsonObject();row.addProperty("command",command);var messages=new JsonArray();
       var source=server.createCommandSourceStack().withSource(new net.minecraft.commands.CommandSource(){public void sendSystemMessage(net.minecraft.network.chat.Component text){messages.add(text.getString());}public boolean acceptsSuccess(){return true;}public boolean acceptsFailure(){return true;}public boolean shouldInformAdmins(){return false;}}).withCallback((success,value)->{row.addProperty("success",success);row.addProperty("result",value);});
       server.getCommands().performPrefixedCommand(source,command);row.add("messages",messages);rows.add(row);
      }result.add("commands",rows);result.addProperty("average_mspt",server.getAverageTickTimeNanos()/1_000_000.0);return result;});
    }
    if(action.equals("use_item")||action.equals("consume")){mc.player.getInventory().setSelectedSlot(0);if(action.equals("consume")){mc.options.keyUse.setDown(true);delay=3;}mc.gameMode.useItem(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND);mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.component.SwingAnimation.DEFAULT,false);}
    if(action.equals("use_block")){var pos=new net.minecraft.core.BlockPos(job.get("x").getAsInt(),job.get("y").getAsInt(),job.get("z").getAsInt());mc.gameMode.useItemOn(mc.player,net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),Direction.UP,pos,false));}
    if(action.equals("reconnect")){String host=job.get("host").getAsString();check(host.matches("127\\.0\\.0\\.1:26[234]\\d{2}"),"only private loopback QA servers");net.minecraft.client.gui.screens.ConnectScreen.startConnecting(new net.minecraft.client.gui.screens.TitleScreen(),mc,net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(host),new net.minecraft.client.multiplayer.ServerData("Private pack QA",host,net.minecraft.client.multiplayer.ServerData.Type.OTHER),false,null);}
    if(action.equals("performance")){fps.clear();end=System.nanoTime()+job.get("seconds").getAsLong()*1_000_000_000L;}
   }
   if(job==null||--delay>0)return;
   if(serverJob!=null&&!serverJob.isDone())return;
   if(job.get("action").getAsString().equals("performance")){fps.add(mc.getFps());if(System.nanoTime()<end)return;}
   if(job.get("action").getAsString().equals("consume"))mc.options.keyUse.setDown(false);
   JsonObject result=job.get("action").getAsString().equals("audit")?audit(mc):snapshot(mc);result.addProperty("id",job.get("id").getAsString());
   if(serverJob!=null){result.add("server",serverJob.join());serverJob=null;}
   if(job.get("action").getAsString().equals("performance")){JsonArray samples=new JsonArray();fps.forEach(samples::add);result.add("one_second_fps_samples",samples);result.addProperty("average_reported_fps",fps.stream().mapToInt(Integer::intValue).average().orElse(0));}
   if(job.has("screenshot")){var screenshot=Path.of(job.get("screenshot").getAsString());net.minecraft.client.Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(),image->{try(image){image.writeToFile(screenshot);}catch(Exception failure){throw new java.io.UncheckedIOException(new java.io.IOException("QA screenshot failed",failure));}});}
   write("packqa-results/"+job.get("id").getAsString()+".json",result);
   if(job.get("action").getAsString().equals("stop"))disabled=true;job=null;
  }catch(Throwable failure){if(job!=null&&job.get("action").getAsString().equals("consume"))mc.options.keyUse.setDown(false);try{var o=new JsonObject();o.addProperty("error",failure.toString());write("packqa-error.json",o);}catch(Exception ignored){}failure.printStackTrace();job=null;}
 }
 private static JsonObject snapshot(Minecraft mc){var o=new JsonObject();o.addProperty("minecraft",net.minecraft.SharedConstants.getCurrentVersion().name());o.addProperty("deepfreeze_expected",expected);o.addProperty("screen",mc.gui.screen()==null?"none":mc.gui.screen().getClass().getName());o.addProperty("fps",mc.getFps());o.addProperty("heap_used_bytes",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());o.addProperty("heap_committed_bytes",Runtime.getRuntime().totalMemory());o.addProperty("connected",mc.getConnection()!=null&&mc.getConnection().getConnection().isConnected());if(mc.level!=null&&mc.player!=null){o.addProperty("biome",mc.level.getBiome(mc.player.blockPosition()).unwrapKey().orElseThrow().identifier().toString());o.addProperty("position",mc.player.position().toString());o.addProperty("block_light_at_eyes",mc.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,mc.player.blockPosition().above()));o.addProperty("sky_light_at_eyes",mc.level.getBrightness(net.minecraft.world.level.LightLayer.SKY,mc.player.blockPosition().above()));o.addProperty("held_item",BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString());o.addProperty("frozen_ticks",mc.player.getTicksFrozen());var effect=BuiltInRegistries.MOB_EFFECT.get(net.minecraft.resources.ResourceKey.create(Registries.MOB_EFFECT,Identifier.withDefaultNamespace("freezing")));o.addProperty("freezing_effect",effect.isPresent()&&mc.player.hasEffect(effect.get()));if(mc.player.containerMenu!=mc.player.inventoryMenu&&!(mc.gui.screen() instanceof CreativeModeInventoryScreen))try{o.addProperty("menu_type",BuiltInRegistries.MENU.getKey(mc.player.containerMenu.getType()).toString());}catch(UnsupportedOperationException ignored){}}
 return o;}
 private static JsonObject audit(Minecraft mc)throws Exception{
  var o=snapshot(mc);if(!expected){o.addProperty("status","BASELINE_NO_DEEPFREEZE");return o;}
  JsonArray rows;try(var stream=PackClientObserver.class.getResourceAsStream("/packqa-targets.json")){rows=JsonParser.parseString(new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();}
  Set<String> seen=new HashSet<>();int items=0,states=0,quads=0,tints=0,sounds=0;
  for(var entry:rows){var row=entry.getAsJsonObject();String registry=row.get("registry").getAsString(),key=row.get("new").getAsString();if(!seen.add(registry+key))continue;var id=Identifier.parse(key);
   if(registry.equals("minecraft:block")){
    var block=BuiltInRegistries.BLOCK.getOptional(id).orElseThrow();var modelSet=mc.getModelManager().getBlockStateModelSet();
    for(var state:block.getStateDefinition().getPossibleStates()){
     var model=modelSet.get(state);check(model!=modelSet.missingModel(),"missing block model "+state);
     var parts=new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();model.collectParts(RandomSource.create(0),parts);
     for(var part:parts)for(int face=-1;face<6;face++)for(var quad:part.getQuads(face<0?null:Direction.values()[face])){check(!quad.materialInfo().sprite().contents().name().getPath().equals("missingno"),"missing block sprite "+state);quads++;}
     states++;
    }
   }
   if(registry.equals("minecraft:item")){
    var stack=new ItemStack(BuiltInRegistries.ITEM.getOptional(id).orElseThrow());var state=new net.minecraft.client.renderer.item.ItemStackRenderState();
    mc.getItemModelResolver().updateForTopItem(state,stack,ItemDisplayContext.GUI,mc.level,mc.player,0);check(!state.isEmpty(),"empty item model "+id);
    var countField=state.getClass().getDeclaredField("activeLayerCount");countField.setAccessible(true);var layerField=state.getClass().getDeclaredField("layers");layerField.setAccessible(true);
    var layers=(net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState[])layerField.get(state);
    for(int layer=0;layer<countField.getInt(state);layer++){
     for(var quad:quads(layers[layer])){
      var info=quad.materialInfo();check(!info.sprite().contents().name().getPath().equals("missingno"),"missing item sprite "+id);
      if(info.isTinted()){int index=info.tintIndex();var colors=layers[layer].tintLayers();check(((index>=0&&index<colors.size()?colors.getInt(index):-1)>>>24)!=0,"transparent item tint "+id);tints++;}
     }
    }
    items++;
   }
   if(registry.equals("minecraft:sound_event")){check(mc.getSoundManager().getSoundEvent(id)!=null,"missing sound "+id);sounds++;}
  }
  var canonical=mc.getResourceManager().getResource(Identifier.withDefaultNamespace("textures/item/music_disc_flurry.png")).orElseThrow();
  var original=mc.getResourceManager().getResource(Identifier.fromNamespaceAndPath("deepfreeze_backport","textures/item/music_disc_flurry.png")).orElseThrow();
  try(var a=canonical.open();var b=original.open()){check(Arrays.equals(a.readAllBytes(),b.readAllBytes()),"Flurry canonical alias changed verified texture bytes");}
  var aliasModel=mc.getResourceManager().getResource(Identifier.withDefaultNamespace("models/item/music_disc_flurry.json")).orElseThrow();
  try(var stream=aliasModel.open()){var model=JsonParser.parseString(new String(stream.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();check(model.getAsJsonObject("textures").get("layer0").getAsString().equals("deepfreeze_backport:item/music_disc_flurry"),"Flurry direct binding must retain the verified inherited texture");}
  o.addProperty("flurry_inherited_texture_binding_preserved",true);
  o.addProperty("flurry_canonical_texture_bytes_identical",true);o.addProperty("status","PASS");o.addProperty("items",items);o.addProperty("block_states",states);o.addProperty("block_quads",quads);o.addProperty("opaque_tinted_item_quads",tints);o.addProperty("sound_events",sounds);return o;
 }
 private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
 private static void write(String name,JsonObject value)throws Exception{var p=Path.of(name);if(p.getParent()!=null)Files.createDirectories(p.getParent());Files.writeString(p,JSON.toJson(value));}
 private static java.util.List<net.minecraft.client.resources.model.geometry.BakedQuad> quads(net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState layer)throws ReflectiveOperationException{var field=layer.getClass().getDeclaredField("quads");field.setAccessible(true);return ((net.minecraft.client.resources.model.geometry.ItemQuads)field.get(layer)).all();}

}
