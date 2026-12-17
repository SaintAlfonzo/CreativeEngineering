<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Via Romana addon design (2026-12-16)

**Type:** design doc ([layout.md](todo/layout.md) type d). Waits for the owner's approval; no code before it. Rows:
`mod-integration #211` (the comparison, section 1), `#212` (the addon). Plan:
[plan_scratchpad_1214.md](plan_scratchpad_1214.md), ruling R4. Follow-up: [design_desire_paths.md](design_desire_paths.md).
Travel map, path speed, drawn terrain and the Xaero finding (`mod-integration #229`, `#230`):
[design_via_romana_map.md](design_via_romana_map.md), waiting for the owner's review. Build brief:
[briefs/misc_2026-12-17.md](briefs/misc_2026-12-17.md), where the checks of 2026-12-17 correct sections 1 and 3 below.

## 1. Comparison: 1.1.3 (installed) with 2.2.3 (for 1.20.1)

Read from both decompiled jars; nothing was run. 2.2.3 is the 2.x jar in hand, so "2.x" means that version.

| Part | 1.1.3 | 2.2.3 | Can an addon provide it? |
|---|---|---|---|
| What is stored | Two signs, each holding the other's position. The route walked is not kept | A saved graph per dimension: nodes with position, path quality, clearance and connections | Yes, the base of everything else |
| Network | One sign to one sign | Many signs on one connected network, with branches and junctions | Yes |
| Starting a path | Sneak and left-click a sign, walk, sneak and left-click the second | Charting Map item (map, ink sac, feather, string) opens a charting screen; a path can start or end at a node | Yes |
| Travel | Left-click a linked sign, go to its one partner | Left-click a linked sign, pick a destination on a map; also from the Charting Map anywhere on a path | Yes |
| Sign names | None | Name, icon, public, private or access only | Yes |
| Map | None | Drawn terrain with fog of war (10 chunks around paths, up to 512 blocks) | Yes, the largest part |
| Path speed | None | 40 % faster within 4 blocks of a node | Yes, see section 3 |
| Removing | Break the sign | Sever at the nearest node, or delete a branch up to the next junction | Yes |
| Node spacing | 10 to 20 blocks | 4 to 8 blocks | Own config |
| What counts as a path | Block tag with 145 blocks, 60 % needed | Ids, tags and name parts ("brick", "cobble", "_slab"), 30 % needed, 5 x 5 area | Own block tag through `global.tags` |
| Travel fatigue | Pack config: 300 ticks | 6 seconds | Keeps the 1.1.3 effect |
| Surveyor landmarks, advancements | None | Yes | No: the pack has no Surveyor and drops all advancements |
| Needs | Patchouli | Moonlight, MidnightLib, Data Anchor | None of these |

**Fault in 1.1.3:** its path block tag contains air, and the quality check counts the layer at the player's feet. On open
flat ground that layer alone gives 9 counted blocks where 5.4 are needed, so any open ground passes as a path. The pack's tag
export shows air in the tag too. The addon's own check leaves air out.

## 2. Goal

Players chart real paths into one connected network, name its signs, and travel by picking a destination on a map.
Walking a charted path is faster. The network is the data that desire paths and snow on paths build on.

## 3. Constraints

- The addon needs the official Via Romana 1.1.3 and ships none of its code or art (R4). Everything is our own code.
- **License:** the 1.1.3 jar says All Rights Reserved. The author's current
  [Responsive Source License](https://github.com/RasaNovum/responsive-source-license/blob/main/LICENSE.md) encourages
  addons that use the mod's API, point to the official download and bundle nothing, and forbids sharing ports without
  permission. The full text was read 2026-12-17: an addon must send the player to an official source (CurseForge, Modrinth, GitHub) for
  the jar and may bundle neither code nor art; publishing a port or backport needs permission.
- The 2.x jar is for 1.20.1 and cannot load here. As a donor it can only be a file the player adds, from which the addon
  reads art. Without it everything still works.
- 1.1.3 listens to plain Forge events (sign click, player tick), so the addon can take a click first and cancel it. No
  change inside the jar is needed for that.
- Old links hold only two positions, so they can be read as one long connection without a route. The map draws it as a
  straight dashed line, and charting the path again replaces it.
- The pack already changes walking speed by block. Path speed must not stack on top of a fast path block: the higher of
  the two counts. Numbers are config values.
- Our ids, tags and text use the addon's own namespace. New item and screen art needs an owner pick.

## 4. Design

| Part | How it works |
|---|---|
| Graph | Saved per dimension. A node holds position, quality, width, connections and an optional sign (name, icon, access, owner). Looked up by chunk, so a tick check is cheap |
| Charting | Start from a sign, a node or open path with the Charting Map. A node is placed every 4 to 8 blocks while enough of the ground is path blocks. Finishing near a node joins the networks |
| Travel map | The server sends only the player's network. First version: paths, signs and names on a plain background; terrain later |
| Sign links | Right-click to set name, icon and access. Only the linker and operators may change it |
| Travel rules | 1.1.3's allowed vehicles and dimensions, fatigue and fade stay as they are |
| Path speed | While within 4 blocks of a node and on a path block |
| Config | Server values in the addon's own file, each with a range |

Order inside `#212`: graph and old links, charting, sign links and travel list, path speed, map screen, terrain.

## 5. Decision log

| # | Decision | By | Date |
|---|---|---|---|
| R4 | 2.0 features before desire paths, as an addon on 1.1.3, the 2.0 jar only as optional donor, no backport jar | owner | 2026-12-14 |

## 6. Owner questions

Full options: [plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md).

| # | Question | Recommended |
|---|---|---|
| D72 | Which features first? | Ruled (owner, 2026-12-16, R76): all but the travel map, path speed and drawn terrain are built first; those three are defined here first (`mod-integration #229`); drawing the path on Xaero's map is investigated (`#230`); undiscovered signs cannot be traveled to and no path is drawn to them |
| D73 | Replace the 1.1.3 sign travel or run beside it? | Ruled: replaced (owner, 2026-12-16, R77) |
| D74 | Screens without the 2.x donor jar? | Ruled: the addon requires the donor jar, no fallback screens (owner, 2026-12-16, R78) |
| D75 | Own mod or part of Creative Compat? | Ruled: Creative Paths holds all Via Romana behavior and acts as the backport addon (owner, 2026-12-16, R79) |
