# Pets: beds, the Wayward Lantern, cats and mounts

How the pack's pet rules work. Code: Creative Compat `pets/` and `cats/` (jar `creativecompat`), active only with
Domestication Innovation (DI); cat parts with Cozy's Improved Cats (Cozy). Rulings and status:
[plan_pet_overhaul.md](plan_pet_overhaul.md). The mod comparison behind it: [cozy_cats.md](cozy_cats.md). Gift rulings:
[cat_gifts/audit.md](cat_gifts/audit.md). Test prefix `PETS-`, server rows `SQ-PET-`.

## 1. Records

`PetRecords` (world data file `creativecompat_pets`) holds one record per pet that is not simply in the world: its whole
saved data (`saveWithoutId`), owner, bed, and one state.

| State | Meaning | Comes back |
|---|---|---|
| `BED` | dead, its bed stands | at the bed, the next morning |
| `POOL` | dead, no bed left | at a Wayward Lantern, the next morning |
| `LOST` | alive, left in an unloaded chunk while following | at a Wayward Lantern, at once |
| `CARRIED` | on a shoulder, carried or inside an item | never by itself: a backup |

- Only a pet that slept in a pet bed once is recorded at death (PET-14). `LOST` needs no bed.
- At most 50 waiting pets per owner; the next one deletes the oldest (PET-49).
- The file is written at the end of the tick through a temporary file, so a killed server does not lose a record.
- A pet that came back keeps its record until the next world save. If the server dies before that save, it is due again.
- Copy numbers: a lost pet is rebuilt at the lantern, not moved. Each return raises `creativecompat:pet_copy` in the pet's
  data; an older copy that loads later with its chunk is dropped as it joins.

## 2. Pet beds

- A pet returns the morning after its death, once its owner is online, alive and in the bed's dimension (PET-50). It
  sits, has full health and hunger, keeps everything it wore, and cannot be hurt for 15 s.
- A blocked bed keeps trying; from then on a lantern may be first.
- Breaking the bed in any way sends its dead pets to the lantern pool. Living ones lose the link but stay protected.
- Cats give no Cat Collar on death. Cozy's Cat Bed items become the White Pet Bed and its recipes are gone (PET-51).
- **Cat homes** (`cats/CatHomes`): a pet bed is a Cozy cat home. Training String links it as on Cozy's own bed;
  right-clicking the bed opens the home menu when an own cat is within 8 blocks or the bed is already a home.
- **Release** (`PetBonds`): an owner feeding a Poisonous Potato ends the bed link and deletes the record. A pet turned
  by a Rotten Apple or Sinister Carrot keeps its bed, name and death count.

### 2.1 Mount beds (`MountBedBlock`)

Large Pet Bed (16 colors: 4 Pet Beds of one color) and Hay Bed (3 Hay Bales over 3 planks), both 2x2. Horses, donkeys,
mules, llamas and other horse-like mounts link to these only; other pets may use them too. The north-west block (part 0)
has the block entity, and every pet links to that one. They are no cat homes. Models, loot tables and names are written by
[gen_mount_beds.py](../tools/gen_mount_beds.py) from DI's bed textures and vanilla hay and planks; no texture is new.

## 3. Wayward Lantern (`PetNet`, `PetArrivals`)

- Serves an owner within 64 blocks of a placed lantern, or one who wears it in a Curios charm slot or holds it.
- Up to 3 pets per return, then 15 s pause; none within 15 s of combat.
- By day and under open sky only (not asked in dimensions with a fixed time), with no monster within 8 blocks.
- Pets walk in from a short way off; without a path they appear beside the lantern.
- It works across dimensions. DI's own lantern requests are no longer made.
- A worn lantern shows at the right hip, just below the hand (`client/WornLanternRenderer`).

## 4. Messages and the pet card

- Hotbar lines, queued 3 s apart and kept for an offline owner: the table in the plan, section "Hotbar lines". Everyone
  sees a pet's death message in chat.
- Hovering a pet's name in chat shows the pet and its type, owner, health, armor, attack damage, deaths, and for horses
  speed and jump height (`PetCard`, `client/PetCardView`). The server answers only for pets, with what a player beside the
  pet could see, at most 5 times a second per player. With advanced tooltips (F3+H) the game's own lines show instead.

