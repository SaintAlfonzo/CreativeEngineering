# Process slim-down: session 2 report (one TODO CSV, row-first format)

Date: 2026-12-01. Prompt: [prompt_process_slimdown.md](prompt_process_slimdown.md). Owner rulings taken before the
session: remove `features.csv` and `status_index.py` (port what a surviving tool reads); `unreleased.md` stays. Run
unattended; safe defaults are listed below.

| Measure | Before | After |
|---|---|---|
| TODO row files | 23 (`todo/rows/*.csv`) | 1 ([todo.csv](todo.csv)); old files in [rows_old/](rows_old/) for one release |
| TODO rows / unique ids / rows with a changed field | 2185 / 2185 / - | 2185 / 2185 / 0 |
| Families / categories | 144 / 22 + archive | 144 / 22 + archive (`category` column) |
| TODO.md (generated) | 3477 lines | deleted |
| `todo/layout.md` | 1084 lines (TODO.md template) | 31 lines (doc types); old prose kept as [rows_old/layout.md](rows_old/layout.md) |
| Templates | 0 | 2 ([small_plan.md](templates/small_plan.md), [design_doc.md](templates/design_doc.md)) |
| `generated:status_index` blocks | 624 (230 open_work, readme, deploy, queue coverage, 391 queue rows) | 0; the 391 queue rows blocks are now `generated:qrows` |
| Plans edited | - | 62, only to drop their open_work block (no other line changed) |
| `features.csv` (feature status words) | 197 rows | deleted; README Index is a hand-kept table (feature, file, test prefix) |
| Tools removed | - | 6 (`status_index.py` 709 lines, `feature_status.py`, `status_seed.py`, `status_normalise_todo.py`, `todo_migrate.py`, `migrate_tsv_csv.py`: 1670 lines) |
| check_all checks | 54 | 53 (`status_index` gone) |
| Files touched per change | row + features.csv + regenerate (TODO.md, README, open_work blocks) | 1 row (`todo.py`) |

## Changes

- `tools/todo_rows.py`, `tools/todo.py`: one file; `families` command; a new family needs `--category`; no render;
  `--file` for tests. `plan_lint.py`: plans and `design_*.md` created after 2026-12-01 need a `**Type:**` line, a
  design doc a decision log, and no copied row text (WARN).
- Ported out of `status_index.py`: queue rendering and run history -> `tools/scratch_query/qblocks.py`
  (`qrows.py render`); `qplan.py` reads `todo.csv`; `qrows.py jars` (read features.csv) removed.
- Readers updated: `check_all.py`, `check_stop_hook.py` (stale-block line removed), `cleanup_check.py`
  (`feature_override_days` dropped, also from `cleanup_thresholds.csv`), `design_rules_audit.py` (DR-W5/W6 read the
  README), `iso_dates.py`, `us_spelling.py`, `rename_patchermod.py`, `test_prefix_rename.py`, `food_families.py`.
- Docs: links to `todo/TODO.md` -> `todo/todo.csv` in 171 non-plan docs; README status legend and generated index
  replaced; deploy.md header points at `deploy/DEPLOYED.json`; CLAUDE.md "Done means" names todo.csv and layout.md;
  agent note `todo-layout.md` rewritten. Skills: `intake`, `port`, `release`, `scratch-test` (render command only),
  `integration-report`; agent `doc-pass`. `add-mod` needed no change.

## Safe defaults taken (no owner input)

- `category` holds the old file name without `.csv` (`food_rules`, `archive`); column appended last.
- Old layout prose (family notes such as Karma, Alcohol decisions, Blocked on Dumps) kept unedited as
  `rows_old/layout.md` rather than dropped; its relative links now point one level off.
- Queue rows blocks renamed to `generated:qrows` and their renderer ported, since `.qb` removal is session 3 work.
- `test_prefix_lint.py`: `open_decisions_*.md` counts as a quoting doc (like plans). Its 12 failures came from
  `open_decisions_2026-12-01.md` in commit d42da0849, not from this session; no `check_known.csv` entry.
