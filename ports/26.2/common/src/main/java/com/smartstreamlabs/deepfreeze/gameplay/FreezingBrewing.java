package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;

/** 26.4's 13 explicit brewing routes, adapted to the 1.20.1 brewing registry. */
public final class FreezingBrewing implements IBrewingRecipe {
    public boolean isInput(ItemStack input){return input.is(Items.POTION)||input.is(Items.SPLASH_POTION)||input.is(Items.LINGERING_POTION);}
    public boolean isIngredient(ItemStack reagent){return reagent.is(GameplayContent.ICE_BALL.get())||reagent.is(Items.REDSTONE)||reagent.is(Items.GUNPOWDER)||reagent.is(Items.DRAGON_BREATH);}
    public ItemStack getOutput(ItemStack input,ItemStack reagent){
        if(!isInput(input))return ItemStack.EMPTY;
        net.minecraft.core.Holder<Potion> potion=input.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS,PotionContents.EMPTY).potion().orElse(null); Item result=input.getItem(); net.minecraft.core.Holder<Potion> next=null;
        if(reagent.is(GameplayContent.ICE_BALL.get())){if(potion==Potions.AWKWARD)next=GameplayContent.FREEZING_POTION.holder();if(potion==Potions.WATER)next=Potions.MUNDANE;}
        else if(potion!=null&&potion.is(GameplayContent.FREEZING_POTION.getId())&&reagent.is(Items.REDSTONE))next=GameplayContent.LONG_FREEZING.holder();
        else if(potion!=null&&potion.is(GameplayContent.FREEZING_POTION.getId())||potion!=null&&potion.is(GameplayContent.LONG_FREEZING.getId())){
            if(input.is(Items.POTION)&&reagent.is(Items.GUNPOWDER)){result=Items.SPLASH_POTION;next=potion;}
            if(input.is(Items.SPLASH_POTION)&&reagent.is(Items.DRAGON_BREATH)){result=Items.LINGERING_POTION;next=potion;}
        }
        return next==null?ItemStack.EMPTY:PotionContents.createItemStack(result,next);
    }
}
