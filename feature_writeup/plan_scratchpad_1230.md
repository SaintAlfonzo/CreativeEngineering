<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratchpad singles plan (2026-12-30)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_scratchpad_1230.md --open`. Open decisions:
[plan_scratchpad_1230_decisions.md](plan_scratchpad_1230_decisions.md). Version and update assignment: later (owner, 2026-12-30).

The notes that do not form a larger feature, grouped into five rows, plus logs on rows that already cover a note.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| 1 | "plans to be built to minimize the number of rows that need to be created, so group things by feature" | One row per feature; the items live in this plan | 2026-12-30 | chat 2026-12-30 |
| 2 | "steel cauldron holds more than iron, new level indicators, storage only" | Steel cauldron: more capacity than iron, its own level indicators, storage only (no cooking or other use) | 2026-12-30 | chat 2026-12-30 |
| 3 | "rivers at varying heights, investigate many mods (many exist)" | Research rivers at varying heights and compare many river mods (`biomes #35`) | 2026-12-30 | AskUserQuestion 2026-12-30 |
| 4 | "bounce and stick. slime and jello bounce (and slow), honey and jam stick (and slow heavily). generally, these families follow slime and honey, but with tweaks" | Two tiers: bounce (slime, jello; slows) and stick (honey, jam; slows heavily), following slime and honey with tweaks | 2026-12-30 | AskUserQuestion 2026-12-30 |
| 5 | "make full block, add sinking like the rest of block runner, ivestigate other non full blocks that sink like that" | Honey becomes a full block and sinks as other BlockRunner blocks do; investigate other non-full blocks that sink that way | 2026-12-30 | AskUserQuestion 2026-12-30 |
| 6 | ""finalized worldgen and structure placement is requried before 1.4.0" -> All, plus structures" | Version 1.4.0 on continents, rivers, dunes and world bounds; open structure-placement rows are listed for confirmation | 2026-12-30 | AskUserQuestion 2026-12-30 |
| 7 | "all worldgen work should be complete before 1.4.0. structures and other features on a biome/landtype map should be used to evaluate frequencies and spacing" | All worldgen work is done before 1.4.0; structure and feature frequency and spacing are judged on a biome and landform map (`performance-and-server #75`) | 2026-12-30 | AskUserQuestion 2026-12-30 |

## Intake

Source: [scratchpad.md](todo/scratchpad.md), taken in 2026-12-30. The table shortens the wording; the full text is under "Owner notes, verbatim" (cleared from the scratchpad, owner, 2026-12-30).
Premises were checked by reading rows, docs, config and code; nothing was run.

