package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
import javax.annotation.Nullable;

/** Empty-fluid mob bucket: release the real entity without placing water. */
public final class SulfurBucketItem extends MobBucketItem {
    public SulfurBucketItem(Properties properties){super(Phase4Content.SULFUR_CUBE,()->Fluids.EMPTY,()->Phase4Content.sound("item.bucket.empty_sulfur_cube"),properties);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);BlockHitResult hit=getPlayerPOVHitResult(level,player,ClipContext.Fluid.NONE);
        if(hit.getType()!=HitResult.Type.BLOCK)return InteractionResultHolder.pass(stack);
        BlockPos target=hit.getBlockPos().relative(hit.getDirection());
        if(!level.mayInteract(player,hit.getBlockPos())||!player.mayUseItemAt(target,hit.getDirection(),stack))return InteractionResultHolder.fail(stack);
        if(!emptyContents(player,level,target,hit,stack))return InteractionResultHolder.fail(stack);
        checkExtraContent(player,level,stack,target);
        player.awardStat(Stats.ITEM_USED.get(this));return InteractionResultHolder.sidedSuccess(getEmptySuccessItem(stack,player),level.isClientSide);
    }
    @Override public boolean emptyContents(@Nullable Player player,Level level,BlockPos pos,@Nullable BlockHitResult hit,@Nullable ItemStack stack){playEmptySound(player,level,pos);return true;}
}
