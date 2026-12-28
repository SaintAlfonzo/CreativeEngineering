# armor-bar-compat

> DetailArmorBar recolor()/texture() via public API; extra armor rows past 20 points

Reference: [fixes_compat.md](../fixes_compat.md) 2.7 (icons, sheet coordinates, custom-sheet outline tile, overflow
renderer). Code: `compat/DetailArmorBarCompat`, `compat/ArmorOverflowRenderer`.

Read before touching code: check `ModList` before loading `DetailArmorBarCompat` (its static fields are `detailab`
types). Detail Armor Bar ships a public API, `com.redlimerl.detailab.api.DetailArmorBarAPI`.
