package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(net.minecraft.world.entity.Entity.class)
public abstract class EntitySaveDataMixin {
 @Inject(method="load",at=@At("HEAD")) private void deepfreeze$oldData(CompoundTag tag,CallbackInfo ci){com.smartstreamlabs.deepfreeze.registry.SaveFormats.entityData((net.minecraft.world.entity.Entity)(Object)this,tag);}
}
