package com.smartstreamlabs.deepfreeze.qa;
final class FakePlayerFactory {
 static FakePlayer getMinecraft(net.minecraft.server.level.ServerLevel level){return new FakePlayer(level);}
}
