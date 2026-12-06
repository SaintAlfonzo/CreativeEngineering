<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-34 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Status 2026-12-06: the questions below are built defaults for owner review. They were raised under EX-4 by phases 0 to 7, snow steps and
the 26.4 backports; each was built with its safe default, which stands until answered.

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
- a) As built; phase 2 sets the range for the pack's scale (done 2026-12-06: 0.48 to 1.12 MC, the pack's 40 to 60,
  comfortable; see CS-50).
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

Raised by phase 2 (`temperature #1` to `#5`, 2026-12-06) under EX-4: each was built with its safe default, which stands
until answered. Every number is a `[temperature]` key in creativeelements-common.toml; the height graph shows the
defaults: [temperature_by_height.png](cold_sweat/temperature_by_height.png).

CS-48. **Reading of the height table (2.4).** Built: each row is an offset in levels on the biome's own season value,
by season type: frozen is the plan's "Cold" row (-1 level at y192), cold the "Chilly" row (-1 at y192, -2 at y384),
temperate -1 at y192, -2 at y320, -3 at y384, arid, dry, tropical and seasonless -3 at y320, -4 at y448, -5 at y576;
linear from y64, held above the last point. Precipitation is snow where season value plus height is cold or colder
(25 and below). So a temperate biome snows from about y128 in winter and about y277 in spring and autumn.
- a) As built.
- b) Absolute: the table's heights hold whatever the season (temperate always chilly at y192).
- Recommended: a; it keeps "offsets add up" (2.2).

CS-49. **What "the biome is warm" means as a number.** Built: the middle of the level (freezing 5, cold 17.5, chilly
32.5, comfortable 50, warm 67.5, hot 82.5, burning 95). Season values change in one step at each sub-season (the
body's 15 s per level drift smooths it). Permanent spring and autumn islands are comfortable all year, summer warm,
winter cold (like frozen). Cold biomes are cold from Late Autumn to Early Spring (their snow months).
- a) As built.
- b) Blend between sub-seasons over a few days.
- Recommended: a.

CS-50. **Display units and Cold Sweat's units.** Built: 0 is -20 C and 100 is 60 C (25, the top of cold, is 0 C;
50 is 20 C); Fahrenheit and Kelvin follow. The default display is plus/minus (-50 to +50, EX-12), a client option
(`config/creativeelements-client.toml`). Cold Sweat gets the same Celsius (its 1 MC = 25 C), and its comfortable range is
the pack's 40 to 60 (0.48 to 1.12 MC in `config/coldsweat/main.toml`).
- a) As built.
- b) Other anchors (owner's numbers).
- Recommended: a.

CS-51. **Between the underground line and y48, and the depth classes (2.5).** Built: inside high ground above y48
(below the line but above the depth curves) the temperature is the biome's season value plus height, with no weather
or time. The depth curve's class comes from the season value: warmer than comfortable goes to 60 at y-16, colder to
40, comfortable dips to 32.5 at y32 first, so a comfortable surface (49) is colder at y32 than a warm one (61).
Old chunks without a saved surface work it out on first use from the lower of the ground and the no-leaves heights
(player builds count there).
- a) As built.
- b) Comfortable surfaces skip the dip when warm is close.
- Recommended: a; it is the plan's table.

CS-52. **Body temperature (EX-11).** Built: the pack keeps its own body value (player persistent data, server side,
comfortable after a death) drifting at 1 point a second; x1.5 standing in snow, x1.25 with sky access, x1.25 with no
armor; each armor piece 10% slower (warm clothing tag 15%, cool clothing 5%, no cool tag yet), never below 20%; only
armor items or tagged clothing count. Cold Sweat's own body temperature still runs on the pack's world value (its
effects and damage) until phase 3 replaces the effects.
- a) As built.
- b) Turn Cold Sweat's body temperature effects off now (no temperature effects at all until phase 3).
- Recommended: a.

CS-53. **Weather (2.3).** Built: the rules do not add up (the coldest applicable one wins: a thunderstorm in a temperate
biome is 2 levels, not 3); each fades in and out with the rain and thunder strength; "warm, arid, dry and tropical
biomes" are the season types arid, dry, tropical and permanent summer (seasonless counts as temperate); a blizzard is
thunder where snow falls.
- a) As built.
- b) Rain and thunder add up.
- Recommended: a.

CS-54. **Creative Elements requires Creative Calendar.** The world temperature reads Calendar's season types and the
height rule replaces Calendar's snow line through a hook (`SeasonTypes.setHeightSnow`), so Elements' mods.toml lists
`creativecalendar` as mandatory (and Cold Sweat as optional). Calendar's `snowLineY` is unused while Elements is loaded.
- a) As built.
- b) Optional, with the temperature off without Calendar.
- Recommended: a; the pack always ships both.

CS-55. **Ids and lists.** Built: the extreme cold biomes reuse the snow height tag `creativecompat:snow_height/frozen`
(CS-41's list); the Nether's warm flesh biome is `biomesoplenty:visceral_heap`; Terralith's crystal caves go by depth;
the readout command is `/elementstemp [pos]` (operators; `/ce...` names are Creative Engineering's); Cold Sweat gets the
pack's world temperature for players only (mobs in phase 6).
- a) As built.
- b) A separate `temperature/extreme_cold` biome tag.
- Recommended: a.

