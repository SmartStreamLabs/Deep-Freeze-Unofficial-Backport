package com.smartstreamlabs.deepfreeze.qa;
/** Private bridge for the unchanged pre-26 regression assertions. Never included in release JARs. */
public final class GameTestAssertException extends net.minecraft.gametest.framework.GameTestAssertException { public GameTestAssertException(String message){super(net.minecraft.network.chat.Component.literal(message),0);} }
