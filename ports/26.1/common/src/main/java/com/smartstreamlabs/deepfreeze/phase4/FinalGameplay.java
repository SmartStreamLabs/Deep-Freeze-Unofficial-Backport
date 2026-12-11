package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Small final-release rules applied only at existing vanilla operation sites. */
public final class FinalGameplay {
    public static boolean mushroomSupport(BlockState state,LevelReader level,BlockPos pos){
        return Block.canSupportCenter(level,pos.below(),Direction.UP);
    }
    public static boolean mushroomSpread(BlockState state,LevelReader level,BlockPos pos){
        if(!level.isEmptyBlock(pos))return false;
        if(level.getBlockState(pos.below()).is(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT))return true;
        return level.getRawBrightness(pos,0)<13&&mushroomSupport(state,level,pos);
    }
    public static void potProjectile(net.minecraft.world.level.Level level,BlockState state,net.minecraft.world.phys.BlockHitResult hit,net.minecraft.world.entity.projectile.Projectile projectile){
        BlockPos pos=hit.getBlockPos();
        if(level.isClientSide()||!projectile.getType().builtInRegistryHolder().is(IMPACT)||!projectile.mayInteract((net.minecraft.server.level.ServerLevel)level,pos))return;
        var owner=projectile.getOwner();
        if(owner instanceof net.minecraft.world.entity.player.Player player&&!player.getAbilities().mayBuild)return;
        if(owner==null&&level.getServer().getDefaultGameType()==net.minecraft.world.level.GameType.ADVENTURE)return;
        level.setBlock(pos,state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.CRACKED,true),260);
        level.destroyBlock(pos,true,projectile);
    }
    private static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> IMPACT=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft","impact_projectiles"));
    private FinalGameplay(){}
}
