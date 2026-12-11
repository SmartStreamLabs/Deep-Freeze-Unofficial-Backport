package com.smartstreamlabs.deepfreeze.worldgen;

import com.smartstreamlabs.deepfreeze.gameplay.GameplayContent;
import com.smartstreamlabs.deepfreeze.gameplay.IcicleBlock;
import net.minecraft.core.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.*;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.chunk.ChunkGenerator;

/** Independently expressed final-26.4 formation rules. Numeric specifications:
 * reference large_icicle/icicle_cluster and their verified speleothem algorithms.
 * Work is bounded to feature placement; no post-generation processing exists. */
public final class IceFormations {
    private static boolean empty(BlockState s){return s.isAir()||s.is(Blocks.WATER);}
    private static boolean fluidOrAir(BlockState s){return empty(s)||s.is(Blocks.LAVA);}
    private static boolean largeBase(BlockState s){return s.is(Blocks.PACKED_ICE)||s.is(Blocks.CALCITE)||s.is(Blocks.STONE)||s.is(Blocks.DEEPSLATE);}
    public static final class Cluster implements Feature{
        public static final com.mojang.serialization.MapCodec<Cluster> CODEC=com.mojang.serialization.MapCodec.unit(new Cluster());
        public Cluster(){}
        @Override public com.mojang.serialization.MapCodec<Cluster> codec(){return CODEC;}
        @Override public boolean place(WorldGenLevel level,ChunkGenerator generator,RandomSource random,BlockPos origin){
            if(!empty(level.getBlockState(origin)))return false;
            int height=3+random.nextInt(3);float density=0.3F+random.nextFloat()*(0.7F-0.3F);
            for(int dx=-6;dx<=6;dx++)for(int dz=-6;dz<=6;dz++){
                var column=Column.scan(level,origin.offset(dx,0,dz),32,s->s.isAir(),s->!empty(s));
                if(column.isEmpty()||column.get().getCeiling().isEmpty())continue;
                var scan=column.get();int ceiling=scan.getCeiling().getAsInt();
                random.nextFloat(); // Native wetness decision, including wetness zero.
                boolean wanted=random.nextDouble()<Mth.clampedMap(Math.min(6-Math.abs(dx),6-Math.abs(dz)),0,3,0.1,1);
                int length=0;
                if(wanted&&!level.getBlockState(origin.atY(ceiling).offset(dx,0,dz)).is(Blocks.LAVA)){
                    random.nextInt(2); // Layer thickness 2..3; replacement set is empty.
                    int max=scan.getHeight().isPresent()?Math.min(height,scan.getHeight().getAsInt()):height;
                    if(random.nextFloat()<=density){
                        float mean=(float)Mth.clampedMap(Math.abs(dx)+Math.abs(dz),0,8,max/2.0,0);
                        length=(int)Mth.clamp((float)random.nextGaussian()*3.0F+mean,0,max);
                    }
                }
                random.nextDouble(); // Floor decision still consumes RNG in ceiling-only mode.
                var start=origin.offset(dx,0,dz).atY(ceiling-1);int available=0;
                while(available<length&&level.getBlockState(start.below(available)).isAir())available++;
                random.nextBoolean(); // Native merge decision; there is no floor formation.
                if(!level.getBlockState(start.above()).is(Blocks.PACKED_ICE))continue;
                for(int i=0;i<available;i++){
                    int remaining=available-i;
                    SpeleothemThickness thickness=remaining==1?SpeleothemThickness.TIP:remaining==2?SpeleothemThickness.FRUSTUM:i==0?SpeleothemThickness.BASE:SpeleothemThickness.MIDDLE;
                    level.setBlock(start.below(i),GameplayContent.ICICLE.get().defaultBlockState().setValue(IcicleBlock.TIP_DIRECTION,Direction.DOWN).setValue(IcicleBlock.THICKNESS,thickness).setValue(IcicleBlock.ATTACHED,i==0),2);
                }
            }
            return true;
        }
    }
    public static final class Large implements Feature{
        public static final com.mojang.serialization.MapCodec<Large> CODEC=com.mojang.serialization.MapCodec.unit(new Large());
        public Large(){}
        @Override public com.mojang.serialization.MapCodec<Large> codec(){return CODEC;}
        @Override public boolean place(WorldGenLevel level,ChunkGenerator generator,RandomSource random,BlockPos origin){
            if(!empty(level.getBlockState(origin)))return false;
            var found=Column.scan(level,origin,30,IceFormations::empty,s->largeBase(s)||s.is(Blocks.LAVA));
            if(found.isEmpty()||!(found.get() instanceof Column.Range range)||range.height()<4)return false;
            int maximum=Mth.clamp((int)(range.height()*0.33F),3,16);int radius=3+random.nextInt(maximum-3+1);
            Pillar down=new Pillar(origin.atY(range.ceiling()-1),false,radius,0.3F+random.nextFloat()*(0.9F-0.3F),0.4F+random.nextFloat()*(2.0F-0.4F));
            Pillar up=new Pillar(origin.atY(range.floor()+1),true,radius,0.4F+random.nextFloat()*(1.0F-0.4F),0.4F+random.nextFloat()*(2.0F-0.4F));
            float speed=0,angle=0;
            boolean windy=radius>=4&&down.bluntness>=0.6F&&up.bluntness>=0.6F;
            if(windy){speed=random.nextFloat()*0.3F;angle=random.nextFloat()*(float)Math.PI;}
            Wind wind=new Wind(origin.getY(),Mth.cos(angle)*speed,Mth.sin(angle)*speed,16-radius);
            boolean a=down.embed(level,wind),b=up.embed(level,wind);
            if(a)down.place(level,random,wind);if(b)up.place(level,random,wind);return true;
        }
    }
    private record Wind(int y,double vx,double vz,int maximum){
        BlockPos at(BlockPos pos){if(vx==0&&vz==0)return pos;int dy=y-pos.getY();return pos.offset(Mth.clamp(Mth.floor(vx*dy),-maximum,maximum),0,Mth.clamp(Mth.floor(vz*dy),-maximum,maximum));}
    }
    private static final class Pillar{
        private BlockPos root;private final boolean up;private int radius;private final double bluntness,scale;
        Pillar(BlockPos root,boolean up,int radius,double bluntness,double scale){this.root=root;this.up=up;this.radius=radius;this.bluntness=bluntness;this.scale=scale;}
        private int height(float distance){double r=Math.max(distance,bluntness)/radius*0.384;return(int)(Math.max(scale*(0.75*Math.pow(r,4.0/3)-Math.pow(r,2.0/3)-Math.log(r)/3),0)/0.384*radius);}
        private boolean embedded(WorldGenLevel level,BlockPos center){
            if(fluidOrAir(level.getBlockState(center)))return false;
            for(float angle=0;angle<(float)(Math.PI*2);angle+=6.0F/radius)if(fluidOrAir(level.getBlockState(center.offset((int)(Mth.cos(angle)*radius),0,(int)(Mth.sin(angle)*radius)))))return false;
            return true;
        }
        boolean embed(WorldGenLevel level,Wind wind){
            while(radius>1){var cursor=root.mutable();int attempts=Math.min(10,height(0));
                for(int i=0;i<attempts;i++){if(level.getBlockState(cursor).is(Blocks.LAVA))return false;if(embedded(level,wind.at(cursor))){root=cursor.immutable();return true;}cursor.move(up?Direction.DOWN:Direction.UP);}radius/=2;
            }return false;
        }
        void place(WorldGenLevel level,RandomSource random,Wind wind){
            for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
                float distance=Mth.sqrt(dx*dx+dz*dz);if(distance>radius)continue;int height=height(distance);if(height<=0)continue;
                if(random.nextFloat()<0.2)height=(int)(height*(0.8F+random.nextFloat()*0.2F));
                var cursor=root.offset(dx,0,dz).mutable();boolean emerged=false;int top=up?level.getHeight(Heightmap.Types.WORLD_SURFACE_WG,cursor.getX(),cursor.getZ()):Integer.MAX_VALUE;
                for(int i=0;i<height&&cursor.getY()<top;i++){
                    BlockPos target=wind.at(cursor);BlockState state=level.getBlockState(target);
                    if(fluidOrAir(state)){emerged=true;level.setBlock(target,Blocks.PACKED_ICE.defaultBlockState(),2);}else if(emerged&&state.is(BlockTags.BASE_STONE_OVERWORLD))break;
                    cursor.move(up?Direction.UP:Direction.DOWN);
                }
            }
        }
    }
    private IceFormations(){}
}
