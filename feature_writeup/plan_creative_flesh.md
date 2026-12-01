# Creative Flesh: plan (2026-11-29)

<!-- generated:status_index begin open_work sha1=a58a38997b3e -->
**Open work** (generated from `todo/rows/*.csv` by `tools/status_index.py`; change a row with `tools/todo.py`). Status: 15 open TODO rows (Planned 1, Pinned 5, Testing 9), 0 Complete.

| Id | Status | Tests | Change |
|---|---|---|---|
| `mod-integration #58` | Planned | S | Creative Flesh: double the Cradle gland drops (Bile Gland 0-4, Toxin Gland 40 percent) |
| `biomes #17` | Pinned |  | BOP webs spawn in infested caves |
| `mob-and-block-tweaks #2` | Pinned |  | Web blocks in biome tweaks |
| `mod-integration #50` | Pinned | S C | Biomancy engineering integration when Creative Engineering is installed |
| `mod-integration #57` | Pinned | S | Biomancy flesh blob drops: Harvesting parts, looked at together with Biomancy crafting mechanics |
| `wild-flowers #1` | Pinned |  | Biomes O' Plenty tweaks: large lily pads, lotus and swamp flowers |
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

Owner notes of 2026-11-29 (chat, two rounds) turned into a plan. Nothing built; the development plan with its decision
gates is section 12. This plan sits on top of [plan_flesh_that_hates.md](plan_flesh_that_hates.md) (flesh mobs, conversions,
incubators, Entrails) and replaces it where they differ (section 13). Investigation:
[flesh_that_hates.md](flesh_that_hates.md). Biomancy sheet:
[flesh_that_hates/biomancy_components.md](flesh_that_hates/biomancy_components.md). Biomancy behavior:
[flesh_that_hates/biomancy_behavior.md](flesh_that_hates/biomancy_behavior.md). Approved data tables:
[flesh_loot.csv](flesh_that_hates/flesh_loot.csv),
[harvest_matrix.csv](flesh_that_hates/harvest_matrix.csv), [decomposer_yields.csv](flesh_that_hates/decomposer_yields.csv).
Test prefix `FTH-` (FTH-54 onward).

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
| 8 | "worldgen hold the bop sub/src mod and enables some of its features (cobwebs, large lily pads, etc marked elsewhere)" | open -> ruled | R7; marks found in rows `biomes #17`, `wild-flowers #1`, `mob-and-block-tweaks #2`, [plan_passthrough.md](plan_passthrough.md) (hanging cobweb is `vine` tier). Premise in section 10 |
| 9 | "creative flesh enables the flesh biome generation, entrails veins" | clear | Heap biome and surface rule; Entrails as planned (plan_flesh_that_hates.md 3.7) |
| 10 | "includes fth and its tweaks" | open -> ruled | R1: required dependencies, after the license check (section 11) |
| 11 | "adds biomancy and its engineering integration if creative engineering is installed" | open -> pinned | Biomancy comes with CF (R1); the integration itself is pinned (R8) |
| 12 | "fth mobs should drop flesh, tendons, hair, and pus bubbles" | open, conflict -> ruled | R2, R3; replaces plan_flesh_that_hates.md R2 and the 3.6 proposal |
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
| A3 | BOP containment (registry and file allowlist) stays in Creative Worldgen; Heap entries, biome, surface rule and flesh recipes switch on only when `creativeflesh` loads. FTH and Biomancy mixins and data live in CF (plan_flesh_that_hates.md named Creative Worldgen as the code home) |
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
the `CEPortTesting` instance (plan_flesh_that_hates.md section 10): it has unedited Flesh That Hates and Biomancy, BOP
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
| D2 | FTH removals: blocks, Bulwark, Spawner, effects, griefing, growth; names; upstream bugs | `#38` | none (FTH plan R1 to R17) | D1 | registry and lang clean | FTH-32 to -34, -38 |
| D3 | Items: slices, slicing, food values, recolors, Flesh Bits and Sinew merges, tendon swap, meat yields | `#48`, `#49`, `#52` to `#56` | none | D2 | JEI shows no Flesh Bits, Sinew or Elastic Tendon | FTH-56 to -58, -60 to -62 |
| D4 | Harvesting: rename, rarity, loot modifier, per-mob tables, vanilla matrix | `#51` | none | D1, D3 (item ids) | drops match the matrix | FTH-63, -64 |
| D5 | Flesh mob type, Smite, fire, hazard AI, FTH loot tables, Entrails | `#39` | none | D2, D4 | each mob drops its table | FTH-27 to -31, -50 to -53, -59 |
| D6 | Conversions in the Heap | `#40` | none | D5 | FTH plan section 4 | FTH-35 to -37 |
| D7 | Incubators: claims, lifeforce, spawning, buffs, promotion | `#41` | FTH plan numbers (A4 there) | D6 | FTH plan section 5 | FTH-39 to -46 |
| E1 | In-game analysis of Biomancy with the flesh mods (section 9); can run at any time | `#30` | owner plays | eval instance | a ruling or "keep" for B-a to B-i | none |
| D8 | Biomancy containment: spread, cradle, acid, serums, trades, hidden items, bugs | `#30` | E1 rulings, report B2 to B11 | D1, E1 | no spread outside the rules | FTH-18 to -25, redrafted |
| D9 | Biomancy in the Heap: features and spawns | `#30` | D8 | D8 | features in the Heap only | redrafted |
| D10 | Natural flesh spawns | `#42` | owner designs the pool | D7 | FTH plan R5 | FTH-47 |
| D11 | Eval and tuning: slice economy, drop rates, incubator numbers | none | owner plays | D7 | owner accepts | none |
| D12 | Release: project pages, credits, changelog, modlist rows | none | D11 | all | staged | none |
| pinned | Biomancy engineering integration; Biomancy crafting tree balance | `#50` | owner unpins | D8 | | |
| pinned | BOP expansion (Creative Worldgen) | `biomes #17`, `wild-flowers #1`, `mob-and-block-tweaks #2` | owner unpins | none | | |

Rows are `mod-integration` unless named. Order within D3 and D4 matters: the merged ids must exist before any table
names them.

## 13. Changes to the FTH plan and report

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

FTH-48 and FTH-49 of the FTH plan are replaced by FTH-59 and FTH-58.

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
