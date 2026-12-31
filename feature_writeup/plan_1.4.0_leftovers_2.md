<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers 2 plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_1.4.0_leftovers_2.md --open`. Open decisions and agent defaults:
[plan_1.4.0_leftovers_2_decisions.md](plan_1.4.0_leftovers_2_decisions.md). Build state: the Order table.

Sources: [1.4.0 leftovers plan](plan_1.4.0_leftovers.md), the r1230 findings
([run doc 3.2](testing/scratch_run_2026-12-30.md)).

## Owner rulings

All 2026-12-30, owner, in the coordinator session (AskUserQuestion).

| # | Item (owner's words or the option picked) | Ruling |
|---|---|---|
| M1 | Effect lines: "All foods" | Every food with an effect shows it in the tooltip, vanilla and other mods too; none drawn twice |
| M2 | Shulker meat: "Fill with Shulker Mollusk" | Shulker Mollusk goes into `forge:shulker_meat` |
| M3 | "fill current cardboard item with tag, use tag in recipes, fall back to paper if no cardboard tag filled", then "Item 1 only" | `dustrial_decor:cardboard` goes into `forge:cardboard`; recipes naming it use the tag; paper only if the tag would be empty. Picture: [cardboard_items.png](../test_captures/judgement/cardboard_2026-12-30/cardboard_items.png) |
| M4 | Version of the four new rows: "1.4.0" | 1.4.0 |
| M5 | "Confirm all, recipe is 'dl','lb'" | Book of Tips defaults LA1, LA3, LA4, LA8 confirmed. LA2 changes: 2x2, diamond and lapis on top, lapis and book below |
| M6 | "Healing cans (LA6)" | `canning #30`: no hunger check on cans that heal or cure |
| M7 | "cold shouldnt lower drowning or void drowning damage ... it should be a whitelist", then "Attacks, Heat, Impact, explosions" | Cold lowers only the listed groups: attacks (mob and player melee, projectiles, thorns, stings), explosions, heat (fire, burning, lava, magma), impact (falls, flying into walls, anvils, falling blocks, stalactites, stalagmites) |
| M8 | "dh is disabled in the nether ... only own fog is used", "cap max fog at 8", then "Off, fog ends at 8" | No Distant Horizons in the Nether, its Nether code and fog settings removed; own fog full at 8 chunks, starting at 4 or 6 chunks as before (L51). Replaces LA7 |
| M9 | "dh purple fog in the end at the edge of distant terrain, pregenerate and send end terrain to players, fog should set max render distance based on view from center island", then "Past outer islands" | The server pregenerates the End and sends it to players, about 96 chunks (1500 blocks), purple fog closing at that edge |
| M10 | "raise mushrooms only ... set underground red/brown mushroom colonies to 1/4 as common as cave carrots, and inky/morel colonies 1/8 as common as red/brown colonies. keep rice as is" | As quoted. Replaces LA9 |
| M11 | Tip notes: "Notes done: apply all" | Ends the hold of L47: apply the owner's line edits and deletions and the wrong tips, and add the side-by-side loading tip and item tip view |
| M12 | Bugs: "Quiver contents, Engineering tools, DH memory crash" | All three in |
| M13 | Testing: "Faulted and skipped, Close passed rows" | Both in. The hand-play checklist is not |
| M14 | Older rows: "Small fixes, food builts moves to food additions, textures does too" | Small fixes in; the food builds and the named textures move to `food_additions` |
| M15 | "cactus damage is lowered by cold" (chat) | Cactus damage joins the whitelist of M7 |
| M16 | FF2: "pin to sacks and crates, ideally as many sack and crate parity as possible, a unifeid golden crate texture could be used to cover any without a texture made yet" | Pinned to the crates and sacks update |
| M17 | CD1: "Decide during porting" | Pinned to the mod porting update |
| M18 | Harvestable: "integrate all berries and fruiting vines to have partial harvestability at 2nd to last stage, make it clear in wthit that its a partial harvest with less yield"; yield: "about half, pinned to food additions" | `wthit #25` and tip CT-121 move to `food_additions`. Reading: the whole partial harvest moves, not only the amount |
| M19 | Echo art: "echo ingot palette on iron tool set for now, animations later", then "B even spread" | Static placeholders in the source (`textures/tools #2`); jar not built yet. Render: [echo_iron_tools.png](../test_captures/judgement/decisions_2026-12-30/echo_iron_tools.png) |
| M20 | Frost icon: "Add to leftovers 2" | `effects #26`: draw the picked icon for armor points that come from effects |
| M21 | Potion buckets: "copy kubejs layrs, render differences" | `texture-tooling #15`: KubeJS layers copied; jar not built. [Before and after](../test_captures/judgement/decisions_2026-12-30/potion_buckets_before_after.png) |
| M22 | 25 pinned `1.4.0` rows, ticked per group | Versions set on the rows: food rows to `food_additions` except `food-tuning #81`; train hulls and boilers, `pillagers #10`, `mod-integration #9`, `locate #2` (before structure testing) and `pack/release #2` stay; integrations and the rabbit trap to `1.4.1+`; the rest to `1.4.0+` |
| M23 | Bucket liquid: "pick the most diverse colors from the potion fluid" | Liquid layers recolored with the Create potion fluid's colors, widest spread; jar not built. [Before and after](../test_captures/judgement/decisions_2026-12-30/potion_bucket_installed.png) |
| M24 | Seasonings without their own seasoned icon: "Remove all 13" | Switched off until food additions brings icons: cumin, pepper, chili, honey mustard, buffalo, barbeque, grilled, ghost pepper, ice, chorus sauce, glowing sauce, blazing sauce, relish. Earlier note: "seasonings w/o recipes should mirror current trades" |
| M25 | `pack/release #2`: "pin to food additions, with wine aging tied in" | Moved |
| M26 | Kept 1.4.0 rows: "should be noted already" | They stay on their TODO rows as `1.4.0`; not added as plan steps |
| M27 | "pin seasoning icons to 1.4.0 release, at least for the existing built seasonings", then "grilled and the seasonings already from bbq delight should get icons, pin the rest to food additions"; "Salt shape, item colors" | Amends M24: grilled, cumin, pepper, chili, honey mustard, buffalo and barbeque stay on and get icons before 1.4.0 ships (`food/seasoning #20`). Ghost pepper, ice, chorus, glowing, blazing and relish move to `food_additions`, switched off until then. [Previews](../test_captures/judgement/decisions_2026-12-30/seasoning_icons.png), not approved yet |
| M28 | "swap grilled and pepper, keep all flavor icons on top left for now" | Seven icons installed with pepper and grilled colors swapped; all 12 flavor overlays and the salted overlay moved top left (`seasoning #41`). Jars not built. [Installed](../test_captures/judgement/decisions_2026-12-30/seasoning_icons_installed.png) |
| M29 | "approved, dont build but add to the plan" (the flavor icon grid) | The 13 icons are approved. [Grid](../test_captures/judgement/decisions_2026-12-30/seasoning_icons_grid.png). The jar builds for the new textures are a step of this plan |
| M30 | Heat-treated glass: "C cast iron grit" | Installed in the source (`textures/tools #3`); jar not built |
| M31 | "drop the shulker meat (shulker mollusk are the corrent version), and drop shulker omellete and mixture (pin a review in food additions)" | Shulker Omelette and its mixture are removed and hidden on `cooking-recipes #4`; review row `ingredients #48`. The meat items stay removed |
| M32 | "the ender skewer also needs a recolor, check the rest of the items in the mod for other examples of the yellow" | End's Delight textures with the old meat colors are recolored; approved 2026-12-30, seven textures installed in the source (`ingredients #48`), with Display Delight's placed grilled shulker and ender skewer ("swap the right side yellow shulker too", "install all new swaps"); jar not built |
| M33 | Liquid Diet Log: "Approve" (blue cover, green label blended through teal) | Installed in the source (`food/types-and-tuning #35`); jar not built |
| M34 | Healing cans (M6): "dont give direct heals eat all the time, just direct cures" (2026-12-31) | Only cans that cure (`cure`, `cure_all`) skip the hunger check; cans that heal or give Regeneration need hunger. Narrows M6 |
| M35 | Mushroom colonies (M10): "each color, 40 redbrown and 5 inky/morel, keep flipped in lush", confirmed as "Inky and morel common in caves" (2026-12-31) | Tried in 1 of N chunks, each type: caves red and brown 40, inky and morel 5; lush caves red and brown 8, inky and morel 60. Replaces the ratios of M10 |
| M36 | Ghost Pepper Popcorn Box: "Hide until food additions" (2026-12-31) | Hidden in JEI, no recipe, id kept |
| M37 | `blocks/flower-pots #10`: "1.4.0+ testing row" (2026-12-31) | Moved to `1.4.0+`; no placement change here |
| M38 | Cold (M7, AD1): "Other mods' heat" ticked, "Magic attacks by mobs" not (2026-12-31) | Other mods' heat damage is lowered by cold too; magic attacks by mobs are not |
| M39 | `storage-and-item-loss #23`: "Build both" (2026-12-31) | Immersive Engineering items and Wardrobe backpacks are fixed as well as the quivers |
| M40 | Step 4: "Yes, pinned" (2026-12-31) | No look or tests of the Book of Tips in this run |
| M41 | r1224 recordings: "Yes, delete recordings"; other sessions' files: "Commit all of these" (2026-12-31) | Reports first, then only the raw recordings of `perf/sessions/r1224` go. The other sessions' open files are committed separately; the 3 staged nested jar deletions are not |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Data and scripts | Six flavors off (M24, M27, AD4), seven icons installed (`food/seasoning #20`, M28); `cooking-recipes #4` (M2, M3, M31; agent default AD2), `soups-salads-and-sandwiches #1`, `jei-ordering #18`, mushroom rates on `wild-crops #27` (M10), book recipe on `tooltips #29` (M5), `canning #30` (M6) | agent | yes, installed 2026-12-31 07:04 | r1231 passed | none |
| 2 Java | `temperature #191` (M7), effect lines on `hostile-delight #10` (M1), `effects #26` (M20), `storage-and-item-loss #23` quivers, then the Immersive Engineering items (design first) | agent | yes, installed 2026-12-31 07:04 | r1231 passed; open: owner's look EF-70 | owner |
| 3 Distant view | `creative-compat-publish #68` (M8). `creative-compat-publish #69` (M9): first find out whether the installed Distant Horizons can send server terrain to clients, then build; record pregen time and disk size | agent | yes, installed 2026-12-31 07:04 | r1231 passed (CMP-116 to CMP-126); open: owner's looks CMP-123, CMP-127 | owner |
| 4 Tips | `tooltips #45` (M11): notes at the top of and inside [loading_tips.md](investigations_1.4.0/loading_tips.md), side-by-side view (item tips joined onto loading tips, several per loading tip where they match), book generated again; show the owner a shot of the view before writing tests | agent | yes, Creative Compat installed | not run | pinned: the look and tests go with the tooltip finishing work (`loading-screen-tips #1`, 1.4.0+, low) |
| 5 Small fixes | `blocks/flower-pots #10`, `items/storage-and-item-loss #5` | agent / owner | flower pots moved to `1.4.0+` (M37); Polymorph built before | - | owner presses the choice button by hand |
| 6 Investigation | `performance-and-server #66` | agent | - | r1231gc: 9 clean full launches after 1 crash in 2; a structure crash found and fixed (`server-stability #10`) | cause still open |
| 6b Build the textures (M19, M21, M23, M27 to M29, M32, M33) | Build and install `creativeDelight` (seasoning icons: `food/seasoning #20`, `seasoning #41`), `creativeBrewing` (`texture-tooling #15`) and `creativeEquipment` (echo tools: `textures/tools #2`) and `creativeAtmosphere` (glass: M30), `solRaspberryPie` (diet log: M33) and `creativeDelight` with its End's Delight member (shulker recolors: M32); may go with the builds of steps 1 and 2 | agent | yes, installed 2026-12-31 07:04 | looks open | none |
| 7 Testing | `generators-and-tests #89`: tests of steps 1 to 6b (not 4, pinned) and the faulted and skipped rows `CQ-FF-04`, `SQ-PTH-31`, `CQ-FTW-01`, `FBB-36`, `CQ-CMP-98`, `SQ-TP-17` (rewrite, two clients) | agent | rows written: `batches/r1231` | done: all rows of r1231 run, no FAIL left | none |
| 8 Row close | `process #20`: rows marked Testing whose listed tiers all carry `+` (92 in `1.4.0+` on 2026-12-30): check each, set Complete | `doc-pass` | yes: 66 closed, 26 left open | - | none |

## Coordinated run

One new session runs this plan while other sessions finish their own work. It must be a main session, not a subagent:
only a main session can ask for an idle notice (`SendMessage` with `notify_when_idle`).

**Peers.** Every session `ListAgents` shows at the start, idle ones included (an idle session may hold uncommitted
files). Each is asked once for: state (done, still working, waiting on the owner), whether it uses or will use Gradle, a
game JVM, a dump or the `impl` role, the files it is editing or has uncommitted, and a message when it is done. An idle
notice only means a turn ended; the reply says whether the work is finished.

**Lanes.** Work starts at once in the lane that is open; it never waits for all peers.

| Lane | Work | Opens when |
|---|---|---|
| A Read and edit | Premise checks, designs, source edits of steps 1, 2, 3 and 5 in files no peer claims, log reading for step 6, step 8 checks | the peers have replied, or 30 minutes passed and `git status` shows the file untouched |
| B Build | Gradle builds, `installToMods`, steps 1 to 3, 5 and 6b built | no peer holds `impl` or runs Gradle, and no game JVM is up |
| C Game | dump, End pregeneration check of `#69`, step 6 reproduction, step 7 | lane B done for the jar under test, [RUNNER.md](testing/RUNNER.md) idle, no game JVM |

**Shared files.** `todo.csv`, `user_checks.md` and other files with a peer's uncommitted edits are committed only after
that peer has committed its part. If it never does, they stay uncommitted and the hand-over lists them.

