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
