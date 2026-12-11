package com.smartstreamlabs.deepfreeze.client;

import com.smartstreamlabs.deepfreeze.registry.NamespaceIds;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import java.io.*;
import java.util.*;

/** Virtual entry-point aliases into the existing, integrity-checked private cache.
 * Pixel/model/audio bytes and cache format are unchanged. No vanilla path outside
 * the verified new content inventory can be shadowed by this pack. */
final class CanonicalResourcePack extends FilePackResources {
    private static final Identifier FLURRY_MODEL=Identifier.withDefaultNamespace("models/item/music_disc_flurry.json");
    private static final Map<Identifier,Identifier> ALIASES;
    static {
        Map<Identifier,Identifier> aliases=new LinkedHashMap<>();
        for(var row:NamespaceIds.ENTRIES) {
            String registry=row.registry().toString(),path=row.newId().getPath();
            if(registry.equals("minecraft:block"))alias(aliases,"blockstates/"+path+".json");
            if(registry.equals("minecraft:item")){alias(aliases,"models/item/"+path+".json");alias(aliases,"items/"+path+".json");}
            if(registry.equals("minecraft:particle_type"))alias(aliases,"particles/"+path+".json");
            if(registry.equals("minecraft:mob_effect"))alias(aliases,"textures/mob_effect/"+path+".png");
        }
        // Third-party record renderers may infer the canonical texture instead
        // of following our private model parent. Reuse the same verified PNG.
        alias(aliases,"textures/item/music_disc_flurry.png");
        alias(aliases,"sounds.json");ALIASES=Map.copyOf(aliases);
    }
    private static void alias(Map<Identifier,Identifier> map,String path){map.put(Identifier.fromNamespaceAndPath("minecraft",path),Identifier.fromNamespaceAndPath("deepfreeze_backport",path));}
    CanonicalResourcePack(net.minecraft.server.packs.PackLocationInfo info,File file){super(info,new FilePackResources.SharedZipFileAccess(file),"");}
    @Override public IoSupplier<InputStream> getRootResource(String... elements){
        var original=super.getRootResource(elements);
        if(original==null||elements.length!=1||!elements[0].equals("pack.mcmeta"))return original;
        // Adapt only the virtual metadata; verified cached asset bytes stay intact.
        return ()->{try(var stream=original.get();var reader=new InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8)){
            var metadata=com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();var format=net.minecraft.SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES);metadata.getAsJsonObject("pack").addProperty("pack_format",format.major());var version=new com.google.gson.JsonArray();version.add(format.major());version.add(format.minor());metadata.getAsJsonObject("pack").add("min_format",version);metadata.getAsJsonObject("pack").add("max_format",version.deepCopy());
            return new ByteArrayInputStream(metadata.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }};
    }
    @Override public IoSupplier<InputStream> getResource(PackType type,Identifier id){
        var original=super.getResource(type,type==PackType.CLIENT_RESOURCES?ALIASES.getOrDefault(id,id):id);
        if(original==null||type!=PackType.CLIENT_RESOURCES||!id.equals(FLURRY_MODEL))return original;
        // Some resource generators inspect only the entry model's texture table.
        // Repeat its verified inherited binding without changing the effective
        // model, parent geometry, texture bytes or the immutable private cache.
        return ()->{var model=readModel(original);
            if(!model.has("textures")&&model.get("parent") instanceof com.google.gson.JsonPrimitive parent){
                var location=Identifier.parse(parent.getAsString()).withPrefix("models/").withSuffix(".json");
                var inherited=super.getResource(type,location);
                if(inherited!=null){var textures=readModel(inherited).get("textures");if(textures!=null)model.add("textures",textures.deepCopy());}
            }
            return new ByteArrayInputStream(model.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        };
    }
    private static com.google.gson.JsonObject readModel(IoSupplier<InputStream> supplier)throws IOException{
        try(var stream=supplier.get();var reader=new InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8)){return com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();}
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
