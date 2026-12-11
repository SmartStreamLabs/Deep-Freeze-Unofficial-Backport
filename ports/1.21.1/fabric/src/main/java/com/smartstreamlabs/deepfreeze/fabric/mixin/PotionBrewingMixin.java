package com.smartstreamlabs.deepfreeze.fabric.mixin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import com.smartstreamlabs.deepfreeze.gameplay.FreezingBrewing;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {
 @Unique private static final FreezingBrewing deepfreeze$recipes=new FreezingBrewing();
 @Inject(method="mix",at=@At("HEAD"),cancellable=true) private void deepfreeze$mix(ItemStack reagent,ItemStack input,CallbackInfoReturnable<ItemStack> cir){var result=deepfreeze$recipes.getOutput(input,reagent);if(!result.isEmpty())cir.setReturnValue(result);}
 @Inject(method="hasMix",at=@At("HEAD"),cancellable=true) private void deepfreeze$has(ItemStack input,ItemStack reagent,CallbackInfoReturnable<Boolean> cir){if(!deepfreeze$recipes.getOutput(input,reagent).isEmpty())cir.setReturnValue(true);}
 @com.llamalad7.mixinextras.injector.ModifyReturnValue(method="isIngredient",at=@At("RETURN")) private boolean deepfreeze$ingredient(boolean original,ItemStack stack){return original||deepfreeze$recipes.isIngredient(stack);}
}
