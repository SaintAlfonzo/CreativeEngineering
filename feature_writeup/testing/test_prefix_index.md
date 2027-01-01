# Test and id prefix index

The single list of every id prefix in the repo docs: who owns it, what kind of id it is, and which prefixes were renamed.
Built 2026-11-16 from a scan of `feature_writeup/` (defining lines `**PREFIX-NN**` and table rows `| PREFIX-NN |`), the
README "Test prefix" column and the scratch queue's row ids. Rules: [design_rules.md](../design_rules.md) DR-W3, DR-W3b.
Plan: [plan_rules_fixes.md](../old_plans_need_execute/plan_rules_fixes.md) section 2.

## 0. Making a new test or a new prefix

1. Look the feature up in section 3. If it has a prefix, use it: writeup tests `PREFIX-NN`, server queue rows
   `SQ-PREFIX-NN`, client queue rows `CQ-PREFIX-NN`. Continue the numbering from the highest id in the owner doc.
2. A new feature gets a new prefix: 3 or more capital letters (digits allowed after the first letter), not in this
   file, and with no hits from `grep -rn "PREFIX-[0-9]" feature_writeup`. Add its row to section 3 **before** writing a test that uses it, then
   add the same prefix to the feature's README row.
3. One prefix, one owner doc. Other docs (plans, briefs, the queue, run docs) may quote an owner's ids but never define
   new ones under it. A plan that drafts tests for a writeup uses the writeup's prefix and the tests move into the
   writeup when it is built.
4. Never reuse a retired prefix (section 2) for another feature.
5. `python3 tools/test_prefix_lint.py` must pass after the edit (DR-W3b).

## 1. Prefix types

| Type | Form | Owner | Scope | Notes |
|---|---|---|---|---|
| Writeup test | `PREFIX-NN` (`EN-07`) | the writeup in section 3 | global, indexed here | defined as checkbox lines in the owner's Tests section |
| Server queue row | `SQ-PREFIX-NN` | `scratch_queue.md` (removed 2026-12-01) | global, indexed here | PREFIX is the feature's writeup prefix where one exists |
| Client queue row | `CQ-PREFIX-NN` | `scratch_queue.md` (removed 2026-12-01) | global, indexed here | as above |
| Structure test series | `ST-NN`, `LO-NN` in `testing/structures/` | [structure_tuning.md](../structure_tuning.md), [locate.md](../locate.md) | global | the phase files and `.scratch.md` mirrors quote, do not own |
| Design rule | `DR-L`, `DR-W`, `DR-C`, `DR-P`, `DR-A` + number | [design_rules.md](../design_rules.md) | global | new rule letters (`DR-W3b`) slot in without renumbering |
| Rule violation | `V-NN` | [design_rules.md](../design_rules.md) section 9 | global | fix plans quote them |
| Rule gap | `GNN` (no hyphen: `G13`) | [design_rules.md](../design_rules.md) section 7 | global | |
| TODO row | `family/sub #N` | [todo/TODO.md](../todo/todo.csv) | global | not a test id |
| Decision, bug, phase, step in one doc | `D1`, `B1`, `P1`, `E1`, `R1` (no hyphen) | the doc that writes it | doc-local | always cite with the doc name ("plan_rules_fixes D7"); never indexed |
| Release check | `R4-NN` and similar in `plan_1.x.md` | the release plan | doc-local | |
| Run result | none: run docs quote queue ids | `testing/scratch_run_<date>.md` | | |

## 2. Renamed prefixes (collisions found 2026-11-16)

Each pair below defined tests under one prefix in two docs. The older doc (first git commit) keeps the prefix; the
newer gets a new one. `tools/test_prefix_rename.py` (plan section 2) applied these on 2026-11-17 (writeups,
plans, TODO rows, README, briefs, skills, queue rows; run docs keep the old id with "(now X)" at the first quote).
The rows files keep their names (`EN.qb` holds `SQ-EDL-` rows). Queue rows are renamed by section heading, because the same queue prefix covers two features.

| Old | Doc (first commit) | New | Kept by | Queue rows renamed |
|---|---|---|---|---|
| `EN-` | [ends_delight.md](../ends_delight.md) (2026-10-25) | `EDL-` | [engineering.md](../engineering.md) (2026-10-18) | `SQ-EN-01` to `-08` in "End's and Ender's Delight, 2026-10-25" and the results in "2026-10-26 run" to `SQ-EDL-` |
| `EN-` | [briefs/potions_enchanting.md](../briefs/potions_enchanting.md) | `ENC-` | engineering.md | `SQ-EN-01`, `-02` in "Bug batch, 2026-11-01" to `SQ-ENC-` |
| `LT-` | [loading_tips.md](../loading_tips.md) (2026-11-07), [loading_tips_audit.md](../loading_tips_audit.md), [plan_loading_tips_screens.md](../old_plans_need_execute/plan_loading_tips_screens.md) | `LTP-` | [loot.md](../loot.md) (2026-09-27) | `CQ-LT-` to `CQ-LTP-` |
| `PB-` | [perf_suite.md](../perf_suite.md) (2026-10-28) | `PFS-` | [potion_buckets.md](../potion_buckets.md) (2026-10-18) | `SQ-PB-` to `SQ-PFS-` (all rows are the perf suite) |
| `BP-` | [botany_pots.md](../botany_pots.md) (2026-11-08) | `BOT-` | [backpack_skins.md](../backpack_skins.md) (2026-10-23) | none: its queue rows already use `SQ-BOT-` |
| `RP-` | [perf_rpack.md](../perf_rpack.md) (2026-10-31) | `RPB-` | [recipe_progression.md](../recipe_progression.md) (2026-10-18) | `CQ-RP-01` to `-03` in "Resource pack bench, 2026-10-29" to `CQ-RPB-` |
| `RP-` | [raspberry_pie.md](../raspberry_pie.md) (2026-11-11, README cell) | `RPI-` | recipe_progression.md | `SQ-RP-`, and `CQ-RP-` in the two Raspberry Pie sections, to `SQ-RPI-`, `CQ-RPI-` |
| `CN-` | [corn_delight.md](../corn_delight.md) (2026-10-25, README cell) | `CORN-` | [cans.md](../cans.md) (2026-10-18) | `SQ-CN-`, `CQ-CN-` (all Corn Delight) to `SQ-CORN-`, `CQ-CORN-` |
| `IP-` | [immersive_portals.md](../immersive_portals.md) (2026-11-07, README cell) | `PRT-` | [item_physics.md](../item_physics.md) (2026-10-18) | `SQ-IP-01` to `-05`, `CQ-IP-` in "SQ-IP Immersive Portals changes" to `SQ-PRT-`, `CQ-PRT-`; `SQ-IP-15`, `-16` stay |
| `TS-` | [trade_sync.md](../trade_sync.md) (2026-11-06) | `TSY-` | [trashslot.md](../trashslot.md) (2026-10-02) | none: already `SQ-TSY-`, `CQ-TSY-` |
| `PWG-` | [energy_advanced.md](../energy_advanced.md) README cell | none | [power_grid.md](../power_grid.md) | none: energy_advanced.md has no tests of its own; its README cell becomes "tests in power_grid.md" |
| `NP-`, `RA-` | [creative_magic.md](../creative_magic.md) README cell | none | [nether_portal.md](../nether_portal.md), [recipes_magic.md](../recipes_magic.md) | none: README cell becomes a reference |
| `SQ-MB-`, `CQ-MB-` (queue codes only) | [mooblooms.md](../mooblooms.md) (2026-10-10; `MB-` writeup tests) | `SQ-MBX-`, `CQ-MBX-` | [mooblooms.md](../mooblooms.md) | monster box rows `SQ-MB-01` to `-07`, `CQ-MB-08` (`MB.qb`, mob_block_tweaks.md; `SQ-MBX-` because `SQ-MT-01` to `-03` exist) |
| `SQ-MB-` (Mulberry run) | mooblooms.md | `SQ-RW-` | mooblooms.md | `SQ-MB-00` to `-04` (2026-10-22 run, `SALT.qb`, recipes_wood.md) become `SQ-RW-00` to `-04` |
| `SQ-CNS-`, `CQ-CNS-` (Common wave 9) | [comfort_nourishment.md](../comfort_nourishment.md) (2026-10-26) | `SQ-CSN-`, `CQ-CSN-` | comfort_nourishment.md | `SQ-CNS-01` to `-05`, `CQ-CNS-01` in `CNS.qb` (creative_split.md 7.14); the three Comfort rows `SQ-CNS-01` to `-03` stay (`RD.qb`, `FO.qb`) |

Run docs that quote an old id in a past result keep it and get "(now X)" once, at the first quote.

## 3. Writeup test prefixes

