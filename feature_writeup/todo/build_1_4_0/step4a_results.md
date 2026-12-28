# Step 4a results: flavors, farming, lunchbox, ovens (2026-12-28)

Built, not installed. Rulings: [plan](../../plan_1.4.0_build.md) B16, B51, B52, B103, B105, B108.

## 1. Flavors a food holds

`maxFlavors` counts every flavor and salt; Grilled itself takes no slot.

| Food | Before | After |
|---|---|---|
| Plain | 2 flavors, and salt on top | 1: a flavor or salt |
| Grilled | 4 flavors, and salt on top | 3, salt included |
| Seasoned beyond the cap in an old world | - | keeps its flavors, takes no more |

Salt + pepper and garlic + onion pairs now need grilled food. The sugar + ghost pepper pair can no longer be reached.

## 2. Planting and standing

Headless: `tools/test_crop_placement.sh` (ten grounds each).

| Plant | Planted on | Stands on |
|---|---|---|
| Melon, pumpkin, cantaloupe stem | farmland (vanilla, unchanged) | farmland |
| Mini melon, mini pumpkin plant (new) | farmland | farmland |
| Mini cantaloupe plant | farmland (was sand by water) | farmland, sand |
| Amberveil, saffron, chorusflame, void pepper | tilled end stone (was also end stone) | both; grow on tilled only |
| Chorus plant, flower, succulent | end stone, tilled end stone (new) | the same |
| Wild cabbage, sea beet, turnip | - | sand, dirt, gravel (new) |
| Sugar cane | as before, and gravel by water (new) | the same |

Without Ender Crop, end stone takes the place of tilled end stone.

## 3. Mini fruits

| Fruit | Cutting board | By hand | Knife on the placed fruit | Back |
|---|---|---|---|---|
| Mini cantaloupe | 4 | 4 (was 3) | 4 at once (was a six-bite block) | 4 |
| Mini melon | 4 (was 6) | 4 (was 3) | 4 at once (was a six-bite block) | 4 (new) |
| Mini pumpkin (new) | 4 | 4 | 4 at once | 4 |

Sliced blocks already placed keep working. Seeds swap 1:1 with the full fruit's in the crafting grid.

## 4. Structures with their own crops (`farming/crops #16`)

A scan of every structure file in `mods/` and `kubejs/data` for wheat, carrot, potato and beetroot blocks found eight outside
the villages and Farmer's Structures; all are jigsaw pieces, so the existing hook reaches them: Towns and Towers sunflower
outpost, three Philip's Ruins, Take a Pillage bastille corner and camp farmland, two underground bunker rooms. Each field
becomes one crop of the biome's climate group, wheat when none is loaded. The woodland mansion (one
room, `1x2_a2`) is not a jigsaw structure and gets the same rule by a mixin.

## 5. Test lines

Headless, all passing: `tools/test_flavor_cap.sh` (29), `tools/test_crop_placement.sh` (182), `tools/test_lunchbox_recipes.sh`
(63), `tools/test_wild_crops.sh`, `tools/test_loading_tips.sh` (1833). No mixin of this step has run in a game yet.

| Row | Setup | Action | Expected |
|---|---|---|---|
| B51 cap | cooked beef with onion | craft with garlic; craft with salt | no result for either |
| B51 grilled | beef grilled on the Grill | add onion, garlic, salt, then pepper | first three work, pepper does not |
| B103 Grill | raw beef, then raw cod on a lit Grill | flip halfway, take off at 100 ticks | cooked food with Grilled |
| B103 burnt | raw beef on a lit Grill | leave for 200 ticks | Burnt Food, no stick back when used up |
| B52 planting | farmland, dirt, sand by water | use mini melon, mini pumpkin, mini cantaloupe seeds | plants on farmland only |
| B52 old plants | `delightful:cantaloupe_plant` set on sand | update a neighbor block | stays |
| B52 pick | grown mini plant (age 3) | right-click | the fruit drops, plant back to age 0 |
| B52 knife | placed mini melon, cantaloupe, pumpkin | right-click with a knife | block gone, 4 slices |
| B52 End | end stone, tilled end stone | plant amberveil, chorusflame, void pepper, chorus flower | first three on tilled only, flower on both |
| B52 gravel | gravel with water beside it | set sugar cane, wild cabbage, sea beet, turnip | all stand |
| B52 wild | new chunks | locate wild mini pumpkins, pineapples, cliff cabbages | present; some ground turned to sand or gravel |
| B52 farms | `/place structure` Take a Pillage camp, woodland mansion | look at the fields | one biome crop per field |
| B16 loop | lunchbox with food in slots 2, 5, 9 | eat four times | slots 2, 5, 9, 2 |
| B16 button | lunchbox open, in main hand and in off hand | click the button above it, reopen | order kept; tooltip follows it |
| B16 random | order random, several foods | eat | one food gone, no flicker or double eating |
| B105, B108 | JEI | search "oven" and hover | Oven, Steel Oven, Rustic Oven, the Fantasy Furniture ovens, each with its note |

Client looks: mini melon, mini pumpkin and mini cantaloupe plants at four stages, the mini pumpkin block, the cantaloupe stem
with 0 to 4 fruits, the lunchbox button at small and large GUI scale, JEI Grill pages.

## 6. Files

Commit list: every changed or new file under `development/creativeDelight/src/main/`,
`development/creativeDelight/members/{barbeques,delightful,ends,farmers,veggies}/`, the four dicts of Creative Common's `_lib/`,
`kubejs/data/creativedelight/` and `kubejs/assets/creativedelight/`, except `textures/block/dough_block/cucumber_dough_block.png`
(another session's). Also:

- `config/creativedelight-common.toml`, `configs_edited/root_config/creativedelight-common.toml`
- `kubejs/assets/fruitsdelight/models/`, `kubejs/assets/fruitsdelight/textures/`
- `kubejs/data/creativeatmosphere/kubejs/tags/passthrough_tags.js`, `surface_tags.js`; `kubejs/client_scripts/tooltips.js`
- `kubejs/data/creativecompat/recipes/botanypots/crop/mini_melon_seeds.json`, `mini_pumpkin_seeds.json`
- `kubejs/generation_scripts/recipes/botany_pot_crops.csv`, `worldgen/crop_seasons.json`, `food/food_dict_index.json`
- `feature_writeup/texture_sources/sources.csv`, `ledger.csv`; `feature_writeup/crops_by_biome.md`, `crop_harvest_audit.md`; this file
- `tools/check_all.py`, `crop_harvest_rules.json`, `crop_season_audit.py`, `food_dict.py`, `gen_crop_worldgen_table.py`,
  `test_flavor_cap.sh`, `flavor_cap_test/`, `test_crop_placement.sh`, `crop_placement_test/`, `test_lunchbox_recipes.sh`,
  `item_copy_test/com/SaintAlfonzo/creativedelight/lunchbox/LunchboxRecipesTest.java`

`textures/item/enzymes.png` and `kubejs/assets/hostiledelight/textures/items/refined_gelatin.png`: only the `recipe` metadata
changed (same pixels), written by `texture_provenance.py --write`, whose code has another session's uncommitted edits. The
rename of `CantaloupePlantBlock.java` to `MiniFruitPlantBlock.java` is staged (`git mv`).
