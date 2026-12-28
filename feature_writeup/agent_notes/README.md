# Agent notes: table of contents

Subsystem mechanics, gotchas, crash causes and past decisions. Lookup rule: before changing a subsystem, grep this
file for its keywords and read the linked notes. One line per subsystem: keywords, then notes. Status (built,
deployed, tested) lives in the TODO rows and [README.md](../README.md); a note that disagrees with them is stale, fix
the note. A new note gets a link on its subsystem's line here (add a line for a new subsystem).

## Repo, build, release
- **Repo layout, debugging start** — layout, folders, development/, where is, latest.log, symptom: [pack-layout](pack-layout.md)
- **Git** — git, commit, push, agent_staging, gitignore, allow-list, author: [git-repo-setup](git-repo-setup.md)
- **Gradle and jars** — gradle, settings.gradle, build-logic, installToMods, patcherMod, coremod, Creative Common jar: [root-gradle-build](root-gradle-build.md), [creative-common-coremod](creative-common-coremod.md), [repack-stale-resources](repack-stale-resources.md)
- **KubeJS script loading** — kubejs_startup, startup script, scope, global, script pack, jar scripts, /reload memory leak: [kubejs-jar-startup-scripts](kubejs-jar-startup-scripts.md), [kubejs-pretag-before-loadresources](kubejs-pretag-before-loadresources.md), [reload-memory-kept-by-startup-closures](reload-memory-kept-by-startup-closures.md)
- **Deploy and release** — deploy, build_deploy, payload, snapshot, release, version, publish, donor jar, player update, CurseForge, pack_config, pack_version, rename, missing mappings: [deploy-pipeline](deploy-pipeline.md), [release-plans-1-0-3-to-1-0-6](release-plans-1-0-3-to-1-0-6.md), [upstream-jar-distribution-policy](upstream-jar-distribution-policy.md), [forge-missing-mappings-staging](forge-missing-mappings-staging.md)
- **Missing donor jar warning** — donor jar, upstream folder, UpstreamJars, DonorJars, missingLine, donor_missing, chat line, official address, feature off: [missing-upstream-warning](missing-upstream-warning.md), [upstream-jar-distribution-policy](upstream-jar-distribution-policy.md)
- **TODO rows and status docs** — todo.py, rows, status, layout, status pass: [todo-layout](todo-layout.md), [status_pass_2026-11-16](status_pass_2026-11-16.md)
- **Pack rules with history** — advancements, unlocks, rewards: [no-advancements](no-advancements.md)
- **Showing the owner images (ALWAYS link them)** — image, picture, texture, render, preview, mock-up, icon, palette, screenshot, visual decision: [image-links-for-owner](image-links-for-owner.md)

## Tooling, servers, testing
- **Dev commands and generators** — /cdevgen, generator, /dumpall, dumps, /dumptags, exported/: [cdevgen-generator-runner](cdevgen-generator-runner.md), [dumpall-refresh-workflow](dumpall-refresh-workflow.md), [dump-tags-script](dump-tags-script.md)
- **Tools that call git or wait** — git batching, planner speed, pgrep, wait loop, hang: [tool-git-batching](tool-git-batching.md), [pgrep-self-match](pgrep-self-match.md)
- **Dedicated server** — CreEngServer, dedicated server, process check, server world: [creengserver-dedicated-server](creengserver-dedicated-server.md)
- **Performance** — perf, JFR, profiling, lag, tick, load time, PerfLoad: [perf-profiling-jfr](perf-profiling-jfr.md), [perf-load-hooks-gotchas](perf-load-hooks-gotchas.md), [perf-known-issues-fixes](perf-known-issues-fixes.md)

## Mixins and Forge internals
- **Mixin rules** — mixin, @Overwrite, @SubscribeEvent, mixins.json package, helper class, IllegalClassLoadError, method selector, MCreator, mixin_audit: [overwrite-drops-subscribeevent](overwrite-drops-subscribeevent.md), [mixin-package-helpers](mixin-package-helpers.md), [mixin-name-only-selector](mixin-name-only-selector.md)
- **Tags** — tag, forge:raw_meat, mineable/axe, ghost entries, unregistered ids: [forge-raw-meat-tag-gotcha](forge-raw-meat-tag-gotcha.md), [axe-tag-ghost-entries](axe-tag-ghost-entries.md)

