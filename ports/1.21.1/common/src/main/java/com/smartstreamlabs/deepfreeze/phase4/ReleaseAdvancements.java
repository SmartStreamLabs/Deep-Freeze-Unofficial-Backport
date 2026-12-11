package com.smartstreamlabs.deepfreeze.phase4;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;
import java.util.Map;
/** Apply only the Deep Freeze delta to the already loaded advancement data. */
public final class ReleaseAdvancements {
    public static void patch(Map<ResourceLocation,JsonElement> resources){
        for(String name:new String[]{"adventure/kill_a_mob","adventure/kill_all_mobs"}){
            var value=resources.get(ResourceLocation.fromNamespaceAndPath("minecraft",name));if(value==null)continue;JsonObject root=value.getAsJsonObject();String key=Phase4Content.MOD+":frostbite";String target="minecraft:frostbite";
            JsonObject criterion=JsonParser.parseString("{\"trigger\":\"minecraft:player_killed_entity\",\"conditions\":{\"entity\":{\"type\":\""+target+"\"}}}").getAsJsonObject();root.getAsJsonObject("criteria").add(key,criterion);
            JsonArray requirements=root.getAsJsonArray("requirements");if(name.endsWith("kill_a_mob"))requirements.get(0).getAsJsonArray().add(key);else{JsonArray clause=new JsonArray();clause.add(key);requirements.add(clause);}
        }
        var adventure=resources.get(ResourceLocation.fromNamespaceAndPath("minecraft","adventure/adventuring_time"));if(adventure!=null){JsonObject root=adventure.getAsJsonObject();String key=Phase4Content.MOD+":ice_caves";String target="minecraft:ice_caves";JsonObject criterion=JsonParser.parseString("{\"trigger\":\"minecraft:location\",\"conditions\":{\"player\":{\"location\":{\"biome\":\""+target+"\"}}}}").getAsJsonObject();root.getAsJsonObject("criteria").add(key,criterion);JsonArray clause=new JsonArray();clause.add(key);root.getAsJsonArray("requirements").add(clause);}
        for(String path:new String[]{"nether/all_effects","nether/all_potions"}){var element=resources.get(ResourceLocation.fromNamespaceAndPath("minecraft",path));if(element==null)continue;var criteria=element.getAsJsonObject().getAsJsonObject("criteria");for(var e:criteria.entrySet()){JsonObject condition=e.getValue().getAsJsonObject().getAsJsonObject("conditions");if(condition!=null&&condition.has("effects"))condition.getAsJsonObject("effects").add("minecraft:freezing",new JsonObject());}}
    }
    private ReleaseAdvancements(){}
}
