package com.smartstreamlabs.deepfreeze.probe;

import com.google.gson.JsonObject;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.commands.Commands;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/** Isolated QA instrumentation; never shipped in the release mod. */
public final class ServerMeasurements {
 private static final AtomicLong IN=new AtomicLong(),OUT=new AtomicLong();
 private static final ArrayList<Double> TIMES=new ArrayList<>();
 private static long begin,tickStart,gameStart,inStart,outStart;private static boolean active;
 public ServerMeasurements(){MinecraftForge.EVENT_BUS.addListener(this::commands);MinecraftForge.EVENT_BUS.addListener(this::tick);MinecraftForge.EVENT_BUS.addListener(this::login);}
 private void login(PlayerEvent.PlayerLoggedInEvent event){
  if(!(event.getEntity() instanceof ServerPlayer player))return;
  Channel channel=ObfuscationReflectionHelper.getPrivateValue(Connection.class,player.connection.connection,"f_129468_");
  if(channel!=null)channel.eventLoop().execute(()->{if(channel.pipeline().get("df_qa_bytes")==null)channel.pipeline().addFirst("df_qa_bytes",new ChannelDuplexHandler(){
   @Override public void channelRead(ChannelHandlerContext context,Object message)throws Exception{if(message instanceof ByteBuf bytes)IN.addAndGet(bytes.readableBytes());super.channelRead(context,message);}
   @Override public void write(ChannelHandlerContext context,Object message,ChannelPromise promise)throws Exception{if(message instanceof ByteBuf bytes)OUT.addAndGet(bytes.readableBytes());super.write(context,message,promise);}
  });});
 }
 private void tick(TickEvent.ServerTickEvent event){
  if(!active)return;if(event.phase==TickEvent.Phase.START)tickStart=System.nanoTime();else if(tickStart>=begin&&TIMES.size()<200000)TIMES.add((System.nanoTime()-tickStart)/1e6);
 }
 private void commands(RegisterCommandsEvent event){event.getDispatcher().register(Commands.literal("df_measure").requires(s->s.hasPermission(4))
  .then(Commands.literal("start").executes(c->{TIMES.clear();begin=System.nanoTime();gameStart=c.getSource().getLevel().getGameTime();inStart=IN.get();outStart=OUT.get();active=true;c.getSource().sendSuccess(()->Component.literal("MEASURE started"),false);return 1;}))
  .then(Commands.literal("finish").executes(c->{active=false;double seconds=(System.nanoTime()-begin)/1e9;long ticks=c.getSource().getLevel().getGameTime()-gameStart;var sorted=TIMES.stream().sorted().toList();JsonObject result=new JsonObject();result.addProperty("wall_seconds",seconds);result.addProperty("game_ticks",ticks);result.addProperty("actual_tps",ticks/seconds);result.addProperty("observed_tick_bodies",sorted.size());result.addProperty("tick_body_ms_mean",TIMES.stream().mapToDouble(Double::doubleValue).average().orElse(0));result.addProperty("tick_body_ms_p95",sorted.isEmpty()?0:sorted.get(Math.min(sorted.size()-1,(int)Math.ceil(sorted.size()*.95)-1)));result.addProperty("tick_body_ms_max",sorted.isEmpty()?0:sorted.get(sorted.size()-1));result.addProperty("socket_in_bytes",IN.get()-inStart);result.addProperty("socket_out_bytes",OUT.get()-outStart);result.addProperty("heap_used_bytes",Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());result.addProperty("heap_committed_bytes",Runtime.getRuntime().totalMemory());c.getSource().sendSuccess(()->Component.literal("MEASURE "+result),false);return 1;}))
 );}
}
