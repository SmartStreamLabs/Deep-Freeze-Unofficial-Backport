package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.entity.EntityTypes;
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
 var modification=net.fabricmc.fabric.api.biome.v1.BiomeModifications.create(net.minecraft.resources.Identifier.fromNamespaceAndPath(GameplayContent.MOD,"frostbite_spawns"));
 modification.add(net.fabricmc.fabric.api.biome.v1.ModificationPhase.ADDITIONS,context->context.getBiomeKey().identifier().getNamespace().equals("minecraft")&&WEIGHTS.containsKey(context.getBiomeKey().identifier().getPath()),(context,change)->{
  String path=context.getBiomeKey().identifier().getPath();var spawns=change.getMobSpawnSettings();
  spawns.addSpawn(MobCategory.MONSTER,new MobSpawnSettings.SpawnerData(GameplayContent.FROSTBITE.get(),net.minecraft.util.valueproviders.ConstantInt.of(4)),WEIGHTS.get(path));
  if(!path.equals("snowy_plains")&&!path.equals("ice_spikes")&&spawns.getMobs(MobCategory.MONSTER).stream().noneMatch(entry->entry.value().type()==EntityTypes.STRAY))spawns.addSpawn(MobCategory.MONSTER,new MobSpawnSettings.SpawnerData(EntityTypes.STRAY,net.minecraft.util.valueproviders.ConstantInt.of(4)),95);
 });
 modification.add(net.fabricmc.fabric.api.biome.v1.ModificationPhase.REPLACEMENTS,context->context.getBiomeKey().identifier().getNamespace().equals("minecraft")&&WEIGHTS.containsKey(context.getBiomeKey().identifier().getPath()),(context,change)->{
  String path=context.getBiomeKey().identifier().getPath();var spawns=change.getMobSpawnSettings();
  if(!path.equals("snowy_plains")&&!path.equals("ice_spikes"))replaceWeight(spawns,EntityTypes.STRAY,80,95);
  if(path.equals("snowy_plains"))replaceWeight(spawns,EntityTypes.ZOMBIE,95,90);
 });
 }
    
    private static void replaceWeight(net.fabricmc.fabric.api.biome.v1.BiomeModificationContext.MobSpawnSettingsContext spawns,EntityType<?> type,int oldWeight,int newWeight){
        var entries=java.util.List.copyOf(spawns.getMobs(MobCategory.MONSTER));
        if(entries.stream().noneMatch(entry->entry.value().type()==type&&entry.weight()==oldWeight&&entry.value().count().minInclusive()==4&&entry.value().count().maxInclusive()==4))return;
        spawns.clearSpawns(MobCategory.MONSTER);
        for(var entry:entries){var data=entry.value();spawns.addSpawn(MobCategory.MONSTER,data,data.type()==type&&entry.weight()==oldWeight&&data.count().minInclusive()==4&&data.count().maxInclusive()==4?newWeight:entry.weight());}
    }
    private FrostbiteSpawns(){}
}
