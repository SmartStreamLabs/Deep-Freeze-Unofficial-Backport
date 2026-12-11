package com.smartstreamlabs.deepfreeze.worldgen;

import com.mojang.serialization.Codec;
import java.lang.reflect.Field;
import java.lang.invoke.*;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.DeferredRegister;

/** Supplies a 3D material rule inside native surface generation, never a later
 * block replacement pass. Other biomes retain the original rule unchanged. */
public final class IceSurface extends SurfaceRules {
    private static final DeferredRegister<Codec<? extends RuleSource>> RULES=DeferredRegister.create(Registries.MATERIAL_RULE,IceWorldgen.MOD);
    static{RULES.register("ice_cave_surface",()->Wrapped.CODEC.codec());}
    private static final ResourceKey<NormalNoise.NoiseParameters> GRADIENT=ResourceKey.create(Registries.NOISE,new ResourceLocation("minecraft","ice_cave_gradient"));
    private static final Field CHUNK=ObfuscationReflectionHelper.findField(Context.class,"f_189540_");
    private static final Field RANDOM=ObfuscationReflectionHelper.findField(Context.class,"f_224614_");
    private static final MethodHandle BIOME;
    static{try{BIOME=MethodHandles.lookup().unreflectGetter(ObfuscationReflectionHelper.findField(Context.class,"f_189555_"));}catch(IllegalAccessException failure){throw new ExceptionInInitializerError(failure);}}
    @SuppressWarnings("unchecked") private static boolean iceBiome(Context context){try{return ((Supplier<Holder<Biome>>)BIOME.invokeExact(context)).get().is(IceWorldgen.BIOME);}catch(Throwable failure){throw new IllegalStateException("Ice Caves biome context is inaccessible",failure);}}
    public static void register(IEventBus bus){RULES.register(bus);}
    public static RuleSource wrap(RuleSource original){return original instanceof Wrapped?original:new Wrapped(original);}
    private record Wrapped(RuleSource delegate) implements RuleSource{
        private static final KeyDispatchDataCodec<Wrapped> CODEC=KeyDispatchDataCodec.of(RuleSource.CODEC.fieldOf("delegate").xmap(Wrapped::new,Wrapped::delegate));
        @Override public KeyDispatchDataCodec<? extends RuleSource> codec(){return CODEC;}
        @Override public SurfaceRule apply(Context context){
            final SurfaceRule base=delegate.apply(context);
            final net.minecraft.world.level.chunk.ChunkAccess chunk;
            try{chunk=(net.minecraft.world.level.chunk.ChunkAccess)CHUNK.get(context);}catch(IllegalAccessException failure){throw new IllegalStateException("Ice Caves chunk context is inaccessible",failure);}
            boolean containsIce=false;
            for(var section:chunk.getSections())if(section.getBiomes().maybeHas(b->b.is(IceWorldgen.BIOME))){containsIce=true;break;}
            if(!containsIce)return base;
            final RandomState state;try{state=(RandomState)RANDOM.get(context);}catch(IllegalAccessException failure){throw new IllegalStateException("Ice Caves material context is inaccessible",failure);}
            // Same canonical noise seed name as the reference. Existing noise
            // entries are not replaced; this key is absent in stock 1.20.1.
            final NormalNoise noise=state.getOrCreateNoise(GRADIENT);
            return (x,y,z)->{
                BlockState previous=base.tryApply(x,y,z);if(!iceBiome(context)||(previous!=null&&previous.is(Blocks.BEDROCK)))return previous;
                // Native 26.4 createParity(-4,[1,0,1]) encodes exactly the
                // reference definition. No extra amplitude conversion applies.
                double value=(float)noise.getValue(x,y,z);
                if(value>=-0.6000000238418579D&&value<=-0.5D)return Blocks.CALCITE.defaultBlockState();
                if(value>=-0.5D&&value<=0.20000000298023224D)return Blocks.PACKED_ICE.defaultBlockState();
                if(value>=0.20000000298023224D&&value<=0.30000001192092896D)return Blocks.CALCITE.defaultBlockState();
                if(value>=0.30000001192092896D&&value<=0.5D)return Blocks.PACKED_ICE.defaultBlockState();
                if(value>=0.5D&&value<=0.699999988079071D)return Blocks.CALCITE.defaultBlockState();
                return y>=8?Blocks.STONE.defaultBlockState():previous;
            };
        }
    }
}
