package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;

public final class FreezingEffect extends MobEffect {
    public FreezingEffect(){super(MobEffectCategory.HARMFUL,0x9EEEEE);}
    @Override public boolean shouldApplyEffectTickThisTick(int duration,int amplifier){return true;}
    @Override public boolean applyEffectTick(net.minecraft.server.level.ServerLevel server,LivingEntity entity,int amplifier){
        if(entity.level().isClientSide() || !entity.canFreeze() || entity.isOnFire())return true;
        entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze(),entity.getTicksFrozen()+1));return true;
    }
}
