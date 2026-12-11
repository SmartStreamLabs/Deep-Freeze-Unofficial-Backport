package com.smartstreamlabs.deepfreeze.compat;
import com.google.gson.*;
import java.lang.reflect.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import net.fabricmc.loader.api.FabricLoader;
/** Original one-time cached reflection, with verified intermediary-name mapping.
 * No mappings are searched during a frame, tick or biome lookup. */
public final class PortReflection {
 private static final JsonObject NAMES=names();
 private static JsonObject names(){try(var in=PortReflection.class.getResourceAsStream("/deepfreeze-fabric-runtime-names.json")){return JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject();}catch(IOException e){throw new ExceptionInInitializerError(e);}}
 public static Class<?> findClass(String name,boolean initialize,ClassLoader loader)throws ClassNotFoundException{var entry=NAMES.getAsJsonObject(name);return Class.forName(entry==null?name:FabricLoader.getInstance().getMappingResolver().mapClassName("intermediary",entry.get("owner").getAsString()),initialize,loader);}
 private static String member(Class<?> type,String name,String kind){var mappings=FabricLoader.getInstance().getMappingResolver();String owner=mappings.unmapClassName("intermediary",type.getName());for(var value:NAMES.entrySet()){var row=value.getValue().getAsJsonObject();if(!row.get("owner").getAsString().equals(owner))continue;var member=row.getAsJsonObject(kind).getAsJsonObject(name);if(member==null)break;return kind.equals("fields")?mappings.mapFieldName("intermediary",owner,member.get("name").getAsString(),member.get("descriptor").getAsString()):mappings.mapMethodName("intermediary",owner,member.get("name").getAsString(),member.get("descriptor").getAsString());}throw new IllegalStateException("Missing verified Fabric member mapping: "+type.getName()+"."+name);}
 public static Field findField(Class<?> type,String name){try{Field field;try{field=type.getDeclaredField(name);}catch(NoSuchFieldException absent){field=type.getDeclaredField(member(type,name,"fields"));}field.setAccessible(true);return field;}catch(ReflectiveOperationException e){throw new IllegalStateException("Deep Freeze field "+type.getName()+"."+name,e);}}
 public static Method findMethod(Class<?> type,String name,Class<?>... parameters){try{Method method;try{method=type.getDeclaredMethod(name,parameters);}catch(NoSuchMethodException absent){method=type.getDeclaredMethod(member(type,name,"methods"),parameters);}method.setAccessible(true);return method;}catch(ReflectiveOperationException e){throw new IllegalStateException("Deep Freeze method "+type.getName()+"."+name,e);}}
 @SuppressWarnings("unchecked") public static <T>T getPrivateValue(Class<?> type,Object instance,String name){try{return (T)findField(type,name).get(instance);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
 private PortReflection(){}
}
