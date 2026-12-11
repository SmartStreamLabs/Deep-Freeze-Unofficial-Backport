package com.smartstreamlabs.deepfreeze.gameplay;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** Calls inserted at two existing vanilla operations, with no scheduler or world scan. */
public final class FrozenHooks {
    public static void setFrozenTicks(LivingEntity entity,int proposed){
        if(entity.hasEffect(GameplayContent.FREEZING.holder())){
            if(entity.isOnFire()){entity.setTicksFrozen(Math.max(0,entity.getTicksFrozen()-2));return;}
            if(entity.canFreeze()&&!entity.isInPowderSnow)return;
        }
        entity.setTicksFrozen(proposed);
    }
    public static boolean cullIceFace(BlockState state,BlockState neighbor){return GameplayContent.BRITTLE_ICE.isPresent()&&neighbor.is(GameplayContent.BRITTLE_ICE.get())&&(state.is(Blocks.ICE)||state.is(Blocks.FROSTED_ICE));}
    public static boolean canConvertInPowderSnow(LivingEntity entity){if(!entity.isInPowderSnow)return false;for(var slot:net.minecraft.world.entity.EquipmentSlot.values())if(slot.getType()==net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR&&entity.getItemBySlot(slot).is(net.minecraft.tags.ItemTags.FREEZE_IMMUNE_WEARABLES))return false;return true;}
    private FrozenHooks(){}
}
