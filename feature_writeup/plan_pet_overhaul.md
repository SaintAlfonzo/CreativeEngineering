# Pet overhaul plan (2026-12-09)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_pet_overhaul.md --open`. Open decisions:
[plan_pet_overhaul_decisions.md](plan_pet_overhaul_decisions.md). Background: [cozy_cats.md](cozy_cats.md);
`mod-integration #6` keeps the rest of the Cozy Cats pass (bed merge included).

Scope (owner, 2026-12-09: "merge the pet respawn plan into a pet overhaul plan, group all pet plans and open decisions
in those docs"). This plan was `plan_pet_respawn.md`; every pet and cat change now lives here, in four parts:

| Part | Content | Rows |
|---|---|---|
| A Respawn and lantern | DI pet beds revive every pet, wayward lantern net, hotbar lines, worn lantern, release, mount beds | `mod-integration #129` to `#134`, `#137`, `#138` |
| B Cat content | morning gifts, whiskers and Cat's Grace, sleep, item behaviors, Cozy Cats pass | `mob-and-block-tweaks #7`, `#9`, `#10`; `mobs/tweaks #10`, `#16`; `mod-integration #6`; `largecontent/mod-additions #34`; `dishes/meals #56` (cat food) |
| C Charm slots | belt that adds charm slots, central Curios slot registration | `mod-integration #135`, `#136` (Compat slot audit: `creative-compat-publish #50`, `#54`, in plan_1.3.1.md) |
| D Chat features | pet hover card, share a pet | `mod-integration #132`, `#133` |

Writeups: [cozy_cats.md](cozy_cats.md), [cat_gifts/audit.md](cat_gifts/audit.md) (gift rulings G1 to G13, candidate
list). Open owner questions for every part: [plan_pet_overhaul_decisions.md](plan_pet_overhaul_decisions.md).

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
| PET-19 | "allow wayward lanterns to be worn in the charm slot of curios" | The Wayward Lantern fits the Curios charm slot; it works as in PET-20 | 2026-12-08 | chat 2026-12-08 |
| PET-20 | D2: "suggested" | A worn lantern counts as a placed lantern at the wearer, same rules | 2026-12-08 | chat 2026-12-08 |
| PET-21 | D3: "record, return to that lanterns dimension, only show lost hotbar message when entering/joining in the biome"; "Dimension" | The net records the pet's dimension; the pet returns in the lantern's dimension. The lost line shows when it happens and again only on joining in, or entering, the dimension where it was lost (changes PET-8's after-login reminder) | 2026-12-08 | chat 2026-12-08 |
| PET-22 | "only works in daylight with sky access"; "Skip the rule there"; "Yes, lost waits too" | Lantern returns, lost and dead alike, need day and open sky; dimensions without a day cycle skip this. Narrows PET-16: "right away" means as soon as the return rules are met | 2026-12-08 | chat 2026-12-08 |
| PET-23 | "out of combat and 15 seconds after damage is taken"; "owner and arrival area, 'there are monsters nearby' check used for beds needs to have no mobs for pet to arrive" | No return until the owner is out of combat for 15 s, and the bed's "monsters nearby" check finds none at the arrival area (replaces the 10 s of D5) | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-24 | "spawns the pet a distance away with a flat simple pathfind to the lantern (or player when worn)"; "16 to 24 blocks"; "Appear beside it" | The pet appears 16 to 24 blocks away and walks in over a simple flat path; with none, closer spots, then a safe block beside the lantern or wearer | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-25 | "pet will switch to pathfinding to close to owner if the owner gets closer than lantern, then resuming follow behavior. pets who reach the lantern go to their owner if possible, or set to wander mode around lantern until owner can be pathfinded to" | On the way, an owner nearer than the lantern becomes the target, then the pet follows. At the lantern it goes to the owner, or wanders there until a path to the owner exists | 2026-12-08 | chat 2026-12-08 |
| PET-26 | "pet has damage immunity for 15 seconds on spawn"; "Immunity only" | 15 s damage immunity after a lantern arrival and after a bed respawn; bed respawns keep their dawn timing with monsters near | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-27 | "set 'carried; to a tracked cat position, and allow respawn/return if lost or die on shoulder somehow"; "Every pet" | A carried, shouldered or stored pet is tracked at its carrier's position and is covered by respawn and return | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-28 | "No duplicates, Crash safe, Keep if mod missing, Oldest first" | Numbered revivals with older copies removed; backup deleted only once the pet is in the world; records of a missing mod kept; longest waiting return first | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-29 | "Comes back sitting, Cats full hunger, Soul particles and sound" | Bed respawn: pet sits, cats have full hunger, the Cat Collar particles and sound play for cats | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-30 | "soul particles on all pet respawns"; "No, respawns only" | Every pet respawn, at a bed or a lantern, shows soul particles (widens PET-29); a lost pet walking in does not | 2026-12-08 | chat and AskUserQuestion 2026-12-08 |
| PET-31 | Sound: "All pets" | The soul escape sound plays with the particles for every pet | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-32 | Whose pets: "Wearer's only" | A worn lantern returns only its wearer's pets; a placed one any nearby owner's | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-33 | "should already be multiple charm slots ... wayward lantern is a charm" | The lantern is a charm in the existing slots (size 3). The belt that adds slots is a separate note, not part of this plan | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-34 | "renders on belt?"; "Yes, hanging at the hip" | A worn lantern is drawn small at the hip from its own block model, with the Curios show/hide toggle; no new texture | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-35 | "lantern should have the same effect while held"; "Either hand" | A lantern held in either hand works like a worn one (PET-20, PET-32) | 2026-12-08 | chat and AskUserQuestion 2026-12-08 |
| PET-36 | "all of them, create 'large pet bed' as 2x2 bed, also add hay bed thats also 2x2, both respawn horses and other tamed mountsd"; "any bed until the 2x2 beds are build, low priority"; "Reuse existing textures" | Every tameable counts, DI's axolotls, horses, foxes, rabbits and frogs included. Large Pet Bed and Hay Bed (2x2, low priority) respawn mounts; until built any bed works. Art: DI pet bed and vanilla hay textures on bigger models, no new pixels | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-37 | Owner kill: "Respawn always" | A protected pet respawns whatever killed it, owner and commands included | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-38 | "feeding a pet a poisonous potato, even when an adult, removes them from their bed and sets them back to a normal pet. a hotbar line should note this when it happens"; "Both"; "Yes" | The owner feeding a poisonous potato removes the bed link and the safety net record at once, with a hotbar line; on a baby, Quark's growth pause also applies. Sleeping in a bed again restores protection | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-39 | Transform: "Carries over" | A Rotten Apple or Sinister Carrot transformation moves bed link, stats, death count and record to the new form; the old form can never respawn | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-40 | "whiskers should not be morning gifts, instead, they should randomly drop while a cat is in the wandering mode"; "Only wander drops"; "cat has 1 day cooldown on whisker drop and usually wanders 3 days before dropping 1, 20% chance of a drop on feather toy play, restarts cooldown" | Cat whiskers (`mobs/tweaks #16`): dropped only by a cat wandering on its own (usually after about 3 days of wandering); any-mode cat playing with DI's Feather on a Stick has a 20% chance per play; a drop restarts a 1 day cooldown; sitting cats drop none; never a morning gift | 2026-12-08 | chat and AskUserQuestion 2026-12-08 |
| PET-41 | "new effect, cats grace, super effect of speed1, jumpboost 2, fleetfooted, and feather feet"; "change speed 1 to speed 2, brew is speed 2 + whisker (same effect lengths, 1 level only)" | Cat's Grace: Speed II, Jump Boost II, Fleet-Footed, Feather Feet; 90 s, 4 min extended, one level; brewed from a Speed II potion plus a whisker | 2026-12-08 | chat and AskUserQuestion 2026-12-08 |
| PET-42 | "cat whisker, from alexs mobs roadrunner feather (hand adjusted, no swap mostly just a reference)" | Whisker art is hand-adjusted by the owner from Alex's Mobs' roadrunner feather (copy kept at `todo/cat_whisker/`); the Cat's Grace effect icon: show candidates first | 2026-12-08 | chat |
| PET-43 | "About half, config" | Cats sleep about half the time, with a config (`mobs/tweaks #10`) | 2026-12-08 | AskUserQuestion 2026-12-08 |
| PET-44 | gift audit chat 2026-12-09 | Cat morning gifts: biome-dependent pool remembered from the bed's biome, nearest-water fish, Fish Bones, witch-cat brewing share, pruned candidate list; rulings G1 to G13 in [cat_gifts/audit.md](cat_gifts/audit.md) (`mob-and-block-tweaks #7`) | 2026-12-09 | chat and AskUserQuestion 2026-12-09 |
| PET-45 | cat item notes | Notes only: cats seek out inedible ground items and drop them 5 to 10 blocks away (`mob-and-block-tweaks #9`); cats bat items around and target items on ledges (`mob-and-block-tweaks #10`) | 2026-12-09 | chat 2026-12-09 |
| PET-46 | "belt item that increases charm slots"; "centralize all curios slot registering ... slot auditor" | Notes only: belt item (`mod-integration #135`); one Compat function registers every Curios slot, with an auditor (`mod-integration #136`) | 2026-12-08 | chat 2026-12-08 |
| PET-47 | Cozy effects (C1): "Port as listed" | The list under "Cozy effects on the DI path" below is the port: worn and held items stay on the cat; the collar item, its second sound and the advancement trigger are dropped | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-48 | Hotbar wording: "Use these lines" | The lines under "Hotbar lines" below, as lang entries | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-49 | Lantern pool: "Cap of 50 per owner" | No expiry by time; at most 50 waiting pets per owner, the 51st permanently deletes that owner's oldest | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-50 | Bed respawn: "Wait for the owner" | A pet returns to its bed only once the owner is online, alive and in the bed's dimension; until then it stays in the safety net | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-51 | "di bed only, remove cozy cats bed" | Only DI pet beds protect a pet. The Cozy Cat Bed is removed and the DI bed takes over its home function (bed merge pulled in from `mod-integration #6`) | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-52 | Mount beds: "Hay Bed with planks" | Large Pet Bed = 4 DI Pet Beds of one color in a square; Hay Bed = 3 hay bales over 3 planks | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-53 | Scope: "Part A, then cats" | Steps 1 to 3c, then morning gifts and cat sleep, then mount beds and the hover card. Whiskers wait for the icon pick (D6); the whisker art is delivered (`todo/cat_whisker/cat_whisker_2.png`, owner, 2026-12-15). Not in this run: `mod-integration #133`, `#136`, `mob-and-block-tweaks #9`, `#10`, the rest of `mod-integration #6` | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-54 | Live tests: "After each step" | Scratch servers and clients are allowed for this plan; each step's safety cases run and pass before the next step | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-55 | "cats grace - add invisibility when not moving" | Cat's Grace also gives Invisibility while its holder is not moving (adds to PET-41). Build default, not ruled: starts after 1 s without moving, ends on the first movement; looking around does not count | 2026-12-15 | chat 2026-12-15 |
| PET-56 | D6: "use the calico cat face for the icon"; "whisker texture should be given" | Cat's Grace effect icon is the calico cat face, a placeholder for now: a copy of FTB Chunks' 8x8 cat face (`ftbchunks:textures/faces/minecraft/cat.png`, human art, no edit); the whisker item uses `todo/cat_whisker/cat_whisker_2.png` as delivered | 2026-12-15 | chat 2026-12-15 |
| PET-57 | D8: "3 seconds, end on attack or use"; install now; wardrobe fix after whiskers | Cat's Grace Invisibility starts after 3 s without moving and ends on the first movement, an attack, an item use or opening a container (replaces the PET-55 default of 1 s); looking around does not count. Jars installed now; the Portable Wardrobe fix (`mod-integration #217`) follows whiskers | 2026-12-15 | AskUserQuestion 2026-12-15 |
| PET-58 | Leftover rows: "Cat item behavior, Share a pet in chat, Rest of Cozy Cats pass" | Built in this run: `mob-and-block-tweaks #9`, `#10`, `mod-integration #133`, `#6` (widens PET-53). `mod-integration #136` (central Curios slots) was not picked and stays out | 2026-12-16 | AskUserQuestion 2026-12-16 |
| PET-59 | "shift + t to share item hovered over, mob hovered over" | Shift + T shares in chat: in a screen the item under the cursor, in the world the mob looked at | 2026-12-16 | AskUserQuestion 2026-12-16 |
| PET-60 | D11 and D12 (cat gender, breeding) | Cat gender is DISABLED (off), and any two tamed cats can breed (replaces the default of gender on, shown in stats and tooltips). Built behavior that changes: gender on and shown; task `mod-integration #242` | 2026-12-17 | prompt round 2026-12-17 |
| PET-61 | D15 and D16 (cat item play) | Cats only play with and pick up: wool, string, bottles, earth items (dirt, stone, cobblestone, pebbles, other earth), sticks and twigs, saplings, flowers, and other items in a tag (a config tag for more). Nothing else. Built behavior that changes: any inedible item except safe ones; task `mob-and-block-tweaks #17` | 2026-12-17 | prompt round 2026-12-17 |
| PET-62 | Future idea | A Yarn Ball entity that cats bat around, pick up in the mouth and walk with, and drop on the ground and on top of blocks they can reach. Row `mob-and-block-tweaks #18` (low priority, not scheduled) | 2026-12-17 | prompt round 2026-12-17 |
| PET-63 | D9, D10, D13, D14, D17, D18 | The agent defaults stand as rulings: D9 click cycle Sit, Follow, Wander, Guard (Stay in the bed menu only); D10 cat without bed Sit and Follow with a hint; D13 refused raw foods; D14 totem reroll only while sneaking; D17 Shift + T shares on a filled slot, else locks; D18 shared wild mob shows name, type and health (owner, 2026-12-17) | 2026-12-17 | prompt round 2026-12-17 |
| PET-64 | D19 to D25 | D21 changed: Sneak + T shares a mob only when the player looks directly at it within interact range (not merely in view within 16 blocks); otherwise it opens chat as before. D19, D20, D22, D23, D24 and D25 stand as built (D19 guide 12 to 16 pages; D20 16 blocks and 5 s cooldown shown above is superseded for mobs by the interact range; D22 slots and mobs only; D23 Creative players may share tab items; D24 cats take thrown items after 10 s; D25 a click on a Stay cat makes it follow) | 2026-12-17 | owner, 2026-12-17 |

## Cozy effects on the DI path (C1, PET-47)

| Effect | DI path |
|---|---|
| Death counter +1 (`cozycats$acceptedNativeDeath`), fetch game canceled at death | kept, runs at death already |
| Name, owner, class, gender, origin, variant, collar color, age, age lock, bond, XP, genetics, attributes, other mods' data | ported (`CollarRevival.restore`) |
| Worn and held items stay on the cat | ported |
| Full health; full hunger, hunger and healing timers reset (`withCare(100, 0, 0, 0)`) | ported |
| Comes back sitting | ported |
| Home link (`CatHomeService.reconcile`) | ported, home is the DI bed (PET-51) |
| 30 soul particles, soul escape sound | ported, every pet (PET-30, PET-31) |
| Revival ledger (dead, begin, add, finish) | ported, else the cat is inert |
| Gold "has been revived!" line | replaced by the green line |
| Cat Collar delivery for new deaths, second sound, advancement trigger | dropped |

## Hotbar lines (PET-48)

| Event | Color | Line |
|---|---|---|
| Death, has a bed | red | %s died and will return to its bed at dawn |
| Death, never slept in a bed | red | %s died |
| Bed revival | green | %s is back at its bed |
| Lantern return | blue | %s found its way to a Wayward Lantern |
| Lost | yellow | %s lost you! Return to them or find them at a Wayward Lantern |
| Bed lost | yellow | %s lost its bed! Find them at a Wayward Lantern |
| Potato release | yellow | %s is no longer bound to its bed |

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

## Open checks (technical, for the agent that builds, not owner questions)

| # | Check | Where it matters | How to settle |
|---|---|---|---|
| C1 | List every Cozy death and revival effect (what `NativeAcceptedDeathMixin` and the collar revival path do: counter, effects, particles, sound, equipment, ledger) and mark each as ported, dropped (collar item) or n/a | PET-2, step 1 | settled 2026-12-15 (code read): list above, PET-47 |
| C2 | Does Cozy's follow mode count as "following" for DI's lantern request | PET-8, PET-14, step 2 | code read 2026-12-15: no. Cozy never sets `DICommand`, so `shouldUnloadToLantern` is never true for a Cozy cat; its follow mode must be bridged. Scratch row still to run |
| C3 | Does DI's leave-level event fire on logout, shutdown and dimension change, and can it be told from the owner walking away | PET-8, PET-9, step 2 | code read 2026-12-15: `onEntityLeaveWorld` checks only alive, tamed and following, not the removal reason; it must be told apart in step 2. Scratch rows still to run |
| C4 | Do cats chase DI's Feather on a Stick at all (whisker rule, mobs/tweaks #16) | not this plan; noted here as it shares DI code | settled 2026-12-15 (code read): yes, Creative Compat makes cats chase it (`cats/`, cozy_cats.md section 10) |
| C5 | DI saved data has no dimension or entity data per request: data model for the pool (id, type, owner, dimension, last position, full entity NBT, state dead/lost/waiting, time) and its migration | PET-9, PET-10, PET-21, PET-28 | design at the start of step 2 |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Bed revival with full data, collar off | `mod-integration #129` | agent | yes | SQ-PET-01 to -10 PASS | none |
| 2 Lantern fallback and persistence | `mod-integration #130` | agent | yes | SQ-PET-20 to -28, -31, -32 PASS | none |
| 3 Hotbar lines and chat | `mod-integration #131` | agent | yes | SQ-PET-30 PASS; lines read in the log of every row | look in game (PETS-03) |
| 3b Worn lantern | `mod-integration #134` | agent | yes | SQ-PET-27 PASS (return); look: CQ-PET-02 | look in game (PETS-02) |
| 3c Potato release | `mod-integration #137` | agent | yes | PASS with the rows of step 2 | none |
| 4 Pet hover card | `mod-integration #132` | agent | yes | look: CQ-PET-03 | look in game (PETS-04) |
| 4b Share a pet | `mod-integration #133` | agent | no | not run | not in this run (PET-53) |
| 5 Mount beds | `mod-integration #138` | agent | yes | SQ-PET-29; look: CQ-PET-01 | look in game (PETS-05) |
| 6 Morning gifts | `mob-and-block-tweaks #7` | agent | yes | SQ-PET-40 to -43 PASS | a real night (PETS-08) |
| 7 Cat sleep | `mobs/tweaks #10` | agent | yes | SQ-PET-44, -45 | look in game (PETS-07) |
| 8 Whiskers and Cat's Grace | `mobs/tweaks #16` | agent | yes | SQ-PET-50 to -53 PASS | look in game (PETS-11 to -13) |

## Respawn safety cases the tests must cover

Each case ends with exactly one living copy of the pet and its data unchanged: dawn with the bed chunk unloaded; bed
broken by a player, an explosion or a block change while a respawn waits; bed blocked or unsafe; bed in another
dimension; frozen daylight cycle; more than 3 pets waiting and two owners at once (PET-17); night, no sky, combat and monsters near (PET-22, PET-23); no walkable path (PET-24); original copy loading after a rebuild (PET-28); carried and shoulder pets (PET-27); potato release at each stage (PET-38); transformed horse or rabbit (PET-39); relog, clean restart and killed server at each stage (dead, waiting, in the lantern
pool, lost); lantern broken or absent; pet dies again; owner offline; death by void, lava and `/kill`; old Cat Collar
used while the same cat is in the DI queue.

## Running changes

- 2026-12-08: plan written from chat and two rounds of prompts; nothing built.
- 2026-12-08: PET-14 to PET-18; sender `creativecommon/util/HotbarMessages.java` written and compiled (nothing calls it
  yet, jar not built or installed).
- 2026-12-08: PET-19 added (`mod-integration #134`); edge case fixes proposed as D2 to D6.
- 2026-12-08: D2 to D6 answered (PET-20 to PET-29); no open decisions.
- 2026-12-08: PET-30 to PET-34 (soul effects, worn lantern ownership and rendering).
- 2026-12-08: PET-35 to PET-39 (held lantern, all tameables, mount beds, release, transforms).
- 2026-12-09: open checks C1 to C5 written; owner decisions D1 to D5 listed in the decisions doc.
- 2026-12-09: renamed from `plan_pet_respawn.md`; parts B to D (cats, charm slots, chat) merged in; PET-40 to PET-46 recorded from earlier chat.
- 2026-12-15: D1 to D5 and D7 answered, PET-47 to PET-54 recorded; checks C1 and C4 settled, C2 and C3 read in code; build of step 1 started.
- 2026-12-15: step 1 code written in Creative Compat (`pets/`, mixins `DiPetDeathMixin`, `DiPetBedRevivalMixin`, `CozyNoNewCollarMixin`); jar builds, not run in game. Whisker art delivered.
- 2026-12-15: the whisker texture is `cat_whisker_2.png`, replacing `cat_whisker.png` (owner).
- 2026-12-15: PET-55 added (Cat's Grace: Invisibility while not moving).
- 2026-12-15: scratch run r1215p (batch `tools/scratch_query/batches/r1215p/pets1.qb`, superflat server): SQ-PET-01 wolf
  twice, -02 cat (data compared by hand: pet id, class, variant, genetics, affinity and bed link kept, deaths 0 to 1),
  -03 restart while waiting, -04 owner offline, -05 blocked bed, -06 cat without a bed: all PASS. Not covered: hunger reset
  (the cat was already full), old Cat Collars, broken bed, unloaded bed chunk, other dimension, killed server, mounts.
- 2026-12-15: steps 1 to 5 and the cat content (gifts, sleep) built; writeup [pets.md](pets.md). Scratch runs r1215p2 to
  r1215p5, batches `tools/scratch_query/batches/r1215p/`. Row faults fixed on the way: pets that walked out of a kill
  range, a horse without AI (never counted as inside a bed), cats that Cozy's swap made sit and stripped of their tags.
- 2026-12-15: found in the runs and fixed: DI links horses to small beds itself, now only the 2x2 beds take them
  (PET-36); cats of an absent owner never napped, since vanilla's sit goal holds them.
- 2026-12-15: the gift tables live in `kubejs/data`, not in the Compat jar, since they name many other mods' items.
- 2026-12-16: step 8 built (Compat `cats/CatWhiskers`, Common `effect/CatsGrace`, brew in Creative Brewing). Scratch run
  r1216p, batch `tools/scratch_query/batches/r1216p/whiskers.qb`: SQ-PET-50 to -53 PASS. Two batch faults on the way: a
  summoned owned cat sits (Cozy's swap), and Cozy refuses Wander for a cat without a home.
- 2026-12-16: every row that PET-53 does not rule out is built, installed and tested, `largecontent/mod-additions #34` stays In
  Progress. Left for the owner: looks CQ-PET-01 to -03 ([user_checks.md](testing/user_checks.md)) and PETS-01 to PETS-13 in game.

## Closing note (2026-12-17, plan 4 docs pass)

Plan 4 is closed in the docs: [pets.md](pets.md) and [cozy_cats.md](cozy_cats.md) (10.1) describe the build, the tests are
`PETS-14` to `PETS-16` and [user_checks.md](testing/user_checks.md) (CQ-PET-11 to -16), the changelog has its bullets.
Server rows all pass; the client looks are the owner's. Left open: `mod-integration #133` stays at Testing, CQ-PET-10
(Shift + T item share) fails in [scratch_run_2026-12-17.md](testing/scratch_run_2026-12-17.md) section 14.
