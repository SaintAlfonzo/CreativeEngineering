#!/usr/bin/env python3
"""Item-physics family audit: put every item in the pack in one material family and report, by mod, what
each item does as a dropped item today against what its family says it should do.

    python3 tools/item_physics_audit.py            # writes the report and the family table
    python3 tools/item_physics_audit.py --check    # exit 1 when any item is unclassified (for /cdevgen warnExit)
    python3 tools/item_physics_audit.py --lint     # check_all (R50): writes nothing; exit 1 when an item of the dump
                                                   # is unclassified or in no family tag, and not on the exclude list

Reads (kubejs/exported/, refresh with /dumpall):
  items_by_mod/*.json          every item id, by mod
  tags/item_tags_by_item.json  each item's tags
  tags/item_tags.json          resolved members of the four physics tags
  physics/item_physics.json    /dumpphysics: block material, sound, fire resistance, burn time, live outcome
                               (optional; without it the audit uses tags, gear and names only, and the
                               lava-survivor list misses items that are fire resistant by code)
  gear/tools.json, gear/armor.json   fire resistance and tier for gear (fallback when physics/ is missing)

Writes:
  feature_writeup/item_physics_audit.md                       the report (design: item_physics.md section 9)
  kubejs/generation_scripts/physics/item_physics_families.json  item -> family, rung, current and family behavior

Every item resolves to exactly one family by the first rung that matches (see RUNGS). An item reaching only
the mod-default rung, or none ('unclassified'), is listed so nothing new slips through when a mod is added.
"""
import argparse
import collections
import csv
import glob
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
EXP = os.path.join(ROOT, 'kubejs', 'exported')
OUT_MD = os.path.join(ROOT, 'feature_writeup', 'item_physics_audit.md')
OUT_JSON = os.path.join(ROOT, 'kubejs', 'generation_scripts', 'physics', 'item_physics_families.json')
OVERRIDES = os.path.join(ROOT, 'tools', 'item_physics_overrides.csv')
# R50 (item-physics #26): items no physics rule needs to reach; written with the removed items into
# physics/unruled_exclude, which the server-start warning (Creative Atmosphere ItemPhysicSplit) skips
UNRULED_EXCLUDE = os.path.join(ROOT, 'tools', 'item_physics_unruled_exclude.csv')
# family tags: in the pack's kubejs/data tree, copied into the Creative Atmosphere jar (development/creativeAtmosphere/
# build.gradle; namespace creativeatmosphere since the merge, creative-split #20), like the four
# behavior tags ItemPhysicSplit reads (plan_cold_sweat_decisions.md CS-34)
TAG_DIR = os.path.join(ROOT, 'kubejs', 'data', 'creativeatmosphere', 'tags', 'items', 'physics')
OUT_LEFTOVERS = os.path.join(ROOT, 'feature_writeup', 'item_physics_leftovers.csv')
P = 'creativeatmosphere:physics/'

# --------------------------------------------------------------------------------------------------------
# Families. water: skim (rests on the surface), float (dips, rises), sink. fire: burn (fire and lava destroy),
# fireproof (survives fire, lava destroys), lavaproof (survives both; floats on lava under the density tweak).
# Order matters only for the doc; matching order is RUNGS below.
# --------------------------------------------------------------------------------------------------------
FAMILIES = collections.OrderedDict([
	('explosive',  dict(water='sink',  fire='burn',      note='burn transform: explodes, blast 1.0, no block damage (R19, D3)')),
	('lavaproof',  dict(water='sink',  fire='lavaproof', note='obsidian, nether and end stone, quartz, diamond, netherite, code fire-resistant blocks (R29), specials (R31, R34); was refractory (R33); stony blocks narrowed by P7')),
	('lavaproof_float', dict(water='float', fire='lavaproof', note='code fire-resistant non-block items (R29), purpur (R31), manaweave (R35), floating specials (R34)')),
	('stone',      dict(water='sink',  fire='fireproof', note='overworld stone, cobblestone, deepslate, overworld ores, stone tools, dead coral (P7, R31)')),
	('metal',      dict(water='sink',  fire='fireproof', note='ingots, plates, metal blocks, metal parts and tools, Create components (R12), compasses (R31)')),
	('machine',    dict(water='sink',  fire='fireproof', note='composite devices: circuits, storage, computers, electronics, redstone components (R3)')),
	('masonry',    dict(water='sink',  fire='fireproof', note='fired clay, bricks, terracotta, concrete, tiles, plaster, sandstone, smooth stone (R6)')),
	('earth',      dict(water='sink',  fire='fireproof', note='sand, gravel, dirt, mud, clay, ash, soot, soul sand, loose mineral')),
	('gem',        dict(water='sink',  fire='lavaproof', note='gems, their shards, clusters, buds, storage and budding blocks: items skim on lava, blocks dip then rise (P11, P20)')),
	('crystal',    dict(water='sink',  fire='fireproof', note='other crystals, gem tools and decor, nether geode crystals, prismarine (R6, P20)')),
	('glass',      dict(water='sink',  fire='burn',      note='burn transform: dirty glass')),
	('container',  dict(water='sink',  fire='fireproof', note='bottles, potions, buckets, jars, cans, bottled drinks, empty ones too (R9)')),
	('powder',     dict(water='sink',  fire='fireproof', note='dense powders: redstone, glowstone, metal dusts (D4)')),
	('fuel',       dict(water='sink',  fire='burn',      note='coal, charcoal, torches, campfires, redstone lamps (R10)')),
	('heavy_wood', dict(water='sink',  fire='burn',      note='treated wood (R11, no ash D2), crossbow, wooden shield, armor stand (R7)')),
	('coral',      dict(water='sink',  fire='burn',      note='living coral blocks, fans and plants: burn into their dead form (R31)')),
	('ice',        dict(water='float', fire='burn',      note='ice and snow (R2)')),
	('sculk',      dict(water='float', fire='fireproof', note='sculk blocks (R31)')),
	('wood',       dict(water='float', fire='burn',      note='burn transform: ash (R18); wooden and leather-free tools (R14)'),),
	('nether_wood', dict(water='float', fire='lavaproof', note='crimson and warped wood (R1); skims on lava (R17)')),
	('produce',    dict(water='float', fire='burn',      note='crops, fruit, vegetables, mushrooms, kelp, gourds')),
	('food',       dict(water='float', fire='burn',      note='prepared food not in a container: jello, ice cream, feasts, pies (R15)')),
	('organic',    dict(water='float', fire='burn',      note='mob drops: bone, flesh, hide, leather gear, slime, shell, horn; belts (R12, D1)')),
	('packed',     dict(water='float', fire='burn',      note='storage forms of skim items: bales, sacks, petal blocks (R13, R27)')),
	('foliage',    dict(water='skim',  fire='burn',      note='leaves, flowers, petals, seeds, grass, saplings, vines')),
	('fiber',      dict(water='skim',  fire='burn',      note='wool, cloth, string, paper, books, feathers, hats')),
	('light_powder', dict(water='skim', fire='burn',     note='flour, sugar, bone meal, sawdust, pollen')),
	('ethereal',   dict(water='skim',  fire='lavaproof', note='light magic: ectoplasm, phantom membrane, pixie dust, ghast tear, souls (R41, R45)')),
	('technical',  dict(water='sink',  fire='burn',      note='spawn eggs, debug and creative-only items')),
	('unclassified', dict(water='sink', fire='burn',     note='no rung matched: listed for the owner (R20)')),
])
# skim families: the physics/skims tag. LAVAPROOF_FAMILIES: survive lava. physics/lava_sinks (P8: heavy lava survivors
# that dip, then rise and rest on the surface) = the block items of the lavaproof and gem families plus every block item fire
# resistant by its own code (R29; the netherite block too).
SKIM_FAMILIES = ('foliage', 'fiber', 'light_powder', 'ethereal')
LAVAPROOF_FAMILIES = ('lavaproof', 'lavaproof_float', 'nether_wood', 'gem', 'ethereal')

# ---- P7: which stony and mineral blocks survive lava ------------------------------------------------------
# Block items: only obsidian (and crying), nether stone (netherrack, basalt, blackstone, nether bricks, quartz blocks),
# end stone and its bricks, and purpur survive; overworld stone, deepslate, masonry, gem and metal blocks do not.
# A whole token of the id path decides (a trailing s / es is allowed).
LAVA_BLOCK_WORDS = set(('obsidian crying netherrack basalt blackstone nether quartz end endstone purpur magma debris '
						'netherite shulker scoria scorchia nylium respawn lodestone beacon conduit dragon blaze').split())
GEM_BLOCK_WORDS = set('diamond'.split())       # a gem block named after a lavaproof gem: crystal (P7)
# Non-block items named after overworld stone: stone family (loose gems keep theirs, decision Q1)
STONE_ITEM_WORDS = set(('stone rock rocky cobble cobblestone andesite granite diorite deepslate calcite tuff dripstone '
						'limestone slate marble shingle flint gabbro myonite jasper pebble').split())

