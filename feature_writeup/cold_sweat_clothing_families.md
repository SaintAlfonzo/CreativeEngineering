<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Temperature: armor and insulation families

**Type:** reference table for the temperature families, from the rework in [plan_cold_sweat.md](plan_cold_sweat.md);
owner rulings of 2026-12-08 (CS-104 to CS-108), readings CS-129 to CS-131, CS-188 and CS-194. Config:
`[temperature.clothing]` in creativeatmosphere-common.toml; the code is in
[creative_elements.md](creative_elements.md). Values marked TBD are not decided.

## 1. Rulings it rests on (owner, 2026-12-08)

- Level effects are permanent, not removable by milk, shown by the pack's own HUD icon and inventory widget (hover lists
  what affects temperature). The old effect is removed before the new one is applied; 5 s cooldown between swaps, changes
  inside it queue one evaluation after it. Any reload, join, respawn, gamemode switch and death re-evaluate; a safety
  check runs once a minute. The body value is saved across sessions.
- `/effect give` of a level effect also sets the body temperature to the middle of that level.
- Warmed and Chilled (CS-137, CS-195; they replace Cold Sweat's Warmth and Frigidness): level I from food adds 15
  (up to 65) or takes 15 (down to 35) since 2026-12-26 (`temperature #174`), level II from a Hearth, Boiler or Icebox
  shifts 2.5 levels, capped at warm and chilly respectively. The soul sprout is not an effect: it moves the body 10 points toward warm's
  middle over 15 seconds (`[temperature.food] soulSproutSeconds`).
- (Replaced: drift is constant, see section 2b.)

## 2. Temperature types

| Type | Meaning |
|---|---|
| none | no effect; the tooltip says so |
| flat | adds or subtracts a fixed number of degrees; optional cap (a level it cannot push past) and optional condition ("while warmer than y") |
| pull | pulls the body target toward a value from both sides, never past it |
| conduct | changes how much of a source reaches the body (not the drift rate) |

## 2b. Notes on armor values (owner, 2026-12-08)

- The drift rate toward the surroundings is constant. Armor and insulation never change it; they change the target
  temperature only. This replaces the piece-count drift factors (plain 0.75, metal 1.0 indoors) of the CS-107 answer.
- All values are for a full set, in temperature levels. Fire and burning drive the body to burning very quickly, lava
  extremely quickly, and freezing is reached fast but slower than fire.
- A piece's value is its share of the set. The resource-to-defense correlation of armor is much shallower for
  temperature: values are balanced, not tiered by material.
- Order of calculation (owner, 2026-12-08): the surroundings temperature (environment, season, time, wetness) is worked
  out first. Armor is a later step that reads that value and cannot change anything before it. Each armor family acts
  only while the incoming value is inside its range; outside it the armor step is skipped (wooden armor does nothing in
  a burning place). A result that would pass the family's cap is clamped, in the armor step only.
- Untagged armor (not in a family) has no effect; hats with no theme never do, but their tooltip says so (owner, 2026-12-08). An audit of the 77 sets in
  `kubejs/exported/gear/armor_sets.csv` leaves no set untagged under the families below (vanilla, Cold Sweat and
  Create diving pieces are placed by hand; a live check against all armor items is still to do).
- Calculation order, outside in: environment, blocks, armor, insulation, effects (Warmed, Chilled), foods. Insulation
  is a second armor layer after the outer armor; the layers do not commute, so hoglin armor with chameleon-class
  insulation differs from the reverse. Fire immunity (echo and felsic armor) keeps the body from rising past warm.
- Dragon is its own family (temperature immune). The chameleon items are dropped from the families and need a new
  name and texture (section 4).
- Single items that are not part of a set (sombrero, flying fish, emu leggings and similar) give higher values to make
  up for it, so combining several singles beats a decent set.

## 3. Families

"Armor" is wearable; "insulation" is an item that adds temperature effect to other things (sewn, carried or placed).
Rates are TBD unless a number is given. Members are last.

| Family | Armor | Type | Change | Cap | Special rules | Members |
|---|---|---|---|---|---|---|
| metal | yes | flat | -1 level (full set) | applies from mid-hot down to almost freezing | radiant heat from lava and fire reflected: x0.35 on that heat | iron, chainmail, gold, copper (vanilla, Create, everythingcopper, copper diving), IE steel, IE faraday, compressed iron, IA steampunk, heavy and warrior, create_dd miner, creategbd beam reactor, powergrid zinc, creategoggles variants of these |
| netherite | yes | pull | +2 levels below comfortable, -2 above (full set) | stops at comfortable |  | vanilla and Create netherite, netherite diving helmet, boots and backtank, goggles |
| epic | yes | pull | +3 levels below comfortable, -3 above (full set) | stops at comfortable | echo and felsic: Fire Resistance applied (fire immunity stops body heat rising past warm) | Botania manasteel, terrasteel, elementium, manaweave, echo, felsic, PneumaticCraft suits |
| dragon | yes | immune | full set immune to temperature; tooltip says "immune to temperature" | immune | none | dragonloot dragon |
| bone | yes | flat | -0.5 level (full set) | none | slightly cool | IA bone, IA wither |
| diamond | yes | flat | -2 levels (full set) | applies from mid-hot down to the edge of frozen |  | vanilla diamond, creategoggles diamond |
| prismarine | yes | reduce | no temperature change of its own | reduces the effect of water and rain by 25/50/75/100% (1 to 4 pieces) | water and rain interactions | IA prismarine |
| wooden | yes | pull | +0.5 level starting at the cold edge of chilly, -0.5 starting at the hot edge of warm (full set) | stops at comfortable |  | IA wooden, wardrobe broken barrel |
| cardboard | yes | none | none | none | tooltip says it has no temperature effect | dustrial cardboard |
| slime | yes | flat | +1 level from mid-cold; +1 at mid-comfortable easing in 5 steps to +2 at the hot edge of warm, +2 beyond (full set) | up to the edge of hot, never burning |  | IA slime, create sticky boots |
| comfortable (CS-194) | yes | pull | 1 level toward comfortable from below and above (full set) | stops at comfortable's middle | no slower drift (not warming clothing) | Wardrobe leather, brewing and fishing aprons (CS-188), Simple Hats explorer hat, fez, fishing hat, bandana, dyeable bandana (CS-186) |
| warm_chilly (was clothes_chilly, `temperature #106`) | yes | flat | +1.5 levels (full set) | up to the hot edge of warm |  | leather (vanilla, creategoggles, top hat, backtank; again since CS-194), Vinery apron, leggings and boots (CS-129), chef's hats (CS-167), IA robe, IA divine, IE earmuffs, other temperate clothing |
| warm_cold (was clothing_cold) | yes | flat | +2.5 levels (full set) | up to the burning edge of hot (never burning from clothes alone) |  | wardrobe snowy, snowy hood, taiga, wool vest, Cold Sweat goat fur set, AM froststalker, moose, snow fox hat, AM frontier cap (raccoon) |
| cool (was clothing_warm) | yes | flat | cools 1.5 levels (full set) | down to the cold edge of chilly | cools in any place, more the hotter it is; below comfortable's middle half as much (`clothingWarmBelow`); Wardrobe aprons are comfortable equipment, not cool | wardrobe desert, jungle, savanna, AM sombrero, kimono, roadrunner, flying fish, AM emu leggings, Cold Sweat hoglin set |
| sun_hat (CS-186) | yes | flat | cools 1.5 levels (full set) | down to comfortable's middle | cools in heat only, never below comfortable's middle | Simple Hats sombrero, cowboy hat, dyeable cowboy hat, palm tree hat, farmer brim; Hearth and Harvest's and Wardrobe's farmer's hat (also in the desert villager hat pool) |
| shell | yes | flat | -0.5 level (full set) | none | slightly cool | vanilla turtle, creategoggles turtle, shulker shell, AM centipede, crocodile, rocky roller, spiked turtle shell |
| hats | yes | none | none | none | tooltip says it has no temperature effect (like cardboard), unless the hat has a cold or warm theme (then warm_cold or cool) or is a sun hat or comfortable hat (above) | wardrobe hats, AM fedora, novelty hat, conductor caps, propeller hat, canned beanie, floralench flowers |
| elytra | yes | none | none | none | tooltip says it has no temperature effect, like cardboard | vanilla elytra, AM tarantula hawk elytra, custom elytra |
| insulation: sewn | no | pull | one kind per piece, set bonus by kind in section 3d, split 25% per piece | toward comfortable's middle, never past it | Cold Sweat sewing table opens the pack's menu (section 3c); second armor layer, applied after the outer armor; the items of a kind are the tag `creativeatmosphere:insulation/<kind>` | section 3d |
| insulation: carried | no | TBD | TBD | TBD | Cold Sweat curio list is empty by default; Create backtanks and diving gear are armor-side | curios (Botania ice pendant today only freezes less), insulated minecart |
| Warmed and Chilled (`temperature #102`, CS-137) | no | flat, capped | I 15 points (food; up to 65, down to 35), II 2.5 levels (Boiler and pipes; a Hearth, Boiler or Icebox in a closed room moves the room itself instead, creative_atmosphere.md section 3) | warm for Warmed, chilly for Chilled | applied after armor and insulation, with other effects and foods | meals, Hearth, Boiler, Icebox; Cold Sweat's Warmth and Frigidness are not used |

## 3b. Sewing

- No sewing recipes: the sewing table (2 wool over 2 planks, twice) is a menu, section 3c. Each worn-armor piece takes
  one insulation kind in its insulation slot (head, chest, legs, feet). The built-in points of Cold Sweat's sets are not
  used (CS-114): the goat fur and hoglin sets are warm_cold and cool armor, the Thermoweave set is epic.
- Chameleon items are renamed Thermoweave (fiber, helmet, chestplate, leggings, boots), ids stay `cold_sweat:chameleon_*`;
  no chameleon spawns (`temperature #61`, `#62`). Preview: [sheet.png](todo/chameleon/sheet.png), left to right molt,
  helmet, chestplate, leggings, boots.

## 3c. Insulation rework (owner, 2026-12-08, draft)

- Name: the chameleon items become Thermoweave (suit, fiber); ids stay.
- Insulation on a piece is a kind, not a number: none, wool, thermoweave and so on (no 1 to 6 points). It occupies the
  piece's insulation slot, and every insulated piece gives the same temperature bonus.
- Each insulation kind has its own bonus; the helmet, chestplate, leggings and boots of that kind each contribute 25% of
  the set's bonus (same as the clothing table's quarter shares).
