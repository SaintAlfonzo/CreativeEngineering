<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6 design: End death, pets, shields (2026-12-27)

For the build agent of [plan_1.4.0_build.md](../../plan_1.4.0_build.md). Replaces [step6_brief.md](step6_brief.md) 5.4 where they differ.
Method: installed jars decompiled and their handlers read, our code read. **Nothing was built, run or tested.** "Default" marks an agent
pick, not an owner ruling. Method names are official; the SRG name for the mixin is in brackets.

## 0. Differences from the rulings or the brief

| # | Finding | Handling here |
|---|---|---|
| 1 | Brief 5.4 (stop three handlers, restore by hand in Clone) duplicates items: FTB Quests and Moonlight copy items in Clone while the gamerule reads off | Scoped gamerule instead, section 1 |
| 2 | Cozy cannot store Wander without a home (`CatFeatureState` throws "Cat mode requires a home") | Bedless wander is Cozy Follow plus DI command 0 (B100) |
| 3 | Cozy's Guard only warns the owner and makes the monster glow; it never attacks | Right as it is: cats attack only with the Feather on a Stick (B114) |
| 4 | Axolotl and frog attack, but their brain AI fights added goals | They guard by marking (section 2.3a), like pets that cannot attack (B116) |
| 5 | Likely bug today: Cozy cats are forced to DI command 0, and DI lets `FollowOwnerGoal` run only at command 2, so a cat in Follow would not follow | Fixed by section 2.2; confirm in game first |
| 6 | IE's Chemthrower and the Dreams & Desires seething fan use the id `lava` | They can be blocked (B115): only `Entity.lavaHurt` counts as real lava, section 3.1a |

## 1. End death (`misc-gameplay #5`), Creative Compat

### 1.1 What the jars do

Vanilla: `ServerPlayer.die` -> `LivingDeathEvent` (cancelable) -> `LivingEntity.dropAllDeathLoot` -> `Player.dropEquipment` and
`dropExperience`, both read `keepInventory` -> `LivingDropsEvent`. At respawn `PlayerList.respawn` -> `ServerPlayer.restoreFrom` copies
inventory and XP only with the gamerule on (or a spectator), then posts `PlayerEvent.Clone`.

| Mod | Handler, priority | Behavior |
|---|---|---|
| Corpse (corelib `DeathEvents`) | `LivingDeathEvent` LOWEST | Records the inventory |
| Corpse (corelib `DeathEvents`) | `LivingDropsEvent` LOWEST | Collects drops, posts `PlayerDeathEvent` (not cancelable), then `drops.clear()` |
| Corpse `events.DeathEvents.playerDeath` | `PlayerDeathEvent` NORMAL | Death file and corpse, always, also an empty one |
| Cosmetic Armor Reworked | `LivingDropsEvent` | Reads the gamerule; items sit in a per-player file |
| Our cosmetic corpse bridge `CosArmorDeathDrops` | HIGHEST | Tags stacks; nothing to do when kept |
| Curios `CuriosEventHandler` | drops NORMAL, Clone | Drop rule DEFAULT reads the gamerule; Clone always copies the whole handler |
| Our `CorpseCurios` | drops HIGHEST and LOW | Snapshot and tag; harmless without drops |
| Lightman's Currency | drops HIGHEST, Clone | Wallet follows Curios |
| FTB Quests | drops, Clone | Moves the quest book unless the gamerule is on |
| Moonlight | Clone | Copies `IDropItemOnDeathEvent` items unless the gamerule is on |
| Botania Resolute Ivy | mixin at `Inventory.dropAll`, Clone | Not reached when kept |
| Sophisticated Backpacks | drops | Monsters only; contents are stored by UUID, so the stack only has to survive once |
| Quark Totem of Holding | drops LOWEST | Off in our config |

### 1.2 Hook: `keepInventory` reads true, for one player, only while that player dies or is restored

Every handler above already does the right thing with the gamerule on. We copy no item by hand, so we cannot duplicate one.

New `death/EndDeath.java` (rule, mark, events) and `death/KeepScope.java` (a stack in a `ThreadLocal`; the client thread shares the JVM).
Four mixins in `creativecompat.mixins.json`, SRG names, `remap = false`, `@Inject` only (Compat has no MixinExtras):

