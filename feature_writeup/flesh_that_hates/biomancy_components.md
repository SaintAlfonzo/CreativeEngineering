# Biomancy mob loot and components: obtaining and use

Generated 2026-11-29 from `biomancy-forge-1.19.2-2.3.2.0.jar` (recipe, tag and loot JSON; trades, tributes and
loot modifiers read from the decompiled classes). Upstream behavior, before any pack change. Recipes that need a
mod the pack does not have are left out. Counts in brackets are the output per input. Plan:
[plan_creative_flesh.md](../old_plans_need_execute/plan_creative_flesh.md).

**Despoil drops.** Mob parts have no entity loot table. A global loot modifier adds them on a player kill of a
non-baby mob, with one roll per Despoil level: the Despoil enchantment (levels 1 to 3) on the held item, the
Despoil effect, or a 5 % chance of level 1 with both hands empty. The Despoil Sickle adds one level; without it
each roll also has a weight-15 chance of nothing (a Warden adds Echo Shard, weight 10). The roll picks one part, by weight, from those the mob's tags allow.

## Mob loot

### Living Flesh (`biomancy:living_flesh`)

Obtain:

- Flesh blobs: size-1 table gives 1 (+0-1 Looting) plus a rare player-kill extra; sizes 2 to 10 add 1 to 9 more

Use:

- Primordial Cradle tribute (high success and anomaly)
- Repair material of the uncraftable [WIP] Toxicus only
- Crafting (2), result (amount of this item): Bio-Forge (1); Decomposer (1)
- Bio-Forge (9), result (amount of this item): Bio-Forge (1); Bio-Lab (1); Decomposer (1); Digester (1); Fleshkin Chest (1); Fleshkin Pressure Sensor (1); Maw Hopper (1); Ravenous Claws (1); Tongue (1)
- Decomposer (1), result (amount of this item): Flesh Bits, Exotic Dust (1)

### Sinew (`biomancy:mob_sinew`)

Obtain:

- Despoil drop (weight 70) from 146 mobs in `#biomancy:sinew` (60 vanilla, 86 modded: most living animals and humanoids)

Use:

- Cradle tribute (biomass)
- Butcher apprentice buys 4 for 1 emerald
- Decomposer (1), result (amount of this item): Elastic Fibers, Flesh Bits (1)

### Sharp Fang (`biomancy:mob_fang`)

Obtain:

- Despoil drop (weight 140) from bat, cat, ocelot, wolf, fox, polar bear, panda, hoglin, zoglin, ender dragon, grizzly bear (alexsmobs), dropbear (alexsmobs), sea bear (alexsmobs), gorilla (alexsmobs), gelada monkey (alexsmobs), capuchin monkey (alexsmobs), rattlesnake (alexsmobs), anaconda (alexsmobs), tiger (alexsmobs), maned wolf (alexsmobs), snow leopard (alexsmobs), tusklin (alexsmobs)
- Butcher novice sells 1 for 12 emeralds
- Cat morning gift
- Bio-Forge (1): 6 Mineral Fragment + 8 Bone Fragments + Lithic Powder [1]

Use:

- Cradle tribute (hostile)
- Bio-Forge (1), result (amount of this item): Flesh Spike (1)
- Crafting (2), result (amount of this item): Decomposer (2); Primordial Cradle (2)
- Decomposer (1), result (amount of this item): Mineral Fragment, Bone Fragments (1)

### Sharp Claw (`biomancy:mob_claw`)

Obtain:

- Despoil drop (weight 150) from bat, cat, ocelot, wolf, fox, polar bear, panda, ender dragon, grizzly bear (alexsmobs), dropbear (alexsmobs), sea bear (alexsmobs), roadrunner (alexsmobs), soul vulture (alexsmobs), bald eagle (alexsmobs), emu (alexsmobs), platypus (alexsmobs), raccoon (alexsmobs), tasmanian devil (alexsmobs), tiger (alexsmobs), maned wolf (alexsmobs), snow leopard (alexsmobs)
- Butcher novice sells 1 for 10 emeralds
- Cat morning gift
- Bio-Forge (1): 7 Mineral Fragment + 8 Tough Fibers + Lithic Powder [1]

