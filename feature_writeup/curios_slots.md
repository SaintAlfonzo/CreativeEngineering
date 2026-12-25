# Curios slots

Test prefix **CS-** · Last updated **2026-12-15** (plan [plan_curios_inventory.md](plan_curios_inventory.md): sections 0, 2, 3, 4) · Overall status **BUILT and installed 2026-12-14, untested in game** (screen and HUD look-check shots taken 2026-12-15)

## 0. At a glance

Curios 5.1.6.4 adds no slots itself; every slot comes from a mod by IMC. This version has **no datapack slot loader**: the 1.20
format (`data/<ns>/curios/slots/*.json`, `curios/entities/*.json`) is silently ignored. IMC slots go to every player, need the
jar on both sides and a full restart; an existing save picks them up on its next join. A world's
`serverconfig/curios-server.toml` `curiosSettings` can also define slots; the pack leaves it empty.

Creative Equipment registers the pack's slots (`compat/CuriosSlots`) through Creative Compat's one registration function
(section 5). Their ids, priorities (the order on the screen),
belt and shift-click rules are plain Java in `compat/PackSlotRules`, checked by `tools/test_pack_slots.sh`; `compat/PackSlots`
is the Curios half.

| Slot | Count, priority | Icon | Items (tag `curios:<slot>`) |
|---|---|---|---|
| Hands | 1, 140 | Curios' hands | Falconry Glove, Faraday Gloves; the Falconry Glove is drawn on the hand (`compat/client/FalconryGloveLayer`) |
| Eyes | 1, 45 | Advanced Peripherals' glasses slot | Simple Hats' and Botania's masks, glasses and eyepatches, Create's goggles |
| Mouth | 1, 50 | the Cob Pipe, darkened (`empty_mouth_slot.png` in the Equipment jar: a copy of the item until the owner's outline replaces it) | Cob Pipe, Simple Hats' smoking pipe, chalk stick and lollipop |
| Feet | 1, 190 | vanilla's empty boots | the 16 stepstools ([stepstool.md](stepstool.md)) |
| Quiver | 0, a belt opens 1; 181 | Supplementaries' quiver slot | Supplementaries' quiver (section 2) |
| Spyglass | 0, a belt opens 1; 182 | a spyglass, darkened | the spyglass; drawn at the hip (`compat/client/SpyglassRenderer`) |
| Compass | 1, 210 | a compass, darkened | compass, recovery compass, Explorer's and Nature's Compass, Quark's soul compass (section 4) |

- Slots from other mods stay: head, necklace, back, body, bracelet, ring, belt, charm, curio. MCA's five rings are in
  `curios:ring`, Wardrobe's scarves in `curios:necklace` as well as head. Tags:
  [Compat](../kubejs/data/creativecompat/kubejs/tags/curiostags.js), [Equipment](../kubejs/data/creativeequipment/kubejs/tags/curiostags.js),
  [pack](../kubejs/server_scripts/tags/curiostags.js), Creative Delight's `corn_delight/tags.js` (Cob Pipe).
- **Darkened icons:** no mod has slot art for Mouth, Spyglass and Compass, so `compat/client/SlotShades` and
  `ShadedCurioSlot` draw the item itself, darkened, in the empty slot. No pack texture.
- **Older worlds** (`mixin/CuriosLoadMixin`, `PackSlots.prepareLoad`): the Face slot (until 2026-12-14) is gone; its item moves to
  Mouth when it is a mouth item, else to Eyes. Simple Hats' cosmetic head slot is gone too (`interface #39`); a hat in it goes
  to the inventory, or drops when that is full.
- **Config** (`creativeequipment-common.toml` `[curios]`, restart): `compass` (slot and HUD, default on), `disabledSlots`
  (slot types removed for every player; their items go back to the inventory). `mixin/CuriosSlotTypesMixin` removes types, which
  Curios itself cannot.
- **Slot dump:** `/dumpcurios` (Creative Devtools `dump/CuriosDump`) writes every slot type and the items that fit it.
- **Hats on death:** Simple Hats' `keepHatOnDeath` is false, so a worn hat goes to the corpse like every other curio.
- Simple Hats adds every hat to `curios:head` by a mixin, so its masks and pipes also stay valid in a head slot. It draws hats
  from its own layer, only for `head`; Creative Compat's `SimpleHatsFaceSlotMixin` makes that check accept `eyes` and `mouth`.
  Everything else draws through a Curios renderer registered for the item.
- Curios builds the "Slot:" tooltip line from every `curios:*` item tag, registered or not.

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

## 2. Slots a belt opens

Rows `temperature #101` (quiver, CS-180), `creative-compat-publish #53`, `#54`. An item in `#creativeequipment:belts` worn in
the first belt slot adds one Quiver slot, one Spyglass slot and two Charm slots. The belts are Botania's Sojourner's Sash,
Globetrotter's Sash, Tectonic Girdle and Planestrider's Sash; a basic belt from another mod is the search row
`creative-compat-publish #63`.

| Part | How |
|---|---|
| Opening | Curios 5.1.x item slot modifiers with fixed ids (`PackSlotRules.BELT_OPENS`), added through `CurioAttributeModifierEvent` (`PackSlots.onCurioModifiers`). Curios applies them when the belt goes in, on the player's next tick, saves and syncs them, and lists them in the belt's tooltip |
| Belt comes off | The slots shrink and Curios gives their items to the player (inventory, or dropped when full) |
| Login and respawn | Curios copies slot modifiers to the respawned player even when the belt dropped at death; `PackSlots` removes them when the first belt slot holds no belt |
| Shift-click order | quiver -> belt -> back; spyglass -> belt; Eyes items -> eyes -> head; Mouth items -> mouth -> head; compasses -> compass (`PackSlotRules.ORDERS`, `mixin/CuriosPackQuickMoveMixin`). With none of them free, Curios' own order (slot-type priority) runs |
| Worn quiver | Supplementaries finds a quiver in any Curios slot, so all three places work for its arrows |

## 3. Curios screen layout

Rows `interface #35`, `#40`, `creative-compat-publish #44`; design approved 2026-12-05
([preview](creative_compat_gui/curios_columns_preview.png)). Every visible curio slot shows at once, in columns of up to 8
that grow to the left of the inventory, in Curios' menu order. Layout math is plain Java in `compat/CuriosColumns`, checked by
`tools/test_curios_columns.sh`.

| Part | How |
|---|---|
| Menu | `mixin/CuriosContainerColumnsMixin` on `CuriosContainer.scrollToIndex`: the page size 8 becomes unlimited and each slot is placed by `CuriosColumns` (slot k: column k / 8, row k % 8). `canScroll` is false. Curios' own shift-click sees every slot |
| Columns | Slots are 18 px apart both ways: x -23 - 18 x column, y 8 + 18 x row. The panel is 10 + 18 x columns wide |
| Panel | Drawn in code: one Engineer's wood panel with a 3 px margin and 2 px gold dividers (`mixin/CuriosScreenColumnsMixin`, Creative Compat's `client/WoodPanel`). The wood is `kubejs/assets/creativecompat/textures/gui/wood_panel.png`, cut from the pack's own inventory art ([sources.csv](texture_sources/sources.csv)) |
| Screen | No scroll bar or its click area; the recipe book's room and the screen position count every column; a click on the panel with a held item does not drop it. Render toggle buttons follow their slots |
| Slots opening at runtime | When the client menu rebuilds (a belt put on), `compat/CuriosScreenColumnsClient` lays the open screen out again as on a window resize |
| JEI | `mixin/CuriosJeiAreaMixin` keeps JEI's item list off every column |
| Attributes screen | The L2 Library tab's screen uses the same panel with light text ([creative_compat.md](creative_compat.md) section 1, inventory screens) |

