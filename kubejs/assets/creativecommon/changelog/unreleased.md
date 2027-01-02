# Unreleased

## Item Physics <!-- icon: minecraft:lava_bucket -->

- **Changed:** Items burn after a short time in fire instead of at once: wood after 1 s, drinks after 3 s, glass after 5 s; ash and dirty shards survive fire.
- **Changed:** Drinks leave their empty container, splash and lingering potions burst, canned sodas pop, stews leave ash [vanished].
- **Changed:** Glass in fire turns into dirty glass or breaks into shards, then into dirty shards; lava destroys glass, drinks and glass containers outright.
- **Changed:** Tools below diamond salvage into their material by durability in fire; diamond tools survive fire and salvage into diamonds in lava.
- **Changed:** Enchanted items survive fire and lava and rest on lava; items renamed in an anvil survive fire.
- **Changed:** Gems and gem blocks survive lava and rest on it [burned]; overworld stone, metal blocks and masonry burn in lava [survived]; heavy blocks that survive lava sink a little, then rise and rest on the surface [sank].
- **Changed:** Cactus, mobs and other damage no longer destroy dropped items; fire, lava, explosions, lightning and the void still do.
- **Changed:** JEI's Burning tab shows what each item leaves behind.
- **Changed:** Furnaces and blast furnaces turn glass, panes and shards into 1 Dirty Shard [glass became Dirty Glass or Clear Shards].
- **Changed:** Only the Clayworks Kiln makes Dirty Glass; Create fans that smoke items run every Kiln recipe.
- **Changed:** Create fans that blast glass give about 3 Dirty Shards per block; Create washing cleans Dirty Glass, panes and shards [only Soap].
- **Changed:** Players and mobs move through lava at a quarter of water speed [two fifths].
- **Changed:** Lava Swimmer (was Lava Vision) lets you swim in lava as in water and grants fire and lava immunity.
- **Changed:** Fire-immune mobs swim in lava like water; blazes, small magma cubes, warped toads, straddlers, stradpoles, soul vultures, crimson mosquitoes and warped moscos stand on it.
- **Removed:** Create: Dreams & Desires gilded rose tools and the excavation drill.
- **Changed:** Ghast tears, phantom membranes, ectoplasm, souls, pixie dust, mana powder and string, life essence, phantom ink, ethereal saffron and warp dust rest on water and survive fire and lava.
- **Changed:** Clouds rest on water and burn; bottled clouds act like water bottles.
- **Changed:** About 350 more modded items have a material: paper, cloth and hats rest on water, metal parts and tools sink and survive fire, bottled fluids act like bottles [sank and burned, or followed their mod].
- **Changed:** Placeholder, icon and dummy items and the Yuushya modelling templates are hidden from JEI.
- **Changed:** Command blocks, barriers, debug items and creative-only items show in JEI only to creative-mode players, operators and players with cheats [shown to everyone].
- **Changed:** Cold Sweat hide armor, waterskins and the thermometer and the Frostbitten sharp icicle have a material [sank and burned].
- **Fixed:** Dedicated servers failed to start with the pack's world physics mod.
- **Removed:** Dimensional Paintings and Witch Mobility; their items and brooms are gone from worlds.

## Framed Blocks <!-- icon: copycats:copycat_block -->

- **Changed:** Framed Blocks and copycats are one set; two pieces make doubles; new doors, trapdoors, buttons; old ones convert [two sets].
  - Framed Block passes light, filled or not.
  - Create wrench turns, Engineer's Hammer empties, Screwdriver turns textures.
  - No zinc; schematics keep insides.

## Copper and Iron Aging <!-- icon: create:fluid_pipe -->

- **Changed:** Design n' Decor Copper Boilers, Copper Bolts, Copper Catwalks and Copper Floodlights age and take wax [stayed plain].
- **Changed:** Breaking an aged copper block keeps its stage and takes its wax; Silk Touch keeps both [every break kept both]. Pick block gives the aged block [plain]. JEI lists no waxed stages [all].
- **Changed:** Hits with unwaxed exposed, weathered and oxidized copper tools poison 10 %, 20 % and 30 % of the time for 2, 3 and 4 s; waxed gear never poisons its holder.
- **Changed:** Copper that ages reads "Oxidizes", iron that ages "Rusts". Aged pipes are dark inside [green].
- **Changed:** Exposed, weathered and rusted iron doors and trapdoors craft into Dustrial Decor's, which read "Old" with the other rusty iron and sheet metal blocks ["Rusty"]. Quark's Rusty Iron Plates are removed.
- **Changed:** Aged Create Deco copper lamps and the Design n' Decor Copper Light give 12, 8 and 4 fifteenths of their light when exposed, weathered and oxidized; waxed lamps keep their stage's light [full light at every stage].
- **Changed:** Create's copper machines, pipes, ladder, bars, door, backtank, steam whistle, shingles and tiles use Create 6 art and models; Create Deco copper blocks use Create Deco 2.1.3 art; Design n' Decor copper blocks use Design n' Decor 2.2b art and models.
- **Changed:** The copper ingot, Create's Copper Nugget and Crushed Raw Copper use Create 6 art.
- **Changed:** Create's Copper Nugget is the only copper nugget [Immersive Engineering and Everything Copper had their own].
- **Changed:** Looking at an aged or waxed copper block shows its stage and wax, and pipes keep both when wrenched or encased [they reset].
- **Changed:** Aged copper items sit beside their clean item in JEI, and waxed copper items are hidden [both at the end of the list, after Storage Delight]. Fan washing takes 23 more copper families down one stage per wash.
- **New:** Copper Cauldron: holds water, lava or powder snow; 3 levels clean or exposed, 2 weathered, 1 oxidized, 3 waxed. Weathered and oxidized ones leak water. It ages, takes wax and scrapes with the other copper blocks.
- **New:** Copper Coating Spray waxes and Oxidizer Spray ages copper one stage (128 uses each, a glass bottle is left), also from the off hand while placing. Made by heated mixing and filling in Create.
- **New:** Waxed items of any mod show a small honeycomb in the corner (client option).
- **New:** The Copper Shield ages while held, takes wax from honeycomb and loses wax or one stage when alone in the crafting grid; an oxidized one can poison its carrier, a waxed one cannot.
- **New:** Water spouts wet farmland (100 mB a step), make mud from dirt (250 mB) and fill cauldrons; deployers with an axe take wax or one stage off copper on a belt or depot and keep the axe whole.
- **Fixed:** Aged Fluid Pipes, Smart Fluid Pipes, Mechanical Pumps, Fluid Valves and Steam Engines showed black faces. Aged Item Drains had unframed sides. Aged and waxed copper items showed as plain copper in inventories, hands and item frames. Open aged Copper Doors showed plain copper panels.

## Electricity <!-- icon: creativeengineering:pylon_lv -->

- **New:** Electric shocks have three levels by voltage; metal rows and pylons can be electrified, insulated blocks never conduct, and Faraday Gloves, Faraday armor and Dragon Loot armor protect from shocks.
- **New:** Live wires, and tools swung at live rows, can hold mobs and players for up to 4 seconds (10 %, 25 %, 50 % by voltage). Jump, crouch or switch items to break free; Faraday boots, boots with leggings, or the full set stop it. A full hold ends in a throw and 3 seconds of immunity.
- **New:** Fishing lines, leads, grappling lines and crossbow bolts that touch live wires stick, break or burn out.
- **New:** Shock damage and push follow the energy held, open doors cut a row, electric deaths have their own messages, and pylons place sideways and carry 8 blocks (up to 64) without loss.

## Yuushya Modelling <!-- icon: yuushya:showblock -->

- **Changed:** Yuushya Modelling updated to 2.4.1 [2.2.0]: Entity Block collision shapes, ambient occlusion, Fine Tune and Input modes; new Item Block, Text Block, Color Picker, History List and modeling primitives; old builds are kept.
- **New:** Text Block recipe: Paper, Ink Sac and Kelp make 8; it drops itself when broken (not when exploded).
- **Changed:** Any modeling primitive cuts into any other in the Stonecutter [only Cube (Full Block) could be cut].
- **Fixed:** Hidden Text Block layers are hidden on the block and the item [stayed visible].
- **Fixed:** A hex color field sits under the color picker [was missing]; picking a color with nothing selected styles the next typed text [ignored].
- **Fixed:** Removing an Item Block layer right after editing keeps it removed [came back].
- **Fixed:** The collision button fits all five labels.