| Item (owner's words) | Class | Finding | Row |
|---|---|---|---|
| slime jar/bucket: serve same purpose, can transfer a slime between a bucket and jar | clear |  | `misc-gameplay #27` |
| slime jar can fit in curios info slot that renders compass on the hotbar, bucket cant. add altimeter and clock in slot too, investigate other informational items, ideally if they change sprite | clear | the Compass slot and its HUD exist ([curios_slots.md](curios_slots.md) 4) | `misc-gameplay #27` |
| slime enemies apply sticky of slime/magma cream with sticky color | open | sticky fluid effects exist (`temperature #74`) | `misc-gameplay #27` |
| need a magma cream block, try honey and slime block recolors with different versions of the magma cream sprite as source palette | clear | no such block; palette by your tools, you pick the version | `misc-gameplay #27` |
| water flows through partial blocks like fence and gates, similar to original update aquatic waterlogging snapshot behavior | open | performance and farm effects unknown | `misc-gameplay #28` |
| soaping (through wet sponge next to soap) is a create fan recipe | premise | already built for fans and Supplementaries bellows (`dyeing #10`, Testing); left: a JEI page | `dyeing #12` |
| bellows as simplified slower create fan, can soap items and blocks in front of it, smokes/washs/soaps/freezes but doesnt smelt/blast/superheat, 1 item at a time; jei page parity, ponder scene | premise | the bellows is Supplementaries'; soaping already works with it | `dyeing #12` |
| washing and dyeing containers/storage blocks item retention audits | clear | one sack dye loss fixed (`items/storage-and-item-loss #2`); the full audit is not done | `dyeing #12` |
| cook any soup or stew in a cauldron | open | heat source and serving not said | `cooking-recipes #3` |
| no canned bell pepper medleys, stuffed bell peppers | open | canned stuffed peppers are already removed (`canning #23`); three canned bell pepper medley ids still exist | `cooking-recipes #3` |
| corn and ethanol: uses corn mash, highly efficient and great yield; increase ethanol uses and demand in pack | open |  | `cooking-recipes #3` |
| stem tooltips while wearing goggles: existing, physical properties of materials and stem jokes; vacuum tube, ic functionality and history | open | goggle-gated WTHIT tips exist (`wthit #18`) | `tooltips #46` |
| electron tube: a primative charge cell that functions similar to a vacuum tube. rename to redstone tube? | open | tube tags are `engineering/sawmill-and-components #11` | `tooltips #46` |
| 3x random tips on front page of book of tips on every open | clear | Book of Tips is a generated Patchouli book (`tooltips #29`); Patchouli pages are static, so this needs code | `tooltips #46` |
| rename flint and steel to fire striker, keep flint and steel as jei lookup key | clear |  | `tooltips #46` |
| cranberry/frogspawn texture on floating cranberries | clear (existing row) | your 2026-12-27 spec in `crops #72` covers it | `crops #72` |
| mud fluid: slow moving like lava; half hitbox, only submerged to knees | clear (existing row) | new details logged | `temperature #172` |
| finish tipsy and intoxicated merge | open (existing row) |  | `effects #35` |
| blockrunner audit after much time and other pack changes, check family rules and have audit of family compliance | clear (existing row) | logged as a later pass | `gameplay/blockrunner #2` |
| steel cauldron holds more than iron, same level indicators for 2/4/6 | open | no steel cauldron found in the dumps or code, so it reads as a new block | `cooking-recipes #3` |
| sticky bouncy block unify: 2 tiers, walk speed, bounce vs slide slime vs honey, jello and jam; fix honey block size | open | jello and jam review is `blockrunner #46`; jello stays bouncy (`gameplay/blockrunner #9`) | `blockrunner #47` |
| sticky state, bounce doesnt apply sticky; redo bouncy block bouncing: .75x until low, then 1/2, 1/4, 1/8, done; no tiny bounces | clear | sticky fluid effects exist (`temperature #74`) | `blockrunner #47` |
| sticky note mod: donor mod?; in starter kit; check crafting | clear | yes, a donor: Creative Labels takes its art from Sticky It!, gameplay off ([sticky_notes.md](sticky_notes.md)) | `creative-labels #1` |
| mining dimensions as featureless single biomes, not floating islands: wood/dirt/stone mining | open | no mining dimension row or mod found | `biomes #37` |
| amplified terrain in a single biome or dimension? amplified end terrain after certain radius? | open | investigation | `biomes #37` |
| better river placement? geolithic streams or something? check ingame, research options for y variable river placement | open | river placement work is `biomes #35` ([plan_continents.md](plan_continents.md)); height-varying rivers are new | `biomes #35` |
| finalized worldgen and structure placement is requried before 1.4.0 | open | a release requirement; which rows carry it is not set | none |

## Order

Proposed, not approved.

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `misc-gameplay #27` | agent | no | not run | decisions |
| 2 | `dyeing #12` | agent | no | not run | decisions |
| 3 | `cooking-recipes #3` | agent | no | not run | decisions |
| 4 | `tooltips #46` | agent | no | not run | decisions |
| 5 | `misc-gameplay #28` | agent | no | not run | decisions |
| 6 | `blockrunner #47` | agent | no | not run | decisions |
| 7 | `creative-labels #1` | agent | no | not run | decisions |
| 8 | `biomes #37` | agent | no | not run | decisions |

## Running changes

- 2026-12-30: plan made from the scratchpad intake; nothing built.
- 2026-12-30: owner rulings recorded (table above).

## Owner notes, verbatim

```text
- slime jar/bucket
    - serve same purpose, can transfer a slime between a bucket and jar
    - slime jar can fit in curios info slot that renders compass on the hotbar, bucket cant. add altimeter and clock in slot too, investigate other informational items that could fit, idealy if they change sprite

- slime enemies apply sticky of slime/magma cream with sticky color

- need a magma cream block, try honey and slime block recolors with different versions of the magma cream sprite as source palette

- water flows through partial blocks like fence and gates, similar to original update aquatic waterlogging snapshot behavior

- soaping (through wet sponge next to soap) is a create fan recipe

- bellows as simplified slower create fan, can soap items and blocks in front of it, smokes/washs/soaps/freezes but doesnt smelt/blast/superheat, processes 1 item at a time
    - jei page parity, ponder scene

- washing and dyeing containers/storage blocks item retention audits

- rename flint and steel to fire striker, keep flint and steel and jei lookup key

- cook any soup or stew in a cauldron

- stem tooltips while wearing goggles
    - existing, physical properties of materials and stem jokes
    - vacuum tube, ic functionality and history
    - electron tube: a primative charge cell that functions similar to a vacuum tube. rename to redstone tube?

- cranberry/frogspawn texture on floating cranberries

- 3x random tips on front page of book of tips on every open

- blockrunner audit after much time and other pack changes, check family rules and have audit of family compliance

- mud fluid
    - slow moving like lava
    - half hitbox, so 1 mud fluid block can only be submerged to knees 1/2 a block

- no canned bell pepper medleys, stuffed bell peppers

- finish tipsy and intoxicated merge

- corn and ethanol
    - uses corn mash, highly efficient and great yield
    - increase ethanol uses and demand in pack

- steel cauldron holds more than iron, same level indicators for 2/4/6
- steel cauldron holds more than iron, new level indicators, storage only (later wording)

- better river placement?
    - geolithic streams or something?
    - check ingame, research options for y variable river placement

- finalized worldgen and structure placement is requried before 1.4.0

- sticky bouncy block unify
    - 2 tiers, walk speed, bounce vs slide slime vs honey, jello and jam
    - fix honey block size
    - sticky state, bounce doesnt apply sticky
    - redo bouncy block bouncing
        - do .75x until at low numbers, cut off at 1/2then1/4then1/8thendone
        - no tiny bounces

- mining dimensions as featureless single biomes, not floating islands
    - wood/dirt/stone mining

- amplified terrain in a single biome or dimension? amplified end terrain after certain radius?

- sticky note mod
    - donor mod?
    - in starter kit
    - check crafting
```
