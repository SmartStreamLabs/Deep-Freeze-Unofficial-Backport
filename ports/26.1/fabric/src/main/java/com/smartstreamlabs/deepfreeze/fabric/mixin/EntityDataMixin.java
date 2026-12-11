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
 @Inject(method="saveWithoutId",at=@At("TAIL")) private void deepfreeze$save(net.minecraft.world.level.storage.ValueOutput output,CallbackInfo ci){if(deepfreeze$data!=null&&!deepfreeze$data.isEmpty())output.store("NeoForgeData",CompoundTag.CODEC,deepfreeze$data);}
 @Inject(method="load",at=@At("TAIL")) private void deepfreeze$load(net.minecraft.world.level.storage.ValueInput input,CallbackInfo ci){deepfreeze$data=input.read("NeoForgeData",CompoundTag.CODEC).or(()->input.read("ForgeData",CompoundTag.CODEC)).map(CompoundTag::copy).orElse(null);}
}
