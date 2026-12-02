<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Plan: pack 1.3.1 (the next update after 1.3.0)

Owner request (chat 2026-12-01): merge [plan_1.3.1.md] (the non-blocking bugs and tweaks), the wave 1 update, the combined bug fix, Common, Compat and Raspberry Pie plans, the open decisions list and the Raspberry Pie 2.0 plan into this one plan. Blocking work and rulings R1 to R3: [plan_1.3.0.md](plan_1.3.0.md). Nothing here holds 1.3.0. The merged plans are closed (status note at the top of each); their open rows now cite this plan. [plan_combined_other_jars.md](plan_combined_other_jars.md) (Delight, Brewing, Engineering, Equipment, Worldgen, Oxidation, Flesh) stays separate.

## Contents

| Part | Section | From |
|---|---|---|
| 0 | Owner rulings and the open work table | plan_1.3.1 |
| 1 | Moved from the 1.3.0 blocker candidates; other open Bug rows | plan_1.3.1 |
| 2 | Publish errors intake E1 to E37 | plan_1.3.1 |
| 3 | Wave 1 update: Common, Compat, Raspberry Pie jars (rulings, in-game checks, phases, scratch fixes F0 to F5, owner prompts) | plan_wave1_update |
| 4 | Bug fixes, scratch-test faults and tooling rows | plan_combined_bugfixes |
| 5 | Creative Common rows | plan_combined_common |
| 6 | Creative Compat rows | plan_combined_compat |
| 7 | Raspberry Pie rows | plan_combined_rp |
| 8 | Raspberry Pie 2.0.0: XP from new foods | plan_rp_2_0 |
| 9 | Open owner decisions | open_decisions_2026-12-01 |
| 10 | History | all |

## 0. Owner rulings

