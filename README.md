# HyperDeath

HyperDeath is a **platform-agnostic / version-agnostic** death-management core with a fully working **Bukkit-family** implementation (Spigot/Paper/Purpur/Folia-compatible where API allows) targeting **Minecraft 1.8 through 26.3**.

It manages the *client-visible* death flow from the server side and is fully configurable.

## Features

- **Death modes**
  - `AUTO_RESPAWN`: vanilla death happens, then player is auto-respawned instantly.
  - `CANCEL_DAMAGE`: intercepts lethal damage and runs a custom death flow (no vanilla death screen), then restores/teleports the player.
  - `VANILLA`: disables handling.
- **All death messages configurable** (language files) with cause-based messages (vanilla damage causes + special conditions: player/mob/projectile/thorns/magic/entity explosion etc.).
- **Multiple languages** (built-in: `en`, `ru`, `es`, `de`, `fr`, `pt_br`, `pl`, `tr`, `it`, `uk`, `zh_cn`) + `language: auto` (player locale) + easy to add more by dropping a file into `languages/`.
- **Per-player client-side toggle**: `/hyperdeath messages <on|off|toggle>` hides death messages for that viewer.
- **PacketEvents integration** (optional, soft-depend): cancels death-screen combat packet when bypass is enabled and hides vanilla death system-chat packets for opted-out viewers.
- **Kyori Adventure integration**: MiniMessage + legacy `&` colors supported (shaded with `adventure-platform-bukkit`).
- **PlaceholderAPI integration** (optional, soft-depend): placeholders resolved in messages.
- **Fully configurable** respawn location, health/food restore, effects, sounds, inventory/exp/drop behavior, debug.

## Modules

| Module | Status | Notes |
|---|---|---|
| `common` | ✅ Complete | Platform-agnostic core, config model, YAML-subset loader (no SnakeYAML dependency). |
| `bukkit` | ✅ Complete | Bukkit plugin (1.8–26.3). Adventure + PAPI + PacketEvents hooks. |
| `sponge` | ✅ Adapter | Sponge API 8 adapter wired to shared core/config. |
| `fabric` | ✅ Skeleton adapter | Shared core wiring; add Fabric Loom + Fabric events for a production mod. |
| `forge` | ✅ Skeleton adapter | Shared core wiring; add Forge/NeoForge toolchain + events for a production mod. |

## Build

Requirements: JDK 8+ (JDK 21 works; project emits Java 8 bytecode), Gradle.

```bash
gradle :common:build :bukkit:build
```

Output jar:

- `bukkit/build/libs/HyperDeath-Bukkit-1.0.0.jar`

## Install (Bukkit-family)

1. Put `HyperDeath-Bukkit-1.0.0.jar` into your server `plugins/` folder.
2. (Optional) Install [PacketEvents](https://modrinth.com/plugin/packetevents) for packet-level death-screen/message hiding.
3. (Optional) Install [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) for placeholders.
4. Start the server.
5. Edit `plugins/HyperDeath/config.yml` and `plugins/HyperDeath/languages/*.yml`, then run `/hyperdeath reload`.

## Commands & Permissions

- `/hyperdeath info` — show current settings (`hyperdeath.admin`)
- `/hyperdeath reload` — reload config/languages (`hyperdeath.admin`)
- `/hyperdeath messages <on|off|toggle>` — toggle personal death-message visibility (`hyperdeath.toggle`, default: true)
- `hyperdeath.exempt` — player is exempt from HyperDeath handling (default: false)

## Config (key options)

```yml
language: en # or auto

death:
  mode: AUTO_RESPAWN # AUTO_RESPAWN | CANCEL_DAMAGE | VANILLA
  bypass-death-screen: true
  respawn-delay-ticks: 1
  respawn-health: 20.0
  respawn-food-level: 20
  respawn-saturation: 5.0
  respawn-invulnerability-ticks: 40
  keep-inventory: false
  keep-experience: false
  clear-drops: false
  suppress-vanilla-death-message: true

respawn:
  location-mode: BED # BED | WORLD_SPAWN | LOCATION | DEATH_LOCATION
  world: ""
  x: 0.0
  y: 64.0
  z: 0.0

messages:
  enabled: true
  death-messages-enabled: true
  use-chat: true
  use-actionbar: false
  use-title: false
  death-chat: "" # override (empty = use cause-based language message)
  respawn-chat: ""
  respawn-title: ""
  respawn-subtitle: ""
  respawn-sound: ""

rules:
  enabled-worlds: []   # empty = all worlds
  disabled-worlds: []
  enabled-causes: []   # empty = all causes (DamageCause names / special keys)
  disabled-causes: []  # e.g. [FALL, VOID, player-attack]

advanced:
  use-packets: true
  hide-death-packets-for-opted-out-players: true
  debug: false
```

## Message placeholders

Available in death/respawn messages: `%player%`, `%displayname%`, `%uuid%`, `%world%`, `%x%`, `%y%`, `%z%`, `%cause%`, `%killer%`, `%mode%`, `%health%`, `%prefix%` (and any PlaceholderAPI placeholders).

## Language / cause keys

Cause messages live in `plugins/HyperDeath/languages/<lang>.yml` under `death.*`.
You can override any Bukkit `DamageCause` name (e.g. `FALL`, `VOID`, `LAVA`, `DRAGON_BREATH`) and special keys: `player-attack`, `mob-attack`, `projectile-player`, `projectile-mob`, `entity-explosion`, `thorns`, `magic-player`, `default`.

## Notes

- **Bukkit is the fully implemented target** for the 1.8–26.3 range.
- PacketEvents is used for client-side packet control (death screen bypass / death message packet hiding for opted-out viewers).
- Fabric/Forge require loader-specific toolchains (Loom/ForgeGradle) and version-specific mappings; included modules are adapter skeletons reusing the same core/config.
