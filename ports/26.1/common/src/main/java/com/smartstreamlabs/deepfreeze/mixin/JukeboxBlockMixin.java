package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import com.smartstreamlabs.deepfreeze.phase4.PlaylistHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(JukeboxBlock.class)
public abstract class JukeboxBlockMixin extends BaseEntityBlock {
 protected JukeboxBlockMixin(BlockBehaviour.Properties properties){super(properties);}
 @Inject(method="createBlockStateDefinition",at=@At("TAIL"))
 private void deepfreeze$property(StateDefinition.Builder<Block,BlockState> builder,CallbackInfo ci){PlaylistHooks.addProperty(builder);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext context){return PlaylistHooks.placement((JukeboxBlock)(Object)this,context);}
 @Override protected BlockState updateShape(BlockState state,net.minecraft.world.level.LevelReader level,net.minecraft.world.level.ScheduledTickAccess ticks,BlockPos pos,Direction side,BlockPos other,BlockState neighbor,net.minecraft.util.RandomSource random){return PlaylistHooks.update(state,level,pos);}
 @Inject(method="getTicker",at=@At("HEAD"),cancellable=true)
 @SuppressWarnings("unchecked") private <T extends BlockEntity> void deepfreeze$empty(Level level,BlockState state,BlockEntityType<T> type,CallbackInfoReturnable<BlockEntityTicker<T>> ci){var ticker=PlaylistHooks.emptyTicker(level,state,type);if(ticker!=null)ci.setReturnValue((BlockEntityTicker<T>)ticker);}
}
