package com.smartstreamlabs.deepfreeze.client;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.mojang.math.Axis;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@net.neoforged.fml.common.EventBusSubscriber(modid=GameplayContent.MOD,value=Dist.CLIENT)
public final class ClientGameplay {
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(GameplayContent.FROSTBITE.get(),FrostbiteRenderer::new);e.registerEntityRenderer(GameplayContent.ICE_BALL_ENTITY.get(),ThrownItemRenderer::new);e.registerEntityRenderer(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.SULFUR_CUBE.get(),SulfurCubeRenderer::new);}
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){e.registerLayerDefinition(FrostbiteRenderer.ADULT,()->FrostbiteModel.layer(false,0));e.registerLayerDefinition(FrostbiteRenderer.BABY,()->FrostbiteModel.layer(true,0));e.registerLayerDefinition(FrostbiteRenderer.OUTER,()->FrostbiteModel.layer(false,0.25F));e.registerLayerDefinition(SulfurCubeRenderer.ADULT_IN,()->SulfurCubeRenderer.layer(false,false));e.registerLayerDefinition(SulfurCubeRenderer.ADULT_OUT,()->SulfurCubeRenderer.layer(false,true));e.registerLayerDefinition(SulfurCubeRenderer.BABY_IN,()->SulfurCubeRenderer.layer(true,false));e.registerLayerDefinition(SulfurCubeRenderer.BABY_OUT,()->SulfurCubeRenderer.layer(true,true));}
    @SubscribeEvent public static void particles(RegisterParticleProvidersEvent e){e.registerSpriteSet(GameplayContent.FREEZING_PARTICLE.get(),FreezingParticle.Provider::new);e.registerSpriteSet(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.GOO.get(),SulfurGooParticle.Provider::new);}
    // 26.1 reads tint sources and transparency from the verified native item/model data.
    private static final net.minecraft.util.context.ContextKey<Float> CONVERSION_ROTATION = new net.minecraft.util.context.ContextKey<>(net.minecraft.resources.Identifier.fromNamespaceAndPath(GameplayContent.MOD,"conversion_rotation"));
    @SubscribeEvent public static void renderStates(net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent e) {
        e.registerEntityModifier(new com.google.common.reflect.TypeToken<net.minecraft.client.renderer.entity.LivingEntityRenderer<net.minecraft.world.entity.LivingEntity,net.minecraft.client.renderer.entity.state.LivingEntityRenderState,?>>() {},(entity,state)->state.setRenderData(CONVERSION_ROTATION,entity instanceof net.minecraft.world.entity.monster.zombie.Zombie&&entity.getPersistentData().getBooleanOr(GameplayEvents.SHAKING,false)?(float)(Math.cos(entity.tickCount*3.25)*Math.PI*0.4):null));
    }
    @SubscribeEvent public static void menus(RegisterMenuScreensEvent e){e.register(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.PLAYLIST_MENU.get(),JukeboxPlaylistScreen::new);}
    public static void conversion(int id,boolean converting){var level=Minecraft.getInstance().level;if(level!=null){var entity=level.getEntity(id);if(entity!=null)entity.getPersistentData().putBoolean(GameplayEvents.SHAKING,converting);}}
    public static void crack(net.minecraft.core.BlockPos pos,int state){Minecraft.getInstance().level.addDestroyBlockEffect(pos,net.minecraft.world.level.block.Block.stateById(state));}
    public static void palette(ConversionSync.Palette p){var level=Minecraft.getInstance().level;if(level!=null&&level.getEntity(p.id()) instanceof net.minecraft.world.entity.LivingEntity living)FreezingParticleSync.apply(living,p);}
    @net.neoforged.fml.common.EventBusSubscriber(modid=GameplayContent.MOD,value=Dist.CLIENT)
    public static final class Visuals {
        @SubscribeEvent public static void login(ClientPlayerNetworkEvent.LoggingIn event){FrostbiteRenderBuffers.install();}
        @SubscribeEvent public static void conversionShake(RenderLivingEvent.Pre<?,?,?> e){e.getPoseStack().mulPose(Axis.YP.rotationDegrees(e.getRenderState().getRenderDataOrDefault(CONVERSION_ROTATION,0F)));}
        @SubscribeEvent public static void frostParticles(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){var entity=e.getEntity();if(!entity.level().isClientSide())return;var data=entity.getPersistentData();if(!data.getBooleanOr(FreezingParticleSync.ACTIVE,false))return;Minecraft mc=Minecraft.getInstance();if(mc.player==null||mc.player.distanceToSqr(entity)>1024||entity.getRandom().nextInt((entity.isInvisible()?15:4)*(data.getBooleanOr(FreezingParticleSync.AMBIENT,false)?5:1))!=0)return;int[] colors=data.getIntArray(FreezingParticleSync.COLORS).orElseGet(()->new int[0]);if(colors.length==0)return;int color=colors[entity.getRandom().nextInt(colors.length)];entity.level().addParticle(color==-1?GameplayContent.FREEZING_PARTICLE.get():net.minecraft.core.particles.ColorParticleOption.create(net.minecraft.core.particles.ParticleTypes.ENTITY_EFFECT,0xFF000000|color),entity.getRandomX(0.5),entity.getRandomY(),entity.getRandomZ(0.5),color==-1?1:((color>>16)&255)/255D,color==-1?1:((color>>8)&255)/255D,color==-1?1:(color&255)/255D);}
    }
}
