<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Create 6 (6.0.10): what could be backported to Create 0.5.1.i

Written 2026-12-16; investigation only, nothing built. TODO row `mod-integration #171`, plan
[plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) phase O7. Donor: `DecompiledMods/create-1.21.1-6.0.10`
(Minecraft 1.21.1, NeoForge), compared with the installed `create-1.19.2-0.5.1.i` (Forge 43). Short names: **Create 6**
and **0.5.1**. Everything here needs a port; Create 6 itself cannot run on 1.19.2. Test prefix `CSIX-`.

**Scope rule.** Nothing is recommended as a default build: the owner picks from section 2 (owner, 2026-12-15). A pick adds
only what Create 6 has; recipes follow pack rules. Create 6 is a donor, never shipped as a jar (R46).

**How it was read.** Language files, blockstates, models, textures, recipes and tags compared file by file; both jars
decompiled to a scratch folder and compared by class name and registration. Nothing was run, so behavior is by code.
Sizes are upstream Java lines with imports: a measure of reading and rewriting, not a time estimate.

## 0. At a glance

| Part | Where | Status |
|---|---|---|
| New in Create 6: 57 block ids, 12 item names, 1 entity, 11 sounds, 2 train schedule orders, 254 new PNGs | 1 | read |
| Recommended to port: 5 small picks (train map, wrench menu, item copying, spout uses, deployer scraping) | 2.1 | owner picks, D16 |
| Ask: item hatch, cardboard stealth, computer peripherals, iron windows, remaining art | 2.2 | D16, D18, D19 |
| Skip: the package logistics family, table cloths and the smaller parts | 2.3 | D17 |
| Already in the pack: transmitter, cardboard, bamboo and cherry windows | 2.4 | no work |
| License route: code MIT, art and sounds All Rights Reserved | 3 | 2 gaps found |
| Fold-in steps, tests CSIX-01 to CSIX-09 | 4, 8 | drafted |

## 1. Overview

Create 6 is mostly one big system: items are packed into cardboard packages, sent by address over chain conveyors, belts
and trains, and ordered from a stock network. The rest is quality-of-life work on existing blocks and a rewrite of the
rendering, networking and registration layers.

**Facts**

| Field | Value |
|---|---|
| New blocks (57) | package logistics 8: chain conveyor, packager, re-packager, package frogport, stock link, stock ticker, redstone requester, factory gauge; postboxes 16; table cloths 19 (16 dyed, andesite, brass, copper); windows 8 (industrial iron, weathered iron, bamboo, cherry, each with a pane); weathered iron, cardboard and bound cardboard blocks 3; desk bell, item hatch, pulse timer 3 |
| New items (12) | cardboard, pulp, transmitter, cardboard sword, 4 cardboard armor pieces, package (with rare looks), package filter, shopping list |
| Removed or renamed ids | none; 0.5.1 ids all still exist |
| Mechanics on old blocks | section 2 |
| Recipes | 40 deployer waxing recipes exist in both; new: 45 deoxidizing and 60 wax removal recipes (70 of the 105 are for blocks 1.19.2 has), chain from zinc, book, item frame and name tag with cardboard, item copying, compat recipes for mods the pack lacks |
| Art | 1,293 textures against 1,053: 254 new, 103 changed on the same path, 64 of those already copied by plan R25 to R31 |
| Models | 167 that differ in content on the same path: 92 already overridden in `kubejs/assets/create`, 75 not |
| Advancements | the pack drops all advancements |

## 2. Content against the pack

Columns: **Size** S under 200 lines, M 200 to 2,000, L more. "Pack" names what already does the job.

### 2.1 Recommended: port

