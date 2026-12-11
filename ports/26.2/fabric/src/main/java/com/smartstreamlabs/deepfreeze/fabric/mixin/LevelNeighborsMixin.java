package com.smartstreamlabs.deepfreeze.fabric.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(net.minecraft.server.level.ServerLevel.class)
public abstract class LevelNeighborsMixin {
 @Inject(method="updateNeighborsAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V",at=@At("HEAD")) private void deepfreeze$neighbors(BlockPos pos,Block block,net.minecraft.world.level.redstone.Orientation orientation,CallbackInfo ci){Level level=(Level)(Object)this;com.smartstreamlabs.deepfreeze.gameplay.GameplayEvents.neighbors(level,pos);com.smartstreamlabs.deepfreeze.phase4.PlaylistHooks.changed(level,pos);}
}
