# Caves and Chasms integration plan (2026-12-06)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find "" --plan plan_caves_and_chasms.md --open`. Open decisions:
[plan_caves_and_chasms_decisions.md](plan_caves_and_chasms_decisions.md).

## Sources

| Source | State |
|---|---|
| `disabledmods/caverns_and_chasms-1.19.2-1.0.2.jar` | the 1.19.2 jar to enable; Forge, Blueprint dependency |
| `DecompiledMods/caverns_and_chasms-1.21.1-3.0.1.jar` | 1.21.1 NeoForge, same Abnormals license; the feature source for backports (tin, copper tier, packing container, trial token, caviar, soul silver, sanguine tiles) |
| Licensing | Abnormals License 1.0 ([mooblooms.md](mooblooms.md) 4.0): both jars are donors only (R40); nothing copied into our jars; palettes come from usable items, not C&C textures |

Premise check 2026-12-06: the 1.0.2 jar has no tin, no copper tools or armor and no packing container; it does have rats,
silver, necromium and sanguine armor. 3.0.1 has all of these. DecompiledMods/alexscaves-2.0.2.jar (1.20.1, LGPL) is not
part of this plan.

## Architecture

- **Creative Abnormal** (new mod): detects every loaded Abnormals mod and applies the strips and changes that give a
  license-compliant base state. Compliance layer only. Row `creative-abnormal #1`.
- **Content changes go to the owning Creative mod:** food in Creative Delight, generation in Creative Worldgen and Creative
  Caves, brewing in Creative Brewing, gear in Creative Equipment (ids follow the owning jar).
