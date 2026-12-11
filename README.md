# Deep Freeze — Unofficial Backport

Brings Minecraft’s Deep Freeze update to older versions, with blocks, mobs, items and Ice Caves.

By **SmartStreamLabs** · Mod ID: `deepfreeze_backport` · **GPL-3.0-only**

## Versions and source

| Minecraft | Loader | Directory | Java | Mod version |
|---|---|---|---|---|
| 1.20.1 | Forge | repository root | 17 | 0.5.8-rc.4 |
| 1.21.1 | Fabric / NeoForge | `ports/1.21.1` | 21 | 0.5.8-rc.4 |
| exact 26.1 | Fabric / NeoForge | `ports/26.1` | 25 | 0.5.9-rc.2 |
| exact 26.2 | Fabric / NeoForge | `ports/26.2` | 25 | 0.5.10-rc.1 |
| exact 26.3 | Fabric / NeoForge | `ports/26.3` | 25 | 0.5.11-rc.1 |

## Build

Use the matching Java version and the Gradle wrapper in the target directory:

```powershell
cd ports/26.3
.\gradlew.bat buildAll
```

For Forge 1.20.1, run `.\gradlew.bat build` from the repository root instead.
On Linux/macOS, make `gradlew` executable and use `./gradlew`.
Outputs appear under each loader’s `build/libs`. Install only the matching loader JAR.
The first build downloads the usual separately licensed build dependencies.

Gameplay tests and required fixtures remain with the source. Optional client/modpack QA
requires separately prepared local references and test dependencies, which are not included.

## Resources and compatibility

Clients need a verified local Minecraft 26.4 installation or a previously prepared private
Vanilla Asset Loader cache. Original game textures, models, audio, game JARs and private caches
are not distributed. Public automatic asset downloads remain disabled. Dedicated servers do
not need client art. Do not combine this mod with Vanilla Backport due to registry conflicts.

Testing covers finite, pinned configurations; it is not a guarantee for every modpack or exact
26.4 world-generation identity. The tested Fractured Horizons pack has dedicated-server
problems that also occur without Deep Freeze.

## License and credits

Eligible original source is GPL-3.0-only, copyright (c) 2026 SmartStreamLabs.
See [LICENSE.txt](LICENSE.txt), [NOTICE.txt](NOTICE.txt), [CREDITS.md](CREDITS.md) and
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). Third-party works and proprietary Minecraft
content retain their owners’ rights and are not relicensed by this project.

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
