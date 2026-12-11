package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import com.smartstreamlabs.deepfreeze.phase4.FinalGameplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(MushroomBlock.class)
public abstract class MushroomBlockMixin {
 @Inject(method="canSurvive",at=@At("HEAD"),cancellable=true)
 private void deepfreeze$support(BlockState state,LevelReader level,BlockPos pos,CallbackInfoReturnable<Boolean> ci){ci.setReturnValue(FinalGameplay.mushroomSupport(state,level,pos));}
 @Redirect(method="randomTick",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;canSurvive(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"),require=2)
 private boolean deepfreeze$spread(BlockState state,LevelReader level,BlockPos pos){return FinalGameplay.mushroomSpread(state,level,pos);}
}
