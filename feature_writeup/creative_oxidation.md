<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Oxidation (Creative Engineering member `creativeoxidation`)

Written 2026-11-25, updated 2026-12-11 at plan finish (plan [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md), phases P0-P10 built; report on the
upstream mod: [create_oxidized.md](create_oxidized.md)). Member of the Creative Engineering bundle
([creative_engineering.md](creative_engineering.md)): project `:creativeOxidation`, directory
`development/creativeEngineering/members/creativeoxidation`, nested jar `creativeoxidation-1.0.0-ce-19.2-06`, package
`com.SaintAlfonzo.creativeoxidation`. Port of Create: Oxidized `createoxidized` 1.0.0 (MIT, Mr.Mulle; notice
`NOTICE-upstream-MIT.txt` in the jar), our files GPL-3.0-only. The old `create_oxidized` 0.1.1 jar is gone
(`jar_archive/displaced/`). Test prefix `OXD-`. Status words, jars and install state: [README.md](README.md) and the
generated block below.

## 0. At a glance

| Part | Where | Status |
|---|---|---|
| Target blocks (38, the copper cauldron included) and items (36), properties only on those ids | section 1 | built |
| Aging, wax, scrape, lightning, soap, item stage | section 2 | built |
| Recipes (339, in `aging.js`) | section 3 | built |
| Aged lamp light (R22, R34) | section 2 | built |
| Item settings `[items]`: what breaking keeps, water aging, JEI, creative tab (R51, R67) | section 1 | built |
| Pick block keeps stage and wax; "Oxidizes" and "Rusts" lines; staged WTHIT icon (R57) | section 2 | built |
| Copper gear: hits poison by stage, waxed never (Creative Equipment, R65, R66) | section 2 | built |
| Iron: Old iron door and trapdoor, Quark rusty plates gone (R62 to R64) | section 3 | built |
| Create 6, Create Deco 2.1.3, Design n' Decor 2.2b clean art; one copper nugget (R25 to R32, R37 to R44) | section 5 | built |
| Oxidized Test world type (Creative Devtools, R23) | section 6 | built |
| JEI: subtype interpreter, world rows, Oxidized Copper family | section 4 | built, needs game to regenerate |
| WTHIT stage line (R14, plan P8c) | section 2 | built |
| Quad cache bound and stage kept across Create pipe swaps (P5, B3, B4) | section 2, section 5 | built |
| Copper cauldron: capacity and leak by stage, wax, scrape (R69, R82, R89; `blocks/new #16`) | 2.1 | built, in test |
| Copper Coating and Oxidizer sprays (R80; `mod-integration #226`) | 2.1 | built, in test |
| Wax icon in the corner of every waxed item (R70, R83; `interface #31`) | 2.1 | built, in test |
| JEI: stages beside the clean item, waxed copper hidden, fan washing for 23 more copper families (R78, R84; `jei-ordering #12`) | 2.1 | built, SQ-OXD-28 PASS |
| Spouts and deployers on copper (`mod-integration #221`, `#222`) | 2.1 | built, in test |
| Tests OXD-01 to OXD-33 | section 6 | per test |

## 1. What it adds

No new ids. Two blockstate properties, `creativeoxidation_stage` (unaffected, exposed, weathered, oxidized) and
`creativeoxidation_waxed`, exist only on the exact target block ids (upstream put them on 48 classes including vanilla
iron bars and doors; that is fixed, B1). A block that is not a target carries no property and keeps its own random
ticking (B2). The check "does this state carry the properties" that gates random ticking, aging and the lamp light is
cached per block state in a mixin field on `BlockStateBase` instead of being computed on every random tick
(`performance-and-server #24`). Item variants are NBT on the existing items (`CreativeOxidationStage`, `CreativeOxidationWaxed`); a plain
item has neither tag.

