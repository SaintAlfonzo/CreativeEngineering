<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 build: open decisions

**Type:** decisions doc for [plan_1.4.0_build.md](plan_1.4.0_build.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes. Every
recommendation is an agent proposal.

Left open by the investigation run (2026-12-27). Neither blocks a step; until answered the build does neither.

- **OB4, two blocks named Oven** (`ui/loadingtips #3`). The Cooking for Blockheads oven and the cooking oven share the
  name ([loading_tips.md](investigations_1.4.0/loading_tips.md) 7).
  - Rec: the Cooking for Blockheads one becomes Steel Oven, and its tip follows. Alternative: keep both names.
  - Answer:
- **OB5, shield tag housekeeping** (`gear/shields #4`). About 20 damage ids sit in no category tag or belong to a removed mod;
  no shield number changes ([shields_matrix.md](investigations_1.4.0/shields_matrix.md) choice 11). This one was not asked in the
  question round.
  - Rec: tag them and drop the ids of the removed mod, in the same edit as B87. Alternative: leave them.
  - Answer:

OB1 to OB3 are rulings B27 to B29 in the plan.
