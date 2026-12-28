# Audit F: non-food 1.4.0 rows (2026-12-27, read-only)

Nothing in the repo was changed; no build, boot or generator was run. Values marked DEFAULT are not in any row or
ruling: they are the builder's to pick and log. "HL" = how a headless test judges it. Pack-folder scripts
(`kubejs/data/<mod>/kubejs`, `kubejs/assets/<mod>/kubejs`) work after `/reload` or F3+T and reach the jar at its next build.

Skipped, publishing or release only: alcohol/vineryport #4, publish-readiness #5, interface #43, electrified-blocks #6,
pack/release #5.

## DONE (close, or only a test is left)

- tooltips #22: `kubejs/assets/creativedelight/kubejs/vintagedelight/client.js:10-11` (commit bd0beab92).
- engineering/dreams-and-desires #9: `kubejs/startup_scripts/removed/removed_woods.js:73`, `:94`.
- nether-blocks-in-biomes #1: premise stale. Palette scan of the installed PhilipsRuins jar: no nether wart and no
  glowstone in any `deep_ruin*`. Soul sand and soil already swap to basalt (`nether_block_swaps.json`), lanterns at
  `nether_swap_rules.json:256` (both in `kubejs/generation_scripts/worldgen/`). Not covered by the row, but seen:
  `deep_dungeon_generator` has 5 soul sand and 2 soul soil, `sky_fan` 5 glowstone, `rare_ruin` 4 and `lava_ruin2` 5 wart blocks.
- loot-tables #4: LOOT-14 PASS r1212; structure chests done with loot-tables #6 (creative_loot.md).
- jei/jei-ordering #3: `kubejs/startup_scripts/jei/mod_homes.js:87`, `:258`. Left: owner preview.
- structures/new #5: SQ-WGE-14 PASS r1213b4, r1217b. Left: client look.
- pack/server #38: code in. Left: owner's launcher memory setting 7168 -> 6144 MB.
- gameplay/blockrunner #5: `kubejs/startup_scripts/changes/block_properties.js`, blockrunner.md:32-34, 310-316.
  Left: BR-28 and `blockrunner_scan.py --audit`.
- jei-coverage #34: `jei_hidden_audit.csv` 798 rows, 776 keep hidden; `util/OrphanTabs.java` gives tabless items a tab.
  Left: client look that the dragon egg is listed.
- stack-sizes #4: PROBABLY. `stack_sizes.json` was regenerated in e610ae9b4 from the 2026-12-24 dumps. NOT verified:
  run `python3 tools/gen_stack_sizes.py`, the diff should be empty; then update the counts in stack_sizes.md.

## BUILD 1: no jar needed (scripts, data, config, tools)

- interface #30 (S): add `ISO 8601!` and `Free and Open Source!` to `kubejs/assets/minecraft/texts/splashes.txt`. Client look.
- recipes/progression #1 + recipes/magic #1 (S, one edit): `kubejs/assets/creativecompat/kubejs/tooltips.js:24` 'Not
  craftable' -> a creative-only text. The recipe is already gone (`creativemagic/.../progression.js:13`). Client look.
- item-physics #30 (S): add `i.golden_egg` to the `creativeatmosphere:physics/sinks` list in
  `kubejs/data/creativeatmosphere/kubejs/tags/item_physics_tags.js` (~58). Generated `organic.json:368` floats it; sinks wins. HL: tag, or a dropped egg sinks.
- worldgen/biomes #3 (S): WATCH: mooblooms already replace 100 % of cows in spring, summer and autumn skylands
  (mooblooms #4), so `moobloom_rules.json` cannot raise anything. The lever is the cow weight, 8 today (hummingbird 19,
  chicken 20). Add a `cow_sky` rule beside `chicken_sky` in `kubejs/generation_scripts/worldgen/mob_spawns.json:186`,
  action `set`, weight 24 (DEFAULT, x3), min and max 4. `where: sky` also hits the winter skylands (plain cows): limit it if
  the syntax allows. Rejoin the world, rerun `tools/gen_spawn_table.py`. HL: `/dumpspawns` weight. The skylands' own rate is the owner's check.
- potions/enchanting #8 (S): `kubejs/data/creativeatmosphere/kubejs/tags/passthrough_tags.js` ~114: drop the
  `floralench:*_bush` exception and its comment, add the bushes to a tier. DEFAULT `PASS.wild_crop` (nearest to today's
  0.9 slowdown). HL: block tags, `t.overlaps` log.
- ports/vintageport #6 (S): new `kubejs/data/creativedelight/kubejs/vintagedelight/trades.js`, modeled on
  `rusticdelight/trades.js`: `t.sell(e, t.RARE, [i.magic_peanut], { emeralds: 48, maxUses: 3 })`, the pale and dark seeds' values. HL: trades dump.
- engineering-recipes #5 (S): `kubejs/data/creativeengineering/kubejs/engineering/create_utilities.js`: Create water wheel
  planks -> `i.waterwheel_segment` (8 around a shaft); the large wheel stays. Guard IE. HL: recipe query.
- engineering-recipes #3 (S, recipes only): `.../metal/metal_base_materials.js` ~618-646: 9 plates <-> 1 block for steel,
  cast iron, constantan, electrum, netherite. All five `i.plate_*` keys exist. SQ-SPF-61. The renames in the later ruling need names from the owner.
- interface #26 (S/M): one wording 'Dropped when MOB is killed with a knife' in
  `kubejs/assets/creativedelight/kubejs/endersdelight/client.js:17-19`, `:26-28`, plus the other knife-only drops
  (`miners_delight/loot.js:51`, `:61`, Large Meals rack). Mobs where a knife only gives more keep their text. Client look.
- structures/contents #10 (S): waystones and sharestones into `minecraft:needs_diamond_tool` through `global.tags`. The tag
  only stops the drop: also stop breaking with a lesser tool (BreakSpeed 0 or a Compat mixin, so part of it is the Compat
  jar). Creative break kept. HL: tag, plus destroy progress of a fake player with iron and diamond.
- gear/shields #4 (S/M, tool only): `tools/shield_check.py --matrix [--md]` and the anomaly pass, briefs/gear_shields.md. Tag fixes it suggests go to the owner.

## BUILD 2: Creative Common jar (dicts first, all in one build)

- recipes/engineering #1 (S): no dict key exists for `nethersdelight:blackstone_blast_furnace` (id verified). Add it, then
  in `kubejs/data/creativeengineering/kubejs/engineering/transport.js` both `R.replaceInput` targets `i.blast_furnace` -> it. HL: recipe query.
- recipes/engineering #4 (S): keys `ac_wheel, ac_animal_cart, ac_supply_cart, ac_plow` (`astikorcarts:*`), then transport.js per briefs/recipes_engineering.md (wheel SPS/P P/SPS, blueprint 2 wheels, plow plates).
- effects #27 (S): drop `fruitsdelight:suspicious_smell`: `[effects] removed` in `config/creativecommon-common.toml:118`
  (and its configs_edited copy), `config/jeed-client.toml hidden_effects`, `fb.removeEffect` on the Durian foods
  (`effect_swaps.js`). The id stays registered. HL: food properties.
- effects #23 (S): `effect/GearEffects.keep` needs a refresh point: 800 ticks, reapplied at <= 200 left;
  `kubejs/data/creativecommon/kubejs/effects/armor_effects.js:22` 40 -> 800. Held tools unchanged. Same rule for
  `EchoArmorEffectProcedureMixin` (Equipment jar). Effects outlast the armor by up to 40 s, as the wording implies. HL: ActiveEffects over time.
- gear/tuning #8 (S/M; recipes in Equipment): keys `bound_leather`, `hardened_leather`, a tag of hardened + ersatz leather; backpack
  (keep type `sophisticatedbackpacks:basic_backpack`), saddle, leather horse armor. briefs/gear_tuning.md. GR-37.
- potions/effects #17 + effects #25 (M; also Brewing and the CD miners member): one `haste` row in `global.creativePotions`
  (180 s, 480 s, 90 s II); awkward + golden coffee beans; copper carrot -> Night Vision; remove
  `members/miners/.../registry/MDPotions.java:41-43`, move `:44` (Mining Fatigue) to the new potion; swap the old ids in
  `swaps/effects_potions.json` and `PotionByNameRemapMixin`; lang. HL: potion registry, mix list, an old-id bottle.
- interface #33 (M): `weight` per tip in `loadingtips/LoadingTips.java`, `LoadingTipBar.java:59-87`; tips for `@ # $ ^` in `creativetips/loading_tips/tips.json`. Client look, deck logic headless.
- ui/loadingtips #2 (M): a tip every 20 min, `/playersettings` toggle plus server config. Shares the loader with #33. HL: short interval, fake player log.
- mob-and-block-tweaks #14 (M): `effect/PhantomBaneRules.java`, `mixin/PhantomSpawnerBaneSkipMixin.java`: rest time counts
  half (72000 -> 144000 ticks), phantoms target only players over the limit, flee then despawn near Phantom Bane. Flee
  distance and time are DEFAULT, config. HL: fake player with the stat set.
- ui/misc #1 (M): window icon through `Window.setIcon`, 16 and 32 px. The ruled vault render does not exist; make it only
  with the owner's isometric tool, with a sources.csv row. Client look.

## BUILD 3: Creative Engineering jar

