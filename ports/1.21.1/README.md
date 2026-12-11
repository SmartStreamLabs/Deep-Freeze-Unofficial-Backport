# Deep Freeze — Minecraft 1.21.1

SmartStreamLabs · `deepfreeze_backport` · **0.5.8-rc.4** · Java **21**

Build from this directory with `.\gradlew.bat buildAll` on Windows or `./gradlew buildAll`
on Linux/macOS. Fabric and NeoForge produce separate JARs in `<loader>/build/libs`.
Install only the matching loader artifact. Use the exact target in the loader metadata.

Shared source and tests are retained. Optional client QA needs separate private inputs.
Clients need verified local 26.4 resources or a prepared private Vanilla Asset Loader cache.
Game assets, runtime logs, caches and test worlds are not included.

See the [repository README](../../README.md) for all targets, build/resource requirements
and limits. Preserve LICENSE.txt, NOTICE.txt and THIRD_PARTY_NOTICES.md. Eligible original
code is GPL-3.0-only; proprietary Minecraft content retains its owners’ rights.
