<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch fixes plan (2026-12-10)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for fixing every FAIL of the scratch runs of
2026-12-08 to 2026-12-10 (r1208fr, r1209ff, r1209oxdb, r1210pb, r1210u, r1210c, r1210s1; run docs
[scratch_run_2026-12-09b.md](testing/scratch_run_2026-12-09b.md), [scratch_run_2026-12-09c.md](testing/scratch_run_2026-12-09c.md),
[scratch_run_2026-12-10.md](testing/scratch_run_2026-12-10.md)). Row status and text stay in `todo.csv`: rows are
linked by id here, never copied. Open decisions: [plan_scratch_fixes_1210_decisions.md](plan_scratch_fixes_1210_decisions.md).

Scope (owner, 2026-12-10): product bug rows and test-tooling rows. One general-purpose agent per group, run one at a
time (builds never overlap); the orchestrating session builds, installs and commits per group. No scratch rerun at the
end: the hand-over lists the test ids to run.

## 1. Rulings (owner, 2026-12-10)

| Row | Ruling |
|---|---|
| meal-rules-and-feasts #1 | Hearty Lunch Nourishment 4800 (game); fix large_meals.md. |
| food-tuning #74, seasoning #34 | +2 saturation is a placeholder bonus for most flavors; the real bonuses are deferred to the full flavor integration. Docs say placeholder; tests expect +2 saturation for now. |
| canning #25 | Canned pufferfish keeps Poison II, Hunger III; fix the test text. |
| canning #26 | Sushi is not cannable: remove canned rice rolls and every other canned sushi item and recipe; can_parity.md states the rule. |
| vinery-port #4 | Stage-3 grape drops 3 seeds (game); fix VN-16. |
| vinery-port #5 | Settled without a ruling: the Winemaker timer moved on 2026-10-27 to `vinery-common.toml` `[trader] ownSpawnerInterval` ([wandering_trader.md](wandering_trader.md)). CQ-WT-05 and user check WT-01 are stale; they check that key instead. |
| crops #63 | Pineapple sapling on farmland allowed (game); fix CR-36. |
| crops #64 | Manasteel hoe tills 3x3 (fix code and the crops.md table). |
| ocean-foods #3 | Keep Oceanic Delight's sea_pickle_slices replacement; fix SQ-FF-34. |
| cooking-recipes #1 | Add a campfire route for the Miner's Delight arthropod. |
| hostile-delight #9 | Keep the ghast tear rate; ghast tentacles and all their uses are dropped from Hostile Delight. hostile-delight #7 (tentacle on a campfire) closes with it. |
| gear-tuning #3 | Held gear effects at level II only where the effect scales with its amplifier; others level I, docs say so. |
| watering-and-soil #2 | CQ-RFX-03 uses item_dict's `fertile_soil`. |
| generators-and-tests #54 | Fix as bugs: SQ-VB-12 (lone stem refuses seeds), SQ-NE-17 (golden egg falls to an item when the first cell holds a torch, flower or rail). Intended: SQ-CORN-09 (villagers do not breed on corn; test changes). SQ-NP-06: the minimum portal interior is 1x2 (walkable); the test checks 1x1 makes none and 1x2 makes one. |
| tooltips #25 | Glycerol has no Tastes sweet! line: the override was built and then dropped (glycerol is not sugar). Remove the promise from tooltips.md and fixes_compat.md N-02; CQ-TTP-03 checks the line is absent. ui/tooltips #9 keeps its own scope. |
| food/seasoning #9 | The six flavors without art (ardent_sauce, chorus_sauce, ghost_pepper, glowing_sauce, ice, relish) use the salt seasoning overlay for now. New: a client config picks which seasoning's overlay a seasoned item shows, first or last applied, default last (new row, built in G2). |
| fungi-delight-port #2 | The doc follows the game's block count (17), unless the 17th is a stray registration: then report it. |
| placeable-food #7 | Add an empty-hand take-back for every placed FoodBlock dish (G2b). Widened (owner, 2026-12-10; G2c): a plain empty-hand click still takes back a Display Delight dish. Crouch-click picks up any placed dish from any mod, even with a full hand. A feast is picked up only by crouch-click and only when full; a full cake or pie likewise. Identify every other placed food in the pack and include it. G2c follow-up (owner, 2026-12-11): candle cakes left out; a crouch-click on a Brewin' coaster takes back what sits on it, the coaster stays; unripe cheese wheels are picked up; Delightful's sliced melon and pumpkin left out; pancake stacks stay placed piles (any state). |
| hearth-and-harvest #15 | Create mixing resolves a conflict to the most complex matching recipe first (most ingredients), falling back to simpler ones only when it cannot run; so acid wins over water + redstone -> mundane potion (G4). |
| seasoning #36 | Seasoned foods store the first and last applied flavor in their data; the rest of the order is not kept. The client config shows the first or last one, default last (G2b). A seasoning cannot be applied to a food twice: a craft that would add a duplicate is refused (G2b checks or enforces it). |
| brewin-port #2 | With the pack temperature on, the keg's heat and cold tags count on the pack heat scale at flat values: `#brewinandchewin:heat_sources` 82.5 (hot), `#brewinandchewin:freeze_sources` 17.5 (cold), after the blocks with their own value; they warm and chill players too (owner, 2026-12-11, after the mapping review). |
| electrified-blocks #14 | Only a real shock (row, wire or line) blames a later death on the shock; Shocked from a potion or command alone gives the generic death message. Fix the code, the docs and SQ-ELB-43 (owner, 2026-12-11). Built by the shocked_electrified session's Creative Engineering lane, which holds that jar. |
| hearth-and-harvest #15 (follow-up) | No basin wait: Create already runs the recipe with the most ingredients first; ingredients go in together. Test fix only (owner, 2026-12-11). |

