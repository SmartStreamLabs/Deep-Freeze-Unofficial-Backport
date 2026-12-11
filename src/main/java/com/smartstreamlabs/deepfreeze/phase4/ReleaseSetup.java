package com.smartstreamlabs.deepfreeze.phase4;
import com.smartstreamlabs.deepfreeze.gameplay.GameplayContent;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
/** One-time changes to the four existing ice sound sets and mimic mapping. */
public final class ReleaseSetup {
    public static void run(){
        var field=ObfuscationReflectionHelper.findField(BlockBehaviour.class,"f_60446_");
        try{for(var entry:java.util.Map.of(Blocks.ICE,"ice",Blocks.BLUE_ICE,"blue_ice",Blocks.FROSTED_ICE,"frosted_ice").entrySet())field.set(entry.getKey(),Phase4Content.blockSounds(entry.getValue()));field.set(Blocks.PACKED_ICE,GameplayContent.sounds("packed_ice"));}
        catch(IllegalAccessException e){throw new IllegalStateException("Cannot adapt native ice sound sets",e);}
        try{var sounds=ObfuscationReflectionHelper.findField(Parrot.class,"f_29358_");@SuppressWarnings("unchecked") java.util.Map<net.minecraft.world.entity.EntityType<?>,net.minecraft.sounds.SoundEvent> map=(java.util.Map<net.minecraft.world.entity.EntityType<?>,net.minecraft.sounds.SoundEvent>)sounds.get(null);map.put(GameplayContent.FROSTBITE.get(),Phase4Content.sound("entity.parrot.imitate.frostbite"));}
        catch(IllegalAccessException e){throw new IllegalStateException("Cannot register original Frostbite parrot imitation",e);}
        SulfurDispensers.bucket();
        SulfurDispensers.ignition();
    }
    private ReleaseSetup(){}
}
