package com.smartstreamlabs.deepfreeze.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.smartstreamlabs.deepfreeze.phase4.SulfurCube;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;

/** Four measured native meshes, original atlases, and the original contained-block transform. */
public final class SulfurCubeRenderer extends MobRenderer<SulfurCube,SulfurCubeRenderer.Mesh> {
    private static final String MOD="deepfreeze_backport";
    private static final ResourceLocation ADULT_IN_TEXTURE=new ResourceLocation(MOD,"textures/entity/sulfur_cube/sulfur_cube_inner.png"),ADULT_OUT_TEXTURE=new ResourceLocation(MOD,"textures/entity/sulfur_cube/sulfur_cube_outer.png"),BABY_IN_TEXTURE=new ResourceLocation(MOD,"textures/entity/sulfur_cube/sulfur_cube_inner_small.png"),BABY_OUT_TEXTURE=new ResourceLocation(MOD,"textures/entity/sulfur_cube/sulfur_cube_outer_small.png");
    public static final ModelLayerLocation ADULT_IN=new ModelLayerLocation(new ResourceLocation(MOD,"sulfur_cube"),"inner");
    public static final ModelLayerLocation ADULT_OUT=new ModelLayerLocation(new ResourceLocation(MOD,"sulfur_cube"),"outer");
    public static final ModelLayerLocation BABY_IN=new ModelLayerLocation(new ResourceLocation(MOD,"sulfur_cube_small"),"inner");
    public static final ModelLayerLocation BABY_OUT=new ModelLayerLocation(new ResourceLocation(MOD,"sulfur_cube_small"),"outer");
    private final Mesh adult,baby;
    public SulfurCubeRenderer(EntityRendererProvider.Context context){super(context,new Mesh(context.bakeLayer(ADULT_IN),true),.25F);adult=model;baby=new Mesh(context.bakeLayer(BABY_IN),true);addLayer(new Outer(this,context));}
    public static LayerDefinition layer(boolean small,boolean outer){
        int width=small?(outer?10:8):(outer?18:16),atlas=small?64:128,uv=outer?0:(small?20:36);
        MeshDefinition mesh=new MeshDefinition();mesh.getRoot().addOrReplaceChild("cube",CubeListBuilder.create().texOffs(0,uv).addBox(-width/2F,-width/2F,-width/2F,width,width,width),PartPose.ZERO);return LayerDefinition.create(mesh,atlas,atlas);
    }
    @Override public ResourceLocation getTextureLocation(SulfurCube cube){return texture(cube.isBaby(),false);}
    // A filled cube's inner mesh emits no vertices. Skip its empty base pass;
    // contained block and outer shell remain in the original layer order.
    @Override protected RenderType getRenderType(SulfurCube cube,boolean visible,boolean translucent,boolean glowing){return cube.hasBlock()?null:super.getRenderType(cube,visible,translucent,glowing);}
    private static ResourceLocation texture(boolean small,boolean outer){return small?(outer?BABY_OUT_TEXTURE:BABY_IN_TEXTURE):(outer?ADULT_OUT_TEXTURE:ADULT_IN_TEXTURE);}
    @Override public void render(SulfurCube cube,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){model=cube.isBaby()?baby:adult;shadowRadius=.25F*cube.getSize();super.render(cube,yaw,partial,pose,buffers,light);}
    @Override protected void scale(SulfurCube cube,PoseStack pose,float partial){
        pose.scale(.999F,.999F,.999F);pose.translate(0,.001F,0);float size=cube.getSize(),s=cube.hasBlock()?0:Mth.lerp(partial,cube.previousSquish,cube.squish)/(size*.5F+1),w=1/(s+1);pose.scale(w*size,size/w,w*size);
        float fuse=cube.primed()?cube.fuse()-partial+1:0;if(fuse>0&&fuse<10){float t=Mth.clamp(1-fuse/10,0,1);t*=t;t*=t;float swell=1+t*.3F;pose.scale(swell,swell,swell);}
        float extra=cube.isBaby()?1:.5F;pose.scale(extra,extra,extra);pose.translate(0,(cube.isBaby()?1.24F:.98F)-(cube.isInvisible()?0:1/16F),0);
    }
    @Override protected float getWhiteOverlayProgress(SulfurCube cube,float partial){return cube.primed()&&((int)(cube.fuse()-partial+1)/5)%2==0?1:0;}
    public static final class Mesh extends EntityModel<SulfurCube> implements HeadedModel {
        private final ModelPart cube;private final boolean inner;private boolean filled;
        Mesh(ModelPart root,boolean inner){super(RenderType::entityTranslucent);cube=root.getChild("cube");this.inner=inner;}
        @Override public ModelPart getHead(){return cube;}
        @Override public void setupAnim(SulfurCube entity,float limb,float amount,float time,float yaw,float pitch){filled=entity.hasBlock();cube.resetPose();}
        @Override public void renderToBuffer(PoseStack pose,VertexConsumer buffer,int light,int overlay,float r,float g,float b,float a){if(!inner||!filled)cube.render(pose,buffer,light,overlay,r,g,b,a);}
    }
    private static final class Outer extends RenderLayer<SulfurCube,Mesh> {
        private final Mesh adult,baby;private final net.minecraft.client.renderer.block.BlockRenderDispatcher blocks;private final java.util.Map<net.minecraft.world.level.block.SkullBlock.Type,SkullModelBase> skulls;
        Outer(SulfurCubeRenderer parent,EntityRendererProvider.Context context){super(parent);adult=new Mesh(context.bakeLayer(ADULT_OUT),false);baby=new Mesh(context.bakeLayer(BABY_OUT),false);blocks=context.getBlockRenderDispatcher();skulls=net.minecraft.client.renderer.blockentity.SkullBlockRenderer.createSkullRenderers(context.getModelSet());}
        @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,SulfurCube entity,float limb,float amount,float partial,float time,float yaw,float pitch){
            int overlay=LivingEntityRenderer.getOverlayCoords(entity,entity.primed()&&((int)(entity.fuse()-partial+1)/5)%2==0?1:0);
            if(entity.hasBlock()&&entity.absorbed().getItem() instanceof BlockItem block&&block.getBlock() instanceof net.minecraft.world.level.block.AbstractSkullBlock skull){
                pose.pushPose();pose.scale(.84210527F,.84210527F,.84210527F);pose.translate(0,.625F,0);pose.scale(1.1875F,-1.1875F,-1.1875F);pose.translate(-.5,0,-.5);
                com.mojang.authlib.GameProfile profile=null;var tag=entity.absorbed().getTag();if(tag!=null&&tag.contains("SkullOwner",10))profile=net.minecraft.nbt.NbtUtils.readGameProfile(tag.getCompound("SkullOwner"));
                net.minecraft.client.renderer.blockentity.SkullBlockRenderer.renderSkull(null,180,entity.walkAnimation.position(partial),pose,buffers,light,skulls.get(skull.getType()),net.minecraft.client.renderer.blockentity.SkullBlockRenderer.getRenderType(skull.getType(),profile));pose.popPose();
            }else if(entity.hasBlock()&&entity.absorbed().getItem() instanceof BlockItem block){
                pose.pushPose();pose.mulPose(Axis.XP.rotationDegrees(180));if(entity.isBaby())pose.scale(.5F,.5F,.5F);pose.translate(-.5F,-.518F,-.5F);var state=block.getBlock().defaultBlockState();var tag=entity.absorbed().getTagElement("BlockStateTag");if(tag!=null)for(String name:tag.getAllKeys()){var property=state.getBlock().getStateDefinition().getProperty(name);if(property!=null)state=with(state,property,tag.getString(name));}blocks.renderSingleBlock(state,pose,buffers,light,overlay,net.minecraftforge.client.model.data.ModelData.EMPTY,RenderType.entityTranslucent(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS));pose.popPose();
            }
            if(!entity.isInvisible()){Mesh mesh=entity.isBaby()?baby:adult;mesh.setupAnim(entity,limb,amount,time,yaw,pitch);mesh.renderToBuffer(pose,buffers.getBuffer(RenderType.entityTranslucent(texture(entity.isBaby(),true))),light,overlay,1,1,1,1);}
        }
        private static <T extends Comparable<T>> net.minecraft.world.level.block.state.BlockState with(net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.block.state.properties.Property<T> property,String value){return property.getValue(value).map(v->state.setValue(property,v)).orElse(state);}
    }
}
