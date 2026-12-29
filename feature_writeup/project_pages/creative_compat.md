# Creative Compat

**Makes the blocks, items and mods of a large Forge 1.19.2 pack behave like one game.** Creative Compat changes how the world reacts to the player: every block has a walking speed, plants and snow can be walked through, heat and salt melt ice and snow, and dropped items float, sink or burn by what they are made of. On top of that it fixes and joins up about 50 third-party mods, from Quark, Supplementaries, Create and Alex's Mobs to JEI, WTHIT and Corpse. Each mod's changes only switch on when that mod is installed. Needs Creative Common.

***

## Mods that require Creative Compat

*   **Creative Engineering**: machines and engineering
*   **Creative Delight**: food, cooking and Farmer's Delight addons
*   **Creative Brewing**: brewing, alcohol and potions
*   **Creative Equipment**: armor, tools and gear
*   **Creative Magic**: magic mod integration
*   **Creative Loot**: loot, drops and trades
*   **Creative Worldgen**: world generation and wildlife
*   **Creative Atmosphere**: seasons and time
*   **Creative Flesh**: flesh and visceral mod integration

***

A line that names a mod in brackets only switches on when that mod is installed. A bracket with a version range means the change alters that mod's code: with any other version it is turned off and one warning is logged, so an update to that mod never crashes the game. A bracket with only a mod name works with any version. Lines without a bracket need no other mod.

Settings are in `config/creativecompat-common.toml`. Changes to vanilla behavior each have an on/off key in its `[mixins]` section (read at game start, so restart after changing one) or a section of their own, and are on by default.

***

## <u><strong>AI disclosure</strong></u>

This mod is built with AI. Claude (Anthropic), run through Claude Code, writes most of the code, data and documentation under the author's direction; the author sets the design, makes the decisions and tests in game. Textures are not AI-generated: they are human-made art, or recolors of it.

***

## At a glance

*   **Walking and movement:** every block has a surface tier that sets your walking speed; crops, vines, webs, snow and leaf piles can be walked through and slow you down; soft blocks sink you in slightly.
*   **Melting, fire and dropped items:** fire, lava, magma and salt melt ice and snow; dropped items float, sink or burn by material; TNT throws shrapnel.
*   **Storage, crafting and furniture:** sacks and jars that act like bundles and tanks, recipe choice in more crafting grids, safer sorting and trash, two flower pots in one block, and planters that take more plants.
*   **Animals, villagers and corpses:** squid flee whales, cats join their owner's fights, iron golem farms get a cooldown, monster boxes become vaults and corpses decay.
*   **World, maps and portals:** biome-colored moss, vine shearing, Distant Horizons in the Nether, and Immersive Portals mirrors and fog.
*   **Interface:** more JEI recipe pages, more WTHIT lines, and tooltip and screen fixes.

***

## <u><strong>Walking and movement</strong></u>

Every block belongs to a surface tier, and the tier decides how fast you walk on it: roads and metal are fast, sand, snow and mud are slow. Plants, webs and thin layers are not solid walls or floors but something you wade through, slowing you and softening falls. With BlockRunner the speeds apply; without it, the tiers still drive sinking, layers and pass-through.

<!-- screenshot CMP4: player sunk in deep snow, a rabbit standing on top, third person -->

### Walking speed by surface

<div class="spoiler"><ul><li><strong>Surface tiers (BlockRunner 4.2.2 to 4.2.x):</strong> Asphalt 1.5 times walking speed, concrete 1.4, grating 1.3, metal, ice, cut stone and bricks 1.25, trodden paths 1.15, wood 1.1, smooth rock 1.05, plain blocks 1.0, rough ground 0.92, soft blocks 0.88, sand, dust and confectionery 0.85, farmland 0.8, leaves 0.78, snow 0.75, sticky blocks 0.65, mud and sponges 0.6, slime and honey blocks 0.45. The tiers are block tags the jar fills itself, so any mod's blocks can be sorted. The server's speeds are sent to players. Section: <code>[surface.speed]</code> (0.05 to 4.0).<br><!-- screenshot CMP11: WTHIT Run Speed line on an asphalt or concrete block --></li><li><strong>Steady field of view:</strong> Client side. The field of view no longer widens or narrows with surface speed. Switch: <code>[mixins] passFov</code>.</li><li><strong>Sticky pistons:</strong> A sticky piston only slows you while its sticky face points up. Key: <code>[surface.sticky] faceUpOnly</code>.</li><li><strong>Framed and copycat blocks (Framed Blocks 6.8.6 to 6.8.x, Copycats+ 2.2.2 to 2.2.x):</strong> They walk and sink like the block they copy (the one inserted most recently in a two-material block), and BlockRunner's tooltip line shows that speed. Key: <code>[surface.camouflage] copyCamo</code>.</li></ul></div>

### Walking through plants and webs

