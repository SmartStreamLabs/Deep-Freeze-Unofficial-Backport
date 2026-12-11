package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.world.entity.EntityTypes;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import com.smartstreamlabs.deepfreeze.phase4.*;
import com.smartstreamlabs.deepfreeze.registry.SaveFormats;
import net.minecraft.nbt.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.datafix.*;
import net.minecraft.util.datafix.fixes.References;


public final class PortMigrationTests {
 @GameTest(template="deepfreeze_backport:empty",batch="port_migration")
 public static void original_frostbite_equipment_count_and_baby_are_preserved(GameTestHelper h)throws Exception{
  var frost=GameplayContent.FROSTBITE.get().create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);var tag=new CompoundTag();Qa1211.save(frost,tag);
  tag.putBoolean("IsBaby",true);tag.put("Attributes",TagParser.parseCompoundFully("{values:[{Name:'minecraft:generic.movement_speed',Base:0.21d}]}").getListOrEmpty("values"));tag.remove("attributes");
  tag.put("HandItems",TagParser.parseCompoundFully("{values:[{id:'minecraft:ice_ball',Count:7b},{}]}").getListOrEmpty("values"));
  var passengers=TagParser.parseCompoundFully("{values:[{id:'minecraft:frostbite',IsBaby:1b,HandItems:[{id:'minecraft:ice_ball',Count:3b},{}]}]}").getListOrEmpty("values");tag.put("Passengers",passengers.copy());
  Qa1211.load(frost,tag);check(frost.isBaby()&&frost.getMainHandItem().is(GameplayContent.ICE_BALL.get())&&frost.getMainHandItem().getCount()==7,"original Frostbite legacy entity schema preserves seven Ice Balls and baby state");
  check(com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.list(tag,"Passengers",Tag.TAG_COMPOUND).equals(passengers),"separately loaded passenger payload is retained exactly");h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="port_migration")
 public static void exact_original_saved_entity_chunk_freezing_survives(GameTestHelper h)throws Exception{
  CompoundTag old;try(var stream=PortMigrationTests.class.getResourceAsStream("/migration/old-frozen-entity-chunk.nbt")){old=NbtIo.readCompressed(stream,NbtAccounter.unlimitedHeap());}
  var converted=DataFixTypes.ENTITY_CHUNK.updateToCurrentVersion(DataFixers.getDataFixer(),old,old.getIntOr("DataVersion",0));
  var actual=com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.list(converted,"Entities",Tag.TAG_COMPOUND).stream().map(t->(CompoundTag)t).filter(t->com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.list(t,"Tags",Tag.TAG_STRING).contains(StringTag.valueOf("frozen"))).findFirst().orElseThrow();
  System.out.println("PORT_MIGRATION_EXACT_CHUNK_EFFECT_TAG "+actual);
  var cow=EntityTypes.COW.create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);Qa1211.load(cow,actual);check(cow.hasEffect(GameplayContent.FREEZING.holder()),"exact original complete entity chunk retains its original Freezing");h.succeed();
 }
 private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
 @GameTest(template="deepfreeze_backport:empty",batch="port_migration")
 public static void original_forge_freezing_survives_native_entity_datafix(GameTestHelper h)throws Exception{
  var old=TagParser.parseCompoundFully("{id:'minecraft:cow',ActiveEffects:[{'forge:id':'minecraft:freezing',Id:0b,Amplifier:0b,Duration:900,Ambient:1b,ShowParticles:0b,ShowIcon:0b}]}");
  var converted=(CompoundTag)DataFixers.getDataFixer().update(References.ENTITY_TREE,new com.mojang.serialization.Dynamic<>(NbtOps.INSTANCE,old),3465,net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version()).getValue();
  System.out.println("PORT_MIGRATION_NATIVE_EFFECT_TAG "+converted);
  var cow=net.minecraft.world.entity.EntityTypes.COW.create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);var saved=new CompoundTag();Qa1211.save(cow,saved);saved.merge(converted);Qa1211.load(cow,saved);
  var effect=cow.getEffect(GameplayContent.FREEZING.holder());check(effect!=null&&effect.getDuration()==900&&effect.isAmbient()&&!effect.isVisible()&&!effect.showIcon(),"preserve explicit Forge Freezing ID, duration and flags through actual vanilla DFU");h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="port_migration")
 public static void original_bucket_component_and_absorbed_item_are_preserved(GameTestHelper h)throws Exception{
  var old=TagParser.parseCompoundFully("{id:'minecraft:sulfur_cube_bucket',Count:1b,tag:{Age:-24000,age_locked:1b,Health:3.0f,absorbed_block:{id:'minecraft:blue_ice',Count:1b},kept_user_tag:37}}");
  var stack=Qa1211.parse(h.getLevel().registryAccess(),SaveFormats.item(old)).orElseThrow();
  check(stack.has(DataComponents.BUCKET_ENTITY_DATA),"old bucket payload moved to native component");
  check(stack.get(DataComponents.CUSTOM_DATA).copyTag().getIntOr("kept_user_tag",0)==37,"unrelated user custom data preserved");
  var cube=Phase4Content.SULFUR_CUBE.get().create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);cube.loadFromBucketTag(stack.get(DataComponents.BUCKET_ENTITY_DATA).copyTag());
  check(cube.isBaby()&&cube.isAgeLocked()&&cube.getAge()==-24000&&cube.getHealth()==3&&cube.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY).is(Items.BLUE_ICE)&&cube.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY).getCount()==1,"old bucket data loads actual cube with its original state");h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="port_migration")
 public static void legacy_cold_conversion_state_survives_loader_data_change(GameTestHelper h){
  var original=EntityTypes.ZOMBIE.create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);var tag=new CompoundTag();Qa1211.save(original,tag);tag.remove("NeoForgeData");var data=new CompoundTag();data.putBoolean(GameplayEvents.SHAKING,true);data.putInt(GameplayEvents.COLD_TIME,140);data.putInt(GameplayEvents.CONVERSION,217);tag.put("ForgeData",data);
  var loaded=EntityTypes.ZOMBIE.create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);Qa1211.load(loaded,tag);var actual=com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(loaded);
  check(actual.getBooleanOr(GameplayEvents.SHAKING,false)&&actual.getIntOr(GameplayEvents.CONVERSION,0)==217&&actual.getIntOr(GameplayEvents.COLD_TIME,0)==140,"ongoing original conversion fields survive");h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="port_migration")
 public static void legacy_absorbed_stack_preserves_custom_name_and_count(GameTestHelper h)throws Exception{
  var old=TagParser.parseCompoundFully("{id:'minecraft:blue_ice',Count:1b,tag:{display:{Name:'{\"text\":\"Original ice\"}'}}}");
  var parsed=Qa1211.parse(h.getLevel().registryAccess(),SaveFormats.item(old)).orElseThrow();
  check(parsed.is(Items.BLUE_ICE)&&parsed.getCount()==1&&parsed.getHoverName().getString().equals("Original ice"),"native item datafix retains legacy contained item metadata");
  var cube=Phase4Content.SULFUR_CUBE.get().create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);var saved=new CompoundTag();Qa1211.save(cube,saved);saved.putInt("Age",-24000);saved.putBoolean("age_locked",true);saved.putBoolean("AgeLocked",false);saved.put("absorbed_block",old);saved.remove("equipment");Qa1211.load(cube,saved);
  check(cube.isBaby()&&cube.isAgeLocked()&&cube.getAge()==-24000&&cube.getItemBySlot(EquipmentSlot.BODY).is(Items.BLUE_ICE)&&cube.getItemBySlot(EquipmentSlot.BODY).getHoverName().getString().equals("Original ice"),"actual legacy cube load preserves locked age and named body");
  var empty=Phase4Content.SULFUR_CUBE.get().create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);saved.remove("absorbed_block");saved.remove("equipment");Qa1211.load(empty,saved);check(empty.isBaby()&&empty.isAgeLocked(),"empty legacy cube also preserves locked age without body marker");h.succeed();
 }
 public PortMigrationTests(){}
}
