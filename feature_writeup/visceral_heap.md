# Visceral Heap (Biomes O' Plenty, one biome)

Test prefix: `VH-` (scratch rows `SQ-VH-`, `CQ-VH-`). TODO: `worldgen/biomes #10`. Plan and decisions:
[plan_visceral_heap.md](old_plans_need_execute/plan_visceral_heap.md). Bundle: [creative_worldgen.md](creative_worldgen.md).

Status: BUILT and installed 2026-11-09. Never booted; every live check is queued.

Since 2026-11-29 the Heap is Creative Flesh's switch ([creative_flesh.md](creative_flesh.md) 1, plan_creative_flesh.md A3):
without `creativeflesh` the BOP containment stays, but the Heap leaves the Nether layout and its surface rule, biome tags,
recipes, Ancient Remains, walk tiers and axe, climbable and carver tags are off, and the BOP items are hidden from JEI,
the creative tabs and the creative search (R64, 2026-11-29; still registered). The rows below run on the full pack,
which has Creative Flesh.

## 0. At a glance

## 1. What it is

The Biomes O' Plenty Visceral Heap generates in the Nether from the unmodified BOP jar. No other BOP block, item, biome,
feature or recipe exists. TerraBlender is not installed; an empty mod with its id satisfies BOP's dependency.

## 2. Parts

| Part | Where |
|---|---|
| BOP jar | `mods/`, and `development/creativeCommon/libs` to compile |
| TerraBlender stub | Worldgen member `members/terrablenderstub`, id `terrablender`, version 2.0.1.128 |
| Registry and file allowlists | `visceralheap/HeapAllowlist`, `visceralheap/HeapPackResources` |
| Containment mixins | `mixin/visceralheap/`, gated on BOP 17.1.2.544 exactly in `WorldgenMixinPlugin` |
| Biome and worldgen tags, surface rule | `packs/biomesoplenty+creativeflesh/`, on only while BOP and Creative Flesh are loaded |
| Surface rule generator | `tools/gen_visceral_heap.py`, input `vanilla_nether_noise_settings.json` |
| Placement | Sixth entry of `VANILLA_NETHER` in `tools/gen_biome_config.py`, ``target_pct` per Nether biome in `biome_config.json` (section 4) |
| Axe, climbable and carver tags | `kubejs/data/creativeworldgen/kubejs/tags/visceral_heap.js` (`// requires: creativeflesh`), ids in `block_dict.js` |
| Hidden without Creative Flesh (R64) | `kubejs_startup/creativeworldgen/visceral_heap_items.js` (JEI, tags), `visceralheap/HeapHiddenItems` + `mixin/visceralheap/HeapItemsTabMixin` (creative tabs) |
| Recipes (crush, blood, cultivation) | `kubejs/data/creativeworldgen/kubejs/recipes/visceral_heap.js`; ids in `item_dict.js` / `fluid_dict.js`; result pools from Creative Engineering (`fan/ResultPools`, [engineering.md](engineering.md)) |

A newer BOP jar fails the version gate, so the mixins are skipped with one warning and BOP then needs real TerraBlender. Bump
the range in `WorldgenMixinPlugin` only after rechecking the targets, row 9 above all.

## 3. Differences from the plan, found while building

- **Stub loader.** The plan preferred `lowcodefml`. The stub uses `javafml` with an empty `@Mod` class, the plan's fallback,
  because the language provider's version check could not be confirmed without a boot.
- **Creative tab (dropped 2026-11-09).** The pack does not use BOP's tab, so no mixin touches its icon.
- **Tendon height.** BOP's end point is `start.offset(dx, start.getY(), dz)`, so its Y is twice the start's, and a solid end
  column does not stop the tendon. The redirect keeps BOP's Y argument and moves only X and Z. The sideways walk is unchanged.
- **Music.** The Heap's sound event has five tracks, not one; all five stay visible. `sounds.json` is served with only that
  event, so BOP's other sounds log no missing-file warnings.
- **Tuner skip.** "Skip biomes that are not registered" would remove every data pack biome (Terralith's are in no static
  registry at that point). `BiomeLayoutTuner` skips only `OPTIONAL_NAMESPACES` (`biomesoplenty`) while that mod is absent, and
  the layout cache key includes the absent list.

## 4. Nether shares

Owner targets 2026-11-09, set as `target_pct` in `biome_config.json`: Heap 5 %, Nether Wastes 30 %, Soul Sand Valley 20 %,
Crimson Forest 15 %, Warped Forest 15 %, Basalt Deltas 15 %. NOT yet solved: the targets were written after the offline
solve below, which used the old multipliers (Heap 6 %, Wastes 47.1 %, Soul Sand 18.1 %, Crimson 14.0 %, Basalt 10.6 %,
Warped 4.3 %). The jar installed 23:14 has the tab mixin removed and these targets. Wastes at 30 % and Warped at 15 % may
hit the solver's penalty range (offset 0.6) and note as unreachable; SQ-VH-05 records the real result.

