# Creative Devtools: the pack's developer tools in one dev-only jar

Written 2026-11-01 (Creative Split wave 1, [creative_split.md](creative_split.md) 2.1, 7.6; TODO `creativesplit/devtools #4`).

**Status: INSTALLED 2026-11-01 (dev `mods/`), scratch-verified: SQ-CDV-01 to -04 PASS (run rcs1, [scratch_run_2026-11-01.md](testing/scratch_run_2026-11-01.md) 6); CDV-01 to -06 in game open.** `creativedevtools-1.0.0.jar`
(`development/creativeDevtools/build/libs/`) nests perfBot (`cdevperfbot`) and clientCapture (`cdevcapture`). Creative Common
lost the moved code in the same pass, so `/cdevgen`, `/dumpall`, the `/dump*` commands, `/cdevperf`, `/cdevplace` and the
probes are gone from the dev instance until this jar is installed beside a rebuilt Creative Common.

Written for: the owner and the split agents, as the execution record of the Devtools carve. Same shape as
[creative_brewing.md](creative_brewing.md); only what is specific to Devtools is here.

## 0. At a glance

| Piece | Gradle project | Folder | Mod id | Ships |
|---|---|---|---|---|
| Creative Devtools (bundle) | `:creativeDevtools` | `development/creativeDevtools` | `creativedevtools` | dev `mods/` only (Q6) |
| CE Perf Bot (member) | `:perfBot` | `development/creativeDevtools/members/perfbot` | `cdevperfbot` | nested only |
| CE Client Capture (member) | `:clientCapture` | `development/creativeDevtools/members/capture` | `cdevcapture` | nested only |

Both members are inert unless their system property is set (`-Dcdevperfbot.out` on a dedicated server,
`-Dcdevcapture.plan` on a client), so nesting them in a jar that loads on both sides is safe. Their tools still take the
member's own `build/libs/` jar (`tools/perf/suite/server.py`, `tools/scratch_query/prep_srv.sh`); a top-level jar
always beats a nested copy (creative_delight.md 14.1 point 4).

## 1. Framework

- **Build:** `ce.forge-bundle` like CB. `build.gradle` copies the pack-folder script trees
  (`kubejs/data/creativedevtools/kubejs/`, `kubejs/assets/creativedevtools/kubejs/`) into the jar at the same paths and
  fails if the startup or server tree has no `.js`. `compileOnly project(':creativeCommon')` plus Creative Common's `libs/`
  (the IE API for the recycling diagnostics). No mixins (`mixin_configs=none`, no gated plugin).
- **Dependencies (`mods.toml`):** `creativeengineering` mandatory, `AFTER` (becomes `creativecommon` at the Q1 swap);
  `creativecompat` is added when Compat is carved (7.6). Worldgen is an optional dependency once it exists
  (`MassPlacer` reads `WorldgenFiles`, which becomes Common util per 7.2).
- **Config:** `config/creativedevtools-common.toml` (`DevtoolsConfig`). The whole `[debug]` section of
  `creativeengineering-common.toml` moved with its keys and comments (`[debug.generators]`, `[debug.block_state_sync]`,
  `[debug.names]`, `[debug.wthit]`, `[debug.recipe_scan]`, `[debug.level_random]`), and so did
  `[worldgen.mass_place]` (same path in the new file). Every value in the dev instance was the default; the file is in
  `config/` and `configs_edited/root_config/`.
- **Scripts (rule 3.9):** startup core `kubejs_startup/creativedevtools/cdv_core.js` defines `global.CDV`
  (`on(modId)`, `feature(id)` for the `[features]` switches `testRecipes` and `flowerWorld`, `recipeScanAtLoad()`, `recipes(fn)`); server core `_core/cdv_server.js`. Every file is
  headed `// requires: creativedevtools`, so the pack-folder copies are skipped when the jar is not installed.
- **Edges into Common (hooks, patcherMod never references Devtools):**
  - `util/BlockStateLookupHook`: `SectionUpdateNullStateMixin` and `BlockUpdateNullStateMixin` call it;
    `BlockStateSyncDebug` registers its listener from the Devtools constructor. No listener = plain `byId`.
  - `util/LevelRandomHook`: `LevelThreadSafeRandomMixin` calls it; `LevelRandomProbe` registers a factory that
    returns the probe when `[debug.level_random] probe` is on. No factory = `RandomSource.createThreadSafe()`.
  - `global.guardThrowable` and `global.writeExportJson`: `java_guard.js` and `export_io.js` stay in the pack's
    `server_scripts/_lib/` (runtime users in `loot/05_tuning.js`) and also export themselves as globals; the
    Devtools server core wraps them for its scripts.
- **Dev-only:** `mod_sides.md` side `dev` (new value): `tools/dump_server_mods.py` and `tools/build_deploy.py` skip it,
  `tools/gen_pack_manifest.py` leaves it out. The script trees are `dev` in `KUBEJS_CLASSES`. The scratch server setup
  only drops `client` rows, so scratch servers get Devtools.

## 2. What moved

