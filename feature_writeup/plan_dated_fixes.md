<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Dated fixes plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The one running record for what is left of the dated fix batches of
2026-11-02 to 2026-11-29 and of the scratch runs r1203 and r1204. Row status and text stay in `todo.csv`.

Rows: `python3 tools/todo.py find --plan plan_dated_fixes.md --open`. Open decisions:
[plan_dated_fixes_decisions.md](plan_dated_fixes_decisions.md).

**Not in this plan:** rows that a subject plan already owns: [1.3.1](plan_1.3.1.md), [food and
farming](plan_food_farming.md), [flesh](plan_flesh_2.md), [snow](plan_cold_sweat.md), [Raspberry Pie](plan_raspberry_pie.md)
and [scratch testing](plan_scratch_testing.md) (test tools and faulty test rows). Section 2.2 says who owns each
failure.

**Ruling ids** are the old ids with a prefix per source plan.

## 1. Order

The order is an agent default.

| Step | Work | Rows | Waits on |
|---|---|---|---|
| 1 | Huge villages: limit 240 blocks over air, as ruled on 2026-11-29; the config still says 320 | `structures/earthfill #18`, `earth-fill #2` | nothing |
| 2 | Find the cause: point-of-interest errors in 16 server logs; wrong answers of the structure prediction (SQ-WGE-04b) | `server-stability #7`, `worldgen/biomes #9` | nothing |
| 3 | Dye and soap: framed glass washes to white, a Botania flower changes color | `dyeing #7`, `#8` | DF2 for the toolbox part |
| 4 | Ground under structures: grass left on sand | `earth-fill #1` | DF3 for gravel |
| 5 | Dispensers with flint and steel | `misc-gameplay #4` | DF1 |
| 6 | Create pumps cannot fill or drain the Kettle | `drinks #20` | nothing |
| 7 | Flesh That Hates: villagers never convert, cows become Pinchers | `mod-integration #103`, `#104` | nothing |
| 8 | Stomping basin ignores some falls | `hearth-and-harvest #9` | nothing |
| 9 | Small leftovers | `ui/wthit #14`, `performance-and-server #24`, `process #12`; close `structures/terrain #7` and retire test SQ-WG30-D03 (section 2.1) | nothing |
| 10 | Run again, then decide: the poppy item | `mob-and-block-tweaks #6` | a scratch run |
| 11 | Retest the built fixes (section 3) | 68 Testing rows | a scratch run |
| 10a | Built 2026-12-09, retest: rulings of 4.19 and 4.20 (rows of step 10a and `seasoning #31`, `dyeing #9`, `gear-tuning #3`, `hostile-delight #6`); follow-up: loading tip 88 `interface #34` | listed rows | a scratch run; owner wording for `interface #34` |
| 10b | Renders and reviews: Ancient Roll `texture-tooling #3`, `#4`; structures over deep water `terrain-adaptation #2`; block state cut list `performance-and-server #29` | listed rows | owner marks, `pack/server #21` |
| 10c | Doc pass SF-D8 stale numbers | `process #14` | nothing |
| - | Owner only | `process #11`, `pack/server #21` (DF11), `blocks/flower-pots #10`, `performance-and-server #8` | owner |
| - | Pinned | `largecontent/mod-additions #2` | owner |

### 1.1 Moved from older plans (2026-12-05)

Rows with no subject plan (owner, 2026-12-05). Their rulings stay in the linked docs.

| Subject | Rows | Rulings and notes |
|---|---|---|
| Creative Brewing publish and carve | `creativebrewing/publish #3`, `#18`; `creativeengineering/carve #1` | [creative_brewing.md](creative_brewing.md), [plan_cb_publish.md](old_plans_need_execute/plan_cb_publish.md) |
| Farming for Blockheads: bin, trap, courier point | `mod-integration #7`, `#8`, `#9`, `#10`, `#12` (pinned) | [farming_for_blockheads.md](farming_for_blockheads.md) |
| Yuushya Modelling backport | `mod-integration #29`, `#36` | [yuushya_modelling.md](yuushya_modelling.md), [plan_yuushya_backport.md](old_plans_need_execute/plan_yuushya_backport.md); questions Q1 to Q6 |
| Texture Tools GUI | `texture-tooling #1` | [plan_texture_tools_gui.md](old_plans_need_execute/plan_texture_tools_gui.md) |
| Structure Catalog world type | `tooling/generators-and-tests #13` | [plan_structure_catalogue.md](old_plans_need_execute/plan_structure_catalogue.md) |

### 1.2 Moved from the serious fixes plan (2026-12-05)

[plan_serious_fixes.md](plan_serious_fixes.md) is closed as a record (rulings SF-R1 to SF-R5 and the DF, BUG-D and SR-D
answers of 2026-12-05 in its section 0, diagnoses D1 to D21 in section 2, what was built in section 5). All its 42 rows
now carry `plan = plan_dated_fixes.md`. Its questions SF-D2 to SF-D10 became SF-D2 to SF-D13 in the decisions doc.
Built and installed 2026-12-05 (rows say what to retest): `server-stability #1`, `#2`, `#3`, `#5`, `#6`,
`performance-and-server #19`, `pack/server #25`, `#37`, `drinks #20`, `hostile-delight #2`, `#3`, `misc-gameplay #4`,
`dyeing #7`, `#8`, `gear-tuning #1`, `#3`, `seasoning #31`, `earth-fill #2`, `mob-and-block-tweaks #5`,
`potions/potions #5`, `worldgen/biomes #9`, `sky-villages #1`.

Remaining work, in order:

| Step | Work | Rows | Waits on |
|---|---|---|---|
| 1 | Build the proposed fixes: Cozy cat deferral in Compat; stomping basin fall sampling and pitchfork straw `growth` enum (Delight hearth member); meteorite redirect (Worldgen); iceboatnerf jar removal | `server-stability #4`, `hearth-and-harvest #2`, `structures/metas #12`, `mod-integration #100` | SF-D11 to SF-D13 for the jar, meteorite and cat |
| 2 | Fix the faulty test rows (row files under `tools/scratch_query/batches/r1201d/rows/`): TER.qb slope, HH.qb weather and pen, HH-1563 bot, WO.qb `tp G`, SQ-EFB-08 biome exclusions, SQ-SPF-51 pit, RD.qb river biome check, PS15.qb -20 jar | `structures/terrain #1`, `hearth-and-harvest #2`, `#7`, `mob-and-block-tweaks #5`, `earth-fill #1`, `recipes/engineering #10`, `dishes/ocean #1`, `tooling/scratch-1115-follow-ups-2 #14` | nothing |
| 3 | Close: `creative-calendar #2` (passed r1130pub, r1203), `ports/vintageport #1` (SQ-VTD8-02 passed r1204), `server-stability #7` (Lootr barrels, harmless) | those three | SF-R2 strict closure |
| 4 | JEI soaping tab: Devtools `WorldJeiToolPairs` asks Compat `UndyedLook` first, then a re-dump; Create Framed horizontal and vertical glass are not in a color set | `dyeing #7` | nothing |
| 5 | Client-class loads in `food_value_copies.js`, `golden_values.js` (Delight) and `potions.js` (Brewing) | `pack/server #37` | nothing |
| 6 | Needs a run: D1 step 3 pregen of 1,500 chunks, D4 mod bisect, D5 trader confirm without `zz_am_trader_deadlock.js` (then delete it), poppy probe, snow cow sampling, HH-307 census, D8 and D9 on a client, SR-D3 cache regeneration | `server-stability #3`, `#4`, `#2`, `mob-and-block-tweaks #6`, `tooling/scratch-1115-follow-ups #23`, `performance-and-server #8`, `jei/jei-coverage #8`, `pack/server #19` | a run the owner asks for |
| 7 | Doc pass: lines named in the agents' reports (farmers_respite.md K6 and line 106; hostile_delight.md 53 and 195; armor_effects.md; dyeing.md 2.2, 2.3, 2.5, DY-05, DY-10, DY-12; item_merges.md 184-186; wise_oak.md 102, 203-206, 306-307; structure_tuning.md 642 and 2861; `forge:none` -> `creativeworldgen:off` in mob_spawns.md, flowers.md, mob_block_tweaks.md, creative_delight.md 1364-1375 and three agent notes; creative_engineering.md 7.1 alexsmobs range; SF-D8 stale numbers), new tests (dispenser check, Wise Oak reach growth), one changelog bullet per family | all built rows | steps 1 to 6 |

## 2. Holes

### 2.1 Rulings not followed, or replaced

| Subject | Standing ruling |
|---|---|
| Huge villages over air | 240 (2026-11-29). Config and docs still say 320 |
| Void pepper | Does not spread (SV-R1), so the SQ-EDL-03 failure is an outdated test |
| Dragon armor | Helmet 9, chestplate 12, leggings 11, boots 8 (SV-R3), not the split of 2026-11-16 |
| Refilling a salt lick | Rock Salt refills it (2026-11-16), not salt layers as on 2026-11-14 |
| Flooded cabins under oceans | Accepted (C2 in [plan_worldgen_edit.md](old_plans_need_execute/plan_worldgen_edit.md)); only a hole in the seabed is a defect. SQ-WG30-D03 is retired (close `structures/terrain #7`) |
| Ghast Brew | Removed (2026-11-25, `largecontent/mod-additions #44`); the run asked about it |
| TNT shrapnel and its lighter | Hurts the lighter (2026-10-29, confirmed 2026-12-05, `tnt-and-portal #41`); the code and TN-03 had it immune |
| Organic Mash on hops | Advances age 3 (DF12), replacing the one-stage ruling of SX-R10 |
| Wine on a coaster | Placeable (SF-D4); AL-93 and the user check were rewritten |