<div class="spoiler"><ul><li><strong>Walking through:</strong> Crops, wild crops, vines, tall plants, sugar cane, ropes, cobwebs, berry bushes, grass, snow layers and leaf piles slow you down and soften falls as you move through them. Each tier has its own walk and fall factors, a rule for neighboring blocks, and whether items and projectiles pass. Spectators and players who fly, glide or swim are never slowed, and Depth Strider passes unslowed. Switch: <code>[surface.passthrough] enabled</code>; tiers in <code>[surface.passthrough.&lt;tier&gt;]</code>.</li><li><strong>Cobwebs:</strong> Webs hold arrows, fireworks and items. A thrown projectile that stalls in a web for 3 ticks breaks. A web you are surrounded by can be climbed. Arrows stuck in blocks or webs last 12000 ticks (at most 128 per chunk).</li><li><strong>Webs and thrown weapons (Botania 440.2 to 440.x, Quark 3.4-418 to 3.4.x):</strong> Thorn chakrams and pickarangs catch in cobwebs and wait there until picked up by touch or the web breaks. A Quark torch arrow hanging in a web comes back as a torch arrow.</li></ul></div>

### Snow and leaf layers

<div class="spoiler"><ul><li><strong>Snow layers:</strong> Layers 1 to 7 have no collision: you sink in and slow down, up to 0.4 times speed at 7 layers, and fall slowly through them. Players in leather boots and small mobs (or the entity tag <code>#creativeatmosphere:snow_layer_light</code>) stand on top. Jumps are weaker from 6 layers, mobs climb out when they walk into a block, and a placed block replaces up to 3 layers. Eight layers become a snow block. Section: <code>[surface.passthrough.layers]</code>.<br><!-- screenshot CMP12: a player sunk in 5 snow layers beside a leather-booted player standing on top --></li><li><strong>Falling layers:</strong> Snow, salt (Vintage Delight), bamboo leaves (Twigs), sawdust (Immersive Engineering) and fodder (Supplementaries) layers fall like sand and stack when the block below is gone (tag <code>#creativeatmosphere:falling_layers</code>). With Snow! Real Magic, snow falls by that mod's rule instead. Key: <code>layersFall</code>.</li><li><strong>Leaf piles (Immersive Weathering 1.2.10 to 1.2.x):</strong> Leaf piles, azalea flower piles included, are walked through at every height, slowing to 0.6 times at full height. Jumps are weaker from 5 layers, and mobs do not path through piles of 6 or more. Leaves draw their inside faces, and tall piles can use a taller texture (client).</li><li><strong>Leaf pile thorns (Immersive Weathering 1.2.10 to 1.2.x):</strong> Moving through a pile of 6 or more layers at walking speed, or sprinting through a lower one, can prick for half a heart: 25% per second, a quarter less for each armor piece worn; full armor never pricks.</li><li><strong>Bamboo leaves (Twigs 3.0.1 to 3.0.x):</strong> Grown bamboo drops Twigs bamboo leaves beside it, piling up to 4 layers; the 5th to 8th layers make a full Bamboo Leaves block. They are walked through like leaf piles.</li><li><strong>Sand, ash and sawdust layers (Immersive Weathering, Supplementaries 2.4.20 to 2.4.x, Immersive Engineering 9.2.4 to 9.2.x):</strong> Sand, red sand, ash and sawdust layers are stood on at their visible top, are never replaced by a placed block, and take full fall damage [was 0.3 times]. A 9th sand layer turns into the full block.</li><li><strong>Dust:</strong> Dusty blocks (tag <code>#creativeatmosphere:dust_particles</code>) puff dust when walked on and burst on landing (client). Key: <code>[surface.passthrough.layers] dustParticles</code>.</li></ul></div>

### Sinking, sliding and boats

<div class="spoiler"><ul><li><strong>Sinking:</strong> Entities standing on full soft, dusty, spongy or very sticky blocks are drawn 2 pixels lower, and so is the camera, like soul sand. Only the picture changes; hitboxes and movement do not. Key: <code>[surface.sinking] depthPixels</code> (0 to 8, client); switches <code>[mixins] cameraSink</code>, <code>entitySinkRender</code>.<br><!-- screenshot CMP13: a mob and the camera sunk into a wool or mud floor --></li><li><strong>Wall slide:</strong> Blocks in <code>#creativeatmosphere:wall_slide</code> slow your fall along them like honey, with no fall damage. Filled with Alex's Mobs' banana slug slime block and Creative Flesh's porous flesh.</li><li><strong>Boat friction:</strong> Ice is more slippery for boats only (blue ice 0.98, packed ice 0.96, ice 0.94); players and other entities keep the block's own slipperiness. Section: <code>[boat_friction]</code>; switch <code>[mixins] boatIceFriction</code>.</li></ul></div>

### Speed effects and low gravity

<div class="spoiler"><ul><li><strong>Low gravity for everything that falls (Create: Gravity 1.2.0 to 1.2.x):</strong> Wherever Create: Gravity lowers gravity, the same pull applies to dropped items, falling blocks, lit TNT, minecarts, experience orbs, fishing bobbers, arrows, tridents, thrown items, llama spit, Shulker bullets and boats out of water. Server and client work it out alike, so no extra traffic is sent. Modded entities with their own gravity code are not affected. Only dimensions in Creative Common's <code>[perf] gravityDimensions</code> are checked (default the End).</li><li><strong>Low gravity from the first tick (Create: Gravity 1.2.0 to 1.2.x):</strong> On a dedicated server low gravity works from server start, not only after a <code>/reload</code>.</li><li><strong>With ItemPhysic (Create: Gravity 1.2.0 to 1.2.x, ItemPhysic 1.6.7 to 1.6.x):</strong> Dropped items take ItemPhysic's fall pull scaled by the same low gravity.</li><li><strong>Air supply (Create: Gravity with Create):</strong> Every backtank Create accepts as an air source and the two Create Goggles diving helmets count for Create: Gravity's low-oxygen biomes.</li><li><strong>Fleet-Footed per player (Alex's Mobs 1.21.1 to 1.21.x):</strong> Fleet-Footed's sprint-jump speed kept its countdown in one field shared by everyone with the effect, so one player kept it on for all. The countdown is now per entity.</li><li><strong>Fleet-Footed field of view (Alex's Mobs 1.21.1 to 1.21.x):</strong> Client side. Only a share of the field-of-view widening from Fleet-Footed's speed is kept. Key: <code>[fleet_footed] fov</code> (0.25; 1.0 unchanged, 0.0 none).</li></ul></div>

