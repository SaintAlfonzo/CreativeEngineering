<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Performance stress: open decisions

**Type:** decisions doc for [plan_performance.md](plan_performance.md). Only questions still waiting on the owner.

Answer by id in chat ("D1 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

## D4 Long soak length (`performance-and-server #38`)

Pinned by the owner for a later session (2026-12-06). The row says 6 to 8 h of mixed load with a restart under load.

- a. 6 h, restart under load at 5 h (rec)
- b. 8 h, restart at 6 h
- c. 4 h, restart at 3 h

Answer:
