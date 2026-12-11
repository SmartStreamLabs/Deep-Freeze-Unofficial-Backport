package com.smartstreamlabs.deepfreeze.qa;
@net.neoforged.fml.common.Mod("deepfreeze_backport_clientqa")
public final class ClientQaMod {
 @net.neoforged.fml.common.EventBusSubscriber(modid="deepfreeze_backport_clientqa",value=net.neoforged.api.distmarker.Dist.CLIENT)
 public static final class Observer {
  @net.neoforged.bus.api.SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event){PortClientQa.tick();}
  @net.neoforged.bus.api.SubscribeEvent public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event){PortClientQa.frame();}
 }
}
