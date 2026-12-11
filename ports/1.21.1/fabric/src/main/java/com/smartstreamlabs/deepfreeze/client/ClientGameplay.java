package com.smartstreamlabs.deepfreeze.client;
import com.mojang.math.Axis;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
public final class ClientGameplay implements net.fabricmc.api.ClientModInitializer {
@Override public void onInitializeClient(){
  renderers(); layers(); particles(); eggColors(); setup(); menus();
  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.JOIN.register((handler,sender,client)->Visuals.login());
  net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(ConversionSync.State.TYPE,(p,c)->c.client().execute(()->conversion(p.id(),p.converting())));
  net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(ConversionSync.Crack.TYPE,(p,c)->c.client().execute(()->crack(p.pos(),p.state())));
  net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(ConversionSync.Palette.TYPE,(p,c)->c.client().execute(()->palette(p)));
 }

    public static void renderers(){net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(GameplayContent.FROSTBITE.get(),FrostbiteRenderer::new);net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(GameplayContent.ICE_BALL_ENTITY.get(),ThrownItemRenderer::new);net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.SULFUR_CUBE.get(),SulfurCubeRenderer::new);}
    public static void layers(){net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(FrostbiteRenderer.ADULT,()->FrostbiteModel.layer(false,0));net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(FrostbiteRenderer.BABY,()->FrostbiteModel.layer(true,0));net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(FrostbiteRenderer.OUTER,()->FrostbiteModel.layer(false,0.25F));net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(SulfurCubeRenderer.ADULT_IN,()->SulfurCubeRenderer.layer(false,false));net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(SulfurCubeRenderer.ADULT_OUT,()->SulfurCubeRenderer.layer(false,true));net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(SulfurCubeRenderer.BABY_IN,()->SulfurCubeRenderer.layer(true,false));net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(SulfurCubeRenderer.BABY_OUT,()->SulfurCubeRenderer.layer(true,true));}
    public static void particles(){net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry.getInstance().register(GameplayContent.FREEZING_PARTICLE.get(),FreezingParticle.Provider::new);net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry.getInstance().register(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.GOO.get(),SulfurGooParticle.Provider::new);}
    // Native 1.21 item tints include alpha; RGB-only white makes the eggs invisible.
    public static void eggColors(){net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack,tint)->0xFFFFFFFF,GameplayContent.FROSTBITE_EGG.get(),com.smartstreamlabs.deepfreeze.phase4.Phase4Content.SULFUR_EGG.get());}
    public static void setup(){net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(GameplayContent.BRITTLE_ICE.get(),RenderType.translucent());net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(GameplayContent.ICE_CRYSTAL.get(),RenderType.cutout());net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlock(GameplayContent.ICICLE.get(),RenderType.cutout());}
    public static void menus(){net.minecraft.client.gui.screens.MenuScreens.register(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.PLAYLIST_MENU.get(),JukeboxPlaylistScreen::new);}
    public static void conversion(int id,boolean converting){var level=Minecraft.getInstance().level;if(level!=null){var entity=level.getEntity(id);if(entity!=null)com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(entity).putBoolean(GameplayEvents.SHAKING,converting);}}
    public static void crack(net.minecraft.core.BlockPos pos,int state){Minecraft.getInstance().particleEngine.destroy(pos,net.minecraft.world.level.block.Block.stateById(state));}
    public static void palette(ConversionSync.Palette p){var level=Minecraft.getInstance().level;if(level!=null&&level.getEntity(p.id()) instanceof net.minecraft.world.entity.LivingEntity living)FreezingParticleSync.apply(living,p);}
    public static final class Visuals {
        public static void login(){FrostbiteRenderBuffers.install();}
        public static void conversionShake(net.minecraft.world.entity.LivingEntity entity,com.mojang.blaze3d.vertex.PoseStack pose){if(com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(entity).getBoolean(GameplayEvents.SHAKING))pose.mulPose(Axis.YP.rotationDegrees((float)(Math.cos(entity.tickCount*3.25)*Math.PI*0.4)));}
        public static void frostParticles(net.minecraft.world.entity.Entity entity){if(!entity.level().isClientSide)return;var data=com.smartstreamlabs.deepfreeze.fabric.PersistentData.of(entity);if(!data.getBoolean(FreezingParticleSync.ACTIVE))return;Minecraft mc=Minecraft.getInstance();if(mc.player==null||mc.player.distanceToSqr(entity)>1024||entity.getRandom().nextInt((entity.isInvisible()?15:4)*(data.getBoolean(FreezingParticleSync.AMBIENT)?5:1))!=0)return;int[] colors=data.getIntArray(FreezingParticleSync.COLORS);if(colors.length==0)return;int color=colors[entity.getRandom().nextInt(colors.length)];entity.level().addParticle(color==-1?GameplayContent.FREEZING_PARTICLE.get():net.minecraft.core.particles.ColorParticleOption.create(net.minecraft.core.particles.ParticleTypes.ENTITY_EFFECT,0xFF000000|color),entity.getRandomX(0.5),entity.getRandomY(),entity.getRandomZ(0.5),color==-1?1:((color>>16)&255)/255D,color==-1?1:((color>>8)&255)/255D,color==-1?1:(color&255)/255D);}
    }
}
