package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.entity.EntityTypes;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.bus.api.*;

public final class GameplayEvents {
    public static final TagKey<EntityType<?>> BRITTLE_IMMUNE=TagKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath(GameplayContent.MOD,"does_not_break_brittle_ice"));
    public static final String COLD_TIME="deepfreezeColdTime",CONVERSION="deepfreezeConversionTime",SHAKING="deepfreezeConverting";
    @SubscribeEvent public static void immunity(MobEffectEvent.Applicable e){if(e.getEffectInstance().getEffect().is(GameplayContent.FREEZING.getId())&&e.getEntity().getType().builtInRegistryHolder().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES))e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);}
    @SubscribeEvent public static void applied(MobEffectEvent.Added e){if(!e.getEntity().level().isClientSide()&&e.getEffectInstance().getEffect().is(GameplayContent.FREEZING.getId())&&e.getOldEffectInstance()==null&&!e.getEntity().isSilent())e.getEntity().playSound(GameplayContent.soundEvent("event.mob_effect.freezing"),1,1);}
    @SubscribeEvent public static void iceBallKnockback(LivingKnockBackEvent e){IceBall ball=IceBall.currentImpact();if(ball!=null){e.setRatioX(-ball.getDeltaMovement().x);e.setRatioZ(-ball.getDeltaMovement().z);}}
    @SubscribeEvent public static void freezeDamage(LivingIncomingDamageEvent e){if(e.getSource().is(net.minecraft.world.damagesource.DamageTypes.FREEZE)&&e.getEntity().hasEffect(GameplayContent.FREEZING.holder())){if(e.getEntity().isOnFire())e.setCanceled(true);else e.setAmount(e.getAmount()*1.5F);}}
    public static void tickCold(Zombie zombie){
        if(zombie.level().isClientSide()||(zombie.getType()!=EntityTypes.ZOMBIE&&zombie.getType()!=EntityTypes.HUSK&&zombie.getType()!=EntityTypes.DROWNED)||!zombie.isAlive()||zombie.isNoAi())return;
        var data=zombie.getPersistentData();boolean leather=false;for(EquipmentSlot slot:EquipmentSlot.values())if(slot.getType()==EquipmentSlot.Type.HUMANOID_ARMOR&&zombie.getItemBySlot(slot).is(ItemTags.FREEZE_IMMUNE_WEARABLES)){leather=true;break;}
        boolean afflicted=zombie.isInPowderSnow&&!leather;
        if(!afflicted){data.putInt(COLD_TIME,-1);if(data.getBooleanOr(SHAKING,false)){data.putBoolean(SHAKING,false);data.remove(CONVERSION);ConversionSync.send(zombie,false);}return;}
        if(data.getBooleanOr(SHAKING,false)){
            int remaining=data.getIntOr(CONVERSION,0)-1;data.putInt(CONVERSION,remaining);
            if(remaining<0){boolean drowned=zombie.getType()==EntityTypes.DROWNED;Zombie replacement=drowned?zombie.convertTo(EntityTypes.ZOMBIE,ConversionParams.single(zombie,true,true),converted->{}):zombie.convertTo(GameplayContent.FROSTBITE.get(),ConversionParams.single(zombie,true,true),converted->{});if(replacement!=null)ConversionAttributes.initialize(replacement);if(replacement!=null&&!replacement.isSilent())replacement.level().playSound(null,replacement.blockPosition(),GameplayContent.soundEvent(drowned?"entity.drowned.converted_to_zombie":"entity.zombie.converted_to_frostbite"),net.minecraft.sounds.SoundSource.HOSTILE,2,replacement.level().getRandom().nextFloat()*0.1F+0.9F);}
        }else{int exposure=data.contains(COLD_TIME)?data.getIntOr(COLD_TIME,0)+1:1;data.putInt(COLD_TIME,exposure);if(exposure>=140){data.putBoolean(SHAKING,true);data.putInt(CONVERSION,300);ConversionSync.send(zombie,true);}}
    }
    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking e){if(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer player){if(e.getTarget().getPersistentData().getBooleanOr(SHAKING,false))ConversionSync.sendTo(player,e.getTarget(),true);if(e.getTarget() instanceof LivingEntity living)FreezingParticleSync.tracking(player,living);}}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)ConversionSync.paletteTo(player,FreezingParticleSync.snapshot(player));}
    public static void freezeWater(Level level,BlockPos pos){if(!level.hasChunkAt(pos)||!level.getBlockState(pos).is(Blocks.WATER))return;for(Direction side:Direction.Plane.HORIZONTAL){BlockPos adjacent=pos.relative(side);if(level.hasChunkAt(adjacent)&&level.getBlockState(adjacent).is(Blocks.BLUE_ICE)){level.setBlockAndUpdate(pos,GameplayContent.BRITTLE_ICE.get().defaultBlockState());return;}}}
    @SubscribeEvent public static void neighbors(BlockEvent.NeighborNotifyEvent e){if(e.getLevel().isClientSide())return;Level level=(Level)e.getLevel();BlockState state=level.getBlockState(e.getPos());if(state.is(Blocks.WATER))freezeWater(level,e.getPos());else if(state.is(Blocks.BLUE_ICE))for(Direction side:Direction.Plane.HORIZONTAL)freezeWater(level,e.getPos().relative(side));}
    private GameplayEvents(){}
}