| Target | At | Does |
|---|---|---|
| `GameRules.getBoolean` (`m_46207_`) | HEAD, cancellable | Key is `RULE_KEEPINVENTORY` (`f_46133_`) and the top of the scope is true -> return true |
| `LivingEntity.dropAllDeathLoot` (`m_6668_`) | HEAD, RETURN | `ServerPlayer` only. HEAD: decide, set or clear the mark, save cursor items (1.3), push the result. RETURN: pop |
| `ServerPlayer.restoreFrom` (`m_9015_`) | HEAD, RETURN | Push "the old player has the mark"; pop |
| `de.maxhenkel.corpse.events.DeathEvents.playerDeath` | HEAD, cancellable | Cancel only when the scope is true **and** `event.getDeath().getAllItems()` is empty. Leftovers still get a corpse |

- Push for every `ServerPlayer`, true or false, so a nested death of another player never inherits the scope.
- Clear the stack at `ServerTickEvent` START: an exception can skip a RETURN.
- `dropAllDeathLoot` runs after `LivingDeathEvent`, so a canceled death (totem, revival) leaves no mark.
- Immersive Portals redirects the call inside `respawn` but still calls `restoreFrom`, so that target holds.

### 1.3 Rules

- **Condition:** config on; `level.dimension() == Level.END`; `dragonFight() != null` and `!hasPreviouslyKilledDragon()` (`m_64099_`); real gamerule off
  (read before the push); not a `FakePlayer`. YUNG's Better End Island uses the same field. It turns true when the dragon's death animation ends.
- **Mark:** boolean `creativecompat:end_kept` in `player.getPersistentData()`. It is saved, so a relog on the death screen works, also when the
  dragon dies meanwhile. Vanilla does not copy it to the new player. At login, clear it if the player is alive.
- **Cursor and crafting grid:** vanilla throws these stacks on the ground once the player is dead. In the HEAD hook, with the mark set, put health at 1 in
  `try`/`finally`, call `doCloseContainer()` and `inventoryMenu.removed(player)`, restore health. A full inventory still drops the rest.
- **HUD:** set a transient flag on the new player in Clone; at `PlayerTickEvent` END, `tickCount >= 40`, call
  `HotbarMessages.send(player, "end", "return", ...)` once. New line in `client/HotbarLines`, priority 2.
  Lang `creativecompat.end_death.kept`: "Ancient dragon magic preserved your form after death".
- **Config** `CompatConfig` `[end_death]`: `keepInventory = true`, `message = true`. Also in `config/creativecompat-common.toml` and its `configs_edited` copy
  (both have uncommitted edits from other work: add, do not overwrite).

| Case | Result |
|---|---|
| XP | Kept as vanilla `keepInventory` does, no orbs (default) |
| Curse of Vanishing | Kept (default, same rule) |
| `keepInventory` on | Nothing of ours runs, no line; Corpse leaves its empty corpse as today |
| Void death | Same path. Forgiving Void has `triggerInEnd = true`, so a fall rarely kills |
| Second player online | The scope is per player and per call; an Overworld death at the same time is normal |
| PvP death in the End | Kept too (default) |
| Respawn point | Untouched: bed, anchor or world spawn as vanilla picks |

**Main risk:** a leaked scope would act as `keepInventory` for others (hence the stack, `false` pushes and tick reset). Second: a mod that drops items
outside these paths.

### 1.4 Tests

- **Headless:** `EndDeath.keeps(config, inEnd, hasFight, killed, gamerule, fake)` as a pure function, all rows; `KeepScope` nesting, empty pop, reset, second thread.
- **Server, when the owner allows runs** (perfbot players extend `ServerPlayer`, so they count). Fill inventory, armor, offhand, Curios, wallet, cosmetic slots, a filled
  backpack, a quest book, a cursor stack; count items and XP before `/kill` and after respawn. No difference, no item entity, no corpse.
  Then: second bot dies in the Overworld in the same tick -> normal corpse; relog while dead; death after the kill -> corpse; gamerule on.
- **Live only:** the line shows after the loading screen.

## 2. Pets (B100, B107), Creative Compat

### 2.1 Who holds the modes today

| Holder | Modes, saved as |
|---|---|
| Cozy cats | `CatFeatureState.mode()`: FOLLOW, STAY, WANDER, GUARD. All but FOLLOW need a home |
| Domestication Innovation (DI) | `IComandableMob`: 0 wander, 1 stay, 2 follow; `DICommand`. Wolf (so Quark's foxhound), cat, parrot, fox, rabbit, axolotl, frog |
| Alex's Mobs | Own `getCommand()` per class: 0 wander, **1 follow, 2 stay**. Elephant, gorilla, crocodile: sit on or off only |
| Ours | `cats/CatModes`, `cats/ClickModes`, `mixin/CatCozyCommandMixin`, `pets/Pets` (`slept` reads DI's bed position), `pets/PetRevival` |

### 2.2 Cats

Follow = Cozy FOLLOW + DI 2. Bedless wander = Cozy FOLLOW + DI 0, not sitting. With a home, Wander and Guard stay Cozy's.

| File | Change |
|---|---|
| `cats/CatModes.take` | WANDER when Cozy refuses for want of a bed: Cozy FOLLOW, DI 0, stand up, return true. FOLLOW: DI 2. GUARD still needs a bed |
| `cats/CatModes.now` | Cozy FOLLOW, DI 0, not sitting -> `WANDER` |
| `cats/CatModes.click` | Key `wander_no_bed`; drop the hint from Follow |
| `cats/CozyCats.clearDiCommand` (called from `CatFeather`, line 168) | Becomes a one-time migration: without the marker `creativecompat:cat_mode`, FOLLOW -> DI 2, else DI 0; set the marker. Later joins keep the saved command |
| `pets/CozyRevival.following` | Also needs DI 2, else the Wayward Lantern collects a wandering cat |
| `cats/CatWhiskers.wandering` | Counts the bedless wander |
| Mode set by the bed menu or `/cozycats`; home lost (Cozy falls back to FOLLOW) | FOLLOW -> DI 2 |
| Lang | `message.creativecompat.cat.wander_no_bed` "%s wanders. Link a Pet Bed to let it guard"; `follow_no_bed` "%s follows you" |

### 2.3 Other pets

- **Who can attack:** entity type tag `creativecompat:guard_pets` (new `data/creativecompat/tags/entity_types/guard_pets.json`, optional entries). Not the attack attribute: sugar glider, cosmaw
  and parrot carry it or a hit method without fighting for the owner. Default list, each with an owner-hurt target goal in its code:
  - `minecraft:wolf`, `minecraft:fox`, `quark:foxhound`, `cloudstorage:balloon_buddy`, `untitledduckmod:goose`, `create_confectionery:little_gingerbread_man`
  - `alexsmobs:` `bald_eagle`, `capuchin_monkey`, `crocodile`, `crow`, `elephant`, `flutter`, `gorilla`, `grizzly_bear`, `kangaroo`, `komodo_dragon`, `mantis_shrimp`,
    `mimic_octopus`, `mudskipper`, `raccoon`, `tarantula_hawk`, `warped_toad`
  - `minecraft:rabbit` in code only, for the killer bunny (type 99)
- **Click:** new `pets/PetGuard`, `PlayerInteractEvent.EntityInteract`: main hand, empty, not sneaking, own pet (`TameableUtils.isPetOf`; fox and rabbit are not
  `TamableAnimal`), in the tag, `Pets.slept`, not a Cozy cat. State free (command 0, or not sitting for pets without commands) and not guarding -> guard, cancel with SUCCESS.
  Guarding -> clear guard and let the mod's own click go on with its cycle. Do not inject into DI's interface default method.
- **State:** compound `creativecompat:guard` in the pet's persistent data: post, dimension, command at the start. It ends when the pet sits or its command changes (DI drum,
  revival). No mod's saved mode is touched, so old pets keep theirs, and without our jar a guard just wanders.
- **Post:** the linked pet bed if in the same dimension and within `guardPostRange`, else where it stood.
- **Behavior:** two goals added at `EntityJoinLevelEvent`, idle without the state. `PetGuardGoal` (MOVE, LOOK) walks around the post and gives way to a target.
  `PetGuardTargetGoal` picks the nearest visible `Enemy` within `guardRadius` of the post that `wantsToAttack` and `canAttack` accept, and drops it past `guardLeash`. No teleport to the owner.
- **Config** `[pets]`: `guard = true`, `guardRadius = 10`, `guardLeash = 16`, `guardPostRange = 32` (all defaults). Hotbar line `message.creativecompat.pet.guard` "%s guards this place".
- **Docs at finish:** [pets.md](../../pets.md), PETS-15, tip CT-231.

**Main risk:** the click takes a mod's own empty-hand action, such as mounting. For an elephant or grizzly bear, check first; if the click mounts, require sneaking for that type.

### 2.3a Marking guards (B116, replaces B107)

Every own pet that has slept at a bed gets the guard mode. Pets in `guard_pets` attack (2.3); all others mark, axolotl and frog
included. So the tag no longer decides who can guard, only how.

- **Click, state, post, config:** as in 2.3. Drop the "in the tag" condition from the click; pick the goals by the tag.
- **Goal** `PetGuardMarkGoal`, in place of `PetGuardTargetGoal`: every 20 ticks look for the nearest visible `Enemy` within `guardRadius` of the
  post. Found, and no mark in the last 200 ticks: glow the monster for 60 ticks and send the line. Never set a target. For axolotl and frog
  do this from the server tick of the pet, not as a goal, and leave their movement alone (they stay free, near the post only by chance).
- **Hotbar line:** `HotbarMessages.send` to the owner when online and in the same dimension. Lang `message.creativecompat.pet.marked`
  "%s has marked a hostile" (pet name). Pets that attack send it too (owner,
  2026-12-27): `PetGuardTargetGoal` glows its new target for 60 ticks and sends the line, with the same 200 tick limit per pet.
- **Cats:** Cozy already glows the monster and warns (`CatHomeGoal.warn`, 200 tick cooldown, 60 tick glow). Only its text changes: set
  `home.cozys-improved-cats.guard_warning` to "%s has marked a hostile" (it passes the monster as a second argument, which may stay unused).
  The text today is "%s spotted a nearby threat: %s."
  Check that `MessageUtil.send` with `true` means the hotbar.
- **Cats attack** only through `FeatherAttackGoal` (B114): add no guard target goal to them.
- **Tests:** in 2.4 the sugar glider is no longer refused: it marks a zombie, the owner gets one line, the zombie loses no health; a second line
  only after 10 s; a cat in Guard marks and never attacks, and attacks a mob hooked with the feather.

### 2.4 Tests

- **Headless** (`tools/test_pets.sh`): extend `ClickModesTest` with the bedless cycle Sit -> Follow -> Wander -> Sit; new `PetGuardTest` for click result by (command scheme, sitting, guarding,
  slept, in tag) and for the end of the state; the 0/1/2 meaning per scheme.
- **Server:** wolf that slept guards and kills a zombie; one that never slept does not; sugar glider marks (2.3a); guard after a chunk reload and after revival; Cozy cat follows, then wanders without a bed;
  old saved cat migrates once.
- **Live only:** patrol feel, flying and swimming pets, cycle order per mod.

## 3. Shields (B74, B87 to B91, B106, B109, `gear/shields #3`; anomaly choices of the matrix)

Paths: `E` = `development/creativeEquipment/src/main/java/com/SaintAlfonzo/creativeequipment`, `T` = `development/creativeCommon/src/main/resources/data/creativecommon/damage_tags`.
Target table: [shields_matrix.md](../../investigations_1.4.0/shields_matrix.md) section 8. B74 is done: code and both config copies hold 40/50/60/70/80/90/95/100.

### 3.1 Damage id -> tag -> handling

| Damage id | Tag edit in `T` | On a shield |
|---|---|---|
| `fireball`, `ieRevolver_dragonsbreath` | new `fire_physical.json` | Half fire, half physical, facing |
| `onFire` with the projectile flag (dispenser charge) | remove `onFire` from `armor_piercing.json` | Same, by live flags |
| `mob` or `player` with the fire flag (foxhound, incendiary minigun) | none | Same, by live flags |
| `biomancy.corrosive_acid_projectile` | `chemical.json` | Chemical, facing |
| `lava` from `Entity.lavaHurt` | none; decided by scope, 3.1a | Never blocked, no wear |
| `lava` from elsewhere (IE Chemthrower, seething fan) | already fire | Fire (B115), like `create.fan_lava` |
| `anvil`, `fallingBlock`, `fallingStalactite`, `fallingIcicle` | new `from_above.json`; `fallingIcicle` out of `cold.json` | Physical, looking up |
| `stalagmite`, `icicle`, `biomancy.spike_fall_on` | new `from_below.json`; `icicle` out of `cold.json`; the Biomancy id into `piercing.json` | Physical, looking down |
| `create.mechanical_saw`, `create.mechanical_drill`, `create.mechanical_roller`, `create.crush`, `ieSawmill`, `ieCrushed`, `spinning_rotor` | new `machine_hit.json`; `spinning_rotor` also `blunt.json` | Physical, facing the block |
| `biomancy.primordial_spikes`, `.chest_bite`, `.spike_impale` | `machine_hit.json`, `piercing.json` | Physical, facing the block |
| `create.run_over`, `ieSawblade` (fired) | none | Physical, facing: already have a position |
| `explosion*`, `badRespawnPoint`, bombs, cuckoo clock | none | Physical, facing the blast |
| `ieRevolver_*` from a turret | none | Physical, facing the bullet (`ieRevolver_armorPiercing` still passes, as today) |
| `freeze` | new `freeze_tick.json` | Cold, echo and up only. The freezing fan and PneumaticCraft's cold heat sink share the id |
| `dragonBreath` | `magic.json` | Magic. Magic Resistance then reduces it too |
| `barbed_wire`, `ieRazorWire`, `supplementaries.bamboo_spikes`, `upgrade_aquatic.guardianSpine`, `.elderGuardianSpine` | `contact_tick.json`; spines also `piercing.json` | Cactus rule |
| `matter_cannon`, `oldguns.firearm`, `oldguns.artillery` | `firearm.json` | Physical, facing |
| `creativeatmosphere.hypothermia`, `.heatstroke`, `.spicy_burn` | `environmental.json` | Not blocked (no position) |
| `infection`, `biomancy.bleed`, `biomancy.corrosive_acid`, `brewinandchewin.cardiacArrest` | none, on purpose | Not blocked |
| `slap`, `spear`, `Console`, `despawn`, `nether`, `Stuck-damage`, `Default` | remove | Unused; no installed jar builds a `spear` source |
| `creativecommon.toxin` ticks | none; effect id into `unblockableEffectTicks` | Never blocked |

Files only add tags; live flags add theirs on top. Update each file's `description`.

### 3.1a Real lava against other lava damage (B115)

Vanilla lava and the lava cauldron hurt through `Entity.lavaHurt` (`m_20093_`). The Chemthrower (`ChemthrowerShotEntity`) and the seething fan
(`DesireFanProcessingTypes$SeethingType.affectEntity`, 10 damage) call `hurt(DamageSource.LAVA, x)` directly [read]. All share the one static source, so
the id cannot tell them apart.

- Mixin on `Entity.lavaHurt`, HEAD and RETURN: a thread-local flag "real lava", cleared at server tick start. Only server side.
- `verdict` step 1 becomes "id `lava` and the flag is set -> false". There is no `shield_never.json`.
- Without the flag: fire, with the same gate and rules as `create.fan_lava`. Chemthrower: hold the shot's position for the call (as for the turret
  bullets in `HitOrigin`), so it needs facing. The fire it sets afterwards follows the burning tick rule.
