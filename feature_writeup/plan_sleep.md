<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Sleep and tiredness plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_sleep.md --open`. Open decisions:
[plan_sleep_decisions.md](plan_sleep_decisions.md). Version and update assignment: later (owner, 2026-12-30).

Rest, insomnia and what it does to the player. Comforts (sleeping bags) is installed. Phantoms already target only insomniacs, and insomnia counts at half speed (`mob-and-block-tweaks #14`).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| 1 | "plans to be built to minimize the number of rows that need to be created, so group things by feature" | One row per feature; the items live in this plan | 2026-12-30 | chat 2026-12-30 |

## Intake

Source: [scratchpad.md](todo/scratchpad.md), taken in 2026-12-30. The table shortens the wording; the full text is under "Owner notes, verbatim" (cleared from the scratchpad, owner, 2026-12-30).
Premises were checked by reading rows, docs, config and code; nothing was run.

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| well rested effect: applies after sleeping in bed, for entire day until night time/evening; applied longer for better/fancy beds?; doesnt apply in sleeping bags; small xp boost, or another small bonus; insomnia buildup offset +1 day/sleep after it wears off | open | the bonus and the bed tiers are not fixed | `misc-gameplay #25` |
| tiredness indicator; increase minimum food required to sprint (indicator on the affected shanks, also the vanilla 3 shank) | clear | numbers not given | `misc-gameplay #25` |
| increase heart level required to heal (grayed out empty hearts for healing disabled, applies to vanilla too) | open | "heart level" read as the food level needed to heal | `misc-gameplay #25` |
| at high levels, slowness and visual effects; phantoms as last stage, only visible to those with insomnia | clear |  | `misc-gameplay #25` |
| naps in beds and sleeping bags dont provide well rested or speed up time but lower insomnia linearly and clear full insomnia in 30s (configurable) | open | what makes a sleep a nap is not said | `misc-gameplay #25` |
| comfort lowers insomnia level temporarily, wont fully lower full stage; coffee lowers insomnia and doesnt wear off, cant lower it to the slept level | clear |  | `misc-gameplay #25` |
| sleepy debuff: different levels, applies all of the sleep debuffs; phantoms disappear when the effect ends; applied by some actions/mobs, some capped (hand crank exertion w/ no hunger, up to visual effects) | open | list of sources not given | `misc-gameplay #25` |
| sleep level is viewed similar to temperature, always displays, an eye at different open/closed positions, needs a place on the hud (preview with every hud icon enabled, also visible in inventory like temp) | clear | mock-up and eye art come first (texture rule) | `misc-gameplay #25` |

## Order

Proposed, not approved.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `misc-gameplay #25` | agent | no | not run | decisions |

## Running changes

- 2026-12-30: plan made from the scratchpad intake; nothing built.

## Owner notes, verbatim

```text
- sleep
    - well rested effect
        - applies after sleeping in bed, for entire day until night time/evening
            - applied longer for better/fancy beds?
        - doesnt apply in sleeping bags
        - small xp boost, or another small bonus
        - insomnia buildup offset that lasts +1 day/sleep after well rested wears off
    - tiredness indicator
    - tiredness effects
        - increase minimum food required to sprint
            - indicator on the affected shanks when sprint prevented? apply to vanilla 3 shank as well
        - increase heart level required to heal
            - indicator of grayed out empty hearts for healing disabled, normal hearts will be rendered for the hearts that will heal from current hunger, applies to vanilla too
        - add high levels, slowness and visual effects
        - phantoms as last stage, only visible to those with insomnia
    - naps in beds and sleeping bags dont provide well rested or speed up time but will lower insomnia linearly and clear full insomnia in 30s (configurable)
    - comfort lowers insomnia level temporarily, wont fully lower full stage
    - coffee lowers insomnia level and doesnt wear off. cant lower insomnia to same level as slept or fully rested
    - sleepy debuff
        - different levels, applies all of the sleep debuffs
        - phantoms disappear when the effect ends, and become invisible
        - applied by some actions/mobs, some capped at certain levels
            - hand crank exertion or other exertion w/ no hunger, up to visual effects
    - sleep level is viewed similar to temperature, always displays, the mock up will be an eye at different open/closed positions, it needs a place on the hud (preview with every hud icon enabled, also visible in inventory like temp)
```
