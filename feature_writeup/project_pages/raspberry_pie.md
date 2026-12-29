<!--
Rebuilt 2026-12-01 from the owner's screenshots (images/raspberry_pie/shots/). Image sources below are the
CurseForge attachments of the collages in images/raspberry_pie/ (built from the screenshots by build_collages.sh
there); a rebuilt collage must be uploaded again and its URL replaced here. Markers for the owner, invisible on
CurseForge:
  <!- - screenshot: ... - -> a shot that belongs here and does not exist yet
  <!- - more shots: ... - -> a section that has a shot but would read better with more
-->

# Spice of Life: Raspberry Pie Edition

**Choosable diet bonuses on top of Spice of Life: Apple Pie Edition.** Raspberry Pie turns food variety into a bonus ladder: extra hearts, armor toughness, knockback resistance, always-on effects, effect slots you fill yourself, and one-time effect unlocks. Eating many different and high value foods climbs the ladder; repeating the same and low value food does not. Drinks are kept out of the food diet and have their own book, the Liquid Diet Log. It works with only Minecraft Forge and its own jar: Apple Pie and Spice of Life: Carrot Edition come bundled inside it.

<img src="https://media.forgecdn.net/attachments/2310/395/rp_hero-png.png" alt="Diet Ladder page and the Diet Bonuses screen at diversity 22.56" width="740">

**How it works, in four steps:**

1.  **Eat different foods.** Apple Pie scores how varied your last 32 meals are: your food diversity.
2.  **Climb the ladder.** Each diversity threshold gives a bonus: hearts, toughness, knockback resistance, an always-on effect, an effect slot or a one-time unlock.
3.  **Fill your slots.** Each effect slot holds one unlocked effect of your choice. Filling a slot and changing its level are free.
4.  **Pay to change your mind.** Changing a slot to another effect, or dropping it, ages your oldest foods out of the diet, which lowers your diversity.

Every feature below works in a standalone install. The ladder, the settings and the effect pool are plain files you can edit. A line that names a mod in brackets only applies when that mod is installed. The screenshots are from a modpack that renames some effects (Fire Resistance shows as Fire Immunity) and adds other mods' icons and inventory tabs.

***

## <u><strong>AI disclosure</strong></u>

This mod is built with AI. Claude (Anthropic), run through Claude Code, writes most of the code, data and documentation under the author's direction; the author sets the design, makes the decisions and tests in game. Textures are not AI-generated: they are human-made art, or recolors of it.

***

## <u><strong>Food diversity</strong></u>

What your diversity is, which foods count, and the Diet Log where you read it.

### How diversity is scored

<div class="spoiler"><ul><li><strong>Apple Pie does the scoring:</strong> Each food has a diversity value ("Full meal"). A meal counts less the more recently you ate the same food, and a food stops counting once it falls out of the last 32 meals (Apple Pie's <code>endDecay</code>, 32 by default). Your diversity is the sum. Raspberry Pie reads that score and applies every bonus at its threshold.</li><li><strong>Shown rounded down:</strong> Diversity is printed with two decimals and rounded down everywhere, so 4.97 does not count as 5.</li><li><strong>Food tooltips:</strong> Every food that counts shows "Diversity: X", or "Diversity: X (contributes Y)" while it is in your last 32 meals, with Apple Pie's "Last eaten: N meals ago" line under it.<br><img src="https://media.forgecdn.net/attachments/2310/403/rp_tooltip-png.png" alt="Bread tooltip: Diversity 0.80 (contributes 0.77), last eaten 1 meal ago; the Overview page at diversity 22.56" width="560"></li><li><strong>Current and highest:</strong> Raspberry Pie also keeps the highest diversity you have ever reached. Current diversity drives every bonus except one-time unlocks, which follow the highest.</li></ul></div>

### The Overview page

<div class="spoiler"><ul><li><strong>Last 32 Meals:</strong> The Diet Log's first page shows your last 32 meals as an icon grid, newest first, repeats included, with your current diversity under it. A meal leaves the grid when its food leaves the window, so a slot change or drop closes the gap.<br><img src="https://media.forgecdn.net/attachments/2310/399/rp_meals-png.png" alt="Overview page at diversity 0, 5.81 and 54.19" width="740"></li><li><strong>Hover a meal:</strong> "N. Name", "Full meal: X diversity" (the food's base value) and "This meal: Y diversity" (what that meal adds). When you ate the food more than once, a "Food total" line shows what the food adds in all and the single meal's line is struck through.<br><img src="https://media.forgecdn.net/attachments/2310/398/rp_meal_hover-png.png" alt="Meal hovers: Golden Carrot 2.00 of 2.00; Bread eaten three times, food total 0.77" width="620"></li><li><strong>Diversity icon:</strong> The food beside the number is the eaten food closest to the average value of your recent meals, so it changes as your diet improves. While nothing is eaten it is a fallback item (seeds by default).</li></ul></div>

<!-- more shots: the Overview page gate line ("N more unique foods to activate diet"), needs minFoodsToActivate above 0 in Apple Pie's server config -->

### What counts

<div class="spoiler"><ul><li><strong>Unique-food gate:</strong> Below Apple Pie's <code>minFoodsToActivate</code> no bonus is active, and the Overview page shows "N more unique foods to activate diet". By default (<code>uniqueFoodsToActivate = true</code>) the count is of different foods eaten since the counter last reset, so eating one food over and over never opens the gate. Apple Pie's own default for <code>minFoodsToActivate</code> is 0, which opens the gate at once.</li><li><strong>Drinks stay out of the diet:</strong> A drink has no diversity, does not age your other foods, does not count toward the gate and does not appear in the Diet Log. Drinks go to the Liquid Diet Log instead (below).</li><li><strong>Food values from any mod:</strong> Food mods and packs can set each food's diversity value (see Food diversity tables below). Without a table, Apple Pie's own values stand.</li></ul></div>

<!-- screenshot: the gate line on the Overview page; a drink's tooltip with no Diversity line -->

### The Diet Log

<div class="spoiler"><ul><li><strong>Where it all shows:</strong> Apple Pie's Food Book is renamed Diet Log and gains pages: the Overview (page 1), the Diet Ladder (page 2) and the Milestones (page 3 on). A Diet Bonuses button under the book opens the effect screen. The mouse wheel flips pages.</li><li><strong>Crafting:</strong> Shapeless, a book and any food. In a standalone install "food" is any item that can be eaten except drinks and carrots (a book and a carrot make the Food Dictionary). Packs can add to the exclusion tag <code>#solraspberrypie:diet_log_excluded</code>. Apple Pie's own recipe for the book is removed.</li><li><strong>Starting books:</strong> A new player gets the Diet Log and the Liquid Diet Log once on first join (<code>giveBooksOnFirstJoin</code>).</li><li><strong>Size:</strong> The book is drawn larger than Apple Pie's and wider, and shrinks to fit a small window (client settings <code>bookScale</code> and <code>extraWidth</code>).</li></ul></div>

<!-- screenshot: Diet Log recipe. A GIF of the Just Enough Items recipe page cycling through several foods shows "any food" best; a still of a crafting table with a book and one food works too -->

***

## <u><strong>The diet ladder</strong></u>

The bonuses diversity gives, how to read them in the Diet Log, and what happens when your diet slips.

### Climbing the ladder

<div class="spoiler"><ul><li><strong>Diet Ladder page:</strong> The Diet Log's second page shows diversity now and highest ever, and a bar of five milestone values: from 0 at the start, then the last one reached and the next four. The green fill is your current diversity; the icons above each point are the bonuses there. Reached one-time unlocks leave the bar. A key under the bar names the six kinds of bonus.<br><img src="https://media.forgecdn.net/attachments/2310/396/rp_ladder_climb-png.png" alt="Diet Ladder page at diversity 0, 2, 5.81, 22.56 and 50" width="800"></li><li><strong>Icons:</strong> A bonus not yet reached alternates its placeholder icon (awkward potion for an unlock, diamond for a permanent buff, item frame for a slot) with the effect; a reached one shows the effect in the color frame of its kind. The icons can be changed in the client config.</li></ul></div>

