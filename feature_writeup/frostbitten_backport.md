<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Frostbitten Backport

**Type:** writeup of the in-tree mod Frostbitten Backport (`development/frostbittenBackport`, mod id
`frostbittenbackport`), the home of every Minecraft 26.4 backport (owner, 2026-12-05; plan
[plan_cold_sweat.md](plan_cold_sweat.md) section 2.8). Row status lives in `todo.csv`: `creative-split #2` (the mod),
`temperature #20` (Frostbitten), `#29` (ice ball, Freezing), `#30` (powder snow conversions), `#31` (ice and snow
blocks, ice crystal, icicles), `#32` (ice caves, brittle ice, crevasses). Open questions:
[plan_cold_sweat_decisions.md](plan_cold_sweat_decisions.md) CS-82 to CS-95. Test prefix `FBB-`.

Built 2026-12-06 from the 26.4-rc-1 client (EX-6); since 2026-12-12 the assets are pinned to the 26.4 release (every
file the mod uses is identical in both). Behavior is written on Forge 1.19.2 from what 26.4 does. The jar ships no
Mojang assets ([plan_frostbitten_standalone.md](plan_frostbitten_standalone.md)): the client builds them on first launch
(section 1.2). Part B (decorative ice and snow blocks, both icicles, the ice caves biome, `temperature #31`, `#32`) was
built 2026-12-06.

## 1. What it adds

