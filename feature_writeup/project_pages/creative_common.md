# Creative Common

**The shared core of the Creative mods, with effects, pack switches and fixes that work on their own.** Creative Common is the library every Creative mod is built on. Installed alone, it adds three effects and potions for 12 vanilla effects, lets a pack switch off advancements, recipe unlocks, the creative menu and chat reporting, and fixes crashes, ghost blocks and slow start-ups that large Forge 1.19.2 packs run into. Pack authors get KubeJS scripts loaded from mod jars, recipe and tag helpers, and save-safe id renames.

***

## Mods that require Creative Common

*   **Creative Engineering**: machines and engineering
*   **Creative Delight**: food, cooking and Farmer's Delight addons
*   **Creative Brewing**: brewing, alcohol and potions
*   **Creative Equipment**: armor, tools and gear
*   **Creative Magic**: magic mod integration
*   **Creative Loot**: loot, drops and trades
*   **Creative Labels**: sticky notes and labels
*   **Creative Worldgen**: world generation and wildlife
*   **Creative Atmosphere**: seasons and time
*   **Creative Flesh**: flesh and visceral mod integration
*   **Creative Compat**: compatibility between third-party mods, and the JEI, WTHIT and tooltip improvements
*   **Creative Devtools**: pack development tools

***

Everything below works without any other Creative mod unless a line says so. A line that names a mod in brackets only switches on when that mod is installed. Changes that alter another mod's code are tied to the version range given; with any other version they are turned off and one warning is logged, so an update to that mod never crashes the game.

Settings are in `config/creativecommon-common.toml` (client settings in `creativecommon-client.toml`, item merge triggers in `creativecommon-swaps.toml`). Most settings apply about a second after the file is saved; the lines below say when a restart is needed.

***

## At a glance

*   **Effects and potions:** Magic Resistance, Wither Immunity and Brain Freeze, potions for 12 vanilla effects, and config rules that cap, swap, block or recategorize any effect.
*   **Pack switches, chat and privacy:** turn off advancements, recipe unlocks or the creative menu, and keep chat unsigned and unreportable.
*   **Interface:** a two-column effect list, a plantable tooltip line, a loading screen tip bar, a changelog viewer and mod display names.
*   **Performance:** blocks that cannot change stop taking random ticks, and slow code in several popular mods is skipped or cached.
*   **Bug fixes:** launch and exit hangs, multithreading and registry crashes, ghost blocks on servers and several vanilla bugs.
*   **Saves, configs and servers:** renamed ids keep loading in old worlds, config files reload while the game runs, and clients see the server's real trades.
*   **For mod and pack authors (KubeJS):** scripts shipped in mod jars, recipe, tag and trade helpers, dictionaries that skip absent mods, shared tags and profiling events.

***

## <u><strong>Effects and potions</strong></u>

Creative Common adds three effects and the potions vanilla leaves out, then lets the config decide how every effect in the game behaves. By default it only caps effects that do the same at every level to level I and renames Fire Resistance to Fire Immunity; swapping, blocking and recategorizing effects are opt-in lists.

<!-- screenshot CC2: Magic Resistance, Wither Immunity and Brain Freeze in the inventory effect list -->

### New effects

<div class="spoiler"><ul><li><strong>Magic Resistance:</strong> Reduces magic damage (potions, poison, evoker fangs, thorns, sonic booms, curses, life drain) by 20% per level, so level V and higher is full immunity. Poison and Wither deal no damage while their level is at most the Magic Resistance level; a higher level takes the per-level cut instead. Potions: 3:00, long 8:00, strong level II 1:30. Section: <code>[magic_resistance]</code> (<code>reductionPerLevel</code> 0.2, <code>negatedEffectTicks</code>).</li><li><strong>Wither Immunity:</strong> At any level, Wither cannot be applied, and a Wither effect already present deals no damage. No potion; other mods and packs give it.</li><li><strong>Brain Freeze:</strong> A harmful effect from eating cold foods in a row. The first cold food only starts a 60 second count; each further one inside the count has a 20% higher chance (20%, 40%, ...) to freeze the player for 5, 8, 11, 14 or 20 seconds. While frozen, the powdered snow overlay shows, freeze damage and slowness apply, and a blue line shows above the hotbar. Cold foods are the item tag <code>#creativecommon:brain_freeze</code>, which this jar ships empty; Creative Delight fills it. Section: <code>[brain_freeze]</code> (<code>enabled</code>, <code>windowSeconds</code> 60, <code>chanceStep</code> 0.2, <code>lengths</code>).<br><!-- screenshot CC3: Brain Freeze overlay and the blue line above the hotbar --></li></ul></div>

### Potions

<div class="spoiler"><ul><li><strong>Potions of 12 vanilla effects:</strong> Resistance and Health Boost (3:00, long 8:00, strong II 1:30), Absorption (2:00, long 5:00, strong II 2:00), Glowing (1:30, long 4:00), Saturation (instant), Wither and Levitation (0:40, long 1:30, strong II 0:20), Mining Fatigue (1:30, long 4:00, strong II 0:30), Hunger (0:30, long 1:00, strong II 0:15), and Nausea, Blindness and Darkness (0:30, long 1:00). Splash, lingering and tipped arrow forms follow vanilla.</li><li><strong>Brewing:</strong> Creative Common only registers the potions. Without a mod or pack that adds brewing recipes (Creative Brewing does), they are found only in the creative menu and through commands.<br><!-- screenshot CC4: the new potions in the creative menu or JEI --></li></ul></div>

### Effect rules

<div class="spoiler"><ul><li><strong>Level caps:</strong> Effects that do the same at every level are held at level I from every source, tooltips included, so no "Night Vision IV" shows. The default list holds 87 effects: 10 vanilla ones (Nausea, Fire Resistance, Water Breathing, Invisibility, Blindness, Night Vision, Glowing, Slow Falling, Dolphin's Grace, Darkness) and 77 from other mods, which apply only when those mods are installed. Empty the list to turn it off. Key: <code>[effects] levelCaps</code>.<br><!-- screenshot CC5: Night Vision and Fire Immunity potions at high amplifiers showing no level numeral --></li><li><strong>Swap an effect:</strong> Replace one effect with another wherever it is applied, from potions, foods, commands or other mods. Empty by default. Key: <code>[effects] remap</code>.</li><li><strong>Block an effect:</strong> Listed effects are never applied. Empty by default. Key: <code>[effects] removed</code>.</li><li><strong>Change a category:</strong> Make an effect beneficial, harmful or neutral (this changes its color in tooltips and how milk and cures treat it). Empty by default. Key: <code>[effects] categoryOverrides</code>.</li><li><strong>HUD icons for hidden effects:</strong> <code>forceHudIconItems</code> shows the HUD icon of effects given by the listed items or mods (Create's Builder's Tea, Farmer's Respite drinks and a few others by default). <code>forceHudIcon</code> does the same for listed effects (three by default) and needs Creative Compat to draw them.</li></ul></div>

### Effect names and fixes

