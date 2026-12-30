<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 5b results: Creative Compat and the other jars (2026-12-29)

Built with `--offline`, not installed; nothing run in a game.

**After this report (runner, 2026-12-29):** the captures were taken out of `kubejs/assets/` before the commit and today's static
picture was put back; `TitlePanoramaTest` accepts that state. The size is open question LD5 of the decisions doc.

**Decide before the commit: panorama size.** The eight captures are 4096 x 4096. Lossless they are 459 MB (from about 730 MB),
far over the 25 MB line. As told, no pixel was changed. They sit uncommitted in
[title_panorama](../../../kubejs/assets/creativeengineering/textures/gui/title_panorama/); a commit or a pack build carries all of it.
Measured, not made: 156 MB at 2048, 46 MB at 1024 (the size of the old picture). `scale_tex.py` is for pixel art, so a smaller
set needs the owner's word on another scaler, or new captures at a lower `save_resolution`. The code takes any size.

| Row | State | What |
|---|---|---|
| `echo-gear #1` | built | echo tool hits: Darkness I |
| `gear-tuning #14` | was done | since f250fb357 (step 7c): `end_gear.js` uses `i.netherite_horse_armor` |
| `creative-compat-publish #66` | built | distant Nether terrain: near terrain's curve, round distance and color. DH takes the world's fog color each frame, so biome colors and their blending carry over |
| `creative-compat-publish #67` | was done | since f250fb357: dye on a placed sharestone does nothing (`SwapExtras`, DY-28); test passes |
| `wood-recipes #11` | built | 84 ids cut: 80 of Lightman's for Quark (ancient, azalea, bamboo, blossom), 4 Every Compat driftwood; swapped to oak |
| `items/storage-and-item-loss #5` | built | Polymorph in Engineer's Decor's lab and electrical furnace and in the Crafting Blueprint |
| `ui/tooltips #2` | built, drafts | straw and knives, food type, chalk, pipe cover |
| `interface #32` | built | title panorama picked at each start |

**Jars to install:** `:creativeCommon:`, `:creativeEquipment:`, `:creativeDelight:`, `:creativeCompat:`, together, then a restart (the
tooltip scripts use new dictionary keys).

## New texts, for the owner to mark

| Item | Text |
|---|---|
| Straw | Cut from grass with a knife (1 in 5), or from ripe wheat, rice or oats (always) |
| Knives that cut straw | Cuts straw from grass, ripe wheat, rice and oats |
| Chalk, 16 colors | Use on a block to draw a dot, or an arrow near its edges |
| Chalk, 16 colors | Sneak and use to pick another symbol |
| Item Pipe | Hold a block in the off hand and use the Item Pipe Wrench to cover it |
| Item Pipe Wrench | Covers a pipe with the block in your off hand |
| Item Pipe Wrench | Sneak and use to take the cover off, or an uncovered pipe down |
| Raw foods | Raw Vegetable, Raw Vegetable Cut, Fruit, Raw Meat, Raw Meat Cut, Raw Fish, Raw Fish Cut |
| Cooked foods | Cooked Vegetable, Cooked Vegetable Cut, Cooked Fruit, Cooked Meat, Cooked Meat Cut, Cooked Fish, Cooked Fish Cut |
| Other foods | Egg, Baked, Dairy, Sweets, Pancakes, Handheld, Skewer, Salad, Soup, Meal, Feast, Drink, Alcohol |
| Other foods | Golden Food, Enchanted Golden Food, Ingredient, Risky Food, Special, Canned Food |

## Polymorph: which machines

| Machine | Result |
|---|---|
| Quark, SecurityCraft, Clayworks kiln, Nether's Delight furnaces | built on the vanilla furnace: Polymorph already covers them (read in code) |
| Engineer's Decor lab and electrical furnace | added; the pick is kept in the block |
| Pack oven, Cooking for Blockheads and Fantasy Furniture ovens, Create, IE | no input with two outputs, nothing added |
| Sophisticated smelting and blasting upgrades | not covered: they work with no player and no block to keep a pick in |

Inputs with two outputs in the exported recipes: 2 in smelting (Bricks, End Stone Bricks), 24 in blasting (Create Deco brick slabs), 0 in
smoking and both baking types. The electrical furnace offers its choice only while it has power.

The hung blueprint used to craft the first matching recipe whatever its icon showed. Now it crafts the recipe that makes its icon, so
the icon is the saved pick. An icon set by hand that no matching recipe makes: first match, as before.

## Defaults and choices

| Key or choice | Value |
|---|---|
| `creativedelight-common.toml` `[qol] foodTypeTooltip` | true (new) |
| `creativecompat-common.toml` `[mixins] titleCubeMap` | true (new) |
| Panorama folder | `assets/<modid>/textures/gui/title_panorama/<always, nether or end>/<name>/panorama_0.png` to `_5.png` |
| Panorama place | the pack's `kubejs/assets/`, not a jar: the row says the pack adds its own, and a jar copy would be archived at every install |
| Pick | random, not the last start's; a player's own resource pack with a title panorama wins |
| Nether and End | counted from this version on; `local/creativecompat/title_panorama.json`, worlds and servers as hashes |
| Graphics memory | the shown set (about 400 MB at 4096) is released on joining a world, loaded again at the title |

