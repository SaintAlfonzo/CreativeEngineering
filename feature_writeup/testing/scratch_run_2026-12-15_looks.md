<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Owner looks, scratch run 2026-12-15 (r1215)

Rows whose text checks passed and whose shots only the owner can judge. Run doc: [scratch_run_2026-12-15.md](scratch_run_2026-12-15.md).

## curios

- [CQ-CMP-58](../../test_captures/judgement/r1215_sheets/CQ-CMP-58.png) A corpse keeps the curios layout
- [CQ-CMP-59](../../test_captures/judgement/r1215_sheets/CQ-CMP-59.png) No Lightman's Currency buttons on the inventories; Alt+T opens the Team Manager
- [CQ-CMP-60](../../test_captures/judgement/r1215_sheets/CQ-CMP-60.png) Curios and Cosmetic Armor screens open each other; a held item is not lost
- [CQ-CMP-62](../../test_captures/judgement/r1215_sheets/CQ-CMP-62.png) Attribute descriptions on the Attributes screen (owner reviews the wording)
- [CQ-CMP-63](../../test_captures/judgement/r1215_sheets/CQ-CMP-63.png) Cosmetic Curios items fit the cosmetic armor slots, not the real ones
- [CQ-CMP-64](../../test_captures/judgement/r1215_sheets/CQ-CMP-64.png) Cosmetic Curios items on an armor stand
- [CQ-CMP-65](../../test_captures/judgement/r1215_sheets/CQ-CMP-65.png) Arrows beside an open backpack step through the carried ones
- [CQ-CS-16](../../test_captures/judgement/r1215_sheets/CQ-CS-16.png) A sash opens quiver, spyglass and two charm slots; taking it off gives the items back
- [CQ-CS-18](../../test_captures/judgement/r1215_sheets/CQ-CS-18.png) Compass slot takes compasses only; the HUD follows each target

## r1201d rows CC13

- [CQ-CC13-02](../../test_captures/judgement/r1215_sheets/CQ-CC13-02.png) melt and salt tooltip: salt and saltable blocks show the melting hint: ice_tooltip: the gray "Saltable" line under the name; salt_tooltip and salt_melt_tooltip: a gray "Usable on ice and snow" line under the name, no removed-item line on the salt dust
- [CQ-CC13-03](../../test_captures/judgement/r1215_sheets/CQ-CC13-03.png) level-capped effect tooltip: a capped effect shows level I everywhere: hud: context only (icons, no numerals anywhere); inventory_effects: Nausea without a level numeral, Speed shows III; inventory_effect_hover_0 / _1: the hovered icon's tooltip (compact column) or the wide list, Nausea without a numeral, Speed III; potion_tooltip: "Nausea (1:00)" with no numeral; wine and JEI page not captured here (a JEED effect page has no driver screen; owner playtest)
- [CQ-CC13-04](../../test_captures/judgement/r1215_sheets/CQ-CC13-04.png) wooden composters look right in the world (side texture palette): per wood (planks row in front: spruce, birch, dark oak, jungle, acacia, mangrove, twisted, ancient, blossom, azalea, crimson, warped) the empty, filling (level 4) and ready (level 8) composters; the compost gaps take each plank's darkest shades, no missing texture; on approval the `sources.csv` composter rows go from `confirm` to `ok`
- [CQ-CC13-05](../../test_captures/judgement/r1215_sheets/CQ-CC13-05.png) potion names in the jar: Creative Common alone names its 12 vanilla-effect potions: potion_name: "Potion of Health Boost" as the item name, not a raw key

## r1201d rows CEN

