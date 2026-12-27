<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Bug session plan (2026-12-16)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of one build and test session that closes as many
bug rows as possible, lowest effort first. Row status and row text stay in `todo.csv`: this plan links row ids. Causes
marked "suspect" are not proven. Everything here was read from code, logs and run verdicts. **Finished 2026-12-17**, except the D1 work (R21, `mob-and-block-tweaks #16`).

Open decisions: [plan_bug_session_1216_decisions.md](plan_bug_session_1216_decisions.md). Rows that keep another plan in
their `plan` field are worked here too; log them in the row as "plan_bug_session_1216".

## Owner rulings

All by AskUserQuestion, 2026-12-16.

| # | Item | Ruling |
|---|---|---|
| R1 | Scope | Groups A (text, data, tools), B (small Java, known cause) and C (diagnosis first). Group D stays out (section "Not in this session"). |
| R2 | Test runs | The session may start scratch servers and the capture client by itself, one game at a time. |
| R3 | Ruled changes that ride along | Wild crops and mushrooms, waystone spacing 250, End gravity system (step 5). |
| R4 | `mod-integration #215` | The fault seen: the fuse is lit and the weapon never fires. |
| R5 | `gear-tuning #11`, copper tools | All five copper tools become a step between stone and iron at mining level 1: 180 uses, speed 5.0, damage bonus 1.5, enchantability 9. The "1.5" mining level is removed completely; its 14 blocks (iron ore among them) need a stone tool. |
| R6 | `gear-tuning #11`, Rose Gold | Follows the new copper values and stays the best of both: mining level 1, 180 uses, damage bonus 1.5 from copper; speed 12 and enchantability 22 from gold. |
| R7 | `alcohol #1` | Teas go on coasters. The tooltip is right, the test texts change. |
| R8 | `mob-and-block-tweaks #13` | Phantom Bane from Caffeinated must be hidden; the owner saw it in game. Caffeinated lists it as a part. |
| R9 | `loot/tables #8` | The Bumpy Filter joins the chests that give the other Exposure Expanded filters. |
| R10 | `worldgen/biomes #9` | The shadowlands clusters are accepted; the test limit goes from 1500 to 3000 blocks. |
| R11 | `earth-fill #1` | Ground matching leaves gravel alone; the test accepts it. |
| R12 | `biomes #23` | Probe the wet drift column once more, during generation. |
| R13 | `performance-and-server #40` | Mixins for both causes; chunks that are not loaded are skipped. |
| R21 | `mob-and-block-tweaks #15`, D1 | Nether mob loot ON (also XP). All example configs of Per-Dimension Game Rules are dropped from `config/pdgamerules-common.toml` too (owner, 2026-12-17). Task: new row `mob-and-block-tweaks #16`. The patch `tools/scratch_query/batches/r1217/step4_nether_loot_held.patch` only flips loot and is not applied; the example removal is extra work. Copy the edited config to `configs_edited/root_config/config/` |

## Before the first build

1. The rerun drive r1216tr must be finished: [RUNNER.md](testing/RUNNER.md) no longer says `State: running`.
2. That session's uncommitted files (94 on 2026-12-16 22:15) are committed by it first. Steps 1 and 2 touch some of the
   same jars (Creative Compat, Brewing, Worldgen).
3. `python3 tools/session_role.py impl`, and no other session in that role.
4. `python3 tools/jarstamp.py pending`: four jars were built and not installed (Power Grid, Atmosphere, Common, Loot).
   They go in with the first install.

## Order

Steps 1 and 2 share one build and one test run; steps 4 and 5 share the second.

