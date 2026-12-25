# blockrunner-speed-tiers

> Walk-speed-by-block = BlockRunner (Fuzs) via blockrunner:surface/* tags filled with global.tags.addMatching in blocktags.js; t.mirror() for SecurityCraft copies; tools/blockrunner_scan.py finds tagless blocks

Reference and tests: [blockrunner.md](../blockrunner.md) (tiers 2, tag building 3.1, config 3.7, offline checks 6).

Read before touching code:

- One tier per block, or the speed is random per reload. Soul sand stays untiered (Soul Speed).
- After adding mods: `/dumptags` + `/kubejs export`, then the scan and sim in [blockrunner.md](../blockrunner.md) 6.
- BlockRunner overrides only the speed factor; a block's own friction and jump stack on top (3.5 there).
- Smaller traps: [blockrunner.md](../blockrunner.md) 3.13.
- perfBot speed reads: spawn bots on the block's surface; a falling bot never refreshes the modifier.

See also [camo-walk-speed](camo-walk-speed.md), [sinking-blocks-investigation](sinking-blocks-investigation.md).
