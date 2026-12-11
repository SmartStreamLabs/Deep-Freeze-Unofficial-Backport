package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Native registry holder aliases handle IDs; restore the private legacy bucket payload after component decoding. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
 @Inject(method="<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/DataComponentPatch;)V",at=@At("RETURN"))
 private void deepfreeze$bucket(Holder<Item> item,int count,DataComponentPatch patch,CallbackInfo ci){com.smartstreamlabs.deepfreeze.registry.SaveFormats.bucket((ItemStack)(Object)this);}
}
