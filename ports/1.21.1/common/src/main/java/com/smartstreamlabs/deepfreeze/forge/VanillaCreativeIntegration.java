package com.smartstreamlabs.deepfreeze.forge;

import com.smartstreamlabs.deepfreeze.common.VanillaCreativeCatalog;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import java.util.*;

/** Merge only verified source entries. No registry writes, ticking or client-only classes. */
public final class VanillaCreativeIntegration {
    public static void install(IEventBus bus){bus.addListener(EventPriority.LOWEST,VanillaCreativeIntegration::contents);}
    private static ItemStack resolve(VanillaCreativeCatalog.Stack spec){
        var id=ResourceLocation.parse(spec.item());if(!BuiltInRegistries.ITEM.containsKey(id))return ItemStack.EMPTY;
        ItemStack stack=new ItemStack(BuiltInRegistries.ITEM.get(id));
        if(spec.potion()!=null){var potion=ResourceLocation.parse(spec.potion());if(!BuiltInRegistries.POTION.containsKey(potion))return ItemStack.EMPTY;stack.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS,new net.minecraft.world.item.alchemy.PotionContents(BuiltInRegistries.POTION.getHolder(potion).orElseThrow()));}
        return stack;
    }
    private static ItemStack anchor(BuildCreativeModeTabContentsEvent event,List<VanillaCreativeCatalog.Stack> candidates){
        for(var spec:candidates){var stack=resolve(spec);if(!stack.isEmpty()&&event.getParentEntries().contains(stack))return stack;}return ItemStack.EMPTY;
    }
    private static void contents(BuildCreativeModeTabContentsEvent event){
        for(var group:VanillaCreativeCatalog.GROUPS)if(event.getTabKey().location().toString().equals(group.tab())){
            ItemStack previous=anchor(event,group.after()),following=anchor(event,group.before());
            for(var spec:group.entries()){
                ItemStack stack=resolve(spec);if(stack.isEmpty()||!stack.isItemEnabled(event.getFlags()))continue;
                // Native registry-generated potions and future native content are
                // already present. Preserve their stack, order and visibility.
                if(!event.getParentEntries().contains(stack)){
                    var visibility=CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;
                    if(!previous.isEmpty())event.insertAfter(previous,stack,visibility);
                    else if(!following.isEmpty())event.insertBefore(following,stack,visibility);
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
        orderSlots(event,event.getParentEntries(),order,CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        orderSlots(event,event.getSearchEntries(),order,CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
    }
    private static void orderSlots(BuildCreativeModeTabContentsEvent event,java.util.Collection<ItemStack> entries,List<VanillaCreativeCatalog.Stack> order,CreativeModeTab.TabVisibility visibility){
        Map<String,Integer> ranks=new HashMap<>();for(int i=0;i<order.size();i++)ranks.put(order.get(i).item(),i);
        var rows=new ArrayList<>(entries);var known=new ArrayList<ItemStack>();
        for(var stack:rows)if(ranks.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()))known.add(stack);
        var sorted=new ArrayList<>(known);sorted.sort(Comparator.comparingInt(stack->ranks.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())));
        if(known.equals(sorted))return;
        // NeoForge exposes immutable views; mutate through the public event API.
        for(var stack:rows)event.remove(stack,visibility);
        int index=0;
        for(var stack:rows)event.accept(ranks.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())?sorted.get(index++):stack,visibility);
    }
    private VanillaCreativeIntegration(){}
}
