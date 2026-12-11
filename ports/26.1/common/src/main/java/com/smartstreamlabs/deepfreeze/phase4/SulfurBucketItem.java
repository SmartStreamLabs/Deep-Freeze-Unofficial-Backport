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
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);BlockHitResult hit=getPlayerPOVHitResult(level,player,ClipContext.Fluid.NONE);
        if(hit.getType()!=HitResult.Type.BLOCK)return InteractionResult.PASS;
        BlockPos target=hit.getBlockPos().relative(hit.getDirection());
        if(!level.mayInteract(player,hit.getBlockPos())||!player.mayUseItemAt(target,hit.getDirection(),stack))return InteractionResult.FAIL;
        if(!emptyContents(player,level,target,hit,stack))return InteractionResult.FAIL;
        checkExtraContent(player,level,stack,target);
        player.awardStat(Stats.ITEM_USED.get(this));return InteractionResult.SUCCESS.heldItemTransformedTo(getEmptySuccessItem(stack,player));
    }
    public boolean emptyContents(@Nullable net.minecraft.world.entity.LivingEntity player,Level level,BlockPos pos,@Nullable BlockHitResult hit,@Nullable ItemStack stack){playEmptySound(player,level,pos);return true;}
    @Override public boolean emptyContents(@Nullable net.minecraft.world.entity.LivingEntity player,Level level,BlockPos pos,@Nullable BlockHitResult hit){return emptyContents(player,level,pos,hit,null);}
    @Override public void checkExtraContent(@Nullable net.minecraft.world.entity.LivingEntity player,Level level,ItemStack stack,BlockPos pos){
        if(level instanceof net.minecraft.server.level.ServerLevel server){
            SulfurCube cube=Phase4Content.SULFUR_CUBE.get().spawn(server,stack,player,pos,net.minecraft.world.entity.EntitySpawnReason.BUCKET,true,false);
            if(cube!=null){cube.loadFromBucketTag(stack.getOrDefault(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag());cube.setFromBucket(true);}
            server.gameEvent(player,net.minecraft.world.level.gameevent.GameEvent.ENTITY_PLACE,pos);
        }
    }
    @Override protected void playEmptySound(@Nullable net.minecraft.world.entity.LivingEntity player,LevelAccessor level,BlockPos pos){level.playSound(player,pos,Phase4Content.sound("item.bucket.empty_sulfur_cube"),net.minecraft.sounds.SoundSource.NEUTRAL,1,1);}
}
