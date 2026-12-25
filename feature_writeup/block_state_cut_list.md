# Block state cut list (2026-12-09)

Row `performance-and-server #29` (ruling DF11, [plan_dated_fixes.md](plan_dated_fixes.md) 4.19; background
`pack/server #21`, [perf.md](perf.md) 11). The list is [block_state_cut_list.csv](block_state_cut_list.csv): one row
per candidate block; the owner fills the `mark` column. Nothing was removed or changed.

## 1. Totals

The pack has 764,198 block states (SQ-IPO-01, 2026-11-28). No per-block state dump exists, so `states` in the CSV
is counted from each block's blockstate JSON (property combinations, with fixed counts for stairs 80, slab 6, wall
324, fence and pane 32, fence gate 32, door 64, trapdoor 64, button 24, leaves 28, vertical slab 10). That is a
lower bound: JSONs leave out properties the models do not read (mostly `waterlogged`). Summed over every block it
gives 442,008, so real counts run about 1.7 times higher on average; the two blocks with known real counts confirm it
(Immersive Posts 29,952 real vs 15,122 counted; Every Compat about 50k in perf.md 11.2 vs 25,123 counted).
Exact counts: turn on `[debug.block_state_sync]` in `config/creativedevtools-common.toml` for one start; the
`logs/cdev_block_state_ranges_*.txt` file it writes has the real count per block.

| Category | Rows | States (JSON count) | About (x1.7) | Proposed cut: rows / states |
|---|---|---|---|---|
| every_compat | 1,047 | 25,123 | 50,000 (perf.md) | 1,047 / 25,123 |
| duplicate | 102 | 4,227 | 7,200 | 100 / 4,222 |
| redundant | 1,565 | 67,683 | 115,000 | owner (0 proposed) |
| unclear | 178 | 7,531 | 12,800 | owner (0 proposed) |
| All listed | 2,892 | 104,564 | 178,000 | 1,147 / 29,345 (about 50,000 to 55,000 real) |

Per mod, JSON states (listed / proposed cut):

| Mod | Listed | Proposed cut |
|---|---|---|
| everycomp | 25,123 | 25,123 |
| create | 13,264 | 1 |
| securitycraft | 12,752 | 0 |
| create_dd | 9,890 | 1 |
| quark | 9,504 | 26 |
| design_decor | 6,932 | 347 |
| redeco | 6,624 | 0 |
| twigs | 4,722 | 2,234 |
| createframed | 4,420 | 3 |
| immersive_weathering | 4,280 | 97 |
| architects_palette | 2,489 | 1,276 |
| upgrade_aquatic | 1,292 | 6 |
| supplementaries | 874 | 1 |

Every Compat by target module (JSON states): Architects Palette 6,832, Another Furniture 5,440, Quark 4,568,
Handcrafted 2,312, Beautify 2,176, Dramatic Doors 1,152, Decorative Blocks 1,136, Create 561, Storage Drawers 425,
Twigs 256, Lightman's Currency 145, Farmer's Delight 120.

## 2. Categories and rules

- **every_compat**: every `everycomp:` block. States counted from the target mod's oak (or spruce, birch) version
  of the same piece (`states: ref ...` in the note). Proposal cut for all.
- **duplicate**: same material and shape name in two or more mods (for example `twigs:calcite_wall` and
  `quark:calcite_wall`), building blocks only (Blockrunner surface tags brick, smooth, rough, glass, metal, wood,
  concrete, grating, decorative). `duplicate of` is the kept id: vanilla first, then the one used by structures,
  worldgen or pack code, then Create, Farmer's Delight, Quark, Immersive Weathering, Architects Palette. The look can
  differ (Quark and Architects Palette calcite bricks are different art:
  [quark_calcite_bricks.png](renders/block_cut/quark_calcite_bricks.png)), so check the sheet in the note column.
