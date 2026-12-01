# Creative Flesh: the pack's flesh content in one mod

Written 2026-11-29 (plan_creative_flesh.md section 12, phase D1; TODO `mod-integration #47`).

Written for: the owner and agents working on the flesh mods. Own mod `creativeflesh` (development/creativeFlesh,
`creativeflesh-1.0.0.jar`, side both, GPL-3.0-only), package `com.SaintAlfonzo.creativeflesh`. Plan and rulings:
[plan_creative_flesh.md](plan_creative_flesh.md); Flesh That Hates report: [flesh_that_hates.md](flesh_that_hates.md);
the biome: [visceral_heap.md](visceral_heap.md). Test prefix `FTH-` (rows `feature_writeup/testing/rows/FTH.qb`).

## 0. At a glance

<!-- generated:status_index begin open_work sha1=11655eddf569 -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 10 open TODO rows (Testing 10), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `mod-integration #38` | Testing | SQ-FTH-32, SQ-FTH-33, SQ-FTH-34, SQ-FTH-34b, SQ-FTH-38, CQ-FTH-32 | Flesh That Hates P1: leave out every FTH block, the Bulwark, the Spawner, both effects, the potion and the Flesh Detector; no griefing, no /fill, no evolution, no incubator growth; flesh names without SCP; upstream bug fixes |
| `mod-integration #47` | Testing | SQ-FTH-54, CQ-FTH-54, SQ-FTH-55, SQ-FTH-55b, CQ-FTH-55 | Creative Flesh mod: requires Creative Worldgen, Biomes O' Plenty, Flesh That Hates and Biomancy; the Visceral Heap and flesh features turn on only with it |
| `mod-integration #48` | Testing | SQ-FTH-56, SQ-FTH-57 | Flesh Slice and Cooked Flesh Slice: names, food values, cutting Flesh into 4 and Porous Flesh into 2 on the cutting board and saw |
| `mod-integration #49` | Testing | SQ-FTH-58, CQ-FTH-56 | With Creative Flesh, the Murmur drops 3 to 6 Elastic Fibers and Elastic Tendon is hidden; the Tendon Whip takes Flesh Tendons and any claw, its tendon loop recolored |
| `mod-integration #51` | Testing | SQ-FTH-64, SQ-FTH-64b, SQ-FTH-64c, SQ-FTH-64d, SQ-FTH-64e, CQ-FTH-63 | Despoil renamed Harvesting (enchantment, effect, sickle): Uncommon, no empty-hand roll, chance per part from a table per mob, vanilla mobs drop fangs, claws, marrow, bone fragments and other parts |
| `mod-integration #52` | Testing | SQ-FTH-60, SQ-FTH-61, CQ-FTH-56 | Flesh Bits merged into Flesh Slice (every source and use); raw meats decompose to 1 slice |
| `mod-integration #53` | Testing | SQ-FTH-62, CQ-FTH-56, SQ-FTH-64, SQ-FTH-64d | Sinew merged into Elastic Fibers (every source and use); mobs drop 1 to 3 fibers in its place |
| `mod-integration #54` | Testing | CQ-FTH-56 | Flesh recolors: Flesh Slice, Living Flesh (eye kept) and Elastic Fibers on the Biomes O' Plenty flesh palettes; Bile Gland keeps its color |
| `mod-integration #55` | Testing | SQ-FTH-61, CQ-FTH-56 | Head and skull decomposition: Bone Fragments and Exotic Dust (wither skull Withering Ooze), no Flesh Slices; part of the approved Decomposer yields |
| `mod-integration #56` | Testing | SQ-FTH-58, SQ-FTH-61, CQ-FTH-56 | Approved Decomposer yields: changed, new and removed inputs (teeth and claws to Sharp Fang and Claw, new Tough Fibers inputs, no golden or cooked food); any claw in the Tendon Whip |
<!-- generated:status_index end open_work -->

- Requires Creative Common, Creative Compat, Creative Worldgen, Biomes O' Plenty, Architects' Palette, Flesh That Hates
  and Biomancy (all mandatory, AFTER; A2, R1). Flesh That Hates 1.0.1 and Biomancy 2.3.2.0 are untouched jars in
  `mods/`, never nested; both need GeckoLib 3.1.40 (`geckolib3`, already in the pack). Alex's Mobs and Creative
  Engineering stay optional.
- D1 (2026-11-29): the jar is the switch. It registers nothing of its own; it ships the owner's Living Flesh art
  (since D3 in `cfoverlay/biomancy/`, section 7.1; CC BY-NC 4.0 modified, `NOTICE-thirdparty-biomancy.txt`).
- D2 (2026-11-29, TODO `mod-integration #38`): Flesh That Hates trimmed at runtime (sections 4 to 6): no blocks,
  Bulwark, Spawner, infection, Call of the Hive, potion or detector; no griefing, no incubator growth or packs; the
  pack's names; uniform Flesh Humanoid models. 14 mixins (`creativeflesh.mixins.json`), no FTH code copied.
- D3 (2026-11-29, TODO `mod-integration #48`, `#49`, `#52` to `#56`): Flesh Slices (values, slicing), the recolors,
  Flesh Bits and Sinew merged into Flesh Slice and Elastic Fibers, the Tendon Whip and Murmur swap, the approved
  Decomposer yields (section 7).
- D4 (2026-11-29, TODO `mod-integration #51`, `#53`): Despoil renamed Harvesting (enchantment, effect, sickle), Uncommon;
  Biomancy's despoil loot off, Creative Flesh's own Harvesting modifier and per-mob tables from the matrix (section 8).
- D5 (2026-11-29, TODO `mod-integration #39`): the flesh mob type (Smite, fire x3, hazard AI), the Flesh Pillager's
  cutting hits, the flesh mob loot tables from flesh_loot.csv (section 9), Entrails as a Heap material (section 10);
  config `creativeflesh-common.toml`.
- D6 (2026-11-29, TODO `mod-integration #40`): conversions in the Heap: standing on flesh (villager, witch, wandering
  trader, pillager), killed by a flesh mob (R9 humanoids, animals by width), players with a corpse plus a Flesh Humanoid,
  the red cloud and falling flesh chunks (section 11).
- D7 (2026-11-29, TODO `mod-integration #41`): incubators and lifeforce: claims, subs, the tank, paid spawns that
  emerge from flesh, Herpad and Cradle summons paid from the claim, buffs, promotion to a floating Big Incubator,
  particles (section 12); the `/cflesh` test command; mixin audit `tools/mixin_audit.py` in check_all.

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
| Heap axe, climbable and carver tags | `kubejs/data/creativeworldgen/kubejs/tags/visceral_heap.js` | `// requires: creativeflesh` (R64) |
| BOP items hidden in JEI and the creative tabs (R64) | `kubejs_startup/creativeworldgen/visceral_heap_items.js` (`global.removedItems`), `visceralheap/HeapHiddenItems` + `mixin/visceralheap/HeapItemsTabMixin` (Creative Worldgen) | hidden while `creativeflesh` is not loaded |

Without Creative Flesh the BOP blocks (flesh, porous flesh, tendons, eyebulb, hair, pus bubble, blood) and the Heap
biome stay registered (containment unchanged; BOP's renderers and color handlers look the blocks up) but never generate,
have no recipes and no tags, and are hidden from JEI, the creative tabs and the creative search (R64, 2026-11-29: the
removed-item route, item tags stripped too); flesh walks at the 1.00 tier of the rest of BOP. New gates: Java checks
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
dependencies, not copied in (plan section 11). Modified art ships under its source license with a notice (7.1:
Biomancy CC BY-NC 4.0, Flesh That Hates AFL 3.0, Alex's Mobs LGPL).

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

Since D7 the Herpad's Pincher summons and the Cradle's burst cost lifeforce from the claim's tank (section 12); outside
a claim they do not happen (`summonsOutsideClaims`).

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
- **Recipes**: only Flesh -> Cooked Flesh (smelting, smoking, campfire); slicing is the pack's (7.2).
- **Biome modifier** hidden: no natural Flesh Pillager spawn anywhere.

Upstream bugs (report 3.6): B1 (malformed campfire and smoker recipes) hidden; B2 (Overworld Pillager spawns, 9999-block
scans) gone with the biome modifier, the spawn rule and the spawn check; B3 and B4 (block ticks, log tags) gone with the
blocks; B5 (`mods.toml` says 1.0.0) needs nothing, no mixin is version-gated; B6 fixed above.

No pack script names a Flesh That Hates id (checked 2026-11-29), so nothing in KubeJS needed a change.

## 7. Items and Biomancy merges (D3)

Plan: [plan_creative_flesh.md](plan_creative_flesh.md) sections 4, 6 and 8 (R4, R6, R18 to R24, R43 to R54, R58 to R60,
A9, A10, A14, A15). Everything here is Creative Flesh's, so it is on only while the jar is loaded.

### 7.1 Overlays: files served from another mod's pack

Forge 1.19.2 serves one copy of a shared resource path, the first jar's (agent memory forge-shared-asset-path), so a
texture or recipe this jar shipped under `assets/biomancy/` or `data/biomancy/` could lose to Biomancy's own copy by
jar order (the open D1 question). Creative Flesh does not ship such paths. `pack/OverlayPackResources` wraps the owner
mod's own pack (`ResourcePackLoader.createPackForMod`, the D2 pattern): a file at
`cfoverlay/<modid>/<assets|data>/<namespace>/<path>` in this jar replaces or adds that resource of the owner's pack.
`cfoverlay/` sits at the jar root, so no pack sees it directly.

| Owner pack | Wrapper | Overlay files | Also |
|---|---|---|---|
| Flesh That Hates | `fth/FthPackResources` (D2, now on the overlay base) | `textures/items/flesh.png` (Flesh Slice recolor, R18, AFL 3.0 modified) | tags, recipes, biome modifier, names (section 6) |
| Biomancy | `pack/BiomancyPackResources` | `textures/item/loot/living_flesh.png` (R19, R56), `textures/item/component/elastic_fibers.png` (R20), 84 Decomposer recipes (7.4) | every recipe JSON: `biomancy:flesh_bits` -> `flesh_that_hates:flesh`, `biomancy:mob_sinew` -> `biomancy:elastic_fibers` |
| Alex's Mobs | `OverlayPackResources` | `textures/item/tendon_whip.png` (R60) | none |

Mixin `pack/CfPackLoaderMixin` (Biomancy, Alex's Mobs) beside `fth/FthResourcePackLoaderMixin`. The art is
`feature_writeup/flesh_that_hates/recolors/` copied in (rows in `texture_sources/sources.csv`); notices
`NOTICE-thirdparty-biomancy.txt` (CC BY-NC 4.0), `-fleshthathates.txt` (AFL 3.0), `-alexsmobs.txt` (LGPL). Bile Gland
keeps its art (R28). The Tendon Whip recolor is `palette_swap.py --even` on the BOP Flesh Tendons palette with the claw
and handle colors kept (`--keep-source`); the active (thrown) texture has no loop and stays upstream.

### 7.2 Flesh Slices (`#48`)

| Item | Values | Recipes |
|---|---|---|
| Flesh Slice (`flesh_that_hates:flesh`) | 4 hunger, saturation modifier 0.1, meat, Hunger 30 s at 80 % (A4); food type `raw/meat/sliced` | Flesh -> 4, Porous Flesh -> 2 on the cutting board (knife) and the mechanical saw (R6) |
| Cooked Flesh Slice (`flesh_that_hates:cooked_flesh`) | 4 hunger, saturation modifier 0.1, meat, no effect (R58); `cooked/meat/sliced` | 1 slice -> 1 in furnace, smoker, campfire (Flesh That Hates' own recipes) |

Values: absolute rows of Creative Delight's food value applier from `kubejs_startup/creativeflesh/flesh_items.js` in this
jar (the eat procedure was canceled in D2). Food types: `kubejs/generation_scripts/food/food_types.json` and its member
script `kubejs/data/creativedelight/kubejs/flesh_that_hates/food_types.js` (Creative Delight jar). Slicing:
`kubejs/data/creativeflesh/kubejs/flesh_slices.js` (NCH `fdCutting`, `createSaw`; ids `creativeflesh:...`). The server
script tree `kubejs/data/creativeflesh/kubejs/` is copied into the jar (build.gradle, Creative Worldgen's pattern); each
file says `// requires: creativeflesh`. Item dict keys (Creative Common): `flesh_slice`, `cooked_flesh_slice`,
`flesh_bits`, `mob_sinew`, `elastic_fibers`, `t_mob_claws` (`#biomancy:claws`).

### 7.3 Merges and the tendon swap (`#49`, `#52`, `#53`)

| Purged | Survivor | Recipes | Code | Hidden |
|---|---|---|---|---|
| Flesh Bits | Flesh Slice | every Biomancy recipe (36 Bio-Forge, Malignant Flesh, the 2 Create compactings), same counts | Volatile Gland drop, cat gift, butcher Expert sale (R26: kept, merged item) | JEI, creative tabs, tags |
| Sinew | Elastic Fibers | its Decomposer recipe removed (A10) | butcher Apprentice purchase | JEI, creative tabs, tags |
| Elastic Tendon (Alex's Mobs) | Elastic Fibers (Murmur), Flesh Tendons (whip) | Tendon Whip: ` CC` / `TTC` / `ST ` with Flesh Tendons, any claw (`#biomancy:claws`: Sharp Claw, Dropbear Claw) and a stick (R59, R45) | Murmur: 3 to 6 Elastic Fibers, Looting +1 (`L.rewrite` of `alexsmobs:entities/murmur`) | JEI, creative tabs, tags |

- Primordial Cradle: a Flesh Slice is a tribute with Flesh Bits' values (`BiomancyTributesMixin`, A9); Elastic Fibers
  keep their own. Flesh Slice is not in `#biomancy:raw_meats`.
- Code hand-outs: `mixin/biomancy/BiomancyVolatileGlandMixin`, `BiomancyCatGiftMixin`, `BiomancyButcherTradesMixin`
  redirect the `ModItems.FLESH_BITS` / `MOB_SINEW` reads to the survivors (`biomancy/BiomancyMerges`).
- Hidden: `global.removedItems` (JEI hide, item tags stripped) from `flesh_items.js`; creative tabs and search through
  `mixin/items/HiddenItemsTabMixin` (`Item.getItemCategory` answers null, `items/HiddenItems`). The items stay
  registered, so saves keep them; stacks already in a world are not converted.
- Sinew still drops from Biomancy's Despoil until D4 replaces it with Harvesting (plan 6.2).
- Whip and Murmur: `kubejs/data/creativeflesh/kubejs/alexsmobs.js` (`// requires: alexsmobs`). Without Creative Flesh
  all three stay upstream.

### 7.4 Decomposer yields (`#55`, `#56`)

Source of truth [decomposer_yields.csv](flesh_that_hates/decomposer_yields.csv). `tools/gen_cf_decomposer.py`
(`/cdevgen run cf_decomposer`, `--check`) reads it with Biomancy's own recipes from the jar and writes
`development/creativeFlesh/src/main/resources/cfoverlay/biomancy/data/biomancy/recipes/decomposing/`:

| Row `change` | Count | File |
|---|---:|---|
| changed | 47 | Biomancy's file name, upstream ingredient and conditions, cost, time and results from the row (upstream result order first) |
| new | 22 | `<namespace>_<path>_decomposing.json`, a `forge:mod_loaded` condition; cost and time from the row, else from the closest upstream recipe (A15, `CLOSEST` in the tool: hides and furs from leather or rabbit hide, wings from phantom membrane, teeth from shark tooth, straw and hemp from sugar cane, bark from bamboo, dragon scales from scute, bones from fish bones) |
| removed | 15 | Biomancy's file name with a `forge:false` condition |
| unchanged | 121 | none; the tool fails if a row differs from the jar (Living Flesh's 3 to 6 bits become slices through the recipe swap) |

Heads give Bone Fragments and Exotic Dust (wither skull Withering Ooze), no slices (R46, `#55`). The bark row is the tag
`immersive_weathering:bark`. A rebuild and restart apply a change.

## 8. Harvesting (D4, `#51`, `#53`)

Plan: [plan_creative_flesh.md](plan_creative_flesh.md) section 7 (R13 to R17, R31, R34 to R42, R51, R61, R62, A11 to
A13). Source of truth [harvest_matrix.csv](flesh_that_hates/harvest_matrix.csv) (percent at Harvesting I).

**Names (R13).** Biomancy's Despoil enchantment and effect read Harvesting, the Despoil Sickle ("Flesh Plunderer"
upstream) reads Harvesting Sickle with a new tooltip; the Enchantment Descriptions text is rewritten. The ids stay
`biomancy:despoil` and `biomancy:despoil_sickle`. The keys are in `assets/creativeflesh/biomancy/lang/en_us.json`,
laid over Biomancy's own lang by `pack/BiomancyPackResources` (`packLang`); the Just Enough Effect Descriptions key
`effect.biomancy.despoil.description`, which Biomancy lacks, is in Creative Flesh's own lang file. English only.

**Enchantment (R15).** Uncommon in place of Rare (`mixin/biomancy/BiomancyHarvestingRarityMixin`, on
`Enchantment.getRarity`). Everything else is upstream: levels 1 to 3, swords, axes, `#forge:tools/knives` and Biomancy's
claws, the enchanting table, loot, books and trades, not with Silk Touch.

**Level.** `harvest/Harvesting.level`: the highest of the enchantment on the main or off hand item and the effect
(amplifier + 1). The Harvesting Sickle adds 1 to its own enchantment level (upstream `DespoilingSwordItem`), so a bare
sickle is level 1 and a Harvesting III sickle level 4. A harvest costs a held sickle 1 durability (upstream).

**Loot modifier (R14, R17, R36).** Biomancy's `biomancy:despoil` is off: Biomancy's Forge list is served without it
(`cfoverlay/biomancy/data/forge/loot_modifiers/global_loot_modifiers.json`) and its definition carries a never-true
condition. Creative Flesh's `creativeflesh:harvesting` (`harvest/HarvestingModifier`,
`data/creativeflesh/loot_modifiers/harvesting.json`, in Forge's list and Creative Loot's `glm_entries.json`) runs on a
player kill of a non-baby mob whose killer has Harvesting; no empty-hand roll. It rolls the mob's own table
`creativeflesh:harvesting/<namespace>/<path>` into its drops, only for the mob's death table. A mob without a table
gets nothing: flesh mobs (R35) and Biomancy's blobs (A12, R61).

**Tables.** `tools/gen_cf_harvesting.py` (`/cdevgen run cf_harvesting`, `--check`, also in `check_all.py`) writes one
table per matrix row to `development/creativeFlesh/src/main/resources/data/creativeflesh/loot_tables/harvesting/` and
Biomancy's part entity tags (the "drops from" list on a part's tooltip) to
`cfoverlay/biomancy/data/biomancy/tags/entity_types/`, so the tooltips name the matrix mobs; `sinew` is empty.

| Column | Drop |
|---|---|
| part columns | chance = value x level, capped at 100 %; count 1 (Elastic and Tough Fibers 1 to 3), plus 0 to (Looting + Harvesting) |
| `bone_rolls` | N rolls of `creativeflesh:harvesting/bone_roll`: 40 % x level one bone item (Bone 30, Broken Bone 20, Bone Chunk 15, Bone Fragments 40 for 1 to 3; R31) and, apart, 10 % x level Bone Marrow; each with the count bonus |
| `withered_marrow` | with bone rolls (wither skeleton): N rolls of `bone_item` and N Withered Bone Marrow chances at the value; without (the Wither): a part |
| `extra_bones` | 0 to 2 plain Bones, no bonus (vanilla livestock; R62 added horse, donkey, mule and llama 2026-11-29) |
| `extra_bone_rolls` | 0 to 2 more `bone_roll`s (Alex's Mobs passives, R42) |
| `echo_shard` | Echo Shard part; the Warden 10 % (A13 keeps it; the value is an agent default, upstream weight 10 in its pick) |

The Looting boost applies to the Harvesting drops only; vanilla drops keep vanilla Looting (R34). Sinew drops nowhere
(`#53`): no table names it and the upstream modifier is off. Broken Bone and Bone Chunk are Philip's Ruins items (in
the pack, not a Creative Flesh dependency): the generator writes them as `creativeflesh:optional_item` entries
(`harvest/OptionalItemEntry`), which leave the pool when the item is not registered, so the bone tables load without
that mod and the other bone items share the roll (fixed in D5; a `minecraft:item` entry with an unknown id fails the
whole table).

**For flesh mob tables (D5).** The loot types are registered by Creative Flesh and can be used in any entity table:

| Type | JSON | Does |
|---|---|---|
| condition `creativeflesh:harvesting` | `{"min": 1}` | killer's level >= min |
| condition `creativeflesh:harvesting_chance` | `{"chance": 0.25}` | passes with chance x max(1, level), capped at 1 (R37, A11: no Harvesting = once) |
| function `creativeflesh:harvesting_looting` | `{"count": 2, "limit": 0}` | adds 0 to count x (Looting + Harvesting); in place of `minecraft:looting_enchant` (R34: Flesh Slice 2, others 1) |
| entry `creativeflesh:optional_item` | `{"name": "philipsruins:bone_chunk", "weight": 15}` | an item entry that takes no part in its pool when the item is absent |
| table `creativeflesh:harvesting/bone_roll` | `{"type": "minecraft:loot_table", "name": ...}`, pool `rolls` = bone rolls | one R31 bone roll with the chances x level |

Java callers: `Harvesting.level(LootContext)` or `Harvesting.level(Entity)`.

## 9. Flesh mob loot (D5, `#39`)

Plan: [plan_creative_flesh.md](plan_creative_flesh.md) section 5 (R2, R3, R29 to R35, R37, A11). Source of truth
[flesh_loot.csv](flesh_that_hates/flesh_loot.csv). `tools/gen_cf_flesh_loot.py` (`/cdevgen run cf_flesh_loot`, `--check`,
in `check_all.py`) writes `cfoverlay/flesh_that_hates/data/flesh_that_hates/loot_tables/entities/<id>.json`, the default
table of each kept mob, served from Flesh That Hates' own pack (upstream ships none; its die procedures dropped Flesh
and are canceled since D2). XP is the mob's own.

| Rule | Table |
|---|---|
| Every pool | `minecraft:killed_by_player` |
| Chance below 100 % | `creativeflesh:harvesting_chance`: value x Harvesting level, capped at 100 %; once with no Harvesting (R37, A11) |
| Count | `set_count` min to max, then `creativeflesh:harvesting_looting` with the CSV's `max_per_looting_level` (Flesh Slice 2, others 1; R34) |
| Bone roll | pool rolls N of `creativeflesh:harvesting/bone_roll` (R31: its own chances x level, Looting and Harvesting bonus) |
| Living Flesh | 2.5 % for a mob without its own row (R35; every mob has one in the CSV today) |
| Blocks | a row naming Flesh, Porous Flesh or Entrails fails the generator (R3) |

The Flesh Slice counts in the CSV are already the 4x of R33 (the approved proposal times 4: Pincher 0-1 -> 0-4, Herpad
1-3 -> 4-12, Big Incubator 3-6 -> 12-24); the tool does not rescale. One mismatch for the owner: the Cradle's 6-18 is 6x
the proposal's 1-3 (4x would be 4-12); the CSV value ships. The Harvesting modifier still skips flesh mobs (no
`harvesting/flesh_that_hates/` tables), so their parts come from these tables only.

## 10. Flesh mob type, cutting hits, Entrails (D5, `#39`)

Plan: [plan_flesh_that_hates.md](plan_flesh_that_hates.md) 3.2 and 3.7 (R4, R11 to R14, A6, A7); plan_creative_flesh.md
R30. Config `config/creativeflesh-common.toml` (`CFConfig`, section `[flesh_mobs]`; every number there, A4; copy to
`configs_edited/` once the owner tunes it).

**Mob type** (`mob/FleshMobs`): `FleshMobs.FLESH`, one `MobType`, returned by all 12 kept mobs (`mixin/fth/FthMobTypeMixin`
on each class's `getMobType`, `m_6336_`). Tag `#creativeflesh:flesh_mobs` (the same 12 ids; A1 replaces the FTH plan's
`creativeworldgen` namespace). For code: `FleshMobs.isFlesh(entity)` (the type), `FleshMobs.isFleshType(type)` (the
allowlist, usable before tags load), `FleshMobs.TAG`.

| Behavior | Value (config key) | Where |
|---|---|---|
| Effects | as on a player: the type is not undead, so Harming hurts, Healing and Regeneration heal, Poison and Wither damage | nothing needed |
| Smite | +2.5 per level against flesh, as against the undead (`smiteBonusPerLevel`) | `mixin/flesh/SmiteFleshMixin` (`DamageEnchantment.getDamageBonus`, type 1) |
| Smite text | Enchantment Descriptions: "... Zombies and Skeletons, and flesh mobs." | `kubejs/assets/creativeflesh/kubejs/enchantment_text.js` (client script tree, copied into this jar) |
| Fire | damage with `isFire()` (in fire, on fire, lava, hot floor, fireballs) x 3 (`fireMultiplier`) | `mob/FleshMobEvents.onHurt` (LivingHurtEvent, HIGH) |
| Hazard AI | on joining a level: path malus `DAMAGE_FIRE` 16, `DANGER_FIRE` 16, `LAVA` -1 (`malus*`); `AvoidHazardGoal` at priority 0: fire, soul fire, lit campfires, magma or lava within 4 blocks (`hazardScanRadius`, 2 up and down) -> walk up to 8 away (`hazardFleeDistance`) to a spot with none within 2 (`hazardSafeRadius`), speed 1.2; scans every 10 ticks; the Drifter too | `mob/FleshMobEvents.onJoin`, `mob/AvoidHazardGoal` |

**Cutting hits (R30).** The Flesh Pillager's melee is `DamageSource` msgId `creativeflesh.slash` (`mob/FleshSlash`, an
`EntityDamageSource` like `mobAttack`: same damage, scaling and melee flag) through `mixin/flesh/FleshSlashMixin` on
`Mob.doHurtTarget`. The id is in Creative Common's `#creativecommon:cutting` damage tag
(`data/creativecommon/damage_tags/cutting.json`, edited there because a second jar's copy of that path would be lost).
The death message stays "torn apart" (`FthDeathMessageMixin` takes `mob` and `creativeflesh.slash`).

**Entrails (R11, A2: Architects' Palette is required).** The set `entrails`, `entrails_slab`, `entrails_stairs`,
`entrails_vertical_slab` takes Porous Flesh's values:

| Property | Now | Where |
|---|---|---|
| Strength | 0.4 (resistance 0.4) | `kubejs/startup_scripts/changes/block_properties.js` (`Platform.isLoaded('creativeflesh')`) |
| Sounds | Porous Flesh's sound type, read from the block | same |
| Jump factor | 0.5 (honey) | same |
| Map color | Porous Flesh's, copied onto every state at common setup (KubeJS has no setter) | `entrails/Entrails.copyMapColor` (boot line `[creativeflesh] Entrails: Porous Flesh map color on N states`) |
| Slowdown | horizontal motion x0.95 per step (BOP `FleshBlock.stepOn`) | `mixin/entrails/EntrailsStepMixin` (adds `stepOn` to the three Drippy classes; the stairs are vanilla `StairBlock`, which hands it to the Entrails block) |
| Drip | BOP `dripping_blood` in place of dripping water | `mixin/entrails/EntrailsDripMixin` (`DrippyBlock.doParticleEffect`) |
| Walk tier, wall slide | very sticky (out of the spongy pattern), `#creativecompat:wall_slide` | `kubejs/data/creativecompat/kubejs/tags/blocktags.js` (`global.has('creativeflesh')`) |
| Carving, tool | `#minecraft:nether_carver_replaceables` (block); out of `#minecraft:mineable/axe` (all four) | `kubejs/data/creativeworldgen/kubejs/tags/visceral_heap.js` |
| Item Physic | family `organic` (was `produce`; both float) | `tools/item_physics_overrides.csv` -> `kubejs/data/creativecompat/tags/items/physics/family/` |

Worldgen (R12, A7; first guesses, tuned in the eval), all from `tools/gen_visceral_heap.py` into Creative Worldgen's
`packs/biomesoplenty+creativeflesh/`:

| Part | Data | Values |
|---|---|---|
| Vein noise | `data/creativeflesh/worldgen/noise/entrails_vein.json` | firstOctave -6, amplitudes 1.0, 0.5 |
| Floor and ceiling lines | the Heap's surface rule, first in its sequence: `noise_threshold` -0.01 to 0.01, then `stone_depth` floor or ceiling with secondary depth 2 (1 to 3 deep) -> Entrails | |
| Wall lines | `creativeflesh:entrails_wall_veins` (`entrails/EntrailsVeinFeature`): same noise and band; in a column inside the band, every exposed flesh wall block (air beside it) and 1 to 2 behind it -> Entrails; y 1 to 126 | once per chunk |
| Globs | `minecraft:ore`, targets Flesh and Porous Flesh, size 48, `discard_chance_on_air_exposure` 1.0 | 3 per chunk, y 1 to 126 |
| Biome modifier | `data/creativeflesh/forge/biome_modifier/entrails.json` | both features in the Heap, step `underground_ores` |

New chunks only. Recipes (`kubejs/data/creativeworldgen/kubejs/recipes/visceral_heap.js`, already
`// requires: creativeflesh`): Entrails cultivation, Porous Flesh + Flesh Tendons + 250 mB blood -> 2 Entrails, unheated
mixing (R13, A6); Entrails blood, Entrails -> 100 mB blood, heated mixing (R14). Overlap (FTH plan 3.7 table): no
ingredient set holds another's; no loop gains blood. Warping (Rotten Flesh Block -> Entrails) and the set's own recipes
stay.

**For D6** (conversions): the flesh check is `FleshMobs.isFlesh(entity)` or `#creativeflesh:flesh_mobs`; the config class
is `CFConfig` (add a section like `FleshMobs`); the Heap's flesh blocks are `biomesoplenty:flesh`, `porous_flesh` and
now `architects_palette:entrails` (`Entrails.BLOCKS`); the Heap biome is `biomesoplenty:visceral_heap`. Kill hooks:
the kept mobs' `awardKillScore` procedures (`SCP6101ThisEntityKillsAnotherOne`, `InfectedPillagerThisEntityKillsAnotherOne`)
are canceled (section 4), so a death conversion goes on Forge's `LivingDeathEvent` (killer = `source.getEntity()`); the
Flesh Pillager's kills come as msgId `creativeflesh.slash`, the others as `mob`.

## 11. Conversions in the Heap (D6, `#40`)

Plan: [plan_flesh_that_hates.md](plan_flesh_that_hates.md) section 4 (R1, R3, R9, R10; intake 10 to 14, 24). Code in
`conversion/`; config `[conversion]` in `config/creativeflesh-common.toml` (`CFConfig.CONVERSION`). Data-driven lists are
Creative Flesh tags (A1: the plan's `creativeworldgen` namespace is `creativeflesh`).

| Tag | Holds |
|---|---|
| `#creativeflesh:conversion_ground` (block) | BOP Flesh, Porous Flesh and the Entrails set (Entrails is a Heap flesh material since D5, so it counts) |
| `#creativeflesh:flesh_converts/standing` | villager, witch, wandering trader, pillager (4.1) |
| `#creativeflesh:flesh_converts/pillager` | pillager -> Flesh Pillager (both conversions) |
| `#creativeflesh:flesh_converts/humanoid` | R9: player, villager, wandering trader, witch, zombie, husk, drowned, zombie villager, piglin, piglin brute, zombified piglin -> Flesh Humanoid |
| `#creativeflesh:flesh_converts/large`, `/small` | empty overrides: -> Flesh Animal, -> Pincher (R3) |

**Standing conversion (4.1, R10)** (`StandingConversion`, `LivingTickEvent`): every `standCheckTicks` (20, offset by
entity id) a `/standing` mob on the ground on `conversion_ground` in `biomesoplenty:visceral_heap` starts or advances a
timer; at `standConvertTicks` (200) it becomes a Flesh Pillager (`/pillager`) or a Flesh Humanoid and the old mob is
discarded (a villager frees its job site, bed and meeting point first). Off the ground tag or out of the Heap the timer
is dropped; back on flesh it starts at 0. The timer is `creativeflesh.standConvert` in the mob's Forge persistent data
(`ForgeData`), saved with the mob, so a conversion carries over a save and reload. Shake: packet `Converting` to the
mob's trackers at start and stop and on start of tracking; the client keeps a flag in its own copy's persistent data and
`mixin/conversion/client/ConvertingShakeMixin` makes `LivingEntityRenderer.isShaking` true, the curing zombie villager's
shake. FTH's own shake effect is a camera shake for players and is not used.

**Death conversion (4.2, R1, R3, R9)** (`DeathConversion`, `LivingDeathEvent` at LOWEST, skipped when canceled): the
killer `source.getEntity()` is a flesh mob (`FleshMobs.isFlesh`; melee `mob`, the Flesh Pillager's `creativeflesh.slash`,
projectiles by owner), the victim is not a flesh mob, not burning (`isOnFire`) and inside the Heap. Target
(`FleshConversions.targetOf`): `/pillager`, `/humanoid`, `/large`, `/small`, then any `Animal` by hitbox width against
`largeAnimalWidth` (0.9). The death is only recorded; at the end of the server tick the flesh mob spawns at the death
spot and rotation and a non-player victim's body is discarded. By then `die()` has dropped the victim's loot and XP as
usual, so normal drops are kept (only the death animation is cut). Players: never discarded; the death, the respawn and
the Corpse mod's corpse go on untouched, a Flesh Humanoid spawns at the death spot.

**Effect (4.3)** (`FleshConversions.effect`, packet `Effect`, `client/ConversionClient`): one packet to the chunk's
trackers with the old hitbox; red dust (`dustPerBlock` 40 per cubic block, `dustMin` 20, `dustMax` 400) and BOP Flesh
item-break particles that fall with gravity (`chunksPerBlock` 8, `chunksMin` 6, `chunksMax` 80, `chunkScale` 2.0); sound
`flesh_that_hates:block.flesh_block.break` (`sound`, `soundVolume` 1.0). The new mob takes the old one's custom name
(and its visibility) and persistence, is finalized as a `CONVERSION` spawn (so the Humanoid gets a uniform model,
section 4, and the Animal one of its 2) and fires `LivingConversionEvent.Post`. A player's Flesh Humanoid is unnamed.

| Config key | Default | Use |
|---|---|---|
| `standingConversion`, `deathConversion` | true | switches |
| `standConvertTicks` | 200 | 10 s on flesh |
| `standCheckTicks` | 20 | check interval |
| `largeAnimalWidth` | 0.9 | Flesh Animal at or above, Pincher below |
| `dustPerBlock`, `dustMin`, `dustMax` | 40, 20, 400 | red dust |
| `chunksPerBlock`, `chunksMin`, `chunksMax`, `chunkScale` | 8, 6, 80, 2.0 | falling flesh chunks |
| `sound`, `soundVolume` | `flesh_that_hates:block.flesh_block.break`, 1.0 | squelch |

**For D7** (incubators): every server death that does not convert (anywhere, flesh mobs and players included) posts
`conversion/UnconvertedDeathEvent` (a `LivingEvent` with `getSource()`) on the Forge bus after the decision; lifeforce
listens there and filters by the chunk's claimer. Incubator spawns reuse `FleshConversions.spawn(level, typeId, pos,
yRot, xRot, MobSpawnType)` (create, finalize, add; null on failure) and `FleshConversions.effect(level, box)` (the cloud
and squelch over any box); `FleshConversions.inHeap`, `GROUND` and `HEAP` are public. Channel
`creativeflesh:conversion` (`ConversionNet`, messages 1 `Effect`, 2 `Converting`). Config: one nested class per toml
section in `CFConfig` (`FLESH_MOBS`, `CONVERSION`); add `[incubators]` the same way.

## 12. Incubators and lifeforce (D7, `#41`)

Plan: [plan_flesh_that_hates.md](plan_flesh_that_hates.md) section 5 (intake 28 to 44, R5 to R7, A3, A4). Code in
`incubator/`; config `[incubators]` in `config/creativeflesh-common.toml` (`CFConfig.INCUBATORS`). Every number is a
config value (A4 first guesses, tuned in D11).

**State** (`IncubatorData`, a `SavedData` per level, `data/creativeflesh_incubators.dat`): per incubator its UUID,
position, size, LF, LF spent, subs (join order), claimed chunks and spawned mobs (UUID -> LF paid). The chunk -> claimer
and mob -> spawner maps are rebuilt on load, so an incubator in an unloaded chunk keeps its claim and tank (5.11).
Incubators are registered when they join a server level (egg, `/summon`, an incubator spawn, a loaded chunk) and are
made persistent; unknown incubators in an old world register the first time their chunk loads. A killed or discarded
incubator (or one that changes dimension) is removed.

**Claims and subs (5.1, 5.2):** a main claims the free chunks of a square around its own chunk (`smallClaimRadius` 1,
`bigClaimRadius` 2); claims never overlap, so a main next to another gets fewer chunks. An incubator that joins in a
claimed chunk becomes a sub of that chunk's claimer, whatever its size. The first `smallMaxCapacitySubs` 5 (R63; was 2) /
`bigMaxCapacitySubs` 5 subs in join order count. When a main dies the oldest sub becomes the main with its own size's
claim and the dead main's LF up to its capacity (`inheritTank`, a default chosen for D7); the other subs re-defer to
whoever claims their chunk or become mains. A sub that dies leaves its main's list. Only mains hold LF.

| Value | Small main | Big main | Per counted sub |
|---|---|---|---|
| Capacity (`smallCapacity`, `bigCapacity`, `smallSubCapacity`, `bigSubCapacity`) | 200 | 1000 | +100 small, +200 big |
| Passive gain per minute while the main's chunk is loaded (`smallGain`, `bigGain`, `subGain`) | 2 | 6 | +1 |
| Spawned cap, alive mobs of the main and its subs (`smallSpawnCap`, `bigSpawnCap`, `subSpawnCap`) | 4 | 10 | +2 |

**Lifeforce in and out (5.4, A3):** `UnconvertedDeathEvent` (section 11) in a claimed chunk gives the claimer the
victim's max health x `lfPerHealth` 1.0 (a player 20), or for a flesh mob `fleshDeathShare` 0.5 x its pool cost, whoever
spawned it. A spawned mob that is discarded (a despawn) refunds `despawnRefund` 1.0 x what it cost to its spawner's main;
a killed one only drops its record; a Cradle that bursts (marked `creativeflesh.burst`) refunds nothing. LF is capped at
capacity. Out: spawns, summons, promotion; all three add to LF spent.

**Spawning (5.5, 5.6)** (`IncubatorSummons.trySpawn`, `IncubatorSpawning`): every `spawnInterval` 200 ticks each loaded
incubator (a sub draws on its main) tries one spawn when a player is within `playerRange` 64, the group is below its cap
and the main's LF covers the picked mob. Pick: weighted from `pool` (Big Incubators only for big mains,
`bigMainOnly`; no incubator once the main has `smallSubLimit` 5 (R63; was 4) / `bigSubLimit` 10 subs, so a small main grows to 5
counted subs and its sixth incubator is the Big Incubator of a promotion). Spot: a random flesh face (`#creativeflesh:conversion_ground`) within `spawnRadius` 16 and inside
the claim, a floor or a wall, a ceiling too for `ceilingMobs` (the Drifter), with room for the mob on the open side; the
mob starts inside the face and moves out over `emergeTicks` 20 with block particles of the face, no AI, no physics, no
damage (`LivingAttackEvent`); a mob saved mid-way gets its AI back on load (`creativeflesh.emerging` in ForgeData). No
face: vanilla placement on flesh floor (`NaturalSpawner.isSpawnPositionOk`, the mob's spawn rules when
`fallbackSpawnRules`). Every spawn gets the conversion cloud and squelch (`FleshConversions.effect`). Spawned incubators
become subs by joining in the claim and are not counted in the cap. Spawns are `MOB_SUMMONED`.

| Mob | Id | Weight | Cost (LF) |
|---|---|---|---|
| Pincher | `scp_6103` | 20 | 10 |
| Drifter | `scp_6107` | 14 | 15 |
| Flesh Animal | `scp_6102` | 16 | 20 |
| Flesh Humanoid | `scp_6101` | 6 | 25 |
| Snatcher | `scp_6105` | 10 | 30 |
| Scuttler | `scp_6109` | 10 | 40 |
| Herpad | `scp_6108` | 8 | 80 |
| Stretcher | `scp_61011` | 3 | 60 |
| Cradle | `scp_61010` | 3 | 100 |
| Small Incubator | `small_scp_6106` | 2 | 150 |
| Big Incubator (big mains) | `big_scp_6106` | 1 | 600 |
| Flesh Pillager (conversions only) | `infected_pillager` | 0 | 25 (its kill share) |

**Summons** (`mixin/fth/FthPaidSummonsMixin`): the Herpad's Pinchers and the Cradle's burst (Pinchers, Flesh Humanoids,
Drifters, a Flesh Animal) run in `MobAngerProcedure`'s delayed lambdas; every `addFreshEntity` there goes through
`IncubatorSummons.add`: the main claiming the spawn's chunk pays the mob's pool cost and records it as its spawn; too
little LF, nothing spawns; outside any claim nothing spawns (`summonsOutsideClaims` false). The Cradle still bursts.
The selector is a regex (`/^lambda\$execute\$\d+$/`, 82 methods, 74 spawn calls, 6 Cradle discards).

**Natural spawns (R5):** `LivingSpawnEvent.CheckSpawn` denies `NATURAL` and `CHUNK_GENERATION` spawns of flesh mobs in
claimed chunks. Natural flesh spawns are off since D2; this is the hook D10's natural pool runs through.

**Buffs (5.7):** every `buffInterval` 40 ticks a loaded main gives flesh mobs within `smallBuffRadius` 16 /
`bigBuffRadius` 32 Strength I / II, Regeneration I / I and Resistance none / I for `buffDuration` 60 ticks (ambient, no
particles).

**Promotion (5.8):** a loaded small main with LF at `promoteFill` 0.9 of capacity or more, `smallMaxCapacitySubs` counted
subs and `promoteSpent` 2000 LF spent pays `promoteCost` 500 and spawns a floating Big Incubator in its claim (R63;
D7 had 300 while a full small tank was 400; with 5 counted subs the tank is 700 and the fill needs 630). It becomes
the main (5 x 5 of free chunks, the old LF minus the cost, the LF spent carried); the old main is its first sub, the old
subs follow. No growth with time.

**Floating (5.10, R6):** a Big Incubator has no gravity from its first join (blocks still collide; knockback resistance
1000 kept). Spawned or promoted ones take an open column over flesh floor, `hoverMin` 1 to `hoverMax` 3 blocks up, with
`wallClearance` 3 blocks of air on the sides; an egg one keeps its spot. Each time its chunk loads from disk it drifts by
up to `nudge` 1 block, only into free space and keeping at least `hoverMin` over the floor. The plan's nudge on unload
too is not possible (the chunk is saved before the entity leaves), so it is one nudge per unload and load.

**Particles (5.9, R7)** (`IncubatorParticles`, server-sent): every incubator a heartbeat of red dust at the sac every
`pulseInterval` 40 ticks (a weaker second beat 6 ticks later) and at `dripChance` 0.25 a Biomes O' Plenty blood drip
under it; big ones also a blood drip every `bigDripInterval` 10 ticks under the mass with a falling BOP Flesh chunk at
`bigChunkChance` 0.3; mains also a ring of dark-red dust circling at mid height (`ringInterval` 4, `ringPoints` 2).

**Test command:** `/cflesh incubators` (op 2) prints one `cflesh incubator id=... size=... role=main|sub lf=...
capacity=... spent=... subs=... counted=... spawned=... cap=... claim=... pos=x,y,z main=...` line per incubator of the
level; `/cflesh incubator lf <value>` and `/cflesh incubator spent <value>` set the tank and LF spent of the main
claiming the source's chunk.

**Load-time guard:** `tools/mixin_audit.py` (check_all `mixin_audit`) reads every mixin of the mod, picks its target
methods as Mixin 0.8 does (name-only first overload, `name*`, descriptors, regex) and counts INVOKE and FIELD targets in
the real jars' bytecode. Headless logic test: `tools/test_incubators.sh` (claims, subs, tank, promotion, a main's death,
save and load).

| Config key | Default | Use |
|---|---|---|
| `enabled` | true | the whole system |
| `smallClaimRadius`, `bigClaimRadius` | 1, 2 | claim squares |
| `smallMaxCapacitySubs`, `bigMaxCapacitySubs` | 5, 5 | counted subs |
| `smallSubLimit`, `bigSubLimit` | 5, 10 | no incubator spawns past this many subs |
| `lfPerHealth`, `fleshDeathShare`, `despawnRefund`, `inheritTank` | 1.0, 0.5, 1.0, true | LF in and refunds |
| `spawnInterval`, `playerRange`, `spawnRadius`, `placementTries`, `emergeTicks`, `fallbackSpawnRules` | 200, 64, 16, 24, 20, true | spawning |
| `pool`, `bigMainOnly`, `ceilingMobs`, `summonsOutsideClaims` | the table above, Big Incubator, Drifter, false | pool and summons |
| `small*` / `big*` `BuffRadius`, `Strength`, `Regeneration`, `Resistance`; `buffInterval`, `buffDuration` | 16 / 32, 1 / 2, 1 / 1, 0 / 1; 40, 60 | buffs |
| `promoteFill`, `promoteSpent`, `promoteCost` | 0.9, 2000, 500 | promotion |
| `particles`, `pulseInterval`, `pulseCount`, `dripChance`, `bigDripInterval`, `bigChunkChance`, `ringInterval`, `ringPoints` | true, 40, 12, 0.25, 10, 0.3, 4, 2 | particles |
| `hoverMin`, `hoverMax`, `wallClearance`, `nudge` | 1, 3, 3, 1.0 | floating |

## 13. Tests

| ID | Check | Row |
|---|---|---|
| FTH-54 | Without Creative Flesh: no Heap, no flesh recipes, no Heap tags, BOP items hidden (R64), no log errors, Tendon Whip unchanged | SQ-FTH-54, CQ-FTH-54 |
| FTH-55 | With Creative Flesh: loads, Heap pack on, Heap locates; client boots | SQ-FTH-55, CQ-FTH-55 |
| FTH-55b | Flesh That Hates and Biomancy missing: FML names both | SQ-FTH-55b |
| FTH-32 | Registry, tags and recipes without the left-out content; JEI shows none | SQ-FTH-32, CQ-FTH-32 |
| FTH-33 | No "SCP", "610" or "Infected" in names, eggs, subtitles; flesh mob death message | SQ-FTH-33, CQ-FTH-32 |
| FTH-34 | No griefing: Big Incubator spawn, incubator and Snatcher block conversion; no incubator growth | SQ-FTH-34, SQ-FTH-34b |
| FTH-38 | Flesh Humanoid models 25 % each on both spawn paths | SQ-FTH-38 |
| FTH-56 | Slicing: Flesh 4, Porous Flesh 2 on the cutting board and saw | SQ-FTH-56 |
| FTH-57 | Slice food values and cooking | SQ-FTH-57 |
| FTH-58 | Murmur drops Elastic Fibers; whip from Flesh Tendons and any claw | SQ-FTH-58 |
| FTH-60 | Flesh Bits merged: recipes, tags, raw meats; Cradle tribute | SQ-FTH-60, CQ-FTH-56 |
| FTH-61 | Decomposer yields as the table | SQ-FTH-61, CQ-FTH-56 |
| FTH-62 | Sinew merged, Elastic Tendon hidden; recolors, hidden items in JEI and tabs | SQ-FTH-62, CQ-FTH-56 |
| FTH-63 | Harvesting names, enchanting table (Uncommon), items, Silk Touch, JEED text | CQ-FTH-63 |
| FTH-64 | Harvesting drops per the matrix; bone rolls; no parts without Harvesting or from flesh mobs; the sickle as level I | SQ-FTH-64, SQ-FTH-64b to SQ-FTH-64e |
| FTH-27 | Flesh mob tag and type on the 12 mobs | SQ-FTH-27 |
| FTH-28 | Effects as on a player | SQ-FTH-28 |
| FTH-29 | Smite V +12.5 against a flesh mob; Smite text | SQ-FTH-29, CQ-FTH-50 |
| FTH-30 | Fire x3, no extra burn, no incubator explosion | SQ-FTH-30 |
| FTH-31 | Hazard AI around lava | SQ-FTH-31 |
| FTH-59 | Flesh mob loot per flesh_loot.csv, Looting and Harvesting counts, no flesh blocks | SQ-FTH-59 |
| FTH-50 | Entrails tags, walk tier, tool; feel, sounds, drip, map color | SQ-FTH-50, CQ-FTH-50 |
| FTH-51, -52 | Entrails veins and globs in the Heap | SQ-FTH-51, CQ-FTH-50 |
| FTH-53 | Entrails recipes | SQ-FTH-53 |
| FTH-35 | Standing conversion: villager, witch, pillager on flesh in the Heap; netherrack; stepping off restarts; shake and cloud | SQ-FTH-35, CQ-FTH-35 |
| FTH-36 | Death conversion: Pincher kills of a villager, zombified piglin, husk, cow, chicken in the Heap; no conversion outside it or by a player | SQ-FTH-36 |
| FTH-37 | Player death: corpse with the items and a Flesh Humanoid | SQ-FTH-37 |
| FTH-39 | Claims and subs: one main, 5 counted subs, 1 uncounted, capacity 700; a neighbor main takes only free chunks | SQ-FTH-39 |
| FTH-40 | Persistence: claims, tanks and subs over a restart | SQ-FTH-40 |
| FTH-41 | Lifeforce: a zombified piglin gives 20, a flesh mob half its cost; a despawn refunds the spawner | SQ-FTH-41 |
| FTH-42 | Spawning: mobs emerge from flesh in the claim, under the cap, each debits its cost; Herpad summons paid | SQ-FTH-42 |
| FTH-43 | Buffs: Strength I and Regeneration I at 10 blocks from a small main, nothing at 20 | SQ-FTH-43 |
| FTH-44 | Promotion: a small main with 5 counted subs, 630 LF and 2000 spent pays 500; a floating Big Incubator becomes main, claim 5 x 5, the small one its sub | SQ-FTH-44 |
| FTH-45 | Floating: hovers 1 to 3 blocks up, no gravity, nudge at most 1 block per load, never into blocks | SQ-FTH-45 |
| FTH-46 | Particles: pulse and drips on all, chunk drips on big ones, the ring only on mains; emerging looks | CQ-FTH-46 |

- SQ-FTH-59 FAIL 2026-12-01 (r1130w2): scp_6105 (Snatcher) `cdevtest kill n=20` killed 0, no drops; the other 14 kill lines killed 20 (TODO `mod-integration #39`)
