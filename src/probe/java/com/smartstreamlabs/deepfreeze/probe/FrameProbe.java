package com.smartstreamlabs.deepfreeze.probe;

import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.nio.file.*;
import java.util.*;

/** QA observer only. Identical instrumentation runs with stock Forge and candidate.
 * No game data, renderers, registries, world changes or Deep Freeze dependencies.
 */
@Mod("df_frame_probe")
public final class FrameProbe {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private JsonObject job;private long start,last,warmupNanos=2_000_000_000L,measureNanos=10_000_000_000L,drawStart=-1;private int poll;private final List<Long> samples=new ArrayList<>();
    private boolean joining;
    public FrameProbe(){MinecraftForge.EVENT_BUS.register(this);MinecraftForge.EVENT_BUS.register(new ClientQualityProbe());}
    @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END||job!=null||++poll%10!=0)return;
        try{var mc=Minecraft.getInstance();if(mc.getOverlay()==null&&mc.screen!=null&&!Files.exists(Path.of("client-ready.json"))){JsonObject ready=new JsonObject();ready.addProperty("epoch_ms",System.currentTimeMillis());ready.addProperty("java",System.getProperty("java.version"));ready.addProperty("heap_max_bytes",Runtime.getRuntime().maxMemory());Files.writeString(Path.of("client-ready.json"),JSON.toJson(ready));}if(Files.deleteIfExists(Path.of("frame-exit.request"))){mc.stop();return;}
            if(mc.level==null&&mc.getConnection()==null&&mc.getOverlay()==null&&Files.deleteIfExists(Path.of("frame-direct-connect.request"))){
                var screen=new net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen(new net.minecraft.client.gui.screens.TitleScreen());mc.setScreen(screen);
                if(screen.getServers().size()==0)throw new IllegalStateException("No isolated QA server");var server=screen.getServers().get(0);if(!server.ip.matches("127\\.0\\.0\\.1:[0-9]+"))throw new IllegalArgumentException("Loopback QA only");joining=false;net.minecraft.client.gui.screens.ConnectScreen.startConnecting(screen,mc,net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(server.ip),server,false);return;
            }
            if(mc.level==null&&mc.getConnection()==null&&mc.getOverlay()==null){
                if(Files.deleteIfExists(Path.of("frame-join.request"))){mc.setScreen(new net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen(new net.minecraft.client.gui.screens.TitleScreen()));joining=true;return;}
                if(joining&&mc.screen instanceof net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen screen&&screen.getServers().size()>0){var server=screen.getServers().get(0);if(server.ping>=0&&server.forgeData!=null){if(!server.ip.matches("127\\.0\\.0\\.1:[0-9]+"))throw new IllegalArgumentException("Loopback QA only");joining=false;net.minecraft.client.gui.screens.ConnectScreen.startConnecting(screen,mc,net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(server.ip),server,false);return;}}
            }
            if(mc.level!=null&&Files.deleteIfExists(Path.of("frame-dismiss-onboarding.request"))){
                boolean pressed=false;String before=mc.screen==null?"none":mc.screen.getClass().getName();
                if(mc.screen!=null)for(var child:mc.screen.children())if(child instanceof net.minecraft.client.gui.components.AbstractWidget button&&button.getMessage().getString().equals("Later")){pressed=button.mouseClicked(button.getX()+button.getWidth()/2.0,button.getY()+button.getHeight()/2.0,0);break;}
                JsonObject result=new JsonObject();result.addProperty("before",before);result.addProperty("pressed_later",pressed);result.addProperty("screen_after",mc.screen==null?"none":mc.screen.getClass().getName());Files.writeString(Path.of("frame-onboarding-result.json"),JSON.toJson(result));
            }
            if(mc.level!=null&&Files.deleteIfExists(Path.of("frame-screen-query.request"))){JsonObject result=new JsonObject();result.addProperty("screen",mc.screen==null?"none":mc.screen.getClass().getName());Files.writeString(Path.of("frame-screen-result.json"),JSON.toJson(result));}
            if(mc.level!=null&&Files.deleteIfExists(Path.of("frame-camera-release.request"))){mc.mouseHandler.releaseMouse();mc.options.hideGui=true;mc.getToasts().clear();}
            if(mc.level!=null&&Files.deleteIfExists(Path.of("frame-capture.request"))){try(var pixels=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(Path.of("frame-capture.png"));}}
        }catch(Exception failure){throw new RuntimeException(failure);}
        Path request=Path.of("frame-probe.request.json");if(!Files.exists(request))return;
        try{var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;job=JsonParser.parseString(Files.readString(request)).getAsJsonObject();Files.delete(request);mc.mouseHandler.releaseMouse();float yaw=job.has("yaw")?job.get("yaw").getAsFloat():180,pitch=job.has("pitch")?job.get("pitch").getAsFloat():12;mc.player.setYRot(yaw);mc.player.yRotO=yaw;mc.player.setXRot(pitch);mc.player.xRotO=pitch;mc.options.framerateLimit().set(260);mc.options.renderDistance().set(job.has("render_distance")?job.get("render_distance").getAsInt():6);mc.options.enableVsync().set(false);mc.getWindow().updateVsync(false);mc.options.pauseOnLostFocus=false;mc.options.hideGui=true;mc.getToasts().clear();samples.clear();warmupNanos=(long)((job.has("warmup_seconds")?job.get("warmup_seconds").getAsDouble():2)*1e9);measureNanos=(long)((job.has("measure_seconds")?job.get("measure_seconds").getAsDouble():10)*1e9);RenderProbeCounters.submissions=0;RenderProbeCounters.enabled=true;drawStart=-1;start=System.nanoTime();last=0;}catch(Exception e2){throw new RuntimeException(e2);}}
    @SubscribeEvent public void frame(RenderLevelStageEvent e){if(job==null||e.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;long now=System.nanoTime();if(now-start<warmupNanos)return;if(drawStart<0)drawStart=RenderProbeCounters.submissions;if(last!=0)samples.add(now-last);last=now;if(now-start<warmupNanos+measureNanos)return;RenderProbeCounters.enabled=false;
        try{var mc=Minecraft.getInstance();long[] sorted=samples.stream().mapToLong(Long::longValue).sorted().toArray();double mean=samples.stream().mapToLong(Long::longValue).average().orElseThrow()/1e6;int worst=Math.max(1,(int)Math.ceil(sorted.length*.01));double slowest=0;for(int i=sorted.length-worst;i<sorted.length;i++)slowest+=sorted[i]/1e6;job.addProperty("one_percent_low_fps",1000/(slowest/worst));job.addProperty("frame_p99_ms",sorted[Math.min(sorted.length-1,(int)(sorted.length*.99))]/1e6);job.addProperty("dynamic_submissions_per_frame",(RenderProbeCounters.submissions-drawStart)/(double)Math.max(1,samples.size()));job.addProperty("screen",mc.screen==null?"none":mc.screen.getClass().getName());job.addProperty("frame_samples",samples.size());job.addProperty("mean_frame_ms",mean);job.addProperty("mean_fps",1000/mean);job.addProperty("frame_p50_ms",sorted[sorted.length/2]/1e6);job.addProperty("frame_p95_ms",sorted[(int)(sorted.length*.95)]/1e6);job.addProperty("camera_yaw",mc.player.getYRot());job.addProperty("camera_pitch",mc.player.getXRot());job.addProperty("width",mc.getWindow().getWidth());job.addProperty("height",mc.getWindow().getHeight());int count=0,visible=0;String expected=job.get("entity").getAsString();var camera=mc.gameRenderer.getMainCamera().getPosition();for(var entity:mc.level.entitiesForRendering())if(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString().equals(expected)){count++;if(mc.getEntityRenderDispatcher().shouldRender(entity,e.getFrustum(),camera.x,camera.y,camera.z))visible++;}job.addProperty("client_tracked_population",count);job.addProperty("vanilla_visible_population",visible);job.addProperty("heap_used_bytes",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());Path folder=Path.of("frame-probe-results");Files.createDirectories(folder);String id=job.get("id").getAsString();List<String> csv=new ArrayList<>();csv.add("sample,frame_ms");for(int i=0;i<samples.size();i++)csv.add(i+","+samples.get(i)/1e6);Files.write(folder.resolve(id+".csv"),csv);Files.writeString(folder.resolve(id+".json"),JSON.toJson(job));Files.writeString(Path.of("frame-probe-result.json"),JSON.toJson(job));System.out.println("FRAME_PROBE_PASS "+id+" fps="+job.get("mean_fps"));job=null;samples.clear();}catch(Exception failure){throw new RuntimeException(failure);}}
}
