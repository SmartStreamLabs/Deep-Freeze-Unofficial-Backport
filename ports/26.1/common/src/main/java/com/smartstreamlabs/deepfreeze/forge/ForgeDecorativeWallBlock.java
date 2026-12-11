package com.smartstreamlabs.deepfreeze.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;

/** Local adaptation of 26.4's honey wall-cover fix (MC-312844).
 * Honey is the sole vanilla member of 26.4's wall_side_shape_override tag.
 * Its full outline covers connected sides, unlike its inset collision shape.
 */
class ForgeDecorativeWallBlock extends WallBlock {
    ForgeDecorativeWallBlock(BlockBehaviour.Properties properties) { super(properties); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return honeyCover(super.getStateForPlacement(context), context.getLevel(), context.getClickedPos());
    }

    @Override
    public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighbor, net.minecraft.util.RandomSource random) {
        return honeyCover(super.updateShape(state,level,ticks,pos,direction,neighborPos,neighbor,random), level, pos);
    }

    private BlockState honeyCover(BlockState state, BlockGetter level, BlockPos pos) {
        if (state == null || !level.getBlockState(pos.above()).is(Blocks.HONEY_BLOCK)) return state;
        boolean north = state.getValue(NORTH) != WallSide.NONE;
        boolean east = state.getValue(EAST) != WallSide.NONE;
        boolean south = state.getValue(SOUTH) != WallSide.NONE;
        boolean west = state.getValue(WEST) != WallSide.NONE;
        boolean post = (!north && !east && !south && !west) || north != south || east != west;
        return state.setValue(NORTH, north ? WallSide.TALL : WallSide.NONE)
            .setValue(EAST, east ? WallSide.TALL : WallSide.NONE)
            .setValue(SOUTH, south ? WallSide.TALL : WallSide.NONE)
            .setValue(WEST, west ? WallSide.TALL : WallSide.NONE).setValue(UP, post);
    }
}
