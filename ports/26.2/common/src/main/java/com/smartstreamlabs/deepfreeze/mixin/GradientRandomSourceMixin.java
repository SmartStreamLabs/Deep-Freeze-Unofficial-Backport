package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import com.smartstreamlabs.deepfreeze.worldgen.GradientRandomSource;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
/** Restrict the precision bridge to this mod's existing gradient key, at construction only. */
@Mixin(Noises.class)
public abstract class GradientRandomSourceMixin {
 @ModifyExpressionValue(method="instantiate",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;fromHashOf(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/util/RandomSource;"))
 private static RandomSource deepfreeze$gradient(RandomSource original,@Local(argsOnly=true)ResourceKey<NormalNoise.NoiseParameters> key){return key.identifier().getNamespace().equals("minecraft")&&key.identifier().getPath().equals("ice_cave_gradient")?new GradientRandomSource(original):original;}
}
