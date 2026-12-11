package com.smartstreamlabs.deepfreeze.fabric;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
/** The native 26.1 submission path for the existing contained block model. */
public final class FabricBlockRender {
 public static void draw(BlockModelRenderState state,PoseStack pose,SubmitNodeCollector collector,int light,int overlay,int outline){state.submit(pose,collector,light,overlay,outline);}
 private FabricBlockRender(){}
}