<div class="spoiler"><ul><li><strong>Fire Immunity:</strong> Fire Resistance is named Fire Immunity, with its potions, splash and lingering potions and arrows.</li><li><strong>Renames with other mods:</strong> With Fruits Delight, Astringent is named Steady, and Steady and Leaf Piercing get clearer descriptions. With Alex's Mobs, Poison Resistance is named Poison Immunity, with its potions.<br><!-- screenshot CC10: a Fire Immunity potion and tipped arrow tooltip --></li><li><strong>Steady (Fruits Delight):</strong> Also blocks and clears Immersive Engineering's Slippery and Neapolitan's Slipping, and pressure plates, tripwires and big dripleaf ignore the holder.</li><li><strong>Leaf Piercing trail (Fruits Delight):</strong> Arrows that pass through leaves leave a puff of that leaf's particles where they enter and a thin trail while inside, for up to 5 seconds.<br><!-- screenshot CC8: Leaf Piercing arrows through an oak leaf wall --></li><li><strong>Held effect parts (Botania, Alex's Mobs, Better Beacons):</strong> Botania's Emptiness also gives hidden Patrol Nullifier and Phantom Bane (Better Beacons), and Alex's Mobs' Fleet-Footed also gives hidden Feather Feet (Botania). The hidden parts end with the effect that gave them.</li><li><strong>Phantom Bane (Better Beacons 1.0.2 to 1.0.x):</strong> One player with Phantom Bane no longer stops phantom spawns for every player after them in the list. When Phantom Bane ends, Time Since Rest goes back to 0, as after sleeping.</li></ul></div>

***

## <u><strong>Pack switches, chat and privacy</strong></u>

Four switches let a pack remove whole vanilla systems: advancements, recipe unlocks, the creative menu and chat signing. Advancements, unlocks and the creative menu stay as vanilla unless the config turns them off; chat reporting is off by default.

### Advancements and recipes

<div class="spoiler"><ul><li><strong>No advancements:</strong> <code>[advancements] enabled = false</code> loads no advancements at all (vanilla, mods and datapacks), so none show, toast or give rewards. Default: on. Applies on the next <code>/reload</code> or world start.</li><li><strong>No recipe unlocks:</strong> <code>[recipe_book] unlocks = false</code> stops every way of unlocking recipes (crafting, furnaces, the knowledge book, <code>/recipe give</code>, other mods), so the recipe book gains no entries and no new-recipe toast shows. Entries already in a save stay, and smelting experience is unchanged. Default: on.</li></ul></div>

### Creative menu

<div class="spoiler"><ul><li><strong>Survival inventory for creative players:</strong> Client side. <code>[creative_menu] disabled = true</code> makes creative players open the survival inventory instead of the creative tabs, which avoids the multi-second freeze of building the creative search in a large pack; JEI's cheat mode covers item browsing. Applies the next time the inventory opens. Default: off.<br><!-- screenshot CC7: a creative player in the survival inventory with JEI cheat mode on --></li><li><strong>Items without a creative tab:</strong> Client side. Items that have no creative tab stay hidden from creative mode, its search and JEI, unless <code>[creative_menu] orphanTabItems</code> lists them; each listed item goes into the tab most items of its mod use (Food or Miscellaneous if none). The default list holds 5 Abnormals Delight foods. Restart to apply.</li></ul></div>

### Chat and privacy

<div class="spoiler"><ul><li><strong>Chat reporting off:</strong> Client side, on by default. The game never gets a chat signing key, so nothing typed in chat is signed or can be reported to Mojang, no abuse reports or telemetry are sent, and the Microsoft account block list is not loaded. The "Not Secure" chat tag and the "Chat messages can't be verified" toast are hidden. Login and skins are unaffected. Servers that enforce secure chat refuse players without a key; set <code>[privacy] blockMojangReporting = false</code> in the client file to play on those. Restart to apply.</li><li><strong>Unsigned chat on dedicated servers:</strong> On by default. <code>[privacy] acceptUnsignedChat</code> lets players join a dedicated server without a chat signing key, whatever <code>enforce-secure-profile</code> says in <code>server.properties</code>. Set it to false and <code>server.properties</code> decides. Read at each login.</li></ul></div>

***

## <u><strong>Interface</strong></u>

Small client-side changes to the screens a player opens most: the inventory effect list, item tooltips and the world loading screen. The changelog viewer and mod display names are tools for packs and only show when a pack uses them.

<!-- screenshot CC1: inventory with timed effects in the first column and beacon effects in the second -->

### Effects and tooltips

<div class="spoiler"><ul><li><strong>Effect list in two columns:</strong> The inventory effect list shows timed effects in the first column and permanent ones in a second column to its right. On its own, permanent means beacon and conduit effects; Creative Equipment adds gear effects and Spice of Life: Raspberry Pie Edition adds diet effects. It stays one column on a narrow screen, when there is no room, or when every effect is of one kind.</li><li><strong>Plantable tooltip line:</strong> Every item that plants something says what it is in a dark green line: Seed Item, Plantable Crop, Sapling, Fungus, Water Plant, Vine or Vertical Crop. It works for any mod's plants (see the plantable tags under For mod and pack authors).<br><!-- screenshot CC11: wheat seeds and an oak sapling tooltip with the plantable line --></li><li><strong>All fluids in JEI (JEI):</strong> Every registered fluid is listed in JEI's ingredient list (flowing forms skipped), so fluids without a bucket can be looked up.</li></ul></div>

### Loading screen and changelog

<div class="spoiler"><ul><li><strong>Loading screen tip bar:</strong> Tips roll across the bottom of the world loading screen. 532 general Minecraft tips are built in, and 136 that are wrong or describe content newer than Minecraft 1.19.2 are filtered out, so 396 show. Tip packs in the Loading Screen Tips format can add, remove or replace tips by id. Section: <code>[loading_tips]</code> in the client file (<code>enabled</code>, <code>cycleSeconds</code> 10).<br><img src="https://media.forgecdn.net/attachments/2164/299/screenshot-from-2026-11-07-17-28-10-png.png" alt="Loading screen tips"> <img src="https://media.forgecdn.net/attachments/2164/298/screenshot-from-2026-11-07-17-28-55-png.png" alt="Loading screen tips"></li><li><strong>In-game changelog viewer:</strong> When a pack ships a changelog, a book button appears beside Singleplayer on the title screen and beside Back to Game in the pause menu, and a "New in X!" bubble marks an update the player has not read. Creative Common ships no changelog itself, so the buttons stay hidden unless a pack adds one. Section: <code>[changelog]</code> (<code>enabled</code>, <code>titleButton</code>, <code>pauseButton</code>, <code>updatePopup</code>).<br><img src="https://media.forgecdn.net/attachments/2164/300/2026-11-07_17-21-27-png.png" alt="Changelog viewer"><br><!-- screenshot CC12: title screen with the changelog button and its "New in X!" bubble --></li><li><strong>Mod display names:</strong> Rename how any mod is shown in JEI, WTHIT and the Mods screen with <code>[mod_names] overrides</code> (for example <code>"kubejs=Pack Scripts"</code>). Empty by default. JEI and WTHIT pick up a change after a restart.<br><!-- screenshot CC6: the Mods screen with a renamed mod --></li></ul></div>

***

## <u><strong>Performance</strong></u>

Creative Common skips work the game does not need: random ticks on blocks that can no longer change, and slow code paths in WorldEdit, Quark, Armor Trims, Immersive Weathering, Create: Gravity and Nock Enough Arrows. Each mod-specific change only runs with the tested version of that mod.

### Tick performance

<div class="spoiler"><ul><li><strong>Idle random ticks:</strong> Blocks that can no longer change on a random tick (full-grown colonies, waxed lanterns, finished flower bushes) stop asking for them, so chunk sections holding only such blocks are skipped. The 19 default rules cover blocks from Farmer's Delight, Supplementaries, Fungi Delight, Nether's Delight, Immersive Engineering, Neapolitan, Redeco and Floral Enchantment; plain vanilla blocks are unchanged. Section: <code>[perf] idleRandomTicks</code>, <code>idleRandomTickRules</code> (one line per block and state). Restart to apply.</li><li><strong>Create: Gravity dimension limit (Create: Gravity 1.2.0 to 1.2.x):</strong> Its per-entity work (a biome lookup and gravity update for every living entity, every tick) only runs in the dimensions listed in <code>[perf] gravityDimensions</code> (default the End). Switch: <code>[perf] gravityLimitDimensions</code>.</li><li><strong>Faster random ticks (Immersive Weathering 1.2.10 to 1.2.x):</strong> Immersive Weathering's random tick handling is faster. JVM flag <code>-Dcreativecommon.iwFastTick=false</code> turns it off.</li><li><strong>Whistle goal (Nock Enough Arrows 1.2.0 to 1.2.x):</strong> The whistle goal skips its search when no whistling arrow exists.</li><li><strong>Worn horse armor effects:</strong> Effects that another Creative mod or a pack script gives through worn horse armor are applied every 100 ticks instead of every tick, and last long enough to stay on. Key: <code>[perf] mountEffectIntervalTicks</code> (1 to 1200).</li></ul></div>

### Start-up and world loading

<div class="spoiler"><ul><li><strong>WorldEdit start-up stall (WorldEdit 7.2.12 to 7.2.x):</strong> Skips building its full block state table at server start, a long stall in large packs.</li><li><strong>Item list caching (Armor Trims 1.3.3 to 1.3.x):</strong> Its item lists are built once and cached.</li><li><strong>End teleports (Quark 3.4-418 to 3.4.x):</strong> Quark's Myalite viaduct teleport hook no longer runs outside the End, or in the End when the target chunks are not loaded, so teleports no longer force chunk generation.</li></ul></div>

***

## <u><strong>Bug fixes</strong></u>

Fixes for crashes and hangs at launch, in game and at exit, and for vanilla bugs that show up in multiplayer. None of them has a setting; the launch fix has a JVM flag.

### Launch and exit

<div class="spoiler"><ul><li><strong>Crash at launch with about 420 or more mods:</strong> Forge leaves a file handle open for each mod jar, which made the window fail to open on clients with about 420 or more jars. The handles are freed just before the window is created. By default this runs only on Linux with 300 or more mod files; <code>-Dcreativecommon.closeStaleJars=true</code> forces it and <code>=false</code> turns it off.</li><li><strong>Client never exiting after quit:</strong> On some NVIDIA drivers the window closed but the process kept running. Fixed.</li><li><strong>Launch crash (Immersive Portals 2.3.7 to 2.3.x with Heartstone 1.1.2 to 1.1.x):</strong> Client crash at launch fixed.</li></ul></div>

### Crashes in game

<div class="spoiler"><ul><li><strong>"Accessing LegacyRandomSource from multiple threads" crashes:</strong> Each world's shared random is thread safe.</li><li><strong>Unbound holder crashes:</strong> Checking an unregistered registry entry's id returns false instead of throwing, which fixes crashes in mods that make that check.</li><li><strong>World join crash (Immersive Portals 2.3.7 to 2.3.x with Serene Seasons):</strong> Crash when joining a world fixed.</li></ul></div>

### Multiplayer and smaller fixes

<div class="spoiler"><ul><li><strong>Ghost blocks on dedicated servers:</strong> Vanilla 1.19.2 corrupts multi-block updates once a pack has more than 524,288 block states. Fixed, along with the client crash from a missing block state in those packets.</li><li><strong>Creative pick block deleting the held item:</strong> Fixed on servers (MC-197793). The fix runs on the client, so players need Creative Common installed.</li><li><strong>Chat key typed into the chat box:</strong> Opening chat with <code>/</code> or <code>T</code> sometimes also typed that key into the box (MC-122477). Fixed.</li></ul></div>

***

## <u><strong>Saves, configs and servers</strong></u>

Worlds keep loading when a Creative mod renames or merges content, config files can be edited while the game runs, and a dedicated server sends its real trades to clients.

### Renamed and merged ids

<div class="spoiler"><ul><li><strong>Swap lists:</strong> When a mod renames or removes an item, block, effect or potion, old ids are remapped on load, for good, so data saved under an old name loads on every later start. Potions made before a rename keep their effect, and data a mod stores under a renamed key in block entities, entities and items is moved to the new key.</li><li><strong>Item merges:</strong> Items merged into another are converted when a world loads (off by default), when player data loads, when a container opens, and once after an update. Operators can run <code>/ccswap items</code> to convert everything loaded at once. Triggers: <code>[swappers]</code> in <code>creativecommon-swaps.toml</code>.</li><li><strong>Load report:</strong> For ten minutes after a server starts, any listed id that still fails to load, including blocks in chunks, is counted and logged by name.</li><li><strong>Config carry-over:</strong> Config files and sections that move from one Creative jar to another are copied over, so edited values survive an update.</li></ul></div>

### Configs and servers

<div class="spoiler"><ul><li><strong>Config reload:</strong> Changes saved to any Creative mod's config file while the game runs apply after about a second. Settings marked "restart to apply" still need a restart. JVM flag <code>-Dcreativecommon.configWatcher=false</code> turns the watcher off.</li><li><strong>Trade sync:</strong> On a dedicated server, clients receive the server's villager and wandering trader trades (map and treasure trades excepted), so recipe viewers that show trades list the server's offers instead of vanilla's.</li></ul></div>

***

## <u><strong>For mod and pack authors (KubeJS)</strong></u>

Creative mods ship their KubeJS scripts inside their own jars, and Creative Common loads them and provides the helpers they share, so each mod can be dropped into any pack without copying files. Packs can use the same helpers.

### Scripts and helpers

<div class="spoiler"><ul><li><strong>KubeJS scripts loaded from mod jars:</strong> Load order: Creative Common's scripts, then any jar script headed <code>// phase: helpers</code>, then the pack's <code>startup_scripts</code>, then every other jar script. The <code>// priority:</code>, <code>// requires:</code> and <code>// packmode:</code> headers are honored.</li><li><strong>Shared helpers:</strong> Recipes (<code>global.NCH</code>, with <code>NCH.forPack</code> for another namespace, <code>NCH.cfg</code> for values read from a config, and sandpaper polishing), tags (<code>global.tags</code>), composting, villager and wandering trader trades, registration (<code>reg.forPack</code>) and shared tooltip lines (<code>global.tooltips</code>).</li><li><strong>Dictionaries:</strong> Item, block, fluid, food, effect, entity, tool, profession and multiblock dictionaries skip any mod that is not installed, so scripts can name optional content safely. Recipe removals that name a missing mod are skipped, with one summary line per absent mod instead of an error per recipe. At server start, dictionary tags that are unknown or empty are logged.</li><li><strong>Armor and tool effect frameworks:</strong> Scripts can give armor sets, held tools and horse armor passive and on-hit effects, with matching tooltip lines.</li></ul></div>

### Tags and data

<div class="spoiler"><ul><li><strong>Plantable item tags:</strong> Every item that plants something is sorted into seeds, plantable crops, saplings, fungi, water plants, vines or vertical crops (<code>#creativecommon:plantable/...</code>, all of them in <code>#creativecommon:plantable</code>). The kind is read from the block the item places, so plants from any mod are covered without a list.</li><li><strong>Damage tags:</strong> 32 tags that group damage sources (fire, magic, elemental, physical, machinery and more) for other mods to use, since Minecraft 1.19.2 has no damage types. <code>[damage_tags] logSeenSources</code> logs each damage source once, for finding sources no tag covers (off by default).</li><li><strong>Shared item tags:</strong> <code>forge:concrete</code>, <code>forge:wool</code>, <code>forge:rope</code>, <code>creativecommon:bark</code>, <code>creativecommon:metal_dusts</code>, and <code>creativecommon:smokable/...</code> for the shapes of the 7 vanilla woods.</li><li><strong>Loot tables that name optional mods:</strong> Entries for missing mods are dropped instead of failing the whole table, and a top-level <code>forge:conditions</code> list is honored.</li><li><strong>KubeJS fixes (KubeJS 1902.6.2-build.73 to 1902.6.x):</strong> Client resource scripts in jars run at game start, not only after F3+T; tag scripts see datapack namespaces on the first load; the in-memory datapack lists only the folder asked for, not siblings whose names start the same.</li></ul></div>

### Profiling

<div class="spoiler"><ul><li><strong>Java Flight Recorder events:</strong> While a recording runs, Creative Common writes events for server and dimension ticks, chunk waits (with the requesting stack), entity and block entity time by type, KubeJS event handlers (by script and line), world generation and lighting, pathfinding, spawns, functions, scheduled ticks and neighbor updates, client frames and chunk builds, and loading steps (reload listeners, KubeJS scripts, saved data, JEI plugins). Without a recording each hook costs one boolean check. <code>-Dcreativecommon.perf.densityFunctions=true</code> adds density function timing.</li></ul></div>

***

## <u><strong>Settings</strong></u>

<div class="spoiler"><p>Out of the box, Creative Common leaves vanilla alone except for these, each with its own switch: level caps, the Fire Immunity name, the HUD icon lists, idle random ticks, Create: Gravity's dimension limit, Brain Freeze (needs a mod that fills its tag), the two-column effect list, the plantable tooltip, the tip bar, the changelog viewer (needs a pack changelog), and chat signing off. Any pack can change these in <code>config/creativecommon-common.toml</code> (client keys in <code>creativecommon-client.toml</code>):</p><table><thead><tr><th>Setting</th><th>What it does</th><th>Default</th></tr></thead><tbody><tr><td><code>[advancements] enabled</code></td><td>Load advancements (vanilla, mods and datapacks)</td><td>true</td></tr><tr><td><code>[recipe_book] unlocks</code></td><td>Allow recipe unlocks and new-recipe toasts</td><td>true</td></tr><tr><td><code>[creative_menu] disabled</code></td><td>Creative players open the survival inventory</td><td>false</td></tr><tr><td><code>[creative_menu] orphanTabItems</code></td><td>Items with no creative tab to list anyway (restart)</td><td>5 items</td></tr><tr><td><code>[privacy] acceptUnsignedChat</code></td><td>Dedicated servers accept players without a chat signing key</td><td>true</td></tr><tr><td><code>[privacy] blockMojangReporting</code></td><td>Client file: chat is never signed or reportable (restart)</td><td>true</td></tr><tr><td><code>[effects] remap</code>, <code>categoryOverrides</code>, <code>removed</code></td><td>Swap, recategorize or block effects</td><td>empty</td></tr><tr><td><code>[effects] forceHudIcon</code>, <code>forceHudIconItems</code></td><td>Hidden effects that keep their HUD icon, by effect (needs Creative Compat) or by item</td><td>3 effects, 4 sources</td></tr><tr><td><code>[effects] levelCaps</code></td><td>Highest level per effect</td><td>87 effects at I</td></tr><tr><td><code>[magic_resistance]</code></td><td>Cut per level and the effects whose ticks it stops</td><td>0.2; Poison, Wither</td></tr><tr><td><code>[brain_freeze]</code></td><td>Switch, count window, chance step and lengths</td><td>on, 60 s, 0.2, 5 to 20 s</td></tr><tr><td><code>[perf] idleRandomTicks</code>, <code>idleRandomTickRules</code></td><td>Idle random tick skipping and its rules (restart)</td><td>on, 19 rules</td></tr><tr><td><code>[perf] gravityLimitDimensions</code>, <code>gravityDimensions</code></td><td>Create: Gravity's per-entity work only in the listed dimensions; Creative Compat's low gravity reads the same list</td><td>on, the End</td></tr><tr><td><code>[perf] mountEffectIntervalTicks</code></td><td>Ticks between worn horse armor effect updates</td><td>100</td></tr><tr><td><code>[changelog]</code></td><td>Changelog viewer, its two buttons and the update bubble</td><td>all on</td></tr><tr><td><code>[loading_tips] enabled</code>, <code>cycleSeconds</code></td><td>Client file: tip bar and seconds per tip</td><td>on, 10</td></tr><tr><td><code>[mod_names] overrides</code></td><td>Mod display names in JEI, WTHIT and the Mods screen</td><td>empty</td></tr><tr><td><code>[damage_tags] logSeenSources</code></td><td>Log each damage source once</td><td>false</td></tr><tr><td><code>[swappers]</code> (<code>creativecommon-swaps.toml</code>)</td><td>When merged items are converted: world load, player data load, container open, command, once after an update</td><td>all but world load</td></tr></tbody></table><p>JVM flags: <code>-Dcreativecommon.closeStaleJars</code>, <code>-Dcreativecommon.configWatcher=false</code>, <code>-Dcreativecommon.iwFastTick=false</code>, <code>-Dcreativecommon.perf.densityFunctions=true</code>. With Create and Creative Compat installed, the file can also be edited in game through Create's config screen.</p><!-- screenshot CC9: Create's config screen open on Creative Common's effects section --></div>

***

## <u><strong>Requirements</strong></u>

|                        |Version                               |
| ---------------------- |------------------------------------- |
| Minecraft              |1.19.2                                |
| Forge                  |43 or newer                           |
| KubeJS                 |1902.6.2-build.73 or newer (1902.6.x) |
| Rhino and Architectury |required by KubeJS                    |

Every Creative mod listed above needs Creative Common 1.3.0 or newer.

Everything else is optional; the mod each change needs is named in brackets in the families above.

Both client and server need it.

***

## <u><strong>Source, issues and license</strong></u>

*   Source code and issue tracker: [github.com/SaintAlfonzo/CreativeEngineering](https://github.com/SaintAlfonzo/CreativeEngineering)
*   License: GNU GPL v3 (GPL-3.0-only). Includes code adapted from Immersive Weathering by Ordana, MehVahdJukaar and Keybounce (LGPL v3), a shaded copy of commonmark-java (BSD 2-Clause), and loading screen tips from Loading Tips by Naw7k (MIT). The tip format follows Loading Screen Tips by UltrusBot (MIT). The full notices are in the jar.
*   Free to include in modpacks.
