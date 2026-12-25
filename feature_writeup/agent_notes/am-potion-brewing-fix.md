# am-potion-brewing-fix

> Alex's Mobs potions use Forge BrewingRecipeRegistry (regular-item-locked); fixed by re-registering modifier mixes on vanilla PotionBrewing via MoreJS

Reference: [potions.md](../potions.md) (which brews are re-added and why: 2.3; machines: 2.4; mixins: 3).

Read before touching code:

- All potion logic is in one file, `potions.js`. Automatic Brewing must be rebuilt at postInit, then the dragon's breath
  fluid brews re-added.
- Traps (kubejs-ie, mixin crashes, Rhino): [potions.md](../potions.md) 3.1.
- Each `long_` / `strong_` potion needs its own item name lang key. `/dumppotions` writes
  `kubejs/exported/{mob_effects,potions}.json`.
