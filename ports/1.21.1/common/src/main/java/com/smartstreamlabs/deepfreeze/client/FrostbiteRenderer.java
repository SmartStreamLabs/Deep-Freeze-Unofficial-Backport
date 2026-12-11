package com.smartstreamlabs.deepfreeze.client;
import com.mojang.blaze3d.vertex.*;
import com.smartstreamlabs.deepfreeze.forge.DeepFreezeBackport;
import com.smartstreamlabs.deepfreeze.gameplay.Frostbite;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class FrostbiteRenderer extends HumanoidMobRenderer<Frostbite,FrostbiteModel> {
    static final ResourceLocation ADULT_TEXTURE=DeepFreezeBackport.id("textures/entity/frostbite.png"),BABY_TEXTURE=DeepFreezeBackport.id("textures/entity/frostbite_baby.png"),OUTER_TEXTURE=DeepFreezeBackport.id("textures/entity/frostbite_outer_layer.png");
    public static final ModelLayerLocation ADULT=new ModelLayerLocation(DeepFreezeBackport.id("frostbite"),"main"),BABY=new ModelLayerLocation(DeepFreezeBackport.id("frostbite_baby"),"main"),OUTER=new ModelLayerLocation(DeepFreezeBackport.id("frostbite"),"outer");
    private final FrostbiteModel adult,baby;
    private MultiBufferSource originalBuffers;
    private final java.util.Map<RenderType,RenderType> adultArmor=armorTextures(false),babyArmorTextures=armorTextures(true);
    private final MultiBufferSource adultBuffers=type->originalBuffers.getBuffer(adultArmor.getOrDefault(type,type));
    private final MultiBufferSource babyBuffers=type->originalBuffers.getBuffer(babyArmorTextures.getOrDefault(type,type));
    private static java.util.Map<RenderType,RenderType> armorTextures(boolean baby){
        var map=new java.util.HashMap<RenderType,RenderType>();
        for(String material:java.util.List.of("iron","gold","chainmail","diamond","leather","netherite","turtle"))for(int layer=1;layer<=2;layer++)for(String overlay:java.util.List.of("","_overlay")){
            var from=ResourceLocation.withDefaultNamespace("textures/models/armor/"+material+"_layer_"+layer+overlay+".png");
            String targetMaterial=material.equals("turtle")?"turtle_scute":material;
            String targetLayer=baby?"humanoid_baby":layer==2?"humanoid_leggings":"humanoid";
            var to=DeepFreezeBackport.id("textures/entity/equipment/"+targetLayer+"/"+targetMaterial+overlay+".png");
            map.put(RenderType.armorCutoutNoCull(from),RenderType.armorCutoutNoCull(to));
        }return java.util.Map.copyOf(map);
    }
    public FrostbiteRenderer(EntityRendererProvider.Context context){super(context,new FrostbiteModel(context.bakeLayer(ADULT)),0.5F);adult=model;baby=new FrostbiteModel(context.bakeLayer(BABY));
        layers.removeIf(layer->layer instanceof ItemInHandLayer);addLayer(new FrostbiteHeldItemLayer(this,context.getItemInHandRenderer()));
        var outer=new FrostbiteModel(context.bakeLayer(OUTER));
        addLayer(new RenderLayer<Frostbite,FrostbiteModel>(this){public void render(PoseStack pose,MultiBufferSource buffers,int light,Frostbite entity,float walk,float amplitude,float partial,float age,float yaw,float pitch){if(!entity.isBaby()&&!entity.isInvisible()){getParentModel().copyPropertiesTo(outer);outer.prepareMobModel(entity,walk,amplitude,partial);outer.setupAnim(entity,walk,amplitude,age,yaw,pitch);outer.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(OUTER_TEXTURE)),light,OverlayTexture.NO_OVERLAY,-1);}}});
        java.util.Map<net.minecraft.world.entity.EquipmentSlot,BabyFrostbiteArmor> babyArmor=new java.util.EnumMap<>(net.minecraft.world.entity.EquipmentSlot.class);
        for(var slot:net.minecraft.world.entity.EquipmentSlot.values())if(slot.getType()==net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR)babyArmor.put(slot,new BabyFrostbiteArmor(BabyFrostbiteArmor.layer(slot).bakeRoot()));
        addLayer(new HumanoidArmorLayer<Frostbite,FrostbiteModel,net.minecraft.client.model.ZombieModel<Frostbite>>(this,new net.minecraft.client.model.ZombieModel<Frostbite>(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),new net.minecraft.client.model.ZombieModel<Frostbite>(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),context.getModelManager()){
            @Override protected net.minecraft.client.model.Model getArmorModelHook(Frostbite entity,net.minecraft.world.item.ItemStack stack,net.minecraft.world.entity.EquipmentSlot slot,net.minecraft.client.model.ZombieModel<Frostbite> original){if(!entity.isBaby())return super.getArmorModelHook(entity,stack,slot,original);BabyFrostbiteArmor armor=babyArmor.get(slot);armor.poseFrom(getParentModel());return armor;}
        });
    }
    @Override public void render(Frostbite entity,float yaw,float partial,PoseStack pose,MultiBufferSource buffer,int light){model=entity.isBaby()?baby:adult;MultiBufferSource previous=originalBuffers;originalBuffers=buffer;try{super.render(entity,yaw,partial,pose,entity.isBaby()?babyBuffers:adultBuffers,light);}finally{originalBuffers=previous;}}
    @Override protected boolean isShaking(Frostbite entity){return entity.isUnderWaterConverting()||super.isShaking(entity);}
    @Override public ResourceLocation getTextureLocation(Frostbite entity){return entity.isBaby()?BABY_TEXTURE:ADULT_TEXTURE;}
}
