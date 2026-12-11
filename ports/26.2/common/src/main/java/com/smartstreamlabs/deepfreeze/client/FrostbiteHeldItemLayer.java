package com.smartstreamlabs.deepfreeze.client;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
/** 26.1's native layer implements the verified adult and baby hand offsets. */
final class FrostbiteHeldItemLayer extends ItemInHandLayer<ZombieRenderState,FrostbiteModel> {
    FrostbiteHeldItemLayer(RenderLayerParent<ZombieRenderState,FrostbiteModel> parent){super(parent);}
}