### Milestones

<div class="spoiler"><ul><li><strong>Milestones pages:</strong> From page 3 on, every bonus is listed in order with its threshold. Active bonuses are green; bonuses not reached are gray. A one-time unlock you have reached is struck through: black while your current diversity is at or above it, gray below.<br><img src="https://media.forgecdn.net/attachments/2310/400/rp_milestones-png.png" alt="Milestones pages at diversity 5.81, 22.56 and 50" width="740"></li><li><strong>Single-level effects</strong> carry no numeral ("Night Vision", not "Night Vision I").</li></ul></div>

### Kinds of bonus

<div class="spoiler"><ul><li><strong>Hearts:</strong> extra maximum health, half a heart per rung by default.</li><li><strong>Attributes:</strong> armor toughness and knockback resistance.</li><li><strong>Permanent buffs:</strong> an effect that is always on while your diversity stays at its threshold, and is lost again if it drops. Shown at the top of the Diet Bonuses screen; hover one for its name and "Always on while your diversity stays high enough".</li><li><strong>Effect slots:</strong> a slot you fill with one unlocked effect (see Effect slots below).</li><li><strong>One-time unlocks:</strong> an effect you may put in a slot. Unlocks follow the highest diversity you ever reached, so they are never lost by a bad stretch of eating.</li></ul></div>

### The default ladder

<div class="spoiler"><ul><li><strong>Apple Pie's own ladder, rescaled:</strong> The built-in ladder is Apple Pie's default benefits (hearts, armor toughness, knockback resistance and always-on Speed, Haste, Strength, Regeneration and Luck) scaled to a top of 50; with Apple Pie's default settings a diet of vanilla foods reaches about 56 at most.</li><li><strong>Four effect slots</strong> at 5, 15, 27.5 and 40.</li><li><strong>Ten one-time unlocks:</strong> Regeneration I (5), Jump Boost I (8.8), Luck I (12.8), Night Vision (17.1), Water Breathing (21.5), Fire Resistance (26.3), Jump Boost II (31.4), Slow Falling (36.9), Jump Boost III (43) and Glowing (50). 44 bonuses in all.</li><li><strong>Fully editable:</strong> Every threshold, type and amount is in one JSON file per world, <code>serverconfig/solraspberrypie/ladder.json</code>, copied from the mod's built-in default (or from <code>defaultconfigs/solraspberrypie/ladder.json</code> when a pack ships one). It is read at server start and sent to each player on login. The file also sets the pool of effects slots may hold and each one's highest level.</li><li><strong>Ladder updates reach existing worlds:</strong> A world's ladder copy that you never edited is replaced when the mod ships a new default (the old copy is kept as a dated backup). An edited copy is kept, with one warning in the log.</li></ul></div>

### Losing and keeping bonuses

