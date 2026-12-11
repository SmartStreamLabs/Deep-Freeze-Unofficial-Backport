package com.smartstreamlabs.deepfreeze.fabric.mixin;
import net.minecraft.world.item.ItemStack;
import com.smartstreamlabs.deepfreeze.gameplay.FreezingBrewing;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Previous hook bodies retained for source continuity; native26.3 brewing recipes are authoritative. */
@Deprecated(forRemoval=false)
public abstract class PotionBrewingMixin {
 private static final FreezingBrewing deepfreeze$recipes=new FreezingBrewing();
 private void deepfreeze$mix(ItemStack reagent,ItemStack input,CallbackInfoReturnable<ItemStack> cir){var result=deepfreeze$recipes.getOutput(input,reagent);if(!result.isEmpty())cir.setReturnValue(result);}
 private void deepfreeze$has(ItemStack input,ItemStack reagent,CallbackInfoReturnable<Boolean> cir){if(!deepfreeze$recipes.getOutput(input,reagent).isEmpty())cir.setReturnValue(true);}
 private boolean deepfreeze$ingredient(boolean original,ItemStack stack){return original||deepfreeze$recipes.isIngredient(stack);}
}