Raised by phase 3 (`temperature #6`, `#7`, `#27`, `#33`, 2026-12-06) under EX-4: each was built with its safe default,
which stands until answered. Numbers are `[temperature.effects]`, `[temperature.grace]` and `[temperature.frost]` keys
in creativeelements-common.toml.

CS-56. **Penalty readings (2.6).** Built: each level is one effect (Freezing, Cold, Chilly, Warm, Hot, Burning) that
carries its own penalties, not vanilla effects stacked on it: "Mining Fatigue" is 30% slower mining (vanilla Mining
Fatigue I would be 70%), "Slowness" 15% slower movement (as Slowness I), "lower jumps" 0.92 of the jump speed (still
clears one block), "hungry faster" 0.05 food exhaustion a second (half of Hunger I), costly sprinting and jumping 50%
more of their hunger, slower bow draw holds the draw back one tick in four. The level effect is ambient (the inventory's
permanent column), its icon is not repeated at the top right (the temperature icon is the HUD), milk does not remove
it, and creative and spectator players get none.
- a) As built.
- b) Apply vanilla Mining Fatigue I and Slowness I themselves next to the level effect.
- Recommended: a; vanilla Mining Fatigue I would make cold and hot players mine at a third of the speed.

CS-57. **Temperature damage (EX-9).** Built: 1 heart every 3 s at freezing and burning, through armor, not reduced by
the cold levels' resistance trade-off; none on peaceful; on easy it stops at half a heart; on normal and hard it can
kill ("froze to death", "died of heatstroke"). Fire Resistance stops the heat damage and Cold Sweat's Ice Resistance the
frost damage (as Cold Sweat did; the Felsic set's heat immunity is phase 4).
- a) As built.
- b) Easy can kill too; or Fire Resistance and Ice Resistance do not protect.
- Recommended: a.

CS-58. **Cold Sweat's own body temperature (CS-52).** Built: held at 0 for players (its damage 0, its grace period off,
its sleep refusal never triggers), its body icon, body readout, world gauge and hotbar layout off
(`config/coldsweat/client.toml`). Its shivering (from just inside cold), ice overlay (inside freezing, growing toward
0), view sway (from just inside hot) and heat blur (inside burning) stay, fed the pack's body temperature (pack override
of its `default_player.json` temp effects, mixin ColdSweatTempEffectMixin). Its frozen hearts (Cold Sweat art, not
vanilla's), heat fog, heat vignette and its own slowdowns are dropped.
- a) As built.
- b) Keep its heat vignette and fog too.
- Recommended: a; 2.6 lists heat blur and view sway only.

CS-59. **HUD, Thermometer and acclimation (`temperature #7`).** Built: the icon sits left of the offhand slot (client
offsets `hudOffsetX`/`hudOffsetY` in creativeelements-client.toml); in the inventory it is drawn over the screen and its
hover lists the two levels; with Cold Sweat's Thermometer carried or in a Curios slot, the numbers in the player's unit
and "acclimation". The pack has no acclimation that moves the level edges (Cold Sweat's did, but its body temperature
is now held at 0), so acclimation is shown as the body's drift speed (armor slows it, snow, sky and no armor speed it
up). Breath and sweat particles show for the local player only (other players' effects are not sent to a client).
Icons are interim (EX-3; art row `temperature #26`).
- a) As built.
- b) Real acclimation: long exposure shifts a player's level edges, shown on the Thermometer (a phase 4 row).
- Recommended: b as its own row with phase 4 clothing.
- Phase 4 (2026-12-06): b built as the default, with phase 4's rows (no row of its own); its readings are CS-65.

CS-60. **Grace and frost readings (EX-16, `temperature #33`).** Built: "new player" is a playtime stat under 1 minute
at the player's first join after the update; grace counts down only while online and is kept through death. Frost:
how far up the player the snow reaches, from the feet to the top of the deep snow pile, or of the snow layer and powder
snow column, the feet are in; standing on top of ordinary snow layers counts only the part above the walking surface,
so frost comes from sinking in (deep snow piles, powder snow) or falling in. Other players see it. Slim arms use the
same frost pixels, 3 px wide.
- a) As built.
- b) Count the whole snow depth under the feet too.
- Recommended: a.

Raised by phase 4 (`temperature #8`, `#18`, `#19`, `#28`, `blockrunner #29`, 2026-12-06) under EX-4: each was built
with its safe default, which stands until answered. Numbers are `[temperature.clothing]`, `[temperature.acclimation]`,
`[temperature.food]` and `[snow] deepSnowFrost*` keys in creativeelements-common.toml; tag lists in
`kubejs/data/creativeelements/kubejs/tags/temperature_tags.js`.

