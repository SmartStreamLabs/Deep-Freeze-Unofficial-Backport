package com.smartstreamlabs.deepfreeze.fabric.mixin;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import com.smartstreamlabs.deepfreeze.gameplay.GameplayContent;
import com.smartstreamlabs.deepfreeze.client.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
/** The native renderer now selects and animates the exact armor set itself. Retain the Fabric slot adapter for other layers drawing this entity. */
@Mixin(HumanoidArmorLayer.class)
public abstract class ArmorModelMixin {
 @Unique private java.util.EnumMap<EquipmentSlot,HumanoidModel<?>> deepfreeze$baby;
 @ModifyReturnValue(method="getArmorModel",at=@At("RETURN"))
 private HumanoidModel<?> deepfreeze$model(HumanoidModel<?> original,HumanoidRenderState state,EquipmentSlot slot){
  if(!state.isBaby||state.entityType!=GameplayContent.FROSTBITE.get()||FabricArmorModels.exact(original))return original;
  if(deepfreeze$baby==null)deepfreeze$baby=new java.util.EnumMap<>(EquipmentSlot.class);
  return deepfreeze$baby.computeIfAbsent(slot,FabricArmorModels::create);
 }
}
