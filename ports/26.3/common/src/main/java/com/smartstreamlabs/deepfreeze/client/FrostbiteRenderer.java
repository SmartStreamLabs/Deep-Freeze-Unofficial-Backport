package com.smartstreamlabs.deepfreeze.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.smartstreamlabs.deepfreeze.forge.DeepFreezeBackport;
import com.smartstreamlabs.deepfreeze.gameplay.Frostbite;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** Existing measured meshes and texture bindings, submitted through native render states. */
public final class FrostbiteRenderer extends HumanoidMobRenderer<Frostbite,ZombieRenderState,FrostbiteModel> {
    static final Identifier ADULT_TEXTURE=DeepFreezeBackport.id("textures/entity/frostbite.png"),BABY_TEXTURE=DeepFreezeBackport.id("textures/entity/frostbite_baby.png"),OUTER_TEXTURE=DeepFreezeBackport.id("textures/entity/frostbite_outer_layer.png");
    public static final ModelLayerLocation ADULT=new ModelLayerLocation(DeepFreezeBackport.id("frostbite"),"main"),BABY=new ModelLayerLocation(DeepFreezeBackport.id("frostbite_baby"),"main"),OUTER=new ModelLayerLocation(DeepFreezeBackport.id("frostbite"),"outer");
    public FrostbiteRenderer(EntityRendererProvider.Context context){
        super(context,new FrostbiteModel(context.bakeLayer(ADULT)),new FrostbiteModel(context.bakeLayer(BABY)),0.5F);
        layers.removeIf(layer->layer instanceof ItemInHandLayer);addLayer(new FrostbiteHeldItemLayer(this));
        var outer=new FrostbiteModel(context.bakeLayer(OUTER));
        addLayer(new RenderLayer<ZombieRenderState,FrostbiteModel>(this){
            @Override public void submit(PoseStack pose,SubmitNodeCollector collector,int light,ZombieRenderState state,float yaw,float pitch){
                if(!state.isBaby&&!state.isInvisible)collector.order(1).submitModel(outer,state,pose,RenderTypes.entityCutout(OUTER_TEXTURE),light,OverlayTexture.NO_OVERLAY,-1,null,state.outlineColor);
            }
        });
        var adultArmor=ArmorModelSet.bake(ModelLayers.ZOMBIE_ARMOR,context.getModelSet(),ZombieModel<ZombieRenderState>::new);
        ArmorModelSet<net.minecraft.client.model.HumanoidModel<ZombieRenderState>> adult=adultArmor.map(value->value);
        ArmorModelSet<net.minecraft.client.model.HumanoidModel<ZombieRenderState>> baby=new ArmorModelSet<>(armor(net.minecraft.world.entity.EquipmentSlot.HEAD),armor(net.minecraft.world.entity.EquipmentSlot.CHEST),armor(net.minecraft.world.entity.EquipmentSlot.LEGS),armor(net.minecraft.world.entity.EquipmentSlot.FEET));
        addLayer(new HumanoidArmorLayer<>(this,adult,baby,new LocalEquipmentRenderer(context)));
    }
    private static BabyFrostbiteArmor armor(net.minecraft.world.entity.EquipmentSlot slot){return new BabyFrostbiteArmor(BabyFrostbiteArmor.layer(slot).bakeRoot());}
    @Override public ZombieRenderState createRenderState(){return new ZombieRenderState();}
    @Override public void extractRenderState(Frostbite entity,ZombieRenderState state,float partial){
        super.extractRenderState(entity,state,partial);state.isAggressive=entity.isAggressive();state.isConverting=entity.isUnderWaterConverting();
        // Both existing meshes already contain their final measured dimensions.
        state.ageScale=1;
    }
    @Override protected boolean isShaking(ZombieRenderState state){return state.isConverting||super.isShaking(state);}
    @Override public Identifier getTextureLocation(ZombieRenderState state){return state.isBaby?BABY_TEXTURE:ADULT_TEXTURE;}
    /** Scope texture redirection to Frostbites; keep native asset keys for trims. */
    private static final class LocalEquipmentRenderer extends EquipmentLayerRenderer {
        @SuppressWarnings("unchecked") LocalEquipmentRenderer(EntityRendererProvider.Context context){
            super(context.getEquipmentAssets(),net.minecraft.client.Minecraft.getInstance().getPalettedTextureManager());
            try{
                java.util.Map<Identifier,Identifier> aliases=new java.util.HashMap<>();
                for(var id:context.getResourceManager().listResources("textures/entity/equipment",id->id.getNamespace().equals("deepfreeze_backport")&&id.getPath().endsWith(".png")).keySet())aliases.put(Identifier.withDefaultNamespace(id.getPath()),id);
                var bindings=java.util.Map.copyOf(aliases);
                var field=com.smartstreamlabs.deepfreeze.compat.PortReflection.findField(EquipmentLayerRenderer.class,"layerTextureLookup");
                var nativeLookup=(java.util.function.Function<Object,Identifier>)field.get(this);
                field.set(this,(java.util.function.Function<Object,Identifier>)(key->{var nativeTexture=nativeLookup.apply(key);return bindings.getOrDefault(nativeTexture,nativeTexture);}));
            }catch(ReflectiveOperationException failure){throw new IllegalStateException("Cannot bind verified Frostbite equipment textures",failure);}
        }
    }
}
