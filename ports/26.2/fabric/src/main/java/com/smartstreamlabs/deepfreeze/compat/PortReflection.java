package com.smartstreamlabs.deepfreeze.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Cached callers retain the original one-time private access strategy. Minecraft
 * 26.1 uses official runtime names on both loaders, with no intermediary remapping. */
public final class PortReflection {
    public static Class<?> findClass(String name,boolean initialize,ClassLoader loader)throws ClassNotFoundException{return Class.forName(name,initialize,loader);}
    public static Field findField(Class<?> type,String name) {
        try {Field field=type.getDeclaredField(name);field.setAccessible(true);return field;}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Deep Freeze field "+type.getName()+"."+name,e);}
    }
    public static Method findMethod(Class<?> type,String name,Class<?>... parameters) {
        try {Method method=type.getDeclaredMethod(name,parameters);method.setAccessible(true);return method;}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Deep Freeze method "+type.getName()+"."+name,e);}
    }
    @SuppressWarnings("unchecked") public static <T> T getPrivateValue(Class<?> type,Object instance,String name) {
        try{return (T)findField(type,name).get(instance);}catch(IllegalAccessException e){throw new IllegalStateException(e);}
    }
    private PortReflection(){}
}
