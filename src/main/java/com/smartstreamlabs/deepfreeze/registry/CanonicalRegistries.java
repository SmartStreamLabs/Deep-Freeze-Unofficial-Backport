package com.smartstreamlabs.deepfreeze.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.*;
import java.util.*;
import java.util.function.Supplier;

/** Fail closed on namespace conflicts; preserve Forge's saved numeric registry mappings. */
public final class CanonicalRegistries {
    private record Registration(ResourceLocation registry,ResourceLocation id,Object instance){}
    private static final List<Registration> REGISTERED=new ArrayList<>();
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();

    public static <T,I extends T> RegistryObject<I> register(DeferredRegister<T> register,String path,Supplier<? extends I> factory) {
        ResourceLocation id=new ResourceLocation("minecraft",path),registry=register.getRegistryKey().location();
        if(!NamespaceIds.verifiedAddition(registry,id)&&NamespaceIds.ENTRIES.stream().noneMatch(row->row.registry().equals(registry)&&row.newId().equals(id)))throw new IllegalArgumentException("Unverified official registry ID: "+registry+" / "+id);
        return register.register(path,()->{
            IForgeRegistry<T> target=net.minecraftforge.registries.RegistryManager.ACTIVE.getRegistry(register.getRegistryKey());
            if(target!=null&&target.containsKey(id))throw conflict(registry,id);
            // Game events use the vanilla registry rather than a Forge wrapper.
            if(target==null){var vanilla=net.minecraft.core.registries.BuiltInRegistries.REGISTRY.get(registry);if(vanilla!=null&&vanilla.containsKey(id))throw conflict(registry,id);}
            I value=factory.get();REGISTERED.add(new Registration(registry,id,value));return value;
        });
    }
    public static void install(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST,CanonicalRegistries::aliases);
        bus.addListener((FMLCommonSetupEvent event)->event.enqueueWork(CanonicalRegistries::verify));
        MinecraftForge.EVENT_BUS.addListener(CanonicalRegistries::missing);
        MinecraftForge.EVENT_BUS.addListener(CanonicalRegistries::dataConflicts);
    }
    private static IllegalStateException conflict(ResourceLocation registry,ResourceLocation id){return new IllegalStateException("Deep Freeze registry conflict: "+registry+" already contains "+id+" from vanilla or another mod. No override is permitted; remove the conflicting backport.");}
    private static void aliases(RegisterEvent event) {
        IForgeRegistry<?> registry=event.getForgeRegistry();
        if(!(registry instanceof ForgeRegistry<?> forge))return;
        for(var row:NamespaceIds.ENTRIES)if(row.registry().equals(event.getRegistryKey().location())) {
            // Forge also exposes empty bootstrap registries for datapack content.
            // Their holders are migrated during codec lookup, never at this event.
            if(REGISTERED.stream().noneMatch(entry->entry.registry().equals(row.registry())&&entry.id().equals(row.newId())))continue;
            if(registry.containsKey(row.oldId()))throw conflict(row.registry(),row.oldId());
            if(!registry.containsKey(row.newId()))throw new IllegalStateException("Canonical migration target was not registered: "+row.newId());
            forge.addAlias(row.oldId(),row.newId());
        }
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static void missing(MissingMappingsEvent event) {
        // event.getRegistry() is Forge's incomplete staging registry. Targets
        // must come from the already registered ACTIVE pool, as Forge requires.
        IForgeRegistry registry=RegistryManager.ACTIVE.getRegistry(event.getKey().location());int count=0;
        if(registry==null)return;
        for(Object value:event.getAllMappings(registry.getRegistryKey())) {
            MissingMappingsEvent.Mapping mapping=(MissingMappingsEvent.Mapping)value;
            ResourceLocation target=NamespaceIds.canonical(event.getKey().location(),mapping.getKey());
            if(target.equals(mapping.getKey()))continue;
            if(!registry.containsKey(target)){mapping.fail();throw new IllegalStateException("Missing canonical migration target "+target);}
            mapping.remap(registry.getValue(target));count++;
        }
        if(count>0)LOG.info("DEEPFREEZE_NAMESPACE_MIGRATION remapped {} entries in {}",count,event.getKey().location());
    }
    private static void verify() {
        for(var row:REGISTERED) {
            IForgeRegistry<?> forge=RegistryManager.ACTIVE.getRegistry(row.registry());
            Object value=forge!=null?forge.getValue(row.id()):net.minecraft.core.registries.BuiltInRegistries.REGISTRY.get(row.registry()).get(row.id());
            if(value!=row.instance())throw conflict(row.registry(),row.id());
        }
        for(var row:NamespaceIds.ENTRIES){var registry=RegistryManager.ACTIVE.getRegistry(row.registry());if(registry!=null&&registry.getKeys().contains(row.oldId())&&REGISTERED.stream().anyMatch(entry->entry.registry().equals(row.registry())&&entry.id().equals(row.newId())))throw conflict(row.registry(),row.oldId());}
        LOG.info("DEEPFREEZE_CANONICAL_REGISTRIES verified {} original minecraft: static entries; no overrides",REGISTERED.size());
    }
    private static void dataConflicts(net.minecraftforge.event.server.ServerAboutToStartEvent event){
        Map<String,String> folders=Map.of("minecraft:worldgen/biome","worldgen/biome","minecraft:damage_type","damage_type","minecraft:worldgen/configured_feature","worldgen/configured_feature","minecraft:worldgen/placed_feature","worldgen/placed_feature","minecraft:recipe","recipes","minecraft:loot_table","loot_tables","minecraft:advancement","advancements");
        for(var row:NamespaceIds.ENTRIES){
            String folder=folders.get(row.registry().toString());if(folder==null)continue;
            var file=new ResourceLocation("minecraft",folder+"/"+row.newId().getPath()+".json");
            var stack=event.getServer().getResourceManager().getResourceStack(file);
            String ownPack=net.minecraftforge.fml.loading.FMLEnvironment.production?net.minecraftforge.fml.ModList.get().getModFileById("deepfreeze_backport").getFile().getFilePath().getFileName().toString():"main";
            if(stack.size()!=1||!stack.get(0).sourcePackId().equals(ownPack))throw new IllegalStateException("Deep Freeze data registry conflict for "+file+": "+stack.stream().map(net.minecraft.server.packs.resources.Resource::sourcePackId).toList()+". Refusing silent overrides; remove the conflicting pack/mod.");
        }
    }
    private CanonicalRegistries(){}
}
