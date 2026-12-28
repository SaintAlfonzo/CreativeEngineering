<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch fixes 2026-12-13 plan (2026-12-13)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Scope: open product failures from [scratch_run_2026-12-12b.md](testing/scratch_run_2026-12-12b.md) and
[scratch_run_2026-12-12.md](testing/scratch_run_2026-12-12.md) in four groups (items and cooking; temperature and
weather; mobs and movement; worldgen), then row cleanup. Out of scope: crashes and hangs, nests and power lines,
`SQ-HH-1563`, `CSW-24`, `-25`, `-45`.

Decisions: [plan_scratch_fixes_1213_decisions.md](plan_scratch_fixes_1213_decisions.md) (none open).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "rose wood is dropped, drop that bug" | `stack-sizes #3` is dropped. | 2026-12-13 | chat |
| R2 | "villagers can wear helmets, but it should be a small chance in the head/hat pool" | A dressed head is an armor helmet (leather or goat fur) 20% of the time, else a hat or hood. | 2026-12-13 | chat, AskUserQuestion |
| R3 | "risen strays (from corpses) can rise if everything but armor and items in hands is cleared from inventory, and will only rise with those items (no spawned items)" | A frozen corpse rises once only worn armor and held items are left; the mob wears and holds exactly those, nothing generated. | 2026-12-13 | AskUserQuestion |
| R4 | Huge Fungi mushrooms: "Keep the current density" | No worldgen change; writeup and `SQ-FGD-12m` take the measured rate (about 1 chunk in 11). | 2026-12-13 | AskUserQuestion |
| R5 | "insulated is all same runspeed as rubber, insulated/uninsulated pylon meals rubber/metal, lv button follows other buttons" | Insulated bars, block, door, fence, gate: `soft` 0.88 (rubber). Pylons: `soft` when the face stood on has rubber, else `metal` 1.25 (an upright pylon and every HV pylon are metal). LV button: 1.00 like other small blocks. | 2026-12-13 | AskUserQuestion |
| R6 | "execute snowy conversion like usual, sooner than layers" (answers D9) | Stone-family shapes turn snowy first, then take and melt layers; removing snowy is one more step after the last layer; mining the snow skips it (`mod-integration #163`). | 2026-12-14 | scratchpad and AskUserQuestion |
| R7 | Elements build on test servers: "Add swap, rerun" | `prep_srv.sh` gets a creativeelements SWAPS line (`generators-and-tests #75`); `BR-100`, `SQ-PS15B-23`, `SRM-40` rerun on the current Elements build. | 2026-12-14 | AskUserQuestion (r1214a hand-over) |
| R8 | `CSW-54`: "animals do feel height temps and spawn acclimation builds that in. animals are not prevented from reaching freezing, but frost damage only occurs in extreme cold biomes like iceburgs, ice spikes, frozen mountain biomes, etc." | Replaces [plan_cold_sweat.md](plan_cold_sweat.md) 2.8 "no height" for animals: height counts, spawn acclimation covers the spawn height, freezing is reachable; animal frost damage only in an extreme-cold biome set. Biome set and pull: R11. | 2026-12-14 | AskUserQuestion |
| R9 | `SQ-PS15B-23` (mobs bob above snow pile stand height), `SRM-40` (held snow stops at 7 of 8): "Recheck, then fix" | Rerun both on the current Elements build first; still failing -> Bug and a builder in this plan. | 2026-12-14 | AskUserQuestion |
| R10 | r1214a next step: "Apply test fixes, Investigate SQ-TN-13, Finish the run later" | Step 7 below: `CSW-25` wait 11 s and `FBB-13` summed natspawn runs (row edits); a builder looks into `SQ-TN-13`; the rest of r1214a (4 server ids, client block) runs with the R7 and R9 reruns. | 2026-12-14 | AskUserQuestion |
| R11 | D10 (owner, 2026-12-14): "frozen biome tag, powdered snow/permafrost/other real frost sources are not exempt from animals"; pull "Keep, no longer a cap"; heat "No change" | Animal frost damage in a new frozen-biome tag (frozen and deep frozen ocean, ice spikes, frozen and jagged peaks, snowy slopes, frozen river, Terralith frozen and glacial biomes, filled from the biome dump at build), and also from real frost sources anywhere (powder snow, permafrost, other direct frost blocks). The flat 1 level pull stays but no longer stops freezing. Animal heat rules unchanged. D10 is answered and removed from the decisions doc. | 2026-12-14 | AskUserQuestion |
| R12 | D1 kegs: "No change (Recommended)" | Pack heat scale stays. The keg tests set Mid Summer (or add a second source) before the keg reads (`brewin-port #3`). | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R13 | D2 powder snow: "powdered snow allows horizontal pathfinding/movement for non-frozen/booted mobs and players, and vertical for frozen/booted as well. this way converted mobs can climb out, and converting mobs can try to move out toward the player before converting"; climb: "keep climb at 1/4 vanilla ladder climb speed on side, reduce jump height for unbooted in powdered snow like honey" | Sunk non-cold-adapted, unbooted mobs and players move and pathfind sideways through powder snow; cold-adapted mobs and booted walkers move vertically in it too. Unbooted walkers keep the climb on a side at 1/4 of vanilla ladder climb speed, and jump lower in powder snow, as on honey. Amends CS-40 "quickly" (`blockrunner #36`). | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R14 | D3 sugar cane: "denser rivers and beaches, add to swamps and tropical biomes" | Every beach and river chunk rolls, 64 tries within 7 blocks; wild cane is added to swamps and tropical biomes (`wild-crops #19`). Agent reading: same rate there; no other lake cane returns. | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R15 | D4 cave mushrooms: "allow on stone floors at a low rate in all cave systems, boosted in lush caves where they can grow on moss/clay"; later: "dont allow mushroom colonies on clay" | Colonies of all four mushrooms may stand on stone floors at a low rate in every cave system, at a higher rate in lush caves on moss. Never on clay (`fungi-delight-port #3`). | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R16 | D7 gravel: "dont force but allow gravel, prioritize rooted dirt patches for mushrooms in rare random patches in non lush caves" | Gravel stays a valid floor and nothing places it for mushrooms. Non-lush caves get rare random rooted dirt patches, the preferred mushroom floor there (`fungi-delight-port #3`). | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R17 | "allow cave carrots to spawn in lush caves on moss and heavily boost rate" | `miners_delight` wild cave carrots generate in lush caves on moss at a much higher rate than now (`wild-crops #22`). | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R18 | D5 water mobs: "Feel water changes" | A water mob reads the difference between the current water biome and its spawn water biome: a fish in its own water is comfortable, a warm-ocean fish in a frozen-ocean tank reads cold or freezing (`temperature #110`). | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R19 | D6 Hearth: "invert redstone behavior, redstone should disable and have a tooltip stating so" | Hearth, Boiler and Icebox run by themselves; a redstone signal turns them off; their tooltips say so (`temperature #41`). Agent reading: "by themselves" is Cold Sweat's automatic mode (fuel burns only when a player inside is too cold or hot). | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R20 | D8 waystones: "increase waystone seperation distance to 250, exclude waystone ruins from the village metastructures pool" | The minimum distance between generated waystone pieces goes from 100 to 250 blocks (hardcoded in Waystones' `SinglePoolElementMixin`, so it needs code; the config only has `frequency`). Waystone ruins stay out of village metastructures (no village meta group lists them on 2026-12-14) (`structures/rates-and-groups #11`). | 2026-12-14 | AskUserQuestion 2026-12-14 |

R3 detail, confirmed by the owner 2026-12-13 (AskUserQuestion, [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md) O2): a risen mob drops its corpse gear 100% of the time and does not despawn; Curios,
elytra-slot and inventory items still block rising; loot not yet rolled still blocks it; the risen stray keeps the
clothless texture.

## Order

Steps 1 to 4 are independent; one code session at a time. Test ids per step are in the test queue below.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 0 | Rebaseline: install pending jars (`python3 tools/jarstamp.py pending`), then run queue Q0 | agent / owner starts the run | no | not run | owner asks for the run |
| 1 Items and cooking | `placeable-food #8`, `brewin-port #3`, `brewin-port #2`, `creative-delight-members #9`, `mod-updates #1`, `hostile-delight #9`, `hostile-delight #5`, `item-physics #27` | agent | no | FAIL (r1212, r1212L) | none |
| 2 Temperature and weather | `temperature #118`, `temperature #114` (R3), `temperature #115`, `temperature #110`, `mod-integration #127`, `creative-compat-publish #61`, `#62`, `mod-integration #23` | agent | no | FAIL (r1212L), some predate later changes (Q0) | Q0 |
| 3 Mobs and movement | `blockrunner #36`, `#33`, `#38`, `#39` (R5), `food-tuning #75` | agent | no | FAIL (r1212, r1212L) | none |
| 4 Worldgen | `wild-crops #20`, `#19`, `wild-crops #21`, `fungi-delight-port #3`, `ports/fungiport #2` (R4, docs only), `hearth-and-harvest #21`, `corpses #5`, `locate #7`, `structures/terrain #1`, `mobs/pillagers #6`, `worldgen/biomes #9`, `biomes #23`, `mob-spawns #1` | agent | no | FAIL (r1212, r1212L) | none |
| 5 Cleanup | rows of steps 1 to 4, `potion-buckets #6`, `stack-sizes #3` | agent | no | not run | steps 1 to 4 rerun |
| 6 r1213b fixes | open FAILs and test faults of [scratch_run_2026-12-13.md](testing/scratch_run_2026-12-13.md) 8 (rows logged 2026-12-14 "step 6") | agent | Elements built, not installed | r1214a 2026-12-14: 13/16 steps, Elements fix not tested (old jar) | step 7 |
| 7 r1214a follow-ups | `generators-and-tests #75` (R7), `temperature #132` (R8, R11), `CSW-25` and `FBB-13` row fixes, `CSW-54` rewrite (R8), `SQ-TN-13` investigation (`gameplay/tnt-and-portal #3`), then queue Q7 | agent | no | not run | D10 for the R8 build; Q7 run when the owner asks |
| 8 Decisions R12 to R20 | `blockrunner #36`, `wild-crops #19`, `#22`, `fungi-delight-port #3`, `temperature #110`, `#41`, `structures/rates-and-groups #11`, `electrified-blocks #15` (its plan R125), R12 keg rows | agent | no | not run | none |

