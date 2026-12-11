package com.smartstreamlabs.deepfreeze.phase4;

import net.minecraft.core.*;
import net.minecraft.core.dispenser.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.*;

/** Rebuild the small equipment dispatch map only when registry tags reload. */
public final class SulfurDispensers {
    private record Entry(DispenseItemBehavior original,DispenseItemBehavior wrapper){}
    private static final java.lang.invoke.MethodHandle DEFAULT_METHOD=defaultMethod();
    private static java.lang.invoke.MethodHandle defaultMethod(){try{return java.lang.invoke.MethodHandles.lookup().unreflect(com.smartstreamlabs.deepfreeze.compat.PortReflection.findMethod(DispenserBlock.class,"getDefaultDispenseMethod",ItemStack.class));}catch(IllegalAccessException failure){throw new ExceptionInInitializerError(failure);}}
    private static DispenseItemBehavior nativeDefault(ItemStack stack){try{return (DispenseItemBehavior)DEFAULT_METHOD.invokeExact(stack);}catch(Throwable failure){throw new IllegalStateException("Cannot resolve native dispenser fallback",failure);}}
    private static final Map<Item,Entry> installed=new IdentityHashMap<>();
    @SuppressWarnings("unchecked") private static Map<Item,DispenseItemBehavior> behaviors(){return (Map<Item,DispenseItemBehavior>)com.smartstreamlabs.deepfreeze.compat.PortReflection.getPrivateValue(DispenserBlock.class,null,"DISPENSER_REGISTRY");}
    @SubscribeEvent public static void tags(TagsUpdatedEvent event){
        if(event.getUpdateCause()!=TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD)return;
        Map<Item,DispenseItemBehavior> behaviors=behaviors();
        for(var iterator=installed.entrySet().iterator();iterator.hasNext();){var e=iterator.next();if(!e.getKey().builtInRegistryHolder().is(SulfurCube.SWALLOWABLE)){if(behaviors.get(e.getKey())==e.getValue().wrapper()){if(e.getValue().original()==null)behaviors.remove(e.getKey());else DispenserBlock.registerBehavior(e.getKey(),e.getValue().original());}iterator.remove();}}
        for(Item item:net.minecraft.core.registries.BuiltInRegistries.ITEM)if(item.builtInRegistryHolder().is(SulfurCube.SWALLOWABLE)&&!installed.containsKey(item)){
            DispenseItemBehavior original=behaviors.get(item);DispenseItemBehavior wrapper=(source,stack)->{
                Direction facing=source.state().getValue(DispenserBlock.FACING);BlockPos target=source.pos().relative(facing);
                for(SulfurCube cube:source.level().getEntitiesOfClass(SulfurCube.class,new AABB(target)))if(cube.absorb(stack)){stack.shrink(1);source.level().levelEvent(1000,source.pos(),0);source.level().levelEvent(2000,source.pos(),facing.get3DDataValue());return stack;}
                return (original==null?nativeDefault(stack):original).dispense(source,stack);
            };DispenserBlock.registerBehavior(item,wrapper);installed.put(item,new Entry(original,wrapper));
        }
    }
    public static void bucket(){DispenserBlock.registerBehavior(Phase4Content.SULFUR_BUCKET.get(),new DefaultDispenseItemBehavior(){
        @Override protected ItemStack execute(BlockSource source,ItemStack stack){BlockPos target=source.pos().relative(source.state().getValue(DispenserBlock.FACING));var bucket=(SulfurBucketItem)stack.getItem();if(bucket.emptyContents(null,source.level(),target,null,stack)){bucket.checkExtraContent(null,source.level(),stack,target);return new ItemStack(Items.BUCKET);}return super.execute(source,stack);}
    });}
    public static void ignition(){
        DispenseItemBehavior original=behaviors().get(Items.FLINT_AND_STEEL);
        DispenserBlock.registerBehavior(Items.FLINT_AND_STEEL,(source,stack)->{
            Direction facing=source.state().getValue(DispenserBlock.FACING);BlockPos target=source.pos().relative(facing);
            for(SulfurCube cube:source.level().getEntitiesOfClass(SulfurCube.class,new AABB(target),SulfurCube::canExplode))if(cube.prime(false)){
                stack.hurtAndBreak(1,source.level(),(net.minecraft.server.level.ServerPlayer)null,item->{});
                source.level().playSound(null,target,net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE,net.minecraft.sounds.SoundSource.BLOCKS,1,source.level().getRandom().nextFloat()*.4F+.8F);
                source.level().levelEvent(2000,source.pos(),facing.get3DDataValue());return stack;
            }
            return (original==null?nativeDefault(stack):original).dispense(source,stack);
        });
    }
    private SulfurDispensers(){}
}
