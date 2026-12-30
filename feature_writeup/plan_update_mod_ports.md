<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Mod ports update plan (2026-12-28)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of the small mod port update: the tier 2 ports of
[feature_porting.md](feature_porting.md) section 2 that are left, with the owner's tweaks. Row status and text stay in
`todo.csv`: link row ids.

Rows: `ports/featureporting #3`; related: `gameplay/blockrunner #12` (boat speed on ice). Open decisions:
[plan_update_mod_ports_decisions.md](plan_update_mod_ports_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| MP1 | "tipped and modded arrows should only drop plain arrows" | Don't Void Arrows port: tipped and modded arrows are counted and drop as plain arrows (replaces the "drop as themselves" idea in feature_porting.md 2.1) | 2026-12-28 | chat |
| MP2 | "add the breedable killer rabbit and death kneel fixes" | Fix the inverted golden carrot message and the suspected Death Knell raw key bug (confirm it first, FP-01) | 2026-12-28 | chat |
| MP3 | "add the wont grow: frozen ground tooltip to crops spotted" | A "Won't grow: frozen ground" WTHIT line on a looked-at crop | 2026-12-28 | chat |
| MP4 | "keep loading protection as is" | Ported unchanged into Creative Common, name icon included (answers feature_porting.md D3); the jar is removed (MD2) | 2026-12-28 | chat |
| MP5 | "implement friendly griefing even though the server disables griefing" | Port it. It acts only while `mobGriefing` is false, so on this server it lets villagers keep farming; FP-04 no longer gates it | 2026-12-28 | chat |
| MP6 | "add the ice boat nerf to keep all ice boats at water movement speed on all ices" | Boats on every ice (blue, packed, plain, frosted, tagged modded) move at water speed; this replaces the tiers of `gameplay/blockrunner #12`; players and items unchanged (MD3, AskUserQuestion) | 2026-12-28 | chat |
| MP7 | MD1: own update | The batch ships as the keyed update `mod_ports`, not in 1.4.0 | 2026-12-28 | AskUserQuestion |
| MP8 | "ice, snow, permafrost, froststone under farmland up to 3 blocks add frozen ground" | Any of these 1 to 3 blocks below the farmland stops growth and shows the MP3 line. Froststone is the pack's name for `quark:permafrost`; permafrost is `immersive_weathering:permafrost` | 2026-12-28 | AskUserQuestion |
| MP9 | CD1: "Decide during porting" | Whether Chef's Delight, Applied Cooking, KubeJS Delight and Engineer's Delight fold into Creative Delight is decided in this update, with each license checked then (reopens the 2026-12-24 keep-standalone ruling, `creativedelight/members #34`) | 2026-12-30 | AskUserQuestion |

## Scope

| Mod | Change from the original |
|---|---|
| Don't Void Arrows | MP1 |
| Breedable Killer Rabbit | MP2 |
| Death Knell | MP2 |
| Ice Prevents Crop Growth | MP3, MP8 |
| Friendly Griefing | none (MP5) |
| Loading Protection | none (MP4) |
| Ice Boat Nerf (not installed) | MP6; boat friction lives in Creative Atmosphere (`surface/BoatFriction`) |
| Cherished Items, Golems Are Friends, Fish On The Line, Elytra Bombing, Waystones Teleport Pets, SwingThroughGrass, Fuel Goes Here | none |

## Agent defaults (unconfirmed)

- Spectral arrows keep the original mod's handling, its `dropSpectralArrows` gamerule included (MP1 names only tipped
  and modded arrows).
- "Snow" in MP8 means snow blocks and powder snow (layers too); froststone's stairs, slabs and brick variants do not
  count.

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `ports/featureporting #3` | agent | no | not run | none |

## Running changes

- 2026-12-28: plan made from the port breakdown in chat; nothing built.
