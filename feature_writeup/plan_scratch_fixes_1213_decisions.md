<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Scratch fixes 2026-12-13: open decisions

**Type:** decisions doc for [plan_scratch_fixes_1213.md](plan_scratch_fixes_1213.md). Only questions still waiting on
the owner.

## D1 Keg heat from one source (step 1 build, 2026-12-13)

Finding: `SQ-AL-16` (two kegs) and `SQ-AL-20` (compressor keg) fail because the test site is not warm enough on the
pack heat scale, not because of keg code. Each scratch step boots a fresh world at the start of Early Spring, where the
season blend (2026-12-11) gives a temperate base of 42.4. A keg beside one lit campfire then reads 59.1 and a keg two
blocks from a running air compressor 55.8: both are comfortable (keg step 3), and Pale Jane and Jerky need warm (step
4, from 60). In Mid Spring the same kegs read 63.2 and 60.4 (warm); in Mid Winter 53.0 and 48.8. Headless numbers:
`HeatRules.applySources` with the shipped defaults (reach 5, share 0.5, source 82.5). The third `SQ-AL-16` keg passed
only because it finished its last 10 ticks on the old heat count before its first 80-tick heat read.

Question: should one campfire or one machine beside a keg be enough for a warm brew in any season?

- **Safe default (applied): no change.** The pack scale stays as built; the tests set Mid Summer (or add a second
  source) before the keg reads, so they test the keg and not the season. Consequence: in cool seasons a player needs
  two or more heat sources, or a hotter one, for warm brews.
