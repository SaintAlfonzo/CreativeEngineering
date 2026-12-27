<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Finish-off plan: pack 1.4.0 (2026-12-17)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of finishing every partly built plan and every
feature already in the pack before any new feature is added. Any agent working on it adds to it. Row status and row
text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --version 1.4.0 --open`; built, waiting on tests: `--version 1.4.0+`; not
designated: `--version none --open`. Open decisions: [plan_finish_off_decisions.md](plan_finish_off_decisions.md).

## Scope

- **In (target 1.4.0):** unfinished build work (status Bug, In Progress, Planned, Pinned) that finishes a plan or a
  feature already in the pack. Where "finishing" ends and "new feature" begins is D1.
- **Out:** everything else keeps an empty `version` until the owner names its target (R4).
- **Not this plan's step:** testing. Testing rows carry `1.4.0+` (R6) for the separate testing step.
- **Version column:** `version` in [todo.csv](todo/todo.csv) (added 2026-12-17, documented in
  [layout.md](todo/layout.md)): a pack version or an owner-defined plan key; `todo.py add` never sets it.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "finish off all of the plans that are partially built, and complete the features in the pack at current, before adding any more" | This plan; finish-off work targets 1.4.0, out of scope 1.5.0+ | 2026-12-17 | chat |
| R2 | "no version is set when an item is added to the todo" | `todo.py add` leaves `version` empty; triage sets it | 2026-12-17 | chat |
| R3 | "this doesnt include testing, that is another step" | Testing rows are not scanned as unfinished work | 2026-12-17 | chat |
| R4 | D1: "started group + part of design is 1.4.0, nothing else is designated as 1.5.0+ until i state" | 1.4.0 = a row whose group has something built and that is part of that group's design. Every other row keeps an empty `version`; agents never assign a later version | 2026-12-17 | D1 |
| R5 | D1: "some rows can have a keyword in the expected version, such as 'cave', 'advanced_electricity_mode' ... all of these planned versions are defined by me" | `version` also takes an owner-defined lower-case plan key (a future version; several keys may later merge into one version, order unknown). Only the owner creates keys | 2026-12-17 | D1 |
| R6 | D3: "use 1.4.0+ for all testing" | Every Testing row: `version` 1.4.0+ | 2026-12-17 | D3 |
| R7 | D2/D4: "bugs 1.4.0, pins by reason 1.4.0, walk me through the pinned included/excluded" | Every Bug row 1.4.0; every Pinned row walked through one by one (D2, five rounds 2026-12-17): each row's log holds its ruling, "(owner, 2026-12-17, plan_finish_off D2)" | 2026-12-17 | D2, D4 |
| R8 | D2: "sky-structures and any other items that require custom/player built structure work are in a structure addition plan" | Rows needing custom or player-built structures: key `structure_addition` | 2026-12-17 | D2 |
| R9 | D2: "total coverage of all food families listed is not required for 1.4.0, but the complete family definition, recipe, texture shape, and planned members is" | A food family is finished for 1.4.0 when its definition, recipe, texture shape and planned member list are complete; building every member is not required | 2026-12-17 | D2 |
| R10 | D2: "new delight placables, including recolors of existing and tweaks, live in a display delight update plan" | Key `display_delight` | 2026-12-17 | D2 |
| R11 | D2: "all flesh and biomancy changes and tweaks are in a flesh update plan"; "the bop worldgen is in its own update plan"; "pc heat integration is in a pc update plan, which is built after all of the other engineering changes are complete"; "cooking minigames are their own update plan" | Keys `flesh`, `worldgen_bop`, `pc_update` (after all other engineering work), `cooking_minigames` | 2026-12-17 | D2 |
| R12 | D2: "alexs caves/caves and chasms is caves plan" | Key `cave`, also on every open row of [plan_caves_and_chasms.md](plan_caves_and_chasms.md) | 2026-12-17 | D2 |
| R13 | D2: "put finalizing jei order in 1.4.0"; mod family tags dropped (it was for JEI order) | Open JEI order rows 1.4.0 | 2026-12-17 | D2 |
| R15 | D5 (2026-12-18), food plan family by family: 90 of 115 rows answered | Each row's version is set; rows answered for 1.4.0 or left empty carry no extra log unless the owner added a note. Rows left empty on purpose: `farming/composting #7`, `#8`, `food/drinks #18`, `merges/dishes #16`, `dishes/ingredients #37`, `cooking/kitchen #11`, `dishes/meals #20`, `#14`, `farming/crops #10`, `blocks/new #22`, `dishes/ocean #10`, `oven #8`, `textures/food #6` | 2026-12-18 | D5 |
| R16 | D5 notes: "bees in bee update/plan"; "sourdough and yeast are their own 'yeasy' update/plan"; "cherry soda if food additions"; "drugs update"; "all display delight" | Keys `bee`, `yeast` (read from 'yeasy'), `food_additions`, `drugs`; the three placeable rows to `display_delight` | 2026-12-18 | D5 |
| R17 | D5 notes: can opener dropped, "play can opening sound when a can is opened for the first time"; "knife should always return in creative, but doesnt"; "patty and burger merge is owner directed in game, but in 1.4.0"; "blazing sauce is a flavor"; "fermented spider eye has same food/saturation as spider eye but no poison"; sweet potato pancakes follow the pancake family; plated food crouch-click pickup and put-back | `cans/canning #10` dropped, new `canning #27` (1.4.0); `kitchen #44` set to Bug; the rest logged on their rows (`dish-merges #1`, `merges/dishes #13`, `largecontent/mod-additions #45`, `ingredients #45`, `placeable-food #2`, `#3`) | 2026-12-18 | D5 |
| R18 | D5 rows 1 to 24 (2026-12-22), the last 24 food rows, one prompt each: 1.4.0 `baking/sweets #7` (sticks, textures, recipes), `sweets #10`, `dishes/meals #66`, `farming/crops #14`, `farming/wild-crops #1`, `#2` (soil family audit), `#10`, `trees #8`, `#9`, `food/seasoning #12`, `#20`, `#22`, `tooltips #22`, `ports/vintageport #6`; roasting minigame split to `sweets #11` (`cooking_minigames`); `dishes/meals #61` stays skewer-tagged only (pinned); `performance-and-server #41` dropped | New keys `nether_soil` (`farming/crops #26`, `watering-and-soil #3`) and `crates_sacks` (`flowers #7`); `food_additions`: `wild-crops #13`, `food/seasoning #19`, `#23`, `seasoning #29`; `worldgen_bop`: `wild-flowers #2`; `cave`: `wild-crops #12` | 2026-12-22 | D5 |
| R19 | D6 (2026-12-22), the 2026-10-19 feature groups, one prompt per row: "1.4.1+" (owner-defined post-1.4.0 slot, not R6's testing meaning); new keys `building`, `fishing`, `karma`, `gun` ("gun plan"), `exposure_extras`; Mod Integration and Exposure rows answered (`mod-integration #117` 1.4.1+, `#167` left empty); Creative Labels, Biomes, Nether blocks in Overworld generation and the first Dyeing rows answered; gold panning, Alex's ports and trials to `cave`; `potions/effects #18` dropped (golden milk gone) and `effects #28` closed into `#23`; Orca's Might and Oiled get no brews | Each row's version is set; rows left empty on purpose: `engineering-recipes #2`, `tooling/generators-and-tests #5`, pinned `blocks/new #8` | 2026-12-22 | D6 |
| R20 | D6 (2026-12-23), one prompt per row: Autumnity #1 to #5 to `environmental` ("mark a note to extend system to bell peppers if implemented"); Oiled "remove effect source in 1.4.0, add new sources (dousing/chemthrower) in engineering"; Floral "is a mod, this should apply block runner speeds in 1.4.0"; Raspberry Pie ladder redesign `#34` "Close as dropped" | `generators-and-tests #84`, `potions/effects #12` (now removal only), `potions/enchanting #8`, `raspberry-pie-publish #40` to `#46`: 1.4.0. New row `potions-effects #1` (`engineering`). `raspberry-pie-publish #34` closed | 2026-12-23 | D6 |
| R21 | D6 (2026-12-24), one prompt per row for every row left: new key `ponder` ("ponder plan"); each answer and note is on its row | Every open unversioned row not left empty on purpose has a version | 2026-12-24 | D6 |
| R22 | D6 (2026-12-24, later), one prompt per row for the rows left empty: "add crab trap, nets, other misc fishing gear and tech" (`fishing`); manure "environmental, behavior will live in creative delight"; kitchen decor "extra delight has many of these, pin this there" | Each answer is on its row; supersedes the left-empty choices of R15 and R19 | 2026-12-24 | D6 |
| R14 | D2: Blocky Siege "was part of a larger failure to spawn non-vanilla pillagers in structures, add that bug to 1.4.0" | New bug `pillagers #11` (1.4.0); `pillagers #9` closed into it | 2026-12-17 | D2 |

### Plan keys (owner-defined, R5)

A key is a future update with its own plan and an `update-plans` anchor row keyed to it (`todo.py find --family "Update Plans"`); several may later merge into one version, order not set. Only the owner adds keys.

| Key | Holds | Note | Plan (anchor row) |
|---|---|---|---|
| `publish` | publishing tasks (publish readiness, Creative Delight publish wave, donor jars at build) | | [plan_update_publish.md](plan_update_publish.md) |
| `loot` | loot overhaul, Creative Loot work | | [plan_update_loot.md](plan_update_loot.md) |
| `structure_addition` | custom or player-built structures (R8) | | [plan_update_structure_addition.md](plan_update_structure_addition.md) |
| `sophisticated_storage` | Sophisticated Storage addition and its hooks | | [plan_update_sophisticated_storage.md](plan_update_sophisticated_storage.md) |
| `pc_update` | PneumaticCraft integration | after all other engineering work | [plan_update_pc_update.md](plan_update_pc_update.md) |
| `engineering` | engineering follow-ups (redstone acid) | | [plan_update_engineering.md](plan_update_engineering.md) |
| `eng_backport` | engineering backports (Create Aquatic Ambitions) | | [plan_update_eng_backport.md](plan_update_eng_backport.md) |
| `delight_wishlist` | low-priority Delight ideas | low priority | [plan_update_delight_wishlist.md](plan_update_delight_wishlist.md) |
| `display_delight` | new Delight placeables, recolors, tweaks (R10) | | [plan_update_display_delight.md](plan_update_display_delight.md) |
| `cooking_minigames` | cooking minigames | | [plan_update_cooking_minigames.md](plan_update_cooking_minigames.md) |
| `flesh` | flesh and Biomancy changes and tweaks | | [plan_update_flesh.md](plan_update_flesh.md) |
| `worldgen_bop` | Biomes O' Plenty worldgen | | [plan_update_worldgen_bop.md](plan_update_worldgen_bop.md) |
| `cave` | Alex's Caves, Caverns and Chasms, the caves plan | | [plan_caves_and_chasms.md](plan_caves_and_chasms.md) |
| `end_gen` | End generation (dead coral End biome) | | [plan_update_end_gen.md](plan_update_end_gen.md) |
| `magic` | magic content (witch hats) | | [plan_update_magic.md](plan_update_magic.md) |
| `endgame` | endgame content (bedrock material) | | [plan_update_endgame.md](plan_update_endgame.md) |
| `bee` | bees and hives | | [plan_update_bee.md](plan_update_bee.md) |
| `yeast` | yeast and the sourdough chain | owner wrote 'yeasy' | [plan_update_yeast.md](plan_update_yeast.md) |
| `nether_soil` | soul soil chain (rich, fertile), nether crop soils and growth audit | | [plan_update_nether_soil.md](plan_update_nether_soil.md) |
| `crates_sacks` | crates and sacks for compressed farm products (mature dandelion crate), Extra Delight integration | | [plan_update_crates_sacks.md](plan_update_crates_sacks.md) |
| `paths` | Via Romana, desire paths addon, path map view | | [plan_update_paths.md](plan_update_paths.md) |
| `advanced_energy` | per-world advanced electricity mode on Create: Power Grid | | [plan_update_advanced_energy.md](plan_update_advanced_energy.md) |
| `mca` | MCA clothes and social expansion | | [plan_update_mca.md](plan_update_mca.md) |
| `portals` | Immersive Portals, Portal Gun, local non-Euclidean spaces | | [plan_update_portals.md](plan_update_portals.md) |
| `environmental` | features from the Environmental mod (cattails, mud, koi, deer, truffle pie); the Autumnity port (R20) | | [plan_update_environmental.md](plan_update_environmental.md) |
| `accessories` | Terraria-like accessories in Curios slots | | [plan_update_accessories.md](plan_update_accessories.md) |
| `food_additions` | new foods added to existing families | | [plan_update_food_additions.md](plan_update_food_additions.md) |
| `building` | building and decor: framed and copycat blocks, chains, vines, lattices, curtains, ladders | | [plan_update_building.md](plan_update_building.md) |
| `fishing` | Stardew-style fishing minigame, rod tiers, Tide 2 | scratchpad notes moved in | [plan_update_fishing.md](plan_update_fishing.md) |
| `karma` | karma system | | [plan_update_karma.md](plan_update_karma.md) |
| `gun` | guns for illagers and pillagers | | [plan_update_gun.md](plan_update_gun.md) |
| `exposure_extras` | Exposure camera add-ons: remote camera stand and shutters, Exposure Catalog port | | [plan_update_exposure_extras.md](plan_update_exposure_extras.md) |
| `ponder` | Ponder audit and new ponders | | [plan_update_ponder.md](plan_update_ponder.md) |
| `drugs` | smoking and other drug content | | [plan_update_drugs.md](plan_update_drugs.md) |

## Scan (2026-12-17)

Source: `todo.csv` at 2026-12-17, 2993 rows: Complete 558, Testing 1581, Planned 658, In Progress 115, Pinned 78, Bug
3. Unfinished (Bug + In Progress + Planned + Pinned): 854 rows in 148 groups. A group is the row's first `plan`, else
its `feature` (else family). "Oldest open" is the earliest date in an unfinished row's source, log, details,
decisions or writeup; many rows carry 2026-10-19, the date of the TODO consolidation, so that date means "on or before".
"Started" = the group has at least one row In Progress, Testing or Complete.

The legacy lists [todo.txt](todo/todo.txt), [mod_todo.txt](todo/mod_todo.txt) and [kubejs_todo.txt](todo/kubejs_todo.txt)
(2026-09) were folded into rows in the 2026-12-01 slim-down and are not scanned again.

### Biggest and oldest

| Group | Oldest open | Unfinished | Built (Testing + Complete) | Note |
|---|---|---|---|---|
| [plan_food_farming.md](plan_food_farming.md) | 2026-09-27 | 187 (54 In Progress, 115 Planned, 18 Pinned) | 111 | largest; baked goods, sweets, crop chains |
| [plan_flesh_2.md](plan_flesh_2.md) | 2026-11-13 | 51 (43 Planned, 8 Pinned) | 15 | mostly unbuilt |
| [plan_1.3.1.md](plan_1.3.1.md) | 2026-10-19 | 46 (2 Bug, 8 In Progress, 32 Planned, 4 Pinned) | 105 | |
| Mod Integration (no plan) | 2026-09-27 | 39 (31 Planned, 7 Pinned) | 2 | oldest unplanned group |
| [plan_raspberry_pie.md](plan_raspberry_pie.md) | 2026-10-23 | 38 (33 Planned) | 90 | ladder redesign, diet ladder view |
| [plan_scratchpad_1214.md](plan_scratchpad_1214.md) | 2026-12-14 | 30 (14 Planned, 16 Pinned) | 47 | |
| Effects (no plan) | 2026-10-19 | 18 | 19 | |
| [plan_caves_and_chasms.md](plan_caves_and_chasms.md) | 2026-10-19 | 15 | 0 | nothing built: new-feature candidate |
| Misc Gameplay, New Blocks, Interface, Decor and Framed Blocks (no plan) | 2026-10-19 | 13 / 13 / 12 / 11 | 4 / 2 / 2 / 3 | mostly unbuilt |
| Open bugs | | `mobs/tweaks #2` MCA villagers glitch while sleeping; `performance-and-server #8` DH Nether teleport crash; `gameplay/time #4` clock icon frozen while sleeping | | |

### Closest to complete

Plans with no build work left, only testing: [plan_item_physics_2.md](plan_item_physics_2.md) (8 Testing),
[plan_item_physics_3.md](plan_item_physics_3.md) (11), [plan_performance.md](plan_performance.md) (15 Testing, 4
Complete), [plan_scratch_fixes_1210.md](plan_scratch_fixes_1210.md) (62 Testing, 8 Complete),
[plan_meals_rolls_bbq.md](old_plans_need_execute/plan_meals_rolls_bbq.md) (1).

Groups with a few build rows left:

| Group | Unfinished | Built |
|---|---|---|
| [plan_creative_atmosphere.md](plan_creative_atmosphere.md) | 8 (4 Planned, 4 Pinned) | 227 |
| [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) | 3 | 73 |
| [plan_dated_fixes.md](plan_dated_fixes.md) | 11 (1 Bug, 4 In Progress, 2 Planned, 4 Pinned) | 159 |
| Vintage Delight backport | 1 | 24 |
| TNT and Portal | 1 | 16 |
| Rustic Delight 1.7.0 backport | 1 | 15 |
| R23 | "prompt me on all the new features for decision making" | 48 new-feature choices: 38 rows moved out of 1.4.0 to food_additions, crates_sacks, worldgen_bop, building, engineering, structure_addition and 1.4.1+ (each row's log); unticked features stay; butter is milk and salt mixed in an unheated basin for now; bleed out and revive disabled until integrated | 2026-12-26 | chat |
| R24 | "do you have any other suggestions for features that could logically wait" | Heavy-row review: 12 rows moved out (cake assemblies and candles, jar rework, ice cream, Slimy Stuff / Create Logistics / Dynamo reports, slippery blocks and swim speed); Nether and End grouping split to structure-rates-and-groups #2 (1.4.1+), underground grouping stays; all-wood compat, leaves and mob food, modded crafting and sorting, performance, Creative Tips stay | 2026-12-26 | chat |
| Flower pots and planters | 1 | 13 |
| Food families | 1 | 11 |
| [publish_readiness.md](publish_readiness.md) | 3 | 29 |
| [plan_curios_inventory.md](plan_curios_inventory.md) | 3 | 23 |
| [plan_bug_session_1216.md](plan_bug_session_1216.md) | 7 | 36 |
| [plan_shocked_electrified.md](old_plans_need_execute/plan_shocked_electrified.md) | 3 | 15 |
| [plan_pet_overhaul.md](plan_pet_overhaul.md) | 4 | 16 |

### Inventory, oldest to newest

Every group with unfinished rows. Columns count rows; "Provisional" is the started test above, not a ruling (D1).
Rows: `python3 tools/todo.py find --plan NAME --open`, or `find "FEATURE" --open`.

| # | Oldest open | Group (plan, else feature) | Unfinished: Bug / In Progress / Planned / Pinned | Built: Testing / Complete | Provisional |
|---|---|---|---|---|---|
| 1 | 2026-09-27 | Loot | 0 / 1 / 9 / 0 | 1 / 2 | started |
| 2 | 2026-09-27 | Mod Integration | 0 / 1 / 31 / 7 | 1 / 1 | started |
| 3 | 2026-09-27 | [plan_food_farming.md](plan_food_farming.md) | 0 / 54 / 115 / 18 | 105 / 6 | started |
| 4 | 2026-10-01 | Exposure cameras and photographs | 0 / 0 / 2 / 0 | 0 / 3 | started |
| 5 | 2026-10-19 | Alcohol: Brewin' and Chewin' backport | 0 / 2 / 4 / 0 | 17 / 5 | started |
| 6 | 2026-10-19 | BlockRunner | 0 / 0 / 2 / 0 | 4 / 1 | started |
| 7 | 2026-10-19 | BlockRunner walk speed by surface | 0 / 1 / 1 / 0 | 5 / 1 | started |
| 8 | 2026-10-19 | Decor and Framed Blocks | 0 / 1 / 10 / 0 | 3 / 0 | started |
| 9 | 2026-10-19 | Dreams and Desires | 0 / 0 / 2 / 0 | 1 / 0 | started |
| 10 | 2026-10-19 | Echo Gear | 0 / 0 / 2 / 0 | 0 / 0 | not started |
| 11 | 2026-10-19 | Effects | 0 / 3 / 14 / 1 | 17 / 2 | started |
| 12 | 2026-10-19 | Enchanting | 0 / 0 / 8 / 0 | 0 / 0 | not started |
| 13 | 2026-10-19 | Engineering Recipes | 0 / 1 / 3 / 0 | 0 / 0 | started |
| 14 | 2026-10-19 | Feature porting | 0 / 1 / 5 / 0 | 4 / 0 | started |
| 15 | 2026-10-19 | Gear Tuning | 0 / 0 / 9 / 0 | 2 / 1 | started |
| 16 | 2026-10-19 | Gear tuning | 0 / 1 / 3 / 0 | 3 / 2 | started |
| 17 | 2026-10-19 | Generators and Tests | 0 / 1 / 4 / 0 | 5 / 4 | started |
| 18 | 2026-10-19 | Gold panning | 0 / 0 / 2 / 0 | 0 / 0 | not started |
| 19 | 2026-10-19 | Interface | 0 / 0 / 11 / 1 | 2 / 0 | started |
| 20 | 2026-10-19 | Item merges | 0 / 2 / 0 / 0 | 15 / 0 | started |
| 21 | 2026-10-19 | JEI Ordering | 0 / 0 / 3 / 0 | 0 / 0 | not started |
| 22 | 2026-10-19 | JEI ordering | 0 / 2 / 0 / 0 | 2 / 0 | started |
| 23 | 2026-10-19 | Karma | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 24 | 2026-10-19 | Loot Tables | 0 / 0 / 5 / 0 | 0 / 0 | not started |
| 25 | 2026-10-19 | Lootr | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 26 | 2026-10-19 | Magic Recipes | 0 / 0 / 3 / 0 | 0 / 0 | not started |
| 27 | 2026-10-19 | Meta Structures | 0 / 0 / 2 / 0 | 5 / 0 | started |
| 28 | 2026-10-19 | Misc Gameplay | 0 / 1 / 10 / 2 | 3 / 1 | started |
| 29 | 2026-10-19 | Mob Spawns | 0 / 0 / 4 / 0 | 0 / 0 | not started |
| 30 | 2026-10-19 | Mob spawns by biome | 0 / 2 / 1 / 0 | 4 / 2 | started |
| 31 | 2026-10-19 | Mooblooms | 0 / 1 / 1 / 0 | 3 / 0 | started |
| 32 | 2026-10-19 | New Blocks | 0 / 0 / 12 / 1 | 2 / 0 | started |
| 33 | 2026-10-19 | New Structures | 0 / 1 / 5 / 0 | 0 / 0 | started |
| 34 | 2026-10-19 | Pillagers | 0 / 0 / 3 / 1 | 1 / 0 | started |
| 35 | 2026-10-19 | Shields | 0 / 0 / 4 / 0 | 1 / 1 | started |
| 36 | 2026-10-19 | Storage and Item Loss | 0 / 3 / 5 / 0 | 4 / 0 | started |
| 37 | 2026-10-19 | Structure Rates and Groups | 0 / 0 / 3 / 0 | 0 / 0 | not started |
| 38 | 2026-10-19 | Structure tuning | 0 / 2 / 5 / 0 | 34 / 4 | started |
| 39 | 2026-10-19 | Tooltips | 0 / 0 / 8 / 0 | 7 / 1 | started |
| 40 | 2026-10-19 | Vinery Port | 0 / 0 / 3 / 0 | 0 / 0 | not started |
| 41 | 2026-10-19 | Wandering Trader + Wandering Winemaker | 0 / 0 / 1 / 0 | 1 / 1 | started |
| 42 | 2026-10-19 | [plan_1.3.1.md](plan_1.3.1.md) | 2 / 8 / 32 / 4 | 90 / 15 | started |
| 43 | 2026-10-19 | [plan_caves_and_chasms.md](plan_caves_and_chasms.md) | 0 / 0 / 15 / 0 | 0 / 0 | not started |
| 44 | 2026-10-19 | [plan_dated_fixes.md](plan_dated_fixes.md) | 1 / 4 / 2 / 4 | 134 / 25 | started |
| 45 | 2026-10-20 | Creative Labels: sticky notes and labels as face paper | 0 / 0 / 1 / 1 | 5 / 0 | started |
| 46 | 2026-10-21 | Autumnity Port | 0 / 0 / 5 / 0 | 0 / 0 | not started |
| 47 | 2026-10-21 | Biomes | 0 / 0 / 3 / 0 | 1 / 0 | started |
| 48 | 2026-10-21 | Dyeing | 0 / 1 / 5 / 0 | 0 / 0 | started |
| 49 | 2026-10-21 | Engineering | 0 / 0 / 8 / 0 | 2 / 2 | started |
| 50 | 2026-10-21 | Engineering recipes | 0 / 1 / 2 / 0 | 3 / 0 | started |
| 51 | 2026-10-21 | Sawmill and Components | 0 / 0 / 4 / 0 | 0 / 0 | not started |
| 52 | 2026-10-22 | JEI Coverage | 0 / 1 / 3 / 0 | 4 / 0 | started |
| 53 | 2026-10-22 | Metal and Materials | 0 / 0 / 2 / 0 | 1 / 0 | started |
| 54 | 2026-10-22 | Mob and Block Tweaks | 0 / 0 / 9 / 0 | 4 / 1 | started |
| 55 | 2026-10-22 | Veggies Delight backport and implementation description | 0 / 0 / 1 / 1 | 7 / 1 | started |
| 56 | 2026-10-23 | Ocean's Delight and Oceanic Delight | 0 / 2 / 1 / 0 | 11 / 0 | started |
| 57 | 2026-10-23 | Performance | 0 / 1 / 3 / 1 | 17 / 3 | started |
| 58 | 2026-10-23 | Sky Structures | 0 / 1 / 3 / 1 | 0 / 0 | started |
| 59 | 2026-10-23 | Structure Contents | 0 / 0 / 5 / 0 | 2 / 0 | started |
| 60 | 2026-10-23 | [plan_raspberry_pie.md](plan_raspberry_pie.md) | 0 / 4 / 33 / 1 | 90 / 0 | started |
| 61 | 2026-10-24 | Miner's Delight merged backport | 0 / 1 / 0 / 0 | 2 / 1 | started |
| 62 | 2026-10-24 | Mixed jars | 0 / 0 / 4 / 0 | 1 / 0 | started |
| 63 | 2026-10-24 | Vinery JEI pages | 0 / 1 / 0 / 0 | 0 / 0 | started |
| 64 | 2026-10-24 | Vintage Delight backport and integration plan | 0 / 0 / 1 / 0 | 21 / 3 | started |
| 65 | 2026-10-24 | Wood recipes | 0 / 0 / 1 / 0 | 6 / 0 | started |
| 66 | 2026-10-24 | [plan_scratch_fixes_1213.md](plan_scratch_fixes_1213.md) | 0 / 1 / 2 / 0 | 5 / 13 | started |
| 67 | 2026-10-26 | Fixes and compat | 0 / 1 / 2 / 0 | 8 / 3 | started |
| 68 | 2026-10-26 | Metal recipes | 0 / 0 / 3 / 0 | 0 / 0 | not started |
| 69 | 2026-10-26 | Time system | 0 / 0 / 1 / 1 | 3 / 0 | started |
| 70 | 2026-10-27 | Potions and brewing | 0 / 0 / 4 / 0 | 0 / 4 | started |
| 71 | 2026-10-28 | Perf suite | 0 / 0 / 1 / 0 | 0 / 1 | started |
| 72 | 2026-10-29 | Biome tuning | 0 / 0 / 3 / 0 | 2 / 0 | started |
| 73 | 2026-10-29 | Block and Gear Art | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 74 | 2026-10-29 | Camera bags | 0 / 0 / 1 / 0 | 2 / 1 | started |
| 75 | 2026-10-29 | Curios slots | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 76 | 2026-10-29 | Names | 0 / 1 / 1 / 0 | 9 / 0 | started |
| 77 | 2026-10-29 | Nether portal ignition | 0 / 0 / 2 / 0 | 1 / 1 | started |
| 78 | 2026-10-29 | Resource pack bench | 0 / 0 / 1 / 0 | 1 / 1 | started |
| 79 | 2026-10-31 | Flower pots and planters | 0 / 0 / 1 / 0 | 13 / 0 | started |
| 80 | 2026-10-31 | JEI coverage gaps | 0 / 0 / 2 / 0 | 3 / 2 | started |
| 81 | 2026-10-31 | Vinery | 0 / 0 / 1 / 0 | 1 / 1 | started |
| 82 | 2026-11-01 | Baby mobs | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 83 | 2026-11-01 | Loot tuning system | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 84 | 2026-11-01 | Rustic Delight 1.7.0 backport in Creative Delight | 0 / 0 / 1 / 0 | 14 / 1 | started |
| 85 | 2026-11-02 | Feature Porting | 0 / 0 / 2 / 0 | 0 / 0 | not started |
| 86 | 2026-11-02 | Placeable food | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 87 | 2026-11-02 | Sky Villages | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 88 | 2026-11-02 | Structure Testing | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 89 | 2026-11-02 | Terrain Adaptation | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 90 | 2026-11-02 | WTHIT | 0 / 0 / 2 / 0 | 2 / 0 | started |
| 91 | 2026-11-03 | Armor and tool effects | 0 / 1 / 0 / 0 | 3 / 1 | started |
| 92 | 2026-11-03 | Earth Fill | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 93 | 2026-11-03 | Jars | 0 / 0 / 6 / 0 | 2 / 0 | started |
| 94 | 2026-11-03 | Locate | 0 / 0 / 0 / 1 | 5 / 1 | started |
| 95 | 2026-11-04 | Wood Recipes | 0 / 0 / 2 / 0 | 0 / 0 | not started |
| 96 | 2026-11-07 | Creative Brewing | 0 / 0 / 2 / 0 | 8 / 6 | started |
| 97 | 2026-11-07 | TNT and Portal | 0 / 0 / 1 / 0 | 13 / 3 | started |
| 98 | 2026-11-09 | JEI Tabs | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 99 | 2026-11-13 | End's Delight and Ender's Delight | 0 / 0 / 1 / 0 | 3 / 1 | started |
| 100 | 2026-11-13 | Portals | 0 / 0 / 7 / 0 | 2 / 1 | started |
| 101 | 2026-11-13 | Texture sources | 0 / 0 / 3 / 0 | 0 / 0 | not started |
| 102 | 2026-11-13 | [plan_flesh_2.md](plan_flesh_2.md) | 0 / 0 / 43 / 8 | 14 / 1 | started |
| 103 | 2026-11-19 | [plan_scratch_testing.md](plan_scratch_testing.md) | 0 / 1 / 5 / 0 | 13 / 0 | started |
| 104 | 2026-11-20 | Performance and Server | 0 / 0 / 4 / 0 | 3 / 2 | started |
| 105 | 2026-11-22 | Mod Updates | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 106 | 2026-11-22 | Nether Blocks in Biomes | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 107 | 2026-11-22 | [publish_readiness.md](publish_readiness.md) | 0 / 1 / 0 / 2 | 3 / 26 | started |
| 108 | 2026-11-24 | Veggies Delight Port | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 109 | 2026-11-28 | Create: Power Grid overlap, port and integration report | 0 / 0 / 3 / 0 | 1 / 1 | started |
| 110 | 2026-11-28 | Energy advanced mode | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 111 | 2026-11-28 | Food families | 0 / 1 / 0 / 0 | 8 / 3 | started |
| 112 | 2026-11-28 | Privacy | 0 / 0 / 2 / 0 | 1 / 1 | started |
| 113 | 2026-11-28 | Recipe progression hub | 0 / 0 / 2 / 0 | 1 / 2 | started |
| 114 | 2026-11-29 | [plan_shocked_electrified.md](old_plans_need_execute/plan_shocked_electrified.md) | 0 / 0 / 3 / 0 | 13 / 2 | started |
| 115 | 2026-12-02 | [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) | 0 / 0 / 2 / 1 | 30 / 43 | started |
| 116 | 2026-12-05 | Creative Compat Publish | 0 / 0 / 5 / 0 | 1 / 7 | started |
| 117 | 2026-12-05 | Creative Split | 0 / 0 / 2 / 0 | 5 / 7 | started |
| 118 | 2026-12-05 | Drinks | 0 / 0 / 1 / 0 | 4 / 0 | started |
| 119 | 2026-12-05 | Drugs | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 120 | 2026-12-05 | Electrified Blocks | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 121 | 2026-12-05 | Flower Pots | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 122 | 2026-12-05 | Ponder | 0 / 0 / 2 / 0 | 0 / 0 | not started |
| 123 | 2026-12-05 | Process | 0 / 0 / 1 / 0 | 1 / 1 | started |
| 124 | 2026-12-05 | Publish Readiness | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 125 | 2026-12-05 | Releases | 0 / 0 / 1 / 0 | 2 / 0 | started |
| 126 | 2026-12-05 | Server Stability | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 127 | 2026-12-05 | Texture Tooling | 0 / 0 / 2 / 0 | 0 / 1 | started |
| 128 | 2026-12-05 | Wild Flowers | 0 / 0 / 1 / 0 | 2 / 0 | started |
| 129 | 2026-12-05 | [plan_golden_buffs.md](plan_golden_buffs.md) | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 130 | 2026-12-08 | [plan_pet_overhaul.md](plan_pet_overhaul.md) | 0 / 0 / 4 / 0 | 10 / 6 | started |
| 131 | 2026-12-08 | [plan_test_families.md](plan_test_families.md) | 0 / 1 / 1 / 0 | 0 / 0 | started |
| 132 | 2026-12-09 | [plan_scratch_food_farming.md](plan_scratch_food_farming.md) | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 133 | 2026-12-11 | [plan_creative_atmosphere.md](plan_creative_atmosphere.md) | 0 / 0 / 4 / 4 | 189 / 38 | started |
| 134 | 2026-12-12 | [plan_frostbitten_standalone.md](plan_frostbitten_standalone.md) | 0 / 0 / 2 / 1 | 4 / 4 | started |
| 135 | 2026-12-13 | Creative Delight Members | 0 / 1 / 0 / 0 | 2 / 3 | started |
| 136 | 2026-12-13 | [plan_update_pipeline.md](plan_update_pipeline.md) | 0 / 0 / 2 / 0 | 1 / 0 | started |
| 137 | 2026-12-14 | [plan_curios_inventory.md](plan_curios_inventory.md) | 0 / 0 / 3 / 0 | 23 / 0 | started |
| 138 | 2026-12-14 | [plan_scratchpad_1214.md](plan_scratchpad_1214.md) | 0 / 0 / 14 / 16 | 35 / 12 | started |
| 139 | 2026-12-16 | Item Physics | 0 / 0 / 1 / 0 | 1 / 3 | started |
| 140 | 2026-12-16 | Stack Sizes | 0 / 0 / 1 / 0 | 0 / 1 | started |
| 141 | 2026-12-17 | [plan_bug_session_1216.md](plan_bug_session_1216.md) | 0 / 0 / 7 / 0 | 8 / 28 | started |
| 142 | no date | Dictionaries | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 143 | no date | Log warnings | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 144 | no date | Loot table islands | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 145 | no date | Magic recipes | 0 / 0 / 1 / 0 | 0 / 0 | not started |
| 146 | no date | Nether blocks in Overworld generation | 0 / 0 / 1 / 0 | 5 / 2 | started |
| 147 | no date | Pack hygiene | 0 / 0 / 1 / 0 | 1 / 0 | started |
| 148 | no date | Pack tooling | 0 / 0 / 1 / 0 | 5 / 1 | started |

## Order

Triage first, then build by group, closest-to-complete first, then oldest first.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | Testing rows 1.4.0+ (R6); Bug and In Progress rows 1.4.0 (R4, R7) | agent | 2026-12-17 | n/a | none |
| 2 | Pinned rows: walk-through | owner | 2026-12-17 | n/a | none |
| 3 | Planned rows of started groups: part of the design -> 1.4.0, else empty; asked family by family, oldest group first | agent, owner | 2026-12-24 | n/a | none |
| 4 | Build order for the 1.4.0 rows ([setup](plan_1.4.0_setup.md), then [build](plan_1.4.0_build.md)) | agent | 2026-12-27 | n/a | none |

## Running changes

- 2026-12-17: plan and decisions doc created; `version` column added to `todo.csv` (`tools/todo_rows.py`,
  `tools/todo.py`, [layout.md](todo/layout.md)); scan above.
- 2026-12-17: D1, D3, D4 answered (R4 to R7); `version` takes owner plan keys; stamped 1577 Testing rows 1.4.0+, 115 In
  Progress and 3 Bug rows 1.4.0 (4 rows went Complete in another session during the scan, so Testing is 1577 not 1581).
- 2026-12-17: D2 walked through (78 Pinned rows, five rounds): 32 to 1.4.0, 30 to plan keys, 13 dropped (Complete,
  "Closed without a build: dropped"), 3 left without a version (`largecontent/stickynotes #5`, `gameplay/misc #18`,
  `blocks/new #8`); 15 caves plan rows keyed `cave`; new rows `pillagers #11` (bug), `dairy-fats-and-batter #7` to `#9`,
  `mod-integration #248`, `#249`, all 1.4.0. Rulings R8 to R14, keys table.
- 2026-12-17: one update plan per key (owner): 15 new `plan_update_<key>.md` with empty decisions docs; 27 keyed rows
  moved there (`plan` field, log names the old plan); `cave` stays in plan_caves_and_chasms.md; anchor rows
  `update-plans #1` to `#16`, each keyed.
- 2026-12-18: D5 food plan triage, family by family, stopped at the owner's request with 24 rows left (now D5): rulings
  R15 to R17; new update plans `bee`, `yeast`, `food_additions`, `drugs` (anchor rows `update-plans #17` to `#20`);
  new row `canning #27`; `cans/canning #10` dropped; `kitchen #44` to Bug. Open rows by version: 1.4.0+ 1577, 1.4.0 232,
  plan keys 72, none 567.
- 2026-12-22: D5 finished (24 rows, ruling R18); new update plans `nether_soil` and `crates_sacks` (anchor rows `update-plans #21`, `#22`).
- 2026-12-22: D6 walk-through of the 2026-10-19 feature groups (inventory #5 to #41), then Mod Integration, Exposure
  cameras, Creative Labels, Biomes, Nether blocks in Overworld generation and `blocks/dyeing #2` to `#4`, one prompt per
  row (ruling R19). New update plans `building`, `fishing`, `karma`, `gun`, `exposure_extras` (anchor rows
  `update-plans #29` to `#33`); the scratchpad "stardew fishing minigame" block moved into the fishing plan. Closed:
  `potions/effects #18` (dropped), `effects #28` (into `#23`). Left for the next round: `blocks/dyeing #5`, `#6`, flower
  pots (`blocks/framed-and-decor #11`, `flower-pots #17`), Engineering and Sawmill and Components rows, then the rest
  oldest first. Open unversioned rows: `python3 tools/todo.py find --version none --open`.
- 2026-12-22 (later): D6 continued, one prompt per row with a recommended key: Dyeing, flower pots, Engineering and
  Sawmill and Components (mostly `engineering`), JEI coverage, Metal and Materials, Mob and Block Tweaks, Performance and
  Server, Sky Structures, Structure Contents, Mixed jars, Wood recipes, Loot (mostly `loot`), Portals (`portals`) and
  Power Grid (`advanced_energy`). Rulings recorded in row logs: `jei/jei-coverage #30` extra `@` shortcuts, `#32`
  Dioxide gets no brewing recipe and JEI reflects the pack's brews; `sky-structures #3`, `structure-contents #1`,
  `alcohol/vineryport #28`, `gameplay/misc #9` scopes; `gameplay/tnt-and-portal #5` burns only on obsidian or crying
  obsidian, `#6` closed (Overworld-Nether only); `loot/tables #3` (chalk weight) Pinned with key `loot` until the loot
  plan. Open unversioned rows: 205, mostly the plan_ groups (plan_1.3.1, plan_food_farming, plan_raspberry_pie,
  plan_curios_inventory, plan_flesh_2), Potions and brewing, Creative Compat Publish, Jars, Autumnity Port, Time system
  and the tooling and publish rows. Next session continues from
  `python3 tools/todo.py find --version none --open`.
- 2026-12-23: D6 continued (ruling R20), stopped at the owner's request. `raspberry-pie-publish #47` to `#50` were asked
  and not answered. Skipped as already answered or left empty in D5: all 14 open unversioned plan_food_farming rows. Still to
  walk: the rest of plan_raspberry_pie, then the other groups oldest first, including rows another session added on
  2026-12-23 (`generators-and-tests #85`, `seasoning #39`, `kitchen #46`, `mob-and-block-tweaks #21`, `mooblooms #8`,
  a Bug, so 1.4.0 under R7). `seasoning #39` logs a passing retest with no product fault: offer to close it.
- 2026-12-24: 1.4.0 scratch run r1224, wave 1 (60 server rows, reruns included): 54 PASS, 2 FAIL (SQ-STRS-01, -04: a pregen keeps about one chunk
  in ten loaded, `performance-and-server #32`, `#33`), 4 rows rerun in wave 2 after a test fault. Fixed on the way: arc furnace and advanced
  blast furnace heat (`temperature #91`), seven seeds without milling (`farming/crops #39`), armor trim rules on dedicated servers
  (`gear/tuning #18`), the creative cutting board knife (`kitchen #44`), the reload crash (`engineering-recipes #6`), Takes a Pillage illagers in
  pillager structures (`pillagers #11`). [Run doc](testing/scratch_run_2026-12-23b.md).
- 2026-12-24: r1224 wave 2 (77 more server rows, reruns included): every row PASS but SQ-LO-45 (a limit of the baseline locate run) and SQ-DY-03 (tests an
  unbuilt part, `blocks/dyeing #1`). Fixed on the way: unloaded chunks kept in memory on a server without players (`performance-and-server #33`), snow
  melting in open pits (`temperature #117`), no pale bell pepper seeds in sky village chests (`creativedelight/members #14`). 12 rows Complete.
- 2026-12-24: r1224 wave 3 (client rows, 16 server rows): 173 client rows with a verdict, 61 PASS, 100 with shots that wait for the owner's look; every server
  row PASS. Fixed: the Distant Horizons crash in the Nether (`performance-and-server #8`), names that a mod's own name replaced, the Mixed Berry Smoothie,
  Botania brew effect lists, the grass slab color, WTHIT plugin names, double effects in JEI's keg recipe, texts that ran off two pages. Built, not
  retested: the crash of a Power Grid client on a server without it (`largecontent/mod-additions #90`). The owner stopped client testing at 16:18; CQ-PWG-69,
  CSW-109 and CQ-TPF-34 are deferred. 75 rows Complete. Open questions: run doc 8.3.
- 2026-12-24: owner notes after r1224 (nothing built): melt scan short-circuit (`performance-and-server #52`), kegs back to 2 sources in chilly places
  (`alcohol/pack #2`), pillager mix checked in a world before more spawn notes (`pillagers #11`). Run doc 8.4.
- 2026-12-24: D6 finished (ruling R21): plan_raspberry_pie, plan_1.3.1 and every remaining group. New update plan `ponder`
  (anchor row `update-plans #34`). New rows: `potions-effects #1`, `generators-and-tests #86`, `#87`, `brewin-port #9`.
  Closed: `raspberry-pie-publish #34`, `#47`, `effect-text #3`, `seasoning #39`, `engineering-recipes #7`, `releases #2`,
  `performance-and-server #41` (dropped in R18). Built: `textures/art #7` (felsic block texture, check in game).
  Left empty on purpose: the plan_food_farming rows of R15, `engineering-recipes #2`, `tooling/generators-and-tests #5`,
  `mod-integration #167`, `blocks/new #8`, `largecontent/stickynotes #5`, `gameplay/misc #18`, `food-tuning #16`,
  `dishes/meals #61`. Next: step 4, the build order for the 1.4.0 rows.
- 2026-12-24 (later): the rows left empty on purpose were prompted again (ruling R22). `dishes/meals #61` closed;
  `cooking/kitchen #11` pinned to Extra Delight. Only `cooking/kitchen #11`, `food-tuning #16` and `mod-integration #167`
  stay without a version.
- 2026-12-24: step 4, first part: the structure, process, debug and fix rows have their own build order in
  [plan_1.4.0_setup.md](plan_1.4.0_setup.md); the content order is still open.
- 2026-12-26: new-feature review (R23): 38 rows moved out, 382 open 1.4.0 rows left.
- 2026-12-26: heavy-row review (R24): 12 rows moved out and one split, 370 open 1.4.0 rows left.
