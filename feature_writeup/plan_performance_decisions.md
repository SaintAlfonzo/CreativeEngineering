<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Performance stress: open decisions

**Type:** decisions doc for [plan_performance.md](plan_performance.md). Only questions still waiting on the owner.

Answer by id in chat ("D1 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

## D11: chunk waits when players move (`performance-and-server #40`)

Four bots at 10 blocks/s, or one at elytra speed, push the average tick over 50 ms: the server thread waits on chunk
generation inside Immersive Portals' collision redirect and Cloud Storage's sky mob spawner (single ticks up to 6 s).
Evidence: `perf/reports/r2m_strs35x4.md`.

- A. Fix mixin in our jars that makes the Immersive Portals redirect skip unloaded chunks as vanilla does, plus the Cloud Storage spawner's far-position lookup skipping unloaded chunks. (Recommended: removes the cause, no gameplay change.)
- B. Config only (Immersive Portals and Cloud Storage options), if the options exist; weaker, may not cover the redirect.
- C. Pregeneration around spawn and a player speed cap; does not help exploration.
- D. Accept as is.

Answer:

## D12: Distant Horizons rerun and the four early ramp faults

STRS-01 and -04 need running again to confirm PFR-20 stopped the heap growth (about 30 min of server time, coordinated
with the other perf session under PFR-8). Separately, STRS-11, -12, -19 and -23 fault before 4x their round 1 caps
(x128, x32, x128, x64).

- A. Rerun STRS-01 and -04 next free server slot; leave the four ramp faults as recorded ceilings. (Recommended.)
- B. Rerun, and also open a fix row per faulting ramp.
- C. Skip the rerun and trust the config change.

Answer:
