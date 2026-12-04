<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Snow: open decisions

**Type:** decisions doc for [plan_snow.md](plan_snow.md). Only questions still waiting on the owner.

Answer by id in chat ("SN-H1 rec, SN-H4 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. The file is deleted when it is empty. Every recommendation is an agent
proposal.

A pile is a column of snow layers, 8 to a block. Depth is how far you sink, in layers, counted up to 16
(plan section 2.1).

## Answer first: they shape the depth code (`blockrunner #26`)

- **SN-H1** (`blockrunner #26`): what counts toward a pile. Rec: only the unbroken column of `minecraft:snow` cells,
  Snow! Real Magic snow-holding cells (plants, fences, slabs, stairs) included; a snow block or any solid block is the
  base; powder snow is counted on its own. Alt: snow-holding cells end the pile; powder snow and layers add up.
  Answer:
- **SN-H2** (`blockrunner #26`, `#29`): a player 2 or 3 blocks deep has the head under the surface. Rec: a snow view
  overlay, no suffocation damage. Alt: suffocation like a solid block; no overlay and no damage. Answer:
- **SN-H3** (`blockrunner #26`): getting out without warm boots. Rec: no climbing; jumps stay the weak snow hop, so the
  way out is a shallower side or digging. Alt: slow climb against the side of the pile; normal jump height. Answer:
- **SN-H4** (`blockrunner #26`): fall damage into a pile (full damage today, your ruling of 2026-11-24). Rec: the sunk
  distance cushions, from 1 block of sink no damage, like powder snow. Alt: full damage; damage reduced by depth.
  Answer:
- **SN-H5** (`blockrunner #28`, `#29`): a warm-boot wearer who crouches down. Rec: stops at the same floor as a bare
  player (stand height), and slowdown and frost use the current distance below the surface. Alt: can go to the pile's
  base; slowdown and frost use the whole pile's depth. Answer:
- **SN-H6** (`blockrunner #28`): half-block steps and the quick crouch. Rec: steps on world half blocks; releasing
  crouch catches you at the next step down. Alt: steps counted from the pile base; a tap under 5 ticks drops one step.
  Answer:

## Mobs and world effects

- **SN-H7** (`blockrunner #29`, `#30`): farm animals, villagers and pets freezing in storm piles and drifts. Rec:
  villagers, tamed and name-tagged mobs take the slowdown but no freeze damage. Alt: everything not cold-adapted
  freezes. Answer:
- **SN-H8** (`blockrunner #29`): mob armor. Rec: mobs use the same tiers per slot; leather horse armor counts as full
  protection. Alt: any one warm piece protects a mob; only freeze immune types are safe. Answer:
- **SN-H9** (`blockrunner #29`): riders. Rec: slowdown follows the mount; the rider freezes only if their own feet are
  under the surface. Alt: the rider shares the mount's depth. Answer:
- **SN-H10** (`mod-integration #63`): storms piling to 32 will bury villages, paths and bases. Rec: no piling above 8
  layers on paths, farmland or inside structure bounds. Alt: pile everywhere; a config cap per biome group. Answer:
- **SN-H11** (`mod-integration #63`): storm snow after winter. Rec: Serene Seasons melts deep piles down layer by layer
  until gone outside cold biomes. Alt: deep piles stay until a player or heat removes them. Answer:
- **SN-H12** (`blockrunner #26`): mob spawning inside deep piles. Rec: spawns on the surface only for cold-adapted
  mobs, none inside a pile. Alt: keep your ruling of 2026-11-24, mobs spawn on snow up to 8 layers.
  Answer:
- **SN-H13** (`blockrunner #26`): dropped items, arrows and other non-living entities. Rec: unchanged, they rest on
  top. Alt: items sink to the same depth. Answer:

## Items, recipes and display

- **SN-H14** (`mod-integration #64`): 8 layers mined with silk touch drop a snow block (now worth 9 snowballs). Rec:
  drop 8 snow layers instead. Alt: keep the snow block (SN-1 left drops unchanged). Answer:
- **SN-H15** (`blockrunner #26`): WTHIT on a pile. Rec: "Walk: 0.81x (8 layers; frost without boots)". Alt: speed only,
  as today. Answer:
- **SN-H16** (`blockrunner #30`): telling players which items are warm. Rec: a tooltip line on every freeze immune
  item. Alt: JEI information page only; nothing. Answer:
- **SN-H17** (`blockrunner #29`, `largecontent/mod-additions #77`): Cold Sweat has its own cold, insulation, goat fur
  gear and an Ice Resistance effect ([cold_sweat.md](cold_sweat.md)). Rec: decide on Cold Sweat before building
  `#29`. Alt: build `#29` now and rework if the mod is added. Answer:

## Snow layers on other blocks

- **SNOW-D3** (`mod-integration #61`): snow layers on ice. Rec: everywhere, natural snowfall included. Alt:
  player-placed only. Answer:
- **SNOW-D2** (`mod-integration #60`): which blocks skip the drip sides under a snow layer. Rec: a Compat tag
  `no_snow_drip` holding `#minecraft:snow`. Alt: hard-code the snow tag; snow block only. Answer:

## Snow drifts (pinned, answer when unpinned)

Rows `biomes #18` to `#20`, plan section 4.

- **WD-H1**: snowing land biomes not in any group: `minecraft:ice_spikes`, `terralith:wintry_forest`,
  `wintry_lowlands`, `emerald_peaks`, `scarlet_mountains`, `alpha_islands_winter`, `cold_shrubland`,
  `rocky_shrubland`, `ice_marsh`, `gravel_desert`. Rec: wintry forest with the forests, wintry lowlands with open snow,
  the two mountain biomes with mountains, the rest none. Alt: leave all out. Answer:
- **WD-H2**: drifts overlapping structures and villages. Rec: never inside structure bounds. Alt: allow, to bury ruins.
  Answer:
- **WD-H3**: trees and plants in a patch cell. Rec: logs and leaves stay, small plants become snow-holding cells. Alt:
  patches avoid any plant. Answer:
- **WD-H4**: deep traps near the world spawn and under passive mob generation. Rec: no deep traps within 128 blocks of
  spawn; no passive mobs generated inside one. Alt: no limit. Answer:
- **WD-H5**: anything to find at the bottom of a deep trap. Rec: nothing in the first build, note it for the loot
  review. Alt: rare cold equipment chest or frozen corpse. Answer:
- **WD-H6**: the cryosol to permafrost cutoff. Rec: cryosol up to 16 layers, permafrost over 16 (agent default). Alt:
  you give the depth. Answer:
