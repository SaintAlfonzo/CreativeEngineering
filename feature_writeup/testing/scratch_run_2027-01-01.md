<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2027-01-01 (r0101): 1.4.0 unattended run

Runs steps 4 to 6 of [plan_1.4.0_run.md](../plan_1.4.0_run.md). Batches: `tools/scratch_query/batches/r0101/`. Results: `perf/runs/r0101/<boot>_res/`.
Owner request 2027-01-01 (rulings U1 to U7 in the plan): throwaway servers and clients without asking, unattended. No perf session: short targeted
boots.

## 1. Boots

| Boot | Files | What it is | Rows |
|---|---|---|---|
| B1 | `s_build.qb` | server, new superflat, installed jars only (`NOSWAP=1`), while the code writer still builds | AE-37, MS-42 |
| B2 | `s_build.qb` `s_food.qb` `s_ui.qb` | server, new superflat, installed jars of 04:05 | POT-21, HUL-01, HUL-02, SQ-CN-13, LTP-48, LTP-51, LTP-78, GR-55, FGD-44, PLU-11, PLU-12, PB-26 |
| B3 | the four rows left of B2 | server, Creative Compat of 04:16 with the corrected corner mixin, villagers on | LTP-51, POT-21, HUL-01, SQ-CN-13 |
| K1 | `k_ui.qb` (section 1) `k_build.qb` `k_food.qb` | client, full pack, capture world | all rows of the three files |
| K2 | the same files, `k_food.qb` section 2 too | client, Creative Compat of 04:51 (tooltips) | the 21 rows that failed in K1, the 11 rows of section 2 |
| K3 | `k_diag.qb` `k_ui.qb` `k_food.qb` section 2 | client, Creative Delight of 05:11 (Kettle bar) | the 8 rows that failed in K2, four rows with new pictures, one diagnosis |
| D1 | `k_ui.qb` section 2 | client with Distant Horizons | CMP-98, CQ-PNE-10, CQ-PNE-11 |
| P1 | `p_ui.qb` | client joined to its own server | LTP-77, DY-43, CMP-130 |
| K4 | `k_ui.qb` `k_food.qb` section 2 | client, Creative Delight of 05:44 (Dioxide) | JO-28, JC-40, CQ-FDI-13, CQ-MJ-30 |
| D2 | `k_ui.qb` section 2 | client with Distant Horizons | CMP-98, CQ-PNE-11 |

## 2. Verdicts

| ID | Result | Evidence |
|---|---|---|
| AE-37 | PASS | full Faraday set: 0 damage from 15 electric hits, 3.12 from a cactus; three pieces: 3.6 to 8.64 from every electric hit |
| MS-42 | PASS | bush tick scheduled at midnight, not at noon; 256 bushes +0.32 ms per tick over 256 poppies (limit 1 ms) |
| HUL-02 | PASS | 46 conversions one for one, 4 block recipes left (aluminum, capitalism), no metal comes back from a hull |
| HUL-01 | PASS | B3: no room at the 33 points inside hulls and boilers, corners included, room at the 35 outside; 8 structure blocks; torch stays |
| POT-21 | PASS | B3: three flowers by place, taken place refuses, one back by hand, rose bush on top, all drops |
| SQ-CN-13 | PASS | B3: sounds per bite 0 1 0 0 1 (apple, full can, same can, open can, new can) |
| LTP-51 | PASS | B3: both zombies reached their villager |
| LTP-48, LTP-78, GR-55, FGD-44 | PASS | B2, every check matched |
| PLU-11, PLU-12, PB-26 | PASS | B2, offline checks; no real key, no network |

Client and pair rows, newest boot of each (every check and its value: `perf/runs/r0101/<boot>_res/verdicts/`):

| Result | Rows |
|---|---|
| PASS (35) | BR-114 (K3), CMP-128 (K3), CQ-CMP-88 (K1), CQ-CN-13 (K2), CQ-FF-24 (K1), CQ-FO-106 (K1), CQ-FO-107 (K1), CQ-FO-108 (K1), CQ-FO-109 (K2), CQ-KT-42 (K1), CQ-MG-71 (K1), CQ-PNE-01 (K1), CQ-PNE-10 (D1), CQ-PNE-11 (D2), CQ-RC-222 (K1), CQ-RC-223 (K2), CQ-RC-224 (K1), CQ-RC-225 (K1), CQ-RC-226 (K1), CQ-RC-227 (K2), CQ-RC-228 (K1), CQ-RW-38 (K1), CQ-VTD-92 (K2), DY-42 (K1), DY-43 (P1), GT-321 (K1), GT-322 (K1), HTD-51 (K1), JC-40 (K4), JC-41 (K2), LTP-72 (K2), LTP-73 (K1), LTP-74 (K2), LTP-75 (K1), LTP-77 (P1) |
| checks PASS, look open (37) | CMP-129 (K1), CMP-130 (P1), CMP-98 (D2), CQ-BBQ-57 (K2), CQ-CD-52 (K2), CQ-CMP-100 (K2), CQ-CMP-91 (K2), CQ-FDI-13 (K4), CQ-FGD-PLAY (K1), CQ-FO-110 (K2), CQ-FO-63 (K3), CQ-GR-58 (K1), CQ-HUL-01 (K1), CQ-KT-43 (K2), CQ-KT-44 (K2), CQ-MJ-29 (K2), CQ-MJ-30 (K4), CQ-MND-01 (K1), CQ-POT-16 (K1), CQ-RC-229 (K2), CQ-RPI-129 (K2), CQ-RPI-130 (K2), CQ-RPI-131 (K2), CQ-RPI-132 (K2), CQ-RPI-133 (K2), CQ-RPI-134 (K2), CQ-WCT-09 (K1), CQ-WGE-18 (K1), FF-37 (K3), GR-61 (K3), GT-320 (K1), JC-39 (K3), JO-28 (K4), KT-46 (K1), LTP-70 (K2), LTP-76 (K3), PB-25 (K3) |
| FAIL (0) | none |

