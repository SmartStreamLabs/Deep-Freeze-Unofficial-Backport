package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

/** Transition-only packets for vanilla zombies, which lack a cold conversion data slot. */
public final class ConversionSync {
    private static SimpleChannel channel;
    public record State(int id,boolean converting){}
    public record Crack(net.minecraft.core.BlockPos pos,int state){}
    public record Palette(int id,boolean active,boolean ambient,int[] colors){}
    public static void register(){channel=NetworkRegistry.newSimpleChannel(new net.minecraft.resources.ResourceLocation(GameplayContent.MOD,"conversion"),()->"3","3"::equals,"3"::equals);channel.messageBuilder(State.class,0,NetworkDirection.PLAY_TO_CLIENT).encoder((m,b)->{b.writeVarInt(m.id);b.writeBoolean(m.converting);}).decoder(b->new State(b.readVarInt(),b.readBoolean())).consumerMainThread((m,c)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.smartstreamlabs.deepfreeze.client.ClientGameplay.conversion(m.id,m.converting));c.get().setPacketHandled(true);}).add();
        channel.messageBuilder(Crack.class,1,NetworkDirection.PLAY_TO_CLIENT).encoder((m,b)->{b.writeBlockPos(m.pos);b.writeVarInt(m.state);}).decoder(b->new Crack(b.readBlockPos(),b.readVarInt())).consumerMainThread((m,c)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.smartstreamlabs.deepfreeze.client.ClientGameplay.crack(m.pos,m.state));c.get().setPacketHandled(true);}).add();
        channel.messageBuilder(Palette.class,2,NetworkDirection.PLAY_TO_CLIENT).encoder((m,b)->{b.writeVarInt(m.id);b.writeBoolean(m.active);b.writeBoolean(m.ambient);b.writeVarIntArray(m.colors);}).decoder(b->new Palette(b.readVarInt(),b.readBoolean(),b.readBoolean(),b.readVarIntArray(256))).consumerMainThread((m,c)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.smartstreamlabs.deepfreeze.client.ClientGameplay.palette(m));c.get().setPacketHandled(true);}).add();
    }
    public static void crack(net.minecraft.server.level.ServerLevel level,net.minecraft.core.BlockPos pos,net.minecraft.world.level.block.state.BlockState state){if(channel!=null)channel.send(PacketDistributor.NEAR.with(()->new PacketDistributor.TargetPoint(pos.getX(),pos.getY(),pos.getZ(),64,level.dimension())),new Crack(pos,net.minecraft.world.level.block.Block.getId(state)));}
    public static void send(Entity entity,boolean converting){if(channel!=null)channel.send(PacketDistributor.TRACKING_ENTITY.with(()->entity),new State(entity.getId(),converting));}
    public static void palette(Entity entity,Palette p){if(channel!=null)channel.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->entity),p);}
    public static void paletteTo(ServerPlayer player,Palette p){if(channel!=null)channel.send(PacketDistributor.PLAYER.with(()->player),p);}
    public static void sendTo(ServerPlayer player,Entity entity,boolean converting){if(channel!=null)channel.send(PacketDistributor.PLAYER.with(()->player),new State(entity.getId(),converting));}
    private ConversionSync(){}
}
