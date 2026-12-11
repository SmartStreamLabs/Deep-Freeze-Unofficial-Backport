package com.smartstreamlabs.deepfreeze.fabric.mixin;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.*;
import com.smartstreamlabs.deepfreeze.gameplay.Frostbite;
import com.smartstreamlabs.deepfreeze.client.FabricArmorModels;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(HumanoidArmorLayer.class)
public abstract class ArmorModelMixin {
 @Unique private java.util.EnumMap<EquipmentSlot,HumanoidModel<?>> deepfreeze$baby;
 @ModifyVariable(method="renderArmorPiece",at=@At("HEAD"),argsOnly=true)
 private HumanoidModel<?> deepfreeze$model(HumanoidModel<?> original,@Local(argsOnly=true)LivingEntity entity,@Local(argsOnly=true)EquipmentSlot slot){if(!(entity instanceof Frostbite)||!entity.isBaby())return original;if(deepfreeze$baby==null)deepfreeze$baby=new java.util.EnumMap<>(EquipmentSlot.class);return deepfreeze$baby.computeIfAbsent(slot,FabricArmorModels::create);}
 @Redirect(method="renderArmorPiece",at=@At(value="INVOKE",target="Lnet/minecraft/client/model/HumanoidModel;copyPropertiesTo(Lnet/minecraft/client/model/HumanoidModel;)V"))
 private void deepfreeze$pose(HumanoidModel<?> parent,HumanoidModel<?> armor){FabricArmorModels.copy(parent,armor);}
}
