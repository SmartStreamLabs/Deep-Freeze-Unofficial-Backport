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
public final class SulfurBucketItem extends BucketItem {
    public SulfurBucketItem(Properties properties){super(Fluids.EMPTY,properties);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);BlockHitResult hit=getPlayerPOVHitResult(level,player,ClipContext.Fluid.NONE);
        if(hit.getType()!=HitResult.Type.BLOCK)return InteractionResultHolder.pass(stack);
        BlockPos target=hit.getBlockPos().relative(hit.getDirection());
        if(!level.mayInteract(player,hit.getBlockPos())||!player.mayUseItemAt(target,hit.getDirection(),stack))return InteractionResultHolder.fail(stack);
        if(!emptyContents(player,level,target,hit,stack))return InteractionResultHolder.fail(stack);
        checkExtraContent(player,level,stack,target);
        player.awardStat(Stats.ITEM_USED.get(this));return InteractionResultHolder.sidedSuccess(getEmptySuccessItem(stack,player),level.isClientSide);
    }
    public boolean emptyContents(@Nullable Player player,Level level,BlockPos pos,@Nullable BlockHitResult hit,@Nullable ItemStack stack){playEmptySound(player,level,pos);return true;}
    @Override public boolean emptyContents(@Nullable Player player,Level level,BlockPos pos,@Nullable BlockHitResult hit){return emptyContents(player,level,pos,hit,null);}
    @Override public void checkExtraContent(@Nullable Player player,Level level,ItemStack stack,BlockPos pos){
        if(level instanceof net.minecraft.server.level.ServerLevel server){
            SulfurCube cube=Phase4Content.SULFUR_CUBE.get().spawn(server,stack,player,pos,net.minecraft.world.entity.MobSpawnType.BUCKET,true,false);
            if(cube!=null){cube.loadFromBucketTag(stack.getOrDefault(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag());cube.setFromBucket(true);}
            server.gameEvent(player,net.minecraft.world.level.gameevent.GameEvent.ENTITY_PLACE,pos);
        }
    }
    @Override protected void playEmptySound(@Nullable Player player,LevelAccessor level,BlockPos pos){level.playSound(player,pos,Phase4Content.sound("item.bucket.empty_sulfur_cube"),net.minecraft.sounds.SoundSource.NEUTRAL,1,1);}
}