CS-61. **Clothing table readings (2.7).** Built: each piece is a quarter of a full set; "heat" and "cold" are above and
below comfortable's middle (50). Metal (iron, chainmail, gold, copper, compressed iron, Botania's manasteel,
terrasteel and elementium, Immersive Armors' heavy, warrior and steampunk, Create's copper diving gear and the goggle
helmets on them): -1 level in heat (none while on fire or in lava), -1.5 levels in cold, never pushing below the freezing
edge. Netherite and echo, and a partial Felsic or dragon set: 2 levels toward the middle, never past it. Leather, cloth and
fabric = the warm clothing tag (`#minecraft:freeze_immune_wearables`): +1 level in cold, nothing in heat. Full Felsic set:
never above the middle (and Fire Resistance, real slots only); full dragon set: always the middle. Untagged armor
(diamond, turtle, bone, wood, prismarine, cardboard, divine, slime, wither) does nothing in the table but still slows the
drift (EX-11). Cosmetic Armor Reworked slots count where the real slot holds nothing or untagged armor (temperature
only, not deep snow or powder snow, which need worn pieces). Cold Sweat insulation adds 0.04 levels a point, at most 2
levels, toward the middle only: sewn insulators, insulating curios and its insulating armor list, which the pack's
`config/coldsweat/item.toml` cuts to the hoglin and chameleon sets (leather and goat fur are the table's).
- a) As built.
- b) Other sets or numbers (owner's list).
- Recommended: a.

CS-62. **Hearth fuel audit (2.13).** Built (`config/coldsweat/item.toml`): clay and clay balls are no fuel; added heat
fuels by furnace burn time against coal 55 (blaze rod 80, blaze powder 40, fire charge 50, magma cream 40, coal coke
110, coal coke block 1000, blaze cake 200, Boiler and Hearth); cold fuels by the snowball (snow layer 10, snow block 90
since it is 9 snowballs, blue ice 2500, icicle 30, Icebox and Hearth), Cold Sweat's ice 250 and packed ice 1000 kept.
The tooltip is one gray line "Fuel: Hearth 55 heat, Boiler 55". The Hearth's area effect reaches the pack's body as a
share strength/10 of the way to comfortable's middle, like Cold Sweat's own.
- a) As built.
- b) Other values (owner's list).
- Recommended: a.

CS-63. **Food readings (2.13).** Built: Warmed, Chilled and Spicy are mob effects (milk does not remove them; interim
icons copied from the warm, chilly and burning level icons, EX-3). Warm food never lifts the body past comfortable's top
edge, cold food never past its bottom edge (the "cap per food"; a warm meal does nothing when already warm); a new warm
meal replaces Chilled and the other way round; Spicy (+2 levels, no cap) cancels every hot-side penalty (hunger, costly
sprinting, mining fatigue, slowness, weak attacks, no sprint, sweat, view sway, heat blur) but keeps heat damage, burning
hearts and the speed trade-off; at burning its heat damage comes every second (3x) and is not skipped on fire or in
lava; Fire Resistance and a full Felsic set still stop it. Lists by food dict key: warm = soups and stews, teas,
coffees, hot chocolate and cocoa (not bubble tea); cold = ice cream, popsicles, shaved ice, ice cubes and ice sickle,
smoothies; spicy = chili, curry, ghost pepper. Canned food is neither warm nor cold (chili stays spicy).
- a) As built.
- b) Cans count like their contents; or other lists.
- Recommended: a.

CS-64. **Cold Sweat bridge (waterskin, food).** Built: Cold Sweat's waterskin and food modifiers on its body
temperature are turned into the pack's: a drunk waterskin moves the body by its total (Cold Sweat body units x 0.5 =
points; a waterskin filled at the hottest water is about +25 points with one use), one poured over the head the same at
once; Cold Sweat's timed foods (soul sprout, -20 for 1 minute) become Chilled or Warmed for their time. A waterskin held
in the hotbar (Cold Sweat's carried-item temperature) is not bridged yet: phase 5 (waterskins and water temperature).
- a) As built.
- b) Spread a drink over 5 seconds as Cold Sweat does.
- Recommended: a.

CS-65. **Acclimation (CS-59 b, built as the default).** Built: every level edge moves toward where the player lives:
target half of (surroundings - 50), at most 10 points (2/3 of a level), from 0 to the most in 3 in-game days (1 hour
of play); it follows the raw surroundings, not clothing; kept through death; creative and spectator players do not
acclimate. API for phase 6 (`Acclimation`): `get`, `set`, `setMax` (a per-entity cap, for villagers' larger one),
`acclimateTo` (spawn acclimation), `tick`, `felt`, `level`; stored in persistent data, so any mob can carry it.
- a) As built.
- b) Reset on death; or a different cap or speed.
- Recommended: a.

CS-66. **Deep snow frost readings (`blockrunner #29`).** Built: a pile counts from 8 layers when the feet are more than
1/16 block under its top (warm boots on top, light and cold-adapted mobs never freeze from it); depth is the larger of
the pile's depth and the distance under the top (warm boots crouching: the distance only); pieces count from the feet up
(depth 4 boots, 8 leggings, 12 chestplate, 16 all four; powder snow 1 block boots and leggings, 2 or more blocks all
four), players only; mobs keep vanilla's any one warm piece (SN-H8). Pets (tamed animals, tamed horses and their kin)
take no freeze damage anywhere, powder snow included, but still slow. `[snow] deepSnowFrost` switches it off.
- a) As built.
- b) Pets freeze like other mobs in powder snow; only deep piles spare them.
- Recommended: a.


