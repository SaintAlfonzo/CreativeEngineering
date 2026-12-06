<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Dated fixes: open decisions

**Type:** decisions doc for [plan_dated_fixes.md](plan_dated_fixes.md). Only questions still waiting on the owner.

Answer by id in chat ("DF1 rec, DF3 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes. Every recommendation is an
agent proposal.

Open questions from the r1206 scratch run (2026-12-06); findings in [plan_dated_fixes.md](plan_dated_fixes.md) 3.5.

- **DF14** Beach salt patches lie on Hearth and Harvest's placed rock salt block, not The Salt's raw rock salt block
  (`seasoning #31`, SQ-SALT-04). Rec: is the H&H block the merge survivor (then the test and item_merges.md change),
  or should the patch place `salt:raw_rock_salt_block` (then a fix)? Answer:
- **DF15** The Blazing Apple gives Fire Resistance I; the Hostile Delight writeup says II (`hostile-delight #6`,
  SQ-W2FP-06, also r1204e5). Rec: keep I (Fire Resistance has no second level) and fix the doc. Answer:
- **DF16** A Fire Resistance bot walks through lava as fast as through water (`item-physics #20`, SQ-IP-49). Rec: check
  on a client first (a bot on the floor may not take the lava branch), then fix if it holds. Answer:
- **DF17** Should soap leave Botania mystical flowers alone, as DY-12 says (`dyeing #9`, SQ-W2G-09)? Rec: yes, add them
  to the soap exclusion the dye fix used. Answer:
- **DF18** `/dumpall` still holds one tick for 27.5 s (conversion on the tick; `server-stability #5`). Rec: accept for a
  dev command, or move the conversion off the tick too? Answer:

## For you to do

- `process #11`: run `/dumpall` in your game; three tests compare against a list from 2026-11-17.
- Looks in game: section 3.2 of the plan.

## Asked in another doc

Only the owner looks B-1 to B-8 in [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md) are open there; REL-1, R4-3 to R4-6,
SR-D3, SR-D4, CR-D3, T-OJ6 and CR-D2 are answered (2026-12-05) and no longer listed in it.