## Crashes and item loss
- **Crash triage and packet bugs** — crash, watchdog, kick, DecoderException, recipe book, ghost blocks, section packet, wind vane, Breezy, D&D drill, saw, exit hang, NVIDIA: [server-crash-triage-0929](server-crash-triage-0929.md), [server-crash-triage-1019](server-crash-triage-1019.md), [supplementaries-breezy-wind-vane-crash](supplementaries-breezy-wind-vane-crash.md), [dnd-drill-saw-server-crash](dnd-drill-saw-server-crash.md), [recipe-book-type-desync](recipe-book-type-desync.md), [ghost-blocks-null-state-packets](ghost-blocks-null-state-packets.md), [client-exit-hang-nvidia-gldebug](client-exit-hang-nvidia-gldebug.md)
- **Server freeze, entity join** — deadlock, freeze, hang, silent server, EntityJoinLevelEvent, join handler, getBiome, chunk promotion, thread dump: [entity-join-world-read-deadlock](entity-join-world-read-deadlock.md)
- **Inventory and item loss** — item loss, deleted items, Quark sort, backpack, pick block, creative middle-click, TrashSlot, trash slot: [item-loss-repro](item-loss-repro.md), [quark-sort-item-loss](quark-sort-item-loss.md), [creative-pick-block-desync](creative-pick-block-desync.md), [trashslot-pack-defaults](trashslot-pack-defaults.md)

## Structures and worldgen
- **Structure framework** — structure, structure_set, spacing, group, placement priority, meta structure, overlap, worldgen config, /cdevplace: [structure-gen-framework](structure-gen-framework.md), [structure-groups](structure-groups.md), [structure-spacing-feasibility](structure-spacing-feasibility.md), [placement-priority](placement-priority.md), [meta-structures](meta-structures.md), [worldgen-config-cdevplace](worldgen-config-cdevplace.md)
- **Structure placement on terrain** — biome_fits, biome list, jigsaw, pool, village house, ground match, terrain adaptation, beard, earth fill, water fill, biome_rules, IPO, driftwood: [biome-fits-towers](biome-fits-towers.md), [jigsaw-pool-tuning](jigsaw-pool-tuning.md), [structure-ground-match](structure-ground-match.md), [terrain-adaptation-soft-beard](terrain-adaptation-soft-beard.md), [earth-fill-system](earth-fill-system.md), [water-fill-system](water-fill-system.md), [water-biome-rules-ipo-driftwood](water-biome-rules-ipo-driftwood.md)
- **Structure mods and ports** — structure jar, MCreator, datapack, Farmer's Structures, 7.1, 7.4, Camps Castles Carriages: [mcreator-house-mods-datapack](mcreator-house-mods-datapack.md), [farmers-structures-donor](farmers-structures-donor.md), [plan-7-1-execution](plan-7-1-execution.md), [plan-7-4-new-structure-mods](plan-7-4-new-structure-mods.md)
- **Locate** — locate, explorer map, map trade, hang, cashier, prediction: [dead-structure-locate-hang](dead-structure-locate-hang.md), [lc-map-trade-locate-hang](lc-map-trade-locate-hang.md), [locate-writeup](locate-writeup.md)
- **Biomes and terrain** — biome, multi-noise, tie, deep_dark, BiomeLayoutTuner, biome frequency, nether in overworld, id guard, idLoaded, first tick, postProcess, cave flooding: [biome-lookup-ties](biome-lookup-ties.md), [biomelayouttuner-cache-key](biomelayouttuner-cache-key.md), [biome-frequency-tuning](biome-frequency-tuning.md), [nether-worldgen-decisions](nether-worldgen-decisions.md), [worldgen-pack-only-id-guard](worldgen-pack-only-id-guard.md), [first-tick-postprocess-water](first-tick-postprocess-water.md)
- **Time, seasons, weather** — time, day length, Serene Seasons, season type, Better Days, rain, campfire: [time-master](time-master.md), [weather-by-biome](weather-by-biome.md), [campfire-rain](campfire-rain.md), [serene-seasons-tint-internals](serene-seasons-tint-internals.md)