- **redundant**: families that add another variant of something the pack already has, marked `owner`:
  - SecurityCraft reinforced copies of vanilla blocks: 12,752 (they are SecurityCraft's protection feature).
  - Extra variants of vanilla stones (limestone 5,029, calcite 3,804, tuff 3,804, blackstone 3,712, stone 3,622,
    dripstone 3,398, deepslate 3,296, andesite, diorite and granite 2,882 each, basalt 2,481, netherrack 2,059,
    prismarine 2,030, sandstone 1,831, mud 1,659, end stone 848, cobblestone 823). Biggest holders: Create palette
    blocks (about 1,648 per stone), Create: Dreams & Desires (1,648 per stone), Design n' Decor (822 per stone),
    Quark (909 per stone).
  - Glass: Create Framed 4,417, Create Crystal Clear 170, Create 78, Alex's Mobs 65, Quark 17.
  - Vertical slabs: Quark 1,200, Architects Palette 640, Upgrade Aquatic 370, Clayworks 340, Immersive Weathering
    330, Dustrial Decor 90.
- **unclear**: same name in two mods, but a different design or a different material; renders below.

## 3. Unclear cases: what they look like

Each CSV row's note names its sheet (`render: renders/block_cut/<kept id>.png`): one icon per mod in the group, kept
id first, in the order of `duplicate of`. Icons come from `tools/render_recipe.py --item` (existing art only). A
magenta-black square means the renderer could not draw that item (Handcrafted furniture and Decorative Blocks thatch
use builtin renderers), not missing art in game. Recipes: the `used by` column counts the jar recipes that name the
block, by mod; a block's own crafting recipe counts there too.

| Group | Rows | Example sheet |
|---|---|---|
| AE2 quartz blocks (certus quartz, not nether quartz) | 8 | [minecraft_quartz_block.png](renders/block_cut/minecraft_quartz_block.png) |
| Tables: Twigs, Another Furniture, Handcrafted, Refurbished Decoration | 27 | [twigs_oak_table.png](renders/block_cut/twigs_oak_table.png) |
| Chairs and benches: Another Furniture, Handcrafted, Refurbished Decoration | 36 | [another_furniture_oak_chair.png](renders/block_cut/another_furniture_oak_chair.png), [another_furniture_oak_bench.png](renders/block_cut/another_furniture_oak_bench.png) |
| Stools: Quark vs Another Furniture | 16 | [quark_red_stool.png](renders/block_cut/quark_red_stool.png) |
| Lamps and sofas: Another Furniture vs Refurbished Decoration | 32 | [another_furniture_red_lamp.png](renders/block_cut/another_furniture_red_lamp.png), [another_furniture_red_sofa.png](renders/block_cut/another_furniture_red_sofa.png) |
| Pet beds: Domestication Innovation (respawn function) vs Refurbished Decoration | 16 | [domesticationinnovation_pet_bed_red.png](renders/block_cut/domesticationinnovation_pet_bed_red.png) |
| Cabinets: Farmer's Delight vs Refurbished Decoration; Abnormals Delight vs Vinery | 10 | [farmersdelight_oak_cabinet.png](renders/block_cut/farmersdelight_oak_cabinet.png), [abnormals_delight_cherry_cabinet.png](renders/block_cut/abnormals_delight_cherry_cabinet.png) |
| Side tables: Handcrafted vs Refurbished Decoration | 9 | [handcrafted_oak_side_table.png](renders/block_cut/handcrafted_oak_side_table.png) |
| Drawers: Another Furniture vs Storage Delight | 9 | [another_furniture_oak_drawer.png](renders/block_cut/another_furniture_oak_drawer.png) |
| Lattices: Refurbished Decoration vs Vinery | 7 | [redeco_oak_lattice.png](renders/block_cut/redeco_oak_lattice.png) |
| Single cases | 8 | [minecraft_barrel.png](renders/block_cut/minecraft_barrel.png), [farmersdelight_basket.png](renders/block_cut/farmersdelight_basket.png), [minecraft_flower_pot.png](renders/block_cut/minecraft_flower_pot.png), [davebuildingmod_dirt_slab.png](renders/block_cut/davebuildingmod_dirt_slab.png), [salt_salt_block.png](renders/block_cut/salt_salt_block.png), [quark_thatch.png](renders/block_cut/quark_thatch.png), [wares_cardboard_box.png](renders/block_cut/wares_cardboard_box.png) |

Duplicate sheets, for checking the proposed cuts: for example
[quark_cobblestone_bricks.png](renders/block_cut/quark_cobblestone_bricks.png),
[immersive_weathering_mossy_bricks.png](renders/block_cut/immersive_weathering_mossy_bricks.png),
[create_andesite_pillar.png](renders/block_cut/create_andesite_pillar.png),
[createdeco_brass_catwalk.png](renders/block_cut/createdeco_brass_catwalk.png),
[design_decor_arrow_up_sign.png](renders/block_cut/design_decor_arrow_up_sign.png),
[gates_iron_fence.png](renders/block_cut/gates_iron_fence.png),
[farmersdelight_potato_crate.png](renders/block_cut/farmersdelight_potato_crate.png).

## 4. What blocks a cut

`used by` lists jar recipes, structure templates (jar and pack NBT palettes), the `Structures` save, worldgen
features, loot tables other than the block's own, and pack files outside generated catalogs (`item_dict.js`,
`block_dict.js`, `surface_tags.js`, the physics family tags and `startup_scripts/todo/` lists are counted as
`catalogs`, not as use). A row with structure, worldgen or pack-code use is never proposed `cut`.

- **Worldgen:** `immersive_weathering:permafrost` (cryosol and frost patches), `twigs:silt` (silt strip),
  `immersive_weathering:cracked_mud`, `supplementaries:ashen_basalt`. Create's limestone and other palette stones
  generate too (Create's own worldgen, not in a JSON feature).
- **Structures:** `philipsruins:sandstone_tiles` (desert ruins), `twigs:blackstone_column` (bloodstone obelisk),
  `vinery:window` and `fruitsdelight`/`vinery` apple leaves (sky villages), `create:framed_glass_trapdoor` (Dynamic
  Village desert train), Farmer's Delight crates (chef houses, Farmer's Structures), `dustrial_decor:industrial_iron_block`
  (pillager prison). A cut block in a template places as air.
- **Pack code:** Creative Atmosphere `AtmosphereConfig` (snowy and stone vertical slabs, permafrost, frosty glass),
  `ItemFireBurn` (`quark:dirty_glass`), Creative Worldgen `FarmersTranslator` (Quark tuff bricks), Creative Compat
  `UndyedLook` (framed glass), Creative Worldgen config (`geode:budding_prismarine`), `SaltBlockTicks`
  (`vintagedelight:salt_block`). Every Compat picture frames are named only by `fabric.js` recipe edits of their own
  recipes (drop those lines with the cut; proposal stays cut).
- **Saves:** the `Structures` save was scanned (counts in `used by`). The `Workspace` save (7.3 GB) was not: before a
  cut, run `python3 tools/block_census.py saves/Workspace <ids>` on the marked ids. A removed block in a save loads as
  air unless the swap lists map it.
- **Swap lists** (Creative Common `swap/`, `data/<modid>/swaps/*.json`): `replaces` can map each cut duplicate to its
  `duplicate of` id, so placed blocks and items convert (block properties carry over by name: stairs to stairs);
  `removed` silences the missing-registry warning for ids dropped with no replacement (Every Compat furniture of
  modded woods has no same-wood target).
- **Catalogs to update with a cut:** `item_dict.js` / `block_dict.js` entries (Creative Common rebuild), physics family
  tags, `surface_tags.js`, and any mod tag file that lists the block (Immersive Posts needed `TagLoaderImmersivePostsMixin`
  for that, perf.md 11.3).