***

## <u><strong>Melting, fire and dropped items</strong></u>

Heat melts ice and snow: fire, torches, lanterns and glowstone work at short range, lava and magma further, and salt only on contact. Snow melts one layer at a time and ice turns to water. Fire also decides what happens to dropped items: with ItemPhysic, each item floats or sinks and burns or survives by what it is made of.

<!-- screenshot CMP5: a bare melted circle in snow layers around a magma block -->

### Melting

<div class="spoiler"><ul><li><strong>Heat sources:</strong> Fire, torches, lanterns and glowstone melt ice and snow within 3 blocks, lava within 4, magma within 3 (and snow within 2 at once). Snow melts one layer at a time; ice becomes water (air in the Nether); packed ice becomes ice and cryosol becomes dirt, slowly; blue ice and permafrost melt only by touching lava. No snow forms and no water freezes within 3 blocks of magma. Vanilla's light melting is off. Section: <code>[melting]</code>; switches <code>[mixins] meltingBlockState</code>, <code>vanillaLightMelt</code>.<br><!-- screenshot CMP18: a torch beside snow layers and ice mid-melt --></li><li><strong>Salt (The Salt, Vintage Delight, Hearth and Harvest):</strong> Salt blocks and salt licks melt the 6 blocks touching them: 1, 2 or 3 snow layers per melt (55%, 35% and 10%). Blocks salt can melt say "Saltable" in their tooltip, and salt items "Usable on ice and snow". With Creative Delight, using a salt item on snow removes 4 layers.</li><li><strong>Hot places:</strong> Ice and snow melt on their own in the Nether, and snow, snow blocks and powder snow placed there vanish at once. With Creative Atmosphere, hot biomes (arid, dry and tropical season types) melt them too. Switch: <code>[mixins] biomeMelt</code>.</li><li><strong>No fire in the End:</strong> Ordinary fire cannot be placed in the End (flint and steel, fire charges, lava, End crystals, commands), and fire already there goes out. Soul fire is not affected. In the End every heat source only melts the blocks touching it. Keys: <code>[melting] endNoFire</code>, <code>endContactOnly</code>; switch <code>[mixins] endFire</code>.</li><li><strong>Frozen blocks of other mods (Immersive Weathering, Architect's Palette, Rare Ice):</strong> Snowy and frosty blocks melt by the same rules into their plain versions (snowy stone into stone, frosty glass into glass). Rare Ice's own light melting follows <code>[melting]</code>, and items cannot be put into Rare Ice by hand.</li></ul></div>

### Snow! Real Magic

<div class="spoiler"><ul><li><strong>Melting snowy blocks (Snow! Real Magic 6.5.4 to 6.5.x):</strong> Snowy plants, fences, gates, walls, slabs and stairs melt from heat and salt back into the block under the snow, a plant one layer at a time. With Immersive Weathering, rain that melts the snow leaves the plant. Magma stops snow falling near it, and the mod's own ice melting is off.<br><!-- screenshot CMP6: snowy oak stairs, fence and poppy, with WTHIT on the stairs --></li><li><strong>Walking and grass (Snow! Real Magic 6.5.4 to 6.5.x):</strong> Snowy plants are walked through like snow layers, a snowy berry bush slows like a berry bush, and snow-topped stairs, slabs, fences and walls keep the walking speed of the block under the snow. Grass under snow does not spread.</li><li><strong>Scooping and looks (Snow! Real Magic 6.5.4 to 6.5.x):</strong> A shovel takes 2 layers and drops 2 snowballs; sneaking with an empty hand takes 1. A plain empty-hand click hides the snowy look until new snow falls or is placed. Snow drips down the open sides of the block under it, and WTHIT names snowy blocks (Snowy Oak Stairs).</li><li><strong>Blizzards (Snow! Real Magic 6.5.4 to 6.5.x):</strong> In new worlds, thunderstorms in snowy places drop clumps of 1 or 2 layers. Falling snow that lands in water freezes it 1 time in 5.</li></ul></div>

