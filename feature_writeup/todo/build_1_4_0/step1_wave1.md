<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 1: check of wave 1 (2026-12-27, read-only)

Checks the uncommitted food-recipe work of [plan_food_farming.md](../../plan_food_farming.md) R3 against
[audit_B.md](../cooking_1_4_0/audit_B.md), for the build agent that finishes it.
Paths: `K/` = `kubejs/data/creativedelight/kubejs/`, `ST/` =
`development/creativeDelight/src/main/resources/kubejs_startup/`, `LIB/` =
`development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/`.

Verdict: nearly complete. One lint failure blocks the install, one salad was missed, one assembly clash is left.

## Method

- All CD server scripts of HEAD and of the working tree were run in the pack's own Rhino with recording stubs for
  `global.NCH`, `global.tags` and KubeJS, and the two call lists compared.
- The resulting grids and assemblies were tested against each other and `kubejs/exported/food/recipes.json` (dump of
  2026-12-27 02:08, before wave 1), with tag members from `kubejs/exported/tags/item_tags.json` plus the new tags.
- Not a game run. Nothing was built, booted or crafted.

## Scope items

| Item | State | Evidence |
|---|---|---|
| Patties bug | built | Pack-wide beef patty swap gone, `K/creativedelight/patties.js:4-8`. 41 dumped recipes held the patty tag; the 19 unchanged crafting ones take steak again, none clashes. No jar recipe outside the removed ones names the beef patty as an ingredient, except its salting |
| Patty family | built | Tag: beef, bison, veggie, cave carrot, `patties.js:13-16`. Tofu only in the Vegetarian Burger. Rename Cave Carrot Patty: `kubejs/assets/creativedelight/kubejs/miners_delight/names.js:7`. It is a tag; there is no `patty` entry in `food_types` or `food_families` |
| Loaded Burger | built | Swap list `merges_moredelight_vintagedelight.json`; any cheese, `K/creativedelight/sandwiches.js:47`; old recipes removed there; out of the salt tag |
| `breads-and-dough #1` | built | Recipes removed `K/create/recipes.js:83-84`; item hidden `ST/create_factory/factory_items.js:7`; dict, index and both tools updated |
| `breads-and-dough #2` | built | Any dough: crab rangoon `K/delightful/recipes.js:32`, banana bread `K/creativedelight/baked_goods.js:23`, metal press pasta `K/farmersdelight/recipes.js:190`. Veggie dough yield kept at 2 (audit default) |
| `breads-and-dough #3` | built, fails a lint | `F.breadCook`: oat and veggie `K/vintagedelight/recipes.js:130-131`, sweet potato and potato `K/veggiesdelight/recipes.js:130-131`, sourdough `K/pneumaticcraft/recipes.js:29`, gingerbread campfire `K/creativedelight/baking.js:104`. Blocks: `K/architects_palette/recipes.js:21-23` (defect 1) |
| `breads-and-dough #4` | built | `F.sandwich` `ST/creativedelight/cd_food.js:342`, 32 rows in `sandwiches.js`. Deluxe Cheeseburger has one cheese wedge (B33). Bruschetta takes toast, `K/alexsdelight/recipes.js:27-29` |
| `breads-and-dough #5` | built | `F.wrapAssemble` `cd_food.js:357`: mutton, fajitas, vegetables, taco, burrito, insect (2 hand recipes, 1 assembly), vegan |
| Sourdough knife conflict | built | The cut into 3 bread is gone, `K/pneumaticcraft/recipes.js:36`; only the 4 slice cut is left |
| `dishes/meals #29` | partial | Tags `K/creativedelight/tags.js:28-29`; sandwiches, wraps and eight other dishes done. Chicken Salad missed (defect 2) |
| `baking/baked-goods #1` | built | Dough block -> 3 cake bases `baking.js:132-133`; 3 dough + 250 mB milk -> 3 pie crust in a Basin under a Press `baking.js:148`. Cake assemblies are `baking/baked-goods #34` |
| `baking/baked-goods #10` | built | Knife -> crustless block, 3 blocks -> 6 slabs, `K/architects_palette/recipes.js:29-30`. The saw still gives 16 bread; the stonecutter no longer makes the crustless block |

## Defects, in order

1. **`guard_check` fails, so `installToMods` would refuse.** `K/architects_palette/recipes.js:21` names
   `i.dough_block` (`create_compressed`) without the `Platform.isLoaded` guard HEAD had. `Item.exists` makes it safe at
   run time, but the lint does not accept it. Fix: put the wheat dough block back in
   `if (Platform.isLoaded('create_compressed')) { R.smoking(i.bread_block, i.dough_block, e, 'bread_block_from_dough_block') }`
   and loop over the other four.
2. **Chicken Salad still takes only a raw onion.** `moredelight:chicken_salad`, on the row's own list of salads, slot
   `#forge:vegetables/onion`. Add to `K/moredelight/recipes.js`:
   `R.replaceInput({ id: 'moredelight:chicken_salad' }, i.onion, i.t_onion_any, e)`. No other slot of it holds an onion.
3. **Steak and Potatoes shares its assembly start and first step** (bowl, then cooked rice) with Omurice and the
   Roasted Mutton Rack, so Create runs only one of the three. Older than wave 1, but wave 1 rewrote this line:
   `K/farmersdelight/recipes.js:306`. Fix: deploy `i.t_baked_potatoes` first; no other bowl assembly starts on it.
   Omurice against the Mutton Rack stays; give it a row.
