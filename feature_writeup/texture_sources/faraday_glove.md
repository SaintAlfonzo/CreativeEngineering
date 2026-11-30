# Faraday Gloves textures: sources and steps

Two variants of the item texture, switched by a config option (owner, 2026-11-29). Rebuild with
`python3 feature_writeup/texture_sources/faraday_glove/build_glove_textures.py` (from the instance root).

| File (`development/creativeEquipment/src/main/resources/assets/creativeequipment/textures/item/`) | What it is | Used |
|---|---|---|
| `faraday_glove_feet.png` | the owner's hand edit (`texture_sources/faraday_glove/owner_edit.png`) recolored with the feet palette, feet outline shades copied onto the outline | dev instance; **final distribution** |
| `faraday_glove_model_feet.png`, `faraday_glove_model_original.png` | the worn-model textures: Alex's Mobs `falconry_glove_model.png` (the 32x32 layout of the hand cuboid) recolored with the matching glove texture as the palette | the worn glove, switched with the item texture |
| `faraday_glove_original.png` | Alex's Mobs `falconry_glove.png` recolored with the feet palette, no manual tuning | shipped default until the final release |

Steps: `palette_swap.py <glove> armor_faraday_feet.png` (IE jar) with default options for both; for the feet variant the
outline is then recolored per pixel: top and left edges `#2d2d2d`, right and bottom edges alternate `#191919` and
`#212121` (by row on right edges, by column on bottom edges), the shades the feet texture uses. The outline step is a few
lines of Pillow in the script, not one of the owner's tools.

Config switch (to be built with the glove item, plan_shocked_electrified.md S4): a client option choosing `feet` or
`original`; the code default and the distributed value are `original`, the dev instance sets `feet`.
**Before the final distribution, switch the shipped value to `feet`** (TODO `electrified-blocks` release note).

Worn model (step after the two item textures: `palette_swap.py falconry_glove_model.png <glove texture>`): the glove is drawn in the hand from a separate 32x32 model texture (Alex's Mobs `falconry_glove_model.png`,
a 5x5x6 cuboid), not from the inventory icon. A Faraday glove worn model needs its own texture of that layout.
