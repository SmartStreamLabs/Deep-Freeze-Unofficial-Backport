package com.smartstreamlabs.deepfreeze.mixin;
import com.mojang.serialization.Dynamic;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
/** Vanilla has no numeric mapping for the old Forge-only Freezing effect.
 * Preserve its explicit saved string ID while vanilla converts the other fields. */
@Mixin(net.minecraft.util.datafix.fixes.MobEffectIdFix.class)
public abstract class MobEffectDataFixMixin {
 @WrapMethod(method="updateMobEffectInstance")
 private static Dynamic<?> deepfreeze$effect(Dynamic<?> input,Operation<Dynamic<?>> original){
  String id=input.get("forge:id").asString("");Dynamic<?> fixed=original.call(input);
  return id.equals("minecraft:freezing")||id.equals("deepfreeze_backport:freezing")?fixed.set("id",fixed.createString("minecraft:freezing")):fixed;
 }
}
