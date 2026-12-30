<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers: open decisions

**Type:** decisions doc for [plan_1.4.0_leftovers.md](plan_1.4.0_leftovers.md). Only questions still waiting on the
owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

No question blocks a step (2026-12-29); rulings are L2 to L40 in the plan. This file stays for reuse.

## Open, blocks nothing

| Id | Row | Question | Options | Answer |
|---|---|---|---|---|
| LD6 | Remove Create: Gravity (L37), [report](investigations_1.4.0/create_gravity_removal.md) | Its rules are already done by Creative Atmosphere, but 7 low gravity rules for items, arrows, TNT and boats load only while the mod is there. Remove it? | **In 1.4.0 (rec):** about 10 lines in Creative Atmosphere, then the jar goes; one more End test. After 1.4.0. Keep it. Cost of removing: with void air switched off in the config, the End has no air rule at all | |

## Agent defaults waiting on the owner (more detail was asked for)

- `dishes/jams #3`: the Mulberry Bread can becomes Canned Bread (10 / 12 per serving, was 18 / 14.4), because the pack has no can
  for Bread with Jam.
- `ports/fungiport #2`: six Fungi foods just outside the value bands of their type keep their values: Cleaned Cap 4 hunger (band 1
  to 3), Truffle 6 (1 to 3), Truffle Slice 0.2 saturation (0.3 to 0.4), Inky Caps Salad 0.75 saturation (0.5 to 0.7), Truffle Ice
  Cream 7 hunger (1 to 6), Truffle Pasta 15 hunger (10 to 14).
- `food-tuning #91`: a removed food a player ate before its removal stays in the eaten list and still counts there; only the uneaten
  list drops removed foods.