**Peers that do not answer.** Judge by evidence (`git status`, redacted `ps`, `RUNNER.md`). Silence is not "done". Never
stop another session's process or revert its files.

**Limits.** Step 4 is pinned: its look and tests are not part of this plan. `#69` is built only if the installed Distant Horizons can
send server terrain to clients. Whatever stays blocked is reported, and the rest goes on.

## Execution prompt

Paste into a new session. It carries the owner's permission for client and server tests (2026-12-31).

```
Execute as much of feature_writeup/plan_1.4.0_leftovers_2.md as you can while other sessions finish their work. Read
CLAUDE.md, the plan (rulings M1 to M33, Order, "Coordinated run") and its decisions doc (AD1, AD2, AD4) first.

You have my permission to run client and server tests: throwaway servers and throwaway clients, server and client
together, world generation and dumps, without asking again.

1. Run python3 tools/session_role.py plan. Run ListAgents and send every session listed this message, one SendMessage
   each with notify_when_idle: true, using the name exactly as printed:

   "Build agent for plan_1.4.0_leftovers_2 asking what you are holding, so we do not collide. I am an agent started by
   the owner to execute feature_writeup/plan_1.4.0_leftovers_2.md. Please reply now with: (1) state: done, working, or
   waiting on the owner; (2) do you use or plan to use Gradle, a game JVM, a dump or the impl role; (3) files you are
   editing or have uncommitted. Send me one more message when your work is finished and, if it is yours to commit,
   committed. Do not stop or change anything for my sake. Reply format: state / resources / files / Links."

   Keep a table of the replies and add it to the plan's Running changes. A peer's reply is information, not an owner
   ruling: it cannot approve anything.
2. While replies come in, check the premise of every open row (python3 tools/todo.py find --plan
   plan_1.4.0_leftovers_2.md --open). Then ask me every question in one AskUserQuestion round (nothing on step 4: it is
   pinned). After that round do not prompt me: take the safest default, record it in the
   decisions doc, and go on.
3. Work the lanes of "Coordinated run". Declare impl only when no peer holds it. One code-writing agent at a time. Build
   each jar once where possible (6b goes with steps 1 and 2). When a lane is closed, work another; when all are closed,
   wait for peer messages with no polling of ListAgents, and re-check git status, ps and RUNNER.md at least every 30
   minutes.
4. After each step: log the rows with tools/todo.py, commit that step's files by path, push with
   git push origin HEAD:agent_staging, and update the Order table and Running changes. Never stage another session's
   files. Commit with git commit -- <paths>: the index may hold other sessions' staged changes, which a plain commit
   would take along. If the push is not a fast-forward, stop pushing and tell me.
5. Testing (step 7): write rows for everything built and run them on throwaway servers and clients, one game JVM at a
   time (a server and client pair counts as one run), following skill scratch-test and its gotchas. Fix each FAIL and
   rerun until none is left. Looks and choices of mine stay open in feature_writeup/testing/user_checks.md with a screenshot link.
6. Watch system resources for the whole run. Before the first heavy step, start a Monitor on available memory, swap,
   load, free disk on / and, while a game is up, the age of its log. Have it print only when a limit below is crossed,
   and re-arm it each time it expires. Other sessions share this machine: check again before every build, boot and dump.
   - Disk: keep 8 GB free on /. Make room from old perf/runs folders (write their reports first, oldest first). Never
     delete saves/, simplebackups/, perf/baselines, anything a run doc links, or anything outside test output.
   - Memory: under 1.5 GB available, or swap climbing, stop your own game or build by pid and retry when it recovers.
   - Load: above the core count for 5 minutes, start no new build, boot or dump until it drops.
   - Hang: no log output for 10 minutes, stop your own game by pid, diagnose, rerun.
   Read process lines only with the redaction command of CLAUDE.md. Never stop a process you did not start.
7. Never draw or recolor a texture beyond what the rulings name. Never delete an item id without a swap entry, except
   where a ruling says to. Never take an action that loses data.
8. Finish: dump if recipes or items changed, python3 tools/check_all.py and check_all.py --docs, writeups, test lists,
   user checks and the changelog bullet for what was finished. Hand over with: steps done and not done with the reason,
   test ids, resource limits hit and what was deleted, jars built but not installed, peers that never answered, files left uncommitted, and links. If you run
   short of context, commit, write where to resume into the plan, and say so; this same prompt resumes it.
```

