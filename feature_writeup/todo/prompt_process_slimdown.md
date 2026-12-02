# Prompt: process slim-down (four sessions)

Owner rulings: [scratchpad.md](scratchpad.md), section "Process slim-down (owner, 2026-12-01)". Run the four sessions in order, one at a time. Each session declares `python3 tools/session_role.py impl`, ends with its acceptance checks, commits its own files (`git push origin HEAD:agent_staging`), and stops. Do not start the next session's work.

## Goal for the whole task

Cut the per-change cost of pack development. Today a change touches a plan, a TODO row, `features.csv`, scratch rows, a changelog bullet and a regenerated index. After this task: every change is one TODO row in one CSV; a plan exists only as a small execution-status file or a design doc; docs and changelogs update at plan or feature finish; CLAUDE.md loads only the rules and a table of contents; every new or altered texture has a source row.

## Rules for all sessions

- Plans are never edited. They are moved whole, or left alone. Links inside a moved plan may break; do not fix them, and list the broken ones in the report.
- Never copy TODO row text into a plan or writeup. Link to the row id.
- Nothing is deleted without a copy in git history and an entry in the session report. Run `git status` before each delete or move.
- Before changing a tool, grep for every reader of the thing it reads (`todo/rows`, `TODO.md`, `status_index`, `features.csv`, `scratch_queue`, `plan_lint`, `check_all`, the Stop hook) and update or remove each one. A tool that fails after the change is a bug in the session, not a known failure.
- Acceptance checks for every session: (1) `python3 tools/check_all.py --fast` passes with the tools updated, never with an entry added to `check_known.csv`; (2) the session's own verification script (named below) exits 0; (3) the session report is a short before/after counts table at `feature_writeup/todo/slimdown_report_<N>.md`; (4) the session ends by listing a sample for the owner to spot-check (named below). Stop after the report; the owner confirms the sample before the next session starts.
- No emoji, ISO dates, American spelling, `->` arrows, no machine paths. New tools and docs carry the GPL-3.0-only SPDX line where the repo's other files do.
- Report outcomes plainly: if a check fails or a step is skipped, say so.

## Session 1: rules only (no data moves)

Tasks: CLAUDE.md and table of contents, changelog and doc-update rule, agent-to-agent protocol.

1. CLAUDE.md: keep only rules every session needs (helpers, one-place items, no emoji, GPL, privacy, textures, tables are CSV, configs_edited, commits, session role, build and verify, done means). Remove the `@feature_writeup/agent_notes/README.md` import and replace it with one line and a link to a table of contents. Build the table of contents at `feature_writeup/agent_notes/README.md` (keep the path so existing links work) as: one line per subsystem, the keywords that mean "read this note", and the link. Group by the subsystem a change touches, not by note date. State the lookup rule in CLAUDE.md in one sentence: before changing a subsystem, grep the table of contents for it and read the linked notes. Keep CLAUDE.md under about 120 lines, and report the line and token counts before and after.
2. "Done means": rewrite it for the new format. A change is a TODO row (status, log, links). Update the writeup and the test list on plan finish or milestone, not per change. Changelog: one bullet per plan on plan finish, or per feature on feature finish when it is not part of a plan, in `unreleased.md` as today. Add a step before any distribution: a changelog review and rewrite pass over `unreleased.md` (merge, reword, drop bullets for changes later reverted), then `changelog_lint.py`. Update `feature_writeup/changelog.md` section 3.6 and the `release` skill to include that pass.
3. Agent-to-agent protocol: replace the existing sub-bullets with one short protocol. Required: the first message states you are an agent and which task spawned you; every message states the goal and gives pointers (paths, row ids, doc names), never retyped content; say what return format you expect. Keep the agent-type-by-work line and the "delegation is provisional" rule only if you can state each in one sentence. Everything else goes.
4. Scratch queue rule in CLAUDE.md: remove "scratch server tests default to the queue" and every other reference to `.qb` rows. The `scratch-test` skill keeps working for runs the owner asks for explicitly; its queue-row steps are removed in Session 4.

Verification script: `tools/slimdown_check.py rules` checks CLAUDE.md length, that every link in it resolves, that every note in `agent_notes/` is reachable from the table of contents, and that no `.md` under `.claude/skills/` links to a removed section.
Spot-check sample: CLAUDE.md in full, plus five random table-of-contents lines with their notes.

## Session 2: one TODO CSV and the new row-first format

Tasks: merge the CSVs, update the tooling, define the plan and doc types.

1. Merge `feature_writeup/todo/rows/*.csv` (including `archive.csv`) into `feature_writeup/todo/todo.csv`: same columns, keep a `category` column holding the old file name, stable order. Verify the row count before and after, that every id is unique, and that no field changed (a script that compares each old row to its merged row).
2. `tools/todo.py` keeps `show`, `find`, `add`, `set`, `log`, `move`, `lint` and works on the single file. Remove the rendering step. Delete `TODO.md`, the README status words and Open work blocks, the generated queue coverage block, and the `generated:status_index` markers; remove or reduce `status_index.py` to whatever a remaining reader still needs. Keep `features.csv` only if a surviving tool reads it. Update `todo_rows.py`, `plan_lint.py`, `check_all.py` and the Stop hook to match. Move the old per-category files to `feature_writeup/todo/rows_old/` for one release and remove that directory only when the owner says so.
3. Define the doc types in `feature_writeup/todo/layout.md` (rewrite it, short): (a) TODO row: the unit of work, with writeup links in its `writeup` field; (b) small plan file: execution status only (order, who, built, run state, blockers), links row ids, never copies row text; (c) disposable doc: one or a few rows, archived when implemented; (d) design doc: medium or large feature with many decisions, structured to guide exploration (goal, constraints, options with trade-offs, decisions to make and who makes them, the decision log, the build steps it hands over), archived when built; (e) feature or process writeup: durable, linked from rows, holds the description of how it works. State the rule: a plan is created only for work with an order or multiple sessions; a single change gets only a row. Add a template file for the small plan and the design doc under `feature_writeup/todo/templates/`.
4. Update the `intake`, `add-mod`, `port` and `release` skills where they say to write a plan or edit TODO.md or `.qb` rows.

