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
| r1225w | One to three rows of every server test section, 10 boots, installed jars | see 6: 237 PASS, 22 outdated or faulty test rows, no pack fault; one start stopped by a KubeJS race, fixed (`performance-and-server #54`) |
| r1225j | Client: drink hunger icons and the portal scene without Distant Horizons | CQ-RPI-127 icons as asked (look), CQ-BUG-07 clean without Distant Horizons, see 5 |
| r1225x | The next rows of every server test section and the 22 reruns, 8 boots | see 7: 201 PASS, 17 outdated or dependent test rows, no pack fault |
| r1225y | Client: the portal with Distant Horizons on, then 151 client rows | CQ-BUG-07 clean, see 5; the wide list see 8 |
| r1225p | A client joined to a server: player settings questions, JEI pages | 4 rows, no failure, see 8 |
| r1225z | The next rows of every server test section and the reruns, 9 boots | see 9: 122 PASS, 9 test faults, no pack fault |
| r1225zr | Rows that need their own server settings, one or two per boot, and the reruns, 92 boots | see 10: 157 PASS, 6 FAIL (all fixed or rerun), 9 test faults |
| r1225zs | The reruns after the fixes, 21 boots | see 11: no pack fault, 6 test faults; 28 lost item replacements found and fixed (`performance-and-server #60`) |
| r1225zt | The corrected rows of r1225zs, 4 boots | see 12: 10 PASS, nothing else |
| r1225zu | Upgrade 1.2.02 -> current after the furniture fix | see 12: 5 PASS, 881 items replaced (853 before) |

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
| CQ-BUG-07 | crash fixed, look open | first run: client crash (SIGSEGV under `nglDrawElements`) at a Flint and Terrasteel portal with Distant Horizons on; an earlier pass was false, no portal was open. With the fix ([fixes_compat.md](../fixes_compat.md) 2.35) the client drew the portal for 60 s and lived. Open: Nether terrain is drawn outside the frame against the sky ; without Distant Horizons the scene is clean (r1225j, [picture](../../test_captures/judgement/qrun_r1225_dh_client_res/CQ-BUG-07_portal_no_dh.png)), so its distant terrain caused it. With the second fix (DhPortalPassMixin, 2.35) and Distant Horizons on, the client lived and no terrain is seen outside the frame (r1225y, [picture](../../test_captures/judgement/qrun_r1225_dh_client_res/CQ-BUG-07_portal.png)); owner look |
| CQ-PWG-69 | FAIL | a client without Power Grid could join a server that has it; fixed, see CQ-PWG-70 |
| CQ-PWG-70 | PASS | refused with "Channels [powergrid:presence] rejected their server side version number", no crash |
| CQ-TPF-34 | PASS | rerun with the probe corrected: a chunk of about 16 MB and papers of 3 MB and 6 MB arrive, no disconnect, no NBT write failure ([picture](../../test_captures/judgement/qrun_tpf_res/CQ-TPF-34_heavy_chunk.png)) |
| CQ-RLD-02 | FAIL | single player: 4069, 4796, 4772, 4663 MB over three reloads; no growth per reload, one old script load is kept once. Open: [agent note](../agent_notes/reload-memory-kept-by-startup-closures.md) |
| CQ-RPI-127 | owner look | Black Tea shows no icon row ([picture](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-RPI-127_no_hunger.png)), Dread Nog half a shank and no saturation row ([picture](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-RPI-127_shanks_only.png)), Rabbit Stew both rows ([picture](../../test_captures/judgement/qrun_r1225_setup_client_res/CQ-RPI-127_both_rows.png)) |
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

## 6. r1225w verdicts (wide server run)

259 rows: PASS 237, BATCH-FAULT 22, FAIL 0. The faulty rows are corrected and run again in r1225x.

