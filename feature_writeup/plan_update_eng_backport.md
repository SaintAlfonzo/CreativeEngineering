<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Engineering backports update plan (2026-12-17)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of the update keyed `eng_backport` in the `version`
column: engineering backports. Several agents may add to it. Row status and text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --version eng_backport --open`. Open decisions: [plan_update_eng_backport_decisions.md](plan_update_eng_backport_decisions.md). Anchor row: `update-plans` row
keyed `eng_backport`. Made from the pin walk-through of [plan_finish_off.md](plan_finish_off.md) (D2, rulings R5, R8 to R12);
the key is a future update whose number and order the owner sets.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "move the other rows i answered as 'in a plan' into a new update plan with a keyed row" | Rows keyed `eng_backport` belong to this plan | 2026-12-17 | chat |

## Rows moved in (2026-12-17)

| Row | Plan before | Ruling in its log |
|---|---|---|
| `mod-integration #125` | - | Key eng_backport: an engineering backport plan (owner, 2026-12-17, plan_finish_off D2) |

## Order

Not set; the owner orders keyed updates later.

## Running changes

- 2026-12-17: plan made; 1 row(s) moved in from the finish-off pin walk-through.