- **Share in chat** (`share/ShareChat`, `client/ShareKeys`, `[share]` in the Compat config): Shift + T shares the item under
  the pointer (any container screen) or the mob in view (in the world; with no mob the key opens chat as before). The
  client sends only a slot or an entity id; the server reads the stack itself, so a forged item cannot be shared. One
  cooldown per player on the server (`cooldownSeconds` 5), mobs within `mobRange` 16 and in line of sight. A shared pet's
  name shows its card on hover; a shared wild mob shows name, type and health. Quark's own item sharing is cut off by
  `QuarkItemSharingMixin` (its module stays on for the chat icons). Shift + T on a filled slot shares, anywhere else it
  locks the trash slot and the food bar as before ([trashslot.md](trashslot.md), [raspberry_pie.md](raspberry_pie.md)).
  Row `mod-integration #133`: the share reached chat in r1221dc (CQ-PET-10); the first runs failed on the test driver, not the share code.

## 5. Cats

- **Sleep** (`CatSleepGoal`, `[cats] sleepShare`, default 0.5): an idle tamed cat lies asleep for 1 to 4 minutes at a time,
  about half its idle time, day or night. It wakes when hurt, when its owner moves over 10 blocks off, holds its food or
  goes to bed. A sitting cat sleeps where it sits. A Cozy cat with a home naps in its bed for the same share
  (`CozyHomeNapMixin` stretches Cozy's own 15 s nap). Wild cats are unchanged. A napping cat purrs only now and then.
- **Morning gifts** (`CatGifts`, `CatGiftCondition`, tables by [gen_cat_gifts.py](../tools/gen_cat_gifts.py) in
  `kubejs/data`): a cat sleeping in a pet bed remembers the bed's biome, whether it is underground (no sky light, 10 or
  more blocks below the surface) and the biome of the nearest open water within 48 blocks. Puddles do not count: 12 of
  the 25 columns around must be water. The gift table asks for these with the loot condition `creativecompat:cat_gift`
  (`biome`, `water`, `any_water`, `underground`). A cat without a bed goes by where it stands and brings no fish.
- Half of a Witchling cat's gifts are brewing ingredients. Its 5-minute gifts into the inventory are gone
  (`CozyWitchlingGiftMixin`).
- Biomancy swaps some gifts for a Sharp Claw or Sharp Fang, never Flesh Slice or Biotic Matter (Creative Flesh
  `BiomancyCatGiftMixin`).
- **Whiskers** (`CatWhiskers`, item `creativecompat:cat_whisker`): a tamed cat in wander mode drops one after about 3 days
  of wandering (`[cats] whiskerWanderDays`: a day of cooldown, the rest by chance). A cat that reaches its owner's
  Feather on a Stick, or hits the mob it holds, drops one at 20% (`whiskerFeatherChance`), one roll per cast. A drop
  starts a 1 day cooldown for that cat. Sitting, following and wild cats drop none on their own. Wander is Cozy's mode,
  which needs a home; on a cat without Cozy it is Domestication Innovation's wander command.
- **Click modes** (`CatCozyCommandMixin`): an empty hand on your own cat goes Sit, Follow, Wander, Guard, Sit; a cat
  without a usable Pet Bed goes Sit and Follow only, with a hint to link a bed. A hotbar line names the mode. Cozy's Stay
  stays in the bed menu.
