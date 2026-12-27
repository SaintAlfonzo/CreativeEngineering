# Audit D: older food rows against the code (2026-12-27)

Read-only audit, code and dump lookups only (dumps of 2026-12-27 in kubejs/exported/). No build, boot or test was run; nothing here is confirmed in game.

Path shorthand (repo-relative):
- K = kubejs/data/creativedelight/kubejs (CD server scripts, by mod; /reload is enough). The brief's path
  development/creativeDelight/src/main/resources/data/creativedelight/kubejs does not hold them.
- FS = development/creativeDelight/src/main/resources/kubejs_startup (CD startup; CD build, install, restart)
- C = kubejs/assets/creativedelight/kubejs/<mod>/{client,names,jei_info,tooltips}.js
- B = kubejs/data/creativebrewing/kubejs (Creative Brewing server scripts)
- J = development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight
- DICT = development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/_lib/item_dict.js (new keys: Common rebuild)
- SW = development/creativeDelight/src/main/resources/data/creativedelight/swaps
- REMOVED = kubejs/startup_scripts/removed/removed_items.js
In snippets: R = global.NCH.forPack('creativedelight'), F = global.CD.food(e), i = global.item, t = global.tags, e = event.
Food values: rows in global.foodValueCopies ({absolute:{nutrition,saturationMod,alwaysEat,effects,dropEffects,...}}), applied by FS/creativedelight/food_value_copies.js.

