# Audit B: 4.15 to 4.19 and the listed rows (read-only, dump of 2026-12-27 02:08)

Paths: `K/` = `kubejs/data/creativedelight/kubejs/` (server scripts live HERE, not in the jar), `ST/` =
`development/creativeDelight/src/main/resources/kubejs_startup/` (restart), `LIB/` =
`development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/` (creativeCommon rebuild),
`CDF` = `ST/creativedelight/cd_food.js` (family helpers `F.*`, jar rebuild + restart).
Query helpers used: scratchpad `abq.py out|in|id REGEX [exclude type]` (recipes), `abf.py REGEX` (foods), `abt.py TAG...`.
"Checked" = read in code or dump. "Inferred" = marked as such.

General pitfalls
- `K/creativedelight/bread_recipes.js:34` runs over every LOADED DATA recipe and turns `minecraft:bread` / bread slice
  slots into `#forge:bread` (which holds slice and toast). A data sandwich recipe left in place therefore keeps
  accepting anything: every data sandwich recipe must be removed by id, not edited.
- `K/creativedelight/patties.js:43` replaces `beef_patty` by `#creativedelight:patty` in data AND script-added recipes
  (priority -90, runs last). A step or slot written as beef patty ends up as the tag.
- Create picks the FIRST sequenced assembly whose base matches and whose first step matches the held item. Two
  assemblies with overlapping base and overlapping first step = only one works. Table below avoids that.
- `_manual_only` id suffix keeps Create's mixer and mechanical crafter off a grid recipe.
- A new assembly needs its incomplete item key in `ST/creativedelight/cd_transition_items.js` (startup, restart); the
  row takes the food's own sprite, so no new art.

