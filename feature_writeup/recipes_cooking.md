# Cooking recipes: flour and dough, fluids, prepared meals, golden food, ruby chocolate, cultivated meat

Part of backlog row 20 (recipe progression), split per folder. This one covers `kubejs/server_scripts/cooking/`
`cooking.js`, `golden.js`, `chocolate.js` and `cultivated_meat.js`. The rest of the folder has writeups: `baking.js` in
[oven.md](oven.md), `canning.js` in [cans.md](cans.md) and [can_parity.md](can_parity.md); the fried egg and cooking oil
fixes in [food.md](food.md); the sample syringe in [engineering.md](engineering.md) 2.5.

## 0. At a glance

| Part | Status |
|---|---|
| One flour and one dough (Create's), from crushing, pressure chamber, explosions; dough from water or eggs; bread blocks | DEPLOYED (in the 2026-09-27 initial commit; shipped since 1.0.3) |
| Cornmeal (new item): from corn and kernels on every crusher and PNC; required in tortillas and cornbread batter; a flour in pancakes, pies and cakes. Pie crust from 3 flour + milk by hand and compacting (×2 when built; the 2026-10-22 baking overhaul makes 3, [oven.md](oven.md)) | DEPLOYED (built 2026-10-19, shipped in 1.0.8; 2.1); recipe level scratch server PASSED 2026-10-22 (SQ-OF-04), RC-15 to RC-17 in game |
| Fluids: tomato sauce and melon juice by squeezer and bottler; sugar -> `#forge:sugar` in every recipe | DEPLOYED |
| Prepared food: about 25 meals get shapeless, sequenced assembly or mixing routes; FD's shaped ones removed | DEPLOYED |
| Golden carrot / apple by heated mixing and arc furnace; enchanted golden apple by assembly | DEPLOYED |
| Ruby chocolate with dragon's breath | DEPLOYED |
| Cultivated meat: sample syringe -> culture -> ×3 by mixing -> raw meat on the cutting board | DEPLOYED |
| Removals: vanilla smoker and cake, Quark crop crates, duplicate pie, egg, bread recipes | DEPLOYED; smoker made by Quark's deepslate / blackstone smoker recipes (F1), cake by the baking overhaul's recipes and slice reassembly (F2); both closed 2026-10-22 |
| Meals (TODO `dishes/meals` #1 to #3): heatless grid routes from cooked ingredients (rule in 2.3), all `_manual_only`; per-meal fixes (cooked eggs, tortilla wrap, dearer scrambled eggs, fruit tags, shaped burgers, one quiche); assemblies for 8 burgers, mutton wrap, fruit salad, shepherd's pie, horror lasagna, stuffed potato, crispy skewer, crawling sandwich, steak and potatoes | built, scratch server PASSED 2026-10-22 (SQ-OF-07, SQ-OF-08: ids, inputs, removed ids, one grid recipe per burger), DEPLOYED 1.1.01 (2.3); in game RC-55 to RC-64 |
| Meals (TODO `dishes/meals` #4, #7, #8): grid routes for 8 more pot meals plus dog food; squid ink pasta by two-fluid heated mixing; Fish and Chips fried in the pot with cooking oil from any whole fish (Fish Tempura and Fries removed since), PneumaticCraft's Thermopneumatic frying removed | built, scratch server PASSED 2026-10-22 (SQ-OF-09 to SQ-OF-11), DEPLOYED 1.1.01 (2.3); in game RC-66 to RC-69 |
| Drinks (TODO `food/drinks` #4 to #6): chorus juice fluid and its routes; berry matcha latte in the kettle and a grid recipe that keeps its bottle; glass bottles on CfB milk and cow jars | built, scratch server PASSED 2026-10-22 (SQ-DR-00 to SQ-DR-03: load, recipe ids, jar clicks), DEPLOYED 1.1.01 (2.2); in game RC-71 to RC-74 (JEI, kettle screen, sounds) |
| Bone broth routes and ice cubes (TODO `dishes/ingredients` #4, #5): grid routes for 6 more soups and stews (bone broth) and 7 mod pastas; ice hammered into 4 cubes, IE crusher 3; every ice food takes ice or cubes | built, scratch server PASSED 2026-10-22 (SQ-IN-01, SQ-IN-02), DEPLOYED 1.1.01 (2.3); in game RC-75, RC-76 |
| Cooking fluids (TODO `dishes/ingredients #2`): egg solution (1 egg + 250 mB milk -> 500 mB) with Create routes for dough, cornbread batter, pancakes, batter, scrambled eggs, vegetable omelet, potato salad, two custards, vanilla pudding and quiche; frosting fluid (mixer, compactor; the plain cake by mixer since 2026-12-26) | built, scratch server PASSED 2026-10-22 (SQ-FL-01, SQ-FL-02), DEPLOYED 1.1.01 (2.2); in game RC-77, RC-78. Needs a restart (new fluids) |
| Golden food real gold only, smaller machine discount (TODO `dishes/meals #9`) | BUILT 2026-10-21, scratch probe PASSED 2026-10-22, DEPLOYED 1.1.01 (2.4); RC-70 |
| Feast Plating JEI tab (TODO `dishes/meals #5` part a): what a placed feast gives per right-click, the container it takes and its leftovers | BUILT 2026-10-21, DEPLOYED 1.1.01 (2.3); RC-65 |
| Food grinding by hand: every grinding recipe of the pack's own goes through NCH `foodGrinding` (crushing wheels + Millstone + a mortar and pestle craft with the pack's own mortar); other mods' food milling gets mortar crafts from a generated catalog; hay bale on the Millstone | BUILT 2026-10-21, `mortar_probe.js` 33 checks pass, DEPLOYED 1.1.01 (2.1; the mortar and the catalog are written up in [kitchen.md](kitchen.md) 2.6) |

- **Pending:** everything built up to 2026-10-22 (cornmeal millstone mirrors, `foodGrinding` mortar crafts, F8
  cornmeal fixes, the meals, fluids, bone broth and ice rows above) DEPLOYED with 1.1.01 (2026-10-22); later rows
  follow the changelogs (1.1.03 server and players, 1.1.04 client only, rest unreleased). No RC test has been ticked
  in game; RC-01 to RC-14 have never been run. Findings F1 to F7 (section 4); F1 and F2
  closed 2026-10-22 (removals kept).
- **Files to open:** [cooking.js](../kubejs/server_scripts/cooking/cooking.js) (lines 1-594; 597-1013 is the old
  `global.CE` copy, deleted 2026-10-22), [golden.js](../kubejs/server_scripts/cooking/golden.js),
  [cultivated_meat.js](../kubejs/data/creativedelight/kubejs/creativedelight/cultivated_meat.js).
- **Knobs:** none. Server scripts (`/reload`); the meal assemblies' incomplete items and the new tag keys are
  startup (`transition_items.js`, `item_dict.js`): restart.

## 1. Overview

Farmer's Delight and its add-ons, Create Central Kitchen, Create Confectionery, tmted and PneumaticCraft each bring flour, dough, juices and meals, often the same item twice. The pack keeps one of each,
gives every Create and IE machine a route for the common foods (usually a better yield than by hand), and adds two
loops of its own: gilding food with gold in machines, and growing meat from mob samples.

## 2. Reference

### 2.1 Flour, dough, bread

- **One flour, one dough:** tmted's flour and FD's dough are replaced by Create's in every recipe's inputs and outputs
  (`i.in_flour`, `#forge:flour/wheat`, `#forge:dough/wheat`).
- **Flour:** IE crusher wheat -> 2, hay bale -> 18; crushing wheels and (since 2026-10-21) the Millstone hay bale -> 13 +
  25 % 2; mortar and pestle hay bale -> 13, wheat -> 1 (Create's own wheat milling, through the mortar catalog); PNC
  pressure chamber wheat -> 3 at 1.5 bar; explosion crafting 1 per wheat (loss rate 50).
- **Dough:** flour + water bucket; Bottler 250 mB water per flour, 1000 mB per flour pile -> dough block; 3 flour + egg -> 6.
  FD's, tmted's and Create Central Kitchen's dough recipes and tmted's slime ball from dough are removed.
- **Cornmeal** (`creativeengineering:cornmeal`, KubeJS item `development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/cornmeal.js`, recolored-flour texture;
  tags `#forge:flour/corn` and `#creativedelight:flour_or_cornmeal` = wheat flour or cornmeal). From cooking.md:

  | Machine | Corn | Corn crate (9) | Kernels | Kernel bag (9) |
  |---|---|---|---|---|
  | Create crushing wheels | 1 + 50 % 1 cornmeal (1.5), 25 % 1 kernel | 13 + 50 % 1 (13.5), 2 + 25 % 1 kernel | 33.3 % 1 | 3 |
  | IE crusher (3200 RF) | 2, 50 % 1 kernel (replaces Corn Delight's corn -> kernels + straw) | 18, 4 + 50 % 1 kernel | none (see below) | 4 + 50 % 1 (4.5) |
  | PNC pressure chamber (1.5 bar) | 3 (as wheat -> flour) | - | 4 kernels -> 3 (0.75) | - |
  | PNC explosion (loss 50) | 1 (as wheat -> flour) | - | - | - |

  The IE crusher takes one item and can't roll its main output, so a single kernel (0.5) has no recipe; the bag
  gives the ratio. cooking.md's PNC note "(0.2, 3)" was read as "same as flour", whose recipes are 3 at 1.5 bar and
  1 per item at loss rate 50. The millstone mirrors the four crushing-wheel recipes (corn, crate, kernels, bag; added
  2026-10-20 in c82dd31, not shipped; until then corn had no millstone recipe). Since 2026-10-21 all four are one
  `R.foodGrinding` call each, which also writes the mortar and pestle craft at the crushing wheels' and Millstone's
  exact cornmeal average: corn and wild corn 2 -> 3, kernels 3 -> 1 (byproducts machine-only; the corn ratio is set
  by hand since 2026-10-21, `dishes/ingredients #14`, where the helper would round down to 1). Crates and kernel bags
  have no mortar craft (machine-only since 2026-10-21). Wild corn grinds exactly as corn on the crushing wheels and
  Millstone (1 + 50 % 1 cornmeal, 25 % 1 kernel; 2026-10-21). Corn Delight's corn and wild corn
  milling are removed (wild corn now has the corn recipe above), and no corn recipe gives straw: the knife on corn (2 kernels), on wild corn (1) and the IE crusher on wild corn (1)
  keep their kernels without Corn Delight's straw.
  Corn Delight's raw tortilla (3 corn + water bucket) and cornbread batter (2 corn, milk, egg; mixing with 250 mB
  milk) take cornmeal in place of corn, same counts. The raw tortilla takes a water bucket or a water bottle (the
  bottle comes back through `potion_buckets.js`'s glass-bottle remainder), and washing cornmeal with a fan or
  the IE Bottler (250 mB water, as flour -> dough) gives 1 raw tortilla per cornmeal, in place of Corn Delight's
  washed corn (all 2026-10-21, `dishes/ingredients #14`). Muffins don't take cornmeal yet: noted for the muffin rebuild
  (`baking/baked-goods #2`).
- **Pie crust:** 3 flour or cornmeal in a bowl shape with milk (bucket or bottle) in the middle -> 2; unheated
  compacting 3 flour or cornmeal + 250 mB milk -> 2. FD's 3 wheat + milk -> 1 stays. (An egg in place of the milk was
  asked first; it was dropped because the shapeless 3 flour + egg -> 6 dough craft matches the same grid.)
- **Bread:** FD's furnace and smoker bread removed; dough block -> smoke to bread block -> saw or knife to 16 bread;
  stonecutter for slab, crustless block, nub (Architect's Palette's own recipes replaced).
- **Sourdough (PNC):** 8 dough + yeast culture bucket; mixer 500 mB yeast culture + 8 dough heated -> 8; Bottler 50 mB per
  dough; smoke to sourdough bread, knife to 3 bread.
- **Pasta:** IE press with the wire mold, dough -> 2 pasta.
- **Dough blocks** (1.4.0, `baking/baked-goods #27`, ruling B150; textures [dough_art.md](todo/build_1_4_0/dough_art.md)):
  9 dough <-> block for every dough, now also potato, nut (Nut Dough is back: nut butter + egg -> 3) and nether wart
  sourdough. Every dough block smokes into the Bread Block. Nether Wart Sourdough bakes (furnace, smoker, campfire, or
  the oven 1, 3 or 6 on a baking sheet) into the new Nether Sourdough Loaf, which slices like the other loaves. Ginger and
  cookie dough stay out of `#forge:dough`. JEI order: wheat, oat, potato, sweet potato, nut, veggie, cookie, ginger,
  sourdough, nether sourdough. Test FO-92.

### 2.2 Fluids and sugar

- **Tomato sauce:** IE squeezer 250 mB per tomato, Bottler into a bowl; 4 tomatoes + bowl shapeless. tmted's removed.
- **Melon juice:** squeezer 125 mB per slice, 1250 per melon; Bottler 250 mB per bottle; unheated mixing sugar + 3 slices ->
  250 mB. tmted's and Create Central Kitchen's removed.
- **Chorus juice** (TODO `food/drinks #4`): the pack's first own fluid, `creativeengineering:chorus_juice`
  (`development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/fluids.js`; no block, no bucket, like Central Kitchen's drink fluids; `f.chorus_juice`,
  `#forge:fluid/chorus_juice`). Ender's Delight's item: grid 1 fruit + sugar + bottle (theirs, kept); FD pot 2 fruit +
  sugar -> 2 bottles (`chorus_juice_manual_only`); heated mixer 1 fruit + sugar + 250 mB water -> 250 mB; spout,
  drain and IE Bottling Machine at 250 mB. JEI shows Absorption on the fluid through the drain recipe. Pearl pasta
  already takes the item; the chorus pie spouting step is `baking/baked-goods #4`. Decisions taken from the brief: a
  drink and cooking fluid only (no diluter role yet); the shapeless stays.
- **Egg solution** (TODO `dishes/ingredients #2`): `creativeengineering:egg_solution` (`fluids.js`, tank-only like chorus
  juice; `f.egg_solution`, `#forge:fluid/egg_solution`). Unheated mixer 1 egg + 250 mB milk -> 500 mB; 250 mB stands
  in for one egg and its milk, so the fluid doubles an egg. All uses are Create recipes in one cooking.js section
  ("Egg solution", after chorus juice): unheated mixer 3 flour + 250 -> 6 Create dough, 2 cornmeal + 250
  -> 3 cornbread batter, potato + onion + bowl + 250 -> Rustic potato salad; heated mixer 250 + sugar + flour /
  cornmeal / rice -> 5 pancakes, 2 wheat + 2 bowls + 250 -> 2 Rustic batter (row 7 moves batter to flour), bowl + 750
  -> scrambled eggs (the grid takes 3 eggs), cheese + onion + carrot + bowl + 500 -> vegetable omelet, glow berries /
  2 blueberries + sugar + bottle + 250 -> the two custards, dried vanilla pods + sugar + bowl + 250 -> vanilla
  pudding (the quiche egg solution assembly left with the quiche assemblies, 2026-11-03). Not in the oven (it takes no fluids): muffins,
  tarts, cake base stay on eggs; pie crust stays without a machine route (oven.md 2.6). Decisions (2026-10-22, the
  user): tank-only, 500 mB per egg.
- **Frosting fluid** (TODO `dishes/ingredients #2`): `creativeengineering:frosting` (tank-only, `#forge:fluid/frosting`),
  the Create route to oven.md 2.6's frosting item (baking.js): heated mixer sugar + 250 mB milk -> 500 mB (the grid's
  sugar + 2 milk -> 2); compacting 250 mB -> 1 frosting (fluid-only, like Create's chocolate bar); mixer 500 mB + a baked
  cake base + a red berry -> plain cake (`cake_frosting`; a mixer since 2026-12-26 because a Spout takes no berry, the
  grid and oven forms take 2 frosting + a berry only). Flavored cakes stay on the
  item. Beetroot soup as an efficient beetroot was deferred to `ingredients #13` (the user, 2026-10-22).
- **Bone broth fluid** (2026-11-20, TODO `dishes/ingredients #36`, owner R10): `creativedelight:bone_broth` (CD
  `fluids.js`, no bucket, no block; `f.bone_broth`, `#forge:fluid/bone_broth` in CD `fluid_tags.js`). Spout bowl + 250
  mB -> Bone Broth, Item Drain the reverse (`createfilling/bone_broth`, `createemptying/bone_broth`, CD
  `farmersdelight/recipes.js`). Every `soupCraft` soup (`cd_food.js`; 15 soups and stews: FD's beef, cod, noodle,
  chicken, vegetable and pumpkin, Large Meals' four, Rustic's two, Alex's two, fig chicken stew) also gets an unheated
  Create basin recipe: 250 mB bone broth + bowl + the grid's ingredients (`createmixing/<soup>_bone_broth_mixing`). No
  spout route for soups (several ingredients). The Moonlight soft fluid stays for jars; the Forge fluid uses that soft
  fluid's sprites (Moonlight `soft_fluids/soup_liquid`, `potion_flow`) and its tint `#c8b48a` (KubeJS thin texture in
  the same tint without Moonlight). Tests SQ-CDFL-05, CQ-CDFL-02, RC-192.
- **Berry matcha latte** (TODO `food/drinks #5`): with Farmer's Respite loaded Delightful drops its grid lattes, so the
  berry latte had only `food/berry_matcha_latte_from_matcha_latte_neapolitan` (bottle + latte + berries + ice), which
  ate an extra bottle. Removed. New: kettle tier `farmersrespitebrewing/berry_matcha_latte` (latte +
  `#forge:fruits/berries`, no water, glass bottle container, like FR's long / strong teas; the latte's bottle goes
  through the remainder buffer) and grid `shapeless/berry_matcha_latte` (latte + berries + `#forge:ice_cubes`, the
  latte's bottle comes back). New NCH helper `frBrewing(input, output, e, id, opts)` for kettle recipes.
- **Milk from jars** (TODO `food/drinks #6`, [milk_jar.js](../kubejs/data/creativedelight/kubejs/cookingforblockheads/milk_jar.js)): a glass
  bottle on a CfB Milk Jar or Cow in a Jar takes 250 mB out as FD's milk bottle; a milk bottle puts 250 mB back
  (refused when it would overflow). CfB itself only handles buckets. The Cow in a Jar refills at 1 mB/tick (a bottle
  every 12.5 s). The item check uses `Ingredient.of(id).test(stack)`: the first version called `stack.is(id)`, which
  this Rhino build rejects as an ambiguous overload (memory `rhino-fieldandmethods-gotcha`), so the handler would
  have thrown on every click (fixed 2026-10-22 in the doc audit, before any run).
- **Sugar:** every recipe asking for sugar takes `#forge:sugar` (so glycerol-made sugar works); sugar cube from 9 sugar.

### 2.3 Prepared food

| Food | Pack routes |
|---|---|
| Bone broth | pot: bone or bone meal + glow berries / mushrooms / hanging roots / glow lichen -> 2; shapeless 1 |
| Beef stew, baked cod stew, noodle soup, chicken soup, cooked rice | shapeless with bone broth; since 2026-10-21 baked cod stew takes a fried egg, baked potato and tomato sauce, chicken soup two cooked veggies (`#creativedelight:soup_veggie_cooked`) in place of the raw veggie and carrot |
| Orange and lemon jam | Fruits Delight's pot (2 fruit + sugar + lemon slice, mason jar) and heated mixing (+ 100 mB water -> 125 mB) recipes; since 2026-11-02 each whole-fruit slot also takes that fruit's slice, one for one (orange or orange slice; lemon or lemon slice). The separate from-slices recipes (orange 4 slices 2026-10-23, lemon 5 slices) are removed (TODO `baking/sweets #6`, `dishes/jams #6`) |
| Fruit beignet | removed item since 2026-10-23 (TODO `dishes/meals #19`): every recipe with it as output removed |
| Fried rice, mushroom rice, sinigang | shapeless with cooked rice; fried rice takes 2 fried eggs, mushroom rice a baked potato and a second brown mushroom, sinigang a second cooked fish, so each costs one more than the pot (2026-10-21) |
| Vegetable soup, vegetable noodles, ratatouille, corn soup | heatless shapeless from cooked ingredients (2026-10-21) |
| Chorus stew, endermite stew, crab pasta, pumpkin soup, pasta with meatballs, dumplings, cavern explorer stew, squid ink pasta | heatless shapeless from cooked ingredients, one more main ingredient than the pot (2 popped chorus fruit; 2 mite crusts; 2 cooked crab legs; bone broth + 2 pumpkin slices + cooked pork; 2 beef patties; cooked meat or brown mushroom, 1 dumpling against the pot's 2; bone broth + 2 glow shrooms; cooked fish + 2 ink sacs) (2026-10-21) |
| Acacia blossom soup, carrot soup, creamy onion soup, fig chicken stew, kangaroo stew, miso with bamboo sprouts | shapeless with bone broth, one more main ingredient than the pot (2 acacia blossoms; 3 carrots; 2 onions + a cooked veggie; cooked chicken + 3 figs; 2 cooked kangaroo; 2 dried kelp + cooked fish) (2026-10-22). Not given one: mushroom and rabbit stew, beetroot, bell pepper and adzuki soups, sopa de macaco (shapeless already), bayberry soup (sweet), blazing chili and strider moss stew (Nether) |
| Bell pepper, cheesy, creamy chicken, creamy ham, kangaroo, lobster pasta; duck noodles | heatless shapeless, no broth (bowl, or the tomato sauce's): 3 roasted peppers + a cooked veggie; flaxen wedge + tomato sauce + 2 cooked fish; milk + 2 cooked chicken cuts + onion; milk + smoked ham + 2 onions; 2 cooked kangaroo + tomato sauce; 2 cooked lobster tails + tomato sauce; 2 cooked duck (`#forge:cooked_duck`) + carrot + a cooked veggie (2026-10-22) |
| Ice cubes | Engineer's Hammer on ice on a cutting board, or hammer + ice in the grid -> 4; IE crusher 3; Create's own crushing 3 + 25 % 3; 9 -> 1 ice (Neapolitan). Neapolitan's pickaxe cutting recipe (named a missing item) removed. Every ice food (Neapolitan ice creams, melon / chocolate / kiwi / hamimelon popsicles, hamimelon shaved ice, bellini in pot and mixer) takes `#forge:ice_cubes`, which holds ice and cubes, so the CfB fridge's ice unit counts (2026-10-22) |
| Squid ink pasta ×2 | heated mixing: 250 mB ink + 250 mB tomato sauce, 2 pasta, any raw fish, 2 bowls |
| Dog food | shapeless: rotten flesh, bone meal, 2 cooked meat, cooked rice (brings the bowl) |
| Cat food (`creativedelight:cat_food`, dishes/meals #56) | pot: raw fish, cooked fish, raw meat, rice, bowl, 100 ticks; shapeless: raw fish, cooked fish, 2 cooked meat, cooked rice. Dog food sprite and food values; fed to a tamed cat: full health, Speed, Strength, Resistance 5 min, bowl back |
| Mutton wrap | shapeless or assembly on a tortilla (FD's bread recipe and CCK's bread assembly removed) |
| Scrambled eggs (Incubation) | 3 eggs + milk + bowl (was 2 eggs) |
| Vegetable omelet (Brewin') | pot takes 2 fried eggs (`R.replaceInput`); shapeless 2 omelettes + cheese wedge + onion + carrot + bowl |
| Bowl of exotic fruits (Quark Delight) | any `#creativedelight:exotic_fruit` (Fruits Delight fruits, hami melon, melon) in the melon slot |
| Fruit salad | shapeless with `#creativedelight:fruit_salad_slice` (melon, cantaloupe, hami melon, pineapple, lemon, orange slices) in the melon slots; assembly on a bowl ×2 |
| Burgers: hamburger, cheeseburger, deluxe cheeseburger, simple hamburger, hamburger with egg, loaded hamburger, bison burger, kangaroo burger; Vintage Delight's cheese burger and deluxe burger (2026-10-23: on its cheese slice, beef or vegetarian patty; the deluxe assembly starts on the patty) | shaped only (toppings top, patty middle, bread bottom), any `#forge:bread`, cheese wedges (Delightful's milk versions removed); one assembly each on bread (the egg burger on the patty). Each assembly starts with a different item: CCK's bacon, chicken and egg sandwiches already start on bread with bacon, chicken and a fried egg |
| Shepherd's pie | shapeless with a cheese wedge in place of milk; assembly on a bowl |
| Horror lasagna | shapeless (cooked) and assembly on a bowl ×2 (pasta first, then 250 mB tomato sauce) |
| Stuffed potato | FD's shapeless; assembly on a baked potato (cooked beef, 250 mB milk) |
| Crispy skewer, crawling sandwich, steak and potatoes | shaped only (were shapeless) plus an assembly each |
| Scarlet pierogi | Brewin's pot recipe with beetroot in place of nether wart (`R.replaceInput`); the pack's old pot copy and shapeless recipe were removed in 1.0.8 ([alcohol.md](alcohol.md) 8.6) |
| Pizza, ham and cheese sandwich, quiche (Brewin') | pizza with one dough; sandwich on slices or bread, plus assemblies; quiche: baking oven with a pie tin only, no grid or assembly recipe (since 2026-11-03; [item_merges.md](item_merges.md) 2.20) |
| Pancakes ×3 (Supplementaries) | shapeless sugar, egg, milk, flour, cornmeal or rice; heated mixing ×5 with 250 mB milk |
| Barbecue stick | shapeless or assembly with any cooked meat |
| Crab bars | shapeless ×2 (cooked), pot ×4 (raw), assembly ×10 |
| Grilled salmon, bacon and eggs | shapeless and assembly (FD's own shapeless recipe, kept under its FD id since 2026-10-23, F6) |
| Salmon roll, cod roll | shapeless ×2, assembly ×3 |
| Kelp roll, rice roll medley, roasted mutton chops | assembly |
| Fish stew, cabbage rolls, horror lasagna, pasta with mutton (and heated mixing ×4) | shapeless from cooked ingredients |
| Fish and Chips (Veggies Delight's; PneumaticCraft's Cod 'n' Chips merged into it, [item_merges.md](item_merges.md) 2.13) | pot: cooking oil + any whole fish (`#creativedelight:food_type/raw/fish`) + 2 `#forge:sliced_potato`, in a bowl; no hand or Thermopneumatic route. PneumaticCraft's Fries and the Fish Tempura items are removed. Tooltip: the chips are fries |
| Blueberry and cranberry muffins | pot recipes on `#forge:dough` ([oven.md](oven.md)) |
| Stuffed shulker, ender paella, pearl pasta (Ender's Delight) | shapeless |
| Vintage Delight (2026-10-23, [vintage_delight.md](vintage_delight.md) step 9) | stuffed burrito on a tortilla (ghost pepper or roasted bell pepper) + assembly; PB & J and cucumber salad `_manual_only`; heatless cheese pasta (pasta + 3 cheese + bowl), pad thai (2 cooked chicken cuts, roasted peanut) and pickle soup (bone broth, 2 pickles, baked potato); no furnace bread from oat dough; oatmeal cookie oven only. No route: oatmeal (no cooked oat), ghostly chili (Nether, as blazing chili) |

**Heatless meal rule** (comment at the top of the "Meals" section of `cooking.js`): a pot meal can also be crafted
shapeless from the cooked form of each raw ingredient (cooked meat, baked potato, tomato sauce, cooked rice, fried egg,
a cooked veggie; carrot, beetroot and mushrooms stay raw), soups and stews with bone broth. The grid costs one more
main ingredient than the pot. Every such recipe, and every shaped meal with an assembly, has an id ending
`_manual_only`, so Create's unheated basin and mechanical crafters skip it; the pack's older cooked shapeless meals (bone
broth, beef stew, noodle soup, sinigang, fish stew, cabbage rolls, horror lasagna, pasta with mutton, stuffed shulker,
ender paella, pearl pasta) were re-id'd the same way. Shepherd's pie already took cooked mutton chops
(`#forge:cooked_mutton`).

A sequenced assembly's first step is checked before plain spout and deployer recipes, so an assembly must not start
with a step that is also an ordinary recipe on its base (the horror lasagna does not start by spouting tomato sauce into
a bowl, which would take over the bowl-filling recipe).

**Feast Plating JEI tab** (Creative Common `compat/jei/FeastPlatingJEI`, `FeastPlatingCategory`). Plating a placed feast
is a block interaction, not a recipe, so JEI showed nothing. The tab has one page per feast: feast item, what to hold
(the container, one per serving and consumed; a knife, kept; or nothing), the servings with counts, and the leftovers.
- Every Farmer's Delight `FeastBlock` in any mod (FD, Corn Delight nachos, Fruits Delight pineapple rice, KubeJS
  Delight feasts) is read from the block: serving item per servings state (the rice roll medley gives three kinds),
  container = the serving's crafting remainder.
- Leftovers are the block's loot table at 0 servings (the last click breaks the plate), read from the table inside
  its mod jar and evaluated for block-state conditions only (no randomness; a datapack override would not show).
- Own block classes: Corn Delight popcorn box (empty hand, paper handed over with the last serving); Brewin' pizza
  (any hand, slices = the block's servings values, so the planned 8-slice port shows 8 without a change); Nether's
  Delight Stuffed Hoglin (two pages: knife twice for 2 hoglin ears, then 9 bowls for 1 snout, 4 ham, 4 roast; 2 bones
  left).
- Not on the tab: pies and Rustic Delight pancakes (eaten or cut in place; FD's cutting-board recipes show pie slices).

Fish on the cutting board give more: salmon and cod -> 6 slices + bone meal, catfish -> 6 slices.

### 2.4 Golden food (`golden.js`)

| Output | Grid | Heated mixing | Arc furnace |
|---|---|---|---|
| Golden carrot | carrot in 8 gold nuggets | carrot + 6 nuggets | carrot + 4 nuggets (5 before 2026-11-16) |
| Golden apple | vanilla's 8 ingots | apple + 6 gold ingots | apple + 4 ingots (5 before 2026-11-16) |
| Enchanted golden (gilded) apple | | assembly on a golden apple, 8 loops of 1 gold ingot, 125 mB liquid XP and pressing (owner, 2026-11-03; was 4 loops of a gold block and 250 mB) | |

Since 2026-10-21 (TODO `dishes/meals #9`) the machine discount went from 3 and 5 (of 8) to 2 and 3; revisit with food
tuning (`food/types-and-tuning #1`, #3). Rose gold counts as gold in every golden food recipe (decided 2026-10-22: the
forge gold tags hold the pack's rose gold nugget and MCA's ingot and block); a one-day restriction to vanilla gold was
reverted.

### 2.5 Ruby chocolate and cultivated meat

- **Ruby chocolate** (Create Confectionery): heated mixing 250 mB milk + 250 mB dragon's breath + cocoa beans + sugar ->
  250 mB (the mod's own recipe removed).
- **Cultivated meat:** sample syringe (iron rod, 4 glass panes, iron plate); a filled syringe + `#creativedelight:culture_base`
  + slime ball -> a culture (beef, pork, poultry, mutton, rabbit, cod, salmon); heated mixing culture + 250 mB diluted
  bone meal + 250 mB plant oil -> 3; knife on the cutting board -> 4 raw beef / pork / mutton, 3 chicken / rabbit, 8 cod or
  salmon slices. Culture blocks 9 ↔ 1. Since 2026-10-27 the cooking pot grows them too: culture + bone meal + Rustic
  Delight cooking oil -> 3 (0.35 xp, 200 ticks; `creativedelight:farmersdelightcooking/<animal>_culture_cooking`, only
  with Rustic Delight on).
- **Creative Cultivation reservation (2026-10-27):** all cultivated-meat code (sample syringe, cultures, culture blocks,
  recipes, tags, lang, textures) is marked for a future own mod, Creative Cultivation, the way brewing and alcohol are
  marked for Creative Brewing ([creative_delight.md](creative_delight.md) 29.5). Items and blocks:
  CD `kubejs_startup/creativeengineering/cultures.js`; tags: `creativedelight/cultivated_meat_tags.js`.

### 2.6 Small fixes 2026-11-16

[plan_small_fixes_1116.md](old_plans_need_execute/plan_small_fixes_1116.md) P2; Creative Delight jar, built and installed, not run.

- **Arc Furnace gilding 4** (`food/types-and-tuning #27`): every `goldenGild` food (2.4 and Golden Food's 23) takes the food
  + 4 gold in the Arc Furnace (was 5); CD `cd_food.js` `gold: { mixer: 6, arc: 4 }`. RC-186.
- **Jars and bottles 4 per craft** (`items/jars #12`): Vintage Delight's mason jar recipe gives 4 (was 3; the vintage
  member's `mason_jar.json`); the glass bottle gives 4 (was 3): `minecraft:glass_bottle` removed, replaced by
  `creativedelight:shaped/glass_bottle` (CD `minecraft/recipes.js`). RC-187.
- **Banana bunch** (`dishes/ingredients #18`): knife on the Cutting Board, 1 Neapolitan banana bunch -> 6 bananas
  (`creativedelight:fdcutting/banana_bunch`, CD `neapolitan/recipes.js`). Neapolitan's own right-click opening of the bunch
  is unchanged. RC-188.
- Egg recipes of the same batch: [food.md](food.md) 3.7. Vinegar: [vintage_delight.md](vintage_delight.md).

### 2.7 Folded recipes and bread slicing (2026-12-26)

Recipes that gave the same food for the same cost and differed in one ingredient are one recipe that takes any of them
(`merges/dishes #15`; list and marks: [recipe_variants.csv](audits/2026-12-24/recipe_variants.csv)). Folds of other mods'
recipes: CD `creativedelight/recipe_folds.js`; the pack's own recipes are folded in their own scripts.

| Recipe | Takes |
|---|---|
| cans (`canning.js` `foldVariants`) | recipes of one can that differ in one slot (own food, salt or broth, vinegar, sugar or honey) are one recipe, under the first one's id |
| dried kelp (campfire, furnace, smoker) | kelp or the four Upgrade Aquatic kelps |
| creamy pasta with chicken cuts / with ham | onion or garlic (the milk slot is cheese) |
| turnip cake | corn or rice |
| ghostly chili; pad thai | carrot or garlic; ghost pepper or garlic |
| azalea flowers; rabbit stew; strawberry pips | bush or leaves; brown or red mushroom; red or white strawberries |
| raisins; cooked calamari and calamari slice | red or white grapes; plain or glowing |
| banana bread | flour or wheat dough |
| field salad | each leaf slot also takes a flower |
| gnocchi | potato dough or sweet potato dough |
| cauliflower kuku, cauliflower soup, garlic chicken stew | cheese only (the milk forms go) |
| plain cake | 2 frosting + a red berry only (2.2 for the mixer form) |
| kimchi | one recipe: 4 cabbage leaves + salt + one pickleable ([item_merges.md](item_merges.md) 2.19) |
| Corn Husk | processed as a Corncob everywhere (`#creativedelight:corncobs`, [corn_delight.md](corn_delight.md) 2.1) |

Kept apart by the owner: raw sausage, bell and ghost pepper (cacciatore, roasted vegetables), quiche, wild and grown crop
processing, doughs with water or egg; the chocolate cake merges its slice items instead
([item_merges.md](item_merges.md) 2.25). Slice & Dice's mixer copies follow the pot recipes. Bread slicing from any
standard loaf: [food.md](food.md) 3.24.

## 3. What the pack changes

All through `global.NCH` (`R.fdCooking`, `R.fdCutting`, `R.ieSqueezing`, `R.ieBottling`, `R.createMixing`,
`R.createSequencedAssembly` with `R.incomplete`, ...). Slice & Dice turns pot recipes into heated mixing after KubeJS runs
and skips ids ending in `_manual_only`, so recipes that must stay hand-only carry that suffix.

## 4. Limits and decisions

### Findings (2026-10-18)

- **F1. The vanilla smoker recipe is removed; Quark's make the smoker.** Closed 2026-10-22 (TODO `recipes/cooking #1`):
  removal kept, comment names Quark's recipes (since the 2026-10-25 move: Creative Delight `minecraft/recipes.js` lines 12-14, was `cooking.js` 12); the 2026-10-22 recipe dump lists both Quark smokers
  and `nethersdelight:nether_brick_smoker`, no `minecraft:smoker`. `R.remove` in the same file removes it;
  the pack adds none. Rechecked 2026-10-21: Quark's `quark:building/crafting/furnaces/deepslate_smoker` and
  `blackstone_smoker` (4 logs around a Quark variant furnace, flag on) still make `minecraft:smoker` (Quark 3.4-418
  jar); the old `global.CE` copy (line 575, "minus blackstone") also removed the deepslate one, the live code doesn't. Smoking is how the pack makes bread blocks, sourdough bread and leather; the Quark recipes
  cover that before the Nether (Nether's Delight's nether brick smoker is the late alternative). Same pattern as the
  blast furnace ([recipes_engineering.md](recipes_engineering.md) F1). Check with RC-01;
  [briefs/recipes_cooking.md](briefs/recipes_cooking.md) #1.
- **F2. The vanilla cake recipe is removed as "redundant".** Closed 2026-10-22 (TODO `recipes/cooking #2`): removal kept.
  The baking overhaul ([oven.md](oven.md) 2.6, `baking.js`) now removes every recipe that makes `minecraft:cake`
  except `*_from_slices` and the pack's own, so the four recipes below are gone except the oven's. In the 2026-10-22 dump the
  cake comes from `creativeengineering:baking/cake`, `baking/cake_berry`, `shapeless/cake_manual_only`,
  `shapeless/cake_berry_manual_only` and `farmersdelight:cake_from_slices` (slice reassembly kept, user 2026-10-22).
  Earlier text: Fine if another mod's cake recipe makes
  `minecraft:cake` (Create's or Farmer's Delight's); not checked. RC-02. Jar check 2026-10-21: four recipes make it,
  `farmersdelight:cake_from_milk_bottle` and `neapolitan:cake` (vanilla's grid with milk tags),
  `create:crafting/curiosities/cake` and the oven's `creativeengineering:baking/cake`.
- **F3. Define-once:** `cooking.js` line 9 sets `i.catfish` (the local `i.catfish_slice` was dropped on 2026-10-20
  once the dict's entry was fixed to `alexsdelight:raw_catfish_slice`); `cultivated_meat.js` sets `i.culture_base` ([engineering.md](engineering.md) F8). Fix the
  dict entry and drop the local lines.
- **F4. Old code:** the commented-out `global.CE` copy in `cooking.js` was deleted 2026-10-22 ([TODO](todo/todo.csv) `tooling/conventions #3`).
- **F5. Golden carrots take rose gold nuggets** through `#forge:nuggets/gold` ([recipes_metal.md](recipes_metal.md) F5).
  FIXED 2026-10-21 locally in `golden.js` (vanilla gold only, also ingots and blocks); the metal tags are unchanged.
- **F6.** FIXED 2026-10-23 (TODO `recipes/cooking #3`): comments fixed, crab bar id now
  `creativeengineering:shapeless/crab_bars_manual_only`, the four FD re-adds deleted (FD's ids back), duplicate
  `i.catfish` line dropped. **Comments that don't match:** "Replace shaped recipe w/ shaped" (it's shapeless) on grilled salmon and bacon and
  eggs; "already shapeless?" on the rolls (yes: FD's grilled salmon, bacon and eggs, salmon roll and cod roll are
  all shapeless with the same ingredients, so the pack's remove + re-add only renames them); one crab bar id is `creativeengineering/crab_bars_shapeless_manual_only` with a
  slash in the suffix.
- **F7. Golden apples in machines** cost 5 ingots (mixing) or 3 (arc) against 8 in the grid; the arc furnace is the cheap
  route. Intended progression reward; worth a look with food tuning. 2026-10-21: now 6 (mixing) and 5 (arc), still a
  discount; final numbers with food tuning.

- **F8. Cornmeal fixes (scratchpad 2026-10-21, a priority). BUILT 2026-10-21** ([TODO](todo/todo.csv)
  `dishes/ingredients #14`, static audit in [briefs/dishes_ingredients.md](briefs/dishes_ingredients.md) #14). Done: the raw
  tortilla takes a water bottle as well as a bucket; washing cornmeal or the Bottler makes raw tortillas 1:1; the
  mortar and pestle grinds corn and wild corn 2 -> 3, the crushing wheels' and Millstone's average (the hand route the
  audit found missing; crates and bags are machine-only); wild corn grinds as corn on the crushing wheels and
  Millstone. Left: muffins without cornmeal (noted on `baking/baked-goods #2`, the muffin rebuild).

### Known limits

- **Machine routes skip effects:** a meal made by assembly or mixing is the same item, so nothing to keep; listed only
  because canning's servings don't apply to machine crafts ([cans.md](cans.md) F4).

### Rejected options

- **Keeping tmted's flour:** two flours split every bread recipe in JEI.

### Planned from the scratchpad (2026-10-24)

Rows added to [TODO](todo/todo.csv) on 2026-10-24; nothing is built. Plans are in the linked briefs
([dishes_meals](briefs/dishes_meals.md), [dishes_jams](briefs/dishes_jams.md), [baking_baked-goods](briefs/baking_baked-goods.md),
[food_drinks](briefs/food_drinks.md), [recipes_cooking](briefs/recipes_cooking.md)). The test list above is not extended
until a row is built.

**Drinks**
- [TODO](todo/todo.csv) `food/drinks #9`: Bayberry soup becomes a drink. Open: juice or tea (the notes say both).
- [TODO](todo/todo.csv) `food/drinks #10`: azalea tea recipe and an audit of every tea (Kettle and pot recipes, with `food/drinks #7`
  and `#8`).

**Jams**
- [TODO](todo/todo.csv) `dishes/jams #2`: jam in the pot from 4 fruit, 1 sugar and 1 lemon slice (a lemon gives 5 slices), output
  doubled to 2 jam.
- [TODO](todo/todo.csv) `dishes/jams #3`: recipes use jam, never bottled jam or jelly (mason-jarred jam is the same item in recipes);
  mulberry bread merges into bread with jam (open); jelly bread is renamed Bread with Jam (BUILT 2026-10-30, `namechanges.js`,
  unreleased). Vintage bottled jams removed 2026-10-29; PB and J takes `#forge:jams`.
- Mason jars only (decided 2026-11-02, `dishes/jams #1`, `items/jars #8`, `#9`; BUILT, Creative Delight jar and scripts,
  not in `mods/`): Fruits Delight's 22 jams and Upgrade Aquatic's mulberry jam keep their items but use the empty mason
  jar: crafting and eat remainder (CD startup `vintagedelight/vintage_items.js`; mulberry eat-return: CD mixin
  `upgrade_aquatic/MulberryJamMasonJarMixin`), and every recipe making one takes the jar where it took a glass bottle,
  every recipe emptying one returns it (`vintagedelight/jams.js`, pot containers included). Vintage's removed jam and relish
  bottles and its sweet berry / glow berry jams merge into their survivors (pepper jam jar, relish jar, Fruits Delight's
  sweet berry and glow berry jams; CD `vintagedelight/item_merges.js`, recipes, loot and inventories swap). The vinegar and
  apple sauce bottles are removed and merge into their jars, which keep their own food values (a jam-value change was reverted by the
  owner 2026-11-02); their bottle-jar crafts are gone. Honey: bottle + empty mason jar -> honey jar, honey jar + glass
  bottle -> honey bottle (1 to 1; were 3 bottles a jar). Not done: jar sprites for the Fruits Delight and mulberry jams
  (they still draw a bottle), the mason jar from panes, the jelly cauldrons (still filled and emptied with glass bottles).
  Tests RC-176 to RC-179.
- Pack jam line (`dishes/jams #8`, owner 2026-11-03; BUILT, Vintage port `-15` in the Creative Delight jar, not in
  `mods/`): for Ancient Fruit, Banana, Cherry, Green Grape, Mulberry, Pepper, Raspberry, Red Grape, Salmonberry and
  Strawberry jam, Fruits Delight's family under `vintagedelight:` ids: the jar (new: ancient fruit, banana, mulberry,
  strawberry), `<n>_jam_block` (honey-like), `<n>_jello_block` (slime-like), `<n>_jello` (bowl food, Fruits Delight's
  values), fluids `<n>_jam` (mulberry: Create Central Kitchen's) and `<n>_jello`, and the cauldron chain (`<n>_cauldron`,
  `_jam_cauldron`, `_jello_cauldron`; Java `jam/JamCauldrons`, extends Fruits Delight's cauldron and adds to its JEI
  list). Recipes: CD `vintagedelight/jams.js` "Pack jam line" (8 <-> 1 blocks; Spout / Drain 125 mB; compacting
  1000 mB; heated mixing). Upgrade Aquatic's mulberry jam bottle and block merge into the new ones (swaps
  `merges_upgrade_aquatic_jams.json`); its and Central Kitchen's bottle recipes go. Nut Milk Jar (1 to 1 with the bottle,
  pot copy of the bottle's). Fruits Delight's 22 jams place as Vintage mason jars (`fd_<fruit>_jam_jar`, Java
  `jam/FdJamJars`) and their jam cauldrons fill an empty mason jar. Every jar soft fluid holds one bottle (was 3). Art:
  owner's `kubejs/assets/mason_jar_new/`, copied by `members/vintage/tools/gen_pack_jams.py` into `src/own`. Tests
  RC-180 to RC-185. Not done: jar item sprites for Fruits Delight's 22 jams (still a bottle in hand), brine (no bottle in
  the pack; owner: later), Bread with Jam by Spout for the new jams (Fruits Delight's effect tag is per its own fruits).
- [TODO](todo/todo.csv) `dishes/jams #4`: grape and cherry jelly / jam (cherry pie is `baking/baked-goods #13`). BUILT 2026-10-29, unreleased: Green Grape,
  Red Grape and Cherry Jam Jars (Vintage port -09, not yet in `mods/`), pot 4 fruit + sugar + lemon slice -> 2.

**Meals**
- [TODO](todo/todo.csv) `dishes/meals #21`: audit meals that take only vanilla or one specific meat, veggie or fruit; keep where
  the dish is the specific thing (glazed salmon), otherwise open to any. Open: keep or open per meal.
- [TODO](todo/todo.csv) `dishes/meals #22`: overnight oats from 3 oats, 1 fruit slice, 1 berry fruit and 1 milk. The item already
  exists (Vintage Delight, Pickling Jar recipe only); this adds the new recipe. Open: grid, pot or Pickling Jar.
- [TODO](todo/todo.csv) `dishes/meals #23`: cooking oil + 3 eggs gives 3 fried eggs; the pot turns 4 fried eggs into 4 omelettes.
- [TODO](todo/todo.csv) `dishes/meals #24`: extra vegetable omelette recipe with tomato, beetroot, any bell pepper or ghost pepper
  swapped in. Open: which slot.
- [TODO](todo/todo.csv) `merges/dishes #8`: Brewin' pizza renamed Deluxe Pizza (tomato, peppers, mushrooms, cheese, cooked meat or
  fish). Open: whether Vintage's meat pizza merges into it.
- [TODO](todo/todo.csv) `dishes/meals #27`: Tropical Pizza (pineapple and bacon) with a funny tooltip. Open: tooltip text.
- [TODO](todo/todo.csv) `merges/dishes #5`: merge Brewin's pasta with cheese and Vintage's cheese pasta. Open: survivor.
- [TODO](todo/todo.csv) `merges/dishes #6`: merge the two Caesar salads (Veggies Delight "Cesar", Oceanic Delight "Caesar").
- [TODO](todo/todo.csv) `dishes/meals #31`: nut butter sandwich takes more jams and only square bread.
- [TODO](todo/todo.csv) `dishes/meals #32`: remove the mhadjeb (ends the "kept until dough unification" rule in
  [veggies_delight.md](veggies_delight.md) 5.2).
- [TODO](todo/todo.csv) `dishes/meals #36`: cacciatore accepts chicken cuts; a whole-versus-cut audit of the other meals (joins `#21`).
- [TODO](todo/todo.csv) `dishes/meals #37`: review Supplementaries pancake coverings, the JEI screen and the tooltip; jam coverings
  take the jam's colour.

**Baking**
- [TODO](todo/todo.csv) `baking/baked-goods #22`: chorus cookie made from an uncanny cookie (needs End's Delight integrated).
  Open: recipe shape.
- [TODO](todo/todo.csv) `baking/baked-goods #23`: oatmeal cookie from oat dough; new oatmeal raisin cookie (oat dough, 1 raw oat,
  1 grape) textured from the oatmeal cookie.
- [TODO](todo/todo.csv) `baking/baked-goods #24`: remove the shapeless pie-to-crust recipes. No such recipe was found in the
  dumps or jars; check in game first.
- [TODO](todo/todo.csv) `baking/baked-goods #25`: sponge cake renamed sponge pie (Oceanic Delight; its recipe already uses a pie crust).
- [TODO](todo/todo.csv) `baking/baked-goods #26`: honey cake flavor split between honey and honeycomb, 50 / 50.
- [TODO](todo/todo.csv) `baking/baked-goods #27`: a recoloured dough block and a dough texture for each dough (with `#17`).

**Other**
- [TODO](todo/todo.csv) `recipes/cooking #4`: a shulker shell crafts into 12 shulker bowls (was 8). BUILT 2026-10-28 (Creative Delight `endersdelight/recipes.js`), scratch PASS SQ-CM-06.

## 5. File map

- [server_scripts/cooking/](../kubejs/server_scripts/cooking/): `cooking.js`, `golden.js`, `chocolate.js`,
  `cultivated_meat.js` (this writeup); `baking.js` ([oven.md](oven.md)); `canning.js` ([cans.md](cans.md));
  `mortar.js` ([kitchen.md](kitchen.md)).
- `milk_jar.js` (2.2); pack fluids in `development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/fluids.js`.
- Scratch probe: [tools/food_drinks_probe/food_drinks_probe.js](../tools/food_drinks_probe/food_drinks_probe.js)
  (`/fdtest fluids|recipes|ice|milkjar|soupjar|sol|coffee|all`), scratch-only.
- NCH `foodGrinding` / `mortar` / `frBrewing` in [neoCraftHelper.js](../kubejs/startup_scripts/func/neoCraftHelper.js).
- Tags: `tags/cookingtags.js` (food tags these recipes read; [food.md](food.md)).
- Creative Common `compat/jei/FeastPlatingJEI.java`, `FeastPlatingCategory.java` (Feast Plating tab; lang keys
  `creativeengineering.jei.feast_plating*`).

## 6. Offline checks

None.

## 7. In-game test suite

- [ ] **SQ-RC-20 Bread slices:** one cutting recipe for Bread Slice from `#creativedelight:sliceable_bread`, 4 a cut; bread,
  cornbread and the sourdough loaves in the tag; gingerbread, garlic bread and hardtack not.
- [ ] **SQ-RC-21 Folded recipes are gone:** every recipe id that lost to a merged recipe reads `n=0` (`/cdevtest rdetail`).
- [ ] **SQ-RC-22 Kept recipe takes the other ingredient:** `/cdevtest uses` on each fold's second ingredient names the
  kept recipe.
- [ ] **SQ-RC-23 Merged recipes load:** no "Error parsing recipe" of our namespaces in the KubeJS server log; the merged
  corn, gnocchi, cake and dried kelp recipes exist once each; Corn Husk and both potato doughs are taken.
- **r1103 2026-11-03** (scratch server; verdicts in `perf/runs/r1103/` FINAL.md and the slice judged.md): PASS SQ-RCO-01, -02.

- [ ] **RC-01 Smoker (F1):** (recipe level: SQ-RCO-01) JEI `minecraft:smoker` -> Quark's deepslate and blackstone smoker (furnace in a plus of 4
  logs) and Nether's Delight's nether brick smoker; no vanilla cobblestone recipe.
- [ ] **RC-02 Cake (F2):** (recipe level: SQ-RCO-02) JEI `minecraft:cake` -> oven (cake base + 3 frosting, or + 2 frosting + red berry), the same
  two by hand from a baked cake base, and 7 cake slices -> cake; no vanilla, FD milk-bottle, Neapolitan or Create grid cake.
- [x] **RC-03 One flour:** JEI wheat flour -> only Create's; tmted's flour absent from recipes. *2026-12-04 scratch server PASSED (r1204, SQ-W4D-03).*
- [x] **RC-04 Flour machines:** IE crusher on a hay bale -> 18 flour; crushing wheels -> 13-15. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-05 Dough:** 3 flour + an egg -> 6 dough; Bottler with water on a flour pile -> dough block. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-06 Bread block:** smoke a dough block -> bread block; saw -> 16 bread. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-07 Sourdough:** heated mixer, 8 dough + 500 mB yeast culture -> 8 sourdough. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-08 Tomato sauce:** squeezer on a tomato -> 250 mB; Bottler into a bowl -> tomato sauce. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-09 Sugar tag:** a recipe asking for sugar accepts another `#forge:sugar` item. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-10 Assembly meal:** bacon and eggs by sequenced assembly on a bowl -> 1 after 2 loops. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-11 Golden carrot:** arc furnace, carrot + 3 gold nuggets -> golden carrot. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-12 Enchanted golden apple:** assembly on a golden apple, 4 loops -> enchanted golden apple. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [x] **RC-13 Ruby chocolate:** heated mixer with milk, dragon's breath, cocoa beans, sugar -> 250 mB ruby chocolate. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [ ] **RC-15 Cornmeal item:** (tag: scratch server PASSED 2026-10-22, SQ-OF-04; name and texture: in game) shows as "Cornmeal" with the yellow flour texture; in `#forge:flour/corn`.
- [ ] **RC-16 Cornmeal machines:** (knife, IE crusher, PNC recipes, Corn Delight ids gone: scratch server PASSED 2026-10-22, SQ-OF-04; crushing wheels, millstone, JEI: in game) crushing wheels on corn give 1-2 cornmeal and sometimes a kernel; the millstone
  gives the same (from the 2026-10-20 change; on 1.0.9 it may take no corn); a knife on corn gives 2 kernels and no straw; IE crusher on corn -> 2 cornmeal (+ kernel half the time), on a crate
  -> 18; PNC pressure chamber 4 kernels -> 3. JEI shows no Corn Delight corn -> kernels IE crusher recipe.
- [ ] **RC-17 Corn recipes:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-04, no raw tortilla or batter recipe takes corn; crafting and washing: in game) raw tortilla and cornbread batter need cornmeal (corn no longer works); splashing corn
  gives nothing, washing cornmeal gives a raw tortilla; pancakes accept cornmeal.
- [x] **RC-18 Pie crust:** milk bucket (and a milk bottle) in a bowl of 3 flour -> 2 crusts, bucket returned; works with
  cornmeal; compacting 3 flour + 250 mB milk -> 2; 3 flour + egg still makes 6 dough. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-02).*
- [x] **RC-19 Grinding mirrors:** JEI cornmeal: crushing wheels, Millstone and a mortar and pestle craft for corn,
  crate, kernels (3 -> 1) and kernel bag; JEI wheat flour: the hay bale on the Millstone and on the mortar (-> 13). *2026-12-04 scratch server PASSED (r1204, SQ-W3D-04).*
- [x] **RC-53 Tortilla water:** 3 cornmeal over a water bottle -> 3 raw tortillas and a glass bottle back; over a
  water bucket -> 3 and the bucket back. Bottler: cornmeal + 250 mB water -> 1 raw tortilla. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-02).*
- [x] **RC-54 Cornmeal mortar and washing:** 2 corn or 2 wild corn + mortar -> 3 cornmeal (1 corn: no recipe), mortar
  back with 1 damage; a corn crate or kernel bag + mortar: no recipe; cornmeal through a fan in water -> raw tortillas
  1:1; wild corn on crushing wheels and the Millstone -> 1-2 cornmeal, sometimes a kernel. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-02).*
- [ ] **RC-55 Heatless meals:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-07; crafting and JEI: in game) JEI shows the shapeless routes for vegetable soup, vegetable noodles, ratatouille and
  corn soup; each crafts by hand; the same items in a basin under an unheated mixer do nothing.
- [ ] **RC-56 Cooked inputs:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-07; crafting and JEI: in game) fried rice, baked cod stew, chicken soup and mushroom rice need the cooked ingredients
  (fried egg, baked potato, tomato sauce, cooked veggie); the raw ones no longer craft them.
- [ ] **RC-57 Mutton wrap:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-07; crafting and JEI: in game) needs a tortilla in the grid and on the deployer belt; bread no longer works.
- [ ] **RC-58 Omelet and eggs:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-07; crafting and JEI: in game) vegetable omelet pot needs fried eggs; omelette + cheese + onion + carrot + bowl crafts
  one from 2 omelettes; scrambled eggs take 3 eggs.
- [ ] **RC-59 Fruit bowls:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-07; crafting and JEI: in game) exotic fruits accept a lemon in place of melon; fruit salad accepts a pineapple slice;
  fruit salad assembly on a bowl gives 2.
- [ ] **RC-60 Burgers:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-07; crafting and JEI: in game) each burger has only a shaped grid recipe; JEI shows no milk cheeseburger; each assembly on
  bread works (the egg burger on a beef patty); a mechanical crafter with a burger pattern does nothing; CCK's bacon,
  chicken and egg sandwich assemblies still work.
- [ ] **RC-61 Quiche:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-07; crafting and JEI: in game) JEI shows three baking oven recipes for Quiche with a pie tin (cooked meat, fungus, leafy greens) and no grid or assembly recipe.
- [ ] **RC-62 Shepherd's pie:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-08; crafting and JEI: in game) 3 cooked mutton chops + a cheese wedge craft it; milk no longer works.
- [ ] **RC-63 Meal assemblies:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-08; crafting and JEI: in game) shepherd's pie, horror lasagna (2), stuffed potato, crispy skewer, crawling sandwich and
  steak and potatoes each run on a belt with deployers / spout; a bowl under a spout of tomato sauce still gives tomato
  sauce.
- [ ] **RC-64 Shaped only:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-08; crafting and JEI: in game) crispy skewer, crawling sandwich and steak and potatoes have only shaped grid recipes.
- [ ] **RC-65 Feast Plating tab:** JEI "Feast Plating" tab lists roast chicken, honey glazed ham, shepherd's pie, rice
  roll medley, stuffed pumpkin, nachos, popcorn box, pineapple fried rice, pizza and stuffed hoglin (2 pages), plus any
  KubeJS Delight feast. Roast chicken: 4 bowls -> 4 roast chicken, leftovers bowl + bone meal; popcorn box: empty
  hand, 4 caramel popcorn, paper "given"; pizza: any hand, 4 slices. Uses (U) on a bowl shows the tab; R on a roast
  chicken plate shows it. One plating in game matches the page. `latest.log` has `[jei] Feast Plating: N page(s)`.
- [ ] **RC-66 Expensive meals:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-09; crafting and JEI: in game) JEI shows a shapeless grid recipe from cooked ingredients for chorus stew, endermite
  stew, crab pasta, pumpkin soup, pasta with meatballs, dumplings (1), cavern explorer stew, squid ink pasta; none
  runs in an unheated basin. Craft one (pasta with meatballs: 2 beef patties + pasta + tomato sauce).
- [ ] **RC-67 Squid ink pasta mixing:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-09; crafting and JEI: in game) heated basin with 250 mB ink + 250 mB tomato sauce, 2 pasta, a raw cod, 2
  bowls -> 2 squid ink pasta.
- [ ] **RC-191 Garlic cloves:** a garlic crafts into 2 cloves, cuts into 5 on a board (knife) and in Slice and Dice, mixes into 5 in a Create mixer; 6 cloves craft into a garlic; JEI shows no 3-clove recipe.
- [ ] **RC-192 Bone broth fluid:** (ids: SQ-CDFL-05; client: CQ-CDFL-02) a Spout over an empty bowl with 250 mB bone broth
  -> Bone Broth; an Item Drain empties it back; a basin with 250 mB bone broth, a bowl, cooked beef, a carrot and a baked
  potato mixes Beef Stew (no heat). JEI lists the Bone Broth fluid with the soup look.
- [ ] **RC-190 Cat food:** both recipes craft cat food (dog food sprite, name Cat Food); eating it gives a bowl back; used on a tamed cat it heals fully, gives Speed, Strength and Resistance for 5 minutes and hands back a bowl; an untamed cat is unaffected.
- [ ] **RC-68 Dog food:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-11; crafting and JEI: in game) rotten flesh + bone meal + 2 cooked meat + cooked rice crafts dog food; not in an unheated basin.
- [ ] **RC-69 Frying:** (recipe level: scratch server PASSED 2026-10-22, SQ-OF-10; crafting and JEI: in game) JEI shows no Thermopneumatic chips or tempura, no plant-oil tempura mixing, and no Fries or Fish Tempura
  items. Pot: cooking oil + a raw cod + 2 potato slices (Rustic, also diced potatoes), with a bowl -> Fish and Chips; its
  tooltip reads "The chips are fries. Don't tell the British."
- [ ] **RC-70 Gold food in machines:** golden carrot (grid, mixer with 6 nuggets, arc with 4) and golden apple (mixer 6,
  arc 4 ingots; both 5 before 2026-11-16) accept rose gold nuggets / MCA rose gold ingots as well as gold; enchanted golden apple assembly accepts
  a rose gold ingot (owner, 2026-12-23). (Scratch server 2026-10-22, `tools/golden_food_probe.js`: every gold input of these recipes
  accepts its rose gold twin, 16 of 16; the crafting itself in game.)
- [ ] **RC-71 Chorus juice fluid:** (recipe ids: scratch server PASSED 2026-10-22, SQ-DR-01; client: JEI, the basin and spout runs) JEI shows the Chorus Juice fluid with an Absorption line. Heated basin: chorus
  fruit + sugar + 250 mB water -> 250 mB; spout fills a bottle, drain empties one, Bottling Machine fills one.
- [ ] **RC-72 Chorus juice pot:** (id: scratch server PASSED 2026-10-22, SQ-DR-01; client: pot and JEI) Cooking Pot, 2 chorus fruit + sugar with bottles -> 2 Chorus Juice; not in a basin
  as a Slice & Dice recipe.
- [ ] **RC-73 Berry matcha latte:** (ids, ice tag, bottle remainder: scratch server PASSED 2026-10-22, SQ-DR-02, exactly 2 berry latte recipes; client: JEI, kettle screen, the grid bottle) JEI has no recipe that takes a glass bottle plus a latte. Kettle: matcha latte +
  sweet berries (no water) with a glass bottle -> berry matcha latte, the leftover bottle goes to the leftover slot.
  Grid: latte + berries + ice -> berry latte and one glass bottle back.
- [ ] **RC-74 Milk from jars:** (tank and inventory part: scratch server PASSED 2026-10-22, SQ-DR-03, both jars 1000 -> 750 mB and back; client: sound, a real player, creative) glass bottle on a Cow in a Jar with 250 mB or more -> Farmer's Delight milk bottle,
  bottle fill sound; on an empty Milk Jar nothing happens. Milk bottle on a Milk Jar adds 250 mB (refused when
  full). Buckets still fill and empty both jars. Creative keeps the bottle.
- [ ] **RC-75 Broth soups and pastas:** (ids: scratch server PASSED 2026-10-22, SQ-IN-01, 13 ids; client: crafting, the basin) grid: bone broth + 2 cooked kangaroo + carrot + beetroot -> kangaroo stew; bone
  broth + milk + 3 carrots -> carrot soup; 2 cooked lobster tails + pasta + tomato sauce -> lobster
  pasta; 2 cooked duck + pasta + carrot + baked potato + bowl -> duck noodles. The kangaroo stew items in an unheated
  basin do nothing.
- [ ] **RC-76 Ice cubes:** (ids and ice inputs: scratch server PASSED 2026-10-22, SQ-IN-02; client: JEI, the hammer on the board, the CfB book) JEI shows no pickaxe ice cutting. Hammer on ice on a cutting board -> 4 ice cubes (hammer
  loses 1); hammer + ice in the grid -> 4; IE crusher ice -> 3. Vanilla ice crafts a Neapolitan ice cream and a melon
  popsicle (Abnormals Delight's recipe) takes ice cubes; an ice cream crafts in the CfB crafting book with ice only from a fridge with the ice unit.
  9 cubes still make 1 ice.
- [ ] **RC-77 Egg solution:** (fluid, tag and ids: scratch server PASSED 2026-10-22, SQ-FL-01; client: JEI, the machine runs) after a restart JEI shows the Egg Solution fluid. Unheated basin: egg + 250 mB milk ->
  500 mB. Unheated: 3 flour + 250 mB -> 6 dough; 2 cornmeal + 250 mB -> 3 cornbread batter. Heated: sugar + flour +
  250 mB -> 5 pancakes; bowl + 750 mB -> scrambled eggs. JEI shows no quiche assembly (quiche is oven only).
  No KubeJS errors for cooking.js in `logs/kubejs/server.log`.
- [ ] **RC-78 Frosting fluid:** (fluid, tag and ids: scratch server PASSED 2026-10-22, SQ-FL-02; client: the machine runs, JEI) heated basin sugar + 250 mB milk -> 500 mB frosting; compactor over a basin with
  250 mB -> 1 Frosting item; mixer 500 mB + Baked Cake Base + sweet berries -> Cake (no Spout cake). JEI lists the Frosting fluid next to the item.
- [x] **RC-14 Cultivated beef:** cow sample syringe + culture base + slime ball -> beef culture; heated mixer with diluted
  bone meal and plant oil -> 3; knife -> 4 raw beef. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-01).*
- [ ] **RC-82 Culture in the cooking pot:** JEI beef culture -> U: a cooking pot recipe beef culture + bone meal +
  cooking oil -> 3 beef cultures (`creativedelight:farmersdelightcooking/beef_culture_cooking`); same for the other 6
  cultures. Cook one on a lit stove -> 3 cultures. *2026-12-04 scratch server (r1204, SQ-W3D-04): the recipe, tag, data or server half only passed; the rest needs the game.*
- [ ] **RC-79 Orange and lemon jam from slices (reworked 2026-11-02):** JEI orange jam -> R: the pot recipe cycles
  Orange / Orange Slice in both fruit slots (mason jar container), no separate 4-slice recipe; the heated mixing recipe
  the same. Lemon jam: both lemon slots cycle Lemon / Lemon Slice, the extra Lemon Slice slot stays; no 5-slice recipe.
  Cook 2 Orange Slices + Sugar + Lemon Slice in the pot: Orange Jam.
- [ ] **RC-80 FD ids and crab bars:** JEI grilled salmon, bacon and eggs, salmon roll, cod roll -> one shapeless recipe
  each under `farmersdelight:` (F3 + advanced tooltips show the id), plus the sequenced assembly; crab bars: shapeless
  `creativeengineering:shapeless/crab_bars_manual_only` (2), not offered by a Create mixer.
- [ ] **RC-81 Beignet gone, egg fried rice:** JEI search "beignet" -> nothing; `/give` one -> red REMOVED line. Fried
  rice shows as "Egg Fried Rice", placed on a block as "Placed Egg Fried Rice".

- [ ] **RC-170 Any bread (baking/baked-goods #28):** (recipe level: scratch server PASSED r1031 2026-10-31, SQ-BJ-02, -02b; JEI: in game) JEI `#forge:bread` -> U: the burgers, FD chicken / egg / bacon
  sandwiches, More Delight's slice sandwiches, the ham and cheese sandwich (hand and sequenced assembly) all accept a
  bread slice, toast, cornbread, garlic bread and plain bread in their bread slot. A toast-only recipe (cheese toast,
  caviar toast) still asks for toast.
- [ ] **RC-171 Bread does not copy:** (recipe level: scratch server PASSED r1031, SQ-BJ-02, -02b; Canned Bread has no recipe under its own id: client check) a knife on garlic bread on the cutting board does nothing (banana bread slices since 2026-12-26, 2.7); bread
  slice cutting and toasting still take only their own input; Canned Bread still takes plain bread only; the
  Architect's Palette bread block still takes 9 plain bread.
- [ ] **RC-172 Jam bottles gone (dishes/jams #1, #3):** (recipe level: scratch server PASSED r1031, SQ-BJ-01, -01b; "jam bottle" also matches Upgrade Aquatic's mulberry jam bottle, not removed; JEI: in game) JEI search "jam bottle", "relish bottle", "sweet berries jam",
  "glow berries jam" -> nothing; `/give` one -> red REMOVED line; `logs/kubejs/server.log` has no recipe error from
  `vintagedelight/jams.js`. Pepper Jam Jar and Relish Jar remain, each with its pot recipe and no bottle craft.
- [ ] **RC-173 Grape and cherry jam (dishes/jams #4):** (recipe ids: scratch server PASSED r1031, SQ-BJ-01; cooking, placing, eating: in game) JEI Green Grape / Red Grape / Cherry Jam Jar -> R: Cooking Pot,
  4 white grapes (or red grapes, or cherries) + sugar + lemon slice, 2 empty mason jars -> 2 jars; a heated mixer copy
  (Slice & Dice). Cook one: 2 jars out, 2 empty jars used. Each places 1 to 4 per block (sneak-use), shows its green,
  purple or red contents, breaks into the jars it holds; eating one gives 7 hunger, Comfort 5 min, an empty jar back.
  A Supplementaries jar fills from it.
- [ ] **RC-174 Relish is an ingredient:** (tags: scratch server PASSED r1031, SQ-BJ-03) `/kubejs hand` on a Relish Jar: in `#creativedelight:food_type/ingredient`,
  not in `#forge:jam_jars` or `#vintagedelight:savory_jam`; the Pickling Jar's jam -> vinegar recipe does not accept it.
- [x] **RC-175 PB and J takes any jam:** grid bread + nut mash bottle + a Fruits Delight jam, or a grape / cherry jam
  jar -> PB and J; the jar comes back as an empty mason jar. *2026-12-04 scratch server PASSED (r1204, SQ-W2FR-02).*
- [ ] **RC-176 Bottle jams in mason jars:** (recipe level: scratch FAILED r1102b, SQ-PSU-06: the lemon and orange jam-from-slices pot recipes still took a glass bottle; FIXED 2026-11-02 by removing them, slices now go in Fruits Delight's own recipes, RC-79; rerun SQ-PSU-06) eat a Fruits Delight jam and Upgrade Aquatic's mulberry jam: an empty mason
  jar comes back. JEI: the jam's pot recipe shows the mason jar as container; Spout filling takes a mason jar; Item Drain
  gives one back. A jam block crafted back to jams takes mason jars.
- [ ] **RC-177 Old bottles convert:** (inventory swap: scratch server PASSED r1102b, SQ-PSU-08; JEI: in game) in an old world with a vinegar bottle, an apple sauce bottle, a pepper jam bottle and
  Vintage's sweet berry jam jar in a chest: after loading they are a vinegar jar, apple sauce jar, pepper jam jar and
  Fruits Delight's Sweet Berry Jam. JEI shows no vinegar or apple sauce bottle, and no recipe turns a jar into 3 jars.
- [ ] **RC-178 Jar values:** (r1102b SQ-PSU-09 OPEN: the mason jar remainder PASS; the vinegar jar has Vintage's values but no Nourishment, `comfort_nourishment.json` sets none: owner call whether the row or the data is wrong) hover the vinegar jar and apple sauce jar (AppleSkin): Vintage Delight's own values, unchanged
  by the pack; their effects (Nourishment, Comfort) unchanged. Cheese curds and fermented leather take a vinegar jar.
- [ ] **RC-179 Honey 1 to 1:** (recipe ids: scratch server PASSED r1102b, SQ-PSU-07 half; the no-jar-to-jar check is a batch fault, rerun) grid honey bottle + empty mason jar -> honey jar and a glass bottle left; honey jar + glass
  bottle -> honey bottle and an empty mason jar left; the honey jar still places as a block.
- [ ] **RC-180 New jam jars:** (SQ-PJL-02) pot 4 Ancient Fruit / bananas / mulberries / strawberries + sugar + a Lemon Slice in
  an Empty Mason Jar -> 1 jar each; JEI shows no Upgrade Aquatic Mulberry Jam Bottle or Mulberry Jam Block, and an old one
  in a chest becomes the Mulberry Jam Jar / the new Mulberry Jam Block.
- [ ] **RC-181 Jam and jello blocks:** (SQ-PJL-03) 8 jars -> a jam block; a jam block + 8 empty jars -> 8 jars; the same for
  jello with bowls. A jam block slows you and you slide down its side; a jello block bounces; a piston moves a jam block with
  a jello block of the same jam stuck to it, not one of another jam.
- [ ] **RC-182 Jam cauldrons:** (in game) a water cauldron + a Lemon Slice -> Lemonade Cauldron; over a lit campfire, 12
  cherries -> a full Cherry Cauldron (water in the jam color); sugar -> Cherry Jam Cauldron; 3 Empty Mason Jars take 3
  Cherry Jam Jars and leave a cauldron. Again with a Slime Ball before emptying: Cherry Jello Cauldron, 3 bowls -> 3 Cherry
  Jello. Fruits Delight's Apple Jam Cauldron fills an Empty Mason Jar, not a glass bottle; JEI's cauldron pages show both.
- [ ] **RC-183 Create jams:** (SQ-PJL-04) Spout an Empty Mason Jar with 125 mB cherry jam -> Cherry Jam Jar, drain it back;
  compact 1000 mB -> jam block; heated Mixer: 4 cherries, sugar, Lemon Slice, 100 mB water -> 125 mB jam; slime ball + 125 mB
  jam -> 125 mB melted jello; bowl + 125 mB melted jello -> Cherry Jello. Mulberry uses Create Central Kitchen's jam fluid.
- [x] **RC-184 Placed jams are mason jars:** (in game) sneak-place a Fruits Delight Apple Jam: a Vintage mason jar with the
  apple interior; use more Apple Jam on it up to 4; break it: the Apple Jams drop; a plain click still eats the jam.
  The new jars, apple sauce, nut mash, relish, vinegar and pepper jam jars show the new art in hand and placed. *2026-12-04 scratch server PASSED (r1204, SQ-W2FP-05).*
- [ ] **RC-185 Nut milk jar and one-bottle jars:** (SQ-PJL-05) pot 2 peanuts + sugar in an Empty Mason Jar -> Nut Milk Jar;
  bottle + empty jar <-> jar + glass bottle 1 to 1; drinking it removes one curable effect and leaves the jar.
  Supplementaries jar: one Cherry Jam Jar fills one unit of the jar's contents [3].
- [ ] **RC-186 Arc gilding 4:** (SQ-RC-01) Arc Furnace, a carrot + 4 gold nuggets -> golden carrot, an apple + 4 gold
  ingots -> golden apple; a goldenfood food the same with 4 nuggets; JEI shows 4, not 5.
- [ ] **RC-187 Jars and bottles 4:** (SQ-RC-02) crafting a mason jar gives 4 Empty Mason Jars, 3 glass in a V gives 4
  Glass Bottles; JEI shows one glass bottle recipe (Creative Delight's), not vanilla's 3.
- [ ] **RC-188 Banana bunch:** (SQ-RC-03) a knife on a Cutting Board holding a Banana Bunch gives 6 bananas; right-clicking
  a bunch in hand still opens it as Neapolitan does.

Scratch run r1114 (2026-11-14, [scratch_run_2026-11-14.md](testing/scratch_run_2026-11-14.md) 8): SQ-PJL-04 PASS (one Creative Delight filling and emptying recipe per jam jar and jello).

Scratch run r1126q (2026-11-26, [scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md) 7.2): SQ-CDFL-05 PASS (no bone_broth dict_tag_check line).

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **RC-193:** ([a_data.qb](todo/build_1_4_0/tests_draft/a_data.qb)) Scripts load clean and every removed recipe is gone. Action: KubeJS server log read; `/dumpfood`; `recipe_check.py removed`. Expected: no script error; none of the 105 removed recipe ids is loaded; nothing makes Hostile Cooked Endermite, Crawling Cookie, End's dried endermite meat, Miner's Takoyaki, Glow Ink Pasta or Moss, and nothing takes the last three.
- [ ] **RC-194:** ([a_data.qb](todo/build_1_4_0/tests_draft/a_data.qb)) Sandwiches, burgers and wraps: loaf and slices grids, one assembly each. Action: `/dumpfood`; `recipe_check.py sandwich`. Expected: every sandwich and burger has `_manual_only` on `#creativedelight:sandwich_loaf` and `_slices_manual_only` on bread slices, every wrap a tortilla grid; burgers take `#creativedelight:patty`; counts as listed.
- [ ] **RC-195:** ([a_data.qb](todo/build_1_4_0/tests_draft/a_data.qb)) Doughs: bread from furnace, smoker and campfire, bread blocks by smoking, pie crust and cake base. Action: `/dumpfood`; `recipe_check.py dough`. Expected: oat, cucumber, potato and sweet potato dough and sourdough cook to a loaf at all three stations; five dough blocks smoke into a bread block; 3 pie crusts from compacting; bread slab, crustless block and tortilla as listed.
- [ ] **RC-196:** ([a_data.qb](todo/build_1_4_0/tests_draft/a_data.qb)) Meals: opened slots, tags in the pots, honeycomb, gelatin, Oven lasagna and waffle, rolls. Action: `/dumpfood`; `recipe_check.py meal food`; `rdetail` of the old lasagna ids. Expected: every changed meal takes the listed tags and no longer the single item before; Lasagna Pan and Crimson Lasagna come from the Oven only.
- [ ] **RC-197:** ([a_data.qb](todo/build_1_4_0/tests_draft/a_data.qb)) Kettle: 14 new brews. Action: `/dumpfood`; `recipe_check.py kettle`. Expected: the 14 brews exist (juices of apple, blueberry, cherry, glow berry; Creamy Corn Drink, Cloud Latte, Hot Chocolate, Chocolate Milk, Mango Milkshake and the others of the table).
- [ ] **RC-198:** ([a_data.qb](todo/build_1_4_0/tests_draft/a_data.qb)) Assemblies: outputs, and first steps that tell foods on one base apart. Action: `/dumpfood`; `recipe_check.py assembly`; `rdetail` of the 23 reordered assemblies. Expected: all 76 new or changed assemblies load with their output; the first Deployer step of each reordered one holds the item named here, so no two on paper, dough, stick, bowl or stone slab start alike.
- [ ] **RC-199:** ([a_live.qb](todo/build_1_4_0/tests_draft/a_live.qb)) Live Deployers: 14 assemblies on four shared bases each start as their own food. Action: creative motors, Deployers and Depots; paper, dough, smooth stone slab and stick, each with the first item of one assembly in the Deployer; 600 ticks; the Depots read. Expected: each Depot holds the `incomplete_` item of its own assembly.
- [ ] **RC-200:** ([a_live.qb](todo/build_1_4_0/tests_draft/a_live.qb)) Dough bakes in a furnace, a smoker and on a campfire. Action: oat dough in a furnace, potato dough in a smoker, sourdough and cucumber dough on a campfire, a dough block in a smoker; 700 ticks; all read. Expected: bread, bread, one sourdough bread and one bread on the ground, one bread block.
- [ ] **RC-201:** ([c_gameplay.qb](todo/build_1_4_0/tests_draft/c_gameplay.qb)) Recipes of step 3a: engines, cart wheel, plow, backpack, saddle, leather horse armor. Action: `/cdevtest rdetail` and `makes` on each; the hardened leather tag. Expected: steam locomotive and tug take the blackstone blast furnace; the wheel is 4 sticks and 4 iron plates (and an Engineer's Workbench blueprint makes 2), the plow has an iron plate; backpack, saddle and leather horse armor take hardened or ersatz leather, no plain leather.
- [ ] **RC-202:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Recipes of step 4b: removed ids, Hostile Delight, Golden Melon Slice, knife, breads from the Oven, pie assemblies. Action: registry search for the 6 removed ids; `makes` of 16 foods without a recipe; the nugget ring around a melon slice; recipe details. Expected: no removed id is registered; the 16 have no recipe; one Golden Melon Slice from the ring; every other recipe as named in the checks.
- [ ] **RC-203:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Vintage's cheese wheel, slice, mold and curds have no recipe or cheese tag; Cheese Burger takes any cheese; two burger assemblies; cans; Cyan Cheese on sugar. Action: `makes`, `tagsof` and `tag` of the hidden cheese; 8 burger grids; details of the two assemblies, the cans and the Keg recipes. Expected: none of the four is made by anything; Flaxen, Goat and Chalky cheese each give the Cheese Burger, on bread and on slices; Delightful's grid gives its Cheeseburger; Vintage's slice gives nothing; the Cheese Burger assembly starts with onion, the Vegan Hamburger's with its patty.
- [ ] **RC-204:** ([h_engineering_server.qb](todo/build_1_4_0/tests_draft/h_engineering_server.qb)) Coke oven: sawdust soaks 50 mB of creosote each; partial fills last over a reload; nothing is lost; buckets as before. Action: six coke ovens filled by `/cdevtest multiblock`; slots and tanks read; the partial one unloaded and loaded again, then 20 mB more. Expected: 10 Sawdust and 500 mB become 10 Creosote Soaked Sawdust and an empty tank; two Sawdust wait beside 30 mB; one keeps 30 mB in the item over the reload and is done with 20 more; a full output slot or water changes nothing; a bucket fills as before.
- [ ] **RC-205:** ([h_engineering_server.qb](todo/build_1_4_0/tests_draft/h_engineering_server.qb)) Coke oven with hoppers: 8 Sawdust and a bucket in, 8 soaked and a full bucket out, 1400 mB used. Action: a hopper on top holds 8 Sawdust and 1 bucket, the oven 1400 mB, a hopper below takes the results; 20 s. Expected: the lower hopper holds 8 Creosote Soaked Sawdust and 1 creosote bucket, the upper hopper and the oven are empty, the tank too; no more and no less.
- [ ] **CQ-RC-206** ([h_client.qb](todo/build_1_4_0/tests_draft/h_client.qb)): Half soaked Sawdust says how much it holds; the coke oven screen shows it in the container slot. Action: the tooltip of Sawdust with 30 mB and of plain Sawdust; the screen of a coke oven with one half soaked Sawdust. Expected: text: "Creosote: 30 / 50 mB" on the first only; LOOK: the item in the container slot.

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [x] **RC-208:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Upgrade Aquatic's Mulberry Bread is merged into Bread with Jam: no recipe makes the old one. Expected: no recipe gives the old bread; bread and a jam jar give Bread with Jam. *2026-12-29 scratch server PASSED (r1229).*
- [ ] **RC-209:** ([k_client.qb](../tools/scratch_query/batches/r1229/k_client.qb)) Lab furnace with Bricks: the recipe choice button. Expected: LOOK: the choice button is there.

### 1.4.0 leftovers 2 tests (open)

Rows of scratch run r1231 ([run doc](testing/scratch_run_2026-12-31.md): boots and setup). Each line names its batch.

- [ ] **RC-221:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) No recipe has an ingredient that nothing fills. Expected: no recipe takes the barrier; the coil, the inverter, the ceiling tile and the punch card take cardboard, the four End's Delight meals the Shulker Mollusk where they had none; the vault from a container and the trim placeholder are gone.
- [ ] **RC-222:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) The seven Dustrial Decor recipes that name cardboard take the tag. Expected: the four cardboard armor pieces, the door, the trapdoor and the smooth cardboard list cardboard or a stick, so they take the tag, not the item.
- [ ] **RC-223:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) Shulker Omelette, its mixture and the Ghost Pepper Popcorn Box have no recipe, and can still be given. Expected: no recipe of its own makes or takes one of them (salting the popcorn box included; the recipes that take any food, the diet log and Biomancy digesting, may list the omelettes); the bot gets all three.
- [x] **CQ-RC-222:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Bread block: crustless by knife, slab by hand and Stonecutter, nub in the Stonecutter. Expected: the Crustless Bread Block has a Cutting Board tab, the slab a crafting and a Stonecutter tab, the nub a Stonecutter tab. (TODO `baking/baked-goods #10`) *2027-01-01 scratch client PASSED (r0101, CQ-RC-222).*
- [x] **CQ-RC-223:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Cherry Pie and Blueberry Pie have Oven, crafting and Cutting Board pages; the pie slices and sacks without a fruit are gone. Expected: both pies and their slices are in JEI with their recipes; no Crimson Berry, Nightshade Berry, Gloomgourd or Source Berry Pie slice, no Crimson or Nightshade Berry Sack. (TODO `baking/baked-goods #13`, `baking/baked-goods #14`) *2027-01-01 scratch client PASSED (r0101, CQ-RC-223).*
- [x] **CQ-RC-224:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Every burger takes any patty; the Cave Carrot cuts to one kind of patty. Expected: the four patties have crafting uses and the burger lists them in one slot; the Baked Cave Carrot gives Cave Carrot Patties and nothing else on the Cutting Board; the insect wrap takes an arthropod. (TODO `dish-merges #1`, `dishes/meals #14`, `mod-integration #254`) *2027-01-01 scratch client PASSED (r0101, CQ-RC-224).*
- [x] **CQ-RC-225:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) A honeycomb sweetens: 2 sugar in the mixer, honey toast, and a place in the Oven and the Cooking Pot. Expected: the honeycomb has mixing, Oven, Cooking Pot and crafting tabs; one gives 2 sugar; the Toast with Honey takes a honey bottle or a honeycomb. (TODO `dishes/ingredients #22`) *2027-01-01 scratch client PASSED (r0101, CQ-RC-225).*
- [x] **CQ-RC-226:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Opened meal slots in JEI: salad foraging, omelet vegetables, root vegetables, pickled onion and garlic. Expected: glow lichen and omelette have a crafting tab, the ghost pepper, beetroot and turnip a Cooking Pot tab, pickled onion and pickled garlic a crafting tab; each recipe lists the item in its slot. (TODO `dishes/meals #15`, `dishes/meals #21`, `dishes/meals #24`, `dishes/meals #29`) *2027-01-01 scratch client PASSED (r0101, CQ-RC-226).*
- [x] **CQ-RC-227:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Steak and Broccoli by hand with mashed or baked sides; caviar in the rolls, the salad and its can. Expected: both mashed potatoes and caviar have a crafting tab; Steak and Broccoli has the two hand recipes; the Tobiko Roll takes frogspawn or caviar and gives 3; Canned Caviar is in JEI. (TODO `dishes/meals #35`, `dishes/ocean #6`) *2027-01-01 scratch client PASSED (r0101, CQ-RC-227).*
- [x] **CQ-RC-228:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Pickle, Enzymes and Century Egg in JEI; Squid and Pickles takes the pickled vegetables. Expected: the Pickle comes from the Pickling Jar with cucumber or zucchini; Enzymes are ground and only feed the jar; the Pickled Egg's jar page is the Century Egg; raw sea pickle is not a pickled vegetable. (TODO `dishes/pickles-and-ferments #2`, `dishes/pickles-and-ferments #5`, `dishes/pickles-and-ferments #9`) *2027-01-01 scratch client PASSED (r0101, CQ-RC-228).*
- [ ] **CQ-RC-229:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Placed pies and the Honey Cake: a knife takes a slice as an item; the other slices have a Cutting Board page. Expected: every slice has a Cutting Board tab; each placed one goes from bites=0 to 1 and gives one slice of its own; LOOK: a slice is missing from each. (TODO `baking/baked-goods #13`, `baking/baked-goods #14`, `cakes-and-pies #3`)

## 8. History

- By 2026-09-27 (initial git commit): the folder, first on `global.CE`, then on `global.NCH`; shipped with 1.0.3.
- 2026-10-02: fried egg restore and cooking oil `_manual_only` ([food.md](food.md)).
- 2026-10-18: muffins on `#forge:dough` ([oven.md](oven.md)).
- 2026-10-18: this writeup; findings F1 to F7; tests RC-01 to RC-14. No code changed.
- 2026-10-19: cornmeal item and recipes, pie crust from flour and milk, pancakes take cornmeal (2.1); RC-15 to RC-18.
- 2026-10-19: cornmeal, pie crust and pancakes STAGED in pack 1.0.8 ([plan_1.0.8.md](plans_archive/plan_1.0.8.md) OV); DEPLOYED
  with 1.0.8 (2026-10-19 10:20).
- 2026-10-20 (c82dd31): millstone mirrors of the four corn crushing recipes; not shipped.
- 2026-10-21: the pack's own food grinding (corn, crate, kernels, bag, hay bale) moved to NCH `foodGrinding`:
  crushing wheels + Millstone + a mortar and pestle craft; the hay bale gained its Millstone recipe; other mods' food
  milling got mortar crafts from a catalog ([kitchen.md](kitchen.md) 2.6, TODO `cooking/kitchen #10`). RC-19. Not
  shipped.
- 2026-10-21: cornmeal fixes (`dishes/ingredients #14`, F8): raw tortilla takes a water bottle, washing cornmeal ->
  raw tortilla, Bottler cornmeal + 250 mB water -> raw tortilla, mortar corn 2 -> 3 (the Create machines' average),
  crates and bags off the mortar, wild corn grinds as corn on Create machines and the mortar; muffins left for
  `baked-goods #2`. RC-53, RC-54. Not shipped.
- 2026-10-21: meals (TODO `dishes/meals` #1 to #3, [brief](briefs/dishes_meals.md)): heatless meal rule and `_manual_only`
  ids, four new heatless meals, per-meal fixes, shaped burgers, merged quiche, 16 new assemblies (2.3); tags
  `soup_veggie_cooked`, `exotic_fruit`, `fruit_salad_slice`. RC-55 to RC-64. Not shipped.
- 2026-10-21: Feast Plating JEI tab (TODO `dishes/meals #5` part a; Creative Common 1.1.01, not deployed): every FD
  feast block plus popcorn box, pizza and stuffed hoglin, leftovers from the loot table (2.3). Loot evaluation
  checked headless (roast chicken -> bowl + bone meal, hoglin -> 2 bones). RC-65.
- 2026-10-21: meals #4, #7, #8, #9 ([brief](briefs/dishes_meals.md)): grid routes for 8 pot meals and dog food, squid
  ink pasta two-fluid mixing, pot frying for any fish (Fish Tempura, Fries, Fish and Chips; PneumaticCraft frying out;
  Rustic slices in `#forge:sliced_potato`), golden food on vanilla gold with a smaller machine discount (F5, F7).
  RC-66 to RC-70. Not shipped.
- 2026-10-22: drinks #4 to #6 ([brief](briefs/food_drinks.md)): chorus juice fluid (the pack's first, new
  `development/creativeDelight/src/main/resources/kubejs_startup/creativeengineering/fluids.js`) with pot, mixer, spout, drain and Bottling Machine routes; berry matcha latte
  in the kettle (new NCH `frBrewing`) and a grid recipe that no longer eats a bottle; glass bottles on CfB milk and
  cow jars (`milk_jar.js`). RC-71 to RC-74. Not shipped.
- 2026-10-22: ingredients #4, #5 ([brief](briefs/dishes_ingredients.md)): bone broth grid routes for 6 soups / stews
  and heatless routes for 7 mod pastas (new key `i.t_cooked_duck`); ice cubes by hammer (4) and IE crusher (3),
  Neapolitan's broken cutting recipe removed, every ice food on `#forge:ice_cubes`. RC-75, RC-76. Not shipped.
- 2026-10-22: F1 and F2 closed (TODO `recipes/cooking #1`, #2): both removals kept, smoker comment fixed, RC-01 and
  RC-02 given expected answers. No recipe change.
- 2026-10-22: ingredients #2 ([brief](briefs/dishes_ingredients.md)): egg solution and frosting fluids (`fluids.js`,
  tank-only); egg solution Create routes for 11 foods, frosting by mixer, compactor and cake spout (2.2). RC-77,
  RC-78. Not shipped.
- 2026-10-22 (doc audit): none of drinks #4 to #6, ingredients #2, #4, #5 has run yet (the bulk scratch run was
  before them). `milk_jar.js` item check fixed (`stack.is(id)` is ambiguous in this Rhino build, now
  `Ingredient.of(id).test(stack)`); the ice food list named `farmersdelight:melon_popsicle`, which doesn't load
  (Abnormals Delight's `abnormals_delight:neapolitan/melon_popsicle` replaces it), now that id. Scratch checks
  queued with `tools/food_drinks_probe/food_drinks_probe.js` (SQ-DR, SQ-IN, SQ-FL); RC-71 to RC-78 marked client or
  scratch per part.
- 2026-10-22: server-side checks of cornmeal (2.1, RC-15 to RC-17) and the meals of 2.3 (TODO `dishes/meals #1` to `#4`,
  `#7`, `#8`: ids, inputs, removed ids, one grid recipe per burger) queued as SQ-OF-04, SQ-OF-07 to SQ-OF-11
  (`scratch_queue.md` (removed 2026-12-01), probe `tools/older_food_probe.js`, `/ofprobe`). JEI, names and
  crafting by hand stay in game.
- 2026-10-22 (second bulk run): SQ-DR-00 to SQ-DR-03, SQ-FL-01, SQ-FL-02, SQ-IN-01, SQ-IN-02, SQ-OF-04 and SQ-OF-07 to
  SQ-OF-11 all PASS on the scratch server (results in `scratch_queue.md` (removed 2026-12-01)); the
  client and crafting halves of RC-15 to RC-17, RC-55 to RC-69 and RC-71 to RC-78 stay in game.
- 2026-10-23: F6 fixed (`recipes/cooking #3`); orange jam from slices (`baking/sweets #6`), fruit beignet removed
  (`dishes/meals #19`), fried rice renamed Egg Fried Rice (`dishes/meals #17`). Tests RC-79 to RC-81. Not run in game.
- 2026-10-24: planned scratchpad rows added to section 4 (drinks, jams, meals, baking, shulker bowl); no code changed.
- 2026-10-27: cultures and culture blocks registered by Creative Delight (`kubejs_startup/creativeengineering/cultures.js`,
  ids unchanged), their tags in `creativedelight/cultivated_meat_tags.js`; cooking pot culture growth added (7 rows);
  all cultivated-meat code reserved for Creative Cultivation (creative_delight.md 29.5). Test RC-82. Not run in game.

- 2026-10-28: planned from the scratchpad: raise coleslaw nutrition (TODO `dishes/meals #42`), rename cucumber pasta to Veggie Pasta with more vegetables and a less minty color (`dishes/meals #43`). Tropical Pizza stays `dishes/meals #27`. No code changed.

- 2026-10-29: any bread in any bread recipe (`baking/baked-goods #28`, CD `creativedelight/bread_recipes.js`; ham and
  cheese sandwich in cooking.js). Jams: the jam and relish bottles and Vintage's sweet berry and glow berry jams removed,
  relish out of the jam tags, Green Grape, Red Grape and Cherry Jam Jars added (Vintage port `-09` + CD
  `vintagedelight/jams.js`), PB and J takes any jam. Tests RC-170 to RC-175. Not run in game.
- 2026-10-31: deep scan: F1 points at the smoker removal's current file (Creative Delight `minecraft/recipes.js`); `recipes/cooking #4` marked built (shell -> 12, SQ-CM-06 PASS). No code changed.
- 2026-10-31: scratchpad notes translated into TODO rows (`dishes/ingredients #25`). No code changed.
- 2026-11-02: mason jars only (bottle jams to mason jars, Vintage bottles merged, vinegar and apple sauce bottles removed,
  honey 1 to 1; `dishes/jams #1`, `items/jars #8`, `#9`). Tests RC-176 to RC-179. Not run in game.
- 2026-11-03: pack jam line, nut milk jar, placed Fruits Delight jams as mason jars, one-bottle jars (`dishes/jams #1`,
  `#8`). Tests RC-180 to RC-185, scratch SQ-PJL-01 to -05. Not run.
- 2026-11-02: deep scan 2026-11-02: RC-176 to RC-179 annotated with the r1102b results (SQ-PSU-06 FAIL: lemon and
  orange jam from slices still bottle; SQ-PSU-07, -08 PASS; SQ-PSU-09 open); RC-01, RC-02 given scratch rows
  SQ-RCO-01, -02.
- 2026-11-16: Arc Furnace gilding takes 4 gold (was 5); mason jar and glass bottle crafts give 4 (were 3); banana bunch on the
  Cutting Board -> 6 bananas (2.6). RC-186 to RC-188; queue SQ-RC-01 to -03 (plan_small_fixes_1116.md). Not run.
- 2026-11-20: bone broth fluid, 250 mB per bowl both ways, soups in the Create basin (2.2 Bone broth fluid;
  plan_owner_rows_1120.md G2b). RC-192, SQ-CDFL-05, CQ-CDFL-02. Needs the CD jar.
