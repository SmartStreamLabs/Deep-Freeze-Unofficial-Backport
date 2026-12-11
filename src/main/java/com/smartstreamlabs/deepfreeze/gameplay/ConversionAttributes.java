package com.smartstreamlabs.deepfreeze.gameplay;

import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import java.lang.reflect.Method;

/** Use the installed game's conversion attribute initialization, once per conversion.
 * Cached reflection avoids changing the accessibility of vanilla methods globally. */
public final class ConversionAttributes {
    private static final Method INITIALIZE=ObfuscationReflectionHelper.findMethod(Zombie.class,"m_34339_",float.class);
    public static void initialize(Zombie zombie){try{INITIALIZE.invoke(zombie,zombie.level().getCurrentDifficultyAt(zombie.blockPosition()).getSpecialMultiplier());}catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot initialize converted zombie attributes",e);}}
    private ConversionAttributes(){}
}
