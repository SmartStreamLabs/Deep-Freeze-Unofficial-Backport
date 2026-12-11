package com.smartstreamlabs.deepfreeze.forge;
import com.smartstreamlabs.deepfreeze.fabric.FabricRegister;

import com.smartstreamlabs.deepfreeze.registry.CanonicalRegistries;

import com.smartstreamlabs.deepfreeze.common.DecorativeBlocks;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import com.smartstreamlabs.deepfreeze.registry.RegistryObject;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ForgeBlocks {
    private static final FabricRegister<Block> BLOCKS = FabricRegister.create(net.minecraft.core.registries.BuiltInRegistries.BLOCK, "minecraft");
    public static final Map<String, RegistryObject<Block>> BLOCKS_BY_ID;
    static {
        Map<String, RegistryObject<Block>> entries = new LinkedHashMap<>();
        for (var definition : DecorativeBlocks.ALL) {
            entries.put(definition.id(), CanonicalRegistries.register(BLOCKS,definition.id(), () -> create(definition)));
        }
        BLOCKS_BY_ID = Collections.unmodifiableMap(entries);
    }

    private static BlockBehaviour.Properties properties(DecorativeBlocks.Material material) {
        return switch (material) {
            // Verified against 26.4: these bricks have 0.6 friction, not packed ice's 0.98.
            // Exact final packed-ice events are supplied by the private local resource loader.
            case PACKED_ICE -> com.smartstreamlabs.deepfreeze.registry.RegistryProperties.block().mapColor(MapColor.ICE)
                .instrument(NoteBlockInstrument.CHIME).strength(0.5F).friction(0.6F)
                .sound(com.smartstreamlabs.deepfreeze.gameplay.GameplayContent.sounds("packed_ice")).requiresCorrectToolForDrops();
            case SNOW -> com.smartstreamlabs.deepfreeze.registry.RegistryProperties.block().mapColor(MapColor.SNOW)
                .strength(0.6F).friction(0.6F).sound(SoundType.SNOW).requiresCorrectToolForDrops();
            case CALCITE -> com.smartstreamlabs.deepfreeze.registry.RegistryProperties.copyBlock(Blocks.CALCITE);
        };
    }

    private static Block create(DecorativeBlocks.Definition def) {
        var properties = properties(def.material());
        return switch (def.shape()) {
            case CUBE -> new Block(properties);
            case SLAB -> new SlabBlock(properties);
            case WALL -> def.material() == DecorativeBlocks.Material.SNOW ? new ForgeSnowWallBlock(properties) : new ForgeDecorativeWallBlock(properties);
            case PILLAR -> new RotatedPillarBlock(properties);
            case STAIRS -> new StairBlock(baseBlock(def.base()).defaultBlockState(), properties);
        };
    }

    private static Block baseBlock(String id) { return id.equals("calcite") ? Blocks.CALCITE : net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft",id)); }
    public static void register() {  }
    private ForgeBlocks() {}
}
