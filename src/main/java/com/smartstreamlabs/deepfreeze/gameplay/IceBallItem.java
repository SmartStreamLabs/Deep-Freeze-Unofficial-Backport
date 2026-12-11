package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class IceBallItem extends Item {
    public IceBallItem(Properties p){super(p);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        level.playSound(null,player.getX(),player.getY(),player.getZ(),GameplayContent.soundEvent("entity.ice_ball.throw"),SoundSource.PLAYERS,0.5F,0.4F/(level.random.nextFloat()*0.4F+0.8F));
        if(!level.isClientSide){IceBall ball=new IceBall(level,player);ball.setItem(stack);ball.shootFromRotation(player,player.getXRot(),player.getYRot(),0,1.5F,1);level.addFreshEntity(ball);}
        player.awardStat(Stats.ITEM_USED.get(this));if(!player.getAbilities().instabuild)stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
}
