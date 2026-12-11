package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import com.smartstreamlabs.deepfreeze.phase4.PlaylistHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ChestBlockEntity.class)
public abstract class ChestBlockEntityMixin {
 @Inject(method="createMenu",at=@At("HEAD"),cancellable=true)
 private void deepfreeze$playlist(int id,Inventory inventory,CallbackInfoReturnable<AbstractContainerMenu> ci){var menu=PlaylistHooks.menu((ChestBlockEntity)(Object)this,id,inventory);if(menu!=null)ci.setReturnValue(menu);}
}
