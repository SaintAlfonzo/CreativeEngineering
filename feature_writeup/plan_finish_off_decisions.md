<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Finish-off plan (1.4.0): open decisions

**Type:** decisions doc for [plan_finish_off.md](plan_finish_off.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

No open decisions on D5 (answered 2026-12-22, ruling R18 in the plan).

D6 (2026-12-22): the 2026-10-19 feature groups (inventory #5 to #41) are walked; every row but the ones the owner left empty on purpose has a version. Next: the remaining untriaged groups (the plan_ groups, Potions and brewing, Creative Compat Publish, Jars, Autumnity Port, Time system, tooling and publish rows); the walk-through has covered everything up to the 2026-10-24 features except those. Count: `python3 tools/todo.py find --version none --open`.

2026-12-23: D6 continued (ruling R20 in the plan); next is `raspberry-pie-publish #47`.