Use:

- Cradle tribute (hostile)
- Crafting (1), result (amount of this item): Bio-Forge (2)
- Bio-Forge (1), result (amount of this item): Ravenous Claws (3)
- Decomposer (1), result (amount of this item): Mineral Fragment, Tough Fibers (1)

### Bone Marrow (`biomancy:mob_marrow`)

Obtain:

- Despoil drop (weight 45) from skeleton horse, warden, any #minecraft:skeletons, skelewag (alexsmobs), bone serpent (alexsmobs)

Use:

- Cradle tribute (less disease)
- Butcher journeyman buys 4 for 1 emerald
- Decomposer (1), result (amount of this item): Hormone Secretion, Bone Fragments, Mineral Fragment (1)

### Withered Bone Marrow (`biomancy:withered_mob_marrow`)

Obtain:

- Despoil drop (weight 65) from wither skeleton, wither
- Butcher master sells 1 for 20 emeralds

Use:

- Cradle tribute (much less disease, fails more)
- Decomposer (1), result (amount of this item): Withering Ooze, Bone Fragments (1)

### Bile Gland (`biomancy:mob_gland`)

Obtain:

- Despoil drop (weight 40, at most once per kill) from 135 mobs in `#biomancy:bile_gland` (49 vanilla, 86 modded: most living animals and humanoids)

Use:

- Cradle tribute (calms)
- Butcher apprentice buys 2 for 1 emerald
- Crafting (1), result (amount of this item): Decomposer (1)
- Decomposer (1), result (amount of this item): Bile, Flesh Bits, Elastic Fibers (1)

### Toxin Gland (`biomancy:toxin_gland`)

Obtain:

- Despoil drop (weight 75) from cave spider, pufferfish, bee, komodo dragon (alexsmobs), platypus (alexsmobs)

Use:

- Cradle tribute (disease)
- Brewing stand: Mundane -> long Poison, Thick -> strong Poison
- Cleric master trade for Toxin Extract
- Decomposer (1), result (amount of this item): Toxin Extract, Flesh Bits, Elastic Fibers (1)

### Volatile Gland (`biomancy:volatile_gland`)

Obtain:

- Despoil drop (weight 50) from creeper, ghast, blaze, wither, ender dragon

Use:

- Cradle tribute (disease)
- Food that explodes on the eater (drops Flesh Bits if that kills)
- Butcher master trade for 4 gunpowder
- Decomposer (1), result (amount of this item): Volatile Fluid, Flesh Bits, Elastic Fibers (1)

### Bloomberry (`biomancy:bloomberry`)

Obtain:

- Ripe Primal Bloom, right-click (1-2)

Use:

- Cradle tribute (life energy)
- Food
- Crafting (2), result (amount of this item): Bloomlight (5); Bloom-Lantern (1)
- Decomposer (1), result (amount of this item): Bioluminescent Goo, Biotic Matter, Exotic Dust, Bile (1)

## Base components (decomposer outputs)

### Flesh Bits (`biomancy:flesh_bits`)

Obtain:

- Cat morning gift
- Butcher expert sells 1 for 2 emeralds
- 1 to 6 when eating a Volatile Gland kills the eater
- Decomposer (30): beef [3-6]; flesh tendons (biomesoplenty) [1-2]; blobfish (alexsmobs) [2-4]; chicken [3-4]; cod [2-4]; creeper head [19-32]; dragon head [50]; fermented spider eye [1]; kangaroo meat (alexsmobs) [2-4]; Living Flesh [3-6]; lost tentacle (alexsmobs) [3-5]; maggot (alexsmobs) [0-1]; Bile Gland [2-3]; Sinew [1-2]; moose ribs (alexsmobs) [2-4]; mutton [2-4]; player head [19-32]; porkchop [3-5]; pufferfish [2-4]; rabbit [3-6]; rabbit foot [2-3]; raccoon tail (alexsmobs) [2-3]; raw catfish (alexsmobs) [2-4]; rotten flesh [1-3]; salmon [2-4]; spider eye [1]; Toxin Gland [2-3]; tropical fish [2-4]; Volatile Gland [2-3]; zombie head [14-24]

