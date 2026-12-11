package com.smartstreamlabs.deepfreeze.forge;

import com.smartstreamlabs.deepfreeze.registry.CanonicalRegistries;

import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

import net.neoforged.neoforge.registries.DeferredRegister;


@Mod(DecorativeBlocks.MOD_ID)
public final class DeepFreezeBackport {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, "minecraft");
    public DeepFreezeBackport(IEventBus bus) {
        CanonicalRegistries.install(bus);
        ForgeBlocks.register(bus);
        com.smartstreamlabs.deepfreeze.gameplay.GameplayContent.register(bus);
        com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen.register(bus);
        com.smartstreamlabs.deepfreeze.phase4.Phase4Content.register(bus);
        DecorativeBlocks.ALL.forEach(def -> CanonicalRegistries.register(ITEMS,def.id(), () -> new BlockItem(ForgeBlocks.BLOCKS_BY_ID.get(def.id()).get(), com.smartstreamlabs.deepfreeze.registry.RegistryProperties.item())));
        ITEMS.register(bus);
        VanillaCreativeIntegration.install(bus);
    }

    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(DecorativeBlocks.MOD_ID, path); }
}
