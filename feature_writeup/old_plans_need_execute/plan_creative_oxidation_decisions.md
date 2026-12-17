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
| D32 | `shields #7` | How the copper shield is waxed and scraped in the grid | as Everything Copper's own gear: honeycomb waxes it, the shield alone in the grid loses its wax, then one stage; no axe in the grid (agent default, 2026-12-17) |
| D33 | `shields #7` | Name of a waxed copper shield | "Waxed" in front, as Everything Copper's gear: "Waxed Exposed Copper Shield" (agent default, 2026-12-17) |
| D34 | `mod-integration #222` | Which axes a deployer takes. `#minecraft:axes` of Create 6 holds only Everything Copper's axe in 1.19.2 | every axe in `#forge:tools/axes`; none wears (agent default, 2026-12-17) |
| D35 | `mod-integration #234` | How the industrial window joins. Create 6's sheet draws one frame around the whole wall; the ornate iron window joins top to bottom only | as Create 6, with the donor jar; as the ornate window without it (agent default, 2026-12-17) |
| D36 | `mod-integration #235` to `#241` | Dreams and Desires' helm, excavation drill and handheld nozzle draw with Create's sprites in the 0.5.1 layout | they keep the 0.5.1 sprites, so only Create's own items change (agent default, 2026-12-17) |
| D37 | `mod-integration #220` | Does item copying show in JEI | no, it is a special recipe like map or book copying, and Create 6 shows none (agent default, 2026-12-17) |
| D38 | `blocks/new #16` | May a spout pour lava into a copper cauldron | yes, 1000 mB into an empty one, as for the iron cauldron (agent default, 2026-12-17) |
| D39 | `blocks/new #16` | Do the smaller capacity and the leak of aged cauldrons stay when copper aging is switched off | yes, they follow the stage a cauldron already has; it just ages no further (agent default, 2026-12-17) |
| D40 | `mod-integration #226` | What the sprays treat | all copper with waxed or aged twins, found by id in other mods too, and the staged machines; never iron. A block's contents are kept (agent default, 2026-12-17) |
| D41 | `mod-integration #219` | Which blocks the wrench menu turns. Create 6 takes every block with one of the listed properties, so beds, long pistons, portals and Immersive Engineering machines too | Create blocks and addons, vanilla blocks, and other mods' blocks without a block entity; never one half of a bed, door, double chest or extended piston, nor a block that cannot be broken (agent default, 2026-12-17) |
| D42 | `mod-integration #219` | Which wrench opens the menu | Create's wrench in the main hand, as Create 6 (agent default, 2026-12-17) |
| D43 | `mod-integration #224` | What the hidden player sees. Create 6 blurs the edges with a reserved texture | plain dark edges in first person, drawn by code (agent default, 2026-12-17) |
| D44 | `mod-integration #223` | Creative tab and tooltip of the item hatch | Decoration Blocks; a Create style Shift tooltip in our own words (agent default, 2026-12-17) |
| D45 | `mod-integration #225` | Which Create 6 computer events come along | signal state, trains on an observer, speed and stress of the gauges; not the station's arrival and departure events and not the packages (agent default, 2026-12-17) |
| D46 | `mod-integration #225` | Lamps that a program lights in a nixie tube (`setSignal`). Create 6 has new lamp models | Create 0.5.1's white signal lamp in the program's color (agent default, 2026-12-17) |
| D47 | `mod-integration #218` | Which parts of the train map can be switched | the whole part in the common config (`trainMap`), the drawing in the client config and with the button on the map; both on. Create 6's three track colors stay as a client option, red by default (agent default, 2026-12-17) |
| D48 | `mod-integration #218` | Color of a train on the map. Create 6 has a color picker in the station, Create 0.5.1 has none | one of Create 6's 16 colors, fixed by the train's id (agent default, 2026-12-17) |
| D49 | `mod-integration #218` | Xaero's World Map pauses a singleplayer game, so trains would stand still on it | the game goes on while trains and tracks are drawn; with the overlay off the map pauses as before (agent default, 2026-12-17) |
| D50 | `mod-integration #218` | How often positions are sent, and which trains | as Create 6: trains of all dimensions, only to players with a map open, every 5 ticks, names and stations every 10; the client asks every 10 ticks (agent default, 2026-12-17) |

D21 to D50 were built as listed (agent defaults, 2026-12-17; plan finished, tested in r1219a to r1219f); each stays open for the owner, and a different answer changes only the part it names.

Answer:
