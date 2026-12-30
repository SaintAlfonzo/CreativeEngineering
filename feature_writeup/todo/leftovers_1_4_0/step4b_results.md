<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 4b results: Creative Delight, second half (2026-12-29)

Built, not installed; nothing run in game. First half: [step4a_results.md](step4a_results.md).

| Row | State | What |
|---|---|---|
| `storage-and-item-loss #22` | built | a filled lunchbox moved in the creative menu on a server keeps its food |
| `cans/canning #20` | built | cans give what their food gives, also effects that live in item code; suspicious stew rule; every can's tooltip names its effects |

## Lunchbox (LB-25)

**Cause.** The food lives in an item capability, which the client only knows through the item's share tag (since 1.4.0).
`LunchboxSync` takes that key off the stack again when the client reads it. The creative menu sends the client's copy
back with the stack's plain tag (`ServerboundSetCreativeModeSlotPacket.write` -> `writeItemStack(stack, false)`), which
holds no food, so the server built an empty box.

**Fix.** `LunchboxCreativePacketMixin` makes that one packet send the share tag for lunchboxes only. The server replaces
the slot with what it reads, so the food is neither lost nor added twice.

**Safety.** The server applies this packet only to a player in creative mode, who can make any item anyway. The survival
click packet is unchanged: its stacks are only compared, never stored. The box size stays the server's own.

**Other items with the same fault** (read from bytecode, not run, **not fixed**: other mods' code, none shares ours):

| Item | Contents after a creative menu move on a server |
|---|---|
| Supplementaries Quiver, Nock Enough Arrows Quiver | lost (share tag, key removed on read, as our box); Nock's also loses its name |
| Immersive Engineering Toolbox, Revolver, Speedloader, Drill, Buzzsaw, Chemical Thrower, Railgun, Powerpack, Shield, Skyhook | lost (capability; only some send a part of it to the client) |
| Wardrobe Backpack, Large and Travel | lost only when the item has no tag |

Both quivers could use our fix by adding them to `LunchboxSync.carries`; the Immersive Engineering items could not, since the client
does not know all their contents. Not affected: Quark Backpack, Biomancy sac and injector, Lightman's wallet,
Sophisticated Backpacks. Not settled: Cold Sweat armor insulation, Tempad, Immersive Petroleum Projector.

## Cans

**Worked already, unchanged:** 198 of 338 cans copied their food's effects, with the lengths of cans.md 2.2 (full; 0.75 for soup,
salad, meal and dessert; a third for golden and gilded).

**Gap, now built.** Canned Goods' own effect code is off for ten cans (`CannedGoodsEffectsMixin`). Plain effects are now
food effects (so JEED lists them); the rest are "acts" of the can (`CanActs`, set by `gen_can_types.py`), run by the server at the end of the bite.

| Can (one serving) | Old | New |
|---|---|---|
| Chorus Fruit | **no teleport**: sound and a random block drop (end stone, grass, clay, TNT and others) | teleports as the fruit, same cooldown; no drops |
| Suspicious stew | nine fixed effects II, 11 s | 3 random brewable effects, 5 s, level II (I if no potion has II) |
| Golden Apples (Canned Goods) | Regeneration III 5 s, Absorption II 120 s | Regeneration II 1.65 s, Speed II 10 s, Nourishment 10 s |
| Enchanted Golden Apples (Canned Goods) | Regeneration III 20 s, Resistance II and Fire Resistance II 300 s, Absorption V 120 s | Regeneration III 6.65 s, Speed III 20 s, Nourishment 20 s |
| Glow Berries (Canned Goods) | Glowing II 3 s | Glowing I 15 s |
| Pufferfish, rotten flesh, spider eyes, poisonous potatoes | code | same lengths, as food effects; Nausea II -> I (no level II) |
| Honey Bottles | clears Poison | same |
| Powdered milk | clears all effects | same, now in the tooltip |
| Crab pasta, miso | none | Nourishment 180 s; Comfort 180 s |
| Lush moss salad | none | Glowing 90 s, Regeneration about 4 s |
| Exotic fruits | none | Regeneration 8.25 s, 8 experience |
| Strawberries, white strawberries | none | heals 1 heart, 2 hearts |
| Ancient fruit | none | 10 experience |
| Honey bread | none | clears Slowness and Poison |
| Glazed porkchop | none | clears Mining Fatigue and Poison |
| Boiled pickerelweed, blue and purple | none | 5 s and 3.75 s of air |
| Golden and gilded chorus fruit | no teleport | teleport as their fruit: plain, then again up to 16 and 32 blocks to each side (L36) |

**Tooltip and JEI:** after "Servings", every can lists its effects (level, time, chance under 100%) and acts. No can showed any before.

**Seasoned food in a can, today:** the recipe takes it like the plain food and the seasoning is lost (read from the recipes, not run). Not extended.

## Defaults taken

