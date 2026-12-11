package com.smartstreamlabs.deepfreeze.forge;

import com.smartstreamlabs.deepfreeze.registry.CanonicalRegistries;

import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(DecorativeBlocks.MOD_ID)
public final class DeepFreezeBackport {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "minecraft");
    public DeepFreezeBackport() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        CanonicalRegistries.install(bus);
        ForgeBlocks.register(bus);
        com.smartstreamlabs.deepfreeze.gameplay.GameplayContent.register(bus);
        com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen.register(bus);
        com.smartstreamlabs.deepfreeze.phase4.Phase4Content.register(bus);
        DecorativeBlocks.ALL.forEach(def -> CanonicalRegistries.register(ITEMS,def.id(), () -> new BlockItem(ForgeBlocks.BLOCKS_BY_ID.get(def.id()).get(), new Item.Properties())));
        ITEMS.register(bus);
        VanillaCreativeIntegration.install(bus);
    }

    public static ResourceLocation id(String path) { return new ResourceLocation(DecorativeBlocks.MOD_ID, path); }
}
