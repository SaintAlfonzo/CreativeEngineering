<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Item physics 3 plan (2026-12-09)

**Plan finished (2026-12-13):** every row is at Testing (`python3 tools/todo.py find --plan plan_item_physics_3.md --open` lists Testing rows only); decisions Q6 to Q8 are answered (R51: operator-only JEI items for creative, admin and cheats players, `jei-coverage #39` rebuilt 2026-12-13); [item_physics.md](item_physics.md) 9.6.2, section 8 and tests IP-58 to IP-65 are current. Changelog: the "Item Physics" family's JEI line was reworded for R51.

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for applying the owner's long-tail review of
2026-12-09 (rulings R39 to R44, [item_physics.md](item_physics.md) 9.6.2). Follows
[plan_item_physics_2.md](plan_item_physics_2.md) (finished 2026-12-09). Row status and text stay in `todo.csv`; how
the feature works stays in [item_physics.md](item_physics.md) (updated at plan finish).

Rows: `python3 tools/todo.py find --plan plan_item_physics_3.md --open`. Open decisions:
[plan_item_physics_3_decisions.md](plan_item_physics_3_decisions.md).

## 1. Order

| Step | Work | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|---|
| A | Rename the `fibre` family to `fiber` (R39): audit tool, overrides, family tag, item_physics_tags.js, docs, CSVs | `item-physics #22` | agent (tools, KubeJS tags) | 2026-12-10 | not run | none |
| B | New `ethereal` family (R41, R45): skims, lavaproof; members as ruled | `item-physics #23` | agent (tools, KubeJS tags, Creative Elements if the skim + lavaproof pair needs code) | 2026-12-10 | not run | A |
| C | Fresh `/dumpphysics` on a throwaway server so uninstalled namespaces drop out (R44, R47; run authorized) | `item-physics #15` | agent (skill `scratch-test`) | 2026-12-10 | run 2026-12-10 (r1210ipd) | none |
| D | Leftover families -> overrides (plus R45 clouds and bottled cloud), audit rerun, `--check` | `item-physics #15` | agent (tools) | 2026-12-10 | not run | A, B, C |
| E | Hide non-item technical entries from JEI (R42, R46: split logged here first) | `jei-coverage #38` | agent (KubeJS) | 2026-12-10 | not run | D (reads the rerun's technical tag) |
| F | Remove Dimensional Paintings, Witch Mobility (R43) and Domum Ornamentum (R37), skill `add-mod` | `mod-integration #144`, `#145`, `#45` | agent | 2026-12-10 | not run | none |
| G | Creative Elements rebuild and install if B needs code; writeup, tests, changelog bullet | all | agent | 2026-12-10 | not run | A to F |
| H | R49 overrides; JEI for operators only (R48); unruled item lint and server-start warning (R50); writeup, tests, changelog bullet | `jei-coverage #39`, `item-physics #26` | agent (tools, Creative Elements) | 2026-12-11 | not run | none |

## 2. Rulings

R39 to R50 in [item_physics.md](item_physics.md) 9.6.2; per-item families in `owner_family` of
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
- 2026-12-10: A and B built (`item-physics #22`, `#23`); 13 ethereal override rows, clouds light_powder, bottled cloud
  container. Order change (implementation detail): F's jar removals ran before C, so the fresh dump already lacks
  Dimensional Paintings and Witch Mobility. Domum Ornamentum had no jar or `mod_sides.md` row left; only dead
  references were cleaned.
- 2026-12-10: C's first boot failed: the installed Creative Elements jar did not load on a dedicated server (JEI
  Burning rows provider verified `ClientLevel`); fixed as `item-physics #24` (provider registered on the client only),
  rebuilt jar used for the dump.
- 2026-12-10: E split of the technical family (R42, R46), recorded before hiding. 343 technical items after D.
  **Hidden from JEI:** icons (`*icon*`: Citadel icon, effect and fancy items, Create Confectionery and Create Central
  Kitchen tab icons, FTB Quests custom icon, Serene Seasons icon, IE fake icons), placeholders and dummies (FTB Quests
  missing item, Fruits Delight dummy cauldron, Raspberry Pie diet marker and diet adjustment), structure-only stand-ins
  (IE structure wire coils), every Yuushya modelling template (anatomy, chibi, circle, cube, cylinder, triangle shapes).
  **Visible:** spawn eggs, the FTB Quests loot crate, items with a survival recipe or loot source (Botania placeholder:
  crafting recipe; `kubejs:incomplete_item`: sequenced-assembly step), Yuushya tools (`*_item`, sparking flame).
  **Visible until ruled** (not named by R46; question in the decisions file): creative-only and debug items (creative
  cells, controllers, upgrades, debug sticks and cards), vanilla admin blocks (command blocks, barrier, light,
  structure block and void, jigsaw), FTB Quests barriers and task screen configurator, Immersive Portals command stick,
  Decorative Blocks blockstate copy item. The rule lives in `tools/item_physics_audit.py` (`JEI_HIDE`), output
  `kubejs/assets/creativeelements/kubejs/jei_hidden_technical.js` (generated).
- 2026-12-10: D built (352 override rows, audit rerun on the fresh dump: 20,622 items, 13 unclassified new items for
  Q5, `--check` exits 1 on those only); E built (50 items hidden); F done; G: Creative Elements built and installed,
  writeup 9.6.2 and section 8, tests IP-58 to IP-63, changelog bullet. All rows Testing. Open: Q4, Q5 in the
  decisions file.
- 2026-12-10: decisions Q4 and Q5 answered (R48 to R50); decisions file empty. `owner_family` filled for the 13 new
  items (R49); new work: `item-physics #26` (R50), `jei-coverage #39` and `jei-ordering #11` (R48).
- 2026-12-11: H built unattended (orchestration_2026-12-11): R49's 13 override rows, audit rerun (0 unclassified);
  tag `physics/jei_operator_only` (50 items) and Creative Elements `OperatorOnlyJEI` (`jei-coverage #39`); check_all
  `item_physics_unruled`, tag `physics/unruled_exclude` and `UnruledItems` (`item-physics #26`). Agent readings Q6,
  Q7 in the decisions file; tests IP-64, IP-65. Creative Elements built. Plan finished.
