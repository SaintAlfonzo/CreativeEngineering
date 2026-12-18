<!-- SPDX-License-Identifier: GPL-3.0-only -->
# MCA villager inventory and armor design (2026-12-16)

**Type:** design doc ([layout.md](todo/layout.md) type d). Waits for the owner's approval; no code before it. Row:
`mob-and-block-tweaks #11`. Plan: [plan_scratchpad_1214.md](plan_scratchpad_1214.md), rulings R10, R12, R22.
`temperature #124` (the armor overwrite bug) is fixed first. Clothing textures are a separate matter:
[design_mca_clothes.md](design_mca_clothes.md).

## 1. Goal

People a villager trusts can open its inventory and see and change what it wears. Villagers have clothing and armor slots
like players. They dress for the weather from what they own, and armor is worn over it.

## 2. What exists today (Minecraft Comes Alive 7.5.20, read from the decompiled jar; nothing was run)

| Part | Behavior |
|---|---|
| Inventory | 27 slots, opened as a plain chest. Worn armor is not shown |
| Who sees the button | Inventory: family, or anyone for a hired mercenary. Armor, go home, set home and set workplace: everyone. Change profession: the village's Monarch |
| Who may use it | The limits only hide buttons. The server runs any command it is sent, without checking |
| Armor, "always" or "under attack" | One switch per villager. Turning armor on copies the best armor from the inventory into the slot and leaves it in the inventory as well |
| Armor off | All four armor slots are emptied, whatever was in them |
| Guards and archers | Wear fallback armor made from nothing |
| Pack clothing | Put straight into the armor slots at spawn, not into the inventory, so the armor task erases it (`temperature #124`) |
| Choosing armor | Only by defense points; temperature plays no part |

## 3. Constraints

- The pack's mob temperature reads the clothing slots only (owner, 2026-12-17, D156 replaces D142): the armor slots give armor stats and no temperature; other clothing bonuses (powder snow walking in leather boots, freeze immune wearables) count in both slots.
- Two armor pieces in one slot would be drawn inside each other. Where both exist only the armor is drawn. Aprons, vests
  and the chiton have their own shape and stay visible.
- Cosmetic Armor works for players only, so villagers need their own four slots.
- Old villagers must keep every item: what sits in an armor slot and counts as clothing moves to the clothing slot.
- MCA stays optional for the pack's code. Screens use vanilla container art.

## 4. Design

| Part | How it works |
|---|---|
| Slots | 27 storage, 4 clothing, 4 armor, 2 hands. Clothing is saved on the villager and sent to players nearby |
| Screen | Opened with MCA's own inventory button. Shows the villager, its temperature level, all slots and the armor setting |
| Access (R22) | Family, friends, the village's owner, creative players. Checked on the server for the inventory, armor, job and bed commands. Everyone else does not see the buttons |
| Armor | Putting on moves the item out of storage; taking off moves it back. With no room it stays on. Guards' fallback armor cannot be taken or dropped |
| Armor setting | "Always" and "only under attack" stay as they are |
| Clothing | When too cold or too warm, the villager puts on a better fitting piece from its storage, one slot at a time, and puts the old one back. Same clothing families as players (R12). Clothes a player put on by hand stay until they make the villager uncomfortable |
| Death | Storage, clothing and real armor drop once each |

## 5. Build steps and decision log

`mob-and-block-tweaks #11`: 1. server-side access check, 2. slots and moving old clothing, 3. armor moves instead of
copies, 4. screen, 5. drawing, 6. automatic clothing.

| # | Decision | By | Date |
|---|---|---|---|
| R10 | The armor overwrite is a bug of its own, ahead of this rework | owner | 2026-12-14 |
| R22 | Inventory open to family, friends, the village-player owner and creative players; armor, job and bed commands limited to the same | owner | 2026-12-15 |

## 6. Owner questions

Full options: [plan_scratchpad_1214_decisions.md](plan_scratchpad_1214_decisions.md).

| # | Question | Recommended |
|---|---|---|
| D83 | Take any item, or only put in and swap? | Any item |
| D84 | Clothing slots? | Four, like cosmetic armor |
| D85 | Where do villagers get clothing from? | Only their own inventory |
| D86 | Who is a friend, and who owns a village? | 40 hearts (MCA's friend setting); the Monarch rank |
