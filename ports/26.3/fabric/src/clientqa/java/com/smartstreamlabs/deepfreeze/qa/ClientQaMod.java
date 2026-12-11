package com.smartstreamlabs.deepfreeze.qa;
public final class ClientQaMod implements net.fabricmc.api.ClientModInitializer {
 public void onInitializeClient(){net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client->PortClientQa.tick());net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.END_MAIN.register(context->PortClientQa.frame());}
}
