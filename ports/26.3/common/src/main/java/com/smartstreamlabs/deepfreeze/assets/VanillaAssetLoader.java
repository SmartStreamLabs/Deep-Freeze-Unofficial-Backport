package com.smartstreamlabs.deepfreeze.assets;

import com.google.gson.*;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;

/** Standalone JDK/Gson preparation, run once before resource loading. No network,
 * classloading from game JARs, scheduler, file watcher or render-time processing. */
public final class VanillaAssetLoader {
    public static final boolean PUBLIC_AUTOMATIC_DOWNLOADS_ENABLED=false;
    public static final int FORMAT=5;
    private static final String MOD="deepfreeze_backport";
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Map<String,byte[]> files=new TreeMap<>();
    private final JsonArray inventory=new JsonArray();
    private final Set<String> models=new TreeSet<>(),textures=new TreeSet<>();
    private JsonObject index;
    private JsonObject referenceLanguage;
    private Path assetRoot;
    private ZipFile client;

    public static synchronized Path prepare(Path game,List<String> blocks,List<String> events)throws IOException{
        Path directory=game.resolve("config/deepfreeze_backport");Files.createDirectories(directory);Path output=directory.resolve("26.4-local-resources.zip");
        try(var channel=FileChannel.open(directory.resolve("preparation.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);var lock=channel.lock()){
            // Only this loader creates these temporary files. The process lock
            // ensures none belongs to another preparation still in progress.
            try(var abandoned=Files.newDirectoryStream(directory,"prepare-*.part")){for(Path partial:abandoned)Files.deleteIfExists(partial);}
            if(valid(output,blocks,events))return output;
            Path config=directory.resolve("asset-loader.json");JsonObject settings;Path explicitClient,explicitAssets;List<Path> roots=new ArrayList<>(LauncherAssetLocator.defaultRoots(game));
            try{
                settings=Files.isRegularFile(config)?JsonParser.parseString(Files.readString(config)).getAsJsonObject():new JsonObject();
                explicitClient=path(settings,"clientJar");explicitAssets=path(settings,"assetsDirectory");
                if(settings.has("launcherRoots"))for(var value:settings.getAsJsonArray("launcherRoots"))roots.add(stringPath(value,"launcherRoots entry"));
            }catch(RuntimeException invalid){throw new IOException("Invalid asset configuration "+config+": expected a JSON object with optional clientJar/assetsDirectory path strings and launcherRoots array of path strings. "+invalid.getMessage(),invalid);}
            var source=LauncherAssetLocator.find(roots,explicitClient,explicitAssets);
            new VanillaAssetLoader().compile(source,blocks,events,output);return output;
        }
    }
    private static Path path(JsonObject settings,String name){return settings.has(name)?stringPath(settings.get(name),name):null;}
    private static Path stringPath(JsonElement value,String name){if(!value.isJsonPrimitive()||!value.getAsJsonPrimitive().isString()||value.getAsString().isBlank())throw new IllegalArgumentException(name+" must be a non-empty path string");return Path.of(value.getAsString()).toAbsolutePath();}
    private static String plan(List<String> blocks,List<String> events){
        return digest(("format="+FORMAT+"\nblocks="+String.join(",",new TreeSet<>(blocks))+"\nsounds="+String.join(",",new TreeSet<>(events))).getBytes(StandardCharsets.UTF_8),"SHA-256");
    }
    public static boolean valid(Path path,List<String> blocks,List<String> events){
        if(!valid(path))return false;
        try(ZipFile zip=new ZipFile(path.toFile());var stream=zip.getInputStream(zip.getEntry("deepfreeze-reference-manifest.json"))){
            return JsonParser.parseString(new String(stream.readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject().get("resource_plan").getAsString().equals(plan(blocks,events));
        }catch(Exception e){return false;}
    }
    public static boolean valid(Path path){
        if(!Files.isRegularFile(path))return false;
        try(ZipFile zip=new ZipFile(path.toFile())){
            var entry=zip.getEntry("deepfreeze-reference-manifest.json");if(entry==null)return false;
            JsonObject manifest;try(var stream=zip.getInputStream(entry)){manifest=JsonParser.parseString(new String(stream.readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject();}
            if(manifest.get("format").getAsInt()!=FORMAT||!manifest.get("client_sha1").getAsString().equals(LauncherAssetLocator.CLIENT_SHA1)||!manifest.get("asset_index_sha1").getAsString().equals(LauncherAssetLocator.INDEX_SHA1))return false;
            if(!manifest.get("resource_plan").getAsString().matches("[0-9a-f]{64}")||manifest.getAsJsonArray("files").isEmpty()||zip.getEntry("pack.mcmeta")==null)return false;
            try(var stream=zip.getInputStream(zip.getEntry("pack.mcmeta"))){
                if(JsonParser.parseString(new String(stream.readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("pack").get("pack_format").getAsInt()!=15)return false;
            }
            Set<String> expected=new HashSet<>(List.of("deepfreeze-reference-manifest.json","pack.mcmeta"));
            for(var item:manifest.getAsJsonArray("files")){
                JsonObject fact=item.getAsJsonObject();String target=fact.get("target").getAsString();
                if(target.startsWith("/")||target.contains("..")||target.contains("\\")||target.endsWith(".class"))return false;
                String name="assets/"+MOD+"/"+target;if(!expected.add(name))return false;var resource=zip.getEntry(name);if(resource==null)return false;
                byte[] data;try(var stream=zip.getInputStream(resource)){data=stream.readAllBytes();}
                if(data.length!=fact.get("bytes").getAsInt()||!digest(data,"SHA-256").equals(fact.get("sha256").getAsString()))return false;
            }
            Set<String> actual=new HashSet<>();var entries=zip.entries();while(entries.hasMoreElements())if(!actual.add(entries.nextElement().getName()))return false;
            if(!actual.equals(expected))return false;
            return true;
        }catch(Exception e){return false;}
    }
    private static String digest(byte[] data,String algorithm){try{return HexFormat.of().formatHex(MessageDigest.getInstance(algorithm).digest(data));}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}}
    private byte[] original(String name)throws IOException{var entry=client.getEntry("assets/minecraft/"+name);if(entry==null)throw new IOException("Reference entry missing: "+name);try(var stream=client.getInputStream(entry)){return stream.readAllBytes();}}
    private JsonObject object(String name)throws IOException{return JsonParser.parseString(new String(original(name),StandardCharsets.UTF_8)).getAsJsonObject();}
    private byte[] asset(String name)throws IOException{
        JsonObject fact=index.getAsJsonObject("minecraft/"+name);if(fact==null)throw new IOException("Asset index entry missing: "+name);String hash=fact.get("hash").getAsString();if(!hash.matches("[0-9a-f]{40}"))throw new IOException("Invalid asset hash");
        Path file=assetRoot.resolve("objects").resolve(hash.substring(0,2)).resolve(hash);if(!LauncherAssetLocator.matches(file,hash))throw new IOException("Missing/corrupt official object "+name+" ("+hash+"). No automatic network request was made.");return Files.readAllBytes(file);
    }
    private void put(String target,byte[] data,String source,boolean exact){files.put("assets/"+MOD+"/"+target,data);JsonObject fact=new JsonObject();fact.addProperty("target",target);fact.addProperty("source",source);fact.addProperty("sha256",digest(data,"SHA-256"));fact.addProperty("bytes",data.length);fact.addProperty("byte_exact",exact);inventory.add(fact);}
    private byte[] json(JsonElement element){return (JSON.toJson(element)+"\n").getBytes(StandardCharsets.UTF_8);}
    private String model(String id){if(!id.startsWith("minecraft:")||id.startsWith("minecraft:builtin/"))return id;String path=id.substring(10);models.add(path);return MOD+":reference/"+path;}
    private String texture(String id){if(!id.startsWith("minecraft:"))return id;String path=id.substring(10);textures.add(path);return MOD+":"+path;}
    private void states(JsonElement value){if(value.isJsonArray()){for(var child:value.getAsJsonArray())states(child);}else if(value.isJsonObject()){JsonObject node=value.getAsJsonObject();if(node.has("model"))node.addProperty("model",model(node.get("model").getAsString()));if(node.has("z")){if(node.get("z").getAsInt()!=180)throw new IllegalArgumentException("Unimplemented Z rotation");node.remove("z");node.addProperty("x",180);node.addProperty("y",180);}for(var entry:node.entrySet())states(entry.getValue());}}
    private void compile(LauncherAssetLocator.Sources source,List<String> blocks,List<String> events,Path output)throws IOException{
        assetRoot=source.assets();index=JsonParser.parseString(Files.readString(assetRoot.resolve("indexes/36.json"))).getAsJsonObject().getAsJsonObject("objects");
        try(ZipFile jar=new ZipFile(source.client().toFile())){client=jar;referenceLanguage=object("lang/en_us.json");
            for(String block:blocks){JsonObject state=object("blockstates/"+block+".json");states(state);put("blockstates/"+block+".json",json(state),"client:blockstates/"+block,false);}
            List<String> items=new ArrayList<>(blocks);items.addAll(List.of("ice_ball","frostbite_spawn_egg"));
            if(blocks.contains("chiseled_soulshale"))items.addAll(List.of("music_disc_flurry","sulfur_cube_bucket","sulfur_cube_spawn_egg"));
            for(String item:items){JsonObject nativeDefinition=object("items/"+item+".json");JsonObject def=nativeDefinition.getAsJsonObject("model");String kind=def.get("type").getAsString();JsonObject legacy=new JsonObject();
                if(kind.equals("minecraft:model"))legacy.addProperty("parent",model(def.get("model").getAsString()));
                else throw new IOException("Unimplemented item model: "+item);
                def.addProperty("model",legacy.get("parent").getAsString());put("items/"+item+".json",json(nativeDefinition),"client:item definition "+item+"; model namespace only adapted",false);
                put("models/item/"+item+".json",json(legacy),"client:item definition "+item,false);
            }
            Set<String> done=new HashSet<>();
            while(!done.containsAll(models)){
                String name=models.stream().filter(x->!done.contains(x)).findFirst().orElseThrow();done.add(name);JsonObject value=object("models/"+name+".json");
                if(value.has("parent"))value.addProperty("parent",model(value.get("parent").getAsString()));
                if(value.has("textures")){JsonObject transformed=new JsonObject();for(var entry:value.getAsJsonObject("textures").entrySet())transformed.addProperty(entry.getKey(),texture(entry.getValue().getAsString()));value.add("textures",transformed);}
                if(value.has("elements"))for(var element:value.getAsJsonArray("elements")){JsonObject node=element.getAsJsonObject();if(node.has("shade_direction_override")){if(!node.get("shade_direction_override").getAsString().equals("up"))throw new IOException("Unimplemented shade direction");node.remove("shade_direction_override");node.addProperty("shade",false);}}
                if(name.startsWith("block/")){String shortName=name.substring(6);if(shortName.startsWith("brittle_ice"))value.addProperty("render_type","minecraft:translucent");if(shortName.startsWith("icicle")||shortName.startsWith("ice_crystal")||shortName.startsWith("template_icicle"))value.addProperty("render_type","minecraft:cutout");}
                put("models/reference/"+name+".json",json(value),"client:models/"+name,false);
            }
            for(String name:List.of("frostbite","frostbite_baby","frostbite_outer_layer"))put("textures/entity/"+name+".png",original("textures/entity/zombie/"+name+".png"),"client:textures/entity/zombie/"+name+".png",true);
            if(blocks.contains("chiseled_soulshale")){
                for(String name:List.of("sulfur_cube_outer","sulfur_cube_outer_small","sulfur_cube_inner","sulfur_cube_inner_small")){String path="textures/entity/sulfur_cube/"+name+".png";put(path,original(path),"client:"+path,true);}
                String gui="textures/gui/container/generic_54.png";put(gui,original(gui),"client:"+gui,true);
                JsonObject goo=object("particles/sulfur_cube_goo.json");JsonArray frames=new JsonArray();for(var v:goo.getAsJsonArray("textures")){String path=v.getAsString().replace("minecraft:","");frames.add(MOD+":"+path);textures.add("particle/"+path);}goo.add("textures",frames);put("particles/sulfur_cube_goo.json",json(goo),"client:particles/sulfur_cube_goo.json",false);
            }
            put("textures/mob_effect/freezing.png",original("textures/mob_effect/freezing.png"),"client:textures/mob_effect/freezing.png",true);
            JsonObject particle=object("particles/freezing.json");JsonArray sprites=new JsonArray();for(var name:particle.getAsJsonArray("textures")){String path=name.getAsString().replace("minecraft:","");sprites.add(MOD+":"+path);textures.add("particle/"+path);}particle.add("textures",sprites);put("particles/freezing.json",json(particle),"client:particles/freezing.json",false);
            var entries=jar.entries();while(entries.hasMoreElements()){String name=entries.nextElement().getName();if(name.endsWith(".png")&&(name.startsWith("assets/minecraft/textures/entity/equipment/humanoid_baby/")||name.startsWith("assets/minecraft/textures/entity/equipment/humanoid/")||name.startsWith("assets/minecraft/textures/entity/equipment/humanoid_leggings/"))){String path=name.substring("assets/minecraft/".length());put(path,original(path),"client:"+path,true);}}
            for(String name:textures){String path="textures/"+name+".png";put(path,original(path),"client:"+path,true);if(jar.getEntry("assets/minecraft/"+path+".mcmeta")!=null)put(path+".mcmeta",original(path+".mcmeta"),"client:"+path+".mcmeta",true);}
        }
        JsonObject definitions=JsonParser.parseString(new String(asset("sounds.json"),StandardCharsets.UTF_8)).getAsJsonObject(),sounds=new JsonObject(),subtitles=new JsonObject();Set<String> copied=new HashSet<>();
        Set<String> eventQueue=new TreeSet<>(events),eventDone=new HashSet<>();
        while(!eventDone.containsAll(eventQueue)){String event=eventQueue.stream().filter(x->!eventDone.contains(x)).findFirst().orElseThrow();eventDone.add(event);JsonObject entry=definitions.getAsJsonObject(event).deepCopy();
            if(entry.has("subtitle")){String original=entry.get("subtitle").getAsString(),mapped=original.replace("subtitles.","subtitles."+MOD+".");if(!referenceLanguage.has(original))throw new IOException("Missing reference subtitle: "+original);subtitles.add(mapped,referenceLanguage.get(original));entry.addProperty("subtitle",mapped);}
            JsonArray replacements=new JsonArray();for(var sound:entry.getAsJsonArray("sounds")){JsonObject info=sound.isJsonPrimitive()?new JsonObject():sound.getAsJsonObject().deepCopy();if(sound.isJsonPrimitive())info.addProperty("name",sound.getAsString());String kind=info.has("type")?info.get("type").getAsString():"file";if(!kind.equals("file")&&!kind.equals("event"))throw new IOException("Unknown sound definition type "+kind);String path=info.get("name").getAsString().replace("minecraft:","");info.addProperty("name",MOD+":"+path);replacements.add(info);if(kind.equals("event"))eventQueue.add(path);else if(copied.add(path))put("sounds/"+path+".ogg",asset("sounds/"+path+".ogg"),"asset-index:minecraft/sounds/"+path+".ogg",true);}entry.add("sounds",replacements);sounds.add(event,entry);}
        put("sounds.json",json(sounds),"asset-index:sounds.json subset, IDs only adapted",false);
        if(blocks.contains("chiseled_soulshale")){
            for(String block:blocks){String key="block.minecraft."+block;if(referenceLanguage.has(key))subtitles.add(key.replace(".minecraft.","."+MOD+"."),referenceLanguage.get(key));}
            for(String id:List.of("music_disc_flurry","sulfur_cube_bucket","sulfur_cube_spawn_egg")){String key="item.minecraft."+id;if(referenceLanguage.has(key))subtitles.add(key.replace(".minecraft.","."+MOD+"."),referenceLanguage.get(key));}
            for(String key:List.of("record.playingNext","death.attack.sulfur_cube_hot","death.attack.sulfur_cube_hot.player","block.minecraft.tnt.disabled"))if(referenceLanguage.has(key))subtitles.add(key,referenceLanguage.get(key));
            subtitles.add("item."+MOD+".music_disc_flurry.desc",referenceLanguage.get("jukebox_song.minecraft.flurry"));subtitles.add("entity."+MOD+".sulfur_cube",referenceLanguage.get("entity.minecraft.sulfur_cube"));
            for(String id:List.of("bounciness","friction_modifier","air_drag_modifier","explosion_knockback_resistance")){String key="attribute.name."+id;if(referenceLanguage.has(key))subtitles.add("attribute.name."+MOD+"."+id,referenceLanguage.get(key));}
        }
        put("lang/en_us.json",json(subtitles),"client:lang/en_us.json selected original labels/subtitles; keys only adapted",false);
        JsonObject manifest=new JsonObject();manifest.addProperty("format",FORMAT);manifest.addProperty("resource_plan",plan(blocks,events));manifest.addProperty("minecraft","26.4");manifest.addProperty("client_sha1",LauncherAssetLocator.CLIENT_SHA1);manifest.addProperty("asset_index_sha1",LauncherAssetLocator.INDEX_SHA1);manifest.addProperty("distribution","PRIVATE LOCAL USE ONLY. Do not redistribute.");manifest.add("files",inventory);files.put("deepfreeze-reference-manifest.json",json(manifest));
        files.put("pack.mcmeta","{\"pack\":{\"pack_format\":15,\"description\":\"Deep Freeze exact local 26.4 resources; private use only\"}}".getBytes(StandardCharsets.UTF_8));
        Path temporary=Files.createTempFile(output.getParent(),"prepare-",".part");
        try{try(var zip=new ZipOutputStream(Files.newOutputStream(temporary))){for(var entry:files.entrySet()){zip.putNextEntry(new ZipEntry(entry.getKey()));zip.write(entry.getValue());zip.closeEntry();}}if(!valid(temporary))throw new IOException("Prepared resource integrity check failed");try{Files.move(temporary,output,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(temporary,output,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(temporary);}
    }
}