### Dropped items (ItemPhysic)

<div class="spoiler"><ul><li><strong>What floats and what burns (ItemPhysic 1.6.7 to 1.6.x):</strong> Dropped items are sorted into material tags (<code>#creativeatmosphere:physics/family/...</code>). Wood, food, plants, fiber, light powders, ice and packed blocks float. Metal, machines, stone, earth, crystals, containers and powders survive fire. Nether wood and refractory materials also survive lava. Items in no family sink and burn. Pack tags can change any of it.</li><li><strong>Resting on water, lava and snow (ItemPhysic 1.6.7 to 1.6.x):</strong> Leaves, flowers, seeds, wool, paper, feathers, dyes and other light items rest on the water surface; other floating items dip once and rest just below it. Items that survive lava rest on top of it. Light items also rest on snow and other layers. Section: <code>[item_physics]</code>.</li><li><strong>Burn results (ItemPhysic 1.6.7 to 1.6.x):</strong> Wooden items leave ash 1 time in 4 (Supplementaries); glass leaves dirty glass and shards leave dirty shards (Quark); TNT, gunpowder and modded explosives blow up without breaking blocks, and these blasts hurt players on Peaceful too. Allurement curses stay on dropped items.</li><li><strong>Campfires:</strong> Items dropped onto a lit campfire burn, with the same results.</li></ul></div>

### Explosions and glass

<div class="spoiler"><ul><li><strong>TNT shrapnel:</strong> A primed or burning TNT flings out 24 iron nugget projectiles that deal 3 damage to living things within 12 blocks; at most 32 fly at once nearby. Section: <code>[shrapnel]</code>.<br><!-- screenshot CMP17: a TNT burst with shrapnel nuggets in flight --></li><li><strong>Glass shards (Quark):</strong> Every glass block and pane in the glass tags, modded ones included (framed glass and glass that drops itself excepted), breaks into 1 to 3 shards (panes 1 to 2) of its color without Silk Touch. Quark's own glass drops are unchanged, and tinted glass drops a dirty shard instead of itself.</li></ul></div>

***

## <u><strong>Storage, crafting and furniture</strong></u>

Containers from different mods work the same way: sacks behave like bundles, jars hold mixed items and fluids from pipes, and modded crafting grids get recipe choice. Flower pots, planters and furniture take more plants and hold more items.

<!-- screenshot CMP3: two flower pots in one block, a poppy and a blue orchid -->

### Sacks and jars

<div class="spoiler"><ul><li><strong>Sacks like bundles (Supplementaries 2.4.20 to 2.4.x):</strong> In inventory screens, right-click a filled sack with an empty cursor to take out its first stack, and scroll over it to rotate its contents.</li><li><strong>Sack pick-up (Supplementaries; Supplementaries Squared for dyed sacks):</strong> Sneak and right-click a placed sack with an empty hand to pick it up with its contents, as with a placed Sophisticated Backpack. Claims and spawn protection are respected.</li><li><strong>Jars (Supplementaries 2.4.20 to 2.4.x):</strong> Jars hold one item per layer (12), show their contents in WTHIT and tooltips, and mix items of one jar family (Creative Delight registers its families; without one, a jar holds one kind of item).</li><li><strong>Jars and goblets on pipes (Supplementaries):</strong> Create pumps and other Forge fluid pipes fill and drain jars and goblets; 1 bottle is 250 mB.<br><!-- screenshot CMP14: a Create pump filling a Supplementaries jar --></li><li><strong>Dyeing keeps contents (Supplementaries 2.4.20 to 2.4.x):</strong> The dye-blocks tweak no longer dyes blocks that hold data (sacks, shulker boxes, banners, beds, signs) in the world, so it cannot delete their contents; the click does the block's own action instead.</li></ul></div>

### Crafting, sorting and trash

<div class="spoiler"><ul><li><strong>Recipe choice (Polymorph 0.46.6 to 0.46.x):</strong> Recipe choice works in Sophisticated Backpacks' crafting upgrades (Sophisticated Core 0.6.4 to 0.6.x), Immersive Engineering's Engineer's Crafting Table and Pretty Pipes' Crafting Terminal (1.13.6 to 1.13.x).</li><li><strong>Safe sorting (Quark 3.4-418 to 3.4.x):</strong> Sorting no longer loses items from oversized stacks.</li><li><strong>Trash slot (TrashSlot 12.1.0 to 12.1.x):</strong> Client side. The trash slot can be turned on or off per screen, and each Sophisticated Backpacks tier remembers its own position. Section: <code>[trash_slot]</code>.</li><li><strong>Trash can screen (Trash Cans 1.0.18 to 1.0.x):</strong> Right-clicking the Item Trash Can opens a 27-slot screen whose contents are deleted when it closes; sneak and right-click with an empty hand for the filter.<br><!-- screenshot CMP8: the Item Trash Can screen with items inside --></li><li><strong>Vein mine undo (Ore Excavation 1.11.166 to 1.11.x):</strong> <code>/undo_excavation</code> has a 5 second cooldown and refuses when the vein mine broke ores, storage blocks, budding blocks, spawners, ancient debris or blocks with inventories. Section: <code>[vein_undo]</code>.</li></ul></div>

### Flower pots and planters

<div class="spoiler"><ul><li><strong>Two flower pots in one block:</strong> Use a flower pot on a placed vanilla-style flower pot (without sneaking) to stack a second, taller pot in the same block. Each takes its own plant, picked by the half you click, and the block breaks back into two pots and their plants.</li><li><strong>Pottable tooltip:</strong> Items a flower pot accepts say "Pottable" in their tooltip (client).</li><li><strong>Framed flower pots (Framed Blocks 6.8.6 to 6.8.x):</strong> A Framed Flower Pot takes a plant before it has a frame.</li><li><strong>Flower boxes and planters (Supplementaries, Another Furniture):</strong> Flower boxes take more plants, such as glow berries and glow lichen. Another Furniture's planter takes vanilla crops and plants (not azalea, melons, pumpkins or moss) and draws them (client).</li><li><strong>Botanist workbench (Beautify 1.4.3 to 1.4.x):</strong> Takes any plant a flower pot takes. Workbenches placed by structures start with a flower.</li><li><strong>Silt pots (Twigs):</strong> A silt pot filled with Rooted Dirt takes every plant.</li><li><strong>Botany Pots (Botany Pots 9.0.44 to 9.0.x):</strong> 39 added crops, most for plants from Creative Delight and Creative Brewing members. Nether and End plants only grow in their own dimension.</li></ul></div>

### Furniture and decoration

<div class="spoiler"><ul><li><strong>Nightstands (Handcrafted 2.0.6 to 2.0.x):</strong> Nightstands, Every Compat ones included, hold 27 slots, opened by hand like a chest and dropped when broken. Hoppers and pipes cannot reach them.</li><li><strong>Painting variants (Immersive Paintings 0.6.7 to 0.6.x):</strong> Every painting of the installed mods is offered, built at load from their own art; old painting ids are kept. Section: <code>[paintings]</code>.</li><li><strong>Banner patterns (Bedspreads, Customizable Elytra):</strong> Their banner patterns are built at load from the installed jars (client).</li><li><strong>Wind vane crash (Supplementaries 2.4.20 with Breezy 1.0.8):</strong> Fixed.</li></ul></div>

### Create

<div class="spoiler"><ul><li><strong>Config screen (Create 0.5.1):</strong> Create's config screen edits text settings in a text field, so any mod's text settings (Creative Common's and this jar's included) can be edited in game.</li><li><strong>Monster boxes (Create 0.5.1 with Quark):</strong> Drills and saws skip Quark monster boxes used as vaults.</li><li><strong>Jetpack tooltip (Create: Dreams &amp; Desires 1.2c):</strong> A tooltip crash fixed, which also removes a 6 to 18 second freeze on the first inventory open.</li><li><strong>Spout Gun (Create: Misc and Things):</strong> The water Spout Gun soaks the farmland it hits, including farmland under a crop.</li></ul></div>

***

## <u><strong>Animals, villagers and corpses</strong></u>

Mobs from different mods react to each other, villages resist iron golem farms, and what a player leaves behind on death decays over time.

<!-- screenshot CMP9: a giant squid grabbing a cachalot whale in deep water -->

### Animals

<div class="spoiler"><ul><li><strong>Squid flee whales (Alex's Mobs):</strong> Squid and glow squid swim away from any cachalot whale within 16 blocks until it is 24 blocks off. Orcas are not fled.</li><li><strong>Giant squid fight whales (Alex's Mobs 1.21.1 to 1.21.x):</strong> Giant squid no longer flee whales from 50 blocks away; they attack a whale within 12 blocks or one that hurt them and grab it. Whales still hunt squid as before.</li><li><strong>Feather on a Stick (Domestication Innovation 1.6.1 to 1.6.x):</strong> The Feather on a Stick hooks hostile mobs (neutral and passive mobs and players are off by default). A player's tamed cats nearby attack the hooked mob, and a cat that hits it gets Strength, Resistance and Regeneration III for 10 seconds. Sitting cats stay out. Section: <code>[cats]</code>.</li><li><strong>Cozy cats (Cozy's Improved Cats 2.1.0 to 2.1.x):</strong> Leftover gender lines are hidden from the collar tooltip and stats. With Domestication Innovation, Cozy's modes replace its follow, wander and stay click. With Creative Delight, which merges Cozy's ancient fish into vanilla fish, the guide text is rewritten and its two fisherman trades are removed.</li></ul></div>

