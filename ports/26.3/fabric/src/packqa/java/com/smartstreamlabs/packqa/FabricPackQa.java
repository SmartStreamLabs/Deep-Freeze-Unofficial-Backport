package com.smartstreamlabs.packqa;
public final class FabricPackQa implements net.fabricmc.api.ClientModInitializer {
 public void onInitializeClient(){PackClientObserver.initialize(net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("deepfreeze_backport"));net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client->PackClientObserver.tick());}
}
