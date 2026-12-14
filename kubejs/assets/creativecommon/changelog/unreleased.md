# Unreleased

## Item Physics <!-- icon: minecraft:lava_bucket -->

- **Changed:** Dropped items in fire and lava:
  - Items burn after a short time in fire instead of at once: wood after 1 s, drinks after 3 s, glass after 5 s; ash and dirty shards survive fire.
  - Drinks leave their empty container, splash and lingering potions burst, canned sodas pop, stews leave ash [vanished].
  - Glass in fire turns into dirty glass or breaks into shards, then into dirty shards; lava destroys glass, drinks and glass containers outright.
  - Tools below diamond salvage into their material by durability in fire; diamond tools survive fire and salvage into diamonds in lava.
  - Enchanted items survive fire and lava and rest on lava; items renamed in an anvil survive fire.
  - Gems and gem blocks survive lava and rest on it [burned]; overworld stone, metal blocks and masonry burn in lava [survived]; heavy blocks that survive lava sink a little, then rise and rest on the surface [sank].
  - Cactus, mobs and other damage no longer destroy dropped items; fire, lava, explosions, lightning and the void still do.
  - JEI's Burning tab shows what each item leaves behind.
- **Changed:** Glass in machines:
  - Furnaces and blast furnaces turn glass, panes and shards into 1 Dirty Shard [glass became Dirty Glass or Clear Shards].
  - Only the Clayworks Kiln makes Dirty Glass; Create fans that smoke items run every Kiln recipe.
  - Create fans that blast glass give about 3 Dirty Shards per block; Create washing cleans Dirty Glass, panes and shards [only Soap].
- **Changed:** Lava movement:
  - Players and mobs move through lava at a quarter of water speed [two fifths].
  - Lava Swimmer (was Lava Vision) lets you swim in lava as in water and grants fire and lava immunity.
  - Fire-immune mobs swim in lava like water; blazes, small magma cubes, warped toads, straddlers, stradpoles, soul vultures, crimson mosquitoes and warped moscos stand on it.
- **Removed:** Create: Dreams & Desires gilded rose tools and the excavation drill.
- **Changed:** Dropped items by material:
  - Ghast tears, phantom membranes, ectoplasm, souls, pixie dust, mana powder and string, life essence, phantom ink, ethereal saffron and warp dust rest on water and survive fire and lava.
  - Clouds rest on water and burn; bottled clouds act like water bottles.
  - About 350 more modded items have a material: paper, cloth and hats rest on water, metal parts and tools sink and survive fire, bottled fluids act like bottles [sank and burned, or followed their mod].
  - Placeholder, icon and dummy items and the Yuushya modelling templates are hidden from JEI.
  - Command blocks, barriers, debug items and creative-only items show in JEI only to creative-mode players, operators and players with cheats [shown to everyone].
  - Cold Sweat hide armor, waterskins and the thermometer and the Frostbitten sharp icicle have a material [sank and burned].
- **Fixed:** Dedicated servers failed to start with the pack's world physics mod.
- **Removed:** Dimensional Paintings and Witch Mobility; their items and brooms are gone from worlds.

## Copper and Iron Aging <!-- icon: create:fluid_pipe -->

- **Changed:** Copper aging:
  - Design n' Decor Copper Boilers, Copper Bolts, Copper Catwalks and Copper Floodlights age and take wax [stayed plain]; Decorative Copper Coins age as items and Decorative Copper Coinstacks as blocks.
  - Aged Create Deco copper lamps and the Design n' Decor Copper Light give 12, 8 and 4 fifteenths of their light when exposed, weathered and oxidized; waxed lamps keep their stage's light [full light at every stage].
  - Create's copper machines, pipes, ladder, bars, door, backtank, steam whistle, shingles and tiles use Create 6 art and models; Create Deco copper blocks use Create Deco 2.1.3 art; Design n' Decor copper blocks use Design n' Decor 2.2b art and models.
  - The copper ingot, Create's Copper Nugget and Crushed Raw Copper use Create 6 art.
  - Create's Copper Nugget is the only copper nugget [Immersive Engineering and Everything Copper had their own].
  - Looking at an aged or waxed copper block shows its stage and wax, and pipes keep both when wrenched or encased [they reset].
  - Aged and waxed copper items sit at the end of the JEI list [after Storage Delight].
- **Fixed:** Aged Fluid Pipes, Smart Fluid Pipes, Mechanical Pumps, Fluid Valves and Steam Engines showed black faces. Aged Item Drains had unframed sides. Aged and waxed copper items showed as plain copper in inventories, hands and item frames. Open aged Copper Doors showed plain copper panels.

