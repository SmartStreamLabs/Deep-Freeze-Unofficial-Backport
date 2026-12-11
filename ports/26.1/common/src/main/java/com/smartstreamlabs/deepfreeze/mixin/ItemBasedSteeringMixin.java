package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.entity.ItemBasedSteering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(ItemBasedSteering.class)
public abstract class ItemBasedSteeringMixin {
 @ModifyConstant(method="boost",constant=@Constant(intValue=841)) private int deepfreeze$boost(int original){return 561;}
}