- potions/effects #15 (S): `mixin/CreateTeaPipeIconMixin.java`: second `@ModifyArg`, index 1, 21 -> 400 ticks (20 s), config. HL: ActiveEffects.
- gear/tuning #4 (S/M; also Common's NCH and Compat): `mixin/SequencedAssemblyRecipeMixin.java` GEAR_NBT_KEYS + `trim`,
  `quark:RuneAttached`, `quark:RuneColor`, `BlockEntityTag`. Crafting-grid upgrades (Iron Fishing Rods, PneumaticCraft
  pressurizable, compressed iron) keep nothing today: `keepNbtFrom` option in NCH.shaped, merged into the one modifyResult. HL: compare NBT.

## BUILD 4: Creative Atmosphere jar

- creative-compat-publish #35 (S): `AtmosphereConfig.java:75` default 0.25 -> 0.125, and
  `configs_edited/root_config/creativeatmosphere-common.toml:1089`. PITFALL: the jar installed 2026-12-27 has not booted
  yet, so `config/creativeatmosphere-common.toml` does not exist and `MovedKeys` will copy the section from
  `config/creativeelements-common.toml:7`: change it there too (one line; the file has the owner's uncommitted edits), or
  in the new file if it exists by then. The row's creativecompat path is stale. FOV: live play only, no screenshot.

## BUILD 5: Creative Worldgen jar

- structures/earthfill #20 (S): waterReach 2 -> 1: `CWGConfig.java:706`, `WorldgenConfig.java:130`, `config/creativeworldgen-common.toml:392` and the configs_edited copy.
- biomes #22 (M): flesh blocks outside a Heap biome -> `architects_palette:rotten_flesh_block`, worldgen post-pass. HL: SQ-VH-06c exists and fails until built.

## BUILD 6: Creative Equipment jar

- items/storage-and-item-loss #11 (S): `global.item.storage_pot` beside `basket` in
  `kubejs/data/creativeequipment/kubejs/other/backpack_skins.js` (no jar needed for this line). Upstream draws the pot's
  contents with its own renderer: check it is not invisible as a skin. No storage pot model was found in the installed jars or pack folders by path search: check first. Client look.
- ports/featureporting #3, Bottled Air part (S): `item/BottledAir.java`: beside fire the bottle just filled must evaporate, not an older one. FP-13. HL: fake player.
- gear-tuning #6 + tooltips #26 (M): briefs/gear_grindstone.md R1-R13: grindstone repair, `grindstoneRepairsAll`,
  `creativeequipment:grindstone_ignore`, 'Grind off enchantments first', quark rune keys; tips.json:295-296. HL: 250-durability sword figures in the brief.
- interface #27 (M): `compat/ArmorOverflowRenderer.java` + a mixin on detailab `ArmorBarRenderer#render` (class file only): first 20 points at the bottom, overflow above. Client look.

## BUILD 7: Creative Delight jar

- potions/effects #12 (S): `fb.removeEffect('alexsmobs:oiled')` on `i.fish_oil`, and drop `kubejs/data/creativebrewing/kubejs/creativebrewing/jeed_providers.js:117`. HL: food properties.
- jei/jei-coverage #32 (S): the only source is Hostile Delight's own `recipes/brewing/DioxidingpotrecpBrewingRecipe`
  (Forge BrewingRecipeRegistry, a real mix, not a stray JEI entry). Cancel its registration with a mixin beside
  `mixin/hostiledelight/DioxideDrownMixin.java`; JEI, IE and Create then follow. Update hostile_delight.md HTD tests. HL: guardian fillet no longer brews.
- jei/jei-coverage #31 (M): JEI click area for the kettle tank fluid (`mixin/farmersrespite/KettleScreenTankMixin`, pattern `oven/jei/OvenJeiPlugin.java`). Client look.

## BUILD 8: Creative Compat jar

- misc-gameplay #16 (S): `Blocks.VINE` color -> biome grass color, pattern `block/MossTint.java`. Client look.
- misc-gameplay #2 (S): `/cc nv`, permission 2, endless Night Vision without particles. HL: RCON, fake player.
- structure-contents #2 (S): `WaystoneSelectionScreenBase.init` 0.6 -> 0.85 of the height (DEFAULT, config). Client look.
- names #16 (S): config enum, default 'Slime Cube, Magma Cube', other 'Slime, Magma Slime'; spawn eggs and buckets too. Client look.
- tooltips #23 (S): 'Smelts N items' = burn time / 200, one decimal, config. Client look.
- jei/jei-coverage #30 (S): alias list on JEI `ListElementInfo` (built in its constructor; check `JeiSearchCache`). Client look.
- mob-and-block-tweaks #1 (S/M): squid and glow squid scale 0.75 (0.8 -> 0.6), config. HL: hitbox; model by look.
- mobs/tweaks #20 (S/M): hummingbird feeder accepts sugar by tag; `BlockHummingbirdFeeder` compares `Items.SUGAR` twice in its use method. No honey (general knowledge, not looked up).
- creative-compat-publish #48 (M): empty corpse: 2 hits -> skeleton, 2 more -> gone, no drops. `mixin/CorpseDecayMixin.java`; skip frozen, remains, filled and pending-loot corpses; the once-a-second `CorpseDecay.target` recomputes the stage. HL: fake player hits.
- jei-ordering #15 + #11 (M): plan_jei_order.md step 6: potion and enchantment sort modes in `PackIngredientOrder.java`, `PackOrderTree.java`. HL: `tools/test_jei_order.sh`.
- ui/names #11 (M): wardrobe backpacks 'Decorative ...', no storage or slot tooltip. Boxes that hold items must stay openable. Client look.
- wthit #18 (M; also Engineering and Atmosphere): engineering lines need goggles, wthit_lines.md, config. Client look.
- misc-gameplay #15 (M): offhand map steady while rowing or running. Live play only.
- creative-compat-publish #49 (M, low confidence): soft fog from 6 chunks, limit 12; `config/DistantHorizons.toml:707` hides vanilla fog; also `mixin/IPPortalFogMixin.java`. Colors are names only. Client look.

## OWNER

- Art or palette: food/drugs #2, mobs/nests #3 (habitats built, SQ-NEST-01 PASS), textures/art #2, #3, textures/tools #2,
  #3, storage-and-item-loss #18, blocks/framed-and-decor #14, effects #26, interface #32 (panorama, and how it fits the installed panorama mod).
- Numbers: gear/echo #1 (buff table; the brief has a proposal), gear/tuning #5, #17, #22 (recipe and stats; magic damage is ruled), potions/effects #6 (bonus per piece), interface #28 (size), structures/metas #3, structures/rates #1, rates-and-groups #2, #4, structures/sky #1, #3, #4 (heights, separation; #4 rate already 100 -> 33), mobs/mooblooms #3.
- Which things: alcohol/vineryport #29 (armor list, basin design), gear/tuning #16 (sets), ui/effects #10 (effect), items/starter-kit #1 (books), recipes/materials #7, recipes/wood #5 + wood-recipes #1 (woods per item), recipes/engineering #9 (`#forge:buckets/water` holds only the iron bucket), structure-contents #1, potions/potions #4 (brief: mana powder, keep clover), #7, #10, tooltips #17 (overlaps ui/loadingtips #2).
- Meaning or yes/no: gear/shields #3, gameplay/misc #9, misc-gameplay #5, mob-and-block-tweaks #21 (spacing part is ruled), #8 (look), structures/contents #2 (wood set only, or the log too), rates-and-groups #8 (remove or silence), storage-and-item-loss #14 (contradicts the four built tiers), #16 (default mode; code is in Creative Delight), mobs/tweaks #13, #26 (exemption built; more wanted?), worldgen/biomes #2 (accept?), biomes/netherblocks #2 (drop soul fire, lantern), engineering/dreams-and-desires #5 (budding drops), ports/fungiport #2, merges/materials #4 (alcohol/decisions #7; brief not read in depth), blocks/new #12 (superseded by loot-tables #5; `probabilityOfRareIce=3` is already configurable).
- Texts, review or cut lists: ui/tooltips #2, tooltips #18, ui/loadingtips #3 (199 drafts), jei/jei-ordering #2, #6 (section order), performance-and-server #29, pack/server #21, blocks/flower-pots #10 (T-OJ6), mobs/spawns #6 (CQ-WGE-18 look), potions/effects #7 (test only).

## BIG

jei/jei-coverage #2 (many categories) | tooltips #29 (generated book) | blocks/dyeing #1 (7-step plan, 3.8a open) |
items/storage-and-item-loss #1 (test over all containers) and #5 (4 mod screens) | misc-gameplay #7 (needs a plan and a
texture) | mobs/spawns #3 (spawn statistics) and #5 (spawn boxes in Java) | mobs/pillagers #1 (night spawns, template
swaps, statistics) | ports/featureporting #3 rest (14 ports; originals installed, nothing missing in play) |
potions/enchanting #7 (new block) | structures/rates-and-groups #1 (statistics) | structures/terrain #8 (fresh worlds) |
performance-and-server #48 (client heap trace; owner: later)

## Not verified

stack_sizes regeneration diff; storage pot model; JEI search cache with aliases; `where` syntax for single biomes in
mob_spawns.json; merges/materials #4 brief; the fog colors, which the row gives by name only.