- Cost in insulation items, same for every kind including dragon scales: helmet 2, leggings 2, boots 2, chestplate 4.
  Dragon armor cannot be insulated; a piece insulated with dragon scales is temperature immune.
- Table flow (like an enchanted tool on an anvil): the armor stays in the top-left slot; enough insulation in the
  bottom-left slot shows the insulated version in the right (result) slot, which can be hovered before taking it. An
  insulated piece put into the right slot, then taking the armor or the insulation out on the left, converts it back and
  leaves both components, no losses. No new slot, so no new texture (owner, 2026-12-08).
- Built 2026-12-11 (rows `temperature #55`, `#56`; defaults CS-132 to CS-134): the kinds below are the config list
  `[temperature.clothing] insulationKinds` in creativeatmosphere-common.toml; Cold Sweat's table block opens the pack's
  menu on its own background. Since 2026-12-13 (CS-133) the items of each kind are the item tag `creativeatmosphere:insulation/<kind>`
  (`temperature_tags.js`, dict keys `i.t_insulation_<kind>`); the config line keeps side, set bonus, own-material armor
  and the return item.
- Ratio rule (CS-188, CS-194, plan 11.15): warm and cool clothing are at least 1.5 times comfortable equipment's pull
  from one side: comfortable 1.0, warm_chilly 1.5 (leather among them), warm_cold 2.5, cool 1.5 levels for a full set.

### 3d. Insulation kinds, current and proposed

Each kind pulls toward comfortable from one side (cold insulation from below, heat insulation from above) by the set
bonus in levels, never past comfortable, split 25% per piece (chestplate takes 4 items, others 2). Rule: a piece made
of an insulation material cannot be insulated with it (leather armor with leather, a goat fur piece with goat fur, a
hoglin piece with hoglin hide, a Thermoweave piece with Thermoweave fiber, and so on).

Order is a gradient from hot to cold: heat insulation strongest first, then both sides, then cold insulation weakest
first, so the set bonus falls and rises along the list.

**Confirmed, special insulations** (owner, 2026-12-09): they act on both sides or on every side.

| Kind | Item | Side | Set bonus | Notes |
|---|---|---|---|---|
| leather | leather | both | 0.5 each side | |
| Thermoweave fiber | cold_sweat chameleon molt, renamed | both (adaptive) | 2.0 | mid to late game |
| manaweave cloth | botania:manaweave_cloth | both (as Thermoweave) | 2.0 | behaves as Thermoweave |
| canvas | Farmer's Delight | both (as leather) | 0.5 each side | behaves as leather |
| hemp fiber | immersiveengineering | both (as leather) | 0.5 each side | behaves as leather |
| dragon scales | dragonloot dragon scale | all | temperature immune | very expensive |

