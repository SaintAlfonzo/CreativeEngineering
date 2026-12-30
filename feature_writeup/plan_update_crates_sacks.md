<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Crate and sack update plan (2026-12-22)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of the update keyed `crates_sacks` in the `version`
column: crates and sacks of compressed farm products (Extra Delight crates and sacks to integrate or use as texture sources). Several agents may add to it. Row status and text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --version crates_sacks --open`. Open decisions: [plan_update_crates_sacks_decisions.md](plan_update_crates_sacks_decisions.md). Anchor row: `update-plans` row
keyed `crates_sacks`. Made from the triage of [plan_finish_off.md](plan_finish_off.md) (D5); the key is a future update whose
number and order the owner sets.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | D5 row 10: "this goes in a crate/sack plan, extradelight has many crates/sacks that can be integrated or used as source textures for this and other compressed farming products" | Key `crates_sacks`; mature dandelion crate and other compressed farming products; integrate Extra Delight crates and sacks or use them as texture sources | 2026-12-22 | [plan_finish_off_decisions.md](plan_finish_off_decisions.md) D5 |
| R9 | "pin to sacks and crates, ideally as many sack and crate parity as possible, a unifeid golden crate texture could be used to cover any without a texture made yet" | Golden food crates (`food/types-and-tuning #17`) in this update; aim for crate and sack parity; one shared golden crate texture covers foods without their own | 2026-12-30 | AskUserQuestion |

## Rows moved in

| Row | Plan before | Date |
|---|---|---|
| `flowers #7` | plan_food_farming.md | 2026-12-22 |
| `storage-and-item-loss #18` | none | 2026-12-28 |

## Order

Not set; the owner orders keyed updates later.

## Running changes

- 2026-12-22: plan made from the finish-off triage.
