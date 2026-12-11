package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import com.smartstreamlabs.deepfreeze.gameplay.FrozenHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(Skeleton.class)
public abstract class SkeletonMixin {
 @Redirect(method="tick",at=@At(value="FIELD",target="Lnet/minecraft/world/entity/monster/skeleton/Skeleton;isInPowderSnow:Z"))
 private boolean deepfreeze$leather(Skeleton entity){return FrozenHooks.canConvertInPowderSnow(entity);}
}
