package com.smartstreamlabs.deepfreeze.registry;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
/** Keeps the existing deferred-value declarations. APIs that require a Holder
 * receive the actual canonical registry reference, never a wrapper map key. */
public final class RegistryObject<T> implements Supplier<T> {
 private final Holder<?> registered;
 private Holder<T> canonical;
 private RegistryObject(Holder<?> holder){registered=holder;}
 public static <T> RegistryObject<T> wrap(Holder<?> holder){return new RegistryObject<>(holder);}
 public static <T> RegistryObject<T> wrap(RegistryObject<T> object){return object;}
 @SuppressWarnings("unchecked") public T get(){return (T)registered.value();}
 public ResourceLocation getId(){return registered.unwrapKey().orElseThrow().location();}
 public boolean isPresent(){return registered.isBound();}
 @SuppressWarnings("unchecked") public Holder<T> holder(){
  if(canonical==null){var key=registered.unwrapKey().orElseThrow();Registry<T> registry=(Registry<T>)BuiltInRegistries.REGISTRY.get(key.registry());canonical=registry.getHolder(getId()).orElseThrow();}
  return canonical;
 }
}
