<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Brief: plan 3, Creative Oxidation (phase O8)

Written 2026-12-17 from a code read; nothing here was built or run in game. Rulings R76 to R91:
[plan_creative_oxidation.md](../old_plans_need_execute/plan_creative_oxidation.md) section 2. Open points with defaults D21 to
D31: [decisions](../old_plans_need_execute/plan_creative_oxidation_decisions.md). Feature:
[creative_oxidation.md](../creative_oxidation.md), [create_6.md](../create_6.md), [create_waxed_up.md](../create_waxed_up.md),
[shields.md](../shields.md). Test rows: `tools/scratch_query/batches/r1219a/` (lint clean, not run).

Line numbers are of 2026-12-17. Short paths:

| Short | Path |
|---|---|
| OX | `development/creativeEngineering/members/creativeoxidation/src/main/java/com/SaintAlfonzo/creativeoxidation/` |
| OXR | `development/creativeEngineering/members/creativeoxidation/src/main/resources/` |
| CE | `development/creativeEngineering/src/main/java/com/SaintAlfonzo/creativeengineering/` |
| EQ | `development/creativeEquipment/src/main/java/com/SaintAlfonzo/creativeequipment/` |
| AGE | `kubejs/data/creativeengineering/kubejs/creativeoxidation/aging.js` |
| NCH | `development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/func/neoCraftHelper.js` |
| DICT | `development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/item_dict.js` |
| C6 | `DecompiledMods/create-1.21.1-6.0.10/` |

## 1. Order, size, jars

| Order | Row | Size | Jars or scripts | Commit | Main risk |
|---|---|---|---|---|---|
| 1 | `mod-integration #206` | done | none | none | only SQ-OXD-20 is left to run |
| 2 | dict keys for all rows below (section 2) | S | Common | A | one Common rebuild for the whole plan |
| 3 | `jei-ordering #12` | S to M | Compat, AGE, two client or startup scripts | B | the sort key compares the JEI index before the stage |
| 4 | `interface #31` | S | Engineering | C | items found neither by id nor by data |
| 5 | `shields #7` | S to M | Equipment | D | Everything Copper is optional for Equipment |
| 6 | `#235` to `#241` with the donor class | M | Engineering | E | pack position; a 19 MB download at the first start |
| 7 | `#234` | M | Engineering | F | connected textures for an id outside `create` |
| 8 | `#221`, `#222` | S | Common (helper), scripts | G | `keepIngredient` does not keep a deployer's tool |
| 9 | `#220` | S | Engineering | H | none |
| 10 | `blocks/new #16` | M | Engineering, Devtools checker | I | the Oxidized Test world grows to 49 lines |
| 11 | `#226` | M | Engineering, AGE | J | blocks of other mods, door halves |
| 12 | `#219` | M | Engineering | K | upstream's packet trusts the client |
| 13 | `#224` | M | Engineering | L | none |
| 14 | `#223` | M | Engineering | M | look depends on the donor |
| 15 | `#225` | M | Engineering | N | signal and observer need a track to test |
| 16 | `#218` | L | Engineering | own commits | about 1,600 upstream lines, two map mods |

Rows that share code and belong together: `#235` to `#241` (one exposed list in one class), `#221` with `#222` (scripts), and
the dict keys of all rows. `#234`, `#223` and `#218` need commit E first. `#222` and `jei-ordering #12` read the same table of
copper families (section 3). `interface #42` (icon corner per item) is not needed: R83 fixes the corner.

create_6.md section 4 gives `#218` its own plan if it goes past one session. It is last, so it can stop there.

**Cannot be built now:** nothing is blocked. Three rows are limited without the donor jar, see section 7.

## 2. Shared: ids and keys

All new ids are new in saves, so no swap list is needed. No existing id, property or data key changes.

| New id | Kind | DICT key |
|---|---|---|
| `creativeoxidation:copper_cauldron` | block, item, loot table | `i.copper_cauldron`, block dict too |
| `creativeoxidation:copper_coating`, `creativeoxidation:oxidizer` | items, 128 uses | `i.copper_coating`, `i.oxidizer` |
| `creativeoxidation:copper_coating_mixture`, `creativeoxidation:oxidizer_mixture` | fluids, no bucket, no block | fluid dict |
| `creativeengineering:industrial_iron_window`, `creativeengineering:industrial_iron_window_pane` | blocks, items | `i.industrial_iron_window`, `i.industrial_iron_window_pane` |
| `creativeengineering:item_hatch` | block with block entity, item | `i.item_hatch` |
| `creativeengineering:item_copying` | recipe serializer | none |

