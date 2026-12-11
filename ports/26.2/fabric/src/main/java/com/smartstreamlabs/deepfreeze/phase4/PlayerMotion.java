package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.WeakHashMap;

/** The newer Entity known-speed field is needed for player contact impulses.
 * Sample once at the native base-tick boundary, independent of packet velocity.
 * Server thread only; no entity search, persistent data or network traffic.
 */
public final class PlayerMotion {
    private record Sample(Vec3 position,Vec3 speed){}
    private static final WeakHashMap<Player,Sample> samples=new WeakHashMap<>();
    public static void install(){net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server->samples.clear());}
    public static void sample(Player player){Vec3 now=player.position();Sample previous=samples.get(player);samples.put(player,new Sample(now,previous==null?Vec3.ZERO:now.subtract(previous.position())));}
    public static Vec3 speed(Player player){Sample value=samples.get(player);return value==null?Vec3.ZERO:value.speed();}
    public static void logout(Player player){samples.remove(player);}
    
    private PlayerMotion(){}
}