- **Frostbitten** (`frostbittenbackport:frostbitten`, 26.4's Frostbite renamed): a zombie with 24 health and 0.21
  speed. 25% spawn holding an ice ball (`[frostbitten] iceBallChance`) and throw ice balls from up to 16 blocks (every
  3 s on easy, 1 to 2 s on normal, 0.75 to 1.5 s on hard; it keeps its own ball). Without one, 53.33% hold an icicle
  (`icicleChance` 0.5333, Forge default 0.15; item `icicleItem`, pack value Immersive Weathering's icicle, an unknown
  id falls back to the sharp icicle; pack addition; the sharp icicle is always registered and the mod has no other icicle logic, CS-204: the pack hides it and swaps it into Immersive Weathering's icicle), so 40% of all Frostbitten hold one (CS-149). Melee hits come every 1.5 s and give 3 s of Freezing. It walks on powder snow and
  through it without slowing, never freezes, is immune to Freezing, burns in daylight, and drowned it turns into a plain
  zombie. Drops 0 to 2 rotten flesh and 0 to 3 ice balls (+1 each per Looting level). Spawn egg; baby Frostbitten are
  drawn by the jar (`creative-split #12`): 26.4's baby zombie mesh and baby texture, no frost layer, 26.4 baby armor
  for vanilla armor (other mods' armor keeps 1.19.2's half-size baby armor), held items full size at the baby offset,
  head items full size.
- **Spawns** (CS-84): vanilla cold biomes at 26.4's weights from the jar's biome modifiers (10: snowy plains, snowy
  slopes, jagged peaks; 25: ice spikes, frozen river, frozen peaks, frozen and deep frozen ocean), groups of 4; the pack
  adds every other snowy biome at 10 and Terralith's ice caves at 50 (`mob_spawns.json` rules `frostbitten_snowy`,
  `frostbitten_ice_caves`). Creative Atmosphere's cold zombies also turn Frostbitten (`temperature #21`).
- **Parched** (`frostbittenbackport:parched`, `creative-split #7`, CS-120): 26.4's desert skeleton with its texture,
  mesh (an outer wrap on one 64x64 texture), sounds and spawn egg: 16 health, bow shots every 50 ticks on hard and 70
  otherwise (skeletons 20 and 40), arrows give Weakness for 30 s; loot as 26.4 (0 to 2 arrows, 0 to 2 bones, a
  Weakness tipped arrow when a player kills it). Spawns in the desert at weight 50, groups of 4 (biome modifier
  `parched_desert`). No powder snow conversion and no Camel Husk jockey. Creative Atmosphere turns hot skeletons into it
  (`temperature #82`).
- **Ice ball** (stacks to 16): thrown like a snowball (by hand, dispenser, Frostbitten); deals its speed x 1.3 rounded
  up (2 from a player, 3 from a Frostbitten). No recipe in the jar (26.4 has none); the pack's are in section 1.1.
- **Sharp icicle**: the pack's icicle is Immersive Weathering's (+2.5 attack damage, 8 uses; owner ruling O3, 2026-12-13); the jar's own
  (+1.5 damage, 4 uses, CS-82) is not what a player holds (CS-204: always registered, hidden in JEI).
- **Freezing** (`frostbittenbackport:freezing`, color 0x9EEEEE): freezes the holder as powder snow does (+1 frozen tick
  a tick) and stops thawing; fully frozen, freeze damage is 1.5 every 2 s instead of 1; snowflake particles; a sound when
  it starts. Potions (the jar's own potion mixes, `creative-split #11`): awkward + ice ball -> Freezing (45 s),
  + redstone -> long (90 s); water + ice ball -> mundane. Splash, lingering and tipped arrows follow vanilla; Create's
  and IE's mixers read the same mixes.
- **Powder snow conversions** (CS-86): after 7 s in powder snow and 15 s more, a zombie turns Frostbitten, a husk or a
  drowned a zombie; skeletons keep turning into strays. Any freeze-immune armor piece (leather, warm clothing) stops it
  and leaving the snow cancels it. Switches `[conversions] powderSnow`, `skeletonLeather`.

- **Ice and snow blocks** (`temperature #31`): snow bricks with slab, stairs and wall (snow sounds, shovel); packed
  ice bricks with slab, stairs and wall and chiseled packed ice (26.4's new packed ice sounds, pickaxe, normal
  friction). Recipes as 26.4: 4 snow blocks -> 4 snow bricks, 4 packed ice -> 4 packed ice bricks, 2 packed ice brick
  slabs -> chiseled packed ice, the usual slab, stairs and wall shapes; the stonecutter makes the packed ice set from
  packed ice or packed ice bricks.
- **Ice crystal**: a crystal cluster (7 high) on any sturdy face, waterloggable, light 4; on packed ice it chimes now
  and then. Drops itself.
- **Icicle** (26.4's, "thin"): hangs from or stands on a sturdy face or another icicle, segments shaped like pointed
  dripstone; under packed ice a hanging column grows down to 4 long (about 5 days a segment). It melts above block
  light 4, in the Nether, or over magma (a hanging one falls, a standing one breaks); a falling one hurts what it
  lands on, landing on a standing tip hurts like a stalagmite, a trident breaks one, snow dust drips from free tips.
  The attached base (a frosty collar where the column meets its support) shows only on columns of 4 and longer, on
  2/3 of them (`[icicles] baseMinLength`, `baseShare`; 26.4 is every column, CS-91).
- **Brittle ice** (`temperature #32`, FB-2): mobs and players standing on it crack it (4 stages, one per 24 ticks,
  cracking spreads to brittle ice beside a break) until it breaks into nothing; strays and Frostbitten never crack
  it (`#frostbittenbackport:does_not_break_brittle_ice`), mobs only with mobGriefing. Silk Touch drops it.
- **Ice caves** (`temperature #32`): 26.4's biome as data (`frostbittenbackport:ice_caves`: spawns with the
  Frostbitten at 50, colors, ice crystals on packed ice, snow patches, icicle clusters, crevasses), placed only with
  `[iceCaves] generate` (below; CS-93). Feature types `frostbittenbackport:crevasse` (26.4's crevasse: a wandering pit carved in the cave floor,
  water at the bottom, a brittle ice lid) and `frostbittenbackport:icicle_cluster` (ceiling icicles).
- **Ice cave content and placement** (`creative-split #8`, CS-93, CS-154, CS-155): the rest of 26.4's ice caves.
  Large icicles (`frostbittenbackport:large_speleothem`: packed ice cones from ceiling and floor, 48 to 64 tries per
  chunk), 26.4's 21 ice cave ore placements (each first clears a stone or deepslate blob out of the ice, then places
  the ore in it; feature type `frostbittenbackport:sequence`, rule tests `any_of`, `all_of`, `height_match`), and the
  calcite and packed ice bands of every stone block in the biome (`frostbittenbackport:ice_cave_bands`, 3D noise
  `ice_cave_gradient`, CS-154). With `[iceCaves] generate` on (jar default, 26.4) the overworld's multi-noise source
  places the biome at 26.4's climate point (cold, dry, ocean continentalness, underground, high weirdness) without
  TerraBlender; saves keep the plain source (CS-155). Off in the pack.

### 1.1 In the pack

- **One icicle item** (FB-5, CS-90): Immersive Weathering's icicle item places its own (thick) icicle or the 26.4
  (thin) one, half and half for a new column; a segment added to a column keeps its type (Creative Compat
  `IwIciclePlaceMixin`, `[icicles] sharedItemThinChance`). The 26.4 icicle item is merged into it. Both icicles
  are in the 26.4 palette (FB-6; the thick textures and the item icon, FB-8, are the owner's palette-swapped
  Immersive Weathering textures in `kubejs/assets/immersive_weathering/`). WTHIT names a column of 1 or 2 "Icicle",
  longer ones "Thin Icicle" or "Thick Icicle" (Creative Compat `WthitIcicles`, `[icicles] wthitNames`). Thick
  icicles get the attached base too, Frostbitten Backport's collar around the thick cross, on 1/3 of columns of 4
  and longer (CS-88; Creative Compat `ThickIcicleBase`, mixins `IwIcicleBaseStateMixin` and `IwIcicleBaseMixin`,
  pack blockstate `kubejs/assets/immersive_weathering/blockstates/icicle.json`, `[icicles] thickBaseMinLength`,
  `thickBaseShare`).
- **Worldgen icicles**: in Immersive Weathering's icy biomes half the icicle clusters are 26.4 ones (Creative Worldgen
  `packs/frostbittenbackport+immersive_weathering/`; the pack's `kubejs/data/immersive_weathering/` halves Immersive
  Weathering's own, CS-95).
- **Terralith's ice caves** (Creative Worldgen `packs/frostbittenbackport+immersive_weathering+terralith/`): the cave
  rock is relined first (CS-172, `temperature #105`; Creative Worldgen `worldgen/icecave/IceCaveLiningFeature`, biome
  tag `#creativeworldgen:ice_cave/lined`, rock tag `#creativeworldgen:ice_cave/liner`): packed ice 3 to 4 blocks deep
  from the air, a permafrost shell out to 5 or 6 blocks (CS-190), about one wall in five showing the permafrost, floors
  under 1 to 3 blocks of ice or snow block, cryosol patches on raised permafrost floors; ores stay. Then 26.4's ice crystals on any natural
  block (`#creativeworldgen:ice_crystal/base`, CS-172) and crevasses with Immersive Weathering's thin ice for a lid
  (FB-2, FB-3): one flat water level 0 to 3 blocks under the lids (`air_gap`, CS-92), and at the edges of large
  crevasses 1 or 2 more lid layers already cracked twice (FB-4). Thin ice holds its water over air (Creative Compat
  `IwThinIceNoSpillMixin`: water never spreads out of a thin ice block). 26.4's brittle ice stays removed in the pack. Strays at 26.4's weight 10 (`mob_spawns.json` rule `stray_ice_caves`); the Frostbitten rule is part
  A's. No snow patches (EX-14).
- **Rare ice in the ice caves** (CS-159, CS-216, `mod-integration #162`; Creative Worldgen pack
  `packs/frostbittenbackport+immersive_weathering+rare_ice+terralith/`, loaded only with Rare Ice): Rare Ice's own vein
  (`rare-ice:rare_ice`, 3 a chunk, y bottom+32 to top-32, biome tag `#creativeworldgen:ice_cave/lined`) runs again
  after the lining and the crevasses so their ice is reached at Rare Ice's density. Rare ice is worldgen only: water
  the pack freezes becomes plain ice (CS-216).
- **Ice crystals in extreme ice biomes** (CS-172; Creative Worldgen `packs/frostbittenbackport+immersive_weathering/`,
  placed feature `ice_crystals/surface`, biome tag `#creativeworldgen:ice_crystal/extreme`: frozen peaks, jagged peaks
  and snowy slopes (CS-191), ice spikes,
  frozen oceans' icebergs, Terralith's frozen cliffs and glacial chasm): 2 to 4 groups of up to 3 a chunk on the
  surface.
- **Ice ball recipes** (`creative-split #10`): 2 snowballs + 2 ice in an X (CS-110); hammered on the cutting board (or
  with the hammer in the grid) it gives 2 ice cubes (CS-83) (`kubejs/server_scripts/other/frostbitten_backport.js`).
- **Pack config**: icicle chance 0.5333 with Immersive Weathering's icicle, icicle base on columns of 4 and longer on 2/3
  of them (jar defaults: 26.4's, every column), ice caves off.
- **Frost**: the pack renames this mod's Freezing effect and potions to Frost (`kubejs/client_scripts/namechanges.js`).
- **Recipes** (CS-94): Immersive Weathering's snow bricks and Architects Palette's polished packed ice lose their square
  recipe (26.4's bricks have it); both sets, the pillar and Architects Palette's chiseled packed ice come from the 26.4
  bricks in the stonecutter (`kubejs/server_scripts/other/frostbitten_backport.js`).

### 1.2 26.4 assets on first launch (`creative-split #9`)

The jar ships no Mojang textures, sounds or models. On the client's first launch (when the resource packs are first
gathered) it builds `<game dir>/frostbittenbackport_assets/pack/`, served as a hidden, always-on resource pack just
above vanilla. Sources, in order: `[assets] localJar` of `config/frostbittenbackport-client.toml`, the launcher's 26.4
client jars and `assets/objects` (ATLauncher, Prism, vanilla launcher layouts; up to four folders above the game dir and
the vanilla launcher folder), then Mojang: the 26.4 client jar (about 42 MB, read and deleted) and each sound object.
Every file is checked against the SHA-1 in `frostbittenbackport/asset_manifest.csv` (275 files: 32 textures and 8 baby
armor textures copied, 169 sounds, 56 models, block states and the particle file rewritten to the mod's namespace, 10
block item models made from 26.4's item definitions). The pack is swapped in only when complete; a manifest change
rebuilds it. Failure: the game loads without the 26.4 art and sounds, the log has a `FrostbittenAssets` warning, one
yellow chat line names the cache folder, and the next launch tries again (an older complete cache is still served).
Without a cache the freezing particle uses vanilla sprites (the jar's `frostbittenbackport/fallback/` pack): Minecraft
stops at the loading screen when a particle has no definition file, the one kind of missing asset it does not survive.
`[assets] offline = true` uses nothing but `localJar`. The server never downloads; worldgen, loot and tag data stay in
the jar. Measured 2026-12-12: download build 8 s, cache 4.1 MB; jar 254 KB.

### 1.3 Compatibility

- **Debugify** (`temperature #37`): its MC-214147 fix asks `Skeleton.canFreeze()`, which vanilla returns false, so with
  it on no skeleton turns stray in powder snow (zombies, husks and drowned are unaffected). Turning the fix off in
  `config/debugify.json` restores the conversion; the pack does that. The public text is
  [frostbitten_backport_listing.md](frostbitten_backport_listing.md) (`creative-split #19`).

## 2. Code

`FrostbittenRules` (pure numbers and decisions, headless), `FBRegistry`, `FBConfig`
(`frostbittenbackport-common.toml`), `entity/` (`Frostbitten`, `FrostbittenGoals`, `IceBall`), `item/`, `effect/`
(`FreezingEffect`, `FreezingEvents`), `conversion/PowderSnowConversion`, `mixin/SkeletonFreezeMixin` (Mojang names,
refmap), `client/`, `block/` (`FBBlocks`, `IcicleBlock`, `IceCrystalBlock`, `BrittleIceBlock`, `FBTags`), `worldgen/`
(`FBFeatures`, `CrevasseFeature` and config, `IcicleClusterFeature` and config, `LargeIcicleFeature`, `SequenceFeature`,
`IceCaveBandsFeature` and their configs, `IceCaveBiomes`, `rule/FBRuleTests`; mixins `OreFeatureMixin`,
`MultiNoiseBiomeSourceMixin`), `client/assets/` (`AssetManifest`, `AssetBuilder`, `AssetCache`: plain Java; `FBAssets`:
pack and warning), `client/baby/` (baby model, armor model, layers), `FBClientConfig`, mixin `PotionBrewingInvoker`.
Recipes: `data/frostbittenbackport/recipes/` (26.4's 18, converted once from the 26.4 jar). Worldgen data in
`data/frostbittenbackport/worldgen/`. Agent note:
[frostbitten-backport](agent_notes/frostbitten-backport.md).

## 3. Tests

Offline: `bash tools/test_frostbitten.sh` (FrostbittenRulesTest):

- [x] **FBB-H01 Numbers:** ice ball damage, throw intervals and spread by difficulty, throw or melee choice, the
  conversion timer (140 then 300 ticks, cancel and restart), the Freezing frozen-tick hold, potion lengths; the Parched health, shot intervals and Weakness length (2026-12-11).

Offline: `bash tools/test_frostbitten_assets.sh [CLIENT_JAR [OBJECTS_DIR]]` (AssetCacheTest):

- [x] **FBB-H04 Asset cache:** built with downloads off from a local 26.4 client jar and sound objects: all manifest
  files, every one equal to the file the jar shipped before (267; 8 baby armor textures new), a second run reuses the
  cache, an offline run with no sources fails without a pack (2026-12-12, rc-1 and release jars).

In game (`temperature #20`, `#29`, `#30`):

- [ ] **FBB-01 Frostbitten:** `/summon frostbittenbackport:frostbitten` in survival -> zombie shape with the 26.4 frost
  texture and frost outer layer, Frostbitten sounds, name "Frostbitten" in WTHIT and JEI; it walks on top of powder
  snow; in daylight it burns.
- [ ] **FBB-02 Throwing:** give it an ice ball (`/item replace entity @e[type=frostbittenbackport:frostbitten,limit=1]
  weapon.mainhand with frostbittenbackport:ice_ball`) -> from 5 to 16 blocks it throws ice balls (bow sound, ice bits on
  hit, about 3 damage); up close it hits instead, and each hit gives 3 s of Freezing.
- [ ] **FBB-03 Freezing effect:** `/effect give @s frostbittenbackport:freezing 30` -> the frost overlay builds over 7 s
  and stays while it lasts, snowflakes fall off you, freeze damage every 2 s once fully frozen (1.5); a "starting to
  freeze" subtitle when it begins. The potions brew (awkward + ice ball, + redstone, + gunpowder, + dragon's breath) and
  tipped arrows of Freezing exist in JEI.
- [ ] **FBB-04 Ice ball:** craft 2 snowballs + 2 ice in an X -> 1 ice ball (2 snow layers do not; CS-110); throw one at a cow -> it takes 2 damage; a
  dispenser shoots them; hammer one on a cutting board -> 2 ice cubes.
- [ ] **FBB-05 Conversions:** a zombie, a husk, a drowned and a skeleton each in a powder snow pit -> after about 22 s
  they shake and turn (Frostbitten, zombie, zombie, stray) with a conversion sound; the same mobs wearing leather boots
  never turn; one pulled out mid-shake stops shaking and starts over.
- [ ] **FBB-06 Spawns and drops:** a snowy plains or ice spikes at night -> Frostbitten among the zombies, some with ice
  balls, a few with sharp icicles; killed, they drop rotten flesh and ice balls; a sharp icicle picked up hits for +2.5
  attack damage and breaks after 8 hits. A baby Frostbitten (spawn egg on an adult) has the 26.4 baby texture.

In game, part B (`temperature #31`, `#32`; UI checks also in [user_checks.md](testing/user_checks.md)):

- [ ] **FBB-07 Ice and snow blocks:** JEI and the creative tabs list Snow Bricks, Snow Brick Slab, Stairs, Wall,
  Packed Ice Bricks, Slab, Stairs, Wall, Chiseled Packed Ice (26.4 textures); craft each from its recipe; the
  stonecutter turns packed ice into each packed ice brick block; snow bricks break fast with a shovel, packed ice
  bricks with a pickaxe (both drop themselves) and sound like 26.4's packed ice.
- [ ] **FBB-08 Pack recipes:** 4 snow blocks in a square make only 26.4 Snow Bricks; 4 packed ice only Packed Ice
  Bricks; in the stonecutter, 26.4 snow bricks make Immersive Weathering's snow bricks, slab (2), stairs, wall and
  vertical slab (2); packed ice bricks make Architects Palette's polished packed ice set, pillar and chiseled packed
  ice.
- [ ] **FBB-09 Ice crystal:** place one on a floor, wall and ceiling -> it faces out, gives light 4, takes water; on
  packed ice it chimes now and then; mined, it drops itself.
- [ ] **FBB-10 One icicle item:** with Immersive Weathering's icicle item (26.4 colors), hang 20 new icicles under a
  stone ceiling -> about half are thin (26.4) and half thick; adding under a column keeps its type; WTHIT reads
  "Icicle" at length 1 and 2, "Thin Icicle" or "Thick Icicle" from 3; no 26.4 icicle item in JEI; breaking a thin
  one drops Immersive Weathering's item.
- [ ] **FBB-11 Thin icicle:** under packed ice with `/gamerule randomTickSpeed 300`, thin icicles grow down to 4 and
  stop; about 2 of 3 length-4 columns show the frosty collar at the top, shorter ones never; break the tip of a
  collared column -> the collar goes; a torch beside a column -> it melts (hanging ones fall and hurt a mob under
  them); a thrown trident breaks one; falling onto a standing tip hurts more than the fall.
- [ ] **FBB-12 Brittle ice:** `/setblock ~ ~-1 ~ frostbittenbackport:brittle_ice` in a 3x3 -> standing on it cracks it
  stage by stage (crack sound, "Brittle Ice cracks" subtitle) until it breaks into nothing and cracks its neighbors;
  a summoned stray or Frostbitten walks on it without cracking; with Silk Touch it drops itself.
- [ ] **FBB-13 Terralith ice caves:** a new world, `/locate biome terralith:cave/ice_caves` -> ice crystals on the
  floors, crevasses lidded with thin ice over 0 to 3 blocks of air and then flat water (no flowing water under the
  lids), some edges 2 or 3 layers deep that take several cracks to break through; strays among the spawns; no snow
  layers from 26.4; `logs/latest.log` has no worldgen errors. Thin ice set over air (`/setblock` a thin ice block on a
  2-high pillar) -> no water falls out; breaking it follows FBB-41. (`temperature #32`, `biomes #26`, CS-92)
- [ ] **FBB-41 Broken thin ice:** (`biomes #26`, CS-153, CS-205) mine a thin ice block set over air on a pillar ->
  air, no water; on a pond, mine a thin ice block with 2 open water source blocks beside it (dig the ice off two
  sides) -> it turns to water (rule as built: `ThinIceRule`, at least 2 of the 4 side neighbors are water sources that are
  not thin ice, open or waterlogged; otherwise air; FBB-41 rerun after the 2026-12-14 15:10 build is pending); mine one in the middle of an iced-over pond (only thin ice on its sides) -> air, the
  water below stays still; jump onto thin ice over air until it cracks through -> air; a torch beside thin ice with
  only thin ice around it -> it melts to air.
- [ ] **FBB-39 Ice cave layout:** a new world, `/locate biome terralith:cave/ice_caves`, walk a cave and dig into a
  wall -> walls mostly packed ice 3 to 4 blocks thick over a permafrost shell 2 blocks thick (out to 5 or 6 blocks
  from the air), then stone; about one wall in five shows the permafrost; floors commonly under 1 to 3 blocks of ice or snow block; raised permafrost bumps carry
  cryosol patches; ores stay in place; with Rare Ice, rare ice sits in the ice and packed ice at Rare Ice's density; outside the biome the caves are stone. `logs/latest.log` has no worldgen
  errors. (CS-172, CS-190, CS-159, `temperature #105`, `mod-integration #162`; headless CWG-H01)
- [ ] **FBB-40 Ice crystals everywhere icy:** in the Terralith ice caves crystals stand on packed ice, ice, snow,
  permafrost and stone floors alike (`temperature #43`); a new world at `/locate biome minecraft:frozen_peaks`,
  `minecraft:jagged_peaks`, `minecraft:snowy_slopes`, `minecraft:ice_spikes`, a frozen ocean's icebergs and
  `terralith:frozen_cliffs` -> small groups of ice crystals on the surface (about 2 to 4 groups a chunk), none on
  leaves, logs or water; snowy plains has none. (CS-172, CS-191, `temperature #105`)
- [ ] **FBB-14 Icy biome icicles:** a new world in Immersive Weathering's icy biomes (snowy slopes, frozen peaks) ->
  icicle clusters under overhangs of both types; `/locate biome frostbittenbackport:ice_caves` finds none (not
  generated).
- [ ] **FBB-15 Parched:** `/summon frostbittenbackport:parched` -> a skeleton in the 26.4 Parched look (wrapped
  limbs and head), 16 health (WTHIT); on hard it shoots about every 2.5 s (a skeleton about every 1 s); a hit gives
  Weakness for 30 s; kill it -> arrows and bones, sometimes a Tipped Arrow of Weakness; sounds and subtitles
  ("Parched crackles"); the spawn egg in JEI. `/locate biome minecraft:desert`, at night -> Parched among the
  spawns.
- [ ] **FBB-17 Ice cave data loads:** (`creative-split #8`) any pack server start -> `logs/latest.log` has no error
  naming `frostbittenbackport:` worldgen (the large icicle, ice cave ores, bands and noise load with ice caves off). Ice
  cave generation itself is not tested (CS-93).
- [ ] **FBB-16 Thick icicle base:** hang 12 thick (Immersive Weathering) icicle columns of 4 under a stone ceiling
  (`/setblock` or the icicle item with `sharedItemThinChance` 0) -> about 1 in 3 show Frostbitten Backport's frosty
  collar at the top segment, columns of 3 or less never; F3 on the top segment reads `attached=true` on those;
  break the tip of a collared column -> the collar goes (now length 3); `/gamerule randomTickSpeed 300` under a
  dripping block in the cold -> Immersive Weathering's icicles still grow and a column hit from below by a
  projectile or with no support still falls and shatters; pointed dripstone has no `attached` in F3.
  (`temperature #87`, CS-88, CS-152)

Offline (part B), `bash tools/test_frostbitten.sh`:

- [x] **FBB-H02 Ice rules:** the base share (about 2/3 at length 4, none shorter, the 26.4
settings, stable as a column grows), WTHIT stage names, segment kinds by length, cluster lengths and chances, crevasse
thick spots.
- [x] **FBB-H03 Ice cave rules:** (`creative-split #8`) the large icicle profile (radius 8: 24 at the axis, 6 half
  way out, nothing at the rim, doubled by scale 2, flat inside the bluntness) and the five ice cave bands by noise
  value (outside -0.6 to 0.7 stone stays, the first band wins at an edge).

### Standalone (Forge + Frostbitten Backport only)

`creative-split #15`, [plan_frostbitten_standalone.md](plan_frostbitten_standalone.md) R10, R11. Jar set
`tools/scratch_query/modsets/fbb_standalone.toml` (server: Forge, the jar and the dev-only perfBot for bots; no KubeJS),
rows `tools/scratch_query/batches/r1212fbb/server.qb` and `client.qb` (client: Forge, the jar and the capture driver
only; launch order in the file header). Jar defaults apply (empty config: `[iceCaves] generate = true`, icicleChance
0.15, the sharp icicle held).

- [ ] **FBB-18 Standalone boot:** a server with only Forge and the jar starts clean (no missing dependency, mixin,
  recipe, tag or datapack error, no error naming `frostbittenbackport`); the jar holds its recipes as JSON and no
  KubeJS scripts; the written `frostbittenbackport-common.toml` has `[iceCaves] generate = true`.
- [ ] **FBB-19 Frostbitten:** `/summon` -> 24 health, stands on powder snow where a zombie sinks, burns at noon; the
  spawn egg places one, and used on an adult makes a baby.
- [ ] **FBB-20 Throwing and melee:** a Frostbitten holding an ice ball hits a golem 10 blocks off for 3 a hit and keeps
  its ball; one without a ball hits in melee and gives Freezing (frozen ticks).
- [ ] **FBB-21 Drops and sharp icicle:** killed by a player it drops rotten flesh and ice balls; the sharp icicle is always
  registered (no icicle logic in the mod, CS-204): on the standalone jar `/give` a sharp icicle works, it hits for +1.5
  (a golem 100 -> 97.5) and breaks after 4 hits; in the pack the same `/give` turns into Immersive Weathering's icicle
  within a second (the pack's swap, CSW-97).
- [ ] **FBB-22 Parched:** 16 health; its arrows give Weakness (30 s); killed by a player it drops arrows, bones and
  sometimes a Tipped Arrow of Weakness.
- [ ] **FBB-23 Ice ball:** a thrown one does 2 to a cow; a dispenser shoots them; no recipe makes one (26.4 has none).
- [ ] **FBB-24 Freezing and brews:** Freezing holds 140+ frozen ticks and freeze hits of 1.5; in a brewing stand awkward
  + ice ball -> Freezing, + redstone -> long Freezing, water + ice ball -> mundane, + gunpowder -> splash, + dragon's
  breath -> lingering.
- [ ] **FBB-25 Conversions:** in powder snow a zombie turns Frostbitten, a husk and a drowned a zombie, a skeleton a
  stray; leather boots stop it; one pulled out and put back starts over.
- [ ] **FBB-26 Blocks and recipes:** without KubeJS every 26.4 crafting and stonecutter recipe of the nine blocks is
  known (`/recipe give`), snow bricks are shovel blocks and the packed ice set pickaxe blocks, each drops itself with
  its tool and nothing bare-handed (cross-check of results and ingredients with Creative Devtools: SQ-FBB-26b).
- [ ] **FBB-27 Ice crystal:** placed on a floor, wall and ceiling it faces out; placed in water it is waterlogged; mined
  it drops itself.
- [ ] **FBB-28 Thin icicle:** under packed ice columns grow to 4 and stop, about 2 of 3 with the collar, short ones none;
  breaking the tip of a collared column removes the collar; a torch melts a column, which falls and hurts a mob; a
  trident breaks one; landing on a standing tip hurts more than on stone.
- [ ] **FBB-29 Brittle ice:** a zombie or a player standing on it cracks it to nothing and cracks its neighbors; strays
  and Frostbitten do not; only Silk Touch drops it.
- [ ] **FBB-30 Frostbitten spawns:** ice spikes at night -> Frostbitten among the spawns, some with ice balls, a few with
  sharp icicles.
- [ ] **FBB-31 Parched spawns:** the desert at night -> Parched among the spawns.
- [ ] **FBB-32 Ice caves:** a new world with the jar default -> `/locate biome frostbittenbackport:ice_caves` finds one;
  around it ice crystals, icicles, crevasses with brittle ice lids, packed ice cones, calcite and packed ice bands; no
  worldgen error naming `frostbittenbackport` in `logs/latest.log`.
- [ ] **FBB-33 First launch:** a client with an empty cache logs a `FrostbittenAssets` line naming its source (an
  installed 26.4 jar or Mojang's download) and file counts, makes `frostbittenbackport_assets/` in the game folder
  (needed files only, no jar kept), and the Frostbitten, Parched and blocks are textured, sounds play.
- [ ] **FBB-34 Cache reuse:** the second launch logs the cache and downloads nothing.
- [x] **FBB-35 Offline (PASS 2026-12-17, r1217b):** with `[assets] offline = true` and no cache the game still loads, one chat warning names the
  cache folder and the log says the assets are unavailable; `/particle frostbittenbackport:freezing` shows small puffs; the mob is flat magenta and black (missing texture) whether it burns or not; the next launch with the network allowed fetches them.
- [ ] **FBB-36 Local jar:** ([f_frostbitten.qb](../tools/scratch_query/batches/r1231/f_frostbitten.qb)) `[assets] localJar`
  naming a 26.4 client jar, offline off, the cache folder removed -> 275 files built without a download: 106 from that
  jar and 169 sounds from the launcher's assets folder; no chat warning; the Parched is textured. `offline = true` with
  the jar alone cannot fill the cache: a client jar holds no sounds, and offline skips the launcher's folders.
- [ ] **FBB-37 Mob looks:** the Frostbitten with its frost layer; the baby Frostbitten in the 26.1 baby zombie mesh with
  the 26.4 baby texture and no frost layer, drawn by the jar; the Parched; names of both spawn eggs, the ice ball and
  the sharp icicle.
- [ ] **FBB-38 Block and effect looks:** the nine blocks, ice crystal, icicle column with collar and four brittle ice
  crack stages in 26.4 textures with their names; the Freezing overlay, snowflake icon and the name "Freezing".

## 4. History

- 2026-12-06: part A built (the mod, Frostbitten, ice ball, sharp icicle, Freezing and potions, powder snow
  conversions); rows `creative-split #2`, `temperature #20`, `#29`, `#30`. Decisions CS-82 to CS-87.
- 2026-12-06: part B built (`temperature #31`, `#32`): the 26.4 ice and snow blocks, ice crystal, icicle, brittle ice,
  the ice caves biome as data with crevasses and icicle clusters; in the pack one icicle item for both icicles, the
  26.4 palette, worldgen in icy biomes and Terralith's ice caves, recipes for the Immersive Weathering and Architects
  Palette sets. Decisions CS-88 to CS-95.
- 2026-12-23: the magenta Frostbitten of FBB-35 (`creative-split #21`, owner question) is the missing texture, not the
  fire: with `offline = true` and no cache there is no `frostbitten.png` (log `Failed to load texture`), and the same
  mob burning with the assets present is textured (FBB-33 shot, r1212fbb). No code change; the row now shoots the mob
  not burning and burning.
