# Minecraft 26.3 port dependency update

This exact-26.3 port nests 13 Fabric API modules from **0.169.0+26.3**, retaining their upstream Apache-2.0 notices. Fabric Loader **0.20.1** (Apache-2.0), Fabric Loom **1.19.7** (MIT), NeoForge **26.3.0.119** (LGPL-2.1), ModDevGradle **2.0.150** (LGPL-2.1), Gradle **9.8.2** and Java **25** remain separately supplied loader/build/runtime components. Native SDL bindings come from the game runtime and are not shaded into this mod. Shut The Noise Up **1.0.17**, test modpacks and private QA instrumentation are never bundled.

Copyright (c) 2026 SmartStreamLabs. Eligible original mod source and ports are GPL-3.0-only. This grant excludes proprietary Minecraft code, assets, mappings, reference files and locally prepared resource caches. Existing third-party, Mojang and Microsoft notices remain applicable.

The following dependency audits are retained as historical evidence for their stated versions; they do not specify the 26.3 runtime.

# Minecraft 26.2 port dependency update

This port nests 13 Fabric API modules from **0.161.1+26.2**, each retaining its original Apache-2.0 license. The final module inventory is in `qa/port262/release-artifact-audit.json`. Fabric Loader **0.20.1** (Apache-2.0), Fabric Loom **1.19.7** (MIT), NeoForge **26.2.0.95** (LGPL-2.1), ModDevGradle **2.0.150** (LGPL-2.1) and Java **25** are separately supplied runtime/build components. Gradle **9.8.2** retains its wrapper notices. Shut The Noise Up **1.0.16** and both modpacks are private test inputs and are not bundled. Eligible SmartStreamLabs code remains **GPL-3.0-only**, including ports; proprietary Minecraft assets and private original-resource caches are excluded. Existing third-party and Mojang/Microsoft notices remain applicable.

The following 26.1 dependency inventory is historical and does not specify the 26.2 runtime.

# Minecraft 26.1 port dependency update

The Fabric binary nests the 13 required Fabric API modules from **0.145.1+26.1**. Their original Apache-2.0 notices remain inside each nested JAR. The exact module versions, licenses, and SHA-256 values are recorded in `qa/port261/release-artifact-audit-initial.json` at the project root. Fabric Loader 0.20.1 (Apache-2.0), Fabric Loom 1.19.7 (MIT), NeoForge 26.1.0.19-beta (LGPL-2.1), and ModDevGradle 2.0.150 (LGPL-2.1) are separately supplied build/loader components. Gradle 9.8.2 retains its Apache-2.0 wrapper notices. Java 25 is a separately installed runtime. Shut The Noise Up 1.0.6 and test modpacks are private QA inputs, never bundled.

GPL-3.0-only applies to eligible SmartStreamLabs source code and ports. No proprietary Minecraft code, assets, private cache, pack content, or QA instrumentation is included in the release mod. Copyright (c) 2026 SmartStreamLabs; Mojang/Microsoft and third-party rights remain unaffected.

The following original audit is retained as historical evidence, including its original dependency versions; its 1.20.1 and 1.21.1 version numbers do not describe the 26.1 runtime.

# Third-party notices and scope audit

## Minecraft 1.21.1 port additions

The Fabric binary nests the 13 required Fabric API modules from 0.116.19+1.21.1 under their original Apache-2.0 license. Each nested JAR retains its upstream LICENSE file and metadata. Exact module versions and hashes are recorded in the port QA inventory. They are separate licensed works, not relicensed under this project's GPL grant. Fabric Loader (Apache-2.0), Fabric Loom (MIT), NeoForge (LGPL-2.1-only), ModDevGradle (LGPL-2.1-only), Sponge Mixin (MIT) and MixinExtras (MIT) are independently supplied loader/build components. Shut The Noise Up (MIT) is a private test mod, never bundled in Deep Freeze.

The project GPL applies only to eligible SmartStreamLabs source code. Proprietary Minecraft assets, mappings, private reference files and local resource caches remain excluded from distributed artifacts.

