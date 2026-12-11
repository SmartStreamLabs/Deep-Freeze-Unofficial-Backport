package com.smartstreamlabs.deepfreeze.gameplay;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.biome.*;
import net.neoforged.neoforge.common.world.*;
import java.util.Map;

/** Registry-time modification of eight existing biomes; adds no world generation. */
public final class FrostbiteSpawns implements BiomeModifier {
    public static final FrostbiteSpawns INSTANCE=new FrostbiteSpawns();
    public static final Map<String,Integer> WEIGHTS=Map.of("deep_frozen_ocean",25,"frozen_ocean",25,"frozen_peaks",25,"frozen_river",25,"ice_spikes",25,"jagged_peaks",10,"snowy_plains",10,"snowy_slopes",10);
    public void modify(Holder<Biome> biome,Phase phase,ModifiableBiomeInfo.BiomeInfo.Builder builder){
        var key=biome.unwrapKey();if(key.isEmpty()||!key.get().location().getNamespace().equals("minecraft"))return;
        String path=key.get().location().getPath();Integer weight=WEIGHTS.get(path);if(weight==null)return;
        var spawns=builder.getMobSpawnSettings().getSpawner(MobCategory.MONSTER);
        if(phase==Phase.ADD)spawns.add(new MobSpawnSettings.SpawnerData(GameplayContent.FROSTBITE.get(),weight,4,4));
        // Final-release Strays: six cold biomes use 95; plains/spikes retain 80.
        if(!path.equals("snowy_plains")&&!path.equals("ice_spikes")){
            if(phase==Phase.ADD&&spawns.stream().noneMatch(s->s.type==EntityType.STRAY))spawns.add(new MobSpawnSettings.SpawnerData(EntityType.STRAY,95,4,4));
            if(phase==Phase.MODIFY)for(int i=0;i<spawns.size();i++){var old=spawns.get(i);if(old.type==EntityType.STRAY&&old.getWeight().asInt()==80&&old.minCount==4&&old.maxCount==4)spawns.set(i,new MobSpawnSettings.SpawnerData(EntityType.STRAY,95,4,4));}
        }
        // Change only the stock entry, preserving another mod's custom spawn weights.
        if(phase==Phase.MODIFY&&path.equals("snowy_plains"))for(int i=0;i<spawns.size();i++){var old=spawns.get(i);if(old.type==EntityType.ZOMBIE&&old.getWeight().asInt()==95&&old.minCount==4&&old.maxCount==4)spawns.set(i,new MobSpawnSettings.SpawnerData(EntityType.ZOMBIE,90,4,4));}
    }
    public com.mojang.serialization.MapCodec<? extends BiomeModifier> codec(){return GameplayContent.SPAWN_CODEC.get();}
    private FrostbiteSpawns(){}
}
