<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Travel map, path speed and drawn terrain of Creative Paths (2026-12-17)

**Ruling 2026-12-17 (R107, owner): this design's drawn terrain (section 5) and the 1.40/1.25 speed (section 4) are dropped.** Terrain comes only from Xaero's: a fixed-zoom map window draggable to the edges of the discovered Xaero's map, paths on top in two colors (discovered, undiscovered), undiscovered paths cut off at unknown terrain; the same drawing can be toggled on Xaero's World Map. Via Romana never changes road speed. No paths in caves (no path point below y=48) or other dimensions. A sign is discovered when charted, added, clicked or passed within 10 blocks; travel through the GUI is instant. Row `mod-integration #246`; ruling text in [plan_scratchpad_1214.md](plan_scratchpad_1214.md) R107. Sections below are history.

**Type:** design doc ([layout.md](todo/layout.md) type d). Rows: `mod-integration #229` (sections 1 to 6), `#230`
(section 7, finding). Parent: [design_via_romana_addon.md](design_via_romana_addon.md). Ruling R100: define, then stop.
**No code from this document before the owner's review.** Questions: D117 to D121 in
[plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md). Read from the decompiled Via Romana 2.2.3 and the
pack's jars; nothing was run. Upstream numbers describe behavior; our code is written new.

## 1. Goal

A player at a linked sign opens a map of the road network, picks a sign and travels there. The map shows the ground around
the roads. Walking on a charted road is faster.

## 2. Constraints

- The graph, signs, discovery and travel rules are built first (`#212`). This document only adds three parts on top and
  changes none of the saved data.
- Screen art comes from the player's Via Romana 2.2.3 jar (R78) and is read while the game runs. No copy in our jar.
- Undiscovered signs cannot be traveled to and no road is drawn to them (R76).
- The server decides everything: the client never learns where an undiscovered sign is.
- No chunk is generated or loaded only to draw it.
- The pack's walking speeds by block (Creative Atmosphere, 1.05 on raw rock to 1.50 on asphalt) must not stack with path speed.

## 3. Travel map

| Part | Definition |
|---|---|
| Opens | Left-click a linked sign (as 1.1.3), or use the Charting Map within 4 blocks of a road node. From the map item it starts at the nearest node |
| Replaces | The destination list of `#212` (D115). The list stays as the same screen's side panel, so names that overlap on the map can still be picked |
| Discovered | Per player: the sign was charted, clicked, or passed within 10 blocks |
| Roads drawn | Every stretch that lies on a route between two signs the player discovered, plus stretches the player walked. A stretch that leads only to an undiscovered sign is not sent at all |
| Old links | 1.1.3 links as a straight dashed line until charted again (R77) |
| Underground | Stretches with low clearance in a darker line |
| Markers | The eight sign icons of 2.2.3, the player's position, the start sign. Name on hover; names always shown while fewer than 12 markers are in view |
| Controls | Drag to move, wheel to zoom (1/4 to 4 pixels per block), click a marker to select, second click or Travel button to go. Escape closes |
| First view | The whole discovered network plus a 10 % margin, at least 16 blocks |
| After travel | Fade 20 ticks out, 10 hold, 20 in; fatigue as 1.1.3 in the pack (300 ticks) |

**Messages.**

| Message | Direction | Content | The server checks |
|---|---|---|---|
| open | client to server | hand or sign position | sign within reach and still a sign; or map in hand and a node within 4 blocks; one request per second |
| network | server to client | nodes as offsets, stretches, discovered signs with name and icon, start | built per player, at most 4,096 nodes nearest the start |
| tiles | client to server, then back | up to 64 chunk positions | each lies within the player's drawn roads plus 10 chunks; 4 requests per second; only stored tiles are sent |
| travel | client to server | sign id | discovered, same network and dimension, player still at the start, no fatigue, vehicle and dimension allowed, access rights, the sign block still stands, two free blocks beside it |

## 4. Path speed

| Part | Definition |
|---|---|
| Where | On a path block and within 4 blocks of a node of a charted road. Old dashed links give nothing |
| Rule | Final speed = the higher of the block's own factor and the path factor. Modifier = max(1, path factor / block factor) |
| Block factor | Creative Atmosphere's `surface/RunSpeed.at(...)`. Without that mod: 1 |
| Path factor | 1.40 (the value of 2.2.3; the same as concrete here), config 1.0 to 2.0 (D118) |
| Who | Players on foot, sprinting included. Not riding, flying, swimming or gliding |
| How | One named transient modifier on movement speed, checked every 5 ticks on the server and changed only when the value changes. Node lookup by chunk |
| Leaving | Removed at the next check; a block of grace (one check) avoids flicker on gaps |
| Shown | A line on the walking speed readout of Creative Atmosphere: "Charted road" |

