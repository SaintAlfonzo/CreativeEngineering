# water-biome-rules-ipo-driftwood

> biome_rules (water allow-list via Creative Common StructureBiomeRules), IPO as 1-in-8 outpost tower + IPO template-name fix, driftwood placed features x0.25; status in feature_writeup/structure_tuning.md

Moved from agent memory 2026-11-16 (last edited there unknown). Repo status docs win over any status line here.

Writeup: [structure_tuning.md](../structure_tuning.md) section 3.12 (water `biome_rules`, the IPO outpost plate and its
template-name fix, driftwood; tests ST-44 to ST-48).

- Gotcha: PoolTuner keeps an existing `current` value in `pool_config.json`, so changing a pool's weights in data also
  needs the `current` entry updated, or the old value wins.

Related: [structure-groups](structure-groups.md), [jigsaw-pool-tuning](jigsaw-pool-tuning.md).