# ---- rung 0: owner rulings by id token (beat tags and block material; item_physics.md 9.6) ---------------
# (family, words, unless): a whole token of the id path is in words (a trailing s / es is allowed) and no token is in
# unless. PHRASES: a run of tokens anywhere in the path.
RULING_RULES = [
	('explosive', 'tnt dynamite gunpowder explosive bomb grenade nitro rocket blasting', 'lens stand generator'),   # R19
	('fuel', 'coal charcoal coke torch campfire', 'ore brick tile chiseled pillar slab stair wall generator'),          # R10
	('machine', 'repeater comparator observer piston dispenser dropper lever daylight', ''),                         # audit misfile
	('heavy_wood', 'treated', ''),                                                                                      # R11
	('food', 'jello feast pie', 'cauldron canned can bottle bottled jar'),                                              # R15
	('packed', 'bale hay', 'rug carpet'),                                                                               # R13
]
RULING_PHRASES = [('food', 'ice_cream'), ('explosive', 'fire_charge'), ('explosive', 'powder_charge'),
				  ('explosive', 'black_powder'), ('fuel', 'redstone_lamp')]

# ---- rung 0b: gear by the material in its name (R7, R8, R14; not block items) ------------------------------------
GEAR_WORDS = set(('sword pickaxe axe shovel hoe paxel knife dagger hammer mace spear saber sabre sickle scythe club '
				  'katana cleaver halberd glaive battleaxe excavator helmet chestplate leggings boots bow crossbow '
				  'shield trident').split())
# gear with no material word: shields and crossbows are wood bound with iron (R7: sink, burn), a trident sinks (R8)
GEAR_NO_MATERIAL = {'shield': 'heavy_wood', 'crossbow': 'heavy_wood', 'trident': 'metal', 'bow': 'wood'}

# ---- R12: Create's stone decoration keeps its stone family; every other Create item is a component ---------------
CREATE_STONE_WORDS = set(('cut polished pillar layered brick bricks slab stairs wall small asurine crimsite ochrum '
						  'veridium scoria scorchia limestone').split())

# ---- R13: compacted forms of skim items float instead of skimming --------------------------------------------------
PACKED_WORDS = set('sack bale'.split())                     # any item
PACKED_BLOCK_WORDS = set('block bag crate bundle compressed packed'.split())   # block items only

# ---- rung 1: tags (first family whose tag the item carries) --------------------------------------------
TAG_RULES = [
	('explosive',  ['forge:gunpowder', 'forge:dusts/gunpowder', 'forge:explosives']),
	('heavy_wood', ['forge:treated_wood']),
	('fuel',       ['minecraft:coals', 'forge:storage_blocks/coal', 'forge:storage_blocks/charcoal', 'forge:coal_coke',
					'forge:storage_blocks/coal_coke']),
	('crystal',    ['forge:storage_blocks/diamond']),                                                    # P7 gem block
	('lavaproof',  ['forge:obsidian', 'forge:end_stones', 'forge:netherrack', 'forge:gems/diamond',
					'forge:ingots/netherite', 'forge:storage_blocks/netherite', 'forge:nuggets/netherite',
					'minecraft:shulker_boxes', 'forge:ores_in_ground/netherrack']),
	('earth',      ['minecraft:soul_fire_base_blocks']),
	('stone',      ['forge:ores', 'forge:stone', 'forge:cobblestone', 'create:stone_types', 'forge:ores_in_ground/stone',
					'forge:ores_in_ground/deepslate']),                                                     # P7
	('nether_wood', ['minecraft:non_flammable_wood']),
	('wood',       ['minecraft:planks', 'minecraft:logs', 'minecraft:wooden_slabs', 'minecraft:wooden_stairs',
					'minecraft:wooden_fences', 'minecraft:wooden_doors', 'minecraft:wooden_trapdoors',
					'minecraft:wooden_buttons', 'minecraft:wooden_pressure_plates', 'forge:fence_gates/wooden',
					'minecraft:signs', 'minecraft:boats', 'forge:chests/wooden', 'forge:rods/wooden',
					'forge:barrels/wooden', 'farmersdelight:cabinets', 'create:scrap_wood_small']),
	('glass',      ['forge:glass', 'forge:glass_panes', 'quark:shards']),
	('masonry',    ['minecraft:terracotta', 'forge:concrete', 'forge:bricks']),
	('earth',      ['forge:sand', 'forge:gravel', 'minecraft:dirt', 'forge:concrete_powders', 'forge:clay']),
	('ice',        ['minecraft:ice', 'minecraft:snow']),
	('container',  ['forge:buckets', 'forge:bottles', 'creativedelight:food_type/canned',
					'creativedelight:food_type/drink']),
	('metal',      ['forge:ingots', 'forge:nuggets', 'forge:plates', 'forge:gears', 'forge:wires', 'forge:raw_materials',
					'forge:storage_blocks/raw', 'minecraft:rails', 'minecraft:anvil', 'forge:sheetmetals',
					'forge:rods/all_metal', 'forge:scaffoldings', 'create:casing']),
	('crystal',    ['forge:gems', 'forge:storage_blocks/amethyst', 'forge:storage_blocks/emerald']),
	('light_powder', ['forge:dyes', 'forge:flour', 'forge:sugar', 'forge:dusts/sugar', 'forge:dusts/wheat',
					  'forge:dusts/flour', 'forge:salt']),
	('powder',     ['forge:dusts']),
	('metal',      ['minecraft:music_discs']),
	('foliage',    ['minecraft:leaves', 'minecraft:saplings', 'minecraft:flowers', 'forge:seeds', 'minecraft:small_flowers',
					'minecraft:tall_flowers']),
	('fiber',      ['minecraft:wool', 'forge:wool', 'minecraft:wool_carpets', 'minecraft:beds', 'forge:string',
					'minecraft:banners', 'forge:feathers', 'forge:paper', 'forge:books', 'minecraft:candles',
					'forge:fabric_hemp', 'forge:cloth']),
	('organic',    ['forge:leather', 'forge:bones', 'forge:slimeballs', 'forge:eggs', 'minecraft:fishes',
					'forge:raw_fishes', 'forge:rope', 'forge:hides']),
	('produce',    ['forge:crops', 'forge:fruits', 'forge:vegetables', 'forge:mushrooms', 'forge:berries', 'forge:grain',
					'forge:nuts']),
	('food',       ['creativedelight:food_type']),
	('technical',  ['forge:spawn_eggs']),
]
# tag prefixes: an item tag equal to or under one of these matches (forge:ingots/iron matches forge:ingots)

# ---- rung 3: block Material (from /dumpphysics) ---------------------------------------------------------
MATERIAL_RULES = {
	'EXPLOSIVE': 'explosive', 'STONE': 'stone', 'METAL': 'metal', 'HEAVY_METAL': 'metal', 'PISTON': 'metal',
	'GLASS': 'glass', 'BUILDABLE_GLASS': 'glass', 'AMETHYST': 'crystal', 'SHULKER_SHELL': 'lavaproof',
	'SAND': 'earth', 'DIRT': 'earth', 'CLAY': 'earth', 'GRASS': 'earth',
	'ICE': 'ice', 'ICE_SOLID': 'ice', 'SNOW': 'ice', 'TOP_SNOW': 'ice', 'POWDER_SNOW': 'ice',
	'WOOD': 'wood', 'BAMBOO': 'wood', 'NETHER_WOOD': 'nether_wood',
	'WOOL': 'fiber', 'CLOTH_DECORATION': 'fiber', 'WEB': 'fiber',
	'PLANT': 'foliage', 'REPLACEABLE_PLANT': 'foliage', 'REPLACEABLE_FIREPROOF_PLANT': 'foliage',
	'WATER_PLANT': 'foliage', 'REPLACEABLE_WATER_PLANT': 'foliage', 'LEAVES': 'foliage', 'MOSS': 'foliage',
	'BAMBOO_SAPLING': 'foliage', 'VEGETABLE': 'produce', 'CACTUS': 'produce', 'SPONGE': 'organic', 'EGG': 'organic',
	'FROGSPAWN': 'organic', 'FROGLIGHT': 'organic', 'CAKE': 'food', 'SCULK': 'sculk',
}
# SoundType refines a STONE / DECORATION / modded material (machines on stone material, metal-sounding blocks)
SOUND_RULES = {
	'METAL': 'metal', 'COPPER': 'metal', 'ANVIL': 'metal', 'CHAIN': 'metal', 'LANTERN': 'metal',
	'NETHERITE_BLOCK': 'metal', 'ANCIENT_DEBRIS': 'lavaproof', 'LODESTONE': 'lavaproof',
	'GLASS': 'glass', 'WOOD': 'wood', 'LADDER': 'wood', 'SCAFFOLDING': 'wood', 'BAMBOO': 'wood',
	'WOOL': 'fiber', 'CANDLE': 'fiber', 'GRASS': 'foliage', 'CROP': 'produce', 'SAND': 'earth', 'GRAVEL': 'earth',
	'MUD': 'earth', 'ROOTED_DIRT': 'earth', 'SOUL_SAND': 'earth', 'SOUL_SOIL': 'earth', 'SNOW': 'ice',
	'AMETHYST': 'crystal', 'MUD_BRICKS': 'masonry', 'PACKED_MUD': 'masonry',
}

