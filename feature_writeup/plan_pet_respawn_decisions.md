# Pet respawn: open decisions

**Type:** decisions doc for [plan_pet_respawn.md](plan_pet_respawn.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

- **D2** (`mod-integration #134`): what a worn lantern does. Rec: it counts as a placed lantern at the wearer, same rules (PET-16, PET-17).
  Alt: it only returns lost living pets, dead ones need a placed lantern; wearing it is decoration only. Answer:
- **D3** (`mod-integration #130`): the pet was lost or died in another dimension than the lantern. DI's lantern record
  has no dimension today. Rec: it returns in the lantern's dimension. Alt: only a lantern in the pet's dimension.
  Answer:
- **D4** (`mod-integration #130`, `mod-integration #134`): unsafe arrival (lava, deep water, void, flying, falling, riding). DI only checks
  for room and falls back to the block above the lantern. Rec: wait until there is a safe solid spot. Alt: keep DI's
  placement. Answer:
- **D5** (`mod-integration #130`, `mod-integration #134`): a pet returns into the fight or hazard around its owner and dies again. Rec: wait
  until the owner has taken and dealt no damage for 10 s, and protect the arriving pet for 5 s. Alt: no delay. Answer:
- **D6** (`mod-integration #129`, `mod-integration #130`): safeguards against copies and losses. Rec, all of: each pet
  carries a revival number and an older copy is removed when it loads; a pet carried, picked up or stored by another mod
  is not "lost"; a net record is dropped only once the pet is confirmed in the world; a record whose mod is missing is
  kept; with more than 3 waiting, the longest waiting go first. Answer:
