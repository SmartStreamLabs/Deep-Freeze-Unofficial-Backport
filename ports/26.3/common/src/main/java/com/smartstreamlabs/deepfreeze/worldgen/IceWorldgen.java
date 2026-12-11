package com.smartstreamlabs.deepfreeze.worldgen;

import com.smartstreamlabs.deepfreeze.registry.RegistryObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

public final class IceWorldgen{
    public static final String MOD="deepfreeze_backport";
    public static final ResourceKey<Biome> BIOME=ResourceKey.create(Registries.BIOME,Identifier.fromNamespaceAndPath("minecraft","ice_caves"));
    private static final DeferredRegister<com.mojang.serialization.MapCodec<? extends Feature>> FEATURES=DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.FEATURE_TYPE,MOD);
    private static final DeferredRegister<RuleTestType<?>> RULES=DeferredRegister.create(Registries.RULE_TEST,MOD);
    private static final DeferredRegister<com.mojang.serialization.MapCodec<? extends IntProvider>> INTS=DeferredRegister.create(Registries.INT_PROVIDER_TYPE,MOD);
    public static final RegistryObject<com.mojang.serialization.MapCodec<? extends IntProvider>> TRAPEZOID=RegistryObject.wrap(INTS.register("trapezoid",()->Trapezoid.CODEC.fieldOf("value")));
    public static final RegistryObject<RuleTestType<AnyOf>> ANY=RegistryObject.wrap(RULES.<RuleTestType<AnyOf>>register("any_of",()->()->AnyOf.CODEC));
    public static final RegistryObject<RuleTestType<AllOf>> ALL=RegistryObject.wrap(RULES.<RuleTestType<AllOf>>register("all_of",()->()->AllOf.CODEC));
    public static final RegistryObject<RuleTestType<Height>> HEIGHT=RegistryObject.wrap(RULES.<RuleTestType<Height>>register("height_match",()->()->Height.CODEC));
    static{
        FEATURES.register("icicle_cluster",()->IceFormations.Cluster.CODEC);FEATURES.register("large_icicle",()->IceFormations.Large.CODEC);FEATURES.register("ice_crevasse",()->IceCrevasse.CODEC);
        FEATURES.register("sequence",()->Sequence.CODEC);FEATURES.register("ore",()->IceOre.CODEC);
    }
    public static void register(IEventBus bus){FEATURES.register(bus);RULES.register(bus);INTS.register(bus);IceSurface.register(bus);}
    public static final class Trapezoid implements IntProvider{
        static final Codec<Trapezoid> CODEC=RecordCodecBuilder.create(i->i.group(Codec.INT.fieldOf("min").forGetter((Trapezoid v)->v.min),Codec.INT.fieldOf("max").forGetter((Trapezoid v)->v.max),Codec.INT.fieldOf("plateau").forGetter((Trapezoid v)->v.plateau)).apply(i,Trapezoid::new));
        private final int min,max,plateau;
        Trapezoid(int min,int max,int plateau){if(min>max||plateau<0||plateau>max-min)throw new IllegalArgumentException("Invalid trapezoid bounds");this.min=min;this.max=max;this.plateau=plateau;}
        @Override public int sample(RandomSource random){if(plateau==0&&max==-min)return random.nextInt(max+1)-random.nextInt(max+1);int width=max-min;if(plateau==width)return min+random.nextInt(width+1);int shoulder=(width-plateau)/2;return min+random.nextInt(width-shoulder+1)+random.nextInt(shoulder+1);}
        @Override public int minInclusive(){return min;}@Override public int maxInclusive(){return max;}@Override public com.mojang.serialization.MapCodec<? extends IntProvider> codec(){return TRAPEZOID.get();}
    }
    public static void appendClimate(Consumer<Pair<Climate.ParameterPoint,ResourceKey<Biome>>> output){if(!BootstrapScope.vanillaOnly())output.accept(Pair.of(IceCaveClimate.referencePoint(),BIOME));}
    /** -1 delegates unchanged vanilla rules outside the verified underground biome tag. */
    public static int coldSpawn(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.monster.Monster> type,net.minecraft.world.level.ServerLevelAccessor level,net.minecraft.world.entity.EntitySpawnReason reason,net.minecraft.core.BlockPos pos,RandomSource random){
        if(!level.getBiome(pos).is(COLD_UNDERGROUND))return -1;
        return net.minecraft.world.entity.monster.Monster.checkMonsterSpawnRules(type,level,reason,pos,random)?1:0;
    }
    public static final net.minecraft.tags.TagKey<Biome> COLD_UNDERGROUND=net.minecraft.tags.TagKey.create(Registries.BIOME,Identifier.fromNamespaceAndPath(MOD,"spawns_cold_variants_underground"));
    public static boolean snowSupport(boolean original,net.minecraft.world.level.LevelReader level,net.minecraft.core.BlockPos pos){return original||level.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.PACKED_ICE);}
    public abstract static class PositionedRule extends RuleTest{
        public abstract boolean at(BlockState state,RandomSource random,net.minecraft.core.BlockPos pos);
        @Override public final boolean test(BlockState state,net.minecraft.core.BlockPos pos,RandomSource random){return at(state,random,pos);}
    }
    public static boolean testOre(RuleTest rule,BlockState state,RandomSource random,net.minecraft.core.BlockPos pos){return rule instanceof PositionedRule positioned?positioned.at(state,random,pos):rule.test(state,pos,random);}
    public static final class AnyOf extends PositionedRule{
        static final com.mojang.serialization.MapCodec<AnyOf> CODEC=RuleTest.CODEC.listOf().fieldOf("rules").xmap(AnyOf::new,value->value.rules);
        private final List<RuleTest> rules;AnyOf(List<RuleTest> rules){this.rules=List.copyOf(rules);}
        @Override public boolean at(BlockState state,RandomSource random,net.minecraft.core.BlockPos pos){for(RuleTest rule:rules)if(testOre(rule,state,random,pos))return true;return false;}
        @Override protected RuleTestType<?> getType(){return ANY.get();}
    }
    public static final class AllOf extends PositionedRule{
        static final com.mojang.serialization.MapCodec<AllOf> CODEC=RuleTest.CODEC.listOf().fieldOf("rules").xmap(AllOf::new,value->value.rules);
        private final List<RuleTest> rules;AllOf(List<RuleTest> rules){this.rules=List.copyOf(rules);}
        @Override public boolean at(BlockState state,RandomSource random,net.minecraft.core.BlockPos pos){for(RuleTest rule:rules)if(!testOre(rule,state,random,pos))return false;return true;}
        @Override protected RuleTestType<?> getType(){return ALL.get();}
    }
    public static final class Height extends PositionedRule{
        static final com.mojang.serialization.MapCodec<Height> CODEC=RecordCodecBuilder.mapCodec(i->i.group(Codec.INT.fieldOf("min_inclusive").forGetter((Height v)->v.min),Codec.INT.fieldOf("max_inclusive").forGetter((Height v)->v.max)).apply(i,Height::new));
        private final int min,max;Height(int min,int max){this.min=min;this.max=max;}
        @Override public boolean at(BlockState state,RandomSource random,net.minecraft.core.BlockPos pos){if(pos==null)throw new IllegalStateException("Height ore predicate requires candidate position");return pos.getY()>=min&&pos.getY()<=max;}
        @Override protected RuleTestType<?> getType(){return HEIGHT.get();}
    }
    public record SequenceConfig(List<Holder<PlacedFeature>> features){
        static final Codec<SequenceConfig> CODEC=PlacedFeature.CODEC.listOf().fieldOf("features").xmap(SequenceConfig::new,SequenceConfig::features).codec();
        public java.util.stream.Stream<net.minecraft.core.Holder<net.minecraft.world.level.levelgen.feature.Feature>> getSubFeatures(){return features.stream().flatMap(feature->feature.value().getFeatures());}
    }
    private static final class Sequence implements Feature{
        static final com.mojang.serialization.MapCodec<Sequence> CODEC=PlacedFeature.CODEC.listOf().fieldOf("features").xmap(features->new Sequence(new SequenceConfig(features)),value->value.config.features());
        private final SequenceConfig config;
        Sequence(SequenceConfig config){this.config=config;}
        @Override public com.mojang.serialization.MapCodec<Sequence> codec(){return CODEC;}
        @Override public java.util.stream.Stream<Holder<Feature>> getSubFeatures(){return config.getSubFeatures();}
        @Override public boolean place(WorldGenLevel level,ChunkGenerator generator,RandomSource random,BlockPos origin){for(var feature:config.features)if(!feature.value().place(level,generator,random,origin))return false;return true;}
    }
    private IceWorldgen(){}
}
