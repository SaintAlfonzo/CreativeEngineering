<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2027-01-02 (r0102): 1.4.0 follow-up

Steps 5 and 6 of [plan_1.4.0_followup.md](../plan_1.4.0_followup.md). Batches: `tools/scratch_query/batches/r0102/`. Results:
`perf/runs/r0102/<boot>_res/`. Owner request 2027-01-02: throwaway servers and clients without asking, unattended. No perf session: short
targeted boots. Jars: the 15 installed 2027-01-02 03:41 (stamp `a86bb3b14.2701020341`).

## 1. Boots

| Boot | File | What it is | Rows |
|---|---|---|---|
| S | `fu_server.qb` | server, new superflat, installed jars only | SQ-UPG-17, HTD-08, SQ-RPI-113, LOOT-26 |
| K1 | `fu_client.qb` section 1 | client, full pack, capture world | CQ-PNE-12, JC-40, JC-42, CB-12, ATM-86, CQ-RPI-135 |
| K2 | `fu_client.qb` section 2 | client with the creative menu on | JC-43 |

## 2. Verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-UPG-17 | PASS | Creative Common 1.4.0 and Raspberry Pie 1.1.0, one jar each; no failed mixin, no missing dependency; no error line that r0101 did not have; both new Creative Loot mixins are in their classes |
| HTD-08 | PASS | stands: Awkward + Fugu Slice -> Dioxiding, splash and lingering follow; the fillet's bottle stays Awkward; Poison II + slice -> Toxin |
| SQ-RPI-113 | PASS | Fermented Spider Eye: diversity 1.0909, stack 64, counted; Dragon Brew: drink, not counted; apple and hot cocoa as controls |
| LOOT-26 | PASS (half) | 12 eyes thrown, 12 dropped back, none lost; the throw toward a stronghold in reach stays for play |

## 3. Run notes

- 03:49 S up, 273 error lines, the same set as r0101 B3.
- SQ-UPG-17 and SQ-RPI-113 failed first on the probe (Rhino: `const` inside a `try` block is "redeclared" on the second call; `var` fixed it,
  `/reload`), rerun PASS in `s2_res`.
