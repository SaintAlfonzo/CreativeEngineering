# Creative Flesh: plan (2026-11-29)

<!-- generated:status_index begin open_work sha1=e17f5d671ccc -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 4 open TODO rows (Planned 3, Pinned 1), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `mod-integration #47` | Planned | S C | Creative Flesh mod: requires Creative Worldgen, Biomes O' Plenty, Flesh That Hates and Biomancy; the Visceral Heap and flesh features turn on only with it |
| `mod-integration #48` | Planned | S C | Flesh Slice and Cooked Flesh Slice: names, food values, cutting Flesh into 4 and Porous Flesh into 2 on the cutting board and saw |
| `mod-integration #49` | Planned | S C | With Creative Flesh, Biomancy Elastic Fibers replace Elastic Tendon: Tendon Whip, Murmur drop, tendon hidden |
| `mod-integration #50` | Pinned | S C | Biomancy engineering integration when Creative Engineering is installed |
<!-- generated:status_index end open_work -->

Owner notes of 2026-11-29 (chat) turned into a plan. Nothing built; the owner reviews the loot table (section 5) before
any code. This plan sits on top of [plan_flesh_that_hates.md](plan_flesh_that_hates.md) (flesh mobs, conversions,
incubators, Entrails) and replaces it where they differ (section 9). Investigation:
[flesh_that_hates.md](flesh_that_hates.md). Biomancy sheet:
[flesh_that_hates/biomancy_components.md](flesh_that_hates/biomancy_components.md). Test prefix `FTH-` (FTH-54 onward).

Short names: **CF** Creative Flesh, **FTH** Flesh That Hates, **BOP** Biomes O' Plenty, **CE** Creative Engineering,
**Heap** the Visceral Heap.

## 1. Intake (owner's words, split)

| # | Item (owner's words) | Class | Notes, premise checks |
|---|---|---|---|
| 1 | "define the loot tables for some flesh that hates mobs" | open -> review | Proposal in section 5; the owner edits it |
| 2 | "define some of the loot items behavior" | open -> ruled | Flesh Slice, Cooked Flesh Slice (R5), Elastic Fibers (R4); other drops keep upstream behavior |
| 3 | "fth flesh item should be renamed to flesh slices, and cooked flesh to cooked flesh slab" | clear, amended | Names ruled "Flesh Slice" and "Cooked Flesh Slice" (R5). Ids `flesh_that_hates:flesh` and `cooked_flesh` stay |
| 4 | "flesh block can slice into 4 flesh slices and porus flesh into 2" | clear | BOP `flesh` and `porous_flesh`; tools R6. No recipe turns slices back into blocks, so no loop with [plan_flesh_recipes.md](plan_flesh_recipes.md) |
| 5 | "elastic tendon should be replaced by elastic fiber" | open -> ruled | R4. The tendon's only use is the Tendon Whip, its only source the Murmur (plan_flesh_that_hates.md 7.1) |
| 6 | "the rest of the flesh features should be enabled when the 'creative flesh' mod is loaded" | clear | Premise: the Heap generates today whenever BOP loads (Creative Worldgen, `packs/biomesoplenty/`). It moves behind CF. Its changelog bullets are still unreleased (`unreleased.md`, Visceral Heap family), so no released world has it |
| 7 | "creative flesh requires worldgen" | clear | Mandatory dependency on `creativeworldgen` |
| 8 | "worldgen hold the bop sub/src mod and enables some of its features (cobwebs, large lily pads, etc marked elsewhere)" | open -> ruled | R7; marks found in rows `biomes #17`, `wild-flowers #1`, `mob-and-block-tweaks #2`, [plan_passthrough.md](plan_passthrough.md) (hanging cobweb is `vine` tier). Premise in section 7 |
| 9 | "creative flesh enables the flesh biome generation, entrails veins" | clear | Heap biome and surface rule; Entrails as planned (plan_flesh_that_hates.md 3.7) |
| 10 | "includes fth and its tweaks" | open -> ruled | R1: required dependencies, after the license check (section 8) |
| 11 | "adds biomancy and its engineering integration if creative engineering is installed" | open -> pinned | Biomancy comes with CF (R1); the integration itself is pinned (R8) |
| 12 | "fth mobs should drop flesh, tendons, hair, and pus bubbles" | open, conflict -> ruled | R2, R3; replaces plan_flesh_that_hates.md R2 and the 3.6 proposal |
| 13 | "plus the biomancy items (tbd on merges/uses)" | clear (source), open (which, merges) | Source route R9; per-mob parts in the section 5 proposal; merges in section 6 |
| 14 | "all tuned by mob type" | clear | One entity loot table per mob (section 5) |
| 15 | "id like the obtaining methods and use for every biomancy mob loot and component" | clear | Done: [biomancy_components.md](flesh_that_hates/biomancy_components.md) |

