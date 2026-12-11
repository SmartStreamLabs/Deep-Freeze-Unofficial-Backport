package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.damagesource.DamageSource;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import com.smartstreamlabs.deepfreeze.phase4.*;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
 @Inject(method="updateInvisibilityStatus",at=@At("TAIL")) private void deepfreeze$palette(CallbackInfo ci){FreezingParticleSync.changed((LivingEntity)(Object)this);}
 @Redirect(method="tickEffects",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
 private void deepfreeze$particles(Level level,ParticleOptions type,double x,double y,double z,double vx,double vy,double vz){FreezingParticleSync.vanillaParticle(level,type,x,y,z,vx,vy,vz,(LivingEntity)(Object)this);}
 @Redirect(method="aiStep",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;setTicksFrozen(I)V"),require=1)
 private void deepfreeze$frozen(LivingEntity entity,int ticks){FrozenHooks.setFrozenTicks(entity,ticks);}
 @ModifyReturnValue(method="canBreatheUnderwater",at=@At("RETURN"))
 private boolean deepfreeze$breathing(boolean original){return original||((Object)this instanceof SulfurCube cube&&cube.hasBlock());}
 @ModifyConstant(method="hurtServer",constant=@Constant(floatValue=0F),slice=@Slice(from=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;applyItemBlocking(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)F",shift=At.Shift.AFTER),to=@At(value="FIELD",target="Lnet/minecraft/tags/DamageTypeTags;IS_FREEZING:Lnet/minecraft/tags/TagKey;")))
 private float deepfreeze$shieldZero(float original,net.minecraft.server.level.ServerLevel level,DamageSource source,float amount){return amount==0&&IceInteractions.blockedImpact()?-Float.MIN_VALUE:original;}
}
