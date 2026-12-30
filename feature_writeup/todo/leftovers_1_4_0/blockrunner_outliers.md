<!-- SPDX-License-Identifier: GPL-3.0-only -->
# BlockRunner outliers: groups to mark (2026-12-29)

Row `gameplay/blockrunner #5`, [plan](../../plan_1.4.0_leftovers.md) L23, test BR-60 in
[blockrunner.md](../../blockrunner.md). Nothing in the pack was changed. Source: `kubejs/exported/surface_audit.json`
(2026-12-29), 159 blocks whose own friction, jump or speed is not the usual one. Every block with its values:
[blockrunner_outliers.csv](blockrunner_outliers.csv).

Seven of the 159 are vanilla blocks with vanilla values and are left out: Ice, Packed Ice, Blue Ice, Frosted Ice, Slime
Block, Honey Block, Soul Sand. The other **152 blocks are in 23 groups**: a change is recommended for 9 groups
(47 blocks), keeping the other 14 (105 blocks).

**Marked 2026-12-30** (owner, plan L48, L49): groups 1 to 9 as recommended, all others stay. Jello, jam, ice and the other slippery
blocks get a review of their own later. Built the same day.

## 1. How to mark

Write in the empty `Mark` column: `ok` (do what is recommended), `keep`, `normalize`, or a tier name. The CSV has the
same column for a single block that should differ from its group.

- **Keep:** nothing changes.
- **Normalize:** the block's own value is set to vanilla's (or to the value named); the tier stays.
- **Join a tier:** the block moves to that speed tier; its own friction and jump stay.

## 2. How to read the values

- Normal blocks have friction 0.6, jump 1.0 and speed 1.0. Vanilla's own special ones: ice 0.98, blue ice 0.989 and
  slime 0.8 friction; honey speed 0.4 and jump 0.5; soul sand speed 0.4.
- **Own speed never counts on these blocks.** Every one has a tier, and BlockRunner replaces the block's own speed with it.
- **Friction and jump do count**, on top of the tier. "Walk now" is the tier times the effect of friction on steady
  walking, computed from the vanilla formula (1.00x = a plain block with no tier), not measured in game.
- **More friction value is not more speed:** 0.8 walks at 0.70 of normal, 0.9 at 0.74, 0.98 at 0.96, 1.0 at 1.09 and
  1.05 at 1.90. The slide after you stop, at the same speed, only gets longer: 1.7x normal at 0.8,
  4x at 0.98 and 10x at 1.05.
- Jump 1.0 clears 1.25 blocks; 0.5 clears 0.4, 0.8 clears 0.85, 1.25 clears 1.9, 1.5 clears 2.6 and 3.0 clears 8.9.
- A bottom slab uses the friction of the block under it (vanilla), so groups 1 and 2 describe full blocks and stairs.

## 3. A change is recommended

