package com.smartstreamlabs.deepfreeze.worldgen;

import com.smartstreamlabs.deepfreeze.gameplay.GameplayContent;
import it.unimi.dsi.fastutil.longs.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.chunk.ChunkGenerator;

/** Local bounded generation of the verified two-branch, sealed water crevasse.
 * Constants correspond to the final ice_crevasse definition, not an invented pool. */
public final class IceCrevasse implements Feature{
    private static final TagKey<Block> CARVABLE=TagKey.create(Registries.BLOCK,Identifier.fromNamespaceAndPath("deepfreeze_backport","ice_crevasse_replaceables"));
    private static final TagKey<Block> BARRIER=TagKey.create(Registries.BLOCK,Identifier.fromNamespaceAndPath("deepfreeze_backport","blocks_fluid_flow"));
    public static final com.mojang.serialization.MapCodec<IceCrevasse> CODEC=com.mojang.serialization.MapCodec.unit(new IceCrevasse());
    public IceCrevasse(){}
    @Override public com.mojang.serialization.MapCodec<IceCrevasse> codec(){return CODEC;}
    private record Surface(BlockPos pos,BlockState state){}
    private record Cut(Surface surface,int depth){int bottom(){return surface.pos.getY()-depth;}boolean covers(int y){return bottom()<=y&&y<=surface.pos.getY();}}
    private static long key(int x,int z){return ChunkPos.pack(x,z);}
    private static Surface surface(WorldGenLevel level,BlockPos near){
        var cursor=near.above(4).mutable();boolean air=level.getBlockState(cursor.above()).isAir();int minimum=Math.max(level.getMinY(),cursor.getY()-8);
        while(cursor.getY()>=minimum){BlockState state=level.getBlockState(cursor);if(state.is(CARVABLE)&&air)return new Surface(cursor.immutable(),state);air=state.isAir();cursor.move(Direction.DOWN);}return null;
    }
    private static boolean steep(Long2ObjectOpenHashMap<Cut> cuts,Cut cut){
        for(Direction d:Direction.Plane.HORIZONTAL){var pos=cut.surface.pos.relative(d);Cut neighbor=cuts.get(key(pos.getX(),pos.getZ()));if(neighbor!=null&&Math.abs(neighbor.surface.pos.getY()-cut.surface.pos.getY())>1)return true;}return false;
    }
    private static void branch(WorldGenLevel level,BlockPos start,RandomSource random,Long2ObjectOpenHashMap<Cut> cuts,int depth,float yaw){
        double x=start.getX(),z=start.getZ();int y=start.getY();float turn=0;
        for(int step=0;step<8;step++){
            x+=Math.cos(yaw);z+=Math.sin(yaw);float gaussian=(float)random.nextGaussian(),magnitude=random.nextFloat();turn=turn*0.5F+gaussian*magnitude*4.0F;yaw+=turn*0.05F;
            int bx=Mth.floor(x),bz=Mth.floor(z);Surface found=surface(level,new BlockPos(bx,y,bz));if(found==null)continue;
            float taper=1.0F-(float)step/8*0.6F,radius=Math.max(2*taper,0.5F);int limit=Math.max((int)(depth*taper),1),extent=Mth.ceil(radius);
            for(int cx=bx-extent;cx<=bx+extent;cx++)for(int cz=bz-extent;cz<=bz+extent;cz++){
                if((cx-bx)*(cx-bx)+(cz-bz)*(cz-bz)>radius*radius)continue;long k=key(cx,cz);if(cuts.containsKey(k))continue;
                Surface candidate=surface(level,new BlockPos(cx,found.pos.getY(),cz));if(candidate==null)continue;
                int columnDepth=1;var cursor=candidate.pos.below().mutable();while(columnDepth<limit&&level.getBlockState(cursor).is(CARVABLE)){columnDepth++;cursor.move(Direction.DOWN);}
                cuts.put(k,new Cut(candidate,columnDepth-1));
            }y=found.pos.getY();
        }
    }
    private static boolean barrier(WorldGenLevel level,BlockPos pos){return level.getBlockState(pos).is(BARRIER);}
    @Override public boolean place(WorldGenLevel level,ChunkGenerator generator,RandomSource random,BlockPos origin){
        int depth=6+random.nextInt(5);if(origin.getY()<=level.getMinY()+depth)return false;
        float yaw=random.nextFloat()*(float)(Math.PI*2);int fillDepth=4+random.nextInt(3);var cuts=new Long2ObjectOpenHashMap<Cut>(50);
        for(int branch=0;branch<2;branch++)branch(level,origin,random,cuts,depth,yaw+branch*(float)Math.PI);
        Cut first=cuts.get(key(origin.getX(),origin.getZ()));if(first==null||steep(cuts,first))return false;
        var connected=new ArrayList<Cut>();var seen=new LongOpenHashSet();connected.add(first);seen.add(key(origin.getX(),origin.getZ()));
        for(int i=0;i<connected.size();i++)for(Direction d:Direction.Plane.HORIZONTAL){BlockPos pos=connected.get(i).surface.pos.relative(d);long k=key(pos.getX(),pos.getZ());Cut next=cuts.get(k);if(next!=null&&!seen.contains(k)&&!steep(cuts,next)){seen.add(k);connected.add(next);}}
        if(connected.size()<10)return false;cuts.clear();int lowest=Integer.MAX_VALUE;for(Cut cut:connected){cuts.put(key(cut.surface.pos.getX(),cut.surface.pos.getZ()),cut);lowest=Math.min(lowest,cut.surface.pos.getY());}
        int fillY=Math.min(origin.getY()-fillDepth,lowest-1);connected.sort(Comparator.comparingInt((Cut cut)->cut.surface.pos.getX()).thenComparingInt(cut->cut.surface.pos.getZ()));
        for(Cut cut:connected){
            boolean changed=false;var cursor=cut.surface.pos.mutable();
            for(;cursor.getY()>=cut.bottom();cursor.move(Direction.DOWN)){
                boolean water=cursor.getY()<=fillY;boolean exposed=false;
                if(!water)for(Direction d:Direction.Plane.HORIZONTAL)if(!level.getFluidState(cursor.relative(d)).isEmpty()){exposed=true;break;}
                if(exposed)break;BlockState place=water?Blocks.WATER.defaultBlockState():Blocks.AIR.defaultBlockState();
                for(Direction d:Direction.Plane.HORIZONTAL){BlockPos adjacent=cursor.relative(d);Cut other=cuts.get(key(adjacent.getX(),adjacent.getZ()));if(!barrier(level,adjacent)&&(other==null||!other.covers(cursor.getY()))&&!level.getBlockState(adjacent).is(place.getBlock()))level.setBlock(adjacent,cut.surface.state,2);}
                level.setBlock(cursor,place,2);
                if(water&&cursor.getY()==cut.bottom()&&!barrier(level,cursor.below())&&!level.getBlockState(cursor.below()).is(Blocks.WATER))level.setBlock(cursor.below(),cut.surface.state,2);
                changed=true;
            }
            if(changed)level.setBlock(cut.surface.pos,GameplayContent.BRITTLE_ICE.get().defaultBlockState(),2);
        }return true;
    }
}
