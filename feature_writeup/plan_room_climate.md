<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Room climate and air plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_room_climate.md --open`. Open decisions:
[plan_room_climate_decisions.md](plan_room_climate_decisions.md). Version and update assignment: later (owner, 2026-12-30).

Extends the built indoor temperature rooms ([design_temperature_rooms.md](design_temperature_rooms.md)) and void air ([void_air.md](void_air.md)). Rooms are found by flood fill and count in the Overworld only (D7).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| 1 | "plans to be built to minimize the number of rows that need to be created, so group things by feature" | One row per feature; the items live in this plan | 2026-12-30 | chat 2026-12-30 |
| 2 | "temp rooms should work for sealed rooms with air in the end" | Temperature rooms work in the End for sealed rooms that have air; replaces D7 "Overworld only" | 2026-12-30 | chat 2026-12-30 |
| 3 | "temp rooms should also work in the nether" | Temperature rooms work in the Nether too | 2026-12-30 | chat 2026-12-30 |
| 4 | "empty bottles are used for getting a breath of air underwater. the mod that adds this mechanic allows autoclearing the water filled into the used bottles with an empty bottle, id like this disabled. water bottles should stack to 16" | Turn off the fire-source evaporation of Bottled Air (our port in Creative Equipment, `[bottled_air] fireEvaporates`, now true); water bottles stack to 16 | 2026-12-30 | AskUserQuestion 2026-12-30 |

## Intake

Source: [scratchpad.md](todo/scratchpad.md), taken in 2026-12-30. The table shortens the wording; the full text is under "Owner notes, verbatim" (cleared from the scratchpad, owner, 2026-12-30).
Premises were checked by reading rows, docs, config and code; nothing was run.

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| industrial heat sources should heat rooms; allows boosting heat up to hot or burning, depending on room size and machine type and count | open | heaters and coolers in rooms are built; a machine source list is not | `temperature #188` |
| greenhouse rooms require at least a partial glass ceiling | open | "partial" share not given | `temperature #188` |
| allow non rectangle rooms | premise | flood fill already takes any shape (design 4); nothing to build unless you saw a failure | `temperature #188` |
| crops in room without sky access have slight penalty | premise | a greenhouse rule exists per column (`farming/crops #5`) | `temperature #188` |
| kegs and wine aging should be affected by room temp, audit current aging/temp checks and merge into primary room temp check | premise | both already read the room-aware value (`BlockHeat.kegAt`, CS-73, D7); not yet passed in game (`temperature #15`, `#75`); the audit stays | `temperature #188` |
| fill rooms w/ air using heat system, open doors let air out like heat | conflict | D5: doors seal whether open or closed; D7: rooms are Overworld only | `temperature #189` |
| need method for passive air production: count number of plants, multiplier by how oxygen producing | open |  | `temperature #189` |
| no breath particles in end w/ diving helm; w/o helm, particles are small frozen square particles instead | clear | particle art follows the texture rule | `temperature #189` |
| disable auto emptying bottles when using for air underwater with heat in offhand | open | which item and mod is meant is not clear from the code search | `temperature #189` |
| snowy state on player: some wetness at cold/freezing; melting causes higher wetness at cold/chilly; degree depends on the snowy level | clear | wetness exists; no snowy state on players found | `temperature #190` |

## Order

Proposed, not approved.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `temperature #188` | agent | no | not run | decisions |
| 2 | `temperature #189` | agent | no | not run | decisions |
| 3 | `temperature #190` | agent | no | not run | decisions |

## Running changes

- 2026-12-30: plan made from the scratchpad intake; nothing built.
- 2026-12-30: owner rulings recorded (table above).

## Owner notes, verbatim

```text
- industrial heat sources
    - should heat rooms
    - allows boosting heat up to hot or burning, depending on room size and machine type and count

- air in end
    - fill rooms w/ air using heat system, open doors let air out like heat, need method for passive air production
        - count number of plants, give multiplier to plants based on how greeny/oxygen producing, 

- no breath particles in end w/ diving helm
    - w/o helm, particles are small frozen square particles instead

- disable auto emptying bottles when using for air underwater with heat in offhand

- greenhouse rooms
    - require at least a partial glass ceiling
    - allow non rectangle rooms
    - crops in room without sky access have slight penalty

- kegs and wine aging should be affected by room temp, audit current aging/temp checks and merge into primary room temp check

- snowy state on player
    - provides some wetness at cold/freezing depending on the environment
    - melting snowy state causes higher wetness at cold/chilly depending on enviornment
    - snowy wetness and melted wetness degree depends on level of snowy state
```