The queue column counts rows in `scratch_queue.md` (removed 2026-12-01) per queue prefix. "Seed or reference docs" quote or drafted the
ids (briefs, plans); they do not own them. Rows marked "not in the README index yet" get a README cell in the
same pass as the renames.

| Prefix | Owner doc | Queue prefixes (rows) | Seed or reference docs | Note |
|---|---|---|---|---|
| `ABD-` | [abnormals_delight.md](../abnormals_delight.md) | CQ-ABD (1), SQ-ABD (5) |  |  |
| `AE-` | [armor_effects.md](../armor_effects.md) |  | briefs/potions_effects.md |  |
| `AFK-` | [creative_compat.md](../creative_compat.md) | CQ-AFK (1), SQ-AFK (4) | briefs/misc_2026-12-17.md | new 2026-12-17, the AFK test (`misc-gameplay #11`); tests moved into the writeup 2026-12-17 |
| `AL-` | [alcohol.md](../alcohol.md) |  | briefs/alcohol_brewinport.md |  |
| `AR-` | [archery.md](../archery.md) |  |  |  |
| `ATM-` | [creative_atmosphere.md](../creative_atmosphere.md) | SQ-ATM (2) |  | the old-save check of the merge (batches r1216e) |
| `AV-` | [advancements.md](../advancements.md) | CQ-AV (2), SQ-AV (1) |  |  |
| `BBQ-` | [barbeques_delight.md](../barbeques_delight.md) | SQ-BBQ (8) | plan_meals_rolls_bbq.md |  |
| `BM-` | [baby_mobs.md](../baby_mobs.md) | CQ-BM (7), SQ-BM (2) |  |  |
| `BN-` | [bee_nests.md](../bee_nests.md) |  |  |  |
| `BOT-` | [botany_pots.md](../botany_pots.md) | SQ-BOT (4) |  | new 2026-11-16, was BP- (collided with backpack_skins.md); matches SQ-BOT |
| `BP-` | [backpack_skins.md](../backpack_skins.md) |  |  |  |
| `BR-` | [blockrunner.md](../blockrunner.md) |  | briefs/gameplay_blockrunner.md |  |
| `CA-` | [plan_creative_atmosphere.md](../plan_creative_atmosphere.md) |  |  | atmosphere plan rulings (not tests) |
| `CAL-` | [creative_calendar.md](../creative_calendar.md) | CQ-CAL (1), SQ-CAL (7) |  |  |
| `CB-` | [camera_bags.md](../camera_bags.md) |  |  |  |
| `CBR-` | [creative_brewing.md](../creative_brewing.md) |  |  |  |
| `CC-` | [client_capture.md](../client_capture.md) | CQ-CC (6), SQ-CC (16) |  |  |
| `CDM-` | [creative_delight.md](../creative_delight.md) | SQ-CDM (6) |  | not in the README index yet |
| `CDQ-` | [creative_delight.md](../creative_delight.md) | SQ-CDQ (9) |  |  |
| `CDT-` | [creative_delight.md](../creative_delight.md) | SQ-CDT (17) |  |  |
| `CDV-` | [creative_devtools.md](../creative_devtools.md) | SQ-CDV (4) |  |  |
| `CIC-` | [cozy_cats.md](../cozy_cats.md) |  |  |  |
| `CL-` | [changelog.md](../changelog.md) | CQ-CL (1), SQ-CL (1) |  |  |
| `CM-` | [composting.md](../composting.md) | SQ-CM (24) |  |  |
| `CMP-` | [creative_compat.md](../creative_compat.md) | SQ-CMP (8) |  |  |
| `CN-` | [cans.md](../cans.md) |  |  |  |
| `CNS-` | [comfort_nourishment.md](../comfort_nourishment.md) | SQ-CNS (3) |  | the Common namespace wave 9 rows that used `SQ-CNS-` are `SQ-CSN-` (section 2) |
| `CORN-` | [corn_delight.md](../corn_delight.md) | CQ-CORN (1), SQ-CORN (9) |  | new 2026-11-16, was CN- (README only; cans.md owns CN-); queue SQ-CN and CQ-CN become SQ-CORN, CQ-CORN |
| `CP-` | [can_parity.md](../can_parity.md) | SQ-CP (1) |  |  |
| `CPT-` | [creative_paths.md](../creative_paths.md) | CQ-CPT (2), SQ-CPT (4) | design_via_romana_addon.md, design_desire_paths.md, briefs/misc_2026-12-17.md | new 2026-12-17, Creative Paths; tests moved into the writeup 2026-12-17 (CPT-04 waits for `mod-integration #213`) |
| `CR-` | [crops.md](../crops.md) |  | briefs/farming_crops.md, briefs/farming_wild-crops.md |  |
| `CRN-` | [archive/carnivore.md](../archive/carnivore.md) |  |  |  |
| `CS-` | [curios_slots.md](../curios_slots.md) | CQ-CS (1), SQ-CS (8) |  |  |
| `CSIX-` | [create_6.md](../create_6.md) |  |  | new 2026-12-16, drafted tests |
| `CSW-` | [cold_sweat.md](../cold_sweat.md) |  | plan_cold_sweat.md | tests CSW-01 to CSW-70 and headless `CSW-H` ids (history of cold_sweat.md); the temperature code (Creative Atmosphere) is described in [creative_atmosphere.md](../creative_atmosphere.md) |
| `CT-` | [plan_creative_tips.md](../old_plans_need_execute/plan_creative_tips.md) |  |  | not in the README index yet |
| `CUD-` | [cuisine_delight.md](../cuisine_delight.md) |  |  | new 2026-12-16, drafted tests |
| `CWG-` | [creative_worldgen.md](../creative_worldgen.md) | CQ-CWG (1), SQ-CWG (10) |  |  |
| `DA-` | [ocean_delight.md](../ocean_delight.md) |  | briefs/farming_crops.md |  |
| `DC-` | [plan_1.3.1.md](../plan_1.3.1.md) |  |  | doc-local ruling id (owner, 2026-12-05), not a test |
| `DDP-` | [display_delight.md](../display_delight.md) | CQ-DDP (2), SQ-DDP (7) |  |  |
| `DF-` | [delightful.md](../delightful.md) | CQ-DF (1), SQ-DF (7) |  | not in the README index yet |
| `DP-` | [deploy.md](../deploy.md) |  | briefs/alcohol_vineryport.md, plan_1.0.3.md |  |
| `DR-` | [design_rules.md](../design_rules.md) | SQ-DR (1) |  |  |
| `DY-` | [dyeing.md](../dyeing.md) |  |  |  |
| `EDL-` | [ends_delight.md](../ends_delight.md) | SQ-EDL (10) |  | new 2026-11-16, was EN- (collided with engineering.md) |
| `EF-` | [effects.md](../effects.md) | SQ-EF (12) |  |  |
| `ELB-` | [electrified_blocks.md](../electrified_blocks.md) |  |  |  |
| `EN-` | [engineering.md](../engineering.md) |  |  | Ends Delight rows SQ-EN-01 to -08 (and the 2026-10-26 run results) become SQ-EDL |
| `ENC-` | [briefs/potions_enchanting.md](../briefs/potions_enchanting.md) | SQ-ENC (2) |  | new 2026-11-16, was EN-; queue SQ-EN-01, -02 in the 2026-11-01 bug batch become SQ-ENC |
| `ENM-` | [ends_delight.md](../ends_delight.md) | SQ-ENM (7) |  | not in the README index yet |
| `EP-` | [enchant_power.md](../enchant_power.md) |  |  |  |
| `EX-` | [exposure.md](../exposure.md) |  |  |  |
| `EXD-` | [extra_delight.md](../extra_delight.md) |  |  |  |
| `FBB-` | [frostbitten_backport.md](../frostbitten_backport.md) |  |  | new 2026-12-06, Frostbitten Backport (26.4 backports, plan_cold_sweat.md 2.8); FBB-39 to FBB-41 added 2026-12-13 (ice cave layout, ice crystals, broken thin ice) |
| `FDI-` | [food_dictionary.md](../food_dictionary.md) | SQ-FDI (7) |  | not in the README index yet |
| `FF-` | [food_families.md](../food_families.md) | CQ-FF (1), SQ-FF (3) |  |  |
| `FFH-` | [food_families.md](../food_families.md) | SQ-FFH (3) |  | not in the README index yet |
| `FGD-` | [fungi_delight.md](../fungi_delight.md) | SQ-FGD (26) |  |  |
| `FL-` | [flowers.md](../flowers.md) |  |  |  |
| `FO-` | [food.md](../food.md) | CQ-FO (2), SQ-FO (5) |  |  |
| `FP-` | [feature_porting.md](../feature_porting.md) |  |  |  |
| `FR-` | [fruits_delight.md](../fruits_delight.md) | CQ-FR (1), SQ-FR (5) |  |  |
| `FTH-` | [flesh_that_hates.md](../flesh_that_hates.md) |  | creative_flesh.md | Creative Flesh (the mod that builds the Flesh That Hates plan) defines its phase tests here too |
| `FRM-` | [creative_frames.md](../creative_frames.md) |  |  | new 2026-12-28, Creative Frames (`decor-and-framed-blocks #16`) |
| `FS-` | [testing/fridge_sort/plan.md](../testing/fridge_sort/plan.md) |  |  |  |
| `FTW-` | [perf.md](../perf.md) | SQ-FTW (8) |  | new 2026-12-31, rewrite of CQ-FTW-01 |
| `FX-` | [fixes_compat.md](../fixes_compat.md) |  | briefs/recipes_magic.md |  |
| `GLD-` | [golden_food.md](../golden_food.md) | CQ-GLD (3), SQ-GLD (16) |  |  |
| `GR-` | [gear_tuning.md](../gear_tuning.md) |  | briefs/gear_tuning.md |  |
| `GSH-` | [glass_shards.md](../glass_shards.md) | SQ-GSH (7) | plan_wood_bucket_batch_1121.md |  |
| `GT-` | [gear_tuning.md](../gear_tuning.md) | SQ-GT (1), CQ-GT (1) |  | rose gold gear; the older tests of that writeup are `GR-` |
| `HNH-` | [hearth_and_harvest.md](../hearth_and_harvest.md) |  | plan_hearth_crow_salt.md |  |
| `HTD-` | [hostile_delight.md](../hostile_delight.md) |  |  |  |
| `HUL-` | [train_hulls.md](../train_hulls.md) | SQ-HUL (0), CQ-HUL (1) |  | new 2027-01-01, train hulls and boilers (`decor-and-framed-blocks #8`, `#9`) |
| `IM-` | [plan_1.0.3.md](../plans_archive/plan_1.0.3.md) |  |  | not in the README index yet |
| `IP-` | [item_physics.md](../item_physics.md) | SQ-IP (2) |  | queue SQ-IP-15, -16 stay (item physics) |
| `JC-` | [jei_coverage.md](../jei_coverage.md) |  |  |  |
| `JO-` | [jei_ordering.md](../jei_ordering.md) | CQ-JO (1) |  |  |
| `JW-` | [jei_world_tabs.md](../jei_world_tabs.md) |  | briefs/alcohol_vineryport.md |  |
| `KT-` | [kitchen.md](../kitchen.md) | CQ-KT (1), SQ-KT (9) |  |  |
| `LB-` | [lunchboxes.md](../lunchboxes.md) | CQ-LB (1), SQ-LB (2) |  |  |
| `LGM-` | [large_meals.md](../large_meals.md) | CQ-LGM (1), SQ-LGM (14) | plan_meals_rolls_bbq.md |  |
| `LO-` | [locate.md](../locate.md) |  | testing/structures/, briefs/worldgen_locate.md |  |
| `LOOT-` | [creative_loot.md](../creative_loot.md) | SQ-LOOT (0) | plan_rules_fixes.md | new 2026-11-17 (the Creative Loot jar, plan_rules_fixes.md section 5b); `LT-` stays loot.md's, `LTP-` loading tips' |
| `LT-` | [loot.md](../loot.md) |  | briefs/loot_lootjs-layer.md, briefs/loot_lootr.md, briefs/loot_tables.md |  |
| `LTP-` | [loading_tips.md](../loading_tips.md) | CQ-LTP (15) | loading_tips_audit.md, plan_loading_tips_screens.md | new 2026-11-16, was LT- (collided with loot.md); also loading_tips_audit.md and plan_loading_tips_screens.md |
| `LW-` | [log_warnings.md](../log_warnings.md) |  |  |  |
| `MB-` | [mooblooms.md](../mooblooms.md) |  | briefs/mobs_mooblooms.md | its queue codes are `SQ-GM-`; the old `SQ-MB-` rows are now `SQ-MBX-` and `SQ-RW-` (section 2) |
| `MC-` | [thirdparty_fixes.md](../thirdparty_fixes.md) |  |  | not in the README index yet |
| `MG-` | [item_merges.md](../item_merges.md) | CQ-MG (1), SQ-MG (10) |  |  |
| `MIN-` | [archive/mineral_delight.md](../archive/mineral_delight.md) | SQ-MIN (9) |  |  |
| `MJ-` | [mixed_jars.md](../mixed_jars.md) | SQ-MJ (1) |  |  |
| `MND-` | [miners_delight.md](../miners_delight.md) | CQ-MND (2) |  |  |
| `MRD-` | [more_delight.md](../more_delight.md) | CQ-MRD (1), SQ-MRD (4) |  | not in the README index yet |
| `MS-` | [mob_spawns.md](../mob_spawns.md) |  | briefs/mobs_pillagers.md, briefs/mobs_spawns.md |  |
| `MT-` | [mob_block_tweaks.md](../mob_block_tweaks.md) |  | briefs/mobs_tweaks.md |  |
| `N23-` | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |  | not in the README index yet |
| `N24-` | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |  | not in the README index yet |
| `N25-` | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |  | not in the README index yet |
| `N26-` | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |  | not in the README index yet |
| `NE-` | [nests.md](../nests.md) |  | briefs/mobs_nests.md |  |
| `NM-` | [names.md](../names.md) | SQ-NM (3) |  |  |
| `NP-` | [nether_portal.md](../nether_portal.md) |  | creative_magic.md |  |
| `NS-` | [furniture_storage.md](../furniture_storage.md) | CQ-NS (1), SQ-NS (1) |  |  |
| `OXD-` | [creative_oxidation.md](../creative_oxidation.md) |  |  |  |
| `NW-` | [nether_worldgen.md](../nether_worldgen.md) |  | briefs/structures_netherblockswap.md, briefs/worldgen_biomes_netherblocks.md |  |
| `OV-` | [oven.md](../oven.md) |  |  |  |
| `PA-` | [immersive_paintings.md](../immersive_paintings.md) | CQ-PA (2), SQ-PA (4) |  |  |
| `PB-` | [potion_buckets.md](../potion_buckets.md) |  | briefs/potions_potion-buckets.md |  |
| `PF-` | [perf.md](../perf.md) | SQ-PF (13) | plan_1.0.3.md |  |
| `PFS-` | [perf_suite.md](../perf_suite.md) | SQ-PFS (7) |  | new 2026-11-16, was PB- (collided with potion_buckets.md); queue SQ-PB becomes SQ-PFS |
| `PH-` | [pack_hygiene.md](../pack_hygiene.md) |  |  | PH-01 to PH-04 are mirrored as queue rows (allowed: the queue may restate an owner test) |
| `PL-` | [placeable_food.md](../placeable_food.md) | CQ-PL (1), SQ-PL (1) |  |  |
| `PLU-` | [deploy.md](../deploy.md) |  |  | new 2026-12-13, player updates (`releases #5`) |
| `PO-` | [potions.md](../potions.md) |  | briefs/potions_potions.md |  |
| `POT-` | [flower_pots.md](../flower_pots.md) | SQ-POT (8) |  |  |
| `PROC-` | [plan_process_overhaul.md](../old_plans_need_execute/plan_process_overhaul.md) | SQ-PROC (7), CQ-PROC (1) |  | new 2026-11-16 (the plan drafted PO-, owned by potions.md); process tooling, no writeup; offline tests PROC-20 to -28 (`tools/test_queue_rows.sh`), PROC-30 (`tools/scratch_query/qtests.py`, benign boot-line filter) |
| `PRT-` | [immersive_portals.md](../immersive_portals.md) | CQ-PRT (4), SQ-PRT (5) |  | new 2026-11-16, was IP- (README only; item_physics.md owns IP-); queue SQ-IP-01 to -05 and CQ-IP in the Immersive Portals section become SQ-PRT, CQ-PRT |
| `PRV-` | [privacy.md](../privacy.md) | SQ-PRV (1), CQ-PRV (4) |  | new 2026-11-22 (chat reporting block) |
| `PTH-` | [mob_block_tweaks.md](../mob_block_tweaks.md) | SQ-PTH (35) |  | new 2026-12-31, rewrite of SQ-PTH-31 |
| `PV-` | [privacy.md](../privacy.md) |  |  | new 2026-11-22: privacy rule ids PV-1 to PV-9 (rules, not tests) |
| `PS-` | [perf.md](../perf.md) | SQ-PS (7) |  | not in the README index yet |
| `PT-` | [plantable.md](../plantable.md) | CQ-PT (1), SQ-PT (1) |  |  |
| `PWG-` | [power_grid.md](../power_grid.md) | CQ-PWG (31), SQ-PWG (101) | energy_advanced.md | energy_advanced.md has no tests of its own; its SQ-PWG-01 to -08 perf rows are in the same series |
| `R4-` | [plan_1.0.4.md](../plans_archive/plan_1.0.4.md) |  |  | not in the README index yet |
| `RA-` | [recipes_magic.md](../recipes_magic.md) |  | creative_magic.md, briefs/recipes_magic.md |  |
| `RB-` | [remainder_buffer.md](../remainder_buffer.md) | SQ-RB (2) |  |  |
| `RC-` | [recipes_cooking.md](../recipes_cooking.md) |  | briefs/recipes_cooking.md |  |
| `RCL-` | [texture_sources.md](../texture_sources.md) | CQ-RCL (2), SQ-RCL (1) | briefs/misc_2026-12-17.md | new 2026-12-17, sprites recolored while the game loads, drafted tests |
| `RD-` | [rustic_delight.md](../rustic_delight.md) | SQ-RD (34) | plan_1.0.3.md |  |
| `RE-` | [recipes_engineering.md](../recipes_engineering.md) | SQ-RE (1) | briefs/recipes_engineering.md |  |
| `REL-` | [plan_1.3.1.md](../plan_1.3.1.md) |  |  | doc-local ruling id (owner, 2026-12-05), not a test |
| `RFX-` | [plan_rules_fixes.md](../old_plans_need_execute/plan_rules_fixes.md) | SQ-RFX (0) |  | new 2026-11-17: dump diffs and checks of the rules fixes (namespace binding, dict keys, moved tags and trades, names, tooltip roles) |
| `RM-` | [recipes_metal.md](../recipes_metal.md) | SQ-RM (4) | briefs/recipes_metal.md |  |
| `ROLL-` | [roll_delight.md](../roll_delight.md) | CQ-ROLL (1), SQ-ROLL (12) | plan_meals_rolls_bbq.md |  |
| `RP-` | [recipe_progression.md](../recipe_progression.md) |  | briefs/recipes_progression.md | queue CQ-RP splits: the bench rows (CQ-RP-01 to -03) to CQ-RPB, the Raspberry Pie rows to CQ-RPI |
| `RPB-` | [perf_rpack.md](../perf_rpack.md) | CQ-RPB (3) |  | new 2026-11-16, was RP- (collided with recipe_progression.md); queue CQ-RP-01 to -03 in the bench section become CQ-RPB |
| `RPI-` | [raspberry_pie.md](../raspberry_pie.md) | CQ-RPI (40), SQ-RPI (8) |  | new 2026-11-16, was RP- (README only); queue SQ-RP and the Raspberry Pie CQ-RP rows become SQ-RPI, CQ-RPI |
| `RPS-` | [plan_rp_standalone.md](../old_plans_need_execute/plan_rp_standalone.md) | CQ-RPS (3), SQ-RPS (5) |  | new 2026-11-21 (D8): isolation tests for Raspberry Pie standalone, Forge + solRaspberryPie only; rows in `rows/RPS.qb`; features of the mod keep `RPI-` |
| `RUSTY-` | [plan_1.3.1.md](../plan_1.3.1.md) |  |  | doc-local ruling id (owner, 2026-12-05), not a test |
| `RSP-` | [farmers_respite.md](../farmers_respite.md) | CQ-RSP (1), SQ-RSP (15) |  |  |
| `RW-` | [recipes_wood.md](../recipes_wood.md) | CQ-RW (1), SQ-RW (14) | briefs/recipes_wood.md |  |
| `SB-` | [storage_audit.md](../storage_audit.md) | SQ-SB (10) |  | not in the README index yet |
| `SCAT-` | [plan_structure_catalogue.md](../old_plans_need_execute/plan_structure_catalogue.md) | CQ-SCAT (5), SQ-SCAT (3) |  |  |
| `SD-` | [plan_cold_sweat.md](../plan_cold_sweat.md) section 6.6.5 |  | plans_archive/design_creative_worldgen_snow.md | snow drift rulings (not tests) |
| `CSD-` | [plan_cold_sweat.md](../plan_cold_sweat.md) section 3.9 |  |  | glass and soul fire rulings (not tests) |
| `PFR-` | [plan_performance.md](../plan_performance.md) |  |  | performance plan rulings (not tests) |
| `PET-` | [plan_pet_overhaul.md](../plan_pet_overhaul.md) |  |  | pet overhaul plan rulings (not tests) |
| `PETS-` | [pets.md](../pets.md) | SQ-PET (33) |  | new 2026-12-15 |
| `TF-` | [plan_test_families.md](../plan_test_families.md) |  |  | test family plan rulings (not tests) |
| `DHT-` | [perf.md](../perf.md) 21.3 | CQ-DHT |  | new 2026-12-27, Distant Horizons threads and generator plans (plan_dh_threads.md) |
| `DHR-` | [plan_dh_threads.md](../plan_dh_threads.md) |  |  | plan rulings (not tests) |
| `SWR-` | [plan_server_world.md](../plan_server_world.md) |  |  | plan rulings (not tests) |
| `SPV-` | [plan_seed_preview.md](../plan_seed_preview.md) |  |  | plan rulings (not tests) |
| `CNT-` | [plan_continents.md](../plan_continents.md) |  |  | plan rulings (not tests) |
| `RIV-` | [plan_rivers.md](../plan_rivers.md) |  |  | plan rulings (not tests) |
| `STP-` | [plan_structure_placement.md](../plan_structure_placement.md) |  |  | plan rulings (not tests) |
| `STRS-` | [perf_stress.md](../perf_stress.md) | SQ-STRS |  | new 2026-12-06, performance stress (plan_performance.md) |
| `RFT-` | [room_for_two.md](../room_for_two.md) | SQ-RFT |  | new 2026-12-06, Room for Two fork (plan_performance.md) |
| `SH-` | [shields.md](../shields.md) |  |  |  |
| `SHB-` | [farming_for_blockheads.md](../farming_for_blockheads.md) |  |  |  |
| `SLT-` | [salt.md](../salt.md) | CQ-SLT (2), SQ-SLT (5) |  |  |
| `SMO-` | [smoothies.md](../smoothies.md) | CQ-SMO (2), SQ-SMO (6) | plan_smoothies.md | new 2026-11-23 (`sweets #8`, `#9`) |
| `SN-` | [sticky_notes.md](../sticky_notes.md) | SQ-SN (4) |  |  |
| `SP-` | [plan_1.0.3.md](../plans_archive/plan_1.0.3.md) |  |  | not in the README index yet |
| `SRM-` | [snow_real_magic.md](../snow_real_magic.md) |  | plan_cold_sweat.md | integration report 2026-11-24; SRM-33 to SRM-38 added 2026-12-06 for the snow rules; SRM-39 added 2026-12-13 for the freezing fan snow; SRM-40 to SRM-44 added 2026-12-11 for snowlogged partial blocks; SRM-45 added 2026-12-13 for snow on paths and farmland |
| `ST-` | [structure_tuning.md](../structure_tuning.md) |  | meat_blocks.md (ST-149), nether_swaps.md (ST-150 to ST-152), briefs/mobs_pillagers.md, briefs/structures_contents.md | ranges handed to other docs stay ST- (one series) |
| `STD-` | [storage_delight.md](../storage_delight.md) | CQ-STD (1), SQ-STD (3) |  | not in the README index yet |
| `STL-` | [stepstool.md](../stepstool.md) | SQ-STL (2) |  |  |
| `SVA-` | [sky_village_addons.md](../sky_village_addons.md) | CQ-SVA (1), SQ-SVA (5) |  |  |
| `SWP-` | [item_merges.md](../item_merges.md) | SQ-SWP (8) |  | not in the README index yet |
| `SY-` | [crop_yields.md](../crop_yields.md) | CQ-SY (1), SQ-SY (22) |  |  |
| `TI-` | [time.md](../time.md) | SQ-TI (2) | briefs/gameplay_time.md |  |
| `TL-` | [pack_tooling.md](../pack_tooling.md) | SQ-TL (1) |  |  |
| `TN-` | [tnt_shrapnel.md](../tnt_shrapnel.md) |  |  |  |
| `TO-` | [toasts.md](../toasts.md) |  |  |  |
| `TP-` | [immersive_portals.md](../immersive_portals.md) | SQ-TP (39) |  | new 2026-12-31, rewrite of SQ-TP-17 |
| `TS-` | [trashslot.md](../trashslot.md) |  | plan_1.0.3.md |  |
| `TSK-` | [treated_sticks.md](../treated_sticks.md) | CQ-TSK (1), SQ-TSK (2) |  |  |
| `TSY-` | [trade_sync.md](../trade_sync.md) | SQ-TSY (2) |  | new 2026-11-16, was TS- (collided with trashslot.md); matches SQ-TSY, CQ-TSY |
| `TT-` | [tooltips.md](../tooltips.md) | CQ-TT (5) |  |  |
| `TX-` | [plan_scratch_testing_expansion.md](../old_plans_need_execute/plan_scratch_testing_expansion.md) | CQ-TX (4), SQ-TX (18) |  | not in the README index yet |
| `UD-` | [unusual_delight.md](../unusual_delight.md) |  |  |  |
| `UPG-` | [plan_rowfix_r1118.md](../plans_archive/plan_rowfix_r1118.md) section 4 | SQ-UPG (0) |  | new 2026-11-18: the 1.2.02 upgrade section (a world built on the 1.2.02 jars in `deploy/latest/mods/`, booted on the current jars; owner ruling 1); replaces the dev-jar old-save fixtures |
| `UPW-` | [missing-upstream-warning.md](../agent_notes/missing-upstream-warning.md) | none |  | new 2026-12-17: missing-donor chat line in every mod that still loads without its upstream jar (publish-readiness #12) |
| `VB-` | [alcohol_part_b.md](../alcohol_part_b.md) |  | briefs/alcohol_vineryport.md, alcohol.md |  |
| `VBV-` | [vibrant_vaults.md](../vibrant_vaults.md) | CQ-VBV (1), SQ-VBV (3) | briefs/item_vault_containers.md, briefs/misc_2026-12-17.md | new 2026-12-17, the Vibrant Vaults port; tests moved into the writeup 2026-12-17 |
| `VD-` | [veggies_delight.md](../veggies_delight.md) |  |  |  |
| `VH-` | [visceral_heap.md](../visceral_heap.md) | CQ-VH (5), SQ-VH (14) | plan_visceral_heap.md |  |
| `VJ-` | [vinery_jei.md](../vinery_jei.md) |  |  |  |
| `VN-` | [vinery.md](../vinery.md) |  |  |  |
| `VOID-` | [void_air.md](../void_air.md) |  |  | new 2026-12-29 (misc-gameplay #7) |
| `VS-` | [vine_shearing.md](../vine_shearing.md) | SQ-VS (4) |  |  |
| `VTD-` | [vintage_delight.md](../vintage_delight.md) |  | ocean_delight.md |  |
| `WCD-` | [creative_delight.md](../creative_delight.md) | SQ-WCD (7) |  | not in the README index yet |
| `WE-` | [weather.md](../weather.md) | SQ-WE (5) | briefs/worldgen_seasons.md |  |
| `WG-` | [biome_tuning.md](../biome_tuning.md) |  |  |  |
| `WL-` | [wthit_lines.md](../wthit_lines.md) |  |  |  |
| `WO-` | [wise_oak.md](../wise_oak.md) | CQ-WO (7), SQ-WO (37) |  |  |
| `WT-` | [wandering_trader.md](../wandering_trader.md) | CQ-WT (4), SQ-WT (1) | briefs/loot_trader.md |  |
| `WXU-` | [create_waxed_up.md](../create_waxed_up.md) |  | move to creative_oxidation.md if built | new 2026-12-16, drafted tests |
| `YMB-` | [yuushya_modelling.md](../yuushya_modelling.md) |  |  |  |
## 4. Queue prefixes with no writeup prefix of their own

Queue series named after a batch, a run or a sub-feature rather than a writeup prefix. Owner = the doc that quotes the
series most (outside the queue, run docs, README, TODO and briefs). New queue rows do not start new series like these:
they use the feature's writeup prefix (section 0). Rows with no owner get one at the first lint run.

| Queue prefix | Rows | Owner doc (most references) | Note |
|---|---|---|---|
| `CQ-ATC-` | 1 | [perf.md](../perf.md) |  |
| `CQ-AZW-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-BBQ2-` | 1 | [names.md](../names.md) |  |
| `CQ-BBQF-` | 1 | [barbeques_delight.md](../barbeques_delight.md) |  |
| `CQ-BPT-` | 3 | [creative_compat.md](../creative_compat.md) |  |
| `CQ-BRA-` | 1 | [blockrunner.md](../blockrunner.md) |  |
| `CQ-BS-` | 7 | [plan_bug_session_1216.md](../plan_bug_session_1216.md) | run 1 of the plan: rows across features, kept in `batches/r1217/` |
| `CQ-CAT-` | 10 | [cozy_cats.md](../cozy_cats.md) |  |
| `CQ-CBA-` | 4 | [creative_brewing.md](../creative_brewing.md) |  |
| `CQ-CBC-` | 1 | [plan_cb_publish.md](../old_plans_need_execute/plan_cb_publish.md) |  |
| `CQ-CBO-` | 4 | [creative_brewing.md](../creative_brewing.md) |  |
| `CQ-CBP-` | 2 | [plan_cb_polish.md](../plans_archive/plan_cb_polish.md) |  |
| `CQ-CBS-` | 1 | [plan_cb_publish.md](../old_plans_need_execute/plan_cb_publish.md) |  |
| `CQ-CCB-` | 3 | [creative_engineering.md](../creative_engineering.md) |  |
| `CQ-CC13-` | 4 | [creative_engineering.md](../creative_engineering.md) | Creative Common 1.3.0 publish client rows |
| `CQ-CCO-` | 3 | [creative_engineering.md](../creative_engineering.md) |  |
| `CQ-CDFL-` | 1 | [plan_cb_polish.md](../plans_archive/plan_cb_polish.md) |  |
| `CQ-CDFO-` | 1 | [nests.md](../nests.md) |  |
| `CQ-CDJ-` | 1 | [plan_creative_delight.md](../old_plans_need_execute/plan_creative_delight.md) |  |
| `CQ-CDM2-` | 1 | [ocean_delight.md](../ocean_delight.md) |  |
| `CQ-CDNS-` | 1 | [plan_cd_namespace.md](../old_plans_need_execute/plan_cd_namespace.md) |  |
| `CQ-CDTX-` | 1 | [creative_delight.md](../creative_delight.md) |  |
| `CQ-CEN-` | 1 | [creative_split.md](../creative_split.md) |  |
| `CQ-CEQ-` | 1 | [creative_equipment.md](../creative_equipment.md) |  |
| `CQ-CFR-` | 1 | [creative_split.md](../creative_split.md) |  |
| `CQ-CGE-` | 9 | [creative_engineering.md](../creative_engineering.md) |  |
| `CQ-CHK-` | 1 | [fixes_compat.md](../fixes_compat.md) |  |
| `CQ-CIF-` | 1 | [creative_engineering.md](../creative_engineering.md) |  |
| `CQ-CLOG-` | 2 | [creative_engineering.md](../creative_engineering.md) |  |
| `CQ-CMV-` | 3 | [creative_engineering.md](../creative_engineering.md) |  |
| `CQ-CNG-` | 2 | [cans.md](../cans.md) |  |
| `CQ-CNP-` | 1 | [cans.md](../cans.md) |  |
| `CQ-CPP-` | 1 | [creative_engineering.md](../creative_engineering.md) |  |
| `CQ-CSR-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-DCM-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-DEP-` | 1 | [creative_split.md](../creative_split.md) |  |
| `CQ-DRK-` | 2 | [creative_delight_drinks.md](../creative_delight_drinks.md) |  |
| `CQ-DUMP-` | 6 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-ENGM-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-FAU-` | 2 | [kitchen.md](../kitchen.md) |  |
| `CQ-FBS-` | 3 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-FCB-` | 2 | [kitchen.md](../kitchen.md) |  |
| `CQ-FCK-` | 2 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-FDB-` | 1 | [farmers_delight.md](../farmers_delight.md) |  |
| `CQ-FDR-` | 4 | [jar_handle_leak.md](../jar_handle_leak.md) |  |
| `CQ-FLR-` | 3 | [visceral_heap.md](../visceral_heap.md) |  |
| `CQ-FSD-` | 1 | [farmers_structures.md](../farmers_structures.md) |  |
| `CQ-GAP-` | 3 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-GF31-` | 3 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-GLD2-` | 1 | [golden_food.md](../golden_food.md) |  |
| `CQ-HCS-` | 1 | [plan_hearth_crow_swap.md](../old_plans_need_execute/plan_hearth_crow_swap.md) |  |
| `CQ-HH-` | 32 | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |
| `CQ-HOP-` | 1 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `CQ-HR-` | 1 | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |
| `CQ-IDS-` | 6 | [plan_owner_ids.md](../old_plans_need_execute/plan_owner_ids.md) |  |
| `CQ-JB-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-JG-` | 3 | [testing/RUNNER.md](../testing/RUNNER.md) |  |
| `CQ-JT-` | 10 | [plan_jei_tab_tweaks.md](../old_plans_need_execute/plan_jei_tab_tweaks.md) |  |
| `CQ-LBS-` | 1 | [sticky_notes.md](../sticky_notes.md) |  |
| `CQ-LCA-` | 5 | [nests.md](../nests.md) |  |
| `CQ-LTC-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-MBX-` | 1 | [mob_block_tweaks.md](../mob_block_tweaks.md) | monster box (CQ-MBX-08) |
| `CQ-CSN-` | 1 | [creative_split.md](../creative_split.md) | Common namespace wave 9 (`CNS.qb`); renamed from `CQ-CNS-` 2026-11-17 |
| `SQ-BS-` | 15 | [plan_bug_session_1216.md](../plan_bug_session_1216.md) | run 1 of the plan: rows across features, kept in `batches/r1217/` |
| `SQ-CSN-` | 5 | [creative_split.md](../creative_split.md) | Common namespace wave 9 (`CNS.qb`); renamed from `SQ-CNS-` 2026-11-17 |
| `CQ-MRGT-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-MXS-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-NCR-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-NDM-` | 1 | [nethers_delight.md](../nethers_delight.md) |  |
| `CQ-NEW-` | 6 | [client_capture.md](../client_capture.md) |  |
| `CQ-NSM-` | 1 | [namespace_move.md](../namespace_move.md) |  |
| `CQ-OAT-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-OB-` | 4 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-OLD-` | 8 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-PCK-` | 2 | [veggies_delight.md](../veggies_delight.md) |  |
| `CQ-PG-` | 5 | [plan_portal_gun.md](../old_plans_need_execute/plan_portal_gun.md) |  |
| `CQ-PJL-` | 2 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-PNE-` | 9 | [perf.md](../perf.md) |  |
| `CQ-PRI-` | 4 | [plan_cb_publish.md](../old_plans_need_execute/plan_cb_publish.md) |  |
| `CQ-PS15-` | 3 | [plan_post_scratch_1115.md](../old_plans_need_execute/plan_post_scratch_1115.md) |  |
| `CQ-PS15B-` | 2 | [plan_post_scratch_1115b.md](../old_plans_need_execute/plan_post_scratch_1115b.md) |  |
| `CQ-PSD-` | 2 | [plan_prescratch_fixes.md](../old_plans_need_execute/plan_prescratch_fixes.md) |  |
| `CQ-PSF-` | 1 | [crops.md](../crops.md) |  |
| `CQ-PST-` | 2 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-PSU-` | 5 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-PTH-` | 6 | [blockrunner.md](../blockrunner.md) |  |
| `CQ-RDB-` | 1 | [rustic_delight.md](../rustic_delight.md) |  |
| `CQ-SG-` | 1 | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |
| `CQ-SINK-` | 3 | [blockrunner.md](../blockrunner.md) |  |
| `CQ-SLK-` | 1 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `CQ-SNP-` | 1 | [storage_audit.md](../storage_audit.md) | new 2026-11-21: sack sneak pickup client half (SB-10 to SB-14); queue SQ-SB is taken by spawn boxes (`rows/SB.qb`), so the sack rows take SNP |
| `CQ-SPC-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-SPD-` | 1 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `CQ-SPF-` | 2 | [creative_split.md](../creative_split.md) |  |
| `CQ-SPFX-` | 2 | [creative_engineering.md](../creative_engineering.md) |  |
| `CQ-SWL-` | 2 | [creative_split.md](../creative_split.md) |  |
| `CQ-TD-` | 1 | [time.md](../time.md) |  |
| `CQ-TP-` | 16 | [testing/RUNNER.md](../testing/RUNNER.md) |  |
| `CQ-TPF-` | 45 | [thirdparty_fixes.md](../thirdparty_fixes.md) |  |
| `CQ-TSL-` | 2 | [trashslot.md](../trashslot.md) |  |
| `CQ-TTP-` | 3 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-TXC-` | 10 | [client_capture.md](../client_capture.md) |  |
| `CQ-TXP-` | 2 | [plan_scratch_testing_expansion.md](../old_plans_need_execute/plan_scratch_testing_expansion.md) |  |
| `CQ-TXR-` | 1 | [plan_post_scratch_1115b.md](../old_plans_need_execute/plan_post_scratch_1115b.md) |  |
| `CQ-UI-` | 4 | [plan_creative_delight.md](../old_plans_need_execute/plan_creative_delight.md) |  |
| `CQ-VP-` | 14 | none found | no doc names it: the first lint run assigns an owner |
| `CQ-VTDA-` | 1 | [vintage_delight.md](../vintage_delight.md) |  |
| `CQ-WC-` | 3 | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |
| `CQ-WGE-` | 5 | [plan_worldgen_edit.md](../old_plans_need_execute/plan_worldgen_edit.md) |  |
| `CQ-XAC-` | 1 | [perf.md](../perf.md) |  |
| `SQ-AC-` | 5 | [gear_tuning.md](../gear_tuning.md) |  |
| `SQ-AD-` | 2 | [ocean_delight.md](../ocean_delight.md) |  |
| `SQ-ATC-` | 5 | [perf.md](../perf.md) |  |
| `SQ-AZW-` | 4 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-BBQ2-` | 7 | [plan_meals_rolls_bbq.md](../old_plans_need_execute/plan_meals_rolls_bbq.md) |  |
| `SQ-BBQF-` | 7 | [barbeques_delight.md](../barbeques_delight.md) |  |
| `SQ-BBQS-` | 3 | [barbeques_delight.md](../barbeques_delight.md) |  |
| `SQ-BBQW-` | 5 | [barbeques_delight.md](../barbeques_delight.md) |  |
| `SQ-BJ-` | 3 | [recipes_cooking.md](../recipes_cooking.md) |  |
| `SQ-BK-` | 1 | [oven.md](../oven.md) |  |
| `SQ-BLC-` | 4 | [perf.md](../perf.md) |  |
| `SQ-BPT-` | 1 | [creative_compat.md](../creative_compat.md) |  |
| `SQ-BRA-` | 7 | [blockrunner.md](../blockrunner.md) |  |
| `SQ-BREED-` | 3 | [breeding_audit.md](../breeding_audit.md) |  |
| `SQ-CAT-` | 5 | [item_merges.md](../item_merges.md) |  |
| `SQ-CBA-` | 18 | [creative_brewing.md](../creative_brewing.md) |  |
| `SQ-CBB-` | 12 | [creative_brewing.md](../creative_brewing.md) |  |
| `SQ-CBC-` | 7 | [plan_cb_publish.md](../old_plans_need_execute/plan_cb_publish.md) |  |
| `SQ-CBJ-` | 5 | [creative_brewing.md](../creative_brewing.md) |  |
| `SQ-CBJ4-` | 7 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-CBM-` | 6 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-CBO-` | 42 | [plan_cb_polish.md](../plans_archive/plan_cb_polish.md) |  |
| `SQ-CBP-` | 13 | [creative_equipment.md](../creative_equipment.md) |  |
| `SQ-CBS-` | 2 | [plan_cb_publish.md](../old_plans_need_execute/plan_cb_publish.md) |  |
| `SQ-CBW-` | 4 | [kitchen.md](../kitchen.md) |  |
| `SQ-CC12-` | 3 | [creative_engineering.md](../creative_engineering.md) |  |
| `SQ-CC13-` | 6 | [creative_engineering.md](../creative_engineering.md) | Creative Common 1.3.0 publish run sets (rerun existing rows) |
| `SQ-CCB-` | 1 | [jei_ordering.md](../jei_ordering.md) |  |
| `SQ-CCO-` | 16 | [creative_engineering.md](../creative_engineering.md) |  |
| `SQ-CDB-` | 20 | [ocean_delight.md](../ocean_delight.md) |  |
| `SQ-CDF-` | 10 | [creative_delight.md](../creative_delight.md) |  |
| `SQ-CDFL-` | 4 | [creative_delight.md](../creative_delight.md) |  |
| `SQ-CDFO-` | 3 | [plan_cb_publish.md](../old_plans_need_execute/plan_cb_publish.md) |  |
| `SQ-CDFW-` | 11 | [creative_delight.md](../creative_delight.md) |  |
| `SQ-CDJ-` | 16 | [creative_delight.md](../creative_delight.md) |  |
| `SQ-CDJ4-` | 9 | [creative_delight.md](../creative_delight.md) |  |
| `SQ-CDM2-` | 4 | [ocean_delight.md](../ocean_delight.md) |  |
| `SQ-CDNS-` | 12 | [plan_cd_namespace.md](../old_plans_need_execute/plan_cd_namespace.md) |  |
| `SQ-CDS-` | 4 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-CDW-` | 8 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-CEN-` | 8 | [creative_engineering.md](../creative_engineering.md) |  |
| `SQ-CEQ-` | 8 | [creative_split.md](../creative_split.md) |  |
| `SQ-CF-` | 2 | [food.md](../food.md) |  |
| `SQ-CFR-` | 8 | [creative_split.md](../creative_split.md) |  |
| `SQ-CFS-` | 3 | [kitchen.md](../kitchen.md) |  |
| `SQ-CGE-` | 18 | [creative_engineering.md](../creative_engineering.md) |  |
| `SQ-CIF-` | 4 | [creative_split.md](../creative_split.md) |  |
| `SQ-CMG-` | 5 | [creative_magic.md](../creative_magic.md) |  |
| `SQ-CMV-` | 4 | [creative_engineering.md](../creative_engineering.md) |  |
| `SQ-CNG-` | 4 | [cans.md](../cans.md) |  |
| `SQ-CNP-` | 1 | [cans.md](../cans.md) |  |
| `SQ-CO-` | 1 | [item_merges.md](../item_merges.md) |  |
| `SQ-CPP-` | 5 | [creative_engineering.md](../creative_engineering.md) |  |
| `SQ-CS2-` | 8 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-CSI-` | 3 | [curios_slots.md](../curios_slots.md) |  |
| `SQ-CUP-` | 5 | [miners_delight.md](../miners_delight.md) |  |
| `SQ-DB-` | 3 | [oven.md](../oven.md) |  |
| `SQ-DCM-` | 4 | [plan_cb_publish.md](../old_plans_need_execute/plan_cb_publish.md) |  |
| `SQ-DD-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-DEP-` | 12 | [creative_split.md](../creative_split.md) |  |
| `SQ-DM-` | 4 | [veggies_delight.md](../veggies_delight.md) |  |
| `SQ-DNR-E-` | 4 | [ends_delight.md](../ends_delight.md) |  |
| `SQ-DNR-O-` | 5 | [ocean_delight.md](../ocean_delight.md) |  |
| `SQ-DRK-` | 8 | [creative_delight_drinks.md](../creative_delight_drinks.md) |  |
| `SQ-DW-` | 3 | [structure_tuning.md](../structure_tuning.md) |  |
| `SQ-EFB-` | 23 | [structure_tuning.md](../structure_tuning.md) |  |
| `SQ-EFX-` | 14 | [effects.md](../effects.md) |  |
| `SQ-ENGM-` | 5 | [plan_cb_polish.md](../plans_archive/plan_cb_polish.md) |  |
| `SQ-FCB-` | 11 | [plan_food_cooking_batch.md](../old_plans_need_execute/plan_food_cooking_batch.md) |  |
| `SQ-FCK-` | 18 | [plan_farming_cooking_batch.md](../old_plans_need_execute/plan_farming_cooking_batch.md) |  |
| `SQ-FD-` | 1 | [creative_delight.md](../creative_delight.md) |  |
| `SQ-FDB-` | 15 | [farmers_delight.md](../farmers_delight.md) |  |
| `SQ-FFB-` | 5 | [oven.md](../oven.md) |  |
| `SQ-FLR-` | 6 | [visceral_heap.md](../visceral_heap.md) |  |
| `SQ-FN-` | 6 | [ocean_delight.md](../ocean_delight.md) |  |
| `SQ-FSD-` | 10 | [farmers_structures.md](../farmers_structures.md) |  |
| `SQ-FTW-` | 8 | [perf.md](../perf.md) |  |
| `SQ-GAP-` | 9 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-GE-` | 1 | [structure_tuning.md](../structure_tuning.md) |  |
| `SQ-GF-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-GF31-` | 4 | [time.md](../time.md) |  |
| `SQ-GFB-` | 7 | [perf_suite.md](../perf_suite.md) |  |
| `SQ-GLD2-` | 4 | [golden_food.md](../golden_food.md) |  |
| `SQ-GM-` | 1 | [fixes_compat.md](../fixes_compat.md) |  |
| `SQ-GT-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-HCS-` | 13 | [plan_hearth_crow_swap.md](../old_plans_need_execute/plan_hearth_crow_swap.md) |  |
| `SQ-HH-` | 578 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-HOP-` | 11 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-HR-` | 5 | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |
| `SQ-HRU-` | 4 | [perf.md](../perf.md) |  |
| `SQ-HSC-` | 5 | [plan_hearth_crow_swap.md](../old_plans_need_execute/plan_hearth_crow_swap.md) |  |
| `SQ-HT-` | 6 | [perf.md](../perf.md) |  |
| `SQ-IDS-` | 3 | [plan_owner_ids.md](../old_plans_need_execute/plan_owner_ids.md) |  |
| `SQ-IMS-` | 6 | [perf.md](../perf.md) |  |
| `SQ-INV-` | 21 | [pack_tooling.md](../pack_tooling.md) |  |
| `SQ-IPO-` | 5 | [perf_suite.md](../perf_suite.md) |  |
| `SQ-IWF-` | 5 | [perf.md](../perf.md) |  |
| `SQ-JFP-` | 5 | [mixed_jars.md](../mixed_jars.md) |  |
| `SQ-JRFTL-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-JSL-` | 2 | [creative_delight.md](../creative_delight.md) |  |
| `SQ-KS-` | 6 | [creative_delight.md](../creative_delight.md) |  |
| `SQ-LBS-` | 6 | [sticky_notes.md](../sticky_notes.md) |  |
| `SQ-LE-` | 7 | [structure_tuning.md](../structure_tuning.md) |  |
| `SQ-LEM-` | 2 | [plan_scratch_bugfix_1103.md](../old_plans_need_execute/plan_scratch_bugfix_1103.md) |  |
| `SQ-LP-` | 1 | [mob_block_tweaks.md](../mob_block_tweaks.md) |  |
| `SQ-LR-` | 1 | [fixes_compat.md](../fixes_compat.md) |  |
| `SQ-MBX-` | 7 | [mob_block_tweaks.md](../mob_block_tweaks.md) | monster box vaults (2026-10-30, `MB.qb`); renamed from `SQ-MB-` 2026-11-17 (section 2) |
| `SQ-MCL-` | 7 | [perf.md](../perf.md) |  |
| `SQ-MD-` | 1 | [plan_creative_delight.md](../old_plans_need_execute/plan_creative_delight.md) |  |
| `SQ-MDL-` | 5 | [miners_delight.md](../miners_delight.md) |  |
| `SQ-MDP-` | 21 | [plan_creative_delight.md](../old_plans_need_execute/plan_creative_delight.md) |  |
| `SQ-MELT-` | 11 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-META31-` | 11 | [structure_tuning.md](../structure_tuning.md) |  |
| `SQ-MXS-` | 3 | [vintage_delight.md](../vintage_delight.md) |  |
| `SQ-NCH-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-NDM-` | 8 | [nethers_delight.md](../nethers_delight.md) |  |
| `SQ-NEST-` | 2 | [nests.md](../nests.md) |  |
| `SQ-NSM-` | 10 | [namespace_move.md](../namespace_move.md) |  |
| `SQ-OB-` | 12 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-OF-` | 1 | [recipes_cooking.md](../recipes_cooking.md) |  |
| `SQ-OM-` | 1 | [alcohol.md](../alcohol.md) |  |
| `SQ-PCK-` | 5 | [food_families.md](../food_families.md) |  |
| `SQ-PERFCFG-` | 4 | [perf_suite.md](../perf_suite.md) |  |
| `SQ-PET-` | 29 | [pets.md](../pets.md) |  |
| `SQ-PF16-` | 4 | [perf.md](../perf.md) |  |
| `SQ-PG-` | 4 | [plan_portal_gun.md](../old_plans_need_execute/plan_portal_gun.md) |  |
| `SQ-PJL-` | 5 | [recipes_cooking.md](../recipes_cooking.md) |  |
| `SQ-PR-` | 2 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-PRI-` | 3 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-PS15-` | 19 | [plan_post_scratch_1115.md](../old_plans_need_execute/plan_post_scratch_1115.md) |  |
| `SQ-PS15B-` | 12 | [plan_post_scratch_1115b.md](../old_plans_need_execute/plan_post_scratch_1115b.md) |  |
| `SQ-PSD-` | 7 | [plan_prescratch_fixes.md](../old_plans_need_execute/plan_prescratch_fixes.md) |  |
| `SQ-PSF-` | 10 | [crops.md](../crops.md) |  |
| `SQ-PSM-` | 9 | [plan_prescratch_fixes.md](../old_plans_need_execute/plan_prescratch_fixes.md) |  |
| `SQ-PST-` | 11 | [plan_prescratch_fixes.md](../old_plans_need_execute/plan_prescratch_fixes.md) |  |
| `SQ-PSU-` | 9 | [plan_scratch_bugfix_1103.md](../old_plans_need_execute/plan_scratch_bugfix_1103.md) |  |
| `SQ-PSW-` | 6 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-PTH-` | 35 | [blockrunner.md](../blockrunner.md) |  |
| `SQ-QN-` | 2 | [loading_tips_audit.md](../loading_tips_audit.md) |  |
| `SQ-RCO-` | 2 | [recipes_cooking.md](../recipes_cooking.md) |  |
| `SQ-RDB-` | 6 | [plan_rustic_fold_in.md](../old_plans_need_execute/plan_rustic_fold_in.md) |  |
| `SQ-RDX-` | 14 | [rustic_delight.md](../rustic_delight.md) |  |
| `SQ-RING-` | 4 | [structure_tuning.md](../structure_tuning.md) |  |
| `SQ-RS-` | 2 | [recipe_progression.md](../recipe_progression.md) |  |
| `SQ-SALT-` | 16 | [item_merges.md](../item_merges.md) |  |
| `SQ-SALT2-` | 9 | [salt.md](../salt.md) |  |
| `SQ-SB31-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-SF-` | 1 | [crops.md](../crops.md) |  |
| `SQ-SG-` | 3 | [wthit_lines.md](../wthit_lines.md) |  |
| `SQ-SMK-` | 56 | [plan_process_overhaul.md](../old_plans_need_execute/plan_process_overhaul.md) | new 2026-11-16: T1 smoke rows, one section per own jar (`testing/rows/SMK.qb`, P2.2); a series of its own because the rows belong to jars, not to one feature |
| `SQ-SGF-` | 2 | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |
| `SQ-SK-` | 3 | [perf_suite.md](../perf_suite.md) |  |
| `SQ-SLK-` | 5 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-SNF-` | 4 | [food.md](../food.md) |  |
| `SQ-SNP-` | 5 | [storage_audit.md](../storage_audit.md) | new 2026-11-21: sack sneak pickup (SB-10 to SB-14, `rows/SNP.qb`); SQ-SB-01 to -08 are spawn boxes, a collision with the writeup prefix SB-, so the sack rows do not use SQ-SB |
| `SQ-SPC-` | 2 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-SPD-` | 9 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-SPF-` | 38 | [creative_split.md](../creative_split.md) |  |
| `SQ-SPFX-` | 7 | [creative_split.md](../creative_split.md) |  |
| `SQ-SSP-` | 3 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-STC-` | 3 | [perf.md](../perf.md) |  |
| `SQ-STK-` | 6 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-STN-` | 7 | [vintage_delight.md](../vintage_delight.md) |  |
| `SQ-SV-` | 3 | [testing/structures/12_earth_fill_camps.md](../testing/structures/12_earth_fill_camps.md) |  |
| `SQ-SWL-` | 1 | [creative_split.md](../creative_split.md) |  |
| `SQ-T1-` | 4 | [plan_bugfix_1114.md](../old_plans_need_execute/plan_bugfix_1114.md) |  |
| `SQ-TC-` | 1 | none found | no doc names it: the first lint run assigns an owner |
| `SQ-TD-` | 5 | [time.md](../time.md) |  |
| `SQ-TER-` | 8 | [structure_tuning.md](../structure_tuning.md) |  |
| `SQ-TIE-` | 1 | [locate.md](../locate.md) |  |
| `SQ-TP-` | 39 | [immersive_portals.md](../immersive_portals.md) |  |
| `SQ-TPF-` | 13 | [thirdparty_fixes.md](../thirdparty_fixes.md) |  |
| `SQ-TXQ-` | 3 | [plan_scratch_testing_expansion.md](../old_plans_need_execute/plan_scratch_testing_expansion.md) |  |
| `SQ-UC-` | 3 | [fixes_compat.md](../fixes_compat.md) |  |
| `SQ-VDF-` | 10 | [veggies_delight.md](../veggies_delight.md) |  |
| `SQ-VF-` | 5 | [crops.md](../crops.md) |  |
| `SQ-VG-` | 4 | [mob_block_tweaks.md](../mob_block_tweaks.md) |  |
| `SQ-VL-` | 3 | [mob_block_tweaks.md](../mob_block_tweaks.md) |  |
| `SQ-VNG-` | 2 | [plan_scratch_bugfix_1103.md](../old_plans_need_execute/plan_scratch_bugfix_1103.md) |  |
| `SQ-VP-` | 23 | [vintage_delight.md](../vintage_delight.md) |  |
| `SQ-VTD4-` | 9 | [vintage_delight.md](../vintage_delight.md) |  |
| `SQ-VTD5-` | 1 | [vintage_delight.md](../vintage_delight.md) |  |
| `SQ-VTD6-` | 2 | [plan_scratch_bugfix_1103.md](../old_plans_need_execute/plan_scratch_bugfix_1103.md) |  |
| `SQ-VTD7-` | 2 | [vintage_delight.md](../vintage_delight.md) |  |
| `SQ-VTD8-` | 4 | [vintage_delight.md](../vintage_delight.md) |  |
| `SQ-VTD9-` | 1 | [vintage_delight.md](../vintage_delight.md) |  |
| `SQ-VTDA-` | 4 | [item_merges.md](../item_merges.md) |  |
| `SQ-WC-` | 5 | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |
| `SQ-WCT-` | 8 | [hearth_and_harvest.md](../hearth_and_harvest.md) |  |
| `SQ-WGE-` | 27 | [plan_scratch_bugfix_1103.md](../old_plans_need_execute/plan_scratch_bugfix_1103.md) |  |
| `SQ-WGP-` | 15 | [perf.md](../perf.md) |  |

## History

- 2026-11-16: index built from a scan of the docs, the README prefix column and the scratch queue (plan_rules_fixes.md section 2); 10 renames proposed (section 2), none applied yet.
- 2026-11-17: the 10 renames applied by `tools/test_prefix_rename.py` (591 ids; 9 by hand after the report); queue columns updated; `tools/test_prefix_lint.py` built (fails on 20 queue ids defined twice, listed in plan_rules_fixes.md "Owner list (P1)").
- 2026-11-17: `RFX-` added for [plan_rules_fixes.md](../old_plans_need_execute/plan_rules_fixes.md) (P3 dump diffs and checks).
- 2026-11-17: `LOOT-` added for [creative_loot.md](../creative_loot.md) (Creative Loot jar, plan_rules_fixes.md section 5b).
- 2026-11-17: follow-up plan F3/F4: the 7 whole-copy queue rows merged to one (`tools/test_prefix_lint.py` passes, its accepted failure removed); `SQ-MB-` / `CQ-MB-` renamed (`SQ-MBX-`, `CQ-MBX-` monster box; `SQ-RW-00` to `-04` Mulberry run) and `SQ-CNS-` / `CQ-CNS-` of Common wave 9 renamed `SQ-CSN-` / `CQ-CSN-` (section 2) by `tools/test_prefix_rename.py --only`.
- 2026-11-18: `UPG-` added for [plan_rowfix_r1118.md](../plans_archive/plan_rowfix_r1118.md) section 4 (1.2.02 upgrade section, rows `SQ-UPG-NN`).
- 2026-11-21: queue series `SQ-SNP-` / `CQ-SNP-` added for the sack pickup rows of [storage_audit.md](../storage_audit.md) section 7 (SB-10 to SB-14). Collision found: `SQ-SB-01` to `-08` (`rows/SB.qb`) are spawn-box rows, not storage_audit.md's `SB-` tests; left as is, the owner decides on a rename.
- 2026-12-02: `CSW-` added for [cold_sweat.md](../cold_sweat.md) (Cold Sweat integration report).
- 2026-12-06: plan_cold_sweat.md doc pass: `CSW-H`, `BR-97` to `BR-106` and `SRM-33` to `SRM-38` indexed; `CSW-` and `SRM-` notes updated.
- 2026-12-16: queue series `SQ-BS-` / `CQ-BS-` added for run 1 of [plan_bug_session_1216.md](../plan_bug_session_1216.md); `BR-98` (surrounded cobwebs) written into [blockrunner.md](../blockrunner.md).
- 2026-12-17: plan 5 finish: `AFK-`, `VBV-` and `CPT-` owners moved from the brief and design docs to [creative_compat.md](../creative_compat.md), [vibrant_vaults.md](../vibrant_vaults.md) and [creative_paths.md](../creative_paths.md); `CMP-70` to `CMP-74`, `GT-11`, `NP-14`, `NP-15`, `PRT-10`, `SWP-20`, `SWP-21`, `VH-30` to `VH-37`, `FTH-70`, `FTH-71`, `RCL-01` to `RCL-04` defined in their owners.
