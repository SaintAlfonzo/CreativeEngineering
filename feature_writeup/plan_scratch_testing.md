# Scratch testing plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_scratch_testing.md --open`. Short ids (`#33`) are `generators-and-tests`
rows. Open decisions: CR-D2 in [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md) (`#46` only). Build notes per row:
[plan131_tooling_decisions.md](briefs/plan131_tooling_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| ST-1 | "these villagers will be the default in the pack and swapping them in the test isnt a solution" | Tests keep Minecraft Comes Alive (MCA) villagers on and test on them | 2026-12-04 | chat 2026-12-04 |
| ST-2 | "rewrite all of the older faulty rows, and any other rows with identified issues after this" | The row rewrite is the last step, after the tools it needs | 2026-12-04 | chat 2026-12-04 |
| ST-3 | "dont rerun rows, just rewrite" | Step 6 rewrites the rows; nothing is rerun or rehearsed for it | 2026-12-04 | chat 2026-12-04 |

## Order

The owner asked for the boots on 2026-12-04 (chat). One game JVM at a time, claim RUNNER.md first.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Driver and row text, no jar | `#32`, `#37` (log across midnight), `#34` (tool), `#41`, `#45`, `#52`, `#53` (lint) | agent | yes | offline tests pass | none |
| 2 One Creative Devtools and perfBot build | `#33`, `#37` (wait verb), `#38`, `#39`, `#51` | agent (impl) | yes, installed 2026-12-04; the later `eat` fix for drinks is source only | server verbs pass (r1204t, 4 rows); capture steps not run | none |
| 3 Boots that collect data | `#35` (census), `#34` and `#47` (fresh baselines) | agent | yes | done 2026-12-04: baseline `pack-2026-12-04`, targets for seed 8675309 | none |
| 4 Villager rows | `#53`, list below | agent | yes | r1204va stopped (ST-3): 10 PASS, 2 FAIL (`mod-integration #103`, `hearth-and-harvest #9`), SQ-MT-03 and SQ-SVA-03 not finished | none |
| 5 Lower priority | `#26`, `#30`, `#43`, `#44`, `#46` | agent | `#43`, `#44`: shot spec written | no client launched | `#46`: CR-D2 |
| 6 Rewrite every row with a known issue | `#40`, list below | agent | yes: issue list and old test queue | not rerun (ST-3) | none |

`#41` asks for a reminder on every TODO request; step 1 does it.

## Villager rows (`#53`)

`config/mca.json` replaces a villager only when its spawn reason is `natural` or `structure`. `/summon minecraft:villager`
with no NBT has the reason `command` and stays vanilla. With any NBT the villager is replaced on a later tick, keeps its
age, profession and offers, and loses its brain memories. Rows should summon `mca:male_villager` or `mca:female_villager`
and select `#zq:villagers`, which covers both kinds.

| Problem | Rows | Fix |
|---|---|---|
| Failed with MCA on, pass only because the row switches MCA off | SQ-MT-03 (golem cooldown) | The "slept recently" memory was lost in the replacement. Summon an MCA villager with the memory, else let it sleep with the `#38` verb. MCA does not override the golem code (read from the jar, not run) |
| Same | SQ-PF-13 (sleeping flag) | Its MCA half passes; drop the vanilla half and the restart |
| Same | SQ-FDB-07 (farmers on rich soil) | Only vanilla farmers were tested. Start MCA's harvesting chore with the `#38` verb. This also settles whether MCA farmers pass the vanilla farmland sensor ([farmers_delight.md](farmers_delight.md) says no) |
| Plain summon, so a vanilla villager was tested | SQ-VG-01, SQ-VG-02, SQ-VG-03 (gates and doors; the MCA path mixin was not exercised), SQ-HH-260, SQ-HH-261, SQ-HH-262, SQ-HH-263 (stomping) | Summon an MCA villager and rerun. SQ-HH-262 fails on a vanilla villager, so MCA is not its cause |
| Selector finds only vanilla villagers | SQ-GLD-14 (passed with no villager found), SQ-SVA-03 (probes failed, passed by the judge), SQ-PWG-59 (never run), SQ-HH-420 (cleanup only) | Select `#zq:villagers`; GLD-14 and SVA-03 need a rerun |
| `cdevtest kill minecraft:villager` makes a vanilla villager | SQ-FTH-36 (its player-killed villager; its FAIL is the cow, not this) | Kill an MCA villager |
| Cows stand in for villagers | SQ-CC-10 (Poison and Wither) | Use MCA villagers, allowing for their regeneration |

## Rows to rewrite (`#40`)

List: [scratch_row_issues.csv](briefs/scratch_row_issues.csv), a snapshot from 2026-12-04 taken while runs were going.
Make it again before starting step 6:
`python3 tools/scratch_query/qissues.py <newest rows dir> <newer batch dirs> --out feature_writeup/briefs/scratch_row_issues.csv`

| Issue | What to do |
|---|---|
| `verdict` | Rewrite batch faults and harness faults; judge open looks; find the cause of crashes and inconclusive rows |
| `lint` | Fix what the lint names |
| `empty` | Read the log: rewrite the row if its checks passed on nothing, leave it if only cleanup found nothing |
| `mca_off`, `villager` | Table above; other `villager` rows already ran on MCA villagers and need no change |

Also SQ-DM-01, SQ-WG30-C02b (bot never spawned) and SQ-CS-09 (box too large). Every rewritten row passes
`qrun.py lint`; no rehearsal (ST-3).

### Old test queue

- `#41`: 591 server and 33 client rows count as outdated because their `@sources` name moved plan docs; 119 of 360
  sections have no code list; 20 open TODO rows name missing files.
- Server rows: 16 to rewrite, 5 to rerun (SQ-BBQ2-08, SQ-EF-02, SQ-EF-06, SQ-META31-04, SQ-SB-03), 3 never run
  (SQ-SHB-04, SQ-SHB-06, SQ-SHB-11), 33 stale, 44 on hold, 200 drafts.
- Client rows: 19 to rerun, 83 never run, 494 drafts. Most drafts are in no batch yet.

## Running changes

- 2026-12-04: plan written; `#28`, `#42`, `#48`, `#49`, `#50` closed; tool rows moved here from
  [plan_1.3.1.md](plan_1.3.1.md).
- 2026-12-04: step 1 built. The owner asked to run the boots (steps 3, 4 and the rehearsals). `#46`: the owner asked which
  tests need the old jars: SQ-UPG-01 to -16 only, and both machines run 1.3.0 since 2026-12-04, so retiring them is
  proposed; not decided.
- 2026-12-04: step 2 built and installed (the install used `-PskipChecks`: three checks fail on docs of other plans); the
  `#41` code lists are in, 125 sections.
- 2026-12-04: step 6: every row of the issue list read, and rewritten where its text was at fault. SQ-RFX-02 and -04 now
  cover the old dump comparisons. Left as they are: product crashes (SQ-EFB-10, SQ-WGE-05b), SQ-EFB-21 (open ruling on the
  over-air limit) and SQ-UPG-10 (CR-D2). The issue list keeps naming a rewritten row until its next run.
- 2026-12-04: old test queue done, nothing run. 880 drafts: about 100 got steps, about 450 are hand checks in
  [user_checks.md](testing/user_checks.md), the rest are closed with a reason in the row. Still drafts: CQ-TPF-60 and -61
  (need a special jar), SQ-WG30-C02 and -D03 (owner), SQ-W3G-06M, SQ-W3G-08U and SQ-W2E-06F (wait on fixes).
  New steps are untested: expect text fixes on their first run.