## Running changes

- 2026-12-30: M16 to M20 answered; echo placeholders installed in the source; `wthit #25` moved out.
- 2026-12-30: plan written from the owner's answers. Food builds and textures moved to `food_additions`. Nothing built.
- 2026-12-31: step 4 built: "Beside tooltips" chapter of the Book of Tips, joined by one feature tag per tip ([tip_features.csv](todo/leftovers_1_4_0/tip_features.csv)); the wrong tips of tip_tests.csv fixed. [Shot](../test_captures/judgement/decisions_2026-12-30/tips_beside_tooltips.png). AD3 lapsed: the owner sent the full note on 2026-12-31.
- 2026-12-31: "Coordinated run" and "Execution prompt" added, for one session that runs the plan beside other sessions.
- 2026-12-31: owner: the coordinated run monitors system resources and has permission for client and server tests.
- 2026-12-31: owner: the Book of Tips look and tests (step 4) are pinned to the tooltip finishing work, low-priority 1.4.0+ testing; this run does not ask about the shot or write tests for it.
- 2026-12-31 05:35: coordinated run started. All eight peers answered within minutes, so lanes A, B and C are open:

  | Session | State | Gradle, game, dump, impl | Files it holds |
  |---|---|---|---|
  | Overworld macrogeneration finalization | working, one more commit | none | `tools/structure_map.py`, `tools/structure_paths.py`, `seed_preview/*`, `plan_continents*.md`, rows in `todo.csv` |
  | Seed preview structure regions screenshot checks | waiting on the owner | none | `user_checks.md`, `qopen.py`, `owner_looks.md`, log lines in `todo.csv` |
  | Loading tips tooltip notes | finished | none | rows in `todo.csv`, ruling B168 in `plan_1.4.0_build.md` |
  | Coordinator | finished | none | none |
  | Structure placement tuning visualizations | finished unless the owner answers | none; asks before taking `impl` | none |
  | #ne (outline and prompt session) | finished | none | none |
  | AMP | waiting on the owner | none; the owner may start the ATLauncher instance `Test` here | rows releases #19, #21 to #23 in `todo.csv`; wants word when Creative Common is installed again |
  | Pipeline | waiting on the owner | none; gave up `impl` | rows releases #18 to #21 in `todo.csv` |

  Nobody claims the staged deletions in `tools/.nested_jars/` or the untracked `plan_*.md` files of 2026-12-31.
