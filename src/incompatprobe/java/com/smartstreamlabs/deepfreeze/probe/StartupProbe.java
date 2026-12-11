package com.smartstreamlabs.deepfreeze.probe;
import java.nio.file.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
/** Excluded QA sentinel: proves constructor phase and registration phase separately. */
@Mod("df_startup_probe")
public final class StartupProbe {
 public StartupProbe(){
  write("startup-probe-constructed");
  FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterEvent event)->write("startup-probe-register-event"));
 }
 private static void write(String name){try{Files.writeString(Path.of(name),"reached\n");}catch(java.io.IOException e){throw new RuntimeException(e);}}
}
