package com.smartstreamlabs.deepfreeze.worldgen;
/** Vanilla's pre-mod registry validator deliberately builds a vanilla-only
 * lookup. It must not acquire unresolved mod biome/material references. This
 * scope is active only during that factory, never during actual world loading. */
public final class BootstrapScope {
 private static final ThreadLocal<Integer> DEPTH=new ThreadLocal<>();
 public static boolean vanillaOnly(){return DEPTH.get()!=null;}
 public static void enter(){Integer value=DEPTH.get();DEPTH.set(value==null?1:value+1);}
 public static void exit(){int value=DEPTH.get();if(value==1)DEPTH.remove();else DEPTH.set(value-1);}
 private BootstrapScope(){}
}
