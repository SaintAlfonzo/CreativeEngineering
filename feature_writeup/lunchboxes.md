# Lunchboxes: four tiers, skins, dye, soap, slot tooltip

Spice of Life: Apple Pie Edition (`solapplepie` 2.2.0, LGPL-2.1) ships three food containers. The pack retextures
and renames them, adds a fourth tier, and adds skins, dye and soap. Every recipe that turns one box into another keeps
the food inside. Test prefix `LB-`. Built 2026-10-29; shipped with 1.1.05 (server 2026-10-31, client 1.1.06; changelog family Lunchboxes); scratch server PASSED
r1031 (SQ-LB-01, -02); untested in game (deep scan 2026-11-02). TODO rows: `items/storage-and-item-loss #9` (this feature), `ui/tooltips #2` (slot
count), `mobs/tweaks #7` (seagulls), scratchpad 2026-10-29 (reskinning).

## 0. At a glance

| Part | Status |
|---|---|
| Netherite Lunchbox (18 slots, 2 x 9, fire resistant) | BUILT 2026-10-29, scratch server PASSED r1031 (2026-10-31, SQ-LB-01), in game pending |
| Renames and textures: Lunchbox = Copper, Golden Lunchbox = Iron | BUILT 2026-10-29, untested |
| Tier recipes that keep the contents (shaped copper/iron, smithing netherite) | BUILT 2026-10-29, scratch server PASSED r1031 (2026-10-31, SQ-LB-02: recipes load clean), in game pending. Broken by the Creative split (copper_lunchbox / iron_lunchbox dict aliases dropped, all 3 tier recipes skipped); aliases restored outside the generated food block 2026-11-07, re-run SQ-LB-02 |
| Skins (smithing a lower-tier empty box or a berry basket on) | BUILT 2026-10-29, untested |
| Dye (grid, leather-style mixing, base only) | BUILT 2026-10-29, untested |
| Soap (grid: dye off, then skin off) | BUILT 2026-10-29, untested |
| "Slots: N" tooltip | BUILT 2026-10-29, untested; text `Food slots: N` since 2026-11-15 |
| Food only through the item handler too (`LunchboxFoodOnlyMixin`) | BUILT 2026-11-15 (plan_post_scratch_1115.md D1), not installed; SQ-PS15-13 |
| Seagulls ignore all lunchboxes (inventory and dropped) | BUILT 2026-10-29, untested (MT-26 in [mob_block_tweaks.md](mob_block_tweaks.md)) |

- **Pending:** the in-game suite (section 7); the client checks are CQ-LB-01 (LB-01, -02, -07 to -11). Scratch rows SQ-LB-01, -02 PASSED r1031 (2026-10-31) with Creative Common
  1.1.04 and Creative Delight 1.0.0.
- **Files to open:** section 5.
- **Knobs:** none in config. The slot count of the new tier is fixed at registration (`LunchboxItems.NETHERITE_SLOTS`).

## 1. Overview

| Tier | Item id | In game | Slots | Look | Recipe |
|---|---|---|---|---|---|
| 1 | `solapplepie:lunchbag` | Lunchbag | 5 | paper (unchanged) | Spice of Life's: 6 paper |
| 2 | `solapplepie:lunchbox` | Copper Lunchbox | 9 | copper | Bundle + 6 Copper Ingots |
| 3 | `solapplepie:golden_lunchbox` | Iron Lunchbox | 14 (7 x 2) | iron | Copper Lunchbox + 6 Iron Ingots |
| 4 | `creativedelight:netherite_lunchbox` (pack) | Netherite Lunchbox | 18 (9 x 2) | netherite | smithing: Iron Lunchbox + Netherite Ingot + Netherite Upgrade template |

The ids keep Spice of Life's names so existing boxes and their contents carry over. `item_dict` has the aliases
`i.copper_lunchbox` and `i.iron_lunchbox`.

## 2. Reference: how Spice of Life is built

- `FoodContainerItem(nslots, name)` builds its own item properties (food tab, stack size 1, no repair). The pack's
  tier subclasses it and overrides `isFireResistant`.
