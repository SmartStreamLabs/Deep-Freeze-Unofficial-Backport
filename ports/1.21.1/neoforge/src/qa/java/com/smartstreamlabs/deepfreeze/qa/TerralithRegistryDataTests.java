package com.smartstreamlabs.deepfreeze.qa;
import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import com.smartstreamlabs.deepfreeze.compat.TerralithClimateData;
import com.smartstreamlabs.deepfreeze.worldgen.IceCaveClimate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("deepfreeze_backport") @PrefixGameTestTemplate(false)
public final class TerralithRegistryDataTests {
 private static final ResourceKey<?> KEY=ResourceKey.create(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST,ResourceLocation.withDefaultNamespace("overworld"));
 private static JsonObject data(String biome){var object=new JsonObject();object.addProperty("preset","minecraft:overworld");object.addProperty("lithostitched:migration_biome","terralith:cave/mantle_caves");var array=new JsonArray();var row=new JsonObject();row.addProperty("biome",biome);row.add("parameters",Climate.ParameterPoint.CODEC.encodeStart(JsonOps.INSTANCE,IceCaveClimate.referencePoint()).getOrThrow());array.add(row);object.add("lithostitched:biomes",array);return object;}
 @GameTest(template="empty",batch="climate")
 public static void data_driven_overworld_preserves_inputs_and_exact_verified_cell(GameTestHelper h){
  var input=data("terralith:cave/mantle_caves");var before=input.deepCopy();var output=TerralithClimateData.adapt(KEY,input).getAsJsonObject();
  check(input.equals(before),"source definition mutated");check(output!=input,"adapted data must be independent");var list=output.getAsJsonArray("lithostitched:biomes");
  check(list.size()==2&&list.get(0).equals(before.getAsJsonArray("lithostitched:biomes").get(0)),"existing authored entries changed");check(output.get("preset").equals(before.get("preset"))&&output.get("lithostitched:migration_biome").equals(before.get("lithostitched:migration_biome")),"preset or migration changed");
  var added=list.get(1).getAsJsonObject();check(added.get("biome").getAsString().equals("minecraft:ice_caves"),"wrong biome ID");check(Climate.ParameterPoint.CODEC.parse(JsonOps.INSTANCE,added.get("parameters")).getOrThrow().equals(IceCaveClimate.referencePoint()),"verified climate parameters changed");h.succeed();
 }
 @GameTest(template="empty",batch="climate")
 public static void climate_data_adapter_is_scoped_to_terralith_overworld(GameTestHelper h){
  var input=data("terralith:cave/mantle_caves");var nether=ResourceKey.create(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST,ResourceLocation.withDefaultNamespace("nether"));var otherRegistry=ResourceKey.create(Registries.BIOME,ResourceLocation.withDefaultNamespace("overworld"));
  check(TerralithClimateData.adapt(nether,input)==input&&TerralithClimateData.adapt(otherRegistry,input)==input,"unrelated definition modified");var ordinary=data("minecraft:plains");check(TerralithClimateData.adapt(KEY,ordinary)==ordinary,"non-Terralith list modified");var vanilla=new JsonObject();vanilla.addProperty("preset","minecraft:overworld");check(TerralithClimateData.adapt(KEY,vanilla)==vanilla,"vanilla preset modified");h.succeed();
 }
 @GameTest(template="empty",batch="climate")
 public static void climate_data_adapter_does_not_duplicate_or_override_existing_ice(GameTestHelper h){
  var output=TerralithClimateData.adapt(KEY,data("terralith:cave/mantle_caves"));check(TerralithClimateData.adapt(KEY,output)==output,"repeated decoding duplicated cell");var already=data("minecraft:ice_caves");check(TerralithClimateData.adapt(KEY,already)==already,"existing authored Ice Caves data overridden");h.succeed();
 }
 private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
}
