package com.smartstreamlabs.deepfreeze.phase4;
import com.google.gson.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.phys.Vec3;
/** Adapter for the existing verified Frost Walker rule after enchantments became data-driven. */
public enum FrostWalkerEffect implements EnchantmentLocationBasedEffect {
 INSTANCE;
 public static final MapCodec<FrostWalkerEffect> CODEC=MapCodec.unit(INSTANCE);
 public void onChangedBlock(ServerLevel level,int enchantmentLevel,EnchantedItemInUse item,Entity entity,Vec3 pos,boolean active){if(entity instanceof LivingEntity living)IceInteractions.frostWalker(living,level,BlockPos.containing(pos),enchantmentLevel);}
 public MapCodec<FrostWalkerEffect> codec(){return CODEC;}
 /** Touch only the matching native definition; retain conditions, other effects
  * and customized unrelated data. No default Minecraft JSON is redistributed. */
 public static JsonElement adapt(ResourceKey<?> key,JsonElement value){
  if(!key.isFor(Registries.ENCHANTMENT)||!key.identifier().toString().equals("minecraft:frost_walker")||!value.isJsonObject())return value;
  JsonObject object=value.getAsJsonObject();JsonObject effects=object.getAsJsonObject("effects");if(effects==null)return value;
  var locations=effects.getAsJsonArray("minecraft:location_changed");if(locations==null)return value;
  JsonObject copy=null;
  for(int i=0;i<locations.size();i++){
   if(!(locations.get(i) instanceof JsonObject row)||!(row.get("effect") instanceof JsonObject effect)||!nativeDisk(effect))continue;
   if(copy==null)copy=object.deepCopy();
   JsonObject replacement=new JsonObject();replacement.addProperty("type","deepfreeze_backport:frost_walker");
   copy.getAsJsonObject("effects").getAsJsonArray("minecraft:location_changed").get(i).getAsJsonObject().add("effect",replacement);
  }
  return copy==null?value:copy;
 }
 private static boolean nativeDisk(JsonObject effect){
  try{
   if(!effect.get("type").getAsString().equals("minecraft:replace_disk")||!effect.getAsJsonObject("block_state").getAsJsonObject("state").get("Name").getAsString().equals("minecraft:frosted_ice"))return false;
   JsonObject radius=effect.getAsJsonObject("radius"),linear=radius.getAsJsonObject("value");var offset=effect.getAsJsonArray("offset");
   return effect.get("height").getAsDouble()==1&&radius.get("type").getAsString().equals("minecraft:clamped")&&radius.get("min").getAsDouble()==0&&radius.get("max").getAsDouble()==16&&linear.get("type").getAsString().equals("minecraft:linear")&&linear.get("base").getAsDouble()==3&&linear.get("per_level_above_first").getAsDouble()==1&&offset.get(0).getAsInt()==0&&offset.get(1).getAsInt()==-1&&offset.get(2).getAsInt()==0;
  }catch(RuntimeException customShape){return false;}
 }
}
