<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 investigations: audits, reports and proposals (2026-12-27)

**Type:** plan ([layout.md](todo/layout.md) type b) and the run doc of its execution. Split out of
[plan_1.4.0_build.md](plan_1.4.0_build.md) (owner, 2026-12-27). Everything here ends in a report, list, proposal,
measurement or render for the owner; nothing changes the pack. Row status and row text stay in `todo.csv`: link row ids.
Open decisions: [plan_1.4.0_investigations_decisions.md](plan_1.4.0_investigations_decisions.md).

## Owner rulings

All 2026-12-27. Ids are the build plan's (rows are logged under them).

| # | Rows | Ruling |
|---|---|---|
| B5 | `gear/tuning #17`, `#22` | Replaced: ruled directly, build plan B70 and B71 |
| B14 | `recipes/wood #5`, `recipes/engineering #9` | Every Compat: report only (the water bucket recipes are in the build plan) |
| B15 | `items/starter-kit #1` | "compile a list of all the documentation books and list it next to the kit notes on what was excluded, and which needed to be manually removed vs just not given" (the kit change is in the build plan) |
| B22 | `merges/materials #4` | "render all 3 for me to decided the preffered for 1.4.0, reevaluate during crate and sack work": renders only, no merge |
| B25 | `gear/tuning #16` | Measurement postponed (build plan B73). Instead: renders of every trim on IE steel (with the updated engineering texture) and PneumaticCraft compressed iron, for the owner to rule whether they stay trimmable (B72) |
| B40 | `largecontent/mod-additions #7` | Miner's Delight overlap review (cave carrot rates and the bear dust removal are in the build plan) |
| B42 | `largecontent/mod-additions #5`, `creativedelight/members #6` | Report of what is left to merge; nothing changed |
| B43 | `dishes/ocean #6` | Caviar recipe list only (the caviar recipes of food plan 4.19 are built by the build plan) |
| B65 | `ui/loadingtips #3` | "accept, show me first, including the dropped tips": fact-check the proposals, hand over kept, edited and dropped tips; tip files are written only after the owner approves |

Also here: `gear/shields #4` (moved from [audit F](todo/cooking_1_4_0/audit_F.md) BUILD 1): the shield matrix and anomaly
pass of [its brief](briefs/gear_shields.md); suggested tag fixes go to the owner.

| B75 | `wood-recipes #1` | Added: list every wood type with what it is integrated with and propose adds and drops, in one report with B14 |
| B76 | run | Run before the build. When the reports are ready, ask the owner for rulings, and write rulings and approved follow-up work into the build plan |

`gear/shields #4` intended values: the code's, 40 to 100 percent physical (build plan B74); the matrix uses them.

## Agent defaults (unconfirmed)

None.

## Order

| Step | Work | Rows | Needs a game | Run state |
|---|---|---|---|---|
| 1 | Reports from code, jars and dumps | B14 with B75, B15, B40, B42, B43, `gear/shields #4` | no | done 2026-12-27 |
| 2 | Loading tip fact check and the list ([plan_creative_tips.md](old_plans_need_execute/plan_creative_tips.md) steps 3 and 4; build plan B67: which containers keep contents, which tips read a config) | B65 | no | done 2026-12-27 |
| 3 | Client renders: the three nine-apple blocks; every trim pattern on IE steel and compressed iron | B22, B25 | client capture, no other build or test run active | done 2026-12-27 |
| 4 | Question round on the results, then write them into [plan_1.4.0_build.md](plan_1.4.0_build.md) | all | no | done 2026-12-27 |

## Execution prompt

Paste into a new session, before the build run:

```
Execute feature_writeup/plan_1.4.0_investigations.md (audits, reports and renders before the 1.4.0 build).

Start
1. python3 tools/session_role.py plan. Read CLAUDE.md, the investigation plan and its decisions doc,
   plan_1.4.0_build.md, and the rows and sources each item links.
2. The owner rulings in both plans are settled; do not ask them again. Ask only what would stop a report from being
   made, all in one round at the start.

Reports (steps 1 to 3)
3. Write each report as feature_writeup/investigations_1.4.0/<name>.md: findings with file links, then each choice I
   need to make with your recommendation and what it would add to the build. State what you did not verify.
4. Change no code, recipe, config, data or texture in the pack. A one-off report or capture tool is allowed. Never
   draw, recolor or generate a texture.
5. The renders need a throwaway client: one game JVM at a time, no game JVM already running (redacted ps, CLAUDE.md),
   testing/RUNNER.md idle and claimed (skill scratch-test), Distant Horizons off, keep 8 GB free. If another run holds
   it, finish the rest first and check again; if still held, record the renders as not run.
6. A step that fails does not stop the others.

Results (step 4)
7. Print links to every report and image in a reply, then prompt me with AskUserQuestion on every choice, as many
   rounds as needed, including approval of the kept, edited and dropped loading tips. Each question states its finding
   and links its evidence.
8. Write into plan_1.4.0_build.md: one line per item under "Investigation results" (report link, my ruling), new
   rulings in its Owner rulings table (next free B number), and the approved work in its Order table and, where the
   execution prompt must know it, the prompt. Anything I defer stays listed as deferred. Do not build it.
9. Log every row with tools/todo.py (new rows for new work, version 1.4.0), run todo.py lint --changed and
   check_all.py --docs, commit only your own changes by path and push to agent_staging.

End: say what was added to the build plan, what was deferred, what was not run and why.
```

## Running changes

- 2026-12-27: plan split out of the build plan; nothing run.
- 2026-12-27: owner rulings B72 to B76; measurement postponed, trim renders added, prompt rewritten; nothing run.
- 2026-12-27: all four steps run. Reports in [investigations_1.4.0/](investigations_1.4.0/), images in
  [renders](renders/investigations_1.4.0/); rulings are build plan B84 to B98, open items OB4 and OB5. The remaining steel trim
  shots were skipped after the owner dropped both steel sets; the apple blocks from below came out black. Loading tips of 2.3 to
  2.15 wait for the owner's review.
