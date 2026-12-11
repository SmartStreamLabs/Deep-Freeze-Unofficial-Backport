package com.smartstreamlabs.deepfreeze.mixin;
import com.google.gson.JsonElement;
import net.minecraft.resources.*;
import com.smartstreamlabs.deepfreeze.phase4.FrostWalkerEffect;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(targets="net.minecraft.resources.RegistryLoadTask$PendingRegistration")
public abstract class RegistryDataLoaderMixin {
 @ModifyExpressionValue(method="loadFromResource",at=@At(value="INVOKE",target="Lnet/minecraft/util/StrictJsonParser;parse(Ljava/io/Reader;)Lcom/google/gson/JsonElement;",remap=false))
 private static JsonElement deepfreeze$frostWalker(JsonElement original,@Local(argsOnly=true) ResourceKey<?> key){return com.smartstreamlabs.deepfreeze.compat.TerralithClimateData.adapt(key,FrostWalkerEffect.adapt(key,original));}
}
