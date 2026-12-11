package com.smartstreamlabs.deepfreeze.worldgen;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.util.RandomSource;
import java.util.List;

/** Final-release ore geometry expressed using the old configuration/section API.
 * The reference rasterizes the union's vertical column spans in X/Z/Y order.
 * Old OreFeature's sphere visitation/bitset order changes exposure RNG and hosts.
 * Only the new biome's configured ore features use this implementation.
 */
public final class IceOre extends AbstractOreFeature {
    public static final com.mojang.serialization.MapCodec<IceOre> CODEC=makeCodec(IceOre::new);
    public IceOre(List<BlockReplacement> targets,int size,float discard){super(targets,size,discard);}
    @Override public com.mojang.serialization.MapCodec<IceOre> codec(){return CODEC;}
    @Override public boolean place(WorldGenLevel level,ChunkGenerator generator,RandomSource random,BlockPos origin){
        var r=random;int count=size;
        float angle=r.nextFloat()*(float)Math.PI,spread=count/8.0F;
        int pad=Mth.ceil((count/16.0F*2.0F+1.0F)/2.0F);
        double ax=origin.getX()+Math.sin(angle)*spread,bx=origin.getX()-Math.sin(angle)*spread;
        double az=origin.getZ()+Math.cos(angle)*spread,bz=origin.getZ()-Math.cos(angle)*spread;
        double ay=origin.getY()+r.nextInt(3)-2,by=origin.getY()+r.nextInt(3)-2;
        int left=origin.getX()-Mth.ceil(spread)-pad,front=origin.getZ()-Mth.ceil(spread)-pad,width=2*(Mth.ceil(spread)+pad);
        int bottom=origin.getY()-2-pad;boolean belowSurface=false;
        for(int x=left;x<left+width&&!belowSurface;x++)for(int z=front;z<front+width;z++)if(bottom<=level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG,x,z)){belowSurface=true;break;}
        if(!belowSurface)return false;
        double[] radii=new double[count],xs=new double[count],ys=new double[count],zs=new double[count];double biggest=0;
        for(int i=0;i<count;i++){
            float t=(float)i/count;xs[i]=Mth.lerp(t,ax,bx);ys[i]=Mth.lerp(t,ay,by);zs[i]=Mth.lerp(t,az,bz);
            radii[i]=((Mth.sin((float)Math.PI*t)+1.0F)*(r.nextDouble()*count/16.0)+1.0)/2.0;biggest=Math.max(biggest,radii[i]);
        }
        double spacing=Math.sqrt((bx-ax)*(bx-ax)+(by-ay)*(by-ay)+(bz-az)*(bz-az))/count;
        for(int i=0;i<count-1;i++){
            if(radii[i]<=0)continue;double radius=radii[i];
            for(int j=i+1;j<count;j++){
                if(radii[j]<=0)continue;double distance=(j-i)*spacing,difference=radius-radii[j];
                if(difference*difference>distance*distance){if(difference<=0){radii[i]=-1;break;}radii[j]=-1;}
                if(distance>biggest)break;
            }
        }
        int[] low=new int[width*width],high=new int[width*width];Arrays.fill(low,Integer.MAX_VALUE);Arrays.fill(high,Integer.MIN_VALUE);
        for(int i=0;i<count;i++){
            double radius=radii[i];if(radius<0)continue;
            int x0=Math.max(left,Mth.floor(xs[i]-radius)),x1=Mth.clamp(Mth.floor(xs[i]+radius),x0,left+width-1);
            int z0=Math.max(front,Mth.floor(zs[i]-radius)),z1=Mth.clamp(Mth.floor(zs[i]+radius),z0,front+width-1);
            for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
                double dx=x+0.5-xs[i],dz=z+0.5-zs[i],remaining=radius*radius-dx*dx-dz*dz;if(remaining<=0)continue;
                double span=Math.sqrt(remaining);int y0=Math.max(level.getMinY(),Mth.floor(ys[i]-0.5-span)+1),y1=Math.min(level.getMaxY()+1-1,Mth.ceil(ys[i]-0.5+span)-1);
                if(y0<=y1){int index=(x-left)*width+z-front;low[index]=Math.min(low[index],y0);high[index]=Math.max(high[index],y1);}
            }
        }
        int placed=0;var pos=new BlockPos.MutableBlockPos();var neighbor=new BlockPos.MutableBlockPos();
        try(var sections=new BulkSectionAccess(level)){
            for(int ix=0;ix<width;ix++)for(int iz=0;iz<width;iz++){
                int index=ix*width+iz;if(low[index]==Integer.MAX_VALUE)continue;
                for(int y=low[index];y<=high[index];y++){
                    pos.set(left+ix,y,front+iz);if(!level.ensureCanWrite(pos))continue;var section=sections.getSection(pos);if(section==null)continue;
                    var state=section.getBlockState(pos.getX()&15,y&15,pos.getZ()&15);
                    for(var target:targetStates){
                        if(!IceWorldgen.testOre(target.target(),state,r,pos))continue;
                        float chance=discardChanceOnAirExposure;boolean exposed=false;
                        if(chance>0&&(chance>=1||r.nextFloat()<chance))for(var direction:Direction.values())if(sections.getBlockState(neighbor.setWithOffset(pos,direction)).isAir()){exposed=true;break;}
                        if(!exposed){section.setBlockState(pos.getX()&15,y&15,pos.getZ()&15,target.state(),false);placed++;}break;
                    }
                }
            }
        }
        return placed>0;
    }
}
