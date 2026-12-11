package com.smartstreamlabs.deepfreeze.phase4;
import com.google.gson.*;
import net.minecraft.resources.Identifier;
import java.util.Map;
/** Apply only the Deep Freeze delta to the already loaded advancement data. */
public final class ReleaseAdvancements {
    public static void patch(Map<Identifier,JsonElement> resources){
        for(String name:new String[]{"adventure/kill_a_mob","adventure/kill_all_mobs"}){
            var value=resources.get(Identifier.fromNamespaceAndPath("minecraft",name));if(value==null)continue;JsonObject root=value.getAsJsonObject();String key=Phase4Content.MOD+":frostbite";String target="minecraft:frostbite";
            JsonObject criterion=JsonParser.parseString("{\"trigger\":\"minecraft:player_killed_entity\",\"conditions\":{\"entity\":{\"type\":\"minecraft:entity_properties\",\"entity\":\"this\",\"predicate\":{\"minecraft:entity_type\":\""+target+"\"}}}}").getAsJsonObject();root.getAsJsonObject("criteria").add(key,criterion);
            JsonArray requirements=root.getAsJsonArray("requirements");if(name.endsWith("kill_a_mob"))requirements.get(0).getAsJsonArray().add(key);else{JsonArray clause=new JsonArray();clause.add(key);requirements.add(clause);}
        }
        var adventure=resources.get(Identifier.fromNamespaceAndPath("minecraft","adventure/adventuring_time"));if(adventure!=null){JsonObject root=adventure.getAsJsonObject();String key=Phase4Content.MOD+":ice_caves";String target="minecraft:ice_caves";JsonObject criterion=JsonParser.parseString("{\"trigger\":\"minecraft:location\",\"conditions\":{\"player\":{\"type\":\"minecraft:entity_properties\",\"entity\":\"this\",\"predicate\":{\"minecraft:location\":{\"biomes\":\""+target+"\"}}}}}").getAsJsonObject();root.getAsJsonObject("criteria").add(key,criterion);JsonArray clause=new JsonArray();clause.add(key);root.getAsJsonArray("requirements").add(clause);}
        for(String path:new String[]{"nether/all_effects","nether/all_potions"}){var element=resources.get(Identifier.fromNamespaceAndPath("minecraft",path));if(element==null)continue;var criteria=element.getAsJsonObject().getAsJsonObject("criteria");for(var e:criteria.entrySet()){JsonObject condition=e.getValue().getAsJsonObject().getAsJsonObject("conditions");if(condition!=null&&condition.has("effects"))condition.getAsJsonObject("effects").add("minecraft:freezing",new JsonObject());}}
    }
    public static JsonElement patchResource(Identifier id,JsonElement value){
        if(!id.getNamespace().equals("minecraft")||!java.util.Set.of("adventure/kill_a_mob","adventure/kill_all_mobs","adventure/adventuring_time","nether/all_effects","nether/all_potions").contains(id.getPath()))return value;
        Map<Identifier,JsonElement> resources=new java.util.HashMap<>();resources.put(id,value);patch(resources);return value;
    }
    private ReleaseAdvancements(){}
}
