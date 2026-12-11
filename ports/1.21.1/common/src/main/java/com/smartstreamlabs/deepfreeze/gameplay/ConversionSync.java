package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Transition-only native 1.21 payloads; same state/recipient semantics as 1.20.1. */
public final class ConversionSync {
 private static boolean registered;
 public record State(int id,boolean converting) implements CustomPacketPayload {
  public static final Type<State> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(GameplayContent.MOD,"conversion"));
  public static final StreamCodec<FriendlyByteBuf,State> CODEC=StreamCodec.of((b,m)->{b.writeVarInt(m.id);b.writeBoolean(m.converting);},b->new State(b.readVarInt(),b.readBoolean()));
  public Type<State> type(){return TYPE;}
 }
 public record Crack(net.minecraft.core.BlockPos pos,int state) implements CustomPacketPayload {
  public static final Type<Crack> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(GameplayContent.MOD,"crack"));
  public static final StreamCodec<FriendlyByteBuf,Crack> CODEC=StreamCodec.of((b,m)->{b.writeBlockPos(m.pos);b.writeVarInt(m.state);},b->new Crack(b.readBlockPos(),b.readVarInt()));
  public Type<Crack> type(){return TYPE;}
 }
 public record Palette(int id,boolean active,boolean ambient,int[] colors) implements CustomPacketPayload {
  public static final Type<Palette> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(GameplayContent.MOD,"palette"));
  public static final StreamCodec<FriendlyByteBuf,Palette> CODEC=StreamCodec.of((b,m)->{b.writeVarInt(m.id);b.writeBoolean(m.active);b.writeBoolean(m.ambient);b.writeVarIntArray(m.colors);},b->new Palette(b.readVarInt(),b.readBoolean(),b.readBoolean(),b.readVarIntArray(256)));
  public Type<Palette> type(){return TYPE;}
 }
 public static void register(RegisterPayloadHandlersEvent event){
  var registrar=event.registrar("4");
  registrar.playToClient(State.TYPE,State.CODEC,(m,c)->c.enqueueWork(()->com.smartstreamlabs.deepfreeze.client.ClientGameplay.conversion(m.id,m.converting)));
  registrar.playToClient(Crack.TYPE,Crack.CODEC,(m,c)->c.enqueueWork(()->com.smartstreamlabs.deepfreeze.client.ClientGameplay.crack(m.pos,m.state)));
  registrar.playToClient(Palette.TYPE,Palette.CODEC,(m,c)->c.enqueueWork(()->com.smartstreamlabs.deepfreeze.client.ClientGameplay.palette(m)));
  registered=true;
 }
 public static void crack(net.minecraft.server.level.ServerLevel level,net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state){if(registered)PacketDistributor.sendToPlayersNear(level,null,pos.getX(),pos.getY(),pos.getZ(),64,new Crack(pos,net.minecraft.world.level.block.Block.getId(state)));}
 public static void send(Entity entity,boolean converting){if(registered)PacketDistributor.sendToPlayersTrackingEntity(entity,new State(entity.getId(),converting));}
 public static void palette(Entity entity,Palette p){if(registered)PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity,p);}
 public static void paletteTo(ServerPlayer player,Palette p){if(registered)PacketDistributor.sendToPlayer(player,p);}
 public static void sendTo(ServerPlayer player,Entity entity,boolean converting){if(registered)PacketDistributor.sendToPlayer(player,new State(entity.getId(),converting));}
 private ConversionSync(){}
}