- The food lives in a Forge item-handler **capability** (`FoodContainerCapabilityProvider`, saved under `ForgeCaps`),
  not in the stack tag. `ItemStack.copy()` carries it; a new result stack from a shaped or smithing recipe does not.
  So Spice of Life's own upgrade recipes handed back an empty box.
- The screen (`FoodContainerScreen`, `FoodContainer`) lays out up to 9 slots in one row, more in two rows of
  slots / 2. 18 gives two rows of 9 in the stock 176 px background.
- Eating from a box (checked 2026-10-29, bytecode): `FoodContainerItem.finishUsingItem` picks the slot with the best
  diversity gain (`getBestFoodSlot`, from the player's food list), calls that food's own `finishUsingItem` (hunger,
  saturation, effects, KubeJS `foodEaten`, the bowl back to the inventory), then fires `LivingEntityUseItemEvent.Finish`
  itself with a copy of the food. `FoodTracker.onFoodEaten` returns early for any `FoodContainerItem`, so vanilla's
  second Finish event (carrying the box) is ignored: Spice of Life records the food, never the box. The Netherite
  Lunchbox subclasses `FoodContainerItem`, so the same holds. Pack listeners agree: `Seasonings.onEaten` reads the
  food copy's NBT (seasonings apply from a box), the box has none.
- The screen title is `item.solapplepie.container.<name>`; the name is the constructor's second argument.
- Alex's Mobs seagulls: `SeagullAIStealFromPlayers.hasFoods` / `getFoodItemFrom` scan the player's whole inventory
  for `isEdible()` items not in `seagullStealingBlacklist`. Lunchboxes report `isEdible() = true`. Dropped items
  go through `EntitySeagull.canTargetItem`.
- Armor Trims (1.3.3) replaces the smithing table: slot 0 base, slot 1 template, slot 2 material (slot 2 only takes
  items while slot 1 holds a template). With no template it runs vanilla-style recipes with `[slot 0, slot 1]`;
  with an upgrade template, `[slot 0, slot 2]`, and a netherite ingot needs the Netherite Upgrade template.

## 3. What the pack changes

1. **Netherite tier.** Creative Common registers `creativedelight:netherite_lunchbox` (`LunchboxItems`), 18 slots, fire
   resistant, only when Spice of Life is loaded.
2. **Looks.** New item models in `kubejs/assets/solapplepie/models/item/` point Lunchbox at the copper texture and
   Golden Lunchbox at the iron texture. Spice of Life's own `lunchbox.png` and `golden_lunchbox.png` are untouched:
   the camera bags still use them ([camera_bags.md](camera_bags.md) F2).
3. **Recipes keep the contents.** Shaped tier upgrades are type `creativeengineering:lunchbox_shaped` (vanilla shaped
   JSON). The result takes the grid box's name, dye, skin and contents. A bundle that still holds items is refused.
   The netherite step is `creativeengineering:lunchbox_upgrade` (vanilla smithing JSON, same copy).
4. **Skins.** Smithing (`creativeengineering:lunchbox_skin`): any lunchbox in slot 0, a skin item in slot 1, no
   template. The skin item is used up. Allowed: a lunchbox of a lower tier that is empty, or a Fantasy Furniture berry
   basket (empty, blueberry, strawberry, sweetberry). Smithing another skin replaces the old one. The skin is the item
   id in the stack tag `CELunchboxSkin`; contents, name and dye stay.
5. **Dye.** Grid (`creativeengineering:lunchbox_dye`): one lunchbox + any number of dyes, mixed like leather armor
   (vanilla's formula, repeated because vanilla's only takes leather items). Stored in `display.color`, so the vanilla
   "Dyed" tooltip line shows. Only the base is recolored; outline and latches keep their colors (layer 1 of the dyed
   model is never tinted). Refused while the box wears a basket skin.
6. **Soap.** Grid (`creativeengineering:lunchbox_soap`): one lunchbox + one Supplementaries Soap. Dyed: the dye comes
   off. Not dyed but skinned: the skin comes off. Neither: no recipe. Supplementaries' own soap recipe never matches
   a lunchbox.
7. **Tooltip.** `Food slots: N` under the name (`LunchboxTooltip`, the capability's slot count; `Slots: N` until
   2026-11-15).
8. **Seagulls.** `AlexsMobsSeagullStealMixin` makes every `FoodContainerItem` count as blacklisted (inventory steals),
   `AlexsMobsSeagullItemMixin` makes `canTargetItem` false for them (dropped boxes). The config blacklist from
   2026-10-22 stays; it is no longer needed for lunchboxes.
9. **Food only.** Spice of Life's screen slot (`FoodSlot.canHold`) takes only `ItemStack.isEdible()` items, but the
   box's item handler (`FoodContainerCapabilityProvider$1.isItemValid`) only refused another lunchbox, so anything that
   inserted through the capability (a command, another mod's inventory tool) could store a non-food, such as the
   pack's placeable pumpkin pie (r1115 SQ-FDI-04). `LunchboxFoodOnlyMixin` (Creative Delight, `mixin/solapplepie/`)
   applies the same food check there: a food check, not a tag, so an item that is not food in this pack stays out.

10. **Eating order (1.4.0).** A button above the open box picks the order, saved on the box: **slot by slot** (in slot
    order, going round), **random slot**, or **best for diversity**. An empty box keeps its order and forgets its place.
11. **"Next:" tooltip (1.4.0).** In every order the tooltip names the next food, also on a dedicated server and for a box
    that was never opened: the server sends the foods in the item's share tag, and a random box rolls its seed
    (`CELunchboxSeed`) when the order is set, the box is closed and after a meal. A filled box moved in the
    creative inventory keeps its food (`LunchboxCreativePacketMixin` sends the share tag for that packet). Code:
    `LunchboxOrder`, `LunchboxSync`; tests LB-17 to LB-29. Quivers, Immersive Engineering items and Wardrobe backpacks do
    the same through Creative Compat ([creative_compat.md](creative_compat.md) 1.3).

Rendering: two item properties, `creativeengineering:lunchbox_skin` (position in `Lunchboxes.SKINS` + 1) and
`creativeengineering:lunchbox_dyed`, drive the model overrides. Each look has a plain model (the drawn texture) and a
dyed model: layer 0 is a greyscale copy of the base (tinted by the item color handler), layer 1 the outline and
latches. `tools/gen_lunchbox_looks.py` writes those textures and every model from the source art.

## 4. Limits and decisions

Decided 2026-10-29 (owner):

- **Names and recipes follow the textures.** Copper starts from a Bundle, not the Lunchbag. Netherite by smithing with
  the template, like every netherite upgrade (camera bags F1 decision).
- **Reskinning is smithing and uses the skin item up.** A skin box must be empty, so no food is lost with it.
- **Dye mixes like leather armor**, can be layered.
- **Seagulls ignore every lunchbox** in code, not through the config list (the list alone had not stopped them).
- **Soap order:** dye first, then skin (scratchpad).

Limits:

- A box can only wear lower tiers' looks; to get its own look back, soap the skin off.
- Basket skins draw Fantasy Furniture's basket model (3D, as in the inventory); dye is not shown on them and dyeing
  is refused while one is on.
- Skin numbers are fixed by list order in `Lunchboxes.SKINS` and the generator's `SKINS`: only append, never reorder,
  or skinned boxes in saves change look.
- Removing Fantasy Furniture leaves basket-skinned boxes pointing at a missing model (they draw as the missing-model
  cube until soaped).

Rejected: overwriting Spice of Life's `lunchbox.png` / `golden_lunchbox.png` (would change the camera bags too);
making lunchboxes `DyeableLeatherItem` by mixin (Supplementaries' soap and the cauldron would then wash only the dye,
with no step for the skin, and Supplementaries' recipe would compete with the pack's).

## 5. File map

| File | What |
|---|---|
| [lunchbox/Lunchboxes.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/lunchbox/Lunchboxes.java) | tiers, skins table, tag/dye/contents helpers |
| [lunchbox/LunchboxItems.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/lunchbox/LunchboxItems.java) | Netherite Lunchbox |
| [lunchbox/LunchboxRecipes.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/lunchbox/LunchboxRecipes.java) | the 5 serializers; recipe classes beside it |
| [lunchbox/LunchboxTooltip.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/lunchbox/LunchboxTooltip.java) | slot line |
| [lunchbox/client/LunchboxClient.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/lunchbox/client/LunchboxClient.java) | item properties, dye tint |
| [mixin/AlexsMobsSeagullStealMixin.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/AlexsMobsSeagullStealMixin.java), [AlexsMobsSeagullItemMixin.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/AlexsMobsSeagullItemMixin.java) | seagulls |
| [LunchboxCreativePacketMixin.java](../development/creativeDelight/src/main/java/com/SaintAlfonzo/creativedelight/mixin/solapplepie/LunchboxCreativePacketMixin.java) | the creative menu sends a lunchbox's food back to the server |
| [neoCraftHelper.js](../development/creativeCommon/src/main/resources/kubejs_startup/creativecommon/func/neoCraftHelper.js) | `lunchboxShaped`, `lunchboxSmithing`, `lunchboxSkin`, `lunchboxDye`, `lunchboxSoap` |
| [solapplepie/lunchboxes.js](../kubejs/data/creativedelight/kubejs/solapplepie/lunchboxes.js) | the recipes (Creative Delight tree; in the CD jar) |
| [namechanges.js](../kubejs/client_scripts/namechanges.js) | names and screen titles |
| `kubejs/assets/solapplepie/textures/items/` | source art (copper, iron, netherite + outline masks); `lunchbox_dye/` generated |
| `kubejs/assets/solapplepie/models/item/` | generated item and look models |
| [tools/gen_lunchbox_looks.py](../tools/gen_lunchbox_looks.py) | writes the dye textures and models |

## 6. Offline checks

- `python3 tools/gen_lunchbox_looks.py --check` (exit 0 = textures and models match the source art).
- `tools/test_lunchbox_recipes.sh`: offline test of the lunchbox recipes.
- `./gradlew :creativeCommon:build --offline` (2026-10-29: clean, no mixin target warnings for the seagull mixins).
- `node --check` on `lunchboxes.js`, `neoCraftHelper.js`, `namechanges.js`.

## 7. In-game test suite

- [ ] **LB-01 Names and looks:** JEI search "lunchbox" -> Lunchbag (paper), Copper Lunchbox (copper), Iron Lunchbox
  (iron), Netherite Lunchbox (netherite); open each: screen titles match, 5 / 9 / 14 / 18 slots, 18 = two rows of 9.
- [ ] **LB-02 Tooltip:** hover each -> `Food slots: 5` / `9` / `14` / `18` under the name.
- [ ] **LB-03 Copper recipe:** 6 copper ingots + an empty Bundle -> Copper Lunchbox. A Bundle holding items -> no result.
- [ ] **LB-04 Iron upgrade keeps food:** Copper Lunchbox with 3 foods + 6 iron ingots -> Iron Lunchbox with the same 3
  foods in the same slots; rename the copper box first, the name stays.
- [ ] **LB-05 Netherite upgrade:** smithing table, Iron Lunchbox (with food) in slot 0. Netherite Ingot without a
  template -> nothing; Netherite Upgrade template + ingot -> Netherite Lunchbox, food kept, template used up.
- [ ] **LB-06 Fire:** drop a Netherite Lunchbox in lava -> it floats, not burnt. Iron Lunchbox -> burns.
- [ ] **LB-07 Skin, lower tier:** Iron Lunchbox in slot 0, empty Copper Lunchbox in slot 1 (no template) -> Iron Lunchbox
  with the copper look, still 14 slots, contents kept; the copper box is used up. Copper box with food in it -> no
  result. A Netherite Lunchbox as the skin on an Iron Lunchbox -> no result.
- [ ] **LB-08 Skin, basket:** Lunchbag + each berry basket -> basket look in hand, inventory, dropped.
- [ ] **LB-09 Dye:** Copper Lunchbox + red dye -> red base, dark outline and gold latches unchanged; + blue dye again ->
  mixed color like leather armor; tooltip "Dyed". Basket-skinned box + dye -> no result.
- [ ] **LB-10 Dyed skin:** dye an Iron Lunchbox wearing the copper skin -> copper-shaped box with dyed base.
- [ ] **LB-11 Soap:** dyed and skinned box + Soap -> dye gone, skin stays; + Soap again -> own look; undyed unskinned box +
  Soap -> no result. Contents kept each time.
- [ ] **LB-16 JEI:** uses of a Copper Lunchbox -> Crafting tab with the dye pages (16 colors, then mixes), the soap page and
  the iron upgrade; Smithing tab with a page per look it takes (Lunchbag, the four berry baskets). Uses of Soap -> the
  lunchbox soap page.
- [ ] **LB-12 Seagulls:** stand on a beach with only lunchboxes (with food inside) and one Bread in the inventory ->
  gulls take the Bread, never a box. Drop a lunchbox near gulls -> they ignore it (MT-26).
- [ ] **LB-14 Eaten food counts, not the box:** fill a Netherite Lunchbox with 3 foods never eaten, eat from it
  3 times -> the Spice of Life food book lists those 3 foods and never a lunchbox; diversity rises each time; a
  seasoned food eaten from the box gives its seasoning bonus; a bowl food returns the bowl to the inventory.
- [ ] **LB-15 Food only:** a pumpkin pie, an apple pie and a stick are refused by the screen and by a script insert
  through the item handler; cooked beef goes in both ways (SQ-PS15-13).
- [ ] **LB-13 Camera bags unchanged:** iron and netherite camera bags still show the old Spice of Life textures.

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **LB-17:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Lunchbox, slot by slot: meals come from slots 2, 5, 9 and 2 again, an empty box forgets its place. Action: a 9 slot lunchbox with 3 apples in slot 2, bread in slot 5, a cookie in slot 9; five full meals by a hungry bot, the box read after each. Expected: the foods go in the order apple, bread, cookie, apple, apple, one per meal; CELunchboxLast is 1, 4, 8, 1 (0-based), then the empty box has no tag.
- [ ] **LB-18:** ([f_food.qb](todo/build_1_4_0/tests_draft/f_food.qb)) Lunchbox, random slot and best for diversity. Action: a box in random order, seed 7, with nine foods, five meals, the seed read before each; a random box with one food; three apples eaten by hand, then one meal from a box in best order with apples in slot 1 and bread in slot 2. Expected: seed 7 of nine foods eats slot 8 (cooked cod); every later meal eats the slot its seed names (lb_random.py: seed modulo the filled slots); each meal writes a new seed, never CELunchboxLast; the emptied random box keeps its order and has no seed; the best order takes the bread.
- [ ] **LB-19:** ([f_client.qb](todo/build_1_4_0/tests_draft/f_client.qb)) Lunchbox order button and tooltip in single player, main hand and off hand. Action: open a filled lunchbox, click the order button through all three orders with a reopen after each, read the tooltip each time; eat one meal; repeat one click with the box in the off hand. Expected: the label, the tooltip and the saved tag follow each click and survive a reopen; after the apple the tooltip says "Next: Bread"; LOOK: button place and fit at both GUI scales.
- [ ] **LB-20:** ([f_pair.qb](todo/build_1_4_0/tests_draft/f_pair.qb)) Lunchbox order button on a dedicated server: every click reaches it, from either hand. Action: the button clicked through the three orders with the box in the main hand, closed and read after each; one click with the box in the off hand. Expected: the server has each order the client chose; in every setting the tooltip names a next food and its diversity.
- [ ] **LB-21:** ([f_pair.qb](todo/build_1_4_0/tests_draft/f_pair.qb)) Lunchbox slot by slot on a dedicated server: after a relog the closed box names its next food; three meals follow the names, the last leaves no Next line. Action: a box with apple, bread, cookie in slots 2, 5, 7; disconnect and join again; hover, eat, hover until it is empty; the box is never opened. Expected: Next: Apple before and after the relog, then Bread, then Cookie, each right after the meal; the meals come from slots 2 and 5; the empty box has no Next line and no lunchbox tag; CELunchboxFood is in no saved stack.
- [ ] **LB-22:** ([f_pair.qb](todo/build_1_4_0/tests_draft/f_pair.qb)) Lunchbox random slot on a dedicated server: five times in a row the named food is the eaten one; one food eaten leaves no seed. Action: a box with eight foods set to random with the button; hover, eat, five times; then a random box with one bread, eaten. Expected: lb_named.py: each of the five names is the food that left the server's box in that meal; the emptied box keeps its order, has no CELunchboxSeed and no Next line.
- [ ] **LB-23:** ([f_pair.qb](todo/build_1_4_0/tests_draft/f_pair.qb)) Lunchbox best for diversity on a dedicated server: food eaten outside the box changes the name, and the meal takes the named food. Action: the food list cleared; a box in best order with 2 apples and 2 breads; 3 breads eaten by hand, hover; 3 apples by hand, hover; one meal from the box. Expected: Next: Apple after the breads, Next: Bread after the apples, without touching the box; the meal leaves 2 apples and 1 bread.
- [ ] **LB-24:** ([f_pair.qb](todo/build_1_4_0/tests_draft/f_pair.qb)) Lunchbox on a dedicated server: foods swapped, a food taken out and the order changed in the open box show at once; the last food eaten leaves no Next line. Action: apple and bread swapped, closed, hover; set to best and the bread taken out, closed, hover; the apple eaten. Expected: Next: Bread after the swap, Next: Apple after the bread is out; the bread is once in the inventory; the empty box names nothing.
- [x] **LB-25:** ([p_pair.qb](../tools/scratch_query/batches/r1229/p_pair.qb)) A filled lunchbox moved in the creative menu on a dedicated server keeps its food. Action: a client with the creative menu on; a box with 2 apples and 1 bread moved one hotbar slot in the menu; the server's inventory read before and after. Expected: one box, 2 apples and 1 bread on the server both times. *2026-12-30 scratch server PASSED (r1229).*

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [x] **LB-26:** ([p_pair.qb](../tools/scratch_query/batches/r1229/p_pair.qb)) The same with a named, dyed box in random order: food, name, color and order stay. Expected: before and after the server has the food, the name Red Box, color 11546150 and the order random. *2026-12-30 scratch server PASSED (r1229).*
- [x] **LB-27:** ([p_pair.qb](../tools/scratch_query/batches/r1229/p_pair.qb)) A box copied with the middle button and one dropped from the creative menu each hold the food. Expected: the server has two boxes with 2 apples and 1 bread each; the dropped one lies there with the same food. *2026-12-30 scratch server PASSED (r1229).*
- [x] **LB-28:** ([p_pair.qb](../tools/scratch_query/batches/r1229/p_pair.qb)) Survival: a filled box moved in the inventory and through a chest is unchanged and never doubled. Expected: the food is the same after each step, one box in all. *2026-12-30 scratch server PASSED (r1229).*
- [x] **LB-29:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) An ancient fruit can in a lunchbox: eaten from the box it gives its experience once. Expected: 10 points after the first bite, 20 after the second. *2026-12-30 scratch server PASSED (r1229).*

## 8. History

- 2026-10-29: built. Owner decisions in section 4. Textures from the owner's art (`copper_lunchbox.png`,
  `iron_lunchbox.png`, `netherite_lunchbox.png`, two outline masks; moved from `kubejs/assets/` into
  `kubejs/assets/solapplepie/textures/items/`, the `ntherite` typo fixed). Creative Common and Creative Delight built and
  installed. Changelog bullets in `unreleased.md` (Food & Cooking, Mobs & Animals).
- 2026-10-29: checked that eating from a lunchbox records the food in Spice of Life, not the box (section 2): already
  so in Spice of Life 2.2.0, covers the Netherite tier; no code change. LB-14 added.
- 2026-11-15: lunchbox item handler limited to food (`LunchboxFoodOnlyMixin`), tooltip `Food slots: N`
  (plan_post_scratch_1115.md D1, SQ-FDI-04 side finding). Creative Delight build only, not installed. LB-15, SQ-PS15-13.
