<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Rules for the 1.4.0 build agents

For any agent the runner of [plan_1.4.0_build.md](../../plan_1.4.0_build.md) starts. CLAUDE.md applies in full; this adds
to it.

- **Order of authority:** the plan's rulings (B1 up, the newest wins) and Agent defaults, then the step's brief, then the
  audits and the food plan. Rulings are settled. Nothing may be asked: take the safest default and report it.
- **You are the only agent writing code** while you run. Another session may edit docs, and the tree holds uncommitted work
  that is not this run's (`config/`, `texturetools/`, `textureswapper/`, `tools/perf/`, `tools/scratch_query/`, three cucumber
  PNGs, `todo.csv`, `investigations_1.4.0/`). Never revert, stage or overwrite it; when a file you must change already has
  such edits, change only your lines and name the file in the report.
- Check each premise in the code before editing. A row already done is reported with evidence, not rebuilt.
- Recipes through `global.NCH`, tags through `global.tags`, ids through dict keys; extend a helper that lacks something.
- Never delete an item or block id without a swap entry (exceptions: B33, B54, B81). Take no action that loses player data.
- Textures: only copies of human art, or the owner's tools with the source and palette a ruling names. Otherwise leave the
  texture out and report it. Every new or altered texture gets a `sources.csv` row.
- Config defaults change in the code, in `config/` when the file exists, and in `configs_edited/`.
- Do not start a game, commit, push, or edit `todo.csv`, the changelog, writeups, test lists or the plan: the runner does.
  Gradle `:<mod>:build --offline` from the repo root is allowed when the prompt says so; never `installToMods`.
- "<refmap> is not in <jar>" is a stale cache: `./gradlew :<member>:clean --offline`, then build again.
- Verify: `node --check` on scripts, the harness tests near the change, new headless tests for new logic, and
  `python3 tools/check_all.py --fast --changed --code` at the end. Report failures with their output.
- If you run short of context, stop at a finished row and report what is left.

Report, under 600 words: a table of row or ruling -> built / partial / not built / already done, with the main file; every
file changed or added (the commit list), split by feature when it is long; defaults taken; jars to rebuild; exact test
lines per row (setup, action, expected result; headless or client look); player-visible changes with old and new values
for the changelog; what was not verified; `Links:` with repo-relative paths.