# ---- rung 4: gear (tier / armor material names) -----------------------------------------------------------
GEAR_RULES = [
	(r'netherite|dragon|echo|felsic|obsidian|blackstone|enderite|blazing|draco', 'lavaproof'),
	(r'diamond', 'lavaproof'),
	(r'leather|turtle|hide|scale|bone|chitin', 'organic'),
	(r'wood|bamboo|cloth|wool|straw', 'wood'),
	(r'gilded|iron|gold|copper|steel|chain|bronze|tin|silver|lead|nickel|alumin|brass|zinc|electrum|constantan|rose_gold|'
	 r'cast_iron|manasteel|terrasteel|elementium|uranium|invar|metal|osmium', 'metal'),
	(r'stone|flint|andesite|granite|diorite|deepslate', 'stone'),            # P7; R28 salvages
	(r'emerald|amethyst|quartz|ruby|sapphire|crystal|certus|fluix|gem', 'crystal'),
]

# ---- rung 5: id path tokens -----------------------------------------------------------------------------
# The id path is split on '_' and '/' into tokens. 'words' match a whole token (a trailing s / es is allowed),
# 'parts' match inside a token (compounds such as cobblestone, sandstone, flowerpot). First family wins.
NAME_RULES = [
	('technical',  dict(words='spawn debug creative test barrier jigsaw command structure',
						parts='spawn_egg')),
	('explosive',  dict(words='tnt dynamite gunpowder explosive bomb grenade nitro', parts='')),
	('container',  dict(words='bottle bottled bucket jar flask vial potion can canned canister thermos kettle '
							  'teapot mug cup tankard', parts='')),
	('lavaproof',  dict(words='netherite obsidian blackstone basalt netherrack magma blaze diamond quartz debris dragon '
							  'echo felsic scoria scorchia', parts='')),
	('stone',      dict(words='deepslate crimsite asurine veridium ochrum limestone marble slate andesite granite '
							  'diorite calcite tuff dripstone stone rock shingle cobble gabbro myonite jasper',
						 parts='stone rock')),
	('nether_wood', dict(words='crimson warped', parts='')),
	('glass',      dict(words='glass window lens pane', parts='glass')),
	('masonry',    dict(words='brick terracotta concrete tile ceramic porcelain plaster stucco pottery pot urn kiln '
							  'adobe mosaic shingles rune pavement azulejo well', parts='brick')),
	('earth',      dict(words='sand gravel dirt mud soil loam silt peat compost ash clay cinder soot salt', parts='')),
	('ice',        dict(words='ice snow frost frozen', parts='')),
	('crystal',    dict(words='emerald amethyst crystal ruby sapphire topaz jade opal gem certus fluix prismarine '
							  'geode celestite corundum myalite prism', parts='')),
	('light_powder', dict(words='flour sugar sawdust pollen pulp starch cocoa spice yeast', parts='')),
	('powder',     dict(words='dust powder redstone glowstone grit crushed', parts='')),
	('metal',      dict(words='iron steel copper brass zinc gold golden alumin aluminum aluminium lead silver nickel '
							  'tin bronze electrum constantan uranium invar cobalt osmium platinum metal locometal '
							  'ingot nugget plate gear cog cogwheel shaft casing pipe tank chain rail wire coil bolt '
							  'screw rivet valve pump gauge coin anvil cannon gun bullet ammo rifle pistol '
							  'cartridge girder scaffolding bars grate vent mesh catwalk lamp lantern bell sheetmetal '
							  'track bogey smithing template trim minecart shears', parts='metal steel')),
	('machine',    dict(words='circuit processor chip controller terminal monitor computer drive cell storage '
							  'interface panel cable bus module upgrade card sensor transmitter receiver battery '
							  'capacitor generator engine motor turbine machine assembler press crusher furnace '
							  'turret keycard camera detector reinforced alarm scanner drone robot printer '
							  'filter network', parts='')),
	('wood',       dict(words='oak spruce birch jungle acacia mangrove cherry aspen maple willow poise driftwood '
							  'azalea plank planks log wood wooden stick barrel crate chest cabinet shelf drawer '
							  'table chair bench stool desk counter cupboard wardrobe fence trapdoor door sign boat '
							  'raft oar bow arrow bowl basket frame easel cart wheel bamboo cork bark timber beam '
							  'rafter lattice trellis ladder crib dresser nightstand sofa couch furniture bookshelf '
							  'dreamwood livingwood blinds campfire framed', parts='wood plank')),
	('foliage',    dict(words='leaf leaves petal flower blossom bloom sapling seed grass fern vine moss lichen reed '
							  'rush lily tulip rose daisy orchid allium poppy clover bush shrub hedge ivy weed sprout '
							  'roots herb hay straw thatch cattail petals tobacco cigar cigarette', parts='flower')),
	('produce',    dict(words='apple berry berries fruit melon pumpkin carrot potato beetroot cabbage tomato onion '
							  'corn rice wheat grape banana mango lemon peach pear plum olive bean pea lettuce '
							  'cucumber squash gourd mushroom fungus truffle kelp seaweed cactus cane nut chestnut '
							  'walnut coconut vanilla garlic ginger chili eggplant zucchini leek radish turnip yam '
							  'kale spinach celery broccoli cauliflower asparagus artichoke hop hops barley oat rye',
						 parts='berry')),
	('food',       dict(words='bread cake pie cookie stew soup salad sandwich burger pizza pasta noodle roast '
							  'cooked fried baked grilled smoked dried jerky sausage ham bacon steak cutlet fillet '
							  'slice pudding tart muffin donut candy chocolate cheese butter cream jam jelly honey '
							  'syrup dumpling sushi taco wrap bun toast waffle pancake omelet meal dish feast '
							  'platter skewer dough batter crust biscuit cracker popsicle', parts='')),
	('organic',    dict(words='bone flesh meat beef pork porkchop chicken mutton venison duck goose fish cod salmon '
							  'shrimp crab squid tentacle hide leather pelt fur feather slime membrane scale scute '
							  'shell claw tooth teeth fang horn antler egg eye heart gland sac tongue tail wing beak '
							  'hoof wax honeycomb silk web coral belt saddle elytra skull head', parts='')),
	('fiber',      dict(words='wool carpet cloth fabric canvas cotton linen string rope thread twine hemp flax jute '
							  'sail banner flag curtain rug blanket quilt pillow cushion hammock tapestry bedspread '
							  'sheet hat cap hood scarf bandana paper book scroll map letter note label ticket '
							  'envelope parchment candle wick tag ribbon bed present sack bag', parts='')),
]


def _name_matcher(spec):
	words = spec['words'].split()
	parts = spec['parts'].split()
	wrx = re.compile(r'^(?:%s)(?:s|es)?$' % '|'.join(map(re.escape, words))) if words else None
	return wrx, parts


NAME_RE = [(fam, _name_matcher(spec)) for fam, spec in NAME_RULES]


