<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Player services and world start plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_player_services.md --open`. Open decisions:
[plan_player_services_decisions.md](plan_player_services_decisions.md). Version and update assignment: later (owner, 2026-12-30).

What players get around the game itself: mail, voice, onboarding, how the world starts, and the pack identity.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| 1 | "plans to be built to minimize the number of rows that need to be created, so group things by feature" | One row per feature; the items live in this plan | 2026-12-30 | chat 2026-12-30 |
| 2 | "rtp should be enabled" | Enable `rtp`, with the reach limit from the note | 2026-12-30 | chat 2026-12-30 |

## Intake

Source: [scratchpad.md](todo/scratchpad.md), taken in 2026-12-30. The table shortens the wording; the full text is under "Owner notes, verbatim" (cleared from the scratchpad, owner, 2026-12-30).
Premises were checked by reading rows, docs, config and code; nothing was run.

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| server 'mailbox' for players that can deliver announcements, game updates, gifts/rewards, player communication, guide books on updates | open | no mail feature found; tip announcements in chat exist (`ui/loadingtips #2`) | `misc-gameplay #22` |
| could be a chat line tool '/mail', less cool but easier; through wares system? | open | form not chosen | `misc-gameplay #22` |
| proximity voice chat in server; extend with a magic item that allows 1-1 and group calls. replaces the need for discord to free memory. calls will override any proximity voice from players, to prevent duplication. | open | no voice mod in `mods/` | `misc-gameplay #23` |
| player onboarding: pack install; white list and server invite | open | server update design is separate ([design_server_updates.md](design_server_updates.md)) | `performance-and-server #77` |
| brief tutorial in hub world: view/performance settings, render distance, dh; jei, appleskin, wthit, temp/permanant effects; raspberry pie; backpacks; proximity voice, calls, chat sharing; map, claims, teleporting, hub/dimensions; content overview | open | no hub world found | `performance-and-server #77` |
| brief showcase: cooking, artisan, engineering, magic, computing? tv/game | open |  | `performance-and-server #77` |
| investigate recommending different install versions for players of different machine resource levels; mostly configs? ... low priority, pack optimized for low-midtier is current goal | clear (investigation, low) |  | `performance-and-server #77` |
| investigate server hosting: doesnt need to be minecraft, just server box; trusted, good uptime, resources based on research and stress testing; how much resources can be used, would a 32/64 gig server even have any improvements | clear (existing row) | a netcup 8 core / 16 GB evaluation month is already tracked: `performance-and-server #76`, [plan_server_world.md](plan_server_world.md) | `performance-and-server #76` |
| several starter towns, distict climates in small area | open |  | `performance-and-server #78` |
| determine claiming features | open | FTB Chunks is installed | `performance-and-server #78` |
| rtp should only teleport a player out as far as the furthest player has reached from spawn, in 500 block increments. caps still apply | premise | FTB Essentials `rtp` is `enabled: false` in [ftbessentials-server.snbt](../defaultconfigs/ftbessentials-server.snbt) | `performance-and-server #78` |
| pack rename: delightful engineering | open | how far the rename reaches is not said | `publish-readiness #13` |
| use iso renders for game icons, button art, previews, pack showcases | open | an iso render sheet was made once for Creative Oxidation; textures follow the texture rule | `publish-readiness #13` |

## Order

Proposed, not approved.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `misc-gameplay #22` | agent | no | not run | decisions |
| 2 | `misc-gameplay #23` | agent | no | not run | decisions |
| 3 | `performance-and-server #77`, `performance-and-server #78` | agent | no | not run | decisions |
| 4 | `publish-readiness #13` | agent | no | not run | decisions |

## Running changes

- 2026-12-30: plan made from the scratchpad intake; nothing built.
- 2026-12-30: owner rulings recorded (table above).

## Owner notes, verbatim

```text
- pack rename
    - delightful engineering

- server 'mailbox' for players that can deliver announcements, game updates, gifts/rewards, player communication, guide books on updates
    - could be a chat line tool '/mail', less cool but easier
    - through wares system?

- use iso renders for game icons, button art, previews, pack showcases

- investigate recommending different install versions for players of different machine resource levels
    - mostly configs? few mod differences, no shaders currently tested but could be added after better machine testing. low priority, pack optimized for low-midtier is current goal

- proximity voice chat in server
    - extend with a magic item that allows 1-1 and group calls. replaces the need for discord to free memory. calls will override any proximity voice from players, to prevent duplication. 

- player onboarding
    - pack install
    - white list and server invite
    - brief tutorial in hub world
        - view/performance settings, render distance, dh
        - jei, appleskin, wthit, temp/permanant effects,
        - raspberry pie
        - backpacks
        - social interaction features like proximity voice, calls, chat sharing
        - map, claims, teleporting, hub/dimensions, 
        - content overview
    - brief showcase
        - cooking
        - artisan
        - engineering
        - magic
        - computing? tv/game

- investigate server hosting
    - doesnt need to be minecraft, just server box
    - trusted, good uptime, resources based on research and stress testing
    - how much resources can be used, would a 32/64 gig server even have any improvements, what scale is needed for this kind of requirement

- rtp should only teleport a player out as far as the furthest player has reached from spawn, in 500 block increments. caps still apply

- several starter towns, distict climates in small area

- determine claiming features

- player onboarding
    - rules and expectations

- player onboard
    - new farming mechanics overview
    - stardew parity overview, day mechanics
    - corpse, curios, cosmetic armor
```
