package com.smartstreamlabs.deepfreeze.qa;
/** Local test actor using the real native game mode, inventory and block actions. */
public final class FakePlayer extends net.minecraft.server.level.ServerPlayer {
 FakePlayer(net.minecraft.server.level.ServerLevel level){super(level.getServer(),level,new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"port-regression"),net.minecraft.server.level.ClientInformation.createDefault());connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),this,net.minecraft.server.network.CommonListenerCookie.createInitial(getGameProfile(),false));}
}
