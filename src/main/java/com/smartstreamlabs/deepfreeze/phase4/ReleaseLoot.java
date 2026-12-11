package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import java.lang.reflect.Field;
import java.util.Arrays;

/** Modify the verified pool at load time; no per-roll modifier or table replacement. */
public final class ReleaseLoot {
    private static final Field ENTRIES=ObfuscationReflectionHelper.findField(LootPool.class,"f_79023_");
    @SubscribeEvent public static void load(LootTableLoadEvent e){
        if(e.getName().toString().equals("minecraft:chests/igloo_chest")){
            if(e.getTable().getPool("deepfreeze_flurry")==null)e.getTable().addPool(LootPool.lootPool().name("deepfreeze_flurry").setRolls(ConstantValue.exactly(1)).when(LootItemRandomChanceCondition.randomChance(.3F)).add(LootItem.lootTableItem(Phase4Content.FLURRY.get())).build());
        }else if(e.getName().toString().equals("minecraft:chests/ancient_city")){
            LootPool pool=e.getTable().getPool("main");if(pool==null)pool=e.getTable().getPool("pool0");
            if(pool==null)throw new IllegalStateException("Ancient City main loot pool unavailable; refusing an invented independent reward roll");
            try{LootPoolEntryContainer[] old=(LootPoolEntryContainer[])ENTRIES.get(pool);LootPoolEntryContainer[] next=Arrays.copyOf(old,old.length+1);next[old.length]=LootItem.lootTableItem(Phase4Content.CHISELED_SOULSHALE.get()).setWeight(3).build();ENTRIES.set(pool,next);}
            catch(IllegalAccessException ex){throw new IllegalStateException("Cannot append the verified Ancient City pool entry",ex);}
        }
    }
    private ReleaseLoot(){}
}
