package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.world.entity.EntityTypes;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
public final class EntityTagPortTests {
 private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
 private static void tag(Entity entity,String name){check(entity.getType().builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE,Identifier.withDefaultNamespace(name))),"verified original tag "+name+" missing from "+entity.getType());}
 @GameTest(template="deepfreeze_backport:empty",batch="entity_tags",timeoutTicks=40)
 public static void original_undead_and_cube_tags_use_native_systems(GameTestHelper h){
  var f=GameplayContent.FROSTBITE.get().create(h.getLevel(),EntitySpawnReason.COMMAND);
  for(String name:java.util.List.of("zombies","undead","can_breathe_under_water","inverted_healing_and_harm","sensitive_to_smite","burn_in_daylight","no_anger_from_wind_charge","wither_friends","ignores_poison_and_regen","freeze_immune_entity_types"))tag(f,name);
  check(f.canBreatheUnderwater(),"native underwater breathing");
  check(f.isInvertedHealAndHarm(),"native undead healing/harm inversion");
  check(!f.canBeAffected(new MobEffectInstance(MobEffects.POISON,100)),"native poison immunity");
  check(!f.canBeAffected(new MobEffectInstance(MobEffects.REGENERATION,100)),"native regeneration immunity");
  var cube=BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("sulfur_cube")).create(h.getLevel(),EntitySpawnReason.COMMAND);
  for(String name:java.util.List.of("cannot_be_pushed_onto_boats","non_controlling_rider","not_scary_for_pufferfish"))tag(cube,name);
  for(String name:java.util.List.of("camel_husk","zombie_nautilus")){var type=BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(name));check(type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE,Identifier.withDefaultNamespace("freeze_immune_entity_types"))),"original undead freezing immunity for target-native "+name);}
  h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="entity_tags",timeoutTicks=1050)
 public static void submerged_frostbite_survives_full_conversion_without_invulnerability(GameTestHelper h){
  var level=h.getLevel();var p=h.absolutePos(new BlockPos(3,2,3));
  for(var q:BlockPos.betweenClosed(p.offset(-2,-1,-2),p.offset(2,3,2)))level.setBlock(q,Blocks.STONE.defaultBlockState(),2);
  for(var q:BlockPos.betweenClosed(p.offset(-1,0,-1),p.offset(1,2,1)))level.setBlock(q,Blocks.WATER.defaultBlockState(),2);
  var f=GameplayContent.FROSTBITE.get().create(level,EntitySpawnReason.COMMAND);f.snapTo(p.getX()+.5,p.getY(),p.getZ()+.5,0,0);f.setPersistenceRequired();f.setNoGravity(true);f.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);level.addFreshEntity(f);
  h.runAfterDelay(620,()->{check(f.isAlive(),"unprotected Frostbite must survive past the native drowning deadline");check(f.isUnderWaterConverting(),"fixture actor actually ticked through 600 submerged ticks");check(f.getAirSupply()==f.getMaxAirSupply(),"air must not deplete while submerged");});
  h.runAfterDelay(940,()->{var targets=level.getEntitiesOfClass(Zombie.class,new AABB(p).inflate(3),e->e.getType()==EntityTypes.ZOMBIE);var diagnostic=new net.minecraft.nbt.CompoundTag();Qa1211.save(f,diagnostic);check(targets.size()==1,"full natural-timer conversion: count="+targets.size()+" sourcePos="+f.position()+" alive="+f.isAlive()+" removed="+f.isRemoved()+" data="+diagnostic);check(targets.getFirst().getMaxHealth()==20F,"native converted zombie health");check(f.isRemoved(),"original Frostbite replaced");targets.getFirst().discard();h.succeed();});
 }
}
