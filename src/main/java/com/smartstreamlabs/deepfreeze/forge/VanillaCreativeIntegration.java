package com.smartstreamlabs.deepfreeze.forge;

import com.smartstreamlabs.deepfreeze.common.VanillaCreativeCatalog;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import java.util.*;

/** Merge only verified source entries. No registry writes, ticking or client-only classes. */
public final class VanillaCreativeIntegration {
    public static void install(IEventBus bus){bus.addListener(EventPriority.LOWEST,VanillaCreativeIntegration::contents);}
    private static ItemStack resolve(VanillaCreativeCatalog.Stack spec){
        var id=new ResourceLocation(spec.item());if(!BuiltInRegistries.ITEM.containsKey(id))return ItemStack.EMPTY;
        ItemStack stack=new ItemStack(BuiltInRegistries.ITEM.get(id));
        if(spec.potion()!=null){var potion=new ResourceLocation(spec.potion());if(!BuiltInRegistries.POTION.containsKey(potion))return ItemStack.EMPTY;PotionUtils.setPotion(stack,BuiltInRegistries.POTION.get(potion));}
        return stack;
    }
    private static ItemStack anchor(BuildCreativeModeTabContentsEvent event,List<VanillaCreativeCatalog.Stack> candidates){
        for(var spec:candidates){var stack=resolve(spec);if(!stack.isEmpty()&&event.getEntries().contains(stack))return stack;}return ItemStack.EMPTY;
    }
    private static void contents(BuildCreativeModeTabContentsEvent event){
        for(var group:VanillaCreativeCatalog.GROUPS)if(event.getTabKey().location().toString().equals(group.tab())){
            ItemStack previous=anchor(event,group.after()),following=anchor(event,group.before());
            for(var spec:group.entries()){
                ItemStack stack=resolve(spec);if(stack.isEmpty()||!stack.isItemEnabled(event.getFlags()))continue;
                // Native registry-generated potions and future native content are
                // already present. Preserve their stack, order and visibility.
                if(!event.getEntries().contains(stack)){
                    var visibility=CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;
                    if(!previous.isEmpty())event.getEntries().putAfter(previous,stack,visibility);
                    else if(!following.isEmpty())event.getEntries().putBefore(following,stack,visibility);
                    else event.accept(stack,visibility);
                }
                previous=stack;
            }
        }
        var order=VanillaCreativeCatalog.ORDERS.get(event.getTabKey().location().toString());
        if(order!=null)orderExisting(event,order);
    }
    /** 26.4 groups eggs by mob family; 1.20.1 uses alphabetical order.
     * Reorder source-known slots, preserving foreign stacks, slots and visibility. */
    private static void orderExisting(BuildCreativeModeTabContentsEvent event,List<VanillaCreativeCatalog.Stack> order){
        Map<String,Integer> ranks=new HashMap<>();for(int i=0;i<order.size();i++)ranks.put(order.get(i).item(),i);
        List<Map.Entry<ItemStack,CreativeModeTab.TabVisibility>> rows=new ArrayList<>(),known=new ArrayList<>();
        for(var row:event.getEntries()){var copy=Map.entry(row.getKey(),row.getValue());rows.add(copy);if(ranks.containsKey(BuiltInRegistries.ITEM.getKey(row.getKey().getItem()).toString()))known.add(copy);}
        var sorted=new ArrayList<>(known);sorted.sort(Comparator.comparingInt(row->ranks.get(BuiltInRegistries.ITEM.getKey(row.getKey().getItem()).toString())));
        if(known.equals(sorted))return;
        for(var row:rows)event.getEntries().remove(row.getKey());int index=0;
        for(var row:rows){var next=ranks.containsKey(BuiltInRegistries.ITEM.getKey(row.getKey().getItem()).toString())?sorted.get(index++):row;event.getEntries().put(next.getKey(),next.getValue());}
    }
    private VanillaCreativeIntegration(){}
}
