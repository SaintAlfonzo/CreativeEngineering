# Step 5 results: Raspberry Pie (2026-12-28)

Built, not installed, nothing run in game. Audit: [audit_E.md](../cooking_1_4_0/audit_E.md), Raspberry Pie sections. File list:
[step5_files.csv](step5_files.csv). Short path: RP = `development/solRaspberryPie/src/main/java/com/SaintAlfonzo/solraspberrypie/`.
No texture, no new dependency; the jar still stands alone (Apple Pie needed, Carrot Edition optional).

## 1. What was done

| Row (raspberry-pie-publish) | State | Main file |
|---|---|---|
| #40 ladder icons (B58) | built | `RP/client/LadderCells.java`, `DietLogPages.java` |
| #41 standalone ladder | built | `development/solRaspberryPie/src/main/resources/solraspberrypie/default_ladder.json` |
| #42 summed losses, #44 their source | built | `RP/logic/SlotActions.java` |
| #45 no loss line dropped | built | `RP/client/EffectScreen.java` |
| #48 sorts for foods not eaten yet | built | `RP/mixin/client/CarrotBookScreenMixin.java`, `RpConfig.java` |
| #50 Liquid Diet Log as a book | built | `RP/client/LiquidDietLogScreen.java`, `DrinkPages.java` |
| #51 widget in the creative inventory, EffectFilter fix | built; look open | `RP/client/InventoryWidget.java`, `EffectFilter.java` |
| #46, #52, #54 | not touched, as told | - |

## 2. Defaults taken

- #40: 4 icons on one point are 2 by 2. From 7 on, the sixth cell shows "+N" and its hover lists the rest.
- #42: hearts first, then stats, then permanent buffs and slots in ladder order, then slot effects.
- #45: columns share the panel width by how many are used (1 to 3). Beyond 3 columns the last cell shows "+N".
- #48: the button sorts the list of the open page. Icons: bookshelf, name tag, bread, enchanted golden apple.
- #50: 8 columns need the Diet Log's extra width (`[dietLog] extraWidth`); at 0 the paper holds 6. Without drink type tags the
  counts per type are hidden. All potions are one entry, "Any Potion".
- #51: on the creative screen's other tabs no widget draws, so every effect shows in the vanilla list there.

## 3. Player-visible changes, old -> new

- Diet Log ladder: 4 or more rewards on one point stand in a block (was: one tall column).
- Confirm panel: lost hearts and each stat are one line (was: one line per step); effects name their slot or "permanent buff";
  long lists use up to 3 columns (was: cut off).
- Food Dictionary: the foods not eaten yet can be sorted by mod, name, easiest, hardest and the other modes (was: only the eaten ones).
- Liquid Diet Log: book with an overview, tasted drinks and drinks not tasted yet (was: one flat grid).
- Creative inventory: diet effects show there (was: hidden and no widget).
- Standalone only: unlocks Jump Boost I 8.8 -> 1, Luck I 12.8 -> 3.5, Night Vision 17.1 -> 5, Water Breathing 21.5 -> 5,
  Regeneration 5 -> 10; permanent Speed I 1 -> 8.8, Haste I 3.5 -> 12.8, Strength I 5 -> 17.1, Regeneration I 10 -> 21.5.
  The pack's own ladder is unchanged.

## 4. Test lines

| Row | Setup | Action | Expected | Look |
|---|---|---|---|---|
| #40 (RPI-40) | test ladder with 3, 4, 5 and 8 rungs on single points (the pack ladder has at most 3 on one, the standalone 4) | open the Diet Log's ladder page, hover each icon | column of 3; 2 by 2; 2 wide, bottom rows full; 6 cells with "+3" whose hover lists 3 | client |
| #40 | same, rungs on the first and last point | look at both ends | the block stays on the paper | client |
| #41 | only Raspberry Pie and Apple Pie, new world | read the ladder | first unlock at 1; no permanent buff before 8.8 | server |
| #41 | world with an edited `ladder.json` | load it | the edited file stays | server |
| #42, #44 | 3 slots filled, near a threshold | open the change and the drop panel for slot 1 | one hearts line, one line per stat; "(this slot)" for slot 1, "(slot 2)", "(slot 3)" for the others, "(permanent buff)" | client |
| #45 | ladder that loses 15 or more lines | open the drop panel, hover a cut line | columns, no line under the buttons, full text on hover | client |
| #48 | Food Dictionary | open a page of foods not eaten, press the sort button through all modes | icon, tooltip and order change, the page stays; eaten pages keep their own sort | client |
| #50 | a few drinks tasted, one a potion | open the Liquid Diet Log, turn pages by arrow and wheel | overview "N of M", last drink, counts per type; tasted, latest first; then the rest; "Any Potion" | client |
| #50 | `extraWidth = 0`; also a GUI scale with little height | open it | 6 columns, nothing over the edge | client |
| #51 | pack, creative mode; standalone, creative mode | open the inventory with diet effects active | widget beside it on the inventory tab; it can be moved and does not cover the tabs | client |
| #51 | standalone, creative mode | switch to another tab | every effect in the vanilla list, no widget | client |

## 5. Checks

- `tools/test_rp_ladder.sh`: 75 checks pass, 16 of them new (icon cells, loss lines, drink pages, sort modes, ladder order) and 2 updated for the new ladder.
- `:solRaspberryPie:build` passes.
- Not verified: every screen (nothing was drawn), the mixins in a running game, the widget's stored position on the creative screen.
- Known limits: a widget moved above or below the inventory can cover creative tabs. The Curios screen still hides diet effects, as before.