| # | Content | What it does | Pack | Size and work |
|---|---|---|---|---|
| P1 | **Train map** | Draws tracks, stations, signals and live trains on Xaero's World Map and the FTB Chunks map, with a toggle, train tooltips and route state | Both maps are installed and neither shows trains. Steam 'n' Rails has this for JourneyMap only, which is not installed | M, about 1,600 lines without the JourneyMap part. Needs `PoseStack` drawing instead of `GuiGraphics`, the 1.19.2 Xaero and FTB classes as mixin targets, 0.5.1's train graph. 1 sprite sheet (art, section 3) |
| P2 | **Wrench menu** | Hold a key with the wrench to pick a block's facing or axis from a ring of previews | None | M, 474 lines, client screen and 1 packet. No art of its own |
| P3 | **Item copying** | A written clipboard, filter or train schedule crafted with blank ones copies onto them | None | S, 113 lines plus a copy rule per item (tags instead of data components) |
| P4 | **Spout uses** | A spout fills cauldrons, wets farmland (100 mB water) and turns dirt, coarse or rooted dirt into mud (250 mB water) | None | S, script only: KubeJS Create 1902 has a special spout handler event; no Java if it covers all three (check first) |
| P5 | **Deployer scraping** | A deployer with an axe takes wax or one oxidation stage off copper items on belts and depots | Deployers already do this to placed blocks (Creative Oxidation reads the same right-click), not to items. The 40 waxing recipes exist | S, data: 70 recipes through `NCH`, keeping the axe. Staged Creative Oxidation items would be an extension by the owner's word |

### 2.2 Ask: useful, but a matter of taste

| # | Content | What it does | Pack | Size and work |
|---|---|---|---|---|
| A1 | **Item hatch** | A hatch on any inventory: right-click puts in the held stack, sneak right-click the whole inventory except the hotbar, with a filter | No block does it; Quark and Sophisticated Backpacks have a similar button inside the screen | M, 265 lines; 4 textures, 1 sound |
| A2 | **Cardboard stealth** | Sneaking in a full cardboard set makes a box: mobs stop seeing and targeting the wearer. The cardboard sword only knocks back | Dustrial Decor's cardboard armor exists without the effect | M, about 260 lines for the armor as behavior on the existing set; sword 160 lines and new art |
| A3 | **Computer peripherals** | ComputerCraft control of creative motor, nixie tube, train signal, sticker and track observer; events for passing trains, signal and speed changes | CC: Tweaked, CC:C Bridge and 0.5.1's 6 peripherals do not cover them | M, 438 lines plus events; no art |
| A4 | **Iron windows** | Industrial iron window and pane; weathered iron block, window and pane (fan washing turns industrial into weathered) | Create's ornate iron window; many other windows. "Weathered Iron" is also Immersive Weathering's rust stage name in the pack | S, connected-texture blocks; 16 textures. Weathered set needs another name |
| A5 | **Remaining Create 6 looks** | Same blocks, newer art: sheets (brass, copper, gold, iron, lapis, sturdy, obsidian), item vault, basin, contraption controls, train controls, rope pulley, wood windows, potato cannon, linked controller; 39 textures and 75 models, 20 of the models only in how the item sits in the hand or slot | Copper set already moved (R25, R26, R29, R31) | S per family, copies as KubeJS assets, as R41. Screens cannot be copied: layouts changed |

### 2.3 Skip

| Content | Why |
|---|---|
| **Package logistics** (packager, re-packager, frogport, postboxes, package filter, chain conveyor, stock link and ticker, redstone requester, factory gauge, shopping list, train package orders) | L: 124 files, 18,662 lines, plus 3,264 lines of ponder scenes and about 120 textures. It is one system: the conveyor, frogport and postbox carry only packages. Item networks exist in Applied Energistics 2, Pretty Pipes and PneumaticCraft, shops in Lightman's Currency, delivery packages in Wares. |
| Chain conveyor alone | Moves only packages and riders; without packages it is a zip line that also passes rotation, which Encased Chain Drives and belts do already |
| Table cloths (19) | Handcrafted sheets in 16 colors already lie on its tables. Create 6 cloths also cover plain blocks and work as shop counters, but the shop needs the stock ticker |
| Pulse timer | Project Red's Timer gate is the same block; 0.5.1 has the pulse repeater and extender |
| Desk bell | Another Furniture's Service Bell rings and gives a redstone signal too |
| Threshold switch by items, stacks or buckets | Replaces the screen and saved settings of a placed block |
| Depot, toolbox and dispenser storage on contraptions | Part of a 1,205 line storage rewrite inside the contraption core. 0.5.1 already moves chests, barrels, shulker boxes and vaults and opens them while moving |
| Contraption size limit on pickup | Guards against the 2 MB packet limit, which Packet Fixer raises |
| Drill cobblestone cache, recipe lookup tree | Server speed only (162 and 439 lines). Profile first: no pack profile names either. The lookup tree could pay with 33,000 recipes |
| Deployers no longer anger bees | Changes the pack's bee balance; one mixin if wanted |
| Potato cannon fish, pufferfish, suspicious stew | Fish could be a data file; the other two need new hit effects |
| Create hats for more mobs, rare package looks | Cosmetic, tied to stock keepers and packages |
| Chain from zinc; book, frame and name tag with cardboard | Recipe choices; the pack sets its own |
| Ore layers, compat recipes, data maps, public API, Flywheel 1 visuals, ponder library | No player content, or for mods the pack lacks |
| Harvester, plough, roller, elevator | No new behavior seen in class names and registration; changed numbers and small fixes inside existing classes were not compared |