## 2. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | "examine the licenses to determine if both can be shipped under creative flesh" | open | FTH and Biomancy are required dependencies of CF: untouched jars from their official pages, neither nested | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R2 | Which item the mobs' "flesh" is | open | Flesh Slice | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R3 | Tendons; "no flesh block, porus flesh block, or entrails blocks" | conflict | Mobs drop BOP Flesh Tendons; they drop no Flesh, Porous Flesh or Entrails block | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R4 | Elastic Tendon swap | open | With CF: the Tendon Whip takes Elastic Fibers, the Murmur drops Elastic Fibers in place of the tendon, Elastic Tendon is hidden. Without CF: unchanged | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R5 | "items should be flesh slice and cooked flesh slice. flesh slice should have values like rotten flesh, and cooked flesh slice should have the typical hunger boost but no saturation boost" | clear | Names and values in section 4 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R6 | Slicing tools | open | Farmer's Delight cutting board with a knife, and the Create mechanical saw | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R7 | BOP extras in Creative Worldgen | open | Webs in infested caves, large lily pads, lotus and swamp flowers | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R8 | Biomancy's engineering integration | open | Pinned for later | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R9 | Biomancy mob parts from FTH mobs | open | Each mob's loot table drops parts normally; Despoil adds extra rolls through Biomancy's entity tags | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R10 | What to build first | open | Nothing yet: plan and proposed loot table for the owner's review | 2026-11-29 | AskUserQuestion 2026-11-29 |

Agent defaults, unconfirmed:

| # | Default |
|---|---|
| A1 | Mod id `creativeflesh`, folder `development/creativeFlesh`, GPL-3.0-only; new data ids use `creativeflesh` |
| A2 | CF also requires BOP and Architects Palette (Heap, Entrails); Alex's Mobs and CE stay optional |
| A3 | BOP containment (registry and file allowlist) stays in Creative Worldgen; Heap entries, biome, surface rule and flesh recipes switch on only when `creativeflesh` loads. FTH and Biomancy mixins and data live in CF (plan_flesh_that_hates.md named Creative Worldgen as the code home) |
| A4 | Raw Flesh Slice keeps rotten flesh's Hunger effect (80 %, 30 s); the cooked slice has no effect |
| A5 | Cooked Flesh Slice is 8 hunger (as Steak); 1 slice cooks to 1 in furnace, smoker and campfire |
| A6 | The Murmur's Elastic Fibers keep the tendon's count (0 to 2, Looting +1); the whip keeps 2 |
| A7 | Biomancy villager and trader trades and cat gifts off (report B9, still open) |

## 3. Mods

| Mod | Needs | Turns on |
|---|---|---|
| Creative Worldgen (alone) | as today; BOP optional | BOP extras (section 7). No Heap |
| Creative Flesh | Creative Worldgen, BOP, FTH, Biomancy (GeckoLib), Architects Palette (A2) | Heap generation and blocks, flesh recipes, Entrails veins and globs, FTH and its tweaks, Biomancy and its Heap containment, Flesh Slices, the tendon swap |
| with CE | CF and CE | Biomancy engineering integration (pinned, R8) |

Already built in Creative Worldgen and moving behind CF: the Heap ([visceral_heap.md](visceral_heap.md)), the flesh
recipes ([plan_flesh_recipes.md](plan_flesh_recipes.md)), the Heap's Ancient Remains and the flesh walk tiers.

## 4. Flesh items

| Item | Id | Hunger / saturation modifier | Effect | Food type | Obtained | Use |
|---|---|---|---|---|---|---|
| Flesh Slice | `flesh_that_hates:flesh` | 4 / 0.1 (Rotten Flesh) | Hunger 0:30 at 80 % (A4); no infection | raw meat, sliced | Mob drops; Flesh -> 4, Porous Flesh -> 2 (cutting board, saw) | Eaten; cooked |
| Cooked Flesh Slice | `flesh_that_hates:cooked_flesh` | 8 / 0.1 (A5) | none | cooked meat, sliced | Cooking a Flesh Slice | Eaten |

- Values override the food type medians ([food.md](food.md) 2.1); rows go through the food tuning data.
- One Flesh block gives 32 cooked hunger. It is the same block the farm in
  [plan_flesh_recipes.md](plan_flesh_recipes.md) makes (+1 Flesh per 1000 mB plant oil), so check the farm's yield in
  the eval. Crushing a Flesh block gives about 2.25 items.
- Open: whether Flesh Slice joins `#biomancy:raw_meats` (Biomancy machines and cradle tribute) and whether it can be
  canned.

## 5. Loot tables (proposal for review)

Entity loot tables `flesh_that_hates:entities/<id>`, player kill, Looting +1 per level on the upper count of every
counted drop. A percentage is the chance of one item. Edit any cell. Parts also roll through Despoil (R9), by the same
columns (a mob with a Claw cell goes in `#biomancy:sharp_claw`, and so on).

| Mob (hp) | Flesh Slice | Flesh Tendons | Hair | Pus Bubble | Biomancy |
|---|---|---|---|---|---|
| Pincher (15) | 0-1 | | | | Sharp Claw 25 %, Sinew 10 % |
| Drifter (20) | 0-1 | | | 25 % | Volatile Gland 10 % |
| Flesh Humanoid (20) | 0-2 | | 0-1 | | Sinew 25 %, Bile Gland 10 % |
| Flesh Pillager (20) | 0-2 | 10 % | 0-1 | | Sinew 25 %, Bile Gland 10 % |
| Flesh Animal (20) | 1-3 | | 0-1 | | Sinew 25 %, Sharp Fang 15 % |
| Snatcher (15) | 0-1 | 0-2 | | | Sinew 40 % |
| Scuttler (30) | 0-2 | 0-1 | | | Sharp Claw 40 %, Bone Marrow 10 % |
| Herpad (50) | 1-3 | | | 0-2 | Toxin Gland 25 %, Bile Gland 25 % |
| Stretcher (40) | 1-3 | 1-3 | | | Sinew 50 %, Bone Marrow 20 % |
| Cradle (30) | 1-3 | | | 0-2 | Bile Gland 30 %, Living Flesh 15 % |
| Small Incubator (40) | 1-2 | | 0-1 | 1-2 | Living Flesh 25 %, Volatile Gland 15 % |
| Big Incubator (100) | 3-6 | 1-3 | 0-2 | 2-4 | Living Flesh 1-2, Volatile Gland 40 % |

Not in any table: Withered Bone Marrow (stays with Wither Skeletons), Bloomberry (Primal Bloom), the processed
components (Decomposer outputs).

Why it matters: upstream, Living Flesh comes only from Biomancy's blobs, and the Decomposer, Bio-Forge and every later
machine need it. The three rows that drop it open Biomancy without building a Primordial Cradle.

## 6. Biomancy: merges and uses (open)

Full sources and uses: [biomancy_components.md](flesh_that_hates/biomancy_components.md). Overlaps the sheet shows:

| Biomancy | Pack twin | Today | Question |
|---|---|---|---|
| Flesh Bits (30 decomposer sources; 36 Bio-Forge recipes) | Flesh Slice | separate | Merge, convert by cutting, or keep apart |
| Elastic Fibers (31 sources; 4-8 from one Flesh Tendons) | Elastic Tendon | swapped (R4) | none |
| Sharp Fang, Sharp Claw (tags already take Dropbear Claw and Bone Serpent Tooth) | Alex's Mobs drops | shared tags | More mob drops in the tags |
| Sinew | Flesh Tendons | separate | Whether Sinew stays a distinct mob drop |
| Biotic Matter | compost items | composts at 25 % | Pack compost groups |
| Toxin Extract, Withering Ooze | pack potion ingredients | brewing stand recipes | Fold into the pack's potion mixers or leave |
| Bile, Nutrients, Nutrient Paste | none | machine fuel | Fluids for the engineering integration (R8) |
| Volatile Gland | Gunpowder | 4 gunpowder trade (off, A7) | A crafting route or none |
| Butcher, cleric, trader sales of parts | mob drops | on upstream | A7 |

## 7. BOP extras in Creative Worldgen (no CF needed)

| Feature | In the installed jar (17.1.2.544) | Row | Open |
|---|---|---|---|
| Webs in infested caves (`terralith:cave/infested_caves` exists) | `webbing`, `spider_egg`, `stringy_cobweb`, `hanging_cobweb`, `hanging_cobweb_strand` | `biomes #17`, `mob-and-block-tweaks #2` | Which of the five, densities; what Spider Egg does when broken |
| Large lily pads | **no such block** (premise false) | `wild-flowers #1` | Source: another version's art through the port route, another mod, or drop |
| Lotus | **no such block** (premise false) | `wild-flowers #1` | Same |
| Swamp flowers, "a pink flower in swamp" | `wilted_lily`, `pink_hibiscus`, `pink_daffodil`, `orange_cosmos` and others | `wild-flowers #1` | Which flowers, which biomes, rates (pack wild flower system) |

Each extra is an addition to the Heap allowlist that does not depend on CF.

## 8. Licenses (checked 2026-11-29)

| Mod | In the jar | Project page | Ship it inside our jar? |
|---|---|---|---|
| Flesh That Hates 1.0.1 (Zcoper) | `mods.toml`: Academic Free License 3.0; no license file | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/scp-610-flesh-that-hates): All Rights Reserved; "You are all allowed to use this mod in your modpacks!"; porting needs permission | Not without the author's OK. AFL 3.0 allows distribution with notices, source and a reasonable effort at recipient assent, but the page contradicts it, and [CurseForge moderation](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies) needs a license or permission |
| Biomancy 2 2.3.2.0 (Elenterius) | `LICENSE.txt`: code MIT, art, models and sound CC BY-NC 4.0; `mods.toml`: "MIT & CC-BY-NC-4.0" | [Modrinth](https://modrinth.com/mod/biomancy) lists MIT only | Allowed unmodified with credit and non-commercially; project reward earnings could count as commercial |

R1 (dependencies) needs neither permission. Project page: credit both, plus the SCP Wiki (CC BY-SA 3.0) for the
SCP-610 theme. AFL 3.0 is not GPL-compatible: CF's own code stays a separate jar that patches FTH at runtime, and no
FTH code or art is copied into it.

## 9. Changes to the FTH plan and report

| Was | Now |
|---|---|
| Code home Creative Worldgen, package `fleshheap/` | Creative Flesh (A3) |
| R2, 3.5: mobs drop BOP Flesh and Porous Flesh only | R2, R3, section 5 |
| R8: FTH Flesh and Cooked Flesh pinned | Section 4 |
| R16, 3.6: Elastic Tendon from flesh mobs, none from the Murmur | R4 |
| 3.6 loot proposal with Entrails | Section 5 |
| Report B1 (Biomancy in the pack) and B12 | Yes, through CF; dependency, credited |
| Report B2 to B8, B10, B11 | Still open; asked before the Biomancy phase |

## 10. Work rows and order

| Order | Work | Row |
|---|---|---|
| 0 | Owner reviews section 5 | `mod-integration #39` |
| 1 | CF mod skeleton, dependencies, Heap gating; BOP allowlist split | `mod-integration #47` |
| 2 | FTH removals, names, upstream fixes | `mod-integration #38` |
| 3 | Flesh Slices and slicing; tendon swap | `mod-integration #48`, `#49` |
| 4 | Mob type, loot tables, Entrails | `mod-integration #39` |
| 5 | Conversions, incubators, natural spawns | `mod-integration #40` to `#42` |
| 6 | Biomancy containment (B2 to B8 asked first) | `mod-integration #30` |
| any | BOP extras (own open items first) | `biomes #17`, `wild-flowers #1`, `mob-and-block-tweaks #2` |
| pinned | Biomancy engineering integration | `mod-integration #50` |

## 11. Tests (drafted, run once built)

- [ ] **FTH-54 Without CF:** boot with BOP and Creative Worldgen only -> no Heap (`/locate` fails), no flesh recipes in
  JEI, no log errors; Murmur drops Elastic Tendon and the Tendon Whip takes it.
- [ ] **FTH-55 With CF:** boot -> Heap locates; removing FTH or Biomancy stops the load with a missing dependency screen.
- [ ] **FTH-56 Slicing:** cutting board with a knife and a mechanical saw -> Flesh gives 4 Flesh Slices, Porous Flesh 2.
- [ ] **FTH-57 Slice food:** eat both -> 4 hunger (Hunger effect about 80 %) and 8 hunger, saturation modifier 0.1; names
  "Flesh Slice" and "Cooked Flesh Slice".
- [ ] **FTH-58 Tendon swap:** with CF, 50 Murmurs -> Elastic Fibers, no Elastic Tendon; the whip crafts from Elastic
  Fibers; JEI hides the tendon.
- [ ] **FTH-59 Loot:** kill each mob with and without Looting III and with a Despoil Sickle -> only section 5 items plus
  Despoil rolls; no Flesh, Porous Flesh or Entrails block.

FTH-48 and FTH-49 of the FTH plan are replaced by FTH-59 and FTH-58.

## 12. History

- 2026-11-29: owner notes taken in (15 items, rulings R1 to R10, agent defaults A1 to A7); Biomancy component sheet
  generated; licenses checked. Nothing built.