Raised by phase 5 (2026-12-06, rows `temperature #10` to `#16`, `#34` to `#36`, `blockrunner #32`) under EX-4: each
was built with its safe default, which stands until answered. All numbers are in `[temperature.water]`,
`[temperature.sources]`, `[temperature.wetness]` and `[temperature.kegs]`.

CS-67. **Water and wetness readings (2.9, 2.10).** Built: water is one level below the biome's seasonal level (biome
and season only), never above warm; warm and lukewarm oceans are warm. Standing in water moves the surroundings to the
water's temperature (all the way with the eyes under, halfway at the feet). Wetness: water soaks fully, rain up to half
at 5% a second (on top of the rain's own weather offset); fully wet feels half way from the surroundings to the water.
Drying takes 600 s at 0, 180 s at comfortable's middle, 45 s at 100 (twice as fast in the Nether, never in the End).
A sponge used while wet dries you (it becomes a wet sponge). Cold Sweat's own wetness keeps running for its dripping
particles only (it no longer changes anything).
- a) As built.
- b) Other numbers; or rain soaks without its weather offset.
- Recommended: a.

CS-68. **Heat source readings (2.11).** Built: each source pulls toward its own value by half the difference beside the
player, falling to nothing past 5 blocks, each wall between halving it; pulls add up, never past the warmest (or
coldest) source. Values: lava 100, fire 90, campfires 82.5, lit furnace and smoker 75, blast furnace 82.5, magma 75,
Nether portal 75, Farmer's Delight stove 75, Blaze Burner by heat (idle none, fading 75, kindled 82.5, seething 95),
blue ice 5, packed ice and powder snow 17.5, ice 25; burning mobs 90, fueled furnace minecarts 75. Tanks: Create tanks
per block by the fluid level, other tanks by how full they are, at half a block's pull; Create pipes and pumps by the
fluid they carry. A fluid left at Forge's default 300 K gives off nothing; water in a tank is the water temperature.
Power Grid devices count once they run 10 C over their ambient. Other mods' machines (Immersive Engineering furnaces,
and so on) are not listed yet.
- a) As built.
- b) Add machines or change values (config list `blocks`).
- Recommended: a, with machines added when the owner names them.

CS-69. **Waterskins (2.9, CS-64's open hotbar part).** Built: Cold Sweat's own skin value is the one value (water
minus 50); a skin filled from a cauldron takes the cauldron's water, from water elsewhere the water there warmed by
nearby sources. A drink moves the body toward the water at most 20 points (in the Nether only down, never below hot);
pouring it over the head does the same and soaks you at its temperature. Held in the hotbar or offhand, each skin pulls
the surroundings 10% toward its water (20% at most); Cold Sweat still drains a carried skin toward neutral. Cauldrons:
buckets, bottles and skins mix by levels; rain filling a cauldron is not tracked.
- a) As built.
- b) Spread a drink over time; or carried skins keep their temperature.
- Recommended: a.

CS-70. **Soul fire and lava (CSD-2, 2.10).** Built: soul fire never sets anything on fire; its 2 damage stays but as
cold (freeze) damage; a player in it cools 15 points a second, never below warm's middle (67.5). Soul flames as
sources pull toward 67.5 from both sides. Cold Sweat's Cold Soul Fire (freezing) is switched off at runtime while the
pack's rule is on. Lava: the body is at least hot at once and at least burning after 1 s (Fire Resistance stops the
damage, not the heat).
- a) As built.
- b) Soul fire deals no damage at all; or cools to warm's bottom edge (60).
- Recommended: a.

CS-71. **Sticky (`blockrunner #32`).** Built: the fluid tag `creativeelements:sticky` (Create chocolate, honey, the milk
tag); in it or after leaving it: Sticky for 30 s (15% slower, jumps at 70%), refreshed while in it, removed by water or
rain. Flowing chocolate is not in the tag (no dict id yet). Chocolate, honey and milk are warm (67.5) for someone in
them.
- a) As built.
- b) Other fluids or numbers.
- Recommended: a.

CS-72. **Diving sets and glass (`temperature #11`, `#34`).** Built: a full diving set is one helmet, one backtank and
one pair of boots from the `creativeelements:diving/*` item tags, tiers mixed allowed (Create copper and netherite,
Create Goggles helmets and backtanks). Glass: stained and modded glass sooted by fire or magma become plain dirty glass
(color lost); soul fire counts as fire for sooting.
- a) As built.
- b) A set must be one tier; stained glass only shatters.
- Recommended: a.

CS-73. **Kegs (`temperature #15`).** Built: the keg reads the block heat at its own position (world temperature plus
sources in reach) every 4 s; steps 1 freezing and cold, 2 chilly, 3 comfortable, 4 warm, 5 hot and burning; speed 75%
at the cold edge of its step to 125% at the warm edge. Vinery's cold storage keeps the old count.
- a) As built.
- b) Other speeds; or Vinery's cold storage reads the new scale too.
- Recommended: a.

Raised by phase 6 (2026-12-06, rows `temperature #9`, `#21` to `#25`) under EX-4: each was built with its safe default,
which stands until answered. The mob table for review (EX-14): [mob_temperature.csv](cold_sweat/mob_temperature.csv).

