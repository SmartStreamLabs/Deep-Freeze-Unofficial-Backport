package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import com.smartstreamlabs.deepfreeze.phase4.IceInteractions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(IceBlock.class)
public abstract class IceBlockMixin extends HalfTransparentBlock {
 protected IceBlockMixin(BlockBehaviour.Properties p){super(p);}
 @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource random){IceInteractions.ambient(state,level,pos,random);}
 @Inject(method="melt",at=@At("HEAD"))
 private void deepfreeze$melt(BlockState state,Level level,BlockPos pos,CallbackInfo ci){IceInteractions.melting(state,level,pos);}
}
