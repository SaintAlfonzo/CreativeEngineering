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
| K2 | `fu_client.qb` sections 1 and 2 | client with the creative menu on, Exposure of 03:58 (camera bag screen) | JC-40, JC-42, CB-12, JC-43 |
| K3 | `fu_client.qb` sections 1 and 2 | client with the creative menu on | JC-42, JC-43 |

## 2. Verdicts

| ID | Result | Evidence |
|---|---|---|
| SQ-UPG-17 | PASS | Creative Common 1.4.0 and Raspberry Pie 1.1.0, one jar each; no failed mixin, no missing dependency; no error line that r0101 did not have; both new Creative Loot mixins are in their classes |
| HTD-08 | PASS | stands: Awkward + Fugu Slice -> Dioxiding, splash and lingering follow; the fillet's bottle stays Awkward; Poison II + slice -> Toxin |
| SQ-RPI-113 | PASS | Fermented Spider Eye: diversity 1.0909, stack 64, counted; Dragon Brew: drink, not counted; apple and hot cocoa as controls |
| LOOT-26 | PASS (half) | 12 eyes thrown, 12 dropped back, none lost; the throw toward a stronghold in reach stays for play |
| CQ-PNE-12 | PASS | both Xaero files read false after the start |
| ATM-86 | PASS | bonus / plain 1.1250 on dirt (speed 0.100) and on smooth stone (0.125) |
| CQ-RPI-135 | checks PASS, look open | types Milk 0/12, Mixed 0/7, Warm 2/3; 8 and 6 columns; an agent saw no overlap |
| CB-12 | checks PASS, look open | K1 FAIL by eye (name plate repeated over the panel), fixed, K2: 5, 9 and 14 slots, none outside, no `solapplepie` picture loaded |
| JC-40 | checks PASS, look open | Awkward + slice -> potion, splash, lingering; gunpowder and dragon's breath steps; no recipe with the fillet |
| JC-42 | checks PASS, look open | 195 books of 80 enchantments, no gap, no split, none out of order; `#stockpile` lists four books |
| JC-43 | checks PASS, look open | the tab "Create Crafts & Additions" has 43 items, the Creative Generator is the fourth |

Left open: the five looks in [user_checks.md](user_checks.md) ("1.4.0 follow-up, run r0102"); for play LOOT-26 (first half), LOOT-27 and the
Fleet-Footed feel.

## 3. Run notes

- 03:49 S up, 273 error lines, the same set as r0101 B3.
- SQ-UPG-17 and SQ-RPI-113 failed first on the probe (Rhino: `const` inside a `try` block is "redeclared" on the second call; `var` fixed it,
  `/reload`), rerun PASS in `s2_res`.
- K1 03:52 to 03:58. CB-12: every number was right, the picture was not: the blank strip of the chest picture is the "Inventory" line, and the
  pack's GUI pack has a name plate there. Fixed in `CameraBagScreen`, built and installed 03:58.
- BF-FIX JC-42: JEI finds enchantment names only with `#`, and `#stockpile` also finds Stockpile Switch and Item Stockpile -> the check wants
  four books in a row at the end. The order check (no gap, no split) passed in all launches.
- BF-FIX JC-43: the tab's folder name is `extra`, not its language id -> matched by title.
- K3 04:05 to 04:08: JC-42 and JC-43, checks PASS. No game left running, RUNNER.md released.
