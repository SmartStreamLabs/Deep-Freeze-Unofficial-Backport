package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.*;
import com.smartstreamlabs.deepfreeze.gameplay.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.*;

/** Test-only arena, gallery and tick measurements. Never shipped in the release JAR. */
public final class Phase2Harness {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final BlockPos CENTER=new BlockPos(104,80,104);
    private static final AABB ARENA=new AABB(78,75,78,131,100,131);
    private static JsonObject job;
    private static int elapsed,cooldown,poll;
    private static long started,heapBefore,gcBefore;
    private static final List<Long> samples=new ArrayList<>();
    private static final List<Zombie> population=new ArrayList<>();
    private static Cow dummy;
    @SubscribeEvent public static void started(ServerStartedEvent event){if(!Boolean.getBoolean("deepfreeze.qa"))return;ServerLevel level=event.getServer().overworld();
        for(int x=80;x<=128;x++)for(int z=80;z<=128;z++){level.setBlock(new BlockPos(x,79,z),Blocks.STONE.defaultBlockState(),2);if(x==80||x==128||z==80||z==128)for(int y=80;y<=83;y++)level.setBlock(new BlockPos(x,y,z),Blocks.STONE.defaultBlockState(),2);}
        gallery(level);
    }
    private static void gallery(ServerLevel l){
        l.setDayTime(18000);l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false,l.getServer());
        for(var e:l.getEntitiesOfClass(LivingEntity.class,new AABB(-5,75,-5,40,95,20)))if(e.getTags().contains("deepfreeze_phase2_demo"))e.discard();
        for(int i=0;i<3;i++){Frostbite f=GameplayContent.FROSTBITE.get().create(l);f.moveTo(4.5+i*5,80,12.5,0,0);f.setNoAi(true);f.setInvulnerable(true);f.setPersistenceRequired();f.addTag("deepfreeze_phase2_demo");if(i==1){f.setBaby(true);f.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.IRON_HELMET));}else f.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(GameplayContent.ICE_BALL.get()));l.addFreshEntity(f);l.setBlock(new BlockPos(4+i*5,82,12),Blocks.LIGHT.defaultBlockState(),2);}
        l.setBlock(new BlockPos(16,79,12),Blocks.PACKED_ICE.defaultBlockState(),2);l.setBlock(new BlockPos(16,80,12),GameplayContent.ICE_CRYSTAL.get().defaultBlockState(),3);
        l.setBlock(new BlockPos(20,80,12),GameplayContent.BRITTLE_ICE.get().defaultBlockState(),3);
        l.setBlock(new BlockPos(24,84,12),Blocks.PACKED_ICE.defaultBlockState(),2);l.setBlock(new BlockPos(24,83,12),GameplayContent.ICICLE.get().defaultBlockState().setValue(IcicleBlock.TIP_DIRECTION,net.minecraft.core.Direction.DOWN).setValue(IcicleBlock.ATTACHED,true),3);l.setBlock(new BlockPos(24,82,12),GameplayContent.ICICLE.get().defaultBlockState().setValue(IcicleBlock.TIP_DIRECTION,net.minecraft.core.Direction.DOWN),3);
    }
    private static long heap(){return Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory();}
    private static long gc(){return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(b->Math.max(0,b.getCollectionCount())).sum();}
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event){if(!Boolean.getBoolean("deepfreeze.qa"))return;
        if(event.phase==TickEvent.Phase.START){if(job!=null&&cooldown==0)started=System.nanoTime();return;}
        try{
            var server=net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();if(server==null)return;ServerLevel level=server.overworld();
            if(job==null){if(++poll%10!=0)return;Path request=Path.of("phase2-case.request.json");if(Files.exists(request)){job=JsonParser.parseString(Files.readString(request)).getAsJsonObject();Files.delete(request);begin(level);}return;}
            if(cooldown>0){if(--cooldown==0)finish();return;}
            elapsed++;
            if(elapsed>job.get("warmup_ticks").getAsInt())samples.add(System.nanoTime()-started);
            if(samples.size()>=job.get("sample_ticks").getAsInt()){
                int minimum=population.stream().mapToInt(e->e.tickCount).min().orElse(elapsed);long live=population.stream().filter(e->!e.isRemoved()).count();
                if(minimum<elapsed-3||live!=job.get("count").getAsInt())throw new AssertionError("Population did not remain loaded/ticking: minAge="+minimum+" elapsed="+elapsed+" alive="+live);
                job.addProperty("minimum_entity_ticks",minimum);job.addProperty("population_alive_at_end",live);job.addProperty("connected_players",level.getServer().getPlayerCount());cleanup(level);cooldown=5;
            }
        }catch(Throwable failure){failure.printStackTrace();try{Files.writeString(Path.of("phase2-case-result.json"),"{\"error\":"+JSON.toJson(failure.toString())+"}");}catch(Exception ignored){}job=null;}
    }
    private static void begin(ServerLevel level)throws Exception{
        cleanup(level);samples.clear();elapsed=0;cooldown=0;level.setDayTime(18000);
        for(var e:level.getEntitiesOfClass(LivingEntity.class,new AABB(-5,75,-5,40,95,20)))if(e.getTags().contains("deepfreeze_phase2_demo"))e.discard();
        boolean combat=job.get("combat").getAsBoolean();int count=job.get("count").getAsInt();
        if(combat){dummy=EntityType.COW.create(level);dummy.moveTo(CENTER.getX()+0.5,80,CENTER.getZ()+0.5,0,0);dummy.setNoAi(true);dummy.setInvulnerable(true);dummy.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100000);dummy.setHealth(100000);level.addFreshEntity(dummy);}
        for(int i=0;i<count;i++){Zombie mob=job.get("kind").getAsString().equals("frostbite")?GameplayContent.FROSTBITE.get().create(level):EntityType.ZOMBIE.create(level);mob.moveTo(88.5+(i%10)*3,80,88.5+(i/10)*3,0,0);mob.setBaby(false);mob.setInvulnerable(true);mob.setPersistenceRequired();mob.setCanPickUpLoot(false);if(mob instanceof Frostbite&&i%4==0)mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(GameplayContent.ICE_BALL.get()));level.addFreshEntity(mob);if(combat)mob.setTarget(dummy);population.add(mob);}
        System.gc();heapBefore=heap();gcBefore=gc();Files.writeString(Path.of("phase2-current-case.json"),JSON.toJson(job));System.out.println("PHASE2_BENCH_START "+JSON.toJson(job).replace('\n',' '));
    }
    private static void cleanup(ServerLevel level){for(var mob:population)mob.discard();population.clear();if(dummy!=null){dummy.discard();dummy=null;}for(var e:level.getEntitiesOfClass(IceBall.class,ARENA))e.discard();}
    private static void finish()throws Exception{
        JsonObject result=job.deepCopy();long[] sorted=samples.stream().mapToLong(Long::longValue).sorted().toArray();
        result.addProperty("tick_mean_ms",samples.stream().mapToLong(Long::longValue).average().orElse(0)/1e6);result.addProperty("tick_p50_ms",sorted[sorted.length/2]/1e6);result.addProperty("tick_p95_ms",sorted[(int)(sorted.length*0.95)]/1e6);result.addProperty("tick_max_ms",sorted[sorted.length-1]/1e6);result.addProperty("heap_before_bytes",heapBefore);result.addProperty("gc_collections_during_case",gc()-gcBefore);System.gc();result.addProperty("heap_after_cleanup_gc_bytes",heap());result.addProperty("tick_samples",samples.size());
        Path out=Path.of("phase2-performance");Files.createDirectories(out);String id=job.get("id").getAsString();List<String> csv=new ArrayList<>();csv.add("sample,tick_ms");for(int i=0;i<samples.size();i++)csv.add(i+","+(samples.get(i)/1e6));Files.write(out.resolve(id+".csv"),csv);Files.writeString(out.resolve(id+".json"),JSON.toJson(result));Files.writeString(Path.of("phase2-case-result.json"),JSON.toJson(result));System.out.println("PHASE2_BENCH_PASS "+id+" mean_ms="+result.get("tick_mean_ms"));job=null;samples.clear();
    }
    private Phase2Harness(){}
}