Audit performed before selecting the scope of the GPL grant; license files were changed only for eligible SmartStreamLabs code. This is a provenance/dependency review, not certification of every dependency's compatibility with proprietary Minecraft.

Copyright (c) 2026 SmartStreamLabs applies to eligible original mod code. GPL-3.0-only does not replace third-party licenses or grant rights in original game works. See NOTICE.txt and LICENSE.txt.

## Included and separately supplied works

| Component | License / treatment |
|---|---|
| Eligible original SmartStreamLabs code, including standalone loader and future ports | GPL-3.0-only |
| Gradle wrapper scripts and JAR | Original Apache-2.0 headers and embedded META-INF/LICENSE retained verbatim; additional copy in licenses/Gradle-wrapper-LICENSE.txt. Not relicensed as project GPL code. |
| Forge 47.4.20 / runtime framework | Upstream LGPL 2.1 notice, with listed upstream component exceptions; separately installed, never shaded into this mod. https://github.com/MinecraftForge/MinecraftForge/blob/1.20.x/LICENSE.txt |
| ForgeGradle 6.0.54 build plugin | Upstream LGPL 2.1 text; build-time tool, not bundled. https://github.com/MinecraftForge/ForgeGradle/blob/FG_6.0/LICENSE |
| Gradle 8.14.2 build distribution | Apache-2.0 with its own dependency notices; not bundled as a distribution. https://github.com/gradle/gradle/blob/v8.14.2/LICENSE |
| Gson | Upstream Apache-2.0; Minecraft/Forge-provided library, not bundled. https://github.com/google/gson/blob/main/LICENSE |
| ASM in coremods / private QA agent tooling | Upstream BSD-style ASM license inspected; supplied by Forge, or kept in private QA inputs, never shaded into this mod. https://gitlab.ow2.org/asm/asm/-/blob/ASM_9_8/LICENSE.txt |
| Pillow, optional screenshot-analysis tooling | Installed package retains its own HPND/Pillow notices; optional developer tool, not mod runtime or bundled code. |
| Et Futurum Requiem / MCLib AssetDirector | Architectural research references, not dependencies and no imported source module found. No upstream code is relicensed by this project. Credits retained in CREDITS.md. |
| Minecraft, official mappings, original/decompiled references and protected data/assets | Separate Mojang/Microsoft and other owners' terms, outside this GPL grant. Private reference/cache directories and compatibility-mod inputs are excluded from delivery. https://www.minecraft.net/en-us/eula |
| Flurry recording / original game music | Rights of the original owners; Hyper Potions attribution preserved; not bundled. |

## Resolved compile/runtime dependency inventory

The actual Gradle compile classpath resolves 113 artifacts, including the provided game/Forge stack and transitive libraries. All were checked for available cached POM license declarations and embedded license/notice paths. Public POM fallbacks were also attempted. Some POMs inherit licenses or omit declarations; **incomplete metadata is explicitly marked below, not treated as permission to relicense or bundle**. Original embedded notices remain inside their separate dependencies. See qa/licensing/dependency-licenses.json and qa/licensing/sources.json for the machine-readable evidence.

No dependency library, wrapper, decompiled Minecraft class, original image/audio or private cache is embedded in the production mod JAR. Build scripts declare Forge as the sole direct game dependency, with no shading/jarJar additions. The built mod has only its own com/smartstreamlabs classes. This audit found no imported incompatible third-party source module in the shipped implementation; it cannot establish authorship by mechanical scanning alone or grant rights owned by others.