# ---- rung 6: mod defaults (the family an item of this mod most likely is when nothing above matched) ------
MOD_DEFAULTS = {
	'ae2': 'machine', 'refinedstorage': 'machine', 'pneumaticcraft': 'machine', 'computercraft': 'machine',
	'advancedperipherals': 'machine', 'projectred_core': 'machine', 'projectred_transmission': 'machine',
	'projectred_integration': 'machine', 'projectred_fabrication': 'machine', 'projectred_illumination': 'machine',
	'securitycraft': 'machine', 'appbot': 'machine', 'createappliedkinetics': 'machine', 'cccbridge': 'machine',
	'controlengineering': 'machine', 'cloudstorage': 'machine', 'prettypipes': 'machine',
	'physics_gun_mod': 'machine', 'ricksportalgun': 'machine', 'appliedcooking': 'machine',
	'create': 'metal', 'create_dd': 'metal', 'createaddition': 'metal', 'createdeco': 'metal', 'design_decor': 'metal',
	'railways': 'metal', 'vintageimprovements': 'metal', 'immersiveengineering': 'metal', 'immersivepetroleum': 'metal',
	'immersiveposts': 'metal', 'more_immersive_wires': 'metal', 'oldguns': 'metal', 'everythingcopper': 'metal',
	'metalfences': 'metal', 'littlelogistics': 'metal', 'create_things_and_misc': 'metal', 'create_factory': 'metal',
	'create_power_loader': 'metal', 'create_enchantment_industry': 'metal', 'extendedgears': 'metal',
	'bellsandwhistles': 'metal', 'creategoggles': 'metal', 'compressedcreativity': 'metal', 'dustrial_decor': 'metal',
	'lightmanscurrency': 'metal', 'blocky_siege': 'metal', 'immersive_armors': 'metal', 'iron_fishing_rods': 'metal',
	'create_tweaked_controllers': 'metal', 'create_mechanical_extruder': 'metal', 'littlecontraptions': 'metal',
	'enderstorage': 'lavaproof', 'dragonloot': 'lavaproof', 'felsic_gear': 'lavaproof',
	'simplehats': 'fiber', 'comforts': 'fiber', 'bedspreads': 'fiber', 'scholar': 'fiber',
	'fantasyfurniture': 'wood', 'handcrafted': 'wood', 'another_furniture': 'wood',
	'storagedrawers': 'wood', 'everycomp': 'wood', 'dramaticdoors': 'wood', 'boatload': 'wood', 'astikorcarts': 'wood',
	'decorative_blocks': 'wood', 'storagedelight': 'wood', 'interiors': 'wood',
	'architects_palette': 'stone', 'davebuildingmod': 'stone', 'redeco': 'stone',
	'clayworks': 'masonry', 'mosaic_masonry': 'masonry',
	'farmersdelight': 'food', 'fruitsdelight': 'food', 'vintagedelight': 'food', 'delightful': 'food',
	'neapolitan': 'food', 'create_confectionery': 'food', 'veggiesdelight': 'food', 'miners_delight': 'food',
	'hostiledelight': 'food', 'ends_delight': 'food', 'rusticdelight': 'food', 'farmersrespite': 'food',
	'abnormals_delight': 'food', 'oceanic_delight': 'food', 'goldenfood': 'food', 'canned_goods': 'container',
	'brewinandchewin': 'food', 'cookingforblockheads': 'metal', 'moredelight': 'food', 'nethersdelight': 'food',
	'fungidelight': 'food', 'create_central_kitchen': 'food', 'endersdelight': 'food', 'corn_delight': 'food',
	'alexsdelight': 'food', 'oceansdelight': 'food', 'quarkdelight': 'food', 'berry_good': 'food',
	'solapplepie': 'food', 'refinedcooking': 'food', 'framedblocks': 'wood', 'creativeframes': 'wood', 'copycats': 'metal', 'the_dirty_stuff': 'foliage', 'vinery': 'food', 'tobacconistmod': 'foliage',
	'colored_water': 'container', 'ppfluids': 'container', 'splash_milk': 'container', 'potionbundles': 'container',
	'floralench': 'foliage', 'bushierflowers': 'foliage', 'buzzier_bees': 'organic', 'alexsmobs': 'organic',
	'alexsabnormalities': 'organic', 'untitledduckmod': 'organic', 'upgrade_aquatic': 'organic',
	'exposure': 'machine', 'exposure_expanded': 'machine', 'exposure_polaroid': 'fiber', 'exposureextras': 'fiber',
	'geode': 'crystal', 'create_crystal_clear': 'glass', 'glow_ink_plus': 'organic',
}

# ---- rung 6a: owner rulings by mod (item_physics.md 9.6.1 R35, R36), before the mod defaults ----------------------
# mod -> (default or None, [(regex on the id path, family), ...]). Only items no earlier rung placed reach this rung
# (rung 'mod_ruling'); they leave the leftovers CSV. A mod with default None falls through to MOD_DEFAULTS (and stays
# a leftover) when no regex matches. Items an earlier rung placed are corrected in tools/item_physics_overrides.csv.
MOD_RULINGS = {
	# R35
	'botania': (None, [
		(r'^(flight_tiara|(aura|magnet|mana)_ring_greater|super_(cloud|lava)_pendant|laputa_shard|astrolabe|tiny_planet|'
		 r'(auto_)?crafting_halo|spawner_mover|(holy|unholy|balance)_cloak|ancient_will_.*|life_essence|mana_pearl|'
		 r'black_hole_talisman)$', 'lavaproof'),                                             # R34, R35 endgame
		(r'^manaweave_(helmet|chestplate|leggings|boots)$', 'lavaproof_float'),
		(r'^((aura|magnet|mana|dodge|mining|pixie|reach|swap|water)_ring|(cloud|lava|blood)_pendant|'
		 r'(diva|goddess)_charm|itemfinder|monocle|[a-z_]+_rod)$', 'metal'),                  # other baubles and rods
		(r'^(cosmetic_.*|invisibility_cloak|lexicon|pattern_.*|phantom_ink)$', 'fiber'),
		(r'^(living_root|black_lotus|blacker_lotus|twig_wand)$', 'foliage'),
		(r'^virus_.*$', 'organic'),
		(r'^pebble$', 'earth'),
		(r'^fertilizer$', 'light_powder'),
		(r'^cacophonium$', 'wood'),
	]),
	'powergrid': ('machine', []),
	'mca': (None, [
		(r'ring', 'metal'), (r'baby', 'organic'), (r'^bouquet$', 'foliage'),
		(r'^(blueprint|civil_registry|family_tree)$', 'fiber'), (r'^(comb|whistle|staff_of_life)$', 'wood'),
	]),
	'creativeequipment': (None, [(r'stepstool$', 'wood'), (r'^air_brake$', 'lavaproof_float')]),   # Air Brake: dragon gear
	'yuushya': (None, [(r'_item$', 'technical'), (r'^shimmering_pearl$', 'crystal'), (r'^the_encyclopedia$', 'fiber')]),
	# R36
	'refinedstorage': ('machine', []),
	'projectred_core': ('machine', []), 'projectred_illumination': ('machine', []),
	'projectred_integration': ('machine', []), 'projectred_fabrication': ('machine', []),
	'projectred_transmission': ('machine', []),
	'ae2': ('machine', [(r'paint_ball$', 'organic'), (r'^(guide|[a-z_]*pattern)$', 'fiber'),
						(r'^(formation|annihilation)_core$', 'lavaproof')]),                        # cores: R34
	'pneumaticcraft': ('machine', [(r'^bandage$', 'fiber'), (r'^sourdough$', 'food'), (r'^glycerol$', 'container'),
								   (r'^crop_support$', 'wood'), (r'^spawner_core$', 'lavaproof')]),   # core: R34
	'securitycraft': ('machine', [(r'^(sc_manual|briefcase)$', 'fiber')]),
	'itemfilters': ('fiber', []),
	'littlelogistics': ('metal', []),
	'immersiveengineering': ('metal', [(r'^(bannerpattern_.*|blueprint|earmuffs|glider)$', 'fiber'),
									   (r'^fake_icon_', 'technical'), (r'^fertilizer$', 'light_powder'),
									   (r'^graphite_electrode$', 'lavaproof')]),
	'oldguns': ('metal', [(r'^(long_match|fuse)$', 'fiber'), (r'^gunners_quadrant$', 'wood')]),
	'vintageimprovements': ('metal', []),
	'create_dd': ('metal', [(r'rubber$', 'organic'), (r'^(refined_radiance|chromatic_compound)$', 'crystal')]),
	'create': (None, [(r'^(refined_radiance|chromatic_compound)$', 'crystal')]),
	'immersive_armors': (None, [(r'^(heavy|warrior|steampunk)_', 'metal'), (r'^robe_', 'fiber'),
								(r'^(divine|wither)_', 'lavaproof')]),
	'alexsmobs': ('organic', [(r'dimensional_carver', 'lavaproof'), (r'^(animal_dictionary|falconry_glove.*)$', 'fiber'),
							  (r'^blood_sprayer$', 'container'),
							  (r'^(void_worm_mandible|skreecher_soul)$', 'lavaproof_float')]),     # R34 relics
	# Delightful knives by material (R14, R28): fire knives (delightful:fire_knives) and dragon / End metals lavaproof,
	# gems crystal, Botania livingwood wood, the rest metal; Warden knife R34
	'delightful': (None, [
		(r'^(blazing|fiery|kiwano|draco_arcanus|enderite|warden)_knife$', 'lavaproof'),
		(r'^(experience|lapis_lazuli|onyx|utherium)_knife$', 'crystal'),
		(r'^living_knife$', 'wood'),
		(r'_knife$', 'metal'),
		(r'^matcha$', 'light_powder'),
	]),
	'wardrobe': ('fiber', []),
	'fairylights': ('fiber', []),
	'chalk': ('masonry', []),
	'redeco': (None, [(r'upholstery$', 'fiber'), (r'^hammer$', 'metal')]),
	'exposure': (None, [(r'(film|slide)$', 'fiber')]),
	'exposure_expanded': ('fiber', []),                                 # every leftover is a film or a slide
	'exposure_polaroid': (None, [(r'(film|slide)$', 'fiber')]),
}
MOD_RULINGS_RX = {m: (d, [(re.compile(rx), f) for rx, f in rules]) for m, (d, rules) in MOD_RULINGS.items()}

GEAR_FILES = ('gear/tools.json', 'gear/armor.json')


def removed_ids():
	"""Item ids in the pack's removed-item list (dict keys resolved through item_dict.js)."""
	sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
	import pack_paths as PP
	_, key_val, _ = PP.parse_item_dict(PP.ITEM_DICT)
	return {key_val[k] for k in PP.removed_item_keys() if k in key_val}


def known_ids():
	"""Every item id the item dict names."""
	import pack_paths as PP
	return set(PP.parse_item_dict(PP.ITEM_DICT)[1].values())


def load(rel, default=None):
	path = os.path.join(EXP, rel)
	if not os.path.exists(path):
		return default
	with open(path) as fh:
		return json.load(fh)


def tag_family(tags):
	for fam, prefixes in TAG_RULES:
		for t in tags:
			for p in prefixes:
				if t == p or t.startswith(p + '/'):
					return fam, '#' + t
	return None


