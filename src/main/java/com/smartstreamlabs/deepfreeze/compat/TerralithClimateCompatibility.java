package com.smartstreamlabs.deepfreeze.compat;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.smartstreamlabs.deepfreeze.worldgen.IceCaveClimate;
import com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.*;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/** Terralith supplies an explicit climate list instead of the vanilla preset.
 * Extend that existing Overworld source once, before spawn preparation. Existing
 * pairs, generator, noise, features, saved chunks and other dimensions survive.
 * No dependency on Terralith code, ticking, chunk tickets or world references.
 */
@Mod.EventBusSubscriber(modid=IceWorldgen.MOD)
public final class TerralithClimateCompatibility {
 private static final class Access {
  static final Field PARAMETERS=ObfuscationReflectionHelper.findField(MultiNoiseBiomeSource.class,"f_48435_");
  static final Field BIOMES=ObfuscationReflectionHelper.findField(BiomeSource.class,"f_47891_");
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST) public static void load(LevelEvent.Load event){
  if(!(event.getLevel() instanceof ServerLevel level)||!level.dimension().equals(Level.OVERWORLD)||!(level.getChunkSource().getGenerator().getBiomeSource() instanceof MultiNoiseBiomeSource source))return;
  try{
   int original=augment(source,level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(IceWorldgen.BIOME));
   if(original>=0)LogUtils.getLogger().info("Deep Freeze: added verified Ice Caves climate cell to Terralith Overworld; preserved all {} existing climate entries",original);
  }catch(ReflectiveOperationException|RuntimeException failure){LogUtils.getLogger().warn("Terralith Ice Caves climate integration unavailable; source retained",failure);}
 }
 /** Returns original count on insertion, -1 for a preset/non-Terralith/already
  * integrated source. Exposed for an independent registered-registry QA case. */
 @SuppressWarnings("unchecked") public static int augment(MultiNoiseBiomeSource source,Holder<Biome> ice)throws ReflectiveOperationException{
  var original=(Either<Climate.ParameterList<Holder<Biome>>,Holder<MultiNoiseBiomeSourceParameterList>>)Access.PARAMETERS.get(source);
  var direct=original.left();if(direct.isEmpty())return -1;var entries=direct.get().values();
  if(entries.stream().anyMatch(pair->pair.getSecond().is(IceWorldgen.BIOME))||entries.stream().noneMatch(pair->pair.getSecond().unwrapKey().map(key->key.location().getNamespace().equals("terralith")).orElse(false)))return -1;
  var extended=new ArrayList<>(entries);extended.add(Pair.of(IceCaveClimate.referencePoint(),ice));
  var known=new LinkedHashSet<>(source.possibleBiomes());known.add(ice);Set<Holder<Biome>> frozen=Set.copyOf(known);Supplier<Set<Holder<Biome>>> supplier=()->frozen;
  Object oldBiomes=Access.BIOMES.get(source);var replacement=Either.<Climate.ParameterList<Holder<Biome>>,Holder<MultiNoiseBiomeSourceParameterList>>left(new Climate.ParameterList<>(List.copyOf(extended)));
  try{Access.PARAMETERS.set(source,replacement);Access.BIOMES.set(source,supplier);}catch(ReflectiveOperationException|RuntimeException failure){Access.PARAMETERS.set(source,original);Access.BIOMES.set(source,oldBiomes);throw failure;}
  return entries.size();
 }
 private TerralithClimateCompatibility(){}
}
