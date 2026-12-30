<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers plan: open builds and row cleanup (2026-12-29)

**Type:** plan ([layout.md](todo/layout.md) type b) and the run doc of its execution. It follows
[plan_1.4.0_build.md](plan_1.4.0_build.md). The running record of this batch; any agent working on it adds to it. Row
status and row text stay in `todo.csv`: link row ids. Open decisions (none waiting):
[plan_1.4.0_leftovers_decisions.md](plan_1.4.0_leftovers_decisions.md).

## Scope

| Set | Source |
|---|---|
| 32 build rows (L2 moves three out) | The "ready to build" list of 2026-12-29, premise-checked the same day (below) |
| Relayed changes | L9, L10: rows of B159 to B167, `food-tuning #91`, the LB-25 lunchbox bug |
| 81 bookkeeping rows | [food table](todo/leftovers_1_4_0/bookkeeping_food.csv), [other table](todo/leftovers_1_4_0/bookkeeping_other.csv): class, proposed status, evidence and leftover per row |

Left out: rows waiting on art, investigations and release rows. The premise checks and the tables read code and result
docs; nothing was run. Check each premise again before editing.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| L1 | "build a plan to build and execute" the ready list, "including the bookkeeping leftovers" | Scope above | 2026-12-29 | chat |
| L2 | large items | `tooltips #29` Book of Tips and `jei/jei-coverage #2` stay; `items/storage-and-item-loss #1` is 1.4.0+; gummies and rock candy (`baking/sweets #1`, `#2`) are food additions | 2026-12-29 | AskUserQuestion |
| L3 | testing | Throwaway servers and clients | 2026-12-29 | AskUserQuestion |
| L4 | `cakes-and-pies #1` | "egg on portal, cake is pinned to food additions" (read as: the egg returns to the exit portal after each kill and the cutting is built here; the cake itself is food additions) | 2026-12-29 | AskUserQuestion |
| L5 | `dishes/meals #10` | "give mantis shrimp rice, cooked rice or fried rice and it turns it to shrimp fried rice"; joke tooltip (already built); the value stays 20 | 2026-12-29 | AskUserQuestion |
| L6 | `dishes/meals #37` | "add jam colors and other toppings in food additions, leave for 1.4.0" | 2026-12-29 | AskUserQuestion |
| L7 | `jei/jei-coverage #2` | "row plus hoe/shovel useage, rich soil, neapolitan cauldrons, map washing" (no Botania flowers) | 2026-12-29 | AskUserQuestion |
| L8 | `tooltips #29` | Loot: "libraries and librarian houses commonly, rarely in all dungeons, needs adjustment in creative loot"; families by owning feature, list shown before generating | 2026-12-29 | AskUserQuestion |
| L9 | relayed rulings | B159 to B167 of [plan_1.4.0_build.md](plan_1.4.0_build.md) are built by this plan | 2026-12-29 | owner, relayed by session "Build_1_4_0 resume" |
| L10 | publish scope | Fix before publish: lunchbox loses food when moved in the creative inventory (test LB-25), `food-tuning #91`. In 1.4.0: `cans/canning #20`. Off 1.4.0: the pinned pie, cake and can rows of the build plan, item frames taking fluids (CF87) | 2026-12-29 | owner, relayed by the same session |
| L11 | `jei-coverage #34` | "this is a creative only item, it should follow the rest of creative only items, and certainly be visible in creative". Creative Additions' energy block leaves `removed_items.js` and joins `physics/jei_creative_only` | 2026-12-29 | chat |
| L12 | `tooltips #29` | "can the book also be configured to hide tips that are disabled by config? if so, these tips should be their own family sorted last and clearly marked as disabled". Agent default, unconfirmed: shown unless the option is set; check Patchouli's entry flags first | 2026-12-29 | AskUserQuestion |
| L13 | `ui/tooltips #2` | "build as drafts, all tooltips need review in 1.4.0+ which includes the remaining loading tips, 1.4.0+ will also include an item to add tips to as many items and features as possible" (two new 1.4.0+ rows) | 2026-12-29 | AskUserQuestion |
| L14 | `items/storage-and-item-loss #5` | "modded furnaces and ovens, create crafting blueprint" (Curios and Cosmetic Armor grids not chosen) | 2026-12-29 | AskUserQuestion |
| L15 | `structures/rates-and-groups #1` | Two underground groups (dungeons, cabins) as the brief lists them; a before and after estimate table goes to the owner before rates are built | 2026-12-29 | AskUserQuestion |
| L16 | `structures/terrain #8` | Stop carving, same height | 2026-12-29 | AskUserQuestion |
| L17 | `misc-gameplay #7` | "void starts at 0 (for damage), lack of air and void air bubbles is present everywhere in the end" | 2026-12-29 | AskUserQuestion |
| L18 | `misc-gameplay #7` | End rate: "1/3 the speed of normal drowning", chosen as a third as fast: 45 s of air, then 1 heart every 3 s (replaces the row's twice the drowning speed) | 2026-12-29 | chat, AskUserQuestion |
| L19 | `interface #32` | Daylight captures P6, P7, P9, P10, P11, P12, P14 of the [sheet](renders/panorama_picks_2026-12-29.png), plus End capture P5; random order; today's static picture is dropped | 2026-12-29 | AskUserQuestion |
| L20 | `interface #32` | "nether and end panoramas should only be unlocked when a player has entered the nether or end on the last world/server they joined" | 2026-12-29 | AskUserQuestion |
| L21 | `potions/potions #7` | "proposed (needs review and better integration in magic), but with lavawalker as an fermeted spider eye brew of water walker": Water Walker lily pad, Magnet iron block, Experience bottle o' enchanting, no Allure brew | 2026-12-29 | AskUserQuestion |
| L22 | `ui/loadingtips #3` | CT-121 is held for the Harvestable review | 2026-12-29 | AskUserQuestion |
| L23 | `gameplay/blockrunner #5` | The agent prepares a grouped list to mark | 2026-12-29 | AskUserQuestion |
| L24 | `tooltips #18` | Moves to 1.4.0+ with the tooltip review | 2026-12-29 | AskUserQuestion |
| L25 | `food/seasoning #1` | The capped extra hunger is dropped; the row closes | 2026-12-29 | AskUserQuestion |
| L26 | `dishes/ingredients #9`, `food/types-and-tuning #13` | The unruled cheese extras and family rules move to `food_additions`; the rows close | 2026-12-29 | AskUserQuestion |
| L27 | `pack/server #21` | Moves to the building update | 2026-12-29 | AskUserQuestion |
| L28 | `farming/wild-crops #4` | The trader keeps the strawberry and salmonberry pips; the note is corrected | 2026-12-29 | AskUserQuestion |
| L29 | `food-tuning #15` | Fill the Food Dictionary sort now from today's JEI order | 2026-12-29 | AskUserQuestion |
| L30 | `structures/rates-and-groups #1` | Option B of [underground_rates.md](todo/leftovers_1_4_0/underground_rates.md): about a third fewer (was LD1) | 2026-12-29 | owner, relayed by session "Coordinator" |
| L31 | same row, underground bunker | "yes, let it generate rarely, prioritize generation under mountains and other high terrain" (was LD2) | 2026-12-29 | owner, relayed by the same session |
| L32 | `misc-gameplay #7` | "Everywhere": 45 s of air, then 1 heart every 3 s on any End trip without both a diving helmet and a filled backtank (was LD3) | 2026-12-29 | owner, relayed by the same session |
| L33 | `tooltips #29` | The 17 families of [tip_families.md](todo/leftovers_1_4_0/tip_families.md) as listed. "other defaults are approved": Nether and End tips hidden in the book until the first visit, no librarian gift, 20% per library chest, 30% per librarian house chest, 2% per dungeon chest (was LD4) | 2026-12-29 | owner, relayed by the same session |
| L34 | `interface #32` | "1024 px": the captures ship at 1024 a side, shrunk with Pillow Lanczos (was LD5) | 2026-12-29 | owner, relayed by session "Coordinator" |
| L35 | `structures/rates-and-groups #1`, bunker | "Prefer, not require": mostly under high ground, sometimes under lower ground | 2026-12-29 | owner, relayed by session "Coordinator" |
| L36 | `cans/canning #20` | "Golden goes farther": golden chorus cans teleport farther than the plain fruit; the other defaults stay | 2026-12-29 | owner, relayed by session "Coordinator" |
| L37 | `misc-gameplay #7` | "keep all, but almost all of the gravity features should be build by a pack feature already, identify if the mod can be removed now or with small tweaks" (Create: Gravity; report before removing) | 2026-12-29 | owner, relayed by session "Coordinator" |
| L38 | `potions/potions #7` | "water walker needs a new blue fluid"; Magnet from a Thick Potion and the rock salt tray rule stay | 2026-12-29 | owner, relayed by session "Coordinator" |
| L39 | `items/storage-and-item-loss #5` | A hung Crafting Blueprint crafts what its icon shows: "Keep" | 2026-12-29 | owner, relayed by session "Coordinator" |
| L40 | `ui/tooltips #2` | Draft texts: "review later when all tooltips are reviewed" (`tooltips #43`) | 2026-12-29 | owner, relayed by session "Coordinator" |
| L41 | `dishes/jams #3`, bread cans | "all canned bread merged into 1 can, follows vanilla bread". On hold: which cans are included (golden and effect breads) is being asked | 2026-12-29 | owner, relayed by session "Coordinator" |
| L42 | `ports/fungiport #2` | "Keep mod values": the six Fungi foods outside their bands stay | 2026-12-29 | owner, relayed by session "Coordinator" |
| L43 | `food-tuning #91` | "Hide it there too": removed foods leave the eaten list as well. Read as: the display and its count; the saved record stays | 2026-12-29 | owner, relayed by session "Coordinator" |
| L44 | `misc-gameplay #20` | Create: Gravity is removed "In 1.4.0": the low gravity rules in Creative Atmosphere stop depending on it, then the jar goes (was LD6). With void air switched off the End has no air rule: accepted | 2026-12-29 | owner, relayed by session "Coordinator" |
| L45 | same row, the guard patches for Create: Gravity | "delete, fail to start game if create gravity and creative atmosphere are both loaded, leave log note about creative atmosphere implementing and being incompatible with create gravity" | 2026-12-29 | owner, relayed by session "Coordinator" |
| L46 | `dishes/jams #3`, bread cans (completes L41) | "all but golden, gilded adzuki and sweet roll", read as: Golden, Gilded, Adzuki Bun and Sweet Roll cans stay; Garlic, Cauliflower, Cantaloupe, Banana, Honey, Cornbread, Sourdough and Nether Sourdough cans become Canned Bread. The breads themselves are unchanged | 2026-12-29 | owner, relayed by session "Coordinator" |
| L47 | loading tips, `interface #46`, `tooltips #29` | "Wait for my notes": no tip changes until the notes in [loading_tips.md](investigations_1.4.0/loading_tips.md) are finished, the 8 wrong tips included; the book is generated again then. The noted potion bucket and loading tooltips: "Later" (was LD7) | 2026-12-29 | owner, relayed by session "Coordinator" |
| L48 | `gameplay/blockrunner #5`, outlier groups 1 to 9 | "apply them too": all nine recommended changes. Group 2: "packed ice should follow current packed ice", read as Packed Ice's own friction 0.98 | 2026-12-30 | owner, relayed by session "Coordinator" |
| L49 | same list, group 10 (Jello) | "keep for now, mark this as a food additions row"; "mark ice and other slippery runspeed features as needing a review with the jello/jam review". Groups 11 to 23 stay as recommended | 2026-12-30 | owner, relayed by session "Coordinator" |
| L50 | `merges/dishes #10`, `#13`, burger table | Merges: "pin these to food additions"; Cheeseburger values: "pinned". Nothing merges in 1.4.0 | 2026-12-30 | owner, relayed by session "Coordinator" |
| L51 | `creative-compat-publish #66`, CMP-107 | "netherfog colors look right when seen, but the starting distance needs to be 4 chunks for basalt and soulsand and 6 chunks for the rest and should gradually get thicker til the end of render distance" | 2026-12-30 | owner, relayed by session "Coordinator" |
| L52 | `tooltips #29` | "multiple tips should be listed per page, a bullet point for each and listing them as long as they dont get cut off by a page break" | 2026-12-30 | owner, relayed by session "Coordinator" |

## Premise results for the build rows

| State | Rows |
|---|---|
| Already built: log, set status, no code | `dishes/meals #35`, `jei/jei-coverage #31`, `#32`, `potions/effects #12`, `tooltips #22`, `items/storage-and-item-loss #11`, `structures/new #5` |
| Built, needs an in-game check | `dishes/meals #37` |
| Held | CT-121 (L22) |
| Small change | `dishes/meals #10` (mantis inputs, L5) |
| Doc only for now | `merges/dishes #10` (refresh the burger table), `#13` (burger merges are picked by the owner in game) |
| To build | the rows of steps 2 to 6 |

## Order

One code-writing agent at a time. Common first (shared dicts), and each jar is built once per step. A row behind an
unanswered decision is skipped and reported; the rest of its step goes on.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Cleanup | The 81 table rows and the seven "already built" rows: `S+` marks from the [run doc](testing/scratch_run_2026-12-28.md), log lines, statuses, rekeys (L2, L4, L10, L24, L26, L27; `seasoning #46` -> `food_additions`), closes (L25), the `wild-crops #4` docs; new rows for L6, L13, L21 (magic review) and L26, and for LB-25 if none exists | `doc-pass` | done 2026-12-29 | - | none |
| 2 Scripts and data | `creativedelight/members #14` (seed share 0.01), `seasoning #40` (two salt JEI world rows), `jei-coverage #34`, `structures/rates-and-groups #1`, `structures/terrain #8`, `wild-crops #28` | agent | installed 2026-12-29: [results](todo/leftovers_1_4_0/step2_results.md) | run 2026-12-30 ([r1229](testing/scratch_run_2026-12-29.md)) | none |
| 3 Creative Common and Brewing | `potions/potions #7`, Common keys and tags that later steps need | agent | installed 2026-12-29: [results](todo/leftovers_1_4_0/step3_results.md) | run 2026-12-30 ([r1229](testing/scratch_run_2026-12-29.md)) | none |
| 4 Creative Delight | `farming/crops #46`, `#33` (copy the five picked PNGs, [sheet](../textureswapper/eval/watering_cans/sheet.png), `sources.csv` rows), `cakes-and-pies #1`, `ingredients #45`, `cans/canning #20` (Java), `cans/canning #1` leftover, `dishes/jams #3`, `ports/fungiport #2` names, `dishes/meals #10`, `#37`, `seasoning #45`, `crops #73`, the LB-25 lunchbox bug | agent | installed 2026-12-29: [4a](todo/leftovers_1_4_0/step4a_results.md), [4b](todo/leftovers_1_4_0/step4b_results.md) | run 2026-12-30 ([r1229](testing/scratch_run_2026-12-29.md)) | none |
| 5 Other jars | Atmosphere: `gameplay/tnt-and-portal #1` (64), `misc-gameplay #7`. Raspberry Pie: `tooltips #42`, AppleSkin can line of `ui/tooltips #2`. Compat: `interface #32`, `items/storage-and-item-loss #5`; `ui/tooltips #2` rest. Owning jar or script: `echo-gear #1`, `gear-tuning #14`, `wood-recipes #11`, `creative-compat-publish #66`, `#67`, `mod-integration #264`, `food-tuning #91`, `food-tuning #15` | agent | installed 2026-12-29: [5a](todo/leftovers_1_4_0/step5a_results.md), [5b](todo/leftovers_1_4_0/step5b_results.md), [5c](todo/leftovers_1_4_0/step5c_results.md), [5d](todo/leftovers_1_4_0/step5d_results.md) | run 2026-12-30 ([r1229](testing/scratch_run_2026-12-29.md)) | none |
| 6 Large items | `jei/jei-coverage #2` (client dump first), `tooltips #29` Book of Tips with its Creative Loot entries | agent | JEI pages and Book of Tips built 2026-12-29: [6a](todo/leftovers_1_4_0/step6a_results.md), [6b](todo/leftovers_1_4_0/step6b_results.md) | run 2026-12-30 ([r1229](testing/scratch_run_2026-12-29.md)) | none |
| 7 Lists for the owner | `gameplay/blockrunner #5` outliers, `wild-crops #27` crop column and spawn count, burger table | agent | [speeds](todo/leftovers_1_4_0/blockrunner_outliers.md) and [burgers](todo/leftovers_1_4_0/burger_table.md) written 2026-12-29; both marked by the owner and settled (L48, L50); crop column built | census CR-132 done 2026-12-30: no crop missing; rice and mushrooms rare (LA9) | none |
| 8 Tests | Test rows for everything built, runs, fixes, `interface #46` tips | agent | [r1229](../tools/scratch_query/batches/r1229/README.md), [r1229_tips](../tools/scratch_query/batches/r1229_tips/a_live.qb) | all done 2026-12-30: [verdicts](testing/scratch_run_2026-12-29.md) | none |
| 9 Finish | `/dumpall` if recipes or items changed, `check_all`, `check_all --docs`, writeups, test lists, user checks, one changelog bullet, hand-over | agent | done 2026-12-30 | dump r1229d, `check_all --full` 142 run, 0 failed | none |

## Step rules

- Every step ends with build, `installToMods`, `tools/todo.py` log, a commit of that step's files by path and a push to
  `agent_staging`, then the Order table and Running changes. A later session resumes from there.
- Steps 1 to 7 run unattended once the decisions are answered. Looks, art and in-game picks stay open in
  [user_checks.md](testing/user_checks.md) with a screenshot link.
- Recipes through `global.NCH`, tags through `global.tags`, ids through dict keys. No drawn or generated textures. 
- `tools/blockrunner_scan.py` rewrites a tracked file even with `--help`: restore it or fix the script first.

## Execution prompt

```
Execute feature_writeup/plan_1.4.0_leftovers.md (the 1.4.0 leftovers plan and run doc).

Start
1. python3 tools/session_role.py impl (no other session in impl). Read CLAUDE.md, the plan, its decisions doc and the
   two tables in feature_writeup/todo/leftovers_1_4_0/.
2. No game JVM (redacted ps, CLAUDE.md) and testing/RUNNER.md idle before any Gradle run, boot or dump.
3. git status: leave files you did not change out of every commit.
4. The owner rulings are settled; ask any new question in one round at the start. After that never prompt again: take the
   safest default, write it in the decisions doc, continue. Never take an action that loses data.

Work steps 1 to 9 of the Order table. One code-writing agent at a time.
End: test ids, my looks and lists to mark (with links), agent defaults, unbuilt rows and why, jars not installed,
and whether a changelog bullet was added.
```

## Running changes

- 2026-12-29: plan written from four read-only premise checks; nothing built, no row changed.
- 2026-12-29: L2 to L29 recorded; every decision answered.
- 2026-12-29: of the pack's creative items only `createaddition:creative_energy` and a tab icon are outside both JEI tags.
- 2026-12-29: step 1 done: 81 table rows and the seven built rows have status, tier and log; 8 new rows (`cakes-and-pies #11`, `pancakes #1`, `tooltips #43`, `#44`,
  `potions #12`, `dairy-fats-and-batter #15`, `food-tuning #92`, `storage-and-item-loss #22` for LB-25); [seasoning_effects.md](seasoning_effects.md) added. Flavor pair bonuses stay (B51).
- 2026-12-29: step 2 built except the underground groups (L30, L31 answered after it). WG-44 now expects 3 river and 2 beach tries a chunk.
- 2026-12-29: underground groups built as option B. Agent default: high ground for the bunker is a hard limit (surface y 100 or higher), no bunker under
  lower ground. The `structure_tuning.md` lines to change are done (list in the step 2 results).
- 2026-12-29: step 4 built. The new dragon and creative menu mixins have not run in a game yet: look at them first at the first boot. `crops #73` was already
  built. New rows: `pancakes #2` (free bottle) and the other containers that lose contents in the creative menu.
- 2026-12-29: step 5a (Atmosphere, Raspberry Pie, the can line) built and installed: [results](todo/leftovers_1_4_0/step5a_results.md), [void_air.md](void_air.md). Two
  new tips are not in `tip_families.csv` yet (step 6).
- 2026-12-29: step 5b built and installed; `gear-tuning #14` and `creative-compat-publish #67` were already built. The captures of `interface #32` are not in the pack (LD5).
- 2026-12-29: step 6a (missing JEI pages) built: [results](todo/leftovers_1_4_0/step6a_results.md). Before the next full `gen_jei_world.py` run a fresh dump is needed: the old one still
  holds the 80 cut Lightman's blocks.
- 2026-12-29: step 5c built (L35, L36, L38, L43): [results](todo/leftovers_1_4_0/step5c_results.md). Next: step 5d (L44 to L46), then the Book of Tips.
- 2026-12-29: step 5d installed; `mods/create_gravity-1.19.2-1.2.0-all.jar` moved to `jar_archive/removed/`. An old client with the mod and the new jars does not start.
  Test batches: `tools/scratch_query/batches/r1229/` (80 rows) and `r1229_tips/`.
- 2026-12-29: step 6b (Book of Tips) built: [results](todo/leftovers_1_4_0/step6b_results.md). When the owner's tip notes change texts, run `python3 tools/gen_tip_book.py` again.