Use:

- Cradle tribute (biomass)
- Bio-Forge (36), result (amount of this item): Bio-Forge (5); Bio-Lab (5); Blue Bio-Lantern (2); Yellow Bio-Lantern (2); Chiseled Flesh Block (2); Exotic Flesh Mix (4); Decomposer (8); Digester (10); Fibrous Flesh Block (1); Flesh Door (6); Flesh Fence (8); Flesh Fence Gate (4); Flesh Block (2); Flesh Iris-Door (4); Flesh Ladder (2); Flesh Pillar (2); Flesh Slab (1); Flesh Spike (1); Flesh Stairs (3); Flesh Wall (2); Fleshkin Chest (10); Fleshkin Pressure Sensor (5); Wide Flesh Door (6); Bio-Injector (20); Maw Hopper (5); Ornamental Flesh Block (2); Packed Flesh Block (4); Packed Flesh Slab (2); Packed Flesh Stairs (6); Packed Flesh Wall (4); Ravenous Claws (16); Storage Sac (4); tall flesh door (dramaticdoors) (9); tall full flesh door (dramaticdoors) (9); Tongue (5); Tubular Flesh Block (1)
- Crafting (1), result (amount of this item): Malignant Flesh Block (1)

### Elastic Fibers (`biomancy:elastic_fibers`)

Obtain:

- Decomposer (31): flesh tendons (biomesoplenty) [4-8]; blobfish (alexsmobs) [1-2]; blood sac (alexsmobs) [1-3]; chicken [2-3]; cod [1-2]; creeper head [5-9]; fermented spider eye [1-2]; glow ink sac [1-2]; hemolymph sac (alexsmobs) [1-3]; ink sac [1-2]; kangaroo meat (alexsmobs) [1-2]; lost tentacle (alexsmobs) [8-15]; Bile Gland [1-3]; Sinew [4-8]; moose ribs (alexsmobs) [1-2]; mutton [1-2]; player head [5-9]; porkchop [1-2]; pufferfish [1-2]; rabbit [1-3]; rabbit foot [3-5]; raccoon tail (alexsmobs) [1-3]; raw catfish (alexsmobs) [1-2]; rotten flesh [0-1]; salmon [1-2]; spider eye [1-2]; Toxin Gland [1-3]; tropical fish [1-2]; void worm eye (alexsmobs) [4-7]; Volatile Gland [1-3]; zombie head [5-9]

Use:

- Cradle tribute
- Bio-Forge (26), result (amount of this item): Adult-Permeable Membrane (4); Baby-Permeable Membrane (4); Bio-Forge (6); Blue Bio-Lantern (4); Yellow Bio-Lantern (4); Decomposer (5); Digester (8); Fibrous Flesh Block (2); Flesh Door (4); Flesh Iris-Door (2); Fleshkin Pressure Sensor (4); Wide Flesh Door (4); Impermeable Membrane (2); Bio-Injector (3); leather (1); Maw Hopper (10); Storage Sac (12); string (2); tall flesh door (dramaticdoors) (6); tall full flesh door (dramaticdoors) (6); Tendon Chain (8); Tongue (10); Tubular Flesh Block (2); Phantom Membrane (4); Organic Vial (1); Vial Holder (8)

### Tough Fibers (`biomancy:tough_fibers`)

Obtain:

- Decomposer (24): centipede leg (alexsmobs) [4-7]; crocodile scute (alexsmobs) [3-5]; dragon head [25]; dropbear claw (alexsmobs) [4-6]; emu feather (alexsmobs) [1-2]; any #forge:feathers [1-2]; any #forge:leather [1-4]; froststalker horn (alexsmobs) [4-6]; gazelle horn (alexsmobs) [4-6]; goat horn [6-8]; kangaroo hide (alexsmobs) [1-2]; Sharp Claw [4-6]; moose antler (alexsmobs) [4-6]; nautilus shell [4-7]; phantom membrane [4-7]; rabbit hide [0-1]; rattlesnake rattle (alexsmobs) [2-3]; roadrunner feather (alexsmobs) [1-2]; scute [3-5]; shed snake skin (alexsmobs) [0-2]; shulker shell [4-7]; spiked scute (alexsmobs) [3-5]; turtle helmet [15-25]; void worm mandible (alexsmobs) [4-7]

Use:

- Cradle tribute
- Bio-Forge (20), result (amount of this item): Bio-Lab (4); Flesh Door (2); Flesh Iris-Door (1); Flesh Spike (2); Fleshkin Chest (32); Fleshkin Pressure Sensor (10); Wide Flesh Door (2); Bio-Injector (5); leather (5); Sharp Claw (8); nautilus shell (8); Packed Flesh Block (1); Packed Flesh Slab (1); Packed Flesh Stairs (2); Packed Flesh Wall (1); Ravenous Claws (18); scute (6); Storage Sac (6); tall flesh door (dramaticdoors) (3); tall full flesh door (dramaticdoors) (3)

### Bone Fragments (`biomancy:bone_fragments`)

Obtain:

- Butcher expert sells 1 for 2 emeralds
- Decomposer (25): blobfish (alexsmobs) [1-2]; bone meal [1-2]; bone serpent tooth (alexsmobs) [4-6]; cachalot whale tooth (alexsmobs) [4-6]; chicken [2-4]; cod [1-2]; dragon head [50]; fish bones (alexsmobs) [2-5]; any #forge:bones [3-6]; kangaroo meat (alexsmobs) [0-2]; Sharp Fang [4-6]; Bone Marrow [2-4]; moose ribs (alexsmobs) [2-5]; mutton [2-3]; porkchop [2-3]; pufferfish [1-2]; rabbit [2-3]; rabbit foot [1-2]; raw catfish (alexsmobs) [1-2]; salmon [1-2]; shark tooth (alexsmobs) [2-4]; skeleton skull [28-48]; tropical fish [1-2]; wither skeleton skull [28-48]; Withered Bone Marrow [2-4]

Use:

- Bio-Forge (23), result (amount of this item): Bio-Forge (8); Bio-Lab (8); bone (5); Chiseled Flesh Block (2); Exotic Flesh Mix (3); Decomposer (5); Digester (3); Flesh Door (6); Flesh Fence (2); Flesh Fence Gate (8); Flesh Iris-Door (4); Flesh Ladder (10); Flesh Pillar (2); Fleshkin Chest (12); Fleshkin Pressure Sensor (3); Wide Flesh Door (6); Maw Hopper (3); Sharp Fang (8); Ornamental Flesh Block (4); tall flesh door (dramaticdoors) (9); tall full flesh door (dramaticdoors) (9); Tongue (3); Tubular Flesh Block (1)

### Mineral Fragment (`biomancy:mineral_fragment`)

Obtain:

- Decomposer (63): bone serpent tooth (alexsmobs) [2-4]; cachalot whale tooth (alexsmobs) [2-4]; centipede leg (alexsmobs) [6-10]; chorus flower [3-5]; chorus fruit [1-3]; clay ball [0-1]; clay [1-2]; copper ingot [5-9]; crocodile scute (alexsmobs) [1-3]; dragon egg [17-23]; dragon head [20]; dropbear claw (alexsmobs) [3-5]; emu feather (alexsmobs) [0-1]; enchanted golden apple [43-72]; flint [0-1]; any #forge:eggs [1]; any #forge:feathers [0-1]; any #forge:string [-1-1]; froststalker horn (alexsmobs) [3-5]; gazelle horn (alexsmobs) [3-5]; glistering melon slice [3-6]; goat horn [5-7]; gold ingot [5-9]; gold nugget [0-1]; golden apple [37-63]; golden carrot [4-8]; heart of the sea [5]; iron ingot [5-9]; iron nugget [0-1]; Sharp Claw [3-5]; Sharp Fang [2-4]; Bone Marrow [1-2]; moose antler (alexsmobs) [3-5]; nautilus shell [6-10]; netherite ingot [43-72]; netherite scrap [5-9]; phantom membrane [1-2]; pointed dripstone [1-2]; popped chorus fruit [1-2]; prismarine crystals [0-1]; prismarine shard [1-2]; quartz [1-2]; raccoon tail (alexsmobs) [2-4]; rattlesnake rattle (alexsmobs) [1-3]; raw copper [5-9]; raw gold [5-9]; raw iron [5-9]; red sand [1-2]; redstone [0-1]; roadrunner feather (alexsmobs) [0-1]; sand [0-1]; scute [1-3]; sea pickle [1-2]; shark tooth (alexsmobs) [1-2]; shulker shell [6-10]; skeleton skull [4-7]; spiked scute (alexsmobs) [1-3]; totem of undying [10]; turtle egg [1-2]; turtle helmet [9-15]; void worm eye (alexsmobs) [6-10]; void worm mandible (alexsmobs) [6-10]; wither skeleton skull [4-7]

Use:

- Bio-Lab (4), result (amount of this item): Absorption Stimulant (1); Aging Serum (1); Enlargement Serum (1); Exotic Compound (1)
- Bio-Forge (12), result (amount of this item): bone (1); Decomposer (8); Flesh Fence (2); Flesh Fence Gate (4); Fleshkin Chest (8); Bio-Injector (10); Sharp Claw (7); Sharp Fang (6); nautilus shell (11); Ravenous Claws (15); scute (4); string (1)
- Crafting (4), result (amount of this item): diorite (1); granite (2); red sand (2); sand (1)

### Gem Fragments (`biomancy:gem_fragments`)

Obtain:

- Decomposer (9): amethyst shard [3-5]; diamond [4-8]; emerald [5-9]; heart of the sea [8]; lapis lazuli [0-1]; nether star [20]; prismarine crystals [1-3]; quartz [1-2]; totem of undying [15]

Use:

- Bio-Forge (4), result (amount of this item): Adult-Permeable Membrane (2); Baby-Permeable Membrane (2); Impermeable Membrane (2); Storage Sac (4)

### Lithic Powder (`biomancy:stone_powder`)

Obtain:

- Decomposer (28): clay ball [1-2]; clay [1-2]; coarse dirt [1]; dead brain coral [1]; dead brain coral fan [1]; dead bubble coral [1]; dead bubble coral fan [1]; dead fire coral [1]; dead fire coral fan [1]; dead horn coral [1]; dead horn coral fan [1]; dead tube coral [1]; dead tube coral fan [1]; dirt [0-1]; flint [1]; glowstone [2-4]; glowstone dust [1]; grass block [0-1]; gravel [3-6]; podzol [0-1]; pointed dripstone [1-2]; raw copper [1-2]; raw gold [1-2]; raw iron [1-2]; red sand [1-3]; rooted dirt [0-1]; sand [1-3]; shulker shell [1-2]

Use:

- Bio-Forge (5), result (amount of this item): bone (1); Sharp Claw (1); Sharp Fang (1); nautilus shell (1); scute (1)
- Crafting (5), result (amount of this item): clay ball (8); diorite (1); dirt (5); Primal Flesh Block (2); sand (8)
- Blast furnace (1), result (amount of this item): glass pane (1)

### Exotic Dust (`biomancy:exotic_dust`)

Obtain:

- Wandering trader sells 4 for 2 emeralds
- Decomposer (30): blaze powder [1]; blaze rod [2]; Bloomberry [0-3]; Bloomlight [0-4]; chorus flower [2-4]; chorus fruit [1-2]; crimson fungus [0-1]; crimson roots [0-1]; dragon egg [97-128]; dragon head [50]; echo shard [8-12]; enchanted golden apple [6-10]; ender eye [5-6]; ender pearl [2-3]; ghast tear [1-2]; glowstone [1-4]; glowstone dust [0-1]; heart of the sea [15]; lapis lazuli [0-1]; Living Flesh [0-2]; nether star [50]; nether wart [0-1]; phantom membrane [1-3]; popped chorus fruit [1-2]; totem of undying [25]; void worm eye (alexsmobs) [40-50]; void worm mandible (alexsmobs) [20-25]; warped fungus [0-1]; warped roots [0-1]; wither rose [0-1]

Use:

- Bio-Lab (3), result (amount of this item): Absorption Stimulant (1); Exotic Compound (2); Shrinking Serum (1)
- Bio-Forge (3), result (amount of this item): Bio-Forge (2); Bio-Lab (2); Exotic Flesh Mix (2)
- Crafting (2), result (amount of this item): gunpowder (4); Primal Flesh Block (2)

### Biotic Matter (`biomancy:organic_matter`)

Obtain:

- Cat morning gift (alongside string)
- Decomposer (57): apple [1-2]; baked potato [2-5]; bamboo [1-2]; beetroot [2-4]; Bloomberry [0-1]; Bloomlight [2-3]; brain coral [1]; brain coral fan [1]; brown mushroom [1-2]; bubble coral [1]; bubble coral fan [1]; cake [10-18]; carrot [1-2]; chorus flower [2-5]; chorus fruit [1]; coarse dirt [0-1]; cocoa beans [2-4]; cookie [2-4]; crimson fungus [1-2]; crimson roots [1-2]; dirt [0-1]; dried kelp block [1-3]; dried kelp [-2-2]; fire coral [1]; fire coral fan [1]; any #forge:eggs [0-2]; any #forge:seeds [1-2]; glistering melon slice [2]; glow berries [-1-1]; glow lichen [0-1]; golden apple [4-6]; golden carrot [2-4]; grass block [1]; horn coral [1]; horn coral fan [1]; 2 kelp [1-2]; lily of the valley [1-2]; melon slice [2-4]; nether sprouts [1-2]; nether wart [1-2]; podzol [1]; poisonous potato [1-3]; popped chorus fruit [1]; potato [1-2]; red mushroom [1-2]; rooted dirt [0-1]; sea pickle [1-2]; shroomlight [2-3]; sponge [2-4]; spore blossom [1-2]; sugar cane [1-2]; tube coral [1]; tube coral fan [1]; turtle egg [0-1]; warped fungus [1-2]; warped roots [1-2]; wither rose [1-2]

Use:

- Composter (25 %)
- Bio-Forge (3), result (amount of this item): Bio-Alchemical Fertilizer (4); Banner Pattern (8); shroomlight (4)
- Crafting (2), result (amount of this item): dirt (4); Nutrient Paste (4)

### Bioluminescent Goo (`biomancy:bio_lumens`)

Obtain:

- Decomposer (21): blaze powder [1-2]; blaze rod [2-4]; Bloomberry [0-2]; Bloomlight [5-9]; dragon egg [6-10]; glow berries [0-1]; glow ink sac [3-5]; glow lichen [1-2]; glowstone [-4-4]; glowstone dust [-1-1]; hemolymph sac (alexsmobs) [2-4]; magma cream [1-3]; nether star [25]; ochre froglight [5-9]; pearlescent froglight [5-9]; prismarine crystals [0-1]; redstone [-2-1]; sea pickle [1-2]; shroomlight [5-9]; spore blossom [3-5]; verdant froglight [5-9]

Use:

- Bio-Forge (3), result (amount of this item): Blue Bio-Lantern (10); Yellow Bio-Lantern (10); shroomlight (10)
- Crafting (1), result (amount of this item): glow item frame (4)