- Saved data: the cauldron carries `creativeoxidation_stage`, `creativeoxidation_waxed`, `level`, `content`; its item and every
  aged item the known keys `CreativeOxidationStage`, `CreativeOxidationWaxed`. The shield uses Everything Copper's keys
  `state` and `waxed` (section 5).
- DICT also lacks Metal Fences' copper: add `copper_fence`, `copper_fence_gate` and their `exposed_`, `weathered_`, `oxidized_`
  ids (and the `waxed_` ones for hiding). `metalfences:` is not in DICT at all.
- **Trap:** `i.industrial_iron_block` is Dustrial Decor's block (DICT l.12379). Create's is `i.block_industrial_iron` (l.1790).

## 3. `jei-ordering #12`: copper stages beside their parent, washing for all (R78, R84)

**Built.** `[items] jei` default `UNWAXED` lists the aged staged items and hides the waxed ones
(`OX compat/jei/OxidationJEI.java` l.61-71). Washing exists for vanilla, Create and all staged copper and for Immersive
Weathering iron (162 recipes).

**Missing**

1. *Place.* `kubejs/startup_scripts/jei/order.js` l.28-32 and l.301-307 send every aged staged item to the family
   `oxidized_copper` at the end of the list. R84 reverses that.
2. *Washing.* 23 copper families have separate ids per stage and no washing recipe.
3. *Waxed ids.* Separate `waxed_` ids (vanilla, Create, Everything Copper, ...) are still listed.

**Build**

- `development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/jei/PackIngredientOrder.java`: give
  `Key` (l.324) a last field `variant`, compared after `fallback`. A stage gets its parent's whole key and `variant` = 1 to 3, so
  it follows its parent also where the parent is unplaced. The rule branch at l.233-244 does the parent lookup already; it
  appends the rule index to the leaf today, which only works inside a family of its own.
- Two inputs: the NBT stages (the 3 unwaxed entries of `jeiOxidizedVariants`, as a node option such as `besideParent: true`), and
  a `follow` map parent id -> stage ids for the separate-id families.
- One table of copper families, `global.copperFamilies`, in a startup script of the Creative Engineering tree:
  `[name, [clean, exposed, weathered, oxidized], waxed ids]`. Readers: AGE section b (`copperChains`, l.28), order.js,
  jeichanges.js and the scraping recipes of `#222`.
- AGE: 23 families x 3 stages = 69 recipes with `R.createSplashing` (NCH l.1925), ids
  `creativeoxidation:createsplashing/<namespace>/<clean path>_<stage>` (SQ-OXD-28 reads them).

| Mod | Families | Shapes |
|---|---|---|
| `everythingcopper` | 17 | anvil, chipped anvil, damaged anvil, chiseled copper, bars, button, chain, door, grate, hopper, ladder, lamp, lantern, soul lantern, pressure plate, rail, trapdoor |
| `metalfences` | 2 | fence, fence gate |
| `twigs` | 1 | pillar |
| `architects_palette` | 1 | nub |
| `dramaticdoors` | 2 | `short_ec_`, `tall_ec_` copper door |

- Not included, by ruling: SecurityCraft reinforced copper (R78). Acid etching stays pinned.
- `create_dd` ships its own copper splashing recipes (`create_dd:splashing/copper_block` and others): check for doubles on one
  input and remove theirs through NCH if both load.
- Hide waxed copper in `kubejs/client_scripts/jeichanges.js` l.8 (`JEIEvents.hideItems`) from the table (D27: iron stays).
- Docs at finish: [jei_ordering.md](../jei_ordering.md) 12.7 describes the old family.

## 4. `interface #31`: wax icon (R70, R83)

Nothing is built. The spice icon is no model for it: that one is a baked overlay on the item model
(`FlavoredItemModelMixin`), not a corner decoration.

- **Hook:** Forge's `RegisterItemDecorationsEvent` takes one decorator per item and draws in every slot with the count.
  Register one shared `IItemDecorator` for every item in the list below. A mixin on `ItemRenderer.renderGuiItemDecorations` is
  the second choice. New class in `OX client/`.