| Coordinate | Available license evidence | Distribution |
|---|---|---|
| `net.minecraftforge:forge:1.20.1-47.4.20_mapped_official_1.20.1` | Forge LGPL-2.1 terms plus separately licensed Minecraft in the mapped development artifact; not project GPL code | Separate; not bundled/relicensed |
| `net.minecraft:client:1.20.1` | Proprietary Minecraft / Mojang Microsoft terms; not GPL | Separate; not bundled/relicensed |
| `net.minecraftforge:fmlloader:1.20.1-47.4.20` | LGPL 2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:JarJarSelector:0.3.19` | LGPL 2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:JarJarMetadata:0.3.19` | LGPL 2.1 | Separate; not bundled/relicensed |
| `com.google.guava:guava:31.1-jre` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.google.code.findbugs:jsr305:3.0.2` | The Apache Software License, Version 2.0 | Separate; not bundled/relicensed |
| `ca.weblite:java-objc-bridge:1.1` | Apache License, Version 2.0 | Separate; not bundled/relicensed |
| `net.minecraftforge:forgespi:7.0.1` | LGPLv2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:mergetool:1.1.5` | LGPLv2.1 | Separate; not bundled/relicensed |
| `org.jetbrains:annotations:24.0.1` | The Apache Software License, Version 2.0 | Separate; not bundled/relicensed |
| `cpw.mods:securejarhandler:2.1.10` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `net.minecraftforge:coremods:5.2.4` | LGPLv2.1 | Separate; not bundled/relicensed |
| `cpw.mods:modlauncher:10.0.9` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.openjdk.nashorn:nashorn-core:15.4` | GPL v2 with the Classpath exception | Separate; not bundled/relicensed |
| `org.ow2.asm:asm-commons:9.9.1` | BSD-3-Clause | Separate; not bundled/relicensed |
| `org.ow2.asm:asm-util:9.9.1` | BSD-3-Clause | Separate; not bundled/relicensed |
| `org.ow2.asm:asm-analysis:9.9.1` | BSD-3-Clause | Separate; not bundled/relicensed |
| `org.ow2.asm:asm-tree:9.9.1` | BSD-3-Clause | Separate; not bundled/relicensed |
| `org.ow2.asm:asm:9.9.1` | BSD-3-Clause | Separate; not bundled/relicensed |
| `net.minecraftforge:accesstransformers:8.0.4` | MIT | Separate; not bundled/relicensed |
| `org.antlr:antlr4:4.9.1` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.antlr:antlr4-runtime:4.9.1` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `net.minecraftforge:fmlcore:1.20.1-47.4.20` | LGPL 2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:eventbus:6.2.33` | LGPLv2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:unsafe:0.2.0` | LGPLv2.1 | Separate; not bundled/relicensed |
| `com.electronwill.night-config:toml:3.6.4` | GNU Lesser General Public License v3.0 | Separate; not bundled/relicensed |
| `com.electronwill.night-config:core:3.6.4` | GNU Lesser General Public License v3.0 | Separate; not bundled/relicensed |
| `org.apache.maven:maven-artifact:3.8.5` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `net.jodah:typetools:0.6.3` | Apache License, Version 2.0 | Separate; not bundled/relicensed |
| `net.minecrell:terminalconsoleappender:1.2.0` | MIT License | Separate; not bundled/relicensed |
| `org.jline:jline-reader:3.12.1` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.jline:jline-terminal:3.12.1` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.spongepowered:mixin:0.8.5` | MIT license | Separate; not bundled/relicensed |
| `cpw.mods:bootstraplauncher:1.1.2` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `net.minecraftforge:JarJarFileSystems:0.3.19` | LGPL 2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:fmlearlydisplay:1.20.1-47.4.20` | LGPL 2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:javafmllanguage:1.20.1-47.4.20` | LGPL 2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:lowcodelanguage:1.20.1-47.4.20` | LGPL 2.1 | Separate; not bundled/relicensed |
| `net.minecraftforge:mclanguage:1.20.1-47.4.20` | LGPL 2.1 | Separate; not bundled/relicensed |
| `com.github.oshi:oshi-core:6.2.2` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.google.code.gson:gson:2.10` | Apache-2.0 | Separate; not bundled/relicensed |
| `com.google.guava:failureaccess:1.0.1` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.ibm.icu:icu4j:71.1` | Unicode/ICU License | Separate; not bundled/relicensed |
| `com.mojang:authlib:4.0.43` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.mojang:blocklist:1.0.10` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.mojang:brigadier:1.1.8` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.mojang:datafixerupper:6.0.8` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.mojang:logging:1.1.1` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.mojang:patchy:2.2.10` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `com.mojang:text2speech:1.17.9` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.apache.httpcomponents:httpclient:4.5.13` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `commons-codec:commons-codec:1.15` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `commons-io:commons-io:2.11.0` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `commons-logging:commons-logging:1.2` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `io.netty:netty-handler:4.1.82.Final` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `io.netty:netty-codec:4.1.82.Final` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `io.netty:netty-transport-classes-epoll:4.1.82.Final` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `io.netty:netty-transport-native-unix-common:4.1.82.Final` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `io.netty:netty-transport:4.1.82.Final` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `io.netty:netty-buffer:4.1.82.Final` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `io.netty:netty-resolver:4.1.82.Final` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `io.netty:netty-common:4.1.82.Final` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `it.unimi.dsi:fastutil:8.5.9` | Apache License, Version 2.0 | Separate; not bundled/relicensed |
| `net.java.dev.jna:jna-platform:5.12.1` | LGPL-2.1-or-later; Apache-2.0 | Separate; not bundled/relicensed |
| `net.java.dev.jna:jna:5.12.1` | LGPL-2.1-or-later; Apache-2.0 | Separate; not bundled/relicensed |
| `net.sf.jopt-simple:jopt-simple:5.0.4` | The MIT License | Separate; not bundled/relicensed |
| `org.apache.commons:commons-compress:1.21` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `org.apache.commons:commons-lang3:3.12.0` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `org.apache.httpcomponents:httpcore:4.4.15` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `org.apache.logging.log4j:log4j-core:2.19.0` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `org.apache.logging.log4j:log4j-slf4j2-impl:2.19.0` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `org.apache.logging.log4j:log4j-api:2.19.0` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `org.joml:joml:1.10.5` | MIT License | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-glfw:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-glfw:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-glfw:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-glfw:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-jemalloc:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-jemalloc:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-jemalloc:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-jemalloc:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-openal:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-openal:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-openal:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-openal:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-opengl:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-opengl:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-opengl:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-opengl:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-stb:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-stb:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-stb:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-stb:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-tinyfd:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-tinyfd:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-tinyfd:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl-tinyfd:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl:3.3.1` | BSD | Separate; not bundled/relicensed |
| `org.lwjgl:lwjgl:3.3.1` | BSD | Separate; not bundled/relicensed |
| `com.machinezoo.noexception:noexception:1.7.1` | Apache License 2.0 | Separate; not bundled/relicensed |
| `org.slf4j:slf4j-api:2.0.1` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.codehaus.plexus:plexus-utils:3.3.0` | Apache-2.0 (see embedded notices for additional included components) | Separate; not bundled/relicensed |
| `com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.checkerframework:checker-qual:3.12.0` | The MIT License | Separate; not bundled/relicensed |
| `com.google.errorprone:error_prone_annotations:2.11.0` | Apache 2.0 | Separate; not bundled/relicensed |
| `com.google.j2objc:j2objc-annotations:1.3` | The Apache Software License, Version 2.0 | Separate; not bundled/relicensed |
| `org.antlr:ST4:4.3` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.antlr:antlr-runtime:3.5.2` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |
| `org.abego.treelayout:org.abego.treelayout.core:1.0.3` | BSD 3-Clause "New" or "Revised" License (BSD-3-Clause) | Separate; not bundled/relicensed |
| `org.glassfish:javax.json:1.0.4` | Incomplete metadata — license not confirmed; see original supplier terms | Separate; not bundled/relicensed |

## Source and redistribution boundary

The GPL applies only to eligible original mod code, not proprietary Minecraft source/assets or protected reference-derived game content. Such exclusions identify works the project does not own; they are not extra restrictions on GPL-covered code. Preserve existing upstream copyright notices. No linking exception is added, no automatic-download permission is inferred, and no public platform approval is claimed.

When distributing GPL-covered binaries, supply corresponding source in accordance with GPL v3. Distribute only the eligible project/build sources and appropriate notices; do not include .reference, run, private resource ZIPs, proprietary game JARs, decompiled game sources, downloaded mods or account data. Check any future newly imported code/dependency separately before shipping it. All current/future ports retain GPL-3.0-only for eligible code.
