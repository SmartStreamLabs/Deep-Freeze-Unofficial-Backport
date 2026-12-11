package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
/** Apply the existing five advancement deltas before the native codec binds registry holders. */
@Mixin(targets="net.minecraft.resources.RegistryLoadTask$PendingRegistration")
public abstract class AdvancementResourceDataMixin {
 @ModifyExpressionValue(method="loadFromResource",at=@At(value="INVOKE",target="Lnet/minecraft/util/StrictJsonParser;parse(Ljava/io/Reader;)Lcom/google/gson/JsonElement;",remap=false))
 private static JsonElement deepfreeze$data(JsonElement original,@Local(argsOnly=true) ResourceKey<?> key){return key.registry().equals(Identifier.withDefaultNamespace("advancement"))?com.smartstreamlabs.deepfreeze.phase4.ReleaseAdvancements.patchResource(key.identifier(),original):original;}
}
