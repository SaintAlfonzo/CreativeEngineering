# armor-tool-effects

> global.armorEffects piece/set/mount (horse armor slot 401), global.toolEffects onHit/held, bonemeal charm

Reference: [armor_effects.md](../armor_effects.md); bonemeal charm (tag `#creativeequipment:bonemeal_charms`, add an item
to the tag to extend it): [fixes_compat.md](../fixes_compat.md) 2.9.

Read before touching code:

- Effect lists are startup scripts (restart, not `/reload`); effect ids resolve lazily on first use.
- Server scripts share one top-level scope: a repeated `const` name knocks a file out.
- Which call to use for worn, held, on-hit and mob-worn effects: [armor_effects.md](../armor_effects.md) section 3.

See also [echo-tier-gear](echo-tier-gear.md), [dragon-gear-notes](dragon-gear-notes.md).
