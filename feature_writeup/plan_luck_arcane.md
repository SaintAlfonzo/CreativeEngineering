<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Luck and arcane knowledge plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_luck_arcane.md --open`. Open decisions:
[plan_luck_arcane_decisions.md](plan_luck_arcane_decisions.md).

Player progression through chance and magic knowledge. A karma plan already gives luck ([plan_update_karma.md](plan_update_karma.md));
daily variety with luck is `time #9`.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| 1 | "intake the rest and remove when done. prompt me on any other confusions" | Taken in and cleared from the scratchpad | 2026-12-30 | chat 2026-12-30 |
| 2 | "the current player speed/defense/kbresistance screen that engineers gui work was done on, accessible from the main inventory" | The stats widget is the L2 attribute screen (Creative Compat `L2AttributeScreenMixin`); arcane knowledge and elemental defenses go there | 2026-12-30 | AskUserQuestion 2026-12-30 |
| 3 | "integrate botania items into trade, mark as magic update note" | Botania items join the elven trade; belongs to the magic update | 2026-12-30 | AskUserQuestion 2026-12-30 |

## Intake

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| serverwide fluctuating luck is same for every player, small compared to other luck | clear | overlaps the daily luck of `time #9` | `misc-gameplay #29` |
| worn rabbits foot tells luck (hud icon or chat at start of day), rub it for exact value; charms can increase luck | open | no rabbit foot feature found | `misc-gameplay #29` |
| tarot or crystal ball reading for luck and +/- boost, depends on arcane knowledge, easier to read someone elses; endgame tv for luck and weather info | clear |  | `misc-gameplay #29` |
| arcane knowledge: permanant enchantability boost, in stats widget, increased by discoveries, hotbar alert, sound, cap, diminishing return; xp, magic resistance, magic damage | open | no stats widget found in the pack code or docs | `enchanting #12` |
| stat widget should list all elemental defenses; other permanant elemental defense sources? | open | same widget | `enchanting #12` |
| elvin trade w/ botania items | open | Botania is installed; the line does not say what is traded for what | `magic-recipes #3` |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `enchanting #12` | agent | no | not run | decisions |
| 2 | `misc-gameplay #29` | agent | no | not run | decisions |
| 3 | `magic-recipes #3` | agent | no | not run | decisions |

## Running changes

- 2026-12-30: plan made from the scratchpad intake; nothing built.

## Owner notes, verbatim

```text
- luck
    - serverwide fluctuating luck is same for every player, small compared to other luck
    - worn rabbits foot tells luck (needs hud icon, or printed as chat to player at start of day), rub it for readout of exact value
    - charms can increase luck, like rabbits foot
    - 'tarot' or crystal ball reading for luck determination and +/- boost, depends on arcane knowledge, easier to read someone elses tarot than own, reading adds adjustment and displays luck after  
    - endgame tv for luck and weather info

- arcane knowledge
    - permanant enchantability boost
    - in stats widget
    - increased by arcane discoveries
        - fail/succeed to light nether portal
        - entering the end
        - killing ender dragon/wither/warden
        - enchant item or book for the first tim
        - max level enchant from setup
            - other tier reaches
        - botania rituals
    - hotbar alert when achieved, sound fx
    - cap, diminishing return
    - other boosts
        - xp boost
        - magic resistance base stat
        - magic damage increase

- stat widget should list all elemental defenses

- other permanant elemental defense sources?

- elvin trade w/ botania items
```
