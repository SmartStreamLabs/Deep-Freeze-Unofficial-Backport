package com.smartstreamlabs.deepfreeze.neoforge.mixin;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
/** Preserve the original nullable lookup while retaining NeoForge alias resolution. */
@Mixin(MappedRegistry.class)
public abstract class NullableRegistryKeyMixin {
 @Redirect(method="getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;",at=@At(value="INVOKE",target="Lnet/minecraft/core/MappedRegistry;resolve(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/resources/ResourceKey;"))
 @SuppressWarnings({"rawtypes","unchecked"}) private ResourceKey<?> deepfreeze$nullable(MappedRegistry registry,ResourceKey<?> key){return key==null?null:registry.resolve(key);}
}