## Fix notes

Leads only; each step confirms the cause before changing anything.

- **Test or product first.** `creative-compat-publish #61`: the earlier run says `SQ-MELT-12` ticks the blue ice instead
  of the lava cell. `mod-integration #23` (`SQ-SRM-13`) and `#127`: precipitation and cold sweat were rebuilt after
  r1212L, so read Q0 before touching code. `blockrunner #36`: the 100-tick bound may ignore the 0.25x powder-snow walk.
- **R2.** `MobTemperature` villager dressing and `MobRules.coldPick`: roll the 20% for the head slot only; other slots
  keep CS-176 rates. `CSW-56` currently wants no helmet: rewrite its pass, and check the headless rate tests.
- **R3.** `CorpseDecayMixin` (rise condition, today `corpse.isEmpty()`), `FrozenCorpses.rise` (equip the corpse's armor
  and hands), and `UndeadClothes` must skip risen mobs. Rewrite `CMP-54`, `CMP-55`.
- **R5.** `insulated_*` and the LV button go in `blocktags.js`; pylons need a per-face tier by block state, as the
  facing-aware `sticky` tier does (blockrunner.md 3.2). Any other `insulated_*` block found at build follows the same rule.
- **`wild rice`.** `rice` is in `wild_crops.json` (`warm wet !cliff`), so the earlier note "not in the file" is wrong;
  find why the jungle sample has none.
- **`SQ-SALT-06`** is not in this batch: it may share the rain cause of `SQ-SRM-13`; note it if Q0 shows that.

## Test queue

Server scratch unless marked. Scratch runs start only when the owner asks (skill `scratch-test`). Each row's `queue`
field holds its ids.

