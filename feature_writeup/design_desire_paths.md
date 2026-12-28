<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Desire paths design (2026-12-16)

**Type:** design doc ([layout.md](todo/layout.md) type d). Waits for the owner's approval; no code before it. Rows:
`mod-integration #213` (desire paths), `#214` (snow on paths). Plan: [plan_scratchpad_1214.md](plan_scratchpad_1214.md),
rulings R4, R59, R60 and its section "Owner notes", "via romana". Built after
[design_via_romana_addon.md](design_via_romana_addon.md), whose path network it needs.

## 1. Goal

Where players keep leaving a path for the same place, a worn trail appears, then a footpath, then a real path that joins
the network. Trails nobody walks stop changing. Busy, well-built paths stay clearer of snow.

## 2. Constraints

- Via Romana 1.1.3 keeps no route, traffic or size (comparison in the addon design), so all data here is ours.
- Only players count, and only with boots on and tracking turned on (R59).
- Ground checks use a block tag through `global.tags`. Containers, crops, farmland and block entities are never changed.
- Claims and protection mods must be able to refuse each block change.
- Cost: one check per player per second, only near a known path, with fixed limits on saved data per chunk.
- No new texture without an owner pick.

## 3. How it works

| Stage | What is recorded | What changes in the world |
|---|---|---|
| 1. Leaving | Leave point when a tracked player steps from a path onto fresh ground (grass, dirt, up to 3 layers of snow). Dropped if they step back on the same path within 8 blocks | Nothing |
| 2. Desire point | 5 leave or rejoin points within 4 blocks of each other make one point at their average | Nothing |
| 3. Pair | Points often used together become start and destination, in both directions | Nothing |
| 4. Comparing walks | Footsteps per chunk (R60): each walk between a pair is cut to 32 evenly spaced positions. Two walks match when the average gap is at most 3 blocks and the largest at most 8 | Nothing |
| 5. Trampling | After 5 matching walks | Blocks stepped on near both ends turn to worn ground |
| 6. Trail | Both ends half worn | Single worn blocks along the average route, then a shaky 1-wide path, only where players step |
| 7. Widening | More walks | 2 wide, then village path width, then one wider for very busy paths |
| 8. Joining | Trail complete | Nodes are added to the path network |

- **Amending:** if walks agree on a new route while the old one is under half worn, the plan moves. If the old one is
  further along, the new route becomes a branch. A change too near another path or its own ends is ignored; that case
  belongs to branches or to moving the desire point.
- **Branches:** a resting trail takes new leave points the same way a path does. Leaving and returning to the same trail
  counts for nothing.
- **Resting:** with no walks off the path, nothing changes. Trails do not grow back.
- **Wandering:** walks whose ends are not a known pair never count. This covers strolling around a field.
- **Delete tool:** on a trail it removes the record, or locks the current width. Changed blocks stay.
- A trail never forms over a finished desire path.
- All numbers are first guesses in the config, to tune in play.

**Turning it on (R59):** a craftable tome and a keybind switch tracking for that player; a hotbar message shows the state.

**Order (R60):** points and trampling, then widening, then branching and amending.

**Snow on paths (`#214`):** Snow Real Magic replaces vanilla snowfall and adds layers one block at a time, so one hook
there can skip a block by chance. Its "cannot accumulate" tag is all or nothing and does not fit. The chance to skip
comes from the nearest network node: width, share of built blocks, and walks in the last days. Dirt paths do hold snow
layers in this pack. Blizzard snow falls as an entity and keeps landing. Snow already lying does not melt faster.

## 4. Build steps

1. `mod-integration #213`: tracking switch, leave points, desire points, pairs, walk comparison (headless tests on
   recorded walks).
2. `mod-integration #213`: trampling and trail, then widening, then branching, amending and the delete tool.
3. `mod-integration #214`: the snow hook, after step 1's walk counts exist.

## 5. Decision log

| # | Decision | By | Date |
|---|---|---|---|
| R59 | Boots plus a craftable tome that toggles it, also a keybind | owner | 2026-12-15 |
| R60 | Per-chunk footsteps plus leave and rejoin points; points and trampling, then widening, then branching | owner | 2026-12-15 |

## 6. Owner questions

Full options: [plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md).

| # | Question | Recommended |
|---|---|---|
| D76 | Which ground may change? | Natural ground only, never blocks a player placed |
| D77 | Longest distance and time off the path? | 8 chunks, 5 minutes |
| D78 | Art for the tome and the delete tool? | Existing item textures you name |
| D79 | How much may a path hold back snow? | Up to 80 % fewer layers on the best paths |
