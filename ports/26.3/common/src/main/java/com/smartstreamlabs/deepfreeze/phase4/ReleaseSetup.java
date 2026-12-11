package com.smartstreamlabs.deepfreeze.phase4;
import com.smartstreamlabs.deepfreeze.gameplay.GameplayContent;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.smartstreamlabs.deepfreeze.compat.PortReflection;
/** One-time changes to the four existing ice sound sets and mimic mapping. */
public final class ReleaseSetup {
    public static void run(){
        var field=PortReflection.findField(BlockBehaviour.class,"soundType");
        try{for(var entry:java.util.Map.of(Blocks.ICE,"ice",Blocks.BLUE_ICE,"blue_ice",Blocks.FROSTED_ICE,"frosted_ice").entrySet())field.set(entry.getKey(),Phase4Content.blockSounds(entry.getValue()));field.set(Blocks.PACKED_ICE,GameplayContent.sounds("packed_ice"));}
        catch(IllegalAccessException e){throw new IllegalStateException("Cannot adapt native ice sound sets",e);}
        try{var sounds=PortReflection.findField(Parrot.class,"MOB_SOUND_MAP");@SuppressWarnings("unchecked") java.util.Map<net.minecraft.world.entity.EntityType<?>,net.minecraft.sounds.SoundEvent> map=(java.util.Map<net.minecraft.world.entity.EntityType<?>,net.minecraft.sounds.SoundEvent>)sounds.get(null);map.put(GameplayContent.FROSTBITE.get(),Phase4Content.sound("entity.parrot.imitate.frostbite"));}
        catch(IllegalAccessException e){throw new IllegalStateException("Cannot register original Frostbite parrot imitation",e);}
        // Native 26.2 owns sulfur bucket/block/shears/ignition dispenser behavior.

    }
    private ReleaseSetup(){}
}