| Queue | After | Ids |
|---|---|---|
| Q0 rebaseline | pending jars installed | `SQ-SRM-13` `SQ-SRM-06` `CSW-04` `CSW-40` `CSW-67` `CSW-55` `CSW-56` `CSW-36` `FBB-05` `SQ-MELT-06` `SQ-MELT-12` `CWG-13` `SQ-SALT-06` |
| Q1 items | step 1 | `PL-13` `SQ-AL-16` `SQ-AL-20` `SQ-AL-12` `SQ-AL-13` `SQ-VTD8-03` `SQ-LGM-07` `SQ-HTD-05` `SQ-W3G-06` `SQ-IP-33` |
| Q2 temperature | step 2 | `CSW-56` `CMP-54` `CMP-55` (rewritten) `FBB-05` `CSW-55` `CSW-04` `CSW-40` `CSW-67` `SQ-SRM-06` `SQ-SRM-13` `SQ-MELT-06` `SQ-MELT-12` |
| Q3 movement | step 3 | `BR-99` `BR-100` `SQ-SRM-05` `BR-108` `SQ-PS15B-24` `SQ-BRA-03` `SQ-RPI-110`, plus a new BR test for the insulated and pylon speeds |
| Q4 worldgen | step 4 | `SQ-WCD-01` `SQ-W3D-13` `CR-119` `SQ-W4W-06` `SQ-W4W-03` `SQ-FGD-13` `SQ-FGD-12m` `SQ-HCS-03` `SQ-LOOT-08` `SQ-DNR-E-02` `SQ-TER-04` `SQ-SB-08` `SQ-WGE-04b` `SQ-WGE-05b` `SQ-WGE-14` `CWG-13` `MS-28` |
| Q7 r1214a follow-ups | step 7 | on the current Elements build: `BR-100` `SQ-PS15B-23` `SRM-40` (R7, R9); r1214a not run: `SQ-EFB-03` `SQ-EFB-09` `SQ-WGE-04b` `ST-240` (`qrun.py drive resume r1214a` once prep_srv swaps Elements); after the row fixes: `CSW-25` `FBB-13` `CSW-54`; client: `CSW-44` `FBB-01b` `FBB-03b` `FBB-10b` `CQ-RE-01` (`perf/runs/r1214a/client_list.txt`), `IP-64` own launch; `CQ-IP-64` pair |
| Client, hand | steps 2, 3 | `CMP-55` (look), `CSW-56` (look), the new BR speed test (feel) |

## Cleanup (step 5)

1. Set each row from its rerun verdict (`todo.py set` / `log`); a row whose test still fails becomes `Bug`.
2. `potion-buckets #6`: close it (no code change, owner 2026-12-13).
3. Writeups and test lists: insulated and pylon tiers (blockrunner.md), villager helmets and corpse rise (cold sweat
   writeups), huge mushroom rate (R4).
4. Done 2026-12-14 (step 6, RD.qb grep skips `[stack_sizes]`). `SQ-INV-02` still printed the `hanging_sign_rose` line (R1 drops the row, not the entry); rewrite or retire the check.
   Open 2026-12-14: not a doc-only change (the check itself must change); fixer item, rewrite or retire `SQ-INV-02`.
5. Triage the other stored FAIL verdicts (89 ids had FAIL as newest on 2026-12-13): rerun, retire or row them.
   Still open 2026-12-14 (not done by the doc pass).
6. Changelog: one bullet for the plan (`changelog_lint.py`).

## Running changes