### Villages, golems and monster boxes

<div class="spoiler"><ul><li><strong>Iron golem farm cooldown:</strong> When 5 iron golems die around one village bell within 10 minutes, that village summons no golems for 1 in-game day. Golems built by players neither count nor are affected. Section: <code>[golems]</code>.</li><li><strong>Monster boxes as vaults (Quark 3.4-418 to 3.4.x):</strong> A monster box stays after its wave and gives one reward (raw ores, coal, heads, music discs, horse armor and more), then waits 1 hour before its next wave. It breaks only while sneaking. Section: <code>[monster_box]</code>.</li><li><strong>Villagers (MCA Reborn 7.5.20 to 7.5.x):</strong> Villagers avoid deep leaf piles when pathing. The comb gains eye color (11) and eye shape (2) controls on its hairstyle page, for the player and a combed villager, at the cost of one comb use.</li><li><strong>Villager sleep (Room For Two):</strong> Villager sleeping checks are cached, for less server time.</li></ul></div>

### Corpses

<div class="spoiler"><ul><li><strong>Corpse decay (Corpse 1.0.17 to 1.0.x):</strong> Corpses decay by world time, also while unloaded: a corpse holding items becomes a skeleton after 7 days (1 day in the Nether, then a wither skeleton a day later); an emptied one becomes a skeleton after 30 seconds and is gone after 5 minutes. In the End a corpse holding items never decays. Skeletons sink in water and lava. Section: <code>[corpses]</code>.</li><li><strong>Corpse model (Corpse 1.0.17 to 1.0.x):</strong> The body only wears the gear still inside it, and skeletons wear curios, cosmetic armor and Customizable Elytra wings.</li><li><strong>Corpse screen (Corpse 1.0.17 to 1.0.x with Curios 5.1.6 to 5.1.x):</strong> Curios get their own slots on the corpse screen (up to 24), and Transfer Items returns them to their slots. With Cosmetic Armor Reworked and Cosmetic Armor x Corpse Compat, 4 cosmetic armor slots too. A corpse with an empty main inventory still opens while it holds curios or cosmetics.<br><!-- screenshot CMP1: the corpse screen with its cosmetic row and curio column --></li><li><strong>Hats (Simple Hats 0.3.2 to 0.3.x with Creative Equipment):</strong> Masks, the chalk stick and the smoking pipe can go in Creative Equipment's Curios face slot, and the Falconry Glove in its hands slot.</li></ul></div>

