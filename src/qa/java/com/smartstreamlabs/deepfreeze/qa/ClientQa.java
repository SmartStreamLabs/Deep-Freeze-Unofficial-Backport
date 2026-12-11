package com.smartstreamlabs.deepfreeze.qa;

import com.mojang.blaze3d.platform.NativeImage;
import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import com.smartstreamlabs.deepfreeze.forge.ForgeBlocks;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

@Mod.EventBusSubscriber(modid="deepfreeze_backport_qa",value=Dist.CLIENT)
public final class ClientQa {
    private static int ticks;
    private static int menuWarmup;
    private static net.minecraft.client.multiplayer.ServerStatusPinger qaPinger;
    private static net.minecraft.client.multiplayer.ServerData qaPendingServer;
    private static volatile Throwable qaPingFailure;
    private static int qaPingTicks;
    private static boolean done;
    private static boolean listJoining;
    private static int captureTicks=-1;
    private static int actionTicks=-1;
    private static int actionIndex;
    private static final Set<String> observed=new LinkedHashSet<>();
    private static final List<String> actions=new ArrayList<>();
    private static final Set<String> phase2Observed=new TreeSet<>();
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if(!Boolean.getBoolean("deepfreeze.qa") || event.phase!=TickEvent.Phase.END) return;
        mc.options.pauseOnLostFocus=false;
        try { if(Files.deleteIfExists(Path.of("qa-exit.request"))){mc.stop();return;} }
        catch(java.io.IOException failure){throw new IllegalStateException("Cannot consume QA exit request",failure);}
        // Developer-only loopback connector. Avoid native keyboard/focus injection
        // for repeated client/server validation. Never included in the public JAR.
        try {
            if(mc.level==null&&mc.getConnection()==null&&mc.getOverlay()==null&&!(mc.screen instanceof net.minecraft.client.gui.screens.ConnectScreen)){
                if(Files.deleteIfExists(Path.of("qa-list-connect.request"))){mc.setScreen(new net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen(new net.minecraft.client.gui.screens.TitleScreen()));listJoining=true;return;}
                if(listJoining&&mc.screen instanceof net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen screen&&screen.getServers().size()>0){var server=screen.getServers().get(0);if(server.ping>=0&&server.forgeData!=null){if(!server.ip.matches("127\\.0\\.0\\.1:[0-9]+"))throw new IllegalArgumentException("Loopback QA only");listJoining=false;net.minecraft.client.gui.screens.ConnectScreen.startConnecting(screen,mc,net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(server.ip),server,false);return;}}
            }
            Path request=Path.of("qa-connect.request");
            if(++menuWarmup>40&&mc.level==null&&mc.getConnection()==null&&mc.getOverlay()==null&&Files.exists(request)){
                String address=Files.readString(request).strip();Files.delete(request);
                if(!address.matches("127\\.0\\.0\\.1:[0-9]+"))throw new IllegalArgumentException("QA connection must use loopback");
                if(qaPinger!=null)qaPinger.removeAll();
                var server=new net.minecraft.client.multiplayer.ServerData("Deep Freeze isolated QA",address,false);server.ping=-1;
                var pinger=new net.minecraft.client.multiplayer.ServerStatusPinger();qaPinger=pinger;qaPendingServer=server;qaPingTicks=0;qaPingFailure=null;
                Thread thread=new Thread(()->{try{pinger.pingServer(server,()->{});}catch(Throwable failure){qaPingFailure=failure;}},"DeepFreeze-QA-StatusPing");thread.setDaemon(true);thread.start();
                return;
            }
            if(qaPinger!=null){
                qaPinger.tick();
                if(qaPendingServer.ping>=0&&qaPendingServer.forgeData!=null){
                    var server=qaPendingServer;qaPinger.removeAll();qaPinger=null;qaPendingServer=null;
                    System.out.println("DEEPFREEZE_QA_CONNECT verified Forge status ping "+server.ip);
                    net.minecraft.client.gui.screens.ConnectScreen.startConnecting(new net.minecraft.client.gui.screens.TitleScreen(),mc,net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(server.ip),server,false);return;
                }
                if(qaPingFailure!=null||++qaPingTicks>300){Files.writeString(Path.of("qa-connection-error.txt"),"Status ping failed: "+qaPingFailure);qaPinger.removeAll();qaPinger=null;qaPendingServer=null;}
            }
        }catch(java.io.IOException failure){throw new IllegalStateException("Cannot consume QA connection request",failure);}
        if(mc.level==null || mc.player==null || mc.getConnection()==null)return;
        controls(mc);
        if(done)return;
        if(++ticks<140) return;
        done=true;
        List<String> results=new ArrayList<>();
        try {
            int states=0,quads=0;
            for(var def : DecorativeBlocks.ALL) {
                var b=ForgeBlocks.BLOCKS_BY_ID.get(def.id()).get();
                for(var s : b.getStateDefinition().getPossibleStates()) {
                    BakedModel model=mc.getBlockRenderer().getBlockModel(s);
                    ParityTests.check(model!=mc.getModelManager().getMissingModel(),"missing block model "+s);
                    List<Direction> faces=new ArrayList<>(Arrays.asList(Direction.values()));faces.add(null);
                    for(Direction face:faces) {
                        for(BakedQuad quad:model.getQuads(s,face,RandomSource.create(0))) {
                            ParityTests.check(!quad.getSprite().contents().name().equals(MissingTextureAtlasSprite.getLocation()),"missing texture "+s);
                            quads++;
                        }
                    }
                    states++;
                }
                BakedModel item=mc.getItemRenderer().getModel(new ItemStack(b),mc.level,mc.player,0);
                ParityTests.check(item!=mc.getModelManager().getMissingModel(),"missing item model "+def.id());
                String key="block.minecraft."+def.id();
                ParityTests.check(!Component.translatable(key).getString().equals(key),"missing translation "+key);
                results.add("PASS model, item, translation "+def.id());
            }
            long recipes=mc.getConnection().getRecipeManager().getRecipes().stream().filter(r->com.smartstreamlabs.deepfreeze.registry.NamespaceIds.ENTRIES.stream().anyMatch(row->row.registry().toString().equals("minecraft:recipe")&&row.newId().equals(r.getId()))).count();
            int p2states=0;
            for(var ref:List.of(GameplayContent.BRITTLE_ICE,GameplayContent.ICE_CRYSTAL,GameplayContent.ICICLE)){
                for(var s:ref.get().getStateDefinition().getPossibleStates()){
                    BakedModel model=mc.getBlockRenderer().getBlockModel(s);ParityTests.check(model!=mc.getModelManager().getMissingModel(),"missing gameplay block model "+s);
                    List<Direction> faces=new ArrayList<>(Arrays.asList(Direction.values()));faces.add(null);int count=0;
                    for(Direction face:faces)for(BakedQuad quad:model.getQuads(s,face,RandomSource.create(0))){ParityTests.check(!quad.getSprite().contents().name().equals(MissingTextureAtlasSprite.getLocation()),"gameplay missing sprite "+s);count++;}
                    ParityTests.check(count>0,"empty gameplay model "+s);p2states++;
                }
            }
            for(var ref:GameplayContent.ITEMS.getEntries()){var stack=new ItemStack(ref.get());ParityTests.check(mc.getItemRenderer().getModel(stack,mc.level,mc.player,0)!=mc.getModelManager().getMissingModel(),"gameplay item model "+ref.getId());results.add("PASS Phase 2 item model "+ref.getId());}
            for(var ref:GameplayContent.SOUNDS.getEntries()){
                var sound=mc.getSoundManager().getSoundEvent(ref.getId());ParityTests.check(sound!=null,"sound not loaded "+ref.getId());
                if(sound.getSubtitle()!=null)ParityTests.check(!sound.getSubtitle().getString().startsWith("subtitles."),"unresolved original sound subtitle "+ref.getId());
            }
            results.add("PASS Phase 2 models "+p2states+" block states; "+GameplayContent.SOUNDS.getEntries().size()+" sound events loaded");
            var babyEntity=GameplayContent.FROSTBITE.get().create(mc.level);babyEntity.setBaby(true);
            var babyModel=new com.smartstreamlabs.deepfreeze.client.FrostbiteModel(mc.getEntityModels().bakeLayer(com.smartstreamlabs.deepfreeze.client.FrostbiteRenderer.BABY));
            for(int frame=0;frame<20;frame++){babyModel.prepareMobModel(babyEntity,frame,0.7F,0);babyModel.setupAnim(babyEntity,frame,0.7F,frame,20,10);ParityTests.check(Math.abs(babyModel.head.y-15.25F)<0.001&&Math.abs(babyModel.body.y-17.5F)<0.001&&Math.abs(babyModel.rightArm.y-15.5F)<0.001&&Math.abs(babyModel.rightLeg.y-20)<0.001,"baby animation preserves measured joint pivots");}
            results.add("PASS baby animation pivots over 20 walking frames, no adult pivot reset");
            ParityTests.check(recipes==52,"52 original synced recipes, got "+recipes);
            int phase4States=0;
            for(var ref:com.smartstreamlabs.deepfreeze.phase4.Phase4Content.BLOCKS.getEntries())for(var state:ref.get().getStateDefinition().getPossibleStates()){
                ParityTests.check(mc.getBlockRenderer().getBlockModel(state)!=mc.getModelManager().getMissingModel(),"missing Phase4 state model "+state);phase4States++;
            }
            for(var ref:com.smartstreamlabs.deepfreeze.phase4.Phase4Content.ITEMS.getEntries()){
                var stack=new ItemStack(ref.get());ParityTests.check(mc.getItemRenderer().getModel(stack,mc.level,mc.player,0)!=mc.getModelManager().getMissingModel(),"missing Phase4 item "+ref.getId());
            }
            for(var ref:com.smartstreamlabs.deepfreeze.phase4.Phase4Content.SOUNDS.getEntries())ParityTests.check(mc.getSoundManager().getSoundEvent(ref.getId())!=null,"missing Phase4 sound "+ref.getId());
            results.add("PASS Phase 4: "+phase4States+" states, all items, all remaining sound events");
            results.add("PASS multiplayer recipe sync 52");
            results.add("PASS loaded block states "+states+" quads "+quads);
            results.add("PASS connection "+mc.getConnection().getConnection().isConnected());
            mc.options.hideGui=true;
            mc.getToasts().clear();
            captureTicks=10;
            Files.write(Path.of("client-parity-results.txt"),results);
            System.out.println("DEEPFREEZE_CLIENT_QA_PASS states="+states+" quads="+quads+" recipes="+recipes);
        } catch(Throwable failure) {
            results.add("FAIL "+failure);
            try {Files.write(Path.of("client-parity-results.txt"),results);}catch(Exception ignored){}
            failure.printStackTrace();
            System.out.println("DEEPFREEZE_CLIENT_QA_FAIL "+failure);
        }
    }
    private static void controls(Minecraft mc) {
        try {
            BlockPos target=new BlockPos(12,80,14);
            for(var entity:mc.level.entitiesForRendering()){
                if(entity instanceof Frostbite f){phase2Observed.add(f.isBaby()?"baby_frostbite":"adult_frostbite");if(!f.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty())phase2Observed.add("equipped_frostbite");if(f.swinging||f.swingTime>0)phase2Observed.add("frostbite_swing");}
                if(entity instanceof IceBall)phase2Observed.add("ice_ball_projectile");
                if(entity instanceof net.minecraft.world.entity.item.FallingBlockEntity falling&&falling.getBlockState().is(GameplayContent.ICICLE.get()))phase2Observed.add("falling_icicle");
                if(entity instanceof net.minecraft.world.entity.LivingEntity living){if(living.getPersistentData().getBoolean(FreezingParticleSync.ACTIVE))phase2Observed.add("freezing_palette");if(living.getTicksFrozen()>0)phase2Observed.add("frozen_ticks");if(living.getPersistentData().getBoolean(GameplayEvents.SHAKING))phase2Observed.add("zombie_conversion");}
            }
            if(Files.deleteIfExists(Path.of("qa-phase2-finish.request")))Files.write(Path.of("phase2-network-results.txt"),phase2Observed);
            if(Files.deleteIfExists(Path.of("qa-throw.request"))){ItemStack ball=new ItemStack(GameplayContent.ICE_BALL.get(),16);mc.player.getInventory().selected=0;mc.player.getInventory().setItem(0,ball);mc.gameMode.handleCreativeModeItemAdd(ball,36);mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);mc.player.swing(InteractionHand.MAIN_HAND);}
            String block=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(target).getBlock()).toString();
            if(block.startsWith("minecraft:")&&ForgeBlocks.BLOCKS_BY_ID.containsKey(block.substring(10)))observed.add(block);
            if(Files.deleteIfExists(Path.of("qa-observer-finish.request"))) {
                boolean pass=observed.size()==21;
                Files.writeString(Path.of("observer-results.txt"),(pass?"PASS":"FAIL")+" observer saw "+observed.size()+" block identities\n"+String.join("\n",observed));
            }
            if(Files.deleteIfExists(Path.of("qa-capture.request"))) {mc.mouseHandler.releaseMouse();mc.options.hideGui=true;mc.getToasts().clear();captureTicks=10;}
            if(captureTicks>=0 && --captureTicks==0) {
                try(NativeImage capture=Screenshot.takeScreenshot(mc.getMainRenderTarget())){capture.writeToFile(Path.of("client-gallery.png"));}
            }
            if(Files.deleteIfExists(Path.of("qa-place.request"))) {actionTicks=0;actionIndex=0;actions.clear();}
            if(actionTicks<0)return;
            var definition=DecorativeBlocks.ALL.get(actionIndex);
            var expected=ForgeBlocks.BLOCKS_BY_ID.get(definition.id()).get();
            if(actionTicks==0) {
                ItemStack stack=new ItemStack(expected,64);
                mc.player.getInventory().selected=0;
                mc.player.getInventory().setItem(0,stack);
                mc.gameMode.handleCreativeModeItemAdd(stack,36);
                mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(new Vec3(12.5,80.0,14.5),Direction.UP,target.below(),false));
            }
            if(actionTicks==8) {
                ParityTests.check(mc.level.getBlockState(target).is(expected),"network placement "+definition.id());
                actions.add("PASS client network placement "+definition.id());
                mc.gameMode.startDestroyBlock(target,Direction.UP);
            }
            if(++actionTicks==16) {
                ParityTests.check(mc.level.getBlockState(target).isAir(),"network removal "+definition.id());
                actions.add("PASS client network removal "+definition.id());
                actionTicks=0;
                if(++actionIndex==DecorativeBlocks.ALL.size()) {
                    actionTicks=-1;
                    Files.write(Path.of("network-actions-results.txt"),actions);
                    System.out.println("DEEPFREEZE_NETWORK_ACTIONS_PASS 21 placements and 21 breaks");
                }
            }
        }catch(Throwable failure) {
            actionTicks=-1;
            actions.add("FAIL "+failure);
            try{Files.write(Path.of("network-actions-results.txt"),actions);}catch(Exception ignored){}
            failure.printStackTrace();
        }
    }
}