- README: fixed one British spelling now linted (the file is no longer generated) and a duplicated tail fragment.

## Checks

- `python3 tools/slimdown_check.py todo`: OK (exit 0): 2185 = 2185 rows, 0 changed fields, 0 readers of removed files
  in 402 files, round trip OK; a probe edit of one status was caught. `slimdown_check.py rules`: OK.
- `python3 tools/check_all.py --fast`: 53 run, 0 failed (exit 0). One earlier run failed `test_perf_hooks`, which
  passed alone twice and in the rerun (the flaky perf timing test from session 1). The slow and full checks
  (`cleanup`, `iso_dates_docs`, `design_rules_audit`, `spelling_docs`, `test_queue_rows`) pass.
- Side effect: `cleanup` reports `queue_stale_rows` 3666 (3545 before): the link rewrite counts as a source change for
  121 queue rows. WARN only; the queue goes in session 3.

## Broken links left (not fixed by rule)

- 13 plans link `todo/TODO.md`: plan_hearth_crow_salt, plan_post_scratch_1115, plan_post_scratch_1115b,
  plan_worldgen_edit, plan_1.0.9, plan_meals_rolls_bbq, plan_farming_cooking_batch, plan_small_fixes_1116,
  plan_food_cooking_batch, plan_creative_delight, plan_jei_tab_tweaks, plan_food_batch_1119, plan_remainder_buffer_old.
- `status/features_audit_2026-11-16.md` links `features.csv` (dated audit); `rows_old/layout.md` (moved copy).

## Spot-check sample

New [layout.md](layout.md) and the template [templates/small_plan.md](templates/small_plan.md). Ten random rows (seed
20261201), old file against todo.csv:

| Id | Old file, line | Merged line, category | Status | Family | Change (first 50 chars) | Fields equal |
|---|---|---|---|---|---|---|
| `dishes/ingredients #34` | dishes_and_ingredients.csv:76 | 582, `dishes_and_ingredients` | Testing / Testing | Ingredients / Ingredients | Garlic clove counts: 2 crafted, 3 cut | yes, all 17 |
| `gear/tuning #10` | gear_and_combat.csv:37 | 1022, `gear_and_combat` | Complete / Complete | Gear Tuning / Gear Tuning | Fortune on shears | yes, all 17 |
| `dishes/meals #45` | dishes_and_ingredients.csv:105 | 611, `dishes_and_ingredients` | Testing / Testing | Soups, Salads and Sandwiches / same | Broccoli soup: milk to cheese | yes, all 17 |
| `tooling/scratch-1115-follow-ups #5` | food_rules.csv:154 | 958, `food_rules` | Testing / Testing | Seasoning / Seasoning | Salt layer may vanish when it melts a frozen block | yes, all 17 |
| `merges/fruit #2` | farming.csv:103 | 793, `farming` | Testing / Testing | Fruit / Fruit | Apple (define) and the green apple source | yes, all 17 |
| `food/drinks #1` | drinks_and_drugs.csv:10 | 678, `drinks_and_drugs` | Testing / Testing | Drinks / Drinks | Lemonade | yes, all 17 |
| `creativedelight/members #42` | creative_delight.csv:55 | 278, `creative_delight` | Testing / Testing | Creative Delight Members / same | Truffle dirt does not generate | yes, all 17 |
| `creative-compat-publish #23` | creative_mods.csv:52 | 351, `creative_mods` | Testing / Testing | Creative Compat Publish / same | Item Trash Can: remove '(deleted on close)' from i | yes, all 17 |
| `food/types-and-tuning #39` | food_rules.csv:138 | 942, `food_rules` | Testing / Testing | Food Tuning / Food Tuning | Bitten cakes stop counting in the Food Dictionary | yes, all 17 |
| `dishes/ingredients #26` | dishes_and_ingredients.csv:70 | 576, `dishes_and_ingredients` | Testing / Testing | Produce and Potatoes / same | More Delight potato recipes with an empty sliced-p | yes, all 17 |
