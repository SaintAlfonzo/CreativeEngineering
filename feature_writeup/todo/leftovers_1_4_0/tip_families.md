<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Book of Tips: proposed families (2026-12-29)

**Type:** investigation for `tooltips #29` (rulings L8 and L12 in
[plan_1.4.0_leftovers.md](../../plan_1.4.0_leftovers.md)). Nothing in the pack was changed. Every tip with its source
and family: [tip_families.csv](tip_families.csv) (450 tips, 0 unassigned), the generator's input; the switches are read from the tips
files. Built since: [step6b_results.md](step6b_results.md), which names where the build differs from this page.

## 1. Families

| # | Family | Tips | From (tips per mod) | Examples |
|---|---|---|---|---|
| 1 | Basics and Interface | 17 | Vanilla 6, Creative Compat 5, Creative Common 2, Just Enough Items 2, 2 more | "When you die, your corpse keeps your items, curios and cosmetic armor; an emptied corpse disappears after 5 minutes"; "In the JEI search, @ finds a mod, # tooltip text, $ a tag and ^ a color, as in @create, $logs or ^red" |
| 2 | Travel and Maps | 26 | Vanilla 13, Creative Atmosphere 4, Creative Equipment 3, Quark 2, 4 more | "A warp stone teleports you to your waystones from anywhere, once every 5 minutes"; "The recovery compass, crafted with echo shards, points to where you last died" |
| 3 | Seasons, Weather and Temperature | 22 | Creative Atmosphere 19, Vanilla 3 | "A seed's tooltip names its fertile season; crops grow faster in season and slower out of it, and bone meal always works"; "Hot food warms you and cold food cools you for 3 minutes; spicy food burns you a little but shields you from fire and lava" |
| 4 | Caves and Oceans | 29 | Vanilla 22, Creative Delight 4, Quark 1, Oceanic Delight 1, 1 more | "Use a fishing net on kelp or seagrass: shrimp outside cold oceans, coral in warm ones, caviar in rivers, rarely a heart of the sea"; "Azalea trees mark the location of a Lush Cave below" |
| 5 | Farming and Plants | 27 | Creative Delight 9, Vanilla 7, Hearth and Harvest 3, Immersive Weathering 2, 6 more | "Right-click ripe crops to harvest and replant them; a better hoe harvests a wider area, shown first in its tooltip"; "Crops give about a third more on rich soil farmland and two thirds more on fertile soil" |
| 6 | Cooking and Food | 27 | Creative Delight 14, Vanilla 3, Spice of Life: Raspberry Pie 2, Applied Cooking 1, 7 more | "Rest within 3 blocks of a lit campfire to get Comfort"; "The Oven needs a fire, campfire, lava or magma block below it, and most bakes need a tray, tin or pan" |
| 7 | Potions and Brewing | 27 | Vanilla 14, Creative Brewing 12, Hearth and Harvest 1 | "Wine ages faster in dark, cold storage and slower in warm spots"; "Honey bottles remove poison" |
| 8 | Animals and Pets | 47 | Vanilla 23, Domestication Innovation 6, Hearth and Harvest 5, Quark 4, 5 more | "Give your pet a pet bed: if it dies, it comes back there the next morning"; "Leads let you walk animals and tie them to fences" |
| 9 | Monsters and Raids | 20 | Vanilla 16, Quark 2, Creative Flesh 2 | "Put a Creeper, Skeleton or Zombie head on a fence: hostile mobs keep 5 blocks away, except raiders on patrol and bosses"; "Creepers run from cats and Ocelots, and Phantoms keep away from cats" |
| 10 | Villages and Trading | 10 | Vanilla 7, Minecraft Comes Alive 1, Creative Compat 1, Farming for Blockheads 1 | "Hold two matchmaker's rings and use one on a villager to marry it to another unmarried villager within 5 blocks"; "Villagers take the job of a free workstation nearby and keep it once you have traded with them" |
| 11 | Combat and Armor | 28 | Vanilla 14, Creative Equipment 11, Supplementaries 3 | "Torch arrows light dark spots from afar; rope arrows hang a climbable rope where they land"; "Full iron, copper, gold or rose gold armor makes shocks hurt more, wooden armor makes fire hurt more; full Faraday armor blocks shocks" |
| 12 | Tools, Enchanting and Magic | 19 | Vanilla 11, Botania 3, Creative Equipment 3, Supplementaries 1, 1 more | "Piles of books near an enchanting table count: four books, or three enchanted books, are worth one bookshelf"; "Sneak and right-click a grindstone with a worn metal sword or axe to repair it for free, up to a third" |
| 13 | Storage, Jars and Labels | 15 | Supplementaries 6, Creative Labels 3, Quark 1, Creative Compat 1, 4 more | "A storage crate holds 640 items of any kind, whatever their stack size"; "Rename a key to set its code, then lock safes and netherite doors with it" |
| 14 | Redstone and Machines | 40 | Vanilla 22, Supplementaries 6, Creative Engineering 5, Quark 4, 3 more | "Pistons can push chests and other storage blocks, and dispensers can place blocks"; "Mechanical crafters need gold, not brass" |
| 15 | Building, Decoration and Music | 39 | Vanilla 15, Quark 3, Creative Compat 3, Etched 3, 7 more | "A trowel places a random block from your hotbar, good for blending floors, walls and paths"; "Make your own music discs at the etching table from blank discs and music labels" |
| 16 | The Nether | 29 | Vanilla 25, Creative Engineering 2, Vintage Delight 1, Creative Magic 1 | "Wear gold armor to stop Piglins from attacking you"; "Ghost peppers grow only on soul soil, rich soul soil, nulch and crimson or warped nylium" |
| 17 | The End | 28 | Creative Equipment 10, Vanilla 10, Quark 2, Creative Delight 2, Creative Atmosphere 2, 2 more | "Every player can take an elytra from each End ship"; "Dragon gear slowly repairs itself" |
| 18 | Disabled tips (last) | 0 now | any tip whose config switch is off | "[Off] A day lasts 45 minutes and a night 15 [...]" after switching off `[time] enabled` |

