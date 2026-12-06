<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Worldgen snow drifts plan (2026-12-02)

> **Closed 2026-12-04:** this plan is merged into [plan_cold_sweat.md](../plan_cold_sweat.md) (section 6). Kept for history.

**Status: Pinned** (owner, 2026-12-02): nothing here is built until unpinned. Part of Creative Worldgen ([creative_worldgen.md](../creative_worldgen.md)).

**Type:** small plan ([layout.md](../todo/layout.md) type b). Execution status only: no row text, no design. Each step names
its TODO row ids; what a row changes and why is in the row and its writeup.

Rows: `python3 tools/todo.py find --plan plan_creative_worldgen_snow.md`. Design doc: [design_creative_worldgen_snow.md](design_creative_worldgen_snow.md).

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `biomes #18`, `biomes #19`, `biomes #20` | agent | no | not run | pinned; then `blockrunner #26` (pile depth rule, plan_1.3.1.md section 10) |
| 2 | `biomes #18` (size and rarity eval with the debug glass option) | owner | no | not run | step 1 |

## Run log
