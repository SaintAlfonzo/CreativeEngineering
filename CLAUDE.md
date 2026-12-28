# CreativeEngineering2 — working notes

Forge 1.19.2 modpack (KubeJS + in-tree Java mods). Repo root is the ATLauncher instance.

**Subsystem notes:** [table of contents](feature_writeup/agent_notes/README.md) (layout, mechanics, gotchas, crash
causes). Before changing a subsystem, grep the table of contents for it and read the linked notes.

**Process (2026-12-01):** every change is one row in `feature_writeup/todo/todo.csv` (via `tools/todo.py`); ordered
or multi-session work gets one plan doc, the running record several agents may add to. Its open questions go only in
`plan_<name>_decisions.md`, which shrinks with each answer and stays when empty, with a note saying so, for reuse by testing and fixes (owner, 2026-12-05). Writeups, test
lists and the changelog bullet update at plan or feature finish. Live checks are writeup tests plus the row's `tests` tier (no
scratch queue); UI and tooltip checks also go in `feature_writeup/testing/user_checks.md`. Every new or altered texture
gets a `sources.csv` row.

## Glossary and processes

Shorthand the user and docs use (spell out in player-facing text and changelog bullets):
CE Creative Engineering (pack, or the Engineering jar) | Common Creative Common (core jar) | CD Creative Delight | FD Farmer's Delight | IE Immersive Engineering |
IW Immersive Weathering | CR Create | PC PneumaticCraft | AM Alex's Mobs | D&D Create: Dreams & Desires |
S&D Create Slice & Dice | DH Distant Horizons | LC Lightman's Currency | RD Rustic Delight | SoL Spice of Life (Apple Pie) |
AE2 Applied Energistics 2 | JEI Just Enough Items | JEED Just Enough Effect Descriptions | WTHIT What The Hell Is That |
FTB Feed The Beast mods (Quests, Teams, Library) | NCH neoCraftHelper (`global.NCH`) | bd break down

Processes are project skills in `.claude/skills/`: `integration-report`, `add-mod`, `release`, `port`, `scratch-test`
(runs the owner asks for), `intake` (owner notes -> rows or a plan; ask the open items before building). When the
user asks for one, follow its skill.

## Preferences

- **Recipes and tags go through helpers, not hand-written events.** Recipes: `global.NCH`
  ([neoCraftHelper.js](development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/func/neoCraftHelper.js)); tags: `global.tags`
  ([tag_helper.js](development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/func/tag_helper.js)). No `e.shaped(...)` / `e.custom(...)` /
  `event.add(...)` in server scripts when a helper covers it; extend the helper instead.
- **Define each item once.** Ids live in `global.item` / `item_dict.js` (and block/fluid dicts, all in Creative Common's
  `kubejs_startup/creativecommon/_lib/`); scripts use those keys, not literal `namespace:id` strings.
- No emoji in any file. Own work is GPL-3.0-only (SPDX). Never publish claude.ai artifacts.
- **ALWAYS link images** when presenting them or asking for a decision on them (owner, 2026-12-08):
  [image-links-for-owner](feature_writeup/agent_notes/image-links-for-owner.md). Every picture or doc link is printed
  in a real reply text block, always: not only in thinking, a tool call or result, a dialog, or a subagent report; before
  a prompt, the text block comes before the tool call (owner, 2026-12-09, widened 2026-12-10).
- **Questions carry their own evidence** (owner, 2026-12-10). The editor folds tool calls, results and thinking into
  summary rows, and an open AskUserQuestion dialog can hide everything above it. Each question states the finding it
  rests on, names the items, links files and images, and each option says its concrete consequence (`preview` for
  values, code or tables). Evidence too long for a dialog: end the turn with a plain text message instead.
- Dates are ISO 8601 everywhere (`YYYY-MM-DD`, times `YYYY-MM-DD HH:MM`), never year-less `11-14` or `Nov 14`; American
  spelling and `->` arrows in prose (design_rules.md DR-L4b, DR-L7).