Verification script: `tools/slimdown_check.py todo` checks the row-count and field-equality comparison, no reader left of removed files (grep over `tools/`, `.claude/`, hooks and skills), `todo.py` round-trip (add, set, log, move, then lint on a scratch copy), and that `check_all --fast` runs with no status_index step failing.
Spot-check sample: 10 random rows shown old vs merged, the new `layout.md`, and one template.

## Session 3: archive plans

Task: move plans, unedited. Depends on Session 2.

1. Closed plan = built, run through at least one test round and one retest, and most of its rows closed (Complete, Deployed, or Abandoned). Outliers (sticky retests, pinned decisions) do not keep a plan open: each outlier row stays in `todo.csv`, and its reason is recorded in its `details` or `log` field and in the session report. Build the closed-or-not list with a script over `todo.csv` (rows by `plan` field), then check each candidate's rows and last run with one query. Show the list and the rule applied to each borderline plan in the report.
2. Closed plans move to `feature_writeup/plans_archive/`.
3. All other plans, unfinished and in progress, move unedited to `feature_writeup/old_plans_need_execute/`. Write `old_plans_need_execute/README.md` listing every file: name, open row count, last row-log date, and the rows that cite it. Half-archive means: the plan moves whole and its open rows stay in `todo.csv`; the plan is not split or trimmed.
4. Update the `plan` field of each affected TODO row to the new path. Do not touch plan contents. Update README indexes and any tool or doc that links a moved path, except links inside moved plans.
5. Scratch queue: remove `feature_writeup/testing/rows/*.qb`, `scratch_queue.md` and the queue-coverage code. Row test needs that are still open are already covered by the TODO row's `tests` field; where a `.qb` row held a test with no TODO row, add the test text to its row's `log` first. Report the counts.

Verification script: `tools/slimdown_check.py plans` checks that every `plan` field resolves to an existing file, that no file left in `feature_writeup/` named `plan_*.md` is in the closed list, that `old_plans_need_execute/README.md` lists every file in its folder, and that a diff of plan contents (hash compare before and after, moved only) is empty. Also report the count of broken relative links inside moved plans.
Spot-check sample: 5 random archived plans and 5 random old-plan entries, each with the rows that justified its placement.

## Session 4: user-check document and texture sources

Tasks: UI and tooltip checks, texture sources.

1. User-check document `feature_writeup/testing/user_checks.md`: collect every UI and tooltip test from the writeups' test lists, the TODO rows' `tests` field and the old `.qb` rows (read them from git history, not the working tree). Sort by family, then category. One line per check: what to open or hover, the expected result, the row id or writeup link. Drop duplicates and checks for features that were removed. Sort order and category names come from `todo.csv` families. No run results in this file.
2. Remove the queue-row steps from the `scratch-test` skill; keep what is needed for runs the owner asks for explicitly.
3. Texture sources: a row in `feature_writeup/texture_sources/sources.csv` (source, tool and its arguments, use) is required for every new or altered texture that the pack or its mods use or distribute, human-made or derived. Extend `tools/texture_provenance.py` to FAIL when a texture added or changed in a commit has no row, and to list a backlog of own-mod textures with no row. Backfill the backlog for our in-tree mods and pack overrides only (`development/*`, `kubejs/assets/`): upstream mods' unaltered textures are out of scope. Each backfill row must name a real source (upstream file and path, vanilla path, the owner's file, or a tool run with its inputs). Where the source of a texture cannot be found, do not guess: list it for the owner in the report. The existing rule (human art or the owner's tools only) is unchanged.
4. Add the texture rule to the `Done means` section only as a pointer to `texture_sources.md`.

Verification script: `tools/slimdown_check.py textures` plus `python3 tools/texture_provenance.py --write` run clean, backlog count for own-mod textures is 0 apart from the listed unknowns, and every check in `user_checks.md` carries a row id or link that resolves.
Spot-check sample: 10 random user checks with their sources, and 10 random backfilled texture rows with the files they cover.

## Decisions to ask the owner (do not guess)

Ask with AskUserQuestion at the start of the session that hits them:
- Session 1: whether `unreleased.md` stays the working file for the changelog (this prompt assumes yes).
- Session 2: whether `features.csv` and `status_index.py` are removed or kept if only part of what they do is still read.
- Session 3: every plan on the borderline of the closed rule.
- Session 4: textures whose source cannot be found; whether to keep or remove each.

## Hand-over

After each session: the report path, the verification script result, the exact commit, and the spot-check sample for the owner. After Session 4: a note in CLAUDE.md stating the new process in five lines or fewer.