PASS by test group: ABD 3, AV 1, BBQ 6, BBQF 3, BBQS 3, BBQW 3, BPT 1, BRA 2, BREED 1, CAL 2, CBM 2, CBS 1, CC12 1, CDB 3, CDFW 1, CDJ 1, CDJ4 3, CDS 3, CDV 1, CEN 4, CFR 1, CFS 1, CM 10, CMG 2, CMP 6, CMV 1, CP 2, CSI 1, CSN 2, CUP 2, DCM 2, DEP 3, DRK 1, EDL 1, EFX 3, ENC 1, FCK 3, FDI 1, FF 11, FFB 3, FFH 1, FO 6, FTH 4, GF31 3, GSH 2, HH 3, HOP 3, HR 2, HTD 1, IMS 1, JC 1, KT 3, LB 2, LGM 3, LOOT 2, MG 1, MND 1, MT 1, MXS 1, NCH 1, NDM 3, NS 1, NSM 1, OXD 3, PA 1, PF16 1, PJL 3, POT 2, PROC 3, PRV 1, PS 1, PS15 1, PS15B 1, PTH 1, RC 3, RFX 4, RM 1, ROLL 1, RPI 5, RPS 1, RW 2, SALT 2, SB31 1, SG 1, SHB 5, SLT 2, SMO 2, SNP 3, SPC 2, SPF 3, SRM 4, ST 1, STK 3, STL 2, SWL 1, SY 1, TL 1, TP 2, TPF 3, TSK 1, TX 2, TXQ 1, UC 1, VDF 2, VN 2, WC 3, WCT 1, WE 1.

