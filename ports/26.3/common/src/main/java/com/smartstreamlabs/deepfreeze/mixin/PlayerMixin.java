package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import com.smartstreamlabs.deepfreeze.phase4.IceInteractions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(Player.class)
public abstract class PlayerMixin {
 @ModifyConstant(method="hurtServer",constant=@Constant(floatValue=0F,ordinal=1),require=1)
 private float deepfreeze$zeroDamage(float original,net.minecraft.server.level.ServerLevel level,DamageSource source,float amount){return IceInteractions.comparisonAmount(amount,source)==Float.MIN_VALUE?-Float.MIN_VALUE:original;}
}
