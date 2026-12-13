<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Orchestration 2026-12-11: owner answers and open items

**Type:** running record of the owner prompt pass (2026-12-11 to 2026-12-12) over the hand-over section of
[orchestration_2026-12-11.md](orchestration_2026-12-11.md). Section 1 lists the answers; section 2 lists the new work
they asked for, which goes to intake (skill `intake`) for rows; section 3 lists the items not yet asked. Section 1 is
moved into [plan_cold_sweat.md](../plan_cold_sweat.md) 11.x as rulings and has left the decisions doc (2026-12-12).

## 1. Answers (owner, 2026-12-11 / 2026-12-12)

Moved to plan 11.x (2026-12-12): CS-123 -> 11.1; CS-125, CS-130, CS-139, CS-140, CS-141 -> 11.2; CS-142 -> 11.3; CS-121,
CS-150, CS-144 to CS-149, CS-163, CS-164 -> 11.4; CS-151 to CS-153, CS-159 -> 11.5; CS-168, CS-171, CS-172 -> 11.6;
CS-122, CS-124, CS-126 to CS-128, CS-138, CS-157, CS-158, CS-160 to CS-162, CS-170, CS-174 -> 11.7; CS-129 to CS-137,
CS-165 to CS-167, CS-169, CS-173 -> 11.9. Rows are logged and set Planned where code changes; the table below is the
record of the owner's answers.

"As built" = the agent default in the decisions doc stays; no code change. Ids refer to
[plan_cold_sweat_decisions.md](../plan_cold_sweat_decisions.md).

### 1.1 Kept as built (no change)

CS-122, CS-125, CS-126, CS-127, CS-130, CS-132 (a dragon-scale-sewn piece counts as one dragon piece), CS-134,
CS-143, CS-146, CS-147, CS-148, CS-149, CS-151, CS-152, CS-165 (cooling stops at the comfortable middle).

### 1.2 Changed (product changes)

| Id | Row | Answer |
|---|---|---|
| CS-121, CS-150 | `temperature #80` | Every robe and armor piece is dyed to match that part of the mob (evoker and illusioner robes too). Some magic humanoids, naturally spawning clerics among them, can spawn with the upgraded robes. |
| CS-123 | `temperature #42` | Sleep is refused only at freezing or burning (hot and cold may sleep). |
| CS-124 | `corpses #11` | Cold equipment warm piece list becomes a curated item tag (via the tag helper). |
| CS-128 | `biomes #23` | Deeper snowfields: centers 8 to 16 layers. |
| CS-129 | `temperature #54`, `#70` | Each dragon piece gives 25% temperature immunity: distance from comfortable x0.75, 0.5, 0.25, 0 for 1 to 4 pieces. Rest as built. |
| CS-131 | `temperature #54` | Vinery apron, leggings and boots act as leather. Drop `create_dd:visor_helmet` from the pack. Rest as built. |
| CS-133 | `temperature #55`, `#56` | Insulation kinds move from the config list to item tags per kind (tag helper). |
| CS-135 | `temperature #57` | Felsic works per piece (no full-set-only line), tooltip wording like the other families. Insulated armor shows "Insulated with X" with the effect on a new indented line. Every armor piece with a temperature effect says so in its tooltip. |
| CS-136 | `temperature #52` | The swap cooldown also holds the event evaluations (join, respawn, gamemode, `/reload`). Body drift once every 3 s at 3x the step; level change cooldown 9 s. |
| CS-137 | `temperature #53` | "Affected by" also names wetness or stickiness when they act (detail stays in the Thermometer). Warmth and Frigidness merge into Warmed and Chilled. The soul sprout gives no Chilled; it pulls the body toward warm. |
| CS-138 | `temperature #65`, `#66` | Temperate also snows from y48 to y64 (y128 was a misread of the old height snow lines). See 2.4 for the fluctuation and the blend. |
| CS-141 | `temperature #88` | Cooking for Blockheads fridge cools water to 30 (not freezing). The stamp holds the skin's temperature on entry, entry time and cool rate, so cooling is gradual and hotter water takes longer. Fridge cooling updates at 8 fixed times a day (config). |
| CS-144 | `temperature #76`, `#78` | Comfortable ranges: fire mobs burning and hot; heat mobs hot and warm; flesh mobs warm; slime and magma cube keep their own rule; bugs warm, with harsher cold penalties (audit the current bug list); cave centipede exempt (spawns acclimated to its depth). |
| CS-145 | `temperature #79` | As built, plus other desert or heat hats and hoods (to identify) for arid and dry villagers. |
| CS-157 | `mod-integration #165` | Snowball -> snow block at 1 in 8 by fan freezing; D&D's snowball -> layer recipe is dropped. |
| CS-158 | `corpses #13` | Shield 20% (was 70%). Corpses also roll `minecraft:chests/igloo_chest` at 65% (2 to 8 items) until the Creative Loot overhaul. |
| CS-159 | `mod-integration #162` | The pack's ice features (crevasse, ice caves, freezing water) also place rare ice at Rare Ice's chance. |
| CS-160 | `loot-tables #6` | Clothing loot scales by world difficulty, a flat multiplier, lower on harder: peaceful x1.5, easy x1, normal x0.75, hard x0.5. |
| CS-161 | `mod-integration #163` | Stairs hold up to 4 layers (vanilla snow layers clipped by the block shape; snow drip overlay kept). Bottom slab snow is walk-through until 4 layers on a full bottom slab, then solid. Top slabs take snow layers underneath. Note for later: snow on copycat and framed shapes and the other vanilla shapes. |
| CS-162 | `mod-integration #163` | As built, plus: salt melts 2 layers at a time; snow in a block drops what a plain layer of that height drops. |
| CS-163 | `temperature #77` | Superseded (owner, 2026-12-12): step value in heated water, no blend; ruling CS-163 in [plan_cold_sweat.md](../plan_cold_sweat.md) 11.4. |
| CS-164 | `temperature #74` | Merged with a second answer (owner, 2026-12-12): ruling CS-164 in [plan_cold_sweat.md](../plan_cold_sweat.md) 11.4; 2.1 below is folded into it. |
| CS-166 | `temperature #8`, `#54` | Metal armor in the cold never takes the body below 10 by itself; below 10 in metal armor is possible from other factors. |
| CS-167 | `temperature #50` | Chef's hats (16) like a leather helmet; farmer's hat sun hat; IE earmuffs chilly-weather clothing; goggles, tiny potato no effect; durian helmet wooden; IE glider elytra; backpacks (6) no effect; IE powerpack and Power Grid portable battery metal, fit the Curios back slot (battery: owner note "mark for integration in basic/advanced mode"). See 2.2. |
| CS-168 | `temperature #85` | No world holds the item yet: disable Frostbitten Backport's sharp icicle item in the pack. |
| CS-169 | `temperature #54` | Prismarine cuts rain wetness only, not the rain part of the world value. |
| CS-170 | `mod-integration #128` | Snow covers dirt paths and farmland. The first layer renders as 2 (one at normal height, one filling the 1/16 gap); the short block stays and breaking the snow leaves it as before. |
| CS-171 | `temperature #37` | As set. New: stray arrows, ice and snowball projectiles are cold (cool the player to mid cold); Parched arrows are warm (to mid warm). |
| CS-172 | `temperature #43` | See 2.5. |
| CS-173 | `temperature #41`, `#58` | Pack hook that rechecks the smokestack when a neighbor changes, then debug the remaining `lit=false` (CSW-04, -40, -67). |
| CS-174 | test CSW-21 | y48 is the snow line in a temperate or cold biome's winter sub-seasons. In transitions, local temperature decides rain or snow; height cooling is static and separate from seasons. |

