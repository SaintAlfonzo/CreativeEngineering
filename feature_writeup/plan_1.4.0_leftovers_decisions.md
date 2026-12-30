<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers: open decisions

**Type:** decisions doc for [plan_1.4.0_leftovers.md](plan_1.4.0_leftovers.md). Only questions still waiting on the
owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

No question blocks a step (2026-12-29); rulings are L2 to L43 in the plan. This file stays for reuse.

## Open, blocks nothing

| Id | Row | Question | Options | Answer |
|---|---|---|---|---|
| LD6 | Remove Create: Gravity (L37), [report](investigations_1.4.0/create_gravity_removal.md) | Its rules are already done by Creative Atmosphere, but 7 low gravity rules for items, arrows, TNT and boats load only while the mod is there. Remove it? | **In 1.4.0 (rec):** about 10 lines in Creative Atmosphere, then the jar goes; one more End test. After 1.4.0. Keep it. Cost of removing: with void air switched off in the config, the End has no air rule at all | |

## Waiting for scope

- `dishes/jams #3` (L41): which cans merge into the one Canned Bread, golden and effect breads included or not. Nothing is built until
  it is answered.
