package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;
import java.util.*;

/** QA only: measure visible, stationary populations at a fixed camera/resolution. */
@Mod.EventBusSubscriber(modid="deepfreeze_backport_qa",value=Dist.CLIENT)
public final class ClientFrameBenchmark {
    private static JsonObject job;private static long start,last;private static int poll;
    private static final List<Long> samples=new ArrayList<>();
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(!Boolean.getBoolean("deepfreeze.qa")||e.phase!=TickEvent.Phase.END||job!=null||++poll%10!=0)return;Path request=Path.of("phase2-render.request.json");if(!Files.exists(request))return;try{job=JsonParser.parseString(Files.readString(request)).getAsJsonObject();Files.delete(request);var mc=Minecraft.getInstance();mc.options.framerateLimit().set(260);mc.options.renderDistance().set(2);mc.options.enableVsync().set(false);mc.getWindow().updateVsync(false);mc.options.hideGui=true;mc.getToasts().clear();samples.clear();start=System.nanoTime();last=0;}catch(Exception failure){throw new RuntimeException(failure);}}
    @SubscribeEvent public static void frame(RenderLevelStageEvent e){if(job==null||e.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;long now=System.nanoTime();if(now-start<2_000_000_000L)return;if(last!=0)samples.add(now-last);last=now;if(now-start<7_000_000_000L)return;try{var mc=Minecraft.getInstance();long[] sorted=samples.stream().mapToLong(Long::longValue).sorted().toArray();double mean=samples.stream().mapToLong(Long::longValue).average().orElseThrow()/1e6;job.addProperty("frame_samples",samples.size());job.addProperty("mean_frame_ms",mean);job.addProperty("mean_fps",1000/mean);job.addProperty("frame_p50_ms",sorted[sorted.length/2]/1e6);job.addProperty("frame_p95_ms",sorted[(int)(sorted.length*0.95)]/1e6);job.addProperty("width",mc.getWindow().getWidth());job.addProperty("height",mc.getWindow().getHeight());int count=0;for(var entity:mc.level.entitiesForRendering())if(entity.getTags().contains("phase2_frame_actor")||entity instanceof com.smartstreamlabs.deepfreeze.phase4.SulfurCube||entity instanceof com.smartstreamlabs.deepfreeze.gameplay.Frostbite||entity.getType()==net.minecraft.world.entity.EntityType.ZOMBIE)count++;job.addProperty("client_tracked_population",count);Path dir=Path.of("phase2-frame-performance");Files.createDirectories(dir);String id=job.get("id").getAsString();List<String> csv=new ArrayList<>();csv.add("sample,frame_ms");for(int i=0;i<samples.size();i++)csv.add(i+","+samples.get(i)/1e6);Files.write(dir.resolve(id+".csv"),csv);Files.writeString(dir.resolve(id+".json"),JSON.toJson(job));Files.writeString(Path.of("phase2-render-result.json"),JSON.toJson(job));System.out.println("PHASE2_FRAME_PASS "+id+" fps="+job.get("mean_fps"));job=null;samples.clear();}catch(Exception failure){throw new RuntimeException(failure);}}
    private ClientFrameBenchmark(){}
}
