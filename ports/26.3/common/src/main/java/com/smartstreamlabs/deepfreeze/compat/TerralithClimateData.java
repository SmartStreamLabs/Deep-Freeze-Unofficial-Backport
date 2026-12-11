package com.smartstreamlabs.deepfreeze.compat;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import com.smartstreamlabs.deepfreeze.worldgen.IceCaveClimate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Climate;

/** Lithostitched's data-driven Overworld list supersedes the vanilla builder.
 * Append only the already verified cell, keeping the preset holder and every
 * supplied entry. This runs during registry decoding, never during sampling. */
public final class TerralithClimateData {
 public static JsonElement adapt(ResourceKey<?> key,JsonElement original){
  if(!key.isFor(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)||!key.identifier().toString().equals("minecraft:overworld")||!(original instanceof JsonObject object))return original;
  if(!(object.get("preset") instanceof JsonPrimitive preset)||!preset.isString()||!preset.getAsString().equals("minecraft:overworld")||!(object.get("lithostitched:biomes") instanceof JsonArray entries))return original;
  boolean terralith=false;
  for(var entry:entries)if(entry instanceof JsonObject row&&row.get("biome") instanceof JsonPrimitive biome&&biome.isString()){
   String id=biome.getAsString();if(id.equals("minecraft:ice_caves"))return original;if(id.startsWith("terralith:"))terralith=true;
  }
  if(!terralith)return original;
  JsonObject copy=object.deepCopy(),cell=new JsonObject();cell.addProperty("biome","minecraft:ice_caves");
  cell.add("parameters",Climate.ParameterPoint.CODEC.encodeStart(JsonOps.INSTANCE,IceCaveClimate.referencePoint()).getOrThrow());
  copy.getAsJsonArray("lithostitched:biomes").add(cell);
  com.mojang.logging.LogUtils.getLogger().info("Deep Freeze: appended verified Ice Caves cell to Lithostitched/Terralith Overworld data; preserved {} existing climate entries",entries.size());
  return copy;
 }
 private TerralithClimateData(){}
}