<!-- generated:status_index begin open_work sha1=5c0bca4185ce -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 218 open TODO rows (Bug 4, Planned 77, Pinned 3, In Progress 6, Testing 128), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `hearth-and-harvest #2` | Bug | S | Scratch FAIL repeats: SQ-HH-227, -228, -262, -448, -1232, -1273, -1292, -1300 |
| `hearth-and-harvest #7` | Bug | S | Scratch FAIL SQ-HH-1563 (r1128q step 28): judged FAIL, cause not read yet |
| `pack/server #25` | Bug | S~ P | Generated falling blocks fall on first tick |
| `performance-and-server #19` | Bug | S P | Swap scan of new chunks: ItemMerges reads every container slot, which unpacks unopened loot chests and stalls the server tick |
| `blockrunner #22` | Planned | C | No lip between soft and sticky blocks of the same sink depth (honey next to wool) |
| `blockrunner #23` | Planned | C | Unripe wheat and other crops show their walk-through speed in WTHIT |
| `blockrunner #24` | Planned | S C | One snow layer: walk speed in WTHIT and its slowdown |
| `blockrunner #25` | Planned | S | Cobweb fully surrounded horizontally: horizontal speed matches the 5 and 6 neighbor case |
| `creative-compat-publish #35` | Planned | C | Fleet-Footed view shift halved: [fleet_footed] fov 0.125 [0.25] |
| `creative-compat-publish #36` | Planned | S C | Corpse keeps the player's exact curios layout: every ring lands in its own slot, nothing dumped back into the inventory, no ring duplication |
| `creative-compat-publish #37` | Planned | S | Head curio slot item stayed on the player after death |
| `creative-compat-publish #38` | Planned | S C | Elytra in the back curio slot pops off on reload |
| `creative-compat-publish #39` | Planned | C | Elytra in the back curio slot is not hidden by the visibility button |
| `creative-compat-publish #40` | Planned | C | Curios face and hands slots: rendered in their slots and named on face items |
| `creative-compat-publish #41` | Planned | S | Audit: ring items missing the Curios ring slot (MCA rings and others) |
| `creative-compat-publish #42` | Planned | C | Curios screen: extra slot columns grow leftward when the scroll bar shows, right column always fullest |
| `creative-compat-publish #43` | Planned | C | Armor goes to the cosmetic armor slots automatically while the cosmetic armor window is open |
| `creative-compat-publish #44` | Planned | C | Engineer's GUI button on the Curios, Cosmetic Armor and Attributes screens |
| `creative-compat-publish #45` | Planned | C | Remove the Team Manager and notifications buttons from the main inventory screen |
| `creative-compat-publish #46` | Planned | C | Cosmetic Armor and Curios buttons stay on both screens; pressing one toggles between them |
| `creative-compat-publish #47` | Planned | C | Attributes screen: collapsed by default with a short description per stat; shift expands to every current stat |
| `creative-compat-publish #48` | Planned | S C | Empty corpses can be attacked: they degrade to a skeleton, then break |
| `creative-compat-publish #49` | Planned | C | Nether fog visible without portals, colored per biome (wastes dark red, basalt black, crimson light red-orange, warped dark cyan, soul sand brown), the same colors through Immersive Portals; distance configurable, soft exponential from 6 chunks, hard limit 12 |
| `effect-text #3` | Planned | SQ-FGD-01 SQ-FGD-10 | Weak Stomach Nausea stays capped at I: probe and two docs say Nausea I |
| `engineering-recipes #3` | Planned | SQ-SPF-61 | Steel plate block recipe: the only steel plate block, compressed (nine plates to one block and back) |
| `food-tuning #15` | Planned |  | Food Dictionary: hand-made type sort mirroring the JEI food family order (after that is done) |
| `food-tuning #58` | Planned | S C | Harmony: a new source (not adzuki, not the diet ladder), e.g. a rare passive mob; applies Emptiness and hostile mob flee |
| `food-tuning #70` | Planned | SQ-RPI-09 to SQ-RPI-13 | Raspberry Pie 2.0 P1: XP from new foods (hunger, saturation, diversity, effects; x 1.003^n, cap 1000; config; Carrot resetOnDeath default pinned false) |
| `food-tuning #71` | Planned | CQ-RPI-94 | Raspberry Pie 2.0 P2: 'You got experience from eating a new food' message, XP green, waiting copies merge and move to the back |
| `food-tuning #72` | Planned | CQ-RPI-98 | Raspberry Pie 2.0 P3: Food Dictionary Experience page after the stats page; mod version 2.0.0 |
| `gameplay/misc #18` | Planned | C P | Dreamcatcher: tooltip, placeable, sleep rewards |
| `generators-and-tests #26` | Planned | H | Scratch rows the driver can not express: SQ-DEP-09b (ten boots, a Forge dependency refusal read as SKIP), SQ-WO-37 (server launched under strace), SQ-NSM-04 client half (client on the upgrade world) |
| `generators-and-tests #30` | Planned | CQ-MELT-02 CQ-CMP-21 CQ-CMP-26 CQ-RPS-14 CQ-RPS-15 | Row fixes from the owner screenshot review: CQ-MELT-02 capture shows no tooltip; CQ-CMP-21 belt and elytra not judgeable; CQ-RPS-15 food dict shots inconclusive |
| `generators-and-tests #32` | Planned | S | Reruns pull in what a row depends on: captures, bots, forceloads and toml edits made by earlier rows of its section |
| `generators-and-tests #33` | Planned | S | perfBot bots acknowledge teleports as a client does |
| `generators-and-tests #34` | Planned | S | Dated test baselines refreshed from a gate boot, diffs ignore absent mods |
| `generators-and-tests #35` | Planned | S | Target finder for rows that need a biome or structure: located fixture coordinates per seed |
| `generators-and-tests #36` | Planned | S | Row lint pre-checks: ids and commands against the dumps, namespaces against the modset, looks without a read, rejects matching the row's own echo, random-tick odds |
| `generators-and-tests #37` | Planned | S | qrun reads a row's log across the midnight log rotation; wait-until-state verb instead of fixed tick warps |
| `generators-and-tests #38` | Planned | S | Devtools verbs for mechanics rows: real villager sleep in a bed, read trade offers |
| `generators-and-tests #39` | Planned | C | Capture driver: clicks on scaled screens, JEI search by API with a result count, sp.sh wait outside the instance, capture jars copied not hard-linked |
| `generators-and-tests #40` | Planned | S C | Rewrite pass of the r1126q, r1128q, r1129pf and r1129cmr not-simple batch faults after the tool fixes |
| `generators-and-tests #43` | Planned | C | Client capture pipeline for mod page screenshots: scripted food sets, cursor positions and screens per shot, reset between sets |
| `generators-and-tests #44` | Planned | C | Raspberry Pie page shots: diversity up then down, inventory diet bar, full diet (vanilla), carrot dict hover, grayed kept slot, readable action bar, Drop confirm panel, slot under a permanent buff, gate line plus drink tooltip, Diet Log and Liquid Diet Log in JEI, Liquid Diet Log open, more Overview gate line and Food Dictionary uneaten page and custom order |
| `generators-and-tests #45` | Planned | none | Lower the capture client heap (9.4 GB resident, 2.3 GB free) in eval_client.py and the launcher args |
| `generators-and-tests #46` | Planned | SQ-UPG | SQ-UPG boot 1 crashes in Hearth's crow nest check on the old release jars: pin a Hearth jar with the crow fix, or change the dimension step |
| `generators-and-tests #47` | Planned | SQ-RFX-02 SQ-RFX-03 SQ-RFX-08 SQ-RFX-11 SQ-RFX-19 | Refresh the pack dump with /dumpall for the SQ-RFX dump-diff baselines (-02, -03, -08, -11, -19) and the held rows SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02 |
| `generators-and-tests #48` | Planned | SQ-FGD-15 | SQ-FGD-15: forced-spawn setup so the mooshroom ratios can be read (natural spawns too sparse) |
| `generators-and-tests #49` | Planned | SQ-VDF-04 | SQ-VDF-04: stuffed_zucchini_boat lookup shows no sequenced assembly though recipes.js:106 and the 2026-11-19 dump have it: batch fault or product |
| `generators-and-tests #50` | Planned | SQ-IP-15 | SQ-IP-15 inconclusive: Fleeting golem end position 40.5/-60/40.5 vs 42.58/40.26 earlier; one rerun, classify |
| `locate #7` | Planned | S P | End House not locatable (/place works) |
| `misc-gameplay #3` | Planned | S | Forgiving Void does not lift bot players out of the void |
| `mod-integration #59` | Planned | S C | Snow: 8 snow layers turn into a snow block |
| `mod-integration #60` | Planned | C | Snow: no snow overlay on full snow blocks |
| `mod-integration #61` | Planned | S | Snow: snow layers can be placed on ice and packed ice |
| `mod-integration #62` | Planned | SQ-OXD-14 | Iron door: oxidation owns the fan result (drop the pack splashing recipe); every Immersive Weathering exposed iron stage hand-crafts into its Dustrial Decor rusty block; list rusty blocks with no such recipe |
| `performance-and-server #1` | Planned | S | Boot log noise cleanup: 91 failed third-party compat recipes for absent mods |
| `performance-and-server #13` | Planned | C P | Persistent JEI tooltip and color search cache with staleness checks |
| `performance-and-server #20` | Planned | C P | JEI start 1 to 2 s slower on the perf jars: A/B the loading hooks (JEI stages, filter parts) |
| `performance-and-server #21` | Planned | S C P | Perf hook overhead: entity and block entity hooks time every call; per-call counting; reload listener split and chunk wait totals in the report |
| `performance-and-server #23` | Planned | S P | Creative Calendar season lookup loads chunks during random ticks |
| `performance-and-server #25` | Planned | C P | Entity costs in Workspace: Quark glass frames, Cloud Storage balloons and every water-pathing mob (deep capture, then a fix per mob) |
| `performance-and-server #26` | Planned | C P | Serene Seasons melt interval: A/B 4, 8, 16 |
| `publish-readiness #10` | Planned | C | Wave 1 update: the in-game checks moved from the wave 1 gate (corpse, portal fog, Fleet-Footed, Raspberry Pie standalone and paired rows) and the owner's 2026-12-01 error notes, then a Common, Compat and Raspberry Pie update |
| `raspberry-pie-publish #40` | Planned | C | Diet ladder view: bunch 4+ unlocks on one point into a 2x2, then up to 2x3 (3 high) |
| `raspberry-pie-publish #41` | Planned | S C | Vanilla diet ladder: Speed, Strength, Haste, Regeneration unlock later; Jump Boost, Night Vision, Luck, Water Breathing earlier |
| `raspberry-pie-publish #42` | Planned | C | Drop panel names where each dropped effect comes from: permanent, slot or this slot |
| `raspberry-pie-publish #43` | Planned | C | Effect window docks to the left of the inventory; opened by the shortcut it is movable, and stops being movable when the inventory closes |
| `raspberry-pie-publish #44` | Planned | C | Drop panel sums the hearts and stats lost |
| `raspberry-pie-publish #45` | Planned | C | Drop panel: lost effects wrap into a 2nd and 3rd column to the right when they reach the bottom |
| `raspberry-pie-publish #46` | Planned | C | Raspberry Pie effect hover tips in the diet bonus selection screens |
| `raspberry-pie-publish #47` | Planned | C | Adjustment icon: bread instead of paper |
| `raspberry-pie-publish #48` | Planned | C | Carrot Edition: eaten filters on the not-eaten tab too (not for the unlocked and eaten order sorts) |
| `raspberry-pie-publish #49` | Planned | C | Test: Carrot Edition history clear |
| `raspberry-pie-publish #50` | Planned | C | Liquid Diet Log overview page like the Food Dictionary; new inside texture |
| `raspberry-pie-publish #51` | Planned | C | Show diet effects in the inventory in creative mode |
| `raspberry-pie-publish #52` | Planned | C | Inventory effect list: permanent and temporary effects in two rows like the HUD, icons closer together |
| `releases #2` | Planned | none | Pack 1.3.1: non-blocking bugs and tweaks after 1.3.0, the wave 1 publish errors, the Common, Compat and Raspberry Pie update jars |
| `tooling/design-rules #2` | Planned |  | History audit (low priority) |
| `tooling/generators-and-tests #3` | Planned | S | Removed items keep their recipes |
| `ui/names #11` | Planned | S C P | Wardrobe backpacks: rename, no slots tooltip, no storage |
| `corpses #3` | Pinned | P | Work out ancient corpse loot tables (cave and ocean dead-player kits, tier check against loot_tiers.md) |
| `gameplay/tnt-and-portal #38` | Pinned | C P | Lighting a Flint and Terrasteel Nether portal kills the client |
| `tooling/scratch-1115-follow-ups #2` | Pinned | C | Flint and Terrasteel portal crashes AMD clients |
| `food/drinks #2` | In Progress | S C P | Tea cleanup |
| `food/seasoning #1` | In Progress | S P T | Salt system expansion |
| `food/seasoning #3` | In Progress | S C P | New seasonings |
| `largecontent/mod-additions #80` | In Progress | S C P | Packet Fixer and Debugify Reforged: open vanilla 1.19.2 bug fixes |
| `performance-and-server #12` | In Progress | C~ P | JEI start: tooltip scripts to Java, cheaper label hidden check and food pattern match, then measure |
| `tooling/process #7` | In Progress | none | Agent notes out of memory |
| `alcohol/brewinport #6` | Testing | S~ C P | Remainder buffer on the keg |
| `blocks/framed-and-decor #6` | Testing | S~ C P | Flower potting audit |
| `conventions #14` | Testing | SQ-DRK-08 | Tilled end stone and sea pickles |
| `conventions #15` | Testing | SQ-LOOT-02, SQ-RFX-16 to -18 | Global loot modifiers |
| `conventions #16` | Testing | SQ-LOOT-01 to -06, SQ-RFX-30, -32 | Split Creative Loot out of Creative Worldgen |
| `conventions #17` | Testing | SQ-RFX-01 to -02, -05, -07, -08, -14, -16, -19 | Registration and namespace |
| `conventions #18` | Testing | SQ-RFX-02 to -03, -11, -19 | Dict keys for literals and the lints |
| `conventions #20` | Testing | CQ-TT-04, CQ-TT-05 | Test-item palette switch |
| `conventions #22` | Testing | SQ-RFX-20 | Brewin' advancement scan |
| `conventions #23` | Testing | SQ-RFX-01, SQ-RFX-06, -07, -09, -12, -13, -16, -19, -27, SQ-EX-01, CQ-RFX-02 | Member checks, remaps, helper copies |
| `conventions #24` | Testing | SQ-RFX-01, -03, -07, -08, -12, -15, -19, -29, CQ-RFX-01, CQ-RFX-03 | Small fixes (added 2026-11-16) |
| `conventions #25` | Testing | SQ-RFX-04, -10 | Villager trade helper |
| `conventions #26` | Testing | SQ-RFX-21 to -23, SQ-MDL-01 | Delight loot through Creative Loot |
| `conventions #27` | Testing | SQ-AV-01 to -04, CQ-AV-01, CQ-AV-02 | No recipe unlocks |
| `conventions #28` | Testing | SQ-PST-09c, SQ-PST-10c, SQ-RFX-24, CQ-RFX-04 | Sideways edges and what the dependencies simplify |
| `conventions #29` | Testing | SQ-RFX-28 | patcherMod to Creative Common in text |
| `conventions #30` | Testing | SQ-RFX-25 to -27, SQ-BM-03, SQ-CAL-09, SQ-EX-01, CQ-RFX-05 | Underscores in own names, touches saves |
| `conventions #32` | Testing | CQ-TT-01 to -03, SQ-RFX-28 | American spelling and arrows |
| `conventions #38` | Testing | SQ-HH-1269 | Jar loot modifiers never run: Creative Loot GLM merge mixin matches nothing |
| `conventions #40` | Testing | SQ-CBP-07 SQ-CCO-16 | configs_edited backup drift: Common levelCaps missing, no Creative Loot toml, old Compat comments |
| `conventions #41` | Testing | SQ-RFX-28 | British spelling in Common, Creative Delight and Creative Worldgen config comments |
| `cooking/kitchen #1` | Testing | S+ C P | Remainder buffer on pot, kettle, oven |
| `cooking/kitchen #3` | Testing | S+ C P | Remainder buffer WTHIT line "Holding: ..." |
| `cooking/kitchen #4` | Testing | S+ P | Duplicate bowl when popping into the buffer |
| `cooking/kitchen #13` | Testing | S+ C P | Short delay before the bowl pops into the buffer |
| `cooking/kitchen #14` | Testing | S+ C P | Oven overflow buffer loses bottles and buckets |
| `corpses #1` | Testing | S+ C | Corpse decay on world time: skeleton after 7 days, empty corpse skeleton after 30 s and despawn after 5 min, shown armor follows contents (Creative Compat) |
| `corpses #2` | Testing | S C | Ancient corpses: skeletons on 3x3 flat cave floors (below y48, about 80% below y16) and ocean floors (cold and deep more common), about 1 per 32 chunks, loot rolled on first open (Creative Loot, only with Corpse loaded) |
| `corpses #4` | Testing | CQ-CMP-15 SQ-CMP-17 CQ-CMP-18 CQ-CMP-19 CQ-CMP-20 CQ-CMP-21 CQ-CMP-22 CQ-CMP-26 | Cosmetic armor and curios go into the corpse; corpse screen in sections by inventory location; cosmetic armor and visible curios shown on the corpse model |
| `corpses #5` | Testing | S C | Ancient corpse armor rolls: equip chains, 56/35/15/5 chances, material weights, oxidized or waxed copper, dyed leather colors (all configurable) |
| `corpses #6` | Testing | S+ C | Nether corpses wither (skeleton then wither skeleton corpse), End corpses keep the player model (Creative Compat) |
| `corpses #7` | Testing | S~ C | Visceral Heap Ancient Remains: empty breakable skeletons dropping bones, bone chunks, cracked bones and a skeleton skull 25% of the time |
| `corpses #8` | Testing | S C | Ancient corpse held items: wood, stone, copper or iron sword or pickaxe in the main hand (45%) and offhand (20%, half torches or bread), worn, rarely enchanted, copper oxidized or waxed; a corpse that rolls nothing gets a main hand tool (Creative Loot) |
| `creative-common-publish #22` | Testing | CQ-CC13-02 | Salt Melt and the standard salt dust lack a 'usable on ice and snow' tooltip line |
| `creative-common-publish #24` | Testing | CQ-CC13-05 | Potion names missing from the Common jar |
| `creative-compat-publish #8` | Testing | S | Weathered Cardboard Box moves from Creative Compat to Creative Engineering before Compat 1.0.0: id creativeengineering:weathered_cardboard_box, Compat ids in saves swapped back, item dict key kept, texture exemption (W2) moves with it |
| `creative-compat-publish #22` | Testing | CQ-CMP-33 | Ancient corpses are both named Corpse, not Ancient Corpse / Ancient Remains |
| `creative-compat-publish #23` | Testing | CQ-CMP-36 | Item Trash Can: remove '(deleted on close)' from its label |
| `creative-compat-publish #26` | Testing | CQ-CMP-41 SQ-CMP-40 | Remove the one-color Nether fog from Creative Compat: [nether_fog] setting, NetherFogColour, pack config line and project page line; every Nether biome keeps its own fog color, through portals too |
| `creative-compat-publish #27` | Testing | SQ-CMP-43 SQ-CMP-44 SQ-CMP-45 | Standalone features that depend on pack scripts |
| `creative-compat-publish #29` | Testing | S | Salt sources that do not random tick (The Salt's Salt Dust Block, the Hearth and Harvest salt licks) never melted packed ice beside them, and the Salt Dust Block never dissolved in water: added to [melting] extraRandomTickBlocks |
| `creative-delight-members #1` | Testing |  | Stale incubation_additions in the mod_names config |
| `creativesplit/ids #23` | Testing | S+ C | Ids that name the wrong owner jar: event subscriber mod ids, WTHIT plugin and option ids, JEI plugin uids and category ids, network channels; `ce` / `CE` commands, classes, member mod ids and constants outside Engineering |
| `creativesplit/namespace #13` | Testing | S~ | Move Creative Common's data to the `creativecommon` namespace; meal tooltips to CD, two fixes to Compat, Curios slots to Equipment |
| `crops #58` | Testing | SQ-SY-21 | Botany Pots growth times back at mod defaults |
| `decor-and-framed-blocks #1` | Testing | S | Framed flower pot and Supplementaries hanging pot accept different plants than the vanilla pot |
| `dishes/meals #5` | Testing | SQ-FF-11 SQ-FF-12 SQ-FF-29 | Feasts |
| `farming/crops #24` | Testing | S P T | Better soils raise nether crop yield |
| `farming/crops #32` | Testing | S+ C P | Create spout gun wets farmland |
| `food-tuning #2` | Testing | S+ P | Diet window 30 meals (endDecay 32 -> 30), respec ages out 5 (was 8) |
| `food-tuning #3` | Testing | S C | Diet Log: Apple Pie food history pages removed; last 30 meals list (duplicates shown) |
| `food-tuning #4` | Testing | C | Diversity shown rounded down (4.97 showed 5 before milestone 5) |
| `food-tuning #5` | Testing | C | Diet Log: per-page x, y, scale config; ladder and milestones one line lower |
| `food-tuning #6` | Testing | C | Diet Log: book background stretched by repeating its center strip, configurable width |
| `food-tuning #7` | Testing | C | Diet Log: mouse wheel flips pages |
| `food-tuning #8` | Testing | C | Diet Ladder bar: even spacing, last achieved milestone + next 4 |
| `food-tuning #9` | Testing | C | Diet Log icons: locked unlocks and unreached permanent buffs alternate their icon and the effect; unlocked effect gray with colored frame; slot rungs metal frame, no effect; active buffs green in Milestones |
| `food-tuning #10` | Testing | C | Gate text: N more unique food(s) to activate diet |
| `food-tuning #11` | Testing | C | Effect screen: smaller Change/Drop label text (buttons unchanged); hover shows how many foods age out |
| `food-tuning #13` | Testing | C | Food Dictionary: uneaten sort configurable (mod+name, name, easiest, hardest) |
| `food-tuning #14` | Testing | S C | Food Dictionary: eaten list 3-state sort button (newest unlock, latest eaten, uneaten order) |
| `food-tuning #39` | Testing | S+ C | RP standalone P2: default ladder = Apple Pie's ladder plus 10 vanilla unlockables and slots |
| `food-tuning #41` | Testing | S C | RP standalone P4: move Diet Log rename, recipe removal and item_dict keys out of the pack into Raspberry Pie |
| `food-tuning #44` | Testing | S C | RP standalone P7: pack ladder from the scratchpad (toggles, tick markers, hover taglines, new effect ids) |
| `food-tuning #46` | Testing | S~ C~ | RP standalone P9: isolation tests RPS-01 to -07 and RPI rerun |
| `food-tuning #47` | Testing | S+ C | Wither Immunity effect for the Raspberry Pie pack ladder (reserved unlock 22 at 47.1) |
| `food-tuning #48` | Testing | S C | Satiated (minecraft:saturation) as the RP pack ladder's final permanent buff at 100: V10 exception for flat rungs |
| `food-tuning #49` | Testing | S C | RP ladder: a later unlock replaces its parts (Clinging hides Climbing; Recovering hides Poison Immunity and Wither Immunity) |
| `food-tuning #50` | Testing | S C | RP ladder: once a permanent buff of an effect is active, a slot holding that effect grays out with a free respec |
| `food-tuning #51` | Testing | S C | Steady (Astringent): stops every slip effect (ice, soap), not dripleaf or pressure plates; JEI description |
| `food-tuning #52` | Testing | S C | Leaf Piercing: leaf particles of the pierced block trailing the arrow, a leaf poof where it enters |
| `food-tuning #53` | Testing | S C | Prickly II: tamed and passive mobs exempt (level I: tamed only); JEI description |
| `food-tuning #54` | Testing | S C | Lava Walker: crouch to drop into lava |
| `food-tuning #55` | Testing | S C | Fleet-Footed: lower field-of-view shift while its speed applies |
| `food-tuning #56` | Testing | S C | Display names: Astringent -> Steady, Poison Resistance -> Poison Immunity, Fire Resistance -> Fire Immunity |
| `food-tuning #57` | Testing | S C | Emptiness holds Patrol Nullifier and Phantom Bane as sub-effects |
| `food-tuning #63` | Testing | CQ-RPI-83 to CQ-RPI-91 | Raspberry Pie tweaks 2026-11-23: steady reached permanent icons, no level numeral on single-level effects, /solrp diversity and ladder commands, Stimulation back on the ladder |
| `food-tuning #65` | Testing | CQ-RPI-93 | Fleet-Footed holds Feather Feet as a sub-effect (applied hidden, listed in tooltips, JEI and JEED) |
| `gameplay/blockrunner #12` | Testing | S C P | Ice boat speed by ice type |
| `generators-and-tests #19` | Testing | SQ-WCT-05 | cdevtest rdetail shows no ingredients for smithing and IE sawmill recipes |
| `generators-and-tests #23` | Testing | S | Scratch rows: 1.2.02 upgrade section; drop pre-1.2.02 old-save and legacy-config rows; item-id rows as fresh-world rows |
| `generators-and-tests #24` | Testing | S | Scratch rows: r1118 correct-answer, lost-setup and tool fixes (plan_rowfix_r1118 R1, R2, R5, R6) |
| `generators-and-tests #31` | Testing | S | Rewrite the r1126q row faults and not-simple batch faults |
| `hearth-and-harvest #3` | Testing | SQ-RE-40 SQ-HH-1307 | Carrier and goat milk buckets have no fluid capability: tanks, cauldrons and drains refuse them |
| `item-physics #11` | Testing | SQ-RDB-02 | Rustic Delight coffees in the container family: move to food (float, burn) |
| `jars #15` | Testing | S P | Create pump moves no fluid between a tank and a jar |
| `jei/jei-ordering #7` | Testing | C | Remove fishing rods and backpacks from JEI ordering |
| `largecontent/mod-additions #30` | Testing | S | Farmer's Structures cook house pool names |
| `meta-structures #1` | Testing | SQ-SPF-70 | Meta structure parts skip the water check: ruin_scatter over deep water |
| `mob-spawns #1` | Testing | SQ-MOB-N5 | Lone villagers never spawn: vanilla SpawnerData turns MISC types into a pig |
| `mobs/tweaks #27` | Testing | S P | Iron golem summon cooldown after golem losses |
| `mod-integration #26` | Testing | S C | Snow! Real Magic: config and first-boot steps |
| `mod-integration #44` | Testing | S | Rabbit trap lures and catches nothing on a scratch server |
| `new-blocks #1` | Testing | S | Scratch FAIL SQ-PS15-27 (r1128q step 44): stick use on ice gives no use line; dragon armor values read 9/12/11/8 |
| `pack/server #19` | Testing | S+ P | Biome tuner solve on every launch |
| `performance-and-server #9` | Testing | S+ C~ P | Faster world load: turn the Steam 'n' Rails data fixer off |
| `performance-and-server #10` | Testing | S+ P | eugene datapack ticks only while a boss, fake trader or llama quest exists |
| `performance-and-server #11` | Testing | S~ C P | Cache the villager sleeping check behind Room For Two's bounding box hook |
| `performance-and-server #14` | Testing | P | Perf report in Markdown: ranked causes, slow-tick explanations, stack drill-down and run conditions |
| `performance-and-server #15` | Testing | S+ P | Perf detail levels and server tick hooks: random ticks, spawning, functions, scheduled ticks, event listeners, pathfinding |
| `performance-and-server #16` | Testing | S+ P | World generation and lighting profiling: stages, features, structures, noise functions, light engine |
| `performance-and-server #17` | Testing | C+ P | Client frame profiling: frame times, render stages, renderers, client listeners |
| `performance-and-server #18` | Testing | C~ S+ P | Loading profiling: record from launch, reload listeners, scripts, saved-data reads, JEI stages |
| `publish-readiness #8` | Testing | S | build_deploy dry run: 7 kubejs files without a KUBEJS_CLASSES rule, 4 jars without a mod_sides row |
| `raspberry-pie-publish #21` | Testing | C | Permanent buff icon keeps cycling diamond and effect while the buff is active: find and fix (rule unchanged: cycle until reached, effect alone while active) |
| `raspberry-pie-publish #22` | Testing | C | Steady text: Diet Log tagline 'No slipping; does not trigger plates, tripwires or dripleaf'; full effect description lists all three SteadyRules rules |
| `raspberry-pie-publish #23` | Testing | C | Hover taglines for the 19 ladder effects that have none: agent drafts, owner reviews the list before it is written |
| `raspberry-pie-publish #37` | Testing | CQ-RPS-14 | Drop confirm panel counts the lowered Adjustment entry and shows its icon, marked as lowered (it said 0 foods age out) |
| `raspberry-pie-publish #38` | Testing | SQ-RPS-16 | Raspberry Pie jar turns Carrot Edition hearts and milestones off by default |
| `raspberry-pie-publish #39` | Testing | CQ-RPS-15 | Already Tasted page hover: verify and fix |
| `recipes/metal #3` | Testing | S+ P | Rose gold in gold tags |
| `seasoning #30` | Testing | S | Scratch FAIL SQ-PS15-07 (r1128q step 42): Salt Melt use on ice, use-count line missing (0 of 1) |
| `sweets #9` | Testing | SQ-SMO-06 SQ-SMO-07 CQ-SMO-08 | Brain freeze: cold foods eaten close together can freeze the player for 5 to 20 s with a blue action-bar message |
| `terrain-adaptation #1` | Testing | SQ-CBA-18 SQ-CBC-04 | Ported structure datapacks dropped from structure tags as absent mods |
| `tooling/conventions #11` | Testing | SQ-RFX-01 to -32, CQ-RFX-01 to -05 (per section: conventions #13 to #37) | Rules violation fixes (design_rules V-01 to V-62) |
| `tooling/process #2` | Testing | S | Build stamps and install ledger |
| `tooling/process #3` | Testing | none | Design intake before building |
| `tooling/process #5` | Testing | S~ | Tiered scratch queue with expiry (phase 2) |
| `tooling/process #8` | Testing | S | Phase 3: clean-up passes, install baseline, features audit and CSV, TODO as the source of truth |
| `tooling/scratch-1115-follow-ups #1` | Testing | C | Wall exit lift: floor portal to wall portal stuck in floor |
| `tooling/scratch-1115-follow-ups #18` | Testing | S | Acid from rotten flesh and spider eyes in water |
| `tooling/scratch-1115-follow-ups #19` | Testing | S | Upgrade Aquatic guard for river tree worldgen files |
| `tooling/scratch-1115-follow-ups #20` | Testing | S C | Melting: 5x speed, magma snow guard, snow on blue ice and permafrost, IW cryosol and permafrost melt, snow melts by layer |
| `tooling/scratch-1115-follow-ups #22` | Testing | S C | Small fixes: campfire light tooltip, torches light campfires, dragon armor +4, Rare Ice worldgen only |
| `tooling/scratch-1115-follow-ups #23` | Testing | S C | Layers: BlockRunner materials, full snow to powder snow, jump and fall in layers, leather boots, leaf thorns and overlay, bamboo leaves drop |
| `tooling/scratch-1115-follow-ups #24` | Testing | S C | Raspberry Pie: single page, book scale 125%, horizontal buff slots and progress bar, icon swaps |
| `tooltips #21` | Testing | C | Duplicate mod name line in item tooltips (Sapling / Minecraft / Pottable / Minecraft) |
| `ui/loadingtips #5` | Testing | C | Tip ids, override packs, tips on every loading screen |
<!-- generated:status_index end open_work -->


| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | "none of these block and will go in 1.3.01" | clear | The upgrade test, the client crash bugs, the corpse and curios item loss and the knife go to 1.3.1 | 2026-12-01 | AskUserQuestion 2026-12-01 |
| R2 | "knife vanish is in creative mod" | open | Recorded on `cooking/kitchen #35`; read as "happens in creative mode", to confirm when the row is worked | 2026-12-01 | AskUserQuestion 2026-12-01 |

## 1. Moved from 1.3.0 and other open Bug rows

### 1.1. Moved from the 1.3.0 blocker candidates

| Row or rows | What | Note |
|---|---|---|
| UPG.qb (SQ-UPG-01 to -16) | 1.2.02 world boots on the new jars with ids, items, block entities, dimensions and configs carried | r1130w2 step 77 (2026-12-01): 11 FAIL, 2 LOOK; boot 1 on the 1.2.02 jars timed out at the manifest step, so most FAILs are likely a batch fault (judge first). Players on the live server meet this on 1.3.0 |
| `performance-and-server #8` | Client SIGSEGV on a teleport into the Nether with Distant Horizons | |
| `tooling/scratch-1115-follow-ups #2` | AMD portal SIGSEGV | Pinned by the owner until seen again (2026-11-29) |
| `cooking/kitchen #35` | Knife disappears on pickup from a cutting board | R2 |
| `creative-compat-publish #36` to `#38` | Corpse and curios item loss (section 2) | |

### 1.2. Other open Bug rows

`pack/server #25` (generated falling blocks fall on first tick), `pack/server #37` (boot ERROR baseline),
`performance-and-server #19` (swap scan unpacks loot chests), `jei/jei-coverage #8` (flower crown JEI freeze),
`farming/crops #42` (grass crop season lang), `gameplay/time #4` (clock frozen while sleeping), `creative-calendar #2`
(grass does not spread), `mobs/tweaks #2` (MCA villagers glitch while sleeping), `items/jars #7` (Create pump and
Supplementaries jar), `gear-tuning #1` (Equipment NCH errors off the full pack), `hearth-and-harvest #2` and `#7`
(scratch FAILs). Any of them fixed before 1.3.0 staging simply ships in 1.3.0.

## 2. Publish errors intake (scratchpad 2026-12-01, PUBLISH ERRORS FOUND)


The update jars for Common, Compat and Raspberry Pie are planned in [plan_wave1_update.md](plan_wave1_update.md)
(phases U-P1 to U-P5; its in-game checks in section 2). Every item below is a row with `plan_wave1_update.md` and
source `scratchpad 2026-12-01 PUBLISH ERRORS FOUND`; the class and the owner's words are in the row details.
Open items are asked before anything that depends on them is built (skill `intake`).

| # | Row | Item | Class |
|---|---|---|---|
| E1 | `mod-integration #59` | 8 snow layers turn into a snow block | clear |
| E2 | `mod-integration #60` | No snow overlay on full snow blocks | clear |
| E3 | `mod-integration #61` | Snow layers place on ice and packed ice | clear |
| E4 | `creative-compat-publish #35` | Fleet-Footed view shift halved (fov 0.125 [0.25]) | clear |
| E5 | `raspberry-pie-publish #40` | Ladder view: 4+ unlocks on one point as 2x2, then 2x3 | open |
| E6 | `raspberry-pie-publish #41` | Vanilla diet ladder unlock order (Speed, Strength, Haste, Regeneration later; Jump Boost, Night Vision, Luck, Water Breathing earlier) | open |
| E7 | `raspberry-pie-publish #42` | Drop panel names the source: permanent, slot, this slot | clear |
| E8 | `raspberry-pie-publish #43` | Effect window docking and movable state | open |
| E9 | `raspberry-pie-publish #44` | Drop panel sums lost hearts and stats | clear |
| E10 | `raspberry-pie-publish #45` | Lost effects wrap into 2nd and 3rd columns | clear |
| E11 | `raspberry-pie-publish #46` | Effect hover tips in the diet bonus selection screens | clear |
| E12 | `raspberry-pie-publish #47` | Adjustment icon: bread instead of paper | open (texture source) |
| E13 | `raspberry-pie-publish #48` | Carrot eaten filters on the not-eaten tab | clear |
| E14 | `raspberry-pie-publish #49` | Test: Carrot Edition history clear | clear |
| E15 | `raspberry-pie-publish #50` | Liquid Diet Log overview page, new inside texture | open (texture source) |
| E16 | `raspberry-pie-publish #51` | Diet effects in the inventory in creative mode | clear |
| E17 | `raspberry-pie-publish #52` | Inventory effects in two rows (permanent, temporary), icons closer | clear |
| E18 | `creative-compat-publish #36` | Corpse matches the player's curios layout; rings not dumped or duplicated | clear |
| E19 | `creative-compat-publish #37` | Head curio stays on the player after death | clear |
| E20 | `creative-compat-publish #38` | Elytra pops off the back curio slot on reload | clear |
| E21 | `creative-compat-publish #39` | Back-slot elytra ignores the visibility button | clear |
| E22 | `creative-compat-publish #40` | Curios face and hands slots: render and names | premise |
| E23 | `creative-compat-publish #41` | Audit: rings without the Curios ring slot (MCA and others) | clear |
| E24 | `creative-compat-publish #42` | Curios columns grow leftward with the scroll bar | clear |
| E25 | `creative-compat-publish #43` | Armor auto-fills cosmetic armor while its window is open | open |
| E26 | `creative-compat-publish #44` | Engineer's GUI on the Curios, Cosmetic Armor and Attributes screens | open |
| E27 | `creative-compat-publish #45` | Remove Team Manager and notifications buttons from the inventory | clear |
| E28 | `creative-compat-publish #46` | Cosmetic Armor and Curios buttons toggle between the two screens | clear |
| E29 | `creative-compat-publish #47` | Attributes screen collapsed by default, short descriptions, shift expands | premise |
| E30 | `creative-compat-publish #48` | Empty corpses attackable: skeleton, then broken | clear |
| E31 | `creative-compat-publish #49` | Nether fog per biome without portals, own palette, distance cap 12 chunks | conflict + premise (creative-compat-publish #26, owner 2026-11-28) |
| E32 | `blockrunner #22` | No lip between same-depth soft and sticky blocks | clear |
| E33 | `blockrunner #23` | Unripe crops show walk-through speed | clear |
| E34 | `blockrunner #24` | One snow layer: walk speed and slowdown | premise |
| E35 | `blockrunner #25` | Surrounded cobweb horizontal speed | clear |
| E36 | `generators-and-tests #43` | Client capture pipeline for mod page shots | clear |
| E37 | `generators-and-tests #44` | New Raspberry Pie page shots (missing list) | clear |

Not taken in (outside the PUBLISH ERRORS block): "pack needs to be able to ship default keybinds" and the log
warning piping (`known.log`) notes.

## 3. Wave 1 update (Creative Common, Creative Compat, Raspberry Pie)

Jars built from [plan_wave1_update.md](plan_wave1_update.md) (closed, merged here). Phases U-P1 to U-P5.

### 3.1. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| U1 | "fold gate 2 into a future 3-jar update plan" | clear | The section 8 in-game checks no longer hold the wave 1 upload; they gate the next Common, Compat and Raspberry Pie update, on that update's jars | 2026-12-01 | chat 2026-12-01 |
| U2 | "mark any nonblocking bugs/tweaks as part of 1.3.1, along with the PUBLISH ERRORS FOUND" | clear | This update ships in pack 1.3.1; the error notes are rows E1 to E37 in plan_1.3.1.md section 3 | 2026-12-01 | chat 2026-12-01 |
| U3 | Weak Stomach vs the Nausea cap (SQ-FGD-01, -10) | open | Cap at I stays; probe and two docs say "Nausea I" | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U4 | Iron door on a fan lane (SQ-OXD-14) | open | Oxidation owns it. Any Immersive Weathering exposed stage of iron can be hand-crafted into its Dustrial Decor rusty version; find the rusty blocks that have no such recipe | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U5 | Wild crops (SQ-RD-26) | open | Build the 2026-11-29 ruling now (no jungle bell peppers, coffee, savanna cotton) | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U6 | Flower pot drops (SQ-POT-04, -04v) | open | Diagnose first, then classify | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U7 | SQ-MELT-01 | open | Rerun with the snow read before the ice melts; diagnose only if it still fails | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U8 | SQ-FCB-01 | open | Clear the `recipes_to_remove.txt` backlog (45 output refs); the row stays strict | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U9 | SQ-SPF-61 | open | `creativeengineering:steel_plate_block` gets a recipe; it must be the only steel plate block; a compressed steel plate block is wanted | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U10 | Test infra (capture-client Xmx, teleport-acking bot, SQ-UPG Hearth boot, `/dumpall` baselines, SQ-FGD-15 forced spawn) | open | All five taken | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U11 | SQ-CWG-06, SQ-IP-15 | open | Investigate both: CWG-06 a product fix (`/place` should succeed at a located desert), IP-15 one rerun | 2026-12-01 | AskUserQuestion 2026-12-01 |
| U12 | SQ-VDF-04, CQ-PS15B-01 | open | Not asked: agent default, unconfirmed. VDF-04 diagnosed batch vs product; the `wthit_snow_3` shot stays an owner look | 2026-12-01 | agent default |

### 3.2. In-game checks (moved from plan_wave1_rebuild.md section 8)

Run on the update's release jars. "Seen 2026-12-01" is the owner's in-game pass on the pre-release jars (chat
2026-12-01, the PUBLISH GOOD list in todo/scratchpad.md); it is evidence, not the verdict on the update jars.

| Rows | In-game check | Setup | Seen 2026-12-01 |
|---|---|---|---|
| CQ-CMP-14, -20 | Corpse armor and held item disappear as taken; Nether corpse is a wither skeleton; the corpse wears its own cosmetic armor, not yours | Full pack; die in creative with `/kill` (NumaRevive downs a survival player) | not covered |
| CQ-CMP-15, -19 | Cosmetic armor and curios return to their own slots by click, shift-click and Transfer Items; extra items show under Additional Items | Same | problems reported (ring slots, a head curio kept on the player); owner notes not yet taken in (skill `intake`) |
| CQ-CMP-18 | Corpse screen: armor row, curio side panel, second column past 12, slot-type tooltip on hover | Same | not covered |
| CQ-CMP-21, -22 | Player and skeleton corpses show belt, necklace and elytra until taken | Same; look from several sides | rendering good on both; taking items and the Nether skeleton not covered |
| CQ-CMP-26 | Skeleton wings show the Customizable Elytra dye and banner; vanilla elytra shows vanilla wings | Same | elytra on the skeleton good; dye and banner not named |
| CQ-CMP-41 | Through a Nether portal: clear near the portal, full fog by about 32 blocks, in the far biome's color | Full pack | not covered |
| CQ-RPI-94 | Fleet-Footed view shift follows Compat `[fleet_footed] fov`; the old Raspberry Pie value carries over | Full pack; the carry-over line is already checked in the log | not covered |
| CQ-RPS-05, -14 | Eating, respec, drop and death change diversity and the Last meals grid and history as the rows say | Raspberry Pie standalone defaults, not the pack config | not covered |
| CQ-RPS-09 | Effect picker offers the right effects per diversity level; Adjustment meal hover | Same | unlocking and Adjustment good; the hover not named |
| CQ-RPS-12 | A dedicated server's diversity table reaches the client; Liquid Diet Log order | Prepared server and client pair (server jar carries a test table) | not covered |
| CQ-RPS-15 | Food Dictionary Hardest and Easiest order the uneaten foods; Diet Log width | Standalone defaults | sort works and is remembered |

Also seen good 2026-12-01 (supporting, not section 8 rows): milestone icon switching (`raspberry-pie-publish #21`),
diet effect slot snapping and look, dense wheat slowdown, pigs on wool and honey at one height (CQ-SINK-02), dropped
items on wool, sand and slime lie on top (first half of CQ-SINK-03), 6 and 7 snow layers stop a one-block jump, cobwebs
(except the horizontal speed in a fully surrounded cell).

### 3.3. Phases

| Phase | Work | Needs |
|---|---|---|
| U-P1 | Intake of the owner's 2026-12-01 error notes for the three jars (skill `intake`): split and classified 2026-12-01 into rows E1 to E37 ([plan_1.3.1.md](plan_1.3.1.md) section 3); the open, conflict and premise items are asked before their builds | owner |
| U-P2 | Fixes, one code session | U-P1 |
| U-P3 | Release builds from a clean commit, checks on, installed | U-P2 |
| U-P4 | Section 2 checks in game on the U-P3 jars, plus the scratch rows the fixes add | U-P3 |
| U-P5 | Release (skill `release`), order Common, Compat, Raspberry Pie | U-P4 clean |

### 3.3b. Scratch run r1201 / r1130w2 fixes

Source: [scratch_run_2026-12-01.md](testing/scratch_run_2026-12-01.md) sections 1.6 to 1.8 (the owner stopped the run
2026-12-01 15:17); rulings U3 to U12. Several items live in jars outside this update (Creative Delight, Engineering,
Worldgen); they ship with their own jars, and this section sequences the work inside U-P2. Run order: cheap and certain
first; every code phase ends with a build, install and queue rows (no scratch boot unless the owner asks). Failed rows
are rerun through `rerun.txt`. Steps F0 to F5 below are the work of U-P2.


#### F0: housekeeping (doc-pass)

- Spelling FAIL: "licence" -> "license" at `feature_writeup/project_pages/creative_compat.md:201` (the file already has an uncommitted edit; check it first). Then `check_all.py --fast`.
- Add TODO rows for items without one (steel plate block, FCB backlog, Weak Stomach docs, test-infra items); log the rulings on the existing rows named below.
- Add the "no jungle bell peppers, coffee, savanna cotton" check to the SQ-RD-26 row text only if the row's expect needs the new tag names.

#### F1: rulings that are already clear

| Item | Rows | Work | TODO row |
|---|---|---|---|
| Weak Stomach | SQ-FGD-01, -10 | Change the probe and the two docs to "Nausea I"; no code | new (docs) |
| Wild crops | SQ-RD-26 | Remove jungle from bell pepper and coffee tags and savanna from cotton in the wild-crop biome tags; check the generator that writes them (`tools/generators.json`), not just the output; rebuild Creative Delight | `farming/wild-crops #10` |
| Iron door | SQ-OXD-14 | Delete `iron_door_to_rusty_iron_door_by_splashing` in `misc_metal_crafts.js`; fan lane then gives `exposed_iron_door`. Add the hand-craft rule: each IW exposed iron stage -> the matching Dustrial Decor rusty block (through NCH). Audit: list every Dustrial Decor rusty block in the dumps and report those with no source recipe. Tighten the row regex | `mod-integration #34` |
| Steel plate block | SQ-SPF-61 | First dump-check that `creativeengineering:steel_plate_block` is the only steel plate block (the dict also lists `davebuildingmod:*_steel_plate`; those are colored plates, not blocks, confirm). Add a compressed recipe (9 steel plates -> 1 block, and back) through NCH; update the row to check steel | `recipes/engineering #10` family, new row |
| Recipe-removal backlog | SQ-FCB-01 | Walk the 45 output refs in `recipes_to_remove.txt`: for each, either drop the item from the removal list or remove the recipe that outputs a removed item; no row relaxation | new |

#### F2: product FAILs with a known row (code)

| Fail | TODO row | Work |
|---|---|---|
| SQ-CORN-07 | `largecontent/mod-additions #24` | Read the row log in `perf/runs/r1130w2/`, fix in Corn Delight member |
| SQ-FDB-07 | `largecontent/mod-additions #18` | same |
| SQ-VTD4-04 | `creativedelight/members #37` | same (Vintage Delight member) |
| SQ-SPF-51 | `recipes/engineering #10` | recipe fix in Engineering; share the build with steel plate |
| SQ-SHB-08, -09 | `mod-integration #44` | read log, fix |
| SQ-FTH-59 | `mod-integration #39` | read log, fix |
| SQ-PF-01, -02 | `pack/server #9` | read log, fix |
| SQ-FF-26 | `baking/baked-goods #2` | read log, fix |
| SQ-FN-02, -03 | `dishes/ocean #1` | read log, fix |

Each starts by reading `perf/runs/r1130w2/sNN_res/rows/<ROW>.log` (the run doc lists the step) and states cause before editing.
One agent per member jar, never two on the same jar; Creative Delight and Common builds go through `:creativeDelight:` / `:creativeCommon:`.

#### F3: diagnoses (no edit until the cause is read)

- **SQ-POT-04, -04v** (`blocks/framed-and-decor #6`): read `s62_res/rows/SQ-POT-04.log` against SQ-POT-09; decide product vs scratch-environment (likely gamerule or loot-context difference); then fix the code or the row.
- **SQ-MELT-01** (`creative-compat-publish #34`): reorder the row to read the snow cells before the ice melts, rerun; if the Salt Block is still absent, diagnose the melting recipes in Compat.
- **SQ-CWG-06** (`structures/metas #12`): reproduce `/place creativeworldgen:meta/meteorite_desert_pyramid` at a located desert, read the template-pool and biome check; fix in Worldgen.
- **SQ-IP-15**: one rerun; if Fleeting golem still ends at 40.5/-60/40.5, classify the earlier 42.58/40.26 as the row baseline fault.
- **SQ-VDF-04**: stuffed_zucchini_boat lookup shows no sequenced assembly though `recipes.js:106` and the 2026-11-19 dump have it. Check whether the lookup reads a stale dump (batch) or the recipe is dropped on load (product).
- **Not-simple batch faults** SQ-AR-01, SQ-WCD-04, SQ-VDF-04, SQ-FCB-01 and second-fault rows (SQ-SPF-40, -52): fix the row text per the skill's run default 11.

#### F4: test infrastructure

| Item | Work |
|---|---|
| Capture-client Xmx | Lower the heap in `eval_client.py` / launcher args (9.4 GB RSS, 2.3 GB available); re-measure on the next client block |
| Teleport-acking bot | Extend the perfBot (see `perf-suite-bot-players.md`) so SQ-CWG-09 and SQ-SPF-72 can read chunks after a teleport (`misc-gameplay #3`) |
| SQ-UPG Hearth | Boot 1 crashes in Hearth's crow nest check on the old release jars: pin a Hearth jar with the crow fix for boot 1, or change the dimension step; choose by what the old-save test needs |
| `/dumpall` baselines | Run `/dumpall` in the next game session so SQ-RFX -02, -03, -08, -11, -19 and the held rows SQ-CDJ-09, SQ-MDP-05, SQ-CDFW-02, SQ-DCM-02 get fresh baselines |
| SQ-FGD-15 | Replace natural spawns with a forced-spawn setup so the mooshroom ratios can be read |

#### F5: closing the run

- Rerun list `perf/runs/r1130w2/rerun.txt` (SQ-SVA-05, SQ-RE-40, SQ-NSM-08, SQ-FF-07) plus every row touched above.
- Resume the drive: `python3 tools/scratch_query/qrun.py drive resume r1130w2` (step 205 MELT section 1 onward through 284, client block of 83 rows, end `/dumpall`), then tiers 3 and 4.
- Owner hand checks left: CQ-SINK-02, -03, CQ-PS15B-01 shots (including `wthit_snow_3` showing stone under the crosshair); client halves of SQ-MG-16, SQ-CP-04, SQ-PG-01b, SQ-NSM-10, SQ-OXD-12; OWNER-verdict rows not rerun (CQ-CMP-14, -15, -18 to -22, -26, -41, CQ-RPS-05, -09, -12, -14, -15, CQ-RPI-94).

#### TODO rows for 3b (added 2026-12-01)

New: `engineering-recipes #3` (steel plate block), `mod-integration #62` (iron door and rusty hand-craft), `effect-text #3` (Weak Stomach docs),
`generators-and-tests #45` (capture client heap), `#46` (SQ-UPG Hearth boot), `#47` (`/dumpall` baselines), `#48` (SQ-FGD-15 forced spawn), `#49` (SQ-VDF-04),
`#50` (SQ-IP-15). Existing rows now pointing at this plan: `tooling/generators-and-tests #3` (SQ-FCB-01 backlog), `generators-and-tests #33`
(teleport-acking bot, also in plan_batch_faults_perf_1129.md A2: build it once), `#40` (not-simple batch faults).

#### Changelog and docs

Player-visible changes get bullets in `kubejs/assets/creativecommon/changelog/unreleased.md` (iron door fan result and rusty
hand-craft, steel plate block recipe, wild-crop biomes, any recipe removal that changes a player recipe); test-only and
doc-only items get none. Writeups and test lists for each touched feature are updated in the same phase; run
`python3 tools/status_index.py` and `python3 tools/changelog_lint.py`.

#### Hand-over format

Per phase: files changed, jars built and pending install (`jarstamp.py pending`), the exact row ids to run, and whether a
changelog bullet was added.

### 3.3c. To prompt the owner (U-P1 open items)

Asked with AskUserQuestion (skill `intake`, up to 4 per call, recommended option first) before the row's build; the
answer goes into section 1 as a ruling and the row's `decisions`. Rows and the owner's words: [plan_1.3.1.md](plan_1.3.1.md)
section 3.

| # | Row | Class | Question to prompt | Options to offer |
|---|---|---|---|---|
| P1 | E5 `raspberry-pie-publish #40` | open | Ladder view: how do 5 and 6+ unlocks on one point lay out? | 5 = 2x3 with one empty cell, 6 = full 2x3, 7+ adds a column (recommended); 5 = 2x2 plus one below; ASCII preview of each |
| P2 | E6 `raspberry-pie-publish #41` | open | New diversity level for each of Speed, Strength, Haste, Regeneration (later) and Jump Boost, Night Vision, Luck, Water Breathing (earlier) | Swap the two groups' current levels pairwise (recommended); owner gives a level per effect; fold into the ladder redesign `raspberry-pie-publish #34` |
| P3 | E8 `raspberry-pie-publish #43` | open | 'rp effect window auto aligns on left of inventory, disables movable when the inventory is closed in the shortcut was used': is this the bug seen or the wanted behavior? | Wanted: docks left of the inventory, movable only when opened by the shortcut (recommended); bug: it should stay where the player put it |
| P4 | E12 `raspberry-pie-publish #47` | open (texture) | Source for the Adjustment bread icon | Copy the vanilla bread item texture (recommended); another bread (owner names it); sources.csv row either way |
| P5 | E15 `raspberry-pie-publish #50` | open (texture) | Liquid Diet Log overview page: source and palette of the new inside texture | Owner names the source and palette (no default: textures are never picked by the agent) |
| P6 | E25 `creative-compat-publish #43` | open | 'auto fill armor to cosmetic armor when its window is open': which behavior? | Shift-click armor goes to the cosmetic slots while that screen is open (recommended); worn armor is copied into empty cosmetic slots on opening |
| P7 | E26 `creative-compat-publish #44` | open | 'add engineers gui to curios, cosmetic armor, attributes tab screens': which button or screen is the engineer's GUI? | Premise check first (find the button on the inventory screen and name its mod), then confirm with a screenshot |
| P8 | E31 `creative-compat-publish #49` | conflict + premise | Nether fog: the owner palette (wastes dark red, basalt black, crimson light red-orange, warped dark cyan, soul sand brown) replaces the 2026-11-28 ruling of vanilla per-biome fog (`creative-compat-publish #26`)? | Owner palette, vanilla fog off in the Nether, same colors through portals, soft from 6 chunks, hard cap 12 (recommended, as written); vanilla biome colors with only the distance cap. Ask after the premise check of why no fog shows |
| P9 | `cooking/kitchen #35` | open | 'knife vanish is in creative mod': read as 'happens in creative mode'? | Creative mode only: low priority, survival check (recommended); it is in a Creative mod's code |

Premise checks before their builds, prompted only when the finding leaves two readings: E22 `creative-compat-publish #40`
(which mod registers the face and hands slots, their icons and names), E29 `creative-compat-publish #47` (which mod draws
the Attributes screen and its shift tip), E34 `blockrunner #24` (whether one snow layer is excluded on purpose).

## 4. Bug fixes, scratch-test faults and tooling rows (by origin plan)


#### From [plan_batch_faults_perf_1129.md](plan_batch_faults_perf_1129.md)

| Id | Status | Change |
|---|---|---|
| `generators-and-tests #32` | Planned | Reruns pull in what a row depends on: captures, bots, forceloads and toml edits made by earlier rows |
| `generators-and-tests #34` | Planned | Dated test baselines refreshed from a gate boot, diffs ignore absent mods |
| `generators-and-tests #35` | Planned | Target finder for rows that need a biome or structure: located fixture coordinates per seed |
| `generators-and-tests #36` | Planned | Row lint pre-checks: ids and commands against the dumps, namespaces against the modset, looks withou |
| `generators-and-tests #37` | Planned | qrun reads a row's log across the midnight log rotation; wait-until-state verb instead of fixed tick |
| `generators-and-tests #38` | Planned | Devtools verbs for mechanics rows: real villager sleep in a bed, read trade offers |
| `generators-and-tests #39` | Planned | Capture driver: clicks on scaled screens, JEI search by API with a result count, sp.sh wait outside  |
| `hearth-and-harvest #7` | Bug | Scratch FAIL SQ-HH-1563 (r1128q step 28): judged FAIL, cause not read yet |
| `new-blocks #1` | Testing | Scratch FAIL SQ-PS15-27 (r1128q step 44): stick use on ice gives no use line; dragon armor values re |
| `performance-and-server #19` | Bug | Swap scan of new chunks: ItemMerges reads every container slot, which unpacks unopened loot chests a |
| `performance-and-server #20` | Planned | JEI start 1 to 2 s slower on the perf jars: A/B the loading hooks (JEI stages, filter parts) |
| `performance-and-server #21` | Planned | Perf hook overhead: entity and block entity hooks time every call; per-call counting; reload listene |
| `performance-and-server #23` | Planned | Creative Calendar season lookup loads chunks during random ticks |
| `performance-and-server #25` | Planned | Entity costs in Workspace: Quark glass frames, Cloud Storage balloons and every water-pathing mob (d |
| `performance-and-server #26` | Planned | Serene Seasons melt interval: A/B 4, 8, 16 |
| `seasoning #30` | Testing | Scratch FAIL SQ-PS15-07 (r1128q step 42): Salt Melt use on ice, use-count line missing (0 of 1) |

#### From [plan_bugfix_r1118.md](plan_bugfix_r1118.md)

| Id | Status | Change |
|---|---|---|
| `conventions #38` | Testing | Jar loot modifiers never run: Creative Loot GLM merge mixin matches nothing |
| `creative-delight-members #1` | Testing | Stale incubation_additions in the mod_names config |
| `crops #58` | Testing | Botany Pots growth times back at mod defaults |
| `generators-and-tests #19` | Testing | cdevtest rdetail shows no ingredients for smithing and IE sawmill recipes |
| `performance-and-server #1` | Planned | Boot log noise cleanup: 91 failed third-party compat recipes for absent mods |
| `recipes/metal #3` | Testing | Rose gold in gold tags |

#### From [plan_bugfix_r1118.md](plan_bugfix_r1118.md), [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `terrain-adaptation #1` | Testing | Ported structure datapacks dropped from structure tags as absent mods |

#### From [plan_post_scratch_1115.md](plan_post_scratch_1115.md)

| Id | Status | Change |
|---|---|---|
| `gameplay/tnt-and-portal #38` | Pinned | Lighting a Flint and Terrasteel Nether portal kills the client |
| `tooling/scratch-1115-follow-ups #18` | Testing | Acid from rotten flesh and spider eyes in water |
| `tooling/scratch-1115-follow-ups #19` | Testing | Upgrade Aquatic guard for river tree worldgen files |
| `tooling/scratch-1115-follow-ups #20` | Testing | Melting: 5x speed, magma snow guard, snow on blue ice and permafrost, IW cryosol and permafrost melt |

#### From [plan_process_overhaul.md](plan_process_overhaul.md)

| Id | Status | Change |
|---|---|---|
| `tooling/process #3` | Testing | Design intake before building |
| `tooling/process #5` | Testing | Tiered scratch queue with expiry (phase 2) |
| `tooling/process #7` | In Progress | Agent notes out of memory |
| `tooling/process #8` | Testing | Phase 3: clean-up passes, install baseline, features audit and CSV, TODO as the source of truth |

#### From [plan_process_overhaul.md](plan_process_overhaul.md), [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `tooling/process #2` | Testing | Build stamps and install ledger |

#### From [plan_remainder_buffer_old.md](plan_remainder_buffer_old.md)

| Id | Status | Change |
|---|---|---|
| `alcohol/brewinport #6` | Testing | Remainder buffer on the keg |
| `food/drinks #2` | In Progress | Tea cleanup |

#### From [plan_rowfix_r1118.md](plan_rowfix_r1118.md)

| Id | Status | Change |
|---|---|---|
| `generators-and-tests #23` | Testing | Scratch rows: 1.2.02 upgrade section; drop pre-1.2.02 old-save and legacy-config rows; item-id rows  |
| `generators-and-tests #24` | Testing | Scratch rows: r1118 correct-answer, lost-setup and tool fixes (plan_rowfix_r1118 R1, R2, R5, R6) |
| `generators-and-tests #26` | Planned | Scratch rows the driver can not express: SQ-DEP-09b (ten boots, a Forge dependency refusal read as S |

#### From [plan_rules_fixes.md](plan_rules_fixes.md)

| Id | Status | Change |
|---|---|---|
| `conventions #14` | Testing | Tilled end stone and sea pickles |
| `conventions #15` | Testing | Global loot modifiers |
| `conventions #16` | Testing | Split Creative Loot out of Creative Worldgen |
| `conventions #17` | Testing | Registration and namespace |
| `conventions #18` | Testing | Dict keys for literals and the lints |
| `conventions #20` | Testing | Test-item palette switch |
| `conventions #22` | Testing | Brewin' advancement scan |
| `conventions #23` | Testing | Member checks, remaps, helper copies |
| `conventions #24` | Testing | Small fixes (added 2026-11-16) |
| `conventions #25` | Testing | Villager trade helper |
| `conventions #26` | Testing | Delight loot through Creative Loot |
| `conventions #27` | Testing | No recipe unlocks |
| `conventions #28` | Testing | Sideways edges and what the dependencies simplify |
| `conventions #29` | Testing | patcherMod to Creative Common in text |
| `conventions #30` | Testing | Underscores in own names, touches saves |
| `conventions #32` | Testing | American spelling and arrows |
| `tooling/conventions #11` | Testing | Rules violation fixes (design_rules V-01 to V-62) |
| `tooling/design-rules #2` | Planned | History audit (low priority) |

#### From [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `blocks/framed-and-decor #6` | Testing | Flower potting audit |
| `conventions #40` | Testing | configs_edited backup drift: Common levelCaps missing, no Creative Loot toml, old Compat comments |
| `conventions #41` | Testing | British spelling in Common, Creative Delight and Creative Worldgen config comments |
| `decor-and-framed-blocks #1` | Testing | Framed flower pot and Supplementaries hanging pot accept different plants than the vanilla pot |
| `food/seasoning #1` | In Progress | Salt system expansion |
| `generators-and-tests #31` | Testing | Rewrite the r1126q row faults and not-simple batch faults |
| `hearth-and-harvest #2` | Bug | Scratch FAIL repeats: SQ-HH-227, -228, -262, -448, -1232, -1273, -1292, -1300 |
| `hearth-and-harvest #3` | Testing | Carrier and goat milk buckets have no fluid capability: tanks, cauldrons and drains refuse them |
| `item-physics #11` | Testing | Rustic Delight coffees in the container family: move to food (float, burn) |
| `jars #15` | Testing | Create pump moves no fluid between a tank and a jar |
| `locate #7` | Planned | End House not locatable (/place works) |
| `meta-structures #1` | Testing | Meta structure parts skip the water check: ruin_scatter over deep water |
| `misc-gameplay #3` | Planned | Forgiving Void does not lift bot players out of the void |
| `mob-spawns #1` | Testing | Lone villagers never spawn: vanilla SpawnerData turns MISC types into a pig |
| `mod-integration #44` | Testing | Rabbit trap lures and catches nothing on a scratch server |
| `publish-readiness #8` | Testing | build_deploy dry run: 7 kubejs files without a KUBEJS_CLASSES rule, 4 jars without a mod_sides row |

#### From [plan_wave1_rebuild.md](plan_wave1_rebuild.md)

| Id | Status | Change |
|---|---|---|
| `generators-and-tests #30` | Planned | Row fixes from the owner screenshot review: CQ-MELT-02 capture shows no tooltip; CQ-CMP-21 belt and  |

## 5. Creative Common rows (by origin plan)


#### From [plan_creative_tips.md](plan_creative_tips.md), [plan_loading_tips_screens.md](plan_loading_tips_screens.md)

| Id | Status | Change |
|---|---|---|
| `ui/loadingtips #5` | Testing | Tip ids, override packs, tips on every loading screen |

#### From [plan_crop_yields_wave2.md](plan_crop_yields_wave2.md)

| Id | Status | Change |
|---|---|---|
| `farming/crops #24` | Testing | Better soils raise nether crop yield |

#### From [plan_food_batch_1119.md](plan_food_batch_1119.md)

| Id | Status | Change |
|---|---|---|
| `dishes/meals #5` | Testing | Feasts |
| `food/seasoning #3` | In Progress | New seasonings |

#### From [plan_hearth_crow_swap.md](plan_hearth_crow_swap.md)

| Id | Status | Change |
|---|---|---|
| `farming/crops #32` | Testing | Create spout gun wets farmland |
| `gameplay/misc #18` | Planned | Dreamcatcher: tooltip, placeable, sleep rewards |
| `ui/names #11` | Planned | Wardrobe backpacks: rename, no slots tooltip, no storage |

#### From [plan_load_tick_perf.md](plan_load_tick_perf.md)

| Id | Status | Change |
|---|---|---|
| `performance-and-server #10` | Testing | eugene datapack ticks only while a boss, fake trader or llama quest exists |
| `performance-and-server #12` | In Progress | JEI start: tooltip scripts to Java, cheaper label hidden check and food pattern match, then measure |
| `performance-and-server #13` | Planned | Persistent JEI tooltip and color search cache with staleness checks |
| `performance-and-server #14` | Testing | Perf report in Markdown: ranked causes, slow-tick explanations, stack drill-down and run conditions |
| `performance-and-server #15` | Testing | Perf detail levels and server tick hooks: random ticks, spawning, functions, scheduled ticks, event  |
| `performance-and-server #16` | Testing | World generation and lighting profiling: stages, features, structures, noise functions, light engine |
| `performance-and-server #17` | Testing | Client frame profiling: frame times, render stages, renderers, client listeners |
| `performance-and-server #18` | Testing | Loading profiling: record from launch, reload listeners, scripts, saved-data reads, JEI stages |
| `performance-and-server #9` | Testing | Faster world load: turn the Steam 'n' Rails data fixer off |

#### From [plan_remainder_buffer_old.md](plan_remainder_buffer_old.md)

| Id | Status | Change |
|---|---|---|
| `cooking/kitchen #1` | Testing | Remainder buffer on pot, kettle, oven |
| `cooking/kitchen #13` | Testing | Short delay before the bowl pops into the buffer |
| `cooking/kitchen #14` | Testing | Oven overflow buffer loses bottles and buckets |
| `cooking/kitchen #3` | Testing | Remainder buffer WTHIT line "Holding: ..." |
| `cooking/kitchen #4` | Testing | Duplicate bowl when popping into the buffer |

#### From [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `largecontent/mod-additions #30` | Testing | Farmer's Structures cook house pool names |
| `largecontent/mod-additions #80` | In Progress | Packet Fixer and Debugify Reforged: open vanilla 1.19.2 bug fixes |
| `pack/server #19` | Testing | Biome tuner solve on every launch |
| `pack/server #25` | Bug | Generated falling blocks fall on first tick |

#### From [plan_small_fixes_1116.md](plan_small_fixes_1116.md)

| Id | Status | Change |
|---|---|---|
| `jei/jei-ordering #7` | Testing | Remove fishing rods and backpacks from JEI ordering |

#### From [plan_smoothies.md](plan_smoothies.md)

| Id | Status | Change |
|---|---|---|
| `sweets #9` | Testing | Brain freeze: cold foods eaten close together can freeze the player for 5 to 20 s with a blue action |

#### From [plan_wave1_publish.md](plan_wave1_publish.md)

| Id | Status | Change |
|---|---|---|
| `creative-common-publish #22` | Testing | Salt Melt and the standard salt dust lack a 'usable on ice and snow' tooltip line |

#### From [plan_wave1_rebuild.md](plan_wave1_rebuild.md)

| Id | Status | Change |
|---|---|---|
| `creative-common-publish #24` | Testing | Potion names missing from the Common jar |

## 6. Creative Compat rows (by origin plan)


#### From [plan_batch_faults_perf_1129.md](plan_batch_faults_perf_1129.md)

| Id | Status | Change |
|---|---|---|
| `tooltips #21` | Testing | Duplicate mod name line in item tooltips (Sapling / Minecraft / Pottable / Minecraft) |

#### From [plan_cd_namespace.md](plan_cd_namespace.md), [plan_owner_ids.md](plan_owner_ids.md)

| Id | Status | Change |
|---|---|---|
| `creativesplit/ids #23` | Testing | Ids that name the wrong owner jar: event subscriber mod ids, WTHIT plugin and option ids, JEI plugin |
| `creativesplit/namespace #13` | Testing | Move Creative Common's data to the `creativecommon` namespace; meal tooltips to CD, two fixes to Com |

#### From [plan_corpses.md](plan_corpses.md)

| Id | Status | Change |
|---|---|---|
| `corpses #1` | Testing | Corpse decay on world time: skeleton after 7 days, empty corpse skeleton after 30 s and despawn afte |
| `corpses #2` | Testing | Ancient corpses: skeletons on 3x3 flat cave floors (below y48, about 80% below y16) and ocean floors |
| `corpses #3` | Pinned | Work out ancient corpse loot tables (cave and ocean dead-player kits, tier check against loot_tiers. |
| `corpses #4` | Testing | Cosmetic armor and curios go into the corpse; corpse screen in sections by inventory location; cosme |
| `corpses #5` | Testing | Ancient corpse armor rolls: equip chains, 56/35/15/5 chances, material weights, oxidized or waxed co |
| `corpses #6` | Testing | Nether corpses wither (skeleton then wither skeleton corpse), End corpses keep the player model (Cre |
| `corpses #7` | Testing | Visceral Heap Ancient Remains: empty breakable skeletons dropping bones, bone chunks, cracked bones  |
| `corpses #8` | Testing | Ancient corpse held items: wood, stone, copper or iron sword or pickaxe in the main hand (45%) and o |

#### From [plan_load_tick_perf.md](plan_load_tick_perf.md)

| Id | Status | Change |
|---|---|---|
| `performance-and-server #11` | Testing | Cache the villager sleeping check behind Room For Two's bounding box hook |

#### From [plan_post_scratch_1115.md](plan_post_scratch_1115.md)

| Id | Status | Change |
|---|---|---|
| `tooling/scratch-1115-follow-ups #1` | Testing | Wall exit lift: floor portal to wall portal stuck in floor |
| `tooling/scratch-1115-follow-ups #2` | Pinned | Flint and Terrasteel portal crashes AMD clients |
| `tooling/scratch-1115-follow-ups #22` | Testing | Small fixes: campfire light tooltip, torches light campfires, dragon armor +4, Rare Ice worldgen onl |
| `tooling/scratch-1115-follow-ups #23` | Testing | Layers: BlockRunner materials, full snow to powder snow, jump and fall in layers, leather boots, lea |

#### From [plan_scratch_fixes_r1126q.md](plan_scratch_fixes_r1126q.md)

| Id | Status | Change |
|---|---|---|
| `mod-integration #26` | Testing | Snow! Real Magic: config and first-boot steps |

#### From [plan_small_fixes_1116.md](plan_small_fixes_1116.md)

| Id | Status | Change |
|---|---|---|
| `gameplay/blockrunner #12` | Testing | Ice boat speed by ice type |
| `mobs/tweaks #27` | Testing | Iron golem summon cooldown after golem losses |

#### From [plan_wave1_publish.md](plan_wave1_publish.md)

| Id | Status | Change |
|---|---|---|
| `creative-compat-publish #22` | Testing | Ancient corpses are both named Corpse, not Ancient Corpse / Ancient Remains |
| `creative-compat-publish #23` | Testing | Item Trash Can: remove '(deleted on close)' from its label |
| `creative-compat-publish #8` | Testing | Weathered Cardboard Box moves from Creative Compat to Creative Engineering before Compat 1.0.0: id c |

#### From [plan_wave1_rebuild.md](plan_wave1_rebuild.md)

| Id | Status | Change |
|---|---|---|
| `creative-compat-publish #26` | Testing | Remove the one-color Nether fog from Creative Compat: [nether_fog] setting, NetherFogColour, pack co |
| `creative-compat-publish #27` | Testing | Standalone features that depend on pack scripts |
| `creative-compat-publish #29` | Testing | Salt sources that do not random tick (The Salt's Salt Dust Block, the Hearth and Harvest salt licks) |

## 7. Raspberry Pie rows (by origin plan)


#### From [plan_batch_faults_perf_1129.md](plan_batch_faults_perf_1129.md)

| Id | Status | Change |
|---|---|---|
| `raspberry-pie-publish #39` | Testing | Already Tasted page hover: verify and fix |

#### From [plan_diet_books.md](plan_diet_books.md)

| Id | Status | Change |
|---|---|---|
| `food-tuning #10` | Testing | Gate text: N more unique food(s) to activate diet |
| `food-tuning #11` | Testing | Effect screen: smaller Change/Drop label text (buttons unchanged); hover shows how many foods age ou |
| `food-tuning #13` | Testing | Food Dictionary: uneaten sort configurable (mod+name, name, easiest, hardest) |
| `food-tuning #14` | Testing | Food Dictionary: eaten list 3-state sort button (newest unlock, latest eaten, uneaten order) |
| `food-tuning #15` | Planned | Food Dictionary: hand-made type sort mirroring the JEI food family order (after that is done) |
| `food-tuning #2` | Testing | Diet window 30 meals (endDecay 32 -> 30), respec ages out 5 (was 8) |
| `food-tuning #3` | Testing | Diet Log: Apple Pie food history pages removed; last 30 meals list (duplicates shown) |
| `food-tuning #4` | Testing | Diversity shown rounded down (4.97 showed 5 before milestone 5) |
| `food-tuning #5` | Testing | Diet Log: per-page x, y, scale config; ladder and milestones one line lower |
| `food-tuning #6` | Testing | Diet Log: book background stretched by repeating its center strip, configurable width |
| `food-tuning #7` | Testing | Diet Log: mouse wheel flips pages |
| `food-tuning #8` | Testing | Diet Ladder bar: even spacing, last achieved milestone + next 4 |
| `food-tuning #9` | Testing | Diet Log icons: locked unlocks and unreached permanent buffs alternate their icon and the effect; un |

#### From [plan_post_scratch_1115.md](plan_post_scratch_1115.md)

| Id | Status | Change |
|---|---|---|
| `tooling/scratch-1115-follow-ups #24` | Testing | Raspberry Pie: single page, book scale 125%, horizontal buff slots and progress bar, icon swaps |

#### From [plan_rp_standalone.md](plan_rp_standalone.md)

| Id | Status | Change |
|---|---|---|
| `food-tuning #39` | Testing | RP standalone P2: default ladder = Apple Pie's ladder plus 10 vanilla unlockables and slots |
| `food-tuning #41` | Testing | RP standalone P4: move Diet Log rename, recipe removal and item_dict keys out of the pack into Raspb |
| `food-tuning #44` | Testing | RP standalone P7: pack ladder from the scratchpad (toggles, tick markers, hover taglines, new effect |
| `food-tuning #46` | Testing | RP standalone P9: isolation tests RPS-01 to -07 and RPI rerun |
| `food-tuning #47` | Testing | Wither Immunity effect for the Raspberry Pie pack ladder (reserved unlock 22 at 47.1) |
| `food-tuning #48` | Testing | Satiated (minecraft:saturation) as the RP pack ladder's final permanent buff at 100: V10 exception f |
| `food-tuning #49` | Testing | RP ladder: a later unlock replaces its parts (Clinging hides Climbing; Recovering hides Poison Immun |
| `food-tuning #50` | Testing | RP ladder: once a permanent buff of an effect is active, a slot holding that effect grays out with a |
| `food-tuning #51` | Testing | Steady (Astringent): stops every slip effect (ice, soap), not dripleaf or pressure plates; JEI descr |
| `food-tuning #52` | Testing | Leaf Piercing: leaf particles of the pierced block trailing the arrow, a leaf poof where it enters |
| `food-tuning #53` | Testing | Prickly II: tamed and passive mobs exempt (level I: tamed only); JEI description |
| `food-tuning #54` | Testing | Lava Walker: crouch to drop into lava |
| `food-tuning #55` | Testing | Fleet-Footed: lower field-of-view shift while its speed applies |
| `food-tuning #56` | Testing | Display names: Astringent -> Steady, Poison Resistance -> Poison Immunity, Fire Resistance -> Fire I |
| `food-tuning #57` | Testing | Emptiness holds Patrol Nullifier and Phantom Bane as sub-effects |
| `food-tuning #58` | Planned | Harmony: a new source (not adzuki, not the diet ladder), e.g. a rare passive mob; applies Emptiness  |
| `food-tuning #63` | Testing | Raspberry Pie tweaks 2026-11-23: steady reached permanent icons, no level numeral on single-level ef |
| `food-tuning #65` | Testing | Fleet-Footed holds Feather Feet as a sub-effect (applied hidden, listed in tooltips, JEI and JEED) |

#### From [plan_wave1_publish.md](plan_wave1_publish.md)

| Id | Status | Change |
|---|---|---|
| `raspberry-pie-publish #21` | Testing | Permanent buff icon keeps cycling diamond and effect while the buff is active: find and fix (rule un |
| `raspberry-pie-publish #22` | Testing | Steady text: Diet Log tagline 'No slipping; does not trigger plates, tripwires or dripleaf'; full ef |
| `raspberry-pie-publish #23` | Testing | Hover taglines for the 19 ladder effects that have none: agent drafts, owner reviews the list before |

#### From [plan_wave1_rebuild.md](plan_wave1_rebuild.md)

| Id | Status | Change |
|---|---|---|
| `raspberry-pie-publish #37` | Testing | Drop confirm panel counts the lowered Adjustment entry and shows its icon, marked as lowered (it sai |
| `raspberry-pie-publish #38` | Testing | Raspberry Pie jar turns Carrot Edition hearts and milestones off by default |

## 8. Raspberry Pie 2.0.0: XP from new foods (2026-11-28)

### 8.1. Intake

| # | Item (owner's words) | Class | Notes |
|---|---|---|---|
| X1 | "xp value added scaled on (saturation, hunger, diversity value, and effect count/length/strength)" | open | which meals pay, scale, how effects count: rulings R1, R2, R4 |
| X2 | "soft exponential increasing xp(raw, not lvs) added for each new food eaten and added to carrot food dict" | open | curve, cap, how it meets X1: R3, R5; premise: Carrot's list is cleared only by command or `resetOnDeath` (pack and Carrot 1.14.0 default: false, `SOLCarrotConfig$Server` bytecode `iconst_0`) |
| X3 | "notes in food dict describing behavior" | open | where in the Food Dictionary: R7 |
| X4 | "in world message like diet bonus message for xp gained from new food, dont state amount" | clear | the diet message line and queue ([MessageQueue.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/client/MessageQueue.java)); color R8 |
| X5 | "collapse multiple messages together when in queue and put to back of queue on queue updates" | clear | a waiting copy is removed and one copy is added at the back |
| X6 | "'You got experience from eating a new food'" | clear | the exact text |

### 8.2. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | X1 which meals | open | **New foods only**: XP is paid only when a food is added to Carrot's eaten list (the Food Dictionary); repeat meals pay nothing | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R2 | X1 scale | open | **Large**: food XP about 4 for bread, 10 for steak, 25 for the best foods (before the growth factor); every weight a config value | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R3 | X2 curve | open | **Gentle exponential, capped, configurable**: factor 1.003^n (n = foods in the Food Dictionary) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R4 | X1 harmful effects | open | **Harmful subtract**: beneficial effects add, harmful ones subtract, the meal floors at 0 XP | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R5 | X1 + X2 combine | open | **Multiply, cap the total at 1000 XP** (replaces the 500 cap from R3): XP = food XP x 1.003^n, at most 1000 | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R6 | X2 pay once | open | **XP follows Carrot's list**: a food re-added after a clear pays again; Raspberry Pie pins Carrot's `resetOnDeath` default to false beside its other Carrot default overrides | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R7 | X3 notes location | open | **Own page after the stats page**: an "Experience" page between the stats page and the eaten foods | 2026-11-28 | AskUserQuestion 2026-11-28 |
| R8 | X4 color | open | **XP green** `#80FF20` (vanilla XP bar lime) | 2026-11-28 | AskUserQuestion 2026-11-28 |
| A1 | food XP formula | - | food XP = 0.5 x hunger + 0.25 x saturation points + 1.0 x diversity value + effect term; effect term = sum over the food's effects of +/-(amplifier + 1) x seconds / 20 x chance (+ beneficial, - harmful, neutral 0); weights are config values | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A2 | n | - | n = size of Carrot's list before the food is added (first food: factor 1) | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A3 | rounding, zero | - | round to whole XP after the cap; 0 XP pays nothing and queues no message | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A4 | delivery | - | `Player.giveExperiencePoints` on the server: no orbs, no pickup sound, Mending does not take it | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A5 | what counts | - | anything Carrot adds to its list pays: eaten food, drinks Carrot records, placed pie and cake bites (`PlacedFoodSol$CarrotBridge`), lunchbox foods | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A6 | switch | - | server config `[newFoodXp] enabled = true`; off: no XP, no message, Experience page hidden (state synced in `S2CState`) | 2026-11-28 | confirmed (owner, 2026-11-29) |
| A7 | merged text | - | merged lines keep the singular text exactly as the owner wrote it (no plural form) | 2026-11-28 | confirmed (owner, 2026-11-29) |

#### Level equivalents (from level 0, vanilla formula)

| XP | Level |
|---|---|
| 323 | 15.2 (level 15 = 315 XP) |
| 500 | 19.1 (level 19 = 493 XP) |
| 1000 | 26.0 (level 26 = 997 XP) |

#### Example values (A1 weights, R5)

Food XP before the factor: Bread 6.1 (hunger 5, saturation 6.0, diversity 2.09), Steak 9.4 (8, 12.8, 2.20),
Golden Apple 15.5 (4, 9.6, 4.57; Regeneration II 5 s, Absorption 120 s), Rotten Flesh 1.8 (4, 0.8, 0.84; Hunger 30 s at
80 %).

| n | factor | Bread | Steak | Golden Apple | Rotten Flesh |
|---|---|---|---|---|---|
| 0 | 1.00 | 6 | 9 | 15 | 2 |
| 100 | 1.35 | 8 | 13 | 21 | 2 |
| 500 | 4.47 | 27 | 42 | 69 | 8 |
| 1000 | 20.0 | 122 | 188 | 309 | 37 |
| 1697 | 161 | 982 | 1000 | 1000 | 297 |

Every one of the pack's 1697 foods at a 6 XP average adds up to about 320k XP (about level 285). The cap is reached by
average foods only near the end of the pack's list; packs with more foods hit it sooner.

### 8.3. Phases

| Phase | Work | TODO row |
|---|---|---|
| P1 | Server: hook Carrot's `FoodList.addFood` when the food is new ([CarrotFoodListMixin.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/mixin/CarrotFoodListMixin.java) already sees that moment); compute A1 x R3, cap R5, pay A4; config section `[newFoodXp]` (enabled, hungerWeight, saturationWeight, diversityWeight, effectWeight, growthRate 1.003, cap 1000); `resetOnDeath` default pinned false in [CarrotConfigDefaultsMixin.java](../development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/mixin/CarrotConfigDefaultsMixin.java) | food-tuning #70 |
| P2 | Message: new `S2CMessage` kind, lang key `solraspberrypie.msg.new_food_xp` = "You got experience from eating a new food", `#80FF20`; queue rule X5 (remove the waiting copy, add one at the back) | food-tuning #71 |
| P3 | Food Dictionary "Experience" page after the stats page (R7, text in section 4), lang keys, hidden when A6 is off; `mod_version` 2.0.0 | food-tuning #72 |
| P4 | Writeup section 12.17 to built, changelog bullet, queue rows CQ-RPI-94 and up / SQ-RPI-09 and up in `rows/RPI.qb` | rows above |

### 8.4. Experience page text (draft, lang keys)

> **Experience**
> The first time you eat a food you gain experience.
> - Filling and saturating foods give more.
> - Foods unlike the rest of your diet give more.
> - Good effects add more, bad effects take some away.
> - Each new food in this book gives a little more than the last.

### 8.5. Tests (planned ids, written as queue rows in P4)

- SQ-RPI-09: first meal of a new food pays the computed XP (bread at n = 0 gives 6); a second meal of it pays 0.
- SQ-RPI-10: growth factor and cap: `/solrp` or Carrot list set to n = 1000 and 1697, steak pays 188 and 1000.
- SQ-RPI-11: harmful effects subtract; a food whose total is 0 or less pays nothing and sends no message.
- SQ-RPI-12: Carrot clear then re-eat pays again (R6); `resetOnDeath` absent from a fresh `solcarrot-server.toml` defaults false.
- SQ-RPI-13: `[newFoodXp] enabled = false` pays nothing.
- CQ-RPI-94: message text, color, no amount; three new foods eaten quickly show one line, moved to the back of the queue.
- CQ-RPI-98: Experience page sits after the stats page and is hidden when the feature is off.

## 9. Open owner decisions (2026-12-01)

Collected from the 26 plans closed by the 2026-12-01 consolidation and from the wave 1 update. Answer an item by recording it as a ruling in section 0 and logging the row. Ids RP-, CM-, CP-, BF-, OJ- are kept from [open_decisions_2026-12-01.md](open_decisions_2026-12-01.md) (closed, merged here); the OJ items belong to [plan_combined_other_jars.md](plan_combined_other_jars.md).

### Raspberry Pie ([plan_combined_rp.md](plan_combined_rp.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| RP-1 | Which mob gives the Harmony effect (applies Emptiness, mobs flee) | `food-tuning #58` | plan_rp_standalone | Shortlist: Allay, Potoo, Mimic Octopus, Bunfungus, Moobloom. Nothing is built until one is picked |
| RP-2 | Diet Log recipe: should it take any edible item standalone (PR-RP-12)? | none (section 10 text, check) | plan_rp_standalone | Open from the publish fixes; needs a row if kept |
| RP-3 | PR-RP-13: resend of the drink id | none (check) | plan_rp_standalone | Open from the publish fixes |
| RP-4 | Hand-made Food Dictionary sort by JEI food family order | `food-tuning #15` | plan_diet_books | Sequencing, low priority: starts only after the JEI food family order work |
| RP-5 | Raspberry Pie diet book screens (single page, scale, buff slots) | `tooling/scratch-1115-follow-ups #24` | plan_post_scratch_1115 | Overlaps plan_diet_books; decide whether one RP UI list replaces both |

### Creative Common ([plan_combined_common.md](plan_combined_common.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| CM-1 | Build the persistent JEI tooltip and color cache (P5) after measuring P4 | `performance-and-server #13`, `#12` | plan_load_tick_perf (R14) | Build, or stop at the cheap fixes if the P4 numbers are enough |
| CM-2 | Perf builds of Common, Compat and Raspberry Pie are held in `jar_archive/perf_hold/` (R12) but pack 1.3.0 step B2 wants `jarstamp.py pending` empty | none | plan_load_tick_perf vs plan_1.3.0 | Release the perf builds with 1.3.1, or keep them held and note them in B2 |
| CM-3 | Loading tips: verdicts on the drafted tips and notes R1 to R7 | `ui/loadingtips #3` | plan_creative_tips | Nothing is written to tip files until the owner reviews; the chat announcer (`ui/loadingtips #2`) waits on the tip files |
| CM-4 | Perf B7, render distance 32: ruling R9 says no code (vanilla default is already 12) | `performance-and-server #27` (not in the open table, check) | plan_batch_faults_perf_1129 | Close as a no-op, or edit the dev options only |

### Creative Compat ([plan_combined_compat.md](plan_combined_compat.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| CP-1 | Ancient corpse loot tables | `corpses #3` | plan_corpses | Placeholder loot ships until the loot overhaul (`loot/tables #1`) rules |
| CP-2 | Portal lighting and Flint and Terrasteel portal crash on AMD | `gameplay/tnt-and-portal #38`, `tooling/scratch-1115-follow-ups #2` | plan_post_scratch_1115 | Pinned on a driver or upstream cause; keep pinned or drop |
| CP-3 | Fleet-Footed view shift and the carry-over (see wave 1 update) | `creative-compat-publish #35` | plan_wave1_update | Check |

### Bug fixes ([plan_combined_bugfixes.md](plan_combined_bugfixes.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| BF1 | SQ-VDF-04: batch fault or product (stale dump or dropped recipe)? | `generators-and-tests #49` | scratch run r1201 | Agent default: diagnose in plan_wave1_update.md F3 |
| BF2 | CQ-PS15B-01 `wthit_snow_3` shot shows stone under the crosshair | owner look | scratch run r1201 | Owner look at the shot |
| BF3 | Timing of the r1118 rerun (R7), now partly replaced by the r1201 reruns | `generators-and-tests #23`, `#24` | plan_rowfix_r1118 | Drop R7 or run it |
| BF4 | Never-run pass (P2.5) of the process overhaul | `tooling/process #5` | plan_process_overhaul | Owner schedules; about 60% of rows never run |
| BF5 | The 91 failed compat recipes for absent mods | `performance-and-server #1` | plan_bugfix_r1118 | Deliberately a later cleanup; owner sets the priority |
| BF6 | Heap spill into the warped forest: needs a client look | `tooling/scratch-1115-follow-ups #16` | plan_post_scratch_1115 | Owner look in game |
| BF7 | SQ-SPF-51 maps to `recipes/engineering #10` (the wooden-buckets row); likely the wrong row | `recipes/engineering #10` | scratch run r1201 | Check the mapping and fix the TODO row cited in the run doc |

### Other jars ([plan_combined_other_jars.md](plan_combined_other_jars.md))

| # | Decision | Row | Raised by | Options and effect |
|---|---|---|---|---|
| OJ1 | Blubber drop count (3 to 6), pizza slice values, powder palette judgment, Sweet Berry Pie question | food rows (check) | plan_food_batch_1119 | Unruled; each needs a number or a yes or no |
| OJ2 | Whale oil cauldron route needs a mechanic that does not exist (helper or Java) | `dairy-fats-and-batter #2` | plan_food_batch_1119 | Build a cauldron-recipe helper or drop the route |
| OJ3 | Pizza textures | `baking/baked-goods #20` | plan_food_batch_1119 | Needs owner art (texture rule) |
| OJ4 | Dessert cookware, five new muffin textures, batter uses (R16), review of other mods' non-food plates | `baking/baked-goods #36`, `#2`, `dishes/ingredients #7`, `placeable-food #1` | plan_unblocked_batch_1121 | Owner art, direction or removal review |
| OJ5 | Adzuki replant on Rich or Fertile Soil: mixin or keep as is; peanut soil and mini cantaloupe sand | `farming/crops #56` | plan_crop_yields_wave2 (Q4) | Pick one |
| OJ6 | Hanging pots place as wall lanterns: remove | `blocks/flower-pots #10` | plan_small_fixes_1116 | Row detail not in the plan; confirm |
| OJ7 | Creative Brewing publish: owner sign-off on the license rows, the unpublished dependency chain, hand-placed donor jars, version-blind mixins, the mod-id clash, pushing the GPL source | `creativebrewing/publish #3` | plan_cb_publish | Check against later runs before asking |
| OJ8 | Per-flavor smoothie sprites | `sweets #10` | plan_smoothies | Needs owner palettes |
| OJ9 | Sugar foods and popcorn variants for the flavor leftovers | `food/seasoning #3` | plan_food_batch_1119 | Ruled in R28 and R31, not built |
| OJ10 | Stale text: plan_hearth_crow_swap says "not installed" though the crow fix is Complete | none | plan_hearth_crow_swap | Confirm and close |
| OJ11 | Gingerbread furnace and smoker recipes, water plants in Botany Pots, gating vanilla fungus | none (check) | plan_owner_rows_1120 | Still open from G-lane text; need rows if kept |

### From the 2026-12-01 scratch run (plan_wave1_update.md section 3b)

Rulings U3 to U12 cover the run's questions. Still unasked: SQ-VDF-04 (BF1), the `wthit_snow_3` shot (BF2).


## 10. History

- 2026-12-01: plan written; rows E1 to E37 added; rulings R1, R2.
- 2026-12-01: merged plan_wave1_update, plan_combined_bugfixes, plan_combined_common, plan_combined_compat, plan_combined_rp, plan_rp_2_0 and open_decisions_2026-12-01 into this plan (owner request, chat 2026-12-01); open rows retargeted here. Earlier history stays in the closed plans.
