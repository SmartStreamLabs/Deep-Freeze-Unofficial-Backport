package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin {
 @Inject(method="loadStatic",at=@At("HEAD"))
 private static void deepfreeze$containers(BlockPos pos,BlockState state,CompoundTag tag,HolderLookup.Provider lookup,CallbackInfoReturnable<BlockEntity> ci){com.smartstreamlabs.deepfreeze.registry.SaveFormats.blockEntityData(tag);NamespaceIds.blockEntity(tag);}
}
