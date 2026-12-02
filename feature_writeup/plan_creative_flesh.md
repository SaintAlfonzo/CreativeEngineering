<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Flesh: combined plan (2026-12-01)

> **Status 2026-12-01:** [plan_flesh_that_hates.md](plan_flesh_that_hates.md) is closed and merged into this plan as Part F (owner request, chat 2026-12-01); that file is kept for history. D1 to D7 were built 2026-11-29 (rows below are Testing; install and run state is generated, not written here). D8 onward, P5 natural spawns and the pinned items are open.

<!-- generated:status_index begin open_work sha1=15932ddf4b9d -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 25 open TODO rows (Planned 6, Pinned 6, Testing 13), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `mob-and-block-tweaks #3` | Planned |  | BOP flesh and porous flesh burn to rotten flesh block on contact with lava |
| `mod-integration #30` | Planned | S C P | Biomancy 2 (2.3.2.0) blocks and mobs in the Visceral Heap |
| `mod-integration #42` | Planned | S C | Flesh That Hates P5: natural flesh spawns in unclaimed Visceral Heap chunks, own solo-oriented pool (owner designs it) |
| `mod-integration #58` | Planned | S | Creative Flesh: double the Cradle gland drops (Bile Gland 0-4, Toxin Gland 40 percent) |
| `worldgen/biomes #13` | Planned | C | Eyebulb animation: slower, offset per block |
| `worldgen/biomes #14` | Planned | S P | Do porous flesh and tendons grow flesh tendons? |
| `biomes #17` | Pinned |  | BOP webs spawn in infested caves |
| `creative-delight-members #5` | Pinned | S C | Sausage Casing: cut from Entrails, required by sausage recipes (which of Hearth and Harvest raw sausage, Barbeque's Delight skewers, End's Delight ender sausage; casing art source) |
| `mob-and-block-tweaks #2` | Pinned |  | Web blocks in biome tweaks |
| `mod-integration #50` | Pinned | S C | Biomancy engineering integration when Creative Engineering is installed |
| `mod-integration #57` | Pinned | S | Biomancy flesh blob drops: Harvesting parts, looked at together with Biomancy crafting mechanics |
| `wild-flowers #1` | Pinned |  | Biomes O' Plenty tweaks: large lily pads, lotus and swamp flowers |
| `mod-integration #38` | Testing | SQ-FTH-32, SQ-FTH-33, SQ-FTH-34, SQ-FTH-34b, SQ-FTH-38, CQ-FTH-32 | Flesh That Hates P1: leave out every FTH block, the Bulwark, the Spawner, both effects, the potion and the Flesh Detector; no griefing, no /fill, no evolution, no incubator growth; flesh names without SCP; upstream bug fixes |
| `mod-integration #39` | Testing | SQ-FTH-27, SQ-FTH-28, SQ-FTH-29, SQ-FTH-30, SQ-FTH-31, SQ-FTH-59, SQ-FTH-50, SQ-FTH-51, SQ-FTH-53, CQ-FTH-50 | Flesh That Hates P2: flesh mob type, Smite against it, fire and lava x3, mobs avoid fire and lava; per-mob loot tables (Flesh Slice, Flesh Tendons, Hair, Pus Bubble, Biomancy parts); Entrails (Architects Palette) as a Visceral Heap block with Porous Flesh's properties, veins, globs and recipes |
| `mod-integration #40` | Testing | SQ-FTH-35, CQ-FTH-35, SQ-FTH-36, SQ-FTH-37 | Flesh That Hates P3: conversions in the Visceral Heap (standing on flesh: pillagers, villagers, witches; killed by flesh mobs: humanoids, animals by size, players beside their corpse) with the red cloud and falling chunks |
| `mod-integration #41` | Testing | SQ-FTH-39, SQ-FTH-40, SQ-FTH-41, SQ-FTH-42, SQ-FTH-43, SQ-FTH-44, SQ-FTH-45, CQ-FTH-46 | Flesh That Hates P4: incubators hold lifeforce, claim chunks, take subs, spawn flesh mobs from flesh walls and floors for a cost, buff flesh mobs, promote a floating Big Incubator |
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

One plan for everything flesh: the Creative Flesh mod, Flesh That Hates (FTH), Biomancy, the Visceral Heap (the Heap) and
their loot, items and rules. Written 2026-12-01 from [plan_creative_flesh.md](plan_creative_flesh.md) (2026-11-29, now Part A) and
[plan_flesh_that_hates.md](plan_flesh_that_hates.md) (2026-11-25, now Part F), plus the open flesh rows and notes found elsewhere (Part B).

Investigation: [flesh_that_hates.md](flesh_that_hates.md). Mod writeup: [creative_flesh.md](creative_flesh.md). Biomancy sheet:
[flesh_that_hates/biomancy_components.md](flesh_that_hates/biomancy_components.md). Biomancy behavior:
[flesh_that_hates/biomancy_behavior.md](flesh_that_hates/biomancy_behavior.md). Approved data tables:
[flesh_loot.csv](flesh_that_hates/flesh_loot.csv), [harvest_matrix.csv](flesh_that_hates/harvest_matrix.csv),
[decomposer_yields.csv](flesh_that_hates/decomposer_yields.csv). Built foundation: [visceral_heap.md](visceral_heap.md),
[plan_flesh_recipes.md](plan_flesh_recipes.md), [plan_visceral_heap.md](plan_visceral_heap.md). Test prefix `FTH-` (FTH-27 to -53 Part F, FTH-54 onward Part A).

Short names: **CF** Creative Flesh, **FTH** Flesh That Hates, **BOP** Biomes O' Plenty, **CE** Creative Engineering,
**Heap** the Visceral Heap.

How to read it: Part 0 is the open work in one list. Part A (sections 1 to 15) is the Creative Flesh plan: items, loot,
Harvesting, Biomancy merges, licenses, the development phases D0 to D12. Part F (sections F1 to F12) is the FTH plan: flesh
mobs, conversions, incubators, Entrails. Part B is the related rows and notes that live elsewhere. Ids stay as they were so
code comments and docs still resolve: **R, A and section numbers inside Part A are Part A's, inside Part F are Part F's**; a
citation from the other part says "Part A R5" or "Part F 5.6".

## 0. Open work and decisions (2026-12-01)

