package com.smartstreamlabs.deepfreeze.mixin;
import java.util.function.Consumer;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.*;
import com.smartstreamlabs.deepfreeze.worldgen.IceWorldgen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
 @Inject(method="addUndergroundBiomes",at=@At("TAIL"))
 private void deepfreeze$climate(Consumer<Pair<Climate.ParameterPoint,ResourceKey<Biome>>> output,CallbackInfo ci){if(!com.smartstreamlabs.deepfreeze.worldgen.BootstrapScope.vanillaOnly())IceWorldgen.appendClimate(output);}
}
