<!-- SPDX-License-Identifier: GPL-3.0-only -->
# plan_1.3.1 section 1.2: open Bug rows, investigation and execution plan

Written 2026-12-01 (plan session, read-only investigation). Rows: [todo.csv](../todo/todo.csv); plan:
[plan_1.3.1.md](../plan_1.3.1.md) 1.2 and 4. Status lives in the rows; this brief holds causes, fix steps and order.
Scratch verdicts cited are `perf/runs/<run>/<step>_res/verdicts/<test>.json`.

## 1. Summary

| Row | Verdict | Class | Jar |
|---|---|---|---|
| `pack/server #25` | Fix: hold falling blocks that tick in a chunk with no entity ticking (medium confidence) | Java fix | Creative Worldgen |
| `pack/server #37` | Test rewrite only: new baseline from a fresh boot | test | none |
| `performance-and-server #19` | Cause clear: `ItemMerges` reads `getItem` on unrolled loot containers | Java fix | Creative Common |
| `jei/jei-coverage #8` | Likely Armor Trims' JEI category (crown is an armor item); needs a profile | client diagnosis | none yet |
| `farming/crops #42` | Not reproducible offline; every key exists; tall grass hides lines by design | client check, likely close | none |
| `gameplay/time #4` | Unchanged: needs TI-30/TI-31 in game | client diagnosis | none yet |
| `creative-calendar #2` | Row fault (time of day); SQ-SG-02/-03 PASS r1130pub | close | none |
| `mobs/tweaks #2` | Unchanged: needs MT-38 in game | client diagnosis | none yet |
| `items/jars #7` | Duplicate of `jars #15`; fix built and installed, rerun pending | rerun, close #7 into #15 | Creative Compat (installed) |
| `gear-tuning #1` | Unguarded Equipment recipes for absent mods/tag | KubeJS fix | Creative Equipment |
| `hearth-and-harvest #2` | Mixed: one product bug (hemp straw), one probe/expectation fault (litters), rest unread | Java fix + row reads | Creative Delight |
| `hearth-and-harvest #7` | SQ-HH-1563 cause unproven; diagnostic row first | diagnosis | Creative Delight (if a fix) |
| `new-blocks #1` | SQ-PS15-27 PASS r1130pubr, -27b PASS r1130pubr2 | close | none |
| `seasoning #30` | Row fixed (randomTickSpeed 0), rerun pending | rerun | none |

## 2. Rows

### `pack/server #25` Generated falling blocks fall on first tick

- State: `development/creativeWorldgen/.../worldgen/GeneratedFallingBlocks.java:39-47`, `mixin/FallingBlockHoldMixin.java:22-26`
  (`updateShape` held during post-processing or a settling fluid tick), `mixin/ProtoChunkTicksFallingMixin.java`
  (generation ticks dropped). r1128q s84 SQ-GFB-02: 96 falling blocks (61 sand, 35 gravel) after the warp [193 before].
- Cause (medium): the hold is time-boxed. `FirstTickWater.onFirstTicking` (`FirstTickWater.java:59-69`) opens the
  window at post-processing (chunk reaches FULL), keyed on game time. A Chunky-generated chunk in the border ring
  reaches FULL long before it block-ticks; when it later becomes block-ticking, the window has closed, so the first
  fluid ticks and neighbor updates there schedule falls. The falling entity spawns in a chunk whose entities do not
  tick and is saved mid-air (perf.md 13.2). Chasing every trigger keeps leaving gaps.
- Fix (recommended, decision D1): treat the symptom at its source. New mixin on `FallingBlock.tick` (`m_213897_`)
  HEAD: on a `ServerLevel` with `holdGeneratedFallingBlocks` on, when `!level.isPositionEntityTicking(pos)`
  (`m_143340_`), cancel (no entity spawned). The block stays put until the next neighbor update in an entity-ticking
  chunk, the owner's rule "hold until a block update near it" (2026-10-27). Keep the existing two mixins. Document in
  perf.md 13.2; config comment in `WorldgenConfig`/`CWGConfig` (copy to `configs_edited/` if the toml text changes).
- Build: `:creativeWorldgen:build`, `:creativeWorldgen:installToMods`.
- Tests: SQ-GFB-02 (near 0 after the warp), SQ-GFB-03/-04 (held block falls on a neighbor change); new perf.md test
  PF-41: sand over air in an entity-ticking chunk still falls at once (vanilla play unchanged).
- Changelog: yes, family Performance: "Fixed: sand and gravel generated over caves no longer pile up as frozen falling
  blocks at the edge of loaded chunks."