- Test rows: real lava 4 -> 4 on every tier; seething fan 10 -> 10, 5, 7.5, 3.5, 0, 0, 0, 0 (copper to dragon); Chemthrower in front blocked, behind not.

### 3.2 Java

- **`ShieldCategory`:** add `FIRE_PHYSICAL("fire_physical", PHYSICAL, id("fire_physical"))` after `EXPLOSION`. This solves the order problem: `classify` returns the first match, so today fireballs and the
  acid shot stop at PROJECTILE while the foxhound and Dragon's Breath stop at ELEMENTAL. New order in `classify`:
  1. explosion tag -> EXPLOSION
  2. `fire_physical` tag, or fire tag with projectile or melee tag -> FIRE_PHYSICAL
  3. chemical tag with projectile tag -> ELEMENTAL
  4. the loop as today
- **`ShieldConfig.reduction(tier, category, source)`** returns `float` (42.5, 67.5, 97.5). FIRE_PHYSICAL: `(fire + physical) / 2F`, fire from the breakdown or else the blanket. Callers: `ShieldBlocking`,
  `ShieldBlockHandler` (`reductionPct` becomes float). `ShieldTooltip` uses the group overload, unchanged. `ShieldEffects` picks up the new filter name by itself; name it in the `CEQConfig` comment.
