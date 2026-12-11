package com.smartstreamlabs.deepfreeze.worldgen;

import com.mojang.serialization.MapCodec;
import java.util.function.DoubleSupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.IEventBus;

/** Native generation-stage material adapter. Original band thresholds and IDs
 * are retained; no post-generation replacement or normal-biome noise allocation. */
public final class IceSurface {
    private static final DeferredRegister<MapCodec<? extends MaterialRule>> RULES=DeferredRegister.create(Registries.MATERIAL_RULE_TYPE,IceWorldgen.MOD);
    static{RULES.register("ice_cave_surface",()->Wrapped.CODEC);}
    private static final ResourceKey<NormalNoise> GRADIENT=ResourceKey.create(Registries.NOISE,Identifier.withDefaultNamespace("ice_cave_gradient"));
    public static void register(IEventBus bus){RULES.register(bus);}
    public static MaterialRule wrap(MaterialRule original){return original instanceof Wrapped?original:new Wrapped(original);}
    private record Wrapped(MaterialRule delegate) implements MaterialRule {
        private static final MapCodec<Wrapped> CODEC=MaterialRule.CODEC.fieldOf("delegate").xmap(Wrapped::new,Wrapped::delegate);
        @Override public MapCodec<Wrapped> codec(){return CODEC;}
        @Override public RuleEvaluator compile(MaterialRuleContext context){
            RuleEvaluator base=delegate.compile(context);
            // Native topMaterial compiles a point context without a biome set.
            // Its biome becomes available after updateY, at evaluation time.
            var possible=context.possibleBiomes();
            if(possible!=null&&possible.stream().noneMatch(b->b.is(IceWorldgen.BIOME)))return base;
            return new RuleEvaluator(){
                private DoubleSupplier noise;
                @Override public BlockState tryApply(int x,int y,int z){
                    BlockState previous=base.tryApply(x,y,z);
                    if(!context.getBiome().is(IceWorldgen.BIOME)||(previous!=null&&previous.is(Blocks.BEDROCK)))return previous;
                    if(noise==null)noise=context.getNoiseSampler(GRADIENT,true);
                    double value=(float)noise.getAsDouble();
                if(value>=-0.6000000238418579D&&value<=-0.5D)return Blocks.CALCITE.defaultBlockState();
                if(value>=-0.5D&&value<=0.20000000298023224D)return Blocks.PACKED_ICE.defaultBlockState();
                if(value>=0.20000000298023224D&&value<=0.30000001192092896D)return Blocks.CALCITE.defaultBlockState();
                if(value>=0.30000001192092896D&&value<=0.5D)return Blocks.PACKED_ICE.defaultBlockState();
                if(value>=0.5D&&value<=0.699999988079071D)return Blocks.CALCITE.defaultBlockState();
                return y>=8?Blocks.STONE.defaultBlockState():previous;
                }
            };
        }
    }
}
