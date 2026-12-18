<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Paths (the Via Romana addon)

**Type:** writeup of the mod (layout: [layout.md](todo/layout.md)). Written 2026-12-17 at the finish of plan 5 parts 1 to 11
([plan_scratchpad_1214.md](plan_scratchpad_1214.md)). Row `mod-integration #212`; row status stays in `todo.csv`. Design:
[design_via_romana_addon.md](design_via_romana_addon.md) (comparison of Via Romana 1.1.3 with 2.2.3), build brief
[briefs/misc_2026-12-17.md](briefs/misc_2026-12-17.md) section 13. Not built here: the map view
([design_via_romana_map.md](design_via_romana_map.md), `mod-integration #246`), desire paths
([design_desire_paths.md](design_desire_paths.md), `mod-integration #213`) and snow on paths (`#214`).

## 0. At a glance

| | |
|---|---|
| Gradle project | `:creativePaths`, `development/creativePaths` |
| Mod id, package | `creativepaths`, `com.SaintAlfonzo.creativepaths` (own code, GPL-3.0-only, no mixins) |
| Needs | Via Romana 1.1.3 (the installed jar), Creative Common (item key `charting_map`) |
| Donor file | Via Romana 2.2.3 for 1.20.1, Responsive Source License: art read from the player's own copy, downloaded by the game from Modrinth, never in the payload (D116) |
| Network | channel `creativepaths:main` |
| Config | `config/creativepaths-common.toml` (section 3) |
| Item | Charting Map (`creativepaths:charting_map`, recipe map, ink sac, feather, string as Via Romana 2) |
| Command | `/cpaths` (permission 2) |
| Headless test | `tools/test_paths.sh` (61 checks) |

## 1. What a player gets

- **Charting.** Right click with the Charting Map starts a walk, a second right click finishes it, sneak and right click cancels
  it (no screen: D150). While walking, the server puts a node every `nodeSpacing` blocks from the player's own position while enough
  of the ground is path (tag `creativepaths:path_blocks`, seeded from Via Romana's tag without air, which 1.1.3's own tag
  contains). A walk that starts or ends within `nodeReach` of a node joins its network.
- **Signs.** A right click on a sign with the map adds it to the nearest node within 8 blocks; on a linked sign the right click
  opens the editor (name up to 32 plain characters, an icon from a list). Only the linker and operators may edit.
- **Discovery.** A sign is discovered when the player charted to it, added it or clicked it (D151); passing within 10 blocks
  waits for the map view ruling (R107).
- **Travel.** A left click on a linked sign opens a list of the discovered signs of the same network with distances, drawn in
  the donor's parchment art (D115). Picking one checks the server's rules (section 2) and travels with 1.1.3's fade and fatigue
  (its fatigue effect and length, its vehicle and dimension lists).
- **Old links.** 1.1.3's `linkedSign` data is read once on click and chunk load, checked (six numbers, world height, range) and
  kept as a dashed edge; the original data stays in the sign. Charting the path again replaces the dashed edge (R77).
- **Taking over.** 1.1.3 acts on `LeftClickBlock` and cancels; the addon listens first at the highest priority, and 1.1.3's own
  left-click listener is off the event bus while the addon is on, so its two-sign linking no longer starts (D152). A linked
  sign is broken sneaking; the node keeps the path and loses the sign.
- **Without the donor file** (R78): the addon registers its item and changes nothing, Via Romana 1.1.3 works as before, and the
  player gets one chat line naming the file, the folder and the official address.

## 2. What the server checks

| Message | Checks |
|---|---|
| open list | the sign is linked and within `signReach` |
| travel | discovered by this player, same network and dimension, player still at the start, fatigue over, vehicle and dimension allowed (1.1.3 lists), access, target sign still stands, safe place to stand |
| edit sign | linker or operator; name at most 32 characters, plain text; icon from the list. A sign read from an old link has no linker: only operators, the first to save becomes linker (D153) |
| chart start, finish, cancel | map in hand; distance to the last node; nodes come from the server's own player position, never from the message |