## 5. How a cut would be done, per category

- **KubeJS hiding** (JEI hide, recipe removal, tag removal) does not reduce block states: the blocks stay registered.
- **Every Compat:** the config does not help. In 2.5.36 `WoodConfigs.isEntryEnabled` is read only for the creative
  tab, tags, recipes and generated assets, never for registration; the 2026-12-05 dump confirms it
  (`create_dd` rose wood and the `lightmanscurrency` entries are `false` in `everycomp-wood_types.toml` and still
  registered). The cut is removing the jar (skill `add-mod`, remove path). No other jar depends on `everycomp`;
  Moonlight stays (Immersive Weathering, Labels, Moyai and others need it). Saves: Every Compat blocks become air
  unless listed in a swap list.
- **Quark:** module toggles do not help either: `ModuleLoader` dispatches the register step to every found module,
  enabled or not. Cutting Quark blocks needs a Creative Common registration mixin.
- **Other mods** (Twigs, Architects Palette, Design n' Decor, Create palettes, SecurityCraft, Create Framed and the
  rest): no per-block config was found in this pass; the route is the one built for Immersive Posts (perf.md 11.3):
  a Creative Common mixin that skips registering the listed blocks inside the mod's own registration code, a guard
  for code paths that look the block up, a tag-loader filter for the mod's tag files, and a swap list entry. Each mod
  needs its own check of what references the dropped blocks. Whole-jar removal is the cheaper route when most of a
  jar is cut (for example Twigs: 2,234 of 4,722 listed states are proposed duplicates).
- Prior ruling: Create Deco and Immersive Weathering stayed as they are on 2026-10-27 (`pack/server #21`); their
  rows are here for completeness and carry `owner`.

## Owner marks (2026-12-09)

Marked `cut (owner, 2026-12-09)` in the CSV: the Every Compat furniture of these woods. Counted states are blockstate-JSON
lower bounds; Every Compat runs about 2x (25,123 counted against about 50,000 real).

| Wood | Every Compat module | Blocks | Counted states |
|---|---|---|---|
| River | Upgrade Aquatic | 62 | 1,572 |
| Cactus, all Domum Ornamentum | Domum Ornamentum | 116 | 2,490 |
| Bamboo | Quark | 50 | 1,156 |
| Rubber | Create: Dreams & Desires | 65 | 1,708 |
| Rubberwood | MyrTrees | 60 | 1,278 |
| Spirit | Create: Dreams & Desires | 65 | 1,708 |
| Rose | Create: Dreams & Desires | 65 | 1,708 |
| All furniture | Botania | 130 | 3,416 |
| **Total** | | **613** | **15,036 (about 30,000 real)** |

Rose wood is removed entirely (owner): also Create: Dreams & Desires' own 13 rose wood blocks (logs, wood, stripped,
planks, stairs, slab, fence, gate, door, trapdoor, button, pressure plate; about 410 states, not in the CSV). Neither
mod can switch these off by config, so the cut is a registration mixin plus save swaps: `performance-and-server #42`.

**Built 2026-12-11** (`performance-and-server #42`, Every Compat; rose wood `#44`): the 613 rows now read
`cut (owner, 2026-12-09), built 2026-12-11` (tools read any mark that starts with `cut`). Checked against the state dump
of run r1222fx (2026-12-23): none of the 613 ids is registered; the pack holds 763,791 states in 15,115 blocks.

Still open: 2,268 registered blocks, 119,117 states (real counts from the same dump, not the JSON lower bounds above).
They are grouped into 50 lines with a recommendation each, biggest first:
[block_states.csv](audits/2026-12-24/block_states.csv), block ids per line in
[block_states_ids.csv](audits/2026-12-24/block_states_ids.csv) (list L2 of
[plan_1.4.0_setup_decisions.md](plan_1.4.0_setup_decisions.md)).