- **Privacy** ([privacy.md](feature_writeup/privacy.md), PV-1 to PV-9): no personal data of the owner (beyond the
  `SaintAlfonzo` handle and its noreply address) or of anyone else in any tracked, built or shipped file; no machine
  paths (relative, `~`, `<instance>`, `<scratchpad>`; scrub pasted `ls -l`/log output); player-data files (saves, logs,
  JEI world bookmarks, account and server lists) never tracked. New personal terms go in the untracked `.privacy_terms`,
  never in a tracked file. `tools/privacy_lint.py` enforces it; never accept its failures in `check_known.csv`.
- **Textures: human art or the owner's tools only.** Never draw, generate or pixel-edit a texture, pick its palette, or
  transform it with an ad-hoc script. Allowed: copy human art (upstream, vanilla, owner's), or run
  `textureswapper/palette_swap.py` / `combine_tex.py` / `scale_tex.py` / `upscale_sprites.py` on a source and palette
  the owner picked (ask when not given). Every new or altered texture (copies too) gets a row in
  `feature_writeup/texture_sources/sources.csv` (source, tool and its arguments, use) in the same session; rerun
  `python3 tools/texture_provenance.py --write`. That run also writes each approved row's (status `ok`) source and tool
  into the PNG's `recipe` metadata (`textureswapper/recipe_tex.py`), so write `tool` with its full arguments and
  `source` with repo paths or asset names. Rule and audit: [texture_sources.md](feature_writeup/texture_sources.md).
- **Tables are CSV** (header row, UTF-8, Python `csv` or `tools/table_io.py`); no new TSV files.
- Hand-edited config: also copy it to `configs_edited/root_config/<same path>` (or `server_config/`).
- Backports and ports: no old-version or cross-mod conversions. Never use advancements (the pack
  drops them all at load) for rewards or unlocks.
- Checking whether the game is running: process command lines are allowed, but the game's args contain the access
  token, so redact it in the same command and never print it raw. Use
  `ps -eo pid,etime,args | grep "[j]ava" | sed -E 's/(--accessToken|--uuid|--username)[= ][^ ]+/\1 ***/g'`
  (or `pgrep -x java` for pids only, then `readlink /proc/PID/cwd`). Never run bare `pgrep -af` / `ps -f` / `ps aux`.
- **Agent-to-agent messages** (subagents, forks, SendMessage): the first message says you are an agent and which task
  spawned you; every message states the goal, gives pointers (paths, row ids, doc names) instead of retyped content,
  and names the return format expected; that format ends with a `Links:` list (repo-relative paths of every image and
  doc the report names, files outside the repo copied in first), which the caller prints in its own reply text,
  since the owner never sees agent reports (owner, 2026-12-10). Agent type: `scratch-judge` judges scratch results, `doc-pass` does doc and
  TODO-row passes, `general-purpose` does Java, KubeJS and multi-file code. Delegation is provisional: when either side
  learns the brief is wrong (work already done, a false premise, a better owner), it says so in one line and the work
  is re-split.
- **Keep context lean.** Bash commands return only what the task needs (`head`/`tail`/`grep`, tail of build logs);
  grep or offset/limit big docs. Near ~150k context or at a natural break, add once: "Good point for a new session;
  status is in <doc>."

## Build and verify

- Build/install a mod: `./gradlew :<mod>:build --offline`, then `:<mod>:installToMods` (moves old
  jars to `jar_archive/displaced/`). A rebuild for testing is installed without asking. When the game is running,
  `installToMods` shows the owner a dialog (Install now, shown again while the game still runs / Install on exit /
  Skip); never replace a jar under a running game any other way. Every install is a row in `jar_archive/installed.csv`;
  `python3 tools/jarstamp.py pending` lists built, not installed jars (cite it instead of writing "not installed").
- Creative Delight and Creative Brewing nest their members: build/install via `:creativeDelight:` / `:creativeBrewing:`,
  never a member's own task. An edit to Creative Common's shared helpers or dicts (generator output included) needs a
  `:creativeCommon:` rebuild, install and restart ([pack-layout](feature_writeup/agent_notes/pack-layout.md)).
- **Checks.** `python3 tools/check_all.py` runs every headless test and lint (`--fast` under a minute, `--changed`
  only what the diff touches, `-v` output tails). `installToMods` runs `--fast --changed --code` (code checks and the
  privacy lint, no doc checks) first and refuses on a FAIL (`-PskipChecks` overrides, logged); `build_deploy.py` runs
  `--full`; the Stop hook reports (`--code` too). **At plan or feature finish** run `python3 tools/check_all.py --docs`
  (doc lints: spelling, ISO dates, plans, test lists, TODO rows) and fix its FAILs. Accepted failures go in
  `tools/check_known.csv` with a reason and date.
- **Session role.** At the start of a session, and whenever the work changes, run
  `python3 tools/session_role.py plan|impl|test`. The Stop hook follows it: `plan` silent; `impl` checks and counts
  only this session's own uncommitted code files (never docs or other sessions' files); `test` counts this session's
  own uncommitted run docs. Undeclared = `impl` with a hint. **Only one session runs `impl` at a time**
  (it runs the heavy Java and lint checks on every Stop, and parallel runs pin the CPU); any note-taking, doc, TODO,
  planning or review session declares `plan` as its first action, and a second code session waits or declares `plan`.
