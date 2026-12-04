<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Pack 1.3.1: open decisions

**Type:** decisions doc for [plan_1.3.1.md](plan_1.3.1.md). Only questions still waiting on the owner.

Answer by id in chat ("CR-D2 rec, RP-D2 alt 1") or after `Answer:`; "rec" takes the recommended option. An answered
item moves to the plan (section 0, settled decisions) and leaves this file. The file is deleted when it is empty.
Steps are the plan's section 11.2. Snow questions (SN-H, WD-H, SNOW-D2, SNOW-D3) are in
[plan_snow_decisions.md](plan_snow_decisions.md).

## Answer first

- **REL-1** (`releases #2`): the 1.3.0 update deletes `baby_mobs-common.toml`, `creative_labels-common.toml` and
  `more_mooblooms-common.toml` and ships renamed files with default values, so a player's or server's own values are
  lost. Rec: before applying 1.3.0 to a folder with edited values, copy them over by hand. Alt: the apply script carries
  them over; accept the loss. Answer:
- **PL-1** (`food-tuning #70` to `#72`): does Raspberry Pie 2.0.0 (XP from new foods, plan section 8) ship in 1.3.1?
  Your current list of 1.3.1 plans leaves `plan_rp_2_0` out. Rec: its own update after 1.3.1. Alt: keep it in step 4.
  Answer:

## Confirm as built

Built with the recommended option, and the scratch test passed (r1203 or r1204) where there is one. One answer covers
all; name the ids you want changed.

- **CONF**: rec: confirm all. Answer:

| Id | Row | What was built |
|---|---|---|
| FX-3 | `farming/wild-crops #10` | "Hot dry grassy" is the generator's warm dry grassy, 12 biomes ([crops_by_biome.md](crops_by_biome.md)) |
| SR-D1 | `hearth-and-harvest #2` | SQ-HH-1232 expects 864 to 963 |
| SR-D2 | none | SQ-WGE-06a and -06c read `pool_tag_report.md` |
| SR-D5 | `structures/rates-and-groups #9` | Worldgen config copied again to `configs_edited/` |
| F2-D2 | `creativesplit/regression #14` | SQ-SPF-51 belongs to this row, not `recipes/engineering #10` |
| F2-D3 | `largecontent/mod-additions #18` | SQ-FDB-07 is judged by the wheat count |
| F2-D4 | `mod-integration #39` | SQ-FTH-59 clears Resistance before the kill |
| F2-D6 | `pack/server #9` | SQ-PF-01 and -02 expect only the hooks the row sets up |
| F1-D10 | `creative-delight-members #6` | Fluid-tag fill steps fixed in Creative Delight's `F.assemble` |
| F1-D3 | none | Unused Rustic Delight `has_*` tags left alone |
| SR-D6 | `structures/rates-and-groups #9` | `structure_group_estimates.md` (63.66 -> 63.67) is to be committed as generated output; not committed yet |

## New from the scratch runs r1203 and r1204

- **R4-1** (`largecontent/mod-additions #73`): crow nests are in about 1 in 10 forest chunks, the docs say 1 in 6. Rec:
  fix the docs. Alt: raise the rate. Answer:
- **R4-2** (`largecontent/mod-additions #39`): a Golden Roll can be eaten at full hunger; `golden_food.md` says yes,
  `roll_delight.md` says no. Rec: keep it, fix `roll_delight.md`. Alt: not at full hunger. Answer:
- **R4-3** (none): Dragon Tonic stacks to 32; `stack_sizes.md` says 32, `hostile_delight.md` says 16. Rec: 32. Alt: 16.
  Answer:
- **R4-4** (`largecontent/mod-additions #45`): Blazing Apple gives Fire Resistance I, `hostile_delight.md` says II. Rec:
  keep I, fix the doc. Alt: II. Answer:
- **R4-5** (`structures/metas #13`): SQ-WGE-11 compares meta structure shares "within 15 %" with no baseline to compare
  to. Rec: drop that comparison. Alt: record a baseline first. Answer:
- **R4-6** (`structures/rates-and-groups #11`): at waystone ruins the waystone is 14 to 21 blocks from the located
  point; the test says 4 to 12 from the center. Rec: you look at one ruin in game, then the test text follows. Alt: drop
  the distance rule. Answer:
- **DC-1** (`gameplay/misc #18`): Dreamcatcher: placeable or not, and which rewards for sleeping near one? No
  recommendation, the row names none. Answer:

## Scratch failure fixes

- **FX-1** (`structures/metas #10`): witches at the witch wagon. `spawn_boxes.json` gives `eugene:witch_wagon` the
  same witch spawns as the swamp hut, also inside a witch coven; test ST-317 expects none at the wagon. Rec: keep the
  spawns and fix the test. Alt: no witch spawns at any wagon; none only at wagons inside a coven. Answer:

## Step 0a (no-jar config, text and row fixes)

- **CR-D2** (`generators-and-tests #46`): deploy/latest now holds 1.3.0, so the 1.2.02 jars need their own frozen set.
  Rec: keep the 1.2.02 set and add a 1.3.0 boot-1 set once 1.3.0 ships. Alt: keep 1.2.02 only. Answer:
- **SNOW-D4** (`creative-compat-publish #35`): an old FOV value of 0.25 carried into the new setting. Rec: skip a
  carried 0.25. Alt: carry as is; halve any carried value. Answer:

## Step 0b (test-row and tooling fixes)

- **BUG-D2** (`pack/server #37`): perf test baseline. Rec: a baseline CSV under `perf/`. Alt: an allowlist in the
  runner. Answer:
- **F1-D7** (`tooling/generators-and-tests #3`): the microblock recipe. Rec: remove. Alt: keep. Answer:
- **F1-D8** (same row): the Create Additions electrum mixing recipe. Rec: re-point to the pack's electrum. Alt: remove.
  Answer:
- **F1-D9** (same row): the netherite sheet pressing recipe. Rec: remove now. Alt: re-point. Answer:

## Step 1 (Creative Common)

- **RP-D9** (`raspberry-pie-publish #52`): the inventory effect layout. Rec: two rows of compact icons. Alt: tighter
  columns; the note meant the Raspberry Pie widget. Answer:

## Step 2 (Equipment)

- **CMP-D4** (`creative-compat-publish #40`): what is wrong with the face and hands slots? Rec: worn items are not
  drawn and the slot names are raw. Alt: slot icons are missing; both. Answer:
- **CMP-D6** (`creative-compat-publish #41`): which MCA rings fit the ring slot. Rec: all five. Alt: engagement and
  wedding rings only. Answer:
- **BUG-D6** (`gear-tuning #1`): how to guard recipes against missing items. Rec: `global.has` guards. Alt: NCH skips
  air outputs. Answer:

## Step 3 (Creative Compat)

- **SNOW-D5** (`blockrunner #22`): the lip on honey and mud. Rec: full-height tops with a 2 px drawn sink. Alt: really
  lower the blocks; camera smoothing only; leave it. Answer:
- **SNOW-D6** (`blockrunner #23`): WTHIT line on unripe crops. Rec: "Walk Through: 1.00x (slows from half grown)".
  Alt: grown speed in gray; slow unripe crops too. Answer:
- **CMP-D1** (`creative-compat-publish #43`): cosmetic armor auto-fill. Rec: shift-click armor goes to the cosmetic
  slot while that screen is open. Alt: copy worn armor in when the screen opens. Answer:
- **CMP-D2** (`creative-compat-publish #44`): the Engineers GUIs resource pack look on the Curios, cosmetic armor and
  Attributes screens. Rec: you name the source and palette, the agent runs `palette_swap.py` and shows a preview. Alt:
  you supply finished textures; drop the row. Answer:
- **CMP-D5** (`creative-compat-publish #45`): Lightman's Currency inventory buttons. Rec: remove from both inventories
  and keep another way to open Team Manager. Alt: move them to the Curios screen; creative only. Answer:
- **CMP-D7** (`creative-compat-publish #42`): Curios column layout. Rec: 8 rows per column. Alt: fit to screen height.
  Answer:
- **CMP-D8** (`creative-compat-publish #47`): attribute descriptions. Rec: the agent drafts, you review. Alt: you
  write them. Answer:
- **CMP-D9** (`creative-compat-publish #48`): empty corpse decay. Rec: two hits, no drop. Alt: two hits plus bones;
  skeleton by hit, then by time. Answer:

## Step 4 (Raspberry Pie)

- **RP-D1** (`raspberry-pie-publish #40`): ladder view with 5, 6 and 7+ unlocks on one point. Rec: 2x2; 5 to 6 use a
  2x3 grid filling the bottom row first; 7+ use 2x3 with a "+N" cell. Alt: a third column; 5 = 2x2 plus one above.
  Answer:
- **RP-D2** (`raspberry-pie-publish #41`): new diversity levels per effect. Rec: Jump Boost 1, Luck 3.5, Night Vision
  5, Water Breathing 5, Speed I 8.8, Haste I 12.8, Strength I 17.1, Regeneration unlock 10, flat 21.5. Alt: you give
  the levels; fold into `food-tuning #34`. Answer:
- **RP-D3** (`raspberry-pie-publish #43`): the effect widget docks left (x -24) and the Shift+T unlock re-locks when
  the inventory closes. Rec: intended. Alt: a bug. Answer:
- **RP-D4** (`raspberry-pie-publish #47`): the adjustment bread icon. Rec: vanilla bread by model reference (no new
  texture). Alt: another bread. Answer:
- **RP-D5** (`raspberry-pie-publish #50`): Liquid Diet Log overview. Rec: you name the texture and palette; content
  "Drinks tasted: N of M", last drink, per-type counts. Alt: the count only. Answer:
- **RP-D6** (`raspberry-pie-publish #46`): which hover tip lacks an effect line. Rec: the agent looks first, then adds
  the effect description line. Alt: already built by `#23`. Answer:
- **RP-D7** (`raspberry-pie-publish #48`): sort modes on the uneaten tab. Rec: all modes. Alt: only the eaten tab's
  modes. Answer:
- **RP-D8** (`raspberry-pie-publish #51`): the widget in the creative inventory. Rec: look in the pack first, then a
  standalone widget on the creative tab. Alt: filter off in creative. Answer:

## Step 5 (Creative Delight)

- **CR-D4** (`cooking/kitchen #35`): "knife vanish is in creative mod" read as creative mode. Rec: a Creative Delight
  mixin hands the knife back in creative when it is not in the inventory. Alt: close as upstream Farmer's Delight
  behavior. Answer:
- **BUG-D7** (`hearth-and-harvest #2`): the umbrella row. Rec: split items 1273, 1232 and 307 into their own rows.
  Alt: keep the umbrella. Answer:

## Step 6 (Engineering)

- **F1-D1** (`mod-integration #62`): the Immersive Weathering trapdoor splashing recipe. Rec: delete it like the door.
  Alt: keep. Answer:
- **F1-D2** (same row): hand-crafting IW cut and plate iron. Rec: no hand-craft. Alt: add it. Answer:
- **F1-D2b** (same row): rusty ingot, nugget and sheet metal have no source. Rec: add them to the removed list. Alt:
  give them recipes. Answer:
- **F1-D2c** (same row): which IW stages hand-craft to rusty. Rec: exposed, weathered and rusted (not waxed). Alt:
  exposed only. Answer:
- **F1-D5** (`engineering-recipes #3`): "compressed steel plate block". Rec: the same block, with a 9 to 1 recipe.
  Alt: a second block. Answer:
- **F1-D6** (same row): cast iron, constantan, electrum and netherite plate blocks lack recipes. Rec: add now. Alt:
  later. Answer:

## Step 7 (Worldgen)

- **BUG-D1** (`pack/server #25`): falling blocks during pregen. Rec: hold them in FallingBlock.tick. Alt: restart the
  window at the first block tick; census only. Answer:
- **SR-D3** (`pack/server #19`): the shipped biome layout cache still carries the removed "updated stats" message.
  Rec: regenerate it with the current jar and ship it in 1.3.1. Alt: change the row to accept the old message. Answer:

## Step 8 (Devtools and perfBot)

- **T-CM1** (`performance-and-server #13`): a persistent JEI tooltip and color cache. Rec: hold until the B5 and B6
  measurements. Alt: build now; drop. Answer:

## Step 10 (client and scratch checks)

- **CR-D3** (`performance-and-server #8`): the AMD draw-call crash. Rec: a client bisect (ImmediatelyFast
  fast_buffer_upload off, newer Distant Horizons, baseline). Alt: pin it like `#38`. Answer:
- **T-BF2** (owner look): CQ-PS15B-01, the `wthit_snow_3` shot shows stone under the crosshair. You look at the shot.
  Answer:
- **T-BF6** (`tooling/scratch-1115-follow-ups #16`): the warped forest heap spill. You look in game. Answer:

## Not blocking a step

Status changes (held, nothing applied):

- **BUG-C1**: set `creative-calendar #2` Complete on its scratch PASS runs. Rec: yes. Answer:
- **T-CLOSE**: set `creative-common-publish #22`, `creative-compat-publish #22` and `#23` Complete (single test passed
  in r1128g, fix holds since 2026-11-30). Rec: yes. Answer:
- **T-BF4**: close `tooling/process #5` (never-run pass) as superseded, since the scratch queue was removed
  2026-12-01. Alt: keep it for PROC-13 and PROC-15. Answer:
- **T-CM2**: record the perf builds in `jar_archive/perf_hold/` as superseded (installed jars already carry those
  commits; nothing deleted). Alt: keep them as an A/B reference. Answer:
- **BUG-D5**: close `items/jars #7` as a duplicate of `#15`. Rec: yes. Answer:

Other:

- **BUG-D3** (`jei/jei-coverage #8`): the Armor Trims JEI crash. Rec: hide its JEI category. Alt: exclude non-vanilla
  armor; remove the mod. Answer:
- **BUG-D4** (`farming/crops #42`): no winter line on tall grass. Rec: by design, stays quiet. Alt: show it. Answer:
- **T-CM3** (`ui/loadingtips #3`): loading tips. Rec: you review all 199 drafts in one round. Alt: ship only the 92
  marked keep. Answer:
- **T-BF3** (`generators-and-tests #23`, `#24`): the r1118 rerun R7. Rec: drop it and fold its ids into the F5 rerun.
  Alt: run R7. Answer:
- **T-BF5** (`performance-and-server #1`): 91 failed compat recipes. Rec: keep Planned, low, after 1.3.1. Alt: do it
  in U-P2. Answer:
- **T-OJ2** (`dairy-fats-and-batter #2`): the whale oil cauldron route. Rec: drop. Alt: build a cauldron helper.
  Answer:
- **T-OJ5** (`farming/crops #56`): adzuki replant. Rec: no mixin. Alt: a replant mixin. Answer:
- **T-OJ6** (`blocks/flower-pots #10`): hanging pots as wall lanterns. Rec: you look, then remove. Alt: keep. Answer:
- **T-OJ1** (food rows): blubber, pizza values, powder palette, Sweet Berry Pie. Rec: one question round when the
  other_jars plan restarts. Answer:
- **T-OJ7** (`creativebrewing/publish #3`): brewing publish sign-offs. Rec: the agent rechecks against later runs,
  then asks. Answer:
- **SR-D4** (`mod-integration #51`): `creative_flesh.md` contradicts itself on Harvesting rolls for flesh mobs; the
  code gives them a roll. Rec: keep the roll and fix the doc. Alt: no roll on flesh mobs (code change). Answer:

## Parked: other jars

These wait for [plan_combined_other_jars.md](old_plans_need_execute/plan_combined_other_jars.md); nothing to answer for
1.3.1. Art or palettes from you: OJ3 pizza textures (`baking/baked-goods #20`), OJ4 dessert cookware, muffin textures,
batter uses and non-food plates (`baking/baked-goods #36`, `#2`, `dishes/ingredients #7`, `placeable-food #1`), OJ8
smoothie sprites (`sweets #10`).
