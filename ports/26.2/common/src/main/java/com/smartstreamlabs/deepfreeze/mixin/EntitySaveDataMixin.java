package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.level.storage.*;
import com.smartstreamlabs.deepfreeze.registry.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(net.minecraft.world.entity.Entity.class)
public abstract class EntitySaveDataMixin {
 @ModifyVariable(method="load",at=@At("HEAD"),argsOnly=true)
 private ValueInput deepfreeze$oldData(ValueInput input){
  boolean legacy=input.read("age_locked",com.mojang.serialization.Codec.BOOL).isPresent()||input.child("absorbed_block").isPresent()||input.child("ForgeData").isPresent()||input.read("FallDistance",com.mojang.serialization.Codec.FLOAT).isPresent()||input.childrenList("Attributes").isPresent()||input.childrenList("ActiveEffects").isPresent()||input.childrenList("HandItems").isPresent()||input.childrenList("ArmorItems").isPresent();
  if(!legacy)for(var attribute:input.childrenListOrEmpty("attributes"))if(SaveFormats.legacyAttribute(attribute.getStringOr("id",""))){legacy=true;break;}
  if(!legacy)return input;
  var tag=NativeSaveAccess.read(input);SaveFormats.entityData((net.minecraft.world.entity.Entity)(Object)this,tag);
  return TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING,input.lookup(),tag);
 }
}
