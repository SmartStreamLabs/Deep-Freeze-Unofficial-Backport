package com.smartstreamlabs.deepfreeze.qa;
/** Private bridge for the unchanged pre-26 regression assertions. Never included in release JARs. */
import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) public @interface GameTestHolder { String value(); }
