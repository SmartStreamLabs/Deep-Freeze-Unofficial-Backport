package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.entity.monster.zombie.Zombie;
import com.smartstreamlabs.deepfreeze.gameplay.GameplayEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Zombie.class)
public abstract class ZombieMixin {
 @Inject(method="tick",at=@At("TAIL")) private void deepfreeze$cold(CallbackInfo ci){GameplayEvents.tickCold((Zombie)(Object)this);}
}