<div class="spoiler"><ul><li><strong>Diversity falls, bonuses go:</strong> Hearts, attributes, permanent buffs and slots switch off when your current diversity drops below their threshold, and come back when it rises again. A slot that switches off is grayed and keeps its choice; its effect returns on its own when the slot is reached again.</li><li><strong>Unlocks stay:</strong> Unlocked effects and levels stay available at any diversity. Below, a player at 13.09 who once reached 49.90 still has Jump Boost up to III in slot 1.<br><img src="https://media.forgecdn.net/attachments/2310/397/rp_levels-png.png" alt="Slot 1 at Jump Boost I, II and III at diversity 13.09, highest 49.90" width="620"></li><li><strong>Messages:</strong> Gained and lost bonuses, unlocks and covered slots show as action bar messages.</li><li><strong>Dying costs the window:</strong> Death ages your whole diet window out and resets the foods-eaten counter (Apple Pie's own reset on death is not used, because it would wipe the memory first). Unlocks and slot choices are kept.</li></ul></div>

<!-- screenshot: a grayed slot that kept its choice (fill slots 1 to 3, then lower diversity below 27.5 with /solrp diversity set: slot 3 grayed with its effect) -->
<!-- screenshot: an action bar message, readable ("You lost a bonus due to your diet: ..."); the ones in the jump boost shots are faded -->

***

## <u><strong>Effect slots</strong></u>

The Diet Bonuses screen: choosing, leveling, changing and dropping the effects in your slots.

### The Diet Bonuses screen

<div class="spoiler"><ul><li><strong>Opening it:</strong> Press P, click the Diet Bonuses button under the Diet Log, or click the diet bar on the survival inventory.</li><li><strong>Layout:</strong> Diversity now and highest at the top, then your permanent buffs, then one cell per slot, and a bar under the slots that fills toward each slot's threshold (5, 15, 27.5 and 40 by default). Slots not reached are dark.<br><img src="https://media.forgecdn.net/attachments/2310/402/rp_slots_by_diversity-png.png" alt="Diet Bonuses screen at diversity 0, 2, 22.56 and 49.90" width="620"></li><li><strong>Inventory diet bar:</strong> The survival inventory shows a bar of your active permanent buffs and slots; hover for details, click to open the screen. Shift+T unlocks it to drag it anywhere (it snaps to the inventory edges). It hides while the recipe book or the Curios panel is open, and Just Enough Items moves out of its way.</li></ul></div>

<!-- screenshot: the inventory diet bar on the survival inventory, recipe book closed, hovering one icon (the old screenshot list RP6) -->

### Filling a slot and changing its level

<div class="spoiler"><ul><li><strong>Filling is free:</strong> Click Choose on an empty slot and pick an unlocked effect; the picker marks it Free. The effect goes into the lowest empty slot, so filled slots pack from slot 1 upward.<br><img src="https://media.forgecdn.net/attachments/2310/401/rp_slot_fill-png.png" alt="Choose on slot 1, the picker offering Regeneration for free, slot 1 filled" width="800"></li><li><strong>Levels are free:</strong> The - and + buttons step the slot through every level you have unlocked for that effect; + is disabled at the highest one (see the Jump Boost shots above).</li><li><strong>Toggle effects:</strong> A ladder entry can be marked as a toggle: the player switches it on or off instead of choosing a level. The default ladder has none.</li></ul></div>

### Changing or dropping a slot

<div class="spoiler"><ul><li><strong>Changing the effect costs foods:</strong> Swapping a slot to a different effect ages out the 5 oldest foods in your diet window (<code>respecFoods</code>). Aged-out foods leave Apple Pie's food memory and count for nothing until eaten again, so every choice has a real cost in diversity. Hovering Change shows how many foods age out, and the picker marks a paid effect "Costs diversity: your oldest foods age out".</li><li><strong>Confirm panel:</strong> Every paid action opens a confirm panel first: diversity now and after, the foods that will age out, and the effects and slots that will be lost. Your highest diversity is not lowered. Below, changing slot 1 from Fire Resistance to Slow Falling: 49.90 to 48.11, five foods aged out, highest still 49.90.<br><img src="https://media.forgecdn.net/attachments/2310/392/rp_change-png.png" alt="Change hover, picker, confirm panel and the result at 48.11" width="620"></li><li><strong>Dropping a slot:</strong> Drop ages out foods until your highest active slot is lost; the slots above the dropped one move down to close the gap.</li><li><strong>Lowered entries:</strong> A food lowered by <code>/solrp diversity set</code> counts in the confirm panel's list and is marked with a "-" and a "Lowered" tooltip line.</li></ul></div>

<!-- screenshot: the Drop confirm panel (drop slot 1 with three slots filled: the foods it ages out and the slot it loses) -->

### Covered and replaced slots

<div class="spoiler"><ul><li><strong>No double dipping:</strong> An effect that is already a permanent buff is hidden from the picker, and a slot holding it is shown grayed as "Covered by a permanent buff"; changing it is free.</li><li><strong>Replacements:</strong> A ladder may mark one unlock as replacing another. Once the new one is unlocked, the old one leaves the picker and a slot holding it is grayed as "Replaced by X", not applied, and free to change.</li></ul></div>

<!-- screenshot: a covered slot (fill a slot with Regeneration below 15, then reach the permanent Regeneration buff: the slot grays with "Covered by a permanent buff") -->

### Effects in play

<div class="spoiler"><ul><li><strong>Refreshed on a timer:</strong> Diet effects are re-applied every 400 ticks with a duration of 800 ticks, so they never run out while you keep the bonus.</li><li><strong>Clean HUD:</strong> The effect icons in the inventory and the HUD can be replaced by the diet bar.</li><li><strong>Milk and totems:</strong> Milk, totems and <code>/effect clear</code> remove diet effects, which return on the next tick.</li><li><strong>Pause:</strong> Server operators can pause players with <code>/solrp pause</code>: Raspberry Pie then applies nothing for them and refuses slot actions, but removes no effect by itself; <code>/solrp resume</code> undoes it.</li></ul></div>

***

## <u><strong>Liquid Diet Log: a record of your drinks</strong></u>

**The Liquid Diet Log adds nothing.** It gives no bonus, no health and no effect, and drinks never change your food diversity. It is only a book that lists the drinks you have had.

### What it is

<div class="spoiler"><ul><li><strong>View only:</strong> The book lists every different drink you have had, newest first, the last 256. Each drink is shown once however often you drink it, with a count at the top ("N different drinks").</li><li><strong>No bonus from drinks:</strong> Drinks keep their own effects (a potion still gives its effect), but Raspberry Pie gives nothing for them and the ladder never reads this book.</li><li><strong>No penalty either:</strong> A drink has no diversity, does not push your foods out of the last 32 meals, does not count toward the unique-food gate and does not appear in the Diet Log.</li></ul></div>

<!-- screenshot: the Liquid Diet Log open with several drinks (milk, a potion, a modded drink), hovering one; the old screenshot list RP7 -->

### What counts as a drink

<div class="spoiler"><ul><li><strong>Drinks:</strong> potions, milk buckets and every item in <code>#solraspberrypie:drinks</code>, which includes <code>#creativedelight:food_type/drink</code>, <code>#farmersdelight:drinks</code>, <code>#brewinandchewin:fermented_drinks</code> and <code>#forge:drinks</code>. Packs can add to the tag.</li><li><strong>Tooltip:</strong> A drink's tooltip shows no Diversity line.</li></ul></div>

<!-- screenshot: a drink's tooltip (no Diversity line) beside a food's tooltip -->

### Crafting and reading it

<div class="spoiler"><ul><li><strong>Crafting:</strong> Shapeless, a book and any drink in <code>#solraspberrypie:drinks</code>. New players also get one on first join.</li><li><strong>Reading:</strong> Use the book to open it; the arrow buttons turn pages. It pauses the game in single player.</li><li><strong>Reset:</strong> <code>/solrp reset</code> clears it with the rest of a player's diet.</li></ul></div>

<!-- screenshot: Liquid Diet Log recipe. A GIF of the Just Enough Items recipe page cycling through drinks shows "any drink" best -->

***

## <u><strong>Food Dictionary: a record of your foods</strong></u>

**The Food Dictionary adds nothing.** It comes from the bundled Spice of Life: Carrot Edition 1.14.0, gives no bonus and does not change your diversity. It is only a book that lists the foods you have eaten and those you have not, in the order you choose.

### What it is

<div class="spoiler"><ul><li><strong>View only:</strong> The Food Dictionary lists every food in the game, eaten ("Already Tasted") and not yet eaten. The ladder never reads it; your diversity comes only from your last 32 meals in the Diet Log.</li><li><strong>No Carrot Edition hearts:</strong> The ladder owns the hearts, so the bundled Carrot Edition defaults to no hearts per milestone (<code>heartsPerMilestone = 0</code>) and one unreachable milestone (100000 foods), so no milestone message or particles show; its Overview page reads "0/0 Hearts Gained". Only the defaults change: a <code>solcarrot-server.toml</code> that sets other values keeps them.<br><img src="https://media.forgecdn.net/attachments/2310/393/rp_dictionary_overview-png.png" alt="Food Dictionary overview: 65/270 foods tasted, 0/0 hearts gained" width="200"></li><li><strong>Name:</strong> Carrot Edition's Food Book is renamed Food Dictionary, to tell it apart from the Diet Log.</li></ul></div>

### Sorting eaten foods

<div class="spoiler"><p>A button beside the eaten foods list cycles the order; hover it for the current one. The choice is saved in the client config.</p><table><thead><tr><th>Button icon</th><th>Order</th><th>Sorts by</th></tr></thead><tbody><tr><td>Golden carrot</td><td>Newest unlock first (default)</td><td>The food you tasted for the first time most recently</td></tr><tr><td>Clock</td><td>Latest eaten first</td><td>The food you ate most recently</td></tr><tr><td>Cooked beef</td><td>Highest food first</td><td>Hunger restored</td></tr><tr><td>Rabbit stew</td><td>Highest saturation first</td><td>Saturation restored</td></tr><tr><td>Suspicious stew</td><td>Highest diversity first</td><td>The food's base diversity value</td></tr><tr><td>Book and quill</td><td>Custom order</td><td>Your own list (below); skipped while the list is empty</td></tr></tbody></table><p><img src="https://media.forgecdn.net/attachments/2310/394/rp_dictionary_sort-png.png" alt="Eaten foods sorted by newest unlock, latest eaten, highest food, highest saturation and highest diversity" width="740"></p></div>

<!-- more shots: the custom order on the button (book and quill icon) -->

### Sorting uneaten foods

<div class="spoiler"><p>Set in the client config (<code>[foodDictionary] uneatenSort</code>); ties in every eaten order fall back to this one.</p><ul><li><strong>Mod and name</strong> (default): by mod, then A to Z.</li><li><strong>Name:</strong> A to Z.</li><li><strong>Easiest:</strong> lowest base diversity first, then hunger.</li><li><strong>Hardest:</strong> highest base diversity first, then hunger.</li><li><strong>Highest food</strong>, <strong>highest saturation</strong>, <strong>highest diversity:</strong> as for eaten foods.</li><li><strong>Custom order:</strong> your own list first, the rest after it.</li></ul></div>

<!-- screenshot: the uneaten foods pages, sorted Easiest and Hardest side by side -->

### Custom order and crafting

<div class="spoiler"><ul><li><strong>Your own order:</strong> List item ids in the client setting <code>[foodDictionary] customOrder</code>; listed foods come first in that order, the rest follow.</li><li><strong>Crafting:</strong> Carrot Edition's own shapeless recipe, a book and a carrot.</li><li><strong>Version:</strong> The sorting works only with Carrot Edition 1.14.0 exactly; with another version the book keeps Carrot Edition's own order.</li></ul></div>

<!-- screenshot: Food Dictionary recipe (book and carrot), a still in Just Enough Items or a crafting table -->

***

## <u><strong>Packs, servers and other mods</strong></u>

Food values from any mod or pack, operator commands, and what changes with optional mods.

### Food diversity tables

<div class="spoiler"><ul><li><strong>Any mod or pack can set food values:</strong> Raspberry Pie loads every <code>solraspberrypie/diversity/*.json</code> found in a loaded mod's jar (datapacks are not read), so a food mod can say how much each of its foods is worth. Files merge by mod id then file name; a later file wins for an id both list. Ids of mods that are not installed are skipped with one summary line.</li><li><strong>Safe on bad files:</strong> A file of the wrong shape is skipped with one error line, and a value that is not a finite number of 0 or more is skipped.</li><li><strong>Nothing shipped:</strong> Raspberry Pie includes no table of its own: without one, Apple Pie's own values stand.</li><li><strong>Synced:</strong> A dedicated server sends its table to each client on login and on <code>/reload</code>, so tooltips and the Diet Log match the server.</li></ul></div>

### Commands

<div class="spoiler"><p>All need permission level 2.</p><ul><li><code>/solrp reset [players] [carrot]</code>: resets a player's whole diet (no player: yourself): food memory and the foods-eaten counter, highest diversity and so every one-time unlock, slot choices, toggles and the Liquid Diet Log. Books and pause state are kept. Add <code>carrot</code> after the players to also clear their Carrot Edition food list.</li><li><code>/solrp diversity set [players] [value]</code>: replaces the food window with one Adjustment entry worth that value, so current and highest diversity both become it; the entry ages out like a meal.</li><li><code>/solrp diversity get [player]</code>: shows current and highest diversity.</li><li><code>/solrp ladder reset</code>: replaces the world's ladder file with the current default (the old file is kept as a dated backup) and re-applies it to everyone online.</li><li><code>/solrp pause [players]</code>, <code>/solrp pause list</code> and <code>/solrp resume [players]</code>: stop and restore Raspberry Pie's effects and slot actions for those players.</li></ul></div>

### Optional mods

<div class="spoiler"><p>None of these are required. Changes that alter another mod's code are tied to the versions given; with any other version they are turned off and one warning is logged, so an update never crashes the game.</p><ul><li><strong>Just Enough Items (11 or newer):</strong> The overlay stays clear of the inventory diet bar; the internal marker item is hidden.</li><li><strong>AppleSkin (2.4.2):</strong> The saturation icons sit on the hunger row of food tooltips, or on their own line with <code>saturationOwnLine</code>; the diversity line itself needs no AppleSkin.</li><li><strong>Spice of Life: Carrot Edition (1.14.0 or newer):</strong> Already bundled; replacing or removing it never stops the game from starting. Its Food Dictionary gets the sorting above and is renamed; the sorting needs exactly 1.14.0.</li><li><strong>Creative Common:</strong> Diet effects count as permanent in its two-column inventory effect list. Not required.</li></ul></div>

***

## <u><strong>Settings and defaults</strong></u>

<div class="spoiler"><p>Raspberry Pie writes no Apple Pie settings. It runs on whatever the world's <code>solapplepie-server.toml</code> says, Apple Pie's defaults included. It logs one boxed warning at server start for a setting it cannot work with, and an info line for settings that only change how it behaves. Its own files are <code>serverconfig/solraspberrypie-server.toml</code> (per world), <code>config/solraspberrypie-client.toml</code> (client) and <code>serverconfig/solraspberrypie/ladder.json</code>:</p><table><thead><tr><th>Setting</th><th>Default</th><th>What it does</th></tr></thead><tbody><tr><td><code>[diet] uniqueFoodsToActivate</code> (per world)</td><td>true</td><td>The gate counts different foods, not every meal</td></tr><tr><td><code>[diet] respecFoods</code> (per world)</td><td>5</td><td>Foods aged out when a slot changes to a different effect</td></tr><tr><td><code>[diet] effectDuration</code> (per world)</td><td>800 ticks</td><td>Duration of every diet effect instance</td></tr><tr><td><code>[diet] refreshInterval</code> (per world)</td><td>400 ticks</td><td>How often diet effects are re-applied; keep it well below the duration</td></tr><tr><td><code>[diet] pauseEndsOnRelog</code> (per world)</td><td>false</td><td>Whether <code>/solrp pause</code> ends when the player logs out</td></tr><tr><td><code>[diet] giveBooksOnFirstJoin</code> (per world)</td><td>true</td><td>Both books on a player's first join</td></tr><tr><td><code>[dietLog] bookScale</code> (client)</td><td>1.4</td><td>Diet Log size; shrinks to fit a small window</td></tr><tr><td><code>[dietLog] extraWidth</code> (client)</td><td>48 pixels</td><td>Widens the Diet Log background; 0 is Apple Pie's own width</td></tr><tr><td><code>[dietLog.pages.*]</code> (client)</td><td>per page</td><td>Position and scale of each page's content</td></tr><tr><td><code>[dietLog] diversityIconFallback</code> (client)</td><td>vanilla seeds, rotten flesh, spider eye</td><td>Icon beside the diversity value while nothing has been eaten</td></tr><tr><td><code>[foodDictionary] uneatenSort</code>, <code>eatenSort</code>, <code>customOrder</code> (client)</td><td>mod and name; newest unlock; none</td><td>Food Dictionary order</td></tr><tr><td><code>[icons] unlock</code>, <code>permanentBuff</code>, <code>slot</code> (client)</td><td>awkward potion, diamond, item frame</td><td>Diet Log icons per bonus kind; first loaded item wins</td></tr><tr><td><code>[tooltips] saturationOwnLine</code> (client)</td><td>false</td><td>AppleSkin saturation icons on their own tooltip line</td></tr><tr><td><code>[widget] enabled</code>, <code>locked</code>, <code>x</code>, <code>y</code> (client)</td><td>true, true, 178, 0</td><td>The diet bar on the survival inventory and its position</td></tr></tbody></table><p>Settings Raspberry Pie cannot work with (warning in the log), in Apple Pie's file: <code>resetOnDeath = true</code> (the memory is wiped before it can be aged out) and <code>startDecay</code> above <code>endDecay</code>. <code>minContribution</code> above 0 only logs an info line: foods past the decay window still count a little, but foods aged out by Raspberry Pie count nothing. Apple Pie's own benefit lists are kept off, because the ladder replaces them. Keys: P opens the effect screen, Shift+T locks or unlocks the bar; both can be rebound.</p></div>

***

## <u><strong>Requirements</strong></u>

|                                   |Version                           |
| --------------------------------- |--------------------------------- |
| Minecraft                         |1.19.2                            |
| Forge                             |43 or newer                       |
| Spice of Life: Apple Pie Edition  |2.2.0 exactly, bundled in the jar |

Spice of Life: Carrot Edition 1.14.0 is bundled too and optional. Both come nested unmodified inside the Raspberry Pie jar; do not install loose copies unless you want to replace the bundled ones. Raspberry Pie does not need Creative Common or KubeJS.

Optional: Just Enough Items 11 or newer, AppleSkin 2.4.2, Spice of Life: Carrot Edition 1.14.0 (bundled) and Creative Common; see "Optional mods" above.

Both client and server need it, and their versions must match.

***

## <u><strong>Source, issues and license</strong></u>

*   Source code and issue tracker: [github.com/SaintAlfonzo/CreativeEngineering](https://github.com/SaintAlfonzo/CreativeEngineering)
*   License: GNU GPL v3 for Raspberry Pie's own code. It is an add-on that mixes into Apple Pie at runtime and copies none of its code. The bundled Spice of Life: Apple Pie Edition by tarinoita (forked from Spice of Life: Potato Edition by Kevun1 and the Carrot Edition team) and Spice of Life: Carrot Edition by Cazsius, Talonos and juliand665 are unmodified and under LGPL v2.1; their source is attached to every release. The Liquid Diet Log texture is an unmodified copy of Apple Pie's Food Book texture. The full notices are in the jar.
*   Logo: the graph is adapted from the logo of Spice of Life: Apple Pie Edition by tarinoita (LGPL v2.1; pie removed, colors changed). The pie is the Raspberry Pie texture from [Hearth and Harvest](https://www.curseforge.com/minecraft/mc-mods/hearth-and-harvest) by AlabasterLeking (MIT License, copyright AlabasterLeking), with an edited crust.
*   Free to include in modpacks.
