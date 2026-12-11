package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.world.item.*;
import com.smartstreamlabs.deepfreeze.fabric.FabricRegister;
import com.smartstreamlabs.deepfreeze.registry.RegistryObject;
public final class Phase4TestItems {
 private static final FabricRegister<Item> ITEMS=FabricRegister.create(net.minecraft.core.registries.Registries.ITEM,"deepfreeze_backport_qa");
 public static final RegistryObject<Item> SHORT=ITEMS.register("short_disc",()->new Item(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport_qa","short_disc"))).stacksTo(1).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG,net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport_qa","short_disc")))));
 static void register(){}
}
