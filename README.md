# HyperDeath

HyperDeath is a **platform-agnostic / version-agnostic** death-management core with a fully working **Bukkit-family** implementation (Spigot/Paper/Purpur/Folia-compatible where API allows) targeting **Minecraft 1.8 through 26.3**.

It is designed to manage the *client-visible* death flow from the server side:

- **AUTO_RESPAWN**: lets vanilla death happen, then respawns the player instantly (skips the "stuck on death screen" experience).
- **CANCEL_DAMAGE**: intercepts lethal damage and runs a custom death flow (no vanilla death screen), then restores/teleports the player based on config.
- **VANILLA**: disables HyperDeath handling.

## Modules

| Module | Status | Notes |
|---|---|---|
| `common` | ✅ Complete | Platform-agnostic core, config model, YAML-subset loader (no SnakeYAML dependency). |
| `bukkit` | ✅ Complete | Bukkit plugin (1.8–26.3). Uses Bukkit API + reflection for cross-version behavior. Optional PacketEvents soft-depend. |
| `sponge` | ✅ Adapter | Sponge API 8 adapter wired to the shared core/config (extend death hooks per your target API). |
| `fabric` | ✅ Skeleton adapter | Shared core wiring; add Fabric Loom + Fabric events for a production mod. |
| `forge` | ✅ Skeleton adapter | Shared core wiring; add Forge/NeoForge toolchain + events for a production mod. |

## Why it works across 1.8–26.3 (Bukkit)

- Compiles against **Spigot API 1.8.8** (Java 8 bytecode) for maximum backward compatibility.
- Uses reflection for version-sensitive calls (titles, action bar, respawn, max health attribute path).
- Uses a **dependency-free config parser** (simple YAML subset) so config loading is not tied to platform YAML library differences.
- PacketEvents is optional (`softdepend`) for packet-level integrations when present.

## Build

Requirements: JDK 8+ (JDK 21 works; project emits Java 8 bytecode), Gradle.

```bash
gradle :common:build :bukkit:build
```

Output jar:

- `bukkit/build/libs/HyperDeath-Bukkit-1.0.0.jar`

Build all modules:

```bash
gradle build
```

## Install (Bukkit-family)

1. Put `HyperDeath-Bukkit-1.0.0.jar` into your server `plugins/` folder.
2. (Optional) Install [PacketEvents](https://modrinth.com/plugin/packetevents) if you want packet-level hook detection/support.
3. Start the server.
4. Edit `plugins/HyperDeath/config.yml` and run `/hyperdeath reload`.

## Commands & Permissions

- `/hyperdeath info` — show current mode/settings (`hyperdeath.admin`)
- `/hyperdeath reload` — reload config (`hyperdeath.admin`)
- `hyperdeath.exempt` — player is not handled by HyperDeath (default: false)

## Configuration

`config.yml` is generated on first run:

```yml
enabled: true

death:
  # AUTO_RESPAWN: allow vanilla death then respawn instantly.
  # CANCEL_DAMAGE: cancel lethal damage and run a custom death flow (no death screen).
  # VANILLA: do nothing.
  mode: AUTO_RESPAWN
  bypass-death-screen: true
  respawn-delay-ticks: 1
  respawn-health: 20.0
  respawn-food-level: 20
  respawn-saturation: 5.0
  keep-inventory: false
  keep-experience: false
  clear-drops: false

respawn:
  # BED | WORLD_SPAWN | LOCATION | DEATH_LOCATION
  location-mode: BED
  world: ""
  x: 0.0
  y: 64.0
  z: 0.0
  yaw: 0.0
  pitch: 0.0

effects:
  clear-potion-effects: false
  clear-fire: true
  clear-fall-distance: true
  restore-food: true

messages:
  enabled: true
  death-chat: ""
  death-actionbar: "&cYou died. &7Respawning..."
  respawn-chat: ""
  respawn-title: ""
  respawn-subtitle: ""
  respawn-sound: "" # e.g. ENTITY_PLAYER_LEVELUP

advanced:
  use-packets: true
  debug: false
```

## Notes

- **Bukkit is the fully implemented target** for the 1.8–26.3 range.
- Fabric/Forge require loader-specific toolchains (Loom/ForgeGradle) and version-specific mappings; the included modules are clean adapter skeletons that reuse the same core/config.
- If you want, the next step is to wire Fabric/Forge event handlers for a specific target version range and add PacketEvents packet listeners for deeper client-side control.
