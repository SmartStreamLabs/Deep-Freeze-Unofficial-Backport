package com.smartstreamlabs.deepfreeze.qa;
import com.google.gson.*;
import com.smartstreamlabs.deepfreeze.assets.VanillaAssetLoader;
import java.nio.file.*;
import java.util.*;
/** Separate disposable JVM for actual interrupted-preparation tests. */
public final class AssetPreparationWorker {
 public static void main(String[] args)throws Exception{
  var plan=JsonParser.parseString(Files.readString(Path.of(args[1]))).getAsJsonObject();List<String> blocks=new ArrayList<>(),sounds=new ArrayList<>();
  for(var v:plan.getAsJsonArray("blocks"))blocks.add(v.getAsString());for(var v:plan.getAsJsonArray("sounds"))sounds.add(v.getAsString());
  System.out.println(VanillaAssetLoader.prepare(Path.of(args[0]),blocks,sounds));
 }
}
