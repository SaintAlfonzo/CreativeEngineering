<!-- SPDX-License-Identifier: GPL-3.0-only -->
# plan_1.3.1: Creative Compat investigation and execution brief

Written 2026-12-01 (plan session, read-only) for [plan_1.3.1.md](../plan_1.3.1.md) section 2 rows E18 to E31
(`creative-compat-publish #36` to `#49`), section 3.2 checks CQ-CMP-*, prompts P6 to P8 (section 3.3c) and section 9
CP-1 to CP-3. Row text lives in `todo.csv` (`python3 tools/todo.py show "creative-compat-publish #NN"`); this brief
holds only causes, fix steps and decisions. Writeups: [creative_compat.md](../creative_compat.md) (prefix `CMP-`,
`SQ-CMP`, `CQ-CMP`), [curios_slots.md](../curios_slots.md) (prefix `CS-`), corpse design
[plan_corpses.md](../old_plans_need_execute/plan_corpses.md).

Jars read (`javap`, nothing decompiled to the repo): Curios 5.1.6.4, Elytra Slot 6.1.2, Customizable Elytra 1.7.4,
Corpse 1.0.17, Corpse Curios Compat 2.2.2, Cosmetic Armor Reworked 1.19.2-v1a, Simple Hats 0.3.2, Lightman's Currency
2.2.1.3g, FTB Library/Teams 1902, L2 Library 1.9.7 (nested in Fruits Delight 0.5.11), Distant Horizons 3.0.2
config, resource pack Engineers GUIs 1.18.2 v.01.0.

Source root below: `development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/` (short: `cc/`).
Build target for every code step: `./gradlew :creativeCompat:build --offline`, then `:creativeCompat:installToMods`.

## 1. Findings per row

### E18 `creative-compat-publish #36` (corpse matches the curios layout; rings) -- clear, cause partly confirmed

- Now: `cc/corpse/CorpseCurios.java:44-84` snapshots every curio at `LivingDropsEvent` HIGHEST and tags the matching
  drop with `{Slot, Index, Cosmetic, Hidden}` at LOW (matched by `ItemStack.matches`). Transfer Items:
  `cc/mixin/CorpseTransferMessageMixin.java:21-27` calls `CorpseCurios.returnToSlots` (`CorpseCurios.java:87-103`),
  which puts a tagged curio back only when its exact slot index is empty; the rest are left to Corpse Curios Compat,
  whose `CorpseContainerMixin.tryTransferToCurios` puts a copy into the first empty slot of any matching type; what is
  left goes to the inventory.
- Confirmed cause of "dumped back into inventory": a click or shift-click on a curio section slot goes to the main
  inventory, never to a curio slot: `cc/mixin/CorpseContainerBaseMixin.java:29-47` (`moveItemStackTo(moving, start,
  start + 36, true)`).
- "Only 1 ring lands": not confirmed statically. Candidates, in order: (a) the respawned player has fewer `ring` slots
  than at death (slot-count modifiers from worn items are gone), so `returnToSlots` skips index >= size and the second
  ring falls through to the inventory; (b) the drop no longer `matches` the snapshot (NBT changed between HIGHEST and
  LOW), so the ring is untagged and stays in Additional Items. (b) shows as a ring without a curio panel slot.
- "Rings sometimes duplicate": not confirmed. Corpse Curios Compat copies (`setStackInSlot(i, stack.copy())`) and clears
  the source only when it returns true; the clear works on `Death.getAdditionalItems()` and corpse slots, not on Compat's
  section `View` (`cc/corpse/CorpseSections.java:239-300`), which reads the same list by identity. Suspect paths to log:
  a section-slot take in the same tick as Transfer Items, and a stale client copy after `returnToSlots`.
- Fix (step B2): (1) `CorpseContainerBaseMixin` quick-move of a curio section slot -> its own slot (`Slot`, `Index`,
  `Cosmetic`), then any empty valid slot of that type, then Additional Items stays (never the main inventory unless no
  curio slot fits); plain click-take unchanged. (2) `returnToSlots`: when the index is gone or taken, try the next empty
  slot of the same type before handing over. (3) Debug log (config `[corpses] debugCurios`, off) of snapshot, tag and
  return per stack, to settle candidates (a)/(b) and the duplicate on the first in-game run. Files: `CorpseCurios.java`,
  `CorpseContainerBaseMixin.java`, `CompatConfig.java` (`[corpses]`).
