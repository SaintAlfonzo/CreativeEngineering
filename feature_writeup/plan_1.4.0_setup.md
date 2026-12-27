<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 setup plan: structure, process, debugging and fixes (2026-12-24)

**Type:** plan ([layout.md](todo/layout.md) type b), and the run doc of its execution. The running record of this batch;
any agent working on it adds to it. Row status and row text stay in `todo.csv`: link row ids.

This is the first part of step 4 (build order) of [plan_finish_off.md](plan_finish_off.md): what is built before the
1.4.0 content. Open decisions: [plan_1.4.0_setup_decisions.md](plan_1.4.0_setup_decisions.md).

## Scope

99 rows, listed in Order. Left out: new content, balancing, ports and textures (the content phase); built rows
that only wait on tests (1.4.0+), except the defects of step 5; the CurseForge, upstream-jar and release records rows
(`creativebrewing/publish #3`, `publish-readiness #5`, `alcohol/vineryport #4`, `electrified-blocks #6`) and the pinned
`creative-split #15`, `pack/release #2`.

Borderline rows left to the content phase (move here if wanted): `creative-compat-publish #35`, `#48`, `#49`,
`food-tuning #68`, `gear/shields #3`, `jei/jei-coverage #31`, `#32`, `alcohol/vineryport #29`, `sweets #10`.

## Owner rulings