## Electricity <!-- icon: creativeengineering:pylon_lv -->

- **New:** Electric shocks have three levels by voltage; metal rows and pylons can be electrified, insulated blocks never conduct, and Faraday Gloves, Faraday armor and Dragon Loot armor protect from shocks.
  - Live wires, and tools swung at live rows, can hold mobs and players for up to 4 seconds (10 %, 25 %, 50 % by voltage). Jump, crouch or switch items to break free; Faraday boots, boots with leggings, or the full set stop it. A full hold ends in a throw and 3 seconds of immunity.
  - Fishing lines, leads, grappling lines and crossbow bolts that touch live wires stick, break or burn out.
  - Shock damage and push follow the energy held, open doors cut a row, electric deaths have their own messages, and pylons place sideways and carry 8 blocks (up to 64) without loss.

## Yuushya Modelling <!-- icon: yuushya:showblock -->

- **Changed:** Yuushya Modelling updated to 2.4.1 [2.2.0]: Entity Block collision shapes, ambient occlusion, Fine Tune and Input modes; new Item Block, Text Block, Color Picker, History List and modeling primitives; old builds are kept.
- **New:** Text Block recipe: Paper, Ink Sac and Kelp make 8; it drops itself when broken (not when exploded).
- **Changed:** Any modeling primitive cuts into any other in the Stonecutter [only Cube (Full Block) could be cut].
- **Fixed:** Yuushya screens:
  - Hidden Text Block layers are hidden on the block and the item [stayed visible].
  - A hex color field sits under the color picker [was missing]; picking a color with nothing selected styles the next typed text [ignored].
  - Removing an Item Block layer right after editing keeps it removed [came back].
  - The collision button fits all five labels.

## Weeds <!-- icon: minecraft:fern -->

- **Changed:** Right-clicking Weeds at any age with an empty hand or a hoe harvests them and removes the weed; Create Mechanical Harvesters take Weeds at any age and leave air [they regrew from age 0].

## Hops <!-- icon: hearthandharvest:hops -->

- **Changed:** Organic Mash on a Hops Vine grows it 3 ages, up to age 3, and uses one Organic Mash [1 age].

## Salt <!-- icon: salt:raw_rock_salt_block -->

- **Fixed:** Salt patches placed as a feature keep their Raw Rock Salt Blocks [became salt licks]; a Rock Salt Block placed by hand still becomes a lick.

## Dyeing <!-- icon: minecraft:red_dye -->

- **Fixed:** Soap no longer changes Botania mystical flowers placed in the world [turned them white].

## Flowers <!-- icon: minecraft:poppy -->

- **Fixed:** Bone meal on a grown flower bush no longer drops a copy of the bush [dropped one each time]; loose flowers still drop a copy.

## TNT <!-- icon: minecraft:tnt -->

- **Changed:** TNT shrapnel hurts the player who lit the TNT [it passed through them].

## Meteorites <!-- icon: minecraft:sandstone -->

