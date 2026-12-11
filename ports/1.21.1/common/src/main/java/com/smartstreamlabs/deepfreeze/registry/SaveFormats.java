package com.smartstreamlabs.deepfreeze.registry;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.util.datafix.*;
import net.minecraft.util.datafix.fixes.References;

/** Load-time bridges for this mod's private 1.20.1 saved payloads only. */
public final class SaveFormats {
 public static CompoundTag item(CompoundTag input){
  if(!input.contains("Count",Tag.TAG_ANY_NUMERIC)||input.contains("count"))return input;
  var source=NamespaceIds.item(input.copy());
  return (CompoundTag)DataFixers.getDataFixer().update(References.ITEM_STACK,new Dynamic<>(NbtOps.INSTANCE,source),3465,net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()).getValue();
 }
 public static void bucket(ItemStack stack){
  if(!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("minecraft:sulfur_cube_bucket")||stack.has(DataComponents.BUCKET_ENTITY_DATA))return;
  var custom=stack.get(DataComponents.CUSTOM_DATA);if(custom==null)return;
  var old=custom.copyTag();var bucket=new CompoundTag();
  for(String key:java.util.List.of("NoAI","Silent","NoGravity","Glowing","Invulnerable","Health","Age","PersistenceRequired","age_locked","absorbed_block"))if(old.contains(key))bucket.put(key,old.get(key).copy());
  if(bucket.isEmpty())return;
  if(bucket.contains("absorbed_block",Tag.TAG_COMPOUND))bucket.put("absorbed_block",item(bucket.getCompound("absorbed_block")));
  stack.set(DataComponents.BUCKET_ENTITY_DATA,CustomData.of(bucket));
  for(String key:bucket.getAllKeys())old.remove(key);
  if(old.isEmpty())stack.remove(DataComponents.CUSTOM_DATA);else stack.set(DataComponents.CUSTOM_DATA,CustomData.of(old));
 }
 public static void entityData(net.minecraft.world.entity.Entity entity,CompoundTag tag){
  // An unknown backported entity in a 1.20 entity chunk can make vanilla DFU
  // leave the entire chunk unchanged, including its ordinary vanilla mobs.
  // Upgrade only a legacy entity payload being loaded, using its inherited
  // vanilla schema where the original type has no 1.20 schema entry.
  if(tag.contains("Attributes",Tag.TAG_LIST)||tag.contains("ActiveEffects",Tag.TAG_LIST)){
   var id=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
   if(id.getNamespace().equals("minecraft")){
    String schema=switch(id.getPath()){case "frostbite"->"minecraft:zombie";case "sulfur_cube"->"minecraft:slime";case "ice_ball"->"minecraft:snowball";default->id.toString();};
    CompoundTag input=tag.copy();boolean hadId=input.contains("id");String savedId=input.getString("id");input.putString("id",schema);
    // Passengers are loaded separately by EntityType; one unknown passenger
    // must not prevent this entity's own standard fields from being upgraded.
    Tag passengers=input.get("Passengers");input.remove("Passengers");
    CompoundTag fixed=(CompoundTag)DataFixers.getDataFixer().update(References.ENTITY_TREE,new Dynamic<>(NbtOps.INSTANCE,input),3465,net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()).getValue();
    if(hadId)fixed.putString("id",savedId);else fixed.remove("id");
    if(passengers!=null)fixed.put("Passengers",passengers);
    for(String key:java.util.List.copyOf(tag.getAllKeys()))tag.remove(key);tag.merge(fixed);
   }
  }
  if(!tag.contains("ForgeData",Tag.TAG_COMPOUND))return;
  CompoundTag old=tag.getCompound("ForgeData"),target=tag.getCompound("NeoForgeData");boolean changed=false;
  for(String key:java.util.List.of("deepfreezeColdTime","deepfreezeConversionTime","deepfreezeConverting","deepfreezeParticleActive","deepfreezeParticleColors","deepfreezeParticleAmbient"))if(old.contains(key)&&!target.contains(key)){target.put(key,old.get(key).copy());changed=true;}
  if(changed)tag.put("NeoForgeData",target);
 }
 private SaveFormats(){}
}