### `pack/server #37` Boot ERROR baseline

- State: owner ruling 2026-11-29: rewrite SQ-WGE-08 against the current baseline. The `.qb` rows were removed with the
  scratch queue (2026-12-01), so the test becomes a writeup test.
- Current client boot (`logs/latest.log`, 2026-12-01): 496 ERROR lines; the largest groups are 69 x "Adding duplicate
  value NoneBiomeModifier to registry" and Every Compat "Failed to generate recipe ... recipe template returned null"
  (pairs per post/drawer). A server boot needs its own count.
- Fix: no code. New test PF-42 in perf.md: fresh server boot, count ERROR lines and
  group them by logger and message stem; PASS when every group is in a baseline CSV (`perf/boot_error_baseline.csv`,
  new) and the total is within 10% of it. Decision D2 on where the baseline lives.
- Changelog: no (dev only).

### `performance-and-server #19` Swap scan unpacks loot chests

- State: `development/creativeCommon/.../swap/ItemMerges.java:258-275` `blockEntity` wraps any `Container` in
  `of(Container)` whose `get` is `c.getItem(i)` (197-200); `onServerTick` 378-401 does up to `CHUNKS_PER_TICK = 32`
  (72) chunks with no time cap. `RandomizableContainerBlockEntity.getItem` calls `unpackLootTable(null)`: loot rolls
  without the opener, and treasure/explorer maps run a structure search on the server thread (3562 ms call).
- Cause: high confidence (profile names `ItemMerges$1#get` -> `Container.getItem` under chunk work).
- Fix (decided 2026-11-29: skip unrolled loot, 2 ms budget):
  1. Accessor mixin `RandomizableContainerBlockEntityAccessor` on field `f_59605_` (`lootTable`); in `blockEntity`,
     return 0 when it is non-null. Entities: `ContainerEntity.getLootTable()` (`m_214142_`, public) non-null ->
     skip in `entity`.
  2. `onServerTick`: stop when `System.nanoTime()` passes start + 2 ms (keep 32 as a hard cap); the rest stays queued.
  3. A rolled chest is still rewritten on open (`onContainerOpen`) and on the next load.
- Build: `:creativeCommon:build`, `:creativeCommon:installToMods`, restart.
- Tests: perf.md PF-43: a fresh world with a desert temple and a shipwreck loaded: no
  `LootTable` tag removed by the scan (cdevtest be read before and after), and the bot-load profile shows
  `ItemMerges#onServerTick` under 2 ms per tick; SQ-PF row on the srvshallow bot preset.
- Changelog: yes, family Performance: "Fixed: long server stalls while exploring new chunks with loot chests."

### `jei/jei-coverage #8` Flower crown JEI freeze

- State: crown is `immersive_weathering:flower_crown` (`item_dict.js:11407`), an armor (helmet) item. Pack has
  `armortrims-1.19.2-1.3.3.jar`, whose JEI plugin (`compat/jei/ArmortrimsRecipeCategory`) builds trimmed copies of
  armor stacks. The owner's guess (2026-11-02) fits: a uses lookup on an armor item may build every pattern x
  material trim recipe for it.
- Cause: low-medium confidence; not provable offline.
- Next: client check (owner): uses on the crown, then on an iron helmet and a leather helmet as controls, with the
  Spark client profiler running (`/sparkc profiler start`, stop after the freeze). Same freeze on the controls ->
  Armor Trims for all armor; crown only -> crown-specific (IW item class).
- Fix options after that: hide the Armor Trims JEI category (KubeJS JEI hide, Creative Common), or exclude
  non-vanilla armor from it if the mod's config allows. Decision D3 after the profile.
- New test JC-35 in jei_coverage.md (uses on the crown opens in under 1 s). Changelog: on fix, family JEI.

### `farming/crops #42` Grass crop season lines

- State: `CropSeasonTooltip.java:45-80` and `compat/WthitCropSeasons.java:47-90` use only
  `creativeengineering.crop_season.*`, `creativeengineering.wthit.crop_season_here.*` and `desc.sereneseasons.<season>`;
  all exist (Calendar `en_us.json`, Serene Seasons 8.1.0.24 `en_us.json`). GRASS type (`CropSeasons.java:91`) is off
  in winter only, so a grass block shows one "off: Winter" line. `displayTypeOf` (203-206) returns null for GRASS on a
  `BushBlock`: tall grass and grass bushes show no lines by design.
- Cause: raw keys not reproducible on the current jar (likely a pre-carve jar on 2026-11-04); "nothing" on tall grass
  is the designed behavior.
- Next: client check (item tooltip and WTHIT on grass block, tall grass, a leaf pile). Lines as above -> close.
  Decision D4: should tall grass show the winter line (recommended: no, keep it quiet).
- Changelog: no.

### `gameplay/time #4` Clock frozen while sleeping

- State and cause: unchanged since [briefs/gameplay_time.md](gameplay_time.md) section "time #4" (Better Days bed
  clock, `SleepGui.renderClock`; offline checks found nothing). No new evidence in logs.
- Next: TI-30 and TI-31 (time.md) in one client session, then the decision tree in that brief. Queue `CQ-NEW-01` is
  gone with the scratch queue; the row's tests are TI-30, TI-31.
- Fix and jar: Creative Calendar client mixin or a Better Days config line, after TI-31. Changelog on fix.

### `creative-calendar #2` Grass does not spread

- State: owner 2026-11-28: fix the rows and rerun; SQ-SG-02 now sets noon. r1130pub s14: SQ-SG-02 PASS, SQ-SG-03
  PASS (also r1126, r1126q).
- Cause: row fault, the failing runs read the patches at night (light below 9 stops spread).
- Close: status Complete. Changelog: no.

### `mobs/tweaks #2` MCA villagers glitch while sleeping

- State and cause: unchanged since [briefs/mobs_tweaks.md](mobs_tweaks.md) "tweaks #2" (candidates b pose flapping,
  c vehicle, d server nudging). Next: MT-38 with a `Pos` read, then the fix it points to (Creative Common client mixin
  or a bed POI fix). Changelog on fix.

### `items/jars #7` and `jars #15` Create pump and Supplementaries jar

- State: `development/creativeCompat/.../compat/JarFluidPipes.java:56-67` calls `SoftFluidRegistry.onDataLoad()` at
  `ServerStartedEvent` (commit 5940f33ee). Cause (logged on `jars #15`, 2026-11-29): Moonlight fills its Forge ->
  soft fluid map only on datapack sync (a player join); the failing runs had no player. Installed: Creative Compat
  `1.0.0+d42da0849` (installed.csv 2026-12-01 22:09), so the fix is in `mods/`.
- Next: rerun SQ-JFP-01 to -05, -01b (no player online) and MJ-15 to MJ-18. On PASS: `jars #15` Complete and
  `items/jars #7` Complete as a duplicate (D5).
- Changelog: no: a real server always has a player join before anyone pumps, so players never saw it.

### `gear-tuning #1` Equipment NCH errors off the full pack

- State (`kubejs/data/creativeequipment/kubejs/equipment/`, shipped in the Equipment jar via `scriptTrees`):
  `archery.js:79-97` Torch Arrow recipes use `i.torch_arrow` = `quark:torch_arrow` (`item_dict.js:1254`) with no
  guard -> `arrow_to_1_air`, `3_arrow_to_1_air`; `camera_bag.js:14-24` uses `exposureextras:*` bags
  (`item_dict.js:564`) -> `leather_to_1_air`; `shield.js:26` gold shield needs `i.any_rod_gold` = `#forge:rods/gold`
  (`item_dict.js:1604`), empty without the mod that fills it.
- Cause: high confidence (missing guards; harmless on the full pack).
- Fix: wrap each block in `if (global.has(...))` (as `end_gear.js:54`); for the tag, the tag helper's has-check
  (`global.tags`) or guard on the providing mod. Decision D6: guards (recommended) vs. teaching NCH to skip outputs
  that resolve to air (wider, touches Creative Common).
- Build: `:creativeEquipment:build`, `:creativeEquipment:installToMods`.
- Tests: GR-46 in gear_tuning.md: Common + Compat + Calendar + Equipment boot logs no NCH ERROR from Equipment;
  SQ-CC12-02, SQ-CIF-04b with Equipment in the set. Changelog: no (only reduced mod sets, not the pack).

### `hearth-and-harvest #2` Scratch FAIL repeats

Open after r1128q/r1129q3 (228, 448, 1300 PASS):
- SQ-HH-1273 (product bug, high): `development/creativeDelight/members/hearth/.../loot/HHLootModifiers.java:114-121`
  `isMature` reads only an IntegerProperty `age`; IE hemp has an enum `growth` (bottom0 to bottom4, top0), so every
  stage counts as mature and young hemp drops straw. Fix: also handle an EnumProperty named `growth`: mature at the
  last `bottom*` value or any `top*` value. Changelog: yes, family Hearth and Harvest: "Fixed: young hemp no longer
  drops straw when cut with a pitchfork."
