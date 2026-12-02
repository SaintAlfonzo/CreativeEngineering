<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Combined plan: Creative Common

> **Status 2026-12-01: closed, merged into [plan_1.3.1.md](plan_1.3.1.md).** Content and open rows moved there (owner request, chat 2026-12-01); this file is kept for history.

Creative Common rows (effects, melting, the perf and JEI work, loading tips, shared helpers) from the closed plans below. Release gate checks: [plan_wave1_update.md](plan_wave1_update.md) section 2.

Written 2026-12-01 from the plan consolidation: every open row (Planned, In Progress, Bug, Pinned and Testing) of the closed plans below moved here by its `plan` field; the old plans carry a status note and are closed. Ledger: [plan_consolidation_2026-12-01.csv](plan_consolidation_2026-12-01.csv). Open owner decisions: [open_decisions_2026-12-01.md](open_decisions_2026-12-01.md) (section "Creative Common").

## 0. Rows (29 moved)

<!-- generated:status_index begin open_work sha1=02d14e40d8a7 -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 29 open TODO rows (Bug 1, Planned 3, In Progress 3, Testing 22), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `pack/server #25` | Bug | S~ P | Generated falling blocks fall on first tick |
| `gameplay/misc #18` | Planned | C P | Dreamcatcher: tooltip, placeable, sleep rewards |
| `performance-and-server #13` | Planned | C P | Persistent JEI tooltip and color search cache with staleness checks |
| `ui/names #11` | Planned | S C P | Wardrobe backpacks: rename, no slots tooltip, no storage |
| `food/seasoning #3` | In Progress | S C P | New seasonings |
| `largecontent/mod-additions #80` | In Progress | S C P | Packet Fixer and Debugify Reforged: open vanilla 1.19.2 bug fixes |
| `performance-and-server #12` | In Progress | C~ P | JEI start: tooltip scripts to Java, cheaper label hidden check and food pattern match, then measure |
| `cooking/kitchen #1` | Testing | S+ C P | Remainder buffer on pot, kettle, oven |
| `cooking/kitchen #3` | Testing | S+ C P | Remainder buffer WTHIT line "Holding: ..." |
| `cooking/kitchen #4` | Testing | S+ P | Duplicate bowl when popping into the buffer |
| `cooking/kitchen #13` | Testing | S+ C P | Short delay before the bowl pops into the buffer |
| `cooking/kitchen #14` | Testing | S+ C P | Oven overflow buffer loses bottles and buckets |
| `creative-common-publish #22` | Testing | CQ-CC13-02 | Salt Melt and the standard salt dust lack a 'usable on ice and snow' tooltip line |
| `creative-common-publish #24` | Testing | CQ-CC13-05 | Potion names missing from the Common jar |
| `dishes/meals #5` | Testing | SQ-FF-11 SQ-FF-12 SQ-FF-29 | Feasts |
| `farming/crops #24` | Testing | S P T | Better soils raise nether crop yield |
| `farming/crops #32` | Testing | S+ C P | Create spout gun wets farmland |
| `jei/jei-ordering #7` | Testing | C | Remove fishing rods and backpacks from JEI ordering |
| `largecontent/mod-additions #30` | Testing | S | Farmer's Structures cook house pool names |
| `pack/server #19` | Testing | S+ P | Biome tuner solve on every launch |
| `performance-and-server #9` | Testing | S+ C~ P | Faster world load: turn the Steam 'n' Rails data fixer off |
| `performance-and-server #10` | Testing | S+ P | eugene datapack ticks only while a boss, fake trader or llama quest exists |
| `performance-and-server #14` | Testing | P | Perf report in Markdown: ranked causes, slow-tick explanations, stack drill-down and run conditions |
| `performance-and-server #15` | Testing | S+ P | Perf detail levels and server tick hooks: random ticks, spawning, functions, scheduled ticks, event listeners, pathfinding |
| `performance-and-server #16` | Testing | S+ P | World generation and lighting profiling: stages, features, structures, noise functions, light engine |
| `performance-and-server #17` | Testing | C+ P | Client frame profiling: frame times, render stages, renderers, client listeners |
| `performance-and-server #18` | Testing | C~ S+ P | Loading profiling: record from launch, reload listeners, scripts, saved-data reads, JEI stages |
| `sweets #9` | Testing | SQ-SMO-06 SQ-SMO-07 CQ-SMO-08 | Brain freeze: cold foods eaten close together can freeze the player for 5 to 20 s with a blue action-bar message |
| `ui/loadingtips #5` | Testing | C | Tip ids, override packs, tips on every loading screen |
<!-- generated:status_index end open_work -->