Mixins are gated on Curios in `EquipmentMixinPlugin` (the JEI one on both mods).

## 4. Worn compass on the HUD

Row `creative-compat-publish #52` (ruling R5). A compass in the Compass slot is drawn as the whole item, needle included, one slot
left of the hotbar, with the distance to its target above it ("85 m", "12.3 km"; no text when it points at nothing). It moves one
more slot left while the offhand box shows or the player is left-handed. `compat/client/CompassHud` (Forge overlay above the
hotbar), rules in `compat/CompassHudRules`.

## 5. One registration function and the audit

Row `mod-integration #136` (owner ruling S12, 2026-12-24). Creative Compat `compat/CurioSlots`:

- **Registering:** `CurioSlots.register(SlotTypeMessage)`, called in the mod's `InterModEnqueueEvent`. Every slot of our own goes
  through it. Creative Equipment already needs Creative Compat, so the call points the allowed way ([creative_split.md](creative_split.md)).
- **Tempad keeps its own messages** (`CuriosCompat.enqueueSlots`: bracelet, charm x3, belt). It is a standalone port with no
  dependency on our jars and asks only for Curios' preset slots. The audit covers its slots like any other mod's.
- **Audit:** once per server start, log only (`[curios-audit]` in `logs/latest.log`); it never changes a slot. Curios merges all
  requests for one slot (largest size, lowest priority, last icon), so a request can lose without a word. Rules in
  `compat/CurioSlotRules` (plain Java, `tools/test_curio_slot_audit.sh`).

| Finding | Means |
|---|---|
| `slot X of <mod> was changed` | Another mod's request or a mixin won: size, priority or icon differ from what we asked for |
| `slot X of <mod> does not exist` | A config (`[curios] disabledSlots`) or a mixin removed it |
| `slot X fits no item` | Empty slot on the screen |
| `no slot X, but its tag has ...` | Items name a slot nobody registers |
| `curio items that fit no slot` | An item with a curio capability and no `curios:*` tag |

`/dumpcurios` (section 0) stays the full table; the audit names only what looks wrong.

## 7. Tests

