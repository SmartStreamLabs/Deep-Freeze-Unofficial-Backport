package com.smartstreamlabs.deepfreeze.qa;
import com.mojang.datafixers.util.Pair;
import com.smartstreamlabs.deepfreeze.worldgen.*;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.biome.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("deepfreeze_backport") @PrefixGameTestTemplate(false)
public final class ClimateDistanceTests {
 @GameTest(template="empty") public static void tagged_distance_and_legacy_isolation(GameTestHelper h)throws Exception{
  var ordinary=new Climate.Parameter(-5,5);if(ordinary.distance(5)!=0)throw new AssertionError("Legacy range changed");
  var active=new Climate.Parameter(-5,5);Climate.Parameter.class.getField("deepfreeze$halfOpen").setBoolean(active,true);
  if(active.distance(5)!=1||active.distance(6)!=2||active.distance(-5)!=0||active.distance(-6)!=1)throw new AssertionError("Reference distance endpoints");
  if(ordinary.distance(5)!=0)throw new AssertionError("Unrelated parameter changed");h.succeed();
 }
 @GameTest(template="empty") public static void exact_reference_winner_and_randomized_index(GameTestHelper h){
  var registry=h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);var ice=registry.getHolderOrThrow(IceWorldgen.BIOME);var snowy=registry.getHolderOrThrow(Biomes.SNOWY_PLAINS);
  var a=IceCaveClimate.referencePoint();var b=Climate.parameters(Climate.Parameter.span(-1,-.45F),Climate.Parameter.span(-.35F,-.1F),Climate.Parameter.span(-.19F,1),Climate.Parameter.span(.05F,.45F),Climate.Parameter.point(1),Climate.Parameter.span(.5666667F,.7666667F),0);
  List<Pair<Climate.ParameterPoint,net.minecraft.core.Holder<Biome>>> points=List.of(Pair.of(a,ice),Pair.of(b,snowy));var source=MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(points));var target=new Climate.TargetPoint(-5563,-3390,1462,1878,5847,6198);
  String before=points.toString();if(!source.getNoiseBiome(target).equals(ice))throw new AssertionError("Fixture must expose old mismatch");IceClimateParity.prepare(source);
  if(!source.getNoiseBiome(target).equals(snowy))throw new AssertionError("Original 26.4 winner differs");IceClimateParity.prepare(source);if(!before.equals(points.toString()))throw new AssertionError("Climate coordinates changed");
  var random=new java.util.Random(42);for(int i=0;i<2000;i++){var t=new Climate.TargetPoint(random.nextInt(40001)-20000,random.nextInt(40001)-20000,random.nextInt(40001)-20000,random.nextInt(40001)-20000,random.nextInt(40001)-20000,random.nextInt(40001)-20000);long fa=fitness(a,t),fb=fitness(b,t);if(fa!=fb&&!source.getNoiseBiome(t).equals(fa<fb?ice:snowy))throw new AssertionError("Index differs from independent half-open oracle");}h.succeed();
 }
 @GameTest(template="empty") public static void source_without_ice_retains_legacy_distance(GameTestHelper h)throws Exception{
  var biome=h.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);var p=Climate.parameters(0,0,0,0,0,0,0);var source=MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(List.of(Pair.of(p,biome))));IceClimateParity.prepare(source);if(p.temperature().distance(0)!=0||Climate.Parameter.class.getField("deepfreeze$halfOpen").getBoolean(p.temperature()))throw new AssertionError("Non-Ice source modified");h.succeed();
 }
 private static long fitness(Climate.ParameterPoint p,Climate.TargetPoint t){var axes=new Climate.Parameter[]{p.temperature(),p.humidity(),p.continentalness(),p.erosion(),p.depth(),p.weirdness()};long[] v={t.temperature(),t.humidity(),t.continentalness(),t.erosion(),t.depth(),t.weirdness()};long f=0;for(int i=0;i<6;i++){long d=Math.max(0,Math.max(axes[i].min()-v[i],v[i]-axes[i].max()+1));f+=d*d;}return f;}
}
