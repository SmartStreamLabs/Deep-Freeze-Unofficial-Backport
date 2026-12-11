package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraftforge.common.brewing.IBrewingRecipe;

/** 26.4's 13 explicit brewing routes, adapted to the 1.20.1 brewing registry. */
public final class FreezingBrewing implements IBrewingRecipe {
    public boolean isInput(ItemStack input){return input.is(Items.POTION)||input.is(Items.SPLASH_POTION)||input.is(Items.LINGERING_POTION);}
    public boolean isIngredient(ItemStack reagent){return reagent.is(GameplayContent.ICE_BALL.get())||reagent.is(Items.REDSTONE)||reagent.is(Items.GUNPOWDER)||reagent.is(Items.DRAGON_BREATH);}
    public ItemStack getOutput(ItemStack input,ItemStack reagent){
        if(!isInput(input))return ItemStack.EMPTY;
        Potion potion=PotionUtils.getPotion(input); Item result=input.getItem(); Potion next=null;
        if(reagent.is(GameplayContent.ICE_BALL.get())){if(potion==Potions.AWKWARD)next=GameplayContent.FREEZING_POTION.get();if(potion==Potions.WATER)next=Potions.MUNDANE;}
        else if(potion==GameplayContent.FREEZING_POTION.get()&&reagent.is(Items.REDSTONE))next=GameplayContent.LONG_FREEZING.get();
        else if(potion==GameplayContent.FREEZING_POTION.get()||potion==GameplayContent.LONG_FREEZING.get()){
            if(input.is(Items.POTION)&&reagent.is(Items.GUNPOWDER)){result=Items.SPLASH_POTION;next=potion;}
            if(input.is(Items.SPLASH_POTION)&&reagent.is(Items.DRAGON_BREATH)){result=Items.LINGERING_POTION;next=potion;}
        }
        return next==null?ItemStack.EMPTY:PotionUtils.setPotion(new ItemStack(result),next);
    }
}
