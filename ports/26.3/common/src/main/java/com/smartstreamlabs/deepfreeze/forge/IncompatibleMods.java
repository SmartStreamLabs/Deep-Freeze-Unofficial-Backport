package com.smartstreamlabs.deepfreeze.forge;

import com.mojang.logging.LogUtils;
import com.smartstreamlabs.deepfreeze.common.IncompatibilityPolicy;
import net.neoforged.fml.loading.LoadingModList;

/** Invoked at the entry of vanilla Main.main, before Minecraft construction or
 * Forge mod construction/registration. Returning true makes Main return normally.
 * No Minecraft, mod registry, client-renderer or asset-loader initialization here. */
public final class IncompatibleMods {
    private static boolean present() {
        return LoadingModList.get().getModFileById(IncompatibilityPolicy.VANILLA_BACKPORT_ID)!=null;
    }
    public static boolean client() {
        if(!present())return false;
        LogUtils.getLogger().warn("DEEPFREEZE_INCOMPATIBLE_STARTUP_BLOCKED\n{}",IncompatibilityPolicy.MESSAGE);
        com.smartstreamlabs.deepfreeze.client.startup.IncompatibilityWindow.show();
        LogUtils.getLogger().info("DEEPFREEZE_INCOMPATIBLE_EXIT normal return from client entrypoint");
        return true;
    }
    public static boolean server() {
        if(!present())return false;
        LogUtils.getLogger().error("DEEPFREEZE_INCOMPATIBLE_STARTUP_BLOCKED\n{}",IncompatibilityPolicy.MESSAGE);
        LogUtils.getLogger().info("Deep Freeze: server startup cancelled before mod initialization; no world opened.");
        // FML 12 requires a server thread after Main returns and otherwise
        // reports an unexpected FatalStartupException. This rejected path has
        // not opened a world or initialized mods: exit the dedicated JVM
        // normally, allowing its shutdown hooks to flush the diagnostic.
        LogUtils.getLogger().info("DEEPFREEZE_INCOMPATIBLE_EXIT normal dedicated startup exit (0)");
        System.exit(0);
        return true;
    }
    private IncompatibleMods(){}
}