| ID | Test fault |
|---|---|
| SQ-AR-01 | 8 listed blueprint recipes have no repeat, but rdetail noteblock matched nothing (id is note_block): command fixed in r1201d/rows/AR.qb, rerun queued |
| SQ-CAL-01 | stale fixed count (13) since the Elements merge; mixins applied, none failed: text fixed in r1201d/rows/CAL.qb, rerun queued |
| SQ-CCB-01 | the JEI tree was rebuilt (3700e0b45, plan_jei_order steps 1 and 2), the chainmail node is gone; 83 nodes defined once, 44 item tags, no creativecommon: tag |
| SQ-CMP-23 | MixinSwitches has 15 entries since performance-and-server #40, the row expected 11; all 15 are true |
| SQ-CSN-04 | the face slot became eyes and mouth (curios_slots.md, SQ-CSI-01 PASS r1225d); hands and feet are listed, the row expected face |
| SQ-EX-01 | the creativeengineering: camera bag remap was removed on purpose (owner, S16, plan_1.4.0_setup); the row wrote that id |
| SQ-FF-03 | other listed recipes use cheese, but _cooked_manual_only showed 40 of 119 and cut off broccoli, pasta with broccoli, truffle pasta, chicken creamy pasta: max=200 added to r1201d/rows/FF.qb, rerun queued |
| SQ-FO-18 | the dropped lamp holds 739 mB, the row took only 740 to 759; a lit lamp burns with server time |
| SQ-GSH-01 | stale relative count (now 11 fragment files, 57 entries, skipped 0): text fixed in r1201d/rows/GSH.qb, rerun queued |
| SQ-HOP-13 | one use, one durability, one age in the code; the second age is a random tick in the 8 s before the use (about 2 percent), the row now stops random ticks |
| SQ-IMS-01 | stale counts (327 pack, 4 registered vs 81 and 9; 81 also in r1224 and r1225b): text fixed in r1201d/rows/IMS.qb, rerun queued |
| SQ-FF-15 | the misc baked tag has 18 foods now (eight more: scones and a donut), all ten named ones are in it; the row fixed the count at 10 |
| SQ-LGM-01 | Large Meals is bundled in the Creative Delight jar since 0d642f2ab (releases #5), no upstream data pack any more; member loaded, SQ-LGM-11 to -13 pass |
| SQ-PF-01 | stale: not recorded names only deep: events, which are off by default (perf.md 3.8); text fixed in r1201d/rows/PF.qb, rerun queued |
| SQ-PFS-01 | a mod's supporter list download is refused (no network on the scratch server), the row rejected every exception; the join itself is clean |
| SQ-RFX-16 | 4 drop swaps now, 3 when the row was written; 28 pools, 2 only-drop rules, 0 gated off, 0 skipped as before |
| SQ-RFX-27 | the creativeengineering: camera bag remap was removed on purpose (owner, S16); the exposure_extras: id and the moobloom ids translate |
| SQ-TX-01 | the row force-loaded 0 4000 and then expected it unloaded; the verb list has cmd between states and tickwarp |
| SQ-FGD-00 | 12 mushroom rules now (9 in the row), 617 pairs in 12 tags, 0 rule features missing; row text not changed, FGD.qb has another session's uncommitted edits |
| SQ-HR-03 | counts are read at the end of the row, so Test passed == 1 and == 2 cannot both hold; the bush gave nothing at age 2 and 3 raspberries at age 3 |
| SQ-NCH-01 | furnace Items set by setblock NBT: CookTimeTotal 0, coal burns and dust never smelts; row fixed to item replace |
| SQ-ENC-04 | all three reads are the same level 1 offers: merge Offers:{} is a no-op, levels 3 and 5 never built; row fixed to one villager per level |

Notes:
- SQ-DCM-02: 33809 recipes on the server against 33831 in the client dump of 2026-12-24 21:49. All 23 missing ids are explained: 10 are removed on
  purpose since 452ab92e5, 12 are JEED pages of the Xaero maps and 1 is Create Questing (mods a server does not have). The syrup
  recipe has a new id. `/reload` and a start
  give the same script counts.
- Step 10 stopped once at "Failed to load datapacks" and started on the second try: [fixes_compat.md](../fixes_compat.md) 2.36.
- SQ-FGD-00 expects 9 mushroom rules, the pack has 12; its file holds another session's open edits, so the row is not changed.
- `any_bricks` in the block dictionary named a tag that does not exist and had no use; removed.

## 7. r1225x verdicts (second wide server run)

218 rows in 8 boots: PASS 201, BATCH-FAULT 17, FAIL 0. The 22 rows corrected after r1225w all pass. The 17 faulty rows are corrected (SQ-RDB-06 is
retired) and run again in r1225z. All 8 starts were clean (FX-55).

PASS by test group: ABD 2, AR 1, BBQ 2, BBQF 3, BREED 1, CAL 4, CBM 2, CC13 2, CCB 1, CDB 3, CDFL 1, CDFW 3, CDJ4 3, CDNS 1, CDS 1, CDV 1, CEN 1, CEQ 2, CFR 2, CM 9, CMP 4, CNG 2, CPP 1, CS2 2, CSI 1, CSN 2, DA 3, DEP 3, DM 1, DRK 2, EFX 1, ENC 1, EX 1, FCK 3, FDI 1, FF 14, FO 5, FTH 5, GAP 3, GSH 4, HH 2, HOP 4, HR 1, IMS 1, IP 2, JRFTL 1, KT 1, LGM 5, LOOT 1, MELT 2, NCH 1, NDM 2, NSM 2, OB 3, OXD 3, PF 1, PFS 1, PG 1, PJL 1, POT 2, PS15 3, PS15B 1, PTH 2, RCO 2, RE 4, RFX 7, ROLL 2, RPI 2, RW 4, SALT2 3, SHB 2, SMO 1, SPF 2, SRM 2, STK 1, STN 3, SY 3, TP 1, TPF 2, TX 4, VDF 3, VNG 1, VTD7 2, WC 1, WCT 2.

| ID | Test fault |
|---|---|
| SQ-CEN-05 | the row read the shrapnel count from the Compat config, it is in the Atmosphere config now; 24 pieces as configured |
| SQ-CEQ-01 | two tag sizes were from 2026-11-23; dragon_gear has 15 by its script comment, elytra_chestplates has the Tarantula Hawk Elytra |
| SQ-CM-33 | the JEI order rebuild dropped this tag, Storage Delight is a node of jei/order.js; all 230 blocks exist, the row now counts them |
| SQ-CNG-02 | 299 cans registered and tags fine; row asks servings NBT on full cans, which by design have none (cans.md); text fixed |
| SQ-FGD-02 | look-only row reads SQ-FGD-01.log, FGD-01 not in this bundle; @needs added |
| SQ-FGD-03 | look-only row reads SQ-FGD-01.log, FGD-01 not in this bundle; @needs added |
| SQ-FGD-04 | look-only row reads SQ-FGD-01.log, FGD-01 not in this bundle; @needs added |
| SQ-IP-20 | planks -59.75 is right with shipped thinnerBoundingBox=false; row expected -59.875; row fixed |
| SQ-PS15B-07 | young crops slow by growth stage since ruling S23 (stage 0: 3 percent), the row expected none |
| SQ-PTH-22 | young crops slow by growth stage since ruling S23 (budding age 1: 0.25 x 1.5/4 = 0.094), the row expected none |
| SQ-RDB-06 | the folder is gone since releases #5 and nothing reads it, row retired |
| SQ-RW-28 | rose wood is not registered since 2026-12-11, its id reads as the oak log, whose tags the row saw; the row now reads rubber_log |
| SQ-SG-03 | ran without SQ-SG-02, which sets up its patches; the next run takes both |
| SQ-TL-09 | 69 generators; row expected 63, plan_jei_order (3700e0b45) added generators; text fixed |
| SQ-TPF-12 | its area was not loaded: SQ-TPF-00 loads it and was not in this bundle; the row loads it itself now |
| SQ-TSK-03 | vines and treated stick come from SB31-01 and TSK-02, neither in this bundle; @needs added |
| SQ-WCT-04 | counts are read at the end of the row, so == 3 and == 5 cannot both hold; all five checks passed, the row now asks for 5 |

## 8. Client rows, wide run (r1225y) and joined client (r1225p)

Lists a (151 rows), b (36 rows on the fixed jars), h, i, j (reruns), then a client joined to a server (4 rows). Latest verdict
per row, 169 rows: PASS 39, LOOK 125 (no failure in the text checks, pictures wait for the owner), BATCH-FAULT 5, FAIL 0.

Found and fixed in this run, each seen fine in the rerun:

| Row | Fault | Fix |
|---|---|---|
| CQ-HH-102, CQ-AL-01 | The Intoxicating Drink label was gone from drinks without saturation | label code runs before the food rows (`brewin-port #4`) |
| CQ-JG-02, CQ-JG-04 | JEI lost the multiblock and villager pages on a client that joined a server | [fixes_compat.md](../fixes_compat.md) FX-56, FX-57 (`performance-and-server #55`) |
| CQ-BUG-08 | Altimeter icon black after a resource reload ([before and after](../../test_captures/judgement/qrun_r1225_icon_client_res/CQ-BUG-08_compare.png)) | [fixes_compat.md](../fixes_compat.md) FX-58 |
| CQ-RPI-07 | "1 foods age out of your diet" | singular text (`raspberry-pie-publish #59`) |
| CQ-PLU-07 | The restore question had no time for a copy saved in the same session, a button label ran over its edge ([now](../../test_captures/judgement/qrun_full2_res/CQ-PLU-06_restore_time.png)) | `releases #6` |

CQ-LR-03: Distant Horizons with a probe on the level's random source found no caller off its thread (`pack/server #8`).

Owner looks: 24 combined pictures `test_captures/judgement/r1225_looks/looks_01.jpg` to `looks_24.jpg`
([first](../../test_captures/judgement/r1225_looks/looks_01.jpg), [list of rows, pictures and questions](../../test_captures/judgement/r1225_looks/looks.csv)).
No picture, to be seen in play: CQ-CDFL-02, CQ-CSR-01, CQ-FTH-32, -35, -46, -50, -54, -55, -56, -63, CQ-GF31-01, -05, CQ-HTD-03, CQ-JC-02, -03, CQ-LTC-01, CQ-RW-23, CQ-SPC-01, CQ-UI-03, -04, CQ-WC-04.
CQ-FF-01 was not run (needs a normal world).

PASS by test group: AL 1, ATC 1, BBQ 1, BPT 2, BS 1, CC13 1, CGE 1, CMP 3, DCM 1, EFX 1, FBS 1, HH 1, IDS 1, LR 1, LTP 2, MELT 1, MIN 1, NM 1, OB 2, PF 1, PL 1, PNE 1, PSU 1, PT 1, R1210C 1, RFX 1, SPD 1, TT 2, UI 1, VH 2, WE 1, WGE 1.
LOOK by test group: ABD 1, AC 1, BOT 1, BS 1, BUG 1, CBA 1, CCB 2, CDFL 2, CDFO 1, CEQ 2, CGE 3, CMP 2, CPP 1, CS 1, CSN 1, CSR 1, DRK 1, EX 1, FBS 2, FCB 1, FO 1, FTH 8, GAP 1, GF31 3, HH 21, HOP 1, HR 1, HTD 1, IDS 4, JC 2, JG 3, KT 1, LB 1, LCA 4, LTC 1, MBX 1, MRD 1, MT 1, MXS 1, OAT 1, OXD 1, PLU 3, PRI 4, PS15B 2, PWG 4, RDB 1, RFX 2, RPI 3, RW 1, SINK 2, SPC 1, SY 1, TD 1, TSK 1, TSL 1, TTP 2, TX 3, UI 3, VH 1, WC 1, XAC 1, YMB 1.

| ID | Test fault |
|---|---|
| CQ-FBB-33b | needs a bare client with only Frostbitten Backport (its own launch L1/L4), ran on the full pack |
| CQ-FBB-35b | needs a bare client with only Frostbitten Backport (its own launch L1/L4), ran on the full pack |
| CQ-HH-104 | the player fell through the test platform (look height is the eye, not the feet); row corrected, rerun 2026-12-25 22:05: LOOK, walking 0.213 blocks per tick, charging the pitchfork 0.065; pictures on sheet looks_07 |
| CQ-JG-01 | row is for the port testing instance with another JEI version, not this client |
| CQ-TT-04 | needs paletteDemo = true before the boot, off in this client |

## 9. r1225z verdicts (third wide server run)

131 rows in 9 boots, all 9 starts clean: PASS 122, BATCH-FAULT 9, FAIL 0. The faulty rows are corrected and run again after r1225zr.

PASS by test group: BBQ 1, BBQ2 4, BJ 1, BOT 1, CBC 1, CDB 3, CDFW 3, CDM 1, CDM2 1, CDQ 1, CEN 1, CEQ 4, CM 4, CNG 1, CNS 2, CP 1, DD 1, ENM 3, FCK 4, FD 1, FF 3, FFH 1, FGD 8, FO 4, GAP 2, GLD 3, GLD2 1, GSH 1, HH 2, HOP 1, IP 2, JSL 1, LEM 1, LGM 2, NDM 1, OB 3, OXD 1, PS 1, PS15B 1, PTH 1, RD 2, RW 2, SALT2 4, SG 2, SLT 1, SPF 3, SSP 2, SWP 1, SY 1, TL 1, TP 1, TPF 5, TSK 1, TX 4, VDF 3, VNG 2, VP 1, VTD5 1, VTD6 1, VTDA 4, WCT 1.

| ID | Test fault |
|---|---|
| SQ-BJ-01 | jar lines ok (count 1, empty_mason_jar) but the rdetail jam_jar dump cannot show the four removed bottles; makes lines added |
| SQ-BJ-02 | sandwich lines ok, but no canned_goods:canned_bread recipe in the dump; rdetail canned_bread added |
| SQ-CDB-12 | makes lines do not print ingredients; rdetail canned_pickled_pickles added |
| SQ-CDFW-06 | grilledghast makes n=0: ghast line removed on purpose (hostile-delight #9); row stale, fixed. Other items have their lines |
| SQ-KT-21 | coasters 7 and 9 empty: hamburger and long_black_tea left the coaster tag 2026-12-24 (AL-93); row now uses cooked_rice and honey_jar |
| SQ-LGM-07 | no block state read after the 4th bowl (data get: not a block entity); state steps added |
| SQ-LGM-10 | 13 manual_only = 4/6/3 ok, but no line shows the assembly start item; rdetail steps added |
| SQ-TSK-03 | vine reverted and dropped tomatoes and seeds; the three axe loot commands mined air (Dropped 0 items): @needs SQ-SB31-01 did not run in this bundle, so no stick at -5 -60 30 |
| SQ-VDF-09 | noodle soup nourishment, bone broth none, _broth recipes and mhadjeb unknown all hold; the golden bar recipe ingredients are not printed by cdevtest makes, so honey has no evidence (row needs rdetail) |

## 10. r1225zr verdicts (rows with their own server settings, and reruns)

172 rows with a result in 92 boots: PASS 157, FAIL 6, BATCH-FAULT 9. Two boots never got ready and gave no result (SQ-UPG-01, -02, -03, -05, -08 and SQ-PROC-14: the older release's jars read one donor folder per mod, the setup had none; both setups fill them now), and one stopped at a planned crash test (SQ-SPFX-01b, -06 not reached). Every row below, the rows without a result and the rows near a fix run again in r1225zs.

Found beside the rows and fixed: script errors in small jar sets (smoothies without a berry mod, `creative-delight-members #10`; the Divine armor script without Immersive Armors, `performance-and-server #57`) and error lines when a map-selling villager had just loaded at server stop (`performance-and-server #58`).

PASS by test group: AC 3, CBA 6, CBB 4, CBC 3, CBO 4, CBP 4, CBW 1, CC 3, CC12 1, CC13 1, CCO 5, CDFL 3, CDFO 2, CDJ 2, CGE 7, CMP 4, CMV 2, CPP 1, CS 4, DEP 2, DNR 3, EFX 4, ENC 2, FCB 3, FCK 1, GFB 1, GSH 4, HCS 2, HH 7, IDS 1, IWF 1, MBX 5, MCL 1, MDP 1, MG 1, MRD 1, NDM 1, OXD 1, PS15 3, PS15B 3, PST 1, PTH 6, PWG 5, QN 1, RDB 1, RDX 4, RPI 1, RPS 5, SALT 1, SLK 1, SMO 1, SNP 3, SPD 4, SPF 1, SPFX 3, STC 2, TD 4, WO 4, WT 1.

| ID | Result | Cause and fix |
|---|---|---|
| SQ-CBW-02 | BATCH-FAULT | both beef uses answered use FAIL item and both knife uses PASS item: no beef reached a board, so filled=0 proves no cut; the kill line found no entity (row uses pbot use without a face) |
| SQ-CBW-03 | BATCH-FAULT | Quark's contributor download is refused offline and its trace holds the word Exception; the pie went onto the board, no block placed |
| SQ-CC-03 | FAIL | Creative Atmosphere loaded three Create and icicle mixins without checking for those mods: a warning per class in small jar sets, nothing breaks; the plugin now names the mods they need (`performance-and-server #57`) |
| SQ-CC12-02 | FAIL | same |
| SQ-CDFW-10 | BATCH-FAULT | stale key counts: this plan's step 2 removed 2 tool and 3 misc duplicate keys (103 and 224 now) |
| SQ-CGE-07 | BATCH-FAULT | stale startup order: Creative Engineering has a helper phase of its own since its split, the order is right |
| SQ-CIF-04 | FAIL | same |
| SQ-CIF-04b | FAIL | same |
| SQ-ENGM-03 | BATCH-FAULT | the prep slowed the shrapnel in creativecompat-common.toml; [shrapnel] moved to Creative Atmosphere (read from creativeelements-common.toml), so the pieces flew at full speed and were gone before the kill; prep file name fixed |
| SQ-PERFCFG-01 | BATCH-FAULT | the run's own jar drop removed Distant Horizons although the section asks for DH=1; rerun without the drop (prep_srv.sh leaves the jar out by default) |
| SQ-PS15-27b | BATCH-FAULT | Serene Seasons melted one of three open ice blocks (random column melt outside winter, not tied to randomTickSpeed); the ice now has a roof |
| SQ-PSF-02 | FAIL | one of 9 tomato vines was not at age 0 after the reset, most likely grown in between; the row now stops random ticks, the rerun decides |
| SQ-PTH-29 | FAIL | a hovering bee was lifted almost six blocks out of snow layers: the climb of sunk mobs never ended without gravity; hovering mobs now fly through (`blockrunner #45`). The fox half was the row: it started inside the snow |
| SQ-PWG-15 | BATCH-FAULT | the circuit of SQ-PWG-14 was not built, that row was not in the list; @needs added |
| SQ-SPFX-05 | BATCH-FAULT | Creative Worldgen carries the TerraBlender stub Biomes O' Plenty needs, the row took only Worldgen out; the boots without Creative Magic and Creative Equipment were fine |

## 11. r1225zs verdicts (reruns after the fixes)

The rows that failed or had a test fault in r1225z and r1225zr, on the fixed jars, 21 boots. No pack fault. No result: SQ-PROC-14 (needs the staged 1.4.0 payload: run it right after `build_deploy.py`), SQ-SPFX-01b and -06 (their boot did not start without Creative Worldgen, rerun in r1225zt).

Upgrade from 1.2.02 to the current files (SQ-UPG): nothing placed in the old world was lost. The log named 28 Handcrafted furniture items kept only as items (stairs, slabs and similar cuts of removed wood sets) that had lost their replacement; `tools/gen_block_cuts.py` gives them back (`performance-and-server #60`), checked again in r1225zu.

PASS by test group: BJ 2, CBO 1, CBW 2, CC 1, CC12 1, CDB 1, CDFW 2, CGE 1, CIF 2, CM 1, CWG 1, ENC 2, ENGM 1, KT 1, LGM 2, MIN 1, PERFCFG 1, PS15 1, PS15B 1, PSF 1, PTH 1, PWG 2, SPFX 3, UPG 5, VDF 1.

| ID | Test fault |
|---|---|
| SQ-FX-02 | first read 2 s after the summon found no villager yet, and the lag check counted the row's own terrain generation; the trade itself worked (pending map, search 1.8 s off the server thread, offer updated) |
| SQ-PERFCFG-02 | the row wanted 1 thread, the pack ships 3 since 1.3.0 (owner question Q5); the corrected check (values equal to the pack's file) passes on this boot's files, idle tick 4.908 ms, limit 5.5; no rerun needed |
| SQ-PS15B-11 | Serene Seasons melted the 7-layer snow block before the bot placed its layer (5 of 18 open snow blocks gone in 60 s, random column melt outside winter); the snow has a roof now. Sink depths follow the deep snow rules |
| SQ-PS15B-28 | the row holds the November full-layer rules; since deep snow (blockrunner #26) bare feet stand at half the pile (y -59.5, walk 0.81x in every part, as measured); superseded by BR-99 |
| SQ-SPFX-05 | the boots without Creative Magic and Creative Equipment pass; without Creative Worldgen the pack's own data files (creativeworldgen types) stop the registry load: performance-and-server #59, that boot left the row; rerun in r1225zt |
| SQ-TSK-03 | row not self-contained: SQ-TSK-02 (grows the vine) was not in the boot, so 'execute if block -10 -59 30 treated_stick' is Test failed; 3 axe loots gave 1 treated stick each. Row now grows its own vine; rerun |

## 12. r1225zt and r1225zu verdicts (last reruns)

r1225zt: the test faults of section 11 on the corrected rows, 4 boots, 10 of 10 rows PASS: BR-99, SQ-FX-02, SQ-PS15B-11, SQ-SPFX-01, SQ-SPFX-01b, SQ-SPFX-02, SQ-SPFX-03, SQ-SPFX-05, SQ-SPFX-06, SQ-TSK-03. The pack starts without Creative Magic and Creative Equipment, and without Immersive Portals and Portal Gun; without Creative Worldgen it does not (`performance-and-server #59`).

r1225zu: the upgrade from 1.2.02 to the current files again, with the furniture replacements in the jar: SQ-UPG-01, -02, -03, -05 and -08 PASS. 881 old items get their replacement (853 before) and no furniture item is missing. Still without one, as intended: items of removed mods (Witch Mobility, Dimensional Paintings), Display Delight's onion soup and three half-made enchanted golden soups.
