package com.smartstreamlabs.deepfreeze.registry;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Reuse only IDs verified by bootstrapping the official final 26.2 release.
 * Other existing entries remain fatal conflicts; this never overrides a value.
 */
public final class NativeContent262 {
    private static final Set<String> VERIFIED = new HashSet<>();
    static {
        try (var stream = NativeContent262.class.getResourceAsStream(
                "/data/deepfreeze_backport/native_registry_reuse_26_2.json")) {
            if (stream == null) throw new IllegalStateException("Missing verified native ID inventory");
            for (var entry : JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonArray()) {
                var row = entry.getAsJsonObject();
                VERIFIED.add(row.get("registry").getAsString()+"/"+row.get("new").getAsString());
            }
        } catch (java.io.IOException error) { throw new ExceptionInInitializerError(error); }
    }
    public static Holder<?> find(Identifier registry, Identifier id) {
        if (!VERIFIED.contains(registry+"/"+id)) return null;
        var target = BuiltInRegistries.REGISTRY.getValue(registry);
        if (target == null) throw new IllegalStateException("Missing verified native registry "+registry);
        return target.get(id).orElseThrow(() -> new IllegalStateException("Missing verified native entry "+registry+" / "+id));
    }
    public static boolean nativeData(Identifier file) {
        return file.getNamespace().equals("minecraft") && Set.of(
                "damage_type/sulfur_cube_hot.json", "loot_table/entities/sulfur_cube.json").contains(file.getPath());
    }
    private NativeContent262() {}
}