- **Commits.** Agents commit at the end of each plan phase, and at session end for any finished work left
  uncommitted, as the repo's configured author (the owner) with the Co-Authored-By trailer, then push with
  `git push origin HEAD:agent_staging` (never `main`; the owner merges). Stage only that phase's files by path
  (`.gitignore` is an allow-list; never `git add -A` / `.`), never the owner's unrelated uncommitted work; generated
  output in its own commit. If the push is not a fast-forward, stop and ask.
- Logic tests without the game: plain `javac`/`java` harness (creativeCommon `build/classes`, Mojmap, an
  `FMLEnvironment` stub first on the classpath). Live checks on a throwaway server or client run only when the owner
  says so (skill `scratch-test`).
- Script-only change: `/reload` is enough for server scripts; startup scripts, items and any Java change need a full
  restart. In-game symptom: grep `logs/latest.log` first.

## Done means

- **A change is a TODO row** (status, log, links), edited only through `tools/todo.py` (`add --family`,
  `set ID status=...`, `log ID "built ..."`, `move`). The row is the only place a task's status is written; the
  writeup it links holds how the feature works. Never copy row text into a plan or writeup: link the row id. Rows live
  in `feature_writeup/todo/todo.csv`; doc types (plan, design doc, writeup) and when to make one:
  [layout.md](feature_writeup/todo/layout.md).
- **Docs at plan finish or milestone, not per change.** The feature's writeup in `feature_writeup/` and its test list
  are updated when the plan finishes or reaches a milestone (or when a feature outside a plan finishes). New tests take
  their prefix from [test_prefix_index.md](feature_writeup/testing/test_prefix_index.md).
- **Player changelog: one bullet per plan on plan finish**, or per feature on feature finish when it is not part of a
  plan, in `kubejs/assets/creativecommon/changelog/unreleased.md`, under a family named after the feature. Rules:
  [changelog.md](feature_writeup/changelog.md) section 3.6 (terse, facts only, old value in brackets, fixes in past
  tense, no ids/file names/config keys/emoji). Never edit a deployed version's file. Dev-only changes and same-behavior
  ports get no bullet. Run `python3 tools/changelog_lint.py` after editing; say in the hand-over whether a bullet was
  added. Before any distribution, a review pass rewrites `unreleased.md` (merge, reword, drop bullets for reverted
  changes), then `changelog_lint.py` (skill `release`).
- **Textures:** a source row per new or altered texture, checked by check_all `texture_rows`:
  [texture_sources.md](feature_writeup/texture_sources.md).
- Hand over with the exact test IDs to run in game, and any jar still waiting to be copied to `mods/`.