- **`ShieldBlocking.verdict`**, after the effect tick check:
  1. real lava (3.1a) -> false
  2. tick gate, as today
  3. reduction <= 0 -> false; gate -> true
  4. `from_above` -> `getXRot() <= -lookAngle`; `from_below` -> `getXRot() >= lookAngle` (looking down is positive)
  5. `machine_hit` -> `facesMachine`
  6. armor-piercing refusal, then `facesSource` with `HitOrigin.of(source)` before `source.getSourcePosition()`

  Steps 4 and 5 skip the armor-piercing refusal, so armor is unchanged and machines still pierce it.
- **`facesMachine`:** nearest block of the new block tag `creativeequipment:shield_machines` in the holder's box inflated by 1.5; the same flat arc test to its center. None found (moving contraption), or
  its center within 0.5 blocks horizontally (standing on it) -> any side. Tag, through `global.tags` in `kubejs/data/creativeequipment/kubejs/tags/equipmenttags.js`:
  - `create:` `mechanical_saw`, `mechanical_drill`, `mechanical_roller`, `crushing_wheel`, `crushing_wheel_controller`; Design n' Decor's `*_crushing_wheel` and `crushing_wheel_controller`
  - `immersiveengineering:sawmill`, `:crusher`; `powergrid:` `generator_rotor`, `generator_induction_rotor`, `generator_large_induction_rotor`; `biomancy:flesh_spike`, `:fleshkin_chest`, `:primordial_cradle`
