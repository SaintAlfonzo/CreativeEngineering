<!-- SPDX-License-Identifier: GPL-3.0-only -->

# Loading tips: fact check and reading list (`ui/loadingtips #3`, 2026-12-27)

**Type:** investigation report for ruling B65 of [plan_1.4.0_investigations.md](../plan_1.4.0_investigations.md): steps 3
and 4 of [plan_creative_tips.md](../old_plans_need_execute/plan_creative_tips.md). No tip file was written; the build
writes the tips you approve. Evidence for each tip (file, config key, dump): [loading_tips.csv](loading_tips.csv).

## 1. Result

| Group | Tips | True | Corrected | False | Unverified |
|---|---|---|---|---|---|
| keep | 68 | 68 | 0 | 0 | 0 |
| edit | 81 | 44 | 33 | 4 | 0 |
| drop | 50 | 26 | 2 | 1 | 21 |
| new | 70 | 67 | 0 | 0 | 3 |
| all | 269 | 205 | 35 | 5 | 24 |

- **Sections 2.1 and 2.2 are reviewed:** their current texts are in [loading_tips_review.md](loading_tips_review.md) and the CSV; the lists below show the state before the review.
- **219 tips are proposed** (68 kept, 81 edited, 70 new), on top of the 213 that ship. All 199 drafts are listed.
- The check column says whether the draft was right. An edited tip marked "true" was only reworded or merged. The new
  text of every edited tip was checked.
- Tips marked "was keep" in the CSV were proposed as keep, but the pack does something else, so they moved to edit.
- **One dropped tip was false** (CT-077 as the pack is today) and 21 were not checked, because they are
  dropped anyway. Check any you want back.
- Three new tips are unverified (CT-233, CT-261, CT-268). Leave them out unless the build confirms them.

## 2. Reading list, by jar

Each jar gets its own tip pack, so a tip disappears with its jar.

### 2.1 Creative Compat (21 kept, 16 edited, 8 new, 34 dropped)

Kept:

- `CT-052`: Fill a silt pot with rooted dirt and any plant will grow in it
- `CT-055`: Shear a vine to stop it from growing
- `CT-096`: Operators can look at barriers, structure voids and light blocks; other players see through them
- `CT-100`: Animals have no gender, so any two of the same kind can breed
- `CT-122`: Some blocks drop nothing, or something else, unless mined with Silk Touch; look at a block to check
- `CT-131`: An ME kitchen station must be linked to an ME security terminal to work
- `CT-134`: Stack up to 8 pancakes and top them with honey or chocolate
- `CT-141`: Corundum clusters bend and tint beacon beams; tinted glass dims them
- `CT-144`: Right-click a ladder with another ladder to extend it downward
- `CT-150`: Light crying obsidian for a soul fire that never goes out
- `CT-153`: Place a second framed slab or panel into the first to mix two materials in one block
- `CT-157`: A sleeping bag skips the night without moving your spawn point
- `CT-158`: A nature's compass guides you to any biome
- `CT-163`: Bind a flute to your horse and play it to call the horse to you
- `CT-179`: Steel wool scrubs rust and oxidation off metal blocks; tallow waxes them
- `CT-182`: A crate holds 640 items of any kind, whatever their stack size
- `CT-183`: Fill a feeding trough and nearby animals feed and breed on their own
- `CT-184`: Pistons can push chests and other storage blocks, and dispensers can place blocks
- `CT-192`: Wrap items in a present with a note; only the named player can open it
- `CT-194`: Rename a key to set its code, then lock safes and netherite doors with it
- `CT-204`: A trowel places a random block from your hotbar, handy for blending walls and floors

New:

- `CT-226`: When you die, your corpse keeps your items, curios and cosmetic armor; an emptied corpse disappears after 5 minutes
- `CT-227`: A village that loses 5 Iron Golems within 10 minutes summons no more for 20 minutes; golems you build don't count
- `CT-228`: Kill everything a monster box spawns and it drops a reward, then arms again after an hour; [Sneak] to break the box
- `CT-229`: Drop an item on the trash slot beside your inventory to delete it; click the slot to take the last one back
- `CT-230`: Press [Shift + T] over an item, or while looking at a mob, to show it to everyone in chat
- `CT-231`: Click your cat with an empty hand to make it sit or follow; once it has a pet bed it can also wander and guard
- `CT-232`: Lost a pet, or its bed? Place, wear or hold a wayward lantern and it finds its way back to you
- `CT-233`: Mined a vein by mistake? /undo_excavation puts it back if you still have the exact drops and XP **(unverified)**

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-053` | Planter boxes and flower boxes can hang on walls | Flower boxes can hang on walls | corrected |
| `CT-099` | Elytra glide over a tall-burning campfire for a lift; a soul campfire pulls you down | Glide over a campfire on a hay bale, coal or charcoal block for a lift; a soul campfire on one pulls you down | corrected |
| `CT-118` | Feed a baby animal a poisonous potato and it may stay small | A poisonous potato has a 1 in 10 chance to keep a baby animal small for good, and may poison it | corrected |
| `CT-120` | Shear a grass block to stop it spreading or turning to dirt; bone meal it to undo | Shear a grass block to stop it spreading or turning to dirt; bone meal undoes it, but not on lush grass or grass slabs | corrected |
| `CT-140` | A quiver holds up to 7 kinds of arrow; hold its key and scroll to choose one | A quiver holds up to 9 kinds of arrow; hold [R] and scroll to choose one | corrected |
| `CT-149` | Land on a hay bale to take less fall damage; a feather block cancels it | Land on a feather block to take no fall damage | corrected |
| `CT-151` | Put a mob head on a fence to make a skull pike that scares hostile mobs. Wither skulls are too common to scare mobs | Put a Creeper, Skeleton or Zombie head on a fence: hostile mobs keep 5 blocks away, except raiders on patrol and bosses | corrected |
| `CT-159` | Give your pet a bed: if it dies, it respawns there | Give your pet a pet bed: if it dies, it comes back there the next morning | corrected |
| `CT-167` | Book piles boost enchanting: four books, or three enchanted books, count as one bookshelf | Piles of books near an enchanting table count: four books, or three enchanted books, are worth one bookshelf | true |
| `CT-168` | An end crystal on a pedestal near an enchanting table adds 3 enchanting power | An end crystal on a pedestal where a bookshelf would stand gives an enchanting table 3 bookshelves of power | true |
| `CT-170` | Make your own music discs at the etching table from blank discs and music labels | Craft music discs at the etching table; an album cover holds nine discs, and a boombox plays one while you carry it | true |
| `CT-177` | Lay gunpowder as a fuse trail; it also makes TNT go off sooner | Lay gunpowder as a fuse trail to set off TNT from a distance | corrected |
| `CT-191` | Hold shulker shells in both hands and sneak-right-click a chest to pack it up whole | Hold shulker shells in both hands and [Sneak] right-click a chest to pack it, items and all, into a shulker box | true |
| `CT-193` | Sacks keep their contents when picked up, but carrying three or more slows you down | Sacks keep their contents when picked up, but carrying more than three filled ones slows you down | corrected |
| `CT-203` | Bombs blast without breaking blocks; blue bombs set off nearby creepers | Bombs hurt mobs but break only fragile blocks such as plants, and they set off TNT; blue bombs set off nearby Creepers | corrected |
| `CT-206` | A warpstone lets you teleport to your waystones from anywhere | A warp stone teleports you to your waystones from anywhere, once every 5 minutes | true |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-016` | The gold "Slot:" line on an item names the accessory slot it goes in | explains a UI label, no action | true |
| `CT-035` | One cookie jar can hold several kinds of treat; its tooltip counts each kind | readout of a count | unverified |
| `CT-119` | Bone meal a spore blossom to get another one | trivia | true |
| `CT-123` | Look at a beehive to see how many bees are inside and its honey level | readout | unverified |
| `CT-133` | Fantasy Furniture ovens cook like a smoker using ordinary fuel | niche, same idea as the steel oven tip | unverified |
| `CT-135` | Feed your horse a sugar cube, but keep it dry or it dissolves | niche | unverified |
| `CT-145` | Hollow logs make crawlable tunnels | trivia | unverified |
| `CT-146` | Sponges can be placed on top of water, and banners can hang under blocks and rope | two unrelated facts | unverified |
| `CT-148` | Mud brick lattices hold water without spilling it | niche | unverified |
| `CT-152` | Item frames can be dyed | trivia | unverified |
| `CT-154` | Schematics keep the block inside a copycat block, but framed blocks come out empty | niche | unverified |
| `CT-160` | A deed of ownership hands a pet over to another player | niche | unverified |
| `CT-161` | Stick a feather on a stick to a hostile mob and your cats attack it | niche | unverified |
| `CT-162` | A rotten apple turns a horse into a zombie horse; a sinister carrot makes it a skeleton horse | niche; the tooltip has the same mistake | false |
| `CT-171` | An album cover holds nine discs, and an album jukebox plays them in order | merged into CT-170 | true |
| `CT-172` | A boombox plays its disc while you carry it; hold it and people near you hear it too | merged into CT-170 | unverified |
| `CT-180` | Give two villagers a matchmaker's ring to arrange their marriage | niche | unverified |
| `CT-181` | Carry slime in a bucket: it jiggles when you stand in a slime chunk | trivia | unverified |
| `CT-185` | Obsidian pressure plates only trigger for players | niche redstone; CT-184 stays as the redstone tip | unverified |
| `CT-186` | Magnets push and pull metal blocks | niche redstone; CT-184 stays as the redstone tip | unverified |
| `CT-187` | An ender watcher gives a redstone signal when a player looks at it | niche redstone; CT-184 stays as the redstone tip | unverified |
| `CT-188` | Grates keep animals in but let items fall through | niche redstone; CT-184 stays as the redstone tip | unverified |
| `CT-189` | Cog blocks carry analog redstone signals, including straight up and down | niche redstone; CT-184 stays as the redstone tip | unverified |
| `CT-190` | A powered gold door can't be opened by hand | niche redstone; CT-184 stays as the redstone tip | unverified |
| `CT-195` | A faucet on a waterlogged block gives endless water | niche Supplementaries item | unverified |
| `CT-196` | Point bellows at a furnace to make it smelt faster | niche Supplementaries item | unverified |
| `CT-197` | Soap cleans the dye off items and blocks | niche Supplementaries item; B63, B64 change dyeing | unverified |
| `CT-198` | Tip bamboo spikes with a lingering potion to poison anything that steps on them | niche Supplementaries item | unverified |
| `CT-199` | A globe shows your coordinates, and an altimeter your height | niche Supplementaries item | unverified |
| `CT-200` | Lay fodder down and animals eat from it on their own | niche Supplementaries item | unverified |
| `CT-201` | Catch small animals in a cage to carry them around | niche Supplementaries item | unverified |
| `CT-202` | Push a flint block past an iron block to strike fire | niche Supplementaries item | unverified |
| `CT-208` | A jar holds up to 12 bottles of one fluid or potion | readout | true |
| `CT-209` | "Stopped growing" on a vine tip means it has reached full length | readout | true |