***

## <u><strong>World, maps and portals</strong></u>

Small changes to how the world looks and reacts, and fixes for mods that draw distant terrain, maps and portals.

### Blocks and plants

<div class="spoiler"><ul><li><strong>Moss color:</strong> Moss blocks and moss carpet take the biome's grass color (client). Section: <code>[moss]</code>.<br><!-- screenshot CMP7: the same moss patch in a badlands and a swamp biome, side by side --></li><li><strong>Vine shearing:</strong> Shears on the tip of a weeping, twisting or cave vine or kelp stop it growing, as in 1.20; modded vines (Floral Enchantment, Botania) too, with a trimmed look. Section: <code>[vine_shearing]</code>.</li><li><strong>Falling blocks:</strong> Falling blocks splash when they enter water (client).</li><li><strong>Sign text distance:</strong> Sign text is not drawn beyond 24 blocks (client), except through a spyglass. Switch: <code>[mixins] signTextDistance</code>.</li></ul></div>

### Distant terrain and maps

<div class="spoiler"><ul><li><strong>Clouds (Distant Horizons 3.4.x, from 3.4.1):</strong> Distant Horizons' clouds follow the vanilla cloud height.</li><li><strong>The Nether (Distant Horizons 3.4.x, from 3.4.1):</strong> No unvisited chunks are generated, terrain is drawn to 32 chunks and a fog hides the edge.</li><li><strong>Map colors (Xaero's World Map 1.40.11 to 1.40.x):</strong> Accurate block colors are read from the texture atlas, without leaking memory or rereading files from disk after a resource reload.</li></ul></div>

### Portals

<div class="spoiler"><ul><li><strong>Mirrors (Immersive Portals 2.3.7 to 2.3.x):</strong> Mirrors can be made from tinted and modded glass and panes, render to 12 blocks with up to 4 reflections, and have names.<br><!-- screenshot CMP10: a tinted glass wall turned into a mirror with flint and steel --></li><li><strong>Portal view and fog (Immersive Portals 2.3.7 to 2.3.x):</strong> Client side. The world seen through Nether portals, portal gun portals and mirrors is drawn to 32 blocks, with a fog fading it out. Walking out of a wall portal no longer lifts the player a block. Section: <code>[immersive_portals]</code>.</li><li><strong>Portal Gun (Portal Gun 5.0.0 to 5.0.x):</strong> Portals close when their owner logs out, changes dimension or goes 128 blocks away. Opaque portals are optional, and the gun has a dye recipe with a JEI page. Section: <code>[portalgun]</code>.</li><li><strong>Animated items in the hotbar (GeckoLib 3.1.40 to 3.1.x with ImmediatelyFast 1.4.0 to 1.4.x):</strong> Animated items in the hotbar no longer break the HUD.</li></ul></div>

***

## <u><strong>Interface</strong></u>

