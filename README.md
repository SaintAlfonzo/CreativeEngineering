# CreativeEngineering

A **Minecraft 1.19.2 / Forge 43.3.9** modpack built around Create and Immersive Engineering, with a large
KubeJS layer and a family of in-tree Forge mods (the "Creative" jars). Current pack version: **1.2.02**.

This repo holds the pack's own source: scripts, data, configs and the custom mods. Third-party mod jars,
resource packs and shaders are not committed; [`pack/MODLIST.md`](pack/MODLIST.md) and
[`pack/manifest.json`](pack/manifest.json) list every one with version, download link and sha1.

## AI disclosure

This project is built with AI. Claude (Anthropic), run through Claude Code, writes most of the code, scripts, data and
documentation under the owner's direction; the owner sets the design, makes the decisions and tests in game. Commits
made with Claude carry a `Co-Authored-By: Claude` line. Textures are not AI-generated: they are human-made art, or
recolors of it made with the pack's own tools ([texture sources](feature_writeup/texture_sources.md)).

## What is custom to this pack

### The Creative mods (`development/`)

The pack's own code is split into focused jars, licensed GPL-3.0-only.

Creative Common, Creative Compat and Spice of Life: Raspberry Pie Edition are also published on CurseForge as
standalone mods.

| Mod | What it does |
|---|---|
| **Creative Common** | The shared core: the helper libraries the other Creative jars build on (recipe, tag and trade helpers, item/block/fluid/food dictionaries, config tooling, scripts loaded from mod jars), save-safe id renames, new effects and potions, pack switches and chat privacy, and performance and crash fixes. |
| **Creative Compat** | Tweaks that make third-party mods behave like one game: walking speed by surface, melting, floating and burning dropped items, shared storage and crafting behavior, flower pots, animals, villagers and corpses, and JEI, WTHIT and tooltip improvements. Most other Creative jars require it. |
| **Creative Engineering** | Machines and engineering: Create's dragon breath fan processing, Immersive Engineering sawmill blade routing and sawdust, wooden buckets, TNT shrapnel, Ore Excavation undo rules, BlockRunner walking surfaces, a liquid XP bridge and the component, metal, wood and machine recipes. Nests Creative Oxidation, a Create: Oxidized port that ages Create's copper blocks like vanilla copper. |
| **Creative Equipment** | The pack's gear: tiered shields with effects, step stool, backpack skins, air brake, bottled air, elytra duplication, a copper tool tier, armor effect frameworks, enchantability and armor cap tuning. |
| **Creative Magic** | Enchanting and magic tweaks: new enchantments (Cycle, Stockpile, Recovery), Dark Fire, Flint and Terrasteel, Botania trinket case rules, nether portal failure handling. |
| **Creative Worldgen** | World generation and fauna: structure tuning (spacing groups, meta structures, ground matching, earth and water fill, terrain adaptation), sky islands, bee nests by biome, biome layout tuning, spawn tuning, mooshroom variants, async structure locating, leaf decay tuning. Bundles More Mooblooms and Baby Mobs. |
| **Creative Loot** | The loot engine: chest loot tuning, packed food, block, mob and fishing drop rules, Wandering Trader settings and one merged list of every mod's global loot modifiers. |
| **Creative Flesh** | Flesh content: the Visceral Heap in the Nether, flesh recipes, and the pack's changes to Flesh That Hates and Biomancy. |
| **Creative Delight** | Food. A bundle of Delight add-on ports and native builds (Farmer's, Ocean's, Nether's, End's, Rustic, Veggies, Vintage, Fungi, Miner's, Display, Hearth and Harvest, Roll, Large Meals, Barbecue, Canned Goods, Golden Food, Salt and more), unified under one food-tuning system with shared composting, cans, lunchboxes and placeable-food tooltips. |
| **Creative Brewing** | Brewing, alcohol and potions. Nests ports of Vinery and Brewin' and Chewin', and holds the pack's potion, effect and machine changes (automatic brewing, potion machines, effect refresh and HUD handling). |
| **Creative Atmosphere** | Calendar, day and night cycle, seasons and biome weather, body and mob temperature, and world physics: walk-through snow, leaves and webs, melting, and dropped items that float, sink and burn. Delight crops and Brewing's wine clock rely on it. |
| **Creative Labels** | Sticky notes and labels rebuilt for the pack. |
| **Creative Devtools** | Dev-only tools: `/cdevgen` generators, `/dumpall` and `/dump*` data exports, performance bots and the in-game structure placer. Not needed to play. |

### Other in-tree mods

| Mod | What it is |
|---|---|
| **Spice of Life: Raspberry Pie Edition** | Selectable diet bonuses on top of Spice of Life: Apple Pie Edition: hearts, attributes, effect slots and unlocks earned through food variety, with drinks tracked separately. |
| **Exposure Backport** | Exposure 1.9.19 with its Polaroid, Expanded and Catalog add-ons ported to 1.19.2, plus camera bags. |
| **Create: Power Grid** (port, in progress) | Create: Power Grid 0.6.2 ported to 1.19.2 and Create 0.5.1. |
| **Tempad** (port) | Tempad 3.0.4, timedoors to saved locations, ported to 1.19.2. |
| **Yuushya Modelling** (backport) | Yuushya Modelling 2.4.1: move, rotate and resize blocks and items. |
| **Storage Delight** (rebuild) | Storage Delight with more countertop cabinets, a bamboo set and half cabinets. |

### Gameplay highlights

- **Food:** a single tuning system covers every food mod: consistent saturation and nourishment, comfort effects,
  placeable dishes, generated per-type cans, multi-serving cans, four-tier lunchboxes (copper through netherite, with
  skins, dye and soap, and contents kept when upgrading), a salt economy, and wild food in nearly every biome: wild
  crops and flowers that generate by biome and season.
- **Farming:** Botany Pots are nerfed: crops grow eight times slower in a pot than the mod's default and bone meal
  does nothing there, so pots are useful for flowers, not great for crops.
- **Engineering:** extra Create and Immersive Engineering processing chains, treated sticks and sawdust, TNT
  shrapnel, and surface-based movement speed.
- **Brewing and alcohol:** wine, beer and cocktails with intoxication, automated potion mixing, potion buckets and
  rebalanced effects with readable descriptions in JEI.
- **Exploration:** hundreds of tuned structures spread by group and biome, sky villages, meteorites, ocean geodes,
  reworked nether generation, biome-appropriate bee nests and mob spawns, and a wandering trader catalog.
- **Gear and combat:** tiered shields, armor and tool effects, custom damage types, echo, felsic and dragon gear,
  archery tuning, camera bags and backpack skins.
- **Quality of life:** JEI craftable-first ordering and world-interaction tabs, WTHIT lines for crop growth and run
  speed, tooltip clean-ups, toast filtering, stack size policy and item loss protections.
- **Performance:** a JFR/bot-player perf suite and a resource-pack bench keep the pack playable at its size.

### KubeJS layer (`kubejs/`)

- `startup_scripts/` for items and rules, `server_scripts/` for recipes and tags, `client_scripts/` for UI.
- Recipes and tags go through shared helpers (`global.NCH`, `global.tags`) rather than hand-written events, and every
  item id is defined once in a dictionary. Recipe values can be driven from config.
- `generation_scripts/` holds generated data; the generators live in `tools/` and run in game with `/cdevgen`.

### Tooling

- `tools/` contains the generators, audits, manifest builder (`gen_pack_manifest.py`), changelog linter and the
  release stager (`build_deploy.py`).
- `mod_sides.md` classifies every jar as client, server or both. `configs_edited/` backs up every hand-edited config.
- `feature_writeup/` has a design doc and test list for each feature; start at
  [`feature_writeup/README.md`](feature_writeup/README.md). Player-facing changes are tracked in
  `kubejs/assets/creativecommon/changelog/`.

## Privacy

- The Creative mods make no network calls of their own.
- Chat reporting is blocked: Creative Common keeps chat unsigned and unreportable and sends no abuse reports or
  telemetry. To play on a server that enforces secure chat, set `[privacy] blockMojangReporting = false` in
  `config/creativecommon-client.toml` and restart.
- Some third-party mods still contact outside hosts, which see your IP address: Forge's update check
  (`config/fml.toml`), the Distant Horizons auto-updater, Simple Hats seasonal downloads, and the update notices of
  Immersive Engineering and Immersive Portals. Each can be turned off in its config.
- A server logs each login with the player's IP address, as vanilla does.

## Repository layout

| Path | What it is |
|---|---|
| `kubejs/` | KubeJS scripts, data and assets |
| `development/` | Source of the Creative mods and Exposure Backport |
| `config/`, `defaultconfigs/` | Mod configs as used by the pack |
| `configs_edited/` | Backups of hand-edited configs (`root_config/`, `server_config/`) |
| `build-logic/`, `settings.gradle` | Shared Gradle build for the in-tree mods |
| `pack/` | Generated mod, resource pack and shader manifest |
| `tools/` | Python/JS helper scripts |
| `deploy/` | Staged releases and deploy log |
| `feature_writeup/` | Feature docs, test lists and TODOs |

## Rebuilding the pack

1. Create a Minecraft 1.19.2 + Forge 43.3.9 instance (Java 17).
2. Download every mod in `pack/MODLIST.md` into `mods/`, checking each file against the sha1 in `pack/manifest.json`.
3. Build the Creative mods (below) and put their jars in `mods/`.
   Some Creative mods translate another mod's original jar at startup instead of shipping its files (ports of mods
   whose licence does not allow a repack). Put each of these unmodified jars in the named folder of the game directory,
   never in `mods/`; the mod checks the sha1 and stops with the missing file's name and source if one is absent
   (list made by `python3 tools/donor_jars_md.py`):

