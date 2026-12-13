# Curios slots

Test prefix **CS-** · Last updated **2026-12-12** (quiver slot, section 2; screen layout, section 3) · Overall status **BUILT (IMC fix 2026-11-01; slot line 2026-11-02; mouth tag dropped and Face render 2026-11-02), in Creative Common 1.1.07 installed 2026-11-02, Creative Compat / Creative Delight changes not built into mods/, untested in game**

## 0. At a glance

Curios 5.1.6.4 adds no slots itself; every slot comes from a mod by IMC. This version has **no datapack slot loader**: the 1.20
format (`data/<ns>/curios/slots/*.json`, `curios/entities/*.json`) is silently ignored. The pack first shipped the slots that way
(1.1.03, 1.1.05), so none of the three ever appeared; 2026-11-01 they moved to IMC and the JSON files were deleted. Survey of the pack on 2026-10-25: head, back,
body, necklace, ring, belt, charm, bracelet, curio, wallet (Lightman's), calendarslot (Season HUD) and a Create Goggles slot.
Nothing registered **hands**, and no mod offers a mouth or face slot. The pack now adds both.

| Part | Where |
|---|---|
| Registration of all three (IMC `register_type`, only when Curios is loaded) | Creative Equipment `compat/CuriosSlots.java` (from Creative Common 2026-11-04), hooked in `CreativeEquipment` next to `BackpackSkinCurios` |
| Hands slot (1, Curios `HANDS` preset: priority 140, Curios hands icon) | `CuriosSlots` |
| Face slot (1, priority 50 between head and necklace, vanilla empty helmet icon, lang "Face"; own `empty_face_slot.png` dropped 2026-11-04, it rendered as the missing texture) | `CuriosSlots` (`minecraft:item/empty_armor_slot_helmet`), `curios.identifier.face` in `lang/en_us.json` |
| Feet slot (1, priority 190 between belt and charm, vanilla empty boots icon, lang "Feet"), 2026-10-29 | `CuriosSlots`, `curios.identifier.feet` in `lang/en_us.json` |
| Quiver slot (0 slots until a belt opens 1, priority 181 under belt, Supplementaries' quiver slot icon, lang "Quiver"), 2026-12-12 | `CuriosSlots`, `compat/QuiverSlot.java`, `compat/QuiverSlotRules.java`, section 2 |
| Curios screen: no scroll bar, every slot shown in columns of 8 growing left of the inventory, 2026-12-12 | `compat/CuriosColumns.java`, `mixin/CuriosContainerColumnsMixin`, `mixin/CuriosScreenColumnsMixin`, section 3 |
| Feet items: the 16 stepstools ([stepstool.md](stepstool.md)) | tag `curios:feet` = `#creativeequipment:stepstools`, [curiostags.js](../kubejs/server_scripts/tags/curiostags.js) |
| Player gets all three slots | IMC slots go to every player by default (no entities file in 5.1.x) |
| Hands items: Falconry Glove (the only glove in the pack) | tag `curios:hands`, [curiostags.js](../kubejs/server_scripts/tags/curiostags.js) |
| Face items: Simple Hats chalk stick, smoking pipe (2026-11-04) and six masks (tribal, cucumber eye, ghost, hockey, horse, sleep eye), Botania cosmetic masks (ancient, eerie, tiny potato) | tag `curios:face`, same script (Simple Hats rows in Creative Compat's `tags/curiostags.js`) |
| Cob Pipe in Face | tag `curios:face` in Creative Delight's `corn_delight/tags.js` (the pipe's owner), 2026-11-02 |
| Hats worn in Face drawn on the player | Creative Compat `mixin/SimpleHatsFaceSlotMixin` (client, gated on Simple Hats), 2026-11-02 |

Notes:

- Simple Hats adds every hat to `curios:head` through a mixin, so its face items also stay valid in a head slot. Removing them from
  head would need a Creative Common mixin; not done.
- The Cob Pipe (`creativeengineering:cob_pipe`, [corn_delight.md](corn_delight.md) 2.3, built 2026-10-25) is in `curios:face`
  and `curios:head`. A right click puts it in Face first, then the head slot, then a Curios head slot. Its old
  `curios:mouth` tag was dropped 2026-11-02 (`gameplay/misc #19`): Curios builds the "Slot:" tooltip line from every
  `curios:*` item tag, registered or not, so the pipe listed a Mouth slot that does not exist.
- Rendering (`gameplay/misc #20`, 2026-11-02): Curios draws an item in any slot only through a renderer registered for
  the item. Botania's masks and the Cob Pipe have one and draw from Face. Simple Hats instead draws hats from its own
  layer and only for the slot named `head`, so a mask in Face was invisible; Creative Compat's
  `SimpleHatsFaceSlotMixin` makes that check accept `face` too (cosmetic stack and the slot's render toggle as for head).
- Feet slot not showing (scratchpad 2026-11-02, `gameplay/misc #19`): the last played session (`logs/latest.log`, 2026-10-31)
  predates the IMC registration (2026-11-01, Creative Common 1.1.07 installed 2026-11-02 00:18), so the old datapack files
  were in use and no pack slot existed. No code change: CS-07 on the 1.1.07 jar is the check.
- Wardrobe and Portable Wardrobe tag only `minecraft:air` under hands, so no other item landed there.
- IMC slots need the Creative Common jar on both sides and a full restart; an existing save picks them up on next join (CS-01).
  A world's `serverconfig/curios-server.toml` `curiosSettings` can also define slots; the pack leaves it empty.

## 1. Rule: every Curios item shows its slots in the tooltip

**BUILT 2026-11-02 (Creative Common 1.1.07 installed, not booted; owner request 2026-10-25).** Every item that can go in a Curios
slot names the slot(s) it fits. Curios itself already prints "Slot: Face, Head" (gold, names yellow) from
`getCurioTags(item)`, the `curios:<slot>` item tags plus mixins such as Simple Hats' head rule, so the pack's own slots
get it once registered. The gap: an item with a curio capability passes that line through `ICurio.getSlotsTooltip`,
which its mod can override to hide. Creative Equipment `compat/CuriosSlotTooltip` (client, Forge LOW, only with Curios;
from Creative Common 2026-11-04) adds the same line to any curio item whose tooltip has none;
`creativeequipment-common.toml` `[tooltips] curiosSlotLine` (was Common's `[tooltips]`; the move resets a changed value). Owner 2026-11-02: extend the
current line to all items (wording is Curios'). The stepstools' own "Worn in the Feet slot" line was dropped. Row
`ui/tooltips #8`, tests TT-40 in [tooltips.md](tooltips.md) and CS-08 below.

Owner idea (scratchpad 2026-10-29, TODO `largecontent/mod-additions #32`): Terraria-like accessories for these slots
(defense, abilities, effects). Which accessories and their design are open; nothing built.

## 2. Quiver slot

**BUILT 2026-12-12, not installed, untested in game** (row `temperature #101`, decision CS-180 in
[plan_cold_sweat.md](plan_cold_sweat.md) 11.4; owner ruling 2026-12-12). Supplementaries' quiver (`supplementaries:quiver`)
goes in three Curios slots: a **quiver** slot that exists only while a belt is worn, the **belt** slot and the **back**
slot (back comes from Supplementaries' own `curios:back` tag). Supplementaries finds a worn quiver in any Curios slot
(`CuriosCompatImpl.getEquippedQuiver`, `findCurios` over all slots), so all three work for its arrows. The Nock Enough
Arrows quiver is removed from the pack.

| Part | How |
|---|---|
| Slot type `quiver` | IMC from Creative Equipment `compat/CuriosSlots`: size 0, priority 181 (drawn right under belt 180, above feet 190), icon `supplementaries:gui/slots/quiver` (Supplementaries' own empty-slot art, stitched into the block atlas by `CreativeEquipment.ClientModEvents#onTextureStitch`; Curios' `empty_curio_slot` without Supplementaries). No pack texture |
| Opening | Curios 5.1.x item slot modifiers: `compat/QuiverSlot` adds a `+1 quiver` slot modifier (fixed UUID) to any item in `#creativeequipment:belts` worn in the first belt slot (index 0, not cosmetic) through `CurioAttributeModifierEvent`. Curios applies it when the belt goes in, removes it when the belt comes out, saves it with the player and syncs it to the client. The belt's tooltip shows it as "+1 Quiver Slots" |
| Belt comes off | The slot shrinks to 0; Curios gives its quiver to the player (`ItemHandlerHelper.giveItemToPlayer`: inventory, or dropped when full). Nothing is deleted |
| Login and respawn | Curios copies slot modifiers to the respawned player even when the belt dropped at death; `QuiverSlot` removes the modifier on login and respawn when belt slot 0 holds no belt |
| Belts | `#creativeequipment:belts` = Botania's Sojourner's Sash, Globetrotter's Sash, Tectonic Girdle, Planestrider's Sash ([curiostags.js](../kubejs/data/creativeequipment/kubejs/tags/curiostags.js), item_dict `i.t_belts`) |
| Quiver items | `#curios:quiver` (and `#curios:belt`) = Supplementaries' quiver, same script (`i.t_curios_quiver`) |
| Shift-click order | quiver -> belt -> back. Curios fills slots in slot-type priority order, where back (80) is before belt (180), and reordering the presets would move every other item. Creative Equipment `mixin/CuriosQuiverQuickMoveMixin` (on `CuriosContainer.quickMoveStack`, gated on Curios) sends a `#curios:quiver` item shift-clicked from the inventory, hotbar or offhand to the first free accepting quiver, belt or back slot shown, in that order (`QuiverSlotRules.pick`); otherwise Curios' own rule runs. Every curio slot counts: the Curios screen has no paging (section 3) |
| Right-click equip | Not applicable: Curios' right-click equip works only for items with a curio capability, and Supplementaries' quiver has none (right click keeps Supplementaries' own use) |

The item tags come from Creative Common's item_dict keys, so the slot opens only once a Creative Common jar with those
keys is installed; until then the tags are empty and the slot stays closed. Rules and constants are in
`QuiverSlotRules` (plain Java), checked headless by `tools/test_quiver_slot.sh`. Live check: CSW-108 in
[user_checks.md](testing/user_checks.md).

## 3. Curios screen layout

**BUILT 2026-12-12, installed, untested in game** (row `interface #35`; owner ruling 2026-12-12). Curios 5.1.6.4 shows
8 curio slots and a scroll bar; its client config has no layout option. Creative Equipment replaces the paging: every
visible curio slot is shown at once, in columns of up to 8 slots (the inventory panel's height) that grow to the LEFT
of the inventory. Slot order is Curios' menu order (slot-type priority): top to bottom, then the next column further
left. Layout math is plain Java in `compat/CuriosColumns`, checked headless by `tools/test_curios_columns.sh`.

| Part | How |
|---|---|
| Menu | `mixin/CuriosContainerColumnsMixin` on `CuriosContainer.scrollToIndex` (Curios' slot builder, run on open and by `resetSlots` whenever a slot count changes): the page size 8 becomes unlimited and each new `CurioSlot` / `CosmeticCurioSlot` is placed by `CuriosColumns` (slot k: column k / 8, row k % 8). `canScroll` is false and `scrollTo` does nothing. Every curio slot is in the menu, so Curios' own shift-click (to slots 46 and up) and the quiver order (section 2) see all of them |
| Columns | Column 0 is Curios' own column (slot x -18, cosmetic x -37). Each further column is 20 px left (39 with cosmetic slots: when any slot type has cosmetics every column is cosmetic-wide, as Curios' own flag works). Two pixels part the slot frames of neighboring columns, and a slot's render toggle button (top right, 8x8) stays clear of the next column |
| Panel art | Curios' own strip (`curios:textures/gui/inventory.png`, u 0 width 27, or u 92 width 46 with cosmetics) drawn once per column, right to left, so each strip covers the left border of the one to its right and the columns join into one panel; a shorter last column gets its own bottom border. Cosmetic slot frames as Curios draws them. No new texture |
| Screen | `mixin/CuriosScreenColumnsMixin` (client): no scroll bar, scroll bar click area or its 30 px; the recipe book's room (`widthTooNarrow`, needed width 379 + 2 x panel extent, at least Curios' 431) and the screen position count every column. With the book open beside the inventory the panel starts right of the book; otherwise the screen is centered and moved right when the panel would leave the left edge (the inventory never leaves the right edge). Render toggle buttons follow their slots (Curios' `updateRenderButtons`) |
| Slots opening at runtime | When the client menu rebuilds (Curios' slot-modifier sync, e.g. the quiver slot opening with a belt), `compat/CuriosScreenColumnsClient` lays the open Curios screen out again as on a window resize: position, panel, buttons and recipe book follow at once |
| JEI | `mixin/CuriosJeiAreaMixin` (client, needs Curios and JEI) widens the area Curios' JEI handler keeps free of JEI's item list to every column; the recipe book areas stay |
| Other mods | No other jar in the pack references Curios' screen or menu classes (checked 2026-12-12: corpsecurioscompat and Creative Compat's corpse code use only the Curios API). The creative inventory has only Curios' button (no tab in 5.1.6.4), which opens this screen |

Mixins are gated on Curios in `EquipmentMixinPlugin` (the JEI one on both mods). Live check: CSW-109 in
[user_checks.md](testing/user_checks.md).

## 7. Tests

- **r1102b 2026-11-02** (scratch server; verdicts in `perf/runs/r1102b/` HANDOVER.md and the slice judged.md): rerun pending (batch fault) SQ-CSI-01.
- **r1103 2026-11-03** (scratch server; verdicts in `perf/runs/r1103/` FINAL.md and the slice judged.md): PASS SQ-CSI-01.

- [ ] **CS-01:** The Curios screen shows a Hands and a Face slot (Face has the helmet icon, not the missing texture) on a player in an existing world.
- [ ] **CS-02:** Falconry Glove goes in Hands and nowhere else; nothing else is accepted in Hands. *2026-12-04 scratch server (r1204, SQ-W4D-05): the recipe, tag, data or server half only passed; the rest needs the game.*
- [ ] **CS-03:** Chalk stick, smoking pipe, the six Simple Hats masks and the three Botania cosmetic masks go in Face; a Simple Hats mask also still goes in Head.
- [x] **CS-04:** `/curios list` shows `hands`, `face` and `feet`. *2026-12-04 scratch server PASSED (r1204, SQ-W4D-05).*
- [ ] **CS-05:** Slot names read "Hands" and "Face" (no raw `curios.identifier` key).
- [ ] **CS-06 Once the Cob Pipe exists:** it goes in Face. *2026-12-04 scratch server (r1204, SQ-W4D-05): the recipe, tag, data or server half only passed; the rest needs the game.*
- [ ] **CS-07:** The Curios screen shows a Feet slot (boots icon, "Feet"); only stepstools go in it; `/curios list` shows `feet` from `creativeengineering`.
- [ ] **CS-08:** Hover a stepstool, a Simple Hats mask, the Falconry Glove and the Cob Pipe: one gold "Slot: ..." line each
  (Feet; Face, Head; Hands; the Cob Pipe's registered slots), never two (same check as TT-40).
- [ ] **CS-09 Hover the Cob Pipe:** the slot line reads Face, Head (no Mouth). Right click it with an empty Face slot: it goes in Face.
- [ ] **CS-10:** Wear a Simple Hats mask (hockey mask) in Face: drawn on the head in third person; toggle the slot's render
  button off: hidden. A Botania cosmetic mask and the Cob Pipe in Face are drawn too.

## 8. History

- 2026-11-17: Tests renumbered 7 (was 2) to match the writeup layout; History added (plan_rules_fixes.md V-53).
- 2026-12-12: Section 2, quiver slot (temperature #101, CS-180).
- 2026-12-12: Section 3, Curios screen layout without a scroll bar (interface #35).
