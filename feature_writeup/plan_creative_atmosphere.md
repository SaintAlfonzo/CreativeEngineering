<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Atmosphere plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The one running record for Creative Atmosphere (`creativeatmosphere`,
the planned merge of Creative Calendar and Creative Elements): temperature and Cold Sweat, snow, seasons and weather,
and the physics and immersion work those two jars own. Row status and row text stay in `todo.csv`.

Rows: `python3 tools/todo.py find --plan plan_creative_atmosphere.md --open`. Open decisions:
[plan_creative_atmosphere_decisions.md](plan_creative_atmosphere_decisions.md). Merge analysis:
[design_creative_environment.md](design_creative_environment.md). What Cold Sweat contains and how it overlaps the pack:
[cold_sweat.md](cold_sweat.md).

**Where to look:** open work is section 13, the merge is section 14. Sections 1 to 12 are the former Cold Sweat and snow
plan (`plan_cold_sweat.md`, moved here 2026-12-15); their section and ruling numbers are unchanged, so older references
still resolve. That work was finished on 2026-12-13 (owner): every rework row was built and at Testing or later.

**Merged on 2026-12-05** (owner: "snow and cold sweat should be merged into 1 plan"): the snow plan (itself merged on
2026-12-04 from the snow drift plan and design doc, the Snow! Real Magic rows of
[plan_combined_other_jars.md](old_plans_need_execute/plan_combined_other_jars.md) and the snow rules of
[plan_1.3.1.md](plan_1.3.1.md) section 10). Snow is section 6; ruling and question ids are unchanged.

**Release:** snow steps S2 to S4 were part of 1.3.1 and still are. They build in the same jar steps as that plan.

## 1. Order

**Built (2026-12-06, rows at Testing; see section 7):** phases 0 to 7, snow steps S1 to S4 and S6, both 26.4 backport parts
(EX-6). Open: S5 (the in-game checks, one full scratch run), the art needs (EX-3) and `temperature #26`.
Temperature phases build in order; rows inside a phase can go in any order unless noted. Snow steps (S) run beside them.

| Step | Work | Rows | Target | Waits on |
|---|---|---|---|---|
| S1 | Two failed tests (6.5) | `mod-integration #15`, `#23` | Creative Compat | nothing |
| S2 | Snow on ice (1.3.1 step 1) | `mod-integration #61` | Creative Common, KubeJS tags | nothing |
| S3 | Deep snow (1.3.1 step 3), in this order | `blockrunner #26`, then `mod-integration #59`, `blockrunner #27`, `#28`, `#29`, `mod-integration #63`; any time: `blockrunner #24`, `mod-integration #60` | Creative Compat (see the note below) | `blockrunner #29`: phases 2 and 4; `mod-integration #63`: nothing |
| S4 | No jar needed | `blockrunner #30`, `#31`, `mod-integration #64` | KubeJS | nothing |
| S5 | In-game checks still open on built rows | `mod-integration #13` to `#26` | game | owner asks for a run |
| S6 | Snow drifts (6.6), unpinned 2026-12-05 | `biomes #18` to `#21` | Creative Worldgen, Creative Loot | `blockrunner #26`; `#21`: `temperature #20` |
| 0 | New mod Creative Elements; the parts listed in section 5 move into it first | `creative-split #1` | Creative Elements | nothing |
| 1 | Add the jar: configs, item merges, tags, loot, potions, names (cold_sweat.md section 4) | `largecontent/mod-additions #77` | pack | nothing |
| 2 | The scale and the world temperature, checked on the height graph before the rest is tuned | `temperature #1`, then `#2`, `#3`, `#4`; `#5` (graph) with them | Creative Elements | phase 0 |
| 3 | What the player feels and sees | `temperature #6`, `#7`; art `#26` | Creative Elements | phase 2; art confirmed (2.6), textures still to build |
| 4 | Clothing, food, Hearth fuel | `temperature #8`, `#18`, `#19`, `#28` | Creative Elements, KubeJS | phase 2; `#28` also needs `blockrunner #30` |
| 5 | Water, fluids, wetness, heat sources | `temperature #10` to `#16`, `blockrunner #32` | Creative Elements | phase 2 |
| 6 | Mobs | `temperature #9`, `#20` to `#25` | Creative Elements | phases 2 and 4; `#20`: the 26.4 release (2.8) |
| 7 | Water freezing and frozen oceans | `temperature #17` | Creative Elements | phase 2 |

**Execution rulings (owner, 2026-12-06, AskUserQuestion), for the unattended run:**

| # | Ruling |
|---|---|
| EX-1 | Execute the whole plan in order, over as many sessions as it takes; one code agent at a time |
| EX-2 | Phase 0 moves the code now, item physics and surface included, even though the item physics 2 and Shocked sessions have uncommitted work in those files; those sessions rebase onto the Creative Elements paths |
| EX-3 | Art rows (`temperature #26`, Frostbitten and heat-treated glass textures) are skipped: logic is built on existing vanilla or upstream textures, and each art need is listed for the owner |
| EX-4 | Unattended: no prompts mid-run; a new question gets the safe default, is noted in the decisions doc, and work goes on with the rows it does not block |
| EX-5 | Headless checks only per phase (check_all, javac harnesses); rows end at Testing with test ids; one full scratch run over every built row at the end |
| EX-6 | 26.4 backports (`creative-split #2`, `temperature #20`, `#29` to `#32`) are built now from the installed 26.4 rc1, to be rechecked against the release |
| EX-7 | Cold Sweat moves into `mods/` at phase 1, with its world temperature modifiers off until phase 2 replaces them |
| EX-8 | The phase 2 graph (`temperature #5`) does not gate: it is made, linked here for review, and the run goes on; the numbers stay in config |
| EX-9 | Player temperature damage (2.6) can kill on normal and hard difficulty, never on peaceful |
| EX-10 | Mobs: "villagers spawn with frequent leather gear and a large equivalent acclimation otherwise, all villagers spawn with enough gear and acclimation to survive in their village biome. animals get decent acclimation for the biome they spawn in too, enough to keep them alive if it makes sense for that animal. nether mobs take 1.5x damage and 1.5x faster damage rate, and fire mobs take 2x for each" (2.8) |
| EX-11 | Body drift: 1 level per 15 s. Standing in snow, sky access and no armor speed it up; armor slows it by piece count (full standard armor without temperature tags: 40% slower), warm clothing slows it more, cool clothing less; a minor effect next to insulation (config values) |
| EX-12 | Default display: -50 to +50 centered on comfortable (2.1); other units stay player options |
| EX-13 | Readings confirmed: Felsic heat immunity (and the Felsic set also gives Fire Resistance), arid height steps of 128, frozen ocean patches, CS-33 trade-off numbers |
| EX-14 | Defaults confirmed: FB-1 2 ice cubes, storm peak noise +/- 4, modded mob ranges by spawn biome (table for owner review). Snow patches are dropped from the pack (ported in Frostbitten Backport, not generated in Terralith ice caves; replaces the FB-3 reading) |
| EX-15 | Release: this plan ships in 1.3.1 (temperature included) but stays its own plan; it is not merged into plan_1.3.1.md (owner, 2026-12-06) |
| EX-16 | Grace: new players only (first join of that world after the update) get 1 hour of playtime, counted across leaving and rejoining, without temperature damage; effects, HUD and slowdowns work as normal. On that first join a chat message shown only to that player explains the grace period |

*Reading:* phase 0 moves the surface and snow code (section 5) out of Creative Compat. Snow steps built before it go
into Creative Compat and move with it; built after it they go into Creative Elements.

Code findings for `mod-integration #59` to `#61` and `blockrunner #24`:
[plan131_snow_blockrunner.md](briefs/plan131_snow_blockrunner.md). Its fixes for E1 (8 layers become a snow block) and E34
(one layer slows) are replaced by SN-1 and SN-3.

## 2. Rules

From the owner's notes (chat 2026-12-04), except lines marked *reading*, which are the agent's interpretation and can be
corrected at any time. A question that changes the result has an id (CS-n) in the decisions doc.

### 2.1 Scale and levels

- One 0 to 100 scale; all behavior follows it. Celsius, Fahrenheit, Kelvin and a plus/minus scale around the center
  (for example -10 to +10) only change how it is shown.
- Seven levels: freezing 0 to 10, cold to 25, chilly to 40, comfortable to 60, warm to 75, hot to 90, burning to 100.
  "1 level" is 15 points.
- Effects follow body temperature, which drifts toward the surroundings.
- *Reading:* "temperate" as a temperature in the notes means comfortable.

### 2.2 World temperature

Factors apply in this order; each one is an offset measured in levels, and offsets add up (a hot biome at midnight is
warm). The Nether, the End and cave biomes set the temperature; only fluids and heat sources change it after that.

| # | Factor | Rule |
|---|---|---|
| 1 | Dimension | The Nether is always hot, its flesh biome warm. The End is always cold |
| 2 | Biome and season, weather, time of day, height | Overworld from 16 blocks below the surface up (default), or from y48 up (config): 2.3 and 2.4 |
| 3 | Underground | Overworld below that line: 2.5 |
| 4 | Fluid the player is in | 2.10 |
| 5 | Heat and cold sources | 2.11. Smallest effect, applied last |

### 2.3 Biome, season, weather, time

| Biome | Temperature |
|---|---|
| Arid | hot all year |
| Tropical | hot; warm in the dry season |
| Dry | warm; hot in the wet season |
| Temperate, snows only in winter | chilly in winter, warm in summer |
| Cold, snows late autumn to early spring | cold in winter, chilly in the rest of autumn and spring |
| Snows all year | cold; freezing all year in cold mountains, ice spikes and other extreme ice and snow biomes |

Temperate biomes are comfortable in spring and autumn, cold biomes in summer. Permanent-season islands follow their own
season; biomes without a season type are comfortable. The season types are the pack's own
([weather.md](weather.md), [weather_by_biome.md](weather_by_biome.md)).

| Weather (only with sky access) | Effect | Cannot go below |
|---|---|---|
| Rain where it actually falls | about 1 level colder | cold |
| Snow | about 1 level colder | freezing |
| Thunder in temperate and colder biomes | about 2 levels colder | cold |
| Blizzard | about 2 levels colder | freezing |
| Thunder, even without rain, in warm, arid, dry and tropical biomes | about 1 level colder | |

Time of day, the same in every biome: a quarter of the day around noon is comfortable (no change), a quarter around
midnight is chilly (1 level colder), with a smooth curve over the two quarters between. Not in the Nether or the End, not
below y48, not without sky access.

### 2.4 Height

Height cools players and mobs. Since CS-197 (11.16) it never decides rain or snow: the table's "Cold at" column is
the climate's fixed height snowline, from which precipitation is always snow. The build limit is y320.

| Biome | Chilly at | Cold at | Freezing at |
|---|---|---|---|
| Cold | | | y192 |
| Chilly | | y192 | above the build limit |
| Temperate | y192 | build limit | build limit + 64 |
| Arid, dry, tropical, seasonless | build limit | build limit + 128 | build limit + 256 |

*Reading:* the notes put the last row's steps at 128 blocks above each other.

### 2.5 Underground

A cave biome sets the temperature and overrides depth:

| Cave biome | Temperature |
|---|---|
| Lush caves, underground jungle | warm |
| Dripstone caves, deep caves, deep dark | chilly |
| Ice caves, frostfire caves | cold |
| Desert caves, thermal caves | hot |
| Mantle caves | burning |
| Andesite, diorite, granite, tuff, fungal, infested caves | by depth |

Otherwise by depth, changing evenly between the heights:

| Surface biome | y48 down | Then |
|---|---|---|
| Hot-ish | to y-16: from the warmer surface temperature to the warm edge of comfortable | the shared part below |
| Temperate | to y32: from comfortable to the middle of chilly; to y-16: back to the edge of comfortable | the shared part below |
| Cold-ish | to y-16: from the colder surface temperature to the edge of comfortable | the shared part below |

Shared part: y-16 to y-32 comfortable to the edge of warm; y-32 to y-48 to the edge of hot; y-48 to y-64 to the edge of
burning.

Surface height is averaged per chunk and saved when the chunk generates, before structures, trees and other features.
Existing chunks save it on first load.
The graph (`temperature #5`): height up the side, temperature across, several biomes, one per config option.
Graph for review (EX-8; drawn by `tools/temperature_graph.sh` from the built rule classes and config defaults):
[temperature_by_height.png](cold_sweat/temperature_by_height.png). Readings built into it: CS-48 to CS-51.

### 2.6 Effects on the player

Each hot and cold level is its own effect with a flame or snowflake icon and a tooltip listing everything it does. A more
extreme level also has all the effects of the milder ones on its side.

| Level | Adds |
|---|---|
| Freezing | no sprinting, frozen hearts, ice overlay, 1 heart of frost damage every 3 seconds |
| Cold | Mining Fatigue, Slowness, shivering, slower attacks (20%), lower jumps |
| Chilly | hungry faster, slower bow draw (20%), visible breath |
| Comfortable | nothing |
| Warm | hungry faster, costly sprinting and jumping (50% more hunger), minor sweating (white drips like water) |
| Hot | Mining Fatigue, sweating, view sway, weaker attacks (15%) |
| Burning | sprinting at the normal hunger cost (jumping still costly), heat blur, burning hearts, 1 heart of fire damage every 3 seconds that does not stack with fire or lava damage |

No heat level slows; the heat side's movement change is the speed trade-off (warm 5%, hot 10%, burning Speed III);
burning may sprint (CS-217, 11.20, replacing the hot Slowness and burning no-sprint of this table).

- HUD (owner, 2026-12-05): the icon is on whenever the temperature is not comfortable and shows body and
  surroundings when they differ. The temperate icon shows only when the two temperatures differ and one of them is
  temperate; when both are temperate nothing is shown. The Thermometer (a curio) gives more
  detail: hovering over the icon in the inventory then shows exact numbers and acclimation. Power Grid's Thermometer
  block is renamed "Wire Thermometer".

Art (`temperature #26`; tools of `texture-tooling #2` built). Picked sheets:
[levels_picked.png](cold_sweat/levels_picked.png) and [level_marks.png](cold_sweat/level_marks.png) (the owner's own-skin
sheet is not kept in the repo). Earlier option sheets: [temp_icon_options.png](cold_sweat/temp_icon_options.png),
[base_cold.png](cold_sweat/base_cold.png), [base_hot.png](cold_sweat/base_hot.png),
[round_outline_cold.png](cold_sweat/round_outline_cold.png), [art_candidates.png](cold_sweat/art_candidates.png),
[thermometer_levels.png](cold_sweat/thermometer_levels.png), [burning_hearts.png](cold_sweat/burning_hearts.png).

- Level icons (owner, 2026-12-05): the vanilla round advancement frame recolored with one block or item palette per
  level, with a 1 px outline around the frame in a darkened copy of the palette. Freezing lapis lazuli, cold blue ice,
  chilly permafrost (snowflake from Cold Sweat's Ice Resistance icon, doubled); warm blaze rod and hot pumpkin (the Buzzier
  Bees Sunny icon, as is), burning red nether bricks (the flame from vanilla's Fire Resistance icon, doubled). Made at
  4x (112 px) from the 28 px frame, each icon with a 1 px outline: freezing the background's 2nd color from the center,
  cold and chilly that color darkened to 70%, warm, hot and burning 82% of the background's average color.
- HUD marks (owner, 2026-12-05): a globe for the environment temperature (the Supplementaries globe without its gold
  stand, 50 px on the 112 px icon) and the player's skin head plus its hat layer for the player's temperature (40 px),
  at the bottom right, pushed 8 px past the icon corner. When the two differ the icon is shown with the mark of each;
  otherwise the blank icon is shown. When the player's skin cannot be loaded the Steve head is used. Chestplate marks
  are dropped. The chosen marks sheet (owner, 2026-12-05: globe, own-skin head, Steve head) shows the owner's skin, so it
  is not kept in the repo; [level_marks.png](cold_sweat/level_marks.png) is the same with Steve. The jar draws the player
  head icon itself from the loaded skin (face plus hat layer, 40 px at this scale) instead of shipping a texture.
- Comfortable (temperate) level icon (owner, 2026-12-05): the sun on a round frame recolored with the cactus palette, the
  icon outline 82% of the background average like the hot levels. The seven-level set with it is the icon set going
  forward. Options considered: [temperate_options.png](cold_sweat/temperate_options.png). Hot has the flame, like
  burning, not the sun (owner, 2026-12-05, [level_tweaks.png](cold_sweat/level_tweaks.png) tweak A); chilly keeps the
  snowflake. Freezing gets the vanilla frozen heart and burning the heart recolored with the lava palette as a badge at the
  top left, 36 px on the 112 px icon, 4 px in from the corner (owner, 2026-12-05; options in
  [extreme_overlays.png](cold_sweat/extreme_overlays.png)). Final preview:
  [final_preview.png](cold_sweat/final_preview.png). **The seven level icons with these marks and badges are
  confirmed (owner, 2026-12-05).** Left: build the textures and the player-head drawing, with `sources.csv` rows.
- Trade-offs (owner note, 2026-12-05): hotter levels give speed and colder levels give resistance, as a trade-off for
  their penalties (`temperature #27`).
- **Temperature trade-off** (CS-33, owner, 2026-12-05): "small flat bonus for chilly/cold/warm/hot, speed 3 for burning
  and resistance 3 for freezing". *Agent defaults:* speed +5% warm, +10% hot; damage reduction 5% chilly, 10% cold;
  Speed III at burning, Resistance III at freezing.
- Thermometer level textures: drawn by the owner (the 8 Cold Sweat states do not fit 7 levels).
- Hearts: vanilla's frozen heart for every cold use (Cold Sweat's frozen heart art is not used). Burning hearts: vanilla's
  frozen heart recolored with the lava palette.

### 2.7 Clothing

Each piece moves the temperature toward a point; the values are for a full set. Insulation sewn on adds or subtracts on
top. Clothing and armor also work in cosmetic slots, with a tooltip saying so.

| Set | In heat | In cold |
|---|---|---|
| Metal | about 1 level cooler, except in fire or lava | about 1.5 levels colder, not past the edge of freezing |
| Netherite, echo | about 2 levels cooler, not past comfortable | about 2 levels warmer, not past comfortable |
| Leather, cloth, fabric | | 1 level warmer |
| Comfortable equipment (aprons, desert-style hats; CS-194) | 1 level toward comfortable | 1 level toward comfortable |
| Felsic | immune (*reading* of "warm immune") | as netherite |
| Dragon, full set | immune | immune |

### 2.8 Mobs

"+n" is how many levels a mob is outside its own comfortable range.

- **Animals** (`temperature #9`): feel fewer factors (no time of day, no height) and get a flat 1 level pull toward the
  middle of their range. **Superseded 2026-12-14 (owner, R8 in [plan_scratch_fixes_1213.md](plan_scratch_fixes_1213.md)):**
  "animals do feel height temps and spawn acclimation builds that in. animals are not prevented from reaching
  freezing, but frost damage only occurs in extreme cold biomes like iceburgs, ice spikes, frozen mountain biomes,
  etc." Not built yet; R11 (same plan, 2026-12-14): frost damage in a frozen-biome tag and from real frost sources (powder snow, permafrost) anywhere; the 1 level pull stays but no longer caps; animal heat unchanged. Small animals (chicken, rabbit, fox, bees): +1 no breeding, +2 slowed, +3 1 heart every 10 s.
  Large animals (cow, pig, sheep, horse): +1 nothing, +2 no breeding and slowed, +3 slowed. Pets follow their size and
  never take damage. Neutral animals (wolves, bears, llamas) follow the animal rules.
- **Water mobs**: feel only the water they are in; +2 and +3 slowed, no breeding; never damaged.
- **Villagers, pillagers, witches** (`temperature #22`): +1 nothing, +2 slowed (villagers stop breeding), +3 1 heart
  every 10 s. In cold biomes they spawn in leather: boots 90%, then chestplate, leggings or both about 38/38/25%, no
  helmets. The armor is drawn only when MCA is installed (vanilla villagers have no armor layer).
- **Skeletons** (`temperature #21`): cold ones get Slowness and worse aim; a 5% chance a minute to turn into a stray
  when cold, and they turn after 30 s freezing. Warm ones are unaffected.
- **Zombies** (`temperature #21`): cold ones get Slowness and Weakness; 5% a minute to turn Frostbitten when cold, and
  they turn after 30 s freezing. Hot ones get Slowness and Weakness; 5% a minute to turn into a husk when hot, and they
  turn after 30 s burning, which puts them out.