| Needed by | Folder (in the game directory) | File | sha1 | Where to get it |
|---|---|---|---|---|
| tempad | `upstream/` | `tempad-1.21.1-3.0.4-all.jar` | `7a4d6837c6f7a4c9a8f4e7054952df25c148033e` | https://cdn.modrinth.com/data/gKNwt7xu/versions/T26aJH7E/tempad-1.21.1-3.0.4-all.jar (Modrinth, Tempad 3.0.4 for NeoForge 1.21.1) |
| creativebrewing | `upstream/` | `letsdo-vinery-fabric-1.5.5.jar` | `9d4c7646b91219a75a432b6dea1d7a7c41faaaec` | https://cdn.modrinth.com/data/1DWmBJVA/versions/PDi0T5xs/letsdo-vinery-fabric-1.5.5.jar (Modrinth, Let's Do Vinery 1.5.5 for Fabric 1.21.1) |
| creativebrewing | `upstream/` | `letsdo-vinery-forge-1.3.10.jar` | `fbbd4ae7c10a9d0aa13819e09b70167f3b4ff81c` | https://mediafilez.forgecdn.net/files/4793/221/letsdo-vinery-forge-1.3.10.jar (Let's Do Vinery 1.3.10 for Forge 1.19.2) |
| creativedelight | `upstream/` | `endersdelight-1.1.4.jar` | `d1541d70c7dbae71c2a7e1693f512f2166908802` | https://cdn.modrinth.com/data/2uEhdGKt/versions/Jaf9wxnO/endersdelight-1.1.4.jar (Modrinth, Ender's Delight 1.1.4 for Forge 1.20.1) |
| creativedelight | `upstream/` | `goldenfood-1.19.2-2.0.0.jar` | `4109e4d6d484892b8efc201b1a32b9361df930cd` | https://cdn.modrinth.com/data/zUg53pQP/versions/1dqbhxZp/goldenfood-1.19.2-2.0.0%281%29.jar (the Golden Food 2.0.0 release for Forge 1.19.2 by GGWPJason (CurseForge, file goldenfood-1.19.2-2.0.0.jar), or the pack's server files) |
| creativedelight | `upstream/` | `miners_delight-1.20.1-1.4.5-backport.jar` | `638438679800711939e7a8029ae3d5340f8c17bd` | https://cdn.modrinth.com/data/qMxbM4BQ/versions/p0INUam7/miners_delight-1.20.1-1.4.5-backport.jar (Modrinth, Miner's Delight 1.20.1-1.4.5-backport for Forge 1.20.1) |
| creativedelight | `upstream/` | `miners_delight-1.19.2-1.1.2.jar` | `23701e0772676ff74c0290387c90fd9365987673` | https://www.curseforge.com/minecraft/mc-mods/miners-delight/files/4738272 (CurseForge, Miner's Delight 1.19.2-1.1.2 for Forge 1.19.2, project 689630 file 4738272) |
| creativedelight | `upstream/` | `oceanic_delight-1.0.1-forge-1.19.2.jar` | `91fd8842a5bf9b55c2d9fb39f721129bc6cae1b5` | https://cdn.modrinth.com/data/O1qboAbB/versions/9JkMCuAa/oceanic_delight-1.0.1-forge-1.19.2.jar (Modrinth, Oceanic Delight 1.0.1 for Forge 1.19.2) |
| creativedelight | `upstream/` | `roll_delight-1.3.1-forge-1.20.1.jar` | `e23d48373f2a62c51533d15cd99eb24397f8d8d8` | https://cdn.modrinth.com/data/LBa22RMa/versions/bnqSK2YY/%5B1.20.1%5D%20Roll%20Delight-1.3.1-forge-.jar (CurseForge, Roll Delight 1.3.1 for Forge 1.20.1 (file "[1.20.1] Roll Delight-1.3.1-forge-.jar", renamed)) |
| creativedelight | `upstream/` | `farmingforblockheads-neoforge-26.3-26.3.0.2.jar` | `cb9f011d91847eb328752e36655ebfaf9af2fdc4` | https://cdn.modrinth.com/data/4WJZr8JU/versions/qiSkwHHx/farmingforblockheads-neoforge-26.3-26.3.0.2.jar (CurseForge or Modrinth, Farming for Blockheads 26.3.0.2 for NeoForge 26.3 (file farmingforblockheads-neoforge-26.3-26.3.0.2.jar)) |
| creativeengineering | `upstream/` | `create-1.21.1-6.0.10.jar` | `0e97e49837bed766e6f28a4c95b04885d6acc353` | https://cdn.modrinth.com/data/LNytGWDc/versions/UjX6dr61/create-1.21.1-6.0.10.jar (Create 6.0.10 for NeoForge 1.21.1 (Modrinth)) |
| creativepaths | `upstream/` | `via_romana-2.2.3+1.20.1-forge.jar` | `7a86fc66d23668a896e12468cae4a19c96e66291` | https://cdn.modrinth.com/data/FVToiKwr/versions/vIdX4XS9/via_romana-2.2.3%2B1.20.1-forge.jar (Modrinth, Via Romana 2.2.3 for Forge 1.20.1) |
| creativeworldgen | `upstream/` | `FarmersStructures-1.0.6-1.21.1_neoforge.jar` | `94262398153d7ca5dc9ffb93e49acdbad85af223` | https://mediafilez.forgecdn.net/files/8130/121/FarmersStructures-1.0.6-1.21.1_neoforge.jar (Farmer's Structures 1.0.6 for NeoForge 1.21.1 (CurseForge / Modrinth)) |