## Weeds <!-- icon: minecraft:fern -->

- **Changed:** Right-clicking Weeds at any age with an empty hand or a hoe harvests them and removes the weed; Create Mechanical Harvesters take Weeds at any age and leave air [they regrew from age 0].

## Hops <!-- icon: hearthandharvest:hops -->

- **Changed:** Organic Mash on a Hops Vine grows it 3 ages, up to age 3, and uses one Organic Mash [1 age].

## Salt <!-- icon: salt:raw_rock_salt_block -->

- **New:** Salt Lick, a crafted block (4 Rock Salt Blocks over 2 spruce slabs) with 3 layers on a wooden tray; Rock Salt puts a layer back, by hand or dispenser.
  - Animals lick it away; the last layer drops 1 Salt and leaves the tray, which breaks into 2 spruce slabs.
- **Changed:** Rock Salt Blocks are never salt licks [placed ones turned into licks]; old licks become full Salt Licks.

## Dyeing <!-- icon: minecraft:red_dye -->

- **Fixed:** Soap no longer changes Botania mystical flowers placed in the world [turned them white].

## Flowers <!-- icon: minecraft:poppy -->

- **Fixed:** Bone meal on a grown flower bush no longer drops a copy of the bush [dropped one each time]; loose flowers still drop a copy.
- **New:** Floral Planter, a terracotta box for 3 small flowers inside and a tall flower or other plant on top; 5 Terracotta and 1 Dirt make 2. Floral Enchantment's large pots have no recipe and are hidden.

## TNT <!-- icon: minecraft:tnt -->

- **Changed:** TNT shrapnel hurts the player who lit the TNT [it passed through them].
- **Changed:** Up to 64 pieces of TNT shrapnel fly near a blast [32].

## Meteorites <!-- icon: minecraft:sandstone -->