- **Genders and breeding:** cat gender is off (PET-60, row `mod-integration #242`; Cozy's `genderSystemEnabled = false`):
  stats, tooltips and the Cat Care Guide name no gender, and any two tame cats breed. The totem re-roll (class and
  health; costs the totem and 50 to 100 % of affinity and bond) is on, only while sneaking.
- **Food:** the cat food tag holds the vanilla foods plus every raw meat and raw fish of the pack, minus fugu slice,
  lionfish, pufferfish, Flesh That Hates flesh and mint chops. A favorite food can no longer be an Ancient Fish. Wheat,
  feathers, Feather on a Stick and cat food (tag `creativecompat:cat_peace`) clear a grudge; with none, the click feeds.
- **Yarn Ball:** a thrown ball is fetched also by a hungry cat and wakes a napping one within 16 blocks. Animals do not
  eat or get hungry while unloaded.
- **Items** (`CatItemPlayGoal`, rows `mob-and-block-tweaks #9`, `#10`, `#17`): a tame, awake, standing cat picks up a loose
  toy about every 3 minutes, carries it 5 to 10 blocks and drops it, or bats it around. Toys are only the items of the
  tag `creativecompat:cat_toys` (PET-61): wool, string, the glass bottle, earth (dirt, stone, cobblestone, gravel, sand,
  clay balls, the Twigs and Botania pebbles), sticks and twigs, saplings, small and tall flowers; the jar holds the
  vanilla and Forge tags, the pack's `misctags.js` the pebbles and twigs, and more items go in the same tag. Never food,
  items of `creativecompat:cat_ignored`, items younger than 10 s, items meant for one player, display items or thrown
  Yarn Balls; never an edge above lava or the void. Off with `mobGriefing` off.
- **Cat Care Guide:** 16 pages of the pack's own text; tooltips on the Cat Treat, Yarn Ball and Cat Food Bowl.
- **Cat's Grace** (Creative Common `effect/CatsGrace`, [effects.md](effects.md) 2.7): Potion of Swiftness II + Cat Whisker,
  90 s; redstone makes it 4 min; no level II.

## 6. Known limits

- Cat Bed items of any color become the White Pet Bed. Placed Cat Beds keep working until broken.
- A pet inside an item (a net, a capsule) has only a backup record: destroying the item loses the pet.
- DI's chat line "Removed respawn bed of X" still shows when a player breaks a bed.
- Respawns DI had pending in an older world still go DI's way, without the full data.

## 7. Tests

Server rows: `tools/scratch_query/batches/r1215p/` `pets1.qb` to `pets4.qb` and `r1216p/whiskers.qb` (superflat, bots as
owners). In game:

- [ ] **PETS-01:** Right-click a Pet Bed with an own cat within 8 blocks -> the cat home menu opens
- [ ] **PETS-02:** Wayward Lantern in a Curios charm slot -> it hangs at the right hip just below the hand, also while sneaking and in armor
- [ ] **PETS-03:** Pet dies, is lost, comes back -> colored hotbar lines, one after another
- [ ] **PETS-04:** Hover a pet's name in its death message -> the pet's picture and stats
- [ ] **PETS-05:** Large Pet Bed in two colors and the Hay Bed, placed facing all four ways -> one whole bed, no gaps; breaking any quarter drops one bed
- [ ] **PETS-06:** A tamed horse standing on a Hay Bed shows sleep particles; killed -> back there next morning
- [ ] **PETS-07:** Stay beside a sitting cat for 10 minutes -> it lies down asleep and gets up again
- [ ] **PETS-08:** Sleep beside a cat that slept in a Pet Bed -> the gift fits the bed's biome
- [ ] **PETS-09:** A parrot on the shoulder at death or logout -> the parrot is not lost
- [ ] **PETS-10:** Blow up a Pet Bed while its pet waits -> the bed-lost line, then the pet at a lantern
- [ ] **PETS-11:** Drink a Potion of Cat's Grace and stand still for 3 s -> you turn invisible; look around: still invisible; walk, swing or open a chest -> visible again. Inventory and HUD show one icon, a calico cat face (placeholder)
- [ ] **PETS-12:** Hover the potion and look the effect up in JEI -> Speed II, Jump Boost II, Fleet-Footed, Feather Feet and Invisibility while Still are listed
- [ ] **PETS-13:** Cat Whisker in the inventory and on the ground -> your whisker art; the item floats and burns
- [ ] **PETS-14:** Shift + T over a sword in the inventory, then in the world facing a pet and a cow -> one chat line each; hover shows the item tooltip, the pet's card, the cow's name, type and health
- [ ] **PETS-15:** Click an own cat with an empty hand five times, with and without a linked Pet Bed -> Sit, Follow, Wander, Guard, Sit with a hotbar line each; without a bed Sit and Follow only
- [ ] **PETS-16:** Drop sticks near a tame cat for a few minutes -> it carries or bats them, none ends on an edge above lava
- [ ] **PETS-17:** Sneak-use a Training String on your cat, hover the cat's name in a pet news line (its stats card), read the Cat Care Guide, then feed two of your cats a Cat Treat each -> no gender anywhere; a kitten is born (server half SQ-PET-79 in `r1218/compat_build.qb`; look CQ-PET-17)
- [ ] **PETS-18:** Drop a diamond, an iron ingot, a book and a poppy near a tame cat for a few minutes -> only the poppy is carried or batted (server rows SQ-PET-80, SQ-PET-81 in `r1218/compat_build.qb`)

### Owner looks on client captures (2026-12-28)

- CQ-PET-11 (shared wolf card) passed.
- Planned changes from CQ-PET-13 and CQ-PET-16, not built: the Cat Treat heals instead of breeding (`mod-integration #262`),
  Cozy Cats gets a proper mod display name (`mod-integration #263`), and every pet needs to have slept in a pet bed to wander,
  with a new hotbar line (`mod-integration #257`). Sections above describe the current build.
- CQ-PET-15 (cat and sticks) was not judged: cats play only with toy items since 2026-12-18, so the shots are stale.
