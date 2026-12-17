<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation: open decisions

**Type:** decisions doc for [plan_creative_oxidation.md](plan_creative_oxidation.md). Only questions still waiting on
the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D1 to D9 are answered (R25 to R32, R48, R65, R67).

## O7 investigations (2026-12-16)

Two reports, nothing built: [create_6.md](../create_6.md) (Create 6 content, sizes in its section 2) and
[create_waxed_up.md](../create_waxed_up.md). Until an answer, the default holds. Several letters may be picked in D16.

D10 to D17 and D20 are rulings R76 to R84 in the plan (owner, 2026-12-16).

D18 and D19 are rulings R86 and R87 in the plan (owner, 2026-12-16).

## O8 build (2026-12-17)

Open points found while preparing the build ([brief](../briefs/oxidation_2026-12-17.md)). The build starts on the default of
each; none changes a ruling.

| # | Row | Question | Default |
|---|---|---|---|
| D21 | `mod-integration #235` | R87 names an "obsidian plate"; no item has that name. The owner's [sheet](../renders/create6_looks/sheets.png) shows Create's Sturdy Sheet (named Sturdy Plate in the pack) and the Unprocessed Obsidian Sheet | those two items take the Create 6 look (agent default, 2026-12-17) |
| D22 | `#218`, `#223`, `#234` to `#241` | What happens when the Create 6 donor jar (19 MB, downloaded at the first client start) is missing | one warning, the game goes on with today's look; the industrial window and the item hatch borrow Create 0.5.1 sprites; the train map stays off (agent default, 2026-12-17) |
| D23 | `blocks/new #16` | What the copper cauldron holds, and how leaking works with it | water, lava and powder snow; only water leaks and is limited by stage. Too much water at a stage change is lost. A bucket takes water out only at 3 levels, as in vanilla. Create spouts fill it; other mods' special cauldron uses do not know it (agent default, 2026-12-17) |
| D24 | `blocks/new #16` | Recipe and item picture of the copper cauldron (no ruling) | vanilla cauldron shape with copper ingots; the item shows the block model, no new sprite (agent default, 2026-12-17) |
| D25 | `shields #7` | Does a worn or carried oxidized copper shield count for copper poisoning as other copper gear (R66) | yes, unwaxed and fully oxidized only; shield hits never poison (agent default, 2026-12-17) |
| D26 | `interface #31` | Does the wax icon also mark waxed iron and salt blocks | yes, "every item of any mod" (R83); one client switch, on (agent default, 2026-12-17) |
| D27 | `jei-ordering #12` | Which waxed items JEI hides | copper only; waxed iron stays listed (agent default, 2026-12-17) |
| D28 | `mod-integration #222` | Do deployers scrape Creative Oxidation's staged items (pipes, tanks) and other mods' copper on belts too | no, the 10 vanilla and Create shapes, 70 recipes, as Create 6 (agent default, 2026-12-17) |
| D29 | `mod-integration #226` | Crafting table recipes for the sprays. Upstream turns them off when Create is installed, and Creative Oxidation always needs Create | left out (agent default, 2026-12-17) |
| D30 | `mod-integration #219` | Key of the wrench menu. Upstream leaves it unbound | unbound, listed in the controls (agent default, 2026-12-17) |
| D31 | `mod-integration #224` | What a hidden player looks like. Create 6 draws one of its packages (reserved art, not named by R90) | Dustrial Decor's Cardboard Box block model, no new art (agent default, 2026-12-17) |

Answer:
