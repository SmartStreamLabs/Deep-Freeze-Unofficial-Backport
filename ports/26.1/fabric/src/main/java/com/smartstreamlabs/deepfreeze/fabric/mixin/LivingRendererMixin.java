package com.smartstreamlabs.deepfreeze.fabric.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LivingEntityRenderer.class)
public abstract class LivingRendererMixin {
 @Unique private static final RenderStateDataKey<Float> deepfreeze$rotation=RenderStateDataKey.create(()->"Deep Freeze conversion rotation");
 @Inject(method="extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",at=@At("TAIL"))
 private void deepfreeze$extract(LivingEntity entity,LivingEntityRenderState state,float partial,CallbackInfo ci){
  boolean shaking=entity instanceof net.minecraft.world.entity.monster.zombie.Zombie&&com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(entity).getBooleanOr(com.smartstreamlabs.deepfreeze.gameplay.GameplayEvents.SHAKING,false);
  state.setData(deepfreeze$rotation,shaking?(float)(Math.cos(entity.tickCount*3.25)*Math.PI*0.4):null);
 }
 @Inject(method="submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",at=@At("HEAD"))
 private void deepfreeze$shake(LivingEntityRenderState state,PoseStack pose,SubmitNodeCollector collector,CameraRenderState camera,CallbackInfo ci){Float angle=state.getData(deepfreeze$rotation);if(angle!=null)pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(angle));}
}
