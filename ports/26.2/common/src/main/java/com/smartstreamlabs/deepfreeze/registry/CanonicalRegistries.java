package com.smartstreamlabs.deepfreeze.registry;

import com.smartstreamlabs.deepfreeze.registry.RegistryObject;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.*;
import java.util.*;
import java.util.function.Supplier;

/** Fail closed on namespace conflicts; preserve Forge's saved numeric registry mappings. */
public final class CanonicalRegistries {
    private record Registration(Identifier registry,Identifier id,Object instance){}
    private static final List<Registration> REGISTERED=new ArrayList<>();
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();

    public static <T> RegistryObject<T> nativeEntry(net.minecraft.core.Holder<?> holder){
        var key=holder.unwrapKey().orElseThrow();REGISTERED.add(new Registration(key.registry(),key.identifier(),holder.value()));return RegistryObject.wrap(holder);
    }
    public static <T,I extends T> RegistryObject<I> register(DeferredRegister<T> register,String path,Supplier<? extends I> factory) {
        Identifier id=Identifier.fromNamespaceAndPath("minecraft",path),registry=register.getRegistryKey().identifier();
        if(!NamespaceIds.verifiedAddition(registry,id)&&NamespaceIds.ENTRIES.stream().noneMatch(row->row.registry().equals(registry)&&row.newId().equals(id)))throw new IllegalArgumentException("Unverified official registry ID: "+registry+" / "+id);
        var nativeValue=NativeContent262.find(registry,id);
        if(nativeValue!=null){REGISTERED.add(new Registration(registry,id,nativeValue.value()));return RegistryObject.wrap(nativeValue);}
        return RegistryObject.wrap(register.register(path,()->{
            var target=net.minecraft.core.registries.BuiltInRegistries.REGISTRY.getValue(registry);
            if(target!=null&&target.containsKey(id))throw conflict(registry,id);
            I value=RegistryProperties.create(id,factory);REGISTERED.add(new Registration(registry,id,value));return value;
        }));
    }

    public static void install(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST,CanonicalRegistries::aliases);
        bus.addListener((FMLCommonSetupEvent event)->event.enqueueWork(CanonicalRegistries::verify));
        NeoForge.EVENT_BUS.addListener(CanonicalRegistries::dataConflicts);
    }
    private static IllegalStateException conflict(Identifier registry,Identifier id){return new IllegalStateException("Deep Freeze registry conflict: "+registry+" already contains "+id+" from vanilla or another mod. No override is permitted; remove the conflicting backport.");}
    private static void aliases(RegisterEvent event) {
        var registry=event.getRegistry();
        for(var row:NamespaceIds.ENTRIES)if(row.registry().equals(event.getRegistryKey().identifier())) {
            if(REGISTERED.stream().noneMatch(entry->entry.registry().equals(row.registry())&&entry.id().equals(row.newId())))continue;
            if(registry.keySet().contains(row.oldId()))throw conflict(row.registry(),row.oldId());
            if(!registry.containsKey(row.newId()))throw new IllegalStateException("Canonical migration target was not registered: "+row.newId());
            registry.addAlias(row.oldId(),row.newId());
        }
        for(var row:NamespaceIds.REMOVALS)if(row.registry().equals(event.getRegistryKey().identifier())&&!registry.keySet().contains(row.oldId())&&registry.containsKey(row.newId()))registry.addAlias(row.oldId(),row.newId());
    }
    private static void verify() {
        for(var row:REGISTERED) {
            Object value=net.minecraft.core.registries.BuiltInRegistries.REGISTRY.getValue(row.registry()).getValue(row.id());
            if(value!=row.instance())throw conflict(row.registry(),row.id());
        }
        for(var row:NamespaceIds.ENTRIES){var registry=net.minecraft.core.registries.BuiltInRegistries.REGISTRY.getValue(row.registry());if(registry!=null&&registry.keySet().contains(row.oldId())&&REGISTERED.stream().anyMatch(entry->entry.registry().equals(row.registry())&&entry.id().equals(row.newId())))throw conflict(row.registry(),row.oldId());}
        LOG.info("DEEPFREEZE_CANONICAL_REGISTRIES verified {} original minecraft: static entries; no overrides",REGISTERED.size());
    }
    private static void dataConflicts(net.neoforged.neoforge.event.server.ServerAboutToStartEvent event){
        Map<String,String> folders=Map.of("minecraft:worldgen/biome","worldgen/biome","minecraft:damage_type","damage_type","minecraft:worldgen/configured_feature","worldgen/configured_feature","minecraft:worldgen/placed_feature","worldgen/placed_feature","minecraft:recipe","recipe","minecraft:loot_table","loot_table","minecraft:advancement","advancement");
        for(var row:NamespaceIds.ENTRIES){
            String folder=folders.get(row.registry().toString());if(folder==null)continue;
            var file=Identifier.fromNamespaceAndPath("minecraft",folder+"/"+row.newId().getPath()+".json");
            if(NativeContent262.nativeData(file))continue;
            var stack=event.getServer().getResourceManager().getResourceStack(file);
            String ownPack=net.neoforged.fml.loading.FMLEnvironment.isProduction()?net.neoforged.fml.ModList.get().getModFileById("deepfreeze_backport").getFile().getFilePath().getFileName().toString():"main";
            if(stack.size()!=1||!java.util.Set.of(ownPack,"mod/deepfreeze_backport","mod:deepfreeze_backport").contains(stack.get(0).sourcePackId()))throw new IllegalStateException("Deep Freeze data registry conflict for "+file+": "+stack.stream().map(net.minecraft.server.packs.resources.Resource::sourcePackId).toList()+". Refusing silent overrides; remove the conflicting pack/mod.");
        }
    }
    private CanonicalRegistries(){}
}
