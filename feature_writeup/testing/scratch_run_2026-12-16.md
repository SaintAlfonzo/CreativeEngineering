<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch run 2026-12-16 (r1216)

Owner request 2026-12-16: build the open work of four plans and scratch test it on throwaway servers and clients. Plans:
[Pets](../plan_pet_overhaul.md), [Oxidation](../old_plans_need_execute/plan_creative_oxidation.md),
[Atmosphere](../plan_creative_atmosphere.md), [scratchpad notes 2026-12-14](../plan_scratchpad_1214.md). Results are in
`perf/runs/r1216*`, shots in `test_captures/judgement/`. Looks for the owner: [user_checks.md](user_checks.md), section
"Looks of the 2026-12-16 run".

## 1. Batches

| Batch | Plan | What |
|---|---|---|
| `r1216b` | bug rows | floodlight and valve models, distant ocean, menu keys, server bugs |
| `r1216p` | Pets | pet and friendly mob rules, capture client |
| `r1216o` | Oxidation | aging, drops, wax, recipes; client looks and JEI |
| `r1216e`, `r1216e2`, `r1216g` | Atmosphere | merged config, water, frost, dust, rooms, clothing; client looks |
| `r1216m` | scratchpad notes | portals, gear, crops, mobs, tooltips; client looks |

Older Testing rows ran with them: `r1206cs` (CSW, SRM-40), `r1211` (CSW), `r1212L` (OXD-48 to -50).

## 2. Faults found and fixed

- Product: landing on an icicle broke the whole column (each piece that dropped counted as a new landing). Now one segment per landing.
- Product: the Warmed and Chilled texts named a room where only a Hearth was near. Texts corrected.
- Rows: the client `look` step takes the eye height, so rows that gave the floor height put the player inside the floor
  (CQ-ATM-01 to -04, CQ-CSW-248, -249, CQ-GT-10); fills in chunks that were not loaded (CQ-NP-14, CQ-INT-38); a cut wire
  command (CQ-NB-04); the camera key without Shift (CQ-ATM-04, CQ-CSW-248, -249); biome searches in a flat world (CQ-ATM-06, CQ-CSW-250).
- Rows, server: crows vanish with `spawn-animals=false`; a natural storm after the staged one (SRM-40); fall height measured to the pile's
  top (SQ-ATM-23).

## 3. Environment

- One game at a time, 6 GB client heap. With 4 GB the client ran out of heap while it opened the world with Distant Horizons.
