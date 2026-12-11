package com.smartstreamlabs.deepfreeze.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

/** Original item-fragment behavior with the exact reference sprite. */
public final class SulfurGooParticle extends SingleQuadParticle {
    private final float uOffset,vOffset;
    private SulfurGooParticle(ClientLevel level,double x,double y,double z,SpriteSet sprites){super(level,x,y,z,0,0,0,sprites.get(0,1));gravity=1;quadSize*=.5F;uOffset=random.nextFloat()*3;vOffset=random.nextFloat()*3;setSprite(sprites.get(0,1));}
    @Override protected float getU0(){return sprite.getU((uOffset+1)/4);}
    @Override protected float getU1(){return sprite.getU(uOffset/4);}
    @Override protected float getV0(){return sprite.getV(vOffset/4);}
    @Override protected float getV1(){return sprite.getV((vOffset+1)/4);}
    @Override protected SingleQuadParticle.Layer getLayer(){return SingleQuadParticle.Layer.OPAQUE;}
    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType>{public Particle createParticle(SimpleParticleType type,ClientLevel level,double x,double y,double z,double vx,double vy,double vz,net.minecraft.util.RandomSource particleRandom){return new SulfurGooParticle(level,x,y,z,sprites);}}
}