CS-74. **Mob ranges and the table (2.8, EX-14).** Built: a range is a shift of the comfortable level: cold -1,
temperate 0, warm +1, hot +2, none (immune). Mobs the rulings name have their kind; other mobs take the range their
spawn weight puts at least 60% of in one climate (cold, warm, Nether hot), else temperate; End spawners are immune.
Mobs with no natural spawns are temperate. Bees follow the bug rules (they are in both lists). Strays are generic cold,
husks generic warm; drowned and guardians feel water; wardens, elder guardians, vexes, allays, stonelings, canned
golems and gingerbread men are immune. Unlisted modded mobs at runtime: animals by size (narrower than 0.8 blocks is
small), water animals, villagers, monsters generic, everything else immune. Generic mobs (no ruling): +2 slowed, +3
slowed more and weak, never damaged.
- a) As built; review the table rows.
- b) Other ranges for named rows (edit the CSV or `[temperature.mobs] overrides`), or another threshold.
- Recommended: a.

CS-75. **Spawn acclimation and leather (EX-10).** Built: at a mob's first reading (new and already saved mobs alike, once)
animals and water mobs get up to 30 points, villagers and traders up to 45, pillagers, other illagers and witches up to
30: the shift that puts the middle of the biome's year at the middle of the mob's range. Mob acclimation does not drift
afterward. In cold biomes (cold, frozen, extreme cold, permanent winter) villagers, pillagers and witches get leather
(boots 90%; then chestplate 38%, leggings 38%, both 25%); each warm-clothing piece a mob wears counts 7.5 points on the
cold side, and the villager's acclimation is that much smaller. So a bare snowy-village villager stays chilly or better
on the worst night; leather drops at the vanilla mob chance.
- a) As built.
- b) Acclimation drifts toward where the mob lives now; leather never drops; existing mobs are left alone.
- Recommended: a.

CS-76. **Mob damage and Nether multipliers (EX-10).** Built: "1 heart every 10 s" is 2 damage every 200 ticks, the
frost or heat damage the player takes. Heat family, flesh mobs and magma cubes take 1.5x the damage 1.5x as often (3
every 133 ticks); the fire family 2x each (4 every 100 ticks cold, 4 every 50 ticks freezing). No mob temperature damage
on peaceful, never to tamed animals; Fire Resistance stops heat damage, Cold Sweat's Ice Resistance frost damage. The
fire family is also very slow and weak at cold and freezing (the table only lists damage there); magma cubes at chilly
jump 25% (the table skips chilly).
- a) As built.
- b) Literal table (no slowness with the damage), or other numbers.
- Recommended: a.

CS-77. **Undead and slimes (#21, #24).** Built: "cold" and "hot" are the felt levels cold and hot or past them (chilly
and warm do nothing); only plain skeletons and zombies turn (zombie villagers, Quark's Forgotten keep their kind); a
cold zombie turns into the entity in `[temperature.mobs] frostbittenId` (default `frostbittenbackport:frostbitten`)
and stays a zombie while that is not registered; cold skeletons shoot with 2.5x + 4 inaccuracy. Hot slimes split into
two of half their size; a slime or magma cube that cannot jump is also held still (Slowness VII).
- a) As built.
- b) Zombie villagers turn too; other aim or split numbers.
- Recommended: a.

CS-78. **Mob readings and cost.** Built: each mob is read every 40 ticks, staggered; mobs in one 8x8x8 cell with the same
sky and water state share a reading for those 40 ticks; heat sources count. Effects last 50 ticks and are renewed, so
they fade 2.5 s after the cause. Breeding stops by holding the adult's breeding cooldown (no food used up).
- a) As built.
- b) Read every 20 ticks; per mob, no shared cells; sources off for mobs.
- Recommended: a.

Raised by phase 7 (`temperature #17`, 2026-12-06) under EX-4: each was built with its safe default, which stands until
answered.

CS-79. **What freezes (2.12).** Built: "covered" water is a water source below the top block of its column where that
top block is not a fluid (below surface ice, a roof, leaves); water below open water never freezes. "Rivers included,
oceans not": no water in an ocean biome freezes by this rule, below ice or under a roof (fish and ocean life keep their
water). The freeze test is the steady temperature at the water (biome, season, height or underground; no weather or
time of day) with heat sources, at 25 (the top of cold) or colder; also block light under 10 and no magma near, as
vanilla and the melting system ask. So frozen, extreme cold and permanent winter biomes freeze all year, cold biomes
from Late Autumn to Early Spring, temperate ones only high up; deep cave water stays liquid.
- a) As built.
- b) Read the full world temperature (weather and night count), or freeze at 10 (freezing level) only.
- c) Oceans also freeze below their ice (not under roofs).
- Recommended: a.

CS-80. **Thaw and hysteresis.** Built: ice the rule could have made (covered ice touching water, in a place whose coldest
season could freeze) thaws at 40 (the top of chilly) or warmer; between 25 and 40 nothing changes, so a block never
flips on one edge (a cold biome's spring and autumn hold, its summer thaws from the water face). Surface ice stays
Serene Seasons' season melt and the melting system's sources; ice in warm biomes (builds) is never thawed by this rule.
- a) As built.
- b) No thaw at all (frozen water stays until a source or the season melt reaches it from above).
- Recommended: a.