- **26.4 backports** (owner, chat 2026-12-05: "any 26.4 backports will be in a new mod called frostbitten backport"):
  the Frostbitten and every other 26.4 backport go into the new mod Frostbitten Backport. Reference textures from
  26.4-rc-1: formerly `cold_sweat/mc264_rc1/`; since 2026-12-12 an untracked copy in `frostbittenbackport_assets/reference/` (Mojang files stay out of git, row creative-split #17).
- **Ice ball and Freezing** (owner, 2026-12-05): both are backported. "ice ball should be 2 snow + 2 ice in an x
  pattern, hammer on the cutting board similar to ice to ice cubes". The cutting board part: FB-1 below.
- **Powder snow conversions** (owner, 2026-12-05): backported with leather armor blocking; the temperature-based
  conversions above stay.
- Compared with the pack on 2026-12-05: Immersive Weathering has icicles, thin ice and snow bricks, Architects Palette
  has polished, chiseled and pillar packed ice, Terralith has `ice_caves` and `frostfire_caves` cave biomes. Sheets:
  [icicles](cold_sweat/icicle_compare_26.4.png), [ice crystal](cold_sweat/ice_crystal_26.4.png),
  [ice blocks](cold_sweat/ice_blocks_compare_26.4.png).
- **26.4 blocks** (owner, 2026-12-05): packed ice bricks and ice crystals are added; "keep all 26.4 decorative blocks
  and make iw/ap versions either an alternate recipe if one is already defined for those and/or a stonecutter recipe
  from the 'vanilla' set". "icicle item from iw for the icicle item in the pack, but 26.4 ships the vanilla texture"
  (*reading:* the pack has one icicle item, Immersive Weathering's, recolored per FB-8; Frostbitten Backport alone uses
  the 26.4 texture).
- **Ice caves** (owner, 2026-12-05): "port biome, disable in pack and move crystals/cold mob spawns in terralith ice
  caves". Crevasses and snow patches: FB-3 below.
- **Ice ball hammering** (FB-1, 2026-12-05): hammering an ice ball on the cutting board gives ice cubes (*agent
  default:* 2).
- Sheets for these: [icicle lengths](cold_sweat/icicle_lengths_26.4.png) (26.4-rc-1 code grows icicles to 4),
  [brittle and thin ice stages](cold_sweat/brittle_thin_stages.png), [crevasse](cold_sweat/ice_crevasse_26.4.png) and
  [snow patches](cold_sweat/ice_cave_snow_patches_26.4.png) (the last two drawn from the feature data).
- **Brittle ice** (FB-2, owner, 2026-12-05): "port brittle ice behavior in backport, disable and use iw thin ice in pack".
- **Crevasses and snow patches** (FB-3, owner, 2026-12-05): "port both, add crevasses in terralith caves w/ iw thin ice
  in the pack, add random thickness to crevass ice in some spots (edges of large crevasses, takes multiple steps to
  break through)". *Reading:* snow patches go into Terralith's ice caves too.
- **Thick crevasse ice** (FB-4, owner, 2026-12-05): "stacked blocks, ensure 1 block of fall momentum will damage a thin
  ice, otherwise spawn predamaged". Thick spots are stacked thin ice; falling 1 block onto the next layer must damage
  it, and if that cannot be ensured the lower layers generate already damaged (check Immersive Weathering at build).
- Floor icicles, both mods: [icicle_floor_iw_vs_26.4.png](cold_sweat/icicle_floor_iw_vs_26.4.png).
- Icicle lengths, both mods: [icicle_lengths_iw_vs_26.4.png](cold_sweat/icicle_lengths_iw_vs_26.4.png). The pack uses both:
  FB-5 below.
- **Icicle facts** (read in the 26.4-rc-1 and Immersive Weathering 1.2.10 classes, 2026-12-05): 26.4 grows a column to
  4, Immersive Weathering's growth code searches to 7; cave generation and stacking by hand are not held to those. 26.4's
  attached base is the first segment of a column whose support is not an icicle (set on placement and by the cave
  cluster); Immersive Weathering has none. All lengths 1-7: [26.4](cold_sweat/icicle_pairs_26.4.png),
  [Immersive Weathering](cold_sweat/icicle_pairs_iw.png).
- **Frozen corpse look** (WD-H7, owner, 2026-12-05): "disrobed stray, give me a isometric render of it laying down. also
  show with the frostbitten frost layer. both frostbitten variants will be used laying down"; parts mixed on: Frostbite
  clothes and frost layer. Preview: [frozen_corpse_lying.png](cold_sweat/frozen_corpse_lying.png). Which become corpses, and the
  clothes: WD-H8 below.
- **Frozen corpse looks** (WD-H8, owner, 2026-12-05; replaces the clothes of WD-H7): "disrobed stray, frostbitten with
  and without frost layer. on stray, frost layer should be split between boots and chestplate, and only show when the
  corpse spawns with armor in those slots, and disappears once the corpse is looted and the armor disappears from the
  corpse"; "no clothes on stray". The 26.4 frost layer only has pixels on the legs and arms, so *reading:* the leg part
  goes with boots, the arm part with the chestplate. Preview:
  [frozen_corpse_stray_armor.png](cold_sweat/frozen_corpse_stray_armor.png).
- 26.4 attached icicle base, drawn in parts: [icicle_attached_how.png](cold_sweat/icicle_attached_how.png).
- **Corpses rising, chest frost** (owner, 2026-12-05): "empty frozen corpses rise to a frostbitten or bow-less/clothless
  stray once fully looted and past the despawn timer. frozen corpses w/ stray texture and chestplates on should only
  show the top half of the frost overlay." *Reading:* a stray corpse rises as the stray, a Frostbite corpse as the
  Frostbitten. Timer: 1 minute (FC-1). Preview: [frozen_corpse_stray_top_frost.png](cold_sweat/frozen_corpse_stray_top_frost.png).
- **Player frost overlay** (`temperature #33`, owner, 2026-12-05): "the frost overlay should be applied to players
  after they fall/walk into powedered or snow layers (4 layers for boots, 1.25 for lower chestplate, 1.75 for upper
  chestplate) for ~15 seconds or until their state goes to warm or above which melts in instantly". *Reading:* 1.25 and
  1.75 are blocks of snow reached; "melts in instantly" is melts instantly. With or without armor (FC-2). The depths are replaced below. Preview:
  [player_snow_frost_stages.png](cold_sweat/player_snow_frost_stages.png).
- **Both icicles** (FB-5, `temperature #31`, owner, 2026-12-05): "1 palette will be chosen, both will generate and place
  from the same icicle item. both show as 'icicle' in wthit at stage 1-2, but after that the 26.4 shows 'thin icicle' and
  the iw shows 'thick icicle'. coords dont determine which one starts, its random on worldgen and placing and breaking a
  stage 1 will cycle the types randomly". *Reading:* stage is column length. Palette: the 26.4 one (FB-6). Recolored previews (textures
  in [cold_sweat/icicle_swap/](cold_sweat/icicle_swap/)):
  [thin in thick palette](cold_sweat/icicle_pairs_26.4_in_iw_palette.png),
  [thick in thin palette](cold_sweat/icicle_pairs_iw_in_26.4_palette.png).
- **Corpse timer** (FC-1, owner, 2026-12-05): 1 minute.
- **Frost overlay fit** (FC-2, owner, 2026-12-05): "can you shrink both overlays slightly to be 'painted' on top of the
  armor/skin? boots look fine on armor, the rest bulge out and clip the player. swapping armor on and off should clear
  this effect." *Reading:* it shows with or without armor, flush on whichever surface is there.
- **Icicle palette and base** (FB-6, owner, 2026-12-05): "26.4 palette, the icicle base only shows after an icicle
  reaches lv 4, on a random amount of thin and thick icicles". *Reading:* length 4 and up, thin and thick alike; the
  share that gets it: FB-7 below. Sheet: [icicle_chosen_palette.png](cold_sweat/icicle_chosen_palette.png). Shared item
  icon in that palette, [icicle_item_preview.png](cold_sweat/icicle_item_preview.png) (accepted, FB-8).
- Player frost with arms out: [player_snow_frost_arms_out.png](cold_sweat/player_snow_frost_arms_out.png).
- **Base share** (FB-7, owner, 2026-12-05): "2/3 thin, 1/3 thick". *Reading:* of columns of length 4 or more, 2/3 of
  thin and 1/3 of thick ones get the base.
- **Icicle item icon** (FB-8, owner, 2026-12-05): recolored to the 26.4 palette.
- **Frost overlay depths** (owner, 2026-12-05; replaces 4 layers, 1.25 and 1.75 above): the renders "all look good. set
  the depth to add snowy feet to 2 layers, 10 layers for hands, 12 for shoulders". *Reading:* how far up the player the
  snow reaches, in 2 px layers (8 to a block).
- **Frostbitten** (`temperature #20`): Minecraft 26.4's Frostbite, ported and renamed. Ice ball item and projectile,
  freezing hits, walks on powder snow, own spawns in cold biomes and ice caves. Sometimes spawns holding an icicle that
  hits like a stone or copper knife, has 4 durability, and never breaks while a Frostbitten holds it.
  Upstream state (web search 2026-12-05): the Frostbite first appeared in Java Edition 26.4 Snapshot 3 (2026-10-06);
  26.4 is not yet fully released, release candidate 1 came out on 2026-12-03 and the release is scheduled for 2026-12-08.
  *Reading:* port from the released 26.4.
- **Creepers** (`temperature #25`): same damage, knockback scaled from 0.25x (freezing) to 3x (burning).
- **Bugs** (`temperature #25`; spiders, silverfish, cave spiders, centipedes, cockroaches, flies, bees): ignore time of
  day, height and depth. Chilly: Slowness I, Weakness I; cold: Slowness III, Weakness II; freezing: barely move or bite;
  burning: Slowness I; otherwise heat does nothing.
- **Slimes** (`temperature #24`): comfortable at comfortable. Jumps 25% lower at chilly, 50% lower at cold, none at
  freezing; 10%, 25%, 50% higher at warm, hot, burning. Hot slimes split into smaller ones (10% a minute hot, 30%
  burning) down to the smallest, with no death animation or particles.
- **Magma cubes** (`temperature #24`): comfortable at hot. 25% higher jumps at burning, 25% lower at warm, 50% lower at
  comfortable, none at cold or colder; any but the smallest take damage when freezing.
- **Nether mobs** (`temperature #23`):

| Level | Fire family (blaze, strider, ghast, wither skeleton, bone serpent, foxhound, laviathan) | Heat family (piglins, hoglins, warped toad, crimson mosquito, straddler, dropbear) |
|---|---|---|
| Burning | fine | 1 heart every 10 s |
| Hot | fine | fine |
| Warm | slowed | fine |
| Comfortable | slowed, weak | slowed |
| Chilly | very slow, weak | slowed, weak |
| Cold | 1 heart every 10 s | very slow, weak |
| Freezing | 1 heart every 5 s | 1 heart every 10 s |

- **Flesh mobs**: burn in fire but not from burning heat; growing Slowness and Weakness at comfortable and colder; frost
  damage when freezing.
- **Immune**: endermen and every End mob, phantoms, golems and other constructs, bosses.

### 2.9 Waterskins and drying

- A waterskin takes the temperature of the water it is filled from. A neutral skin is chilly water.
- Water cauldrons keep their temperature, to and from a waterskin; mixing averages it.
- In the Nether they only help against burning, bringing you back to hot.
- Drying starts once there is no water or rain; after that only temperature sets the speed. Faster in the Nether, never in
  the End. A sponge or burning removes wetness. Any full diving set ignores wetness, even without air.

### 2.10 Water and other fluids

Water keeps a constant temperature, changing only with the season (instantly).

| Where | Water |
|---|---|
| Warm oceans, desert and arid biomes | warm |
| Tropical, dry and other warm biomes | comfortable |
| Temperate biomes | chilly |
| Chilly biomes | cold |
| Cold biomes | freezing |

- Cauldrons and waterlogged blocks have water temperature. A placed bucket takes the biome's current temperature.
- Create washing wets the player at the water's temperature.
- Heat sources near water warm it; sources up to 5 blocks under it, through blocks, count 3 times as much.
- Lava: hot at once, burning after 1 second; it gives off heat.
- Other fluids apply their temperature only to someone in them. All fluids in pipes and tanks give theirs off, including
  fluids without a block (those get a set value). In large tanks the heat follows the fluid level, so one lava bucket does
  not heat a whole tank; in Create tanks, every block full of fluid gives off heat.
- Chocolate, honey and milk are warm, and leave the player sticky instead of wet: Slowness I and lower jumps until
  water touches you or 30 seconds pass (`blockrunner #32`).

### 2.11 Heat sources

- Sources reach 5 blocks by default: fluid pipes and tanks, lava, campfires, running furnaces and machines. Power Grid
  devices give off heat in step with their own heat value.
- Values come from heat and cold sources reaching the player through air and passable blocks, like the pack's radiant
  melting ([melting.md](melting.md)). Worked out only when needed, and only between the player and the sources,
  with walls weakening the heat. Nothing is saved in the air.
- Skipped when it cannot change the result: heat in the Nether, cold in cold biomes, anything in the End, or a target
  already at that temperature.
- Sources include pipes and tanks of hot fluid, Nether portals, lit furnaces, smokers and campfires, running machines,
  power blocks and accumulators, burning mobs, fueled furnace minecarts.
- Every block has one heat value. It replaces Brewin' and Chewin's own keg heat, affects keg speed, and is shown in
  WTHIT. Kegs keep their five temperature steps, read from the new scale, so no recipe changes.
- Soul flames pull everything within 5 blocks toward warm, heating cold places and cooling hot ones; other Cold Sweat
  soul mechanics stay, with an endothermic tooltip.

### 2.12 Freezing water

Cold Sweat's own freezing and ice-drop settings are off. The pack's rules:

- Water below surface ice, or without sky access (rivers included, oceans not), freezes in a frozen enough biome.
- Frozen oceans: vanilla's warmer patches (temperature modifier `frozen`, 0.2) that keep icebergs from freezing into
  one flat sheet are replaced by slow freezing water (*reading* of the owner's note).

### 2.13 Hearth and food

- No potions in the Hearth. Clay is not cold fuel. More warm and cold fuels, all values audited, and a tooltip with the
  fuel amount.
- Warm foods raise the temperature 1 level and cold foods lower it 1 level, for 3 minutes.
- Spicy foods add 2 levels of heat with no cap and cancel every heat penalty except damage. If that reaches burning, its
  damage stacks with the burning damage and ticks 3 times as often.
- No sleeping while body temperature is hot, burning, cold or freezing.

### 2.14 Adding the mod

- Goat fur: Cold Sweat's item stays; Wardrobe's merges into it. Hoglin hide: Nether's Delight's stays; Cold Sweat's
  merges into it.
- Renamed: "Hearth Smokestack", "Heating Boiler".

## 3. What Cold Sweat already provides

Read in the decompiled 2.4.5 source; not run.

| Need | In the mod |
|---|---|
| Replace the world temperature | Every factor is a separate modifier (biome, elevation, shade, cave biome, blocks, seasons). `DefaultTempModifiersEvent` and `Disabled Temperature Modifiers` in `main.toml` swap them for the pack's. No fork looks needed |
| Scale | Body temperature runs -100 to 100, world temperature in Minecraft units. The 0 to 100 scale needs a conversion in pack code. Units shown: Fahrenheit and Celsius only |
| Acclimation | Built in: shifts the player's freezing and burning points over time. Nothing shows it to the player |
| Effects | Shivering, frozen hearts, ice overlay, slower movement and mining, weaker knockback, heat blur, fog and sway exist. They follow body temperature smoothly, not levels |
| Surface height | Averages 49 points around the player. Counts player builds |
| Wetness and drying | Drying speed already follows temperature; burning dries the player; `Drying Items` lists the sponge |
| Waterskin | Fills from water blocks, cauldrons and tanks |
| Block heat | Scans a cube 7 blocks around each player, with walls weakening the heat |
| Fuel and potions | `item.toml` lists all fuels (clay ball 37, clay 333 as cold fuel) and has `Allow Potions in Hearth` |
| Mobs | `Enable Entity Climates`, off by default |

## 3.9 Glass and soul fire rulings (2026-12-06)

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| CSD-1 | "glass blocks/panes 'melting' near warm blocks shatter into shards" | Only lava, fire and magma count: lava within 2 blocks, fire and magma on contact; contact turns glass dirty, near shatters; tinted and heat-treated glass exempt (`temperature #34`, `#35`) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| CSD-2 | "soul fire should burn backwards" | Endothermic: cools what it burns (2.12 soul flames), flames drawn pointing down; the cooling stops at warm, never below (`temperature #36`) | 2026-12-06 | AskUserQuestion 2026-12-06 |

## 4. Related rows and rulings

| Row or doc | Relation |
|---|---|
| Section 6 (snow), `blockrunner #29`, `#30` | Deep snow frost and the warm clothing audit. Both touch the clothing table (`temperature #8`); `blockrunner #29` waits for phases 2 and 4 (SN-H18) |
| `blockrunner #21` | Less fall damage in passable layers, snow included; SN-H4 (6.3) sets the snow half |
| `tooling/scratch-1115-follow-ups #23` | Jumping, falling and boots in layers; SQ-PS15B-24 fails (a cow still climbs out of a snow trench) |
| `loot-tables #4` | Warm boots in a cold equipment loot table; also feeds the frozen corpse (`biomes #21`) |
| `blockrunner #22`, `#23`, `#25`, `creative-compat-publish #35` | No snow part: honey, crops, cobwebs and the Fleet-Footed view. They share the snow brief and stay in 1.3.1 with SNOW-D4 to D6 |
| [weather.md](weather.md) 3.4 | Snow line at the build limit (owner, 2026-10-11), replaced by 2.4 |
| `alcohol/brewinport #2` | The current keg heat and cold tags, replaced by 2.11 |
| `tooling/scratch-1115-follow-ups #20` | Melting. Not changed by this plan |
| `gear/tuning #11` | Diving gear for every tier; all of it counts for drying |

## 5. Creative Elements (new mod)

Owner, 2026-12-04: temperature and the pack's world physics move out of Creative Compat into a new mod, Creative
Elements (id `creativeelements`), row `creative-split #1`. Move list from a read of the code on 2026-12-04 (counts are
Java classes):

| Part | From Creative Compat | Config and data |
|---|---|---|
| Temperature (new) | none, built here | own `[temperature]` sections |
| BlockRunner and pass-through | `surface/` (56), mixins `BlockRunner*`, `*Pass*`, `*Sink*`, `LayerJump`, `SnowLayer*`, `Srm*`, `Iw*Layer*`, `IwLeafPileReplace`, `LeafPilePath`, `McaLeafPilePath`, `BambooLeafDrop`, `BoatIceFriction`, `FramedDoubleCamoOrder`, `SuppFodderFall`, `IeSawdustFall`, `FallingBlockWaterSplash`, `SnowMob`, `SnowPath`; `mobs/FleetFootedFov` | `[surface]`, `[boat_friction]`, `[fleet_footed]`, `passthrough_tags.js`, `blocktags.js` rows |
| Melting | `melting/` (4), mixins `MeltingBlockState`, `BiomeMelt`, `VanillaLightMelt`, `EndFire`, `IwSnowMeltSrm` | `[melting]`, `melting_tags.js` |
| Item physics and burning | `itemphysic/` (5), mixins `ItemPhysicServer`, `CampfireItemBurn` | `[item_physics]`, `item_physics_tags.js`, `kubejs_startup/creativecompat/item_physics.js`, tags `physics/*` |
| Gravity | `gravity/LowGravity`, mixins `LowGravity*`, `CreateGravity*` | its config section |
| Explosions | `shrapnel/` (4) | `[shrapnel]` |

- Rare Ice leaves melting: worldgen and a basic loot table go to Creative Worldgen, its loot tables to Creative Loot
  (mixins `RareIceNoInsert`, `RareIceLightMelt`).
- Hooks Creative Common offers to these parts (`BurnBursts`, `StuckInBlock.register`, the JEI burning rows) stay where
  they are or move with their reader; checked when the move is built.
- Creative Calendar keeps the seasons; Creative Elements reads them. The snow line code (`SeasonTypes.applySnowRules`)
  is replaced by the height rule (2.4).
- Not listed by the owner, left for the move session to raise: electrified blocks and Shocked (Creative Common
  `effect/Shock*`, being built in another session), Create fan processing (Creative Engineering).
- Config moves need `MovedKeys`-style carry-over so players keep their settings, and ids that change need swap lists.

## 6. Snow

Rules ruled on 2026-12-02 and 2026-12-05. They replace the full-layer rule of `creative-compat-publish #31` (8 layers
stood on by anyone).

### 6.1 Terms and depth table

A **pile** is a column of snow layers; 8 layers fill one block. **Stand height** is where a player without leather boots stands: pile layers / 2, rounded down, in 2 px layers above the pile's base. **Depth** is the number used for slowdown and armor: the same halved value, capped at 16. The **sink** below the surface keeps growing to 3 blocks (48 layers).

| Pile layers | Stand height (layers) | Depth | Walk speed | Leather armor against frost |
|---|---|---|---|---|
| 1 | 0 (the ground) | 0 | 1.00x | none (no frost) |
| 2-3 | 1 | 1 | 0.95x | none |
| 4-5 | 2 | 2 | 0.91x | none |
| 6-7 | 3 | 3 | 0.86x | none |
| 8 (1 block) | 4 | 4 | 0.81x | boots |
| 16 (2 blocks) | 8 (1 block) | 8 | 0.63x | boots, leggings |
| 24 (3 blocks) | 12 | 12 | 0.44x | boots, leggings, chestplate |
| 32 (4 blocks) | 16 (2 blocks) | 16 | 0.25x | all four |
| 40 (5 blocks) | 20 (sink 2.5 blocks) | 16 | 0.25x | all four |
| 48 (6 blocks) | 24 (sink 3 blocks) | 16 | 0.25x | all four |
| over 48 | pile height minus 3 blocks | 16 | 0.25x | all four |

Walk speed is `1 - 0.75 x depth / 16` (equal steps, confirmed in SN-20). The armor column is for players; mobs follow
SN-H8.

### 6.2 Behavior added on 2026-12-05

From the question round of 2026-12-05 (rulings in 6.3). Lines marked *reading* are the agent's interpretation.

| Topic | Rule |
|---|---|
| What counts as a pile | Only the unbroken column of `minecraft:snow` cells, Snow! Real Magic snow-holding cells (plants, fences, slabs, stairs) included. A snow block or any solid block is the base; powder snow is counted on its own |
| Head covered | Treated like powder snow. *Reading:* the powder snow view when the eyes are inside, no suffocation damage |
| Falling in, bare feet | Fall damage shrinks with the distance sunk and is gone from 1 block of sink. The fall keeps going, slower, and can pass stand height, stopping at most 3 blocks under the surface (*reading:* never under the pile's base) |
| Under stand height | No horizontal movement until back up to stand height, by climbing or digging |
| Climbing, bare feet | Slow climb against the side of the pile at half the rate of a warm-boot wearer. *Reading:* under stand height holding jump climbs without needing a side |
| Warm boots, crouching | Down to the same floor as a bare player (stand height); slowdown and frost use the current distance under the surface. Steps are on world half blocks; releasing crouch catches at the next step down |
| Mobs | Everything not cold-adapted freezes, villagers included; pets are slowed and never damaged (SN-H19). Any one warm piece protects a mob. A rider's slowdown follows the mount; the rider freezes only if their own feet are under the surface |
| Spawning | Deep piles: only cold-adapted mobs, on the surface; nothing spawns inside a pile. *Reading:* deep means over 8 layers, and up to 8 the old R14 stands |
| Items, arrows | Unchanged: they rest on top |
| Storm piling | Everywhere, paths, farmland and structures included. Peak 32 layers, varied by noise (agent default: +/- 4 layers) |
| Natural snow height | Per biome, varying inside its range in a Perlin noise pattern (table below). Ordinary snowfall builds up to it (SN-H20) |
| Storm snow melt | Snow a blizzard piled above the natural height melts after a storm whatever the temperature: starts 5 real minutes after the storm, excess gone in about one in-game day (20 minutes). Player-placed and worldgen snow is never touched by this, so storm columns need a marker |
| WTHIT | Speed and layers, for example "Walk: 0.81x (8 layers)" |
| Warm and cool clothing | Tooltip "Warm clothing" on freeze immune items and a JEI information page; the same for cool clothing (`temperature #28`). *Reading:* cool clothing is what cools in heat in the clothing table (2.7) |
| Snow recipes | 1 snow layer and 1 snowball craft into each other and are worth the same. 8 layers mined with silk touch drop 8 snow layers. The other recipes of SN-15 and SN-17 stand |
| Snow on ice | Allowed everywhere, natural snowfall included |
| Drip sides | Skipped for blocks in a Compat tag `no_snow_drip` holding `#minecraft:snow` |

| Biome snows | Natural snow height (layers) | *Reading:* season type in 2.3 |
|---|---|---|
| Only in winter | 1-3 | temperate, snows only in winter |
| Half the year | 3-6 | cold, snows late autumn to early spring |
| Cold biomes | 6-10 | snows all year |
| Frozen biomes | 12-18 | the freezing-all-year ones (cold mountains, ice spikes, other extreme ice and snow biomes) |

### 6.3 Rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| SN-1 | "8 layer snow blocks turn into a 'snow layer block' shown identically to a snow block in wthit/in_game" | open | Keep `minecraft:snow[layers=8]`; it looks and reads (name, WTHIT) like a snow block, drops unchanged | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-2 | "snow layers should have a real depth of about half the layer depth" (with the 1 to 32 layer examples) | clear | Table 6.1; layers between 8 and 32 interpolate the same way | 2026-12-02 | chat 2026-12-02 |
| SN-3 | "1 layer is the same as walking across the ground" | clear | One layer: stand on the ground, no slowdown (answers SNOW-D7) | 2026-12-02 | chat 2026-12-02 |
| SN-4 | Piles over 32 layers; later "a mob can fall up to 3 blocks below snow at 6+ blocks of layers" | conflict | Sink grows to half the pile, at most 3 blocks (48 layers and up); slowdown and armor still cap at 2 blocks deep (before the same day: sink stopped at 2 blocks) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-5 | Natural piling (replaces SNOW-D1) | open | Storms pile to 32 layers | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-6 | "2 blocks sunk in snow layer blocks and powdered snow have a slowdown of .25"; later "powderred snow fall speed should be vanilla fall speed, and horizontal walk speed .25" | clear | Layer piles reach 0.25x at depth 16; powder snow walks at 0.25x horizontally at any depth and keeps the vanilla powder snow fall speed (the later message) | 2026-12-02 | chat 2026-12-02 |
| SN-7 | "the snow block layer and any layers higher than 8 apply the frost effect" | open | Full vanilla freezing, its own slowdown included (stacks on the depth slowdown) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-8 | "4 layers deep needs boots, 8 ... leggings, 12 ... chest, 16 ... full leather" | open | Each value is a threshold: depth 4-7 boots; 8-11 boots and leggings; 12-15 adds the chestplate; 16 all four | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-9 | Armor in powder snow | open | "powdered snow is only a full block, so 1 block needs boots/leggings and 2+ blocks needs a full set": 1 block of powder snow needs boots and leggings, 2 or more blocks deep need all four | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-10 | Which armor counts | open | Any item in vanilla `freeze_immune_wearables`, counted per slot; "audit clothing/armor and add freeze immune tags" | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-11 | Mobs | open | Mobs freeze too: same sink, slowdown and frost; light mobs still stand on top; snow-adapted mobs immune | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-12 | "leather boots allow standing on top of all snow layers and powdered snow blocks, falling when crouching ... standing ... at each 0.5 block interval, and quick crouches dropping to the next half block" | clear | As quoted: hold crouch falls at the powder snow rate, a quick crouch drops to the next half block | 2026-12-02 | chat 2026-12-02 |
| SN-13 | "climbing up powdered snow at the falling rate" in layer piles | open | Same in layer piles | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-14 | Ordinary snow block | open | "stays solid, 1 layer visual sink" (2 px camera and model sink) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-15 | "snow block now crafted from 9 snowballs"; "drop 4-8 snowballs, need 9 to craft" | clear | 9 snowballs craft a snow block (the 2x2 recipe goes); mined without silk touch it drops 4 to 8 snowballs | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-16 | "any warm shoes should allow walking on snow (check for snow shoes ...)" | clear | Any freeze-immune footwear walks on snow layers and powder snow (replaces "leather boots" in SN-12). No snowshoe item turned up in the item dumps; no new item, tag existing boots (`wardrobe:snowy_boots` and the audit's finds) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SN-17 | "3 snow blocks as 'xxx' craft to 24 layers" | clear | Replaces the 3 snow blocks -> 6 layers recipe | 2026-12-02 | chat 2026-12-02 |
| SN-18 | "a layer can be crafted to a snowball" | clear | 1 snow layer -> 1 snowball | 2026-12-02 | chat 2026-12-02 |
| SN-19 | "add freezing immunity to all mobs that makes sense" | clear | Every mob that sensibly resists cold gets freeze immunity; the audit lists them | 2026-12-02 | chat 2026-12-02 |
| SN-20 | "the rest of the defaults are good" | clear | Confirmed: equal speed steps, both pieces for one block of powder snow, equal drop chances 4 to 8, WTHIT 1.00x line on one layer | 2026-12-02 | chat 2026-12-02 |
| SN-H1 | "Unbroken snow column" | open | What counts as a pile: 6.2 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H2 | "treat like powdered snow when head is entirely covered" | clear | 6.2 head covered | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H3 | "Slow side climb"; "Half the boot rate" | open | 6.2 climbing | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H4 | "reduce by depth, 1 block of sink eliminates fall damage, but falling continues slower until stopped at 3 blocks deep (max sink)"; "below stand height, no horizontal movement allowed"; "Until back up" | clear | 6.2 falling in and under stand height (replaces R2 for snow) | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H5 | "Same floor as bare" | open | 6.2 warm boots | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H6 | "World half blocks" | open | 6.2 warm boots | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H7 | "All freeze" | open | 6.2 mobs | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H8 | "Any warm piece" | open | 6.2 mobs | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H9 | "Mount slows" | open | 6.2 mobs | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H10 | "pile everywhere, special melting rules for blizzard snow above normal height that melts it faster after a short period after a snowstorm ends" | clear | 6.2 storm piling and storm snow melt | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H11 | "thunderstorm snow melts outside of temperature rules" | clear | 6.2 storm snow melt | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H10/11 height | "define vanilla max natural snow height. new max snow height should hover around this value (or a different, probably higher value) by a few layers in a perlin noise pattern. blizzard snow(not player placed) will melt faster after a period when above this 'natural' height"; "Storm snow only"; "5 min wait, 1 day" | clear | 6.2 natural snow height and storm snow melt | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H10/11 ranges | "natural snow height is defined per biome. any biome only snowy in winter has a natural snow height of 1-3 layers. any biome snowy for half the year have a natural snow height of 3-6, cold biomes have anatural snow height of 6-10, frozen biomes have a natural snow height of 12-18."; "use defined ranges"; storm peak "32 with noise" | clear | 6.2 biome table and storm piling | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H12 | "Cold mobs on surface" | open | 6.2 spawning | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H13 | "Rest on top" | open | 6.2 items | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H14 | "drop 8 layers, snow layer and snowball are craftable into each other and worth the same" | clear | 6.2 snow recipes | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H15 | "speed and layers" | clear | 6.2 WTHIT | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H16 | "tooltip ('Warm clothing'), and jei page. mirror for cool clothing too" | clear | 6.2 warm and cool clothing | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H17 | "snow and cold sweat should be merged into 1 plan" | clear | This plan. `blockrunner #29` waits for Cold Sweat (SN-H18) | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H18 | "Wait for Cold Sweat" | clear | `blockrunner #29` is built after phases 2 and 4 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H19 | "Pets never damaged" | clear | Deep snow slows pets and never damages them | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SN-H20 | "Snowfall builds it" | clear | Ordinary snowfall builds to the biome natural height; storms go on to 32 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SNOW-D3 | "Everywhere" | open | 6.2 snow on ice | 2026-12-05 | AskUserQuestion 2026-12-05 |
| SNOW-D2 | "Compat tag" | open | 6.2 drip sides | 2026-12-05 | AskUserQuestion 2026-12-05 |

### 6.4 Rows

| Row | Covers | Jar or target |
|---|---|---|
| `mod-integration #59` | SN-1 | Creative Compat |
| `mod-integration #63` | SN-5, SN-H10, SN-H11, SN-H20; needs code, since Snow! Real Magic does not stack on a full 8-layer cell (snow_real_magic.md R5) | Creative Compat, SRM config |
| `blockrunner #24` | SN-3 | Creative Compat |
| `blockrunner #26` | SN-2, SN-4, SN-6 (layers), SN-11, SN-H1 to H4, H12, H13, H15 | Creative Compat |
| `blockrunner #27` | SN-6 (powder snow) | Creative Compat |
| `blockrunner #28` | SN-12, SN-13, SN-16, SN-H3, H5, H6 | Creative Compat |
| `blockrunner #29` | SN-7 to SN-9, SN-11, SN-H2, H7 to H9 | Creative Compat |
| `blockrunner #30` | SN-10, SN-16, SN-19, SN-H16 audit and warm tooltip; items are tagged from the audit, the list is reported at hand-over | KubeJS tags |
| `temperature #28` | SN-H16: warm and cool clothing tooltips and JEI pages | KubeJS |
| `mod-integration #60`, `#61` | SNOW-D2, SNOW-D3 | Creative Compat, Common, KubeJS tags |
| `blockrunner #31` | SN-14 | KubeJS tags |
| `mod-integration #64` | SN-15, SN-17, SN-18, SN-H14, with other recipes that make or unpack a snow block | KubeJS recipes and loot |
| `loot-tables #4` | Note for the loot review: cold equipment table with warm boots (not a build step here; the row stays in its own plan) | Creative Loot |

### 6.5 Snow! Real Magic

Built 2026-11-25. How it works, rulings R1 to R20 and the test list: [snow_real_magic.md](snow_real_magic.md). Rows:
`mod-integration #13` (umbrella) and `#14` to `#26`.

#### Failed tests

Run r1204 ([results](testing/scratch_run_2026-12-03b.md)). Neither cause is proven.

| Test | Row | Result |
|---|---|---|
| SQ-SRM-07 | `mod-integration #15` | Snow within 3 blocks of magma in 36 columns. Possible cause: storm piling is not checked for magma (snow_real_magic.md 4b) |
| SQ-SRM-13 | `mod-integration #23` | No snow layers formed in plain rain; blizzards in thunder work |

#### Older rulings the snow rules touch

| Ruling (2026-11-24) | Now |
|---|---|
| R2: full fall damage into snow | Replaced by SN-H4 |
| R5: 8 layers stay a layer; storms stop at 8 | First half stands (SN-1); storms now pile to 32 (SN-5) |
| R13: a blizzard skips a column that has 8 layers | That check has to follow the new cap (`mod-integration #63`) |
| R14: mobs spawn on snow up to 8 layers | Deeper piles: only cold-adapted mobs, on the surface (SN-H12) |

Tests SRM-05 (wading speeds) and SRM-11 (storm cap) check the old rules; rewrite them when `blockrunner #26` and
`mod-integration #63` are built.

### 6.6 Snow drifts

Deep patches of snow layers in snowy biomes, part of Creative Worldgen. Held by the owner on 2026-12-02, unpinned on
2026-12-05; built 2026-12-06 (S6; how it works: [creative_worldgen.md](creative_worldgen.md) 4c; CS-96 to CS-103).

#### 6.6.1 Shapes by biome

| Biome group | Biomes | Shape | How common |
|---|---|---|---|
| Open snow | `minecraft:snowy_plains`, `terralith:snowy_shield`, `terralith:snowy_badlands`, `terralith:wintry_lowlands` | wide snowfields | common |
| Snowy forests | `minecraft:snowy_taiga`, `minecraft:grove`, `terralith:snowy_maple_forest`, `terralith:siberian_grove`, `terralith:alpine_grove`, `terralith:wintry_forest` | small patches; shallow buried balls as deep traps | semi-common |
| Mountains | `minecraft:snowy_slopes`, `minecraft:jagged_peaks`, `minecraft:frozen_peaks`, `terralith:frozen_cliffs`, `terralith:alpine_highlands`, `terralith:glacial_chasm`, `terralith:emerald_peaks`, `terralith:scarlet_mountains`, `minecraft:ice_spikes` | buried balls as deep traps (common); small mound + pocket (less common) | higher chance, deeper on average |
| Ice marsh | `terralith:ice_marsh` | the deep buried balls | *reading:* at the mountain rate and size |

No drifts in `terralith:alpha_islands_winter`, `cold_shrubland`, `rocky_shrubland` or `gravel_desert` (*reading:* not
named in WD-H1).

Shape sketches (`.` = snow layers, `#` = terrain):

```
buried ball (mountain)      shallow buried ball (forest)    small mound + pocket (mountain)
####.......####             ###.............###                  .......
###.........###             ####...........####               .............
###.........###             ######.......######             ##...........##
####.......####             ###################             ####.......####
######...######                                             ######...######
```

#### 6.6.2 Numbers (accepted for building; to be evaluated in game)

| Shape | Width (blocks) | Pile layers (center; the rim thins to 1) | Rate |
|---|---|---|---|
| Snowfield | 16-32 | 4-16, spots up to 24 | about 1 per 8 chunks |
| Forest small patch | 4-8 | 4-16 | about 1 per 12 chunks |
| Forest shallow ball | 6-9 | 32-48 | about 1 per 20 chunks |
| Mountain buried ball | 6-10 | 40-64 | about 1 per 8 chunks |
| Mountain mound + pocket | 5-8 | 32-56, mound 1-2 blocks above ground | about 1 per 20 chunks |

#### 6.6.3 Open snow cross-section

An example 24-wide snowfield cut through its middle, one column of three characters per block, one text row per half block. `.` snow, `:` a thin top of 1 or 2 layers, `C` cryosol, `P` permafrost, `#` ground.

```
+0.5..1.0                 .........      .....................      ......               
+0..0.5       ::::::............................................................::::::   
ground     ------------------------------------------------------------------------
-0..0.5    ###CCCCCCCCCCCCCCCCCCCCC.................................CCCCCCCCCCCCCCCCCC###
-0.5..1.0  ########################.................................#####################
-1.0..1.5  ########################CCCCCCCCCCCCCCC......CCCCCCCCCCCC#####################
-1.5..2.0  #######################################......#################################
-2.0..2.5  #######################################PPPPPP#################################
layers        1  2  4  4  8  8  8  12 12 16 16 16 24 24 16 16 12 12 8  8  4  4  2  1  
depth         0  1  2  2  4  4  4  6  6  8  8  8  12 12 8  8  6  6  4  4  2  2  1  0  
```

- `layers` is the whole pile; `depth` is the value used for slowdown and armor (half the pile, section 6.1).
- The rim lies on the ground; deeper columns replace whole dirt blocks below it, so the surface never rises more than 1 block.
- The 24-layer spot sinks a player without warm boots 1.5 blocks (depth 12: boots, leggings, chestplate).
- Support under each column: cryosol up to 16 layers, permafrost over 16 (WD-H6).

#### 6.6.4 Ground rules

- A mob can fall up to 3 blocks below the snow surface in 6 or more blocks (48 layers) of snow. Deep and shallow portions are designed around this: every deep trap has a shallow rim.
- Dirt blocks under a patch may be replaced by snow to reach depth, only in columns whose patch blocks see the sky.
- Immersive Weathering cryosol or permafrost goes under patches to support the snow, chosen by snow depth: deeper is permafrost (cryosol up to 16 layers, permafrost over 16; WD-H6). Applies to every shape.
- Placement prefers spots where the shape mostly fits (enclosed sides, no open cliff face).
- New chunks only.
- Drifts may overlap ruins only; never villages or other structure bounds (WD-H2).
- Logs and leaves stay; small plants inside a patch become snow-holding cells (WD-H3).
- No deep traps within 128 blocks of the world spawn; no passive mobs generated inside a deep trap (WD-H4).
- Frozen corpse (`biomes #21`): a motionless body with cold equipment loot at the bottom of 1 in 10 deep traps. It looks
  like a disrobed stray or a Frostbite with or without its frost layer (WD-H8 and the corpse rulings in 2.8).
- Debug config option, off by default: worldgen places glass in place of every full 8-layer snow cell, so shapes can be seen from outside (dev viewing, for the size and rarity evaluation).

To check at build: Serene Seasons melt on deep drifts, Snow! Real Magic snow gravity and plant-holding cells, and the existing Immersive Weathering permafrost and cryosol melt rules.

#### 6.6.5 Rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| SD-1 | "deep patches of snow layer blocks generating in certain snowy biomes as part of a creative worldgen plan" | clear | Section 6.6 | 2026-12-02 | chat 2026-12-02 |
| SD-2 | "open snowy and mountains, mountains has a higher chance and deeper snow on average" | open | Section 6.6.1 groups | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-3 | "common wide snowfields in open snowy, semi common deep traps and small patches in snowy forrests. common deep traps and less common 'spherical' patches" | open | Section 6.6.1 shapes; the last two read as mountains | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-4 | "use buried ball and small_mound + pocket in mountains. use shallow buried balls as deep traps in forests" | open | Section 6.6.1 shapes | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-5 | "a mob can fall up to 3 blocks below snow at 6+ blocks of layers and design deep/shallow portions accordingly" | conflict | 3 blocks at 6+ blocks (changes SN-4) | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-6 | "allow snow to replace dirts (only under patch blocks with sky access above them) to achieve depth and place permafrost/cryosol under snow patches to support snow" | clear | Section 6.6.4 | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-7 | "still push patches to aim for spots they can mostly fit" | clear | Section 6.6.4 | 2026-12-02 | AskUserQuestion 2026-12-02 |
| SD-8 | "build an open snow crosssection in the design, biomes look good" | clear | Section 6.6.3; the section 6.6.1 biome groups are confirmed | 2026-12-02 | chat 2026-12-02 |
| SD-9 | "other size and rarity look good but need an eval in game (add a debug config option to swap full layer blocks to glass blocks in worldgen for dev viewing)" | clear | Section 6.6.2 numbers are built as written and evaluated in game; debug glass option (Section 6.6.4) | 2026-12-02 | chat 2026-12-02 |
| SD-10 | "use cryosol or permafrost as a supporting block depending on snow depth, deeper is permafrost" | clear | Section 6.6.4 (replaces the agent default of permafrost in open snow and forests, cryosol in mountains) | 2026-12-02 | chat 2026-12-02 |
| WD-H1 | "wintry forest with forest, wintry lowlands with open, emerald and scarlet with mountains, ice spikes mountsins, ice marsh gets the deep buried drifts" | clear | Section 6.6.1 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| WD-H2 | "just ruins" | clear | Section 6.6.4 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| WD-H3 | "Plants snowed in" | open | Section 6.6.4 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| WD-H4 | "Limit" | open | Section 6.6.4 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| WD-H5 | "frozen corpse, use stray/frostbitten/skelenton_with_ice_texture?"; "use frostbitten and ice skeleton mix, investigate if frostbitten update is published yet and what version that is"; "Lootable corpse"; "1 in 10" | clear | Section 6.6.4; upstream state of the Frostbite in 2.8 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| WD-H6 | "16 layers" | open | Cryosol up to 16 layers, permafrost over 16 | 2026-12-05 | AskUserQuestion 2026-12-05 |
| WD pin | "Answer now and unpin" | clear | `biomes #18` to `#20` unpinned; build after `blockrunner #26` | 2026-12-05 | AskUserQuestion 2026-12-05 |

## 7. Running changes

- 2026-12-04: plan, decisions doc and rows written from the owner's notes. Nothing built.
- 2026-12-05: owner rulings from the question rounds of 2026-12-04 and 2026-12-05 written into section 2; rows
  `temperature #20` to `#26`, `texture-tooling #2`, `creative-split #1` added; art sheets in
  [cold_sweat/](cold_sweat/).
- 2026-12-05: `texture-tooling #2` built (cut and keep-only selection, keep and cut mask modes, scale-down, crop);
  level icons, backgrounds and corner marks made with it in
  [temp_icon_options.png](cold_sweat/temp_icon_options.png); CS-30 to CS-32 restated on that sheet.
- 2026-12-05: art rulings (level icons, outlines, marks) written into 2.6; the decisions doc is empty and deleted.
- 2026-12-05: temperate icon rule, speed and resistance trade-off note written into 2.6; the decisions doc is back with CS-33.
- 2026-12-05: snow question round answered (SN-H1 to H17, SNOW-D2, D3, WD-H1 to H6); the snow plan and its decisions
  doc merged into this plan and deleted; drifts unpinned; rows `temperature #28`, `biomes #21` added; SN-H18 to H20 and
  WD-H7 opened. Nothing built.
- Before the merge (snow plan): 2026-12-04 written from the merged docs (owner request). Nothing built.
- 2026-12-05: owner ruling: 26.4 backports go into the new mod Frostbitten Backport.
- 2026-12-05: SN-H18: `blockrunner #29` waits for Cold Sweat (phases 2 and 4). SN-H19: pets are slowed by deep snow
  and never damaged (replaces "all freeze" for pets). Ice ball, Freezing and powder snow conversions to be backported.
- 2026-12-05: rulings on 26.4 blocks, ice caves, ice ball hammering; SN-H20: ordinary snowfall builds up to the natural
  height, storms go on to 32.
- 2026-12-05: FB-2, FB-3 and CS-33 ruled.
- 2026-12-05: FB-4 ruled; floor icicle sheet and frozen corpse candidate sheet made.
- 2026-12-05: WD-H7 ruled (disrobed stray base, Frostbite clothes and frost layer); icicle and corpse sheets made.
- 2026-12-05: WD-H8 ruled (corpse looks, armor-bound frost on the stray).
- 2026-12-05: corpse rising, stray chest frost and player frost overlay written in; `temperature #33` added.
- 2026-12-05: FB-5, FC-1, FC-2 ruled; icicle palette previews and the flush frost render made.
- 2026-12-05: FB-6 ruled; combined icicle sheet, item icon preview and depth-sorted player frost renders made.
- 2026-12-05: FB-7, FB-8 and the frost overlay depths ruled; the decisions doc is empty and deleted.
- 2026-12-05: decisions doc restored empty and kept (owner); decisions docs are no longer deleted when empty.
- 2026-12-05: scratchpad intake: rows `temperature #34` to `#36` (glass near heat, heat-treated glass, soul fire); CSD-1, CSD-2 asked.
- 2026-12-06: CSD-1 and CSD-2 ruled (section 3.9); decisions doc empty and kept.
- 2026-12-06: CSD-2 refined: soul fire cools down to warm (owner).
- 2026-12-06: execution rulings EX-1 to EX-8 (section 1); unattended run started.
- 2026-12-06: front-loaded rulings EX-9 to EX-16 (section 1).
- 2026-12-06: phase 0 built: Creative Elements split out of Creative Compat (`creative-split #1`; layout and gotchas in
  [creative-elements-split](agent_notes/creative-elements-split.md)); CS-34 to CS-37 opened with their defaults built.
- 2026-12-06: snow steps S1 to S4 built (`mod-integration #15`, `#23`, `#59` to `#61`, `#63`, `#64`,
  `blockrunner #24`, `#26` to `#28`, `#30`, `#31` at Testing; `blockrunner #29` waits); CS-38 to CS-44 opened
  with their defaults built.
- 2026-12-06: phase 1 built: Cold Sweat in `mods/` (`largecontent/mod-additions #77`): its world temperature
  modifiers, freezing, ice drops and Hearth potions off by config; goat fur and hoglin hide merges, loot modifier
  overrides, Ice Resistance brewing for every bottle and mixer, "Hearth Smokestack" and "Heating Boiler"; CS-45 to CS-47
  opened with their defaults built.
- 2026-12-06: phase 2 built in Creative Elements (`temperature #1` to `#5`): 0 to 100 scale, levels and display units,
  world temperature (dimension, biome and season, weather, time), height snow replacing Calendar's snow line, underground
  with per-chunk surface heights, body drift (EX-11), `/elementstemp`, Cold Sweat fed the pack's value with its
  comfortable range set to 40 to 60; graph linked in 2.5; CS-48 to CS-55 opened with their defaults built.
- 2026-12-06: phase 3 built in Creative Elements (`temperature #6`, `#7`, `#27`, `#33` at Testing): six level effects
  with their penalties and trade-offs, frost and heat damage (EX-9), new-player grace (EX-16), no sleeping when cold or
  hot, Cold Sweat's own body temperature held at 0 with its visuals fed the pack's value, HUD icon and Thermometer hover,
  player frost overlay, "Wire Thermometer"; art interim (EX-3, needs listed in `temperature #26`); CS-56 to CS-60 opened
  with their defaults built.
- 2026-12-06: phase 4 built in Creative Elements and KubeJS (`temperature #8`, `#18`, `#19`, `#28` and `blockrunner #29`
  at Testing): clothing table with cosmetic slots and Cold Sweat insulation on top, Felsic heat immunity and Fire
  Resistance, Hearth fuel audit and fuel tooltip, Warmed, Chilled and Spicy food, Cold Sweat's Hearth, Boiler, Icebox,
  waterskin and food bridged to the pack's body temperature, acclimation as a per-entity API (CS-59 b), Warm and Cool
  clothing tooltips and JEI pages, deep snow frost; CS-61 to CS-66 opened with their defaults built.
- 2026-12-06: phase 5 built in Creative Elements, Brewin' and Chewin' and KubeJS (`temperature #10` to `#16`, `#34` to
  `#36`, `blockrunner #32` at Testing): water temperature by biome and season, fluids the player is in, lava, tanks and
  pipes, heat and cold sources with walls, wetness and drying, waterskins and cauldrons, Sticky, soul fire burning
  backwards and drawn down, glass near heat, heat-treated glass, kegs on the new scale with WTHIT; CS-67 to CS-73
  opened with their defaults built. Art needs: heat-treated glass texture, Sticky icon (interim copies).
- 2026-12-06: phase 6 built in Creative Elements (`temperature #9`, `#21` to `#25` at Testing): mob kinds and ranges
  from [mob_temperature.csv](cold_sweat/mob_temperature.csv) (EX-14, for review), animals with the pull and size tiers,
  pets never damaged, water mobs, villagers with spawn acclimation and cold-biome leather (EX-10), undead conversions
  (the Frostbitten one waits for Frostbitten Backport's entity), Nether fire and heat families with the EX-10
  multipliers, flesh mobs, slimes and magma cubes, creeper knockback, bugs; CS-74 to CS-78 opened with their defaults
  built.
- 2026-12-06: phase 7 built in Creative Elements (`temperature #17` at Testing): covered water (below ice, a roof or
  leaves; not oceans) freezes slowly at the steady temperature's cold edge and such ice thaws at the chilly edge
  (hysteresis), from ice random ticks and one column look per chunk; frozen ocean warm patches freeze at a quarter of
  vanilla's rate; CS-79 to CS-81 opened with their defaults built.
- 2026-12-06: 26.4 backports part A built in the new mod Frostbitten Backport ([frostbitten_backport.md](frostbitten_backport.md);
  `creative-split #2`, `temperature #20`, `#29`, `#30` at Testing): the Frostbitten, ice ball, sharp icicle, Freezing and
  its potions, powder snow conversions with freeze-immune armor blocking, from 26.4-rc-1; CS-82 to CS-87 opened with
  their defaults built. Part B (`#31`, `#32`) next.
- 2026-12-06: 26.4 backports part B built in Frostbitten Backport (`temperature #31`, `#32` at Testing): snow and packed
  ice brick sets, chiseled packed ice, ice crystal, icicle, brittle ice, the ice caves biome as data (not generated),
  crevasses and icicle clusters; in the pack one icicle item for both icicles, 26.4 palette, base on 2/3 of long thin
  columns, IW/AP recipes from the 26.4 bricks, crystals, thin-ice crevasses and strays in Terralith's ice caves;
  CS-88 to CS-95 opened with their defaults built.
- 2026-12-06: snow step S6 built in Creative Worldgen, Creative Compat and Creative Loot (`biomes #18` to `#21` at
  Testing, `loot-tables #4` In Progress): snow drifts by biome group (snowfields, forest patches and shallow balls,
  mountain balls and mounds, ice marsh balls) with dug ground, cryosol or permafrost support and a debug glass
  switch; frozen corpses (disrobed stray or Frostbitten) with cold equipment loot that rise once looted; CS-96 to
  CS-103 opened with their defaults built.
- 2026-12-06: all build steps done; doc pass (writeups [creative_elements.md](creative_elements.md), [cold_sweat.md](cold_sweat.md), moved-code notes in creative_compat, blockrunner, melting and item_physics; test lists BR-97 to BR-106 and SRM-33 to SRM-38; changelog bullet under Temperature and Snow). Next: the full scratch run.
- 2026-12-08: scratch run r1206cs written up in section 8; the owner questions it raised are CS-104 to CS-112 in the
  decisions doc.
- 2026-12-10: temperature GUI notes and CS-67 to CS-103, CS-118, CS-119 answered (section 11); the decisions doc
  keeps only CS-121 (a render owed to the owner); CS-120 answered 2026-12-11. Rows for sections 10 and 11 still to be written.
- 2026-12-13: test-row ruling: FBB-06 rewritten to the pack icicle values (+2.5 attack damage, 8 uses) and rerun. (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: BR-108 bound raised to 400 ticks; a zombie still stuck is a product FAIL (fix plan step 3). BR-107 and BR-108 pass text deferred (owner unsure), listed in the hand-over. (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: CWG-12 measured drift share 0.64 to 0.69 accepted; pass rewritten, no worldgen change. (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: CSW-36 keeps its far locate (regression guard); CSW-22 resamples 3D biomes at cave depth around the located point (test redesign, no product change). (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))
- 2026-12-13: test-row ruling: SRM-26 fixed as a test fault (run default 11). (owner, 2026-12-13; [orchestration_2026-12-13b.md](testing/orchestration_2026-12-13b.md))

## 8. Scratch run r1206cs (2026-12-06): findings and next steps

Run doc and verdict table: [scratch_run_2026-12-06c.md](testing/scratch_run_2026-12-06c.md). Scope: every row of this plan
at Testing with an open S or C tier. Result over 137 test ids: 66 PASS, 24 FAIL, 25 LOOK (owner shots), 14 batch fault,
5 harness, 2 owner, 1 crash. 24 rows moved to `S+` (all server tests passed). Nothing here was fixed in the run.

### 8.1 Product findings (each has a TODO row; status lives there)

| Row | Finding | Weight |
|---|---|---|
| `corpses #10` | Server crash when a frozen stray corpse rises (the bare-stray flag set on data that was never registered; CMP-54) | high |
| `temperature #47` | A bare player stalls at cold on frozen peaks at night and never reaches freezing | high |
| `temperature #37` | Skeleton in powder snow never turns into a stray | normal |
| `temperature #38` | Ice Resistance does not stop powder snow freezing (CSW-13) | normal |
| `temperature #39` | Untagged plains and forest read seasonless (comfortable all year, warm snow curve); see CS-104 | normal |
| `temperature #40` | Hoglin leather and hide and goat fur drops (CSW-10, CSW-12); see CS-105 | normal |
| `temperature #41` | Hearth and Icebox do not move the body target or give Warmth (CSW-04, CSW-40); see CS-108 | normal |
| `temperature #42` | Sleep refused at chilly (CSW-11) | normal |
| `temperature #43` | No 26.4 ice crystals in Terralith ice caves | normal |
| `temperature #44` | In water reads the world value; rain gives no wetness | normal |
| `temperature #45`, `#48`, `#46` | Summoned blaze vanishes in snow; pillager, witch and hot slime splits unproven; Brittle Ice in JEI | low |
| `corpses #11` | Cold equipment table gives about 0.8 warm pieces a roll; see CS-111 | normal |
| `biomes #23` | Drift walls over one block, permafrost under shallow piles, drift rate 0.66 against 1 in 8 | normal |
| `blockrunner #33` | Walking in 8 and 16 layer piles is about half the documented speed; BR-100 fall depth | normal |
| `mod-integration #127` | Snowy plant not restored in spring (regression since r1203d) | normal |
| `mod-integration #128` | Thunderstorms neither pile snow nor drop falling snow (the tickwarp verb is not ruled out) | normal |

### 8.2 Not decided by a result

- Test rewrites (batch faults, causes in the run doc): FBB-09, SQ-FBB-06b, CWG-16, CSW-03b, CSW-54, CSW-45, SRM-15 and
  BR-100 health halves; client FBB-01b, FBB-10b, CQ-CSW-50, CSW-32, CSW-32b, CSW-53b.
- Not run: SRM-24 (the paired client joined no world); drafts CSW-05, CSW-14, CSW-37, CSW-53, CQ-CWG-12; CSW-22 needs a
  different test column.
- Owner checks: BR-103 (fall speed in a pile) and BR-104 (jump in a pile) need a client; the screenshot rows in 8.4.
- Test setup: the client ran out of memory twice at the default 4 GB heap (Distant Horizons, then JEI); it ran at 6 GB.

### 8.3 Next steps

1. Done 2026-12-10 (section 11): review CS-67 to CS-103 and answer CS-118, CS-119 (CS-109 to CS-112 answered 2026-12-10, section 10; CS-104 to CS-108 answered 2026-12-08, section 9; they decide CSW-04, -07, -21, -22, -24, -25).
2. Fix `corpses #10` first (a crash), then `temperature #47`, then the normal rows; rerun the failed ids after each.
3. Rewrite the 14 batch faults, then rerun them with the FAIL ids and the SRM-24 pair run.
4. Judge the screenshot rows (8.4), then move the rows that pass server and client to Complete.

### 8.4 Screenshot rows waiting on the owner

Shots are under `test_captures/judgement/qrun_*_res*/`: SRM-25, SRM-30, SRM-33c, SRM-34, BR-97c, BR-99c, BR-102c,
BR-103c, BR-105c, BR-106c (snow); CSW-30, CSW-31, CSW-33, CSW-34, CSW-44, CSW-49b, CSW-51, CQ-CSW-13, CQ-CSW-52
(temperature display); CMP-53, CQ-FBB-09, CQ-FBB-11, FBB-03b (Frostbitten and corpses); CWG-14, CWG-15 (drifts).

Owner ruling 2026-12-08: the snow shots (SRM-25, SRM-30, SRM-33c, SRM-34, BR-97c, BR-99c, BR-102c, BR-103c, BR-105c,
BR-106c) are not judged from screenshots. They become one collaborative client check: the agent loads the snow scene in
a client, says for each spot what should be seen, and the owner walks the world and calls pass or fail (BR-103 and
BR-104 fold into it). The same applies to the temperature shots (CSW-30, CSW-31, CSW-33, CSW-34, CSW-44, CSW-49b,
CSW-51, CQ-CSW-13, CQ-CSW-25, CQ-CSW-52) and the Frostbitten and corpse shots (CMP-53, CQ-FBB-09, CQ-FBB-11, FBB-03b):
one walk-through per group, each loaded fully before the owner walks it. The drift shots (CWG-14, CWG-15) have no
images, so they join the same kind of walk when a drift world is loaded.

## 9. Temperature rework (owner rulings 2026-12-08 and 2026-12-09)

Answers to CS-104 to CS-108 and the notes that followed. Design table, values and insulation lists:
[cold_sweat_clothing_families.md](cold_sweat_clothing_families.md). Rows: `temperature #49` (rework), `#50` (log warning
for untagged armor), `#51` (JEI sewing tab); build rows and order: section 12.

- Ruling CS-104 (`temperature #39`): tag plains and forest temperate by base biome temperature; rivers and beaches stay adaptive
  and adapt to every Calendar and other-mod temperature and season change.
- Ruling CS-105 (`temperature #40`): Cold Sweat goat fur; a goat drops fur and can be sheared for extra like a sheep (bald
  model and texture to check, isometric render); only hoglin hide drops from hoglins; a hide-to-leather recipe must exist.
- Ruling CS-106: level effects are event-driven, permanent, not removable by milk, shown by the pack's own HUD display and
  inventory widget (hover lists the causes). Re-evaluated on reload, join, respawn, gamemode switch, death and level
  change; the old effect is removed first; 5 s cooldown with one queued evaluation; once-a-minute safety check; body
  temperature saved across sessions; `/effect give` of a level sets the body temperature to that level's middle.
- Ruling CS-107: drift rate is constant; armor and insulation change only the target. Armor families, caps and values are in
  the families doc (full-set levels). Calculation order, outside in: environment, blocks, armor, insulation, effects,
  foods; armor acts only inside its range and is clamped in its own step.
- Ruling CS-108 (`temperature #41`): Hearth and Icebox are heat sources plus Warmth and Frigidness (flat 2.5 levels, capped at
  warm and chilly); no potions.
- Insulation rework: insulation is a kind per piece (not points), cost 2 items (chestplate 4), each piece 25% of the
  set bonus, a piece cannot take its own material, dragon armor cannot be insulated, dragon scales make a piece
  temperature immune. Sewing table works like an anvil (armor top left, insulators bottom left, hoverable result on the
  right, insulated piece goes back in the right slot to split it, no losses except feathers, CS-113). Cold Sweat's
  chameleon items are renamed Thermoweave (ids stay).
- Tooltips: exact degrees or simple words by a server option (`tooltipStyle`, default exact); hats, cardboard and
  elytra say they have no temperature effect; dragon says "immune to temperature".
- Untagged armor: log a warning at game start (`temperature #50`); JEI sewing tab (`temperature #51`).
- Ruling CS-113: unsewing is a deliberate loss for feathers: the specific feather type is not returned, feather fluff is; sewing
  needs 2 (4 for a chestplate) of the same feather type.
- Ruling CS-114: the built-in insulation values of the goat fur, hoglin and Thermoweave armor pieces are dropped; no
  insulation of the same material.
- Ruling CS-116: the chameleon mob is removed from the game; Thermoweave fiber stays as an orphan item; a crafting recipe is
  to be added later (row `temperature #62`).
- Ruling CS-117: tooltip degrees use each level's width from CS-50, shown for the piece's own 25% share.
- Ruling CS-115: the insulation table was checked against real insulation and the pack; ravager hide is cold 1.75, bear fur
  cold 1.5, cotton boll heat 1.0; rubber cold 1.75 and the "warm" rows (dead bush, clouds) stay as written.
- Still open: Thermoweave texture (silk and echo or felsic answered 2026-12-11, 11.9).

## 10. Owner review of the built defaults and run r1206cs questions (2026-12-10)

Answers to CS-34 to CS-112 given 2026-12-10 (AskUserQuestion). "As built" means the decisions doc's option a stands.
Rows: section 12 (written 2026-12-11).

- Ruling CS-109 (BR-100, SRM-08): a fall into a deep pile takes depth-reduced (no) fall damage and stops 3 blocks under the
  top; each further 64 blocks of drop sinks 1 more block past those 3, with no fall damage. With too little snow under
  the 3-block cushion it stops at the normal 3-block depth, or 1 block above the bottom snow block if the pile is
  shallower. Under the 3-block walk layer there is no horizontal movement. BR-100 holds; SRM-08 and the code change.
- Ruling CS-110: the ice ball recipe is 2 snowballs + 2 ice blocks in an X (also answers CS-83). A hand-broken snow layer no
  longer drops a snowball (vanilla: shovel); crouch-collecting a snowball still works. Natural heights stand: the code
  has separate ranges, "winter only" temperate biomes 1 to 3 and permanent winter or frozen season biomes 6 to 10
  (`SnowHeights.range`); the run's "winter-tagged" finding mixed the two, so only the test text changes.
- Ruling CS-111: clothing for biomes and temperatures goes into its own loot tables in a later loot update, added to some
  chests at different frequencies, scaled by difficulty. Until then the frozen corpse's cold equipment table stays as
  it is (about 0.8 warm pieces a roll).
- Ruling CS-112: drifts 1 in 8 chunks with at most a 1-block rise, as planned; fix the generator. Stale test text (CSW-15,
  CSW-17, CSW-45) is fixed.
- Ruling CS-34: rename the moved `creativecompat:` ids to `creativeelements:` with swap lists, as its own row after phase 2,
  when no other session has the item physics and surface scripts open.
- Ruling CS-35: nothing moves into Elements. Effects (Shocked) stay in Creative Common; the IE and Power Grid wire mixins
  (performance) stay in Compat; the rest of power and electricity stays in Creative Engineering.
- Ruling CS-36: write the Rare Ice row now, built after phase 7. Melting behavior stays where it is; melting, worldgen and
  loot each hook into Rare Ice when it is loaded.
- Ruling CS-37: Creative Elements becomes optional for Creative Delight: salt melting (`SaltLayerMelt`) and the powdered sugar
  slowdown (`StuckInBlock.register`) go behind a loaded check (The Salt's own `Melting` already uses reflection).
- Ruling CS-38: as built; add a refused-column debug log only if SQ-SRM-13 fails again in the end-of-plan run.
- Ruling CS-39: snow in a partial block (Snow! Real Magic's snow-holding fences, walls, gates, slabs, stairs, vertical slabs)
  is snowlogged: it stays ordinary snow layers, only adds its own hitbox and a snowy texture, and counts as layers for
  every purpose, like waterlogging. Crouch-collecting works on it. A shovel mines the snow; any other tool breaks the
  block at 1 to 4 layers and the snow at 5 to 8.
- Ruling CS-40: cold-adapted mobs walk on top (as built); every walker climbs up powder snow quickly. Amended 2026-12-14: [plan_scratch_fixes_1213.md](plan_scratch_fixes_1213.md) R13.
- Ruling CS-41: as built, except Terralith's ice marsh drops to the cold group with a natural height of 1 to 3 layers.
- Ruling CS-42: every storm column melts back to its natural height in one in-game day whatever its excess (deeper excess,
  faster steps), from 5 minutes after the storm.
- Ruling CS-43: as built, except: drop Canned Goods' beanie and Create Goggles' goggle helmets, leather goggles and leather
  backtank from the warm clothing tag; Vinemaker apron counts as leather (warm clothing); sombrero, sun hat and straw
  hat are heat protection (a new cool clothing tag, helping in heat only). Cold-adapted mob list as built.
- Ruling CS-44: the vibrating table's layer -> 1 snowball stands; D&D freezing turns 8 snowballs into 1 snow block (in place of
  the removed layer -> block).
- Ruling CS-45: as built (Cold Sweat's comfortable band matched to the pack's 40 to 60).
- Ruling CS-46: keep both: Cold Sweat's craft (1 hide -> 2 leather) comes back next to Nether's Delight's knife cut.
- Ruling CS-47: goats drop only Cold Sweat's goat fur, 1 to 3 per kill; Wardrobe's fur drop is removed (it is in Wardrobe's
  code, so a mixin or drops hook), which also closes the hopper gap. Hoglins drop 1 hide, plus a 50% chance of 1 more
  when killed with a knife. Piglin barter as built.
- Ruling CS-48: biomes that snow only some of the time (temperate, cold) treat y48 up to their first height snow line as one
  temperature region (its average). Precipitation is snow only at cold or colder, and the season's value lowers that
  region far enough to allow snow in its snow season, so a temperate winter snows from about y48 up. Above the snow
  line the height table applies as built. Nights cool earlier in the sub-season blend (CS-49), so snow falls at night
  and rain by day in the edge sub-seasons. New option, default off: a regular sine-wave fluctuation of plus or minus 2
  degrees.
- Ruling CS-49: blend season values between sub-seasons over a few days (not one step), with nights reaching the next value
  earlier (CS-48).
- Ruling CS-50: as built (0 = -20 C, 100 = 60 C; edges in F: 10.4, 32, 53.6, 82.4, 104, 125.6).
- Ruling CS-51: as built.
- Ruling CS-52 (with CS-107: armor moves the target and also slows the drift; "constant" in CS-107 meant the same rate whatever
  the insulation): drift is 1.5x toward the snow's or fluid's temperature when standing in snow or a fluid, 1.25x toward
  the environment with sky access, 1.25x with no armor; each armor piece slows it 10%, a warm clothing piece 15%.
- Ruling CS-53: as built.
- Ruling CS-54, CS-55, CS-56, CS-57: as built.
- Ruling CS-58: keep Cold Sweat's heat vignette and heat fog too (fed the pack's body value). Bring back Cold Sweat's body
  icon, gauges and hotbar layout, drawn with the owner's own icons; the owner asked for a render of every gauge and GUI
  element first: Cold Sweat's own HUD per level, [coldsweat_hud_levels.png](cold_sweat/coldsweat_hud_levels.png)
  (2026-12-10, a mockup from its sprites and Overlays.java layout).
- Ruling CS-60: as built.
- Ruling CS-61 (inside the CS-107 rework): partial netherite and echo sets give their effect per piece too. Cosmetic slots
  override the worn armor's temperature values and its look on the player, and nothing else.
- Ruling CS-62: as built.
- Ruling CS-63: as built, except Spicy: it replaces any heat damage with burning damage at 2x for a short time, then gives
  heat immunity for a longer time. *Reading* (two phases, in that order) is CS-118.
- Ruling CS-64, CS-65, CS-66: as built.
- Ruling CS-59: closed; built as option b (acclimation), its readings answered as CS-65.
- Ruling CS-83: closed by CS-110 (2 snowballs + 2 ice blocks in an X).

## 11. Temperature GUI and the built defaults CS-67 to CS-103 (owner, 2026-12-10)

Answers given 2026-12-10 (AskUserQuestion). "As built" means the decisions doc's option a stood; the text of those
options is in git history of [plan_cold_sweat_decisions.md](plan_cold_sweat_decisions.md). Rows for the changes:
section 12. Images shown: [coldsweat_hud_levels.png](cold_sweat/coldsweat_hud_levels.png) and Cold Sweat
2.4.5's `world_temp_gauge.png` and `vague_temp_gauge.png` (enlarged in a session scratch sheet, not kept).

### 11.1 Temperature GUI (owner notes, scratchpad "temp" block)

Owner notes: "center icon centered between hearts and food, 2nd icon centered between 2nd row if temps differ";
"with thermometer equipped in curios or in hotbar/slot, the default thermometer widget shows in the same place";
"only 3 borders for hot/cold temps, drop 2nd to last cold and 3rd to last warm". Builds on CS-58 (section 10).

- Icons: the body icon is centered in the gap between the hearts and the food bar. When body and surroundings differ,
  the surroundings icon sits one row (one bar height) above it. The two always stay stacked together next to the
  hotbar rows: a second row of hearts can push the armor and air rows up, but not the pair of icons apart. Body
  below (head mark), surroundings above (globe mark); when they match, one blank icon in the body spot. The marks of
  2.6 stay.
- No number on the icons (Cold Sweat prints one under its body icon with a Thermometer); exact numbers stay in the
  widget and the inventory hover (2.6).
- Thermometer widget: Cold Sweat's own world gauge (the bordered readout right of the hotbar), in its default place,
  shown while a Thermometer is in a Curios slot, any hotbar slot or the offhand.
- Widget borders: 3 per side. Counted outward from comfortable, Cold Sweat has plain, small, medium and large on each
  side; cold drops its 3rd (medium icicles), hot its 2nd (small flames). So chilly plain blue, cold small icicles,
  freezing large icicles; warm plain orange, hot medium flames, burning large flames; comfortable the gray border.
- Readout: a client config picks the unit (C, F, K or the pack value) and, per player, the mode: the actual
  temperature or the +/- distance from comfortable's middle (pack 50 = 20 C). The jar's default is the pack value
  (0 to 100, 50 comfortable); the pack's shipped config sets F.
- Ruling CS-123 (owner, 2026-12-11): Cold Sweat's sleep check refuses sleep only at freezing or burning; hot and cold
  may sleep. Code change (`temperature #42`).
- Ruling CS-143 (owner, 2026-12-11): HUD and Thermometer widget details as built.

### 11.2 Water, sources, waterskins, soul fire (CS-67 to CS-70)

- Ruling CS-67, CS-69: as built.
- Ruling CS-68: as built, except a wall between a heat source and the player stops that source's drying of the player fully
  (its temperature pull still halves per wall). Other mods' machines are added when the owner names them.
- Ruling CS-70: as built, except soul fire: it never keeps the player burning (no lingering fire), shows a soul fire overlay in
  place of the fire overlay (lowered by the pack resource pack, as the fire overlay is), and its damage is heat damage
  (a warm block), not freeze damage.
- Ruling CS-125, CS-130 (owner, 2026-12-11): as built (cold sources never warm; drift speed in fire, lava and powder
  snow).
- Ruling CS-139 (owner, 2026-12-11): the machine heat values stand; owner spec for a later PneumaticCraft heat
  integration (row `temperature #109`, priority low): heat blocks heat fluids like magma or lava without losing heat
  to them; only radiant heat works in the End, cold sources give nothing there; heat blocks lose heat by convection
  and warm the air near them, scaled by covered faces and the distance to the next face (capped): a small space heats
  a lot and loses little, a larger one loses more and heats each block less; computed per heat network, efficiently;
  contact damage unchanged; later heat on iron and steel blocks in the world, with recoloring.
- Ruling CS-140 (owner, 2026-12-11): soul fire does the same damage as fire at half the rate; the burning animation is
  reversed; the lowered soul fire overlay is made by `textureswapper/palette_swap.py` from the lowered fire, palette
  picked by the owner after seeing the vanilla fire, lowered fire, vanilla soul fire (as drawn now) and the lowered
  soul fire; palette question is CS-183 (rows `temperature #73`, `#36`).
- Ruling CS-141 (owner, 2026-12-11): the Cooking for Blockheads fridge cools water to 30 (not freezing). The stamp
  holds the skin's temperature on entry, entry time and cool rate, so cooling is gradual and hotter water takes
  longer; fridge cooling updates at 8 fixed times a day (config). Code change (`temperature #88`).

### 11.3 Sticky, diving, glass, kegs (CS-71 to CS-73)

- Ruling CS-71: as built, plus: walking on or touching a sticky fluid gives the temperature effect of slime boots and
  leggings (2 pieces of the slime family, [cold_sweat_clothing_families.md](cold_sweat_clothing_families.md));
  swimming in one gives the full slime set's effect. A dripping overlay like the wet droplets, recolored to the sticky
  fluid's source color (texture rule: the owner's tools on human art).
- Ruling CS-72: as built.
- Ruling CS-73: as built, except kegs re-read the temperature at each quarter of progress (0, 0.25, 0.5, 0.75) and set the
  speed then; config option for the interval (at start, half, quarters, 8ths, 16ths; default quarters). Vinery bottles
  read their temperature at the start of each day and keep it until the next. Player-facing note on the keg item and in
  Vinery's aging text: "Any temperature change in the environment takes time to affect brewing speed" (aging for
  Vinery).
- Ruling CS-142 (owner, 2026-12-11): keg fermenting takes a long in-game time and progresses while unloaded, like wine
  aging: the keg stores standard rate, temperature rate, time remaining and last check, and catches up on load. Kegs
  and wine check temperature 8 times a day (config, the shared 8-a-day system), then update speed, GUI and text
  ('slowly matches its environment's temperature'). In the Nether alcohol reads hot; in the End only radiant lava,
  magma or fire, a bottle on a temperature block, or temperature blocks touching the keg count. The keg work is a TODO
  row outside this plan (11.12).

### 11.4 Mobs (CS-74 to CS-78)

- Ruling CS-74: range = level shift, the 60% spawn climate and the modded fallback stand. New kind **frozen** (snow golems,
  strays, Frostbitten; make sure snow golems are frozen): immune to every cold effect; chilly feels comfortable,
  comfortable feels hot, warm and above feel burning. Audit every mob in the "no natural spawns, so temperate" group
  (present the list). Water animals ignore the water's own (biome) temperature but feel heated water.
- Heated water (all mobs and players): water touching a magma block is burning; water 1 block from burning water, or
  with 1 block between magma or lava below and the water above, is hot; water 1 or 2 blocks from hot water, or 2 to 3
  solid blocks above lava or magma, is warm.
- Generic mob effects (replaces "+2 slowed, +3 slowed more and weak"): mobs get every player level effect at their felt
  level except the sweating and breath visuals.
- Ruling CS-75: acclimation at spawn, never drifting after: animals and water mobs 45, villagers and traders 30, pillagers,
  illagers and witches 30; clothing makes up the difference in cold and in hot biomes (Wardrobe desert and savanna
  clothes in those biomes). Creepers: high acclimation to everything except cold and freezing, which act on them as
  chilly and cold.
  - Every standard pillager type spawns with leather in cold biomes, and may drop leather pieces only in the slots its
    texture shows cloth, dyed that cloth's color. Magic illagers (evokers, illusioners) wear Immersive Armors robe
    pieces in the slots they wear armor; robe already counts as leather (clothes_chilly).
  - Witches wear leather that counts for temperature but is not drawn, in any slot but the helmet; it drops dyed the
    witch's color. Render each mob beside its dyed drops for the owner (CS-121).
  - Witch hats: Witch Mobility's four hats (MIT art, the mod left the pack 2026-12-10) are ported. Two tiers:
    apprentice (defense of a copper helmet, 10% less magic damage, enchantability 3) and master (gold, amethyst,
    diamond: defense of a steel helmet, 25% less magic damage, enchantability 8). Smithing an apprentice hat with gold,
    an amethyst shard or a diamond makes the master hats. Witches drop the apprentice hat semi-commonly and the master
    hats rarely; witch chest loot tables rarely hold one. Simple Hats' zigzag witch hat is not used (it does not render).
- Ruling CS-76, CS-77: as built, except conversions by felt level: cold skeletons turn into strays after 1 minute, freezing ones
  after 10 seconds; the same for zombies into Frostbitten; hot zombies turn into husks after 1 minute, burning ones
  after 10 seconds. Hot skeletons mirror the husk rule: they turn into
  26.4's Parched (CS-120, owner, 2026-12-11), backported into Frostbitten Backport's 26.4 set with its 26.4 desert
  spawns (weight 50, groups of 4), 16 health, slower shots and Weakness arrows (30 s) and its loot; More Mob Variants'
  sandy skeletons stay as desert flavor beside it. The Camel Husk jockey is not part of it. Survey:
  [hot_skeleton_options.png](cold_sweat/hot_skeleton_options.png).
- Ruling CS-78: as built, except the reading interval: mobs in chunks with no lava, fire or snow are read every 15 s; mobs near
  extreme temperatures every 3 s.

- Ruling CS-121, CS-175 (owner, 2026-12-11): slots and leather colors on the review sheet
  ([sheet.png](cold_sweat/cs121/sheet.png)) are on the right track. Robes are dyeable, so evoker, illusioner and
  wandering trader robes are dyed. Hostile humanoids wear every piece they drop (hidden), acclimation about equal to their
  current defenses, comfortable in the biome's normal climate but harmed by its extremes (CS-175). Villagers spawn
  with full-durability armor in random colors and acclimation to survive the biome's worst extreme; the wandering
  trader wears robes with great acclimation that always pulls toward comfortable; villagers acclimate more than hostile
  humanoids. Wetness (waterdrop particles), sweat (white droplets sliding down) and cold breath (smoke leaving the
  mouth, rising) show on mobs and players to other players, frequency and opacity by level. Rows temperature #93 to
  #96. Robe magic reduction (row temperature #92) also applies to mobs wearing robes, at twice the per-piece rate (2
  pieces reach the full-robe reduction); their worn defense stays offset to vanilla. Witches spawn in the apprentice hat (5% drop, no hat in the loot table); hats thin Poison and Wither ticks
  (temperature #81).
- Ruling (owner, 2026-12-12), rows `temperature #92`, `#98`, `#100`, `#101`: cold-biome villagers keep their acclimation
  and wear more clothes for the extremes; always-cold leather boots (75%) and then coastal prismarine boots (25%) are
  first rolls, other boots only on a miss; Divine on clerics 5% a piece, chest 0.5%, dyed like robes (Divine made
  dyeable). Robes 15% magic resistance a piece, Divine 25%; undead hit 10% / 15% less a piece; full set Smite +2 / +4
  on melee and projectiles; Divine deflects every 30 s; enchantability robe = gold (highest vanilla armor), Divine
  double; durability robe = leather, Divine = iron. New villager clothes (goat fur, Wardrobe hats, vest, job hats,
  aprons in the chest slot, fletcher's belt in the legs slot, sun hats, roadrunner, emu, winemaker, flower crowns);
  scarves, aprons, belts stay Curios too. The Divine texture stays as is; the new Divine recipe stays pinned as
  Creative Equipment work (owner, 2026-12-12; candidates in
  [divine_ingredients.png](cold_sweat/cs121/divine_ingredients.png)).
- Ruling CS-176 (owner, 2026-12-12): the agent's villager clothing rates and places as built (cold pool: set 60%,
  goat fur 20%, slot extras 30%; sun hats 5% each; roadrunner, emu 10%; flower crowns 3%; first-job gear per
  `MobRules.JOB_GEAR`), plus: the Wardrobe chiton is warm-weather clothing (tagged warm; hot-side villagers wear it in
  the chest slot 15%); nitwits get a flower crown on their first job 25%.
- Ruling CS-177 to CS-179, CS-181 (owner, 2026-12-12): robe and Divine magic resistance pieces combine one after another
  (full robes 48%, full Divine 68%); mobs in a full Divine set deflect too; robes take leather's defense and
  durability, Divine iron's (row `temperature #92`). Zombies and skeletons may pick up and wear any villager clothes
  and armor, and fresh ones get their own clothing pool: fewer armor pieces, more cosmetics, cosmetics drop often
  (row `temperature #97`; agent rates: hat 25%, chest cosmetic 12%, armor piece 5% a slot, cosmetic drop 25%; overworld
  zombie, husk, drowned, zombie villager, skeleton, stray).
- Ruling (owner, 2026-12-13): fresh undead are dressed after their chunk is generated, not in the join event. Reading
  the biome and season there froze the server for good when worldgen undead joined during chunk promotion (scratch run
  r1212L, three hangs; row `temperature #113`, cause in agent note
  [entity-join-world-read-deadlock](agent_notes/entity-join-world-read-deadlock.md)). The join only marks and queues
  the mob; the next server level tick with its chunk loaded dresses it (clothes appear one tick after spawn).
- Ruling CS-180 (owner, 2026-12-12): the fletcher's belt is dropped (a quiver duplicate; Wardrobe registers no item);
  fletchers keep only their hat. The Nock Enough Arrows quiver stays removed; Supplementaries' quiver goes in a quiver
  slot that opens while a belt is worn, the belt slot or the back slot, and shift-click tries them in that order
  ([belts.png](cold_sweat/cs121/belts.png)).
- Ruling CS-182 (owner, 2026-12-12): the body cue numbers and particles as built are accepted until the in-game checks
  (CSW-110): wet drips, white sweat drops, translucent breath puffs, rates and sizes by level, mobs of the animal,
  villager, generic and heat kinds only, client `bodyCues` and `bodyCueRange` 24 (row `temperature #96`).
- Ruling CS-163 (owner, 2026-12-12): the heated water ruling above stands: water touching a magma block is burning, one
  block on is hot, then warm, and a mob or player in heated water feels that step value, not a blend with the
  surroundings. Code change in HeatRules (heatedWater, inFluid), then retest CSW-86 (`temperature #77`).
- Ruling CS-164 (owner, 2026-12-12, two answers merged; the second wins for fluids, the first for blocks): swimming in
  a fluid applies that fluid's own heat. Honey blocks are not a fluid: they give the sticky clothing effect only, like
  slime blocks and other sticky surfaces. Mobs feel sticky too, except sticky mobs (slimes) and bosses. Sticky cuts
  jumping so a full-block jump is impossible (honey's magnitude) and gives 0.6x movement speed on blocks that are not
  sticky; the sticky effect and a sticky block's own slowdown do not stack (the largest slowdown wins). Sticky fluids
  (usually warm) override the sticky clothing state while the wearer is in them; movement through them slows close to
  vanilla lava, sprint swimming allowed; they are murky like lava; Sugar Rush lets the player see (tinted like water)
  and swim through them as through water. Sticky is one effect, colored per fluid; full sticky = 2 slime pieces, half
  sticky = 1, stacking with worn slime armor up to the 4-piece effect. Code change, then rewrite and retest CSW-87
  (`temperature #74`).
- Ruling CS-121, CS-150 (owner, 2026-12-11): every robe and armor piece is dyed to match that part of the mob (evoker
  and illusioner robes too). Some magic humanoids, naturally spawning clerics among them, can spawn with the upgraded
  robes. Code change (`temperature #80`).
- Ruling CS-144 (owner, 2026-12-11): comfortable ranges: fire mobs burning and hot, heat mobs hot and warm, flesh mobs
  warm, slime and magma cube keep their own rule, bugs warm with harsher cold penalties (audit the current bug list,
  CS-185), cave centipede exempt (spawns acclimated to its depth). Rows `temperature #76`, `#78`, `#103`.
- Ruling CS-145 (owner, 2026-12-11): mob clothing and acclimation as built, plus other desert or heat hats and hoods
  (to identify, CS-186) for arid and dry villagers (`temperature #79`).
- Ruling CS-146, CS-147, CS-148, CS-149 (owner, 2026-12-11): as built.

### 11.5 Freezing water (CS-79 to CS-82)

- Ruling CS-79 to CS-81: as built, except: covered water freezes at freezing (10) and melts above freezing; water with sky
  access freezes at cold (25) and melts above cold. Freezing runs on water blocks' own random ticks (each tick checks
  sky access or cover and whether the biome's temperature allows it), in place of the ice-face and column scans.
- Ruling CS-82 and CS-89: the recolored pack icicle (Immersive Weathering's item) is the only icicle in inventories; the Sharp
  Icicle is not obtainable in survival (hidden, swaps into the pack icicle). The pack icicle is also a weapon: +2.5
  attack damage, 8 durability, unbreakable while a Frostbitten holds it, and still places icicles. 40% of Frostbitten
  hold one; 5% of naturally spawned strays hold one instead of a bow.
- Ruling CS-151, CS-152 (owner, 2026-12-11): as built.
- Ruling CS-153 (owner, 2026-12-11): as built (no spread out of thin ice), plus broken thin ice turns to water only
  with at least 2 water source neighbors on its sides (`biomes #26`).
- Ruling CS-159 (owner, 2026-12-11): the pack's ice features (crevasse, ice caves, freezing water) also place rare ice
  at Rare Ice's chance (`mod-integration #162`).

### 11.6 Frostbitten, 26.4 content, crevasses (CS-84 to CS-95)

- Ruling CS-84, CS-86, CS-87, CS-90, CS-91, CS-94, CS-95: as built.
- Ruling CS-85: the 26.4 potion effect is renamed "Frost" (potions follow, "Potion of Frost"); the temperature level keeps
  "Freezing".
- Ruling CS-88: add the thick icicle base (mixin into pointed dripstone's state, pack blockstate, 1/3 of thick columns), its
  own row with an in-game check of Immersive Weathering growth and falling.
- Ruling CS-92: crevasses have 0 to 3 blocks of air between the water and the lid. The lid stays Immersive Weathering thin ice,
  made non-leaking by a mixin (thin ice over air does not spill). 26.4's brittle ice is still ported but disabled in
  the pack.
- Ruling CS-93: Frostbitten Backport ports all of 26.4's ice cave content (large icicles, ore variants, ice band surface rule)
  because it is distributed on its own; the ice caves generate there through the jar's own biome source (no
  TerraBlender), switched off in the pack. Ice cave generation is not tested on its own (owner, 2026-12-10).
- Ruling CS-168 (owner, 2026-12-11): no world holds the sharp icicle item yet: disable Frostbitten Backport's sharp
  icicle item in the pack when it is loaded (`temperature #85`).
- Ruling CS-171 (owner, 2026-12-11): as set, plus projectile temperature: stray arrows, ice and snowball projectiles
  are cold (cool the player to mid cold); Parched arrows are warm (to mid warm). Row `temperature #104`.
- Ruling CS-172 (owner, 2026-12-11): ice cave outer shell permafrost; the inside mostly packed ice, with ice or snow
  surface layers 1 to 3 blocks common; cryosol patches on raised permafrost floors semi-common. Crystals spawn on any
  natural block, and also in frozen peaks, frozen mountains, icebergs and the other extreme ice biomes (replaces the
  Terralith-cave exclusion of `temperature #43`). Row `temperature #105`.

### 11.7 Snow drifts and frozen corpses (CS-96 to CS-103)

- Ruling CS-96, CS-102, CS-103: as built.
- Ruling CS-97: as built, except ice can be carved too.
- Ruling CS-98 with CS-112: the rate stays (it aims at a drift-per-chunk ratio), but extra drifts in a chunk are not cancelled
  and may merge with others (no per-chunk cap). Near drift edges and on top, layer counts vary like generated snow in
  snow biomes, up to the max snow layers.
- Ruling CS-99: as built (undug column: small plant becomes a snowy plant; dug column or tall plant: removed), and a column
  holding a plant has its snow lowered to fewer than 4 layers.
- Ruling CS-100: as built, plus chain, wood, copper and warming clothing join the corpse's armor pool in their valid slots.
- Ruling CS-101: the cold equipment table is common in frozen corpses and also appears in cold villages, ruins and loot
  structures (with CS-111's later loot update). A frozen corpse always holds: bread or another poor vanilla food,
  torches, wood, stone or copper tools (random durability; up to a full set, higher counts less likely), logs and
  saplings of its biome (usually spruce; spruce as fallback), a copper or rarely iron shield in the offhand (torches
  or food may be there instead; a tool may be in the main hand), and waterskins of supercooled water (below freezing).
  Its rising (CS-102) starts once its inventory is cleared.
- Supercooled water: any waterskin holding water below freezing gets the tooltip "Supercooled: this fluid is below its
  freezing point, smooth undisturbed conditions have prevented ice crystals from forming". A waterskin left in a
  fridge also becomes supercooled. Drinking or pouring one gives Frost for 10 s and soaks the player with freezing
  water. Frost is negated while body temperature is warm or above.
- Ruling CS-122, CS-126, CS-127 (owner, 2026-12-11): as built.
- Ruling CS-124 (owner, 2026-12-11): the cold equipment warm piece list becomes a curated item tag via the tag helper
  (`corpses #11`).
- Ruling CS-128 (owner, 2026-12-11): deeper snowfields, centers 8 to 16 layers (`biomes #23`).
- Ruling CS-138 (owner, 2026-12-11): temperate also snows from y48 to y64 (y128 was a misread of the old height snow
  lines). A day fluctuation is picked twice a day (start of day, start of night), less than halfway to the nearest
  neighboring season or temperature band (`temperature #107`). Season gradient: 3 days before and 3 days after each
  change in temperate, cold, wet and dry climates, also for season effects such as precipitation, applied once a day
  (`temperature #108`). Rows `temperature #65`, `#66`.
- Ruling CS-157 (owner, 2026-12-11): snowball -> snow block at 1 in 8 by fan freezing; the D&D snowball -> layer
  recipe is dropped (`mod-integration #165`).
- Ruling CS-158 (owner, 2026-12-11): frozen corpse shield chance 20% (was 70%). Corpses also roll
  `minecraft:chests/igloo_chest` at 65% (2 to 8 items) until the Creative Loot overhaul (`corpses #13`).
- Ruling CS-160 (owner, 2026-12-11): clothing loot scales by world difficulty, a flat multiplier on the clothing loot
  tables, lower on harder: peaceful x1.5, easy x1, normal x0.75, hard x0.5 (`loot-tables #6`; config or not: CS-187).
- Ruling CS-161, CS-162 (owner, 2026-12-11): stairs hold up to 4 layers (vanilla snow layers clipped by the block
  shape; snow drip overlay kept). Bottom slab snow is walk-through until 4 layers on a full bottom slab, then solid;
  top slabs take snow layers underneath. Salt melts 2 layers at a time; snow in a block drops what a plain layer of
  that height drops. Later: snow on copycat and framed shapes and other vanilla shapes (`mod-integration #169`). Row
  `mod-integration #163`.
- Ruling CS-170 (owner, 2026-12-11): snow covers dirt paths and farmland. The first layer renders as 2 (one at normal
  height, one filling the 1/16 gap); the short block stays and breaking the snow leaves it as before (`mod-integration
  #128`).
- Ruling CS-174 (owner, 2026-12-11): y48 is the snow line in a temperate or cold biome's winter sub-seasons. In
  transitions, local temperature decides rain or snow; height cooling is static and separate from seasons. Test text
  change only (CSW-21).

### 11.8 Reading answers (CS-118, CS-119)

- Ruling CS-118 Spicy: both at once: a short spell where heat damage becomes 2x burning damage, and a longer heat immunity
  running together. Heat immunity does not stop Spicy's burning damage, but does stop lava, fire and other heat damage,
  with or without Spicy.
- Ruling CS-119 Ice marsh: moves to the cold season type with the cold group's natural height (3 to 6 layers); the "1 to 3"
  of CS-41 is dropped.

### 11.9 Section 9 leftovers and CS-68 machines (owner, 2026-12-11)

- Silk (insulator, heat 1.5): Wardrobe's 6 string -> 4 silk recipe becomes costlier, reading 6 string -> 2 silk; the
  silkworm tray and silverfish drops stay.
- Echo and felsic armor: Fire Resistance is dropped from both (they stay in the epic family). Felsic gets cold
  immunity instead: the body never falls past chilly while the set is worn (the mirror of the old fire immunity).
- Ruling CS-68 machines added as heat sources: Immersive Engineering furnaces (blast furnace, coke oven, arc furnace while
  running, 75 to 90 by type), PneumaticCraft heat blocks by their own temperature (cold sides too), and other mods'
  lit cooking blocks (ovens, grills, kettles, kegs over heat) at 75 like the Farmer's Delight stove.
- Still open: Thermoweave texture and the Thermometer level textures (art, the owner's); CS-121 (render owed).
- Ruling CS-129, CS-131, CS-132 (owner, 2026-12-11): each dragon piece gives 25% temperature immunity: distance from
  comfortable x0.75, 0.5, 0.25, 0 for 1 to 4 pieces; a dragon-scale-sewn piece counts as one dragon piece. Vinery
  apron, leggings and boots act as leather; `create_dd:visor_helmet` is dropped from the pack (row `mod-integration
  #168`). Rest as built (`temperature #54`, `#70`).
- Ruling CS-133 (owner, 2026-12-11): insulation kinds move from the config list to item tags per kind via the tag
  helper (`temperature #55`, `#56`). CS-134 as built.
- Ruling CS-135 (owner, 2026-12-11): Felsic works per piece (no full-set-only line), tooltip wording like the other
  families. Insulated armor shows 'Insulated with X' with the effect on a new indented line. Every armor piece with a
  temperature effect says so in its tooltip (`temperature #57`).
- Ruling CS-136 (owner, 2026-12-11): the swap cooldown also holds the event evaluations (join, respawn, gamemode,
  `/reload`). Body drift once every 3 s at 3x the step; level change cooldown 9 s (`temperature #52`).
- Ruling CS-137 (owner, 2026-12-11): 'Affected by' also names wetness or stickiness when they act (detail stays in the
  Thermometer). Warmth and Frigidness merge into Warmed and Chilled; the soul sprout gives no Chilled and pulls the
  body toward warm (`temperature #53`, `#102`).
- Ruling CS-165 (owner, 2026-12-11): plastic cooling stops at the comfortable middle (as built).
- Ruling CS-166 (owner, 2026-12-11): metal armor in the cold never takes the body below 10 by itself; below 10 in
  metal armor is possible from other factors (`temperature #8`, `#54`).
- Ruling CS-167 (owner, 2026-12-11): chef's hats (16) like a leather helmet; farmer's hat sun hat; IE earmuffs
  chilly-weather clothing; goggles and tiny potato no effect; durian helmet wooden; IE glider elytra; backpacks (6) no
  effect; IE powerpack and Power Grid portable battery metal, fitting the Curios back slot (battery note: CS-184).
  Curios items never affect temperature. Rename the families: 'warm clothing' = clothing that warms, 'cool clothing' =
  clothing that cools (`temperature #106`). Curios back slot, backpack and elytra behavior, open order and render
  layers, and Sophisticated Backpacks switching arrows, are TODO rows outside this plan (11.12). Row `temperature #50`.
- Ruling CS-169 (owner, 2026-12-11): prismarine cuts rain wetness only, not the rain part of the world value
  (`temperature #54`).
- Ruling CS-173 (owner, 2026-12-11): a pack hook rechecks the smokestack when a neighbor changes, then debug the
  remaining `lit=false` (CSW-04, -40, -67; rows `temperature #41`, `#58`).

### 11.10 Wrong HUD icons and cold particles in test shots (owner, 2026-12-13)

Found judging the r1212s shots ([armor_after](../test_captures/judgement/qrun_rows_CMP_res/CQ-CMP-14_armor_after.png)).

- **Ruling (owner, 2026-12-13): the temperature icons drawn in game are wrong.** They must be the confirmed
  seven-level set of 11.1 and 2.6, shown in [final_preview.png](cold_sweat/final_preview.png): per level the textures in
  `cold_sweat/final/` (`level_*.png`), the freezing and burning heart badges, and the globe and head marks. The jar
  still draws the interim art (vanilla effect frame plus Cold Sweat snowflake). Rows `temperature #26` (art into the
  jar) and `temperature #7` (HUD draws it); live check by the owner from the HUD shot.
- **Ruling (owner, 2026-12-13): the big blue-grey blocks in CQ-CMP-14 shots are the cold particles on the test bot,
  not a render fault.** Test bots and the capture player do not need temperature effects, so they get temperature
  immunity: no level effects, no damage, no particles (row `temperature #96` particles
  keep working for real players). Row `temperature #112`.

### 11.11 Defaults confirmed: CS-154 to CS-156, CS-183 to CS-187 (owner, 2026-12-13)

The owner left every item at its default in the decisions prompt, so each is a ruling as proposed or built:

- Ruling CS-154: ice cave bands stay a first-step feature of the ice caves biome (`frostbittenbackport:ice_cave_bands`).
- Ruling CS-155: ice caves stay a runtime extension of the overworld's multi-noise source (jar default on, pack config off).
- Ruling CS-156: drift fixes stay as built (each shape rolls on its own, +1 block cap, layer jitter 1 or 2).
- Ruling CS-183: the lowered soul fire overlay is made with `textureswapper/palette_swap.py` from the lowered fire, with the
  palette of the vanilla soul fire sprite.
- Ruling CS-184: the Power Grid portable battery is only flagged on `mod-integration #46`; no change to it now.
- Ruling CS-185, CS-186: the agent lists the bug mobs (mob kind tables and the
  [28-mob audit](cold_sweat/no_spawn_mob_audit.csv)) and the desert or heat hats and hoods for the owner's review
  before the changes are built.
- Ruling CS-187: the clothing loot difficulty multiplier is fixed in code (peaceful x1.5, easy x1, normal x0.75, hard x0.5).

### 11.12 Scope rulings (owner, 2026-12-13)

- **Out of this plan:** `creative-compat-publish #59` and `#60` (Curios back slot, backpack and elytra behavior, render
  layers), `storage-and-item-loss #19` (Sophisticated Backpacks switching arrows) and `creative-brewing #5` (keg and wine
  aging on time) are not cold sweat work. They stay TODO rows with the plan field cleared; none is built in the cold
  sweat run. Their rulings (CS-142, CS-167) are recorded in the
  [answers doc](testing/orchestration_2026-12-11_answers.md) section 2 and the rows.
- **Stay in the plan, later:** `temperature #109` and `mod-integration #169` (their rows say later); `temperature #99`
  stays pinned. Every other open rework row is built.
- **`temperature #74` dripping overlay:** `textureswapper/palette_swap.py` on the existing wet-droplet overlay, palette
  taken from each sticky fluid's own still texture; one overlay per fluid, each with its own `sources.csv` row.
- Ruling CS-185 (`temperature #103`, owner, 2026-12-13): warm bugs are `cockroach`, `fly`, `minecraft:spider`,
  `plantain_spider`, `leafcutter_ant`, `minecraft:bee`, `minecraft:cave_spider`, `minecraft:silverfish` and
  `supplementaries:firefly`; `tarantula_hawk` stays warm; the cave centipede (head, body, tail) is exempt. The firefly is
  pinned for investigation (row `temperature #116`). List with rulings:
  [bug_mob_list.csv](cold_sweat/bug_mob_list.csv). Build owed.
- Ruling CS-186 (`temperature #79`, owner, 2026-12-13): `simplehats:explorerhat`, `fez`, `fishing_hat`, `bandana`,
  `bandanargb` act like leather. The sun hat family (cool clothing, heat only) gains `wardrobe:farmers_hat_helmet`,
  `simplehats:farmerbrim`, `hearthandharvest:farmers_hat`, `simplehats:sombrero`, `cowboy`, `cowboyrgb` and `palmtree`.
  Every other row of [heat_hats_list.csv](cold_sweat/heat_hats_list.csv) is unchanged. Build owed.
- **`creative-split #5`** (creativecompat -> creativeelements rename): go ahead; the CS-34 hold is cleared. Runs last in
  its lane.

### 11.13 Lane E defaults: CS-190 to CS-193 (owner, 2026-12-13)

- Ruling CS-190 (`temperature #105`): thicker ice cave lining: packed ice 3 to 4 blocks deep from the cave air, the
  permafrost shell moved out to match (to 5 or 6 blocks); the rest as built (permafrost shows on about one wall in five,
  floors under 1 to 3 blocks of ice or snow block, cryosol on raised permafrost floors, ores stay).
- Ruling CS-191 (`temperature #105`): jagged peaks and snowy slopes join the surface crystal biomes (frozen peaks, ice
  spikes, frozen oceans, Terralith's frozen cliffs and glacial chasm); 2 to 4 groups a chunk as built.
- Ruling CS-192 (`corpses #13`): no golden apple: the frozen corpse's 65% roll is a copy of the igloo chest's 2 to 8 item
  pool only (vanilla's first pool), not the whole table.
- Ruling CS-193 (`loot-tables #6`): as built: the difficulty multiplier applies to the clothing pools of cold and hot
  structure chests; the frozen corpse's cold equipment roll stays unscaled.

### 11.14 Lane A defaults: CS-188, CS-189 (owner, 2026-12-13)

- Ruling CS-188 (`temperature #50`, `#106`): Wardrobe's leather, brewing and fishing aprons act like leather (a neutral
  pull), not as chilly-weather clothing. Warm and cool clothing must be about 1.5 times as strong at their own side as
  leather's pull from one side (equal would make them pointless, as leather pulls both ways); reached by raising them
  or slightly lowering leather, whichever has the least knock-on. Built: leather is its own family
  (`creativeelements:clothing/leather`, `[temperature.clothing] leather`), 1.5 -> 1.0 levels toward comfortable's
  middle from either side (it was +1.5 warmer, up to warm's hot edge, as chilly-weather clothing); warm clothing stays
  1.5 (chilly weather) and 2.5 (cold weather), cool clothing 1.5, so the ratios are 1.5, 2.5 and 1.5 (were 1.0, 1.67
  and 1.0 against leather's 1.5). Members: leather armor, the Vinery apron, leggings and boots (CS-129), chef's hats
  (CS-167), the three Wardrobe aprons. Reading: CS-194.
- Ruling CS-189 (`temperature #26`): the HUD art stays as shipped; the four `confirm` rows of
  `texture_sources/sources.csv` stay `confirm` and are item 2 of the license checklist in the release skill's
  pre-checks (`.claude/skills/release/SKILL.md`): the All Rights Reserved Supplementaries globe is swapped or its
  permission checked, and the Quark palette and Buzzier Bees sun rows cleared, before any distribution.

### 11.15 Readings CS-194, CS-195 (owner, 2026-12-13)

- Ruling CS-194 (`temperature #106`, `#50`): leather goes back to warm clothing for chilly weather (+1.5 levels, one
  side, up to warm's hot edge), with the Vinery apron set (CS-129) and chef's hats (CS-167). The "neutral pull" of
  CS-188 is a separate comfortable equipment family (`creativeelements:clothing/comfortable`,
  `[temperature.clothing] comfortable`): 1.0 level toward comfortable's middle from either side, never past it, no
  slower drift. Members: Wardrobe's leather, brewing and fishing aprons (CS-188) and the CS-186 hats
  `simplehats:explorerhat`, `fez`, `fishing_hat`, `bandana`, `bandanargb`. Warm and cool clothing 1.5 against
  comfortable's 1.0 is the 1.5x. Built (lane A4): the `leather` family and key are gone; tooltips and JEI pages
  updated ([cold_sweat_clothing_families.md](cold_sweat_clothing_families.md)); CSW-H49 replaces CSW-H41.
- Ruling CS-195 (`temperature #102`): Warmed and Chilled levels stay as built; the soul sprout's 10-point move toward
  warm's middle runs over 15 seconds (`[temperature.food] soulSproutSeconds`, 0 = at once); a second sprout adds its
  points and restarts the 15 seconds. Built (lane A4), CSW-H50.

### 11.16 Readings CS-196 to CS-200 and the precipitation redesign (owner, 2026-12-13)

- Ruling CS-196 (`temperature #107`): day fluctuation share 0.25 (was 0.45); the snow-season cap stays. Cases:
  [design_creative_environment.md](design_creative_environment.md) section 3.
- Ruling CS-197 (`temperature #117`): rain or snow is one bool from the biome's season type, time of day, season
  gradient and day fluctuation (the season value with the snow-season lowering, plus the time of day, under cold's top
  edge), for all ground from y48 up to the first height snowline; from the snowline up it always snows. The snowline is
  each climate's fixed line, the "Cold at" column of 2.4 (reading: temperate y320, cold y192, frozen everywhere, warm
  y448; CS-206). A warm winter does not remove a snowline, a cold spring fills snow from the ground up to it; height
  temperature never decides snow (it still cools players and mobs). Gaps (design section 2.2): biomes that declare no
  precipitation stay dry, dry and tropical still rain in Mid Wet; `terralith:mountain_steppe` and `skylands` get a
  season type (cold and temperate, CS-207); cave biomes take their cave value from `[temperature.underground] caves`
  (unlisted ones keep Serene Seasons' answer, CS-208); rain or snow at y48 keeps falling in open pits down to y16 and
  places snow layers down to y32; the per-biome winter-only snow tags are dropped; the server's precipitation settings
  reach clients on join; snow and the HUD share the 25 edge (a snow season reads 24.9, cold). The Nether and the End
  stay vanilla; thunder as built (CS-127). Boundary redraw (merge at the next release, `creative-split #20`): Calendar
  keeps time, season types, crop seasons, grass hooks and the season rain rule; the season -> weather rule moves to
  Elements, Calendar's snow line, y80 rule and height snow hook are removed.
- Ruling CS-198 (`temperature #104`): snowball 3 points toward mid cold per hit; ice ball, ice shard, stray arrows (and
  Immersive Weathering's falling icicle, the only icicle that hits, CS-209) 6; Parched arrows 6 toward mid warm.
  Cooldowns like ender pearls: snowball 5 ticks, ice ball 10 ticks.
- Ruling CS-199 (`temperature #73`): the LowOnFire fire is vanilla fire_1 lowered 5 px (design section 4), so the soul
  fire overlay is vanilla-derived and off the release license checklist.
- Ruling CS-200 (`temperature #74`): a slime-green drip for slime blocks, one more palette swap with the vanilla slime
  block texture as palette; the rest as built.

### 11.17 Readings CS-201 to CS-205 (owner, 2026-12-13)

- Ruling CS-201 (`temperature #76`, `#78`): the older notes for flesh and heat mobs stand (2.8, 11.4) and the lane A5
  reading (spans driving only cues and the interval) is dropped. Flesh mobs (Biomancy flesh blobs, Flesh That Hates)
  sit one level warmer than a player: comfortable in warm, warm in hot, hot in burning, burn in lava or fire, chilly in
  comfortable, freezing in cold. Piglins and the other Nether heat mobs: comfortable at burning and hot, chilly at warm,
  cold at comfortable, freezing below. World: the flesh-heap biome (`biomesoplenty:visceral_heap`, Creative Elements
  `netherWarmBiomes`, 67.5) reads warm, the rest of the Nether hot (82.5); already so. Built (lane A7): both kinds act
  at that scale level in effects and cues (`MobRules.familyLevel`), the 2.8 steps moved onto it: heat chilly slowed,
  cold slowed and weak, freezing very slow, weak and frost damage (1.5x), no heat damage at burning; flesh chilly
  Slowness I and Weakness I, cold Slowness II and Weakness I, freezing Slowness III, Weakness II and frost damage,
  nothing from heat (reading CS-211).
- Ruling CS-202 (`temperature #103`): warm bugs are comfortable from comfortable's middle to hot's middle; from hot's
  middle their felt heat rises to the top of burning at the top of burning; chilly from comfortable's middle down to
  chilly's middle, cold from there to the end of cold, freezing beyond. No natural spawns below chilly; no sweat or
  shiver cues; Slowness I at chilly, Slowness II and Weakness I at cold and below; burning gives no slowness; no frost
  damage (lane A5's table and its frost damage replaced). The cave centipede stays exempt (temperate, the 2.8 bug table,
  acclimated to its depth at spawn). Built (lane A7): `MobRules.bugLevel`, `bugSpawns`, the spawn check
  `MobTemperature.onCheckSpawn` (reading CS-212).
- Ruling CS-203 (`temperature #80`): as built (evokers, illusioners and witches roll Divine robe pieces at the cleric
  chances, dyed the robe's color).
- Ruling CS-204 (`temperature #85`): no icicle logic in Frostbitten Backport: it always registers its sharp icicle;
  icicle selection is pack behavior. Built (lane A7): the Immersive Weathering check, the IW fallback in `heldIcicle` and
  the inventory conversion are gone from the mod (its `icicleItem` key stays: the pack config names the IW icicle); the
  pack hides the sharp icicle in JEI again (removed_items.js), Creative Common's swap list merge rewrites stacks in the
  world and Creative Compat's `SharpIcicleSwap` turns one reaching a player's inventory into the pack icicle.
- Ruling CS-205 (`biomes #26`): as built (broken thin ice stays water only beside 2 water sources that are not thin ice).

### 11.18 Readings CS-206 to CS-213 (owner, 2026-12-13)

- Ruling CS-206 (`temperature #117`): the fixed plan 2.4 snowlines (temperate y320, cold y192, frozen everywhere, warm
  y448) are the owner's "fixed snowlines"; as built.
- Ruling CS-207 (`temperature #117`): as built (`terralith:mountain_steppe` cold, `terralith:skylands` temperate).
- Ruling CS-208 (`temperature #117`): every cave biome in the pack's jars joins the cave list
  (`[temperature.underground] caves`), `frostbittenbackport:ice_caves` included, so none falls back to Serene Seasons.
  Built (lane A8): 26.4's ice caves 17.5 like Terralith's; the Terralith andesite, diorite, granite, tuff, fungal,
  infested and crystal caves listed as `depth` (plan 2.5: temperature by depth) and rain (reading CS-214); 18 entries.
- Ruling CS-209 (`temperature #104`): a stray's icicle melee hit cools 6 points toward mid cold like the ice
  projectiles. Built (lane A8): `[temperature.sources] projectiles` lines `mob id@held item id=target,points`
  (`minecraft:stray@immersive_weathering:icicle`, `@frostbittenbackport:sharp_icicle`); a shield block stops it.
- Ruling CS-210 (`temperature #117`): tools/gen_weather_table.py is rewritten to the CS-197 rule now (lane G).
- Ruling CS-211 (`temperature #76`, `#78`): flesh and heat mobs get the player level effects at their scale level (the
  generic mob effect of `#78`), not the 2.8 steps. Built (lane A8): `MobRules.family`, frost damage at freezing at the
  player rate.
- Ruling CS-212 (`temperature #103`): warm bugs never spawn below chilly's middle (as built: felt under 32.5 on their
  scale); the hot side is compressed so hot and burning sit in a short band near the top and bugs then get the burning
  effects. Built (lane A8): warm from hot's middle, hot from 95, burning from 98, the player level effect on the hot
  side and heat damage at burning (reading CS-217).
- Ruling CS-213 (`mod-integration #128`): the path and farmland gap filler goes under a single snow layer only. Built
  (lane A8).
- `mod-integration #163` (CS-161, CS-162) built (lane A8): stairs hold 1 to 4 layers (1 is SRM's cap, more lie on the
  lower step drawn as a vanilla snow layer cut to the space the upper step leaves); bottom slab and stairs snow
  walk-through until 4 layers, then solid at 14 px; a top slab takes 1 to 4 layers under it (SRM's slab holder holding
  the top slab); salt takes 2 layers a melt from any snow-holding block, heat 1; drops as before (a plain layer of that
  height). Readings CS-215.
- `mod-integration #162` (CS-159) built (lane A8): Rare Ice's vein runs again after the ice cave lining and crevasses
  (Creative Worldgen pack `frostbittenbackport+immersive_weathering+rare_ice+terralith`); water the pack freezes becomes
  rare ice at Rare Ice's density (reading CS-216).

### 11.19 Readings CS-214 to CS-217, blizzards, frozen snow, effect icons (owner, 2026-12-13)

- Ruling CS-214 (`temperature #117`): Terralith's fungal caves are temperate (cave value 50, not `depth`); in every
  listed cave biome (by depth or not) a column open to the sky at precipDecisionY (y48; the top block at or below it,
  or below the position when higher) takes the surface biome's season answer, the pit rule; a covered column keeps the
  cave value (cold snows, `depth` rains). Built (lane A9): `Precipitation.snows` with `TempCurves.caveOpen`.
- Ruling CS-215 (`mod-integration #163`): as built.
- Ruling CS-216 (`mod-integration #162`): rare ice only in worldgen: the freezing-water rare ice
  (`compat/RareIceFreeze`) is removed, water freezes to plain ice; the ice cave vein pass stays.
- Ruling CS-217 (`temperature #103`): find out whether the burning level effect slows. Finding (lane A9, nothing
  changed): yes; answered in 11.20.
- Ruling, blizzards (`temperature #117`): night snow and day rain at season borders are intended. Snow with thunder
  (storm peak piling, Snow! Real Magic's falling snow and storm piling, the blizzard temperature) is a blizzard only in
  winter where the snow is seasonal (temperate, cold, permanent spring and autumn; a cave takes the surface biome
  above it); elsewhere a thunderstorm that snows is plain snowfall. CS-127 (winter thunder kept) stays: it is what lets
  winter storms reach thunder. Built (lane A9): `Precipitation.blizzard`, `TempCurves.blizzardClimate`, used by
  `SrmSnowfall`, `StormSnow`, SRM's random tick and blizzard (`SrmHooksMixin`, `SrmWorldTickMixin`) and the world
  temperature's thunder line.
- Ruling, frozen snow (`temperature #117`): frozen-typed biomes snow even where the biome declares no precipitation.
  Owner change the same day: no code override; the biome data declares snow. Built (lane A9): Creative Worldgen biome
  modifier type `creativeworldgen:precipitation` and `forge/biome_modifier/frozen_snowfall.json` over the tag
  `#creativeworldgen:frozen_snowfall`; the only frozen-typed biome declaring none in the pack's jars is
  `terralith:rocky_mountains` ([weather_by_biome.md](weather_by_biome.md) 2.5, now empty).
- Ruling, effect icons (`temperature #26`): the six 18 px `mob_effect` level icons (freezing, cold, chilly, warm, hot,
  burning; no comfortable effect is registered) are the final level icons scaled with `scale_tex.py --down 7 --canvas
  18 --anchor center`; preview [effect_icons_preview.png](cold_sweat/effect_icons_preview.png). Visible only in JEI
  through Just Enough Effect Descriptions (the inventory and HUD lists hide them, `LevelEffect.initializeClient`, and
  the instances carry no icon flag); user check CSW-243.

### 11.20 Heat levels without slowness, effect icon variants (owner, 2026-12-13)

- Ruling CS-217 (`temperature #103`; the 2.6 table): burning allows sprinting; no heat level slows (the 15% "temperature
  slowness" of hot and burning goes; the cold side keeps its Slowness at cold and freezing); the heat side's positive
  movement effect is the speed trade-off, Speed III at burning (warm 5% and hot 10% unchanged: the owner named only
  the slowness). Bugs follow the same. Built (lane A10): `EffectRules` features `SLOWNESS_HOT` and `NO_SPRINT_HOT`
  removed, `costlySprint` (warm and hot only: burning sprints at the normal hunger cost, jumping at burning still costs
  50% more); `LevelEffect` adds the movement slowness only on the cold side; `MobRules` drops the cave centipede's
  burning Slowness I (warm bugs and every mob on the level effects follow `LevelEffect`). The hot description no
  longer says "No sleeping" (hot may sleep since CS-123). Headless CSW-H60; live CSW-25, -26, -27, -235, user check CSW-244.
- Ruling CS-218, effect icon variants (`temperature #26`, owner 2026-12-13): the freezing and burning 112 px icons were
  rebuilt from the recorded recipe with the owner's tools (pixel-identical to `final/`), giving a badge-free base and a
  separate badge ([effect_icon_variants/](cold_sweat/effect_icon_variants/), commands in `sources.csv`). Shipped: the
  badge-free icon scaled to 18 px with the heart badge downscaled on its own to 6 px (candidate B of
  [effect_icons_badge_sizes.png](cold_sweat/effect_icons_badge_sizes.png)), and the badge-free 18 px icon as
  `mob_effect/<level>_nobadge.png`; the client config `[temperature] effectIconBadges` (default true) picks which one
  the JEI effect pages show, read live (client mixin `MobEffectBadgeMixin`). User check CSW-245.

## 12. Build order for sections 9 to 11 (agent, 2026-12-11)

Rows for the section 10 and 11 rulings written 2026-12-11 (orchestration lane A, unattended, EX-1 to EX-5 apply).
Phases build in order; rows inside a phase in any order. Status lives in the rows.

| Phase | Work | Rows | Target |
|---|---|---|---|
| R1 | Run r1206cs fixes, crash first | `corpses #10`, `temperature #39` with `#60`, `#42`, `#46`, `#40` (CS-46, CS-47), `blockrunner #33`, `corpses #11`, `temperature #38`, `#44`, `#47`, `#37`, `#45`, `#43`, `mod-integration #127`, `#128`, `biomes #23` | Elements, Frostbitten Backport, KubeJS |
| R2 | Armor and insulation rework (section 9) | `temperature #49` (umbrella): `#54`, `#67`, `#70`, `#55`, `#56`, `#57`, `#58` with `#41`, `#52`, `#53`, `#50`, `#51`, `#59` with `#90`, `#61` (name only, EX-3), `#62`, `#89`, `#64`, `#71` | Elements, KubeJS |
| R3 | World temperature and heat sources | `temperature #65`, `#66`, `#63`, `#72`, `#91`, `#73`, `#74`, `#77`, `#75`, `#88` | Elements, KubeJS |
| R4 | HUD and thermometer (owner icons owed, EX-3) | `temperature #68`, `#69`, `#26` | Elements |
| R5 | Mobs | `temperature #76`, `#78`, `#79`, `#83`, `#82`, `#80` (after CS-121), `#81`, `#48`, `creative-split #7`, `temperature #85` | Elements, Frostbitten Backport |
| R6 | Water, ice, 26.4 content | `temperature #84`, `#86`, `#87`, `biomes #26`, `creative-split #8` | Elements, Frostbitten Backport |
| R7 | Snow and drifts | `blockrunner #35`, `#36`, `mod-integration #161`, `#163`, `#164`, `#165`, `biomes #25`, `#27`, `corpses #12`, `#13` | Elements, Worldgen, Loot, KubeJS |
| R8 | Housekeeping, after phase 7 | `creative-split #5`, `#6`, `mod-integration #162` | Elements, Compat, Delight |
| later | Loot update (CS-111) | `loot-tables #6` | Loot |

Progress 2026-12-11 (lane A agents): R1 part 1 built (`corpses #10`, `temperature #39`, `#60`, `#42`, `#46`, `#40`;
defaults CS-122, CS-123). R1 part 2 (second agent): `blockrunner #33` (BlockRunner Snow tier stacked in 16-layer piles;
frost slowdown stacks by SN-7, CS-126), `corpses #11` (CS-124), `temperature #38`, `#47` (cold sources warmed freezing
places, CS-125) built; `#44` and `#45` were test faults (adaptive river; blaze dies in about 250 ticks by EX-10), tests
fixed. Analysed, not fixed (leads in their row logs): `temperature #37`, `#43`. R1 part 3 (third agent):
`mod-integration #127` (a test fault: SRM-12 rewritten over a chunk), `#128` (Serene Seasons ended winter thunder,
CS-127), `biomes #23` (overlapping drifts lowered snow; wall cap to convergence; CS-128 reading) built. R1 left:
`temperature #37` (rerun FBB-05 first), `#43` (crevasse check), both for the next scratch wave. R2 part 1 (fourth
agent): armor families and the target calculation, `temperature #54`, `#70`, `#67`, `#58` with `#41`, `#90` with `#59`,
`#64`, `#50` built (readings CS-129 to CS-131). R2 part 2 (fifth agent): insulation kinds, the anvil-like sewing
table and its JEI tab, `temperature #55`, `#56`, `#51` built (defaults CS-132 to CS-134). R2 part 3 (sixth agent):
tooltips with `tooltipStyle` (`#57`), event-driven level effects (`#52`), the effect shown only by the pack's widget
with its causes (`#53`), Thermoweave names (`#61`), no chameleon (`#62`), silk 6 string -> 2 (`#89`), Spicy and Heat
Immunity (`#71`) built (defaults CS-135 to CS-137); R2 done. R3 part 1 (seventh agent): snow line region and season
blend (`#65`, `#66`, `[temperature.season]`, default CS-138), ice marsh to cold (`#63`) built; part 2: walls stop
drying (`#72`), machine heat (`#91`, CS-139), soul fire heat damage and overlay (`#73`, CS-140), heated water (`#77`)
built; sticky fluids give the slime effect (`#74`, logic; its recolored dripping overlay is owner art, row stays In
Progress), supercooled waterskins (`#88`, CS-141) built. R3 part 3 (eighth agent): kegs read the heat at
checkpoints of progress and Vinery bottles once per aging day, on the pack scale (`#75`, CS-142; Creative Brewing
built, not installed); R3 done but the `#74` overlay art. R4 (eighth agent): HUD icons between hearts and food with Cold Sweat's heat
vignette and fog (`#68`), the Thermometer widget on Cold Sweat's gauge art (`#69`) built (CS-143); `#26` stays art
owed (EX-3, its row log lists the sizes). R5 part 1 (ninth agent): frozen kind and water mobs (`#76`, audit
[no_spawn_mob_audit.csv](cold_sweat/no_spawn_mob_audit.csv)), the player level effect on mobs (`#78`), caps and
hot-biome clothes, creepers (`#79`), conversions by time at the level (`#82`; Parched hook waits on `creative-split #7`),
the 15 s / 3 s reading interval (`#83`) built (CS-144 to CS-146); `#48` was a test fault. R5 part 2 (tenth agent): the 26.4 Parched in Frostbitten
Backport (`creative-split #7`; the `#82` hot skeleton hook is live); witch hats in Creative Elements
(`#81`, CS-147, CS-148; Creative Common rebuild for the dict keys). R5 part 3 (eleventh agent): the pack icicle as
a weapon, Sharp Icicle merged into it, Frostbitten and stray icicles (`#85`, CS-149), pillager, illager and witch cold
gear (`#80`, CS-150; the CS-121 render is client check CSW-98) built; R5 done. R6 part 1 (eleventh
agent): the 26.4 effect named Frost in the pack (`#86`, pack lang in `namechanges.js`) built. R6 part 2 (twelfth
agent): freezing on water random ticks (`#84`, CS-151; `WaterRandomTickMixin`, the chunk look removed), the thick
icicle base (`#87`, CS-152; Creative Compat), crevasse air gap 0 to 3 and thin ice that holds its water (`biomes #26`,
CS-153; Frostbitten Backport, Creative Compat, Creative Worldgen) built. Next: `creative-split #8` (Frostbitten
Backport ships 26.4's ice cave content: read the 26.4-rc-1 client jar with Vineflower per
[frostbitten-backport](agent_notes/frostbitten-backport.md), re-implement, not translate; large icicle feature, ore
variants, the ice band surface rule, and a jar-own biome source placing `frostbittenbackport:ice_caves` without
TerraBlender, all behind one config key off by default in the pack; no in-game ice cave test by CS-93), then R7. R6 part 3
(thirteenth agent): `creative-split #8` built (large icicles, the 21 ice cave ore placements, the band rule as a
feature CS-154, placement by extending the overworld's multi-noise source CS-155, `[iceCaves] generate` off in the
pack; tests FBB-H03, FBB-17); R6 done. R7 part 1 (thirteenth agent): `mod-integration #161` built (ice ball recipe
from snowballs, it took snow layers; the hand-broken layer already dropped nothing, so SRM-38 and SRM-36 text only).
`mod-integration #165` waits on a Creative Common helper (`global.NCH` has no D&D freezing recipe, only `ddSanding`; a
`ddFreezing` helper is a shared helper edit, announced to the orchestrator first, then a Creative Common rebuild; a fan
recipe is one item in, so "8 snowballs -> 1 block" becomes a 1/8 chance per item). Next: R7 `biomes #25` with `#27`
(Creative Worldgen `worldgen/drift/SnowDriftFeature`), then `blockrunner #35`, `#36`, `mod-integration #163`, `#164`,
`corpses #12`, `#13`, `#165`. R7 part 2 (fourteenth agent): drift fixes `biomes #25`, `#27` (1-block rise cap,
shapes roll on their own and merge, varied tops, ice carved, plant columns under 4 layers; reading CS-156; the r1206cs
rate counted natural snow), long falls into deep snow and powder snow climbing `blockrunner #35`, `#36`,
`global.NCH.ddFreezing` with layer -> block at 1 in 8 `mod-integration #165` (CS-157, ruled by the owner 2026-12-11: snowball -> snow block), storm snow
back within a day `#164`, corpse armor pool `corpses #12` built (Creative Worldgen, Elements, Common built, not
installed). Next: `corpses #13` (FrozenCorpse inventory, the cold equipment table in cold villages, ruins and loot
structures through Creative Loot, rising once the inventory is cleared in Compat's FrozenCorpses), then
`mod-integration #163` (Snow! Real Magic snow-holding partial blocks as snowlogged layers: SnowPiles.isCell, the
break rules by tool and layer count, crouch-collect), then R8. R7 part 3, R8, later (fifteenth agent): the frozen
corpse kit `corpses #13` (CS-158; Creative Worldgen built, not installed), Creative Elements optional for Creative
Delight `creative-split #6` (Creative Delight built, not installed), Rare Ice hooks audited `mod-integration #162`
(CS-159, nothing to build), clothing by temperature in cold and hot structure chests `loot-tables #6` (CS-160, owner to
confirm; script only) built. Left: `mod-integration #163` analysed, not built (its row log has the path through SRM's
`SnowCoveredBlockEntity` and `SnowVariant.layers()`; needs client model work, a plan part of its own), `creative-split
#5` held (CS-34: another session's item physics files are still uncommitted in the working tree). Plan finish
(writeup, test list pass, changelog bullet) waits on those two. R7 part 4 (sixteenth agent): `mod-integration #163` built
(Creative Elements `compat/SrmHeldSnow`, built, not installed): Snow! Real Magic's fences, gates and walls hold 1 to 8
layers, its slab 1 to 4 on the slab's top half, its stairs their 1-layer cap (CS-161); the count lives on SRM's block
entity options beside the R19 look flag; SRM's own `layers()` answers it, so its collision and its render (a vanilla
snow layer model of that height) follow with no new model or art; piles, storm snow, snowfall and the storm melt
count it; breaking and scooping by CS-162. Tests SRM-40 to SRM-44. R7 done; left: `creative-split #5` held (CS-34),
then the plan finish.

Progress 2026-12-13 (orchestration_2026-12-13 lane A, first agent): `jei-coverage #39` rebuilt for R51 Q6 (creative
players anywhere, admins and cheats players). HUD art: the confirmed seven-level set copied into the Creative Elements
jar (`#26`) and drawn by TempHud (`#7`); test bots and the capture player temperature immune (`#112`; TestImmunity).
Armor and level effects: sleep refused only at freezing or burning (`#42`), the 9 s swap cooldown also holds the event
evaluations and the body drifts every 3 s at 3x (`#52`), dragon pieces 25% immunity each (`#54`, `#70`), metal floor
10 and no curio insulation (`#8`), prismarine cuts rain wetness only (CS-169), CS-167 families (`#50`; Wardrobe aprons
default CS-188), smokestack recheck on neighbor change (`#41`, `#58`), "Affected by" names wetness and sticky fluids
(`#53`). Left for the next agent: `#55`, `#56` (insulation kinds as item tags: needs Creative Common tag dict keys,
asked of the orchestrator), `#106` (family rename: tag ids are Creative Common dict keys), `#57` (tooltip wording),
`#102` (Warmth and Frigidness into Warmed and Chilled, soul sprout), then `#49` closes. New items CS-188, CS-189.


Progress 2026-12-13 (orchestration lane E: snow, ice, worldgen and loot outside Creative Elements): built the ice cave
layout and crystals (`temperature #105`, `#43`; Creative Worldgen `worldgen/icecave`, readings CS-190, CS-191),
snowfields 8 to 16 layers (`biomes #23`, CS-128), the curated warm wear tag (`corpses #11`, CS-124; one Creative Common
dict key, announced), the corpse shield at 20% and igloo roll at 65% (`corpses #13`, CS-158, reading CS-192), the
clothing loot difficulty multiplier as a loot condition (`loot-tables #6`, CS-160, CS-187, reading CS-193), the D&D fan
snowball -> block recipe (`mod-integration #165`, CS-157) and the visor helmet removal (`#168`, CS-131). Creative
Common, Creative Loot and Creative Worldgen built and installed (restart). Handed back to lane A: `biomes #26`
(Creative Compat thin ice break rule, CS-153) and `mod-integration #128` (Creative Elements snow on farmland and the
first-layer render, CS-170), both In Progress.

Progress 2026-12-13 (orchestration_2026-12-13 lane A, second agent): insulation kinds as item tags (`temperature #55`,
`#56`, CS-133), clothing families renamed warm_chilly, warm_cold, cool with leather split off as a 1-level pull both
ways (`#106`, CS-188 ruling 11.14, reading CS-194), Felsic per piece and the indented insulation line (`#57`, CS-135),
Warmth and Frigidness merged into Warmed and Chilled II and the soul sprout pull toward warm (`#102`, CS-137, reading
CS-195); umbrella `#49` at Testing. Creative Common slot: the dict keys above and DF50 (`blockrunner #37`, honey and
slime frameable). CS-189 ruled (11.14): the HUD art rows are item 2 of the release license checklist. Common, Elements,
Worldgen and Loot built and installed (restart). Left for later lane A agents: world temperature and water rows, mob
rows, `mod-integration #128`, `#162`, `#163`, `biomes #26`, `creative-split #5`.

Progress 2026-12-13 (orchestration_2026-12-13 lane A, third agent: world temperature, heat and water): one season model
for `temperature #65`, `#66`, `#107`, `#108` (CS-138, CS-174): the temperate snow line region is y48 to y64 and the
snow season lowering applies from y48 up, a 3-day-each-side gradient once a day for temperate, cold, tropical and dry
with nights a day ahead, and a day and night fluctuation under halfway to the nearest neighbor (`[temperature.season]`
regionTopY, gradientDays, dayFluctuation, fluctuationShare replace blendDays and the sine keys; readings CS-196,
CS-197). Heated water is a step value (`#77`, CS-163). Supercooled Frost reads the body before the drink, and the
fridge cools to 30 at 8 fixed times a day (`#88`, CS-141). Projectile temperature (`#104`, reading CS-198). Soul fire:
the lowered overlay from palette_swap (CS-183, art note CS-199), reversed animation, fire's damage at half its rate
(`#73`). Headless CSW-H44 to H48; live CSW-230 to CSW-232. Creative Elements installed (restart). Left:
`temperature #74` (CS-164 sticky code delta and the three dripping overlays: chocolate, honey, milk from Cold Sweat's
droplet.png and droplet_trail.png, which need a pack drip renderer since Cold Sweat's WetnessRenderer follows its own
wetness).

Progress 2026-12-13 (orchestration_2026-12-13 lane A, fourth agent): CS-194 and CS-195 answered and built (11.15):
leather is chilly-weather clothing again and the aprons and five Simple Hats form the comfortable equipment family
(`temperature #106`, dict key in Creative Common 0b345f3d8); the soul sprout pull runs over 15 seconds (`#102`). Sticky
(`temperature #74`, CS-164): full and half Sticky, slime share outside the fluid only, 0.6x grounded speed without
stacking, honey's jump, lava-like drag and fog with Sugar Rush as water, mobs except slimes and bosses, honey and slime
blocks; the pack's own drip overlay from 6 palette swaps (preview
[sticky_droplets_preview.png](cold_sweat/cs164/sticky_droplets_preview.png)); reading CS-200. Headless CSW-H49 to H51;
live CSW-87, CSW-226, CSW-228, CSW-233. CS-199 is item 3 of the release license checklist. Creative Common and
Creative Elements installed (restart).

Progress 2026-12-13 (orchestration_2026-12-13 lane A, fifth agent: mob rows): comfortable spans by kind (`temperature
#76`, `#78`, CS-144): the 2.8 fire, heat and flesh tables already matched, so the spans now drive the reading interval
and the body cues (reading CS-201). Warm bugs (`#103`, CS-185): the bug table counts from the range, frost damage at
freezing, the cave centipede temperate and acclimated to its depth (reading CS-202; the firefly has no entity yet,
`#116` stays pinned). Sun hats (`#79`, CS-186): the seven new members tagged and in the dry villager hat pool (four
Creative Common dict keys). Magic humanoid Divine robes (`#80`, CS-150, reading CS-203). The sharp icicle is not
registered beside Immersive Weathering (`#85`, CS-168, reading CS-204). Headless CSW-H52 to H54; live CSW-234 to
CSW-236, CSW-97 updated. Creative Common, Creative Elements and Frostbitten Backport installed (restart).

Progress 2026-12-13 (orchestration_2026-12-13 lane A, sixth agent: precipitation): CS-196 to CS-200 answered (11.16).
Rain or snow (`temperature #117`, CS-197) is Creative Elements' `Precipitation` at the end of Serene Seasons'
temperature read: one bool from the season value and the time of day, fixed height snowlines, pits (y48 answer down to
y16, layers from y32), cave values, the 25 edge, settings synced to clients; Creative Calendar's snow line, y80 rule,
per-biome snow seasons and height snow hook are removed, `mountain_steppe` and `skylands` tagged; readings CS-206 to
CS-209. Day fluctuation share 0.25 (`#107`, CS-196). Projectiles 3 and 6 points and throw cooldowns (`#104`, CS-198).
Slime drips (`#74`, CS-200); the soul fire overlay is off the license checklist (CS-199). Headless CSW-H48 extended,
CSW-H55; live CSW-21, -81, -230, -231 updated, CSW-237 to CSW-239 added, CSW-233 user check updated. Creative Calendar
and Creative Elements installed (restart). Left: weather_by_biome.md still models the Serene Seasons temperature for its
snow columns (CS-210); the Serene Seasons melt mixins stay in Calendar.

Progress 2026-12-13 (orchestration_2026-12-13 lane A, seventh agent): CS-201 to CS-205 answered (11.17). Flesh and
heat mobs act at their scale level in effects and cues (`temperature #76`, `#78`, CS-201; reading CS-211); warm bugs
on their own point scale with no spawns below chilly, no cues and no frost damage (`#103`, CS-202; reading CS-212);
Frostbitten Backport always registers the sharp icicle and the pack hides and swaps it (`#85`, CS-204). Snow survives
on farmland and the snow on a path or farmland is drawn with a filler layer down into the 1/16 gap
(`mod-integration #128`, CS-170; reading CS-213). Headless CSW-H56, CSW-H57 (replace H52, H53); live CSW-234, CSW-235,
CSW-97, FBB-21 rewritten, SRM-45 added (user check). Creative Elements, Frostbitten Backport and Creative Compat
installed (restart). Left: `mod-integration #162` (CS-159, rare ice in the pack's ice features) and `#163` (CS-161,
CS-162 deltas: stairs to 4 layers, slab walk-through, top slabs, salt 2 layers, drops) are code still owed.

Progress 2026-12-13 (orchestration_2026-12-13 lane A, eighth agent): CS-206 to CS-213 answered (11.18). Snowlogged
partial blocks deltas (`mod-integration #163`, CS-161, CS-162): stairs to 4 layers with a clipped client draw, slab and
stairs walk-through until 4, top slabs hold snow under them (by hand), salt 2 layers and heat 1 from every holder.
Rare ice (`#162`, CS-159) in the ice caves through a Worldgen pack and in freezing water at Rare Ice's density. Every
cave biome in the cave list (CS-208), the stray's icicle melee hit (`temperature #104`, CS-209), flesh and heat mobs on
the player level effects (`#76`, `#78`, CS-211), the warm bug hot band 95 and 98 with level effects (`#103`, CS-212), the
gap filler under one layer only (`mod-integration #128`, CS-213). Readings CS-214 to CS-217. Headless CSW-H56, CSW-H57
updated, CSW-H58 added; live CSW-231, -234, -235, -238, SRM-41, -43, -44, -45 updated, CSW-240 added. Creative
Elements and Creative Worldgen installed (restart).

Progress 2026-12-13 (orchestration_2026-12-13 lane A, ninth agent): CS-214 to CS-217 and the blizzard, frozen snow and
effect icon rulings (11.19). Cave columns open at y48 take the surface season's rain or snow and fungal caves read
comfortable (`temperature #117`, CS-214); blizzards only in winter where snow is seasonal; `terralith:rocky_mountains`
declares snow through a Creative Worldgen biome modifier (owner: data, not code); rare ice in worldgen only
(`mod-integration #162`, CS-216); the six level effect icons scaled from the final set (`temperature #26`);
gen_weather_table.py reads `depth` cave lines and the precipitation modifier, weather_by_biome.md regenerated. CS-217
stays open with the burning effect list. Headless CSW-H58 updated, CSW-H59 added; live CSW-238, CSW-240 updated,
CSW-241 to CSW-243 added (CSW-243 user check). Creative Elements and Creative Worldgen installed (restart; CSW-242
needs a new world).

Progress 2026-12-13 (orchestration_2026-12-13 lane A, tenth agent): CS-217 answered (11.20): no heat level slows (the
hot-side 15% slowness and the cave centipede's burning Slowness I removed), burning sprints at the normal hunger cost;
the 2.6 table, the hot and burning effect descriptions and `[temperature.effects] slowness` comment follow. Headless
CSW-H60 added, CSW-H57 and the centipede check updated; live CSW-25, -26, -27, -235 updated, CSW-244 added (user check). Effect icon variants not
made: no badge-free base or separate badge in the owner's art (CS-218 open). Creative Elements installed (restart).

Plan finished (2026-12-13): writeups, test lists, user checks, agent notes (precipitation rule and PrecipTable harness, Calendar and Elements boundary, ice cave lining, comfortable family, per-fluid sticky overlay, test-bot immunity) and the changelog bullet are done. Open: `creative-split #5` (Pinned until the Creative Atmosphere merge, `creative-split #20`), `temperature #109`, `mod-integration #169` (later), `temperature #99`, `#116` (pinned), `temperature #100` (Planned); CS-218 answered (11.20).

## 13. Open work (gathered 2026-12-15)

Row ids only; `python3 tools/todo.py show ID` gives the text. Rulings on them are in section 16.

### 13.1 Rows in this plan, not yet built

| Area | Rows |
|---|---|
| Merge and id rename (section 14) | `creative-split #20`, `#5` (Pinned until the merge) |
| Bugs | `temperature #124`, `#140`, `#141`, `#153`, `#156`; `biomes #23`; `mod-integration #163` |
| Levels, sources and effects | `temperature #41`, `#111`, `#120`, `#130`, `#134`, `#143`, `#146`, `#155`, `#158`, `#159`; `temperature #109` (later) |
| Water, wetness and waterskins | `temperature #127`, `#128`, `#129`, `#142` |
| Mobs, villagers and clothing | `temperature #99` (Planned), `#100`, `#110`, `#116` (Pinned), `#119`, `#121`, `#122`, `#132`, `#151`, `#152` |
| HUD, text, particles and overlays | `temperature #123`, `#125`, `#126`, `#131`, `#133`, `#135`, `#144`, `#145`, `#147`, `#149`, `#150`, `#160`, `#161`; `wthit #21`, `#22` |
| Indoor rooms and test tools | `temperature #136`, `#162` |
| Snow, ice and frost | `temperature #137`, `#138`, `#139`, `#148`, `#157`; `blockrunner #36`; `mod-integration #169` (later) |
| Weather and seasons | `temperature #154`; `seasons #3`; `misc-gameplay #12`, `#13` |
| Physics | `blockrunner #21`; `item-physics #28`, `#29`; `misc-gameplay #14` |

`temperature #110` and `#132` are also listed in [plan_scratch_fixes_1213.md](plan_scratch_fixes_1213.md).

Built 2026-12-17 and at Testing (section 18): `temperature #153`, `#136`, `#160`, `#150`, `#130`; they stay in the lists above for the
order they were planned in.

### 13.2 Built rows that move with the merge (at Testing)

- Temperature and snow: the Testing rows of this plan (the `find` command above).
- Calendar, seasons and time: `creativecalendar/reserve #1`, `seasons #1`, `#2`, `#4`, `gameplay/time #1`, `#5` to `#7`,
  `pack/server #24`.

### 13.3 Related work that stays in its own plan

| Rows | Plan | Why it stays |
|---|---|---|
| `gameplay/time #4`, `performance-and-server #23`, `#26` | [plan_1.3.1.md](plan_1.3.1.md) | release plan |
| `mob-and-block-tweaks #11`, `mod-integration #213`, `#214`, `tooltips #27` | [plan_scratchpad_1214.md](plan_scratchpad_1214.md) | villager inventory, desire paths and tooltip colors reach past temperature |
| crop season rows (`crops #65` to `#69`) | [plan_dated_fixes.md](plan_dated_fixes.md) | built, open tests only |
| item physics rows already built | [plan_item_physics_3.md](plan_item_physics_3.md) | that plan is being built |
| electricity | [plan_shocked_electrified_decisions.md](plan_shocked_electrified_decisions.md) | own effect plan |

### 13.4 Owner rulings moved from the 2026-12-14 scratchpad plan

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R3 | "thunder in desert" / "disable sand winds on rain" | Sand winds during thunder only, taller and wider (`misc-gameplay #12`) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R9 | "freezing immunity" | A new Cold Immunity effect and potion; dragon armor unchanged (`temperature #130`) | 2026-12-14 | AskUserQuestion 2026-12-14 |
| R12 | "temperate clothes" / "fix terrible naming" | Names used everywhere: Warm clothing, Very warm clothing, Cool clothing, Temperate clothing (`temperature #121`) | 2026-12-14 | AskUserQuestion 2026-12-14 |

`temperature #124` is filed and built as a bug ahead of the villager armor rework (R10 there).

## 14. The merge into Creative Atmosphere

| # | Ruling | Date | Source |
|---|---|---|---|
| CA-R1 | Merge Creative Calendar and Creative Elements at the next release; the design doc's "do not merge" recommendation is overruled | 2026-12-13 | `creative-split #20` |
| CA-R2 | Name Creative Atmosphere, mod id `creativeatmosphere`; scope: reactive world systems, realism and physics, immersion | 2026-12-13 | `creative-split #20` |
| CA-R3 | The `creative-split #5` id rename is done inside this merge, so ids change once | 2026-12-13 | `creative-split #5` |

Steps (from [design_creative_environment.md](design_creative_environment.md) 1.6, updated for CA-R2; nothing built). The
season-to-weather boundary redraw and the CS-197 precipitation rule it waited on are built (`temperature #117`).

1. Take the single code slot: no other agent editing Creative Calendar or Creative Elements.
2. Move both source trees to `com.SaintAlfonzo.creativeatmosphere`; keep the season clock level data name.
3. Merge the mixin configs and plugins; carry both old config files into `creativeatmosphere-common.toml` and
   `creativeatmosphere-client.toml` with `MovedKeys`.
4. Change the Creative Delight and Creative Brewing `mods.toml` and gradle dependencies; follow the package move in the
   Vinery and Vintage Delight imports.
5. Swap lists for every registry id (including the leftover `creativecompat:` ids), a one-time read of each old saved
   data key, network channel and WTHIT option id renames, script folder move, Creative Worldgen tag ids,
   `id_owner_lint`.
6. Retire the Creative Calendar jar in `build_deploy.py`, publish readiness and license rows; changelog bullet.
7. Full headless checks, then, when the owner asks for a run, a scratch server with an old save (season clock, wetness
   and crops carry over).

## 15. Changes since the move

- 2026-12-15: former Cold Sweat and snow plan renamed to this file; open rows and temperature, sandstorm and physics
  questions gathered into it and its decisions doc. Docs only, nothing built.
- 2026-12-15: CA-1 to CA-13 and the open design items answered (section 16). Rooms design:
  [design_temperature_rooms.md](design_temperature_rooms.md). Nothing built.

## 16. Decision rulings (owner, 2026-12-15)

Answers to CA-1 to CA-17 and to the open design items. "Mid warm" and "mid chilly" are the middle of those levels
(*agent reading:* 67.5 and 32.5).

| # | Row | Ruling |
|---|---|---|
| CA-1 | `temperature #119` | baby villagers spawn with clothing that is not drawn until they are adults (else investigate scaling clothing to baby size); baby hostiles get none |
| CA-2 | `temperature #120` | touching magma makes the surroundings burning; sneaking on it makes them hot |
| CA-3 | `temperature #123` | MCA screen always shows the level icon; degrees and influences with a Thermometer held or worn |
| CA-4 | `temperature #125` | creative with a Thermometer shows icons and gauge |
| CA-5 | `temperature #127` | any water gives 25% after the grace (ankle deep too); rain 25% then linear to 50% at 180 s; one block or waist 50% until eyes are under |
| CA-6 | `temperature #128` | one use turns one block: source to obsidian, flowing to cobblestone |
| CA-7 | `temperature #130` | effect named Frost Immunity; in the pack: mundane potion + mint; without mint: Fire Resistance potion + fermented spider eye. Keeps body temperature from dropping below mid chilly and raises it rapidly when below. Fire Resistance mirrors: not above mid warm, lowered rapidly when above |
| CA-14 | `temperature #130` | Heat Immunity is merged into Fire Resistance: the Heat Immunity effect is removed |
| CA-15 | `temperature #130` | Spicy food inflicts Spicy instead of giving Fire Resistance: current Spicy damage as internal acid damage that shields cannot block; body temperature rises to mid hot over the duration and no higher, never lowered; holds fire immunity as a sub-effect, Spicy damage still lands (replaces CS-118 and the spicy bullet of 2.13 where they differ). *Readings:* mid hot is 82.5; the fire immunity sub-effect blocks damage only, so Fire Resistance's mid warm cap does not apply during Spicy |
| CA-16 | `temperature #130` | Spicy damage (replaces "current Spicy damage" in CA-15): "steady small burn (halfheart/3s) with fire heart icons from burning, inflicting acid damage internally on player (doesnt need to bypass fire immunity this way)". *Reading:* 5 hearts over 30 s; heat hits are no longer doubled, fire immunity blocks them as usual |
| CA-17 | `temperature #130` | Frost Immunity and Fire Resistance move body temperature 1 level per 2 s when past their limit |
| CA-8 | `temperature #131` | screen droplets |
| CA-9 | `misc-gameplay #13` | arid sand-surface biomes, 4 layers max, slowly eroding |
| CA-10 | `creative-split #20` | bugs first, then the merge, then features |
| CA-11 | `creative-split #20` | creativecalendar: and creativeelements: tags are renamed to creativeatmosphere: too |
| CA-12 | `misc-gameplay #14` | 5 more safe blocks, half damage, all living things; every mob jumps higher in the End to match its gravity, crouching players jump at normal height |
| CA-13 | `item-physics #28` | default weight per item family, CSV override, sticky flag; every item gets a class |
| | `blockrunner #21` | Damage taken: soft 50%, dust 65%, spongy 75%, leaf piles 50% per 8 layers |
| | `seasons #3` | Build it; current jars count as up to date, breaks on a later Serene Seasons update are fixed then |
| | `temperature #100` | Recipe (r robe piece, t totem, e ender eye, a amethyst shard, g gold plate, p phantom membrane, o obsidian): helmet 'aea','grg'; chestplate 'ata','grg','gpg'; leggings 'gpg','grg','p p'; boots 'grg','o o' |
| | `temperature #99` | New item with a texture found in another jar (owner picks); goes in the Curios feet slot, and is wearable as armor if a worn model exists |
| | `temperature #116` | Close |
| | `temperature #136` | Design doc drafted after recording the 2026-12-15 answers |
| | `wthit #22` | WTHIT shows a mob temperature when it is not temperate |

*Reading:* standing players also jump higher in the End (`misc-gameplay #14`). The leggings' third row was typed
`p  p`; taken as `p p` in the 3-wide grid.

### 16.1 Rulings of 2026-12-16 (AskUserQuestion and chat, before the build)

| # | Row | Ruling |
|---|---|---|
| CA-18 | `temperature #136` | [Rooms design](design_temperature_rooms.md) approved; the agent fills its open points |
| CA-19 | `creative-split #20` | The merge carries over everything in section 14: every id, plus one-time readers for entity, item and world data |
| CA-20 | defaults | "use all glass blocks and panes, approve all others": the list below, with all glass instead of plain glass in `temperature #148` |
| CA-21 | `temperature #130` | "pin for later" (the whole row, Frost Immunity and its icon) |
| CA-22 | `temperature #141` | "lower 60 to 45, attempt to make up difference with clothing": the acclimation cap of villagers |
| CA-23 | `temperature #152` | "hosltile undead mobs only, lower by 8 times" (replaces divided by 3) |
| CA-24 | `biomes #30` | Low wide dunes: vanilla and Terralith sand deserts, red sand in badlands, 4 to 16 layers, new chunks only |
| CA-25 | `temperature #99` | "pin for later" (snow shoes art) |
| CA-26 | `temperature #150`, `#160` | "pin for later" (thermometer wall block and item art) |
| CA-27 | level icons | "'tempurature icons' are the 7 levels from final preview png" (chat 2026-12-16): [final_preview.png](cold_sweat/final_preview.png) |

*Agent readings:* CA-27 holds wherever a level icon is drawn (HUD, Minecraft Comes Alive screen, WTHIT); the thermometer
rows stay pinned. CA-22: a villager spawned where 45 is not enough gets warmer (or cooler) clothing for the rest.

Defaults approved with CA-20 (all numbers are config values):

| Row | Default |
|---|---|
| `temperature #109`, `mod-integration #169` | not in this build (pinned) |
| `blockrunner #21` | snow stays as built; the dust tier includes sand |
| `temperature #158` | magma only, not lava |
| `temperature #122` | fix only values that contradict [the clothing families](cold_sweat_clothing_families.md), list the rest |
| `temperature #148` | every glass block and pane frosts and gets dirty; wax remembered per position, lost when broken |
| `temperature #149`, `#161` | tinted in code: blue ice color when cold, lapis when freezing |
| `misc-gameplay #17` | all 16 Creative Engineering dust piles; right-click with the dust adds a layer, the ninth makes the block |
| `temperature #131` | 0.3 opacity, scale 24 to 32, double drops in thunder |
| `temperature #155` | jump 0.92 at cold as built, 0.9 more at freezing; one block stays climbable |
| `temperature #153`, `#147` | blizzard snow at twice the speed and particles; HUD state every 2 s |
| `misc-gameplay #12` | sand winds 1.5x height, 1.5 to 2x radius |

### 16.2 Rulings of 2026-12-16 (owner, from the decisions doc)

| # | Row | Ruling |
|---|---|---|
| CA-28 | `temperature #153` | Any snowy thunderstorm is a blizzard, identical in all biomes (drop the winter and seasonal-biome condition) (owner, 2026-12-16). To build: the code changes |
| CA-29 | `temperature #139` | Icicle landings stay as built (segments broken by fall height, every landing from half a block up hurts) (owner, 2026-12-16) |
| CA-30 | `temperature #136` | Heater air fill matches Cold Sweat's room (air fill) size limits and big rooms are allowed; the 200 and 1000 block caps are replaced (owner, 2026-12-16). To build: an agent first looks up Cold Sweat's air fill limits |
| CA-31 | `misc-gameplay #14` | One system sets gravity in the End: 50% of the Overworld by default (configurable); falling acceleration and maximum fall speed are 50%; damage thresholds double (minimum fall distance before damage doubled, each damage step takes 2x the blocks of the Overworld). Replaces the "5 safe blocks, half damage" rule and Create: Gravity's 0.925 shrinking, which must not stack with it; supersedes CA-12 on this point (owner, 2026-12-16). Built 2026-12-17, see [creative_atmosphere.md](creative_atmosphere.md) 1.1 |
| CA-32 | `temperature #130` | CA-Q1 a: merge; the old potions become Frost Immunity and the soul sprout recipe is removed. The effect icon is Cold Sweat's Ice Resistance icon ([ice_resistance.png](cold_sweat/ice_resistance.png), from `assets/cold_sweat/textures/mob_effect/`, icon A). `temperature #163` (render icon options) is not needed (owner, 2026-12-16). To build |
| CA-33 | `temperature #160`, `temperature #150` | CA-Q3: item and wall block both use Cold Sweat's `thermometer_level_2` texture ([thermometer_level_2.png](cold_sweat/thermometer_level_2.png), the fill layer, from `assets/cold_sweat/textures/item/thermometer/`) with the thermometer outline, flipped upside down; the item texture does not change with temperature (owner, 2026-12-16). Texture work uses the owner's tools only (palette_swap, scale_tex, combine_tex); no flip tool is known, so the flip needs an owner tool; both textures need `sources.csv` rows |
| CA-34 | `temperature #160`, `#150` | The flip of CA-33 is made in the model: the sprite is an exact copy and the item model and the thin wall block draw it upside down; no pixel edit, no tool change (owner, 2026-12-16, AskUserQuestion) |
| CA-35 | `misc-gameplay #18` | CA-Q7 / SQ-ATM-28: remove ALL Create: Gravity falling effects and implement only our own fall system (CA-31 no longer keeps the shrinking from stacking, it removes it) (owner, 2026-12-17). To build: code |
| CA-36 | `temperature #136`, `#166` | CA-Q8, CA-Q9: a heater fills 1000 blocks of air at full strength (the build uses 2000); room limit 12000, config value up to 65536 (owner, 2026-12-17). To build: lower the default |
| CA-37 | `temperature #130`, `#167` | CA-Q10: the Chilly (snowflake) and Warm (sun) icon bases are the icons of the Chilled and Warmed effects, replacing the Frost Immunity ice_resistance.png idea for Chilled. Reading: Frost Immunity keeps its own icon, [ice_resistance.png](cold_sweat/ice_resistance.png) (CA-32), unless the owner says otherwise. Texture work only with the owner's tools and a palette the owner picks, a `sources.csv` row per texture; no texture made (owner, 2026-12-17) |
| CA-38 | `temperature #150`, `#168` | CA-Q13 replaces the default (number in the look-at tooltip): the wall thermometer block becomes a gauge like a Create stressometer or PowerGrid meter, turned 90 degrees: temperate at horizontal (0 degrees), hot raises the needle, cold lowers it, same arc distance as the other meters. WTHIT shows the temperature; a Create-goggle-hover style HUD label is always shown when looking at it, with the temperature and the comfort level (owner, 2026-12-17). To build: Java and art |
| CA-39 | `temperature #130` | CA-Q11: Spicy keeps canceling all heat penalties of the warm, hot and burning levels (the default stays) (owner, 2026-12-17) |
| CA-40 | `temperature #160` | CA-Q12: the default stays: `bothIcons` is off by config and the stack also shows while F3 is open (owner, 2026-12-17) |
| CA-41 | `temperature #167` | Art route for CA-37: Chilled is an exact copy of the Chilly effect icon and Warmed an exact copy of the Warm effect icon, round frame included; no new palette (owner, 2026-12-18) |
| CA-42 | `temperature #168` | Art route for CA-38: Create 0.5.1 `gauge.png` (MIT) copied unchanged for housing, dial and needle ([create_gauge.png](cold_sweat/create_gauge.png)); the full row is built (owner, 2026-12-18) |

*Pinned rows, owner follow-ups of 2026-12-16:* `temperature #99` (CA-Q2) stays pinned; other mods are searched online for snowshoe or boot art (`temperature #164`). `temperature #130` is Planned (CA-32). `temperature #160` and `#150` are Planned (CA-33); `temperature #165` extracts the source textures.

## 17. Build notes (2026-12-16, code read, nothing run)

Causes and premises:

| Row | Finding |
|---|---|
| `temperature #124` | Minecraft Comes Alive's `EquipmentTask.equipBestArmor` overwrites each armor slot from the inventory or with an empty item; no pack mixin covers it |
| `temperature #141` | the check works; `MobRules.java` 441 to 463 shifts by up to 60 points, in water too |
| `temperature #156` | not proven; likely `FrostLayer`'s bare mesh growing 0.27 on skins without a sleeve layer |
| `mod-integration #163` | only SRM-40 fails (7 of 8 layers); suspects `SrmHeldSnow`, `SrmSnowfall`, `StormSnow` |
| `biomes #23` | one wet drift column at a frozen lake shore (CWG-13); needs a probe at generation |
| `temperature #133` | first-person sweat uses plain `FALLING_WATER` (`TempClientFx.java:57`) |
| `temperature #41` | Cold Sweat's Automatic Hearth, Boiler and Icebox are false (`config/coldsweat/world.toml`); left: redstone turns them off, tooltip |
| `temperature #100` | dyeing already comes from Immersive Armors; only the recipe is left |
| `temperature #111` | mobs already get the level effects at chilly; left: skeleton aim |
| `temperature #140` | level immunity is built; left: BlockRunner and powder snow slowdown, ice friction, the Frost effect |
| `temperature #125` | effects already skip creative; left: icons and gauge |
| `temperature #149` | world drops are untinted `FALLING_WATER`; only sweat is tinted (`BodyCues.java:98`) |
| `temperature #110` | `MobRules.acclimationCap` already returns 0 for water mobs; check against R18 first |
| `seasons #3` | no `lambda$` target needed: wrap the BiomeColors resolver field ([note](agent_notes/serene-seasons-tint-internals.md)) |
| `blockrunner #36` | the built quick climb (`POWDER_CLIMB` 0.2) is replaced by R13, which is not built |
| `misc-gameplay #12` | Pretty Rain blows sand in any rain over sand where the biome has no precipitation |

Readings taken while group 1 was written (2026-12-16, agent; say so if one is wrong):

| Row | Reading |
|---|---|
| `temperature #140` | frozen mobs are the `frozen` kind of `mob_temperature.csv`; Slowness from other sources still works on them |
| `temperature #141` | in cold water neither acclimation nor warm clothes protect a villager; villagers already in a save are cut to 45 too |
| `temperature #157` | the bug is the sideways lock when the pile grows around the player; only a fall of more than 2 blocks into snow still locks sideways |
| `temperature #153` | piles fall only where the rule of 11.19 gives blizzards (winter, seasonal climate), and stop on a column at storm height; built is only the faster, thicker snow (`blizzardSnow` 2.0 in the client config). CA-Q4 asks about frozen biomes |

Build groups, in order (groups 3 on follow the merge):

| # | Group | Rows |
|---|---|---|
| 1 | Bugs | `temperature #124`, `#140`, `#141`, `#153`, `#156`, `#157`, `#133`; `biomes #23`; `mod-integration #163` |
| 2 | Merge | `creative-split #20`, `#5` |
| 3 | Wetness, waterskin | `temperature #127`, `#142`, `#128`, `#129`, `#159` |
| 4 | Magma, floors, effects | `temperature #120` with `#134` and `#146`; `#158`, `#143`, `#155`, `#41` |
| 5 | Mobs, clothing | `temperature #111`, `#119`, `#151`, `#152`, `#121`, `#122`, `#100`, `#123`; `wthit #22` |
| 6 | HUD, particles | `temperature #125`, `#126` with `#135`; `#147`, `#131` with `#149` and `#161`; `#144`, `#145`; `wthit #21` |
| 7 | Snow, ice | `temperature #137`, `#138`, `#139`, `#148`; `blockrunner #36` |
| 8 | Physics | `blockrunner #21`; `misc-gameplay #14`; `item-physics #28`, `#29` |
| 9 | Weather, worldgen | `misc-gameplay #12`, `#13`, `#17`; `temperature #154`; `seasons #3`; `biomes #30` |
| 10 | Rooms, then the test world | `temperature #136`, then `#162` |

Merge risks:

- The registry swap covers Forge registry ids only. One-time readers are needed for the saved data
  `creativeelements_storm_snow` and `creativeelements_cauldrons`, the capability `creativecompat:pass_counts`, about 25
  `creativeelements:` data keys and `creativecompat:burnStart`, `burnLast`, `risen_corpse`. Without `mob_temp_init` every
  existing mob is dressed again. Keep `CreativeCompatPass`, `CreativeElementsLayers` and
  `creativeengineering_season_clock` as they are.
- `data/creativeelements/swaps/witch_hats.json` points at ids that move.
- Players update straight from 1.3.0: `MovedKeys` must also read `creativecompat-common.toml`.
- Creative Delight and Creative Brewing need Calendar, so they would pull in GeckoLib: make it optional.
- Old Calendar and Elements jars left in `mods/` apply every mixin twice: declare them incompatible and have
  `build_deploy.py` remove them.
- Class names read by reflection: Brewing `BnCPackHeat` -> `BlockHeat`, Salt -> `Melting`, Devtools `TestJudges` ->
  `SeasonTypes`.
- About 109 scratch batch files, KubeJS tags and generators name old ids; WTHIT option ids and network channels change.

### 17.1 Readings taken while groups 3 to 10 were written (2026-12-16, agent; say so if one is wrong)

| Group | Reading |
|---|---|
| 3 wetness, waterskin | in water the deeper of depth and wetness counts, never both; only water leaves wetness; one waterskin fill gives 4 uses, also from a single cauldron level |
| 4 magma, floors, effects | grass dies on hot and warm floors only; magma and floors do not heat mobs in the Nether; freezing jumps are 0.9 of normal; the Hearth kind runs in Cold Sweat's automatic mode and any redstone signal turns it off |
| 5 mobs | chilly skeletons aim half as badly as cold ones; frozen mobs do not burn in always cold biomes, while it snows, and in winter except in tropical, dry, arid and permanent summer biomes |
| 6 HUD | one tooltip with both parts, world above body; exact numbers of the influences only with a Thermometer; the breath follows the surroundings |
| 7 snow, ice, glass | only standing icicles and crystals hold snow layers; glass frosts only beside open sky, block light 8 keeps it off, and it thaws back to its own kind; wax shows only its particles; a smoking or blasting fan dirties a glass block about once in 8 s; heat treated and tinted glass are exempt |
| 8 physics | item weights by family, single items in [item_weights.csv](item_weights.csv); blocks with their own fall rule (hay, beds) are not softened again; the End rule goes by dimension |
| 9 weather, worldgen | storm sand only within 96 blocks of a player; about a fifth of a dune field is bare hollows; chunks within a few blocks of a structure get no dunes; dust layers are dug by hand and drop one dust a layer; balloon wind follows the overworld's weather |
| 10 rooms | the roof pull counts above the underground line only, so caves keep their depth value, and leaves are no roof; any passable cell counts as air; a Hearth, Boiler or Icebox in the room gives no effect there but still burns fuel only while somebody is inside; glass freezing, snow and water keep the outside value |

Merge regression found by the logs of the first merged boot: the code read the item physics and melting tags under
`creativecompat`, the scripts wrote them under `creativeatmosphere`; fixed the same day (both `creativeatmosphere`).

### 17.2 State after the build (2026-12-16)

All rows that were not pinned are built, installed and tested. Verdicts:
[scratch_run_2026-12-16.md](testing/scratch_run_2026-12-16.md); looks for the owner: [user_checks.md](testing/user_checks.md).

- Open questions: CA-Q4 to CA-Q7. CA-Q7 comes from the run: falls in the End cost almost nothing (`misc-gameplay #14`), because Create:
  Gravity already shrinks them.
- Not chased: `biomes #23`.
- Without a live row: `temperature #111`, `#143`, `#147`, `#154`, `#155`, `seasons #3`.
- Next: the owner's looks and answers, then ATM-01 to ATM-03 in game.

## 18. Plan 2 build (2026-12-17, tested r1218a)

Brief: [atmosphere_2026-12-17.md](briefs/atmosphere_2026-12-17.md). Built in five commits in the order of the brief; every row
is built; r1218a (`tools/scratch_query/batches/r1218a`, [run doc](testing/scratch_run_2026-12-17.md) 8 and 9) passed its server rows on 2026-12-17 (CSW-80 found Blazing Chili giving its own Fire Resistance, fixed in 782f5aa91) and its client rows wait for the owner's looks. All five rows are Complete. Row status and log: `python3 tools/todo.py show ID`.

| Row | Rulings | Built | Writeup | Tests (r1218a) |
|---|---|---|---|---|
| `temperature #153` | CA-28 | every thunderstorm that snows is a blizzard, in any biome and season [only seasonal snow, never in always-frozen biomes] | [weather.md](weather.md) 3.4, [cold_sweat.md](cold_sweat.md) CSW-241, [snow_real_magic.md](snow_real_magic.md) SRM-26 | SQ-ATM-65, SQ-ATM-66 PASS; CQ-CSW-250 (owner look) |
| `temperature #136` | CA-30, CA-Q8, CA-Q9 | rooms up to 12000 blocks [2000]; campfire and furnace full up to 2000 [200]; Hearth 12000, Boiler and Icebox 2000 | [creative_atmosphere.md](creative_atmosphere.md) 3, [design_temperature_rooms.md](design_temperature_rooms.md) D8 | SQ-ATM-51, -60, -61 PASS (50 and 52 rerun PASS) |
| `temperature #160` | CA-33, CA-34, CA-Q12 | Thermometer item upside down; option `bothIcons` (off, also on with F3 open) | creative_atmosphere.md 3.1, ATM-05 | CQ-ATM-08, CQ-ATM-10 owner looks |
| `temperature #150` | CA-33, CA-34, CA-Q13 | wall block `creativeatmosphere:thermometer`, look-at number | creative_atmosphere.md 3.1, ATM-04 | SQ-ATM-64 PASS; CQ-ATM-09 owner look |
| `temperature #130` | CA-7, CA-14 to CA-17, CA-32, CA-Q10, CA-Q11 | Frost Immunity for Ice Resistance, body limits of it and Fire Resistance, Spicy a steady burn, Heat Immunity removed, burning hearts | creative_atmosphere.md 3.2, cold_sweat.md CSW-13, -80, -85, -245, -246, [potions.md](potions.md) 2.2, [effects.md](effects.md) | CSW-80, SQ-ATM-63 PASS; CSW-13, SQ-ATM-62 see the run doc; CQ-CSW-13, CQ-CSW-80 owner looks |

Corrections to the readings above: the 17.1 reading for `#153` (piles only in winter and seasonal climates) no longer holds, and
the `#41` finding (Automatic Hearth, Boiler and Icebox are false) is true since commit 66ac03462 (brief 3.3). The "no fault
visible" of CQ-CSW-250 (2026-12-16) came from snowy plains, where the old rule allowed no blizzard, so it proved nothing about the
blizzard half.

State: finished 2026-12-17; which jars still wait for an install is `python3 tools/jarstamp.py pending`; headless checks pass per the row logs; the owner's looks
([user_checks.md](testing/user_checks.md), "Looks of plan 2") are open. The decisions CA-Q8 to CA-Q13 were taken as the agent defaults of
2026-12-17 and stay open in the [decisions doc](plan_creative_atmosphere_decisions.md) for the owner.
