package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(OreFeature.class)
public abstract class OreFeatureMixin {
 // Native26.3 RuleTest.test now receives the candidate position directly.
 private static boolean deepfreeze$ore(RuleTest rule,BlockState state,RandomSource random,@Local(argsOnly=true) BlockPos.MutableBlockPos pos){return IceWorldgen.testOre(rule,state,random,pos);}
}
