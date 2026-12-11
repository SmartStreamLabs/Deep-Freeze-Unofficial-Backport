package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.bus.api.SubscribeEvent;
import com.smartstreamlabs.deepfreeze.compat.PortReflection;
import java.lang.reflect.Field;
import java.util.Arrays;

/** Modify the verified pool at load time; no per-roll modifier or table replacement. */
public final class ReleaseLoot {
    private static final Field ENTRIES=PortReflection.findField(LootPool.class,"entries");
    @SubscribeEvent public static void load(LootTableLoadEvent e){
        if(e.getName().toString().equals("minecraft:chests/igloo_chest")){
            if(e.getTable().getPool("deepfreeze_flurry")==null)e.getTable().addPool(LootPool.lootPool().name("deepfreeze_flurry").setRolls(net.minecraft.core.Holder.direct(new ConstantValue(1))).when(LootItemRandomChanceCondition.randomChance(.3F)).add(LootItem.lootTableItem(Phase4Content.FLURRY.get())).build());
        }else if(e.getName().toString().equals("minecraft:chests/ancient_city")){
            LootPool pool=e.getTable().getPool("main");if(pool==null)pool=e.getTable().getPool("pool0");
            if(pool==null)throw new IllegalStateException("Ancient City main loot pool unavailable; refusing an invented independent reward roll");
            try{@SuppressWarnings("unchecked") java.util.List<LootPoolEntryContainer> old=(java.util.List<LootPoolEntryContainer>)ENTRIES.get(pool);var next=new java.util.ArrayList<>(old);next.add(LootItem.lootTableItem(Phase4Content.CHISELED_SOULSHALE.get()).setWeight(3).build());ENTRIES.set(pool,java.util.List.copyOf(next));}
            catch(IllegalAccessException ex){throw new IllegalStateException("Cannot append the verified Ancient City pool entry",ex);}
        }
    }
    private ReleaseLoot(){}
}
