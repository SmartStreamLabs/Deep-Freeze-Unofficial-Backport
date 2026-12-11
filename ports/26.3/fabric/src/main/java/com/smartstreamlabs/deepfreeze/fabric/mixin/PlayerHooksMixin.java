package com.smartstreamlabs.deepfreeze.fabric.mixin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(Player.class)
public abstract class PlayerHooksMixin {
 @Inject(method="tick",at=@At("HEAD")) private void deepfreeze$motion(CallbackInfo ci){Player self=(Player)(Object)this;if(!self.level().isClientSide())com.smartstreamlabs.deepfreeze.phase4.PlayerMotion.sample(self);}
 @Inject(method="hasCorrectToolForDrops",at=@At("HEAD"),cancellable=true) private void deepfreeze$snow(BlockState state,CallbackInfoReturnable<Boolean> cir){if(state.is(com.smartstreamlabs.deepfreeze.forge.ForgeBlocks.BLOCKS_BY_ID.get("snow_brick_wall").get()))cir.setReturnValue(((Player)(Object)this).hasCorrectToolForDrops(net.minecraft.world.level.block.Blocks.SNOW_BLOCK.defaultBlockState()));}
}
