<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Fishing update plan (2026-12-22)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of the update keyed `fishing` in the `version`
column: fishing: Stardew-style fishing minigame, rod tiers, Tide 2 integration. Several agents may add to it. Row status and text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --version fishing --open`. Anchor row: `update-plans` row keyed `fishing`. Made from the
2026-10-19 feature-group walk-through of [plan_finish_off.md](plan_finish_off.md) (D6, rulings R5); the key is a
future update whose number and order the owner sets.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "fishing plan, move all notes under stardew fishing minigame in the scratch pad to this plan as well" | Rows keyed `fishing` belong to this plan | 2026-12-22 | chat |

## Rows moved in (2026-12-22)

| Row | Ruling in its log |
|---|---|
| `gear/tuning #13` | key set 2026-12-22 |

Scratchpad notes "stardew fishing minigame" move here (below).

## Order

Not set; the owner orders keyed updates later.

## Running changes

- 2026-12-22: plan made during the plan_finish_off D6 walk-through.

## Scratchpad notes moved in (2026-12-22, owner)

Verbatim from [scratchpad.md](todo/scratchpad.md), block "stardew fishing minigame".

- stardew fishing minigame
    - enabled by default
    - rods
        - training rod
            - made from bamboo instead of sticks
            - larger fishing bar
            - cant be enchanted, catch treasure chests, only trash for treasure
        - wooden (vanilla) 
            - cant catch treasure chests, only trash and resources for treasure
            - standard fishing bar
            - lower enchantability to similar wooden tools
            - limited to effishency 1
        - other rods
            - add gimmicks when possible
                - native enchantment boost, +2 lvs luck of the sea (stacks on item enchantment) etc
            - 'tiers' unlock effishency 2 and 3 as max lvs on the rod
    - integrate treasure chest reward w/ fishing loot tables, rebuild fishing treasure tables
        - trash
        - resources
        - valuables
    - integrate with tide 2
        - fishing difficulty and behavior associated with each fish
        - appropriate spawn conditions within climate systems
        - merging and extending the upgrade system
        - add end gear rods for echo, feslic, dragon
        - update and organize fish journal
        - add sliced fish for some/all fish types? palette swap on fd slices
        - other 2ndary outputs from slicing specific fish
    - uses hunger for each cast, at a steady rate
    - quality fish??
        - increases slice output