## 5. Tests

**Run r1111 (2026-11-12):** SQ-VH-01 to -05, -07 to -09, -12 PASS; -06 batch fault (bedrock at 0 and 127 confirmed, floor/ceiling needs a per-column probe); -10 RECORD (a real TerraBlender 2.0.1.166 jar wins over the nested stub and boots; Quark then registers its own Overworld region); -11 not run. Heap result 5.0 % (target 5). Verdicts `perf/runs/r1111/verdicts/bw.md`, `vh10.md`, `wc.md`.
**Run r1112 (2026-11-12):** SQ-VH-06 PASS with an owner look: per-surface probe `zq_heapcol.js` inside the Heap: flesh is the top floor (61.7 %) and ceiling (65 %) block, porous flesh +4 %, netherrack 10 % / 16 %, Better Fortresses bricks the rest; bedrock at 0 and 127 ([scratch_run_2026-11-12.md](testing/scratch_run_2026-11-12.md) 8; TODO `largecontent/mod-additions #73` (8)).

**Run r1115 (2026-11-15, [scratch_run_2026-11-15.md](testing/scratch_run_2026-11-15.md) 8):** SQ-VH-06 PASS (all-flesh interior: netherrack 0 of 142461 in Heap cells, 945 only in border cells; bedrock at 0 and 127), -06b PASS (cave air in the Heap, flesh in `nether_carver_replaceables`), -06c PASS with a finding: Heap features spill up to 12 blocks into a neighboring warped forest (2212 flesh blocks; surface rule fine; owner TODO); -11 RECORD (`locate biome` answers on the mods/ jars; the 1.2.02 fixture never generated the Nether).

| ID | Check | Row |
|---|---|---|
| VH-01 | Server boot: no mixin errors or bad `biomesoplenty` tags | SQ-VH-01 |
| VH-01c | Client boot to the main menu | CQ-VH-01 |
| VH-02 | Registries hold exactly the allowlist | SQ-VH-02 |
| VH-03 | Stub loaded, no TerraBlender or region classes | SQ-VH-03 |
| VH-04 | `/locate biome` finds the Heap | SQ-VH-04 |
| VH-05 | `/dumpclimate` share near the target | SQ-VH-05 |
| VH-06 | All flesh, no netherrack (cave walls included), bedrock intact | SQ-VH-06 |
| VH-06b | Caves still carve inside the Heap | SQ-VH-06b |
| VH-06c | Neighboring Nether biomes unchanged | SQ-VH-06c |
| VH-07 | Features generate over many chunks, no exception | SQ-VH-07 |
| VH-08 | Textures, blood, particles, music | CQ-VH-02 |
| VH-09 | Vanilla `is_nether` intact, flesh drops, axe speed | SQ-VH-08 |
| VH-10 | Fortresses and bastions place; Blueprint wrapper clean | SQ-VH-09 |
| VH-11 | Real TerraBlender beside the stub | SQ-VH-10 |
| VH-12 | Existing save: does the Heap appear in new chunks | SQ-VH-11 |
| VH-13 | Worldgen without BOP | SQ-VH-12 |
| VH-14 | Tendons whole, inside the Heap | CQ-VH-03 |
| VH-15 | Flesh walk speeds, porous flesh honey jump ([blockrunner.md](blockrunner.md) BR-57) | CQ-VH-04 |
| VH-16 | Tendons and strand climbable, strand standable | CQ-FLR-01 |
| VH-17 | Flesh and porous flesh crush totals per pool (EN-22) | SQ-FLR-02, -03 |
| VH-18 | JEI crushing and milling pool slots (EN-23) | CQ-FLR-02 |
| VH-19 | Pus bubble 25 % slimeball, hair 50 % string | SQ-FLR-04 |
| VH-20 | Blood mixes and both cultivation recipes, all three oils | SQ-FLR-05 |
| VH-21 | Eyebulb drop places | CQ-FLR-03 |
| VH-22 | Bone teeth on flesh floors and ceilings | SQ-VH-22 |

## 6. Still to do

All flesh (2026-11-14, owner; [plan_bugfix_1114.md](old_plans_need_execute/plan_bugfix_1114.md) 6.4, was TODO `#73` item 8): BUILT, Creative
Worldgen installed, untested. r1112 found netherrack on 10 % of floors and 16 % of ceilings and in every cave wall, because
the rule set only the top layer. The Heap rule now ends with an unconditional flesh rule and sits ahead of vanilla's
netherrack band under the roof, so every netherrack position of the Heap is flesh at any depth (`tools/gen_visceral_heap.py`).
Flesh and porous flesh joined `#minecraft:nether_carver_replaceables` (`tags/visceral_heap.js`) so the carvers still cut
caves. Flesh is not in `#minecraft:base_stone_nether`, so quartz, gold, ancient debris, magma, blackstone and gravel
blobs no longer place inside the Heap (owner default). Structure bricks stay. New chunks only. Tests SQ-VH-06 (rewritten),
-06b, -06c, CQ-VH-02.

Needs the game: `/dumpall`, `/cdevgen run all dumps`, `/dumpclimate` (plan section 7 step 4), then the biome list readers
`gen_spawn_table.py`, `gen_weather_table.py`, `gen_structure_groups.py`, `structure_biome_coverage.py` and the
`integration-report` skill for the kept blocks (step 5).

Walk speed (2026-11-10, owner): flesh is in BlockRunner's spongy tier (0.60), porous flesh in very sticky (0.45) with
honey's jump factor 0.5 instead of slime's feel ([blockrunner.md](blockrunner.md) 3.5). 

Recipes (2026-11-10, [plan_flesh_recipes.md](old_plans_need_execute/plan_flesh_recipes.md), TODO `worldgen/biomes #11`): BUILT.
Crushing wheels and millstone turn flesh and porous flesh into drops from four pools (meat, bone,
eye, misc; plan section 3) through Create result pools; pus bubble gives a slimeball at 25 %, hair string at 50 %.
Heated mixing renders flesh (250 mB blood, bone at 25 %), porous flesh (500 mB) and tendons (250 mB). Cultivation:
2 porous + 2 flesh + 1000 mB of any `#forge:plantoil` gives 2 porous + 3 flesh; 2 tendons + 1 flesh + 250 mB blood gives
1 porous flesh. Tendons and the strand are climbable (not villager ladders). Item physics for the Heap items stays
deferred (plan section 6).

Bone recipes (2026-11-22, [plan_easy_fixes_1122.md](old_plans_need_execute/plan_easy_fixes_1122.md) D2, TODO `worldgen/biomes #15`):
`recipes/broken_bones.js` (`// requires: philipsruins`). Millstone, crushing wheels and the IE Crusher: Broken Bone -> 2 bone
meal, Bone Chunk -> 1; crushing wheels and the Crusher add 1 bone meal at 25 %. Mechanical Press: bone -> Broken Bone. No
other mod presses bones (jar scan 2026-11-22); a pressed bone gives at most 2.25 bone meal against 3 (Millstone) or 6 (Crusher)
whole, so no loop. Test SQ-VH-13.

Entrails (2026-11-29, Creative Flesh D5, TODO `mod-integration #39`; [creative_flesh.md](creative_flesh.md) 10): Architects'
Palette Entrails are a Heap material with Creative Flesh. Thin lines on floors and ceilings (a noise band first in the
Heap's surface rule) and on cave walls (Creative Flesh's `entrails_wall_veins` feature, same noise), globs inside flesh
(ore feature, never touching air); all generated by `tools/gen_visceral_heap.py` into `packs/biomesoplenty+creativeflesh/`.
The set takes Porous Flesh's properties; recipes: Porous Flesh + Flesh Tendons + 250 mB blood -> 2 Entrails, heated
Entrails -> 100 mB blood. SQ-VH-06 counts Entrails as a Heap block. Tests SQ-FTH-50, -51, -53, CQ-FTH-50.

Flesh That Hates (2026-11-25, report only, TODO `mod-integration #30`): its blocks and SCP-610 mobs are planned for the
Heap only, with every spread path off; Heap features, spawns and the BOP flesh overlap in
[flesh_that_hates.md](flesh_that_hates.md).

## 7. Owner notes (scratchpad 2026-11-13)

Executed (section 6, TODO `worldgen/biomes #11`): crush pools, cultivation, blood rendering, spongy and very sticky walk tiers. Plan changes: oil cultivation gives 2 porous + 3 flesh; pus bubble and hair give slimeball and string, no organic waste.

Bone teeth (2026-12-16, `mod-integration #195`): Creative Worldgen's feature `creativeworldgen:heap_teeth`
(`visceralheap/HeapTeethFeature.java`, data in `packs/biomesoplenty+creativeflesh/data/creativeworldgen/`) puts pillars of
bone blocks on the Heap's floors and ceilings: 60 % sharp (tapered, leaning a little), 40 % round (even width, rounded
end), 4 to 12 blocks long, up to 5 tries a chunk. They start on flesh or porous flesh, fill only air and leave 3 blocks
open in front of the tip. New chunks only.

Open: eyebulb animation slower, held at the still frame, offset per placement (`#13`); do porous flesh and tendons grow tendons (`#14`); broken bone and bone chunk pressing, milling and crushing (`#15`); Slice & Dice heated mixing for meat cultures (`food/types-and-tuning #28`).
