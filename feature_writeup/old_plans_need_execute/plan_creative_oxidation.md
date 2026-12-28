<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation: copper machine aging and iron rusting (plan)

**Reopened 2026-12-15:** the first build (P0 to P10) is finished and in testing; section 0 holds the open work, gathered
here from every plan and unplanned row. Open questions: [plan_creative_oxidation_decisions.md](plan_creative_oxidation_decisions.md).
[creative_oxidation.md](../creative_oxidation.md) and tests OXD-01 to OXD-20 describe the first build.

Written 2026-11-25 from the owner's notes on [create_oxidized.md](create_oxidized.md) (the integration report of
Create: Oxidized `createoxidized` 1.0.0 for 1.20.1, MIT). Nothing built. The mod is ported as **Creative Oxidation**
(`creativeoxidation`), a member of the Creative Engineering bundle, and every oxidizing and rusting recipe and
mechanic moves into it. The old `create_oxidized` 0.1.1 jar is dropped. Test prefix `OXD-` (owner doc
create_oxidized.md until the member's writeup exists; the tests move there when it is built).

## 0. Open work

Row text and status live in `todo.csv`: `python3 tools/todo.py find --plan old_plans_need_execute/plan_creative_oxidation.md --open`.
One code session at a time; each phase ends as section 4 says.

| Phase | Rows | Rulings | Needs |
|---|---|---|---|
| O1 Fixes | `mod-integration #204`, `mod-integration #205`, `mod-integration #207` | R50, R58 to R60 | nothing |
| O2 Config, items, license | `mod-integration #216`, `mod-integration #203`, `mod-integration #170` | R49, R51, R67 | after O1 (coin removal) |
| O3 Display | `wthit #19`, `tooltips #28`, `ui/tooltips #14` (built with `potions/effects #21`) | R57, R70, R71 | nothing |
| O4 JEI (pinned, R74) | `jei-ordering #12` | R56 | after O1; reverses R16, R17 and replaces what `jei-ordering #9` tests |
| O5 More copper | `potions/effects #21` | R61, R65, R66, R68 to R71 | nothing |
| O6 Iron and rust | `mod-integration #62`, `mod-integration #106`, `generators-and-tests #79` | R55, R62 to R64 | nothing |
| O7 Investigations | `mod-integration #171`, `mod-integration #188` | R9, R46 | reports only |
| O8 Owner rulings 2026-12-16 | `mod-integration #218` to `#226`, `#227`, `#228`, `interface #42`; `shields #7`, `interface #31`, `blocks/new #16`, `jei-ordering #12`, `mod-integration #206` unpinned (R76 to R87) | R76 to R87 | the owner's look after the re-renders (R81, R82) |
| Pinned (until 2026-12-16) | `shields #7`, `interface #31`, `blocks/new #16`, `jei-ordering #12`, `mod-integration #206` (R72 to R75); `mod-integration #96` (redstone acid deoxidizes; [plan_flesh_2.md](../plan_flesh_2.md)); boilers and train boilers merge (R53) | | owner unpins |
| Testing | `mod-integration #28`, `mod-integration #31`, `mod-integration #32`, `mod-integration #33`, `mod-integration #34`, `mod-integration #35`, `mod-integration #105`, `mod-integration #140`, `mod-integration #147`, `mod-integration #152`, `mod-integration #153`, `mod-integration #156`, `mod-integration #157`, `mod-integration #158`, `mod-integration #159`, `mod-integration #160`, `metal-and-materials #2`, `jei-ordering #9`, `generators-and-tests #66`, `performance-and-server #24` | R55 | owner's looks in a new Oxidized Test world, after O1 and O2 |

O2 replaces what `mod-integration #156` tests, and O1 removes what `mod-integration #157`, `mod-integration #160` test for coins: skip those checks.

### State after the build (2026-12-16)

O1 to O3 and O5 are built, installed and tested; O4 is pinned. Verdicts:
[scratch_run_2026-12-16.md](../testing/scratch_run_2026-12-16.md); looks for the owner: [user_checks.md](../testing/user_checks.md).
Pick block needed a second fix: `ForgeHooks.onPickBlock` is never called on Forge 1.19.2, so the mixin sits in `Minecraft.pickBlock`
(`mod-integration #203`). SQ-OXD-15 needs a server and a client at once and did not run.

### Build notes (2026-12-16, code read, nothing run)

`OXM` = the `creativeoxidation` member of Creative Engineering; EC = Everything Copper.

| Row | Finding and approach |
|---|---|
| `mod-integration #205` | Create 6 draws the fluid valve with a cutout layer and Create 0.5.1 draws it solid, which hides the window. Add `"render_type": "minecraft:cutout_mipped"` to the four models in `kubejs/assets/create/models/block/fluid_valve/`; check `hose_pulley/block.json` too |
| `mod-integration #204` | the `--val-shift -0.15` sprites (R60); drain, spout and steam engine are not in the render, same shift; split their `sources.csv` rows |
| `mod-integration #206` (pinned) | `SlidingDoorBlock.getShape` gives the small folded shape when `open` or not `visible`; the test world places closed doors with `visible=false` and lone halves. By code a hand-placed closed door is normal |
| `mod-integration #207` | coins leave `OxidationTargets`, the block tag, `oxidizable_textures.txt`, the aged PNGs, `aging.js` and the tests; clean coin art stays |
| `mod-integration #216` | `OxidationConfig`, `OxidationRules.dropKeepsStage`, `aging.js`, `OxidationJEI`, `OxidationCreativeTab`, both config copies. JEI probably gets the aged items from the creative tab |
| `mod-integration #203` | set the stage on the result of Forge's pick-block call; Create blocks override `getCloneItemStack` |
| `mod-integration #170` | only the aged coin art is altered Create Deco art, gone with `#207`. The row's "door rows 410 to 412" are stale line numbers: do not delete by number. Add Create Deco 2.1.3 to the license list in the release skill |
| `wthit #19` | the stage line exists (`OXM/compat/wthit/OxidationWthit.java`); only the icon is missing. Priority below 1000, before Creative Compat's `WthitBlockModelIcon` |
| `tooltips #28` | one client handler; no line on fully oxidized or rusted items |
| `potions/effects #21` | EC already waxes all 10 pieces and waxed gear stops aging. Missing: `CopperPoisoningHandler.isOxidized` ignores wax, and the roll on hits |
| `mod-integration #62` | left: the trapdoor washing recipe (`misc_metal_crafts.js:62`) and hand-crafts from weathered and rusted door and trapdoor |
| `mod-integration #106` | the four Quark ids are still in `item_dict.js` and not on the removed list |
| `generators-and-tests #79` | Immersive Weathering uses one block id per stage, so the generator needs the 11 id chains of `aging.js`. 38 - 1 + 11 = 48 lines; `oxd20_check.py` hardcodes 38 |
| `mod-integration #171`, `#188` | `DecompiledMods/create-1.21.1-6.0.10` beside `create-1.19.2-0.5.1.i`; `DecompiledMods/create-waxed-up-1.21.1-neoforge-1.0.0.jar` |
| `blocks/new #16` (pinned) | no copper cauldron exists in the pack; EC ships only unused clean art, All Rights Reserved |
| `interface #31` (pinned) | the spice icon has no position setting, so per-item corners are new work |

Batch rows to reuse (newest files `tools/scratch_query/batches/r1212L/OXD.qb`, `r1211/oxd_new.qb`, `r1210/oxd_client.qb`):
`SQ-OXD-06` and `-12` (rewrite for R51, R67), `-14` (add the trapdoor), `-20` (line count); `CQ-OXD-49` (`#204`, `#205`),
`-27` (door), `-05` (WTHIT icon). Retire `CQ-OXD-36` and the coin part of `-44`.

## 1. Intake

| # | Item (owner's words) | Class | Note |
|---|---|---|---|
| I1 | "break down the blocks covered and the ones not existing in this version with oxidized versions" | clear | section 2 |
| I2 | "limit the extra block states" | clear | upstream B1; P2 |
| I3 | "add the random ticks where needed" | clear | upstream B2; P2 |
| I4 | "plan live checks" | clear | section 5; rows go to `rows/OXD.qb` in the build session |
| I5 | "move copper spout recipes (drop old jar) to creative engineering" | premise | checked: old jar holds 30 `create:filling` recipes, 250 mB water, one stage each, for copper block, cut copper block/slab/stairs, Create shingles and tiles block/slab/stairs; nothing in the pack references the jar (create_oxidized.md section 2) |
| I6 | "add oxidizing recipes for all of the new blocks with states there too" | open -> R2 | routes asked |
| I7 | "extend jei waxing scraping and lightning" | premise | checked: the tabs read `/dumpworldjei` `tool_pairs` (`WorldJeiToolPairs.java`, creativeDevtools) and IW data (`tools/jei_world/tab_tools.py`, `tab_weathering.py`); rows accept NBT stacks (`jar_interaction/manual.json:15`) |
| I8 | "as well as soap mechanics" | premise | checked: Supplementaries soap takes off wax and all oxidation of vanilla copper (`WorldJeiToolPairs.java:225-255`, Soap Washing tab note); staged Create blocks are not touched today |
| I9 | "for now broken copper items retain their oxidation but this can be config toggled for the new oxidized blocks" | clear | upstream has the toggle (`clutterReducer3000`); renamed, default keeps the stage |
| I10 | (answer to Home) "submod within creative engineering, fold all oxidizing recipes and mechanics in here" | clear | includes the Create Copper Splashing port now in `kubejs/server_scripts/other/feature_ports.js:33-50` |
| I11 | (answer to Home) "add iron rusting recipes to mirror copper washing/spouting" | premise | checked: IW rust chain in the pack: base -> exposed -> weathered -> rusted, 11 shapes (section 4 P7d); no rusting recipe exists today |

## 2. Block breakdown

Note 2026-11-25: the 45-target count in this plan (32 plus 13 Design n' Decor) became 34 blocks (32 plus 2): see the P6-P7 phase note in section 6.

Upstream targets 72 block ids. In this pack: 32 present and covered, 40 absent; Design n' Decor adds 13 (R4).

### 2.1 Covered: present, with upstream oxidized art (32)

| Mod | Blocks |
|---|---|
| Create (18) | copper_casing, fluid_pipe, encased_fluid_pipe, glass_fluid_pipe, mechanical_pump, smart_fluid_pipe, fluid_valve, copper_valve_handle, fluid_tank, hose_pulley, item_drain, spout, portable_fluid_interface, steam_engine, copper_ladder, copper_bars, copper_scaffolding, copper_door |
| Create Deco 1.3.3 (14) | blue/green/red/yellow_copper_lamp, copper_bars, copper_bars_overlay, copper_catwalk, copper_catwalk_stairs, copper_coinstack, copper_hull, copper_mesh_fence, copper_sheet_metal, copper_support, locked_copper_door |

### 2.2 Added by ruling R4: Design n' Decor (13, art copied from upstream's `compat/dndecor` set)

copper_boiler, copper_boiler_large, copper_boiler_structure, copper_bolt, copper_catwalk, copper_floodlight,
copper_floor, copper_gas_tank, copper_lamp, copper_large_chain, copper_light, copper_railing, copper_screw. The
upstream dndecor art covers boilers, bolts, catwalk, frontlight, lamp, sheet metal and large chain; each Design n'
Decor block is mapped in P6, and a block with no matching sprite is left out and listed (no new art, texture rule).

### 2.3 Not in this pack (40, dropped from the port)

| Mod | Ids | Why |
|---|---|---|
| Create | copper_table_cloth | Create 6 block |
| Create Deco | copper_catwalk_railing, copper_support_wedge, copper_window, copper_window_pane | not in 1.3.3 |
| Create Diesel Generators (20) | chemical_turret, diesel_engine, distillation_tank, pumpjack_hole, 16 concrete-encased pipes | mod not installed |
| Create Connected | fluid_vessel | mod not installed |
| Dreams and Desires Decor (10) | dndecor:* | 1.20 mod; its 1.19.2 forerunner is Design n' Decor (2.2) |
| Dreams and Desires (4) | fluid_gauge, fluid_hatch, hydraulic_press, spud_sentry | 1.20 namespace; the pack's `create_dd` 1.2c has no copper machines |

### 2.4 Copper blocks in the pack with no oxidized art (not covered)

Listed so nothing is assumed covered. No art means no oxidation (texture rule: never drawn or generated).

| Mod | Blocks |
|---|---|
| Create | copper_backtank (placeable); shingles and tiles already have vanilla-style stages |
| Create Deco | copper_door, copper_trapdoor, copper_sheet_slab, copper_sheet_slab_vert, copper_sheet_stairs, copper_coinstack_block |
| Create Crystal Clear | copper_glass_casing, copper_clear_glass_casing |
| Create: Things and Misc | copper_casing_trapdoor |
| Steam 'n' Rails | 40 copper-wrapped locometal and smokestack blocks |
| Bells and Whistles | copper_bogie_steps, copper_door_step, copper_grab_rails, copper_pilot |
| Dramatic Doors | short/tall copper casing, cd and locked copper doors (everythingcopper's doors already have stages) |
| Others | create_compressed copper_sheet_block, sootychimneys copper chimneys, securitycraft, immersiveposts, metalfences, Lightman's Currency |

## 3. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | Home of the port | open | Submod (bundle member) of Creative Engineering; all oxidizing and rusting recipes and mechanics live in it; iron rusting recipes added to mirror copper | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R2 | Routes for the staged blocks (I6) | open | Spout (250 mB water) and fan splashing, one stage each; waxed items never age | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R3 | Item names | open | Name computed from the stage tag on display; no stored custom name | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R4 | Design n' Decor copper blocks | open | In the first build (art copied from upstream's dndecor set to Design n' Decor paths) | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R5 | Member mod id | open | `creativeoxidation` ("Creative Oxidation") | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R6 | Steel wool on staged blocks | open | Scrapes like an axe (wax off, then one stage back) | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R7 | Old `create_oxidized` jar (report D1, D2) | clear | Dropped; its 30 spout recipes rebuilt in the member | 2026-11-25 | chat 2026-11-25 |
| R8 | Broken staged blocks (report D4) | clear | Keep their stage by default; config toggle drops them plain | 2026-11-25 | chat 2026-11-25 |
| R9 | Soap (report D5) | clear | Soap takes off wax and all oxidation, as on vanilla copper | 2026-11-25 | chat 2026-11-25 |
| R10 | Unaffected input matching | clear | confirmed by owner 2026-11-25: a member ingredient type `creativeoxidation:staged` {item, stage, waxed}; "unaffected" matches only items with no stage tag, so a plain-item recipe never accepts a staged item | 2026-11-25 | agent |
| R11 | State limiting method | clear | confirmed by owner 2026-11-25: properties only on the exact target ids, read from Registrate's block builder name (P2) | 2026-11-25 | agent |
| R12 | Config option name | clear | confirmed by owner 2026-11-25: `keepStageOnBreak` (true) in `creativeoxidation-common.toml`, replacing `clutterReducer3000` (report D7) | 2026-11-25 | agent |
| R13 | Staged variants in JEI's item list | conflict | Owner 2026-11-25 overrides the agent default (hidden): every added variant is viewable in JEI, see R16 | 2026-11-25 | chat 2026-11-25 |
| R14 | WTHIT stage line (report D8) | clear | Owner: WTHIT shows the oxidation stage and wax state of a looked-at staged block (a line in Creative Common's WTHIT plugin; wired in the tooltip phase) | 2026-11-25 | chat 2026-11-25 |
| R15 | "waxed and oxidized components can be used in crafting recipes just the same" | premise | Staged and waxed items count as the plain item in every crafting and machine recipe that uses it. Checked: plain item ingredients ignore NBT, so this holds by default; the only exceptions are strict-NBT ingredients (`forge:nbt`) and the member's own aging recipes (R10), which match the stage on purpose | 2026-11-25 | chat 2026-11-25 |
| R16 | "all oxidized added should be viewable in jei" | premise | All 7 variants per block (exposed, weathered, oxidized, and waxed of each stage plus waxed unaffected) are listed in JEI. Checked: JEI merges stacks that differ only in NBT unless a subtype interpreter is registered (jei_ordering.md:235); the member registers one on the stage and wax tags for the 45 items | 2026-11-25 | chat 2026-11-25 |
| R17 | "jei families: unoxidized unwaxed items sit where that block logically sits, and all oxidized states sit in another family" | premise | The plain item stays at its place in the JEI order tree; every staged or waxed variant goes to a separate family (name "Oxidized Copper", ordered by block, then stage, then waxed). Checked: the order tree places by item id and NBT variants follow their item (jei_ordering.md:235, 411), so the tree definition needs an NBT-aware entry (item id + stage predicate) | 2026-11-25 | chat 2026-11-25 |
| R18 | "drop the unmatched oxidized textures" (after the comparison sheets `dndecor_oxidation_compare*.png`) | clear | R4 narrowed: Design n' Decor gets oxidation only on Copper Light and Large Copper Chain, the two blocks whose upstream dndecor art matches the layout; the other 11 (boilers, boiler structure, bolt, screw, catwalk, railing, floodlight, floor, gas tank, lamp) stay plain. Nothing unmatched was shipped, so no file changes | 2026-11-25 | chat 2026-11-25 |
| R19 | "no copper coins age, item or block" (answer on the coin item not tinting in CQ-OXD-44) | clear | Create Deco's copper coin stack leaves the targets (33 blocks, 31 items); its staged recipes and art go; CQ-OXD-36 retired, row numbers kept | 2026-12-09 | AskUserQuestion 2026-12-09 |
| R20 | "port newer create copper tank textures to untouched copper tank in pack"; "port newer clean fluid interface" | clear | Create 6.0.10's clean fluid tank and portable fluid interface art replaces the pack's unaged Create 0.5.1 art (copy, sources.csv rows) | 2026-12-09 | chat 2026-12-09 |
| R21 | "use new create clean floor (34) waterlogged scaffold (40), copper door(41), copper lamp (43), and block (39)" | clear | Newest upstream clean art (createdeco 2.1.3, Design n' Decor 2.2b) on the unaged catwalk, copper support, locked copper door, sheet metal and copper light; the owner's names read as the CQ-OXD row ids they cite | 2026-12-09 | chat 2026-12-09 |
| R22 | "ensure the oxidized lamps give less light like a copper bulb" | open | All copper lamps (4 createdeco cage lamps, Design n' Decor copper light): clean light x 15, 12, 8, 4 over 15 by stage; waxed keeps its stage's level | 2026-12-09 | AskUserQuestion 2026-12-09 |
| R23 | "create a world preset option called oxidized test" | open | In Creative Devtools (dev only); one line per target block, sets plain, exposed, weathered, oxidized, then the 3 waxed stages, each set every facing and property state | 2026-12-09 | AskUserQuestion 2026-12-09 |
| R24 | "add a config option to preserve oxidation state w/o silk touch, and to preserve oxidation state at all when broken (oxidation becomes purely visual component of block, not obtainable in item form)" | premise | No silk touch check existed (keepStageOnBreak kept the stage on any break). One option `breakDrops` ALWAYS / SILK_TOUCH / NEVER replaces keepStageOnBreak (R8, R12), default ALWAYS; NEVER also stops item spout and fan aging and hides staged items from the creative tab and JEI (R16 then applies only to ALWAYS and SILK_TOUCH) | 2026-12-09 | AskUserQuestion 2026-12-09 |
| R25 | "for every copper block that is oxidizable with create oxidation, use the create 6 copper texture and target the create 6 copper shape" | clear | Answers D1 and D2, widens R20 and R21: every target takes the Create 6 era clean art and model (Create 6.0.10; Create Deco 2.1.3; Design n' Decor 2.2b), and the aged stages come from upstream Create: Oxidized 1.0.0's full sprite set, which follows those layouts (the member had copied only the 62 per stage that fit Create 0.5.1). Renders: [oxidation_compare/](../renders/oxidation_compare/), gaps only on non-copper parts (gaps.csv) | 2026-12-09 | chat 2026-12-09 |
| R26 | "target all of other as well" (D3) | clear | The non-target Create copper blocks with Create 6 art move too: copper backtank, steam whistle, and Create's copper shingles and tiles at every stage (with their waxed, slab and stair copies). With R25 every Creative Oxidation sprite is an exact upstream copy (Create 6.0.10, Create Deco 2.1.3, Design n' Decor 2.2b, Create: Oxidized 1.0.0), renamed only where the pack's ids differ; the 6 tool-built sprites (fluid valve, engine, pump, drain side, pipes, pipes connected) are dropped with their sources.csv rows | 2026-12-09 | chat 2026-12-09 |
| R27 | "d4: add back as oxidation targets with create 6 textures and shapes" | conflict | Reverses R18's cut: Design n' Decor copper boiler, bolt, catwalk and floodlight become targets with the Design n' Decor 2.2b art and shape and upstream's aged art (`mod-integration #147`) | 2026-12-09 | chat 2026-12-09 |
| R28 | "deco copper coins should be implemented as decorative copper coins, and also be an oxidation target" | conflict | Reverses R19: Create Deco's Decorative Copper Coin and Coinstack (already named so, namechanges.js) are targets again, coinstack with upstream's aged art; the loose coin has no upstream aged art, its look waits on the preview (D5, `mod-integration #157`) | 2026-12-09 | chat 2026-12-09 |
| R29 | "update all of adjacent.png minus copper item, nugget, sheet, and crushed for now" | clear | Create 6.0.10 art for the cam linkage, drain top, Create copper door item, worn copper diving armor and creative fluid tank; "copper item" read as the copper ingot (agent reading) (`mod-integration #158`) | 2026-12-09 | chat 2026-12-09 |
| R30 | "use -0.08 on the copper coins" (D5) | clear | Loose coin: Create Deco 2.1.3 coin through `palette_swap.py --copper`, palette per stage upstream's aged coinstack item; then every aged coin and pile item has its outline colors darkened with `palette_swap.py` (its own outline colors as a `colors:` swatch, `--val-shift -0.08`, every other color kept); the pile is no longer an exact upstream copy (`mod-integration #157`) | 2026-12-10 | chat 2026-12-10 |
| R31 | "use the create 6 ingot, nugget, and crushed copper" | conflict | Narrows R29's exclusion: Create 6.0.10 art for the copper ingot (now Create 0.5.1's art through the Create Tweaks Compats resource pack), Create's copper nugget and crushed raw copper; the sheet stays (`mod-integration #159`) | 2026-12-10 | chat 2026-12-10 |
| R32 | "only use creates nugget w/ create 6 texture as the only copper nugget" | clear | Create's copper nugget is the pack's only copper nugget; Immersive Engineering's and Everything Copper's are unified away (`metal-and-materials #2`) | 2026-12-10 | AskUserQuestion 2026-12-10 |
| R33 | breakDrops default (R24) | agent default | ALWAYS: the stage stays on any break (as keepStageOnBreak true did) (`mod-integration #156`); owner may overrule | 2026-12-11 | agent, unattended run |
| R34 | Aged lamp light rounding (R22) | agent default | Clean light x 15/12/8/4 over 15 rounded to the nearest level (`mod-integration #153`); owner may overrule | 2026-12-11 | agent, unattended run |
| R35 | Creative Oxidation tab under breakDrops NEVER | agent default | The tab stays registered and shows nothing (no staged items to list) rather than being removed (`mod-integration #156`); owner may overrule | 2026-12-11 | agent, unattended run |
| R36 | `aging.js` when the member class is missing | agent default | Falls back to ALWAYS (staged spout and fan recipes on), as in the headless harness (`mod-integration #156`) | 2026-12-11 | agent, unattended run |
| R37 | Where the Create 6 copper ingot override goes (R31) | agent default | KubeJS assets sit below every enabled resource pack zip (KubeJS 1902 inserts them under the first file pack), so `kubejs/assets/minecraft/textures/item/copper_ingot.png` alone loses to Create Tweaks Compats (enabled in options.txt, only flagged incompatible). The zip's `copper_ingot.png` is removed (rest kept; original and edited zips in `configs_edited/resourcepacks/`) and the Create 6 ingot is a KubeJS asset (`mod-integration #159`) | 2026-12-11 | agent, unattended run |
| R38 | One copper nugget (R32): how | agent default | item_dict `nugget_copper` -> `create:copper_nugget`, IE's nugget as `nugget_copper_ie` in the removed list (JEI hidden, tags stripped); every recipe input and output of IE's and Everything Copper's nugget swapped to Create's; IE's two nugget <-> ingot crafting recipes removed, Create's kept; the two Terrain quest tasks moved to Create's nugget. Physics tags regenerated from the old dump: Create's nugget reads as `sink/burn` (copper by name) until the next dump gives it `#forge:nuggets` (fireproof) (`metal-and-materials #2`) | 2026-12-11 | agent, unattended run |
| R39 | The loose coin as a target (R28): how | agent default | Item-only target (`OxidationTargets.ITEM_TARGETS`): carries a stage on the item (staged spout and fan recipes, the staged sprite `createdeco:item/copper_coin`, the creative tab and JEI subtypes) but has no block, so it never ages, waxes or scrapes in the world and stays out of the in-world JEI tool rows (`OxidationJeiData`) (`mod-integration #157`); owner may overrule | 2026-12-11 | agent, unattended run |
| R40 | Clean coin and coinstack art (R25) | agent default | Built first as the `mod-integration #147` coin subset: the unaffected coin, coinstack item and coinstack block sprites are exact Create Deco 2.1.3 copies as KubeJS assets (`kubejs/assets/createdeco/textures/`, above the Create Deco 1.3.3 jar, as R37's ingot), so clean and aged share the 2.x layout; the layers model is the same in both versions, so no model override. Create Deco 2.1.3's jar license field reads All Rights Reserved (the coin source the owner picked in R25 and R30) | 2026-12-11 | agent, unattended run |
| R41 | Where the Create 6 clean art and models go (R25, R26) | agent default | Exact Create 6.0.10 copies as KubeJS assets (`kubejs/assets/create/textures/`, `models/`), as R37 and R40: a texture where its pixels differ from 0.5.1, a model where it differs and 0.5.1 has the same path (0.5.1's blockstates stay; a Create 6 model with a parent or texture 0.5.1 lacks brings that file too). Only copper textures and new ones: a shared non-copper texture stays 0.5.1. Create 6.0.10's LICENSE.md puts its assets under All Rights Reserved (code MIT); copied as the source R25 and R26 name. Built family by family (`mod-integration #147`); owner may overrule | 2026-12-11 | agent, unattended run |
| R42 | Fluid machine family under R41: renames, extras, Create 6-only model keys | agent default | Create 6.0.10's `hose_pulley/hose_coil` model is copied under 0.5.1's partial name `hose_pulley/rope_coil` (R26 allows renaming); upstream's aged `valve_open` and `valve_closed` join the staged set with `smart_pipe_3`, `hose`, `hose_pulley`, `spout_nozzle` (R25: the full upstream set); the pump cog model's `neoforge_data` (calculate_normals) is copied as is and ignored by Forge 1.19.2; 0.5.1's unused `fluid_pipe/window_alt` and the non-copper axis textures stay 0.5.1; the member's staged partial models (valve pointer, fluid interface, boiler gauge and dial) take upstream's Create 6 texture keys again, except the powered interface middle, which keeps key `0` as Create 6.0.10's model has it (upstream's `2` would cover the chute); whether the hose, spout and pump cog partials show aged art is checked in CQ-OXD-49 (`mod-integration #147`); owner may overrule | 2026-12-11 | agent, unattended run |
| R43 | Create Deco family under R41: which 2.1.3 models | agent default | Every Create Deco 1.3.3 copper texture whose pixels differ takes its Create Deco 2.1.3 copy as a KubeJS asset (`kubejs/assets/createdeco/textures/`: cage lamp, catwalk set with template, chain link, copper door, trapdoor and locked door with both door items, hull, bars and overlay, sheet metal and connected; 20); 1.3.3's blockstates and models stay (2.1.3 restructured the catwalk, dropped the left/right door and sheet slab/stair models, and its shared parents `cage_lamp`, `catwalk_top`, `support`, `train_hull` differ only in culling and 0.01 insets for every metal), except `copper_sheet_metal`: 1.3.3's single-variant blockstate still names it, so 2.1.3's cube_column model comes with its new `copper_sheet_metal_top` (clean and upstream's three aged copies; manifest 70 sprites); sheet metal sides keep 1.3.3's vertical connected texture. 2.1.3's support wedge and window sprites are not copied (no 1.3.3 block or model uses them). The other aged Create Deco sprites were already exact upstream copies (`mod-integration #147`); owner may overrule | 2026-12-11 | agent, unattended run |
| R44 | Design n' Decor family under R27: 0.4 blocks with 2.2b art and models | agent default | The pack keeps Design n' Decor 0.4 (blocks, states, hitboxes, code); Design n' Decor 2.2b's clean art (8 textures, jar license field MIT & ARR) and models are KubeJS assets (`kubejs/assets/design_decor/`) written at 0.4's model paths, upstream's aged dndecor set staged under `compat/design_decor` (manifest 78): **boiler** `copper_boiler` -> 2.2b normal boiler (same 32 px round shape), 0.4's blockstate replaced because 0.4's model stands along facing up and 2.2b's along z (facing up/down -> axis y, north/south -> z, east/west -> x); **large boiler** `copper_boiler_large` (with `copper_boiler_structure`) stays 0.4 and not a target: its 64 px multiblock has no 2.2b counterpart (2.2b's large boiler is 48 px, one block with no structure) and upstream's aged `copper_large` follows the 2.2b sheet; **bolt** `copper_bolt` -> 2.2b dot bolt (0.4's ring face is closest; same 10x3x10 shape), rotated false/true -> 2.2b rotation 0/45; **catwalk** `copper_catwalk` -> 2.2b layer 8 (top, 0.4 turned_on false) and layer 1 (bottom, turned_on true), 1 px taller than 0.4's (hitbox stays 0.4's); 0.4's connected-texture code shifts only `design_decor:block/copper_catwalk`, so 2.2b's top and its connected sheet (same omni layout) sit at 0.4's two paths and the bottom, inner and side sprites stay unconnected (frames show between tiled catwalks from below); **floodlight** `copper_floodlight` -> 2.2b frontlight (same 10x10x8 box), off and on models, item with 2.2b's hood; 2.2b's grate, top, no-base and rotated variants have no 0.4 state. Copper screw, railing, floor, gas tank, lamp and the boiler structure stay plain (R18) (`mod-integration #147`); owner may overrule | 2026-12-11 | agent, unattended run |
| R45 | Oxidized Test layout (R23) | agent default | Detected by its flat layers (bedrock 1, stone 3, smooth stone 1), built once on the first start (saved marker), switch `[features] oxidizedTest`; lines along +X in `ORDERED_BLOCK_IDS` order (read by reflection, registered only with `creativeoxidation` loaded), a sign at each line start and over each set; seven sets as R23 lists them (no waxed plain set); 16 states a row, one air block between states, 4 between sets, 3 between lines; placed with flags 18 (no neighbor or shape updates; a tank or pipe block entity may still settle its own state); random ticks 0, no mobs, fire tick, weather or daylight cycle, noon; report `kubejs/exported/oxidized_test_report.json` (`generators-and-tests #66`); owner may overrule | 2026-12-11 | agent, unattended run |
| R46 (answers the license flags of R25, R30, R40) | Create 6 is a donor jar; Create Deco coin art dropped | Create 6.0.10 (assets All Rights Reserved) is a donor jar: a source the art and models are read from, never shipped or bundled as a jar; each copied sprite keeps its row. The altered Create Deco 2.1.3 textures (coin and coinstack sprites, the palettes and the door rows of R40) are dropped from the pack (owner, 2026-12-13, "donor jar reading is correct"; `mod-integration #170`) |
| R47 (answers the Design n' Decor part of the license flags) | Design n' Decor uses | Design n' Decor 0.4 (the pack's jar) is used for exactly these things, nothing else: (1) six copper blocks are oxidation targets: copper light and large chain (R18; aged stages from Create: Oxidized 1.0.0, MIT) and copper boiler, bolt, catwalk, floodlight (R27, R44); (2) the clean art of those four (boiler, bolt, catwalk top and connected sheet, catwalk bottom, inner and side, floodlight front) is copied from Design n' Decor 2.2b (jar license field MIT and ARR) into `kubejs/assets/design_decor/textures/block/`, with the 2.2b models beside it at 0.4's model paths (6 textures, about 20 models: boiler, bolt, catwalk, floodlight); (3) the copper light's clean light levels follow R22 and R34. The other Design n' Decor copper blocks, including the large boiler, stay plain and get no art from it (4) Design n' Decor 2.2b is a donor jar like Create 6 (R46): a source copied from, never shipped as a jar; the pack's own Design n' Decor 0.4 jar is unaffected; each copied file keeps its sources.csv row and its license (MIT or ARR) is checked per file (`mod-integration #172`) (owner, 2026-12-13, "define the design and decor uses", "yes" to donor; the agent wrote uses 1 to 3 from the built state, owner to correct) |
| R48 (D7) | Design n' Decor 2.2b art is ARR: keep it? | clear | Kept: the 2.2b art and models in `kubejs/assets/design_decor/` stay as built (repository LICENSE: code MIT, art ARR); their sources.csv row stays at status confirm and the art is on the release skill's license checklist, as the Create 6 art (`mod-integration #172`) | 2026-12-13 | orchestrator relay 2026-12-13 |
| R49 | License cleanup scope (`mod-integration #170`; narrows R46) | clear | Only altered Create Deco art is dropped. Exact Create Deco 2.1.3 copies stay and go on the release license checklist | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R50 | "meant drop oxidized versions" (coins; reverses R28, moots R39) | clear | Decorative Copper Coin and Coinstack lose their oxidized versions and never age (`mod-integration #207`) | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R51 | "breaking always drops oxidized stage (configurable, default on), silk touch drops waxed as well"; "unified settings ... should override existing" (replaces R24, R33, R35) | clear | One config section replaces `breakDrops`: break without Silk Touch and Silk Touch behavior each defined, spouting, JEI and creative tab each separate. Pack defaults: breaking keeps the stage, Silk Touch keeps stage and wax, spouting on, JEI as jei-ordering #12 (all listed except waxed), creative tab hidden | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R52 | R34 aged lamp light rounding | clear | Nearest level kept | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R53 | R44 large copper boiler | clear | Stays plain for now; boilers and train boilers are a pinned merge item | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R54 | "check license, implement those blocks if ok"; "drop aging on those blocks, unless oxidized textures come from a different jar" (R47) | clear | The six Design n' Decor targets keep aging: their aged sprites are exact Create: Oxidized 1.0.0 (MIT) copies, not Design n' Decor art (sources.csv) | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R55 | R45 Oxidized Test layout | clear | Kept, apart from the waterlogged states (scratchpad 2026-12-14); iron rusting lines are added to the world | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R56 | "all copper building grouped in jei" (reverses R16, R17) | clear | Every oxidized block has washing or acid etching recipes; all are listed in JEI except waxed, in a new oxidized group with families in clean-copper order | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R57 | Oxidation tooltip | clear | "Rusts" on iron, "Oxidizes" on copper, no line on waxed | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R58 | "new fluid valve gauge isnt rendering" | clear | The fluid valve window | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R59 | Copper door hitbox | clear | Seen on newly placed doors in the Oxidized Test world | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R60 | Green pipe interiors | clear | The pipe-mouth interior color of the aged sprites is darkened with `palette_swap.py --val-shift -0.15`, every other color kept ([render](../renders/oxidation_compare/pipe_interior.png)) | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R61 | Copper shield | clear | It oxidizes and can be waxed | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R62 | Iron door on a fan lane | clear | Oxidation owns it: no pack splashing recipe; Immersive Weathering exposed iron stages hand-craft into the Dustrial Decor rusty block; no cut or plate iron hand-craft; rusty ingot, nugget and sheet metal to the removed list | 2026-12-05 | owner, [plan_1.3.1.md](../plan_1.3.1.md) |
| R63 | Duplicate rusty sets | clear | Quark rusty iron plate (block, slab, stairs, vertical slab) dropped; Immersive Weathering rusted stages keep their name | 2026-12-05 | owner, plan_1.3.1.md |
| R64 | Rusty names | clear | Dustrial Decor rusty blocks and the Dramatic Doors rusty doors built from them read Old <base name>; ids unchanged; wording confirmed 2026-12-10 | 2026-12-05 | owner, plan_1.3.1.md |
| R65 | D8 wax on copper gear; "attacks with oxidized tools can inflict copper poisoning, relative to state" | clear | Waxed gear stops oxidizing and never poisons. Hits with unwaxed tools give Poison I: exposed 10% for 2 s, weathered 20% for 3 s, oxidized 30% for 4 s; clean none | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R66 | Passive roll from worn or carried gear | clear | Unchanged: fully oxidized pieces only (`potions/effects #11`) | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R67 | D9 spouting setting | clear | One setting switches both spout and fan aging | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R68 | Copper shield art | clear | `palette_swap.py --copper` on the current copper shield with each Create: Oxidized stage palette; renders shown before anything ships | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R69 | "mild, waxed treats like normal cauldron" | clear | Copper cauldron: clean and exposed hold 3 levels, weathered 2, oxidized 1; weathered loses a level about every 5 minutes, oxidized every 2; waxed behaves as a normal cauldron | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R70 | Waxed icon | clear | Small honeycomb icon on the item in every slot, position configurable per item like the spice icon; downscaled from the vanilla honeycomb with `scale_tex.py` | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R71 | "short warning, while held/ while worn/attacks can inflict language tooltips" | clear | Short copper poisoning warning worded by how it applies: while held, while worn, or attacks can inflict; nothing on waxed or clean gear; config can turn it off | 2026-12-15 | AskUserQuestion 2026-12-15 |
| R72 | Copper shield, copper cauldron, wax icon art | clear | "pin for later": `shields #7`, `interface #31` and `blocks/new #16` are Pinned ([renders](../renders/opening_1216/copper.png)) | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R73 | Copper cauldron | clear | "mark a review for the copper cauldrons": owner review in [user_checks.md](../testing/user_checks.md) | 2026-12-16 | chat 2026-12-16 |
| R74 | JEI copper group and washing recipes | clear | "pin for later": `jei-ordering #12` is Pinned | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R75 | Copper door hitbox | clear | "pin for later": `mod-integration #206` is Pinned; the ruled test world fixes (R55) go on | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R76 | D16 small parts of Create 6 | clear | All of a to d: P1 train map on Xaero's and FTB Chunks maps, P2 wrench facing menu, P3 copying clipboards, filters and schedules by crafting, P4 spouts fill cauldrons and make mud (script), P5 deployers with an axe scrape copper items (script), A1 item hatch, A2 cardboard stealth, A3 ComputerCraft control; rows `mod-integration #218` to `#225` (P1 to P5, A1 to A3) | 2026-12-16 | owner, 2026-12-16 |
| R77 | D17 package logistics | clear | Skip | 2026-12-16 | owner, 2026-12-16 |
| R78 | D14 washing recipes | clear | Fan washing, one stage per wash, for all but the SecurityCraft reinforced blocks; acid stays pinned (`jei-ordering #12`) | 2026-12-16 | owner, 2026-12-16 |
| R79 | D15 copper door hitbox | clear | Fix the test world, then check one hand-placed door (`mod-integration #206`) | 2026-12-16 | owner, 2026-12-16 |
| R80 | D20 copper sprays (`mod-integration #188`) | clear | Both sprays and the two mixer fluids with spout filling, as upstream (`mod-integration #226`) | 2026-12-16 | owner, 2026-12-16 |
| R81 | D10 aged copper shield (`shields #7`) | clear | Re-render with the wood and other parts that the other copper_casing swaps masked out excluded (palette-swap only the metal); the owner looks again before it ships | 2026-12-16 | owner, 2026-12-16 |
| R82 | D11 copper cauldron (`blocks/new #16`) | clear | Variant a stands (vanilla cauldron, weathered and oxidized leak). Re-palette: every stage but exposed looks good; for exposed exclude the lightest orange colors from the source palette so it reads greener; owner's tools only; then owner look | 2026-12-16 | owner, 2026-12-16 |
| R83 | D12 wax icon (`interface #31`) | clear | Top left corner on every item of any mod; a per-item list for other corners comes later (`interface #42`) | 2026-12-16 | owner, 2026-12-16 |
| R84 | D13 copper in JEI (`jei-ordering #12`) | clear | Every copper stage shows in JEI in the order of where its parent copper block would sit, not as a group at the end | 2026-12-16 | owner, 2026-12-16 |
| R85 | D18 iron windows, D19 Create 6 looks | clear | Both rendered side by side, then decided: see R86 (D18) and R87 (D19). Render rows `mod-integration #227`, `#228` | 2026-12-16 | owner, 2026-12-16 |
| R86 | D18 iron windows (`mod-integration #171`) | clear | Option b: only the Create 6 industrial iron window and pane are taken (2 blocks, no name clash with Immersive Weathering; owner: "dont collide (include)"). The weathered iron block, window and pane variants are NOT decided and are not included unless the owner says otherwise. Create 6 art is All Rights Reserved: each copied file goes on the release license checklist (`mod-integration #172`) as with the copper set (R25), and each new or altered texture needs a `sources.csv` row at build time; the owner accepted this route for the copper set, so the owner must confirm it for these files. Build row `mod-integration #234` | 2026-12-16 | owner, 2026-12-16 |
| R87 | D19 Create 6 looks ([sheets](../renders/create6_looks/)) (`mod-integration #171`) | clear | Keep the pack's current sheet textures (Create 0.5.1 art), except the obsidian plate and unprocessed obsidian plate sheets, which use Create 6's textures. Item vault and basin: no change. Contraption controls, train controls, rope pulley, wood windows, potato cannon and linked controller: take the new Create 6 textures (and models where they differ). Same license note as R86: All Rights Reserved files go on the `mod-integration #172` checklist, `sources.csv` rows at build time, owner confirms the route. Build rows `mod-integration #235` to `#241` | 2026-12-16 | owner, 2026-12-16 |
| R88 | Aged copper shield (`shields #7`, R81) | clear | Ships as rendered: only the metal is swapped, the six wood browns and black are kept ([renders](../renders/owner_looks_1216.png), top row) | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R89 | Exposed copper cauldron (`blocks/new #16`, R82) | clear | Option B: the two lightest oranges (#ce8d83, #ba8277) leave the palette ([renders](../renders/owner_looks_1216.png), rows 2 and 3) | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R90 | Create 6 art: "will be supplied by donor jar" (`mod-integration #218`, `#223`, `#234` to `#241`; answers the route question of R86, R87) | clear | No Create 6 file is copied into our jars or `kubejs/`: the art and models are read at load from a Create 6 donor jar (the pack's `DonorJars` route). *Agent reading:* without the donor the current look stays | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R91 | Wood window panes as items (`mod-integration #239`) | clear | Flat sprite, as in Create 6 | 2026-12-16 | AskUserQuestion 2026-12-16 |
| R92 | D23, D38, D39 (`blocks/new #16`) | clear | D23 changed: the copper cauldron holds ONLY water; the spout follows (no lava, no powder snow). D38 and D39: a spout pouring lava into a copper cauldron is dropped (changed); the aged-cauldron capacity and leak stay as built for water | 2026-12-17 | owner, 2026-12-17 |
| R93 | D27 (`jei-ordering #12`, `interface #31`) | clear | D27 changed: waxed items are no longer hidden from JEI once the wax icon is present | 2026-12-17 | owner, 2026-12-17 |
| R94 | D29 (`mod-integration #226`) | clear | D29 changed: the sprays DO get a crafting table recipe, an expensive one. The recipe cost is left to the code session, which proposes one in the row | 2026-12-17 | owner, 2026-12-17 |
| R95 | D28 (`mod-integration #222`) | clear | D28 changed: deployers DO scrape Creative Oxidation's staged items (pipes, tanks) and other mods' copper on belts too | 2026-12-17 | owner, 2026-12-17 |
| R96 | D36 (`mod-integration #235` to `#241`) and new investigation row `mod-integration #247` | clear | D36 stands: Dreams and Desires' items keep the Create 0.5.1 sprites for now. New row: investigate porting Create 6.0 art and features for Dreams and Desires and other Create addons | 2026-12-17 | owner, 2026-12-17 |
| R97 | D31, D44, D45 (`mod-integration #224`, `#223`, `#225`) | clear | The owner asked for definitions; the main session explained them in chat. The agent defaults stay standing (D31 hidden player is Dustrial Decor's Cardboard Box model; D44 item hatch in Decoration Blocks with a Create style Shift tooltip; D45 signal state, observer trains, gauge speed and stress events, no station or package events), defined to the owner 2026-12-17, awaiting reading | 2026-12-17 | owner, 2026-12-17 |
| R98 | D21, D22, D24 to D26, D30, D32 to D35, D37, D40 to D43, D46 to D50 | clear | Stand as built (agent defaults, 2026-12-17; plan finished, tested in r1219a to r1219f): D21 Sturdy and Unprocessed Obsidian Sheet take the Create 6 look; D22 missing donor jar warns once and keeps today's look; D24 vanilla cauldron shape with copper ingots; D25 worn oxidized shield counts for poisoning, hits never poison; D26 wax icon marks waxed iron and salt too; D30 wrench menu key unbound; D32 and D33 shield waxing and "Waxed" name as Everything Copper's gear; D34 every axe in the forge axes tag, none wears; D35 industrial window joins as Create 6 with the donor jar; D37 item copying not in JEI; D40 sprays treat all copper with twins, never iron; D41 and D42 wrench menu turns Create, vanilla and block-entity-free blocks with Create's wrench in the main hand; D43 plain dark edges for the hidden player; D46 nixie lamp is the white signal lamp in the program's color; D47 train map switches in common and client config; D48 train color fixed by id from Create 6's 16 colors; D49 game goes on while the Xaero map shows trains; D50 train positions as Create 6 | 2026-12-17 | owner, 2026-12-17 |
- 2026-12-13: test-row ruling: SQ-OXD-08 retired. (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))

## 4. Phases (build order)

Code owner: one `impl` session at a time. Each phase ends with `python3 tools/check_all.py --fast --changed`, a
commit, and its TODO row logged.

- **P0 Bundle.** Creative Engineering switches from `ce.forge-mod` to `ce.forge-bundle` with member
  `development/creativeEngineering/members/creativeoxidation` (layout as Creative Brewing's members). Build and install
  through `:creativeEngineering:` only. Upstream MIT notice in the member (`LICENSE-upstream-createoxidized.txt`),
  our files GPL-3.0-only. `mod_sides.md` row (both), `IN_TREE_MODS` unchanged (the bundle is listed). Check the
  bundle's existing jar consumers (`creativeengineering` mod id unchanged).
- **P1 Port the core** (skill `port`). Forge 43 / Create 0.5.1 / Flywheel 0.6.11: `Registry.BLOCK` for
  `BuiltInRegistries`; `ModelEvent.BakingCompleted` for `ModifyBakingResult`; `CreativeModeTab` subclass; Flywheel
  `FluidValveInstance` and the valve handle's instance for the two `*Visual` mixins; refmap. Namespace
  `creativeoxidation` for the properties (`creativeoxidation_stage`, `creativeoxidation_waxed`), the NBT keys, the
  tag `creativeoxidation:oxidizable_blocks`, lang, config. Target list = section 2.1 + 2.2 (45 ids).
- **P2 States and ticks (I2, I3; B1, B2).**
  - Properties only on the 45 ids. A mixin on Registrate's `BlockBuilder` sets a thread-local block id around the
    factory call; `StateDefinitionBuilderMixin` adds the properties only when that id is a target. Create, Create
    Deco and Design n' Decor all register through Registrate (checked 2026-11-25). The class list goes. Vanilla
    `IronBarsBlock` / `DoorBlock`, all panes, doors, casings, windows and pillars keep their own state count.
  - Random ticks: `isRandomlyTicking` returns `true` for an aging state (target, not waxed, not oxidized) and
    otherwise falls through to the block's own answer (upstream replaced it).
  - Harness test: an `IronBarsBlock`, a `DoorBlock` and `create:andesite_casing` carry no property; `create:fluid_pipe`
    and `createdeco:copper_bars` do.
- **P3 Items (I9, R3, R8, R15).** Staged and waxed items work as the plain item in every crafting and machine recipe (no recipe changes; a check over the recipe dump lists any strict-NBT ingredient that names a target item). Drops keep stage and wax in NBT when `keepStageOnBreak` is on; off drops plain; the
  variants stay listed in JEI and the creative tab (spout and fan still make them, R16). Name from the stage on display ("Waxed Weathered Fluid Pipe"); no `display.Name` written; an
  anvil rename shows the rename. Placing restores the stage (both door halves).
- **P4 Interactions (R6, R9).** Honeycomb wax; axe and IW steel wool scrape (wax first, then one stage); lightning
  clean as vanilla; Supplementaries soap: wax and all stages off in one use (mixin on `SoapWashableHelper.tryWash`,
  optional, only with Supplementaries). Waxed Up support dropped (mod not in the pack).
- **P5 Fixes needing a live look (B3, B4).** Quad caches keyed by sprite and UVs, bounded; Create's block swaps
  (pipe <-> glass pipe <-> encased pipe, casing applied, tank -> boiler) carry the two properties. Built after
  SQ-OXD-09 and -10 confirm the upstream behavior.
- **P6 Client and art (R4).** Copy the upstream PNGs for the 32 blocks (paths unchanged under
  `assets/creativeoxidation/textures/block/<stage>/`) and map the dndecor sprites to Design n' Decor's texture paths
  (copy, no edit). Every mapped copy gets a row in `feature_writeup/texture_sources/sources.csv` (tool: copy), then
  `python3 tools/texture_provenance.py --write`. Manifest of oxidizable sprites rebuilt for the pack's ids.
- **P7 Recipes** (member server scripts, through `global.NCH`; ids under `creativeoxidation`):
  - a. The 30 old-jar spout recipes rebuilt (250 mB water, one stage each). Remove the jar (skill `add-mod`, remove
    path: `mod_sides.md`, `project_pages/pack_art.md`, dumps).
  - b. The Create Copper Splashing port moved from `feature_ports.js:33-50` into the member, recipes unchanged.
  - c. Staged blocks (45): spout and fan splashing, unaffected -> exposed -> weathered -> oxidized, waxed excluded:
    270 recipes. Needs the R10 ingredient and NBT outputs; extend `NCH.createFilling` and the splashing helper to
    take them (CLAUDE.md: extend the helper).
  - d. Iron rusting (I11): IW chain base -> exposed -> weathered -> rusted for cut_iron, cut_iron_slab,
    cut_iron_stairs, cut_iron_vertical_slab (Quark), plate_iron, plate_iron_slab, plate_iron_stairs,
    plate_iron_vertical_slab (Quark), and vanilla iron_bars, iron_door, iron_trapdoor: spout 250 mB water and fan
    splashing, one stage each, 33 x 2 = 66 recipes (vertical slabs guarded by `global.has`). Ids in `item_dict.js`.
- **P8 JEI (I7, I8, R13, R16, R17).** Waxing and Scraping: honeycomb, axe and steel wool rows per staged block (NBT
  stacks); Lightning Conversion: staged -> unaffected row per block; Soap Washing: staged or waxed -> plain row per
  block. Source: `WorldJeiToolPairs` gains a `creativeoxidation` section, read by `tab_tools.py` / `tab_weathering.py`;
  `/dumpworldjei` and `/cdevgen` regenerate. Spout and fan recipes show through Create's own JEI categories. JEI subtype
  interpreter on the stage and wax tags so all 7 variants per block are listed (R16).
- **P8b JEI families (R17; [jei_ordering.md](jei_ordering.md)).** Plain items keep their place in the order tree;
  every staged or waxed variant sits in a new family (name "Oxidized Copper": by block in the tree's
  order, then exposed, weathered, oxidized, then the waxed set). Needs the tree to accept an NBT-aware entry (item id
  plus a stage predicate), today it places by item id only; built in Creative Compat's ordering helper, family added
  to the tree.
- **P8c WTHIT (R14).** A line in Creative Common's WTHIT plugin (wthit-plugin-creative-common) showing the stage and wax state of a looked-at staged block; the block entity-free state is read from the block state properties. Text through lang, no stored name. Live check CQ-OXD-05.
- **P9 Docs and release.** Member writeup `creative_oxidation.md` (tests move from create_oxidized.md),
  [creative_engineering.md](creative_engineering.md) member line, `features.csv`, changelog family `## Copper and Iron
  Aging` (Create copper machines age; spout and fan aging; iron rusting by spout and fan; old jar removed),
  `python3 tools/changelog_lint.py`.

- **P10 Owner notes on r1209oxdb (2026-12-09; R20 to R23).** Rows `mod-integration #147` to `#155`,
  `generators-and-tests #66`, `mod-integration #156` (R24). First the comparison renders (`#155`); the hose pulley, drain and spout fix method
  (`#149` to `#151`) waited on them; R25 folded `#148` to `#151` and `#154` into `#147` (Create 6 era art, models and
  upstream's full aged set on every target). Then `#147` (with R27), `#157` (coins, R28), `#158` (R29), `#159` (R31), `metal-and-materials #2` (R32), the lamp light (`#153`), the door capture check (`#152`) and the preset (`generators-and-tests #66`),
  then the `breakDrops` option (R24), then a client retest.

Order: P0 -> P1 -> P2 (before any live test: P2 changes state ids, so test on fresh worlds only) -> P3, P4 -> P6 ->
P7 (P7c needs P1's ingredient type, P7a with the jar removal in one install) -> P8 (after install and
`/dumpall` / `/dumpworldjei`) -> P5 after the live checks -> P9.

## 5. Live checks (planned queue rows `SQ-OXD-` / `CQ-OXD-`, written to `rows/OXD.qb` in the build session)

| Row | Checks | Phase |
|---|---|---|
| SQ-OXD-01 | aging at `speedFactor` 100: pipe and casing step through all stages (OXD-01) | P1 |
| SQ-OXD-02 | honeycomb wax; waxed block does not age (OXD-02) | P4 |
| SQ-OXD-03 | axe and steel wool scrape: wax off, then one stage; durability (OXD-03) | P4 |
| SQ-OXD-04 | lightning on a rod over oxidized pipes (OXD-04) | P4 |
| SQ-OXD-05 | soap on waxed oxidized tank -> plain, one soap | P4 |
| SQ-OXD-06 | break with `keepStageOnBreak` on and off; place restores; door halves (OXD-05, OXD-06) | P3 |
| SQ-OXD-07 | state counts: iron bars, glass pane, oak door, andesite casing carry no property (OXD-08) | P2 |
| SQ-OXD-08 | random ticks: an aging pipe ticks, a waxed one and a non-target do not change; a ticking modded door still ticks | P2 |
| SQ-OXD-09 | quad cache: heap over a copper casing and tank build (OXD-09) | P5 |
| SQ-OXD-10 | conversions keep stage: wrench pipe, encase, boiler (OXD-10) | P5 |
| SQ-OXD-11 | contraption and schematic keep stages (OXD-11) | P1 |
| SQ-OXD-12 | spout and fan: plain pipe -> exposed; weathered -> oxidized; waxed not accepted; a staged item not taken by the plain recipe | P7 |
| SQ-OXD-13 | old-jar recipes rebuilt: copper block, cut copper, shingles, tiles by spout | P7 |
| SQ-OXD-14 | iron rusting: cut iron and iron door by spout and fan, one stage each | P7 |
| CQ-OXD-01 | staged textures and partial models render (OXD-07), Design n' Decor blocks included | P6 |
| CQ-OXD-02 | names: "Waxed Weathered Fluid Pipe"; anvil rename shows the rename | P3 |
| CQ-OXD-03 | JEI: Waxing and Scraping, Lightning Conversion, Soap Washing rows for staged blocks | P8 |
| SQ-OXD-15 | dedicated server and client join, no state mismatch (OXD-12) | P1 |
| SQ-OXD-16 | a weathered waxed Fluid Pipe and an oxidized Copper Casing used in their crafting and Create recipes (encased pipe, mechanical crafting) work like plain items (R15) | P3 |
| CQ-OXD-04 | JEI lists all 7 variants per staged block; plain items at their usual place, variants in the oxidized family in block, stage, waxed order (R16, R17) | P8b |
| CQ-OXD-05 | look at each stage and a waxed variant of one staged block -> WTHIT shows the stage and wax state; a plain block shows no line | P8c |
| CQ-OXD-46 | inventory look: copper ingot, Create's copper nugget and crushed raw copper show Create 6.0.10 art (not Create 0.5.1's, not the Create Tweaks Compats ingot) (`mod-integration #159`) | P10 |
| SQ-OXD-19 | `/recipescan` and JEI: no recipe names `immersiveengineering:nugget_copper` or `everythingcopper:copper_nugget`; 9 copper nuggets <-> 1 ingot through Create's recipes only; veridium crushing and compacting give or take Create's nugget; `#forge:nuggets/copper` holds only `create:copper_nugget` (`metal-and-materials #2`) | P10 |
| CQ-OXD-47 | JEI search `copper nugget`: one item (Create's, Create 6 art); FTB Quests Terrain chapter's two copper nugget tasks show Create's nugget (`metal-and-materials #2`) | P10 |
| CQ-OXD-48 | look, clean and each stage: Copper Ladder, Create's Copper Bars (block and flat item), Copper Valve Handle, Copper Backtank (placed and worn), Create's Copper Shingles and Tiles (block, slab, stairs, every stage) show Create 6.0.10 art and shape; staged ladder, bars and handle show upstream's aged art lined up (`mod-integration #147`) | P10 |
| CQ-OXD-49 | look, clean and each stage: fluid pipe (straight, bent, with attachments), encased, glass and smart pipe, mechanical pump, fluid valve (open and closed), item drain, hose pulley (hose extended), spout (pouring), portable fluid interface (idle and powered), steam engine on a boiler with gauge, steam whistle (small, medium, large, extended), copper casing, fluid tank (single, multiblock, with windows), copper scaffolding, copper door (opening) show Create 6.0.10 art and shape; every staged one lines up with its aged art, no missing-texture or misaligned UVs on the pump, valve, engine, drain and pipes (`mod-integration #147`) | P10 |
| CQ-OXD-50 | look, clean and each stage: Create Deco copper lamps (4 colors, lit and unlit), copper catwalk (single and connected) and catwalk stairs, copper chain link fence, copper hull, copper bars and bars overlay, copper sheet metal (single and a stack: plain top, connected sides), copper support, locked copper door (opening; item); clean only: Create Deco copper door, copper trapdoor, door item: Create Deco 2.1.3 art on 1.3.3 shapes, staged ones line up with their aged art, no missing textures (`mod-integration #147`) | P10 |
| CQ-OXD-51 | look, clean and each stage: Design n' Decor copper boiler (placed facing up, north and east: round boiler along that axis, item), copper bolt (on floor and wall, rotated with the wrench), copper catwalk (top and bottom state, a 3x3 floor from above and below: connected top), copper floodlight (off and on, item) show 2.2b art and shape, staged ones line up with upstream's aged art, no missing textures; copper large boiler unchanged (`mod-integration #147`) | P10 |
| SQ-OXD-20 | Oxidized Test world: fresh dedicated server world of that type; 38 lines, each line's and set's block count matches the report (OXD-20, `generators-and-tests #66`) | P10 |

## 6. Phase notes

- 2026-11-25 P0-P2 built and installed (`creativeengineering-2.0.0.jar`, TODO `mod-integration #28` Testing).
  Creative Engineering uses `ce.forge-bundle` with member project `:creativeOxidation`
  (`development/creativeEngineering/members/creativeoxidation`, `creativeoxidation-1.0.0-ce-19.2-01.jar` nested;
  refmap plugin, Mojang names on Minecraft targets, `remap = false` on Create, Flywheel and Registrate). Package
  `com.SaintAlfonzo.creativeoxidation`. Upstream notice `NOTICE-upstream-MIT.txt` (not `LICENSE-upstream-...`: only
  `LICENSE*` / `NOTICE*` names ship in the jar). Deviations: the Create Deco coin stack target is
  `createdeco:copper_coinstack_block` (1.3.3 block id; `copper_coinstack` is its item, so 2.4's "coinstack_block, no
  art" was this block); every tag entry is `required: false` (optional_ref_audit). Upstream's valve handle partial and
  `ValveHandleVisualMixin` are dropped: Create 0.5.1 renders the handle from the block model, which the wrapper
  already remaps. Staged partial models register only when their JSON is in the jar (P6 adds them). The baked model
  wrapper also covers each target's item id (coin stack). Random ticks (B2): an aging state forces true, others ask
  the block; the block's own randomTick runs only when it ticks by itself and did not just age (else Minecraft's
  default randomTick would call the block's scheduled `tick()`). R10 ingredient `creativeoxidation:staged` is in
  (`StagedIngredient`, registered with CraftingHelper). Item NBT keys `CreativeOxidationStage` (string) and
  `CreativeOxidationWaxed` (boolean); a plain item has neither and no empty tag; no custom name stored. Not in P1
  (left for P3/P4): drop NBT (`Block.getDrops` mixin), placement restore (`BlockItem.place`), display name, honeycomb /
  axe / steel wool hooks, the `LightningBolt` mixin (`OxidationManager.wax`, `scrape`, `oxidize`, `lightningStrike`
  are ported and ready). Harness `tools/test_creative_oxidation.sh` (57 checks: the B1 decision in the mixins' begin /
  take / end order with vanilla owners, B2 decisions, chances, NBT, ingredient, tag = target list); the mixins
  themselves are checked live (SQ-OXD-07, -08). Rows SQ-OXD-01, -07, -08, -11 (draft), -15 (draft) in `rows/OXD.qb`.
- 2026-11-25 P3-P4 built and installed (`creativeoxidation-1.0.0-ce-19.2-02` in `creativeengineering-2.0.0.jar`,
  TODO `mod-integration #31` Testing). Drops: the stage is written in `BlockStateBase.getDrops(LootContext.Builder)`
  (deviation from upstream's `Block.getDrops` entity overload: one hook covers player and tool breaks, Create drills,
  saws and wrench pickup, explosions and pistons); a drop takes it when it is a target's own item
  (`OxidationTargets.isTargetItem`: a BlockItem of a target, or `PLACER_ITEMS` `createdeco:copper_coinstack` -> the coin
  stack block; glass and encased fluid pipes drop the fluid pipe item, which takes the stage). Placing:
  `BlockItemMixin` (one frame per `place` call, position from the `placeBlock` context, so scaffolding and Create's
  nested fluid tank places work), both door halves (`OxidationManager.restorePlaced`); the coin stack item is not a
  BlockItem, so `OxidationEvents.onBlockPlaced` (EntityPlaceEvent) restores it. Adding a coin to an existing stack
  resets the stack to the held coin's stage (Create Deco rebuilds the state from the default). Name: `ItemStackMixin`
  on `getHoverName`, only without a custom name. Interactions (`OxidationEvents`, Forge RightClickBlock, also fired by
  deployers): honeycomb; axe = any item that can `ToolActions.AXE_SCRAPE`; steel wool by id
  `immersive_weathering:steel_wool`; the client cancels too, so no other use runs. Lightning: `LightningBoltMixin`
  TAIL. Soap: deviation from "mixin on `tryWash`": the hook is HEAD of `tryWashWithInterface` (private static, the first
  check `tryWash` makes in Supplementaries 1.19.2-2.4.20), so a washed staged block gets Supplementaries' own bubble
  packet; `@Pseudo`, gated by `OxidationMixinPlugin` (shared `GatedMixinPlugin`, `supplementaries`
  `[1.19.2-2.4.20,1.19.2-2.5)`). Waxed Up dropped. Recipe check (R15): the dumps in `kubejs/exported/recipes/` hold
  ids and types only, so the 27,876 recipe JSONs in `mods/` jars (nested jars included), `kubejs/data` and `data/`
  were scanned, plus the KubeJS scripts: no strict-NBT ingredient (`forge:nbt` 22, `forge:partial_nbt` 13, other
  NBT-keyed ingredients 407 in the pack) names a target item; recipes built at runtime by other mods' code are not
  covered. Harness 75 checks. Rows SQ-OXD-02 to -06, -16, CQ-OXD-02 (draft) in `rows/OXD.qb` section 2.
- 2026-11-25 P6-P7 built and installed (`creativeoxidation-1.0.0-ce-19.2-03` in `creativeengineering-2.0.0.jar`,
  Creative Common 1.3.0 for the NCH change; TODO `mod-integration #33`, `#34` Testing). P6: 186 upstream PNGs copied
  unchanged (3 stages x 62 sprites) under `assets/creativeoxidation/textures/<block|item>/<stage>/[compat/<ns>/]`; the
  manifest `oxidizable_textures.txt` lists the 60 upstream Create and Create Deco sprites present in Create 0.5.1 /
  Create Deco 1.3.3 plus 2 Design n' Decor ones. Design n' Decor mapping (2.2): only `copper_light` (from dndecor
  `lamps/copper_lit`, same 16x16 layout) and `copper_large_chain` (from `large_chains/copper`, link pattern 2 px lower,
  periodic) fit; boilers, bolt, screw, catwalk, floodlight, floor, gas tank, lamp, railing and boiler structure have
  other layouts, so those 11 left the target list (34 targets, tag and harness follow). Deviation: 1.19.2 stitches only
  sprites a model names (1.20's atlas sources took the folder), so `OxidationClient` adds every staged PNG on
  `TextureStitchEvent.Pre`. 18 staged partial models written for Create 0.5.1's texture keys (upstream's keys are
  Create 6's). sources.csv rows (copy). P7: `kubejs/data/creativeengineering/kubejs/creativeoxidation/aging.js` (the
  bundle's server script tree, one folder per member as Creative Brewing's; copied into the Creative Engineering jar),
  321 recipes: a 30 old-jar spout, b 33 Copper Splashing (ids now `creativeoxidation:createsplashing/`, were
  `creativecompat:`), c 192 staged (32 items: glass and encased fluid pipes have no item, the coin stack block uses the
  coin item; ids `staged/<namespace>/<path>_<stage>` since Create and Create Deco both have `copper_bars`), d 66 iron
  (dict keys existed). Create 0.5.1 checked in the jar: ingredients go through Forge's `Ingredient.fromJson` (custom
  types), results read `nbt` (object or SNBT string); kubejs-create takes neither, so `NCH.createFilling` and
  `createSplashing` route a raw ingredient object or an NBT result through `e.custom` (`_createNbtRoute`). Old jar
  moved to `jar_archive/displaced/`, `mod_sides.md` and `pack_art.md` rows dropped. Headless: Rhino run of aging.js on
  the real NCH (`tools/test_nch_blueprint.sh`, 17 checks), harness 78 checks. Rows SQ-OXD-12 to -14, CQ-OXD-01 (draft).
  Needs game: `/dumpall` (recipe dumps still list `create_oxidized:`), `pack/manifest.json` regeneration left to the owner.
- 2026-11-25 P8-P8b built (`creativeoxidation-1.0.0-ce-19.2-04` in `creativeengineering-2.0.0.jar`, Creative Compat
  and Creative Devtools rebuilt; TODO `mod-integration #35`, `jei-ordering #9`). P8: `compat/jei/OxidationJEI`
  (@JeiPlugin, JEI optional) registers a subtype interpreter (stage and wax, none for plain) on every target item;
  the target item list is `OxidationCreativeTab.targetItems()` (OxidationTargets order, a block's own item or its
  `PLACER_ITEMS` item, so it grows with the target list; the tab uses it too). State changes come from one place:
  `OxidationRules.transitions()` (honeycomb 4, scrape 7, lightning 3, soap 7, from the same decisions the events use;
  new `lightningCleans`), written by `OxidationJeiData.dump()` with the stage keys and each state's SNBT; Creative
  Devtools' `WorldJeiToolPairs` adds it as `creativeoxidation` by reflection (no compile dependency). Generators:
  `tools/jei_world/common.py` `nbt_stacks` / `oxidation_section` / `oxidation_row` (one linked row per state change,
  the slot cycling every target item with that NBT), `tab_tools.py` honeycomb, axe and steel wool rows (Waxing and
  Scraping; steel wool gated on Immersive Weathering only, as the event checks the id) and soap rows, `tab_weathering.py`
  lightning rows. Deviation: rows are per state change across all items, not per block (28 rows instead of about 900).
  P8b: NBT-aware `nbt` entries in the order tree and the `oxidized_copper` family ([jei_ordering.md](jei_ordering.md)
  12.7). Harness 88 checks (transitions, SNBT, subtype strings); generator dry run on a fixture section (18 waxing,
  7 soap, 3 lightning rows). Rows CQ-OXD-03, -04 (draft) in `rows/OXD.qb` section 4. Needs game: `/dumpworldjei`, then
  `/cdevgen jei_world` (generated.json for waxing, soaping, lightning), then a client restart.

- 2026-11-25 P9 docs: member writeup [creative_oxidation.md](creative_oxidation.md) (tests OXD-01 to OXD-15 moved there from
  create_oxidized.md section 8, which now points to it; `OXD-` prefix index and `features.csv` file column point to it),
  member line in [creative_engineering.md](creative_engineering.md), changelog family `## Copper and Iron Aging` (7
  bullets, lint 0 errors). Not built: P8c WTHIT line (CQ-OXD-05 not yet drafted), P5 (TODO `mod-integration #32`).
  The R4 deviation (Design n' Decor cut to copper light and copper large chain, 11 blocks left out for lack of
  matching upstream art) was confirmed by the owner as R18.

- 2026-11-25 P9b crash fix: the client look-check crashed at startup with `IllegalClassLoadError` on
  `BlockItemMixin$Frame` (helper class inside the mixin package). Moved to `PlaceFrame` in the member root; no other
  nested or helper classes in `mixin/` or `mixin/client/`, `OxidationMixinPlugin` is outside it. Member 1.0.0-ce-19.2-05,
  88 harness checks OK, reinstalled. Note: [mixin-package-helpers](agent_notes/mixin-package-helpers.md).

- 2026-12-04 P5 and P8c built (`creativeoxidation-1.0.0-ce-19.2-06` in `creativeengineering-2.0.0.jar`; TODO
  `mod-integration #32` and the P8c row). P5 gate: SQ-OXD-09 and -10 were never written, the owner ruled to build from
  the code reading and test the fix afterwards. B3: `CTModel.getQuads` clones quads per chunk rebuild, so the identity
  caches grew; now `client/QuadUvCache` (sprite, UVs, stage; bounded). B4: Create brackets every pipe swap with
  `FluidTransportBehaviour.cacheFlows` / `loadFlows`, one mixin there carries stage and wax (`ConversionStage`).
  Create 0.5.1 has no block swap for tank -> boiler. P8c deviation: the plugin is the member's own (`compat/wthit`), not
  Creative Common's, whose WTHIT plugins have since moved to Creative Compat. Harness 93 checks. Every phase is built;
  open: the live checks and the generator runs named in creative_oxidation.md section 7.

- 2026-12-08 render capture and fixes (scratch run r1208oxd, [scratch_run_2026-12-08b.md](../testing/scratch_run_2026-12-08b.md);
  TODO `mod-integration #139`, `#140`): upstream's staged `pipes`, `pipes_connected`, `fluid_valve`, `engine` and `pump`
  sprites have Create 6 layouts, so aged pipes, pumps, valves and engines showed black faces; rebuilt with the owner's
  tools (palette-swapped Create 0.5.1 art pasted over upstream's in the owner's regions or every gap chunk; sources.csv
  rows). Staged items drew as plain copper (BakedModelWrapper.applyTransform returned the unwrapped model); fixed in
  `client/OxidationClient`. Member 1.0.0-ce-19.2-07.

- 2026-12-09 fixes from r1209oxd (TODO `mod-integration #142`, `#143`, `jei-ordering #9`; member 1.0.0-ce-19.2-11 in
  `creativeengineering-2.0.0.jar`, Creative Compat 1.1.0): staged `item_drain_side.png` rebuilt as the pump (Create 0.5.1
  art palette-swapped with `--copper` on each stage's upstream sprite; sources.csv row). Copper coin stack out of the
  targets (R19): tag, manifest, `aging.js` (315 recipes), 12 PNGs, harness 92, aging test 18. JEI: the oxidized family
  sorted right after Storage Delight (placed before unplaced), so it sat near the top; new node option `atEnd` puts it
  after every unplaced item (`jei-ordering #10` merged into `#9`). Rows `mod-integration #122` and `jei-coverage #36`
  closed (owner: fixed in the r1209oxd shots). The large chain item does tint (CQ-OXD-44, small sprite); no change.
  Client retest run 2026-12-09 (r1209oxdb, [scratch_run_2026-12-09c.md](../testing/scratch_run_2026-12-09c.md)): 30 rows
  LOOK for the owner, sheets in `test_captures/oxidation_2026-12-09b/`.

## 7. History

- 2026-11-25: plan written from the owner's notes on create_oxidized.md; rulings R1 to R9 asked and recorded,
  R10 to R13 agent defaults, R14 open. Nothing built.
- 2026-11-25: owner notes added R15 (staged items craft as plain), R16 (all variants viewable in JEI; overrides the
  R13 default) and R17 (JEI family for oxidized states), phase P8b, rows SQ-OXD-16, CQ-OXD-04.
- 2026-11-25: owner confirmed R10 to R12, ruled R14 (WTHIT shows stage and wax), and named the JEI family "Oxidized Copper"; it will eventually hold all oxidized copper, not only these machines.
- 2026-11-25: open for the owner: confirm the R4 deviation (Design n' Decor in the first build shipped with 2 of 13 blocks, because the other 11 have no upstream sprite with a matching layout and the texture rule forbids new art). Until answered, R4 stays as ruled and the cut stands.
- 2026-11-25: owner reviewed the per-block comparison sheets and ruled R18: drop the unmatched textures; the cut to 2 Design n' Decor blocks is final.
- 2026-12-09: owner notes on the r1209oxdb captures taken in as P10 (R20 to R23); D1 open until the Create 5 vs Create 6 render.
- 2026-12-09: R25 (Create 6 texture and shape for every target) answered D1 and D2; non-target copper blocks marked and rendered (`others_1.png`), D3 open.
- 2026-12-09: R26 answered D3 (all of them); copper light maps to `dndecor:copper_lamp` (the member's art is upstream's `lamps/copper_lit`). No open decisions.
- 2026-12-09: D4 answered (R27); coins back as targets (R28, D5 open on the loose coin's art); adjacent textures (R29); copper metal set render `copper_family.png`.
- 2026-12-10: D5 answered (R30, outline -0.08); Create 6 ingot, nugget, crushed copper (R31); one copper nugget (R32). No open decisions.
- 2026-12-10: rows #148 to #151, #154, #155 closed (folded or built); #139, #141, #142, #143 closed as superseded by #147. Owner: build `performance-and-server #24` (property cache) with #147, keep `mod-integration #62` planned after it; `#106` wording confirmed.
- 2026-12-11: `mod-integration #157` built (coin stack back, loose coin item-only target, R39, R40); render `renders/oxidation_compare/coin_final.png`.
- 2026-12-11: `mod-integration #147` coin subset built (clean Create Deco 2.1.3 coin art, R40); the rest of `#147` open.
- 2026-12-11: `mod-integration #147` simple Create family built: Copper Ladder, Copper Bars, Copper Valve Handle, Copper Backtank, Copper Shingles and Tiles take Create 6.0.10 textures and, where they differ, models as KubeJS assets (R41).
- 2026-12-11: `mod-integration #147` fluid machine family built: Create 6.0.10 art (43 textures) and the differing models (93) for pipes, pump, valve, drain, hose pulley, spout, fluid interface, steam engine, whistle, casing, tank, scaffolding, door as KubeJS assets; the 6 tool-built aged sprites replaced by upstream copies, 6 upstream aged sprites added (R42); render `renders/oxidation_compare/fluid_family_1.png`, `_2.png`.
- 2026-12-11: `mod-integration #147` Create Deco family built: Create Deco 2.1.3 clean art (21 textures) and the cube_column sheet metal model with its new top sprite (R43).
- 2026-12-11: `mod-integration #147` Design n' Decor family built: Design n' Decor 2.2b art (8 textures) and models on the 0.4 copper boiler, bolt, catwalk and floodlight, which become targets (38 targets, manifest 78; R27, R44); large boiler stays plain; render `renders/oxidation_compare/dndecor_family.png`.
- 2026-12-11: `generators-and-tests #66` built (Oxidized Test world type in Creative Devtools, R45; test OXD-20, SQ-OXD-20). Every row of the plan built: plan finished; writeup [creative_oxidation.md](../creative_oxidation.md) and its tests updated, changelog family Copper and Iron Aging rewritten.

- 2026-12-15: owner prompted on the open items: R49 to R55, and rulings R56 to R61. The in-game looks are the owner's, in a new Oxidized Test world, not run yet.
- 2026-12-13: `mod-integration #172` license split checked (code MIT, art ARR); D7 answered (R48, art kept, on the release license checklist); `performance-and-server #24` built (property check cached per block state), installed in the Creative Engineering jar.
- 2026-12-15: owner: all oxidation plans and rows gathered into this plan and its decisions file (section 0); rulings R56 to R64 moved here from plan_scratchpad_1214.md and plan_1.3.1.md.
- 2026-12-17: phase O8 finished (plan 3 of the unattended run; brief [oxidation_2026-12-17.md](../briefs/oxidation_2026-12-17.md), runs r1219a to r1219f in [scratch_run_2026-12-17.md](../testing/scratch_run_2026-12-17.md) 10 and 11). Every server row PASS, every client row an owner look that reads right; rows set Complete (`shields #7`, `interface #31`, `jei-ordering #12`, `blocks/new #16`, `mod-integration #206`, `#218` to `#222`, `#224` to `#226`, `#234` to `#241`). Open: `mod-integration #223` (rerun of CQ-CSIX-14 with the open hatch model), the owner's looks ([user_checks.md](../testing/user_checks.md) "Looks of plan 3"), and checks by hand: CSIX-04 (claims, two teams), CSIX-16 to CSIX-21 (wrench menu mouse pick, train map), the rope pulley in motion, the spray sound, rain filling of the cauldron, smithing an aged shield. D21 to D50 stay listed as agent defaults for the owner.
