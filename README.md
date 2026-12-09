# Creeper Confetti

A modern Minecraft mod & server plugin that replaces destructive creeper explosions with a colorful burst of confetti, customizable sounds, and complete safety for your builds!

Available for **NeoForge**, **Fabric**, and **Spigot / Paper / Purpur / Folia** (server-side only, vanilla clients supported) via a unified Gradle workspace.

## Features

- **Block Safety**: Blocks are preserved perfectly instead of being destroyed by creeper explosions.
- **Visual Burst**: Creeper explosions create a spectacular confetti effect when they explode (with a creeper-shaped burst for charged creepers).
- **Customizable Damage**: Control whether confetti explosions still damage players.
- **Dynamic Server-to-Client Syncing** (Fabric / NeoForge): Server-defined settings for `confettiChance` and `damagePlayers` automatically synchronize down to connecting clients.
- **Server-Side-Only Plugin** (Spigot / Paper / Purpur / Folia): Works with completely unmodified vanilla clients (`1.21+` through `26.x`).

## Configuration

The mod and plugin share the following core options:

- `confettiChance` (0 - 100): The percentage chance a creeper will explode into confetti. Default: `100`.
- `cheerChance` (0 - 100): The percentage chance a confetti explosion will also trigger a cheer sound. Default: `5`.
- `damagePlayers` (true / false): If true, confetti explosions still damage players/entities without breaking blocks. Default: `false`.
- `colorCombos`: List of hex color palettes randomly chosen for confetti bursts.

### Additional Plugin Options (`config.yml` on Spigot / Paper)

- `cheerSound`: Vanilla sound key played when `cheerChance` triggers (default: `"entity.player.levelup"`, or set to `"creeperconfetti:confetti"` if using a server resource pack; leave empty to disable).
- `twinkleSound`: Optional extra sound key played on every confetti explosion (default: `""`, since the firework burst already plays the vanilla blast and twinkle sounds).
- `detonateDelayTicks`: Ticks to wait before detonating the spawned firework (default: `0`; set to `1` if players on plain Spigot or high-latency connections occasionally miss the particle burst).
- `disabledWorlds`: Case-insensitive list of world names where creepers use normal vanilla explosions.

### Plugin Commands & Permissions (Spigot / Paper)

| Command | Description | Permission (default: `op`) |
| :--- | :--- | :--- |
| `/creeperconfetti info` | Show current configuration values | `creeperconfetti.info` |
| `/creeperconfetti reload` | Reload `config.yml` from disk | `creeperconfetti.reload` |
| `/creeperconfetti set <confettiChance\|cheerChance\|damagePlayers> <value>` | Update and save a setting in-game | `creeperconfetti.set` |

Grant `creeperconfetti.admin` to give access to all three subcommands.

## Project Structure

This project uses a MultiLoader Gradle setup:

- `common`: The core source code compiled against the vanilla game, including shared logic for handling creeper explosions.
- `fabric`: Loader-specific registration, entrypoints, and server-to-client config syncing for Fabric.
- `neoforge`: Loader-specific registration and configuration for NeoForge.
- `spigot`: Server-side-only plugin for Spigot, Paper, Purpur, and Folia (`1.21+` and `26.x`).

## Developing & Building

### Prerequisites

- Java 25 or higher

### Building

To build all platforms (Fabric, NeoForge, and Spigot/Paper), run:

```bash
./gradlew build
```

The output jars will be generated under `fabric/build/libs`, `neoforge/build/libs`, and `spigot/build/libs`.
