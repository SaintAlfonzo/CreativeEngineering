<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 unattended run: open decisions

**Type:** decisions doc for [plan_1.4.0_run.md](plan_1.4.0_run.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`. An answered item becomes a ruling in the plan and leaves this file. When it is
empty it stays, with a note saying so, for reuse by testing and fixes.

## Marks due before 1.4.0 is complete (not part of the run, U2)

| Id | Row | What to mark |
|---|---|---|
| RN-D1 | `performance-and-server #29` | [Block cut list](audits/2026-12-24/block_states.csv) |
| RN-D2 | `food-tuning #81` | [Seafood and sushi effects draft](todo/food_drafts/seafood_effects.csv) |
| RN-D3 | `decor-and-framed-blocks #10` | Large boiler review and design |
| RN-D4 | `mod-integration #9` | Courier Spawn Point final recipe (the temporary one stays until then) |

Answer:

## Found during the run

| Id | Row | Question | Evidence | What was done meanwhile |
|---|---|---|---|---|
| RN-D5 | `publish-readiness #5` | Was Creative Common 1.1.0 ever uploaded to CurseForge? | [release_ledger.csv](release_ledger.csv) says unknown; the 1.3.0 changelog starts from there | nothing changed |
| RN-D6 | `publish-readiness #5` | Who made the two Exposure Extras camera bag textures, `camera_bag_dyable` and `camera_bag_outline_leather`? | no recorded source ([texture_sources.md](texture_sources.md)) | the README of the Exposure backport says their source is not recorded, instead of "not AI-generated" |
| RN-D7 | `creativecommon/publish #3` | May the row be closed? | Its Create: Gravity code was replaced by Creative Atmosphere's own gravity ([creative_engineering.md](creative_engineering.md) 7.4) | left in Testing |
| RN-D8 | `decor-and-framed-blocks #9` | Is it right that the metal block -> 4 boilers stonecutting is gone too, for the 7 metals with a hull? | U5 names only block -> large boiler for removal, but also calls 4 ingots -> 2 hulls the one recipe ([train_hulls.md](train_hulls.md) section 2) | both block recipes removed; restoring the 7 is one line in the script |
| RN-D9 | `jei/jei-coverage #32` | Should the Dioxide potion itself (bottle, splash, lingering, bucket, arrow) leave JEI as well? | Nothing in the pack makes it since its brew was removed; the effect page of Dioxide still names it as a source ([hostile_delight.md](hostile_delight.md) 2.3) | only the two JEI brews left over (splash, lingering) are hidden |
| RN-D10 | `raspberry-pie-publish #50` | Are the small type names on the narrow Liquid Diet Log acceptable? | Long names (Milk drinks, Mixed drinks, Warm drinks, Smoothies) shrink to fit two columns: [narrow](../test_captures/judgement/qrun_k2_res/CQ-RPI-132_narrow_overview.png), [wide](../test_captures/judgement/qrun_k2_res/CQ-RPI-132_wide_overview.png). One column would be readable but longer than the page | nothing changed |
| RN-D11 | `pack/release #5` | Take over the generator results that change game data? | [generator_lists.csv](audits/2027-01-01/generator_lists.csv): 15 lists differ from the dumps of 2027-01-01, each with its effect and a recommendation (8 to take over, two of them with a Creative Delight rebuild; 3 would undo hand work or go wrong; 4 change nothing) | reports refreshed, game data unchanged |

Answer:
