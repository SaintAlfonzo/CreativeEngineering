<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Seasoning effects

What each pack flavor gives, one row per flavor (ruled 2026-11-17, [TODO](todo/todo.csv) `food/seasoning #5`). Source:
[flavors.js](../development/creativeDelight/src/main/resources/kubejs_startup/creativedelight/flavors.js). The catalog of
seasoning and sauce items is [seasonings.md](seasonings.md).

Every flavor gives +2 saturation points and no hunger or healing. A food holds one flavor, salt included; a grilled food
holds three. A pair on one food gives 1 more saturation point. Salt is the Salt mod's own mechanic ([salt.md](salt.md)),
not a flavor in this file; it takes a flavor slot.

| Flavor | Kind | Item | Beyond +2 saturation | Goes on |
|---|---|---|---|---|
| Cheese | seasoning | Cheese wedge | none | Popcorn only |
| Onion | seasoning | Onion, onion powder | none; pairs with Garlic (+1) | Cooked meat and fish, skewers, popcorn |
| Garlic | seasoning | Garlic, garlic powder | Speed I 10 s; pairs with Onion (+1) | Cooked meat and fish, skewers, popcorn |
| Sugar | seasoning | Sugar, powdered sugar | none; pairs with Ghost Pepper (+1) | Waffles, pancakes, sweet rolls, brownies, cookies, scones, misc baked goods |
| Ghost Pepper | seasoning | Ghost pepper powder | none; pairs with Sugar (+1) | Cooked meat and fish, skewers, popcorn, sweet desserts (no cookies or scones) |
| Ice | seasoning | Ice cubes | none | Juices, smoothies, lemonades, sodas |
| Void Pepper | seasoning | Crushed void pepper | none | Popcorn |
| Cumin | seasoning | Cumin powder | none | Cooked meat and fish, skewers |
| Pepper | seasoning | Pepper powder | eaten fast; pairs with Salt (+1) | Cooked meat and fish, skewers |
| Chili | seasoning | Chili powder | edible when full; 2 fire damage | Cooked meat and fish, skewers |
| Honey Mustard | sauce | Honey mustard sauce | the food's effects: chance x2, duration x0.5 | Cooked meat and fish, grilled skewers |
| Buffalo | sauce | Buffalo sauce | 2 damage; the food's effects: duration x0.5, level +1 | Cooked meat and fish, grilled skewers |
| Barbeque | sauce | Barbeque sauce | the food's effects: duration x2 | Cooked meat and fish, grilled skewers |
| Chorus Sauce | sauce | Chorus sauce | none | Cooked meat and fish, grilled skewers |
| Glowing Sauce | sauce | Glowing sauce | none | Cooked meat and fish, grilled skewers |
| Blazing Sauce | sauce | Ardent sauce | Fire Resistance 30 s | Cooked meat and fish, grilled skewers |
| Relish | sauce | Relish jar or bottle | none | Cooked meat and fish, grilled skewers |
| Grilled | station (Grill) | none: the Grill puts it on | takes no flavor slot and adds two | Raw skewers and meat flipped on the Grill |
