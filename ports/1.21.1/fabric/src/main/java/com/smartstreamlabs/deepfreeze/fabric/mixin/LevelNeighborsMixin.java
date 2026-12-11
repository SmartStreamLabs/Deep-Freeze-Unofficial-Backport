package com.smartstreamlabs.deepfreeze.fabric.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(net.minecraft.server.level.ServerLevel.class)
public abstract class LevelNeighborsMixin {
 @Inject(method="blockUpdated",at=@At("HEAD")) private void deepfreeze$neighbors(BlockPos pos,Block block,CallbackInfo ci){Level level=(Level)(Object)this;com.smartstreamlabs.deepfreeze.gameplay.GameplayEvents.neighbors(level,pos);com.smartstreamlabs.deepfreeze.phase4.PlaylistHooks.changed(level,pos);}
}
