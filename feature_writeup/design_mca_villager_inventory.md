<!-- SPDX-License-Identifier: GPL-3.0-only -->
# MCA villager inventory and armor design (2026-12-16)

**Type:** design doc and writeup ([layout.md](todo/layout.md) type d). Approved 2026-12-16 (R85); sessions 1 and 2 built 2026-12-17 (section 7); R109 built 2026-12-18 (row `mob-and-block-tweaks #20`); R110 is decided, its code session follows. Row:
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

- The pack's mob temperature reads the clothes slots, and armor stands in for an empty clothes slot (owner ruling R109, 2026-12-17, D156 revised; the owner confirmed it again 2026-12-17: it was already answered). Armor in the armor slots applies temperature effects like clothing for each piece slot whose clothes slot is empty; a piece of clothing in that slot wins. When the clothes slot is empty and armor is worn, a dimmed copy of the armor piece is drawn in the clothes slot (it never blocks shift-click or placing an item there). The armor slots also give armor stats; other clothing bonuses (powder snow walking in leather boots, freeze immune wearables) count in both slots.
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

## 7. Built (2026-12-17, `mob-and-block-tweaks #11`)

Creative Compat (`villagers/`, `compat/VillagerAccess`, `VillagerClothes`, `client/VillagerInventoryScreen`, `VillagerClothesRender`, mixins
`McaVillagerAccessMixin`, `McaVillagerDropsMixin`) and Creative Atmosphere (`temperature/VillagerOutfit`, `Clothing.worn`, `MobTemperature.dressVillager`).
Decisions D137 to D160 were agent defaults found while building; the owner ruled on them in R106, R109 and R110 (plan section Owner rulings).

| Part | State |
|---|---|
| Access (R22, R85, D114, D140, D141) | server guard at the head of `VillagerCommandHandler.handle` and `InteractionVillagerMessage.receive`: within 8 blocks and, for inventory, armor, job and bed commands, `VillagerAccess.allowed`: family, friend (40 hearts, MCA's value), rank Merchant or higher in the village (everyone starts as Peasant, so Merchant is the first earned rank; all tiers: `mob-and-block-tweaks #20`), creative. A hired mercenary's inventory and work stay open to everyone, its armor and bed buttons follow the rule. Buttons gray out; Change Profession needs the Monarch rank. Before this, MCA ran any command for any villager UUID with no rank or distance check |
| Slots (D143, D144) | four clothing slots saved on the villager (`creativecompat:clothes`, data version 3, synced to players nearby); old clothing in the armor slots is moved once, before the first equipment task. No hand slots: the villager in the screen shows what it holds. A zombie villager keeps the armor in its storage and the clothing; a guard's free armor is gone |
| Armor (R85) | putting on moves the item out of storage, taking off moves it back, with no room it stays on; guards' free armor is marked and never dropped or taken. Worn clothes and armor drop once at death (MCA emptied the equipment slots first and lost worn clothing) |
| Screen (D146, D147, D155, D158, D160) | own menu type opened from MCA's Inventory button: 27 storage, 4 armor, 4 clothes, the villager, its level, the armor setting. Shift-click from the player's inventory: armor items to the armor slot, then the clothing slot, then storage. A second player on an open villager is refused with a hotbar line. Every slot asks `VillagerAccess` again; the menu closes beyond 8 blocks or on death. Worn slots use the inventory's gray armor tile with the empty-armor icons; the Armor and Clothes plaques and the level sit on copies of the Engineers GUIs plaque; tooltips on both plaques and on empty slots; the armor button is 20 px high (the vanilla button draws only 16 of its 20 sprite rows) and the panel is 237 px wide |
| Clothing (D145) | at any level but comfortable, one piece per 10 s, only pieces right for the weather, storage first, then chests, barrels and other containers of the building its bed is in (16 at most, none in homes over 64 blocks); the old piece goes to storage |
| Drawing (D148) | clothes are drawn under armor by swapping them into the client armor list around `LivingEntityRenderer.render`; `HumanoidArmorLayer` sees armor first, so where both exist the armor shows; aprons and vests have their own layer and stay visible |
| Temperature (D156 as revised by R109, D159, D161, D162) | Built 2026-12-18 (row `mob-and-block-tweaks #20`): a filled clothes slot counts; an empty one lets the worn armor piece of that slot count (`Clothing.counted`), and the screen draws that piece faded in the clothes slot (`VillagerInventoryMenu.standIn`, `VillagerInventoryScreen.standIns`; the slot stays empty, so shift-click and placing work as before); sewn insulation and Felsic pieces follow, and dressing for the weather compares with what counts (D162). Powder snow walking (leather boots) and freeze immune wearables count in both rows. The welcome chat line of the new-player grace is gone (D157), the 60 minute grace stays |

**Decided, code to follow (2026-12-17):**

- **R106:** with clothing and armor in one slot the clothing is drawn (replaces D142/D148's "armor"); the villager's armor is drawn while it is under attack;
  armor set to "only when attacked" stays equipped in the armor slot while clothing is worn over it.
- **R109:** revises D156: armor in the armor slots applies temperature effects like clothing. When a villager wears armor and no clothes, a dimmed
  copy of that armor piece is drawn in the clothing slot; it must not block shift-click or placing an item into the slot. D158 is defined in plain
  words (the 18 px armor slot frame of the inventory texture plus its left column and top row, empty-armor icons in both rows, the villager box keeps the chest-texture frame) and waits for the owner's reading.
- **R110:** the labels are evenly spaced, the armor slots form a 2 x 4 grid placed evenly between the labels with clearance, and a gold border in the Engineers GUIs palette is drawn around the villager render.
- Traps: zombie villagers take over the inventory on infection (`setInventory`), clothing goes along; one menu per villager at a time; taking from home chests removes first, then wears,
  and skips a chest a player has open. NBT-summoned villagers skip MCA setup (magenta clothes, age state 0): test rows must give MCA's own looks in the NBT. Notes:
  [agent_notes/mca-villager-inventory.md](agent_notes/mca-villager-inventory.md).

## 7a. 1.4.0 (`mob-and-block-tweaks #21`)

The villager box is a 1 px gold line (36 x 60, centered) instead of the slot-style frame; Title, Armor, Clothes and the level
are 18 px apart; besides the temperature text the figure shows frost or shivering when cold, sweat when warm and flames
when burning. Tests CQ-CMP-101 in [creative_compat.md](creative_compat.md).

## 8. Tests

The tests CMP-70 to CMP-75 (access, armor and drops, the screen, weather clothing, temperature from clothes and stand-in armor, the dimmed stand-in) are defined in
[creative_compat.md](creative_compat.md) section 4 (the CMP- prefix is that writeup's). Server rows PASS (SQ-CMP-70, SQ-CMP-71); the screen is the owner's look CQ-CMP-70
([user_checks.md](testing/user_checks.md)); previews in [renders/villager_inventory](renders/villager_inventory/engineers.png).