## Plants and animals
- **Wild plants and trees** — wild crops, vegetation, wild flowers, Flower Patch, Bushier Flowers, soil, Immersive Weathering soils, leaf decay, bee nest: [vegetation-worldgen-system](vegetation-worldgen-system.md), [wild-flowers-system](wild-flowers-system.md), [iw-soil-wild-plants](iw-soil-wild-plants.md), [bushier-flowers-disabled](bushier-flowers-disabled.md), [leaf-decay-range](leaf-decay-range.md), [bee-nests-system](bee-nests-system.md)
- **Crops and harvesting** — crop, soil, replant, hoe, harvest area, growth line, WTHIT growth: [crops-harvest-writeup](crops-harvest-writeup.md), [hoe-harvest-area](hoe-harvest-area.md), [wthit-crop-growth-line](wthit-crop-growth-line.md)
- **Mobs and villagers** — mob spawn, spawn table, Moobloom, baby mobs, wandering trader, Winemaker, MCA, villager pathing, syringe, villager inventory, clothes slots, rank: [mob-spawns-system](mob-spawns-system.md), [moobloom-variants](moobloom-variants.md), [baby-mobs-backport](baby-mobs-backport.md), [wandering-trader](wandering-trader.md), [mca-villager-pathing](mca-villager-pathing.md), [sample-syringe](sample-syringe.md), [mca-villager-inventory](mca-villager-inventory.md), [mca-village-ranks](mca-village-ranks.md)
- **Eggs and nests** — Incubation, nest, egg, emu, duck, goose: [incubation-nest-internals](incubation-nest-internals.md), [incubation-additions-mod](incubation-additions-mod.md)

## Food, cooking, brewing
- **Food values and food tooltips** — food tuning, /dumpfood, food_type, hunger, saturation, alcohol values, Quark word, AppleSkin, placeable, tooltip rows, Raspberry Pie: [food-tuning-system](food-tuning-system.md), [alcohol-drink-food-values](alcohol-drink-food-values.md), [quark-saturation-word](quark-saturation-word.md), [placeable-food-tooltips](placeable-food-tooltips.md), [appleskin-tooltip-coverage](appleskin-tooltip-coverage.md), [food-tooltip-rows](food-tooltip-rows.md)
- **Compost** — compost, composter, COMPOSTABLES: [compost-framework](compost-framework.md)
- **Cans** — can, canned, can types, servings, can parity, golem dye: [generated-per-type-cans](generated-per-type-cans.md), [multi-serving-cans](multi-serving-cans.md), [can-parity-worksheet](can-parity-worksheet.md), [canned-golem-dye](canned-golem-dye.md)
- **Cooking recipes and Creative Delight ports** — oven, hammering, bakeware, Display Delight, Rustic Delight, Miner's Delight, ARR mod, overlay, another mod's texture, Ender's, Cooking for Blockheads: [oven-recipes-hammering](oven-recipes-hammering.md), [display-delight-icons](display-delight-icons.md), [rustic-delight-port](rustic-delight-port.md), [miners-delight-backport-plan](miners-delight-backport-plan.md), [arr-mod-overrides-route](arr-mod-overrides-route.md), [mod-pack-overlay-route](mod-pack-overlay-route.md)
- **Brewing and potions** — Vinery, Brewin', brewing, potion, haste, potion bucket, lingering, Alex's Mobs potion, IE Refinery, Bottler, tipped arrow: [backported-vinery](backported-vinery.md), [backported-brewin](backported-brewin.md), [rustic-delight-haste-potions](rustic-delight-haste-potions.md), [potion-buckets](potion-buckets.md), [am-potion-brewing-fix](am-potion-brewing-fix.md), [ie-potion-machines](ie-potion-machines.md)

