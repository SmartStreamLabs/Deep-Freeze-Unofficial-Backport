package com.smartstreamlabs.deepfreeze.mixin;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.*;
@Mixin(Climate.Parameter.class)
public abstract class ClimateParameterMixin {
 @Shadow @Final private long min;
 @Shadow @Final private long max;
 @Unique public boolean deepfreeze$halfOpen;
 /** @author SmartStreamLabs @reason Retain the verified distance adapter without allocating callbacks on this hot path. */
 @Overwrite public long distance(long value){long above=value-max+(deepfreeze$halfOpen?1L:0L);return above>0?above:Math.max(min-value,0L);}
}
