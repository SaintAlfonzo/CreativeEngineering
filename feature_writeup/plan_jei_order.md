# JEI order plan (2026-12-25)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_jei_order.md --open`. Open decisions:
[plan_jei_order_decisions.md](plan_jei_order_decisions.md).

**Goal:** a first full draft of the JEI ingredient order, to be previewed in game and then revised. Source: the
owner's outline (`csv/jei_mod_sort_order.md`, untracked; its structure is copied in section 2). Sorter, definition
shape and report tool: [jei_ordering.md](jei_ordering.md) 10 to 12. Section 2 here replaces that writeup's 4.1.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "'existing jei order' means unsorted but grouped by mod, mod order is all thats needed to start" | Content with no finer order is grouped by mod, mods in the outline's mod list order | 2026-12-24 | chat |
| R2 | "i want java change to render fluids in order" | Fluids sort inside item sections (multiblocks too) | 2026-12-24 | chat |
| R3 | "tie breaks will be determined at a later date, take a best first guess and note them" | Section 4 | 2026-12-24 | chat |
| R4 | "metal order is loose (final will be ironed out after preview), feel free to adjust/reorder" | Section 3 | 2026-12-25 | chat |
| R5 | "your wall stairs slabs guess is correct" | Natural stone families stay in stone; colored and crafted materials go to building sets; decor takes the rest | 2026-12-25 | chat |
| R6 | "fluids reading is correct" | A lone fluid: bucket, then fluid. Several in one chain: all buckets, then all fluids | 2026-12-25 | chat |
| R7 | "drop the neutral and aquatic note" | Mobs: above ground, then below; passive, hostile, boss | 2026-12-25 | chat |
| R8 | "milk is an ingredient" | Ingredient fluids sit in food ingredients | 2026-12-25 | chat |
| R9 | "one off items come before the chain" | Gear: one-off equipment, then the material sets | 2026-12-25 | chat |
| R10 | "train decor takes train blocks first, then in building sets, then in decor" | Create Deco, Design & Decor and the like: train blocks to train decor, else building sets, else decor | 2026-12-25 | chat |
| R11 | "when there is uncertainty fall back to default" | An item no section names goes to its mod's home section, grouped by mod in mod order | 2026-12-25 | chat |
| R12 | outline: "all oxidized/waxed items and blocks (overrides existing)" | One section for every oxidized or waxed state; replaces R84 of the copper plan (stages beside their parent) | 2026-12-24 | outline |
| R13 | "guns and arrows (minus tipped) get their own secions" | Sections guns and arrows, after gear; tipped arrows stay in potions | 2026-12-25 | chat |
| R14 | "waystones goes in magic" | Waystones' home is simple_magic | 2026-12-25 | chat |
| R15 | "framed and copycat are ordered in (framed, copycat) for the blocks that match" | Matching shapes as pairs (framed, copycat), then all unmatched framed, then all unmatched copycat | 2026-12-25 | chat |
| R16 | "create atmosphere should fit in environmental/equipment/cosmetic/resources, not magic" | Witch hats to cosmetics, heat treated glass to resources (first guess) | 2026-12-25 | chat |
| R17 | "this is 1.4.0" | All rows of the plan are version 1.4.0 | 2026-12-25 | chat |
| R18 | "creative players shouldnt see technical or admin blocks in jei if not admins" | Technical and admin: operators only. Creative items: creative players and operators. Changes `jei-coverage #39` | 2026-12-25 | chat |
| R19 | wood grouping: "player config option, by form default" | Player option: wood by form (default) or by wood type | 2026-12-25 | prompt |
| R20 | colored sets: "player config option, by color by default" | Player option: colored materials by color (default) or by material | 2026-12-25 | prompt |
| R21 | finished food: "By dish type" | Food, then drinks, each grouped by dish type across mods | 2026-12-25 | prompt |

## 1. What has to change in code

The sorter orders by ingredient type first and places multiblocks only by id list
([PackIngredientOrder.java](../development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/jei/PackIngredientOrder.java)).