| Mark | # | Group | n | Blocks | Mod | Own values | Tier today | Walk now | What a player feels | Recommended | Effect or reason |
|---|---|---|---|---|---|---|---|---|---|---|---|
| ok | 1 | **Confectionery bricks** | 15 | Chocolate, Dark, White and Ruby Chocolate Bricks, Caramel Block: block, slab, stairs: `create_confectionery:*_bricks*` | Create: Confectionery | friction 0.8 | `confectionery` 0.85 | 0.60x | Slower than every other chocolate block (0.85x), and you stop a little later | **Normalize friction to 0.6** | 0.60x -> 0.85x, like plain chocolate and gingerbread |
| ok | 2 | **Packed ice shapes** | 7 | Polished Packed Ice (5 shapes), Chiseled Packed Ice, Packed Ice Pillar: `architects_palette:*packed_ice*` | Architect's Palette | friction 0.8 | `slippery` 1.25 | 0.88x | An ice that is slower than stone, with a short slide; real packed ice is 1.20x with a long slide | **Normalize friction to 0.98 (packed ice)** | 0.88x -> 1.20x, the full ice slide |
| ok | 3 | **Smooth plastic bricks** | 16 | Smooth Plastic Construction Brick, 16 colors: `pneumaticcraft:smooth_plastic_brick_*` | PneumaticCraft: Repressurized | speed 1.35 | `constructed_brick` 1.25 | 1.25x | Same speed as any brick; the mod's own 1.35 boost is hidden by the tier, while the tooltip says "Great for running on!" | **Join tier `concrete`** | 1.25x -> 1.40x, faster than ordinary plastic bricks again |
| ok | 4 | **Paraffin wax** | 1 | Block of Paraffin Wax: `immersivepetroleum:paraffin_wax_block` | Immersive Petroleum | friction 1.05, speed 0.95 | `soft` 0.88 | 1.68x | Slow to get going, then faster than asphalt, and very hard to stop. Its tooltip says 5% slower and slippery | **Normalize friction to 0.98 (ice), keep tier `soft`** | 1.68x -> 0.85x with an ice slide; matches the tooltip better |
| ok | 5 | **Permafrost** | 1 | Permafrost: `immersive_weathering:permafrost` | Immersive Weathering | friction 1 | `natural_rough` 0.92 | 1.00x | Normal speed, but you slide as far as on ice; the tier calls it rough ground | **Normalize friction to 0.6** | 1.00x -> 0.92x, no slide, like the other rough soils |
| ok | 6 | **Hazard Block** | 1 | Hazard Block: `create_dd:hazard_block` | Create: Dreams & Desires | jump 0.8, speed 0.8 | `constructed_smooth` 1.25 | 1.25x | You cannot jump up a full block from it; the mod's own slowdown (0.8) is hidden | **Normalize jump and speed to 1.0** | Normal jumps, like the other hazard-stripe blocks |
| ok | 7 | **Crystallized honey** | 1 | Crystallized Honey Block: `buzzier_bees:crystallized_honey_block` | Buzzier Bees | friction 0.98 | `glass` 1 | 0.96x | Slides like ice, but no ice speed | **Join tier `slippery`** | 0.96x -> 1.20x, the same as ice |
| ok | 8 | **Frozen prismarine** | 4 | Frozen Prismarine, Frozen Prismarine Bricks, Frozen Dark Prismarine, Frozen Sea Lantern: `philipsruins:frozen_*` | Philip's Ruins | friction 0.9 | `constructed_brick` 1.25, `constructed_smooth` 1.25, `glass` 1 | 0.74x / 0.93x | A little slower than normal, medium slide; the lantern is slowest | **Join tier `slippery`** | Lantern 0.74x -> 0.93x; the other three keep 0.93x |
| ok | 9 | **Rainbow Glass** | 1 | Rainbow Glass: `alexsmobs:rainbow_glass` | Alex's Mobs | friction 0.97 | `glass` 1 | 0.92x | Slides almost like ice; no other glass does | **Normalize friction to 0.6** | 0.92x -> 1.00x, no slide |

## 4. Keep is recommended

