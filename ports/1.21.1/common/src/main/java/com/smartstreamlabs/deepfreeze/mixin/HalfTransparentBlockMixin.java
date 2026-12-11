package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import com.smartstreamlabs.deepfreeze.gameplay.FrozenHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(HalfTransparentBlock.class)
public abstract class HalfTransparentBlockMixin {
 @Inject(method="skipRendering",at=@At("HEAD"),cancellable=true)
 private void deepfreeze$faces(BlockState state,BlockState other,Direction side,CallbackInfoReturnable<Boolean> ci){if(FrozenHooks.cullIceFace(state,other))ci.setReturnValue(true);}
}
