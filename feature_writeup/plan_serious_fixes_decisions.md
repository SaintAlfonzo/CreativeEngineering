<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Serious fixes: open decisions

**Type:** decisions doc for [plan_serious_fixes.md](plan_serious_fixes.md). Only questions still waiting on the owner.
The moved rows' older questions (DF1 to DF7, BUG-D1, BUG-D2, BUG-D6, SR-D3) stay in
[plan_dated_fixes_decisions.md](plan_dated_fixes_decisions.md) and [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md).

Answer by id in chat ("SF-D1 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. The file is deleted when it is empty. Every recommendation is an agent
proposal.

## Blocks a fix

- **SF-D1** (`server-stability #3`, diagnosis D1): if the code that changes a chunk's data while it is saved turns out
  to be another mod's, how to fix it. Rec: a Creative Common safeguard that saves a copy of the chunk data, so no mod
  can break a save, plus a targeted fix of that mod's code. Alt: only the targeted fix of that mod. Answer:

## Only tests or docs (found by the row writers, 2026-12-04)

Each row was written to the code's behavior unless noted; answer "docs" (fix the writeup) or "code" (fix the game).

- **SF-D2** weeds: CR-16 (ripe weeds harvest to stage 0) vs CR-108 (right-click does nothing); rows follow CR-108. Answer:
- **SF-D3** TN-03: shrapnel spares the player who lit the TNT, but the ruling of 2026-10-29 says it hurts them
  (`gameplay/tnt-and-portal #2`); no row until answered. Answer:
- **SF-D4** wine on a coaster: AL-52 (placeable) vs AL-93 (not); rows follow AL-93. Answer:
- **SF-D5** flavors: FO-47, FO-57, BBQ-10 say hunger; `flavors.js` gives +2 saturation only (R3). Answer:
- **SF-D6** ROLL-02 (no Ancient Roll) vs D2 2026-10-31 (kept). Answer:
- **SF-D7** MB-59 and BM-08 test More Mooblooms and Baby Mobs as their own jars; both are nested in Creative
  Worldgen now. Retire them? Answer:
- **SF-D8** stale numbers, rows check the code: cellar aging x2.0 (doc x2.5), apple leaves 1 to 3 (doc 1 to 4), Canned
  Beef 3 servings (FO-15, -16, -21 say 2), Display Delight links 229 (PL-09 about 90), loot rules 6 / 187 tables (LT-02,
  LT-14 say 4 / 204), flower features 23 (FL-01 says 19), FGD 16 blocks (doc 17). Rec: fix the docs in the doc pass.
  Answer:
- **SF-D9** retire: FX-05 (excavation drill removed), CIC-23 (config is not synced, a server-only change cannot reach
  the client). Answer:
- **SF-D10** behavior to confirm in the next run: VB-12 (planted seeds may never grow leaves), NE-17 (golden egg drops
  as an item on a torch, flower or rail), VN-18 (about 30 % of placed leaves fruit; the test says never), CORN-09 (MCA
  villagers may not breed on corn), NP-06 (1x1 Smaller Nether Portals frame). Answer:

