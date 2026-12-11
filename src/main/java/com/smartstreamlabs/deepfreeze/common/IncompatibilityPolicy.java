package com.smartstreamlabs.deepfreeze.common;

/** Shared across loader adapters; use verified mod IDs, never file/display names. */
public final class IncompatibilityPolicy {
    public static final String VANILLA_BACKPORT_ID="vanillabackport";
    public static final String TITLE="Incompatible Mod Detected";
    public static final String MOD_NAME="Deep Freeze — Unofficial Backport";
    public static final String NOTIFICATION="Vanilla Backport is currently installed.";
    public static final String EXPLANATION="These mods cannot be used together due to conflicting Minecraft content and registry IDs.";
    public static final String INSTRUCTIONS="Please remove Vanilla Backport from your mods folder and restart Minecraft.";
    public static final String EXIT="Exit Minecraft";
    public static final String FOOTER="SmartStreamLabs";
    public static final String MESSAGE=String.join("\n\n",TITLE,MOD_NAME,NOTIFICATION,EXPLANATION,INSTRUCTIONS);
    private IncompatibilityPolicy(){}
}
