package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.*;
/** Same short modded-disc fixture, without the vanilla music-disc tag. */
public final class Phase4TestItems {
 private static final DeferredRegister<Item> ITEMS=DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM,"deepfreeze_backport_qa");
 public static final DeferredHolder<Item,Item> SHORT=ITEMS.register("short_disc",()->new Item(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport_qa","short_disc"))).stacksTo(1).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.JUKEBOX_SONG,net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport_qa","short_disc")))));
 static void register(net.neoforged.bus.api.IEventBus bus){ITEMS.register(bus);}
}
