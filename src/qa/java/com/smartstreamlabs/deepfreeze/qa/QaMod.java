package com.smartstreamlabs.deepfreeze.qa;

import com.mojang.logging.LogUtils;
import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import com.smartstreamlabs.deepfreeze.forge.ForgeBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Development-only orchestration. This entire source set is excluded from release JARs. */
@Mod("deepfreeze_backport_qa")
public final class QaMod {
    private final List<Runnable> pending = new ArrayList<>();
    private final List<String> networkResults = new ArrayList<>();
    public QaMod() {
        if(Boolean.getBoolean("deepfreeze.testDisc"))Phase4TestItems.register(net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus());
        if (Boolean.getBoolean("deepfreeze.qa")) {
            MinecraftForge.EVENT_BUS.addListener(this::serverStarted);
            MinecraftForge.EVENT_BUS.addListener(this::login);
            MinecraftForge.EVENT_BUS.addListener(this::interact);
            MinecraftForge.EVENT_BUS.addListener(this::broken);
            MinecraftForge.EVENT_BUS.addListener(this::serverTick);
            MinecraftForge.EVENT_BUS.register(Phase2Harness.class);
        }
    }
    private void serverStarted(ServerStartedEvent event) {
        ServerLevel level = event.getServer().overworld();
        List<String> results = new ArrayList<>();
        try {
            if (Files.exists(Path.of("gallery-persistence.flag"))) {
                int i=0;
                for(var def:DecorativeBlocks.ALL) {
                    BlockPos savedPos=new BlockPos((i%7)*4,80,(i/7)*4);
                    ParityTests.check(level.getBlockState(savedPos).equals(ForgeBlocks.BLOCKS_BY_ID.get(def.id()).get().defaultBlockState()),"saved gallery block "+def.id());
                    i++;
                }
                results.add("PASS disk save/reload 21 gallery block identities and states");
            }
            for (String name : ParityTests.properties().keySet()) {
                ParityTests.testBlock(level,new BlockPos(0,100,0),name);
                results.add("PASS block " + name);
            }
            for (var fact : ParityTests.recipes()) {
                ParityTests.testRecipe(level,fact.getAsJsonObject());
                results.add("PASS recipe " + fact.getAsJsonObject().get("id").getAsString());
            }
            ParityTests.testIntegration(level);
            results.add("PASS integration");
            results.add("ASSERTIONS " + ParityTests.assertions);
            createGallery(level);
            Files.writeString(Path.of("gallery-persistence.flag"),"21 default states at gallery positions\n");
            results.add("PASS gallery construction");
            Files.write(Path.of("server-parity-results.txt"),results);
            LogUtils.getLogger().info("DEEPFREEZE_SERVER_QA_PASS assertions={}",ParityTests.assertions);
        } catch (Throwable failure) {
            results.add("FAIL " + failure);
            try { Files.write(Path.of("server-parity-results.txt"),results); } catch (Exception ignored) {}
            LogUtils.getLogger().error("DEEPFREEZE_SERVER_QA_FAIL",failure);
        }
    }
    private void createGallery(ServerLevel level) {
        level.setDayTime(6000);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,level.getServer());
        level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false,level.getServer());
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,level.getServer());
        for(int x=-5;x<35;x++) for(int z=-5;z<20;z++) {
            level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
            for(int y=80;y<86;y++) level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
        int i=0;
        for(var def : DecorativeBlocks.ALL) {
            int x = (i%7)*4, z = (i/7)*4;
            level.setBlock(new BlockPos(x,80,z),ForgeBlocks.BLOCKS_BY_ID.get(def.id()).get().defaultBlockState(),3);
            i++;
        }
        level.setDefaultSpawnPos(new BlockPos(12,80,16),0);
    }
    private void login(PlayerEvent.PlayerLoggedInEvent event) {
        if(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            player.setGameMode(GameType.CREATIVE);
            player.teleportTo(player.server.overworld(),12,87,20,180,28);
            player.getAbilities().flying=true;
            player.onUpdateAbilities();
            int slot=0;
            for(var block : ForgeBlocks.BLOCKS_BY_ID.values()) player.getInventory().setItem(slot++,new ItemStack(block.get()));
            player.sendSystemMessage(Component.literal("Deep Freeze QA: 21 decorative blocks. Server tests: see server-parity-results.txt"));
            LogUtils.getLogger().info("DEEPFREEZE_MULTIPLAYER_JOIN {}",player.getGameProfile().getName());
        }
    }
    private void interact(PlayerInteractEvent.RightClickBlock event) {
        if(event.getLevel().isClientSide() || !(event.getItemStack().getItem() instanceof net.minecraft.world.item.BlockItem item)) return;
        if(com.smartstreamlabs.deepfreeze.forge.ForgeBlocks.BLOCKS_BY_ID.values().stream().noneMatch(ref->ref.get()==item.getBlock())) return;
        BlockPos target=event.getPos().relative(event.getFace()).immutable();
        if(!target.equals(new BlockPos(12,80,14))) return;
        pending.add(() -> {
            boolean ok=event.getLevel().getBlockState(target).is(item.getBlock());
            networkResults.add((ok?"PASS":"FAIL")+" network placement "+net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(item.getBlock()));
        });
    }
    private void broken(BlockEvent.BreakEvent event) {
        if(!event.getPos().equals(new BlockPos(12,80,14)))return;
        pending.add(() -> networkResults.add((event.getLevel().getBlockState(event.getPos()).isAir()?"PASS":"FAIL")+" network break "+event.getState().getBlock()));
    }
    private void serverTick(TickEvent.ServerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || pending.isEmpty())return;
        pending.forEach(Runnable::run);
        pending.clear();
        try {Files.write(Path.of("network-placement-results.txt"),networkResults);}catch(Exception e){throw new RuntimeException(e);}
    }
}