### 2.4 Already in the pack (no work)

| Create 6 | Pack |
|---|---|
| Transmitter | `creativeengineering:transmitter`: same role (redstone link, display link); its texture is a byte-identical copy of Create 6's |
| Cardboard, cardboard block, armor | `dustrial_decor:cardboard` (the one cardboard item, owner, 2026-11-29; `merges/materials #1`) and its blocks and armor. Create 6's pulp step (4 bamboo, sugar cane or saplings and water, mixed, then pressed) could feed the longer cardboard chain of `metal-and-materials #1` |
| Bamboo and cherry windows | Every Compat makes them for Quark's bamboo and Vinery's cherry planks |
| Copper table cloth | An upstream Create: Oxidized target the pack lacks; not needed while table cloths are skipped |

## 3. License, ids and format

**License** (`LICENSE.md_create-1.21.1` in the donor folder). All Rights Reserved covers "any files under
`./src/main/resources/assets/`"; everything else is MIT. So Java, recipes and tags may be forked with the MIT notice.
Textures, sounds and hand-made models are reserved. Models made by the data generator sit outside that folder upstream, so they read
as MIT, but the jar does not show which is which: treat all assets as reserved. 0.5.1's license is plain MIT for the
whole mod, so 0.5.1 art is free to use.

**Route per pick.** Code: fork in an own jar, notice kept, our files GPL-3.0-only. Art: exact copies only for what the
owner names, each with a `sources.csv` row, as R25, R41 and R46 already do. P2 to P5 and A3 need no reserved art, P1 one sprite sheet.

Two gaps in today's records:

- **L1.** The release skill's license checklist names Design n' Decor, Creative Elements and Create Deco art, but not the
  Create 6.0.10 art: 74 PNGs in the pack are exact copies (72 in `kubejs/assets/create`, the copper ingot, the transmitter).
- **L2.** The transmitter texture has only a `ledger.csv` row, no `sources.csv` row naming the reserved license.

**Ids.** The `create` namespace belongs to Create's jar, so a backported block or item takes the id of the jar that
ships it (rule of 2026-11-09), as `creativeengineering:transmitter` does, with a key in `item_dict.js`. This departs from the `port` skill's
"keep upstream ids", which assumes the port owns the mod id. Recommended home: a Creative Engineering member for P1 to P3 and A1 to
A3; scripts for P4 and P5 in Creative Engineering's KubeJS tree.

**Format changes, 1.21.1 NeoForge to 1.19.2 Forge**

| Create 6 | 1.19.2 and Create 0.5.1 |
|---|---|
| Data components, `StreamCodec` packets | item NBT tags; `SimpleChannel` packets with buffer read and write |
| `GuiGraphics` | `PoseStack` with `GuiComponent` |
| Catnip (`net.createmod.catnip`) and Ponder libraries | 0.5.1 `foundation.utility` and `foundation.ponder`; done once already for Power Grid ([power_grid.md](power_grid.md) 3.6) |
| Flywheel 1 visuals (`dev.engine_room`) | drop: use the block entity renderer, or Flywheel 0.6 instances |
| NeoForge block capabilities | `LazyOptional` from `getCapability` |
| `SimpleRegistry` behavior registration | 0.5.1 `AllMovementBehaviours`, `AllInteractionBehaviours`, `BlockSpoutingBehaviour` |
| Folders `recipe`, `loot_table`, `tags/item`; `c:` tags; result `id` | `recipes`, `loot_tables`, `tags/items`; `forge:` tags; result `item` |
| Sized and fluid ingredient objects | 0.5.1 recipe JSON through `NCH` |
| Model loader `neoforge:` and `render_type` | `forge:`; check layers against 0.5.1's code (`mod-integration #205` is such a case) |