### 2.2 Failures of the last run (r1204) and who owns them

| Test | Row | Plan |
|---|---|---|
| SQ-EFB-08, SQ-EFB-09, SQ-EFB-21 | `earth-fill #1`, `earth-fill #2` | this one |
| SQ-W2G-09 | `dyeing #7`, `#8` | this one |
| SQ-WGE-01b, SQ-WGE-04b | `worldgen/biomes #9` | this one (DF6) |
| SQ-PS15-14 | `tooling/scratch-1115-follow-ups-2 #14` | this one: a loose part blocks the Power Grid arm's belt |
| SQ-W3D-08 | `potions/potions #5` | this one (DF7) |
| SQ-HH-1273, SQ-HH-227, SQ-HH-262 | `hearth-and-harvest #2` | 1.3.1 |
| SQ-HH-1563, SQ-DNR-E-02, SQ-GFB-02 | `hearth-and-harvest #7`, `locate #7`, `pack/server #25` | 1.3.1 |
| SQ-MT-07, SQ-W2FP-06, SQ-W2FR-07 | `mod-integration #100`, `hostile-delight #2`, `#3` | 1.3.1 |
| SQ-W2E-08, SQ-W2E-10, SQ-WO-20 | `gear-tuning #3`, `item-physics #18`, `mob-and-block-tweaks #5` | 1.3.1 (DF4, DF5) |
| SQ-W2FR-08 | none: Dragon Tonic stack, answered as R4-3 in the 1.3.1 plan (Dragon Brew, stack 32) | 1.3.1 |
| SQ-PS15B-24 | `tooling/scratch-1115-follow-ups #23` | 1.3.1 |
| SQ-EFB-10, SQ-WGE-05b (server crashes) | `server-stability #2`, `#4` | 1.3.1 |
| SQ-HH-307, SQ-LGM-07, SQ-ROLL-11, SQ-VTD8-03, SQ-W3D-13, SQ-W3G-06, SQ-W4D-08 | see its section 2 | food and farming |
| SQ-SRM-07, SQ-SRM-13 | `mod-integration #15`, `#23` | snow |
| SQ-VH-06c | `tooling/scratch-1115-follow-ups #16` | flesh |

## 3. Testing

### 3.1 Built, waiting on tests

| Subject | Rows |
|---|---|
| Alcohol | `alcohol/vineryport #24` (AL-93 retargeted: wine shows the coaster line, see `brewin-port #1`) |
| Creative mods | `creative-brewing #1`, `#2`; `creative-calendar #1`; `creative-common-publish #16`; `creativecommon/publish #5`; `licence/cd #4` |
| Gear and combat | `camera-bags #5`; `gear-tuning #2` |
| Interface and jei | `effect-text #1`; `jei/jei-coverage #29`; `ui/misc #7`; `ui/tooltips #16` |
| Items and blocks | `blocks/flower-pots #1`, `#9`; `blocks/framed-and-decor #2`; `blocks/new #15`; `items/jars #4`, `#6`, `#12`; `items/storage-and-item-loss #12`; `storage-and-item-loss #17`; `textures/art #9`; `textures/merges #11` |
| Loot and trade | `loot-tables #3`; `loot/tables #18`; `loot/trader #2` |
| Mechanics | `blockrunner #18`; `gameplay/blockrunner #15`, `#16`, `#17`; `gameplay/misc #22`; `gameplay/tnt-and-portal #3`, `#15`, `#29`, `#31`; `tnt-and-portal #40`; `tooling/scratch-1115-follow-ups-2 #3`, `#4`, `#5`, `#6`, `#7`, `#8`, `#9` |
| Mobs | `mobs/tweaks #21`, `#25` |
| Mods and ports | `largecontent/mod-additions #81`; `mod-integration #2`; `tooling/scratch-1115-follow-ups-2 #14` |
| Potions and effects | `potions #11`; `potions/enchanting #1` |
| Recipes and materials | `recipes/materials #5`; `recipes/metal #5`; `recipes/wood #1` |
| Structures | `structures/contents #9` |
| Tech | `engineering-recipes #1`; `engineering/sawmill-and-components #2`, `#3`; `recipes/engineering #3`, `#8`, `#10` |
| Tooling | `conventions #39`; `generators-and-tests #29`; `performance-and-server #2`; `tooling/conventions #7`; `tooling/design-rules #4` |
| Worldgen | `tooling/scratch-1115-follow-ups-2 #15`; `worldgen/biomes #15` |

### 3.2 Looks for the owner

Structures: SQ-EFB-16 (water deeper than 2 under a structure: multi-angle screenshots, DF9, `terrain-adaptation #2`), SQ-EFB-01, -03, -04, -05, -07, -10, -13 (dead street ends), -14, SQ-META31-02, -03, -06, SQ-SB-06 (mansion),
SQ-SVA-02, -04. Other: SQ-EF-05, SQ-FTW-03, SQ-PSW-05, SQ-SPF-100, SQ-MOB-N8.

### 3.3 Not run when r1204 stopped

7 wild crop, flower and animal tests; about 115 of the 150 tests that have waited longest; 13 repaired tests. The
commands to resume are in [the run doc](testing/scratch_run_2026-12-03b.md), section 5 "Resume".

### 3.4 Retired or retargeted by section 4.19 (2026-12-05)

Retired: SQ-CS2-02, -03 (DF8), FX-05 and CIC-23 (SF-D9), SQ-WG30-D03. Retargeted: AL-93 and AL-52 (SF-D4), TN-03 (SF-D3,
waits on `tnt-and-portal #41`), CR-16 and CR-108 (SF-D2), SQ-HOP-12 (DF12), MB-59 and BM-08 (SF-D7), SQ-WG30-C02 (radius 1000,
DF13). Confirm next run, owner rules after: VB-12, NE-17, VN-18, CORN-09, NP-06 (`generators-and-tests #54`).

### 3.5 Findings of r1206 (2026-12-06)

Run doc: [scratch_run_2026-12-06.md](testing/scratch_run_2026-12-06.md). Product errors only; batch faults are in the run doc.

- SQ-SALT-04: patches put the salt layers on `hearthandharvest:placed_rock_salt_block` and stone, never on
  `salt:raw_rock_salt_block`, though `patch_salt.json` (Creative Delight vintage member) names it; `seasoning #31`, DF14.
- SQ-W2G-09 (DY-12): soap turns `botania:red_mystical_flower` white (the dye half is fixed); Compat soap rules;
  `dyeing #9`.
- SQ-W2FP-06 (HTD-11): a bot under Dioxide in water reads air -17, health 20 and no effect after 14 s;
  `DioxideDrownMixin`; `hostile-delight #2`. Same row: Blazing Apple gives Fire Resistance I; `hostile-delight #6`, DF15.
- SQ-IP-49: walking in lava with Fire Resistance is as fast as in water (0.0777 against 0.0707 blocks a tick);
  `LavaMovement`, `LivingEntityLavaTravelMixin`; `item-physics #20`, DF16.
- SQ-CIF-04b boot: 2 NCH ERRORs left (`arrow_to_1_air`, `leather_to_1_air`; likely `archery.js` split arrow and quiver
  rows, unguarded); `gear-tuning #1`.
- SQ-PF-43: a chest minecart with a LootTable is gone after `/ccswap items` (the chest keeps its LootTable);
  `ItemMerges.entity`; `performance-and-server #19`. Not proven: the rerun reads the cart before the scan too.
- SQ-TL-13: `/dumpall` still blocks one tick for 27.5 s (the conversion; writes are off the tick);
  `server-stability #5` open part.
- SQ-PF-42: 312 ERROR lines on a fresh boot, no NoneBiomeModifier; signatures not in `perf/boot_error_baseline.csv`:
  Separated Leaves (18), HangingEntity invalid position (3), EventSubclassTransformer ClassNotFound
  TextureSheetParticle (3); `pack/server #37`.

Not run (owner wrap-up 2026-12-06 05:06): the worldgen rows and reruns listed in the run doc section 5.
### 3.6 Since r1206: run r1209ff (2026-12-09)

Run doc: [scratch_run_2026-12-09b.md](testing/scratch_run_2026-12-09b.md). Only results on this plan's rows; nothing
here was built.

- SQ-CR-41: weeds stay at age 7 after hand and hoe use, so `crops #61` is still unbuilt (as planned).
- SQ-CORN-09: 2 villagers, no baby after 72000 ticks, so the CORN-09 confirm of 3.4 failed; `generators-and-tests #54`
  (owner rules after the confirm run).
