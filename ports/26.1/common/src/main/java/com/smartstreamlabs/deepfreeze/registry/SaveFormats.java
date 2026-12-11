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
  if(!com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.contains(input,"Count",99)||input.contains("count"))return input;
  var source=NamespaceIds.item(input.copy());
  return (CompoundTag)DataFixers.getDataFixer().update(References.ITEM_STACK,new Dynamic<>(NbtOps.INSTANCE,source),3465,net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version()).getValue();
 }
 public static void bucket(ItemStack stack){
  if(!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("minecraft:sulfur_cube_bucket")||stack.has(DataComponents.BUCKET_ENTITY_DATA))return;
  var custom=stack.get(DataComponents.CUSTOM_DATA);if(custom==null)return;
  var old=custom.copyTag();var bucket=new CompoundTag();
  for(String key:java.util.List.of("NoAI","Silent","NoGravity","Glowing","Invulnerable","Health","Age","PersistenceRequired","age_locked","absorbed_block"))if(old.contains(key))bucket.put(key,old.get(key).copy());
  if(bucket.isEmpty())return;
  if(com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.contains(bucket,"absorbed_block",Tag.TAG_COMPOUND))bucket.put("absorbed_block",item(bucket.getCompoundOrEmpty("absorbed_block")));
  stack.set(DataComponents.BUCKET_ENTITY_DATA,CustomData.of(bucket));
  for(String key:bucket.keySet())old.remove(key);
  if(old.isEmpty())stack.remove(DataComponents.CUSTOM_DATA);else stack.set(DataComponents.CUSTOM_DATA,CustomData.of(old));
 }
 public static void entityData(net.minecraft.world.entity.Entity entity,CompoundTag tag){
  // An unknown backported entity in a 1.20 entity chunk can make vanilla DFU
  // leave the entire chunk unchanged, including its ordinary vanilla mobs.
  // Upgrade only a legacy entity payload being loaded, using its inherited
  // vanilla schema where the original type has no 1.20 schema entry.
  boolean from120=NativeSaveAccess.contains(tag,"Attributes",Tag.TAG_LIST)||NativeSaveAccess.contains(tag,"ActiveEffects",Tag.TAG_LIST)||NativeSaveAccess.contains(tag.getCompoundOrEmpty("Item"),"Count",99);
  // Non-living 1.21.1 entities have neither attributes nor equipment. Their
  // retired FallDistance field still identifies a pre-26.1 payload, including
  // JSON custom names and projectile item components needing native DFU.
  boolean from121=tag.contains("FallDistance")||tag.contains("HandItems")||tag.contains("ArmorItems")||tag.getListOrEmpty("attributes").stream().anyMatch(value->value instanceof CompoundTag attribute&&legacyAttribute(attribute.getStringOr("id","")));
  if(from120||from121){
   var id=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
   if(id.getNamespace().equals("minecraft")){
    String schema=switch(id.getPath()){case "frostbite"->"minecraft:zombie";case "sulfur_cube"->"minecraft:slime";case "ice_ball"->"minecraft:snowball";default->id.toString();};
    CompoundTag input=tag.copy();boolean hadId=input.contains("id");String savedId=input.getStringOr("id","");input.putString("id",schema);
    // Passengers are loaded separately by EntityType; one unknown passenger
    // must not prevent this entity's own standard fields from being upgraded.
    Tag passengers=input.get("Passengers");input.remove("Passengers");
    CompoundTag fixed=(CompoundTag)DataFixers.getDataFixer().update(References.ENTITY_TREE,new Dynamic<>(NbtOps.INSTANCE,input),from120?3465:3955,net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version()).getValue();
    if(hadId)fixed.putString("id",savedId);else fixed.remove("id");
    if(passengers!=null)fixed.put("Passengers",passengers);
    for(String key:java.util.List.copyOf(tag.keySet()))tag.remove(key);tag.merge(fixed);
   }
  }
  if(!com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.contains(tag,"ForgeData",Tag.TAG_COMPOUND))return;
  CompoundTag old=tag.getCompoundOrEmpty("ForgeData"),target=tag.getCompoundOrEmpty("NeoForgeData");boolean changed=false;
  for(String key:java.util.List.of("deepfreezeColdTime","deepfreezeConversionTime","deepfreezeConverting","deepfreezeParticleActive","deepfreezeParticleColors","deepfreezeParticleAmbient"))if(old.contains(key)&&!target.contains(key)){target.put(key,old.get(key).copy());changed=true;}
  if(changed)tag.put("NeoForgeData",target);
 }
 /** Native DFU removed these 1.21.1 attribute prefixes in later schemas. */
 public static boolean legacyAttribute(String id){return id.startsWith("minecraft:generic.")||id.startsWith("minecraft:player.")||id.startsWith("minecraft:zombie.")||id.startsWith("minecraft:horse.");}
 /** Upgrade retired Copper Chest container payloads that vanilla's older schemas did not know. Runs only while loading one matching legacy block entity. */
 public static void blockEntityData(CompoundTag tag){
  var old=net.minecraft.resources.Identifier.tryParse(tag.getStringOr("id",""));if(old==null||NamespaceIds.REMOVALS.stream().noneMatch(row->row.registry().toString().equals("minecraft:block_entity_type")&&row.oldId().equals(old)))return;
  boolean legacyName=tag.getString("CustomName").map(value->value.startsWith("{")||(!value.isEmpty()&&value.charAt(0)==34)).orElse(false);
  boolean legacyItems=tag.getListOrEmpty("Items").stream().anyMatch(value->value instanceof CompoundTag item&&item.contains("Count"));
  if(!tag.getString("Lock").isPresent()&&!legacyName&&!legacyItems)return;
  var legacyLock=tag.getString("Lock");var existingLock=tag.get("lock");
  var canonical=NamespaceIds.canonical(net.minecraft.resources.Identifier.withDefaultNamespace("block_entity_type"),old);
  var input=tag.copy();input.putString("id","minecraft:chest");
  var fixed=(CompoundTag)DataFixers.getDataFixer().update(References.BLOCK_ENTITY,new Dynamic<>(NbtOps.INSTANCE,input),legacyItems?3465:3955,net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version()).getValue();
  // Legacy Lock is a literal item name. The fallback DFU schema leaves JSON
  // quotation marks in its predicate; 26.1 expects the literal component text.
  // Keep an already-modern predicate intact when legacy metadata also exists.
  if(existingLock!=null)fixed.put("lock",existingLock.copy());
  else if(legacyLock.isPresent()){
   if(legacyLock.get().isEmpty())fixed.remove("lock");
   else {var components=new CompoundTag();components.putString("minecraft:custom_name",legacyLock.get());var predicate=new CompoundTag();predicate.put("components",components);fixed.put("lock",predicate);}
  }
  fixed.putString("id",canonical.toString());for(String key:java.util.List.copyOf(tag.keySet()))tag.remove(key);tag.merge(fixed);
 }
 private SaveFormats(){}
}
