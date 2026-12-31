<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Loading tips: owner review (2026-12-27)

**Type:** review notes for `ui/loadingtips #3`, on the list in [loading_tips.md](loading_tips.md). Nothing is written to a
tip file from here.

**Review state:** all of section 2 (2.1 to 2.15) is reviewed (2.1 and 2.2 on 2026-12-27, 2.3 to 2.15 on 2026-12-29, below).

## Owner's words, 2.1 and 2.2

> 'animals have no sex or gender, ', ct179-expand wax list, ct-182 crate already disabled in pack?, ct-204 say good for
> blending floors walls and paths, ct-228 note sneak breaking, ct231- this applies to all pets correct?, add a tip for
> mixing items in supps jars, add a tip for sugar cubes effect on horses and dissolving, split CT-146 into 2 tips, add
> CT-145, add CT-148, add CT-152 and expand it to other non-obvious dyable blocks and also note its dyability like leather
> (any color), review behavior of CT-154 and update the tooltip, remove 116 until organic mash is fully intergrated,
> define 110 to better explain the weak stomach effect, 129 expand to meat, 234 expand to all lighting methods including
> flint/steel, 121 doesnt mean what harvestable is and should be changed if thats correct, expand 237 feature to cantalope
> and update tooltip, 244 should refer to 2 different blocks and be split tooltips, 238 should update based on rate config
> and fall back to 'slowly' if a specific calendar rate cant be noted, add 160, 161, 162 (corrected), 171 and 172 (these
> arent in 170), 180, 181 (update to include slimy stuff description when added), 185, 187, 188 (reword to 'animals wont
> cross gates and let items fall through'), 189, 190 (expand to trapdoor, verify behavior), 195 (expand to full faucet
> behavior), 196 (include soapy bubbles and other bellows behavior), 197, 198, 199, remove fodder until the layer rework is
> complete on it, 247 note heavy armor effect, 248 expand to all birds when added, 201(may change if mob cage integration
> work is done in the future, mark a pinned row for the work that points here too), 202, 033 reword to 'jam and jello of
> the same fruit stick together, ' if correct, 024 expand to all stations, 026 expand to all blocks that behave this way,
> remove 28, add 076, 31 add another tooltip to cover knife behavior on fish, add 103, add 104 (update to current guardian
> and elder guardian drops, note so in the tip or split into 2 tips), 023 update to match new button behavior built in
> 1.4.0, add 109, 208(expand to cover fluids, items, and dusts, and note capacity difference, merge with other jar content
> and create as few logical tips as possible to communicate all info), . mark a note to run a scratch test to verify all
> the behavior in the accepted notes. mark a note to update 036 if the mason jar mixing is implemented. mark a note that
> nether and end tooltips shouldnt start showing for a player until they enter the nether or the end for the first time.
> these were the loading tips reviewed up to 2.2, 2.3 is next and unreviewed, mark so in the tooltip review work item

On the wrong texts of [loading_tips.md](loading_tips.md) section 7:

> sawdust does soak up in coke oven, update all tips to reflect current pack behavior, some of these were tweaked already.
> no tip weights have been assigned yet

## Revised tips (2.1 and 2.2)

Only the tips you named are listed; every other tip in 2.1 and 2.2 stays as it was. "Check" is about the new text. CT-271 to
CT-280 are new or split off. Ids like B16 are rulings in [plan_1.4.0_build.md](../plan_1.4.0_build.md).

