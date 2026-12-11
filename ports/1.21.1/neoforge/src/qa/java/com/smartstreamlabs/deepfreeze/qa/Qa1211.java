package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.world.item.*;
import net.minecraft.server.level.ServerLevel;
/** Test-only access to the actual native 1.21 implementations. */
public final class Qa1211 {
 static ItemStack legacyStack(ServerLevel level,net.minecraft.nbt.CompoundTag old){com.smartstreamlabs.deepfreeze.registry.NamespaceIds.item(old);var fixed=net.minecraft.util.datafix.DataFixers.getDataFixer().update(net.minecraft.util.datafix.fixes.References.ITEM_STACK,new com.mojang.serialization.Dynamic<>(net.minecraft.nbt.NbtOps.INSTANCE,old),3465,net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()).getValue();return ItemStack.parse(level.registryAccess(),fixed).orElseThrow();}
 static net.minecraft.world.level.storage.loot.LootTable loot(ServerLevel level,net.minecraft.resources.ResourceLocation id){return level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,id));}
 static ItemStack brew(ServerLevel level,ItemStack input,ItemStack reagent){var recipes=level.potionBrewing();return recipes.hasMix(input,reagent)?recipes.mix(reagent,input):ItemStack.EMPTY;}
 static JukeboxSong song(Item item,ServerLevel level){return item.getDefaultInstance().get(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE).song().unwrap(level.registryAccess()).orElseThrow().value();}
}
