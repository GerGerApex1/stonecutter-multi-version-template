# Multi-Version Minecraft Mod Template

A batteries-included, multi-version, multi-loader Minecraft mod template modeled on [ServerFlared](https://github.com/GerGerApex1/serverflared) and powered by [Stonecutter](https://stonecutter.kikugie.dev/) + Essential Loom + JvmDowngrader.

Supports **Minecraft 1.8.9 through 26.4** across **Fabric**, **Forge**, and **NeoForge** from a single shared codebase, with `gradle.properties` toggles for loaders, version eras, environment side (`both` / `client` / `server`), and Mixins.

---

## Features

- **29 Ready-to-Build Targets (`1.8.9` – `26.4`)**:
  - **Legacy Forge (`1.8.9` – `1.12`)**: MCP mappings, Pack200 support, `CommandBase` adapters (`1.8.9`, `1.9–1.10`, `1.11–1.12`).
  - **Modern Obfuscated (`1.14.4` – `1.21.1`)**: Official Mojang mappings across Forge (`1.14.4–1.21.1`), Fabric (`1.16.5–1.21.1`), and NeoForge (`1.20.2–1.21.1`) with automatic JVM bytecode downgrading via `jvmdowngrader`.
  - **Unobfuscated Java 25 (`26.1` – `26.4`)**: Deobfuscated builds across Fabric (`26.1–26.4`) and NeoForge (`26.1–26.4`).
- **Declarative `gradle.properties` Toggles**:
  - Enable/disable individual loaders (`enable.fabric`, `enable.forge`, `enable.neoforge`), version eras (`enable.legacy_forge`, `enable.modern_obfuscated`, `enable.deobfuscated`), or pin specific versions (`enabled.versions=1.21.1,26.4`).
  - Switch between universal (`mod.environment=both`), client-only (`client`), or server-only (`server`) builds and toggle Mixins (`enable.mixins=true`).
- **Shared `common` Core**:
  - Generated `BuildConstants` from `gradle.properties`.
  - Cross-version `ModLogger` (`SLF4J` -> `Log4j2` -> `JUL` automatic detection for `1.8.9`–`26.4`).
  - `Platform` abstraction (`ModPlatformInstance.xplat()`) & common client/server lifecycle hooks (`ModTemplate`).
  - Cross-version `CommandSenderAdapter` with Brigadier (`1.14.4–26.4`) and `CommandBase` (`1.8.9–1.12`), clickable URLs, copy-to-clipboard components, and reflection-based **LuckPerms** + **Fabric Permissions API** integration.
  - Shaded Jackson + SnakeYAML configuration system (`ConfigManager`, `YamlHandler`) with automatic YAML comment generation via `@Comment`.
- **Universal Mixin Support**:
  - Pre-wired `modtemplate.mixins.json` with common (`ExampleMixin`) and client (`ExampleClientMixin`) examples.
- **CI/CD Ready**:
  - Dynamic GitHub Actions matrix (`.github/workflows/build_reusable.yml`) that automatically respects your `gradle.properties` toggles, plus automated GitHub Releases, `git-cliff` changelogs, Modrinth, and CurseForge publishing.

---

## Quick Start

### 1. Initialize Your Mod Identity

Run the initializer script from the repository root to rename the package, mod ID, display name, Mixin config, and Access Widener files in one step:

**PowerShell (Windows):**
```powershell
.\scripts\init-template.ps1 -Group "me.yourname" -ModId "mymod" -ModName "MyMod" -Author "YourName"
```

**Bash (Linux / macOS / Git Bash):**
```bash
./scripts/init-template.sh me.yourname mymod "MyMod" "YourName"
```

### 2. Configure Toggles in `gradle.properties`

```properties
# Loaders
enable.fabric=true
enable.forge=true
enable.neoforge=true

# Version eras
enable.legacy_forge=true
enable.modern_obfuscated=true
enable.deobfuscated=true

# Optional filter (leave empty for all versions in enabled eras)
enabled.versions=

# Environment ("both", "client", or "server") & Mixins
mod.environment=both
enable.mixins=true
```

### 3. Build Targets

```bash
# Build a single target and collect jars into build/libs/<version>/
./gradlew :modloaders:1.21.1-fabric:buildAndCollect

# Build a 26.4 Java 25 target
./gradlew :modloaders:26.4-fabric:buildAndCollect

# Build a legacy 1.8.9 Forge target
./gradlew :modloaders:1.8.9-forge:buildAndCollect

# Build all enabled targets
./gradlew build
```

---

## Repository Layout

```text
├── build-logic/                 # 'mod-platform' Gradle convention plugin (Loom, Shadow, JvmDowngrader, ModPublish)
├── common/                      # Platform-agnostic Java 8+ core (Platform API, lifecycle, commands, YAML @Comment config)
├── modloaders/                  # Stonecutter multi-version sources & loader buildscripts
│   ├── build.fabric.gradle.kts
│   ├── build.forge.gradle.kts
│   ├── build.neoforge.gradle.kts
│   ├── build.deobfuscated.gradle.kts
│   ├── stonecutter.gradle.kts
│   ├── stonecutter.properties.toml
│   ├── src/main/java/           # Preprocessed entrypoints, Brigadier/Legacy commands, and Mixins
│   ├── src/main/resources/      # Metadata templates (fabric.mod.json, mods.toml, neoforge.mods.toml, *.mixins.json, AWs/ATs)
│   └── versions/                # Per-target Stonecutter nodes (1.8.9-forge .. 26.4-neoforge)
├── scripts/                     # Template initializer & CI/pre-commit helper scripts
└── .github/workflows/           # Grouped matrix CI build & Modrinth/CurseForge/GitHub release pipelines
```

---

## Supported Version Matrix

| Minecraft Version | Fabric | Forge | NeoForge | Java Target | Build Script |
| :--- | :---: | :---: | :---: | :---: | :--- |
| `1.8.9`, `1.9`, `1.10`, `1.11`, `1.12` | — | Yes | — | Java 8 | `build.forge.gradle.kts` |
| `1.14.4`, `1.15.2` | — | Yes | — | Java 8 | `build.forge.gradle.kts` |
| `1.16.5` | Yes | Yes | — | Java 8 | `build.<loader>.gradle.kts` |
| `1.17.1` | Yes | Yes | — | Java 16 | `build.<loader>.gradle.kts` |
| `1.18.2`, `1.19.2`, `1.20.2` | Yes | Yes | `1.20.2` | Java 17 | `build.<loader>.gradle.kts` |
| `1.21.1` | Yes | Yes | Yes | Java 21 | `build.<loader>.gradle.kts` |
| `26.1`, `26.2`, `26.3`, `26.4` | Yes | — | Yes | Java 25 | `build.deobfuscated.gradle.kts` |

---

## Stonecutter Active Version Switching

Stonecutter highlights and compiles against one active version in your IDE at a time (stored in `modloaders/.sc_active_version`, defaulting to `1.21.1-fabric`):

```bash
# Switch the active IDE version
./gradlew "Set active project to 26.4-fabric"

# Reset back to the VCS version before committing
./gradlew "Reset active project"
```