- SQ-AE-04: armor Darkness amplifier is 0, the docs say II; `gear-tuning #3`, DF19.
- CQ-WGE-07c passes (`worldgen/biomes #9`); SQ-WGE-01b and -04b still wait for their rerun.
- Looks left for the owner: CQ-POT-03 and -04 (`blocks/flower-pots #9`, `#1`), CQ-RE-01 (`textures/art #9`), CQ-CBP-01
  (`creativebrewing/publish #18`).
- Rows run on 2026-12-06 and not rerun since (the other rows of section 1 steps 1 to 9) stay as section 1 and 3.5 say.

## 4. Owner rulings

Copied from the old plans; built and unbuilt alike. Section numbers inside a ruling mean the old plan. "State: planned"
in old text is out of date: the row has the status.

### 4.1 2026-11-03

From [plan_scratch_bugfix_1103.md](old_plans_need_execute/plan_scratch_bugfix_1103.md).

All answered (2026-11-03): grass rule and 0.5x speed (4.3), jar tops = jar + Pickling Jar (4.4), nylium (5.3: tag
stays), gleaming salad in line with the golden rule (5.4), vinegar Nausea 10 s (5.5), five-station overflow (2.3),
golden and gilded foods 16 with milk buckets and cakes staying 8 (7.1), carrot canned source accepted (7.8), cans
unchanged (7.9). No open decisions; the remaining unknowns are the investigation steps inside each item.

### 4.2 2026-11-14

From [plan_bugfix_1114.md](old_plans_need_execute/plan_bugfix_1114.md).

Defaults chosen from the brief; each is marked **[default]** where it is used.
1. Seed pouch pattern: fixed 5x5, up to 25 seeds (owner, 2026-11-14, was 3x3); matches the pack's Quark `Shift Range =
   5` player pattern. (1.1)
2. "The pouch" = `minecraft:bundle` (Quark bundle recipe on). No other seed container in the pack. (1.1)
3. Portal exit lift: one geometry test for every Immersive Portals portal; the saved per-portal flag is ignored and
   removed (portals saved since 2026-11-07 hold wrong values). (4.1)
4. Corn maze 2x (owner, 2026-11-14, was 4x): raise its weight in the `remote` structure group so its share is 2x today's
   (about 845 of the group's total, see 6.3), keeping group spacing. (6.3)
5. Salt lick stages: raw rock salt texture (`salt:block/raw_rock_salt_block`) on every stage; heights 12 / 8 / 4 px for
   lightly / well / heavily licked; waxed stages the same heights. (3.7)
6. Melting (owner, 2026-11-14): a new system melts ice and snow from three source kinds (salt, fire, lava). Packed and
   blue ice step down one tier at a low chance. Defaults inside it:
   - **[default]** Distance is a sphere, measured through any blocks.
   - Torches, lanterns and glowstone count as fire (owner, 2026-11-14); the modded ones are listed in 3.8. Non-flame
     light sources (sea lanterns, shroomlights, redstone torches and lamps, jelly torches, electric lanterns) no longer
     melt anything; a config switch restores vanilla light melting. (3.8)
7. Hops textures (owner, 2026-11-14): the white jungle grape art, used in place from the Vinery donor jar. It is not
   copied: Vinery's assets are All Rights Reserved and redistribution was refused. Hops grow on Vinery's
   `grapevine_lattice` like jungle grapes; the Hearth and Harvest lattice is removed. (3.1)
8. Bitten pies: Supplementaries has no pie variant (only `directional_cake`, `double_cake`, `pancake`); pies already
   count through `FdPies`. Only cakes need the fix. (4.3)
9. Block-form food families (SQ-LGM-13): include whole-block ids in the JSON, and check every tag `seasoning_tags.js`
   derives. (7.4)
10. Power Grid acid vs salt mixing clash (`#82`, owner 2026-11-14): the acid recipe also takes rotten flesh. (8.3)
11. Hops on the lattice (owner, 2026-11-14): Vinery's `grapevine_lattice` takes hops through a hops `GrapeType` in
    Creative Brewing. Hops have no juice, so the stomping pot and JEI skip them. **[default]** Foxes do not eat hops off
    a lattice. (3.1)

**Answers of the same day**

Owner 2026-11-14: every default in this plan is accepted unless changed below.
- Changed by the owner:
  - corn maze 2x (6.3);
  - lanterns count as fire, with the modded list in 3.8;
  - end stone tills only with a netherite or better hoe (3.2);
  - crow foods defined (3.5);
  - salt layers refill a licked block (3.7);
  - the stomping basin takes valid items only and mirrors Vinery stomping (3.10);
  - the Visceral Heap is all flesh (6.4);
  - Power Grid source fetched (8).
- Defaults added in this round, accepted unless changed:
  - jack o'lanterns count as fire; Quark duskbound lantern counts; candles do not (3.8);
  - a waxed lick stays waxed when refilled; one layer restores one stage (3.7);
  - no ores inside the Heap (6.4);
  - wire connectors stay pickaxe-only (8.2);
  - the servo commits after a full powered window (8.3).

### 4.3 2026-11-15 and 2026-11-16: melting, salt, layers

From [plan_post_scratch_1115.md](old_plans_need_execute/plan_post_scratch_1115.md).

**Melting (E1)**

Decisions: snowy cobblestone and snowy stone bricks (and the rest of B8 row 1) melt back into their plain stone variant
at the fast-tier rate (`meltChance`; owner confirmed 2026-11-16, question closed); snow bricks (row 6) melt like snow
(air) at 0.25x the rate; frozen prismarine (Philips Ruins) never melts; full packed ice blocks (Architect's Palette
polished, chiseled, pillar) melt into vanilla ice, shaped ones (slab, stairs, wall, vertical slab) into air; blue ice
melts into packed ice only beside lava, never from salt (or fire); coarse snow melts into gravel; the rest as the B8
proposal (rows 2 to 5: frosty glass, pane, grass, fern, frost, thin ice, icicle).

**Round of 2026-11-16 (G6)**

Decided:
1. Melt speed: the owner wants melting to *look* faster by giving melting blocks more random ticks, not a higher chance.
   Method chosen by an investigation first (G7.1).
2. Magma: no separate factor. Magma stops snow forming, and snow within 2 blocks melts at once (G7.2).
3. Magma reach: 2 blocks (G7.2). Ice forming over magma: still open (G6 open list, item A).
4. Permafrost means Immersive Weathering's. Quark's permafrost is renamed Frostone in the pack and is not involved.
5. IW permafrost and cryosol mirror blue and packed ice: cryosol like packed ice, permafrost like blue ice (lava only,
   not saltable). Both wait on heat-source-driven melting (G7.3). Inferred step, confirm at build: permafrost -> cryosol
   -> dirt, the way blue -> packed -> ice.
7. Ore names: `salt:rock_salt_ore` "Rock Salt Vein", `salt:deepslate_rock_salt_ore` "Deepslate Rock Salt Vein";
   `salt:raw_rock_salt` is "Rock Salt".
10. Lick: the messy path is accepted, regression expected. Rock Salt refills a lick; salt-layer refill (B7 layer path)
    and licking eats layers first (B5) are removed. E4 stays as a general rule: every layer falls (G7.5).
