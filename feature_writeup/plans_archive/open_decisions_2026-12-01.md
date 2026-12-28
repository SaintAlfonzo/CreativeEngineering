<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Open owner decisions in the combined plans (2026-12-01)

> **Status 2026-12-01: closed, merged into [plan_1.3.1.md](plan_1.3.1.md).** Content and open rows moved there (owner request, chat 2026-12-01); this file is kept for history.

Collected from the 26 plans closed by the 2026-12-01 consolidation ([plan_consolidation_2026-12-01.csv](plan_consolidation_2026-12-01.csv)) and from
[plan_wave1_update.md](old_plans_need_execute/plan_wave1_update.md). Only decisions still waiting on the owner are listed; rulings already given are in the plans. Source
for each item is the plan that raised it; items marked "check" were read from plan text and not verified against the rows.
Answer an item by recording it as a ruling in the combined plan named in the heading and logging the row.

## Raspberry Pie ([plan_combined_rp.md](old_plans_need_execute/plan_combined_rp.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| RP-1 | Which mob gives the Harmony effect (applies Emptiness, mobs flee) | `food-tuning #58` | plan_rp_standalone | Shortlist: Allay, Potoo, Mimic Octopus, Bunfungus, Moobloom. Nothing is built until one is picked |
| RP-2 | Diet Log recipe: should it take any edible item standalone (PR-RP-12)? | none (section 10 text, check) | plan_rp_standalone | Open from the publish fixes; needs a row if kept |
| RP-3 | PR-RP-13: resend of the drink id | none (check) | plan_rp_standalone | Open from the publish fixes |
| RP-4 | Hand-made Food Dictionary sort by JEI food family order | `food-tuning #15` | plan_diet_books | Sequencing, low priority: starts only after the JEI food family order work |
| RP-5 | Raspberry Pie diet book screens (single page, scale, buff slots) | `tooling/scratch-1115-follow-ups #24` | plan_post_scratch_1115 | Overlaps plan_diet_books; decide whether one RP UI list replaces both |

## Creative Common ([plan_combined_common.md](old_plans_need_execute/plan_combined_common.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| CM-1 | Build the persistent JEI tooltip and color cache (P5) after measuring P4 | `performance-and-server #13`, `#12` | plan_load_tick_perf (R14) | Build, or stop at the cheap fixes if the P4 numbers are enough |
| CM-2 | Perf builds of Common, Compat and Raspberry Pie are held in `jar_archive/perf_hold/` (R12) but pack 1.3.0 step B2 wants `jarstamp.py pending` empty | none | plan_load_tick_perf vs plan_1.3.0 | Release the perf builds with 1.3.1, or keep them held and note them in B2 |
| CM-3 | Loading tips: verdicts on the drafted tips and notes R1 to R7 | `ui/loadingtips #3` | plan_creative_tips | Nothing is written to tip files until the owner reviews; the chat announcer (`ui/loadingtips #2`) waits on the tip files |
| CM-4 | Perf B7, render distance 32: ruling R9 says no code (vanilla default is already 12) | `performance-and-server #27` (not in the open table, check) | plan_batch_faults_perf_1129 | Close as a no-op, or edit the dev options only |

## Creative Compat ([plan_combined_compat.md](old_plans_need_execute/plan_combined_compat.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| CP-1 | Ancient corpse loot tables | `corpses #3` | plan_corpses | Placeholder loot ships until the loot overhaul (`loot/tables #1`) rules |
| CP-2 | Portal lighting and Flint and Terrasteel portal crash on AMD | `gameplay/tnt-and-portal #38`, `tooling/scratch-1115-follow-ups #2` | plan_post_scratch_1115 | Pinned on a driver or upstream cause; keep pinned or drop |
| CP-3 | Fleet-Footed view shift and the carry-over (see wave 1 update) | `creative-compat-publish #35` | plan_wave1_update | Check |