| Change | Design |
|---|---|
| Shared tree | One `main` tree for items, fluids, multiblocks and effects (built with effects inside: section 34 comes after section 33); `types` becomes groups: `[[item, multiblock, fluid, effect]]`. List entries take a `fluid:` or `multiblock:` prefix; the helper sends each prefix to its own tag registry |
| Fluid placement in a chain | A chain node lists its ids in the wanted order, so R6 is written in the list itself, not computed |
| NBT fluids | `nbt` rules match fluid stacks too (`create:potion` is one id with many NBT stacks) |
| Potion and book order | New sort modes: potion (effect, then form, then level and long) and enchantment (enchantment, then level). Which NBT each form carries is checked against the dumps first |
| Mod home | `modHome` map in the definition, from [jei_order_mod_homes.csv](jei_order_mod_homes.csv). Applied only when no tag, list or rule places the ingredient, so it never causes a conflict |

## 2. Section order

Top to bottom is JEI order. "Home of" is the fallback (R11); the full list is the CSV.

| # | Section | Contents, in order | Home of (main mods) |
|---|---|---|---|
| 1 | gear | one-off equipment, incl. maps, compasses, keys and other info tools; then material sets, start to endgame | Immersive Armors, Dragon Loot, Construction Wand |
| 2 | guns | guns, gun parts in use, upgrades and ammunition | Old Guns |
| 3 | arrows | arrows and fletching, without tipped arrows | Nock Enough Arrows |
| 4 | wood | planks and main derivatives; saplings; logs, stripped logs, wood; leaves; specific derivatives. By form or by wood type (R19) | none |
| 5 | resources | general overworld, small chains together (dyes); heat treated glass; basic fluids near the top; mob drops (above ground, then below: passive, hostile, boss); mining (non-metal) | Geode+ |
| 6 | metal | main chain, one full metal at a time; then decorative metal chain in the same metal order | Everything Is Copper |
| 7 | nether_materials | | Netherless, Fortune on Netherite |
| 8 | end_materials | | |
| 9 | pets | | Domestication Innovation, Cozy's cats |
| 10 | music_discs | | Etched |
| 11 | exposure | | the four Exposure mods |
| 12 | spawn_eggs | | |
| 13 | bubbles | Quark and Supplementaries leftovers; Alex's Mobs grouped by animal; rails, boats and other transport (not trains) | Lightman's Currency, SecurityCraft, MCA |
| 14 | utility | workstations, storage, other utility | vanilla leftovers, drawers |
| 15 | engineering | redstone (basic first, then by mod); Create with trains, without decor; IE; PneumaticCraft; computing with storage; multiblocks beside their mod's machines; engineering fluids near production | Create addons, IE, AE2, Project Red |
| 16 | farming | functional farming tools; crop chains by crop | Botany Pots |
| 17 | food | tools and equipment; ingredients (non-crop, with milk); produce chains by crop; finished food, then drinks, by dish type (R21): breads, sandwiches, soups and stews, meals, pies and cakes, sweets, feasts, cans; juices, teas and coffee, alcohol | Creative Delight members, Vinery, Brewin' |
| 18 | environment | natural things that are not vegetation | Immersive Weathering |
| 19 | vegetation | overworld (flowers, other non-sapling, non-leaf), nether, end | Floral Enchantment, Myrtrees |
| 20 | earth | stone and dirt: main; variety; decor variants in the same order | none |
| 21 | nether_earth | main, variety, decor | none |
| 22 | end_earth | main, variety, decor | none |
| 23 | building_sets | colored, crafted and misc material sets: block, stairs, slab, wall. Framed and copycat: matching shapes as (framed, copycat) pairs, then other framed, then other copycat. Colored materials by color or by material (R20) | Architect's Palette, Create Deco, Framed Blocks |
| 24 | decor | furniture, doors and fences not placed earlier, paintings, armor stands, item frames | furniture mods, Every Compat |
| 25 | train_decor | | Bells & Whistles |
| 26 | oxidized | every oxidized and waxed item and block, in clean-copper order | Creative Oxidation |
| 27 | cosmetics | hats and other wearables, incl. the witch hats | Simple Hats, Wardrobe, Creative Atmosphere |
| 28 | simple_magic | vanilla magic; enchanted books and tomes by level; waystones and their items; other small magic; xp and magic fluids | XP Tome, Heartstone, Waystones |
| 29 | magic_mods | | Creative Magic |
| 30 | botania | | Botania |
| 31 | flesh | | Biomancy, Flesh That Hates |
| 32 | potions | by effect; per effect drink, splash, lingering, bundle, bucket, fluid, arrow. Effects: positive; positive with a negative counterpart; negative with a positive counterpart; negative; other. Related effects together | Potion Bundles |
| 33 | effects (own type) | all effects, in the potion effect order | |
| 34 | technical | every technical, admin and creative item, from all mods; visibility per R18 | FTB Quests, Item Filters |

