package com.smartstreamlabs.deepfreeze.fabric.mixin;
import com.smartstreamlabs.deepfreeze.fabric.PersistentData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(Entity.class)
public abstract class EntityDataMixin implements PersistentData {
 @Unique private CompoundTag deepfreeze$data;
 public CompoundTag deepfreeze$data(){if(deepfreeze$data==null)deepfreeze$data=new CompoundTag();return deepfreeze$data;}
 @Inject(method="saveWithoutId",at=@At("RETURN")) private void deepfreeze$save(CompoundTag tag,CallbackInfoReturnable<CompoundTag> cir){if(deepfreeze$data!=null&&!deepfreeze$data.isEmpty())tag.put("NeoForgeData",deepfreeze$data.copy());}
 @Inject(method="load",at=@At("TAIL")) private void deepfreeze$load(CompoundTag tag,CallbackInfo ci){deepfreeze$data=tag.contains("NeoForgeData",10)?tag.getCompound("NeoForgeData").copy():tag.contains("ForgeData",10)?tag.getCompound("ForgeData").copy():null;}
}
