<!-- SPDX-License-Identifier: GPL-3.0-only -->
# MCA villager inventory screen, clothes slots and temperature

Mechanics and gotchas for `mob-and-block-tweaks #11`. Design and rules: [design_mca_villager_inventory.md](../design_mca_villager_inventory.md).
Code: Creative Compat `villagers/`, `compat/VillagerAccess`, `compat/VillagerClothes`, `client/VillagerInventoryScreen`,
`client/VillagerClothesRender`; Creative Atmosphere `temperature/VillagerOutfit`.

**MCA 7.5.20 facts that shaped it**
- `InteractionVillagerMessage.receive` runs any command for any villager UUID in the level: no rank, no distance check. The access guard
  sits at the head of `VillagerCommandHandler.handle` and of `receive`; hiding buttons alone protects nothing.
- `EquipmentTask` puts the same stack in the armor slot and leaves it in storage (a copy, not a move); armor off empties all four armor slots
  whatever was in them; `VillagerEntityMCA.die` empties the equipment slots before the drops, so worn clothing was lost.
- Every newcomer is a Peasant (`peasant.json` asks reputation 0); Merchant is the first earned rank, so it is the trust threshold (D114). All
  tiers: [mca-village-ranks](mca-village-ranks.md).
- A villager summoned with NBT skips MCA setup (magenta clothes, age state 0): scratch rows must put MCA's own looks in the NBT, and the
  villager needs NoAI or it walks off before the check.

**Slots and temperature**
- Clothing lives in four slots saved under `creativecompat:clothes` (data version 3), synced to nearby players; old clothing in the armor slots
  is converted once, before the first equipment task. Zombie villagers take the inventory over on infection (`setInventory`): copy the clothes
  with `Mob.convertTo` both ways.
- The pack's temperature reads a filled clothes slot, else the worn armor piece of that slot (R109, `Clothing.counted`; row
  `mob-and-block-tweaks #20`); armor stats come from the armor slots. The screen draws the stand-in faded under the slot
  layer (`VillagerInventoryMenu.standIn` from the synced armor slots, the clothes slot's empty icon is hidden then), so the
  slot stays empty for shift-click and placing. `/zmisc worn TAG` and `/zmisc standin BOT` (misc_probe.js) read both.
- Drawing: clothes are swapped into the client armor list around `LivingEntityRenderer.render` and `HumanoidArmorLayer` sees armor first, so
  armor wins where both exist; aprons and vests are drawn by their own layer (`WardrobeArmorLayer` reads `getItemBySlot`) and stay.

**Screen gotchas**
- The vanilla button draws only 16 of its 20 sprite rows, which cut its bottom border: the armor button is 20 px with its own draw.
- The Engineers GUIs pack's chest texture holds a plaque in its title band; tiling the texture stamps stray plaques. The worn area is filled
  from plain regions and labels sit on plaque copies (see [gui-title-plaque-stretch](gui-title-plaque-stretch.md)).
- Hover shots in scratch rows need the pointer: the driver lets go of the mouse at the end of each `do` line, so use `shot NAME hover=x,y`.
- One menu per villager at a time; the menu closes beyond 8 blocks or on death; taking from home chests removes first, then wears, and skips a
  chest a player has open.
