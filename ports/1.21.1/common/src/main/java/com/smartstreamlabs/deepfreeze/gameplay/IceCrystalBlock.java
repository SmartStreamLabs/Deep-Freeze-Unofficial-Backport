package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** Vanilla cluster machinery supplies all six support/placement/fluid shapes. */
public final class IceCrystalBlock extends AmethystClusterBlock {
    public IceCrystalBlock(Properties p){super(7,3,p);}
    @Override public void onProjectileHit(Level level,BlockState state,net.minecraft.world.phys.BlockHitResult hit,net.minecraft.world.entity.projectile.Projectile projectile){}
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource random){if(random.nextInt(250)==0&&level.getBlockState(pos.below()).is(Blocks.PACKED_ICE))level.playLocalSound(pos.getX(),pos.getY(),pos.getZ(),GameplayContent.soundEvent("block.ice_crystal.ambient"),SoundSource.AMBIENT,1,1,false);}
}
