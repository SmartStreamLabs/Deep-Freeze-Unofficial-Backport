package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import com.smartstreamlabs.deepfreeze.phase4.IceInteractions;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(FrostedIceBlock.class)
public abstract class FrostedIceBlockMixin extends IceBlock {
 protected FrostedIceBlockMixin(BlockBehaviour.Properties p){super(p);}
 @Override public boolean isRandomlyTicking(BlockState state){return false;}
 @ModifyReturnValue(method="slightlyMelt",at=@At("RETURN"))
 private boolean deepfreeze$age(boolean result,BlockState state,Level level,BlockPos pos){IceInteractions.ageChanged(state,level,pos);return result;}
}
