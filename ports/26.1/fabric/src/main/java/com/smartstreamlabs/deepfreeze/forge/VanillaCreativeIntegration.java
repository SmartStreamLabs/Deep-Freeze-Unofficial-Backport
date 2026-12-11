package com.smartstreamlabs.deepfreeze.forge;

import com.smartstreamlabs.deepfreeze.common.VanillaCreativeCatalog;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;

import java.util.*;

/** Merge only verified source entries. No registry writes, ticking or client-only classes. */
public final class VanillaCreativeIntegration {
    public static void install(){net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register((tab,entries)->contents(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB,BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab)),entries));}
    private static ItemStack resolve(VanillaCreativeCatalog.Stack spec){
        var id=Identifier.parse(spec.item());if(!BuiltInRegistries.ITEM.containsKey(id))return ItemStack.EMPTY;
        ItemStack stack=new ItemStack(BuiltInRegistries.ITEM.getValue(id));
        if(spec.potion()!=null){var potion=Identifier.parse(spec.potion());if(!BuiltInRegistries.POTION.containsKey(potion))return ItemStack.EMPTY;stack.set(net.minecraft.core.component.DataComponents.POTION_CONTENTS,new net.minecraft.world.item.alchemy.PotionContents(BuiltInRegistries.POTION.get(potion).orElseThrow()));}
        return stack;
    }
    private static ItemStack anchor(net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput event,List<VanillaCreativeCatalog.Stack> candidates){
        for(var spec:candidates){var stack=resolve(spec);if(!stack.isEmpty()&&event.getDisplayStacks().stream().anyMatch(existing->ItemStack.isSameItemSameComponents(existing,stack)))return stack;}return ItemStack.EMPTY;
    }
    private static void contents(net.minecraft.resources.ResourceKey<CreativeModeTab> tab,net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput event){
        for(var group:VanillaCreativeCatalog.GROUPS)if(tab.identifier().toString().equals(group.tab())){
            ItemStack previous=anchor(event,group.after()),following=anchor(event,group.before());
            for(var spec:group.entries()){
                ItemStack stack=resolve(spec);if(stack.isEmpty()||!stack.isItemEnabled(event.getEnabledFeatures()))continue;
                // Native registry-generated potions and future native content are
                // already present. Preserve their stack, order and visibility.
                if(!event.getDisplayStacks().stream().anyMatch(existing->ItemStack.isSameItemSameComponents(existing,stack))){
                    var visibility=CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS;
                    if(!previous.isEmpty())event.insertAfter(previous,List.of(stack),visibility);
                    else if(!following.isEmpty())event.insertBefore(following,List.of(stack),visibility);
                    else event.accept(stack,visibility);
                }
                previous=stack;
            }
        }
        var order=VanillaCreativeCatalog.ORDERS.get(tab.identifier().toString());
        if(order!=null)orderExisting(event,order);
    }
    /** 26.4 groups eggs by mob family; 1.20.1 uses alphabetical order.
     * Reorder source-known slots, preserving foreign stacks, slots and visibility. */
    private static void orderExisting(net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput event,List<VanillaCreativeCatalog.Stack> order){
        orderSlots(event.getDisplayStacks(),order);orderSlots(event.getSearchTabStacks(),order);
    }
    private static void orderSlots(java.util.Collection<ItemStack> entries,List<VanillaCreativeCatalog.Stack> order){
        Map<String,Integer> ranks=new HashMap<>();for(int i=0;i<order.size();i++)ranks.put(order.get(i).item(),i);
        var rows=new ArrayList<>(entries);var known=new ArrayList<ItemStack>();
        for(var stack:rows)if(ranks.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()))known.add(stack);
        var sorted=new ArrayList<>(known);sorted.sort(Comparator.comparingInt(stack->ranks.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())));
        if(known.equals(sorted))return;entries.clear();int index=0;
        for(var stack:rows)entries.add(ranks.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())?sorted.get(index++):stack);
    }
    private VanillaCreativeIntegration(){}
}
