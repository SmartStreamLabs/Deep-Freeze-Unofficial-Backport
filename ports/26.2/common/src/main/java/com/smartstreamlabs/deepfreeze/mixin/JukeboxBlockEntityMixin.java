package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import com.smartstreamlabs.deepfreeze.phase4.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(JukeboxBlockEntity.class)
public abstract class JukeboxBlockEntityMixin {
 @Inject(method="tick",at=@At("TAIL"))
 private static void deepfreeze$advance(Level level,BlockPos pos,BlockState state,JukeboxBlockEntity box,CallbackInfo ci){PlaylistHooks.afterTick(level,pos,state,box);}
 @Inject(method="popOutTheItem",at=@At("HEAD"),cancellable=true)
 private void deepfreeze$eject(CallbackInfo ci){if(PlaylistHooks.pop((JukeboxBlockEntity)(Object)this))ci.cancel();}
 @Inject(method="saveAdditional",at=@At("TAIL"))
 private void deepfreeze$save(net.minecraft.world.level.storage.ValueOutput output,CallbackInfo ci){var tag=new CompoundTag();PlaylistHooks.save((JukeboxBlockEntity)(Object)this,tag);com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.write(output,tag);}
 @Inject(method="loadAdditional",at=@At("TAIL"))
 private void deepfreeze$load(net.minecraft.world.level.storage.ValueInput input,CallbackInfo ci){PlaylistHooks.load((JukeboxBlockEntity)(Object)this,com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.read(input));}
 @Redirect(method="notifyItemChangedInJukebox",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V"))
 private void deepfreeze$events(Level level,Holder<GameEvent> event,BlockPos pos,GameEvent.Context context){IceInteractions.changedRecord(level,event,pos,context);}
}
