package com.smartstreamlabs.deepfreeze.qa;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

public final class Phase3Tests{
 @GameTest(template="deepfreeze_backport:empty",batch="phase3") public static void registry_alias_preserves_nullable_vanilla_lookup(GameTestHelper h){
  var registry=h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
  if(registry.getValue((net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>)null)!=null)throw new AssertionError("Vanilla null ResourceKey lookup must remain null");
  if(registry.getValue((net.minecraft.resources.Identifier)null)!=null)throw new AssertionError("Vanilla null Identifier lookup must remain null");
  var old=net.minecraft.resources.ResourceKey.create(Registries.BIOME,net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport","ice_caves"));
  if(registry.getValue(old)!=registry.getValue(IceWorldgen.BIOME))throw new AssertionError("Legacy alias no longer resolves to the canonical biome");h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="phase3") public static void feature_seed_order_inventory(GameTestHelper h){
  var access=h.getLevel().registryAccess();
  var preset=access.lookupOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft","overworld"));
  var biomes=preset.parameters().values().stream().map(com.mojang.datafixers.util.Pair::getSecond).distinct().toList();
  var sorted=net.minecraft.world.level.biome.FeatureSorter.buildFeaturesPerStep(biomes,b->b.value().getGenerationSettings().features(),true);
  var registry=access.lookupOrThrow(Registries.PLACED_FEATURE);int count=0;
  for(int step=0;step<sorted.size();step++){
   var features=sorted.get(step).features();
   for(int index=0;index<features.size();index++){
    var id=registry.getKey(features.get(index));
    if(id!=null&&com.smartstreamlabs.deepfreeze.registry.NamespaceIds.ENTRIES.stream().anyMatch(row->row.registry().equals(Registries.PLACED_FEATURE.identifier())&&row.newId().equals(id))){System.out.println("BACKPORT_FEATURE_INDEX,"+step+","+index+","+id);count++;}
   }
  }
  if(count!=26)throw new AssertionError("Expected 26 canonical Ice Caves placed features, got "+count);
  h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="phase3") public static void final_ore_geometry_and_exposure(GameTestHelper h){
  var level=h.getLevel();var origin=h.absolutePos(new BlockPos(3,3,3));
  for(var p:BlockPos.betweenClosed(origin.offset(-2,-2,-2),origin.offset(2,2,2)))level.setBlock(p,Blocks.PACKED_ICE.defaultBlockState(),2);
  var target=new net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest(Blocks.PACKED_ICE);
  var targets=java.util.List.of(new BlockReplacement(target,Blocks.IRON_ORE.defaultBlockState()));var feature=new com.smartstreamlabs.deepfreeze.worldgen.IceOre(targets,8,0);
  if(!feature.place(level,level.getChunkSource().getGenerator(),RandomSource.create(1234),origin))throw new AssertionError("Final ore rasterizer did not place inside a valid host");
  int ores=0;for(var p:BlockPos.betweenClosed(origin.offset(-2,-2,-2),origin.offset(2,2,2)))if(level.getBlockState(p).is(Blocks.IRON_ORE))ores++;
  if(ores<1||ores>125)throw new AssertionError("Bounded size-8 ore union: "+ores);
  for(var p:BlockPos.betweenClosed(origin.offset(-2,-2,-2),origin.offset(2,2,2)))level.setBlock(p,Blocks.AIR.defaultBlockState(),2);
  level.setBlock(origin,Blocks.PACKED_ICE.defaultBlockState(),2);
  if(new com.smartstreamlabs.deepfreeze.worldgen.IceOre(targets,8,1).place(level,level.getChunkSource().getGenerator(),RandomSource.create(1234),origin))throw new AssertionError("Fully exposed ore must be discarded");
  h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="phase3") public static void formation_support_and_cold_spawn_tags(GameTestHelper h){
  var biome=h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(IceWorldgen.BIOME);
  if(!biome.is(IceWorldgen.COLD_UNDERGROUND))throw new AssertionError("Frostbite/Stray underground spawn tag missing");
  var barrier=net.minecraft.tags.TagKey.create(Registries.BLOCK,net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport","blocks_fluid_flow"));
  if(!Blocks.OAK_SIGN.defaultBlockState().is(barrier)||Blocks.AIR.defaultBlockState().is(barrier))throw new AssertionError("Reference crevasse barrier tag includes signs, excludes air");
  var features=h.getLevel().registryAccess().lookupOrThrow(Registries.FEATURE);
  if(features.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport","ice_cave_ore_coal")).getSubFeatures().noneMatch(f->f.value() instanceof com.smartstreamlabs.deepfreeze.worldgen.IceOre))throw new AssertionError("Ore sequence absent");
  h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="phase3") public static void reference_noise_samples(GameTestHelper h)throws Exception{IceNoiseQa.verify();h.succeed();}
 @GameTest(template="deepfreeze_backport:empty",batch="phase3") public static void biome_registry_and_spawns(GameTestHelper h){
  var biome=h.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(IceWorldgen.BIOME).value();
  if(biome.getBaseTemperature()!=0||net.minecraft.util.ARGB.colorFromVector3f(biome.getAttributes().applyModifier(net.minecraft.world.attribute.EnvironmentAttributes.FOG_COLOR,net.minecraft.world.attribute.EnvironmentAttributes.FOG_COLOR.defaultValue()))!=0xFF14559b||biome.getWaterColor()!=0xFF14559b)throw new AssertionError("Reference biome attributes temperature="+biome.getBaseTemperature()+" fog="+Integer.toHexString(net.minecraft.util.ARGB.colorFromVector3f(biome.getAttributes().applyModifier(net.minecraft.world.attribute.EnvironmentAttributes.FOG_COLOR,net.minecraft.world.attribute.EnvironmentAttributes.FOG_COLOR.defaultValue())))+" water="+Integer.toHexString(biome.getWaterColor()));
  var frost=biome.getAttributes().applyModifier(net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS,net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS.defaultValue()).getMobsToSpawn(MobCategory.MONSTER).unwrap().stream().filter(entry->entry.value().type()==com.smartstreamlabs.deepfreeze.gameplay.GameplayContent.FROSTBITE.get()).findFirst().orElseThrow();
  if(frost.weight()!=50||frost.value().count().minInclusive()!=4||frost.value().count().maxInclusive()!=4)throw new AssertionError("Reference Frostbite spawn weight/group");h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="phase3") public static void native_ore_height_predicate(GameTestHelper h){
  RuleTest rule=RuleTest.CODEC.parse(JsonOps.INSTANCE,JsonParser.parseString("{\"predicate_type\":\"deepfreeze_backport:height_match\",\"min_inclusive\":4,\"max_inclusive\":2031}")).result().orElseThrow();
  var target=new BlockReplacement(rule,Blocks.STONE.defaultBlockState());var ore=new OreFeature(java.util.List.of(target),1,0);var random=RandomSource.create(1);
  for(int y:new int[]{-64,0,3,4,50,2031,2032}){
   boolean actual=ore.canPlaceOre(Blocks.PACKED_ICE.defaultBlockState(),h.getLevel()::getBlockState,random,target,new BlockPos.MutableBlockPos(0,y,0));
   if(actual!=(y>=4&&y<=2031))throw new AssertionError("Native ore bridge at Y="+y);
  }h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="phase3") public static void snow_packed_ice_support(GameTestHelper h){
  var p=h.absolutePos(new BlockPos(2,3,2));h.getLevel().setBlock(p.below(),Blocks.PACKED_ICE.defaultBlockState(),3);
  if(!Blocks.SNOW.defaultBlockState().canSurvive(h.getLevel(),p))throw new AssertionError("Reference permits snow on packed ice");
  h.getLevel().setBlock(p.below(),Blocks.ICE.defaultBlockState(),3);if(Blocks.SNOW.defaultBlockState().canSurvive(h.getLevel(),p))throw new AssertionError("Regular ice support must remain unchanged");h.succeed();
 }
}
