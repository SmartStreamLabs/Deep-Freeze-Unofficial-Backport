package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.damagesource.DamageSource;
import com.smartstreamlabs.deepfreeze.phase4.IceInteractions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(Snowball.class)
public abstract class SnowballMixin {
 @Redirect(method="onHitEntity",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
 private boolean deepfreeze$knockback(Entity entity,DamageSource source,float amount){return IceInteractions.snowballHit(entity,source,amount,(Snowball)(Object)this);}
}