**Confirmed, simple insulations** (owner, 2026-12-08 and 2026-12-09): one side. Heat insulation strongest first, then
cold insulation weakest first.

| Kind | Item | Side | Set bonus | Notes |
|---|---|---|---|---|
| plastic | pneumaticcraft:plastic | heat | 1.75 | industrial |
| hoglin hide | nethersdelight hoglin hide | heat | 1.5 | |
| silk | wardrobe silk | heat | 1.5 | review the recipe |
| kangaroo hide | Alex's Mobs | heat | 1.25 | |
| shed snake skin | Alex's Mobs | heat | 1.25 | |
| ocelot skin | wardrobe | heat | 1.0 | |
| phantom membrane | Minecraft | heat | 1.0 | |
| cotton boll | Rustic Delight | heat | 1.0 | moved from cold 1.0 (CS-115) |
| rabbit hide | rabbit hide | heat | 0.75 | |
| clouds | cloudstorage:cloud | heat | 0.5 | owner wrote "warm", read as heat |
| dead bush | minecraft:dead_bush | heat | 0.25 | owner wrote "warm", read as heat |
| bark | Immersive Weathering bark tag | cold | 0.25 | |
| paper | minecraft paper | cold | 0.25 | |
| wool | any wool | cold | 0.75 | |
| feathers | any feather (vanilla, emu, roadrunner) | cold | 0.75 | 2 (4 for a chestplate) of the same feather type to sew; unsewing returns feather fluff (candidate item `create_crush_everything:feather_fluff`), never the specific feather (CS-113), and fluff re-insulates |
| fox hide | wardrobe | cold | 1.0 | |
| goat fur | Cold Sweat goat fur | cold | 1.25 | |
| snow fox hide | wardrobe | cold | 1.25 | |
| bison fur | Alex's Mobs | cold | 1.5 | |
| bear fur | Alex's Mobs | cold | 1.5 | was 1.75 |
| ravager hide | Quark | cold | 1.75 | moved from heat 1.75 (CS-115) |
| rubber | create_dd:rubber | cold | 1.75 | was heat 1.75 |

Dropped: Project Red woven cloth, IE hemp fabric, and the magic and fantasy proposals.

Not proposed (poor insulators): string, mana string, spell cloth, flax, fiberboard.

Dropped (CS-114): built-in points of the sets. Formerly: existing insulating armor (built-in points, not sewn): goat fur set cold 10/14/12/10 (1.84 levels), hoglin set heat
10/14/12/10 (1.84), chameleon set adaptive 10/14/12/10; under the rework these are armor of the warm_cold,
cool and epic families, plus the second-layer insulation above.

### 3e. JEI sewing table tab (note, owner, 2026-12-09)

Add a JEI category for the sewing table: for each insulation kind it shows the armor piece, the insulation items it
takes (2, or 4 for a chestplate), the insulated result, and the set bonus with its side (heat, cold, both). It also
shows the self-insulation rule (a piece made of a material cannot take it), feather fluff returned when feathers are
unsewn, and that dragon armor cannot be insulated. Built 2026-12-11 (row `temperature #51`): one page per kind and slot.

## 4. Not assigned (missed or unclear)

- Nothing open from the armor list. Hats not named are hats (none): AM novelty hat, conductor caps, propeller hat,
  canned beanie. Powergrid zinc is metal.
- Foods and Hearth, Boiler and Icebox fuels stay as in the plan (section 2.13).

- Thermoweave items keep the old chameleon art until the owner supplies a texture from their source and palette.

## 5. Tooltips

Every armor, insulation item and food with an effect gets a line. Exact form (default):
`[+x deg]`, `[-x deg]`, `[-x deg while warmer than y deg]`, `[x deg toward y deg]`. Simple form:
`[lowers body temp]`, `[raises body temp]`, `[keeps body temp comfortable]`. A server option picks the form
(`[temperature.clothing] tooltipStyle` = `exact` or `simple`). Cardboard, elytra and hats with no theme show a line saying they have no temperature effect.
Since 2026-12-13 (CS-135, `temperature #57`): a Felsic piece reads `[25% less cold below <chilly's cold edge>]` (per
piece); an insulated piece reads "Insulated with X" with its effect on an indented line under it; comfortable equipment
(CS-194) reads its pull `[x toward <comfortable's middle>]`.

## 6. Open

Carried insulation values (section 3 table, TBD) and the Thermoweave texture (section 4).