CS-81. **Speed and cost.** Built: an ice block looks at one random face per random tick and freezes covered water there by
25% (thaws by 25%): about 27 minutes per neighbor at randomTickSpeed 3, so a pond under ice freezes about one block deeper
per half hour. Covered water with no ice beside it (under a roof) is found by one column look per chunk every 16 ticks,
at most 16 blocks below the top (about every 3.4 minutes per column, then 25%). Frozen ocean warm patches (the open water
between icebergs) let 25% of vanilla's freeze rolls through, so they close about 4 times slower than the sheet freezes
elsewhere; world generation keeps them.
- a) As built.
- b) Faster (50%) or slower (10%); patches at vanilla rate (1) or never (0). All are `[temperature.freezing]` keys.
- Recommended: a.

Raised by the 26.4 backports part A (`creative-split #2`, `temperature #20`, `#29`, `#30`, 2026-12-06) under EX-4: each
was built with its safe default, which stands until answered. Built from 26.4-rc-1 (EX-6).

CS-82. **The Frostbitten's icicle.** Built: its own weapon item, Sharp Icicle (`frostbittenbackport:sharp_icicle`, the
26.4 icicle item texture), +1.5 attack damage and -2.0 attack speed (Farmer's Delight's knife numbers on stone), 4
uses; a Frostbitten's hits never wear it, a player's break it after 4. A Frostbitten without an ice ball holds one 15%
of the time (`[frostbitten] icicleChance`); it drops like any held zombie item (8.5%). The pack's icicle stays
Immersive Weathering's block item (FB-5, FB-8), which has no durability.
- a) As built.
- b) It holds the pack's icicle instead (no durability, no knife damage), or another chance.
- Recommended: a.

CS-83. **Ice ball recipe.** Built: "2 snow + 2 ice in an X" reads snow as the Snow item (the layer, `minecraft:snow`,
worth one snowball here): snow and ice on the diagonals of a 2x2 grid make 1 ice ball. Hammering an ice ball on the
cutting board (or with the hammer in the grid) gives 2 ice cubes (FB-1), with Immersive Engineering and Neapolitan.
- a) As built.
- b) Snowballs or snow blocks instead of layers, or more than 1 ice ball.
- Recommended: a.

CS-84. **Frostbitten spawns.** Built: the vanilla cold biomes get 26.4's weights from the jar's own biome modifiers
(10 in snowy plains, snowy slopes and jagged peaks; 25 in ice spikes, frozen river, frozen peaks
and both frozen oceans), groups of 4; every other snowy biome (Terralith's) gets 10 and Terralith's ice caves 50
(26.4's ice caves weight) through `mob_spawns.json` rules `frostbitten_snowy` and `frostbitten_ice_caves`.
- a) As built.
- b) Other weights, or no spawns outside the vanilla biomes.
- Recommended: a.

CS-85. **Two effects named Freezing.** 26.4's Freezing (`frostbittenbackport:freezing`, from potions and Frostbitten hits)
and Creative Elements' freezing body temperature level (`creativeelements:freezing`) both show as "Freezing" in the effect
list, JEI and JEED.
- a) Keep both names (built).
- b) Rename the temperature level (for example "Frozen") or the 26.4 effect.
- Recommended: b, the temperature level, so the 26.4 name matches the potions ("Potion of Freezing").

CS-86. **Who turns in powder snow.** Built: only vanilla zombies (to Frostbitten), husks and drowned (to zombies) and
skeletons (to strays, vanilla) turn; zombie villagers and zombified piglins do not (26.4), nor other mods' zombies or
skeletons. Any armor piece in `#minecraft:freeze_immune_wearables` (leather and the pack's warm clothing) stops it, and
leaving the snow cancels a running conversion, skeletons included (1.19.2 skeletons kept turning once started). Deep
snow that Creative Elements counts as powder snow (8+ layers over the feet) counts here too. Switches:
`[conversions] powderSnow`, `skeletonLeather`.
- a) As built.
- b) Other mods' zombies turn too; deep snow does not count.
- Recommended: a.

CS-87. **Looks that 1.19.2 cannot match.** Built: a baby Frostbitten uses Baby Mobs' 26.1 baby zombie mesh with the
26.4 baby texture, and no frost layer (26.4); without Baby Mobs it is the scaled adult. The Freezing effect sheds 26.4's
snowflake particles (sent from the server every 10 ticks on average) beside 1.19.2's colored potion swirls, which an
effect cannot replace without a mixin.
- a) As built.
- b) Hide the swirls for Freezing (a mixin on the effect particle color).
- Recommended: a.

Raised by the 26.4 backports part B (`temperature #31`, `#32`, 2026-12-06) under EX-4.

