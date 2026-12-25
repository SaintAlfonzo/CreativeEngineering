# ie-potion-machines

> IE Refinery lingerification, IE JEI fluid NBT tooltips, Bottler NBT fluids, machine-tipped arrows

Reference: [potions.md](../potions.md) (machines 2.4, JEI 2.5, mixins 3), tipped arrows and buckets
[potion_buckets.md](../potion_buckets.md).

Read before touching code: [potions.md](../potions.md) 3.1 (kubejs-ie interception, JEI redirect crash traps, no
refmap).

Not potion-specific: IE Engineer's Workbench ingredients honor `forge:partial_nbt` / `forge:nbt`; `NCH.ieBlueprint` maps
them through `_nbtItemJson`, while `_itemJson` drops NBT.
