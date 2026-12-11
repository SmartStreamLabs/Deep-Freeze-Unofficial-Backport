package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.core.particles.*;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;


public final class IceBall extends ThrowableItemProjectile {
    private static final ThreadLocal<IceBall> CURRENT_IMPACT=new ThreadLocal<>();
    public static IceBall currentImpact(){return CURRENT_IMPACT.get();}
    public IceBall(EntityType<? extends IceBall> type,Level level){super(type,level);}
    public IceBall(Level level,LivingEntity owner){super(GameplayContent.ICE_BALL_ENTITY.get(),owner,level,new net.minecraft.world.item.ItemStack(GameplayContent.ICE_BALL.get()));}
    public IceBall(Level level,double x,double y,double z){super(GameplayContent.ICE_BALL_ENTITY.get(),x,y,z,level,new net.minecraft.world.item.ItemStack(GameplayContent.ICE_BALL.get()));}
    protected Item getDefaultItem(){return GameplayContent.ICE_BALL.get();}
    // 26.1 already integrates gravity and drag before collision, matching the verified final reference.
    @Override protected double getDefaultGravity(){return 0.03;}
    public static int impactDamage(double speed){return Mth.ceil((float)Math.min(Integer.MAX_VALUE,Math.max(0,(float)speed*1.3F)));}
    @Override protected void onHitEntity(EntityHitResult hit){super.onHitEntity(hit);if(level().isClientSide())return;
        Entity target=hit.getEntity();boolean fresh=target instanceof LivingEntity living&&living.damageCooldownTime<=10;IceBall previous=CURRENT_IMPACT.get();boolean hurt;
        try{CURRENT_IMPACT.set(this);hurt=target.hurtServer((net.minecraft.server.level.ServerLevel)level(),damageSources().thrown(this,getOwner()),impactDamage(getDeltaMovement().length()));}finally{if(previous==null)CURRENT_IMPACT.remove();else CURRENT_IMPACT.set(previous);}
    }
    @Override protected void onHit(HitResult hit){super.onHit(hit);if(!level().isClientSide()){level().broadcastEntityEvent(this,(byte)3);if(!isSilent())level().playSound(null,hit.getLocation().x,hit.getLocation().y,hit.getLocation().z,GameplayContent.soundEvent("entity.ice_ball.break"),SoundSource.NEUTRAL,0.5F,0.4F/(random.nextFloat()*0.4F+0.8F));discard();}}
    @Override public void handleEntityEvent(byte event){if(event==3)for(int i=0;i<8;i++)level().addParticle(new ItemParticleOption(ParticleTypes.ITEM,net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(getItem())),getX(),getY(),getZ(),0,0,0);else super.handleEntityEvent(event);}
}
