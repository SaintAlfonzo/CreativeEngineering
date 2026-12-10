<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Item physics 3 plan (2026-12-09)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for applying the owner's long-tail review of
2026-12-09 (rulings R39 to R44, [item_physics.md](item_physics.md) 9.6.2). Follows
[plan_item_physics_2.md](plan_item_physics_2.md) (finished 2026-12-09). Row status and text stay in `todo.csv`; how
the feature works stays in [item_physics.md](item_physics.md) (updated at plan finish).

Rows: `python3 tools/todo.py find --plan plan_item_physics_3.md --open`. Open decisions:
[plan_item_physics_3_decisions.md](plan_item_physics_3_decisions.md).

## 1. Order

| Step | Work | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|---|
| A | Rename the `fibre` family to `fiber` (R39): audit tool, overrides, family tag, item_physics_tags.js, docs, CSVs | `item-physics #22` | agent (tools, KubeJS tags) | no | not run | none |
| B | New `ethereal` family (R41, R45): skims, lavaproof; members as ruled | `item-physics #23` | agent (tools, KubeJS tags, Creative Elements if the skim + lavaproof pair needs code) | no | not run | A |
| C | Fresh `/dumpphysics` on a throwaway server so uninstalled namespaces drop out (R44, R47; run authorized) | `item-physics #15` | agent (skill `scratch-test`) | no | not run | none |
| D | Leftover families -> overrides (plus R45 clouds and bottled cloud), audit rerun, `--check` | `item-physics #15` | agent (tools) | owner families set 2026-12-09 | not run | A, B, C |
| E | Hide non-item technical entries from JEI (R42, R46: split logged here first) | `jei-coverage #38` | agent (KubeJS) | no | not run | D (reads the rerun's technical tag) |
| F | Remove Dimensional Paintings, Witch Mobility (R43) and Domum Ornamentum (R37), skill `add-mod` | `mod-integration #144`, `#145`, `#45` | agent | no | not run | none |
| G | Creative Elements rebuild and install if B needs code; writeup, tests, changelog bullet | all | agent | no | not run | A to F |

## 2. Rulings

R39 to R47 in [item_physics.md](item_physics.md) 9.6.2; per-item families in `owner_family` of
[item_physics_leftovers.csv](item_physics_leftovers.csv) (already spelled `fiber`).

## 3. Interfaces between the steps

- A, B and D own `tools/item_physics_audit.py`, `tools/item_physics_overrides.csv`, the generated tags under
  `kubejs/data/creativecompat/tags/items/physics/`, `item_physics_tags.js` and the leftovers CSV; one agent at a time.
- The audit keeps `owner_family` and `proposal_note` across reruns (keyed by item id); D turns them into override rows.
- E reads `physics/family/technical` after D.

## 4. Log

- 2026-12-09: plan written from the owner's AskUserQuestion review of the leftovers (six batches, 22 groups); rows
  `item-physics #15`, `#22`, `#23`, `jei-coverage #38`, `mod-integration #144`, `#145` set to this plan.
- 2026-12-09: decisions Q1 to Q3 answered (R45 to R47); decisions file empty. Step C runs before D.
