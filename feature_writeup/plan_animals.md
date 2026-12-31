<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Animals plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_animals.md --open`. Open decisions:
[plan_animals_decisions.md](plan_animals_decisions.md). Version and update assignment: later (owner, 2026-12-30).

How animals live, eat, breed, sleep, drop items and leave manure.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| 1 | "plans to be built to minimize the number of rows that need to be created, so group things by feature" | One row per feature; the items live in this plan | 2026-12-30 | chat 2026-12-30 |
| 2 | "cooldown is very slow without food for those who graze, still slow for those that dont. grazing ... is done by cows, sheep, goats, and chickens ... (full text below)" | Feeding and grazing rules in "Feeding and grazing (ruled)" below | 2026-12-30 | AskUserQuestion 2026-12-30 |

## Intake

Source: [scratchpad.md](todo/scratchpad.md), taken in 2026-12-30. The table shortens the wording; the full text is under "Owner notes, verbatim" (cleared from the scratchpad, owner, 2026-12-30).
Premises were checked by reading rows, docs, config and code; nothing was run.

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| animal sleep: chicken nightly behavior to go to non-sky access block and or nest | open | nest rows exist in family Incubation Nests | `mob-and-block-tweaks #22` |
| animals prefer to sleep under roofs/trees; stand/sit w/ closed eyes, occasionally wake and move, 1 wake will wake herd | open | closed eyes need new textures (your source and palette) | `mob-and-block-tweaks #22` |
| animals have a breeding cooldown of days, eating food per day (can/must be fed x times a day to get benefit) shortens the cooldown; animals can only breed when off cooldown | open | "can/must" is two readings | `mob-and-block-tweaks #22` |
| feeding also increases milk production rate, wool regrow rate, chicken egg laying rate | clear | amounts not given | `mob-and-block-tweaks #22` |
| animals can eat many foods, breed with few foods; pigs: breed w/ golden carrot or sweet potato, eat other roots; cows: breed w/ oats; chickens: breen w/ corn kernels | open | other animals not listed; see [breeding_audit.md](breeding_audit.md) | `mob-and-block-tweaks #22` |
| horses can kick the player if they walk behind an untamed horse, unique death message | clear | damage and chance not given | `mob-and-block-tweaks #22` |
| animals that die with poision or wither drop an equal amount of rotten flesh instead of their meat | clear |  | `mob-and-block-tweaks #23` |
| animals killed by other animals for food drop less meat and bones in place of those that dont drop | clear | share not given | `mob-and-block-tweaks #23` |
| monkeys and gorillas throw manure brick | open | existing manure row | `blocks/new #22` |
| horses drop manure slowly, more rapidly when being ridden; large animals drop manure | clear | existing manure row | `blocks/new #22` |
| mooshrooms poop mushrooms and mushroom colonies (planted), turn grasses to podzol and podzol to mycelium | open | whether the block change is from walking or manure is not said | `blocks/new #22` |
| mooblooms poop their flowers on the ground (planted) | clear |  | `blocks/new #22` |
| animals drop manure layers when they are cramped, manure layers have low chance to poision 1 for 15 seconds when walking through, increasing as layers increase | clear | crowding is already in the row; the poison is new | `blocks/new #22` |

## Feeding and grazing (ruled)

Owner, 2026-12-30, row `mob-and-block-tweaks #22`. Verbatim:

```text
cooldown is very slow without food for those who graze, still slow for those that dont. grazing (eating grass blocks, grass or tall grass blocks, or other vegitation blocks, needs an audit, prefer passthrough blocks before floor blocks) is done by cows, sheep, goats, and chickens, with bigger animals requiring more grass blocks and eating more frequently. grazers are animals that produce a byproduct like eggs wool or milk, and the grazing mechanic is built off of vanilla sheep. grazers wont eat more than their graze benifit cap, and eat at random times throughout the day, trying to ensure they try to reach their cap every day. feeding animals fills its graze cap (and prevents it from eating more grass then) and fills its food cap, which speeds up growth/production. it should do this by keeping a nutrition level, or the count of the times fed to daily feeding cap in the last week. the daily feeding cap can be filled once a day and may require several food items to reach, not reaching the cap doesnt add nutrition, hotbar messages for feeding feedback should be implemented, and wthit should show graze cap (grass: x/cap), food cap (food type: x/cap), nutrition (x/7), production rate, current production and others should be wthit info shown. hotbar messages should use the cows name, consider implementing an animal affinity value that requires petting or interacting w/ an animal daily to increase, doensnt decay, shows in wthit, and unlocks the some of the extra wthit info lines. trough feeding counts for feed but doesnt increase affinity, certain affinity levels should add production bonuses. production bonuses can be extra speed, chance for double production on harvest (double egg lay, extra wool), etc. heart and smile dialog icon like stardew should be used for building affinity or just petting at max affinity, petting/feeding counts for affinity but harvesting doesnt
```

## Order

Proposed, not approved.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `mob-and-block-tweaks #23` | agent | no | not run | decisions |
| 2 | `mob-and-block-tweaks #22` | agent | no | not run | decisions |
| 3 | `blocks/new #22`, `largecontent/mod-additions #57` | agent | no | not run | decisions |

## Running changes

- 2026-12-30: plan made from the scratchpad intake; nothing built.

## Owner notes, verbatim

```text
- animals that die with poision or wither drop an equal amount of rotten flesh instead of their meat

- animals killed by other animals for food drop less meat and bones in place of those that dont drop

- animal sleep
    - chicken nightly behavior to go to non-sky access block and or nest
    - animals prefer to sleep under roofs/trees
    - stand/sit w/ closed eyes, occasionally wake and move, 1 wake will wake herd

- shit
    - monkeys and gorillas throw manure brick
    - horses drop manure slowly, more rapidly when being ridden
    - large animals drop manure
    - mooshrooms poop mushrooms and mushroom colonies (planted), turn grasses to podzol and podzol to mycelium
    - mooblooms poop their flowers on the ground (planted)
    - animals drop manure layers when they are cramped, manure layers have low chance to poision 1 for 15 seconds when walking through, increasing as layers increase

- horses can kick the player if they walk behind an untamed horse, unique death message

- food and breeding
    - animals have a breeding cooldown of days, eating food per day (can/must be fed x times a day to get benefit) shortens the cooldown
        - animals can only breed when off cooldown
    - feeding also increases milk production rate, wool regrow rate, chicken egg laying rate
    - animals can eat many foods, breed with few foods
        - pigs: breed w/ golden carrot or sweet potato, eat other roots
        - cows: breed w/ oats
        - chickens: breen w/ corn kernels
```
