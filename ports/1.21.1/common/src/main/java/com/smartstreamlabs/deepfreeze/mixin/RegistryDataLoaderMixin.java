package com.smartstreamlabs.deepfreeze.mixin;
import com.google.gson.JsonElement;
import net.minecraft.resources.*;
import com.smartstreamlabs.deepfreeze.phase4.FrostWalkerEffect;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(RegistryDataLoader.class)
public abstract class RegistryDataLoaderMixin {
 @ModifyExpressionValue(method="loadElementFromResource",at=@At(value="INVOKE",target="Lcom/google/gson/JsonParser;parseReader(Ljava/io/Reader;)Lcom/google/gson/JsonElement;",remap=false))
 private static JsonElement deepfreeze$frostWalker(JsonElement original,@Local(argsOnly=true) ResourceKey<?> key){return com.smartstreamlabs.deepfreeze.compat.TerralithClimateData.adapt(key,FrostWalkerEffect.adapt(key,original));}
}
