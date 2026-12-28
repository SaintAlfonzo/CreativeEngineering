# Pet overhaul: open decisions

**Type:** decisions doc for [plan_pet_overhaul.md](plan_pet_overhaul.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D1 to D5 and D7 were answered 2026-12-15 (PET-47 to PET-54); D6 and D8 on 2026-12-15 (PET-56, PET-57).

### Part B: cats

No open questions from the first build.

### Part C: leftover rows (PET-58, PET-59)

D9 to D18 are rulings PET-60 to PET-63 in the plan (owner, 2026-12-17): D9, D10, D13, D14, D17, D18 as the agent defaults, D11 and D12 changed (gender off, any two tamed cats breed), D15 and D16 changed (allow list of play items). D19 to D25 stay open below.

D19 to D25 are ruling PET-64 in the plan (owner, 2026-12-17): D21 changed (look directly at the mob within interact range), the rest stand.

No questions are open. This file stays, empty, for reuse by testing and fixes.

## Agent defaults of the unattended run r1218 (agent default, 2026-12-18)

Taken to build PET-61 (row `mob-and-block-tweaks #17`) without the owner; each stands unless the owner says otherwise.

- **D26** (agent default, 2026-12-18): "bottles" is the empty Glass Bottle only. Potions, drinks, wines, honey and milk
  bottles are left out (most are food or drink). Alternative: every bottle item.
- **D27** (agent default, 2026-12-18): "earth items" are the dirt tag (dirt, coarse and rooted dirt, grass block, podzol,
  mycelium, mud, moss block), the Forge stone, cobblestone and gravel tags, sand, clay balls and the Twigs and Botania
  pebbles. Flowers are the small and tall flower tags (not flowering azalea or mangrove propagules); sticks and twigs are
  the stick, the wooden rod tag (Immersive Engineering's treated stick), the Twigs twig and Botania's livingwood and
  dreamwood twigs.
- **D28** (agent default, 2026-12-18): the "config tag" is the item tag `creativecompat:cat_toys` itself (datapacks and
  KubeJS add to it), no new config key; `creativecompat:cat_ignored` still takes items out of it.

Answer:
