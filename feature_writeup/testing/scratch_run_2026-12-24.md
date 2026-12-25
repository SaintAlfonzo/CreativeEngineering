<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-24 (r1225): the 1.4.0 setup plan

Rows of [plan_1.4.0_setup.md](../plan_1.4.0_setup.md) (owner, 2026-12-24: throwaway servers, clients and dumps, one game at
a time, unattended). New rows: `tools/scratch_query/batches/r1225/`. Distant Horizons is off except where a row needs it.

## 1. Runs

| Run | What | Result |
|---|---|---|
| r1225a | Baseline dumps on a client and a server before the code moves | 766 files in `perf/baselines/pack-2026-12-24`; `dumpclimatecaves` needs a normal world, not the flat test world |
| r1225b | Step 1 and 2 rows, server | 9 PASS, SQ-LW-01 FAIL (fixed, rerun), SQ-FCB-01 and SQ-TX-25 batch faults (fixed, rerun) |
| r1225c | Steps 3 to 6, server, 22 boots | see 3; no pack fault except the `/reload` memory growth (SQ-RLD-01), fixed; test rows fixed and rerun in r1225d |
| r1225d | Reruns after the fixes, server, 7 boots | see 4; 10 of 11 PASS; SQ-RLD-01 no longer grew per `/reload`, one old load was still kept |
| r1225e, f, g | `/reload` memory: heap dump, two more holders found and fixed | SQ-RLD-01 PASS: 2171, 2232, 2232, 2232 MB (+61 MB once, then 0; r1225c: 2293, 2671, 3100, 3530); SQ-CSI-03 PASS with 1 finding |
| r1225c client | 8 lists, Distant Horizons off, then its own list with it on | see 5 |
| r1225h | Client reruns, Packet Fixer and Power Grid checks | see 5 |
| r1225idle, r1225strs | Idle tick time (G02), STRS-35 with 32 bots | idle mean 5.82 ms, p95 6.44 ms ([perf.md](../perf.md) 22); STRS-35 PASS: worst tick 109.9 ms, mean 30.7 ms, 16.3 TPS (2026-12-17: watchdog kill) |
| r1225i | Client reruns after the fixes, Distant Horizons list, Packet Fixer pair | see 5; one crash (CQ-BUG-07), fixed and rerun |

## 2. r1225b verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-LW-01 | FAIL | shell exit 1: ; shell exit 2: grep: logs/acknowledged.log: No such file or directory; shell exit 1: ; open look 1: the notes name one rule each; no error or crash line is among them |
| SQ-MELT-P1b | PASS | glacier 6.761 ms minus stone 6.513 ms = 0.25; exit JFR: 10 of 2410 server thread samples under Melting (0 after 22:31), none under ConfigValue.get |
| SQ-MELT-24 | PASS | boot 2: 'Could not set the block', flint refused, soul fire kept; boot 3 (false): setblock and flint fires both placed |
| SQ-PRV-06 | PASS | 2 checks passed |
| SQ-PS15B-15 | PASS | 7 checks passed |
| SQ-FCB-01 | BATCH-FAULT | reclassified from FAIL: agent 2026-12-24: rdetail has no part= option; row fixed, rerun; no line matches /immersiveengineering:ingot_electrum/; /(Unknown (item/block/block type/entity)/does not (have/accept)/Incorrect argument for command/Unknown or incomplete command/That position is not loaded/No player was found/no such bot/no such item/Invalid (block state/tag)/\[(zq/s5)\] (error/no player)/\[cdevtest\] .*(done=0/error=))/ matched: [24Dec2026 22:59:26.567] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.TestCtx/]: [cdevtest] verb=rdetail error="unknown option: part"; open look 1: rdetail inputs (taco onion or roasted bell pepper; stuffing baked potato or sweet potato; vinegar 3 apple mash + a mushroom, 3 organic mash, 2400 t; Caesar cabbage, tomato, cheese, bread, bowl); recipescan lists no recipe outputting a removed item; kelp cod xp 0.35 is not printed by zq (data only) |
| SQ-SMO-06 | PASS | 9 checks passed |
| SQ-SMO-07 | PASS | first player line without brain_freeze, 0:91 after the second ice cube with TicksFrozen 140, then no TicksFrozen and no brain_freeze |
| SQ-TX-13 | PASS | 4 checks passed |
| SQ-TX-24 | PASS | 5 checks passed |
| SQ-TX-25 | BATCH-FAULT | reclassified from FAIL: agent 2026-12-24: part= is a key of the output, not an option of rdetail; row fixed, rerun; no line matches /verb=rdetail .*container.*minecraft:glass_bottle/ |
| SQ-VN-10 | PASS | 5 checks passed |

Counts: PASS 9, BATCH-FAULT 2, FAIL 1

## 3. r1225c verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-LW-01 | PASS | 6 rule notes, one each, all under INFO; the 40 defineId lines are in acknowledged.log and not in latest.log; no error or crash line behind the notes |
| SQ-FCB-01 | PASS | rdetail: taco onion/roasted bell pepper, stuffing baked potato/baked sweet potato in a bowl, vinegar 3 apple mash + mushroom 2400 t, Caesar cabbage/tomato/cheese/bread/bowl; recipescan 226 references all inputs, no output |
| SQ-TX-25 | PASS | 4 checks passed |
| SQ-AE-34 | BATCH-FAULT | reclassified from FAIL: agent, 2026-12-24: the trident fell to the ground before its Motion was set (ravager at 100.0f); tool effect parts pass; row fixed (NoGravity), rerun; no line matches /"minecraft:mining_fatigue", (?:(?!forge:id).)*Amplifier: 1b/; open look 1: the second gearfx line: applied at most an eighth of applied + skipped (10 ticks between refreshes; a second a bot w ... |
| SQ-BR-110 | PASS | on/off 611.6/543.5 and 652.5/566.2 ns: +68 and +86 ns (13 and 15 %), inside 25 % or 100 ns; above the 20 to 40 ns run-to-run spread, so S23 goes back to the owner (decisions Q3); tick_field 384/403 is below the off case too, no reference |
| SQ-CMG-06 | BATCH-FAULT | reclassified from FAIL: agent, 2026-12-24: reject read the later obsidian uses; log shows no fire and Damage:0 on stone, dirt, netherrack; row fixed, rerun; /flint_and_terrasteel\S*Damage:1/ matched: [24Dec2026 23:42:02.102] [Server thread/INFO] [com.SaintAlfonzo.creativedevtools.test.TestCtx/]: [cdevtest] verb=use main=creativemagic:flint_and_terrasteel*1{Damage:1} off=minecraft ... |
| SQ-HCS-13 | PASS | 3 checks passed |
| SQ-PSF-10 | PASS | 7 checks passed |
| SQ-VN-23 | BATCH-FAULT | no Vinery house was placed: pool_config.json sets its weight back to 3; row fixed, rerun |
| SQ-VN-24 | PASS | logs 51 before and after, leaves 1926 before and after, 4130 random block ticks (27306 game ticks) |
| SQ-W2E-08 | PASS | 15 checks passed |
| SQ-W2G-01 | PASS | 10 checks passed |
| SQ-W2G-02 | BATCH-FAULT | reclassified from FAIL: agent, 2026-12-24: row expected Dark Fire on grass and stone; since S8 (owner, 2026-12-24) it lights obsidian and crying obsidian only; portal parts pass; row changed, rerun; no line matches /\] W2NPB floor_fire/; no line matches /\] W2NPB wall_fire\s*$/ |
| SQ-NP-02 | PASS | 4 checks passed |
| SQ-NP-03 | PASS | 2 checks passed |
| SQ-NP-06 | PASS | 5 checks passed |
| SQ-SMK-14 | BATCH-FAULT | reclassified from FAIL: agent, 2026-12-25: row lit Dark Fire on stone; obsidian and crying obsidian only since S8 (owner, 2026-12-24); row changed, rerun; no line matches /verb=use .*result=(CONSUME/SUCCESS)/; no line matches /verb=state pos=9018,-60,9010 state="?creativemagic:dark_fire/ |
| SQ-CMG-04 | PASS | 2 imm_ptl_core:nether_portal_new entities, portal block at 371 -60 300; Ender Storage, CEI machine and sculk recipes under creativemagic:; not covered here: a portal of an old save (new world) |
| SQ-ATM-81 | PASS | 14 checks passed |
| SQ-CPP-04 | PASS | 0 recipe parse errors, swiftness bottle gives minecraft:swiftness, 0 ERROR lines in the KubeJS server log (the 23 known ones are gone) |
| SQ-VN-11 | PASS | 2 checks passed |
| SQ-MND-18 | PASS | both execute lines Test passed, count 1 each: flower pot and gossypium |
| SQ-SALT2-02 | PASS | 3 Test passed; harvests 8, 5 and 3 salt dust |
| SQ-HH-1284 | PASS | 2 checks passed |
| SQ-HH-1285 | PASS | 3 Test passed in order: unlit level 3, lit level 2, level 1, 480 ticks each |
| SQ-HH-1286 | PASS | 1 check passed |
| SQ-HH-1287 | PASS | 2 checks passed |
| SQ-HH-1288 | PASS | 2 checks passed |
| SQ-CDNS-13 | PASS | 4 checks passed |
| SQ-NSM-10 | PASS | old exposure_extras: ids read back as exposureextras: with contents and dye; the client half (bag accepts camera equipment) is not covered here |
| SQ-CSI-01 | PASS | 17 slots in the bot's ForgeCaps: hands, eyes, mouth and feet beside back, belt, body, head, ring and the rest; no face |
| SQ-CSI-02 | BATCH-FAULT | reclassified from FAIL: agent, 2026-12-25: row id used twice, and the audit line is written at start, before the row's log; the line reads 17 slots, 7 asked for, 2 findings; now SQ-CSI-03, rerun; no line matches /\[curios-audit\] \d+ slots, ([6-9]/\d\d) asked for by the Creative mods, \d+ finding/; open look 1: rows/SQ-CSI-02.log: each finding names a real gap (a slot with no ite ... |
| SQ-LR-02 | PASS | 1 check passed |
| SQ-RLD-01 | FAIL | 2293, 2671, 3100, 3530 MB live: +378, +429, +430 MB per /reload; one more Rhino Context kept each time. Holder: NCH.forPack getters kept the _iePrunedFor event of the reload before (ServerEvents.highPriorityData -> forPack closure -> event -> old scope). Fixed, rerun |