### 2.2 Creative Delight (18 kept, 16 edited, 19 new, 15 dropped)

Kept:

- `CT-020`: A "Placeable" line on a food means it can go on a block, a plate or a coaster
- `CT-022`: A can holds several servings; its tooltip shows how many are left
- `CT-029`: Hold chopsticks and eat a roll or fish dish from your off hand to make its effects last longer
- `CT-030`: Farmer villagers tend crops on rich farmland and fertile soil as well as plain farmland
- `CT-036`: Up to four mason jars of the same kind place in one block
- `CT-039`: Frogspawn can only be picked up by breaking it with shears
- `CT-050`: Refill a watering can from any water source, a well or a water cauldron
- `CT-105`: Wild sea grapes grow on the floor of warm and lukewarm oceans
- `CT-106`: Place a mushroom on rich soil and it slowly grows into a colony you can repeatedly harvest
- `CT-110`: Inky cap dishes give you a weak stomach: skip alcohol and potions until it wears off
- `CT-112`: A basket picks up items dropped in front of its opening, even on its side
- `CT-113`: Some foods taste so good that you accidentally eat the bowl. Be sure to keep extras
- `CT-114`: Mixed seeds grow into a random crop
- `CT-116`: Fermented organic mash is a stronger fertilizer, or compost
- `CT-117`: Strawberries grown above y 192 turn white
- `CT-121`: "(Harvestable)" on a crop means you can pick it before it is fully grown
- `CT-129`: Skewers on a grill need flipping and burn if left too long
- `CT-132`: A kitchen sink is an endless water source

New:

- `CT-234`: Light a campfire with a torch, or a soul campfire with a soul torch; in the End only soul campfires burn
- `CT-235`: Rest within 3 blocks of a lit campfire to get Comfort
- `CT-236`: Crops yield about a third more on rich soil farmland and two thirds more on fertile soil
- `CT-237`: A melon or pumpkin stem can carry up to four fruits, one on each side; each one takes longer than the last
- `CT-238`: Fruit trees keep growing: about once a week they add a branch, so leave them room
- `CT-239`: Fill a shipping bin with crops to sell them for emeralds; a courier or a balloon picks up each full load
- `CT-240`: Leave a rabbit trap alone for 20 minutes and it may catch a small animal; keep traps more than 8 blocks apart
- `CT-241`: The brick oven needs a fire, campfire, lava or magma block below it, and most bakes need a tray, tin or pan
- `CT-242`: A whale oil lamp burns through a full tank in 20 minutes, so refill it with a bottle of whale oil
- `CT-243`: A field sprinkler waters farmland within 7 blocks and puts out fires; next to a water source it never runs dry
- `CT-244`: A water trough speeds up baby animals when it holds water, and breeds adults when it holds food
- `CT-245`: Crows eat crops and steal shiny items; a scarecrow, carved pumpkin or jack o'lantern keeps them 6 blocks away
- `CT-246`: Put a tree tapper on a spruce, birch or dark oak log to collect sap, and boil it into syrup in a cauldron
- `CT-247`: Jump into a stomping basin to press the fruit inside; four basins in a square join into one
- `CT-248`: [Sneak] and right-click a chicken to pluck a feather, once every 30 seconds
- `CT-249`: With the Tilling enchantment, [Sneak] and use a hoe to till an area up to 5x5 at once
- `CT-250`: A wooden bucket needs only 3 planks and carries water, milk, honey and sap, but not lava
- `CT-251`: Consuming ice cream, smoothies and other cold foods less than a minute apart can give you a brain freeze
- `CT-252`: A dispenser plants the seeds of a seed pouch in a 5x5 area in front of it

