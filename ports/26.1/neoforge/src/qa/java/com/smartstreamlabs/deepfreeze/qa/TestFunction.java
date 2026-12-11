package com.smartstreamlabs.deepfreeze.qa;
/** Private bridge for the unchanged pre-26 regression assertions. Never included in release JARs. */
import java.util.function.Consumer; import net.minecraft.gametest.framework.GameTestHelper; public record TestFunction(String batchName,String testName,String structureName,int maxTicks,int setupTicks,boolean required,Consumer<GameTestHelper> function) {}
