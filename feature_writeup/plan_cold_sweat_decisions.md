<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-34 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Raised by phase 0 (`creative-split #1`, 2026-12-06) under EX-4: each was built with its safe default, which stands
until answered.

CS-34. **Namespace of the moved ids.** The moved code keeps reading and registering `creativecompat:` ids: the
falling layer and shrapnel entities, the full bamboo leaves block, the `pass_counts` chunk capability, every tag
(`creativecompat:passthrough/*`, `melting/*`, `physics/*`, `falling_layers`, ...), lang keys and NBT keys. Only the
network channel and the WTHIT plugin and option ids became `creativeelements:` (players' WTHIT toggles for the run
speed and snowy lines reset to on once). The pack rule is that ids follow the owning jar.
- a) Keep `creativecompat:` for these ids (built; no swap list, no script or dict edits).
- b) Rename them to `creativeelements:` in a later step: swap lists for the entities, block and capability, every tag
  script, Creative Common's `block_dict.js` (a Common rebuild), Creative Delight's salt hook, the tools and the docs.
- Recommended: b, as its own row after phase 2, when no other session has the item physics and surface scripts open.

CS-35. **Parts not moved.** Shocked and electrified blocks (Creative Common `effect/Shock*`, the
`IeWirePush` / `IeFaradaySet` / `PowerGridWirePush` mixins in Compat) and Create fan processing (Creative
Engineering) stay where they are.
- a) Leave them (built).
- b) Move them into Creative Elements once plan_shocked_electrified is finished.
- Recommended: a; they are machine and effect code, not world physics.

CS-36. **Rare Ice.** Section 5 says Rare Ice leaves melting (worldgen to Creative Worldgen, loot to Creative Loot).
Phase 0 moved `RareIceLightMeltMixin` with melting (it calls `melting/Melting`) and left `RareIceNoInsertMixin` in
Compat; nothing went to Worldgen or Loot.
- a) Keep it so until the Rare Ice row is written (built).
- b) Write a row now for the Worldgen and Loot move.
- Recommended: b, a row in the Cold Sweat plan, built after phase 7.

CS-37. **Creative Delight requires Creative Elements.** Salt melting (`SaltLayerMelt`, The Salt's melt hook) and the
powdered sugar slowdown call Elements classes, so Delight's mods.toml now lists `creativeelements` as mandatory.
- a) Mandatory (built; same as Calendar and Loot).
- b) Optional, with each call behind a loaded check.
- Recommended: a; the pack always ships both.

Raised by snow steps S1 to S4 (2026-12-06) under EX-4: each was built with its safe default, which stands until
answered.

CS-38. **Why plain rain made no snow in r1204 (SQ-SRM-13).** Reading Snow! Real Magic's tick found no fault in the
pack's hooks; the likely cause is that its cold check answered "too warm" on that server, but that is not proven.
The tick is now the pack's own (`[snow] ownSnowfall`), with the same cold check.
- a) Keep the pack's tick and judge it in the end-of-plan scratch run (built).
- b) Also add a debug line that logs each refused column and why.
- Recommended: a; add b only if SQ-SRM-13 fails again.

CS-39. **Snow caps on fences, slabs and stairs in a pile (SN-H1).** SN-H1 counts Snow! Real Magic's snow-holding cells
as part of a pile. Its snowy plant (a snow layer holding a plant) is a pile cell; its snow-topped fences, walls, gates,
slabs and stairs have no layer count and are solid.
- a) They are a pile's base, like any solid block (built).
- b) Count their snow cap as one block of layers under the snow above them.
- Recommended: a.

CS-40. **Who stands on top of deep snow.** Built readings: cold-adapted mobs (`#minecraft:freeze_immune_entity_types`,
the `blockrunner #30` audit) stand on top like warm boots and light mobs (SN-11 "snow-adapted mobs immune"; this also
puts them on the surface when they spawn on deep piles, SN-H12). A fall of more than 2 blocks breaks into the pile for
everyone, warm boots included, and sinks to 3 blocks under the top.
- a) As built.
- b) Cold-adapted mobs sink like other mobs (only immune to frost); warm boots always land on top.
- Recommended: a.

CS-41. **Which biomes get the frozen natural snow height (12 to 18 layers).** Built: frozen peaks, jagged peaks, snowy
slopes, ice spikes and Terralith's frozen cliffs, glacial chasm, emerald peaks, scarlet mountains, rocky mountains and
ice marsh (biome tag `creativecompat:snow_height/frozen`). The other frozen season type biomes get 6 to 10, cold 3 to 6,
the rest 1 to 3.
- a) As built.
- b) Owner's list.
- Recommended: a; the list is the snow drift plan's mountain group plus ice spikes and ice marsh.