**On the owner's client `panorama.dat` in the game folder still names one capture**, and the Panorama mod shows that one over
ours. Delete the file to see the random pick. It was left alone.

## Tests

Headless, all passed 2026-12-29: `check_all.py --fast --changed --code` (124 run, 0 failed, 3 skipped as slow), then those three on their
own (`test_frames`, `test_publish_pack`, `test_queue_rows`).

| Test | Setup | Action | Expected | Where |
|---|---|---|---|---|
| `test_lightmans_woods.sh` (new, 2884) | chunk, block entities, traders and items saved with the old woods | load with our mixin and swap lists | oak; stock, money, owner and settings kept | headless, passed |
| `test_polymorph.sh` (new, 33) | real jars, two recipes for one input | pick, reload, change input | furnace smelts the pick with its time; blueprint crafts its icon | headless, passed |
| `test_food_type_labels.sh` (new, 71) | every type of `food_types.json` | tooltip script in node | one label each, none without a type | headless, passed |
| `test_compat_rules.sh` (108) | fog spans; panorama files, record | curves, picks, file read back | far fog within 1% of near; locked sets stay out; no world name in the file | headless, passed |
| Echo tool | zombie | hit it | Darkness I | client |
| Distant fog | Nether, Distant Horizons on, five biomes | look at 6 to 12 chunks | no seam in color or density | client look |
| Old Lightman's woods | world with azalea and driftwood shelves and traders | load | oak, still stocked and owned | server |
| Lab furnace | fuel, Bricks | press the button above the result | two results, the pick is smelted | client |
| Crafting Blueprint | grid with two results | pick, close, use the hung blueprint | it crafts the pick; the preview shows the same | client look |
| Tooltips | JEI | hover the items above | the texts above | client look |
| Title | no `panorama.dat` | start the game several times | another picture each start, never the End one | client look |
| Title, End | enter the End, leave, restart a few times | look | the End picture can come up; not after joining a world without the End visited | client look |

## Files

- Creative Common: `BlockCuts`, `LightmansWoodCutMixin` (was `LightmansBopCutMixin`), `CommonMixinPlugin`, mixins json, both cut tables and swap
  lists, `item_dict.js` (80 Quark keys out; `t_straw_harvesters`, `pp_pipe`, `pp_wrench` in).
- Creative Compat: `FogRules`, `DhDimensionView`, `client/title/` (3), `BlueprintPolymorphCompat`, `BlueprintPolymorphClient`,
  `EdFurnacePolymorphCompat`, `EdFurnacePolymorphClient`, 6 mixins, `CompatMixinPlugin`, `MixinSwitches`, `CreativeCompat`, mixins json.
- Creative Delight `CDConfig`; Creative Equipment `gear_effects.js`.
- `kubejs/assets/`: `creativecommon` `_lib/tooltips.js` (`addTooltipTags`), `creativecompat` `tooltips.js`, `creativedelight`
  `farmersdelight/client.js` and `food_type_tooltip.js` (new), both JEI world `generated.json`, 48 pictures; the 6 static ones removed.
- Config: both files above in `config/` and `configs_edited/root_config/`. Tables: `step3c_cuts.csv`, `sources.csv` (8 rows), `ledger.csv`.
- Tools: 3 new test scripts and 2 test folders, `test_compat_rules.sh`, `ModRuntime.java`, `block_cuts_test/`, `gen_block_cuts.py`, `check_all.py`.
- Git-ignored: the Engineer's Decor jar copied from `mods/` to `development/creativeCompat/libs/` to compile against.

## Writeup lines to change

- `agent_notes/echo-tier-gear.md` 86, 99 and AE-13 in `testing/user_checks.md`: Darkness II -> I.
- `creative_compat.md` 1.3 and 282: distant fog uses near terrain's curve; add the title panorama and the two config keys.
- `todo/build_1_4_0/step6_3c_results.md` 45: "12 chunks, without fog" is out of date.
- `fixes_compat.md` 2.29: take the blueprint and both Engineer's Decor furnaces off the gap list; Sophisticated cooking upgrades stay on it.
- `block/perf.md` 11.4: the 84 Lightman's ids.
- `tooltips.md` 8: tick straw, knives, foods, chalk, pipes. `texture_sources.md` 155: the old panorama row goes.

## Changelog values

| Change | Old | New |
|---|---|---|
| Darkness from echo tool hits | II | I |
| Dragon horse armor base | diamond horse armor | netherite horse armor |
| Distant Nether terrain | fog up to 10% off near terrain's | same fog as near terrain |
| Sharestones | dyed in the world | dyed by crafting only |
| Lightman's Currency woods | nine vanilla, four of Quark's, driftwood | nine vanilla; placed ones become oak and keep their contents |
| Recipe choice button | not in these | Crafting Blueprint, lab furnace, electrical furnace |
| Hung Crafting Blueprint | crafted the first match | crafts what it shows |
| Title panorama | one static picture | random at each start; the End one after visiting the End |
| Tooltips | none | the texts above |

## Not verified

- Nothing ran in a game: mixins applying, button places, fog look, title load time at 4096.
- `mixin_audit.py` cannot read nested target classes or constructors, so it reports `EdFurnacePolymorphMixin` and one part of
  `TitleCubeMapMixin`; it says the same of mixins that already ship. The first was woven in `test_polymorph.sh`, the second was not.
- Item physics lists still name the cut woods as optional entries until the next dump.
