<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 3a results: defaults, config keys, what later steps need (2026-12-27)

Plan: [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Rows are linked by id; statuses are in `todo.csv`.

## New config keys

| File, section | Key | Default | Meaning |
|---|---|---|---|
| creativecommon-common.toml `[effects]` | `armorEffectSeconds` | 40 | length of worn armor effects (was 2 s, fixed) |
| | `armorEffectRenewSeconds` | 10 | given again at this many seconds left, one second earlier in practice |
| | `removed` | + `fruitsdelight:suspicious_smell` | effect no longer applied |
| creativecommon-common.toml `[phantoms]` | `insomniaMultiplier` | 2.0 | 144000 ticks without sleep (vanilla 72000): 2 hours of play, 2 pack days |
| | `onlySleepless` | true | phantoms attack only players over that limit |
| | `baneFleeRange` | 16 | blocks from a player with Phantom Bane |
| | `baneDespawnSeconds` | 10 | a scared phantom is gone after this, no drops |
| creativecompat-common.toml `[jars]` | `dustsPerLayer` | 3 | 12 layers x 3 = 36 dusts |
| | `glow` | 4 | light level with redstone, glowstone or gunpowder inside |
| jeed-client.toml | `hidden_effects` | + `fruitsdelight:suspicious_smell` | |

All are in the code, in `config/` and in `configs_edited/root_config/`.

## Defaults taken

- **effects #23:** renewed at 11 s, not 10 s: the icon blinks and Night Vision flickers from 10 s on. Horse armor gets
  the pass interval (5 s) on top. Effects outlast the armor by up to 40 s. The echo set follows the same rule.
- **mob-and-block-tweaks #14:** a scared phantom keeps fleeing until it is gone. Named or persistent ones flee but stay.
  Phantom Bane still resets the time without sleep when it ends.
- **potions/effects #17, effects #25:** Haste + fermented spider eye gives Miner's Delight's Mining Fatigue (3 min), as
  before. Creative Common's own Mining Fatigue (prismarine crystals, 1.5 min) stays.
- **B4:** a row with `unlessCrouching: true` runs 10 ticks. It is never removed, so a beacon's effect stays.
- **B30:** first column as wide as its longest line + 35 px, at most 120; 2 px gap; the second column keeps 120. Two
  columns now also show on screens too narrow for 240 px.
- **B37, B47:** dusts are `#forge:dusts` + gunpowder, one kind per jar. The level is drawn with the largest opaque square of
  the item's sprite, repeated. New groups `candy_mix`, `gems`, `fuels` hold 12. The three older sweet groups stay.
- **B59:** makeStuckInBlock keeps ending the fall damage count, but sets no speed.
- **B85:** the trim layer never asks the armor item for its texture.
- **ui/misc #1:** left out, the owner's render does not exist.

## Old worlds

| Old | Now | How |
|---|---|---|
| `rusticdelight:haste`, `long_haste`, `strong_haste` | `creativecommon:` same names | `swaps/effects_potions.json`, read by PotionByNameRemapMixin for bottles |
| `miners_delight:haste`, `long_haste`, `strong_haste` | `creativecommon:` same names | same |
| Suspicious Smell | registered, no longer applied | running effects end by themselves |
| Jars | same slots and tags | contents are packed again on load; none are dropped by it |

## Still needed in Creative Atmosphere for B59 (step 6)

1. BlockRunner speed modifier below 0: drop it last in `mixin/BlockRunnerBlockStateMixin` (after FrozenMobs) and in
   `surface/SurfaceLayers.sunkInSnow`. On effect start remove a negative modifier; on its end clear `LivingEntity.lastPos`
   (`f_20956_`), as BlockRunner looks again only when the block below changes.
2. `temperature/Sticky.onLivingTick`: speed factor 1, no sticky fluid drag.
3. `surface/SinkingRender.depth()`: 0.
4. Pass-through tiers (`surface/PassThrough`: cobweb, crops, leaf piles, snow layers): no slowdown. Not through
   `PassThrough.exempt()`, which also drops fall cushioning.
5. WTHIT speed lines. Then the Steady text (`effect_names.js`, `rp_ladder.csv`), which does not name the new part yet.

**Creative Flesh** needs nothing: its entrails brake in `stepOn`, which the Common part covers.

## Other follow-ups

- The loading tip "Phantoms spawn after three nights without sleep" (`tips.json`) is corrected in step 3b.
- Equipment rows for B4 (felsic Haste I, dragon Haste II) are step 6.
- `tools/jei_world/tab_drops.py` knows the dust row and hides groups inside a larger one; the tab needs a new dump and run.
- `gen_can_types.py --members` also splits the powdered milk can into new files; that part was not kept.