def name_family(item_id):
	tokens = [t for t in re.split(r'[_/]', item_id.split(':', 1)[1]) if t]
	for fam, (wrx, parts) in NAME_RE:
		for t in tokens:
			if wrx and wrx.match(t):
				return fam, t
		for t in tokens:
			for p in parts:
				if p in t:
					return fam, t
	return None


def current_behaviour(item_id, phys_tags, dump_row):
	"""What a dropped stack does today: (water, fire, lava survive) from the live dump, else from the tags."""
	if dump_row is not None and 'survivesLava' in dump_row:
		water = 'float' if dump_row.get('floats') else 'sink'
		if dump_row['survivesLava']:
			fire = 'lavaproof'
		elif dump_row.get('survivesFire'):
			fire = 'fireproof'
		else:
			fire = 'burn'
		return water, fire
	water = 'sink' if item_id in phys_tags['sinks'] else ('float' if item_id in phys_tags['floats'] else 'sink')
	fire = 'lavaproof' if item_id in phys_tags['lavaproof'] else ('fireproof' if item_id in phys_tags['fireproof'] else 'burn')
	return water, fire


def tokens_of(item_id):
	return [t for t in re.split(r'[_/]', item_id.split(':', 1)[1]) if t]


def _word_in(tokens, words):
	for t in tokens:
		if t in words or (t.endswith('s') and t[:-1] in words) or (t.endswith('es') and t[:-2] in words):
			return t
	return None


def ruling_family(item_id):
	"""Rung 0: the owner's rulings that beat tags and block material (item_physics.md 9.6)."""
	path = item_id.split(':', 1)[1]
	toks = tokens_of(item_id)
	for fam, phrase in RULING_PHRASES:
		if re.search(r'(^|[_/])%s($|[_/])' % re.escape(phrase), path):
			return fam, phrase
	for fam, words, unless in RULING_RULES:
		hit = _word_in(toks, set(words.split()))
		if hit and not _word_in(toks, set(unless.split())):
			return fam, hit
	return None


def gear_name_family(item_id, block):
	"""Rung 0b: a tool, weapon or armor piece takes the family of the material in its name (R7, R8, R14)."""
	if block:
		return None
	toks = tokens_of(item_id)
	gear = [t for t in toks if t in GEAR_WORDS]
	if not gear:
		return None
	rest = '_'.join(t for t in toks if t not in GEAR_WORDS)
	for rx, fam in GEAR_RULES:
		if rest and re.search(rx, rest):
			return fam, '%s %s' % (rest, gear[-1])
	if gear[-1] in GEAR_NO_MATERIAL:
		return GEAR_NO_MATERIAL[gear[-1]], gear[-1]
	return None


def packed(item_id, tags, block):
	"""R13: a heavy packed form (bale, sack, storage block) of a skim item."""
	toks = set(tokens_of(item_id))
	if toks & PACKED_WORDS:
		return True
	if block and (toks & PACKED_BLOCK_WORDS or any(t.startswith('forge:storage_blocks') for t in tags)):
		return True
	return False


class Overrides:
	"""tools/item_physics_overrides.csv: match (an item id, '#tag', 'mod:*' or '~regex' on the full id), family,
    reason. Ids beat tags, tags beat mods and regexes, rows of a kind in file order. With family_col None (the R50
    exclude list, match and reason only) every row maps to 'exclude'."""

	def __init__(self, path, family_col='family'):
		self.ids, self.tags, self.mods, self.rx = {}, [], {}, []
		self.rows = 0
		if not os.path.exists(path):
			return
		with open(path, newline='', encoding='utf-8') as fh:
			for row in csv.DictReader(fh):
				m = (row.get('match') or '').strip()
				fam = (row.get(family_col) or '').strip() if family_col else 'exclude'
				if not m or m.startswith('//'):
					continue
				if family_col and fam not in FAMILIES:
					sys.exit('%s: unknown family %r for %s' % (os.path.relpath(path, ROOT), fam, m))
				self.rows += 1
				if m.startswith('#'):
					self.tags.append((m[1:], fam))
				elif m.startswith('~'):
					self.rx.append((re.compile(m[1:]), fam, m))
				elif m.endswith(':*'):
					self.mods[m[:-2]] = fam
				else:
					self.ids[m] = fam

	def lookup(self, item_id, tags):
		if item_id in self.ids:
			return self.ids[item_id], item_id
		for t, fam in self.tags:
			if t in tags:
				return fam, '#' + t
		mod = item_id.split(':', 1)[0]
		if mod in self.mods:
			return self.mods[mod], mod + ':*'
		for rx, fam, m in self.rx:
			if rx.search(item_id):
				return fam, m
		return None


def is_fire_resistant(dump_row, gear_row):
	fire_res = (dump_row or {}).get('fireResistant')
	if fire_res is None and gear_row is not None:
		fire_res = gear_row.get('fireResistant')
	return bool(fire_res)


def classify(item_id, tags, dump_row, gear_row, overrides):
	"""(family, rung, evidence). Rungs: override, fire resistance (R29), ruling (9.6 name rules), gear name, tag, block
    material/sound, gear tier, edible, name token, mod ruling (R35, R36), mod default, none. Then R12 (Create
    components), R13 (packed skim items) and P7 (which stony blocks survive lava). R27 (storage forms follow their
    contents) and the KubeJS incompletes run after every item has a family (follow_contents)."""
	mod = item_id.split(':', 1)[0]
	block = bool((dump_row or {}).get('blockItem'))
	hit = overrides.lookup(item_id, tags)
	if hit:
		return hit[0], 'override', hit[1]
	if is_fire_resistant(dump_row, gear_row):
		# R29: every item fire resistant by its own code is lavaproof; block items sink in water, the rest float
		return ('lavaproof' if block else 'lavaproof_float'), 'fire_resistant', 'Item#isFireResistant'
	fam, rung, ev = _classify(item_id, tags, dump_row, gear_row, block)
	if mod == 'create' and (FAMILIES[fam]['water'] in ('float', 'skim') and fam not in ('food', 'produce', 'organic')
							or fam in ('lavaproof', 'stone') and rung != 'tag'
							and not set(tokens_of(item_id)) & CREATE_STONE_WORDS):
		return 'metal', rung + '+R12', ev               # every Create component sinks and is fireproof (R12)
	if fam in SKIM_FAMILIES and packed(item_id, tags, block):
		return 'packed', rung + '+R13', ev
	p7 = p7_family(item_id, fam, block, rung)
	if p7 != fam:
		return p7, rung + '+P7', ev
	return fam, rung, ev


def p7_family(item_id, fam, block, rung):
	"""P7: among stony and mineral blocks only obsidian, nether stone, end stone and purpur survive lava. A lavaproof
    block without a lava word becomes stone (a gem block crystal); a stone or masonry block with one (end stone
    bricks, modded nether bricks) becomes lavaproof. A non-block item named after overworld stone is stone; loose gems
    keep their family (Q1). Mod rulings are the owner's and stay."""
	if rung in ('mod_ruling',):
		return fam
	toks = tokens_of(item_id)
	words = set(toks) | set(t[:-1] for t in toks if t.endswith('s')) | set(t[:-2] for t in toks if t.endswith('es'))
	if 'certus' in words:
		return fam
	if fam == 'lavaproof':
		if block:
			if words & LAVA_BLOCK_WORDS:
				return fam
			return 'crystal' if words & GEM_BLOCK_WORDS else 'stone'
		if words & STONE_ITEM_WORDS and not words & (LAVA_BLOCK_WORDS | GEM_BLOCK_WORDS | {'echo', 'felsic'}) \
				or any('stone' in t and t not in ('redstone', 'glowstone') for t in toks) and not words & LAVA_BLOCK_WORDS:
			return 'stone'
		return fam
	if fam in ('stone', 'masonry') and block and words & LAVA_BLOCK_WORDS:
		return 'lavaproof'
	return fam


def mod_ruling(item_id):
	"""Rung 6a: the owner's per-mod rulings (R35, R36)."""
	mod, path = item_id.split(':', 1)
	if mod not in MOD_RULINGS_RX:
		return None
	default, rules = MOD_RULINGS_RX[mod]
	for rx, fam in rules:
		if rx.search(path):
			return fam, rx.pattern
	if default:
		return default, mod
	return None


# R27: storage forms (block items) follow the item they store; a skim content makes them packed (float). Only organic,
# plant, food and fuel contents carry over: mineral blocks keep their own family (P7: gem and metal blocks burn in lava).
R27_CONTENT_FAMILIES = ('produce', 'food', 'organic', 'packed', 'foliage', 'fiber', 'light_powder', 'wood', 'nether_wood',
						'ice', 'explosive', 'fuel', 'container', 'coral', 'sculk')
STORAGE_WORDS = set('crate crates sack sacks bag bags bale bales basket baskets bundle compressed compacted block'.split())