| Step | What | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 0 | Close rows that already pass; queue the outdated failures | agent | no code (2026-12-16) | rows closed or queued; verdicts in [run doc](testing/scratch_run_2026-12-17.md) | none |
| 1 | Group A: text, data, tags, tools | agent | built 2026-12-16 (986f0162d) | run 1 judged 2026-12-17: SQ-BS-01, -03, SQ-RSP-23, SQ-CBP-07 PASS; SQ-BS-02, -04 FAIL (rerun in run 2) | none |
| 2 | Group B: small Java fixes | agent | built 2026-12-16 (a7a2c4618, e28ded99b) | run 1: BR-98, SQ-BS-05, CQ-BS-11 to -13, CQ-BS-31, -32 PASS; BR-107 FAIL (harness) | none |
| 3 | Build, install, run 1: tests of 0 to 2 plus the readings for group C | agent | installed (jar_archive/installed.csv) | run 1 done 2026-12-17: server PASS 19, FAIL 6, BATCH-FAULT 4; client PASS 13, FAIL 7, BATCH-FAULT 10, LOOK 2 | none |
| 4 | Group C: fix what run 1 explains | agent | built 2026-12-17 (79d8dd642, 1fcba3fd8, 46f77f559, 29a392f63; client fixes 802cb61ca to cbe7e4bc7) | judged 2026-12-17 (r1217b, r1217br): rows closed or tiered, see the item table below | step 3 |
| 5 | Ruled changes (R3) | agent | built 2026-12-17 (211098a8b, dcd672d9c, 9232f2325, 91f49531e; held halves 0fa348992) | judged 2026-12-17 (r1217b, r1217br): wild crops, mushrooms, End gravity PASS; waystones PASS, name screen by the owner | step 3 |
| 6 | Build, install, run 2, reruns | agent | installed 2026-12-17 | r1217b, r1217br, r1217c, the client reruns and STRS-35 judged: all pass ([run doc](testing/scratch_run_2026-12-17.md) sections 3 to 7) | none |
| 7 | Finish: rows, writeups, test lists, changelog, `check_all.py --docs` | agent | done 2026-12-17 | docs only | D1 ruled (R21), work in `mob-and-block-tweaks #16`; owner looks in [user_checks.md](testing/user_checks.md) |

If the session has to end early, stop after step 3 or step 6: both leave installed, tested jars.

## Step 0: no code

The row logs below end with a FAIL, but a newer verdict in `perf/runs/` is a PASS. Check every test of the row, then set
the tier or close it.

| Rows | Newest verdict |
|---|---|
| `corpses #2` | SQ-LOOT-08 PASS (r1213b1): ocean corpses are now counted apart |
| `creativedelight/members #37` | SQ-VTD8-03 PASS (r1213b1): a batch takes 2400 ticks, the failing run waited 3600 for three |
| `crops #67` | SQ-WCD-01 PASS (r1213b1), client tier open |
| `structures/new #5` | SQ-WGE-14 PASS (r1213b4) |
| `server-stability #4`, `#8` | SQ-WGE-05b PASS (r1213b1) |
| `structures/metas #12` | SQ-TER-04 PASS (r1213b1) |
| `food/seasoning #6` | SQ-SALT-06 PASS (r1213b0) |
| `creativedelight/framework #3`, `creativedelight/members #9` | SQ-DNR-E-02 PASS (r1213b5) |
| `creative-compat-publish #34` | SQ-MG-54 PASS (r1212Lreh) |
| `alcohol/brewinport #6`, `creative-delight-members #7`, `hostile-delight #4` | SQ-OM-01, SQ-EDL-05, SQ-W4D-08 PASS (r1212Lreh) |
| `generators-and-tests #73`, `#74` | `qrerun.py` keeps the live row; no dated comment left in the two files. Confirm with `check_all.py --only comment_dates` |

Outdated failures, rerun in run 1 before anyone writes code:

