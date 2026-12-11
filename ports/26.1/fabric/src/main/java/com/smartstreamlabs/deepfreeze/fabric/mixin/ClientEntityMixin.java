package com.smartstreamlabs.deepfreeze.fabric.mixin;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ClientLevel.class)
public abstract class ClientEntityMixin {
 @Inject(method="tickNonPassenger",at=@At("TAIL")) private void deepfreeze$particles(Entity entity,CallbackInfo ci){com.smartstreamlabs.deepfreeze.client.ClientGameplay.Visuals.frostParticles(entity);}
 @Inject(method="tickPassenger",at=@At("TAIL")) private void deepfreeze$passenger(Entity vehicle,Entity passenger,CallbackInfo ci){com.smartstreamlabs.deepfreeze.client.ClientGameplay.Visuals.frostParticles(passenger);}
}
