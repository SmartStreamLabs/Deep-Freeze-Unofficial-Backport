package com.smartstreamlabs.deepfreeze.client;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.smartstreamlabs.deepfreeze.phase4.SulfurCube;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
/** Existing four measured meshes and transforms, extracted for native submission. */
public final class SulfurCubeRenderer extends MobRenderer<SulfurCube,SulfurCubeRenderer.State,SulfurCubeRenderer.Mesh> {
    private static final String MOD="deepfreeze_backport";
    private static final Identifier ADULT_IN_TEXTURE=Identifier.fromNamespaceAndPath(MOD,"textures/entity/sulfur_cube/sulfur_cube_inner.png"),ADULT_OUT_TEXTURE=Identifier.fromNamespaceAndPath(MOD,"textures/entity/sulfur_cube/sulfur_cube_outer.png"),BABY_IN_TEXTURE=Identifier.fromNamespaceAndPath(MOD,"textures/entity/sulfur_cube/sulfur_cube_inner_small.png"),BABY_OUT_TEXTURE=Identifier.fromNamespaceAndPath(MOD,"textures/entity/sulfur_cube/sulfur_cube_outer_small.png");
    public static final ModelLayerLocation ADULT_IN=new ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD,"sulfur_cube"),"inner");
    public static final ModelLayerLocation ADULT_OUT=new ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD,"sulfur_cube"),"outer");
    public static final ModelLayerLocation BABY_IN=new ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD,"sulfur_cube_small"),"inner");
    public static final ModelLayerLocation BABY_OUT=new ModelLayerLocation(Identifier.fromNamespaceAndPath(MOD,"sulfur_cube_small"),"outer");
    private final Mesh adult,baby;
    private final BlockModelResolver blocks;
    private static final BlockDisplayContext BLOCK_CONTEXT=BlockDisplayContext.create();
    public SulfurCubeRenderer(EntityRendererProvider.Context context){super(context,new Mesh(context.bakeLayer(ADULT_IN),true),.25F);adult=model;baby=new Mesh(context.bakeLayer(BABY_IN),true);blocks=context.getBlockModelResolver();addLayer(new Outer(this,context));}
    public static LayerDefinition layer(boolean small,boolean outer){
        int width=small?(outer?10:8):(outer?18:16),atlas=small?64:128,uv=outer?0:(small?20:36);
        MeshDefinition mesh=new MeshDefinition();mesh.getRoot().addOrReplaceChild("cube",CubeListBuilder.create().texOffs(0,uv).addBox(-width/2F,-width/2F,-width/2F,width,width,width),PartPose.ZERO);return LayerDefinition.create(mesh,atlas,atlas);
    }
    public static final class State extends LivingEntityRenderState {
        public int size;public float squish,fuse;public boolean filled,primed;
        public final BlockModelRenderState block=new BlockModelRenderState();
        public net.minecraft.world.level.block.SkullBlock.Type skull;
        public net.minecraft.world.item.component.ResolvableProfile profile;
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(SulfurCube cube,State state,float partial){
        super.extractRenderState(cube,state,partial);state.size=cube.getSize();state.squish=Mth.lerp(partial,cube.previousSquish,cube.squish);state.filled=cube.hasBlock();state.primed=cube.primed();state.fuse=cube.primed()?cube.fuse()-partial+1:0;state.ageScale=1;state.skull=null;state.profile=null;state.block.clear();
        if(state.filled&&cube.absorbed().getItem() instanceof BlockItem item){
            if(item.getBlock() instanceof net.minecraft.world.level.block.AbstractSkullBlock skull){state.skull=skull.getType();state.profile=cube.absorbed().get(net.minecraft.core.component.DataComponents.PROFILE);}
            else {var block=cube.absorbed().getOrDefault(net.minecraft.core.component.DataComponents.BLOCK_STATE,net.minecraft.world.item.component.BlockItemStateProperties.EMPTY).apply(item.getBlock().defaultBlockState());blocks.update(state.block,block,BLOCK_CONTEXT);}
        }
    }
    @Override public Identifier getTextureLocation(State state){return texture(state.isBaby,false);}
    @Override protected RenderType getRenderType(State state,boolean visible,boolean translucent,boolean glowing){return state.filled?null:super.getRenderType(state,visible,translucent,glowing);}
    private static Identifier texture(boolean small,boolean outer){return small?(outer?BABY_OUT_TEXTURE:BABY_IN_TEXTURE):(outer?ADULT_OUT_TEXTURE:ADULT_IN_TEXTURE);}
    @Override public void submit(State state,PoseStack pose,SubmitNodeCollector collector,net.minecraft.client.renderer.state.level.CameraRenderState camera){model=state.isBaby?baby:adult;super.submit(state,pose,collector,camera);}
    @Override protected float getShadowRadius(State state){return .25F*state.size*state.scale;}
    @Override protected void scale(State state,PoseStack pose){
        pose.scale(.999F,.999F,.999F);pose.translate(0,.001F,0);float size=state.size,s=state.filled?0:state.squish/(size*.5F+1),w=1/(s+1);pose.scale(w*size,size/w,w*size);
        float fuse=state.fuse;if(fuse>0&&fuse<10){float t=Mth.clamp(1-fuse/10,0,1);t*=t;t*=t;float swell=1+t*.3F;pose.scale(swell,swell,swell);}
        float extra=state.isBaby?1:.5F;pose.scale(extra,extra,extra);pose.translate(0,(state.isBaby?1.24F:.98F)-(state.isInvisible?0:1/16F),0);
    }
    @Override protected float getWhiteOverlayProgress(State state){return state.primed&&((int)state.fuse/5)%2==0?1:0;}
    public static final class Mesh extends EntityModel<State> implements HeadedModel {
        private final ModelPart cube;private final boolean inner;
        Mesh(ModelPart root,boolean inner){super(root,RenderTypes::entityTranslucent);cube=root.getChild("cube");this.inner=inner;}
        @Override public ModelPart getHead(){return cube;}
        @Override public void setupAnim(State state){resetPose();cube.visible=!inner||!state.filled;}
    }
    private static final class Outer extends RenderLayer<State,Mesh> {
        private final Mesh adult,baby;private final net.minecraft.client.model.geom.EntityModelSet models;private final net.minecraft.client.renderer.PlayerSkinRenderCache skins;
        private final java.util.Map<net.minecraft.world.level.block.SkullBlock.Type,SkullModelBase> skulls=new java.util.HashMap<>();
        Outer(SulfurCubeRenderer parent,EntityRendererProvider.Context context){super(parent);adult=new Mesh(context.bakeLayer(ADULT_OUT),false);baby=new Mesh(context.bakeLayer(BABY_OUT),false);models=context.getModelSet();skins=context.getPlayerSkinRenderCache();}
        @Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,State state,float yaw,float pitch){
            int overlay=LivingEntityRenderer.getOverlayCoords(state,state.primed&&((int)state.fuse/5)%2==0?1:0);
            if(state.filled&&state.skull!=null){
                pose.pushPose();pose.scale(.84210527F,.84210527F,.84210527F);pose.translate(0,.625F,0);pose.scale(1.1875F,-1.1875F,-1.1875F);pose.translate(-.5,0,-.5);
                pose.translate(.5,0,.5);pose.scale(-1,-1,1);pose.mulPose(Axis.YP.rotationDegrees(180));
                var type=state.skull==net.minecraft.world.level.block.SkullBlock.Types.PLAYER&&state.profile!=null?skins.getOrDefault(state.profile).renderType():net.minecraft.client.renderer.blockentity.SkullBlockRenderer.getSkullRenderType(state.skull,null);
                var skull=skulls.computeIfAbsent(state.skull,t->net.minecraft.client.renderer.blockentity.SkullBlockRenderer.createModel(models,t));
                net.minecraft.client.renderer.blockentity.SkullBlockRenderer.submitSkull(state.walkAnimationPos,pose,collector,light,skull,type,state.outlineColor,null);pose.popPose();
            }else if(state.filled&&!state.block.isEmpty()){
                pose.pushPose();pose.mulPose(Axis.XP.rotationDegrees(180));if(state.isBaby)pose.scale(.5F,.5F,.5F);pose.translate(-.5F,-.518F,-.5F);state.block.submit(pose,collector,light,overlay,state.outlineColor);pose.popPose();
            }
            if(!state.isInvisible){Mesh mesh=state.isBaby?baby:adult;collector.order(1).submitModel(mesh,state,pose,RenderTypes.entityTranslucent(texture(state.isBaby,true)),light,overlay,-1,null,state.outlineColor,null);}
        }
    }
}
