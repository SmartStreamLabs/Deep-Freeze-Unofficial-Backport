package com.smartstreamlabs.deepfreeze.common;

import java.util.List;

/** Loader-independent identity catalog. Never derive saved IDs from translated names. */
public final class DecorativeBlocks {
    public static final String MOD_ID = "deepfreeze_backport";
    public enum Material { PACKED_ICE, SNOW, CALCITE }
    public enum Shape { CUBE, SLAB, STAIRS, WALL, PILLAR }
    public record Definition(String id, Material material, Shape shape, String base) {}

    public static final List<Definition> ALL = List.of(
        d("packed_ice_bricks", Material.PACKED_ICE, Shape.CUBE, "packed_ice_bricks"),
        d("packed_ice_brick_slab", Material.PACKED_ICE, Shape.SLAB, "packed_ice_bricks"),
        d("packed_ice_brick_stairs", Material.PACKED_ICE, Shape.STAIRS, "packed_ice_bricks"),
        d("packed_ice_brick_wall", Material.PACKED_ICE, Shape.WALL, "packed_ice_bricks"),
        d("chiseled_packed_ice", Material.PACKED_ICE, Shape.CUBE, "chiseled_packed_ice"),
        d("snow_bricks", Material.SNOW, Shape.CUBE, "snow_bricks"),
        d("snow_brick_slab", Material.SNOW, Shape.SLAB, "snow_bricks"),
        d("snow_brick_stairs", Material.SNOW, Shape.STAIRS, "snow_bricks"),
        d("snow_brick_wall", Material.SNOW, Shape.WALL, "snow_bricks"),
        d("calcite_pillar", Material.CALCITE, Shape.PILLAR, "calcite"),
        d("calcite_slab", Material.CALCITE, Shape.SLAB, "calcite"),
        d("calcite_stairs", Material.CALCITE, Shape.STAIRS, "calcite"),
        d("calcite_wall", Material.CALCITE, Shape.WALL, "calcite"),
        d("polished_calcite", Material.CALCITE, Shape.CUBE, "polished_calcite"),
        d("polished_calcite_slab", Material.CALCITE, Shape.SLAB, "polished_calcite"),
        d("polished_calcite_stairs", Material.CALCITE, Shape.STAIRS, "polished_calcite"),
        d("polished_calcite_wall", Material.CALCITE, Shape.WALL, "polished_calcite"),
        d("polished_calcite_bricks", Material.CALCITE, Shape.CUBE, "polished_calcite_bricks"),
        d("polished_calcite_brick_slab", Material.CALCITE, Shape.SLAB, "polished_calcite_bricks"),
        d("polished_calcite_brick_stairs", Material.CALCITE, Shape.STAIRS, "polished_calcite_bricks"),
        d("polished_calcite_brick_wall", Material.CALCITE, Shape.WALL, "polished_calcite_bricks")
    );

    private static Definition d(String id, Material material, Shape shape, String base) {
        return new Definition(id, material, shape, base);
    }
    private DecorativeBlocks() {}
}
