package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import com.smartstreamlabs.deepfreeze.phase4.IceInteractions;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(VibrationSystem.class)
public interface VibrationSystemMixin {
 @ModifyReturnValue(method="getGameEventFrequency",at=@At("RETURN"))
 private static int deepfreeze$bounce(int original,Holder<GameEvent> event){int value=IceInteractions.bounceFrequency(event);return value<0?original:value;}
}
