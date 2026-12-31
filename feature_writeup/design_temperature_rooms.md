<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Indoor temperature rooms design (2026-12-15)

**Type:** design doc ([layout.md](todo/layout.md) type d). Guides exploration and decisions before code is written;
archived once built. Approved for building (owner, 2026-12-16). Row: `temperature #136` (status lives there). Related: `temperature #158` (heated floors), `#162`
(test world), plan [plan_creative_atmosphere.md](plan_creative_atmosphere.md) 2.11.

## 1. Goal

Building a house matters for temperature: an enclosed room is more comfortable than the open air, heaters and coolers
warm or cool the room they are in, and heat moves between rooms and the outside. A dev tool shows what the game treats
as a room.

## 2. What exists today (read in the Creative Elements source, 2026-12-15; not run)

| Part | Behavior | Code |
|---|---|---|
| Climate, season, depth | Same indoors and out | `WorldTemperature.explain` |
| Weather and time of day | Only with sky access at the position, so any roof (leaves and glass included) removes both | `WorldTemperature`, `TempCurves.weather` |
| Heat and cold sources | 5 block reach (`reach`), nearest 48; each full block between keeps half (`wall`); no idea of enclosure | `BlockHeat.scan`, `HeatRules.applySources` |
| Hearth, Boiler, Icebox | Cold Sweat's own air-path fill (needs a smokestack for anything beyond it) gives a flat 2.5 level effect | `Clothing`, `coldsweat/SmokestackRecheck` |
| Body drift | Faster with sky access (1.25x) | `TempCurves.driftFactor` |
| Readout | `/elementstemp` prints each factor at the player | `TempCommand` |

There is no room: an open shed and a sealed house read the same.

## 3. Options for finding rooms

| Option | How it works | For | Against |
|---|---|---|---|
| A: fill on demand | Flood fill the air from the player, up to a size cap; cached per room until a block in or on it changes | Real rooms; heaters and exchange can use the volume; no saved data | A cap decides what "too big" is; invalidation needs care |
| B: saved room graph | Rooms kept per chunk, updated on block changes, neighbors linked | Exchange between rooms is exact and works unloaded-to-loaded | Most code, new saved data, structures need a first pass |
| C: rays only | Rays up and sideways estimate roof and walls | Very cheap, small | No volume, no per-room heaters, fooled by open corners |

Agent recommendation: A. It reaches every goal in the row without saved data; B's extra accuracy is not visible to a
player standing in one room.

## 4. Rules (D1 to D4 ruled; the rest proposed, all config values)

- Rooms are found by filling the air from the player, cached until a block changes (D1). Size limit: configurable,
  12000 blocks of air by default (D8, before that 2000, D2).
- What seals (D5): any solid face, partial blocks included, doors and trapdoors whether open or closed (so toggling one
  needs no recalculation), glass blocks and panes. Leaves do not seal (D7). Over the limit, or reaching open sky,
  means not a room.
- Roof (no sky access, not a room): weather and time of day are blocked, 0.5 level offset toward comfortable (D3).
- Room: weather, time of day, the depth effect and the daily random fluctuation are blocked, 1.25 level offset toward
  comfortable (D3).
- Heat moving between a room and outside is flat: every sealed wall alike; wall materials may come later (D4).
- Heaters and coolers inside a room spread over its volume instead of by distance; the Hearth, Boiler and
  Icebox count as strong sources in the room.
- Inside a room, the Hearth, Boiler and Icebox heat or cool the room in place of their flat effect; outside a room they
  keep it (D6).
- Filled in by the agent (D7), all config values: a source adds its level value times `min(1, full / air blocks)` to the
  whole room (full: 2000, Hearth 12000, Boiler and Icebox 2000; D8), summed and capped at that source's own level; the room then moves toward outside by 10% of the difference
  (the flat exchange).
- Rooms count for players, mobs and kegs, in the Overworld only as built; D9 adds the Nether and the End. A room inside a cave uses the surface value of its
  column, without depth, as its outside.
- Dev tool: `/elementstemp room` prints size, pull, sources and value, and outlines the room with particles.

## 5. Decisions to make

None open. D1 to D8 are in the log.

## 6. Decision log

| # | Decision | By | Date |
|---|---|---|---|
| D1 | Fill on demand | owner | 2026-12-15 |
| D2 | "configurable, use 2k for default for now. add a note to the temp preset world for room size and heat machine demos" | owner | 2026-12-15 |
| D3 | "roofs block weather and time of day, 0.5 level comfort offset. room blocks weather, time, fluctuation, 1.25 comfort offset"; on fluctuation: "block depth and the random-temp-fluctuation-per-day effects indoors" (*reading:* a room blocks the depth effect and the daily random fluctuation) | owner | 2026-12-15 |
| D4 | Flat exchange first | owner | 2026-12-15 |
| D5 | "solid faces (even if partial blocks), open/closed doors/trapdoors (no need to recalucate), glass blocks, panes" | owner | 2026-12-15 |
| D6 | Room heating replaces the Hearth, Boiler and Icebox flat effect | owner | 2026-12-15 |
| D7 | Design approved: the agent fills the gaps; rooms count for players, mobs and kegs, Overworld only; leaves do not seal. The formula numbers are the agent's, to be tuned in game | owner | 2026-12-16 |
| D8 | Room sizes as Cold Sweat's, big rooms allowed (CA-30). Agent defaults (2026-12-17): largest room 12000 (the Hearth's volume), campfires and furnaces whole up to 2000 (CA-Q8, CA-Q9) | owner | 2026-12-16 |
| D9 | "temp rooms should work for sealed rooms with air in the end, temp rooms should also work in the nether" (replaces the "Overworld only" part of D7; not built, `temperature #188`, `#189`) | owner | 2026-12-30 |

## 7. Build steps handed over

All under `temperature #136`; split into rows when building starts.

1. Room finding, cache, invalidation, headless tests, the dev command.
2. Roof and room pulls.
3. Sources by room, then exchange.
4. Test world plots, with room size and heating machine demos (`temperature #162`).
5. Sizes of D8, built 2026-12-17: `[temperature.rooms]` `maxAir` 12000 [2000], `fullAir` 2000 [200], `hearthAir` 12000, `boilerAir` 2000,
   `iceboxAir` 2000 (`strong` removed); a space that is only too big is read again after 60 s; one tick reads at most 12000 blocks
   for mobs and kegs, players never wait (agent default, 2026-12-17). SQ-ATM-51, -60, -61 PASS 2026-12-17 (r1218a: a 11160 block room is a room, 14400 is not, 8 to 9 ms per tick in all three).
