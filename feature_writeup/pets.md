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
  without a usable Pet Bed goes Sit and Follow only (the line "%s follows you", then the bed hint). A hotbar line names the
  mode. Cozy's Stay stays in the bed menu. A guarding cat marks a hostile with "%s has marked a hostile".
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

## 5a. Modes and guard for other pets (`mod-integration #257`; B100, B114, B116, A17)

Code: `pets/PetGuard`, `pets/GuardRules`; `[pets]` in `creativecompat-common.toml` (`guard` true, `guardRadius` 10,
`guardLeash` 16, `guardPostRange` 32, `guardOwnerRange` 32, `guardAloneRange` 3).

- A pet that never slept in a pet bed only stays or follows ("Sleeping at a pet bed unlocks more modes"); no pet wanders
  without a bed, cats included. A new pet sits if taming made it sit, else follows. A pet that already wanders keeps it
  until the next click; pets tamed without vanilla's taming call (foxes, rabbits, axolotls, frogs) start in their mod's mode.
- After wander a slept pet has one more mode, guard. It goes to its bed when within 32 blocks, else guards where it stands.
- Pets of the entity type tag `creativecompat:guard_pets` attack hostile mobs within 10 blocks of the post and let go at
  16; all others, axolotls and frogs among them, make the mob glow for 3 s. Both send "PETNAME has marked a hostile", at
  most every 10 s for a pet. Hostile means monsters; neutral ones only once angry. With the owner offline, guards leave
  Creepers and Ghasts.
- Where a plain click mounts (elephant, grizzly bear, saddled komodo dragon), sneak and click gives guard. Horses, their
  kin and chested elephants have no guard mode.
- Owner away (1.4.0, rulings B139 and B143): a guard watches its post only while its owner is within 32 blocks of the
  pet or its post (`guardOwnerRange`; offline or in another dimension counts as away). Farther away it leaves the area
  alone and attacks only a hostile mob within 3 blocks of itself (`guardAloneRange`). Cozy cats on guard do the same.