Example: dirt path 1.15 becomes 1.40; concrete 1.40 stays; asphalt 1.50 stays.

## 5. Drawn terrain

| Option | How it works | For | Against |
|---|---|---|---|
| A. Server draws tiles (recommended) | One byte per block in the vanilla map colors, 256 bytes per chunk, made when a chunk near a road is loaded anyway, kept on disk | Same for all players, hides what nobody visited, small | Disk and a little server time |
| B. Read Xaero's saved map on the client | Draw its region files | No server work | Private format of an All Rights Reserved mod; empty for new players; breaks with updates |
| C. No terrain | Plain parchment from the donor jar | Nothing to keep | Not what R76 asks for |

Definition of A:

- Tiles only within 10 chunks of a node the player may see. Everything else is the parchment background.
- Made on chunk unload and on chunk save when a block in the top layer changed, at most 4 per tick; never loads a chunk.
- Top block by the motion-blocking heightmap without leaves' shadow rules of our own: vanilla map shading (north neighbor
  higher or lower). Water by depth as vanilla maps.
- In the Nether and in caves a heightmap shows only the roof: no tiles there, roads on parchment (D120).
- Storage: one file per 32 x 32 chunks beside the graph, about 256 KB when full. A network of 1,000 chunks is 0.25 MB.
- Client: one texture per 512 x 512 blocks, dropped when the screen closes.

## 6. Build steps handed over (after the review)

1. Travel map without terrain: screen, messages, markers; the list becomes its side panel.
2. Path speed: modifier, config, the readout line.
3. Terrain: tile maker and store, tile messages, drawing.

| Test idea | Kind |
|---|---|
| Two discovered signs and one undiscovered: the message holds two signs and no stretch to the third | server |
| Forged travel: undiscovered, other network, other dimension, too far, with fatigue: all refused | server |
| Speed on dirt path, concrete and asphalt, on and off the road | server, bot walk |
| No chunk is loaded by opening the map far from the roads' end | server |
| The map at three zoom steps, names, dashed old link | client look |

## 7. Finding: the road on Xaero's World Map (`#230`)

**Yes, it can be done, and without a mixin.** Read in Xaero's World Map 1.40.11 and Minimap 25.3.10. Both are All Rights
Reserved: we only call their classes when they are installed and copy nothing.

| Way | How | Works | Risk |
|---|---|---|---|
| A. Own layer on Xaero's full-screen map (recommended) | `xaero.map.WorldMap.mapElementRenderHandler` is public and has `add(ElementRenderer)`. The full-screen map calls it every frame with camera, scale and mouse position. Our renderer draws lines and sign markers; its reader handles hover and right-click | lines, markers, names, "Travel" in the right-click menu | an internal class, not a promised interface: an update can break it |
| B. The same on the minimap | `MinimapElementOverMapRendererHandler`, same idea | lines and markers | as A, and it costs time every frame |
| C. Via Romana's frame and buttons around Xaero's map | draw frame and controls over the open map from a screen event | looks like one screen | none of Xaero's terrain can be placed inside our own screen; only the other way round |
| D. Chunk highlights | `HighlighterRegistry.register` | whole chunks in a color | too coarse for a road |

What A needs: register once, when the full-screen map is first opened; a version check that turns the layer off for an
unknown Xaero version and logs one line; the same per-player network message as section 3, so undiscovered signs stay hidden;
travel through the same checked message. It does not replace the travel map (a player may play without Xaero's mods), but it
could stand in for drawn terrain: D121 asks whether A comes first and section 5 is dropped.

## 8. Decision log

| # | Decision | By | Date |
|---|---|---|---|
| R76 | Undiscovered signs cannot be traveled to, no road drawn to them | owner | 2026-12-16 |
| R100 | Define here, then stop for the review | owner | 2026-12-16 |
| R107 | Xaero's-only terrain, no speed change, discovery within 10 blocks, no caves or other dimensions (see top) | owner | 2026-12-17 |