## breads-and-dough #1 (cake paste) - NOT BUILT - S
Waffle route without paste exists (checked): `K/create/recipes.js:84-85` hammering + pressing from `i.any_dough`.
1. `K/create/recipes.js:18` delete the `create_factory:cake_paste` replaceInput; in the Waffles block add
   `R.remove({ id: 'create_factory:cake_paste' }, e)` (mixing) and `R.remove({ id: 'create_factory:uncooked_waffle' }, e)`
   (pressing cake_paste -> uncooked_waffle; dump id is exactly that, the pack's own is `creativedelight:createpressing/uncooked_waffle_from_dough`).
   Fix the comment "The cake paste press and the smoker bake stay" (the smoker bake of `uncooked_waffle` stays).
2. Remove the item: it is a third-party (Create Factory) item, so use the removed-items list (`LIB/removed_items.js` or the
   CD startup equivalent `global.addRemovedItems`, see `ST/pneumaticcraft/pneumatic_items.js` as the pattern).
3. `LIB/food_dict.js:313` + `tools/food_dict.py:60` drop `dough_cake_paste`; keep `i.cake_paste` (item_dict.js:6149) because the
   removal needs the key. `tools/food_families.py:386` drop `'cake_paste'` from the ingredient/dough path tuple.
   Regenerate food_dict_index.json with the tool.
No recipe other than the press takes cake paste (checked in the dump).

## breads-and-dough #2 (dough audit) - AUDIT DONE HERE - S
Tags: `#forge:dough` = create:dough, creativedelight:potato_dough, veggiesdelight:sweet_potato_dough, vintagedelight:oat_dough.
`#forge:dough/wheat` = wheat only. Outside the tag on purpose: sourdough, gingerdough, cookie dough, veggie (cucumber) dough.
Recipes naming one dough, dump:
- Keep narrow: sourdough (`#forge:dough/wheat`, yeast), canned dough (create:dough), 9-dough blocks, create slime ball
  (create:dough + lime dye), gnocchi (sweet potato / potato), sweet potato pancakes and cupcakes (named).
- Open to `#forge:dough`: `delightful:food/crab_rangoon` (`#forge:dough/wheat`), `neapolitan:banana/banana_bread`
  (`[flour, #forge:dough/wheat]`, set in `K/creativedelight/baked_goods.js:26`), IE metal press raw pasta
  (`K/farmersdelight/recipes.js`, `R.ieMetalPress(... i.dough ...)`; the FD cutting `tag_dough` already takes any dough).
- `create_factory:cake_paste` goes (#1).
Yields per craft: wheat 3 flour + egg -> 6, 3 flour + bucket -> 3, 1 flour + bucket -> 1; oat 3 oats -> 3; sweet potato / potato
2 + 1 flour + egg or water -> 3; veggie dough 1 dough + 1 vegetable -> 2 (`K/vintagedelight/recipes.js` "Veggie Noodles").
Finding: veggie dough follows the same rule as potato dough (one dough per dough-or-vegetable put in), so the safe default is
KEEP 2. Its only use is 1 veggie noodle per dough.

## breads-and-dough #3 (R1, R3) - PARTIAL - M
R1 state, single doughs (smelting 200 / smoking 100 / campfire 600):
| dough | bread | furnace | smoker | campfire |
|---|---|---|---|---|
| create:dough | minecraft:bread | yes (create:) | yes | yes |
| corn_delight:cornbread_batter | cornbread | yes | yes | yes |
| pneumaticcraft:sourdough | sourdough_bread | MISSING | yes (pack) | MISSING |
| create_confectionery:gingerdough | gingerbread | yes | yes (200 ticks) | MISSING |
| vintagedelight:oat_dough | bread | MISSING | MISSING | MISSING |
| veggiesdelight:sweet_potato_dough | bread | MISSING | MISSING | MISSING |
| creativedelight:potato_dough | bread | MISSING | MISSING | MISSING |
| vintagedelight:cucumber_dough (Veggie Dough) | bread | MISSING | MISSING | MISSING |
Cookie dough, batter, pie crust, raw tortilla, cake base, waffle are not bread doughs: skip (cookie dough bakes to cookies only).
Build:
- `CDF`: add `breadCook(input, output)` = `_cook('bread', ...)` with `cook.bread = { xp: 0.35, furnace: 200, smoker: 100, campfire: 600 }`
  (or use `F.veggieCook`, same numbers). `_cook` removes other mods' recipes of the same pair first and gives the ids
  `<out>_from_<in>`.
- `K/farmersdelight/recipes.js:19-28`: update the comment ("no furnace, smoker or campfire route" is overruled) and call for
  oat, sweet potato, potato and veggie dough -> `i.minecraft_bread`. Do not use `#forge:dough` (would double Create's).
- `K/pneumaticcraft/recipes.js` sourdough: replace `R.smoking(i.sourdough_bread, i.sourdough, e)` by the family call.
- `K/creativedelight/baking.js` Gingerbread block: `R.campfireCooking(i.gingerbread, i.gingerdough, e, 'gingerbread_from_campfire', 0.35, 600)`.
- The old removals must stay and their comments change: `K/vintagedelight/recipes.js` "Bread" (vintagedelight:bread_from_smelting/smoking),
  `K/veggiesdelight/recipes.js` "Sweet potato dough" (veggiesdelight:bread_from_*), `K/create/recipes.js` (farmersdelight:bread_from_*).
- baking/baked-goods #31 tests that say "no furnace route" must be rewritten.
R3 state, dough blocks (smoker):
| block | now | needed |
|---|---|---|
| create_compressed:dough_block | -> architects_palette:bread_block, 100 ticks (`K/architects_palette/recipes.js:20`) | ok |
| creativedelight:gingerdough_block | -> gingerbread_block, 1800 ticks (baking.js) | ok |
| creativedelight:oat_dough_block, sweet_potato_dough_block, cucumber_dough_block | nothing | -> bread_block (their dough bakes to plain bread) |
| creativedelight:sourdough_block | nothing | no sourdough bread block exists: see Missing art; default -> 9 is impossible for a smoker, so smoke to bread_block |
| creativedelight:cookie_dough_block | nothing | skip, no bread |
Add to `K/architects_palette/recipes.js`: `;[i.dough_block, i.oat_dough_block, i.sweet_potato_dough_block, i.cucumber_dough_block, i.sourdough_block].forEach(...)`
with an explicit id suffix each (`bread_block_from_<path>`). There is no potato dough block (item only) and none is ruled.
Pitfalls: bread_block cuts to 16 bread (from 9 dough) already for wheat; the new blocks inherit that. `R.smoking` with no ticks = 100.

## 4.15 R5 (loaf -> slices) - DONE with one conflict - S
`K/creativedelight/bread_recipes.js:23` cuts `#creativedelight:sliceable_bread` (bread, cornbread, cauliflower, sourdough, banana, cantaloupe,
nether wart sourdough) into 4 slices, gingerbread out, garlic bread out (it is made from toast, would copy items).
Conflict (checked): `K/pneumaticcraft/recipes.js` "slice to 3 bread": `R.fdCutting(i.sourdough_bread, i.any_knife, Item.of(i.bread, 3), e)`
is a second knife recipe on the same input, so sourdough has two board results and only one is reachable. Remove it (R5 wins).

## breads-and-dough #4 (R6 to R9, R31) - NOT BUILT - L
Now: burgers are shaped one-loaf + assembly (table `K/creativedelight/recipes.js:78-112`, Vintage's two `K/vintagedelight/recipes.js:134-163`,
vegetarian `K/veggiesdelight/recipes.js:113-124`), every other sandwich is shapeless; no recipe has the two-slice form except
`hostiledelight:gburgerrecp`.
Helper to write in `CDF` (replaces `sandwichAssemble` / `burgerAssemble`, which only the vegetarian burger calls):
`F.sandwich(fillings, output, { start: 'loaf'|'slice', steps, count })`
- Grid slots in fill order: `[C, L, R, TL, TR, BL, BR]` (middle row first, then upper, then lower); `fillings[0]` is the patty or main.
- Loaf form: loaf in the bottom center: rows `[TL _ TR] [L C R] [BL B BR]`, id `<food>_manual_only`.
- Slice form: same plus a slice in the top center, id `<food>_slices_manual_only`.
- Max 7 fillings (patty + 6). Build the pattern and drop empty outer rows/columns.
- One assembly, `<food>_sequenced_assembly`: `start 'loaf'`: base loaf tag, steps = fillings. `start 'slice'`: base slice tag, steps = fillings + a slice.
Tags (add in `K/creativedelight/bread_tags.js`, keys in LIB/item_dict.js beside `i.t_bread_loaf`):
- `i.t_sandwich_loaf` = `#creativedelight:sandwich_loaf` = `#creativedelight:sliceable_bread` + garlic_bread (garlic bread is in `#forge:bread` today; keeping
  it avoids a regression).
- `i.t_bread_slices` = `#forge:bread_slices` (already bread_slice + toast; check whether a key exists).
Data recipes to remove by id: farmersdelight:bacon_sandwich, corn_delight:bacon_sandwich, farmersdelight:chicken_sandwich, farmersdelight:egg_sandwich,
create_central_kitchen:sequenced_assembly/{bacon,chicken,egg}_sandwich, alexsdelight:bunfungus_sandwich, hostiledelight:gburgerrecp, hostiledelight:gsandrecp,
hostiledelight:teggsandrecp, miners_delight:insect_sandwich, miners_delight:squid_sandwich, miners_delight:vegan_hamburger, moredelight:egg_with_bacon_sandwich,
moredelight:porkchop_sandwich, moredelight:steak_sandwich, moredelight:tomato_sandwich, moredelight:chicken_sandwich_with_egg_and_tomato,
rusticdelight:syrup_sandwich. Pack recipes to rewrite: ham_and_cheese_sandwich ×2 (`K/brewinandchewin/recipes.js:39-54`), zucchini (`K/veggiesdelight/cooking.js:49`),
pb_j (`K/vintagedelight/cooking.js:23`), cave_hamburger (`K/miners_delight/recipes.js:47`), crawling_sandwich (`K/endersdelight/recipes.js:55-65`), all burgers.
`K/hostiledelight/recipes.js:15-17` (bread replaceInput) becomes dead: delete.
Collision-free first steps (checked against tag members; O = onion list, S = salad ingredients which contains cabbage and its leaf):
| start loaf | fillings, first = center | first step |
|---|---|---|
| simple_hamburger | patty | patty |
| hamburger | patty, S, tomato, O | O |
| hamburger_with_egg | patty, egg | egg |
| cheeseburger | patty, wedge, S, tomato, O | cheese wedge tag |
| cheese_burger (Vintage) | patty, cheese slice, S, tomato, O | cheese slice |
| deluxe_cheeseburger | patty, patty, wedge, bacon, S, tomato, O | bacon |
| deluxe_burger (Loaded) | patty, any cheese, bacon, egg, S, tomato, O | S |
| bison_burger | bison patty, S, tomato, beetroot | beetroot |
| kangaroo_burger | kangaroo, kangaroo, S, carrot | kangaroo |
| vegetarian_burger | veggie patty, cabbage, tomato | tomato |
| cave_hamburger | crunchy bar or vegan patty, bat wing, filling, filling | smoked bat wing |
| guardianburger | guardian patty | guardian patty |
| chicken_sandwich | cooked chicken, S, carrot | carrot |
| chicken_sandwich_with_egg_and_tomato | chicken, egg, tomato | cooked chicken |
| crawling_sandwich | shulker, mite crust, chorus fruit | shulker |
| guardiansandwich | cooked guardian fillet, kelp, sea pickle | fillet |
| insect_sandwich (gives 2) | insect meat, insect meat or weird caviar | insect meat (tag holds crunchy_bar; cave burger starts on the wing, so fine) |
| pb_j | nut mash jar, any jam | nut mash jar |
| porkchop_sandwich | cooked porkchop, cabbage | cooked porkchop |
| squid_sandwich | cooked squid | cooked squid |
| syrup_sandwich | syrup, sweetener | syrup |
| turtleeggsandwich | fried turtle egg ×2 | fried turtle egg (not in `#forge:cooked_eggs`, checked) |
| start slice (ends on a slice) | | |
| bacon_sandwich | bacon, S, tomato | S |
| egg_with_bacon_sandwich | egg, bacon | bacon |
| egg_sandwich | egg ×2 | egg |
| tomato_sandwich | tomato | tomato |
| bunfungus_sandwich | bunfungus, red mushroom colony ×2 | bunfungus |
| ham_and_cheese_sandwich | cooked pork, flaxen wedge | flaxen wedge (`#forge:cooked_pork` contains cooked_bacon, so pork first would collide) |
| ham_and_cheese_sandwich (smoked ham, gives 2 by hand, 4 now by assembly) | smoked ham, flaxen wedge | smoked ham |
| zucchini_sandwich | zucchini, S, tomato | zucchini |
| steak_sandwich | patty tag, cabbage | patty |
Notes: deluxe_cheeseburger loses one cheese (it had patty + 7, R8 allows patty + 6). chunkwich has no recipe and no ruling: it keeps none (list it).
loaded_hamburger and vegan_hamburger go or stay by the merge rows. Ids with no incomplete key yet: bacon_sandwich, chicken_sandwich,
egg_sandwich, chicken_sandwich_with_egg_and_tomato, cave_hamburger, guardianburger, guardiansandwich, insect_sandwich, pb_j, porkchop_sandwich, squid_sandwich,
syrup_sandwich, turtleeggsandwich, egg_with_bacon_sandwich, tomato_sandwich, bunfungus_sandwich, zucchini_sandwich, steak_sandwich.
R9 open toast: toast_with_* ×5, caviar_toast, cheese_toast already take `moredelight:toast` only (done). gongylidia_bruschetta takes `#forge:bread`
(`alexsdelight:gongylidia_bruschetta`: salad, tomato, gongylidia, bread, fish oil -> 2) -> must take `i.toast`
(replaceInput in `K/alexsdelight/recipes.js`, or leave: bread_recipes.js will have widened it, so remove and re-add).
`fruitsdelight:jelly_bread` (bread + jelly) is classed sandwich/toast by family rules (name rule 'jelly bread') but is a filled bread: keep.
R7 "loaf, or slice first and last" is met by the split above; the row says one assembly each, so do not add both.

## breads-and-dough #5 (R10 wraps) - PARTIAL - S
Members (dump family sandwich/wrap): taco, mutton_wrap, chicken_fajitas_wrap, vegetables_wrap (all already on `#forge:tortilla`, but shapeless),
insect_wrap ×2 recipes, vegan_wrap (still `#forge:bread`), stuffed_burrito (tortilla, shapeless; family stuffed today), wrapped_cantaloupe (-> snack, sheet).
- `CDF` `wrapAssemble(fillings, output)`: change the shapeless to shaped, tortilla bottom center, fillings in the F.sandwich slot order (same id).
- `K/veggiesdelight/cooking.js:76-99` use `F.wrapAssemble` for fajitas and vegetables. `K/corn_delight/recipes.js:43` taco: shaped (assembly optional: first step
  `[onion, pickled onion, roasted bell pepper]` is unique). `K/vintagedelight/cooking.js:28-40` burrito: shaped.
- Miner's (`K/miners_delight/recipes.js`): remove `miners_delight:insect_wrap`, `miners_delight:alt_insect_wrap`, `miners_delight:vegan_wrap`; add
  `F.wrapAssemble([insect or O, arthropod|silverfish eggs ×2], insect_wrap)`, a second hand recipe with crunchy bar, and `[baked cave carrot, O]` -> vegan_wrap.
  Incomplete keys insect_wrap, vegan_wrap to add. First steps on the tortilla: mutton / chicken / greens / crunchy-bar-or-insect / cave carrot: disjoint.
- cabbage_wrapped_elder_guardian is `roll` (leaf, not a wrap): unchanged.

## dishes/meals #29 (fermented onion and garlic) - NOT BUILT - S
Pickled forms: `vintagedelight:pickled_onion` (i.pickled_onion), `creativedelight:pickled_garlic` (i.pickled_garlic).
Add dict arrays or tags `#creativedelight:onion_any` = `#forge:crops/onion` + pickled_onion, `#creativedelight:garlic_any` = `#forge:crops/garlic` + pickled_garlic (a tag also works
in assembly steps). Use the onion one in every sandwich and wrap above.
Review of the other heatless crafts that use the RAW ones (dump): open them where nothing is cooked: broccoli_salad, maggot_salad
(`alexsdelight:maggot_salad_recipe`), potato_salad (`[onion, garlic]`, pack), squid_and_pickles, grilled_salmon, vegan_steak_and_potatoes,
steak_and_potatoes (shaped), cabbage_wrapped_elder_guardian, pizza + vegan_pizza (crafted raw: keep raw, they are baked later per R23),
stuffed_cod / shulker omelette mixture / raw veggie patty / raw skewers (raw, cooked later: keep raw), onion and garlic powder, crates, cans: keep raw.
`_cooked_manual_only` mirrors of pot meals: keep raw (they mirror the pot). Not the Field Salad (row).
Cucumber salad already takes pickles (`K/vintagedelight/cooking.js:25`).

## cakes-and-pies #3 (R15/R21) - PARTIAL, M
Done: board cuts exist for every whole pie, cake, pizza (8), quiche (4), brownie tray (4), baklava (4, `K/delightful/recipes.js`). Cakes give 7, pies 4.
In-world knife cutting done by the mods: FD `PieBlock` (pies, quiches, cheesecakes, brownie tray, Vintage and vegan pizzas: knife right-click drops a slice, bare hand eats); vanilla cake via FD `KnifeItem$KnifeEvents` (+ tag `farmersdelight:drops_cake_slice`); Neapolitan cakes and `createaddition:chocolate_cake` via Abnormals `ADEvents` (block tags `abnormals_delight:drops_*_cake_slice`); `farmersrespite:coffee_cake`, `veggiesdelight:carrot_cake`, `oceanic_delight:sponge_cake` own code. `brewinandchewin:pizza` = own PizzaBlock (servings, any hand).
To do:
1. Board cut `create_central_kitchen:truffle_pie` -> 4 `create_central_kitchen:truffle_pie_slice`: `F.pieSlice(i.truffle_pie, i.truffle_pie_slice, 4)` (cd_food.js helper). No cutting recipe in the dump.
2. `createaddition:honey_cake` (CACakeBlock) has no knife slicing found -> knife right-click gives `create_central_kitchen:honey_cake_slice` and advances the bite state. Best home: a small generic handler next to `development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/food/SliceReassembly.java` (it already maps slice <-> block with `PlacedFoodSol.load("blocks")` and `PlacedFoodSol.pieSlice(block)`), used only for blocks with no own knife code. Knife = slice, bare hand = eat, sneak = PlacedFoodPickup (leave).
No slice item exists (leave, not in ruling): `fruitsdelight:mangosteen_cake` (bowl food), `goldenfood:enchanted_golden_cake`, lasagna pan (feast, bowl).

## sweets #13 (R26) - PARTIAL, S
Done: `K/create/filling_pot_mirrors.js` (2 base + 3 coating -> 2) for chocolate/caramel/honey apples, berries, marshmallows, candies, waffles, rolls. Bars compact in the basin; `create:bar_of_chocolate` is merged into `neapolitan:chocolate_bar`.
To do: add rows there for `neapolitan:chocolate_strawberries`, `neapolitan:chocolate_spider_eye`, `neapolitan:mint_chocolate` (mint leaves), `neapolitan:vanilla_chocolate_fingers` (dried vanilla pods), coating as in the existing chocolate rows.

## pizza-pasta-and-pancakes #2 (R22) - NOT BUILT, S
- `veggiesdelight:cooking/lasagna_pan` (pot: 2 `#forge:dough` + tomato sauce + `#forge:cheese` + raw meat [bacon/beef/chicken/mutton/pork] + [bell pepper/carrot/onion/zucchini], container bowl -> `veggiesdelight:lasagna_pan`). In `K/veggiesdelight/recipes.js`: remove by id (this also removes the Slice & Dice mixer copy; check in the dump), add `R.ceBaking` with the same six slots and `F.ware.dish` as the ware. Exactly six slots: no room for a seventh.
- `K/creativedelight/cheese_for_milk.js:24` swaps an ingredient in that id: drop the id from that list and use `i.any_cheese` in the new recipe.
- `brewinandchewin:horror_lasagna`: pot `brewinandchewin:cooking/horror_lasagna` (2 scarlet wedge + beetroot + tomato sauce + pasta + meat tag, bowl); grid craft and assembly in `K/brewinandchewin/recipes.js:68-98`. Move the pot recipe to the oven the same way; keep the assembly.

## meals #68 / #70 (Veggie Meatloaf) - NOT BUILT, S
- `miners_delight:cooking/fake_meatloaf` = 2 `#miners_delight:baked_cave_carrot` + [baked_cave_carrot, minecraft:carrot] + `#forge:crops/onion`, bowl -> `miners_delight:fake_meatloaf` (feast; serving `miners_delight:plate_of_fake_meatloaf`). In `K/miners_delight/recipes.js` remove and re-add with 3x the item `miners_delight:baked_cave_carrot` + onion. Pitfall: the tag also holds `vegan_patty`, so use the item.
- Rename (no entry exists): `miners_delight:fake_meatloaf`, `miners_delight:plate_of_fake_meatloaf`, `creativedelight:canned_fake_meatloaf` in the names script under `kubejs/assets/creativedelight/kubejs/miners_delight/`; also `kubejs/assets/displaydelight/lang/en_us.json:151`.

## meals #72 - DONE
`compat/jei/FeastPlatingCategory.java` (`collect()` reads every FeastBlock, plus `pizza()` and `stuffedHoglin()`); `recipes_cooking.md` 199-206; test RC-65. All 25 real feasts are covered.

## dishes/ingredients #30, sweeteners-and-syrups #2 (gelatin) - PARTIAL, M
Done: shown name "Gelatin" (`kubejs/assets/creativedelight/kubejs/hostiledelight/names.js:9`).
Today: `hostiledelight:bonegrecp` (bone + slime ball + glass bottle -> bonegelatin), `hostiledelight:refinedgrecp` (smoking -> refinedgelatin), user `hostiledelight:sbrownierecp` (candied slime + melon slice + 2 refinedgelatin).
To do:
1. `K/hostiledelight/recipes.js`: remove both ids; `R.fdCooking([i.slime, i.bonemeal, i.any_sugar], i.refinedgelatin, ...)` (dict keys: `i.slime` = slime ball, `i.bonemeal`).
2. Remove item `hostiledelight:bonegelatin`: `global.removedItems.push(...)` in `ST/hostiledelight/hostile_items.js` (pattern lines 8-19); drop it from `K/hostiledelight/food_types.js:84` and `LIB/food_dict.js:562`.
3. Texture B2 = `textureswapper/eval/gelatin/refined_gelatin_B2.png` (exists) -> `kubejs/assets/hostiledelight/textures/items/refined_gelatin.png` (the jar's folder is `items`, plural) + sources.csv row (shape: shape.py ranks outline of Hostile Delight refined_gelatin AFL-3.0; `palette_swap.py --mode even --preserve 0.10 --sat-shift 0.07 --hue-shift -4` with BiomesOPlenty white_sand).

### Gelatin in jello (R16, DI5) - NOT BUILT, M (same change)
Today every jello route takes a slime ball:
- Pack jams: `K/vintagedelight/jams.js:172` `R.createMixing(Fluid.of(j.melted,125), [i.slime, Fluid.of(j.jam,125)], ...'_jello')` -> use `i.refinedgelatin` when hostiledelight is loaded, else `i.slime`.
- Fruits Delight: about 19 recipes `fruitsdelight:mixing/flowing_<fruit>_jello` (slime ball + 125 mB jam) -> `R.replaceInput({ id: /^fruitsdelight:mixing\/flowing_.*_jello$/ }, i.slime, i.refinedgelatin, e)`.
- Cauldrons in Java: `development/creativeDelight/members/vintage/src/main/java/net/ribs/vintagedelight/jam/JamCauldrons.java:126` (`Items.SLIME_BALL`, comment line 32) and the class `dev/xkmc/fruitsdelight/init/food/FDCauldrons` in `mods/fruitsdelight-0.5.11.jar`. The first is an edit, the second needs a CD mixin (folder `mixin/fruitsdelight/`) redirecting the slime ball read. Look the item up lazily by id with the slime ball as fallback; Hostile Delight is not a CD dependency.
- Missing R16 route: "jam and gelatin crafted in a bowl". Add per jam `R.shapeless(j.jello, [j.jar, i.refinedgelatin, i.bowl], e, j.n + '_jello_from_jam')` in the packJams loop, and the same over Fruits Delight's jams (jar ids in `#fruitsdelight:jelly`, bowls `fruitsdelight:<fruit>_jello`). The jar comes back by its craft remainder. 1 jar = 125 mB = 1 bowl. Spout mirrors exist (125 mB jello fluid into a bowl).
- Not affected: `nethersdelight:magma_gelatin`, `quarkdelight:bucket_of_sweet_gelatine`, marshmallow, candied slime, popsiclime.

## Other 4.15 family rules checked (R14, R16, R17, R20, R24, R28)
- R14 salads: DONE in shape (craft + bowl). Exceptions to remove: `rusticdelight:potato_salad` pot recipe and `creativedelight:createmixing/potato_salad_egg_solution`. Feast servings have no recipe (only `create__the_salt:*` salting). S.
- R16 jam in the pot with sugar in a jar: DONE for pack and Fruits Delight jams (glass bottle -> mason jar swap, jams.js).
- R17: nothing for 1.4.0.
- R20 alcohol: wine, brews, spirits DONE. To do, S: `fruitsdelight:bellini_cocktail` (alcohol/mixed) is a Cooking Pot + mixer drink (`farmersdelight:cooking/bellini_cocktail`: sweetener + ice cubes + 2 peach): remove both, add a Keg recipe from a wine base with `R.` fermenting helper as `creativebrewing:fermenting/bloody_mary_from_vodka` does. `ends_delight:chorus_fruit_wine` (alcohol/wine) is made in the pot (`ends_delight:food/chorus_fruit_wine`): move to the Fermentation Barrel; its input chorus fruit collides with `vinery:wine_fermentation/chorus_wine` (chorus fruit -> chorus_wine), so use `ends_delight:chorus_fruit_grain` as the input. `vinery:jo_special_mixture` is a barrel drink filed under mixed: move its family to wine in food_families.py. `hearthandharvest:moonshine` is made in the Keg but has no keg_pouring (bottled by the Spout in a glass bottle): safe default leave.
- R24: DONE for pizzas (each has one shaped recipe, one assembly, 8 slices) and quiches (Oven). Rolls "crafted": dumplings, cabbage rolls, rangoon, sushi have grid crafts; `rusticdelight:spring_rolls` and `brewinandchewin:scarlet_pierogi` have only the pot: add a grid craft from cooked parts (`_cooked_manual_only`, pattern in `K/farmersdelight/recipes.js` dumplings). S.
- R28: DONE: fig pudding Oven (`creativedelight:baking/fig_pudding`), brownie tray Oven, custards, rice pudding in the pot. To do, S: `neapolitan:vanilla_pudding` has only the grid craft and an egg solution mixing: add a pot recipe (egg, dried vanilla pods, milk, sweetener, bowl). `create_factory:waffle` base is smoked (`create_factory:uncooked_waffle`), not Oven: add `R.ceBaking([i.uncooked_waffle], i.waffle...)` and keep smoking. Use the words "baked base" where text says "plain bake" (grep docs and `baking.js` comments).

## R30 gilded sweets and meals - NOT BUILT, M
All gilded foods carry the upstream set (Regeneration II, Resistance I, Fire Resistance I, Absorption IV, Nourishment I). `ST/goldenfood/golden_values.js` sets hunger only. Owner table: `feature_writeup/golden_food.md` section 9 (gilded sweets and meals rows are the R30 values). Only the sweets and meals gilded rows are ruled for 1.4.0 here; the other rows are the owner's draft (row `food/types-and-tuning #24`, other audit).
Foods by golden_food.md section 10: sweets = cookie, pumpkin pie (cake slices are Java, `GoldenCakeBlock`); meals = bread. Ids: `goldenfood:enchanted_golden_{cookie,pumpkin_pie,bread}`.
Change: in `apply()` add an optional effect list for these keys: `fb.removeEffect(...)` for the 5 current effects, then regeneration amp 2 400 t, speed amp 2 1200 t, `farmersdelight:nourishment` amp 0 1200 t. Cans: `ST/goldenfood/can_types.js` holds copied effects of each can (a quarter of the food's time); regenerate with `/dumpfood` + `tools/gen_can_types.py`, so it needs a dump after the jar install.

## meals #75, cakes-and-pies #6, drinks #26, food-tuning #79, R27, R31 (family tool) - NOT BUILT, L
All in `tools/food_families.py`: `FAMILIES` 69-187, `SQUARE_SANDWICH` 192, `FAMILY_OVERRIDE` 198, `WARM_DRINKS` 211, `NO_FAMILY` 228, `classify()` 292-528, `RULES` 765 on (pie 910-945, sandwich 1031-1070, quiche 1107, drink 1188-1210). Then regenerate (`python3 tools/food_families.py`, writes `feature_writeup/food_families.md` and `kubejs/generation_scripts/food/food_families.json`).
1. R31: families `sandwich` (square, roll, burger, toast merged) and `wrap`. classify lines 424, 433, 435, 437, 439. Keep a rule-only marker for burger and toast (R8 patty + 6, R9 toast needed) as name checks, not families.
2. cakes-and-pies #6: `pie/sweet/{whole,slice}`, `pie/savory/{whole,slice}`, `pie/small`. Savory: `create_central_kitchen:truffle_pie(_slice)`, `oceanic_delight:sponge_cake(_slice)` (Sponge Pie), Hostile's `rottenpie`, `greenpie`, `ends_delight:chorus_flower_pie`; quiche keeps its own family. All other pies are fruit, chocolate, nut or sweet potato = sweet. Shepherd's pie stays a feast.
3. meals #75: 115 foods sit in meal families (rice 14, pasta 22, fried 9, plate 70). By sheet `feature_writeup/todo/food_drafts/meals.csv` column `meal_type`: new families `meal/meat` (46), `meal/fish` (28), `meal/veggie` (25), `meal/fruit` (1), `meal/other` (7 + 8 with no recipe; grilled strider = meat). Move out first: `biomancy:nutrient_bar` snack, `creativedelight:cheese_toast` sandwich, `hearthandharvest:hot_dog` sandwich, `farmersdelight:cooked_rice` ingredient/other, `oceanic_delight:fried_shrimp`, `oceansdelight:squid_rings`, `rusticdelight:fried_calamari`, `rusticdelight:fried_chicken`, `delightful:chunk_nugget`, `rusticdelight:fried_mushrooms`, `oceansdelight:honey_fried_kelp`, `hearthandharvest:street_corn`, `creamed_corn`, `glazed_carrots` -> snack / veggie; `hostiledelight:guardiansashimi`, `guardiantartar` -> fish. These moves are my proposal, inside "as many as possible".
4. food-tuning #79: `feature_writeup/food_family_review.csv` column `your_change` (70 rows). no family (NO_FAMILY): ancient_fruit, azalea_flowers, dog_food, ghost_charcoal, moss_clump, propelpearl, rainbow_jelly, soul_sprout. golden: blazingapple, copper_carrot, glowapple. chorus_fruit fruit/whole; cosmic_cod fish/raw; crab_bars and wrapped_cantaloupe snack; endersubstance, ice_cubes, icicle ingredient/other; fish_oil ingredient/sauce; ice_sickle frozen/popsicle; magma_gelatin sweet (dessert/other); mana_bottle drink/other; sweet_berry_meatballs meat/cooked; twisted_cereal kept.
5. drinks #26: smoothies sit in drink/juice (16) -> `drink/smoothie`; add `drink/lemonade`? (owner text has no list) - safe default: juice, smoothie, tea, coffee, milk (milkshakes, chocolate milk), warm, soda, other, matching the Kettle rule per family.
Pitfalls: these consumers read family paths as strings and must change in the same commit: `K/creativedelight/flavor_tags.js`, `ST/creativedelight/flavors.js` (`families:` lists), `K/roll_delight/tags.js` (fish families), `K/creativedelight/smoothie_tags.js`, `ST/creativedelight/smoothies.js`, `ST/moredelight/toast.js`, `item_dict.js` `t_food_family_*`, `tools/food_diversity.py` (Raspberry Pie diversity), `tools/gen_stack_sizes.py`, `tools/food_catalog.py`, `tools/food_dict.py`. grep `food_family/` and `sandwich/`, `drink/`, `meal/`, `pie/` before and after.

## R19 / drinks #25 (Kettle) - PARTIAL, L
80 drinks have a Kettle recipe (86 `farmersrespite:brewing` recipes; `K/farmersrespite/kettle.js`, `K/creativedelight/drinks.js`). The tank format takes 250 mB of one base fluid, up to a few items, one result. Two rows make 2 at once against "1 drink at a time": `builders_tea` x2 (kettle.js, base water): set to 1.
Missing Kettle rows, all buildable with `kettle(null, [items], drink, id, base)` and a `[drink, fluid]` BOTTLES pair (check `global.fluid` has the drink's fluid; if none, register as smoothies.js does):
- Lattes and milk: `quarkdelight:cloud_latte` (bottled cloud + cocoa, base MILKS); `create_confectionery:hot_chocolate_bottle` (chocolate bar + sweetener, MILKS); `create_confectionery:soothing_hot_chocolate` (marshmallow, base hot chocolate); `fruitsdelight:mango_milkshake` (mango + sweetener, MILKS); `hearthandharvest:chocolate_milk_bottle` (cocoa + sugar, MILKS); `corn_delight:creamy_corn_drink` (corn + sweetener, MILKS); `vintagedelight:nut_milk_bottle` (2 peanuts + sweetener, water).
- Juices: `hearthandharvest:{blueberry,cherry,glow_berry,raspberry,sweet_berry}_juice` (fruit + sugar, water; today only Vinery's apple press); `vinery:apple_juice` (apple + sweetener collides with `apple_cider` in the Kettle: apple + sweetener on water -> use 2 apple).
- Sodas and others: `ends_delight:dragon_breath_soda` (dragon breath + sweetener, water); `hostiledelight:soda`, `blazingale`, `sunsetade`, `marinecocktale` (2 to 3 items, water, from their pot recipes); `hearthandharvest:root_beer` (2 hanging roots + sugar, water; keep the Keg route); `abnormals_delight:cherry_cream_soda` (no recipe at all in the dump).
Not Kettle ("if possible"): 16 smoothies and 8 ice cream milkshakes are cold blended drinks (safe default: leave with the reason in the family rule), Vinery grapejuices (wine inputs), `dragontonic` (on the removal list), honey, syrup, milks, waterskin, potions.
Bulk rule (pot and mixer simpler, less efficient): the drink rule already doubles the inputs in the pot (drinks.js section comments); new rows need no pot change except where the pot is as cheap as the Kettle.
Faucet: Supplementaries faucet onto the Kettle is not covered by anything in code (only `compat/supplementaries/FaucetFit`, a visual fit). The Kettle tank is a Forge fluid handler (`compat/farmersrespite/KettleTank.java`, `mixin/farmersrespite/KettleTankMixin.java`); check in game that a faucet fills it, else a FaucetTarget behavior (Supplementaries 2.4.20) goes in `compat/supplementaries/`. Live check needed.

## dishes/ingredients #22, food-tuning #80 (honeycomb) - NOT BUILT, S
`honey_cake` already takes both. Bottle or honeycomb (choice slot `[i.honey_bottle, i.honeycomb]`): `honey_cookie` (`K/creativedelight/baking.js` COOKIES `['honey_cookie', i.honey_bottle]`), maple cookie (`K/rusticdelight/recipes.js`), `buzzier_bees:honey_bread` (its pot mirror row in `K/create/filling_pot_mirrors.js` and its craft), `vintagedelight:{chocolate_nut,deluxe,fruity}_granola_bar`, `vintagedelight:honey_roasted_peanut`, `miners_delight:nutritional_bar`, `supplementaries:candy` (replaceInput by id). Not: glazed_porkchop, maple_glazed_bacon, honey_fried_kelp, honey_waffle.
Older part of the row: honeycomb as a spread on toast (`moredelight:toast_with_honey`) and 2 sugar per comb in heated mixing.
Pitfalls: a two-item choice in a pot recipe becomes a choice in the Slice & Dice mixer too, where a bottle is turned into 250 mB `create:honey`; check the generated mixer recipe after `/reload` (a list may no longer convert, so the bottle would be a solid input). COOKIES `c[1]` goes to F.cookieBake, which must accept an array (it does for `i.t_...` strings; check `F._sweep`).

## dishes/meals #15, mod-additions #51 (Field Salad, Candied Salad, foraged tag) - PARTIAL, S
- `K/delightful/recipes.js` field salad = `[LEAF, LEAF, t_field_salad_green, t_field_salad_root, t_berries, t_field_salad_nut, bowl]`; tags set in `K/delightful/tags.js` 32-36; keys `LIB/item_dict.js:2825-2827`.
- New key `i.t_foraged = '#creativedelight:foraged'` (item_dict.js = Creative Common rebuild): `hanging_roots`, `#forge:mushrooms`, `vine` (+ `glow_lichen`, twisting/weeping vines), `#creativedelight:edible_seeds`. `#forge:mushrooms` holds 27 items including Botania's 16: safe default use as is. Not all of `#forge:seeds` (42, crop seeds).
- Replace `t_field_salad_root` by `t_foraged` in the recipe; remove the root key and tag. Carrot, onion, beetroot leave the slot by the ruling.
- Nut tag: today acorn + peanut. Add every nut item in the `fruit/nut` family (`#creativedelight:food_family/fruit/nut`) and `#forge:nuts`.
- Greens: rename to a shared `#creativedelight:greens` (cabbage leaf, dandelion greens, `#forge:salad_ingredients`, the green list) and use it in Field Salad and in `hostiledelight:csaladrecp` (silmesyrup + 2 fern + kelp + bowl): `R.replaceInput({ id: 'hostiledelight:csaladrecp' }, i.fern, i.t_greens, e)`.
- Spiked Tartare `hostiledelight:gtartarerecp` (bowl + 2 guardianpatty + cactus): cactus -> `[i.cactus_flesh, i.cactus_steak]` (`#forge:crops/cactus` + steak), guardianpatty -> `i.guardianfillet` (5.2 H5). H1: Guardian Ratty goes; it is also in `hostiledelight:gburgerrecp` (-> fillet) and made by `hostiledelight:gpattyrecp` (remove): `global.removedItems` in `hostile_items.js`.
- Slime Syrup "cooking gives 2x": today only the grid craft `hostiledelight:ssyruprecp` (2 candied slime + honey bottle -> 1). Add `R.fdCooking([i.candiedslime, i.candiedslime, i.honey_bottle], Item.of(i.silmesyrup, 2), ...)`, keep the craft.

## hostile-delight #1 + mod-additions #6 (Mite Crust, Ender Cream) - NOT BUILT, M
Drop: only `endersdelight:mite_crust`, knife kills only. `mods/Hostile_Delight_0.2.2_1.19.2.jar` replaces `minecraft:entities/endermite` (always 1 raw endermite): empty that entry with `L.rewrite('minecraft:entities/endermite', ...)` in `K/hostiledelight/loot.js` as for the ghast tentacle. End's Delight's knife drop `ends_delight:raw_ender_mite_meat` comes from four loot modifiers in the repackedEnds jar: `ends_delight:add_endermite_meat`, `add_dried_endermite_meat`, `nd_add_endermite_meat`, `nd_add_dried_endermite_meat` (turn off all four; the crust's own is `endersdelight:scavenging_mite_crust_from_endermite`, keep).
Remove items: `hostiledelight:rawendermite`, `cookendermite` (smelting, smoking, campfire `cook_em_1..3`), `ends_delight:raw_ender_mite_meat`, `ends_delight:dried_endermite_meat` (campfire, smelting, smoking) and the salting mirrors; saves via the swaps json -> mite_crust.
Swap to `i.mite_crust` (13 recipes): hostiledelight `asouprecp`, `gchowderrecp`, `mmealrecp`, `mbutterrecp`, `cmiterecp` (2x cooked), `esubsrecp`; `ends_delight:food/ender_congee`, `food/ender_noodle` and their `*_cooked_manual_only` crafts (`K/ends_delight/recipes.js`, 2x dried); the cabbage roll ingredient tag and `K/salt/tags.js` (BBQ skewers take no endermite meat, skewers.js:57). `[dicts]` food_types.json entries in both mods.
Cookie clash: `mitecookie` (cookie dough + 2 rawendermite) and `uncanny_cookies` (cookie dough + 2 mite_crust) become the same recipe. Crawling Cookie is on the removal list (hostile_delight.md 5.3): remove `hostiledelight:mitecookie`, swap to `endersdelight:uncanny_cookies`.
Ender Cream (`hostiledelight:magicalbutter`): 55 XP points flat (today +5 levels, `MagicalbutterPlayerFinishesUsingItemProcedure`). Mixin in CD `mixin/hostiledelight/` on that procedure (as `DioxideDrownMixin`): cancel and `player.giveExperiencePoints(55)`. Cookie `hostiledelight:magicbuttercookie` (procedure `Magicbuttercookie...`, today +2 levels: 7 points): 12 per bake, 82.5 / 12 = 7 points each. Rename "Ender Cream" and "Ender Cream Cookie" (names script `kubejs/assets/creativedelight/kubejs/hostiledelight/names.js`), family cookie. Ender Substance: Ender Cream + dragon's breath for the tonic (5.2 H3): replaceInput `dragontonic` -> `minecraft:dragon_breath` in `esubsrecp`.

## dishes/meals #14, dish-merges #1, merges/dishes #10, #13 (patties and burgers) - PARTIAL, M
Tag `#creativedelight:patty` = beef, vegan, cooked vegetarian patty; `#creativedelight:veggie_patty` = tofu, cooked vegetarian (`K/creativedelight/patties.js`). Missing: `alexsdelight:bison_patty`. Buildable now: (1) merge `moredelight:loaded_hamburger` -> `vintagedelight:deluxe_burger` ("Loaded Burger") with `global.addItemMerges` (pattern `K/moredelight/item_merges.js`, `ST/creativedelight/swap_merges.js`) + swaps json; (2) Loaded Burger cheese -> `i.any_cheese`; (3) bison patty into the tag, patty family; (4) every burger recipe takes `#creativedelight:patty` except named ones; (5) rename vegan patty to Cave Carrot Patty (names script). Build detail: `feature_writeup/briefs/dishes_meals.md` 340-375, 722-745, 1137-1171. The remaining merge set is the owner's (Missing values).
Values (nutrition / saturation): hamburger 11/17.6, simple 8/12.8, egg 9/14.4, loaded_hamburger 13/20.8, Loaded Burger 15/28.5, cheeseburger 11/18.7 (Strength), deluxe_cheeseburger 13/26 (Strength), Vintage cheese 11/20.9, bison 12/26.4, kangaroo 12/24, vegetarian 12/19.2, vegan 11/17.6, cave 12/14.4, guardian 7/11.2.

## dishes/meals #24 (veggie omelette) - NOT BUILT, S
`K/brewinandchewin/recipes.js` 17-18 (mixer), 81 (`brewinandchewin:cooking/vegetable_omelet`, replaceInput), 82 (`vegetable_omelet_from_omelette_manual_only`): all take `i.carrot`. Use `[i.carrot, i.tomato, i.beetroot, i.any_bell_pepper, i.t_chilipepper]` (in the dict `i.tomato`, `i.beetroot` are the `#forge:crops/...` tags); add `R.replaceInput({ id: 'brewinandchewin:cooking/vegetable_omelet' }, i.carrot, VEG, e)`. The ruling keeps the normal recipe, so carrot stays in the list. Check key names in item_dict.

## dishes/meals #21, food-tuning #82 (meals open up) - PARTIAL, S
From meals.csv `open_to` (replaceInput by output): `farmersdelight:vegetable_noodles` any mushroom (pot done, heatless craft open), `hostiledelight:glowpasta` any raw fish, `neapolitan:adzuki_curry` any vegetable for carrot and pumpkin, `oceanic_delight:squid_and_pickles` any starch side, `oceansdelight:braised_sea_pickle` any mushroom, `rusticdelight:fried_mushrooms` any mushroom, `veggiesdelight:rice_and_vegetables` any vegetable for zucchini, `veggiesdelight:roasted_vegetables` any vegetable for baked potato, `vintagedelight:pad_thai` any pepper for ghost pepper. `ends_delight:ender_bamboo_rice` stays. "Not separately confirmed" for these nine (plan 4.19): safe default build. Pitfall: `#forge:vegetables` in two slots of one pot recipe is fine; do not add a tag slot that makes two dishes match the same inputs (rice_and_vegetables against roasted_vegetables: one has rice).

## food-tuning #83 (caviar) - NOT BUILT, S
`oceanic_delight:salmon_eggs` as an extra choice: `oceanic_delight:sea_pickle_roll` (`#forge:squid_tentacles` -> `[tag, caviar]`), `farmersdelight:salmon_roll` and `cod_roll` (slices), `oceanic_delight:shrimp_roll` (`#forge:shrimps`), `oceanic_delight:sea_salad` (kelp or seagrass slot, one only).
Pitfall: salmon, cod and shrimp rolls with 2 caviar + rice become the same grid recipe (2 slices + cooked_rice). Allow caviar in only ONE of the two slots (rebuild shapeless as `[slice, [slice, caviar], rice]`); the assemblies stay on slices.

## food-tuning #81 (seafood effects) - NOT BUILT, M
Values are the 4.19 list; the csv's own seconds are stale. No food of the list has any effect today except glow items. Mechanism: `global.foodValueCopies.absolute(key, { keepEffects: true, effects: [{effect, ticks, amplifier}] })` rows (`ST/creativedelight/food_value_copies.js`, one new file `ST/creativedelight/seafood_effects.js` generated from an ingredient table; Creative Delight jar + restart).
Ticks: salmon, cod speed 100; shrimp dolphins_grace 300; kelp water_breathing 100; guardian water_breathing 600 + regeneration 100; caviar regeneration 300; nether fire_resistance 300; crab resistance 300; sea pickle night_vision 300; squid water_breathing 300; fugu `alexsmobs:poison_resistance` 1200 + water_breathing 300.
By food: slices and rolls of the single ingredient as listed. Combined: `sea_pickle_roll` slice = night_vision 300 + water_breathing 300 (squid; kelp shorter, dedupe keeps the longest), whole x2; `amazing_salmon_roll` slice speed 100 + water_breathing 100 (kelp), whole 200 + 200; `kelp_roll` slice 100, whole 200; `fish_egg_roll` slice regeneration 300 + water_breathing 100, whole 600 + 200; `shrimp_roll` 300 + water_breathing 100; `kelp_encrusted_cod` speed 100 + water_breathing 100; `cherry_blossom_roll` has no seafood in its recipe (2 cherry blossom ingredients + rice): the ingredients decide, so no effect; the csv lists it with water breathing.
Every roll cuts into 3 slices already (kelp, sea pickle, caviar, salmon maki); FD salmon/cod rolls and the guardian, fugu, nether rolls have no slice item. Whole x2, slices x3 = 1.5x: matches the ruling.
"Then apply to every food the ingredients cover": raw and cooked whole fish, crab (`quark:crab_leg`, `cooked_crab_leg`, `quarkdelight:*`), guardian and squid items, Rustic calamari. Safe default: the csv list + its raw and cooked cut siblings + sushi; do NOT add to golden, canned (cans copy from food), pet-food `cozys-improved-cats:*` or salmonberry items (name match only).
Chopstick lengthening works on any effect the food gives (`Chopsticks.lengthen`). Chopstick tag: add `kelp_encrusted_cod`? no change ruled.

## food/seasoning #3, #22, 4.16 flavor cap - NOT BUILT, M
Config `CDConfig.java` 772-815 (`Food`): defaults `maxFlavors` 2 -> 1, `grilledFlavorSlots` 2 stays (1 + 2 = 3), both fallbacks in the getters. Hand edited copies: `config/creativedelight-common.toml` and `configs_edited/root_config/creativedelight-common.toml` hold the old maxFlavors: edit both (a changed default does not reach an existing file).
- Grilled +2 saturation: `ST/creativedelight/flavors.js` `grilled` add `saturation: 2` (comment "R20 no saturation" and the config comments change).
- Salt takes a slot: `Flavors.counted()` counts only the list; count `Salted` too: a `counted(ItemStack)` with `salted(stack) ? 1 : 0` used by `canAdd` callers (FlavorRecipe, addFromStation) and a refusal in Salt's craft: `mixin/salt/SaltingAppliedMixin.java` sees only `setSalted`; the craft itself needs a check in the salt member (`members/salt/.../Salting` canBeSalted) or a mixin returning false when `counted + 1 > cap`. The Create salting mixers (`creativedelight:createmixing/salting/*`) take unflavored inputs only.
- Grilled with cap 3: `Flavors.canCombine` still needs `combines` lists, so slots 2 and 3 are nearly unusable (only onion + garlic, sugar + ghost pepper). Safe default: on a food carrying an `addsSlots` flavor, skip the combine check.
- Pair bonuses removed: `global.flavorPairs = []` (keep the `$Flavors.pair` loop); tooltip `FlavorTooltip.java:35` and `compat/AppleSkinFlavors.java:43` then show nothing. With cap 1 the pair crafts in `K/creativedelight/flavor.js` 28-30 never match on a plain food: skip them unless the pair fits the cap.
- Skewers and meats share flavors, sugar dropped: remove `skewers` from `sugar.add`; give onion, garlic, ghost_pepper, cumin, pepper, chili and the sauces `families: ['meat/cooked', 'meat/cooked_cut']` + grilled skewers (a shared `meatFoods` const). Raw meat keeps its flavor when cooked only on the Grill (smelting drops NBT): give raw meats the tag only if carried, safe default cooked meats only.
- Grill any meat: `members/barbeques/.../block/GrillBlockEntity.java` `addItem` 282, `find` 252, `tick` 237-247. When no GrillingRecipe matches: take the SMOKING or SMELTING recipe of the stack when its input is in the raw meat families; raw meat tags to use: `#creativedelight:food_family/meat/raw`, `meat/raw_cut`, `fish/raw`, `fish/raw_cut` (`#forge:raw_meat` holds 2 items only). Output copies NBT as today, then `PackFlavors.addGrilled`. Time: recipe time (smoking 100 t). JEI: a dynamic page or none.
- Burnt meat: over-time branch makes `BBQItems.BURNT_SKEWER`; for meat it must be a stickless burnt item (Missing art) or vanilla charcoal as the safe default.
- PackFlavors and the overlay: grilled on a non-skewer item needs `FlavoredItemModel` to draw the overlay: verify in game.

## food/seasoning #12 (trades) - DONE for 1.4.0
Ruling "as now": salt `K/salt/trades.js`, six BBQ seasonings `K/barbequesdelight/trades.js` (butcher level 1, 12 emeralds -> 64). Close with the ruling; the rest is food_additions.

## dishes/pickles-and-ferments #5 (enzymes) - NOT BUILT, M
Needs one new item, e.g. `creativedelight:enzymes` (`i.enzymes` in item_dict.js, registered in `ST/vintagedelight/vintage_items.js` with `global.reg.forPack`), texture = Missing art. Brief: `feature_writeup/briefs/dishes_pickles-and-ferments.md` 86-110 (ids there use the old creativeengineering namespace: use creativedelight).
Recipes in `K/vintagedelight/recipes.js`: `R.foodGrinding(i.enzymes, i.mushrooms, e, 'enzymes')` (crushing, millstone, mortar). Block mirror: `R.foodGrinding(Item.of(i.enzymes, 2), [brown_mushroom_block, red_mushroom_block, mushroom_stem...], e, 'enzymes_from_block')`; remove `create:crushing/misc/scrap_brown_mushroom_block` and `scrap_red_mushroom_block` (same input, 2 mushrooms out), and Create Netherless/other fungus blocks only if in the pack's mushroom block tag. Mycelium: crushing -> dirt + enzymes at 10% (`Item.of(i.enzymes).withChance(0.1)`), crushing wheels only.
Vinegar: `K/vintagedelight/jams.js` 113-125: add beside the mushroom rows `[3 apple_mash, i.enzymes] -> 2 vinegar_jar` and `[apple_jelly, i.enzymes] -> 2` ("more vinegar per craft", number mine, safe default 2). `#forge:mushrooms` includes Botania's 16.

## farming/crops #16 (FM8) - PARTIAL, L
Built: `farm/VillageFarmCrops.java` + `src/main/resources/creativedelight/village_farms.json` (5 climate groups + auto, 54 templates), jigsaw pool elements only (`onServerAboutToStart` patches SinglePoolElement processors).
To do: structures in crops.md 989-996: Philip's Ruins, Take a Pillage camp and bastille, Towns & Towers outposts, woodland mansion, underground bunkers. Jigsaw ones: add their templates with group `auto` and share 1.0 (every field, no 50/50 split): needs a per-template option (`"templates": {id: {group, share, split}}`). Non-jigsaw ones (woodland mansion, Philip's Ruins pieces placed by code or legacy templates) are not reached: use a second hook that rewrites after placement (`StructurePiece`/template processor by template id). Biome choice: ruling says biome-fitting, wheat fallback; the climate groups already do this for `auto` (temperature, rainfall), and crops.md wants the wild crop biome tags. Safe default: `auto` groups; an empty group or a crop that cannot survive -> wheat. Farmer's Structures excluded.
Pitfall: only structures generated later change. Dimension check for bunkers (cave biomes fall in a climate group too).

## farming/crops #44 (below Y 48) - NOT BUILT, S
Ruling: half growth speed below Y 48; grow lights wait. `development/creativeAtmosphere/src/main/java/com/SaintAlfonzo/creativeatmosphere/seasons/CropSeasons.java:391` `onCropGrow(CropGrowEvent.Pre)` already denies by chance. Put the check in its own small handler there (it must run when seasons are off: `enabled()` returns early): overworld only, `pos.getY() < 48`, `random < 0.5` -> `Result.DENY`; skip types NETHER, END, CAVE, MUSHROOM and NONE (`typeOf(state)`), and skip `inExtraTick` double counting. Config `[crop_seasons]` neighbors `CalendarConfig.CROP_SEASONS`: `deepPenalty = 0.5`, `deepBelowY = 48`. Not `crops/CropGrowth.java` (that is the WTHIT percent line). Growth that fires no event (fruit leaves, some bushes) is not slowed; bone meal is not either.

## farming/crops #45 (tilled End Stone) - PARTIAL, M
Ender Crop already needs it. The End plants of the ends member (`members/ends/.../enders/block/`: saffron, amberveil `EndPlantBlock`, `ChorusFlameBlock`, `VoidpepperBlock`) survive on `#creativedelight:end_plant_soil_slow` (end_stone) and `..._fast` (`endercrop:tilled_end_stone`), set in `K/endersdelight/additions.js:62-68`, growth by tier (`EndSoil.java`). `ends_delight:chorus_succulent` is a separate mod block (FM's wild feature on end stone).
Ruling: every End crop requires tilled End Stone, ender foliage also survives on it.
Change: planting and growth need the fast tag; survival keeps both, or the wild patches (`creativedelight:wild/end_*`, on end_stone) would not generate and existing plants would break. So: `getStateForPlacement`/`BlockItem` refuse end_stone, `isFast` required in `randomTick` (ChorusFlameBlock 47-48, VoidpepperBlock 69-89). Foliage: add the soil to `chorus_succulent`, `chorus_plant`/`flower` and any End bushes: a mixin or `canSustainPlant`, list them with `/dumptags`. Off when endercrop is absent (slow tag then acts as tilled).

## farming/crops #25 (mini melon), melons-and-stems #4 (mini pumpkin) - NOT BUILT, L (one build)
Model: `members/delightful/.../delightful/block/CantaloupePlantBlock.java` (pick gives `delightful:cantaloupe`, seeds from `DelightfulBackportRegistry.CANTALOUPE_SEEDS`): give it constructor parameters (fruit id, seeds supplier, soil) and register `delightful:mini_melon_plant` + `mini_melon_seeds`, `delightful:mini_pumpkin_plant`, `mini_pumpkin_seeds`, `mini_pumpkin` block + item in `DelightfulBackportRegistry.java`.
- Note: a placed `mini_melon` on plain dirt random-ticks into a full melon (`MiniMelonBlock.m_213898_`): the ruling does not touch it, leave.
- Fruit: mini melon = existing `delightful:mini_melon` (repackedDelightful jar; board cut 6 melon slices `delightful:cutting/mini_melon`, hand 3, knife break 4 in `K/delightful/loot.js:15`). Row says match the mini cantaloupe: 4 slices: set the board recipe to 4. Mini pumpkin -> 4 `farmersdelight:pumpkin_slice`, board and knife.
- Soil: the cantaloupe grows on sand next to water; melon and pumpkin on farmland/grass (safe default: `state.is(BlockTags.DIRT) || farmland`).
- Seeds: from the fruit (shapeless fruit -> seeds as `creativedelight:shapeless/cantaloupe_seeds_from_mini`), wild spawn: `delightful:patch_mini_melon` exists in `wild_crops.json:123` (places the fruit block: keep); mini pumpkin has no wild rule: add to the `pumpkin` rule as a second feature, or seeds only from a pumpkin craft. Safe default: a pack patch copied from `wild/pumpkin` that places mini pumpkins.
- Also: compost values (`ST/delightful/compost_values.js`), crop_growth.json, crop_seasons.json (lines 59, 69, 155), physics families, seeds tags, botany pots data, soil_yield, food_dict index, names.
- Art: recipes in plan 4.17 (table) with sources (Fancy Crops v1.2 zip in resourcepacks, vanilla, Delightful); models by 4.17 text, mini pumpkin plant 2 uses UVs, no 6x6 files. sources.csv row per texture. Mini cantaloupe leaves (paler) replace `delightful:block/cantaloupe_plant` as a new texture, and the mini melon keeps the current one: so the mini cantaloupe models must point to the new file.

## melons-and-stems #1 (cantaloupe stem) - NOT BUILT, S
Block `fruitsdelight:hamimelon_stem` (stages 0-7) and `attached_hamimelon_stem` (pack blockstate `kubejs/assets/fruitsdelight/blockstates/attached_hamimelon_stem.json`, multi-side). Add models in `kubejs/assets/fruitsdelight/models/block/hamimelon_stem_stage0..7.json` (Fancy Crops `pumpkin_stem_fruit` shape / `stem_growth0-7`, tintindex removed) and the attached model with the two new textures (4.17 rows 1 and 2). Fancy Crops models are a resource pack's files: copy the shape, credit in sources.csv; check its license line.

## melons-and-stems #2 (eaten levels) - NOT BUILT, S
`delightful:sliced_mini_melon` (class `SlicedMiniMelonBlock`) exists in the repackedDelightful jar (`net.brnbrd.delightful.common.block.MiniMelonBlock.m_6227_`: a knife right-click sets the sliced block at bite 1 and gives one slice; bare hand = FAIL). `CantaloupeBlock` does the same with `sliced_cantaloupe`. Change: a mixin on both `use` methods (member `delightful/.../mixin/`, beside `DelightfulInitMixin`): knife right-click removes the block and gives all 4 slices at once (safe default, matches the knife break in `K/delightful/loot.js:12,15`), never the sliced block. Then existing sliced blocks: convert by swap to the whole block or leave as is (safe default: leave registered, hide). `food/PlacedFoodPickup.java:88-90` lists the sliced classes: drop the mini one. WTHIT/JEI world tabs that mention the bites: grep `sliced_mini_melon` (en_us.json in the delightful member).
Check: `delightful:sliced_melon` and `sliced_pumpkin` (full size) are not in the row: keep.

## farming/wild-crops #2 (soil families, FM13) - NOT BUILT, M
Rules file `K/_worldgen/wild_crops.json` (70 crops); ground lives in the features. Audit of the ground each feature tests today (pack and data features; the rest are Java features):
- sand or dirt tag: cabbage, beetroot (`creativedelight:wild/*`), turnip (veggiesdelight)
- dirt tag: broccoli, cauliflower, garlic, oats, peanuts, cucumbers, raspberry, cotton, sweet potato, zucchini, bell pepper, coffee
- grass block or grass-like soils tag: sweet berries, pumpkin, melon, adzuki, giant bell pepper (grass only)
- sand, terracotta, grass-like: mini cantaloupe, hamimelon
- sand: sea grape; pineapple (Java: sand below, survives on `#fruitsdelight:pineapple_grows_on` = sand, red sand, coarse dirt)
- end stone: 4 End spices, chorus succulent; survive check: sugar cane; blob ores: rooted dirt
- Java, FD defaults (dirt): carrot, onion, potato, tomato, rice (water), corn; trees and bushes: canSurvive.
Proposed soil families (write as a `soil` field per crop + a table in crops.md): coastal (cabbage, beetroot, turnip, sea grape, pineapple), field (dirt list), grassland (grass list), dry (cantaloupes), water edge (sugar cane, rice), tree and vine (canSurvive), end.
FM13 build, data only: `farmersdelight:wild_crop` configs have an optional `floor_feature` (verified in the FD class `WildCropConfiguration`; it runs first, over the same spread). Add to `wild/cabbages.json` and `wild/beetroots.json` a floor feature = simple_block gravel with a predicate on a stony tag at the block and air above; to a new `wild/pineapple.json` a floor feature sand on `#minecraft:dirt`. Then the crop predicate must accept gravel.
Pitfall 1: FD `WildCropBlock.mayPlaceOn` takes only the dirt and sand tags and simple_block checks survival, so cabbages and beets never stand on gravel: small mixin in CD farmers member for the two blocks (tag `#creativedelight:wild_coastal_soil` with gravel).
Pitfall 2: `floor_feature` places at the spread position itself, not below: use offset 0 with "block above is air", y_spread 3.
Pitfall 3: pineapples must switch from the Java feature `fruitsdelight:pineapple` to the pack feature; keep the rarity (read the placed feature's chance from `tools/gen_crop_worldgen_table.py` JAVA_PLACED).
Then regenerate `python3 tools/gen_crop_worldgen_table.py`, run `tools/test_wild_crops.sh`, new chunks only.

## Other 1.4.0 lines of 4.16 not tied to a listed row
- FM12 (`farming/wild-crops #1`): agent proposes a number per crop: needs the generator's density table; owner sees it before it is built.
- DI12: list for approval before any rename (below, Missing values).
- CK2 can values and FM9: after Raspberry Pie, not here.

## Missing values, art, and inferred parts
- Burger and patty merge set (dish-merges #1, merges/dishes #10 and #13): "owner-directed in game". Options in the final report.
- Soup and stew names (DI12): approval list. Soups whose recipe holds meat or fish: Chicken, Noodle (pork), Pumpkin (pork), Corn (raw meat or mushroom), Guardian, Shulker, Bat, Calamari, Caviar Noodle, Aurora (mite), Pufferfish Broth. Bone broth alone is not counted. Stews without meat: Mushroom, Adzuki, Slime. Recipe text scan; check each before a rename.
- Art: enzymes item, sourdough bread block, burnt meat, (Ender Cream items keep their sprites).
- Inferred, not verified in code or game: a faucet filling the Kettle; the salt member's craft check point; the effect of a [bottle, comb] choice on Slice & Dice; structure list of FM8 (taken from crops.md); overlay of Grilled on non-skewers; numbers marked "safe default" or "number mine".
