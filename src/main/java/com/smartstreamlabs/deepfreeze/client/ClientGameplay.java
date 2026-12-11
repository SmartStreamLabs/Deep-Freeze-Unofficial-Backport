package com.smartstreamlabs.deepfreeze.client;
import com.mojang.math.Axis;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid=GameplayContent.MOD,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class ClientGameplay {
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(GameplayContent.FROSTBITE.get(),FrostbiteRenderer::new);e.registerEntityRenderer(GameplayContent.ICE_BALL_ENTITY.get(),ThrownItemRenderer::new);e.registerEntityRenderer(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.SULFUR_CUBE.get(),SulfurCubeRenderer::new);}
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){e.registerLayerDefinition(FrostbiteRenderer.ADULT,()->FrostbiteModel.layer(false,0));e.registerLayerDefinition(FrostbiteRenderer.BABY,()->FrostbiteModel.layer(true,0));e.registerLayerDefinition(FrostbiteRenderer.OUTER,()->FrostbiteModel.layer(false,0.25F));e.registerLayerDefinition(SulfurCubeRenderer.ADULT_IN,()->SulfurCubeRenderer.layer(false,false));e.registerLayerDefinition(SulfurCubeRenderer.ADULT_OUT,()->SulfurCubeRenderer.layer(false,true));e.registerLayerDefinition(SulfurCubeRenderer.BABY_IN,()->SulfurCubeRenderer.layer(true,false));e.registerLayerDefinition(SulfurCubeRenderer.BABY_OUT,()->SulfurCubeRenderer.layer(true,true));}
    @SubscribeEvent public static void particles(RegisterParticleProvidersEvent e){e.registerSpriteSet(GameplayContent.FREEZING_PARTICLE.get(),FreezingParticle.Provider::new);e.registerSpriteSet(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.GOO.get(),SulfurGooParticle.Provider::new);}
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void eggColors(RegisterColorHandlersEvent.Item e){e.register((stack,tint)->0xFFFFFF,GameplayContent.FROSTBITE_EGG.get(),com.smartstreamlabs.deepfreeze.phase4.Phase4Content.SULFUR_EGG.get());}
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->{ItemBlockRenderTypes.setRenderLayer(GameplayContent.BRITTLE_ICE.get(),RenderType.translucent());ItemBlockRenderTypes.setRenderLayer(GameplayContent.ICE_CRYSTAL.get(),RenderType.cutout());ItemBlockRenderTypes.setRenderLayer(GameplayContent.ICICLE.get(),RenderType.cutout());net.minecraft.client.gui.screens.MenuScreens.register(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.PLAYLIST_MENU.get(),JukeboxPlaylistScreen::new);});}
    public static void conversion(int id,boolean converting){var level=Minecraft.getInstance().level;if(level!=null){var entity=level.getEntity(id);if(entity!=null)entity.getPersistentData().putBoolean(GameplayEvents.SHAKING,converting);}}
    public static void crack(net.minecraft.core.BlockPos pos,int state){Minecraft.getInstance().particleEngine.destroy(pos,net.minecraft.world.level.block.Block.stateById(state));}
    public static void palette(ConversionSync.Palette p){var level=Minecraft.getInstance().level;if(level!=null&&level.getEntity(p.id()) instanceof net.minecraft.world.entity.LivingEntity living)FreezingParticleSync.apply(living,p);}
    @Mod.EventBusSubscriber(modid=GameplayContent.MOD,value=Dist.CLIENT)
    public static final class Visuals {
        @SubscribeEvent public static void login(ClientPlayerNetworkEvent.LoggingIn event){FrostbiteRenderBuffers.install();}
        @SubscribeEvent public static void conversionShake(RenderLivingEvent.Pre<?,?> e){if(e.getEntity().getPersistentData().getBoolean(GameplayEvents.SHAKING))e.getPoseStack().mulPose(Axis.YP.rotationDegrees((float)(Math.cos(e.getEntity().tickCount*3.25)*Math.PI*0.4)));}
        @SubscribeEvent public static void frostParticles(LivingEvent.LivingTickEvent e){var entity=e.getEntity();if(!entity.level().isClientSide)return;var data=entity.getPersistentData();if(!data.getBoolean(FreezingParticleSync.ACTIVE))return;Minecraft mc=Minecraft.getInstance();if(mc.player==null||mc.player.distanceToSqr(entity)>1024||entity.getRandom().nextInt((entity.isInvisible()?15:4)*(data.getBoolean(FreezingParticleSync.AMBIENT)?5:1))!=0)return;int[] colors=data.getIntArray(FreezingParticleSync.COLORS);if(colors.length==0)return;int color=colors[entity.getRandom().nextInt(colors.length)];entity.level().addParticle(color==-1?GameplayContent.FREEZING_PARTICLE.get():net.minecraft.core.particles.ParticleTypes.ENTITY_EFFECT,entity.getRandomX(0.5),entity.getRandomY(),entity.getRandomZ(0.5),color==-1?1:((color>>16)&255)/255D,color==-1?1:((color>>8)&255)/255D,color==-1?1:(color&255)/255D);}
    }
}
