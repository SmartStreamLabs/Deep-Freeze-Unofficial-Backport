package com.smartstreamlabs.deepfreeze.fabric;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.level.block.state.BlockState;
/** Same contained-block translucency using the native renderer on Fabric. */
public final class FabricBlockRender {
 public static void draw(BlockRenderDispatcher blocks,BlockState state,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
  int color=Minecraft.getInstance().getBlockColors().getColor(state,null,null,0);
  blocks.getModelRenderer().renderModel(pose.last(),buffers.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)),state,blocks.getBlockModel(state),(color>>16&255)/255F,(color>>8&255)/255F,(color&255)/255F,light,overlay);
 }
 private FabricBlockRender(){}
}