| Test | Row | Why |
|---|---|---|
| SQ-FTH-36 | `mod-integration #40` | failed 2026-12-04, the width tolerance for cows came 2026-12-09 |
| SQ-FTH-33, SQ-FTH-64d | `mod-integration #38`, `#51` | last run 2026-12-03 and 2026-12-02 |
| SQ-PS15-15 | `hearth-and-harvest #15` | ruled 2026-12-11: the row adds all three items at once |
| SQ-SHB-52 | `mod-integration #44` | test fault fixed; the courier half was never looked at |
| SQ-RSP-23 | `drinks #24`, `food/drinks #12` | the row no longer expects cup recipes |
| SQ-WGE-00 | `conventions #40` | the Creative Worldgen config and its backup match again |
| BR-107, FBB-13 | `blockrunner #35`, `temperature #32` | test rows fixed, not rerun |

## Step 1: group A

In this order, cheapest first.

| # | Row | Work | Test |
|---|---|---|---|
| A1 | `alcohol #1` (R7) | Texts of AL-91 and AL-93 in [alcohol.md](alcohol.md), expectation in CQ-AL-01 | CQ-AL-01 |
| A2 | `worldgen/biomes #9` (R10) | Limit 3000 in SQ-WGE-01b and [biome_tuning.md](biome_tuning.md) | SQ-WGE-01b |
| A3 | `earth-fill #1` (R11) | SQ-EFB-09 accepts gravel. The badlands half is C8 | SQ-EFB-09 |
| A4 | `loot/lootjs-layer #2` | Drop the `dump_loot_tables.sh` line from `.gitignore` | none |
| A5 | `blockrunner #40` | Comments in `AtmosphereConfig` and `PassTier`, then the live toml and its backup | none |
| A6 | `generators-and-tests #71`, `#72`, `#78` | `qrowlint` flags `## ID (note)` headers; `qrehearse` pulls in the rows another row needs; the capture driver waits longer for a reload and keeps the case of key names (Devtools jar) | tool selftests, CQ-CL-15 |
| A7 | `conventions #40` | Creative Loot's toml has no backup in `configs_edited/`; those of Common and Compat differ a lot from the live files. Find out which side is right before copying | SQ-CBP-07 |
| A8 | `largecontent/mod-additions #31` | Datapack override of Corn Delight's two loot modifiers with the serializer name the installed library registers (`mysterious_mountain_lib:add_loot_table`) | new SQ row: corn in the two chest types |
| A9 | `jei/jei-coverage #6` | Ruled 2026-11-29: check that the two growths work without `sky_access`, then override them without it | boot log has no `sky_access` line |
| A10 | `loot/tables #8` (R9) | Bumpy Filter in the Exposure Expanded chest tables that hold its sister filters, same weight ([exposure.md](exposure.md)) | new SQ row: table rolls |
| A11 | `gameplay/tnt-and-portal #27` | Every Tempad text with "chronon" or "chronoton" says "chroniton"; ids and config keys stay | new CQ row |
| A12 | `potions/potions #2` | Ruled 2026-10-29: Lingerification to 1000, IE Mixer stays 1500, comment in `potions.js` | PO-32 |
| A13 | `jei-coverage #40` | Hide the potion, splash, lingering, arrow and spike entries of the removed effects | CQ-EF-01 |
| A14 | `wthit #20` | `wthit_icons.json` dates from 2026-10-20, before Immersive Posts was cut to 6 materials: export again, fix CQ-WL-03. If `surface_audit.json` still lists the block, its generator is at fault | CQ-WL-03 |
| A15 | `performance-and-server #1` | Last client log: 92 failed recipes, 51 of them named in warnings. Switch off by id the ones whose item is gone (Railways tracks and Dramatic Doors for cut Biomes O' Plenty woods, 5 golden foods, singles from 5 mods). Read what the other 41 are | failed recipe count at boot |

## Step 2: group B

| # | Row | Cause and fix | Jar | Test |
|---|---|---|---|---|
| B1 | `creative-split #21` | `FBAssets.build()` reads two settings before Forge loads the client config. Read the toml file directly there | Frostbitten Backport | FBB-35, CQ-FBB-35b |
| B2 | `gear-tuning #11` (R5, R6) | The mixin compares with the stone tier, Everything Copper passes `ICopperItem.COPPER_TIER`. Give all five tools the new tier, Rose Gold tools too; remove `needs_copper_tool`, its tier registration and the `copper` level in `tag_helper.js`, and move its 14 blocks to `needs_stone_tool`. Check the copper and Rose Gold knives, the JEI and tooltip texts and [gear_tuning.md](gear_tuning.md) 2.11 | Equipment, Common, Delight (knives) | new SQ row: level, speed and uses per tool; iron ore drops with stone, gold ore does not drop with copper |
| B3 | `cooking/kitchen #35` | Ruled 2026-12-05 (CR-D4): Farmer's Delight drops the board item on a creative pickup. Mixin on `CuttingBoardBlock.use` hands it back | Delight | new CQ row |
| B4 | `blockrunner #25` | A hanging player moves at air speed, which ignores the walk value. Scale the air input by `denseWalk` while surrounded ([brief](briefs/plan131_snow_blockrunner.md) E35) | Atmosphere | new SQ row: 5, 6 and all neighbors give one speed |
| B5 | `mob-and-block-tweaks #13` (R8) | The effect is added without icon and particles, and `CompoundEffects` already lists it as a part. Suspect: the inventory effect list draws effects that have no icon. Filter hidden ones there, and check the tooltip and JEED show the part | Common | new CQ row: HUD, inventory, tooltip |
| B6 | `jei-coverage #42` | Our plugin fills Armor Trims' pages before its category is registered in some rebuilds. Skip when the category is missing, fill when it arrives | Compat | CQ-SH-03, with several JEI rebuilds |
| B7 | `jei-coverage #41` | The log names five recipes without a page: `keep_ivy`, `merge_vial`, `sack_dye`, `shaderbag_downgrading`, Quark chests. Add candidate grids to `CyclingCraftingPages`, or an acknowledged skip where a page makes no sense | Compat | CQ-JC-04, CQ-JC-08 |

## Step 3: build, install, run 1

- `python3 tools/check_all.py --fast --changed --code`, build and install each changed jar once (`:creativeDelight:` for
  its members), commit per step, push to `agent_staging`.
- Run 1 with skill `scratch-test`: server drive first, then one client launch. Prescreen the rows before the drive.
- Run 1 also takes the group C readings below, so step 4 starts with evidence.
- Faults of a test row are fixed and rerun in the run. A FAIL of the product goes to step 4, with at most two fix tries per
  row; after that it is logged and left.

## Step 4: group C

| # | Row | Reading in run 1 | Suspect and fix |
|---|---|---|---|
| C1 | `mod-integration #215` (R4) | Light the cannon, mortar and giant cannon: placed by hand, after a chunk reload, and generated by a structure. Read `fuse` and `firing` each second | The cannon counts down in a block tick it schedules itself when placed. If that tick is lost, or the block came from a structure, it never runs again. Fix: schedule the tick when the fuse is lit |
| C2 | `seasoning #38` | Which recipe answers popcorn + salt | A recipe without the salted note wins, or popcorn is missing from the saltable foods |
| C3 | `blockrunner #26` | BR-100: damage of a pig from 10 blocks on 1, 4 and 8 layers | The share absorbed by a shallow pile is lost for mobs |
| C4 | `tooling/scratch-1115-follow-ups #23` | SQ-PS15B-23 with position and ground state of the adult cow each tick; the calf is fine | Width of the adult: its box touches neighbor columns with another stand height |
| C5 | `gear-tuning #10` | Speed and pitch per tick, with and without a rocket running | The brake keeps a minimum upward speed, or the rocket is still pushing |
| C6 | `gameplay/tnt-and-portal #3` | SQ-TN-13 with a removal log per piece | 4 of 24 pieces go early in one sector: they hit something standing there |
| C7 | `mod-integration #41` | SQ-FTH-42: does the fourth mob unload, despawn or die | A mob that unloads keeps its record and is never refunded |
| C8 | `earth-fill #1` | The two badlands starts of r1215s (a watchtower, a jungle outpost) | Ground matching does not reach these two structures |
| C9 | `biomes #23` (R12) | Probe during generation at the known cell of seed 8675309 | Placed by the drift, or ice melting after it |
| C10 | `performance-and-server #40` (R13) | STRS-35 before the change, as the baseline | Cloud Storage spawner: skip far chunks that are not loaded (small, first). Immersive Portals collision redirect: same rule; portal crossing by foot, boat and minecart must still collide. Compare only runs of the same machine boot |
| C11 | `mod-integration #206` | One copper door placed by hand | By code only the test world's doors are wrong (`visible=false`, lone halves): fix the test world, close the row if the placed door is right |
| C12 | `farming/crops #42` | WTHIT line on grass, fern, flower and a real crop | Ruled 2026-12-05: none on plants without growth stages. Close if so |
| C13 | `mobs/tweaks #2`, `gameplay/time #4` | MT-38 with a position read; TI-30 and TI-31 | No cause known from code. Fix only if the reading names one |
| C14 | `temperature #20` and the r1215 client list | FBB-01b and the 14 failures without a proven cause: CQ-PA-03, CQ-FX-03, CQ-LB-02, CQ-MT-02, CQ-MT-03, CQ-MB-10, CQ-GR-50, CQ-CB-02, CSW-05, CQ-JO-04, CQ-WL-04, CQ-WL-14, CQ-YMB-11, FBB-37 | Several logs say "no screen open" or "no line matches", which points at the test row. Fix rows and rerun; a product fault becomes its own row |

## Step 5: ruled changes (R3)

| Row | Ruling | Jar |
|---|---|---|
| `wild-crops #19`, `#22`, `fungi-delight-port #3` | R14 to R17 of [plan_scratch_fixes_1213.md](plan_scratch_fixes_1213.md) | Delight |
| `structures/rates-and-groups #11` | R20 of the same plan; the distance is fixed in Waystones' own code, so it needs a mixin | Worldgen |
| `misc-gameplay #14` | CA-31 of [plan_creative_atmosphere.md](plan_creative_atmosphere.md). One system for End gravity; Create: Gravity's shrinking must not stack. Settles SQ-ATM-28 | Atmosphere |

Worldgen tests of steps 4 and 5 share fresh worlds (CR-119, SQ-FGD-13, SQ-WGE-05a, -05b, -14, CWG-13, SQ-EFB-09).

## Step 7: finish

- Rows through `tools/todo.py`; writeups and test lists of the touched features; client looks in
  [user_checks.md](testing/user_checks.md).
- Changelog bullets for what a player notices: copper and Rose Gold tools, iron ore, cobwebs, the cutting board, siege
  weapons, the Bumpy Filter, corn in chests, Tempad texts, hidden potions, lingering batch size, wild crops and mushrooms,
  waystones, End gravity, smoother flight into new land. Tools, comments and test fixes get none.
- `python3 tools/check_all.py --docs`, commit, push.

## Not in this session

| Rows | Why |
|---|---|
| `performance-and-server #48` | Memory kept per `/reload`: the holder is unknown and needs heap dumps |
| `performance-and-server #8`, `#49` | Distant Horizons crash is pinned (CR-D3); the update to 3.4.1 may settle it and is its own job |
| `mod-integration #167` | Seen once, not reproduced |
| `pack/server #8`, `#12`, `#34` | Investigations with low effect |
| `worldgen/biomes #7`, `textures/art #8` | Need a place or a play audit first |
| `gameplay/tnt-and-portal #34`, `#39`, `#5` | Tempad checks by hand, and behavior changes |

## Running changes

- 2026-12-16 22:33: plan written from 2946 rows, the run reports of 2026-12-10 to 2026-12-16 and code reads; R1 to R13 ruled.
- 2026-12-17 (steps 1, 2): group A and B built (986f0162d, a7a2c4618, e28ded99b): Corn Delight chest loot, the Bumpy Filter's chest source, Tempad chroniton texts, 1000 mB lingering batches, one copper tool tier with Rose Gold following (R5, R6), cutting board in creative, cobweb speed, hidden compound parts, Armor Trims and cycling JEI pages, 143 dead recipe files off, surface audit skips dummy blocks. Defaults A7, A9, A10, A11, A15, B2, B5, B6 in the decisions doc.
- 2026-12-17 (step 3): run 1 judged; verdicts in [scratch_run_2026-12-17.md](testing/scratch_run_2026-12-17.md). Readings C1 to C13 gave the causes fixed in step 4.
- 2026-12-17 (step 4): siege fuse tick, bleed-out names the killer, Dramatic Doors recipes dropped in code, players skip unfinished chunks, shrapnel on the ground, sunk mobs no longer hop, drift keeps the shore block (79d8dd642, 1fcba3fd8, 46f77f559, 29a392f63). Defaults C3, C4, C6, C9, C10 in the decisions doc.
- 2026-12-17 (step 5): End gravity as one system (211098a8b), cave mushrooms, lush cave carrots, waystone distance 250 (dcd672d9c, 0fa348992), Trinket Case key on both sides, Miner's Delight names for Central Kitchen (9232f2325).
- 2026-12-17 (client fixes): Frostbitten Backport starts without its 26.4 assets, pancake plate count, lunchbox JEI pages, all rows of the potion pages, capture driver click (802cb61ca to cbe7e4bc7).
- 2026-12-17 (step 7, docs half): writeups, test lists, changelog bullets and user checks written; no row set to Complete while run 2 (r1217b) runs. Contradictions found are listed in the hand-over.
- 2026-12-17 (step 7, rows): closing pass over the run verdicts (r1217, r1217b, r1217br). Complete: `alcohol #1`, `creative-split #22`, `wild-crops #19`, `fungi-delight-port #3`, `gear-tuning #11`, `jei-coverage #41`, `#44`, `#45`, `wthit #23`, `blockrunner #25`, `#35`, `gameplay/tnt-and-portal #27`, `largecontent/mod-additions #31`, `mod-integration #44`, `#215`, `mooblooms #7`, `farming/crops #42`, `hearth-and-harvest #15`, `drinks #24`, `earth-fill #1`, `biomes #23`, `mob-and-block-tweaks #13`, `generators-and-tests #71`, `#72`, `#80`. Client or play tier still open (server tier passed): `loot/tables #8`, `blockrunner #26`, `gameplay/tnt-and-portal #3`, `misc-gameplay #14`, `structures/rates-and-groups #11`, `worldgen/biomes #9`, `cooking/kitchen #35`, `temperature #32`. Also Complete: `wild-crops #22` (SQ-BS-41 PASS in r1217br). Left open: `gear-tuning #10` (brake with a running rocket does not win: needs a ruling), `jei-coverage #40`, `#42` (CQ-SH-03b has no verdict), `#43`, `seasoning #38`, `wthit #20` (dump by hand), `storage-and-item-loss #20` (owner look), `potions/potions #2` (PO-32 not run), `conventions #40`, `performance-and-server #1` (SQ-BS-04 not rerun), `#40` (STRS-35), `mob-and-block-tweaks #15` (D1), `mod-integration #38`, `#40`, `#41`, `#206`, `creative-split #21`. New rows: `generators-and-tests #81`, `#82`, `jei-coverage #46`, `loot-tables #7`, `texture-tooling #8`.
- 2026-12-17 (finish): `performance-and-server #40` needed three more rounds: our season lookup, the player's own tick, Forge's chunk load per position and the world's tick of a player all waited for unfinished land (c9438db5a). Also Complete: `performance-and-server #1`, `conventions #40`, `potions/potions #2`, `jei-coverage #40`, `#43`, `seasoning #38`, `generators-and-tests #78`, `gear-tuning #10`. New: `performance-and-server #50` (MCA's villager queue).