### Bile (`biomancy:bile`)

Obtain:

- Decomposer (20): blobfish (alexsmobs) [2-4]; blood sac (alexsmobs) [4-6]; Bloomberry [1-2]; Bloomlight [1-2]; chorus fruit [0-1]; frogspawn [0-1]; ghast tear [1-2]; hemolymph sac (alexsmobs) [4-6]; ink sac [1-2]; komodo spit (alexsmobs) [1-2]; magma cream [1-3]; Bile Gland [4-6]; ochre froglight [2-3]; pearlescent froglight [2-3]; popped chorus fruit [0-1]; slime ball [1-2]; slime block [10-18]; spider eye [0-1]; verdant froglight [2-3]; void worm eye (alexsmobs) [5-10]

Use:

- Cleric expert buys 1 for 2 emeralds
- Bio-Lab (4), result (amount of this item): Corrosive Additive (1); Healing Additive (1); Insomnia Cure (1); Organic Compound (1)
- Bio-Forge (4), result (amount of this item): Digester (4); Impermeable Membrane (4); Banner Pattern (4); Phantom Membrane (4)

### Hormone Secretion (`biomancy:hormone_secretion`)

Obtain:

- Decomposer (2): ghast tear [1-2]; Bone Marrow [2-5]

Use:

- Bio-Lab (3), result (amount of this item): Breeding Stimulant (1); Enlargement Serum (1); Genetic Compound (1)
- Bio-Forge (1), result (amount of this item): Adult-Permeable Membrane (4)

### Toxin Extract (`biomancy:toxin_extract`)

Obtain:

- Cleric master trade: Toxin Gland + 4 emeralds -> 4
- Decomposer (6): komodo spit (alexsmobs) [0-1]; lily of the valley [0-1]; poisonous potato [2-4]; pufferfish [1-3]; rattlesnake rattle (alexsmobs) [2-5]; Toxin Gland [2-5]

Use:

- Brewing stand: Awkward -> Poison

### Volatile Fluid (`biomancy:volatile_fluid`)

Obtain:

- Decomposer (2): magma cream [0-1]; Volatile Gland [2-5]

Use:

- Bio-Lab (1), result (amount of this item): Unstable Compound (1)

### Regenerative Fluid (`biomancy:regenerative_fluid`)

Obtain:

- Decomposer (5): enchanted golden apple [12-20]; golden apple [4-8]; golden carrot [0-1]; slime ball [3-5]; slime block [27-45]

Use:

- Cradle tribute (life energy)
- Bio-Lab (1), result (amount of this item): Healing Additive (1)
- Bio-Forge (1), result (amount of this item): Baby-Permeable Membrane (4)

### Withering Ooze (`biomancy:withering_ooze`)

Obtain:

- Decomposer (3): wither rose [3-5]; wither skeleton skull [8-16]; Withered Bone Marrow [3-5]

Use:

- Brewing stand: Poison -> Harming (both strengths)
- Bio-Lab (1), result (amount of this item): Corrosive Additive (1)

## Fuel

### Nutrient Paste (`biomancy:nutrient_paste`)

Obtain:

- Digester (47): food with 2 to 3 nutrition [2]; bamboo [1]; brown mushroom block [6]; cactus [2]; cake [14]; carved pumpkin [8]; cocoa beans [4]; crimson fungus [3]; crimson roots [2]; dried kelp [1]; dried kelp block [9]; food with 8 to 9 nutrition [8]; fern [1]; any #minecraft:flowers [1]; food with 10 to 2147483647 nutrition [10]; food with 4 to 5 nutrition [4]; grass [1]; hay block [9]; honeycomb [4]; kelp [1]; large fern [2]; any #minecraft:leaves [1]; lily pad [2]; melon [18]; mushroom stem [2]; any #forge:mushrooms [3]; nether sprouts [2]; nether wart [2]; nether wart block [18]; food with 0 to 1 nutrition [1]; pumpkin [12]; red mushroom block [6]; any #minecraft:saplings [2]; sea pickle [4]; seagrass [1]; any #forge:seeds [1]; shroomlight [4]; sugar cane [1]; food with 6 to 7 nutrition [6]; tall grass [2]; twisting vines [2]; vine [1]; warped fungus [3]; warped roots [2]; warped wart block [4]; weeping vines [2]; wheat [1]
- Crafting (2): 5 Nutrients + 4 Biotic Matter [1]; Nutrient Bar [9]

