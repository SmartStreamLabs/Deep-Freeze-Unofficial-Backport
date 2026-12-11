package com.smartstreamlabs.deepfreeze.gameplay;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import java.util.Arrays;

/** Old clients only synchronize a blended potion color. Send a compact replacement
 * palette when it changes, only for entities affected by Freezing. */
public final class FreezingParticleSync {
    public static final String ACTIVE="deepfreezeParticleActive",COLORS="deepfreezeParticleColors",AMBIENT="deepfreezeParticleAmbient";
    public static ConversionSync.Palette snapshot(LivingEntity e){
        boolean active=e.hasEffect(GameplayContent.FREEZING.holder());
        int[] colors=active?e.getActiveEffects().stream().filter(x->x.isVisible()).mapToInt(x->x.getEffect().is(GameplayContent.FREEZING.getId())?-1:x.getEffect().value().getColor()).toArray():new int[0];
        boolean ambient=e.getActiveEffects().stream().allMatch(x->x.isAmbient());
        return new ConversionSync.Palette(e.getId(),active,ambient,colors);
    }
    public static void apply(LivingEntity e,ConversionSync.Palette p){var data=com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(e);if(!p.active()){data.remove(ACTIVE);data.remove(COLORS);data.remove(AMBIENT);return;}data.putBoolean(ACTIVE,true);data.putBoolean(AMBIENT,p.ambient());data.putIntArray(COLORS,p.colors());}
    public static void changed(LivingEntity e){if(e.level().isClientSide())return;var data=com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(e);if(!e.hasEffect(GameplayContent.FREEZING.holder())&&!data.getBooleanOr(ACTIVE,false))return;var p=snapshot(e);if(p.active()==data.getBooleanOr(ACTIVE,false)&&p.ambient()==data.getBooleanOr(AMBIENT,false)&&Arrays.equals(p.colors(),data.getIntArray(COLORS).orElseGet(()->new int[0])))return;apply(e,p);ConversionSync.palette(e,p);}
    public static void tracking(ServerPlayer player,LivingEntity entity){if(entity.hasEffect(GameplayContent.FREEZING.holder()))ConversionSync.paletteTo(player,snapshot(entity));}
    public static void vanillaParticle(Level level,ParticleOptions type,double x,double y,double z,double vx,double vy,double vz,LivingEntity e){if(!com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(e).getBooleanOr(ACTIVE,false))level.addParticle(type,x,y,z,vx,vy,vz);}
    private FreezingParticleSync(){}
}