| # | Item | Ruling | Date | Source |
|---|---|---|---|---|
| S1 | Publishing rows | Only the player update pipeline (`releases #5`, `#6`) | 2026-12-24 | chat |
| S2 | Game runs | Throwaway servers and clients allowed, one game at a time | 2026-12-24 | chat |
| S3 | Run mode | Unattended | 2026-12-24 | chat |
| S4 | Audit rows | Prepare lists with a recommendation per line; cut or change nothing until marked | 2026-12-24 | chat |
| S5 | `alcohol/vineryport #25` | Grapes grow on the dirt tag and farmland; update the tooltips | 2026-12-24 | chat |
| S6 | `brewin-port #4` | "few drinks should give hunger (and show neither), drinks that give hunger but no saturation only show hunger". A drink with no hunger shows neither line; one with hunger and no saturation shows hunger only. Cut hunger on most drinks: list each drink with a proposed value, the owner marks it, then values change | 2026-12-24 | chat |
| S7 | `creative-compat-publish #64` | "give me a temp pipe icon and ill trace the outline" | 2026-12-24 | chat |
| S8 | `gameplay/tnt-and-portal #5` | Placement only (obsidian, crying obsidian) and the javadoc; the new Dark Fire behavior is content phase | 2026-12-24 | chat |
| S9 | `potions/effects #5` | Fix all three (held duration honored, thrown trident applies, packet cost measured) | 2026-12-24 | chat |
| S10 | `gear/tuning #7` | Dragon Anvil and Air Brake leave the dragon gear tag; Tarantula Hawk elytra joins the elytra tag | 2026-12-24 | chat |
| S11 | `loot/lootjs-layer #1` | Keep the empty shells for loot content; the row moves to the loot plan | 2026-12-24 | chat |
| S12 | `mod-integration #136` | Build one registration function and an auditor that reports, without overriding | 2026-12-24 | chat |
| S13 | `licence/cb #3`, `creativesplit/deps #27` | Rewrite the grape bush features as our own and move them into Creative Brewing, same ids | 2026-12-24 | chat |
| S14 | `creativedelight/members #2` | Move the ids to `creativedelight:` with aliases | 2026-12-24 | chat |
| S15 | `creativedelight/members #34` | Record only; no jar or script moves | 2026-12-24 | chat |
| S16 | `tooling/conventions #8` item 11 | Remove both remaps (old saves lose unloaded nests and camera bags, accepted) | 2026-12-24 | chat |
| S17 | Remaps and id translations | All are stopgaps to be removed eventually: inventory every one (jars and scripts, the S14 aliases included) and file a row per item with its removal point | 2026-12-24 | chat |
| S18 | `pack/server #12` | Distant Horizons off in every test that does not depend on it; player and server settings and heap unchanged; the row then closes | 2026-12-24 | chat |
| S19 | `privacy #3` | All outbound contacts off, Simple Hats downloads included | 2026-12-24 | chat |
| S20 | `largecontent/mod-additions #36`, `#73` | Make the crow nest Clearable, make the watering can water a ripe crop instead of harvesting, run the MCA bed check; Room For Two stays unless it fails | 2026-12-24 | chat |
| S21 | `creative-split #15` | Stays pinned | 2026-12-24 | chat |
| S22 | Defects on 1.4.0+ rows | All in this run (step 5) | 2026-12-24 | chat |
| S23 | `blockrunner #23` | Measure; if the cost is within noise, build per-stage speeds tuned to each crop's look, with the WTHIT line; else report and leave | 2026-12-24 | chat |
| S24 | `tooling/generators-and-tests #14` | log4j filter in Creative Common, driven by the acknowledge list | 2026-12-24 | chat |
| S25 | `largecontent/mod-additions #80` | Keep our chat key fix (MC-122477); finish the CQ-TPF checks | 2026-12-24 | chat |
| S26 | Dumps | "dumps are always authorized when needed", "but dumps dont override run rules" (a dump boot follows the one-game, jar and runner-claim rules); the run's end dump replaces the comparison baseline | 2026-12-24 | chat |
| S27 | CQ-RPI-127 | Food temperature and tooltip changes as in brewin-port #4 and the new temperature row; Dread Nog layout accepted | 2026-12-26 | chat |
| S28 | Q1 `alcohol/vineryport #28` | Continued growth on every fruit tree: a branch from the end of an existing log, about every 7 days; per-tree switch, size and sapling drops per the 2026-11-22 ruling | 2026-12-26 | chat |
| S29 | Q2 `dairy-fats-and-batter #4` | Build the cauldron on the sap boiling template (textures, times, rates); owner directs the texture swap | 2026-12-26 | chat |
| S30 | Q3 `blockrunner #23` | Keep the young crop speeds | 2026-12-26 | chat |
| S31 | Q4 | Apply the diversity values; regenerate the food diary drink list after the L1 values are in | 2026-12-26 | chat |
| S32 | L1 | Take the list; both egg nogs at 2 shanks | 2026-12-26 | chat |
| S33 | L2 | Nothing cut yet; rows to merge duplicates and to review each planned cut (building update) | 2026-12-26 | chat |
| S34 | L3 | Take all | 2026-12-26 | chat |
| S35 | L4 | Build the 6; row to review the other 22 later | 2026-12-26 | chat |
| S36 | L5 | Build the 10 runs | 2026-12-26 | chat |
| S37 | L6 keep unfolded | Sausage (needs a recipe review); bell pepper / ghost pepper; quiche; wild and grown crop processing; doughs with water or egg (rates mirror plain dough); chocolate cake (merge the slice items instead) | 2026-12-26 | chat |
| S38 | L6 changes | "milk or cheese" becomes cheese only; cakes take no third frosting and require the berry; corn husk and cob get identical processing rates, husk folded into the cob recipes; one kimchi recipe (4 cabbage leaves + salt + any of ghost pepper, cucumber, zucchini, onion, egg, sea pickle, beetroot, raw fish -> 4) | 2026-12-26 | chat |
| S39 | L6 rest | All other lines are folded | 2026-12-26 | chat |
| S40 | CQ-RLD-02 | Chase later | 2026-12-26 | chat |
| S41 | Owner looks r1225 | Later | 2026-12-26 | chat |
| S42 | Follow-up scope | S27 to S41 (whale oil and older). The later food family changes (plan_food_farming.md 4.15 and after) are not in it | 2026-12-26 | chat |
| S43 | Uncommitted work | The follow-up run commits the rulings, rows and textures first | 2026-12-26 | chat |
| S44 | `alcohol/vineryport #28` | One branch per 7 game days, no largest size (the size setting stays, unlimited in the pack) | 2026-12-26 | chat |
| S45 | Open items session | It may stay open and keep writing; the follow-up run works around it | 2026-12-26 | chat |
| S46 | `temperature #174` | Soul Sprout's pull, Spicy and the waterskin's direct change stay as they are; every other warm or cold food gives Warmed or Chilled | 2026-12-26 | chat |
| S47 | `dairy-fats-and-batter #4` | "exactly like sap, drop cooking pot recipe and only use cauldron": a full cauldron (3 blubber) boils down one level every 480 ticks to 1 level, which fills 1 bottle; no other route makes whale oil | 2026-12-26 | chat |
| S48 | L6 corn husk | The "cob" is the Corncob: Corn Husk joins the four Corncob recipes, its own 20% cornmeal recipes go | 2026-12-26 | chat |
| S49 | `dish-merges #3` | Build the slicing (any standard loaf but gingerbread cuts into 4 Bread Slice); sandwiches taking slices waits for plan_food_farming.md 4.15 | 2026-12-26 | chat |

## Agent defaults (unconfirmed)

- A1: `creativedelight/framework #5`: the config key list stays as built.
- A2: `blockrunner #22`: camera smoothing only (the row's 2026-12-05 ruling), no collision change.
- A3: `pillagers #11`, `mobs/tweaks #2`: no code change before the owner's look; the run prepares what to look at.
- A4: `performance-and-server #5`, `#20`, `#51`: measure and report; change code only where the pack is shown to be the cause.
- A5: [plan_performance_decisions.md](plan_performance_decisions.md) D11 and D12 look answered by work done since
  (`performance-and-server #40` Complete, `#33` fixed); record that there and keep the four ramp ceilings.
- A6: `performance-and-server #29`: check what became of the 2026-12-09 marks and their build row; build no new cut.
- A7: `alcohol/pack #2`: chilly places need two heat sources, comfortable places one.
- A8: `creative-compat-publish #64`: the temp icon is a copy of the Cob Pipe item texture (texture rule: copy only),
  with a `sources.csv` row, left as a file for the owner to trace.
- A9: `gameplay/blockrunner #8`: CQ-VH-02 is treated as a test fault first; fix the row, then rerun.
- A10: `privacy #3`: outside lookups with no switch of their own (update checks, supporter lists, address and weather
  lookups) are refused by a new Creative Common switch, `[privacy] blockModContacts` (default on). Lookups a player
  starts, skins and Mojang's session servers stay on. List: [privacy.md](privacy.md) 4.2.
- A11: `tooling/generators-and-tests #11`: foods new since the last dump were typed by hand after their closest
  neighbors (scones baked; muffins, donut and cookie sweet; Biomancy glands and withered marrow hazard; nutrient bar
  handheld; tofu and nutrient paste ingredient; soul sprout special).
- A12: `mod-integration #136`: Tempad keeps its own three slot messages (it does not depend on our jars); the audit covers it.
- A13: `dairy-fats-and-batter #4`: the whale oil cauldron is not built: no ruling gives its block, blubber per cauldron, time or
  output. The Cooking Pot recipe stays the route.
- A14: `ui/names #10`: only names a player can see were added; Immersive Portals' portal entities stay unnamed.
- A15: `creativedelight/members #53`: golden cakes take no slice back, since theirs is the plain Cake Slice.
- A16: `performance-and-server #13`: the search cache is on by default (`[jei] searchCache` in Creative Compat's client config).
- A17: `performance-and-server #59`: the pack counts Creative Worldgen as a required jar (75 of its data files use that jar's types); moving
  them into the jar is its own task, not done at the end of this run.
- A18: `alcohol/vineryport #28`: the fruit trees are the 12 Fruits Delight ones and Vinery's apple and cherry, wild and planted alike; a tree
  grows only while its chunk is loaded, one branch per 7 world days, and a branch only takes air, plants that give way and the tree's own leaves.
- A19: `dairy-fats-and-batter #4`: "only use cauldron" (S47) also drops the heated mixer recipe; the Spout and Item Drain still move oil between
  bottle and fluid. Fewer than 3 blubber do not boil. While it boils the cauldron shows oil.
- A20: `dish-merges #4`: Abnormals Delight's slice stays, Create Central Kitchen's is swapped into it.
- A21: `mobs/tweaks #17`: the three "measure first" mobs are measured and reported, not changed.
- A22: `temperature #174`: the 0 to 100 scale becomes the default of the `unit` setting and of the pack's config; the gauge by the hotbar stays in
  degrees Fahrenheit.
- A23: `dish-merges #3`: the loaves that slice are bread, cornbread, cauliflower bread, sourdough, and banana, cantaloupe and nether wart
  sourdough bread; garlic bread is left out (slice -> toast -> garlic bread would copy items), gingerbread too (owner).
- A24: `dairy-fats-and-batter #4`: a broken cauldron with blubber gives the blubber back; the block is `hearthandharvest:whale_oil_cauldron`;
  it and the sap cauldron are mined with a pickaxe.
- A25: `merges/dishes #15`: the one kimchi recipe gives no pickled pepper on the side.
- A26: `merges/dishes #15`: the plain cake's Spout recipe (750 mB frosting) became a Create mixer recipe (500 mB frosting fluid, baked base,
  red berry), because a Spout takes no berry (S38).
- A27: `alcohol/vineryport #28`: the switches are read at server start; a tree's first branch comes 1 to 7 days after it is first seen, then
  one per `daysPerBranch`; floating trees do not grow; branches take only air, replaceable plants, snow layers and the tree's own natural
  leaves, never a spot with a living thing in it; new peach leaves are fertile; saplings are cut to 25% only for trees switched on; one search
  reads at most 4096 logs; Fruits Delight's own apple tree (merged) is not covered.

## Order

Within a step, finish a shared jar's edits before building it once. One code agent at a time; no Gradle while a game is up.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 0 | Preflight: role, jars, baseline `/dumpall`, move-diff snapshot: `pack/release #5`, `creativedelight/framework #6` | agent | yes | dumps done (r1225a) | none |
| 1 | Test harness, tools, records (later steps are checked with them): `process #15`, `generators-and-tests #53`, `generators-and-tests #55`, `generators-and-tests #69`, `generators-and-tests #83`, `generators-and-tests #84`, `generators-and-tests #86`, `tooling/generators-and-tests #3`, `tooling/generators-and-tests #11`, `tooling/generators-and-tests #14`, `tooling/generators-and-tests #15`, `tooling/conventions #4`, `tooling/process #7`, `pack/server #12`, `food/placeable #2`, `privacy #3` | agent | yes | r1225b: 9 PASS, 3 rerun in r1225c | none |
| 2 | Code and data moves, shared helpers: `creativedelight/framework #4`, `creativedelight/framework #5`, `creativedelight/framework #11`, `creativedelight/members #2`, `creativedelight/members #34`, `creative-delight-members #8`, `creative-split #4`, `creativesplit/deps #27`, `licence/cb #3`, `dairy-fats-and-batter #4`, `tooling/conventions #8`, `loot/lootjs-layer #1`, `mod-integration #136` | agent | yes | r1225b SMO and VN rows PASS; the rest in r1225c | step 0 snapshot |
| 3 | Fixes: food, drink, farming: `alcohol/vineryport #5`, `alcohol/vineryport #25`, `alcohol/vineryport #28`, `brewin-port #4`, `brewin-port #6`, `brewin-port #9`, `vinery-port #7`, `vinery-port #8`, `creative-delight-members #6`, `creativebrewing/publish #24`, `crops #71`, `farming/crops #3`, `farming/crops #56`, `food-tuning #76`, `placeable-food #9`, `placeable-food #10`, `kitchen #47`, `kitchen #48`, `kitchen #49` | agent | yes | r1225c, client run | none |
| 4 | Fixes: world, gameplay, gear, UI: `temperature #169`, `temperature #173`, `earth-fill #3`, `gameplay/time #4`, `mobs/tweaks #2`, `pillagers #11`, `blockrunner #22`, `blockrunner #23`, `gear/tuning #7`, `gameplay/tnt-and-portal #5`, `potions/effects #5`, `creative-compat-publish #64`, `ui/names #10`, `ui/effects #1`, `loot-tables #7` | agent; owner for the icon outline and looks | yes | r1225c, client run | none |
| 5 | Defects noted 2026-12-24 on 1.4.0+ rows: `alcohol/pack #2`, `alcohol/brewinport #8`, `performance-and-server #52`, `pack/server #33`, `gameplay/tnt-and-portal #38`, `largecontent/mod-additions #90`, `farming/crops #36`, `farming/crops #51`, `gameplay/blockrunner #8` | agent | yes | r1225c, client run | none |
| 6 | Debugging and performance: `pack/server #8`, `pack/server #21`, `pack/server #38`, `performance-and-server #5`, `performance-and-server #12`, `performance-and-server #13`, `performance-and-server #20`, `performance-and-server #21`, `performance-and-server #23`, `performance-and-server #48`, `performance-and-server #50`, `performance-and-server #51` | agent | yes | r1225c, client run | none |
| 7 | Player update pipeline (steps 4b, 4c of plan_update_pipeline.md): `releases #5`, `releases #6` | agent | yes | PLU-05, -07 and the first half of -06 seen on a joined client (r1225p) | second start with other keybinds: owner |
| 8 | Audit lists for the owner to mark: `performance-and-server #29`, `mobs/tweaks #17`, `tooling/generators-and-tests #8`, `pack/server #35`, `merges/dishes #15` | agent, then owner | yes | lists written, wait for marks (L1 to L6) | none |
| 9 | Close-out: integration check rows, scratch run, dumps, docs: `largecontent/mod-additions #9`, `largecontent/mod-additions #36`, `largecontent/mod-additions #73`, `largecontent/mod-additions #80`, `creativedelight/members #53`, `process #11` | agent | yes | server runs to r1225zu, client lists, final dump r1225end and all checks done ([run doc](testing/scratch_run_2026-12-24.md) 1 to 12); left: SQ-PROC-14 right after staging | none |

Step notes:
- Step 0: the baseline dumps and `tools/cd_move_diff.py snapshot` must exist before any step 2 move.
- Step 1: `pack/server #12` is the test harness default (S18), so later server and client runs are lighter.
- Step 2: `tools/cd_move_diff.py diff` passes after each Creative Delight move; S16 and S17 are done with `conventions #8`.
- Step 5: owner detail for melting and kegs is [run doc](testing/scratch_run_2026-12-23b.md) 8.4; the failed looks are 8.5.
- Fix and retest loop (owner, 2026-12-24): every FAIL or crash the runs find is fixed in this run, the jar is rebuilt and
  installed, and the failed rows plus the rows of what the fix touches are run again, until none fails. A test fault is fixed
  and rerun the same way. Left open only: a look, art, or a choice that is the owner's, each named in the hand-over with its
  evidence. The final dump and `check_all.py` come after the last fix.
- Step 9: scratch test this plan's rows (skill `scratch-test`), then `/dumpall`, then
  `python3 tools/check_all.py --docs`, writeups, test lists, one changelog bullet group for the plan.

## Execution prompt

Paste into a new session:

```
Execute feature_writeup/plan_1.4.0_setup.md (the 1.4.0 setup plan and run doc). I am away: run unattended.

Start: python3 tools/session_role.py impl (no other session may be in impl). Read the plan, its decisions doc and
CLAUDE.md; per row use tools/todo.py show and its brief or writeup. Check each row's premise against the code before
building; a row already done is closed with evidence.

Work steps 0 to 9 in order. Rulings S1 to S26 are settled; do not ask them again. A new question gets the safest
default, is written in the plan's Agent defaults or the decisions doc, and work continues. Never take an action that
loses data or changes other players' worlds beyond S16.

Throwaway servers, clients and dumps are authorized, and dumps follow the same run rules as any boot: one game JVM at a time, no Gradle while one is up, Distant
Horizons off unless the row depends on it, watch memory and hangs. Install built jars with installToMods.

Use subagents where they help, one code-writing agent at a time. After each step: update the Order table and Running
changes, log the rows, commit only that step's files by path and push to agent_staging. Leave the other uncommitted
files in the tree alone.

End: a hand-over with test ids to run, owner looks, the lists to mark (drink hunger, block states, mob cost, feature
tests, perf scenarios), the pipe icon to trace, jars not installed, and whether a changelog bullet was added.
```

## Follow-up execution prompt

Before pasting: close the game. The "Open items for 1.4.0 update" session may stay open; no other session may build or
test. Paste into a new session:

```
Execute the follow-up of feature_writeup/plan_1.4.0_setup.md: rulings S27 to S45. I can answer at the start only;
after that I am away, so never prompt me again.

Start
1. python3 tools/session_role.py impl. Read CLAUDE.md, the plan, its decisions doc, skill scratch-test and its gotchas.
2. Check that no game JVM runs (redacted ps, CLAUDE.md) and RUNNER.md says idle. Run ListAgents and send the open
   items session one message (see below; do not wait for a reply). Read the rows below and check each premise against
   the code. Ask me every question this raises in one round, now.
3. Commit the uncommitted docs, rows, textures, NOTICE, fats.js, changelog, generation reports and mod_sides.md (S43),
   by path, and push to agent_staging. Leave config/, tools/ and the open items session's files alone.
4. Start the resource watch below.

The open items session (S45) records my later food rulings while you work. It is not a blocker.
- Message to it: you are the follow-up run of this plan; ask it to write only docs and TODO rows, through
  tools/todo.py, and to run no build, game, dump, git add or commit while you run.
- Its files: plan_food_farming.md and its decisions doc, food_families.md, food_family_review.csv, golden_food.md,
  plan_golden_buffs_decisions.md, plan_raspberry_pie_decisions.md, and any other file that changes without you
  writing it. Never edit, commit, revert or fix them, their lint FAILs included.
- Shared files: todo.csv only through tools/todo.py (it locks the file); committing it with that session's rows in it
  is fine. In any other shared doc, re-read just before a targeted edit; never rewrite the whole file.
- Shared git tree: commit with `git commit -- <your paths>` so its staged files stay out. No `git add -A`, stash,
  reset, checkout or restore. If index.lock exists, wait and retry.
- Re-read a row before building it. Rows it adds, and later rulings it records, are not in scope (S42); where one
  changes a row you are about to build, leave that part unbuilt and list it.
- If an install is refused only by checks on its files, use -PskipChecks for that install and say so in the hand-over.
  If it leaves uncommitted source under development/ or kubejs/ that a build or test would pick up, do the other steps
  first; if it is still there afterwards, leave that jar unbuilt and list it. Do not record perf numbers while it
  is loading the machine.

Scope (S42). Not in scope: plan_food_farming.md 4.15, the food family walk and any food ruling made after the whale
oil cauldron; breads-and-dough #3 to #10; the 1.4.0 content phase. Where a fold or merge below is reworked by one of
those later rulings (bread, dough, sandwich, wrap, toast), leave that line unbuilt and list it in the hand-over.

Build
- temperature #174 (S27), with brewin-port #4 (S32: audits/2026-12-24/drinks.csv; both egg nogs 4 hunger; the row
  log has the saturation display rules). Rerun CQ-HH-102.
- Food diversity values, then the food diary drink list (S31, after brewin-port #4).
- alcohol/vineryport #28 (S28, S44): every fruit tree; per-tree switch; growth speed (7 game days a branch) and
  largest size in config, no cap in the pack; sapling drops per the 2026-11-22 ruling.
- dairy-fats-and-batter #4 (S29): whale oil cauldron, food.md 3.22.1. Textures are already in the source.
- mobs/tweaks #17 (S34: audits/2026-12-24/alexs_mobs.csv, all of it). Measure before and after.
- tooling/generators-and-tests #8 (S35: the 6 lines marked build in feature_tests.csv).
- pack/server #35 (S36: the 10 runs in perf_scenarios.csv): build the plans, run them, report.
- merges/dishes #15 (S37 to S39: recipe_variants.csv, minus the kept-unfolded lines), dish-merges #2 and #4, and
  dish-merges #3 only as L6 ruled it.
- S30 (keep young crop speeds) and S33, S40, S41: record only; nothing to cut, chase or look at.

Order: shared helpers and dicts first; finish a shared jar's edits before building it once. One code-writing agent
at a time. Build, installToMods, then commit that step's files by path and push.

Test: write rows for everything above, run them on throwaway server and client (authorized, one game JVM at a time,
Distant Horizons off unless the row needs it). Fix every FAIL or crash, rebuild, rerun it and the rows near it until
none fails. Perf runs go last and alone on the machine. Then /dumpall, python3 tools/check_all.py and
python3 tools/check_all.py --docs.

Resource watch (whole run, with Monitor)
- Disk: / was 99% full with 5.4 GB free on 2026-12-26. Keep 8 GB free before every boot, build and dump. Below that,
  delete old run folders under perf/runs, oldest first, without asking. Keep perf/baselines, this run's folders and
  anything a run doc links. Never delete saves/, simplebackups/ or anything outside test output.
- Memory: 14 GB RAM, 4 GB swap already in use. No Gradle while a game is up. If available memory stays under 1.5 GB
  or swap keeps climbing, stop your own game by pid, find the cause, rerun.
- Hangs: a boot or row with no log output for 10 minutes is stopped by pid, diagnosed from its log and rerun.
- Load: if something else is loading the machine, do not record perf numbers; wait.

A new question gets the safest default, is written under Agent defaults or in the decisions doc, and work goes on.
Never take an action that loses data.

End: update rows (tools/todo.py), writeups, test lists and the plan's changelog bullets; commit and push. Hand over
test ids, owner looks, unbuilt lines, jars not installed, disk cleared, and whether a changelog bullet was added.
```

## Running changes

- 2026-12-24: plan written from a planning session; nothing built.
- 2026-12-24: steps 0 and 1 done: baseline dumps `perf/baselines/pack-2026-12-24`, move-diff snapshots, test tools, privacy switches, log
  acknowledger, agent notes ([scratch_run_2026-12-24.md](testing/scratch_run_2026-12-24.md)).
- 2026-12-24: step 2 done in code: loot tables, soft fluid ids, dict keys, curios registration, cauldron recipes; remap inventory
  [id_remaps.csv](id_remaps.csv) with rows `conventions #43` to `#53` (S17).
- 2026-12-24: steps 3 to 7 done in code, 11 jars built and installed; step 8 lists in
  [the decisions doc](plan_1.4.0_setup_decisions.md) L1 to L6; server run r1225c started.
- 2026-12-24: `performance-and-server #5` cannot run as written: the old jar set in `perf/runs/r1120nv/s54/srv/mods` was cleaned up.
- 2026-12-25: server runs r1225b to r1225x (2 wide runs, 438 rows of every server test section passed), client runs r1225c, h, i, y
  (165 client rows) and a joined client (r1225p); verdicts in the [run doc](testing/scratch_run_2026-12-24.md) 2 to 8. No failure is
  open except CQ-RLD-02 (one old load stays in memory once in single player).
- 2026-12-25: faults the runs found, fixed, installed and rerun: `/reload` memory (three holders), a KubeJS start race
  (`performance-and-server #54`), JEI multiblock and villager pages on a joined client (`performance-and-server #55`), the portal with
  Distant Horizons (CQ-BUG-07), the drink label, the Altimeter icon, the restore question's time.
- 2026-12-25: servers with their own settings (r1225z, r1225zr: 101 boots; [run doc](testing/scratch_run_2026-12-24.md) 9 and 10). Found
  and fixed: hovering mobs lifted out of snow (`blockrunner #45`), an error at server stop from map traders
  (`performance-and-server #58`), three small jar set faults (`performance-and-server #57`, `creative-delight-members #10`). Common,
  Atmosphere, Delight, Equipment and Worldgen rebuilt and installed 19:53; the rows near them run again in r1225zs.
- 2026-12-25: last reruns r1225zs, r1225zt and r1225zu (26 boots): no failure is left on the server. The upgrade from 1.2.02 showed 28
  furniture items without a replacement; fixed and passed (`performance-and-server #60`). Final dump r1225end (28 of 28, normal world)
  installed; against the baseline of 2026-12-24 nothing went missing except what the plan or a ruling removed. `check_all.py` and
  `check_all.py --docs` pass; every built jar is installed.
- 2026-12-26: follow-up S27 to S49 built and installed (`e674aa9c4`): `temperature #174`, `brewin-port #4`, `alcohol/vineryport #28`,
  `dairy-fats-and-batter #4`, `mobs/tweaks #17`, `tooling/generators-and-tests #8`, `pack/server #35`, `merges/dishes #15`,
  `dish-merges #2`, `#3` (slicing only) and `#4`. Defaults A18 to A27.
- 2026-12-27: follow-up tested ([run doc](testing/scratch_run_2026-12-26.md)): its server rows, 117 older rows near the changes, 19 client
  rows and the performance plan `followup`. Faults found and fixed: "Intoxicating Drink" missing on drinks without hunger, Cold Sweat's own
  line on the Soul Sprout, the pack's settings file still on the plus and minus scale. Open: `canning #28` and
  `performance-and-server #61`. Dump `pack-2026-12-27` installed; the diversity table and drink list (S31) come from it.
- 2026-12-27: not built: sandwiches, wraps and toast taking slices, garlic bread slicing (breads-and-dough #3 to #10 rule on them).