1.1.3's dimension list in `via_romana_config.toml` says `minecraft:nether`, not `minecraft:the_nether`, so the Nether is not allowed
(D154); R107 later ruled no paths in other dimensions and none below y 48.

## 3. Config and commands

`creativepaths-common.toml`: `[charting]` `nodeSpacing` 6 (4 to 8), `pathQuality` 0.6, `checkRadius` 1 (1 = 3 x 3, 2 = 5 x 5), `maxGap` 24,
`minLength` 16, `maxLength` 4096, `nodeReach` 4; `[signs]` `signReach` 6 (3 to 12).

`/cpaths`: `network X Y Z`, `sign X Y Z`, `link X Y Z X Y Z`, `chart NAME start|finish|cancel`, `discover NAME X Y Z`,
`travel NAME X Y Z X Y Z`, `open NAME ...`; output is `[cpaths] key=value`, which the rows read. `track NAME [on|off]` belongs to
`mod-integration #213`.

## 4. Files

| Part | Where |
|---|---|
| Pure graph, old-link reader, travel check, chart session, sign rules (no Minecraft classes) | `graph/` |
| Saved data per dimension, charting, signs, travel, bridge to 1.1.3 | `world/` |
| Donor fetch (`DonorJars`, `UpstreamJars`) | `donor/` |
| Charting Map | `item/ChartingMapItem` |
| Screens (list, sign editor), donor art | `client/` |
| Packets | `net/PathsNet` |
| Path tag | `kubejs/data/creativepaths/kubejs/tags/path_tags.js` |

Notes for changing it: [agent_notes/creative-paths-addon.md](agent_notes/creative-paths-addon.md).

## 5. Limits

- No map view yet: the list is the fallback of R107 (D115) and travel through the list is instant. The fixed-zoom window drawn with
  Xaero's map is row `#246`.
- No desire paths, no snow change, no path speed (R107: Via Romana never changes road speed here).
- Without the 2.2.3 file nothing changes, by design.

## 6. Tests

- [x] **CPT-01 Old link:** a sign pair linked the 1.1.3 way, one with broken data -> one network with two signs and one dashed old edge; the third sign unlinked; no error. *2026-12-17 scratch server PASSED (r1221i, SQ-CPT-01).*
- [x] **CPT-02 Charting:** walk a dirt path with the map, then open grass -> a network of 8 to 16 nodes and two signs on the path; the grass walk is refused for low quality. *2026-12-17 scratch server PASSED (r1221i, SQ-CPT-02).*
- [x] **CPT-03 Travel:** from a sign before discovery -> refused; after discovery -> arrived at the second sign; again at once -> refused for fatigue; from 30 blocks away -> too far. *2026-12-17 scratch server PASSED (r1221i, SQ-CPT-03).*
- [ ] **CPT-04 Tracking switch:** desire paths count only with boots on and tracking on (SQ-CPT-04, row `mod-integration #213`, not built).
- [ ] **CPT-05 Destination list:** two signs joined and discovered, left click the first -> a list "From Westgate" with "Eastgate 16 m", the Charting Map has its icon, 1.1.3's own travel does not start. Owner look CQ-CPT-01 ([user_checks.md](testing/user_checks.md)); agent's reading matches (r1221jc).
- [ ] **CPT-06 No donor:** own launch without the 2.2.3 file and without downloads, join -> one chat line names the file, the folder and the official address; a left click on a sign opens no Creative Paths screen; the game runs. Owner look CQ-CPT-02 (r1221jnd).

Not covered: a real 1.1.3 link from an old save, two players charting at once, charting across chunk borders far from spawn.

## 7. History

- 2026-12-17: sessions 1 and 2 built and installed (`creativePaths-0.1.0`, Creative Common with the `charting_map` key); SQ-CPT-01 to -03
  passed; owner looks CQ-CPT-01, -02 waiting. Rulings R107 (map view, no caves, no other dimensions) and the map view row `#246`
  written the same day.
- 2026-12-16: design approved with R76 to R79 ([design_via_romana_addon.md](design_via_romana_addon.md)).