## 2. Groups

Order: G1 to G6. Each group: fix, headless checks, build, install, rows to Testing with a `log`, commit.

| Group | Jar or area | Rows |
|---|---|---|
| G1 | Creative Delight content (recipes, items, names, models, tooltips, JEI) | creative-delight-members #7, meals #71, rice-egg-and-sushi #2, sweeteners-and-syrups #1, canning #24, #25, #26, oven #10, cooking-recipes #1, hostile-delight #4, #7, #8, #9, ocean-foods #3, #4, seasoning #32, #35, framework #14, food/seasoning #9, tooltips #24, #25, ui/tooltips #9, jei-coverage #37, drinks #24, hearth-and-harvest #13, fungi-delight-port #2, meal-rules-and-feasts #1, food-tuning #74, seasoning #34, food/seasoning #24 |
| G2 | Creative Delight mechanics | placeable-food #6, #7, incubation-nests #1 (+ SQ-NE-17), seasoning #33, drinks #22, #23, fungi-delight-port #1, hearth-and-harvest #15, #16, #17, misc-gameplay #6, mod-integration #44, crops #61, crops #62, food-tuning #54 |
| G3 | Creative Brewing and Raspberry Pie | brewin-port #2, vinery-port #1, #2, #3 (+ SQ-VB-12), #4, #5, raspberry-pie-publish #55, #56 |
| G4 | Creative Engineering, Common, Compat, Equipment | electrified-blocks #12, #13, #14, #15, item-physics #20, #25, blockrunner #34, camera-bags #6, mod-integration #160, gear-tuning #3, crops #63, #64, watering-and-soil #2, mod-updates #5, creative-compat-publish #34, performance-and-server #19, #43, decor-and-framed-blocks #7 |
| G5 | Worldgen | meta-structures #3 (structures/metas #12), biomes #24, earth-fill #2, wild-crops #14, #17 |
| G6 | Test tooling and stale test texts | generators-and-tests #54, #57, #58, #59, #60, #61, #62, #63, #64; test texts named by the rulings in section 1 |

## 3. Running record

Newest last. Each group adds one entry: what was built, jar versions installed, check_all result, commit.
