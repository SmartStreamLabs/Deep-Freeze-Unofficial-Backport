package com.smartstreamlabs.deepfreeze.gameplay;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.biome.*;
import java.util.Map;

/** Registry-time modification of eight existing biomes; adds no world generation. */
public final class FrostbiteSpawns {
    public static final FrostbiteSpawns INSTANCE=new FrostbiteSpawns();
    public static final Map<String,Integer> WEIGHTS=Map.of("deep_frozen_ocean",25,"frozen_ocean",25,"frozen_peaks",25,"frozen_river",25,"ice_spikes",25,"jagged_peaks",10,"snowy_plains",10,"snowy_slopes",10);
    public static void install(){
 var modification=net.fabricmc.fabric.api.biome.v1.BiomeModifications.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(GameplayContent.MOD,"frostbite_spawns"));
 modification.add(net.fabricmc.fabric.api.biome.v1.ModificationPhase.ADDITIONS,context->context.getBiomeKey().location().getNamespace().equals("minecraft")&&WEIGHTS.containsKey(context.getBiomeKey().location().getPath()),(context,change)->{
  String path=context.getBiomeKey().location().getPath();var spawns=change.getSpawnSettings();
  spawns.addSpawn(MobCategory.MONSTER,new MobSpawnSettings.SpawnerData(GameplayContent.FROSTBITE.get(),WEIGHTS.get(path),4,4));
  if(!path.equals("snowy_plains")&&!path.equals("ice_spikes")&&context.getBiome().getMobSettings().getMobs(MobCategory.MONSTER).unwrap().stream().noneMatch(entry->entry.type==EntityType.STRAY))spawns.addSpawn(MobCategory.MONSTER,new MobSpawnSettings.SpawnerData(EntityType.STRAY,95,4,4));
 });
 modification.add(net.fabricmc.fabric.api.biome.v1.ModificationPhase.REPLACEMENTS,context->context.getBiomeKey().location().getNamespace().equals("minecraft")&&WEIGHTS.containsKey(context.getBiomeKey().location().getPath()),(context,change)->{
  String path=context.getBiomeKey().location().getPath();var spawns=change.getSpawnSettings();
  if(!path.equals("snowy_plains")&&!path.equals("ice_spikes")&&spawns.removeSpawns((group,entry)->group==MobCategory.MONSTER&&entry.type==EntityType.STRAY&&entry.getWeight().asInt()==80&&entry.minCount==4&&entry.maxCount==4))spawns.addSpawn(MobCategory.MONSTER,new MobSpawnSettings.SpawnerData(EntityType.STRAY,95,4,4));
  if(path.equals("snowy_plains")&&spawns.removeSpawns((group,entry)->group==MobCategory.MONSTER&&entry.type==EntityType.ZOMBIE&&entry.getWeight().asInt()==95&&entry.minCount==4&&entry.maxCount==4))spawns.addSpawn(MobCategory.MONSTER,new MobSpawnSettings.SpawnerData(EntityType.ZOMBIE,90,4,4));
 });
 }
    
    private FrostbiteSpawns(){}
}
