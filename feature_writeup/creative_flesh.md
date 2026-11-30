# Creative Flesh: the pack's flesh content in one mod

Written 2026-11-29 (plan_creative_flesh.md section 12, phase D1; TODO `mod-integration #47`).

Written for: the owner and agents working on the flesh mods. Own mod `creativeflesh` (development/creativeFlesh,
`creativeflesh-1.0.0.jar`, side both, GPL-3.0-only), package `com.SaintAlfonzo.creativeflesh`. Plan and rulings:
[plan_creative_flesh.md](plan_creative_flesh.md); Flesh That Hates report: [flesh_that_hates.md](flesh_that_hates.md);
the biome: [visceral_heap.md](visceral_heap.md). Test prefix `FTH-` (rows `feature_writeup/testing/rows/FTH.qb`).

## 0. At a glance

<!-- generated:status_index begin open_work sha1=6a0221c4f4b6 -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 2 open TODO rows (Testing 2), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `mod-integration #38` | Testing | SQ-FTH-32, SQ-FTH-33, SQ-FTH-34, SQ-FTH-34b, SQ-FTH-38, CQ-FTH-32 | Flesh That Hates P1: leave out every FTH block, the Bulwark, the Spawner, both effects, the potion and the Flesh Detector; no griefing, no /fill, no evolution, no incubator growth; flesh names without SCP; upstream bug fixes |
| `mod-integration #47` | Testing | SQ-FTH-54, SQ-FTH-55, SQ-FTH-55b, CQ-FTH-55 | Creative Flesh mod: requires Creative Worldgen, Biomes O' Plenty, Flesh That Hates and Biomancy; the Visceral Heap and flesh features turn on only with it |
<!-- generated:status_index end open_work -->

- Requires Creative Common, Creative Compat, Creative Worldgen, Biomes O' Plenty, Architects' Palette, Flesh That Hates
  and Biomancy (all mandatory, AFTER; A2, R1). Flesh That Hates 1.0.1 and Biomancy 2.3.2.0 are untouched jars in
  `mods/`, never nested; both need GeckoLib 3.1.40 (`geckolib3`, already in the pack). Alex's Mobs and Creative
  Engineering stay optional.
- D1 (2026-11-29): the jar is the switch. It registers nothing of its own; it ships the owner's Living Flesh art
  (`assets/biomancy/textures/item/loot/living_flesh.png`, CC BY-NC 4.0 modified, `NOTICE-thirdparty-biomancy.txt`).
- D2 (2026-11-29, TODO `mod-integration #38`): Flesh That Hates trimmed at runtime (sections 4 to 6): no blocks,
  Bulwark, Spawner, infection, Call of the Hive, potion or detector; no griefing, no incubator growth or packs; the
  pack's names; uniform Flesh Humanoid models. 14 mixins (`creativeflesh.mixins.json`), no FTH code copied.
- Phases D3 to D7 (items, Harvesting, mobs, conversions, incubators) add their code here
  (plan section 12).

## 1. The gate (A3)

Creative Worldgen keeps the Biomes O' Plenty containment (registry and file allowlist, `visceralheap/`, the
TerraBlender stub) with or without Creative Flesh. Everything that makes the Heap part of the game turns on only while
`creativeflesh` is loaded:

| Part | Where | Switch |
|---|---|---|
| Heap in the Nether layout | `BiomeLayoutTuner.OPTIONAL_NAMESPACES` (Creative Worldgen) | `biomesoplenty` biomes need `biomesoplenty` and `creativeflesh` |
| Surface rule, biome tags (`is_nether`, `is_hot/nether`, `is_dry/nether`, bastion) | `packs/biomesoplenty+creativeflesh/` (Creative Worldgen) | `ModDataPacks`: every mod in the folder name loaded |
| Flesh recipes (crushing, milling, blood, cultivation) | `kubejs/data/creativeworldgen/kubejs/recipes/visceral_heap.js` | `// requires: creativeflesh` |
| Heap Ancient Remains | `loot/loot_config.json` `ancient_corpses.remains` (Creative Loot) | `"requires": ["biomesoplenty", "creativeflesh"]` |
| Flesh walk tiers (spongy, very sticky, wall slide) | `kubejs/data/creativecompat/kubejs/tags/blocktags.js` | `global.has('creativeflesh')` |
| Porous flesh jump factor | `kubejs/startup_scripts/changes/block_properties.js` | `Platform.isLoaded('creativeflesh')` |

Without Creative Flesh the BOP blocks (flesh, porous flesh, tendons, eyebulb, hair, pus bubble, blood) and the Heap
biome stay registered (containment unchanged) but never generate and have no recipes; flesh walks at the 1.00 tier of
the rest of BOP. Their axe, climbable and carver tags stay on (`tags/visceral_heap.js`). New gates: Java checks
`CreativeFlesh.loaded()` or `ModList.get().isLoaded("creativeflesh")` (Creative Worldgen does not compile against
Creative Flesh); KubeJS uses `// requires: creativeflesh`, `global.has('creativeflesh')` or `Platform.isLoaded`;
worldgen data naming it goes in a `packs/<mod>+creativeflesh/` folder.

BiomeLayoutTuner changed with this gate, so the shipped `biome_layout_cache.json.gz` no longer matches (agent note
biomelayouttuner-cache-key.md): the first full-pack boot solves again and rewrites it. Commit that file before a release.

## 2. Build

`./gradlew :creativeFlesh:build --offline`, `:creativeFlesh:installToMods`. Compiles against Creative Common, Compat and
Worldgen and the third-party jars in its git-ignored `libs/` (Flesh That Hates, Biomancy, Architects' Palette; listed in
`development/build_jars.csv`) plus BOP and GeckoLib from `development/creativeCommon/libs/`.

## 3. Licenses

Own code GPL-3.0-only. Flesh That Hates (Academic Free License 3.0) and Biomancy (MIT code, CC BY-NC 4.0 art) are
dependencies, not copied in (plan section 11). Modified art ships under its source license with a notice.

## 4. Flesh That Hates removals (D2)

Plan: [plan_flesh_that_hates.md](plan_flesh_that_hates.md) 3.1 to 3.4 and A5; report: [flesh_that_hates.md](flesh_that_hates.md).
Code: `com.SaintAlfonzo.creativeflesh.fth` (helpers) and `.mixin.fth` (mixins, `remap = false`, SRG names; the AP target
validator is off).

**Registry allowlist** (`FthAllowlist`, `FthDeferredRegisterMixin` on `DeferredRegister.addEntries`, the pattern of
Creative Worldgen's HeapDeferredRegisterMixin). Flesh That Hates entries outside the list are dropped before their
supplier runs, so they never reach saves, JEI or commands. Boot log: `[creativeflesh] Flesh That Hates: kept N of M
entries in <registry>`.

| Registry | Kept | Left out |
|---|---|---|
| block | none | all 39 (living, rotting, wood sets, tooth bushes, veins) |
| item | `flesh`, `cooked_flesh`, the 12 spawn eggs of kept mobs | 39 block items, `scp_6104_spawn_egg`, `flesh_detector` |
| entity_type | the 12 mobs of FTH plan 3.1 | `scp_6104` (Bulwark), `scp_610_spawner` |
| mob_effect | `shake` | `flesh_infection`, `call_of_the_hive` |
| potion | none | `flesh_infection_potion` (and with it the splash, lingering and arrow forms) |
| sound_event | all 44 | none |

Attributes and renderers are registered for present types only (`FthEntitiesMixin`, client `FthEntityRenderersMixin`:
an absent `RegistryObject` reads as null and its call is skipped); the brewing recipe is not added (`FthBrewingMixin`).

**Procedures that never run** (`FthCancelProceduresMixin`, HEAD cancel of `execute`). Each names a left-out id, so it
is canceled before it can throw:

| Procedure | What it did |
|---|---|
| every `...EntityDiesProcedure` of a kept mob | Flesh drops (loot tables come in D5), small incubators hatching from corpses (S7), Call of the Hive on the killer |
| `SCP6101ThisEntityKillsAnotherOne`, `InfectedPillagerThisEntityKillsAnotherOne` | kill conversions (S5; the Heap's own come in D6) and the Flesh Humanoid's fourth-kill evolution |
| `SmallSCP6106OnEntityTickUpdate`, `BigSCP6106OnEntityTickUpdate` | block conversion under incubators (S3), pack spawns through the Spawner, the 48000-tick growth, the burning explosion, extra fire damage, Strength II near a Big Incubator, the incubator particles (D7 replaces them, FTH plan 5.7 and 5.9) |
| `FleshPlayerFinishesUsingItem`, `MobDiesWithInfection`, `SCP6105PlayerCollidesWithThisEntity` | infection on eating Flesh, infected deaths (S6), Call of the Hive on Snatcher contact |
| `PlayerScrapsLogs` | the axe "cure" on flesh logs (it read a left-out block on every right click) |
| `InfectedPillagerOnInitialEntitySpawn` | discarded Pillagers in light, before day 3 or with an incubator within 9999 blocks (B2); it would remove incubator-made ones |

`FthFalseProceduresMixin`: the three Flesh Infection screen overlays and the Pillager's natural spawn rule answer false.

## 5. No griefing, no free spawns

| Behavior | Upstream | Now | Where |
|---|---|---|---|
| Herpad, Scuttler, Stretcher pick a target | 1 % chance: `/fill ... air replace` glass, panes, leaves, logs, planks, wooden doors, trapdoors, fences, slabs, stairs, gates around them | targets kept, no `/fill` | `FthNoFillMixin` (drops every `fill` command of `MobAngerProcedure`) |
| Big Incubator spawns (egg, `/summon`, debug stick growth) | `/fill ~1 ~6 ~1 ~-1 ~ ~-1 air destroy` | particles only | `FthNoFillMixin` (`BigSCP6106OnInitialEntitySpawn`, `SmallSCP6106RightClickedOnEntity`) |
| Incubator picks a target | spawned a free pack (Bulwarks included), Call of the Hive to nearby mobs | nothing | `FthMobAngerMixin` |
| Snatcher tick | turned the block under it into flesh (0.08 %/tick, S4) | pull kept, no conversion | `FthSnatcherTickMixin` (`enableFleshGrow` reads false there) |
| Burning flesh mob | 3 or 5 extra damage per tick | vanilla fire only (D5 adds fire x3 through the mob type) | `FthNoExtraFireMixin` |
| Flesh mob hits | Flesh Infection (5 to 80 %) | no effect; the Drifter's attack animation stays | `FthMobAttacksMixin` |

Still upstream until D7: the Herpad's Pincher summons and the Cradle's burst into mobs on target (free; FTH plan 5.6
makes them cost lifeforce).

**Models** (intake 17): the Flesh Humanoid's four models are 25 % each (`FthHumanoidSpawnMixin`; upstream's chained
coin flips gave about 9, 28, 38 and 25 %). A Humanoid or Flesh Animal that joins a server level still on the invisible
default texture (spawned without `finalizeSpawn`, such as `/summon` with NBT) gets one too (`FthModels`).

## 6. Names, text and data

Flesh That Hates' own mod pack is served through `FthPackResources` (`FthResourcePackLoaderMixin` on
`ResourcePackLoader.createPackForMod`, Creative Worldgen's HeapPackResources pattern); the files stay in FTH's jar.

- **Names** (FTH plan 3.1, 3.4; CF R5): `lang/en_us.json` drops the keys of left-out content, then takes
  `assets/creativeflesh/fth/lang/en_us.json` from this jar on top: Flesh Slice, Cooked Flesh Slice, Flesh Pillager, Flesh
  Humanoid, Flesh Animal, Pincher, Snatcher, Small and Big Incubator, Drifter, Herpad, Scuttler, Cradle, Stretcher,
  "<name> Spawn Egg", subtitles ("Herpad growls"). No "SCP", "610" or "Infected" in any served string (74 keys).
  Served from FTH's own pack, so jar order does not matter (a second jar with `assets/flesh_that_hates/lang/en_us.json`
  would lose or win by load order, agent memory forge-shared-asset-path). Ids stay (saves).
- **Death message** (report B6): a flesh mob's melee kill reads "Steve was torn apart by a Herpad"; a named mob drops
  the article (`FthDeathMessageMixin` on `EntityDamageSource.getLocalizedDeathMessage`, keys
  `death.attack.creativeflesh.flesh_mob[.named]` in `assets/creativeflesh/lang/en_us.json`). The old infection key
  reads "%1$s turned into flesh" (unused: the effect is gone).
- **Tags**: entries naming a left-out id are dropped from each tag file (FTH adds its blocks to `minecraft:logs`,
  `leaves`, `planks`, `fences`, `wooden_fences`, `climbable`, `mineable/*`; one missing entry would drop the whole vanilla
  tag). `flesh_that_hates:flesh_mob` keeps the 12 kept mobs.
- **Recipes**: only Flesh -> Cooked Flesh (smelting, smoking, campfire); D3 changes the slice recipes.
- **Biome modifier** hidden: no natural Flesh Pillager spawn anywhere.

Upstream bugs (report 3.6): B1 (malformed campfire and smoker recipes) hidden; B2 (Overworld Pillager spawns, 9999-block
scans) gone with the biome modifier, the spawn rule and the spawn check; B3 and B4 (block ticks, log tags) gone with the
blocks; B5 (`mods.toml` says 1.0.0) needs nothing, no mixin is version-gated; B6 fixed above.

No pack script names a Flesh That Hates id (checked 2026-11-29), so nothing in KubeJS needed a change.

## 7. Tests

| ID | Check | Row |
|---|---|---|
| FTH-54 | Without Creative Flesh: no Heap, no flesh recipes, no log errors, Tendon Whip unchanged | SQ-FTH-54 |
| FTH-55 | With Creative Flesh: loads, Heap pack on, Heap locates; client boots | SQ-FTH-55, CQ-FTH-55 |
| FTH-55b | Flesh That Hates and Biomancy missing: FML names both | SQ-FTH-55b |
| FTH-32 | Registry, tags and recipes without the left-out content; JEI shows none | SQ-FTH-32, CQ-FTH-32 |
| FTH-33 | No "SCP", "610" or "Infected" in names, eggs, subtitles; flesh mob death message | SQ-FTH-33, CQ-FTH-32 |
| FTH-34 | No griefing: Big Incubator spawn, incubator and Snatcher block conversion; no incubator growth | SQ-FTH-34, SQ-FTH-34b |
| FTH-38 | Flesh Humanoid models 25 % each on both spawn paths | SQ-FTH-38 |
