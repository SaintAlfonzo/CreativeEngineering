<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 build plan: builds, tests and fixes for the ready rows (2026-12-27)

**Type:** plan ([layout.md](todo/layout.md) type b) and the run doc of its execution. It is step 4 (build order) of
[plan_finish_off.md](plan_finish_off.md) for the content rows left after [plan_1.4.0_setup.md](plan_1.4.0_setup.md).
The running record of this batch; any agent working on it adds to it. Row status and row text stay in `todo.csv`: link
row ids. Open decisions: [plan_1.4.0_build_decisions.md](plan_1.4.0_build_decisions.md).

## Scope

| Set | Source (read it, it is not copied here) |
|---|---|
| Food and cooking rows | [plan_food_farming.md](plan_food_farming.md) "Build plan: 1.4.0 cooking", R2 to R7, with [audit B](todo/cooking_1_4_0/audit_B.md), [D](todo/cooking_1_4_0/audit_D.md), [E](todo/cooking_1_4_0/audit_E.md) |
| Ready non-food rows | [audit F](todo/cooking_1_4_0/audit_F.md), BUILD 1 to 8, and its DONE list |
| Rows ruled ready 2026-12-27 | Owner rulings below |

Left out: the BIG list of audit F, rows that need owner art, other version keys, and the older 1.4.0+ test backlog
beyond rows near a change. Audits, reports, proposals and renders are in
[plan_1.4.0_investigations.md](plan_1.4.0_investigations.md), `gear/shields #4` (audit F BUILD 1) among them. R1, R8 (testing part) and R9 of the food plan are replaced by this plan.

## Owner rulings

All 2026-12-27, AskUserQuestion, unless a date is given. Quoted text is the owner's.

