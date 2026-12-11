package com.smartstreamlabs.deepfreeze.qa;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.level.gamerules.GameRules;

import com.smartstreamlabs.deepfreeze.gameplay.*;
import com.smartstreamlabs.deepfreeze.phase4.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import com.smartstreamlabs.deepfreeze.qa.FakePlayerFactory;
import java.util.*;


public final class FinalAuditTests {
 private static void check(boolean value,String message){if(!value)throw new GameTestAssertException(message);}
 private static BlockPos pos(GameTestHelper h){return h.absolutePos(new BlockPos(2,3,2));}
 @GameTest(template="deepfreeze_backport:empty",batch="final_audit",timeoutTicks=80)
 public static void mushrooms_place_in_light_but_do_not_spread(GameTestHelper h){
  var level=h.getLevel();var p=pos(h);
  for(var q:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(3,1,3)))level.setBlock(q,q.getY()==p.getY()-1?Blocks.STONE.defaultBlockState():q.getY()==p.getY()+1?Blocks.GLOWSTONE.defaultBlockState():Blocks.AIR.defaultBlockState(),2);
  h.runAfterDelay(5,()->{
   check(level.getRawBrightness(p,0)>=13,"bright placement fixture");
   var player=FakePlayerFactory.getMinecraft(level);
   for(Block mushroom:List.of(Blocks.RED_MUSHROOM,Blocks.BROWN_MUSHROOM)){
    level.setBlock(p,Blocks.AIR.defaultBlockState(),2);var stack=new ItemStack(mushroom);player.setItemInHand(InteractionHand.MAIN_HAND,stack);
    var context=new BlockPlaceContext(level,player,InteractionHand.MAIN_HAND,stack,new BlockHitResult(Vec3.atCenterOf(p.below()),Direction.UP,p.below(),false));
    check(((BlockItem)stack.getItem()).place(context).consumesAction()&&level.getBlockState(p).is(mushroom),"actual mushroom placement on bright stone");
    for(int i=0;i<500;i++)mushroom.defaultBlockState().randomTick(level,p,net.minecraft.util.RandomSource.create(i));
    int count=0;for(var q:BlockPos.betweenClosed(p.offset(-1,0,-1),p.offset(3,0,3)))if(level.getBlockState(q).is(mushroom))count++;
    check(count==1,"bright ordinary stone does not permit spreading");
    level.setBlock(p.below(),Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.TOP),2);check(mushroom.defaultBlockState().canSurvive(level,p),"top slab support");
    level.setBlock(p.below(),Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.HALF,Half.TOP),2);check(mushroom.defaultBlockState().canSurvive(level,p),"inverted stair support");
    level.setBlock(p.below(),Blocks.COBBLESTONE_WALL.defaultBlockState().setValue(WallBlock.UP,false),18);check(!level.getBlockState(p.below()).getValue(WallBlock.UP),"wall fixture has no post");check(!mushroom.defaultBlockState().canSurvive(level,p),"wall without central post rejected");
    level.setBlock(p.below(),Blocks.STONE.defaultBlockState(),2);
   }
   h.succeed();
  });
 }
 @GameTest(template="deepfreeze_backport:empty",batch="final_audit")
 public static void pig_and_strider_actual_boost_endpoints(GameTestHelper h)throws Exception{
  for(var type:List.of(EntityTypes.PIG,EntityTypes.STRIDER)){
   var mob=type.create(h.getLevel(),net.minecraft.world.entity.EntitySpawnReason.COMMAND);var field=Arrays.stream(mob.getClass().getDeclaredFields()).filter(f->f.getType()==ItemBasedSteering.class).findFirst().orElseThrow();field.setAccessible(true);var steering=(ItemBasedSteering)field.get(mob);
   var accessor=(net.minecraft.network.syncher.EntityDataAccessor<Integer>)com.smartstreamlabs.deepfreeze.compat.PortReflection.getPrivateValue(ItemBasedSteering.class,steering,"boostTimeAccessor");
   for(boolean last:List.of(false,true)){
    com.smartstreamlabs.deepfreeze.compat.PortReflection.findField(ItemBasedSteering.class,"boosting").setBoolean(steering,false);var random=new net.minecraft.world.level.levelgen.LegacyRandomSource(1){@Override public int nextInt(int bound){check(bound==561,"original 140..700 inclusive range");return last?bound-1:0;}};
    check(steering.boost(random),"real steering boost starts");check(mob.getEntityData().get(accessor)==(last?700:140),"real synchronized boost endpoint");check(!steering.boost(random),"already boosting is unchanged");
   }
  }h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="final_audit")
 public static void drowned_powder_snow_conversion_and_leather(GameTestHelper h){
  var level=h.getLevel();var p=pos(h);var drowned=EntityTypes.DROWNED.create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);drowned.snapTo(Vec3.atCenterOf(p));drowned.setPermanentlyInvulnerable(true);drowned.addTag("audit_drowned");level.addFreshEntity(drowned);
  drowned.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.LEATHER_HELMET));
  for(int i=0;i<450;i++){drowned.isInPowderSnow=true;GameplayEvents.tickCold(drowned);}check(drowned.isAlive()&&!drowned.isRemoved(),"leather prevents Drowned conversion");
  drowned.setItemSlot(EquipmentSlot.HEAD,ItemStack.EMPTY);
  for(int i=0;i<445&&!drowned.isRemoved();i++){drowned.isInPowderSnow=true;GameplayEvents.tickCold(drowned);}
  check(drowned.isRemoved(),"Drowned actually converted");
  var converted=level.getEntitiesOfClass(Zombie.class,new AABB(p).inflate(2),e->e.getType()==EntityTypes.ZOMBIE);check(!converted.isEmpty(),"Drowned becomes ordinary Zombie, not Frostbite");for(var e:converted)e.discard();h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="final_audit")
 public static void mob_projectile_pot_adventure_and_griefing(GameTestHelper h){
  var level=h.getLevel();var p=pos(h);var prior=level.getServer().getDefaultGameType();boolean grief=level.getGameRules().get(GameRules.MOB_GRIEFING);
  try{
   level.getServer().setDefaultGameType(GameType.ADVENTURE);var owner=EntityTypes.SKELETON.create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);var arrow=new Arrow(level,owner,new ItemStack(Items.ARROW),null);
   for(boolean enabled:List.of(false,true)){
    level.getGameRules().set(GameRules.MOB_GRIEFING,enabled,level.getServer());level.setBlock(p,Blocks.DECORATED_POT.defaultBlockState(),2);
    level.getBlockState(p).onProjectileHit(level,level.getBlockState(p),new BlockHitResult(Vec3.atCenterOf(p),Direction.NORTH,p,false),arrow);
    check(level.getBlockState(p).isAir()==enabled,"actual mob arrow pot impact in Adventure honors mobGriefing");
   }
   level.setBlock(p,Blocks.DECORATED_POT.defaultBlockState(),2);var ball=new Snowball(level,p.getX(),p.getY(),p.getZ(),new ItemStack(Items.SNOWBALL));
   level.getBlockState(p).onProjectileHit(level,level.getBlockState(p),new BlockHitResult(Vec3.atCenterOf(p),Direction.NORTH,p,false),ball);check(level.getBlockState(p).is(Blocks.DECORATED_POT),"ownerless impact cannot bypass Adventure");
  }finally{level.getServer().setDefaultGameType(prior);level.getGameRules().set(GameRules.MOB_GRIEFING,grief,level.getServer());}h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="final_audit")
 public static void actual_dispenser_ignites_tnt_cube(GameTestHelper h){
  var level=h.getLevel();var p=pos(h);level.setBlock(p,Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING,Direction.EAST),2);
  level.setBlock(p.east().below(),Blocks.STONE.defaultBlockState(),2);
  var cube=Phase4Content.SULFUR_CUBE.get().create(level,net.minecraft.world.entity.EntitySpawnReason.COMMAND);cube.setSize(2,true);cube.setNoAi(true);cube.setNoGravity(true);Phase4Tests.setBody(cube,new ItemStack(Items.TNT));cube.snapTo(Vec3.atCenterOf(p.east()));level.addFreshEntity(cube);
  var field=com.smartstreamlabs.deepfreeze.compat.PortReflection.findField(DispenserBlock.class,"DISPENSER_REGISTRY");
  try{var map=(Map<Item,net.minecraft.core.dispenser.DispenseItemBehavior>)field.get(null);var stack=new ItemStack(Items.FLINT_AND_STEEL);var source=new net.minecraft.core.dispenser.BlockSource(level,p,level.getBlockState(p),(net.minecraft.world.level.block.entity.DispenserBlockEntity)level.getBlockEntity(p));boolean prior=level.getGameRules().get(Phase4Content.TNT_EXPLODES);try{level.getGameRules().set(Phase4Content.TNT_EXPLODES,false,level.getServer());map.get(stack.getItem()).dispense(source,stack);check(!cube.isPrimed()&&stack.getDamageValue()==1&&level.getBlockState(p.east()).is(Blocks.FIRE),"official disabled TNT prevents priming but permits ordinary fire placement and its durability cost");level.getGameRules().set(Phase4Content.TNT_EXPLODES,true,level.getServer());map.get(stack.getItem()).dispense(source,stack);check(cube.isPrimed()&&stack.getDamageValue()==2,"registered real flint dispenser primes Cube and uses one additional durability");}finally{level.getGameRules().set(Phase4Content.TNT_EXPLODES,prior,level.getServer());}}catch(IllegalAccessException e){throw new RuntimeException(e);}finally{cube.discard();}h.succeed();
 }
 @GameTest(template="deepfreeze_backport:empty",batch="final_audit")
 public static void canonical_advancement_legacy_progress_roundtrip(GameTestHelper h)throws Exception{
  var server=h.getLevel().getServer();var canonical=net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft","adventure/what_goes_around_comes_around");var old=net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport","adventure/what_goes_around_comes_around");
  var advancement=server.getAdvancements().get(canonical);check(advancement!=null&&advancement.id().equals(canonical),"official advancement ID");check(server.getAdvancements().get(old)==advancement,"legacy lookup aliases to same advancement");
  var profile=new com.mojang.authlib.GameProfile(UUID.randomUUID(),"audit-progress");var dir=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.PLAYER_ADVANCEMENTS_DIR);java.nio.file.Files.createDirectories(dir);var file=dir.resolve(profile.id()+".json");
  java.nio.file.Files.writeString(file,"{\"DataVersion\":3465,\"deepfreeze_backport:adventure/what_goes_around_comes_around\":{\"criteria\":{\"kill_frostbite_with_ice_ball\":\"2026-12-10 12:00:00 +0000\"},\"done\":true}}");
  var player=new net.minecraft.server.level.ServerPlayer(server,h.getLevel(),profile,net.minecraft.server.level.ClientInformation.createDefault());player.connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(server,new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),player,net.minecraft.server.network.CommonListenerCookie.createInitial(player.getGameProfile(),false));
  check(player.getAdvancements().getOrStartProgress(advancement).isDone(),"actual old player progress loaded");player.getAdvancements().save();var saved=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(file)).getAsJsonObject();check(saved.has(canonical.toString())&&!saved.has(old.toString()),"actual save emits canonical advancement");player.getAdvancements().clearTriggers();h.succeed();
 }
}
