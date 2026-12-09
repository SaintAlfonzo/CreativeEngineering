# Unreleased

## Copper and Iron Aging <!-- icon: create:fluid_pipe -->

- **Changed:** Looking at an aged or waxed copper block shows its stage and wax, and pipes keep both when wrenched or encased [they reset].
- **Changed:** Copper coin stacks no longer age [they aged like copper machines]. Aged and waxed copper items sit at the end of the JEI list [after Storage Delight].
- **Fixed:** Aged Fluid Pipes, Smart Fluid Pipes, Mechanical Pumps, Fluid Valves and Steam Engines showed black faces. Aged Item Drains had unframed sides. Aged and waxed copper items showed as plain copper in inventories, hands and item frames.

## Electricity <!-- icon: creativeengineering:pylon_lv -->

- **New:** Electric shocks have three levels by voltage, metal rows and pylons can be electrified, insulated metal blocks never conduct, and Faraday Gloves and armor protect from shocks.

## Yuushya Modelling <!-- icon: yuushya:showblock -->

- **Changed:** Yuushya Modelling updated to 2.4.1 [2.2.0]: Entity Block collision shapes, ambient occlusion, Fine Tune and Input modes; new Item Block, Text Block, Color Picker, History List and modeling primitives; old builds are kept.
- **New:** Text Block recipe: Paper, Ink Sac and Kelp make 8; it drops itself when broken (not when exploded).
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
  - Snow drifts and frozen corpses with cold equipment generate in snowy biomes.
  - From Minecraft 26.4: Frostbitten, Freezing, ice balls, icicles, snow and ice brick sets, ice crystals; crystals and crevasses in ice caves.