JEI shows recipes it used to miss and orders recipes so craftable ones come first; WTHIT tells you what is inside, on and under a block; and tooltips from many mods stay readable and see the item they describe.

<!-- screenshot CMP2: WTHIT on a Supplementaries jar filled with honey bottles -->

### JEI

<div class="spoiler"><ul><li><strong>Recipe order and fluids (JEI 11.8.1 to 11.8.x):</strong> Recipes whose + button works are listed first, and fluids in tanks scale on a curve so small amounts stay visible. Slot and catalyst tooltips show their item. Section: <code>[jei]</code> (<code>craftableFirst</code>, <code>fluidAmountScale</code>, <code>pagesOff</code>).</li><li><strong>Recipes JEI used to miss (JEI 11.8.1 to 11.8.x):</strong> Cycling crafting pages for special recipes: repair, banner, book and map copying, fireworks, armor and furniture dyeing (Quark, Immersive Engineering, Fantasy Furniture, Supplementaries Squared, Bedspreads) and Botania's built-in recipes. Armor Trims smithing pages are fixed and Applied Energistics 2 facades are hidden.<br><!-- screenshot CMP16: a JEI cycling crafting page for firework stars or dyed armor --></li><li><strong>Breeding and burning (JEI 11.8.1 to 11.8.x):</strong> Just Enough Breeding pages for Untitled Duck, Buzzier Bees, Fungi Delight and Cozy's Improved Cats animals, and a Burning tab listing what fire and campfires turn items into.</li><li><strong>Pack ingredient order:</strong> A pack can supply its own ingredient list order through a startup script. Off by default. Key: <code>[jei] packOrder</code>.</li><li><strong>Effect descriptions (Just Enough Effect Descriptions 2.1.4 to 2.1.x):</strong> Effects made of several parts list them in a "Compound of" line, and item tooltips list the parts too.</li><li><strong>Berries (Berry Good):</strong> Sweet and glow berries are back in the creative tabs and JEI.</li></ul></div>

### WTHIT

<div class="spoiler"><ul><li><strong>What is inside:</strong> Contents of Supplementaries jars, goblets and cages (with potion effects), flower pots and boxes, and Immersive Engineering sheetmetal tanks; beehive bees and honey (Bees 2 / 3, Honey 3 / 5).<br><!-- screenshot CMP15: WTHIT on a beehive showing bees and honey --></li><li><strong>Block state:</strong> Cake slices, eggs, servings, charges, levels, pickles and hatching progress; whether a block was sheared; whether a campfire burns items.</li><li><strong>Surfaces:</strong> The Run Speed of the block underfoot (BlockRunner) and how it is walked through. Section: <code>[surface.wthit]</code>.</li><li><strong>Operator blocks:</strong> Barriers, structure voids and light blocks are named for operators (level 2).</li><li><strong>Mod lines:</strong> Applied Cooking's kitchen station; Brewin' And Chewin' coasters; with Mod Name Tooltip, a single mod-name line. Each line has a switch in <code>[wthit]</code>, <code>[wthit.state_lines]</code> or <code>[coaster]</code>.</li></ul></div>

### Tooltips and screens