- [CQ-CEN-02](../../test_captures/judgement/r1215_sheets/CQ-CEN-02.png) the box looks as before under Creative Engineering: shots: no purple-black anywhere; each face one tile of the sheet (taped top, flap bottom, handles on north and south, labels on east and west, as CQ-CMP-09); the WTHIT overlay on face_north_wthit names Weathered Cardboard Box and Creative Engineering; held and inventory icons show the box model; jei_recipe shows the splashing recipe and the box (hover its mod line by hand if JEI's mod name is not in the shot)

## r1201d rows CMP

- [CQ-CMP-18](../../test_captures/judgement/r1215_sheets/CQ-CMP-18.png) Corpse screen sections look-check (screenshot): sections_idle: top row 4 armor, 4 cosmetic (gold helmet leftmost, gold boots at the right end, the middle two show armor silhouettes), offhand at the right end; a Curios-style panel on the window's left edge with one slot per curio (back, belt, necklace, ring, ring); no Additional Items button; curio_hover: the tooltip names "Curio: Ring"; two_columns: 15 curios, a second column further left past 12
- [CQ-CMP-20](../../test_captures/judgement/r1215_sheets/CQ-CMP-20.png) The corpse model wears its own cosmetic armor, not the player's current one: corpse_gold: the corpse wears the gold helmet (its own cosmetic stack), not the leather one; corpse_iron: after the gold helmet was taken it shows the iron helmet; self_third_person: the living player still wears the leather cosmetic helmet and the corpse beyond it the iron one
- [CQ-CMP-21](../../test_captures/judgement/r1215_sheets/CQ-CMP-21.png) Corpse player model wears the corpse's curios and an Elytra Slot elytra (look-check with CQ-CMP-18): (with the CQ-CMP-18 shots; owner review 2026-11-28: the old shots were 4 blocks out, front and side only, so the belt and elytra could not be judged, now 2 blocks out with a back view) model_front: the necklace and the belt at the waist; model_back: the elytra over the iron chestplate (and the belt buckle); model_side: both in profile; *_taken: elytra and belt gone in all three views, necklace still shown. Hand: one curio with its render toggled off does not show
- [CQ-CMP-22](../../test_captures/judgement/r1215_sheets/CQ-CMP-22.png) Corpse skeleton wears its curios, an Elytra Slot elytra and its cosmetic armor (look-check with CQ-CMP-18): (with the CQ-CMP-18 shots) skeleton_dressed: the skeleton wears the gold helmet over the iron one, belt, necklace and the elytra over the chestplate; skeleton_taken: iron helmet shows, elytra gone; wither_dressed: the wither skeleton dressed the same. Hand: the render-toggled curio does not show
- [CQ-CMP-26](../../test_captures/judgement/r1215_sheets/CQ-CMP-26.png) Corpse skeleton shows a Customizable Elytra elytra's dye and banner (look-check with CQ-CMP-18): (with the CQ-CMP-18 shots; owner review 2026-11-28: the skeleton shots now look from behind, 2 blocks out, since the wings are on its back) own_wings: the living player's wings, left red, right the banner; skeleton_custom: the skeleton's wings show the same dye and banner; skeleton_vanilla: plain vanilla elytra wings
- [CQ-CMP-30](../../test_captures/judgement/r1215_sheets/CQ-CMP-30.png) JEI grouped pages follow [jei] pagesOff: salt_uses_off: no Seasoning page (salt's seasoning crafts on the Crafting / Mixing pages); tipped_arrow_off: no Tipped Arrows page (Crafting / Spout); canning and potion_buckets open; with the empty list the Seasoning and Tipped Arrows pages open too (a jei_category step that fails = page missing)
- [CQ-CMP-31](../../test_captures/judgement/r1215_sheets/CQ-CMP-31.png) Powdered sugar block still shows its slowdown in the WTHIT speed line: the WTHIT run speed line on the powdered sugar block shows the 0.43x stuck multiplier (owner, 2026-11-25) (look_at_block; inside_block if WTHIT shows it from inside)
- [CQ-CMP-32](../../test_captures/judgement/r1215_sheets/CQ-CMP-32.png) A wine still lists its compound effect's parts under When Applied: the parts (Jump Boost and the mid-air jump line) listed under "When Applied:" as before
- [CQ-CMP-33](../../test_captures/judgement/r1215_sheets/CQ-CMP-33.png) Ancient corpses keep their names; mixed jars and the Sample Syringe tab unchanged: names "Ancient Corpse" / "Ancient Remains" (shots and the entities line); both cookies in one jar (be line); sample_syringe_tab: the world tab shows the syringe as its icon and catalyst, no barrier icon
- [CQ-CMP-36](../../test_captures/judgement/r1215_sheets/CQ-CMP-36.png) Right-click on the Item Trash Can opens a 27-slot screen; its contents are deleted on close: can_filled: the cobblestone and the apples are in the can's slots; can_reopened: all 27 slots empty; the stick stack held on the cursor at close is back in the inventory (clear line), nothing on the ground; holding the cobblestone did not place it (first use with the stack opened the screen)
- [CQ-CMP-37](../../test_captures/judgement/r1215_sheets/CQ-CMP-37.png) Sneak right-click opens the filter screen; the other three trash cans unchanged: item_can_sneak: the mod's own filter screen (one item filter slot, whitelist button); ultimate, liquid and energy cans: their usual screens with and without sneak (the screen_info lines in the row log)
- [CQ-CMP-41](../../test_captures/judgement/r1215_sheets/CQ-CMP-41.png) Nether fog: each biome its own color, through a Nether portal too: fog_start and fog_warped: each its own biome's fog color, the warped forest dark purple, no Loading terrain screen; the shell line prints 0; portal_view: the player alive on the platform, the Nether through the portal clear near the portal and fading to full fog within about 32 blocks, in the far biome's color (no hard cut, no deep red)

## r1201d rows MELT

- [CQ-MELT-02](../../test_captures/judgement/r1215_sheets/CQ-MELT-02.png) Saltable tooltip under the Compat lang key: the driver steps passed (text "Saltable" on six saltable items, none on blue ice, permafrost, salt block); each *_tooltip shot shows that item's tooltip: the three saltable ones carry the gray "Saltable" line under the name, blue ice has none

## r1201d rows PS15B

- [CQ-PS15B-04](../../test_captures/judgement/r1215_sheets/CQ-PS15B-04.png) client: an own toml saved by rename while the client runs applies without a command: shot before and restored: book button right of Back to Game; shot off: no book button

## r1205 C1 compat

- [CQ-CIC-01](../../test_captures/judgement/r1215_sheets/CQ-CIC-01.png) Cozy cats: Ancient Cod info page and search, no Gender line, no DI message, Carry Cats: CIC-28: the chest's ancient cod reads as Cod (slot_item expect) and the given stack's slot_item 0 line (cod, or ancient cod until a merge trigger runs: note which); no ancient fish in JEI; CIC-26: no Gender line in the collar and string READ lines (the stats chat needs the string used on a cat, by hand). CIC-19 (info page on Raw Ancient Cod) is moot since the merge (cozy_cats.md 10.6). CIC-10 / -30 (empty-hand click on a tamed cat and a wolf, no DI message) and CIC-12 (Carry Cats) by hand
- [CQ-FX-01](../../test_captures/judgement/r1215_sheets/CQ-FX-01.png) Banner patterns on beds and elytra; armor bar icons and overflow; moss tint: moss_and_terrasteel_bar: moss in hand vanilla green, placed moss tinted, colored terrasteel icons; dragon_armor_overflow: a second armor row above the first; beds, elytra, the moss toggles and FX-45 render checks by hand (banner patterns need a loom)
- [CQ-FX-02](../../test_captures/judgement/r1215_sheets/CQ-FX-02.png) Screens: title plaque overflow, creative E key, JEI `$` search, Breezy wind particles, falling block splash: `edible` READ n is 0 (or only items named edible), `$edible` n above 0; the plaque stretches in the shot and the shell count is at least 1; E opened InventoryScreen (screen_info); the anvil splash by hand if the shot misses the moment (sand from 2 blocks, dry ground); Breezy particles (FX-26) by eye at y 90 in the open
- [CQ-FX-04](../../test_captures/judgement/r1215_sheets/CQ-FX-04.png) Polymorph in the backpack crafting upgrade, IE Engineer's Crafting Table and Pretty Pipes Crafting Terminal: ie_table_polymorph: the Polymorph button right of the result with Spruce Composter and Composter (pick the other by hand: the result changes and shift-click crafts it, FX-39); ie_table_plain_recipe: no Polymorph button for an unambiguous recipe (FX-42). The backpack crafting upgrade (FX-35 to FX-38: needs a backpack with the upgrade installed by hand) and the Pretty Pipes Crafting Terminal on a pipe network (FX-40) by hand
- [CQ-FX-05](../../test_captures/judgement/r1215_sheets/CQ-FX-05.png) Axes, IE recycling, OreExcavation undo, Upgrade Aquatic coral, cosmetic armor: the arc furnace recycling row of the iron rod gives iron (no air / empty output); WTHIT shows an axe as the tool; the undo (FX-30, after a hand excavation) and the coral (FX-48, warm ocean world, server half in its SQ row) by hand
- [CQ-RP-01](../../test_captures/judgement/r1215_sheets/CQ-RP-01.png) Recipe progression: vanadium hidden, dead coiling removal, IE sawmill recycling: no vanadium in JEI and the REMOVED ITEM line; oak_slab_uses: page to the IE sawmill row and note its output (2 sticks + sawdust expected); coiling (RP-04) by hand on the Vintage coiling category

## r1205 C1 crops

- [CQ-BOT-02](../../test_captures/judgement/r1215_sheets/CQ-BOT-02.png) Botany Pots: JEI times, soil modifier, no bone meal, tooltip: the Botany Pots crop page for wheat reads 9600 ticks (8:00), poppy 2400; wild tomatoes 9600 by hand; soil modifiers above 1 on the soil page; the pot tooltip READ against TT-43. BOT-05 bone meal: server-checkable with `cdevtest use held=minecraft:bone_meal` on a planted pot and `cdevtest be` before / after
- [CQ-SRM-03](../../test_captures/judgement/r1215_sheets/CQ-SRM-03.png) Snow! Real Magic: wading speeds, snowy plants, snowed stairs, overlay, WTHIT names, Rubidium: the walk end lines' bpt for 2, 5 and 7 layers against the before-SRM values in snow_real_magic.md (BR walk-through values); WTHIT "5 of 8 layers"; snowy grass / bush / stair walks, the overlay shots and the WTHIT names (SRM-07, -17, -25, -30) by hand or a follow-up: the snowy block ids come from `cdevtest reg block ^snowrealmagic:`; Rubidium is in the pack, so SRM-23 is the client log of this run (`grep -c "snowrealmagic.*(rror|issing)" latest.log`)

## r1205 C1 gear

- [CQ-AR-02](../../test_captures/judgement/r1215_sheets/CQ-AR-02.png) Arrow tooltips and the explosive arrow's shaft tag slot in JEI: split and drill each print one behavior line under the name; the explosive arrow page shows TNT, the shaft slot as a tag (hover names `forge:arrow_shaft/blazing`), fletching, output 4 on both the fletching table and blueprint pages
- [CQ-LB-03](../../test_captures/judgement/r1215_sheets/CQ-LB-03.png) Seagulls never take a lunchbox: LB-12: the bread clear line (no items found = a gull took the hand-held bread) and the DROPPED_BREAD_TAKEN line show the gulls were active; with both, the two lunchboxes still in the inventory and the dropped box kept pass. Neither bread line after 2 minutes: the gulls never tried, a rerun with a longer wait

## r1205 C1 ui

- [CQ-CC-07](../../test_captures/judgement/r1215_sheets/CQ-CC-07.png) Capture driver: crops, tooltip frame, shift lines, JEI gui crop and frames, GUI crop and hover, anvil widgets, no other windows: CC-15 by the READ lines (paper in slot 0, result named "Capture"); glycerol shift READ shows "Tastes sweet!" once; the crop kinds of CC-03, -04, -06, -07 and CC-11 need capture specs (`tools/client_capture/specs`), not qrun shots: run the existing spec set (run_captures.py) and look at the crops
- CQ-CDV-01 (no shots) Creative Devtools commands and scripts: the CMD lines of the four commands return non-zero; `/dumpall` lines say ok for every dump (grep latest.log for the dumpall summary); the shell prints 1 and 0; `/recipescan`, `/dumpworldjei`, `/dumpspawns`, `/flowerworld` exist (tab completion by hand: they write big outputs)
- [CQ-JO-03](../../test_captures/judgement/r1215_sheets/CQ-JO-03.png) JEI ordering: first page, mod order inside a leaf, untagged last, new leaf, reload, effect tags, rods and backpacks: the empty-search READ first= list starts with tools in tier order (wooden, stone, copper, iron ...); fishing rods in the listed order then backpacks; the catalog shell output names no conflict or unknown id; JO-03, -04, -09, -10, -11 by hand (a new leaf tag and a reload need edits)
- [CQ-JW-01](../../test_captures/judgement/r1215_sheets/CQ-JW-01.png) JEI world tabs: weathering, lava, concrete, salt, dyeing, soap, jars, mobs, burning, budding, moobloom, grapes, stripping, text: each shot against its JW test text (first page of each tab; page through by hand for the rows on later pages: concrete, soap, faucet, sample syringe, bottling, transformations, burning, campfire, budding, knife drops, grass drops, text checks); the jei_world rows line gives JW-21's join count (compare with an earlier run); JW-17 (dedicated server join) is a `qrun.py pair` follow-up
- [CQ-SN-01](../../test_captures/judgement/r1215_sheets/CQ-SN-01.png) Placed sticky notes: five spots, chests, model, open and edit, eraser, covered face, break, WTHIT: five notes, none overlapping; the sixth use left the held count at 11 (READ held after the fifth and sixth equal); the chest opened with an empty hand (screen_info ContainerScreen) and the sneak-click used one note; note_screen shows Sticky It's bars, text and placing day. Edit and Done, eraser, crafting table, break speed and middle-click (SN-12 rest, -14, -15, -17) by hand; WTHIT in five_notes
- [CQ-SN-02](../../test_captures/judgement/r1215_sheets/CQ-SN-02.png) Note items: JEI recipes, dye colors and gold, write in hand, tooltips, labels in inventory, off hand, eraser, creative tab, drag, crafting block: note_uses shows the plain note, four specials and the dye examples; after writing "Iron" one written note and 3 plain ones (slot_item reads; the written one may land in the next free slot). Inventory labeling, off hand, eraser, creative tab, drag and the crafting block (SN-24, -30, -32, -34, -35, -54, -55) by hand: their server halves passed 2026-10-21; the 3.9 tooltip lines against the READ lines
- [CQ-SN-03](../../test_captures/judgement/r1215_sheets/CQ-SN-03.png) Label renderers, distances, bowls, resource reload, performance: SN-39: chest, shield and cogwheel pictures in sn39 drawn like their inventory icons, names under them; SN-46: sn46_at8 pictures without names, sn46_at20 paper only; with the toml raised, sn46_at8_text12 shows names and sn46_at20_pic32 pictures; SN-50: sn50_after_reload identical to sn39
- CQ-TL-01 (no shots) Pack tooling: recipe ids, removed items, CEConfig live edit and string field, startup generators: the REMOVED ITEM line; the advanced READ lines list no `#` tag lines; the recipe id hover (TL-03) and the Create config screen edits (TL-05, TL-06) by hand: the config screen's text field is a nested widget (READ widgets once, then a type_into step can follow); TL-13 needs a client restart with the toml edit
- [CQ-TS-01](../../test_captures/judgement/r1215_sheets/CQ-TS-01.png) Trash slot: survival inventory, workstations, chests, off by default, toggle, creative, undo, GUI scale: the trash slot under the bottom-right corner in the inventory, on the furnace, anvil and barrel, none on the shulker box; the other workstations, `T` toggling and relog (TS-05), creative drop / right-click / Delete (TS-08 to -10), undo (TS-11), GUI scale (TS-12), backpack drag (TS-07) and the migration (TS-13) by hand: the trash slot's widget is not a Screen child, so click_widget cannot reach it

## r1205 C1 world

- CQ-EF-02 (no shots) Effect providers: Regeneration bundles and carriers, Slow Falling sources, potion fluids: the three "Potion of ..." searches each list a create:potion stack (first= ids); Regeneration and Slow Falling effect pages opened by hand from the search: bundles drawn full, buckets, IE bullet, PneumaticCraft ammo; Red Wine on Slow Falling, no Cherry Cream Soda
- [CQ-EF-04](../../test_captures/judgement/r1215_sheets/CQ-EF-04.png) Effect icons on the HUD: Intoxication, food effects, no particles; dragon set Fire Resistance hidden: hud_beer has the Intoxication icon top right; hud_food_effects shows Speed, Haste and the tea's icon with no particles around the player (third person by hand); the dragon set and the pipe spill by hand (SQ-EFX-13, -18 checked the server half)
- [CQ-FTH-64](../../test_captures/judgement/r1215_sheets/CQ-FTH-64.png) Flesh That Hates: infection HUD, SCP mobs render, Biomancy boot, blobs and hidden items: FTH-12: an effects READ shows flesh_infection after one of the four eats (70 % each), the stage 1 HUD icon, the stage 4 overlay, no flesh_infection after the milk; FTH-16: the three mobs drawn and in different poses between the two shots, the entities line lists all three; FTH-26: five blobs with their tumors and sizes, the cradle, four bloom stages; jei_search READ lines n 0 for the egg and tag searches; FTH-17: the mixin grep count 0 and primalEnergySupplyOfCradle = "NONE". Upper-body hits, sounds and membrane tints by hand
- [CQ-TI-01](../../test_captures/judgement/r1215_sheets/CQ-TI-01.png) Calendar and wine clock: tooltips, month = sub-season, level every 3 months, cellar x2.0, presets, date reset: the calendar tooltip READ against the first `/ccaltime` reply; the wine tooltip age after +8 days one month more, after +24 days level 1 (READ lines); `next day` moves the date by one day (SeasonHUD in the shot reads day 2); the cellar x2.0 (TI-12, TI-20) needs a dark rack: by hand or a follow-up row with racks under stone
- [CQ-TI-02](../../test_captures/judgement/r1215_sheets/CQ-TI-02.png) Day speed, HUD totals, presets and server sync: TI-28: the first shell line shows preset SINGLEPLAYER and monthsPerLevel 1, the /wine time reply says 3 months per level; TI-03: the second /ccaltime has daySpeed 0.544, the sun moved about twice as far between the two sky shots as at 45 minutes; TI-08: "Day x/24" in the HUD shot (temperate; arid and frozen by hand)
- [CQ-WE-02](../../test_captures/judgement/r1215_sheets/CQ-WE-02.png) Plains rain: height and snow band, Cool Rain sounds, DH clouds, season switch off: rain at the ground and y 300, snow at y 340, DH cloud layer near y 350, no precipitation at y 380; F3 `P:` count, Cool Rain sounds, vanilla clouds and the seasons-off desert (WE-17, -25) by hand

## r1205 C2 babymobs client

- [CQ-BM-09](../../test_captures/judgement/r1215_sheets/CQ-BM-09.png) baby squid, glow squid, dolphin: 26.1 shape, height, glow: BM-03: babies (first three) small with the 26.1 shapes beside the adults; glow squid bright then dimmed in glow_squid_hit
- [CQ-BM-10](../../test_captures/judgement/r1215_sheets/CQ-BM-10.png) farm babies: mooshrooms remodelled; cow, pig, chicken, sheep, wolf, zombie keep the 1.19.2 baby (keepVanillaBabies): BM-10: mooshroom babies remodelled; the other six and the four variant babies the old half-size babies with their coats; legs walk is a hand check (NoAI)
- [CQ-BM-11](../../test_captures/judgement/r1215_sheets/CQ-BM-11.png) pet babies: cats (coats, collar, sitting, More Mob Variants coat), ocelot, foxes, rabbits: BM-11: coats, collar, sitting pose, fox variants and mouth item, rabbit types as the pass text says
- [CQ-BM-12](../../test_captures/judgement/r1215_sheets/CQ-BM-12.png) horse babies: 7 coats with markings, skeleton / zombie horse, donkey, mule, llamas, trader llama, armor not drawn: BM-12: size, legs, coats and markings; no armor on the last horse; trader llama decor fits
- [CQ-BM-13](../../test_captures/judgement/r1215_sheets/CQ-BM-13.png) other babies: bee, axolotl colors, goat, pandas, polar bear, turtle, strider, hoglin, zoglin: BM-13: shapes and textures as the pass text says
- [CQ-BM-14](../../test_captures/judgement/r1215_sheets/CQ-BM-14.png) humanoid babies: husk, drowned, zombie villager, villagers, piglins, armor, held items, chicken jockey: BM-14: as the pass text says; the modded chestplate drawn half-size

## r1205 C2 blockrunner

- [CQ-BR-02](../../test_captures/judgement/r1215_sheets/CQ-BR-02.png) Camo speed: concrete frame, copyCamo off, stone frame, Copycats+ planks, empty frame: wthit_stone_frame: WTHIT Run Speed line "1.05× (Natural Smooth, from camo)" (or the stone tier name with "from camo")
- [CQ-BR-03](../../test_captures/judgement/r1215_sheets/CQ-BR-03.png) Sinking: frames sink like their camo; no extra sink on carpet over wool, thatch slab or mid-jump: pigs_frames_wool_carpet_thatch, left to right on screen (+x is screen left at yaw 0): thatch slab and carpet pigs on top, plain wool pig sunk, empty frame and stone frame pigs on top, wool frame pig sunk as deep as the plain wool one first_person_on_wool_frame sits half a block lower than first_person_on_stone_frame (depthPixels 8)
- [CQ-BR-04](../../test_captures/judgement/r1215_sheets/CQ-BR-04.png) No camera bump at sunken seams; edge stays sunk until the fall: horizon height equal in slime_center, slime_honey_seam, honey_center; equal in wool_center, wool_mud_seam, mud_center; wool_path_seam equals wool_center and path_center is 1 px lower; wool_edge equals wool_center (the player_pos line shows ground true before any fall)
- [CQ-BR-06](../../test_captures/judgement/r1215_sheets/CQ-BR-06.png) WTHIT Run Speed lines, live asphalt edit, hide switches, plugin loaded: BR-44: wthit_asphalt "Run Speed: 1.50× (Asphalt)" green, wthit_sand "0.85× (Dust)" red, wthit_stone "1.05× (Natural Smooth)", wthit_glass and wthit_grass no Run Speed line; BR-41: wthit_asphalt_2x reads 2.00×; BR-51: wthit_glass_hidenormal_off "1.00× (Glass)", wthit_table_hidenormal_off no line, wthit_table_hideuntyped_off "1.00×"; BR-47: the shell shows a run_speed plugin line (or none: open WTHIT's config screen, Plugins, by hand) and 0 plugin errors
- CQ-BR-07 (no shots) Wall slide on porous flesh like honey, none on plain flesh, no fall damage: the four READ walk end lines (porous flesh, honey, plain flesh, banana slug, in that order): flesh, honey and slug fall slowly at the same rate with Health 20.0f after; plain flesh falls freely and its Health is below 20; the last walk (on top of the porous pillar, no keys) shows ground true and no descent. Particles and the slide sound are judged by hand
- [CQ-BR-08](../../test_captures/judgement/r1215_sheets/CQ-BR-08.png) Pass-through crops: wheat field density, corn growth, creative walk and flight, rice paddy wading: READ walk end lines in order: field walk bpt lower than the open-farmland walk (about 0.5x after the edge), the flight through the field not slowed; corn: no modifier at lower age 3, a P reading at age 4 and wthit_corn_top names the farmland; rice wade bpt lower than the plain-water wade. WTHIT: wthit_wheat_edge and wthit_wheat_inside show the Walk Through line and Neighbors count (writeup says Neighbors 5 / 8; the config counts SIDES, so 3 / 4)
- CQ-BR-09 (no shots) Vines slow only while moving; ropes slow on the ground, not while climbing; no fall damage on a rope: READ walk end lines: twisting vines, cave vines and the open-ground control (third) -> vines bpt about 0.75x of open ground; the rope bottom walk (fourth) about 0.75x; the Quark rope climb gains height at vanilla ladder speed; the P reading on the rope while climbing is absent; Health 20.0f after the drop beside the rope (BR-72 no fall damage)
- [CQ-BR-10](../../test_captures/judgement/r1215_sheets/CQ-BR-10.png) WTHIT pass-through lines: ripe wheat, young wheat, lone web, web cube center, vine, leaf piles, powder snow: BR-87 as the pass text; the web cube center shot looks through a gap cut in the cube's front-top web (refilled after), so the target is the center web: check the WTHIT header names the cobweb at 22268 102 22004
- [CQ-BR-11](../../test_captures/judgement/r1215_sheets/CQ-BR-11.png) Surface layers: same sink at every count, items on top, 1 layer walks like its full block: BR-90: horizon offset equal in sand_1_layer to sand_7_layers and sand_block; items_on_layers shows the apples on top of each layer; BR-91: WTHIT shots as the pass text; READ walk end lines: 1-layer sand bpt equals the sand-block bpt and is below the stone bpt

## r1205 C2 changelog

- [CQ-CL-14](../../test_captures/judgement/r1215_sheets/CQ-CL-14.png) Pause menu book button opens What's New: list newest first, wrapped text, scroll, formatting, Done back: pause_book_hover: the book button right of Back to Game with the "What's New" tooltip (hover offset is a guess from the button spot; if the tooltip is missing, read the BookButton x y in the widgets READ line); changelog_top: version list newest first with the newest selected, wrapped text inside the panel, family headings with icons, colored New / Changed / Fixed / Removed labels, styled bold / italic / code, indented sub-bullets, no raw Markdown; changelog_scrolled and changelog_bottom: the text moved and nothing is cut at the panel edge

## r1205 C2 engineering

- [CQ-EN-27](../../test_captures/judgement/r1215_sheets/CQ-EN-27.png) Stairs precision sawblade: blueprint recipe, profile tooltip, planks -> stairs; JEI oak planks, Dragon Breathing, flesh pools: the makes lines include an immersiveengineering:blueprint recipe with a wooden-stairs ingredient (precision_sawblade_stairs); the recipes lines list a creativeengineering:sawmill/ recipe from oak planks to oak stairs EN-04: jei_oak_planks_uses sawmill pages (note whether the blade is named on each); EN-12: jei_shulker_shell has the Dragon Breathing page (fan and dragon head catalysts, bucket -> shell 25%); EN-23: jei_flesh_uses / jei_flesh_recipes show the 4-slot crushing page and the 2x2 millstone page, the slot items differ between jei_flesh_uses and jei_flesh_uses_later (cycling), jei_hoglin_ear finds both; jei_iron_ore_uses crushing and milling pages look as before. The per-slot chance and pool tooltip lines need a hover by hand

## r1205 C2 exposure

- [CQ-EX-01](../../test_captures/judgement/r1215_sheets/CQ-EX-01.png) Aged photographs from chest loot show their images in hand and in the tooltip: inventory_after_loot holds at least one aged photograph; the slot_item READ lines name its hotbar slot (select that slot by hand if it is not slot 0) held_photograph shows an image in the first-person hand view (the held READ line names the item in hand)
- [CQ-EX-03](../../test_captures/judgement/r1215_sheets/CQ-EX-03.png) Hicap film counts 32 frames; Expanded filters show tooltips and fit the filter slot: the film and the filter go into the camera through its attachments screen (sneak + use opens it in Exposure 1.19; drag hotbar 1 to the film slot and hotbar 2 to the filter slot by hand if the driver cannot): then raise the viewfinder (use) and take the next shot EX-43: the hicap tooltip_text READ lines or the viewfinder counter read 32 frames; EX-41: every filter's shift tooltip has a line 1; viewfinder_hicap_sobel shows the Sobel edge look and the 0/32 counter (only when the attachments were loaded)
- [CQ-EX-04](../../test_captures/judgement/r1215_sheets/CQ-EX-04.png) Glass Photograph Frame shows a photo; sizes and Glow Ink Sac as the plain frame: EX-15: glass_frame_3x3_photo shows the ship dock image over 3x3 blocks with the wall visible around it (glass, no wood border); glass_frame_glow_night shows the photo bright at midnight; glass_frame_1x1_photo shows the second image in the 1x1 niche
- [CQ-EX-05](../../test_captures/judgement/r1215_sheets/CQ-EX-05.png) Camera on a stand: Use looks through it; control ends out of reach, shots work to 100 blocks: EX-18: stand_control is the view through the stand's camera (viewfinder from the stand's position); after_leaving is the player's own view again; the redstone shot within 100 blocks did not malfunction, past 100 it did
- CQ-EX-07 (no shots) Viewfinder never eats inventory clicks after death, dimension change, relog, or with E: EX-25: every click moved its items (the slot_item expects held); the four camera tooltip_text READ blocks are the same (no frame exposed, no shot taken); relog is a hand check
- [CQ-EX-08](../../test_captures/judgement/r1215_sheets/CQ-EX-08.png) Instant camera: 12 slides, a shot gives a print and 11 left; print stacking and a full inventory: EX-30 / EX-31: first_print shows the print in the hotbar; the stacked_photographs tooltip READ lines (slot 1) count 3 photographs; full_inventory_drop shows the print on the ground

## r1205 C2 gear

- [CQ-GR-47](../../test_captures/judgement/r1215_sheets/CQ-GR-47.png) felsic set 24 armor with +4 toughness per piece, dragon set 36 armor and 18 toughness, bar past 20; felsic, air brake and anvil tooltips; echo tools in JEI (GR-02, GR-30, GR-04 JEI half): hud_felsic / hud_dragon: armor icons, the dragon bar drawing past 20 (extra row); the dragon scale tooltip READ lines have its own line; jei_echo: Echo Pickaxe, Axe, Shovel, Hoe listed (animated in game)
- CQ-GR-48 (no shots) rocket takeoff in the winged dragon chestplate from one glass block; the air brake slows a fast glide (GR-23, GR-24): compare the READ move lines: the 40 braked ticks lose hspeed steadily and do not climb; the plain 40-tick glide after the same two rockets keeps a higher bps at its end

## r1205 C2 jei

- [CQ-JC-05](../../test_captures/judgement/r1215_sheets/CQ-JC-05.png) cycling crafting pages: composite lens, flag from banner, film developing, elytra duplication, repairs, dyeing, bedspreads, CC, Quark chest, drawers, AE2 facades (JC-03, JC-04, JC-05, JC-07, JC-08, JC-09, JC-10, JC-13, JC-17, JC-19): each shot as the row's pass text says (one page per special recipe, slots cycling where the test says so)
- [CQ-JC-07](../../test_captures/judgement/r1215_sheets/CQ-JC-07.png) page switches and fluid scale: `pagesOff` drops the four tabs, recipes back on their mod pages; SQRT and LINEAR tank curves (JC-26, JC-31): jc31: SQRT fill milder than the LOG shot of CQ-JC-06, LINEAR a thin sliver; jc26: the tipped arrow on the Crafting tab (no Tipped Arrows tab), Canned Beef's craft on the Crafting tab (no Canning tab)

## r1205 C2 misc client

- [CQ-AV-07](../../test_captures/judgement/r1215_sheets/CQ-AV-07.png) advancement screen empty; crafting-table, log and Nether advancements give no toast or chat line: AV-01: the screen shows no tabs and no advancements; AV-02: no toast at the top right in after_crafting_table, after_log, after_nether
- [CQ-AV-08](../../test_captures/judgement/r1215_sheets/CQ-AV-08.png) [advancements] enabled = true, /reload fills the screen; false again empties it: AV-04: advancements_on shows tabs and advancements, advancements_off none
- [CQ-CAL-12](../../test_captures/judgement/r1215_sheets/CQ-CAL-12.png) Creative Calendar in the mod list; Delight and Brewing name it as a dependency: CAL-01: the mod list shows "Creative Calendar"

## r1205 C2 mooblooms

- [CQ-MB-09](../../test_captures/judgement/r1215_sheets/CQ-MB-09.png) the 11 variants render with their flowers, sunbloom faces forward, WTHIT and the death message show the variant name (MB-74, MB-25, MB-105 world half): MB-74: each coat and three pool flowers, double plants with tops, azaleabloom bushes half size; MB-105: sunflower faces; MB-25: WTHIT "Rosebloom" and the chat line "Rosebloom was killed"
- [CQ-MB-11](../../test_captures/judgement/r1215_sheets/CQ-MB-11.png) JEI Moobloom Breeding, Shearing and Conversion pages (MB-81, MB-101, MB-100, MB-104, MB-105 JEI half): MB-81, MB-101, MB-100, MB-104, MB-105 as in the pass; pages after the first of each category by hand if the shot shows another variant

## r1205 C2 names

- [CQ-NM-02](../../test_captures/judgement/r1215_sheets/CQ-NM-02.png) Display Delight names: JEI list, placed bowl food, plated and small plated food; plate drops (NM-01, NM-02, NM-03, NM-04): NM-02 to NM-04: WTHIT names as in the pass; NM-01: the JEI page shows names only, no `block.displaydelight.` keys
- [CQ-NM-03](../../test_captures/judgement/r1215_sheets/CQ-NM-03.png) Rustic Delight crops and potted wild plants in WTHIT (NM-05, NM-06): NM-05: "Bell Peppers", "Cotton", "Coffee Plant" in all nine crop shots (the state lines give the ages reached); NM-06: the three potted names
- [CQ-NM-04](../../test_captures/judgement/r1215_sheets/CQ-NM-04.png) lang fixes and mod names: broom, Lily of the Valley Bush, Acan Coral Fan, Ender Sconce; mod lines and the Mods screen (NM-12, NM-13): NM-12: WTHIT "Acan Coral Fan" and "Ender Sconce"; NM-13: stove WTHIT mod line "Farmer's Delight"; the Mods list (scroll by hand if needed) has "Death Knell", "Target Dummy", "Creative Engineering" without "(Alfonzo)"

## r1205 C2 physics

- [CQ-IP-22](../../test_captures/judgement/r1215_sheets/CQ-IP-22.png) seeds ride a river current on the surface, planks bob once and drift; a crimson sign floats on lava (IP-27): the second entities listing: seeds and planks further down the channel (larger x) than the first, the seeds at the water surface; the crimson sign still on the lava; shots: seeds riding the surface, planks bobbed and drifting, sign on the lava

## r1205 C2 power grid

- [CQ-PWG-68](../../test_captures/judgement/r1215_sheets/CQ-PWG-68.png) JEI shows magnetization (andesite alloy) and the circuit pages; the item list has only ported items (PWG-30): PWG-30 as in the pass

## r1205 C2 shields

- [CQ-SH-01](../../test_captures/judgement/r1215_sheets/CQ-SH-01.png) Eight shields: names, textures, compact and Shift tooltips (SH-01, SH-03, SH-04): eight shots: each shield its own texture (iron the vanilla shield), name colors by rarity, no checker texture
- [CQ-SH-02](../../test_captures/judgement/r1215_sheets/CQ-SH-02.png) Smithing a bannered, enchanted, named iron shield to diamond keeps name, enchantments and banner; the banner shows on the diamond texture (SH-26, SH-01 banner part): smithing: the result slot shows a diamond shield; offhand_banner: the banner (light blue base, white cross) drawn on the diamond shield texture

## r1205 C2 stepstool

- [CQ-STL-01](../../test_captures/judgement/r1215_sheets/CQ-STL-01.png) 16 stepstools in JEI with the color stool look, name, Curios slot line and two use lines; the Curios screen's Feet slot (STL-02, STL-04): jei_stepstools: 16 stools in 16 colors; red_stepstool: the red tall stool model; curios_screen: a Feet slot with the boots icon
- [CQ-STL-02](../../test_captures/judgement/r1215_sheets/CQ-STL-02.png) Step up with Sprint + Jump; stool drawn under the player; a dimension change lands on the ground (STL-05, STL-15 dimension half): first_person and third_person: the red stool drawn under the feet; after_dimension: standing on the floor, no stool drawn

## r1205 C2 structures

- [CQ-ST-02](../../test_captures/judgement/r1215_sheets/CQ-ST-02.png) A village with towers: the towers trimmed like lone towers, villagers inside; a ruin cluster's small ruins on the ground, apart, in their biomes (ST-71, ST-88): village_towers_*: 1 to 3 towers outside the village, no pad or notch under them, villagers inside, houses with the usual beard; ruin_cluster_*: small ruins around the large one, none overlapping, each on the ground; the `under` lines' biomes fit each ruin (desert ruins in desert)
- [CQ-ST-04](../../test_captures/judgement/r1215_sheets/CQ-ST-04.png) Vanilla swamp hut on stilts with a witch and a cat, YUNG's huts unchanged; Terralith's spire in an ice marsh (ST-110, ST-111): swamp_hut: stilts over swamp water, a witch and a black cat (entities line: minecraft:witch, minecraft:cat); yung_hut: YUNG's hut as usual; spire: Terralith's spire, biome= in the state line
- [CQ-ST-05](../../test_captures/judgement/r1215_sheets/CQ-ST-05.png) Crypt staircases and spider cave mouths on dry land; vanilla desert pyramid and jungle temple whole (ST-116, ST-126): crypt_1, crypt_2, spider_cave: the staircase / cave mouth comes out on dry land; desert_pyramid: TNT n 9 or more and chests n 4; jungle_temple: chests 2, tripwire and dispensers present; both whole
- [CQ-ST-06](../../test_captures/judgement/r1215_sheets/CQ-ST-06.png) Driftwood flotilla tight, raft convoy of 4 or 5, shipwreck debris with up to 3 pieces (ST-138): the [meta-structures] lines for the three metas (part counts and positions) and the shots: flotilla logs within about 26 blocks; convoy 4 or 5 rafts possible; debris up to 3 wreckage pieces and driftwood logs
- CQ-ST-09 (no shots) Camps and villages keep hostile structures out of their clear zone (ST-155, ST-156): each under block: the starts listed with their chunk; no pillager outpost / dungeon entrance / temple / witch hut within 3 chunks of the camps, 5 of the village's outer houses, 8 of the fortified village
- CQ-ST-10 (no shots) Banks uncommon: about 1 plains village in 4 or 5 has a vault (ST-49 village walk): six monobank counts: about 1 in 4 or 5 villages above 0 (1 or 2 of 6), not most of them
- [CQ-ST-11](../../test_captures/judgement/r1215_sheets/CQ-ST-11.png) Untagged structures look as before: vanilla village, a YUNG's structure, an untagged modded house (ST-68): village and yung_desert_temple: the usual beard and pads; the untagged modded house is a hand pick from structure_tag_report.md (visit it the same way)
- [CQ-ST-13](../../test_captures/judgement/r1215_sheets/CQ-ST-13.png) The AE2 meteorite compass points at a meta's meteorite (ST-315): compass: the meteorite compass needle points straight ahead (north, toward the meteorite at {ME1} {ME3})

## r1205 C2 structures place

- [CQ-ST-15](../../test_captures/judgement/r1215_sheets/CQ-ST-15.png) Converted structure mods: the client starts with no NoSuchMethodException; Mysticrift towers, Sky Villages, Saloon, Villager Forge and Illager Warship all place (ST-43): overview shots: every structure placed and whole; urns (Supplementaries) where decorated pots were, Vinery cherry wood on the cherry tower, sky villages without empty gaps; close-ups by hand if the overview is too far

## r1205 C2 toasts

- [CQ-TO-01](../../test_captures/judgement/r1215_sheets/CQ-TO-01.png) `[toasts]` section with both switches off, no ToastFilterMixin error; a recipe toast still shows (TO-01, TO-06 recipe stand-in): recipe_toast: the "New Recipes Unlocked!" toast in the top right corner
- [CQ-TO-02](../../test_captures/judgement/r1215_sheets/CQ-TO-02.png) Exposure's camera attachment hints stay hidden even with `attachments_show_info_toast = true` (TO-03 camera half): attachments_screen and attachments_later: the camera attachments screen, no hint toast in the top right

## r1205 C2 toasts on

- [CQ-TO-04](../../test_captures/judgement/r1215_sheets/CQ-TO-04.png) With `tutorial = true` the movement toast shows at join (TO-05): at_join: the vanilla movement tutorial toast in the top right

## r1205 C2 toasts tutorial

- [CQ-TO-03](../../test_captures/judgement/r1215_sheets/CQ-TO-03.png) Tutorial step "movement" at join: no Move / Look around toast; walking, looking and punching a log show none either (TO-02): at_join, after_move, after_punch: no tutorial toast ("Move", "Look around", "Find a tree", "Punch the tree") in the top right

## r1205 C2 tooltips

- [CQ-TT-08](../../test_captures/judgement/r1215_sheets/CQ-TT-08.png) No walking speed or Speed Multiplier line; crushed piles show the name only (TT-01, TT-02, TT-42): WTHIT shows the walk speed line under asphalt (faster) and stone; no Speed Multiplier line in any tooltip read
- [CQ-TT-10](../../test_captures/judgement/r1215_sheets/CQ-TT-10.png) Legendary Tooltips underline sits below the spinning model (TT-16): the underline sits below the model in both shots
- [CQ-TT-11](../../test_captures/judgement/r1215_sheets/CQ-TT-11.png) Cooking pot finished-meal slot: Served on line and AppleSkin food bar (TT-19): the meal slot tooltip has "Served on: Bowl" and the AppleSkin bar

## r1205 C2 tradesync sp

- [CQ-TSY-02](../../test_captures/judgement/r1215_sheets/CQ-TSY-02.png) Singleplayer world: same JER villager pages, no duplicate listings, no sync packet (TSY-03): the Butcher page: each Barbeque's Delight seasoning and the 64 salt listed once; Wandering Trader page: no listing twice

## r1205 C2 wthit

- [CQ-WL-05](../../test_captures/judgement/r1215_sheets/CQ-WL-05.png) Jar potion effects line follows holderPotionEffects (WL-14): effects_on: Contents plus a blue Instant Health II line; effects_off: Contents only
- [CQ-WL-06](../../test_captures/judgement/r1215_sheets/CQ-WL-06.png) Hive lines with hiveBees off (WL-18): hive_on: Bees 2 / 3 then Honey Level 3 / 5; hive_bees_off: WTHIT's own bee lines back

## r1205 C3 jei

- [CQ-JC-09](../../test_captures/judgement/r1215_sheets/CQ-JC-09.png) Coverage pages: IE gear refills and vanilla copies and fireworks (JC-16, JC-18): each shot shows the page the pass names; a plain white banner has no copy page, so the banner copy may need a patterned banner from the JEI list (page through `jei_uses:minecraft:white_banner`)

## r1205 C3 wthit

- [CQ-WL-13](../../test_captures/judgement/r1215_sheets/CQ-WL-13.png) Hive with 2 bees and an empty bee nest: Bees line first, Honey Level under it (WL-16, WL-17): hive: Bees 2 / 3 then Honey Level 3 / 5, no "2 Bee"; nest: Bees 0 / 3 then Honey Level 2 / 5
- [CQ-WL-17](../../test_captures/judgement/r1215_sheets/CQ-WL-17.png) Keg fermenting line and the wrong-temperature requirement line (WL-29, fermenting half): WL-29: fermenting_1 and fermenting_2 read "Fermenting: Beer n%" with n higher in the second; too_hot has a red "Beer: Must Be ..." line naming the temperature the recipe book shows (the rdetail line above has the recipe)
- [CQ-WL-18](../../test_captures/judgement/r1215_sheets/CQ-WL-18.png) Sheetmetal tank: one fluid bar on every part, ports once each (WL-27): WL-27: wall, top_port, top_corner and bottom_port show the same water bar (same amount); each port shows it once, no second bar

## r1205 S3 a client

- [CQ-CB-01](../../test_captures/judgement/r1215_sheets/CQ-CB-01.png) Camera bag filter: a camera, a film roll and a lens go in; a photograph, a stick and another bag stay out

## r1205 S3 b client

- [CQ-EN-28](../../test_captures/judgement/r1215_sheets/CQ-EN-28.png) Sawmill with a door-profile blade: the item drawn on the saw is the door path's: EN-05: en28_saw_1 to _3 show the door path's item on the saw (not plain planks or a slab or stairs); the items line above has the oak door output
- [CQ-MB-13](../../test_captures/judgement/r1215_sheets/CQ-MB-13.png) Moobloom flowers sit on the back and head and follow the head; a moobloom grazes like a sheep: MB-20: three flowers on the back (front, rear) and head in `mb13_side` and `mb13_front`; the head flower moved with the head in `mb13_head_turned`; MB-69: a `mb13_graze` shot with the head lowered to the grass
- [CQ-TT-16](../../test_captures/judgement/r1215_sheets/CQ-TT-16.png) Tooltip lines: hollow log, ladders, Bottled Cloud, Unprogrammed sawblade, schematic and hybrid lines: `tt_bottled_cloud_color`: the "Place a temporary block midair!" line is dark blue; `tt_copper_wire_color`: the solder line is gold

## r1206 client

- [CQ-ELB-01](../../test_captures/judgement/r1215_sheets/CQ-ELB-01.png) Shocked I locks walking for a real client; walking works again after the effect is cleared: ELB-01 owner: the zoom grows from I (shocked_one) to III (shocked_three); II also locks looking and the hotbar, III item use (by hand)
- [CQ-ELB-16](../../test_captures/judgement/r1215_sheets/CQ-ELB-16.png) Faraday Gloves worn in the Curios hands slot show on the arms; the Faraday chestplate draws gloves too: ELB-16 owner: gloves on the arm in first person (glove_first_person, chestplate_first_person); the inventory doll shows them in third person (chestplate_inventory)
- [CQ-IP-46](../../test_captures/judgement/r1215_sheets/CQ-IP-46.png) D&D gilded rose tools and excavation drill are not in JEI; Lava Swimmer named in JEI: IP-47 owner: jei_lava_swimmer shows the potion forms named Lava Swimmer; the effect description names fire and lava immunity (open by hand)

## r1206cs csw client

- [CSW-30](../../test_captures/judgement/r1215_sheets/CSW-30.png) Cold Sweat visuals: hot -> view sway; cold -> shivering; comfortable none; Cold Sweat's own gauges never show; vanilla hotbar: : hot_nether sway, cold_end shivering, comfortable none; no Cold Sweat gauges in any shot (owner)
- [CSW-31](../../test_captures/judgement/r1215_sheets/CSW-31.png) HUD icon: none when comfortable; one cold icon in the cold; two icons (face and globe) when body and surroundings differ: : hud_comfortable none, hud_cold one icon, hud_two_icons face plus globe (owner)
- [CSW-32](../../test_captures/judgement/r1215_sheets/CSW-32.png) Inventory hover: the icon's tooltip lists body and surroundings levels and the Thermometer hint: : hover the temperature icon (left of the offhand slot) in hover_inventory_open: no hover coordinates are known for the icon yet, so the owner hovers it by hand; the row records the screen
- [CSW-32b](../../test_captures/judgement/r1215_sheets/CSW-32b.png) Thermometer hover: clothing and heat sources line, acclimation line, drift speed line in the client unit: : owner hovers the icon with the Thermometer carried and reads the three lines
- [CSW-33](../../test_captures/judgement/r1215_sheets/CSW-33.png) Breath and sweat: chilly a puff every 2 s, warm a drip every 2 s, hot every half second (third person): : breath puffs (End) and sweat drips (Nether) visible in third person (owner)
- [CSW-44](../../test_captures/judgement/r1215_sheets/CSW-44.png) Warm and Cool clothing tooltips; the cosmetic slot line; diamond and sun hats cool: : jei_iron_boots shows the Cool clothing information page

## r1206cs fbb client

- [FBB-03b](../../test_captures/judgement/r1215_sheets/FBB-03b.png) Freezing in the UI: icon, overlay, JEED text, JEI potions and arrows: freezing_overlay shows the full frost overlay; freezing_inventory the 26.4 snowflake icon; jei_freezing the Potion of Frost forms (45 s and 1:30); the JEED text by hand

## r1206cs snow client

- [SRM-25](../../test_captures/judgement/r1215_sheets/SRM-25.png) Drip sides: the block under a snow layer shows Snow! Real Magic's drip on its open sides: : drip on stone (left), dirt (middle) and grass with the snowy poppy (right) in both shots
- [SRM-34](../../test_captures/judgement/r1215_sheets/SRM-34.png) No drip sides on a snow block or powder snow under a layer; stone still has them: : snow block (left) and powder snow (middle) plain, no drip; stone (right) with drip

## r1211 blockcut client

- [PF-45](../../test_captures/judgement/r1215_sheets/PF-45.png) swapped containers and ladders render, chests open, JEI lists no cut Every Compat item: the shots: containers and ladders textured, the chest screen open; the JEI READ lines and shots list no cut wood item but Handcrafted boards; `rose` shows no rose wood, track, sign, shelf or bark (PF-122)

## r1211 csw client

- [CQ-FBB-15](../../test_captures/judgement/r1215_sheets/CQ-FBB-15.png) Parched: the 26.4 look (wrapped limbs and head), WTHIT name and 16 health; spawn egg in JEI (client half of FBB-15): : parched_and_skeleton shows the wrapped 26.4 Parched; wthit_parched reads Parched with 8 hearts (owner)

## r1211 w2b rows

- [CQ-ELB-45](../../test_captures/judgement/r1215_sheets/CQ-ELB-45.png) HV pylon tooltip "Cannot be insulated with rubber" (LV and MV none); the pylons' JEI information page says HV cannot be insulated: : tooltip_hv shows the line in gray; jei_info_hv is the pylons' information page with the HV sentence (owner)

## r1212L IP

- [IP-57](../../test_captures/judgement/r1215_sheets/IP-57.png) JEI Burning rows for a water bottle, glass, a glass pane, stew, a tube coral block, iron and diamond pickaxes; a mini fizz in fire pops after about 3 s: : the seven uses shots each show a Burning row as in @pass (tab strip shows Burning if another tab is first); fizz_in_fire_1s has the can in the fire, fizz_in_fire_4s has none

## r1212L names

- [NM-12](../../test_captures/judgement/r1215_sheets/NM-12.png) Names in game: JEI `@floralench lily` finds Lily of the Valley Bush; WTHIT on a wall Acan coral fan and a wall Ender sconce: : WTHIT "Acan Coral Fan" on the first shot and "Ender Sconce" on the second, no `block.` key

## r1212L seasonings

- [FO-55](../../test_captures/judgement/r1215_sheets/FO-55.png) Seasoned icons: cheese, onion, garlic popcorn each their own sparkle; salted popcorn and salted beef Salt's white one; six art-less flavors Salt's white one; plain none; hotbar, hand, ground, JEI, after F3+T: : hotbar slots 1 to 6 (plain, cheese, onion, garlic, salted popcorn, salted beef): none, yellow, tan, pale pink, white, white sparkle in the top-right corner; the ground shot left to right the same; the six art-less flavors each Salt's white sparkle; the JEI Flavor page popcorn shows the garlic sparkle; after F3+T the same, no purple-black squares

## r1212fbb client own

- [FBB-33](../../test_captures/judgement/r1215_sheets/FBB-33.png) First launch, empty cache: assets fetched (installed 26.4 jar or Mojang download), cache folder made, textures and sounds load: assets_first_launch shows the 26.4 Frostbitten and Parched textures and the four blocks textured; the FrostbittenAssets line's counts look whole (textures, models and sounds all non-zero); the playsound line found its sound (no "Missing sound" line; the event id is assumed from 26.4's naming)
- [FBB-34](../../test_captures/judgement/r1215_sheets/FBB-34.png) Second launch: the cache is reused, nothing downloaded: assets_cache_reuse shows the textured Frostbitten; the launch took no longer than a plain launch (no fetch)
- [FBB-38](../../test_captures/judgement/r1215_sheets/FBB-38.png) Standalone block and effect looks: the nine blocks, ice crystal, icicles, brittle ice stages, Freezing overlay and icon; names: blocks_row and ice_row show the 26.4 textures, the icicle column with its collar, the four crack stages; freezing_overlay the full frost overlay; freezing_inventory the snowflake icon and the name "Freezing"; the ice crystal chime on packed ice and the 26.4 packed ice sounds by hand

## r1215 curios

- [CQ-CMP-57](../../test_captures/judgement/r1215_sheets/CQ-CMP-57.png) Elytra in the back slot, the eye button hides the wings
- [CQ-CS-03](../../test_captures/judgement/r1215_sheets/CQ-CS-03.png) Shift-click order: eyes, mouth, hands, belt, spyglass, compass; a second mask goes to head

## r1215 rejoin

- [CQ-CMP-56b](../../test_captures/judgement/r1215_sheets/CQ-CMP-56b.png) Elytra, sash, quiver, spyglass and extra charms are still worn after the reload
- [CQ-CS-19](../../test_captures/judgement/r1215_sheets/CQ-CS-19.png) compass = false: no Compass slot, no HUD, the compass is back in the inventory

## rows CEQ

- [CQ-CEQ-02](../../test_captures/judgement/r1215_sheets/CQ-CEQ-02.png) backpack skins render in hand, worn and placed after their mixins moved to the client list: skin in hand and hotbar; then wear and place it by hand and look (third person, placed block)

## rows CMP

- [CQ-CMP-14](../../test_captures/judgement/r1215_sheets/CQ-CMP-14.png) Corpse look: armor follows contents, wither skeleton in the Nether: armor_before: the corpse wears the iron armor and holds the sword; armor_after: no helmet, no sword, chestplate, leggings and boots still on; wither_corpse: a normal-size skeleton with the dark wither skeleton texture wearing the gold helmet

## rows RE

- [CQ-RE-01](../../test_captures/judgement/r1215_sheets/CQ-RE-01.png) look: wooden cauldron in world with each fluid, the filled wooden buckets in hand and inventory: shots: spruce cauldron body, five fluid colors at full height, the empty one shows its inner floor; hotbar: seven distinct bucket sprites and the cauldron item

## rows RFX

- [CQ-RFX-02](../../test_captures/judgement/r1215_sheets/CQ-RFX-02.png) tooltip colors by role: six tooltips look as before: each shot matches the before shot line by line in color and weight