CS-88. **Thick icicle base.** FB-6 and FB-7 give both icicles the attached base at length 4 and up (2/3 of thin, 1/3
of thick columns). Built for the thin (26.4) icicle only: Immersive Weathering's icicle block has no `attached` state,
and adding one means a mixin into pointed dripstone's state definition (Immersive Weathering's icicle subclasses it)
plus a pack blockstate with the base model; no thick column shows a base yet. The thick base model needs no new
texture (26.4's `icicle_top` and `icicle_side` over the thick segment).
- a) Leave thick icicles without a base (built).
- b) Add the state by mixin and the pack blockstate, with the 1/3 share.
- Recommended: b, as its own row with an in-game check of Immersive Weathering's growth and falling.

CS-89. **Sharp icicle look.** Part A's Sharp Icicle uses 26.4's `item/icicle.png` unchanged. The pack's icicle item is
Immersive Weathering's in the 26.4 palette (FB-8), a different shape in the same colors, so the two look alike in a
hotbar. Frostbitten Backport alone also has its own 26.4 icicle item with the very same texture as the Sharp Icicle.
- a) Keep both as they are (built); the names differ ("Sharp Icicle", "Icicle").
- b) Merge the Sharp Icicle into the icicle (26.4's Frostbite holds the plain icicle), giving the icicle item the knife
  damage.
- c) A distinct Sharp Icicle texture (art need).
- Recommended: a until the owner looks at both in game.

CS-90. **One icicle item, two icicles (FB-5).** Built: Immersive Weathering's icicle item places its own (thick) icicle
or the 26.4 (thin) one; a segment added to a column keeps that column's type (neither hangs from the other), a new
column is thin with `creativecompat-common.toml [icicles] sharedItemThinChance` 0.5. The server decides, so a thin
placement shows thick on the placing client for one tick. The 26.4 icicle item is merged into Immersive Weathering's
(hidden, drops and stacks swap). *Reading* of "breaking a stage 1 will cycle the types randomly": the type of a column is
fixed while it stands; picked up and placed again, it is drawn again. Immersive Weathering's own growth from snow keeps
making thick icicles; thin ones grow under packed ice (26.4).
- a) As built.
- b) Other chance; or breaking a length 1 icicle swaps the block type in place.
- Recommended: a.

CS-91. **Which columns get the base.** Built: the share is picked by a hash of the column's first segment (FB-7 "random
amount"), so a column keeps its answer while it grows and regrows the same way. The 26.4 rule (every column, at any
length) is `frostbittenbackport-common.toml [icicles] baseMinLength = 1`, `baseShare = 1.0`; the pack values are the
defaults (4, 0.6667).
- a) As built.
- b) A true random draw each time a column reaches length 4 (needs a stored flag per column).
- Recommended: a.

CS-92. **Crevasse lids in the pack (FB-3, FB-4).** Checked in Immersive Weathering 1.2.10: thin ice always holds water
(its fluid is a water source) and only cracks from a fall of more than 0.5 blocks or, standing on it, 1 in 15 a tick;
water resets fall distance. So 26.4's air gap under the lid cannot be kept (the lid would leak water into it) and a
fall through the lid onto the next layer can never crack it. Built: each crevasse column is water up to its lid; edge
columns of crevasses of 30 or more columns get 1 or 2 more layers under the lid 40% of the time, already cracked twice
(FB-4's fallback), so breaking through takes about 2 more cracks per layer.
- a) As built.
- b) Other numbers (size, share, layers, crack stage).
- Recommended: a; tune after the scratch run.

CS-93. **The 26.4 ice caves biome.** Built as data only (`frostbittenbackport:ice_caves`): 26.4's spawns (Frostbitten for
Frostbite), colors, carvers, 26.4's ice crystals, snow patches, icicle clusters and crevasses with brittle ice. Not
generated anywhere: 1.19.2 places a new cave biome only through a biome source mod, and the pack disables it anyway.
Not ported: 26.4's ice cave ore variants and its ice band surface rule (vanilla ores stand in), large icicles
(packed ice spikes) and the new cave music (no music). 26.4 also gave packed ice itself new sounds; only the new packed
ice blocks use them.
- a) As built.
- b) Port the large icicles and surface bands for Terralith's ice caves too.
- Recommended: a.

CS-94. **Overlapping recipes.** 26.4's snow bricks and packed ice bricks use the same 4-block square as Immersive
Weathering's snow bricks and Architects Palette's polished packed ice. Built: those two crafting recipes are removed;
the Immersive Weathering snow brick set comes from 26.4 snow bricks in the stonecutter (slabs and vertical slabs 2),
the Architects Palette polished packed ice set, pillar and chiseled packed ice from 26.4 packed ice bricks (Architects
Palette's own packed ice stonecutting stays). Their other crafting recipes stay. Frostbitten Backport's recipes come
from KubeJS scripts in its jar (as in part A), so the mod alone without KubeJS has none.
- a) As built.
- b) Keep the old square recipes and give the 26.4 bricks another one.
- Recommended: a.

CS-95. **Icicles in worldgen (FB-5).** Built: in Immersive Weathering's icy biomes half of its icicle clusters become
26.4 icicle clusters (its placement with a 1 in 2 filter each, the 26.4 one simplified: 26.4 lengths 3 to 5 at the
center), so a cluster's type is random. Terralith's ice caves get 26.4's ice crystals (on packed ice, ice, blue ice
and snow block) and the crevasses, plus strays at 26.4's weight 10; no 26.4 icicle clusters or snow patches there
(EX-14), Terralith keeps its own.
- a) As built.
- b) 26.4 icicle clusters in Terralith's ice caves too; other shares.
- Recommended: a.

