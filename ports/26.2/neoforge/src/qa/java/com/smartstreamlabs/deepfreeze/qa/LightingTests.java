package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.JsonParser;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("deepfreeze_backport") @PrefixGameTestTemplate(false)
public final class LightingTests {
 @GameTest(template="phase4_empty",batch="lighting") public static void all_official_light_states(GameTestHelper h)throws Exception{
  var stream=LightingTests.class.getResourceAsStream("/lighting/official-blockstates.json");if(stream==null)throw new AssertionError("Missing actual release probe facts");
  var registry=h.getLevel().registryAccess().lookupOrThrow(Registries.BLOCK);var expected=new HashMap<String,Integer>();
  try(var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)){
   for(var row:JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("states")){
    var fact=row.getAsJsonObject();if(fact.get("emissive_rendering").getAsBoolean())throw new AssertionError("Unexpected official emissive state");
    expected.put(fact.get("state").getAsString(),fact.get("light_emission").getAsInt());
   }
  }
  int checked=0;var pos=h.absolutePos(new BlockPos(2,2,2));
  for(String name:new String[]{"icicle","ice_crystal","packed_ice","brittle_ice","ice","blue_ice","frosted_ice","packed_ice_bricks","chiseled_packed_ice","packed_ice_brick_stairs","packed_ice_brick_slab","packed_ice_brick_wall"}){
   var modId=net.minecraft.resources.Identifier.fromNamespaceAndPath("deepfreeze_backport",name);var id=registry.containsKey(modId)?modId:net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft",name);var block=registry.getValue(id);
   if(block==null||block==Blocks.AIR)throw new AssertionError("Missing lighting block "+id);
   for(var state:block.getStateDefinition().getPossibleStates()){
    String key=state.toString().replace("deepfreeze_backport:","minecraft:");Integer emission=expected.remove(key);
    if(emission==null||state.getLightEmission(h.getLevel(),pos)!=emission||state.emissiveRendering())throw new AssertionError("Official light mismatch "+state+" expected="+emission);
    checked++;
   }
  }
  if(checked!=475||!expected.isEmpty())throw new AssertionError("Incomplete original blockstate coverage "+checked);
  if(Blocks.PACKED_ICE.defaultBlockState().getLightDampening()!=15)throw new AssertionError("Vanilla Packed Ice opacity changed");
  System.out.println("LIGHTING_ALL_STATES_PASS count="+checked+" icicle=0 crystal=4 emissive=false packed_ice_opacity=15");h.succeed();
 }
 @GameTest(template="phase4_empty",batch="lighting",timeoutTicks=400) public static void crystal_light_updates_and_dark_icicle(GameTestHelper h){
  var level=h.getLevel();var base=h.absolutePos(BlockPos.ZERO);
  // Keep the closed lighting chamber within one loaded chunk. The randomized
  // GameTest origin can otherwise put the source across its forced chunk edge.
  var origin=new BlockPos(((base.getX()+15)&~15)+3,base.getY(),((base.getZ()+15)&~15)+3);
  for(var p:BlockPos.betweenClosed(origin,origin.offset(8,8,8))){int x=p.getX()-origin.getX(),y=p.getY()-origin.getY(),z=p.getZ()-origin.getZ();level.setBlock(p,(x==0||x==8||y==0||y==8||z==0||z==8?Blocks.STONE:Blocks.AIR).defaultBlockState(),3);}
  var source=origin.offset(4,2,4);level.setBlock(source.below(),Blocks.PACKED_ICE.defaultBlockState(),3);level.setBlock(source,GameplayContent.ICE_CRYSTAL.get().defaultBlockState(),3);
  h.startSequence().thenIdle(20).thenWaitUntil(()->{
   for(int distance=0;distance<=4;distance++){var p=source.east(distance);int expected=Math.max(0,4-distance);if(level.getBrightness(LightLayer.BLOCK,p)!=expected||level.getBrightness(LightLayer.SKY,p)!=0)throw new GameTestAssertException("Crystal propagation at distance "+distance+" block="+level.getBrightness(LightLayer.BLOCK,p)+" sky="+level.getBrightness(LightLayer.SKY,p)+" light_pending="+level.getChunkSource().getLightEngine().hasLightWork());}
  }).thenExecute(()->level.setBlock(source,Blocks.AIR.defaultBlockState(),3)).thenIdle(20).thenWaitUntil(()->{
   for(int distance=0;distance<=4;distance++)if(level.getBrightness(LightLayer.BLOCK,source.east(distance))!=0)throw new GameTestAssertException("Stale light after removing crystal");
  }).thenExecute(()->{level.setBlock(source.above(),Blocks.PACKED_ICE.defaultBlockState(),3);level.setBlock(source,GameplayContent.ICICLE.get().defaultBlockState().setValue(IcicleBlock.TIP_DIRECTION,Direction.DOWN).setValue(IcicleBlock.ATTACHED,true),3);
  }).thenIdle(20).thenWaitUntil(()->{if(level.getBrightness(LightLayer.BLOCK,source)!=0||level.getBrightness(LightLayer.SKY,source)!=0)throw new GameTestAssertException("Icicle or roof produced light");System.out.println("LIGHTING_UPDATES_PASS source=4 neighbors=3,2,1,0 removed=0 icicle=0 sky=0");}).thenSucceed();
 }
}
