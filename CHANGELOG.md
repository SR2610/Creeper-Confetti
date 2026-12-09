# Changelog

All notable changes to **Creeper Confetti** will be documented in this file.

## [Unreleased]

### Added

- Server-side-only **Spigot / Paper / Purpur / Folia** plugin (`spigot` subproject) compatible with vanilla clients on Minecraft `1.21+` and `26.x`.
- Plugin configuration (`config.yml`) with `confettiChance`, `cheerChance`, `damagePlayers`, `cheerSound` (vanilla fallback or custom resource pack key), `twinkleSound`, `detonateDelayTicks`, `disabledWorlds`, and `colorCombos`.
- Admin commands `/creeperconfetti info`, `/creeperconfetti reload`, and `/creeperconfetti set` with permissions and tab completion.

## [5.3.0] - 2026-12-09

### Changed

- Updated to Minecraft `26.4` (NeoForge `26.4.0.4-beta`, NeoForm `26.4-1`, Fabric API `0.169.3+26.4`, ModDevGradle `2.0.150`).

## [5.2.1] - 2026-12-05

### Changed

- Updated NeoForge config color picker screen for Minecraft `26.4` GUI extraction API changes.

### Added

- Registered NeoForge's built-in in-game `ConfigurationScreen` with an interactive color combo picker for editing confetti colors from the Mods menu.

### Changed

- Updated to Minecraft `26.3` (NeoForge `26.3.0.119`, NeoForm `26.3-1`, Fabric API `0.169.0+26.3`).
- Replaced deprecated `logoFile` with `bannerFile` in `neoforge.mods.toml`.

## [5.1.0] - 2026-12-04

### Added

- Shared GameTest suite for both Fabric and NeoForge covering confetti block preservation, mob safety, `damagePlayers`, `confettiChance=0` vanilla fallback, firework generation, and sound registration.

### Changed

- Updated to Minecraft `26.2` (NeoForge `26.2.0.95`, NeoForm `26.2-2`, Fabric API `0.161.1+26.2`).

## [5.0.2] - 2026-12-04

- Fix Release Action

## [5.0.1] - 2026-12-04

### Changed

- Updated Fabric Loader (`0.20.1`), Fabric API (`0.155.3+26.1.2`), Fabric Loom (`1.19.7`), NeoForge (`26.1.2.130`), ModDevGradle (`2.0.149`), and Gradle (`9.9.3`).
- Streamlined GitHub Actions CI and release publishing for GitHub Releases, Modrinth, and CurseForge.

## [5.0.0]

### Added

- Unified MultiLoader workspace supporting both **Fabric** and **NeoForge** for Minecraft `26.1.2`.
- Dynamic server-to-client syncing for `confettiChance` and `damagePlayers` configuration values.
- Automated GameTests for both Fabric and NeoForge.