- 450 is the list the loader shows (its override and remove rules applied to the source files). 212 are Vanilla (ids
  `loading_tips:`, the pack's rewordings included), 238 come from 45 other mods.
- **Source** is the mod whose block, item or rule the tip describes (Quark, not the Creative Compat jar that holds the
  text). A tip about the pack's own behavior takes the Creative jar's name.
- **Rule for 16 and 17:** a tip held back until the first Nether or End visit (its `dimension` field) goes to that
  family, so dragon gear is under The End. Ungated tips never go there.
- 17 families, "Disabled tips", "Tips by mod" and Patchouli's index button make 20 landing buttons: exactly five rows of
  four. A sixth row runs off the 180 px page (`GuiBookLanding.addCategoryButton`), so a new family means a merge.
- 53 tips have a config switch. All are on in the shipped configs, so Disabled starts empty.

## 2. Where the tips live

- `kubejs/assets/creativetips/loading_tips/tips.json` is hand-edited, tracked and shipped with the pack, in no jar. It
  holds 214 tips: 209 rewordings of Loading Tips ids and 5 new ones. Only
  [loading_tips_list.md](../../loading_tips_list.md) is generated (`tools/loading_tips_md.py`).
- The rest: Creative Common's built-in Loading Tips pack plus `version_filter.json`, and one
  `tips.json` in each of 15 jars (Creative Common, Exposure and Raspberry Pie included).
- `mods/loadingscreentips-1.1.0.jar` is the Fabric original; its tips never load.

## 3. Facts and design

1. `config` is `file:key.path` or a list. `TipConfig.value` reads the loaded Forge config; `Tip.shows` hides the tip when
   any value is false, or a number at or below 0. An unreadable key counts as on. It is checked for each reader when a
   tip is picked. On a dedicated server the client reads its own copy of a common config, as the loading screen does.
2. Patchouli 1.19.2-77: category, entry and page each take a `flag` (`canAdd`), with `!x`, `&a,b` and `|a,b`. Flags come
   from `PatchouliAPI.get().setConfigFlag`. An unknown flag is false and logs a warning.
3. Flags are read only while the book loads: on joining a world, `/reload`, or F3+T in a world. Setting one later does nothing
   until `Book.reloadContents`. That class is outside the API; Creative Compat already compiles against Patchouli.
4. Nothing can move between categories at run time. An entry whose category is flagged out throws, which stops the
   load and leaves the book incomplete (`BookEntry.initCategory`, `Book.reloadContents`).
5. Books are found only in a jar's `data/<modid>/patchouli_books/` or the game folder's `patchouli_books/`. KubeJS data is
   not read; the pages can come from assets with `use_resource_pack`. The pack ships no book of its own today.

**Design.** The generator writes every tip twice: in its family with page flag `tip_on_<id>`, and in "Disabled tips"
(highest `sortnum`, title and text marked "Off", naming the switch) with `tip_off_<id>`. Creative Compat sets both flags
from the loading screen's own check (Common makes it public) on login, config change and first dimension visit, then
reloads the book. The option is `showDisabled` (default on) in `creativecommon-client.toml`; off, no `tip_off` is set.

- One page per tip (since 2026-12-30 as many as fit, [loading_tips.md](../../loading_tips.md)), one entry per mod in a family (106 entries). Entries and categories carry the OR of their pages' flags,
  so none is shown empty and fact 4 cannot happen. Tips of an absent jar get neither flag, so they stay hidden.
- "Tips by mod" repeats the same pages with one entry per mod: that is the second sort order.
- Entries need `read_by_default`, or Patchouli sorts unread ones first. Key names become `$(k:...)`. The two tips with a
  config number in the text use their fallback text.
- Entry icons are vanilla items only, so a missing mod cannot break the load.
- Not tried in game yet: the reload while the book is open, and the row count at each GUI scale.

## 4. Loot

All in `kubejs/data/creativeloot/kubejs/loot/07_rules.js`, as `L.addPool` calls (own pool, nothing else gets rarer). The
entry is `i.guide_book` with `minecraft:set_nbt` naming the book. Chances are agent picks, per chest.

| Where | Tables | Chance |
|---|---|---|
| Libraries | `minecraft:chests/stronghold_library`, `betterstrongholds:chests/grand_library`, `betterstrongholds:chests/library_md`, `betterdeserttemples:chests/library` | 20% (a grand library has 8 chests) |
| Librarian houses | `terralith:village/desert/library`, `terralith:village/fortified/library` (the forest ruins library is an alias of it), `mes:houses_books` | 30% |
| Dungeons | `minecraft:chests/simple_dungeon`, `/^betterdungeons:/`, `/^philipsruins:chest\/.*dungeon/`, `minecraft:chests/stronghold_corridor`, `minecraft:chests/stronghold_crossing`, `betterstrongholds:chests/common` | 2% |

- **Most librarian houses have no chest.** A scan of the structure files found none in any of the 7 vanilla library
  houses, nor in 8 of 16 Towns and Towers ones. Three of its houses use the stronghold library table, so they get 20%.
- Quark's big dungeon library uses the plain dungeon table, so it counts as a dungeon.
- Check offline with `node tools/loot_tuning_sim.js <table ids>`.

## 5. For the owner

1. The family list: names, merges, moves. Default: as above.
2. Librarian houses without a chest: also let librarians give the book as a Hero of the Village gift
   (`minecraft:gameplay/hero_of_the_village/librarian_gift`)? Default: no.
3. Nether and End tips in the book: hidden until the first visit, as on the loading screen, or always readable? Default: hidden.
