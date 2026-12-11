package com.smartstreamlabs.deepfreeze.mixin;
import com.smartstreamlabs.deepfreeze.forge.IncompatibleMods;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(net.minecraft.server.Main.class)
public abstract class ServerMainMixin {
 @Inject(method="main",at=@At("HEAD"),cancellable=true,remap=false)
 private static void deepfreeze$preflight(String[] args,CallbackInfo ci){if(IncompatibleMods.server())ci.cancel();}
}