- **Creative Caves** (new submod of Creative Worldgen, nested like Creative Brewing): edits and tweaks C&C, Alex's Mobs, cave
  structure mods and other cave content. Cave food generation (for example cave carrots) is hooked and adjusted here; the
  food items stay in Creative Delight. Row `creative-caves #1`.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "build a single 'creative abnormal' mod ... license compliant" | Creative Abnormal = compliance layer for every Abnormals mod; changes live in the owning Creative mod | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R2 | "caves and chasms, alexs mobs, cave structure mods ... edited in creative caves" | Creative Caves is a submod of Creative Worldgen; food stays in Creative Delight, its generation is hooked by Caves | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R3 | row #1 source | Enable the 1.0.2 jar; backport only the wanted 3.0.1 features. History 2026-12-06 (R40): the backport is built in-tree with the 3.0.1 and 1.0.2 jars as donors | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R4 | row #2 "tin become nickel" | Tin generation and items become nickel. Cassiterite is renamed Niccolite and cylindrite Pentlandite, sets kept (brick, pillar, slab, stairs, wall) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R5 | row #3 "ie silver replaces all the silver in the new silver content" | IE silver replaces C&C silver; soul silver kept (Soul Sand Valley ore, drops silver nuggets, smelts to a silver ingot) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R6 | palette "use cc tin ingot for the nickel palette and cc silver ingot for the silver pallete (ores for ores palette)" | Palette sources: C&C tin ingot -> nickel group, C&C silver ingot -> silver group, ores use their ore palettes. Which groups swap, and when, is pending (D1). History 2026-12-06 (R40): palettes may not come from C&C textures; similar but usable palettes are used instead (D31) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R7 | row #4 "use ap rotten flesh, quark charcoal, only existing azalea" | Architect's Palette rotten flesh block stays, C&C's goes; Quark charcoal block stays; C&C azalea wood merges into Quark's azalea (the green one) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R8 | row #4 schist | Kept as decor and worldgen stone with no function | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R9 | row #4 decorative sets "ask per set, and note how much overlap" | Each set gets its own prompt with overlap against pack content noted (D3) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R10 | row #7 rats | C&C rats kept; any cheese tames and feeds them; cheese lures or breeds them. Cheese steal and cheese drop not chosen | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R11 | D4 removals "toolbox and variants, storage ducts and hatch, golden buckets, wearable potions (on a string around neck) are removed" | Removed: toolbox family, storage duct and hatch, all four golden buckets, the whole tether potion family (impact, trail, subtle) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R12 | D2 "c&c chain and rails override everything copper, copper bars act as another stonecutter bar output" | C&C copper chains and rails replace Everything Copper's; C&C copper bars become one more stonecutter output of the bar recipes. Spiked, halt and slaughter rails stay | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R13 | D3 metal bricks "will be part of silver/aluminum set when integrated" | Silver and nickel brick sets kept, folded into the metal set at integration (corrected by R16) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R14 | D3 schist "drop c&c schist" | C&C schist and its sets dropped, no schist worldgen | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R15 | none | All nine gem lamps kept; turquoise and zirconia gems (with ores, blocks, sets) are backported, spinel from 1.0.2 | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R16 | D15 "silver/aluminum" | Nickel, not aluminum: silver and nickel brick sets (R13 corrected) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R17 | D16 copper bars stonecutter | Same inputs as Create Deco's bar stonecutter recipes (agent lists them at build) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R18 | R12 mechanics | Everything Copper chains and rails removed and swapped to C&C's through the swap list | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R19 | D1 palette | Nickel group first (items, blocks, Niccolite and Pentlandite stones, bricks); silver and soul silver after | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R20 | trial chambers "backport trial chambers in its own backport mod (every vanilla minecraft version feature that gets a backport built for this pack should get its own mod, per backport)" | Trial chambers, spawner, vault, key and trial tokens are a separate backport mod, not part of Creative Caves or this plan; C&C trial tokens wait for it | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R21 | necromium and sanguine "keep both, same tier as echo, all upgradable into felsic, own effect and bonus gimmicks; sanguine uses creative flesh's living flesh, drop c&c living flesh" | Both sets kept at the echo armor tier, upgradable into felsic, each with its own effect and bonus (gimmick details pending); C&C living flesh dropped, Creative Flesh's living flesh used | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R22 | bejeweled anvil "an anvil surrounded by 8 specific unique gems and be unbreakable" | Bejeweled anvil kept, unbreakable (no single-use break), crafted from an anvil ringed by 8 different gems; which 8 pending (D17) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R23 | "drop all the new trims/templates. keep trim modifiers" | All new C&C armor-trim templates dropped (core, exile, forger, immolate, plate, rim); trim modifier kept | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R24 | D17 "1 of each vanilla and c&c gem" | Bejeweled anvil ring: diamond, emerald, amethyst shard, quartz, lapis, spinel, turquoise, zirconia (8 different gems around an anvil) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R25 | "drop refractor, packing container, caviar, add resistor" | Redstone Refractor, packing container and caviar dropped; Redstone Resistor kept (nickel instead of tin) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R26 | "keep the trim modifier" | Trim modifier kept; its trim-template input needs the pack's Armor Trims mod templates (check at build) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R27 | placeable ingots "for every ingot in the pack, via a generic placeable-ingot block" | Up to 8 ingots per block for every ingot in the pack, one generic mechanism fed from the item dictionary; the pack had no ingot placement (its placeable system is food on plates) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R28 | D14 Creative Abnormal coverage | Every loaded Team Abnormals mod, detected at runtime | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R29 | D13 arrows "Blunt arrow, Ricochet arrow, Large arrow, integrate all 3 with current pack arrow changes, and large arrow with existing large arrow" | All three arrows kept and integrated with the pack's arrow changes; the C&C large arrow is compared with the pack's existing large arrow (textures and recipes) before merging | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R30 | D18 necromium "slowness and weakness retribution, wither immunity, undead neutral as full set bonus, slowness and weakness on all tool hits" | Necromium gimmick: slowness and weakness retribution on attackers, with wither immunity and undead neutrality as the full-set bonus; slowness and weakness on every tool hit | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R31 | D18 sanguine "full armor bonus and tool hits give life steal and hostile kills give regen 1 for 10 seconds; the set uses health to repair itself (any armor/tool, not set bonus)" | Sanguine gimmick: lifesteal as the full-set bonus and on tool hits; a hostile kill gives Regeneration I for 10 s; any sanguine armor or tool piece repairs itself by spending the wearer's health (not tied to the set) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R32 | D18 stats and recipes "equal echo's armor value and durability; every echo-tier gear family needs a unique sequenced assembly recipe, existing echo can be simplified; felsic upgrade same path echo uses" | Necromium and sanguine match echo's armor values and durability; each echo-tier family (echo, necromium, sanguine) gets its own unique sequenced-assembly recipe and the existing echo recipe may be simplified; upgrade into felsic through the existing echo path (assembly with a felsic ingot, piece kept as base) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R33 | D12 "use everything copper, mark a note for a palette swap of existing everything copper gear, leave out all c&c copper gear and knife that overlap" | Everything Copper's copper gear stays; all C&C copper tools and armor dropped, plus the Abnormals Delight copper knives that overlap; a palette-swap note is recorded for the existing Everything Copper gear (groups and palette picked later) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R34 | D13 items "Kunai, TMT and TMT minecart, Tuning fork" and "Barometer and depth gauge, Lost goat and its horn" | Kept: kunai, TMT and TMT minecart, tuning fork, barometer, depth gauge, lost goat and its horn. Bejeweled apple and pearl wait for a behavior breakdown | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R35 | arrows "fletching table and blueprint" | Blunt, ricochet and large arrows are crafted at the fletching table and the IE archery blueprint like the pack's other arrows; recipes recommended to the owner first. Large arrow should hit a mob that flies within half a block of it | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R36 | D19 apple "keep apple craft and texture, give golden apple food and saturation values, give 2 random positive effects (no instant, generate me an include and exclude list)" | Bejeweled apple kept with its recipe and texture; food and saturation values equal the golden apple's; two random positive, non-instant effects; the effect pool comes from an include list under review ([bejeweled_apple_effects.md](caves_and_chasms/bejeweled_apple_effects.md)) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R37 | D19 pearl | Bejeweled pearl kept as upstream (2 per craft, 32-tick fuse, 2 magic damage on landing, 1 s cooldown) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R38 | D20 arrows | Accepted: blunt = spinel head, wooden shaft, 6; ricochet = nickel ingot head, wooden shaft, 6; large = silver ingot head, metal shaft, 4; each with a matching IE archery blueprint. Blunt keeps 0 damage. Large arrow hits a mob within about 0.5 block (inflated hitbox plus line-of-sight check). The pack has no existing large arrow, so nothing merges | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R39 | D21 copper palette | C&C's copper gear textures are the palette source for the existing Everything Copper gear (groups confirmed at the swap pass). History 2026-12-06 (R40): C&C copper textures are not the palette source; usable palette candidates in D31 | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R40 | D23 "the backport should use the newest and a 1.19.2 jar as donors to build the backport, build similar but usable palettes for palette swaps or find similar palettes from usable items" | License route: the in-tree backport uses the C&C 3.0.1 and 1.0.2 jars as donors (reference for behavior, data and structure); palette swaps never use C&C textures as the source, but similar palettes built or found from usable items (pack items under a usable license); R6 and R39 amended. Agent does not pick a palette: candidates go to the owner (D31) per the texture rule | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R41 | license gap 3 "keep local, add a .gitignore rule" | The review sheets in `feature_writeup/caves_and_chasms/*.png` are untracked and git-ignored (third-party textures, never committed or pushed); the plan keeps text links only | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R42 | license gap 4 "behavior spec only" | Clean-room rule for every backport row: the donor jars are read for behavior and numbers only; recipes, loot, structures, models, textures, sounds and lang are our own; no decompiled code or donor data files copied | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R43 | license gap 5 "data and events only" | Creative Abnormal changes Abnormals content through tags, KubeJS removals, loot and recipe overrides and event handlers only; no mixins into Abnormals classes | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R44 | license gap 1 "one of the first 2, of a custom built palette of a set of pixel colors used for a swap" | Palette-swap base art is the owner's own art or a license-clear source the owner names, or art from an openly licensed pack item (Quark, Old Guns); the palette is a custom-built set of pixel colors for the swap, never C&C art as base. Amends R40 and D31: the owner supplies the palette color set, the agent runs `palette_swap.py` only with a base and palette the owner names | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R45 | D29 sanguine self-repair | Any sanguine piece, held or worn, repairs by spending wearer health: 1 heart per 20 durability, never below 3 hearts (6 HP) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R46 | D27 placeable ingots design | Per-ingot generated models (not one shared sprite-rendered block); every pack ingot gets its own model, up to 8 per block; hardness, sound and drop-on-break still open in implementation | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R47 | D30 azalea set | Drop the entire C&C azalea wood set (boards, post, ladder, bookshelf, chests, hedge, beehive, crate); keep only the azalea tree and leaves already merged into Quark's. Amends R7 | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R48 | D26 silver gear tier | Silver tools and armor sit between iron and diamond, armor with a small magic-protection bonus; silver horse armor matches; necromium horse armor at echo tier. Exact numbers set at build | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R49 | D28 Creative Caves scope | First build carries C&C content and the cave carrot generation hook only; other cave structure mods and Alex's Mobs edits wait for a survey (own later row) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R50 | D26 tinplate | Add C&C tinplate as a nickel-palette plate item (nickel ingot + honeycomb -> 16, wax-tagged) and its rotatable arrow-deflecting block, separate from the existing IE-based nickel plate block | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R51 | D25 cavefish | Integrate as is; raw cavefish gets a Creative Delight food entry | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R52 | D25 glare | Integrate as is (lush caves, glow-berry fed) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R53 | D25 grazer | Drop (and its saddled egg mount) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R54 | D25 mime | Integrate with a rarer spawn than upstream (weight below 100, set at build) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R55 | D25 peeper | Integrate as is | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R56 | D25 deeper and evendeeper | Integrate both with cave growth hats; depends on the cave growths worldgen | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R57 | D25 copper golem | Integrate as is, with button pressing and the tuning fork (R34 kept) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R58 | D25 forge structure | Integrate as our own template, rarer (spacing about 32); loot adapted to pack metals | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R59 | D25 vault structure | Integrate as our own template; loot adapted to pack gems and metals (bejeweled apple and pearl, spinel, zirconia, nickel, silver) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R60 | D25 nickel monolith | Integrate the monolith with the distance rule: nickel-bearing ore only generates within 512 blocks of one; IE nickel ore overlap checked at build | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R61 | D25 fly | Integrate C&C's fly as `cave fly` (distinct id from alexsmobs:fly, which stays) with C&C behavior: rotten flesh lure, Weakness bite, alerts zombies; spawn rule set at build since upstream has none | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R62 | D25 lush mineshaft | Integrate as our own structure type using Quark azalea planks (not the dropped C&C azalea set), lush caves only | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R63 | D25 cave growths | Integrate all 7 climate variants and potted forms as upstream (needed for deeper hats) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R64 | D25 fragile stone | Integrate (fragile stone and fragile deepslate, buried feature) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R65 | D25 false hope | Integrate (cave ceiling plant, potted form) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R66 | D25 rocky dirt | Keep Twigs' rocky dirt only; drop C&C's block and its vanilla dirt ore replacement | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R67 | D25 gold and dirt ore features | Leave pack gold and dirt generation alone; drop C&C's gold-buried-with-silver and dirt-ore-replacement features; silver ore generates on its own (rules set at build) | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R68 | D25 rhyolite ("drop twigs, use c&c ryholite") | Twigs' rhyolite family is dropped and C&C's rhyolite family (plain, polished, bricks, chiseled, four magmatic forms, slabs, stairs, walls) replaces it, with a swap list carrying saves and Twigs' rhyolite ore feature disabled. Reading: only Twigs' rhyolite goes; Twigs' schist, rocky dirt and the rest stay. Worldgen (owner, 2026-12-06): rhyolite and magmatic rhyolite generate under lava (placement rule set at build). Textures follow R42/R44 (own art or owner-named base and palette, not C&C art): base art and palette join D31 | 2026-12-06 | chat 2026-12-06 |