- **Changed:** Desert pyramids struck by a meteorite generate more often [AE2's skip chance also applied to them]; meteorites outside pyramids are unchanged.

## Boats <!-- icon: minecraft:oak_boat -->

- **Removed:** Ice Boat Nerf: boats on plain ground slide as in vanilla again [0.45 friction everywhere]; on ice, blue ice is fastest.

## Temperature and Snow <!-- icon: minecraft:snowball -->

- **New:** Body temperature (Cold Sweat added) from biome, season, weather, time, height, caves, water, heat and cold blocks, clothing and food.
- **New:** Scale 0 to 100, shown as -50 to +50; seven levels, Freezing to Burning, with effects and damage that can kill outside Peaceful. New players get 1 hour without damage.
- **New:** Warm and cool clothing, Warmed, Chilled and Spicy food, Hearth fuel values, Thermometer readout.
- **New:** Spicy lasts 30 seconds and burns half a heart every 3 seconds through armor and shields; fire, lava and heat do not hurt meanwhile, and the body warms to mid hot.
- **Changed:** Blazing Chili, canned too, no longer gives Fire Immunity; it gives Spicy.
- **New:** Frost Immunity (3:00, 6:00 with redstone; Mundane Potion + mint leaves) stops freezing and keeps the body at mid chilly or warmer, rising 1 level every 2 seconds. It replaces Cold Sweat's Ice Resistance.
- **New:** Fire Immunity keeps the body at mid warm or cooler.
- **New:** Hearts are drawn burning during Spicy, at the Burning level and while on fire without Fire Immunity.
- **New:** The Thermometer hangs on a wall: right-click the side of a block; looking at it shows the surroundings' level and number. The Thermometer item is drawn upside down.
- **New:** A client option stacks the body icon under the surroundings icon at all times; F3 also shows both.
- **New:** Animals, villagers, undead, Nether mobs, slimes and creepers react to temperature. Water mobs feel their water against the water they spawn in, fish buckets keep it, and animals feel height and can freeze; animal frost needs a frozen biome or a frost block.
- **New:** Covered water freezes slowly and thaws; frozen ocean patches freeze at a quarter of the normal rate.
- **New:** Soul fire cools what it burns, down to warm; glass next to heat turns dirty; heat-treated glass resists it; Brewin' and Chewin' kegs use the new scale.
- **New:** Deep snow: storms pile up to about 32 layers [8], depth slows you, falling in and climbing out take time, unprotected players freeze; 8 layers stay snow layers that look and read like a snow block [became a snow block]; layers can sit on ice.
- **New:** Snowy fences, walls and gates hold 1 to 8 snow layers around the base, snowy slabs 1 to 4 on top. A shovel mines the snow; other tools break the block at 1 to 4 layers and the snow at 5 to 8.
- **New:** Clothing has insulation kinds; the Sewing Table adds and removes insulation in an anvil-like menu, with a JEI tab.
- **New:** Temperature icons sit between the health and food bars. The wall Thermometer is a half-dial gauge in Create's gauge art: the needle rises when hot and falls when cold, and looking at it shows the reading.
- **New:** A gauge beside the hotbar, shown while a Thermometer is worn or carried, reads from 0 to 100.
- **New:** WTHIT's block heat and mob temperature lines need a Thermometer worn or carried; a wall Thermometer reads for anyone.
- **Changed:** The Chilled and Warmed effect icons are the Chilly and Warm icons.
- **New:** Pillagers, illagers and witches in cold biomes wear cold-weather gear. Witch hats: Novice [Apprentice] 10 % less magic damage and armor 1 [2]; Gold, Amethyst and Diamond 25 % less, armor 2, 2 and 3, toughness 1 on Amethyst and 2 on Diamond.
- **New:** Icicles are weapons: 3.5 attack damage, 2 attack speed, with durability; Sharp Icicle is merged into them.
- **New:** Cold structure chests hold cold-weather clothing; hot ones hold warm-weather clothing and sun hats.
- **New:** Snow drifts and frozen corpses with cold equipment generate in snowy biomes.
- **New:** Rain and snow follow one rule: the biome's season and the time of day decide, with a 3-day blend at season borders. Snow lines are fixed (temperate 320, cold 192, frozen everywhere) [near y80]; falling snow reaches down pits to y16; every thunderstorm that snows is a blizzard.
- **New:** Heat levels no longer slow you; Burning lets you sprint. Sticky fluids (honey, slime, chocolate, milk) slow you on the ground and drip their own color.
- **New:** Leather is chilly-weather clothing; aprons and simple hats are comfortable equipment. Sun hats suit hot places; Warmed and Chilled replace Warmth and Frigidness.
- **New:** Snowballs, ice balls, icicles and stray arrows cool what they hit; ice caves have a thick packed ice lining and crystals.
- **New:** Temperature effect icons use the new seven-level art.
- **New:** From Minecraft 26.4: Frostbitten, the Frost effect, ice balls, icicles, snow and ice brick sets, ice crystals; crystals and crevasses in ice caves.
- **New:** Closed rooms up to 12000 blocks of air hold their own temperature: heat and cold blocks, a Hearth, Boiler or Icebox warm or cool the room up to 2.5 levels; a roof halves the night's chill and the noon heat. Hearths, Boilers and Iceboxes run by themselves; a redstone signal turns them off.
- **New:** A campfire or furnace warms a room at full strength up to 1000 blocks of air [2000], a Hearth up to 12000, a Boiler or Icebox up to 2000.
- **New:** Water wets the body 25 % at the feet, 50 % one block deep and fully with the head under; rain wets it 25 % to 50 % over 3 minutes. Magma, fire and hot floors dry it at once.
- **New:** Magma warms by distance; floors over magma are hot, warm or comfortable with 0, 1 or 2 blocks between. Snow does not lie on them.
- **New:** A filled waterskin gives 4 drinks or cauldron levels, or turns 4 lava blocks into obsidian or cobblestone, in the Nether too.
- **New:** Glass frosts over in the cold and thaws again; Honeycomb prevents it. Frost patches grow on stone in frozen biomes.
- **New:** Falls into deep snow sink from 7 blocks [2]. Falls on soft blocks, dust, sponge and leaf piles hurt less.
- **New:** Undead wear clothing 8 times less often, do not burn in frozen biomes or snowfall, and cold skeletons aim worse.
- **New:** Temperature icons share one hover text; creative mode shows them only with a Thermometer. The villager screen shows the villager's temperature.
- **New:** Very light items drift down. Sixteen dusts lie in layers; the ninth makes the block.
- **New:** Sand blows only in thunderstorms and leaves up to 4 layers of sand that wear off; deserts and badlands have sand dunes. Balloons fly twice as fast in rain, three times in thunder.

## Create 6 Parts <!-- icon: create:wrench -->

- **New:** Create 6 art for Sturdy Plate, Unprocessed Obsidian Sheet, contraption and train controls, rope pulley, wood windows, potato cannon and linked controller. The 19 MB Create 6 file is downloaded at the first start; without it the old art stays.
- **New:** Industrial Iron Window and Pane.
- **New:** Crafting a written clipboard, filter, attribute filter or schedule with blank ones of the same kind copies it.
- **New:** Wrench menu: bind "Open Block Rotation Menu" (unbound), hold Create's wrench and hold the key on a block to pick its position from a ring.
- **New:** Sneaking in a full set of Dustrial Decor's cardboard armor hides you from mobs and looks like a box.
- **New:** Item Hatch (andesite alloy + iron trapdoor): right-click puts the held stack into the container behind it, sneak right-click everything but the hotbar; it has a filter slot.
- **New:** With CC: Tweaked, the creative motor, nixie tube, train signal, sticker and track observer are computer peripherals.
- **New:** Tracks, stations, signals and moving trains show on Xaero's World Map and FTB Chunks' large map; a button on the map switches them.

## Curios and Inventory <!-- icon: minecraft:spyglass -->

- **Changed:** Eyes and Mouth slots [Face]; Compass slot, the worn compass and its distance show beside the hotbar; MCA rings fit ring slots.
- **Changed:** Botania sashes open Quiver and Spyglass slots and add 2 charm slots; the cosmetic head slot is gone.
- **Changed:** Curios and Attributes screens use a wood panel; attributes have descriptions.
- **Changed:** Cosmetic curios fit cosmetic armor slots and armor stands; shift-click fills cosmetic armor slots first; the Curios and Cosmetic Armor screens have buttons to each other.
- **Changed:** Lightman's Currency's Team Manager opens with Alt+T [inventory button]; its notification button is gone.
- **Changed:** Arrows on an open backpack step through the carried backpacks.
- **Fixed:** Worn elytra came off on rejoin, the eye button did not hide Customizable Elytra, and corpses returned curios to the wrong slots.
- **Changed:** Simple Hats hats go to the corpse on death [kept].

## Pets <!-- icon: domesticationinnovation:wayward_lantern -->

- **New:** Pet Beds bring back every pet whole the morning after its death [cats lost their data]; bedless and lost pets return at a Wayward Lantern, placed, worn or held. Large Pet Beds and the Hay Bed do the same for horses. Pet Beds replace Cat Beds and Cat Collars.
- **New:** Pet news shows above the hotbar, and hovering a pet's name in chat shows its stats. Tamed cats nap half the time, bring gifts by biome and shed Cat Whiskers, which brew Cat's Grace.
- **Changed:** Cat care reworked:
  - An empty-hand click on your cat cycles Sit, Follow, Wander and Guard [Sit and Follow only] with a line above the hotbar; a cat without a Pet Bed switches between Sit and Follow.
  - Any two tame cats breed, and the totem re-roll works only while sneaking.
  - Cats refuse raw pufferfish, lionfish, fugu and flesh, and accept every other raw meat and fish.
  - Fixed Yarn Balls ignored by hungry or napping cats, and favorite foods of Ancient Fish that no longer exist.
  - Cats carry loose wool, string, glass bottles, dirt, stone, gravel, sand, pebbles, sticks, twigs, saplings and flowers around and knock them about, never onto lava or the void; the Cat Care Guide has 16 pages of this pack's own text.
- **New:** Shift + T on a hovered item or in view of a mob shares it in chat, with its picture and tooltip on hover [Quark shared items only, trusting the client]; a pet shows its stats card and a wild mob its name, type and health.

## Copper Tools <!-- icon: minecraft:copper_ingot -->

- **Changed:** Copper tools (Everything Copper, Delightful's Copper Knife) mine what stone tools mine, last 180 uses, mine at speed 5.0 [7], add 1.5 damage [1.8] and have enchantability 9 [18]; the level between stone and iron is gone.
- **Changed:** Iron ore and 13 other blocks that needed a copper tool need a stone tool or better.

## Siege Weapons <!-- icon: minecraft:tnt -->

- **Fixed:** Cannons, mortars and giant cannons that generate in structures fire when lit [burned down and never fired].

## End Gravity <!-- icon: minecraft:end_stone -->

- **Changed:** The End has half the Overworld's gravity for every creature, item, projectile and boat, creative players and bosses included; Create's diving boots and gliding on an elytra keep Overworld gravity.
- **Changed:** Falls in the End hurt from twice the height and each point of damage takes twice the blocks, also for horses, goats, foxes and boats [5 safe blocks, half damage].
- **Changed:** A standing jump in the End reaches about 2.2 blocks; a crouching jump keeps the Overworld height.
- **Removed:** The mod Create: Gravity. The End's half gravity and the fall rules are the pack's own; the game does not start with Create: Gravity installed.

## Waystones <!-- icon: minecraft:compass -->

- **Changed:** Waystones that generate in structures keep 250 blocks apart [100], also after a world was closed and another opened.

## Wild Crops and Mushrooms <!-- icon: minecraft:sugar_cane -->

- **Changed:** Wild Sugar Cane grows by every beach, swamp, jungle and river, never a frozen river, snowy beach or ice marsh [rivers and beaches, 1 chunk in 6]. Rivers: 1 chunk in 12, beside a jungle 1 in 6.
- **Changed:** Wild brown, red, Inky Cap and Morel mushroom colonies also grow on stone cave floors, more often on the moss of lush caves; non-lush caves get rooted dirt patches.
- **Changed:** Lush caves grow more Wild Cave Carrots on moss.
- **Changed:** Wild Rice also grows on warm and temperate coasts and in rivers beside a jungle.
- **Changed:** Wild crop rates are reset: tea, lychee, hawberry and rubber trees are much rarer; corn, oats, pumpkin, lemon, apple and cherry trees more common.
- **Changed:** Wild mushrooms and surface colonies are a quarter as common, huge Morel and Inky Cap 1 in 40 chunks; cave colonies are more common, Inky Cap and Morel most.
- **Changed:** Snowy biomes grow only wild berries, trees and mint; icy biomes none.
- **Changed:** Wild cabbage, sea beet, turnip and sugar cane also stand on gravel; cabbage also grows on temperate grassland.
- **Changed:** Huge Inky Caps also grow in dark forests.
- **Changed:** Pepper seeds are in 1 % of chests [3 %].

## Food Fixes <!-- icon: minecraft:cooked_beef -->

- **Fixed:** Popcorn takes salt and gives salted popcorn [stayed plain].
- **Fixed:** Pancake plates read 4 / 6 with four pancakes left [10 / 12]; stacks above six read n / 12.
- **Fixed:** Corn items appear in village house and shipwreck supply chests [never].
- **Fixed:** Creative players keep the knife taken off a cutting board [it vanished].
- **Fixed:** The Bumpy Filter generates in the chests that hold the other Exposure Expanded filters [nowhere].

## Potions and Effects <!-- icon: minecraft:potion -->

- **Changed:** Phantom Bane from Caffeinated is hidden in the inventory effect list as on the HUD, and Caffeinated's tooltip names it.
- **Changed:** Lingering potions from Lingerification are made in batches of 1000 mB [1500 plus 250].
- **Fixed:** Restfulness and Insomnia no longer show in JEI.
- **Changed:** Brightening is removed, and the Saturation potion is no longer brewed [thick potion and golden carrot].
- **Changed:** Oiled also grants Water Walker, and Clinging also grants Climbing, for as long as they last.
- **Fixed:** Long Reach, Patrol Nullifier, Phantom Bane, Copper Poisoning, Collapsing, Dioxide, Anti-Fire and the four Xaero's World Map effects have JEI effect descriptions [placeholder text].
- **Fixed:** Botania brews list the parts of compound effects under "When Applied:" [nothing].
- **Fixed:** The Experience effect of wine did nothing.

## JEI Pages <!-- icon: minecraft:book -->

- **New:** JEI lists lunchbox dyes, soap and looks, and five more crafting recipes that had no page.
- **Fixed:** Tipped Arrows and Potion Buckets pages list the Spout, Item Drain and Bottling Machine recipes.
- **Fixed:** Create: Central Kitchen's JEI pages and ponder scenes return; the Miner's Cooking Guide no longer crashes.
- **Fixed:** Armor Trims pages fill on the second JEI start and later [dropped].
- **Fixed:** The Armor Trimming page lists only armor that takes trims, rose gold included [empty results for other armor].
- **New:** JEI information pages explain the removal of backpack skins and the String Light Cord pattern.
- **Changed:** JEI lists knives overworld first, then nether, then End [End's Delight knives right after the flint knife].
- **Fixed:** The Grape Planting page shows all its text [cut off after six lines].
- **Fixed:** Tipped Arrows has no page for potions without an effect, such as Awkward.
- **New:** JEI pages for Fuel, Ammo, Upgrades, Underground Fluids and Block Dyeing with the Paint Arrow.
- **New:** JEI pages for hoes and shovels, special soils, cauldrons, kegs and sinks, and picking fruit.
- **New:** The recipe choice button is also in the Crafting Blueprint, the lab furnace and the electrical furnace.
- **New:** A click on the Kettle's fluid bar, or JEI's recipe keys over it, open the recipe of that drink.
- **Fixed:** JEI lists the Dragon Egg and the Slice of Blueberry Pie [missing].

## Campfires <!-- icon: minecraft:campfire -->

- **Changed:** A campfire on a Block of Coal or Block of Charcoal sends signal smoke like one on a hay bale, so Quark's elytra boost works over it too; the fuel blocks' tooltips say so.

## Ropes and Cardboard <!-- icon: farmersdelight:rope -->

- **Changed:** Supplementaries' rope is named Rope Netting and is crafted from 3 Farmer's Delight ropes [3 string]; Beautify's rope is named Twine. Each rope's tooltip says what it does.
- **Removed:** Design n' Decor's cardboard sheet; recipes that took it take cardboard.

## Storage <!-- icon: minecraft:chest -->

- **Fixed:** The Trinket Case's own hotbar key does nothing while the case is open [moved it out of the hand and closed the screen].
- **Fixed:** Filled lunchboxes, quivers, Immersive Engineering items and Wardrobe backpacks keep their contents when moved in the creative menu on a server [lost them].

## Tempad <!-- icon: minecraft:clock -->

- **Changed:** Tempad texts say Chronitons [Chronons].

## Mobs and Snow <!-- icon: minecraft:snow -->

- **Changed:** A fully surrounding cobweb slows as five or six webs do [it slowed less].
- **Changed:** Mobs sunk in snow stay down while they want to move and no longer hop on the spot; calves stand on top.
- **Fixed:** All 24 pieces of TNT shrapnel fly when TNT bursts on the ground [about a quarter hit the ground and vanished].
- **Fixed:** Snow drifts keep the shore block beside open water.

## Gear, Mobs and World <!-- icon: mca:rose_gold_ingot -->

- **New:** Rose gold tools and armor (copper damage and protection, gold mining speed 12 and enchantability 22 for tools; tools mine as stone does and last 180 uses). Golden tools, armor and the golden machete take gold ingots only [rose gold too].
- **New:** Cranberries grow under water on a stem up to 4 blocks deep, with the bush floating on top, and give twice the fruit.
- **New:** Crows land on wires without getting shocked; 5 % of them show a charge.
- **Changed:** A killed grown chicken throws 2 to 4 feathers in separate directions [0 to 2 in one spot]; Looting adds 1 per level.
- **New:** Air from a fan or bellows through a wet sponge beside a Soap Block cleans dirty glass and dyed blocks and items.
- **Changed:** A failing Nether portal shows souls and purple dust, costs 16 flint and steel durability and bursts without damage.
- **New:** The first Nether portal a player fails to light gives +5 Enchanting Aptitude, once and kept through death: better enchantments at the enchanting table, the level costs stay the same. It shows on the Attributes screen.
- **New:** A setting closes the view through Nether portals: a purple portal over the End portal's stars, no clicks through it, less loaded on the far side; walking through stays seamless.
- **Changed:** Philip's Ruins sand bricks, sandstone tiles, soul sand bricks, dark bricks and sculk bone blocks generate as Quark sandstone bricks, Create scorchia bricks and bone blocks; placed ones stay, and the old recipes and loot are gone.
- **Changed:** Silver, nickel and red electrum ingots and the skull on chiseled bone bricks get new art made while the game loads from the installed Updated Engineering and Philip's Ruins files; without them the old art stays.
- **New:** 15 rose gold decor blocks (sheet metal, slab, vertical slab, stairs, bars, mesh fence, hull, catwalk, catwalk stairs, ladder, support, cage lamps) with Create Deco and Minecraft Comes Alive; art is made while the game loads from the installed Create Deco file.
- **Changed:** Floating islands carry the tree of the biome below them, float at y 150 to 230, never over mountain peaks, and are far rarer: about 1 per 100 x 100 chunks, the large sky island 1 per 400.
- **Changed:** Philip's Ruins have spawn boxes instead of spawners. Flesh Heaps grow sharp and round teeth.
- **Changed:** Takes a Pillage archers, skirmishers and legioners spawn in pillager structures [never came back once killed]: each makes 5 to 14 % of the spawns, 25 % at caravans (archers) and 33 % at siege weapons (skirmishers); pillagers make 20 to 45 % [33 to 75 %].
- **Changed:** The pause menu has a wrench button for Create's mod config list. The config buttons of Cold Sweat, Create, Create Tweaked Controllers, Quark and Vintage Improvements are gone from the menus.
- **Changed:** Lines above the hotbar queue by importance [overwrote each other]. Splashes on flowing water stay low.
- **Changed:** Dreams & Desires' Item Stockpile is named Item Silo.
- **Fixed:** On dedicated servers armor trims took other materials than the pack's eight, and netherite upgrades worked without a smithing template.
- **Fixed:** The Copper Floodlight had no hood, the Portable Wardrobe key crashed the game outside a world, and Distant Horizons drew ungenerated oceans empty.

## Visceral Heap <!-- icon: biomancy:flesh_block -->

- **New:** Bile lakes and falls generate in the Heap. Biomancy's acid is named Bile (bucket "Bile Bucket", the item keeps its name); a bucket of it can be emptied in the Nether, items float or sink in it as in water, flesh mobs of the Heap are immune and everything else takes acid damage.
- **New:** Bone shipwrecks lie in their own Bile pools, about 1 in 6 chunks: pieces of vanilla and Revamped Shipwrecks ships up to 28 blocks long in bone and Philip's Ruins bone bricks, a third with a chest.
- **Changed:** About a third of the bone in Heap teeth and bone spines is Cracked Bone, on the same axis as the bone it replaces.
- **New:** A colony notices damage: 10 different flesh blocks broken or stepped on by one player, or one hit on a flesh mob, within 70 blocks of a small main incubator or 210 of a big one (a big one silences small ones). The hotbar says "The flesh has noticed you."
- **New:** Flesh mobs without a target walk to the noticed spot, and spawns near it come twice as often while the tank is above half; the spot is forgotten after 3 days.

## AFK Test <!-- icon: minecraft:clock -->

- **New:** After 10 minutes without input survival and adventure players get a 3 x 3 grid of items and the line "click the boats" (or minecarts, or bells) over a blurred world. A right answer ends it; a wrong one starts a new test, and after 5 wrong answers the player is let through.
- **New:** While the test is open mobs ignore the player and the chunks around them unload (their own chunk stays). Creative and spectator players are never tested.
- **New:** A test left unanswered for 60 seconds marks the player AFK: "[AFK]" in the tab list, counted as asleep while somebody really sleeps, no experience orbs and no fishing catch.

## Villager Inventory <!-- icon: minecraft:iron_chestplate -->

- **New:** The Inventory button of a villager (Minecraft Comes Alive) opens a screen with 27 storage slots, 4 armor slots, 4 clothes slots, the villager's temperature level and its armor setting [a plain chest].
- **Changed:** Inventory, armor, job and bed commands need family, a friend (40 hearts), rank Merchant or higher in the village, or creative mode, and a villager within 8 blocks; other players see grayed buttons and the server refuses the commands. A hired mercenary's inventory stays open to everyone.
- **Changed:** Armor moves from storage to the armor slots and back [it was copied and stayed in storage]; turning armor off with no room leaves it on. A guard's free armor cannot be taken.
- **Fixed:** Worn clothes, armor and storage drop once at death [worn clothes were lost]; zombie villagers keep the clothing.
- **New:** Villagers change into weather-fit clothing from their storage, then from chests and barrels in the building of their bed: any level but comfortable, one piece every 10 seconds.
- **Changed:** A villager's temperature protection comes from its clothes slots, and worn armor counts where a clothes slot is empty, shown faded in that slot [armor only]. Leather boots in either row still let it walk on powder snow.

## Paths <!-- icon: minecraft:dirt_path -->

- **New:** Creative Paths, an addon for Via Romana 1.1.3 with features of Via Romana 2: the Charting Map charts a path of path blocks into a network. A right click starts a walk, a second one finishes it, sneak and right click cancels.
- **New:** A right click on a sign with the map adds it to the nearest node of the network.
- **New:** A left click on a linked sign opens a list of discovered signs on the same network with their distances; picking one travels there with Via Romana's fade and fatigue. A sign is discovered when the player charted to it, added it or clicked it.
- **New:** Signs have a name of up to 32 characters and an icon, set by their linker or an operator.
- **Changed:** Via Romana 1.1.3's two-sign linking is off; old links are read once and show dashed until charted again. A linked sign breaks while sneaking.
- **New:** The addon needs the Via Romana 2.2.3 file, downloaded from Modrinth at the first start; without it the addon stays off and chat names the file once.

## Vaults <!-- icon: create:item_vault -->

- **New:** Create: Vibrant Vaults: 101 blocks, an Item Vault, a Shipping Container and a Basic Shipping Container in 16 colors, lying and upright, plus undyed ones. They work as Create item vaults, also on contraptions and trains, and every container reads "Acts as a Create vault".
- **Changed:** A vault or container joins only blocks of the same color and type, lying or upright.
- **Fixed:** Turning a vault or container with a wrench keeps its items [lost them].
- **Removed:** Design n' Decor's three containers are hidden; use the Vibrant Vaults containers.
- **New:** Recipes dye each vault and container, turn them upright and back, and convert between types in the Stonecutter.

## Test Fixes <!-- icon: minecraft:iron_boots -->

- **Fixed:** Insulated blocks, bars, doors, trapdoors, fences and fence gates walk at rubber speed (0.88x). Pylons walk at metal speed (1.25x); a sideways low or medium voltage pylon with rubber on its top face walks at rubber speed. The Power Grid low voltage button walks at 1.00x.
- **Fixed:** Villagers in cold biomes wear an armor helmet (leather or goat fur) in 20 % of dressed heads, otherwise a hat or hood [no helmets].
- **Fixed:** A frozen corpse rises once only its worn armor and held items are left; the risen mob wears and holds exactly those, drops them on death and never despawns.
- **Fixed:** Cod, salmon and tropical fish show no temperature effect in unheated water anywhere [a cod from a frozen ocean read hot everywhere].
- **Fixed:** Snowfall covers fences, fence gates, slabs and stairs.
- **Fixed:** Mobs sunk in snow stop climbing out when mob climbing is off.
- **Fixed:** Ghasts no longer drop tentacles. Instant Damage plus Collapsing takes 6 health [9].
- **Fixed:** Lone villagers spawn naturally [never]. Tree-top crow nests generate in about 1 in 8 forest chunks [1 in 16]. Myrtrees rubber trees no longer generate in the 23 biomes that still had them.
- **Fixed:** Geodes in undersea cliffs are covered in sea floor blocks on the side over the drop too [bare basalt and calcite]. New chunks only.
- **Fixed:** Snow drifts no longer form walls taller than a block or sit on permafrost in shallow piles.
- **Fixed:** Immersive Engineering Sawdust could not be composted.

- **Fixed:** Mobs in the Nether drop their loot [dropped nothing].
- **Changed:** Chocolate and caramel bricks, Permafrost and Rainbow Glass no longer slide. Polished, chiseled and pillar Packed Ice slide like Packed Ice; Paraffin Wax slides like ice at 0.85x speed [1.68x].
- **Changed:** Crystallized Honey and Frozen Sea Lanterns walk at ice speed (1.25x) [1.00x], smooth plastic bricks at concrete speed (1.40x) [1.25x]; you jump normally from a Hazard Block [lower].

## Performance <!-- icon: minecraft:elytra -->

- **Fixed:** Players moving or flying into land that is still generating no longer stall the server for seconds.
- **Fixed:** Starting a second /reload before the first was done could crash the server.
- **Fixed:** Servers free the memory of unloaded chunks while no player is online [kept it until a player joined].
- **Changed:** Large piles of dropped items cost the server about a third less time, dense piles over half less.
- **Changed:** Distant Horizons 3.4.1 [3.0.2]: distant terrain in unexplored land fills the whole view in about 4 minutes, rough at first [a fifth of it after 8 minutes].
- **New:** The nearest distant terrain shows blocks and plants in their real shapes, and there are three cloud layers at different heights [one]. Both can be turned off in the Distant Horizons menu.
- **Changed:** Distant Horizons settings return to the pack's once.

## Food and Farming Fixes <!-- icon: minecraft:cooked_beef -->

- **Fixed:** A stack of waffles gives one waffle per click [took the whole stack].
- **Fixed:** Tempting and Pungent auras draw mobs to players holding the effect [missed some].
- **Fixed:** Campfires no longer burn their own cooked output.
- **Fixed:** Canned sushi (rice rolls) is removed; sushi cannot be canned.
- **Fixed:** Ghast tentacles and their recipes are removed from Hostile Delight; Hostile Delight items have new names.
- **Fixed:** Seasoned food shows the overlay of the last seasoning added; a setting switches it to the first.
- **Fixed:** An empty hand takes back a placed Display Delight dish. Crouch-click picks up any placed dish even with a full hand, a full feast, a full cake or pie, placed piles, coaster drinks and unripe cheese wheels.
- **Fixed:** A lone grape stem takes seeds, and planted grapes grow leaves. The last grape juice returns its bottle.
- **Fixed:** Kegs read heat and cold blocks with body temperature on. Outdoors a heat block next to a keg or wine rack makes it warm [no effect]: one in mild weather, two in chilly weather.
- **Changed:** Recipes with kelp take ochre, polar, thorny and tongue kelp too, and Botany Pots grow them [vanilla kelp only]. Fishing nets give the kelps of the biome.
- **Changed:** Each sea grape stem block drops a kelp [nothing], and the stems have the colors of kelp.
- **Changed:** Bats drop Bat Wings only to a knife [half the time without one].
- **Fixed:** Dyed camera bags wash in a water cauldron.
- **Changed:** Camera bags open on a chest panel in the style of the resource pack [lunch box panel].
- **Fixed:** The manasteel hoe tills 3x3 [4x4].
- **Fixed:** The golden goose egg skips a torch, flower or rail cell.
- **Fixed:** Quark cut vines stay on walls.
- **Fixed:** Cantaloupe, cucumber, ghost pepper, oat and mixed seeds and blueberry and raspberry pips mill to bone meal [nothing].
- **Fixed:** Sky village house chests hold Pale Bell Pepper Seeds now and then [never].
- **Fixed:** In creative mode a cutting board always gives its knife back [lost when you held the same knife].
- **Fixed:** Terralith crystal caves, desert caves, ice caves and mountain steppe get wild crops.
- **Fixed:** Mixed Berry Smoothies give the effects of their berries and list them [no effect, no list].
- **Fixed:** Jars of jam and pickles say "Placeable" once [twice], and the Rabbit Trap's catch list names each animal once.
- **Fixed:** Vinery's Grass Slab has the color of the grass beside it [grayer].
- **Fixed:** Pack names that a mod's own name could replace now always show, among them Large Flower Box, Empty Terrarium, Bayberry Juice, Supreme Pizza, Copper Lunchbox and Iron Lunchbox.
- **Fixed:** Apple Juice says again that it makes Apple Wine and Hard Cider.
- **Fixed:** Long texts no longer run out of the page on the Diet Log's Milestones and on JEI's Grape Stomping page.
- **Fixed:** Diet effects shown in the inventory's diet bar are no longer in the effect list as well.
- **Fixed:** The game no longer crashes on a trip into the Nether with Distant Horizons.
- **Fixed:** With Distant Horizons on, the game could crash while structures generated.
- **Fixed:** Sleeping villagers keep their arms and legs straight, and sleeping babies lie still.
- **Fixed:** JEI lists the effects of a drink in a keg recipe once [twice].
- **Fixed:** WTHIT's plugin list names every line the pack adds [raw text for 11].
- **Fixed:** A game with Power Grid no longer crashes on a server that runs without it.

## Drinks, Fruit Trees and Recipes <!-- icon: vinery:apple_tree_sapling -->

- **New:** All 14 kinds of fruit tree keep growing: one branch every 7 days, without a size limit. Branches take only air, plants and snow, never your blocks.
- **New:** Banana Bread, Cantaloupe Bread and Nether Wart Sourdough cut into 4 Bread Slices [plain loaves only].
- **Changed:** Fruit tree leaves drop a quarter of the saplings.
- **Changed:** 3 Blubber in a cauldron over heat boil down to 1 Whale Oil in 48 seconds [Cooking Pot or heated mixer].
- **Changed:** Teas, juices, sodas, wines and other alcohol fill no hunger [half a shank or more]. Milk drinks and hot chocolate fill 1 shank, Egg Grog and Dread Nog 2.
- **Changed:** Drinks that can be used when full say "Can be drank when full" [eaten].
- **Changed:** Warm food raises body temperature by 15, up to 65, and cold food lowers it by 15, down to 35 [1 level]. No food changes it at once.
- **Changed:** Tooltips of warm and cold food give these numbers and the time.
- **Changed:** Recipes that differed in one ingredient are one recipe that takes any of them: cans, dried kelp, creamy pastas, rabbit stew, raisins, gnocchi, Field Salad, Kimchi, milk drinks in the Kettle and more.
- **Changed:** Food diversity values calculated again from the current recipes: 249 foods change, 46 new foods get one. Most cookies give 1 or less [2.2].
- **Changed:** Corn Husk is processed as a Corncob: same yield, same speed.
- **Changed:** A plain cake takes 2 Frosting and a red berry in every recipe [or 3 Frosting]. By machine a mixer makes it [Spout].
- **Changed:** Grizzly bears look for beehives, and gorillas for leaves, up to 16 blocks away [32]. Elephants and gorillas cost less server time.

## Settings and Fixes <!-- icon: minecraft:cake -->

- **New:** A server keeps a copy of your key binds, video settings and mod settings, and offers them back after a reinstall or a pack update. `/playersettings save`, `restore` and `forget` control it.
- **New:** A slice goes back onto its placed cake, pie, quiche or cheese wheel: each right click adds one bite [slices only made a new one by crafting].
- **New:** A hung skillet has a wall peg.
- **Changed:** Coasters hold one kind of food or drink at a time, up to four of it, and no longer take Display Delight foods.
- **Changed:** Drinks and foods without hunger show neither hunger nor saturation; those with hunger only show hunger.
- **Changed:** Grapes grow on dirt blocks and farmland, and their tooltips say so.
- **Changed:** Flint and Terrasteel lights Dark Fire on obsidian and crying obsidian only [any block], and wears only when it lights.
- **Changed:** Young crops slow walkers less than grown ones, and WTHIT shows the speed of the stage you look at.
- **Changed:** Hearth and boiler fuel tooltips read "Fuel: Hearth 10 heat, Boiler 10".
- **Changed:** JEI remembers its search texts between starts, so joining a world is faster.
- **Changed:** Mods no longer look up updates, supporter lists or addresses online.
- **Fixed:** Effects of a held tool stay for their own time after you put it away [2 seconds for every tool], and a thrown Dragon Trident applies its hit effect [melee only].
- **Fixed:** The clock runs while you sleep [stood still].
- **Fixed:** Steam and flames of placed drinks and dishes start at the rim, on every hot drink.
- **Fixed:** Faucets sit centered on jars, kettles and cooking pots, and a hung skillet sits against the wall.
- **Fixed:** Vinery wine bottles have no missing sides, and Vinery village houses no longer use grass slabs.
- **Fixed:** Steady is a beneficial effect [harmful].
- **Fixed:** Honey, wool and other blocks of the same sink depth meet without a lip.
- **Fixed:** Mobs read open air from head height.
- **Fixed:** Sinister carrots and name tags did nothing on zombie horses.
- **Fixed:** `/reload` no longer keeps the recipes of earlier reloads in memory [about 430 MB each time].
- **Fixed:** Two effects of Biomancy and three blocks of Cold Sweat have names.
- **Fixed:** The Altimeter icon turned black after a change of language or resource pack.
- **Fixed:** JEI showed no Immersive Engineering and Immersive Petroleum multiblock pages on a server, and no trade page for two villager professions.
- **Fixed:** With Distant Horizons on, the game no longer crashes beside an open portal, and the terrain behind the portal is no longer drawn around the frame.
- **Fixed:** A server with Power Grid turns away a game without it [the game crashed after joining].
- **Fixed:** A server no longer stops now and then at "Failed to load datapacks" while it starts.

## Cooking and Food <!-- icon: farmersdelight:cooking_pot -->

- **Changed:** A food holds 1 flavor or salt [2 and salt]; Grilled food holds 3, salt included [4 and salt].
- **Changed:** Cooked fish takes garlic, onion, pepper powder, chili powder, cumin, honey mustard, buffalo sauce, barbeque and salt, not sugar or cheese.
- **New:** The Grill cooks any meat; food left on it twice as long becomes Burnt Food (was Burnt Skewer), which composts a little.
- **Changed:** Soups, stews, skewers and golden foods have new hunger values; raw skewers and meat cultures can be eaten.
- **Changed:** Raw meat gives Hunger 30 % of the time, raw chicken also Poison 10 % of the time; raw fish gives no Hunger.
- **Changed:** Dishes served with raw seafood give an effect each; crab and lobster do not.
- **Changed:** Golden foods give effects by family (fruit, vegetable, carrot, meat, sweets), gilded ones stronger. Comfort and Nourishment change on about 100 foods.
- **New:** Golden and Gilded Cakes cut into 7 slices, and 7 slices craft back into the cake.
- **Changed:** Vanilla's Glistering Melon Slice is the Golden Melon Slice, the only one; Blazing Apple gives 6 hunger and 3 minutes of Fire Resistance [5 and 30 s].
- **Changed:** Ghost peppers give Rage Aura for 10 seconds; mango foods and smoothies no longer give it.
- **Changed:** Iron tools' break sound plays when a full can is opened; canned salads take vinegar.
- **Changed:** Cows hold 1500 mB of milk and refill 4 mB a second, also while unloaded [unlimited]; goats have no limit. Animals are milked into a bucket or a bottle only.
- **New:** Mooshrooms give Mushroom Soup and mooblooms their flower's Suspicious Soup by bottle or bucket (4 bowls); both pour into jars.
- **Changed:** The Oven also cooks smoker foods, one at a time; flavored breads and Banana Bread are baked in it.
- **Changed:** The Cooking for Blockheads oven is the Steel Oven, Handcrafted's the Rustic Oven; each oven's tooltip says what it does.
- **Changed:** Up to 4 mason jars of any kinds share a block [one kind]; a broken or picked-up Pickling Jar keeps its contents.
- **Changed:** Lunchboxes eat in loop order by default, with a button for the other orders; the tooltip names the next food, on servers too.
- **New:** Cherry and Blueberry Pie are whole items with 4 slices, and every fruit pie can be made by Create assembly. Pie slices without a pie are hidden from JEI.
- **Changed:** Soups, salads and other dishes take any root or other vegetable; many pot dishes also craft or cook in other ways.
- **New:** Recipes for Beef, Cave, Bat and Insect Stew, Egg Fried Rice, Shrimp, Caviar, Egg and Fugu Rolls, Kettle juices and milk drinks, and jellos from gelatin.
- **New:** Cans for Red Mushroom and Warped Cheese, cherry and blueberry pie filling and Hops Salad, and Canned Caviar and Canned Shrimp.
- **Changed:** Kimchi also gives 1 pickled form of what goes into it.
- **Changed:** Sandwiches and burgers take any cheese and any patty but tofu, and dough recipes any dough; steak is no longer treated as a patty.
- **Changed:** Loaded Hamburger is the Loaded Burger.
- **Changed:** Fish Oil no longer gives Oiled, and Dioxide is brewed from Awkward Potion and Fugu Slice [Guardian Fillet].
- **New:** A heated full Blubber cauldron shows the oil boiling.
- **Changed:** The Courier Spawn Point has its own model and takes planks, a cartography table and a chest [a chest in 8 trapdoors].
- **Removed:** Chunkwich, Kebab Wrap, Kebab Sandwich and Bibimbap; stacks vanish.
- **Removed:** Vintage Delight's cheese wheel, slice, mold and curds, the Guardian Burger and Sandwich, several cookies and drinks, Miner's Takoyaki, Glow Ink Pasta and Moss and Bear Dust are hidden and uncraftable.
- **Changed:** Guardian Patty and Guardian Soup are Guardian Fillet and Guardian Stew; several other foods have new names.
- **Changed:** Fermented Spider Eye can be eaten: 2 hunger, no poison.
- **Changed:** Mulberry Bread is Bread with Jam: 8 hunger, 8 saturation [9 and 7.2].
- **Changed:** Tamed mantis shrimps also fry cooked rice and fried rice.
- **Changed:** A Salt Lick is refilled with Rock Salt Blocks too, also when empty, and no longer melts ice.
- **Changed:** Each watering can tier has its own look.

## Cans <!-- icon: cannedgoods:empty_can -->

- **New:** Can tooltips show the servings beside the hunger, the effects of a serving, and intoxication for alcohol.
- **Changed:** Canned Bread takes any 6 of Bread, Banana, Cantaloupe, Cauliflower, Cornbread, Garlic, Honey, Sourdough and Nether Sourdough Bread, mixed [Bread only]. The eight other bread cans become Canned Bread.
- **Changed:** Canned Bayberry Soup is Canned Bayberry Juice: 4 servings [8], Leaf Piercing for 10 seconds [7.5], new recipe.
- **Changed:** Canned stew gives 3 random effects for 5 seconds [nine fixed effects, 11 seconds].
- **Changed:** Canned Golden Apples give Regeneration II, Speed II and Nourishment, enchanted ones Regeneration III, Speed III and Nourishment [Regeneration III and Absorption, enchanted ones also Resistance and Fire Resistance].
- **Changed:** Canned Glow Berries give Glowing for 15 seconds [Glowing II for 3 seconds].
- **Changed:** Canned Chorus Fruit teleports [dropped a random block]; golden ones up to 24 blocks and gilded ones up to 40.
- **Fixed:** Many cans lacked the special effect of their food.
- **Fixed:** The last can in a lunchbox slot vanished after its first serving.

## Dough and Bread <!-- icon: minecraft:bread -->

- **New:** Potato Dough Block, Nut Dough, Nut Dough Block, Nether Sourdough Dough Block and a Nether Sourdough Loaf that Nether Wart Sourdough bakes into.
- **Changed:** Dough and dough blocks have new art; Dough Blocks make cake bases and pie crust in Create, and crustless bread blocks cut into slabs with a knife.

## Kegs and Brewing <!-- icon: minecraft:brewing_stand -->

- **Changed:** Kegs take days [0.2 to 0.4]: 4 for drinks from plain liquids, 2 for drinks from drinks, 1 for cheese and the rest.
- **Changed:** Kegs work while unloaded and pause when an ingredient or the right temperature is missing [lost progress]; JEI and WTHIT show days.
- **New:** Dragon Brew, made in a keg in two steps from dragon's breath; Dragon Tonic becomes Dragon Brew.
- **Changed:** Red Mushroom Cheese and Warped Cheese are Chalky Cheese and Cyan Cheese; Cyan takes sugar.
- **New:** Potions of Fleet-Footed (Swiftness II and a roadrunner feather), Climbing (Leaping and dried banana), Water Walker (Awkward and a lily pad), Lava Walker (Water Walker and a fermented spider eye), Magnet (Thick and an iron block) and Experience (Awkward and a bottle o' enchanting).
- **Changed:** Haste is one Potion of Haste, from golden coffee beans; a copper carrot brews Night Vision.

## Wood and Kitchen Blocks <!-- icon: farmersdelight:cutting_board -->

- **New:** Cutting boards, trays and basins in ancient, azalea, blossom, twisted, cherry, bamboo, driftwood, dreamwood and treated wood; composters in the last five.
- **New:** Spice and tool racks, fruit baskets and Handcrafted boards and cupboards in more woods; cherry doors, ladder, bookshelf and cherry processing.
- **Changed:** Blossom wood is lighter and ancient wood is white. Basins look like their planks.
- **Removed:** Smoked, rubber, spirit and rose wood and the Biomes O' Plenty traders, tracks and doors; placed and stored ones become oak.
- **Removed:** Livingwood, Rubberwood and vertical treated racks and baskets; they become oak or treated wood.
- **New:** Washing wooden items in a Create fan makes their driftwood form.
- **Changed:** Melon, pumpkin and cantaloupe stems, oats and mini pumpkins look like your Fancy Crops resource pack, or vanilla without it; the pack no longer ships Fancy Crops.

## Farming and Animals <!-- icon: minecraft:wheat -->

- **New:** Mini Pumpkins; all mini melons and pumpkins grow on farmland and cut into 4 slices, and 4 slices craft the fruit back.
- **Changed:** Crops below Y 48 in the Overworld grow at half speed, and bone meal does not work on them.
- **Changed:** Amberveil, saffron, chorusflame and void pepper grow on tilled end stone.
- **Changed:** Structure farms grow a crop that fits their biome.
- **Changed:** A hummingbird feeder also takes honey and drink sweeteners.
- **Changed:** Cows are three times as common on sky islands.
- **Changed:** Floralench bushes slow walkers as wild crops do.

## Shields, Weapons and Gear <!-- icon: creativeequipment:dragon_shield -->

- **Changed:** Shields block by damage kind: diamond stops 65 % of fire [50], gold 50 % of fire [30] and no cold; echo and felsic stop all fire.
- **Changed:** Fireballs count half as fire and half as physical; machines and spikes count as physical. Lava passes every shield.
- **New:** Echo tools and the Echo Sword give Weakness, Darkness I, Blindness and Slowness on hit.
- **New:** Felsic and dragon pickaxes, axes and shovels give Haste I and II while held and not crouching.
- **Changed:** Dragon bows, crossbows and tridents hit about twice as hard as plain ones; Dragon Horse Armor gives 15 armor [18] and is made from netherite horse armor.
- **Changed:** Purpur knives copy flint and end stone knives stone; the Dragon Tooth Knife is the best knife and ignores armor. The Dragon Egg Shell Knife becomes a Netherite Knife.
- **New:** Sneak and right-click a grindstone with a metal sword or axe to repair it, up to a third free and two thirds with its ingot.
- **New:** The grindstone screen renames items for free. Grinding also removes rune colors.
- **Changed:** Armor trims go only on full standard armor [also leather, chainmail and steel armor]; copper, echo and felsic trims draw right.
- **New:** Storage pot backpack skin; a placed one shows the backpack's contents.
- **Changed:** Worn armor effects last 40 seconds [2]. Armor bars above 20 points fill the bottom row first.
- **Fixed:** Bottled Air filled beside fire no longer uses up another water bottle.
- **Changed:** Create assembly and several crafting upgrades keep enchantments, name, trim and rune color.
- **Changed:** Steady stops every slowdown but Slowness.
- **Changed:** A hung Crafting Blueprint crafts the item it shows [the first match].

## Pets and Death <!-- icon: minecraft:bone -->

- **New:** A pet that slept in a Pet Bed can guard it: it attacks hostile mobs or marks them, with "PETNAME has marked a hostile".
- **Changed:** Pets need a Pet Bed before they can wander. While you are over 32 blocks away, a guard only attacks what comes right beside it.
- **New:** Dying in the End before the first dragon kill keeps your items and experience.
- **Changed:** Phantoms spawn after 5 sleepless nights in a row, and scared ones flee Phantom Bane and vanish.
- **Changed:** Squid are three quarters of their size; hitting an empty corpse turns it into a skeleton, then breaks it.

## World and Structures <!-- icon: minecraft:filled_map -->

- **Changed:** Pillager siege camps and siege engines are half as common and stay farther from villages.
- **Changed:** Shipwrecks and jungle temples are rarer, AE2 meteorites much rarer; villages and other landmarks win over hostile structures beside them.
- **Changed:** Driftwood is more common on rivers and beaches, half as common in swamps and a quarter in oceans; driftwood flotillas are more common, old refineries rarer; a refinery's ore pile holds coal to diamond by depth [iron].
- **Removed:** Advanced Peripherals structures and Rare Ice; placed Rare Ice becomes ice.
- **Changed:** Frostfire Caves and the Frosted Dungeon have no soul fire.
- **Changed:** Nether fog starts at 4 chunks in basalt deltas and soul sand valleys and at 6 chunks elsewhere, and hides everything at 8 chunks [ended at the view distance], one color per biome.
- **Changed:** Waystones need a diamond pickaxe to break, and the waystone list is taller.
- **Changed:** Spiders walk through every web and razor wire, which still hurts them; a Hanging Cobweb slows like a cobweb.
- **New:** Underground bunkers generate, rarely, mostly under high ground.
- **Changed:** Ancient dungeons and deepslate cabins are about a third rarer.
- **Changed:** Lush caves hold fewer oak cabins, witch huts, sunken towers and bee hives.
- **Changed:** Witch villages no longer carve up hills.
- **New:** The dragon egg returns after every Ender Dragon [only the first]. The craftable egg is the Artificial Dragon Egg; the vanilla egg is cut with a Nether Star too.
- **Changed:** Placed Sharestones do not take dye; they are dyed by crafting.
- **Changed:** Treasure, shipwreck, mineshaft and ocean ruin maps from chests search when you use them, up to 2,500 blocks around you [around the chest, when it was opened]. Treasure maps prefer chests nobody has opened and never lead to one you opened. Maps remember where they found nothing.
- **Changed:** Maps, also those villagers sell, eyes of ender and dolphins lead at most 5,000 blocks away [monument maps: up to 51,200]. An eye of ender with no stronghold in reach drops back.
- **Changed:** Buried treasure holds three times as much.
- **Removed:** Lightman's Currency blocks in Quark's woods and driftwood; placed ones become oak and keep their contents.

## Thin Air and the Void <!-- icon: create:copper_backtank -->

- **Changed:** Air in the End lasts 45 seconds, then 1 heart is lost every 3 seconds [290 seconds, 3 hearts]. A diving helmet with a filled backtank gives air [the backtank alone].
- **New:** Above the Nether roof and below the Overworld air lasts 30 seconds, then half a heart is lost every 2 seconds.
- **Changed:** The End's void hurts below Y 0 [Y -64].

## Book of Tips <!-- icon: minecraft:book -->

- **New:** The Book of Tips holds every loading screen tip, sorted by topic and by mod. Nether and End tips appear after the first visit.
- **New:** It is crafted from a book, 2 lapis lazuli and a diamond (2x2), and lies in chests of libraries (20 %), librarian houses (30 %) and dungeons (2 %).
- **New:** Tips of features that are switched off are under Disabled Tips; a client option hides them.

## Jars, Dyes and Blocks <!-- icon: minecraft:glass_bottle -->

- **New:** All dusts and gunpowder go in jars, 36 per jar; redstone, glowstone and gunpowder glow.
- **New:** Dye and soap work on placed blocks that hold things, which keep their contents. Not vaults, containers, beds, skull candles or Sharestones.
- **New:** More blocks take dye, and soap washes moss, rust and dirt off many more.
- **Changed:** Dyeing Create seats, sails, toolboxes and valve handles costs a dye [free].
- **New:** Looking out from inside a leaf pile shows leaves around you.
- **Changed:** A coke oven also soaks sawdust into Creosote Soaked Sawdust in its container slot.
- **Changed:** Water bucket recipes take the wooden water bucket too.
- **Changed:** Steel, cast iron, constantan, electrum and netherite plates craft into blocks and back; Create's water wheel takes wheel segments.
- **Changed:** Backpacks, saddles and leather horse armor take hardened leather; cart wheels have recipes and blueprints.
- **Changed:** A campfire on a fuel block (coal, charcoal, hay, thatch, coke and more) stays lit in rain and sends signal smoke.
- **New:** Stomping Basins press more in heavy armor; grapevine pots become Stomping Basins.
- **Changed:** 4 ingots make 2 train hulls, the only crafting recipe; the stonecutter turns hull, boiler and large boiler into each other [boilers were cut from the metal block].
- **Changed:** Outlines and collision of train hulls and boilers follow their round shape [one block].
- **Fixed:** Sacks and safes show their tooltips again [hidden].

## Interface and Servers <!-- icon: minecraft:compass -->

- **Removed:** The pack has no Discord integration (Lightman's Discord Integration is gone).
- **New:** Loading tips name your own key binds, and a tip appears in chat every 20 minutes (`/playersettings tips off`). Many tips and tooltips are corrected.
- **New:** JEI lists all entries in a set order, has `@create`, `@ie`, `@pc`, `@mca`, `@storage`, `@redstone` and `@engineering` searches, and shows "Smelts N items" on fuels.
- **Changed:** WTHIT's wire and kitchen station lines and energy and progress bars on engineering blocks need goggles.
- **Changed:** Starter items are the Animal Dictionary and Diet Log; mods' own first-join books are off.
- **Changed:** The Diet Log's ladder stacks rewards in a block and sums lost hearts and stats; the Food Dictionary sorts foods not eaten yet; the Liquid Diet Log is a book.
- **Changed:** The effect page in JEI and the villager inventory screen are tidier, inventory effects sit closer together, and a map in the off hand stays still.
- **New:** The window and taskbar icon is the pack's.
- **New:** Players can use `/home`, `/sethome`, `/delhome`, `/back`, `/tpa` and `/spawn`; FTB claims show on Xaero's World Map.
- **Changed:** FTB Chunks has no force loading or its own minimap.
- **New:** The title screen shows a random panorama of the pack at each start [one picture]; Nether and End ones after the first visit.
- **Changed:** The Food Dictionary lists no removed foods, and has a Custom sort in JEI's order.
- **Changed:** The Creative Energy block is back in the creative menu and in JEI.
- **Changed:** JEI lists every level of the Stockpile and Recovery books [the highest].
- **Changed:** Xaero's maps no longer blend biome colors, which costs less time per frame.

## Bleed Out and Revive <!-- icon: minecraft:totem_of_undying -->

- **Removed:** Bleeding out and reviving (NumaRevive) is disabled until it is integrated.

## Tooltips, Seasonings and Distant Terrain <!-- icon: minecraft:spyglass -->

- **Changed:** Tooltips, cans, cold, seasonings, textures and distant terrain:
  - Every food with an effect lists it in its tooltip, vanilla's and other mods' too.
  - Cans that cure effects can be eaten at full hunger.
  - Chilly, cold and freezing lower damage from attacks, explosions, fire, lava, impacts and cactus only.
  - Armor points from effects show as frost icons on the armor bar.
  - Distant Horizons draws nothing in the Nether. In the End it draws 96 chunks with purple fog at the edge, and servers send the End terrain they have stored.
  - Ghost Pepper, Ice, Chorus Sauce, Glowing Sauce, Blazing Sauce and Relish season nothing; the Ghost Pepper Popcorn Box has no recipe.
  - Grilled, cumin, pepper, chili, honey mustard, buffalo and barbeque have their own seasoned icons; seasoning icons sit at the top left.
  - New textures for the echo tools, potion buckets, heat-treated glass, the Liquid Diet Log and End's Delight dishes.
  - Shulker Omelette and its mixture are removed.
  - JEI lists the Milk fluid [missing].
  - Cave vines in newly explored caves dropped glow berries when water first flowed.