- Tests: CQ-CMP-15, -19 (existing). New SQ-CMP-46 (headless: two identical rings at index 0 and 1 tag both; return
  fills both), CQ-CMP-43 (shift-click a ring on the corpse screen: own ring slot; two rings, then Transfer Items: both in
  ring slots, no copy in the inventory).
- Changelog: yes (fix, past tense) in the plan bullet.

### E19 `creative-compat-publish #37` (head curio kept after death) -- clear, cause confirmed, config only

- Cause: `config/simplehats-common.toml:4` `keepHatOnDeath = true` (Simple Hats default; `HatItem` answers the Curios
  drop rule with keep). Not Compat code.
- Fix (step B1): set `keepHatOnDeath = false`; copy to `configs_edited/root_config/config/simplehats-common.toml`. The hat
  then drops, is tagged by `CorpseCurios` and returns by E18's path.
- Tests: CQ-CMP-15 covers it; add a line to CQ-CMP-43 (a Simple Hats hat in the Head curio slot goes to the corpse).
- Changelog: yes (fix).

### E20 `creative-compat-publish #38` (elytra pops off the back slot on reload) -- clear, cause probable

- Curios re-validates every stored curio on load: `CurioInventoryWrapper.readTag` -> `lambda$readTag$6` calls
  `canEquip(slotContext, stack)` and sends a refused stack to `loseInvalidStack` -> `handleInvalidStacks` ->
  `ItemHandlerHelper.giveItemToPlayer` (the "pop").
- Both elytra curios refuse when an elytra is already equipped: Elytra Slot `ElytraSlotCommonMod.canEquip` = chest not
  elytra and `!isEquipped(entity)` (`findFirstCurio`); Customizable Elytra `CustomizableElytraCurio.canEquip` =
  chest not elytra and `findEquippedCurio(...)` empty. On a reload the handler can already hold the same elytra, so the
  item refuses itself. Premise check in the build: reproduce on a throwaway client (log line from `loseInvalidStack`).
- Fix (step B3): new client+server mixins `cc/mixin/ElytraSlotCanEquipMixin` (target
  `com.illusivesoulworks.elytraslot.common.CurioElytra#canEquip`) and `cc/mixin/CustomizableElytraCanEquipMixin`
  (target `CustomizableElytraCurio#canEquip`), remap = false: ignore an equipped elytra that sits in the very slot the
  context names (`slotContext.identifier()`, `index()`). Gate both in `cc/compat/CompatMixinPlugin.java` (mod ids
  `elytraslot`, `customizableelytra`, version ranges as for Simple Hats at line 242); add to `creativecompat.mixins.json`.
- Tests: new CQ-CMP-44 (elytra and a Customizable Elytra in the back slot, save and quit, rejoin, still worn, none in
  the inventory). Server half SQ-CMP-47 (mixins applied, `/curios` slot keeps the elytra after `/kick` and rejoin of a
  bot, if the bot harness supports it).
- Changelog: yes (fix).

### E21 `creative-compat-publish #39` (back-slot elytra ignores the visibility button) -- clear, cause confirmed

- Elytra Slot honors the Curios render toggle (`ForgeElytraPlatform.processSlots` passes `getRenders().get(i)`;
  `lambda$getElytraRender$0` skips when false). Customizable Elytra does not: `ElytraInventoryUtil.getCurioElytra`
  (`findFirstCurio(entity, item)`) feeds `CustomizableElytraLayer` and `CapeLayerMixin` without the render flag.
- Fix (step B3): client mixin `cc/mixin/CustomizableElytraRenderToggleMixin` on `ElytraInventoryUtil#getCurioElytra`
  (remap = false): return empty when the found `SlotResult.slotContext()` slot has its render flag off (read
  `getRenders()` of that stacks handler). Only the render path calls it (flight goes through the curio tick), checked by
  grep of callers in the build.
- Tests: new CQ-CMP-45 (vanilla and Customizable Elytra in the back slot, eye button off: no wings in third person;
  on: wings). CQ-CMP-21, -22, -26 unchanged (the corpse reads `Hidden`).