- **r1102b 2026-11-02** (scratch server; verdicts in `perf/runs/r1102b/` HANDOVER.md and the slice judged.md): rerun pending (batch fault) SQ-CSI-01.
- **r1103 2026-11-03** (scratch server; verdicts in `perf/runs/r1103/` FINAL.md and the slice judged.md): PASS SQ-CSI-01.

- [ ] **CS-01:** The Curios screen shows Hands, Eyes, Mouth, Feet and Compass slots on a player in an existing world, no Face slot and no cosmetic head slot.
- [ ] **CS-02:** The Falconry Glove and the Faraday Gloves go in Hands and nowhere else; nothing else is accepted in Hands. The Falconry Glove is drawn on the hand in third person. *2026-12-04 scratch server (r1204, SQ-W4D-05): the recipe, tag, data or server half only passed; the rest needs the game.*
- [ ] **CS-03:** Shift-click a Simple Hats mask, a pair of glasses, a Botania mask and Create goggles: each goes to Eyes; a chalk stick, smoking pipe and lollipop go to Mouth; a second mask goes to Head.
- [x] **CS-04:** `/curios list` shows `hands`, `face` and `feet`. *2026-12-04 scratch server PASSED (r1204, SQ-W4D-05).*
- [ ] **CS-05:** Every slot name on the Curios screen is text (no raw `curios.identifier` key), also in item tooltips ("When over eyes:").
- [ ] **CS-06:** The Cob Pipe goes in Mouth, worn together with a mask in Eyes. *2026-12-04 scratch server (r1204, SQ-W4D-05): the recipe, tag, data or server half only passed; the rest needs the game.*
- [ ] **CS-07:** The Curios screen shows a Feet slot (boots icon, "Feet"); only stepstools go in it; `/curios list` shows `feet` from `creativeengineering`.
- [ ] **CS-08:** Hover a stepstool, a Simple Hats mask, the Falconry Glove and the Cob Pipe: one gold "Slot: ..." line each
  (Feet; Eyes, Head; Hands; Mouth, Head), never two (same check as TT-40).
- [ ] **CS-09 Hover the Cob Pipe:** the slot line reads Mouth, Head. Right click it with an empty Mouth slot: it goes in Mouth.
- [ ] **CS-10:** Wear a Simple Hats mask (hockey mask) in Eyes: drawn on the head in third person; toggle the slot's render
  button off: hidden. A Botania cosmetic mask in Eyes and the Cob Pipe in Mouth are drawn too.
- [ ] **CS-11 (capture):** Curios screen with a sash, spyglass and compass worn: one wood panel left of the inventory, slots 18 px apart, no gap between columns, darkened icons in the empty Mouth, Spyglass and Compass slots.
- [ ] **CS-12 (capture):** Attributes screen: the same wood panel, light text that reads well.
- [ ] **CS-13 (capture):** Worn compass, offhand empty: the whole compass one slot left of the hotbar, the distance above it.
- [ ] **CS-14 (capture):** The same with a shield in the offhand: one more slot left, clear of the offhand box.
- [ ] **CS-15:** A world saved before 2026-12-14 with a mask in Face and a hat in the cosmetic head slot: after joining, the mask is in Eyes (a pipe: in Mouth) and the hat is in the inventory.
- [ ] **CS-16:** Put on a Botania sash: a Quiver, a Spyglass and two more Charm slots open, and its tooltip lists them. Fill them, take the sash off: the items come back to the inventory. Rejoin and die once with the sash on: slot counts stay right.
- [ ] **CS-17:** Shift-click a spyglass with a sash on: Spyglass slot; a second one with the belt slot free: belt slot. The worn spyglass shows at the hip.
- [ ] **CS-18:** Only compasses go in the Compass slot. Walk: the needle and the distance follow spawn. A lodestone compass and, after a death, a recovery compass point at their own target; one with no target shows no distance.
- [ ] **CS-19:** `[curios] compass = false`, restart: no Compass slot and no HUD; the worn compass is in the inventory.
- [ ] **CS-20:** MCA's five rings (engagement, wedding, matchmaker) go in the ring slots.
- [ ] **CS-21:** Die with a Simple Hats hat worn: it is in the corpse, not on the respawned player.
- [ ] **CS-22:** `/dumpcurios` writes its file and says where; it lists every slot type of `/curios list`.
- [ ] **CS-23 (server, SQ-CSI-02):** the log has one `[curios-audit]` summary line per server start and no finding about a `creativeequipment` slot.

## 8. History

- 2026-11-17: Tests renumbered 7 (was 2) to match the writeup layout; History added (plan_rules_fixes.md V-53).
- 2026-12-12: Section 2, quiver slot (temperature #101, CS-180).
- 2026-12-12: Section 3, Curios screen layout without a scroll bar (interface #35).
- 2026-12-14: plan [plan_curios_inventory.md](plan_curios_inventory.md): Face split into Eyes and Mouth, Spyglass and Compass slots, sashes add
  charm slots, cosmetic head slot removed, wood panel drawn in code at an 18 px pitch, compass HUD. `QuiverSlot` became `PackSlots`.
- 2026-12-24: Section 5, one registration function and the slot audit (mod-integration #136); built, not installed.