4. **Offline test stub is behind.** `tools/test_cd_food.sh creativedelight/sandwiches.js` stops with "Cannot find
   function tagFilled". Its default run passes. Add `tagFilled: function () { return true },` to `global.NCH` in
   `tools/cd_food_test/prelude.js`.
5. **Crafts with a raw onion that audit_B does not mention**, all from cooked parts: Shepherd's Pie (grid and
   assembly, `K/farmersdelight/recipes.js:285-288`), Roast Chicken (`farmersdelight:roast_chicken_block` and the
   assembly at :291), `ends_delight:food/grilled_shulker_block`, `pasta_with_mushroom_sauce_manual_only`,
   `vegetable_omelet_from_omelette_manual_only`. Default: open the first three; leave the last two, as the audit
   leaves the pot mirrors raw.

## Clean

- Keys and tags: every `i.` and `fd.` key in the changed scripts exists; the new tags are filled in `tags.js` and
  `bread_tags.js`, the reused mod tags have members in the dump. `dict_lint` and `test_food_dict` pass.
- Incomplete items: every assembly has its key, every new row's sprite exists (Miner's in its `upstream/` jar).
- Grids: no clash among the 78 new or changed crafting recipes, nor with about 17,000 dumped ones, mirrored included.
- Assemblies: no two on a loaf, slice or tortilla share a first step. No duplicate recipe id.
- Helpers: no hand-written recipe or tag event. The incomplete steps use `e.recipes.create.*`, as before.
- Removed ids: `moredelight:loaded_hamburger` has its merge entry. `create_factory:cake_paste` stays registered and is
  only hidden, as Chips were, so it needs none.
- `node --check` passes on all changed scripts. Also pass: `optional_ref_audit`, `design_rules_audit`, `spelling_code`,
  `comment_dates`, `iso_dates_code`, `privacy_lint`, `old_id_check`, `oven_recipe_clash`, `id_owner_lint`, `tab_indent`.

## Older assembly clashes, not wave 1

Same start and first step in HEAD too: five pizzas (dough, tomato sauce), eight muffins and cupcakes (paper, flour),
several skewers (stick, then onion, turnip, potato or chorus fruit), Salmon Roll against Amazing Salmon Roll. Pizza and
rolls belong to R24 in wave 2; the others need a row.

## Rulings in the brief that are not wave 1

- B33, `delightful:chunkwich`: still registered (`LIB/item_dict.js:12123`, `LIB/food_dict.js:924`); step 4.
- B54, kebab wrap, kebab sandwich and bibimbap: still registered; step 4.
- B44 and B57: nothing in this diff.

## Tools and index

`tools/food_dict.py`, `tools/food_families.py` and `kubejs/generation_scripts/food/food_dict_index.json` belong to wave
1: each diff only drops cake paste, and they were written at 13:23 with the rest (13:19 to 13:23).
The two `tools/.nested_jars` jars are from 2026-12-24 and do not.

## Commit: 35 files, plus the fixes

- `LIB/`: `food_dict.js`, `item_dict.js`
- `ST/`: `creativedelight/cd_food.js`, `creativedelight/cd_transition_items.js`, `create_factory/factory_items.js` (new)
- `development/creativeDelight/src/main/resources/data/creativedelight/swaps/merges_moredelight_vintagedelight.json` (new)
- `kubejs/assets/creativedelight/kubejs/miners_delight/names.js` (new)
- `K/creativedelight/`: `sandwiches.js` (new), `baked_goods.js`, `baking.js`, `bread_tags.js`, `patties.js`,
  `recipes.js`, `tags.js`
- `K/<mod>/recipes.js`: alexsdelight, architects_palette, brewinandchewin, corn_delight, create, delightful,
  endersdelight, farmersdelight, hostiledelight, miners_delight, oceansdelight, pneumaticcraft, rusticdelight,
  veggiesdelight, vintagedelight
- `K/veggiesdelight/cooking.js`, `K/vintagedelight/cooking.js`, `K/salt/tags.js`
- `tools/food_dict.py`, `tools/food_families.py`, `kubejs/generation_scripts/food/food_dict_index.json`
- From the fixes: `K/moredelight/recipes.js`, `tools/cd_food_test/prelude.js`

Leave out: the three cucumber PNGs, `tools/.nested_jars/`, `tools/perf/`, `tools/scratch_query/`,
`tools/shield_check.py`, `tools/texture_provenance.py`, `config/`.

## After the build

- Rebuild Creative Common and Creative Delight; full restart (startup scripts and dicts changed).
- Tests that now say the wrong thing: VD-50, VTD-51 (no bread from a furnace), VTD-48, RC-60, RC-170, HTD-25, VTD-85
  (burger and sandwich layouts), and any `baking/baked-goods #31` test that says "no furnace route".
- Generated lists that still name cake paste or the Loaded Hamburger follow at the next dump and generator run.

## Not verified

- Anything in game: JEI, the stack rewrite of Loaded Hamburger, Create's choice between assemblies.
- Whether a Deployer hands the empty jar or bottle back in the Nut Mash and Jam Sandwich and Syrup Sandwich assemblies.
- Whether defect 1's fix satisfies `guard_check` (HEAD's guard has the same form).
- `salt/create_salting.js` stops in the stub in HEAD and now alike (a missing stub); wave 1 does not change it.