Phases (section 12 maps D1 to D12; Part F's P1 to P5 are D2, D5, D6, D7 and D10):

| Phase | State |
|---|---|
| D0 to D7 | Built 2026-11-29; rows `mod-integration #38` to `#41`, `#47` to `#49`, `#51` to `#56` are Testing (scratch rows FTH-27 to -64 queued, no boots) |
| `mod-integration #58` | Planned: Cradle gland drops doubled (R66); `flesh_loot.csv` changes with it |
| E1 | Owner plays Biomancy with the flesh mods in `CEPortTesting` (section 9) and rules B-a to B-i; no agent work |
| D8, D9 (`#30`) | Planned, wait on E1: Biomancy containment (spread, cradle, acid, serums, trades, hidden items, bugs), then its features and spawns in the Heap only |
| D10 (`#42`) | Planned, wait on the owner: the solo-oriented natural spawn pool for unclaimed Heap chunks (Part F R5) |
| D11 | Owner plays and tunes: slice economy (a Flesh block is 16 cooked hunger and the farm makes Flesh from plant oil), drop rates, incubator numbers (Part F A4), the Cradle's 6 to 18 slices, Entrails vein and glob density (Part F A7) |
| D12 | Release: project pages (credit Flesh That Hates, Biomancy, SCP Wiki), changelog, modlist rows |

Pinned (owner unpins):

| Row | Item |
|---|---|
| `mod-integration #50` | Biomancy engineering integration with Creative Engineering |
| `mod-integration #57` | Biomancy flesh blob drops, looked at with Biomancy crafting |
| `creative-delight-members #5` | Sausage Casing cut from Entrails (which sausage families, casing art; Part F R15) |
| `biomes #17`, `mob-and-block-tweaks #2` | BOP webs in infested caves; web blocks (section 10) |
| `wild-flowers #1` | BOP large lily pads, lotus and swamp flowers (no lily pad or lotus block exists in the jar, section 10) |

Rows moved into this plan 2026-12-01 (they had no plan): `mob-and-block-tweaks #3` (BOP flesh and porous flesh burn to a Rotten
Flesh Block on lava), `worldgen/biomes #13` (Eyebulb animation), `worldgen/biomes #14` (do porous flesh and tendons grow flesh
tendons).

Decisions waiting on the owner: none that block a build. Conflicts to settle before the owner's "flesh 2.0" notes are built are in Part B.

# Part A: Creative Flesh

Section numbers here are Part A's. Owner notes of 2026-11-29 (chat, two rounds) turned into a plan; the development plan with
its decision gates is section 12. Where Part A and Part F differ, Part A wins (section 13).

## 1. Intake (owner's words, split)

| # | Item (owner's words) | Class | Notes, premise checks |
|---|---|---|---|
| 1 | "define the loot tables for some flesh that hates mobs" | open -> review | Proposal in section 5; the owner edits it |
| 2 | "define some of the loot items behavior" | open -> ruled | Flesh Slice, Cooked Flesh Slice (R5), Elastic Fibers (R4); other drops keep upstream behavior |
| 3 | "fth flesh item should be renamed to flesh slices, and cooked flesh to cooked flesh slab" | clear, amended | Names ruled "Flesh Slice" and "Cooked Flesh Slice" (R5). Ids `flesh_that_hates:flesh` and `cooked_flesh` stay |
| 4 | "flesh block can slice into 4 flesh slices and porus flesh into 2" | clear | BOP `flesh` and `porous_flesh`; tools R6. No recipe turns slices back into blocks, so no loop with [plan_flesh_recipes.md](plan_flesh_recipes.md) |
| 5 | "elastic tendon should be replaced by elastic fiber" | open -> ruled | R4. The tendon's only use is the Tendon Whip, its only source the Murmur (Part F 7.1) |
| 6 | "the rest of the flesh features should be enabled when the 'creative flesh' mod is loaded" | clear | Premise: the Heap generates today whenever BOP loads (Creative Worldgen, `packs/biomesoplenty/`). It moves behind CF. Its changelog bullets are still unreleased (`unreleased.md`, Visceral Heap family), so no released world has it |
| 7 | "creative flesh requires worldgen" | clear | Mandatory dependency on `creativeworldgen` |
| 8 | "worldgen hold the bop sub/src mod and enables some of its features (cobwebs, large lily pads, etc marked elsewhere)" | open -> ruled | R7; marks found in rows `biomes #17`, `wild-flowers #1`, `mob-and-block-tweaks #2`, [plan_passthrough.md](plan_passthrough.md) (hanging cobweb is `vine` tier). Premise in section 10 |
| 9 | "creative flesh enables the flesh biome generation, entrails veins" | clear | Heap biome and surface rule; Entrails as planned (Part F 3.7) |
| 10 | "includes fth and its tweaks" | open -> ruled | R1: required dependencies, after the license check (section 11) |
| 11 | "adds biomancy and its engineering integration if creative engineering is installed" | open -> pinned | Biomancy comes with CF (R1); the integration itself is pinned (R8) |
| 12 | "fth mobs should drop flesh, tendons, hair, and pus bubbles" | open, conflict -> ruled | R2, R3; replaces Part F R2 and the 3.6 proposal |
| 13 | "plus the biomancy items (tbd on merges/uses)" | clear (source), open (which, merges) | Source route R9; per-mob parts in the section 5 proposal; merges in section 6 |
| 14 | "all tuned by mob type" | clear | One entity loot table per mob (section 5) |
| 15 | "id like the obtaining methods and use for every biomancy mob loot and component" | clear | Done: [biomancy_components.md](flesh_that_hates/biomancy_components.md) |
| 16 | "pin the bop expansion as part of worldgen" | clear | R11; the three BOP rows are Pinned |
| 17 | "build a plan for further flesh development" | clear | Section 12 |
| 18 | "add a full break down of biomancy behavior before further merging" | clear | Done: [biomancy_behavior.md](flesh_that_hates/biomancy_behavior.md); R12 |
| 19 | "claws, fangs, bone marrow, bone fragments, and other common biomancy ingredients should drop from vanilla mobs that make sense when a weapon has despoil" | clear (parts), open (which mobs, rolls) | Premise: upstream already gives fangs, claws and marrow to some vanilla mobs; Bone Fragments are a Decomposer output only. R16, R17; section 7 |
| 20 | "despoil needs new name, 'Harvesting'" | open -> ruled | R13 |
| 21 | "should be semicommon in random enchantment pool on looted tools/weapons, ebooks, and etable" | premise, partly true | Upstream it is already non-treasure, tradeable and discoverable, so it appears in all three; it is Rare. Only the rarity changes (R15) |
| 22 | "a full overview of the biomancy components and mob loot ... for a full mob Harvesting output decision" | clear | [flesh_loot_overview.png](flesh_that_hates/flesh_loot_overview.png) and the matrix (section 7) |
| 23 | "raw flesh slice and biomancy flesh items may need a recolor to bop flesh, generate renders" | open -> ruled | R18 to R20; section 4 |
| 24 | "drop flesh bits and merge all uses/sources into raw flesh slice" | clear | R21; section 6.1 |
| 25 | "determine mob source and uses of sinew and bile gland before recolor" | clear | Section 6.3; Sinew then merged (item 28) |
| 26 | "give new render showing ingredients next to cooked flesh and other flesh themed items" | clear | [flesh_theme_compare.png](flesh_that_hates/flesh_theme_compare.png) |
| 27 | "meat gives 1, break down other decompose recipes and yields" | clear | R22; section 8 |
| 28 | "merge all sinew sources and uses into elastic fibers" | clear (merge), open (count) | R23; section 6.2 |
| 29 | "mark heads for a future change to decomposition, but keep at flesh slices now" | clear | R25 |
| 30 | "determine why the sprite sheets are showing a different, straight lined verrsion of the flesh tendons now" | premise, true | Sheet error, no game change: the 2026-11-29 sheets drew `flesh_tendons_strand` (the middle segments); the item icon, as in [flesh_items.png](flesh_that_hates/flesh_items.png), is `flesh_tendons` (the looped tip). Each block also picks one of two variants at random. Sheets regenerated |
| 31 | "all biomancy behavior not already tweaked waits on analysis in game with the flesh mods" | clear | R26 |
| 32 | "accept the flesh that hates art 'risk', the license published w/ the jar takes priority" | clear | R27 |
| 33 | "bile gland remains the same color" | clear | R28 |
| 34 | "prompt me for the mob loot tables, harvesting matrix, and decomposer yields for approval" | clear | Done 2026-11-29; rulings R29 to R52, tables in sections 5, 7 and 8 |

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
| R11 | "pin the bop expansion as part of worldgen" | clear | The BOP extras (section 10) are Creative Worldgen's and Pinned | 2026-11-29 | chat 2026-11-29 |
| R12 | "add a full break down of biomancy behavior before further merging" | clear | No Biomancy merge beyond the rulings here until the owner has read the breakdown | 2026-11-29 | chat 2026-11-29 |
| R13 | How far the rename goes | open | Harvesting enchantment, Harvesting effect, Harvesting Sickle | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R14 | What makes parts drop | open | Enchantment, sickle and effect; no empty-hand roll | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R15 | Which items take it; semicommon | open | Uncommon weight; swords, axes, knives and Biomancy claws, as upstream; table, loot and books | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R16 | Vanilla mobs drop the common parts | clear | Vanilla mobs that make sense drop fangs, claws, marrow, bone fragments and other common parts with Harvesting; the matrix decides which | 2026-11-29 | chat 2026-11-29 |
| R17 | Roll model | open | Each part has its own chance per mob, raised by level and Looting, in tunable tables | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R18 | "flesh slice: b" | clear | Flesh Slice: Flesh palette, even | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R19 | "living flesh: b, but keep the 2x2 pixel 'eye' from the original texture" | clear | Living Flesh: Flesh palette, even, the four eye pixels unchanged | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R20 | "elastic fiber: d" | clear | Elastic Fibers: Porous Flesh palette, even | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R21 | "drop flesh bits and merge all uses/sources into raw flesh slice" | clear | Flesh Slice replaces Flesh Bits everywhere | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R22 | "meat gives 1, break down other decompose recipes and yields" | clear | A raw meat decomposes to at most 1 Flesh Slice; the other yields are reviewed in section 8 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R23 | "merge all sinew sources and uses into elastic fibers" | clear | Elastic Fibers replace Sinew everywhere; Sinew is hidden and gets no recolor | 2026-11-29 | chat 2026-11-29 |
| R24 | Elastic Fibers a mob drops in Sinew's place | open | 1 to 3 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R25 | "mark heads for a future change to decomposition, but keep at flesh slices now" | clear | Zombie, creeper, player and dragon heads keep their upstream Flesh Slice yields; their change is pinned as `mod-integration #55` | 2026-11-29 | chat 2026-11-29 |
| R26 | "all biomancy behavior not already tweaked waits on analysis in game" | clear | Behavior without a ruling here stays upstream until the owner has analyzed it in game with the flesh mods | 2026-11-29 | chat 2026-11-29 |
| R27 | "the license published w/ the jar takes priority" | clear | Flesh That Hates is used under the jar's Academic Free License 3.0; the Flesh Slice recolor ships | 2026-11-29 | chat 2026-11-29 |
| R28 | "bile gland remains the same color" | clear | The Bile Gland keeps its upstream art | 2026-11-29 | chat 2026-11-29 |
| R29 | Loot, mobs 1 to 4 | open | Pincher approved; Drifter, Humanoid and Pillager lists replaced (flesh_loot.csv) | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R30 | "add slash damage to attacks" (Pillager) | open | Its melee hits count as the pack's `cutting` damage type; same damage | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R31 | "bone rolls always include the seperate marrow roll" | open | A bone roll is one bone item (weights Bone 30, Broken Bone 20, Bone Chunk 15, Bone Fragments 40 for 1 to 3) plus a separate 10 % Bone Marrow chance | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R32 | Loot, mobs 5 to 12 | open | As flesh_loot.csv; the Herpad keeps only Flesh Slice from its old list | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R33 | "4x all flesh slice drops for existing drops and going forward" | open | Flesh mob Flesh Slice drops are 4x; cutting and Decomposer yields keep their numbers | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R34 | "+2, harvesting enchant/effect acts as extra looting lvs on top of looting" | open | Per level, Flesh Slice +2 and other counts +1; Harvesting levels count as Looting levels on parts and flesh mobs only | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R35 | "add a 2.5% chance of living flesh from every flesh mob" | open | Every flesh mob without a Living Flesh entry gets 2.5 %; no extra Harvesting roll on flesh mobs; their parts drop without Harvesting | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R36 | Harvesting formula | open | Vanilla and modded mobs: chance = matrix value x Harvesting level; Harvesting plus Looting levels raise counts | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R37 | Flesh table percentages | open | Also multiplied by the Harvesting level | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R38 | Elastic Fibers and Bile Gland mobs | open | Fibers: spiders and phantoms 30 %, creepers and zombie types (zoglin included) 15 %, livestock 10 %. Bile Gland 15 %: zombie types and spiders | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R39 | Fang, claw, toxin, volatile, withered marrow | open | As proposed, plus spider 15 % toxin and magma cube volatile | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R40 | "1 bone roll, extra roll for 0-2 bones on livestock" | open | Vanilla bone mobs: 40 % x level bone item, 10 % x level marrow per roll; livestock also 0 to 2 Bones. Skeleton horse 4 rolls; skeleton, stray, wither skeleton 2 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R41 | Alex's Mobs | open | Fang and claw additions without cachalot whale and bone serpent (fang) and mantis shrimp (claw); new toxin and volatile mobs; meat animals 20 % fibers; centipede head 40 % fibers, 20 % Bile, 40 % Toxin; skelewag and bone serpent 4 bone rolls | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R42 | "just on the passive alexs mobs that were listed to get an extra bone roll" | open | Bison, moose, gazelle, kangaroo, tusklin: one bone roll plus 0 to 2 extra rolls | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R43 | Slice sources | open | Raw meats give only 1 Flesh Slice; Living Flesh unchanged; glands give no slices; spider eyes and pufferfish give only Toxin Extract 1 to 3; Flesh Tendons only Elastic Fibers; Rabbit's Foot, Lost Tentacle and Raccoon Tail are not inputs | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R44 | Toxin inputs | open | Komodo Spit Toxin 2 to 4; Centipede Leg adds Toxin 1 to 2 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R45 | Teeth and claws; Tendon Whip | open | Modded teeth and claws decompose into Sharp Fang or Sharp Claw by size; any claw works in the Tendon Whip | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R46 | Heads (replaces R25) | open | No slices: Bone Fragments and Exotic Dust; the wither skull gives Withering Ooze in place of dust | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R47 | Bones | open | Bones 3 to 6; fish bones, Broken Bone and Bone Chunk 2 to 4; no Bone Meal input | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R48 | Animal materials | open | No mineral from feathers; shulker shell no fibers, both dusts low; no string input; ink and blood sacs fibers and Bile; void worm eye and glow ink fibers and goo; slime Bile and little Regenerative Fluid; frogspawn Biotic Matter; ghast tear Volatile Fluid only | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R49 | Minerals and plants | open | No goo from redstone; no golden food or cooked food inputs (melon slice and kelp block included); blaze items add Volatile Fluid | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R50 | "halk wing and wing fragment decompose to tough fibers" | open | Both are inputs, with hides, furs, cockroach wings, dragon scales, straw, bark and hemp fiber | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R51 | Tough Fibers from mobs | open | With Harvesting, 1 to 3: heavy hides 30 %, leather stock 15 %, large Alex's Mobs 20 % | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R52 | New yield amounts | open | Approved as in decomposer_yields.csv | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R53 | "drop fish from counting as a flesh slice conversion" | open (outputs) | Fish give no Flesh Slice (replaces the fish in A8 and R43): cod, salmon, tropical fish, raw catfish and blobfish give Bone Fragments 1 to 2 only; pufferfish unchanged | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R54 | "ensure withered bones give weathered ooze" | open (amounts) | Withered Bone: Bone Fragments 3 to 6 and Withering Ooze 3 to 5 ("weathered" read as Withering Ooze); wither skull and Withered Bone Marrow already give it | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R55 | "drop frozen flesh from the pack" | open (timing) | Frozen Flesh is removed now: hidden, no tags, recipe removed (`largecontent/mod-additions #44`, test HTD-32) | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R56 | "ive updated the living flesh, apply this in the mod" | open (route) | The owner's edited Living Flesh replaces the R19 file; copied into the Creative Flesh source folder only, no build setup yet | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R57 | Build run | open | Build D1 to D7 now; Flesh That Hates 1.0.1 and Biomancy 2.3.2.0 go into the pack's `mods/` (add-mod) in D1; one code agent per phase, scratch rows queued, no boots | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R58 | A1 to A5 | open | A1 to A4 confirmed. A5 replaced: Cooked Flesh Slice gives 4 hunger (saturation modifier 0.1, no effect); 1 slice cooks to 1 in furnace, smoker and campfire | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R59 | A6 (Murmur and whip) | open | The Murmur drops 3 to 6 Elastic Fibers before Looting (Looting +1). The Tendon Whip takes 2 BOP Flesh Tendons (not Elastic Fibers) and any claw (R45); replaces the whip half of R4 | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R60 | Whip art | open | The whip item's cream tendon loop is recolored with `palette_swap.py` on the BOP Flesh Tendons palette (owner's pick); handle and claw stay; the code-drawn tendon in flight stays upstream | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R61 | A9 to A12 | open | A9, A10, A11 confirmed. A12 stays for now (blobs give no parts); Biomancy blob drops are pinned for a later look together with Biomancy crafting | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R62 | A13 to A15 | open | A13 plus horse, donkey, mule and llama in the vanilla livestock with 0 to 2 extra Bones; A14, A15 confirmed | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R63 | Agent defaults of D1 to D7 (Cradle 6 to 18 slices, Warden Echo Shard 10 %, no level bonus on extra Bones, summons outside claims give nothing, egg Big Incubators keep their spot, Entrails and hazard numbers) | open | Approved. Small mains: 5 counted subs and stop spawning incubators at 5 (was 2 and 4); the sixth incubator is a Big Incubator by promotion, `promoteCost` 500 (D7 had 300); a small main's full tank is 700 | 2026-11-29 | chat 2026-11-29 |
| R64 | Flesh items without Creative Flesh | open | Creative Worldgen hides the BOP Heap blocks and items (JEI, creative tabs) unless `creativeflesh` is loaded | 2026-11-29 | chat 2026-11-29 |
| R65 | Cradle Flesh Slice (open since D5) | open | 6 to 18 stays | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R66 | "boost gland drops" | open -> ruled | Cradle only, 2x: Bile Gland 100 % 0 to 4, Toxin Gland 40 % 1 (`flesh_loot.csv` changes with the build) | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R67 | Warden Echo Shard (A13 value) | open | 10 % per the Harvesting formula, as built | 2026-11-29 | AskUserQuestion 2026-11-29 |
| R68 | Canned Flesh Slice | open | Not canned | 2026-11-29 | AskUserQuestion 2026-11-29 |

Agent defaults (confirmed or replaced 2026-11-29 by R58 to R62):

| # | Default |
|---|---|
| A1 | Mod id `creativeflesh`, folder `development/creativeFlesh`, GPL-3.0-only; new data ids use `creativeflesh` |
| A2 | CF also requires BOP and Architects Palette (Heap, Entrails); Alex's Mobs and CE stay optional |
| A3 | BOP containment (registry and file allowlist) stays in Creative Worldgen; Heap entries, biome, surface rule and flesh recipes switch on only when `creativeflesh` loads. FTH and Biomancy mixins and data live in CF (Part F named Creative Worldgen as the code home) |
| A4 | Raw Flesh Slice keeps rotten flesh's Hunger effect (80 %, 30 s); the cooked slice has no effect |
| A5 | Cooked Flesh Slice is 8 hunger (as Steak); 1 slice cooks to 1 in furnace, smoker and campfire |
| A6 | The Murmur's Elastic Fibers keep the tendon's count (0 to 2, Looting +1); the whip keeps 2 |
| A7 | Withdrawn 2026-11-29 (R26): trades and cat gifts stay upstream until the in-game analysis; they hand out the merged items |
| A8 | (list confirmed by R43) "Raw meat" for R22: beef, porkchop, chicken, mutton, rabbit, rotten flesh, and Alex's Mobs kangaroo meat, moose ribs, maggot (stays 0 to 1); fish left the list (R53) |
| A9 | Flesh Slice takes Flesh Bits' Primordial Cradle tribute values and does not join `#biomancy:raw_meats`; Elastic Fibers keep their own tribute values (Sinew's are dropped) |
| A10 | The Sinew decomposer recipe is removed, with its 1 to 2 slices |
| A11 | Replaced 2026-11-29 by R34, R36, R37. Remaining default: with no Harvesting a flesh table's percentages apply once; capped at 100 % |
| A12 | Replaced 2026-11-29 by R38 to R42: only the mobs in harvest_matrix.csv give parts (Biomancy blobs and the other Alex's Mobs give no fibers or bile) |
| A13 | The Warden keeps Bone Marrow 20 % and its Echo Shard; vanilla livestock extra Bones: cow, mooshroom, pig, sheep, goat, hoglin |
| A14 | Heads and skulls lose their other outputs (Skeleton Skull, fibers); the dragon head gives 50 Bone Fragments and 50 Exotic Dust |
| A15 | Void worm eye goo 3 to 5; slime block Bile 9 to 18 and Regenerative Fluid 0 to 9; hemolymph sac unchanged; new inputs take nutrient cost and time from the closest upstream recipe |

## 3. Mods

| Mod | Needs | Turns on |
|---|---|---|
| Creative Worldgen (alone) | as today; BOP optional | BOP extras (section 10). No Heap |
| Creative Flesh | Creative Worldgen, BOP, FTH, Biomancy (GeckoLib), Architects Palette (A2) | Heap generation and blocks, flesh recipes, Entrails veins and globs, FTH and its tweaks, Biomancy and its Heap containment, Flesh Slices, the tendon swap |
| with CE | CF and CE | Biomancy engineering integration (pinned, R8) |

Already built in Creative Worldgen and moving behind CF: the Heap ([visceral_heap.md](visceral_heap.md)), the flesh
recipes ([plan_flesh_recipes.md](plan_flesh_recipes.md)), the Heap's Ancient Remains and the flesh walk tiers.

## 4. Flesh items

![All flesh items: Biomes O' Plenty, Flesh That Hates, Biomancy, vanilla and more](flesh_that_hates/flesh_all_items.png)

Overview (2026-11-29), in this order:

- Mob drops: what the flesh loot tables (section 5) and Harvesting (section 7) drop, except bones, teeth and claws.
- Bones (marrow and fragments included).
- Teeth, claws and horns.
- Heads and skulls.
- Merged, removed and hidden: Flesh Bits, Sinew, Elastic Tendon, Frozen Flesh. The Flesh That Hates blocks, potion,
  detector and spawn eggs are not drawn.
- The rest: the remaining Biomes O' Plenty items and Cooked Flesh Slice; the remaining Biomancy items, simplest first
  (a crafting step is one more than the deepest Biomancy ingredient or machine it needs; the Decomposer's outputs follow
  the Decomposer), then items from world growth, with developer, placeholder, unfinished and spawn egg items left out;
  organs and body parts, meat, hides, scales and feathers, and flesh blocks from vanilla and installed mods (a
  selection, not a ruling on any of them).

Flesh Slice, Living Flesh and Elastic Fibers show the chosen recolors (section 4.1). Block icons are projected from the
mods' own models, so shading differs slightly from the game.

### 4.0 Item values

| Item | Id | Hunger / saturation modifier | Effect | Food type | Obtained | Use |
|---|---|---|---|---|---|---|
| Flesh Slice | `flesh_that_hates:flesh` | 4 / 0.1 (Rotten Flesh) | Hunger 0:30 at 80 % (A4); no infection | raw meat, sliced | Mob drops; Flesh -> 4, Porous Flesh -> 2 (cutting board, saw); every former Flesh Bits source | Eaten; cooked; every former Flesh Bits use |
| Cooked Flesh Slice | `flesh_that_hates:cooked_flesh` | 4 / 0.1 (R58) | none | cooked meat, sliced | Cooking a Flesh Slice | Eaten |

- Values override the food type medians ([food.md](food.md) 2.1); rows go through the food tuning data.
- One Flesh block gives 16 cooked hunger. It is the same block the farm in
  [plan_flesh_recipes.md](plan_flesh_recipes.md) makes (+1 Flesh per 1000 mB plant oil), so check the farm's yield in
  the eval. Crushing a Flesh block gives about 2.25 items.
- Flesh Slice is not canned (R68).

### 4.1 Recolors (R18 to R20)

![Chosen recolors beside the flesh items](flesh_that_hates/flesh_theme_compare.png)

| Item | Chosen file | Palette |
|---|---|---|
| Flesh Slice | [recolors/flesh_slice.png](flesh_that_hates/recolors/flesh_slice.png) | BOP Flesh, even |
| Living Flesh | [recolors/living_flesh.png](flesh_that_hates/recolors/living_flesh.png) | BOP Flesh, even, then edited by the owner (R56); the mod copy is `development/creativeFlesh/.../textures/item/loot/living_flesh.png` |
| Elastic Fibers | [recolors/elastic_fibers.png](flesh_that_hates/recolors/elastic_fibers.png) | BOP Porous Flesh, even |
| Bile Gland | upstream art (R28) | none |

Made with `textureswapper/palette_swap.py`; commands in [texture_sources/sources.csv](texture_sources/sources.csv). Shipped
in D3 through the owner mods' own packs (creative_flesh.md 7.1), each copy with its own row; the Tendon Whip loop (R60)
is `recolors/tendon_whip.png`. Cooked Flesh
Slice keeps its upstream art. Biomancy art is CC BY-NC 4.0: the recolors carry the same license and a "modified" credit.

## 5. Flesh mob loot (approved)

Source of truth: [flesh_loot.csv](flesh_that_hates/flesh_loot.csv) (`flesh_that_hates:entities/<id>`, player kill).
Per Looting level, and per Harvesting level (R34), Flesh Slice adds 2 to its maximum and other counts add 1.
Percentages are multiplied by the Harvesting level (R37). Bone rolls: R31.

| Mob | Drops |
|---|---|
| Pincher | Flesh Slice 0-4, Sharp Claw 25 %, Elastic Fibers 10 % (1-3), Living Flesh 2.5 % |
| Drifter | Flesh Slice 0-4, Elastic Fibers 10 % (1-3), Tough Fibers 15 % (1-2), Sharp Claw 25 %, Living Flesh 2.5 % |
| Flesh Humanoid | Flesh Slice 0-8, Hair 0-1, 1 bone roll, Living Flesh 2.5 % |
| Flesh Pillager | Flesh Slice 0-8, Hair 0-1, Pus Bubble 25 %, Sharp Claw 25 %, Living Flesh 2.5 % |
| Flesh Animal | Flesh Slice 4-12, Hair 0-1, Elastic Fibers 25 % (1-3), Sharp Fang 30 %, Bile Gland 25 %, 2 bone rolls, Living Flesh 2.5 % |
| Snatcher | Flesh Slice 0-4, Flesh Tendons 0-4, Elastic Fibers 40 % (2-6), Sharp Fang 25 %, Living Flesh 2.5 % |
| Scuttler | Flesh Slice 0-8, Flesh Tendons 0-1, Sharp Fang 40 %, Bile Gland 25 %, 2 bone rolls, Living Flesh 2.5 % |
| Herpad | Flesh Slice 4-12, Flesh Tendons 1-4, Elastic Fibers 75 % (2-5), Tough Fibers 50 % (1-3), Sharp Fang 50 %, 4 bone rolls, Living Flesh 2.5 % |
| Stretcher | Flesh Slice 4-12, Flesh Tendons 1-3, Elastic Fibers 50 % (1-3), Sharp Fang 40 %, Sharp Claw 40 %, 3 bone rolls, Living Flesh 2.5 % |
| Cradle | Flesh Slice 6-18, Pus Bubble 2-6, Bile Gland 0-2, Toxin Gland 20 %, Living Flesh 30 %, 2 bone rolls |
| Small Incubator | Flesh Slice 4-8, Hair 2-4, Pus Bubble 1-2, Living Flesh 25 %, Volatile Gland 15 % |
| Big Incubator | Flesh Slice 12-24, Flesh Tendons 1-3, Hair 4-8, Pus Bubble 2-4, Living Flesh 1-2, Volatile Gland 40 % |

- The Flesh Pillager's melee hits are `cutting` damage (R30).
- Living Flesh opens Biomancy's machines without a Primordial Cradle: every flesh mob now has a chance.

## 6. Biomancy merges

Ruled merges only; anything else waits for the owner to read the behavior breakdown (R12).

### 6.1 Flesh Bits -> Flesh Slice (R21)

| Flesh Bits had | Becomes |
|---|---|
| 30 Decomposer sources | Raw meats and Living Flesh give Flesh Slices; the rest changed or removed (section 8) |
| 36 Bio-Forge recipes and the Malignant Flesh craft | Same counts in Flesh Slices |
| Primordial Cradle tribute | On Flesh Slice (A9) |
| Cat gift, butcher sale | Hand out Flesh Slices; whether they stay waits on R26 |
| 1 to 6 dropped when a Volatile Gland kills its eater | Flesh Slices |

`biomancy:flesh_bits` is hidden. Bio-Forge costs now compete with food: a raw meat gives 1 slice instead of 2 to 6, so
mob drops and cut Flesh blocks are the bulk supply.

### 6.2 Sinew -> Elastic Fibers (R23)

| Sinew had | Becomes |
|---|---|
| Despoil drop, 60 vanilla and 86 modded mobs | Harvesting drop of 1 to 3 Elastic Fibers from the narrower mob list (R38, R41), matrix column `elastic_fibers` |
| FTH loot cells | Elastic Fibers (section 5) |
| Decomposer: 4 to 8 fibers and 1 to 2 Flesh Bits | Recipe removed (A10) |
| Primordial Cradle tribute | Fibers keep their own (A9) |
| Butcher buys 4 for 1 emerald | Takes Elastic Fibers; whether it stays waits on R26 |

`biomancy:mob_sinew` is hidden. Elastic Fibers also come from 30 other Decomposer inputs and the Murmur (R4).

### 6.3 Bile Gland (unchanged, R28)

| | Today |
|---|---|
| Mob source | Despoil only, weight 40, at most one per kill: 49 vanilla mobs (axolotl, bat, cat, chicken, cod, cow, dolphin, donkey, elder guardian, enderman, endermite, evoker, fox, frog, giant, glow squid, goat, guardian, hoglin, horse, illusioner, llama, mule, mooshroom, ocelot, panda, parrot, pig, piglin, piglin brute, pillager, polar bear, rabbit, ravager, salmon, sheep, silverfish, spider, squid, strider, tadpole, trader llama, tropical fish, turtle, villager, vindicator, wandering trader, witch, wolf), 86 modded (Alex's Mobs and the Biomancy blobs) |
| Decomposer | 4 to 6 Bile, 2 to 3 Flesh Slices, 1 to 3 Elastic Fibers |
| Crafting | 1 in the Decomposer's own recipe |
| Cradle | Tribute: less disease, much less hostile |
| Trade | Butcher buys 2 for 1 emerald (R26) |
| Other | Edible ([biomancy_behavior.md](flesh_that_hates/biomancy_behavior.md), food items) |

Bile has 20 Decomposer sources; it feeds 4 Bio-Lab and 4 Bio-Forge recipes and a cleric trade.

### 6.4 Other overlaps (wait on the in-game analysis, R26)

| Biomancy | Pack twin | Question |
|---|---|---|
| Sharp Fang, Sharp Claw | Alex's Mobs and Upgrade Aquatic teeth and claws | Ruled (R45): they decompose into Fang or Claw, and any claw works in the Tendon Whip |
| Biotic Matter | compost items | Pack compost groups |
| Toxin Extract, Withering Ooze | pack potion ingredients | Pack potion mixers or leave |
| Bile, Nutrients, Nutrient Paste | none | Fluids for the engineering integration (R8) |
| Volatile Gland | Gunpowder | A crafting route besides the trade, or none |

## 7. Harvesting (approved)

Despoil renamed (R13). Enchantment levels 1 to 3, Uncommon (R15), not with Silk Touch (upstream). Source of truth:
[harvest_matrix.csv](flesh_that_hates/harvest_matrix.csv), values are percent at Harvesting I.

| Rule | Value |
|---|---|
| Drops when | Player kill of a non-baby mob with the enchantment, the Harvesting Sickle (+1 level) or the effect (R14) |
| Chance | Value x Harvesting level, capped at 100 % (R36); each part on its own (R17) |
| Count | 1, Elastic and Tough Fibers 1 to 3; Harvesting plus Looting levels each raise the maximum by 1 |
| Bone roll | 40 % x level for one bone item (R31 weights) and 10 % x level for marrow; wither skeleton marrow is Withered Bone Marrow at 20 % |
| `extra_bones`, `extra_bone_rolls` | Livestock 0 to 2 plain Bones (vanilla) or 0 to 2 more bone rolls (Alex's Mobs) |
| Looting boost | Parts and flesh mobs only; vanilla drops unchanged (R34) |
| FTH mobs | Their loot table only (R35) |
| Replaces | Biomancy's weighted pick: Creative Flesh turns `biomancy:despoil` off and ships its own loot modifier and tables |

## 8. Decomposer yields (approved)

Source of truth: [decomposer_yields.csv](flesh_that_hates/decomposer_yields.csv); column `change` marks each input
`changed` (47), `new` (22), `removed` (15) or `unchanged` (121). Output columns are what Creative Flesh ships;
`flesh_bits_upstream` is kept for reference.

| Group | Ruling |
|---|---|
| Raw meats (fish excluded, R53) | 1 Flesh Slice only (maggot 0 to 1) |
| Fish | Cod, salmon, tropical fish, raw catfish and blobfish: Bone Fragments 1 to 2 only; pufferfish: Toxin Extract 1 to 3 only |
| Slice sources left | Raw meats (no fish) and Living Flesh (3 to 6) |
| Withered Bone (Architects Palette) | Bone Fragments 3 to 6 and Withering Ooze 3 to 5; kept out of the general `#forge:bones` input (R54) |
| Glands | Fluid and Elastic Fibers, no slices |
| Heads and skulls | Bone Fragments with Exotic Dust (wither skull: Withering Ooze) |
| Teeth and claws | Sharp Fang or Sharp Claw by size (shark 1 to 2 up to cachalot whale 4 to 6) |
| New Tough Fibers inputs | Hawk and cockroach wings, hides and furs, dragon scales, straw, bark, hemp fiber |
| Removed | Sinew, golden and cooked foods, Bone Meal, string, Rabbit's Foot, Lost Tentacle, Raccoon Tail |

## 9. Biomancy behavior: analyze in game (R26)

Nothing below changes until the owner has seen it in game. From
[biomancy_behavior.md](flesh_that_hates/biomancy_behavior.md) (read from code, not run in game). Use a throwaway world in
the `CEPortTesting` instance (Part F section 10): it has unedited Flesh That Hates and Biomancy, BOP
and Creative Worldgen. Veins, blooms and acid spread there. It lacks `nerb` (needed to see B-b as in the pack), Alex's
Mobs and Architects Palette.

| # | Behavior to look at | Decision afterwards |
|---|---|---|
| B-a | A placed Primordial Cradle denies natural, chunk generation, patrol and event spawns for all mobs around it, whatever the primal energy config | Keep, limit to the Heap, or remove |
| B-b | `nerb` is installed, so Biomancy ignores its recipe progression setting; without it unlocks would need advancements, which the pack drops | Check the Bio-Forge in the eval |
| B-c | Pehkui is not installed: Enlargement and Shrinking serums are used up with no effect on players and most mobs | Hide them, or add the mod |
| B-d | Serums make permanent baby mobs (villagers too), cure zombie villagers at once and allow repeat breeding | Keep or remove each |
| B-e | Bloomberry gives a random potion from every registered potion, modded ones included | Keep, limit or remove |
| B-f | Any mod food is machine fuel and Digester input | Keep or restrict |
| B-g | Acid: orifices make new source blocks without limit; Corrosive ignores hurt immunity and milk | Report B8 |
| B-h | Trades, cat gifts, veins, blooms, blob deaths | Report B4, B5, B7, B9 (Despoil already ruled, section 7) |
| B-i | Upstream bugs (vein charge, Decomposer re-roll, projectile spread, cradle blob attributes) | Fix list (scope rule: upstream bugs are fixed) |

## 10. BOP extras in Creative Worldgen (pinned, R11)

| Feature | In the installed jar (17.1.2.544) | Row | Open |
|---|---|---|---|
| Webs in infested caves (`terralith:cave/infested_caves` exists) | `webbing`, `spider_egg`, `stringy_cobweb`, `hanging_cobweb`, `hanging_cobweb_strand` | `biomes #17`, `mob-and-block-tweaks #2` | Which of the five, densities; what Spider Egg does when broken |
| Large lily pads | **no such block** (premise false) | `wild-flowers #1` | Source: another version's art through the port route, another mod, or drop |
| Lotus | **no such block** (premise false) | `wild-flowers #1` | Same |
| Swamp flowers, "a pink flower in swamp" | `wilted_lily`, `pink_hibiscus`, `pink_daffodil`, `orange_cosmos` and others | `wild-flowers #1` | Which flowers, which biomes, rates (pack wild flower system) |

Each extra is an addition to the Heap allowlist that does not depend on CF.

## 11. Licenses (checked 2026-11-29)

| Mod | In the jar | Project page | Ship it inside our jar? |
|---|---|---|---|
| Flesh That Hates 1.0.1 (Zcoper) | `mods.toml`: Academic Free License 3.0; no license file | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/scp-610-flesh-that-hates): All Rights Reserved; "You are all allowed to use this mod in your modpacks!"; porting needs permission | License allows it: AFL 3.0 (it takes priority, R27) permits distribution with notices, source and a reasonable effort at recipient assent. Not nested (R1). [CurseForge moderation](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies) could still go by the page |
| Biomancy 2 2.3.2.0 (Elenterius) | `LICENSE.txt`: code MIT, art, models and sound CC BY-NC 4.0; `mods.toml`: "MIT & CC-BY-NC-4.0" | [Modrinth](https://modrinth.com/mod/biomancy) lists MIT only | Allowed unmodified with credit and non-commercially; project reward earnings could count as commercial |

R1 (dependencies) needs neither permission. Project page: credit both, plus the SCP Wiki (CC BY-SA 3.0) for the
SCP-610 theme. AFL 3.0 is not GPL-compatible: CF's own code stays a separate jar that patches FTH at runtime, and no
FTH code is copied into it. The recolors (section 4.1) change one FTH item texture and two Biomancy textures: CF ships
them as modified art under their source licenses, with credit. R27: the license published with the
jar takes priority, so the FTH slice recolor ships under AFL 3.0, keeping its notices, stating that the art was modified
and pointing to the source. R1 (neither jar nested) is unchanged.

## 12. Development plan

Each phase ends with its tests in `rows/FTH.qb`, a changelog bullet for anything a player sees, and a commit. A phase
does not start before its gate.

| Phase | Work | Rows | Gate (owner) | Needs | Done when | Tests |
|---|---|---|---|---|---|---|
| D0 | Reviews of loot, Harvesting and yields: done 2026-11-29 | none | done | this plan | R29 to R52 | none |
| D1 | CF mod: `creativeflesh`, dependencies, Heap and flesh recipes gated behind it, BOP allowlist split | `#47` | none (R1, A1 to A3) | none | server and client boot with and without CF | FTH-54, -55 |
| D2 | FTH removals: blocks, Bulwark, Spawner, effects, griefing, growth; names; upstream bugs | `#38` | none (Part F R1 to R17) | D1 | registry and lang clean | FTH-32 to -34, -38 |
| D3 | Items: slices, slicing, food values, recolors, Flesh Bits and Sinew merges, tendon swap, meat yields | `#48`, `#49`, `#52` to `#56` | none | D2 | JEI shows no Flesh Bits, Sinew or Elastic Tendon | FTH-56 to -58, -60 to -62 |
| D4 | Harvesting: rename, rarity, loot modifier, per-mob tables, vanilla matrix | `#51` | none | D1, D3 (item ids) | drops match the matrix | FTH-63, -64 |
| D5 | Flesh mob type, Smite, fire, hazard AI, FTH loot tables, Entrails | `#39` | none | D2, D4 | each mob drops its table | FTH-27 to -31, -50 to -53, -59 |
| D6 | Conversions in the Heap | `#40` | none | D5 | Part F section 4 | FTH-35 to -37 |
| D7 | Incubators: claims, lifeforce, spawning, buffs, promotion | `#41` | Part F numbers (A4 there) | D6 | Part F section 5 | FTH-39 to -46 |
| E1 | In-game analysis of Biomancy with the flesh mods (section 9); can run at any time | `#30` | owner plays | eval instance | a ruling or "keep" for B-a to B-i | none |
| D8 | Biomancy containment: spread, cradle, acid, serums, trades, hidden items, bugs | `#30` | E1 rulings, report B2 to B11 | D1, E1 | no spread outside the rules | FTH-18 to -25, redrafted |
| D9 | Biomancy in the Heap: features and spawns | `#30` | D8 | D8 | features in the Heap only | redrafted |
| D10 | Natural flesh spawns | `#42` | owner designs the pool | D7 | Part F R5 | FTH-47 |
| D11 | Eval and tuning: slice economy, drop rates, incubator numbers | none | owner plays | D7 | owner accepts | none |
| D12 | Release: project pages, credits, changelog, modlist rows | none | D11 | all | staged | none |
| pinned | Biomancy engineering integration; Biomancy crafting tree balance | `#50` | owner unpins | D8 | | |
| pinned | BOP expansion (Creative Worldgen) | `biomes #17`, `wild-flowers #1`, `mob-and-block-tweaks #2` | owner unpins | none | | |

Rows are `mod-integration` unless named. Order within D3 and D4 matters: the merged ids must exist before any table
names them.

## 13. Changes to Part F and the report

| Was | Now |
|---|---|
| Code home Creative Worldgen, package `fleshheap/` | Creative Flesh (A3) |
| R2, 3.5: mobs drop BOP Flesh and Porous Flesh only | R2, R3, section 5 |
| R8: FTH Flesh and Cooked Flesh pinned | Section 4 |
| R16, 3.6: Elastic Tendon from flesh mobs, none from the Murmur | R4 |
| 3.6 loot proposal with Entrails | Section 5 |
| Report 10.5 step 8 (Despoil stays) | Section 7 |
| Report B1 (Biomancy in the pack) and B12 | Yes, through CF; dependency, credited |
| Report B2 to B8, B10, B11 | Still open; asked before the Biomancy phase |
| 3.2: tag `#creativeworldgen:flesh_mobs`; section 6: `creativeworldgen-common.toml` `[fleshHeap]` | `#creativeflesh:flesh_mobs`; `creativeflesh-common.toml` (A1, A3; D5) |
| 3.7: Entrails mixins in Creative Worldgen | In Creative Flesh (A3); worldgen data generated into Creative Worldgen's `packs/biomesoplenty+creativeflesh/` (D5) |

## 14. Tests (drafted, run once built)

- [ ] **FTH-54 Without CF:** boot with BOP and Creative Worldgen only -> no Heap (`/locate` fails), no flesh recipes in
  JEI, no log errors; Murmur drops Elastic Tendon and the Tendon Whip takes it.
- [ ] **FTH-55 With CF:** boot -> Heap locates; removing FTH or Biomancy stops the load with a missing dependency screen.
- [ ] **FTH-56 Slicing:** cutting board with a knife and a mechanical saw -> Flesh gives 4 Flesh Slices, Porous Flesh 2.
- [ ] **FTH-57 Slice food:** eat both -> 4 hunger (Hunger effect about 80 %) and 4 hunger (R58), saturation modifier 0.1; names
  "Flesh Slice" and "Cooked Flesh Slice".
- [ ] **FTH-58 Tendon swap:** with CF, 50 Murmurs -> Elastic Fibers, no Elastic Tendon; the whip crafts from Flesh
  Tendons and any claw (R59); JEI hides the tendon.
- [ ] **FTH-59 Loot:** kill each mob with and without Looting III and with a Harvesting Sickle -> only section 5 items plus
  Harvesting rolls; no Flesh, Porous Flesh or Entrails block.

- [ ] **FTH-60 Flesh Bits merge:** JEI -> no Flesh Bits; every former recipe takes or gives Flesh Slices; the Cradle
  accepts a slice.
- [ ] **FTH-61 Decomposer yields:** 20 beef and 20 porkchop -> 20 slices each and nothing else; 20 cod -> Bone Fragments only; Withered Bone -> Bone Fragments and Withering Ooze; Living Flesh 3 to 6;
  zombie head, spider eye, shark tooth, ghast tear and ravager hide give the CSV row; golden apple and cake are refused.
- [ ] **FTH-62 Sinew merge and recolors:** no Sinew in JEI; Flesh Slice, Living Flesh (eye still light) and Elastic
  Fibers show the chosen art.
- [ ] **FTH-63 Harvesting enchant:** `/enchant` swords, axes, knives; pickaxe refused; name Harvesting on book, effect
  and sickle; seen at the enchanting table and in loot chests.
- [ ] **FTH-64 Harvesting drops:** 100 kills of cow, spider and skeleton with Harvesting III -> parts and bone rolls per the matrix;
  bare-handed and plain sword kills -> no parts.

FTH-48 and FTH-49 of the Part F are replaced by FTH-59 and FTH-58.

## 15. History

- 2026-11-29: owner notes taken in (15 items, rulings R1 to R10, agent defaults A1 to A7); Biomancy component sheet
  generated; licenses checked. Nothing built.
- 2026-11-29 (second round): items 16 to 28, rulings R11 to R24, defaults A8 to A12; BOP extras pinned; Biomancy
  behavior breakdown, loot overview, recolors, harvest matrix, decomposer yields; development plan. Nothing built.
- 2026-11-29 (third round): rulings R25 to R28; A7 withdrawn; tendon sprite corrected on the sheets.
- 2026-11-29 (approval prompts): rulings R29 to R52, defaults A13 to A15; loot, Harvesting matrix and Decomposer yields
  approved and written to their CSVs. Nothing built.
- 2026-11-29 (item overview): flesh item sheet added to section 4 (owner, chat 2026-11-29: BOP, FTH and Biomancy items
  in that order, Biomancy simplest to most complex, plus a "vanilla and more" section with bone chunks, broken bones and
  other body-themed items). Nothing built.
- 2026-11-29 (item overview, second round): rulings R53 to R56; fish and Withered Bone yields in the CSV; Frozen Flesh
  removed from the pack; owner's Living Flesh copied to `development/creativeFlesh`; sheet regrouped.
- 2026-11-29 (build start): rulings R57 to R62 (defaults confirmed or replaced, Murmur and whip, whip art, livestock);
  D1 to D7 started.
- 2026-11-29 (after D7): R63 (D1 to D7 defaults approved; small mains 5 subs, promotion at 500), R64 (Heap items hidden
  without Creative Flesh).
- 2026-11-29 (D4 built): Harvesting rename, Uncommon, Creative Flesh's own loot modifier and per-mob tables
  (creative_flesh.md 8). harvest_matrix.csv: R62 extra Bones added to horse, donkey, mule and llama; new column
  `echo_shard`, the Warden 10 % (A13 keeps the shard; the value is an agent default, open for the owner).
- 2026-11-29 (D5 built): flesh mob type, Smite, fire x3, hazard AI, the Flesh Pillager's cutting hits, the section 5
  loot tables (`tools/gen_cf_flesh_loot.py`), Entrails in the Heap (creative_flesh.md 9 and 10). The CSV's Flesh Slice
  counts already hold R33's 4x, except the Cradle's 6-18 (6x the proposal's 1-3); shipped as in the CSV, open for the
  owner. Philip's Ruins bone items in the Harvesting bone roll are optional entries now.

- 2026-12-01 (combined): plan_flesh_that_hates.md merged in as Part F; Part 0 and Part B added; rows `mob-and-block-tweaks #3`, `worldgen/biomes #13` and `#14` and the Part F rows (`#30`, `#38` to `#42`, `creative-delight-members #5`) now point here.

- Part F history (its own plan, 2026-11-25 to 2026-11-29; its "section" and R numbers are Part F's):
  - 2026-11-29: Creative Flesh notes (Part A): new code home; R2, R8, R16, 3.5 and 3.6
  replaced.
  - 2026-11-26: Entrails as a Heap material and the drop review planned into P2 (R11 to R17, A6, A7; sections 3.6, 3.7);
  Sausage Casing pinned to Creative Delight.
  - 2026-11-26: R9 (zombies and piglins on the humanoid list), R10 (leaving flesh cancels the standing conversion); A3,
  A5 confirmed, A4 to the eval; section 7.1 (Entrails and Elastic Tendon uses, 2x2x2 render).
  - 2026-11-25: owner notes taken in (45 items, rulings R1 to R8 by AskUserQuestion, agent defaults A1 to A5); eval instance
  CEPortTesting set up (section 10); flesh item sheet (section 7). Nothing built.

# Part F: Flesh That Hates (mobs, conversions, incubators, Entrails)

Owner notes of 2026-11-25 (chat) turned into a plan, with rounds on 2026-11-26. Section numbers, intake numbers, R1 to R17 and
A1 to A7 here are Part F's own (sections are headed F1 to F12; "section 5.6" in this part means F5.6). The code home is
Creative Flesh (Part A, A3), not Creative Worldgen as first written; the FTH jar stays untouched (AFL 3.0), all changes are our
mixins, data and config. Part A replaced R2, R8, R16 and sections 3.5 and 3.6 (section 13). This part replaces the report's
decisions D1 to D16 where they differ (F8). Biomancy (report section 10) was not part of these notes; it is Part A sections
6, 9 and D8 onward. Test prefix `FTH-` from FTH-27.

## F1. Intake (owner's words, split)

| # | Item (owner's words) | Class | Notes, premise checks |
|---|---|---|---|
| 1 | "add a custom 'flesh' type for all the flesh hates mobs" | clear | New `MobType` instance; every FTH entity's `getMobType()` (all return UNDEFINED today) returns it |
| 2 | "harming, poison, wither, healing, regen, and other effects that affect the player affect the flesh mobs the same way" | premise, true | Only `MobType.UNDEAD` inverts heal and harm and is immune to Poison and Regeneration; a new type behaves like a player by default. Nothing to build beyond not adding the type to any undead check |
| 3 | "smite does extra damage to flesh mobs" | clear | Smite's bonus checks `UNDEAD` only (`DamageEnchantment.getDamageBonus`); a mixin adds the flesh type at the same 2.5 per level |
| 4 | "the extra fire damage should be applied through this mob type" | open -> ruled | Upstream: 3 to 5 extra damage per tick while burning. Ruling R4: fire, burning and lava damage x3 for the flesh type |
| 5 | "flesh mob ai should avoid lava/fire over attacking the player/other mobs" | clear | Highest-priority avoid goal plus pathfinding malus for fire, lava and damage-fire nodes |
| 6 | "flesh mobs will only drop bop flesh items" | open -> pinned | R2: Flesh and Porous Flesh blocks only for now; amounts and extras pinned for a drop review |
| 7 | "none of the flesh that hate blocks are added, and therefore no mob is able to convert blocks" | clear | All 39 blocks (and their items) left out of the registries, as the Heap allowlist does for BOP. Supersedes D1 to D5, D11 |
| 8 | "flesh mobs only spawn in the flesh heap ontop of porus/flesh blocks" | clear | Spawn placement predicate: biome `biomesoplenty:visceral_heap`, block below in `#creativeworldgen:flesh_spawnable` (BOP flesh, porous flesh) |
| 9 | "the only flesh mobs to spawn should be humanoids (small chance), animal, pincher, snacher, small and big incubator (low chance), drifter, herpad, scuttler, cradle (low chance), stretcher (low chance)" | clear | Incubator spawn pool (section 5.6). Natural spawns: R5 |
| 10 | "humanoid pillagers standing on flesh in the flesh biome start to shake like a curing zombie villager and convert to infected pillagers after 10 seconds (configurable)" | clear | Section 4.1 |
| 11 | "villagers and witches convert to random infected humanoids the same way" | clear | Section 4.1 |
| 12 | "large animals turn into the infected animals, small animals turn into the pincher" | open -> ruled | R3: hitbox width 0.9 or more is large |
| 13 | "players killed should also turn to an infected humanoid with the standard corpse behavior" | clear | Corpse mod corpse as usual, plus a flesh humanoid at the death spot |
| 14 | "converting to a flesh mob should have a cloud of red particles over the mobs general size in large chunks fall to the ground" | clear | Section 4.3 |
| 15 | "flesh mobs dont grief blocks" | clear | Cancels the wood and glass removal (Bulwark, Herpad, Scuttler, Stretcher) and the Big Incubator's `/fill ... destroy` |
| 16 | "the humanoid 1-4 kill mechanic is not enabled" | clear | The fourth-kill evolution is off |
| 17 | "each humanoid model is equally likely to spawn when a infected humanoid is spawned" | clear | Variant 0 to 3 uniform on every spawn path |
| 18 | "remove bulwark" | clear | Not registered (entity, egg); out of every pool |
| 19 | "remove the scp610 spawner" | clear | Not registered |
| 20 | "remove flesh infection effect, infection/transformation only happens on death" | clear | Effect, potion and its 4 bottle forms not registered; every procedure that applies it canceled. Supersedes D10, D15 |
| 21 | "fix all the upstream bugs" | clear | Report B1 to B6; B1 (FTH recipes), B3 (block ticks) and B4 (log tags) go away with the blocks |
| 22 | "drop mentions of scp-610 or scp in player facing content" | clear | Names, death messages, egg names, JEI text. Supersedes D12 |
| 23 | "rename 'infected' to 'flesh' on mob names etc." | clear | Section 3.4 |
| 24 | "flesh mob conversion on death only happens if the death occured in the flesh heap" | open -> ruled | R1: and only when a flesh mob is the killer |
| 25 | "investiage flesh items for merging, give a texture preview and put it in the writeup" | clear | Section 7 and the report section 2 |
| 26 | "drop flesh detector" | clear | Not registered. Supersedes D14 |
| 27 | "move mob drops into loot tables" | clear | Entity loot tables `flesh_that_hates:entities/<id>`; procedure drops canceled. Supersedes D16 |
| 28 | "an incubator holds a 'tank' of 'lifeforce' that is refilled when mobs are killed (how unconvertable mobs are consumed)" | clear | Section 5 |
| 29 | "the incubator should claim the chunks in a 3x3 (configurable, default for small incubator)" | clear | 5.1 |
| 30 | "any further incubators should defer to the original incubator, and add 'LF' capacity up to 2 more sub-incubators (configurable, default for small, 5 small incubators for large incubator) with the rest not adding capacity" | clear | 5.2 |
| 31 | "incubators should stay where they are located when chunks are loaded and unloaded" | clear | Persistent; position saved |
| 32 | "large incubators, assuming they float, should spawn floating away from walls in a flesh biome and move slightly upon game load and unload, if no blocks are in the move path" | premise, false -> ruled | Upstream Big Incubator has gravity, speed 0, a 2.8 x 7 hitbox and stands on three legs. R6: it floats, legs dangle |
| 33 | "small incubators that evolve into a big incubator 'promote' a spawned big incubator and becomes the new incubators sub-tank" | clear | 5.8 |
| 34 | "incubators should use lifeforce to spawn new flesh mobs with spawns emerging from floors and walls of flesh where space permits, and normal mob spawning mechanics if unable" | clear | 5.5 |
| 35 | "each mob should have its own cost associated with spawning it" | clear | 5.6 |
| 36 | "incubators have a max spawned cap increased by subs" | clear | 5.3 |
| 37 | "incubators have a small passive lf gain also aided by subs" | clear | 5.3 |
| 38 | "main incubators provides configurable strength, regen, and resistance to flesh mobs configurable distance, differing for small/large main incubator" | clear | 5.7 |
| 39 | "main incubators should have particles showing it to be the main" | clear | 5.9: ring marker |
| 40 | "large floating incubators drip blood/chunk particles that a conversion drops" | clear | 5.9 |
| 41 | "give recommendations for the small incubator" | open -> ruled | R7: pulse and blood drips, on large incubators too |
| 42 | "incubators dont grow with time; instead, a main small incubator with enough stored life force, max subs spawned, and enough total lf spend can spawn and promote a large incubator" | clear | 5.8; the upstream 48000-tick growth is off |
| 43 | "deaths transfer lf to the incubator claimer of the death chunk, not the incubator that spawned the mob" | clear | 5.4 |
| 44 | "despawning flesh mobs should return life force to the incubators that they spawned from" | clear | 5.4 |
| 45 | "build out the port testing instance with the minimum modlist (plus all performance and qol/ui) needed to load the full unedited mods for the flesh that hates, and biomancy (plus my flesh biome nether changes, but these are edited) for eval" | clear | Done 2026-11-25, section 10 |

## F2. Owner rulings

| # | Item (owner's words) | Class | Ruling | Date | Source |
|---|---|---|---|---|---|
| R1 | "flesh mob conversion on death only happens if the death occured in the flesh heap" | open | Only a death whose killer is a flesh mob, inside the Heap; deaths while burning never convert. Other deaths in a claimed chunk give lifeforce | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R2 | "flesh mobs will only drop bop flesh items" | open | Pinned for a drop review; for now BOP Flesh and Porous Flesh blocks only. Replaced 2026-11-29: Flesh Slice, Flesh Tendons, Hair, Pus Bubble and Biomancy items, no blocks (Part A R2, R3) | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R3 | "large animals ... small animals turn into the pincher" | open | Hitbox width 0.9 or more = large (cow, pig, sheep, goat, horse, llama, hoglin); smaller = Pincher (chicken, rabbit, cat, fox, wolf, parrot, frog); two override tags | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R4 | "the extra fire damage should be applied through this mob type" | open | Fire, burning and lava damage x3 for the flesh type (config) | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R5 | "flesh mobs only spawn in the flesh heap" (natural vs incubator spawning) | open | Natural spawns only in chunks no incubator claims, at a low chance, from their own skewed solo-oriented pool (built later); in claimed chunks only incubators spawn | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R6 | "large incubators, assuming they float" | premise | Big Incubators float (no gravity), hover 1 to 3 blocks over the floor away from walls, legs dangle; up to 1 block nudge on chunk load and unload when the path is clear | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R7 | "give recommendations for the small incubator" | open | Small: a red-dust pulse every ~2 s (heartbeat) and rare BOP dripping blood under it; large incubators get the same on top of their blood and chunk drips. Main marker: a slow ring of dark-red dust at mid height | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R8 | FTH Flesh and Cooked Flesh (lose their only source under R2) | open | Pinned with the drop review. Replaced 2026-11-29: Flesh Slice and Cooked Flesh Slice (Part A R5) | 2026-11-25 | AskUserQuestion 2026-11-25 |
| R9 | Which victims count as humanoid (was A1) | open | Player, villager, wandering trader, witch, pillager, plus zombies and their humanoid forms (zombie, husk, drowned, zombie villager) and piglins with theirs (piglin, piglin brute, zombified piglin). Zombified piglins are the Heap's main spawn (weight 100), so flesh-mob kills of them are expected to be the main flesh source | 2026-11-26 | chat 2026-11-26 |
| R10 | Standing conversion when the mob steps off flesh (was A2) | open | Leaving flesh (or the Heap) cancels the conversion; standing on flesh again starts a new 10 s | 2026-11-26 | chat 2026-11-26 |
| R11 | "entrails should have the same block properties as porus flesh" | open | The whole Architects Palette Entrails set (block, slab, stairs, vertical slab) takes Porous Flesh's values; the drip stays, as BOP blood drips instead of water | 2026-11-26 | AskUserQuestion 2026-11-26 |
| R12 | "spawn as long thin veins accross the flesh landscape like calcite lines on mountains and in large globs replacing flesh where not exposed to the air" | open | Veins on every flesh surface: floors, ceilings and cave walls | 2026-11-26 | AskUserQuestion 2026-11-26 |
| R13 | "a source from porus flesh" | open | A cultivation mixing recipe that consumes Porous Flesh; its ingredient set must not overlap the Porous Flesh and Flesh Tendons recipes | 2026-11-26 | AskUserQuestion 2026-11-26 |
| R14 | "most likely a weaker blood mixing" | open | Heated mixing: Entrails -> 100 mB blood | 2026-11-26 | AskUserQuestion 2026-11-26 |
| R15 | "sausage casing cutting?" | open | A Sausage Casing cut from Entrails, required by sausage recipes; pinned as a Creative Delight TODO (which sausage families, the casing art) | 2026-11-26 | AskUserQuestion 2026-11-26 |
| R16 | "removing the elastic tendon from the murmur and moving it to flesh mob loot" | clear | Murmur drops no Elastic Tendon; which flesh mobs drop it is decided with the loot (R17). Replaced 2026-11-29: with Creative Flesh the Murmur drops Biomancy Elastic Fibers and the tendon is hidden (Part A R4) | 2026-11-26 | chat 2026-11-26 |
| R17 | "determinging flesh mob loot, as a plan for phase 2 to be implemented at the same time" | open | The drop review (old P6, R2, R8) moves into P2 and is built with it; the table itself is still pinned (proposal in 3.6) | 2026-11-26 | AskUserQuestion 2026-11-26 |
| A6 | Entrails cultivation recipe | agent default, confirmed 2026-11-29 (AskUserQuestion) | Porous Flesh + Flesh Tendons + 250 mB blood -> 2 Entrails, unheated (3.7) |
| A7 | Entrails veins and globs: density and size | agent default, confirmed 2026-11-29 (AskUserQuestion), tuned in the eval | Values in 3.7; tuned in the eval like A4 |
| A3 | Lifeforce from flesh mob deaths | agent default, confirmed 2026-11-26 (chat) | A killed flesh mob gives 50 % of its spawn cost to the claimer of the chunk; a despawn returns 100 % to its own incubator |
| A4 | Every number in section 6 | agent default, owner evaluates (chat 2026-11-26) | Config values; first guesses to tune in the eval instance |
| A5 | How FTH content is removed | agent default, confirmed 2026-11-26 (chat) | Registry allowlist (the `HeapDeferredRegisterMixin` pattern): left-out ids are never registered, so they cannot appear in saves, JEI or commands. Each upstream procedure that names a left-out id is canceled first |

## F3. Flesh mobs

### F3.1 Roster

| Upstream id | New name | Kept | Notes |
|---|---|---|---|
| `infected_pillager` | Flesh Pillager | yes | Only from the standing conversion (4.1) and incubators; no Overworld spawn (report B2 gone) |
| `scp_6101` | Flesh Humanoid | yes | 4 models, uniform |
| `scp_6102` | Flesh Animal | yes | 2 models, uniform |
| `scp_6103` | Pincher | yes | |
| `scp_6104` | (Bulwark) | no | Not registered |
| `scp_6105` | Snatcher | yes | Pull kept; Call of the Hive on contact and on death kept only if the effect survives (3.3) |
| `small_scp_6106` | Small Incubator | yes | Section 5 |
| `big_scp_6106` | Big Incubator | yes | Floats (R6); no `/fill` on spawn |
| `scp_6107` | Drifter | yes | |
| `scp_6108` | Herpad | yes | Pincher summons come from its incubator's lifeforce (5.6), not free |
| `scp_6109` | Scuttler | yes | |
| `scp_61010` | Cradle | yes | Births come from its incubator's lifeforce (5.6), not free |
| `scp_61011` | Stretcher | yes | |
| `scp_610_spawner` | (Spawner) | no | Not registered |

### F3.2 Flesh mob type

- `FleshMobType.FLESH`, one `MobType` instance; a mixin on each kept entity class returns it from `getMobType()`.
- Tag `#creativeworldgen:flesh_mobs` lists the kept entity types, for other code (Smite, JEI text, spawns).
- Effects: no change needed (intake 2).
- Smite: `DamageEnchantment` type 1 (Smite) adds 2.5 per level against `FLESH` as it does against `UNDEAD`. Enchantment
  Descriptions text for Smite gets "and flesh mobs" through the lang override.
- Fire: a `LivingHurtEvent` handler multiplies damage by `fireMultiplier` (3.0) when the target is `FLESH` and the
  source is fire (`isFire()`: in fire, on fire, lava, hot floor, fireballs). Upstream's per-tick extra damage and the
  burning incubator explosion are canceled.
- AI: every kept mob gets an avoid-hazard goal at priority 0 (flee to the nearest node with no fire or lava within 2
  blocks when one is within 4) and path malus `DAMAGE_FIRE` 16, `DANGER_FIRE` 16, `LAVA` -1 so attack paths go around
  hazards. The Drifter (flying) gets the same malus.

### F3.3 Removed behavior

- Flesh Infection effect, potion (4 forms), every procedure that applies it (hits, raw Flesh, tooth bush, Snatcher).
- Call of the Hive (the effect that makes mobs gather): kept only if it is still applied by something kept; the
  Snatcher's contact and death rolls are the last users. Default: removed with the infection (one fewer effect), the
  Snatcher keeps its pull. Revisit in the eval.
- Fourth-kill evolution, Big Incubator `/fill` on first spawn, wood and glass removal on target pick, block conversion
  under incubators and Snatchers, incubator pack spawns (replaced by section 5), the 48000-tick growth.
- Procedure item drops (moved to loot tables, 3.5).

### F3.4 Names and text

- `lang/en_us.json` override in Creative Worldgen's pack resources: entity names (3.1), spawn eggs ("Flesh Humanoid Spawn
  Egg"), death messages (report B6 fixed: "<player> was torn apart by a Herpad"). No "SCP" or "610" in any player-facing
  string; ids stay (saves).
- Config keys and code may keep the upstream ids.

### F3.5 Drops

> Superseded by Part A section 5 (R2, R3). Kept for history.

- Entity loot tables `data/flesh_that_hates/loot_tables/entities/<id>.json` in Creative Worldgen's data, pack loot
  rules ([loot.md](loot.md)): `killed_by_player`, Looting.
- R2 for now: BOP Flesh and Porous Flesh only. Starting counts keep upstream's spread on Flesh (Pincher 0-1 up to
  Big Incubator 0-6), Porous Flesh 0-1 on the large mobs and incubators. Pinned: the drop review sets the final table and
  decides FTH Flesh and Cooked Flesh (R8).
- XP unchanged (report 3.3.1).

### F3.6 Loot and Elastic Tendon (phase 2, table pinned)

> Superseded by Part A section 5 (loot) and R4 and R59 (Elastic Tendon). Kept for history.

Built with phase 2 (R17); the table waits for the owner. Proposal (player kill, Looting +1 per level on every count):

| Mob | Flesh | Porous Flesh | Entrails |
|---|---|---|---|
| Pincher, Drifter | 0-1 | | |
| Flesh Humanoid, Flesh Pillager, Flesh Animal | 0-2 | | 10 %, 1 |
| Snatcher, Scuttler | 0-2 | 0-1 | 15 %, 1 |
| Herpad, Stretcher, Cradle | 1-3 | 0-1 | 25 %, 1 |
| Small Incubator | 1-2 | 1-2 | 0-1 |
| Big Incubator | 2-4 | 2-3 | 1-2 |

- Elastic Tendon (R16): the Alex's Mobs Murmur pool `murmur_tendon` is removed through the pack loot rules
  ([loot.md](loot.md)); the Murmur keeps its clothing and wool pools. Proposed carriers: Stretcher 0-2 and Snatcher 0-1,
  Looting +1 (the Murmur gave 0-2). It stays the Tendon Whip's only ingredient source.
- Open within the review: FTH Flesh and Cooked Flesh (R8), extras (Flesh Tendons, Eyebulb, Hair, Pus Bubble).

### F3.7 Entrails as a Heap material (phase 2)

Architects Palette (ARR jar, untouched; changes are runtime property edits, tags, mixins and data in our jars).

Block properties (R11), for `entrails`, `entrails_slab`, `entrails_stairs`, `entrails_vertical_slab`:

| Property | Architects Palette now | After (= Porous Flesh) | Where |
|---|---|---|---|
| Strength | copied from a vanilla block | 0.4 | `block_properties.js` (BlockEvents.modification) |
| Sounds | copied | BOP flesh sounds: coral block sounds at pitch 0.5 | same; the SoundType built like BOP's |
| Map color | copied | red terracotta | same |
| Jump factor | 1.0 | 0.5 (honey, as Porous Flesh) | same |
| Walk tier | BlockRunner `spongy` | `very_sticky` | `blocktags.js` (out of the spongy pattern, into very_sticky) |
| Slowdown on step | none | x0.95 horizontal (BOP `FleshBlock.stepOn`) | mixin on `DrippyBlock`, `DrippySlabBlock`, `DrippyVerticalSlabBlock` and the stairs class, in Creative Worldgen |
| Wall slide | no | yes | `creativecompat:wall_slide` tag |
| Cave carving | no | `#minecraft:nether_carver_replaceables` | `visceral_heap.js` tags |
| Tool | axe (Architects Palette) | none, as Porous Flesh (hand-breakable at 0.4) | `global.tags` remove from `mineable/axe` |
| Drip | vanilla dripping water from the underside | BOP `dripping_blood` | mixin on `DrippyBlock.doParticleEffect` |
| Item Physic family | `produce` | `organic` (with Porous Flesh) | `physics/family` tags |

Worldgen (R12, A7; Creative Worldgen data, on only with BOP and Architects Palette loaded):

- Veins on floors and ceilings: a narrow noise band in the Heap's surface rule, the way vanilla stony peaks paint calcite
  (`tools/gen_visceral_heap.py` emits it before the flesh rules): a dedicated noise, band width about 0.02 so lines are
  1 to 2 blocks wide and long, 1 to 3 blocks deep; about 3 % of the floor and ceiling surface.
- Veins on cave walls: the surface rule does not reach walls, so a placed feature (Heap only, every chunk) walks the same
  noise across exposed flesh wall faces and swaps the face block and 1 to 2 behind it to Entrails, giving the lines on
  walls that continue the floor and ceiling bands.
- Globs: an ore feature, target `biomesoplenty:flesh` and `porous_flesh`, size 48, `discard_chance_on_air_exposure`
  1.0 (never touches air), 3 per chunk over the Heap's height range.
- Locate and the Heap's tests: SQ-VH-06 (all-flesh interior) learns Entrails as a Heap block.

Recipes (Visceral Heap recipes, `kubejs/data/creativeworldgen/kubejs/recipes/visceral_heap.js`, values in
[plan_flesh_recipes.md](plan_flesh_recipes.md)):

| Recipe | Ingredients | Result |
|---|---|---|
| Entrails cultivation (R13, A6) | Porous Flesh + Flesh Tendons + 250 mB blood, mixing, unheated | 2 Entrails (the Porous Flesh is consumed) |
| Entrails blood (R14) | Entrails, heated mixing | 100 mB blood |
| Warping (Architects Palette) | Rotten Flesh Block through a Nether portal | Entrails (kept) |
| Entrails set | slab, stairs, vertical slab (Architects Palette) | kept |

Overlap check for the mixer (a basin runs the first recipe whose ingredients it holds; no recipe's ingredient set may be
contained in another's):

| Recipe | Items | Fluid | Contained in another? |
|---|---|---|---|
| Flesh cultivation | 2 Porous Flesh, 2 Flesh | 1000 mB plant oil | no (only one with oil) |
| Porous Flesh cultivation | 2 Flesh Tendons, 1 Flesh | 250 mB blood | no (Entrails cultivation has no Flesh) |
| Entrails cultivation | 1 Porous Flesh, 1 Flesh Tendons | 250 mB blood | no (Porous Flesh cultivation has no Porous Flesh) |
| Blood recipes (heated) | 1 of Flesh, Porous Flesh, Flesh Tendons or Entrails | none | single-item heated recipes: a heated basin holding a cultivation set may melt one item first; same as today with Flesh |

No loop gains blood: 1 Porous Flesh (500 mB) + 1 Flesh Tendons (250 mB) + 250 mB -> 2 Entrails (200 mB).

Sausage Casing (R15): cutting Entrails into casings that sausage recipes need is the pinned Creative Delight row
`creative-delight-members #5`, not part of this plan's build.

## F4. Conversions

### F4.1 Standing conversion (living things on flesh)

- Who: Pillager -> Flesh Pillager; Villager, Witch, Wandering Trader -> Flesh Humanoid (random model). Zombies and piglins
  are not on this list (they convert only on death, 4.2).
- When: in the Heap, standing on BOP Flesh or Porous Flesh. Checked every 20 ticks.
- Then: a `converting` flag (synced) makes the mob shake like a curing zombie villager (client render mixin reads the
  flag), for `standConvertTicks` 200 (10 s, config). Stepping off flesh or leaving the Heap cancels it (R10);
  standing on flesh again restarts the full time. At 0: conversion (4.3).
- Lifeforce: none (the converted mob belongs to the claim's incubator for despawn refunds only if it later spawns
  from one; standing conversions are owned by no incubator).

### F4.2 Death conversion

- Only when the killer is a flesh mob and the victim dies inside the Heap (R1); never while the victim burns.
- Humanoids (R9: players, villagers, wandering traders, witches, zombies, husks, drowned, zombie villagers, piglins,
  piglin brutes, zombified piglins) -> Flesh Humanoid, random model; Pillager -> Flesh Pillager.
- Animals (`Animal` subclasses): hitbox width 0.9 or more -> Flesh Animal, random model; below -> Pincher (R3). Override
  tags `#creativeworldgen:flesh_converts/large` and `/small`.
- Players: the Corpse mod makes its corpse as usual (items, [plan_corpses.md](plan_corpses.md)); a Flesh Humanoid spawns
  at the death spot as well.
- Any other victim (and any death a conversion does not cover) gives lifeforce to the claimer of the chunk (5.4).

### F4.3 Conversion effect

- Server sends one packet; the client spawns, over the old mob's hitbox: red dust (count by hitbox volume, about 40 per
  cubic block, max 400) and BOP flesh item-break particles (`ItemParticleOption` of `biomesoplenty:flesh`) that fall
  with gravity, scaled 2x for "large chunks", plus a short flesh squelch (an existing sound, chosen in the build).
- The old mob is discarded and the new one placed at the same spot and rotation, with its custom name kept.

## F5. Incubators and lifeforce

### F5.1 Claims

- A main incubator claims a square of chunks centered on its own: radius 1 (3 x 3) for a small main, 2 (5 x 5) for a
  big main (config).
- Claims live in a `SavedData` on the Nether level: per incubator its UUID, position, size, LF, LF spent, subs, spawned
  mob UUIDs. Chunk -> claimer is a map built from it, so an unloaded incubator still owns its chunks.
- Claims never overlap. An incubator that appears inside a claimed chunk becomes a sub of that claimer (5.2), whatever
  its size; a big incubator placed by a command or egg inside a small main's claim also defers.

### F5.2 Subs

- A sub belongs to the main that claims its chunk. Up to `maxCapacitySubs` subs add capacity (small main 5, big main 5; Part A R63
  2026-11-29, was 2 for small); further subs exist but add nothing. A small main's own spawns pick no incubator once it
  has 5 subs (Part A R63, was 4); its sixth incubator is the Big Incubator of a promotion (5.8).
- A sub that dies is removed from the main's list. When the main dies, the oldest sub becomes the new main (its own
  size's claim), and the rest re-defer to it, or become mains where its claim does not cover them.

### F5.3 Tank, gain, cap

| Value | Small main | Big main | Per sub (counted subs only) |
|---|---|---|---|
| Capacity (LF) | 200 (700 with 5 counted subs, Part A R63) | 1000 | +100 (small sub), +200 (big sub) |
| Passive gain (LF per minute, only while the main's chunk is loaded) | 2 | 6 | +1 |
| Spawned cap (alive mobs it spawned) | 4 | 10 | +2 |

### F5.4 Lifeforce in and out

- In: a non-converting death inside a claimed chunk adds the victim's max health x `lfPerHealth` (1.0) to the claimer,
  whoever spawned the victim. A killed flesh mob adds 50 % of its spawn cost (A3). Item, XP and player deaths count the
  same way (players: 20 at default health) unless they converted.
- Out: spawning (5.6) and promotion (5.8).
- Refund: a flesh mob that despawns returns 100 % of its cost to the incubator that spawned it, if that incubator is
  alive. Incubators themselves never despawn.
- LF is capped at capacity; overflow is lost.

### F5.5 Spawning

- Every `spawnInterval` 200 ticks, a main (or a sub, drawing on the main's tank) tries one spawn when: LF >= the
  picked mob's cost, alive spawned count < cap, a player within 64 blocks.
- Placement, first try: a random BOP Flesh or Porous Flesh face (floor or wall) within the claim, near the incubator
  (16 blocks), with room for the mob on the open side; the mob emerges: it starts inside the face, moves out over 20
  ticks with flesh particles, takes no damage while emerging.
- Fallback: vanilla placement rules (`NaturalSpawner.isValidSpawnPostitionForType` and the mob's spawn rules) on flesh
  floor in the claim.
- In claimed chunks no natural flesh spawn happens (R5).

### F5.6 Spawn pool and costs

| Mob | Weight | Cost (LF) | Notes |
|---|---|---|---|
| Pincher | 20 | 10 | Also the Herpad's summon (paid from the claim's tank) |
| Drifter | 14 | 15 | Flying: emerges from walls and ceiling too |
| Flesh Animal | 16 | 20 | |
| Flesh Humanoid | 6 (small chance) | 25 | Random model |
| Snatcher | 10 | 30 | |
| Scuttler | 10 | 40 | |
| Herpad | 8 | 80 | |
| Stretcher | 3 (low) | 60 | |
| Cradle | 3 (low) | 100 | Births paid from the claim's tank: each birth costs that mob's cost |
| Small Incubator | 2 (low) | 150 | Spawns as a sub of this main |
| Big Incubator | 1 (low) | 600 | Spawns as a sub; floats (5.10); a big main's pool only. Small mains get big ones only by promotion (5.8) |

### F5.7 Buffs from a main

| | Small main | Big main |
|---|---|---|
| Radius (blocks) | 16 | 32 |
| Strength | I | II |
| Regeneration | I | I |
| Resistance | none | I |

Applied every 40 ticks for 60 ticks to flesh mobs in range (ambient, no particles); all config. Upstream's Strength II at
50 blocks and the screen shake are replaced.

### F5.8 Promotion

- A small main that has LF >= 90 % of capacity, `maxCapacitySubs` subs, and LF spent in total >= `promoteSpent` (2000)
  spends `promoteCost` (500) and spawns a Big Incubator floating in open space within its claim (5.10).
- The big one becomes the main (claim grows to 5 x 5, its tank starts with the small main's remaining LF); the old main
  becomes its sub, and the old subs become the big main's subs.
- No growth with time.
- D7 (2026-11-29) shipped `promoteCost` 300 because a small main's full tank was 400 (200 + 2 x 100 subs). Part A R63
  (owner, 2026-11-29): 5 counted subs, so the full tank is 700, the fill needs 630 and `promoteCost` is 500 again.

### F5.9 Particles

| Who | Look |
|---|---|
| Every incubator | Red-dust pulse every ~2 s at the sac (heartbeat); rare BOP `dripping_blood` under it (R7) |
| Big incubators, in addition | Steady BOP blood drips and falling flesh chunks (the conversion's item particles, 4.3) under the mass |
| Mains, in addition | A slow ring of dark-red dust circling at mid height (R7) |

### F5.10 Big Incubator floating

- No gravity, `noPhysics` false (blocks still collide), no knockback (upstream 1000 resistance kept).
- Placement: open column over flesh floor, mass 1 to 3 blocks above the floor, 3 blocks of air from any wall on the
  sides; the legs hang (R6).
- On chunk load and unload: a random nudge of up to 1 block (any direction), only if the moved hitbox is free.

### F5.11 Persistence

- Incubators are persistent (`setPersistenceRequired`), saved with their UUID; the `SavedData` keeps position, claims and
  tank while the chunk is unloaded.

## F6. Config (`creativeworldgen-common.toml`, `[fleshHeap]`)

> Now `creativeflesh-common.toml` (Part A section 13).

Every number in sections 3.2, 4 and 5 is a config value with the default given there (A4): `fireMultiplier`,
`standConvertTicks`, `largeAnimalWidth`, claim radius, capacity, gain, cap, subs, per-sub adds, `lfPerHealth`,
flesh-death share, spawn interval and range, weights and costs, buff radius and levels, promotion thresholds.
`configs_edited/` copy once the owner tunes it.

## F7. Flesh items (merge study)

![Flesh items](flesh_that_hates/flesh_items.png)

| Item | Source now | Use | Merge proposal |
|---|---|---|---|
| FTH Flesh (food 1 / 0.1, infects) | FTH mob drops only | Food | R8 pinned: no source once drops are BOP-only; candidates: drop it, or a raw food butchered from BOP Flesh |
| FTH Cooked Flesh (6 / 0.4) | smelting FTH Flesh | Food | R8 pinned with it |
| FTH Flesh Detector | crafted | Finds SCP mobs | Dropped (intake 26) |
| BOP Flesh, Porous Flesh (blocks) | Heap ground | Crush and blood recipes ([plan_flesh_recipes.md](plan_flesh_recipes.md)) | The flesh mob drops (R2) |
| BOP Flesh Tendons, Eyebulb, Hair, Pus Bubble | Heap features | Crush pools | Candidates for the drop review |
| Biomancy Flesh Bits, Living Flesh, Sinew, Bone Fragments, Elastic and Tough Fibers, Biotic Matter | Biomancy mob loot and decomposing | Biomancy crafting | Outside these notes (report section 10); Flesh Bits is the nearest twin of FTH Flesh |
| Rotten Flesh | zombies | Food, Prepared Flesh | none |
| Prepared Flesh (`jrftl:`), Prepared Flesh Block | crafted from Rotten Flesh | Leather line | none |
| Rotten Flesh Block, Entrails (Architects Palette) | crafted; Entrails only by Architects Palette "warping" (a Rotten Flesh Block through a Nether portal) | Building (7.1) | Entrails is the look-alike of BOP Flesh; none |
| Elastic Tendon (Alex's Mobs) | Murmur drop only (underground caves, 0-2, Looting +1) | Tendon Whip (7.1) | Look-alike of BOP Flesh Tendons; none |

No item merge is proposed until the drop review: the only real duplicate is FTH Flesh against Biomancy Flesh Bits, and
both may leave.

### F7.1 Entrails and Elastic Tendon

![Entrails and BOP Flesh, 2x2x2](flesh_that_hates/entrails_cube.png)

| Item | How it is made | What uses it | Other behavior |
|---|---|---|---|
| Rotten Flesh Block (Architects Palette) | 9 Rotten Flesh, shapeless | Warping into Entrails | BlockRunner spongy tier |
| Entrails (Architects Palette, block) | Only warping: a Rotten Flesh Block thrown into a Nether portal (`architects_palette:warping`, Nether as target) | Its own building set: Entrails Slab (3 -> 6), Stairs (6 -> 4), Vertical Slab (3 slabs -> 3, back to a slab); no other recipe, no loot | Drips (vanilla dripping-water particles) from its bottom face when the block below is open; BlockRunner spongy tier; Item Physic `produce` family |
| Elastic Tendon (Alex's Mobs) | Murmur drop only, 0 to 2, Looting +1; no recipe | Tendon Whip only (2 Elastic Tendon, 3 Dropbear Claw, 1 wooden rod); no other recipe, trade or loot use | Animated item texture; Item Physic `organic` family |

Neither is used by any pack script or recipe of ours. Entrails is a decoration end-product; Elastic Tendon is a single-use
ingredient.

## F8. What this changes in the report

| Report decision | Now |
|---|---|
| D1 to D5, D11 (blocks, generation, spread) | No FTH blocks at all (intake 7) |
| D6 (natural spawns) | R5: unclaimed chunks only, own pool (later); incubators otherwise |
| D7 (conversions S5 to S7) | R1: flesh-mob kills in the Heap; S6 (infection death) and S7 (incubator hatching) gone |
| D8 (mobs leaving the Heap) | Unchanged: allowed, they convert nothing outside |
| D9 (Infected Pillager) | No natural spawn; standing conversion only (4.1) |
| D10, D15 (infection, potion) | Removed |
| D12 (SCP names) | Removed from player text |
| D13 (Flesh values) | Pinned (R8) |
| D14 (Flesh Detector) | Removed |
| D16 (loot tables) | Now, BOP items (3.5) |

## F9. Work rows and order

| Phase | Work | Row |
|---|---|---|
| P0 | Eval instance: owner plays the unedited mods (section 10) | `mod-integration #30` log |
| P1 | Registry allowlist and procedure cancels: blocks, Bulwark, Spawner, effects, potion, detector out; no griefing, no `/fill`, no evolution, no growth; names and lang; upstream bug fixes | `mod-integration #38` |
| P2 | Flesh mob type, Smite, fire x3, hazard AI; loot tables with the drop review (3.6, R17), Elastic Tendon off the Murmur (R16); Entrails as a Heap material (3.7: properties, veins and globs, recipes) | `mod-integration #39` |
| P3 | Conversions: standing (4.1), death (4.2), effect (4.3) | `mod-integration #40` |
| P4 | Incubators: claims, subs, tank, spawning and emergence, buffs, promotion, floating, particles | `mod-integration #41` |
| P5 | Natural spawns in unclaimed chunks: own skewed solo pool (R5, owner designs later) | `mod-integration #42` |
| P6 | (merged into P2 on 2026-11-26, R17) | `mod-integration #43` |

Order: P1 before everything (removed ids crash procedures that still run); P2 before P3 (conversions need the type
tag); P4 after P3 (deaths feed tanks). Each phase adds its scratch rows to `rows/FTH.qb` when built.

## F10. Eval instance (CEPortTesting, set up 2026-11-25)

The ATLauncher instance `CEPortTesting` (Forge 43.3.9) now loads the unedited Flesh That Hates 1.0.1 and Biomancy
2.3.2.0 jars with the pack's Heap (Creative Worldgen with BOP and its containment):

- 75 jars in its `mods/`, every mandatory dependency present (static check of each `mods.toml`). Not booted yet.
- The minimum set: FTH, Biomancy, GeckoLib 3.1.40, BOP 17.1.2.544, Creative Worldgen (nests the TerraBlender stub)
  with what it requires: Creative Common, Compat and Loot, KubeJS, Rhino, Architectury, LootJS, and the 17 world
  generation mods Creative Worldgen marks as required (Terralith, Nullscape, Tectonic, the YUNG's set and its API,
  Towns and Towers, Philip's Ruins, Moog's End Structures, Hopo's ruins, Volcanic Caverns, Villages and Pillages,
  Geophilic Reforged).
- Performance: ModernFix, FerriteCore, MemoryLeakFix, EntityCulling, ImmediatelyFast, Rubidium and Rubidium Extra,
  Clumps, Packet Fixer, Debugify, FastFurnace and FastWorkbench, Async Locator.
- QoL and UI: JEI, JEED, Just Enough Resources and Breeding, WTHIT and Harvestability, AppleSkin, Controlling, Mouse
  Tweaks, Durability Tooltip, Mod Name Tooltip, Legendary Tooltips, Enchantment Descriptions, Highlighter, Xaero's
  Minimap, World Map and Zoomout, BetterF3, Better Third Person, Clear Void, Lava Clear View, Spyglass Improvements,
  Cherished Worlds, Detail Armor Bar, Chunky; with their libraries (Bookshelf, Placebo, Iceberg, Prism, Cloth Config,
  Bad Packets, SuperMartijn642's Config Library).
- Configs from the pack: `creativeworldgen-common.toml`, `modernfix-mixins.properties`, `debugify.json`, and
  `kubejs/generation_scripts/worldgen/` (the biome layout the Heap's share needs). The instance's old copies and its
  stale `creativecommon-1.2.0.jar` are in `CEPortTesting/disabledmods/fth_eval_parked/`.
- Creative Worldgen requires the 17 world generation mods (owner rule), so they cannot be left out while the Heap is.
- Eval tips: `/locate biome biomesoplenty:visceral_heap` in the Nether; FTH mobs need `/summon` or eggs (upstream spawns
  only the Pillager naturally); `/gamerule enableFleshGrow false` shows the Heap without spread.

## F11. Tests (drafted, run once built)

- [ ] **FTH-27 Flesh type:** `/summon` each kept mob, `/data get entity` via a probe of `getMobType()` -> flesh for all 12
- [ ] **FTH-28 Effects:** splash Harming, Healing, Poison, Regeneration, Wither on a Scuttler -> Harming hurts, Healing heals, Poison and Wither damage, Regeneration heals (as on a player)
- [ ] **FTH-29 Smite:** Smite V iron sword against a Scuttler -> 12.5 more damage than an unenchanted one
- [ ] **FTH-30 Fire x3:** Herpad in fire, damage per hit logged -> 3x the vanilla fire damage, no extra per-tick damage, a burning incubator does not explode
- [ ] **FTH-31 Hazard AI:** Pincher with a player behind a lava strip -> walks around or stops, never enters lava
- [ ] **FTH-32 Removed content:** registry dump -> no FTH block, no Bulwark, no Spawner, no Flesh Infection, Call of the Hive, potion or Flesh Detector; JEI shows none
- [ ] **FTH-33 Names:** every FTH name, egg and death message -> no "SCP", "610" or "Infected"
- [ ] **FTH-34 No griefing:** Herpad, Scuttler, Stretcher target a player behind oak and glass for 5 minutes; Big Incubator egg in a 3-high room -> no block removed
- [ ] **FTH-35 Standing conversion:** villager, witch, pillager on BOP Flesh in the Heap -> shake, convert after 10 s with the red cloud and falling chunks; on netherrack -> nothing; pushed off flesh at 5 s -> shaking stops, no conversion; back on flesh -> a new full 10 s
- [ ] **FTH-36 Death conversion:** Pincher kills a villager, a zombified piglin, a husk, a cow, a chicken in the Heap -> Flesh Humanoid (x3), Flesh Animal, Pincher; same kills outside the Heap or by a player -> no conversion
- [ ] **FTH-37 Player death:** a flesh mob kills a player in the Heap -> Corpse mod corpse with the items and a Flesh Humanoid beside it
- [ ] **FTH-38 Humanoid models:** 400 Flesh Humanoids from eggs -> each of the 4 models near 25 %
- [ ] **FTH-39 Claims and subs:** small incubator, then 4 more in its 3 x 3 -> one main, 2 counted subs, 2 uncounted; capacity 400
- [ ] **FTH-40 Persistence:** incubators in unloaded chunks, server restart -> same positions, same tank, same claims
- [ ] **FTH-41 Lifeforce:** kill a zombified piglin and a flesh mob in a claimed chunk spawned by another incubator -> the claimer gains 20 and half the flesh mob's cost; a despawned flesh mob refunds its spawner
- [ ] **FTH-42 Spawning:** a main with LF waits -> mobs emerge from flesh floor and walls within the claim, never above the cap, each spawn debits its cost
- [ ] **FTH-43 Buffs:** flesh mob 10 and 20 blocks from a small main -> Strength I and Regeneration I at 10, nothing at 20
- [ ] **FTH-44 Promotion:** small main at full tank, 2 subs, 2000 spent -> a floating Big Incubator appears, becomes main, the small one its sub, claim 5 x 5
- [ ] **FTH-45 Floating:** Big Incubator spawn -> hovers 1 to 3 blocks up, 3 blocks from walls; repeated chunk unloads -> moves at most 1 block per load, never into blocks
- [ ] **FTH-46 Particles:** main and sub incubators of both sizes -> pulse and drips on all, chunk drips on big ones, the ring only on mains
- [ ] **FTH-47 Natural spawns:** claimed chunk vs unclaimed chunk over 20 minutes -> no natural flesh spawn in the claimed one
- [ ] **FTH-48 Loot:** kill each mob with Looting III -> only BOP Flesh and Porous Flesh, counts in the loot table's range
- [ ] **FTH-49 Murmur:** kill 50 Murmurs with Looting III -> no Elastic Tendon; clothing and wool drop as before
- [ ] **FTH-50 Entrails properties:** break, walk, jump and wall-slide on Entrails and its slab next to Porous Flesh -> same break time by hand, same sounds, same jump height and slowdown, wall slide works; the underside drips blood
- [ ] **FTH-51 Entrails veins:** fly 500 blocks through a Heap -> thin long Entrails lines on floors, ceilings and cave walls, about 3 % of the surface
- [ ] **FTH-52 Entrails globs:** probe 100 Heap chunks -> Entrails globs inside flesh, none touching air
- [ ] **FTH-53 Entrails recipes:** mixer with Porous Flesh, Flesh Tendons, 250 mB blood -> 2 Entrails; with 2 Flesh Tendons, Flesh, 250 mB blood -> Porous Flesh (no Entrails); heated basin with Entrails -> 100 mB blood

# Part B: Related rows, built foundation and unplanned notes

## B1. Built foundation (reference, not open work)

| Doc | What it holds | Moves behind CF (section 3) |
|---|---|---|
| [plan_visceral_heap.md](plan_visceral_heap.md), [visceral_heap.md](visceral_heap.md) | The Heap from the real BOP jar: TerraBlender stub, registry filter and allowlist, biome placement, surface rule | Heap entries, biome and surface rule |
| [plan_flesh_recipes.md](plan_flesh_recipes.md) | Crush, blood and cultivation recipes for every Heap block (tests SQ-FLR, CQ-FLR) | Flesh recipes |
| [plan_corpses.md](plan_corpses.md) (closed) | Ancient Remains in the Heap (`corpses #7`) | Ancient Remains |

## B2. Flesh rows that stay in other plans

| Row | Plan | Item |
|---|---|---|
| `corpses #7` | [plan_1.3.1.md](plan_1.3.1.md) | Heap Ancient Remains |
| `tooling/scratch-1115-follow-ups #16` | [plan_combined_other_jars.md](plan_combined_other_jars.md) | Heap spill into the warped forest: look in game |
| `tooling/scratch-1115-follow-ups #18` | [plan_1.3.1.md](plan_1.3.1.md) | Acid from rotten flesh and spider eyes in water (compare Part A B-g, acid) |
| `worldgen/biomes #15` | [plan_easy_fixes_1122.md](plan_easy_fixes_1122.md) | Broken Bone and Bone Chunk pressing, milling, crushing (Part A R47 touches the same items) |
| `gameplay/blockrunner #8` | none | Heap flesh walk speeds (Entrails joins, Part F 3.7) |
| `largecontent/mod-additions #44` | none | Hostile Delight item removal; Frozen Flesh (Part A R55, test HTD-32) |

## B3. Owner notes not yet taken in: "flesh 2.0" (scratchpad, 2026-12-01)

Recorded as written; no intake yet (skill `intake` runs before anything is built). Nothing here is ruled or planned.

- Entrails as a passable block: honey-like slowdown, inside-texture rendering on faces and crossed planes, scrolling overlay (direction follows movement), crouch to sink and jump to rise while fully inside, gravity unchanged otherwise, mobs do not path through, falling through slows and reduces fall damage by speed (single block stops fall damage without bounce; a following block continues the calculation; a solid block deals the damage), horizontal momentum (elytra) too, every value configurable.
- Bile: a fluid that spawns as a block in the Heap, acid damage; some FTH mobs spit bile.
- Crimson mosquitos in the Heap.
- Huge bone pillars and more bone features.

Conflicts and overlaps to rule at intake:

| Note | Meets | Question |
|---|---|---|
| Passable Entrails | Part F 3.7 / R11: Entrails takes Porous Flesh's block values (hand-breakable, wall slide, very_sticky tier, jump factor 0.5, slab, stairs, vertical slab, veins and globs in worldgen) | Replace the solid block, add a second passable block, or make only the veins and globs passable; the slab, stairs and vertical slab have no passable form |
| Passable Entrails | Part F F5.10 (floating Big Incubators) and worldgen globs inside flesh | Globs are inside flesh and never touch air, so only veins on surfaces matter |
| Bile fluid | Part A 6.3 (Bile Gland stays) and B-g (Biomancy acid: orifices make unlimited sources, Corrosive ignores hurt immunity); `tooling/scratch-1115-follow-ups #18` | One acid system or two; Biomancy bile and acid are D8's containment topic |
| FTH mobs spit bile | Part F 3.3 (no infection effect) and the mob roster | A new attack on kept mobs; which ones |
| Bone pillars | Heap Ancient Remains (`corpses #7`), Part A bone items | Same bone-item loot set or new |
| Mosquitos | Part F R5 and the spawn pool | A new mob, so needs its own plan rows |