## 4. Fold-in, in build order (for whatever is picked)

1. Dumps: the item and name dump is from 2026-10-20; run `/dumpall` before new ids are added
   ([dumpall-refresh-workflow](agent_notes/dumpall-refresh-workflow.md)).
2. One TODO row per pick; P1 gets its own plan if it goes past one session.
3. P4 and P5 scripts: `NCH` deploying with the axe kept, spout handler; P5 must match the copper families `aging.js`
   uses, so one list serves both.
4. P3, P2, P1 in that order (small to large), each with a config switch. Client code stays out of the server path.
5. Ids in `item_dict.js` and the block dict, tags through `global.tags`, only for A1 and A4.
6. Recipes by pack rules: cardboard is `dustrial_decor:cardboard`; transmitter is the pack's.
7. JEI: deployer recipes show in Create's category; copied items get an information line. WTHIT, block audit
   (mineable tags, BlockRunner, Item Physic) for new blocks only.
8. Art copies with `sources.csv` rows and an entry on the release license checklist (also closes L1 and L2).
9. `mod_sides.md`, changelog bullet per pick, writeup section in [creative_engineering.md](creative_engineering.md).

None for: loot, worldgen, entities, potions, effects, food, crops, trades, seasons, cans (no such content in the picks).
Order: 1 before 5; 3 before 4 gives visible results first.

## 5. Decisions for the owner

Options and answers: [plan_creative_oxidation_decisions.md](old_plans_need_execute/plan_creative_oxidation_decisions.md), heading O7.

| # | Question | Recommendation | Default if not answered |
|---|---|---|---|
| D16 | Which small parts to build (P1 to P5, A1 to A3) | P1 to P5 | nothing built |
| D17 | Package logistics | skip | skipped |
| D18 | Iron windows as decor (A4) | skip | skipped |
| D19 | Remaining Create 6 looks (A5) | keep 0.5.1 | 0.5.1 art stays |

## 6. File map (planned)

Nothing exists yet. Planned: a member under `development/creativeEngineering/members/` (P1 to P3, A1 to A3); scripts beside
`kubejs/data/creativeengineering/kubejs/creativeoxidation/aging.js` (P5) and in Creative Engineering's startup scripts (P4).

## 7. Offline checks (once built)

- Recipe JSON of P5 through the headless `NCH` harness (`tools/test_nch_blueprint.sh` pattern): 70 recipes, axe kept.
- P3 copy rules in a plain Java harness: blank target, written target, mixed items, 9 slots.
- `python3 tools/check_all.py --fast --changed`.

## 8. In-game test suite (drafted)

- [ ] **CSIX-01 Train map:** open Xaero's World Map near a running train -> tracks, stations and the moving train show; the toggle hides them.
- [ ] **CSIX-02 FTB map:** the same on the FTB Chunks map -> the same drawing, no double tooltips.
- [ ] **CSIX-03 Wrench menu:** hold the menu key on a shaft, a hopper and a vanilla stone block -> ring of facings for the first two, nothing on stone; the pick turns the block.
- [ ] **CSIX-04 Claims:** use the wrench menu in another team's claim -> the block does not turn.
- [ ] **CSIX-05 Item copying:** craft a written clipboard with 2 blank ones -> 3 written clipboards; the same for a list filter and a train schedule.
- [ ] **CSIX-06 Spout on farmland:** water spout above dry farmland -> moisture rises, 100 mB per step.
- [ ] **CSIX-07 Spout on cauldron and dirt:** water spout above an empty cauldron, then dirt -> the cauldron fills; dirt becomes mud for 250 mB.
- [ ] **CSIX-08 Deployer scraping:** a deployer with an axe over a depot with Waxed Weathered Copper -> Weathered, then Exposed, then plain Copper; the axe stays.
- [ ] **CSIX-09 Performance:** the perf suite with trains running, map closed -> no measurable cost from the train map.

## 9. History

- 2026-12-16: investigation written, nothing built (`mod-integration #171`).
