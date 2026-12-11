package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
/** Apply the existing five advancement deltas before the native codec binds registry holders. */
@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class AdvancementResourceDataMixin {
 @ModifyArg(method="scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V",at=@At(value="INVOKE",target="Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;",remap=false),index=1)
 private static Object deepfreeze$data(Object original,@Local(ordinal=0)Identifier location,@Local(ordinal=1)Identifier id){return location.getPath().startsWith("advancement/")?com.smartstreamlabs.deepfreeze.phase4.ReleaseAdvancements.patchResource(id,(JsonElement)original):original;}
}
