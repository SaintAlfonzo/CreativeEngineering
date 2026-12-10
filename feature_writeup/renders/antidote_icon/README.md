<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Antidote effect icon: Alex's Mobs candidates

Review renders for the Antidote icon (plan_dated_fixes.md 4.21, DF23). Alex's Mobs 1.21.1 for 1.19.2 has no antivenom
or vial item; the closest textures are copied unchanged from `mods/alexsmobs-1.21.1.jar` into `am/`:

| # | file | jar path |
|---|---|---|
| 1 | am/poison_resistance.png | assets/alexsmobs/textures/mob_effect/poison_resistance.png (18x18 effect icon) |
| 2 | am/poison_bottle.png | assets/alexsmobs/textures/item/poison_bottle.png |
| 3 | am/komodo_spit_bottle.png | assets/alexsmobs/textures/item/komodo_spit_bottle.png |
| 4 | am/stink_bottle.png | assets/alexsmobs/textures/item/stink_bottle.png |
| 5 | am/blood_sac.png | assets/alexsmobs/textures/item/blood_sac.png |

Comparison sheet (8x nearest neighbor, inventory gray and dark backgrounds): [am_candidates_x8.png](am_candidates_x8.png).
Review copies only, not textures in use. The pick, copied or palette swapped with `textureswapper/palette_swap.py`,
gets a `feature_writeup/texture_sources/sources.csv` row when applied.
