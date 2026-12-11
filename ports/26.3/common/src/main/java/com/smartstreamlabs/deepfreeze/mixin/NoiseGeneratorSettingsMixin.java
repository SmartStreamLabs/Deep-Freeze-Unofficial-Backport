package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.level.levelgen.material.MaterialSystem;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import com.smartstreamlabs.deepfreeze.worldgen.IceSurface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
/** Wrap the effective rule at its consumer, after optional loader/mod routing.
 * TerraBlender cancels the settings accessor at HEAD, bypassing its body.
 * Keep the existing mixin identity while avoiding that accessor entirely. */
@Mixin(MaterialSystem.class)
public abstract class NoiseGeneratorSettingsMixin {
 @ModifyVariable(method={"buildSurface","topMaterial"},at=@At("HEAD"),argsOnly=true,ordinal=0)
 private MaterialRule deepfreeze$effectiveSurface(MaterialRule rule){
  return com.smartstreamlabs.deepfreeze.worldgen.BootstrapScope.vanillaOnly()?rule:IceSurface.wrap(rule);
 }
}
