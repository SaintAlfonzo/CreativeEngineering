# iw-soil-wild-plants

> Wild plants/bushes/trees on Immersive Weathering soils - tag worldgen/grass_like_soils + tools/gen_soil_compat.py (65 kubejs/data overrides); scratch-server tested 2026-10-05

Moved from agent memory 2026-11-16 (last edited there 2026-10-05). Repo status docs win over any status line here.

Writeup: [crops.md](../crops.md) section 2.8.1 (block tag `worldgen/grass_like_soils`, `tools/gen_soil_compat.py`, the
`kubejs/data` overrides; tests CR-67, CR-68).

- Rerun the generator after updating Terralith, Vinery, Neapolitan, Fruits Delight or Geophilic.
- Configured-feature datapack overrides of Java-registered features do take effect (1.19.2 round-trips builtins through
  JSON); that is how the generator rebuilds those patches (`JAVA_BASES`). The mint pond and banana are Java-internal and
  have no Immersive Weathering soil biome, so they were left alone.
- Cheap before/after check for tag-gated worldgen: shrink the tag, `/reload`, and `/place feature` again.

Related: [vegetation-worldgen-system](vegetation-worldgen-system.md), memory `scratch-server-verify`.
