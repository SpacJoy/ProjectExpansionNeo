[ProjectExpansionNeo+](README.en.md) › **English** / [简体中文](README.md)

# ProjectExpansionNeo+

<a href="https://github.com/SpacJoy/ProjectExpansionNeo-plus/releases"><img src="https://img.shields.io/github/v/release/SpacJoy/ProjectExpansionNeo-plus?logo=github&label=Latest%20Release" alt="Latest Release"></a>
<a href="https://github.com/SpacJoy/ProjectExpansionNeo-plus/blob/26.3/LICENSE"><img src="https://img.shields.io/github/license/SpacJoy/ProjectExpansionNeo-plus?label=License" alt="License"></a>
<a href="https://github.com/deepseek-ai/deepseek-harness"><img src="https://img.shields.io/badge/powered_by-dsh-4D6BFE?style=flat-square&logo=deepseek&logoColor=white" alt="powered by dsh"></a>

**ProjectExpansionNeo+** is an expansion for [ProjectEF Neo +](https://github.com/SpacJoy/ProjectEF-plus) on **Minecraft 26.3 / Fabric**.
Ported from the NeoForge version of Project Expansion, it adds more options for EMC generation, storage, and automation.

> **Required dependency: [ProjectEF Neo +](https://github.com/SpacJoy/ProjectEF-plus)**
> This mod is an addon for ProjectEF Neo + and will not load without it.
> For this branch use [ProjectEF 1.4.8](https://github.com/SpacJoy/ProjectEF-plus/releases/tag/1.4.8)
> and download `ProjectEF-26.3-PE1.4.8.jar` — not the `-api.jar` or `-sources.jar` asset.

> **This branch targets Minecraft 26.3.**
> It is a port of the 1.21.1 line by [SpacJoy](https://github.com/SpacJoy/ProjectExpansionNeo-plus),
> forked from [wchiway/ProjectExpansionNeo](https://github.com/wchiway/ProjectExpansionNeo).
> The differences from the 1.21.1 branch are listed under [Changes in this branch](#changes-in-this-branch).

Jump to: [Versions](#versions) · [Features](#features) · [Installation](#installation) · [Commands](#commands) · [Configuration](#configuration) · [Changes in this branch](#changes-in-this-branch)

## Versions

| Branch | Minecraft | Version | Fabric Loader | Fabric API | Java | Status |
| --- | --- | --- | --- | --- | --- | --- |
| `26.3` | 26.3 | 1.2.3 | 0.19.5+ | 0.165.0+26.3 | 25 | Active |
| `mc1.21.1` | 1.21.1 | 1.2.x | 0.16.9+ | 0.116.14+1.21.1 | 21 | Maintained |

The mod ID is always `projectexpansion`; it does not change between branches.

## Features

The expansion builds on ProjectEF's EMC system with four groups of content.

### EMC generation

- **Energy Collectors** MK 1–16 generate EMC while exposed to light, and can be upgraded in place with the Matter Upgrader.
- **Power Flowers** MK 1–16 generate on a tick timer instead of depending on light, and gain an extra multiplier when a Compact Sun is placed against them.
- **Compact Sun** multiplies output when placed above or below the matching block — 10× by default, or derived from the EMC price gap between the final power flower and the sun when `sunMultiplierPriceCompensation` is on.

### EMC transfer

- **Relays** MK 1–16 move EMC once per second, with a bonus that scales by tier.
- **EMC Links** MK 1–16 convert between EMC, items, and fluids, can hold an export target, and act as a vending machine on right-click (`limitEmcLinkVendor` decides whether tiers cap the output).

### EMC storage and automation

- **Stars** in Magnum, Colossal, and Gargantuan lines, six tiers each — the backbone of EMC storage.
- **Transmutation Interface** exposes your transmutation space to compatible mods such as Applied Energistics.
- **Energy Condenser MK3** is five condensers in one: every face except the bottom has its own input, processing, and lock slots, and the bottom is the shared output.

### Tools and storage

- **Alchemical Books** (Basic / Advanced / Master / Arcane) record and teleport to coordinates for EMC; Advanced cuts the cost 50%, Master 80%, Arcane is free, and all support cross-dimension travel.
- **Knowledge Sharing Book** passes your transmutation knowledge to another player.
- **Advanced Alchemical Chests** come in all 16 dye colours; sneak-right-click with a matching alchemical bag to recolour one.
- **Arcane Transmutation Tablet** is the top-tier portable table with a built-in crafting grid; press `K` by default to open it.
- **Matter Upgrader** upgrades collectors, power flowers, and relays in place, charging the EMC price difference and requiring the next tier to be learned.
- **Infinite Fuel** and **Infinite Steak** draw from your EMC account and never run out.

## Installation

For this branch, use Minecraft 26.3, Java 25, and Fabric Loader 0.19.5 or later.
Place the following in your instance's `mods/` directory:

- Fabric API 0.165.0+26.3.
- **[ProjectEF Neo +](https://github.com/SpacJoy/ProjectEF-plus) 1.4.8 or newer** — the full Minecraft 26.3 JAR, from the
  [ProjectEF 1.4.8 release page](https://github.com/SpacJoy/ProjectEF-plus/releases/tag/1.4.8).
  This is a hard dependency; ProjectExpansionNeo+ does not load without it.
- `ProjectExpansionNeo-26.3-1.2.3.jar`.

Choose the regular ProjectEF JAR, such as `ProjectEF-26.3-PE1.4.8.jar`, **not** the `-api.jar` or `-sources.jar` asset.
ProjectEF Neo + bundles Forge Config API Port and the permissions library; you do not need to install them separately.
The `-sources.jar` of this mod must not go into `mods/` either.

### Version compatibility

| ProjectExpansionNeo+ | ProjectEF Neo + | Minecraft |
| --- | --- | --- |
| 1.2.3 | 1.3.4+ | 26.3 |

The floor declared in `fabric.mod.json` is `projecte >= 1.3.4`; the 1.4.8 above is the version this branch is currently tested against, and a newer ProjectEF Neo + normally works too.

The 1.21.1 branch instead needs Minecraft 1.21.1, Java 21, and Fabric Loader 0.16.9 or later, plus the
[ProjectEF 1.21.1 JAR](https://github.com/wchiway/ProjectEF/releases).

## Commands

Every command lives under `/px`; `/projectexpansion` and `/pex` are aliases for the same tree.
Permission nodes are prefixed `projectexpansion.command.`, with the default fallback level shown below
(`ALL` = everyone, `GAMEMASTERS` = op level 2). Servers running `fabric-permissions-api` (LuckPerms and friends)
can override each node individually.

| Command | Effect | Default |
| --- | --- | --- |
| `/px emc get <player>` | Print the player's current EMC | OP 2 |
| `/px emc add <player> <value>` | Add EMC; a negative value acts as remove | OP 2 |
| `/px emc remove <player> <value>` | Subtract EMC; the result may not go negative | OP 2 |
| `/px emc set <player> <value>` | Set EMC outright | OP 2 |
| `/px emc test <player> <value>` | Succeed only if EMC is at least the value | OP 2 |
| `/px knowledge learn <player> <item>` | Teach the player an item's transmutation knowledge | OP 2 |
| `/px knowledge unlearn <player> <item>` | Remove that knowledge again | OP 2 |
| `/px knowledge test <player> <item>` | Succeed only if the item is known | OP 2 |
| `/px knowledge clear <player>` | Wipe all transmutation knowledge | OP 2 |
| `/px book player <player> <add\|clear\|dump\|list\|reindex\|remove> …` | Edit the locations of a **player-bound** alchemical book | OP 2 |
| `/px book hand <add\|clear\|dump\|list\|reindex\|remove> …` | Edit the locations of the book **in your main hand** | OP 2 |
| `/px setowner <pos> <player>` | Reassign the owner of a block (collector, relay, …) | OP 2 |
| `/px reloademc` | Reload the EMC mapping; requires `enableReloadEMCCommand` | OP 2 |
| `/px dumpfuelmap` | Print the fuel map (EMC, delta, percentage, index) | Everyone |
| `/px wiki` | Print a clickable link to the wiki | Everyone |

The alchemical book subcommands work like this:

- `add <pos> <dimension> <name>` — add a teleport location; the name is a greedy string and must be unique.
- `remove <name>` — delete a location; the built-in back location cannot be removed.
- `list` — list every location; coordinates and dimension are clickable command suggestions.
- `dump` — export the locations as JSON and copy them to the clipboard for backup or migration.
- `clear` — remove every location.
- `reindex` — rebuild the internal index when the stored data looks wrong.

The `/px book hand` variants require an alchemical book in your main hand. If that book is bound to a player,
the command tells you to use `/px book player <player> …` instead.
Whether a player is notified when a command changes something about them is controlled by `notifyCommandChanges`.

## Configuration

Configuration is TOML, stored under `config/projectexpansion/`:

- `client.toml` — client side: `formatEMC`, `fullNumberNames`, `emcDisplay`, `emcDisplayPosition`, `enableLearnedTooltip`, `alchemicalCollectionSound`, `searchType`.
- `server.toml` — server side: `tickDelay`, the multipliers (`collectorMultiplier`, `powerflowerMultiplier`, `relayBonusMultiplier`, `relayTransferMultiplier`, `emcLinkItemLimitMultiplier`, `emcLinkFluidLimitMultiplier`, `emcLinkEMCLimitMultiplier`), `compactSunBonus`, `sunMultiplierPriceCompensation`, `infiniteFuelCost`, `infiniteSteakCost`, the `villagerTradeEmcFill` family, `editOthersAlchemicalBooks`, `enableReloadEMCCommand`, and more.

`tickDelay` is the interval between mod operations in ticks (20 by default). Raising it reduces lag but shaves a little
off EMC output through rounding. In single-player, server options need "Open to LAN" with cheats enabled before you can edit them.

## Optional integrations

| Mod | Integration |
| --- | --- |
| JEI | Recipe transfer for the Arcane Transmutation Tablet |
| EMI | Same |
| Jade | Block EMC and rate information |
| WTHIT | Same |
| Trinkets | A dedicated transmutation tablet slot in place of the former Curios integration |
| Fast Trading | Lets villager trades be paid for with EMC (`villagerTradeEmcFillFastTrading`) |

TOP integration is not included in this Fabric version.

## Changes in this branch

### 1. Ported to Minecraft 26.3

The same 26.3 mechanics apply as in ProjectEF 26.3:

| Item | 1.21.1 | 26.3 |
| --- | --- | --- |
| Item model entry | `assets/<ns>/models/item/*.json` | `assets/<ns>/items/*.json` |
| Slot icon | any atlas | must live under `textures/gui/sprites/` |
| GUI layering | draw-call order | `GuiRenderState` bounding-box tree; use `nextStratum()` to force a layer on top |
| Block item translation key | `block.<ns>.<path>` | `item.<ns>.<path>`; call `useBlockDescriptionPrefix()` to switch back |
| Access widener | `*.accesswidener` | `*.classtweaker` |
| Build | Loom 1.10.x / JDK 21 | Loom 1.18.2 / JDK 25 |

Recipe JSON now writes item references as plain strings instead of `{"item": "..."}` objects.

### 2. Behaviour fixes unique to this branch

- **Arcane Transmutation Tablet count labels** are drawn in a separate stratum after the item icons, so the icons no longer cover them.
- **EMC unit names** follow ProjectEF's EMC unit setting: Chinese prints 兆 / 京 / 垓, English prints Trillion / Quadrillion, and the top-left HUD, the arcane transmutation tablet and every tooltip agree. On auto the game language decides (Chinese uses 兆 / 京 / 垓 and so on instead of Quintillion-style English suffixes). The syncing needs ProjectEF 1.4 or newer; on an older prerequisite the names simply follow the language.
- **EMC per second readout** was showing twice the real gain; the two 20-tick samples are now averaged instead of summed.
- **Stack limits** go through `getMaxStackSize()` instead of reading `MAX_STACK_SIZE` directly, so stacking mods such as Stackable are respected.
- **Villager trades paid in EMC.** Selecting a trade while carrying a Transmutation Tablet or the Arcane Transmutation Tablet buys the missing payment items from EMC instead of requiring them in the inventory; `villagerTradeEmcFillRequiresKnowledge` decides whether those items must already be learned.
- **Curios data removed.** The upstream 1.21.1 tree still carried `data/curios/` files even though the mod targets Trinkets; those dead files are gone and the necklace/ring tags list item IDs directly.

### 3. Not ported

- **EMI** has no 26.3 build. The integration source stays in the tree but is excluded from compilation.

## Compatibility notes

The mod ID remains `projectexpansion`, and saved data and data components keep the upstream format.
Migrating existing NeoForge worlds across loaders has not been verified.
Everything this mod does with ProjectEF Neo + goes through its public API; none of its internals are modified.

## Reporting issues

- [Issues](https://github.com/SpacJoy/ProjectExpansionNeo-plus/issues) — crashes, errors, wrong behaviour
- [Upstream wiki](https://github.com/wchiway/ProjectExpansionNeo/wiki) — gameplay documentation (also reachable in game via `/px wiki`)

When reporting a crash, attach the full log from `crash-reports/` and a screenshot of your `mods/` folder.
The last few lines of a log are usually not enough to pin down a cause.

## Development

See the [development guide (Chinese)](DEV.md) for building, development setup, resource generation, and testing.

```
./gradlew build                              # output lands in build/libs/
./gradlew runClient                          # launch the development client
./gradlew build -Pprojectef_jar=<local jar>  # use a local ProjectEF build instead of a GitHub release
```

## Project origins

- [Upstream Project Expansion](https://github.com/DonovanDMC/ProjectExpansion) — the original NeoForge mod
- [wchiway/ProjectEF](https://github.com/wchiway/ProjectEF) — upstream ProjectEF (1.21.1 line)
- [SpacJoy/ProjectEF-plus](https://github.com/SpacJoy/ProjectEF-plus) — the 26.3 ProjectEF this branch depends on
- [This branch (Minecraft 26.3)](https://github.com/SpacJoy/ProjectExpansionNeo-plus)

This project retains upstream code, assets, and author attribution and is licensed under the [MIT License](LICENSE).
It is an unofficial expansion and is not supported by the original ProjectE project.