<div class="spoiler"><ul><li><strong>Tooltips that see their item:</strong> Tooltips in FTB Library (1902.4.1 to 1902.4.x), FTB Quests (1902.5.10 to 1902.5.x), Patchouli (77 and newer 1.19.2 builds), Applied Energistics 2 (12.9.12 to 12.9.x), Wares (1.2.9 to 1.2.x), Pretty Pipes and Lightman's Currency (2.2.1.3g to 2.2.x) screens now pass their item, so AppleSkin food bars and other item lines show there.</li><li><strong>Tall tooltips:</strong> Client side. A tooltip taller than the screen keeps its top visible. Section: <code>[tooltips]</code>.</li><li><strong>Legendary Tooltips (1.4.0 to 1.4.x):</strong> The title break sits in the right place.</li><li><strong>Screens:</strong> Client side. The dimming behind screens can be turned off (<code>[screens]</code>), tutorial and advancement toasts can be hidden (<code>[toasts]</code>, shown by default), and resource pack title plaques stretch to long container titles (<code>[gui_title]</code>).</li><li><strong>HUD icons for hidden effects:</strong> Draws the HUD icons Creative Common's <code>[effects] forceHudIcon</code> asks for. Switch: <code>[mixins] guiEffectIcon</code>.</li><li><strong>Tooltips and names:</strong> Extra tooltip lines for Quark, Supplementaries, framed and copycat blocks, flower boxes and silt pots, and clearer names (Large Flower Box, Rich Hanging Pot, Empty Terrarium, Design n' Decor glass).</li><li><strong>Quieter log:</strong> Repeated harmless log lines from other mods are written once.</li></ul></div>

***

## <u><strong>Settings</strong></u>

<div class="spoiler"><p>Out of the box every change is on unless the table says otherwise. Any pack can change these in <code>config/creativecompat-common.toml</code>:</p><table><thead><tr><th>Setting</th><th>What it does</th><th>Default</th></tr></thead><tbody><tr><td><code>[mixins]</code></td><td>One on/off key per change to vanilla behavior (36 keys); restart to apply</td><td>all on</td></tr><tr><td><code>[surface.speed]</code></td><td>Walk speed per surface tier (0.05 to 4.0)</td><td>see Walking and movement</td></tr><tr><td><code>[surface.passthrough]</code> and its tier tables</td><td>Master switch, arrow lifetime, web stall, and per tier: walk and fall factors, neighbor rule, items and projectiles</td><td>on, 12000 ticks, 3 ticks</td></tr><tr><td><code>[surface.passthrough.layers]</code></td><td>Snow and leaf layer collision, slowdown, jumps, mob climbing and pathing, block replacement, falling layers, thorns, dust</td><td>on; replace up to 3 layers</td></tr><tr><td><code>[surface.sinking]</code>, <code>[surface.sticky]</code>, <code>[surface.camouflage]</code>, <code>[surface.wthit]</code></td><td>Sinking depth (client), sticky face rule, camouflage speed copying, WTHIT surface lines</td><td>2 pixels, face up only, on, on</td></tr><tr><td><code>[boat_friction]</code></td><td>Block list for boat friction</td><td>blue, packed and plain ice</td></tr><tr><td><code>[fleet_footed] fov</code></td><td>With Alex's Mobs (client): share of Fleet-Footed's field-of-view widening kept</td><td>0.25</td></tr><tr><td><code>[melting]</code></td><td>Reach, chance and speed by source, what melts into what, hot places, End rules</td><td>see Melting</td></tr><tr><td><code>[item_physics]</code></td><td>With ItemPhysic: resting on water, lava and layers, and the motion numbers</td><td>on</td></tr><tr><td><code>[shrapnel]</code></td><td>Count, speed, damage, item, range and caps of TNT shrapnel</td><td>24, 3 damage, 12 blocks</td></tr><tr><td><code>[golems]</code></td><td>Deaths, window and cooldown of the golem farm limit</td><td>5, 12000 ticks, 24000 ticks</td></tr><tr><td><code>[corpses]</code></td><td>Decay times, sinking, model contents and the corpse screen's curio slots</td><td>7 days, 24 curio slots</td></tr><tr><td><code>[monster_box]</code>, <code>[cats]</code>, <code>[vein_undo]</code>, <code>[trash_slot]</code>, <code>[paintings]</code></td><td>Settings for the matching mod changes above</td><td>on</td></tr><tr><td><code>[moss]</code>, <code>[vine_shearing]</code></td><td>Moss tint strength, vine shearing</td><td>on</td></tr><tr><td><code>[jei]</code></td><td>Craftable first, fluid scale, pages to leave off, pack ingredient order</td><td>on, curve, none, off</td></tr><tr><td><code>[wthit]</code>, <code>[wthit.state_lines]</code>, <code>[coaster]</code></td><td>One switch for each added WTHIT line</td><td>on</td></tr><tr><td><code>[tooltips]</code>, <code>[screens]</code>, <code>[toasts]</code>, <code>[gui_title]</code></td><td>Tooltip placement, screen dimming, toast filter, title plaques (client)</td><td>on, dimming on, toasts shown, on</td></tr><tr><td><code>[immersive_portals]</code>, <code>[portalgun]</code></td><td>Portal and mirror render distances and fog, Portal Gun portal settings</td><td>32 blocks, 128 blocks</td></tr><tr><td><code>[debug]</code></td><td>Developer switches</td><td>off</td></tr></tbody></table><p>Low gravity has no switch of its own: it follows Create: Gravity's biome settings and Creative Common's <code>[perf] gravityLimitDimensions</code> and <code>gravityDimensions</code>. Sack pick-up and glass shards have no switch. With Create installed, the file can also be edited in game through Create's config screen.</p></div>

***

## <u><strong>Requirements</strong></u>

|                        |Version                               |
| ---------------------- |------------------------------------- |
| Minecraft              |1.19.2                                |
| Forge                  |43 or newer                           |
| Creative Common        |1.3.0 or newer                        |
| KubeJS                 |1902.6.2-build.73 or newer (1902.6.x), required by Creative Common |
| Rhino and Architectury |required by KubeJS                    |

Everything else is optional; the mod each change needs is named in brackets in the families above.

Both client and server need it. Client-only parts (tooltips, JEI and WTHIT changes, rendering) do nothing on a dedicated server, and server-only parts do nothing on the client.

***

## <u><strong>Source, issues and license</strong></u>

*   Source code and issue tracker: [github.com/SaintAlfonzo/CreativeEngineering](https://github.com/SaintAlfonzo/CreativeEngineering)
*   License: GNU GPL v3 (GPL-3.0-only). Includes art from Botania by Vazkii and contributors (Botania License), Immersive Engineering by BluSunrize and Damien A.W. Hazard (Blu's License of Common Sense), Alex's Mobs by Alexthe668 and Carro1001 (GNU LGPL), and Buzzier Bees and Neapolitan by Team Abnormals (Abnormals license). The full notices are in the jar.
*   Free to include in modpacks.
