package com.smartstreamlabs.deepfreeze.gameplay;

import net.minecraft.world.entity.monster.zombie.Zombie;
import com.smartstreamlabs.deepfreeze.compat.PortReflection;
import java.lang.reflect.Method;

/** Use the installed game's conversion attribute initialization, once per conversion.
 * Cached reflection avoids changing the accessibility of vanilla methods globally. */
public final class ConversionAttributes {
    private static final Method INITIALIZE=PortReflection.findMethod(Zombie.class,"handleAttributes",float.class,net.minecraft.world.entity.EntitySpawnReason.class);
    public static void initialize(Zombie zombie){try{INITIALIZE.invoke(zombie,((net.minecraft.server.level.ServerLevel)zombie.level()).getCurrentDifficultyAt(zombie.blockPosition()).getSpecialMultiplier(),net.minecraft.world.entity.EntitySpawnReason.CONVERSION);}catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot initialize converted zombie attributes",e);}}
    private ConversionAttributes(){}
}
