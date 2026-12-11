package com.smartstreamlabs.deepfreeze.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.core.dispenser.FlintAndSteelDispenseItemBehavior;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Preserve the final-release result of the native cube's ignition attempt.
 * 26.2 discards it and falsely reports success, suppressing the ordinary fire
 * fallback when TNT is disabled. No registration or dispenser wrapper needed.
 */
@Mixin(FlintAndSteelDispenseItemBehavior.class)
public abstract class NativeCubeDispenserMixin {
    @WrapOperation(method="tryIgniteExplosiveEntities",at=@At(value="INVOKE",
            target="Lnet/minecraft/world/entity/monster/cubemob/SulfurCube;primeTime(Z)Z"))
    private static boolean deepfreeze$attempt(SulfurCube cube,boolean shortFuse,Operation<Boolean> original,
            @Share("deepfreeze_ignited") LocalBooleanRef success) {
        boolean result=original.call(cube,shortFuse);success.set(result);return result;
    }
    @ModifyReturnValue(method="tryIgniteExplosiveEntities",at=@At("RETURN"))
    private static boolean deepfreeze$result(boolean result,
            @Share("deepfreeze_ignited") LocalBooleanRef success) {
        return result&&success.get();
    }
}
