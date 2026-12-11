package com.smartstreamlabs.deepfreeze.client.startup;

import java.nio.file.Files;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.EarlyLoadingScreenController;

/** 26.3 window lifecycle adapter; existing warning layout and policy retained. */
public final class IncompatibilityWindow {
    public static void show() {
        var early=EarlyLoadingScreenController.current();
        if(early!=null){early.stopEventPolling();early.close();}
        SdlIncompatibilityRenderer.show(guiScale());
    }
    private static int guiScale() {
        // Options are not initialized at this stage. Read only the existing user's
        // scale preference once; never create or change an options/config file.
        var path=FMLPaths.GAMEDIR.get().resolve("options.txt");
        if(Files.isRegularFile(path))try(var lines=Files.lines(path)) {
            return lines.filter(s->s.startsWith("guiScale:")).map(s->s.substring(9)).mapToInt(Integer::parseInt).findFirst().orElse(0);
        } catch(java.io.IOException|NumberFormatException ignored) {return 0;}
        return 0;
    }
    private IncompatibilityWindow(){}
}