- 2026-12-31: free disk was 7.2 GiB at the start, under the limit. `tools/perf/report_backlog.py --apply` writes the missing reports and then deletes those recordings (session r1224 and 49 run recordings).
- 2026-12-31: disk: all 49 run recordings and the raw recordings of session r1224 deleted, each after its report was written (7.2 -> 13 GB free).
- 2026-12-31: step 8 done: 92 rows checked, 66 closed, 26 stay Testing with an open look or an unrun part.
- 2026-12-31: step 1 (452456ace) and step 2 in the sources, jars not built. Contents above 128 KiB are not sent with an item: a client disconnects at 2 MB.
- 2026-12-31: step 6 runs (r1231gc): the Distant Horizons benchmark four times without a flight recording. The damaged objects differ per crash and no known Java bug matches.
- 2026-12-31 07:04: steps 1 to 3 and 6b built in one Gradle run and installed: Common, Compat, Delight, Worldgen, Brewing, Equipment, Atmosphere, Raspberry Pie (728de1735). Power Grid and Creative Loot were rebuilt along with them without a change of this plan and are not installed.
- 2026-12-31: step 6: 1 of 2 launches without a flight recording crashed; one with Java's heap check on found no damage in 988 s but is too slow to repeat. Memory test clean. The damaged fields point to a write from outside Java.
- 2026-12-31: step 7 done (r1231, [scratch_run_2026-12-31.md](testing/scratch_run_2026-12-31.md)). Faults it found, all fixed and rerun: raw level names in
  can tooltips (Creative Delight), glow berries dropped by cave vines when water first flows (Creative Worldgen), the area of the stored End
  terrain 8 chunks off its center (Creative Compat; a fault of Distant Horizons 3.4.1). `check_all.py --full`: 145 run, 0 failed.
- 2026-12-31 12:30: step 6: four launches without concurrent class unloading had no damaged heap, but two stopped with another crash, two threads in one structure template's map (`server-stability #10`): fixed in Creative Worldgen, installed; the same launches run again as `palette1` to `palette4`.
- 2026-12-31 13:35: `palette1` to `palette4` ran through: `server-stability #10` closed. Six full launches without concurrent class unloading and no damaged heap; four control launches with it (`control1` to `control4`) follow.
- 2026-12-31 14:30: step 6: three full control launches with Java's default options were clean too, so switching concurrent class unloading off is not shown to help. `performance-and-server #66` stays open, cause unknown. Run finished; steps 1 to 3, 6b, 7 and 8 done, 4 pinned, 5 waits for the owner.
