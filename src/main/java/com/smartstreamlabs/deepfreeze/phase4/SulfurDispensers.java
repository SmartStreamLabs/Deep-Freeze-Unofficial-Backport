package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.core.*;
import net.minecraft.core.dispenser.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.*;

/** Rebuild the small equipment dispatch map only when registry tags reload. */
public final class SulfurDispensers {
    private record Entry(DispenseItemBehavior original,DispenseItemBehavior wrapper){}
    private static final Map<Item,Entry> installed=new IdentityHashMap<>();
    @SuppressWarnings("unchecked") private static Map<Item,DispenseItemBehavior> behaviors(){return (Map<Item,DispenseItemBehavior>)net.minecraftforge.fml.util.ObfuscationReflectionHelper.getPrivateValue(DispenserBlock.class,null,"f_52661_");}
    @SubscribeEvent public static void tags(TagsUpdatedEvent event){
        if(event.getUpdateCause()!=TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD)return;
        Map<Item,DispenseItemBehavior> behaviors=behaviors();
        for(var iterator=installed.entrySet().iterator();iterator.hasNext();){var e=iterator.next();if(!e.getKey().builtInRegistryHolder().is(SulfurCube.SWALLOWABLE)){if(behaviors.get(e.getKey())==e.getValue().wrapper())DispenserBlock.registerBehavior(e.getKey(),e.getValue().original());iterator.remove();}}
        for(Item item:ForgeRegistries.ITEMS.getValues())if(item.builtInRegistryHolder().is(SulfurCube.SWALLOWABLE)&&!installed.containsKey(item)){
            DispenseItemBehavior original=behaviors.get(item);DispenseItemBehavior wrapper=(source,stack)->{
                Direction facing=source.getBlockState().getValue(DispenserBlock.FACING);BlockPos target=source.getPos().relative(facing);
                for(SulfurCube cube:source.getLevel().getEntitiesOfClass(SulfurCube.class,new AABB(target)))if(cube.absorb(stack)){stack.shrink(1);source.getLevel().levelEvent(1000,source.getPos(),0);source.getLevel().levelEvent(2000,source.getPos(),facing.get3DDataValue());return stack;}
                return original.dispense(source,stack);
            };DispenserBlock.registerBehavior(item,wrapper);installed.put(item,new Entry(original,wrapper));
        }
    }
    public static void bucket(){DispenserBlock.registerBehavior(Phase4Content.SULFUR_BUCKET.get(),new DefaultDispenseItemBehavior(){
        @Override protected ItemStack execute(BlockSource source,ItemStack stack){BlockPos target=source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));var bucket=(SulfurBucketItem)stack.getItem();if(bucket.emptyContents(null,source.getLevel(),target,null,stack)){bucket.checkExtraContent(null,source.getLevel(),stack,target);return new ItemStack(Items.BUCKET);}return super.execute(source,stack);}
    });}
    public static void ignition(){
        DispenseItemBehavior original=behaviors().get(Items.FLINT_AND_STEEL);
        DispenserBlock.registerBehavior(Items.FLINT_AND_STEEL,(source,stack)->{
            Direction facing=source.getBlockState().getValue(DispenserBlock.FACING);BlockPos target=source.getPos().relative(facing);
            for(SulfurCube cube:source.getLevel().getEntitiesOfClass(SulfurCube.class,new AABB(target),SulfurCube::canExplode))if(cube.prime(false)){
                if(stack.hurt(1,source.getLevel().random,null))stack.setCount(0);
                source.getLevel().playSound(null,target,net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE,net.minecraft.sounds.SoundSource.BLOCKS,1,source.getLevel().random.nextFloat()*.4F+.8F);
                source.getLevel().levelEvent(2000,source.getPos(),facing.get3DDataValue());return stack;
            }
            return original.dispense(source,stack);
        });
    }
    private SulfurDispensers(){}
}
