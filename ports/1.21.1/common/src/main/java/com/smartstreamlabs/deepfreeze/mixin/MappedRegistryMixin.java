package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.*;
import net.minecraft.resources.*;
import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin {
 @ModifyVariable(method={"getHolder(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;","getOrCreateHolderOrThrow","get(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"},at=@At("HEAD"),argsOnly=true)
 private ResourceKey<?> deepfreeze$keys(ResourceKey<?> key){return NamespaceIds.holderKey(key);}
 @ModifyVariable(method="get(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;",at=@At("HEAD"),argsOnly=true)
 private ResourceLocation deepfreeze$ids(ResourceLocation id){return NamespaceIds.location((Registry<?>)(Object)this,id);}
}
