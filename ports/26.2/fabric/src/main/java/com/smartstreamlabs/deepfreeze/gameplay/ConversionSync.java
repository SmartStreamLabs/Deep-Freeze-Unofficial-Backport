package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
/** Transition-only native 1.21 payloads; same state/recipient semantics as 1.20.1. */
public final class ConversionSync {
 private static boolean registered;
 public record State(int id,boolean converting) implements CustomPacketPayload {
  public static final Type<State> TYPE=new Type<>(Identifier.fromNamespaceAndPath(GameplayContent.MOD,"conversion"));
  public static final StreamCodec<FriendlyByteBuf,State> CODEC=StreamCodec.of((b,m)->{b.writeVarInt(m.id);b.writeBoolean(m.converting);},b->new State(b.readVarInt(),b.readBoolean()));
  public Type<State> type(){return TYPE;}
 }
 public record Crack(net.minecraft.core.BlockPos pos,int state) implements CustomPacketPayload {
  public static final Type<Crack> TYPE=new Type<>(Identifier.fromNamespaceAndPath(GameplayContent.MOD,"crack"));
  public static final StreamCodec<FriendlyByteBuf,Crack> CODEC=StreamCodec.of((b,m)->{b.writeBlockPos(m.pos);b.writeVarInt(m.state);},b->new Crack(b.readBlockPos(),b.readVarInt()));
  public Type<Crack> type(){return TYPE;}
 }
 public record Palette(int id,boolean active,boolean ambient,int[] colors) implements CustomPacketPayload {
  public static final Type<Palette> TYPE=new Type<>(Identifier.fromNamespaceAndPath(GameplayContent.MOD,"palette"));
  public static final StreamCodec<FriendlyByteBuf,Palette> CODEC=StreamCodec.of((b,m)->{b.writeVarInt(m.id);b.writeBoolean(m.active);b.writeBoolean(m.ambient);b.writeVarIntArray(m.colors);},b->new Palette(b.readVarInt(),b.readBoolean(),b.readBoolean(),b.readVarIntArray(256)));
  public Type<Palette> type(){return TYPE;}
 }
 public static void register(){
  net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(State.TYPE,State.CODEC);
  net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(Crack.TYPE,Crack.CODEC);
  net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(Palette.TYPE,Palette.CODEC);
  registered=true;
 }
 public static void crack(net.minecraft.server.level.ServerLevel level,net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state){if(registered)net.fabricmc.fabric.api.networking.v1.PlayerLookup.around(level,net.minecraft.world.phys.Vec3.atCenterOf(pos),64).forEach(p->net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p,new Crack(pos,net.minecraft.world.level.block.Block.getId(state))));}
 public static void send(Entity entity,boolean converting){if(registered)net.fabricmc.fabric.api.networking.v1.PlayerLookup.tracking(entity).forEach(p->net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p,new State(entity.getId(),converting)));}
 public static void palette(Entity entity,Palette p){if(registered)sendTrackingAndSelf(entity,p);}
 public static void paletteTo(ServerPlayer player,Palette p){if(registered)net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,p);}
 public static void sendTo(ServerPlayer player,Entity entity,boolean converting){if(registered)net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,new State(entity.getId(),converting));}
 private static void sendTrackingAndSelf(Entity entity,Palette payload){for(var player:net.fabricmc.fabric.api.networking.v1.PlayerLookup.tracking(entity))net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,payload);if(entity instanceof ServerPlayer player)net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,payload);}
 private ConversionSync(){}
}