- Changelog: yes (fix).

### E22 `creative-compat-publish #40` (face and hands slots: render and names) -- premise, two readings left

- Premise result: the slots are Creative Equipment's, not Compat's. `development/creativeEquipment/.../compat/CuriosSlots.java:20-26`
  registers `hands` (Curios preset: icon `curios:slot/empty_hands_slot`, lang `curios.identifier.hands` "Hands" in the
  Curios jar), `face` (icon `minecraft:item/empty_armor_slot_helmet`) and `feet`. Names `curios.identifier.face` /
  `.feet` live only in the pack folder `kubejs/assets/creativeengineering/lang/en_us.json:2-3`, not in any jar.
  Item tags: Compat `kubejs/data/creativecompat/kubejs/tags/curiostags.js` (Falconry Glove, Simple Hats rows), pack
  `kubejs/server_scripts/tags/curiostags.js` (Botania masks). Drawing on the player: only Simple Hats face items
  (`cc/mixin/SimpleHatsFaceSlotMixin`), Botania masks and the Cob Pipe have renderers; the Falconry Glove has none.
- Readings: (1) the worn items are not drawn on the player (glove in Hands, some face items) and the "Slot:" line shows a
  raw key where the pack lang is missing; (2) the slot background icons in the Curios screen are missing. See decision
  D4. Either way the lang keys should move into the Equipment jar (`assets/creativeequipment/lang/en_us.json`).
- Fix (step B4, after D4): lang keys into Creative Equipment (its own build target `:creativeEquipment:`); for reading 1
  a Compat client curio renderer for the Falconry Glove (draws the item model on the arm, no new texture) and a
  check of each `curios:face` item for a renderer.
- Tests: CS-01, CS-05, CS-10 (existing); new CS-11 (Falconry Glove drawn in Hands, toggle hides it).
- Changelog: yes (fix).

### E23 `creative-compat-publish #41` (ring audit) -- clear

- Now `curios:ring` (dump `kubejs/exported/tags/item_tags.json`, 2026-12-01) holds 15 Botania rings and
  `minecraft:air`. Ring-named items outside it: `mca:engagement_ring`, `mca:engagement_ring_rg`, `mca:wedding_ring`,
  `mca:wedding_ring_rg`, `mca:matchmakers_ring` (and `botania:flame_ring`, which is not a curio in Botania 1.19.2;
  `ae2:quantum_ring`, `pneumaticcraft:ring`, `quark:glow_shroom_ring` are not jewelry).
- Fix (step B4): add the MCA rings to `curios:ring` in Compat's `kubejs/data/creativecompat/kubejs/tags/curiostags.js`
  via `global.tags` and `global.item` keys (add the keys to Creative Common's `item_dict.js` if missing: that needs a
  `:creativeCommon:` rebuild). Decision D6 on which MCA rings. Record the audit list in curios_slots.md 0.
- Tests: new SQ-CS-10 (each tagged ring reports `curios:ring`; `/curios` equip of an MCA ring succeeds).
- Changelog: yes.

### E24 `creative-compat-publish #42` (Curios columns grow leftward) -- clear, largest client change

- Now: Curios 5.1.6.4 `CuriosScreen` draws one column with a scroll bar (`needsScrollBars`, `CPacketScroll`); the menu
  `CuriosContainer` holds only the visible rows and swaps them on scroll (server side). Compat has no Curios screen code.
