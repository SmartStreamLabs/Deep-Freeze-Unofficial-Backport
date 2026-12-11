package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.*;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;

public final class Frostbite extends Zombie implements RangedAttackMob {
    private static final EntityDataAccessor<Boolean> CONVERTING=SynchedEntityData.defineId(Frostbite.class,EntityDataSerializers.BOOLEAN);
    private int immersion,conversion=-1;
    private boolean ranged;
    private boolean tickingZombieBase;
    public Frostbite(EntityType<? extends Frostbite> type,Level level){super(type,level);setPathfindingMalus(PathType.POWDER_SNOW,0);}
    public static AttributeSupplier.Builder attributes(){return Zombie.createAttributes().add(Attributes.MAX_HEALTH,24).add(Attributes.MOVEMENT_SPEED,0.21F);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(CONVERTING,false);}
    @Override protected void addBehaviourGoals(){
        goalSelector.addGoal(1,new BallAttackGoal());goalSelector.addGoal(2,new FrostMeleeGoal());goalSelector.addGoal(3,new RandomStrollGoal(this,1));
        targetSelector.addGoal(1,new HurtByTargetGoal(this).setAlertOthers(ZombifiedPiglin.class));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true,false));
        targetSelector.addGoal(3,new NearestAttackableTargetGoal<>(this,AbstractVillager.class,false));
        targetSelector.addGoal(3,new NearestAttackableTargetGoal<>(this,IronGolem.class,true));
        targetSelector.addGoal(5,new NearestAttackableTargetGoal<>(this,Turtle.class,10,true,false,Turtle.BABY_ON_LAND_SELECTOR));
    }
    @Override protected void populateDefaultEquipmentSlots(RandomSource r,DifficultyInstance difficulty){if(r.nextFloat()>0.75F)setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(GameplayContent.ICE_BALL.get()));}
    @Override protected boolean canReplaceCurrentItem(ItemStack next,ItemStack current,EquipmentSlot slot){if(next.is(GameplayContent.ICE_BALL.get()))return !current.is(GameplayContent.ICE_BALL.get());if(current.is(GameplayContent.ICE_BALL.get()))return false;return super.canReplaceCurrentItem(next,current,slot);}
    @Override public boolean doHurtTarget(net.minecraft.server.level.ServerLevel server,Entity target){boolean hit=super.doHurtTarget(server,target);if(hit&&target instanceof LivingEntity living)living.addEffect(new MobEffectInstance(GameplayContent.FREEZING.holder(),60),this);return hit;}
    public boolean isRangedMode(){return ranged;}
    public int minAttackInterval(){return switch(level().getDifficulty()){case EASY->60;case HARD->15;default->20;};}
    public int maxAttackInterval(){return switch(level().getDifficulty()){case EASY->60;case HARD->30;default->40;};}
    public boolean wantsRangedAttack(){
        LivingEntity target=getTarget();if(!getMainHandItem().is(GameplayContent.ICE_BALL.get())||target==null||!target.isAlive())return false;
        double d=distanceToSqr(target);if(d>256)return false;if(d>=(ranged?9:25))return true;
        if(inMeleeRange(target))return false;
        Path path=getNavigation().getPath();if(path==null)path=getNavigation().createPath(target,0);
        return path!=null&&path.getTarget().equals(target.blockPosition())&&!path.canReach();
    }
    public boolean inMeleeRange(LivingEntity target){net.minecraft.world.phys.AABB box=getBoundingBox();Entity vehicle=getVehicle();if(vehicle!=null){var mount=vehicle.getBoundingBox();box=new net.minecraft.world.phys.AABB(Math.min(box.minX,mount.minX),box.minY,Math.min(box.minZ,mount.minZ),Math.max(box.maxX,mount.maxX),box.maxY,Math.max(box.maxZ,mount.maxZ));}return box.inflate(Math.sqrt(2.04F)-0.6F,0,Math.sqrt(2.04F)-0.6F).intersects(target.getBoundingBox());}
    @Override public void performRangedAttack(LivingEntity target,float power){
        if(!level().isClientSide()){IceBall ball=new IceBall(level(),this);ball.setItem(getMainHandItem());double x=target.getX()-getX(),z=target.getZ()-getZ(),y=target.getY(1.0/3)-ball.getY();ball.shoot(x,y+Math.sqrt(x*x+z*z)*0.12,z,1.6F,14-level().getDifficulty().getId()*4);level().addFreshEntity(ball);}
        playSound(GameplayContent.soundEvent("entity.frostbite.throw"),1,0.4F/(random.nextFloat()*0.4F+0.8F));swingForAttack(InteractionHand.MAIN_HAND);
    }
    @Override public void makeStuckInBlock(BlockState state,Vec3 factor){if(!state.is(Blocks.POWDER_SNOW))super.makeStuckInBlock(state,factor);}
    @Override public boolean canFreeze(){return false;}
    @Override protected boolean convertsInWater(){return false;}
    @Override public boolean isUnderWaterConverting(){return !tickingZombieBase&&entityData.get(CONVERTING);}
    @Override public EntityDimensions getDefaultDimensions(Pose pose){return isBaby()?EntityDimensions.scalable(0.49F,0.98F).withEyeHeight(0.775F):super.getDefaultDimensions(pose);}
    @Override public void tick(){
        // The 1.20.1 superclass advances its private Drowned timer whenever this
        // virtual getter is true, even when convertsInWater() is false.
        tickingZombieBase=true;try{super.tick();}finally{tickingZombieBase=false;}
        if(!level().isClientSide()&&isAlive()&&!isNoAi()){
        if(isEyeInFluid(FluidTags.WATER)){if(conversion>=0){if(--conversion<0){Zombie zombie=convertTo(EntityTypes.ZOMBIE,ConversionParams.single(this,true,true),converted->{});if(zombie!=null)ConversionAttributes.initialize(zombie);if(zombie!=null&&!zombie.isSilent())level().playSound(null,zombie.blockPosition(),GameplayContent.soundEvent("entity.frostbite.converted_to_zombie"),net.minecraft.sounds.SoundSource.HOSTILE,2,level().getRandom().nextFloat()*0.1F+0.9F);}}else if(++immersion>=600){conversion=300;entityData.set(CONVERTING,true);}}
        else{immersion=-1;conversion=-1;entityData.set(CONVERTING,false);}
    }}
    @Override public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput nativeValues){CompoundTag tag=new CompoundTag();super.addAdditionalSaveData(nativeValues);tag.putInt("DrownedConversionTime",-1);tag.putInt("DeepFreezeImmersion",immersion);tag.putInt("DeepFreezeDrowning",conversion);com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.write(nativeValues,tag);}
    @Override public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput nativeValues){CompoundTag tag=com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.read(nativeValues);super.readAdditionalSaveData(nativeValues);immersion=tag.getIntOr("DeepFreezeImmersion",0);conversion=tag.contains("DeepFreezeDrowning")?tag.getIntOr("DeepFreezeDrowning",0):-1;entityData.set(CONVERTING,conversion>=0);}
    @Override protected SoundEvent getAmbientSound(){return GameplayContent.soundEvent("entity.frostbite.ambient");}
    @Override protected SoundEvent getHurtSound(DamageSource source){return GameplayContent.soundEvent("entity.frostbite.hurt");}
    @Override protected SoundEvent getDeathSound(){return GameplayContent.soundEvent("entity.frostbite.death");}
    @Override protected SoundEvent getStepSound(){return GameplayContent.soundEvent("entity.frostbite.step");}
    public static boolean checkSpawn(EntityType<Frostbite> type,ServerLevelAccessor level,EntitySpawnReason reason,BlockPos pos,RandomSource random){
        if(!Monster.checkMonsterSpawnRules(type,level,reason,pos,random))return false;
        BlockPos sky=pos.above();while(sky.getY()<level.getMaxY()+1&&level.getBlockState(sky).is(Blocks.POWDER_SNOW))sky=sky.above();
        return reason==EntitySpawnReason.SPAWNER||level.getBiome(pos).is(com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen.COLD_UNDERGROUND)||level.canSeeSky(sky.below());
    }
    private final class BallAttackGoal extends Goal {
        private int timer=-1;
        BallAttackGoal(){setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));}
        public boolean canUse(){return wantsRangedAttack();}
        public boolean canContinueToUse(){return wantsRangedAttack();}
        public boolean requiresUpdateEveryTick(){return true;}
        public void start(){ranged=true;setAggressive(true);}
        public void stop(){ranged=false;setAggressive(false);timer=-1;}
        public void tick(){LivingEntity t=getTarget();if(t==null)return;getNavigation().moveTo(t,1);getLookControl().setLookAt(t,30,30);double distance=Math.sqrt(distanceToSqr(t))/16;
            if(--timer==0){if(!getSensing().hasLineOfSight(t))return;performRangedAttack(t,(float)Math.max(0.1,Math.min(1,distance)));timer=(int)Math.floor(minAttackInterval()+distance*(maxAttackInterval()-minAttackInterval()));}
            else if(timer<0)timer=(int)Math.floor(minAttackInterval()+distance*(maxAttackInterval()-minAttackInterval()));
        }
    }
    private final class FrostMeleeGoal extends ZombieAttackGoal {
        private int cooldown;
        FrostMeleeGoal(){super(Frostbite.this,1,false);}
        @Override public void start(){super.start();cooldown=0;}
        @Override public void tick(){if(cooldown>0)cooldown--;super.tick();}
        @Override protected int getAttackInterval(){return 30;}
        @Override protected int getTicksUntilNextAttack(){return cooldown;}
        @Override protected void checkAndPerformAttack(LivingEntity target){if(inMeleeRange(target)&&cooldown==0){cooldown=30;swingForAttack(InteractionHand.MAIN_HAND);doHurtTarget((net.minecraft.server.level.ServerLevel)level(),target);}}
    }
}
