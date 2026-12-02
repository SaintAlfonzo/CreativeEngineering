<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Combined plan: Creative Compat

> **Status 2026-12-01: closed, merged into [plan_1.3.1.md](plan_1.3.1.md).** Content and open rows moved there (owner request, chat 2026-12-01); this file is kept for history.

Creative Compat rows (corpses, portals, layers and snow, golems, boats, standalone compat features) from the closed plans below. Release gate checks: [plan_wave1_update.md](plan_wave1_update.md) section 2.

Written 2026-12-01 from the plan consolidation: every open row (Planned, In Progress, Bug, Pinned and Testing) of the closed plans below moved here by its `plan` field; the old plans carry a status note and are closed. Ledger: [plan_consolidation_2026-12-01.csv](plan_consolidation_2026-12-01.csv). Open owner decisions: [open_decisions_2026-12-01.md](open_decisions_2026-12-01.md) (section "Creative Compat").

## 0. Rows (25 moved)

<!-- generated:status_index begin open_work sha1=6d3063a8743e -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 25 open TODO rows (Pinned 2, Testing 23), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `corpses #3` | Pinned | P | Work out ancient corpse loot tables (cave and ocean dead-player kits, tier check against loot_tiers.md) |
| `tooling/scratch-1115-follow-ups #2` | Pinned | C | Flint and Terrasteel portal crashes AMD clients |
| `corpses #1` | Testing | S+ C | Corpse decay on world time: skeleton after 7 days, empty corpse skeleton after 30 s and despawn after 5 min, shown armor follows contents (Creative Compat) |
| `corpses #2` | Testing | S C | Ancient corpses: skeletons on 3x3 flat cave floors (below y48, about 80% below y16) and ocean floors (cold and deep more common), about 1 per 32 chunks, loot rolled on first open (Creative Loot, only with Corpse loaded) |
| `corpses #4` | Testing | CQ-CMP-15 SQ-CMP-17 CQ-CMP-18 CQ-CMP-19 CQ-CMP-20 CQ-CMP-21 CQ-CMP-22 CQ-CMP-26 | Cosmetic armor and curios go into the corpse; corpse screen in sections by inventory location; cosmetic armor and visible curios shown on the corpse model |
| `corpses #5` | Testing | S C | Ancient corpse armor rolls: equip chains, 56/35/15/5 chances, material weights, oxidized or waxed copper, dyed leather colors (all configurable) |
| `corpses #6` | Testing | S+ C | Nether corpses wither (skeleton then wither skeleton corpse), End corpses keep the player model (Creative Compat) |
| `corpses #7` | Testing | S~ C | Visceral Heap Ancient Remains: empty breakable skeletons dropping bones, bone chunks, cracked bones and a skeleton skull 25% of the time |
| `corpses #8` | Testing | S C | Ancient corpse held items: wood, stone, copper or iron sword or pickaxe in the main hand (45%) and offhand (20%, half torches or bread), worn, rarely enchanted, copper oxidized or waxed; a corpse that rolls nothing gets a main hand tool (Creative Loot) |
| `creative-compat-publish #8` | Testing | S | Weathered Cardboard Box moves from Creative Compat to Creative Engineering before Compat 1.0.0: id creativeengineering:weathered_cardboard_box, Compat ids in saves swapped back, item dict key kept, texture exemption (W2) moves with it |
| `creative-compat-publish #22` | Testing | CQ-CMP-33 | Ancient corpses are both named Corpse, not Ancient Corpse / Ancient Remains |
| `creative-compat-publish #23` | Testing | CQ-CMP-36 | Item Trash Can: remove '(deleted on close)' from its label |
| `creative-compat-publish #26` | Testing | CQ-CMP-41 SQ-CMP-40 | Remove the one-color Nether fog from Creative Compat: [nether_fog] setting, NetherFogColour, pack config line and project page line; every Nether biome keeps its own fog color, through portals too |
| `creative-compat-publish #27` | Testing | SQ-CMP-43 SQ-CMP-44 SQ-CMP-45 | Standalone features that depend on pack scripts |
| `creative-compat-publish #29` | Testing | S | Salt sources that do not random tick (The Salt's Salt Dust Block, the Hearth and Harvest salt licks) never melted packed ice beside them, and the Salt Dust Block never dissolved in water: added to [melting] extraRandomTickBlocks |
| `creativesplit/ids #23` | Testing | S+ C | Ids that name the wrong owner jar: event subscriber mod ids, WTHIT plugin and option ids, JEI plugin uids and category ids, network channels; `ce` / `CE` commands, classes, member mod ids and constants outside Engineering |
| `creativesplit/namespace #13` | Testing | S~ | Move Creative Common's data to the `creativecommon` namespace; meal tooltips to CD, two fixes to Compat, Curios slots to Equipment |
| `gameplay/blockrunner #12` | Testing | S C P | Ice boat speed by ice type |
| `mobs/tweaks #27` | Testing | S P | Iron golem summon cooldown after golem losses |
| `mod-integration #26` | Testing | S C | Snow! Real Magic: config and first-boot steps |
| `performance-and-server #11` | Testing | S~ C P | Cache the villager sleeping check behind Room For Two's bounding box hook |
| `tooling/scratch-1115-follow-ups #1` | Testing | C | Wall exit lift: floor portal to wall portal stuck in floor |
| `tooling/scratch-1115-follow-ups #22` | Testing | S C | Small fixes: campfire light tooltip, torches light campfires, dragon armor +4, Rare Ice worldgen only |
| `tooling/scratch-1115-follow-ups #23` | Testing | S C | Layers: BlockRunner materials, full snow to powder snow, jump and fall in layers, leather boots, leaf thorns and overlay, bamboo leaves drop |
| `tooltips #21` | Testing | C | Duplicate mod name line in item tooltips (Sapling / Minecraft / Pottable / Minecraft) |
<!-- generated:status_index end open_work -->

## 1. Rows by origin plan

### From [plan_batch_faults_perf_1129.md](plan_batch_faults_perf_1129.md)

| Id | Status | Change |
|---|---|---|
| `tooltips #21` | Testing | Duplicate mod name line in item tooltips (Sapling / Minecraft / Pottable / Minecraft) |

### From [plan_cd_namespace.md](plan_cd_namespace.md), [plan_owner_ids.md](plan_owner_ids.md)

| Id | Status | Change |
|---|---|---|
| `creativesplit/ids #23` | Testing | Ids that name the wrong owner jar: event subscriber mod ids, WTHIT plugin and option ids, JEI plugin |
| `creativesplit/namespace #13` | Testing | Move Creative Common's data to the `creativecommon` namespace; meal tooltips to CD, two fixes to Com |

### From [plan_corpses.md](plan_corpses.md)

| Id | Status | Change |
|---|---|---|
| `corpses #1` | Testing | Corpse decay on world time: skeleton after 7 days, empty corpse skeleton after 30 s and despawn afte |
| `corpses #2` | Testing | Ancient corpses: skeletons on 3x3 flat cave floors (below y48, about 80% below y16) and ocean floors |
| `corpses #3` | Pinned | Work out ancient corpse loot tables (cave and ocean dead-player kits, tier check against loot_tiers. |
| `corpses #4` | Testing | Cosmetic armor and curios go into the corpse; corpse screen in sections by inventory location; cosme |
| `corpses #5` | Testing | Ancient corpse armor rolls: equip chains, 56/35/15/5 chances, material weights, oxidized or waxed co |
| `corpses #6` | Testing | Nether corpses wither (skeleton then wither skeleton corpse), End corpses keep the player model (Cre |
| `corpses #7` | Testing | Visceral Heap Ancient Remains: empty breakable skeletons dropping bones, bone chunks, cracked bones  |
| `corpses #8` | Testing | Ancient corpse held items: wood, stone, copper or iron sword or pickaxe in the main hand (45%) and o |

### From [plan_load_tick_perf.md](plan_load_tick_perf.md)

| Id | Status | Change |
|---|---|---|
| `performance-and-server #11` | Testing | Cache the villager sleeping check behind Room For Two's bounding box hook |

### From [plan_post_scratch_1115.md](plan_post_scratch_1115.md)

| Id | Status | Change |
|---|---|---|
| `tooling/scratch-1115-follow-ups #1` | Testing | Wall exit lift: floor portal to wall portal stuck in floor |
| `tooling/scratch-1115-follow-ups #2` | Pinned | Flint and Terrasteel portal crashes AMD clients |
| `tooling/scratch-1115-follow-ups #22` | Testing | Small fixes: campfire light tooltip, torches light campfires, dragon armor +4, Rare Ice worldgen onl |
| `tooling/scratch-1115-follow-ups #23` | Testing | Layers: BlockRunner materials, full snow to powder snow, jump and fall in layers, leather boots, lea |

### From [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `mod-integration #26` | Testing | Snow! Real Magic: config and first-boot steps |

### From [plan_small_fixes_1116.md](plan_small_fixes_1116.md)

| Id | Status | Change |
|---|---|---|
| `gameplay/blockrunner #12` | Testing | Ice boat speed by ice type |
| `mobs/tweaks #27` | Testing | Iron golem summon cooldown after golem losses |

### From [plan_wave1_publish.md](plan_wave1_publish.md)

| Id | Status | Change |
|---|---|---|
| `creative-compat-publish #22` | Testing | Ancient corpses are both named Corpse, not Ancient Corpse / Ancient Remains |
| `creative-compat-publish #23` | Testing | Item Trash Can: remove '(deleted on close)' from its label |
| `creative-compat-publish #8` | Testing | Weathered Cardboard Box moves from Creative Compat to Creative Engineering before Compat 1.0.0: id c |

### From [plan_wave1_rebuild.md](plan_wave1_rebuild.md)

| Id | Status | Change |
|---|---|---|
| `creative-compat-publish #26` | Testing | Remove the one-color Nether fog from Creative Compat: [nether_fog] setting, NetherFogColour, pack co |
| `creative-compat-publish #27` | Testing | Standalone features that depend on pack scripts |
| `creative-compat-publish #29` | Testing | Salt sources that do not random tick (The Salt's Salt Dust Block, the Hearth and Harvest salt licks) |

## 2. History

- 2026-12-01: created by the plan consolidation (owner request, chat 2026-12-01); 25 rows moved.
