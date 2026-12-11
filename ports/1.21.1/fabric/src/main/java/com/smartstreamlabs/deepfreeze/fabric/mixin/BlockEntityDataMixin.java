package com.smartstreamlabs.deepfreeze.fabric.mixin;
import com.smartstreamlabs.deepfreeze.fabric.PersistentData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BlockEntity.class)
public abstract class BlockEntityDataMixin implements PersistentData {
 @Unique private CompoundTag deepfreeze$data;
 public CompoundTag deepfreeze$data(){if(deepfreeze$data==null)deepfreeze$data=new CompoundTag();return deepfreeze$data;}
 @Inject(method="saveAdditional",at=@At("TAIL")) private void deepfreeze$save(CompoundTag tag,HolderLookup.Provider access,CallbackInfo ci){if(deepfreeze$data!=null&&!deepfreeze$data.isEmpty())tag.put("NeoForgeData",deepfreeze$data.copy());}
 @Inject(method="loadAdditional",at=@At("TAIL")) private void deepfreeze$load(CompoundTag tag,HolderLookup.Provider access,CallbackInfo ci){deepfreeze$data=tag.contains("NeoForgeData",10)?tag.getCompound("NeoForgeData").copy():tag.contains("ForgeData",10)?tag.getCompound("ForgeData").copy():null;}
}
