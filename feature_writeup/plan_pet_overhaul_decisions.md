# Pet overhaul: open decisions

**Type:** decisions doc for [plan_pet_overhaul.md](plan_pet_overhaul.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

All open owner questions for the pet overhaul (parts A to D), by part. Nothing here blocks step 1 except D1 (answered when check C1 is done). All five were found while writing the plan; none
has been asked in chat.

### Part A: respawn and lantern

- **D1** (`mod-integration #129`): which Cozy death and revival effects move to the DI path? PET-2 says "all", but the list is
  not written yet (check C1). Rec: port every effect except the Cat Collar item drop itself (PET-1 turns the collar off);
  agent lists them, owner confirms once. Alt: owner picks from the list. Answer:
- **D2** (`mod-integration #131`): wording of the hotbar lines (death, bed revival, lantern return, lost, bed lost,
  potato release). Rec: the agent drafts one line each with the pet's name and the owner approves them at the first
  look-check (a screenshot per line). Alt: owner writes them now. Answer:
- **D3** (`mod-integration #130`): can a pet stay in the lantern pool forever? PET-9 says it persists. Rec: never expires
  (an owner may return after months), no cap. Alt: expire after 30 real days offline; cap at 50 records per owner
  with oldest dropped (PET-28 says keep records for missing mods and oldest first). Answer:
- **D4** (`mod-integration #130`): when the owner is dead or in another dimension at dawn, a bed respawn still happens (PET-30
  needs no owner)? Rec: the pet respawns at the bed as DI does today, and the owner gets the line at next login
  (PET-7). Alt: wait until the owner is in the same dimension. Answer:
- **D5** (`mod-integration #138`): recipes for Large Pet Bed and Hay Bed (2x2, low priority). Rec: Large Pet Bed = 4 DI Pet Beds
  of one color in a square (through the recipe helper); Hay Bed = 4 hay bales in a square. Alt: owner names the recipes. Answer:

### Part B: cats

- **D6** (`mobs/tweaks #16`): the Cat's Grace effect icon. Rec: when the effect is built, the agent shows candidate icons
  (clickable image links) and the owner picks; no icon is drawn by an agent. Answer:
- **D7** (`mob-and-block-tweaks #7`): start the gift build now? The candidate list is approved; build is a generated gift
  table, the water search, the witch-cat 50% rule and removing Witchling's 5-minute gifts. Rec: yes, after part A step 1
  frees the single impl session. Alt: build gifts first. Answer:

Gift weights and the exact underground rule are build-time details, not questions.

### Parts C and D

No open owner questions (notes only: charm belt, central slot registration, chat hover card, share a pet).