- Alternative: a keg counts a heat source at full strength within 2 blocks (old Brewin' rule), so one campfire always
  makes it warm. Consequence: kegs ignore the season beside any source.


## D2 A mob with no path in powder snow (step 3 build, 2026-12-14)

Finding: in `BR-108` (r1212L s78) the bare bot climbs out of the 3-deep powder snow hole in 144 ticks, but the zombie
reads exactly y -60.0 at the end: it never moved, so the 400-tick bound (O4) does not matter. The climb
(`SnowPileMotion.motion`, CS-40) runs when a walker jumps or walks into a side. Vanilla pathfinding gives powder snow
the malus -1, so a zombie standing in powder snow finds no path to its target and never walks into the wall.

Question: should a mob trapped in powder snow get out on its own?

- **Safe default (applied): no change.** Mobs climb powder snow only while they walk into a side or jump, as players do;
  a mob with no path stays in, so powder snow traps (skeleton to stray, `FBB-05` conversions) keep working. The fixer
  rewrites the zombie half of `BR-108` (a zombie that can path, e.g. a 1-deep step, or drop the zombie half).
- Alternative: a mob with an attack target in powder snow climbs out toward it. Consequence: hostile mobs escape
  powder snow traps whenever a player is near.

## D3 Wild sugar cane is very rare (step 4, 2026-12-14)

Finding (`wild-crops #19`, `CR-119`, `SQ-W4W-06`): the placed feature `creativedelight:wild/sugar_cane` runs (boot
check: 0 rule features missing) and is vanilla's patch (1 chunk in 6, 20 tries within 4 blocks, at the water surface).
Cane needs a sand or dirt block at water level beside water. Read offline from the r1212L s117 world (seed 8675309):
river chunks 29, with such a shore 1; beach chunks 44, with one 20 (Terralith rivers have no shore at water level). A
simulation of the patch on those chunks expects 0.6 patches in that sample (0 found); the one-biome beach dimension
found 5 cane blocks in 676 chunks once and 0 once. The feature works; the rule (rivers and beaches only, wild-crops
#18) plus vanilla's rate leaves about 1 patch in 80 beach chunks and almost none on rivers.

Question: should wild sugar cane be easier to find?

- **Safe default (applied): no change.** Cane stays rare and beach-only in practice; `CR-119` and `SQ-W4W-06` take a
  bigger sample or accept 0 in a small one. Consequence: a player may search a long time for the first cane.
- Alternative A: every beach and river chunk rolls (rarity 6 -> 1) with 64 tries within 7 blocks: about 1 patch in 8
  beach chunks (simulated 5.6 per 44); rivers stay near 0.
- Alternative B: Alternative A, and give back vanilla's lake and swamp-edge cane in temperate and warm biomes
  (remove `minecraft:patch_sugar_cane` and `_swamp` from the rule's remove list). Consequence: cane at most lakes again.

## D4 Cave mushroom colonies are much rarer than written (step 4, 2026-12-14)

Finding (`fungi-delight-port #3`, `SQ-FGD-13`; the row text says mushroom fields, the test is the cave rule): in 8640
chunks read at y 49 and lower (r1212L s127) there were 2 morel singles and 3 morel colony blocks, all in lush caves;
the shell expected 8.4 rolled chunks per single form and 72 per colony form. The cave placed features
(`creativeworldgen:wild/mushrooms/*_cave`) start each of their 8 tries at a random height and need cave air there,
then a dirt-like floor within 16 blocks (colonies never on stone): almost only lush caves (moss) qualify, so the real
rate is far under "1 in 120 chunks". fungi_delight.md already calls the count 8 and the 16-block scan guesses.

Question: should cave colonies of all four mushrooms be findable outside lush caves?

- **Safe default (applied): no change.** Colonies stay a lush-cave find; `SQ-FGD-13` drops "colonies of all four" for
  "colonies only over dirt-like blocks, none on stone". Consequence: brown, red and inky cap colonies are almost never
  seen underground.
- Alternative: colonies may also stand on stone and deepslate floors next to a dirt-like block, and the try count goes
  from 8 to 24. Consequence: cave colonies in most cave systems (rate to be measured).

## D5 Water mobs and spawn acclimation (step 2, 2026-12-14)

Finding (`temperature #110`, `CSW-55`): water mobs read their range's home value, never the water's biome (CS-74), but
spawn acclimation (up to 45 points from the spawn biome's year middle) was still subtracted from that home. So the
level followed only the spawn biome: a cod from a frozen ocean read hot everywhere, and a tropical fish from a warm
ocean read chilly everywhere, in its home ocean too. The 2026-12-12 ruling (fish chilly is right, chilly is not
slowness) was read from that state. Headless: `MobRulesTest` (water cap 0).

Question: should a water mob feel anything from the water it lives in?

- **Safe default (applied): no acclimation for water mobs.** Cod, salmon and tropical fish read their range middle and
  carry no level effect in unheated water anywhere; heated water still acts (CSW-86). Saved water mobs drop their old
  shift too. The fixer rewrites `CSW-55` to want no `creativeelements:` effect on either fish.
- Alternative: water mobs feel the move between waters: the level from the difference between the current water's
  biome and their spawn water's biome. Consequence: a warm-ocean fish carried into a frozen-ocean tank reads cold or
  freezing (not chilly), and every fish in its own water reads comfortable; a new rule to build and test.

## D6 The Hearth, Boiler and Icebox need redstone (step 2, 2026-12-14)

Finding (`temperature #41`, `CSW-04`, `CSW-40`, `CSW-67`, eight runs since r1206): the pack keeps Cold Sweat's default
`"Automatic Hearth" = false` (also Boiler and Icebox, `config/coldsweat/world.toml`). Then Cold Sweat 2.4.5 heats only
while a redstone signal reaches a heating side (Hearth: east or south of a north-facing one, turning with it;
Icebox cooling: any side or below; HearthBlockEntity.checkInputSignal). The rows have no signal, so the Hearth reads `heating=false lit=false` with
HotFuel 990 and gives nothing. No pack code is involved. Since `temperature #102` a player gets
`creativeelements:warmed` II, not `cold_sweat:warmth`, so `CSW-04` also looks for the wrong effect.

Question: should a fueled Hearth, Boiler and Icebox work by themselves?

- **Safe default (applied): no change.** They stay switched by redstone as in Cold Sweat; the fixer adds a redstone
  block on a heating side in `CSW-04`, `-40`, `-67` (and below the Icebox) and has `CSW-04` want Warmed II. The
  writeup's test text gets the redstone step. Consequence: a player who fuels a Hearth without a lever gets no warmth.
- Alternative: `"Automatic Hearth"`, `"Automatic Boiler"` and `"Automatic Icebox"` = true (config, `configs_edited`
  copy). Consequence: they turn on by themselves when a player inside is too cold or hot and burn fuel only then;
  redstone no longer switches them.

## D7 Cave mushroom colonies stand on gravel (fix round 2b, 2026-12-14)

Finding (`fungi-delight-port #3`, `SQ-FGD-13`, r1213b1 s20 world): all 12 colony blocks under y 50 stand on
`minecraft:gravel` (morel at 1843 -13 1725, inky cap at 1195 -27 1657, brown at 1971 41 1453), none on dirt or moss.
The cave placements and the colony features accept a floor in `#minecraft:dirt` or `#minecraft:mushroom_grow_block`,
and Terralith adds `minecraft:gravel` and `minecraft:moss_block` to `#minecraft:mushroom_grow_block` (so vanilla
mushrooms also grow on gravel in this pack). D4 read the floor as dirt-like only.

Question: may cave colonies stand on gravel?

- **Safe default (applied): yes, no change.** Gravel counts as a mushroom floor as the tag says; `SQ-FGD-13` adds
  gravel to its floor list. Consequence: colonies show on gravel cave floors (most of the few found).
- Alternative: the six cave placed features and the colony features take `#minecraft:dirt` plus mycelium, podzol and
  moss only (a Creative Worldgen data change). Consequence: cave colonies get rarer still (none of r1213b1's 12 would
  have placed).

## D8 A ruin waystone near a village waystone (fix round 2b, 2026-12-14)

Finding (`structures/rates-and-groups #11`, `SQ-WGE-14`, r1213b1 s30 world): the waystone ruin at 2576 -512 has its
ruin piece but no waystone piece. Waystones' `SinglePoolElementMixin.place` (waystones-forge 11.4.2, javap) cancels
any pool element whose name holds `/waystone` within 100 blocks of a waystone piece it placed before; the snowy
village at chunk 163 -27 had one about 94 blocks away. Our ruin's part pool
(`creativeworldgen:waystone_ruin_part`) uses `waystones:village/common/waystone`, so the same rule drops it.

Question: may a ruin waystone stand within 100 blocks of a village waystone?

- **Safe default (applied): no change.** Waystones' 100-block spacing also covers the ruins; `SQ-WGE-14` counts a ruin
  with a village waystone under 100 blocks away as passing. Consequence: some ruins near villages have no waystone.
- Alternative: the part pool uses a copy of the template under a `creativeworldgen:` id without `/waystone` (template
  copy plus pool edit, no code). Consequence: every ruin keeps its waystone, sometimes next to a village's.

## D10 Which biomes hurt animals, and the animal pull (R8, 2026-12-14)

Finding: R8 (owner, 2026-12-14) says animals feel height, spawn acclimation covers it, they may reach freezing, and
frost damage only happens "in extreme cold biomes like iceburgs, ice spikes, frozen mountain biomes, etc.". Today
([plan_cold_sweat.md](plan_cold_sweat.md) 2.8, `temperature #9`) animals feel no height or time of day, get a flat 1
level pull toward the middle of their range, and small animals take 1 heart every 10 s at +3 anywhere. In r1214a
(`CSW-54`) all three animals in the coldest peaks pen read only cold.

Questions:

1. Which biomes count as extreme cold for animal frost damage?
   - **Safe default (to apply at build): a new biome tag** holding vanilla `frozen_ocean`, `deep_frozen_ocean`,
     `ice_spikes`, `frozen_peaks`, `jagged_peaks`, `snowy_slopes`, `frozen_river`, and Terralith's frozen and glacial
     biomes, filled from the biome dump at build. Consequence: no animal frost damage in snowy plains or snowy taiga.
   - Alternative: any biome whose base temperature is at or below the freezing band. Consequence: snowy plains count.
2. Does the flat 1 level pull stay?
   - **Safe default: it stays, but no longer stops freezing** (height and the biome can push past it). Consequence:
     animals in mild cold stay comfortable as today; peaks reach freezing.
   - Alternative: drop the pull; spawn acclimation alone keeps animals alive in their spawn biome.
3. Heat damage for animals (deserts, badlands, the Nether) is not part of R8: **safe default no change**.