**Targets: 37 blocks, 35 items** (list and order: `OxidationTargets.ORDERED_BLOCK_IDS`). Create (18): copper casing,
fluid pipe, encased fluid pipe, glass fluid pipe, mechanical pump, smart fluid pipe, fluid valve, copper valve handle,
fluid tank, hose pulley, item drain, spout, portable fluid interface, steam engine, copper ladder, copper bars, copper
scaffolding, copper door. Create Deco (13): the four colored copper lamps, copper bars, bars overlay, catwalk, catwalk
stairs, hull, mesh fence, sheet metal, support, locked copper door. Design n' Decor (6): copper boiler, bolt, catwalk, floodlight (R27, R44), copper
large chain and copper light; the large boiler and the other Design n' Decor copper blocks stay plain. Items: glass and
encased fluid pipes have no item of their own (they drop the fluid pipe item), so 35. History: the Decorative Copper
Coin and Coinstack aged until 2026-12-16 and never do now (R50, `mod-integration #207`; an aged coin from before keeps
an unused data key and reads as a plain coin); R18 cut Design n' Decor to two blocks, R27 added four back with Design
n' Decor 2.2b art.

**Config** `config/creativeoxidation-common.toml`: `oxidation.enabled` (true), `oxidation.speedFactor` (1.0, 0 to 100)
and section `[items]` (R51, R67; it replaced `breakDrops`, `mod-integration #216`):

| Key | Default | Meaning |
|---|---|---|
| `breakKeeps` | `STAGE` | what a block broken without Silk Touch keeps on its item: `NOTHING`, `STAGE`, `STAGE_AND_WAX` |
| `silkTouchKeeps` | `STAGE_AND_WAX` | the same with Silk Touch |
| `waterAging` | true | spout and fan age the staged items; needs `/reload` |
| `jei` | `UNWAXED` | variants JEI lists: `NONE`, `UNWAXED`, `ALL` |
| `creativeTab` | false | the Creative Oxidation tab with every variant |

Blocks in the world age, wax and scrape whatever these say.

## 2. Interactions

| Interaction | Result |
|---|---|
| Random tick | vanilla copper chance and neighbor rule scaled by `speedFactor`; a younger neighbor blocks aging; waxed never ages |
| Honeycomb | waxes (one honeycomb, not in creative) |
| Axe (any item with the axe scrape action) | wax off first, then one stage back, 1 durability |
| Immersive Weathering steel wool | same as an axe (R6) |
| Lightning on a rod or copper | anchor block reset to unaffected, 3 to 5 walks of 1 to 8 steps, one stage each |
| Supplementaries soap | removes wax and all oxidation (R9); hook is HEAD of `tryWashWithInterface`, gated to Supplementaries 1.19.2-2.4.20 |
| Spout (250 mB water) and fan washing | one stage per use, waxed not accepted (R2) |
| Break | by hand or tool the drop keeps its stage and loses its wax, Silk Touch keeps both (`[items]`); placing restores what the item has, both door halves |
| Pick block (creative) | the item has the block's stage and wax (`PickBlockMixin`, R49, `mod-integration #203`) |
| Item tooltip | gray "Oxidizes" on copper that ages, "Rusts" on iron that ages, none on waxed (`client/OxidationTooltip`, R57; [tooltips.md](tooltips.md)) |
| Hit with an aged copper tool | Creative Equipment: Poison I by stage, exposed 10% for 2 s, weathered 20% for 3 s, oxidized 30% for 4 s; waxed and clean never. Waxed gear never poisons its holder either (`effect/CopperPoisoningHandler`, config `[copper_poisoning]`, R65, R66, `potions/effects #21`) |
| Light | the 4 Create Deco cage lamps and the Design n' Decor copper light give clean light x 15, 12, 8, 4 over 15 by stage, rounded; waxed keeps its stage's level (R22, R34; hook on `BlockStateBase.getLightEmission`) |
| Looking at a block (WTHIT) | "Oxidation: Waxed Weathered" on a staged or waxed block, no line on a plain one, and the block's icon in its stage (`compat/wthit/OxidationWthit`, the member's own `waila_plugins.json`) |
| Name | computed from the stage on display, no stored name; an anvil rename shows (R3) |
| Crafting and machines | staged and waxed items count as the plain item (R15); only the member's own aging recipes match the stage (R10) |

