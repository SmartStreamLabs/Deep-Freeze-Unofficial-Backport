package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Local vanilla operation adapters; no scheduler or world-scanning service. */
public final class IceInteractions {
    public static final TagKey<Block> AMBIENT_ICE=TagKey.create(Registries.BLOCK,new ResourceLocation(Phase4Content.MOD,"triggers_ambient_ice_block_sounds"));
    public static final TagKey<Item> ZERO_KNOCKBACK=TagKey.create(Registries.ITEM,new ResourceLocation(Phase4Content.MOD,"knocks_back_players_even_with_zero_damage"));
    private static final ThreadLocal<Snowball> IMPACT=new ThreadLocal<>();
    private static final ThreadLocal<Boolean> BLOCKED_IMPACT=new ThreadLocal<>();
    public static int bounceFrequency(GameEvent event){return Phase4Content.BOUNCE.isPresent()&&event==Phase4Content.BOUNCE.get()?2:-1;}
    public static boolean ambientEligible(Level level,BlockPos pos){
        if(!level.getBlockState(pos.below()).is(Blocks.WATER)||!level.getBlockState(pos.above()).isAir())return false;
        BlockPos.MutableBlockPos check=new BlockPos.MutableBlockPos();
        for(Direction side:Direction.Plane.HORIZONTAL)for(int distance=1;distance<=8;distance++)if(!level.getBlockState(check.setWithOffset(pos,side.getStepX()*distance,0,side.getStepZ()*distance)).is(AMBIENT_ICE))return false;
        return true;
    }
    public static void ambient(BlockState state,Level level,BlockPos pos,RandomSource random){if(random.nextInt(10000)==0&&ambientEligible(level,pos))level.playLocalSound(pos.getX(),pos.getY(),pos.getZ(),Phase4Content.sound("block.ice.ambient"),SoundSource.AMBIENT,1,1,false);}
    public static void frostedPlaced(BlockState state,Level level,BlockPos pos,BlockState old){level.scheduleTick(pos,Blocks.FROSTED_ICE,Mth.nextInt(level.random,60,120));}
    public static void ageChanged(BlockState original,Level level,BlockPos pos){if(original.getValue(FrostedIceBlock.AGE)<3)level.gameEvent(GameEvent.BLOCK_CHANGE,pos,GameEvent.Context.of(original));}
    public static void melting(BlockState state,Level level,BlockPos pos){level.gameEvent(GameEvent.BLOCK_DESTROY,pos,GameEvent.Context.of(state));}
    public static boolean forbidFrostWalker(LivingEntity entity,Level level){return entity.isPassenger()||entity instanceof Mob&&!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);}
    @SubscribeEvent public static void frostWalkerHotImmunity(net.minecraftforge.event.entity.living.LivingAttackEvent event){if(event.getSource().is(Phase4Content.HOT_DAMAGE)&&net.minecraft.world.item.enchantment.EnchantmentHelper.hasFrostWalker(event.getEntity()))event.setCanceled(true);}
    public static void frostWalker(LivingEntity entity,Level level,BlockPos center,int enchantmentLevel){
        if(!entity.onGround()||forbidFrostWalker(entity,level))return;
        int radius=Math.min(16,Math.max(0,2+enchantmentLevel));BlockState ice=Blocks.FROSTED_ICE.defaultBlockState();
        for(BlockPos pos:BlockPos.betweenClosed(center.offset(-radius,-1,-radius),center.offset(radius,-1,radius))){
            double dx=pos.getX()+.5-entity.getX(),dz=pos.getZ()+.5-entity.getZ();
            if(dx*dx+dz*dz>=radius*radius||!level.hasChunkAt(pos)||!level.getBlockState(pos.above()).isAir()||!level.getBlockState(pos).is(Blocks.WATER)||!level.getFluidState(pos).isSource()||!level.isUnobstructed(ice,pos,net.minecraft.world.phys.shapes.CollisionContext.empty()))continue;
            if(net.minecraftforge.event.ForgeEventFactory.onBlockPlace(entity,net.minecraftforge.common.util.BlockSnapshot.create(level.dimension(),level,pos),Direction.UP))continue;
            if(level.setBlockAndUpdate(pos,ice))level.gameEvent(entity,net.minecraft.world.level.gameevent.GameEvent.BLOCK_PLACE,pos);
        }
    }
    /** Change only the Player's zero comparison, retaining original damage and all protections. */
    public static float comparisonAmount(float damage,DamageSource source){return damage==0&&source.getDirectEntity() instanceof Snowball snow&&snow.getItem().is(ZERO_KNOCKBACK)?Float.MIN_VALUE:damage;}
    /** The new hot-contact type suppresses the complete legacy knockback branch, including its direction packet. */
    public static boolean skipLegacyKnockback(DamageSource source,TagKey<net.minecraft.world.damagesource.DamageType> originalTag){return source.is(originalTag)||source.is(Phase4Content.HOT_DAMAGE);}
    public static boolean snowballHit(Entity target,DamageSource source,float damage,Snowball ball){Snowball previous=IMPACT.get();Boolean previousBlocked=BLOCKED_IMPACT.get();boolean blocked=target instanceof LivingEntity living&&living.isDamageSourceBlocked(source);IMPACT.set(ball);BLOCKED_IMPACT.set(blocked);try{boolean result=target.hurt(source,damage);if(result&&!blocked&&source.getEntity()==null&&target instanceof LivingEntity living){living.knockback(.4F,-ball.getDeltaMovement().x,-ball.getDeltaMovement().z);living.indicateDamage(-ball.getDeltaMovement().x,-ball.getDeltaMovement().z);}return result;}finally{if(previous==null)IMPACT.remove();else IMPACT.set(previous);if(previousBlocked==null)BLOCKED_IMPACT.remove();else BLOCKED_IMPACT.set(previousBlocked);}}
    @SubscribeEvent public static void snowballDirection(LivingKnockBackEvent event){Snowball ball=IMPACT.get();if(ball!=null){if(Boolean.TRUE.equals(BLOCKED_IMPACT.get()))event.setCanceled(true);else{event.setRatioX(-ball.getDeltaMovement().x);event.setRatioZ(-ball.getDeltaMovement().z);}}}
    public static void changedRecord(Level level,GameEvent event,BlockPos pos,GameEvent.Context context){if(!level.getBlockState(pos).getValue(JukeboxBlock.HAS_RECORD)||!PlaylistHooks.enabled(level,pos))level.gameEvent(event,pos,context);}
    private IceInteractions(){}
}