## 3. Metal order (first guess, R4)

Main: copper, iron, gold, zinc, brass, rose gold, aluminum, lead, nickel, constantan, silver, electrum, uranium, steel,
compressed iron, netherite, manasteel, elementium, terrasteel. Decorative only: cast iron, industrial iron, rusty iron,
sheet metal.

Forms within a metal: ores, raw, raw block, crushed, dust, nugget, ingot, block, plate, rod, wire, coil, gear, then
the storage blocks of each, then bucket and molten fluid.

## 4. Tie-breaks (first guesses, to review in the preview)

An ingredient that fits two sections takes the first rule that applies.

| # | Case | Goes to |
|---|---|---|
| T1 | technical, admin or creative | technical |
| T2 | oxidized or waxed, any kind | oxidized |
| T3 | spawn egg, music disc, Exposure item | its own section |
| T4 | equipment made of a material | gear, not metal or resources |
| T5 | Alex's Mobs drop | its animal's group in bubbles, not mob drops |
| T6 | raw meat or fish | food ingredients; non-food drops stay mob drops |
| T7 | nether or end resource that is also mined or dropped | nether or end materials |
| T8 | metal block also used for building | metal |
| T9 | wood stairs, slab, fence, gate, door, trapdoor, button, plate, sign | wood, per wood type; furniture to decor; boats to transport |
| T10 | seed and crop; sapling; flower | farming crops; wood; vegetation |
| T11 | dye and dye ingredient | resources; a flower stays in vegetation |
| T12 | workstation or machine of one area (food, farming, engineering) | that area; vanilla generic ones to utility |
| T13 | display food, feast, can | finished food |

## Order of work

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1. Sorter: shared tree, fluid and multiblock entries, mod home, player options | `jei-ordering #13`, `#14`, `#17` | agent | 2026-12-25 | off-game only | none |
| 2. All 34 sections in order, empty except mod homes and the older equipment lists; first preview | `jei/jei-ordering #2` | agent, then owner | 2026-12-25 | off-game only | owner preview (JO-20 to JO-22) |
| 3. Fill gear, wood, resources, metal, nether, end | `jei/jei-ordering #2`, `#6` | agent | 2026-12-28 | off-game only | none |
| 4. Fill engineering, farming, food, environment, vegetation | `jei/jei-ordering #2` | agent | 2026-12-28 | off-game only | none |
| 5. Fill earth, building sets, decor, train decor, oxidized, cosmetics | `jei/jei-ordering #2`, `jei-ordering #9` | agent | 2026-12-28 | off-game only | none |
| 6. Potion and book sort modes; fill magic, potions, effects, bubbles, technical | `jei-ordering #15`, `#11`, `jei/jei-ordering #3` | agent | 2026-12-28 | off-game only | none |
| 7. In-game preview of the whole order; rulings on sections, metals and tie-breaks | all | owner | no | not run | none |

Each fill step is checked off-game against the item dumps (ids exist, no conflicts) and by
`python3 tools/jei_order_report.py` after a world join.

## Visibility (R18)

