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
 @Inject(method="saveAdditional",at=@At("TAIL")) private void deepfreeze$save(net.minecraft.world.level.storage.ValueOutput output,CallbackInfo ci){if(deepfreeze$data!=null&&!deepfreeze$data.isEmpty())output.store("NeoForgeData",CompoundTag.CODEC,deepfreeze$data);}
 @Inject(method="loadAdditional",at=@At("TAIL")) private void deepfreeze$load(net.minecraft.world.level.storage.ValueInput input,CallbackInfo ci){deepfreeze$data=input.read("NeoForgeData",CompoundTag.CODEC).or(()->input.read("ForgeData",CompoundTag.CODEC)).map(CompoundTag::copy).orElse(null);}
}
