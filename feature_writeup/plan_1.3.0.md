<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Plan: pack 1.3.0 (major update from 1.2.02)

Owner request (chat 2026-12-01): prepare the pack for the next major update, outline the steps that block it, and
mark every non-blocking bug and tweak, plus the PUBLISH ERRORS FOUND notes from the wave 1 publish playtest, as
pack 1.3.1 ([plan_1.3.1.md](plan_1.3.1.md)). Last deploy: 1.2.02 (server and client, 2026-11-09). Skill `release`.

## 0. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | "the next major update (1.3?)" and "1.3.1" | open | Pack versions 1.3.0 and 1.3.1 (three parts; the 1.N.NN format is not used for this line) | 2026-12-01 | AskUserQuestion 2026-12-01 |
| R2 | Blocker candidates: upgrade test (UPG.qb), client crash bugs (performance-and-server #8, AMD portal crash), corpse and curios item loss, knife vanishing (cooking/kitchen #35) | open | "knife vanish is in creative mod, none of these block and will go in 1.3.01": none of the four blocks 1.3.0; all go to 1.3.1 | 2026-12-01 | AskUserQuestion 2026-12-01 |
| R3 | 117 In Progress rows | open | Ship as built: content freeze at staging, the rows stay open and carry on | 2026-12-01 | AskUserQuestion 2026-12-01 |
| R4 | Testing rows and content tests | conflict check | Unchanged owner rule (deploy.md section 4, 2026-09-30): no content test before a deploy | 2026-09-30 | deploy.md 4 |

## 1. State on 2026-12-01

- Rows: 1129 Testing, 498 Planned, 117 In Progress, 38 Pinned, 14 Bug (none of them gate the release, R2 to R4).
- `unreleased.md`: 924 lines, 72 families, lint 0 errors (warnings only in frozen files).
- Dry run `build_deploy.py --dry-run --version 1.3.0`: 2 preflight errors, nothing written (section 2, B1).
- Rows that say "blocks the next release": `tooling/design-rules #4` (palette demo) is already off in
  `config/creativecommon-common.toml:146`; `electrified-blocks #6` (Faraday Glove texture default) applies only once
  the Faraday Gloves ship, which are not built (plan_shocked_electrified.md), so neither holds 1.3.0.

## 2. Blocking steps (in order)

| Step | Work | Check | State 2026-12-01 |
|---|---|---|---|
| B1 | Preflight errors: `spelling_docs` (one word) and `test_perf_hooks` (a hook pair over 5 ns with recording off) | `python3 tools/check_all.py --full` exits 0 | done 2026-12-01: full run had `test_perf_hooks` PASS, `test_perf_gen` failed under load and PASSes alone (4.9 s); PROC-20 learned the queue archive (first `archive --apply`); open at hand-over: `test_prefix_lint` 18 `BF-` prefixes in `plan_1.3.1.md` (plan session's work in progress) |
| B2 | Commit, then rebuild and install every own jar. Dirty builds: Yuushya Modelling, Creative Engineering, Creative Equipment, Creative Flesh, Creative Worldgen, Exposure. Source newer than the jar: Creative Delight, Creative Worldgen, Creative Magic, Creative Equipment, Creative Engineering. Built, not installed: Creative Calendar, Creative Delight, Creative Loot, Creative Devtools | `python3 tools/jarstamp.py pending` empty; no dirty-build warning in the dry run | done 2026-12-01: clean root build (Vinery and Oxidation members needed `clean` for their refmaps), 19 jars installed, `jarstamp.py pending` empty, no dirty-build or source-newer warning in the dry run |
| B3 | Pack manifest out of date with `mods/` | `python3 tools/gen_pack_manifest.py`, commit `pack/` | done 2026-12-01; the manifest now leaves out the development-only Power Grid jar, which staging skips (424 mods) |
| B4 | Display Delight dump older than the Creative Delight jar | `/dumpitemsbymod displaydelight` in game, then `tools/gen_display_delight_models.py` (then B2 for Creative Delight again if it changed) | done 2026-12-01: owner's dump 18:21; generator fixed 0 models, so Creative Delight needed no rebuild |
| B5 | Changelog: `unreleased.md` covers everything built since 1.2.02; split overlong bullets | `python3 tools/changelog_lint.py` 0 errors | done 2026-12-01: the one bullet over 300 characters split; lint 0 errors, no `unreleased.md` warning |
| B6 | Clean-up pass (skill `release` 2b): `qrun.py archive --apply` (21 sections eligible), file the 13 unfiled rows, `jarstamp.py prune`, `cleanup_check.py --report feature_writeup/status/cleanup_<date>.md` | report handed to the owner | done 2026-12-01: [cleanup_2026-12-01.md](status/cleanup_2026-12-01.md), 6 warnings left with reasons |
| B7 | Stage: `python3 tools/build_deploy.py --version 1.3.0 --notes "..."` (always pass `--version`: omitted, it bumps to 1.2.03). Config mode stays functional unless the owner asks for full | `deploy/DEPLOY_LOG.md` Payload line reported | done 2026-12-01: staged in `deploy/latest/`, update from 1.2.02, config functional, 402 files, 61.8 MB (DEPLOY_LOG Payload line) |
| B8 | Owner copies the payload, `sh apply.sh server|client <folder>`; on their word `--snapshot 1.3.0` | DEPLOYED.json mark | done: shipped to client and servers (owner, 2026-12-04); mark renewed the same day |

## 3. Not blocking (moved to 1.3.1)

Everything in [plan_1.3.1.md](plan_1.3.1.md): the R2 candidates, the open Bug rows and the publish errors. Content keeps
moving while B1 to B6 run; anything built after B7 goes to 1.3.1.

## 4. History

- 2026-12-01: plan written; rulings R1 to R3; B1 spelling fixed.
- 2026-12-01: B1 to B3, B5, B6 executed; B4 waits on the owner's in-game dump, B7 after it (notes drafted at hand-over).
- 2026-12-01: B4 done. B7 attempts: fixed the `botany_crops` self-match after the fresh dump and a `build_deploy` crash on the retired `rustic_upstream` snapshot category; ruling (owner, 2026-12-01): the Creative Worldgen change committed during staging (`609212f30`) ships in 1.3.0, Worldgen rebuilt and installed. B7 is blocked until the process slim-down sessions finish the TODO rows migration (`todo/rows_old/` -> `todo/todo.csv`), which fails `todo_rows`, `spelling_docs` and `test_prefix_lint` mid-run.
- 2026-12-01: B7 done after the TODO migration landed (fixed `user_checks.md` spelling and its test-line lint scope; `test_texturetools` timed out once under suite load, PASS alone). B8 is the owner's: copy `deploy/latest/`, `sh apply.sh server|client <folder>`, then `--snapshot 1.3.0`.
- 2026-12-02: `--snapshot 1.3.0` run on the owner's word (dev instance record, changelog frozen). 1.3.0 changelog reordered (category and label order, Diet Bonuses and Lunchboxes last) and Fixed bullets rewritten current-state-first under the new rule in changelog.md 3.6 (owner, 2026-12-02); payload copy and history hash synced. Open: `sh apply.sh server|client <folder>` on the player folders (owner); changes after B7 go to plan_1.3.1.md.
- 2026-12-04: B8 done, 1.3.0 shipped to client and servers (owner, 2026-12-04). `--snapshot` repeated the same day: the payload was copied out after the changelog reword.
