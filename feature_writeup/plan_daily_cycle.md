<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Daily progression plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_daily_cycle.md --open`. Open decisions:
[plan_daily_cycle_decisions.md](plan_daily_cycle_decisions.md). Version and update assignment: later (owner, 2026-12-30).

"day linked mechanics, 'stardew' progression": things that advance once a day, a calendar to see them, and growth that spreads over days.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| 1 | "plans to be built to minimize the number of rows that need to be created, so group things by feature" | One row per feature; the items live in this plan | 2026-12-30 | chat 2026-12-30 |
| 2 | "magic fertilizer is the only bonemeal that can bypass the day application limit" | One application a day; only the magic fertilizer ("magic bonemeal") is exempt. Replaces "bone meal still unlimited" (`farming/crops #5`) | 2026-12-30 | chat 2026-12-30 |
| 3 | "additional uses of bonemeal are prevented to prevent overuse and a hud message is shown with a 10 second cooldowb" | A further use is blocked and shows a HUD message, at most once per 10 s (agent reading of the cooldown) | 2026-12-30 | chat 2026-12-30 |
| 4 | "watering can should accept any fertilizer and apply that fertilizer and water to the crop for the day when watered (different fertilizers do different things)" | The watering can takes any fertilizer; watering applies it and the watered state for that day; each fertilizer has its own effect | 2026-12-30 | chat 2026-12-30 |
| 5 | "calendar always shows 28 day months, month label is set to 1/4 or 2/4 etc for frozen and arid biomes, wet dry have a 3/1 split (correct?) so month should show as wet/dry and the other would show as wet or dry 1/3, 2/3, 3/3. 1.4.1+" | Always 28 day months; frozen and arid months are labeled 1/4 to 4/4; wet and dry labels wait on the split question (the pack has no 3/1 split); 1.4.1+ | 2026-12-30 | AskUserQuestion 2026-12-30 |
| 6 | "Dry 1/2, Wet 1/2" | Wet and dry month labels are Dry 1/2, 2/2 and Wet 1/2, 2/2 | 2026-12-30 | AskUserQuestion 2026-12-30 |

## Intake

Source: [scratchpad.md](todo/scratchpad.md), taken in 2026-12-30. The table shortens the wording; the full text is under "Owner notes, verbatim" (cleared from the scratchpad, owner, 2026-12-30).
Premises were checked by reading rows, docs, config and code; nothing was run.

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| add interactable widget screen for calendar item: render 28 days | clear | a calendar item exists in the Calendar part of Creative Atmosphere | `time #9` |
| allow players to set repeating reminders, on days of the week or number of days; event reminders on serrver | open | who creates server events is not said | `time #9` |
| single growth step at dawn: cheese production and aging; brewing and alcohol aging; fruit tree; cow milk tank refill; salt lick wear; crop growth; animal breeding cooldowns | open | kegs run on in-game time per CS-142 and wine already ages per day | `time #8` |
| growth % value is stored with crop and stage reflects to update it after certain milestones; this allows more granular growth behavior | clear |  | `time #8` |
| variety per day: trades changing, server events/sales cycling; weather (rain/thunder/clear all day); daily luck variation | open | a daily temperature fluctuation exists already | `time #9` |
| bonemeal a crop once per day to give it a growth boost that night, emits particles when bonemealed and shows in wthit, never instanly grows crops. applies to all fertilizers, some are better than others | conflict | `farming/crops #5` records "bone meal still unlimited"; this replaces it | `time #8` |
| watering can gives watered state to crops each day: boosts temperate and cold; very small boost warm wet; avoids small penalty warm dry; avoids large penalty arid; large penalty frozen or winter; fertilizing watering can waters and fertilizes at the same time | premise | the can exists with water and fertilizer levels and applies bone meal to an area (`farming/crops #8`, [hearth_and_harvest.md](hearth_and_harvest.md)) | `time #8` |
| shorten days down again to compensate, still longer than vanilla | open | now 45 min day + 15 min night by config; vanilla is 20 min | `time #8` |
| weather totems | open | one line | `time #8` |
| magic bonemeal, behaves as vanilla bonemeal without limits | open | recipe and tier not given | `time #8` |
| other stardew mechanics: bundles as quests, wares delivery bundle mechanic | open |  | `time #9` |
| moss growing on trees: can be tied to daily growth | clear |  | `misc-gameplay #24` |
| mushroooms, mushroom colonies, and moss growing on stumps on grass near other mushrooms/moss/greenery | clear |  | `misc-gameplay #24` |
| algae? lily pad-like block that spawns on swamp water and spreads out into a max patch size? check if other mods add anything similar, at least a texture/model | open | no algae or duckweed row; other mods not yet checked | `misc-gameplay #24` |
| calendar item: 28 day 4 week render; server events and player set repeating reminders with item texture icons; no scrolling seasons; custom for dry/wet/frozen/arid -x/2 or x/4 | open | same screen as the earlier calendar note; "x/2 or x/4" not understood | `time #9` |

## Order

Proposed, not approved.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `time #8` | agent | no | not run | decisions |
| 2 | `time #9` | agent | no | not run | decisions |
| 3 | `misc-gameplay #24` | agent | no | not run | decisions |

## Notes

Animal breeding cooldowns are ruled in [plan_animals.md](plan_animals.md) and tick here. The cranberry note is already `crops #72`.

## Running changes

- 2026-12-30: plan made from the scratchpad intake; nothing built.
- 2026-12-30: owner rulings recorded (table above).

## Owner notes, verbatim

```text
- algae? lily pad-like block that spawns on swamp water and spreads out into a max patch size? check if other mods add anything similar, at least a texture/model

- day linked mechanics, 'stardew' progression
    - add interactable widget screen for calendar item
        - render 28 days
        - allow players to set repeating reminders, on days of the week or number of days
        - event reminders on serrver
    - potential features tied to days passing
        - single growth step at dawn
            - cheese production and aging
            - brewing and alcohol aging
            - fruit tree 
            - cow milk tank refill
            - salt lick wear
            - crop growth
                - growth % value is stored with crop and stage reflects to update it after certain milestones
                - this allows more granular growth behavior
            - animal breeding cooldowns
        - variety per day
            - trades changing, server events/sales cycling
            - weather (rain/thunder/clear all day)
            - daily luck variation
        - new restrictions and features
            - bonemeal a crop once per day to give it a growth boost that night, emits particles when bonemealed and shows in wthit, never instanly grows crops. applies to all fertilizers, some are better than others
            - watering can gives watered state to crops each day
                - boosts growth in temperate and cold
                - provides a very small boost in warm wet biomes
                - avoids a small growth penalty in warm dry
                - avoids a large penalty in arid
                - provides a large penalty in frozen or winter 
                - fertilizing watering can waters and fertilizes crops at the same time
            - shorten days down again to compensate, still longer than vanilla
            - weather totems
    - other notes
        - magic bonemeal, behaves as vanilla bonemeal without limits

- other stardew mechanics
    - bundles as quests, wares delivery bundle mechanic
    - moss growing on trees
        - can be tied to daily growth
    - mushroooms, mushroom colonies, and moss growing on stumps on grass near other mushrooms/moss/greenery

- calendar item
    - 28 day 4 week render
    - server events and player set repeating reminders with item texture icons 
    - no scrolling seasons
    - custom for dry/wet/frozen/arid
        -x/2 or x/4
```
