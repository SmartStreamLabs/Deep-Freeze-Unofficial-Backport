package com.smartstreamlabs.deepfreeze.client;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public final class FreezingParticle extends SingleQuadParticle {
    private final float rotationSpeed;
    private boolean landed;
    private FreezingParticle(ClientLevel level,double x,double y,double z,SpriteSet sprites){super(level,x,y,z,sprites.get(0,1));xd=(random.nextFloat()*2-1)*0.01;yd=(random.nextFloat()*2-1)*0.0025;zd=(random.nextFloat()*2-1)*0.01;friction=1;quadSize*=0.80999994F;lifetime=Math.max((int)((32/(random.nextFloat()*0.8+0.2))*0.9),10);rotationSpeed=(random.nextFloat()-0.5F)*0.1F;roll=rotationSpeed*5;setSprite(sprites.get(random));}
    protected SingleQuadParticle.Layer getLayer(){return SingleQuadParticle.Layer.OPAQUE;}
    @Override public void tick(){xo=x;yo=y;zo=z;if(age++>=lifetime){remove();return;}oRoll=roll;roll+=(float)(Math.PI*rotationSpeed*2*Math.exp(age/-8.0));if(onGround&&!landed){lifetime=age+20;landed=true;}move(xd,yd,zd);yd=Math.max(yd-0.003,-0.14);}
    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType>{public Particle createParticle(SimpleParticleType type,ClientLevel level,double x,double y,double z,double vx,double vy,double vz,net.minecraft.util.RandomSource particleRandom){return new FreezingParticle(level,x,y,z,sprites);}}
}
