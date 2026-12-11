package com.smartstreamlabs.deepfreeze.fabric.mixin;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import com.smartstreamlabs.deepfreeze.phase4.IceInteractions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(LivingEntity.class)
public abstract class LivingHooksMixin {
 @Inject(method="canBeAffected",at=@At("HEAD"),cancellable=true) private void deepfreeze$immune(MobEffectInstance effect,CallbackInfoReturnable<Boolean> cir){if(GameplayEvents.immune((LivingEntity)(Object)this,effect))cir.setReturnValue(false);}
 @Inject(method="onEffectAdded",at=@At("TAIL")) private void deepfreeze$added(MobEffectInstance effect,net.minecraft.world.entity.Entity source,CallbackInfo ci){GameplayEvents.applied((LivingEntity)(Object)this,effect);}
 @Inject(method="hurtServer",at=@At("HEAD"),cancellable=true) private void deepfreeze$immunity(net.minecraft.server.level.ServerLevel level,DamageSource source,float amount,CallbackInfoReturnable<Boolean> cir){LivingEntity self=(LivingEntity)(Object)this;if(IceInteractions.frostWalkerHotImmunity(self,source)||source.is(DamageTypes.FREEZE)&&self.hasEffect(GameplayContent.FREEZING.holder())&&self.isOnFire())cir.setReturnValue(false);}
 @ModifyVariable(method="hurtServer",at=@At("HEAD"),argsOnly=true) private float deepfreeze$damage(float amount,net.minecraft.server.level.ServerLevel level,DamageSource source,float original){return GameplayEvents.freezeDamage((LivingEntity)(Object)this,source,amount);}
 @Inject(method="knockback",at=@At("HEAD"),cancellable=true) private void deepfreeze$shield(double strength,double x,double z,CallbackInfo ci){if(IceInteractions.blockedImpact())ci.cancel();}
 @ModifyVariable(method="knockback",at=@At("HEAD"),argsOnly=true,ordinal=1) private double deepfreeze$x(double x){return GameplayEvents.directionX(x);}
 @ModifyVariable(method="knockback",at=@At("HEAD"),argsOnly=true,ordinal=2) private double deepfreeze$z(double z){return GameplayEvents.directionZ(z);}
}