| # | Rows | Ruling |
|---|---|---|
| B1 | run | Scope: all ready rows. Testing: throwaway servers and clients. Questions: one round at the start of the run, then none |
| B2 | `gear/echo #1` | "use weakness, darkness, and blinding on all tool hit": the four echo tools and the echo sword. Weakness II, Darkness II, Blindness I for 5 s, plus Slowness II for 3 s so they act on mobs; no echo Haste |
| B3 | `gear/tuning #5` | "horse armor should be the next step in the increases from leather to netherite horse armor. bow, crossbow, and trident should be roughly 2x better than their plain version, rounding down when needed, and values following the dragon family when possible" |
| B4 | `potions/effects #6` | Haste while held and not crouching: I on the felsic pickaxe, axe and shovel, II on the dragon ones |
| B5 | `gear/tuning #17`, `#22` | Replaced by B70 and B71: ruled, built here |
| B6 | `structures/rates #1` | Pillager structures keep 8 chunks from villages; siege metas and siege vehicles half as common; camps and towers unchanged |
| B7 | `structures/rates-and-groups #2` | Both shipwrecks to 40 % of today's rate; jungle temples in their own group at about 1 per 45 chunks; fresh watchtower back to 1 per 67; sky village unchanged |
| B8 | `structures/rates-and-groups #4` | Landmark tier at 97 (big villages 100, villages 95): the list in the [rate brief](briefs/structures_rates-and-groups.md) |
| B9 | `structures/sky #1`, `#3`, `#4` | AE2 meteorite 1 per 600; sky group separation 16 -> 12 chunks; sky islands at y 150 to 230, 1 per 400; no floating structure (sky islands, sky villages, cloud balloons, sky temples) in mountain peak biomes |
| B10 | `structures/metas #3`, `structures/contents #2` | The rates of the [driftwood brief](briefs/structures_metas.md); the driftwood log stays and crafts to oak planks |
| B11 | `structures/rates-and-groups #8`, `structure-contents #1` | Remove the Advanced Peripherals structures; mining dredge at half its rate, ore pile by depth (2026-12-22) |
| B12 | `potions/potions #4`, `#10` | Keep both placeholder reagents (close `#4`, drop the TODO comment); Conduit Power, Dolphin's Grace and Hero of the Village stay unbrewable |
| B13 | `recipes/materials #7` | "every recipe that takes them, determine which single leaf crafts should stay, like cherry blossom tea": list the single-leaf crafts kept |
| B14 | `recipes/wood #5`, `recipes/engineering #9` | The wooden water bucket works in every water bucket recipe (the Every Compat report is in the investigation plan) |
| B15 | `items/starter-kit #1` | Replaced by B84 |
| B16 | `storage-and-item-loss #16`, `kitchen #43`, `items/storage-and-item-loss #14` | Lunchboxes eat in loop order by default, button for the others. "keep current tiers as final": `#14` closed without a build |
| B17 | `interface #28`, `ui/effects #10` | Bigger JEI effect box (about 1.5x height); long provider lists of Dioxide and Collapsing collapse to one entry |
| B18 | `mob-and-block-tweaks #21` | "colored 1 pixel line in the color of the golden outline used elsewhere with engineers guis" |
| B19 | `mobs/tweaks #26`, `worldgen/biomes #2` | Spiders path through every web block; missed biome size targets accepted, `#2` closes |
| B20 | `biomes/netherblocks #2` | "drop fire": remove the Frostfire soul fire patches, keep the lanterns |
| B21 | `engineering/dreams-and-desires #5` | "no budding drop, note new tier for blocks that dont drop with silktouch in wthit 'Doesn't drop' as language" |
| B22 | `merges/materials #4` | Moved to the [investigation plan](plan_1.4.0_investigations.md) |
| B23 | `creative-delight-members #3`, `mobs/tweaks #13` | Rotten flesh pinned to the cave update; mob food overhaul is 1.4.1+ |
| B24 | `textures/food #5` | Build [comfort_nourishment.md](comfort_nourishment.md) section 11 and list every change |
| B25 | `gear/tuning #16` | Replaced by B72 and B73 |
| B26 | art rows | No art or palette for this run; build the code parts that work without it |
| B27 | `blocks/new #12` | "disable rare ice mod for now, loot-tables #5 handles its integration" |
| B28 | `mob-and-block-tweaks #8` | "build it, only render the cross for a player when a player is in that leaf pile, show captures" |
| B29 | `tooltips #17`, `ui/loadingtips #2` | The timed tip is shown in chat; `tooltips #17` folds into `ui/loadingtips #2` and closes |
| B30 | `raspberry-pie-publish #52` | Inventory effects keep two columns, closer together |
| B31 | `jei/jei-ordering #6` | Guns sit in misc after arrows: old guns, then Immersive Engineering |
| B32 | `largecontent/mod-additions #41`, `#42` | FTB Essentials: home, sethome, delhome, back, tpa, spawn for players; other commands operator only or off. FTB Chunks: "claims only, claims should be drawable on xaeros as well" |
| B33 | `breads-and-dough #4` | Deluxe cheeseburger uses one cheese fewer. Remove `delightful:chunkwich`; existing stacks become nothing (owner accepts that this cannot be undone; the one exception to the swap rule) |
| B34 | `food/types-and-tuning #1` | "no hunger on raw fish, just raw meat" |
| B35 | `pizza-pasta-and-pancakes #1` | Not built until there is pizza art |
| B36 | big rows of audit F | None added |
| B37 | `items/jars #2` | "use the original textures for all"; "dusts should fit into jars as 36, render as a fluid w/ dust texture, increase levels for every 3 dust"; redstone: "just dust texture, apply to all dusts" (replaces "red with black accents") |
| B38 | `creative-brewing #5` | Keg ferments while unloaded; "keg times increased to match similar wine times, wehere multiple days may be needed to brew" |
| B39 | `food-tuning #85`, `dishes/meals #66` | Unpinned: "these should have been audited and address already". Stew has meat or fish, soup does not: chicken, corn and guardian are stews, mushroom is soup; guardian stew is only the feast and the Guardian Soup item is removed |
| B40 | `mod-integration #146`, `largecontent/mod-additions #7` | Remove the bear dust; cave carrot rates (the Miner's overlap review is in the investigation plan) |
| B41 | `food/types-and-tuning #1` | Raw chicken also has a 10 % chance of Poison I 5 s |
| B42 | `largecontent/mod-additions #5`, `creativedelight/members #6` | Moved to the [investigation plan](plan_1.4.0_investigations.md) |
| B43 | `dishes/ocean #6` | Moved to the [investigation plan](plan_1.4.0_investigations.md); the caviar recipes of food plan 4.19 are still built here |
| B44 | `baking/baked-goods #2`, `dishes/ingredients #9` | Build all with copied art; the art is replaced in a new 1.4.0 row |
| B45 | `blocks/new #12` (A1) | Existing Rare Ice blocks become vanilla ice |
| B46 | `food/types-and-tuning #1` (A2) | Raw fish lose Hunger, pufferfish keeps its vanilla effects |
| B47 | `items/jars #2` (A3) | All dusts = `#forge:dusts` plus gunpowder; redstone, glowstone and gunpowder glow slightly |
| B48 | `food-tuning #85` (A4) | Endermite dishes stay soups, Bone Broth keeps its name, Pufferfish Broth becomes a stew |
| B49 | `creative-brewing #5` (A5) | The run picks the new keg times and lists them |
| B50 | seafood effects | "only apply seafood effects to dedicated prepared seafood meals using raw fish, lobster behaves as crab"; meaning dishes served raw only (sushi, rolls and the like) |
| B51 | burnt meat, flavors | "use burn skewer as burnt meat, rename to burnt food and add a low compost value". "Only combinations wait" (food additions): the limit of 3 and the salt slot are built, "salt should be built to occupy one of the flavor slots like any other flavor", combining pairs stay as today; Grill any meat is built |
| B52 | farming | "all melon/pumpkin/cantalope plants grow on farmland, wild keeps current rules. all mini cut into 4 slices and can be crafted from 4 slices" |
| B53 | `largecontent/mod-additions #14` | "dont change roll medley recipes" |
| B54 | food values | As audit E describes; "kebabs and bibimbap are removed from pack": kebab wrap, kebab sandwich and bibimbap removed, stacks become nothing (owner accepts that this cannot be undone) |
| B55 | golden food | Family tag only on Blazing Apple, Glowing Apple, Copper Carrot. "vanilla glistering is renamed to golden, existing golden slice is renamed to gilded". Blazing Apple: 1.5x a plain apple's food values and Fire Resistance 3 min |
| B56 | drinks | Subtypes of audit B plus a lemonade family; smoothie and soda work waits for food additions (`sweets #10` moves there) |
| B57 | small numbers | Enzyme vinegar 6 per craft; ghost pepper Rage Aura 10 s; iron tool break sound on opening a full can; canned salads take vinegar |
| B58 | Raspberry Pie screens | Ladder cell icons as in audit E; no joke line |
| B59 | `food-tuning #68` | Steady "cancels all but slowness": every slowdown of audit E's table and left-out list, honey jumps included |
| B60 | audit F numbers | Skyland cows 3x; Floralench bushes slow like wild crops; squid 0.75; waystone list 85 %; phantoms flee within 16 blocks and despawn after 10 s (config) |
| B61 | `creative-compat-publish #49` | The run picks a shade per color name, config editable, a screenshot per biome |
| B62 | `mobs/tweaks #20` | The hummingbird feeder also accepts honey |
| B63 | `blocks/dyeing #1` | Build the dyeing plan (dyeing.md 3.8 steps 1 to 7). No chalk dyeing of wool or carpet ("disable chalk dyeing"; if a mod already does it, turn it off) |
| B64 | `blocks/dyeing #4`, `dyeing #11` | Crushed glow ink dye is 1.4.1+. Glow chalk is 1.4.1+: light 7, marks only, "doesnt dye wool or other blocks", washes off fully with soap. Glow ink on wool and carpet stays 1 ink per block in this run |
| B65 | `ui/loadingtips #3` | The fact check and list are in the [investigation plan](plan_1.4.0_investigations.md); tips the owner approves there are written here. Recheck any approved tip about a behavior this run changes |
| B66 | `ui/loadingtips #3` (R1) | Key placeholder if Loading Tips supports one. If not, use default keys and leave `interface #44` (current keybinds in tips) as 1.4.0 work in this run |
| B67 | `ui/loadingtips #3` (R2, R4, R5, R6, R7) | R2: check which containers keep contents, tip matches them. R4: tips about a configurable behavior hide when the config is off. R5: make sticky notes keep their text when picked up, with tooltip line and tip. R6: build the admin flag, CT-096 ships to operators. R7: merge CT-097 into CT-046 and list area first in the hoe tooltip |
| B68 | `misc-gameplay #19` | Campfire fuel: coal, charcoal and bale-like blocks keep the fire lit in rain and give tall signal smoke: coal block, both charcoal blocks, hay bale, straw bale (not rice or oat), all full thatch blocks, coal coke and petcoke blocks, biomass pellet block, dried kelp blocks (vanilla and Upgrade Aquatic). Not log piles. JEI page and tips match |
| B69 | `jei/jei-ordering #2` | The run captures the JEI pages as links and fills all sections in the current order; the owner revises afterward |
| B70 | `gear/tuning #17` | "keep endstone knife and make it copy stones values, purpur should copy flint's values, remove dragon egg shell knife". Stacks of the egg shell knife become the netherite knife (A7) |
| B71 | `gear/tuning #22` | The dragon tooth knife is the best knife, above netherite: about 6.5 damage, other stats in line with dragon gear, magic damage, smithed from a netherite knife and a dragon tooth |
| B72 | `gear/tuning #14`, `#16` | Trims on full standard armor only, no chainmail, leather, cloth or unique models. Keep iron, golden, diamond, netherite, copper, rose gold, echo, felsic, dragon and the turtle helmet; remove leather and chainmail. IE steel and PneumaticCraft compressed iron: B85 |
| B73 | `gear/tuning #16` | "postpone run measure": no trim cost measurement in 1.4.0 runs |
| B74 | `gear/shields #4` | "The code, 40 to 100": raise the shipped shield config (and `configs_edited`) to the code's physical values |
| B77 | `structures/sky #4` | Start round. The nine per-chunk island features (1 per 47 x 47 chunks) are thinned to about 1 per 100 x 100 and moved to y 150 to 230; the structure stays at B9's 1 per 400 |
| B78 | `structures/contents #2` | Start round, replaces B10's oak planks and the set cleanup: "the log stays and crafts to driftwood planks. the entire set stays and is craftable, and any wooden item washed turns to a driftwood item if its in the set". B10's rates stand |
| B79 | golden food | Start round, replaces B55's melon names: "remove golden food golden slice, use glistering as the golden slice in the chain". Vanilla glistering is named Golden Melon Slice and is the input of the enchanted slice, which keeps the name Gilded Melon Slice; `goldenfood:golden_melon_slice` swaps to vanilla glistering |
| B80 | `largecontent/mod-additions #7` | Start round: cave carrots down from 5.2 % of cave floors to about 1.1 %, as the other cave plants |
| B81 | `blocks/new #12` | Start round: Rare Ice is removed; the owner accepts that items frozen inside placed blocks are lost |
| B82 | `gameplay/misc #9` | Start round: a name box in the grindstone screen, active with one item in; taking the item only renames it |
| B83 | `alcohol/vineryport #29` | Start round: "remove the vinery pot, ensure hearth and harvests has heavy behavior and expands to 2x2 when placed as so" |
| B84 | `items/starter-kit #1` | "swap food dict for diet log": the kit holds the Animal Dictionary and the Diet Log. No Food Dictionary, no Liquid Diet Log, and the mods' own first-join books are turned off |
| B85 | `gear/tuning #14`, `#16`, `gear-tuning #12` | "drop trims from both steel armors" (IE steel, PneumaticCraft compressed iron). Copper, echo and felsic keep trims and their drawing is fixed (today the whole suit is tinted) |
| B86 | `merges/materials #4` | The Fruits Delight crate is the preferred nine-apple block, for the crate and sack update; no merge now |
| B87 | `shields #8` | Dispenser fire charges block like other fireballs; Toxin ticks are never blocked; the dragon-breathing fan counts as magic; barbed wire, razor wire, bamboo spikes and guardian spines follow the cactus rule (diamond up); echo and felsic block 100 % of fire |
| B88 | `shields #8` | "split burning bites and rounds between fire and physical damage. shields cant block lava" |
| B89 | `shields #9` | "shielding downward before falling on an icicle/dripstone will block the damage as physical" |
| B90 | `shields #9` | Hits without a position get one and block at the physical value: explosions facing the blast, turret bullets facing the bullet, falling blocks (anvils, dripstone, icicles) looking up |
| B91 | `shields #8` | The rounding stays: a hit that leaves less than 1 damage is fully blocked |
| B92 | `performance-and-server #53`, `wood-recipes #2`, `#5` | Remove smoked, rubber and spirit wood, the Biomes O' Plenty variants of Lightman's Currency, Steam 'n' Rails and Dramatic Doors, and the leftovers of woods already cut; the pack's own stacks and placed blocks become oak. Treated wood in Every Compat: "not in 1.4.0, pin to building update" |
| B93 | `wood-recipes #3`, `#4` | Add Handcrafted furniture recipes for ancient, azalea, blossom, twisted and cherry (after one JEI check); racks and fruit basket in blossom and cherry; tray, basin and cutting board in those five woods and a cherry composter; cherry processing and door recipes. Driftwood: "keep the set, driftwood logs craft to planks, washing logs in create fan creates driftwood" (B78 goes further and stands) |
| B94 | `mod-integration #254` | A baked cave carrot cuts only into the Cave Carrot Patty; Weird Caviar and Seasoned Arthropods are meat meals; Maggot and Mite Crust join the insect meat tag |
| B95 | `mod-integration #254`, `#255` | "disable the 2 miners foods and pin them in the cave update, use the current 2 dishes in the pack": Miner's Takoyaki and Glow Ink Pasta off, Oceanic's Takoyaki and Hostile's Glowing Ink Pasta stay as they are. Miner's Moss is disabled and pinned the same way |
| B96 | `ocean-foods #5`, `canning #29` | Assemblies for the Shrimp, Egg, Caviar, Sea Pickle, Fugu and Elder Guardian Roll (the last two then give 2); Catfish and Flying Fish join the fish tags; heatless crafts for the 12 pot meals; cans for Caviar and Shrimp only; caviar in the Tobiko Roll and one slice of the Salmon Maki hand craft; no fish eggs in Fish and Chips and Cabbage Rolls |
| B97 | `ui/loadingtips #3`, `interface #45` to `#47` | Tips of Creative Compat and Creative Delight are reviewed ([owner's words](investigations_1.4.0/loading_tips_review.md)); every other jar's tips wait for the owner. A scratch test verifies the behavior of every accepted tip. Nether and End tips show only after the player first enters that dimension. "update all tips to reflect current pack behavior" |
| B98 | `interface #47` | The village pause after 5 lost Iron Golems stays 20 minutes; only the config comment is corrected |
| B99 | `sawmill-and-components #17` | Sawdust soaks up creosote in the coke oven again: "the original filled up to 50 mb, restore it in this build with the same behavior". Creative Engineering, step 6: the oven's fluid slot fills sawdust, amounts add up in the item, and at 50 mB it becomes Creosote Soaked Sawdust. Spout and bottling machine recipes stay. The tooltip stays, so nothing in `interface #47` changes for sawdust. Source: class `SawdustFalseFluidHandler` of the July 2026 build (attached to `immersiveengineering:dust_wood`), removed before the first commit |
| B100 | pets (B97, CT-231) | "cats should behave as other pets and wander without a bed too. all pets can guard if they have slept at a bed. update the behavior and tips". Creative Compat, step 6 |
| B101 | Harvestable line | "mark a note for a review of the Harvestable tooltip and its mechanic for 1.4.0": review only; CT-121 waits for it |
| B102 | copycat and framed merge | "a copycat/framed merge should be queued for 1.4.0 and all the tooltips will be updated afterwards". No block mapping is ruled: this run writes a proposal, the build waits for the owner; framed and copycat tooltips and CT-154 wait too |
| B103 | grill tip | The grill tip and tooltip change with B51's Grill any meat |
| B104 | coke oven, extends B99 | "the creosote slot in the coke oven should accept buckets or sawdust and output filled buckets or soaked sawdust" |
| B105 | ovens (OB4) | "use steel oven for cooking for blockheads, oven for the creative delight one, and rename any other oven block away from plain 'oven'. each oven block should have an item tooltip describing its behavior, smoke/smelting vs baking recipes" |
| B106 | shield damage types (OB5) | "sort the damage types and give me a breakdown of where they go to on shields": the list and breakdown are section 8 of [shields_matrix.md](investigations_1.4.0/shields_matrix.md); built with B87 |
| B107 | extends B100 | "animals that dont attack cant guard" |
| B108 | extends B105 | "rename handcrafted to rustic oven, give it a note abount only smoking" |
| B109 | shields, extends B87 to B90 and B106 | "fireballs are half fire half physical as well. gold should block 50 fire, diamond blocks 65. machines count as physical. biomancy spikes is physical, biomany acid is acid" |
| B110 | extends B102 | "all copy cat blocks will become framed blocks (palette swap and recipe swap), framed blocks that exist as copycat blocks are dropped, all framed blocks should function in the schematicannon, create wrench and preview/extend behavior on copycat blocks should be applied to all framed blocks that remain" |
| B111 | extends B110, answers of the [map](investigations_1.4.0/copycat_framed_map.md) section 8 | Look: "Dark wood": the copycat textures of the map's section 6 with palette `framedblocks:textures/block/framed_block.png`, `palette_swap.py`; resource pack "Copycat Framed Block" off. Wrench: "Same as copycats". Half twins: "Keep all seven" (38 blocks dropped, 105 stay). Recipes: "all copycat/framed blocks are made from crafting a framed block (simplest plank and stick recipe) and stonecutting or using those blocks in crafting patterns. use crafting patterns for the standard block shapes, stonecutting for the rest" |
| B112 | replaces B111's stonecutting | "swap stonecutting for framed saw usage. all framed blocks are in the framed saw, more efficient than the shaped crafting recipes with framed blocks (similar to stonecutter)" |
| B113 | `cooking-recipes #2` | "split the assembly collisions by changing recipe order": no two assemblies share a start item and first step; only the order changes, not the ingredients. Step 2c |
| B114 | cats, answers A17 | "cats only attack with the feather on a stick": a guarding cat marks and alerts, it does not attack by itself |
| B115 | shields, replaces a part of A18 | "chemthrower lava and seething fan can be blocked by shields": only touching real lava is never blocked |
| B116 | pets, replaces B107 | "any mob that cant attack still has a guard mode after resting, where they mark mobs and alert the owner. owners should be alerted by a hotbar message saying 'PETNAME has marked a hostile'". Same day: "pets that attack should also send the hotbar line. the other defaults are good" (confirms marking for axolotls and frogs, and at most one alert every 10 s per pet) |
| B117 | `mob-and-block-tweaks #14`, replaces its "twice as late" | "set minimum sleepless nights in a row for phantom spawns to 5, regardless of day length" |
| B118 | `kitchen #43` | Owner, 2026-12-28: "build a fix to keep the client updated on what the next food in the box with the current setting will be if eaten". The tooltip names the real next food in all three settings, on servers too; random picks its next food in advance, so the worst to best range goes (step 4b) |
| B158 | pets, replaces the wander half of B100 (`mod-integration #257`) | "all pets require a bed to wander" (owner, 2026-12-28): a pet must have slept in a pet bed before it can wander, and the line without one reads "Sleeping at a pet bed unlocks more modes". Guard rules (B116) stay. CT-231 follows |
| B119 | `dairy-fats-and-batter #13` | Owner, 2026-12-28: "remove the vintage delight cheese from the pack and leave a note in food additions to reevaluate it for cheese curd use". Wheel and slice hidden without recipe, ids stay; recipes naming the slice (Cheeseburger) take `#forge:cheese`. Owner, 2026-12-28: "hide both": the Cheese Mold and Cheese Curds are hidden without recipe the same way |
| B120 | `ui/misc #1` | Owner, 2026-12-28: the window and taskbar icon is [icon_final.png](renders/game_icon_2026-12-28/icon_final.png): iso cube, unpowered Supplementaries cog block on top, light engineering left, lit Farmer's Delight stove front right, "a 2 px outline of the gold casing on each side" (Create brass casing, laid on with `combine_tex.py`). Creative Common sets it; the shipped PNG needs a `sources.csv` row. The source art is from other mods: check their licenses before release |
| B121 | `dishes/ingredients #9`, `food-textures #2` | Owner, 2026-12-28: Red Mushroom Cheese is named **Chalky Cheese** and mirrors the Flaxen recipe (it already does); Warped Cheese is named **Cyan Cheese** and mirrors the Scarlet recipe (change: sugar in place of any brewing sweetener). Display names only (lang, the two Keg fluids, tips, JEI text), ids stay. New art is committed (f42d2feb8, fd5a1e267) and must be in the built and installed Creative Delight jar, as must B119 |
| B122 | `dishes/ingredients #9` | Owner, 2026-12-28, AskUserQuestion, on Chalky and Cyan Cheese: Keg fluids "recolor to match"; cans "Yes, add both" (with the other can types, step 7); wedges on a coaster "yes, add it". Textures for the fluids and coaster wedges come from the planning session: fluids in the unripe palettes (calcite, warped wart block; owner, 2026-12-28: "match to the unripe colors instead of ripe"), wedges in the ripe ones (approved); models, block code and `cheese_fluids.js` are build work. The uncovered and large 1.4.0 rows: "leave for now, dont execute now" |
| B123 | owner list Q1 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: Nether fog covers distant terrain: `netherFarTerrainFog = true` (replaces the 2026-12-02 ruling) |
| B124 | owner list Q2 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: A placed storage pot backpack skin shows the backpack's contents |
| B125 | owner list Q3 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: Dragon Horse Armor is made from netherite horse armor |
| B126 | owner list Q7, `wthit #18` | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: Block heat and mob temperature lines need a thermometer, worn or carried; the placed wall thermometer reads for anyone. Pot slots, harvest line and inventory lines always show |
| B127 | `wthit #18` | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: Fluid bars show without goggles; energy bars and engineering process progress stay behind goggles; other blocks' progress is not gated. Later work: `engineering-recipes #8`, `magic-recipes #2`, `wthit #27`, `loot-tables #9` |
| B128 | owner list Q4 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: Coasters and hand show the pink Dragon Brew tankard ([candidate](renders/dragon_brew/coaster_candidate_x8.png)) |
| B129 | owner list Q6 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: Canned Caviar and Canned Shrimp are built with a copy of an existing fish can sprite |
| B130 | owner list Q8 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: The Frosted Dungeon places no soul fire; lanterns stay |
| B131 | owner list Q9, B120 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: New window icon, replacing B120's art: top Design n Decor `block/signs/gear`, left Engineer's Decor `small_electrical_furnace_front_lit`, right Farmer's Delight lit stove, a 2 px vanilla gold block frame on the whole cube ([grid](renders/game_icon_2026-12-28/swap_faces_grid.png): A3, C2, C1, D3). Owner sees the render before it ships |
| B132 | owner list Q10 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: The six Fancy Crops based textures are recolored on the client from the player's own copy (vanilla art when it is missing); the PNGs go, and the deploy tool stops shipping the Fancy Crops zip |
| B133 | owner list Q11 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: The owner reviews the other mods' loading tips before 1.4.0 ships |
| B134 | owner list Q12 | Owner, 2026-12-28, AskUserQuestion on owner_lists.md: The JEI order stays as built and is reviewed during the 1.4.0 tests (screenshots and a user check) |
| B135 | A24, owner lists 5 | Owner, 2026-12-28, AskUserQuestion: Food choices of owner_lists.md section 5 stand (keg days, Dragon Brew, whole root vegetables, raw rolls, Blazing Apple, meat cultures, Cheese Burger, oven, Banana Bread, mason jars, can art and meal types), except: fish takes more flavors (list to be ruled), and the missing pies, cake and cans are pinned until the food additions update |
| B136 | `A25`, cows and goats | Owner, 2026-12-28, AskUserQuestion: A cow refills 4 mB/s, also while unloaded. A mooshroom milks mushroom stew, a moobloom the suspicious stew of its flower, a goat goat milk, into bucket or bottle (no goat milk jar, owner 2026-12-28; milk containers are reviewed in the food additions update) |
| B137 | crops below Y 48 | Owner, 2026-12-28, AskUserQuestion: Bone meal does not work on crops below Y 48 |
| B138 | jungle rivers | Owner, 2026-12-28, AskUserQuestion: Jungle river plants are placed by chunks holding both a jungle and a river biome, using the river weather system's neighbor biome search |
| B139 | guard pets | Owner, 2026-12-28, AskUserQuestion: Pets do not guard while the owner is not near and guard again on return; attacking pets still attack mobs that come close |
| B140 | owner lists 5, gear and world | Owner, 2026-12-28, AskUserQuestion: Gear and world choices stand as built |
| B141 | `ui/misc #1`, replaces B131 | Owner, 2026-12-28: Window icon: Design n Decor gear sign on top, Engineer's Decor lit electric furnace left, Farmer's Delight lit stove right, a 1 px vanilla gold block edge on every face ([icon](renders/game_icon_2026-12-28/icon_v3_1px_electric.png)); the four window PNGs are replaced, the jar is not yet rebuilt |
| B142 | B135, fish flavors | Owner, 2026-12-28: Fish also takes garlic, onion, pepper powder, chili powder, cumin, honey mustard and buffalo sauce (no sugar or cheese) |
| B143 | B139, guard pets | Owner, 2026-12-28: While the owner is away a pet leaves its guard radius alone but still attacks a hostile mob that comes right up to it |
| B144 | owner lists 5, dyeing and blocks | Owner, 2026-12-28: The dyeing, block and interface choices stand, except: a Sharestone is dyed only from the item, not in the world; Blossom is P3 pale 1 ([wood kitchen plan](plan_wood_kitchen.md) R22) |
| B145 | Creative Frames defaults | Owner, 2026-12-28, AskUserQuestion: The Engineer's Hammer takes all of the Framed Hammer's behavior (right-click takes the inner block out; its left-click modes); item frames take fluids (CF87). The other frames defaults on use, recipes and names stand |
| B146 | setup A22, temperature gauge | Owner, 2026-12-28, AskUserQuestion: The gauge by the hotbar also uses the 0 to 100 scale, not degrees Fahrenheit |
| B147 | setup A15, golden cakes | Owner, 2026-12-28, AskUserQuestion: Golden cakes give a golden cake slice, with stand-in art until its texture swap in the food additions update |
| B148 | setup A25, kimchi | Owner, 2026-12-28, AskUserQuestion: The kimchi recipe always gives its secondary as a pickled output; more pickled foods become kimchi recipes in the food additions update |
| B149 | setup A1 to A27, build A6 to A30 | Owner, 2026-12-28, AskUserQuestion: All other setup and build agent defaults stand |
| B150 | `baking/baked-goods #27`, dough art | Owner, 2026-12-28, chat: dough textures and blocks, the Nether Sourdough Loaf item, new potato, nut and nether sourdough dough blocks and the dough JEI order (replaces the 2026-10-25 'no nether block' ruling): "all approved, add this to the 1.4.0 build". Spec: [dough_art.md](todo/build_1_4_0/dough_art.md) (step 7d) |
| B151 | `mod-integration #8` | Owner, 2026-12-28, chat: Courier Spawn Point = spruce delivery table, chart and compass on top, one Wares package at 80 % and 67.5 degrees (option "b"). Spec: [art_7e.md](todo/build_1_4_0/art_7e.md) |
| B152 | `largecontent/mod-additions #59`, `textures/food #9` | Owner, 2026-12-28, chat: salt lick "approved" as one plain block lowering by layers, no new model ([art_7e.md](todo/build_1_4_0/art_7e.md)); current jellos approved, garnishes wait for food additions |
| B153 | `largecontent/mod-additions #59` (OC1) | Owner, 2026-12-28, chat: "add the thin wooden tray from the large salt lamp to the bottom of the salt lick, build a new salt lick recipe with 2x2 salt blocks on top 2x1 spruce slabs, leave it like a plate to be broken for 2 spruce slabs to drop" |
| B154 | `mod-integration #8` (OC2) | Owner, 2026-12-28, chat: the Courier Spawn Point recipe is 'ppp', 'ptp', 'pcp': p planks, t cartography table, c chest |
| B155 | `largecontent/mod-additions #59` (OC3, tray) | Owner, 2026-12-28, chat: tray renders "approved"; "rock salt blocks should stop being licks once a lick is craftable, and the tweaks to disable world gen rock salt from being licks should be removed as well to clean up the feature" |
| B156 | `dairy-fats-and-batter #4`, whale oil cauldron | Owner, 2026-12-28, chat: "the blubber and oil states are approved. when heat is applied to a full blubber cauldron, it goes into a boiling state, where the floating globs on the inside are removed, and steam bubbles pop on the surface. this requries an in game check after build. the boiling state transitions to the oil state like usual" |
| B157 | `ui/loadingtips #3` (B97, B133) | Owner, 2026-12-29, chat: every section 2 loading tip is reviewed; 2.3 to 2.15 are final in the CSV `final_text` and the 2026-12-29 table of [loading_tips_review.md](investigations_1.4.0/loading_tips_review.md). CT-265 is Nether gated. The message arrow tooltip adds "Message for you, sir". Silver conductivity and rubber insulation are later versions (`ports/cavesandchasmsport #3`, `electrified-blocks` row) |

B100 to B112 (B107 to B112 in later rounds) were given in the investigation session on 2026-12-27 and relayed here.

Ruled earlier and part of this run: `alcohol/vineryport #29`, `gear/shields #3`, `gameplay/misc #9` (renaming goes in
the grindstone, `gear-tuning #6`), `misc-gameplay #5` (End only), `potions/potions #7` (the two brews of food plan 4.20).

## Agent defaults (unconfirmed)

None waiting. A1 to A5 are rulings B45 to B49. Where an audit or the food plan differs from a ruling here, the ruling
wins; audit defaults no ruling names stand as written there.

- A6: B50 "served raw" includes rolls with kelp or sea pickle; the run lists every food that gets or loses an effect.
- A8: `minecraft:darkness` in B2 is applied at level II as ruled, although DF4 (2026-12-05) found some effects have no level II.
- A9 (B83): the grapevine pot item swaps to the stomping basin and its recipe goes. The block stays registered so placed pots
  load; breaking one gives its contents back.
- A10 (B78): washing is Create's fan washing, one recipe per item type of the driftwood set, from any other wood's form.
- A11 (readings by the investigation session, not the owner's words): B84 no Liquid Diet Log and no first-join books; B88 the
  half and half split, and lava does not wear the shield; B89 "looking down" as the test, and icicle landing leaves the cold
  tag; B95 disabled means hidden without recipe, ids stay.
- A12 (B109, readings of the investigation session): the sides machines and spikes are blocked from, the chest bite counted with
  the spikes, lingering Corrosive ticks unblocked; section 8 of the shield matrix lists them. Do not use the whole `machinery`
  tag, and give fireballs and the acid shot their own check, since projectiles are tested first.
- A14 (B110, reading): the copycat blocks stay as the working blocks and take the framed look, names and recipes. The shape list
  and the palette sources go to the owner first. A dropped framed block holds a camo block: placed ones need a conversion that
  keeps it, never a plain id swap. Map and size of the work: [copycat_framed_map.md](investigations_1.4.0/copycat_framed_map.md);
  its section 8 is answered by B111.
- A13 (`structures/contents #10`): waystones enter the diamond pickaxe tag only together with the Creative Compat code that
  stops a lesser tool from breaking them (step 6); the tag alone would destroy the block for nothing.
- A15 (B111): the base item is the Framed Block (`copycats:copycat_block`, in place of `framed_cube`), 4 from the plank and stick
  recipe framed cubes have today; blocks that need more than wood keep their extra ingredient; output counts go to the owner as a
  list. The zinc recipes go. Every framed and copycat block is in the Framing Saw at a better yield than its
  crafting pattern (B112); check first that the saw can make another mod's block.
- A16 (step 6 design, [step6_design.md](todo/build_1_4_0/step6_design.md)): End death keeps XP and Curse of Vanishing items, and
  counts deaths by other players (`misc-gameplay #5`).
- A17 (B100, B114, B116): axolotls and frogs guard by marking, because their own AI works against an attack goal. A pet that
  attacks while guarding also makes its target glow, so that the hotbar line is true. Guard radius 10, chase limit 16, bed within 32 blocks; a mark glows for 3 s and the
  line comes at most every 10 s, the times Cozy uses for cats.
- A18 (B87 to B90, B109): looking up or down for a shield means 45 degrees or steeper. A machine hit with no machine block found
  nearby is blocked from any side. The Chemthrower's lava and the seething fan (B115) count as fire, like Create's lava fan.
- A19 (B92, B78; [step3c_design.md](todo/build_1_4_0/step3c_design.md)): the switched-off twisted and cherry Lightman's Currency blocks
  go, the driftwood ones stay. The leftovers of cut woods include river's sign post and bark. The 656 blocks cut earlier become oak too
  in worlds not opened since; converted worlds keep what they have. The cheaper creosote recipe goes with smoked planks.
  Contents of placed chests, drawers and shelves and the curves of tracks are carried over.
- A20 (B117): a night counts when the player is online at its end (sunrise) and has not slept during it; sleep, or anything else that
  resets the time without sleep, starts again at 0. Phantoms come from the night after the fifth. The rule that they
  attack only sleepless players uses the same count. Config `[phantoms] sleeplessNights = 5` takes the place of `insomniaMultiplier`.
- A21 (B51): cooked fish takes Grilled and salt but no other flavor. The Grill uses the smoker's time and burns food at twice that. The
  sugar and ghost pepper pair stays defined but no food can reach it.
- A22 (step 4b): a heavy Stomping Basin landing starts at 11 armor points and presses 34 % more. A placed Grapevine Pot stays and works until it
  is broken; its item becomes a Stomping Basin. A cow counts a wooden bucket and a Deployer too; mooshrooms count, goats do not. A jar clicked on a
  block of jars joins it. Banana Bread is baked in the oven only. The other defaults are in step4b_results.md section 3.
- A23 (step 4c): a root vegetable slot counts whole vegetables, not slices, so eight soups differ from audit E (Beef Stew 8, not 10; Pufferfish
  Stew 14, not 11). Blazing Apple keeps Absorption III; Blazing Sauce gets its Fire Resistance time. Foods with an already ruled Comfort or
  Nourishment keep the length. Raw skewers and meat cultures are edible but do not count as "any raw meat". More: step4c_results.md section 4.
- A24 (step 6 part 1): keg times are 4 days for drinks from plain liquids, 2 for second-stage drinks, 1 for cheeses and the rest; kegs stand
  still while the day clock does. Dragon Brew has the Dragon Tonic's effects plus Tipsy and Intoxication, no hunger. A placed Vintage Cheese
  Wheel still drops its slices. "Doesn't drop" covers the Geode budding blocks and Budding Amethyst.
- A25 (step 6 part 2): Pinned, Shocked and wire hold still hold a Steady player; Hanging Cobweb counts as a web for everyone; spiders also walk
  through razor wire, which still hurts them; only the coke oven soaks sawdust; upgraded gear comes out undamaged; crops below Y 48 grow at half
  speed only in the Overworld; a refinery pile is one ore, diamond 1 in 12 below Y 0. An unloaded keg makes as many batches as a loaded one.
- A26 (step 6 part 3a): echo Darkness shows as I (level cap). Dragon horse armor (15) is still made from diamond horse armor. The grindstone name
  box appears with one item in; a shift-click needs room for the whole result. The gamerule `grindstoneRepairsAll` is off.
- A27 (step 6 part 3b): horses, their kin and chested elephants have no guard mode; elephant, grizzly bear and saddled komodo dragon take it by
  sneak and click. Neutral mobs count as hostile once angry. With the owner offline, guards leave Creepers and Ghasts. Pets that already
  wander without a bed keep it until the next click. The switched-off FTB Essentials commands are off for operators too. Portstones and
  warp plates keep their tool. Hanging Cobweb is not in the pack (Creative Worldgen keeps it out), so its part of A25 has no effect.
- A28 (step 6 part 3c): Nether fog colors are one shade per named color, `[fog]` in the config; distant terrain keeps no fog (ruling of 2026-12-02).
  Squid 0.75 of vanilla. Two hits per corpse stage. "Beside a jungle" is within 32 blocks. Goggles hide engineering lines and bars; block heat,
  mob temperature, thermometer, pot slots and the harvest line stay visible. `/cc` needs permission level 2.
- A29 (step 6 part 3d): Vibrant Vaults and shipping containers cannot be dyed or soaped in the world, because they spill or double what they hold;
  beds, bedrolls, hammocks, sleeping bags and skull candles are left out too. Dye also works on undyed blocks. A toolbox, valve handle, seat or sail costs 1 dye; a sail still passes its own color on for free.
  Lightman's machines need the trader's `editSettings` right; anyone may dye a sharestone, as anyone may rename one here. Botany pots can be dyed.
- A30 (step 7): no can for scones, Croissant and Waffle; Escargot, Slabdish and Coconut Curry in `meal/other`; the two cheese cans and pie fillings use
  existing can sprites; JEI guesses G10 to G18 of [plan_jei_order.md](plan_jei_order.md).
- A31 (steps 7e, 7f): the empty Salt Lick tray takes no Rock Salt back and is a block of its own, so it melts no ice; honeycomb still stops
  the wear; a worn lick keeps its layers when broken; every old lick, placed or worn, loads as a full Salt Lick. The Courier Spawn Point's
  front faces the player who places it. The whale oil cauldron goes back to the resting look when the heat below is gone.
- A32 (step 9): rates the owner ruled stay as they are although little grows: Mint ponds, driftwood on rivers and beaches, Huge Inky
  Caps in the dark forest. The measured numbers are questions in [user_checks.md](testing/user_checks.md).
- A33 (step 9): wild turnips on stone cliffs get gravel under them, as the sea beets do; without it none grew there.
- A7: stacks of the removed dragon egg shell knife swap to the netherite knife (the new smithing base).

## Investigation results

Written here by the [investigation run](plan_1.4.0_investigations.md): one line per item with a link to its report, the
owner's ruling, and the work it adds to the Order table. Run 2026-12-27; reports and images are in
[investigations_1.4.0/](investigations_1.4.0/) and [renders](renders/investigations_1.4.0/). Each report says what it did
not verify. Read the report before building its line.

| Item | Report | Ruling | Work added (step) |
|---|---|---|---|
| Starter books (B15) | [starter_books.md](investigations_1.4.0/starter_books.md) | B84 | 2: kit; `giveBookOnStartup` off (Alex's Mobs); `giveBooksOnFirstJoin` off (Raspberry Pie) in `defaultconfigs/`, `configs_edited/` and on the live server at deploy |
| Trim renders (B25) | [renders.md](investigations_1.4.0/renders.md) 1, [IE steel](renders/investigations_1.4.0/ie_steel_all_trims_front.png), [other sets](renders/investigations_1.4.0/trims_other_sets.png) | B85 | 2: trim tag; 3: client mixin so the trim layer uses the trim texture on every item |
| Apple blocks (B22) | [renders.md](investigations_1.4.0/renders.md) 2, [blocks](renders/investigations_1.4.0/apple_blocks.png) | B86 | none |
| Shield matrix | [shields_matrix.md](investigations_1.4.0/shields_matrix.md), [table](investigations_1.4.0/shields_matrix.csv) | B87 to B91 | 3: damage tags; 6: Creative Equipment code and config, with B74 |
| Wood types (B14, B75) | [wood_types.md](investigations_1.4.0/wood_types.md), [table](investigations_1.4.0/wood_types.csv) | B92, B93, B78 | 2: recipes; 3: cuts, swaps, dictionary keys; 4: new kitchen blocks |
| Miner's overlaps (B40) | [miners_overlap.md](investigations_1.4.0/miners_overlap.md) | B94, B95 | 2: recipes, tag, `meals.csv` cells; 4: the disabled items if a jar must hide them |
| Seafood merges (B42) | [ocean_merges_left.md](investigations_1.4.0/ocean_merges_left.md) | B95, B96 | 2: tags, recipes; 7: two cans |
| Caviar recipes (B43) | [caviar_recipes.md](investigations_1.4.0/caviar_recipes.md) | B96 | 2: recipes, with food plan 4.19 |
| Loading tips (B65) | [loading_tips.md](investigations_1.4.0/loading_tips.md), [review](investigations_1.4.0/loading_tips_review.md) | B97, B98 | 3: dimension gate, with B66 and B67; tips of 2.1 and 2.2 in the step of their jar; wrong texts of section 7; 9: tip check |

Notes for the build:

- B88: a hit that is both a bite or round and fire is reduced half by the fire value and half by the physical value
  (agent reading). Lava passes every shield and does not wear it.
- B89 and B90: today's facing check is horizontal only (`ShieldBlocking.facesSource`), so looking up or down needs its
  own rule. Dripstone landing (`stalagmite`) and icicle landing leave the cold tag and count as physical.
- B93 trays and cutting boards need the owner's pick of source and palette. Without it, build the blocks that need no new
  art and leave these two listed as open. The same goes for the two can labels of B96.
- B97: tip texts for Creative Compat and Creative Delight are final (2026-12-27): the "Revised tips" table of
  [loading_tips_review.md](investigations_1.4.0/loading_tips_review.md) first, then `final_text` in
  [loading_tips.csv](investigations_1.4.0/loading_tips.csv). Hold CT-023, CT-208, CT-238 and CT-247 until their work is built;
  write CT-233, CT-261 and CT-268 only once confirmed in game; never CT-028, CT-116, CT-200 or CT-062. The Oven texts wait
  for the owner; the sawdust tooltip is right again after B99.
- B95: disabled means hidden and without recipe, like other disabled items; ids stay, so nothing in a world is lost.

Deferred:

| What | Where |
|---|---|
| Treated wood in Every Compat | `wood-recipes #5`, version `building` |
| Uses for Miner's Moss, Takoyaki and Glow Ink Pasta | `mod-integration #255`, version `cave` |
| More shields in loot tables | `loot-tables #8`, version `loot` |
| Nine-apple block merge | crate and sack update, B86 |
| Loading tips of 2.3 to 2.15 | owner's review, `ui/loadingtips #3` |
| Tip weights | `interface #33` |
| Loading tips that follow later work | 036 with `items/jars #14`, 201 with `mod-integration #256`, fodder with `gameplay/blockrunner #13` |
| Rename of one Oven, shield tag housekeeping | [open decisions](plan_1.4.0_build_decisions.md) |

## Order

**Resumed 2026-12-28 after a reboot ([resume.md](todo/build_1_4_0/resume.md)): steps 7b to 7f are installed, step 9 goes on.**

One code-writing agent at a time. Shared dicts and helpers first; finish a jar's edits before building it once. Rows
ruled above join the step of the jar they touch.

| Step | Work | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 0 | Preflight, premise checks, the start round of questions | agent, owner | no | done 2026-12-27 | none |
| 1 | Wave 1 of the food plan (R3): review the uncommitted diff, finish, check, commit | agent | 2026-12-27, installed | not run | none |
| 2 | Food plan R4 wave 2 (scripts) and audit F BUILD 1; rulings that need no jar: B6 to B11 worldgen data, B13, B14, B72, B74, B84, B85 (tag), the recipe and tag work of B93 to B96 | agent | 2a done and installed 2026-12-27; 2b (food recipes) done 2026-12-27; 2c (assembly order, wild crops, skewers, enzymes, woods, kit) done 2026-12-27 | not run | step 1 |
| 3 | Creative Common: dicts for every later step first, then audit F BUILD 2, B2 to B4, B17 (`ui/effects #10` if Java), B63 dyeing, B66, B67 (tip code), B68, B85 (trim drawing), B87 to B89 (damage tags), B92, dictionary keys of B93, B97 (dimension gate) | agent | done and installed 2026-12-27: 3a (gameplay), 3b (tips), 3c (woods), 3d (B117) | not run | step 1 |
| 4 | Creative Delight: R4 waves 3, 4, 5 and 7, audit F BUILD 7, B16, B24, B33, B34, B37, B39, B40 (cave carrot), keg times of B38, B41, B44, B48, B50 to B57, B59, B62, B70, B71, B93 (kitchen blocks), B97 (its tips), B103, B105 (oven names and tooltips) | agent | yes: 4a done (B16, B51, B52, B103, B105, B108); 4b done (the rest, B83, B118); 4c done (food values and effects); 4d done (B119, `fruit #5`) | not run | step 3 |
| 5 | Raspberry Pie (R4 wave 6), B30 | agent | yes | not run | step 3 |
| 6 | Engineering, Atmosphere, Worldgen, Equipment, Compat: audit F BUILD 3 to 6 and 8, B15, B18 to B21, B27 to B29, B31, B32, B38 (Brewing), B40 (bear dust), B59 to B62, B87 to B91 (Equipment, with B74), B97 (Compat tips), B98 to B101, B104 to B109, B114 to B116, B120 (window icon, Common), waystone tag with its code (A13). In parts: 6.1 done (Common, Brewing, scripts, icon, cheeses B119, B121, B122); 6.2 done (Engineering, Atmosphere with Steady, Worldgen); 6.3a done (Equipment: shields, grindstone, gear stats); 6.3b done (Compat: End death, pets, Rare Ice, FTB, waystones, vines, fixes to 6.2); 6.3c done (B17, B18, B61, B62, audit F BUILD 8 rest, JEI potion sorting, `wild-crops #26`); 6.3d done (block dyeing: B63, B64) | agent | yes | not run | step 3 |
| 6b | **Own session, high priority.** Creative Frames (B102, A14, A15; not B110 to B112): built from [plan_creative_frames.md](plan_creative_frames.md) by its own session with the prompt in that plan. Code slot: after step 6 is committed and installed, before steps 7 (JEI order, dump), 9 and 10. **When the slot is free, send that session "go"** (`ListAgents`: "Creative Frames build plan 1.4.0"; `SendMessage`): it waits for the message and does not poll | Creative Frames session | built and installed 2026-12-28 | FRM-01 to FRM-18 and FRM-20 to FRM-25 pass, owner looks open | done; rows `decor-and-framed-blocks #16`, `#17`; open items in [plan_creative_frames_decisions.md](plan_creative_frames_decisions.md) |
| 7 | Food families, one dump, can types (R4 wave 8, the two cans of B96); then JEI order fill, [plan_jei_order.md](plan_jei_order.md) steps 3 to 6 (B69), without R15 (framed and copycat pairs): CF46 and CF52 of [plan_creative_frames.md](plan_creative_frames.md) replace it, built in step 6b | agent | built and installed 2026-12-28 ([results](todo/build_1_4_0/step7_results.md)); Caviar and Shrimp cans wait for a label | client starts, 0 failed recipes | none |
| 7b | Wood kitchen blocks, Blossom and Ancient recolor, cherry ladder and bookshelf: [plan_wood_kitchen.md](plan_wood_kitchen.md) Build list; rows `wood-recipes #4`, `#7`, `#8`, `#10`, `texture-tooling #14`, `blocks/framed-and-decor #14` | agent / owner (look-check) | built and installed 2026-12-28 | server rows PASS 2026-12-28 ([run doc](testing/scratch_run_2026-12-28.md)), client rows done 2026-12-29, looks in [user_checks.md](testing/user_checks.md); results: [step7bf_results.md](todo/build_1_4_0/step7bf_results.md) | none |
| 7c | Rulings B123 to B132, B135 to B139 and B142 to B148 (answers to the owner lists) | agent | built and installed 2026-12-28 | server rows PASS 2026-12-28 ([run doc](testing/scratch_run_2026-12-28.md)), client rows done 2026-12-29, looks in [user_checks.md](testing/user_checks.md); results: [step7bf_results.md](todo/build_1_4_0/step7bf_results.md) | none |
| 7d | Ruling B150: dough textures, three dough blocks, Nether Sourdough Loaf, JEI order: [dough_art.md](todo/build_1_4_0/dough_art.md) | agent | built and installed 2026-12-28 | server rows PASS 2026-12-28 ([run doc](testing/scratch_run_2026-12-28.md)), client rows done 2026-12-29, looks in [user_checks.md](testing/user_checks.md); results: [step7bf_results.md](todo/build_1_4_0/step7bf_results.md) | none |
| 7e | Rulings B151 to B155: Courier Spawn Point model and textures, salt lick layers: [art_7e.md](todo/build_1_4_0/art_7e.md) | agent | built and installed 2026-12-28 | server rows PASS 2026-12-28 ([run doc](testing/scratch_run_2026-12-28.md)), client rows done 2026-12-29, looks in [user_checks.md](testing/user_checks.md); results: [step7bf_results.md](todo/build_1_4_0/step7bf_results.md) | none |
| 7f | Ruling B156, whale oil boiling state (`WhaleOilCauldronBlock`, blockstate): a state for a full, heated blubber cauldron that draws the blubber surface without the `bubbles3` globs; keep the surface bubble-pop particles; the step to oil is unchanged; heat removed -> the resting look returns (agent default). In-game check CQ-FO-87 | agent / owner (look-check) | built and installed 2026-12-28 | server rows PASS 2026-12-28 ([run doc](testing/scratch_run_2026-12-28.md)), client rows done 2026-12-29, looks in [user_checks.md](testing/user_checks.md); results: [step7bf_results.md](todo/build_1_4_0/step7bf_results.md) | none |
| 8 | Lists from the build for the owner: B13 leaf list, B24 changes, B38 keg table, B39 renames; audit F DONE rows closed | agent | written 2026-12-28: [owner_lists.md](todo/build_1_4_0/owner_lists.md); add what step 7 changes | not run | steps 2 to 7b |
| 9 | Server runs, then client runs, fix and retest until none fails, the behavior of every accepted tip (B97) included; perf last and alone | agent | done 2026-12-29 | no open failure: servers, pair, clients, world generation and performance in the [run doc](testing/scratch_run_2026-12-28.md); looks wait for the owner | steps 2 to 7b |
| 10 | Final `/dumpall`, `check_all`, `check_all --docs`, writeups, test lists, user checks, changelog, hand-over | agent | done 2026-12-29 | dump with 0 failed recipes; tables of food, item physics and stack sizes current; 14765 blocks and 758181 block states [15115 and 763791 on 2026-12-23] | step 9 |

Briefs (premises checked against the code 2026-12-27; read the one for your step before editing):
[step 1](todo/build_1_4_0/step1_wave1.md), [steps 2 and 3](todo/build_1_4_0/step2_3_brief.md),
[food: steps 2, 4, 5 and 7](todo/build_1_4_0/step4_5_7_food_brief.md), [step 6](todo/build_1_4_0/step6_brief.md) with its [design](todo/build_1_4_0/step6_design.md) (End death, pets, shields; it wins over the brief). B77 to B83
answer their owner questions.

Step corrections from the briefs: B30, B37, B47 and B59 (Common part) belong to step 3; B2 to B4, keg times, the hummingbird feeder and knife stats
to step 6; B9 heights, B10 rates, B11 ore depth and B80 to the Creative Worldgen build.

Step notes:
- Every row: check the premise against the code first; a row already done is closed with evidence.
- Each step ends with build, `installToMods`, `tools/todo.py` log, commit of that step's files by path and push to
  `agent_staging`, then the Order table and Running changes. A later session resumes from there.
- Steps 4 to 6 build each jar once; step 7 may need a second Creative Delight build.

## Execution prompt

Close the game first; no other session may build or test. Paste into a new session:

```
Execute feature_writeup/plan_1.4.0_build.md (the 1.4.0 build plan and run doc).

Start
1. python3 tools/session_role.py impl (no other session in impl). Read CLAUDE.md, the plan, its decisions doc,
   plan_food_farming.md "Build plan: 1.4.0 cooking" (R2 to R7), the four audits in feature_writeup/todo/cooking_1_4_0/,
   dyeing.md 3, old_plans_need_execute/plan_creative_tips.md, plan_jei_order.md
   and skill scratch-test with its gotchas.
2. No game JVM (redacted ps, CLAUDE.md) and testing/RUNNER.md idle before any Gradle run, boot or dump.
3. Run git status. The uncommitted development/ and kubejs/ recipe changes are wave 1 (food plan R3): yours to finish.
   Leave the owner's other uncommitted files (config/, textures, texturetools/, tools/) out of every commit.
4. Check premises for the whole plan, then ask me every question in one round, including the open ones in the
   decisions doc. After that round never prompt me again: take the safest default, write it under Agent defaults or in
   the decisions doc, and continue. Never take an action that loses data.

Work steps 1 to 10 of the Order table. The owner rulings are settled; do not ask them again. One code-writing agent at
a time; other subagents where they help. Rules for build agents: food plan R6. Never draw, recolor or generate a
texture without the source and palette I named. Never delete an item id without a swap entry (only exception:
delightful:chunkwich, B33, and the kebab and bibimbap items, B54). Skip everything in
plan_1.4.0_investigations.md, including gear/shields #4 in audit F; do build what its results added
to the plan under "Investigation results" (read its notes and the linked report first). Loading tips: only the revised
tips of loading_tips_review.md (Creative Compat and Creative Delight); no tip of another jar until I have reviewed it.

Test: write rows for everything built (test prefixes from testing/test_prefix_index.md). Throwaway servers and clients
are authorized, one game JVM at a time, Distant Horizons off unless the row needs it. Fix every FAIL or crash, rebuild,
rerun it and the rows near it until none fails; a test fault is fixed and rerun the same way. Looks, art and choices of
mine stay open with a screenshot link, listed in testing/user_checks.md. New worldgen rates: report a before and after
table from tools/gen_structure_groups.py and a locate check on a fresh world.

Resource watch (with Monitor): keep 8 GB free on / before every boot, build and dump (process old perf/runs folders,
write reports, then delete raw data, oldest first; keep perf/baselines, this run's folders and anything a run doc
links; never delete saves/, simplebackups/ or anything outside test output). No Gradle while a game is up. Under 1.5 GB
available memory or climbing swap: stop your own game by pid. No log output for 10 minutes: stop that game by pid,
diagnose, rerun.

If context or time runs short, finish the current step, commit, record the state in the plan and say where to resume;
the same prompt resumes it.

End: hand over test ids, my looks and lists to mark (with links), agent defaults, unbuilt rows and why, jars not
installed, disk cleared, and whether a changelog bullet was added.
```

## Running changes

- 2026-12-27: plan written in a planning session with the owner's rulings; nothing built.
- 2026-12-27: B63 to B69 added (dyeing, loading tips, campfire fuel, JEI order); nothing built.
- 2026-12-27: audits and investigations split into [plan_1.4.0_investigations.md](plan_1.4.0_investigations.md).
- 2026-12-27: B70 to B74 (End knives, armor trims, shields) and the investigation results section added; nothing built.
- 2026-12-27: run started. Premise briefs written, start round answered (B77 to B83), A8 to A10 added.
- 2026-12-27: step 1 built and installed (Creative Common, Creative Delight). Fixed on review: install lint guard, Chicken Salad
  onion, a clashing Steak and Potatoes assembly.
- 2026-12-27: investigation run finished: rulings B84 to B98, "Investigation results" and the Order steps filled in, tip rule
  added to the prompt. Nothing built by it.
- 2026-12-27: step 2a built: dictionary keys, B6 to B11 rates, B13, B14, B68, B72 with B85, B74, B78, B80, audit F BUILD 1. Before and
  after rates: [step2a_results.md](todo/build_1_4_0/step2a_results.md). The waystone tag is held back (A13).
- 2026-12-27: step 2b built: food recipes, B39, B48, B94 to B96 ([table](todo/build_1_4_0/step2b_results.md)).
- 2026-12-27: step 2c built: B57, B84, B93 recipes, B113, food plan 4.20, 4.22, 4.23 ([results](todo/build_1_4_0/step2c_results.md)).
  Left for later steps: jungle river check, gravel survival, FM13 and mini pumpkin (Java); racks, fruit basket, basins and
  cherry composter (step 4); trays and cutting boards (owner art). Left alone: a Deployer cannot make Empty Cans because Power Grid's transformer core starts the same way; pressing first there would turn plates left under any
  Press into cores.
- 2026-12-27: step 3a built: audit F BUILD 2, B4 framework, B12, B30, B37, B47, B59 (Common part), B85 trim drawing; config keys, old
  ids and what step 6 still owes: [step3a_results.md](todo/build_1_4_0/step3a_results.md). `ui/misc #1` waits for the owner's icon.
- 2026-12-27: 35 draft test rows for steps 1 and 2, with older rows to correct: [tests_draft](todo/build_1_4_0/tests_draft/README.md).
- 2026-12-27: step 3b built: tip fields, chat tips, 130 pack tips, corrected tips and tooltips; held tips and tips that steps 4 and 6
  must change: [step3b_results.md](todo/build_1_4_0/step3b_results.md). Phantom limit is 2 hours of play (2 pack days), not 6 days.
- 2026-12-27: step 3c built: 469 wood ids cut, all become oak ([results](todo/build_1_4_0/step3c_results.md)). Do not open a world with
  smoked chests or drawers that matters before the before/after test has passed.
- 2026-12-27: step 3d built: phantoms after 5 sleepless nights (B117), in place of the 2 hour limit.
- 2026-12-28: steps 7b to 7f built and installed, dump `b140_dump3`, generators rerun: [art_7e.md](todo/build_1_4_0/art_7e.md),
  [dough_art.md](todo/build_1_4_0/dough_art.md), [plan_wood_kitchen.md](plan_wood_kitchen.md). No animal is milked into a jar (B136 replaces
  the last line of A22 about goats and mooshrooms).
- 2026-12-28: step 9, server rows: no FAIL left ([run doc](testing/scratch_run_2026-12-28.md), "Resumed run"). Fixed: Suspicious Stew by the
  bucket did not craft into bowls. Step 10's changelog and writeups are written (commit bf0c4a18e).
- 2026-12-28: step 7 built: food families, cans, JEI order, two dumps, three bugs of step 4 fixed: [step7_results.md](todo/build_1_4_0/step7_results.md).
- 2026-12-28: fix to part 3d: campfires take dye, Tinted Campfires' own click listener is off (it wasted dye and spilled food), Create's free dye asks for
  building rights. Next is step 6b; its session was not open at this point, so the go has not been sent.
- 2026-12-28: step 6 part 3d built, step 6 complete: dye and soap keep what a block holds, new color families, soap on unclean blocks, glow ink on wool:
  [step6_3d_results.md](todo/build_1_4_0/step6_3d_results.md). Step 7 runs `/dumpworldjei`, then `tools/gen_jei_world.py`; not before.
- 2026-12-28: step 6 part 3c built: JEI effect page, villager screen, Nether fog, feeder, names, fuel tooltip, squid, corpses, Wardrobe backpacks,
  goggles, offhand map, jungle rivers, and four fixes to part 3b: [step6_3c_results.md](todo/build_1_4_0/step6_3c_results.md). Creative Compat and
  Creative Delight jars must ship with the `kubejs/` of the same commit, or worlds do not load. Open for the owner: fog on distant terrain.
- 2026-12-28: step 6 part 3b built: End death keeps the inventory, guard mode for pets, waystones, vines, FTB commands and claims on Xaero's map,
  Rare Ice out (jar in `disabledmods/`), razor wire, leaf thorn and island fixes: [step6_3b_results.md](todo/build_1_4_0/step6_3b_results.md).
- 2026-12-28: renaming a stack in the grindstone looked like it doubles the stack under Pollen; checked against the Forge class, it does not.
- 2026-12-28: step 6 part 3a built: shields, echo and dragon gear, knives, grindstone repair and renaming, Bottled Air, armor bar; shield table and
  gear stats: [step6_3a_results.md](todo/build_1_4_0/step6_3a_results.md). Open for the owner: contents of the storage pot skin, dragon horse
  armor from netherite instead of diamond horse armor.
- 2026-12-28: step 6 part 2 built: Steady complete (its tests can run in step 9), coke oven sawdust, gear upgrades, leaf cross, spider paths, deep
  crops, islands, driftwood and ore pile rates with a before and after table: [step6_2_results.md](todo/build_1_4_0/step6_2_results.md).
  Creative Worldgen jar and `kubejs/data/terralith/worldgen/template_pool/underground/old_refinery.json` must ship together, or worlds do not load.
- 2026-12-28: step 6 part 1 built: kegs in days, Dragon Brew, two potions, window icon, cheeses, budding blocks, bear dust, Frostfire; the keg
  time table and defaults: [step6_1_results.md](todo/build_1_4_0/step6_1_results.md). Owner look: the pink Dragon Brew for the coaster,
  [coaster_candidate.png](renders/dragon_brew/coaster_candidate.png). `gen_can_types.py` runs again.
- 2026-12-28: steps 4d and 5 built: Vintage cheese out, Rage Aura off mango; Raspberry Pie screens:
  [step4d_results.md](todo/build_1_4_0/step4d_results.md), [step5_results.md](todo/build_1_4_0/step5_results.md). `gen_can_types.py` stops with
  "duplicate can canned_golden_melon_slice" and wants to move Canned Powdered Milk: fix before step 7.
- 2026-12-28: step 4c built: food values, golden sets, seafood effects, Hunger and Poison, comfort by form; every changed food and the order
  for step 7: [step4c_results.md](todo/build_1_4_0/step4c_results.md). Never delete `kubejs/generation_scripts/food/dish_values.csv` (base values).
- 2026-12-28: step 4b built: Hostile Delight, removed foods, cheeses, pies, oven smoking, mixed jars, cow milk, Stomping Basin, kitchen blocks
  in the modded woods, lunchbox "Next:" on servers; numbers, defaults and test lines: [step4b_results.md](todo/build_1_4_0/step4b_results.md).
- 2026-12-28: step 4a built: flavor limits, Grill any meat, mini fruits, End crops, structure farms, lunchbox order, oven names; numbers and
  test lines: [step4a_results.md](todo/build_1_4_0/step4a_results.md). Release check: Fancy Crops, the source of the owner's stem picks, has no license file.
- Step 9 note (owner, 2026-12-28): no Steady test runs before the rest of Steady is built in step 6 (`food-tuning #68`).
- Step 9 note: the before world of the wood test uses the jars in `jar_archive/pre_3c/` with the scripts of commit 0cdd02ed5; keep that
  folder until the test has passed.
- Deploy note: set `giveBooksOnFirstJoin = false` by hand in the live world's `serverconfig/solraspberrypie-server.toml`.
- Deploy note (part 3b): FTB defaults reach only new worlds. The live world and each client need the edits of
  [step6_3b_results.md](todo/build_1_4_0/step6_3b_results.md) section 4. Rare Ice leaves the server's `mods/` too, together with the new
  Creative Compat jar, which turns its blocks into ice.
- 2026-12-29: steps 9 and 10 finished. Faults fixed in the last part: diet effects shown twice beside the diet bar with Cold Sweat, no wild
  turnips on stone cliffs, the two new cans without material and diversity value. Left for the owner: the looks and nine questions in
  [user_checks.md](testing/user_checks.md), section "Client block r1228b".
- Changelog note for step 10, done: the ice cave bullet in `unreleased.md` no longer names rare ice.
