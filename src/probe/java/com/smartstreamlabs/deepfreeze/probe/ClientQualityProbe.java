package com.smartstreamlabs.deepfreeze.probe;
import com.google.gson.*;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Read actual client state after registry/resource loading. QA JAR only. */
public final class ClientQualityProbe {
 private int poll;
 @SubscribeEvent public void tick(TickEvent.ClientTickEvent event)throws Exception{
  if(event.phase!=TickEvent.Phase.END||++poll%10!=0)return;var mc=Minecraft.getInstance();if(!Files.deleteIfExists(Path.of("frame-quality.request")))return;
  if(mc.level==null||mc.player==null){JsonObject menu=new JsonObject();menu.addProperty("screen",mc.screen==null?"none":mc.screen.getClass().getName());if(mc.screen instanceof net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen screen){menu.addProperty("saved_servers",screen.getServers().size());if(screen.getServers().size()>0){var server=screen.getServers().get(0);menu.addProperty("server",server.ip);menu.addProperty("ping",server.ping);menu.addProperty("forge_status",server.forgeData!=null);}}Files.writeString(Path.of("frame-quality-result.json"),menu.toString());return;}
  JsonObject result=new JsonObject();result.addProperty("screen",mc.screen==null?"none":mc.screen.getClass().getName());result.addProperty("biome_label",Language.getInstance().getOrDefault("biome.deepfreeze_backport.ice_caves"));result.addProperty("night_vision",mc.player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION));result.addProperty("connected",mc.getConnection()!=null&&mc.getConnection().getConnection().isConnected());JsonArray entities=new JsonArray();for(var entity:mc.level.entitiesForRendering())entities.add(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());result.add("entities",entities);Files.writeString(Path.of("frame-quality-result.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));
 }
}
