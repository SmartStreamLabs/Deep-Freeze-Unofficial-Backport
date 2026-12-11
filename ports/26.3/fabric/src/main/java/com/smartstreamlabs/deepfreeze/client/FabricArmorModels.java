package com.smartstreamlabs.deepfreeze.client;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
/** Uses the existing exact baby geometry, never a scaled vanilla armor model. */
public final class FabricArmorModels {
 public static HumanoidModel<?> create(EquipmentSlot slot){return new BabyFrostbiteArmor(BabyFrostbiteArmor.layer(slot).bakeRoot());}
 @SuppressWarnings({"rawtypes","unchecked"}) public static void copy(HumanoidModel parent,HumanoidModel target){if(target instanceof BabyFrostbiteArmor baby)baby.poseFrom((FrostbiteModel)parent);else {target.head.loadPose(parent.head.storePose());target.hat.loadPose(parent.hat.storePose());target.body.loadPose(parent.body.storePose());target.leftArm.loadPose(parent.leftArm.storePose());target.rightArm.loadPose(parent.rightArm.storePose());target.leftLeg.loadPose(parent.leftLeg.storePose());target.rightLeg.loadPose(parent.rightLeg.storePose());}}
 public static boolean exact(HumanoidModel<?> model){return model instanceof BabyFrostbiteArmor;}
 private FabricArmorModels(){}
}