def follow_contents(results, by_path):
	"""Second pass: R27 storage forms and the KubeJS incompletes (R35: they follow their output)."""
	changed = 0
	for iid, r in results.items():
		if r['rung'] in ('override', 'fire_resistant') or (r['family'] in ('machine', 'metal') and r['block']):
			continue                                    # R27 does not turn a device or metal block into its contents
		mod, path = iid.split(':', 1)
		target, why = None, None
		if mod == 'kubejs' and path.startswith('incomplete_'):
			target, why = path[len('incomplete_'):], 'R35 output'
		elif r['block']:
			toks = [t for t in re.split(r'[_/]', path) if t]
			rest = [t for t in toks if t not in STORAGE_WORDS]
			if rest and len(rest) < len(toks):
				target, why = '_'.join(rest), 'R27 contents'
		if not target:
			continue
		cands = [c for c in by_path.get(target, []) if c != iid and not c.startswith('kubejs:')]
		if not cands:
			continue
		cands.sort(key=lambda c: (c.split(':', 1)[0] != mod, c.split(':', 1)[0] != 'minecraft',
								  results[c]['block'], c))
		src = cands[0]
		fam = results[src]['family']
		if fam in ('technical', 'unclassified') or (why.startswith('R27') and fam not in R27_CONTENT_FAMILIES):
			continue
		if why.startswith('R27') and fam in SKIM_FAMILIES:
			fam = 'packed'
		if fam != r['family'] or why.startswith('R35'):
			r['family'], r['rung'], r['evidence'] = fam, why.split()[0], src
			changed += 1
	return changed


def _classify(item_id, tags, dump_row, gear_row, block):
	mod = item_id.split(':', 1)[0]
	hit = ruling_family(item_id)
	if hit:
		return hit[0], 'ruling', hit[1]
	hit = gear_name_family(item_id, block)
	if hit:
		return hit[0], 'gear_name', hit[1]
	hit = tag_family(tags)
	if hit:
		return hit[0], 'tag', hit[1]
	if dump_row and block:
		mat, snd = dump_row.get('material'), dump_row.get('sound')
		fam = SOUND_RULES.get(snd) if mat in (None, 'STONE', 'DECORATION', 'modded') else None
		if fam is None:
			fam = MATERIAL_RULES.get(mat)
		if fam:
			# a STONE-material block named like a brick or a machine is masonry / machine, not natural stone
			if fam == 'stone' and mat == 'STONE':
				nh = name_family(item_id)
				if nh and nh[0] in ('masonry', 'machine', 'metal', 'crystal', 'glass'):
					return nh[0], 'material+name', 'STONE + ' + nh[1]
			return fam, 'material', '%s/%s' % (mat, snd)
	gear_name = ((gear_row or {}).get('material') or '') + ' ' + str((dump_row or {}).get('tier') or '') + ' ' + \
		str((dump_row or {}).get('armorMaterial') or '')
	if gear_name.strip():
		for rx, fam in GEAR_RULES:
			if re.search(rx, gear_name.lower()):
				return fam, 'gear', gear_name.strip()
	if (dump_row or {}).get('edible'):
		nh = name_family(item_id)
		if nh and nh[0] in ('container', 'produce', 'organic'):
			return nh[0], 'edible+name', nh[1]
		return 'food', 'edible', 'Item#isEdible'
	nh = name_family(item_id)
	if nh:
		return nh[0], 'name', nh[1]
	hit = mod_ruling(item_id)
	if hit:
		return hit[0], 'mod_ruling', hit[1]
	if mod in MOD_DEFAULTS:
		return MOD_DEFAULTS[mod], 'mod_default', mod
	if (dump_row or {}).get('burnTime'):
		return 'wood', 'fuel', 'burn time %s' % dump_row['burnTime']
	return 'unclassified', 'none', ''


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('--check', action='store_true', help='exit 1 when any item is unclassified')
	ap.add_argument('--lint', action='store_true', help='write nothing; exit 1 when an item of the dump is unclassified '
					'or in no family tag and not on the exclude list (R50, check_all item_physics_unruled)')
	ap.add_argument('--report-only', action='store_true', help='write the report and the JSON only, not the family tags')
	ap.add_argument('--list-limit', type=int, default=25, help='items listed per mod in the gap tables')
	args = ap.parse_args()

	items = {}
	for f in sorted(glob.glob(os.path.join(EXP, 'items_by_mod', '*.json'))):
		for iid in json.load(open(f))['items']:
			items[iid] = os.path.basename(f)[:-5]
	if not items:
		sys.exit('no kubejs/exported/items_by_mod/ - run /dumpitemsbymod (or /dumpall)')
	overrides = Overrides(OVERRIDES)
	# Exact-id override rows of a dumped mod whose item is newer than the dump (the in-tree mods add items between
	# dumps; IP-65: four witch hats, a spawn egg): ruled as if dumped, until the next /dumpall lists them.
	mods = set(items.values())
	for iid in overrides.ids:
		# our own mods count as dumped: creativecompat had no item of its own before the pet beds
		if iid not in items and (iid.split(':', 1)[0] in mods or iid.startswith('creative')):
			items[iid] = iid.split(':', 1)[0]
	# items the pack removes (global.removedItems, kubejs/startup_scripts/removed/removed_items.js) get no family:
	# not in the family tags, the JSON or the leftovers
	removed = removed_ids()
	# items a swap list replaced for good are gone; a dump older than the swap still names them
	import food_catalog
	for iid in food_catalog.replaced_ids() - known_ids():
		items.pop(iid, None)
	all_ids = set(items)
	for iid in removed:
		items.pop(iid, None)
	by_item_nested = load('tags/item_tags_by_item.json', {})
	tags_of = {}
	for mod, rows in by_item_nested.items():
		tags_of.update(rows)
	all_tags = load('tags/item_tags.json', {})
	phys_tags = {k: set(all_tags.get(P + k, [])) for k in ('floats', 'sinks', 'fireproof', 'lavaproof')}
	dump = load('physics/item_physics.json')
	dump_rows = {r['id']: r for r in (dump or {}).get('items', [])}
	gear = {}
	for rel in GEAR_FILES:
		for r in (load(rel, {}) or {}).get('items', []):
			gear[r['id']] = r

	results = {}
	for iid in sorted(items):
		tags = tags_of.get(iid, [])
		fam, rung, ev = classify(iid, tags, dump_rows.get(iid), gear.get(iid), overrides)
		cur_w, cur_f = current_behaviour(iid, phys_tags, dump_rows.get(iid))
		spec = FAMILIES[fam]
		manual = sorted(k for k, s in phys_tags.items() if iid in s)
		results[iid] = dict(mod=items[iid], family=fam, rung=rung, evidence=ev, manual=manual,
							block=bool((dump_rows.get(iid) or {}).get('blockItem')),
							now=dict(water=cur_w, fire=cur_f),
							family_behaviour=dict(water=spec['water'], fire=spec['fire']))
	by_path = collections.defaultdict(list)
	for iid in results:
		by_path[iid.split(':', 1)[1]].append(iid)
	follow_contents(results, by_path)
	for r in results.values():
		spec = FAMILIES[r['family']]
		r['family_behaviour'] = dict(water=spec['water'], fire=spec['fire'])
	fire_res = {iid for iid in results if is_fire_resistant(dump_rows.get(iid), gear.get(iid))}

	# ---- lava survivors today ----
	if dump_rows:
		survivors = {i: dump_rows[i].get('why', []) for i in results if dump_rows.get(i, {}).get('survivesLava')}
		surv_src = '/dumpphysics (live: tags, rules, fire-resistant items, ItemPhysic undestroyable list)'
	else:
		survivors = {i: ['split_lavaproof'] for i in phys_tags['lavaproof'] if i in results}
		for i, g in gear.items():
			if g.get('fireResistant') and i in results:
				survivors.setdefault(i, []).append('fire_resistant_item')
		for i in ('minecraft:nether_star', 'minecraft:bedrock', 'minecraft:obsidian'):
			if i in results:
				survivors.setdefault(i, []).append('itemphysic_undestroyable')
		surv_src = ('tags + gear dump only (no physics/item_physics.json yet: run /dumpphysics for fire-resistant '
					'non-gear items such as netherite scrap, ancient debris and modded fire-resistant items)')

	excluded = unruled_excluded(all_ids, tags_of, removed)
	if args.lint:
		return lint_unruled(results, excluded)
	write_json(results, survivors, dump is not None)
	if not args.report_only:
		write_tags(results, fire_res)
		_write_tag(os.path.join(TAG_DIR, 'unruled_exclude.json'), excluded)
		write_leftovers(results)
		write_jei_hidden(results)
		write_jei_gated(results)
	write_md(results, survivors, surv_src, dump is not None, args.list_limit)
	n_unc = sum(1 for i, r in results.items() if r['family'] == 'unclassified' and i not in excluded)
	n_def = sum(1 for r in results.values() if r['rung'] == 'mod_default')
	print('items %d | unclassified %d | mod-default only %d | lava survivors %d | dump %s' % (
		len(results), n_unc, n_def, len(survivors), 'yes' if dump else 'no (run /dumpphysics)'))
	print('wrote', os.path.relpath(OUT_MD, ROOT), 'and', os.path.relpath(OUT_JSON, ROOT))
	if args.check and n_unc:
		return 1
	return 0