- 2026-12-13: plan written from the bug breakdown; rulings R1 to R5 taken. Nothing built or run.
- 2026-12-13: R3 defaults confirmed; BR-108 bound 400 ticks (O4); build and test run under [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md).
- 2026-12-14: step 1 built and installed with the Creative Worldgen pack.mcmeta fix (`mod-integration #194`); five Q1 failures were test faults; D1 added.
- 2026-12-14: step 3 code written (R5 tiers, mob climb toggle, Lava Walker floor; new test BR-109); `blockrunner #36` waits on D2, `#33` cause open.
- 2026-12-14: step 4 code written (`wild-crops #20`, `mob-spawns #1`, `biomes #23`, `hearth-and-harvest #21`); test faults to the fixer; D3, D4 added; `locate #7` needs a live End probe.
- 2026-12-14: steps 3 and 4 installed (3b4b9b07b, cb650c421). Step 2 code written (R2 `temperature #118`, R3 `#114` with CMP-54/55 rewritten, water-mob acclimation `#110`, D5); `#41` cause is Cold Sweat's redstone-switched Hearth (D6, test fault); CSW-36 a starter-kit race (row fault); `#115`, `creative-compat-publish #61`, `mod-integration #127`, `#23` need no code (Q0 PASS or row fixed); `creative-compat-publish #62` cause open (torch ice at 4, state read added).
- 2026-12-14: step 2 installed (2f828ff49). Wave 1 rerun judged (r1213b1, PASS 25, FAIL 14). Round 2a: SQ-BRA-03 tiers for 16 Frostbitten Backport and Cold Sweat blocks (`surface_tags.js`); test faults SQ-IP-33 read timing, SQ-RPI-110 starter kit strips effects, BR-100 perfBot fall distance; SQ-SRM-13 premise wrong (snowy taiga is frozen), row moves to a seasonal cold biome. Round 2b (worldgen, perfBot fall distance) started.
- 2026-12-14: step 5 cleanup (doc pass, run state r1213b0 to b5; wave 4 r1213b6 and the client wave still pending): rows set from the newest verdicts (S+ and Complete: steps 1 and 3 rows, `temperature #115`, `#110`, `#41`, `mod-integration #127`, `#194`, `creative-compat-publish #61`, `#62`, `wild-crops #20`, `#21`, `hearth-and-harvest #21`; Testing with S+ and a client or play tier open: `temperature #118`, `#114`, `mod-integration #23`, `corpses #5`, `locate #7`, `item-physics #27`, `blockrunner #38`; Bug: `blockrunner #33` (BR-100), `wild-crops #19` (D3), `fungi-delight-port #3` (D4, D7), `worldgen/biomes #9` (SQ-WGE-04b), `biomes #23` (CWG-13), `mod-integration #163` (SRM-40); `biomes #26` waits for the FBB-41 rerun). `potion-buckets #6` closed, `stack-sizes #3` stays dropped (R1). Writeups: blockrunner.md 3.12, cold_sweat.md CSW-04, -40, -55, -56, -67, creative_compat.md CMP-54, fungi_delight.md, creative_worldgen.md, frostbitten_backport.md, ocean_delight.md DA-11, creative_magic.md and creative_equipment.md mixin counts. Changelog family Test Fixes. Item 4 (`SQ-INV-02`) and item 5 (triage of the 89 stored FAIL ids) stay open.
- 2026-12-14: step 6 (r1213b open ids). Product: `blockrunner #33` (a sunk player walking now climbs, SnowPileMotion; Elements built, install skipped while the owner played). Test faults fixed in rows: CSW-44 (diamond and sun hats are cool clothing), SQ-PS15B-23 (zombie turned Frostbitten: leather helmet), FBB-41 (not a regression: the row's own water setblock hit the 2-source rule), CSW-25 (mob temperature overrode the husks' effects: husks immune for the row), SQ-TN-13 (read raced 9-tick pieces: speed 0.2), SRM-40 (brick wall; D9 added), BR-100 pigs, FBB-01b, FBB-10b, FBB-03b, CQ-RE-01, IP-64 (own launch), SQ-FGD-13, CR-119, SQ-WGE-04b, SQ-INV-02 (step 5 item 4 done); waitlog noise filter in qrun.py (PROC-21c). Left: BR-107 (O5, owner), CWG-13 (one wet cell, cause unproven), ST-240, SQ-EFB-09 volcanic gravel, CSW-22 (held), CQ-IP-64 pair run, step 5 item 5. Rerun list: CSW-44, SQ-PS15B-23, FBB-41, SRM-40, CSW-25, BR-100, SQ-TN-13, FBB-01b, FBB-10b, FBB-03b, CQ-RE-01, IP-64, SQ-FGD-13, CR-119, SQ-WGE-04b, SQ-INV-02, plus the r1213b9 resume steps 4 to 9.
- 2026-12-14: step 6 rerun r1214a ([scratch_run_2026-12-14.md](testing/scratch_run_2026-12-14.md) 8), stopped 13/16 at the owner's wrap-up: PASS 7 (FBB-41 not a regression), FAIL 4 (`SQ-PS15B-23`, `SQ-TN-13`, `SRM-40`, `FBB-13`), BATCH-FAULT 3 (`BR-100` old Elements jar, `CSW-25`, `CSW-54`). prep_srv.sh never swaps the Elements build (`generators-and-tests #75`). Rulings R7 to R10, step 7 and queue Q7 added; D10 answered as R11; R8 row `temperature #132`.
- 2026-12-14: D1 to D8 and cave carrots ruled (R12 to R20); step 8 added. Nothing built.