11. Acid: the current acid recipes go back to **heated** (D4's `powergrid_acid_in_water` too). The new water + Rock Salt
    Block -> Rock Salt Block + 2 salt is heated.
12. Salt Melt: an undamaged Salt Melt stacks to 16 (G7.6).
13. Salt JEI: the evaporation page does not show the boosted evaporation yield (loot tables 8, 5, 3) (G7.7).
15. Torch lighting: uses up the torch (config, on by default); refused in rain with the extinguish sound, and no torch
    is used then (G7.8).
16. Dragon armor split 8/13/11/8 (40 points); toughness unchanged.
17, 20. Walking: a separate on-top and walk-through
    tier for every walk-through block (G7.4). Leather boots let the wearer stand on snow layers; without them every snow
    layer below full is walk-through.
18. No powder snow. A full snow layer (8) and the snow block are different blocks: layer 8 is a `SnowLayerBlock` with a
    14 px collision box (vanilla collides one layer lower), drops 8 snowballs (a snow block drops 4), counts as layers
    when it melts, and passes `canBeReplaced` checks differently. The snow block is a full cube. So snow layer 8 turns
    into a **snow block** (G7.4), and the powder snow conversion (G4b) is dropped.
22. Bamboo leaves: the leafy top of grown bamboo is the source; the 4-layer model stacked on itself makes the full block
    (G7.9).
23. The double page is removed from Raspberry Pie (option and code), not just switched off.
24. "Diet buffs screen" is the effect screen (P key).

Decided in the second round (2026-11-16; design in G7.13):
- A. Magma stops water freezing into ice within its melt radius, the same range in which it stops snow forming.
- 6. A Salt Melt use removes **3 snow layers** (configurable).
- 4b. Snow on blue ice or IW permafrost resists ambient melting (temperature, rain), fire and lava, but **not salt**.
- 8. The item stays "Salt".
- 9. Every implemented Vintage salt decor block is renamed **Chiseled Salt ...** (Smooth Salt Block, Salt Pillar, Salt
  Bricks and Salt Brick Slab/Stairs/Wall). Mixed Salt Brick blocks are unchanged.
- 10c. A lick's last wear drops 1 Salt (salt dust), as today.
- 14. Every campfire that is placed unlit gets the tooltip, shown only while the Unlit Campfire option is on.
- 15b. Soul torches light only soul campfires; the soul campfire tooltip says "soulflame". Flint and steel still lights
  both.
- 19. Snow layers: falling speed inside is the same as in powder snow, and the jump penalty matches powder snow's from a
  configurable layer threshold (default 6). Leaves: fall speed configurable, default halfway between snow and air (eval
  needed); jump penalty only just high enough to allow jumping up one block while pressed against its edge, weaker than
  powder snow or honey (eval needed).
- 21. Thorn prick chance falls with the number of armor pieces worn; full armor means no pricks. Only players are hurt.
  Other mobs do not path through leaf piles.
- 25. The spyglass and bell tooltip lines are not part of this write-up.

Third round (2026-11-16, G7.14): salt lamps are not renamed; leaf overlay on by default. Nothing is open in G6.

**2026-11-17 (G8)**

- G7.1 method (owner, 2026-11-17): **sources find, targets schedule** ((c) without a registry, plus (d)). Heat sources
  (fire tag, lava, magma) scan their reach on their own tick, as magma does today; each target found schedules its own
  melt ticks (vanilla scheduled ticks, saved by the game) at a configurable interval until it is gone or out of reach.
  No per-chunk source set, no new save data. G7.3 builds on it: packed ice, blue ice, cryosol and permafrost leave
  `extraRandomTickBlocks`. The perf comparison of G7.1 is queued for a later run, not run before the build.
- Order of execution: [plan_exec_1117.md](old_plans_need_execute/plan_exec_1117.md).

Item 16 (dragon armor) is replaced by SV-R3, which gives other values for the same 40 points.

### 4.4 2026-11-16: layers again

From [plan_post_scratch_1115b.md](old_plans_need_execute/plan_post_scratch_1115b.md).

Snow layers: walk-through at 1 to 7, and layer 8 becomes a snow block. Leaf layers: walk-through at every height. Dust
layers are not walk-through. Every layer falls and stacks (owner, 2026-11-16).

### 4.5 2026-11-16: small fixes

From [plan_small_fixes_1116.md](old_plans_need_execute/plan_small_fixes_1116.md).

- **SF-R1**: Quark endermen nerf -> Turn Quark "Game Nerfs" on. On: Selective Mob Griefing with **endermen only**
  (creeper off the list), villager discount reset, no wool drops, falling block dupe, piston exploits, mushroom block
  removal, tripwire hook dupe. Off: iron farms, ice roads, Nerf Mending, Mending II, dimension-locked Elytra
  (2026-11-16)
- **SF-R2**: (new) golem farms -> No Quark iron farm nerf. Own rule: when a village loses **5 iron golems within 10
  min**, villagers summon none there for **1 in-game day (24000 ticks)**; all three in config (2026-11-16)
- **SF-R3**: (new) ice boats -> No Quark ice road nerf. Own rule, boats only: blue ice 0.98 (today's ice speed), packed
  ice 0.96, ice 0.94; players and items keep vanilla. Other slippery blocks later (`gameplay/blockrunner #4`)
  (2026-11-16)
- **SF-R10**: JEI ordering -> Fishing rods get their own group under equipment, backpacks their own group under
  equipment; wardrobe backpacks and Simple Hats leave the JEI ordering for now (a cosmetic family later) (2026-11-16)
- **SF-R11**: hanging pots -> Put the lantern-type hanging pots (with plants) in the Flower Test world next to the other
  hanging pots; keep or remove after looking at the potted plants. No placement change now (2026-11-16)
- **SF-R12**: flower pot world exclusions -> The real holders refuse them too: melon, pumpkin, carved pumpkin, jack
  o'lantern, moss block, moss carpet join `not_in_flower_boxes` (2026-11-16)
- **SF-R14**: blocks/flower-pots #14 -> Already built; close the row (owner, 2026-11-22: confirmed) (2026-11-16)
- **SF-R16**: waystone glowstone -> Through Worldgen's template block swaps (no edited upstream nbt) (2026-11-22)

### 4.6 2026-11-17: bug rows

From [plan_bugfix_1117.md](old_plans_need_execute/plan_bugfix_1117.md).

Rulings (owner, 2026-11-17): B1 item damage 50%, entity cap 32, knockback kept; B2 let Immersive Portals adjust for
sideways exits; A5 Tempad time is the in-world day clock. B3: salt hits ice and snow directly, a layer only on
non-meltable blocks (BUILT 2026-11-17). B5: drop `powergrid_acid_in_water`; the salt recipe is already the Rock Salt
Block catalyst mixing, so water-first no longer salts (BUILT 2026-11-17).

1. B4: keep hop rarity as built? Ruled (owner, 2026-11-18): keep rarity 96 and make the trunk search reliable, so the
   real rate is 1 in 96 forest chunks; rerun SQ-HH-304, SQ-HOP-06.

### 4.7 2026-11-17: foxes and bees in layers

From [plan_misc_1117.md](old_plans_need_execute/plan_misc_1117.md).

Owner (2026-11-17):
- **Leaf piles:** foxes and bees can fly or move through them, but do not pathfind through them (mob pathing treats a
  leaf pile cell as blocked for them).
- **Sand, ash and snow layers:** foxes and bees cannot pass through them (no exemption) and do not pathfind through
  them.
- So the per-tier exemption narrows from "every layered block" to **leaf piles only, movement only**; the path node
  evaluation avoids layer cells for every mob in every layer tier (this matches the existing rule that other mobs do not
  path through leaf piles, G6 item 21).
- Touches: Creative Compat passthrough tier exempt tags (`layers` tier, per-tier tags in `blocktags.js`), and the
  pathing check for the layer tiers. Update plan_passthrough.md section 10 and the 1115b "Open" list to "settled" when
  built.
- Player changelog: one bullet under the passthrough family when built (foxes and bees no longer pass sand, ash or snow
  layers).

### 4.8 2026-11-18

From [plan_bugfix_r1118.md](old_plans_need_execute/plan_bugfix_r1118.md).

- Ruling **BR-1**: F8 rose gold block in the gold block tag -> "add the rose gold block, ensure logically gold only recipes
  still only gold, but gold as material can use both" (2026-11-18)
- Ruling **BR-2**: F4 91 failed compat recipes for absent mods -> "leave for now, mark as a later log noise cleanup task": row
  `performance-and-server #1` (2026-11-18)
- Ruling **BR-3**: B2 approach: `global.has.datapack(ns)` from the resource manager -> agent default, unconfirmed (2026-11-18)
- Ruling **BR-4**: B5 removing the transitional zucchini quiche item -> "keep zucchini quiche": not removed (2026-11-18)

### 4.9 2026-11-19: owner notes

From [plan_owner_notes_1119.md](old_plans_need_execute/plan_owner_notes_1119.md).

- **ON-2**: dust particles when walking -> Mirror the ash: walking puffs and the landing burst, vanilla falling-dust
  particles of the block (block-colored). Blocks: dust layer piles (CE metal dust piles, IE sawdust, IW ash layer,
  Create Compressed powdered obsidian pile), full powder blocks (powdered sugar block, powdered obsidian block, IW ash
  block, vinteum dust block) and the 16 concrete powders. Full blocks: while walking on top. Block list = a block tag.
  (2026-11-19)
- **ON-3**: leaf layers always transparent -> Tall piles (the models that use IW's heavy texture) use a see-through
  texture, configurable: IW's medium texture of that leaf type (default) or the tree's own leaves texture. Done by
  retexturing at model bake, no texture file made. (2026-11-19)
- **ON-4**: remove the leaf overlay -> Remove `LeafOverlay` and its config key. (2026-11-19)
- **ON-5**: inside view of leaf piles -> Every leaf pile (IW piles incl. generated modded ones, Twigs bamboo leaves,
  full bamboo leaves) also draws each face from the inside, same texture and tint, same cull face as the outside face,
  at every layer count. Client model wrapper. (2026-11-19)

The other rulings of that plan are Raspberry Pie ([plan_raspberry_pie.md](plan_raspberry_pie.md)).

### 4.10 2026-11-20: owner rows

From [plan_owner_rows_1120.md](old_plans_need_execute/plan_owner_rows_1120.md).

- **OR-R12**: Hidden JEI items -> A Creative Common mixin gives orphaned items (no creative tab) a tab, which fixes JEI,
  creative mode and search. A dump lists every no-tab item that has a recipe or loot. Maple bacon, cherry cookie, duck
  fillet, cooked duck fillet and duck noodles are shown. The maple cookie is left to its merge, and escargot stays
  hidden. (2026-11-20)
- **OR-R13**: Mod family tags -> Skip; `largecontent/mod-additions #2` leaves this batch. (2026-11-20)
- **OR-R14**: Other enchanted books -> Remove the Lightman's Currency banker Money Mending book and Domestication
  Innovation's pet enchant books from trades. (2026-11-20)
- **OR-R15**: Quark tome trade -> Remove it (`Librarians Exchange Ancient Tomes` = false). Over-leveled books then come
  only from the anvil route. (2026-11-20)
- **OR-R16**: Public pack notes -> Add both points to `README.md` "Gameplay highlights". (2026-11-20)
- **OR-R17**: Wares trader "8x" -> The Wares delivery agreement weight goes from 20 to 8. This replaces the 2026-10-30
  "3x less" ruling. (2026-11-20)
- **OR-D1**: `neighbours` config key -> Keep the key, field and enum (renaming breaks user tomls). Fix only the two
  "colour" comments. SQ-RFX-28's grep skips the key. (2026-11-20)
- **OR-D2**: Component comments -> `Light?` -> `Light`, `Dense?` -> `Heavy`, per the 2026-10-29 ruling. No joke tooltip.
  (2026-11-20)
- **OR-D4**: Polishing route -> New NCH helper `createSandpaperPolishing` next to `createSplashing`: iron bars ->
  polished iron bars. Extends the helper rule rather than writing a raw event. (2026-11-20)
- **OR-D5**: Lexica Botania -> Removed from every table, spawn bonus chest included, as the row says. (2026-11-20)
- **OR-D6**: Already-spawned villagers -> Leave their existing book offers. Only new trade rolls lose books.
  (2026-11-20)
- **OR-D8**: End gear config -> `EchoPiece` and `DragonPiece` classes in `CEQConfig`, plus the felsic ingot fluid
  amount, per the gear tuning brief. (2026-11-20)
- **OR-D9**: Dict tag check -> A server-side check after tags load (lowest-priority `ServerEvents.tags` capture, like
  creativeloot `95_tag_capture.js`), which logs dict tags that are empty or unknown. (2026-11-20)
- **OR-D10**: Entity dictionary -> Build it now (the owner listed the row): Common `_lib/entity_dict.js`,
  `global.entity`, used by `entitytags.js` and `sample_syringe.js`. (2026-11-20)
- **OR-D16**: Jar row wording -> "These don't mix: one kind per jar." (2026-11-20)

### 4.11 2026-11-21: scratch findings

From [plan_scratch_findings_1121.md](old_plans_need_execute/plan_scratch_findings_1121.md).

- **SX-R1**: F8 pancake stack drops -> Drop what is left: keep the code (remaining pancakes and the bowl), fix
  rustic_delight.md 2.4 (2026-11-21)
- **SX-R2**: F9 old plain camera bag -> Map `exposure_extras:camera_bag` to `exposureextras:leather_camera_bag`;
  contents move with it (2026-11-21)
- **SX-R3**: F10 portal frame vs IW lightning -> Portal lighting wins: skip the crying obsidian change when the struck
  block is part of a valid portal frame (2026-11-21)
- **SX-R4**: F6 pig litters -> H&H litter only, Quark Pig Litters off; average litter 2, range 1 to 3 (2026-11-21)
- **SX-R5**: F4 organic mash strength -> Keep upstream's 3 bone-meal applications per use, consume exactly 1 mash ->
  (agent default, unconfirmed) (2026-11-21)
- **SX-R6**: F1 mixin side -> Move the client-only BackpackSkin mixins to the `"client"` list; keep in common only what
  touches server classes -> (agent default, unconfirmed) (2026-11-21)
- **SX-R7**: F5 H&H Nourishment -> Pack rule stands for Hearth and Harvest foods; rows rewritten to the rule's result
  (2026-11-21)
- **SX-R8**: F5 drift of 29 non-H&H foods on rerun -> Hold them back: jellies never give Comfort; every existing food's
  current treatment is pinned (comfort_nourishment_pins.csv) (2026-11-21)
- **SX-R9**: F6 rabbits -> Rabbits get the same litters as pigs (1 to 3, average 2); truffle pigs roll twice, keep the
  higher, +1 (owner chat 2026-11-21)
- **SX-R10**: F4 mash on hops -> On a hops vine Organic Mash grows one age like the other fertilizers (hops rule,
  SQ-HOP-12, changelog); 3 applications elsewhere (R5) -> (agent default, unconfirmed) (2026-11-21)

### 4.12 2026-11-21: unblocked batch

From [plan_unblocked_batch_1121.md](old_plans_need_execute/plan_unblocked_batch_1121.md).

- **UB-R3**: Pot height -> Second pot 2 px taller than the first (2026-11-21)
- **UB-R4**: Pot models -> Two offset vanilla pot cuboids, no new art; height a constant so it retunes (owner,
  2026-11-22: confirmed)
- **UB-R5**: Palette swap design -> Fix the three known faults only: non-monotonic palettes, interpolation when the
  palette is larger than the texture, even rank spacing. No full redesign; owner reviews the outputs (2026-11-21)
- **UB-R6**: Creative Brewing CurseForge publish -> Left out; stays in `plan_cb_publish.md` -> (agent default,
  unconfirmed) (2026-11-21)
- **UB-R11**: `blocks/flower-pots #2` pottable tooltip -> A "Pottable" line on every plant item that can go in a pot,
  not on pot items (owner, 2026-11-22)

### 4.13 2026-11-21: glass shards, pearl brick, textures

From [plan_wood_bucket_batch_1121.md](old_plans_need_execute/plan_wood_bucket_batch_1121.md).

- **WB-R3**: Glass shards -> Every modded glass too (all glass blocks and panes through the glass tags, not only vanilla
  and Quark) (2026-11-21)
- **WB-R4**: Pearl brick -> "pearl bricks are dyed by light gray dye": matches the upstream recipe, so no new recipe;
  row reduces to the craftability audit (2026-11-21)
- **WB-R6**: Jar glint -> Enchanted soup glint dropped ("enchanted fluids are gone") (2026-11-21)
- **WB-D1**: Glass drop: without silk touch, 1 to 3 shards of the block's color (plain glass and panes: clear shard);
  fewer for panes (1 to 2); silk touch still drops the block; modded glass without a matching color drops a clear shard
  -> Owner chose scope (every glass) but not count or silk touch
- **WB-R19**: "if there is a tinted shard, tinted glass should drop to this w/o silk touch. if not, drop to dirty glass"
  -> No tinted shard exists (Quark has clear, dirty and the 16 colors): tinted glass blocks and panes lose their
  self-drop and give Quark's dirty shard, same counts as other glass
- **WB-R21**: "add the tools in the texture swapper to the git includes, but not all the images" -> `.gitignore` allows
  `textureswapper/*.py` and `wooden_bucket/masks/derive_masks.py`; images stay untracked

### 4.14 2026-11-22: easy fixes

From [plan_easy_fixes_1122.md](old_plans_need_execute/plan_easy_fixes_1122.md).

- **EF-D1**: `ui/tooltips #16` -> Spyglass and bell lines are loading-screen tips, not item tooltips. Spyglass typo
  fixed: "Spyglasses, made from amethyst and copper, can be used to zoom in on distant things". Bell: "Ring a bell, by
  hand or with a projectile, to send villagers indoors and make nearby raiders glow".
- **EF-D2**: `worldgen/biomes #15` -> Milling and crushing: broken bone -> 2 bone meal, bone chunk -> 1 bone meal;
  crushing adds 25 % one extra bone meal. Pressing: a vanilla bone -> 1 broken bone.
- **EF-D3**: `alcohol/vineryport #24` -> Shearing a ripe stem drops grapes and seeds and resets the stem to age 0
  (upstream 1.3.10).
- **EF-D4**: `blocks/framed-and-decor #2` -> Keep the Copycat Framed Block pack for its textures; every framed block
  keeps its Framed Blocks name.
- **EF-D5**: `engineering/sawmill-and-components #3` -> A JEI info page per sawmill blade (which machine takes it, what
  it cuts), no tooltip line.

### 4.15 2026-11-23: ready now

From [plan_ready_now_1123.md](old_plans_need_execute/plan_ready_now_1123.md).

- **RN-R1**: Trash can screen vs the Trash Cans mod's own filter screen -> A right-click on the Item Trash Can opens a
  27-slot screen that deletes its contents on close; a sneak right-click keeps the mod's filter screen. The Ultimate
  Trash Can is unchanged
- **RN-R3**: Scope of `publish-readiness #6` -> All temporary exemptions in this plan, the Creative Delight package and
  own-id renames with save swaps included
- **RN-R4**: Phase order -> Fixes, then publish rules, then features (sections 2 to 9 below in that order)

### 4.16 2026-11-23: scratch fixes

From [plan_scratch_fixes_1123.md](old_plans_need_execute/plan_scratch_fixes_1123.md).

- **SV-R1**: voidpepper shouldn't spread -> Void Pepper Sprout no longer spreads. A passing random tick fruits it;
  worldgen placement is unchanged. Replaces ends_delight.md 3.1 "2/3 spread". (2026-11-23)
- **SV-R2**: kippers removed -> Remove Kippers from the pack: `swaps/removed.json`, fermenting recipe removed,
  dict/tag/can/food entries out; rows expect no kippers. (2026-11-23)
- **SV-R3**: dragon loot 2 full armor bars, tune helmet to fit -> 40 points: helmet 9, chestplate 12 (upgraded
  chestplate 12), leggings 11, boots 8. Toughness, knockback, durability unchanged. Must actually apply in game.
  (2026-11-23)
- **SV-R4**: add a magic resistance jeed description -> Text stays. Add a JEED effect provider for Magic Resistance
  listing the Felsic gear that gives it; SQ-CBO-36 moves to `creativecommon:magic_resistance`. (2026-11-23)
- **SV-R5**: rewrite the old tests -> The rows the r1123 judges flagged (section 6), not the whole prescreen-stale list.
  (2026-11-23)
- **SV-R6**: guards on the creative loot PC/LC issue -> A ban skips its `modLootOn` read when the banned mod is not
  loaded (one INFO line at most, no WARN). (2026-11-23)
- **SV-R7**: dragon armor route -> Set the values in the Dragon Loot config (`dragon_armor_protection_*`, hand-edited
  config, copy in `configs_edited/root_config/`) and keep `tune_armor.js` in step with a comment that the Dragon Loot
  config is authoritative; only if the config route cannot give 12 to both chestplates, fix the tune path instead.
  (2026-11-23)
- **SV-R8**: JEED provider home -> The Magic Resistance provider lives with the gear rows in Creative Equipment (gear
  effects are Equipment's since 2026-11-06), guarded on JEED being loaded. (2026-11-23)

### 4.17 2026-11-28

From [plan_scratch_fixes_r1126q.md](old_plans_need_execute/plan_scratch_fixes_r1126q.md).

- **SQF-R1**: I3 lone villagers -> Mixin skip: a Creative Worldgen mixin skips the MISC -> pig swap only for whitelisted
  types (villager) (2026-11-28)
- **SQF-R2**: I15 trader quill -> Keep Quark's quill as a bonus offer; the row expects 31 / 7, the trader writeup counts
  it (2026-11-28)
- **SQF-R3**: I13 placed omelet -> Creative Delight's `placed_vegetable_omelet` wins; Display Delight's member stops
  claiming the Brewin' omelet (2026-11-28)
- **SQF-R4**: I14 pots -> Both pots accept exactly the vanilla flower-pot map (code fix in Compat) (2026-11-28)
- **SQF-R5**: I16 grass spread -> Keep `grassOffPenalty = 0.5`; fix the row (single-step conversions or a compounding
  band) (2026-11-28)
- **SQF-R6**: I17 no_diet -> Keep `no_diet.js` as a hook for later; the row marks the coin check vacuous and expects
  `rusticdelight:coffee` in drinks (2026-11-28)
- **SQF-R7**: I18 crates -> "id like crates to burn": Rustic crates stay in `burn/to_ash`; allowlisted in the row
  (2026-11-28)
- **SQF-R8**: I18 coffees -> The three Rustic coffees go in the food family (float, burn), not container: override in
  `tools/item_physics_overrides.csv` (2026-11-28)

### 4.18 2026-11-29: batch faults and performance

From [plan_batch_faults_perf_1129.md](old_plans_need_execute/plan_batch_faults_perf_1129.md).

- **BP-D1**: I2 to I11 order -> Fix each root cause in the tools first, then one rewrite pass of the rows it covers ->
  (agent default, unconfirmed) (2026-11-29)
- **BP-D2**: P1 to P13 -> Our code is fixed; config and upstream items are measured first and wait for a ruling; no
  Compat mixin on a third-party mod without one -> (agent default, unconfirmed) (2026-11-29)
- **BP-D3**: P8 -> A/B intervals 4, 8, 16 on a Workspace copy before changing `seasonsMeltIntervalTicks` -> (agent
  default, unconfirmed) (2026-11-29)
- **BP-D4**: I12 -> Steps 59 to 87 fold into the groups of section 3 when judged; no new group without a new root cause
  -> (agent default, unconfirmed) (2026-11-29)
- **BP-D5**: Capture world -> As plan_load_tick_perf.md R15: a throwaway copy of `Workspace`, same render distance as
  the baseline, deleted after -> (agent default, unconfirmed) (2026-11-29)
- **BP-R1**: I1 scope -> Faults only; product FAILs stay on their rows; add TODO rows for SQ-HH-1563, SQ-PS15-07,
  SQ-PS15-27 (2026-11-29)
- **BP-R2**: P1 swap scan fix -> Skip containers with an unrolled loot table, plus a 2 ms per-tick scan budget
  (2026-11-29)
- **BP-R3**: P6 render distance -> "set pack default to 12, set dev instance to 8"; no A/B (replaces B7 `#22`). Perf
  baselines from now on compare at the new distance (the 2026-11-28 Workspace baseline was 32) (2026-11-29)
- **BP-R4**: P2 JEI cache timing -> After the Creative Delight tooltip move (B5) and the JEI hook A/B (B6) (2026-11-29)
- **BP-R5**: I5 targets -> Target finder: census boot, a CSV per seed (no saved fixture worlds) (2026-11-29)
- **BP-R6**: P5 hook stride -> Entity and block entity hooks stride at the normal level, every call at the deep level
  (2026-11-29)
- **BP-R7**: P7 glass frames -> Deep capture first, then decide (2026-11-29)
- **BP-R8**: P7 sharks -> "deep capture, then chose fix. expand to other water pathfinders": the capture covers every
  water-pathing mob, fix chosen after (2026-11-29)
- **BP-D6**: R3 route -> The pack ships no `options.txt` (build_deploy.py trees: kubejs, config, defaultconfigs, server;
  JEI, Rubidium and Sodium Extra option files are player files), so "pack default 12" is a Creative Common client
  first-launch default: applied once when the game writes a new `options.txt` (no player setting overwritten), switch
  and value in `creativecommon-client.toml` -> (agent default, unconfirmed) (2026-11-29)
- **BP-R9**: D6 follow-up: pack default for existing installs -> "Only new installs": no code and no bullet; vanilla's
  12 covers new installs, existing settings are left alone; B7 is the dev instance only (2026-11-29)

### 4.19 2026-12-05: owner rulings on the open decisions

- **DF8**: SQ-CS2-02 and -03 -> Retired; both already carry `@superseded` in `CS2.qb` (`generators-and-tests #40`) (owner, 2026-12-05)
- **DF9**: SQ-EFB-16 -> Stays as is (water deeper than 2 under a structure accepted); multi-angle screenshots of
  structures over water deeper than 2 blocks go to the owner to judge (`terrain-adaptation #2`) (owner, 2026-12-05)
- **DF10**: Ground under villages and outposts the fill misses -> Stays off the huge dirt mound limit (owner, 2026-12-05)
- **DF11**: Block states (about 764,000) -> The agent lists block states to cut: duplicates and redundant blocks from
  other jars, including every Every Compat block; renders and recipes prepared for the not-so-clear cases; the owner
  marks (`performance-and-server #29`, `pack/server #21`) (owner, 2026-12-05)
- **DF12**: Organic Mash on hops -> Advances age 3 (same as 3 bone meals), not one stage; code, SQ-HOP-12 text and
  changelog bullet (`vintage-delight-port #2`); replaces the hops part of SX-R10 (owner, 2026-12-05)
- **DF13**: SQ-WG30-C02 census -> Radius 1000 blocks (row edited in `WG30.qb`; `structures/rates-and-groups #13`) (owner, 2026-12-05)
- **T-OJ7**: Brewing publish sign-offs -> The agent rechecks against later runs, then asks (`creativebrewing/publish #3`) (owner, 2026-12-05)
- **YM-Q1 to YM-Q4**: Text Block -> Add a recipe and a loot table; fix `isShown` if it is an upstream bug (check first);
  show the hex color field; fix color and font pick with nothing selected (`mod-integration #111` to `#114`) (owner, 2026-12-05)
- **YM-Q5, YM-Q6**: Item Block screen REMOVE queueing fixed now; No Collision label width fixed (`mod-integration #115`, `#116`) (owner, 2026-12-05)
- **SF-D2**: Weeds -> Any harvest of a weed at any age, from any harvest source, removes the weed; CR-16 and CR-108
  rewritten (`crops #61`) (owner, 2026-12-05)
- **SF-D3**: TN-03 -> Shrapnel hurts the player who lit the TNT, per the 2026-10-29 ruling (`tnt-and-portal #41`) (owner, 2026-12-05)
- **SF-D4**: Wine on a coaster -> Placeable (AL-52); AL-93 rewritten (`brewin-port #1`) (owner, 2026-12-05)
- **SF-D5**: Flavors -> Temporary; left until the actual flavor changes. No action (owner, 2026-12-05)
- **SF-D6**: Ancient Roll -> Kept (D2 2026-10-31); review its texture and recipe by rendering both, and build a tool
  that renders recipes in the Engineer's GUI crafting table interface repeatably (`texture-tooling #3`, `#4`) (owner, 2026-12-05)
- **SF-D7**: MB-59, BM-08 -> Kept; the tests now say More Mooblooms and Baby Mobs ship nested in Creative Worldgen (owner, 2026-12-05)
- **SF-D8**: Stale numbers -> Docs fixed to match the code, in the doc pass (`process #14`) (owner, 2026-12-05)
- **SF-D9**: FX-05, CIC-23 -> Retired (marked in `fixes_compat.md`, `cozy_cats.md`) (owner, 2026-12-05)
- **SF-D10**: VB-12, NE-17, VN-18, CORN-09, NP-06 -> Confirm in the next run, the owner rules after (`generators-and-tests #54`) (owner, 2026-12-05)
- **SF-D11**: iceboatnerf jar -> Removed (skill `add-mod`, both sides) (`mod-integration #110`) (owner, 2026-12-05)
- **SF-D12**: AE2 meteorite coin flip -> Worldgen redirect forces it true only while a meta builds (`meta-structures #2`) (owner, 2026-12-05)
- **SF-D13**: Cozy cat crash -> Compat mixin defers `replaceVanillaCat` to a server tick (`server-stability #8`) (owner, 2026-12-05)

### 4.20 2026-12-09: rulings on the r1206 and r1209ff questions

- **DF14**: Beach salt patches -> A bug: the patch must place `salt:raw_rock_salt_block` as `patch_salt.json` says, not
  Hearth and Harvest's placed rock salt block; SQ-SALT-04 stays as written (`seasoning #31`) (owner, 2026-12-09)
- **DF17**: Soap on Botania mystical flowers -> Leaves them alone, as DY-12 says: add them to the soap exclusion the dye
  fix used (`dyeing #9`) (owner, 2026-12-09)
- **DF18**: `/dumpall` 27.5 s tick -> Accepted for a dev command; the open part of `server-stability #5` closes and the
  Devtools docs note the tick (owner, 2026-12-09)
- **DF19**: Darkness from armor and held gear -> Stays at level I (one useful strength, as DF4); `armor_effects.md` and
  SQ-AE-04 change to level I (`gear-tuning #3`) (owner, 2026-12-09)
- **DF15**: Blazing Apple -> Stays at Fire Resistance I (no second level); the Hostile Delight writeup and SQ-W2FP-06
  change to level I (`hostile-delight #6`) (owner, 2026-12-09)
- **DF16**: Lava speed with Fire Resistance -> Check with a real player on a client first; fix only if it holds
  (`item-physics #20`) (owner, 2026-12-09)

### 4.21 2026-12-09: Skylands, leaves, Toxin, tip 88

- **DF20**: Skylands season crops -> Each season Skylands spawns exactly this list (replaces today's crops; cave rules
  every biome has stay): spring cherry trees, onion, adzuki beans, cabbage, strawberries; summer mango and peach trees,
  melon, mini melon, banana, rice, bell peppers; autumn apple tree, wild hops, plain red and white grapes, pumpkin,
  potato, oats; winter fig tree, sweet berries, blueberries, red and white taiga grapes (`wild-crops #16`) (owner, 2026-12-09)
- **DF21**: Fruit leaves -> Player-placed leaves never fruit; Silk Touch moves flowering or fruiting leaves with their
  state; bone meal works only on leaves that can already fruit (kept); Fruits Delight leaves get the same Silk Touch
  move through a Compat mixin (`vinery-port #6`) (owner, 2026-12-09)
- **DF22**: Toxin values -> 1 damage every 2 s, 30 s at level I, Slowness II, Weakness II, Nausea, poison-green hearts;
  milk does not clear it and the effect text says so; Magic Resistance blocks its damage ticks; icon: palette swaps of
  the vanilla Poison icon into dark greens and blacks or grays, rendered for the owner to pick (`ocean-foods #2`) (owner, 2026-12-09)
- **DF23**: Toxin brewing -> Potion of Toxin = Potion of Poison II + fugu slice; Antidote = Potion of Toxin + fermented
  spider eye, or awkward potion + raw lionfish; the Antidote cures Toxin and Poison (`ocean-foods #2`) (owner, 2026-12-09)
- **DF24**: Toxin from mobs -> Audit every pack mob that poisons today first; the owner picks from the list (owner, 2026-12-09)
- **DF25**: Loading tip 88 -> Name the 3 boat speed tiers on ice (blue, packed, plain) and how they compare with vanilla
  (`interface #34`) (owner, 2026-12-09)

- **DF26**: Toxin mobs (from the DF24 audit, feature_writeup/toxin_mob_audit.csv) -> Rattlesnake, komodo dragon,
  centipede, box jellyfish, pufferfish, lionfish and mimic octopus apply Toxin; pufferfish, lionfish and rattlesnake give
  level I, the rest level II; mob Toxin lasts 15 s per level (I 15 s, II 30 s, III 45 s, and so on) (`ocean-foods #2`) (owner, 2026-12-09)

- **DF27**: Toxin length (replaces the levels of DF26) -> Toxin has no strong version: always level I, only the length
  changes. Food, the Toxin potion and the strong mobs (komodo dragon, centipede, box jellyfish, mimic octopus) give 30 s;
  the weak mobs (pufferfish, lionfish, rattlesnake) give 15 s (`ocean-foods #2`) (owner, 2026-12-09)
- **DF28**: Skylands extras -> Skylands Winter keeps rooted and truffle dirt; Skylands Summer loses Terralith's cactus
  and the glow berries under the islands (cocoa stays); Skylands Autumn uses Terralith's existing pumpkin patch in place
  of the wild crops pumpkin rule (`wild-crops #16`) (owner, 2026-12-09)
- **DF29**: Fruit leaves, revised (replaces the Silk Touch half of DF21) -> Silk Touch does not move fruiting leaves;
  only leaves grown naturally on a tree fruit. Placed leaves never fruit, and bone meal stays limited to leaves that can
  already fruit. The Fruits Delight Silk Touch mixin is dropped (`vinery-port #6`) (owner, 2026-12-09)
- **DF30**: Toxin and Antidote icons and colors -> Toxin effect icon is palette E (green-black two-tone) of vanilla
  Poison; Toxin potion liquid is black (effect color 0x141414). Antidote effect icon is Alex's Mobs `poison_bottle`
  with its liquid swapped to palette G (deep emerald); Antidote potion liquid is dark green (0x246D31). Renders:
  [toxin_icon](renders/toxin_icon/README.md), [antidote_icon](renders/antidote_icon/README.md) (`ocean-foods #1`)
  (owner, 2026-12-09)

### 4.22 2026-12-09: Yuushya stonecutter and backport defaults

- **DF31**: Yuushya primitive stonecutting (CQ-YMB-09, 31 vs 32 uses) -> Any of the 32 primitives cuts into any other
  in the stonecutter, not only `cube_0` into the 31 others (`decor-and-framed-blocks #7`) (owner, 2026-12-09)
- **DF32**: Yuushya backport agent defaults R8 to R11
  ([plan_yuushya_backport.md](old_plans_need_execute/plan_yuushya_backport.md) section 1) -> All four confirmed as
  built: folder and jar name, item names through the names.md audit, History List bounded in memory, no `shape_item`
  (owner, 2026-12-09)

### 4.23 2026-12-10: crop seasons and the courier spawn point

- **DF33**: Crop seasons audit (`crops #65`, [crop_season_review.csv](crop_season_review.csv)) -> Redesigned: biome
  climates four-season, frozen, wet, dry, arid and a new fungal one; all-year frozen and arid rules; a fungal season for
  mushroom biomes; a new desert type (cactus); cave heights off above y 64; grapes on a frozen-to-arid chain; 32 of the
  68 review rows retyped (the owner's two later spread passes the same day override the first list for 15 crops;
  resulting spread spring 14, summer 25, autumn 14, winter 9), flower bushes untyped, flax out of the pack. The full rules and the per-crop table are the ruled design in
  [crops.md](crops.md) 2.12.1 (not built). Rows: `crops #65` to `#68`, `seasons #4`, `wild-crops #18`; rubber fluid
  output with `engineering/dreams-and-desires #2` (owner, 2026-12-10)
- **DF35**: Frozen and arid rules vs other crop rules (`crops #66`) -> The cave height rule and the grape chain win over
  the all-year frozen and arid rules; the mushroom type is neutral in dry biomes in both seasons ([crops.md](crops.md)
  2.12.1) (owner, 2026-12-10)
- **DF34**: Courier Spawn Point recipe and texture (`mod-integration #9`, `#8`) -> Both pinned: they wait on Creative
  Loot. Not a ruling on the recipe itself (owner, 2026-12-10)

### 4.24 2026-12-13: DF36 to DF51 (crop season defaults, wood cut redesign)

- **DF36**: Grass in arid biomes (`crops #66`) -> grass is off in arid biomes too (owner, 2026-12-13)
- **DF37**, **DF39**: Fungal HUD color and sky; grapes in fungal biomes -> kept as built (Autumn's color, sky tint 0.5;
  every grape neutral in fungal biomes) (owner, 2026-12-13)
- **DF38**: Which biomes are fungal (`seasons #4`) -> Terralith Mirage Isles joins Mushroom Fields in the fungal season
  list (owner, 2026-12-13)
- **DF40**: Tooltip lines (`crops #66`) -> "Fungal" is shown only for crops that are fertile in it; "Arid" and "Frozen"
  are shown on both the fertile and the off-season lines (owner, 2026-12-13)
- **DF41**: Mini melon (`crops #65`) -> it should exist now (Delightful's, spawns in the world); verify the block and
  type it in the season table (owner, 2026-12-13; the doc's claim that the pack registers none is to be checked)
- **DF42 to DF48**: Every Compat and D&D wood cut (`performance-and-server #42`, `#44`, `#45`; perf.md 11.4) -> redesign
  (owner, 2026-12-13, "assume a fresh install"): no save swaps and no twin swapping for any cut block (the DF42
  nearest-wood table, DF45 oak twins, DF46 split, DF48 survivors and dummy handling are void); Every Compat
  registration follows its config (DF43) and its content is dropped there; smoked wood and its Every Compat blocks are
  removed; treated wood is added to the Every Compat wood list as a standard wood; every Create: Dreams & Desires wood
  is dropped entirely (not only rose; the Steam 'n' Rails rose tracks and ids other mods build from those wood types go
  with it, owner 2026-12-13: everything of those woods); the Handcrafted boards of the cut woods are cut too (DF47). Needs intake: rewrite `tools/gen_block_cuts.py`
  (`NEAREST`, `MOD_CUTS`), the swap lists, the lint and tests PF-42 to PF-45 and PF-121 to PF-124; cut ids a world still
  holds are replaced with the oak equivalent (owner, 2026-12-13, "replace w/ oak"): the one swap kept, one oak target per cut
  block (oak where Every Compat or the base mod has none: the base mod's oak block), not the kept-wood table of DF42; a
  chest or drawer loses its contents if the oak block has another block entity type, accepted.
- **DF49**: Small Dark Fire frames (`generators-and-tests #54`) -> also fill small frames with vanilla portal blocks
  when Immersive Portals declines (owner, 2026-12-13)
- **DF50**: Honey and slime as frame camo (`blockrunner #37`) -> add honey and slime blocks to
  `#framedblocks:frameable`; BR-15 then tests framed honey (-0.055) (owner, 2026-12-13)
- **DF51**: Fluid Jug on water (`hearth-and-harvest #19`) -> behaves like a bucket (the built default), no change
  (owner, 2026-12-13)

## 5. Merged from

Records only, not edited any more: the plans linked in section 4, plus
[plan_prescratch_fixes.md](old_plans_need_execute/plan_prescratch_fixes.md) and
[plan_exec_1117.md](old_plans_need_execute/plan_exec_1117.md), which hold no rulings. Their food rulings are in the food
and farming plan. From the run docs [2026-12-02](testing/scratch_run_2026-12-02.md),
[2026-12-03](testing/scratch_run_2026-12-03.md) and [2026-12-03 b](testing/scratch_run_2026-12-03b.md) only the open
questions, failures and looks moved here.

## 6. Running changes

- 2026-12-04: plan made from the dated fix batches and run r1204.
- 2026-12-04: findings of the scratch test rewrite added: steps 6 to 8, the flooded cabins ruling and DF13. Wild hops may
  still be too rare: SQ-HOP-06 and SQ-PS15-11 were rewritten to measure it (`largecontent/mod-additions #71`, food and
  farming plan). The SQ-SRM-07 failure may be a test fault: it counts a square whose corners lie outside the magma's
  3 block range (`mod-integration #15`, snow plan).
- 2026-12-04: the rows of steps 1 to 9 and the failures of section 2.2 moved to [plan_serious_fixes.md](plan_serious_fixes.md), with their diagnoses; DF1 to DF7 stay in this plan's decisions doc.
- 2026-12-05: 12 rows (section 1.1), Yuushya questions Q1 to Q6 and T-OJ7 moved here (owner, 2026-12-05).
- 2026-12-05: every open item of the decisions doc answered (owner), rulings in section 4.19; rows added or logged per ruling.
- 2026-12-05: doc pass (owner: update all docs): sections 1, 2, 3 and 6 brought in line with 4.19; the decisions doc dropped the stale list of ids asked in the 1.3.1 doc; writeups of TNT shrapnel, hops, Yuushya, Ancient Roll, structure tuning and user checks updated. No changelog bullet (nothing built).
- 2026-12-09: section 3.6 added from run r1209ff; DF19 asked (Darkness level of armor). No row changed status; no changelog bullet (nothing built).
- 2026-12-09: DF14 to DF19 answered (owner), rulings in section 4.20; rows logged.
- 2026-12-09: step 10a and the 4.20 rulings built and installed (Worldgen, Compat, Elements, Delight, Yuushya 06; iceboatnerf jar out of mods/); `server-stability #5` closed (DF18); new row `interface #34` (loading tip 88 false without iceboatnerf). Rows say what to retest; changelog bullets added at this milestone.
- 2026-12-09: bug row breakdown (owner: all + d): 11 rows closed on passing tests, 7 to Testing for reruns; built gear-tuning #1 (Equipment guards), jei/jei-coverage #8 (armor trims lists, audit armor_trims_audit.csv), pack/server #37 (Separated Leaves overrides, baseline rows); test rows fixed for earth-fill #1, hearth-and-harvest #2, #7, hostile-delight #2; HH-1273 split to hearth-and-harvest #14. No changelog bullet yet (trims change goes in at plan finish).
- 2026-12-09: group 2 build: hearth-and-harvest #14, #9, mod-integration #103, #104, ui/wthit #14 built and installed; ocean-foods #2 Toxin built (Common not installed: other sessions' Common edits); wild-crops #15 data and review CSV; oven #9 no clashes (recipe_clash.py); process #12 cdevtest cmd; texture-tooling #4 render tool and #3 renders; performance-and-server #29 cut list for the owner; process #14 closed. performance-and-server #24 held (Oxidation work in another session).
- 2026-12-09: DF31 and DF32 (Yuushya stonecutter, backport defaults R8 to R11) answered (owner), rulings in section 4.22; `decor-and-framed-blocks #7` is now the build row. No changelog bullet (nothing built).
- 2026-12-10: build pass (orchestrator build agent, owner away). Built: `decor-and-framed-blocks #7` (Yuushya `-07`, DF31),
  `mob-and-block-tweaks #6` (the popped bush was Buzzier Bees' flower fertilizing, not Bushier Flowers: grown bushes on
  its blacklist, flowers.js). To Testing with reruns only: `hearth-and-harvest #2`, `structures/earthfill #18`,
  `generators-and-tests #54`. Audit for the owner: `crops #65` ([crop_season_review.csv](crop_season_review.csv), DF33).
  Asked: DF33, DF34 (courier recipe). Findings logged, not fixed: `worldgen/biomes #9` (SQ-WGE-04b false negatives are
  all Terralith underground starts in mantle caves or deep dark), `performance-and-server #42` (Workspace census done;
  the cut needs a registration hook in Every Compat's `SimpleEntrySet.registerBlocks` and a boot to verify). Held:
  `performance-and-server #24` (owner 2026-12-10: with the Oxidation rework), owner looks and picks (`process #11`,
  `terrain-adaptation #2`, `blocks/flower-pots #10`, `mod-integration #8`), `item-physics #20` (DF16 client check
  first), `creativebrewing/publish #3` (T-OJ7 recheck is a doc review). Changelog bullets: Yuushya Modelling, Flowers.
- 2026-12-10: DF33 and DF34 answered (owner), rulings in section 4.23; DF35 asked (frozen and arid rules vs cave and
  grape rules, mushroom type in dry biomes). Rows added and logged per ruling. No changelog bullet (nothing built).
- 2026-12-10: DF35 answered (owner, recommended option), ruling in section 4.23; decisions doc empty. No changelog bullet.
- 2026-12-11: crop season rows built (orchestration 2026-12-11, unattended): `crops #65` to `#68`, `seasons #4`,
  `wild-crops #18` at Testing (Creative Calendar jar built; crops.md 2.12.1 "As built", CR-112 to CR-119, weather.md
  WE-37, WE-38). Agent defaults DF36 to DF41 in the decisions doc. No changelog bullet (plan not finished).
- 2026-12-13: section 4.24 deltas built (orchestration 2026-12-13, lane C): DF36 grass off in arid, DF40 tooltip words
  (`crops #66`), DF38 Mirage Isles fungal (`seasons #4`), DF41 mini melon typed warm_wet (`crops #65`) in Creative
  Calendar and its runtime data; DF49 small Dark Fire frames get vanilla portal blocks (`generators-and-tests #54`,
  Creative Magic); DF50 honey and slime in `#framedblocks:frameable` (`blockrunner #37`, Creative Common key
  `b.t_framedblocks_frameable`, tag in `blocktags.js`; BR-15 tests framed honey -0.055). Not built: DF42 to DF48
  (wood cut redesign: an intake first). DF37, DF39, DF51 need no change. No changelog bullet (plan
  not finished).
- 2026-12-13: test-row ruling: PL-13 text and SQ-PS15B-11 values deferred (owner unsure), hand-over. (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: SQ-WGE-13 meteorite split 20/53/27 and MS-31 allays about 8 of 10 outposts accepted as measured; passes rewritten, no worldgen or spawn change. (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: SQ-FO-01 deferred (canned sources still in flux). (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: SQ-NSM-08 pass allows Forge's kept registry ids (counted apart from real content refs). (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: SQ-NP-03 expects no End portal from Flint and Terrasteel (intended). (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: SQ-WGE-00 refreshes configs_edited/root_config/creativeworldgen-common.toml from the live config. (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: SQ-CP-05 drops its salmon and cod half; SQ-BBQ-16 and SQ-BREED-03 tightened (prove the amplifier, clean control) and rerun; SQ-CMG-01, SQ-LE-00 and SQ-SCAT-06 fixed as test faults (run default 11). (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
