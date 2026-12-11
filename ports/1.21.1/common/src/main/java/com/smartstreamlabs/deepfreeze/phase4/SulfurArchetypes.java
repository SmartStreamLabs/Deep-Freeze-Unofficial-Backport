package com.smartstreamlabs.deepfreeze.phase4;

import com.google.gson.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Immutable functional definitions selected from the pinned final game data. */
public final class SulfurArchetypes {
    public record Modifier(net.minecraft.core.Holder<Attribute> attribute,AttributeModifier modifier){}
    public record Archetype(String id,TagKey<Item> items,List<Modifier> modifiers,boolean buoyant,boolean cold,boolean hot,int fuse,float explosionPower,boolean explosionFire,float horizontalPower,float verticalPower,String hit,String push,float pushCooldown,float pushThreshold){}
    public static final Archetype DEFAULT=new Archetype("default",TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath(Phase4Content.MOD,"sulfur_cube_swallowable")),List.of(),false,false,false,-1,0,false,.33F,.06F,"entity.sulfur_cube.regular.hit","entity.sulfur_cube.regular.push",.2F,.5F);
    private static volatile List<Archetype> definitions;
    public static List<Archetype> definitions(){
        List<Archetype> value=definitions;if(value!=null)return value;
        synchronized(SulfurArchetypes.class){if(definitions==null){try(var stream=SulfurArchetypes.class.getResourceAsStream("/data/"+Phase4Content.MOD+"/sulfur_cube_archetypes.json")){
            if(stream==null)throw new IOException("Missing verified archetype definitions");definitions=parse(JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject());
        }catch(IOException e){throw new IllegalStateException(e);}}return definitions;}
    }
    public static List<Archetype> parse(JsonObject root){
        List<Archetype> result=new ArrayList<>();
        for(var entry:root.entrySet()){
            String id=entry.getKey();JsonObject v=entry.getValue().getAsJsonObject();List<Modifier> modifiers=new ArrayList<>();
            for(var m:v.getAsJsonArray("attribute_modifiers")){
                JsonObject a=m.getAsJsonObject();String key=a.get("attribute").getAsString();net.minecraft.core.Holder<Attribute> attribute=switch(key){
                    case "minecraft:knockback_resistance"->Attributes.KNOCKBACK_RESISTANCE;
                    case "minecraft:explosion_knockback_resistance"->Phase4Content.EXPLOSION_RESISTANCE.holder();
                    case "minecraft:bounciness"->Phase4Content.BOUNCINESS.holder();
                    case "minecraft:friction_modifier"->Phase4Content.FRICTION.holder();
                    case "minecraft:air_drag_modifier"->Phase4Content.AIR_DRAG.holder();
                    default->throw new IllegalArgumentException("Unsupported final archetype attribute "+key);
                };
                String original=a.get("id").getAsString();AttributeModifier.Operation op=switch(a.get("operation").getAsString()){case "add_value"->AttributeModifier.Operation.ADD_VALUE;case "add_multiplied_base"->AttributeModifier.Operation.ADD_MULTIPLIED_BASE;case "add_multiplied_total"->AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;default->throw new IllegalArgumentException("Unknown attribute operation");};
                modifiers.add(new Modifier(attribute,new AttributeModifier(ResourceLocation.parse(original),a.get("amount").getAsDouble(),op)));
            }
            JsonObject sounds=v.getAsJsonObject("sound_settings"),knock=v.getAsJsonObject("knockback_modifiers"),explosion=v.getAsJsonObject("explosion");
            result.add(new Archetype(id,TagKey.create(Registries.ITEM,ResourceLocation.parse(v.get("items").getAsString().substring(1))),List.copyOf(modifiers),v.has("buoyant")&&v.get("buoyant").getAsBoolean(),v.has("location_based_effects"),v.has("contact_damage"),explosion==null?-1:explosion.get("fuse").getAsInt(),explosion==null?0:explosion.get("power").getAsFloat(),explosion!=null&&explosion.get("causes_fire").getAsBoolean(),knock.get("horizontal_power").getAsFloat(),knock.get("vertical_power").getAsFloat(),sounds.get("hit_sound").getAsString().replace("minecraft:",""),sounds.get("push_sound").getAsString().replace("minecraft:",""),sounds.get("push_sound_cooldown").getAsFloat(),sounds.get("push_sound_impulse_threshold").getAsFloat()));
        }return List.copyOf(result);
    }
    public static List<Archetype> matching(ItemStack stack){return stack.isEmpty()?List.of():definitions().stream().filter(a->stack.is(a.items())).toList();}
    private SulfurArchetypes(){}
}
