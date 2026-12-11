package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import com.smartstreamlabs.deepfreeze.phase4.FinalGameplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(DecoratedPotBlock.class)
public abstract class DecoratedPotBlockMixin {
 @Inject(method="onProjectileHit",at=@At("HEAD"),cancellable=true)
 private void deepfreeze$impact(Level level,BlockState state,BlockHitResult hit,Projectile projectile,CallbackInfo ci){FinalGameplay.potProjectile(level,state,hit,projectile);ci.cancel();}
}