## 2. New work from the answers (for intake)

### 2.1 Sticky fluids (from CS-164, CS-137)

Rows: `temperature #74` (CS-164 ruling, 11.4).

The honey block (not a fluid) applies sticky too. Sticky fluids are usually warm; in the fluid their sticky effect
overrides the sticky clothing state. Outside a fluid, sticky slows movement only while grounded. Movement through
sticky fluids slows close to vanilla lava; sprint swimming allowed; the fluid is murky like lava. Sugar Rush lets the
player see (tinted like water) and swim through sticky fluids as through water. Full sticky = 2 slime pieces, half
sticky = 1; sticky and slime armor stack up to the 4-piece effect. One sticky effect, colored per fluid.

### 2.2 Curios back slot, backpacks, render layers (from CS-167)

Rows: `creative-compat-publish #59`, `#60`, `storage-and-item-loss #19` (TODO rows, out of plan_cold_sweat (owner, 2026-12-13)), `temperature #106`, `creative-compat-publish #38` (log).

- Backpacks: tooltip "Fits in Curios back slot"; render in the Curios slot; keys and behaviors as on the back. Open
  order: Curios, then Sophisticated Backpacks inventory checks, then the cosmetic slot last.
- New Sophisticated Backpacks feature: arrow buttons left and right of the main inventory step through the backpacks
  in the inventory; a held item on switch returns to its slot (no dupes).
- All elytra (IE glider included) fit the Curios back slot, behave as in the armor slot, do not pop off on reload.
- Curios items never affect temperature. Render order: Curios, cosmetic, real. Charms, rings, necklaces, face, gloves
  (and others to identify) combine with the layers under them, never override. Back armor combines with standard armor
  below but overrides other back armor (backtanks, powerpack, backpack, elytra, robes). The same idea for feet, head
  and the other slots: on top where it looks right, override where logical.
- Rename families: "warm clothing" = clothing that warms, "cool clothing" = clothing that cools (swap the current
  chilly/warm naming).

### 2.3 Kegs and wine aging on time (from CS-142)

Rows: `creative-brewing #5` (TODO row, out of plan_cold_sweat (owner, 2026-12-13)).

Keg fermenting takes a long in-game time and progresses while unloaded, like wine aging: the keg stores standard rate,
temperature rate, time remaining and last check, and catches up on load. Kegs and wine check temperature 8 times a day
(config, the shared 8-a-day system), then update speed, GUI and text ("slowly matches its environment's
temperature"). In the Nether alcohol reads hot. In the End only radiant lava, magma or fire, a bottle on a temperature
block, or temperature blocks touching the keg count.

### 2.4 Season fluctuation and blend (from CS-138, owner message)

Rows: `temperature #107`, `#108`.

A day fluctuation picked twice a day (start of day, start of night), less than halfway to the nearest neighboring
season or temperature band. Season gradient: 3 days before and 3 days after each change in temperate, cold, wet and
dry climates, also for season effects such as precipitation, applied once a day.

### 2.5 Ice caves and crystals (from CS-172)

Rows: `temperature #105`.

Ice cave outer shell permafrost; the inside mostly packed ice, with ice or snow surface layers 1 to 3 blocks common;
cryosol patches on raised permafrost floors semi-common. Crystals spawn on any natural block, and also in frozen peaks,
frozen mountains, icebergs and the other extreme ice biomes.

### 2.6 PneumaticCraft heat (from CS-139, later integration)

Rows: `temperature #109` (priority low).

PneumaticCraft heat blocks heat fluids like magma or lava, without losing heat to them. Only radiant heat works in the
End, as for lava and magma; cold sources give nothing there. Heat blocks lose heat by convection and warm the air near
them, scaled by covered faces and the distance to the next face (capped). A small space heats a lot and loses little;
a larger one loses more and heats each block less. Computed per heat network, efficiently. Contact damage unchanged.
Later: heat on iron and steel blocks in the world, with recoloring.

### 2.7 Other

Rows: `biomes #26` (thin ice, log), `temperature #73` (soul fire, log).

- Thin ice turns to water only with at least 2 water source neighbors on its sides (CS-153).
- Soul fire (CS-140): same damage as fire at half the rate; burning animation reversed. The owner wants to see the
  vanilla fire overlay, the lowered fire overlay, the vanilla soul fire overlay as drawn now, and a lowered soul fire
  overlay made by `textureswapper/palette_swap.py` from the lowered fire (palette to be picked by the owner).

Other rows from section 1: `mod-integration #168` (drop create_dd:visor_helmet), `temperature #102` (merge Warmth and
Frigidness), `#103` (bug audit), `#104` (projectile temperature), `mod-integration #169` (snow on copycat and framed
shapes, later).

## 3. Not asked yet

- New from the answers, in [plan_cold_sweat_decisions.md](../plan_cold_sweat_decisions.md): CS-183 (soul fire overlay
  palette), CS-184 (Power Grid battery note), CS-185 (bug mob list), CS-186 (desert hat list), CS-187 (loot multiplier
  config).
- Cold Sweat: CS-154 (ice cave bands as a feature), CS-155 (ice caves via the multi-noise extension; pack config off),
  CS-156 (drift fixes).
- [plan_dated_fixes_decisions.md](../plan_dated_fixes_decisions.md): DF36 to DF51 (DF46, DF47 are open questions).
- [plan_item_physics_3_decisions.md](../plan_item_physics_3_decisions.md): Q6 to Q8.
- [plan_creative_oxidation_decisions.md](../old_plans_need_execute/plan_creative_oxidation_decisions.md): D6.
- [plan_scratch_fixes_1210_decisions.md](../plan_scratch_fixes_1210_decisions.md): D1 (waffle stack).
- [plan_shocked_electrified_decisions.md](../plan_shocked_electrified_decisions.md): SE-35 to SE-38.
- [plan_creative_oxidation.md](../old_plans_need_execute/plan_creative_oxidation.md): R33 to R45 (agent defaults).
- Single questions: `potion-buckets #6` (tooltip 0:27), CQ-FDI-06 (max health 24 vs "10 hearts"), 116 Domum
  Ornamentum cactus ids in the cut list, YMB-15 (TNT drops Yuushya Text Blocks, `mod-integration #166`).
- License flags in sources.csv: Create 6.0.10 assets ARR, Create Deco 2.1.3 ARR, Design n' Decor MIT and ARR.
- Owner looks, jars (13 built, not installed), the edited resource pack, `server_mods/witchmobility-1.3.2-1.19.2.jar`,
  check_all FAILs, `crops #67`, testing left: as listed in the hand-over section of
  [orchestration_2026-12-11.md](orchestration_2026-12-11.md).

## 4. Next steps

1. Done 2026-12-12: section 1 moved into plan 11.x, rows logged; section 2 became rows.
2. Ask the items of section 3 and the new CS-183 to CS-187.