- **Changed:** Desert pyramids struck by a meteorite generate more often [AE2's skip chance also applied to them]; meteorites outside pyramids are unchanged.

## Boats <!-- icon: minecraft:oak_boat -->

- **Removed:** Ice Boat Nerf: boats on plain ground slide as in vanilla again [0.45 friction everywhere]; on ice, blue ice is fastest.

## Temperature and Snow <!-- icon: minecraft:snowball -->

- **New:** Body temperature (Cold Sweat added) from biome, season, weather, time, height, caves, water, heat and cold blocks, clothing and food.
  - Scale 0 to 100, shown as -50 to +50; seven levels, Freezing to Burning, with effects and damage that can kill outside Peaceful. New players get 1 hour without damage.
  - Warm and cool clothing, Warmed, Chilled and Spicy food, Hearth fuel values, Thermometer readout.
  - Animals, villagers, undead, Nether mobs, slimes and creepers react to temperature.
  - Covered water freezes slowly and thaws; frozen ocean patches freeze at a quarter of the normal rate.
  - Soul fire cools what it burns, down to warm; glass next to heat turns dirty; heat-treated glass resists it; Brewin' and Chewin' kegs use the new scale.
  - Deep snow: storms pile up to about 32 layers [8], depth slows you, falling in and climbing out take time, unprotected players freeze; 8 layers stay snow layers that look and read like a snow block [became a snow block]; layers can sit on ice.
  - Snowy fences, walls and gates hold 1 to 8 snow layers around the base, snowy slabs 1 to 4 on top. A shovel mines the snow; other tools break the block at 1 to 4 layers and the snow at 5 to 8.
  - Clothing has insulation kinds; the Sewing Table adds and removes insulation in an anvil-like menu, with a JEI tab.
  - Temperature icons sit between the health and food bars; the Thermometer shows a gauge.
  - Pillagers, illagers and witches in cold biomes wear cold-weather gear. Witch hats: Apprentice 10 %, Gold, Amethyst and Diamond 25 % less magic damage, +2 armor.
  - Icicles are weapons: 3.5 attack damage, 2 attack speed, with durability; Sharp Icicle is merged into them.
  - Cold structure chests hold cold-weather clothing; hot ones hold warm-weather clothing and sun hats.
  - Snow drifts and frozen corpses with cold equipment generate in snowy biomes.
  - Rain and snow follow one rule: the biome's season and the time of day decide, with a 3-day blend at season borders (night snow, day rain) and a day-to-night swing; fixed height snowlines (temperate 320, cold 192, frozen everywhere) [a snow line near y80]; height never decides snow; falling snow reaches down pits to y16; blizzards only in winter where snow is seasonal; frozen biomes snow even without declared precipitation.
  - Heat levels no longer slow you; Burning lets you sprint. Sticky fluids (honey, slime, chocolate, milk) slow you on the ground and drip their own color.
  - Leather is chilly-weather clothing; aprons and simple hats are comfortable equipment. Sun hats suit hot places; Warmed and Chilled replace Warmth and Frigidness.
  - Snowballs, ice balls, icicles and stray arrows cool what they hit; ice caves have a thick packed ice lining and crystals; rare ice forms only in ice caves [also in freezing water].
  - Temperature effect icons use the new seven-level art.
  - From Minecraft 26.4: Frostbitten, the Frost effect, ice balls, icicles, snow and ice brick sets, ice crystals; crystals and crevasses in ice caves.

## Test Fixes <!-- icon: minecraft:iron_boots -->

- **Fixed:** Corrections from the 2026-12 test rounds:
  - Insulated blocks, bars, doors, trapdoors, fences and fence gates walk at rubber speed (0.88x). Pylons walk at metal speed (1.25x); a sideways low or medium voltage pylon with rubber on its top face walks at rubber speed. The Power Grid low voltage button walks at 1.00x.
  - Villagers in cold biomes wear an armor helmet (leather or goat fur) in 20 % of dressed heads, otherwise a hat or hood [no helmets].
  - A frozen corpse rises once only its worn armor and held items are left; the risen mob wears and holds exactly those, drops them on death and never despawns.
  - Cod, salmon and tropical fish show no temperature effect in unheated water anywhere [a cod from a frozen ocean read hot everywhere].
  - Mining Immersive Weathering thin ice leaves water only beside 2 open water sources, otherwise air [a second water source stayed].
  - Snowfall covers fences, fence gates, slabs and stairs.
  - Mobs sunk in snow stop climbing out when mob climbing is off.
  - Ghasts no longer drop tentacles. Instant Damage plus Collapsing takes 6 health [9].
  - Lone villagers spawn naturally [never]. Tree-top crow nests generate in about 1 in 8 forest chunks [1 in 16]. Myrtrees rubber trees no longer generate in the 23 biomes that still had them.
  - Snow drifts no longer form walls taller than a block or sit on permafrost in shallow piles.

## Food and Farming Fixes <!-- icon: minecraft:cooked_beef -->

- **Fixed:** Food, farming and cooking corrections:
  - A stack of waffles gives one waffle per click [took the whole stack].
  - Cheese molds show the Placeable tooltip line.
  - Tempting and Pungent auras draw mobs to players holding the effect [missed some].
  - Campfires no longer burn their own cooked output.
  - Canned sushi (rice rolls) is removed; sushi cannot be canned.
  - Ghast tentacles and their recipes are removed from Hostile Delight; Hostile Delight items have new names.
  - Seasoned food shows the overlay of the last seasoning added; a setting switches it to the first. Six flavors use the salt overlay.
  - An empty hand takes back a placed Display Delight dish. Crouch-click picks up any placed dish even with a full hand, a full feast, a full cake or pie, placed piles, coaster drinks and unripe cheese wheels.
  - A lone grape stem takes seeds, and planted grapes grow leaves. The last grape juice returns its bottle.
  - Kegs read heat and cold blocks with body temperature on.
  - Dyed camera bags wash in a water cauldron.
  - The manasteel hoe tills 3x3 [4x4].
  - The golden goose egg skips a torch, flower or rail cell.
  - Quark cut vines stay on walls.
  - Terralith crystal caves, desert caves, ice caves and mountain steppe get wild crops.