- Fix (step B5): mixins on `CuriosContainer` (lay out all slots in columns of N rows, column k at x = -18*(k+1) from the
  panel's right edge, filled right to left so the rightmost column is always full; no scroll) and `CuriosScreen`
  (`m_7286_` panel background per column, scroll bar off, render-toggle buttons per slot). Reuse the leftward layout
  rule already in `cc/corpse/CorpseSections.java:52-63,396-399` (`COLUMN`, `COLUMN_STEP`). Decision D7 (rows per column).
- Preview (D7 option 1, 8 rows, 11 slots):

```
      col2  col1  col0 | inventory
            [ ]   [ ]  |  +-------------+
            [ ]   [ ]  |  | armor  body |
            [ ]   [ ]  |  |             |
                  [ ]  |
                  [ ]  |  ...
                  [ ]  |
                  [ ]  |
                  [ ]  |
```

- Tests: new CQ-CS-02 (12 curio slots: two columns, right one full, no scroll bar; every slot accepts its items).
- Changelog: yes.

### E25 `creative-compat-publish #43` (armor to cosmetic armor while its window is open) -- open (P6, D1)

- Now: `lain.mods.cos.impl.inventory.ContainerCosArmor` quick-move sends armor to the real armor slots.
- Fix (step B5, after D1): mixin on `ContainerCosArmor#m_7648_` (quickMoveStack) HEAD: an armor item shift-clicked
  from the player inventory goes to the empty cosmetic slot of its type first. Gate on `cosmeticarmorreworked`.
- Tests: new CQ-CMP-46.
- Changelog: yes.

### E26 `creative-compat-publish #44` (engineer's GUI on Curios, Cosmetic Armor, Attributes) -- open (P7, D2)

- Premise result: "engineers gui" is the resource pack `resourcepacks/Engineers_GUIs_1.18.2_v.01.0.zip` (enabled in
  options.txt; credited in [pack_art.md](../project_pages/pack_art.md)), which restyles vanilla `inventory.png` but has
  no texture for these screens. Textures to cover: `curios:textures/gui/inventory.png` (side panel only: the main area
  already uses the vanilla `inventory.png`, `CuriosScreen.m_7286_` reads `f_97725_`),
  `cosmeticarmorreworked:textures/gui/cosarmorinventory.png` (full screen), `l2library:textures/gui/empty.png` (256x256
  plain panel of the Attributes tab).
- This is texture work: only human art or the owner's tools on a source and palette the owner picks (CLAUDE.md). No
  code. Shipped in the pack's resource layer (not the Compat jar), each with a `sources.csv` row and
  `python3 tools/texture_provenance.py --write`.
- Tests: new CQ-CMP-47 (shots of the three screens beside the vanilla inventory; user_checks.md line).
- Changelog: yes.

#### E26 built and approved design (owner, 2026-12-05)

Route changed from palette swap to copying the Engineer's pieces with the owner's tools (`scale_tex.py --crop`,
`combine_tex.py --offset`, rotate from `texturetools/core/edit.py`); no pixel is hand-drawn. Previews:
[cosmetic_armor_preview.png](../creative_compat_gui/cosmetic_armor_preview.png),
[curios_columns_preview.png](../creative_compat_gui/curios_columns_preview.png).

- **Cosmetic Armor:** `kubejs/assets/cosmeticarmorreworked/textures/gui/cosarmorinventory.png` is the
  Engineer's 176x166 inventory panel over the sheet, plus a rotated copy of its 4-slot armor column at 96,60 (the mod's
  cosmetic slots already sit at 98,62, so no code change). The shirt and toggle button icons are unchanged (owner:
  they look good).
