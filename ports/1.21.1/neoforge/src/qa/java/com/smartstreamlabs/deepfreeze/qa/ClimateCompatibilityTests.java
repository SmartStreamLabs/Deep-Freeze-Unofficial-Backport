package com.smartstreamlabs.deepfreeze.qa;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Lifecycle;
import com.smartstreamlabs.deepfreeze.compat.TerralithClimateCompatibility;
import com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen;
import java.util.List;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.*;
import net.minecraft.world.level.biome.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("deepfreeze_backport") @PrefixGameTestTemplate(false)
public final class ClimateCompatibilityTests {
 @GameTest(template="empty",timeoutTicks=40) public static void terralith_climate_is_additive_and_idempotent(GameTestHelper helper)throws Exception{
  var real=helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
  var fixture=new MappedRegistry<Biome>(Registries.BIOME,Lifecycle.stable());
  var key=ResourceKey.create(Registries.BIOME,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("terralith","qa_only"));fixture.register(key,real.getOrThrow(Biomes.PLAINS),net.minecraft.core.RegistrationInfo.BUILT_IN);
  var terralith=fixture.getHolderOrThrow(key);var ice=real.getHolderOrThrow(IceWorldgen.BIOME);
  var point=Climate.parameters(0,0,0,0,0,0,0);var original=Pair.of(point,(net.minecraft.core.Holder<Biome>)terralith);
  var source=MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(List.of(original)));
  if(source.possibleBiomes().contains(ice))throw new AssertionError("Fixture already contains ice");
  if(TerralithClimateCompatibility.augment(source,ice)!=1)throw new AssertionError("Insertion count");
  if(!source.possibleBiomes().containsAll(List.of(terralith,ice)))throw new AssertionError("Possible biomes not updated");
  if(!source.getNoiseBiome(Climate.target(0,0,0,0,0,0)).equals(terralith))throw new AssertionError("Original climate entry displaced");
  if(!source.getNoiseBiome(Climate.target(-.9F,0,-.5F,0,.5F,.8F)).equals(ice))throw new AssertionError("Verified cell not discoverable");
  if(TerralithClimateCompatibility.augment(source,ice)!=-1)throw new AssertionError("Repeated insertion");
  var ordinary=MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(List.of(Pair.of(point,real.getHolderOrThrow(Biomes.PLAINS)))));
  if(TerralithClimateCompatibility.augment(ordinary,ice)!=-1||ordinary.possibleBiomes().contains(ice))throw new AssertionError("Unrelated source changed");
  helper.succeed();
 }
}
