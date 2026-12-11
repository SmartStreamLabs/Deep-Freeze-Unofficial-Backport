package com.smartstreamlabs.deepfreeze.qa;

import com.google.gson.*;
import com.smartstreamlabs.deepfreeze.assets.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Standalone JVM checks; never packaged in the mod. Uses actual pinned local data. */
public final class AssetLoaderQa {
    private static final List<String> checks=new ArrayList<>();
    private static void check(boolean value,String label){if(!value)throw new AssertionError(label);checks.add("PASS "+label);}
    private static void altered(Path source,Path target,String mode)throws Exception{
        try(ZipFile input=new ZipFile(source.toFile());ZipOutputStream output=new ZipOutputStream(Files.newOutputStream(target))){
            var entries=input.entries();boolean changed=false;
            while(entries.hasMoreElements()){
                var entry=entries.nextElement();byte[] data;try(var stream=input.getInputStream(entry)){data=stream.readAllBytes();}
                if(mode.equals("omit")&&entry.getName().endsWith("frostbite.png"))continue;
                if(mode.equals("pixels")&&entry.getName().endsWith("frostbite.png")){data[20]^=1;changed=true;}
                if(mode.equals("empty")&&entry.getName().equals("deepfreeze-reference-manifest.json")){var manifest=JsonParser.parseString(new String(data,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();manifest.add("files",new JsonArray());data=manifest.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);}
                if(mode.equals("metadata")&&entry.getName().equals("pack.mcmeta"))data="{}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
                output.putNextEntry(new ZipEntry(entry.getName()));output.write(data);output.closeEntry();
            }
            if(mode.equals("extra")){output.putNextEntry(new ZipEntry("assets/deepfreeze_backport/unchecked.txt"));output.write(1);output.closeEntry();}
            if(mode.equals("pixels")&&!changed)throw new AssertionError("No source pixel entry found");
        }
    }
    public static void main(String[] args)throws Exception{
        Path client=Path.of(args[0]).toAbsolutePath(),assets=Path.of(args[1]).toAbsolutePath(),work=Path.of(args[2]).toAbsolutePath();Files.createDirectories(work);
        check(LauncherAssetLocator.matches(client,LauncherAssetLocator.CLIENT_SHA1),"real final client hash");check(LauncherAssetLocator.matches(assets.resolve("indexes/36.json"),LauncherAssetLocator.INDEX_SHA1),"real final asset-index hash");
        String[] layouts={"versions/26.4/26.4.jar","versions/26.4/26.4.jar","meta/versions/26.4.jar"},labels={"official-launcher-layout","curseforge-layout","modrinth-layout"};
        for(int i=0;i<layouts.length;i++){Path base=work.resolve(labels[i]),jar=base.resolve(layouts[i]),index=base.resolve(i==2?"meta/assets/indexes/36.json":"assets/indexes/36.json");Files.createDirectories(jar.getParent());Files.createDirectories(index.getParent());if(!Files.exists(jar))Files.createLink(jar,client);Files.copy(assets.resolve("indexes/36.json"),index,StandardCopyOption.REPLACE_EXISTING);var found=LauncherAssetLocator.find(List.of(base),null,null);check(found.client().equals(jar)&&found.assets().resolve("indexes/36.json").equals(index),labels[i]+" bounded discovery fixture");}
        Path corrupt=work.resolve("corrupt.jar");Files.writeString(corrupt,"invalid source");boolean rejected=false;try{LauncherAssetLocator.find(List.of(work.resolve("absent")),corrupt,assets);}catch(java.io.IOException expected){rejected=true;}check(rejected,"corrupt source rejected without network access");
        check(!VanillaAssetLoader.PUBLIC_AUTOMATIC_DOWNLOADS_ENABLED,"public auto-download policy gate disabled");
        JsonArray identities=JsonParser.parseString(Files.readString(Path.of("research/registry-ids.json"))).getAsJsonArray();List<String> blocks=new ArrayList<>();for(var id:identities)blocks.add(id.getAsString().split(":")[1]);blocks.addAll(List.of("brittle_ice","ice_crystal","icicle"));
        var registry=JsonParser.parseString(Files.readString(Path.of("research/phase2-registry-ids.json"))).getAsJsonObject();List<String> sounds=new ArrayList<>();for(var id:registry.getAsJsonArray("sounds"))sounds.add(id.getAsString());for(String event:List.of("break","step","place","hit","fall"))sounds.add("block.packed_ice."+event);
        sounds.add("music.overworld.sulfur_caves");sounds.add("entity.drowned.converted_to_zombie");
        if(args.length>4&&args[4].equals("phase4")){
            blocks.add("chiseled_soulshale");
            for(var id:JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/deepfreeze_backport/phase4_sounds.json"))).getAsJsonArray())sounds.add(id.getAsString());
        }
        Path game=work.resolve("offline-preparation");Files.createDirectories(game.resolve("config/deepfreeze_backport"));JsonObject config=new JsonObject();config.addProperty("clientJar",client.toString());config.addProperty("assetsDirectory",assets.toString());Files.writeString(game.resolve("config/deepfreeze_backport/asset-loader.json"),config.toString());
        long start=System.nanoTime();Path output=VanillaAssetLoader.prepare(game,blocks,sounds);long prepareMs=(System.nanoTime()-start)/1_000_000;check(VanillaAssetLoader.valid(output),"standalone Java offline preparation and full derived-cache integrity");
        long stamp=Files.getLastModifiedTime(output).toMillis();String hash=LauncherAssetLocator.hash(output,"SHA-256");Path second=VanillaAssetLoader.prepare(game,blocks,sounds);check(output.equals(second)&&stamp==Files.getLastModifiedTime(second).toMillis()&&hash.equals(LauncherAssetLocator.hash(second,"SHA-256")),"warm offline cache reused without rewrites or downloads");
        var executor=java.util.concurrent.Executors.newFixedThreadPool(4);var gate=new java.util.concurrent.CountDownLatch(1);var preparations=new ArrayList<java.util.concurrent.Future<Path>>();
        try{for(int i=0;i<4;i++)preparations.add(executor.submit(()->{gate.await();return VanillaAssetLoader.prepare(game,blocks,sounds);}));gate.countDown();for(var preparation:preparations)check(preparation.get().equals(output),"concurrent preparation returns verified cache");}finally{executor.shutdownNow();}
        Path configuration=game.resolve("config/deepfreeze_backport/asset-loader.json");Files.writeString(configuration,"source unavailable: deliberately invalid config");
        check(VanillaAssetLoader.prepare(game,blocks,sounds).equals(output),"prepared cache works without reading source configuration or requiring source availability");Files.writeString(configuration,config.toString());
        for(String invalid:List.of("{broken","[]","{\"clientJar\":42}","{\"launcherRoots\":{}}","{\"launcherRoots\":[null]}")){
            Path bad=work.resolve("invalid-config-"+Math.abs(invalid.hashCode()));Files.createDirectories(bad.resolve("config/deepfreeze_backport"));Files.writeString(bad.resolve("config/deepfreeze_backport/asset-loader.json"),invalid);
            boolean actionable=false;try{VanillaAssetLoader.prepare(bad,blocks,sounds);}catch(java.io.IOException expected){actionable=expected.getMessage().contains("Invalid asset configuration")&&expected.getMessage().contains("asset-loader.json");}check(actionable,"actionable invalid configuration: "+invalid);
        }
        Files.writeString(output,"interrupted or damaged cache");Path abandoned=output.resolveSibling("prepare-qa-interrupted.part");Files.writeString(abandoned,"incomplete");
        check(VanillaAssetLoader.prepare(game,blocks,sounds).equals(output)&&VanillaAssetLoader.valid(output,blocks,sounds)&&!Files.exists(abandoned),"damaged cache rebuilt and abandoned preparation removed");
        List<String> changedPlan=new ArrayList<>(sounds);changedPlan.remove(0);check(!VanillaAssetLoader.valid(output,blocks,changedPlan),"changed resource request plan invalidates stale cache");
        for(String mode:List.of("omit","pixels","empty","extra","metadata")){Path altered=work.resolve(mode+"-cache.zip");altered(output,altered,mode);check(!VanillaAssetLoader.valid(altered),"reject cache mutation: "+mode);}
        try(ZipFile expected=new ZipFile(client.toFile());ZipFile actual=new ZipFile(output.toFile())){for(String name:List.of("frostbite","frostbite_baby","frostbite_outer_layer")){byte[] a=expected.getInputStream(expected.getEntry("assets/minecraft/textures/entity/zombie/"+name+".png")).readAllBytes(),b=actual.getInputStream(actual.getEntry("assets/deepfreeze_backport/textures/entity/"+name+".png")).readAllBytes();check(Arrays.equals(a,b),"byte-exact original "+name+" pixels");}check(actual.stream().noneMatch(e->e.getName().endsWith(".class")),"no Minecraft bytecode in derived resource cache");}
        try(ZipFile expected=new ZipFile(client.toFile());ZipFile actual=new ZipFile(output.toFile())){
            var original=JsonParser.parseString(new String(expected.getInputStream(expected.getEntry("assets/minecraft/lang/en_us.json")).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var localized=JsonParser.parseString(new String(actual.getInputStream(actual.getEntry("assets/deepfreeze_backport/lang/en_us.json")).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            var definitions=JsonParser.parseString(new String(actual.getInputStream(actual.getEntry("assets/deepfreeze_backport/sounds.json")).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();int translated=0;
            for(var definition:definitions.entrySet())if(definition.getValue().getAsJsonObject().has("subtitle")){String key=definition.getValue().getAsJsonObject().get("subtitle").getAsString();if(!Objects.equals(localized.get(key),original.get(key.replace("subtitles.deepfreeze_backport.","subtitles."))))throw new AssertionError("Missing/incorrect subtitle "+key);translated++;}
            check(translated>0,"all selected sound subtitle keys resolve to original reference text");
        }
        Path damaged=work.resolve("damaged-cache.zip");try(ZipOutputStream zip=new ZipOutputStream(Files.newOutputStream(damaged))){zip.putNextEntry(new ZipEntry("deepfreeze-reference-manifest.json"));zip.write("{}".getBytes());zip.closeEntry();}check(!VanillaAssetLoader.valid(damaged),"malformed derived cache rejected");
        Path request=work.resolve("worker-plan.json");JsonObject requestJson=new JsonObject();requestJson.add("blocks",new Gson().toJsonTree(blocks));requestJson.add("sounds",new Gson().toJsonTree(sounds));Files.writeString(request,requestJson.toString());
        Path corruptAssets=work.resolve("corrupt-objects"),badObjectGame=work.resolve("corrupt-object-game");Files.createDirectories(corruptAssets.resolve("indexes"));Files.copy(assets.resolve("indexes/36.json"),corruptAssets.resolve("indexes/36.json"),StandardCopyOption.REPLACE_EXISTING);
        String soundsHash=JsonParser.parseString(Files.readString(assets.resolve("indexes/36.json"))).getAsJsonObject().getAsJsonObject("objects").getAsJsonObject("minecraft/sounds.json").get("hash").getAsString();Path corruptObject=corruptAssets.resolve("objects").resolve(soundsHash.substring(0,2)).resolve(soundsHash);Files.createDirectories(corruptObject.getParent());Files.writeString(corruptObject,"incorrect bytes at the official hash path");
        Files.createDirectories(badObjectGame.resolve("config/deepfreeze_backport"));JsonObject badConfig=config.deepCopy();badConfig.addProperty("assetsDirectory",corruptAssets.toString());Files.writeString(badObjectGame.resolve("config/deepfreeze_backport/asset-loader.json"),badConfig.toString());boolean objectRejected=false;
        try{VanillaAssetLoader.prepare(badObjectGame,blocks,sounds);}catch(java.io.IOException expected){objectRejected=expected.getMessage().contains("Missing/corrupt official object");}check(objectRejected,"corrupt original sound object rejected by official hash");
        Path interrupted=work.resolve("actual-interruption"),privateDir=interrupted.resolve("config/deepfreeze_backport");Files.createDirectories(privateDir);Files.writeString(privateDir.resolve("asset-loader.json"),config.toString());
        if(!Files.exists(privateDir.resolve("26.4-local-resources.zip"))){
            Process worker=worker(work,interrupted,request,true,false);boolean observed=false;long deadline=System.nanoTime()+60_000_000_000L;
            try{while(worker.isAlive()&&System.nanoTime()<deadline){try(var parts=Files.newDirectoryStream(privateDir,"prepare-*.part")){if(parts.iterator().hasNext()){observed=true;break;}}Thread.sleep(2);}}finally{worker.destroyForcibly();worker.waitFor();}
            check(observed,"actual child JVM interrupted during temporary ZIP preparation");check(!Files.exists(privateDir.resolve("26.4-local-resources.zip")),"interrupted preparation never publishes incomplete cache");
        }
        Process resumed=worker(work,interrupted,request,false,false);check(resumed.waitFor()==0&&VanillaAssetLoader.valid(privateDir.resolve("26.4-local-resources.zip"),blocks,sounds),"fresh JVM recovers actual interrupted preparation");
        try(var parts=Files.newDirectoryStream(privateDir,"prepare-*.part")){check(!parts.iterator().hasNext(),"interruption leaves no abandoned temporary files after recovery");}
        Path missing=work.resolve("isolated-missing-source");Files.createDirectories(missing.resolve("config/deepfreeze_backport"));Files.writeString(missing.resolve("config/deepfreeze_backport/asset-loader.json"),"{\"clientJar\":\"X:/missing-26.4.jar\",\"assetsDirectory\":\"X:/missing-assets\"}");
        Process absent=worker(work,missing,request,false,true);check(absent.waitFor()!=0&&Files.readString(work.resolve("worker-missing.log")).contains("Verified local Minecraft 26.4 client/assets were not found"),"isolated missing originals fail with actionable error and no placeholder cache");check(!Files.exists(missing.resolve("config/deepfreeze_backport/26.4-local-resources.zip")),"missing originals do not produce replacement assets");
        JsonObject receipt=new JsonObject();receipt.addProperty("result","PASS");receipt.addProperty("check_count",checks.size());receipt.addProperty("first_preparation_ms",prepareMs);receipt.addProperty("runtime_network_requests",0);receipt.addProperty("launcher_test_scope","Real pinned client/assets with three bounded layout fixtures; not three installed launcher end-to-end sessions.");receipt.add("checks",new Gson().toJsonTree(checks));Path report=args.length>3?Path.of(args[3]):Path.of("qa/parity-rework");Files.createDirectories(report);Files.writeString(report.resolve("asset-loader-tests.json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt)+"\n");System.out.println(receipt);
    }
    private static Process worker(Path work,Path game,Path plan,boolean interpreted,boolean isolated)throws Exception{
        Path args=work.resolve(isolated?"worker-missing.args":"worker-prepare.args"),log=work.resolve(isolated?"worker-missing.log":interpreted?"worker-interrupted.log":"worker-resumed.log");
        List<String> options=new ArrayList<>();if(interpreted)options.add("-Xint");if(isolated)options.add("-Duser.home="+work.resolve("empty-home"));options.addAll(List.of("-cp",System.getProperty("java.class.path"),AssetPreparationWorker.class.getName(),game.toString(),plan.toString()));
        StringBuilder text=new StringBuilder();for(String option:options)text.append('"').append(option.replace('\\','/').replace("\"","\\\"")).append("\"\n");Files.writeString(args,text.toString());
        ProcessBuilder process=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java.exe").toString(),"@"+args).redirectErrorStream(true).redirectOutput(log.toFile());if(isolated){process.environment().put("INSIDE_MODRINTH_SANDBOX","1");process.environment().remove("MINECRAFT_SHARED_DATA_DIR");}return process.start();
    }
}