- **Which stacks:** (a) items of `HoneycombItem`'s wax-off table; (b) registered ids whose path starts with or holds `waxed_`,
  minus false matches (`oldguns:`, `gates:waxed_redstone_wire`); (c) `CreativeOxidationWaxed` true on a staged item; (d) `waxed` true
  on an Everything Copper item or the copper shield. (a) and (b) are fixed at registration; (c) and (d) look at the stack.
- **Place:** top left, 8 x 8, above the item. One boolean in the client config, default on (D26).
- **Texture (R70):** `python3 textureswapper/scale_tex.py <vanilla item/honeycomb.png> wax_icon.png --down 2`, vanilla file in
  `DecompiledMods/minecraft/assets/minecraft/textures/item/`. Output to `OXR assets/creativeoxidation/textures/gui/`.

## 5. `shields #7`: the copper shield ages (R61, R68, R81, R88)

**Built:** the shield itself (`creativeequipment:copper_shield`, one sprite pair per tier) and the poisoning code for
Everything Copper gear. **Missing:** everything about stages.

| Part | Where | What |
|---|---|---|
| Aging | `EQ shield/TierShieldItem.java` l.36 | copper tier only: `inventoryTick` in the selected or first slot, as Everything Copper's own shield, through `ICopperItem.weatheringTick` (chance 1.8962963E-4 per tick) |
| Optional mod | `EQ shield/` | `ICopperItem` is Everything Copper's class and Equipment loads without it (mods.toml, `mandatory=false`). Keep the calls in one class loaded only with the mod. Without it the shield does not age |
| Data | item NBT | Everything Copper's `state` (exposed, weathered, oxidized) and `waxed`. Its weathering station, JEI page and `OX client/OxidationTooltip.java` l.59 (`gearAges`) test `instanceof ICopperItem`: a copper-tier subclass that implements it gets all three |
| Wax, scrape | recipes | Everything Copper's serializers `wax_on` and `scrape` take any ingredient and keep the data: two recipes for `i.ce_copper_shield`, through a small NCH helper. No new Java recipe |
| Sprites | `EQ shield/client/TierShieldMaterials.java` l.36-60, `TierShieldRenderer.java` l.59-60 | a pair per stage for copper, stitched in `onTextureStitchPre`, picked by the stack's `state` |
| Name | lang, `TierShieldItem.getDescriptionId` l.71 | Exposed, Weathered, Oxidized Copper Shield |
| Poisoning | `EQ effect/CopperPoisoningHandler.java` l.45, 112-119 | accepts only the namespace `everythingcopper`: add the shield's id (D25). It is no `TieredItem`, so hits stay without poison |

Smithing to the iron or gold shield (`kubejs/data/creativeequipment/kubejs/equipment/shield.js` l.37-38) copies the data onto the result.
That is harmless when the poisoning check names the copper shield's exact id.

**Textures (R88):** for each stage and for both sources
`development/creativeEquipment/src/main/resources/assets/creativeequipment/textures/entity/shield/copper_shield_base.png` and
`copper_shield_base_nopattern.png`:

```
python3 textureswapper/palette_swap.py <source>.png \
  OXR/assets/creativeoxidation/textures/block/<exposed|weathered|oxidized>/copper_casing.png \
  <exposed|weathered|oxidized>_copper_shield_base[_nopattern].png \
  --copper --keep-source "#5a4523,#4f3919,#553f1d,#664d27,#755a30,#85693e,#000000"
```

Six files. They must equal the top row of [owner_looks_1216.png](../renders/owner_looks_1216.png).

## 6. `blocks/new #16`: copper cauldron (R69, R82, R89)

Nothing exists in the pack. Everything Copper's jar has an unregistered `CopperCauldron` class with reserved art: not used.
Model for an own cauldron: `development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/farm/bucket/WoodenCauldronBlock.java`.

### 6.1 Block

- One block in Creative Oxidation, its first own one: extends `AbstractCauldronBlock`, `level` 0 to 3, `content` water, lava or
  powder snow (D23), and `OxidationProperties.STAGE` and `WAXED` in its own state definition.
- **Own interaction map.** Vanilla's `CauldronInteraction` and `LayeredCauldronBlock.lowerFillLevel` set vanilla cauldrons and
  would turn ours into one.
- **Capacity:** clean and exposed 3, weathered 2, oxidized 1, waxed always 3. Clamp in `onPlace`, because a stage change is a
  `setBlock`. Lava and powder snow are not limited.
- **Leak:** `isRandomlyTicking` for unwaxed weathered or oxidized with water above 0. A block gets a random tick every 68.3 s on
  average, so `randomTick` removes a level with chance 68.3 / 300 = 0.228 (weathered) and 68.3 / 120 = 0.569 (oxidized). Below
  level 1 it is empty. `OX mixin/BlockStateBaseMixin.java` l.66-72 runs a block's own random tick when the block did not just age:
  no change there.
- Rain and dripstone fill it as vanilla, up to the capacity.

### 6.2 What the target list gives

Adding the id to `OX OxidationTargets.java` l.23 (`ORDERED_BLOCK_IDS`) and to
`OXR data/creativeoxidation/tags/blocks/oxidizable_blocks.json` brings aging, honeycomb, axe, lightning, soap, drops that keep
the stage, JEI and creative tab variants. It also changes fixed counts:

| Place | Now | New |
|---|---|---|
| `tools/creative_oxidation_test/.../CreativeOxidationTest.java` l.51, 58, 78 | 37 ids, namespaces create, createdeco, design_decor, 73 sprites | 38 ids, `creativeoxidation` too, 77 sprites |
| AGE `stagedItems` l.48 | 35 items, 210 recipes | 36, 216 |
| `tools/scratch_query/oxd20_check.py` | 48 lines (text and check) | 49 |
| SQ-OXD-20 | `batches/r1216o/world.qb` | `batches/r1219a/server.qb` section 2 |

### 6.3 Look

Sprites `cauldron_side`, `cauldron_inner`, `cauldron_top`, `cauldron_bottom` of
`DecompiledMods/minecraft/assets/minecraft/textures/block/`, palettes from the same folder:

| Stage | Command |
|---|---|
| clean | `palette_swap.py cauldron_<part>.png copper_block.png <out>` |
| exposed | `palette_swap.py cauldron_<part>.png exposed_copper.png <out> --palette-exclude '#ce8d83,#ba8277'` |
| weathered | `palette_swap.py cauldron_<part>.png weathered_copper.png <out>` |
| oxidized | `palette_swap.py cauldron_<part>.png oxidized_copper.png <out>` |

16 files: clean in `OXR assets/creativeoxidation/textures/block/copper_cauldron_<part>.png`, the others in
`.../block/<stage>/compat/creativeoxidation/` (`OX client/QuadRemapper.java` l.120-134 builds that path). Add the four clean names to
`oxidizable_textures.txt`. They must equal rows 2 and 3 of [owner_looks_1216.png](../renders/owner_looks_1216.png) and
[copper.png](../renders/opening_1216/copper.png). Water needs a block color handler. The item shows the block model (D24).

### 6.4 Data

Recipe `global.NCH.shaped` with `i.ingot_copper` in the vanilla shape (D24), tags `minecraft:cauldrons` and pickaxe through
`global.tags`, loot table. The look-at level line comes from `creativecompat/state_lines.json` l.21 (`*cauldron*`, `level`).

Not covered by default: code that asks for vanilla's cauldron blocks, for example
`development/creativeAtmosphere/.../WaterTemp.java` l.83, 171, 230 and `WaterskinBridge.java` l.75, 102-103.

## 7. Create 6 looks from the donor jar (R90): `#235` to `#241`, then `#234`

### 7.1 How the donor route works

`development/shared/upstream/ce/shared/DonorJars.java` is compiled into each mod that names `upstream` in `shared_sources`
(gradle.properties). A mod lists its jars in an `UpstreamJars.java` (file, sha1, how to fetch, address, source). Jars sit
unmodified in `<instance>/upstream/`, never in `mods/`, and are checked by sha1. There is no config file; the switch
`-Dcreativeengineering.donorjars.nofetch=true` turns downloads off.

| Call | Missing jar | Used by |
|---|---|---|
| `verifyOrFail` l.79 | stops the game | Tempad, Creative Brewing (Vinery), Creative Delight (its donors) |
| `fetchMissing` l.93 | returns the problem as text | Creative Worldgen (`worldgen/donor/FarmersDonor.java`): warns and goes on |

**Take Worldgen's form**: the look must not stop the game (D22). The files reach the game through `BuiltInPacks.addMemory`
(`development/shared/packs/ce/shared/BuiltInPacks.java` l.46), an in-memory resource pack.