- The random block drops of the chorus can are gone (3.18 asks for the fruit's teleport only).
- Golden and gilded chorus cans teleport farther than the plain can since L36 ([step5c_results.md](step5c_results.md)); the cooldown stays 1 s.
- Healing, experience and air scale like effect lengths.
- "Brewable" is any effect that a registered potion carries, good or bad, without instant ones and without effects the pack removed.
- Sodas keep their coded Speed II and Water Breathing II, **not named in the tooltip** (3.18: not discussed, unchanged).
- The four hazard cans now count as harmful food for displays that read food effects.

## Files

- Creative Delight Java: `food/CanActs.java` (new), `food/CanServingsTooltip.java`, `lunchbox/LunchboxSync.java`,
  `mixin/cannedgoods/CannedGoodsEffectsMixin.java` (new), `mixin/solapplepie/LunchboxCreativePacketMixin.java` (new),
  `compat/CDMixinPlugin.java`, `CreativeDelight.java`
- Creative Delight resources: `creativedelight.mixins.json`, `assets/creativedelight/lang/en_us.json`,
  `kubejs_startup/creativedelight/cans.js`, and generated `can_types.js` in `kubejs_startup/{buzzier_bees,goldenfood,minecraft,neapolitan,quark,quarkdelight,upgrade_aquatic}/`
- `tools/gen_can_types.py`, `tools/food_catalog.py`, `kubejs/generation_scripts/food/can_types.json` (generated)
- Tests: `tools/test_can_effects.sh`, `tools/can_effects_test/` (new), `tools/item_copy_test/.../lunchbox/LunchboxRecipesTest.java`

**Jar to install:** Creative Delight only, then a full restart. Then `/dumpall`, `food_values.py --check` (expect 0) and `food_catalog.py`.

## Checks run

- `:creativeDelight:build`: successful. `check_all.py --fast --changed --code`: 31 run, 0 failed, 5 skipped as slow.
- `test_can_effects.sh` (new): 64 pass (can table, random effects, tooltip lines, mixin targets exist).
- `test_lunchbox_recipes.sh`: 120 pass. New checks show the loss with vanilla's packet, the whole box with the fix, other items unchanged.
- `gen_can_types.py --check`, `food_catalog.py --check`: up to date.
- `food_values.py --check`: 8 foods differ from the last dump: 7 Canned Goods cans above and step 4a's fermented spider eye. Expected until the dump is renewed.

## Tests

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| LB-25 | dedicated server and client (`f_pair.qb`), creative mode, creative menu on; box with 2 apples and 1 bread | move it one hotbar slot in the creative menu | one box; server data: 2 apples, 1 bread | pair |
| LB-25, dressed | same, box named, dyed, random order | same move | food, name, color and order kept | pair |
| LB-25, copy | same | middle-click copy; drop it from the menu | each box holds 2 apples, 1 bread | pair |
| Survival | same box, survival mode | move it in the inventory and a chest | unchanged, nothing doubled | pair |
| Chorus can | open flat ground | eat a serving | position changes; no block items; cooldown | server |
| Stew can | no effects | eat a serving, clear, repeat | exactly 3 effects, 5 s, level II or I; picks differ | server |
| Honey can, honey bread can | Poison | eat a serving | Poison gone | server |
| Powdered milk can (CP-13) | two effects | drink a serving | all gone | server |
| Hazard cans | no effects | eat each | effects once each; Nausea level I | server |
| Golden apple and glow berry cans | no effects | eat Canned Goods' and the pack's | values of the table, both alike | server |
| Strawberry, ancient fruit, crab pasta cans | 10 health, 0 experience | eat a serving | +2 health; +10 experience; Nourishment 180 s | server |
| Can in a lunchbox | ancient fruit can in the box | eat from the box | its experience once | server |
| Tooltips | stew, pufferfish, golden, soup, milk cans | hover in inventory and JEI | "Servings", then effects or acts | client |
| JEED | - | open Poison | hazard cans listed | client |

## Writeup lines to change

- `lunchboxes.md`: item 11 "Known limit" out, new mixin in the file map, LB-25 wording.
- `food.md` 3.18: "not built" -> built; "already so" for chorus is wrong; glow berries, golden apples and stew to the values above. D4 is answered.
- `cans.md`: 2.1 (Canned Goods' procedures), 2.2 (acts, tooltip), 1 and D-B (golden length is a third, not 0.25), CN-02.
- `can_parity.md` CP-14: ticked, but the can did not teleport then; reopen.
- `tooltips.md`: a line for can effects. `food_catalog.md`: by its generator after the dump.

## Changelog values

- Fixed: a filled lunchbox lost its food when moved in the creative menu on a server.
- Cans show the effects of a serving in their tooltip.
- Canned Chorus Fruit teleports (dropped random blocks). Canned stew: 3 random effects, 5 s (nine fixed, 11 s).
- Canned golden apples, enchanted golden apples and glow berries: old and new values in the can table above.
- Cans of the foods with "none" in the Old column now keep their food's special effect.

## Not verified

- Neither new mixin has been applied in a running game, and no real teleport, healing or effect was seen.
- LB-25 on a real server and client pair; the headless check writes and reads the item, not the menu.
- How the tooltip looks, its length on cans with many effects, and JEED.
- The list of other items with the lunchbox fault.
