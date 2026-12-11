package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.WeakHashMap;

/** The newer Entity known-speed field is needed for player contact impulses.
 * Sample once at the native base-tick boundary, independent of packet velocity.
 * Server thread only; no entity search, persistent data or network traffic.
 */
public final class PlayerMotion {
    private record Sample(Vec3 position,Vec3 speed){}
    private static final WeakHashMap<Player,Sample> samples=new WeakHashMap<>();
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase==TickEvent.Phase.START&&!e.player.level().isClientSide)sample(e.player);}
    public static void sample(Player player){Vec3 now=player.position();Sample previous=samples.get(player);samples.put(player,new Sample(now,previous==null?Vec3.ZERO:now.subtract(previous.position())));}
    public static Vec3 speed(Player player){Sample value=samples.get(player);return value==null?Vec3.ZERO:value.speed();}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){samples.remove(e.getEntity());}
    @SubscribeEvent public static void stop(ServerStoppedEvent e){samples.clear();}
    private PlayerMotion(){}
}