4. Copy `kubejs/`, `config/` and `defaultconfigs/` into the instance.
5. Download the resource packs into `resourcepacks/` and enable them in the order listed in `pack/MODLIST.md`.
6. For a dedicated server, run `python3 tools/dump_server_mods.py` to copy only the `both`/`server` mods into
   `server_mods/`.

## Building the in-tree mods

The instance root is one Gradle build with a subproject per mod; shared setup is the `ce.forge-mod` convention plugin
in `build-logic/`.

```
./gradlew build                            # every mod
./gradlew :creativeCommon:build            # one mod
./gradlew :creativeCommon:installToMods    # build, then swap the jar into mods/ (old one -> jar_archive/displaced/)
```

Creative Delight and Creative Brewing nest their members; build and install them through `:creativeDelight:` and
`:creativeBrewing:`, not a member's own task. `development/<mod>/libs/` and `development/creativeDelight/upstream/`
are gitignored and hold the third-party jars the mods compile against; `development/build_jars.csv` lists each one
(path, version, sha1, download url, page, the projects that need it). On a fresh clone fill them first, each
sha1-checked, from the official download urls or from another instance:

```
python3 tools/build_jars.py fetch [--projects creativeCommon,creativeCompat,solRaspberryPie] [--from <other instance>]
./gradlew :creativeCommon:build --offline   # --offline needs a Gradle cache from one online build
python3 tools/build_jars.py scan --online   # owner: after a libs/ or upstream/ change, then commit the csv
```

Never replace a jar while the game is running.

## After changing mods

Re-run `python3 tools/gen_pack_manifest.py`, update `mod_sides.md` for any new mod, and commit `pack/`.

## Licence

The pack's own work is licensed under [GPL-3.0-only](LICENSE). Bundled and ported third-party code keeps its original
licence; see the `NOTICE` files in each mod folder.
