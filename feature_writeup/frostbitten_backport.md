<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Frostbitten Backport

**Type:** writeup of the in-tree mod Frostbitten Backport (`development/frostbittenBackport`, mod id
`frostbittenbackport`), the home of every Minecraft 26.4 backport (owner, 2026-12-05; plan
[plan_cold_sweat.md](plan_cold_sweat.md) section 2.8). Row status lives in `todo.csv`: `creative-split #2` (the mod),
`temperature #20` (Frostbitten), `#29` (ice ball, Freezing), `#30` (powder snow conversions). Open questions:
[plan_cold_sweat_decisions.md](plan_cold_sweat_decisions.md) CS-82 to CS-87. Test prefix `FBB-`.

Built 2026-12-06 from the installed 26.4-rc-1 client (EX-6); recheck against the 26.4 release (scheduled 2026-12-08).
Behavior is written on Forge 1.19.2 from what 26.4 does; textures and sounds are Mojang's 26.4 assets copied unchanged
(rows in `texture_sources/sources.csv`). Part B (decorative ice and snow blocks, both icicles, the ice caves biome,
`temperature #31`, `#32`) goes into this mod too.

## 1. What it adds

- **Frostbitten** (`frostbittenbackport:frostbitten`, 26.4's Frostbite renamed): a zombie with 24 health and 0.21
  speed. 25% spawn holding an ice ball (`[frostbitten] iceBallChance`) and throw ice balls from up to 16 blocks (every
  3 s on easy, 1 to 2 s on normal, 0.75 to 1.5 s on hard; it keeps its own ball). Without one, 15% hold a sharp icicle
  (`icicleChance`, pack addition). Melee hits come every 1.5 s and give 3 s of Freezing. It walks on powder snow and
  through it without slowing, never freezes, is immune to Freezing, burns in daylight, and drowned it turns into a plain
  zombie. Drops 0 to 2 rotten flesh and 0 to 3 ice balls (+1 each per Looting level). Spawn egg; baby Frostbitten use
  Baby Mobs' 26.1 baby zombie mesh and the 26.4 baby texture, without the frost layer.
- **Spawns** (CS-84): vanilla cold biomes at 26.4's weights from the jar's biome modifiers (10: snowy plains, snowy
  slopes, jagged peaks; 25: ice spikes, frozen river, frozen peaks, frozen and deep frozen ocean), groups of 4; the pack
  adds every other snowy biome at 10 and Terralith's ice caves at 50 (`mob_spawns.json` rules `frostbitten_snowy`,
  `frostbitten_ice_caves`). Creative Elements' cold zombies also turn Frostbitten (`temperature #21`).
- **Ice ball** (stacks to 16): thrown like a snowball (by hand, dispenser, Frostbitten); deals its speed x 1.3 rounded
  up (2 from a player, 3 from a Frostbitten). Recipe 2 snow + 2 ice in an X; hammered on the cutting board (or with the
  hammer in the grid) it gives 2 ice cubes (CS-83).
- **Sharp icicle**: a weapon, +1.5 attack damage and -2.0 attack speed (a stone knife), 4 uses (CS-82).
- **Freezing** (`frostbittenbackport:freezing`, color 0x9EEEEE): freezes the holder as powder snow does (+1 frozen tick
  a tick) and stops thawing; fully frozen, freeze damage is 1.5 every 2 s instead of 1; snowflake particles; a sound when
  it starts. Potions: awkward + ice ball -> Freezing (45 s), + redstone -> long (90 s); water + ice ball -> mundane.
  Splash, lingering, tipped arrows and the machine brews come from the pack's potion pipeline (Creative Brewing
  `potions.js`).
- **Powder snow conversions** (CS-86): after 7 s in powder snow and 15 s more, a zombie turns Frostbitten, a husk or a
  drowned a zombie; skeletons keep turning into strays. Any freeze-immune armor piece (leather, warm clothing) stops it
  and leaving the snow cancels it. Switches `[conversions] powderSnow`, `skeletonLeather`.

## 2. Code

`FrostbittenRules` (pure numbers and decisions, headless), `FBRegistry`, `FBConfig`
(`frostbittenbackport-common.toml`), `entity/` (`Frostbitten`, `FrostbittenGoals`, `IceBall`), `item/`, `effect/`
(`FreezingEffect`, `FreezingEvents`), `conversion/PowderSnowConversion`, `mixin/SkeletonFreezeMixin` (Mojang names,
refmap), `client/`. Recipes: `kubejs/data/frostbittenbackport/kubejs/recipes.js` (copied into the jar). Agent note:
[frostbitten-backport](agent_notes/frostbitten-backport.md).

## 3. Tests

Offline: `bash tools/test_frostbitten.sh` (FrostbittenRulesTest):

- [x] **FBB-H01 Numbers:** ice ball damage, throw intervals and spread by difficulty, throw or melee choice, the
  conversion timer (140 then 300 ticks, cancel and restart), the Freezing frozen-tick hold, potion lengths.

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
- [ ] **FBB-04 Ice ball:** craft 2 snow + 2 ice in an X -> 1 ice ball; throw one at a cow -> it takes 2 damage; a
  dispenser shoots them; hammer one on a cutting board -> 2 ice cubes.
- [ ] **FBB-05 Conversions:** a zombie, a husk, a drowned and a skeleton each in a powder snow pit -> after about 22 s
  they shake and turn (Frostbitten, zombie, zombie, stray) with a conversion sound; the same mobs wearing leather boots
  never turn; one pulled out mid-shake stops shaking and starts over.
- [ ] **FBB-06 Spawns and drops:** a snowy plains or ice spikes at night -> Frostbitten among the zombies, some with ice
  balls, a few with sharp icicles; killed, they drop rotten flesh and ice balls; a sharp icicle picked up hits for knife
  damage and breaks after 4 hits. A baby Frostbitten (spawn egg on an adult) has the 26.4 baby texture.

## 4. History

- 2026-12-06: part A built (the mod, Frostbitten, ice ball, sharp icicle, Freezing and potions, powder snow
  conversions); rows `creative-split #2`, `temperature #20`, `#29`, `#30`. Decisions CS-82 to CS-87.
