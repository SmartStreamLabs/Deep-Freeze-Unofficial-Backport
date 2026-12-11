package com.smartstreamlabs.packqa;
@net.neoforged.fml.common.Mod(value="deepfreeze_packqa",dist=net.neoforged.api.distmarker.Dist.CLIENT)
public final class NeoPackQa {
 public NeoPackQa(){PackClientObserver.initialize(net.neoforged.fml.ModList.get().isLoaded("deepfreeze_backport"));net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e)->PackClientObserver.tick());}
}
