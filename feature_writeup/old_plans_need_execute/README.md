<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Old plans that still need execution

Moved here unedited on 2026-12-01 (process slim-down session 3, [prompt](../todo/prompt_process_slimdown.md), report
[slimdown_report_3.md](../todo/slimdown_report_3.md)). A plan is here when it is not closed: closed means built, run
through a test round and a retest, and most of its rows Complete, Deployed or Abandoned. Borderline plans came here by
default. Links inside these plans were not fixed and may point one level off. Their open rows stay in
[todo.csv](../todo/todo.csv); a row's `plan` field names the plan it follows (`python3 tools/todo.py find --plan NAME --open`).
Placement data and content hashes: [slimdown_plans.csv](../todo/slimdown_plans.csv).

Columns: open rows = rows of the plan (by `plan` field, now or before the 2026-12-01 consolidation) not closed; last log
= newest date in those rows' logs; rows citing it = rows whose `plan` field names the file now.

| Plan | Open rows | Last row-log date | Rows citing it |
|---|---|---|---|
| [plan_batch_faults_perf_1129.md](plan_batch_faults_perf_1129.md) | 21 | 2026-12-01 | `performance-and-server #22`, `performance-and-server #27` |
| [plan_blockrunner_audit.md](plan_blockrunner_audit.md) | 0 | 2026-11-28 | - |
| [plan_breeding_audit.md](plan_breeding_audit.md) | 0 | 2026-11-28 | - |
| [plan_bugfix_1114.md](plan_bugfix_1114.md) | 4 | 2026-12-01 | `creativecommon/publish #4`, `creativecommon/publish #5`, `creativedelight/members #56`, `dishes/ingredients #43`, `largecontent/mod-additions #81` |
| [plan_bugfix_1117.md](plan_bugfix_1117.md) | 7 | 2026-12-01 | 9 rows (`todo.py find --plan plan_bugfix_1117.md`) |
| [plan_bugfix_r1118.md](plan_bugfix_r1118.md) | 7 | 2026-11-28 | - |
| [plan_cb_publish.md](plan_cb_publish.md) | 4 | 2026-11-28 | `creativebrewing/publish #9` |
| [plan_cd_namespace.md](plan_cd_namespace.md) | 8 | 2026-11-28 | - |
| [plan_combined_other_jars.md](plan_combined_other_jars.md) | 145 | 2026-12-01 | 145 rows (`todo.py find --plan plan_combined_other_jars.md`) |
| [plan_corpses.md](plan_corpses.md) | 8 | 2026-11-30 | `corpses #9` |
| [plan_creative_delight.md](plan_creative_delight.md) | 7 | 2026-11-28 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_creative_flesh.md](plan_creative_flesh.md) | 0 | 2026-12-01 | - (merged into [plan_flesh_2.md](../plan_flesh_2.md)) |
| [plan_creative_oxidation.md](plan_creative_oxidation.md) | 7 | 2026-12-01 | 7 rows (`todo.py find --plan plan_creative_oxidation.md`) |
| [plan_creative_tips.md](plan_creative_tips.md) | 5 | 2026-11-28 | - |
| [plan_crop_yields_wave2.md](plan_crop_yields_wave2.md) | 8 | 2026-11-28 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_diet_books.md](plan_diet_books.md) | 13 | 2026-11-28 | - (merged into [plan_raspberry_pie.md](../plan_raspberry_pie.md)) |
| [plan_diet_books_r2.md](plan_diet_books_r2.md) | 12 | 2026-11-20 | - (merged into [plan_raspberry_pie.md](../plan_raspberry_pie.md)) |
| [plan_easy_fixes_1122.md](plan_easy_fixes_1122.md) | 11 | 2026-11-28 | 11 rows (`todo.py find --plan plan_easy_fixes_1122.md`) |
| [plan_exec_1117.md](plan_exec_1117.md) | 0 | 2026-11-24 | - |
| [plan_farming_cooking_batch.md](plan_farming_cooking_batch.md) | 1 | 2026-11-28 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_flesh_recipes.md](plan_flesh_recipes.md) | 0 | 2026-11-28 | - |
| [plan_flesh_that_hates.md](plan_flesh_that_hates.md) | 0 | 2026-12-01 | - (merged into [plan_flesh_2.md](../plan_flesh_2.md)) |
| [plan_food_batch_1119.md](plan_food_batch_1119.md) | 22 | 2026-11-29 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_food_cooking_batch.md](plan_food_cooking_batch.md) | 1 | 2026-11-28 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_food_diversity_1121.md](plan_food_diversity_1121.md) | 4 | 2026-11-28 | - (merged into [plan_raspberry_pie.md](../plan_raspberry_pie.md)) |
| [plan_hearth_crow_salt.md](plan_hearth_crow_salt.md) | 0 | 2026-11-28 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_hearth_crow_swap.md](plan_hearth_crow_swap.md) | 10 | 2026-11-28 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_jei_tab_tweaks.md](plan_jei_tab_tweaks.md) | 0 | - | - |
| [plan_load_tick_perf.md](plan_load_tick_perf.md) | 10 | 2026-11-29 | - |
| [plan_loading_tips_screens.md](plan_loading_tips_screens.md) | 5 | 2026-11-28 | - |
| [plan_meals_rolls_bbq.md](plan_meals_rolls_bbq.md) | 8 | 2026-11-29 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_misc_1117.md](plan_misc_1117.md) | 1 | 2026-11-28 | `ingredients #44` |
| [plan_owner_ids.md](plan_owner_ids.md) | 8 | 2026-11-28 | - |
| [plan_owner_notes_1119.md](plan_owner_notes_1119.md) | 6 | 2026-11-20 | `food-tuning #17`, `food-tuning #18`, `food-tuning #19`, `gameplay/blockrunner #15`, `gameplay/blockrunner #16`, `gameplay/blockrunner #17` |
| [plan_owner_rows_1120.md](plan_owner_rows_1120.md) | 24 | 2026-11-29 | `creativebrewing/publish #25`, `engineering/sawmill-and-components #6`, `fruit #4`, `mobs/tweaks #4`, `pack/release #8`, `tooling/dictionaries #2` |
| [plan_portal_changes.md](plan_portal_changes.md) | 0 | 2026-11-16 | - |
| [plan_portal_gun.md](plan_portal_gun.md) | 0 | 2026-11-28 | - |
| [plan_post_scratch_1115.md](plan_post_scratch_1115.md) | 16 | 2026-12-01 | 9 rows (`todo.py find --plan plan_post_scratch_1115.md`) |
| [plan_post_scratch_1115b.md](plan_post_scratch_1115b.md) | 13 | 2026-11-30 | 16 rows (`todo.py find --plan plan_post_scratch_1115b.md`) |
| [plan_power_grid.md](plan_power_grid.md) | 0 | 2026-11-28 | - |
| [plan_prescratch_fixes.md](plan_prescratch_fixes.md) | 0 | - | - |
| [plan_process_overhaul.md](plan_process_overhaul.md) | 5 | 2026-11-28 | - |
| [plan_ready_now_1123.md](plan_ready_now_1123.md) | 4 | 2026-11-25 | `creative-common-publish #16`, `kitchen #41`, `storage-and-item-loss #17`, `tooling/design-rules #4` |
| [plan_remainder_buffer_old.md](plan_remainder_buffer_old.md) | 7 | 2026-11-28 | - |
| [plan_rp_2_0.md](plan_rp_2_0.md) | 3 | - | - (merged into [plan_raspberry_pie.md](../plan_raspberry_pie.md)) |
| [plan_rp_standalone.md](plan_rp_standalone.md) | 18 | 2026-11-28 | - (merged into [plan_raspberry_pie.md](../plan_raspberry_pie.md)) |
| [plan_rules_fixes.md](plan_rules_fixes.md) | 18 | 2026-11-24 | 12 rows (`todo.py find --plan plan_rules_fixes.md`) |
| [plan_rules_fixes_followup.md](plan_rules_fixes_followup.md) | 0 | 2026-11-17 | - |
| [plan_rustic_fold_in.md](plan_rustic_fold_in.md) | 0 | 2026-11-28 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_scratch_bugfix_1103.md](plan_scratch_bugfix_1103.md) | 0 | 2026-12-01 | - |
| [plan_scratch_findings_1121.md](plan_scratch_findings_1121.md) | 9 | 2026-11-28 | 9 rows (`todo.py find --plan plan_scratch_findings_1121.md`) |
| [plan_scratch_fixes_1123.md](plan_scratch_fixes_1123.md) | 10 | 2026-11-28 | 12 rows (`todo.py find --plan plan_scratch_fixes_1123.md`) |
| [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md) | 26 | 2026-12-01 | `placeable-food #4` |
| [plan_scratch_testing_expansion.md](plan_scratch_testing_expansion.md) | 0 | 2026-11-28 | - |
| [plan_shocked_electrified.md](plan_shocked_electrified.md) | 10 | - | 10 rows (`todo.py find --plan plan_shocked_electrified.md`) |
| [plan_small_fixes_1116.md](plan_small_fixes_1116.md) | 20 | 2026-11-28 | `blocks/flower-pots #14`, `dishes/ingredients #38`, `gear/tuning #15`, `largecontent/mod-additions #89` |
| [plan_smoothies.md](plan_smoothies.md) | 3 | 2026-11-23 | - (merged into [plan_food_farming.md](../plan_food_farming.md)) |
| [plan_structure_catalogue.md](plan_structure_catalogue.md) | 1 | 2026-11-28 | - |
| [plan_texture_tools_gui.md](plan_texture_tools_gui.md) | 1 | 2026-11-22 | - |
| [plan_unblocked_batch_1121.md](plan_unblocked_batch_1121.md) | 21 | 2026-12-01 | - |
| [plan_visceral_heap.md](plan_visceral_heap.md) | 0 | - | - |
| [plan_wave1_rebuild.md](plan_wave1_rebuild.md) | 7 | 2026-12-01 | 7 rows (`todo.py find --plan plan_wave1_rebuild.md`) |
| [plan_wave2_publish.md](plan_wave2_publish.md) | 3 | 2026-11-29 | - (merged into [plan_raspberry_pie.md](../plan_raspberry_pie.md)) |
| [plan_wood_bucket_batch_1121.md](plan_wood_bucket_batch_1121.md) | 13 | 2026-12-01 | 13 rows (`todo.py find --plan plan_wood_bucket_batch_1121.md`) |
| [plan_worldgen_edit.md](plan_worldgen_edit.md) | 0 | 2026-11-28 | - |
| [plan_yuushya_backport.md](plan_yuushya_backport.md) | 2 | 2026-11-28 | `mod-integration #29`, `mod-integration #36` |
