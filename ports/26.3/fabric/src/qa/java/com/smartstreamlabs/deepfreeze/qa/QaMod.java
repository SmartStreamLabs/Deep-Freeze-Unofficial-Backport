package com.smartstreamlabs.deepfreeze.qa;
public final class QaMod implements net.fabricmc.api.ModInitializer {
 public void onInitialize(){Phase4TestItems.register();for(var test:TestCatalog.collect())net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.TEST_FUNCTION,net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport",TestCatalog.path(test)),test.function());}
}
