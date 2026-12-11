package com.smartstreamlabs.deepfreeze.mixin;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;
import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
 @Inject(method="parse(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/Tag;)Ljava/util/Optional;",at=@At("RETURN"))
 private static void deepfreeze$bucket(HolderLookup.Provider lookup,Tag tag,CallbackInfoReturnable<Optional<ItemStack>> ci){ci.getReturnValue().ifPresent(com.smartstreamlabs.deepfreeze.registry.SaveFormats::bucket);}
 @Inject(method="parse(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/Tag;)Ljava/util/Optional;",at=@At("HEAD"))
 private static void deepfreeze$items(HolderLookup.Provider lookup,Tag tag,CallbackInfoReturnable<Optional<ItemStack>> ci){if(tag instanceof CompoundTag compound)NamespaceIds.item(compound);}
}
