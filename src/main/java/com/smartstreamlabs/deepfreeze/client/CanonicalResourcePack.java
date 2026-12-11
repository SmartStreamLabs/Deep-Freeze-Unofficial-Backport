package com.smartstreamlabs.deepfreeze.client;

import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import java.io.*;
import java.util.*;

/** Virtual entry-point aliases into the existing, integrity-checked private cache.
 * Pixel/model/audio bytes and cache format are unchanged. No vanilla path outside
 * the verified new content inventory can be shadowed by this pack. */
final class CanonicalResourcePack extends FilePackResources {
    private static final Map<ResourceLocation,ResourceLocation> ALIASES;
    static {
        Map<ResourceLocation,ResourceLocation> aliases=new LinkedHashMap<>();
        for(var row:NamespaceIds.ENTRIES) {
            String registry=row.registry().toString(),path=row.newId().getPath();
            if(registry.equals("minecraft:block"))alias(aliases,"blockstates/"+path+".json");
            if(registry.equals("minecraft:item"))alias(aliases,"models/item/"+path+".json");
            if(registry.equals("minecraft:particle_type"))alias(aliases,"particles/"+path+".json");
            if(registry.equals("minecraft:mob_effect"))alias(aliases,"textures/mob_effect/"+path+".png");
        }
        alias(aliases,"sounds.json");ALIASES=Map.copyOf(aliases);
    }
    private static void alias(Map<ResourceLocation,ResourceLocation> map,String path){map.put(new ResourceLocation("minecraft",path),new ResourceLocation("deepfreeze_backport",path));}
    CanonicalResourcePack(String id,File file){super(id,file,true);}
    @Override public IoSupplier<InputStream> getResource(PackType type,ResourceLocation id){
        return super.getResource(type,type==PackType.CLIENT_RESOURCES?ALIASES.getOrDefault(id,id):id);
    }
    @Override public Set<String> getNamespaces(PackType type){
        if(type!=PackType.CLIENT_RESOURCES)return super.getNamespaces(type);
        Set<String> namespaces=new HashSet<>(super.getNamespaces(type));namespaces.add("minecraft");return Set.copyOf(namespaces);
    }
    @Override public void listResources(PackType type,String namespace,String prefix,ResourceOutput output){
        super.listResources(type,namespace,prefix,output);
        if(type==PackType.CLIENT_RESOURCES&&namespace.equals("minecraft"))for(var id:ALIASES.keySet())if(id.getPath().startsWith(prefix)) {
            var value=getResource(type,id);if(value!=null)output.accept(id,value);
        }
    }
}