## 0. Bug found on the way: the patty swap narrows meat tags
File: K/creativedelight/patties.js, first recipes block: `R.replaceInput({input: i.beef_patty, not: ...}, i.beef_patty, i.t_patty, e)` and `R._replaceInAdded({input: i.beef_patty}, ...)`.
The match is "ingredient accepts the beef patty", so slots holding a wide tag (#forge:cooked_beef, #creativedelight:food_type/cooked/meat) are replaced too. In the dump about 41 recipes have #creativedelight:patty where any cooked beef or meat was allowed, so steak no longer works there. Seen: steak_and_broccoli, steak_and_potatoes, beef_stew, steak_sandwich, taco, nachos, Supreme pizza, vintagedelight:meat_pizza, stuffed_zucchini(s), turnip_beef_stew, turnip_cake, coffee_braised_beef, steak_fries, steak_with_mushrooms, dog_food_cooked_manual_only, cat food, dumplings, barbecue_stick, grilled_beef_skewer, tamale, stuffed_potato, stuffed_burrito, corn soup, horror lasagna.
Fix: swap only slots whose ingredient is exactly the single item farmersdelight:beef_patty (compare ingredient JSON), or keep the swap to a list of recipe ids. Check after: `rxD.py in creativedelight:patty` should list only real patty recipes (burgers, patty sandwiches). The tofu swap below it uses the same helper: check veggie_patty the same way.

## 1. Rows

### largecontent/mod-additions #21 (RSP-02) - code right, test stale. S
Dump: 86 farmersrespite:brewing recipes, all under creativedelight:farmersrespitebrewing/. History: 48 -> 84 (2026-11-19) -> 95 (2026-11-21, 408a02adf) -> 86 (e674aa9c4: one recipe for any milk drops 8 copies, sea pickle tea on either juice drops 1). feature_writeup/testing scratch_run_2026-12-26.md line 72 agrees.
Change: row RSP-02 in tools/scratch_query/batches/r1201d/rows/RD.qb (and any r1226 copy), 95 -> 86, and farmers_respite.md; close with mod-updates #2.
Pitfall: food/drinks #7 adds 2, other Kettle rows add more. Better pass rule: no `needwater`, no `farmersrespite:brewing/` id, count equals the dump.

### baking/baked-goods #1 - partial. S
K/creativedelight/baking.js, "Bases":
- `R.createCompacting(i.pie_crust, [i.any_dough x3, milk 250 mB], ...)`. Do not press dough into crust: same input as creativedelight:createpressing/uncooked_waffle_from_dough and uncooked_waffle_hammering.
- `R.fdCutting([i.dough_block, i.sweet_potato_dough_block, i.oat_dough_block], i.any_knife, Item.of(i.cake_base, 3), e, 'cake_base_from_dough_block')`.
Cake sequenced assemblies are out of 1.4.0 (R24).

### baking/baked-goods #4 - not built. M (CD rebuild)
Add a pie assembly in the CD food helper (cd_food.js), called from pieBake: `F.assemble(i.pie_crust, [flavor, flavor, flavor, SWEET, SWEET], output, 1)`. Chorus pie: chorus_fruit + fill 250 mB chorus juice, 2 loops.
Transition items: rows in FS/creativedelight/cd_transition_items.js for apple, chocolate, chorus, mulberry, pumpkin, rose hip, salmonberry, durian, pineapple, sweet berry cheesecake, sweet potato, truffle, Hearth raspberry / grape / peanut butter, and the pies of #13 and #14. Not tarts, hand pies or sponge pie.

### baking/baked-goods #5 - partial. L
Done: the double chocolate cake recipe.
Left: (a) hide aloe, passionfruit, yucca, pumpkin and sweet berry cake slices (i.<x>_cake_slice; no recipe in the dump) in REMOVED near line 156; (b) rename i.mangosteen_cake "Mangosteen Platter" (recommended name in the row); (c) dragon egg cake (ruling 2026-11-18: slice = Regeneration III, Strength III, Resistance III for 3 min + 1 min creative flight; inputs liquid dragon egg, half dragon egg shell, dragon's breath, dragon scale, frosting, dough): CakeBlock in CD, flight effect in Common. Art missing. Slice placeables are the display_delight key, out of 1.4.0.

### baking/baked-goods #6 - partial. S
Left: `R.ceBaking([i.uncooked_waffle], Item.of(i.waffle, 1), e, 'waffle', F.ware.sheet)`; names "Lemon Pie" and "Fig Pie" (from Tart; pot recipes farmersdelight:cooking/lemon_tart, fig_tart). New sprites wait for art.

### baking/baked-goods #10 - not built. S
K/architects_palette/recipes.js: line 25 knife input -> i.crustless_bread_block; drop the crustless stonecutting at line 28; add `R.shaped(Item.of(i.bread_slab, 6), ['BBB'], {B: i.bread_block}, e, 'bread_slab')`. Bug: i.bread is a tag, so the saw and knife 16-bread recipes are missing from the dump: use i.minecraft_bread.

### baking/baked-goods #13 - not built. S/M
Whole cherry pie `create_central_kitchen:cherry_pie`: copy create_central_kitchen/truffle_pie_item.js (FS), new DICT key i.cherry_pie, item model, name, PIES row, `F.pieSlice(i.cherry_pie, i.cherry_pie_slice)`. The dump has no recipe for cherry_pie_slice nor truffle_pie_slice: add the truffle pieSlice too. Can row: tools/gen_can_types.py.

### baking/baked-goods #14 - not built. M
Whole blueberry and green apple pies on Delightful's placed blocks (BlockItems, new FS/delightful/pie_items.js, pattern as #13). Hide crimson berry, nightshade berry, gloomgourd and source berry pie slices, crimson_berry_sack, nightshade_berry_sack. forge:fruits/green_apple is empty: the green apple pie waits for merges/fruit #2.

### baking/baked-goods #17 - done except art. S
Only the per-dough textures are left.

### baking/sweets #1 - done for existing gummies (recipes kept, R26). New fruit gummies need art. S
### baking/sweets #2 - not built. S (art missing)
quartz_rock_candy, amethyst_rock_candy, echo_rock_candy in new_foods.js (creativedelight: namespace). Recipe as delightful:cooking/rock_candy: 2 gems + sweetener, stick container; 4 / 0.5, Speed 6 s, returns the stick.

### cakes-and-pies #1 - not built. M (one mixin)
- K/ends_delight/recipes.js: `R.fdCutting(i.dragon_egg, <minecraft:nether_star key>, [i.liquid_dragon_egg, i.half_dragon_egg_shell], e, 'crack_dragon_egg')`, after ends_delight:crack_non_hatchable_dragon_egg. Check that the helper takes an item tool.
- Rename "Non Hatchable Dragon Egg" -> "Artificial Dragon Egg": new kubejs/assets/creativedelight/kubejs/ends_delight/names.js (pattern: hostiledelight/names.js).
- Tooltip "Can be cut with a Nether Star" on both eggs: C ends_delight/tooltips.js (tipLine).
- Dragon egg on every kill: a grep for EndDragonFight and dragon_egg found no hook. Mixin on EndDragonFight.setDragonKilled (previouslyKilled check), config toggle.
- The artificial egg's own craft exists (4 obsidian, 4 end crystals, dragon tooth).

### dishes/jams #3 - partial. S
Merge upgrade_aquatic:mulberry_bread -> fruitsdelight:jelly_bread in SW/merges_*.json; remove recipe upgrade_aquatic:mulberry_bread; add a shapeless [i.t_bread, #forge:jams] only if jelly_bread's own craft misses Vintage jam; drop FS/upgrade_aquatic/compost_values.js:36, canned_mulberry_bread and its dict/type rows; rerun the generators.
Conflict: OR-R8 (2026-11-20) types it baked/misc; the row's merge is what is described here.

### merges/baking #1 - partial. S
K/supplementaries/recipes.js: pot recipe 3 batter + 2 sugar + 1 egg -> 4 i.pancakes, guarded by CD.on('rusticdelight'). Tag supplementaries:pancake_syrup is empty: fill it.

### dishes/meals #6 - not built. S
Glistering melon through the gilding helper clashes with goldenfood:golden_melon_slice (mixer 6 nuggets, arc furnace, grid ring). Safe default: no new route; Golden Melon Slice is the gilded one.
### dishes/meals #10 - partial. S
New kubejs/assets/creativedelight/kubejs/alexsmobs/client.js tooltip ("You're telling me a shrimp fried this rice?") and a JEI info page behind global.CD.qol('jeiInfoPages').
### dishes/meals #13 - done as a family (plan_finish_off R9). Close.
### dishes/meals #33 - built. Art left: potato_noodle.png, potato_noodles.png.
### dishes/meals #35 - not built. S
K/veggiesdelight/cooking.js, steak_and_broccoli_cooked_manual_only: side slot [cooked rice, i.mashed_potatoes, i.veggiesdelight_mashed_potatoes]; second recipe steak_and_broccoli_baked_cooked_manual_only with baked potato / baked vegetables. Do after section 0, which broke this recipe's steak slot.
### dishes/meals #37 - not built. S
Pancake coverings: JEI info page and tooltip. First read PancakeBlock in the installed Supplementaries (2.4.20) for what it accepts; I did not.

### dishes/pickles-and-ferments #2 - partial. S
oceanic_delight:squid_and_pickles: sea pickles and onion -> i.pickle. hostiledelight:gsandrecp and mcocktrecp go away with mod-additions #44.
### dishes/pickles-and-ferments #9 - not built. S
K/vintagedelight/recipes.js: remove vintagedelight:fermenting/century_egg_from_fermenting; `R.vdPickling(i.century_egg, [i.pickled_egg, i.coal], e, 'century_egg_from_fermenting', {time: 216000})`. Test VTD-35 changes.

### merges/dishes #5 - not built. S
K/brewinandchewin/recipes.js, cheesy_pasta_cooked_manual_only: add i.bone_broth.
### merges/dishes #8 - done, apart from section 0.

### drinks #19 - not built. S
Prickly pear juice: REMOVED:379 hides it always. Hide only when !global.has.mod('ecologics'); config/delightful-common.toml:118 prickly_pear_juice=true, same edit in configs_edited/root_config; JUICES row in drinks.js on the same condition.
### food/drinks #2 - done apart from art (recolors). Placeables: display_delight key.
### food/drinks #7 - partial. S
Two Kettle rows on MILKS: creamy corn drink [i.t_crops_corn, i.any_sweetener_drink]; cloud latte [i.bottled_cloud, i.cocoa_beans] with container i.bottled_cloud (quarkdelight:cloud_latte has no remainder). RSP-02 count becomes 88.
### food/drinks #13 - not built. S (row still Pinned; ruled 2026-12-17: milkshakes clear all negative effects)
Milkshakes: neapolitan adzuki, banana, chocolate, mint, strawberry, vanilla; fruitsdelight:mango_milkshake; delightful matcha and salmonberry. New tag (for example creativedelight:clears_harmful); the food_family/drink/milk tag also holds other milk drinks. Finish-event handler in CD, pattern J/food/BrainFreeze.onFinish: remove effects with category HARMFUL that are curative by milk (pattern: EffectClearingDrinkItem). Tooltip line.
Pitfall: brain_freeze rolls on the same event; exclude it or fix the order, or the milkshake cures its own freeze.

### farming/crops #50 - not built. S (CD rebuild)
HHBlocks.java:71 CORN_HUSK_BUNDLE: new Block -> new RotatedPillarBlock, same properties (the pillar() helper at 141 uses wool properties, do not use it). Blockstate hearthandharvest/blockstates/corn_husk_bundle.json: axis=y; axis=z {x:90}; axis=x {x:90,y:90}. Placed blocks load as axis y.

### farming/wild-crops #3 - code done, docs left. S
Pumpkin rule is `cold grassy forest !snowy`; wild rice is in _worldgen/wild_crops.json (warm wet !cliff + skylands_summer, since f40aa3809), so SQ-W4W-03's premise is wrong. Update crops.md V16 (line 1509), CR-52 (1730) and the test row.
### farming/wild-crops #4 - not built. S
kubejs/server_scripts/economy/wandering_trades.js 36-43: add i.strawberry_pips, i.salmonberry_pips; drop the coffee bean comment (34-35). Docs: crops.md V5, V18, CR-84; wandering_trader.md.
### farming/wild-crops #10 - done (bell pepper, coffee, cotton `warm dry grassy`; SQ-RD-26 passed in r1204). Close; bullet due.

### fruit #5 - not built. S
Foods with rage_aura in the dump: fruitsdelight mango_jello, mango_jelly, mango_milkshake, mango_salad, mango_tea; creativedelight mango_pineapple_smoothie, orange_mango_smoothie, peach_mango_smoothie; creativedelight:canned_mango_salad.
Drop it: Fruits Delight rows in FS/fruitsdelight/fruits_foods.js (dropEffects); smoothies in FS/creativedelight/smoothies.js 34, 42, 44; the can follows from gen_can_types after a new dump (FS/fruitsdelight/can_types.js:1860 is generated). Add rage_aura to vintagedelight:ghost_pepper (owner's candidate; 10 s is my default). CommonConfig.java:461 lists rage_aura=1. Update fruit.md section 5.

### trees #8 - not built. S/M (Creative Atmosphere rebuild, client)
Leaf piles of the 13 Fruits Delight trees (immersive_weathering:fruitsdelight/<fruit>_leaf_pile) take the first blockstate variant's texture, which is `_flowers`. Immersive Weathering's ClientDynamicResourcesHandler gets it from Moonlight RPUtils.findFirstBlockTextureLocation. Client mixin next to IwLeafPileReplaceMixin (register in creativeatmosphere.mixins.json, client): when the result ends in _flowers or _fruits and the _leaves texture exists, return _leaves. Read from bytecode (javap), not tried. No art.
### trees #9 - built as gameplay/blockrunner #15 and #16 (LeafPileModels.java). Close, point there; look check CQ-PS15B-05.

### mod-additions #14 - not built. S
Recipes that take rolls: farmersdelight:rice_roll_medley_block, rusticdelight:rice_roll_royale, creativedelight:shaped/legendary_roll_medley, mythical_roll_medley, and their assemblies. New tags creativedelight:sushi_rolls and sushi_roll_slices. Do not use food_family/roll: it holds dumplings, pierogi, cabbage rolls, takoyaki, egg rolls.
Pitfall: with every slot open the medleys become the same recipe. Default: each keeps one signature slot, the others open.

### mod-additions #43 - not built. M, after #44
Hostile Delight adds literal tooltip lines in appendHoverText on 69 item classes, so removeTooltipKey cannot reach them. Drop literal lines for namespace hostiledelight in one ItemTooltipEvent handler (lowest priority) in CD. Effects sit in about 42 on-eat procedures (hostile_delight.md 2.2): give the roughly 33 plain ones as food properties (absolute rows) and cancel their procedures by mixin; keep code for the 9 specials with a tooltip line.
### mod-additions #44 - partial. M
Done: prepared sea pickle, frozen flesh, the ghast line.
Remove (ids hostiledelight:): magmajelly (mjellyrecp), guardiansoup (gsouprecp; Ocean's guardian_soup stays), guardianpatty (gpattyrecp), guardianburger (gburgerrecp), guardiansandwich (gsandrecp), guardiancookie, magmacookie, pearlcookie, mitecookie, hostiledelight_soda (sodarecp), blazingale (blazingalerecp), marinecocktale (mcocktrecp), dragontonic (dtonicrecp), sunsetade (sunsetrecp).
Files: FS/hostiledelight/hostile_items.js, K/hostiledelight/recipes.js, K/creativedelight/baking.js 83-85 (four cookies), FS/creativedelight/drinks.js:99, jar_tags.js, K/salt/tags.js, soft_fluids guardiansoup.json + SW/soft_fluids.json, the type/stack/family generators, names.
Also: magicalbutter -> "Ender Cream", magicbuttercookie -> "Ender Cream Cookie"; raw/cooked endermite inputs -> endersdelight:mite_crust (mbutterrecp, esubsrecp, mmealrecp, asouprecp, gchowderrecp, cmiterecp); esubsrecp dragon tonic -> minecraft:dragon_breath; cream XP 55 flat and the cookie share need the procedure cancelled.
Note: food_family_review.csv (2026-12-26) types the Guardian Sandwich and Burger as sandwiches; the removal rulings are 2026-11-04 and 2026-11-25.
### mod-additions #45 - not built. S/M
Names: ardentsauce "Blazing Sauce", blazecookie "Blazing Cookie". baking.js:83 cookie input i.blaze_rod -> i.blaze_powder. Remove hostiledelight:ardentsaucerecp; new: apple sauce jar + 2 blaze powder + bowl, jar returned. flavors.js ardent_sauce: name Blazing Sauce, Fire Resistance I 30 s, id kept. Blazing Apple shows its effects (with #43). Fix HTD-20.
### mod-additions #50 - not built. S
hostiledelight:grollrecp and grolllrecp do not parse (shapeless with pattern/key): override with data files. Add `R.shapeless(Item.of(i.guardianroll, 2), [i.guardianfillet, i.guardianfillet, i.cooked_rice], e, 'guardianroll')` and `F.assemble(i.cooked_rice, [fillet, fillet], Item.of(i.guardianroll, 3))`. Spiked Tartare (gtartarerecp): guardianpatty -> guardianfillet; needed before #44 removes the patty.

### mod-additions #59 - built since 2026-11-14 (hearth/salt/LickableSaltBlock.java 16/12/8/4 px stages, then air + 1 salt). HH1's "four textures" premise was stale. Owner look and docs left. S
### mod-additions #61 - partial. S
K/hearthandharvest/machine_tags.js 12 to 19: t_hh_crateable has only egg and turtle egg: add #forge:eggs. t_hh_bottles has 26 items: add foods whose remainder is minecraft:glass_bottle (106 missing in the dump) minus the wines and alcohol, which belong on racks (J49).
### mod-additions #64 - partial. S
Wheat is in 3 keg recipes: creativebrewing:fermenting/beer_from_water and mead_from_honey (B/brewinandchewin/alcohol.js 46-51), brewinandchewin:fermenting/vodka_from_water (remove and re-add). Wheat -> 2 hops, only when Hearth is on. 4 ingredient slots: all three fit. WTHIT growth line for the hops vine in CD compat/wthit. Paler vine texture: see missing art.

### mod-integration #107 - not built. M (Creative Brewing rebuild)
Remove the Dragon Tonic item (with #44); add Dragon Brew item and fluid beside the other Brewin drinks (members/brewin: BnCItems, BnCFluids, BnCFluidTypes, BnCFoods). Keg in two steps through `R.bncFermenting` in alcohol.js: dragon breath fluid -> Dragon Tonic fluid -> Dragon Brew; also the spout/drain list, alcohol_drinks.js, stack 32, tankard. Approved texture: feature_writeup/renders/dragon_brew/out/dragon_brew_beer_rank.png (sources.csv row). Step 1 default: upstream's chorus fruit, amethyst shard, Ender Cream. Step 2: missing value.
### mod-integration #108 - partial. S
Golden foods in the dump that are not always edible: miners_delight:golden_nutritional_bar, farmersdelight:gleaming_salad, rusticdelight:golden_coffee_beans, and the cans of the first two. Add absolute rows {alwaysEat: true}; cans follow after a new dump.

### ports/vintageport #6 - not built. S
New K/vintagedelight/trades.js, copy of K/rusticdelight/trades.js: `t.sell(e, t.RARE, [i.magic_peanut], {emeralds: 48, maxUses: 3})`, headers requires vintagedelight and morejs, guard CD.on('vintagedelight').

### canning #23 - not built. S
tools/gen_can_types.py:437 canned_stuffed_bell_peppers: delete, add to its REMOVED list (498), rerun. SW/cd_namespace.json names the id: map it to a medley can so saves keep something. The three medley cans (429-434) stay.
### canning #27 - not built. S
J/food/CanServings.finishServing: server-side sound when a full can (not partial) is opened. CD has no sound file; default vanilla SoundEvents.IRON_TRAPDOOR_OPEN, high pitch.
### cans/canning #19 - partial. S
raw_fruit and dessert already have a sugar variant (gen_can_types.py 82-107). The salad section gives every salad vinegar, so canned_fruit_salad and the mango / exotic fruit salad cans take vinegar. Per-can override as canned_oatmeal has (line 139): extra=[('_sugar', SWEET, 5, 1)]. raw_fruit also offers vinegar: keep unless ruled otherwise. The row asks for a list per section: lines 82-107 are that list.
### cans/canning #20 - partial. M
Ten Canned Goods cans carry code effects: pufferfish, poisonous potato, spider eyes, rotten flesh, chorus fruits, honey bottles, glow berries, golden apples, enchanted apples, suspicious stew. Left: golden and gilded apple cans copy the source's scaled effects instead (cancel the code effect); suspicious stew gives 3 random brewable effects, 5 s, level II (I where no II). food.md 3.18.

### cooking/oven #2 - done. tools/recipe_clash.py --output creativedelight:oven, run 2026-12-27: 0 clashes over 17451 recipes. Close; update oven.md.
### cooking/oven #6 - partial. M
No oven recipe: delightful:cantaloupe_bread, farmersrespite:nether_wart_sourdough, neapolitan:banana_bread, veggiesdelight:garlic_bread, buzzier_bees:honey_bread, hostiledelight:glowbread, create_factory:waffle, hearthandharvest:waffle, the 7 Create rolls (R28: base in the Oven, topping by Spout). mulberry_bread goes with dishes/jams #3. Add R.ceBaking rows in K/creativedelight/baking.js.
### cooking/oven #7 - not built. M
118 baking recipes, no smoking mirrors. New K/creativedelight/oven_smoking.js: each minecraft:smoking food recipe (160 in the dump) as `R.ceBaking([input], result, e, 'smoking/<path>', {...})`. Recipes added by KubeJS in the same event may not be seen by a recipe walk: check the count after /reload. Only lasagna, quiche and fig pudding move from the pot in 1.4.0 (R22, R24, R28).
### kitchen #42 - not built. M
Data exists: tag creativedelight:chopstick_foods (K/roll_delight/tags.js 13-73), logic members/roll/.../logic/Chopsticks.java (Finish event, 1.5x effect length). Missing: the JEI page listing those foods with the bonus.
### kitchen #43 + storage-and-item-loss #16 - not built. M/L, build together
SoL Apple Pie's FoodContainerItem (com.tarinoita.solsweetpotato, nested in the solRaspberryPie jar) picks its best slot. CD has only LunchboxFoodOnlyMixin on it. Needs a mode in the box NBT, a mixin on the slot choice, a screen button (J/lunchbox/client) and LunchboxTooltip lines (random: worst to best range; ordered: effective diversity). Default mode is open in the row; safe default: today's best slot. Raspberry Pie's SlotChoice.java is about effect slots, unrelated.
### items/storage-and-item-loss #14 - not built. M. Missing value, below.
### food/placeable #3 - out of 1.4.0 (display_delight key, R10).
### food/placeable #4 - partial. S
Potato dough block: FS/creativedelight/baking_ingredients.js 25-30, DICT key, K/creativedelight/recipes.js:29 pair, kitchen_tags. Art missing.
### food/seasoning #1 - partial. M
salt:can_be_salted has 285 items and no intermediates, but K/salt/tags.js is meat and fish focused: many vegetable dishes, soups, stews, pasta, plates, rolls are out. Build the tag from food families (without bone broth, cooked rice, tomato sauce, sweets). The nutrition cap waits on food/types-and-tuning #1.
### food/seasoning #5 - partial. S
Sugar flavor is built. Left: feature_writeup/seasoning_effects.md, one row per id in flavors.js.
### seasoning #40 - done: J/salt/SaltLayerMelt.java 47-73. Stale text: item_merges.md 515-519, and the note in kubejs/assets/creativecommon/jei_world/salt/manual.json that says salt dust does not melt ice.
### textures/food #5 - not built. M. Missing value, below.
tools/gen_comfort_nourishment.py build()/decide(): form fallback after decide returns None (comfort_nourishment.md 11.1, 11.2, 11.6).
### creative-delight-members #3 - not built. S. Missing value, below.
### ingredients #45 - not built. S
FS/minecraft/food_values.js: `global.foodValueCopies.fermented_spider_eye = {from: 'spider_eye', effects: false}`, plus a food type row.
### dairy-fats-and-batter #2 - done (fats/WhaleOilCauldronBlock.java, K/creativedelight/fats.js:50, hearthandharvest/recipes.js:13, salt.js:11). Move to Testing.
### dairy-fats-and-batter #6 - not built. M
Cow milk tank, 16 mB/s to 1500 mB: J/farm, beside farm/bucket/WoodenBucketMilking.java. Store last time and amount on the cow, compute lazily; cover bucket, wooden bucket, FD milk bottle and the machine milkers; config; WTHIT line.
### sweets #12 - not built. S
J/food/BrainFreeze.onFinish: after the COLD_FOODS test, return when the player has creativeatmosphere:frost_immunity (look it up by id like effect(), CD must not need Atmosphere), before the roll counts.
### jars #16 - not built. S/M
Mason jars pick up already. Pickling Jar (vintagedelight:fermenting_jar): add to b.t_cookware_pickup, K/creativedelight/kitchen_tags.js 38-40, guarded. Pitfall: FermentingJarBlock.onRemove (line 51) always calls drops(): with keep-contents the items would drop and stay in the jar. Guard it with CookwareContents.keeping(be). Dupe test needed.
### items/jars #11 - done for FD jams (members/vintage FdJamJars.java, vintagedelight:fd_<fruit>_jam_jar). Close.
### items/jars #14 - not built. M/L
Mixed 2x2 jars: new mixed_mason_jars block with a block entity of 4 stacks, model from each jar's one-jar model; entry in MasonJarBlock.canBeReplaced / tryPlaceJar and FdJamJars.onUse; drops from the block entity; PlacedFoodPickup STACK_CLASSES; WTHIT. No art.
### item-physics #30 - not built. S
vintagedelight:golden_egg is in family organic: row in tools/item_physics_overrides.csv -> metal, rerun the generator.

## 2. Suggested order
patties.js first (meals #35 depends on it); #50 before #44; #44 before #43 and #107; dump, then gen_can_types for all can rows (baked-goods #13, jams #3, fruit #5, #108, canning #19, #20, #23) in one pass.