Stage and wax carry across contraptions and schematics (OXD-11). Create rebuilds a pipe from a
default state when it is wrenched to glass, encased or opened again; `ConversionStage` carries stage and wax across,
hooked on `FluidTransportBehaviour.cacheFlows` and `loadFlows`, which Create calls around each of those swaps (B4). A
tank that becomes a boiler keeps its block, so nothing is needed there.

### 2.1 Phase O8 (built 2026-12-17; rulings R76 to R91, defaults D21 to D50)

Brief: [oxidation_2026-12-17.md](briefs/oxidation_2026-12-17.md). Defaults are agent defaults of 2026-12-17 and stay open in the
[decisions](old_plans_need_execute/plan_creative_oxidation_decisions.md).

- **Copper cauldron** (`creativeoxidation:copper_cauldron`, the mod's first own block; `blocks/new #16`): holds water, lava or powder snow.
  Clean and exposed hold 3 levels, weathered 2, oxidized 1, waxed always 3; too much water is lost at a stage change. Unwaxed
  weathered and oxidized cauldrons leak water (about one level in 5 minutes and in 2); lava, powder snow and waxed ones never.
  Ages, takes wax and scrapes like the other staged blocks; drops with its stage; vanilla shape with 7 copper ingots; Create spouts
  fill it (water 250 mB a level, lava 1000 mB into an empty one); a bucket takes water out only at 3 levels (D23, D38, D39).
- **Sprays** (`mod-integration #226`): Copper Coating Spray waxes and Oxidizer Spray ages copper one stage, by right-click, or from the
  off hand while placing; 128 uses each (`[items] coatingUses`, `oxidizerUses`), a glass bottle back at the last use, nothing spent
  where nothing happens, both door halves, a deployer keeps the bottle. They work on all copper with waxed and aged twins found by id,
  never iron (D40). Two heated Create mixing and two filling recipes make them (Copper Coating Mixture: 3 honeycomb, slime ball;
  Oxidizer Mixture: 3 spider eyes, copper ingot; 250 mB each); no crafting recipe (D29). Art and sound are exact copies from
  Create: Waxed Up (MIT).
- **Wax icon** (`interface #31`): a small honeycomb top left on every waxed item of any mod, iron and salt included (D26); client switch
  `waxIcon`, on.
- **JEI** (`jei-ordering #12`): the aged stages of staged items and of 23 more copper families (Everything Copper, Metal Fences, Twigs,
  Architect's Palette, Dramatic Doors) sit behind their clean item; waxed copper is hidden, waxed iron stays (D27). The 23 families
  have fan washing now, one stage per wash (69 recipes). [jei_ordering.md](jei_ordering.md) 12.8.
- **Spouts and deployers** (`mod-integration #221`, `#222`): see [create_6.md](create_6.md) 8.1.
- **Copper shield** ages, waxes and scrapes: [shields.md](shields.md) 3.1.

## 3. Recipes (339, `kubejs/data/creativeengineering/kubejs/creativeoxidation/aging.js`)

| Group | Count | Notes |
|---|---|---|
| Old-jar spout recipes | 30 | copper block, cut copper block, slab, stairs, Create shingles and tiles block, slab, stairs; 250 mB water, one stage |
| Copper Splashing (fan) | 33 | moved from `feature_ports.js`; ids now `creativeoxidation:createsplashing/` (were `creativecompat:`) |
| Staged blocks | 210 | 35 items x 3 stages x spout and fan (none with `waterAging` off); ids `staged/<namespace>/<path>_<stage>`; ingredient type `creativeoxidation:staged` {item, stage, waxed}; unaffected matches only items without a stage tag |
| Iron rusting | 66 | IW chain base, exposed, weathered, rusted for cut iron (and slab, stairs, Quark vertical slab), plate iron (same), vanilla iron bars, iron door, iron trapdoor; 33 x spout and fan; vertical slabs guarded by `global.has` |

The iron door and trapdoor have no washing recipe of the pack's own any more; their exposed, weathered and rusted stages
each craft into Dustrial Decor's door or trapdoor by hand (`misc_metal_crafts.js`, R62, `mod-integration #62`). Those
blocks never age, so every Dustrial Decor rusty block and the Dramatic Doors built from them are named Old, and Quark's
rusty iron plate (block, slab, stairs, vertical slab) is removed (R63, R64, `mod-integration #106`). Cut and plate iron
have no hand-craft to them.

`NCH.createFilling` and `createSplashing` route raw ingredient objects and NBT results through `e.custom`
(`_createNbtRoute`), because kubejs-create takes neither.

## 4. JEI

- Subtype interpreter (`compat/jei/OxidationJEI`, JEI optional) on stage and wax for every target item; clean, exposed,
  weathered and oxidized are listed, waxed ones not (`[items] jei`, R56).
- World rows: `OxidationRules.transitions()` is the one source (honeycomb 4, scrape 7, lightning 3, soap 7);
  `OxidationJeiData.dump()` writes it, Creative Devtools' `WorldJeiToolPairs` reads it by reflection as section
  `creativeoxidation`; `tools/jei_world/common.py`, `tab_tools.py` (Waxing and Scraping, Soap Washing) and
  `tab_weathering.py` (Lightning Conversion) render it: 28 rows, one per state change across all items (not per block).
- Order tree: plain items keep their place; every staged or waxed variant sits in the "Oxidized Copper" family
  (`oxidized_copper`: block order, then exposed, weathered, oxidized, then waxed) through NBT-aware `nbt` tree entries
  ([jei_ordering.md](jei_ordering.md) 12.7).
- Spout and fan recipes show in Create's own JEI categories.

## 5. Art and files

Upstream PNGs (3 stages x 62 sprites), copied unchanged except the 24 of the eight pipe sprites, whose interior color is
darkened (`palette_swap.py --val-shift -0.15`, R60, `mod-integration #204`), under `assets/creativeoxidation/textures/`, manifest
`oxidizable_textures.txt`, 18 staged partial models for Create 0.5.1's texture keys, rows in
`texture_sources/sources.csv` (copy). `OxidationClient` adds every staged PNG to the atlas on `TextureStitchEvent.Pre`
(1.19.2 stitches only sprites a model names). Staged quads are cached by sprite, UVs and stage
(`QuadUvCache`, at most 16,384 entries), since Create's connected textures clone their quads on every chunk rebuild
(B3). Clean art (R25, R26, R29, R31): exact upstream copies as KubeJS assets, a texture where its pixels differ from the
pack's and a model where it differs (R41): Create 6.0.10 for every Create copper target and the copper backtank, steam
whistle, copper shingles and tiles, cam linkage, drain top, creative fluid tank, copper ingot, Create's copper nugget
and crushed raw copper (fluid machine renames and extras R42; ingot placement R37); Create Deco 2.1.3 for the Create
Deco family (R40, R43); Design n' Decor 2.2b art and models on the pack's Design n' Decor 0.4 blocks
(R44). Open aged Create copper doors draw staged fold
partials (`SlidingDoorRendererMixin`, `mod-integration #152`). One copper nugget (R32, R38, `metal-and-materials #2`):
Create's; Immersive Engineering's and Everything Copper's are unified away. The merged nugget stays inedible
(D6, owner, 2026-12-13; SQ-OXD-19). Renders:
`renders/oxidation_compare/`. Offline checks: `tools/test_creative_oxidation.sh` (95 checks),
`tools/test_nch_blueprint.sh` (17, Rhino run of `aging.js` on the real NCH).

Licenses: Create 6 art is a donor source, never shipped from the jar (R46). The Design n' Decor 2.2b art and models
under `kubejs/assets/design_decor/` (6 textures, 20 models, 1 blockstate) are all rights reserved upstream (code MIT);
the art stays (R48, owner, 2026-12-13) and is on the release skill's license checklist, status `confirm` in
`texture_sources/sources.csv` (`mod-integration #172`). Create Deco 2.1.3 art is exact copies only and on the same
checklist (R46, R49, `mod-integration #170`).

## 6. Tests

UI checks (CQ-OXD) are also in [user_checks.md](testing/user_checks.md). Fresh worlds only (P2 changed the state ids of the targets). Set `speedFactor` 100 for the aging
tests.

- [ ] **OXD-01 Aging:** place a Fluid Pipe and Copper Casing in the open, wait ~2 minutes -> both step through
  exposed, weathered, oxidized; textures change each stage, same pace as before the per-state property cache
  (`performance-and-server #24`). (SQ-OXD-01)
- [ ] **OXD-02 Waxing:** right-click an exposed Fluid Tank with a honeycomb -> one honeycomb used, wax particles; it
  stays exposed. (SQ-OXD-02)
- [ ] **OXD-03 Scraping:** right-click a waxed weathered Spout with an axe -> wax off, again -> exposed; the axe loses
  1 durability each time; steel wool does the same. (SQ-OXD-03)
- [ ] **OXD-04 Lightning:** lightning on a rod on top of an oxidized pipe line -> the pipe under the rod is
  unaffected, a few nearby pipes step back. (SQ-OXD-04)
- [ ] **OXD-05 Item stage:** break a waxed weathered Mechanical Pump -> drop "Weathered Mechanical Pump"; with Silk Touch
  "Waxed Weathered Mechanical Pump"; place it -> same stage and wax. (SQ-OXD-06, -06S)
- [ ] **OXD-06 Door halves:** place an oxidized Copper Door item -> both halves oxidized. (SQ-OXD-06)
- [ ] **OXD-07 Partial models:** oxidized Steam Engine on a boiler, Fluid Valve, Copper Valve Handle, Portable Fluid
  Interface, and the two Design n' Decor blocks -> all parts show the oxidized texture. (CQ-OXD-01)
- [ ] **OXD-08 Unrelated blocks:** a glass pane, iron bars, an oak door and an Andesite Casing carry no
  `creativeoxidation_*` property (B1); a mod door that random-ticks still does (B2). (SQ-OXD-07, -08)
- [ ] **OXD-09 Quad cache:** fly over a 32x32 copper casing and tank build for 5 minutes with F3 memory -> heap
  settles (B3). (SQ-OXD-09)
- [ ] **OXD-10 Conversions:** wrench an oxidized Fluid Pipe to glass and back, encase it, wrench the casing off, make a
  weathered tank into a boiler; repeat with a waxed pipe -> stage and wax are kept each time (B4). (SQ-OXD-10)
- [ ] **OXD-11 Contraption and schematic:** move a weathered Fluid Tank on a contraption, print a schematic of waxed
  pipes -> stages kept. (SQ-OXD-11)
- [ ] **OXD-12 Server and client:** dedicated server plus client join -> no state-id mismatch, staged blocks render.
  (SQ-OXD-15)
- [ ] **OXD-13 Machines:** a plain pipe by spout and fan -> exposed; weathered -> oxidized; waxed and staged items not
  taken by the plain recipe; the 30 old-jar recipes and Copper Splashing work; cut iron and an iron door rust one
  stage. (SQ-OXD-12 to -14)
- SQ-OXD-14 FAIL 2026-12-01 (r1130w2): iron door through the fan lane gives dustrial_decor:rusty_iron_door, not exposed_iron_door (pack recipe iron_door_to_rusty_iron_door_by_splashing takes the same input) (TODO `mod-integration #34`)
- [ ] **OXD-14 JEI:** Waxing and Scraping, Lightning Conversion and Soap Washing show staged rows; each
  block listed clean, exposed, weathered and oxidized, no waxed one. (CQ-OXD-03, -55)
- [ ] **OXD-15 Recipes use plain:** a weathered waxed Fluid Pipe and an oxidized Copper Casing in their crafting and
  Create recipes work like plain items (R15). (SQ-OXD-16)
- [ ] **OXD-16 Look-at line:** look at each stage and a waxed Copper Casing -> WTHIT shows "Oxidation: Exposed" (then
  Weathered, Oxidized, Waxed, Waxed Exposed); a plain one shows no line. (CQ-OXD-05)
- [ ] **OXD-17 Clean and aged art:** each family at clean and every stage shows the newest upstream art and models
  (Create 6, Create Deco 2.1.3, Design n' Decor 2.2b), an open aged copper door has no
  plain panels. (CQ-OXD-48 to -51, CQ-OXD-27)
- [ ] **OXD-18 Lamp light:** a Create Deco cage lamp and the Design n' Decor copper light at each stage, and one waxed
  -> clean light x 15, 12, 8, 4 over 15 (rounded), waxed keeps its stage's level. (`mod-integration #153`)
- [ ] **OXD-19 Item settings:** `breakKeeps` NOTHING drops plain items; `waterAging` false removes the staged spout and fan
  recipes and keeps the vanilla copper ones. (SQ-OXD-24, `mod-integration #216`)
- [x] **OXD-20 Oxidized Test world:** a dedicated server with `level-type=creativedevtools\:oxidized_test` and a fresh
  world, Creative Devtools and Creative Engineering loaded -> log `[oxidizedtest] Oxidized Test built: 49 lines`;
  `kubejs/exported/oxidized_test_report.json` lists 49 lines (38 copper, 11 iron) and no `skipped`; for each line, `forceload add` its box
  (`x1 z1 x2 z2`) and `/cdevtest count x1 y z1 x2 y z2 ID` gives its `total`; each set box (x from `x1 + set index *
  (set_width + 4)`, `set_width` wide) counts its `per_set` value; `randomTickSpeed` is 0; the plain count equals each
  of the other six; an iron line names the block of each set in `set_ids`. Doors stand as pairs and no state is
  waterlogged. A dev client lists the world type "Oxidized Test". (SQ-OXD-20 PASS 2026-12-17, r1219b; `generators-and-tests #66`, `#76`, `#77`,
  `#79`)
- [ ] **OXD-21 Pipe interiors:** look into open pipe ends, a pump, a valve, a portable fluid interface and a hose pulley at
  every stage -> the inside is dark, not green. (CQ-OXD-52)
- [ ] **OXD-22 Pick block and look-at icon:** middle-click a waxed weathered pipe in creative -> that item, stage and wax;
  the look-at panel's icon is the weathered pipe. (CQ-OXD-53)
- [ ] **OXD-23 Tooltips:** Copper Casing and Copper Block read "Oxidizes", Iron Door and Cut Iron "Rusts", waxed ones
  neither. (CQ-OXD-54)
- [ ] **OXD-24 Copper hits:** hit a cow with an oxidized copper sword -> poisoned in about 3 of 10 hits for 4 s; a waxed or
  clean sword never poisons. (SQ-OXD-23, CQ-OXD-54)
- [ ] **OXD-25 Old iron:** an exposed, a weathered and a rusted iron door each craft into an Old Iron Door, the trapdoor
  the same; both wash one stage on a fan lane; JEI finds no Rusty Iron Plate. (SQ-OXD-14, -22, CQ-OXD-55)

- [x] **OXD-26 Copper cauldron stages:** fill a copper cauldron with water at each stage -> 3 levels clean and exposed, 2 weathered, 1
  oxidized, 3 waxed at any stage; lava and powder snow fill it fully. (SQ-OXD-25 PASS 2026-12-17, r1219c)
- [x] **OXD-27 Cauldron leak:** unwaxed weathered -> about one level lost in 5 minutes, oxidized in 2; waxed and lava never. (SQ-OXD-26 PASS, r1219b)
- [x] **OXD-28 Cauldron wax, scrape, drop:** honeycomb waxes, an axe scrapes, breaking drops the item with its stage, the recipe
  gives one, it is in `minecraft:cauldrons`. (SQ-OXD-27 PASS, r1219b)
- [ ] **OXD-29 Cauldron look:** four stages, water height, lava and powder snow, item in the hand, look-at tooltip. Owner look.
  (CQ-OXD-56, agent reading: every stage matches the copper block beside it, tooltip "Level 2 / 3"; pictures in [user_checks.md](testing/user_checks.md) "Looks of plan 3")
- [x] **OXD-30 Fan washing for 23 more families:** a fan lane washes an oxidized Everything Copper Chain, Twigs Copper Pillar and
  the others one stage per wash. PASS 2026-12-17 (r1219a, SQ-OXD-28, 10 checks).
- [x] **OXD-31 Sprays by hand:** Copper Coating Spray waxes, Oxidizer Spray ages one stage; nothing spent on a waxed or fully
  oxidized block; a glass bottle at the last use; off hand while placing; both door halves; a deployer keeps the bottle; the two
  mixing and two filling recipes. (SQ-OXD-29, -31 PASS r1219b, SQ-OXD-30 PASS r1219d)
- [ ] **OXD-32 Spray look:** sprite, names, recipes and fluids in JEI. Owner look, reads right: [user_checks.md](testing/user_checks.md) "Looks of plan 3". (CQ-OXD-59)
- [ ] **OXD-33 Wax icon and JEI order:** a honeycomb top left on every waxed item (hotbar, chest, JEI); stages sit behind their
  clean item and no waxed copper is listed. Owner looks, read right: [user_checks.md](testing/user_checks.md) "Looks of plan 3". (CQ-OXD-57, CQ-OXD-58)

## 7. Known limits and open items

- **Design n' Decor:** six blocks age (copper light, large chain since R18; boiler, bolt, catwalk, floodlight since
  R27); the large boiler and the other copper blocks stay plain (no upstream aged art with a matching layout).
- Large chain art is offset 2 px (upstream's link pattern sits 2 px lower; periodic, so it tiles).
- Recipes built at runtime by other mods' code were not scanned for strict-NBT ingredients (R15 check covered the
  jars, `kubejs/data`, `data/` and scripts).
- Create: Waxed Up is not in the pack; its two sprays are built into this mod (2.1), without upstream's crafting recipes and fluid buckets.

Needs the game (nothing run yet): `/dumpall` (recipe dumps still list `create_oxidized:`; display names), then
`/dumpworldjei`, then `/cdevgen jei_world` (waxing, soaping, lightning rows in `generated.json`), then a client
restart. `pack/manifest.json` regeneration is left to the owner.

### Owner looks on client captures (2026-12-28)

- CQ-OXD-56 (cauldron stages) and CQ-OXD-59 (Oxidizer Spray picture, name, tooltip) passed.
- CQ-OXD-57: the wax icon may be too big on inventory items; to be checked in game before any change (`interface #31`,
  [user_checks.md](testing/user_checks.md)).
- CQ-OXD-58 shots were not judged: taken before the JEI order was rebuilt.

## 8. History

- 2026-12-17: phase O8 built (2.1): copper cauldron, copper sprays, wax icon, JEI order and washing for 23 families, spouts and
  deployers, the Oxidized Test world holds 49 lines. All server rows PASS (r1219a to r1219d); the client rows are owner looks that read right. Also `mod-integration #206`: SQ-OXD-20 PASS.
- 2026-12-16: fixes and rulings R49 to R71 (plan phases O1 to O6): darker pipe interiors, fluid valve window, coins no
  longer age, item settings `[items]`, pick block, "Oxidizes" and "Rusts" lines, staged look-at icon, copper tool hits,
  Old iron names, iron lines in the Oxidized Test world.

- 2026-12-11: plan finished (P10): Create 6, Create Deco 2.1.3 and Design n' Decor 2.2b clean art and models (R25 to
  R27, R41 to R44), coins back as targets (R28, R39, R40), aged lamp light (R22, R34), `breakDrops` (R24, R33),
  door fold partials (`#152`), one copper nugget (R32, R38), Create 6 ingot, nugget and crushed copper (R31, R37),
  Oxidized Test world type in Creative Devtools (R23, R45).

- 2026-12-04: P5 and P8c built. The owner waived P5's live checks beforehand: Create's code shows both bugs, and
  OXD-09 and OXD-10 test the fix.
- 2026-11-25: report and plan; P0-P2 core, P3-P4 items and interactions, P6-P7 art and recipes, P8-P8b JEI built;
  P9 docs. Per-phase detail: [plan_creative_oxidation.md](old_plans_need_execute/plan_creative_oxidation.md) section 6.
