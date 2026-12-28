# Step 4d results: Vintage Delight's cheese hidden, mango without Rage Aura (2026-12-28)

Built, not installed, nothing run in game. Rulings: [plan](../../plan_1.4.0_build.md) B119 and B95; audit:
[audit_D.md](../cooking_1_4_0/audit_D.md) (fruit #5). File list: [step4d_files.csv](step4d_files.csv).
Short paths: ST = `development/creativeDelight/src/main/resources/kubejs_startup/`, K = `kubejs/data/creativedelight/kubejs/`,
VM = `development/creativeDelight/members/vintage/src/main/`, GEN = `kubejs/generation_scripts/food/`.

## 1. What was done

| Row or ruling | State | Main file |
|---|---|---|
| B119, `dairy-fats-and-batter #13`: wheel and slice hidden, no recipe, ids stay | built | `ST/vintagedelight/vintage_items.js`, `K/vintagedelight/recipes.js` |
| Cheese Burger takes any cheese | built | `K/creativedelight/sandwiches.js` |
| Canned Cheese Slice: made from goat cheese slice or red mushroom cheese wedge | built, generated | `tools/gen_can_types.py`, `GEN/can_types.json` |
| Cheese and protein tags | built | `VM/resources/data/forge/tags/items/` |
| Cheese wheel info page in JEI | removed | `VM/java/net/ribs/vintagedelight/compat/JEIVintagePlugin.java` |
| Loot, villager trades, tips | nothing names the wheel or the slice | - |
| `fruit #5`: no Rage Aura on 5 mango foods and 3 mango smoothies | built | `ST/fruitsdelight/fruits_foods.js`, `ST/creativedelight/smoothies.js` |

## 2. Defaults taken

- **Cheese Burger grid.** With any cheese its old grid would equal Delightful's Cheeseburger, so the fillings changed places.
  Its assembly starts on a bread slice with the onion (was: on the loaf with the cheese slice).
- **Vegan Hamburger assembly** starts with the patty (was: the onion), as the onion now starts the Cheese Burger.
- **Canned Cheese Slice** takes the two cheeses that have no can of their own. The full cheese tag would clash with
  Canned Flaxen Cheese. It is now eaten at normal speed (was: fast), as its new source is.
- **`surface_tags.js` keeps the cheese wheel**: it lists the placed block, and wheels placed in a world stay.
- Generated tables (food types, stacks, placeable, comfort pins) still name both items, as for the other B95 items.

## 3. Open points

- **The Cheese Mold still makes the hidden Cheese Wheel.** B119 leaves the mold open. The wheel can be placed and eaten from,
  but no longer cut into slices or built from them.
- Canned Mango Salad keeps Rage Aura until the cans of step 7.
- **`gen_can_types.py` does not run through** ("duplicate can canned_golden_melon_slice"), with or without this step.
  The can row was therefore applied to `can_types.json` by hand, equal to the changed source line; the member files were
  written by the generator from that file. Step 7 must fix this first. The same run also wants to move Canned Powdered
  Milk from the `minecraft` to a `creativedelight` member file; that move was not kept.
- The comment at the cheese keys of Common's `item_dict.js` still names the cheese slice; left, as it alone would need a Common rebuild.

## 4. Player-visible changes, old -> new

- Cheese Wheel and Cheese Slice (Vintage Delight): hidden, not craftable (was: craftable, cuttable). Existing ones stay.
- Cheese Burger: any cheese (was: Vintage Delight's cheese slice), new grid order.
- Canned Cheese Slice: from Goat Cheese Slice or Red Mushroom Cheese Wedge (was: cheese slice), normal eating speed (was: fast).
- Mango Jello, Mango Jelly, Mango Milkshake, Mango Salad, Mango Tea: no Rage Aura. Same for the Orange Mango, Peach Mango and
  Mango Pineapple Smoothies (was: 10 s, 10 s, 20 s). All other effects stay.

## 5. Test lines

| Row | Setup | Action | Expected | Look |
|---|---|---|---|---|
| B119 | restart with the new jar | list recipes with output `vintagedelight:cheese_wheel` or `cheese_slice` | none, apart from the Cheese Mold's own processing | server |
| B119 | JEI search "cheese" | read the list | no Vintage Delight Cheese Wheel, no Cheese Slice | client |
| B119 | a world with a placed wheel and slices in a chest | load it with the new jar | both still there, slices edible | server |
| B119 | crafting grid | the Cheese Burger grid of JEI with Flaxen, Goat and Red Mushroom cheese in turn | Cheese Burger each time; Delightful's grid still gives the Cheeseburger | server |
| B119 | Create depot and deployers | run the Cheese Burger and the Vegan Hamburger assembly from JEI | each gives its own burger | server |
| B119 | canning | can a goat cheese slice, a red mushroom wedge, a flaxen wedge | Canned Cheese Slice twice, then Canned Flaxen Cheese | server |
| fruit #5 | full hunger bar reset between foods | eat the 5 mango foods and drink the 3 smoothies | no Rage Aura; Strength III as before | server |
| fruit #5 | - | eat a raw ghost pepper | Rage Aura 10 s | server |

## 6. Checks

- `tools/assembly_clash.py`: 374 assemblies, 0 problems. `tools/food_values.py --test`: all as expected; the 5 mango foods are the only new
  differences to the dump. The smoothies are not in that prediction (scripts register them).
- `:creativeDelight:build` passes; the jar holds the changed Vintage member and the two new can files.
- Not verified: recipes in a running game, JEI, the grid difference of the two cheeseburgers (compared by reading only).
