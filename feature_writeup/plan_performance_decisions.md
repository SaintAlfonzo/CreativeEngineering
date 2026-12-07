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

## D5 Second sleeper's hitbox side (`room-for-two-fork #2`)

Upstream grows a sleeping villager's clickable box toward slot 0's side even when it lies in slot 1, so the box sits
over the empty half. The fork moves it to the side the villager is drawn on (built so, 2026-12-06).

- a. Drawn side, as built (rec)
- b. Exactly as upstream

Answer:

## D6 Distance guards for couples (`room-for-two-fork #5`)

Agent guards, not rulings: partner beds more than 48 blocks apart are never shared; a player's spawn bed more than 128
blocks from the spouse's own bed is never used (a failed walk makes MCA drop the villager's home).

- a. Keep 48 and 128 as built (rec)
- b. Other values (say which)

Answer:

## D7 Second sleeper clicks the taken side (`room-for-two-fork #3`)

- a. The second sleeper gets the free side, as built (rec)
- b. The first sleeper moves over

Answer:

## D8 More than two in a bed (`room-for-two-fork #3`)

Third and later sleepers keep upstream's extra rows, so players can pile into one bed.

- a. Cap a bed at two sleepers (rec)
- b. Keep upstream's rows, as built

Answer:
