# Process slim-down: session 1 report (rules only)

Date: 2026-12-01. Prompt: [prompt_process_slimdown.md](prompt_process_slimdown.md). Owner ruling asked at start:
`unreleased.md` stays the working changelog file (yes).

| Measure | Before | After |
|---|---|---|
| CLAUDE.md lines | 156 | 108 |
| CLAUDE.md words | 1974 | 1379 |
| CLAUDE.md tokens (chars / 4 estimate) | about 3600 | about 2430 |
| Loaded every session (CLAUDE.md + imported notes index), tokens | about 6560 | about 2430 |
| Notes index import in CLAUDE.md | yes | no (one line + link) |
| Table of contents lines (subsystems) | 49 (grouped by date and topic) | 41 (by subsystem, with keywords) |
| Notes reachable from the table of contents | 144 of 145 | 146 of 146 |
| Agent-to-agent rules (sub-bullets) | 6 | 1 bullet (protocol, agent types, provisional) |
| `.qb` / queue references in CLAUDE.md | 2 | 0 |

## Changes

- CLAUDE.md: kept glossary, helpers, one-place items, no emoji, GPL, privacy, textures, CSV, configs_edited,
  process check, agent protocol, lean context, build and verify, commits, session role, done means. Layout and the
  debugging pointer moved to a new note [pack-layout.md](../agent_notes/pack-layout.md); the helper-rebuild rule kept
  one sentence in Build and verify. Scratch-queue rule removed.
- Done means: a change is a TODO row; writeup and test list at plan finish or milestone; one changelog bullet per plan
  (or per feature outside a plan); review pass before distribution.
- [changelog.md](../changelog.md) 3.6: "When to write" rewritten; "Review pass before distribution" added.
- Skills: `release` pre-checks run the review pass; `add-mod` step 9 follows the new timing.
- `no-advancements.md` was not linked from the old index (text only); it now is.
- New: `tools/slimdown_check.py rules`.

## Checks

- `python3 tools/slimdown_check.py rules`: OK (exit 0); a probe note not in the table of contents was caught.
- `python3 tools/check_all.py --fast`: 54 run, 0 failed (third run). The first two runs each failed perf timing tests
  (`test_perf_gen`, then `test_perf_gen` + `test_perf_hooks`) that pass alone every time (5 reruns); the session
  changed no perf code. Nothing added to `check_known.csv`.
- `iso_dates_docs`, `spelling_docs`, `cleanup`: pass after one date-label fix; `changelog_lint.py`: 0 errors.

## Not done here (later sessions)

- CLAUDE.md "Done means" still names generated TODO.md and status blocks: session 2 removes them.
- `scratch-test` skill queue-row steps: session 4. `doc-pass` agent description still lists `.qb` and `features.csv`:
  session 2 or 4 with those removals.

## Spot-check sample

CLAUDE.md in full, and these five table-of-contents lines with their notes:

- Dedicated server -> creengserver-dedicated-server
- Structure framework -> structure-gen-framework, structure-groups, structure-spacing-feasibility, placement-priority,
  meta-structures, worldgen-config-cdevplace
- Inventory and item loss -> item-loss-repro, quark-sort-item-loss, creative-pick-block-desync, trashslot-pack-defaults
- Tags -> forge-raw-meat-tag-gotcha, axe-tag-ghost-entries
- Performance -> perf-profiling-jfr, perf-load-hooks-gotchas, perf-known-issues-fixes
