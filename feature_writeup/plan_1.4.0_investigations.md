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
| B5 | `gear/tuning #17`, `#22` | End knives: proposal only (damage table, recipe); nothing built |
| B14 | `recipes/wood #5`, `recipes/engineering #9` | Every Compat: report only (the water bucket recipes are in the build plan) |
| B15 | `items/starter-kit #1` | "compile a list of all the documentation books and list it next to the kit notes on what was excluded, and which needed to be manually removed vs just not given" (the kit change is in the build plan) |
| B22 | `merges/materials #4` | "render all 3 for me to decided the preffered for 1.4.0, reevaluate during crate and sack work": renders only, no merge |
| B25 | `gear/tuning #16` | Measure render and client memory per trimmable set, propose exclusions |
| B40 | `largecontent/mod-additions #7` | Miner's Delight overlap review (cave carrot rates and the bear dust removal are in the build plan) |
| B42 | `largecontent/mod-additions #5`, `creativedelight/members #6` | Report of what is left to merge; nothing changed |
| B43 | `dishes/ocean #6` | Caviar recipe list only (the caviar recipes of food plan 4.19 are built by the build plan) |
| B65 | `ui/loadingtips #3` | "accept, show me first, including the dropped tips": fact-check the proposals, hand over kept, edited and dropped tips; tip files are written only after the owner approves |

Also here: `gear/shields #4` (moved from [audit F](todo/cooking_1_4_0/audit_F.md) BUILD 1): the shield matrix and anomaly
pass of [its brief](briefs/gear_shields.md); suggested tag fixes go to the owner.

## Agent defaults (unconfirmed)

None.

## Order

| Step | Work | Rows | Needs a game | When | Run state |
|---|---|---|---|---|---|
| 1 | Reports from code, jars and dumps | B5, B14, B15, B40, B42, B43, `gear/shields #4` | no | any time | not run |
| 2 | Renders of the three nine-apple blocks | B22 | client capture | no build or test run active | not run |
| 3 | Trim set cost measurement and proposal | B25 | client | no build or test run active | not run |
| 4 | Loading tip fact check and the owner list ([plan_creative_tips.md](old_plans_need_execute/plan_creative_tips.md) steps 3 and 4; B67: which containers keep contents, which tips read a config) | B65 | no; in-game checks go to user checks | after the build plan finishes, so tips match what shipped | not run |

The build plan's tip code (B66, B67) does not wait for step 4; step 4 names which tips take the config gate.

## Execution prompt

Paste into a new session:

```
Execute feature_writeup/plan_1.4.0_investigations.md (audits, reports and proposals; it changes nothing in the pack).

1. python3 tools/session_role.py plan. Read CLAUDE.md, the plan, its decisions doc and the sources it links.
2. Ask me every question in one round at the start, then never prompt again: note the default you took.
3. Work the Order table. Write each report as feature_writeup/investigations_1.4.0/<name>.md with links to its
   evidence. Change no code, recipe, config, data or texture; a one-off report tool is allowed.
4. Steps 2 and 3 need a throwaway client: one game JVM at a time, testing/RUNNER.md idle and claimed (skill
   scratch-test). If another run holds it, do the other steps and record these as not run.
5. Log each row with tools/todo.py, commit your own files by path, push to agent_staging.

End: hand over links to every report and render, the choices I need to make, and what was not run and why.
```

## Running changes

- 2026-12-27: plan split out of the build plan; nothing run.