CS-42. **Storm snow melt rate.** Built: from 5 minutes after a storm, each storm column loses one layer every 750 ticks
(an in-game day over the storm peak of 32) while it is above its natural height, so a full 30-layer excess takes about a
day and a smaller one less.
- a) As built.
- b) Every column takes a whole day, whatever its excess (faster steps for deeper excess).
- Recommended: a.

CS-43. **Warm clothing and cold-adapted mob list (`blockrunner #30`).** Built: `#minecraft:freeze_immune_wearables`
gains Alex's Mobs' froststalker helmet, moose headgear and frontier cap, Wardrobe's fox hat, snow fox hat, wool vest and
leather top hat, Canned Goods' mysterious beanie, Create Goggles' leather goggles and leather backtank, and Immersive
Armors' robe set (leather armor, Wardrobe's snowy and taiga sets, Pneumaticcraft's armor and Botania's ice pendant were
in already). Left out: straw and sun hats, sombrero, flower crown, wooden armor, kimono, fedora, conductor, newsboy,
musketeer, forgotten and witch hats, Vinemaker apron. `#minecraft:freeze_immune_entity_types` gains goat, llama, trader
llama, sheep, fox, grizzly bear, seal, orca and cachalot whale (polar bear, stray, snow golem, wolf and Alex's Mobs'
bison, moose, snow leopard, froststalker, raccoon and tusklin were in already).
- a) As built.
- b) Add the decorative cloth hats too (clothing table: cloth is 1 level warmer).
- c) Owner's list.
- Recommended: a.

CS-44. **Machine snow recipes (`mod-integration #64` audit).** Built: Vintage Improvements' vibrating table shakes a
snow layer into 1 snowball (was 2) and Create: Dreams & Desires' freezing fan no longer turns 1 layer into a snow block,
since both made a layer worth more than a snowball (a loop with layer <-> snowball). Kept: vibrating a snow block into 4
snowballs, freezing a snowball into a layer, Botania's snowball duplication and Pure Daisy water -> snow block.
- a) As built.
- b) Freezing turns 9 snowballs' worth (a stack of 9 layers) into a block instead of removing it.
- Recommended: a.

Raised by phase 1 (`largecontent/mod-additions #77`, 2026-12-06) under EX-4: each was built with its safe default,
which stands until answered.

CS-45. **Comfortable range while Cold Sweat's world temperature is off (EX-7).** With its biome, height, shade, cave,
block, entity and season modifiers disabled (`config/coldsweat/main.toml` `Disabled Temperature Modifiers`), Cold
Sweat's world temperature is 0 everywhere, below its normal comfortable range (0.5 to 1.7), so every player would cool
down to freezing damage. Built: difficulty `custom`, comfortable range -0.6 to 0.6, so 0 is comfortable until phase 2
puts the pack's world temperature in.
- a) As built; phase 2 sets the range for the pack's scale.
- b) Keep Cold Sweat's range and turn its temperature damage off until phase 2.
- Recommended: a; b would still show cold slowdowns and frozen hearts everywhere.

CS-46. **Hoglin hide to leather.** After the merge both ways took Nether's Delight's hide: Cold Sweat's craft (1 hide ->
2 leather) and Nether's Delight's knife cut (1 hide -> 4 leather). Built: Cold Sweat's craft removed.
- a) As built.
- b) Keep both.
- Recommended: a.

CS-47. **Goat fur drops.** A killed goat dropped Wardrobe's fur (in Wardrobe's code, 1 per kill) and Cold Sweat added one
of its own (loot modifier); shearing gives Cold Sweat's. Built: Cold Sweat's kill drop is off, so a kill still gives 1
fur (Wardrobe's item, turned into Cold Sweat's when a player picks it up); shearing unchanged. Hoglins: Cold Sweat's
extra 1-3 hide and its leather removal are off (Nether's Delight's hoglin table stays); piglins barter Nether's
Delight's hide at Cold Sweat's weights (hide 40, soul sprout 30).
- a) As built.
- b) 2 fur per kill (both drops).
- Recommended: a. Known gap: a hopper or a mob that picks up Wardrobe's dropped fur keeps Wardrobe's item.