- **New `shield/HitOrigin`:**
  - Explosions: `ExplosionEvent.Detonate` stores `explosion.getDamageSource()` -> `getPosition()` in a `WeakHashMap` (`DamageSource` compares by identity). Vanilla and Supplementaries' `BombExplosion` both
    post it before they hurt anyone. It also replaces the igniter's position for player-lit TNT.
  - Turret bullets: mixin on `blusunrize.immersiveengineering.common.entities.RevolvershotEntity.m_6532_(HitResult)` and `WolfpackShotEntity.m_6532_` (own override), HEAD and RETURN, `remap = false`: holds the bullet's `position()` minus its motion for the
    call. Use it only when the source has no position and the id starts with `ieRevolver_`. Clear at server tick start.
- **`ShieldTickGate`:** `FREEZE("freeze_tick", "blocksFreezeTicks", "Blocks freezing")`. Two exhaustive switches need the case: `ShieldTier.defaultBlocksTicks` (`ordinal() >= ECHO.ordinal()`) and the comment
  switch in `CEQConfig` (near line 697).
- **`ShieldTier` defaults** `{fire, electric, cold, chemical}`: gold `{50,30,0,30}`, diamond `{65,0,0,0}`, echo `{100,50,50,50}`, felsic `{100,75,75,75}`; the rest unchanged. Echo and felsic need the breakdown
  constructor with effects (exists). Fix the class comment: "the shipped toml has 20% -> 80%" is out of date, as are the lists of blanket tiers and "IRON only".
- **No change:** the rounding in `ShieldBlockHandler` (B91), `LivingEntityShieldMixin` (`LivingEntity.isDamageSourceBlocked`, `m_21275_`, HEAD). That mixin swallows every Throwable, so a bug here looks like vanilla
  blocking: test the classes directly.

### 3.3 Config, `config/creativeequipment-common.toml` and its `configs_edited` copy (identical today)

| Key | Value |
|---|---|
| `[shields.facing] lookAngle` | New, 45 (range 0 to 90; default) |
| `[shields.<tier>] blocksFreezeTicks` | New: true for echo, felsic, dragon |
| `[shields] unblockableEffectTicks` | Add `creativecommon:toxin` (also `UNBLOCKABLE_EFFECT_TICKS_DEFAULT`) |
| `[shields.gold.elemental_breakdown]` | 50, 30, 0, 30 (was -1) |
| `[shields.diamond.elemental_breakdown]` | fire 65 (was 50) |
| `[shields.echo.elemental_breakdown]`, `[shields.felsic...]` | 100, 50, 50, 50 and 100, 75, 75, 75 (was -1) |

Rebuild and install Creative Common (tags) and Creative Equipment; restart. **Main risk:** the new facing paths make armor-piercing hits blockable; they must stay limited to the three new tags.

### 3.4 Headless test table

`left = hit x (1 - percent / 100)`; under 1 becomes 0. Shield raised, facing right. Hits without a source are round examples, not measured values.

