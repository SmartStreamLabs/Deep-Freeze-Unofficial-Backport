package com.smartstreamlabs.deepfreeze.worldgen;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/** Prepare the existing climate index once. No world access, lookup allocations,
 * per-tick work or change to climate coordinates/registry keys. */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid=IceWorldgen.MOD)
public final class IceClimateParity {
    @net.minecraftforge.eventbus.api.SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void load(net.minecraftforge.event.level.LevelEvent.Load event){
        if(event.getLevel() instanceof net.minecraft.server.level.ServerLevel level && level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD) && level.getChunkSource().getGenerator().getBiomeSource() instanceof MultiNoiseBiomeSource source)prepare(source);
    }
    public static void prepare(MultiNoiseBiomeSource source) {
        try {
            var parameters=(Climate.ParameterList<?>)ObfuscationReflectionHelper.findMethod(MultiNoiseBiomeSource.class,"m_274409_").invoke(source);
            boolean ice=parameters.values().stream().anyMatch(pair -> pair.getSecond() instanceof net.minecraft.core.Holder<?> holder && holder.unwrapKey().map(key -> key.location().equals(IceWorldgen.BIOME.location())).orElse(false));
            if(!ice)return;
            Object tree=ObfuscationReflectionHelper.findField(Climate.ParameterList.class,"f_186847_").get(parameters);
            ClassLoader loader=Climate.class.getClassLoader();
            Class<?> treeClass=Class.forName("net.minecraft.world.level.biome.Climate$RTree",false,loader);
            Class<?> nodeClass=Class.forName("net.minecraft.world.level.biome.Climate$RTree$Node",false,loader);
            Class<?> subtreeClass=Class.forName("net.minecraft.world.level.biome.Climate$RTree$SubTree",false,loader);
            Field root=ObfuscationReflectionHelper.findField(treeClass,"f_186910_");
            Field space=ObfuscationReflectionHelper.findField(nodeClass,"f_186956_");
            Field children=ObfuscationReflectionHelper.findField(subtreeClass,"f_186965_");
            Field marker=Climate.Parameter.class.getField("deepfreeze$halfOpen");
            Object first=root.get(tree);
            if(marker.getBoolean(((Climate.Parameter[])space.get(first))[0]))return;
            var pending=new ArrayDeque<Object>();pending.add(first);
            while(!pending.isEmpty()){
                Object node=pending.removeLast();
                for(Climate.Parameter axis:(Climate.Parameter[])space.get(node))marker.setBoolean(axis,true);
                if(subtreeClass.isInstance(node))for(Object child:(Object[])children.get(node))pending.add(child);
            }
            prepareFlatIndex(tree);
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Cannot prepare verified Ice Caves climate distances",failure);}
    }
    /** ModernFix keeps its optimized search; translate its private copied upper
     * bounds once instead of disabling it or adding hooks to every lookup.
     * Its flat layout stores seven consecutive min/max pairs per node. */
    private static void prepareFlatIndex(Object tree)throws ReflectiveOperationException{
        final Field field;
        try{field=tree.getClass().getDeclaredField("mfix$flatTree");}catch(NoSuchFieldException absent){return;}
        field.setAccessible(true);Object flat=field.get(tree);if(flat==null)return;
        Field data=flat.getClass().getDeclaredField("bounds");data.setAccessible(true);long[] bounds=(long[])data.get(flat);
        if(bounds.length%14!=0)throw new IllegalStateException("Unsupported ModernFix climate index layout");
        for(int i=1;i<bounds.length;i+=2)bounds[i]--;
        com.mojang.logging.LogUtils.getLogger().info("Deep Freeze: prepared native climate distances in ModernFix flat search ({} nodes)",bounds.length/14);
    }
    private IceClimateParity(){}
}
