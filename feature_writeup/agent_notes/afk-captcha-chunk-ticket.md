<!-- SPDX-License-Identifier: GPL-3.0-only -->
# AFK test: chunk unloading and the player ticket

Mechanics and gotchas for `misc-gameplay #11`. Writeup: [creative_compat.md](../creative_compat.md) 1.2. Code: Creative Compat `afk/AfkTests`,
`AfkHold`, mixins `AfkSkipPlayerMixin`, `IPAfkChunkLoaderMixin`, `AfkSleepStatusMixin`.

- **Two places unload chunks, both are needed.** `ChunkMap.skipPlayer` answers true (the game's own way for spectators; call
  `ChunkSource.move` once on each change) and Immersive Portals' `ChunkVisibility.getBaseChunkLoaders`, which loads by its own list and cancels
  the game's, must return no loaders. With only the first nothing unloads.
- **The player's own chunk must stay loaded.** Immersive Portals adds no ticket for chunks it already sent as directly loaded, and `skipPlayer`
  drops the game's player ticket, so the player's chunk and the eight around it unloaded in SQ-AFK-03. `AfkHold` holds a radius 1 region ticket
  (player chunk ticking level 32, the eight around level 33) while chunks are skipped; it follows a player who is moved or changes dimension.
- **`cdevtest chunk X Z` takes block coordinates**, not chunk numbers.
- **Bots and fake players** (any subclass of `ServerPlayer`) are exempt, or every scratch run longer than 10 minutes stalls; captures on a dev
  client need `idleMinutes = 0`. A zombie used to check mobs hits the bot after the answer, so the row expects the damage line.
- **Sleep:** `SleepStatus.areEnoughSleeping` and `areEnoughDeepSleeping` add AFK players only when at least one real sleeper is there; that is how
  R20 (AFK players leave the count) and R74 (they count) are met together.
- **Screen:** the blur is vanilla `shaders/post/blur.json`; the screen must not close other screens with items on the cursor (close the
  container on the server first). Screenshots of boats and bells in the world are partly obstructed: frame them clear of walls and mobs.
