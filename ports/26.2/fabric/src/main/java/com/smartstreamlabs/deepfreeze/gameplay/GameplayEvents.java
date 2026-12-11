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
public final class GameplayEvents {
    public static final TagKey<EntityType<?>> BRITTLE_IMMUNE=TagKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath(GameplayContent.MOD,"does_not_break_brittle_ice"));
    public static final String COLD_TIME="deepfreezeColdTime",CONVERSION="deepfreezeConversionTime",SHAKING="deepfreezeConverting";
    public static boolean immune(net.minecraft.world.entity.LivingEntity entity,MobEffectInstance effect){return effect.getEffect().is(GameplayContent.FREEZING.getId())&&entity.getType().builtInRegistryHolder().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES);}
    public static void applied(net.minecraft.world.entity.LivingEntity entity,MobEffectInstance effect){if(!entity.level().isClientSide()&&effect.getEffect().is(GameplayContent.FREEZING.getId())&&!entity.isSilent())entity.playSound(GameplayContent.soundEvent("event.mob_effect.freezing"),1,1);}
    public static double directionX(double original){IceBall ball=IceBall.currentImpact();return ball==null?com.smartstreamlabs.deepfreeze.phase4.IceInteractions.directionX(original):-ball.getDeltaMovement().x;}
public static double directionZ(double original){IceBall ball=IceBall.currentImpact();return ball==null?com.smartstreamlabs.deepfreeze.phase4.IceInteractions.directionZ(original):-ball.getDeltaMovement().z;}
    public static float freezeDamage(LivingEntity entity,net.minecraft.world.damagesource.DamageSource source,float amount){return source.is(net.minecraft.world.damagesource.DamageTypes.FREEZE)&&entity.hasEffect(GameplayContent.FREEZING.holder())?amount*1.5F:amount;}
    public static void tickCold(Zombie zombie){
        if(zombie.level().isClientSide()||(zombie.getType()!=EntityTypes.ZOMBIE&&zombie.getType()!=EntityTypes.HUSK&&zombie.getType()!=EntityTypes.DROWNED)||!zombie.isAlive()||zombie.isNoAi())return;
        var data=com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(zombie);boolean leather=false;for(EquipmentSlot slot:EquipmentSlot.values())if(slot.getType()==EquipmentSlot.Type.HUMANOID_ARMOR&&zombie.getItemBySlot(slot).is(ItemTags.FREEZE_IMMUNE_WEARABLES)){leather=true;break;}
        boolean afflicted=zombie.isInPowderSnow&&!leather;
        if(!afflicted){data.putInt(COLD_TIME,-1);if(data.getBooleanOr(SHAKING,false)){data.putBoolean(SHAKING,false);data.remove(CONVERSION);ConversionSync.send(zombie,false);}return;}
        if(data.getBooleanOr(SHAKING,false)){
            int remaining=data.getIntOr(CONVERSION,0)-1;data.putInt(CONVERSION,remaining);
            if(remaining<0){boolean drowned=zombie.getType()==EntityTypes.DROWNED;Zombie replacement=drowned?zombie.convertTo(EntityTypes.ZOMBIE,net.minecraft.world.entity.ConversionParams.single(zombie,true,true),converted->{}):zombie.convertTo(GameplayContent.FROSTBITE.get(),net.minecraft.world.entity.ConversionParams.single(zombie,true,true),converted->{});if(replacement!=null)ConversionAttributes.initialize(replacement);if(replacement!=null&&!replacement.isSilent())replacement.level().playSound(null,replacement.blockPosition(),GameplayContent.soundEvent(drowned?"entity.drowned.converted_to_zombie":"entity.zombie.converted_to_frostbite"),net.minecraft.sounds.SoundSource.HOSTILE,2,replacement.level().getRandom().nextFloat()*0.1F+0.9F);}
        }else{int exposure=data.contains(COLD_TIME)?data.getIntOr(COLD_TIME,0)+1:1;data.putInt(COLD_TIME,exposure);if(exposure>=140){data.putBoolean(SHAKING,true);data.putInt(CONVERSION,300);ConversionSync.send(zombie,true);}}
    }
    public static void tracking(net.minecraft.world.entity.Entity target,net.minecraft.server.level.ServerPlayer player){if(com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(target).getBooleanOr(SHAKING,false))ConversionSync.sendTo(player,target,true);if(target instanceof LivingEntity living)FreezingParticleSync.tracking(player,living);}
    public static void login(net.minecraft.server.level.ServerPlayer player){ConversionSync.paletteTo(player,FreezingParticleSync.snapshot(player));}
    public static void freezeWater(Level level,BlockPos pos){if(!level.hasChunkAt(pos)||!level.getBlockState(pos).is(Blocks.WATER))return;for(Direction side:Direction.Plane.HORIZONTAL){BlockPos adjacent=pos.relative(side);if(level.hasChunkAt(adjacent)&&level.getBlockState(adjacent).is(Blocks.BLUE_ICE)){level.setBlockAndUpdate(pos,GameplayContent.BRITTLE_ICE.get().defaultBlockState());return;}}}
    public static void neighbors(Level level,BlockPos pos){if(level.isClientSide())return;BlockState state=level.getBlockState(pos);if(state.is(Blocks.WATER))freezeWater(level,pos);else if(state.is(Blocks.BLUE_ICE))for(Direction side:Direction.Plane.HORIZONTAL)freezeWater(level,pos.relative(side));}
    public static void install(){
 net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents.START_TRACKING.register(GameplayEvents::tracking);
 net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->login(handler.player));
 net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents.LOAD.register((server,level)->{com.smartstreamlabs.deepfreeze.compat.TerralithClimateCompatibility.load(level);com.smartstreamlabs.deepfreeze.worldgen.IceClimateParity.load(level);});
 net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->com.smartstreamlabs.deepfreeze.phase4.PlayerMotion.logout(handler.player));
 }
    private GameplayEvents(){}
}