Use:

- Machine fuel
- Bio-Lab (1), result (amount of this item): Enlargement Serum (1)
- Crafting (2), result (amount of this item): Nutrient Bar (9); Nutrients (1)

### Nutrients (`biomancy:nutrients`)

Obtain:

- Crafting (1): Nutrient Paste [5]

Use:

- Machine fuel (Bio-Forge, Decomposer, Bio-Lab, Digester)
- Bio-Lab (5), result (amount of this item): Aging Serum (2); Breeding Stimulant (1); Genetic Compound (1); Organic Compound (1); Rejuvenation Serum (1)
- Bio-Forge (2), result (amount of this item): Exotic Flesh Mix (3); Bio-Alchemical Fertilizer (4)
- Crafting (1), result (amount of this item): Nutrient Paste (5)

### Nutrient Bar (`biomancy:nutrient_bar`)

Obtain:

- Crafting (1): 9 Nutrient Paste [1]

Use:

- Machine fuel
- Food
- Wandering trader buys 1 for 2 emeralds
- Crafting (1), result (amount of this item): Nutrient Paste (1)

## Crafted intermediates

### Organic Compound (`biomancy:organic_compound`)

Obtain:

- Bio-Lab (1): Bile + Nutrients + Organic Vial [1]

Use:

- Bio-Lab (5), result (amount of this item): Corrosive Additive (1); Exotic Compound (1); Genetic Compound (1); Healing Additive (1); Unstable Compound (1)

### Genetic Compound (`biomancy:genetic_compound`)

Obtain:

- Bio-Lab (1): Hormone Secretion + Nutrients + Organic Compound [1]

Use:

- Bio-Lab (5), result (amount of this item): Aging Serum (1); Breeding Stimulant (1); Enlargement Serum (1); Rejuvenation Serum (1); Shrinking Serum (1)

### Exotic Compound (`biomancy:exotic_compound`)

Obtain:

- Bio-Lab (1): 2 Exotic Dust + Mineral Fragment + Organic Compound [1]

Use:

- Bio-Lab (3), result (amount of this item): Absorption Stimulant (1); Cleansing Serum (1); Insomnia Cure (1)

### Unstable Compound (`biomancy:unstable_compound`)

Obtain:

- Bio-Lab (1): Volatile Fluid + Organic Compound [1]

Use:

- no use found

### Healing Additive (`biomancy:healing_additive`)

Obtain:

- Bio-Lab (1): Regenerative Fluid + Bile + Organic Compound [1]

Use:

- Cradle tribute (large life energy)
- Bio-Lab (5), result (amount of this item): Absorption Stimulant (1); Cleansing Serum (1); Enlargement Serum (1); Rejuvenation Serum (1); Shrinking Serum (1)

### Corrosive Additive (`biomancy:corrosive_additive`)

Obtain:

- Bio-Lab (1): Withering Ooze + Bile + Organic Compound [1]

Use:

- Bio-Lab (4), result (amount of this item): Aging Serum (1); Cleansing Serum (1); Rejuvenation Serum (1); Shrinking Serum (2)

### Primordial Core (`biomancy:primordial_core`)

Obtain:

- Crafting (1): porkchop + 4 ender pearl + beef + spider eye + chicken + mutton [1]

Use:

- Cradle tribute
- Crafting (2), result (amount of this item): Flesh Plunderer (1); Primordial Cradle (1)

## Left out

Recipes needing these absent mods: tetra.
