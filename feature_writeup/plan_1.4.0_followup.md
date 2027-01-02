<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 follow-up plan (2027-01-01)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch; any agent working on it adds to it.
Row status and row text stay in `todo.csv`: link row ids.

**State: built and tested 2027-01-02, five looks wait for the owner** (owner's execution prompt). It follows the unattended run r0101 ([plan_1.4.0_run.md](plan_1.4.0_run.md)).
Nothing was uploaded or published. Open: the looks in [user_checks.md](testing/user_checks.md), "1.4.0 follow-up, run r0102".

Rows: `python3 tools/todo.py find --plan plan_1.4.0_followup.md --open`, plus the rows of other plans named in Order.
Open decisions: [plan_1.4.0_followup_decisions.md](plan_1.4.0_followup_decisions.md).

## Adding to this plan

1. Each new item gets a TODO row (`python3 tools/todo.py add ... --plan plan_1.4.0_followup.md`); owner notes go through
   skill `intake`.
2. Put its row id in the Order step it fits, or in a new step before step 7. Java that touches a jar already in step 3
   goes there, so each jar is built once.
3. A question for the owner goes in the decisions doc; the answer becomes the next F ruling here.
4. Add one line to Running changes.

## Owner rulings

Answers of 2027-01-01 to the questions of run r0101 (source: AskUserQuestion). The RN ids are the run's.

| # | Item | Ruling | Date | Source |
|---|---|---|---|---|
| F1 | RN-D8, `decor-and-framed-blocks #9` | Both block recipes stay removed for the 7 metals with a hull; 4 ingots -> 2 hulls is the one recipe | 2027-01-01 | owner |
| F2 | RN-D9, `jei/jei-coverage #32`: "make them brewable with fugu slice + awkward as the base brew" | Awkward Potion + Fugu Slice brews the Dioxide potion, and it stays in JEI. Replaces the ruling of 2026-12-22 (no Dioxide brew). The Guardian Fillet brew stays removed | 2027-01-01 | owner |
| F3 | RN-D9: "define the dioxide effect" | The effect and its text stay as they are: air held at 2 of 300, harmless on land, drowning within about a second under water, stopped by Water Breathing, level II the same as level I | 2027-01-01 | owner |
| F4 | RN-D11, `pack/release #5`: "leave loot alone for now. fermented spider eyes stack to 64. pin the rabbit trap to food additions. approve the rest" | Taken over: diet value of the Fermented Spider Eye, Dragon Brew off the diet foods, the outpost's magma block, the name fixes, the Floral Planter in the physics list. Not taken: loot list, stack size, rabbit trap catches (`mod-integration #12`, version `food_additions`), and the 7 lists recommended against or without effect | 2027-01-01 | owner |
| F5 | RN-D7, `creativecommon/publish #3` | Closed; Create: Gravity left the pack on 2026-12-29 | 2027-01-01 | owner |
| F6 | RN-D5 and RN-D6, `publish-readiness #5` | Creative Common 1.1.0 was never uploaded. The two camera bag textures are the owner's own work, "highly derivitive of the lunch box textures, mark those as a source" | 2027-01-01 | owner |
| F7 | Camera bag screen without Apple Pie | Draw it with vanilla textures | 2027-01-01 | owner |
| F8 | Version numbers | Creative Common 1.4.0, Raspberry Pie 1.1.0 | 2027-01-01 | owner |
| F9 | `food-tuning #94` | Fixed in 1.4.0, in this plan | 2027-01-01 | owner |
| F10 | `pack/server #38` | Xaero biome blending goes off (world map and minimap), then the row closes; the launcher memory is at 6144 MB already | 2027-01-01 | owner |
| F11 | "skip screen looks for now" | Looks are not part of this plan's questions; they wait in [user_checks.md](testing/user_checks.md), "1.4.0 run r0101" | 2027-01-01 | owner |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Records | `publish-readiness #5` | agent | 2027-01-02 | no game needed | none |
| 2 Data and config | `pack/release #5`, `pack/server #38`, `jei-coverage #48` | agent | 2027-01-02 | tested, PASS | none |
| 3 Java | `potions #13`, `food-tuning #94`, `camera-bags #7`, `raspberry-pie-publish #50` | agent, one code writer | 2027-01-02 | tested, looks open | none |
| 4 Versions, build, install | `publish-readiness #14` | agent | 2027-01-02, 15 jars installed | tested, PASS | none |
| 5 Server tests | rows of 2 to 4 | runner | - | 2027-01-02: 4 of 4 PASS ([r0102](testing/scratch_run_2027-01-02.md)) | none |
| 6 Client tests | rows of 2 to 4, `jei-coverage #34` | runner | - | 2027-01-02: 7 of 7 checks PASS, 5 looks open ([r0102](testing/scratch_run_2027-01-02.md)) | none |
| 7 Close | all | agent | 2027-01-02 | - | the owner's looks close the rows |

### 1 Records

- Done 2027-01-02: the two bag textures are recorded ([sources.csv](texture_sources/sources.csv)), the LGPL-2.1 question is
  settled by [NOTICE-thirdparty-LGPL.txt](../development/exposureBackport/NOTICE-thirdparty-LGPL.txt) (LGPL 2.1 section 3
  lets the copy go out under GPL-3.0; the jar packs it at the next build of step 4) and the README credits the art.
- [Exposure README](../development/exposureBackport/README.md): rewrite the "Status" section of 2026-10-01 from
  [exposure.md](exposure.md).
- `configs_edited/root_config/config/solraspberrypie-client.toml`: an old copy in the wrong folder (the right one is
  `configs_edited/root_config/solraspberrypie-client.toml`). Compare the two, then remove the old one in its own commit.

### 2 Data and config

- The lists of F4, each from its generator, then compared with [generator_lists.csv](audits/2027-01-01/generator_lists.csv):
  `food_diversity` (Creative Delight resource), `sol_drink_blacklist` (both copies), `nether_swaps`, `name_audit`,
  `item_physics_audit`. Read the three changed names before taking them: two Incomplete Sandwich names and one Placed
  Cherry Pie. A name that gets worse stays as it was and is noted here.
- `stack_size_rules`: the Fermented Spider Eye stays at 64 through `FOOD_OVERRIDES` in
  [gen_stack_sizes.py](../tools/gen_stack_sizes.py), so the next generator run does not bring it back.
- The lists not taken will differ again on every run. Note them in the agent note
  [dumpall-refresh-workflow](agent_notes/dumpall-refresh-workflow.md).
- Xaero: `biome_blending` in `config/xaero/world-map/profiles/default.cfg` and `minimap_biome_blending` in
  `config/xaero/minimap/profiles/default.cfg`, both with their copies in `configs_edited/root_config/`. Update
  [perf.md](perf.md) 19, which says blending stays on. The game must be closed, or it writes the old value back.
- `jei-coverage #48`: lower levels of the Stockpile and Recovery books, and their place in the JEI order.

### 3 Java

- `potions #13`: Creative Brewing and Creative Delight. Update [hostile_delight.md](hostile_delight.md) 2.3 and its tests HTD-08
  to HTD-11, [effects.md](effects.md) and the effect page's source list. Both JEI brews hidden in r0101 come back. Close
  `jei/jei-coverage #32` with it.
- `food-tuning #94`: Creative Atmosphere.
- `camera-bags #7`: Exposure backport.
- `raspberry-pie-publish #50` (owner, 2027-01-02): Liquid Diet Log: smaller font for the `0/x` counts so the labels get more
  room, and "drinks" dropped from the type labels (Milk, Mixed, Warm). Raspberry Pie; test on the narrow and wide page.

### 4 Versions, build, install

- `publish-readiness #14`. The jar file names change: check that `installToMods` moves the old `creativecommon-1.3.0.jar` and
  `solRaspberryPie-1.0.0.jar` out of `mods/`, never two versions side by side.
- One build per jar. Jars with other sessions' commits are named in the hand-over.

### 5 and 6 Tests

| What | Side | Passes when |
|---|---|---|
| Dioxide brew | server | Awkward + Fugu Slice gives the potion, splash and lingering follow; Awkward + Guardian Fillet gives nothing; Poison II + Fugu Slice still gives Toxin |
| Dioxide in JEI | client | The potion has its brewing page; JC-40 is rewritten, because it expects no brew |
| Fleet-Footed view | client | Factor 1.125 on smooth stone (speed 1.25), unchanged on normal ground. The feel stays with the owner |
| Diet and stacks | server | Fermented Spider Eye: diet value 1.0909, stacks to 64. Dragon Brew does not count as a diet food |
| Enchanted books | client | Stockpile I to IV and Recovery I to III in JEI, in order |
| Camera bag screen | client | No `solapplepie` texture is requested; the look goes to the owner |
| Xaero | client | Both settings still off after a start |
| JC-36 | client | Create Additions' creative tab, read by the agent with the creative menu switched on for this one test |
| Boot | server and client | New versions load; no missing or doubled jar |

## Left out, with the owner

- Looks of r0101 and RN-D10 (F11).
- Marks RN-D1 to RN-D4, due before 1.4.0 is complete ([run decisions](plan_1.4.0_run_decisions.md)).
- Play: HUL-03, LTP-60 to LTP-62, Nether fog through portals, GUI scale 4, the Fleet-Footed feel after step 3.
- Releases: ATLauncher import of the starter zip (`releases #10`), signing tests 1 to 3 (`releases #11`), and
  SQ-PROC-14, the boot of the staged payload, right after 1.4.0 is staged (`pack/release #5`).
- Other sessions: the 12 wreck structures are unmapped in the structure catalog (ocean structures). The continent map
  cache of U7 is **not** to be deleted: the rivers session's maps run from it, and some of its files may be unique.

## Execution prompt

Paste into a new main session when the plan is complete.

```
Execute feature_writeup/plan_1.4.0_followup.md without my input. Read CLAUDE.md, the plan, its decisions doc and skill
scratch-test with its gotchas first.

You have my permission to run throwaway servers and throwaway clients, server and client together, and the jar installs
that testing needs, without asking. Never run on my saves.

1. Run ListAgents and ask each session what it holds; check git status, feature_writeup/testing/RUNNER.md and the
   redacted process list. Declare session_role plan, and impl only when no other session holds it. Never stop a process
   you did not start, and never stage or revert another session's files.
2. Do not prompt me. Where a choice is needed, take the safest default, record it in the decisions doc and go on.
3. Follow the Order table, including rows added since 2027-01-01. Never draw or recolor a texture. Never delete an item
   id without a swap entry. Never take an action that loses data, publish anything or upload anything.
4. A test passes only on a check that could have failed. A look is not passed: take the screenshot and list it for me.
5. One game at a time (a server and client pair counts as one). Fix each FAIL and rerun until none is left. A bug outside
   the plan's rows gets its own TODO row and is not fixed, unless it blocks the run.
6. Watch memory, swap, load, free disk and log age, and act only when a limit is crossed: under 8 GB free on /, under
   1.5 GB memory available, load above the core count for 5 minutes, no log output for 10 minutes.
7. After each step: log the rows, update Order and Running changes, commit that step's files by path, push with
   git push origin HEAD:agent_staging. If the push is not a fast-forward, stop pushing and say so.
8. Hand over with: rows built, passed, failed and left open with the reason; test ids for me to run; looks as picture
   links; jars built but not installed; what was deleted; files left uncommitted.
```

## Running changes

- 2027-01-01: plan written from the owner's answers on r0101. Nothing built or run.
- 2027-01-02: license question settled, texture rows and notice written (step 1). RN-D2 and RN-D4 found already answered.
- 2027-01-02: owner answered RN-D1 (partly), D3 and D10; Liquid Diet Log added to step 3.
- 2027-01-02, execution: steps 1 to 3 built. Found on the way: the "old" config copy of step 1 was the newer one except for the food
  order, so the right copy was first brought up to the live file. The drink blacklist also lost five drinks the pack removed on
  2026-12-28. Names: "Cherry Pie" is the pack's own name since 2026-12-28, so its old "Placed" rule is gone; the two Incomplete
  Sandwich names do not change in game.
- 2027-01-02: step 4 source: 12 jars need Creative Common 1.4.0 (checked against the published 1.3.0 jar); Labels and Magic stay at 1.3.0.
- 2027-01-02: step 4: 15 jars built and installed, the old Creative Common 1.3.0 and Raspberry Pie 1.0.0 moved to `jar_archive/displaced/`.
  The build stopped once on a lost refmap of Brewin', Vinery and Vintage ([root-gradle-build](agent_notes/root-gradle-build.md)); a clean of
  the three fixed it.
- 2027-01-02: steps 5 and 6, run r0102: 4 server and 7 client tests. One fault found by eye and fixed: the camera bag screen repeated the name
  plate of the pack's GUI pack (CB-12). Defaults taken are in the decisions doc (FU-D1 to FU-D4).