'animals have no sex or gender', ct179 expand wax list, ct182 crate already disabled in pack?, ct204 say good for blending floors walls and paths, ct228 note sneak breaking, ct231 does this applies to all pets correct?, add a tip for mixing items in supps jars, add a tip for sugar cubes effect on horses and dissolving, split CT-146 into 2 tips, add CT-145, add CT-148, add CT-152 and expand it to other non-obvious dyeable blocks and also note its dyeability like leather (any color), review behavior of CT-154 and update the tooltip, remove 116 until organic mash is fully integrated,  define 110 to better explain the weak stomach effect, 129 expand to meat, 234 expand to all lighting methods including flint/steel, 121 doesn't mean what harvestable is and should be changed if that's correct, expand 237 feature to cantaloupe and update tooltip, 244 should refer to 2 different blocks and be split tooltips, 238 should update based on rate config and fall back to 'slowly' if a specific calendar rate cant be noted, add 160, 161, 162 (corrected), 171 and 172 (these aren't in 170), 180, 181 (update to include slimy stuff description when added), 185, 187, 188 (reword to 'animals wont cross gates and let items fall through'), 189, 190 (expand to trapdoor, verify behavior), 195 (expand to full faucet behavior), 196 (include soapy bubbles and other bellows behavior), 197, 198, 199, remove fodder until the layer rework is complete on it, 247 note heavy armor effect, 248 expand to all birds when added, 201(may change if mob cage integration work is done in the future, mark a pinned row for the work that points here too), 202, 023 update to match new button behavior built in 1.4.0, 208(expand to cover fluids, items, and dusts, and note capacity difference, merge with other jar content and create as few logical tips as possible to communicate all info), mark a note to run a scratch test to verify all the behavior in the accepted notes. mark a note to update 036 if the mason jar mixing is implemented. 

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-021` | Each seasoning on a dish adds something, from extra nutrition to longer effects | A food takes up to two flavors, seasonings or sauces: each adds saturation and most an effect, and some pairs add more | corrected |
| `CT-023` | Lunchboxes carry food and choose a random contents when eaten; bigger ones have more slots | A lunchbox feeds you the food inside that adds most to your diet variety; bigger ones have more slots | false |
| `CT-024` | Cooking pots, kettles and ovens keep leftover bottles and buckets; empty them or cooking pauses | Cooking pots, kettles and ovens put empty bottles and buckets in leftover slots; cooking pauses while those are full | corrected |
| `CT-025` | Punch a cooking pot or kettle with an empty hand to toggle its lid or handle instead of breaking it | [Left-click] a cooking pot or kettle with an empty hand to toggle its handle or lid instead of breaking it | true |
| `CT-026` | A broken kettle keeps the tea in its tank | Cooking pots, copper pots and kettles keep their contents when broken or picked up with [Sneak] and an empty hand | corrected |
| `CT-028` | The steel oven cooks like a furnace and a smoker, and burns any furnace fuel | The Oven of Cooking for Blockheads cooks furnace and smoker food, and burns any furnace fuel or cooking oil | corrected |
| `CT-031` | Use a fishing net on kelp or seagrass to find shrimp, coral, caviar, and rarely a heart of the sea | Use a fishing net on kelp or seagrass: shrimp outside cold oceans, coral in warm ones, caviar in rivers, rarely a heart of the sea | corrected |
| `CT-037` | Salt builds up on an evaporator one layer at a time, up to 8; each layer breaks into one salt dust | Salt grows on a salt dust block beside water, 5 times faster on an evaporator; each of its 8 layers gives one salt dust | corrected |
| `CT-040` | Ghost peppers grow only on soul soil and the richer soul soils | Ghost peppers grow only on soul soil, rich soul soil, nulch and crimson or warped nylium | corrected |
| `CT-046` | Right-click ripe crops to harvest and replant them; right-clicking with a hoe increases the harvest area | Right-click ripe crops to harvest and replant them; a better hoe harvests a wider area, shown first in its tooltip | true |
| `CT-048` | Watering cans come in six tiers, copper to dragon; higher tiers hold more and cover a wider area | Watering cans come in six tiers, copper to dragon; bigger tiers hold and cover more; cans also soak farmland and put out fires | true |
| `CT-049` | Hold fertilizer in your off hand and use a watering can to load it; the can then fertilizes a whole area | Load fertilizer from your off hand into a watering can to fertilize a whole area | true |
| `CT-075` | Campfires never burn out on their own, but rain puts out an unkindled campfire within seconds; kindle fires with haybales or other fuel blocks placed underneath | Rain puts a campfire out unless coal, charcoal, a hay bale or another fuel block is under it; that fuel also sends smoke up high | corrected |
| `CT-102` | Kill the Ender Dragon with a knife or machete for extra dragon meat and an extra tooth | Kill mobs with a knife for extra drops: Ender Dragon meat and teeth, sheep mutton racks, squid tentacles and Elder Guardian eyes | corrected |
| `CT-107` | Pigs dig in podzol, mud, rooted dirt and truffle dirt searching for truffles; truffle dirt always gives a truffle; show a truffle to a tamed wolf and it finds truffle dirt | Pigs dig truffles out of podzol, mud, rooted dirt and truffle dirt; show a truffle to a tamed wolf and it finds truffle dirt | true |
| `CT-111` | Fertile soil needs no tilling; soak it with water and plants grow even faster | Fertile soil needs no tilling and can't be trampled; soak it with a water bucket to make its crops grow faster | corrected |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-032` | Use a fishing net on kelp and seagrass in oceans that are not cold to catch shrimp | merged into CT-031 | true |
| `CT-033` | Caviar drops from salmon killed with a knife, and can be caught in rivers with a fishing net | merged into CT-031 (caviar) and CT-102 (knife); salmon drop eggs, the rivers give caviar | true |
| `CT-034` | Jam blocks stick to jello made from the same jam; jello is slippery and bouncy | trivia | unverified |
| `CT-051` | Watering cans soak farmland in their area and put out fires and campfires | merged into CT-048 | true |
| `CT-076` | Soul campfires keep burning in the rain | merged into CT-075 | true |
| `CT-077` | A campfire kindled on a haybale, coal or charcoal block is safe from rain | merged into CT-075; true with B68 | false |
| `CT-097` | A hoe's tooltip shows its harvest area; better hoes harvest a wider area at once | merged into CT-046; B67 R7 | true |
| `CT-098` | A kindled campfire sends up signal smoke and keeps burning in the rain | merged into CT-075; revive as its own tip once kindling is built (R3); covered by CT-075 | unverified |
| `CT-103` | Kill sheep with a knife for a chance at a rack of mutton | merged into CT-102 | true |
| `CT-104` | Kill Elder Guardians and squid with a knife to collect eyes and tentacles for cooking | merged into CT-102 | true |
| `CT-108` | Show a truffle to your tamed wolf and it spends two minutes sniffing out dirt with truffles | merged into CT-107 | true |
| `CT-109` | Breed pigs with truffles for a chance at extra piglets | minor; merged away to keep one fungi-pig tip | true |
| `CT-115` | Place a salt block, or a faster evaporator, next to water to grow salt | merged into CT-037 | true |
| `CT-130` | Barbecue sauce goes on skewers after they are cooked | unchecked fact, low value | unverified |
| `CT-207` | The fluix knife always has Looting I or better | minor | unverified |

### 2.3 Creative Equipment (17 kept, 3 edited, 3 new, 4 dropped)

Kept:

- `CT-001`: Full armor sets give bonuses: diamond gives Speed, gold gives Luck, netherite gives Fire Immunity
- `CT-003`: A full set of felsic armor gives longer reach, higher jumps and resistance to magic damage
- `CT-004`: Full dragon armor stacks resistances, removes fall damage and extends your reach
- `CT-005`: Dragon horse armor gives your horse Regeneration, extra health and Resistance
- `CT-006`: Felsic gear can be bound to dragon scale to upgrade it into dragon gear
- `CT-007`: Each dragon tool has its own effect: the sword drains life from kills and the axe makes targets float
- `CT-008`: A hit from a dragon shovel leaves the target disoriented and confused
- `CT-009`: Holding a dragon bow turns you invisible; its arrows slow targets and make them glow
- `CT-010`: A dragon hoe can refund the bone meal held in your off hand
- `CT-011`: A full set of echo armor gives Night Vision and keeps phantoms away
- `CT-017`: Wear a stepstool, stand still and hold [Sprint + Jump] to step up onto it
- `CT-018`: Use an air brake to slow down while gliding; go too slow and you stall
- `CT-019`: Craft an elytra with a dragon scale to get a second elytra. The Ender Dragon drops the scales
- `CT-136`: Torch arrows light dark spots from afar; rope arrows hang a climbable rope where they land
- `CT-137`: Seeker arrows home in, drill arrows break a block, and teleportation arrows take you where they land
- `CT-138`: Wandering traders sometimes sell arrows you can't craft, like ethereal and cupid arrows
- `CT-165`: Craft an elytra with dyes or a banner to style it; the wings can be split and styled one at a time

New:

- `CT-255`: Copper gear you wear or carry can poison you once it is fully oxidized; wax it with honeycomb to stop that
- `CT-256`: Use a glass bottle underwater for a breath of air
- `CT-257`: Dragon gear slowly repairs itself

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-002` | A full set of iron, copper or gold armor makes you conductive; wooden armor makes you flammable | Full iron, copper or gold armor makes shocks hurt more, and wooden armor fire; full Faraday armor blocks shocks | corrected |
| `CT-012` | Echo tools can be used for defense too: a hit gives Weakness and Darkness | Echo tools defend too: a hit gives the target Weakness II and Darkness for 5 seconds | true |
| `CT-013` | Shields come in tiers from copper to dragon; better shields block more kinds of damage | Better shields, copper to dragon, block more of each hit; echo, felsic and dragon ones also buff you; hold [Shift] for stats | corrected |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-014` | Some shields buff you, or curse your attacker, each time you block a hit | merged into CT-013; only echo, felsic and dragon have effects | corrected |
| `CT-015` | Hold [shift] over a shield to see its full stats, such as whether it blocks fire and magic | merged into CT-013 | true |
| `CT-139` | Rename a message arrow and fire it to send that text to whoever it hits | trivia | unverified |
| `CT-164` | A dragon anvil never breaks from use | niche | unverified |

### 2.4 Creative Atmosphere (2 kept, 5 edited, 15 new, 2 dropped)

Kept:

- `CT-043`: Grapes follow climate, not seasons: each variety grows best in its own kind of biome
- `CT-079`: Framed and copycat blocks walk like the block inside them

New:

- `CT-211`: Biome, season, weather, height, water and nearby heat affect your body temperature; too hot or too cold slows and then hurts you
- `CT-212`: You can't sleep while hot, burning, cold or freezing; warm up or cool down first
- `CT-213`: Sew insulation into armor at a sewing table: 2 pieces, 4 for a chestplate; put the armor back in to take it out again
- `CT-214`: A closed room keeps out weather and night chill, and a campfire or furnace heats it; leaves and gaps don't close a room, doors do
- `CT-215`: Soul fire, soul torches and soul campfires burn strangely; they cool you down in hot places and warm you in cold ones
- `CT-216`: A filled waterskin gives 4 drinks, hardens lava you use it on, and can be poured on yourself to change body temperature
- `CT-217`: Hot food warms you and cold food cools you for 3 minutes; spicy food burns you a little but shields you from fire and lava
- `CT-218`: Water and rain leave you wet, and getting wet holds on to the water's temperature; fire, magma or a dry sponge dries you at once
- `CT-219`: Right-click a wall with a thermometer to hang it; look at it to read the temperature there
- `CT-220`: A day lasts 45 minutes and a night 15; a season has three parts of 8 days each
- `CT-221`: Storms pile snow up deep; you sink in and slow down, so dig a way through with a shovel
- `CT-222`: Salt and salt melt also melt packed ice; blue ice melts only while it touches lava
- `CT-223`: The End has half gravity: you jump higher and fall damage starts at twice the height, but not while gliding
- `CT-224`: Dropped wood burns after 1 second in fire, drinks after 3 and glass after 5; enchanted items survive fire and lava
- `CT-225`: Drop a worn tool in fire to get some of its material back; diamond tools need lava, wooden ones leave ash

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-041` | A seed's tooltip names its fertile season: crops grow faster in season and slower out of it | A seed's tooltip names its fertile season; crops grow faster in season and slower out of it, and bone meal always works | true |
| `CT-042` | Glass anywhere in the 16 blocks above a crop makes a greenhouse: no offseason slowdown, but no fertile boost | Glass within 16 blocks above a crop stops its out-of-season slowdown, but also its in-season boost; cover every crop | true |
| `CT-044` | Cave crops grow best below y 0; Nether and End crops have their own rules | Cave crops grow best below y 0 and slowly above y 64; Nether and End crops grow best in their own dimension and slowly elsewhere | corrected |
| `CT-045` | Hover over a calendar to see the date, the next season and how many days until it arrives | Hover over a calendar to see the date, the next season and the days until it arrives; hold it to keep the date on screen | true |
| `CT-078` | Surfaces change how fast you walk: smooth, hard ground speeds you up; soft, dusty or sticky ground slows you down | Hard, smooth ground is faster to walk on, soft, dusty or sticky ground slower; carpet and thin snow count as the block below | true |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-080` | A sticky piston only slows you when its sticky face points up | niche detail | true |
| `CT-081` | Carpets and thin snow walk like the block beneath them | merged into CT-078 | true |

### 2.5 Creative Brewing (5 kept, 5 edited, 2 new, 7 dropped)

Kept:

- `CT-060`: Wine ages faster in dark, cold storage and slower in warm spots
- `CT-061`: Wine bottles come in three sizes, and each size fits only certain racks
- `CT-063`: Mash apples in the apple press, then add a wine bottle to make apple juice
- `CT-068`: Potions also come by the bucket, as plain, splash and lingering
- `CT-125`: Dread nog raises your Bad Omen level, so expect a bigger raid

New:

- `CT-269`: Plant hops on the side of a log or on a lattice, not on farmland; pick ripe vines with a right-click
- `CT-270`: Brew mint leaves into a mundane potion for Frost Immunity: no freezing and a body that stays warm enough

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-056` | Heating casks or ice crates within 2 blocks of a keg warm it up or cool it down | Hot or cold blocks warm or cool a keg; it ferments only at its recipe's temperature, and pipes drain it only once done | corrected |
| `CT-059` | Drinks marked Intoxicating can make you tipsy | An Intoxicating Drink makes you tipsy or nauseous, and food gives no saturation while it lasts | corrected |
| `CT-062` | Fill a grapevine pot with one kind of grape and jump on it to press the juice; heavy armor stomps harder | Fill a grapevine pot with one kind of grape and jump on it to press juice; four good stomps do it | corrected |
| `CT-064` | A fermentation barrel takes one kind of juice at a time; sneak-click empty-handed to pour it out | A cask takes one kind of juice at a time; [Sneak] and right-click it empty-handed to pour the juice out | corrected |
| `CT-065` | Plant grapes on a two-high grapevine stem; jungle grapes need a lattice. Shears give the seed back | Plant grape seeds on a grapevine stem and jungle grape seeds on a lattice; shears give the seed back, breaking the plant loses it | corrected |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-128` | Stand near a Vinery banner to keep getting its effect | dropped by the owner, 2026-12-29 | true |
| `CT-057` | Hot and cold blocks change both a keg's temperature and how fast wine ages | merged into CT-056 | true |
| `CT-058` | Pipes can't drain a keg while it ferments | merged into CT-056 | true |
| `CT-124` | Kegs only ferment at the right temperature; look at a keg to see what the brew needs | merged into CT-056 | true |
| `CT-126` | A coaster holds up to four drinks | readout | unverified |
| `CT-127` | Chorus wine makes you wake up somewhere unexpected | flavor | true |
| `CT-210` | Look at a grapevine stem or lattice to see which grape grows there and when it is ripe | readout | unverified |

### 2.6 Creative Engineering (2 kept, 2 edited, 4 new, 5 dropped)

Kept:

- `CT-083`: Program a precision sawblade in an engineer's workbench with a blueprint to cut a specific shape in the sawmill
- `CT-086`: Mechanical crafters need gold, not brass

New:

- `CT-258`: Caught by a live wire? Jump or crouch to break free at low and medium voltage; Faraday boots and leggings prevent it
- `CT-259`: A copper coating spray waxes copper and an oxidizer spray ages it; hold one in your off hand to treat blocks as you place them
- `CT-260`: Weathered and oxidized copper cauldrons leak water and hold less; wax one to stop it
- `CT-261`: Tracks, stations and moving trains show on the world map; a button on the map switches them off **(unverified)**

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-084` | Sawdust in a coke oven soaks up creosote oil | Soak sawdust in creosote oil with a spout or bottling machine, then craft it with plain sawdust into wood pellets | false |
| `CT-085` | Create's filters, sails, pulleys and nozzles can be crafted with tough fabric | Tough fabric works in place of wool in Create's filters and nozzle, in sleeping bags and in many cushions and curtains | corrected |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-093` | Netherite shards can't be crafted by hand | states a limit with no route; add the route if checked; shards do craft into an ingot | true |
| `CT-147` | In contraptions, chain ends stick to blocks without glue, but chain sides ignore slime blocks | niche | unverified |
| `CT-155` | Speakers can post chat announcements, put a message on screen or read text aloud | niche | unverified |
| `CT-156` | Cinder flour reacts with potions in a basin | niche | unverified |
| `CT-178` | Copper or lead wire works as solder in the engineer's circuit table | unchecked origin, niche | true |

### 2.7 Creative Worldgen (1 kept, 1 edited, 1 new, 3 dropped)

Kept:

- `CT-069`: Wrappist geodes grow in the outer End; the shard brews into a potion of Long Reach

New:

- `CT-263`: Fall into the void and you drop back out of the sky; try to land in water, because the ground takes 15 hearts

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-070` | Feed a cow the right flower and it may turn into a moobloom | Feed a cow the right flower for a small chance of a moobloom; shear it for flowers, or bare to get the cow back | corrected |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-071` | Shear a moobloom for its flowers; it grows them back by eating grass | merged into CT-070 | true |
| `CT-072` | Shear a bare moobloom again to turn it back into a cow, with a few more flowers | merged into CT-070 | true |
| `CT-073` | Mooblooms breed on their own flowers, not wheat | merged into CT-070 | true |

### 2.8 Creative Labels (0 kept, 2 edited, 1 new, 3 dropped)

New:

- `CT-262`: Sticky notes keep their text when you pick them up, and a placed one remembers who put it up and when

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-087` | Labels don't block the surface they are placed on from being interacted with; use them on chests with ease | Labels don't block the container they sit on; right-click an item with a written sticky note to label it, an eraser removes it | true |
| `CT-090` | Sneak right-click a placed label with an item to show it; glow ink makes the label glow | [Sneak] and right-click a placed label with an item to show it; glow ink makes the label glow | true |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-088` | Sticky notes remember who placed them and on what day | trivia; revisit with sticky note data ruling R5; now part of CT-262 | true |
| `CT-089` | Write on a sticky note, then right-click an item in your inventory to stick the note on it | merged into CT-087 | true |
| `CT-091` | An eraser takes the last label off an item or wipes a sticky note clean | merged into CT-087 | true |

### 2.9 Creative Magic (1 kept, 0 edited, 1 new, 3 dropped)

Kept:

- `CT-142`: A trinket case holds any item, but only trinkets inside it are worn

New:

- `CT-265`: Only Dark Fire lights a Nether portal: make a flint and terrasteel; any other fire ruins the obsidian frame

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-143` | Throw a vine ball at a wall to cover it in climbable vines | niche | unverified |
| `CT-169` | Craft enchanted gear with a rune to change the color of its glint | niche | unverified |
| `CT-205` | Ghost rails send minecarts through solid blocks until they reach dreamwood | niche | unverified |

### 2.10 Exposure backport (0 kept, 1 edited, 0 new, 3 dropped)

Edited:

| Id | Draft | New text | Draft was |
|---|---|---|---|
| `CT-174` | Print red, green and blue layers on a chromatic sheet for a full-color photo | Print red, green and blue layers on a chromatic sheet for a full-color photo; retro films and filters give Game Boy or NES looks | true |

Dropped:

| Id | Draft | Reason | Draft was |
|---|---|---|---|
| `CT-173` | Right-click a camera with a lens, film or filter to swap it in | readout of controls | unverified |
| `CT-175` | Retro films and camera filters give Game Boy, NES or pencil-sketch photos | merged into CT-174 | true |
| `CT-176` | Photograph frames come in three sizes, go on floors and ceilings, and glow with a glow ink sac | readout | unverified |

### 2.11 Creative Common (2 kept, 0 edited, 0 new, 0 dropped)

Kept:

- `CT-047`: A green line under an item's name means it can be planted, and says what kind of plant it is
- `CT-095`: An item marked REMOVED ITEM in red is left over from an old version; don't use it!

### 2.12 Spice of Life: Raspberry Pie (0 kept, 0 edited, 2 new, 0 dropped)

New:

- `CT-253`: Eat many different foods to gain hearts, bonuses and effects you choose in the Diet Log
- `CT-254`: The Food Dictionary lists the foods you haven't tried yet; craft it from a book and a carrot

### 2.13 Creative Flesh (0 kept, 0 edited, 2 new, 0 dropped)

New:

- `CT-266`: Don't let villagers stand on flesh in the Visceral Heap: after 10 seconds they turn into flesh mobs
- `CT-267`: Flesh mobs take triple damage from fire, and Smite works on them

### 2.14 Creative Loot (0 kept, 0 edited, 1 new, 0 dropped)

New:

- `CT-264`: Look for old skeletons on cave floors and the sea bed: they may hold armor, tools and other loot

### 2.15 Creative Paths (0 kept, 0 edited, 1 new, 0 dropped)

New:

- `CT-268`: Walk a path with a charting map to link its signs, then left-click a sign to travel to another one on the path **(unverified)**

### 2.16 Already shipped, never reviewed (217)

These are in the game now and were not part of the section 2 review: the Creative Tips pack, then the three original
Loading Tips tips that are still unchanged. Edit a line in place or note the number; ids are in
[loading_tips_shipped.csv](loading_tips_shipped.csv).

- `OT-001`: Copper turns green over time; honeycomb wax stops it, and an axe scrapes off the wax or one stage of rust
- `OT-002`: Crouch to avoid falling off ledges
- `OT-003`: Gold tools mine faster than diamond, enchant well and carry Fortune II or Looting II, but wear fast and mine only what iron can
- `OT-004`: Beds set your spawn in the Overworld and explode in any other dimension
- `OT-005`: Endermen are hurt by water, anger when looked at, ignore you behind a carved pumpkin and never pick up blocks
- `OT-006`: Smelt sand into glass; glass breaks into shards unless mined with Silk Touch, and shards craft back into glass
- `OT-007`: Shields cut damage from the front, Creeper blasts included, and better shields cut more; an axe hit disables one for 5 seconds
- `OT-008`: Fortune boosts ore drops, modded ores like zinc and aluminum included, and ancient debris
- `OT-009`: Monsters cannot spawn on lit blocks, or on bottom slabs, glass, carpet or leaves
- `OT-010`: Sprinting makes you hungrier
- `OT-011`: Villagers trade for emeralds, and every trade gives them experience toward better trades
- `OT-012`: Zombies, Skeletons and Phantoms burn in sunlight; a helmet, water or shade saves them, and Husks never burn
- `OT-013`: Creepers run from cats and Ocelots, and Phantoms keep away from cats
- `OT-014`: Land in water, powder snow, cobwebs or on a slime block to take no fall damage; hay bales and honey blocks cut it by 80%
- `OT-015`: Pigs breed with carrots, potatoes, beetroot or golden carrots, and have litters of 1 to 3 piglets
- `OT-016`: Tame wolves with bones and heal them with any meat, rotten flesh included
- `OT-017`: Shear sheep for wool: a killed sheep drops none
- `OT-018`: Milk removes all potion effects
- `OT-019`: Looting increases mob drops
- `OT-020`: Animals that die on fire drop cooked meat, whether from Fire Aspect, Flame or lava
- `OT-021`: Blazes are hurt by water, snowballs, powder snow and freezing cold; cold air also slows them
- `OT-022`: Soul sand slows you down unless your boots have Soul Speed, which makes you faster on soul sand and soul soil
- `OT-023`: Scaffolding can be climbed, reaches 6 blocks out from a support, and breaks all at once from the bottom
- `OT-024`: Composters turn plants, food, straw, bark, sawdust and others into bone meal
- `OT-025`: Barrels cost less than chests and open with a block on top, but cannot join into a double chest
- `OT-026`: Smokers cook food and blast furnaces smelt ores and raw metal twice as fast as a furnace, but take only their own kind
- `OT-027`: Anvils rename items cheaply and repair or combine them; costs rise with each use but never become 'Too Expensive'
- `OT-028`: Grindstones remove enchantments and rune colors for some XP, keep curses and names, and can rename any item for free
- `OT-029`: A lectern holds a book anyone can read and sends a redstone pulse on each page turn
- `OT-030`: A stonecutter turns one block into stairs, walls or two slabs with no waste
- `OT-031`: Hoppers pull items from above, push into the container they face and stop while powered
- `OT-032`: Comparators detect container fullness, compare, and subtract redstone signals!
- `OT-033`: Axolotls play dead to heal, and killing a mob one is fighting gives you Regeneration
- `OT-034`: Bees fill hives with honey; take it with a bottle, or honeycomb with shears, and keep a campfire below to calm them
- `OT-035`: Spyglasses, made from amethyst and copper, can be used to zoom in on distant things
- `OT-036`: Goats can ram you off cliffs, and a Goat that rams a hard block drops a goat horn
- `OT-037`: Frogs eat small Slimes for slimeballs and small Magma Cubes for froglight in the Frog's color, set by its biome
- `OT-038`: Use a water bottle on dirt to make mud; mud above pointed dripstone dries into clay
- `OT-039`: Mangrove trees grow in water
- `OT-040`: Sugar cane grows on sand or dirt
- `OT-041`: Pumpkins and melons need a free dirt, grass or farmland block beside the stem to grow
- `OT-042`: Campfires place unlit and cook four items
- `OT-043`: Ring a bell, by hand or with a projectile, to send villagers indoors and make nearby raiders glow
- `OT-044`: Mending repairs held and worn gear with the XP orbs you collect, before the XP reaches your level
- `OT-045`: Unbreaking III makes gear last longer
- `OT-046`: Silk Touch collects beehives with bees inside
- `OT-047`: Feather Falling cuts fall damage and stops you trampling farmland
- `OT-048`: Protection, Fire, Blast and Projectile Protection exclude each other; each specific one guards best against its own damage
- `OT-049`: Thorns damage enemies who hit you
- `OT-050`: Underwater, Respiration and turtle shells add breath, Aqua Affinity restores mining speed and Depth Strider speeds you up
- `OT-051`: A thrown ender pearl teleports you where it lands, costs a little health and sometimes spawns an Endermite
- `OT-052`: Chorus fruit teleports you randomly
- `OT-053`: Golden foods give Regeneration and Absorption; gilded foods give more of both plus Resistance and Fire Immunity
- `OT-054`: Potions of Speed make you run faster
- `OT-055`: Potions of Strength increase melee damage
- `OT-056`: Potions of Haste speed up mining
- `OT-057`: Potions of Night Vision let you see in the dark
- `OT-058`: Potions of Fire Immunity stop fire and lava damage
- `OT-059`: Potions of Water Breathing let you breathe underwater
- `OT-060`: Lingering potions create effect clouds
- `OT-061`: Splash potions affect multiple entities
- `OT-062`: Spectral arrows highlight enemies
- `OT-063`: Cure a Zombie Villager with a splash Potion of Weakness, then a golden apple
- `OT-064`: Cartography tables zoom out, copy and lock maps; a cauldron of water wipes one clean
- `OT-065`: Looms put patterns on banners; banner pattern items unlock the rare ones
- `OT-066`: Fireballs can be hit back at Ghasts
- `OT-067`: Magma blocks burn anything on them unless it crouches or wears Frost Walker boots; they also heat the air nearby and melt snow
- `OT-068`: Ice melts near fire, torches, lava or salt and in hot biomes; packed ice needs lava or magma close by, blue ice only touching lava
- `OT-069`: Blue ice is the slipperiest to walk on; boats are slower on ice than in vanilla, fastest on blue ice, then packed, then plain
- `OT-070`: Lava flows further in the Nether
- `OT-071`: Water cannot be placed in the Nether, except in a cauldron
- `OT-072`: A sponge soaks up to 256 water blocks; dry a wet one in a furnace or by placing it in the Nether
- `OT-073`: A conduit in a prismarine frame gives Conduit Power underwater, and a full frame makes it attack hostile mobs
- `OT-074`: A bigger beacon pyramid unlocks effects, a richer base strengthens them, payment sets the range, and glass or corundum colors the beam
- `OT-075`: Elytra let you glide from a height; repair them with phantom membrane
- `OT-076`: Fireworks boost elytra flight
- `OT-077`: Shulker boxes keep their items when broken; craft them from shulker shells, dropped by Shulkers in End Cities
- `OT-078`: End crystals respawn the Ender Dragon
- `OT-079`: Silverfish come from spawners and from infested blocks, which look like stone but break fast
- `OT-080`: Wandering Traders offer exotic items
- `OT-081`: Leads let you walk animals and tie them to fences
- `OT-082`: Name tags prevent mobs from despawning
- `OT-083`: Saddle a horse, pig or lava-walking Strider to ride it; steer pigs with a carrot on a stick, Striders with a warped fungus on one
- `OT-084`: Horse armor protects your mount
- `OT-085`: Llamas can carry chests for storage
- `OT-086`: Mules are a cross between horses and donkeys
- `OT-087`: Blocking a Ravager's bite with a shield stuns it, and it roars to knock you back when it recovers
- `OT-088`: Vindicators are fast and dangerous
- `OT-089`: Some Pillager outposts hold caged Allays
- `OT-090`: Villagers claim a free workstation, keep the job once you trade, and restock there up to twice a day
- `OT-091`: Snow Golems leave snow trails and throw snowballs; shear off the pumpkin to see their face
- `OT-092`: Suspicious stew gives one effect, set by the flower it was made with
- `OT-093`: Lava buckets are a great furnace fuel
- `OT-094`: Wooden buttons and pressure plates react to arrows and items, stone ones only to players and mobs
- `OT-095`: Iron doors and iron trapdoors open only with redstone
- `OT-096`: An open trapdoor above a ladder can be climbed like one
- `OT-097`: Stairs, slabs, fences, walls, panes and many other partial blocks can hold water
- `OT-098`: Fences connect to solid blocks and are too high to jump, and fence gates in them open either way
- `OT-099`: Water or lava above pointed dripstone slowly fills a cauldron below; water also grows it, and falling on a stalagmite hurts more
- `OT-100`: Powder snow freezes anyone who sinks into it; leather boots let you walk on top
- `OT-101`: Magma cubes are immune to fire
- `OT-102`: Piglin Brutes never barter
- `OT-103`: Hoglins breed with crimson fungus and flee warped fungus, portals and respawn anchors; out of the Nether they become Zoglins
- `OT-104`: Bastions hold gold blocks and rich loot, Pigstep disc included
- `OT-105`: The magical pull of the Overworld points compasses to the portal home in other dimensions; at home they point to spawn
- `OT-106`: Daylight detectors give a signal in sunlight, or at night once clicked to invert them
- `OT-107`: Sand, gravel and concrete powder fall with nothing below; a falling anvil or pointed dripstone hurts what it hits
- `OT-108`: Concrete powder hardens into concrete when it touches water
- `OT-109`: Item frames go on any face, floors and ceilings included; a glass item frame hides its frame
- `OT-110`: Honey bottles cure Poison, milk also clears Wither, and an Antidote cures Toxin
- `OT-111`: Feed baby horses sugar, wheat, apples or hay to make them grow faster
- `OT-112`: Raw fish heals injured cats
- `OT-113`: Zombies break wooden doors on Hard difficulty
- `OT-114`: Skeleton horses spawn during storms
- `OT-115`: Slimes spawn in swamps at night and in certain chunks below y 40
- `OT-116`: Witches use potions to heal
- `OT-117`: Big dripleaves collapse under weight
- `OT-118`: Glow berries provide light and food
- `OT-119`: Sculk catalysts spread sculk where mobs die nearby
- `OT-120`: Soul torches give less light than torches but do not melt snow or ice
- `OT-121`: Nether gold ore and gilded blackstone drop gold nuggets
- `OT-122`: Twisting vines grow up and weeping vines grow down; both can be climbed
- `OT-123`: Lava flowing over soul soil next to blue ice turns into basalt
- `OT-124`: Water and lava make cobblestone, or other stones when the lava touches certain blocks
- `OT-125`: Obsidian forms when water hits source lava
- `OT-126`: Obsidian and crying obsidian cannot be pushed by pistons
- `OT-129`: Shulkers fire levitation bullets
- `OT-130`: Every player can take an elytra from each End ship
- `OT-131`: Armor stands have arms and can hold an item in each hand
- `OT-132`: Pistons push up to 12 blocks; sticky pistons also pull one back, even another piston
- `OT-134`: TNT is lit by flint and steel, fire charges, fire, redstone or Flame arrows
- `OT-135`: The recovery compass, crafted with echo shards, points to where you last died
- `OT-136`: Swift Sneak, found only in Ancient City chests, lets you walk faster while crouching
- `OT-137`: The blind Warden, summoned by sculk shriekers, hunts by sound; sneak to stay quiet and throw items to lure it away
- `OT-138`: Wool and carpet hide vibrations from sculk, steps on them included, and a minecart over wool runs silently
- `OT-139`: Allays fetch items matching the one you give them, and one dancing to a jukebox duplicates when given an amethyst shard
- `OT-140`: Glow ink sacs from Glow Squids make sign text glow and craft glowing wool and carpet; an ink sac clears sign glow
- `OT-141`: Firework rockets with stars deal blast damage when fired from crossbows
- `OT-142`: Multishot fires three arrows and Piercing goes through mobs, but not both; Quick Charge reloads faster
- `OT-143`: Sweeping Edge increases the damage of your sword's sweep attack
- `OT-145`: Smite hits undead harder, Bane of Arthropods hits spiders harder and cuts cobwebs fast; neither combines with Sharpness
- `OT-146`: Impaling tridents deal extra damage to all aquatic mobs
- `OT-147`: Tridents: Loyalty returns them, Channeling calls lightning, Riptide launches you in rain, water or a cauldron but excludes both
- `OT-148`: On bows, Power adds damage, Punch knockback, Flame fire, and Infinity spares arrows; Infinity and Mending exclude each other
- `OT-149`: Tipped arrows can apply potion effects from a distance
- `OT-150`: Observers detect block updates in front of them
- `OT-151`: Target blocks give a stronger redstone signal if hit in the center
- `OT-152`: Note blocks take their sound from the block below: stone drum, sand snare, glass click, wood bass, wool guitar, clay flute, gold bell
- `OT-153`: Trapped chests give off a redstone signal when opened
- `OT-154`: Right-click a repeater to set its delay from 1 to 4 redstone ticks: 0.1, 0.2, 0.3 or 0.4 seconds
- `OT-155`: Droppers move items, while dispensers use them
- `OT-156`: Dispensers can equip armor onto players and armor stands
- `OT-157`: Powered rails speed carts up slopes, detector rails signal when a cart passes and activator rails eject riders
- `OT-159`: Slime blocks bounce you, honey blocks stop jumps and let you slide down walls, and the two never stick together
- `OT-160`: Sweet berry bushes slow and hurt you unless you wear leggings; raspberry bushes only slow you
- `OT-161`: Foxes pick up and use dropped items, so a Fox holding a Fire Aspect sword can set you alight
- `OT-162`: Polar Bears are peaceful unless you get near their cubs
- `OT-163`: Pandas have personalities set by their genes, and a sneezing baby Panda can drop slimeballs
- `OT-164`: Parrots imitate nearby hostile mobs, and cookies poison them
- `OT-165`: Hero of the Village, good gossip and curing a Zombie Villager lower prices; a cure's discount is lost if it turns again
- `OT-166`: Iron Golems guard villages; heal one with iron ingots, and armorers and smiths patch them up by day
- `OT-167`: Vindicators named 'Johnny' will attack every nearby mob
- `OT-168`: A totem of undying saves you in your hand or your charm slot
- `OT-169`: Vexes are summoned by Evokers and can fly through walls
- `OT-170`: Phantoms come after {nights} nights in a row without sleep; wind chimes keep them away
- `OT-171`: Slow Falling potions are made using phantom membranes
- `OT-172`: Drowned mobs can spawn with tridents and nautilus shells
- `OT-173`: Scutes are dropped when baby Turtles grow into adults
- `OT-174`: Dolphins will lead you to shipwrecks if you feed them fish
- `OT-175`: Underwater, soul sand makes bubble columns that push up and magma blocks make ones that pull down
- `OT-176`: Kelp can be smelted into dried kelp for a quick snack
- `OT-177`: Sea pickles provide light when placed underwater
- `OT-178`: Coral fans must stay in water or they will turn gray
- `OT-179`: Fish, axolotls and tadpoles can be carried in water buckets
- `OT-180`: Pufferfish deal poison damage if you touch them
- `OT-181`: Lush Caves are filled with moss, glow berries, and spore blossoms
- `OT-182`: Pointed dripstone over a cauldron can be used to create infinite lava or water
- `OT-183`: Azalea trees mark the location of a Lush Cave below
- `OT-184`: Lightning rods protect your wooden structures from fire
- `OT-185`: Tinted glass blocks light but still counts as transparent
- `OT-186`: Budding amethyst in underground geodes grows clusters that drop four shards; it cannot be moved, even with Silk Touch
- `OT-187`: Deepslate is tougher than stone and takes longer to mine
- `OT-188`: End crystal beams can be blocked with blocks to stop the Dragon's heal
- `OT-189`: Dragon breath can be collected in glass bottles
- `OT-190`: Lingering potions are made using dragon breath
- `OT-191`: Wither Skeletons spawn only in Nether Fortresses and sometimes drop their skull
- `OT-192`: Three Wither Skeleton skulls on a T of soul sand or soul soil summon the Wither, which drops a Nether star
- `OT-193`: Netherite equipment is fireproof and won't burn in lava
- `OT-194`: Ancient debris is most common around y 15 in the Nether and smelts into netherite scrap
- `OT-195`: Lodestones allow compasses to point to a specific block
- `OT-196`: Piglins love gold and will barter with you for it
- `OT-197`: Wear gold armor to stop Piglins from attacking you
- `OT-198`: Piglin Brutes protect Bastions and cannot be distracted by gold
- `OT-199`: Zombified Piglins are neutral until you attack them
- `OT-200`: Ghast tears are used to brew Regeneration potions
- `OT-201`: Magma cream is used for Potions of Fire Immunity
- `OT-203`: Respawn anchors, made from crying obsidian and charged with glowstone, set your spawn in the Nether and explode elsewhere
- `OT-204`: Blackstone can be used as a substitute for cobblestone in many crafts
- `OT-205`: Basalt Deltas are home to Magma Cubes and ash rain
- `OT-206`: A coal block smelts 80 items, 8 more than its nine coal; a dried kelp block smelts 20 and bamboo only 0.25
- `OT-207`: Frost Walker boots freeze the water under you so you can walk on it
- `OT-209`: Baby mobs have their own models instead of being shrunken adults
- `OT-210`: In the JEI search, @ finds a mod, # tooltip text, $ a tag and ^ a color, as in @create, $armor or ^red
- `OT-211`: Search words in JEI add up: @create ^red shows red Create items, and a minus leaves items out, as in ^red -@create
- `OT-212`: Sneak and right-click a grindstone with a worn metal sword or axe to repair it for free, up to a third
- `OT-213`: With its ingot in the other hand, a grindstone repairs a metal sword or axe up to two thirds; grind enchantments off first
- `OT-214`: A deployer using a worn metal sword or axe on a grindstone repairs it for free, up to a third
- `OT-215`: Potions of Invisibility greatly reduce mob detection range, but remove armor for full effect
- `OT-216`: Clocks show the time of day, but don't work in the Nether or End
- `OT-217`: Spiders climb walls by treating block sides as ladders
- `OT-218`: Under a note block, packed ice chimes, bone plays xylophone, soul sand a cowbell, pumpkin a didgeridoo and hay a banjo
- `OT-219`: A dispenser can put armor or a carved pumpkin on you, and with Curse of Binding it stays on until you die or it breaks

### 2.17 Added or reworded after you read section 2 (16)

- `OT-218`: Framed blocks: the Create wrench turns them, the Engineer's Hammer empties them, the Engineer's Screwdriver turns the texture
- `OT-219`: Right-click your pet with an empty hand to make it stay or follow; once it has slept in a pet bed it can also wander and guard
- `CT-273`: Banners can hang under blocks and from rope
- `CT-274`: Right-click blocks like a belt, sail, seat, toolbox, fridge, kitchen counter or smokestack with a dye to color it in place
- `CT-275`: A faucet on a water source or a waterlogged block never runs dry
- `CT-276`: Blow air through a wet sponge next to soap with a bellows or fan to wash dye off items and blocks
- `CT-277`: Mix treats of one family in a jar, such as cookies, candies or berries; the top one comes out first
- `CT-280`: Feed a horse sugar cubes for 30 seconds of extra speed; a block of sugar cubes dissolves in water
- `OT-226`: A food holds one flavor (a seasoning, a sauce or salt) and grilled food three; each adds saturation, and most an effect
- `OT-227`: Up to four mason jars place in one block, of the same or different kinds
- `OT-228`: Cook skewers or any raw meat or fish on a grill; flip them halfway and take them off before they burn
- `CT-271`: Kill salmon with a knife for a chance at caviar; cut cod and salmon into slices on a cutting board
- `CT-272`: Kill an Elder Guardian with a knife to get a slab of its meat and its eye
- `CT-278`: Soul torches light only soul campfires, and in the End no other campfire burns
- `CT-279`: Put food in a water trough instead of water and it breeds nearby adult animals
- `CT-281`: Brass hands take gold plates, not brass: make one with andesite alloy at the engineer's workbench

## 3. Which containers keep their contents (B67 R2)

Read from block entity code and loot tables (dump of 2026-12-27).

| Container | When broken | Where |
|---|---|---|
| Cooking pot, copper pot, kettle | Keep ingredients, meal and tea (the kettle also its water). Items in the leftover slots drop | [CookwareContents.java](../../development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/cooking/CookwareContents.java), [CookwareHandling.java](../../development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/cooking/CookwareHandling.java) |
| Skillet | Keeps its own item data | loot function copy_skillet |
| Keg | Keeps the drink; ingredients drop | loot function copy_drink, KegBlock.onRemove |
| Supplementaries jar, safe, sack | Keep contents | JarBlock.getDrops, loot tables |
| Whale oil lamp | Keeps its oil | loot table |
| Fluid Jug | Keeps its fluid (changelog only) | not read in code |
| Cask, apple press | Items drop; juice in a cask is lost | block entity drop code |
| Pickling jar | Items drop | FermentingJarBlock.onRemove |
| Grapevine pot | Grapes drop only if pressing has not started; juice is lost | GrapevinePotBlock.java:194-199 |
| Goblet | Contents are lost | block code |
| Mason jars | Drop as jars, one per jar placed | loot table |
| Fridge, oven, counter and cabinet of Cooking for Blockheads; Farmer's Delight and Hearth and Harvest cabinets; crates | Items drop | block entity drop code |

The three cookware pieces keep their contents only when a player in survival breaks them, or picks them up with
[Sneak] and an empty hand. Explosions, Create drills and breaking in creative drop the contents. This is already built, so
**Tip CT-026 names exactly these three** and nothing needs building for it.

## 4. Tips that read a config (B67 R4)

Every switch below is on as shipped, so every tip is true today. A tip needs a gate only for servers or players who change
the config.

| Config file | Key | Tips |
|---|---|---|
| creativeequipment-common | `[bonemeal_charm] enabled` | CT-010 |
| | `[shields] enabled` | CT-013 |
| | `[stepstool] enabled` | CT-017 |
| | `[air_brake] enabled` | CT-018 |
| | `[copper_poisoning] enabled` | CT-255 |
| | `[bottled_air] enabled` | CT-256 |
| | `[dragon_gear.autorepair] enabled` | CT-257 |
| creativedelight-common | `[qol] placeableTooltips` | CT-020 |
| | `[qol] cookwareKeepContents`, `cookwarePickup` | CT-026 |
| | `[canning] enabled` | CT-022 |
| | `[cooking] stallWhenFull` | CT-024 |
| | `[compartments] cookingforblockheads` | CT-028 |
| | `[campfire] rainDouses`, `torchLights`, `comfort` | CT-075, CT-234, CT-235 |
| | `[crop_growth] showHarvestable` | CT-121 |
| | `[stem_fruit] enabled` | CT-237 |
| hearthandharvest-common | `chickenPlucking`, `eatCrops` | CT-248, CT-245 |
| vinery-common | `[banner] giveEffect` | CT-128 |
| Creative Atmosphere: seasons and time | `[crop_seasons] enabled`, `greenhouse` | CT-041, CT-042, CT-043, CT-044 |
| | `[time] enabled` | CT-220 |
| Creative Atmosphere: surface, temperature, items | `[surface.camouflage] copyCamo` | CT-079 |
| | `[temperature] enabled`, its `effects`, `sources`, `wetness` and rooms switches | CT-211 to CT-218 |
| | `[item_physics] timedBurn`, `toolSalvage` | CT-224, CT-225 |
| | `[melting] enabled`, `[snow] ownSnowfall`, `[gravity] end` below 1 | CT-222, CT-221, CT-223 |
| creativecompat-common | `[vine_shearing] enabled`, `[wthit] silkTouch` | CT-055, CT-122 |
| | `[corpses] enabled`, `[golems] enabled`, `[monster_box] vaultMode` | CT-226, CT-227, CT-228 |
| creativecommon-common | `[brain_freeze] enabled` | CT-251 |
| creativemagic-common | `trinketCaseAnyItem` | CT-142 |
| creativeflesh-common | `[conversion] standingConversion` | CT-266 |
| creativeoxidation-common | `enabled` | CT-259, CT-260 |

- **Numbers go stale too.** These tips quote a config number, and a gate does not help if someone changes it: CT-042,
  CT-128, CT-206, CT-216, CT-220, CT-223, CT-224, CT-227, CT-228, CT-235, CT-237, CT-240, CT-243, CT-245, CT-248, CT-263.
- Creative Atmosphere's own config file does not exist in `config/` yet. The values come from the two older files it
  takes over (creativecalendar-common, creativeelements-common); End gravity is the code default, half.

## 5. Key placeholder, gates, admin flag (B66, B67 R4 and R6)

- **No key placeholder.** Loading Tips is the pack's own code inside Creative Common
  ([LoadingTips.java](../../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/loadingtips/LoadingTips.java)).
  It shows each tip as plain text or as a language key without arguments. The separate `loadingscreentips-1.1.0.jar` in
  `mods/` is a Fabric jar and does nothing here.
- It also has **no config gate, no admin flag and no weight per tip**.
- A pack per jar works today: it reads `assets/<namespace>/loading_tips/*.json` from every jar.
- Tips with a key in the text: CT-013, CT-017, CT-025, CT-026, CT-064, CT-090, CT-140, CT-191, CT-228, CT-230, CT-248, CT-249.

## 6. Tips the 1.4.0 build must recheck

| Ruling | Tips | Why |
|---|---|---|
| B2 | CT-012 | the hit gets Blindness and Slowness too |
| B3 | CT-005, CT-009 | dragon horse armor, dragon bow |
| B4 | CT-007, CT-008 | dragon tool effects |
| B16 | CT-023 | lunchbox order and the new button |
| B38 | CT-056, CT-060, CT-061 | kegs and wine |
| B50, B51 | CT-021 | flavors |
| B52 | CT-236, CT-237 | soils and stem fruit |
| B59 | CT-078 | run speed |
| B60 | CT-031 | fishing net loot |
| B66 | the tips with a key in section 5 | placeholder |
| B67 | CT-046, CT-079, CT-096, CT-262 | area line first in the hoe tooltip, gate, admin flag, sticky note tooltip line |
| B68 | CT-075, CT-099 | the hay bale half is **false until B68 is built** |
| B70, B71 | CT-102 | knife drops |
| B74 | CT-013 | shield values |

Sticky notes already keep their text when picked up
([FaceContent.java](../../development/creativeLabels/src/main/java/com/SaintAlfonzo/creativelabels/block/FaceContent.java) line 141),
so R5 only needs the tooltip line and the tip. The day and the placer's name do not travel with the item.

## 7. Wrong texts found on the way

Tips that ship today ([loading_tips_list.md](../loading_tips_list.md)):

| Shipped tip | Pack | Fix |
|---|---|---|
| Pigs "have litters of 2 to 3 piglets" | 1 to 3 | Pigs breed with carrots, potatoes, beetroot or golden carrots, and have litters of 1 to 3 piglets |
| "Cactus blocks destroy items" | Cactus does not harm dropped items | remove |
| "Ice melts near bright light, but packed and blue ice never do" | Packed ice melts near lava and magma and by salt; blue ice when lava touches it | Ice melts near bright light, packed ice near lava or magma, and blue ice only where lava touches it |
| Campfire tip: only coal and charcoal blocks keep it lit in rain | More fuels with B68 | CT-075 replaces the rain half |
| "a campfire below lifts you" (elytra) | Needs a fuel block under the campfire | CT-099 replaces that half |

CT-149 (feather block) can also be folded into the shipped fall damage tip, which already lists water, slime and hay.

Tooltips and names in the pack:

| Text | Pack |
|---|---|
| Quiver: 7 arrow kinds | 9 |
| Sack: slows you at "3+" filled | more than 3 |
| Heating cask and ice crate: "within 2 blocks" | up to 5 with temperature on |
| Bombs: "doesn't damage blocks" | break fragile blocks |
| Rich farmland: grows mushroom colonies | only rich soil does |
| Rope pulley and sail: craftable with tough fabric | no recipe takes it |
| Sawdust: "place in coke oven" | no such recipe; soak it with a spout or bottling machine |
| Sinister carrot: makes a skeleton horse | only from a zombie horse |
| Grapevine stem: "Place two high" | a single stem takes seeds |
| Two different blocks are both named "Oven" | Cooking for Blockheads and Creative Delight |

The golem comment in the Creative Compat config says 24000 ticks are one in-game day. A day of this pack lasts 60 minutes
(72000 ticks), so a village is out of golems for **20 minutes**. The corpse comments count a day the same way. CT-227
and CT-240 state the real times.

## 8. Choices

1. **The list.** Approve it as it stands, or name the ids to change, drop or bring back.
   Recommended: approve, without the three unverified tips unless the build confirms them. Adds: one tip file in each of 15 jars,
   so those jars are rebuilt (13 Creative jars, the Exposure backport and Raspberry Pie).
2. **Keys in tips.** (a) Add a key placeholder to the tip code; (b) write default keys and leave `interface #44` for later.
   Recommended: (a). The code is ours, so it is a small Creative Common change, and it also delivers `interface #44`.
3. **Gate, admin and weight fields.** B67 asks for the first two, and your ruling of 2026-11-22 wants Creative Tips shown
   about 1 in 2. Recommended: build all three with choice 2, in one change to the same class. Adds: three optional fields
   per tip.
4. **Wrong shipped tips** (section 7, first table). Recommended: fix all five by override. Adds: text only.
5. **Containers.** (a) CT-026 names the cooking pot, copper pot and kettle; (b) also make kegs keep their ingredients, and
   casks and pickling jars their contents. Recommended: (a). Adds nothing; (b) is new block entity code for three blocks.
6. **Wrong tooltips** (section 7, second table). Recommended: fix the texts in this build. Adds: about nine text edits.
7. **The two Ovens.** Rename the Cooking for Blockheads one, for example to Steel Oven, or keep both names.
   Recommended: rename, because CT-028 and CT-241 describe different blocks under one name. Adds: one name, then CT-028
   uses it.
8. **Golem pause.** (a) Keep 20 minutes and correct the comment; (b) make it one full day of this pack (72000 ticks).
   Recommended: (a). (b) adds one config value, and CT-227 then says "for a day".
9. **Jar for tips on third-party mods.** Listed as: Create and Immersive Engineering under Creative Engineering, the rest
   under Creative Compat. Recommended: as listed.

## 9. Not verified

- Nothing was tested in game; every check is by reading.
- CT-233 (may every player use the undo command), CT-261 (train map) and CT-268 (charting map): code not read far enough.
- 44 dropped tips, marked unverified in the lists.
- Taken from a writeup or the changelog, not from code: the trash slot giving the last item back (CT-229), how many bakes
  need bakeware (CT-241), syrup in a cauldron (CT-246), Food Dictionary recipe (CT-254), seed pouch and tilling areas
  (CT-249, CT-252), Fluid Jug keeping its fluid.
- `CT-214`: the rooms switch is not in the shipped config yet; its value is the code default. CT-226: whether the Corpse mod also removes corpses that still hold items. CT-029: which foods count for chopsticks.
- Containers not checked: Creative Delight's own oven, the storage pot, wine box and racks, cow jar, milk jar, basket.
- Four installed jars are older than their source (Power Grid, Common, Compat, Loot). The check used the source.
