package com.smartstreamlabs.deepfreeze.assets;

import java.io.IOException;
import java.nio.file.*;
import java.security.*;
import java.util.*;

/** Bounded, read-only launcher-cache discovery. Never reads accounts or profiles. */
public final class LauncherAssetLocator {
    public static final String CLIENT_SHA1="4c2bf9e253762186ec9d85a4583ace96caa2a82e",INDEX_SHA1="cfd8fc68af4ec633025523be2214337b2c1aa96f";
    public record Sources(Path client,Path assets){}
    public static String hash(Path path,String algorithm)throws IOException{
        try{MessageDigest digest=MessageDigest.getInstance(algorithm);try(var stream=Files.newInputStream(path)){byte[] buffer=new byte[65536];int count;while((count=stream.read(buffer))!=-1)digest.update(buffer,0,count);}return HexFormat.of().formatHex(digest.digest());}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    public static boolean matches(Path path,String expected){try{return Files.isRegularFile(path)&&hash(path,"SHA-1").equals(expected);}catch(IOException|SecurityException e){return false;}}
    public static List<Path> defaultRoots(Path game){
        LinkedHashSet<Path> roots=new LinkedHashSet<>();roots.add(game);
        String library=System.getProperty("libraryDirectory");if(library!=null){Path parent=Path.of(library).toAbsolutePath().getParent();if(parent!=null)roots.add(parent);}
        for(String hint:List.of("minecraft.sharedDataDir","deepfreeze.assets.root")){String path=System.getProperty(hint);if(path!=null&&!path.isBlank())roots.add(Path.of(path));}
        String shared=System.getenv("MINECRAFT_SHARED_DATA_DIR");if(shared!=null&&!shared.isBlank())roots.add(Path.of(shared));
        // Respect sandbox-redirection. Do not search another launcher's host directories.
        if(System.getenv("INSIDE_MODRINTH_SANDBOX")==null){
            Path user=Path.of(System.getProperty("user.home"));roots.add(user.resolve(".minecraft"));roots.add(user.resolve("curseforge/minecraft/Install"));
            String appData=System.getenv("APPDATA");if(appData!=null){Path app=Path.of(appData);roots.add(app.resolve(".minecraft"));roots.add(app.resolve("ModrinthApp"));roots.add(app.resolve("com.modrinth.theseus"));}
            roots.add(user.resolve("Library/Application Support/minecraft"));roots.add(user.resolve("Library/Application Support/ModrinthApp"));
            String xdg=System.getenv("XDG_DATA_HOME");roots.add((xdg==null?user.resolve(".local/share"):Path.of(xdg)).resolve("ModrinthApp"));
        }
        return List.copyOf(roots);
    }
    public static Sources find(List<Path> roots,Path explicitClient,Path explicitAssets)throws IOException{
        Path client=explicitClient!=null&&matches(explicitClient,CLIENT_SHA1)?explicitClient:null;
        Path assets=explicitAssets!=null&&matches(explicitAssets.resolve("indexes/36.json"),INDEX_SHA1)?explicitAssets:null;
        for(Path root:roots){
            if(client==null)for(String relative:List.of("versions/26.4/26.4.jar","versions/26.4.jar","meta/versions/26.4/26.4.jar","meta/versions/26.4.jar","caches/minecraft/versions/26.4/26.4.jar")){Path p=root.resolve(relative);if(matches(p,CLIENT_SHA1)){client=p;break;}}
            if(assets==null)for(String relative:List.of("assets","meta/assets","caches/minecraft/assets")){Path p=root.resolve(relative);if(matches(p.resolve("indexes/36.json"),INDEX_SHA1)){assets=p;break;}}
            if(client!=null&&assets!=null)return new Sources(client.toAbsolutePath(),assets.toAbsolutePath());
        }
        if(client!=null&&assets!=null)return new Sources(client.toAbsolutePath(),assets.toAbsolutePath());
        throw new IOException("Verified local Minecraft 26.4 client/assets were not found. Configure clientJar/assetsDirectory in config/deepfreeze_backport/asset-loader.json or import with prepare_local_resources.py. Public automatic downloads are disabled pending policy review. No placeholder resources will be used.");
    }
    private LauncherAssetLocator(){}
}
