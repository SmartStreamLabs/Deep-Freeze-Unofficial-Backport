package com.smartstreamlabs.deepfreeze.client;

import com.google.gson.JsonParser;
import com.smartstreamlabs.deepfreeze.gameplay.GameplayContent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.ZipFile;

/** Supplies exact, privately prepared resources as part of the mod's built-in
 * resource layer. No original Minecraft pixels or recordings ship in this JAR. */
@net.neoforged.fml.common.EventBusSubscriber(modid=GameplayContent.MOD,value=Dist.CLIENT)
public final class LocalReferenceResources {
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    private static final java.util.concurrent.atomic.AtomicBoolean LOGGED=new java.util.concurrent.atomic.AtomicBoolean();
    @SubscribeEvent public static void resources(AddPackFindersEvent event){
        if(event.getPackType()!=PackType.CLIENT_RESOURCES)return;
        java.util.List<String> blocks=new java.util.ArrayList<>(com.smartstreamlabs.deepfreeze.common.DecorativeBlocks.ALL.stream().map(x->x.id()).toList());blocks.addAll(java.util.List.of("brittle_ice","ice_crystal","icicle","chiseled_soulshale"));
        java.util.List<String> events=new java.util.ArrayList<>(GameplayContent.SOUNDS.getEntries().stream().map(x->x.getId().getPath()).toList());events.addAll(com.smartstreamlabs.deepfreeze.phase4.Phase4Content.soundIds());
        Path file;
        try{file=com.smartstreamlabs.deepfreeze.assets.VanillaAssetLoader.prepare(FMLPaths.GAMEDIR.get(),blocks,events).toAbsolutePath();}
        catch(java.io.IOException e){throw new IllegalStateException("Exact Deep Freeze assets cannot be prepared: "+e.getMessage()+". Install and start the final Minecraft 26.4 release in the official launcher, then retry. Custom installation paths can be set in config/deepfreeze_backport/asset-loader.json. Public automatic downloads are disabled.",e);}
        try(ZipFile zip=new ZipFile(file.toFile())){
            var entry=zip.getEntry("deepfreeze-reference-manifest.json");if(entry==null)throw new IllegalStateException("Missing provenance manifest");
            var manifest=JsonParser.parseString(new String(zip.getInputStream(entry).readAllBytes(),StandardCharsets.UTF_8)).getAsJsonObject();
            if(manifest.get("format").getAsInt()!=com.smartstreamlabs.deepfreeze.assets.VanillaAssetLoader.FORMAT||!manifest.get("client_sha1").getAsString().equals("4c2bf9e253762186ec9d85a4583ace96caa2a82e"))throw new IllegalStateException("Not the verified final 26.4 resources");
        }catch(Exception e){throw new IllegalStateException("Deep Freeze requires exact local 26.4 resources; replacements are not bundled. Prepare "+file+" with tools/prepare_local_resources.py using your verified client JAR and asset cache. Do not redistribute that private resource file.",e);}
        event.addRepositorySource(consumer->{
            var info=new net.minecraft.server.packs.PackLocationInfo("deepfreeze_backport:local_reference",Component.literal("Deep Freeze local 26.4 resources"),PackSource.BUILT_IN,java.util.Optional.empty());
            var supplier=new Pack.ResourcesSupplier(){public net.minecraft.server.packs.PackResources openPrimary(net.minecraft.server.packs.PackLocationInfo location){return new CanonicalResourcePack(location,file.toFile());}public net.minecraft.server.packs.PackMetadataResources openMetadata(net.minecraft.server.packs.PackLocationInfo location){return openPrimary(location);}public java.util.stream.Stream<net.minecraft.server.packs.PackResources> openResources(net.minecraft.server.packs.PackLocationInfo location,Pack.Metadata metadata){return java.util.stream.Stream.of(openPrimary(location));}};
            Pack pack=Pack.readMetaAndCreate(info,supplier,PackType.CLIENT_RESOURCES,new net.minecraft.server.packs.PackSelectionConfig(true,Pack.Position.TOP,false));
            if(pack==null)throw new IllegalStateException("Invalid local 26.4 resource metadata");consumer.accept(pack);
        });
        if(LOGGED.compareAndSet(false,true))LOG.info("DEEPFREEZE_REFERENCE_RESOURCES verified final 26.4; local integrity-checked cache ready");
        LOG.debug("Private resource cache: {}",file);
    }
    private LocalReferenceResources(){}
}