def unruled_excluded(all_ids, tags_of, removed):
	"""R50: the ids the unruled warning skips: the pack's removed items and every match of the exclude list."""
	ex = Overrides(UNRULED_EXCLUDE, family_col=None)
	return set(removed) | {i for i in all_ids if ex.lookup(i, tags_of.get(i, []))}


def family_tag_members():
	"""Item ids in the generated family tags as they are on disk (what the game reads)."""
	out = set()
	for f in glob.glob(os.path.join(TAG_DIR, 'family', '*.json')):
		if os.path.basename(f)[:-5] == 'unclassified':
			continue
		with open(f, encoding='utf-8') as fh:
			out.update(v['id'] if isinstance(v, dict) else v for v in json.load(fh)['values'])
	return out


def lint_unruled(results, excluded):
	"""R50 (item-physics #26): every item of the dump a physics rule reaches, or on the exclude list. Two failures:
    the rules place it nowhere (unclassified: add an override, rule or exclude row), or the generated family tags
    miss it (tags older than the dump: rerun this tool). Writes nothing."""
	tagged = family_tag_members()
	unc = sorted(i for i, r in results.items() if r['family'] == 'unclassified' and i not in excluded)
	stale = sorted(i for i, r in results.items() if r['family'] != 'unclassified' and i not in tagged and i not in excluded)
	for i in unc:
		print('UNRULED %s (%s): no physics rule reaches it; add a row to tools/item_physics_overrides.csv or '
			  'tools/item_physics_unruled_exclude.csv' % (i, results[i]['mod']))
	for i in stale[:40]:
		print('UNTAGGED %s: classified %s but in no generated family tag; rerun python3 tools/item_physics_audit.py'
			  % (i, results[i]['family']))
	if len(stale) > 40:
		print('UNTAGGED ... and %d more' % (len(stale) - 40))
	print('item_physics_unruled: %d items, %d unruled, %d untagged, %d excluded' % (
		len(results), len(unc), len(stale), len(excluded)))
	return 1 if unc or stale else 0


def write_json(results, survivors, have_dump):
	"""One line per item: family, rung, evidence, today's water/fire, the physics tags it is in now.
    The family's own behavior is in 'families'."""
	os.makedirs(os.path.dirname(OUT_JSON), exist_ok=True)
	head = {'_note': 'Written by tools/item_physics_audit.py. items: id -> [family, rung, evidence, now water/fire, '
					 'physics tags now]. Family behaviour: families.',
			'physicsDump': have_dump,
			'families': {k: v for k, v in FAMILIES.items()},
			'lavaSurvivors': {k: sorted(set(survivors[k])) for k in sorted(survivors)}}
	with open(OUT_JSON, 'w') as fh:
		body = json.dumps(head, indent=1)
		fh.write(body[:-2] + ',\n "items": {\n')
		ids = sorted(results)
		for n, iid in enumerate(ids):
			r = results[iid]
			row = [r['family'], r['rung'], r['evidence'], fmt_beh(r['now']), r['manual']]
			fh.write('  %s: %s%s\n' % (json.dumps(iid), json.dumps(row), ',' if n < len(ids) - 1 else ''))
		fh.write(' }\n}\n')


def _write_tag(path, ids):
	os.makedirs(os.path.dirname(path), exist_ok=True)
	vals = ',\n'.join('  {"id": %s, "required": false}' % json.dumps(i) for i in sorted(ids))
	with open(path, 'w', encoding='utf-8') as fh:
		fh.write('{\n "replace": false,\n "values": [\n%s\n ]\n}\n' % vals if ids else '{\n "replace": false,\n "values": []\n}\n')


def write_tags(results, fire_res):
	"""Generator mode (item_physics.md 9.5): one item tag per family, creativeatmosphere:physics/family/<family>, every
    item in exactly one; and creativeatmosphere:physics/lava_sinks, the heavy lava survivors that dip, then rise and rest
    on the lava surface (P8): the block items of the lavaproof family and every block item fire resistant by its own
    code (R29, P7). item_physics_tags.js maps families to behavior."""
	fams = collections.defaultdict(list)
	heavy = []
	for iid, r in results.items():
		fams[r['family']].append(iid)
		if r['block'] and (r['family'] in ('lavaproof', 'gem') or iid in fire_res):
			heavy.append(iid)
	fam_dir = os.path.join(TAG_DIR, 'family')
	for f in FAMILIES:
		_write_tag(os.path.join(fam_dir, f + '.json'), fams.get(f, []))
	for old in glob.glob(os.path.join(fam_dir, '*.json')):
		if os.path.basename(old)[:-5] not in FAMILIES:
			os.remove(old)
	_write_tag(os.path.join(TAG_DIR, 'lava_sinks.json'), heavy)
	print('family tags: %d families, %d items; lava_sinks %d' % (len(FAMILIES), len(results), len(heavy)))


# ---- JEI hiding of the technical family (R42, R46; the split is in the plan_item_physics_3.md log) ------------
# A technical item matching JEI_HIDE (on the full id) is hidden from JEI; every other technical item stays visible:
# spawn eggs, the FTB Quests loot crate, items with a survival recipe or loot source (Botania placeholder, the KubeJS
# incomplete item), Yuushya tools, and creative, debug and admin items (plan_item_physics_3_decisions.md Q4).
JEI_HIDE = [
	r'icon',                                                        # tab and fake icons
	r'^citadel:(effect|fancy)_item$',                               # Citadel's internal display items
	r'^ftbquests:missing_item$', r'^fruitsdelight:dummy_cauldron$',   # placeholders and dummies
	r'^solraspberrypie:diet_(marker|adjustment)$',
	r'^immersiveengineering:wirecoil_structure_',                   # structure-only stand-ins
	r'^yuushya:(anatomy|chibi|circle|circle_hollow|cube|cylinder|triangle)_\d+(_alt)?$',  # modeling templates (R42)
]
JEI_HIDE_RX = re.compile('|'.join('(?:%s)' % r for r in JEI_HIDE))
OUT_JEI_HIDDEN = os.path.join(ROOT, 'kubejs', 'assets', 'creativeatmosphere', 'kubejs', 'jei_hidden_technical.js')


def jei_hidden(results):
	return sorted(i for i, r in results.items() if r['family'] == 'technical' and JEI_HIDE_RX.search(i))


def write_jei_hidden(results):
	"""Client script (Creative Atmosphere jar) hiding the technical items that are not real player items."""
	ids = jei_hidden(results)
	body = ''.join("\t'%s',\n" % i for i in ids)
	with open(OUT_JEI_HIDDEN, 'w', encoding='utf-8') as fh:
		fh.write('// requires: creativeatmosphere\n// SPDX-License-Identifier: GPL-3.0-only\n'
				 '// GENERATED by tools/item_physics_audit.py (JEI_HIDE): do not edit. Technical-family items that are not\n'
				 '// real player items, hidden from JEI (feature_writeup/item_physics.md 9.6.2 R42, R46).\n'
				 '// JEI is optional for this jar (mods.toml): without it JEIEvents is not defined (CQ-CCB-03).\n'
				 "if (Platform.isLoaded('jei')) {\n"
				 '\tJEIEvents.hideItems(e => {\n'
				 '\t\t// G5 begin (ids of absent mods stop at Item.exists below)\n'
				 '\t\t[\n%s\t\t].forEach(id => { if (Item.exists(id)) e.hide(id) })\n'
				 '\t\t// G5 end\n'
				 '\t})\n'
				 '}\n' % body.replace('\t', '\t\t\t'))
	print('jei hidden: %d technical items' % len(ids))


# ---- JEI by permission (R48, jei-coverage #39; split by jei-ordering #16) ----------------------------------------
# Technical items JEI_HIDE leaves visible, minus the real player items R46 keeps for everyone, plus creative and debug
# items of any family (by the path word), in two tags Creative Atmosphere's compat/jei/OperatorOnlyJEI reads:
#   jei_operator_only  technical, admin and debug items: operators and players with cheats
#   jei_creative_only  creative versions of real items (creative motor, creative cell): also players in creative mode
JEI_ALWAYS = [
	r'spawn_egg',                                                   # spawn eggs (R46)
	r'^ftbquests:lootcrate$',                                       # loot crate (R40, R46)
	r'^botania:placeholder$', r'^kubejs:incomplete_item$',          # survival recipe (R46)
	r'^yuushya:(?!debug_).*_item$', r'^yuushya:sparking_flame$',    # Yuushya tools (R46 split)
]
JEI_ALWAYS_RX = re.compile('|'.join('(?:%s)' % r for r in JEI_ALWAYS))
JEI_CREATIVE_RX = re.compile(r':(?:.*_)?creative(?:_|$)')
JEI_DEBUG_RX = re.compile(r':(?:.*_)?debug(?:_|$)')
OUT_JEI_OPERATOR = os.path.join(TAG_DIR, 'jei_operator_only.json')
OUT_JEI_CREATIVE = os.path.join(TAG_DIR, 'jei_creative_only.json')