Counts: PASS 27, BATCH-FAULT 6, FAIL 1

## 4. r1225d verdicts (reruns)

| ID | Result | Evidence |
|---|---|---|
| SQ-AE-34 | PASS | gearfx lines: applied 10 of 98, then 21 of 207, under one in eight; Invisibility 59 ticks and gone 4 s after; ravager Mining Fatigue II |
| SQ-CMG-06 | PASS | 4 checks passed |
| SQ-VN-23 | PASS | 5 checks passed |
| SQ-W2G-02 | PASS | 6 checks passed |
| SQ-SMK-14 | PASS | 2 checks passed |
| SQ-WG30-E01 | PASS | 345 footprint lines, all at limit 0.0; 2 too wet, both with more water than ground; no other start holds more water than ground |
| SQ-CSI-01 | PASS | 17 slots: hands, eyes, mouth, feet at 1 each beside head, back and the rest; no face |
| SQ-CSI-02 | PASS | the bot saved on boot 1 (no starter kit on boot 2) has hands, eyes, mouth, feet at 1 each, no face |
| SQ-CSI-03 | PASS | 17 slots, 7 asked for, 2 findings; lootr_shulker without a slot is real; the generic curio tag was a false alarm, removed from the audit (Creative Compat), next boot shows 1 finding |
| SQ-RLD-01 | FAIL | 2170, 2662, 2662, 2662 MB: no growth after the first reload (was 410 MB each); the first still keeps one old load, 492 MB |
| SQ-MELT-P2 | PASS | 86 checks passed |

Counts: PASS 10, FAIL 1

## 5. Client verdicts (r1225c, r1225h, r1225i)

| ID | Result | Evidence |
|---|---|---|
| CQ-PF-09 | PASS | JEI filter 11.31 s without the cache, 2.637 s with it; JEI start 8.776 s |
| CQ-PF-10, CQ-PF-11, CSW-40b | PASS | log checks |
| CQ-PF-12 | PASS | after a restart 24626 tooltips come from the file and 38 are made, filter 3.808 s (11.31 s without). First run failed: Packet Fixer and Rare Ice write their `.properties` files with a new date at each start, so the cache was never used; Creative Compat now compares them without comments and line order |
| CQ-BUG-06 | PASS | six End entries with Distant Horizons on, no crash, no hs_err file |
| CQ-BUG-07 | crash fixed, look open | first run: client crash (SIGSEGV under `nglDrawElements`) at a Flint and Terrasteel portal with Distant Horizons on; an earlier pass was false, no portal was open. With the fix ([fixes_compat.md](../fixes_compat.md) 2.35) the client drew the portal for 60 s and lived. Open: Nether terrain is drawn outside the frame against the sky ([picture](../../test_captures/judgement/qrun_r1225_dh_client_res/CQ-BUG-07_portal.png)); the same scene without Distant Horizons is queued (r1225j) |
| CQ-PWG-69 | FAIL | a client without Power Grid could join a server that has it; fixed, see CQ-PWG-70 |
| CQ-PWG-70 | PASS | refused with "Channels [powergrid:presence] rejected their server side version number", no crash |
| CQ-TPF-34 | BATCH-FAULT | both big papers arrived, no disconnect; the campfire chunk was small, the probe's strings were over the length one string may have; fixed, rerun queued |
| CQ-RLD-02 | FAIL | single player: 4069, 4796, 4772, 4663 MB over three reloads; no growth per reload, one old script load is kept once. Open: [agent note](../agent_notes/reload-memory-kept-by-startup-closures.md) |
| CQ-RPI-127 | BATCH-FAULT | JEI's `@` searches the mod's display name (`@respite` finds 26 items), `&` its id; the row used `@farmersrespite`; fixed, rerun queued |
| CQ-CDQ-01, CQ-PL-110, CQ-AL-06, CQ-VB-44, CQ-VH-02 | owner look | text checks pass |
| CQ-TI-38, CQ-BOT-10, CQ-BR-110, CQ-FAU-03, CQ-DDP-04, CQ-BOT-04, CQ-PJL-09, CQ-BR-04 | owner look | text checks pass |

Pictures for the owner:

- CQ-CDQ-01, hemp WTHIT with Growth off and on: [hemp_off](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-CDQ-01_hemp_off.png), [hemp_on](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-CDQ-01_hemp_on.png)
- CQ-PL-110, steam above the cups: [steam_a](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-PL-110_steam_a.png), [steam_b](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-PL-110_steam_b.png), [steam_c](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-PL-110_steam_c.png), [steam_d](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-PL-110_steam_d.png)
- CQ-AL-06, coaster and its WTHIT: [coaster_foods](../../test_captures/judgement/qrun_r1205_C2_alcohol_client_res/CQ-AL-06_coaster_foods.png), [coaster_foods_sneak](../../test_captures/judgement/qrun_r1205_C2_alcohol_client_res/CQ-AL-06_coaster_foods_sneak.png), [old_wine_on_coaster](../../test_captures/judgement/qrun_r1205_C2_alcohol_client_res/CQ-AL-06_old_wine_on_coaster.png), [wthit_coaster_3](../../test_captures/judgement/qrun_r1205_C2_alcohol_client_res/CQ-AL-06_wthit_coaster_3.png), [wthit_coaster_empty](../../test_captures/judgement/qrun_r1205_C2_alcohol_client_res/CQ-AL-06_wthit_coaster_empty.png), [wthit_coaster_put_away](../../test_captures/judgement/qrun_r1205_C2_alcohol_client_res/CQ-AL-06_wthit_coaster_put_away.png)
- CQ-VB-44, cask and press screens: [cask_gauge_hover](../../test_captures/judgement/qrun_r1205_C1_vinery_res/CQ-VB-44_cask_gauge_hover.png), [cask_open_for_transfer](../../test_captures/judgement/qrun_r1205_C1_vinery_res/CQ-VB-44_cask_open_for_transfer.png), [cask_red_wine](../../test_captures/judgement/qrun_r1205_C1_vinery_res/CQ-VB-44_cask_red_wine.png), [press_mashing](../../test_captures/judgement/qrun_r1205_C1_vinery_res/CQ-VB-44_press_mashing.png), [uses_red_juice](../../test_captures/judgement/qrun_r1205_C1_vinery_res/CQ-VB-44_uses_red_juice.png), [wine_aging_page](../../test_captures/judgement/qrun_r1205_C1_vinery_res/CQ-VB-44_wine_aging_page.png)
- CQ-VH-02, blood and eyestalk heaps: [heap_blocks](../../test_captures/judgement/qrun_r1201d_rows_VH_res/CQ-VH-02_heap_blocks.png)
- CQ-TI-38, bed clock while sleeping, four times of night: [t12600_1](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t12600_1.png), [t12600_2](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t12600_2.png), [t12600_3](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t12600_3.png), [t12600_4](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t12600_4.png), [t12600_5](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t12600_5.png), [t12600_6](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t12600_6.png), [t15000_1](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t15000_1.png), [t15000_2](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t15000_2.png), [t15000_3](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t15000_3.png), [t15000_4](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t15000_4.png), [t15000_5](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t15000_5.png), [t15000_6](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t15000_6.png), [t18000_1](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t18000_1.png), [t18000_2](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t18000_2.png), [t18000_3](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t18000_3.png), [t18000_4](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t18000_4.png), [t18000_5](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t18000_5.png), [t18000_6](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t18000_6.png), [t21500_1](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t21500_1.png), [t21500_2](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t21500_2.png), [t21500_3](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t21500_3.png), [t21500_4](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t21500_4.png), [t21500_5](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t21500_5.png), [t21500_6](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-TI-38_t21500_6.png)
- CQ-BOT-10, plant stages on end stone: [grown](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BOT-10_grown.png), [stage_a](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BOT-10_stage_a.png), [stage_b](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BOT-10_stage_b.png), [stage_c](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BOT-10_stage_c.png)
- CQ-BR-110, WTHIT walk speed of young crops: [carrots_0](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BR-110_carrots_0.png), [carrots_2](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BR-110_carrots_2.png), [carrots_7](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BR-110_carrots_7.png), [wheat_0](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BR-110_wheat_0.png), [wheat_1](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BR-110_wheat_1.png), [wheat_2](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BR-110_wheat_2.png), [wheat_3](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BR-110_wheat_3.png), [wheat_7](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-BR-110_wheat_7.png)
- CQ-FAU-03, faucets and hung skillets: [faucets_front](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-FAU-03_faucets_front.png), [faucets_side](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-FAU-03_faucets_side.png), [skillets_nw](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-FAU-03_skillets_nw.png), [skillets_se](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-FAU-03_skillets_se.png)
- CQ-DDP-04, plates and hot drinks: [chili_a](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-DDP-04_chili_a.png), [chili_b](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-DDP-04_chili_b.png), [cocoa_a](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-DDP-04_cocoa_a.png), [cocoa_b](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-DDP-04_cocoa_b.png), [plates](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-DDP-04_plates.png), [plates_a](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-DDP-04_plates_a.png), [plates_b](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-DDP-04_plates_b.png), [wthit_beef_stew](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-DDP-04_wthit_beef_stew.png)
- CQ-BOT-04, potted plants: [pots_later](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-BOT-04_pots_later.png), [pots_young](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-BOT-04_pots_young.png)
- CQ-PJL-09, jam, smoothie and corn item art: [jam_smoothie_art](../../test_captures/judgement/qrun_r1224_client_food_looks_res/CQ-PJL-09_jam_smoothie_art.png)
- CQ-BR-04, sunken seams between surfaces: [honey_center](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_honey_center.png), [mud_center](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_mud_center.png), [path_center](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_path_center.png), [slime_center](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_slime_center.png), [slime_honey_seam](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_slime_honey_seam.png), [wool_center](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_wool_center.png), [wool_edge](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_wool_edge.png), [wool_mud_seam](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_wool_mud_seam.png), [wool_path_seam](../../test_captures/judgement/qrun_r1205_C2_blockrunner_res/CQ-BR-04_wool_path_seam.png)
