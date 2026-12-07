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

## D9 Distant Horizons server memory (`performance-and-server #33`)

r1206pr reran STRS-01 and -04 with server generation off (PFR-9): heap still grows about 20 KB per generated chunk
(was 40 to 50 KB) and does not drain after idle; JFR old-object samples point at Distant Horizons' server-side LOD
building (real-time updates, sync on load), not its world generation
([scratch_run_2026-12-06d.md](testing/scratch_run_2026-12-06d.md) 1).

- a. Turn off server-side LOD building too (real-time updates and sync on load), keep the mod on the server; rerun
  STRS-01 and -04 (rec)
- b. Make Distant Horizons client-only (drop it from the server jar set)
- c. Keep as is; heap growth accepted

Answer:

## D10 "Spawn bed" for a player's spouse (PFR-16, `room-for-two-fork #5`)

r1206pr SQ-RFT-07: lying down in a bed sets the player's spawn there, so while the player sleeps the "farther than 48
blocks, use the spawn bed" case cannot happen in normal play; it applies only while the player is awake.

- a. Keep PFR-16 as built (the spawn bed is wherever the spawn is now) (rec)
- b. The spouse remembers the bed the spawn was in before the player lay down elsewhere

Answer:
