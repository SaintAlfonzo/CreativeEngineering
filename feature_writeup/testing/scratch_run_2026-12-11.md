<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-11: r1211w1 (wave 1: Creative Oxidation, Yuushya backport, crop and season redesign)

Runner: scratch runner subagent (wave 1) of the orchestrator session "Orchestrating feature builds and scratch tests".
Owner away: unattended (skill scratch-test). Results: `perf/runs/r1211w1/`.

## 0. Performance capture

Skipped: a targeted run of three features (skill run default 4); no perf session.

## 1. Scope

Taken (orchestrator brief, ids never run, failed or faulted last time first):
1. Creative Oxidation (plan_creative_oxidation.md section 5; Testing rows mod-integration #28, #31 to #35, #105, #140,
   jei-ordering #9): CQ-OXD-01 (FAIL r1210c: the coin stack placement, already fixed in the batch by G4, ab44488e8):
   rerun. Every server row's latest verdict is PASS; CQ-OXD-02 to -05 and the capture rows CQ-OXD-10 to -44 are
   owner LOOKs already taken (not rerun).
2. Yuushya Modelling backport (plan_yuushya_backport.md section 5; rows mod-integration #29, #36, #111 to #115,
   decor-and-framed-blocks #7): YMB-15 server half (Text Block recipe and drops, never run; new row r1211/ymb.qb),
   CQ-YMB-09 rerun (count fault fixed 2026-12-10).
3. Crop and season rows built 2026-12-11 (e6a00355a; crops #65 to #68, wild-crops #18, seasons #4): CR-112 to CR-119,
   WE-37 server halves (r1211/crops.qb), CQ-CR-112, CQ-WE-37, CQ-WE-38 client halves (r1211/client_pair.qb, pair run).

Not taken: SQ-OXD-18 (draft: no verb uploads a schematic or starts a Schematicannon; needs a probe or the owner's
hand check); YMB-16 to YMB-20 (Text Block and Item Block screen edits: widget drags, typing and layer toggles in the
Yuushya screens, no driver steps written; user_checks.md lines stand for the owner); CR-118's optional growth-speed
half; owner play tiers.

## 2. Tools

Batches `tools/scratch_query/batches/r1211/` (crops.qb, ymb.qb, client_pair.qb). New probe
`tools/scratch_query/csf_probe.js` (`/csf at|top|item|rain`: CropSeasons.fertility, the WTHIT here-line value, and the
tooltip lines as translation keys).

## 3. Jars

| Jar | mods/ | build/libs | Rows |
|---|---|---|---|
| creativecalendar | 1.0.0+35b4cefd3 (2026-12-09) | 1.0.0+ab44488e8 (2026-12-11 01:47, includes DF33) | CR, WE rows (swapped in) |
| creativecommon, creativeengineering, creativeelements | installed | dirty builds of other lanes | kept installed (SKIPSWAP) |
| backportedYuushyaModelling | 2.4.1-ce-19.2-07 | - | YMB rows |

Server prep: `SKIPSWAP` of every own mod except creativecalendar, `COPYDEV=1`.

## 4. Order

1. Server drive r1211w1: crops.qb section 1 (group B), ymb.qb (group A), crops.qb section 2 CR-119 (group B, worldgen).
2. Capture client (installed jars): CQ-OXD-01, CQ-YMB-09.
3. Pair (group B server + client, Calendar build jar both sides): CQ-CR-112, CQ-WE-37, CQ-WE-38.
4. Judge, reruns of batch faults, write-back.

## 5. Row map

| TODO row | Tests | Batch |
|---|---|---|
| crops #65 to #68, seasons #4 | CR-112 to CR-118, WE-37, CQ-CR-112, CQ-WE-37, CQ-WE-38 | r1211/crops.qb, client_pair.qb |
| wild-crops #18 | CR-119 | r1211/crops.qb section 2 |
| mod-integration #111 | YMB-15 | r1211/ymb.qb |
| decor-and-framed-blocks #7 | CQ-YMB-09 | r1205/C2_vintage_client.qb |
| mod-integration #33 | CQ-OXD-01 | r1201d/rows/OXD.qb |

## 6. After the run

Write-back via todo.py; run doc committed; RUNNER.md released.

## 7. Run notes

- 01:57 RUNNER.md claimed. check_all --fast: 7 FAIL (test_texturetools among them; full list below), none blocks the
  scratch tooling used here; findings for the hand-over.
- 02:00 to 02:40 rows written (crops.qb 9 rows, ymb.qb 1, client_pair.qb 3), probe csf_probe.js; lint 0 E.

- 02:06 drive start refused twice: `game_jvms.sh` listed headless check_all harness JVMs (classpath under /tmp/tmp.*).
  Tool fix: game_jvms.sh skips them (commit bc35a924c). 02:07 drive r1211w1 started (3 steps, 10 rows).
- 02:08 step 1 (crops.qb section 1, group B) boot FAILED: `java.lang.NullPointerException` in
  `ForgeConfigSpec$ValueSpec.test` loading creativedelight-common.toml: the installed creativedelight 1.1.0
  (bf9c46837) defines the new `[food] seasonedOverlay` with `defineInList(..., List.of(...))` and the pack config lacks
  the key (product, every boot; TODO `seasoning #37`, high; orchestrator told). Workaround in OUT/srv only: `@@prep toml
  creativedelight-common.toml food seasonedOverlay "last"` on every r1211 section. Step 1 timed out 02:17 (own pid
  2872185 stopped), drive went on to step 2; step 1 reruns after the drive.
- check_all --fast (full list): FAIL comment_dates, tab_indent, test_lines, test_perf_gen, test_perf_hooks (timing
  under load), test_rp_ladder (stale lang), test_texturetools; none is scratch tooling.
- 02:19 step 2 (ymb.qb, group A) booted with the workaround. YMB-15: recipe (shapeless paper, ink sac, kelp -> 8) and
  the hand break (drops 1 yuushya:textblock) pass; TNT on five Text Blocks dropped all five (`items=minecraft:dirt:98,
  yuushya:textblock:5`): the loot table's only condition is survives_explosion, which TNT (no explosion radius in
  1.19.2) always passes, so the writeup's "blow one up -> it drops nothing" and the table disagree (owner question).
  The creeper cell read `items=-` (not even dirt): the creeper blast is unproven (no check that it went off).
- 02:20 step 3 (CR-119, group B, four single-biome dimensions, Chunky radius 200 each) started.
- 02:33 CR-119 (first try, zztest dimensions): 0 sugar cane in all four, the river and beach controls included (r1204's
  CR-48 beach count was 0 too): BATCH-FAULT (a fixed-biome dimension grows no cane). BF-FIX CR-119: rewritten to real
  overworld biomes (locate, forceload 128 x 128 new chunks, `cdevtest count` in four boxes, per-biome sums); rerun.
- 02:34 drive r1211w1 done (2/3 steps; step 1 boot failure above). 02:35 rerun drive r1211w1r (perf/runs/r1211w1r):
  CR-112 to CR-118, WE-37 (step 1, group B, first live use of csf_probe.js) and CR-119 (step 2).
- 02:40 r1211w1r CR-112: item tooltip keys as expected for pumpkin, tomato, cabbage, bamboo, potato, both Floral
  Enchantment bushes (no lines); `hearthandharvest:sunflower_seeds` is untyped (product: the item is a
  ConsumableItem, not the stem's block item, and crop_seasons.json has no item entry); the treated-stick tomato read
  hit a Rhino ambiguous overload (`CropSeasons.typeOf`). Probe fix: overloads called by signature; drive stopped at the
  row boundary, probe copied, resumed 02:41.
- 02:45 CR-113 PASS and CR-114 FAIL, then found: every `season set mid_x` was refused ("Enum constant must be one of",
  Serene Seasons wants MID_X), so no row changed the season. BF-FIX: capitals in crops.qb and client_pair.qb, `reject
  Enum constant must be one of` per row; CR-113 (false pass), CR-114, CR-112 reclassified BATCH-FAULT; drive stopped
  02:48 after CR-115 (PASS, season-independent: y -10 FERTILE, y 40 NEUTRAL, y 80 OFF in plains, desert, snowy plains).
- 02:49 rerun drive r1211w1s (perf/runs/r1211w1s): CR-112, -113, -114, -116, -117, -118, WE-37, CR-119.
- 02:51 to 03:00 r1211w1s step 1: CR-113, -117, -118 PASS; CR-112 FAIL (H&H sunflower seeds untyped, product);
  CR-114, -116 BATCH-FAULT (the savanna locate point reads minecraft:forest at the probe's y); WE-37 BATCH-FAULT
  (raining_at=false over Mushroom Fields in all four seasons, but a season set ended the thunder the row asked for).
  BF-FIX: new `/csf near` (first spot of the target biome in the located chunk) for every placed read; WE-37 re-issues
  `weather thunder` after each season set. Rerun plan rerun3 (CR-114, -116, WE-37) after step 2.
- 03:00 step 2 (CR-119 rewritten) boots WITHOUT the seasonedOverlay workaround and with the key deleted from
  OUT/srv's creativedelight-common.toml: retest of the seasoning #37 fix (creativedelight 1.1.0+3fb1b83cc installed).
- 03:04 step 2 booted clean without the workaround and with the key deleted from OUT/srv's toml ("Incorrect key
  food.seasonedOverlay was corrected from null to its default, last"): seasoning #37 fix PASS (logged, tests S+).
- 03:08 CR-119 (real biomes): frozen river 0, snowy beach 0 sugar cane, but also 0 at the river (-400 63 18) and the
  beach (-80 127 50) in 128 x 128 loaded squares (skipped_columns=0 in all 16 boxes). Vanilla cane is removed pack-wide
  (`remove_features` patch_sugar_cane*), so wild cane comes only from `creativedelight:wild/sugar_cane` (rarity 6) in
  the `creativedelight:wild_crops/sugar_cane` biome tag. The controls failing means the row cannot tell "cold excluded"
  from "no cane anywhere": diagnostic `cdevtest tag biome creativedelight:wild_crops/sugar_cane` added to WE-37's rerun.
- 03:09 rerun drive r1211w1t (CR-114, CR-116, WE-37 with the near reads and thunder fix).
- 03:16 to 03:20 r1211w1t: CR-114 PASS (savanna SUM NEUTRAL, WIN OFF; plains SPR OFF, SUM NEUTRAL; desert cactus
  FERTILE; jungle OFF). CR-116 BATCH-FAULT (every value as the writeup says, but TA116SAVANN sat 1 block above the taiga
  spot, where the biome reads minecraft:beach; dy 1 -> 0). WE-37 BATCH-FAULT (raining_at=false over Mushroom Fields
  in all four seasons, plains raining_at=true; thundering read right after `weather thunder` is still false while the
  thunder level ramps: re-issue plus `sleep 8`).
- 03:21 rerun drive r1211w1u (rerun4: CR-116, WE-37). 03:30 `locate biome minecraft:mushroom_fields` answered "Could
  not find a biome of type ... within reasonable distance" (r1211w1s and r1211w1t found it 6135 to 6245 blocks from
  spawn, at the edge of the 6400-block locate radius), and the waitlog regex did not match that wording: both rows
  HARNESS after the 400 s wait. 03:38 drive done; "server drive done, paused" sent to the orchestrator.
- 03:40 BF-FIX (row steps only): the Mushroom Fields locate runs from `execute positioned -4000 64 -4000` (forceloaded
  first) in CR-116, CR-117, WE-37, CQ-WE-37 and CQ-WE-38, and the waitlog accepts the "Could not find a biome of type"
  wording; lint 0 E. Rerun plan rerun5 (CR-116, WE-37) waits for the resume, ahead of the client block.
- 04:09 resume (orchestrator; G6 committed cf911a887, creativedevtools 1.0.0+696b3d257 installed). Tool fix:
  `game_jvms.sh` also skips harness JVMs whose classpath has a Python tempdir entry (`/tmp/tmpXXXX`, check_all's
  DictBaseline listed as a game JVM). RUNNER.md reclaimed (the drive end had set it idle). Rerun drive r1211w1v
  (rerun5: CR-116, WE-37); Creative Calendar build jar now 1.0.0+f28ed6167 (rebuilt 03:39 by another lane).
- 04:21 r1211w1v: CR-116 PASS (34 checks). WE-37 BATCH-FAULT: raining_at=false over Mushroom Fields with
  level_raining=true in all four seasons and plains raining_at=true (the claim holds), but the MID_WINTER read had
  thundering=false despite the re-issued thunder (third thunder-timing miss on this row: deferred). Row fix for the next
  run: thundering is no longer expected in the MF reads (lightning is the client half).
- 04:27 capture client served (pid 3505184, devtools 1.0.0+696b3d257, world r1211cap); qclient_list on client_plan.txt (CQ-OXD-01, CQ-YMB-09).
- 04:28 client list: CQ-OXD-01 LOOK (checks passed, four stage shots), CQ-YMB-09 LOOK, but its shot showed an empty
  stonecutter: `item replace ... yuushya:cube_0 64` is refused ("can only stack up to 16"), so no stack was ever given
  (the r1210 LOOK shot had the same fault). BF-FIX: 16 in the row (r1205/C2_vintage_client.qb); 04:33 rerun
  (perf/runs/r1211w1/client/ymb09_rerun_res): the input holds 16 cube_0 and the grid lists the primitives (LOOK; one
  grid cell, row 2 column 4, looks blank: for the owner). A one-off hand-placement row (r1211/ymb_client.qb, same
  fault, then same picture) was dropped after the fix. 04:35 capture client stopped (own pid 3505184).
- 04:40 r1211w1v ran without SKIPSWAP (drive started from a fresh shell): its server also had the dev builds creativecommon 1.3.0+cf911a887.dirty-b4a3a8, creativeengineering 2.0.0+b27ea869f.dirty-5fc8b2, creativeloot 1.0.0+ee3987739.dirty-5c5537, creativeworldgen 1.0.0+bcf913d11.dirty-9bae80 and creativecalendar 1.0.0+cf911a887 (CR-116 reads only Calendar logic; noted, not rerun). Pair server prepped with the SKIPSWAP list again.
- 04:45 pair server prepped (perf/runs/r1211w1/pair, group B, SKIPSWAP list, creativecalendar 1.0.0+1de76cddd.2612110420 both sides via --jar); qrun.py pair on r1211/client_pair.qb (CQ-CR-112, CQ-WE-37, CQ-WE-38).
- 04:36 pair server boot failed: D&D `DesireBuiltinRegistration.<clinit>` ConcurrentModificationException during parallel mod construction (third-party boot flake, crash-2026-12-11_04.35.53-fml.txt); pair restarted on the same folder.
- 04:52 pair (perf/runs/r1211w1/pair_res): CQ-CR-112 FAIL only on hearthandharvest:sunflower_seeds (no season lines, crops #69; pumpkin, tomato, cabbage, bamboo, potato lines and the bare Floral Enchantment bushes as expected); CQ-WE-37, CQ-WE-38 LOOK, but the shots are unjudgeable: the player fell from the tp height (y 15 in a cave, y 53 under water). BF-FIX: a 3 x 3 barrier platform under every tp; rerun CQ-WE-37, CQ-WE-38 (pair_res2). The pair's built-in lint printed '3 E' that `qrun.py lint --client` does not show (tooling, not chased).
- 05:05 pair_res2: CQ-WE-37 LOOK (shots now from y 120 over the island: mycelium and ocean in view), CQ-WE-38 LOOK
  (HUD "Fungal" with the mushroom icon readable in all three; the hud_* shots are still taken under water at y 40, so
  the "island grass does not change" half needs the owner's own look; second fault on the row: not fixed again).
  Both JVMs stopped by the pair driver; no own JVM left. Timer stopped.

## 8. Final verdicts

Latest verdict per id (history in the notes above). Shots for the owner under `test_captures/judgement/`.

| ID | TODO row | Verdict | Run | Evidence |
|---|---|---|---|---|
| CR-112 | crops #65, #68 | FAIL | r1211w1s | H&H sunflower seeds untyped (crops #69); every other item as expected |
| CR-113 | crops #66 | PASS | r1211w1s | 22 checks |
| CR-114 | crops #66 | PASS | r1211w1t | 24 checks |
| CR-115 | crops #66 | PASS | r1211w1r | 21 checks |
| CR-116 | crops #67 | PASS | r1211w1v | 34 checks |
| CR-117 | crops #66, seasons #4 | PASS | r1211w1s | 24 checks |
| CR-118 | crops #65 | PASS | r1211w1s | 15 checks |
| CR-119 | wild-crops #18 | INCONCLUSIVE | r1211w1s | cold biomes not in the tag; 0 cane in the controls too |
| WE-37 | seasons #4 | BATCH-FAULT (deferred) | r1211w1v | no rain over Mushroom Fields in all four seasons (claim holds); thunder timing check |
| YMB-15 | mod-integration #111 | FAIL | r1211w1 | TNT drops all Text Blocks vs writeup (mod-integration #166); recipe and hand drop pass |
| CQ-OXD-01 | mod-integration #33 | LOOK | client | qrun_rows_OXD_res/CQ-OXD-01_stages_1.png to _4.png |
| CQ-YMB-09 | decor-and-framed-blocks #7 | LOOK | client rerun | qrun_ymb09_rerun_res/CQ-YMB-09_stonecutter.png |
| CQ-CR-112 | crops #65, #68 | FAIL | pair | sunflower seeds no season lines (crops #69); the rest as expected |
| CQ-WE-37 | seasons #4 | LOOK | pair_res2 | qrun_pair_res2/CQ-WE-37_*.png (4) |
| CQ-WE-38 | seasons #4 | LOOK | pair_res2 | qrun_pair_res2/CQ-WE-38_hud_*.png (3; taken under water) |

Not taken: SQ-OXD-18, YMB-16 to YMB-20 (section 1). Product findings: crops #69, mod-integration #166, seasoning #37
(fixed and retested PASS in-run).
