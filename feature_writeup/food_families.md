# Food families

Test prefix **FF-** · Last updated **2026-11-02** · Overall status **Produce families (fruit to dairy) DECIDED and applied 2026-10-25; baked families (cookie, cake, pie, muffin, quiche) restructured and applied 2026-10-27 (4.6); both BUILT and shipped (1.1.03, 1.1.04), scratch server PASSED except SQ-FFB-01 (deep scan 2026-11-02), not run in game; every other family: DESIGN draft, decisions open**

## 0. At a glance

Every food in the pack, plus every whole food block (cakes, pies, pizzas, feasts), sorted into **families** by culinary
form (jam, pie slice, juice, burger), so one set of rules covers a whole family: should it be canned, where it can be
put down, and what recipe shape it takes at each station. Families nest like food types do (`pie/slice` is in `pie`).

| Part | Where | Status |
|---|---|---|
| Families (criteria, membership) and their rule rows | [tools/food_families.py](../tools/food_families.py) `FAMILIES`, `classify()`, `RULES` | draft 2026-10-23 |
| 3.1 Family rules (rule / planned / decision per field) | section 3.1 (generated) | stated rules cited; 2026-10-24: the planned rows of the food TODO families added; 2026-10-25: fruit, veggie, meat, fish, egg and dairy decided (4.4); the other Decision rows wait on you (4.2) |
| 3.2 Compliance (members in line, per field) | section 3.2 (generated) | from the 2026-10-24 dumps |
| 3.3 Foods without a family | section 3.3 (generated) | 24 foods, 36 skipped items |
| 3.4 Members by family (every member, every checked row) | section 3.4 (generated) | from the 2026-10-24 dumps |
| Applying the produce rules (4.4): recipes, coaster tag, Display Delight dish blocks, cans | BUILT 2026-10-25, shipped with 1.1.03 (2026-10-26); scratch server PASSED (SQ-FF-01 r1031, SQ-FF-00 and -02 r1102b; deep scan 2026-11-02); not run in game | FF-01 to FF-08 (7), scratch queue SQ-FF |
| Baked families (4.6): pizza, quiche, lasagna and dessert families; cookie, cake, pie, muffin and quiche members on their rules | BUILT 2026-10-27, in the Creative Delight jar since 1.1.04; scratch SQ-FFB-00 PASS r1102b, SQ-FFB-01 no verdict yet (deep scan 2026-11-02); not run in game | FF-11 to FF-14, scratch queue SQ-FFB |
| Pancake family (4.7): `dessert/pancake`, food type `sweet/pancake`, Sweet Potato Pancakes placed | BUILT 2026-11-02, Creative Delight jar not built; not run | FF-15 to FF-17, scratch queue SQ-PCK, CQ-PCK |
| Applying the rules of the other families | not started | after the decisions |

**Counts (2026-10-24 dumps, 2026-10-27 tree):** 1416 items in 33 families and 76 subfamilies, 22 without a family, 64
skipped (sequenced assembly intermediates, lunchboxes, black powder cakes, removed and merged items); none unsorted.
**Open first:** section 3.1, then 4.2 (4.4 for what the produce decision changed). To change a family or a rule, edit `RULES` / `classify()` in the tool; the tables follow.
**Refresh:** `/dumpall` (needs `/dumpfood`, `/dumpplaceable`, `/dumptags item`) -> `python3 tools/food_families.py`
(or `/cdevgen run food_families`). No reload: nothing in game reads it.

## 1. Overview

The pack already sorts food into 31 **food types** ([food.md](food.md) 2.1) for value tuning and Spice of Life. Those
sort by cooking state (raw, cooked, meal, sweet), so they don't carry recipe rules: `sweet` alone holds 190 items
(jellos, pie slices, candy, ice cream, waffles) with no shared recipe shape. Families sort by **what the food is**.
Every food keeps its food type and gets one family (or none, 3.3).

How the file works, in the order of section 3:

1. **3.1 Family rules.** One row per family and subfamily: criteria, parent, and four fields: cannable, placeable,
   recipe shape by station, other. Each entry is one of:
   - **Rule**: already stated in a writeup and built. The source is linked (can parity, oven.md, recipes_cooking.md,
     placeable_food.md, alcohol.md).
   - **Planned**: stated in a TODO row, not built yet.
   - **Decision**: nothing stated. The text is a proposal, mostly what the members already do, for you to accept or
     change, the same way the can parity worksheet's `?` rows worked.
   A subfamily without its own entry for a field takes its parent's ("as fruit"). The Other column also shows each
   family's values now (hunger, saturation, stack, container) and what its members go into.
2. **3.2 Compliance.** Per family, how many members are in line with each field, as passed/checked, split into rule,
   planned and decision counts. Each member is checked against its own subfamily's entries, so a parent row adds up its
   subfamilies. The last two columns show where members place and which stations make them now.
3. **3.3 Foods without a family.** Magic and one-off foods (food type `special`) and single odd fits, with their
   closest family. They keep their own recipes. Also the items skipped on purpose.
4. **3.4 Members by family.** Every member, with ok / **no** / - for each checked entry (R1, R2... listed above each
   table), its can state, placement and stations.

## 2. Reference

- **Cannable** is checked against the can parity worksheet, not against a family-wide guess: each food's `Want` cell
  in [can_parity.md](can_parity.md) section 2. A cut form with a row marked "alt input of" follows its whole item's
  Alt input cell (`Raw Chicken Cuts: x`); a feast serving that "shares Canned X" is n/a (the feast block fills the
  can). "Has a can" = a can source in `food_types.json` "canned", or the food slot (first input group) of any can
  recipe in `can_types.json`; additives (sugar, broth, vinegar) don't count. A food with no row passes only when it
  has no can; a whole block with no row is n/a.
- **Placeable** methods: *own block* (cakes, pies, pizza, feasts, popcorn and nachos boxes), *own block, sneak*
  (Fruits Delight jams, Vinery bottles), *DD placed* (Display Delight display block), *Food Plate*, *Small Food Plate*,
  *coaster* (`#brewinandchewin:placeable_on_coaster`), *Supp. jar* (`#supplementaries:cookies`, or a soft fluid
  container: soups, drinks and jams from the Supplementaries jar, other mods' jars and `kubejs/data/*/moonlight/soft_fluids`).
  Data: [placeable_food.md](placeable_food.md)'s tags and the live Display Delight maps.
- **Stations** are recipe types from the recipe dump. Not counted: Garden Cloche (growing), and unpacking a crate,
  sack or storage block. Some stations repeat another's recipes for automation, so the rules name the first one:
  - Slice and Dice = Cutting Board (87 of 87 foods).
  - Mixer ⊇ Cooking Pot (176 of 180, plus 56 more): Slice & Dice turns pot recipes into heated mixing and skips ids
    ending `_manual_only` ([recipes_cooking.md](recipes_cooking.md) 3).
  - Spout ⊇ Keg pouring (all 17).
  - Smoker ⊇ Furnace, Smoker ≈ Campfire / Skillet: vanilla's cooking trio, 68 foods in all three.
- **Checks** look at station plus ingredient: "Oven with pie crust" passes when some Oven recipe for the item has
  `pie_crust` among its inputs (tags are resolved). "No other recipe" passes when every station that makes the item is
  in the list. A check that doesn't apply to a member shows `-`.

## 3. Families

Family tree (subfamilies in brackets):

- Produce and protein: `fruit` (whole, berry, cut, cooked), `veggie` (raw, raw_cut, cooked, cooked_cut), `meat` (raw,
  raw_cut, cooked, cooked_cut), `fish` (same four), `egg` (cooked, dish), `dairy`
- Bread and kitchen: `bread` (loaf, slice, flat), `ingredient` (dough, sauce, other), `preserve` (jam, spread, pickle)
- Sweets: `jello`, `pie` (sweet and savory, each whole, slice, small), `cake` (whole, slice, muffin), `cookie`, `dessert` (brownie, pudding,
  pastry, waffle, roll, other: the catchall for any sweet or baked food with no other family), `candy` (bar, piece,
  coated, marshmallow), `frozen` (ice_cream, popsicle, shaved_ice)
- Savory bakes: `pizza` (whole, slice), `quiche` (whole, slice), `lasagna` (whole, serving)
- Hand food: `sandwich` (wrap), `skewer`, `roll`, `stuffed`, `snack`
- Bowl and plate: `salad`, `soup` (soup, stew), `meal` (meat, fish, veggie, fruit, other), `feast` (whole, serving)
- Drinks: `drink` (juice, smoothie, lemonade, tea, coffee, milk, soda, warm, other), `alcohol` (wine, brew, spirit, mixed)
- Overlays: `golden` (enchanted), `can`, `hazard`. Their members wrap a base food; the rules are about the wrapper.

<!-- FAMILIES:BEGIN (generated by tools/food_families.py, do not edit by hand) -->

1661 items in 34 families and 85 subfamilies; 9 without a family (3.3); 189 skipped (3.3); unsorted 0.
Rule rows: 160 stated, 107 planned, 16 decisions.

### 3.1 Family rules

One row per family and subfamily. A field a subfamily does not set is its parent's ("as parent").
**Rule** = stated and built, **Planned** = stated in a TODO row, **Decision** = no stated rule yet: the text is a proposal, mostly what the members do now, to accept or change.

| Family | Parent | Criteria | Cannable | Placeable | Recipe shape by station | Other (values, uses) |
|---|---|---|---|---|---|---|
| **Fruit** `fruit` | - | A fruit, berry or nut eaten as harvested or cut, or only dried/baked. | **Rule:** Per item, can parity 2.2 (raw: Fruit Meal 5/3 x 3 servings, + sugar, honey or vinegar; pumpkin, melon, cantaloupe, hamimelon and pineapple canned from slices) and 2.6 (dried / baked) ([can_parity.md](can_parity.md)) | **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1)) | **Rule:** none: gathered (owner 2026-10-25 (4.2 D1)) | Now: hunger 1 to 5 (median 3); saturation 0.3 to 6 (median 1.2); stack 64 x51<br>Used in: salad 42; preserve 38; can 36; drink 29; soup 29; skewer 28; meal 23; fruit 22; pie 22; candy 18; 15 more |
| **Whole fruit** `fruit/whole` | fruit | One whole tree or bush fruit (apple, orange, mango, banana). | as fruit | as fruit | as fruit | Now: hunger 2 to 4 (median 3); saturation 0.8 to 2.4 (median 1.8); stack 64 x12<br>Used in: can 12; preserve 12; salad 12; skewer 12; soup 12; drink 9; fruit 6; baked 4; pie 4; alcohol 3; 13 more |
| **Berry** `fruit/berry` | fruit | Small fruit picked by the bunch: berries, grapes, cherries. Nuts are not berries. | as fruit | as fruit | as fruit | Now: hunger 1 to 5 (median 2); saturation 0.3 to 6 (median 0.55); stack 64 x22<br>Used in: salad 21; preserve 20; pie 14; cookie 13; drink 13; skewer 13; soup 13; can 12; candy 11; fruit 11; 10 more |
| **Nut** `fruit/nut` | fruit | A nut or seed eaten as harvested (acorn, walnut, peanut). Canned with salt, not sugar. | **Rule:** Per item, can parity 2.2, but the additive is salt (or bone broth), not sugar, honey or vinegar ([can_parity.md](can_parity.md)) | as fruit | as fruit | Now: hunger 2; saturation 0.4 to 0.8 (median 0.6); stack 64 x2<br>Used in: fruit 2; ingredient 2; salad 2; drink 1; feast 1; meal 1; pie 1; pizza 1; roll 1; skewer 1; 1 more |
| **Fruit slice** `fruit/slice` | fruit | A slice or the flesh of a larger fruit (pumpkin, melon, cantaloupe, hamimelon, pineapple, citrus slices, durian flesh). | as fruit | as fruit | **Rule:** Cutting Board: whole fruit -> slices (owner 2026-10-25 (4.2 D1))<br>**Planned:** A banana bunch cuts into bananas ([TODO](todo/todo.csv) dishes/ingredients #18) | Now: hunger 2 to 4 (median 2); saturation 1.2 to 2.4 (median 1.2); stack 64 x7<br>Used in: can 7; salad 7; drink 6; meal 6; preserve 6; fruit 3; pie 3; soup 3; candy 2; frozen 2; 8 more |
| **Dried or baked fruit** `fruit/cooked` | fruit | A fruit only dried or baked, nothing added. | as fruit | as fruit | **Rule:** Smoker + Furnace + Campfire: whole fruit (owner 2026-10-25 (4.2 D1)) | Now: hunger 2 to 4 (median 4); saturation 1.2 to 4 (median 2.4); stack 64 x8<br>Used in: can 5; candy 2; cookie 2; feast 2; ingredient 2; meal 2 |
| **Vegetable** `veggie` | - | A vegetable, herb or fungus eaten on its own, raw or plainly cooked. | **Rule:** Per item, can parity 2.1 (raw: Baked Potato meal 5/6 x 2, + salt, broth or vinegar) and 2.6 (cooked: x2 x 4 servings, 6 or 5 + salt) ([can_parity.md](can_parity.md)) | **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1)) | **Rule:** none: harvested (owner 2026-10-25 (4.2 D1)) | Now: hunger 0 to 7 (median 3); saturation 0 to 11.2 (median 1.6); stack 64 x102, 1 x1<br>Used in: meal 84; soup 70; feast 59; pizza 59; roll 58; salad 54; can 48; veggie 45; skewer 42; egg 41; 21 more |
| **Raw vegetable** `veggie/raw` | veggie | Whole, as harvested. | as veggie | as veggie | as veggie | Now: hunger 0 to 7 (median 2); saturation 0 to 11.2 (median 1.2); stack 64 x50, 1 x1<br>Used in: feast 37; salad 36; meal 33; soup 31; roll 29; can 26; pizza 26; skewer 25; veggie 21; stuffed 20; 20 more |
| **Cut vegetable** `veggie/raw_cut` | veggie | Cut on a board from a raw vegetable (slices, leaves, florets, diced). | as veggie | as veggie | **Rule:** Cutting Board: whole vegetable -> pieces (owner 2026-10-25 (4.2 D1))<br>**Planned:** Cut sweet potato gives 3 sweet potato slices; cabbage gives 3 leaves with a chance of a 4th ([TODO](todo/todo.csv) dishes/ingredients #20, dishes/ingredients #8) | Now: hunger 1 to 5 (median 1); saturation 0.2 to 6 (median 0.2); stack 64 x17<br>Used in: feast 16; meal 16; roll 16; salad 16; skewer 15; soup 15; pizza 14; veggie 13; egg 11; can 6; 9 more |
| **Cooked vegetable** `veggie/cooked` | veggie | A whole vegetable roasted, baked, boiled or grilled, nothing added. | as veggie | as veggie | **Rule:** Smoker + Furnace + Campfire: the raw vegetable; boiled ones in the Cooking Pot (owner 2026-10-25 (4.2 D1)) | Now: hunger 1 to 6 (median 5); saturation 0 to 9.6 (median 6.6); stack 64 x22<br>Used in: meal 22; soup 21; can 14; roll 13; sandwich 13; stuffed 13; egg 11; veggie 11; pizza 10; feast 6; 13 more |
| **Cooked cut vegetable** `veggie/cooked_cut` | veggie | A cut vegetable cooked, nothing added. | as veggie | as veggie | **Rule:** Smoker + Furnace + Campfire: the cut piece, or Cutting Board: the cooked whole (owner 2026-10-25 (4.2 D1)) | Now: hunger 2 to 3 (median 3); saturation 0.8 to 3.6 (median 3.6); stack 64 x13<br>Used in: meal 13; pizza 9; soup 3; can 2; egg 2; stuffed 2; bread 1; lasagna 1; sandwich 1 |
| **Meat** `meat` | - | Land animal meat, nothing added. | **Rule:** Per item, can parity 2.3 (raw: Meat Meal 5/3 x 4) and 2.7 (cooked: x2 x 3, 5 or 4 + broth; patties, bacon and exotic meats not canned) ([can_parity.md](can_parity.md)) | **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1)) | **Rule:** none: dropped (owner 2026-10-25 (4.2 D1))<br>**Rule:** Every cooked patty, meat or vegetable, is in the tag `#creativedelight:patty`; burgers, the burrito and pasta with meatballs take any of them ([plan_food_farming.md](plan_food_farming.md) 4.16; [TODO](todo/todo.csv) dishes/meals #14)<br>**Rule:** Unused meats (venison, goat) are removed items; Abnormals Delight's duck line takes Untitled Duck Mod's raw duck ([TODO](todo/todo.csv) food/types-and-tuning #10) | Now: hunger 1 to 15 (median 4); saturation 0.1 to 20 (median 3.4); stack 64 x81, 32 x1<br>Used in: meal 81; roll 81; soup 81; meat 65; nofamily 60; pizza 39; quiche 39; sandwich 22; skewer 22; feast 20; 10 more |
| **Raw meat** `meat/raw` | meat | A whole raw cut as dropped by the animal. | as meat | as meat | as meat | Now: hunger 1 to 8 (median 3); saturation 0.1 to 9.6 (median 1.8); stack 64 x26, 32 x1<br>Used in: meal 27; nofamily 27; roll 27; soup 27; meat 26; feast 6; can 5; lasagna 4; sandwich 4; stuffed 4; 4 more |
| **Raw cut meat** `meat/raw_cut` | meat | Cut or minced from raw meat (chops, bacon, mince). | as meat | as meat | **Rule:** Cutting Board: raw cut -> pieces; a seasoned cut is crafted from its raw meat (mint chops); a mob drop is dropped (hoglin ear, strider slice) (owner 2026-10-25 (4.2 D1)) | Now: hunger 1 to 4 (median 2); saturation 0.4 to 5.6 (median 0.8); stack 64 x15<br>Used in: meal 15; meat 15; nofamily 15; roll 15; soup 15; feast 5; can 4; lasagna 4; stuffed 4; snack 1 |
| **Cooked meat** `meat/cooked` | meat | A whole cut cooked, glazed, smoked or dried. | as meat | as meat | **Rule:** Smoker + Furnace + Campfire: the raw cut; cured, smoked, dried or glazed cuts keep their own station (Keg, Smoker, Spout, a craft) (owner 2026-10-25 (4.2 D1)) | Now: hunger 3 to 15 (median 7); saturation 0.9 to 20 (median 10.5); stack 64 x27<br>Used in: meal 26; pizza 26; quiche 26; roll 26; soup 26; meat 16; skewer 13; sandwich 11; nofamily 10; can 8; 8 more |
| **Cooked cut meat** `meat/cooked_cut` | meat | A cut, minced or patty piece cooked. | as meat | as meat | **Rule:** Smoker + Furnace + Campfire: the raw piece (owner 2026-10-25 (4.2 D1)) | Now: hunger 3 to 7 (median 4); saturation 0.8 to 14 (median 4.8); stack 64 x13<br>Used in: meal 13; pizza 13; quiche 13; roll 13; soup 13; meat 8; nofamily 8; skewer 8; sandwich 7; snack 4; 6 more |
| **Fish and seafood** `fish` | - | Fish, shellfish and squid, nothing added. | **Rule:** Per item, can parity 2.4 (raw: Fish Meal 4/2 x 4; slices share the whole fish's count) and 2.8 (cooked: x2 x 3, from the cut) ([can_parity.md](can_parity.md)) | **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1)) | **Rule:** none: caught (owner 2026-10-25 (4.2 D1))<br>**Planned:** Fish eggs accepted in the fish egg roll; salmon eggs renamed caviar (caviar in the sea pickle roll); any tentacle cuts to calamari ([TODO](todo/todo.csv) dishes/ocean #2, dishes/ocean #5, dishes/ocean #4) | Now: hunger 1 to 10 (median 3); saturation 0.2 to 42 (median 1.8); stack 64 x54<br>Used in: meal 47; roll 42; can 37; meat 37; snack 37; soup 36; fish 32; feast 22; ingredient 20; pizza 20; 8 more |
| **Raw fish** `fish/raw` | fish | A whole raw catch. | as fish | as fish | as fish | Now: hunger 1 to 10 (median 2.5); saturation 0.2 to 42 (median 1.05); stack 64 x22<br>Used in: roll 21; meal 19; fish 17; can 15; snack 14; soup 14; feast 13; ingredient 13; meat 13; stuffed 12; 5 more |
| **Raw cut fish** `fish/raw_cut` | fish | Cut from a raw catch (slices, fillets). | as fish | as fish | **Rule:** Cutting Board: whole fish -> slices (salmon, cod, catfish 6); a mob drop is dropped (guardian fillet, squid tentacles) ([recipes_cooking.md](recipes_cooking.md) 2.1; owner 2026-10-25 (4.2 D1)) | Now: hunger 1 to 4 (median 1); saturation 0.2 to 4 (median 0.2); stack 64 x12<br>Used in: meal 12; roll 12; fish 9; can 8; feast 8; meat 8; snack 8; soup 8; ingredient 7; stuffed 7; 2 more |
| **Cooked fish** `fish/cooked` | fish | A whole catch cooked or smoked. | as fish | as fish | **Rule:** Smoker + Furnace + Campfire: the raw fish; cured or fermented fish keeps its own station (Keg, Fermenting Jar) (owner 2026-10-25 (4.2 D1)) | Now: hunger 5 to 9 (median 6); saturation 4.8 to 15.3 (median 8.1); stack 64 x12<br>Used in: pizza 12; meal 10; meat 10; snack 9; can 8; soup 8; fish 6; skewer 6; nofamily 5; roll 5; 3 more |
| **Cooked cut fish** `fish/cooked_cut` | fish | A cut piece cooked. | as fish | as fish | **Rule:** Smoker + Furnace + Campfire: the raw slice (owner 2026-10-25 (4.2 D1)) | Now: hunger 2 to 8 (median 3); saturation 1.8 to 11.2 (median 3.3); stack 64 x8<br>Used in: pizza 8; can 6; meal 6; meat 6; snack 6; soup 6; roll 4; skewer 4; nofamily 3 |
| **Egg** `egg` | - | Eggs as the main part of the food. | **Rule:** Never canned (precedent); per item, can parity 2.20 ([can_parity.md](can_parity.md)) | **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1)) | **Rule:** Campfire / Skillet + Smoker + Furnace: one egg; scrambled eggs in the Cooking Pot; a cured egg (century egg) its own station (owner 2026-10-25 (4.2 D1))<br>**Planned:** Cooking oil + 3 eggs -> 3 fried eggs; Cooking Pot 4 fried eggs -> 4 omelettes ([TODO](todo/todo.csv) dishes/meals #23)<br>**Planned:** Any egg (`#forge:eggs`) in egg recipes via `R.replaceInput`; turtle and parrot eggs open ([TODO](todo/todo.csv) food/types-and-tuning #6) | Now: hunger 4 to 20 (median 10); saturation 3.2 to 20 (median 14.6); stack 32 x9, 64 x5; returns bowl 8<br>Used in: egg 2; dessert 1; feast 1; meal 1; roll 1; sandwich 1; soup 1 |
| **Cooked egg** `egg/cooked` | egg | One egg fried, boiled or scrambled, nothing else. | as egg | as egg | as egg | Now: hunger 4 to 20 (median 6); saturation 3.2 to 20 (median 8); stack 64 x4, 32 x1; returns bowl 1<br>Used in: dessert 1; egg 1; feast 1; meal 1; roll 1; sandwich 1; soup 1 |
| **Egg dish** `egg/dish` | egg | Eggs with other parts on a plate or bowl (omelet, shakshouka). | as egg | **Rule:** Display Delight placed (Creative Common adds a placed block for each dish Display Delight has none for) (owner 2026-10-25 (4.2 D1)) | **Rule:** Pot meal rule: Cooking Pot, plus a heatless `_manual_only` shapeless craft from cooked forms (one more main ingredient) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)<br>**Rule:** Veggie omelette: the omelette with tomato, beetroot or any pepper as its vegetable ([plan_food_farming.md](plan_food_farming.md) 4.16; [TODO](todo/todo.csv) dishes/meals #24) | Now: hunger 6 to 12 (median 10); saturation 7.2 to 19.2 (median 16); stack 32 x8, 64 x1; returns bowl 7<br>Used in: egg 1 |
| **Dairy** `dairy` | - | Cheese and yogurt eaten on their own. | **Rule:** Cheese wedges, 4 per can in the Cooking Pot, x1.25 x 4 servings (can parity 2.20) ([can_parity.md](can_parity.md)) | **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1)) | **Rule:** none: cut from a cheese wheel (owner 2026-10-25 (4.2 D1))<br>**Planned:** 9 cheese wedges craft back to the cheese block, for each cheese; more cheese types ([TODO](todo/todo.csv) dishes/ingredients #9) | **Planned:** Stack: cheese wheel 32 ([TODO](todo/todo.csv) food/stack-sizes #1)<br>Now: hunger 4; saturation 6.4 to 8 (median 8); stack 64 x5<br>Used in: cake 5; can 5; egg 5; pie 5; sandwich 5; soup 5; feast 4; lasagna 4; quiche 4; roll 4; 5 more |
| **Bread** `bread` | - | Baked plain or lightly flavored dough with no filling. | **Rule:** x2 x 4 servings, 6 bread; slices, toast, tortilla and scones not canned (can parity 2.9) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Bread only: dough block smoked into a bread block, sawed or knifed into 16 bread ([recipes_cooking.md](recipes_cooking.md) 2.1)<br>**Rule:** Smoker + Furnace + Campfire: the dough ([plan_food_farming.md](plan_food_farming.md) 4.15 R1)<br>**Rule:** Every dough block smokes into its bread block ([plan_food_farming.md](plan_food_farming.md) 4.15 R3)<br>**Planned:** A placed dough block turns to bread in front of a smoking fan and burns in front of a smelting fan ([plan_food_farming.md](plan_food_farming.md) 4.15 R4)<br>**Planned:** Bread block cut to a crustless bread block (standard slab recipe) ([TODO](todo/todo.csv) baking/baked-goods #10) | Now: hunger 2 to 9 (median 4.5); saturation 1.6 to 14 (median 4); stack 64 x12<br>Used in: sandwich 11; bread 10; baked 9; dessert 9; feast 9; preserve 9; salad 9; soup 9; can 1; golden 1; 3 more |
| **Loaf** `bread/loaf` | bread | A whole loaf or round bread. | as bread | as bread | **Rule:** Smoker + Furnace + Campfire: the dough ([plan_food_farming.md](plan_food_farming.md) 4.15 R1)<br>**Rule:** Every standard loaf (all but gingerbread) is cut into bread slices ([plan_food_farming.md](plan_food_farming.md) 4.15 R5)<br>**Planned:** A slice of its own per loaf, able to carry a flavor, all toasting to Toast ([plan_food_farming.md](plan_food_farming.md) 4.15 R5) | Now: hunger 4 to 9 (median 5); saturation 1.6 to 14 (median 6); stack 64 x9<br>Used in: bread 8; sandwich 8; baked 7; dessert 7; feast 7; preserve 7; salad 7; soup 7; can 1; golden 1; 1 more |
| **Bread slice** `bread/slice` | bread | A slice of a loaf, toasted or not. | as bread | as bread | **Rule:** Cutting Board: the loaf -> slices; toast is a slice cooked in the Smoker, Furnace or Campfire ([plan_food_farming.md](plan_food_farming.md) 4.15 R5)<br>**Rule:** Honeycomb spreads on toast ([TODO](todo/todo.csv) dishes/ingredients #22) | **Rule:** Every toast eats fast (16 ticks, like dried kelp); CD moredelight/toast.js ([more_delight.md](more_delight.md) 2.3)<br>Now: hunger 2 to 3 (median 2.5); saturation 1.6 to 2.4 (median 2); stack 64 x2<br>Used in: baked 2; bread 2; dessert 2; feast 2; preserve 2; salad 2; sandwich 2; soup 2 |
| **Flatbread** `bread/flat` | bread | Tortillas and flatbreads baked as one piece (sweet buns are desserts). | as bread | as bread | as bread | Now: hunger 3; saturation 2.4; stack 64 x1<br>Used in: sandwich 1; snack 1; stuffed 1 |
| **Baked goods** `baked` | - | Baked goods that are neither plain bread nor a dessert family of their own. | - | - | - | Now: hunger 4 to 7 (median 6); saturation 0.5 to 9.6 (median 3.6); stack 64 x17<br>Used in: can 1 |
| **Misc baked** `baked/misc` | baked | Filled, glazed or sweet one-serving bakes: croissant, scones, buns, donut, sweet breads, eclair, waffle (owner, 2026-11-20). | - | - | - | Now: hunger 4 to 7 (median 6); saturation 0.5 to 9.6 (median 3.6); stack 64 x17<br>Used in: can 1 |
| **Kitchen ingredient** `ingredient` | - | Edible but made to go into other food, not to be eaten as a dish. | **Rule:** Per item, can parity 2.26 (Canned Dough: 8 dough, not edible; tomato sauce in the preserve section) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** One flour and one dough (Create's) in every recipe that takes them ([recipes_cooking.md](recipes_cooking.md) 2.1)<br>**Rule:** Pie crust: 3 flour + egg + milk, or 3 dough + milk, manual craft -> 3 ([oven.md](oven.md) 2.6)<br>**Planned:** One dough system: Create dough, `#forge:dough`, sweet potato dough, sourdough and cookie dough count as dough; a texture for each dough and a recoloured dough block for each ([TODO](todo/todo.csv) baking/baked-goods #17, baking/baked-goods #27)<br>**Planned:** Sourdough chain (starter -> growing -> fermenting -> sourdough, timed) and a yeast recipe from mushrooms ([TODO](todo/todo.csv) baking/baked-goods #7, baking/baked-goods #8)<br>**Planned:** Batter from wheat flour or cornmeal, used in more fried foods and as a cake base route ([TODO](todo/todo.csv) dishes/ingredients #7)<br>**Planned:** Fats: animal fat (cows, pigs, nether cows) cooks into cooking oil, which takes animal oil's crafts; blubber and whale oil work the same; fish oil counts as cooking oil ([TODO](todo/todo.csv) dishes/ingredients #10)<br>**Planned:** Butter: a new item churned from milk or cream (open) ([TODO](todo/todo.csv) dishes/ingredients #15)<br>**Planned:** Vinegar: 3 apple mash + an enzyme (crushed fungus); foods with vinegar added carry Foul Taste ([TODO](todo/todo.csv) dishes/pickles-and-ferments #6, dishes/pickles-and-ferments #7) | **Planned:** Stack: bowl and bottle ingredients 64 ([TODO](todo/todo.csv) food/stack-sizes #1)<br>Now: hunger 0 to 14 (median 3); saturation 0 to 14 (median 1.2); stack 64 x41, 1 x1; returns bowl 5, empty_mason_jar 4, glass_bottle 2; block items 7<br>Used in: meal 18; ingredient 13; bread 11; roll 10; snack 10; baked 9; lasagna 9; soup 9; dessert 8; cookie 6; 22 more |
| **Dough and batter** `ingredient/dough` | ingredient | Unbaked dough, batter and crust, edible or not. | as ingredient | as ingredient | as ingredient | as ingredient<br>Now: hunger 1 to 3 (median 2); saturation 0.4 to 1.2 (median 1.2); stack 64 x9; returns bowl 1; block items 7<br>Used in: bread 11; ingredient 7; baked 6; dessert 6; snack 6; lasagna 5; meal 5; pizza 5; roll 5; cake 3; 8 more |
| **Sauce and fat** `ingredient/sauce` | ingredient | Sauces, oils and fats. | as ingredient | as ingredient | as ingredient | as ingredient<br>Now: hunger 0 to 8 (median 2.5); saturation 0 to 11.2 (median 2.7); stack 64 x8; returns bowl 2, glass_bottle 2, empty_mason_jar 1<br>Used in: meal 5; baked 3; egg 3; hazard 3; snack 3; candy 2; fish 2; ingredient 2; roll 2; salad 2; 10 more |
| **Other ingredient** `ingredient/other` | ingredient | Leaves, beans, pods, mash, mince, cooked rice, ice cubes, raw pasta and noodles for other recipes. | as ingredient | as ingredient | as ingredient | as ingredient<br>Now: hunger 0 to 14 (median 3); saturation 0 to 14 (median 1.6); stack 64 x24, 1 x1; returns empty_mason_jar 3, bowl 2<br>Used in: meal 8; soup 8; ingredient 4; sandwich 4; can 3; cookie 3; drink 3; frozen 3; lasagna 3; roll 3; 15 more |
| **Preserve** `preserve` | - | Fruit or vegetables kept in sugar, salt or brine. | **Rule:** Jams and sauces not canned (precedent); preserve section x1 x 4 (tomato sauce); per item, can parity 2.21 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** see subfamilies | Now: hunger 4 to 9 (median 4); saturation 1.2 to 12.6 (median 2.4); stack 64 x43, 32 x1; returns empty_mason_jar 34, glass_bottle 1<br>Used in: jello 32; sandwich 32; salad 26; preserve 23; candy 22; can 6; meal 6; soup 6; ingredient 2; dessert 1; 3 more |
| **Jam** `preserve/jam` | preserve | Fruit boiled with sugar, in a jar or bottle. | as preserve | **Rule:** Own block, while sneaking (Fruits Delight jams) ([placeable_food.md](placeable_food.md) 1) | **Rule:** Cooking Pot: fruit + sugar in a jar (Mixer mirrors it) ([plan_food_farming.md](plan_food_farming.md) 4.15 R16)<br>**Rule:** Every jam cooks 400 ticks in the Cooking Pot (Fruits Delight 200 raised) (owner, 2026-11-04)<br>**Planned:** Pot recipe: 4 fruit + 1 sugar + 1 lemon slice -> 2 jam ([TODO](todo/todo.csv) dishes/jams #2)<br>**Planned:** One jam item (Fruits Delight) and one jam block (Vintage Delight), always a mason jar recoloured to the jam; recipes take jam, never bottled jam or jelly ([TODO](todo/todo.csv) dishes/jams #1, dishes/jams #3) | Now: hunger 4 to 9 (median 4); saturation 2.4 to 12.6 (median 2.4); stack 64 x33; returns empty_mason_jar 32<br>Used in: jello 32; sandwich 31; candy 22; preserve 22; salad 22; dessert 1; ingredient 1 |
| **Spread** `preserve/spread` | preserve | A non-fruit spread in a jar (nut butter). | as preserve | as preserve | **Rule:** Cooking Pot: the filling + sugar in a jar (Mixer mirrors it) ([plan_food_farming.md](plan_food_farming.md) 4.15 R16)<br>**Planned:** Nut butter and nut mash merge into one item ([TODO](todo/todo.csv) dishes/jams #5) | Now: block items only<br>Used in: none |
| **Pickle** `preserve/pickle` | preserve | Vegetables fermented or pickled (kimchi, pickles). | as preserve | as preserve | **Rule:** Each pickle keeps its present recipe; the jar recipes are reviewed later ([plan_food_farming.md](plan_food_farming.md) 4.15 R17)<br>**Planned:** Keg: vegetable + salt or brine, beside the present recipe ([plan_food_farming.md](plan_food_farming.md) 4.15 R17)<br>**Planned:** Recipes take real pickles only (not Brewin's pickled pickles or raw sea pickles); a Pickled Sea Pickle without honey ([TODO](todo/todo.csv) dishes/pickles-and-ferments #1, dishes/pickles-and-ferments #2)<br>**Rule:** Enzymes from any mushroom ([plan_food_farming.md](plan_food_farming.md) 4.16; [TODO](todo/todo.csv) dishes/pickles-and-ferments #5)<br>**Planned:** Kimchi: Vintage Delight's, any pickleable vegetable as the base ([TODO](todo/todo.csv) dishes/pickles-and-ferments #8)<br>**Planned:** Century egg takes a pickled egg ([TODO](todo/todo.csv) dishes/pickles-and-ferments #9) | Now: hunger 4 to 6 (median 5); saturation 1.2 to 7.8 (median 3.6); stack 64 x10, 32 x1; returns empty_mason_jar 2, glass_bottle 1<br>Used in: can 6; meal 6; soup 6; salad 4; egg 1; feast 1; ingredient 1; preserve 1; roll 1; sandwich 1 |
| **Jello** `jello` | - | A set gelatin dessert of one fruit (Fruits Delight jellos and the like). | **Rule:** Desserts section x1.25 x 8, + sugar; per item, can parity 2.22 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Crafting: jam + gelatin in a bowl (Spout mirrors it) ([plan_food_farming.md](plan_food_farming.md) 4.15 R16) | **Planned:** Stack: bowl foods including jello 32 ([TODO](todo/todo.csv) food/stack-sizes #1)<br>Now: hunger 1 to 8 (median 1); saturation 0.6 to 11.2 (median 0.6); stack 32 x32, 8 x1; returns bowl 32<br>Used in: none |
| **Pie** `pie` | - | A crust filled and baked; whole pies are blocks cut into slices. Sweet and savory pies are two groups (owner, 2026-12-26). | **Rule:** 4 slices -> 1 filling can (4 slice-sized servings); crust + full can -> the whole pie; tart cans are pie fillings (can parity 2.13) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** see subfamilies | Now: hunger 3 to 5 (median 3); saturation 0.6 to 4.8 (median 1.8); stack 64 x25; block items 18<br>Used in: pie 36; can 15; golden 1 |
| **Sweet pie** `pie/sweet` | pie | Fruit, chocolate, nut, pumpkin, sweet potato and cheesecake pies. | as pie | as pie | as pie | Now: hunger 3 to 5 (median 3); saturation 1.8 to 4 (median 1.8); stack 64 x22; block items 16<br>Used in: pie 32; can 15; golden 1 |
| **Whole sweet pie** `pie/sweet/whole` | pie/sweet | The placed block, eaten or cut in slices. | as pie | **Rule:** Own block ([placeable_food.md](placeable_food.md) 1) | **Rule:** Oven (pie tin): pie crust + 2 fruit + 2 sugar (honey allowed) ([oven.md](oven.md) 2.6)<br>**Rule:** Oven or Crafting: pie crust + a full can of its filling (all but durian, pineapple and End's chorus fruit pie: Ender's chorus pie owns the chorus filling can) ([oven.md](oven.md) 2.6)<br>**Rule:** No other recipe (every other mod's pie recipe removed) ([oven.md](oven.md) 2.6)<br>**Planned:** Sequenced assembly for every pie ([TODO](todo/todo.csv) baked-goods #4)<br>**Planned:** No shapeless recipe turns a pie into a crust (none found 2026-10-24; check in JEI) ([TODO](todo/todo.csv) baking/baked-goods #24)<br>**Planned:** Durian and pineapple pies: a 4-slice placed pie, or a non-pie item with its own name, recipe and can ([TODO](todo/todo.csv) baking/baked-goods #12)<br>**Rule:** Whole Cherry and Blueberry Pies: 4 slices each ([TODO](todo/todo.csv) baking/baked-goods #13, baking/baked-goods #14) | Now: block items only<br>Used in: pie 16; golden 1 |
| **Sweet pie slice** `pie/sweet/slice` | pie/sweet | One slice of a whole sweet pie. | as pie | as pie | **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21) | Now: hunger 3 to 5 (median 3); saturation 1.8 to 3 (median 1.8); stack 64 x18<br>Used in: pie 16; can 11 |
| **Sweet tart and hand pie** `pie/sweet/small` | pie/sweet | A one-serving sweet pie or tart sold as an item. | as pie | as pie | **Rule:** Tarts: Oven (baking sheet): fruit + pie crust + egg + sugar + milk -> 2 ([oven.md](oven.md) 2.6)<br>**Planned:** Every tart becomes a pie (renamed, retextured) ([TODO](todo/todo.csv) baked-goods #6) | Now: hunger 5; saturation 4; stack 64 x4<br>Used in: can 4 |
| **Savory pie** `pie/savory` | pie | A pie with a mushroom, flower or sponge filling. Quiches keep their own family, pot pies and shepherd's pie are feasts, rotten pies hazards. | as pie | as pie | as pie | Now: hunger 3 to 4 (median 4); saturation 0.6 to 4.8 (median 4.8); stack 64 x3; block items 2<br>Used in: pie 4 |
| **Whole savory pie** `pie/savory/whole` | pie/savory | The placed block, eaten or cut in slices. | as pie | **Rule:** Own block ([placeable_food.md](placeable_food.md) 1) | **Rule:** Oven (pie tin): pie crust + its own filling; no filling can needed ([oven.md](oven.md) 2.6)<br>**Rule:** No other recipe (every other mod's pie recipe removed) ([oven.md](oven.md) 2.6)<br>**Planned:** Sequenced assembly for every pie ([TODO](todo/todo.csv) baked-goods #4)<br>**Planned:** No shapeless recipe turns a pie into a crust (none found 2026-10-24; check in JEI) ([TODO](todo/todo.csv) baking/baked-goods #24) | Now: block items only<br>Used in: pie 2 |
| **Savory pie slice** `pie/savory/slice` | pie/savory | One slice of a whole savory pie. | as pie | as pie | **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21) | Now: hunger 3 to 4 (median 3.5); saturation 0.6 to 4.8 (median 2.7); stack 64 x2<br>Used in: pie 2 |
| **Savory hand pie** `pie/savory/small` | pie/savory | A one-serving savory pie sold as an item. | as pie | as pie | **Rule:** Hand pies: Oven only (baking sheet): pie crust + the filling -> 1 (CD handPieBake) ([oven.md](oven.md) 2.6) | Now: hunger 4; saturation 4.8; stack 64 x1<br>Used in: none |
| **Cake** `cake` | - | Sweet sponge with frosting; whole cakes are blocks cut into slices. | **Rule:** 1 cake, or 4 slices + sugar or honey -> 4 fast servings of 1.75 slices (can parity 2.23) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** see subfamilies | Now: hunger 1 to 6 (median 3); saturation 0.2 to 6 (median 1.8); stack 64 x20; block items 13<br>Used in: cake 24; can 2; golden 2; ingredient 1 |
| **Whole cake** `cake/whole` | cake | The placed block, eaten or cut in slices. | as cake | **Rule:** Own block ([placeable_food.md](placeable_food.md) 1) | **Rule:** Cakes: Crafting (manual): baked cake base + frosting + 2 flavor ([oven.md](oven.md) 2.6)<br>**Rule:** Cakes: Oven (cake pan): raw cake base + frosting + 2 flavor ([oven.md](oven.md) 2.6)<br>**Rule:** Cakes: no other recipe (every other mod's cake recipe removed; `_from_slices` reassembly kept; plain and chocolate cake also spout onto a baked base) ([oven.md](oven.md) 2.6)<br>**Planned:** Every cake becomes a sequenced assembly (baked base, frosting, flavor), not only a grid or oven recipe; the existing spouts (plain, chocolate) need more steps ([TODO](todo/todo.csv) baking/baked-goods #28)<br>**Rule:** Honey cake: 1 honey bottle + 1 honeycomb as its 2 flavor ([TODO](todo/todo.csv) baking/baked-goods #26)<br>**Planned:** Mangosteen cake renamed (not a cake); a dragon egg cake ([TODO](todo/todo.csv) baking/baked-goods #5)<br>**Planned:** Cake paste goes into the Cooking Pot ([TODO](todo/todo.csv) baking/baked-goods #6) | Now: block items only<br>Used in: cake 12; golden 2; can 1; ingredient 1 |
| **Cake slice** `cake/slice` | cake | One slice of a whole cake. | as cake | **Planned:** All slices placeable (method not stated; proposal: Small Food Plate) ([TODO](todo/todo.csv) baked-goods #5) | **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21)<br>**Planned:** Unobtainable slices (7 Central Kitchen, its pumpkin pie slice, 6 Delightful) audited and removed ([TODO](todo/todo.csv) baking/baked-goods #5) | Now: hunger 1 to 3 (median 1.5); saturation 0.2 to 1.8 (median 0.3); stack 64 x12<br>Used in: cake 12; can 1 |
| **Muffin and cupcake** `cake/muffin` | cake | A one-serving cake baked in a muffin tin: muffins, cupcakes (brownies are desserts). | as cake | as cake | **Rule:** Oven (muffin tin, on paper): 2 fruit + wheat flour + milk + egg + sugar -> 4; Cooking Pot: 2 fruit + dough + milk + egg + sugar -> 2 (CD muffinBake) ([oven.md](oven.md) 2.6)<br>**Planned:** Brownie and cupcake baking types: the muffin stays unfrosted, the cupcake is frosted ([TODO](todo/todo.csv) baking/baked-goods #18)<br>**Planned:** Muffin variants: fruit + milk + egg + sugar + flour or cornmeal, served on paper, sequenced assembly ([TODO](todo/todo.csv) baking/baked-goods #2) | Now: hunger 5 to 6 (median 5.5); saturation 4 to 6 (median 5); stack 64 x8<br>Used in: none |
| **Cookie** `cookie` | - | A small flat baked biscuit. | **Rule:** x2 x 5 fast servings, 8 cookies or 6 + sugar (can parity 2.5) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Oven only (baking sheet): cookie dough + 2 flavor -> 12 ([oven.md](oven.md) 2.6)<br>**Rule:** No other recipe ([oven.md](oven.md) 2.6)<br>**Planned:** Oatmeal cookie takes oat dough; oatmeal raisin cookie: oat dough + 1 raw oat + 1 grape ([TODO](todo/todo.csv) baking/baked-goods #23)<br>**Planned:** Chorus cookie made from the uncanny cookie; a maple cookie next to the cherry cookie ([TODO](todo/todo.csv) baking/baked-goods #22, baking/baked-goods #15) | Now: hunger 1 to 5 (median 2); saturation 0.1 to 6 (median 0.6); stack 64 x24<br>Used in: can 13; candy 1; dessert 1; golden 1 |
| **Dessert** `dessert` | - | Sweet bakes and set desserts that are not cake, pie, cookie, candy, jello or frozen; also the catchall for any sweet or baked food with no other family. | **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Oven for the baked base (the untopped bake); toppings by Spout ([plan_food_farming.md](plan_food_farming.md) 4.15 R28)<br>**Planned:** More waffle recipes and uses ([TODO](todo/todo.csv) baking/baked-goods #6)<br>**Decision:** A dessert can get its own cookware or recipe treatment (a mold, a griddle, a press), not the cookie, cake or pie shape; Gingerbread is the first (Create Confectionery's gingerdough: furnace, smoker); the Gingerbread Man stays a cookie | Now: hunger 0 to 12 (median 6); saturation 0 to 19.2 (median 8.4); stack 64 x23, 32 x7, 1 x1; returns bowl 4, glass_bottle 3, bucket 1; block items 2<br>Used in: dessert 4; can 1 |
| **Brownie** `dessert/brownie` | dessert | A brownie, or the tray of brownies it is cut from. | as dessert | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Oven: the tray (cake pan); Cutting Board: tray -> brownies ([plan_food_farming.md](plan_food_farming.md) 4.15 R28) | Now: hunger 6; saturation 6; stack 64 x1; block items 1<br>Used in: dessert 2 |
| **Pudding** `dessert/pudding` | dessert | Soft set desserts in a bowl (custard, pudding, yogurt desserts) and steamed puddings cut in slices. | **Rule:** Desserts section x1.25 x 8, + sugar; per item, can parity 2.22 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Bowl puddings: Cooking Pot (Mixer mirrors it); fig pudding: Oven, cut on the board ([plan_food_farming.md](plan_food_farming.md) 4.15 R28) | Now: hunger 3 to 10 (median 7); saturation 2.4 to 14.4 (median 8.4); stack 32 x6, 64 x1; returns bowl 3, glass_bottle 3; block items 1<br>Used in: dessert 1 |
| **Pancake** `dessert/pancake` | dessert | Pancakes from every mod: single pancakes, pancake dishes and the pancake stack blocks. No base item: each pancake keeps its own recipes (owner, 2026-11-02). | as dessert | **Rule:** Every pancake can be put down: Rustic's plates and Supplementaries' Pancake are their own stack blocks (a single Rustic pancake goes back on its plate with sneak-use), Sweet Potato Pancakes a Display Delight placed dish (owner 2026-11-02 ([TODO](todo/todo.csv) merges/baking #2, dishes/meals #12; 4.7)) | **Rule:** No base item: every pancake keeps its own recipes (Rustic plates: Cooking Pot, cut into single pancakes; Supplementaries' Pancake: by hand and the heated Mixer; Sweet Potato Pancakes: Cooking Pot) (owner 2026-11-02 ([TODO](todo/todo.csv) merges/baking #2, dishes/meals #12; 4.7))<br>**Rule:** Food type `sweet/pancake` for every pancake eaten as an item (food.md 2.1) (owner 2026-11-02 ([TODO](todo/todo.csv) merges/baking #2, dishes/meals #12; 4.7))<br>**Planned:** Cooking Pot for the Supplementaries Pancake (3 batter + 2 sugar + 1 egg -> 4) ([TODO](todo/todo.csv) merges/baking #1)<br>**Planned:** Coverings recoloured to the jam color ([TODO](todo/todo.csv) dishes/meals #37) | Now: hunger 4 to 12 (median 4); saturation 4.8 to 19.2 (median 4.8); stack 64 x6, 32 x1; returns bowl 1<br>Used in: none |
| **Pastry** `dessert/pastry` | dessert | Scones, eclairs, beignets and sweet buns. | as dessert | as dessert | as dessert | Now: block items only<br>Used in: none |
| **Waffle** `dessert/waffle` | dessert | A waffle, plain or topped. | as dessert | as dessert | as dessert | Now: hunger 4 to 11 (median 9); saturation 3.2 to 15.4 (median 12.6); stack 64 x7<br>Used in: dessert 1 |
| **Sweet roll** `dessert/roll` | dessert | A rolled sweet dough (sweet roll, chocolate roll). | as dessert | as dessert | as dessert | Now: hunger 6 to 8 (median 7); saturation 6 to 11.2 (median 8.4); stack 64 x7<br>Used in: can 1 |
| **Other dessert** `dessert/other` | dessert | A sweet or baked food that fits no other family. | as dessert | as dessert | as dessert | Now: hunger 0 to 1 (median 0.5); saturation 0 to 12 (median 6); stack 1 x1, 64 x1; returns bucket 1<br>Used in: none |
| **Candy** `candy` | - | Sugar or chocolate confections. | **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Spout: coating or filling (chocolate, caramel, honey) over the base ([plan_food_farming.md](plan_food_farming.md) 4.15 R26)<br>**Rule:** Cooking Pot: a candy and its topping melted together top it too ([plan_food_farming.md](plan_food_farming.md) 4.15 R26)<br>**Planned:** Gummies for most fruits (slime balls and kelp allowed): a manual craft plus a more efficient pot / Create craft ([TODO](todo/todo.csv) baking/sweets #1)<br>**Planned:** 4 or 5 more rock candy variants from corundum; rose quartz kept ([TODO](todo/todo.csv) baking/sweets #2) | Now: hunger 1 to 10 (median 6); saturation 0 to 12.8 (median 6.2); stack 64 x71, 16 x3, 32 x2; returns stick 4, bowl 2<br>Used in: candy 12; dessert 5; can 3; drink 3; frozen 3; cake 2; pie 2; ingredient 1; soup 1 |
| **Chocolate bar** `candy/bar` | candy | A bar of chocolate or caramel. | as candy | as candy | **Rule:** Press + Basin: the fluid into a bar ([plan_food_farming.md](plan_food_farming.md) 4.15 R26) | Now: hunger 4 to 6 (median 6); saturation 2 to 6.6 (median 3.6); stack 64 x8<br>Used in: candy 6; dessert 5; cake 2; can 2; drink 2; frozen 2; pie 2 |
| **Candy piece** `candy/piece` | candy | A bite of candy, fudge, coin or leather. | as candy | as candy | as candy | Now: hunger 1 to 9 (median 5); saturation 0.2 to 12.8 (median 6.5); stack 64 x35, 16 x1, 32 x1; returns stick 2, bowl 1<br>Used in: candy 2; frozen 1; ingredient 1; soup 1 |
| **Gummy** `candy/gummy` | candy | A chewy gummy: fruit, slime or magma set with a sweetener (owner, 2026-11-20). | as candy | as candy | **Rule:** Each gummy keeps its mod's recipe until they are unified (food_families.md 4.8 lists the six patterns) ([plan_food_farming.md](plan_food_farming.md) 4.15 R26)<br>**Planned:** One gummy recipe pattern for every gummy, applied later (owner, 2026-11-20) ([TODO](todo/todo.csv) baking/sweets #1) | Now: hunger 2 to 6 (median 2); saturation 0 to 7.2 (median 0.2); stack 64 x6<br>Used in: none |
| **Coated fruit** `candy/coated` | candy | A fruit or nut dipped in chocolate, caramel, honey or sugar. | as candy | as candy | as candy | Now: hunger 2 to 10 (median 7); saturation 0.8 to 12.8 (median 10.8); stack 64 x14, 32 x1; returns bowl 1<br>Used in: can 1 |
| **Marshmallow** `candy/marshmallow` | candy | Marshmallows, on a stick or in a s'more. | as candy | as candy | as candy | Now: hunger 2 to 8 (median 5); saturation 1.6 to 9.6 (median 6); stack 64 x8, 16 x2; returns stick 2<br>Used in: candy 4; drink 1 |
| **Frozen dessert** `frozen` | - | Served frozen. | **Rule:** Desserts section x1.25 x 8, + sugar; per item, can parity 2.22 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Every ice food takes `#forge:ice_cubes` ([recipes_cooking.md](recipes_cooking.md) 2.1)<br>**Planned:** Ice cream: unified recipes, a fluid per flavor with mixing recipes, bowl spouting, an ice cream block per flavor (BlockRunner: sticky, sinks in); Truffle Ice Cream joins as a flavor ([TODO](todo/todo.csv) baking/sweets #4)<br>**Planned:** More custard, shaved ice and popsicle variants ([TODO](todo/todo.csv) baking/sweets #3) | Now: hunger 0 to 12 (median 5); saturation 0 to 9.6 (median 3.4); stack 32 x11, 64 x7, 1 x1, 16 x1; returns bowl 10, stick 2, glass_bottle 1<br>Used in: drink 7; frozen 1 |
| **Ice cream** `frozen/ice_cream` | frozen | Churned ice cream in a bowl. | as frozen | as frozen | as frozen | Now: hunger 6 to 12 (median 6); saturation 3.6 to 9.6 (median 4.8); stack 32 x10; returns bowl 10<br>Used in: drink 7; frozen 1 |
| **Popsicle** `frozen/popsicle` | frozen | Frozen juice, fruit or flavor on a stick (every popsicle, melon and cantaloupe to corn and ender). | as frozen | as frozen | as frozen | Now: hunger 0 to 4 (median 3); saturation 0 to 3.2 (median 1.2); stack 64 x7, 1 x1, 16 x1; returns stick 2<br>Used in: none |
| **Shaved ice** `frozen/shaved_ice` | frozen | Shaved ice with a fruit flavour. | as frozen | as frozen | as frozen | Now: hunger 1; saturation 0.4; stack 32 x1; returns glass_bottle 1<br>Used in: none |
| **Sandwich** `sandwich` | - | Fillings in or on bread, eaten by hand: square, long roll, burger and open toast are one type (owner, 2026-12-26). | **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Shaped, any bread: a loaf in the bottom center, or slices or toast in the top and bottom center; the fillings take the middle row first, then the upper and lower slots ([plan_food_farming.md](plan_food_farming.md) 4.15 R6)<br>**Rule:** One sequenced assembly: starts with a loaf, or starts and ends with a slice ([plan_food_farming.md](plan_food_farming.md) 4.15 R7)<br>**Rule:** Burgers: the patty in the center, at most the patty + 6 more ([plan_food_farming.md](plan_food_farming.md) 4.15 R8)<br>**Rule:** Open toasts: toast + the topping, never a plain slice ([plan_food_farming.md](plan_food_farming.md) 4.15 R9)<br>**Rule:** Pickled onion accepted in place of the raw one in burgers ([TODO](todo/todo.csv) dishes/meals #29)<br>**Planned:** Sandwiches made with toast get a "toasted bun" flavor ([plan_food_farming.md](plan_food_farming.md) 4.15 R11)<br>**Planned:** Burger bun top and bottom, which may change the bread rule of burgers ([plan_food_farming.md](plan_food_farming.md) 4.15 R12) | **Rule:** Every toast eats fast (16 ticks, like dried kelp); CD moredelight/toast.js ([more_delight.md](more_delight.md) 2.3)<br>Now: hunger 3 to 15 (median 10); saturation 1.2 to 28.5 (median 14.4); stack 64 x44<br>Used in: none |
| **Wrap** `sandwich/wrap` | sandwich | A tortilla rolled or folded around a filling (wraps, tacos); its own type. | as sandwich | as sandwich | **Rule:** Shaped: only a tortilla, in the lower center slot ([plan_food_farming.md](plan_food_farming.md) 4.15 R10)<br>**Rule:** One sequenced assembly on the tortilla ([plan_food_farming.md](plan_food_farming.md) 4.15 R7, R10) | as sandwich<br>Now: hunger 10 to 12 (median 11); saturation 13.2 to 19.2 (median 15); stack 64 x6<br>Used in: none |
| **Skewer** `skewer` | - | Pieces on a stick, eaten by hand; the stick is kept. | **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** One line per skewer (CD F.skewer, plan_meals_rolls_bbq.md C2): a raw skewer (not a food; Barbeque's Delight basin, or by hand from raw ingredients) cooked on the Grill, furnace, smoker or campfire; a heatless craft from cooked ingredients where they have a cooked form; one sequenced assembly where one existed (barbequesdelight/skewers.js)<br>**Decision:** Shaped only + one sequenced assembly (as Crispy Skewer, [recipes_cooking.md](recipes_cooking.md) 2.1); the End Skewer is shapeless (owner, 2026-11-04)<br>**Rule:** Food type `handheld/skewer` for every cooked skewer; the corn dogs stay `handheld` ([plan_food_farming.md](plan_food_farming.md) 4.22; [TODO](todo/todo.csv) dishes/meals #13)<br>**Planned:** Skewer recipe rules (food additions) ([plan_food_farming.md](plan_food_farming.md) 4.22) | Now: hunger 5 to 16 (median 10); saturation 4.4 to 22.4 (median 14); stack 64 x20; returns stick 13, blaze_rod 1<br>Used in: skewer 1 |
| **Roll and dumpling** `roll` | - | A filling rolled or folded in a wrapper: sushi rolls, cabbage rolls, dumplings. | **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Crafting: wrapper + filling ([plan_food_farming.md](plan_food_farming.md) 4.15 R24) | Now: hunger 5 to 15 (median 7); saturation 4 to 30 (median 8.4); stack 64 x34, 32 x2; returns bowl 1<br>Used in: feast 10; roll 9; can 1; golden 1 |
| **Stuffed vegetable** `stuffed` | - | A vegetable hollowed and filled (stuffed potato, peppers). | **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Planned:** No family rule until the stuffed vegetable recipes are reviewed, the Oven included ([plan_food_farming.md](plan_food_farming.md) 4.15 R24, R25)<br>**Planned:** Stuffed pepper plate: red, yellow and green peppers + rice, meat and onion; sequenced assembly on a bowl plus a less efficient manual craft (or drop the dish) ([TODO](todo/todo.csv) dishes/meals #16) | Now: hunger 3 to 14 (median 10); saturation 1.2 to 25.2 (median 14); stack 64 x11, 32 x4; returns bowl 2<br>Used in: feast 7; stuffed 1 |
| **Pizza** `pizza` | - | Dough topped with sauce, cheese and toppings, baked whole and cut. | **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** see subfamilies | Now: hunger 3 to 4 (median 4); saturation 3.8 to 7.5 (median 5.6); stack 64 x5; block items 5<br>Used in: pizza 10; can 4 |
| **Whole pizza** `pizza/whole` | pizza | The placed block, cut in slices. | as pizza | **Rule:** Own block ([placeable_food.md](placeable_food.md) 1) | **Rule:** One shaped recipe + one sequenced assembly ([plan_food_farming.md](plan_food_farming.md) 4.15 R24; [recipes_cooking.md](recipes_cooking.md) 2.1)<br>**Planned:** A raw pizza (crust and ingredients) for every pizza, baked in the Oven ([plan_food_farming.md](plan_food_farming.md) 4.15 R23, R23a)<br>**Planned:** 8 slices per pizza (4 bites, each cut or bite gives 2 slices), 8 slices in a ring recraft one; a Tropical Pizza (pineapple, bacon); Brewin' pizza named Supreme Pizza ([TODO](todo/todo.csv) dishes/meals #5, dishes/meals #26, dishes/meals #27, baking/baked-goods #20) | Now: block items only<br>Used in: pizza 5; can 4 |
| **Pizza slice** `pizza/slice` | pizza | One slice of a whole pizza. | as pizza | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21) | Now: hunger 3 to 4 (median 4); saturation 3.8 to 7.5 (median 5.6); stack 64 x5<br>Used in: pizza 5 |
| **Quiche** `quiche` | - | A savory egg and cheese custard baked in a pie crust. | **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** see subfamilies | Now: hunger 4 to 6 (median 5); saturation 6 to 6.4 (median 6.2); stack 64 x2; block items 2<br>Used in: quiche 4 |
| **Whole quiche** `quiche/whole` | quiche | The placed block, cut in slices. | as quiche | **Rule:** Own block ([placeable_food.md](placeable_food.md) 1) | **Rule:** Oven only, pie tin: pie crust + cheese + milk + egg + 2 filling (Brewin' quiche: meat, fungus or greens); zucchini quiche: 2 cooked zucchini ([plan_food_farming.md](plan_food_farming.md) 4.15 R24)<br>**Planned:** Quiche: a pie variant for vegetables ([TODO](todo/todo.csv) baking/baked-goods #19) | Now: block items only<br>Used in: quiche 2 |
| **Quiche slice** `quiche/slice` | quiche | One slice of a whole quiche. | as quiche | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21) | Now: hunger 4 to 6 (median 5); saturation 6 to 6.4 (median 6.2); stack 64 x2<br>Used in: quiche 2 |
| **Lasagna** `lasagna` | - | Layered pasta, sauce and cheese baked in a pan. | **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** see subfamilies | Now: hunger 15 to 16 (median 15.5); saturation 17.6 to 22.5 (median 20.05); stack 32 x2; returns bowl 2; block items 1<br>Used in: can 1 |
| **Lasagna pan** `lasagna/whole` | lasagna | The placed pan, served in portions. | as lasagna | **Rule:** Own block ([placeable_food.md](placeable_food.md) 1) | **Rule:** Cooked in the Oven ([plan_food_farming.md](plan_food_farming.md) 4.15 R22)<br>**Planned:** Lasagna needs a baking dish item ([TODO](todo/todo.csv) baking/baked-goods #21) | Now: block items only<br>Used in: can 1 |
| **Lasagna serving** `lasagna/serving` | lasagna | One portion of lasagna, from the pan or made on its own. | as lasagna | as lasagna | **Rule:** Taken from the placed pan; one made on its own (Crimson Lasagna) is baked in the Oven ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21, R22) | Now: hunger 15 to 16 (median 15.5); saturation 17.6 to 22.5 (median 20.05); stack 32 x2; returns bowl 2<br>Used in: none |
| **Snack** `snack` | - | Fried or popped finger food and small bites: fries, chips, popcorn, nachos, crab bars, fried squid, chicken and mushrooms. | **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** none shared (fried, popped or boxed)<br>**Planned:** Nachos take cheese ([TODO](todo/todo.csv) dishes/meals #18) | Now: hunger 1 to 13 (median 7); saturation 0.2 to 32.4 (median 8.4); stack 64 x11, 32 x8; returns bowl 4, shulker_bowl 1; block items 8<br>Used in: snack 4; can 3; golden 1; ingredient 1; meal 1; sandwich 1; skewer 1; soup 1 |
| **Salad** `salad` | - | Raw or cold parts mixed in a bowl. | **Rule:** x1.25 x 8 fast servings, effects x0.75, 6 salads or 5 + vinegar; potato and maggot salads not canned (can parity 2.10) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Crafting: raw parts + bowl ([plan_food_farming.md](plan_food_farming.md) 4.15 R14)<br>**Rule:** Field Salad and Candied Salad take the pack's foraged, nut and greens tags ([plan_food_farming.md](plan_food_farming.md) 4.16)<br>**Planned:** Salad becomes its own food type (no fermented vegetables); the cucumber salad takes pickled options ([TODO](todo/todo.csv) dishes/meals #15, dishes/meals #29, dishes/pickles-and-ferments #2) | Now: hunger 2 to 14 (median 8); saturation 1.6 to 21 (median 9.6); stack 32 x25; returns bowl 18, shulker_shell 1<br>Used in: can 17; salad 1 |
| **Soup** `soup` | - | Liquid food in a bowl. | **Rule:** x1.25 x 8 servings, effects x0.75, 6 soups or 3 + salt or broth; 4 skipped (can parity 2.11) ([can_parity.md](can_parity.md)) | **Rule:** Supplementaries jar: every soup and stew is a jar fluid ([TODO](todo/todo.csv) dishes/ingredients #13)<br>**Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Cooking Pot (Mixer mirrors it) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)<br>**Rule:** Heatless: shapeless `_manual_only` craft with bone broth, one more main ingredient than the pot ([recipes_cooking.md](recipes_cooking.md) heatless meal rule) | **Planned:** Base values adjusted from the inputs; outliers marked first ([TODO](todo/todo.csv) food/types-and-tuning #8)<br>Now: hunger 6 to 14 (median 9); saturation 3.6 to 25.2 (median 12); stack 32 x58, 64 x1; returns bowl 45, shulker_bowl 3, glass_bottle 2<br>Used in: can 46; soup 2; ingredient 1; lasagna 1; meal 1 |
| **Soup** `soup/soup` | soup | Thin or blended soups and broths. | as soup | as soup | as soup | as soup<br>Now: hunger 6 to 14 (median 6); saturation 3.6 to 23.8 (median 8.4); stack 32 x29, 64 x1; returns bowl 21, shulker_bowl 3<br>Used in: can 24; soup 2; ingredient 1; lasagna 1; meal 1 |
| **Stew** `soup/stew` | soup | Chunky stews, chilis and braises. | as soup | as soup | as soup | as soup<br>Now: hunger 6 to 14 (median 11); saturation 5.4 to 25.2 (median 16.8); stack 32 x29; returns bowl 24, glass_bottle 2<br>Used in: can 22 |
| **Meal** `meal` | - | A cooked dish of several parts in a bowl or on a plate that fits no other family, sorted by what it contains: meat first, then fish, vegetables, fruit (owner, 2026-12-27). | **Rule:** Pastas only: 2 -> 4 servings of 0.75 (placeholder); per item, can parity 2.12 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Cooking Pot (Mixer mirrors it), plate meals included ([plan_food_farming.md](plan_food_farming.md) 4.15 R13)<br>**Rule:** Heatless: a pot meal is also a shapeless `_manual_only` craft from cooked forms (one more main) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)<br>**Rule:** Meals that take only vanilla or one specific meat, vegetable or fruit open up to any, unless the dish is that food (glazed salmon keeps cooked salmon) ([TODO](todo/todo.csv) dishes/meals #21)<br>**Planned:** Reviewed later: which meals are plates, their methods, and the Oven for roasted and baked ones ([plan_food_farming.md](plan_food_farming.md) 4.15 R13)<br>**Planned:** Pot recipes that suit the oven gain or move to an Oven recipe (smoking in the oven open) ([TODO](todo/todo.csv) cooking/oven #7)<br>**Planned:** Fries from any potato slice; potato recipes also take sweet potato and its cooked and sliced forms ([TODO](todo/todo.csv) dishes/meals #34, dishes/ingredients #21)<br>**Planned:** Steak and broccoli takes rice, mashed potatoes, any baked potato + bowl, or other baked vegetables + bowl ([TODO](todo/todo.csv) dishes/meals #35) | **Planned:** Salt on every valid food (every meat dish too), never on intermediates (bone broth, cooked rice, tomato sauce); sugar or powdered sugar as a seasoning on some foods ([TODO](todo/todo.csv) food/seasoning #1, food/seasoning #4, food/seasoning #5)<br>Now: hunger 4 to 20 (median 12); saturation 1.5 to 33 (median 19.2); stack 32 x95, 64 x2; returns bowl 72, shulker_bowl 5<br>Used in: can 23; meal 4; sandwich 1 |
| **Meat meal** `meal/meat` | meal | A meal with meat. | as meal | as meal | as meal | as meal<br>Now: hunger 4 to 18 (median 12); saturation 1.5 to 26 (median 19.2); stack 32 x44, 64 x1; returns bowl 37, shulker_bowl 2<br>Used in: can 7; meal 1; sandwich 1 |
| **Fish meal** `meal/fish` | meal | A meal with fish or seafood and no meat. | as meal | as meal | as meal | as meal<br>Now: hunger 5 to 20 (median 11); saturation 5 to 33 (median 18); stack 32 x21, 64 x1; returns bowl 10<br>Used in: can 4 |
| **Vegetable meal** `meal/veggie` | meal | A meal of vegetables or fungi, with no meat or fish. | as meal | as meal | as meal | as meal<br>Now: hunger 5 to 15 (median 12); saturation 5 to 24 (median 19.2); stack 32 x22; returns bowl 20, shulker_bowl 1<br>Used in: can 10; meal 3 |
| **Fruit meal** `meal/fruit` | meal | A meal of fruit, with none of the others. | as meal | as meal | as meal | as meal<br>Now: hunger 14; saturation 22.4; stack 32 x1; returns bowl 1<br>Used in: none |
| **Other meal** `meal/other` | meal | A meal that fits none of the four, or that has no recipe to sort it by. | as meal | as meal | as meal | as meal<br>Now: hunger 4 to 15 (median 8); saturation 1.6 to 27 (median 12.6); stack 32 x7; returns bowl 4, shulker_bowl 2<br>Used in: can 2 |
| **Feast** `feast` | - | A placed block that serves several portions. | **Rule:** 1 placed feast block -> 6 servings (placeholder; can parity 2.14) ([can_parity.md](can_parity.md))<br>**Planned:** Every feast cannable ([TODO](todo/todo.csv) cans/canning #17) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** see subfamilies | Now: hunger 7 to 15 (median 12); saturation 9.6 to 25.2 (median 19.2); stack 32 x26; returns bowl 22; block items 32<br>Used in: can 19; feast 2; veggie 1 |
| **Feast block** `feast/whole` | feast | The placed block. | as feast | **Rule:** Own block ([placeable_food.md](placeable_food.md) 1) | **Planned:** Sequenced assembly (roast chicken, shepherd's pie, honey glazed ham...) ([TODO](todo/todo.csv) dishes/meals #5)<br>**Planned:** Cooked in the Oven (hoglin feast first; all feasts in the pot and oven?) ([TODO](todo/todo.csv) dishes/meals #20) | Now: block items only<br>Used in: can 19; veggie 1 |
| **Feast serving** `feast/serving` | feast | One portion taken from a feast block. | as feast | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** none: taken from the feast block with a bowl; JEI has a page for it ([plan_food_farming.md](plan_food_farming.md) 4.15 R14) | Now: hunger 7 to 15 (median 12); saturation 9.6 to 25.2 (median 19.2); stack 32 x26; returns bowl 22<br>Used in: feast 2 |
| **Drink** `drink` | - | Non-alcoholic drinks. | **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Kettle, 1 drink at a time at the best yield; the Cooking Pot, and so the Mixer, is for bulk: simpler and dearer ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [TODO](todo/todo.csv) drinks #25)<br>**Decision:** Spout from the fluid | **Planned:** Stack: drinks and bottles (tea, juice, custard, shaved ice) 32 ([TODO](todo/todo.csv) food/stack-sizes #1)<br>Now: hunger 0 to 10 (median 0); saturation 0 to 2.4 (median 0); stack 32 x113, 64 x6, 1 x1; returns glass_bottle 75, empty_mason_jar 2<br>Used in: drink 10; meal 8; cake 5; candy 5; salad 5; baked 4; dessert 4; feast 4; frozen 4; ingredient 4; 15 more |
| **Juice** `drink/juice` | drink | Pressed fruit or vegetable juice. | as drink | as drink | **Planned:** Inputs per bottle by hand, Kettle, Create mixing and IE Mixer; machines cheaper than hand ([TODO](todo/todo.csv) food/drinks #8)<br>**Rule:** Every juice has a Kettle recipe, dearer by hand ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [TODO](todo/todo.csv) drinks #25) | as drink<br>Now: hunger 0; saturation 0; stack 32 x22; returns glass_bottle 15<br>Used in: can 1; meal 1 |
| **Smoothie** `drink/smoothie` | drink | Blended fruit, drunk cold. | as drink | as drink | **Rule:** Crafting: 3 fruit + a glass bottle; the Mixer makes the fluid from the same fruit, a Spout fills the bottle ([smoothies.md](smoothies.md) 2)<br>**Planned:** Kettle recipes wait for the food additions ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [plan_1.4.0_build.md](plan_1.4.0_build.md) B56) | as drink<br>Now: hunger 1; saturation 0.4; stack 32 x16<br>Used in: none |
| **Lemonade** `drink/lemonade` | drink | Lemonade, plain or flavored (owner, 2026-12-27). | as drink | as drink | as drink | as drink<br>Now: hunger 0; saturation 0; stack 32 x3, 64 x1<br>Used in: none |
| **Tea** `drink/tea` | drink | Leaves or flowers steeped in hot water. | as drink | **Planned:** Placeable with Display Delight ([TODO](todo/todo.csv) food/drinks #2, placeable #3) | **Planned:** Inputs per bottle by hand, Kettle, Create mixing and IE Mixer; machines cheaper than hand ([TODO](todo/todo.csv) food/drinks #8)<br>**Planned:** Teas in both Kettle and pot: the Kettle recipe is 2x as efficient (output per input), the pot tea takes 2 fruit per tea, sugar / honey / honeycomb in the pot recipe only; Create mixing dearer than manual ([TODO](todo/todo.csv) food/drinks #8, food/drinks #7, food/drinks #2)<br>**Planned:** Farmer's Respite long and strong teas get their own names and textures ([TODO](todo/todo.csv) food/drinks #2) | as drink<br>Now: hunger 0 to 2 (median 0); saturation 0 to 0.8 (median 0); stack 32 x40; returns glass_bottle 30<br>Used in: drink 1 |
| **Coffee** `drink/coffee` | drink | Coffee drinks. | as drink | as drink | as drink | as drink<br>Now: hunger 0; saturation 0; stack 32 x9; returns glass_bottle 8<br>Used in: drink 2; meal 2 |
| **Milk drink** `drink/milk` | drink | Milkshakes and hot chocolate. | as drink | as drink | as drink | as drink<br>Now: hunger 0 to 2 (median 2); saturation 0 to 0.8 (median 0.8); stack 32 x12; returns glass_bottle 10<br>Used in: drink 1 |
| **Soda and cider** `drink/soda` | drink | Fizzy or fermented-sweet soft drinks, sweet cider. | as drink | as drink | **Rule:** Ciders: a potion-like chain, base -> long (milk) -> strong (honey), each a fluid ([item_merges.md](item_merges.md) 2.x)<br>**Planned:** Kettle recipes for the sodas wait for the food additions ([plan_1.4.0_build.md](plan_1.4.0_build.md) B56) | as drink<br>Now: hunger 0; saturation 0; stack 32 x3, 64 x2; returns glass_bottle 3<br>Used in: none |
| **Warm drink** `drink/warm` | drink | Drunk warm: hot cocoa, warm apple cider (food/drinks #14). | as drink | as drink | as drink | **Rule:** Tea values: 1 hunger, 0.2 modifier, always drinkable, 32 per stack, the bottle comes back; own effects kept (CD startup creativedelight/drinks.js) ([TODO](todo/todo.csv) food/drinks #14)<br>Now: hunger 0 to 1 (median 1); saturation 0 to 0.4 (median 0.4); stack 32 x3; returns glass_bottle 3<br>Used in: baked 1 |
| **Other drink** `drink/other` | drink | Honey, water and drinks that fit no other group. | as drink | as drink | as drink | as drink<br>Now: hunger 0 to 10 (median 2); saturation 0 to 2.4 (median 0.8); stack 32 x5, 64 x3, 1 x1; returns glass_bottle 6, empty_mason_jar 2<br>Used in: drink 6; cake 5; candy 5; meal 5; salad 5; dessert 4; feast 4; frozen 4; ingredient 4; snack 4; 15 more |
| **Alcohol** `alcohol` | - | Drinks that make you tipsy. | **Rule:** Per item, can parity 2.16 (sheet only, no can section) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Decision:** see subfamilies | **Rule:** Half a rotten shank (1 hunger), no saturation, always drinkable, Intoxication and Nausea ([alcohol.md](alcohol.md) 11)<br>Now: hunger 0 to 4 (median 0); saturation 0; stack 32 x53; returns tankard 17, glass_bottle 9<br>Used in: alcohol 4 |
| **Wine** `alcohol/wine` | alcohol | Fermentation Barrel drinks: grape and fruit wines, ciders. | as alcohol | **Rule:** Own block, while sneaking (Vinery bottles) ([placeable_food.md](placeable_food.md) 1) | **Rule:** Fermentation Barrel (grapes: 12 grapes, 4 stomps -> 4 bottles) ([plan_food_farming.md](plan_food_farming.md) 4.15 R20) | as alcohol<br>Now: hunger 0; saturation 0; stack 32 x33; returns glass_bottle 7<br>Used in: alcohol 4 |
| **Brew** `alcohol/brew` | alcohol | Keg-fermented beer, ale, stout, mead, cider, rice wine. | as alcohol | as alcohol | **Rule:** Keg, poured into a tankard (Spout mirrors the pour) ([plan_food_farming.md](plan_food_farming.md) 4.15 R20) | as alcohol<br>Now: hunger 0; saturation 0; stack 32 x9; returns tankard 8, glass_bottle 1<br>Used in: none |
| **Spirit** `alcohol/spirit` | alcohol | Distilled liquor (vodka, rum). | as alcohol | as alcohol | **Rule:** Keg ([plan_food_farming.md](plan_food_farming.md) 4.15 R20) | as alcohol<br>Now: hunger 0; saturation 0; stack 32 x4; returns tankard 3<br>Used in: none |
| **Mixed drink** `alcohol/mixed` | alcohol | Cocktails and nogs made from other drinks. | as alcohol | as alcohol | **Rule:** Keg, from other drinks ([plan_food_farming.md](plan_food_farming.md) 4.15 R20) | as alcohol<br>Now: hunger 0 to 4 (median 0); saturation 0; stack 32 x7; returns tankard 6, glass_bottle 1<br>Used in: none |
| **Golden food** `golden` | - | A food wrapped in gold: same recipe shape (food + gold) for every base. | **Rule:** 2 golden + honey -> 10 servings at x0.25 (effects x0.333; can parity 2.17) ([can_parity.md](can_parity.md)) | **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18) | **Rule:** Crafting: the food in 8 gold (real gold only, rose gold counts); every golden food but the apple takes 8 gold nuggets (owner, 2026-11-02, [food.md](food.md) 3.16; was 8 gold ingots) ([recipes_cooking.md](recipes_cooking.md) 2.4)<br>**Decision:** Heated Mixer: the food + 6 gold, and Arc Furnace: the food + 5 gold, for every golden food (stated only for carrot and apple, [recipes_cooking.md](recipes_cooking.md) 2.4; TODO dishes/meals #9 built it on every gold tag) | **Rule:** Hunger and saturation are the input food's times 2 (golden) or 4 (gilded), hunger capped at 20; effects kept; the cakes keep their own slices (owner 2026-11-02 ([food.md](food.md) 3.16, [golden_food.md](golden_food.md) 3.6))<br>Now: hunger 2 to 20 (median 10); saturation 0.8 to 32 (median 9.6); stack 16 x45, 64 x3; block items 1<br>Used in: can 41; golden 4; feast 2; cake 1 |
| **Enchanted golden food** `golden/enchanted` | golden | The enchanted tier of a golden food. | as golden | as golden | **Rule:** Gilded (enchanted golden) apple: sequenced assembly on a golden apple, 8 loops of 1 gold ingot, 125 mB liquid XP, pressing (owner, 2026-11-03; was 4 loops of a gold block and 250 mB) ([recipes_cooking.md](recipes_cooking.md) 2.4)<br>**Rule:** Every other enchanted golden food but the cake: the same assembly on its golden form; the anvil and the Golden Food Enchantment are removed (owner 2026-11-02 ([golden_food.md](golden_food.md) 3.4))<br>**Rule:** Enchanted golden cake: no recipe (upstream had none) ([golden_food.md](golden_food.md) 3.4) | **Rule:** Gilded sweets and meals: Regeneration III 20 s, Speed III 60 s, Nourishment 60 s ([plan_food_farming.md](plan_food_farming.md) 4.15 R30)<br>Now: hunger 4 to 20 (median 16); saturation 1.6 to 32 (median 12); stack 16 x21<br>Used in: can 20; cake 1; golden 1 |
| **Can** `can` | - | A food sealed in a can (multi-serving). | **Rule:** n/a: these are the cans | **Decision:** none required | **Rule:** Recipes that use a can are manual only: `_manual_only` id (NCH `cans` argument; Create and auto-crafters skip them) ([can_parity.md](can_parity.md) 8, 2026-10-21)<br>**Planned:** Canning automation: food effects carry over, bone broth returns its bowl ([TODO](todo/todo.csv) cans/canning #8) | Now: hunger 1 to 18 (median 5); saturation 0 to 30.6 (median 6); stack 64 x327<br>Used in: pie 13 |
| **Hazard** `hazard` | - | Edible but harmful: rotten, poisonous, inedible things. | **Rule:** Meat Meal x 4, no additive (placeholder); per item, can parity 2.19 ([can_parity.md](can_parity.md)) | **Decision:** none required | **Decision:** none: dropped or found | Now: hunger 0 to 8 (median 2); saturation 0 to 16 (median 1.2); stack 64 x18, 16 x3; returns stick 1<br>Used in: can 5; hazard 4; meat 2; sandwich 2; alcohol 1; candy 1; drink 1; fish 1; nofamily 1; roll 1; 4 more |

### 3.2 Compliance

Members in line with the family's rows (inherited rows included), as passed/checked. A member passes a field when it passes every checked row of that kind. Rule and planned rows are the real gaps; decision rows count members that already match the proposal. Cannable is checked against the member's own Want cell in the can parity worksheet (a cut form follows its whole item's Alt input cell); a member with no row counts as a pass only when it has no can.

| Family | Members | Cannable | Placeable | Recipe shape | Other | Placeable now | Stations now |
|---|---|---|---|---|---|---|---|
| Fruit `fruit` | 51 | rule 46/46 | rule 26/51 | rule 15/15 | - | coaster 6; Supp. jar 23; none 25 | Cutting Board 9 (7 slice, 1 nut, 1 whole); Slice and Dice 9 (7 slice, 1 nut, 1 whole); Campfire / Skillet 8 (8 cooked); Furnace 8 (8 cooked); Smoker 8 (8 cooked); Crafting 6 (3 slice, 2 whole, 1 berry); Mechanical Saw 4 (4 slice); Mana Pool 3 (2 berry, 1 whole); Fan (haunting) 2 (2 berry); Metal Press 2 (2 slice); Dragon breath 1 (1 whole); Mixer 1 (1 cooked); no recipe 26 |
| Whole fruit `fruit/whole` | 12 | rule 12/12 | rule 2/12 | - | - | coaster 2; Supp. jar 1; none 10 | Crafting 2; Cutting Board 1; Dragon breath 1; Mana Pool 1; Slice and Dice 1; no recipe 7 |
| Berry `fruit/berry` | 22 | rule 20/20 | rule 20/22 | - | - | coaster 2; Supp. jar 20; none 2 | Fan (haunting) 2; Mana Pool 2; Crafting 1; no recipe 18 |
| Nut `fruit/nut` | 2 | rule 2/2 | rule 0/2 | - | - | none 2 | Cutting Board 1; Slice and Dice 1; no recipe 1 |
| Fruit slice `fruit/slice` | 7 | rule 7/7 | rule 2/7 | rule 7/7 | - | coaster 2; none 5 | Cutting Board 7; Slice and Dice 7; Mechanical Saw 4; Crafting 3; Metal Press 2 |
| Dried or baked fruit `fruit/cooked` | 8 | rule 5/5 | rule 2/8 | rule 8/8 | - | Supp. jar 2; none 6 | Campfire / Skillet 8; Furnace 8; Smoker 8; Mixer 1 |
| Vegetable `veggie` | 103 | rule 55/74 | rule 7/103 | rule 51/52 | - | Food Plate 1; coaster 6; none 96 | Cutting Board 48 (21 raw, 16 raw_cut, 11 cooked_cut); Slice and Dice 48 (21 raw, 16 raw_cut, 11 cooked_cut); Mixer 42 (22 cooked, 13 cooked_cut, 5 raw, 2 raw_cut); Campfire / Skillet 33 (21 cooked, 12 cooked_cut); Furnace 33 (21 cooked, 12 cooked_cut); Smoker 33 (21 cooked, 12 cooked_cut); Crafting 15 (14 raw, 1 raw_cut); Sequenced assembly 9 (9 raw); Millstone 5 (5 raw); IE Crusher 3 (3 raw); Mana Pool 3 (3 raw); Crushing Wheels 2 (1 cooked, 1 raw); Cooking Pot 1 (1 cooked); creativedelight:lunchbox_skin 1 (1 raw); creativedelight:lunchbox_upgrade 1 (1 raw); no recipe 18 |
| Raw vegetable `veggie/raw` | 51 | rule 32/41 | rule 6/51 | - | - | coaster 6; none 45 | Cutting Board 21; Slice and Dice 21; Crafting 14; Sequenced assembly 9; Millstone 5; Mixer 5; IE Crusher 3; Mana Pool 3; Crushing Wheels 1; creativedelight:lunchbox_skin 1; creativedelight:lunchbox_upgrade 1; no recipe 18 |
| Cut vegetable `veggie/raw_cut` | 17 | rule 5/15 | rule 0/17 | rule 16/17 | - | none 17 | Cutting Board 16; Slice and Dice 16; Mixer 2; Crafting 1 |
| Cooked vegetable `veggie/cooked` | 22 | rule 15/15 | rule 1/22 | rule 22/22 | - | Food Plate 1; none 21 | Mixer 22; Campfire / Skillet 21; Furnace 21; Smoker 21; Cooking Pot 1; Crushing Wheels 1 |
| Cooked cut vegetable `veggie/cooked_cut` | 13 | rule 3/3 | rule 0/13 | rule 13/13 | - | none 13 | Mixer 13; Campfire / Skillet 12; Furnace 12; Smoker 12; Cutting Board 11; Slice and Dice 11 |
| Meat `meat` | 82 | rule 51/51 | rule 10/82 | rule 55/55 | - | coaster 10; none 72 | Mixer 43 (27 cooked, 12 cooked_cut, 2 raw, 2 raw_cut); Smoker 37 (24 cooked, 13 cooked_cut); Campfire / Skillet 35 (22 cooked, 13 cooked_cut); Furnace 35 (22 cooked, 13 cooked_cut); Cutting Board 26 (12 raw_cut, 7 raw, 4 cooked_cut, 3 cooked); Slice and Dice 26 (12 raw_cut, 7 raw, 4 cooked_cut, 3 cooked); Crafting 6 (3 raw, 2 cooked, 1 raw_cut); Crushing Wheels 3 (2 raw, 1 raw_cut); Millstone 3 (2 raw, 1 raw_cut); Cooking Pot 2 (1 cooked, 1 raw); Keg 1 (1 cooked); Mechanical Saw 1 (1 raw_cut); Spout 1 (1 cooked); biomancy:decomposing 1 (1 raw_cut); no recipe 14 |
| Raw meat `meat/raw` | 27 | rule 14/14 | rule 5/27 | - | - | coaster 5; none 22 | Cutting Board 7; Slice and Dice 7; Crafting 3; Crushing Wheels 2; Millstone 2; Mixer 2; Cooking Pot 1; no recipe 14 |
| Raw cut meat `meat/raw_cut` | 15 | rule 9/9 | rule 0/15 | rule 15/15 | - | none 15 | Cutting Board 12; Slice and Dice 12; Mixer 2; Crafting 1; Crushing Wheels 1; Mechanical Saw 1; Millstone 1; biomancy:decomposing 1 |
| Cooked meat `meat/cooked` | 27 | rule 18/18 | rule 5/27 | rule 27/27 | - | coaster 5; none 22 | Mixer 27; Smoker 24; Campfire / Skillet 22; Furnace 22; Cutting Board 3; Slice and Dice 3; Crafting 2; Cooking Pot 1; Keg 1; Spout 1 |
| Cooked cut meat `meat/cooked_cut` | 13 | rule 10/10 | rule 0/13 | rule 13/13 | - | none 13 | Campfire / Skillet 13; Furnace 13; Smoker 13; Mixer 12; Cutting Board 4; Slice and Dice 4 |
| Fish and seafood `fish` | 54 | rule 37/40 | rule 5/54 | rule 31/32 | - | coaster 5; none 49 | Mixer 22 (12 cooked, 8 cooked_cut, 2 raw); Cutting Board 20 (12 raw_cut, 5 cooked_cut, 2 raw, 1 cooked); Slice and Dice 20 (12 raw_cut, 5 cooked_cut, 2 raw, 1 cooked); Campfire / Skillet 18 (10 cooked, 8 cooked_cut); Furnace 18 (10 cooked, 8 cooked_cut); Smoker 18 (10 cooked, 8 cooked_cut); Mana Pool 3 (3 raw); Cooking Pot 1 (1 cooked); vintagedelight:fermenting 1 (1 cooked); no recipe 15 |
| Raw fish `fish/raw` | 22 | rule 14/16 | rule 3/22 | - | - | coaster 3; none 19 | Mana Pool 3; Cutting Board 2; Mixer 2; Slice and Dice 2; no recipe 15 |
| Raw cut fish `fish/raw_cut` | 12 | rule 7/8 | rule 0/12 | rule 12/12 | - | none 12 | Cutting Board 12; Slice and Dice 12 |
| Cooked fish `fish/cooked` | 12 | rule 10/10 | rule 2/12 | rule 11/12 | - | coaster 2; none 10 | Mixer 12; Campfire / Skillet 10; Furnace 10; Smoker 10; Cooking Pot 1; Cutting Board 1; Slice and Dice 1; vintagedelight:fermenting 1 |
| Cooked cut fish `fish/cooked_cut` | 8 | rule 6/6 | rule 0/8 | rule 8/8 | - | none 8 | Campfire / Skillet 8; Furnace 8; Mixer 8; Smoker 8; Cutting Board 5; Slice and Dice 5 |
| Egg `egg` | 14 | rule 11/11 | rule 10/14 | rule 6/10 | - | DD placed 9; coaster 1; none 4 | Mixer 14 (9 dish, 5 cooked); Crafting 8 (7 dish, 1 cooked); Cooking Pot 7 (5 dish, 2 cooked); Campfire / Skillet 5 (3 cooked, 2 dish); Smoker 5 (3 cooked, 2 dish); Sequenced assembly 1 (1 dish); vintagedelight:fermenting 1 (1 cooked) |
| Cooked egg `egg/cooked` | 5 | rule 4/4 | rule 1/5 | rule 2/5 | - | coaster 1; none 4 | Mixer 5; Campfire / Skillet 3; Smoker 3; Cooking Pot 2; Crafting 1; vintagedelight:fermenting 1 |
| Egg dish `egg/dish` | 9 | rule 7/7 | rule 9/9 | rule 4/5 | - | DD placed 9 | Mixer 9; Crafting 7; Cooking Pot 5; Campfire / Skillet 2; Smoker 2; Sequenced assembly 1 |
| Dairy `dairy` | 5 | rule 2/5 | rule 2/5 | - | - | coaster 2; none 3 | Cutting Board 5; Slice and Dice 5; Mixer 2 |
| Bread `bread` | 12 | rule 10/12 | planned 3/12 | rule 8/12 | rule 1/1 | Food Plate 1; coaster 1; Supp. jar 1; none 9 | Mixer 9 (7 loaf, 2 slice); Oven 8 (8 loaf); Campfire / Skillet 7 (5 loaf, 1 flat, 1 slice); Furnace 7 (5 loaf, 1 flat, 1 slice); Smoker 7 (5 loaf, 1 flat, 1 slice); Crafting 3 (3 loaf); Cutting Board 1 (1 slice); Mechanical Saw 1 (1 loaf); Slice and Dice 1 (1 slice) |
| Loaf `bread/loaf` | 9 | rule 7/9 | planned 2/9 | rule 5/9 | - | Food Plate 1; coaster 1; none 7 | Oven 8; Mixer 7; Campfire / Skillet 5; Furnace 5; Smoker 5; Crafting 3; Mechanical Saw 1 |
| Bread slice `bread/slice` | 2 | rule 2/2 | planned 1/2 | rule 2/2 | rule 1/1 | Supp. jar 1; none 1 | Mixer 2; Campfire / Skillet 1; Cutting Board 1; Furnace 1; Slice and Dice 1; Smoker 1 |
| Flatbread `bread/flat` | 1 | rule 1/1 | planned 0/1 | rule 1/1 | - | none 1 | Campfire / Skillet 1; Furnace 1; Smoker 1 |
| Baked goods `baked` | 17 | - | - | - | - | own block 1; Food Plate 1; none 15 | Oven 16 (16 misc); Mixer 3 (3 misc); Cooking Pot 2 (2 misc); Crafting 2 (2 misc); Spout 1 (1 misc) |
| Misc baked `baked/misc` | 17 | - | - | - | - | own block 1; Food Plate 1; none 15 | Oven 16; Mixer 3; Cooking Pot 2; Crafting 2; Spout 1 |
| Kitchen ingredient `ingredient` | 49 | rule 30/31 | planned 7/49 | rule 1/1 | - | own block 4; DD placed 1; coaster 6; Supp. jar 2; none 42 | Crafting 25 (14 dough, 9 other, 2 sauce); Mixer 23 (10 other, 7 sauce, 6 dough); Cooking Pot 16 (8 other, 7 sauce, 1 dough); Cutting Board 8 (5 other, 2 dough, 1 sauce); Slice and Dice 8 (5 other, 2 dough, 1 sauce); Bottling Machine 4 (3 dough, 1 sauce); Campfire / Skillet 2 (2 other); Fan (washing) 2 (2 dough); Furnace 2 (2 other); Smoker 2 (2 other); Spout 2 (2 sauce); Apple Press 1 (1 other); Arc Furnace 1 (1 other); Crushing Wheels 1 (1 other); IE Crusher 1 (1 other); Metal Press 1 (1 other); Press 1 (1 dough); Press + Basin 1 (1 dough); biomancy:digesting 1 (1 other); vintagedelight:fermenting 1 (1 other); no recipe 2 |
| Dough and batter `ingredient/dough` | 16 | rule 8/9 | planned 0/16 | rule 1/1 | - | none 16 | Crafting 14; Mixer 6; Bottling Machine 3; Cutting Board 2; Fan (washing) 2; Slice and Dice 2; Cooking Pot 1; Press 1; Press + Basin 1 |
| Sauce and fat `ingredient/sauce` | 8 | rule 5/5 | planned 3/8 | - | - | own block 1; coaster 2; Supp. jar 2; none 5 | Cooking Pot 7; Mixer 7; Crafting 2; Spout 2; Bottling Machine 1; Cutting Board 1; Slice and Dice 1 |
| Other ingredient `ingredient/other` | 25 | rule 17/17 | planned 4/25 | - | - | own block 3; DD placed 1; coaster 4; none 21 | Mixer 10; Crafting 9; Cooking Pot 8; Cutting Board 5; Slice and Dice 5; Campfire / Skillet 2; Furnace 2; Smoker 2; Apple Press 1; Arc Furnace 1; Crushing Wheels 1; IE Crusher 1; Metal Press 1; biomancy:digesting 1; vintagedelight:fermenting 1; no recipe 2 |
| Preserve `preserve` | 44 | rule 31/32 | rule 22/23; planned 1/11 | rule 32/33; planned 0/11 | - | own block 10; own block, sneak 22; coaster 10; Supp. jar 1; none 11 | Crafting 33 (33 jam); Spout 33 (33 jam); Cooking Pot 32 (32 jam); Mixer 32 (32 jam); vintagedelight:fermenting 11 (11 pickle) |
| Jam `preserve/jam` | 33 | rule 24/24 | rule 22/23 | rule 32/33 | - | own block 10; own block, sneak 22; coaster 10; none 1 | Crafting 33; Spout 33; Cooking Pot 32; Mixer 32 |
| Spread `preserve/spread` | 0 | - | - | - | - |  | - |
| Pickle `preserve/pickle` | 11 | rule 7/8 | planned 1/11 | planned 0/11 | - | Supp. jar 1; none 10 | vintagedelight:fermenting 11 |
| Jello `jello` | 33 | rule 23/23 | planned 0/33 | rule 32/33 | - | none 33 | Crafting 32; Spout 32; Cooking Pot 1; Mixer 1 |
| Pie `pie` | 43 | rule 15/17 | rule 18/18; planned 10/25 | rule 33/39; planned 16/18 | - | own block 18; Food Plate 2; Small Food Plate 9; coaster 1; none 15 | Oven 23 (16 sweet/whole, 4 sweet/small, 2 savory/whole, 1 savory/small); Crafting 18 (16 sweet/whole, 2 savory/whole); Cutting Board 18 (16 sweet/slice, 2 savory/slice); Sequenced assembly 18 (15 sweet/whole, 2 sweet/small, 1 savory/whole); Slice and Dice 18 (16 sweet/slice, 2 savory/slice); Metal Press 3 (3 sweet/slice); Cooking Pot 2 (2 sweet/small); Mixer 2 (2 sweet/small); no recipe 2 |
| Sweet pie `pie/sweet` | 38 | rule 15/16 | rule 16/16; planned 9/22 | rule 28/34; planned 15/16 | - | own block 16; Food Plate 1; Small Food Plate 9; coaster 1; none 13 | Oven 20 (16 whole, 4 small); Sequenced assembly 17 (15 whole, 2 small); Crafting 16 (16 whole); Cutting Board 16 (16 slice); Slice and Dice 16 (16 slice); Metal Press 3 (3 slice); Cooking Pot 2 (2 small); Mixer 2 (2 small); no recipe 2 |
| Whole sweet pie `pie/sweet/whole` | 16 | - | rule 16/16 | rule 12/16; planned 15/16 | - | own block 16; Food Plate 1; coaster 1 | Crafting 16; Oven 16; Sequenced assembly 15 |
| Sweet pie slice `pie/sweet/slice` | 18 | rule 11/12 | planned 9/18 | rule 16/18 | - | Small Food Plate 9; none 9 | Cutting Board 16; Slice and Dice 16; Metal Press 3; no recipe 2 |
| Sweet tart and hand pie `pie/sweet/small` | 4 | rule 4/4 | planned 0/4 | - | - | none 4 | Oven 4; Cooking Pot 2; Mixer 2; Sequenced assembly 2 |
| Savory pie `pie/savory` | 5 | rule 0/1 | rule 2/2; planned 1/3 | rule 5/5; planned 1/2 | - | own block 2; Food Plate 1; none 2 | Oven 3 (2 whole, 1 small); Crafting 2 (2 whole); Cutting Board 2 (2 slice); Slice and Dice 2 (2 slice); Sequenced assembly 1 (1 whole) |
| Whole savory pie `pie/savory/whole` | 2 | - | rule 2/2 | rule 2/2; planned 1/2 | - | own block 2 | Crafting 2; Oven 2; Sequenced assembly 1 |
| Savory pie slice `pie/savory/slice` | 2 | rule 0/1 | planned 0/2 | rule 2/2 | - | none 2 | Cutting Board 2; Slice and Dice 2 |
| Savory hand pie `pie/savory/small` | 1 | - | planned 1/1 | rule 1/1 | - | Food Plate 1 | Oven 1 |
| Cake `cake` | 33 | rule 12/13 | rule 13/13; planned 8/20 | rule 29/33 | - | own block 13; Small Food Plate 8; none 12 | Oven 20 (12 whole, 8 muffin); Crafting 14 (13 whole, 1 muffin); Cutting Board 12 (12 slice); Slice and Dice 12 (12 slice); Sequenced assembly 8 (8 muffin); Metal Press 1 (1 slice); Mixer 1 (1 whole); Spout 1 (1 whole) |
| Whole cake `cake/whole` | 13 | - | rule 13/13 | rule 9/13 | - | own block 13 | Crafting 13; Oven 12; Mixer 1; Spout 1 |
| Cake slice `cake/slice` | 12 | rule 9/10 | planned 8/12 | rule 12/12 | - | Small Food Plate 8; none 4 | Cutting Board 12; Slice and Dice 12; Metal Press 1 |
| Muffin and cupcake `cake/muffin` | 8 | rule 3/3 | planned 0/8 | rule 8/8 | - | none 8 | Oven 8; Sequenced assembly 8; Crafting 1 |
| Cookie `cookie` | 24 | rule 14/14 | planned 21/24 | rule 22/24 | - | Food Plate 8; coaster 3; Supp. jar 21; none 3 | Oven 24 |
| Dessert `dessert` | 33 | rule 23/23 | rule 1/1; planned 6/26 | rule 23/26 | - | own block 2; DD placed 4; coaster 1; Supp. jar 1; none 26 | Cooking Pot 19 (6 roll, 6 waffle, 5 pudding, 1 other, 1 pancake); Mixer 19 (6 roll, 6 waffle, 5 pudding, 1 other, 1 pancake); Spout 13 (7 roll, 6 waffle); Crafting 11 (6 pancake, 4 pudding, 1 brownie); Cutting Board 8 (6 pancake, 1 brownie, 1 pudding); Slice and Dice 8 (6 pancake, 1 brownie, 1 pudding); Oven 3 (1 brownie, 1 pudding, 1 waffle); Mana Pool 1 (1 other); Smoker 1 (1 waffle) |
| Brownie `dessert/brownie` | 2 | rule 1/1 | planned 1/2 | rule 2/2 | - | own block 1; none 1 | Crafting 1; Cutting Board 1; Oven 1; Slice and Dice 1 |
| Pudding `dessert/pudding` | 8 | rule 5/5 | planned 4/8 | rule 7/8 | - | own block 1; DD placed 3; coaster 1; none 4 | Cooking Pot 5; Mixer 5; Crafting 4; Cutting Board 1; Oven 1; Slice and Dice 1 |
| Pancake `dessert/pancake` | 7 | rule 1/1 | rule 1/1 | - | - | DD placed 1; none 6 | Crafting 6; Cutting Board 6; Slice and Dice 6; Cooking Pot 1; Mixer 1 |
| Pastry `dessert/pastry` | 0 | - | - | - | - |  | - |
| Waffle `dessert/waffle` | 7 | rule 7/7 | planned 0/7 | rule 7/7 | - | none 7 | Cooking Pot 6; Mixer 6; Spout 6; Oven 1; Smoker 1 |
| Sweet roll `dessert/roll` | 7 | rule 7/7 | planned 0/7 | rule 7/7 | - | none 7 | Spout 7; Cooking Pot 6; Mixer 6 |
| Other dessert `dessert/other` | 2 | rule 2/2 | planned 1/2 | rule 0/2 | - | Supp. jar 1; none 1 | Cooking Pot 1; Mana Pool 1; Mixer 1 |
| Candy `candy` | 76 | rule 67/67 | planned 55/76 | rule 40/70 | - | own block, sneak 1; Food Plate 2; Supp. jar 52; none 21 | Mixer 46 (21 piece, 15 coated, 5 marshmallow, 3 gummy, 2 bar); Cooking Pot 42 (18 piece, 15 coated, 4 marshmallow, 3 gummy, 2 bar); Spout 37 (17 piece, 14 coated, 4 marshmallow, 2 bar); Crafting 26 (16 piece, 3 gummy, 3 marshmallow, 2 bar, 2 coated); Press + Basin 6 (5 bar, 1 piece); Campfire / Skillet 2 (2 marshmallow); Keg 1 (1 piece); Oven 1 (1 piece); Smoker 1 (1 marshmallow); no recipe 1 |
| Chocolate bar `candy/bar` | 8 | rule 8/8 | planned 8/8 | rule 5/8 | - | Supp. jar 8 | Press + Basin 5; Cooking Pot 2; Crafting 2; Mixer 2; Spout 2; no recipe 1 |
| Candy piece `candy/piece` | 37 | rule 33/33 | planned 26/37 | rule 17/37 | - | own block, sneak 1; Supp. jar 25; none 11 | Mixer 21; Cooking Pot 18; Spout 17; Crafting 16; Keg 1; Oven 1; Press + Basin 1 |
| Gummy `candy/gummy` | 6 | rule 1/1 | planned 1/6 | - | - | Supp. jar 1; none 5 | Cooking Pot 3; Crafting 3; Mixer 3 |
| Coated fruit `candy/coated` | 15 | rule 15/15 | planned 13/15 | rule 14/15 | - | Supp. jar 13; none 2 | Cooking Pot 15; Mixer 15; Spout 14; Crafting 2 |
| Marshmallow `candy/marshmallow` | 10 | rule 10/10 | planned 7/10 | rule 4/10 | - | Food Plate 2; Supp. jar 5; none 3 | Mixer 5; Cooking Pot 4; Spout 4; Crafting 3; Campfire / Skillet 2; Smoker 1 |
| Frozen dessert `frozen` | 20 | rule 14/14 | planned 6/20 | rule 17/20 | - | DD placed 3; Food Plate 3; coaster 1; none 14 | Crafting 20 (10 ice_cream, 9 popsicle, 1 shaved_ice); Spout 6 (6 ice_cream); Sequenced assembly 1 (1 ice_cream) |
| Ice cream `frozen/ice_cream` | 10 | rule 9/9 | planned 2/10 | rule 9/10 | - | DD placed 2; none 8 | Crafting 10; Spout 6; Sequenced assembly 1 |
| Popsicle `frozen/popsicle` | 9 | rule 4/4 | planned 4/9 | rule 7/9 | - | DD placed 1; Food Plate 3; coaster 1; none 5 | Crafting 9 |
| Shaved ice `frozen/shaved_ice` | 1 | rule 1/1 | planned 0/1 | rule 1/1 | - | none 1 | Crafting 1 |
| Sandwich `sandwich` | 44 | rule 33/33 | planned 17/44 | rule 43/44 | rule 7/7 | Food Plate 17; none 27 | Crafting 44 (6 wrap, 38 direct); Mixer 38 (6 wrap, 32 direct); Sequenced assembly 35 (6 wrap, 29 direct) |
| Wrap `sandwich/wrap` | 6 | rule 4/4 | planned 3/6 | rule 6/6 | - | Food Plate 3; none 3 | Crafting 6; Mixer 6; Sequenced assembly 6 |
| Skewer `skewer` | 20 | rule 6/6 | planned 5/20 | rule 18/20; decision 3/20 | - | Food Plate 5; none 15 | Mixer 20; Campfire / Skillet 18; Crafting 18; Furnace 18; Smoker 18; barbequesdelight:grilling 18; Sequenced assembly 3; Cooking Pot 2 |
| Roll and dumpling `roll` | 36 | rule 10/10 | planned 10/36 | rule 26/36 | - | DD placed 1; Food Plate 9; Small Food Plate 6; coaster 4; none 26 | Mixer 35; Crafting 26; Sequenced assembly 19; Cooking Pot 7; Cutting Board 7; Slice and Dice 7 |
| Stuffed vegetable `stuffed` | 15 | rule 5/12 | planned 2/15 | - | - | Food Plate 2; Small Food Plate 1; none 13 | Mixer 14; Cooking Pot 10; Crafting 7; Sequenced assembly 4; Campfire / Skillet 1; Furnace 1; Smoker 1 |
| Pizza `pizza` | 10 | rule 0/4 | rule 5/5; planned 0/5 | rule 10/10 | - | own block 5; none 5 | Crafting 5 (5 whole); Cutting Board 5 (5 slice); Mixer 5 (5 slice); Sequenced assembly 5 (5 whole); Slice and Dice 5 (5 slice) |
| Whole pizza `pizza/whole` | 5 | - | rule 5/5 | rule 5/5 | - | own block 5 | Crafting 5; Sequenced assembly 5 |
| Pizza slice `pizza/slice` | 5 | rule 0/4 | planned 0/5 | rule 5/5 | - | none 5 | Cutting Board 5; Mixer 5; Slice and Dice 5 |
| Quiche `quiche` | 4 | rule 2/2 | rule 2/2; planned 1/2 | rule 4/4 | - | own block 2; Small Food Plate 1; none 1 | Crafting 2 (2 whole); Cutting Board 2 (2 slice); Mixer 2 (2 slice); Oven 2 (2 whole); Slice and Dice 2 (2 slice) |
| Whole quiche `quiche/whole` | 2 | - | rule 2/2 | rule 2/2 | - | own block 2 | Crafting 2; Oven 2 |
| Quiche slice `quiche/slice` | 2 | rule 2/2 | planned 1/2 | rule 2/2 | - | Small Food Plate 1; none 1 | Cutting Board 2; Mixer 2; Slice and Dice 2 |
| Lasagna `lasagna` | 3 | rule 1/2 | rule 1/1; planned 1/2 | rule 1/1 | - | own block 1; DD placed 1; none 1 | Mixer 2 (2 serving); Oven 2 (1 serving, 1 whole); Crafting 1 (1 serving); Sequenced assembly 1 (1 serving) |
| Lasagna pan `lasagna/whole` | 1 | - | rule 1/1 | rule 1/1 | - | own block 1 | Oven 1 |
| Lasagna serving `lasagna/serving` | 2 | rule 1/2 | planned 1/2 | - | - | DD placed 1; none 1 | Mixer 2; Crafting 1; Oven 1; Sequenced assembly 1 |
| Snack `snack` | 27 | rule 9/9 | planned 13/27 | - | - | own block 8; DD placed 3; Food Plate 2; none 14 | Mixer 24; Crafting 14; Cooking Pot 12; Sequenced assembly 2; Campfire / Skillet 1; Cutting Board 1; Furnace 1; Slice and Dice 1; Smoker 1 |
| Salad `salad` | 25 | rule 15/19 | planned 9/25 | rule 24/25 | - | DD placed 9; coaster 3; none 16 | Crafting 24; Mixer 19; Sequenced assembly 1; no recipe 1 |
| Soup `soup` | 59 | rule 35/48 | rule 59/59; planned 59/59 | rule 32/59 | - | DD placed 31; coaster 13; Supp. jar 59 | Mixer 59 (30 soup, 29 stew); Cooking Pot 54 (27 soup, 27 stew); Crafting 49 (25 soup, 24 stew); Spout 2 (1 soup, 1 stew); fungidelight:effect_stew 1 (1 soup) |
| Soup `soup/soup` | 30 | rule 18/26 | rule 30/30; planned 30/30 | rule 15/30 | - | DD placed 15; coaster 6; Supp. jar 30 | Mixer 30; Cooking Pot 27; Crafting 25; Spout 1; fungidelight:effect_stew 1 |
| Stew `soup/stew` | 29 | rule 17/22 | rule 29/29; planned 29/29 | rule 17/29 | - | DD placed 16; coaster 7; Supp. jar 29 | Mixer 29; Cooking Pot 27; Crafting 24; Spout 1 |
| Meal `meal` | 97 | rule 56/60 | planned 41/97 | rule 48/97 | - | DD placed 39; Food Plate 2; coaster 1; none 56 | Mixer 96 (45 meat, 22 fish, 22 veggie, 7 other); Cooking Pot 77 (37 meat, 20 veggie, 16 fish, 4 other); Crafting 65 (29 meat, 18 veggie, 14 fish, 3 other, 1 fruit); Sequenced assembly 3 (2 meat, 1 fish); vintagedelight:fermenting 1 (1 fruit) |
| Meat meal `meal/meat` | 45 | rule 26/26 | planned 18/45 | rule 21/45 | - | DD placed 17; Food Plate 1; none 27 | Mixer 45; Cooking Pot 37; Crafting 29; Sequenced assembly 2 |
| Fish meal `meal/fish` | 22 | rule 12/12 | planned 8/22 | rule 8/22 | - | DD placed 8; none 14 | Mixer 22; Cooking Pot 16; Crafting 14; Sequenced assembly 1 |
| Vegetable meal `meal/veggie` | 22 | rule 12/16 | planned 11/22 | rule 16/22 | - | DD placed 11; coaster 1; none 11 | Mixer 22; Cooking Pot 20; Crafting 18 |
| Fruit meal `meal/fruit` | 1 | rule 1/1 | planned 0/1 | rule 0/1 | - | none 1 | Crafting 1; vintagedelight:fermenting 1 |
| Other meal `meal/other` | 7 | rule 5/5 | planned 4/7 | rule 3/7 | - | DD placed 3; Food Plate 1; none 3 | Mixer 7; Cooking Pot 4; Crafting 3 |
| Feast `feast` | 58 | rule 9/24 | rule 32/32; planned 21/26 | planned 0/32 | - | own block 32; DD placed 21; coaster 2; Supp. jar 1; none 5 | Mixer 36 (25 serving, 11 whole); Crafting 20 (20 whole); Cooking Pot 13 (11 whole, 2 serving); Sequenced assembly 10 (10 whole); Oven 1 (1 whole); no recipe 7 |
| Feast block `feast/whole` | 32 | rule 1/1 | rule 32/32 | planned 0/32 | - | own block 32 | Crafting 20; Cooking Pot 11; Mixer 11; Sequenced assembly 10; Oven 1; no recipe 6 |
| Feast serving `feast/serving` | 26 | rule 8/23 | planned 21/26 | - | - | DD placed 21; coaster 2; Supp. jar 1; none 5 | Mixer 25; Cooking Pot 2; no recipe 1 |
| Drink `drink` | 120 | rule 66/66 | planned 50/120 | rule 59/75; planned 0/78; decision 27/37 | rule 2/3 | own block 2; DD placed 19; coaster 7; Supp. jar 35; none 70 | Spout 104 (38 tea, 21 juice, 15 smoothie, 8 coffee, 7 milk, 6 other, 3 lemonade, 3 soda, 3 warm); Kettle 85 (40 tea, 22 juice, 9 coffee, 4 milk, 3 lemonade, 3 warm, 2 other, 2 soda); Crafting 48 (16 smoothie, 10 milk, 7 juice, 6 coffee, 4 other, 3 soda, 1 lemonade, 1 tea); Cooking Pot 46 (17 juice, 13 tea, 9 coffee, 4 other, 2 warm, 1 milk); Mixer 28 (10 tea, 9 coffee, 5 other, 2 warm, 1 juice, 1 milk); Bottling Machine 7 (4 juice, 2 soda, 1 warm); Apple Press 6 (5 juice, 1 other); Keg 1 (1 other); Keg (pouring) 1 (1 other); Mana Pool 1 (1 other); creativedelight:cauldron_boiling 1 (1 other) |
| Juice `drink/juice` | 22 | rule 10/10 | planned 5/22 | rule 22/22; planned 0/22 | - | DD placed 1; Supp. jar 4; none 17 | Kettle 22; Spout 21; Cooking Pot 17; Crafting 7; Apple Press 5; Bottling Machine 4; Mixer 1 |
| Smoothie `drink/smoothie` | 16 | - | planned 15/16 | rule 16/16; planned 0/16 | - | Supp. jar 15; none 1 | Crafting 16; Spout 15 |
| Lemonade `drink/lemonade` | 4 | rule 4/4 | planned 0/4 | rule 3/4; decision 3/4 | - | none 4 | Kettle 3; Spout 3; Crafting 1 |
| Tea `drink/tea` | 40 | rule 27/27 | planned 12/40 | planned 0/40 | - | DD placed 12; Supp. jar 6; none 28 | Kettle 40; Spout 38; Cooking Pot 13; Mixer 10; Crafting 1 |
| Coffee `drink/coffee` | 9 | rule 6/6 | planned 0/9 | rule 9/9; decision 8/9 | - | none 9 | Cooking Pot 9; Kettle 9; Mixer 9; Spout 8; Crafting 6 |
| Milk drink `drink/milk` | 12 | rule 9/9 | planned 8/12 | rule 4/12; decision 7/12 | - | DD placed 2; Supp. jar 6; none 4 | Crafting 10; Spout 7; Kettle 4; Cooking Pot 1; Mixer 1 |
| Soda and cider `drink/soda` | 5 | rule 4/4 | planned 3/5 | - | - | DD placed 1; coaster 2; none 2 | Crafting 3; Spout 3; Bottling Machine 2; Kettle 2 |
| Warm drink `drink/warm` | 3 | rule 1/1 | planned 2/3 | rule 3/3; decision 3/3 | rule 2/3 | DD placed 2; coaster 2; Supp. jar 1; none 1 | Kettle 3; Spout 3; Cooking Pot 2; Mixer 2; Bottling Machine 1 |
| Other drink `drink/other` | 9 | rule 5/5 | planned 5/9 | rule 2/9; decision 6/9 | - | own block 2; DD placed 1; coaster 3; Supp. jar 3; none 4 | Spout 6; Mixer 5; Cooking Pot 4; Crafting 4; Kettle 2; Apple Press 1; Keg 1; Keg (pouring) 1; Mana Pool 1; creativedelight:cauldron_boiling 1 |
| Alcohol `alcohol` | 53 | rule 44/44 | rule 26/26; planned 17/20 | rule 51/53 | rule 0/53 | own block, sneak 26; DD placed 1; coaster 43; none 9 | Fermentation Barrel 33 (33 wine); Spout 26 (9 brew, 7 mixed, 7 wine, 3 spirit); Keg 19 (9 brew, 7 mixed, 3 spirit); Keg (pouring) 18 (8 brew, 7 mixed, 3 spirit); Bottling Machine 1 (1 spirit) |
| Wine `alcohol/wine` | 33 | rule 26/26 | rule 26/26 | rule 33/33 | rule 0/33 | own block, sneak 26; DD placed 1; coaster 26; none 6 | Fermentation Barrel 33; Spout 7 |
| Brew `alcohol/brew` | 9 | rule 7/7 | planned 8/9 | rule 8/9 | rule 0/9 | coaster 8; none 1 | Keg 9; Spout 9; Keg (pouring) 8 |
| Spirit `alcohol/spirit` | 4 | rule 4/4 | planned 3/4 | rule 3/4 | rule 0/4 | coaster 3; none 1 | Keg 3; Keg (pouring) 3; Spout 3; Bottling Machine 1 |
| Mixed drink `alcohol/mixed` | 7 | rule 7/7 | planned 6/7 | rule 7/7 | rule 0/7 | coaster 6; none 1 | Keg 7; Keg (pouring) 7; Spout 7 |
| Golden food `golden` | 49 | rule 39/41 | planned 12/49 | rule 42/49; decision 21/28 | - | own block 1; coaster 5; Supp. jar 8; none 37 | Crafting 26; Arc Furnace 21; Mixer 21; Sequenced assembly 19 (19 enchanted); Cutting Board 3 (1 enchanted, 2 direct); Slice and Dice 3 (1 enchanted, 2 direct); Disenchanter 1; no recipe 1 |
| Enchanted golden food `golden/enchanted` | 21 | rule 20/20 | planned 5/21 | rule 19/21 | - | coaster 2; Supp. jar 4; none 16 | Sequenced assembly 19; Cutting Board 1; Slice and Dice 1; no recipe 1 |
| Can `can` | 327 | - | - | rule 11/11 | - | none 327 | Crafting 309; Cooking Pot 16; Mixer 16; no recipe 13 |
| Hazard `hazard` | 21 | rule 10/10 | - | - | - | DD placed 1; coaster 2; none 18 | Crushing Wheels 3; Millstone 3; Mixer 3; Campfire / Skillet 2; Crafting 2; Oven 2; Smoker 2; Cutting Board 1; Fan (haunting) 1; Furnace 1; Mana Pool 1; Sequenced assembly 1; Slice and Dice 1; no recipe 10 |

### 3.3 Foods without a family

Foods no family rule should cover: magic and one-off foods (food type `special`) and single odd fits. They keep their own recipes; their can decision is still the can parity row.

| Food | Id | Food type | Closest family | Stations | Placeable | Can (want / has) |
|---|---|---|---|---|---|---|
| Ancient Fruit | `quark:ancient_fruit` | special | - | - | - | yes / yes |
| Azalea Flowers | `immersive_weathering:azalea_flowers` | special | - | Crafting | - | no / no |
| Dog Food | `farmersdelight:dog_food` | special | - | Cooking Pot, Crafting, Mixer | coaster | no / no |
| Ghost Charcoal | `vintagedelight:ghost_charcoal` | special | - | Furnace, Smoker | - | no row / no |
| Moss Clump | `immersive_weathering:moss_clump` | special | - | - | - | no / no |
| Propelpearl | `nethersdelight:propelpearl` | special | - | - | - | no / no |
| Rainbow Jelly | `alexsmobs:rainbow_jelly` | special | - | - | - | no / no |
| Soul Sprout | `cold_sweat:soul_sprout` | special | - | - | own block | no row / no |
| Twisted Cereal | `endersdelight:twisted_cereal` | meal | meal/other | Crafting | DD placed | no / no |

Skipped on purpose (not food for these rules):

| Item | Id | Why |
|---|---|---|
| Apple Sauce Bottle | `vintagedelight:apple_sauce_bottle` | removed or merged |
| Baked Tentacle on a Stick | `oceansdelight:baked_tentacle_on_a_stick` | removed or merged |
| Baked Tentacles | `miners_delight:baked_tentacles` | removed or merged |
| Banana | `alexsmobs:banana` | removed or merged |
| Beef Culture | `creativedelight:culture_beef` | removed or merged |
| Blazing Ale | `hostiledelight:blazingale` | removed or merged |
| Bone Gelatin | `hostiledelight:bonegelatin` | removed or merged |
| Caesar Salad | `oceanic_delight:caesar_salad` | removed or merged |
| Canned Banana Bread | `creativedelight:canned_banana_bread` | removed or merged |
| Canned Cantaloupe Bread | `creativedelight:canned_cantaloupe_bread` | removed or merged |
| Canned Cauliflower Bread | `creativedelight:canned_cauliflower_bread` | removed or merged |
| Canned Cornbread | `creativedelight:canned_cornbread` | removed or merged |
| Canned Food | `canned_goods:canned_food` | removed or merged |
| Canned Garlic Bread | `creativedelight:canned_garlic_bread` | removed or merged |
| Canned Golden Melon Slice | `creativedelight:canned_golden_melon_slice` | removed or merged |
| Canned Hamimelon | `creativedelight:canned_hamimelon` | removed or merged |
| Canned Honey Bread | `creativedelight:canned_honey_bread` | removed or merged |
| Canned Mulberry Bread | `creativedelight:canned_mulberry_bread` | removed or merged |
| Canned Nether Sourdough Loaf | `creativedelight:canned_nether_wart_sourdough` | removed or merged |
| Canned Sourdough Bread | `creativedelight:canned_sourdough_bread` | removed or merged |
| Cheese Curds | `vintagedelight:cheese_curds` | removed or merged |
| Cheese Slice | `vintagedelight:cheese_slice` | removed or merged |
| Cheese Wheel | `vintagedelight:cheese_wheel` | removed or merged |
| Chips | `pneumaticcraft:chips` | removed or merged |
| Chocolate Cake | `neapolitan:chocolate_cake` | removed or merged |
| Chocolate Copper Coin | `lightmanscurrency:coin_chocolate_copper` | removed or merged |
| Chocolate Diamond Coin | `lightmanscurrency:coin_chocolate_diamond` | removed or merged |
| Chocolate Emerald Coin | `lightmanscurrency:coin_chocolate_emerald` | removed or merged |
| Chocolate Gold Coin | `lightmanscurrency:coin_chocolate_gold` | removed or merged |
| Chocolate Iron Coin | `lightmanscurrency:coin_chocolate_iron` | removed or merged |
| Chocolate Netherite Coin | `lightmanscurrency:coin_chocolate_netherite` | removed or merged |
| Chorus Soup | `endersdelight:chorus_stew_wood` | removed or merged |
| Cod 'n' Chips | `pneumaticcraft:cod_n_chips` | removed or merged |
| Cod Culture | `creativedelight:culture_cod` | removed or merged |
| Coffee | `farmersrespite:coffee` | removed or merged |
| Coffee | `farmersrespite:long_coffee` | removed or merged |
| Coffee | `farmersrespite:strong_coffee` | removed or merged |
| Coffee Berries | `farmersrespite:coffee_berries` | removed or merged |
| Cooked Ancient Cod | `cozys-improved-cats:ancient_cooked_cod` | removed or merged |
| Cooked Ancient Salmon | `cozys-improved-cats:ancient_cooked_salmon` | removed or merged |
| Cooked Chevon | `delightful:cooked_goat` | removed or merged |
| Cooked Endermite | `hostiledelight:cookendermite` | removed or merged |
| Cooked Guardian Tail | `oceansdelight:cooked_guardian_tail` | removed or merged |
| Cooked Venison Chops | `delightful:cooked_venison_chops` | removed or merged |
| Cooked Venison Shanks | `abnormals_delight:cooked_venison_shanks` | removed or merged |
| Copper Lunchbox | `solapplepie:lunchbox` | removed or merged |
| Crawling Cookie | `hostiledelight:mitecookie` | removed or merged |
| Cut Tentacles | `oceansdelight:cut_tentacles` | removed or merged |
| Diced Potatoes | `moredelight:diced_potatoes` | removed or merged |
| Dragon Tonic | `hostiledelight:dragontonic` | removed or merged |
| Dried Endermite Meat | `ends_delight:dried_endermite_meat` | removed or merged |
| Dune Platter | `abnormals_delight:dune_platter` | removed or merged |
| Ender Paella | `endersdelight:ender_paella_wood` | removed or merged |
| Endermite Soup | `endersdelight:endermite_stew_wood` | removed or merged |
| Fried Egg | `incubation:fried_egg` | removed or merged |
| Frozen Flesh | `hostiledelight:frozen_flesh` | removed or merged |
| Gazing Cookie | `hostiledelight:guardiancookie` | removed or merged |
| Ghast Blood | `hostiledelight:ghastblood` | removed or merged |
| Ghast Brew | `hostiledelight:ghastbrew` | removed or merged |
| Ghast Pudding | `hostiledelight:ghastpudding` | removed or merged |
| Ghast Roll | `hostiledelight:ghastroll` | removed or merged |
| Ghast Tentacle | `hostiledelight:ghasttentacle` | removed or merged |
| Ghastly Ice Cream | `hostiledelight:ghastbloodicecream` | removed or merged |
| Glow Berries Jam Bottle | `vintagedelight:glow_berry_jam_bottle` | removed or merged |
| Glow Berries Jam Jar | `vintagedelight:glow_berry_jam_jar` | removed or merged |
| Glow Ink Pasta | `miners_delight:glow_ink_pasta` | removed or merged |
| Glow Jam Jar | `delightful:glow_jelly_bottle` | removed or merged |
| Golden Melon Slice | `goldenfood:golden_melon_slice` | removed or merged |
| Grilled Ghast | `hostiledelight:grilledghast` | removed or merged |
| Grilled Squid Tentacles | `oceanic_delight:grilled_squid_tentacles` | removed or merged |
| Guardian Burger | `hostiledelight:guardianburger` | removed or merged |
| Guardian Ratty | `hostiledelight:guardianpatty` | removed or merged |
| Guardian Sandwich | `hostiledelight:guardiansandwich` | removed or merged |
| Guardian Stew | `hostiledelight:guardiansoup` | removed or merged |
| Guardian Tail | `oceansdelight:guardian_tail` | removed or merged |
| Hamimelon Popsicle | `fruitsdelight:hamimelon_popsicle` | removed or merged |
| Hamimelon Slice | `fruitsdelight:hamimelon_slice` | removed or merged |
| High-Grade Black Powder Cake | `oldguns:high_grade_black_powder_cake` | not food (black powder) |
| Honey Apple | `buzzier_bees:honey_apple` | removed or merged |
| Honey Glazed Walnut | `delightful:honey_glazed_walnut` | removed or merged |
| Hot Hot Hotpot | `canned_goods:hot_hot_hotpot` | removed or merged |
| Incomplete Apple Pie | `create_central_kitchen:incomplete_apple_pie` | sequenced assembly intermediate |
| Incomplete Bacon Sandwich | `create_central_kitchen:incomplete_bacon_sandwich` | sequenced assembly intermediate |
| Incomplete Cherry Pie | `create_central_kitchen:incomplete_cherry_pie` | sequenced assembly intermediate |
| Incomplete Chicken Sandwich | `create_central_kitchen:incomplete_chicken_sandwich` | sequenced assembly intermediate |
| Incomplete Chorus Flower Pie | `create_central_kitchen:incomplete_chorus_flower_pie` | sequenced assembly intermediate |
| Incomplete Chorus Fruit Pie | `create_central_kitchen:incomplete_chorus_fruit_pie` | sequenced assembly intermediate |
| Incomplete Egg Sandwich | `create_central_kitchen:incomplete_egg_sandwich` | sequenced assembly intermediate |
| Incomplete Hamburger | `create_central_kitchen:incomplete_hamburger` | sequenced assembly intermediate |
| Incomplete Mulberry Pie | `create_central_kitchen:incomplete_mulberry_pie` | sequenced assembly intermediate |
| Incomplete Mutton Wrap | `create_central_kitchen:incomplete_mutton_wrap` | sequenced assembly intermediate |
| Incomplete Pumpkin Pie | `create_central_kitchen:incomplete_pumpkin_pie` | sequenced assembly intermediate |
| Incomplete Sweet Berry Pie | `create_central_kitchen:incomplete_sweet_berry_cheesecake` | sequenced assembly intermediate |
| Incomplete Truffle Pie | `create_central_kitchen:incomplete_truffle_pie` | sequenced assembly intermediate |
| Iron Lunchbox | `solapplepie:golden_lunchbox` | removed or merged |
| Jam Jar | `delightful:jelly_bottle` | removed or merged |
| Kimchi | `brewinandchewin:kimchi` | removed or merged |
| Kippers | `brewinandchewin:kippers` | removed or merged |
| Loaded Hamburger | `moredelight:loaded_hamburger` | removed or merged |
| Lunchbag | `solapplepie:lunchbag` | removed or merged |
| Magma Jelly | `hostiledelight:magmajelly` | removed or merged |
| Marine Cocktale | `hostiledelight:marinecocktale` | removed or merged |
| Mhadjeb | `veggiesdelight:mhadjeb` | removed or merged |
| Moss | `miners_delight:moss` | removed or merged |
| Mulberry Bread | `upgrade_aquatic:mulberry_bread` | removed or merged |
| Mulberry Jam Bottle | `upgrade_aquatic:mulberry_jam_bottle` | removed or merged |
| Mutton Culture | `creativedelight:culture_mutton` | removed or merged |
| Nut Butter | `delightful:nut_butter_bottle` | removed or merged |
| Nut Butter and Jam Sandwich | `delightful:nut_butter_and_jelly_sandwich` | removed or merged |
| Nut Mash Bottle | `vintagedelight:nut_mash_bottle` | removed or merged |
| Passion Fruit Glazed Duck | `abnormals_delight:passion_fruit_glazed_duck` | removed or merged |
| Pearl Pasta | `endersdelight:pearl_pasta_wood` | removed or merged |
| Pepper Jam Bottle | `vintagedelight:pepper_jam_bottle` | removed or merged |
| Pickled Pickles | `brewinandchewin:pickled_pickles` | removed or merged |
| Pork Culture | `creativedelight:culture_pork` | removed or merged |
| Potato Salad | `moredelight:potato_salad` | removed or merged |
| Potato Salad | `oceanic_delight:potato_salad` | removed or merged |
| Poultry Culture | `creativedelight:culture_poultry` | removed or merged |
| Prepared Sea Pickle | `hostiledelight:preparedseapickle` | removed or merged |
| Prickly Pear Juice | `delightful:prickly_pear_juice` | removed or merged |
| Rabbit Culture | `creativedelight:culture_rabbit` | removed or merged |
| Raw Ancient Cod | `cozys-improved-cats:ancient_cod` | removed or merged |
| Raw Ancient Salmon | `cozys-improved-cats:ancient_salmon` | removed or merged |
| Raw Barbecue Skewer | `farmersdelight:raw_barbecue_stick` | removed or merged |
| Raw Beef Skewer | `barbequesdelight:raw_beef_skewer` | removed or merged |
| Raw Cave Skewer | `hostiledelight:raw_caveskewer` | removed or merged |
| Raw Chevon | `delightful:raw_goat` | removed or merged |
| Raw Chicken Skewer | `barbequesdelight:raw_chicken_skewer` | removed or merged |
| Raw Cod Skewer | `barbequesdelight:raw_cod_skewer` | removed or merged |
| Raw Crispy Skewer | `endersdelight:raw_crispy_skewer` | removed or merged |
| Raw End Skewer | `ends_delight:raw_end_barbecue_stick` | removed or merged |
| Raw Endermite | `hostiledelight:rawendermite` | removed or merged |
| Raw Endermite Meat | `ends_delight:raw_ender_mite_meat` | removed or merged |
| Raw Improvised Skewer | `miners_delight:raw_improvised_barbecue_stick` | removed or merged |
| Raw Mushroom Skewer | `barbequesdelight:raw_mushroom_skewer` | removed or merged |
| Raw Mutton Skewer | `barbequesdelight:raw_lamb_skewer` | removed or merged |
| Raw Nether Skewer | `nethersdelight:raw_nether_skewer` | removed or merged |
| Raw Pork Sausage Skewer | `barbequesdelight:raw_pork_sausage_skewer` | removed or merged |
| Raw Potato Skewer | `barbequesdelight:raw_potato_skewer` | removed or merged |
| Raw Rabbit Skewer | `barbequesdelight:raw_rabbit_skewer` | removed or merged |
| Raw Salmon Skewer | `barbequesdelight:raw_salmon_skewer` | removed or merged |
| Raw Seafood Skewer | `oceanic_delight:raw_seafood_skewer` | removed or merged |
| Raw Turnip Mutton Skewer | `veggiesdelight:raw_turnip_mutton_skewer` | removed or merged |
| Raw Vegetable Skewer | `barbequesdelight:raw_vegetable_skewer` | removed or merged |
| Raw Venison Chops | `delightful:venison_chops` | removed or merged |
| Raw Venison Shanks | `abnormals_delight:venison_shanks` | removed or merged |
| Relish Bottle | `vintagedelight:relish_bottle` | removed or merged |
| Salmon Culture | `creativedelight:culture_salmon` | removed or merged |
| Salmon Tempura | `pneumaticcraft:salmon_tempura` | removed or merged |
| Salted Cod | `vintagedelight:salted_cod` | removed or merged |
| Salted Salmon | `vintagedelight:salted_salmon` | removed or merged |
| Seared Venison | `abnormals_delight:seared_venison` | removed or merged |
| Shulker Meat | `ends_delight:shulker_meat` | removed or merged |
| Shulker Meat Slice | `ends_delight:shulker_meat_slice` | removed or merged |
| Slice of Aloe Cake | `create_central_kitchen:aloe_cake_slice` | removed or merged |
| Slice of Chocolate Cake | `create_central_kitchen:chocolate_cake_slice` | removed or merged |
| Slice of Crimson Berry Pie | `delightful:crimson_berry_pie_slice` | removed or merged |
| Slice of Gloomgourd Pie | `delightful:gloomgourd_pie_slice` | removed or merged |
| Slice of Nightshade Berry Pie | `delightful:nightshade_berry_pie_slice` | removed or merged |
| Slice of Passionfruit Cake | `create_central_kitchen:passionfruit_cake_slice` | removed or merged |
| Slice of Pumpkin Cake | `create_central_kitchen:pumpkin_cake_slice` | removed or merged |
| Slice of Pumpkin Pie | `create_central_kitchen:pumpkin_pie_slice` | removed or merged |
| Slice of Source Berry Pie | `delightful:source_berry_pie_slice` | removed or merged |
| Slice of Sweet Berry Cake | `create_central_kitchen:sweet_berry_cake_slice` | removed or merged |
| Slice of Yucca Cake | `create_central_kitchen:yucca_cake_slice` | removed or merged |
| Slice of Yucca Gateau | `abnormals_delight:yucca_gateau_slice` | removed or merged |
| Soda | `hostiledelight:soda` | removed or merged |
| Squid Tentacles | `oceanic_delight:glow_squid_tentacles` | removed or merged |
| Squid Tentacles | `oceanic_delight:squid_tentacles` | removed or merged |
| Strawberry Banana Smoothie | `neapolitan:strawberry_banana_smoothie` | removed or merged |
| Stuffed Bell Pepper | `veggiesdelight:stuffed_bellpepper` | removed or merged |
| Stuffed Bell Peppers | `veggiesdelight:stuffed_bellpeppers_block` | removed or merged |
| Sunset Ade | `hostiledelight:sunsetade` | removed or merged |
| Sweet Berries Jam Bottle | `vintagedelight:sweet_berry_jam_bottle` | removed or merged |
| Sweet Berries Jam Jar | `vintagedelight:sweet_berry_jam_jar` | removed or merged |
| Swelling Cookie | `hostiledelight:ghastcookie` | removed or merged |
| Takoyaki | `miners_delight:takoyaki` | removed or merged |
| Tentacle on a Stick | `oceansdelight:tentacle_on_a_stick` | removed or merged |
| Tentacles | `miners_delight:tentacles` | removed or merged |
| Tentacles | `oceansdelight:tentacles` | removed or merged |
| Tentacles on a Stick | `miners_delight:tentacles_on_a_stick` | removed or merged |
| Trembling Cookie | `hostiledelight:pearlcookie` | removed or merged |
| Twisted Cereal | `endersdelight:twisted_cereal_wood` | removed or merged |
| Uncooked Mhadjeb | `veggiesdelight:uncooked_mhadjeb` | removed or merged |
| Vein Cookie | `hostiledelight:magmacookie` | removed or merged |
| Venison with Bamboo Shoots | `abnormals_delight:venison_with_bamboo_shoots` | removed or merged |
| Vinegar Bottle | `vintagedelight:vinegar_bottle` | removed or merged |
| Wet High-Grade Black Powder Cake | `oldguns:wet_high_grade_black_powder_cake` | not food (black powder) |
| Wheat Dough | `farmersdelight:wheat_dough` | removed or merged |

### 3.4 Members by family

Every member and how it complies. Columns R1, R2... are the family's checked rows listed above each table (ok, **no**, or - when the row does not apply). Can = Want cell / has a can.

#### Fruit (`fruit`)

No direct members; see the subfamilies.

#### Whole fruit (`fruit/whole`)

- R1 (Cannable): **Rule:** Per item, can parity 2.2 (raw: Fruit Meal 5/3 x 3 servings, + sugar, honey or vinegar; pumpkin, melon, cantaloupe, hamimelon and pineapple canned from slices) and 2.6 (dried / baked) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** none: gathered (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Apple | `minecraft:apple` | ok | ok | - | yes / yes | coaster, Supp. jar | Mana Pool |
| Banana | `neapolitan:banana` | ok | **no** | - | yes / yes | - | Cutting Board, Slice and Dice |
| Chorus Fruit | `minecraft:chorus_fruit` | ok | ok | - | yes / yes | coaster | Dragon breath |
| Fig | `fruitsdelight:fig` | ok | **no** | - | yes / yes | - | - |
| Kiwi | `fruitsdelight:kiwi` | ok | **no** | - | yes / yes | - | - |
| Lemon | `fruitsdelight:lemon` | ok | **no** | - | yes / yes | - | Crafting |
| Mango | `fruitsdelight:mango` | ok | **no** | - | yes / yes | - | - |
| Mangosteen | `fruitsdelight:mangosteen` | ok | **no** | - | yes / yes | - | - |
| Orange | `fruitsdelight:orange` | ok | **no** | - | yes / yes | - | Crafting |
| Peach | `fruitsdelight:peach` | ok | **no** | - | yes / yes | - | - |
| Pear | `fruitsdelight:pear` | ok | **no** | - | yes / yes | - | - |
| Persimmon | `fruitsdelight:persimmon` | ok | **no** | - | yes / yes | - | - |

#### Berry (`fruit/berry`)

- R1 (Cannable): **Rule:** Per item, can parity 2.2 (raw: Fruit Meal 5/3 x 3 servings, + sugar, honey or vinegar; pumpkin, melon, cantaloupe, hamimelon and pineapple canned from slices) and 2.6 (dried / baked) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** none: gathered (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Bayberry | `fruitsdelight:bayberry` | ok | ok | - | yes / yes | Supp. jar | - |
| Bloomberry | `biomancy:bloomberry` | - | **no** | - | no row / no | - | - |
| Blueberry | `fruitsdelight:blueberry` | ok | ok | - | yes / yes | Supp. jar | - |
| Cherry | `vinery:cherry` | ok | ok | - | yes / yes | Supp. jar | - |
| Cranberry | `fruitsdelight:cranberry` | ok | ok | - | yes / yes | Supp. jar | - |
| Glow Berries | `minecraft:glow_berries` | ok | ok | - | yes / yes | coaster, Supp. jar | Fan (haunting), Mana Pool |
| Hawberry | `fruitsdelight:hawberry` | ok | ok | - | yes / yes | Supp. jar | - |
| Lychee | `fruitsdelight:lychee` | ok | **no** | - | yes / yes | - | - |
| Mulberry | `upgrade_aquatic:mulberry` | ok | ok | - | yes / yes | Supp. jar | Crafting |
| Raspberry | `hearthandharvest:raspberry` | - | ok | - | no row / no | Supp. jar | - |
| Red Grape | `vinery:red_grape` | ok | ok | - | no / no | Supp. jar | - |
| Red Jungle Grapes | `vinery:jungle_grapes_red` | ok | ok | - | no / no | Supp. jar | - |
| Red Savanna Grapes | `vinery:savanna_grapes_red` | ok | ok | - | no / no | Supp. jar | - |
| Red Taiga Grapes | `vinery:taiga_grapes_red` | ok | ok | - | no / no | Supp. jar | - |
| Salmonberries | `delightful:salmonberries` | ok | ok | - | yes / yes | Supp. jar | - |
| Strawberries | `neapolitan:strawberries` | ok | ok | - | yes / yes | Supp. jar | - |
| Sweet Berries | `minecraft:sweet_berries` | ok | ok | - | yes / yes | coaster, Supp. jar | Mana Pool |
| White Grape | `vinery:white_grape` | ok | ok | - | no / no | Supp. jar | - |
| White Jungle Grapes | `vinery:jungle_grapes_white` | ok | ok | - | no / no | Supp. jar | - |
| White Savanna Grapes | `vinery:savanna_grapes_white` | ok | ok | - | no / no | Supp. jar | - |
| White Strawberries | `neapolitan:white_strawberries` | ok | ok | - | yes / yes | Supp. jar | Fan (haunting) |
| White Taiga Grapes | `vinery:taiga_grapes_white` | ok | ok | - | no / no | Supp. jar | - |

#### Nut (`fruit/nut`)

- R1 (Cannable): **Rule:** Per item, can parity 2.2, but the additive is salt (or bone broth), not sugar, honey or vinegar ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** none: gathered (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Acorn | `delightful:acorn` | ok | **no** | - | no / no | - | - |
| Peanut | `vintagedelight:peanut` | ok | **no** | - | no / no | - | Cutting Board, Slice and Dice |

#### Fruit slice (`fruit/slice`)

- R1 (Cannable): **Rule:** Per item, can parity 2.2 (raw: Fruit Meal 5/3 x 3 servings, + sugar, honey or vinegar; pumpkin, melon, cantaloupe, hamimelon and pineapple canned from slices) and 2.6 (dried / baked) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Cutting Board: whole fruit -> slices (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Cantaloupe Slice | `delightful:cantaloupe_slice` | ok | **no** | ok | yes / yes | - | Crafting, Cutting Board, Mechanical Saw, Slice and Dice |
| Durian Flesh | `fruitsdelight:durian_flesh` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Lemon Slice | `fruitsdelight:lemon_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Mechanical Saw, Slice and Dice |
| Melon Slice | `minecraft:melon_slice` | ok | ok | ok | yes / yes | coaster | Crafting, Cutting Board, Metal Press, Slice and Dice |
| Orange Slice | `fruitsdelight:orange_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Mechanical Saw, Slice and Dice |
| Pineapple Slice | `fruitsdelight:pineapple_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Mechanical Saw, Slice and Dice |
| Pumpkin Slice | `farmersdelight:pumpkin_slice` | ok | ok | ok | yes / yes | coaster | Crafting, Cutting Board, Metal Press, Slice and Dice |

#### Dried or baked fruit (`fruit/cooked`)

- R1 (Cannable): **Rule:** Per item, can parity 2.2 (raw: Fruit Meal 5/3 x 3 servings, + sugar, honey or vinegar; pumpkin, melon, cantaloupe, hamimelon and pineapple canned from slices) and 2.6 (dried / baked) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: whole fruit (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Baked Apple | `hearthandharvest:baked_apple` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Smoker |
| Baked Durian | `fruitsdelight:baked_durian` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Smoker |
| Baked Pear | `fruitsdelight:baked_pear` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Smoker |
| Dried Banana | `neapolitan:dried_banana` | ok | ok | ok | yes / yes | Supp. jar | Campfire / Skillet, Furnace, Mixer, Smoker |
| Dried Persimmon | `fruitsdelight:dried_persimmon` | ok | ok | ok | yes / yes | Supp. jar | Campfire / Skillet, Furnace, Smoker |
| Raisins | `hearthandharvest:raisins` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Smoker |
| Roasted Acorn | `delightful:roasted_acorn` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Smoker |
| Roasted Peanut | `vintagedelight:roasted_peanut` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Smoker |

#### Vegetable (`veggie`)

No direct members; see the subfamilies.

#### Raw vegetable (`veggie/raw`)

- R1 (Cannable): **Rule:** Per item, can parity 2.1 (raw: Baked Potato meal 5/6 x 2, + salt, broth or vinegar) and 2.6 (cooked: x2 x 4 servings, 6 or 5 + salt) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** none: harvested (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Beetroot | `minecraft:beetroot` | ok | ok | - | yes / yes | coaster | - |
| Black Bell Pepper | `rusticdelight:bell_pepper_black` | ok | **no** | - | yes / yes | - | - |
| Black Bell Pepper Roll | `rusticdelight:bell_pepper_roll_black` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Blue Bell Pepper | `rusticdelight:bell_pepper_blue` | ok | **no** | - | yes / yes | - | - |
| Blue Bell Pepper Roll | `rusticdelight:bell_pepper_roll_blue` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Broccoli | `veggiesdelight:broccoli` | ok | **no** | - | yes / yes | - | - |
| Cabbage | `farmersdelight:cabbage` | ok | ok | - | yes / yes | coaster | Crafting, Mixer |
| Cactus Flesh | `delightful:cactus_flesh` | ok | **no** | - | yes / yes | - | Cutting Board, Slice and Dice |
| Carrot | `minecraft:carrot` | ok | ok | - | yes / yes | coaster | Cutting Board, Mana Pool, Slice and Dice |
| Cauliflower | `veggiesdelight:cauliflower` | ok | **no** | - | yes / yes | - | - |
| Cave Carrot | `miners_delight:cave_carrot` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Chorus Fruit Grain | `ends_delight:chorus_fruit_grain` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Chorus Succulent | `ends_delight:chorus_succulent` | - | **no** | - | no row / no | - | - |
| Cleaned Inky Cap | `fungidelight:cleaned_cap` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Corn | `corn_delight:corn` | ok | **no** | - | yes / yes | - | - |
| Corn Kernel | `corn_delight:corn_seeds` | ok | **no** | - | no / no | - | Crafting, Crushing Wheels, Cutting Board, IE Crusher, Millstone, Slice and Dice |
| Cucumber | `vintagedelight:cucumber` | ok | **no** | - | yes / yes | - | - |
| Dandelion Leaf | `veggiesdelight:dandelion_leaf` | ok | **no** | - | no / no | - | Cutting Board, Millstone, Mixer, Slice and Dice |
| Garlic Clove | `veggiesdelight:garlic_clove` | ok | **no** | - | no / no | - | Crafting, Cutting Board, IE Crusher, Millstone, Mixer, Slice and Dice |
| Ghost Pepper | `vintagedelight:ghost_pepper` | ok | **no** | - | yes / yes | - | - |
| Gongylidia | `alexsmobs:gongylidia` | ok | **no** | - | yes / yes | - | - |
| Green Bell Pepper | `rusticdelight:bell_pepper_green` | ok | **no** | - | yes / yes | - | - |
| Green Bell Pepper Roll | `rusticdelight:bell_pepper_roll_green` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Mint Leaves | `neapolitan:mint_leaves` | ok | **no** | - | no / no | - | - |
| Mixed Seeds | `vintagedelight:mixed_seeds` | - | **no** | - | no row / no | - | - |
| Netherite Lunchbox | `creativedelight:netherite_lunchbox` | - | **no** | - | no row / no | - | creativedelight:lunchbox_skin, creativedelight:lunchbox_upgrade |
| Oat Seeds | `vintagedelight:oat_seeds` | - | **no** | - | no row / no | - | Cutting Board, Millstone, Slice and Dice |
| Onion | `farmersdelight:onion` | ok | ok | - | yes / yes | coaster | Cutting Board, Mixer, Slice and Dice |
| Orange Bell Pepper | `rusticdelight:bell_pepper_orange` | ok | **no** | - | yes / yes | - | - |
| Orange Bell Pepper Roll | `rusticdelight:bell_pepper_roll_orange` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Pink Bell Pepper | `rusticdelight:bell_pepper_pink` | ok | **no** | - | yes / yes | - | Cutting Board, Slice and Dice |
| Pink Bell Pepper Roll | `rusticdelight:bell_pepper_roll_pink` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Potato | `minecraft:potato` | ok | ok | - | yes / yes | coaster | Cutting Board, Mana Pool, Slice and Dice |
| Pumpkin Seeds | `minecraft:pumpkin_seeds` | - | **no** | - | no row / no | - | Crafting, Mana Pool |
| Purple Bell Pepper | `rusticdelight:bell_pepper_purple` | ok | **no** | - | yes / yes | - | Cutting Board, Slice and Dice |
| Purple Bell Pepper Roll | `rusticdelight:bell_pepper_roll_purple` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Raw Oats | `vintagedelight:raw_oats` | ok | **no** | - | no / no | - | Cutting Board, IE Crusher, Millstone, Slice and Dice |
| Raw Veggie Patty | `veggiesdelight:raw_vegetarian_patty` | ok | **no** | - | no / no | - | Crafting, Cutting Board, Slice and Dice |
| Red Bell Pepper | `rusticdelight:bell_pepper_red` | ok | **no** | - | yes / yes | - | Cutting Board, Slice and Dice |
| Red Bell Pepper Roll | `rusticdelight:bell_pepper_roll_red` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Sea Grape | `oceanic_delight:sea_grape` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Sunflower Seeds | `hearthandharvest:sunflower_seeds` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Sweet Potato | `veggiesdelight:sweet_potato` | ok | **no** | - | yes / yes | - | Cutting Board, Slice and Dice |
| Tomato | `farmersdelight:tomato` | ok | ok | - | yes / yes | coaster | Cutting Board, Mixer, Slice and Dice |
| Truffle | `fungidelight:truffle` | ok | **no** | - | yes / yes | - | - |
| Turnip | `veggiesdelight:turnip` | ok | **no** | - | yes / yes | - | - |
| White Bell Pepper | `rusticdelight:bell_pepper_white` | ok | **no** | - | yes / yes | - | - |
| White Bell Pepper Roll | `rusticdelight:bell_pepper_roll_white` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Yellow Bell Pepper | `rusticdelight:bell_pepper_yellow` | ok | **no** | - | yes / yes | - | - |
| Yellow Bell Pepper Roll | `rusticdelight:bell_pepper_roll_yellow` | **no** | **no** | - | yes / no | - | Crafting, Sequenced assembly |
| Zucchini | `veggiesdelight:zucchini` | ok | **no** | - | yes / yes | - | Cutting Board, Slice and Dice |

#### Cut vegetable (`veggie/raw_cut`)

- R1 (Cannable): **Rule:** Per item, can parity 2.1 (raw: Baked Potato meal 5/6 x 2, + salt, broth or vinegar) and 2.6 (cooked: x2 x 4 servings, 6 or 5 + salt) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Cutting Board: whole vegetable -> pieces (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Black Bell Pepper Slice | `rusticdelight:bell_pepper_slice_black` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Blue Bell Pepper Slice | `rusticdelight:bell_pepper_slice_blue` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Cabbage Leaf | `farmersdelight:cabbage_leaf` | ok | **no** | **no** | yes / yes | - | Mixer |
| Cauliflower Floret | `veggiesdelight:cauliflower_floret` | ok | **no** | ok | yes / yes | - | Crafting, Cutting Board, Mixer, Slice and Dice |
| Green Bell Pepper Slice | `rusticdelight:bell_pepper_slice_green` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Orange Bell Pepper Slice | `rusticdelight:bell_pepper_slice_orange` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Pink Bell Pepper Slice | `rusticdelight:bell_pepper_slice_pink` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Potato Slices | `rusticdelight:potato_slices` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Purple Bell Pepper Slice | `rusticdelight:bell_pepper_slice_purple` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Red Bell Pepper Slice | `rusticdelight:bell_pepper_slice_red` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Sea Pickle Slices | `oceanic_delight:sea_pickle_slices` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Slice of Baklava | `delightful:baklava_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Sliced Sweet Potato | `creativedelight:sliced_sweet_potato` | **no** | **no** | ok | no row / yes | - | Cutting Board, Slice and Dice |
| Truffle Slice | `fungidelight:truffle_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| White Bell Pepper Slice | `rusticdelight:bell_pepper_slice_white` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Yellow Bell Pepper Slice | `rusticdelight:bell_pepper_slice_yellow` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Zucchini Slice | `veggiesdelight:zucchini_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |

#### Cooked vegetable (`veggie/cooked`)

- R1 (Cannable): **Rule:** Per item, can parity 2.1 (raw: Baked Potato meal 5/6 x 2, + salt, broth or vinegar) and 2.6 (cooked: x2 x 4 servings, 6 or 5 + salt) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: the raw vegetable; boiled ones in the Cooking Pot (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Baked Cave Carrot | `miners_delight:baked_cave_carrot` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Baked Potato | `minecraft:baked_potato` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Baked Sweet Potato | `veggiesdelight:baked_sweet_potato` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Boiled Blue Pickerelweed | `upgrade_aquatic:boiled_blue_pickerelweed` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Boiled Corn | `corn_delight:boiled_corn` | ok | **no** | ok | yes / yes | - | Cooking Pot, Mixer |
| Boiled Purple Pickerelweed | `upgrade_aquatic:boiled_purple_pickerelweed` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cactus Steak | `delightful:cactus_steak` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Inky Cap | `fungidelight:cooked_cleaned_cap` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Veggie Patty | `veggiesdelight:cooked_vegetarian_patty` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Dried Kelp | `minecraft:dried_kelp` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Crushing Wheels, Furnace, Mixer, Smoker |
| Grilled Corn | `corn_delight:grilled_corn` | ok | ok | ok | yes / yes | Food Plate | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Adzuki Beans | `neapolitan:roasted_adzuki_beans` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Black Bell Pepper | `rusticdelight:roasted_bell_pepper_black` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Blue Bell Pepper | `rusticdelight:roasted_bell_pepper_blue` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Green Bell Pepper | `rusticdelight:roasted_bell_pepper_green` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Orange Bell Pepper | `rusticdelight:roasted_bell_pepper_orange` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Pink Bell Pepper | `rusticdelight:roasted_bell_pepper_pink` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Purple Bell Pepper | `rusticdelight:roasted_bell_pepper_purple` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Red Bell Pepper | `rusticdelight:roasted_bell_pepper_red` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted White Bell Pepper | `rusticdelight:roasted_bell_pepper_white` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Yellow Bell Pepper | `rusticdelight:roasted_bell_pepper_yellow` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Zucchini | `veggiesdelight:roasted_zucchini` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |

#### Cooked cut vegetable (`veggie/cooked_cut`)

- R1 (Cannable): **Rule:** Per item, can parity 2.1 (raw: Baked Potato meal 5/6 x 2, + salt, broth or vinegar) and 2.6 (cooked: x2 x 4 servings, 6 or 5 + salt) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: the cut piece, or Cutting Board: the cooked whole (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Baked Potato Slices | `rusticdelight:baked_potato_slices` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cave Carrot Patty | `miners_delight:vegan_patty` | - | **no** | ok | no row / no | - | Cutting Board, Mixer, Slice and Dice |
| Roasted Black Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_black` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Blue Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_blue` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Cauliflower Floret | `veggiesdelight:roasted_cauliflower_floret` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Garlic Clove | `veggiesdelight:roasted_garlic_clove` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Roasted Green Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_green` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Orange Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_orange` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Pink Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_pink` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Purple Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_purple` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Red Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_red` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted White Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_white` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Yellow Bell Pepper Slice | `rusticdelight:roasted_bell_pepper_slice_yellow` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |

#### Meat (`meat`)

No direct members; see the subfamilies.

#### Raw meat (`meat/raw`)

- R1 (Cannable): **Rule:** Per item, can parity 2.3 (raw: Meat Meal 5/3 x 4) and 2.7 (cooked: x2 x 3, 5 or 4 + broth; patties, bacon and exotic meats not canned) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** none: dropped (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Arthropod | `miners_delight:arthropod` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Bat Wing | `miners_delight:bat_wing` | - | **no** | - | no row / no | - | Mixer |
| Bile Gland | `biomancy:mob_gland` | - | **no** | - | no row / no | - | - |
| Bone Marrow | `biomancy:mob_marrow` | - | **no** | - | no row / no | - | - |
| Cat Food | `creativedelight:cat_food` | - | **no** | - | no row / no | - | Cooking Pot, Crafting, Mixer |
| Dragon Leg | `ends_delight:dragon_leg` | - | **no** | - | no row / no | - | - |
| Enderman Gristle | `ends_delight:enderman_gristle` | - | **no** | - | no row / no | - | - |
| Ham | `farmersdelight:ham` | ok | **no** | - | no / no | - | - |
| Hoglin Loin | `nethersdelight:hoglin_loin` | ok | **no** | - | no / no | - | Crushing Wheels, Millstone |
| Kangaroo Meat | `alexsmobs:kangaroo_meat` | ok | **no** | - | no / no | - | - |
| Mite Crust | `endersdelight:mite_crust` | ok | **no** | - | no / no | - | - |
| Raw Beef | `minecraft:beef` | ok | ok | - | yes / yes | coaster | Cutting Board, Slice and Dice |
| Raw Bison | `alexsdelight:raw_bison` | ok | **no** | - | no / no | - | - |
| Raw Bunfungus | `alexsdelight:raw_bunfungus` | ok | **no** | - | no / no | - | - |
| Raw Chicken | `minecraft:chicken` | ok | ok | - | yes / yes | coaster | Cutting Board, Slice and Dice |
| Raw Dragon Meat | `ends_delight:raw_dragon_meat` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Raw Duck | `untitledduckmod:raw_duck` | ok | **no** | - | no / no | - | - |
| Raw Ender Sausage | `ends_delight:raw_ender_sausage` | - | **no** | - | no row / no | - | Crafting |
| Raw Goose | `untitledduckmod:raw_goose` | ok | **no** | - | no / no | - | - |
| Raw Moose Ribs | `alexsmobs:moose_ribs` | ok | **no** | - | no / no | - | - |
| Raw Mutton | `minecraft:mutton` | ok | ok | - | yes / yes | coaster | Cutting Board, Slice and Dice |
| Raw Porkchop | `minecraft:porkchop` | ok | ok | - | yes / yes | coaster | Cutting Board, Slice and Dice |
| Raw Rabbit | `minecraft:rabbit` | ok | ok | - | yes / yes | coaster | Cutting Board, Slice and Dice |
| Raw Rack of Mutton | `largemeals:raw_mutton_rack` | - | **no** | - | no row / no | - | - |
| Raw Sausage | `hearthandharvest:raw_sausage` | - | **no** | - | no row / no | - | Crafting |
| Silverfish Eggs | `miners_delight:silverfish_eggs` | - | **no** | - | no row / no | - | - |
| Spider Leg | `miners_delight:spider_leg` | - | **no** | - | no row / no | - | Crushing Wheels, Millstone |

#### Raw cut meat (`meat/raw_cut`)

- R1 (Cannable): **Rule:** Per item, can parity 2.3 (raw: Meat Meal 5/3 x 4) and 2.7 (cooked: x2 x 3, 5 or 4 + broth; patties, bacon and exotic meats not canned) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Cutting Board: raw cut -> pieces; a seasoned cut is crafted from its raw meat (mint chops); a mob drop is dropped (hoglin ear, strider slice) (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Bison Mince | `alexsdelight:bison_mince` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Flesh Slice | `flesh_that_hates:flesh` | - | **no** | ok | no row / no | - | Cutting Board, Mechanical Saw, Slice and Dice, biomancy:decomposing |
| Ground Strider | `nethersdelight:ground_strider` | ok | **no** | ok | no / no | - | Cutting Board, Mixer, Slice and Dice |
| Hoglin Ear | `nethersdelight:hoglin_ear` | ok | **no** | ok | no / no | - | Crushing Wheels, Millstone |
| Kangaroo Shank | `alexsdelight:kangaroo_shank` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Loose Moose Rib | `alexsdelight:loose_moose_rib` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Minced Beef | `farmersdelight:minced_beef` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Bacon | `farmersdelight:bacon` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Bunfungus Drumstick | `alexsdelight:raw_bunfungus_drumstick` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Raw Chicken Cuts | `farmersdelight:chicken_cuts` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Dragon Meat Cuts | `ends_delight:raw_dragon_meat_cuts` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Raw Duck Fillet | `abnormals_delight:duck_fillet` | ok | **no** | ok | no / no | - | Cutting Board, Slice and Dice |
| Raw Mint Chops | `neapolitan:mint_chops` | ok | **no** | ok | no / no | - | Crafting |
| Raw Mutton Chops | `farmersdelight:mutton_chops` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Strider Slice | `nethersdelight:strider_slice` | ok | **no** | ok | no / no | - | Mixer |

#### Cooked meat (`meat/cooked`)

- R1 (Cannable): **Rule:** Per item, can parity 2.3 (raw: Meat Meal 5/3 x 4) and 2.7 (cooked: x2 x 3, 5 or 4 + broth; patties, bacon and exotic meats not canned) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: the raw cut; cured, smoked, dried or glazed cuts keep their own station (Keg, Smoker, Spout, a craft) (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Baked Spider Leg | `miners_delight:baked_spider_leg` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Arthropod | `miners_delight:cooked_arthropod` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Bison | `alexsdelight:cooked_bison` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Bunfungus | `alexsdelight:cooked_bunfungus` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Centipede Leg | `alexsdelight:cooked_centipede_leg` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Chicken | `minecraft:cooked_chicken` | ok | ok | ok | yes / yes | coaster | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Duck | `untitledduckmod:cooked_duck` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Goose | `untitledduckmod:cooked_goose` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Kangaroo Meat | `alexsmobs:cooked_kangaroo_meat` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Moose Ribs | `alexsmobs:cooked_moose_ribs` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Mutton | `minecraft:cooked_mutton` | ok | ok | ok | yes / yes | coaster | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Porkchop | `minecraft:cooked_porkchop` | ok | ok | ok | yes / yes | coaster | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Rabbit | `minecraft:cooked_rabbit` | ok | ok | ok | yes / yes | coaster | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Rack of Mutton | `largemeals:cooked_mutton_rack` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Sausage | `hearthandharvest:cooked_sausage` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Ender Sausage | `ends_delight:ender_sausage` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Hoglin Sirloin | `nethersdelight:hoglin_sirloin` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Honey Glazed Porkchop | `buzzier_bees:glazed_porkchop` | ok | **no** | ok | yes / yes | - | Cooking Pot, Crafting, Mixer, Spout |
| Jerky | `brewinandchewin:jerky` | ok | **no** | ok | yes / yes | - | Keg, Mixer |
| Maple Glazed Bacon | `abnormals_delight:maple_glazed_bacon` | ok | **no** | ok | yes / yes | - | Crafting, Mixer |
| Roasted Dragon Meat | `ends_delight:roasted_dragon_meat` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Shulker Meat | `ends_delight:roasted_shulker_meat` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Smoked Bat Wing | `miners_delight:smoked_bat_wing` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Smoked Dragon Leg | `ends_delight:smoked_dragon_leg` | - | **no** | ok | no row / no | - | Mixer, Smoker |
| Smoked Ham | `farmersdelight:smoked_ham` | ok | **no** | ok | no / no | - | Mixer, Smoker |
| Steak | `minecraft:cooked_beef` | ok | ok | ok | yes / yes | coaster | Campfire / Skillet, Furnace, Mixer, Smoker |
| Sweet Berry Meatballs | `berry_good:sweet_berry_meatballs` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |

#### Cooked cut meat (`meat/cooked_cut`)

- R1 (Cannable): **Rule:** Per item, can parity 2.3 (raw: Meat Meal 5/3 x 4) and 2.7 (cooked: x2 x 3, 5 or 4 + broth; patties, bacon and exotic meats not canned) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: the raw piece (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Beef Patty | `farmersdelight:beef_patty` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Bison Patty | `alexsdelight:bison_patty` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Bacon | `farmersdelight:cooked_bacon` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Bunfungus Drumstick | `alexsdelight:cooked_bunfungus_drumstick` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Chicken Cuts | `farmersdelight:cooked_chicken_cuts` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Duck Fillet | `abnormals_delight:cooked_duck_fillet` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Flesh Slice | `flesh_that_hates:cooked_flesh` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Smoker |
| Cooked Kangaroo Shank | `alexsdelight:cooked_kangaroo_shank` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Loose Moose Rib | `alexsdelight:cooked_loose_moose_rib` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Mint Chops | `neapolitan:cooked_mint_chops` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Mutton Chops | `farmersdelight:cooked_mutton_chops` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Dragon Meat Cuts | `ends_delight:roasted_dragon_meat_cuts` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Roasted Shulker Meat Slice | `ends_delight:roasted_shulker_meat_slice` | - | **no** | ok | no row / no | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |

#### Fish and seafood (`fish`)

No direct members; see the subfamilies.

#### Raw fish (`fish/raw`)

- R1 (Cannable): **Rule:** Per item, can parity 2.4 (raw: Fish Meal 4/2 x 4; slices share the whole fish's count) and 2.8 (cooked: x2 x 3, from the cut) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** none: caught (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Ancient Fish Eggs | `oceanic_delight:ancient_fish_eggs` | - | **no** | - | no row / no | - | - |
| Blobfish | `alexsmobs:blobfish` | ok | **no** | - | yes / yes | - | - |
| Caviar | `oceanic_delight:salmon_eggs` | **no** | **no** | - | no row / yes | - | - |
| Cosmic Cod | `alexsmobs:cosmic_cod` | ok | **no** | - | no / no | - | - |
| Elder Guardian Eye | `oceanic_delight:elder_guardian_eye` | - | **no** | - | no row / no | - | - |
| Flying Fish | `alexsmobs:flying_fish` | ok | **no** | - | yes / yes | - | - |
| Glow Squid | `miners_delight:glow_squid` | - | **no** | - | no row / no | - | Mixer |
| Glowing Calamari | `creativedelight:glowing_calamari` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Lobster Tail | `alexsmobs:lobster_tail` | ok | **no** | - | yes / yes | - | - |
| Raw Calamari | `rusticdelight:calamari` | ok | **no** | - | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Catfish | `alexsmobs:raw_catfish` | ok | **no** | - | yes / yes | - | - |
| Raw Cod | `minecraft:cod` | ok | ok | - | yes / yes | coaster | Mana Pool |
| Raw Crab Leg | `quark:crab_leg` | ok | **no** | - | yes / yes | - | - |
| Raw Lionfish | `upgrade_aquatic:lionfish` | ok | **no** | - | yes / yes | - | - |
| Raw Perch | `upgrade_aquatic:perch` | ok | **no** | - | yes / yes | - | - |
| Raw Pike | `upgrade_aquatic:pike` | ok | **no** | - | yes / yes | - | - |
| Raw Salmon | `minecraft:salmon` | ok | ok | - | yes / yes | coaster | Mana Pool |
| Shrimp | `oceanic_delight:shrimp` | **no** | **no** | - | no row / yes | - | - |
| Shulker Mollusk | `endersdelight:shulker_mollusk` | ok | **no** | - | yes / yes | - | - |
| Slab of Elder Guardian | `oceansdelight:elder_guardian_slab` | - | **no** | - | no row / no | - | - |
| Squid | `miners_delight:squid` | - | **no** | - | no row / no | - | Mixer |
| Tropical Fish | `minecraft:tropical_fish` | ok | ok | - | yes / yes | coaster | Mana Pool |

#### Raw cut fish (`fish/raw_cut`)

- R1 (Cannable): **Rule:** Per item, can parity 2.4 (raw: Fish Meal 4/2 x 4; slices share the whole fish's count) and 2.8 (cooked: x2 x 3, from the cut) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Cutting Board: whole fish -> slices (salmon, cod, catfish 6); a mob drop is dropped (guardian fillet, squid tentacles) ([recipes_cooking.md](recipes_cooking.md) 2.1; owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Fugu Slice | `oceansdelight:fugu_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Glowing Calamari Slice | `creativedelight:glowing_calamari_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Guardian Fillet | `hostiledelight:guardianfillet` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Raw Calamari Slice | `rusticdelight:calamari_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Catfish Slice | `alexsdelight:raw_catfish_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Cod Slice | `farmersdelight:cod_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Perch Slice | `abnormals_delight:perch_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Pike Slice | `abnormals_delight:pike_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Raw Salmon Slice | `farmersdelight:salmon_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Shrimp Slices | `oceanic_delight:shrimp_slices` | **no** | **no** | ok | no row / yes | - | Cutting Board, Slice and Dice |
| Shulker Filet | `endersdelight:shulker_filet` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Slice of Elder Guardian | `oceansdelight:elder_guardian_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |

#### Cooked fish (`fish/cooked`)

- R1 (Cannable): **Rule:** Per item, can parity 2.4 (raw: Fish Meal 4/2 x 4; slices share the whole fish's count) and 2.8 (cooked: x2 x 3, from the cut) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: the raw fish; cured or fermented fish keeps its own station (Keg, Fermenting Jar) (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Baked Squid | `miners_delight:baked_squid` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Calamari | `rusticdelight:cooked_calamari` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Catfish | `alexsmobs:cooked_catfish` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Cod | `minecraft:cooked_cod` | ok | ok | ok | yes / yes | coaster | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Crab Leg | `quark:cooked_crab_leg` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Lionfish | `upgrade_aquatic:cooked_lionfish` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Lobster Tail | `alexsmobs:cooked_lobster_tail` | ok | **no** | ok | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Perch | `upgrade_aquatic:cooked_perch` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Pike | `upgrade_aquatic:cooked_pike` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Salmon | `minecraft:cooked_salmon` | ok | ok | ok | yes / yes | coaster | Campfire / Skillet, Furnace, Mixer, Smoker |
| Fried Fish | `rusticdelight:fried_fish` | - | **no** | **no** | no row / no | - | Cooking Pot, Mixer |
| Surströmming | `vintagedelight:surstromming` | ok | **no** | ok | yes / yes | - | Mixer, vintagedelight:fermenting |

#### Cooked cut fish (`fish/cooked_cut`)

- R1 (Cannable): **Rule:** Per item, can parity 2.4 (raw: Fish Meal 4/2 x 4; slices share the whole fish's count) and 2.8 (cooked: x2 x 3, from the cut) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: the raw slice (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Cooked Calamari Slice | `rusticdelight:cooked_calamari_slice` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Catfish Slice | `alexsdelight:cooked_catfish_slice` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Cod Slice | `farmersdelight:cooked_cod_slice` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Guardian Fillet | `hostiledelight:cookedguardianfillet` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Cooked Perch Slice | `abnormals_delight:cooked_perch_slice` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Pike Slice | `abnormals_delight:cooked_pike_slice` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Salmon Slice | `farmersdelight:cooked_salmon_slice` | ok | **no** | ok | yes / yes | - | Campfire / Skillet, Cutting Board, Furnace, Mixer, Slice and Dice, Smoker |
| Cooked Slice of Elder Guardian | `oceansdelight:cooked_elder_guardian_slice` | - | **no** | ok | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |

#### Egg (`egg`)

No direct members; see the subfamilies.

#### Cooked egg (`egg/cooked`)

- R1 (Cannable): **Rule:** Never canned (precedent); per item, can parity 2.20 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Campfire / Skillet + Smoker + Furnace: one egg; scrambled eggs in the Cooking Pot; a cured egg (century egg) its own station (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Boiled Emu Egg | `alexsmobs:boiled_emu_egg` | ok | **no** | **no** | no / no | - | Campfire / Skillet, Mixer, Smoker |
| Century Egg | `vintagedelight:century_egg` | ok | **no** | ok | no / no | - | Mixer, vintagedelight:fermenting |
| Fried Dragon Egg | `ends_delight:fried_dragon_egg` | - | **no** | **no** | no row / no | - | Campfire / Skillet, Mixer, Smoker |
| Fried Egg | `farmersdelight:fried_egg` | ok | ok | **no** | no / no | coaster | Campfire / Skillet, Cooking Pot, Mixer, Smoker |
| Scrambled Eggs | `incubation:scrambled_eggs` | ok | **no** | ok | no / no | - | Cooking Pot, Crafting, Mixer |

#### Egg dish (`egg/dish`)

- R1 (Cannable): **Rule:** Never canned (precedent); per item, can parity 2.20 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Display Delight placed (Creative Common adds a placed block for each dish Display Delight has none for) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** Pot meal rule: Cooking Pot, plus a heatless `_manual_only` shapeless craft from cooked forms (one more main ingredient) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Bacon and Eggs | `farmersdelight:bacon_and_eggs` | ok | ok | - | no / no | DD placed | Crafting, Mixer, Sequenced assembly |
| Cauliflower Kuku | `veggiesdelight:cauliflower_kuku` | ok | ok | ok | no / no | DD placed | Cooking Pot, Crafting, Mixer |
| Dandelion Greens and Eggs | `veggiesdelight:dandelion_and_eggs` | ok | ok | - | no / no | DD placed | Crafting, Mixer |
| Diced Potatoes with Egg and Tomato | `moredelight:diced_potatoes_with_egg_and_tomato` | ok | ok | ok | no / no | DD placed | Cooking Pot, Crafting, Mixer |
| Inky Cap Scrambled Eggs | `fungidelight:inky_cap_scrambled_eggs` | - | ok | - | no row / no | DD placed | Crafting, Mixer |
| Omelet | `moredelight:omelette` | ok | ok | **no** | no / no | DD placed | Campfire / Skillet, Cooking Pot, Mixer, Smoker |
| Shakshouka | `veggiesdelight:shakshouka` | ok | ok | ok | no / no | DD placed | Cooking Pot, Crafting, Mixer |
| Shulker Omelette | `ends_delight:shulker_omelette` | - | ok | - | no row / no | DD placed | Campfire / Skillet, Mixer, Smoker |
| Vegetable Omelet | `brewinandchewin:vegetable_omelet` | ok | ok | ok | no / no | DD placed | Cooking Pot, Crafting, Mixer |

#### Dairy (`dairy`)

- R1 (Cannable): **Rule:** Cheese wedges, 4 per can in the Cooking Pot, x1.25 x 4 servings (can parity 2.20) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Placeable: at least on a coaster (every raw or cooked produce food, egg and cheese is in the coaster tag; one without its own coaster model is drawn flat) (owner 2026-10-25 (4.2 D1))
- R3 (Recipe shape by station): **Rule:** none: cut from a cheese wheel (owner 2026-10-25 (4.2 D1))

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Chalky Cheese Wedge | `creativedelight:red_mushroom_cheese_wedge` | **no** | **no** | - | no row / yes | - | Cutting Board, Slice and Dice |
| Cyan Cheese Wedge | `creativedelight:warped_cheese_wedge` | **no** | **no** | - | no row / yes | - | Cutting Board, Slice and Dice |
| Flaxen Cheese Wedge | `brewinandchewin:flaxen_cheese_wedge` | ok | ok | - | yes / yes | coaster | Cutting Board, Mixer, Slice and Dice |
| Goat Cheese Slice | `hearthandharvest:goat_cheese_slice` | **no** | **no** | - | no row / yes | - | Cutting Board, Slice and Dice |
| Scarlet Cheese Wedge | `brewinandchewin:scarlet_cheese_wedge` | ok | ok | - | yes / yes | coaster | Cutting Board, Mixer, Slice and Dice |

#### Bread (`bread`)

No direct members; see the subfamilies.

#### Loaf (`bread/loaf`)

- R1 (Cannable): **Rule:** x2 x 4 servings, 6 bread; slices, toast, tortilla and scones not canned (can parity 2.9) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: the dough ([plan_food_farming.md](plan_food_farming.md) 4.15 R1)
- R4 (Recipe shape by station): **Rule:** Every standard loaf (all but gingerbread) is cut into bread slices ([plan_food_farming.md](plan_food_farming.md) 4.15 R5)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Banana Bread | `neapolitan:banana_bread` | ok | **no** | **no** | ok | yes / yes | - | Mixer, Oven |
| Bread | `minecraft:bread` | ok | ok | - | ok | yes / yes | coaster | Campfire / Skillet, Crafting, Furnace, Mechanical Saw, Mixer, Oven, Smoker |
| Cantaloupe Bread | `delightful:cantaloupe_bread` | **no** | ok | **no** | ok | no row / yes | Food Plate | Crafting, Mixer, Oven |
| Cauliflower Bread | `veggiesdelight:cauliflower_bread` | ok | **no** | **no** | ok | yes / yes | - | Mixer, Oven |
| Cornbread | `corn_delight:cornbread` | ok | **no** | ok | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Garlic Bread | `veggiesdelight:garlic_bread` | ok | **no** | **no** | **no** | yes / yes | - | Crafting, Mixer, Oven |
| Gingerbread | `create_confectionery:gingerbread` | ok | **no** | ok | - | no / no | - | Campfire / Skillet, Furnace, Oven, Smoker |
| Nether Sourdough Loaf | `creativedelight:nether_sourdough_loaf` | **no** | **no** | ok | ok | no row / yes | - | Campfire / Skillet, Furnace, Oven, Smoker |
| Sourdough Bread | `pneumaticcraft:sourdough_bread` | ok | **no** | ok | ok | yes / yes | - | Campfire / Skillet, Furnace, Mixer, Oven, Smoker |

#### Bread slice (`bread/slice`)

- R1 (Cannable): **Rule:** x2 x 4 servings, 6 bread; slices, toast, tortilla and scones not canned (can parity 2.9) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cutting Board: the loaf -> slices; toast is a slice cooked in the Smoker, Furnace or Campfire ([plan_food_farming.md](plan_food_farming.md) 4.15 R5)
- R4 (Other (values, uses)): **Rule:** Every toast eats fast (16 ticks, like dried kelp); CD moredelight/toast.js ([more_delight.md](more_delight.md) 2.3)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Bread Slice | `moredelight:bread_slice` | ok | **no** | ok | - | no / no | - | Cutting Board, Mixer, Slice and Dice |
| Toast | `moredelight:toast` | ok | ok | ok | ok | no / no | Supp. jar | Campfire / Skillet, Furnace, Mixer, Smoker |

#### Flatbread (`bread/flat`)

- R1 (Cannable): **Rule:** x2 x 4 servings, 6 bread; slices, toast, tortilla and scones not canned (can parity 2.9) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Bread only: dough block smoked into a bread block, sawed or knifed into 16 bread ([recipes_cooking.md](recipes_cooking.md) 2.1)
- R4 (Recipe shape by station): **Rule:** Smoker + Furnace + Campfire: the dough ([plan_food_farming.md](plan_food_farming.md) 4.15 R1)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Tortilla | `corn_delight:tortilla` | ok | **no** | - | ok | no / no | - | Campfire / Skillet, Furnace, Smoker |

#### Baked goods (`baked`)

No direct members; see the subfamilies.

#### Misc baked (`baked/misc`)


| Member | Id |  | Can | Placeable | Stations |
|---|---|---|---|---|
| Adzuki Bun | `neapolitan:adzuki_bun` |  | yes / yes | - | Mixer, Oven |
| Apple Scone | `creativedelight:apple_scone` |  | no row / no | - | Oven |
| Blueberry Scone | `creativedelight:blueberry_scone` |  | no row / no | - | Oven |
| Cherry Scone | `creativedelight:cherry_scone` |  | no row / no | - | Oven |
| Cider Donut | `hearthandharvest:cider_donut` |  | no row / no | - | Oven |
| Cranberry Scone | `creativedelight:cranberry_scone` |  | no row / no | - | Oven |
| Croissant | `hearthandharvest:croissant` |  | no row / no | - | Oven |
| Glowing Bread | `hostiledelight:glowbread` |  | no row / no | - | Crafting, Oven |
| Honey Bread | `buzzier_bees:honey_bread` |  | yes / yes | - | Cooking Pot, Crafting, Mixer, Oven, Spout |
| Lemon Scone | `creativedelight:lemon_scone` |  | no row / no | - | Oven |
| Orange Scone | `creativedelight:orange_scone` |  | no row / no | - | Oven |
| Peach Scone | `creativedelight:peach_scone` |  | no row / no | - | Oven |
| Plain Donut | `creativedelight:plain_donut` |  | no row / no | - | Oven |
| Raspberry Scone | `hearthandharvest:raspberry_scone` |  | no row / no | - | Oven |
| Strange Eclair | `endersdelight:strange_eclair` |  | no / no | Food Plate | Oven |
| Strawberry Scones | `neapolitan:strawberry_scones` |  | no / no | - | Oven |
| Waffle | `hearthandharvest:waffle` |  | no row / no | own block | Cooking Pot, Mixer |

#### Kitchen ingredient (`ingredient`)

No direct members; see the subfamilies.

#### Dough and batter (`ingredient/dough`)

- R1 (Cannable): **Rule:** Per item, can parity 2.26 (Canned Dough: 8 dough, not edible; tomato sauce in the preserve section) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Pie crust: 3 flour + egg + milk, or 3 dough + milk, manual craft -> 3 ([oven.md](oven.md) 2.6)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Batter | `rusticdelight:batter` | ok | **no** | - | no / no | - | Cooking Pot, Mixer |
| Cake Base | `createaddition:cake_base` | - | **no** | - | no row / no | - | Crafting, Cutting Board, Slice and Dice |
| Cookie Dough | `creativedelight:cookie_dough` | - | **no** | - | no row / no | - | Crafting |
| Cornbread Batter | `corn_delight:cornbread_batter` | ok | **no** | - | no / no | - | Crafting, Mixer |
| Dough | `create:dough` | ok | **no** | - | yes / yes | - | Bottling Machine, Crafting, Fan (washing), Mixer |
| Gingerdough | `create_confectionery:gingerdough` | - | **no** | - | no row / no | - | Mixer |
| Nether Wart Sourdough | `farmersrespite:nether_wart_sourdough` | **no** | **no** | - | yes / no | - | Crafting, Mixer |
| Nut Dough | `delightful:nut_dough` | - | **no** | - | no row / no | - | Crafting |
| Oat Dough | `vintagedelight:oat_dough` | ok | **no** | - | no / no | - | Crafting |
| Pie Crust | `farmersdelight:pie_crust` | ok | **no** | ok | no / no | - | Crafting, Press + Basin |
| Potato Dough | `creativedelight:potato_dough` | - | **no** | - | no row / no | - | Crafting |
| Raw Tortilla | `corn_delight:tortilla_raw` | ok | **no** | - | no / no | - | Bottling Machine, Crafting, Fan (washing) |
| Sourdough | `pneumaticcraft:sourdough` | - | **no** | - | no row / no | - | Bottling Machine, Crafting, Mixer |
| Sweet Potato Dough | `veggiesdelight:sweet_potato_dough` | ok | **no** | - | no / no | - | Crafting |
| Uncooked Waffle | `create_factory:uncooked_waffle` | - | **no** | - | no row / no | - | Crafting, Cutting Board, Press, Slice and Dice |
| Veggie Dough | `vintagedelight:cucumber_dough` | ok | **no** | - | no / no | - | Crafting |

#### Sauce and fat (`ingredient/sauce`)

- R1 (Cannable): **Rule:** Per item, can parity 2.26 (Canned Dough: 8 dough, not edible; tomato sauce in the preserve section) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Pie crust: 3 flour + egg + milk, or 3 dough + milk, manual craft -> 3 ([oven.md](oven.md) 2.6)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Animal Fat | `delightful:animal_fat` | ok | **no** | - | no / no | - | Cutting Board, Slice and Dice |
| Apple Sauce Jar | `vintagedelight:apple_sauce_jar` | ok | ok | - | no / no | own block, coaster | Cooking Pot, Mixer |
| Blazing Sauce | `hostiledelight:ardentsauce` | - | **no** | - | no row / no | - | Cooking Pot, Mixer |
| Chorus Sauce | `ends_delight:chorus_sauce` | - | **no** | - | no row / no | - | Cooking Pot, Mixer |
| Cooking Oil | `rusticdelight:cooking_oil` | ok | **no** | - | no / no | - | Cooking Pot, Mixer, Spout |
| Fish Oil | `alexsmobs:fish_oil` | ok | ok | - | no / no | Supp. jar | Cooking Pot, Crafting, Mixer |
| Glowing Sauce | `hostiledelight:glowingsauce` | - | **no** | - | no row / no | - | Cooking Pot, Mixer |
| Tomato Sauce | `farmersdelight:tomato_sauce` | ok | ok | - | yes / yes | coaster, Supp. jar | Bottling Machine, Cooking Pot, Crafting, Mixer, Spout |

#### Other ingredient (`ingredient/other`)

- R1 (Cannable): **Rule:** Per item, can parity 2.26 (Canned Dough: 8 dough, not edible; tomato sauce in the preserve section) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Pie crust: 3 flour + egg + milk, or 3 dough + milk, manual craft -> 3 ([oven.md](oven.md) 2.6)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Apple Mash | `vinery:apple_mash` | ok | **no** | - | no / no | - | Apple Press |
| Chopped Clover | `delightful:chopped_clover` | ok | **no** | - | no / no | - | Mixer |
| Cooked Nether Wart | `roll_delight:cooked_nether_wart` | ok | **no** | - | yes / yes | - | Cooking Pot, Mixer |
| Cooked Rice | `farmersdelight:cooked_rice` | ok | ok | - | yes / yes | DD placed, coaster | Cooking Pot, Crafting, Mixer |
| Dried Vanilla Pods | `neapolitan:dried_vanilla_pods` | ok | **no** | - | no / no | - | Campfire / Skillet, Furnace, Smoker |
| Ender Cream | `hostiledelight:magicalbutter` | - | **no** | - | no row / no | - | Crafting |
| Ender Substance | `hostiledelight:endersubstance` | - | **no** | - | no row / no | - | Crafting |
| Gelatin | `hostiledelight:refinedgelatin` | - | **no** | - | no row / no | - | Cooking Pot, Mixer |
| Gnocchi | `veggiesdelight:potato_noodle` | ok | **no** | - | no / no | - | Cooking Pot, Cutting Board, Mixer, Slice and Dice |
| Golden Coffee Beans | `rusticdelight:golden_coffee_beans` | ok | **no** | - | no / no | - | Arc Furnace, Crafting, Mixer |
| Green Tea Leaves | `delightful:green_tea_leaf` | ok | **no** | - | no / no | - | - |
| Ice Cubes | `neapolitan:ice_cubes` | ok | **no** | - | no / no | - | Crafting, Crushing Wheels, Cutting Board, IE Crusher, Slice and Dice |
| Icicle | `immersive_weathering:icicle` | ok | **no** | - | no / no | - | - |
| Liquid Dragon Egg | `ends_delight:liquid_dragon_egg` | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Nut Mash | `vintagedelight:nut_mash_jar` | ok | ok | - | no / no | own block, coaster | Cooking Pot, Mixer |
| Nutrient Paste | `biomancy:nutrient_paste` | - | **no** | - | no row / no | - | Crafting, biomancy:digesting |
| Raw Pasta | `farmersdelight:raw_pasta` | ok | **no** | - | no / no | - | Cutting Board, Metal Press, Slice and Dice |
| Relish Jar | `vintagedelight:relish_jar` | ok | ok | - | no / no | own block, coaster | Cooking Pot, Mixer |
| Roasted Coffee Beans | `rusticdelight:roasted_coffee_beans` | ok | **no** | - | no / no | - | Campfire / Skillet, Furnace, Smoker |
| Shulker Omelette Mixture | `ends_delight:shulker_omelette_mixture` | - | **no** | - | no row / no | - | Crafting |
| Silme Syrup | `hostiledelight:silmesyrup` | - | **no** | - | no row / no | - | Cooking Pot, Crafting, Mixer |
| Sweet Berry Mince | `berry_good:sweet_berry_mince` | ok | **no** | - | no / no | - | Crafting |
| Tofu | `creativedelight:tofu` | - | **no** | - | no row / no | - | Cooking Pot, Mixer |
| Veggie Noodles | `vintagedelight:cucumber_noodles` | ok | **no** | - | no / no | - | Cutting Board, Slice and Dice |
| Vinegar Jar | `vintagedelight:vinegar_jar` | ok | ok | - | no / no | own block, coaster | vintagedelight:fermenting |

#### Preserve (`preserve`)

No direct members; see the subfamilies.

#### Jam (`preserve/jam`)

- R1 (Cannable): **Rule:** Jams and sauces not canned (precedent); preserve section x1 x 4 (tomato sauce); per item, can parity 2.21 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block, while sneaking (Fruits Delight jams) ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Rule:** Cooking Pot: fruit + sugar in a jar (Mixer mirrors it) ([plan_food_farming.md](plan_food_farming.md) 4.15 R16)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Ancient Fruit Jam Jar | `vintagedelight:ancient_fruit_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Apple Jam | `fruitsdelight:apple_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Banana Jam Jar | `vintagedelight:banana_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Bayberry Jam | `fruitsdelight:bayberry_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Blueberry Jam | `fruitsdelight:blueberry_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Bread with Jam | `fruitsdelight:jelly_bread` | ok | **no** | **no** | no / no | - | Crafting, Spout |
| Cantaloupe Jam | `fruitsdelight:hamimelon_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Cherry Jam Jar | `vintagedelight:cherry_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Chorus Jam | `fruitsdelight:chorus_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Cranberry Jam | `fruitsdelight:cranberry_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Durian Jam | `fruitsdelight:durian_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Fig Jam | `fruitsdelight:fig_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Glowberry Jam | `fruitsdelight:glowberry_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Green Grape Jam Jar | `vintagedelight:green_grape_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Hawberry Jam | `fruitsdelight:hawberry_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Kiwi Jam | `fruitsdelight:kiwi_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Lemon Jam | `fruitsdelight:lemon_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Lychee Jam | `fruitsdelight:lychee_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Mango Jam | `fruitsdelight:mango_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Mangosteen Jam | `fruitsdelight:mangosteen_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Melon Jam | `fruitsdelight:melon_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Mulberry Jam Jar | `vintagedelight:mulberry_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Orange Jam | `fruitsdelight:orange_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Peach Jam | `fruitsdelight:peach_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Pear Jam | `fruitsdelight:pear_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Pepper Jam Jar | `vintagedelight:pepper_jam_jar` | ok | - | ok | no / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Persimmon Jam | `fruitsdelight:persimmon_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Pineapple Jam | `fruitsdelight:pineapple_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |
| Raspberry Jam Jar | `vintagedelight:raspberry_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Red Grape Jam Jar | `vintagedelight:red_grape_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Salmonberry Jam Jar | `vintagedelight:salmonberry_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Strawberry Jam Jar | `vintagedelight:strawberry_jam_jar` | - | - | ok | no row / no | own block, coaster | Cooking Pot, Crafting, Mixer, Spout |
| Sweetberry Jam | `fruitsdelight:sweetberry_jelly` | ok | ok | ok | no / no | own block, sneak | Cooking Pot, Crafting, Mixer, Spout |

#### Spread (`preserve/spread`)

No direct members; see the subfamilies.

#### Pickle (`preserve/pickle`)

- R1 (Cannable): **Rule:** Jams and sauces not canned (precedent); preserve section x1 x 4 (tomato sauce); per item, can parity 2.21 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Planned:** Keg: vegetable + salt or brine, beside the present recipe ([plan_food_farming.md](plan_food_farming.md) 4.15 R17)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Fermented Garlic Honey | `veggiesdelight:fermented_garlic_honey` | ok | ok | **no** | no / no | Supp. jar | vintagedelight:fermenting |
| Kimchi | `vintagedelight:kimchi` | ok | **no** | **no** | yes / yes | - | vintagedelight:fermenting |
| Pickle | `vintagedelight:pickle` | ok | **no** | **no** | yes / yes | - | vintagedelight:fermenting |
| Pickled Beetroot | `vintagedelight:pickled_beetroot` | ok | **no** | **no** | yes / yes | - | vintagedelight:fermenting |
| Pickled Carrots | `hearthandharvest:pickled_carrots` | - | **no** | **no** | no row / no | - | vintagedelight:fermenting |
| Pickled Egg | `vintagedelight:pickled_egg` | ok | **no** | **no** | no / no | - | vintagedelight:fermenting |
| Pickled Garlic | `creativedelight:pickled_garlic` | - | **no** | **no** | no row / no | - | vintagedelight:fermenting |
| Pickled Onion | `vintagedelight:pickled_onion` | ok | **no** | **no** | yes / yes | - | vintagedelight:fermenting |
| Pickled Pepper | `vintagedelight:pickled_pepper` | ok | **no** | **no** | yes / yes | - | vintagedelight:fermenting |
| Pickled Potatoes | `hearthandharvest:pickled_potatoes` | - | **no** | **no** | no row / no | - | vintagedelight:fermenting |
| Pickled Sea Pickle | `creativedelight:pickled_sea_pickle` | **no** | **no** | **no** | no row / yes | - | vintagedelight:fermenting |

#### Jello (`jello`)

- R1 (Cannable): **Rule:** Desserts section x1.25 x 8, + sugar; per item, can parity 2.22 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Crafting: jam + gelatin in a bowl (Spout mirrors it) ([plan_food_farming.md](plan_food_farming.md) 4.15 R16)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Ancient Fruit Jello | `vintagedelight:ancient_fruit_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Apple Jello | `fruitsdelight:apple_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Banana Jello | `vintagedelight:banana_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Bayberry Jello | `fruitsdelight:bayberry_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Blueberry Jello | `fruitsdelight:blueberry_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Bucket of Sweet Gelatine | `quarkdelight:bucket_of_sweet_gelatine` | ok | **no** | **no** | no / no | - | Cooking Pot, Mixer |
| Cantaloupe Jello | `fruitsdelight:hamimelon_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Cherry Jello | `vintagedelight:cherry_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Chorus Jello | `fruitsdelight:chorus_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Cranberry Jello | `fruitsdelight:cranberry_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Durian Jello | `fruitsdelight:durian_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Fig Jello | `fruitsdelight:fig_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Glowberry Jello | `fruitsdelight:glowberry_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Green Grape Jello | `vintagedelight:green_grape_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Hawberry Jello | `fruitsdelight:hawberry_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Kiwi Jello | `fruitsdelight:kiwi_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Lemon Jello | `fruitsdelight:lemon_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Lychee Jello | `fruitsdelight:lychee_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Mango Jello | `fruitsdelight:mango_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Mangosteen Jello | `fruitsdelight:mangosteen_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Melon Jello | `fruitsdelight:melon_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Mulberry Jello | `vintagedelight:mulberry_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Orange Jello | `fruitsdelight:orange_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Peach Jello | `fruitsdelight:peach_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Pear Jello | `fruitsdelight:pear_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Pepper Jello | `vintagedelight:pepper_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Persimmon Jello | `fruitsdelight:persimmon_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Pineapple Jello | `fruitsdelight:pineapple_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Raspberry Jello | `vintagedelight:raspberry_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Red Grape Jello | `vintagedelight:red_grape_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Salmonberry Jello | `vintagedelight:salmonberry_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Strawberry Jello | `vintagedelight:strawberry_jello` | - | **no** | ok | no row / no | - | Crafting, Spout |
| Sweetberry Jello | `fruitsdelight:sweetberry_jello` | ok | **no** | ok | no / no | - | Crafting, Spout |

#### Pie (`pie`)

No direct members; see the subfamilies.

#### Sweet pie (`pie/sweet`)

No direct members; see the subfamilies.

#### Whole sweet pie (`pie/sweet/whole`)

- R1 (Cannable): **Rule:** 4 slices -> 1 filling can (4 slice-sized servings); crust + full can -> the whole pie; tart cans are pie fillings (can parity 2.13) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Rule:** Oven (pie tin): pie crust + 2 fruit + 2 sugar (honey allowed) ([oven.md](oven.md) 2.6)
- R4 (Recipe shape by station): **Rule:** Oven or Crafting: pie crust + a full can of its filling (all but durian, pineapple and End's chorus fruit pie: Ender's chorus pie owns the chorus filling can) ([oven.md](oven.md) 2.6)
- R5 (Recipe shape by station): **Rule:** No other recipe (every other mod's pie recipe removed) ([oven.md](oven.md) 2.6)
- R6 (Recipe shape by station): **Planned:** Sequenced assembly for every pie ([TODO](todo/todo.csv) baked-goods #4)

| Member | Id | R1 | R2 | R3 | R4 | R5 | R6 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|---|
| Apple Pie | `farmersdelight:apple_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Blueberry Pie | `delightful:blueberry_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Cherry Pie | `create_central_kitchen:cherry_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Chocolate Pie | `farmersdelight:chocolate_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Chorus Fruit Pie | `ends_delight:chorus_fruit_pie` | - | ok | ok | - | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Chorus Pie | `endersdelight:chorus_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Coffee Pie | `rusticdelight:coffee_cheesecake` | - | ok | ok | **no** | ok | **no** | no row / no | own block | Crafting, Oven |
| Grape Pie | `hearthandharvest:grape_pie` | - | ok | ok | **no** | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Mulberry Pie | `upgrade_aquatic:mulberry_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Nut Mash Pie | `hearthandharvest:peanut_butter_pie` | - | ok | ok | **no** | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Pumpkin Pie | `minecraft:pumpkin_pie` | - | ok | ok | ok | ok | ok | no row / yes | own block, Food Plate, coaster | Crafting, Oven, Sequenced assembly |
| Raspberry Pie | `hearthandharvest:raspberry_pie` | - | ok | ok | **no** | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Rose Hip Pie | `farmersrespite:rose_hip_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Salmonberry Pie | `delightful:salmonberry_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Sweet Berry Pie | `farmersdelight:sweet_berry_cheesecake` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |
| Sweet Potato Pie | `veggiesdelight:sweet_potato_pie` | - | ok | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |

#### Sweet pie slice (`pie/sweet/slice`)

- R1 (Cannable): **Rule:** 4 slices -> 1 filling can (4 slice-sized servings); crust + full can -> the whole pie; tart cans are pie fillings (can parity 2.13) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Chorus Pie Slice | `endersdelight:chorus_pie_slice` | ok | ok | ok | yes / yes | Small Food Plate | Cutting Board, Slice and Dice |
| Grape Pie Slice | `hearthandharvest:grape_pie_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Raspberry Pie Slice | `hearthandharvest:raspberry_pie_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Rose Hip Pie Slice | `farmersrespite:rose_hip_pie_slice` | ok | ok | ok | yes / yes | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Apple Pie | `farmersdelight:apple_pie_slice` | ok | ok | ok | yes / yes | Small Food Plate | Cutting Board, Metal Press, Slice and Dice |
| Slice of Blueberry Pie | `delightful:blueberry_pie_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Slice of Cherry Pie | `create_central_kitchen:cherry_pie_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Slice of Chocolate Pie | `farmersdelight:chocolate_pie_slice` | ok | ok | ok | yes / yes | Small Food Plate | Cutting Board, Metal Press, Slice and Dice |
| Slice of Chorus Fruit Pie | `ends_delight:chorus_fruit_pie_slice` | - | ok | ok | no row / no | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Coffee Pie | `rusticdelight:coffee_cheesecake_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Slice of Green Apple Pie | `delightful:green_apple_pie_slice` | **no** | **no** | **no** | yes / no | - | - |
| Slice of Mulberry Pie | `create_central_kitchen:mulberry_pie_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |
| Slice of Nut Mash Pie | `hearthandharvest:peanut_butter_pie_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Slice of Pumpkin Pie | `delightful:pumpkin_pie_slice` | ok | ok | ok | yes / yes | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Pumpkin Pie | `farmersdelight:pumpkin_pie_slice` | - | ok | **no** | no row / no | Small Food Plate | - |
| Slice of Salmonberry Pie | `delightful:salmonberry_pie_slice` | ok | ok | ok | yes / yes | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Sweet Berry Pie | `farmersdelight:sweet_berry_cheesecake_slice` | ok | ok | ok | yes / yes | Small Food Plate | Cutting Board, Metal Press, Slice and Dice |
| Sweet Potato Pie Slice | `veggiesdelight:sweet_potato_pie_slice` | ok | **no** | ok | yes / yes | - | Cutting Board, Slice and Dice |

#### Sweet tart and hand pie (`pie/sweet/small`)

- R1 (Cannable): **Rule:** 4 slices -> 1 filling can (4 slice-sized servings); crust + full can -> the whole pie; tart cans are pie fillings (can parity 2.13) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Tarts: Oven (baking sheet): fruit + pie crust + egg + sugar + milk -> 2 ([oven.md](oven.md) 2.6)
- R4 (Recipe shape by station): **Planned:** Every tart becomes a pie (renamed, retextured) ([TODO](todo/todo.csv) baked-goods #6)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Durian Pie | `fruitsdelight:durian_pie` | ok | **no** | - | - | yes / yes | - | Oven, Sequenced assembly |
| Fig Pie | `fruitsdelight:fig_tart` | ok | **no** | - | - | yes / yes | - | Cooking Pot, Mixer, Oven |
| Lemon Pie | `fruitsdelight:lemon_tart` | ok | **no** | - | - | yes / yes | - | Cooking Pot, Mixer, Oven |
| Pineapple Pie | `fruitsdelight:pineapple_pie` | ok | **no** | - | - | yes / yes | - | Oven, Sequenced assembly |

#### Savory pie (`pie/savory`)

No direct members; see the subfamilies.

#### Whole savory pie (`pie/savory/whole`)

- R1 (Cannable): **Rule:** 4 slices -> 1 filling can (4 slice-sized servings); crust + full can -> the whole pie; tart cans are pie fillings (can parity 2.13) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Rule:** Oven (pie tin): pie crust + its own filling; no filling can needed ([oven.md](oven.md) 2.6)
- R4 (Recipe shape by station): **Rule:** No other recipe (every other mod's pie recipe removed) ([oven.md](oven.md) 2.6)
- R5 (Recipe shape by station): **Planned:** Sequenced assembly for every pie ([TODO](todo/todo.csv) baked-goods #4)

| Member | Id | R1 | R2 | R3 | R4 | R5 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|
| Sponge Pie | `oceanic_delight:sponge_cake` | - | ok | ok | ok | **no** | no row / no | own block | Crafting, Oven |
| Truffle Pie | `create_central_kitchen:truffle_pie` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Sequenced assembly |

#### Savory pie slice (`pie/savory/slice`)

- R1 (Cannable): **Rule:** 4 slices -> 1 filling can (4 slice-sized servings); crust + full can -> the whole pie; tart cans are pie fillings (can parity 2.13) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Slice of Truffle Pie | `create_central_kitchen:truffle_pie_slice` | **no** | **no** | ok | yes / no | - | Cutting Board, Slice and Dice |
| Sponge Pie Slice | `oceanic_delight:sponge_cake_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |

#### Savory hand pie (`pie/savory/small`)

- R1 (Cannable): **Rule:** 4 slices -> 1 filling can (4 slice-sized servings); crust + full can -> the whole pie; tart cans are pie fillings (can parity 2.13) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Hand pies: Oven only (baking sheet): pie crust + the filling -> 1 (CD handPieBake) ([oven.md](oven.md) 2.6)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Chorus Flower Pie | `ends_delight:chorus_flower_pie` | - | ok | ok | no row / no | Food Plate | Oven |

#### Cake (`cake`)

No direct members; see the subfamilies.

#### Whole cake (`cake/whole`)

- R1 (Cannable): **Rule:** 1 cake, or 4 slices + sugar or honey -> 4 fast servings of 1.75 slices (can parity 2.23) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Rule:** Cakes: Crafting (manual): baked cake base + frosting + 2 flavor ([oven.md](oven.md) 2.6)
- R4 (Recipe shape by station): **Rule:** Cakes: Oven (cake pan): raw cake base + frosting + 2 flavor ([oven.md](oven.md) 2.6)
- R5 (Recipe shape by station): **Rule:** Cakes: no other recipe (every other mod's cake recipe removed; `_from_slices` reassembly kept; plain and chocolate cake also spout onto a baked base) ([oven.md](oven.md) 2.6)

| Member | Id | R1 | R2 | R3 | R4 | R5 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|
| Adzuki Cake | `neapolitan:adzuki_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven |
| Banana Cake | `neapolitan:banana_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven |
| Cake | `minecraft:cake` | - | ok | ok | ok | **no** | no row / yes | own block | Crafting, Mixer, Oven |
| Carrot Cake | `veggiesdelight:carrot_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven |
| Cherry Blossom Cheesecake | `rusticdelight:cherry_blossom_cheesecake` | - | ok | **no** | **no** | ok | no row / no | own block | Crafting, Oven |
| Chocolate Cake | `createaddition:chocolate_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven, Spout |
| Coffee Cake | `farmersrespite:coffee_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven |
| Gilded Cake | `goldenfood:enchanted_golden_cake` | - | ok | **no** | **no** | ok | no row / no | own block | Crafting |
| Honey Cake | `createaddition:honey_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven |
| Mint Cake | `neapolitan:mint_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven |
| Strawberry Cake | `neapolitan:strawberry_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven |
| Syrup Cheesecake | `rusticdelight:syrup_cheesecake` | - | ok | **no** | **no** | ok | no row / no | own block | Crafting, Oven |
| Vanilla Cake | `neapolitan:vanilla_cake` | - | ok | ok | ok | ok | no row / no | own block | Crafting, Oven |

#### Cake slice (`cake/slice`)

- R1 (Cannable): **Rule:** 1 cake, or 4 slices + sugar or honey -> 4 fast servings of 1.75 slices (can parity 2.23) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** All slices placeable (method not stated; proposal: Small Food Plate) ([TODO](todo/todo.csv) baked-goods #5)
- R3 (Recipe shape by station): **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Carrot Cake Slice | `veggiesdelight:carrot_cake_slice` | ok | **no** | ok | no / no | - | Cutting Board, Slice and Dice |
| Slice of Adzuki Cake | `abnormals_delight:adzuki_cake_slice` | ok | ok | ok | no / no | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Banana Cake | `abnormals_delight:banana_cake_slice` | ok | ok | ok | no / no | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Cake | `farmersdelight:cake_slice` | **no** | ok | ok | no / yes | Small Food Plate | Cutting Board, Metal Press, Slice and Dice |
| Slice of Cherry Blossom Cheesecake | `rusticdelight:cherry_blossom_cheesecake_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Slice of Chocolate Cake | `abnormals_delight:chocolate_cake_slice` | ok | ok | ok | no / no | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Coffee Cake | `farmersrespite:coffee_cake_slice` | ok | ok | ok | no / no | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Honey Cake | `create_central_kitchen:honey_cake_slice` | ok | **no** | ok | no / no | - | Cutting Board, Slice and Dice |
| Slice of Mint Cake | `abnormals_delight:mint_cake_slice` | ok | ok | ok | no / no | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Strawberry Cake | `abnormals_delight:strawberry_cake_slice` | ok | ok | ok | no / no | Small Food Plate | Cutting Board, Slice and Dice |
| Slice of Syrup Cheesecake | `rusticdelight:syrup_cheesecake_slice` | - | **no** | ok | no row / no | - | Cutting Board, Slice and Dice |
| Slice of Vanilla Cake | `abnormals_delight:vanilla_cake_slice` | ok | ok | ok | no / no | Small Food Plate | Cutting Board, Slice and Dice |

#### Muffin and cupcake (`cake/muffin`)

- R1 (Cannable): **Rule:** 1 cake, or 4 slices + sugar or honey -> 4 fast servings of 1.75 slices (can parity 2.23) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Oven (muffin tin, on paper): 2 fruit + wheat flour + milk + egg + sugar -> 4; Cooking Pot: 2 fruit + dough + milk + egg + sugar -> 2 (CD muffinBake) ([oven.md](oven.md) 2.6)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Blueberry Muffin | `fruitsdelight:blueberry_muffin` | ok | **no** | ok | no / no | - | Oven, Sequenced assembly |
| Carrot Muffin | `creativedelight:carrot_muffin` | - | **no** | ok | no row / no | - | Oven, Sequenced assembly |
| Cranberry Muffin | `fruitsdelight:cranberry_muffin` | ok | **no** | ok | no / no | - | Oven, Sequenced assembly |
| Lemon Poppy Muffin | `creativedelight:lemon_poppy_muffin` | - | **no** | ok | no row / no | - | Oven, Sequenced assembly |
| Orange Cranberry Muffin | `creativedelight:orange_cranberry_muffin` | - | **no** | ok | no row / no | - | Oven, Sequenced assembly |
| Pumpkin Muffin | `creativedelight:pumpkin_muffin` | - | **no** | ok | no row / no | - | Oven, Sequenced assembly |
| Sweet Potato Muffin | `veggiesdelight:sweet_potato_cupcake` | ok | **no** | ok | no / no | - | Crafting, Oven, Sequenced assembly |
| Zucchini Muffin | `creativedelight:zucchini_muffin` | - | **no** | ok | no row / no | - | Oven, Sequenced assembly |

#### Cookie (`cookie`)

- R1 (Cannable): **Rule:** x2 x 5 fast servings, 8 cookies or 6 + sugar (can parity 2.5) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Oven only (baking sheet): cookie dough + 2 flavor -> 12 ([oven.md](oven.md) 2.6)
- R4 (Recipe shape by station): **Rule:** No other recipe ([oven.md](oven.md) 2.6)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Bat Cookie | `miners_delight:bat_cookie` | - | ok | ok | ok | no row / no | Supp. jar | Oven |
| Bayberry Cookie | `fruitsdelight:bayberry_cookie` | ok | ok | ok | ok | yes / yes | Supp. jar | Oven |
| Blazing Cookie | `hostiledelight:blazecookie` | - | ok | ok | ok | no row / no | Supp. jar | Oven |
| Cherry Blossom Cookie | `rusticdelight:cherry_blossom_cookie` | - | ok | ok | ok | no row / no | Supp. jar | Oven |
| Cherry Cookie | `abnormals_delight:cherry_cookie` | ok | ok | ok | ok | yes / yes | Food Plate, Supp. jar | Oven |
| Chorus Cookie | `ends_delight:chorus_cookie` | - | ok | ok | ok | no row / no | Supp. jar | Oven |
| Coffee Cookie | `rusticdelight:coffee_cookie` | - | ok | ok | ok | no row / no | Supp. jar | Oven |
| Cookie | `minecraft:cookie` | ok | ok | ok | ok | yes / yes | Food Plate, coaster, Supp. jar | Oven |
| Cranberry Cookie | `fruitsdelight:cranberry_cookie` | ok | ok | ok | ok | yes / yes | Supp. jar | Oven |
| Ender Cream Cookie | `hostiledelight:magicbuttercookie` | - | ok | ok | ok | no row / no | Supp. jar | Oven |
| Gingerbread Man | `create_confectionery:gingerbread_man` | ok | ok | ok | ok | no / no | Supp. jar | Oven |
| Green Tea Cookie | `farmersrespite:green_tea_cookie` | ok | ok | ok | ok | yes / yes | Food Plate, Supp. jar | Oven |
| Honey Cookie | `farmersdelight:honey_cookie` | ok | ok | ok | ok | yes / yes | Food Plate, coaster, Supp. jar | Oven |
| Lemon Cookie | `fruitsdelight:lemon_cookie` | ok | ok | ok | ok | yes / yes | Supp. jar | Oven |
| Maple Cookie | `abnormals_delight:maple_cookie` | ok | ok | ok | ok | yes / yes | Food Plate, Supp. jar | Oven |
| Mulberry Cookie | `abnormals_delight:mulberry_cookie` | ok | ok | ok | ok | yes / yes | Food Plate, Supp. jar | Oven |
| Nut Mash Cookie | `hearthandharvest:peanut_butter_cookie` | - | **no** | ok | ok | no row / no | - | Oven |
| Oatmeal Cookie | `vintagedelight:oatmeal_cookie` | ok | ok | **no** | ok | yes / yes | Supp. jar | Oven |
| Oatmeal Raisin Cookie | `creativedelight:oatmeal_raisin_cookie` | - | **no** | **no** | ok | no row / no | - | Oven |
| Persimmon Cookie | `fruitsdelight:persimmon_cookie` | ok | ok | ok | ok | yes / yes | Supp. jar | Oven |
| Raisin Cookie | `hearthandharvest:raisin_cookie` | - | **no** | ok | ok | no row / no | - | Oven |
| Sweet Berry Cookie | `farmersdelight:sweet_berry_cookie` | ok | ok | ok | ok | yes / yes | Food Plate, coaster, Supp. jar | Oven |
| Syrup Cookie | `rusticdelight:syrup_cookie` | - | ok | ok | ok | no row / no | Supp. jar | Oven |
| Uncanny Cookie | `endersdelight:uncanny_cookies` | ok | ok | ok | ok | yes / yes | Food Plate, Supp. jar | Oven |

#### Dessert (`dessert`)

No direct members; see the subfamilies.

#### Brownie (`dessert/brownie`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Oven: the tray (cake pan); Cutting Board: tray -> brownies ([plan_food_farming.md](plan_food_farming.md) 4.15 R28)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Beetroot Brownie | `veggiesdelight:beetroot_brownie` | ok | **no** | ok | no / no | - | Cutting Board, Slice and Dice |
| Beetroot Brownie Tray | `veggiesdelight:beetroot_brownie_tray` | - | ok | ok | no row / no | own block | Crafting, Oven |

#### Pudding (`dessert/pudding`)

- R1 (Cannable): **Rule:** Desserts section x1.25 x 8, + sugar; per item, can parity 2.22 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Bowl puddings: Cooking Pot (Mixer mirrors it); fig pudding: Oven, cut on the board ([plan_food_farming.md](plan_food_farming.md) 4.15 R28)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Blueberry Custard | `fruitsdelight:blueberry_custard` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer |
| Fig Pudding | `fruitsdelight:fig_pudding` | - | ok | ok | no row / no | own block | Oven |
| Fig Pudding Slice | `fruitsdelight:fig_pudding_slice` | ok | **no** | ok | no / no | - | Cutting Board, Slice and Dice |
| Glow Berry Custard | `farmersdelight:glow_berry_custard` | ok | ok | ok | no / no | DD placed, coaster | Cooking Pot, Mixer |
| Glowgurt | `berry_good:glowgurt` | ok | **no** | **no** | no / no | - | Crafting |
| Rice Pudding | `largemeals:rice_pudding` | - | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Sweet Berry Custard | `largemeals:sweet_berry_custard` | - | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Vanilla Pudding | `neapolitan:vanilla_pudding` | ok | **no** | ok | no / no | - | Cooking Pot, Crafting, Mixer |

#### Pancake (`dessert/pancake`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Every pancake can be put down: Rustic's plates and Supplementaries' Pancake are their own stack blocks (a single Rustic pancake goes back on its plate with sneak-use), Sweet Potato Pancakes a Display Delight placed dish (owner 2026-11-02 ([TODO](todo/todo.csv) merges/baking #2, dishes/meals #12; 4.7))

| Member | Id | R1 | R2 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|
| Cherry Blossom Pancake | `rusticdelight:cherry_blossom_pancake` | - | - | no row / no | - | Crafting, Cutting Board, Slice and Dice |
| Chocolate Pancake | `rusticdelight:chocolate_pancake` | - | - | no row / no | - | Crafting, Cutting Board, Slice and Dice |
| Coffee Pancake | `rusticdelight:coffee_pancake` | - | - | no row / no | - | Crafting, Cutting Board, Slice and Dice |
| Honey Pancake | `rusticdelight:honey_pancake` | - | - | no row / no | - | Crafting, Cutting Board, Slice and Dice |
| Pumpkin Pancake | `rusticdelight:pumpkin_pancake` | - | - | no row / no | - | Crafting, Cutting Board, Slice and Dice |
| Sweet Potato Pancakes | `veggiesdelight:sweet_potato_pancakes` | ok | ok | no / no | DD placed | Cooking Pot, Mixer |
| Vegetable Pancake | `rusticdelight:vegetable_pancake` | - | - | no row / no | - | Crafting, Cutting Board, Slice and Dice |

#### Pastry (`dessert/pastry`)

No direct members; see the subfamilies.

#### Waffle (`dessert/waffle`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Oven for the baked base (the untopped bake); toppings by Spout ([plan_food_farming.md](plan_food_farming.md) 4.15 R28)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Caramel Waffle | `create_factory:caramel_waffle` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Chocolate Waffle | `create_factory:chocolate_waffle` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Dark Chocolate Waffle | `create_factory:dark_chocolate_waffle` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Honey Waffle | `create_factory:honey_waffle` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Ruby Chocolate Waffle | `create_factory:ruby_chocolate_waffle` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Waffle | `create_factory:waffle` | ok | **no** | ok | no / no | - | Oven, Smoker |
| White Chocolate Waffle | `create_factory:white_chocolate_waffle` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |

#### Sweet roll (`dessert/roll`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Oven for the baked base (the untopped bake); toppings by Spout ([plan_food_farming.md](plan_food_farming.md) 4.15 R28)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Caramel Roll | `create_factory:caramel_roll` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Chocolate Roll | `create_factory:chocolate_roll` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Dark Chocolate Roll | `create_factory:dark_chocolate_roll` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Honey Roll | `create_factory:honey_roll` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Ruby Chocolate Roll | `create_factory:ruby_chocolate_roll` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |
| Sweet Roll | `create:sweet_roll` | ok | **no** | ok | yes / yes | - | Spout |
| White Chocolate Roll | `create_factory:white_chocolate_roll` | ok | **no** | ok | no / no | - | Cooking Pot, Mixer, Spout |

#### Other dessert (`dessert/other`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Oven for the baked base (the untopped bake); toppings by Spout ([plan_food_farming.md](plan_food_farming.md) 4.15 R28)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Biscuit of Totality | `botania:mana_cookie` | ok | ok | **no** | no / no | Supp. jar | Mana Pool |
| Magma Gelatin | `nethersdelight:magma_gelatin` | ok | **no** | **no** | no / no | - | Cooking Pot, Mixer |

#### Candy (`candy`)

No direct members; see the subfamilies.

#### Chocolate bar (`candy/bar`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Press + Basin: the fluid into a bar ([plan_food_farming.md](plan_food_farming.md) 4.15 R26)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Bar of Caramel | `create_confectionery:bar_of_caramel` | ok | ok | ok | no / no | Supp. jar | Press + Basin |
| Bar of Chocolate | `create:bar_of_chocolate` | ok | ok | **no** | no / no | Supp. jar | - |
| Bar of Dark Chocolate | `create_confectionery:bar_of_black_chocolate` | ok | ok | ok | no / no | Supp. jar | Press + Basin |
| Bar of Ruby Chocolate | `create_confectionery:bar_of_ruby_chocolate` | ok | ok | ok | no / no | Supp. jar | Press + Basin |
| Bar of White Chocolate | `create_confectionery:bar_of_white_chocolate` | ok | ok | ok | no / no | Supp. jar | Press + Basin |
| Chocolate Bar | `neapolitan:chocolate_bar` | ok | ok | ok | no / no | Supp. jar | Press + Basin |
| Mint Chocolate | `neapolitan:mint_chocolate` | ok | ok | **no** | no / no | Supp. jar | Cooking Pot, Crafting, Mixer, Spout |
| Vanilla Chocolate Fingers | `neapolitan:vanilla_chocolate_fingers` | ok | ok | **no** | no / no | Supp. jar | Cooking Pot, Crafting, Mixer, Spout |

#### Candy piece (`candy/piece`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Spout: coating or filling (chocolate, caramel, honey) over the base ([plan_food_farming.md](plan_food_farming.md) 4.15 R26)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Candied Slime | `hostiledelight:candiedslime` | - | **no** | **no** | no row / no | - | Crafting |
| Candy | `supplementaries:candy` | ok | ok | **no** | no / no | Supp. jar | Crafting |
| Candy Cane | `create_confectionery:candy_cane` | ok | ok | **no** | no / no | Supp. jar | Mixer |
| Candy Corn | `hearthandharvest:candy_corn` | - | **no** | **no** | no row / no | - | Cooking Pot, Mixer |
| Chocolate Candy | `create_confectionery:chocolate_candy` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Chocolate Candy | `create_confectionery:chocolate_candy_1` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Chocolate Candy | `create_confectionery:chocolate_candy_2` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Chocolate Candy | `create_confectionery:chocolate_candy_3` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Chocolate Nut Granola Bar | `vintagedelight:chocolate_nut_granola_bar` | ok | **no** | **no** | no / no | - | Crafting |
| Cocoa Fudge | `brewinandchewin:cocoa_fudge` | ok | ok | **no** | no / no | Supp. jar | Keg |
| Cotton Candy | `cloudstorage:cotton_candy` | ok | ok | **no** | no / no | Supp. jar | Crafting |
| Dark Chocolate Candy | `create_confectionery:black_chocolate_candy` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Dark Chocolate Candy | `create_confectionery:black_chocolate_candy_1` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Dark Chocolate Candy | `create_confectionery:black_chocolate_candy_2` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Dark Chocolate Candy | `create_confectionery:black_chocolate_candy_3` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Deluxe Granola Bar | `vintagedelight:deluxe_granola_bar` | ok | **no** | **no** | no / no | - | Crafting |
| Fruity Granola Bar | `vintagedelight:fruity_granola_bar` | ok | **no** | **no** | no / no | - | Crafting |
| Glow Wax Shuffle | `hostiledelight:glowwaxshuffle` | - | **no** | **no** | no row / no | - | Crafting |
| Hawberry Roll | `fruitsdelight:hawberry_roll` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Hawberry Sheet | `fruitsdelight:hawberry_sheet` | ok | **no** | **no** | no / no | - | Crafting, Press + Basin |
| Hawberry Stick | `fruitsdelight:hawberry_stick` | ok | **no** | **no** | no / no | - | Crafting |
| Honey Candy | `create_confectionery:honey_candy` | ok | ok | **no** | no / no | Supp. jar | Mixer |
| Honey Roasted Peanut | `vintagedelight:honey_roasted_peanut` | ok | **no** | **no** | no / no | - | Crafting |
| Mangosteen Platter | `fruitsdelight:mangosteen_cake` | ok | ok | **no** | no / no | own block, sneak | Crafting, Oven |
| Mint Candies | `neapolitan:mint_candies` | ok | ok | **no** | no / no | Supp. jar | Crafting |
| Rose Rock Candy | `delightful:rock_candy` | ok | ok | **no** | no / no | Supp. jar | Cooking Pot, Mixer |
| Ruby Chocolate Candy | `create_confectionery:ruby_chocolate_candy` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Ruby Chocolate Candy | `create_confectionery:ruby_chocolate_candy_1` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Ruby Chocolate Candy | `create_confectionery:ruby_chocolate_candy_2` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Ruby Chocolate Candy | `create_confectionery:ruby_chocolate_candy_3` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Strawberry Bean Bonbons | `neapolitan:strawberry_bean_bonbons` | ok | ok | **no** | no / no | Supp. jar | Crafting |
| Trail Mix | `hearthandharvest:trail_mix` | - | **no** | **no** | no row / no | - | Crafting |
| Vanilla Fudge | `neapolitan:vanilla_fudge` | ok | ok | **no** | no / no | Supp. jar | Crafting, Mixer |
| White Chocolate Candy | `create_confectionery:white_chocolate_candy` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| White Chocolate Candy | `create_confectionery:white_chocolate_candy_1` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| White Chocolate Candy | `create_confectionery:white_chocolate_candy_2` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| White Chocolate Candy | `create_confectionery:white_chocolate_candy_3` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |

#### Gummy (`candy/gummy`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)

| Member | Id | R1 | R2 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|
| Cantaloupe Gummy | `delightful:cantaloupe_gummy` | - | **no** | no row / no | - | Cooking Pot, Mixer |
| Glow Gummy | `hostiledelight:glowgummy` | - | **no** | no row / no | - | Crafting |
| Magma Gummy | `hostiledelight:magmabrownie` | - | **no** | no row / no | - | Crafting |
| Matcha Gummy | `delightful:matcha_gummy` | - | **no** | no row / no | - | Cooking Pot, Mixer |
| Salmonberry Gummy | `delightful:salmonberry_gummy` | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer |
| Slime Gummy | `hostiledelight:slimebrownie` | - | **no** | no row / no | - | Crafting |

#### Coated fruit (`candy/coated`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Spout: coating or filling (chocolate, caramel, honey) over the base ([plan_food_farming.md](plan_food_farming.md) 4.15 R26)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Caramel Apple | `create_factory:caramel_apple` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Caramel Glazed Berries | `create_confectionery:caramel_glazed_berries` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Chocolate Apple | `create_factory:chocolate_apple` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Chocolate Glazed Berries | `create:chocolate_glazed_berries` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Chocolate Night Berries | `neapolitan:chocolate_spider_eye` | ok | **no** | ok | no / no | - | Cooking Pot, Crafting, Mixer, Spout |
| Chocolate Strawberries | `neapolitan:chocolate_strawberries` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Crafting, Mixer, Spout |
| Dark Chocolate Apple | `create_factory:dark_chocolate_apple` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Dark Chocolate Glazed Berries | `create_confectionery:black_chocolate_glazed_berries` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Honey Glazed Berries | `create_factory:honey_glazed_berries` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Honeyed Apple | `create:honeyed_apple` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Pear with Rock Sugar | `fruitsdelight:pear_with_rock_sugar` | ok | **no** | **no** | yes / yes | - | Cooking Pot, Mixer |
| Ruby Chocolate Apple | `create_factory:ruby_chocolate_apple` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Ruby Chocolate Glazed Berries | `create_confectionery:ruby_chocolate_glazed_berries` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| White Chocolate Apple | `create_factory:white_chocolate_apple` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| White Chocolate Glazed Berries | `create_confectionery:white_chocolate_glazed_berries` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |

#### Marshmallow (`candy/marshmallow`)

- R1 (Cannable): **Rule:** Per item, can parity 2.24 (sweets) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Spout: coating or filling (chocolate, caramel, honey) over the base ([plan_food_farming.md](plan_food_farming.md) 4.15 R26)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Caramelized Marshmallows on a Stick | `create_confectionery:caramelized_marshmellow_on_a_stick` | ok | **no** | **no** | no / no | - | Campfire / Skillet, Smoker |
| Chocolate Glazed Marshmallow | `create_confectionery:chocolate_glazed_marshmallow` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Dark Chocolate Glazed Marshmallow | `create_confectionery:black_chocolate_glazed_marshmallow` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| Marshmallow | `create_confectionery:marshmallow` | ok | ok | **no** | no / no | Supp. jar | Mixer |
| Marshmallow on a Stick | `delightful:marshmallow_stick` | ok | **no** | **no** | no / no | - | Crafting |
| Marshmallows on a Stick | `create_confectionery:marshmallow_on_a_stick` | ok | **no** | **no** | no / no | - | Crafting |
| Roasted Marshmallow on a Stick | `delightful:cooked_marshmallow_stick` | ok | ok | **no** | no / no | Food Plate | Campfire / Skillet |
| Ruby Chocolate Glazed Marshmallow | `create_confectionery:ruby_chocolate_glazed_marshmallow` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |
| S'more | `delightful:smore` | ok | ok | **no** | no / no | Food Plate | Crafting |
| White Chocolate Glazed Marshmallow | `create_confectionery:white_chocolate_glazed_marshmallow` | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Mixer, Spout |

#### Frozen dessert (`frozen`)

No direct members; see the subfamilies.

#### Ice cream (`frozen/ice_cream`)

- R1 (Cannable): **Rule:** Desserts section x1.25 x 8, + sugar; per item, can parity 2.22 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Every ice food takes `#forge:ice_cubes` ([recipes_cooking.md](recipes_cooking.md) 2.1)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Adzuki Ice Cream | `neapolitan:adzuki_ice_cream` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Banana Ice Cream | `neapolitan:banana_ice_cream` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Chocolate Ice Cream | `neapolitan:chocolate_ice_cream` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Matcha Ice Cream | `delightful:matcha_ice_cream` | ok | ok | ok | no / no | DD placed | Crafting |
| Mint Ice Cream | `neapolitan:mint_ice_cream` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Neapolitan Ice Cream | `neapolitan:neapolitan_ice_cream` | ok | **no** | ok | no / no | - | Crafting, Sequenced assembly |
| Salmonberry Ice Cream | `delightful:salmonberry_ice_cream` | ok | ok | ok | no / no | DD placed | Crafting |
| Strawberry Ice Cream | `neapolitan:strawberry_ice_cream` | ok | **no** | ok | no / no | - | Crafting, Spout |
| Truffle Ice Cream | `fungidelight:truffle_ice_cream` | - | **no** | **no** | no row / no | - | Crafting |
| Vanilla Ice Cream | `neapolitan:vanilla_ice_cream` | ok | **no** | ok | no / no | - | Crafting, Spout |

#### Popsicle (`frozen/popsicle`)

- R1 (Cannable): **Rule:** Desserts section x1.25 x 8, + sugar; per item, can parity 2.22 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Every ice food takes `#forge:ice_cubes` ([recipes_cooking.md](recipes_cooking.md) 2.1)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Cantaloupe Popsicle | `delightful:cantaloupe_popsicle` | - | ok | ok | no row / no | Food Plate | Crafting |
| Chocolate Popsicle | `moredelight:chocolate_popsicle` | ok | **no** | ok | no / no | - | Crafting |
| Chorus Fruit Popsicle | `ends_delight:chorus_fruit_popsicle` | - | ok | **no** | no row / no | Food Plate | Crafting |
| Corn Popsicle | `creativedelight:corn_popsicle` | - | ok | ok | no row / no | DD placed | Crafting |
| Ender Pearlsicle | `hostiledelight:enderpop` | - | **no** | ok | no row / no | - | Crafting |
| Ice Sickle | `immersive_weathering:ice_sickle` | ok | **no** | **no** | no / no | - | Crafting |
| Kiwi Popsicle | `fruitsdelight:kiwi_popsicle` | ok | **no** | ok | no / no | - | Crafting |
| Melon Popsicle | `farmersdelight:melon_popsicle` | ok | ok | ok | no / no | Food Plate, coaster | Crafting |
| Popsiclime | `hostiledelight:popsiclime` | - | **no** | ok | no row / no | - | Crafting |

#### Shaved ice (`frozen/shaved_ice`)

- R1 (Cannable): **Rule:** Desserts section x1.25 x 8, + sugar; per item, can parity 2.22 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Every ice food takes `#forge:ice_cubes` ([recipes_cooking.md](recipes_cooking.md) 2.1)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Cantaloupe Shaved Ice | `fruitsdelight:hamimelon_shaved_ice` | ok | **no** | ok | no / no | - | Crafting |

#### Sandwich (`sandwich`)

- R1 (Cannable): **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Shaped, any bread: a loaf in the bottom center, or slices or toast in the top and bottom center; the fillings take the middle row first, then the upper and lower slots ([plan_food_farming.md](plan_food_farming.md) 4.15 R6)
- R4 (Recipe shape by station): **Rule:** One sequenced assembly: starts with a loaf, or starts and ends with a slice ([plan_food_farming.md](plan_food_farming.md) 4.15 R7)
- R5 (Recipe shape by station): **Rule:** Open toasts: toast + the topping, never a plain slice ([plan_food_farming.md](plan_food_farming.md) 4.15 R9)
- R6 (Other (values, uses)): **Rule:** Every toast eats fast (16 ticks, like dried kelp); CD moredelight/toast.js ([more_delight.md](more_delight.md) 2.3)

| Member | Id | R1 | R2 | R3 | R4 | R5 | R6 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|---|
| Bacon Sandwich | `farmersdelight:bacon_sandwich` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Bison Burger | `alexsdelight:bison_burger` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Bunfungus Sandwich | `alexsdelight:bunfungus_sandwich` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Cave Hamburger | `miners_delight:cave_hamburger` | - | ok | ok | ok | - | - | no row / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Caviar Toast | `oceanic_delight:caviar_toast` | - | **no** | - | - | ok | ok | no row / no | - | Crafting, Mixer |
| Cheese Burger | `vintagedelight:cheese_burger` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Cheese Toast | `creativedelight:cheese_toast` | - | **no** | - | - | ok | ok | no row / no | - | Crafting, Mixer |
| Cheeseburger | `delightful:cheeseburger` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Chicken Sandwich | `farmersdelight:chicken_sandwich` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Chicken Sandwich with Egg and Tomato | `moredelight:chicken_sandwich_with_egg_and_tomato` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Crawling Sandwich | `endersdelight:crawling_sandwich` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Deluxe Cheeseburger | `delightful:deluxe_cheeseburger` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Egg Sandwich | `farmersdelight:egg_sandwich` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Egg with Bacon Sandwich | `moredelight:egg_with_bacon_sandwich` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Gongylidia Bruschetta | `alexsdelight:gongylidia_bruschetta` | ok | ok | - | - | ok | - | no / no | Food Plate | Crafting, Mixer |
| Ham and Cheese Sandwich | `brewinandchewin:ham_and_cheese_sandwich` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Hamburger | `farmersdelight:hamburger` | ok | ok | ok | ok | - | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Hamburger with Egg | `moredelight:hamburger_with_egg` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Hot Dog | `hearthandharvest:hot_dog` | - | **no** | **no** | **no** | - | - | no row / no | - | Crafting, Mixer |
| Insect Sandwich | `miners_delight:insect_sandwich` | - | **no** | ok | ok | - | - | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Kangaroo Burger | `alexsmobs:kangaroo_burger` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Loaded Burger | `vintagedelight:deluxe_burger` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Nut Mash and Jam Sandwich | `vintagedelight:pb_j` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Sequenced assembly |
| Porkchop Sandwich | `moredelight:porkchop_sandwich` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Simple Hamburger | `moredelight:simple_hamburger` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Squid Sandwich | `miners_delight:squid_sandwich` | - | ok | ok | ok | - | - | no row / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Steak Sandwich | `moredelight:steak_sandwich` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Syrup Sandwich | `rusticdelight:syrup_sandwich` | - | **no** | ok | ok | - | - | no row / no | - | Crafting, Sequenced assembly |
| Toast with Chocolate | `moredelight:toast_with_chocolate` | ok | **no** | - | - | ok | ok | no / no | - | Crafting |
| Toast with Egg | `moredelight:toast_with_egg` | ok | **no** | - | - | ok | ok | no / no | - | Crafting, Mixer |
| Toast with Glow Berries | `moredelight:toast_with_glow_berries` | ok | **no** | - | - | ok | ok | no / no | - | Crafting |
| Toast with Honey | `moredelight:toast_with_honey` | ok | **no** | - | - | ok | ok | no / no | - | Crafting |
| Toast with Sweet Berries | `moredelight:toast_with_sweet_berries` | ok | **no** | - | - | ok | ok | no / no | - | Crafting |
| Tomato Sandwich | `moredelight:tomato_sandwich` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Turtle Egg Sandwich | `hostiledelight:turtleeggsandwich` | - | **no** | ok | ok | - | - | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Vegan Hamburger | `miners_delight:vegan_hamburger` | - | ok | ok | ok | - | - | no row / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Vegetarian Burger | `veggiesdelight:vegetarian_burger` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Zucchini Sandwich | `veggiesdelight:zucchini_sandwich` | ok | **no** | ok | ok | - | - | no / no | - | Crafting, Mixer, Sequenced assembly |

#### Wrap (`sandwich/wrap`)

- R1 (Cannable): **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Shaped: only a tortilla, in the lower center slot ([plan_food_farming.md](plan_food_farming.md) 4.15 R10)
- R4 (Recipe shape by station): **Rule:** One sequenced assembly on the tortilla ([plan_food_farming.md](plan_food_farming.md) 4.15 R7, R10)
- R5 (Other (values, uses)): **Rule:** Every toast eats fast (16 ticks, like dried kelp); CD moredelight/toast.js ([more_delight.md](more_delight.md) 2.3)

| Member | Id | R1 | R2 | R3 | R4 | R5 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|
| Chicken Fajitas Wrap | `veggiesdelight:chicken_fajitas_wrap` | ok | **no** | ok | ok | - | no / no | - | Crafting, Mixer, Sequenced assembly |
| Insect Wrap | `miners_delight:insect_wrap` | - | **no** | ok | ok | - | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Mutton Wrap | `farmersdelight:mutton_wrap` | ok | ok | ok | ok | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Taco | `corn_delight:taco` | ok | ok | ok | ok | - | no / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Vegan Wrap | `miners_delight:vegan_wrap` | - | ok | ok | ok | - | no row / no | Food Plate | Crafting, Mixer, Sequenced assembly |
| Vegetables Wrap | `veggiesdelight:vegetables_wrap` | ok | **no** | ok | ok | - | no / no | - | Crafting, Mixer, Sequenced assembly |

#### Skewer (`skewer`)

- R1 (Cannable): **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** One line per skewer (CD F.skewer, plan_meals_rolls_bbq.md C2): a raw skewer (not a food; Barbeque's Delight basin, or by hand from raw ingredients) cooked on the Grill, furnace, smoker or campfire; a heatless craft from cooked ingredients where they have a cooked form; one sequenced assembly where one existed (barbequesdelight/skewers.js)
- R4 (Recipe shape by station): **Decision:** Shaped only + one sequenced assembly (as Crispy Skewer, [recipes_cooking.md](recipes_cooking.md) 2.1); the End Skewer is shapeless (owner, 2026-11-04)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Barbecue Skewer | `farmersdelight:barbecue_stick` | ok | ok | ok | ok | no / no | Food Plate | Campfire / Skillet, Crafting, Furnace, Mixer, Sequenced assembly, Smoker, barbequesdelight:grilling |
| Beef Skewer | `barbequesdelight:grilled_beef_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Cave Skewer | `hostiledelight:caveskewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Chicken Skewer | `barbequesdelight:grilled_chicken_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Classic Corn Dog | `corn_delight:classic_corn_dog` | ok | ok | **no** | **no** | no / no | Food Plate | Cooking Pot, Crafting, Mixer |
| Cod Skewer | `barbequesdelight:grilled_cod_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Corn Dog | `corn_delight:corn_dog` | ok | **no** | **no** | **no** | no / no | - | Cooking Pot, Mixer |
| Crispy Skewer | `endersdelight:crispy_skewer` | ok | ok | ok | ok | no / no | Food Plate | Campfire / Skillet, Crafting, Furnace, Mixer, Sequenced assembly, Smoker, barbequesdelight:grilling |
| End Skewer | `ends_delight:end_barbecue_stick` | - | ok | ok | **no** | no row / no | Food Plate | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Improvised Skewer | `miners_delight:improvised_barbecue_stick` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Mushroom Skewer | `barbequesdelight:grilled_mushroom_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Mutton Skewer | `barbequesdelight:grilled_lamb_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Nether Skewer | `nethersdelight:nether_skewer` | ok | ok | ok | **no** | no / no | Food Plate | Campfire / Skillet, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Pork Sausage Skewer | `barbequesdelight:grilled_pork_sausage_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Potato Skewer | `barbequesdelight:grilled_potato_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Rabbit Skewer | `barbequesdelight:grilled_rabbit_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Salmon Skewer | `barbequesdelight:grilled_salmon_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Seafood Skewer | `oceanic_delight:seafood_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |
| Turnip Mutton Skewer | `veggiesdelight:turnip_mutton_skewer` | ok | **no** | ok | ok | no / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Sequenced assembly, Smoker, barbequesdelight:grilling |
| Vegetable Skewer | `barbequesdelight:grilled_vegetable_skewer` | - | **no** | ok | **no** | no row / no | - | Campfire / Skillet, Crafting, Furnace, Mixer, Smoker, barbequesdelight:grilling |

#### Roll and dumpling (`roll`)

- R1 (Cannable): **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Crafting: wrapper + filling ([plan_food_farming.md](plan_food_farming.md) 4.15 R24)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Ancient Roll | `roll_delight:ancient_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Ancient Roll Slice | `roll_delight:ancient_roll_slice` | - | **no** | **no** | no row / no | - | Cutting Board, Mixer, Slice and Dice |
| Bat Rolls | `miners_delight:bat_rolls` | - | **no** | **no** | no row / no | - | Cooking Pot, Mixer |
| Cabbage Rolls | `farmersdelight:cabbage_rolls` | ok | ok | ok | no / no | Food Plate, Small Food Plate | Cooking Pot, Crafting, Mixer |
| Cabbage Wrapped Elder Guardian | `oceansdelight:cabbage_wrapped_elder_guardian` | - | **no** | ok | no row / no | - | Crafting, Mixer |
| Calamari Roll | `rusticdelight:calamari_roll` | ok | **no** | ok | no / no | - | Crafting, Mixer, Sequenced assembly |
| Caviar Roll | `oceanic_delight:fish_egg_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Caviar Roll Slice | `oceanic_delight:fish_egg_roll_slice` | - | **no** | **no** | no row / no | - | Cutting Board, Mixer, Slice and Dice |
| Cherry Blossom Roll | `rusticdelight:cherry_blossom_roll` | - | **no** | ok | no row / no | - | Crafting, Sequenced assembly |
| Cod Roll | `farmersdelight:cod_roll` | ok | ok | ok | no / no | Food Plate, Small Food Plate, coaster | Crafting, Mixer, Sequenced assembly |
| Crab Rangoon | `delightful:crab_rangoon` | ok | **no** | ok | no / no | - | Crafting, Mixer |
| Dumplings | `farmersdelight:dumplings` | ok | ok | ok | yes / yes | Food Plate | Cooking Pot, Crafting, Mixer |
| Egg Roll | `oceanic_delight:egg_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Elder Guardian Roll | `oceansdelight:elder_guardian_roll` | - | ok | ok | no row / no | Food Plate, Small Food Plate | Crafting, Mixer, Sequenced assembly |
| Fried Dumplings | `rusticdelight:fried_dumplings` | - | **no** | **no** | no row / no | - | Cooking Pot, Mixer |
| Fugu Roll | `oceansdelight:fugu_roll` | - | ok | ok | no row / no | Food Plate, Small Food Plate | Crafting, Mixer, Sequenced assembly |
| Glowing Calamari Roll | `creativedelight:glowing_calamari_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Guardian Roll | `hostiledelight:guardianroll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Kelp Roll | `farmersdelight:kelp_roll` | ok | ok | ok | no / no | Food Plate, coaster | Crafting, Mixer, Sequenced assembly |
| Kelp Roll Slice | `farmersdelight:kelp_roll_slice` | ok | ok | **no** | no / no | Food Plate, Small Food Plate, coaster | Cutting Board, Mixer, Slice and Dice |
| Mushroom Roll | `roll_delight:mushroom_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Mushroom Roll Slice | `roll_delight:mushroom_roll_slice` | - | **no** | **no** | no row / no | - | Cutting Board, Mixer, Slice and Dice |
| Nether Roll | `roll_delight:nether_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Rice Roll | `roll_delight:rice_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Rice Roll Slice | `roll_delight:rice_roll_slice` | - | **no** | **no** | no row / no | - | Cutting Board, Mixer, Slice and Dice |
| Salmon Maki Roll | `roll_delight:amazing_salmon_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Salmon Maki Roll Slice | `roll_delight:amazing_salmon_roll_slice` | - | **no** | **no** | no row / no | - | Cutting Board, Mixer, Slice and Dice |
| Salmon Roll | `farmersdelight:salmon_roll` | ok | ok | ok | no / no | Food Plate, Small Food Plate, coaster | Crafting, Mixer, Sequenced assembly |
| Scarlet Pierogi | `brewinandchewin:scarlet_pierogi` | ok | ok | ok | no / no | DD placed | Cooking Pot, Crafting, Mixer |
| Sea Pickle Roll | `oceanic_delight:sea_pickle_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Sea Pickle Roll Slice | `oceanic_delight:sea_pickle_roll_slice` | - | **no** | **no** | no row / no | - | Cutting Board, Mixer, Slice and Dice |
| Shrimp Roll | `oceanic_delight:shrimp_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |
| Spring Rolls | `rusticdelight:spring_rolls` | ok | **no** | ok | no / no | - | Cooking Pot, Crafting, Mixer |
| Stuffed Rice Cake | `ends_delight:stuffed_rice_cake` | - | ok | ok | no row / no | Food Plate | Crafting, Mixer |
| Takoyaki | `oceanic_delight:takoyaki` | - | **no** | **no** | no row / no | - | Cooking Pot, Mixer |
| Tobiko Roll | `roll_delight:tobiko_roll` | - | **no** | ok | no row / no | - | Crafting, Mixer, Sequenced assembly |

#### Stuffed vegetable (`stuffed`)

- R1 (Cannable): **Rule:** Handhelds never canned (precedent); per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)

| Member | Id | R1 | R2 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|
| Cooked Stuffed Cod | `oceansdelight:cooked_stuffed_cod` | - | ok | no row / no | Food Plate | Campfire / Skillet, Furnace, Mixer, Smoker |
| Garlic Stuffed Mushrooms | `veggiesdelight:garlic_stuffed_mushrooms` | ok | **no** | no / no | - | Cooking Pot, Crafting, Mixer |
| Stuffed Blue Bell Pepper | `rusticdelight:stuffed_bell_pepper_blue` | **no** | **no** | no row / yes | - | Cooking Pot, Mixer |
| Stuffed Burrito | `vintagedelight:stuffed_burrito` | ok | **no** | no / no | - | Crafting, Mixer, Sequenced assembly |
| Stuffed Cod | `oceansdelight:stuffed_cod` | - | **no** | no row / no | - | Crafting |
| Stuffed Green Bell Pepper | `rusticdelight:stuffed_bell_pepper_green` | **no** | **no** | no / yes | - | Cooking Pot, Mixer |
| Stuffed Morels | `fungidelight:stuffed_morels` | - | **no** | no row / no | - | Cooking Pot, Crafting, Mixer |
| Stuffed Orange Bell Pepper | `rusticdelight:stuffed_bell_pepper_orange` | **no** | **no** | no row / yes | - | Cooking Pot, Mixer |
| Stuffed Potato | `farmersdelight:stuffed_potato` | ok | ok | no / no | Food Plate, Small Food Plate | Crafting, Mixer, Sequenced assembly |
| Stuffed Purple Bell Pepper | `rusticdelight:stuffed_bell_pepper_purple` | **no** | **no** | no row / yes | - | Cooking Pot, Mixer |
| Stuffed Red Bell Pepper | `rusticdelight:stuffed_bell_pepper_red` | **no** | **no** | no / yes | - | Cooking Pot, Mixer |
| Stuffed White Bell Pepper | `rusticdelight:stuffed_bell_pepper_white` | **no** | **no** | no row / yes | - | Cooking Pot, Mixer |
| Stuffed Yellow Bell Pepper | `rusticdelight:stuffed_bell_pepper_yellow` | **no** | **no** | no / yes | - | Cooking Pot, Mixer |
| Stuffed Zucchini Boat | `veggiesdelight:stuffed_zucchini_boat` | ok | **no** | no / no | - | Crafting, Mixer, Sequenced assembly |
| Stuffed Zucchinis | `veggiesdelight:stuffed_zucchinis` | ok | **no** | no / no | - | Cooking Pot, Crafting, Mixer, Sequenced assembly |

#### Pizza (`pizza`)

No direct members; see the subfamilies.

#### Whole pizza (`pizza/whole`)

- R1 (Cannable): **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Rule:** One shaped recipe + one sequenced assembly ([plan_food_farming.md](plan_food_farming.md) 4.15 R24; [recipes_cooking.md](recipes_cooking.md) 2.1)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Cheese Pizza | `vintagedelight:cheese_pizza` | - | ok | ok | no row / yes | own block | Crafting, Sequenced assembly |
| Meat Pizza | `vintagedelight:meat_pizza` | - | ok | ok | no row / yes | own block | Crafting, Sequenced assembly |
| Supreme Pizza | `brewinandchewin:pizza` | - | ok | ok | no row / yes | own block | Crafting, Sequenced assembly |
| Tropical Pizza | `vintagedelight:tropical_pizza` | - | ok | ok | no row / no | own block | Crafting, Sequenced assembly |
| Vegan Pizza | `veggiesdelight:vegan_pizza` | - | ok | ok | no row / yes | own block | Crafting, Sequenced assembly |

#### Pizza slice (`pizza/slice`)

- R1 (Cannable): **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Cheese Pizza Slice | `vintagedelight:cheese_pizza_slice` | **no** | **no** | ok | no / yes | - | Cutting Board, Mixer, Slice and Dice |
| Meat Pizza Slice | `vintagedelight:meat_pizza_slice` | **no** | **no** | ok | no / yes | - | Cutting Board, Mixer, Slice and Dice |
| Supreme Pizza Slice | `brewinandchewin:pizza_slice` | **no** | **no** | ok | no / yes | - | Cutting Board, Mixer, Slice and Dice |
| Tropical Pizza Slice | `vintagedelight:tropical_pizza_slice` | - | **no** | ok | no row / no | - | Cutting Board, Mixer, Slice and Dice |
| Vegan Pizza Slice | `veggiesdelight:vegan_pizza_slice` | **no** | **no** | ok | no / yes | - | Cutting Board, Mixer, Slice and Dice |

#### Quiche (`quiche`)

No direct members; see the subfamilies.

#### Whole quiche (`quiche/whole`)

- R1 (Cannable): **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Rule:** Oven only, pie tin: pie crust + cheese + milk + egg + 2 filling (Brewin' quiche: meat, fungus or greens); zucchini quiche: 2 cooked zucchini ([plan_food_farming.md](plan_food_farming.md) 4.15 R24)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Quiche | `brewinandchewin:quiche` | - | ok | ok | no row / no | own block | Crafting, Oven |
| Zucchini Quiche | `veggiesdelight:zucchini_quiche` | - | ok | ok | no row / no | own block | Crafting, Oven |

#### Quiche slice (`quiche/slice`)

- R1 (Cannable): **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cutting Board: the whole one -> slices; slices can also be taken from the placed block ([plan_food_farming.md](plan_food_farming.md) 4.15 R15, R21)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Quiche Slice | `brewinandchewin:quiche_slice` | ok | ok | ok | no / no | Small Food Plate | Cutting Board, Mixer, Slice and Dice |
| Zucchini Quiche Slice | `veggiesdelight:zucchini_quiche_slice` | ok | **no** | ok | no / no | - | Cutting Board, Mixer, Slice and Dice |

#### Lasagna (`lasagna`)

No direct members; see the subfamilies.

#### Lasagna pan (`lasagna/whole`)

- R1 (Cannable): **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Rule:** Cooked in the Oven ([plan_food_farming.md](plan_food_farming.md) 4.15 R22)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Lasagna | `veggiesdelight:lasagna_pan` | - | ok | ok | no row / yes | own block | Oven |

#### Lasagna serving (`lasagna/serving`)

- R1 (Cannable): **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)

| Member | Id | R1 | R2 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|
| Crimson Lasagna | `brewinandchewin:horror_lasagna` | ok | ok | no / no | DD placed | Crafting, Mixer, Oven, Sequenced assembly |
| Lasagna Slice | `veggiesdelight:lasagna_slice` | **no** | **no** | no / yes | - | Mixer |

#### Snack (`snack`)

- R1 (Cannable): **Rule:** Per item, can parity 2.25 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)

| Member | Id | R1 | R2 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|
| Caramel Popcorn | `corn_delight:caramel_popcorn` | ok | **no** | yes / yes | - | Cooking Pot, Crafting, Mixer |
| Cheese Popcorn Box | `creativedelight:cheese_popcorn_box` | - | ok | no row / no | own block | Crafting, Mixer |
| Chunk Nugget | `delightful:chunk_nugget` | ok | **no** | no / no | - | Mixer |
| Crab Bars | `quarkdelight:crab_bars` | ok | **no** | no / no | - | Cooking Pot, Crafting, Mixer, Sequenced assembly |
| Crunchy Bar | `miners_delight:crunchy_bar` | - | **no** | no row / no | - | Crafting |
| Fried Calamari | `rusticdelight:fried_calamari` | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Fried Chicken | `rusticdelight:fried_chicken` | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Fried Mushrooms | `rusticdelight:fried_mushrooms` | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Fried Shrimp | `oceanic_delight:fried_shrimp` | - | **no** | no row / no | - | Cooking Pot, Mixer |
| Garlic Popcorn Box | `creativedelight:garlic_popcorn_box` | - | ok | no row / no | own block | Crafting, Mixer |
| Ghost Pepper Popcorn Box | `creativedelight:ghost_pepper_popcorn_box` | - | ok | no row / no | own block | Crafting, Mixer |
| Honey Fried Kelp | `oceansdelight:honey_fried_kelp` | - | ok | no row / no | Food Plate | Cooking Pot, Mixer |
| Nachos | `corn_delight:nachos_bowl` | ok | ok | yes / yes | DD placed | Mixer |
| Nachos | `corn_delight:nachos_block` | - | ok | no row / yes | own block | Cooking Pot, Mixer |
| Nutrient Bar | `biomancy:nutrient_bar` | - | **no** | no row / no | - | Crafting |
| Nutritional Bar | `miners_delight:nutritional_bar` | - | **no** | no row / no | - | Crafting |
| Onion Popcorn Box | `creativedelight:onion_popcorn_box` | - | ok | no row / no | own block | Crafting, Mixer |
| Plain Popcorn Box | `creativedelight:plain_popcorn_box` | - | ok | no row / no | own block | Crafting, Mixer |
| Popcorn | `corn_delight:popcorn` | ok | **no** | no / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Popcorn Bucket | `corn_delight:popcorn_box` | - | ok | no row / yes | own block | Crafting, Mixer, Sequenced assembly |
| Shrimp Chips | `oceanic_delight:shrimp_chips` | - | **no** | no row / no | - | Cooking Pot, Mixer |
| Squid Rings | `oceansdelight:squid_rings` | - | ok | no row / no | DD placed | Cooking Pot, Mixer |
| Steak with French Fries | `endersdelight:steak_fries` | - | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Street Corn | `hearthandharvest:street_corn` | - | **no** | no row / no | - | Cooking Pot, Mixer |
| Tortilla Chip | `corn_delight:tortilla_chip` | ok | **no** | yes / yes | - | Cutting Board, Mixer, Slice and Dice |
| Void Pepper Popcorn Box | `creativedelight:void_pepper_popcorn_box` | - | ok | no row / no | own block | Crafting, Mixer |
| Wrapped Cantaloupe | `delightful:wrapped_cantaloupe` | - | ok | no row / no | Food Plate | Crafting, Mixer |

#### Salad (`salad`)

- R1 (Cannable): **Rule:** x1.25 x 8 fast servings, effects x0.75, 6 salads or 5 + vinegar; potato and maggot salads not canned (can parity 2.10) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Crafting: raw parts + bowl ([plan_food_farming.md](plan_food_farming.md) 4.15 R14)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Assorted Salad | `ends_delight:assorted_salad` | - | ok | ok | no row / no | DD placed | Crafting, Mixer |
| Bowl of Exotic Fruits | `quarkdelight:bowl_of_exotic_fruits` | ok | **no** | ok | yes / yes | - | Crafting |
| Bowl of Gleaming Salad | `farmersdelight:gleaming_salad` | **no** | ok | **no** | no row / yes | DD placed | - |
| Broccoli Salad | `veggiesdelight:broccoli_salad` | ok | **no** | ok | yes / yes | - | Crafting, Mixer |
| Caesar Salad | `veggiesdelight:cesar_salad` | ok | **no** | ok | yes / yes | - | Crafting, Mixer |
| Candied Salad | `hostiledelight:candiedsalad` | - | **no** | ok | no row / no | - | Crafting |
| Chicken Salad | `moredelight:chicken_salad` | ok | **no** | ok | yes / yes | - | Crafting, Mixer |
| Coleslaw | `veggiesdelight:coleslaw` | ok | **no** | ok | yes / yes | - | Crafting, Mixer |
| Cucumber Salad | `vintagedelight:cucumber_salad` | ok | **no** | ok | yes / yes | - | Crafting, Mixer |
| End Mixed Salad | `ends_delight:end_mixed_salad` | - | ok | ok | no row / no | DD placed | Crafting, Mixer |
| Field Salad | `delightful:field_salad` | ok | ok | ok | yes / yes | DD placed | Crafting, Mixer |
| Fruit Salad | `farmersdelight:fruit_salad` | ok | ok | ok | yes / yes | DD placed, coaster | Crafting, Sequenced assembly |
| Hops Salad | `hearthandharvest:hops_salad` | **no** | **no** | ok | no row / yes | - | Crafting, Mixer |
| Inky Caps Salad | `fungidelight:inky_caps_salad` | **no** | **no** | ok | no row / yes | - | Crafting, Mixer |
| Lush Moss Salad | `quarkdelight:lush_moss_salad` | ok | **no** | ok | yes / yes | - | Crafting, Mixer |
| Maggot Salad | `alexsdelight:maggot_salad` | ok | ok | ok | no / no | DD placed | Crafting, Mixer |
| Mango Salad | `fruitsdelight:mango_salad` | ok | **no** | ok | yes / yes | - | Crafting |
| Mixed Salad | `farmersdelight:mixed_salad` | ok | ok | ok | yes / yes | DD placed, coaster | Crafting, Mixer |
| Nether Salad | `farmersdelight:nether_salad` | ok | ok | ok | yes / yes | DD placed, coaster | Crafting, Mixer |
| Potato Salad | `rusticdelight:potato_salad` | ok | **no** | ok | no / no | - | Crafting, Mixer |
| Sea Salad | `oceanic_delight:sea_salad` | - | **no** | ok | no row / no | - | Crafting, Mixer |
| Seagrass Salad | `oceansdelight:seagrass_salad` | - | ok | ok | no row / no | DD placed | Crafting, Mixer |
| Squid Salad | `oceanic_delight:squid_salad` | - | **no** | ok | no row / no | - | Crafting, Mixer |
| Sweet Salad | `rusticdelight:sweet_salad` | **no** | **no** | ok | no row / yes | - | Crafting |
| Turnip Salad | `veggiesdelight:turnip_salad` | ok | **no** | ok | yes / yes | - | Crafting, Mixer |

#### Soup (`soup`)

No direct members; see the subfamilies.

#### Soup (`soup/soup`)

- R1 (Cannable): **Rule:** x1.25 x 8 servings, effects x0.75, 6 soups or 3 + salt or broth; 4 skipped (can parity 2.11) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Supplementaries jar: every soup and stew is a jar fluid ([TODO](todo/todo.csv) dishes/ingredients #13)
- R3 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R4 (Recipe shape by station): **Rule:** Cooking Pot (Mixer mirrors it) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)
- R5 (Recipe shape by station): **Rule:** Heatless: shapeless `_manual_only` craft with bone broth, one more main ingredient than the pot ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)

| Member | Id | R1 | R2 | R3 | R4 | R5 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|
| Acacia Blossom Soup | `alexsdelight:acacia_blossom_soup` | ok | ok | ok | ok | ok | yes / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Adzuki Soup | `neapolitan:adzuki_stew` | ok | ok | ok | ok | **no** | yes / yes | Supp. jar | Cooking Pot, Mixer |
| Amberveil Soup | `endersdelight:amberveil_stew` | **no** | ok | ok | ok | **no** | no row / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Aurora Soup | `hostiledelight:aurorasoup` | - | ok | ok | ok | **no** | no row / no | Supp. jar | Cooking Pot, Mixer |
| Beetroot Soup | `minecraft:beetroot_soup` | ok | ok | ok | ok | **no** | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Bell Pepper Soup | `rusticdelight:bell_pepper_soup` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Bone Broth | `farmersdelight:bone_broth` | ok | ok | ok | ok | **no** | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer, Spout |
| Broccoli Soup | `veggiesdelight:broccoli_soup` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Cactus Soup | `delightful:cactus_soup` | **no** | ok | ok | ok | **no** | no row / yes | DD placed, Supp. jar | Cooking Pot, Mixer |
| Carrot Soup | `moredelight:carrot_soup` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Cauliflower Soup | `veggiesdelight:cauliflower_soup` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Cave Soup | `miners_delight:cave_soup` | **no** | ok | ok | ok | ok | no row / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Cavern Explorer Soup | `quarkdelight:cavern_explorer_stew` | ok | ok | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Crafting, Mixer |
| Chorus Soup | `endersdelight:chorus_stew` | ok | ok | ok | ok | **no** | yes / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Creamy Morel Soup | `fungidelight:creamy_morel_soup` | **no** | ok | ok | ok | ok | no row / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Creamy Onion Soup | `brewinandchewin:creamy_onion_soup` | ok | ok | ok | ok | ok | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Dragon's Breath and Chorus Soup | `ends_delight:dragon_breath_and_chorus_soup` | - | ok | ok | ok | **no** | no row / no | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Endermite Soup | `endersdelight:endermite_stew` | ok | ok | ok | ok | **no** | yes / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Glimmering Chowder | `hostiledelight:glimmeringchowder` | - | ok | ok | ok | **no** | no row / no | Supp. jar | Cooking Pot, Mixer |
| Miso with Bamboo Sprouts | `quarkdelight:miso_with_bamboo_sprouts` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Mushroom Soup | `minecraft:mushroom_stew` | ok | ok | ok | ok | **no** | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Oatmeal | `vintagedelight:oatmeal` | ok | ok | ok | ok | **no** | yes / yes | Supp. jar | Cooking Pot, Mixer |
| Pickle Soup | `vintagedelight:pickle_soup` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Potato Soup | `largemeals:potato_soup` | **no** | ok | ok | ok | ok | no row / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Red Soup | `largemeals:red_soup` | **no** | ok | ok | ok | ok | no row / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Slime Soup | `hostiledelight:slimestew` | - | ok | ok | **no** | - | no row / no | Supp. jar | Crafting, Mixer |
| Sopa De Macaco | `alexsmobs:sopa_de_macaco` | ok | ok | ok | **no** | - | yes / yes | Supp. jar | Crafting, Mixer |
| Suspicious Soup | `minecraft:suspicious_stew` | **no** | ok | ok | **no** | - | no / yes | coaster, Supp. jar | Crafting, Mixer, fungidelight:effect_stew |
| Tomato Egg Soup | `largemeals:tomato_egg_soup` | **no** | ok | ok | ok | ok | no row / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Vegetable Soup | `farmersdelight:vegetable_soup` | ok | ok | ok | ok | ok | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |

#### Stew (`soup/stew`)

- R1 (Cannable): **Rule:** x1.25 x 8 servings, effects x0.75, 6 soups or 3 + salt or broth; 4 skipped (can parity 2.11) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Supplementaries jar: every soup and stew is a jar fluid ([TODO](todo/todo.csv) dishes/ingredients #13)
- R3 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R4 (Recipe shape by station): **Rule:** Cooking Pot (Mixer mirrors it) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)
- R5 (Recipe shape by station): **Rule:** Heatless: shapeless `_manual_only` craft with bone broth, one more main ingredient than the pot ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)

| Member | Id | R1 | R2 | R3 | R4 | R5 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|
| Baked Cod Stew | `farmersdelight:baked_cod_stew` | ok | ok | ok | ok | ok | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Bat Stew | `miners_delight:bat_soup` | **no** | ok | ok | ok | ok | no row / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Beef Stew | `farmersdelight:beef_stew` | ok | ok | ok | ok | ok | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Blazing Chili | `farmersrespite:blazing_chili` | ok | ok | ok | ok | **no** | yes / yes | DD placed, Supp. jar | Cooking Pot, Mixer |
| Cacciatore | `veggiesdelight:cacciatore` | ok | ok | ok | ok | **no** | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Cactus Chili | `delightful:cactus_chili` | **no** | ok | ok | ok | **no** | no row / yes | DD placed, Supp. jar | Cooking Pot, Mixer |
| Calamari Stew | `rusticdelight:calamari_soup` | **no** | ok | ok | ok | ok | no row / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Caviar Noodle Stew | `oceanic_delight:fish_egg_noodle_soup` | - | ok | ok | ok | ok | no row / no | Supp. jar | Cooking Pot, Crafting, Mixer |
| Chicken Stew | `farmersdelight:chicken_soup` | ok | ok | ok | ok | ok | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Corn Stew | `corn_delight:corn_soup` | ok | ok | ok | ok | ok | yes / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer, Spout |
| Enderman Gristle Stew | `ends_delight:enderman_gristle_stew` | - | ok | ok | ok | ok | no row / no | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Fig Chicken Stew | `fruitsdelight:fig_chicken_stew` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Fish Stew | `farmersdelight:fish_stew` | ok | ok | ok | ok | **no** | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Garlic Chicken Stew | `veggiesdelight:garlic_chicken_stew` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Ghostly Chili | `vintagedelight:ghostly_chili` | ok | ok | ok | ok | **no** | yes / yes | Supp. jar | Cooking Pot, Mixer |
| Glow Squid Stew | `oceanic_delight:glow_squid_stew` | - | ok | ok | ok | **no** | no row / no | Supp. jar | Cooking Pot, Crafting, Mixer |
| Insect Stew | `miners_delight:insect_stew` | **no** | ok | ok | ok | ok | no row / yes | Supp. jar | Cooking Pot, Crafting, Mixer |
| Kangaroo Stew | `alexsdelight:kangaroo_stew` | ok | ok | ok | ok | ok | yes / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Mushroom Stew Bottle | `creativedelight:mushroom_stew_bottle` | - | ok | ok | **no** | - | no row / no | Supp. jar | Mixer |
| Pork Stew | `farmersdelight:noodle_soup` | ok | ok | ok | ok | ok | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Pufferfish Stew | `largemeals:pufferfish_broth` | **no** | ok | ok | ok | ok | no row / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Pumpkin Stew | `farmersdelight:pumpkin_soup` | ok | ok | ok | ok | ok | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Rabbit Stew | `minecraft:rabbit_stew` | ok | ok | ok | ok | **no** | yes / yes | DD placed, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Shrimp Stew | `oceanic_delight:shrimp_stew` | - | ok | ok | ok | **no** | no row / no | Supp. jar | Cooking Pot, Crafting, Mixer |
| Shulker Stew | `ends_delight:shulker_soup` | - | ok | ok | ok | ok | no row / no | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Sinigang | `delightful:sinigang` | ok | ok | ok | ok | **no** | yes / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Strider Moss Stew | `nethersdelight:strider_moss_stew` | ok | ok | ok | ok | **no** | yes / yes | DD placed, Supp. jar | Cooking Pot, Crafting, Mixer |
| Suspicious Stew Bottle | `creativedelight:suspicious_stew_bottle` | - | ok | ok | **no** | - | no row / no | Supp. jar | Mixer |
| Turnip Beef Stew | `veggiesdelight:turnip_beef_stew` | ok | ok | ok | ok | ok | yes / yes | Supp. jar | Cooking Pot, Crafting, Mixer |

#### Meal (`meal`)

No direct members; see the subfamilies.

#### Meat meal (`meal/meat`)

- R1 (Cannable): **Rule:** Pastas only: 2 -> 4 servings of 0.75 (placeholder); per item, can parity 2.12 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cooking Pot (Mixer mirrors it), plate meals included ([plan_food_farming.md](plan_food_farming.md) 4.15 R13)
- R4 (Recipe shape by station): **Rule:** Heatless: a pot meal is also a shapeless `_manual_only` craft from cooked forms (one more main) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Biscuits and Gravy | `hearthandharvest:biscuits_and_gravy` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Carrotmite | `hostiledelight:carrotmite` | - | **no** | **no** | - | no row / no | - | Crafting, Mixer |
| Chicken Curry | `largemeals:chicken_curry` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Coffee-Braised Beef | `rusticdelight:coffee_braised_beef` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Crafting, Mixer |
| Cooked Rice with Beef | `moredelight:cooked_rice_with_beef` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Cooked Rice with Chicken Cuts | `moredelight:cooked_rice_with_chicken_cuts` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Cooked Rice with Porkchop | `moredelight:cooked_rice_with_porkchop` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Creamy Pasta with Chicken Cuts | `moredelight:creamy_pasta_with_chicken_cuts` | ok | **no** | ok | ok | yes / yes | - | Cooking Pot, Crafting, Mixer |
| Creamy Pasta with Ham | `moredelight:creamy_pasta_with_ham` | ok | **no** | ok | ok | yes / yes | - | Cooking Pot, Crafting, Mixer |
| Diced Potatoes with Beef | `moredelight:diced_potatoes_with_beef` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Diced Potatoes with Chicken Cuts | `moredelight:diced_potatoes_with_chicken_cuts` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Diced Potatoes with Porkchop | `moredelight:diced_potatoes_with_porkchop` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Duck Noodles | `abnormals_delight:duck_noodles` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |
| End Chicken Curry | `endersdelight:chicken_curry` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Ender Bamboo Rice | `ends_delight:ender_bamboo_rice` | - | ok | ok | ok | no row / no | Food Plate | Cooking Pot, Crafting, Mixer |
| Ender Congee | `ends_delight:ender_congee` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Ender Noodle | `ends_delight:ender_noodle` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Ender Paella | `endersdelight:ender_paella` | ok | ok | ok | ok | no / no | DD placed | Cooking Pot, Crafting, Mixer |
| Grilled Strider | `nethersdelight:grilled_strider` | ok | ok | ok | **no** | no / no | DD placed | Cooking Pot, Mixer |
| Hearty Lunch | `largemeals:hearty_lunch` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Kangaroo Pasta | `alexsdelight:kangaroo_pasta` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |
| Lychee Chicken | `fruitsdelight:lychee_chicken` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Mitey Meal | `hostiledelight:miteymeal` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Mutton Chops with Truffle | `fungidelight:mutton_chops_with_truffle` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Orange Chicken | `fruitsdelight:orange_chicken` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Orange Marinated Pork | `fruitsdelight:orange_marinated_pork` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Pad Thai | `vintagedelight:pad_thai` | ok | **no** | ok | ok | yes / yes | - | Cooking Pot, Crafting, Mixer |
| Pasta with Meatballs | `farmersdelight:pasta_with_meatballs` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |
| Pasta with Mutton Chop | `farmersdelight:pasta_with_mutton_chop` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |
| Pineapple Marinated Pork | `fruitsdelight:pineapple_marinated_pork` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Pork Marsala with Mushrooms | `fungidelight:pork_marsala_with_mushrooms` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Rabbit with Morels | `fungidelight:rabbit_with_morels` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Roasted Dragon Steak | `ends_delight:roasted_dragon_steak` | - | ok | **no** | - | no row / no | DD placed | Crafting, Mixer |
| Roasted Mutton Chops | `farmersdelight:roasted_mutton_chops` | ok | ok | **no** | - | no / no | DD placed | Crafting, Mixer, Sequenced assembly |
| Seasoned Arthropods | `miners_delight:seasoned_arthropods` | - | **no** | **no** | - | no row / no | - | Crafting, Mixer |
| Steak and Broccoli | `veggiesdelight:steak_and_broccoli` | ok | **no** | **no** | - | no / no | - | Crafting, Mixer |
| Steak and Potatoes | `farmersdelight:steak_and_potatoes` | ok | ok | **no** | - | no / no | DD placed | Crafting, Mixer, Sequenced assembly |
| Steak with Mushrooms | `fungidelight:steak_with_mushrooms` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Steamed Beef | `oceanic_delight:steamed_beef` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Stir Fried Shulker Meat | `ends_delight:stir_fried_shulker_meat` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Tamale | `hearthandharvest:tamale` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Tea Curry | `farmersrespite:tea_curry` | ok | ok | ok | **no** | no / no | DD placed | Cooking Pot, Mixer |
| Turnip Cake | `veggiesdelight:turnip_cake` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Crafting, Mixer |
| Warped Moldy Meat | `nethersdelight:warped_moldy_meat` | ok | ok | **no** | - | no / no | DD placed | Crafting, Mixer |
| Weird Caviar | `miners_delight:weird_caviar` | - | **no** | **no** | - | no row / no | - | Crafting, Mixer |

#### Fish meal (`meal/fish`)

- R1 (Cannable): **Rule:** Pastas only: 2 -> 4 servings of 0.75 (placeholder); per item, can parity 2.12 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cooking Pot (Mixer mirrors it), plate meals included ([plan_food_farming.md](plan_food_farming.md) 4.15 R13)
- R4 (Recipe shape by station): **Rule:** Heatless: a pot meal is also a shapeless `_manual_only` craft from cooked forms (one more main) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Black Cod | `farmersrespite:black_cod` | ok | ok | **no** | - | no / no | DD placed | Crafting, Mixer |
| Cheesy Fish Pasta | `brewinandchewin:cheesy_pasta` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |
| Cod Deluxe | `largemeals:cod_deluxe` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Cooked Whole Crab | `quarkdelight:cooked_whole_crab` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Crab Pasta | `quarkdelight:crab_pasta` | ok | **no** | ok | ok | yes / yes | - | Cooking Pot, Crafting, Mixer |
| Fish and Chips | `veggiesdelight:fish_and_chips` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Garlic Baked Cod | `veggiesdelight:garlic_baked_cod` | ok | **no** | **no** | - | no / no | - | Crafting, Mixer |
| Globular Rice | `oceanic_delight:globular_rice` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Glowing Ink Pasta | `hostiledelight:glowpasta` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Grilled Salmon | `farmersdelight:grilled_salmon` | ok | ok | **no** | - | no / no | DD placed | Crafting, Mixer, Sequenced assembly |
| Guardian Ross | `hostiledelight:guardianross` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Guardian Sashimi | `hostiledelight:guardiansashimi` | - | **no** | **no** | - | no row / no | - | Crafting, Mixer |
| Kelp Encrusted Cod | `creativedelight:kelp_encrusted_cod` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Lobster Pasta | `alexsdelight:lobster_pasta` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |
| Pasta with Eyeball | `oceanic_delight:pasta_with_eyeball` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Perch with Mushrooms | `abnormals_delight:perch_with_mushrooms` | ok | ok | ok | **no** | no / no | DD placed | Cooking Pot, Mixer |
| Pike with Beetroot | `abnormals_delight:pike_with_beetroot` | ok | ok | ok | **no** | no / no | DD placed | Cooking Pot, Mixer |
| Shrimp Rice | `oceanic_delight:shrimp_rice` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Shrimp-Fried Rice | `alexsmobs:shrimp_fried_rice` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Mixer |
| Spiked Tartare | `hostiledelight:guardiantartar` | - | **no** | **no** | - | no row / no | - | Crafting, Mixer |
| Squid Ink Pasta | `farmersdelight:squid_ink_pasta` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |
| Squid and Pickles | `oceanic_delight:squid_and_pickles` | - | **no** | **no** | - | no row / no | - | Crafting, Mixer |

#### Vegetable meal (`meal/veggie`)

- R1 (Cannable): **Rule:** Pastas only: 2 -> 4 servings of 0.75 (placeholder); per item, can parity 2.12 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cooking Pot (Mixer mirrors it), plate meals included ([plan_food_farming.md](plan_food_farming.md) 4.15 R13)
- R4 (Recipe shape by station): **Rule:** Heatless: a pot meal is also a shapeless `_manual_only` craft from cooked forms (one more main) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Adzuki Curry | `neapolitan:adzuki_curry` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Crafting, Mixer |
| Amberveiled Curry | `endersdelight:amberveiled_curry` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Bell Pepper Pasta | `rusticdelight:bell_pepper_pasta` | ok | **no** | ok | ok | yes / yes | - | Cooking Pot, Crafting, Mixer |
| Braised Sea Pickle | `oceansdelight:braised_sea_pickle` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Cornbread Stuffing | `corn_delight:cornbread_stuffing` | ok | ok | ok | **no** | yes / yes | DD placed | Cooking Pot, Mixer |
| Creamed Corn | `corn_delight:creamed_corn` | ok | ok | ok | **no** | yes / yes | DD placed | Cooking Pot, Mixer |
| Creamy Gnocchi | `veggiesdelight:potato_noodles` | ok | **no** | ok | **no** | yes / yes | - | Cooking Pot, Mixer |
| Egg Fried Rice | `farmersdelight:fried_rice` | ok | ok | ok | ok | no / no | DD placed, coaster | Cooking Pot, Crafting, Mixer |
| Garlic Rice with Cauliflower | `veggiesdelight:garlic_rice_with_cauliflower` | ok | **no** | **no** | - | no / no | - | Crafting, Mixer |
| Glazed Carrots | `hearthandharvest:glazed_carrots` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Mashed Potatoes | `moredelight:mashed_potatoes` | **no** | **no** | ok | ok | no / yes | - | Cooking Pot, Crafting, Mixer |
| Mashed Sweet Potatoes | `veggiesdelight:mashed_potatoes` | **no** | **no** | ok | ok | no / yes | - | Cooking Pot, Crafting, Mixer |
| Mushroom Rice | `farmersdelight:mushroom_rice` | ok | ok | ok | ok | no / no | DD placed | Cooking Pot, Crafting, Mixer |
| Pasta with Broccoli | `veggiesdelight:pasta_with_broccoli` | ok | **no** | ok | ok | yes / yes | - | Cooking Pot, Crafting, Mixer |
| Pasta with Mushroom Sauce | `largemeals:pasta_with_mushroom_sauce` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Pasta with Veggieballs | `miners_delight:pasta_with_veggieballs` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |
| Ratatouille | `farmersdelight:ratatouille` | **no** | ok | ok | ok | no / yes | DD placed | Cooking Pot, Crafting, Mixer |
| Rice and Vegetables | `veggiesdelight:rice_and_vegetables` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Crafting, Mixer |
| Roasted Vegetables | `veggiesdelight:roasted_vegetables` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Crafting, Mixer |
| Truffle Pasta | `fungidelight:truffle_pasta` | **no** | **no** | ok | ok | no row / yes | - | Cooking Pot, Crafting, Mixer |
| Vegan Steak and Potatoes | `miners_delight:vegan_steak_and_potatoes` | - | ok | **no** | - | no row / no | DD placed | Crafting, Mixer |
| Vegetable Noodles | `farmersdelight:vegetable_noodles` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |

#### Fruit meal (`meal/fruit`)

- R1 (Cannable): **Rule:** Pastas only: 2 -> 4 servings of 0.75 (placeholder); per item, can parity 2.12 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cooking Pot (Mixer mirrors it), plate meals included ([plan_food_farming.md](plan_food_farming.md) 4.15 R13)
- R4 (Recipe shape by station): **Rule:** Heatless: a pot meal is also a shapeless `_manual_only` craft from cooked forms (one more main) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Overnight Oats | `vintagedelight:overnight_oats` | ok | **no** | **no** | - | no / no | - | Crafting, vintagedelight:fermenting |

#### Other meal (`meal/other`)

- R1 (Cannable): **Rule:** Pastas only: 2 -> 4 servings of 0.75 (placeholder); per item, can parity 2.12 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Cooking Pot (Mixer mirrors it), plate meals included ([plan_food_farming.md](plan_food_farming.md) 4.15 R13)
- R4 (Recipe shape by station): **Rule:** Heatless: a pot meal is also a shapeless `_manual_only` craft from cooked forms (one more main) ([recipes_cooking.md](recipes_cooking.md) heatless meal rule)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Cheese Pasta | `vintagedelight:cheese_pasta` | ok | **no** | ok | ok | yes / yes | - | Cooking Pot, Crafting, Mixer |
| Coconut Curry | `delightful:coconut_curry` | ok | **no** | **no** | - | no / no | - | Mixer |
| Escargot | `abnormals_delight:escargot` | ok | ok | **no** | - | no / no | Food Plate | Mixer |
| Macaroni and Cheese | `hearthandharvest:macaroni_and_cheese` | - | **no** | ok | **no** | no row / no | - | Cooking Pot, Mixer |
| Pearl Pasta | `endersdelight:pearl_pasta` | ok | ok | ok | ok | yes / yes | DD placed | Cooking Pot, Crafting, Mixer |
| Slabdish | `abnormals_delight:slabdish` | ok | ok | **no** | - | no / no | DD placed | Mixer |
| Veil of Flames Risotto | `endersdelight:veil_of_flames_risotto` | - | ok | ok | ok | no row / no | DD placed | Cooking Pot, Crafting, Mixer |

#### Feast (`feast`)

No direct members; see the subfamilies.

#### Feast block (`feast/whole`)

- R1 (Cannable): **Rule:** 1 placed feast block -> 6 servings (placeholder; can parity 2.14) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Planned:** Sequenced assembly (roast chicken, shepherd's pie, honey glazed ham...) ([TODO](todo/todo.csv) dishes/meals #5)
- R4 (Recipe shape by station): **Planned:** Cooked in the Oven (hoglin feast first; all feasts in the pot and oven?) ([TODO](todo/todo.csv) dishes/meals #20)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Baklava | `delightful:baklava` | - | ok | **no** | ok | no row / no | own block | Crafting, Oven |
| Bell Pepper Medley | `rusticdelight:bell_pepper_medley` | ok | ok | **no** | **no** | yes / yes | own block | Crafting |
| Cat Food Bowl | `cozys-improved-cats:cat_food_bowl` | - | ok | **no** | **no** | no row / no | own block | Crafting |
| Dark Bell Pepper Medley | `rusticdelight:dark_bell_pepper_medley` | - | ok | **no** | **no** | no row / yes | own block | Crafting |
| Dragon Meat Stew | `ends_delight:dragon_meat_stew_block` | - | ok | **no** | **no** | no row / yes | own block | Cooking Pot, Crafting, Mixer |
| Glazed Arachnid Limbs | `miners_delight:glazed_arachnid_limbs` | - | ok | **no** | **no** | no row / yes | own block | Crafting |
| Gleaming Salad | `farmersdelight:gleaming_salad_block` | - | ok | **no** | **no** | no row / no | own block | Crafting |
| Grilled Shulker | `ends_delight:grilled_shulker_block` | - | ok | **no** | **no** | no row / yes | own block | Crafting |
| Guardian Stew | `oceansdelight:guardian_soup` | - | ok | **no** | **no** | no row / yes | own block | Cooking Pot, Mixer |
| Honey Glazed Ham | `farmersdelight:honey_glazed_ham_block` | - | ok | ok | **no** | no row / yes | own block | Crafting, Sequenced assembly |
| Legendary Roll Medley | `roll_delight:legendary_roll_medley` | - | ok | ok | **no** | no row / no | own block | Crafting, Sequenced assembly |
| Mushroom Pot Pie | `largemeals:mushroom_pot_pie_block` | - | ok | ok | **no** | no row / yes | own block | Cooking Pot, Crafting, Mixer, Sequenced assembly |
| Mythical Roll Medley | `roll_delight:mythical_roll_medley` | - | ok | ok | **no** | no row / no | own block | Crafting, Sequenced assembly |
| Omurice | `largemeals:omurice_block` | - | ok | ok | **no** | no row / yes | own block | Cooking Pot, Crafting, Mixer, Sequenced assembly |
| Pale Bell Pepper Medley | `rusticdelight:pale_bell_pepper_medley` | - | ok | **no** | **no** | no row / yes | own block | Crafting |
| Pineapple Fried Rice | `fruitsdelight:pineapple_fried_rice` | - | ok | **no** | **no** | no row / yes | own block | Cooking Pot, Mixer |
| Rice Roll Medley | `farmersdelight:rice_roll_medley_block` | - | ok | ok | **no** | no row / no | own block | Crafting, Sequenced assembly |
| Rice Roll Royale | `rusticdelight:rice_roll_royale` | - | ok | ok | **no** | no row / no | own block | Crafting, Sequenced assembly |
| Roast Chicken | `farmersdelight:roast_chicken_block` | - | ok | ok | **no** | no row / yes | own block | Crafting, Sequenced assembly |
| Roasted Rack of Mutton | `largemeals:roasted_mutton_rack_block` | - | ok | ok | **no** | no row / yes | own block | Cooking Pot, Crafting, Mixer, Sequenced assembly |
| Royal Food 1 | `fantasyfurniture:decorations/royal_food_0` | - | ok | **no** | **no** | no row / no | own block | - |
| Royal Food 2 | `fantasyfurniture:decorations/royal_food_1` | - | ok | **no** | **no** | no row / no | own block | - |
| Royal Platter | `fantasyfurniture:decorations/royal_platter` | - | ok | **no** | **no** | no row / no | own block | - |
| Shepherd's Pie | `farmersdelight:shepherds_pie_block` | - | ok | ok | **no** | no row / yes | own block | Crafting, Sequenced assembly |
| Steamed Dragon Egg | `ends_delight:steamed_dragon_egg_block` | - | ok | **no** | **no** | no row / yes | own block | Cooking Pot, Crafting, Mixer |
| Stuffed Cantaloupe | `delightful:stuffed_cantaloupe_block` | - | ok | **no** | **no** | no row / yes | own block | Cooking Pot, Mixer |
| Stuffed Pumpkin | `farmersdelight:stuffed_pumpkin_block` | - | ok | **no** | **no** | no row / yes | own block | Cooking Pot, Mixer |
| Stuffed Squid | `miners_delight:stuffed_squid` | - | ok | **no** | **no** | no row / yes | own block | Cooking Pot, Mixer |
| Veggie Meatloaf | `miners_delight:fake_meatloaf` | - | ok | **no** | **no** | no row / yes | own block | Cooking Pot, Mixer |
| Venthyr Food 1 | `fantasyfurniture:decorations/venthyr_food_0` | - | ok | **no** | **no** | no row / no | own block | - |
| Venthyr Food 2 | `fantasyfurniture:decorations/venthyr_food_1` | - | ok | **no** | **no** | no row / no | own block | - |
| Venthyr Platter | `fantasyfurniture:decorations/venthyr_platter` | - | ok | **no** | **no** | no row / no | own block | - |

#### Feast serving (`feast/serving`)

- R1 (Cannable): **Rule:** 1 placed feast block -> 6 servings (placeholder; can parity 2.14) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** none: taken from the feast block with a bowl; JEI has a page for it ([plan_food_farming.md](plan_food_farming.md) 4.15 R14)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Bowl of Dragon Meat Stew | `ends_delight:dragon_meat_stew` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Bowl of Guardian Stew | `oceansdelight:bowl_of_guardian_soup` | **no** | ok | - | no row / yes | DD placed, Supp. jar | Mixer |
| Bowl of Mushroom Pot Pie | `largemeals:mushroom_pot_pie` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Bowl of Omurice | `largemeals:omurice` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Bowl of Paella | `oceanic_delight:bowl_of_paella` | - | **no** | - | no row / no | - | Mixer |
| Bowl of Pineapple Fried Rice | `fruitsdelight:bowl_of_pineapple_fried_rice` | ok | **no** | - | yes / yes | - | Mixer |
| Bowl of Roasted Rack of Mutton | `largemeals:roasted_mutton_rack` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Bowl of Steamed Dragon Egg | `ends_delight:steamed_dragon_egg` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Bowl of Stuffed Cantaloupe | `delightful:stuffed_cantaloupe` | **no** | ok | - | no row / yes | DD placed | - |
| Bowl of Stuffed Pumpkin | `farmersdelight:stuffed_pumpkin` | ok | ok | - | yes / yes | DD placed, coaster | Mixer |
| Bowl of Stuffed Shulker | `endersdelight:stuffed_shulker_bowl` | ok | ok | - | yes / yes | DD placed | Mixer |
| Bowl of Stuffed Squid | `miners_delight:bowl_of_stuffed_squid` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Fiery Fondue | `brewinandchewin:fiery_fondue` | ok | ok | - | no / no | DD placed, coaster | Mixer |
| Plate of Dragon Leg with Sauce | `ends_delight:dragon_leg_with_sauce` | - | ok | - | no row / no | DD placed | Mixer |
| Plate of Glazed Arachnid Limbs | `miners_delight:plate_of_glazed_arachnid_limbs` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Plate of Grilled Shulker | `ends_delight:grilled_shulker` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Plate of Honey Glazed Ham | `farmersdelight:honey_glazed_ham` | ok | ok | - | yes / yes | DD placed | Mixer |
| Plate of Roast Chicken | `farmersdelight:roast_chicken` | ok | ok | - | yes / yes | DD placed | Mixer |
| Plate of Shepherd's Pie | `farmersdelight:shepherds_pie` | ok | ok | - | yes / yes | DD placed | Mixer |
| Plate of Stuffed Hoglin Ham | `nethersdelight:plate_of_stuffed_hoglin_ham` | ok | ok | - | yes / yes | DD placed | Mixer |
| Plate of Stuffed Hoglin Roast | `nethersdelight:plate_of_stuffed_hoglin_roast` | **no** | ok | - | yes / no | DD placed | Mixer |
| Plate of Stuffed Hoglin Snout | `nethersdelight:plate_of_stuffed_hoglin_snout` | **no** | ok | - | yes / no | DD placed | Mixer |
| Plate of Stuffed Pufferfish | `oceanic_delight:plate_of_stuffed_pufferfish` | - | **no** | - | no row / no | - | Mixer |
| Plate of Veggie Meatloaf | `miners_delight:plate_of_fake_meatloaf` | **no** | ok | - | no row / yes | DD placed | Mixer |
| Stuffed Black Bell Pepper | `rusticdelight:stuffed_bell_pepper_black` | **no** | **no** | - | no row / yes | - | Cooking Pot, Mixer |
| Stuffed Pink Bell Pepper | `rusticdelight:stuffed_bell_pepper_pink` | **no** | **no** | - | no row / yes | - | Cooking Pot, Mixer |

#### Drink (`drink`)

No direct members; see the subfamilies.

#### Juice (`drink/juice`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Planned:** Inputs per bottle by hand, Kettle, Create mixing and IE Mixer; machines cheaper than hand ([TODO](todo/todo.csv) food/drinks #8)
- R4 (Recipe shape by station): **Rule:** Every juice has a Kettle recipe, dearer by hand ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [TODO](todo/todo.csv) drinks #25)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Bayberry Juice | `fruitsdelight:bayberry_soup` | ok | ok | **no** | ok | yes / yes | Supp. jar | Cooking Pot, Kettle, Spout |
| Blueberry Juice | `hearthandharvest:blueberry_juice` | - | **no** | **no** | ok | no row / no | - | Apple Press, Kettle, Spout |
| Cantaloupe Juice | `fruitsdelight:hamimelon_juice` | ok | **no** | **no** | ok | no / no | - | Cooking Pot, Crafting, Kettle, Spout |
| Carrot Juice | `veggiesdelight:carrot_juice` | ok | ok | **no** | ok | no / no | Supp. jar | Bottling Machine, Cooking Pot, Kettle, Spout |
| Cherry Juice | `hearthandharvest:cherry_juice` | - | **no** | **no** | ok | no row / no | - | Apple Press, Kettle, Spout |
| Chorus Juice | `endersdelight:chorus_juice` | ok | ok | **no** | ok | no / no | DD placed | Bottling Machine, Cooking Pot, Crafting, Kettle, Spout |
| Dandelion Juice | `veggiesdelight:dandelion_juice` | ok | ok | **no** | ok | no / no | Supp. jar | Bottling Machine, Cooking Pot, Kettle, Spout |
| Glow Berry Juice | `hearthandharvest:glow_berry_juice` | - | **no** | **no** | ok | no row / no | - | Apple Press, Kettle, Spout |
| Hawberry Juice | `creativedelight:hawberry_juice` | - | **no** | **no** | ok | no row / no | - | Cooking Pot, Kettle, Spout |
| Kiwi Juice | `fruitsdelight:kiwi_juice` | ok | **no** | **no** | ok | no / no | - | Cooking Pot, Crafting, Kettle, Spout |
| Lemon Juice | `fruitsdelight:lemon_juice` | ok | **no** | **no** | ok | no / no | - | Cooking Pot, Crafting, Kettle, Spout |
| Lychee Juice | `creativedelight:lychee_juice` | - | **no** | **no** | ok | no row / no | - | Cooking Pot, Kettle, Spout |
| Mango Juice | `creativedelight:mango_juice` | - | **no** | **no** | ok | no row / no | - | Cooking Pot, Kettle, Spout |
| Mangosteen Juice | `creativedelight:mangosteen_juice` | - | **no** | **no** | ok | no row / no | - | Cooking Pot, Kettle, Spout |
| Nautilus Juice | `oceanic_delight:nautilus_juice` | - | **no** | **no** | ok | no row / no | - | Cooking Pot, Kettle, Mixer |
| Orange Juice | `fruitsdelight:orange_juice` | ok | **no** | **no** | ok | no / no | - | Cooking Pot, Crafting, Kettle, Spout |
| Peach Juice | `creativedelight:peach_juice` | - | **no** | **no** | ok | no row / no | - | Cooking Pot, Kettle, Spout |
| Pear Juice | `fruitsdelight:pear_juice` | ok | **no** | **no** | ok | no / no | - | Cooking Pot, Crafting, Kettle, Spout |
| Raspberry Juice | `hearthandharvest:raspberry_juice` | - | **no** | **no** | ok | no row / no | - | Apple Press, Kettle, Spout |
| Sea Grape Juice | `oceanic_delight:sea_grape_juice` | - | **no** | **no** | ok | no row / no | - | Cooking Pot, Crafting, Kettle, Spout |
| Sweet Berry Juice | `hearthandharvest:sweet_berry_juice` | - | **no** | **no** | ok | no row / no | - | Apple Press, Kettle, Spout |
| Turnip Juice | `veggiesdelight:turnip_water` | ok | ok | **no** | ok | no / no | Supp. jar | Bottling Machine, Cooking Pot, Kettle, Spout |

#### Smoothie (`drink/smoothie`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Crafting: 3 fruit + a glass bottle; the Mixer makes the fluid from the same fruit, a Spout fills the bottle ([smoothies.md](smoothies.md) 2)
- R4 (Recipe shape by station): **Planned:** Kettle recipes wait for the food additions ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [plan_1.4.0_build.md](plan_1.4.0_build.md) B56)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Blueberry Lemon Smoothie | `creativedelight:blueberry_lemon_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Cherry Lemon Smoothie | `creativedelight:cherry_lemon_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Cherry Smoothie | `creativedelight:cherry_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Chorus Smoothie | `creativedelight:chorus_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Cran Apple Smoothie | `creativedelight:cran_apple_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Glowberry Smoothie | `creativedelight:glowberry_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Hawberry Smoothie | `creativedelight:hawberry_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Kiwi Strawberry Smoothie | `creativedelight:kiwi_strawberry_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Mango Pineapple Smoothie | `creativedelight:mango_pineapple_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Melon Smoothie | `creativedelight:melon_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Mixed Berry Smoothie | `creativedelight:mixed_berry_smoothie` | - | **no** | ok | **no** | no row / no | - | Crafting |
| Orange Mango Smoothie | `creativedelight:orange_mango_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Orange Peach Smoothie | `creativedelight:orange_peach_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Peach Mango Smoothie | `creativedelight:peach_mango_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Pear Smoothie | `creativedelight:pear_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |
| Raspberry Peach Smoothie | `creativedelight:raspberry_peach_smoothie` | - | ok | ok | **no** | no row / no | Supp. jar | Crafting, Spout |

#### Lemonade (`drink/lemonade`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Kettle, 1 drink at a time at the best yield; the Cooking Pot, and so the Mixer, is for bulk: simpler and dearer ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [TODO](todo/todo.csv) drinks #25)
- R4 (Recipe shape by station): **Decision:** Spout from the fluid

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Blue Lemonade | `creativedelight:blue_lemonade` | ok | **no** | ok | ok | no / no | - | Kettle, Spout |
| Lemonade | `creativedelight:lemonade` | ok | **no** | ok | ok | no / no | - | Kettle, Spout |
| Oculemonade | `canned_goods:oculemonade` | ok | **no** | **no** | **no** | no / no | - | Crafting |
| Pink Lemonade | `creativedelight:pink_lemonade` | ok | **no** | ok | ok | no / no | - | Kettle, Spout |

#### Tea (`drink/tea`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Placeable with Display Delight ([TODO](todo/todo.csv) food/drinks #2, placeable #3)
- R3 (Recipe shape by station): **Planned:** Inputs per bottle by hand, Kettle, Create mixing and IE Mixer; machines cheaper than hand ([TODO](todo/todo.csv) food/drinks #8)

| Member | Id | R1 | R2 | R3 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|
| Azalea Tea | `delightful:azalea_tea` | ok | **no** | **no** | no / no | - | Cooking Pot, Kettle, Mixer |
| Bayberry Tea | `creativedelight:bayberry_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Black Tea | `farmersrespite:black_tea` | ok | ok | **no** | no / no | DD placed, Supp. jar | Kettle, Spout |
| Black Tea | `farmersrespite:long_black_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Black Tea | `farmersrespite:strong_black_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Cantaloupe Tea | `creativedelight:hamimelon_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Carrot Tea | `creativedelight:carrot_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Chorus Flower Tea | `ends_delight:chorus_flower_tea` | - | ok | **no** | no row / no | DD placed | Cooking Pot, Kettle, Mixer, Spout |
| Chorus Fruit Bubble Tea | `ends_delight:bubble_tea` | - | ok | **no** | no row / no | DD placed | Cooking Pot, Kettle, Mixer, Spout |
| Chorus Fruit Milk Tea | `ends_delight:chorus_fruit_milk_tea` | - | ok | **no** | no row / no | DD placed | Cooking Pot, Kettle, Spout |
| Chorus Tea | `delightful:ender_nectar` | ok | ok | **no** | no / no | DD placed | Cooking Pot, Kettle, Spout |
| Dandelion Tea | `farmersrespite:dandelion_tea` | ok | ok | **no** | no / no | DD placed, Supp. jar | Kettle, Spout |
| Dandelion Tea | `farmersrespite:long_dandelion_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Green Tea | `farmersrespite:green_tea` | ok | ok | **no** | no / no | DD placed, Supp. jar | Kettle, Spout |
| Green Tea | `farmersrespite:long_green_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Green Tea | `farmersrespite:strong_green_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Hawberry Tea | `fruitsdelight:hawberry_tea` | ok | **no** | **no** | no / no | - | Cooking Pot, Kettle, Mixer, Spout |
| Iced Berry Matcha Latte | `delightful:berry_matcha_latte` | ok | ok | **no** | no / no | DD placed | Crafting, Kettle, Spout |
| Kiwi Tea | `creativedelight:kiwi_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Lavender Tea | `delightful:lavender_tea` | ok | **no** | **no** | no / no | - | Cooking Pot, Kettle, Spout |
| Lemon Tea | `creativedelight:lemon_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Lychee Cherry Tea | `fruitsdelight:lychee_cherry_tea` | ok | **no** | **no** | no / no | - | Cooking Pot, Kettle, Mixer, Spout |
| Mango Tea | `fruitsdelight:mango_tea` | ok | **no** | **no** | no / no | - | Cooking Pot, Kettle, Mixer, Spout |
| Mangosteen Tea | `fruitsdelight:mangosteen_tea` | ok | **no** | **no** | no / no | - | Cooking Pot, Kettle, Mixer, Spout |
| Matcha Latte | `delightful:matcha_latte` | ok | ok | **no** | no / no | DD placed | Cooking Pot, Kettle, Mixer, Spout |
| Melon Tea | `creativedelight:melon_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Orange Tea | `creativedelight:orange_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Peach Tea | `fruitsdelight:peach_tea` | ok | **no** | **no** | no / no | - | Cooking Pot, Kettle, Mixer, Spout |
| Pear Tea | `creativedelight:pear_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Purulent Tea | `farmersrespite:long_purulent_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Purulent Tea | `farmersrespite:purulent_tea` | ok | ok | **no** | no / no | DD placed, Supp. jar | Kettle, Spout |
| Purulent Tea | `farmersrespite:strong_purulent_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Rose Hip Tea | `farmersrespite:long_rose_hip_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Rose Hip Tea | `farmersrespite:rose_hip_tea` | ok | ok | **no** | no / no | DD placed, Supp. jar | Kettle, Spout |
| Rose Hip Tea | `farmersrespite:strong_rose_hip_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Sea Pickle Tea | `hostiledelight:seacucumbertea` | - | **no** | **no** | no row / no | - | Cooking Pot, Kettle, Mixer |
| Turnip Tea | `creativedelight:turnip_tea` | - | **no** | **no** | no row / no | - | Kettle, Spout |
| Yellow Tea | `farmersrespite:long_yellow_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Yellow Tea | `farmersrespite:strong_yellow_tea` | ok | **no** | **no** | no / no | - | Kettle, Spout |
| Yellow Tea | `farmersrespite:yellow_tea` | ok | ok | **no** | no / no | DD placed, Supp. jar | Kettle, Spout |

#### Coffee (`drink/coffee`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Kettle, 1 drink at a time at the best yield; the Cooking Pot, and so the Mixer, is for bulk: simpler and dearer ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [TODO](todo/todo.csv) drinks #25)
- R4 (Recipe shape by station): **Decision:** Spout from the fluid

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Cherry Blossom Coffee | `rusticdelight:cherry_blossom_coffee` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Kettle, Mixer, Spout |
| Chocolate Coffee | `rusticdelight:chocolate_coffee` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Crafting, Kettle, Mixer, Spout |
| Cloud Latte | `quarkdelight:cloud_latte` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Kettle, Mixer |
| Coffee | `rusticdelight:coffee` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Kettle, Mixer, Spout |
| Dark Coffee | `rusticdelight:dark_coffee` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Kettle, Mixer, Spout |
| Honey Coffee | `rusticdelight:honey_coffee` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Crafting, Kettle, Mixer, Spout |
| Milk Coffee | `rusticdelight:milk_coffee` | ok | **no** | ok | ok | no / no | - | Cooking Pot, Crafting, Kettle, Mixer, Spout |
| Pumpkin Coffee | `rusticdelight:pumpkin_coffee` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Kettle, Mixer, Spout |
| Syrup Coffee | `rusticdelight:syrup_coffee` | - | **no** | ok | ok | no row / no | - | Cooking Pot, Crafting, Kettle, Mixer, Spout |

#### Milk drink (`drink/milk`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Kettle, 1 drink at a time at the best yield; the Cooking Pot, and so the Mixer, is for bulk: simpler and dearer ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [TODO](todo/todo.csv) drinks #25)
- R4 (Recipe shape by station): **Decision:** Spout from the fluid

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Adzuki Milkshake | `neapolitan:adzuki_milkshake` | ok | ok | **no** | ok | no / no | Supp. jar | Crafting, Spout |
| Banana Milkshake | `neapolitan:banana_milkshake` | ok | ok | **no** | ok | no / no | Supp. jar | Crafting, Spout |
| Chocolate Milk Bottle | `hearthandharvest:chocolate_milk_bottle` | - | **no** | ok | **no** | no row / no | - | Crafting, Kettle |
| Chocolate Milkshake | `neapolitan:chocolate_milkshake` | ok | ok | **no** | ok | no / no | Supp. jar | Crafting, Spout |
| Hot Chocolate | `create_confectionery:hot_chocolate_bottle` | ok | **no** | ok | ok | no / no | - | Kettle, Spout |
| Mango Milkshake | `fruitsdelight:mango_milkshake` | ok | **no** | ok | **no** | no / no | - | Cooking Pot, Kettle, Mixer |
| Matcha Milkshake | `delightful:matcha_milkshake` | - | ok | **no** | **no** | no row / no | DD placed | Crafting |
| Mint Milkshake | `neapolitan:mint_milkshake` | ok | ok | **no** | ok | no / no | Supp. jar | Crafting, Spout |
| Salmonberry Milkshake | `delightful:salmonberry_milkshake` | - | ok | **no** | **no** | no row / no | DD placed | Crafting |
| Soothing Hot Chocolate | `create_confectionery:soothing_hot_chocolate` | ok | **no** | ok | **no** | no / no | - | Crafting, Kettle |
| Strawberry Milkshake | `neapolitan:strawberry_milkshake` | ok | ok | **no** | ok | no / no | Supp. jar | Crafting, Spout |
| Vanilla Milkshake | `neapolitan:vanilla_milkshake` | ok | ok | **no** | ok | no / no | Supp. jar | Crafting, Spout |

#### Soda and cider (`drink/soda`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)

| Member | Id | R1 | R2 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|
| Apple Cider | `farmersrespite:long_apple_cider` | ok | ok | no / no | coaster | Bottling Machine, Kettle, Spout |
| Apple Cider | `farmersrespite:strong_apple_cider` | ok | ok | no / no | coaster | Bottling Machine, Kettle, Spout |
| Dragon's Breath Soda | `ends_delight:dragon_breath_soda` | - | ok | no row / no | DD placed | Crafting, Spout |
| Reef-Cola | `canned_goods:reef_cola` | ok | **no** | no / no | - | Crafting |
| Soda | `canned_goods:soda` | ok | **no** | no / no | - | Crafting |

#### Warm drink (`drink/warm`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Kettle, 1 drink at a time at the best yield; the Cooking Pot, and so the Mixer, is for bulk: simpler and dearer ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [TODO](todo/todo.csv) drinks #25)
- R4 (Recipe shape by station): **Decision:** Spout from the fluid
- R5 (Other (values, uses)): **Rule:** Tea values: 1 hunger, 0.2 modifier, always drinkable, 32 per stack, the bottle comes back; own effects kept (CD startup creativedelight/drinks.js) ([TODO](todo/todo.csv) food/drinks #14)

| Member | Id | R1 | R2 | R3 | R4 | R5 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|
| Apple Cider | `farmersdelight:apple_cider` | ok | ok | ok | ok | **no** | no / no | DD placed, coaster | Bottling Machine, Cooking Pot, Kettle, Mixer, Spout |
| Hot Cocoa | `farmersdelight:hot_cocoa` | - | ok | ok | ok | ok | no row / no | DD placed, coaster, Supp. jar | Cooking Pot, Kettle, Mixer, Spout |
| Hot Cocoa | `farmersrespite:strong_hot_cocoa` | - | **no** | ok | ok | ok | no row / no | - | Kettle, Spout |

#### Other drink (`drink/other`)

- R1 (Cannable): **Rule:** 4 drinks -> 4 servings (placeholder); per item, can parity 2.15 ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Kettle, 1 drink at a time at the best yield; the Cooking Pot, and so the Mixer, is for bulk: simpler and dearer ([plan_food_farming.md](plan_food_farming.md) 4.15 R19; [TODO](todo/todo.csv) drinks #25)
- R4 (Recipe shape by station): **Decision:** Spout from the fluid

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Creamy Corn Drink | `corn_delight:creamy_corn_drink` | ok | ok | ok | ok | no / no | DD placed | Cooking Pot, Kettle, Mixer, Spout |
| Goat Milk Bottle | `hearthandharvest:goat_milk_bottle` | - | **no** | **no** | ok | no row / no | - | Spout |
| Honey Bottle | `minecraft:honey_bottle` | ok | ok | **no** | ok | yes / yes | coaster, Supp. jar | Apple Press, Cooking Pot, Crafting, Keg (pouring), Mixer, Spout |
| Honey Jar | `vintagedelight:honey_jar` | ok | ok | **no** | **no** | no / no | own block, coaster | Crafting |
| Mana in a Bottle | `botania:mana_bottle` | ok | **no** | **no** | **no** | no / no | - | Mana Pool |
| Nut Milk Bottle | `vintagedelight:nut_milk_bottle` | ok | ok | ok | ok | no / no | Supp. jar | Cooking Pot, Crafting, Kettle, Mixer, Spout |
| Nut Milk Jar | `vintagedelight:nut_milk_jar` | - | ok | **no** | **no** | no row / no | own block, coaster, Supp. jar | Cooking Pot, Crafting, Mixer |
| Root Beer | `hearthandharvest:root_beer` | - | **no** | **no** | ok | no row / no | - | Keg, Spout |
| Syrup | `rusticdelight:syrup` | - | **no** | **no** | ok | no row / no | - | Mixer, Spout, creativedelight:cauldron_boiling |

#### Alcohol (`alcohol`)

No direct members; see the subfamilies.

#### Wine (`alcohol/wine`)

- R1 (Cannable): **Rule:** Per item, can parity 2.16 (sheet only, no can section) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Rule:** Own block, while sneaking (Vinery bottles) ([placeable_food.md](placeable_food.md) 1)
- R3 (Recipe shape by station): **Rule:** Fermentation Barrel (grapes: 12 grapes, 4 stomps -> 4 bottles) ([plan_food_farming.md](plan_food_farming.md) 4.15 R20)
- R4 (Other (values, uses)): **Rule:** Half a rotten shank (1 hunger), no saturation, always drinkable, Intoxication and Nausea ([alcohol.md](alcohol.md) 11)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| A Bottle of 'Creepers Crush' | `vinery:creepers_crush` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| A Bottle of 'Mojang Noir' | `vinery:bottle_mojang_noir` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| A Bottle of 'Villagers Fright' | `vinery:villagers_fright` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Aegis Wine | `vinery:aegis_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Apple Wine | `vinery:apple_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Blueberry Wine | `hearthandharvest:blueberry_wine` | - | - | ok | **no** | no row / no | - | Fermentation Barrel, Spout |
| Bolvar Wine | `vinery:bolvar_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Chenet Wine | `vinery:chenet_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Cherry Wine | `vinery:cherry_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Chorus Fruit Wine | `ends_delight:chorus_fruit_wine` | - | - | ok | **no** | no row / no | DD placed | Fermentation Barrel, Spout |
| Chorus Wine | `vinery:chorus_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Clark Wine | `vinery:clark_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Cristel Wine | `vinery:cristel_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Eiswein | `vinery:eiswein` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Glow Berry Wine | `hearthandharvest:glow_berry_wine` | - | - | ok | **no** | no row / no | - | Fermentation Barrel, Spout |
| Hard Cider | `vinery:apple_cider` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Jellie Wine | `vinery:jellie_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Jo's Special Mixture | `vinery:jo_special_mixture` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Kelp Cider | `vinery:kelp_cider` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Lemon Wine | `hearthandharvest:lemon_wine` | - | - | ok | **no** | no row / no | - | Fermentation Barrel, Spout |
| Magnetic Wine | `vinery:magnetic_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Mellohi Wine | `vinery:mellohi_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Melon Wine | `hearthandharvest:melon_wine` | - | - | ok | **no** | no row / no | - | Fermentation Barrel, Spout |
| Miss Lilitus Wine | `vinery:lilitu_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Noir Wine | `vinery:noir_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Praetorian Wine | `vinery:praetorian_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Raspberry Wine | `hearthandharvest:raspberry_wine` | - | - | ok | **no** | no row / no | - | Fermentation Barrel, Spout |
| Red Wine | `vinery:red_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Solaris Wine | `vinery:solaris_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Stal Wine | `vinery:stal_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Strad Wine | `vinery:strad_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Sun-Kissed Wine | `vinery:glowing_wine` | ok | ok | ok | **no** | no / no | own block, sneak, coaster | Fermentation Barrel |
| Sweet Berry Wine | `hearthandharvest:sweet_berry_wine` | - | - | ok | **no** | no row / no | - | Fermentation Barrel, Spout |

#### Brew (`alcohol/brew`)

- R1 (Cannable): **Rule:** Per item, can parity 2.16 (sheet only, no can section) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Keg, poured into a tankard (Spout mirrors the pour) ([plan_food_farming.md](plan_food_farming.md) 4.15 R20)
- R4 (Other (values, uses)): **Rule:** Half a rotten shank (1 hunger), no saturation, always drinkable, Intoxication and Nausea ([alcohol.md](alcohol.md) 11)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Beer | `brewinandchewin:beer` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Dragon Brew | `brewinandchewin:dragon_brew` | - | ok | ok | **no** | no row / no | coaster | Keg, Keg (pouring), Spout |
| Kombucha | `brewinandchewin:kombucha` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Mead | `brewinandchewin:mead` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Moonshine | `hearthandharvest:moonshine` | - | **no** | **no** | **no** | no row / no | - | Keg, Spout |
| Pale Jane | `brewinandchewin:pale_jane` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Rice Wine | `brewinandchewin:rice_wine` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Steel-Toe Stout | `brewinandchewin:steel_toe_stout` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Strongroot Ale | `brewinandchewin:strongroot_ale` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |

#### Spirit (`alcohol/spirit`)

- R1 (Cannable): **Rule:** Per item, can parity 2.16 (sheet only, no can section) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Keg ([plan_food_farming.md](plan_food_farming.md) 4.15 R20)
- R4 (Other (values, uses)): **Rule:** Half a rotten shank (1 hunger), no saturation, always drinkable, Intoxication and Nausea ([alcohol.md](alcohol.md) 11)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Bottle of Wodka | `tmted:bottle_of_wodka` | ok | **no** | **no** | **no** | no / no | - | Bottling Machine |
| Red Rum | `brewinandchewin:red_rum` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Saccharine Rum | `brewinandchewin:saccharine_rum` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Vodka | `brewinandchewin:vodka` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |

#### Mixed drink (`alcohol/mixed`)

- R1 (Cannable): **Rule:** Per item, can parity 2.16 (sheet only, no can section) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Keg, from other drinks ([plan_food_farming.md](plan_food_farming.md) 4.15 R20)
- R4 (Other (values, uses)): **Rule:** Half a rotten shank (1 hunger), no saturation, always drinkable, Intoxication and Nausea ([alcohol.md](alcohol.md) 11)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Bellini Cocktail | `fruitsdelight:bellini_cocktail` | ok | **no** | ok | **no** | no / no | - | Keg, Keg (pouring), Spout |
| Bloody Mary | `brewinandchewin:bloody_mary` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Dread Nog | `brewinandchewin:dread_nog` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Egg Grog | `brewinandchewin:egg_grog` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Glittering Grenadine | `brewinandchewin:glittering_grenadine` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Salty Folly | `brewinandchewin:salty_folly` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |
| Withering Dross | `brewinandchewin:withering_dross` | ok | ok | ok | **no** | no / no | coaster | Keg, Keg (pouring), Spout |

#### Golden food (`golden`)

- R1 (Cannable): **Rule:** 2 golden + honey -> 10 servings at x0.25 (effects x0.333; can parity 2.17) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Crafting: the food in 8 gold (real gold only, rose gold counts); every golden food but the apple takes 8 gold nuggets (owner, 2026-11-02, [food.md](food.md) 3.16; was 8 gold ingots) ([recipes_cooking.md](recipes_cooking.md) 2.4)
- R4 (Recipe shape by station): **Decision:** Heated Mixer: the food + 6 gold, and Arc Furnace: the food + 5 gold, for every golden food (stated only for carrot and apple, [recipes_cooking.md](recipes_cooking.md) 2.4; TODO dishes/meals #9 built it on every gold tag)

| Member | Id | R1 | R2 | R3 | R4 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|
| Blazing Apple | `hostiledelight:blazingapple` | - | **no** | **no** | **no** | no row / no | - | Crafting |
| Copper Carrot | `miners_delight:copper_carrot` | - | **no** | **no** | **no** | no row / no | - | Crafting |
| Glowing Apple | `hostiledelight:glowapple` | - | **no** | **no** | **no** | no row / no | - | Crafting |
| Golden Apple | `minecraft:golden_apple` | ok | ok | ok | ok | yes / yes | coaster, Supp. jar | Arc Furnace, Crafting, Disenchanter, Mixer |
| Golden Baked Potato | `goldenfood:golden_baked_potato` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Beetroot | `goldenfood:golden_beetroot` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Bread | `goldenfood:golden_bread` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cake | `goldenfood:golden_cake` | - | ok | ok | ok | no row / no | own block | Arc Furnace, Crafting, Mixer |
| Golden Cake Slice | `goldenfood:golden_cake_slice` | - | **no** | **no** | **no** | no row / no | - | Cutting Board, Slice and Dice |
| Golden Carrot | `minecraft:golden_carrot` | ok | ok | ok | ok | yes / yes | coaster | Arc Furnace, Crafting, Mixer |
| Golden Chorus Fruit | `goldenfood:golden_chorus_fruit` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cooked Beef | `goldenfood:golden_cooked_beef` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cooked Chicken | `goldenfood:golden_cooked_chicken` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cooked Cod | `goldenfood:golden_cooked_cod` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cooked Mutton | `goldenfood:golden_cooked_mutton` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cooked Porkchop | `goldenfood:golden_cooked_porkchop` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cooked Rabbit | `goldenfood:golden_cooked_rabbit` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cooked Salmon | `goldenfood:golden_cooked_salmon` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Cookie | `goldenfood:golden_cookie` | ok | ok | ok | ok | yes / yes | Supp. jar | Arc Furnace, Crafting, Mixer |
| Golden Dried Kelp | `goldenfood:golden_dried_kelp` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Glow Berries | `goldenfood:golden_glow_berries` | ok | ok | ok | ok | yes / yes | Supp. jar | Arc Furnace, Crafting, Mixer |
| Golden Melon Slice | `minecraft:glistering_melon_slice` | **no** | ok | ok | ok | no row / yes | coaster | Arc Furnace, Crafting, Mixer |
| Golden Moss Clump | `immersive_weathering:golden_moss_clump` | ok | **no** | ok | **no** | yes / yes | - | Crafting |
| Golden Nutritional Bar | `miners_delight:golden_nutritional_bar` | **no** | **no** | ok | **no** | no row / yes | - | Crafting |
| Golden Pumpkin Pie | `goldenfood:golden_pumpkin_pie` | ok | **no** | ok | ok | yes / yes | - | Arc Furnace, Crafting, Mixer |
| Golden Roll | `roll_delight:golden_roll` | - | **no** | ok | ok | no row / no | - | Arc Furnace, Crafting, Mixer |
| Golden Roll Slice | `roll_delight:golden_roll_slice` | - | **no** | **no** | **no** | no row / no | - | Cutting Board, Slice and Dice |
| Golden Sweet Berries | `goldenfood:golden_sweet_berries` | ok | ok | ok | ok | yes / yes | Supp. jar | Arc Furnace, Crafting, Mixer |

#### Enchanted golden food (`golden/enchanted`)

- R1 (Cannable): **Rule:** 2 golden + honey -> 10 servings at x0.25 (effects x0.333; can parity 2.17) ([can_parity.md](can_parity.md))
- R2 (Placeable): **Planned:** Every food family is placeable; which placement each group gets is decided in the display delight plan ([plan_food_farming.md](plan_food_farming.md) 4.15 R2, R18)
- R3 (Recipe shape by station): **Rule:** Gilded (enchanted golden) apple: sequenced assembly on a golden apple, 8 loops of 1 gold ingot, 125 mB liquid XP, pressing (owner, 2026-11-03; was 4 loops of a gold block and 250 mB) ([recipes_cooking.md](recipes_cooking.md) 2.4)
- R4 (Recipe shape by station): **Rule:** Every other enchanted golden food but the cake: the same assembly on its golden form; the anvil and the Golden Food Enchantment are removed (owner 2026-11-02 ([golden_food.md](golden_food.md) 3.4))
- R5 (Recipe shape by station): **Rule:** Enchanted golden cake: no recipe (upstream had none) ([golden_food.md](golden_food.md) 3.4)

| Member | Id | R1 | R2 | R3 | R4 | R5 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|---|---|---|
| Gilded Apple | `minecraft:enchanted_golden_apple` | ok | ok | ok | - | - | yes / yes | coaster, Supp. jar | Sequenced assembly |
| Gilded Baked Potato | `goldenfood:enchanted_golden_baked_potato` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Beetroot | `goldenfood:enchanted_golden_beetroot` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Bread | `goldenfood:enchanted_golden_bread` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cake Slice | `goldenfood:enchanted_golden_cake_slice` | - | **no** | - | **no** | - | no row / no | - | Cutting Board, Slice and Dice |
| Gilded Carrot | `goldenfood:enchanted_golden_carrot` | ok | ok | - | ok | - | yes / yes | coaster | Sequenced assembly |
| Gilded Chorus Fruit | `goldenfood:enchanted_golden_chorus_fruit` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cooked Beef | `goldenfood:enchanted_golden_cooked_beef` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cooked Chicken | `goldenfood:enchanted_golden_cooked_chicken` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cooked Cod | `goldenfood:enchanted_golden_cooked_cod` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cooked Mutton | `goldenfood:enchanted_golden_cooked_mutton` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cooked Porkchop | `goldenfood:enchanted_golden_cooked_porkchop` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cooked Rabbit | `goldenfood:enchanted_golden_cooked_rabbit` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cooked Salmon | `goldenfood:enchanted_golden_cooked_salmon` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Cookie | `goldenfood:enchanted_golden_cookie` | ok | ok | - | ok | - | yes / yes | Supp. jar | Sequenced assembly |
| Gilded Dried Kelp | `goldenfood:enchanted_golden_dried_kelp` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Glow Berries | `goldenfood:enchanted_golden_glow_berries` | ok | ok | - | ok | - | yes / yes | Supp. jar | Sequenced assembly |
| Gilded Melon Slice | `goldenfood:enchanted_golden_melon_slice` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Moss Clump | `immersive_weathering:enchanted_golden_moss_clump` | ok | **no** | - | **no** | - | yes / yes | - | - |
| Gilded Pumpkin Pie | `goldenfood:enchanted_golden_pumpkin_pie` | ok | **no** | - | ok | - | yes / yes | - | Sequenced assembly |
| Gilded Sweet Berries | `goldenfood:enchanted_golden_sweet_berries` | ok | ok | - | ok | - | yes / yes | Supp. jar | Sequenced assembly |

#### Can (`can`)

- R1 (Recipe shape by station): **Rule:** Recipes that use a can are manual only: `_manual_only` id (NCH `cans` argument; Create and auto-crafters skip them) ([can_parity.md](can_parity.md) 8, 2026-10-21)

| Member | Id | R1 | Can | Placeable | Stations |
|---|---|---|---|---|---|
| Canned Acacia Blossom Soup | `creativedelight:canned_acacia_blossom_soup` | - | no row / no | - | Crafting |
| Canned Adzuki Bun | `creativedelight:canned_adzuki_bun` | - | no row / no | - | Crafting |
| Canned Adzuki Soup | `creativedelight:canned_adzuki_stew` | - | no row / no | - | Crafting |
| Canned Amberveil Soup | `creativedelight:canned_amberveil_stew` | - | no row / no | - | Crafting |
| Canned Ancient Fruit | `creativedelight:canned_ancient_fruit` | - | no row / no | - | Crafting |
| Canned Apple | `creativedelight:canned_apple` | - | no row / no | - | Crafting |
| Canned Apple Pie Filling | `creativedelight:canned_apple_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Apples | `canned_goods:canned_apples` | - | no row / no | - | - |
| Canned Baked Cod Stew | `creativedelight:canned_baked_cod_stew` | - | no row / no | - | Crafting |
| Canned Baked Durian | `creativedelight:canned_baked_durian` | - | no row / no | - | Crafting |
| Canned Baked Pear | `creativedelight:canned_baked_pear` | - | no row / no | - | Crafting |
| Canned Baked Potato | `canned_goods:canned_baked_potato` | - | no row / no | - | Crafting |
| Canned Baked Sweet Potato | `creativedelight:canned_baked_sweet_potato` | - | no row / no | - | Crafting |
| Canned Banana | `creativedelight:canned_banana` | - | no row / no | - | Crafting |
| Canned Bat Stew | `creativedelight:canned_bat_soup` | - | no row / no | - | Crafting |
| Canned Bayberries | `creativedelight:canned_bayberry` | - | no row / no | - | Crafting |
| Canned Bayberry Cookies | `creativedelight:canned_bayberry_cookie` | - | no row / no | - | Crafting |
| Canned Bayberry Juice | `creativedelight:canned_bayberry_soup` | - | no row / no | - | Crafting |
| Canned Beef Stew | `creativedelight:canned_beef_stew` | - | no row / no | - | Crafting |
| Canned Beetroot | `creativedelight:canned_beetroot` | - | no row / no | - | Crafting |
| Canned Beetroot Soup | `creativedelight:canned_ce_beetroot_soup` | - | no row / no | - | Crafting |
| Canned Beetroots | `canned_goods:canned_beets` | - | no row / no | - | - |
| Canned Bell Pepper | `creativedelight:canned_bell_pepper` | - | no row / no | - | Crafting |
| Canned Bell Pepper Medley | `creativedelight:canned_bell_pepper_medley` | - | no row / no | - | Crafting |
| Canned Bell Pepper Pasta | `creativedelight:canned_bell_pepper_pasta` | - | no row / no | - | Crafting |
| Canned Bell Pepper Soup | `creativedelight:canned_bell_pepper_soup` | - | no row / no | - | Crafting |
| Canned Blazing Chili | `creativedelight:canned_blazing_chili` | - | no row / no | - | Crafting |
| Canned Blobfish | `creativedelight:canned_blobfish` | - | no row / no | - | Crafting |
| Canned Blueberries | `creativedelight:canned_blueberry` | - | no row / no | - | Crafting |
| Canned Blueberry Pie Filling | `creativedelight:canned_blueberry_pie_filling` | ok | no row / no | - | Crafting |
| Canned Boiled Blue Pickerelweed | `creativedelight:canned_boiled_blue_pickerelweed` | - | no row / no | - | Crafting |
| Canned Boiled Corn | `creativedelight:canned_boiled_corn` | - | no row / no | - | Crafting |
| Canned Boiled Purple Pickerelweed | `creativedelight:canned_boiled_purple_pickerelweed` | - | no row / no | - | Crafting |
| Canned Bone Broth | `creativedelight:canned_bone_broth` | - | no row / no | - | Crafting |
| Canned Bread | `canned_goods:canned_beetroot_soup` | - | no row / no | - | - |
| Canned Bread | `canned_goods:canned_bread` | - | no row / no | - | Crafting |
| Canned Broccoli | `creativedelight:canned_broccoli` | - | no row / no | - | Crafting |
| Canned Broccoli Salad | `creativedelight:canned_broccoli_salad` | - | no row / no | - | Crafting |
| Canned Broccoli Soup | `creativedelight:canned_broccoli_soup` | - | no row / no | - | Crafting |
| Canned Cabbage | `creativedelight:canned_cabbage` | - | no row / no | - | Crafting |
| Canned Cacciatore | `creativedelight:canned_cacciatore` | - | no row / no | - | Crafting |
| Canned Cactus Chili | `creativedelight:canned_cactus_chili` | - | no row / no | - | Crafting |
| Canned Cactus Flesh | `creativedelight:canned_cactus_flesh` | - | no row / no | - | Crafting |
| Canned Cactus Soup | `creativedelight:canned_cactus_soup` | - | no row / no | - | Crafting |
| Canned Cactus Steak | `creativedelight:canned_cooked_cactus_steak` | - | no row / no | - | Crafting |
| Canned Caesar Salad | `creativedelight:canned_cesar_salad` | - | no row / no | - | Crafting |
| Canned Cake | `canned_goods:canned_cake` | - | no row / no | - | Crafting |
| Canned Calamari Stew | `creativedelight:canned_calamari_soup` | - | no row / no | - | Crafting |
| Canned Cantaloupe | `creativedelight:canned_cantaloupe` | - | no row / no | - | Crafting |
| Canned Caramel Popcorn | `creativedelight:canned_caramel_popcorn` | - | no row / no | - | Crafting |
| Canned Carrot | `creativedelight:canned_carrot` | - | no row / no | - | Crafting |
| Canned Carrot Soup | `creativedelight:canned_carrot_soup` | - | no row / no | - | Crafting |
| Canned Cauliflower | `creativedelight:canned_cauliflower` | - | no row / no | - | Crafting |
| Canned Cauliflower Soup | `creativedelight:canned_cauliflower_soup` | - | no row / no | - | Crafting |
| Canned Cave Soup | `creativedelight:canned_cave_soup` | - | no row / no | - | Crafting |
| Canned Caviar | `creativedelight:canned_caviar` | - | no row / no | - | Crafting |
| Canned Chalky Cheese | `creativedelight:canned_red_mushroom_cheese` | - | no row / no | - | Cooking Pot, Mixer |
| Canned Cheese Pasta | `creativedelight:canned_cheese_pasta` | - | no row / no | - | Crafting |
| Canned Cheese Pizza | `creativedelight:canned_cheese_pizza` | - | no row / no | - | Crafting |
| Canned Cheese Slices | `creativedelight:canned_cheese_slice` | - | no row / no | - | Cooking Pot, Mixer |
| Canned Cheesy Fish Pasta | `creativedelight:canned_cheesy_pasta` | - | no row / no | - | Crafting |
| Canned Cherries | `creativedelight:canned_cherry` | - | no row / no | - | Crafting |
| Canned Cherry Cookies | `creativedelight:canned_cherry_cookie` | - | no row / no | - | Crafting |
| Canned Cherry Pie Filling | `creativedelight:canned_cherry_pie_filling` | ok | no row / no | - | Crafting |
| Canned Chicken Salad | `creativedelight:canned_chicken_salad` | - | no row / no | - | Crafting |
| Canned Chicken Stew | `creativedelight:canned_chicken_soup` | - | no row / no | - | Crafting |
| Canned Chocolate Pie Filling | `creativedelight:canned_chocolate_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Chorus Fruit | `canned_goods:canned_chorus_fruits` | - | no row / no | - | Crafting |
| Canned Chorus Pie Filling | `creativedelight:canned_chorus_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Chorus Soup | `creativedelight:canned_chorus_stew` | - | no row / no | - | Crafting |
| Canned Coffee Berries | `creativedelight:canned_coffee_berries` | - | no row / no | - | Crafting |
| Canned Coleslaw | `creativedelight:canned_coleslaw` | - | no row / no | - | Crafting |
| Canned Cooked Calamari | `creativedelight:canned_cooked_calamari` | - | no row / no | - | Crafting |
| Canned Cooked Catfish | `creativedelight:canned_cooked_catfish` | - | no row / no | - | Crafting |
| Canned Cooked Chicken | `canned_goods:canned_chicken` | - | no row / no | - | Crafting |
| Canned Cooked Cod | `canned_goods:canned_fish` | - | no row / no | - | Crafting |
| Canned Cooked Inky Cap | `creativedelight:canned_cooked_inky_cap` | - | no row / no | - | Crafting |
| Canned Cooked Lionfish | `creativedelight:canned_cooked_lionfish` | - | no row / no | - | Crafting |
| Canned Cooked Mutten | `canned_goods:canned_cooked_mutten` | - | no row / no | - | Crafting |
| Canned Cooked Nether Wart | `creativedelight:canned_cooked_nether_wart` | - | no row / no | - | Crafting |
| Canned Cooked Perch | `creativedelight:canned_cooked_perch` | - | no row / no | - | Crafting |
| Canned Cooked Pike | `creativedelight:canned_cooked_pike` | - | no row / no | - | Crafting |
| Canned Cooked Pork | `canned_goods:canned_pork` | - | no row / no | - | Crafting |
| Canned Cooked Rabbit | `canned_goods:canned_cooked_rabbit` | - | no row / no | - | Crafting |
| Canned Cooked Rice | `creativedelight:canned_cooked_rice` | - | no row / no | - | Crafting |
| Canned Cooked Salmon | `canned_goods:canned_cooked_salmon` | - | no row / no | - | Crafting |
| Canned Cookies | `canned_goods:canned_cookies` | - | no row / no | - | Crafting |
| Canned Corn | `creativedelight:canned_corn` | - | no row / no | - | Crafting |
| Canned Corn Stew | `creativedelight:canned_corn_soup` | - | no row / no | - | Crafting |
| Canned Cornbread Stuffing | `creativedelight:canned_cornbread_stuffing` | - | no row / no | - | Crafting |
| Canned Crab Pasta | `creativedelight:canned_crab_pasta` | - | no row / no | - | Crafting |
| Canned Cranberries | `creativedelight:canned_cranberry` | - | no row / no | - | Crafting |
| Canned Cranberry Cookies | `creativedelight:canned_cranberry_cookie` | - | no row / no | - | Crafting |
| Canned Creamed Corn | `creativedelight:canned_creamed_corn` | - | no row / no | - | Crafting |
| Canned Creamy Gnocchi | `creativedelight:canned_potato_noodles` | - | no row / no | - | Crafting |
| Canned Creamy Morel Soup | `creativedelight:canned_creamy_morel_soup` | - | no row / no | - | Crafting |
| Canned Creamy Onion Soup | `creativedelight:canned_creamy_onion_soup` | - | no row / no | - | Crafting |
| Canned Creamy Pasta with Chicken | `creativedelight:canned_creamy_chicken_pasta` | - | no row / no | - | Crafting |
| Canned Creamy Pasta with Ham | `creativedelight:canned_creamy_ham_pasta` | - | no row / no | - | Crafting |
| Canned Cucumber | `creativedelight:canned_cucumber` | - | no row / no | - | Crafting |
| Canned Cucumber Salad | `creativedelight:canned_cucumber_salad` | - | no row / no | - | Crafting |
| Canned Cyan Cheese | `creativedelight:canned_warped_cheese` | - | no row / no | - | Cooking Pot, Mixer |
| Canned Dark Bell Pepper Medley | `creativedelight:canned_dark_bell_pepper_medley` | - | no row / no | - | Crafting |
| Canned Dragon Meat Stew | `creativedelight:canned_dragon_meat_stew` | - | no row / no | - | Crafting |
| Canned Dried Banana | `creativedelight:canned_dried_banana` | - | no row / no | - | Crafting |
| Canned Dried Kelp | `canned_goods:canned_dried_kelp` | - | no row / no | - | Crafting |
| Canned Dried Persimmon | `creativedelight:canned_dried_persimmon` | - | no row / no | - | Crafting |
| Canned Dumplings | `creativedelight:canned_dumplings` | - | no row / no | - | Crafting |
| Canned Durian | `creativedelight:canned_durian` | - | no row / no | - | Crafting |
| Canned Durian Pie Filling | `creativedelight:canned_durian_pie_filling` | - | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Endermite Soup | `creativedelight:canned_endermite_stew` | - | no row / no | - | Crafting |
| Canned Exotic Fruits | `creativedelight:canned_bowl_of_exotic_fruits` | - | no row / no | - | Crafting |
| Canned Field Salad | `creativedelight:canned_field_salad` | - | no row / no | - | Crafting |
| Canned Fig Chicken Stew | `creativedelight:canned_fig_chicken_stew` | - | no row / no | - | Crafting |
| Canned Fig Pie Filling | `creativedelight:canned_fig_pie_filling` | - | no row / no | - | Crafting |
| Canned Figs | `creativedelight:canned_fig` | - | no row / no | - | Crafting |
| Canned Fish Stew | `creativedelight:canned_fish_stew` | - | no row / no | - | Crafting |
| Canned Flaxen Cheese | `creativedelight:canned_flaxen_cheese` | - | no row / no | - | Cooking Pot, Mixer |
| Canned Flying Fish | `creativedelight:canned_flying_fish` | - | no row / no | - | Crafting |
| Canned Fruit Salad | `creativedelight:canned_fruit_salad` | - | no row / no | - | Crafting |
| Canned Garlic Chicken Stew | `creativedelight:canned_garlic_chicken_stew` | - | no row / no | - | Crafting |
| Canned Ghost Pepper | `creativedelight:canned_ghost_pepper` | - | no row / no | - | Crafting |
| Canned Ghostly Chili | `creativedelight:canned_ghostly_chili` | - | no row / no | - | Crafting |
| Canned Gilded Apple | `creativedelight:canned_enchanted_golden_apple` | - | no row / no | - | Crafting |
| Canned Gilded Baked Potato | `creativedelight:canned_enchanted_golden_baked_potato` | - | no row / no | - | Crafting |
| Canned Gilded Beetroot | `creativedelight:canned_enchanted_golden_beetroot` | - | no row / no | - | Crafting |
| Canned Gilded Bread | `creativedelight:canned_enchanted_golden_bread` | - | no row / no | - | Crafting |
| Canned Gilded Carrot | `creativedelight:canned_enchanted_golden_carrot` | - | no row / no | - | Crafting |
| Canned Gilded Chorus Fruit | `creativedelight:canned_enchanted_golden_chorus_fruit` | - | no row / no | - | Crafting |
| Canned Gilded Cooked Beef | `creativedelight:canned_enchanted_golden_cooked_beef` | - | no row / no | - | Crafting |
| Canned Gilded Cooked Chicken | `creativedelight:canned_enchanted_golden_cooked_chicken` | - | no row / no | - | Crafting |
| Canned Gilded Cooked Cod | `creativedelight:canned_enchanted_golden_cooked_cod` | - | no row / no | - | Crafting |
| Canned Gilded Cooked Mutton | `creativedelight:canned_enchanted_golden_cooked_mutton` | - | no row / no | - | Crafting |
| Canned Gilded Cooked Porkchop | `creativedelight:canned_enchanted_golden_cooked_porkchop` | - | no row / no | - | Crafting |
| Canned Gilded Cooked Rabbit | `creativedelight:canned_enchanted_golden_cooked_rabbit` | - | no row / no | - | Crafting |
| Canned Gilded Cooked Salmon | `creativedelight:canned_enchanted_golden_cooked_salmon` | - | no row / no | - | Crafting |
| Canned Gilded Cookie | `creativedelight:canned_enchanted_golden_cookie` | - | no row / no | - | Crafting |
| Canned Gilded Dried Kelp | `creativedelight:canned_enchanted_golden_dried_kelp` | - | no row / no | - | Crafting |
| Canned Gilded Glow Berries | `creativedelight:canned_enchanted_golden_glow_berries` | - | no row / no | - | Crafting |
| Canned Gilded Melon Slice | `creativedelight:canned_enchanted_golden_melon_slice` | - | no row / no | - | Crafting |
| Canned Gilded Moss Clump | `creativedelight:canned_enchanted_golden_moss_clump` | - | no row / no | - | Crafting |
| Canned Gilded Pumpkin Pie | `creativedelight:canned_enchanted_golden_pumpkin_pie` | - | no row / no | - | Crafting |
| Canned Gilded Sweet Berries | `creativedelight:canned_enchanted_golden_sweet_berries` | - | no row / no | - | Crafting |
| Canned Glazed Arachnid Limbs | `creativedelight:canned_glazed_arachnid_limbs` | - | no row / no | - | Crafting |
| Canned Gleaming Salad | `creativedelight:canned_gleaming_salad` | - | no row / no | - | Crafting |
| Canned Glow Berries | `canned_goods:canned_glow_berries` | - | no row / no | - | - |
| Canned Glow Berries | `creativedelight:canned_glow_berry` | - | no row / no | - | Crafting |
| Canned Golden Apple | `creativedelight:canned_golden_apple` | - | no row / no | - | Crafting |
| Canned Golden Apples | `canned_goods:canned_golden_apples` | - | no row / no | - | - |
| Canned Golden Baked Potato | `creativedelight:canned_golden_baked_potato` | - | no row / no | - | Crafting |
| Canned Golden Beetroot | `creativedelight:canned_golden_beetroot` | - | no row / no | - | Crafting |
| Canned Golden Bread | `creativedelight:canned_golden_bread` | - | no row / no | - | Crafting |
| Canned Golden Carrot | `creativedelight:canned_ce_golden_carrot` | - | no row / no | - | Crafting |
| Canned Golden Carrots | `canned_goods:canned_golden_carrot` | - | no row / no | - | - |
| Canned Golden Carrots | `canned_goods:canned_pumpkin_pie` | - | no row / no | - | - |
| Canned Golden Chorus Fruit | `creativedelight:canned_golden_chorus_fruit` | - | no row / no | - | Crafting |
| Canned Golden Cooked Beef | `creativedelight:canned_golden_cooked_beef` | - | no row / no | - | Crafting |
| Canned Golden Cooked Chicken | `creativedelight:canned_golden_cooked_chicken` | - | no row / no | - | Crafting |
| Canned Golden Cooked Cod | `creativedelight:canned_golden_cooked_cod` | - | no row / no | - | Crafting |
| Canned Golden Cooked Mutton | `creativedelight:canned_golden_cooked_mutton` | - | no row / no | - | Crafting |
| Canned Golden Cooked Porkchop | `creativedelight:canned_golden_cooked_porkchop` | - | no row / no | - | Crafting |
| Canned Golden Cooked Rabbit | `creativedelight:canned_golden_cooked_rabbit` | - | no row / no | - | Crafting |
| Canned Golden Cooked Salmon | `creativedelight:canned_golden_cooked_salmon` | - | no row / no | - | Crafting |
| Canned Golden Cookie | `creativedelight:canned_golden_cookie` | - | no row / no | - | Crafting |
| Canned Golden Dried Kelp | `creativedelight:canned_golden_dried_kelp` | - | no row / no | - | Crafting |
| Canned Golden Glow Berries | `creativedelight:canned_golden_glow_berries` | - | no row / no | - | Crafting |
| Canned Golden Melon Slice | `creativedelight:canned_glistering_melon_slice` | - | no row / no | - | Crafting |
| Canned Golden Moss Clump | `creativedelight:canned_golden_moss_clump` | - | no row / no | - | Crafting |
| Canned Golden Nutritional Bar | `creativedelight:canned_golden_nutritional_bar` | - | no row / no | - | Crafting |
| Canned Golden Pumpkin Pie | `creativedelight:canned_golden_pumpkin_pie` | - | no row / no | - | Crafting |
| Canned Golden Sweet Berries | `creativedelight:canned_golden_sweet_berries` | - | no row / no | - | Crafting |
| Canned Gongylidia | `creativedelight:canned_gongylidia` | - | no row / no | - | Crafting |
| Canned Green Tea Cookies | `creativedelight:canned_green_tea_cookie` | - | no row / no | - | Crafting |
| Canned Grilled Corn | `creativedelight:canned_grilled_corn` | - | no row / no | - | Crafting |
| Canned Grilled Shulker | `creativedelight:canned_grilled_shulker` | - | no row / no | - | Crafting |
| Canned Guardian Stew | `creativedelight:canned_guardian_soup` | - | no row / no | - | Crafting |
| Canned Hawberries | `creativedelight:canned_hawberry` | - | no row / no | - | Crafting |
| Canned Hoglin Feast | `creativedelight:canned_hoglin_feast` | - | no row / no | - | Crafting |
| Canned Honey Bottles | `canned_goods:canned_honey_bottles` | - | no row / no | - | Crafting |
| Canned Honey Cookies | `creativedelight:canned_honey_cookie` | - | no row / no | - | Crafting |
| Canned Honey Glazed Ham | `creativedelight:canned_honey_glazed_ham` | - | no row / no | - | Crafting |
| Canned Honey Glazed Porkchop | `creativedelight:canned_glazed_porkchop` | - | no row / no | - | Crafting |
| Canned Hops Salad | `creativedelight:canned_hops_salad` | - | no row / no | - | Crafting |
| Canned Inky Caps Salad | `creativedelight:canned_inky_caps_salad` | - | no row / no | - | Crafting |
| Canned Insect Stew | `creativedelight:canned_insect_stew` | - | no row / no | - | Crafting |
| Canned Jerky | `creativedelight:canned_jerky` | - | no row / no | - | Crafting |
| Canned Kangaroo Pasta | `creativedelight:canned_kangaroo_pasta` | - | no row / no | - | Crafting |
| Canned Kangaroo Stew | `creativedelight:canned_kangaroo_stew` | - | no row / no | - | Crafting |
| Canned Kimchi | `creativedelight:canned_kimchi` | - | no row / no | - | Crafting |
| Canned Kiwi | `creativedelight:canned_kiwi` | - | no row / no | - | Crafting |
| Canned Lasagna | `creativedelight:canned_lasagna` | - | no row / no | - | Crafting |
| Canned Lemon | `creativedelight:canned_lemon` | - | no row / no | - | Crafting |
| Canned Lemon Cookies | `creativedelight:canned_lemon_cookie` | - | no row / no | - | Crafting |
| Canned Lemon Pie Filling | `creativedelight:canned_lemon_pie_filling` | - | no row / no | - | Crafting |
| Canned Lobster Pasta | `creativedelight:canned_lobster_pasta` | - | no row / no | - | Crafting |
| Canned Lobster Tail | `creativedelight:canned_raw_lobster` | - | no row / no | - | Crafting |
| Canned Lush Moss Salad | `creativedelight:canned_lush_moss_salad` | - | no row / no | - | Crafting |
| Canned Lychee | `creativedelight:canned_lychee` | - | no row / no | - | Crafting |
| Canned Maggots | `creativedelight:canned_maggots` | - | no row / no | - | Crafting |
| Canned Mango | `creativedelight:canned_mango` | - | no row / no | - | Crafting |
| Canned Mango Salad | `creativedelight:canned_mango_salad` | - | no row / no | - | Crafting |
| Canned Mangosteen | `creativedelight:canned_mangosteen` | - | no row / no | - | Crafting |
| Canned Maple Cookies | `creativedelight:canned_maple_cookie` | - | no row / no | - | Crafting |
| Canned Maple Glazed Bacon | `creativedelight:canned_maple_glazed_bacon` | - | no row / no | - | Crafting |
| Canned Mashed Potatoes | `creativedelight:canned_mashed_potatoes` | - | no row / no | - | Crafting |
| Canned Mashed Sweet Potatoes | `creativedelight:canned_mashed_sweet_potatoes` | - | no row / no | - | Crafting |
| Canned Meat Pizza | `creativedelight:canned_meat_pizza` | - | no row / no | - | Crafting |
| Canned Melon | `creativedelight:canned_melon` | - | no row / no | - | Crafting |
| Canned Melon Slice | `canned_goods:canned_melon_slice` | - | no row / no | - | - |
| Canned Miso with Bamboo Sprouts | `creativedelight:canned_miso_with_bamboo_sprouts` | - | no row / no | - | Crafting |
| Canned Mixed Salad | `creativedelight:canned_mixed_salad` | - | no row / no | - | Crafting |
| Canned Mulberries | `creativedelight:canned_mulberry` | - | no row / no | - | Crafting |
| Canned Mulberry Cookies | `creativedelight:canned_mulberry_cookie` | - | no row / no | - | Crafting |
| Canned Mulberry Pie Filling | `creativedelight:canned_mulberry_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Mushroom Pot Pie | `creativedelight:canned_mushroom_pot_pie` | - | no row / no | - | Crafting |
| Canned Mushroom Soup | `canned_goods:canned_mushrooms` | - | no row / no | - | Crafting |
| Canned Nachos | `creativedelight:canned_nachos` | - | no row / no | - | Crafting |
| Canned Nether Salad | `creativedelight:canned_nether_salad` | - | no row / no | - | Crafting |
| Canned Night Berries | `canned_goods:canned_spider_eyes` | - | no row / no | - | Crafting |
| Canned Notch Apples | `canned_goods:canned_enchanted_apples` | - | no row / no | - | - |
| Canned Oatmeal | `creativedelight:canned_oatmeal` | - | no row / no | - | Crafting |
| Canned Oatmeal Cookies | `creativedelight:canned_oatmeal_cookie` | - | no row / no | - | Crafting |
| Canned Omurice | `creativedelight:canned_omurice` | - | no row / no | - | Crafting |
| Canned Onion | `creativedelight:canned_onion` | - | no row / no | - | Crafting |
| Canned Orange | `creativedelight:canned_orange` | - | no row / no | - | Crafting |
| Canned Pad Thai | `creativedelight:canned_pad_thai` | - | no row / no | - | Crafting |
| Canned Pale Bell Pepper Medley | `creativedelight:canned_pale_bell_pepper_medley` | - | no row / no | - | Crafting |
| Canned Pasta with Broccoli | `creativedelight:canned_pasta_with_broccoli` | - | no row / no | - | Crafting |
| Canned Pasta with Duck | `creativedelight:canned_duck_pasta` | - | no row / no | - | Crafting |
| Canned Pasta with Meatballs | `creativedelight:canned_pasta_with_meatballs` | - | no row / no | - | Crafting |
| Canned Pasta with Mutton Chop | `creativedelight:canned_pasta_with_mutton` | - | no row / no | - | Crafting |
| Canned Peach | `creativedelight:canned_peach` | - | no row / no | - | Crafting |
| Canned Pear | `creativedelight:canned_pear` | - | no row / no | - | Crafting |
| Canned Pearl Pasta | `creativedelight:canned_pearl_pasta` | - | no row / no | - | Crafting |
| Canned Pears in Rock Sugar | `creativedelight:canned_pear_with_rock_sugar` | - | no row / no | - | Crafting |
| Canned Persimmon | `creativedelight:canned_persimmon` | - | no row / no | - | Crafting |
| Canned Persimmon Cookies | `creativedelight:canned_persimmon_cookie` | - | no row / no | - | Crafting |
| Canned Pickle Soup | `creativedelight:canned_pickle_soup` | - | no row / no | - | Crafting |
| Canned Pickled Beetroot | `creativedelight:canned_pickled_beetroot` | - | no row / no | - | Crafting |
| Canned Pickled Onions | `creativedelight:canned_pickled_onion` | - | no row / no | - | Crafting |
| Canned Pickled Peppers | `creativedelight:canned_pickled_pepper` | - | no row / no | - | Crafting |
| Canned Pickles | `creativedelight:canned_pickled_pickles` | - | no row / no | - | Crafting |
| Canned Pineapple | `creativedelight:canned_pineapple` | - | no row / no | - | Crafting |
| Canned Pineapple Fried Rice | `creativedelight:canned_pineapple_fried_rice` | - | no row / no | - | Crafting |
| Canned Pineapple Pie Filling | `creativedelight:canned_pineapple_pie_filling` | - | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Pizza | `creativedelight:canned_pizza` | - | no row / no | - | Crafting |
| Canned Poisonous Potatos | `canned_goods:canned_posionous_potatos` | - | no row / no | - | Crafting |
| Canned Pork Stew | `creativedelight:canned_noodle_soup` | - | no row / no | - | Crafting |
| Canned Potato | `creativedelight:canned_potato` | - | no row / no | - | Crafting |
| Canned Potato Soup | `creativedelight:canned_potato_soup` | - | no row / no | - | Crafting |
| Canned Potatos | `canned_goods:canned_potatos` | - | no row / no | - | - |
| Canned Powdered Milk | `creativedelight:canned_powdered_milk` | - | no row / no | - | Crafting |
| Canned Pufferfish Stew | `creativedelight:canned_pufferfish_broth` | - | no row / no | - | Crafting |
| Canned Pufferfishs | `canned_goods:canned_pufferfishs` | - | no row / no | - | Crafting |
| Canned Pumpkin | `creativedelight:canned_pumpkin` | - | no row / no | - | Crafting |
| Canned Pumpkin Pie Filling | `creativedelight:canned_pumpkin_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Pumpkin Pies | `canned_goods:canned_carrots` | - | no row / no | - | - |
| Canned Pumpkin Stew | `creativedelight:canned_pumpkin_soup` | - | no row / no | - | Crafting |
| Canned Rabbit Stew | `canned_goods:canned_rabbit_stew` | - | no row / no | - | Crafting |
| Canned Ratatouille | `creativedelight:canned_ratatouille` | - | no row / no | - | Crafting |
| Canned Raw Beef | `creativedelight:canned_raw_beef` | - | no row / no | - | Crafting |
| Canned Raw Calamari | `creativedelight:canned_raw_calamari` | - | no row / no | - | Crafting |
| Canned Raw Catfish | `creativedelight:canned_raw_catfish` | - | no row / no | - | Crafting |
| Canned Raw Chicken | `creativedelight:canned_raw_chicken` | - | no row / no | - | Crafting |
| Canned Raw Cod | `creativedelight:canned_raw_cod` | - | no row / no | - | Crafting |
| Canned Raw Crab Leg | `creativedelight:canned_raw_crab` | - | no row / no | - | Crafting |
| Canned Raw Lionfish | `creativedelight:canned_raw_lionfish` | - | no row / no | - | Crafting |
| Canned Raw Mutton | `creativedelight:canned_raw_mutton` | - | no row / no | - | Crafting |
| Canned Raw Perch | `creativedelight:canned_raw_perch` | - | no row / no | - | Crafting |
| Canned Raw Pike | `creativedelight:canned_raw_pike` | - | no row / no | - | Crafting |
| Canned Raw Pork | `creativedelight:canned_raw_pork` | - | no row / no | - | Crafting |
| Canned Raw Rabbit | `creativedelight:canned_raw_rabbit` | - | no row / no | - | Crafting |
| Canned Raw Salmon | `creativedelight:canned_raw_salmon` | - | no row / no | - | Crafting |
| Canned Red Soup | `creativedelight:canned_red_soup` | - | no row / no | - | Crafting |
| Canned Roast Chicken | `creativedelight:canned_roast_chicken` | - | no row / no | - | Crafting |
| Canned Roasted Adzuki Beans | `creativedelight:canned_roasted_adzuki_beans` | - | no row / no | - | Crafting |
| Canned Roasted Bell Pepper | `creativedelight:canned_roasted_bell_pepper` | - | no row / no | - | Crafting |
| Canned Roasted Cauliflower | `creativedelight:canned_roasted_cauliflower` | - | no row / no | - | Crafting |
| Canned Roasted Peanuts | `creativedelight:canned_roasted_peanut` | - | no row / no | - | Crafting |
| Canned Roasted Rack of Mutton | `creativedelight:canned_roasted_mutton_rack` | - | no row / no | - | Crafting |
| Canned Roasted Zucchini | `creativedelight:canned_roasted_zucchini` | - | no row / no | - | Crafting |
| Canned Rose Hip Pie Filling | `creativedelight:canned_rose_hip_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Salmonberries | `creativedelight:canned_salmonberry` | - | no row / no | - | Crafting |
| Canned Salmonberry Pie Filling | `creativedelight:canned_salmonberry_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Scarlet Cheese | `creativedelight:canned_scarlet_cheese` | - | no row / no | - | Cooking Pot, Mixer |
| Canned Shepherd's Pie | `creativedelight:canned_shepherds_pie` | - | no row / no | - | Crafting |
| Canned Shrimp | `creativedelight:canned_shrimp` | - | no row / no | - | Crafting |
| Canned Shulker Flesh | `creativedelight:canned_shulker` | - | no row / no | - | Crafting |
| Canned Sinigang | `creativedelight:canned_sinigang` | - | no row / no | - | Crafting |
| Canned Sopa De Macaco | `creativedelight:canned_sopa_de_macaco` | - | no row / no | - | Crafting |
| Canned Squid Ink Pasta | `creativedelight:canned_squid_ink_pasta` | - | no row / no | - | Crafting |
| Canned Steak | `canned_goods:canned_beef` | - | no row / no | - | Crafting |
| Canned Steamed Dragon Egg | `creativedelight:canned_steamed_dragon_egg` | - | no row / no | - | Crafting |
| Canned Strawberries | `creativedelight:canned_strawberry` | - | no row / no | - | Crafting |
| Canned Strider Moss Stew | `creativedelight:canned_strider_moss_stew` | - | no row / no | - | Crafting |
| Canned Stuffed Cantaloupe | `creativedelight:canned_stuffed_cantaloupe` | - | no row / no | - | Crafting |
| Canned Stuffed Pumpkin | `creativedelight:canned_stuffed_pumpkin` | - | no row / no | - | Crafting |
| Canned Stuffed Shulker | `creativedelight:canned_stuffed_shulker` | - | no row / no | - | Crafting |
| Canned Stuffed Squid | `creativedelight:canned_stuffed_squid` | - | no row / no | - | Crafting |
| Canned Surströmming | `creativedelight:canned_surstromming` | - | no row / no | - | Crafting |
| Canned Suspicious Soup | `canned_goods:canned_suspicious_stew` | - | no row / no | - | - |
| Canned Sweet Berries | `canned_goods:canned_sweet_berries` | - | no row / no | - | - |
| Canned Sweet Berries | `creativedelight:canned_sweet_berry` | - | no row / no | - | Crafting |
| Canned Sweet Berry Cookies | `creativedelight:canned_sweet_berry_cookie` | - | no row / no | - | Crafting |
| Canned Sweet Berry Pie Filling | `creativedelight:canned_sweet_berry_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Sweet Potato | `creativedelight:canned_sweet_potato` | - | no row / no | - | Crafting |
| Canned Sweet Potato Pie Filling | `creativedelight:canned_sweet_potato_pie_filling` | ok | no row / no | - | Cooking Pot, Crafting, Mixer |
| Canned Sweet Rolls | `creativedelight:canned_sweet_roll` | - | no row / no | - | Crafting |
| Canned Sweet Salad | `creativedelight:canned_sweet_salad` | - | no row / no | - | Crafting |
| Canned Tomato | `creativedelight:canned_tomato` | - | no row / no | - | Crafting |
| Canned Tomato Egg Soup | `creativedelight:canned_tomato_egg_soup` | - | no row / no | - | Crafting |
| Canned Tomato Sauce | `creativedelight:canned_tomato_sauce` | - | no row / no | - | Crafting |
| Canned Tortilla Chips | `creativedelight:canned_tortilla_chip` | - | no row / no | - | Crafting |
| Canned Tough Jerky | `canned_goods:canned_rotten_flesh` | - | no row / no | - | Crafting |
| Canned Tropical Fish | `canned_goods:canned_tropical_fish` | - | no row / no | - | Crafting |
| Canned Truffle | `creativedelight:canned_truffle` | - | no row / no | - | Crafting |
| Canned Truffle Pasta | `creativedelight:canned_truffle_pasta` | - | no row / no | - | Crafting |
| Canned Turnip | `creativedelight:canned_turnip` | - | no row / no | - | Crafting |
| Canned Turnip Beef Stew | `creativedelight:canned_turnip_beef_stew` | - | no row / no | - | Crafting |
| Canned Turnip Salad | `creativedelight:canned_turnip_salad` | - | no row / no | - | Crafting |
| Canned Uncanny Cookies | `creativedelight:canned_uncanny_cookie` | - | no row / no | - | Crafting |
| Canned Vegan Pizza | `creativedelight:canned_vegan_pizza` | - | no row / no | - | Crafting |
| Canned Vegetable Pasta | `creativedelight:canned_vegetable_pasta` | - | no row / no | - | Crafting |
| Canned Vegetable Soup | `creativedelight:canned_vegetable_soup` | - | no row / no | - | Crafting |
| Canned Veggie Meatloaf | `creativedelight:canned_fake_meatloaf` | - | no row / no | - | Crafting |
| Canned White Strawberries | `creativedelight:canned_white_strawberry` | - | no row / no | - | Crafting |
| Canned Zucchini | `creativedelight:canned_zucchini` | - | no row / no | - | Crafting |

#### Hazard (`hazard`)

- R1 (Cannable): **Rule:** Meat Meal x 4, no additive (placeholder); per item, can parity 2.19 ([can_parity.md](can_parity.md))
- R2 (Recipe shape by station): **Decision:** none: dropped or found

| Member | Id | R1 | R2 | Can | Placeable | Stations |
|---|---|---|---|---|---|---|
| Burnt Food | `barbequesdelight:burnt_skewer` | - | - | no row / no | - | - |
| Charred Marshmallow | `hearthandharvest:charred_marshmallow_stick` | - | - | no row / no | - | - |
| Cooked Rotten Ham | `hostiledelight:cookedrottenham` | - | - | no row / no | - | Campfire / Skillet, Furnace, Mixer, Smoker |
| Fried Turtle Egg | `hostiledelight:friedturtleegg` | - | - | no row / no | - | Campfire / Skillet, Smoker |
| Green Eggs and Ham | `hostiledelight:suspiciousbaconandaggs` | - | - | no row / no | DD placed | Crafting, Sequenced assembly |
| Green Pie | `hostiledelight:greenpie` | - | - | no row / no | - | Oven |
| Maggot | `alexsmobs:maggot` | ok | - | yes / yes | - | - |
| Poisonous Potato | `minecraft:poisonous_potato` | ok | - | yes / yes | coaster | Fan (haunting) |
| Pond Water | `immersive_weathering:pond_water` | ok | - | no / no | - | - |
| Pufferfish | `minecraft:pufferfish` | ok | - | yes / yes | coaster | Mana Pool |
| Rotten Apple | `domesticationinnovation:rotten_apple` | ok | - | no / no | - | - |
| Rotten Cherry | `vinery:rotten_cherry` | ok | - | no / no | - | - |
| Rotten Flesh | `minecraft:rotten_flesh` | ok | - | yes / yes | - | Crushing Wheels, Millstone, Mixer |
| Rotten Ham | `hostiledelight:rottenham` | - | - | no row / no | - | Crushing Wheels, Cutting Board, Millstone, Slice and Dice |
| Rotten Pie | `hostiledelight:rottenpie` | - | - | no row / no | - | Oven |
| Sinister Carrot | `domesticationinnovation:sinister_carrot` | ok | - | no / no | - | - |
| Soap | `supplementaries:soap` | ok | - | no / no | - | Crafting, Mixer |
| Spider Eye | `minecraft:spider_eye` | ok | - | yes / yes | - | Crushing Wheels, Millstone |
| Toxin Gland | `biomancy:toxin_gland` | - | - | no row / no | - | - |
| Volatile Gland | `biomancy:volatile_gland` | - | - | no row / no | - | - |
| Withered Bone Marrow | `biomancy:withered_mob_marrow` | - | - | no row / no | - | - |

<!-- FAMILIES:END -->

## 4. Limits, findings and decisions

### 4.1 Limits

- Membership is matched by English name and food type, so a renamed item can change family. Anything no rule takes
  lands in "Unsorted" (none today) and `--check` exits 1.
- Everything is read from the last dumps (2026-12-28: 1672 foods, 0 unsorted). The 2026-10-24 note still applies to later work: work built since (the 2026-10-25 produce recipes, the Display
  Delight dish blocks, the Vintage and Fungi Delight cans) shows up after the next `/dumpall`; until then 3.2 still
  counts those members as gaps (4.4).
- A check sees a station and an ingredient, not counts or slot positions: "crust + 2 fruit + 2 sugar" is checked as
  "an Oven recipe with pie crust".
- "Used in" counts existing recipes; it shows where members go now, not where they should.

### 4.2 Decisions for you

- **D1. Every Decision entry in 3.1.** Decided 2026-10-25 for `fruit`, `veggie`, `meat`, `fish`, `egg` and `dairy`
  (4.4); open for the rest. Accept the proposal, change it, or turn it into "no rule" (the family keeps
  per-item recipes). 3.2 shows how many members already match each proposal, which is the cost of accepting it.
  The biggest are: placement for meals, drinks, sandwiches and pastries (Display Delight placed / Food Plate, few
  members today); recipe shape for sandwiches, skewers and stuffed vegetables (shaped + one assembly, like the
  burgers); the cooking trio for cooked produce; Mixer and Arc Furnace routes for every golden food (stated only for
  carrot and apple); the enchanted assembly for every enchanted golden food (stated only for the apple).
- **D2. The family list.** Merge, split or rename. Unsure: mains sort by what they are made of (`meal/meat`, `fish`, `veggie`,
  `fruit`, `other`); drinks sort by kind (juice, smoothie, lemonade, tea, coffee), not by base; pies split into `pie/sweet/*`
  and `pie/savory/*`; overlays as
  families or as flags.
- **D3. Sandwich bread shapes.** Closed by 1.4.0: `sandwich` has one subfamily, `sandwich/wrap`.
- **D4. Foods without a family (3.3).** Keep them out, or give any of them a family.

### 4.3 Findings: stated rules the members break (2026-10-22 dumps)

2026-12-29: a dated record, not rechecked against the 1.4.0 families (current paths in 4.10, current counts in 3.2). The
family rules of 3.1 still open (D1) moved to the food additions update (owner, 2026-12-29); `food/types-and-tuning #13`
is closed.

From the rule and planned rows in 3.2 (detail per member in 3.4):

| # | Family | Finding |
|---|---|---|
| F1 | `soup`, `meal` | Heatless rule: 14 of 32 pot soups and 26 of 49 pot meals have no `_manual_only` shapeless craft (Sinigang, Fish Stew, Beetroot Soup, Rabbit Stew, Mushroom Stew, the rice dishes, the marinated porks...). Some predate the rule, some are the pack's own older crafts under other ids |
| F2 | `soup` | Chorus Stew and Endermite Stew (the wooden-bowl ones) have no Cooking Pot recipe and no jar fluid; Sopa De Macaco and Suspicious Stew have no pot recipe |
| F3 | `cake/whole` | Chocolate Cake (both) and Cake still have a recipe outside Oven / Crafting |
| F4 | `cookie` | Maple Cookie, Gingerbread and Gingerbread Man aren't oven-only with cookie dough (since 2026-10-27 Maple and the Man are; Gingerbread is `dessert/other`) |
| F5 | `sandwich/burger` | Hamburger with Egg, Loaded Hamburger, Simple Hamburger and Vegetarian Burger still have a shapeless recipe; Vegetarian Burger has no assembly |
| F6 | `pie/whole` | Sweet Potato Pie has no crust + full can route |
| F7 | `pie/sweet/slice` | Crimson Berry, Green Apple, Nightshade Berry and Truffle slices want a can and have no source in the pack. Cherry and Blueberry Pie have a whole pie item and a filling can since 1.4.0 |
| F8 | cans | Slice of Cake (`/` but the `_slices` recipe takes it), Suspicious Stew (`/` but Canned Goods' values-only can), Glistering Melon Slice (canned, no worksheet row), Nachos and Popcorn Bucket (fill a feast can, no row) |
| F9 | planned | 0 of 9 pies and 2 of 13 feasts have an assembly; 0 juices or teas follow the drinks #8 shape; 2 of 26 teas place; 1 of 17 cake slices places |

### 4.4 Produce families applied (2026-10-25)

Owner, 2026-10-25: "accept the recipe rules, assume every food item in the range should be placeable", and Display
Delight placement for the egg dishes. The produce Decision rows became Rules (3.1), with these refinements where a
member's own criteria made the proposal wrong:

- **Cured forms keep their own station.** Cooked meat, cooked fish and cooked egg: the cooking trio is for plainly
  cooked ones; jerky, smoked ham, smoked dragon leg, glazed porkchop, century egg and surstromming keep the
  Keg, Smoker, Spout, a craft or the Fermenting Jar. Boiled vegetables come from the Cooking Pot, scrambled eggs too.
- **Dropped cuts.** Hoglin ear, strider slice, guardian fillet and the Oceanic squid tentacles are mob drops, not board
  cuts. A seasoned raw cut (mint chops) is crafted from its raw meat. A cooked cut vegetable can be cut from the
  cooked whole (vegan patty from a baked cave carrot).
- **Placeable:** egg dishes get a Display Delight placed block (Creative Common `compat/DisplayDelightDishes`, 9 new
  blocks). The produce briefly joined the coaster tag and lay flat without a model; owner 2026-10-25: cut every coaster
  item without its own model (done, placeable_food.md 3), or add a model for each (open).

Membership changes: the 233 foods of Hostile, End's, Miner's, Ocean's and Oceanic Delight got food types (food.md);
Vintage's Pickle moved to `preserve/pickle`, Inky Cap Scrambled Eggs to `egg/dish`, fish eggs (Salmon Eggs, Ancient Fish
Eggs) to `fish/raw`, Silverfish Eggs to `meat/raw`, Shulker Omelette Mixture to `ingredient/other`, Fried Shrimp to
`meal/fried`. Out of the families as removed items: Incubation's fried egg, More Delight's diced potatoes (merged into
potato slices), venison (6) and chevon (2), passion fruit glazed duck, Canned Food and Hot Hot Hotpot.

Changes made to bring members in line (Creative Delight script tree, so they load once its jar is installed):

| Member | Rule | Change |
|---|---|---|
| Baked Durian, Baked Pear, Dried Persimmon | `fruit/cooked` trio | furnace recipe (`fruitsdelight/recipes.js`) |
| Grilled Ghast, Cooked Rotten Ham, Fried Turtle Egg | trio | campfire recipe (`hostiledelight/recipes.js`) |
| Prepared Sea Pickle | none (removed item) | Hostile's broken knife recipe (B2) removed (`hostiledelight/recipes.js`); Oceanic Delight's Sea Pickle Slices are the cut sea pickle (owner, 2026-12-10) |
| Cooked Arthropod | trio | smoker and campfire (`miners_delight/recipes.js`) |
| Raw / Cooked Duck Fillet, Duck Noodles | board, trio | wired to Untitled Duck Mod's raw duck (`abnormals_delight/recipes.js`; types-and-tuning #10) |
| Diced Potatoes with Egg and Tomato | heatless meal rule | `_manual_only` craft (`moredelight/recipes.js`) |
| Venison, chevon | meat planned row | removed items, Delightful venison off in its config (types-and-tuning #10) |
| Truffle, Truffle Slice, Cooked Inky Cap, the Vintage cans | cannable | can parity rows added for Fungi; `gen_can_types.py` run (20 Vintage and Fungi cans) |
| 9 egg dishes | DD placed | Display Delight blocks (Creative Common) |

**Still open after the change:** Maple Glazed Bacon and Maple Cookie: owner 2026-10-25, they stay and take Rustic
Delight's Syrup (cooked bacon + syrup; oven cookie dough + syrup + honey), [rustic_delight.md](rustic_delight.md) 5.2.
Since 2026-11-01 (owner: 50/50 maple syrup and honey) both take syrup + honey: bacon is cooked bacon + syrup + honey
bottle ([rustic_delight.md](rustic_delight.md) 5.10, TODO `creativedelight/members #16`).
Live once the Creative Delight jar is installed. The new foods
of Hostile, End's, Miner's, Ocean's and Oceanic Delight get no cans until each mod's "Cans" row is decided
(`gen_can_types.py` `UNDECIDED_MODS`).

### 4.5 Family recipe helpers (2026-10-25)

Owner, 2026-10-25: each family's recipe shape is generated by one call per recipe, so a member script says only input
and output and a rule change is made once. Since 2026-10-27 the one helper is `global.CD.food(e)` (Creative Delight
startup, `kubejs_startup/creativedelight/cd_food.js`, [creative_delight.md](creative_delight.md) 30); the rule values are
in `global.CD.FOOD` at the top of that file. The table below is the first helper, `global.foodFamily`
(`creativeengineering/food_family_recipes.js`), deleted 2026-10-27; kept as history.

| Call | Station and rule | Default |
|---|---|---|
| `fruitSlice`, `veggieSlice`, `fishSlice`, `meatCut`, `pieSlice`, `cakeSlice` `(in, out, countOverride, id)` | Cutting Board, any knife | 4, 4, 6, 2, 4, 4 |
| `fruitCook`, `veggieCook`, `meatCook`, `fishCook`, `eggCook` `(in, out, id, only, xpOverride)` | Furnace 200, Smoker 100, Campfire 600 ticks; `only` lists the stations a mod does not already ship | xp 0.1 fruit, 0.35 others |
| `pieBake(flavour, pieKey, fillingKey, id)` | Oven, pie tin: crust + 2 flavor + 2 sweet; with a filling can: pot recipe and crust + can | |
| `cakeBake(flavour, cakeKey, id)` | baked base + frosting + 2 flavor by hand; raw base in the cake pan | |
| `cookieBake(flavour, cookieKey, count, id)` | Oven, baking sheet: dough + 2 flavor (or an array of slots) | 12 |
| `muffinBake(berry, key, count, id)`, `tartBake(fruit, key, count, id)` | muffin tin with paper; baking sheet | 4, 2 |

Result keys are `global.item` keys or full ids; recipe ids are unchanged from the hand-written rows. Moved onto the
helpers: `creativedelight/baking.js` (cake, pie, cookie, muffin and tart tables), `creativedelight/cultivated_meat.js`,
and the cut and cook rows of the Alex's, Delightful, Hostile, Miner's, Abnormals, Farmer's, Fruits and Rustic Delight
files. Outliers kept as before through overrides: Roasted Acorn xp 0.35 (rule fruit 0.1), Hostile's campfire cooks xp 1
(rule 0.35). Left hand-written: Baklava (not the standard pie shape), bread and sourdough (bread family undecided),
Create, Cooking Pot and sequenced-assembly rows. Next families get a call here when their rule is decided.

**Successor (2026-10-25, adopted 2026-10-27):** `global.CD.food` takes the input first, adds the heatless meal, hand food
(burger, skewer, sandwich, wrap), golden and culture (`cultureCut`: a meat culture to its raw meat or fish, 4 unless given,
no bone meal) families, makes its own ids (`<output>_from_<input>` on the board and in the cooking trio, the output's path
in the oven) and sweeps the old recipes of the output. Owner 2026-10-27: its values are the rules (fruit cook xp 0.35, veggie
slice 2; the old 0.1 and 4 are gone); outliers such as Roasted Acorn and Hostile's xp 1 follow the rule when their rows move
(TODO `creativedelight/framework #12`, a changelog bullet then). Callers today: `creativedelight/baking.js`,
`creativedelight/cultivated_meat.js`, `rusticdelight/recipes.js`.

### 4.6 Baked families restructured and applied (2026-10-27)

Owner, 2026-10-27: bread, lasagna, pizza, quiche and dessert are families; dessert is the catchall (brownies, pudding,
scones, adzuki bun, waffles and rolls, any sweet or baked food with no family); every cookie, cake, pie, muffin / cupcake
and quiche is folded in and follows its family rules.

Tree (tool `FAMILIES` / `classify()`): `bake` split into `pizza`, `quiche` and `lasagna` (Horror Lasagna is a lasagna
serving); `pastry` and `pudding` folded into `dessert` with Beetroot Brownie (tray and piece), Hostile's two brownies, Fig
Pudding (block and slice), Adzuki Bun (was `bread/flat`) and Biscuit of Totality (was no family), Gingerbread (was `cookie`; desserts may get their own cookware or recipe treatment, TODO baked-goods #36); `cake/small` is
`cake/muffin` (muffins, Sweet Potato Cupcake). Moved out: Cake Base, Cake Paste and cookie dough to `ingredient/dough`
(oven bases, not foods to eat), Spiked Tartare to `meal/plate` (a fish dish, matched by "tart"). Merged items
(`item_merges.js`, Neapolitan's chocolate cake) are skipped like removed ones. Sponge Cake is renamed Sponge Pie and
sits in `pie` (`FAMILY_OVERRIDE` until the next dump carries the new name). Rules: whole cakes may also spout onto a
baked base (plain and chocolate cake); hand pies get an oven rule; Sponge Pie and End's Chorus Fruit Pie have no filling
can (R4 exception); honey cake takes 1 honey + 1 honeycomb (TODO baked-goods #26).

Applied (Creative Delight `creativedelight/baking.js` tables, so each family call sweeps the mods' own recipes):

| Family | Members brought onto the rule | Recipe now |
|---|---|---|
| `cookie` | Bat, Chorus, Maple (had no recipe), Hostile's seven (Emitting, Swelling, Gazing, Magical Butter, Vein, Crawling, Trembling) | Oven, baking sheet: cookie dough + 2 flavor -> 12 (smoked bat wing, chorus fruit grain, Rustic syrup, blaze rod, ghast tentacle, guardian fillet, magical butter, magma cream, raw endermite, ender pearl). All in the Supplementaries jar tag. Gingerbread Man: gingerdough + sugar (was a press recipe). Gingerbread left the family for `dessert/other` and keeps its furnace / smoker recipes |
| `cake/whole` | Honey Cake | baked base + frosting + honey bottle + honeycomb (oven: raw base) |
| `pie/whole` | Chorus Fruit Pie, Sponge Pie | Oven, pie tin: crust + 2 chorus fruit grain + 2 sugar; Sponge Pie: crust + sponge + prismarine shard + 2 sugar |
| `pie/small` | Rotten Pie, Green Pie, Chorus Flower Pie | `handPieBake` (new, CD jar): Oven, baking sheet, crust + the filling -> 1 |
| `cake/muffin` | Sweet Potato Cupcake (renamed Sweet Potato Muffin 2026-10-29) | `muffinBake`: oven 4 (2 baked sweet potato); the pot route was dropped 2026-10-29 (baked-goods #32); Veggies' sweet potato dough craft kept |
| `quiche/whole` | Zucchini Quiche | sequenced assembly on a pie crust (3 roasted zucchini, cooked meat, 250 mB milk) beside its shaped recipes. Does not load (Bug, TODO baked-goods #37): `F.assemble` reads the cooked-meat array as a filling step |

Open notes (owner, 2026-10-27): every cake should become a sequenced assembly and the existing spouts need more steps (baked-goods #34); investigate whether the brownie tray and Adzuki Bun are dessert or bread (baked-goods #35).

Not applied (decision or planned rows, not asked): pie and cake slice placement (Small Food Plate needs a Display Delight
model per slice), pizza recipes, lasagna dish, brownie / pudding / pastry oven routes, the planned pie sequenced assembly
(baked-goods #4). Chorus cookie from the uncanny cookie (baked-goods #22) not done: it takes chorus fruit grain.

### 4.7 Pancake family (2026-11-02)

Owner, 2026-11-02 (TODO `merges/baking #2`): the Stackable Pancake is not the base of the pancake family; every pancake
keeps its own recipes. Every pancake in the pack survives. Built under TODO `dishes/meals #12` and Veggies R7
(`creativedelight/members #30`). In the CD jar installed 2026-11-02 23:16 (again 2026-11-03 00:08), not booted. Tests
FF-15 to FF-17; scratch rows SQ-PCK-01 to -05, CQ-PCK-01, -02 (queue section SQ-CDJ6). After the first boot also
`/cdevgen food_families` (plan_creative_delight.md K).

Survey (dicts, the 2026-10-30 dumps, Creative Delight scripts and the Rustic port, 2026-11-02):

| Pancake | Id | Kind | Placeable | Recipes (unchanged) |
|---|---|---|---|---|
| Pancake (Supplementaries, named "Pancake" since 2026-11-01) | `supplementaries:pancake` (`i.pancakes`) | block item, eaten placed (not a food item) | own stack block, up to 8 | grid 3, heated Mixer 5 (milk or egg solution) (CD `supplementaries/recipes.js`); the plain Rustic plate cuts into it |
| Rustic plates: Pancakes, Honey, Chocolate, Cherry Blossom, Vegetable, Pumpkin, Coffee | `rusticdelight:pancakes`, `<flavour>_pancakes` (`i.pancake_plate`, `i.<flavour>_pancake_plate`) | block items (PancakeStackBlock, 6 per plate, up to 12) | own block | Cooking Pot (Rustic port data) |
| Rustic single pancakes, 6 flavors | `rusticdelight:<flavour>_pancake` (`i.<flavour>_pancake`) | food, 4 / 0.6 | back onto their plate (sneak-use) | taken from the plate; plate from 6 singles |
| Sweet Potato Pancakes (Veggies) | `veggiesdelight:sweet_potato_pancakes` | food, 12 / 0.8, bowl, stack 32 | **new:** Display Delight placed dish | Cooking Pot (sweet potato dough, honey, milk, bowl) |

Rustic's plain single `rusticdelight:pancake` is not registered (TODO `creativedelight/members #15`); the 2026-10-30
dumps still list it, so the next `/dumpall` drops it from 3.4. Autumnity is not in the pack (no jar, no port, no ids), so
`autumnityport #5` "remove or integrate pancakes" has nothing to act on. No undecided pancake was found.

The rule (tool `RULES['dessert/pancake']`, 3.1):

- **Family:** `dessert/pancake`, new subfamily of `dessert` (pancakes left `dessert/pastry`). `classify()` puts any
  food of type `sweet/pancake` or named "pancake" here, and a whole block named "pancake" (the Rustic plates, once the
  food block dump lists them).
- **No base item:** each pancake keeps its own recipes; nothing is folded into the Supplementaries Pancake.
- **Food type:** `sweet/pancake`, nested in `sweet` (so every `sweet` reader still sees them): Sweet Potato Pancakes and
  the six Rustic singles ([food.md](food.md) 2.1, `tools/food_catalog.py` TYPES and its name rule;
  `#creativedelight:food_type/sweet/pancake`, `i.t_food_sweet_pancake`). Block items stay out of the food types.
- **Placeable:** every pancake can be put down. Sweet Potato Pancakes got a Display Delight placed dish,
  `creativeengineering:placed_sweet_potato_pancakes` (bowl dish, food surface cut from the top of the sprite, crop
  4,3 to 12,8), in Creative Delight's `displaydelight_dishes.json`, written by `tools/gen_dd_dishes.py`. Sneak + right
  click the top of a block puts it down, an empty hand takes it back.
- **Cannable:** as `dessert` (per item, can parity 2.24); no pancake has a can row today.
- **Still planned:** Cooking Pot recipe for the Supplementaries Pancake (`merges/baking #1`), coverings recoloured to the
  jam (`dishes/meals #37`).

Data changed: `item_dict.js` (13 Rustic keys, `i.t_food_sweet_pancake`), `food_types.json` and the three member
`food_types.js` (`tools/food_catalog.py --members`), `food_families.json` (hand-synced, as 2026-10-28), `food_dict.js`
(`f.pastry_<flavour>_pancake`, `tools/food_dict.py` FAMILY_KEY), Creative Delight `displaydelight_dishes.json` and the
generated blockstate, model, loot table, `displayable` tag entry and name. Sections 3.1 and 3.4 here were hand-synced
for the pancake rows; the rest of the generated block was not regenerated (it is already stale against the 2026-10-30 dumps,
94 unsorted).

`tools/gen_dd_dishes.py` now reads item sprites from jars nested in a bundle (`META-INF/jarjar/`); before, every
Creative Delight member food (Veggies, End's) stopped it. Found while doing this: a full run rewrites the nine older dish
models onto the Display Delight 1.7.0 port's bowl (`salad_bowl` texture, new geometry); they were left as they were
(only the new dish uses the port's bowl). Rerun the tool and look at the nine dishes before accepting that.

### 4.8 Gummy family (2026-11-20)

Owner, 2026-11-20 (plan_owner_rows_1120.md R5, TODO `largecontent/mod-additions #46`): Hostile Delight's Magma and Slime
Brownies are gummies, renamed Magma Gummy and Slime Gummy (lang only; ids `hostiledelight:magmabrownie` and `slimebrownie`
and their sprites stay). New family `candy/gummy` (tool `FAMILIES`, `classify()`: any food named "gummy", plus the two
brownie ids in `FAMILY_OVERRIDE` until the dump carries the new names), out of `candy/piece` and `dessert/brownie`. The
gummy recipe pattern is applied later (`baking/sweets #1`); the six keep these recipes (2026-10-30 dumps):

| Gummy | Recipes today | Pattern |
|---|---|---|
| Glow Gummy (`hostiledelight:glowgummy`) | shapeless: 2 Glowing Sauce + Candied Slime + any sweetener -> 2 | manual craft, Hostile's sauce and slime base |
| Magma Gummy (`hostiledelight:magmabrownie`) | shapeless: Blaze Powder + carrot + Magma Cream + Ardent Sauce -> 1 | manual craft, no sweetener, no gelling base |
| Slime Gummy (`hostiledelight:slimebrownie`) | shapeless: Candied Slime + melon slice + 2 Gelatin -> 1 | manual craft, gelatin base |
| Salmonberry Gummy (`delightful:salmonberry_gummy`) | Cooking Pot: salmonberries + any sweetener + honey bottle + kelp -> 1; Mixer (heated): the same with a honey block -> 9; Slice and Dice mirror of the pot (fruit + kelp + 2 x 250 mB honey -> 1) | Delightful's fruit gummy: fruit + sweetener + honey + kelp, pot x1, Mixer x9 |
| Cantaloupe Gummy (`delightful:cantaloupe_gummy`) | as Salmonberry, fruit `#forge:fruits/cantaloupe` (pack recipes `creativedelight:farmersdelightcooking/`, `createmixing/`) | the same |
| Matcha Gummy (`delightful:matcha_gummy`) | as Salmonberry, `#forge:matcha` in place of the fruit | the same |

So two patterns exist: Delightful's fruit gummy (pot and heated Mixer, honey and kelp as the gelling base) and Hostile's
manual crafts (each its own base). The family rule (3.1) records "own recipe" today and the pattern as planned.

### 4.9 Misc baked family and gingerbread (2026-11-20)

Owner, 2026-11-20 (plan_owner_rows_1120.md R8, R9, TODO `baking/baked-goods #39`): new family `baked/misc` (parent
`baked`) for one-serving bakes that are neither plain bread nor a dessert family: Croissant (was `bread/loaf`), Raspberry
Scone, Strawberry Scones, Adzuki Bun, Strange Eclair (were `dessert/pastry`), Cider Donut (was `candy/piece`), Honey
Bread, Mulberry Bread, Glow Bread (were `dessert/other`) and the Hearth and Harvest Waffle (was `dessert/pancake`). By id
(`MISC_BAKED` in the tool), ahead of the name rules. Gingerbread moves from `dessert/other` to `bread/loaf`
(`FAMILY_OVERRIDE`) and bakes from gingerdough like a dough into bread ([oven.md](oven.md) 2.6 Gingerbread). No rule
rows yet (3.1 shows `-`). The Plain Donut (`creativedelight:plain_donut`, 2026-11-22, D15) and the seven fruit scones
(`baking/baked-goods #40`) join it by id. The family tags
(`#creativedelight:food_family/baked/misc`) change with the jar; no flavor lists a family today, so nothing else
follows. The fruit x family matrix the tool also writes is in [fruit.md](fruit.md) 4.1 (TODO `fruit #4`).

### 4.10 Families in 1.4.0

Sections 4.2 to 4.9 are dated and name families by their paths of that time. Current paths that differ:

| Then | Now |
|---|---|
| `pie/whole`, `pie/slice`, `pie/small` | `pie/sweet/...` and `pie/savory/...`, each with `whole`, `slice`, `small` |
| `sandwich/square`, `roll`, `burger`, `wrap`, `toast` | `sandwich`, `sandwich/wrap` |
| `meal/plate` and the other meal subfamilies | `meal/meat`, `meal/fish`, `meal/veggie`, `meal/fruit`, `meal/other` |
| - | `drink/smoothie`, `drink/lemonade` |

- `skewer` holds the 18 skewers, whose food type is `handheld/skewer` ([plan_food_farming.md](plan_food_farming.md) 4.22).
- Escargot, Slabdish and Coconut Curry are in `meal/other` (no meal type in the reviewed sheet).
- Scones, Croissant and the Hearth and Harvest Waffle get no can. Patties are a tag, not a family.
- Cans built with the families: Red Mushroom (Chalky) Cheese, Warped (Cyan) Cheese, Cherry Pie Filling, Blueberry Pie
  Filling, Hops Salad. Canned Stuffed Bell Peppers is out (old stacks become Canned Bell Pepper Medley). Golden can effects
  are 0.333 of the food's. Caviar and Shrimp cans wait for their label textures (`cans/canning #29`).

## 5. File map

| File | Role |
|---|---|
| [tools/food_families.py](../tools/food_families.py) | families, membership, rule rows and checks, section 3 |
| [kubejs/exported/food/](../kubejs/exported/food/) | `catalog.json`, `foods.json`, `food_blocks.json`, `recipes.json`, `placeable.json` (inputs) |
| [kubejs/exported/tags/item_tags.json](../kubejs/exported/tags/item_tags.json) | tag resolution, Supplementaries cookies tag |
| [kubejs/generation_scripts/food/food_types.json](../kubejs/generation_scripts/food/food_types.json), [can_types.json](../kubejs/generation_scripts/food/can_types.json) | food types, removed items, can sources and can recipe food slots |
| [kubejs/generation_scripts/food/placeable.json](../kubejs/generation_scripts/food/placeable.json) | placement tags |
| [cd_food.js](../development/creativeDelight/src/main/resources/kubejs_startup/creativedelight/cd_food.js) | the recipe helpers per family, `global.CD.food` (4.5) |
| [can_parity.md](can_parity.md) | the Want cell per food (cannable compliance) |
| [oven.md](oven.md), [recipes_cooking.md](recipes_cooking.md), [placeable_food.md](placeable_food.md), [alcohol.md](alcohol.md), [TODO](todo/todo.csv) | the sources of the Rule and Planned rows |

## 6. Offline checks

- `python3 tools/food_families.py --check`: exit 1 if section 3 is out of date or a food is unsorted.
- `python3 tools/food_families.py --print`: section 3 to stdout, without writing.

## 7. In-game test suite

- **r1102b 2026-11-02** (scratch server; verdicts in `perf/runs/r1102b/` HANDOVER.md and the slice judged.md): PASS SQ-FF-00, -02, SQ-FFB-00, SQ-RM-02, -03.
- **r1103 2026-11-03** (scratch server; verdicts in `perf/runs/r1103/` FINAL.md and the slice judged.md): PASS SQ-PCK-01, -02, -03, -04, -05.

Needs the Creative Common and Creative Delight jars from this change installed and a restart. Then `/dumpall` and
`python3 tools/food_families.py`: the produce rows of 3.2 read full, except Maple Glazed Bacon (4.4).

- [ ] **FF-01 Furnace fruit:** a pear, a persimmon and durian flesh in a furnace -> Baked Pear, Dried Persimmon, Baked Durian
- [ ] **FF-02 Campfire trio:** a ghast tentacle, a rotten ham and a turtle egg on a campfire -> Grilled Ghast, Cooked Rotten Ham, Fried Turtle Egg; an arthropod on a campfire and in a smoker -> Cooked Arthropod
- [ ] **FF-03 Duck line:** Untitled Duck Mod raw duck on a cutting board with a knife -> 2 Raw Duck Fillets; a fillet in furnace, smoker and campfire -> Cooked Duck Fillet; JEI shows Duck Noodles from the Cooking Pot
- [ ] **FF-04 Sea pickle on the board:** a sea pickle on a cutting board with a knife -> Oceanic Delight's Sea Pickle Slices (the Prepared Sea Pickle is a removed item; owner, 2026-12-10, `ocean-foods #3`); no error for `ppicklerecp` in `logs/latest.log`
- [ ] **FF-05 Removed meats:** JEI search "venison", "chevon" -> nothing (or only REMOVED entries); Diced Potatoes with Egg and Tomato has a crafting-grid recipe from 2 baked potatoes, a cooked egg, tomato sauce and an onion
- [ ] **FF-06 Coaster, models only (changed 2026-10-25):** right click an empty coaster with an apple, a carrot and raw beef (they have coaster models) -> each goes on, with "Placeable on a coaster"; a Shrimp (no model) -> not taken, no coaster line
- [ ] **FF-07 Egg dishes placed:** sneak + right click the top of a block with Shakshouka, an Omelet (More Delight) and a Shulker Omelette -> a placed dish (bowl or plate with the food), facing you; empty hand right click takes it back; breaking it drops the food; WTHIT names it "Placed ..."
- [ ] **FF-08 Dish on a counter:** a placed egg dish on a Cooking for Blockheads counter sits on the worktop; when the counter is removed it stays and grows a leg (Display Delight 1.7.0 rule, [display_delight.md](display_delight.md))
- [ ] **FF-09 Helper parity:** no `Error occurred while handling event` in `logs/latest.log` after load; JEI shows the same recipes as before for Apple Pie (oven, filling can, crust + can), Carrot Cake, Cookie (12), Blueberry Muffin (4), Lemon Tart (2), Cooked Duck Fillet (furnace, smoker, campfire), Salmon on a board (6 slices + bone meal), Catfish (6)
- [x] **FF-10 CD.food callers (2026-10-27):** *2026-12-24: holds on the recipe dump; the muffin's Cooking Pot recipe is gone since 2026-10-29 (oven.md 3.8).* CD jar built 2026-10-27 installed, restart. No `Error occurred while handling event` and no `cd_food.js` error in `logs/latest.log`. JEI: Blueberry Muffin has one Cooking Pot recipe (2, from any dough) and the oven (4, on paper); a Culture of Beef on a board with a knife -> 4 raw beef, a Culture of Cod -> 8 Cod Slices and no bone meal; Maple Cookie and Syrup Cookie only in the oven (12); Syrup Cheesecake in the oven, and its 4 slices craft back; a Glowing Calamari in furnace, smoker and campfire -> Rustic's Cooked Calamari
- [ ] **FF-11 Cookies (2026-10-27):** CD jar of this change installed, restart. JEI, Oven: Bat, Chorus, Maple, the seven Hostile cookies and the Gingerbread Man each show one oven recipe (cookie dough + 2 flavor, 12) and no crafting, furnace or press recipe; Gingerbread keeps its furnace / smoker recipes; a Hostile cookie goes into a Supplementaries jar
- [ ] **FF-12 Hand pies and cupcake:** JEI: Rotten Pie, Green Pie and Chorus Flower Pie only in the Oven (pie crust + filling, baking sheet); Sweet Potato Cupcake in the Oven (muffin tin, 4) and the Cooking Pot (2)
- [ ] **FF-13 Pies and cakes:** Sponge Cake shows as Sponge Pie (slice: Sponge Pie Slice) and bakes in the pie tin from crust + sponge + prismarine shard + 2 sugar; Chorus Fruit Pie bakes from crust + 2 chorus fruit grain + 2 sugar; Honey Cake: baked cake base + frosting + honey bottle + honeycomb by hand, raw base in the oven; no other recipe for any of them except slices -> whole
- [ ] **FF-14 Zucchini quiche assembly:** JEI shows a sequenced assembly on a pie crust: 3 roasted zucchini, cooked meat, 250 mB milk -> Zucchini Quiche; the incomplete item has a gray quiche sprite
- [x] **FF-15 Pancake food type (2026-11-02):** after `/dumpall`, `/dumpfood` and `/tags` show `#creativedelight:food_type/sweet/pancake` with Sweet Potato Pancakes and the six Rustic single pancakes; each is still in `#creativedelight:food_type/sweet`; `#creativedelight:food_family/dessert/pancake` holds the same seven *2026-12-04 scratch server PASSED (r1204, SQ-W4D-04).*
- [ ] **FF-16 Sweet Potato Pancakes placed:** sneak + right click the top of a block with Sweet Potato Pancakes -> a bowl of pancakes, facing you, named Placed Sweet Potato Pancakes in WTHIT; empty hand takes it back; breaking it drops the pancakes, no bowl dupe; then `/dumpall` and `python3 tools/placeable_catalog.py` give it the "Placeable" tooltip line
- [x] **FF-17 Every pancake kept:** JEI: Pancake (Supplementaries), the seven Rustic plates, the six Rustic singles and Sweet Potato Pancakes each keep their recipes (no recipe removed or added by this change) *2026-12-04 scratch server PASSED (r1204, SQ-W4D-04).*
- [ ] **FF-18 Potato Dough and Tofu (2026-11-22):** Common, CD and CB jars of the change installed, restart. JEI: Potato Dough from 2 potatoes + wheat flour + egg or water bucket (3), knife -> 2 Gnocchi; Tofu in the Cooking Pot from 2 mushrooms + Nut Milk, and in the Veggie Burger's patty slot, not in beef patty slots. Both show their stand-in sprites (wheat dough, animal fat) until the owner's own art. Queue SQ-FF-16, -17
- [ ] **FF-19 Cheese milk (2026-11-22):** JEI: Flaxen and Scarlet cheese in the Keg and Cheese Curds in the Cooking Pot take cow or goat milk, never Nut Milk; Goat Cheese Wheel crafts from 4 slices. Queue SQ-FF-18, -19
- [ ] **FF-20 Potato compat (2026-11-22):** JEI: Beef Stew, Potato Soup, Shepherd's Pie take a sweet potato or a baked sweet potato; Mashed Potatoes, potato slices and the Stuffed Potato unchanged. Queue SQ-FF-20
- [ ] **FF-21 Produce fixes (2026-11-22):** a chorus crate on a Vibrating Table gives 9 chorus fruit; Melon Juice in a heated mixer from 2 slices + 250 mB water; Cake Base from 3 Batter + 2 sweeteners. Queue SQ-FF-21; JEI sliced potato barrier check CQ-FF-04
- [ ] **FFH-03 (offline):** `tools/test_cd_food.sh` runs; the only ids not in the last recipe dump are `truffle_pie` (dead, `fungiport #3`), the 7 culture cuts and the 6 glowing calamari cooks

### 1.4.0 leftovers 2 tests (open)

Rows of scratch run r1231 ([run doc](testing/scratch_run_2026-12-31.md): boots and setup). Each line names its batch.

- [ ] **FF-36:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) (rewrite of CQ-FF-04) Both sliced potatoes are used by dishes, and no recipe shows a barrier. Expected: nothing takes the barrier; both slices are taken by dishes together with other potatoes (shared 1 or more).
- [x] **CQ-FF-24:** ([k_food.qb](../tools/scratch_query/batches/r0101/k_food.qb)) Five new muffins: names, effects, an Oven page each, and cornmeal in place of flour. Expected: each muffin has its name, an Oven tab and an assembly tab; Orange Cranberry gives Regeneration and Shrinking, Lemon Poppy Haste and Refreshing; cornmeal has Oven uses and stands beside wheat flour. (TODO `baking/baked-goods #2`) *2027-01-01 scratch client PASSED (r0101, CQ-FF-24).*

## 8. History

- 2026-11-22: unblocked batch P2 (plan_unblocked_batch_1121.md): Potato Dough and Tofu (CD startup `produce.js`, stand-in
  sprites read in place), `#creativedelight:veggie_patty`, `#creativedelight:baked_potatoes` and the potato compat swap
  (`creativedelight/potato_compat.js`), animal milk tags for cheese, goat cheese from slices, chorus crate vibrating,
  melon juice mixing on the juice rule, cake base from batter. FF-18 to FF-21, SQ-FF-16 to -21, CQ-FF-04.

- 2026-11-20: `baked/misc` family and gingerbread to `bread/loaf` (4.9); the tool also writes the fruit x family
  matrix into fruit.md 4.1. SQ-FF-15.

- 2026-11-02: pancake family `dessert/pancake` and food type `sweet/pancake` (4.7): no base item, every pancake kept, Sweet Potato Pancakes a Display Delight placed dish; Veggies R7 folded; FF-15 to FF-17, SQ-PCK, CQ-PCK.
- 2026-10-25: family recipe helpers (4.5): cut, cook and bake rows of the Creative Delight scripts go through `global.foodFamily`; FF-09.
- 2026-10-27: `global.foodFamily` replaced by `global.CD.food` (4.5), culture family added; FFH-03, SQ-FFH-02.
- 2026-10-27: baked families restructured (pizza, quiche, lasagna, dessert; muffin / cupcake) and cookie, cake, pie,
  muffin and quiche members applied (4.6); Sponge Pie rename, honey cake split; FF-11 to FF-14.

- 2026-10-25: produce families (fruit to dairy) decided by the owner and applied (4.4). The 233 new Delight foods
  typed and sorted; `classify()` fixes for fish eggs, popsicles without the word, rice cakes, takoyaki, cabbage-wrapped
  rolls, squid rings and Vintage's pickle. Refreshed from the 2026-10-24 dumps.

- 2026-10-24: scanned the TODO rows of `food`, `cans`, `cooking`, `baking` and `dishes` and added every family-level
  recipe, definition or value they state as a Planned row in `RULES` (drinks Kettle / tea rules, jam, pickle, vinegar,
  dough, fats, cake, pie, cookie, pizza, quiche, feast, salad, golden values, stack sizes, seasoning). The rows they came
  from are In Progress in the TODO. Pancakes, patties and skewers as their own food types are noted on `pastry`, `meat`
  and `skewer`, not yet split into families (decision D2).

- 2026-10-23: written (families, stations, placement, cans, uses). Same day, restructured at the user's request: 3.1
  family rules (rule / planned / decision, with sources), 3.2 compliance, 3.3 foods without a family, 3.4 every member
  checked. `sandwich/bread` split into `square` and `roll` by the baked-goods #9 audit ("sandwich/square"), with
  its planned bread rows. `special` and four odd fits left the families (3.3); Bellini moved to mixed drinks (it is alcoholic,
  alcohol.md 11); golden cakes moved to golden food. Findings F1 to F9.
- 2026-10-28: Popsicle is its own family (`frozen/popsicle`: every popsicle, Cantaloupe and Corn Popsicle included); Shaved ice split out as `frozen/shaved_ice`. Members hand-synced in `food_families.md` and `food_families.json` because the food dump (2026-10-24) predates the Cantaloupe and Corn Popsicles: after the next `/dumpall`, run `python3 tools/food_families.py` and `food_catalog.py`.
- 2026-11-14 (SQ-LGM-13, plan_bugfix_1114.md 7.4): `food_families.json` now lists whole food blocks (their block items) beside the edible items, so the `*/whole` families (pie, cake, pizza, quiche, lasagna, feast) and the block snacks are no longer empty (75 ids added, all registered items). `seasoning_tags.js` checked: no seasoning lists a family today, and the family tags are wanted on the block items. Regenerated from the current dumps, which also moved some cans and dropped a few stale ids (diff in the session report).

## Owner ideas (scratchpad 2026-10-26)

- Coaster tag: cut every coaster item without its own model, or add a model for each (all raw, cooked, egg and dairy foods are in the tag now and those without a model lie flat; section 4.4): `cooking/kitchen #21`.

Scratch run r1126q (2026-11-26, [scratch_run_2026-11-26.md](testing/scratch_run_2026-11-26.md) 7.2): SQ-FF-15 PASS.