## Machines, blocks, movement
- **Recipes driven by config** — NCH.cfg, CEConfig recipe value, recipe tuning: [config-driven-recipe-values](config-driven-recipe-values.md)
- **Create and IE machines** — components, coils, wire, Create config GUI, sawmill, sawblade, Power Grid: [ce-components-coils](ce-components-coils.md), [create-config-string-widget](create-config-string-widget.md), [sawblade-recipe-routing](sawblade-recipe-routing.md), [power-grid-port](power-grid-port.md)
- **Creative Frames** — creativeframes, framed blocks, copycat, FramedBlocks, Copycats+, Framing Saw, conversion of old blocks, Schematicannon, tall door: [creative-frames](creative-frames.md)
- **Block surfaces and dropped items** — walk speed, BlockRunner, camouflage, copycat, framed, sinking, soul sand, ItemPhysic, fire, lava, Creative Elements, new mod, melting, surface: [creative-elements-split](creative-elements-split.md), [blockrunner-speed-tiers](blockrunner-speed-tiers.md), [camo-walk-speed](camo-walk-speed.md), [sinking-blocks-investigation](sinking-blocks-investigation.md), [itemphysic-fire-lava-split](itemphysic-fire-lava-split.md)

## Gear, combat, effects
- **Effects** — effect, MobEffect, Health Boost, HUD icon, JEED, effect description, Magic Resistance, bubble column: [effect-refresh-and-hud-icon-gotchas](effect-refresh-and-hud-icon-gotchas.md), [effects-writeup](effects-writeup.md), [jeed-effect-descriptions](jeed-effect-descriptions.md), [magic-resistance-effect](magic-resistance-effect.md), [bubble-column-immunity](bubble-column-immunity.md)
- **Armor, tools, combat** — shield, damage type, armor effect, tool effect, set bonus, dragon gear, elytra, echo gear, air brake, Forgiving Void, void fall: [shields](shields.md), [damage-types](damage-types.md), [armor-tool-effects](armor-tool-effects.md), [dragon-gear-notes](dragon-gear-notes.md), [echo-tier-gear](echo-tier-gear.md), [air-brake-item](air-brake-item.md), [forgiving-void-origin-pull](forgiving-void-origin-pull.md)
- **Camera and Exposure** — camera bag, Exposure, photograph: [camera-bag-design](camera-bag-design.md), [exposure-backport](exposure-backport.md)

## UI, JEI, catalogs
- **Screens and tooltips** — armor bar, GUI title, plaque, Legendary Tooltips, toast, banner pattern, bedspreads: [armor-bar-compat](armor-bar-compat.md), [gui-title-plaque-stretch](gui-title-plaque-stretch.md), [legendary-tooltips-separator-fix](legendary-tooltips-separator-fix.md), [toast-filter](toast-filter.md), [banner-pattern-compat-fix](banner-pattern-compat-fix.md)
- **JEI** — JEI, recipe coverage, craftable first: [jei-coverage-catalog](jei-coverage-catalog.md), [jei-craftable-first](jei-craftable-first.md)
- **Data catalogs** — names, lang, missing names, stack size, paintings, loot, LootJS: [missing-names-catalog](missing-names-catalog.md), [stack-sizes-catalog](stack-sizes-catalog.md), [stack-size-policy](stack-size-policy.md), [immersive-paintings-all-variants](immersive-paintings-all-variants.md), [loot-system](loot-system.md)

## Own mods, ports, textures
- **Frostbitten Backport (26.4 backports)** — 26.4, Frostbitten, Frostbite, ice ball, Freezing effect, powder snow conversion, sharp icicle, backport: [frostbitten-backport](frostbitten-backport.md)
- **Temperature (Cold Sweat rework)** — precipitation rule, PrecipTable, Calendar/Elements boundary, ice cave lining test, comfortable family, sticky drip overlay, test-bot immunity: [temperature-notes](temperature-notes.md)
- **Ported mods (small)** — Glowing Illagers, Comfortable Campfires, Bottled Air, tier 1 ports, Creative Labels, sticky notes, labels: [feature-ports-2026-10-20](feature-ports-2026-10-20.md), [sticky-notes-rebuild](sticky-notes-rebuild.md)
- **Texture tools** — texturetools, Kivy, texture tool, palette: [texturetools-gotchas](texturetools-gotchas.md)
- **Paths, AFK test, vaults** — Via Romana, charting, sign links, desire paths, snow on paths, AFK, captcha, skipPlayer, chunk ticket, Immersive Portals chunk loader, Vibrant Vaults, shipping container, item vault: [creative-paths-addon](creative-paths-addon.md), [afk-captcha-chunk-ticket](afk-captcha-chunk-ticket.md), [vibrant-vaults-port](vibrant-vaults-port.md)
