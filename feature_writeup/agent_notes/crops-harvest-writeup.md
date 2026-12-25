# crops-harvest-writeup

> Crop soils / Quark replant / hoe harvesting reference in feature_writeup/crops.md (CR- tests); crop parity layer (2 tags + Quark config line + 4 mixins) first used for tobacco, is THE pattern for other crops

Moved from agent memory 2026-11-16 (last edited there 2026-10-02). Repo status docs win over any status line here.

Read [crops.md](../crops.md) section 2.1 before any crop, soil or harvest question. Right-click replant and the hoe area
mechanics both come from Quark (2.2, 2.3).

- To bring another crop in line, follow the checklist in [crops.md](../crops.md) section 2.6: extend the two block tags
  and the Quark `Harvestable Blocks` config; the only per-crop code is a placement mixin for a hard-coded soil check.

Related: [hoe-harvest-area](hoe-harvest-area.md), [creative-common-coremod](creative-common-coremod.md).
