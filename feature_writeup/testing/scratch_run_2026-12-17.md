<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-17

## 1. r1217 server

Steps 1 to 5 of drive r1217 (CBP, server_a sections 1 to 3, WGE group A), judged by `scratch-judge` agent; steps 6 to 8 were still running. Plan: [plan_bug_session_1216.md](../plan_bug_session_1216.md).

| ID | Result | Evidence |
|---|---|---|
| SQ-CBP-07 | PASS | moved sections absent from creativebrewing-common.toml; effects, magic_resistance equal to configs_edited; copper_poisoning's 8 shared keys equal (8 extra keys are new defaults missing from the backup) |
| BR-107 | FAIL (qrun HARNESS) | cow a y -55.0 health 8.1/10 (1.9 below max), cow b y -55.0004 not -56.0 (health 9/10), cow c not within 3 blocks of the read point; bot moved 0.2 in 8 ticks under the walk layer (limit 0.1). Product: drop term of the pile floor, SnowPileMath / SnowPileMotion |
| SQ-FTH-33 | FAIL | bot died three times to an entity-less `mob` source (attacker=-, amount 20.0, 00:26:45) after NuMa Revive downed it; message `fth33 was slain by `; the Herpad's own hit (8.0, attacker scp_6108) did not kill. FthDeathMessageMixin returns when the attacker is null. Same as r1202 |
| SQ-FTH-64d | BATCH-FAULT | cows clean (beef 206, leather 100); the Pincher drops biomancy:mob_claw and elastic_fibers from its own table (R35); reject narrowed to cow lines, expect Flesh added; rerun queued |
| SQ-PS15-15 | BATCH-FAULT | heated basin: flesh landed one tick after redstone and blaze powder, redstone + water brewed create:potion 1000; unheated basin passed; redstone now put last; rerun queued |
| SQ-RSP-23 | PASS | 11 drink fluids, one createfilling and one createemptying line each; no cup recipe |
| SQ-SHB-52 | BATCH-FAULT | SHB-04 and SHB-18/21/22 lines passed; courier of SHB-10 stood at z 12416.5, past the forceloaded strip (z 12400-12415): no COURIER_GONE, no CRATE_TAKEN; forceload, floor and clear area widened to z 12431; rerun queued |
| BR-98 | PASS | blocks a tick a 0.079, b 0.076, c 0.076, open ground d 0.227 |
| PO-32 | PASS | 6 checks passed |
| SQ-BS-01 | PASS | 4 checks passed |
| SQ-BS-02 | FAIL | boot log has no sky_access line, but 0 dirt after 6 rounds of 256 fire blocks on grass (dirt count n=0); growth fire_burns_grass_block (block_tick, 5 percent) never fired. Product or odds: about 6 expected at default randomTickSpeed |
| SQ-BS-03 | PASS | 4 checks passed |
| SQ-BS-04 | FAIL | with 16 failed recipes (limit under 10): 16 Error parsing dramaticdoors:tall_*_door (andesite_casing, 12 bop woods, brass_casing, copper_casing, fleshkin, stripped_bamboo) and 17 Failed to parse dramaticdoors:short_*_door[stonecutting] (the same plus quark_blossom); the regex `with \d` also missed 16, fixed to `\d+` |
| SQ-BS-05 | PASS | 23 checks passed |
| SQ-BS-21 | PASS | reading C1: placed by hand all three count the fuse with tick=true and fire; the reloaded set counts the same; unload itself not confirmed (`execute if loaded` is not 1.19.2); command fixed, rerun queued |
| SQ-BS-22 | BATCH-FAULT | reading C2: popcorn + salt gives no recipe in both orders, garlic gives creativedelight:shapeless/flavor/garlic, bread + salt also no recipe; popcorn has no salt:can_be_salted; count regex [zc3] fixed to [c3]; rerun queued |
| SQ-BS-23 | PASS | reading C3: all four pigs lost 7 hp (40 to 33) at t=18; none sank into the pile |
| SQ-BS-24 | PASS | reading C4: the centered and the open-field cows bob (-59.75 to -57.914, 16 ticks, from t=162); the border cow and the calf do not |
| SQ-BS-26 | PASS | reading C6: 6 of 24 pieces vanish 0.4 to 0.6 blocks from the TNT at t=123-124, 15 stop at 11.4 to 12.3, 3 remain |
| SQ-BS-31 | PASS | reading C11: the placed copper door has both halves, visible=true closed, false open (Create sliding door), shape like the iron door |
| SQ-BS-33 | PASS | reading C13: both sleeping villagers keep one position and motion for 200 ticks: the server is still |
| SQ-WGE-00 | FAIL | harness ALL PASS, JSON_OK, DIFFS_EMPTY; changelog lint 0 errors, 5 warnings in unreleased.md (bullets over 300 characters, lines 32, 112, 126, 138, 142): a doc item |
| SQ-FTH-36 | FAIL | conversions pass (f36z, f36h Humanoid, f36c Animal, f36k Pincher, names kept; player-killed villager and Overworld villager leave no Humanoid); drops fail: items line `items=- stacks=0` at the cow cell, no item within 14 blocks of the Heap cell row except 5 at x -42 to -39; a chicken always drops 1 raw chicken, none near x -28.5. Same as r1203a. Suspect `conversion/DeathConversion.java` |
| SQ-BS-21b | PASS | C1: generated cannon at -1481 67 -1534 stayed unlit (6 reads); flint and steel gave firing=true, fuse 0.000, tick=false for 6 s; after the by-hand block tick fuse 6, 26, 46, then fired (firing=false). Lost first tick on a structure block proven |
| SQ-BS-27 | PASS | C7: spawned=4 -> 0 after the player left; scp_6103 and scp_6107 gone reason=DISCARDED (no UNLOADED_TO_CHUNK); 2 of 4 gone lines missing from a probe error (zz_zpth_probe.js#77) |
| SQ-BS-29 | PASS | C9: water at 1706 62 1448 with no random tick (snow neighbors), no ice in any read: placed by the drift, not melted after it |
| FBB-13 | PASS | crystals 3974, thin ice 2797 (358 beside water, lids 2 deep 84, 3 deep 1), stray natspawn 8/2/3, 0 ERROR lines; snow_layer (EX-14) not counted; lid depth for the owner |
| SQ-EFB-09 | PASS | foreign 0 in snow, badlands (+2 excepted), volcanic (+1 excepted); badlands bases grass, dirt, podzol; C8: watchtower base_earth grass 214 + podzol 11 (225 cols, earth-fill 224 earth), jungle outpost grass 249, moss 68, dirt 65, no ground-match line names either start; lag 01:13 to 01:21 changed no line |
| SQ-WGE-01b | PASS | R10: nearest shadowlands 2447, 1565, 32, 1357 blocks (limit 3000); crystal peaks and void barrens found; End share sample (12 to 20 %) not measurable, owner or SQ-WG30-E03 |

Counts, all 8 steps: PASS 19, FAIL 6, BATCH-FAULT 4 (29 rows).

Batch fixes (BF-FIX): SQ-FTH-64d (`tools/scratch_query/batches/r1201d/rows/FTH.qb`), SQ-PS15-15, SQ-SHB-52, SQ-BS-21, SQ-BS-22, SQ-BS-04 regex (`tools/scratch_query/batches/r1217/server_a.qb`).