- SQ-HH-1232 (probe or expectation fault, medium): `event/AnimalEvents.java:96-113`; config `litterMaxExtra = 2`,
  bonus 1. Truffle pairs should average 13/9 + 1 = 2.44 extra (about 733 per 300), the row expects 864 to 963 (written
  for max 3); the run gave 303 = the no-truffle average (1.0), so the probe's pigs did not carry `FD_TruffleBred` at
  `BabyEntitySpawnEvent`. Fix the row: expected range from the config (690 to 780) and set the flag the way Fungi
  Delight does (feed a truffle). Product change only if a fed pair still reads no flag.
- SQ-HH-227 (calf "Test failed"), SQ-HH-262 (tank empty, expected 500 mB sweet berry juice): cause not read; next read
  the r1126q2a s80 row logs and the writeup lines (HNH tests) before any code.
- SQ-HH-307 (wild mums 1 of 8 over 64 plains chunks): rate below the documented 1/5 per chunk; read the mum patch
  feature's placement (rarity filter, biome tag) next.
- Build when fixed: `:creativeDelight:build`, `:creativeDelight:installToMods`.
- Decision D7: split 1273, 1232, 307 into own rows (recommended) so `#2` can close per finding.

### `hearth-and-harvest #7` SQ-HH-1563 sunflower stem

- State: `block/SunflowerStemBlock.java:60-66` grows on `rawBrightness >= 9` and `ForgeHooks.onCropsGrowPre`
  (1 in 8). Fails since r1126q2a, passed r1120nv. Creative Calendar `warm_dry` is fertile in summer
  (`CropSeasons.java:86`), so the season type alone does not refuse it.
- Cause: unproven. Candidates: a Calendar or Serene Seasons `CropGrowEvent.Pre` deny for this block, light at the
  stem (row places it under something), or the farmland turning to dirt under it.
- Next: row prints the stem block state and light before and after, the Calendar refusal log, and a bonemeal control.
- Changelog: on fix only.

### `new-blocks #1` and `seasoning #30` (Testing)

- `new-blocks #1`: row fault (Supplementaries placeable sticks); SQ-PS15-27 PASS r1130pubr s03, SQ-PS15-27b PASS
  r1130pubr2 s04. Close: Complete.
- `seasoning #30`: batch fault (random tick melted the ice); row fixed in 5940f33ee, no rerun since. Rerun SQ-PS15-07.

## 3. Build steps (one code session per jar, in order)

1. Creative Common: `performance-and-server #19` (accessor mixin, loot skip, 2 ms budget). Restart needed.
2. Creative Worldgen: `pack/server #25` (`FallingBlock.tick` entity-ticking hold).
3. Creative Delight: `hearth-and-harvest #2` SQ-HH-1273 (hemp `isMature`); later `#7` if the diagnostic finds a
   product cause.
4. Creative Equipment: `gear-tuning #1` guards.
5. No jar: `pack/server #37` test and baseline; row fixes SQ-HH-1232, diagnostic rows SQ-HH-1563, -227, -262, -307.
6. One scratch run after 1 to 5: SQ-GFB-02/-03/-04, PF tests, SQ-JFP-01 to -05/-01b, SQ-PS15-07, SQ-HH set,
   SQ-CC12-02, SQ-CIF-04b. One client session (owner): TI-30/TI-31, MT-38, JEI crown profile, crop #42 check.

## 4. Decisions (recommended first)

- D1 (`pack/server #25`): A. hold in `FallingBlock.tick` when the chunk does not tick entities; B. key the window on
  the chunk's first block tick instead of FULL; C. census-only until the trigger is named.
- D2 (`#37`): A. baseline CSV under `perf/` with a perf.md test; B. a `tools/check_known`-style allowlist in the test
  runner.
- D3 (`jei #8`, after the profile): A. hide the Armor Trims JEI category; B. exclude non-vanilla armor; C. remove
  Armor Trims.
- D4 (`crops #42`): A. tall grass stays without lines, close after the check; B. show the winter line on tall grass.
- D5 (`items/jars #7`): A. close as duplicate of `jars #15` on its PASS; B. keep both open.
- D6 (`gear-tuning #1`): A. `global.has` guards in the three scripts; B. NCH skips air outputs quietly.
- D7 (`hearth-and-harvest #2`): A. split 1273, 1232, 307 into own rows; B. keep one umbrella row.
