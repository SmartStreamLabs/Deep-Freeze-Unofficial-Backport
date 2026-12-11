package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.*;
/** Test fixture syntax bridge; all actual behavior is read from native components. */
final class PotionUtils {
 static Potion getPotion(ItemStack stack){return stack.getOrDefault(DataComponents.POTION_CONTENTS,PotionContents.EMPTY).potion().map(Holder::value).orElse(null);}
 static ItemStack setPotion(ItemStack stack,Potion potion){stack.set(DataComponents.POTION_CONTENTS,new PotionContents(BuiltInRegistries.POTION.wrapAsHolder(potion)));return stack;}
 static ItemStack setPotion(ItemStack stack,Holder<Potion> potion){stack.set(DataComponents.POTION_CONTENTS,new PotionContents(potion));return stack;}
}