| R69 | D24 Creative Abnormal strip scope | Covers Abnormals Delight, Allurement, Berry Good, Buzzier Bees, Clayworks, Incubation, Neapolitan, Upgrade Aquatic: moves the pack's existing removals and overrides under Creative Abnormal and also removes content that Creative Delight, Brewing, Equipment and others now cover; data and events only (R43); per-mod list reviewed by the owner before build | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R70 | D26 tin building blocks | Nickel bulb, bars, chains and bricks all added with the nickel palette; bricks join the nickel metal-brick set | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R71 | D31 palette path ("hopefully derived from c&c textures in legal way") | Palettes for the nickel group, silver group, soul silver ore and rhyolite are derived by a tool as a unique-color list from C&C reference textures (no pixel layout kept); the owner approves or edits the hex list (optional offsets the owner names) before any swap; swaps run only on non-C&C bases. Legal reading (agent, not legal advice): colors are not protectable expression; asking Team Abnormals remains the safe check | 2026-12-06 | AskUserQuestion 2026-12-06 |
| R72 | rhyolite textures ("i want to use c&c rhyolite as c&c rhyolite") | Rhyolite blocks, recipes and worldgen are built in Creative Caves (the 1.0.2 jar has no rhyolite; 3.0.1 is 1.21.1 only); textures parked with placeholders until the owner picks the route: own art on a non-C&C base with the approved palette (recommended), runtime read of an unmodified 3.0.1 jar (license gray zone), or Team Abnormals permission | 2026-12-06 | chat 2026-12-06 |
| R73 | donor-jar route ("players supply their own copy of both versions of c&c ... code would simply point blocks to the textures in the newer jars in an upstream folder") | Players supply both public C&C jars (1.0.2 stays an unmodified mod in `mods/`; 3.0.1 sits in `upstream/` in the instance, git-ignored, never built or shipped). Creative Caves exposes the 3.0.1 jar as a client resource source under its own namespace; no C&C file is in any shipped jar. Supersedes R72 (rhyolite uses C&C's exact art) and relaxes R40, R42 and R44 for textures only; code and data stay clean-room (behavior spec only). Recolors (nickel from tin, silver, soul silver) run at runtime on the client from the player's jar with the palettes approved under R71, never baked or shipped (a new in-game texture tool, owner-approved here). A missing jar disables C&C-backport content with a clear in-game message and never crashes; servers need no textures. Agent reading, not legal advice | 2026-12-06 | chat + AskUserQuestion 2026-12-06 |
| R74 | ingot sources and pack-wide recolor ("c&c tin and silver ingots will be used for nickel and silver ingots") | C&C's tin ingot art is the nickel ingot and C&C's silver ingot art is the silver ingot, unchanged (runtime read, R73); nickel ores (stone, deepslate) are C&C's tin ores and deepslate tin ore, soul silver ore uses C&C's soul-sand silver ore, and silver ore in stone and deepslate use C&C's. NOTE: every other existing pack texture with nickel or silver palette (IE dust, nugget, plate, raw, storage, sheetmetal, plate blocks and the rest found by audit) needs a recolor to the nine-color nickel and nine-color silver palettes (R71), run with `palette_swap.py` default rank mode (no `--invert`); audit and run at build. Everything Copper equipment (tools, armor, horse armor, shears) gets a swap to the 12-color copper palette in the same mode; previews rendered 2026-12-06, owner approval of the look pending; weathered variants still to decide | 2026-12-06 | chat 2026-12-06 |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `creative-abnormal #1`, `creative-caves #1` | agent | no | not run | none (scaffold, nested build) |
| 2 | `ports/cavesandchasmsport #1` | agent | no | not run | license check per copied asset (mooblooms.md 4.0) |
| 3 | `ports/cavesandchasmsport #2`, `#3` | agent + owner | no | not run | D31 palette picks |
| 4 | `ports/cavesandchasmsport #4`, `#5` | agent | no | not run | D2, D3, D4 |
| 5 | `ports/cavesandchasmsport #6` | agent | no | not run | D5 to D13 |
| 6 | `ports/cavesandchasmsport #7` | agent | no | not run | none |

## Running changes

- 2026-12-06: apple effect lists updated after owner drops (oiled, orca, dolphin, sunbird, tiger, Biomancy, Botania, Sunny, Ender Phasing, Comfort, Nourishment, absorption, hero of the village, pack-dropped effects); open items D23 to D30 added.
- 2026-12-06: plan opened from an owner prompt round; rulings R1 to R10 recorded; pack-metals palette review sheet kept at [all_metals.png](caves_and_chasms/all_metals.png) (28 pack ingots plus C&C tin and silver, source art unmodified, scaled 5x for viewing; review aid only, not a pack texture; local only); further sheets (local only, git-ignored, R41) in `caves_and_chasms/`: armor_sets, new_items, gems, resistor_iso, copper_gear, arrows, utility_items, copper_decor, lamps_bricks, schist_sanguine, tin_vs_nickel, silver_soul, merges.
