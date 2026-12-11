package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.LevelAccessor;
import com.smartstreamlabs.deepfreeze.phase4.PlaylistHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(JukeboxSongPlayer.class)
public abstract class JukeboxSongPlayerMixin {
 @Inject(method="spawnMusicParticles",at=@At("HEAD"),cancellable=true)
 private static void deepfreeze$height(LevelAccessor level,BlockPos pos,CallbackInfo ci){if(PlaylistHooks.particles(level,pos))ci.cancel();}
}