Raised by snow step S6, snow drifts (`biomes #18` to `#21`, `loot-tables #4`, 2026-12-06) under EX-4: each was built
with its safe default, which stands until answered. How it works: [creative_worldgen.md](creative_worldgen.md) 4c.

CS-96. **Where the frozen corpse lives.** Built: it is a Corpse mod corpse, like the ancient corpses. Creative
Worldgen's drift feature builds it from NBT (no compile link to Compat or Loot); Creative Compat's corpse code gives it
the look, the name "Frozen Corpse", no decay and the rising (`corpse/FrozenCorpses`, `FrozenCorpseRender`); Creative
Loot's first-open hook rolls its table (`corpse/frozen`). Without the Corpse mod no corpse generates.
- a) As built.
- b) An entity of its own (in Frostbitten Backport or Creative Worldgen) with its own loot screen.
- Recommended: a (the corpse screen, live armor and decay rules already exist).

CS-97. **Mountain depth.** SD-6 lets drifts replace dirts, so ground that turns into snow is the tag
`creativeworldgen:snow_drift/ground`: dirts, snow blocks, powder snow, cryosol and permafrost. Stone and ice are never
carved: on bare rock a mountain ball only fills a hollow (up to 1 block) and is shallower than 40 to 64 layers, and the
spot search prefers enclosed hollows.
- a) As built.
- b) Also carve stone (and packed ice) in the mountain and marsh groups, so balls reach their depth anywhere.
- Recommended: a; look at the depths in CWG-12.

CS-98. **Reading of the shapes.** Built: snowfields and forest patches rise at most 1 block and dig whole blocks for
the rest (6.6.3: 12 layers = 1 block dug + 4 on top, 24 = 2 dug + 8); balls are flush with the spot's ground, dig
their depth and keep a remainder under a block on top; mounds are raised 1 or 2 blocks in a dome over the same bowl;
the rim thins to 1 layer. Rim outline wobbles; snowfields are stretched (0.65 to 1) and get 1 or 2 deep spots up to
24 layers. No snow wall taller than a block next to its neighbor. Forest chunks roll the patch first, then the ball;
mountain chunks the ball, then the mound; at most one drift per chunk.
- a) As built.
- b) Other profiles (say it in the CWG-12 review).
- Recommended: a.

CS-99. **Plants and dug columns.** Built: a small plant on an undug column becomes a Snow! Real Magic snowy plant; on a
column whose ground was dug out it is snowed over (a held plant would float on snow and pop). Tall plants are snowed
over, both halves.
- a) As built.
- b) Keep plants: never dig a column that has a plant.
- Recommended: a.

CS-100. **Corpse looks and armor.** Built: stray, Frostbitten and Frostbitten with frost a third each (config weights);
a stray corpse wears boots and a chestplate at 50% each, leather or (1 in 4) iron, 20% to 80% worn; Frostbitten
corpses wear nothing. The stray's frost: lower half of the leg frost with boots, upper half of the arm frost with a
chestplate, 0.25 px out from the limb as the Frostbitten's own frost layer. The corpse lies at the bottom of the deepest middle column of balls and mounds
with at least 16 layers there; spot 1 in 10 (WD-H5).
- a) As built.
- b) Other weights or armor (leather only, more pieces).
- Recommended: a.

CS-101. **Cold equipment table (`loot-tables #4`).** Built: `creativeloot:chests/cold_equipment` (one warm piece: any
freeze-immune wearable or leather, boots most often; 1 to 3 cold supplies) feeds the frozen corpse only. The row's
"for most cold biomes" (structure chests in cold biomes) is left for the loot review; the row stays In progress.
- a) As built; cold-biome chests in the loot review.
- b) Inject it now into every chest of structures in cold biomes.
- Recommended: a.

CS-102. **Rising.** Built: the risen stray and Frostbitten get no random gear (no finalizeSpawn: no bow, no ice ball,
never a baby); the bare stray carries a saved, synced flag added to vanilla's stray by a Compat mixin (gated on the
Corpse mod). The minute counts from when the corpse is found empty with its loot already rolled, in loaded time. A
frozen corpse never decays or despawns before that.
- a) As built.
- b) Risen mobs with normal spawn gear (strays with bows).
- Recommended: a.

CS-103. **Tags and limits.** Built: the drift biome groups are biome tag JSONs in the Creative Worldgen jar (Terralith
entries optional), not KubeJS keys, to avoid a Creative Common dictionary rebuild; the block tags go through
`global.tags`. Only `#creativeworldgen:type/ruin` structures may overlap (ruined portals, ocean ruins and the rest may
not, WD-H2). Deep traps for the spawn radius and the corpse are balls and mounds. Passive mobs never start inside a
trap through Creative Elements' deep snow spawn rule (chunk generation included; cold-adapted animals on top).
- a) As built.
- b) Move the biome lists to KubeJS with dictionary keys; let ruined portals overlap too.
- Recommended: a.
