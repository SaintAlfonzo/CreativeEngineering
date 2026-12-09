# Pet respawn plan (2026-12-08)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_pet_respawn.md --open`. Open decisions:
[plan_pet_respawn_decisions.md](plan_pet_respawn_decisions.md). Background: [cozy_cats.md](cozy_cats.md);
`mod-integration #6` keeps the rest of the Cozy Cats pass (bed merge included).

Standing rule (owner, 2026-12-08): "pet deaths from failed respawn mechanics are an UNACCEPTABLE bug in the pack,
extensive testing will be needed for these respawn/lantern mechanics".

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| PET-1 | "cat collar mechanic should be off, di pet bed is main respawn mechanic for all pets" | Domestication Innovation (DI) pet beds revive every pet; no new Cat Collar drops; `bedRevivalEnabled` stays false | 2026-12-08 | chat 2026-12-08 |
| PET-2 | "cats that respawn in di must keep their name, owner, class, gender, origin, health, all other stats, etc when respawned, with full health and an incremented death counter"; "all the cat effects from cozy cats death and revival should be ported to di" | Cats keep all data, come back at full health with one more death; Cozy's revival effects move to the DI path | 2026-12-08 | chat 2026-12-08 |
| PET-3 | "All pets keep all"; "All pets" (death count) | Every pet keeps its full data, full health, effects cleared, and counts deaths | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-4 | "Still revive once" | Cat Collars already in a world still revive | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-5 | "add announcment line on 'jukebox song' line used by raspberry pie to announce pet death and pet revival from bed in morning. pets wandering back to a wayward lantern should also get this line" | Death, bed revival and lantern return show on the line above the hotbar; colors match the diet lines: death red, revival green, return blue, lost yellow | 2026-12-08 | chat and AskUserQuestion 2026-12-08 |
| PET-6 | "death stays in chat and is public"; "Remove, hotbar only" | Pet death message in chat for everyone; DI's revival and lantern return chat lines removed | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-7 | "Show at next login" | Lines for an offline owner are saved and shown after they join | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-8 | "in unloaded chunks 'Your pet lost you! Return to them or find them at a wayward lantern', only enabled when following"; "every time, show after login/server stop if a pet is despawned to wayward lantern or still lost in the same unloaded chunk" | Shown every time a following pet is left in an unloaded chunk; after a login or restart, shown if the pet is still lost or waiting for a lantern | 2026-12-08 | chat and AskUserQuestion 2026-12-08 |
| PET-9 | "wayward lantern must persist pet respawns accross joins/server restarts" | The lantern pool survives relog and restart | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-10 | "on bed break or failed spawn on di bed, yellow message like, 'your pet lost its bed, find them at a wayward lantern' and send otherwise permanantly dead pets to the wayward lantern pool" | A pet whose bed is broken or whose bed spawn fails goes to the lantern pool with a yellow line; it is never deleted | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-11 | "Yes, permanent" | A pet that never had a DI bed dies permanently | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-12 | "hovering over a pet name in chat should give it a render and show its stats if any (low priority)" | Low priority | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-13 | "a way to share your pet in chat should be built (low priority)" | Low priority, not designed | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-14 | "all pets that die, even those about to respawn, should enter the lantern safety net. if a pet is somehow dead without being in world or having a respawn point, it should return to the owner at wayward lanterns"; "only if theyve slept in a pet bet once" | Every pet that has slept in a pet bed enters the net when it dies, bed respawn pending or not; one that is neither in the world nor due to respawn returns at a wayward lantern. A pet that never slept in a bed stays permanently dead (PET-11) | 2026-12-08 | chat and AskUserQuestion 2026-12-08 |
| PET-15 | "Bed has priority" | While a bed respawn can still happen the net is only a backup | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-16 | "right away for lost, next morning only applies to death" | A lost pet returns as soon as the owner is at a lantern; a dead one from the next morning | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-17 | "wayward lantern should return up to 3 pets at once, with a 15 second cooldown between pet returns for a single owner (2 different owners bypass this)" | Up to 3 pets per return, then 15 s before that owner's next return; each owner has their own cooldown | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-18 | "the 'hotbar message handler' in compat will be built later, but build a way to sent the pet hotbar messages to a future handler"; "build a tiny sender now" | Pet lines are sent through Creative Common's `HotbarMessages.send(player, "pet", type, text)`; the later handler in Creative Compat reads the tag and orders them | 2026-12-08 | chat and AskUserQuestion 2026-12-08 |
| PET-19 | "allow wayward lanterns to be worn in the charm slot of curios" | The Wayward Lantern fits the Curios charm slot; what it does there is D2 | 2026-12-08 | chat 2026-12-08 |

## Current behavior (code read 2026-12-08, not run in game)

- DI stores a dead pet as its `addAdditionalSaveData` only. Cozy cats keep their data in `saveWithoutId`, so the DI copy
  of a cat has default class, XP, bond and genetics. Other mods' entity data is dropped for every pet.
- A bed-linked cat gets both a Cozy collar and a DI respawn; equipment is duplicated.
- Cozy keeps a revival ledger: a returning cat must go through it (dead, begin revival, add, finish) or is made inert.
- DI respawns at `dayTime % 24000 == 1` when the bed's chunk is loaded then, above the bed, with no safety check.
- A player breaking the bed deletes the pending respawn.
- A lantern request is made when a following tamed pet leaves the level; it stores id, type, owner, position, time and
  name, with no dimension and no entity data, so it can move a living pet but cannot rebuild one (PET-10 needs data).
- That leave-level event can also fire for reasons other than the owner walking away (to be checked for logout,
  shutdown and dimension change).
- To check: whether Cozy cats' follow mode is what DI reads as "following".

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Bed revival with full data, collar off | `mod-integration #129` | agent | no | not run | none |
| 2 Lantern fallback and persistence | `mod-integration #130` | agent | no | not run | step 1 |
| 3 Hotbar lines and chat | `mod-integration #131` | agent | no | not run | none |
| 3b Worn lantern | `mod-integration #134` | agent | no | not run | D2 |
| 4 Pet hover card, share | `mod-integration #132`, `mod-integration #133` | agent | no | not run | low priority |

## Respawn safety cases the tests must cover

Each case ends with exactly one living copy of the pet and its data unchanged: dawn with the bed chunk unloaded; bed
broken by a player, an explosion or a block change while a respawn waits; bed blocked or unsafe; bed in another
dimension; frozen daylight cycle; more than 3 pets waiting and two owners at once (PET-17); relog, clean restart and killed server at each stage (dead, waiting, in the lantern
pool, lost); lantern broken or absent; pet dies again; owner offline; death by void, lava and `/kill`; old Cat Collar
used while the same cat is in the DI queue.

## Running changes

- 2026-12-08: plan written from chat and two rounds of prompts; nothing built.
- 2026-12-08: PET-14 to PET-18; sender `creativecommon/util/HotbarMessages.java` written and compiled (nothing calls it
  yet, jar not built or installed).
- 2026-12-08: PET-19 added (`mod-integration #134`); edge case fixes proposed as D2 to D6.
