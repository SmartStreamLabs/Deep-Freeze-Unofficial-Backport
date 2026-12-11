package com.smartstreamlabs.deepfreeze.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.smartstreamlabs.deepfreeze.gameplay.Frostbite;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Measured final hand offsets; no guessed baby scaling or adult arm-length correction. */
final class FrostbiteHeldItemLayer extends ItemInHandLayer<Frostbite,FrostbiteModel> {
    private final ItemInHandRenderer renderer;
    FrostbiteHeldItemLayer(RenderLayerParent<Frostbite,FrostbiteModel> parent,ItemInHandRenderer renderer){super(parent,renderer);this.renderer=renderer;}
    @Override protected void renderArmWithItem(LivingEntity entity,ItemStack item,ItemDisplayContext display,HumanoidArm arm,PoseStack pose,MultiBufferSource buffers,int light){
        if(item.isEmpty())return;
        pose.pushPose();getParentModel().translateToHand(arm,pose);pose.mulPose(Axis.XP.rotationDegrees(-90));pose.mulPose(Axis.YP.rotationDegrees(180));
        boolean left=arm==HumanoidArm.LEFT;boolean baby=entity.isBaby();
        pose.translate(baby?0:(left?-1:1)/16F,(baby?1:2)/16F,(baby?-4.5F:-10)/16F);
        renderer.renderItem(entity,item,display,left,pose,buffers,light);pose.popPose();
    }
}
