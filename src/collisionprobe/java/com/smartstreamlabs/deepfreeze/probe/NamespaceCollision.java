package com.smartstreamlabs.deepfreeze.probe;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.world.item.Item;
/** Deliberately conflicting fixture, excluded from every distribution. */
@Mod("df_namespace_collision")
public final class NamespaceCollision {
    public NamespaceCollision(){var items=DeferredRegister.create(ForgeRegistries.ITEMS,"minecraft");items.register("ice_ball",()->new Item(new Item.Properties()));items.register(FMLJavaModLoadingContext.get().getModEventBus());}
}
