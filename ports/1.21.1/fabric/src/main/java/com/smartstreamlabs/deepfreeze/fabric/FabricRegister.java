package com.smartstreamlabs.deepfreeze.fabric;

import com.smartstreamlabs.deepfreeze.registry.RegistryObject;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import java.util.*;
import java.util.function.Supplier;

/** Fabric registers during mod initialization, before the native registry freeze.
 * Retains the existing declaration order and canonical Holder references. */
public final class FabricRegister<T> {
    private final Registry<T> registry;
    private final String namespace;
    private final List<RegistryObject<T>> entries=new ArrayList<>();
    private FabricRegister(Registry<T> registry,String namespace){this.registry=registry;this.namespace=namespace;}
    public static <T> FabricRegister<T> create(Registry<T> registry,String namespace){return new FabricRegister<>(registry,namespace);}
    @SuppressWarnings("unchecked") public static <T> FabricRegister<T> create(ResourceKey<? extends Registry<T>> key,String namespace){return create((Registry<T>)BuiltInRegistries.REGISTRY.get(key.location()),namespace);}
    public ResourceKey<? extends Registry<T>> getRegistryKey(){return registry.key();}
    @SuppressWarnings({"unchecked","rawtypes"}) public <I extends T> RegistryObject<I> register(String path,Supplier<? extends I> factory){
        var id=ResourceLocation.fromNamespaceAndPath(namespace,path);
        if(registry.containsKey(id))throw new IllegalStateException("Deep Freeze registry conflict: "+registry.key().location()+" / "+id);
        RegistryObject<I> object=RegistryObject.wrap(Registry.registerForHolder(registry,id,factory.get()));
        entries.add((RegistryObject)object);return object;
    }
    public Collection<RegistryObject<T>> getEntries(){return Collections.unmodifiableList(entries);}
}