def jei_gated(results):
	"""(operator only, creative only): the ids of the two tags; no id is in both."""
	operator, creative = [], []
	for i, r in results.items():
		if JEI_HIDE_RX.search(i):
			continue
		if JEI_CREATIVE_RX.search(i):
			creative.append(i)
		elif JEI_DEBUG_RX.search(i) or (r['family'] == 'technical' and not JEI_ALWAYS_RX.search(i)):
			operator.append(i)
	return sorted(operator), sorted(creative)


def write_jei_gated(results):
	"""Item tags creativeatmosphere:physics/jei_operator_only and jei_creative_only (in the physics tree the jar copies)."""
	operator, creative = jei_gated(results)
	_write_tag(OUT_JEI_OPERATOR, operator)
	_write_tag(OUT_JEI_CREATIVE, creative)
	print('jei operator only: %d items, creative only: %d items' % (len(operator), len(creative)))


LEFTOVER_KEEP = ('owner_family', 'proposal_note')


def write_leftovers(results):
	"""R20, R38: the items the rules could only place by their mod's default or not at all, by mod, for the owner.
    owner_family (and proposal_note) are kept across reruns by item id; the owner's corrections become overrides."""
	kept = {}
	if os.path.exists(OUT_LEFTOVERS):
		with open(OUT_LEFTOVERS, newline='', encoding='utf-8') as fh:
			for row in csv.DictReader(fh):
				kept[row['item']] = {k: row.get(k) or '' for k in LEFTOVER_KEEP}
	rows = sorted((r['mod'], iid, r['family'], r['rung'], r['evidence']) for iid, r in results.items()
				  if r['rung'] in ('mod_default', 'none', 'fuel'))
	with open(OUT_LEFTOVERS, 'w', newline='', encoding='utf-8') as fh:
		w = csv.writer(fh)
		w.writerow(['mod', 'item', 'family', 'rung', 'evidence'] + list(LEFTOVER_KEEP))
		for row in rows:
			k = kept.get(row[1], {})
			w.writerow(list(row) + [k.get(c, '') for c in LEFTOVER_KEEP])


def fmt_beh(b):
	return '%s/%s' % (b['water'], b['fire'])


def differs(r):
	"""Family behavior is not today's. skim counts as float: the game has no skim yet (section 10)."""
	if r['family'] in ('technical', 'unclassified'):
		return False
	want = dict(r['family_behaviour'], water='float' if r['family_behaviour']['water'] == 'skim' else r['family_behaviour']['water'])
	return fmt_beh(r['now']) != fmt_beh(want)


def write_md(results, survivors, surv_src, have_dump, limit):
	mods = collections.defaultdict(list)
	for iid, r in results.items():
		mods[r['mod']].append((iid, r))
	L = []
	w = L.append
	w('# Item physics family audit')
	w('')
	w('Generated by `tools/item_physics_audit.py` (`/cdevgen run item_physics_audit`). Do not edit by hand.')
	w('Design and the family table: [item_physics.md](item_physics.md) section 9. Block material and fire')
	w('resistance come from `/dumpphysics`: %s.' % ('present' if have_dump else
	  '**not dumped yet**, so block items are classified by tag and name only and the lava list is partial'))
	w('')
	w('Rungs, first match wins: `override` > `fire_resistant` (the item\'s own flag, R29) > `ruling` > `gear_name` >')
	w('`tag` (a vanilla/forge/pack tag) > `material` (block Material, refined by SoundType) > `gear` (tool tier /')
	w('armor material) > `edible` > `name` (a token in the id) > `mod_ruling` (R35, R36) > `mod_default` > `none`')
	w('(unclassified); suffixes `+R12`, `+R13`, `+P7` mark a correction after the rung, `R27` a storage form that')
	w('follows its contents, `R35` a KubeJS incomplete that follows its output. "Manual" = already in one of the four')
	w('physics tags. "Differs" = the family\'s behavior is not what the item does now.')
	w('')
	total = len(results)
	rung_c = collections.Counter(r['rung'] for r in results.values())
	fam_c = collections.Counter(r['family'] for r in results.values())
	manual = sum(1 for r in results.values() if r['manual'])
	n_differs = sum(1 for r in results.values() if differs(r))
	w('## 1. Totals')
	w('')
	w('| Items | In a physics tag now | Differs from family | Mod default only | Unclassified |')
	w('|---|---|---|---|---|')
	w('| %d | %d | %d | %d | %d |' % (total, manual, n_differs, rung_c['mod_default'], fam_c['unclassified']))
	w('')
	w('| Rung | Items |')
	w('|---|---|')
	for k, v in rung_c.most_common():
		w('| %s | %d |' % (k, v))
	w('')
	w('## 2. Families')
	w('')
	w('| Family | Water | Fire | Items | Note |')
	w('|---|---|---|---|---|')
	for k, spec in FAMILIES.items():
		w('| %s | %s | %s | %d | %s |' % (k, spec['water'], spec['fire'], fam_c[k], spec['note']))
	w('')
	w('## 3. By mod')
	w('')
	w('Sorted by items needing attention (unclassified + mod default + differs).')
	w('')
	w('| Mod | Items | Manual | Unclassified | Mod default | Differs | Top families |')
	w('|---|---|---|---|---|---|---|')
	rows = []
	for mod, lst in mods.items():
		unc = sum(1 for _, r in lst if r['family'] == 'unclassified')
		dflt = sum(1 for _, r in lst if r['rung'] == 'mod_default')
		dif = sum(1 for _, r in lst if differs(r))
		man = sum(1 for _, r in lst if r['manual'])
		top = ', '.join('%s %d' % kv for kv in collections.Counter(r['family'] for _, r in lst).most_common(3))
		rows.append((unc + dflt + dif, mod, len(lst), man, unc, dflt, dif, top))
	rows.sort(key=lambda x: (-x[0], x[1]))
	for _, mod, n, man, unc, dflt, dif, top in rows:
		w('| %s | %d | %d | %d | %d | %d | %s |' % (mod, n, man, unc, dflt, dif, top))
	w('')
	no_default = sorted(m for m in mods if m not in MOD_DEFAULTS and m != 'minecraft')
	w('Mods with no mod default (an unmatched item from these goes to unclassified): %d.' % len(no_default))
	w('')
	w('## 4. Lava survivors today')
	w('')
	w('Source: %s.' % surv_src)
	w('')
	by_why = collections.defaultdict(list)
	for iid, why in survivors.items():
		by_why[' + '.join(sorted(set(why))) or 'unknown'].append(iid)
	w('| Reason | Items |')
	w('|---|---|')
	for k in sorted(by_why):
		w('| %s | %d |' % (k, len(by_why[k])))
	w('')
	surv_mods = collections.Counter(results[i]['mod'] for i in survivors)
	w('By mod: ' + ', '.join('%s %d' % kv for kv in surv_mods.most_common()) + '.')
	w('')
	outside = sorted(i for i in survivors if results[i]['family'] not in LAVAPROOF_FAMILIES)
	w('Survivors whose family is not lavaproof (check each: an over-broad lavaproof entry, or a family rule to'
	  ' fix): %d.' % len(outside))
	w('')
	for i in outside[:200]:
		w('- `%s` (%s, %s)' % (i, results[i]['family'], results[i]['rung']))
	if len(outside) > 200:
		w('- ... %d more in the JSON' % (len(outside) - 200))
	w('')
	w('## 5. Gaps by mod')
	w('')
	w('Unclassified and mod-default items, at most %d per mod (all of them in `%s`).' % (
		limit, os.path.relpath(OUT_JSON, ROOT)))
	w('')
	for _, mod, n, man, unc, dflt, dif, top in rows:
		gap = [(i, r) for i, r in mods[mod] if r['rung'] in ('none', 'mod_default')]
		if not gap:
			continue
		w('### %s (%d)' % (mod, len(gap)))
		w('')
		w(', '.join('`%s`%s' % (i.split(':', 1)[1], '' if r['rung'] == 'none' else ' (' + r['family'] + ')')
					for i, r in gap[:limit]) + (' ...' if len(gap) > limit else ''))
		w('')
	w('## 6. Differs from family, by mod')
	w('')
	w('Items whose current behavior (water/fire) is not their family\'s. Manual tag choices show here too: either')
	w('the family is wrong for the item or the tag is. At most %d per mod.' % limit)
	w('')
	for _, mod, n, man, unc, dflt, dif, top in rows:
		lst = [(i, r) for i, r in mods[mod] if differs(r)]
		if not lst:
			continue
		w('### %s (%d)' % (mod, len(lst)))
		w('')
		w('| Item | Family (rung) | Now | Family says |')
		w('|---|---|---|---|')
		for i, r in lst[:limit]:
			w('| `%s` | %s (%s) | %s | %s |' % (i.split(':', 1)[1], r['family'], r['rung'], fmt_beh(r['now']),
											   fmt_beh(r['family_behaviour'])))
		if len(lst) > limit:
			w('| ... %d more | | | |' % (len(lst) - limit))
		w('')
	with open(OUT_MD, 'w') as fh:
		fh.write('\n'.join(L).rstrip() + '\n')


if __name__ == '__main__':
	sys.exit(main())