## 1. Rows by origin plan

### From [plan_creative_tips.md](plan_creative_tips.md), [plan_loading_tips_screens.md](plan_loading_tips_screens.md)

| Id | Status | Change |
|---|---|---|
| `ui/loadingtips #5` | Testing | Tip ids, override packs, tips on every loading screen |

### From [plan_crop_yields_wave2.md](plan_crop_yields_wave2.md)

| Id | Status | Change |
|---|---|---|
| `farming/crops #24` | Testing | Better soils raise nether crop yield |

### From [plan_food_batch_1119.md](plan_food_batch_1119.md)

| Id | Status | Change |
|---|---|---|
| `dishes/meals #5` | Testing | Feasts |
| `food/seasoning #3` | In Progress | New seasonings |

### From [plan_hearth_crow_swap.md](plan_hearth_crow_swap.md)

| Id | Status | Change |
|---|---|---|
| `farming/crops #32` | Testing | Create spout gun wets farmland |
| `gameplay/misc #18` | Planned | Dreamcatcher: tooltip, placeable, sleep rewards |
| `ui/names #11` | Planned | Wardrobe backpacks: rename, no slots tooltip, no storage |

### From [plan_load_tick_perf.md](plan_load_tick_perf.md)

| Id | Status | Change |
|---|---|---|
| `performance-and-server #10` | Testing | eugene datapack ticks only while a boss, fake trader or llama quest exists |
| `performance-and-server #12` | In Progress | JEI start: tooltip scripts to Java, cheaper label hidden check and food pattern match, then measure |
| `performance-and-server #13` | Planned | Persistent JEI tooltip and color search cache with staleness checks |
| `performance-and-server #14` | Testing | Perf report in Markdown: ranked causes, slow-tick explanations, stack drill-down and run conditions |
| `performance-and-server #15` | Testing | Perf detail levels and server tick hooks: random ticks, spawning, functions, scheduled ticks, event  |
| `performance-and-server #16` | Testing | World generation and lighting profiling: stages, features, structures, noise functions, light engine |
| `performance-and-server #17` | Testing | Client frame profiling: frame times, render stages, renderers, client listeners |
| `performance-and-server #18` | Testing | Loading profiling: record from launch, reload listeners, scripts, saved-data reads, JEI stages |
| `performance-and-server #9` | Testing | Faster world load: turn the Steam 'n' Rails data fixer off |

### From [plan_remainder_buffer_old.md](plan_remainder_buffer_old.md)

| Id | Status | Change |
|---|---|---|
| `cooking/kitchen #1` | Testing | Remainder buffer on pot, kettle, oven |
| `cooking/kitchen #13` | Testing | Short delay before the bowl pops into the buffer |
| `cooking/kitchen #14` | Testing | Oven overflow buffer loses bottles and buckets |
| `cooking/kitchen #3` | Testing | Remainder buffer WTHIT line "Holding: ..." |
| `cooking/kitchen #4` | Testing | Duplicate bowl when popping into the buffer |

### From [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `largecontent/mod-additions #30` | Testing | Farmer's Structures cook house pool names |
| `largecontent/mod-additions #80` | In Progress | Packet Fixer and Debugify Reforged: open vanilla 1.19.2 bug fixes |
| `pack/server #19` | Testing | Biome tuner solve on every launch |
| `pack/server #25` | Bug | Generated falling blocks fall on first tick |

### From [plan_small_fixes_1116.md](plan_small_fixes_1116.md)

| Id | Status | Change |
|---|---|---|
| `jei/jei-ordering #7` | Testing | Remove fishing rods and backpacks from JEI ordering |

### From [plan_smoothies.md](plan_smoothies.md)

| Id | Status | Change |
|---|---|---|
| `sweets #9` | Testing | Brain freeze: cold foods eaten close together can freeze the player for 5 to 20 s with a blue action |

### From [plan_wave1_publish.md](plan_wave1_publish.md)

| Id | Status | Change |
|---|---|---|
| `creative-common-publish #22` | Testing | Salt Melt and the standard salt dust lack a 'usable on ice and snow' tooltip line |

### From [plan_wave1_rebuild.md](plan_wave1_rebuild.md)

| Id | Status | Change |
|---|---|---|
| `creative-common-publish #24` | Testing | Potion names missing from the Common jar |

## 2. History

- 2026-12-01: created by the plan consolidation (owner request, chat 2026-12-01); 29 rows moved.