`jei-ordering #16`: split the operator-only item tag used by Creative Atmosphere's `OperatorOnlyJEI` into
technical and admin (permission level 2+) and creative (creative mode or level 2+). Independent of steps 1 to 7. Built
2026-12-25: 28 and 22 items, [jei_ordering.md](jei_ordering.md) 14.4; test IP-64.

## Player options (R19, R20)

`jei-ordering #17`: two options in Creative Compat's client config (`creativecompat-client.toml`, new) under `[jei]`: `woodGrouping` (`form` default,
`wood`) and `colorGrouping` (`color` default, `material`). The sorter reads them and orders within the wood and
building set sections, so tags and section membership do not change. A changed value re-sorts JEI. Built with step 1
(sort modes) and used in steps 3 and 5.

## Later, not in this plan

- Register more multiblocks in JEI; check that clicking one opens the right page; consider ponders.
- Lightman's Currency: collapse colored blocks into dyeable block states. SecurityCraft: remove, or do the same.
  Until then both are ordinary bubbles content.

## Placement guesses to review (first preview)

| # | Guess | Why |
|---|---|---|
| G1 | The equipment lists from before this plan stay in gear, guns and arrows; one-off groups (vanilla, modded, fishing rods, backpacks, knives, tech, magic) moved before the material sets | R9; dropping them would undo built work |
| G2 | Engineering's mods are split over redstone, Create, Immersive Engineering, PneumaticCraft and computing | section 2 names these groups; plain mod order would put Project Red near the end |
| G3 | Applied Kinetics, CC Bridge and Pretty Pipes (with Fluids) in computing; Compressed Creativity and Power Grid in Create | storage and computer addons beside AE2 and CC: Tweaked, other addons beside Create |
| G4 | Creative Engineering, KubeJS items, Creative Elements and Sculk Transporting end engineering, in no group | mixed content |
| G5 | 30 installed mods missing from the outline's mod list come after all listed mods, by mod id (empty `order` in the CSV) | no position given |
| G6 | Sophisticated Core's XP fluid in simple magic | section 2: xp fluids there |
| G7 | Hats with a use (conductor caps, Botania cosmetics, flower crown, durian helmet) in cosmetics with the witch hats; Wardrobe's armor-slot clothing still in gear | hats: section 27; clothing: older list |
| G8 | Inside a mod's home block: items, multiblocks, then fluids. Buckets and fluids pair up only where a list names them | R6 is written in lists |
| G9 | Wood type order: Storage Delight's (vanilla, crimson, warped, bamboo), then modded woods. Color order: white to black, brown, then red to pink | orders already used in the pack |
| G10 | Botania, SecurityCraft, Lightman's Currency, AE2, Create Deco and similar mods stay whole in their home; mana metals go to metal, Botania's two creative items to technical | mostly one mod's look; the owner can split them later |
| G11 | Raw crops with their seeds, wild plant and crate in farming; cut and cooked produce in food | crops are looked up beside their seeds |
| G12 | Doors, bars, sheet metal and cast iron follow all the metals | keeps each metal's ore to block run short |
| G13 | Alex's Mobs foods by animal; spoiled food in a hazards group | no position given |
| G14 | Locometal, smokestacks and Dave's train blocks in train decor | section 2 names train decor |
| G15 | Beds, banners, skulls and seats in decor, furnishing | no position given |
| G16 | Immersive Weathering's rusted iron in oxidized | same idea as copper |
| G17 | Order inside the effect lists: vanilla first, then by mod | `jei-ordering #2` |
| G18 | Maps in gear, vanilla | beside compass and clock |

## Running changes

- 2026-12-28: steps 3 to 6 built with rules instead of long lists: [step7_results.md](todo/build_1_4_0/step7_results.md); guesses G10 to G18.
- 2026-12-25: steps 1 and 2, the visibility split and the player options built and checked off-game
  (`tools/test_jei_order.sh`: 21240 ingredients of the dumps, every one placed, no conflicts). 18 listed ids of removed mods
  (Physics Gun, Rick's Portal Gun, Witch Mobility) left the equipment lists; `rose_gold_knife` was in two groups.

- 2026-12-25: plan written from the outline; nothing built.
