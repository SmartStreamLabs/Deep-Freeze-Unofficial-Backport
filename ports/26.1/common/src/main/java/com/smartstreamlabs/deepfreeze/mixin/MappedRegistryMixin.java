package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.*;
import net.minecraft.resources.*;
import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(MappedRegistry.class)
public abstract class MappedRegistryMixin {
 @ModifyVariable(method={"get(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;","getOrCreateHolderOrThrow","getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"},at=@At("HEAD"),argsOnly=true)
 private ResourceKey<?> deepfreeze$keys(ResourceKey<?> key){return NamespaceIds.holderKey(key);}
 @ModifyVariable(method={"get(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;","getValue(Lnet/minecraft/resources/Identifier;)Ljava/lang/Object;"},at=@At("HEAD"),argsOnly=true)
 private Identifier deepfreeze$ids(Identifier id){return NamespaceIds.location((Registry<?>)(Object)this,id);}
}
