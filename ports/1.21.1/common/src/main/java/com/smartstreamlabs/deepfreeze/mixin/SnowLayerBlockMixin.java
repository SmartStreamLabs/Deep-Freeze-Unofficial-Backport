package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(SnowLayerBlock.class)
public abstract class SnowLayerBlockMixin {
 @ModifyReturnValue(method="canSurvive",at=@At("RETURN"))
 private boolean deepfreeze$snow(boolean original,BlockState state,LevelReader level,BlockPos pos){return IceWorldgen.snowSupport(original,level,pos);}
}