- Command Drum: wander only for pets that slept in a bed; any command ends a guard. The guard state is in Citadel's synced
  data, so client and server read a click alike.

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
- [ ] **PETS-15:** Click an own cat with an empty hand five times, with and without a linked Pet Bed -> Sit, Follow, Wander,
  Guard, Sit with a hotbar line each ("%s has marked a hostile" is the guard's warning line). Without a bed: Sit and Follow
  only, "%s follows you" then the bed hint; a cat in Follow walks after you and teleports (open)
- [ ] **PETS-16:** Drop sticks near a tame cat for a few minutes -> it carries or bats them, none ends on an edge above lava
- [ ] **PETS-17:** Sneak-use a Training String on your cat, hover the cat's name in a pet news line (its stats card), read the Cat Care Guide, then feed two of your cats a Cat Treat each -> no gender anywhere; a kitten is born (server half SQ-PET-79 in `r1218/compat_build.qb`; look CQ-PET-17)
- [ ] **PETS-18:** Drop a diamond, an iron ingot, a book and a poppy near a tame cat for a few minutes -> only the poppy is carried or batted (server rows SQ-PET-80, SQ-PET-81 in `r1218/compat_build.qb`)

### Owner looks on client captures (2026-12-28)

- CQ-PET-11 (shared wolf card) passed.
- Planned changes from CQ-PET-13 and CQ-PET-16, not built: the Cat Treat heals instead of breeding (`mod-integration #262`),
  Cozy Cats gets a proper mod display name (`mod-integration #263`). The pet bed rule for wandering (`mod-integration #257`)
  is built in 1.4.0 (5a).
- CQ-PET-15 (cat and sticks) was not judged: cats play only with toy items since 2026-12-18, so the shots are stale.

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **PETS-19:** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)) A pet that never slept in a pet bed: wolf, grizzly bear and crow only stay and follow; feeding keeps follow; a new pet does not wander. Action: own wolf, crow and (sneaking) grizzly bear clicked six times with an empty hand; the wolf in follow and hurt fed cooked beef; a wolf and a crow tamed through the game's own call. Expected: commands 1 and 2 (crow 1 to 3) come up, 0 never; the fed wolf still has command 2, more health and the bot one beef less; the new wolf has 1 and sits, the new crow 2.
- [ ] **PETS-20:** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)) Command Drum: wander only for the pet that slept, stay and follow for both; it ends a wolf's guard, a goose's too. Action: two wolves in follow, one that slept in a bed, a third on guard, and a goose on guard; the drum struck three times (wander, stay, follow). Expected: after wander: slept 0, the other still 2, the guard over; after stay 1 and 1; after follow 2 and 2; the goose, on guard before the first and again before the third, is off guard after both.
- [ ] **PETS-21:** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)) Wolf on guard: kills a zombie 8 blocks from the bed, leaves one at 20, a calm Enderman and an iron golem, gives up beyond 16, stays when the owner goes, still guards after its chunk was unloaded. Action: a wolf that slept, 4 blocks from its bed, clicked in wander; a zombie at 8; then a zombie at 20, an Enderman and an iron golem within 8; a zombie with 1000 health moved from 6 to 19 while the wolf bites; the owner 60 blocks off; the chunk unloaded and loaded. Expected: guard with the bed as post; the first zombie dead within 40 s after the 3 s glow; the other three untouched after 12 s; the far zombie no longer the target and the wolf back within 12 blocks; guard and post unchanged at the end.
- [ ] **PETS-22:** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)) Marking: sugar glider, axolotl and frog on guard make a zombie glow and do not fight it; at most one mark in 10 s. Action: the three pets that slept, each alone in a glass pen 40 blocks from the next, clicked in wander; a zombie at 6 blocks; the ticks until its next line read about 4, 8 and 14 s after the zombie came. Expected: guard=true for all three; each zombie glows once, keeps 20 health and is no target; the wait runs down from 4 to 8 s and is long again at 14 s: one mark in 10 s.
- [ ] **PETS-23:** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)) A guard ends: the next click, a Poisonous Potato; goose and gorilla go stand, guard, sit; the gorilla's own sitting ends nothing. Action: a wolf that slept clicked four times, guarding again after two more, then fed a Poisonous Potato; a goose and a gorilla that slept clicked three times; the gorilla left on guard for 60 s. Expected: wolf: guard, stay (guard over), follow, wander, guard; the potato: guard=false slept=false. Goose and gorilla: guard, then sitting without guard, then standing; the gorilla's guard is still on after 60 s.
- [ ] **PETS-24:** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)) Cozy cat: follows its owner without a bed, by foot and by teleport; on guard it marks a zombie and does not attack it. Action: an own cat without a bed, clicked from sitting to follow, the bot walks 14 blocks, then is moved 40; a second cat with a linked bed in Guard, a zombie at 5 blocks. Expected: the first cat within 6 blocks both times; the zombie keeps 20 health for 12 s; LOOK: glow=true in one of the six lines (whether Cozy itself makes it glow was not found in the code).
- [ ] **CQ-PETS-25** ([j_client.qb](todo/build_1_4_0/tests_draft/j_client.qb)): Pets that also carry you: a click mounts a grizzly bear and an elephant, sneak and click sets them on guard; the lines of guard, marking and the missing bed. Action: an own grizzly bear and an own elephant that slept, without AI: click, dismount, sneak and click; a wolf without a bed clicked twice; a wolf on guard and a zombie at 6 blocks. Expected: text: riding after the click and no guard; the guard mark after the sneak click and not riding. LOOK: "Bear guards this place", "Sleeping at a pet bed unlocks more modes", "Guardwolf has marked a hostile" above the hotbar, the zombie outlined.
- [ ] **PETS-26:** ([n_step7bcd.qb](../tools/scratch_query/batches/r1228b/n_step7bcd.qb)) Guard wolf while its owner is 60 blocks away: only a zombie right beside it; with the owner back, one at 8 blocks.
