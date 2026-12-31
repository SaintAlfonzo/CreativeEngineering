<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers 2 plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_1.4.0_leftovers_2.md --open`. Open decisions and agent defaults:
[plan_1.4.0_leftovers_2_decisions.md](plan_1.4.0_leftovers_2_decisions.md). Nothing built yet.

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

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Data and scripts | Six flavors off (M24, M27, AD4), seven icons installed (`food/seasoning #20`, M28); `cooking-recipes #4` (M2, M3, M31; agent default AD2), `soups-salads-and-sandwiches #1`, `jei-ordering #18`, mushroom rates on `wild-crops #27` (M10), book recipe on `tooltips #29` (M5), `canning #30` (M6) | agent | no | not run | none |
| 2 Java | `temperature #191` (M7), effect lines on `hostile-delight #10` (M1), `effects #26` (M20), `storage-and-item-loss #23` quivers, then the Immersive Engineering items (design first) | agent | no | not run | none |
| 3 Distant view | `creative-compat-publish #68` (M8). `creative-compat-publish #69` (M9): first find out whether the installed Distant Horizons can send server terrain to clients, then build; record pregen time and disk size | agent | no | not run | none |
| 4 Tips | `tooltips #45` (M11): notes at the top of and inside [loading_tips.md](investigations_1.4.0/loading_tips.md), side-by-side view (item tips joined onto loading tips, several per loading tip where they match), book generated again; show the owner a shot of the view before writing tests | agent | yes, Creative Compat installed | not run | the owner looks at the shot, then tests are written |
| 5 Small fixes | `blocks/flower-pots #10`, `items/storage-and-item-loss #5` | agent / owner | no | not run | none |
| 6 Investigation | `performance-and-server #66` | agent | no | not run | none |
| 6b Build the textures (M19, M21, M23, M27 to M29, M32, M33) | Build and install `creativeDelight` (seasoning icons: `food/seasoning #20`, `seasoning #41`), `creativeBrewing` (`texture-tooling #15`) and `creativeEquipment` (echo tools: `textures/tools #2`) and `creativeAtmosphere` (glass: M30), `solRaspberryPie` (diet log: M33) and `creativeDelight` with its End's Delight member (shulker recolors: M32); may go with the builds of steps 1 and 2 | agent | no | not run | none |
| 7 Testing | `generators-and-tests #89`: tests of steps 1 to 6b and the faulted and skipped rows `CQ-FF-04`, `SQ-PTH-31`, `CQ-FTW-01`, `FBB-36`, `CQ-CMP-98`, `SQ-TP-17` (rewrite, two clients) | agent | no | not run | steps 1 to 6 |
| 8 Row close | `process #20`: rows marked Testing whose listed tiers all carry `+` (92 in `1.4.0+` on 2026-12-30): check each, set Complete | `doc-pass` | no | - | none |

## Running changes

- 2026-12-30: M16 to M20 answered; echo placeholders installed in the source; `wthit #25` moved out.
- 2026-12-30: plan written from the owner's answers. Food builds and textures moved to `food_additions`. Nothing built.
- 2026-12-31: step 4 built: "Beside tooltips" chapter of the Book of Tips, joined by one feature tag per tip ([tip_features.csv](todo/leftovers_1_4_0/tip_features.csv)); the wrong tips of tip_tests.csv fixed. [Shot](../test_captures/judgement/decisions_2026-12-30/tips_beside_tooltips.png). AD3 lapsed: the owner sent the full note on 2026-12-31.