Looks with their pictures: [user_checks.md](user_checks.md), "1.4.0 run r0101".

## 3. Run notes

- 2027-01-01 03:25: `perf/` cleaned (`perf/cleanup/2027-01-01_0322_all.csv`), 14 GB free. RUNNER.md claimed by this session.
- 2027-01-01 03:26 to 03:31: boot B1 (Done after 99 s), AE-37 and MS-42 PASS at the first run, server stopped and removed.
- 2027-01-01 04:06 to 04:15: boot B2, 8 of 12 PASS. HUL-01 FAIL, product fault: `WideBlockEdgeCollisionMixin` named `m_186411_` (the chunk
  lookup) instead of `computeNext`, so sloped corners had no collision and nothing said so; fixed (1afc0a309), Compat installed again.
- BF-FIX POT-21: the log prints NBT quotes escaped -> regex. BF-FIX SQ-CN-13: the probe's line is logged twice and `count` reads the whole
  row -> sounds per bite counted from the log (0 1 0 0 1 in B2 already). BF-FIX LTP-51: only the first file's server properties apply, and
  `spawn-npcs=false` discards villagers, so the zombies had no target -> `s_ui` comes first.
- 2027-01-01 04:16 to 04:21: boot B3, 4 of 4 PASS. No server row is left open. K1 started 04:21.
- 2027-01-01 04:21 to 04:47: boot K1, PASS 17, LOOK 17, FAIL 21 of 55. Product faults found and fixed: sack and safe tooltips hidden (LTP-74, Quark
  preview handler of Supplementaries), Dragon Egg (JC-41) and Slice of Blueberry Pie (CQ-RC-223) missing from JEI. `chain.sh` ran only section 1 of
  `k_food.qb`; section 2 went to K2.
- BF-FIX: the new probe met KubeJS bean names (`getTag`, `dimension`, overloads); CQ-RPI rows used `solrp carrot reset`; LTP-70 took its floor away in
  survival, so CMP-128 began with a dead player; CQ-FO-109 fell from the air; CQ-RC-227 and CQ-VTD-92 asked for the wrong JEI tab.
- 2027-01-01 04:53 to 05:11: boot K2. 24 of 32 settled. Product fault: JEI's recipe keys did nothing over the Kettle's fluid bar (JC-39), JEI 11.8 asks another
  method; fixed (866f79529). CMP-128 measured 0.176 on smooth stone instead of 0.125: two view rules overlap there, `food-tuning #94`; on plain
  ground the row holds.
- Looks settled from text: GT-322 (gear effects have no HUD icon by design), CQ-CMP-88 (the line above the hotbar read from the client), DY-42 (an unlit
  tinted campfire has plain logs).
- 2027-01-01 05:17 to 05:28: boot K3. CMP-128 and BR-114 PASS; JC-39, GR-61 and four rows with retaken pictures are looks. Product fault: two Dioxide
  brews still showed in JEI (JC-40); hidden (190fbf023).
- BF-FIX: JO-28 counted two books the pack shows only at their highest level as gaps (`jei-coverage #48`); CQ-FDI-13 turned one page instead of two;
  CQ-MJ-30 held the use key until the placed jar came back into the hand.
- 2027-01-01 05:28 to 05:35: boot D1 with Distant Horizons. CQ-PNE-10 PASS. BF-FIX CMP-98: the probe read the fog color off the render thread.
  BF-FIX CQ-PNE-11: it counted crash files older than the boot; its 20 reads were good.
- 2027-01-01 05:35 to 05:44: boot P1, client on its own server. LTP-77 and DY-43 PASS, CMP-130 is a look.
- 2027-01-01 05:53 to 05:57: boot K4. JC-40 PASS; JO-28, CQ-FDI-13 and CQ-MJ-30 pass their checks, looks open.
- 2027-01-01 05:57 to 06:03: boot D2. CQ-PNE-11 PASS, CMP-98 passes its checks, look open. No client row fails any more.
- 2027-01-01 06:04 to 06:30: dumps. The first two boots ran on a flat world (27 of 28; `--world r1225end` without `--world-src` replaced that
  throwaway world by a flat one, its dumps are kept in `perf/runs/r1225end`). The third, on a copy of `perf/runs/r1218c/world_b`: 28 of 28, 766
  files, installed in `kubejs/exported` and as baseline `pack-2027-01-01` (`perf/runs/r0101dump3`).
- 2027-01-01 06:31 to 06:48: all 71 generators on these dumps, each alone in a throwaway checkout: none crashes. 20 reports refreshed; the lists the
  game reads are unchanged, their differences are in [generator_lists.csv](../audits/2027-01-01/generator_lists.csv) (RN-D11).
- 2027-01-01 06:50 to 07:05: `check_all.py --full`: 147 run, 3 failures, fixed (Food Dictionary order rewritten, report of Rare Ice gone, expected
  counts of the structure catalog raised by the 12 wreck structures); rerun of the three passes. Run closed.