## Bug fixes ([plan_combined_bugfixes.md](old_plans_need_execute/plan_combined_bugfixes.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| BF1 | SQ-VDF-04: batch fault or product (stale dump or dropped recipe)? | `generators-and-tests #49` | scratch run r1201 | Agent default: diagnose in plan_wave1_update.md F3 |
| BF2 | CQ-PS15B-01 `wthit_snow_3` shot shows stone under the crosshair | owner look | scratch run r1201 | Owner look at the shot |
| BF3 | Timing of the r1118 rerun (R7), now partly replaced by the r1201 reruns | `generators-and-tests #23`, `#24` | plan_rowfix_r1118 | Drop R7 or run it |
| BF4 | Never-run pass (P2.5) of the process overhaul | `tooling/process #5` | plan_process_overhaul | Owner schedules; about 60% of rows never run |
| BF5 | The 91 failed compat recipes for absent mods | `performance-and-server #1` | plan_bugfix_r1118 | Deliberately a later cleanup; owner sets the priority |
| BF6 | Heap spill into the warped forest: needs a client look | `tooling/scratch-1115-follow-ups #16` | plan_post_scratch_1115 | Owner look in game |
| BF7 | SQ-SPF-51 maps to `recipes/engineering #10` (the wooden-buckets row); likely the wrong row | `recipes/engineering #10` | scratch run r1201 | Check the mapping and fix the TODO row cited in the run doc |

## Other jars ([plan_combined_other_jars.md](old_plans_need_execute/plan_combined_other_jars.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| OJ1 | Blubber drop count (3 to 6), pizza slice values, powder palette judgment, Sweet Berry Pie question | food rows (check) | plan_food_batch_1119 | Unruled; each needs a number or a yes or no |
| OJ2 | Whale oil cauldron route needs a mechanic that does not exist (helper or Java) | `dairy-fats-and-batter #2` | plan_food_batch_1119 | Build a cauldron-recipe helper or drop the route |
| OJ3 | Pizza textures | `baking/baked-goods #20` | plan_food_batch_1119 | Needs owner art (texture rule) |
| OJ4 | Dessert cookware, five new muffin textures, batter uses (R16), review of other mods' non-food plates | `baking/baked-goods #36`, `#2`, `dishes/ingredients #7`, `placeable-food #1` | plan_unblocked_batch_1121 | Owner art, direction or removal review |
| OJ5 | Adzuki replant on Rich or Fertile Soil: mixin or keep as is; peanut soil and mini cantaloupe sand | `farming/crops #56` | plan_crop_yields_wave2 (Q4) | Pick one |
| OJ6 | Hanging pots place as wall lanterns: remove | `blocks/flower-pots #10` | plan_small_fixes_1116 | Row detail not in the plan; confirm |
| OJ7 | Creative Brewing publish: owner sign-off on the license rows, the unpublished dependency chain, hand-placed donor jars, version-blind mixins, the mod-id clash, pushing the GPL source | `creativebrewing/publish #3` | plan_cb_publish | Check against later runs before asking |
| OJ8 | Per-flavor smoothie sprites | `sweets #10` | plan_smoothies | Needs owner palettes |
| OJ9 | Sugar foods and popcorn variants for the flavor leftovers | `food/seasoning #3` | plan_food_batch_1119 | Ruled in R28 and R31, not built |
| OJ10 | Stale text: plan_hearth_crow_swap says "not installed" though the crow fix is Complete | none | plan_hearth_crow_swap | Confirm and close |
| OJ11 | Gingerbread furnace and smoker recipes, water plants in Botany Pots, gating vanilla fungus | none (check) | plan_owner_rows_1120 | Still open from G-lane text; need rows if kept |

## From the 2026-12-01 scratch run (plan_wave1_update.md section 3b)

Rulings U3 to U12 cover the run's questions. Still unasked: SQ-VDF-04 (BF1), the `wthit_snow_3` shot (BF2).