| Mark | # | Group | n | Blocks | Mod | Own values | Tier today | Walk now | What a player feels | Recommended | Effect or reason |
|---|---|---|---|---|---|---|---|---|---|---|---|
| keep | 10 | **Jello blocks** | 32 | 22 Fruits Delight and 10 Vintage Delight fruits: `*_jello_block` | Fruits Delight, Vintage Delight | friction 0.8 | `very_sticky` 0.45 | 0.32x | Very slow crawl, slower than honey; bounces like slime. Tooltips say "Slippery" | **Keep** | Owner 2026-11-29 (`gameplay/blockrunner #9`): very sticky, bouncy. Alternative: join `slippery`, 0.32x -> 0.88x, so the tooltip is true |
| keep | 11 | **Jam blocks** | 32 | 22 Fruits Delight and 10 Vintage Delight fruits: `fruitsdelight:*_jelly_block`, `vintagedelight:*_jam_block` | Fruits Delight, Vintage Delight | speed 0.4 | `very_sticky` 0.45 | 0.45x | Slow like honey, but you jump normally (honey: 0.4 blocks) | **Keep** | Owner 2026-11-29 (`gameplay/blockrunner #9`): no jump change |
| keep | 12 | **Painted Asphalt** | 16 | Painted Asphalt, 16 colors: `create_dd:*_asphalt_block` | Create: Dreams & Desires | jump 1.25 | `asphalt` 1.5 | 1.50x | Fast, and you jump 1.9 blocks (over a fence); Asphalt Concrete jumps normally | **Keep** | Recorded choice (blockrunner.md 3.5); normalize = 1.25-block jumps |
| keep | 13 | **Asphalt Concrete** | 3 | Asphalt Concrete, slab, stairs: `immersivepetroleum:asphalt*` | Immersive Petroleum | speed 1.2 | `asphalt` 1.5 | 1.50x | Only the tier speed; the mod's own 1.2 is hidden | **Keep** | Already as decided |
| keep | 14 | **Porous Flesh and Entrails** | 5 | Porous Flesh, Entrails (4 shapes): `biomesoplenty:porous_flesh`, `architects_palette:entrails*` | Architect's Palette, Biomes O' Plenty | jump 0.5 | `very_sticky` 0.45 | 0.45x | Slow, and honey's small jump | **Keep** | Set by the pack on purpose |
| keep | 15 | **Other ices** | 5 | Thin Ice, Brittle Ice, Reinforced Ice, Packed Ice and Blue Ice: `immersive_weathering:thin_ice`, `frostbittenbackport:brittle_ice`, `securitycraft:reinforced_*ice` | Frostbitten Backport, Immersive Weathering, SecurityCraft | friction 0.98 / 0.989 | `slippery` 1.25 | 1.20x / 1.27x | Same as the vanilla ice they copy | **Keep** | Matches vanilla ice |
| keep | 16 | **Soap Block** | 1 | Soap Block: `supplementaries:soap_block` | Supplementaries | friction 0.94 | `slippery` 1.25 | 1.02x | About normal speed, long slide | **Keep** | Meant to be slippery |
| keep | 17 | **Launchers** | 3 | Copper and Brass Sticky Launcher; Spring Launcher head (no item): `create_things_and_misc:*sticky_launcher`, `supplementaries:spring_launcher_head` | Create: Things & Misc, Supplementaries | jump 1.18 / 1.5 / 3 | `functional` 1, `sticky` 0.65 | 0.65x / 1.00x | Copper throws you 2.6 blocks up, brass 8.9, when you jump | **Keep** | That is what they are for |
| keep | 18 | **Clouds** | 2 | Cloud Block, Static Cloud Block: `cloudstorage:cloud`, `static_cloud` | Cloud Storage | friction 0.87, jump 1.5 | `functional` 1 | 0.71x | Slow, short slide, 2.6-block jumps, half of your fall bounces back | **Keep** | Meant to feel like a cloud |
| keep | 19 | **Slime look-alikes** | 2 | Banana Slug Slime Block, Framed Bouncy Cube: `alexsmobs:banana_slug_slime_block`, `framedblocks:framed_bouncy_cube` | Alex's Mobs, Framed Blocks | friction 0.8, jump 0.5, speed 0.4 | `very_sticky` 0.45, `camouflage` 1 | 0.32x / camo x 0.70 | The slug block is slime plus honey; the cube bounces and slides at its camo's speed | **Keep** | Matches slime and honey |
| keep | 20 | **Banana Peel** | 1 | Banana Peel: `alexsmobs:banana_peel` | Alex's Mobs | friction 1 | `decorative` 1 | 1.09x | You slip: you slide about five times as far as normal | **Keep** | The joke of the block |
| keep | 21 | **Mulberry Jam Block** | 1 | Mulberry Jam Block (the Upgrade Aquatic one): `upgrade_aquatic:mulberry_jam_block` | Upgrade Aquatic | friction 0.8 | `very_sticky` 0.45 | none | You sink into it and hardly move; it has no top to walk on, so tier and friction never count | **Keep** | No effect on walking |
| keep | 22 | **Rope** | 1 | Rope: `supplementaries:rope` | Supplementaries | speed 0.7 | `functional` 1 | 1.00x | Normal; the mod's own slowdown (0.7) is hidden | **Keep** | No effect today |
| keep | 23 | **Vent Straight** | 1 | Vent Straight: `davebuildingmod:vent_straight` | Dave's Building Extended | speed 1.4 | `decorative` 1 | 1.00x | Normal; the mod's own boost (1.4) is hidden, the other vents have none | **Keep** | No effect today |

## 5. Worth knowing before marking

- **Group 10:** the 2026-11-29 ruling kept Jello very sticky and bouncy. New since then: the friction makes it 0.32x,
  slower than honey (0.45x), and both mods' tooltips call it slippery.
- **Groups 7 and 8:** joining `slippery` also puts them in the scope of `gameplay/blockrunner #4` (soap slip and boat
  glide on slippery blocks), if that is built.
- **Group 2:** Architect's Palette's packed ice bricks are not listed, because they grip normally (friction 0.6, 1.25x).
  Normalizing the shapes to 0.6 instead of 0.98 would match those bricks.
- **Group 4:** 1.05 is the highest friction in the pack and the only one here that ends up faster than asphalt (1.50x).
- **WTHIT's Run Speed line** shows the tier only, so it reads 0.45x on Jello and 0.88x on Paraffin Wax.
- **Build after marking:** normalizing is a line per group in `kubejs/startup_scripts/changes/block_properties.js`
  (restart); joining a tier is a tag line in Creative Atmosphere's `surface_tags.js` (`/reload`).