| Id | New text | Check | Evidence | Note |
|---|---|---|---|---|
| `CT-023` | A lunchbox feeds you its food slot by slot, and a button on it sets another order; bigger ones have more slots | true after B16 | solapplepie-1.19.2-2.2.0.jar FoodContainerItem.getBestFoodSlot; development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/lunchbox/Lunchboxes.java | today it picks the food best for your diet; match the button's final label |
| `CT-024` | Cooking stations put empty bottles, bowls and buckets in leftover slots, and cooking pauses while those are full | true | RemainderBuffer.java; creativedelight-common.toml [cooking], [qol] remainderBuffer, stallWhenFull; brewinandchewin-common.toml remainderBuffer | cooking pot, copper pot, kettle, oven, keg, pickling jar |
| `CT-026` | Cooking pots, kettles, jars, sacks, safes, toolboxes and backpacks keep their contents when broken; kegs keep only the drink | true | CookwareContents.java; block drops of Supplementaries, Create and Quark; JugBlock.getDrops | also copper pots, shulker boxes, fluid jugs, whale oil lamps; the brick Oven drops its contents |
| `CT-028` | (no tip) | removed | kubejs/assets/creativedelight/kubejs/cookingforblockheads/client.js:14-20 | owner: remove |
| `CT-031` | Use a fishing net on kelp or seagrass: shrimp outside cold oceans, coral in warm ones, caviar in rivers, rarely a heart of the sea | true | kubejs/data/creativedelight/loot_tables/gameplay/fishing_net/kelp.json, sea_grass.json | unchanged; the fish half is CT-271 |
| `CT-034` | Jam and jello blocks of the same fruit stick together when moved; other flavors don't | true | JamStorageBlock.canStickTo, JelloStorageBlock.canStickTo (Vintage member); Fruits Delight JellyBlock, JelloBlock | the owner wrote 033; CT-034 is the jam tip |
| `CT-036` | Up to four mason jars of the same kind place in one block | true | MasonJarBlock.java:40-48 | changes with items/jars #14 (mixed mason jars): update the tip when it is built |
| `CT-076` | Soul campfires keep burning in the rain | true | cooking/CampfireRain.java |  |
| `CT-100` | Animals have no sex or gender, so any two of the same kind can breed | true | kubejs/exported/breeding_audit.json (2026-11-10, no gender in 148 classes); config/cozys_improved_cats-common.toml genderSystemEnabled=false | MCA villagers do have one |
| `CT-102` | Kill mobs with a knife for extra drops: Ender Dragon meat and teeth, Shulker meat, bat wings and spider legs | true | Ends member loot_modifiers (add_extra_dragon_*, add_shulker_meat); kubejs/data/creativedelight/kubejs/miners_delight/loot.js; creativeloot-1.0.0.jar loot/09_drops.js | the earlier text named squid tentacles, which are gone from the pack; sheep and guardians moved to CT-103, CT-104, CT-272 |
| `CT-103` | Kill sheep with a knife for a chance at a rack of mutton; Looting helps, fire cooks it | true | development/creativeDelight/members/largemeals loot_modifiers (50%, +10% per Looting level) | 50%, +10% per Looting level |
| `CT-104` | Guardians drop a shell you can cut into fillets; squid drop whole, and a cutting board turns them into calamari and ink | true | kubejs/data/creativedelight/kubejs/oceansdelight/loot.js; recipe guardianfillet_from_guardian_shell | split: the Elder Guardian is CT-272; no tentacles or squid eyes in the pack |
| `CT-109` | Breed pigs with truffles for a chance at extra piglets | true | config/hearthandharvest-common.toml truffleLitterBoost=true | bonus of 1 and two rolls |
| `CT-110` | Inky cap dishes give Weak Stomach for a minute: alcohol or a potion then brings Nausea, Poison and Weakness | true | ModEffectEvents.java:36-60 | 10 seconds, Poison II and Weakness II; water is safe |
| `CT-116` | (no tip) | removed | OrganicMashItem.java | owner: out until organic mash is integrated (mod-integration #91) |
| `CT-121` | "(Harvestable)" on a berry, grape or flower bush: a right-click already gives something, but fully grown often gives more | true | WthitCropGrowth.java; [crops.md](../crops.md) 2.9; [vinery.md](../vinery.md) 2.5, 2.6 | the draft was right but vague; more when grown is proven for grapes only; gate: showHarvestable |
| `CT-129` | Cook skewers of meat, fish or vegetables on a grill; flip them halfway and take them off before they burn | true | GrillBlockEntity.java:39-41; 18 grilling recipes in the dump | loose meat cannot go on the grill, only skewers |
| `CT-145` | [Sneak] in front of a hollow log to crawl through it | true | Quark hollow logs module, auto crawl on | keys: B66 |
| `CT-146` | You can place a sponge straight onto water | true | Quark sponge on water module | split with CT-273 |
| `CT-148` | Mud brick lattices hold water without spilling it | true | full block that can be waterlogged; compat tooltips.js:129 |  |
| `CT-152` | Dye item frames, quivers, books, lunchboxes and goggles any color in the crafting grid, mixing dyes as for leather | true | Quark dyeable item frames; LunchboxDyeRecipe; [dyeing.md](../dyeing.md) 2 | recheck B63 (dyeing build); in-place dyeing is CT-274 |
| `CT-154` | Create schematics keep the block inside copycat and framed blocks, and list it with the materials | true | create-1.19.2-0.5.1.i compat/framedblocks/FramedBlocksInSchematics.java; CopycatBlockEntity.writeSafe; FramedBlocks-6.8.6 | read from code, not seen in game; fluids inside framed blocks are lost |
| `CT-160` | Use a deed of ownership on your pet, then let another player use it on the pet to make it theirs | true | Domestication Innovation deed item | one use |
| `CT-161` | Hook a mob with a feather on a stick and your cats nearby attack it, stronger and tougher for 10 seconds | true | config/creativecompat-common.toml [cats] featherHooksMobs=true | cats that sit stay out; gate: featherHooksMobs |
| `CT-162` | A rotten apple turns a horse into a zombie horse, and a sinister carrot turns that into a skeleton horse | true | kubejs/assets/creativedelight/kubejs/domesticationinnovation/client.js:11 | corrected |
| `CT-170` | Make your own music discs at the etching table from blank discs and music labels | true | etched EtchingMenu, AlbumCoverItem.MAX_RECORDS=9, BoomboxItem | albums and the boombox are CT-171 and CT-172 |
| `CT-171` | An album cover holds nine discs, and an album jukebox plays them in order | true | AlbumCoverItem.java:40 |  |
| `CT-172` | A boombox plays its disc while you carry it; others hear it only while you hold it, and [Sneak] and right-click pauses it | true | etched-forge-2.3.2 BoomboxItem | keys: B66 |
| `CT-179` | Honeycomb and tallow wax copper, iron and glass; steel wool scrubs rust, oxidation and wax off metal | true | immersive_weathering ModEvents.java:152-200; tag immersive_weathering:wax; glass wax marks | paraffin wax only waxes copper by crafting; an axe also scrapes light rust and wax |
| `CT-180` | Hold two matchmaker's rings and use one on a villager to marry it to another unmarried villager within 5 blocks | true | minecraft-comes-alive-7.5.20 MatchmakersRingItem.handle | the draft hid that two rings are needed; one is used up |
| `CT-181` | Catch a small slime in a bucket: it jiggles when you stand in a slime chunk | true | Quark slime in a bucket module | changes with Slimy Stuff (mod-integration #126, #185, #248) |
| `CT-182` | A storage crate holds 640 items of any kind, whatever their stack size | true | config/quark-common.toml crate enabled, 640; recipe quark:oddities/crafting/crate | not disabled; the item is named Storage Crate |
| `CT-185` | Obsidian pressure plates only trigger for players | true | Quark obsidian pressure plate module |  |
| `CT-187` | An ender watcher gives a redstone signal when a player looks at it, stronger near its center | true | Quark ender watcher | up to 15, from 64 blocks |
| `CT-188` | Animals won't cross grates, and items fall through them | true | Quark GrateBlock | a leashed animal does cross |
| `CT-189` | Cog blocks carry analog redstone signals in every direction, up and down too, one level weaker per block | true | Quark redstone cog block |  |
| `CT-190` | A powered gold door or trapdoor locks as it is, open or closed: no hand can move it | true | Supplementaries GoldDoorBlock, GoldTrapdoorBlock canBeOpened | both open by hand while unpowered; redstone never moves them |
| `CT-195` | A faucet empties the cauldron, jar, tank, hive or chest behind it into what is below; open it by hand or with redstone | true | supplementaries-1.19.2-2.4.20 faucet interactions | also brewing stands; experience falls as orbs; endless water is CT-275 |
| `CT-196` | Bellows speed up furnaces, smokers, kilns and campfires; press them by hand, by jumping on them or with redstone | true | Supplementaries bellows; [bellows] config | also push mobs, keep fires alive and speed up oxidation; soapy air is CT-276 |
| `CT-197` | Soap washes dye, wax, rust and oxidation off blocks, and dye off sheep, dog collars and items | true | Supplementaries soap interactions | not beds or glazed terracotta; items in the crafting grid; recheck B63 |
| `CT-198` | Right-click bamboo spikes with a lingering potion and they pass its effect on, 16 times | true | Supplementaries bamboo spikes, 16 charges | 10% of the potion's length; any effect, not only harmful ones |
| `CT-199` | Right-click a globe to read your X and Z coordinates, and an altimeter to read your height | true | Supplementaries client show_coordinates=true | gate: show_coordinates |
| `CT-200` | (no tip) | removed | tooltip only | owner: out until the fodder layer work is done (gameplay/blockrunner #13) |
| `CT-201` | Catch small animals and most babies in a cage; bees, slimes and other tiny mobs also fit in a jar | true | tag supplementaries:cage_catchable; jar_capture=true | changes with mod-integration #256 (mob cage integration, pinned) |
| `CT-202` | Push a flint block past an iron block with a piston to strike fire | true | Supplementaries flint block | iron past flint works too |
| `CT-204` | A trowel places a random block from your hotbar, good for blending floors, walls and paths | true | Quark TrowelItem.m_6225_ |  |
| `CT-208` | A jar holds 12 bottles of a fluid, 12 treats or 36 of a dust, and keeps them when you break it | true after B37 and B47 | supplementaries jar capacity 12; [mixed_jars.md](../mixed_jars.md) | the dust part is not built; until then end at "12 treats" |
| `CT-228` | Kill everything a monster box spawns for a reward; it arms again after an hour, and breaks only while you [Sneak] | true | development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/mobs/MonsterBoxVault.java; config/creativecompat-common.toml [monster_box] vaultMode=true, cooldownTicks=72000 |  |
| `CT-231` | Right-click your pet with an empty hand to make it stay, follow or wander; cats need a pet bed to wander or guard | true | config/domestication-innovation.toml trinary_command_system=true; creativecompat cats/CatModes.java, ClickModes.java | wolves, cats, parrots, foxes, axolotls, rabbits and frogs; only cats guard |
| `CT-234` | Light a campfire with flint and steel, a fire charge, a burning arrow or a torch; torches fail in the rain | true | config/creativedelight-common.toml [campfire] torchLights, soulflameRule, endUnlightable=true | not while waterlogged; the soul and End half is CT-278; gate: [campfire] torchLights |
| `CT-237` | Melon, pumpkin and cantaloupe stems can carry up to four fruits, one on each side; each one takes longer than the last | true | StemExtraFruit; kubejs/assets/fruitsdelight/blockstates/attached_hamimelon_stem.json; [stem_fruit] maxFruits=4 | cantaloupe already works, nothing to build but tooltips; recheck B52 |
| `CT-238` | Fruit trees grow a new branch every {rate} days, so leave them room | true after a config value in tips | config/creativedelight-common.toml [fruit_tree_growth] daysPerBranch=7 | {rate} = [fruit_tree_growth] daysPerBranch, 7 today; fallback: "Fruit trees slowly grow new branches, so leave them room" |
| `CT-244` | Fill a water trough with water and nearby baby animals grow faster | true | development/creativeDelight/members/hearth/src/main/java/com/SaintAlfonzo/creativedelight/hearth/machine/TroughBlockEntity.java | split with CT-279; the other block, the feeding trough, is CT-183 |
| `CT-247` | Jump into a stomping basin to press the fruit inside, faster in heavy armor; four basins in a square join into one | true after B83 | StompingBasinBlock.java; B83 | B83 moves heavy stomping from the removed grapevine pot to the basin; until it is built, leave out "faster in heavy armor". Match the built effect. CT-062 (grapevine pot, unreviewed) goes with the pot |
| `CT-248` | [Sneak] and right-click a chicken to pluck a feather, once every 30 seconds | true | development/creativeDelight/members/hearth/src/main/java/com/SaintAlfonzo/creativedelight/hearth/event/AnimalEvents.java:33, 70-84 | changes with largecontent/mod-additions #55 (feathers from every bird) |
| `CT-271` | Kill salmon with a knife for a chance at caviar; cut cod and salmon into slices on a cutting board | true | loot modifier scavenging_eggs_from_salmon; recipes cod_slice_from_cod, salmon_slice_from_salmon | added at CT-031; 50%, +10% per Looting level; recheck B70, B71 |
| `CT-272` | Kill an Elder Guardian with a knife to get a slab of its meat and its eye | true | repackedOceans cut_elder_guardian; loot modifier scavenging_elder_eye | split from CT-104 |
| `CT-273` | Banners can hang under blocks and from rope | true | Supplementaries CeilingBannerBlock; [tweaks.ceiling_banners] enabled | split from CT-146 |
| `CT-274` | Right-click blocks like a belt, sail, seat, toolbox, fridge, kitchen counter or smokestack with a dye to color it in place | true | [dyeing.md](../dyeing.md) 2.1 | split from CT-152; the 16 dye colors only; recheck B63 |
| `CT-275` | A faucet on a water source or a waterlogged block never runs dry | true | supplementaries-1.19.2-2.4.20 faucet interactions | split from CT-195 |
| `CT-276` | Blow air through a wet sponge next to soap with a bellows or fan to wash dye off items and blocks | true | creativecompat SoapyAir.java | split from CT-196; also cleans dirty glass |
| `CT-277` | Mix treats of one family in a jar, such as cookies, candies or berries; the top one comes out first | true | JarMixing; [mixed_jars.md](../mixed_jars.md) 2 | replaces CT-035 |
| `CT-278` | Soul torches light only soul campfires, and in the End no other campfire burns | true | creativedelight-common.toml [campfire] soulflameRule, endUnlightable=true | split from CT-234 |
| `CT-279` | Put food in a water trough instead of water and it breeds nearby adult animals | true | TroughBlockEntity.java | split from CT-244; stops at 16 animals |
| `CT-280` | Feed a horse sugar cubes for 30 seconds of extra speed; a block of sugar cubes dissolves in water | true | Supplementaries horse_speed_duration=30; sugar cube block | also heals 1 |

## Answers

- **Is the crate (CT-182) already disabled?** No. Quark's crate is on (`config/quark-common.toml`), its recipe `quark:oddities/crafting/crate` is in the dump of 2026-12-27, and no removal script names it. Only the food crates (carrot, potato, beetroot, apple) are removed. The tip now uses the item's name, Storage Crate.
- **Does CT-231 apply to all pets?** Stay, follow and wander: yes for wolves, cats, parrots, foxes, axolotls, rabbits and frogs. The pet bed rule and guarding are for cats only.
- **What does "(Harvestable)" (CT-121) mean?** The plant is not fully grown, but a right-click already gives something. It shows only on salmonberries, wild grape bushes, jungle grapes on a lattice and flower bushes, never on wheat-like crops. The old tip was right but did not say which plants or how.
- **What does CT-154 really do?** Create schematics keep the block inside both copycat blocks and framed blocks, and list it as a material. The pack's tooltip on framed blocks says the opposite and is wrong by the code of Create 0.5.1.i and FramedBlocks 6.8.6. Not seen in game; tests TT-11 and TT-13 of [tooltips.md](../tooltips.md) expect the old behavior.
- **Do jam and jello of the same fruit stick?** Yes, when moved. You wrote 033; the jam tip is CT-034.
- **Do animals not cross grates (CT-188)?** Yes, unless leashed. Items and experience fall through. I read "gates" as grates.
- **Does a powered gold door and trapdoor resist the hand (CT-190)?** Yes, both. Redstone does not open or close them, it only locks them as they are.
- **Does sawdust soak up creosote in the coke oven?** I found nothing in the pack that does it. The dump has three coke oven recipes: `immersiveengineering:cokeoven/charcoal`, `cokeoven/coke` and `cokeoven/coke_block`. No script, uncommitted change or data file adds one. The oven's bottle slot takes only items that hold fluid, and sawdust does not. Compressed Engineering changes the coke oven, but only which fluid it makes. Creosote sawdust comes from a spout or the bottling machine (250 mB each, `sawdust.js`). If you saw it in game, tell us where; otherwise the tooltip is wrong, or the recipe has to be built.
- **Which wrong texts were already fixed?** Only the sinister carrot, which reads "Turns a zombie horse into a skeleton horse"; my report was wrong there. All others are listed below.
- **Does the stomping basin react to heavy armor (CT-247)?** Not today; only the grapevine pot does (15 armor points or more, +10% per stomp). B83 removes that pot and gives the basin the heavy behavior, so your note is right once B83 is built.
- **Can the grill cook meat (CT-129)?** Only as skewers. Loose meat cannot go on it.
- **Does the fruit limit cover cantaloupe (CT-237)?** Yes, it already works. Only a tooltip is missing.
- **What gives the rate for CT-238?** `daysPerBranch` (7) under `[fruit_tree_growth]` in the Creative Delight config. Tips cannot read a config value today.

## What the build must add

Features:

- **A config value in tips** (CT-238), with a fallback text when it cannot be read. On a server the tip reads the player's own config, which may differ from the server's.
- **Nether and End tips only after the first visit:** `interface #45`.
- **Scratch test of every accepted tip:** `interface #46`. Read from code only, so test first: CT-154, CT-161, CT-180, CT-190, CT-276.

Tips that change with other work:

| Tip | Changes with |
|---|---|
| `CT-023` | B16 (lunchbox order and button) |
| `CT-036` | `items/jars #14` (mixed mason jars) |
| `CT-116` | back when organic mash is integrated, `mod-integration #91` |
| CT-152, CT-197, CT-274 | B63 (dyeing) |
| `CT-181` | Slimy Stuff, `mod-integration #126`, `#185`, `#248` |
| `CT-200` | back after the fodder layers, `gameplay/blockrunner #13` |
| `CT-201` | `mod-integration #256` (mob cage integration, pinned) |
| `CT-208` | B37 and B47 (dusts in jars) |
| `CT-247` | B83 (heavy stomping in the basin) |
| `CT-248` | `largecontent/mod-additions #55` (feathers from every bird) |

Shipped tips, all five still wrong in `kubejs/assets/creativetips/loading_tips/tips.json` (fixes in [loading_tips.md](loading_tips.md) section 7): pig litters, cactus, ice, campfire in rain, elytra over a campfire.

Tooltips still wrong in the current source:

| Tooltip | Says | Should say | File |
|---|---|---|---|
| Framed blocks | Schematics won't save the block inside | They save it (after a test in game) | `kubejs/assets/creativecompat/kubejs/tooltips.js:225-228` |
| Quiver | Up to 7 arrows | Up to 9 | same file, line 199 |
| Sack | 3+ sacks slow you | More than 3 | same file, line 158 |
| Bombs (3) | Don't damage blocks | Break only fragile blocks | same file, lines 202-207 |
| Heating cask, ice crate | Within 2 blocks | Up to 5 with temperature on | `kubejs/assets/creativebrewing/kubejs/brewinandchewin/tooltips.js:15,19` |
| Rich farmland | Can grow mushroom colonies | Remove; only rich soil does | `kubejs/assets/creativedelight/kubejs/farmersdelight/client.js:22` |
| Grapevine stem | Place two high | One stem takes seeds | `kubejs/assets/creativebrewing/kubejs/vinery/tooltips.js:22` |
| Rope pulley, sail | Craftable with tough fabric | Remove | `kubejs/client_scripts/tooltips.js:367-368` |
| Sawdust | Place in coke oven | Fill with creosote in a spout or bottling machine, unless you want the coke oven recipe | same file, line 345 |
| Two blocks named "Oven" | Same name | Rename one | Cooking for Blockheads and Creative Delight |

Tooltip to add: "Up to four fruits per stem" on melon, pumpkin and cantaloupe seeds (CT-237).

**Next review:** section 2.3 (Creative Equipment). Sections 2.3 to 2.15 are unreviewed.

## Owner review of 2.3 to 2.15 (2026-12-29)

> tooltip notes: expand 2 to cover all metal armors that are conductive, ensure at least silver is also conductive w/ set
> bonus. include 164, include and reword 139 (not whoever it hits, wherever it lands). add a joke tooltip to the message
> arrow 'Message for you, sir'. include 80, include 127, add tooltip on brass hand recipe change like 86, include 93 with
> crishing language, include 147 as quark behavior and not in contraptions, include 155 and verify the tip, include 156 and
> add language about being a volitile reagent, verify and include 178, include 71, 73, clarify 142, gate 265 behind nether
> visit, include 143, 169, 205, 176, 173,

Then: "all of section 2 reviewed". Tips of 2.3 to 2.15 not named here stand as [loading_tips.md](loading_tips.md) lists
them, with the owner's own edits in that file (CT-001, 083, 128 dropped, 211, 215, 216, 218, 256, 263), already copied to
`final_text` in [loading_tips.csv](loading_tips.csv). The three unverified new tips (CT-233, 261, 268) stay out unless the
build confirms them.

On silver and armor sets (AskUserQuestion, 2026-12-29): "ie shoudl have silver. also add rose gold", then, told that no
installed jar has silver armor: "ah thats right, mark a note for the cave update to ensure silver is conductive". On other
metal sets: "mark a note that rubber and ertstazt leather can be used as insulation to provide electrical resistance,
integrate these and their temp effects in 1.4.1+". No further set was picked, so chainmail, netherite, IE steel, Botania
and PneumaticCraft armor stay as they are.

The message arrow also gets a second item tooltip line: "Message for you, sir" (tooltip, not a loading tip).

"Check" `unverified` means the scratch tip check of B97 has to confirm it.

| Id | New text | Check | Evidence | Note |
|---|---|---|---|---|
| `CT-002` | Full iron, copper, gold or rose gold armor makes shocks hurt more, wooden armor makes fire hurt more; full Faraday armor blocks shocks | true | gear_effects.js:51-70; effect/Shocked.java | all the conductive sets today; silver waits for the cave version |
| `CT-139` | Rename a message arrow and fire it: your message shows wherever it lands | true | nock_enough_arrows MessageArrow: custom name, always visible | owner: not whoever it hits |
| `CT-164` | A dragon anvil never breaks from use | true | dragonloot mixin AnvilScreenHandlerMixin, AnvilBlockMixin |  |
| `CT-080` | A sticky piston only slows you when its sticky face points up | true | StickyFacing.java |  |
| `CT-127` | Chorus wine takes you somewhere unexpected | true | config/vinery-common.toml chorus_wine = vinery:teleport |  |
| `CT-281` | Brass hands take gold plates, not brass: make one with andesite alloy at the engineer's workbench | true | kubejs/data/creativeengineering/kubejs/engineering/process.js:38-43 | new, like CT-086 |
| `CT-093` | Netherite shards can't be crafted by hand: put a netherite ingot through Crushing Wheels | true | create_recycle crushing/netherite/scrap_netherite.json | owner: crushing wording |
| `CT-147` | Quark chains hold blocks together when a piston moves them, no glue needed | unverified | config/quark-common.toml Chains Connect Blocks=true | owner: as Quark behavior, not contraptions |
| `CT-155` | Power a speaker block with redstone to send your text as chat, a status or title message, or narration | unverified | supplementaries lang gui.supplementaries.speaker_block.* | owner: include and verify |
| `CT-156` | Cinder flour is a volatile reagent: the right potion turns it into something new, such as redstone or glowstone | true | kubejs/data/creativeengineering/kubejs/engineering/dust.js:26-35 |  |
| `CT-178` | Copper or lead wire works as solder in the engineer's circuit table | true | item tag immersiveengineering:circuits/solder | owner: verify and include |
| `CT-071` | Shear a moobloom for its flowers; it grows them back by eating grass | true | config/moremooblooms-common.toml | own tip again; CT-070 keeps its text |
| `CT-073` | Mooblooms breed on their own flowers, not wheat | true | moobloom food tag | own tip again |
| `CT-142` | A Botania trinket case holds any item like a small chest, and lets you swap your worn trinkets quickly | true | compat/TrinketCaseRules.java; Botania lexicon baubleBox0 | owner: clarify |
| `CT-265` | Only Dark Fire lights a Nether portal: make a flint and terrasteel; any other fire ruins the obsidian frame | true | PortalFailureHandler.java | gate: nether (shows after the first visit) |
| `CT-143` | Throw a vine ball at a wall to cover it in climbable vines | unverified | tooltip only |  |
| `CT-169` | Combine enchanted gear with a color rune to change the color of its glint | unverified | config/quark-common.toml Color Runes=true |  |
| `CT-205` | Minecarts launched off a spectral rail float a short way and pass through walls, until they hit dreamwood or a rail | true | Botania lexicon ghostRail0 | ghost rail is named Spectral Rail |
| `CT-176` | Photograph frames come in three sizes, go on floors and ceilings, and glow with a glow ink sac | unverified | not checked |  |
| `CT-173` | Right-click a camera with a lens, film or filter to swap it in | unverified | lang only |  |
