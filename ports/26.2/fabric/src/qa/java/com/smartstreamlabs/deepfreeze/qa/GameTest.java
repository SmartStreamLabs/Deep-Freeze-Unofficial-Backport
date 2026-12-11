package com.smartstreamlabs.deepfreeze.qa;
/** Private bridge for the unchanged pre-26 regression assertions. Never included in release JARs. */
import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) public @interface GameTest { String template() default "empty"; String batch() default "default"; int timeoutTicks() default 100; int setupTicks() default 0; boolean required() default true; }
