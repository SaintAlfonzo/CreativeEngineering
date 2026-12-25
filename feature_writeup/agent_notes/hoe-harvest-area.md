# hoe-harvest-area

> Per-hoe Quark harvest area 1x1-9x9 via creativeengineering:hoe_harvest/NxN item tags; even sizes biased toward look; generated tooltip; status in feature_writeup/crops.md

Moved from agent memory 2026-11-16 (last edited there 2026-10-02). Repo status docs win over any status line here.

Writeup: [crops.md](../crops.md) section 2.3 (size per hoe, even sizes, tooltip, mixins; tests CR-26 to CR-30). Quark
only does odd centered squares. Change sizes by editing the `hoe_harvest/NxN` item tags, not Java; untagged hoes use
Quark's configured radius. Both area mixins inject at the `getRange` call and replay Quark's loop.

Related: [crops-harvest-writeup](crops-harvest-writeup.md), [creative-common-coremod](creative-common-coremod.md).
