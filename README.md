# Cantonese Delight / 粤菜乐事

Minecraft 1.21.1 · Architectury · Fabric + NeoForge · Farmer's Delight addon.

Current milestone: Gate 1 bootstrap and dependency validation. Gameplay authority: [V1 specification](docs/CANTONESE_DELIGHT_V1_SPEC.md). Gameplay systems have not been implemented.

## Build

Use a **Java 21 JDK** for Gradle and compilation (tested: Amazon Corretto 21.0.5.11.1). Set `JAVA_HOME` / `JAVA21_HOME` locally; no machine-specific JDK path is checked in.

```powershell
$env:JAVA21_HOME = 'C:/path/to/jdk-21'
./tools/gradle21.ps1 clean build verifyPinnedModArtifacts
```

On Linux/macOS set `JAVA_HOME` to JDK 21 and run `./gradlew clean build verifyPinnedModArtifacts`. Windows users with an existing single HTTP system proxy can pass `-UseSystemProxy` to `tools/gradle21.ps1`; this does not change or save system settings.

Outputs (exclude `-dev` / `-sources` files when installing):

- `fabric/build/libs/cantonesedelight-fabric-0.1.0-gate1.jar`
- `neoforge/build/libs/cantonesedelight-neoforge-0.1.0-gate1.jar`

Dependencies are resolved by explicit Maven coordinates. Do not vendor Minecraft, Loader, API or FD JARs. User-provided `1.21.1-*/` installations, `.tools/`, build caches and game run directories are ignored.

## Isolated Gate 1 probes

`src/audit/` is included **only** with `-Pgate1Audit`. That build is a test artifact, not a distributable. It registers no Cantonese Delight gameplay items. Temporary honey-bottle/sugar recipes and a gated furnace Mixin test technical behavior, then restore the recipe manager. Use only disposable test worlds: the probes operate at `(0, 100, 0)` and clear item entities within three blocks.

After reviewing and accepting the Minecraft EULA:

```powershell
./tools/Prepare-AuditServers.ps1 -AcceptMinecraftEula
./tools/gradle21.ps1 -Pgate1Audit :fabric:runServer :neoforge:runServer
```

Success requires both `GATE1 SERVER AUDIT SUCCESS` log markers and exit code 0. Client probes built with `-Pgate1Audit build` can be tested against existing installations using `tools/Start-LocalClient.ps1`; supply `-Environment`, `-ModJar`, and optionally `-MinecraftRoot` / `-JavaHome`. They use a development identity without reading account files, dismiss initial accessibility onboarding in memory, verify the title screen, and exit. Move the injected `mods/cantonesedelight-gate1-audit.jar` out afterwards.

Always rebuild **without** `-Pgate1Audit` before distribution. Gate 1 evidence, known limitations and dependency versions are recorded in [the validation report](docs/GATE1_VALIDATION.md).
