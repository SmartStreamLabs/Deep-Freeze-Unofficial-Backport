package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import com.smartstreamlabs.deepfreeze.compat.PortReflection;
import java.lang.reflect.Field;
import java.util.Arrays;

/** Modify the verified pool at load time; no per-roll modifier or table replacement. */
public final class ReleaseLoot {
    private static final Field ENTRIES=PortReflection.findField(LootPool.class,"entries");
    public static void install(){net.fabricmc.fabric.api.loot.v3.LootTableEvents.MODIFY.register((key,table,source,registries)->{
  if(key.identifier().toString().equals("minecraft:chests/igloo_chest"))table.withPool(LootPool.lootPool().setRolls(net.minecraft.core.Holder.direct(new ConstantValue(1))).when(LootItemRandomChanceCondition.randomChance(.3F)).add(LootItem.lootTableItem(Phase4Content.FLURRY.get())));
  else if(key.identifier().toString().equals("minecraft:chests/ancient_city")){
   int[] index={0};table.modifyPools(pool->{if(index[0]++==0)pool.add(LootItem.lootTableItem(Phase4Content.CHISELED_SOULSHALE.get()).setWeight(3));});
   if(index[0]==0)throw new IllegalStateException("Ancient City main loot pool unavailable; refusing an invented independent reward roll");
  }
 });}
    private ReleaseLoot(){}
}