### 7.2 Build (commit E)

1. `development/creativeEngineering/gradle.properties` l.21: `shared_sources=mixinplugin,packs,upstream`.
2. `CE donor/UpstreamJars.java`, one line in the exact `new Jar("...", ...)` shape the tools parse:

| Field | Value |
|---|---|
| file | `create-1.21.1-6.0.10.jar` (19,123,767 bytes) |
| sha1 | `0e97e49837bed766e6f28a4c95b04885d6acc353` (Modrinth's answer for that sha1, checked 2026-12-17) |
| fetch, url | `DIRECT`, `https://cdn.modrinth.com/data/LNytGWDc/versions/UjX6dr61/create-1.21.1-6.0.10.jar` |

3. `CE donor/Create6Looks.java`: on `AddPackFindersEvent`, `PackType.CLIENT_RESOURCES`, **`Pack.Position.TOP`** (at the bottom
   Create's own files win). Reads only the exposed list below. A server never asks for the jar.
4. Give this jar a longer limit than `REQUEST_TIMEOUT` (60 s, l.63): 19 MB in 60 s needs 2.6 Mbit/s.
5. `tools/donor_jars_md.py` l.14 `OWNER`: add `creativeEngineering`; then `--write-csv` (check `donors_csv`).
6. `.claude/skills/release/SKILL.md` l.38: one line, Create 6 is also a donor jar, downloaded, never shipped. No `sources.csv`
   rows for donor art: nothing is copied.

A TOP pack can sit above `kubejs/assets` (agent note incubation-additions-mod), so no file on the list may be one
that `kubejs/assets/create` already replaces (174 files). Checked: none is.

### 7.3 Exposed list (under `assets/create/`)

| Row | Files |
|---|---|
| `#235` | `textures/item/sturdy_sheet.png`, `textures/item/unprocessed_obsidian_sheet.png` (D21) |
| `#236` | `models/block/contraption_controls/` block, button, item, indicator_0 to 7; `textures/block/contraption_controls.png`, `contraption_controls_frame.png` |
| `#237` | `models/block/controls/` block_closed, block_open, block_virtual, item, `train/cover`, `train/lever`; `textures/block/controls.png`, `controls_frame.png`, `train_controller_base.png` |
| `#238` | `models/block/rope_pulley/` block, item, pulley_magnet, rope_coil, rope_half_magnet; `textures/block/rope_pulley.png`, `rope_pulley_coil.png`, `pulley_magnet.png` |
| `#239` | `models/item/<wood>_window_pane.json` for oak, spruce, birch, jungle, acacia, dark_oak, mangrove, crimson, warped (flat, R91); `textures/block/palettes/<wood>_window.png` and `_window_connected.png` for dark_oak, jungle, oak, spruce (the other woods are equal in both versions) |
| `#240` | `models/item/potato_cannon/` item, cog; `textures/item/potato_cannon.png` |
| `#241` | `models/item/linked_controller/` item, powered, button; `textures/item/linked_controller.png`, `linked_controller_powered.png` |

Compare in game with the owner's sheets: [contraption controls](../renders/create6_looks/contraption_controls.png),
[train controls](../renders/create6_looks/train_controls.png), [rope pulley](../renders/create6_looks/rope_pulley.png),
[wood windows](../renders/create6_looks/wood_windows.png), [potato cannon](../renders/create6_looks/potato_cannon.png),
[linked controller](../renders/create6_looks/linked_controller.png), [sheets](../renders/create6_looks/sheets.png).

Rope pulley: 0.5.1 turns the coil model where Create 6 scrolls its sprite. The hose pulley already wears the Create 6 coil
this way (seen in CQ-OXD-49). Judge it in motion.

### 7.4 `#234`: industrial iron window and pane (R86)

- Blocks of our own in Creative Engineering, beside the register of `CE electrified/Electrified.java` l.35. Classes: Create
  0.5.1's `WindowBlock` and `ConnectedGlassPaneBlock`, as its ornate iron window (`AllPaletteBlocks.ORNATE_IRON_WINDOW`,
  `WindowGen.customWindowBlock`, `customWindowPane`). Render layers cutout (window) and cutout mipped (pane).
- Connected textures: a vertical `CTSpriteShiftEntry`, with `HorizontalCTBehaviour` for the window and `GlassPaneCTBehaviour` for the
  pane. Power Grid's `electricity/battery/BatteryCTBehaviour.java` (`development/backportedPowerGrid/`) does this outside `create` already.
- Blockstates, block and item models are our own files on Create 0.5.1's `connected_glass_pane` parents. The pane item is flat.
- Sprites: `creativeengineering:block/industrial_iron_window`, `_connected`, `_end`, `_pane_top`. The in-memory pack serves Create 6's
  four `textures/block/palettes/industrial_iron_window*.png` under these names. Without the donor the names must still resolve:
  serve 0.5.1's ornate iron window sprites from the installed Create jar the same way (D22).
- Recipes as upstream through NCH: 2 windows from 3 `i.block_industrial_iron` around a colorless glass block (` # `, `#X#`), 16 panes from
  6 windows. Upstream's washing into weathered iron is left out (R86). Glass rules for drops and tags follow the ornate window.

Look: [create6_iron_windows.png](../renders/create6_iron_windows.png).

## 8. Scripts: `#221` spouts, `#222` deployers

**`#221`, no Java needed** (checked in the jar): KubeJS Create has the startup event `CreateEvents.spoutHandler`,
`e.add(id, block predicate, (block, fluid, simulate) => amount used)`. The spout asks for the block two below it. One startup script in
the Creative Engineering tree (a restart, no `/reload`):

| Target | Fluid | Change |
|---|---|---|
| `minecraft:farmland` below moisture 7 | 100 mB water | moisture + 1 |
| `minecraft:dirt`, `coarse_dirt`, `rooted_dirt` | 250 mB water | `minecraft:mud` |
| `minecraft:cauldron`; `minecraft:water_cauldron` below 3 | 250 mB water | one level |
| `minecraft:cauldron` | 1000 mB lava | `minecraft:lava_cauldron` |
| `creativeoxidation:copper_cauldron` below its capacity | 250 mB water | one level (D23), after `#16` |

Return 0 when the fluid is too little or wrong; change nothing while `simulate`.

**`#222`:** 70 recipes, 40 wax off and 30 one stage back, for the 10 vanilla and Create shapes of AGE l.26-28 (D28; `copperChains` also
holds Quark's vertical slab, which Create 6 has no recipe for), input plus `#minecraft:axes`.

- **Wrong premise:** `NCH.createDeploying` (l.2431) has a `keepIngredient` argument, but it sets KubeJS's crafting grid option,
  which Create ignores. The axe would wear out. KubeJS Create offers `.keepHeldItem()` on the recipe: extend the helper with it.
- Ids: `creativeoxidation:createdeploying/<path>_from_removing_wax` and `_from_deoxidizing` (SQ-CSIX-08 counts them).

## 9. Create 6 parts in Java: `#218`, `#219`, `#220`, `#223`, `#224`, `#225`

Code is MIT: fork with the notice, files GPL-3.0-only. Upstream classes are in `C6 com/simibubi/create/`. Each gets a config switch.

### `#220` item copying

Upstream `foundation/recipe/ItemCopyingRecipe` (113 lines): one written item and one or more blank ones of the same item, any
order; result is that many plus one with the data, without enchantments. Ours: `creativeengineering:item_copying`, a
`CustomRecipe`, with a table in place of upstream's interface.

| Item | Written when the tag has |
|---|---|
| `create:clipboard` | `Pages` |
| `create:filter` | `Items` |
| `create:attribute_filter` | `MatchedAttributes` |
| `create:schedule` | `Schedule` |

### `#219` wrench menu

Upstream `content/contraptions/wrench/`: `RadialWrenchMenu` (368 lines), `RadialWrenchHandler` (45),
`RadialWrenchMenuSubmitPacket` (38). Key `rotate_menu` unbound (D30); our mapping `key.creativeengineering.rotate_menu`. Values offered:
axis, facing, horizontal axis, horizontal facing, hopper facing, target, sequenced gearshift vertical. Channel model: `CE electrified/RowSync.java`.

**Upstream bug, must not be ported:** the server accepts any state of the same block at any distance. A changed client could set the
cauldron's level, wax or stage, or turn blocks in a claim. Server side: check that a wrench is held, reach, `mayInteract`, and fire the
block right-click event so claims can refuse; send only the property and value; accept only the listed properties.

### `#224` cardboard stealth

Upstream `content/equipment/armor/CardboardArmorHandler` (128), `...HandlerClient` (81), overlay (39). Ours keys on the four
`dustrial_decor:cardboard_*` armor items (DICT l.12350-12355) and registers only with that mod. Crouching, not flying, all four pieces:
visibility 0, every 16 ticks mobs drop target, anger and last attacker, hitbox 0.6 x 0.8. Upstream's box is a Create 6 package
model: draw the Cardboard Box block model (D31). The cardboard sword is not in the row.

### `#223` item hatch

Upstream `content/logistics/itemHatch/` (258 lines). Right-click puts in the held stack, sneak right-click all but the hotbar,
filter slot on the hatch, opens for 10 ticks, refuses top and bottom placement and fake players. Recipe as upstream: andesite alloy
and an iron trapdoor, through NCH.

- Look from the donor: `models/block/item_hatch/block_closed.json`, `block_open.json`, `textures/block/hatch.png`, `hatch_closed.png`,
  `hatch_open.png`. **Wrong premise** (create_6.md A1 says 4 textures and 1 sound): the fourth texture, `industrial_iron_block`, is in
  0.5.1, and the sound is two vanilla sounds (barrel open, netherite block place). No sound file is needed.
- Without the donor: a plain plate model of our own on 0.5.1's `industrial_iron_block` sprite (D22).

### `#225` ComputerCraft

0.5.1's `ComputerBehaviour.getPeripheralFor` is a static chain that throws for unknown block entities: one mixin at its head, and a
computer behavior added to the five block entities. Upstream peripherals: `CreativeMotorPeripheral` (32), `NixieTubePeripheral` (192),
`SignalPeripheral` (107), `StickerPeripheral` (69), `TrackObserverPeripheral` (40), names `Create_CreativeMotor`, `Create_NixieTube`,
`Create_Signal`, `Create_Sticker`, `Create_TrainObserver`, plus events for passing trains, signal and speed changes. All gated on CC: Tweaked.

### `#218` train map

Upstream `compat/trainmap/`: manager 622, sync 340, renderer 230, FTB 155, Xaero 143, events and packets 180; JourneyMap (130) is left
out. `GuiGraphics` becomes `PoseStack`.

- Xaero's World Map 1.40.11: `GuiMap` has private `cameraX`, `cameraZ`, `scale` and a public `getMapProcessor()`, as upstream's
  accessor wants; hook the end of `render` (`m_6305_`).
- FTB Chunks build 420: `dev.ftb.mods.ftbchunks.client.LargeMapScreen` and `RegionMapPanel` (package `client`, not `client.gui`).
- Look: one sheet, `textures/gui/trainmap_sprite_sheet.png` (512 x 256), from the donor. Without it the overlay and its button stay off (D22).
- Steam 'n' Rails has a train map for JourneyMap only; no overlap. Switch: client config, on, plus the button on the map.

## 10. `mod-integration #226`: copper sprays (R80)

Report: [create_waxed_up.md](../create_waxed_up.md) sections 3 and 4. **Built:** `OxidationManager.wax` l.63 and `.oxidize` l.77
(written with sprays in mind). **Missing:** everything else.

- One item class, 128 uses (config), glass bottle back at the last use. `OX OxidationEvents.java` l.37 (`toolOf`) and l.46: two new tools.
- **Other blocks:** l.51 stops at blocks without our stage property. Sprays must go on to vanilla's wax and aging tables (vanilla,
  Create shingles, Everything Copper). Set both halves of a door.
- Off hand: a spray treats copper as it is placed, one use per block (door: one).
- Two fluids without bucket or block, vanilla water sprites with a tint; recipes through `R.createMixing` (heated) and
  `R.createFilling` in AGE:

| Recipe | Input | Output |
|---|---|---|
| `createmixing/copper_coating_mixture` | 3 honeycomb, slime ball | 250 mB |
| `createmixing/oxidizer_mixture` | 3 spider eyes, copper ingot | 250 mB |
| `createfilling/copper_coating`, `createfilling/oxidizer` | glass bottle, 250 mB | the spray |

- Upstream also lets a glass bottle used on a tank with 250 mB take a spray: keep. No crafting table recipes (D29).
- Upstream bugs to fix: B1, a deployer on a belt or depot loses the bottle; B2, item treatment ignores staged items. Upstream's deployer
  on items reads only the block's default state: send staged items through `OxidationItemData`.
- Names: Copper Coating Spray, Oxidizer Spray, Copper Coating Mixture, Oxidizer Mixture (American spelling).
- **Art:** exact copies of `assets/waxedup/textures/item/copper_coating.png`, `oxidiser.png` and `sounds/spray_use.ogg` from
  `DecompiledMods/create-waxed-up-1.21.1-neoforge-1.0.0.jar` (MIT, Mr.Mulle; the jar has no license text), two `sources.csv` rows,
  a notice in the mod's credits.

## 11. `mod-integration #206`: already built

`development/creativeDevtools/.../oxidizedtest/OxidizedTestWorld.java` l.192-204 leaves out half-slid doors (commit 46f77f559), and
the Devtools jar with it has been installed since 2026-12-17 03:05. The row's log ("coded, not built") is out of date. Door rows SQ-BS-31
and CQ-BS-31 passed on 2026-12-17. Left: SQ-OXD-20 on a fresh report. Before `#16` is built, `batches/r1216o/world.qb` is the right
row (48 lines); after it, the one in `r1219a`. The owner's hand-placed door check (R79) stays theirs.

## 12. Textures

| Texture | Row | Ruling |
|---|---|---|
| 6 shield sprites | `shields #7` | R88, section 5 |
| 16 cauldron sprites | `blocks/new #16` | R82, R89, section 6.3 |
| wax icon | `interface #31` | R70, section 4 |
| 2 spray sprites | `#226` | R80 (as upstream), exact copies |
| Create 6 looks | `#218`, `#223`, `#234` to `#241` | R90, read from the donor, no file in the repo |
| copper cauldron item picture | `#16` | no ruling: block model, no new texture |
| box of a hidden player | `#224` | no ruling: today's Cardboard Box |
| hatch and industrial window without the donor | `#223`, `#234` | no ruling: 0.5.1 sprites |
| spray fluids | `#226` | no ruling: vanilla water, tinted, as upstream |

Each made or copied file gets a `sources.csv` row, then `python3 tools/texture_provenance.py --write`.

## 13. Defaults the build starts on

D21 to D31 in the decisions file. Build choices that need no answer:

| Row | Point | Default |
|---|---|---|
| `#12` | recipe ids of the new washing recipes | with the mod's namespace as a folder, so equal paths do not collide |
| `#16` | cauldron stages inside the Oxidized Test world | one more copper line, random ticks are off there |
| `#31` | size of the icon | 8 x 8 |
| `#223` | id of the hatch | `creativeengineering:item_hatch` |
| `#225` | computer events | same names and fields as upstream |

## 14. Tests

Batch `r1219a`: 0 lint errors, 0 warnings. All rows are new but SQ-OXD-20.

| Row | Server | Client |
|---|---|---|
| `jei-ordering #12` | SQ-OXD-28 | CQ-OXD-58 |
| `interface #31` | | CQ-OXD-57 |
| `shields #7` | SQ-SH-45, SQ-SH-46 | CQ-SH-45 |
| `#235` to `#241` | | CQ-CSIX-10, CQ-CSIX-11 (own launch without the jar) |
| `#234` | SQ-CSIX-13 | CQ-CSIX-14 |
| `#221` | SQ-CSIX-06 | |
| `#222` | SQ-CSIX-08 | |
| `#220` | SQ-CSIX-05 | |
| `blocks/new #16` | SQ-OXD-25, SQ-OXD-26, SQ-OXD-27 | CQ-OXD-56 |
| `#226` | SQ-OXD-29, SQ-OXD-30, SQ-OXD-31 | CQ-OXD-59 |
| `#219` | | CQ-CSIX-03 |
| `#224` | SQ-CSIX-10 | CQ-CSIX-12 |
| `#223` | SQ-CSIX-11 | CQ-CSIX-14 |
| `#225` | SQ-CSIX-12 (motor, nixie tube, sticker) | |
| `#206` | SQ-OXD-20 (needs the 49-line checker of `#16`) | |

Run again unchanged: CQ-OXD-52 to -55 and `oxd.qb` (batches/r1216o), `tools/test_creative_oxidation.sh`.

Not covered by a row, so for the owner's checks or a hand-built scene: train map (CSIX-01, -02, -09; needs a running train), wrench
menu in a claim (CSIX-04; needs two teams) and picking with the mouse, signal and track observer peripherals, rope pulley in motion,
the spray sound, rain filling, smithing an aged shield.
