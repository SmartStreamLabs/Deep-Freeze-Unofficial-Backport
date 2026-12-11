package com.smartstreamlabs.deepfreeze.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the verified Deep Freeze location effect to the existing native cube.
 * Native AI, physics, dimensions, equipment, rendering and dispensers stay native.
 * Work runs on block-position/equipment changes, never as a separate tick scan.
 */
@Mixin(SulfurCube.class)
public abstract class NativeSulfurCubeMixin extends AbstractCubeMob {
    @Unique private static final TagKey<Item> DEEPFREEZE_COLD = TagKey.create(
            Registries.ITEM, Identifier.withDefaultNamespace("sulfur_cube_archetype/cold"));
    protected NativeSulfurCubeMixin(EntityType<? extends AbstractCubeMob> type, Level level) { super(type, level); }

    // 26.4 queries fluid contact on the first tick too; 26.2's Entity method
    // suppresses lava contact while firstTick is true. Keep this cube-scoped.
    @Override public boolean isInLava() {
        return getFluidHeight(net.minecraft.tags.FluidTags.LAVA)>0;
    }

    @Inject(method="<init>", at=@At("TAIL"))
    private void deepfreeze$nativeResistance(EntityType<? extends SulfurCube> type, Level level, CallbackInfo callback) {
        // NeoForge's verified Attributes patch changes the vanilla -2..1 range
        // to 0..1. Keep all other entities untouched, reusing our cached adapter.
        var attribute=(net.minecraft.world.entity.ai.attributes.RangedAttribute)
                net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE.value();
        if (attribute.getMinValue()>-2)
            com.smartstreamlabs.deepfreeze.phase4.CubeKnockbackAttribute.install(getAttributes());
    }

    @Unique private double deepfreeze$lavaEntryHeight;
    @Inject(method="travelInFluid",at=@At("HEAD"))
    private void deepfreeze$fluidEntry(net.minecraft.world.phys.Vec3 v,CallbackInfo callback) {
        deepfreeze$lavaEntryHeight=getFluidHeight(net.minecraft.tags.FluidTags.LAVA);
    }
    @org.spongepowered.asm.mixin.injection.Group(name="deepfreeze_lava_height",min=1,max=1)
    @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method="travelInFluid",require=0,
            at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/monster/cubemob/SulfurCube;getFluidHeight(Lnet/minecraft/tags/TagKey;)D"))
    private double deepfreeze$stableLavaBuoyancy(double height) {
        // 26.2 refreshes lava contact during travel. Final-release buoyancy
        // uses the entry immersion, also used by the existing 26.1 adapter.
        return !isInWater()&&isInLava()?deepfreeze$lavaEntryHeight:height;
    }

    @org.spongepowered.asm.mixin.injection.Group(name="deepfreeze_lava_height",min=1,max=1)
    @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method="travelInFluid",require=0,
            at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/monster/cubemob/SulfurCube;getFluidHeight(Lnet/neoforged/neoforge/fluids/FluidType;)D"))
    private double deepfreeze$stableNeoLavaBuoyancy(double height) {
        return !isInWater()&&isInLava()?deepfreeze$lavaEntryHeight:height;
    }

    @Inject(method="loadFromBucketTag", at=@At("TAIL"))
    private void deepfreeze$legacyBucket(CompoundTag tag, CallbackInfo callback) {
        // Only the old backport wrote this body key and capitalized Age.
        if (!tag.contains("absorbed_block") && !tag.contains("Age")) return;
        var cube=(SulfurCube)(Object)this;
        if (tag.contains("Age")) { setAge(tag.getIntOr("Age",0)); cube.setSize(isBaby()?1:2,false); }
        if (tag.contains("age_locked")) setAgeLocked(tag.getBooleanOr("age_locked",false));
        if (tag.getBooleanOr("PersistenceRequired",false)) setPersistenceRequired();
        if (tag.contains("absorbed_block")) com.smartstreamlabs.deepfreeze.registry.NativeSaveAccess.decodeItem(
                registryAccess(),com.smartstreamlabs.deepfreeze.registry.SaveFormats.item(tag.getCompoundOrEmpty("absorbed_block")))
                .filter(stack->!stack.isEmpty()).ifPresent(stack->cube.setItemSlot(EquipmentSlot.BODY,stack.copyWithCount(1)));
    }

    @ModifyReturnValue(method="matchingArchetypes", at=@At("RETURN"))
    private List<SulfurCubeArchetype> deepfreeze$coldSelection(List<SulfurCubeArchetype> original, ItemStack stack) {
        // Final 26.4 removes only blue ice from the earlier Fast Sliding group.
        // Keep other mods' tag additions and archetypes intact.
        if (!stack.is(Items.BLUE_ICE)) return original;
        var registry = registryAccess().lookupOrThrow(Registries.SULFUR_CUBE_ARCHETYPE);
        var previous = Identifier.withDefaultNamespace("fast_sliding");
        return original.stream().filter(a -> registry.getResourceKey(a)
                .map(key -> !key.identifier().equals(previous)).orElse(true)).toList();
    }

    @Override protected void onChangedBlock(ServerLevel level, BlockPos pos) {
        super.onChangedBlock(level, pos);
        deepfreeze$freezeDisk();
    }
    @Inject(method="collectEquipmentChanges", at=@At("RETURN"))
    private void deepfreeze$equipped(CallbackInfoReturnable<Map<EquipmentSlot,ItemStack>> result) {
        if (result.getReturnValue() != null) deepfreeze$freezeDisk();
    }
    @Unique private void deepfreeze$freezeDisk() {
        if (!getItemBySlot(EquipmentSlot.BODY).is(DEEPFREEZE_COLD) || !onGround() || isPassenger()
                || !(level() instanceof ServerLevel level) || !level.getGameRules().get(GameRules.MOB_GRIEFING)) return;
        BlockPos center=blockPosition().below();
        var ice=Blocks.FROSTED_ICE.defaultBlockState();
        for (BlockPos p:BlockPos.betweenClosed(center.offset(-3,0,-3),center.offset(3,0,3))) {
            double dx=p.getX()+.5-getX(), dz=p.getZ()+.5-getZ();
            if (dx*dx+dz*dz>=9 || !level.hasChunkAt(p) || !level.getBlockState(p.above()).isAir()
                    || !level.getBlockState(p).is(Blocks.WATER) || !level.getFluidState(p).isSource()
                    || !level.isUnobstructed(ice,p,CollisionContext.empty())) continue;
            if (level.setBlockAndUpdate(p,ice)) level.gameEvent(this,GameEvent.BLOCK_PLACE,p);
        }
    }
}