| Hit | Damage | Copper | Gold | Iron | Diamond | Netherite | Echo | Felsic | Dragon |
|---|---|---|---|---|---|---|---|---|---|
| Zombie | 3 | 1.8 | 1.5 | 1.2 | 0 | 0 | 0 | 0 | 0 |
| Vindicator | 13 | 7.8 | 6.5 | 5.2 | 3.9 | 2.6 | 1.3 | 0 | 0 |
| Warden | 30 | 18 | 15 | 12 | 9 | 6 | 3 | 1.5 | 0 |
| TNT, facing the blast | 20 | 12 | 10 | 8 | 6 | 4 | 2 | 1 | 0 |
| Turret Casull, facing the bullet | 10 | 6 | 5 | 4 | 3 | 2 | 1 | 0 | 0 |
| Saw; Biomancy spike | 4 | 2.4 | 2 | 1.6 | 1.2 | 0 | 0 | 0 | 0 |
| `stalagmite`, looking down | 8 | 4.8 | 4 | 3.2 | 2.4 | 1.6 | 0 | 0 | 0 |
| `fallingBlock`, looking up | 6 | 3.6 | 3 | 2.4 | 1.8 | 1.2 | 0 | 0 | 0 |
| Ghast fireball | 6 | 4.8 | 3 | 3.45 | 1.95 | 0 | 0 | 0 | 0 |
| Dispenser fire charge | 5 | 4 | 2.5 | 2.875 | 1.625 | 0 | 0 | 0 | 0 |
| Dragon's Breath round | 10 | 8 | 5 | 5.75 | 3.25 | 1 | 0 | 0 | 0 |
| `create.fan_lava` | 4 | 4 | 2 | 3 | 1.4 | 0 | 0 | 0 | 0 |
| Burning tick | 1 | 1 | 1 | 1 | 1 | 0 | 0 | 0 | 0 |
| Cactus | 1 | 1 | 1 | 1 | 0 | 0 | 0 | 0 | 0 |
| Barbed wire | 2 | 2 | 2 | 2 | 0 | 0 | 0 | 0 | 0 |
| `dragonBreath` fan | 4 | 4 | 2.8 | 4 | 3 | 2 | 1.6 | 1 | 0 |
| Lightning | 5 | 2.5 | 3.5 | 5 | 5 | 5 | 2.5 | 1.25 | 0 |
| Biomancy acid shot | 6 | 6 | 4.2 | 6 | 6 | 6 | 3 | 1.5 | 0 |
| Powder snow tick | 1 | 1 | 1 | 1 | 1 | 1 | 0 | 0 | 0 |
| Freezing fan | 8 | 8 | 8 | 8 | 8 | 8 | 4 | 2 | 0 |
| Lava | 4 | 4 | 4 | 4 | 4 | 4 | 4 | 4 | 4 |
| Poison, Toxin tick; ordinary fall; drowning | any | full | full | full | full | full | full | full | full |

Facing cases, dragon shield:

| Case | Blocked |
|---|---|
| Falling anvil: pitch -90, -45, -44, 0, 90 | yes, yes, no, no, no |
| Landing on dripstone: pitch 90, 45, 44, 0, -90 | yes, yes, no, no, no |
| Ordinary `fall`, pitch 90 | no |
| Explosion, turret bullet, saw block: in front, behind | yes, no |
| TNT lit by a player: TNT in front and player behind; the reverse | yes; no |
| Saw with no block found; standing on the saw | yes; yes |
| `ieRevolver_armorPiercing`, `arrow` with Piercing | no, no |

- **Where:** extend `tools/shield_test/com/SaintAlfonzo/creativeequipment/shield/ShieldConfigTest.java` (run by `tools/test_shields.sh`). To test without a level, keep the pitch, arc and category decisions in
  static methods that take tags, angles and vectors.
- **Also:** `tools/shield_check.py` repeats the logic in Python and must learn the new category, gate and tags; then regenerate `shields_matrix.csv` with `--matrix FILE --write`. Update [shields.md](../../shields.md).
- **Live only:** that looking down while falling feels natural, the block sound on machine ticks, the tooltip with the new line.

## 4. Not verified

- **All:** whether each mixin applies next to the pack's other mixins on the same methods.
- **End death:** mods that drop items on death without `LivingDropsEvent` or `getBoolean` (the scan was by event and constant); addons that clear the inventory in `LivingDeathEvent`.
- **Pets:** empty-hand clicks that mount (elephant, grizzly bear); the goals of the goose and the gingerbread man in play; `wantsToAttack` with the owner offline; the Follow bug of section 0, row 5.
- **Shields:** damage per hit of machines and spikes; which block `biomancy.primordial_spikes` comes from; that IE's `sawmill` and `crusher` ids cover all blocks of the multiblock;
  that the turret can load every `ieRevolver_*` round.