- **Curios sheet (interim):** `kubejs/assets/curios/textures/gui/inventory.png` redrawn in the
  Engineer's wood (JEI `gui_background.png` nine-slice, 4 px corners, 16 px edge and center tiles) with gold-framed slot
  columns (the 20x74 armor column crop). It is the single-column design; the multi-column rule below supersedes its
  slot offsets (slots there are 2 px left of the mod's slot positions and need the layout code).
- **Curios multi-column widget (approved, code open, belongs to #42):** columns of 8 slots, rightmost always full, the
  leftmost may hold 4 (1.5 and 2.5 column cases); column pitch 18 px, so only a 2 px gold divider separates slots
  (draw the rightmost column first, left columns over it); 3 px of wood between a slot frame and the widget border on
  both sides; panel width 10 + 18 per column, 158 high at 8 rows; the widget's top edge level with the inventory panel's
  top and 1 px left of the inventory panel's left edge. The panel must be drawn at that width (nine-slice of the JEI
  background) by the Curios screen mixin of #42; the sheet pieces alone cannot do it.
- **Attributes screen:** the L2 Library tab has no panel texture (its only GUI file is a blank `empty.png`; tab icons
  come from the creative tabs sheet the Engineer's pack already restyles); Engineer's borders there need a screen mixin,
  open.
- Build scripts: `textureswapper/packart/engineers_gui/`. `sources.csv` rows added (status confirm until the owner
  checks them in game).

### E27 `creative-compat-publish #45` (remove Team Manager and notifications buttons) -- clear, premise corrected

- Premise: not FTB. The two buttons are Lightman's Currency `client/gui/widget/button/inventory/TeamManagerButton` and
  `NotificationButton` ("Open Team Manager", "Open Notifications"); `config/lightmanscurrency-client.lcconfig:42-47`
  only moves them (`button=152,3`, `buttonCreative=171,3`), no switch. (FTB sidebar buttons are separate:
  `config/sidebar_buttons.json`, "My Team" is FTB Teams; not named by the owner.)
- Fix (step B5): new client class `cc/compat/InventoryButtons.java`, `ScreenEvent.Init.Post` on `InventoryScreen` and
  `CreativeModeInventoryScreen`: remove widgets of those two classes (by class name, no compile dependency); config
  `[inventory_buttons] hideLightmansTeamAndNotifications = true`. Notifications still post in chat
  (`notificationsInChat=true`). Decision D5 on reaching the Team Manager afterwards.
- Tests: new CQ-CMP-48 (survival and creative inventory: no LC buttons; wallet button stays).
- Changelog: yes.

### E28 `creative-compat-publish #46` (Cosmetic Armor and Curios buttons toggle) -- clear

- Now: Curios adds `CuriosButton` to the inventory screens only; Cosmetic Armor adds `GuiCosArmorButton` to the
  inventory screens; neither appears on the other's screen (`CuriosScreen`, `GuiCosArmorInventory`).
- Fix (step B5, same class as E27): on `CuriosScreen` add a Cosmetic Armor button that sends
  `PacketOpenCosArmorInventory`; on `GuiCosArmorInventory` add a Curios button that sends `CPacketOpenCurios`; each at
  the position its own mod uses on the inventory screen (cos `CosArmorGuiButton_Left/Top` 65/67; Curios
  `buttonCorner` TOP_LEFT). Packets sent through each mod's own network channel (reflection-free: compile-only deps
  already used for Curios; add Cosmetic Armor as compileOnly).

```
 Curios screen                     Cosmetic Armor screen
 +--------------------+            +--------------------+
 | [C] [cos]          |  [cos] ->  | [C] [cos]          |
 |  curios | player   |  <- [C]    |  cosmetic | player |
```

- Tests: new CQ-CMP-49 (each button on the other screen opens it; Escape closes; held item not lost).
- Changelog: yes.

### E29 `creative-compat-publish #47` (Attributes screen) -- premise answered, one reading

- Premise result: the Attributes tab is L2 Library 1.9.7 (`dev.xkmc.l2library.base.tabs.contents.AttributeScreen`),
  nested in Fruits Delight; tab config `config/l2library-client.toml` (`showTabs = true`). `getAttributeDetail` always
  adds base, addition, multiply-base and multiply-total lines (the "already in detail mode"); `Screen.hasShiftDown()`
  only adds one line per modifier, so with no modifiers shift adds nothing and only the "Press Shift to show details"
  line goes away (lang `menu.tabs.attribute.detail`).
- Fix (step B6): client mixin `cc/mixin/L2AttributeDetailMixin` on `AttributeScreen#getAttributeDetail` (remap = false)
  RETURN: without shift, return name + a one-line description (`creativecompat.attribute.desc.<namespace>.<path>`,
  falls back to none) + the shift hint; with shift, return the current full list. Descriptions in
  `src/main/resources/assets/creativecompat/lang/en_us.json` (drafted by the agent, owner review D8). Gate on
  `l2library` loaded (it is nested: gate by class presence, as other optional mixins).

```
 hover (no shift)                hover (shift)
 Armor Toughness                 Armor Toughness
 Lowers damage from big hits.    Base value: 0
 Hold Shift for details          Addition: +2
                                 Multiply Base: +0%  Multiply total: x1
                                 +2 Diamond Chestplate
```

- Tests: new CQ-CMP-50.
- Changelog: yes.

### E30 `creative-compat-publish #48` (empty corpses attackable) -- clear

- Now: decay is time based (`cc/corpse/CorpseDecay.java:54-70`, emptied time kept in
  `cc/mixin/CorpseDecayMixin.java:53,134-139`); only "Ancient Remains" are breakable (`CorpseState.java:8`, Creative
  Loot `corpses #7`). An empty player corpse cannot be hit.
- Fix (step B2): `CorpseDecayMixin` inject on `hurt` (`m_6469_`) and `isPickable`/`isAttackable` as needed: a player
  attack on an empty corpse moves stage PLAYER -> SKELETON (or WITHERED in Nether rules), the next attack removes it
  (bone drop per D9). Uses the existing stage setter so the client sync byte updates; never on a corpse with items.
- Tests: new SQ-CMP-48 (headless: empty corpse, two `hurt` calls -> skeleton then removed; non-empty corpse unchanged),
  CQ-CMP-51 (look). CQ-CMP-14, -20 unchanged.
- Changelog: yes.

### E31 `creative-compat-publish #49` (Nether fog) -- conflict + premise (P8, D3)

- Premise result (why no fog without portals): `config/DistantHorizons.toml:707` `enableVanillaFog = false` turns off
  the vanilla near fog in every dimension; Distant Horizons' far fog only covers LODs and starts at `farFogStart 0.4`
  of the Nether LOD radius (`cc/compat/DhDimensions.java:18` `NETHER_LOD_RADIUS = 32`, applied by
  `cc/compat/DhDimensionView.java`), about 13 chunks, beyond the vanilla render distance (8 in options.txt). So
  nothing fogs the first 8 to 13 chunks. Portal fog (`cc/portals/PortalFog.java`, `[immersive_portals.fog]`) only acts
  while Immersive Portals draws through a portal.
- Conflict: `creative-compat-publish #26` (owner, 2026-11-28) removed the one-color fog for vanilla per-biome color.
  The new note asks an own palette that differs from vanilla (vanilla warped is purple, soul sand valley teal, basalt
  gray). P8 is still the question; ask it with this premise result.
- Fix (step B7, after D3): new client `cc/portals/NetherFog.java`: `ViewportEvent.RenderFog` (distance: start 6 chunks,
  end 12, config) and `ViewportEvent.ComputeFogColor` (per-biome color from config, blended at biome edges as vanilla
  does) in the Nether only; vanilla fog must be re-enabled there despite DH's switch (premise in build: whether DH
  cancels the event or the shader values; else a mixin after DH's). `DhDimensions.NETHER_LOD_RADIUS` -> config cap 12.
  Linear shader fog only: "soft exponential" maps to DH's `EXPONENTIAL_SQUARED` far fog on LODs; near terrain fog is
  linear (vanilla and Rubidium shaders). Config section name: not `[nether_fog]` (SQ-CMP-40 asserts its absence) unless
  that test is rewritten in the same step.
- Tests: CQ-CMP-41 and SQ-CMP-40 rewritten (they assert vanilla colors and no fog section). New CQ-CMP-52 (each of the
  5 biomes without a portal: clear to 6 chunks, opaque by 12, owner color).
- Changelog: yes.

## 2. Section 3.2 checks touched

| Check | Rows that change its result |
|---|---|
| CQ-CMP-14, -20 | E30 (new attack stage path; same stages), E19 (hat now on the corpse) |
| CQ-CMP-15, -19 | E18 (own-slot return, no inventory dump), E19, E23 (MCA rings now curios) |
| CQ-CMP-18 | E18 only if the curio panel layout changes (not planned) |
| CQ-CMP-21, -22 | E20 (elytra stays worn, so it reaches the corpse), E21 (render flag; corpse already uses `Hidden`) |
| CQ-CMP-26 | E21 (Customizable Elytra render path) |
| CQ-CMP-41 | E31 (rewrite: colors and distances) |

## 3. Section 9 decisions

- Decision CP-1 (`corpses #3`): no Compat code; keep pinned on `loot/tables #1`. E30 does not touch ancient corpses.
- Decision CP-2 (`gameplay/tnt-and-portal #38`, `tooling/scratch-1115-follow-ups #2`): keep pinned (owner, 2026-11-29). E31
  changes fog only, not Immersive Portals drawing; no link.
- Decision CP-3 (`creative-compat-publish #35`): checked. Pack `config/creativecompat-common.toml:173` and its configs_edited copy
  `fov = 0.25`, jar default `cc/CompatConfig.java:310` 0.25. Fix in step B1: both to 0.125. `cc/MovedKeys.java:66-73`
  carries Raspberry Pie's value only when `[fleet_footed]` is absent, so the shipped section wins. Test CQ-RPI-94.

## 4. Build steps (one Compat code session, in order)

Every code step edits `cc/CompatConfig.java`, `cc/compat/CompatMixinPlugin.java` and `creativecompat.mixins.json`, so
they run one after another, never in parallel. Build and install once per step or once at the end (one jar).

| Step | Rows | Files | Waits on |
|---|---|---|---|
| B1 | E19, E4/CP-3 | simplehats-common.toml, creativecompat-common.toml (+ configs_edited copies), CompatConfig fov default | none |
| B2 | E18, E30 | CorpseCurios, CorpseContainerBaseMixin, CorpseDecayMixin, CompatConfig `[corpses]` | D9 |
| B3 | E20, E21 | 3 new elytra mixins, CompatMixinPlugin, mixins.json | none |
| B4 | E23, E22 | Compat curiostags.js, item_dict keys (Common rebuild), Equipment lang (+ glove renderer) | D4, D6 |
| B5 | E27, E28, E25, E24 | new InventoryButtons, ContainerCosArmor mixin, Curios container/screen mixins, build.gradle compileOnly | D1, D5, D7 |
| B6 | E29 | L2AttributeDetailMixin, Compat lang | D8 (text review can follow the build) |
| B7 | E31 | NetherFog, DhDimensions, CompatConfig, CQ-CMP-41/SQ-CMP-40 rewrite | D3 |
| T1 | E26 | resource textures, sources.csv, texture_provenance | D2 |

Docs at plan milestone: creative_compat.md 4 (new CQ/SQ-CMP ids), curios_slots.md (audit list, CS-11, CQ-CS-02,
SQ-CS-10), user_checks.md for the UI checks (CQ-CMP-46 to -50, CQ-CS-02). New ids are drafts: check the next free
number before adding (CQ-CMP from 43, SQ-CMP from 46, CS from 11, SQ-CS from 10, CQ-CS from 02).

## 5. Decisions (recommended option first)

| Id | Row | Question | Options |
|---|---|---|---|
| D1 (P6) | E25 | Which "auto fill" behavior? | Shift-click armor goes to the cosmetic slot while the Cosmetic Armor screen is open (recommended); worn armor copied into empty cosmetic slots when the screen opens |
| D2 (P7) | E26 | Texture route for the three screens | Owner names source and palette, agent runs `palette_swap.py` on each mod texture with the Engineers GUIs `inventory.png` as palette, previews first (recommended); owner supplies finished textures; drop the row |
| D3 (P8) | E31 | Own palette replaces the 2026-11-28 vanilla-color ruling? | Owner palette, Nether only, same colors through portals, fog from 6 chunks, opaque and LOD cap at 12 (recommended, as written); vanilla biome colors with only the distance change |
| D4 | E22 | What is "not rendered"? | Worn items not drawn on the player (glove) plus raw slot names: renderer + lang into the Equipment jar (recommended); missing slot icons in the Curios screen; both |
| D5 | E27 | Team Manager access after the button goes | Remove from both inventories; the build lists any other Team Manager entry point (command, keybind, terminal) and, if none, adds a key-bound opener (recommended); also move the two buttons onto the Curios screen; keep them in creative only |
| D6 | E23 | Which MCA rings become curios? | All five (recommended); engagement and wedding rings only (matchmaker's ring is a tool) |
| D7 | E24 | Rows per Curios column | 8, the inventory height (recommended); fit to the screen height |
| D8 | E29 | Attribute descriptions | Agent drafts one line per attribute shown, owner reviews before release (recommended); owner writes them |
| D9 | E30 | What breaks an empty corpse and what it drops | Two hits (skeleton, then gone), no drop (recommended); two hits, 1 to 3 bones as Ancient Remains; skeleton by hit, then time |
