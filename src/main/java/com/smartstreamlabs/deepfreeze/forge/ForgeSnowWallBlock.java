package com.smartstreamlabs.deepfreeze.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;

/** 1.20.1 includes #walls in mineable/pickaxe; 26.4 explicitly lists only stone/ice walls.
 * Use snow's tool rules locally, preserving other mods' walls and the global wall tag.
 */
final class ForgeSnowWallBlock extends ForgeDecorativeWallBlock {
    ForgeSnowWallBlock(BlockBehaviour.Properties properties) { super(properties); }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        return ForgeHooks.isCorrectToolForDrops(Blocks.SNOW_BLOCK.defaultBlockState(), player);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness == -1.0F) return 0.0F;
        // Retains tool tiers, Efficiency, Haste, Mining Fatigue, water/air penalties and
        // Forge's dig-speed hooks; the effective material is vanilla snow, not stone.
        float digSpeed = player.getDigSpeed(Blocks.SNOW_BLOCK.defaultBlockState(), pos);
        return digSpeed / hardness / (canHarvestBlock(state, level, pos, player) ? 30.0F : 100.0F);
    }
}
