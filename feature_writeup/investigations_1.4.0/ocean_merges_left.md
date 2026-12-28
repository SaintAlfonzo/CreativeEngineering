<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Seafood merges that are left (2026-12-27)

**Type:** investigation report for `largecontent/mod-additions #5` and `creativedelight/members #6`, ruling B42 of
[plan_1.4.0_investigations.md](../plan_1.4.0_investigations.md). Nothing in the pack was changed.

Covers Ocean's Delight, Oceanic Delight, Miner's Delight, Hostile Delight, and the fish of Rustic Delight, Alex's Mobs
and Upgrade Aquatic. Values are hunger / saturation points.

## Findings

### Done, seen in code or in the dump

| Topic | Evidence |
|---|---|
| Fishing net tags and loot | [fishing_net_tags.js](../../kubejs/data/creativedelight/kubejs/oceanic_delight/fishing_net_tags.js), five tables in the dump |
| Squid drops one item, cut into calamari and ink | [miners_delight/loot.js](../../kubejs/data/creativedelight/kubejs/miners_delight/loot.js), [recipes.js](../../kubejs/data/creativedelight/kubejs/miners_delight/recipes.js) |
| Tentacle items removed; tentacle dishes take calamari and squid | [oceansdelight/tags.js](../../kubejs/data/creativedelight/kubejs/oceansdelight/tags.js); both tentacle tags hold the same six items |
| Guardian Shell drop and cut, Guardian Tail merged into the Hostile fillet | [oceansdelight/loot.js](../../kubejs/data/creativedelight/kubejs/oceansdelight/loot.js), [merges_oceansdelight.json](../../development/creativeDelight/src/main/resources/data/creativedelight/swaps/merges_oceansdelight.json) |
| Caesar Salad and Potato Salad merged | [merges_oceanic_delight.json](../../development/creativeDelight/src/main/resources/data/creativedelight/swaps/merges_oceanic_delight.json), [merges_oceanic_delight_potato.json](../../development/creativeDelight/src/main/resources/data/creativedelight/swaps/merges_oceanic_delight_potato.json) |
| Fish and Chips merged, tempuras removed | [pneumaticcraft/recipes.js](../../kubejs/data/creativedelight/kubejs/pneumaticcraft/recipes.js) |
| Sea pickle slices, caviar names, Caviar Roll takes ancient eggs | [oceanic_delight/recipes.js](../../kubejs/data/creativedelight/kubejs/oceanic_delight/recipes.js) |

Already ruled or already in the 1.4.0 build, so not asked: no guardian food merge, slab and eye drops stay, the Hostile
Delight removals (B39), Guardian Roll recipe (`mod-additions #50`), any raw fish in the Glowing Ink Pasta, seafood
effects (B50), medley recipes (B53), caviar as an option.

### Left

- **Two dishes are both named Takoyaki.** Neither is used in another recipe.

  | | Miner's Delight | Oceanic Delight |
  |---|---|---|
  | Value | 12 / 13.2, Comfort 240 s | 9 / 9 |
  | Pot recipe | 2 calamari or squid, dough, onion, bowl -> 1 | 1 calamari or squid, dough, egg, kelp -> 2 |
  | Placeable, chopsticks | yes | no |

- **Two nearly identical glowing pastas.** Miner's Glow Ink Pasta: 14 / 30.8, Glowing 60 s, Comfort 240 s, from raw
  fish, pasta, glow berries and a glow ink sac. Hostile's Glowing Ink Pasta: 9 / 16.2, Glowing II and Night Vision II
  90 s, from cod, pasta and Glowing Sauce (2 glow ink sacs). With the ruled any-fish change the recipes are almost equal.
- **Catfish and Flying Fish are missing from the shared fish tags.** `#forge:raw_fishes` holds cod, salmon, tropical
  fish, perch, pike, lionfish, squid and calamari, but not Raw Catfish, its slice or Flying Fish; `#forge:cooked_fishes`
  lacks both cooked catfish forms. 15 recipes ask for the raw tag, among them Fish Stew, Squid Ink Pasta and Fish
  Oil.
- **Six sushi rolls have no sequenced assembly,** while the pack's rule gives every roll one
  ([roll_delight/recipes.js](../../kubejs/data/creativedelight/kubejs/roll_delight/recipes.js), header): Shrimp Roll,
  Egg Roll, Caviar Roll, Sea Pickle Roll, Fugu Roll, Elder Guardian Roll. The last two also give 1 roll a craft, where
  the Farmer's Delight and Rustic Delight two-slice rolls give 2.
- **Twelve pot meals have no heatless hand craft,** which [recipes_cooking.md](../recipes_cooking.md) section 2.3 asks
  for. Oceanic: Caviar Noodle Soup, Globular Rice, Glow Squid Stew, Pasta with Eyeball, Shrimp Rice, Shrimp Stew.
  Ocean's: Braised Sea Pickle. Miner's: Bat Soup, Cave Soup, Glow Ink Pasta, Insect Stew, Pasta with Veggieballs.
- **Cans were never decided** for these mods ([gen_can_types.py](../../tools/gen_can_types.py), `UNDECIDED_MODS`). Only
  Guardian Soup, Stuffed Squid, Bat Soup, Cave Soup, Insect Stew and the Golden Nutritional Bar have one.
- **Looked at and fine as they are:** Squid Rings (5 / 5, calamari and dough) and Fried Calamari (12 / 19.2, oil and
  batter) are a cheap and a rich dish; Stuffed Squid, Stuffed Cod and Stuffed Pufferfish are different animals.

## Choices for the owner

1. **Takoyaki.**
   - Recommended: keep Miner's (richer, placeable, works with chopsticks), merge Oceanic's into it, and remove
     Oceanic's recipe. If that recipe stayed it would give two of the bowl dish without a bowl.
   - Alternative: keep both and rename Oceanic's, for example "Takoyaki Skewer".
   - Adds to the build: one merge list file and one recipe removal.
2. **The glowing pastas.**
   - Recommended: keep both and rename Hostile's to "Glowing Sauce Pasta", after its sauce.
   - Alternative: merge Hostile's into Miner's Glow Ink Pasta; the Night Vision version is then gone.
   - Adds to the build: one name (alternative: a merge file, and the ruled any-fish change drops out).
3. **Catfish and Flying Fish as fish.**
   - Recommended: add Raw Catfish, Raw Catfish Slice and Flying Fish to the raw tag, and the two cooked catfish forms to
     the cooked tag. Leave out Blobfish (poisonous, has its own Fish Oil recipe), shellfish and guardian.
   - Alternative: leave the tags as they are.
   - Adds to the build: two tag lines.
4. **Assemblies for the six rolls.**
   - Recommended: add all six, and let the Fugu Roll and Elder Guardian Roll give 2 a craft like the others.
   - Alternative: add the assemblies only and leave both at 1.
   - Adds to the build: six assembly lines, two recipe counts.
5. **Heatless crafts for the twelve pot meals.**
   - Recommended: add them by the existing rule (cooked forms, one more of the main ingredient, hand craft only).
   - Alternative: rule these dishes pot-only.
   - Adds to the build: up to twelve recipes; those whose ingredients have no cooked form need a substitute.
6. **Cans.**
   - Recommended: can Caviar and Shrimp, and close the question for the rest with "no can".
   - Alternative A: also can Shrimp Stew, Glow Squid Stew and Caviar Noodle Soup.
   - Alternative B: leave it for a later version.
   - Adds to the build: two cans (alternative A: five), each needing a label picture from you or the existing tools.

## Not verified

- Nothing was seen in game. Recipes, tags and values are from the dump of 2026-12-27 02:08; the uncommitted cooking work
  in the tree is newer and was read as code only.
- Assembly inputs are empty in the dump; which rolls have one was read from recipe ids and the scripts.
- The effects of Hostile's pasta come from its code.
- That a merged recipe would give the bowl dish without a bowl is inferred from how merges rewrite recipes.
