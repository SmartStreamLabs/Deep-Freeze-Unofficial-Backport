package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.entity.EntityTypes;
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
    public void modify(net.minecraft.core.RegistryAccess registries,Holder<Biome> biome,Phase phase,ModifiableBiomeInfo.BiomeInfo.Builder builder){
        var key=biome.unwrapKey();if(key.isEmpty()||!key.get().identifier().getNamespace().equals("minecraft"))return;
        String path=key.get().identifier().getPath();Integer weight=WEIGHTS.get(path);if(weight==null)return;
        var spawns=builder.getMobSpawnSettings().getSpawner(MobCategory.MONSTER);
        if(phase==Phase.ADD)spawns.add(new MobSpawnSettings.SpawnerData(GameplayContent.FROSTBITE.get(),net.minecraft.util.valueproviders.ConstantInt.of(4)),weight);
        // Final-release Strays: six cold biomes use 95; plains/spikes retain 80.
        if(!path.equals("snowy_plains")&&!path.equals("ice_spikes")){
            if(phase==Phase.ADD&&spawns.getList().stream().noneMatch(s->s.value().type()==EntityTypes.STRAY))spawns.add(new MobSpawnSettings.SpawnerData(EntityTypes.STRAY,net.minecraft.util.valueproviders.ConstantInt.of(4)),95);
            if(phase==Phase.MODIFY)for(int i=0;i<spawns.getList().size();i++){var weighted=spawns.getList().get(i);var old=weighted.value();if(old.type()==EntityTypes.STRAY&&weighted.weight()==80&&old.count().minInclusive()==4&&old.count().maxInclusive()==4)spawns.getList().set(i,new net.minecraft.util.random.Weighted<>(new MobSpawnSettings.SpawnerData(EntityTypes.STRAY,net.minecraft.util.valueproviders.ConstantInt.of(4)),95));}
        }
        // Change only the stock entry, preserving another mod's custom spawn weights.
        if(phase==Phase.MODIFY&&path.equals("snowy_plains"))for(int i=0;i<spawns.getList().size();i++){var weighted=spawns.getList().get(i);var old=weighted.value();if(old.type()==EntityTypes.ZOMBIE&&weighted.weight()==95&&old.count().minInclusive()==4&&old.count().maxInclusive()==4)spawns.getList().set(i,new net.minecraft.util.random.Weighted<>(new MobSpawnSettings.SpawnerData(EntityTypes.ZOMBIE,net.minecraft.util.valueproviders.ConstantInt.of(4)),90));}
    }
    public com.mojang.serialization.MapCodec<? extends BiomeModifier> codec(){return GameplayContent.SPAWN_CODEC.get();}
    private FrostbiteSpawns(){}
}
