package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.*;
import com.smartstreamlabs.deepfreeze.phase4.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;

/** File-triggered real loopback interactions/observations, excluded from production. */
@Mod.EventBusSubscriber(modid="deepfreeze_backport_qa",value=Dist.CLIENT)
public final class Phase4ClientChecks {
    private static JsonObject job;private static int delay;
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(!Boolean.getBoolean("deepfreeze.qa")||e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        try{
            Path request=Path.of("qa-phase4.request.json");
            if(job==null){if(!Files.exists(request))return;job=JsonParser.parseString(Files.readString(request)).getAsJsonObject();Files.delete(request);String action=job.get("action").getAsString();
                if(action.equals("openChest")){var a=job.getAsJsonArray("pos");BlockPos pos=new BlockPos(a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt());mc.options.hideGui=false;mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.SOUTH,pos,false));}
                else if(action.equals("interactCube")){var a=job.getAsJsonArray("pos");Vec3 pos=new Vec3(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());SulfurCube closest=null;double distance=9;for(var entity:mc.level.entitiesForRendering())if(entity instanceof SulfurCube cube&&cube.position().distanceToSqr(pos)<distance){closest=cube;distance=cube.position().distanceToSqr(pos);}if(closest==null)throw new AssertionError("Requested cube not tracked");mc.gameMode.interact(mc.player,closest,InteractionHand.MAIN_HAND);}
                else if(action.equals("closeMenu")){mc.player.closeContainer();mc.setScreen(null);}
                else if(action.equals("openInventory")){mc.options.hideGui=false;mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));}
                else if(action.equals("namespaceAudit")){mc.options.advancedItemTooltips=true;mc.options.hideGui=false;mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));}
                else if(action.equals("creativeAudit")){mc.options.hideGui=false;mc.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player,mc.level.enabledFeatures(),true));}
                else if(action.equals("creativeSelect")||action.equals("creativeSearch")){
                    var screen=(net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen)mc.screen;
                    var tab=net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.get(new net.minecraft.resources.ResourceLocation(action.equals("creativeSearch")?"minecraft:search":job.get("tab").getAsString()));
                    net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(screen.getClass(),"m_98560_",net.minecraft.world.item.CreativeModeTab.class).invoke(screen,tab);
                    if(action.equals("creativeSearch")){
                        net.minecraft.client.gui.components.EditBox box=net.minecraftforge.fml.util.ObfuscationReflectionHelper.getPrivateValue(net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class,screen,"f_98510_");box.setValue(job.get("query").getAsString());
                        net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(screen.getClass(),"m_98630_").invoke(screen);
                    }
                    if(job.has("focus")){
                        var items=screen.getMenu().items;int at=-1;for(int i=0;i<items.size();i++)if(CreativeInventoryChecks.id(items.get(i)).equals(job.get("focus").getAsString())){at=i;break;}
                        if(at<0)throw new AssertionError("Focus item not in Creative palette");int rows=(items.size()+8)/9-5;float offset=rows<=0?0:Math.min(rows,Math.max(0,at/9-1))/(float)rows;
                        net.minecraftforge.fml.util.ObfuscationReflectionHelper.setPrivateValue(net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class,screen,offset,"f_98508_");screen.getMenu().scrollTo(offset);
                    }
                }
                else if(!action.equals("snapshot"))throw new IllegalArgumentException(action);
                delay=15;return;
            }
            if(--delay>0)return;
            JsonObject result=job.deepCopy();result.addProperty("player",mc.player.getGameProfile().getName());result.addProperty("menu",mc.player.containerMenu.getClass().getSimpleName());result.addProperty("screen",mc.screen==null?"none":mc.screen.getClass().getSimpleName());result.addProperty("held",mc.player.getMainHandItem().toString());result.addProperty("player_x",mc.player.getX());result.addProperty("player_y",mc.player.getY());result.addProperty("player_z",mc.player.getZ());
            if(job.get("action").getAsString().equals("creativeAudit"))result.add("creative_inventory",CreativeInventoryChecks.audit());
            if(mc.screen instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen creative){
                net.minecraft.world.item.CreativeModeTab selected=net.minecraftforge.fml.util.ObfuscationReflectionHelper.getPrivateValue(creative.getClass(),null,"f_98507_");
                result.addProperty("selected_tab",net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getKey(selected).toString());JsonArray items=new JsonArray();for(var stack:creative.getMenu().items)items.add(CreativeInventoryChecks.id(stack));result.add("creative_items",items);
            }
            if(job.get("action").getAsString().equals("namespaceAudit")){
                JsonArray tips=new JsonArray();int sounds=0;
                for(var row:com.smartstreamlabs.deepfreeze.registry.NamespaceIds.ENTRIES){
                    if(row.registry().toString().equals("minecraft:item")){
                        var stack=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(row.newId()));
                        JsonObject tip=new JsonObject();tip.addProperty("id",row.newId().toString());JsonArray lines=new JsonArray();for(var line:stack.getTooltipLines(mc.player,net.minecraft.world.item.TooltipFlag.Default.ADVANCED))lines.add(line.getString());tip.add("lines",lines);
                        if(!lines.toString().contains(row.newId().toString()))throw new AssertionError("Advanced tooltip lacks canonical ID "+row.newId());
                        if(mc.getItemRenderer().getModel(stack,mc.level,mc.player,0)==mc.getModelManager().getMissingModel())throw new AssertionError("Missing canonical item model "+row.newId());tips.add(tip);
                    }
                    if(row.registry().toString().equals("minecraft:sound_event")){if(mc.getSoundManager().getSoundEvent(row.newId())==null)throw new AssertionError("Missing canonical sound "+row.newId());sounds++;}
                }
                result.add("advanced_tooltips",tips);result.addProperty("canonical_sounds",sounds);result.addProperty("canonical_biome",mc.level.getBiome(mc.player.blockPosition()).unwrapKey().orElseThrow().location().toString());
            }
            if(mc.player.containerMenu instanceof JukeboxPlaylistMenu playlist){result.addProperty("next_slot",playlist.next());JsonArray items=new JsonArray();for(int i=0;i<27;i++)items.add(playlist.getSlot(i).getItem().toString());result.add("playlist_items",items);}
            JsonArray entities=new JsonArray();for(var entity:mc.level.entitiesForRendering())if(entity instanceof SulfurCube cube){JsonObject v=new JsonObject();v.addProperty("id",cube.getId());v.addProperty("x",cube.getX());v.addProperty("y",cube.getY());v.addProperty("z",cube.getZ());v.addProperty("baby",cube.isBaby());v.addProperty("size",cube.getSize());v.addProperty("width",cube.getBbWidth());v.addProperty("height",cube.getBbHeight());v.addProperty("body",cube.absorbed().toString());v.addProperty("fuse",cube.fuse());entities.add(v);}result.add("cubes",entities);
            JsonArray frostbites=new JsonArray(),projectiles=new JsonArray(),frozen=new JsonArray();
            for(var entity:mc.level.entitiesForRendering()){
                if(entity instanceof com.smartstreamlabs.deepfreeze.gameplay.Frostbite frost){JsonObject v=new JsonObject();v.addProperty("id",frost.getId());v.addProperty("baby",frost.isBaby());v.addProperty("width",frost.getBbWidth());v.addProperty("height",frost.getBbHeight());v.addProperty("mainhand",frost.getMainHandItem().toString());frostbites.add(v);}
                if(entity instanceof com.smartstreamlabs.deepfreeze.gameplay.IceBall)projectiles.add(entity.getId());
                if(entity instanceof net.minecraft.world.entity.LivingEntity living&&living.hasEffect(com.smartstreamlabs.deepfreeze.gameplay.GameplayContent.FREEZING.get()))frozen.add(entity.getId());
            }
            JsonArray palettes=new JsonArray();for(var entity:mc.level.entitiesForRendering())if(entity.getPersistentData().getBoolean(com.smartstreamlabs.deepfreeze.gameplay.FreezingParticleSync.ACTIVE))palettes.add(entity.getId());
            result.add("frostbites",frostbites);result.add("ice_balls",projectiles);result.add("freezing_entities",frozen);result.add("freezing_palette_entities",palettes);result.addProperty("local_freezing",mc.player.hasEffect(com.smartstreamlabs.deepfreeze.gameplay.GameplayContent.FREEZING.get()));
            Files.writeString(Path.of("phase4-client-result.json"),JSON.toJson(result));System.out.println("PHASE4_CLIENT_RESULT "+job.get("id"));job=null;
        }catch(Throwable failure){try{Files.writeString(Path.of("phase4-client-result.json"),"{\"error\":"+JSON.toJson(failure.toString())+"}");}catch(Exception ignored){}job=null;failure.printStackTrace();}
    }
}
