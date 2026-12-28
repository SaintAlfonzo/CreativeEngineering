# structure-ground-match

> Creative Common worldgen/GroundMatch swaps a structure template's grass/dirt base for sampled local ground where grass isn't native (volcanic peaks ruins); CEConfig [worldgen.ground_match]; status in feature_writeup/structure_tuning.md

Moved from agent memory 2026-11-16 (last edited there unknown). Repo status docs win over any status line here.

Writeup: [structure_tuning.md](../structure_tuning.md) section 3.8 (hooks, how the ground is sampled, modes, family
tags, `[worldgen.ground_match]`; tests ST-27 to ST-32).

- Offline test: GroundMatchTest in `tools/test_worldgen_tools.sh` (the pure `rewrite()` is split out for it); the Java
  test classpath is shared in `tools/java_test_cp.sh`.

Related: [structure-groups](structure-groups.md), [jigsaw-pool-tuning](jigsaw-pool-tuning.md), [worldgen-config-cdevplace](worldgen-config-cdevplace.md).