Package `com.SaintAlfonzo.creativedevtools` (PM = Creative Common's `com.SaintAlfonzo.creativeengineering`).

| From | To | Notes |
|---|---|---|
| PM `devtools/GeneratorCommand`, `GeneratorRunner` | `generators/` | `/cdevgen`; mod-bus `onCommonSetup` / `onLoadComplete` now added by `CreativeDevtools` |
| PM `devtools/BlockStateSyncDebug` | `probe/` | listener on `BlockStateLookupHook` |
| PM `devtools/LevelRandomProbe` | `probe/` | factory on `LevelRandomHook` |
| PM `devtools/DisplayNameDump`, `WthitIconDump`, `WorldJeiDump`, `WorldJeiMobBuckets`, `WorldJeiToolPairs` | `dump/` | `/cdevdumpnames`, `/cdevdumpicons`, `/dumpworldjei` |
| PM `worldgen/SpawnDump` | `dump/` | `/dumpspawns` backing class (script loads the new class name) |
| PM `perf/PerfCommand` | `perf/` | `/cdevperf`; `PerfEvents`, `PerfJfrEvents`, `MobCapLevels` stay (Common perf mixins use them) |
| new 2026-11-15 `perf/PassBenchCommand` | `perf/` | `/cdevbench passthrough [calls]` and `... enabled <bool>`: pass-through micro benchmark and master switch (blockrunner.md 3.10, plan_passthrough.md 7.1); registered only with Creative Compat loaded |
| new 2026-12-27 `perf/LootPilesCommand` | `perf/` | `/cdevbench lootpiles` shows and `... lootpiles <collidableOnly\|restingChecks\|cachedRules\|all> <bool>` sets the `[perf.loot_piles]` switches at once (item_physics.md 11); registered only with Creative Atmosphere loaded |
| PM `worldgen/MassPlacer` | `cdevplace/` | `/cdevplace`; `CEConfig.VerticalAlign` and the `WorldgenConfig.place*` readers moved into `DevtoolsConfig`; `BiomeLayoutTuner.WORLDGEN_DIR` and `PoolTuner.parseLenient` made public for it; its offline test is `tools/worldgen_test/com/SaintAlfonzo/creativedevtools/cdevplace/MassPlacerTest.java` (`tools/test_worldgen_tools.sh` test 2) |
| `CreativeEngineering.onServerStarted` IE recycling log | `ie/IeRecyclingDiagnostics` | same log lines, registered only when IE is loaded |
| `kubejs/server_scripts/_lib/dump_*.js`, `loot_dump.js`, `structure_dump.js`, `villager_trades_dump.js` (25 files) | `kubejs/data/creativedevtools/kubejs/dump/` | command names unchanged |
| `_lib/recipe_scan.js` scan half (`scanRemovedItemRecipes`, `/recipescan`, run-at-load) | `dump/recipe_scan.js` | the tag strip stays in the pack as `_lib/removed_item_tags.js` |
| `_lib/metal_test_recipes.js`, `wood_test_recipes.js`, `sequence_assembly_processes.js` | `create/` | recipe ids now `creativedevtools:` (inside `global.CDV.recipes`) |
| `_lib/flower_world.js` | `flowerworld/` | with the preset `data/creativeengineering/worldgen/world_preset/flower_test.json`, the `minecraft:normal` preset tag and the lang key (ids unchanged) |
| `client_scripts/texture_tool.js` | `kubejs/assets/creativedevtools/kubejs/dump/` | console texture probe |
| `development/perfBot`, `development/clientCapture` | `development/creativeDevtools/members/{perfbot,capture}` | `bundled_in=creativeDevtools`; project names unchanged |

Doubtful rows (moved, owner may revisit):
- `_lib/flower_world.js` and the Flower Test preset: shipped to players in 1.1.06 ("Flower Test" world type). Moving
  them removes the world type from player installs (changelog bullet written).
- The three test-recipe files: they loaded in normal play and their recipes showed in JEI; moving them removes them
  for players (changelog bullet written).
- `PackOrderReport` (JEI order report) stays Common (part of the ordering code), as sweep A suggested.
- The operator runbook (`deploy/RUNBOOK.md` 5) tells the live-server operator to run `/dumpstructuregen`, `/dumploot`
  and other dumps there. With Q6 those commands are no longer on the live server. Not changed here (owner).

Not moved: `java_guard.js`, `export_io.js` (runtime users, section 1), `_lib/removed_item_tags.js` (runtime strip CD
calls), `PerfEvents` / `PerfJfrEvents` / `MobCapLevels`, `PackOrderReport`.

Counts: 12 classes moved plus the IE log extracted into a class; 31 scripts moved (25 dumps, the scan half, 3 test
recipe files, the flower world, the texture tool) plus the two core files; 3 resources (preset, preset tag, lang key).
Tooling repointed: `tools/generators.json` readme, `tools/perf/suite/server.py` and `tools/scratch_query/prep_srv.sh`
(perfBot path; prep_srv also swaps in the Devtools build jar), `tools/test_worldgen_tools.sh`, the docstrings of
`name_audit.py`, `wthit_icon_audit.py`, `diff_block_state_ranges.py`.

### Structure Catalog (added 2026-11-09)

World type "Structure Catalog" (`data/creativedevtools/worldgen/world_preset/structure_catalogue.json`): on first start it lays out every structure by family. `/cdevplace catalogue build | preview | status | stop`, switch `[features] structureCatalogue`, rules `kubejs/generation_scripts/worldgen/structure_world.json`, report `kubejs/exported/structure_catalogue_report.json`. Details and tests: [plan_structure_catalogue.md](old_plans_need_execute/plan_structure_catalogue.md).

World type "Oxidized Test" (`data/creativedevtools/worldgen/world_preset/oxidized_test.json`, `oxidizedtest/OxidizedTestWorld`, registered only with Creative Oxidation loaded): on first start, one line per Creative Oxidation target block with a set per stage (plain, exposed, weathered, oxidized, waxed exposed, weathered, oxidized), each set every other property state except waterlogged ones, doors as pairs, then 11 lines for the iron blocks that rust; switch `[features] oxidizedTest`, report `kubejs/exported/oxidized_test_report.json`. Layout and test: [creative_oxidation.md](creative_oxidation.md) OXD-20, plan ruling R45.

### /cdevtest and the perfBot test verbs (added 2026-11-15)

[plan_scratch_testing_expansion.md](old_plans_need_execute/plan_scratch_testing_expansion.md) item 3 (TX-20, TX-21, TX-22, owner decision
D4). Built 2026-11-15, harness-tested (`bash tools/scratch_query/cdevtest_harness/run.sh`: parser and line format),
not booted; live rows SQ-TX-01 to -16 in the queue.

**`/cdevtest <verb> [args] [key=value ...]`** (permission 2; code `src/main/java/.../creativedevtools/test/`). Every
line is `[cdevtest] verb=<verb> key=value ...` in `logs/latest.log` (and the reply to a player or RCON caller); a value
with a space, `"` or `=` is double-quoted (a block state prints `state="minecraft:wheat[age=7]"`). Every call ends with
`verb=<verb> done=1`, or `error=... done=0` (bad argument, unloaded position, exception: every Throwable is caught, so
a verb cannot crash the server). Positions are integers; `dim=<id>` picks the level (default: the caller's, the
console's is the overworld). Nothing loads a chunk: an unloaded position is an error (`forceload add` first), box scans
skip unloaded columns and report `skipped_columns`, and refuse a box over 262,144 blocks (64 x 64 x 64). Item arguments: `id`, `id*N`, `id{snbt}` with single-quoted SNBT
strings (the splitter strips double quotes), `none`. Unknown options and extra words are errors, not ignored.

| Verb | Syntax | Prints |
|---|---|---|
| state | `state X Y Z` | state, fluid, block entity type, shape top, random ticking, block and sky light, biome, game time |
| be | `be X Y Z` | block entity NBT |
| inv / tank / energy | `inv X Y Z [face=up\|...\|null]` (same for tank, energy) | item handler (else Container) slots; fluid tanks with capacity; Forge Energy |
| count | `count X1 Y1 Z1 X2 Y2 Z2 BLOCK\|#TAG` | `n`, `on` (block below each match), `ids` for a tag |
| ages | `ages X1 Y1 Z1 X2 Y2 Z2 BLOCK\|#TAG [prop=age]` | `n`, `mean`, `hist` of an integer property |
| place | `place X Y Z STATE [flags=3]` | setBlock with those flags (18 = no updates) |
| items | `items X Y Z R [keep]` | item entities summed by id, XP orb value; discarded unless keep |
| entities | `entities X Y Z R [type=ID\|#TAG] [nbt]` | one line per entity (type, uuid, pos, health, name, NBT), then `n`, `by_type` |
| use | `use X Y Z [as=NAME] [held=ITEM] [face=up] [hit=dx,dy,dz] [hand=main\|off\|both\|client] [sneak] [stand=x,y,z]` | block right click per hand, then both hands and the block state; the fake player stands on the clicked block unless `stand=` names the block its feet are in. With `as=`, `stand=` is refused (tp the bot first) and `sneak` is ignored (`pbot sneak NAME on`) |
| useair | `useair [as=NAME] [held=ITEM] [hand=both]` | the item's air use (`zq useitem`) |
| break | `break X Y Z [as=NAME] [held=ITEM] [keep]` | survival break (BreakEvent, harvest check, tool damage), drops within 3 |
| kill | `kill X Y Z TYPE [n=1] [held=ITEM] [as=NAME] [fire] [clearfx] [keep]` | N mobs summoned as /summon and killed by a player hit of 1000; drops within 4 (XP orbs come 20 ticks later) |
| loot | `loot X Y Z [tool=ITEM] [rolls=1]` | Block.getDrops rolled N times, summed (the block stays) |
| player | `player NAME` | position, rotation, health, food, saturation, exhaustion, air, XP, mode, shift, pose, sprint, using, hands, effects |
| chunk | `chunk X Z` | ticket level, status, tickets |
| randomtick | `randomtick X1 Y1 Z1 X2 Y2 Z2 N [nofluids]` | each randomly ticking block and fluid in the box gets N random ticks, no player needed; `changed`, `equiv_game_ticks` (N x 4096 / randomTickSpeed) |
| blocktick | `blocktick X Y Z [fluid]` | the scheduled tick run now; state before and after |
| tickwarp | `tickwarp N` / `stop` / `status` | the next N server ticks back to back (full ticks: only the wait goes); end line `end=done ticks= ms= tps=` |
| watch | `watch X Y Z TICKS EVERY [what=state\|inv\|tank\|be] [face=]` | a `t=` line every EVERY ticks, then `end=done` |
| recipes, rdetail, bytype, uses, makes | as `/zq` (`TEXT`, `SERIALIZER`, `ITEM`); `max=` on the first three only | recipe lines (`part=additives\|fluids\|numbers\|results\|start\|fields\|stepN` extras in rdetail; additives = an IE arc furnace's, `N*COUNTxID/ID/...` with every accepted item, 2026-12-23; a `stepN` line carries `fluids=in:<id>@<n>mB` or `-`) |
| food, item, attrs | `food ITEM` etc. | food values read stack-sensitive; item class, stack size, use ticks; attribute modifiers per slot |
| reg, tag, tagsof | `reg KIND REGEX`, `tag KIND TAG`, `tagsof ID` | KIND item, block, fluid, entity, block_entity_type, effect, potion, enchantment, recipe_serializer, menu, sound, attribute, biome |
| potion, states | `potion ID [ING,ING]`, `states` | registered and brewing outputs; block-state count against 2^20 |
| season | `season BIOME[,BIOME...]` | one line per biome: `type` (Creative Atmosphere's cached season type, `SeasonTypes.tagged`, read reflectively; `null` = untagged), `enabled`; error `Creative Atmosphere not loaded` without the jar |
| floating | `floating X Z R [dim=]` (R up to 64) | sand, red sand and gravel with air or cave air right below, y 0 to 140: up to 10 `block pos` lines, then `n`, `shown`, `skipped_columns` |
| under | `under X Z RCHUNKS [IDTEXT\|-] [DIM] [earth=TAG]` (RCHUNKS up to 32) | per structure start in the loaded chunks (first 30, sorted by id in each chunk; the SQ-EFB judge, `efb_judge.py under` reads it): `id chunk box pieces cols unloaded_cols air_below air_max over6 water_below water_max base_water base_earth ring foreign`; then `starts`, `skipped_chunks`. Earth tag default `creativeworldgen:earth_fill/earth` |
| cavespot | `cavespot X Y Z [r=40] [sees=flowing] [biome=ID] [dim=]` (r 8 to 64) | camera spot for a cave shot (2026-12-23, CQ-FTW-01): 3 x 3 x 3 cave air at least 4 under the surface, 6 to 12 blocks from an exposed target with a free sight line, best view of up to 250. `sees` is a comma list of ids, `#tags` and `flowing` (water that is no source), the first that gives a spot wins. `sees feet=x,y,z yaw pitch` (for `tp`), `target target_block seen open spots targets surface biome skipped_columns`; error `no cave spot within r`. Forceload r + 24 around it first |
| nbt | `nbt ITEM` | `item has_tag tag share_tag potion`; a bare id gets `/zq nbt`'s fixed tag `{Potion:"minecraft:water",CustomPotionColor:1}`, `id{snbt}` its own |
| natspawn | `natspawn X Z CATEGORY [calls=1000] [keep] [y=A..B] [list=TYPE,..\|all] [nbt=KEY]` (calls up to 50000) | vanilla `NaturalSpawner.spawnCategoryForChunk` run CALLS times on the loaded chunk at X Z without the mob cap (spawn lists, spawn rules, Forge spawn events, player distance 24 to 128 and the pack's shared group data are the real path; a player or bot must stand in range); mobs discarded after each call unless `keep`. One line per type `type n baby pct first first_baby` (first = the first mob of a call, the first of its pack), then `calls mobs chunk category biome nearest_player spawn_dist ms` (vanilla spawns nothing within 24 blocks of the world spawn point, so a chunk there gives almost no mobs). Added 2026-11-30 for SQ-PSM-09. Since 2026-12-23 it counts the mobs that joined the level (a cow swapped for a moobloom counts as the moobloom; `replaced`, `refused` on the summary line), `y=` draws the start positions from those layers (caves, islands), `list=` prints each such mob: `mob pos biome on was nbt` (`on` the block below, `was` the type it replaced, up to 200 lines) |
| spot | `spot X1 Z1 X2 Z2 BLOCK\|#TAG [win=16x16] [step=16] [y=A..B] [span=N] [air=1] [biome=ID\|#TAG]` (area up to 256 x 256, loaded chunks) | the window with the most matches (that block, `air` air blocks above, not on leaves, in that biome) inside one band of `span` layers: `x z x2 z2 y at n windows skipped_columns` (`y` the band's bottom, `at` one match); `n=0` and no place without a match. For rows that need a snow field, an ice sheet or a cave floor instead of fixed coordinates |
| metaparts | `metaparts X Z RCHUNKS [load] [avoid=TAG] [exempt=TAG]` (RCHUNKS up to 16) | each part of every Creative Worldgen meta start: `meta chunk part pos biome exempt near hits` (`hits`: corners and center in the biome tag `avoid`, default `creativeworldgen:coast_river`; `near`: that tag within 96 blocks; `exempt`: the meta is in the structure tag `exempt`, default `creativeworldgen:meta/coast_ok`), then `metas parts bad skipped_chunks`. `load` generates structure starts (no terrain) where there are none: the one verb that may load chunks |
| sleep / wake | `sleep SEL X Y Z`, `wake SEL` | the selected mob or player really sleeps in the bed there (`sleeping`, `pose`; a player's `refused` reason), or gets up |
| trades | `trades SEL` | one line per trade offer (`a b result uses max xp out`), then `offers` |
| chore | `chore SEL harvest\|chop\|hunt\|fish\|prospect\|none [as=PLAYER]` | a Minecraft Comes Alive villager starts that chore as if PLAYER (a bot will do) had asked; `none` drops it |
| lootroll | `lootroll TABLE N [origin=x,y,z] [dim=]` | N rolls of a loot table, `items` summed by id, `empty` rolls; nothing is dropped |
| keg | `keg X Y Z [dim=]` | a Brewin' and Chewin' keg (2026-12-23): `pos step name heat speed time total recipe want valid`; `step` (1 cold to 5 hot) and `speed` (percent) are what the ferment runs on, set at its last heat reading, `heat` is the live value; `want` / `valid` the recipe's temperature step and whether it ferments now; `recipe=none` without one |
| rack | `rack X Y Z [dim=]` | Vinery wine storage: `part=spot` (`kind_name` sunny, cellar, cold_ or warm_ of both, `rate` in percent now), then per bottle `part=wine` with the kind and rate it was stored at and its age, then `wines` |
| heat | `heat X Y Z [dim=]` | Creative Atmosphere at a block: `world` (surroundings), `at` (with the sources), `keg` and `keg_step` (as a keg there reads it), `n` and `sources=TEMP@WEIGHT,...`, `w` after one behind a wall |
| multiblock, mbfill | `multiblock NAME X Y Z [slotN=ITEM] [tankN=FLUID@MB] [energy=N] [as=]`, `mbfill X Y Z [the same options]` | an Immersive Engineering multiblock placed from the mod's template (lowest corner at X Y Z, not turned) and formed as by a hammer; `mbfill` loads, or without options reads, a formed one by any of its blocks: `master type running energy queue items tanks` |
| hurts, setenergy | `hurts SEL TICKS`, `setenergy X Y Z N [face=] [store=FIELD]` | each hit the selected mobs or players take (`t source amount final health_before`), then `end=done n amounts`; the energy a block holds (`before energy max`; an Immersive Engineering connector's source buffer is `store=storageToNet`) |
| fishroll | `fishroll N X Y Z [as=NAME] [held=ROD] [detail]` (N up to 20000) | N catches of the fishing table with a hook in the water at X Y Z, the player and the rod's luck, each sent through Forge's ItemFishedEvent; `luck open_water canceled caught_enchanted items`, then `part=extra`: what listeners dropped at the player (Book Fishing's books; never spawned) with `levels`; `detail` lists enchantments |
| schematic | `schematic save NAME X1 Y1 Z1 X2 Y2 Z2`, `schematic print NAME X Y Z anchor=x,y,z [gunpowder=64]`, `schematic play X Y Z`, `schematic status X Y Z` | a box saved to `schematics/uploaded/cdevtest/`; that schematic deployed at `anchor` and put into the Schematicannon at X Y Z; `play` a second later starts it (loading the schematic pauses the cannon); `state status placed to_place missing inventories creative_crate` |
| tickets | `tickets [max=6]` | what keeps chunks loaded: the holders by ticket level (`full partial unloading unfinished`), the unload queues, `forced`; then `part=type` per ticket type: count, levels and up to `max` chunk positions |
| reloadrace | `reloadrace` | the next datapack sync (after a /reload) runs as if another /reload were loading its tags: KubeJS's recipe event open, its tag view empty; `forced=sync`, then `restored=sync` (missing when a listener threw) |
| waituntil | `waituntil X Y Z STATE TIMEOUT` | `end=ok\|timeout t= seen=` once the block is STATE (`id` or `id[prop=value]`, unnamed properties free); TIMEOUT in ticks, runs with `tickwarp` |
| waitcount | `waitcount SEL MIN MAX TIMEOUT` | the same once the number of selected entities is in MIN..MAX |
| layerdump | `layerdump` | plan_post_scratch_1115b.md D0: every block with an integer `layers` / `layer` / `height` / `snow_layers` / `thickness` property, min, max, collision and outline height per value (pixels), class `in_tag` (`creativeatmosphere:passthrough_layers`), `d1_out` (D1's out rows) or `new` (owner question); `tag_without_property` lines; file `kubejs/exported/passthrough_layers_dump.json` |

SEL is a target selector without spaces (`@e[type=#zq:villagers,limit=1]`).

Acting player: `as=NAME` is an online player or perfBot bot; without it a Forge fake player of that dimension (profile
`[cdevtest:<dim>]`, one per dimension: a cached fake player keeps its first level) stands above the target, inventory
cleared each call. `tickwarp` pulls `MinecraftServer.nextTickTime` (SRG `f_129726_`, reflection) back to now at the end
of each tick; random ticks near players, block ticks and every tick event run as normal. Random ticks still need a
player near the chunk (bot or real): for a box without one, `randomtick`.

**perfBot test verbs** (`/pbot`, member `members/perfbot`, code `BotTestVerbs.java`, lines `[cdevtest] verb=pbot.<verb>`):
`attack NAME TARGET [weak]` (Player.attack, charged unless weak), `interact NAME TARGET [main|off]`, `punch NAME POS
[FACE]` (left click on a block), `break NAME POS`, `useitem NAME [main|off] [TICKS]` and `eat NAME [main|off]` (a real
ticked use: the bot's own tick counts the use down; end lines `end=finish` with food and saturation, or `end=released`),
`hunger NAME FOOD [SAT]`, `sneak NAME on|off`, `look NAME YAW PITCH`, `lookat NAME X Y Z`, `moveto NAME X Z
[walk|sprint] [TIMEOUT]` (forward input and yaw each tick, the server's physics, a jump when blocked; end line
`end=reached|stuck|timeout|stopped` with ticks, distance and speed; `moveto-stop NAME`), `inv NAME get | set SLOT ITEM
[COUNT] | clear | select SLOT` (0-8 hotbar, 9-35 main, 36-39 armour feet to head, 40 off hand), `vulnerable NAME on|off`
(default off), `pickup NAME on|off` (items and XP orbs; default on), `ack NAME on|off` (the bot answers server teleports as a client
does; default on), `channel NAME CHANNEL [REPLY]` (the bot tells the server it knows that mod channel and answers each message on it
with an empty message numbered REPLY; without REPLY it prints `asked`, how many it was sent; 2026-12-23). These flags survive a respawn. `use NAME POS` goes on to the held item's own use, aimed at the block,
when the block takes no action (reply `use <result> item`). **Loading Protection:**
every bot is exempt one tick after it spawns: a HIGHEST-priority login listener puts the bot one block above its target
before that mod records the login spot, so the spawn teleport counts as a move (the mod is not read or patched).

`close NAME` closes the menu a use opened, as Escape does (reply `closed=<menu class>`, or `closed=none`).

**How a bot differs from a real player** (`BotPlayer` extends `ServerPlayer`; checked against the code). A test that
rests on a row marked "no" needs a real client.

| Behavior | Bot |
|---|---|
| Class checks | the same: mods look with `instanceof ServerPlayer` / `Player`. An exact `getClass() == ServerPlayer.class` check misses a bot; only Blueprint's `PredicateAttackGoal` and It Takes a Pillage's `ShieldGoal` have one |
| Movement, fall damage, item use, attack cooldown | yes, driven by the server tick (`doTick`, `checkFallDamage`, `moveto`, `useitem`) |
| Death | logged in again at the same spot; its data goes through `restoreFrom`, so `PlayerEvent.Clone` and the respawn event fire. No death screen and no walk back to a bed or anchor |
| Teleport answers | yes (`ack`, default on) |
| Menus | opened by a use, closed only by `close` |
| Mod channels | none, unless told with `channel` |
| Move packets | no: a mixin on `handleMovePlayer` (the Shocked lock) or an anti-cheat check never sees a bot |
| Anything client-side (key presses, screens, toasts, sounds, particles, rendering) | no |

**Creative Compat reload** (plan_post_scratch_1115b.md E2; registered only when `creativecompat` is loaded, classes in
`creativedevtools/compat/`): `/cdevreload compat` (server, permission 3) and `/cdevreloadclient compat` (client
command, the client's own config; registered on a client only) call `CompatConfigReload.reload()` and print
`[cdevreload] compat: <result>`. Forge's watcher misses a save by rename (`sed -i`, atomic-save editors). `/cdevbench
passthrough` now names `Neighbours.SIDES` / `FACES` (Compat keeps `RING` / `CUBE` only as deprecated aliases).

**Own config watcher** (Creative Common, not Devtools; plan_post_scratch_1115.md G11, cause in
plan_post_scratch_1115b.md E3; built 2026-11-17). Forge's watcher (night-config 3.6.x) registers only MODIFY and skips
events with a count over 1, so on Linux a hand save of a toml almost never reloads and a rename save never does.
Common's `config/OwnConfigWatcher` starts at load complete (client and server), takes over every COMMON and CLIENT
config file under `config/` whose mod id is in `OwnConfigLogic.OWN_MOD_IDS` (the Creative jars, Sol: Raspberry Pie,
Exposure, Power Grid, Tempad and the bundle members with their own file: Farmer's Delight, Hearth and Harvest, Miner's,
Rustic, Roll, Delightful, Salt, Vinery, Brewin', Baby Mobs, More Mooblooms; **assumed** list), removes night-config's
watch on each of those files and watches their folder for MODIFY and CREATE. After 1 s without events on a file it runs
`ConfigReload.reload` (Forge's path: load, back up and correct when out of spec then save, `afterReload`, dispatch
`ModConfigEvent.Reloading` to the owning mod) and logs `[creativecommon] <file> reloaded`. No double reload: Forge no
longer watches those files. Loop guard: the content applied at start and after each reload (correction save included)
is remembered; a due file with that content is skipped (own save, touch). A file that fails to parse is logged and kept
at its old values until the next save. Third-party configs and world server configs keep Forge's watcher. Off switch:
JVM argument `-Dcreativecommon.configWatcher=false`. `ConfigReload.reloadMod(modId)` is public for a later general
`/cdevreload <modid>`; `/cdevreload compat` still calls Compat's own `CompatConfigReload` (left as is). Headless test:
`tools/test_config_watcher.sh` (debounce, guard, own ids, JDK watch sees in-place and rename saves). Queue rows:
SQ-PS15B-26 (in-place and rename saves without a command), SQ-PS15B-27 (loop guard, touch, other mods), CQ-PS15B-04
(client toml); SQ-PS15B-12 keeps the `/cdevreload compat` path.

Moved from the KubeJS probes (D4): the reusable verbs of `zq_probe.js`, `c2`, `c3`, `zact`, `wo`, `zp`, `zsneak`,
`leaf_pile`, `leaf_decay` and the generic verbs of the `hh_*`, `s5`, `zc4`, `zp9`, `pwg_p6/7/8`, `zpth`, `ztp` probes;
each file's header names the replacing verb and what stays (a `MIGRATED 2026-11-15` line). `season`, `floating`,
`under` and `nbt` followed on 2026-11-16 (pure parts in `GroundJudge.java`, harness-tested; the verbs in
`TestJudges.java`), and `zq_probe.js` is retired: `prep_srv.sh` no longer copies it, its header maps each `/zq` verb to
its replacement. `nbt` prints the stack's tag as the game holds it; Rhino's view of a stack (`typeof getTag`) has no Java
equivalent and stays a per-feature probe question. Every feature reader stays KubeJS.

## 3. Rules

- Commands keep their names; config keys keep their names and comments.
- patcherMod never imports Devtools. A Common class that needs a probe exposes a hook (section 1).
- Devtools never ships: no `IN_TREE_MODS` row, no payload, side `dev`.
- Recipe ids of the test recipes changed namespace (rule 3.9); item ids did not.

## 4. Tests

Scratch server (SQ-CDV, `scratch_queue.md` (removed 2026-12-01)) and in game:

- [ ] **CDV-01 Load:** `logs/latest.log` has `[creativedevtools] loaded` with the member list `[cdevperfbot, cdevcapture]`
  and no ERROR for `creativedevtools`; `config/creativedevtools-common.toml` has `[debug.*]` and
  `[worldgen.mass_place]`; `creativeengineering-common.toml` has neither after a start.
- [ ] **CDV-02 Commands:** `/cdevgen list`, `/cdevperf status`, `/cdevplace status`, `/recipescan`, `/dumpworldjei`,
  `/dumpspawns`, `/flowerworld` exist (tab completion) and run; `/dumpall` reports every dump ok.
  `/dumpall` still blocks the server for one tick while it converts (about 27.5 s, measured 2026-12-06, SQ-TL-13); accepted
  for a dev command (owner, 2026-12-09).
- [ ] **CDV-03 Scripts:** `logs/kubejs/server.log` has `[creativedevtools] server scripts ready` and no
  `writeExportJson` / `guardThrowable` ReferenceError; the test recipes show in JEI under `creativedevtools:` ids.
- [ ] **CDV-04 Probes:** with `[debug.block_state_sync] enabled = true` a dedicated server writes
  `logs/cdev_block_state_ranges_server.txt`; with `[debug.level_random] probe = true` the log shows no
  `[LevelRandomProbe]` error at world load. Both off again afterwards.
- [ ] **CDV-05 Without Devtools:** with only Creative Common (no Devtools jar), the server starts, no `/dumpall`, no
  `/cdevgen`, no Flower Test world type, removed items still lose their tags (`/recipescan` gone).
- [ ] **CDV-06 Flower Test:** the world type "Flower Test" is listed on a dev client and builds its table.
- [ ] **CDV-07 /cdevtest and bot verbs:** scratch rows SQ-TX-01 to -18, CQ-TXR-01 (layer dump, Compat reload) (queue section "Scratch testing tools, item 3").
  Headless: `bash tools/scratch_query/cdevtest_harness/run.sh` prints `PASS 27` (2026-11-15).
- [ ] **CDV-08 Own config watcher (Creative Common):** a save of an own toml (in place or by rename) applies about 1 s
  later with one `[creativecommon] <file> reloaded` line and no command; a touch or the reload's own correction save
  adds none; third-party tomls unchanged. Rows SQ-PS15B-26, SQ-PS15B-27, CQ-PS15B-04. Headless:
  `bash tools/test_config_watcher.sh` prints `ALL 23 OK` (2026-11-17).
- [ ] **CDV-09 /dumpcropharvest:** writes `kubejs/exported/crops/crop_harvest_audit.json` with Quark read (`quark: true`,
  replant and click counts above 0); also part of `/dumpall`. Row SQ-CDV-09. Offline: `python3 tools/crop_harvest_coverage.py`
  (`/cdevgen run crop_harvest_coverage`) checks it against `tools/crop_harvest_rules.json` (crops.md 6, `farming/crops #3`).

## 5. Install (game closed)

`./gradlew :creativeCommon:installToMods :creativeDevtools:installToMods --offline` together: patcherMod without Devtools
loses the tools, Devtools without the new Creative Common fails on the missing hooks. Not part of any player payload.

## 6. History

- 2026-11-01: carved (wave 1, beside Calendar). Framework, Java and script moves, hooks in Common, dev-only side,
  perfBot and clientCapture nested. Compile-verified; not installed or booted.
- 2026-11-15: `/cdevtest` (world, data, tick warp and random tick verbs) and the perfBot test verbs with the Loading
  Protection exemption (scratch testing expansion item 3). Built, harness PASS, not installed or booted; SQ-TX queued.
  Same day 15:50: `/cdevtest layerdump` (pass-through D0), `/cdevreload compat` and `/cdevreloadclient compat` (E2),
  `/cdevbench` on `Neighbours.SIDES` / `FACES`.
- 2026-12-04: `sleep`, `wake`, `trades`, `chore`, `lootroll`, `waituntil`, `waitcount`; bots answer teleports (`pbot ack`)
  and use the held item when a block passes (generators-and-tests #33, #37, #38, #51).

Lines moved out of code comments (2026-11-17, plan_rules_fixes.md section 17):

- 2026-10-19: 3000 until 2026-10-19: too coarse for rare biomes (1 sample = 0.033 %) (kubejs/data/creativedevtools/kubejs/dump/dump_climate.js)
- 2026-11-07: interface APIs (JEI rows and pages, WTHIT lines, potion fluid tooltip) moved to Creative Compat 2026-11-07 (development/creativeDevtools/build.gradle)
- 2026-11-09: /zq under's default earth tag, under its owning jar's namespace since 2026-11-09 (development/creativeDevtools/src/main/java/com/SaintAlfonzo/creativedevtools/test/TestJudges.java)
- 2026-11-15: D1 rows marked out (owner, 2026-11-15): Create Deco coin stacks, Control Engineering logic cabinet, Copycats (development/creativeDevtools/src/main/java/com/SaintAlfonzo/creativedevtools/test/TestLayers.java)
- 2026-11-16: The last verbs moved from {@code /zq} (tools/scratch_query/zq_probe.js, retired 2026-11-16): season (Creative Calendar's cached season type, read reflectively so Devtools loads without Calendar), floating (sand and gravel over air), under (structure starts judged on their placed blocks, the SQ-EFB judge) and nbt (an item stack's NBT as the game holds it) (development/creativeDevtools/src/main/java/com/SaintAlfonzo/creativedevtools/test/TestJudges.java)
- 2026-11-17: The [debug] and [worldgen.mass_place] config sections moved whole from creativeengineering-common.toml into the Devtools config, same keys and paths (DevtoolsConfig.java)
- 2026-11-17: IE arc-recycling diagnostics moved from Creative Common's CreativeEngineering.onServerStarted into IeRecyclingDiagnostics (IeRecyclingDiagnostics.java)
- 2026-11-17: The /zq data verbs (recipes, rdetail, bytype, uses, makes, food, item, attrs, reg, potion, tag, tagsof, states; owner decision D4) and the judge verbs season, floating, under, nbt moved into /cdevtest; the /zq probe is retired (TestData.java, TestJudges.java)
- 2026-11-30: `/cdevtest natspawn` runs the real natural spawner on one chunk without the mob cap, for the baby squid, glow squid and dolphin share (SQ-PSM-09; the water mob caps of 5 never let 60 of a type gather); pure tally `SpawnTally` in the cdevtest harness (TestSpawns.java, SpawnTally.java)
- 2026-12-23: probes for the r1222 batch faults (TODO `generators-and-tests #85`): `/cdevtest spot` and `metaparts` (TestSpots.java), `natspawn` counts what joined the level and takes `y=`, `list=`, `nbt=` (MB-97's plain cow was the mob a swap had thrown away), `under` ends with `parts=` (the structures inside a meta start, so a located castle is found in its meta; SQ-NW-05)
- 2026-12-23: verbs for the draft rows of r1224: `keg`, `rack`, `heat` (TestBrew.java), `multiblock`, `mbfill` (TestIe.java), `hurts`, `setenergy` (TestHits.java), `fishroll` (TestFishing.java), `schematic` (TestSchematic.java), `reloadrace` (TestReloadRace.java) and `/pbot channel` (BotConnection.java). Each needs its mod only when called (`X not loaded` without it). Rows: tools/scratch_query/batches/r1224/verbs_heat.qb, verbs_shock.qb, verbs_misc.qb

Scratch run r1126q (2026-11-26, [scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md) 7.2): SQ-CDV-04 PASS (30 createmechanicalcrafting recipes plus the sequenced assembly test).
