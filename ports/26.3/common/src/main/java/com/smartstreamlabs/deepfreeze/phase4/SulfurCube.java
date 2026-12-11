package com.smartstreamlabs.deepfreeze.phase4;
import net.minecraft.world.level.gamerules.GameRules;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.*;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.IShearable;
import javax.annotation.Nullable;
import java.util.*;

/** A neutral, ageable cube with passive block physics, not a reskinned Slime.
 * Numeric behavior specifications are verified in the final reference files.
 */
public final class SulfurCube extends AgeableMob implements Bucketable,IShearable {
    private static final EntityDataAccessor<Integer> SIZE=SynchedEntityData.defineId(SulfurCube.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> BODY=SynchedEntityData.defineId(SulfurCube.class,EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> FUSE=SynchedEntityData.defineId(SulfurCube.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BUCKET=SynchedEntityData.defineId(SulfurCube.class,EntityDataSerializers.BOOLEAN);
    public static final TagKey<Item> SWALLOWABLE=TagKey.create(Registries.ITEM,Identifier.fromNamespaceAndPath(Phase4Content.MOD,"sulfur_cube_swallowable"));
    public static final TagKey<Item> FOOD=TagKey.create(Registries.ITEM,Identifier.fromNamespaceAndPath(Phase4Content.MOD,"sulfur_cube_food"));
    public static final TagKey<DamageType> BODY_IMMUNITY=TagKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath(Phase4Content.MOD,"sulfur_cube_with_block_immune_to"));
    private static final TagKey<DamageType> NO_KNOCKBACK=TagKey.create(Registries.DAMAGE_TYPE,Identifier.fromNamespaceAndPath(Phase4Content.MOD,"no_knockback"));
    private List<SulfurArchetypes.Archetype> archetypes=List.of();
    private SulfurArchetypes.Archetype selected=SulfurArchetypes.DEFAULT;
    private boolean buoyant,hot,cold,wasGround,ageLocked,processingHit,explosionPush;
    private int pickupTimer,pushSoundCooldown,fuse=-1;
    private BlockPos lastEffectPosition;
    private DamageSource lastHit;
    private float lastHitDamage;
    public float squish,previousSquish,targetSquish;

    public SulfurCube(EntityType<? extends SulfurCube> type,Level level){super(type,level);CubeKnockbackAttribute.install(getAttributes());moveControl=new CubeMove();lookControl=new CubeLook();setSize(2,true);}
    public static AttributeSupplier.Builder attributes(){return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED,.4F).add(Attributes.MAX_HEALTH,8).add(Phase4Content.BOUNCINESS.holder()).add(Phase4Content.FRICTION.holder()).add(Phase4Content.AIR_DRAG.holder()).add(Phase4Content.EXPLOSION_RESISTANCE.holder());}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(SIZE,2);builder.define(BODY,ItemStack.EMPTY);builder.define(FUSE,-1);builder.define(BUCKET,false);}
    public int getSize(){return entityData.get(SIZE);}
    public ItemStack absorbed(){return entityData.get(BODY);}
    public boolean hasBlock(){return !absorbed().isEmpty();}
    public int fuse(){return fuse;}
    public boolean primed(){return fuse>=0;}
    public void setSize(int size,boolean resetHealth){int s=Mth.clamp(size,1,127);entityData.set(SIZE,s);getAttribute(Attributes.MAX_HEALTH).setBaseValue(4*s);getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.2F+.1F*s);refreshDimensions();if(resetHealth)setHealth(getMaxHealth());if(s==1&&!isBaby())setBaby(true);}
    @Override public EntityDimensions getDefaultDimensions(Pose pose){return getType().getDimensions().scale(getSize()).withEyeHeight(.175F*getSize());}
    @Override public void refreshDimensions(){double x=getX(),y=getY(),z=getZ();super.refreshDimensions();setPos(x,y,z);}
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(key.equals(SIZE)){refreshDimensions();setYRot(yHeadRot);yBodyRot=yHeadRot;}if(key.equals(FUSE))fuse=entityData.get(FUSE);}
    @Override protected void ageBoundaryReached(){if(!ageLocked&&!isBaby())setSize(2,true);}
    @Override public void aiStep(){int before=getAge();super.aiStep();if(ageLocked&&getAge()!=before)setAge(before);}
    @Nullable @Override public AgeableMob getBreedOffspring(ServerLevel l,AgeableMob partner){var child=Phase4Content.SULFUR_CUBE.get().create(l,EntitySpawnReason.BREEDING);if(child!=null)child.setSize(1,true);return child;}
    @Override protected void registerGoals(){goalSelector.addGoal(1,new LiquidGoal());goalSelector.addGoal(2,new Tempt());goalSelector.addGoal(3,new SearchItems());goalSelector.addGoal(4,new DirectionGoal());goalSelector.addGoal(5,new HopGoal());}

    public boolean absorb(ItemStack stack){
        if(isBaby()||primed()||!stack.is(SWALLOWABLE)||(!absorbed().isEmpty()&&absorbed().is(stack.getItem())))return false;
        if(!level().isClientSide()){if(hasBlock())spawnAtLocation((ServerLevel)level(),absorbed().copy(),getBbHeight()-.015625F*getSize());setAbsorbed(stack.copyWithCount(1));}
        playSound(Phase4Content.sound("entity.sulfur_cube.absorb"));return true;
    }
    public void setAbsorbed(ItemStack stack){
        for(var a:archetypes)for(var m:a.modifiers())getAttribute(m.attribute()).removeModifier(m.modifier());
        entityData.set(BODY,stack.isEmpty()?ItemStack.EMPTY:stack.copyWithCount(1));archetypes=SulfurArchetypes.matching(absorbed());selected=SulfurArchetypes.DEFAULT;buoyant=hot=cold=false;
        for(var a:archetypes){for(var m:a.modifiers())getAttribute(m.attribute()).addTransientModifier(m.modifier());selected=a;buoyant|=a.buoyant();hot|=a.hot();cold|=a.cold();}
        goalSelector.removeAllGoals(g->true);targetSelector.removeAllGoals(g->true);if(!hasBlock())registerGoals();else{setSpeed(0);setXxa(0);setZza(0);}
        getAttribute(Attributes.STEP_HEIGHT).setBaseValue(hasBlock()?0:.6F);if(!level().isClientSide()&&cold)freezeDisk();
    }
    @Override public boolean canPickUpLoot(){return !hasBlock();}
    @Override public boolean canHoldItem(ItemStack stack){return !isBaby()&&!hasBlock()&&stack.is(SWALLOWABLE);}
    @Override protected void pickUpItem(ServerLevel server,ItemEntity entity){if(pickupTimer<=0&&canHoldItem(entity.getItem())){onItemPickup(entity);ItemStack stack=entity.getItem();setAbsorbed(stack.split(1));entity.setItem(stack);playSound(Phase4Content.sound("entity.sulfur_cube.absorb"));take(entity,1);}}
    public boolean shearBlock(){if(!hasBlock()||primed())return false;ItemStack old=absorbed().copy();setAbsorbed(ItemStack.EMPTY);if(spawnAtLocation((ServerLevel)level(),old,getBbHeight()-.015625F*getSize())!=null){playSound(Phase4Content.sound("entity.sulfur_cube.eject"));pickupTimer=100;}return true;}
    @Override public boolean isShearable(@Nullable Player player,ItemStack item,Level l,BlockPos pos){return hasBlock()&&!primed();}
    @Override public List<ItemStack> onSheared(Player player,ItemStack item,Level level,BlockPos pos){if(!hasBlock()||primed())return List.of();ItemStack old=absorbed().copy();setAbsorbed(ItemStack.EMPTY);pickupTimer=100;playSound(Phase4Content.sound("entity.sulfur_cube.eject"));return List.of(old);}
    @Override protected InteractionResult mobInteract(Player player,InteractionHand hand){
        ItemStack held=player.getItemInHand(hand);
        if(isBaby()){
            if(held.is(FOOD)&&getAge()<0&&!ageLocked){if(!level().isClientSide()){if(!player.getAbilities().instabuild)held.shrink(1);ageUp((int)((-getAge()/20)*.1F),true);playSound(Phase4Content.sound("entity.small_sulfur_cube.eat"));}return InteractionResult.SUCCESS;}
            return super.mobInteract(player,hand);
        }else{
            if(primed())return InteractionResult.PASS;
            if(canExplode()&&(held.is(Items.FLINT_AND_STEEL)||held.is(Items.FIRE_CHARGE))){
                if(!level().isClientSide()&&!((ServerLevel)level()).getGameRules().get(Phase4Content.TNT_EXPLODES)){((ServerPlayer)player).sendOverlayMessage(net.minecraft.network.chat.Component.translatable("block.minecraft.tnt.disabled"));return InteractionResult.PASS;}
                if(!level().isClientSide()&&prime(false)){playSound(held.is(Items.FLINT_AND_STEEL)?SoundEvents.FLINTANDSTEEL_USE:SoundEvents.FIRECHARGE_USE);if(held.is(Items.FLINT_AND_STEEL))held.hurtAndBreak(1,player,hand==InteractionHand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND);else if(!player.getAbilities().instabuild)held.shrink(1);}
                return InteractionResult.SUCCESS;
            }
            if(held.is(Items.SHEARS)&&hasBlock()){if(!level().isClientSide()&&shearBlock()){held.hurtAndBreak(1,player,hand==InteractionHand.MAIN_HAND?EquipmentSlot.MAINHAND:EquipmentSlot.OFFHAND);gameEvent(GameEvent.SHEAR,player);}return InteractionResult.SUCCESS;}
            if(held.is(SWALLOWABLE)){if(absorb(held)){if(!level().isClientSide()&&!player.getAbilities().instabuild)held.shrink(1);gameEvent(GameEvent.ENTITY_INTERACT);return InteractionResult.SUCCESS;}return InteractionResult.PASS;}
        }
        if(held.is(Items.BUCKET)&&isAlive()){
            playSound(getPickupSound(),1,1);ItemStack filled=getBucketItemStack();saveToBucketTag(filled);player.setItemInHand(hand,ItemUtils.createFilledResult(held,player,filled,false));
            if(player instanceof ServerPlayer serverPlayer)net.minecraft.advancements.triggers.CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer,filled);
            dropLeash();discard();return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player,hand);
    }
    @Override public boolean fromBucket(){return entityData.get(BUCKET);}
    @Override public void setFromBucket(boolean value){entityData.set(BUCKET,value);}
    @Override public ItemStack getBucketItemStack(){return new ItemStack(Phase4Content.SULFUR_BUCKET.get());}
    @Override public SoundEvent getPickupSound(){return Phase4Content.sound("item.bucket.fill_sulfur_cube");}
    @Override public void saveToBucketTag(ItemStack bucket){Bucketable.saveDefaultDataToBucketTag(this,bucket);var tag=bucket.getOrDefault(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();tag.putInt("Age",getAge());tag.putBoolean("PersistenceRequired",isPersistenceRequired());tag.putBoolean("age_locked",ageLocked);if(hasBlock())tag.put("absorbed_block",com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.encodeItem(registryAccess(),absorbed()));bucket.set(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA,net.minecraft.world.item.component.CustomData.of(tag));}
    @Override public void loadFromBucketTag(CompoundTag tag){Bucketable.loadDefaultDataFromBucketTag(this,tag);if(tag.getBooleanOr("PersistenceRequired",false))setPersistenceRequired();setAge(tag.getIntOr("Age",0));ageLocked=tag.getBooleanOr("age_locked",false);setSize(isBaby()?1:2,false);setAbsorbed(tag.contains("absorbed_block")?com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.decodeItem(registryAccess(),com.smartstreamlabs.deepfreeze.registry.SaveFormats.item(tag.getCompoundOrEmpty("absorbed_block"))).orElse(ItemStack.EMPTY):ItemStack.EMPTY);}
    @Override public boolean requiresCustomPersistence(){return super.requiresCustomPersistence()||hasBlock()||fromBucket();}
    @Override public boolean canBeLeashed(){return hasBlock();}
    @Override public boolean isInLava(){return super.getFluidHeight(FluidTags.LAVA)>0;}
    // Native 26.1 fluid heights already measure from the actual feet Y.
    @Override public double getFluidJumpThreshold(){return getBbHeight()*.2;}
    public boolean canBreatheWithBlock(){return hasBlock()||super.canBreatheUnderwater();}
    @Override public boolean canFreeze(){return !hasBlock()&&super.canFreeze();}
    @Override public boolean causeFallDamage(double distance,float multiplier,DamageSource source){return hasBlock()?false:super.causeFallDamage(distance,multiplier,source);}
    @Override public SoundSource getSoundSource(){return SoundSource.NEUTRAL;}
    private SoundEvent sound(String action){return Phase4Content.sound((isBaby()?"entity.small_sulfur_cube.":"entity.sulfur_cube.")+action);}
    @Override protected SoundEvent getHurtSound(DamageSource source){return sound("hurt");}
    @Override protected SoundEvent getDeathSound(){return sound("death");}
    @Override protected float getSoundVolume(){return .4F*getSize();}
    @Override public float getVoicePitch(){return ((random.nextFloat()-random.nextFloat())*.2F+1)*(isBaby()?1.4F:.8F);}
    @Override protected void playStepSound(BlockPos pos,net.minecraft.world.level.block.state.BlockState state){if(!hasBlock())super.playStepSound(pos,state);}
    @Override protected int getBaseExperienceReward(ServerLevel server){return isBaby()?0:1+random.nextInt(2);}
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level,DifficultyInstance difficulty,EntitySpawnReason reason,@Nullable SpawnGroupData data){SpawnGroupData result=super.finalizeSpawn(level,difficulty,reason,data);setSize(isBaby()?1:2,true);return result;}
    @Override public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput nativeValues){CompoundTag tag=new CompoundTag();super.addAdditionalSaveData(nativeValues);tag.putInt("Size",getSize()-1);tag.putBoolean("wasOnGround",wasGround);tag.putInt("pickup_timer",pickupTimer);tag.putBoolean("from_bucket",fromBucket());tag.putInt("fuse",fuse);tag.putBoolean("age_locked",ageLocked);if(hasBlock())tag.put("absorbed_block",com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.encodeItem(registryAccess(),absorbed()));com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.write(nativeValues,tag);}
    @Override public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput nativeValues){CompoundTag tag=com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.read(nativeValues);setSize(tag.getIntOr("Size",0)+1,false);super.readAdditionalSaveData(nativeValues);wasGround=tag.getBooleanOr("wasOnGround",false);pickupTimer=tag.getIntOr("pickup_timer",0);ageLocked=tag.getBooleanOr("age_locked",false);setFromBucket(tag.getBooleanOr("from_bucket",false));setAbsorbed(tag.contains("absorbed_block")?com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.decodeItem(registryAccess(),com.smartstreamlabs.deepfreeze.registry.SaveFormats.item(tag.getCompoundOrEmpty("absorbed_block"))).orElse(ItemStack.EMPTY):ItemStack.EMPTY);fuse=tag.contains("fuse")?tag.getIntOr("fuse",0):-1;entityData.set(FUSE,fuse);}
    @Override protected void dropEquipment(ServerLevel server){super.dropEquipment(server);if(hasBlock()){if(!net.minecraft.world.item.enchantment.EnchantmentHelper.has(absorbed(),net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP))spawnAtLocation((ServerLevel)level(),absorbed().copy());entityData.set(BODY,ItemStack.EMPTY);}}
    @Override public void remove(RemovalReason reason){
        if(!level().isClientSide()&&getSize()>1&&isDeadOrDying()&&!primed()&&!isRemoved())for(int i=0;i<2;i++){
            var child=Phase4Content.SULFUR_CUBE.get().create(level(),EntitySpawnReason.TRIGGERED);if(child==null)continue;child.setSize(1,true);child.setBaby(true);child.setFromBucket(fromBucket());child.setNoAi(isNoAi());if(isPersistenceRequired())child.setPersistenceRequired();if(hasCustomName()){child.setCustomName(getCustomName());child.setCustomNameVisible(isCustomNameVisible());}
            float offset=getBbWidth()/2;child.snapTo(getX()+(i%2-.5F)*offset,getY()+.5,getZ()+(i/2-.5F)*offset,random.nextFloat()*360,0);level().addFreshEntity(child);
        }super.remove(reason);
    }

    public boolean canExplode(){return selected!=null&&selected.fuse()>=0&&isAlive()&&!primed();}
    public boolean prime(boolean imminent){if(!canExplode()||level().isClientSide()||!((ServerLevel)level()).getGameRules().get(Phase4Content.TNT_EXPLODES))return false;int ticks=selected.fuse();if(imminent)ticks=random.nextInt(ticks/4)+ticks/8;fuse=ticks;entityData.set(FUSE,ticks);setPermanentlyInvulnerable(true);playSound(SoundEvents.TNT_PRIMED);gameEvent(GameEvent.PRIME_FUSE);return true;}
    @Override public void tick(){
        if(fuse>0)fuse--;if(fuse==0&&selected!=null&&selected.fuse()>=0){if(!level().isClientSide()){dropLeash();dead=true;if(((ServerLevel)level()).getGameRules().get(Phase4Content.TNT_EXPLODES))level().explode(this,getX(),getY(.0625),getZ(),selected.explosionPower(),selected.explosionFire(),((ServerLevel)level()).getGameRules().get(GameRules.MOB_GRIEFING)?Level.ExplosionInteraction.TNT:Level.ExplosionInteraction.NONE);discard();}return;}
        if(!level().isClientSide()){if(canExplode()&&level().hasNeighborSignal(blockPosition()))prime(false);if(!Objects.equals(lastEffectPosition,blockPosition())){lastEffectPosition=blockPosition().immutable();if(cold)freezeDisk();}if(!isNoAi()){if(pickupTimer>0)pickupTimer--;if(pushSoundCooldown>0)pushSoundCooldown--;}}
        previousSquish=squish;squish+=(targetSquish-squish)*.5F;super.tick();
        if(onGround()&&!wasGround){float radius=getBbWidth();for(int i=0;i<getBbWidth()*32;i++){float angle=random.nextFloat()*(float)(Math.PI*2),d=random.nextFloat()*.5F+.5F;level().addParticle(Phase4Content.GOO.get(),getX()+Mth.sin(angle)*radius*d,getY(),getZ()+Mth.cos(angle)*radius*d,0,0,0);}playSound(hasBlock()?Phase4Content.sound("entity.sulfur_cube.bounce"):sound("squish"),getSoundVolume(),((random.nextFloat()-random.nextFloat())*.2F+1)/.8F);targetSquish=-.5F;}else if(!onGround()&&wasGround)targetSquish=1;
        wasGround=onGround();targetSquish*=.6F;lastHit=null;explosionPush=false;
    }
    public void freezeDisk(){
        if(!cold||!onGround()||isPassenger()||!(level() instanceof ServerLevel level)||!level.getGameRules().get(GameRules.MOB_GRIEFING))return;
        BlockPos center=blockPosition().below();var ice=Blocks.FROSTED_ICE.defaultBlockState();
        for(BlockPos p:BlockPos.betweenClosed(center.offset(-3,0,-3),center.offset(3,0,3))){
            double dx=p.getX()+.5-getX(),dz=p.getZ()+.5-getZ();if(dx*dx+dz*dz>=9||!level.hasChunkAt(p)||!level.getBlockState(p.above()).isAir()||!level.getBlockState(p).is(Blocks.WATER)||!level.getFluidState(p).isSource()||!level.isUnobstructed(ice,p,CollisionContext.empty()))continue;
            if(level.setBlockAndUpdate(p,ice))level.gameEvent(this,GameEvent.BLOCK_PLACE,p);
        }
    }
    @Override public boolean hurtServer(ServerLevel server,DamageSource source,float damage){
        lastHit=source;lastHitDamage=damage;processingHit=true;explosionPush=source.is(DamageTypeTags.IS_EXPLOSION);
        try{if(hasBlock()){
            if(canExplode()&&(source.is(DamageTypeTags.IS_FIRE)||source.getDirectEntity() instanceof AbstractArrow a&&a.isOnFire()||source.is(DamageTypeTags.IS_EXPLOSION)))prime(source.is(DamageTypeTags.IS_EXPLOSION));
            if(source.is(BODY_IMMUNITY)){if(!source.is(NO_KNOCKBACK)&&source.getEntity()!=null)knockback(.4,source.getEntity().getX()-getX(),source.getEntity().getZ()-getZ());return true;}
        }return super.hurtServer(server,source,damage);}finally{processingHit=false;}
    }
    public void knockback(double strength,double x,double z){
        if(!hasBlock()||selected==null||lastHit==null||lastHit.getEntity()==null){super.knockback(strength,x,z,lastHit==null?damageSources().generic():lastHit,lastHitDamage,processingHit);return;}
        Entity attacker=lastHit.getEntity();Vec3 aim=attacker.getLookAngle().normalize(),to=getBoundingBox().getCenter().subtract(attacker.getEyePosition()).normalize();
        double turn=Math.atan2(aim.x*to.z-aim.z*to.x,aim.x*to.x+aim.z*to.z)*1.6F,cos=Math.cos(turn),sin=Math.sin(turn);double nx=x*cos-z*sin,nz=x*sin+z*cos;
        Vec3 top=getBoundingBox().getCenter().add(0,getBbHeight()*.5F,0).subtract(attacker.getEyePosition()).normalize(),bottom=getBoundingBox().getCenter().add(0,-getBbHeight()*.5F,0).subtract(attacker.getEyePosition()).normalize();
        float factor=(float)Mth.clampedMap(aim.y,top.y,bottom.y,-1,1),transfer=factor*.5F,h=selected.horizontalPower()*(1-transfer),v=selected.verticalPower()*(1+transfer);
        Vec3 feet=position().subtract(attacker.position());double rotate=Math.atan2(-feet.y,feet.horizontalDistance())*-.8F;
        float rh=(float)(h*Math.cos(rotate)-v*Math.sin(rotate)),rv=(float)(h*Math.sin(rotate)+v*Math.cos(rotate));float ratio=Math.max(Math.abs(rh)/selected.horizontalPower(),Math.abs(rv)/selected.verticalPower());if(ratio>1){rh/=ratio;rv/=ratio;}
        float multiplier=Mth.sqrt(lastHitDamage)*(processingHit?1:(float)strength*.25F)*(float)(1-getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        Vec3 horizontal=new Vec3(nx,0,nz).normalize().scale(Mth.clamp(rh*multiplier*.4F,-128,128));setDeltaMovement(getDeltaMovement().add(-horizontal.x,Mth.clamp(rv*multiplier,-128,128)*1.2,-horizontal.z));needsSync=true;playSound(Phase4Content.sound(selected.hit()));
    }
    @Override public void push(double x,double y,double z){if(explosionPush&&hasBlock()){double scale=1-getAttributeValue(Phase4Content.EXPLOSION_RESISTANCE.holder());x*=scale;y*=scale;z*=scale;explosionPush=false;}super.push(x,y,z);}
    @Override public void playerTouch(Player player){
        super.playerTouch(player);if(!hasBlock())return;Entity pusher=player.isPassenger()?player.getRootVehicle():player;Vec3 direction=position().subtract(pusher.position());
        if(direction.horizontalDistance()>=1.3F||pusher.getY()>getY()+getBbHeight()||pusher.getY()+pusher.getBbHeight()<=getY())return;
        double resistance=Math.max(0,1-getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)),speed=Mth.clamp(PlayerMotion.speed(player).length()*2*(player.isPassenger()?.16F:.3F),0,.5);Vec3 h=new Vec3(direction.x,0,direction.z).normalize().scale(resistance);Vec3 impulse=new Vec3(h.x,onGround()?resistance*.3F:0,h.z).scale(speed);setDeltaMovement(getDeltaMovement().add(impulse));needsSync=true;
        if(selected!=null&&impulse.lengthSqr()>selected.pushThreshold()*selected.pushThreshold()&&pushSoundCooldown<=0){pushSoundCooldown=(int)(selected.pushCooldown()*20);playSound(Phase4Content.sound(selected.push()));}contact(player);
    }
    @Override protected void doPush(Entity other){super.doPush(other);contact(other);}
    private void contact(Entity other){if(hot&&!level().isClientSide()){DamageSource damage=new DamageSource(level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(Phase4Content.HOT_DAMAGE),other instanceof Player?this:null);other.hurt(damage,1);}}
    @Override public void jumpFromGround(){Vec3 old=getDeltaMovement();setDeltaMovement(old.x,getJumpPower(),old.z);needsSync=true;}

    private double effectiveGravity(){return effectiveGravity(getDeltaMovement().y);}
    private double effectiveGravity(double velocityY){return isNoGravity()?0:hasEffect(MobEffects.SLOW_FALLING)&&velocityY<=0?.01:.08;}
    private static float drag(float base,float modifier){return Mth.clamp(1-(1-base)*modifier,0,1);}
    @Override public void travel(Vec3 input){
        if(!hasBlock()){super.travel(input);return;}
        if(isInWater()||isInLava()){
            double immersionAtStart=getFluidHeight(isInWater()?FluidTags.WATER:FluidTags.LAVA);super.travel(Vec3.ZERO);if(buoyant){double immersion=immersionAtStart-getBbHeight()*.2+.2F*Mth.sin(tickCount*.4F);if(immersion>0)setDeltaMovement(getDeltaMovement().add(0,Math.min(1,immersion)*.04F,0));}return;
        }
        if(!isEffectiveAi()&&!isLocalInstanceAuthoritative())return;
        BlockPos below=getBlockPosBelowThatAffectsMyMovement();float ground=onGround()?drag(level().getBlockState(below).getFriction(level(),below,this),(float)getAttributeValue(Phase4Content.FRICTION.holder())):1;
        moveRelative(onGround()?getSpeed()*.21600002F/(ground*ground*ground):.02F,input);move(MoverType.SELF,getDeltaMovement());Vec3 motion=getDeltaMovement();double y=motion.y;
        if(hasEffect(MobEffects.LEVITATION))y+=(.05*(getEffect(MobEffects.LEVITATION).getAmplifier()+1)-y)*.2;else if(!isNoGravity())y-=effectiveGravity();
        float air=drag(.91F,(float)getAttributeValue(Phase4Content.AIR_DRAG.holder()));setDeltaMovement(motion.x*ground*air,y*air,motion.z*ground*air);calculateEntityAnimation(true);
    }
    @Override public void move(MoverType type,Vec3 requested){
        if(!hasBlock()||noPhysics){super.move(type,requested);return;}
        Vec3 velocity=getDeltaMovement(),before=position();super.move(type,requested);Vec3 actual=position().subtract(before),next=getDeltaMovement();double bounce=isSuppressingBounce()?0:getAttributeValue(Phase4Content.BOUNCINESS.holder());
        boolean hitX=!Mth.equal(actual.x,requested.x),hitZ=!Mth.equal(actual.z,requested.z),hitY=verticalCollision;
        double x=hitX?-velocity.x*bounce:next.x,z=hitZ?-velocity.z*bounce:next.z,y=next.y;boolean bounced=bounce>0&&(hitX||hitZ);
        if(hitY){double gravity=effectiveGravity(velocity.y),restitution=bounce;if(requested.y<0){Block floor=level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).getBlock();restitution=-velocity.y<=gravity||isSuppressingBounce()||floor==Blocks.HONEY_BLOCK?0:Math.max(restitution,floor==Blocks.SLIME_BLOCK?1:floor instanceof BedBlock?.66F:0);}
            if(restitution>0)bounced=true;double fraction=restitution>0&&velocity.y!=0?actual.y/velocity.y:0,air=drag(.91F,(float)getAttributeValue(Phase4Content.AIR_DRAG.holder()));y=(fraction*gravity-velocity.y)*Mth.lerp(fraction,1,air)*restitution;
        }setDeltaMovement(x,y,z);if(bounced&&!level().isClientSide())level().gameEvent(this,Phase4Content.BOUNCE.holder(),blockPosition());
    }
    private final class CubeLook extends LookControl {CubeLook(){super(SulfurCube.this);}@Override public void tick(){if(!hasBlock())super.tick();else{float close=getYRot()%90;if(close>=45)close-=90;if(close< -45)close+=90;setYRot(getYRot()-close);setYHeadRot(getYRot());}}}
    private final class CubeMove extends MoveControl {
        private float angle;private int delay;private boolean eager;
        CubeMove(){super(SulfurCube.this);angle=getYRot();}
        void direction(float value,boolean eager){angle=value;this.eager=eager;}
        void speed(double value){speedModifier=value;operation=Operation.MOVE_TO;}
        @Override public void tick(){if(hasBlock())return;setYRot(rotlerp(getYRot(),angle,90));yHeadRot=getYRot();yBodyRot=getYRot();if(operation!=Operation.MOVE_TO){setZza(0);return;}operation=Operation.WAIT;setSpeed((float)(speedModifier*getAttributeValue(Attributes.MOVEMENT_SPEED)));if(onGround()){if(delay--<=0){delay=10+random.nextInt(20);if(eager)delay/=3;getJumpControl().jump();playSound(sound("jump"),getSoundVolume(),getVoicePitch());}else{setXxa(0);setZza(0);setSpeed(0);}}}
    }
    private CubeMove cubeMove(){return (CubeMove)moveControl;}
    private final class HopGoal extends Goal {HopGoal(){setFlags(EnumSet.of(Flag.JUMP,Flag.MOVE));}public boolean canUse(){return !hasBlock()&&!isPassenger();}public void tick(){cubeMove().speed(1);}}
    private final class LiquidGoal extends Goal {LiquidGoal(){setFlags(EnumSet.of(Flag.JUMP,Flag.MOVE));getNavigation().setCanFloat(true);}public boolean canUse(){return !hasBlock()&&(isInWater()||isInLava());}public boolean requiresUpdateEveryTick(){return true;}public void tick(){if(random.nextFloat()<.8F)getJumpControl().jump();cubeMove().speed(1.2);}}
    private final class DirectionGoal extends Goal {private int timer;DirectionGoal(){setFlags(EnumSet.of(Flag.LOOK));}public boolean canUse(){return !hasBlock()&&(onGround()||isInWater()||isInLava()||hasEffect(MobEffects.LEVITATION));}public void tick(){if(--timer<=0){timer=adjustedTickDelay(40+random.nextInt(60));cubeMove().direction(random.nextInt(360),false);}}}
    private final class Tempt extends Goal {private Player target;private int cooldown;Tempt(){setFlags(EnumSet.of(Flag.LOOK));}private boolean held(Player p){return p.getMainHandItem().is(isBaby()?FOOD:SWALLOWABLE)||p.getOffhandItem().is(isBaby()?FOOD:SWALLOWABLE);}public boolean canUse(){if(hasBlock()||cooldown-->0)return false;target=level().getNearestPlayer(getX(),getY(),getZ(),8,p->p instanceof Player player&&!player.isSpectator()&&held(player));return target!=null;}public boolean canContinueToUse(){return target!=null&&target.isAlive()&&distanceToSqr(target)<64&&held(target)&&!hasBlock();}public void stop(){target=null;cooldown=reducedTickDelay(100);}public void tick(){lookAt(target,10,10);cubeMove().direction(getYRot(),true);if(distanceToSqr(target)<1)cubeMove().speed(0);}}
    private final class SearchItems extends Goal {private ItemEntity target;SearchItems(){setFlags(EnumSet.of(Flag.LOOK));}public boolean canUse(){if(hasBlock()||isBaby()||pickupTimer>0)return false;target=level().getEntitiesOfClass(ItemEntity.class,getBoundingBox().inflate(8),e->!e.hasPickUpDelay()&&e.isAlive()&&e.getItem().is(SWALLOWABLE)).stream().min(Comparator.comparingDouble(SulfurCube.this::distanceToSqr)).orElse(null);return target!=null;}public void tick(){if(target!=null){lookAt(target,10,10);cubeMove().direction(getYRot(),true);}}}
}
