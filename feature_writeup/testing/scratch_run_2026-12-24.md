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
