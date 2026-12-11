package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.stats.ServerRecipeBook;
import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(ServerRecipeBook.class)
public abstract class ServerRecipeBookMixin {
 @ModifyVariable(method="loadUntrusted",at=@At("HEAD"),argsOnly=true)
 private ServerRecipeBook.Packed deepfreeze$recipes(ServerRecipeBook.Packed packed){return new ServerRecipeBook.Packed(packed.settings(),packed.known().stream().map(NamespaceIds::holderKey).toList(),packed.highlight().stream().map(NamespaceIds::holderKey).toList());}
}
