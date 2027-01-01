<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Food additions update plan (2026-12-18)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of the update keyed `food_additions` in the `version`
column: new foods and food items added to existing families. Several agents may add to it. Row status and text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --version food_additions --open`. Open decisions: [plan_update_food_additions_decisions.md](plan_update_food_additions_decisions.md). Anchor row: `update-plans` row
keyed `food_additions`. Made from the triage of [plan_finish_off.md](plan_finish_off.md) (D5); the key is a future update whose
number and order the owner sets.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|

## Rows moved in

| Row | Plan before | Date |
|---|---|---|
| `food/drinks #11` | plan_food_farming.md | 2026-12-18 |
| `textures/food #9` | plan_food_farming.md | 2026-12-28 |
| `creative-delight-members #5` | plan_flesh_2.md | 2026-12-28 |
| `food-textures #1` | plan_food_farming.md | 2026-12-28 |
| `baking/baked-goods #20` | plan_food_farming.md | 2026-12-28 |
| `pizza-pasta-and-pancakes #1` | plan_food_farming.md | 2026-12-28 |
| `textures/food #1` | plan_food_farming.md | 2026-12-28 |
| `canning #29` | plan_food_farming.md | 2026-12-28 |
| `largecontent/mod-additions #61` | plan_food_farming.md | 2026-12-28 |
| `hearth-and-harvest #1` | plan_food_farming.md | 2026-12-28 |
| `largecontent/mod-additions #64` | plan_food_farming.md | 2026-12-28 |
| `cookies-and-muffins #1` | plan_1.4.0_build.md | 2026-12-28 |
| `food-textures #2` | plan_1.4.0_build.md | 2026-12-28 |
| `baking/baked-goods #32` | plan_food_farming.md | 2026-12-28 |
| `baking/baked-goods #36` | plan_food_farming.md | 2026-12-28 |
| `baking/baked-goods #12` | plan_food_farming.md | 2026-12-28 |
| `merges/dishes #10` | plan_food_farming.md | 2026-12-30 |
| `merges/dishes #13` | plan_food_farming.md | 2026-12-30 |

## Notes

- `dairy-fats-and-batter #14` (owner, 2026-12-28): Vintage Delight's cheese leaves the pack in 1.4.0 (`#13`). Reevaluate it
  here as a use for Cheese Curds.
- Burger and patty merges (`merges/dishes #10`, `#13`) and the Cheeseburger values (`food-tuning #93`): proposal in
  [burger_table.md](todo/leftovers_1_4_0/burger_table.md) (owner, 2026-12-30: "pin these to food additions").
- Jello, jam, ice and the other slippery blocks are reviewed together: `blockrunner #46` (owner, 2026-12-30).
- `mod-integration #12`, rabbit trap catches (owner, 2027-01-01): moved here from 1.4.1+. The newest dumps suggest two more catches, see
  [generator_lists.csv](audits/2027-01-01/generator_lists.csv).

## Order

Not set; the owner orders keyed updates later.

## Running changes

- 2026-12-18: plan made from the finish-off triage.
