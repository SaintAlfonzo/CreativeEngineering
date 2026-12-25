<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-24 (r1225): the 1.4.0 setup plan

Rows of [plan_1.4.0_setup.md](../plan_1.4.0_setup.md) (owner, 2026-12-24: throwaway servers, clients and dumps, one game at
a time, unattended). New rows: `tools/scratch_query/batches/r1225/`. Distant Horizons is off except where a row needs it.

## 1. Runs

| Run | What | Result |
|---|---|---|
| r1225a | Baseline dumps on a client and a server before the code moves | 766 files in `perf/baselines/pack-2026-12-24`; `dumpclimatecaves` needs a normal world, not the flat test world |
| r1225b | Step 1 and 2 rows, server | 9 PASS, SQ-LW-01 FAIL (fixed, rerun), SQ-FCB-01 and SQ-TX-25 batch faults (fixed, rerun) |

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
