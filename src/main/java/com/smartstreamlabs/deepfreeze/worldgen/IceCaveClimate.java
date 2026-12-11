package com.smartstreamlabs.deepfreeze.worldgen;

import net.minecraft.world.level.biome.Climate;

/** Final 26.4 climate cell, verified against the running reference's preset.
 * This is a specification adapter only; it does not replace a biome source,
 * register an unfinished biome, or alter existing chunks. */
public final class IceCaveClimate {
    public static Climate.ParameterPoint referencePoint() {
        return Climate.parameters(
            Climate.Parameter.span(-1.0F,-0.8F),
            Climate.Parameter.span(-1.0F,0.7F),
            Climate.Parameter.span(-1.05F,-0.19F),
            Climate.Parameter.span(-1.0F,1.0F),
            Climate.Parameter.span(0.2F,0.9F),
            Climate.Parameter.span(0.5F,1.1F),0.0F);
    }
    private IceCaveClimate() {}
}
