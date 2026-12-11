package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.level.ServerLevelAccessor;
import com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Stray.class)
public abstract class StrayMixin {
 @Inject(method="checkStraySpawnRules",at=@At("HEAD"),cancellable=true)
 private static void deepfreeze$spawn(EntityType<Stray> type,ServerLevelAccessor level,EntitySpawnReason reason,BlockPos pos,RandomSource random,CallbackInfoReturnable<Boolean> ci){int result=IceWorldgen.coldSpawn(type,level,reason,pos,random);if(result>=0)ci.setReturnValue(result==1);}
}
