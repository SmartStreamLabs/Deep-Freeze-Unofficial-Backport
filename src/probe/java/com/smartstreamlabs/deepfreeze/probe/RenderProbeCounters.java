package com.smartstreamlabs.deepfreeze.probe;
/** QA only: counts dynamic RenderType submissions, not all GPU/terrain draws. */
public final class RenderProbeCounters {
 public static boolean enabled;
 public static long submissions;
 public static void submitted(){if(enabled)submissions++;}
 private RenderProbeCounters(){}
}
