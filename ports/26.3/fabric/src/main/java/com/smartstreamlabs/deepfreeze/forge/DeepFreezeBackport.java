package com.smartstreamlabs.deepfreeze.forge;
import com.smartstreamlabs.deepfreeze.fabric.FabricRegister;

import com.smartstreamlabs.deepfreeze.registry.CanonicalRegistries;

import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
public final class DeepFreezeBackport implements net.fabricmc.api.ModInitializer {
    public static final FabricRegister<Item> ITEMS = FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, "minecraft");
    @Override public void onInitialize() {
        CanonicalRegistries.install();
        ForgeBlocks.register();
        com.smartstreamlabs.deepfreeze.gameplay.GameplayContent.register();
        com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen.register();
        com.smartstreamlabs.deepfreeze.phase4.Phase4Content.register();
        DecorativeBlocks.ALL.forEach(def -> CanonicalRegistries.register(ITEMS,def.id(), () -> new BlockItem(ForgeBlocks.BLOCKS_BY_ID.get(def.id()).get(), com.smartstreamlabs.deepfreeze.registry.RegistryProperties.item())));
        CanonicalRegistries.verify();
        VanillaCreativeIntegration.install();
    }

    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(DecorativeBlocks.MOD_ID, path); }
}
