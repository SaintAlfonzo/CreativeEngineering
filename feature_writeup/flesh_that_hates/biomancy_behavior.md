# Biomancy 2: behavior breakdown

Generated 2026-11-29 from `biomancy-forge-1.19.2-2.3.2.0.jar` (decompiled classes, data and assets). Upstream behavior,
before any pack change. Read from the code, not run in game. Sources and uses of mob loot, components, fuel items and
compounds: [biomancy_components.md](biomancy_components.md). Block list, spread-path IDs (M1 to M5, A1) and
containment decisions B1 to B12: [flesh_that_hates.md](../flesh_that_hates.md) section 10. Plan:
[plan_creative_flesh.md](../old_plans_need_execute/plan_creative_flesh.md).

Code references are relative to `DecompiledMods/biomancy-forge-1.19.2-2.3.2.0/src/com/github/elenterius/biomancy/`;
data references (`data/...`) to the folder above `src/`. 20 ticks = 1 s. Markers: `[WIP]`, `[PH]`, `[Dev Tool]` are
upstream name tags; **unregistered** = class in the jar with no registry entry (unreachable in game); **untabbed** =
registered, in no creative tab, no recipe found.

## 1. Config

Server config only (`biomancy-server.toml`). Refs: `BiomancyConfig.java`, `config/ServerConfig.java`.

| Key | Default | Effect |
|---|---|---|
| `recipes.doBioForgeRecipeProgression` | `false` | Bio-Forge shows only recipes the player has unlocked (client filter) |
| `trades.addTradesToVillagers` | `true` | Butcher and cleric trades |
| `trades.addTradesToWanderingTrader` | `true` | Wandering trader trades |
| `flesh-growth.primalEnergySupplyOfCradle` | `LIMITED` | `NONE`: cradle supplies 0; `LIMITED`: stored energy; `UNLIMITED`: infinite |

Nothing else is configurable: damage, chances, capacities, tick rates, loot weights (data file) and spread rules are
hard-coded or data-driven.

Progression (`client/gui/BioForgeScreenController.java`, `integration/BioForgeCompat.java`): recipes are unlocked by
`data/biomancy/advancements/recipes/**` (obtaining a trigger item), so the pack's advancement removal would leave
nothing to unlock them. With the mod `nerb` loaded (a jar is in the pack's `mods/`) the screen treats every player as
unlocked and rebuilds the Bio-Forge recipe collections itself (`mixin/client/ClientRecipeBookMixin.java`), so the key
has no effect.

## 2. Machines

### 2.1 Fuel

Refs: `util/fuel/NutrientFuelUtil.java`, `util/fuel/FuelHandler.java`, `util/fuel/IFuelHandler.java`.

| Fuel item | Units |
|---|---|
| Nutrients | 1 |
| Nutrient Paste | 5 |
| Nutrient Bar | 45 |
| Any other edible item with nutrition above 0 (all mods) | 2 |

All four fueled machines (Decomposer, Digester, Bio-Lab, Bio-Forge) hold 1000 units and one fuel stack. Every 8 ticks
the slot is drained into the buffer, as many whole items as fit. Cost per craft = the recipe's `nutrientsCost`, no
multiplier. Broken Decomposer, Digester, Bio-Lab and Bio-Forge items keep the stored fuel (`BlockEntityTag.Fuel`,
shown in the tooltip for Decomposer and Digester); slot contents drop.

### 2.2 Shared processing (Decomposer, Digester, Bio-Lab)

Ref: `block/base/MachineBlockEntity.java`, `block/base/MachineBlock.java`.

- Starts only if the output fits and fuel >= cost. Progress +1 per tick; -2 per tick while fuel < cost.
- Fuel and inputs are consumed at completion. Input change or full output cancels and resets progress.
- Redstone: 15 strength pulse for 2 ticks on completion; comparator reads 15 while crafting, else 0. No redstone control
  input.
- Automation sides: top = input, bottom (and no side) = output (insert denied), horizontal = fuel. Bio-Lab sides expose
  fuel plus the reactant slot.
- GUI reach 8 blocks.

| Machine | Slots (fuel / in / out) | Recipes | Time (ticks) | Cost (units) | Default if JSON omits |
|---|---|---|---|---|---|
| Decomposer | 1 / 1 / 6 | 184 (30 conditional) | 18 to 7540 | 1 to 7 (170 recipes cost 1) | 100 t, 1 |
| Digester | 1 / 1 / 2 | 47 | 180 to 750 | 1 (kelp 2) | 100 t, 1 |
| Bio-Lab | 1 / 4 + 1 reactant / 1 | 14 | 40 to 160 | 2 | 100 t, 2 |

**Decomposer** (`block/decomposer/DecomposerBlockEntity.java`, `crafting/recipe/DecomposerRecipe.java`): one
ingredient with a count, up to 6 outputs, each with a constant, uniform or binomial count. The result is re-rolled on
every fit check and again at completion (the cached result is never assigned), so with a nearly full output a craft can
cancel and restart at random.

**Digester** (`block/digester/`, `crafting/recipe/FoodNutritionIngredient.java`): consumes 1 item, outputs Nutrient
Paste; returns the crafting remainder, or a bowl for bowl foods, into the second output slot. Food-range recipes
(nutrition 0-1, 2-3, 4-5, 6-7, 8-9, 10+) accept any edible item of any mod, including Nutrient Paste and Nutrient Bar
(a bar gives 8 paste = 40 units).

**Bio-Lab** (`block/biolab/`): all ingredient counts must be present across the 4 slots plus 1 reactant. Serum and
compound recipes (ingredients -> time):

| Result | Reactant | Ingredients | Ticks |
|---|---|---|---|
| Organic Compound | Organic Vial | Bile, Nutrients | 40 |
| Healing Additive | Organic Compound | Regenerative Fluid, Bile | 40 |
| Corrosive Additive | Organic Compound | Withering Ooze, Bile | 40 |
| Genetic Compound | Organic Compound | Hormone Secretion, Nutrients | 80 |
| Exotic Compound | Organic Compound | 2 Exotic Dust, Mineral Fragment | 80 |
| Unstable Compound | Organic Compound | Volatile Fluid | 80 |
| Aging Serum | Genetic Compound | 2 Nutrients, Mineral Fragment, Corrosive Additive | 120 |
| Breeding Stimulant | Genetic Compound | Nutrients, any flower, Hormone Secretion, cocoa beans | 120 |
| Enlargement Serum | Genetic Compound | Nutrient Paste, Hormone Secretion, Healing Additive, Mineral Fragment | 120 |
| Rejuvenation Serum | Genetic Compound | Healing Additive, Nutrients, Corrosive Additive | 160 |
| Shrinking Serum | Genetic Compound | Exotic Dust, Healing Additive, 2 Corrosive Additive | 160 |
| Absorption Stimulant | Exotic Compound | Healing Additive, Exotic Dust, Mineral Fragment | 160 |
| Cleansing Serum | Exotic Compound | Corrosive Additive, Healing Additive | 160 |
| Insomnia Cure | Exotic Compound | sugar, Bile | 160 |

### 2.3 Bio-Forge

Refs: `block/bioforge/BioForgeBlockEntity.java`, `menu/BioForgeMenu.java`, `crafting/recipe/BioForgeRecipe.java`,
`init/ModBioForgeTabs.java`.

- Instant crafting GUI: pick a recipe, take the result; ingredients come from the player inventory (36 slots), fuel from
  the block. No processing time, no input or output slots, no output automation.
- Item capability: fuel slot on horizontal sides only.
- Up to 5 ingredients; 53 recipes (2 Dramatic Doors conditionals). Tabs: search, misc (18), blocks (26), machines (6),
  weapons (3). Tabs are a custom registry (`biomancy:bio_forge_tab`); recipes name one in `bio_forge_tab`.
- Cost 1 unit each, except Ravenous Claws 250.
- The "craftable" display check looks at only the first item of a tag ingredient.

## 3. Logistics and storage

### 3.1 Maw Hopper

Ref: `block/mawhopper/MawHopperBlock.java`, `MawHopperBlockEntity.java`.

- One slot of one stack. Places on any of 6 directions (sneak flips in/out); adjacent hoppers chain into a directed pipe
  with bends (vertex source / inner / sink). Waterloggable.
- Output: up to 16 items every 11 ticks into the block or entity item handler on the outgoing side (random entity if
  several).
- Input: only the source segment. Up to 16 items every 20 ticks from a handler on the ingoing side, else picks up one
  item entity there; item entities touching the mouth are absorbed immediately.
- No redstone lock, no filter. Empty-hand right-click takes the contents.

### 3.2 Tongue

Ref: `block/tongue/TongueBlockEntity.java`.

- Holds 3 items. When empty, every 36 ticks pulls up to 3 items (any type) from the block entity behind it (queried from
  its bottom side); 24 ticks later drops them in front as an item entity. Steady rate 3 items per 36 ticks.
- No item capability of its own, no redstone control. Empty-hand right-click takes the held items.

### 3.3 Storage Sac

Ref: `block/storagesac/`, `item/StorageSacBlockItem.java`, `inventory/itemhandler/HandlerBehaviors.java`.

- 15 slots, item capability on every side. Rejects items that cannot go in containers and items with a non-empty
  inventory capability (or more than 200 slots).
- Keeps contents when broken (creative break drops a filled item if not empty). The sac cannot go into other containers.
- As an item it works like a bundle: right-click in inventory inserts or extracts; 15 stacks of 64.
- Renders its top 5 items. Any facing; waterloggable.

### 3.4 Vial Holder

Ref: `block/vialholder/`. Wall block, 5 slots of 1 serum each, hand insert/extract by click position. No item
capability (no automation). Contents drop on break.

### 3.5 Fleshkin Chest

Ref: `block/fleshkinchest/`, `block/ownable/OwnableContainerBlockEntity.java`, `permission/`.

- 42 slots. Owner = placer (or the `OwnerUUID` carried by the item). Ranks none < default < admin < owner, up to 10
  listed users; creative players pass every check. **No in-game way to add users** (no caller of `addUser`).
- Unauthorized right-click: 60 % bite (4 damage to the player, 2 to other entities in front, bypasses armor), else angry
  particles.
- Only admin, owner or creative can break it (destroy progress 0 for others). Explosions do not destroy it.
- No item capability and not a vanilla container -> hoppers and pipes cannot access it. Comparator output works.
- Contents drop when broken (no shulker-style retention).
- Creative tab carries a dev item named `[TEST/other_owner]` with a nil owner.

### 3.6 Fleshkin Pressure Sensor

Ref: `block/ownable/OwnablePressurePlateBlock.java`, `block/property/UserSensitivity.java`.

Pressure plate for living entities. Mode `friend` (default): signal 15 only if an authorized entity stands on it. Mode
`enemy`: signal 15 only if an unauthorized one does. Sneak + right-click by an authorized user toggles. Only
admin/owner/creative can break it; pistons cannot move it. Keeps owner and user list as an item.

## 4. Primordial Cradle

Refs: `block/cradle/PrimordialCradleBlock.java`, `PrimordialCradleBlockEntity.java`, `SacrificeHandler.java`,
`tribute/Tributes.java`, `tribute/MobEffectTribute.java`.

### 4.1 Feeding

- Right-click inserts 1 item; item entities inside the cradle are consumed up to the whole stack. Containers (bucket,
  bottle) are returned. A Living Flesh item entity with no thrower is ignored for its first 80 ticks.
- No item capability (hoppers cannot insert; dropped items work).
- Refused: `#biomancy:cannot_be_eaten_by_cradle` (dragon egg, spawner, heart of the sea, name tag, music discs, elytra,
  netherite scrap/ingot/block, shulker boxes, optional armor/tool tags), shulker boxes, Fleshkin Chest, Storage Sac, any
  tiered item, any vanishable item, anything enchanted, Tetra items.
- Full = biomass >= 100 (capped at 100) and life energy >= 100 (uncapped).
- Start values: success 0, hostile 100, anomaly 5, disease 0.
- An item with neither biomass nor life energy is a pure modifier: always accepted, no limit, applied once per item. An
  item with biomass or life energy is accepted only while it can still add one of them.
- Any item with no tribute value (and no matching potion or food effect) counts as success -99, disease +5,
  hostile +20 per item.

### 4.2 Tribute values

| Item | Biomass | Life | Success | Disease | Hostile | Anomaly |
|---|---|---|---|---|---|---|
| Exotic Flesh Mix | 20 | 20 | 19 | 6 | -12 | |
| Primordial Core | 80 | | 64 | 50 | | 100 |
| Living Flesh | 10 | 10 | 40 | | | 55 |
| Bloomberry | | 20 | 10 | | | 20 |
| Healing Additive | | 55 | 1 | -5 | -10 | |
| Regenerative Fluid | | 5 | | | -1 | |
| `#biomancy:raw_meats` | 20 | | 16 | 5 | -5 | |
| Flesh Bits, Sinew (each) | 5 | | 2 | | -2 | |
| Rotten flesh | 10 | | -10 | 20 | | |
| Nether star | | 15000 | | 100 | 100 | |
| Totem of undying | | 2500 | 100 | | -500 | |
| Golden apple | | | 10 | | -100 | |
| Enchanted golden apple | | 15 | 40 | | -200 | |
| Rabbit foot | | | 1000 | | -50 | 50 |
| Ender pearl | | | | | 50 | 50 |
| Cake | | | | 10 | -80 | |
| `#biomancy:cooked_meats` | | | -999 | | | |
| Spider eye | | | 10 | 10 | -5 | |
| Fermented spider eye | | | -10 | | -10 | |
| Toxin Gland | | | -5 | 50 | | |
| Volatile Gland | | | -5 | 20 | | |
| Bile Gland | | | | -5 | -20 | |
| Bone Marrow | | | 5 | -20 | -10 | |
| Withered Bone Marrow | | | -30 | -40 | | |
| Fang, Claw | | | 5 | | 5 | |
| Bone | | | 3 | -10 | | |
| Other `#forge:bones` | | | 5 | -5 | | |
| Bone meal | | | 1 | -1 | | |
| Elastic Fibers, Tough Fibers | | | | 1 | | 1 |
| Tetra dragon sinew (Tetra only) | 20 | 25 | 20 | | 20 | 30 |

Effect bonus, added to the row above (`MobEffectTribute`), per effect level: potions (drinkable, splash, lingering):
instant health, regeneration, health boost -> life +60; hunger, wither, poison, nausea, Corrosive Acid -> disease +15;
luck -> success +50. Foods with effects use the same values x effect chance x 0.25 (golden apple -> life +30).
`raw_meats` and `cooked_meats` are data tags (`data/biomancy/tags/items/`); cooked meats outside the tag count as the
-99 default.

### 4.3 Outcome

81 ticks after becoming full, roll success (`success` as a percentage). Then the sacrifice state resets. L = life
energy / 100 (>= 1).

| Roll | Result | Primal energy gained |
|---|---|---|
| Success, then anomaly roll (`anomaly` %) | Primordial blob: hungry with chance `hostile` %, else passive; no tumors; home radius 32 | 4096 x L |
| Success, no anomaly, `hostile` < -420 | Legacy Flesh Blob; home radius 24 | 2048 x L |
| Success, no anomaly | Flesh Blob, or Hungry with chance `hostile` %; tumors: each of 7 with chance `disease` %; radius 24 | 2048 x L |
| Failure | Spikes: living entities in a 3x3x3 box take 8 x (1 - d^2/2.25), min 0.5, bypass armor; veins spread and nearby veins are charged | 3072 x L |

In every outcome the block below becomes Malignant Flesh **only if it is replaceable** (replaceable material, which
includes air, water and plants, or `#biomancy:flesh_replaceable`). The cradle drops with its energy, mound values and
sacrifice state (`data/biomancy/loot_tables/blocks/primordial_cradle.json`).

### 4.4 Mound

Refs: `world/mound/`, `world/spatial/SpatialShapeManager.java`, `event/MobSpawnHandler.java`.

- Placing/loading a cradle registers a persistent virtual "mound" shape (spheres and chambers; main spire radius at
  least 14, 2 sub-spires; height and lean from biome temperature and humidity, up to build height minus sea level).
  Removed with the block.
- **Natural, chunk-generation, patrol and event spawns are denied for every mob that intersects a mound shape.**
  Spawners and eggs are unaffected. Independent of the energy config.
- Chamber decorators (weights): none 10, primal flesh pillars 25, malignant pillars 15, orifice pillars 5, orifice combs
  7, bone block pillars 17. The cradle chamber's four lower parts always use orifice combs.

## 5. Injector, Bio-Extractor, serums

### 5.1 Bio-Injector

Refs: `item/injector/InjectorItem.java`, `InjectionScheduler.java`, `util/CombatUtil.java`,
`init/CommonSetupHandler.java`.

- Durability 200. Holds up to 16 serums of one type, chosen in a radial menu (key).
- Use on a living entity (replaces the entity's own interaction), or sneak + right-click for self. Cooldown 25 ticks;
  the injection lands after 8 ticks.
- Armor check, rolled at scheduling (also for self): success chance = fraction of a 20-damage hit that passes the
  target's armor and toughness + 7.5 % per Piercing level. Unarmored = 100 %; full diamond about 40 %.
- Failure: -2 durability, 50 tick cooldown. Success: -1 durability, consumes 1 serum (not in creative), 0.5 "sting"
  damage unless Anesthetic Touch. No empty vial is returned.
- Dispenser: injects the first living entity in front; success costs 2 durability, an armor failure 2; unusable at
  1 durability left.
- Enchants: Piercing, Anesthetic Touch, durability enchantments.

### 5.2 Serums

Stack size 8, colored vials. Refs: `serum/`, `init/ModSerums.java`, `entity/MobUtil.java`.

| Serum | Targets | Effect |
|---|---|---|
| Aging | baby mobs, guardians, tadpoles; not self | baby -> adult (clears forced age); guardian -> elder guardian; tadpole -> frog |
| Rejuvenation | adult mobs, elder guardians, frogs; not self | mob -> baby; ageable mobs get forced age -24000 (stay babies); elder guardian -> guardian; frog -> tadpole |
| Enlargement | mobs, players | slime/magma cube size +1 (at 25, takes its health as explosion damage); flesh blob +1 (at 10, same); small armor stand -> normal; others: Pehkui scale +0.25 to max 2.0, **nothing without Pehkui** |
| Shrinking | mobs, players | slime and blob size -1 (min 1); armor stand -> small; others Pehkui -0.25 to min 0.25, nothing without Pehkui |
| Breeding Stimulant | adult animals; not self | Fertility II for 280 ticks: every 40 ticks resets breeding age and sets love mode again |
| Absorption Stimulant | any living, self | +8 absorption health, stacks without limit |
| Insomnia Cure | players only | self use needs > 59976 ticks since rest ("not sleepy" otherwise; no check when injected by another); resets the rest stat; Drowsy 4800 t, Darkness 200 t, Blindness 400 t |
| Cleansing | any living, self | removes all effects and absorption, resets Pehkui size, cures zombie villagers at once, wither skeleton -> skeleton, clears forced age; players get 40 exhaustion |

Adrenaline Serum: **unregistered** class (would give Adrenaline Rush II for 3000 ticks).

### 5.3 [PH] Bio-Extractor and [PH] Essence

Untabbed. Refs: `item/BioExtractorItem.java`, `item/EssenceItem.java`.

- Durability 200; use on an entity or self (key), or by dispenser. Same armor check with the extractor's stack
  (Piercing counts if present but is not offered at the table); failure by a player -2 durability.
- Success: 1 to 1 + Looting Essence items holding entity type, name, UUID and player flag; 0.5 sting unless Anesthetic
  Touch; Essence Anemia 2400 ticks (blocks further extraction).
- Essence has no registered consumer (only the unregistered voice box block reads it).

## 6. Tools and weapons

Refs: `item/weapon/`, `item/livingtool/`, `init/ModTiers.java`, `init/ModItems.java`.

| Item | State | Damage / speed | Durability | Repair | Enchantability |
|---|---|---|---|---|---|
| Despoil Sickle | tabbed | 12 / 1.0 | 250 | Primal Flesh block | 14 |
| Ravenous Claws | tabbed (empty and full) | see 6.1 | none (nutrients) | not repairable | 15 |
| [WIP] Toxicus | untabbed | 14 / 0.7 | 1650 | Living Flesh | 14 |
| [WIP] Bile Spitter | untabbed | projectile | 2031, never spent | - | - |
| [Dev Tool] Arm Cannon | untabbed | projectiles | 2031, never spent | - | - |

The `BONE` tier (repair by bones or 4 Bone Fragments) is used by no item.

**Despoil Sickle** (`DespoilingSwordItem`): a sword with a built-in +1 Despoil level (stacks with the enchantment, III
-> 4). A hit costs 5 durability; each Despoil loot event costs 1 more and removes the "nothing" entry (section 12.3).

### 6.1 Ravenous Claws

Nutrient-powered, never takes durability damage. Capacity 250 nutrients, blood charge max 50.

| State | Attack damage (total) | Reach | Attack speed |
|---|---|---|---|
| Broken (0 nutrients; also on a key press at 1) | 1 | -0.5 | 4.0 |
| Dormant | 3 | 0 | 4.0 |
| Awakened (needs charge) | 5 | +0.5 | 4.0 |

- Feeding: right-click food onto the claws (or claws onto food) in the inventory; one item per click, only if its full
  value fits. Values are the machine fuel values (1 / 5 / 45 / food 2).
- Key toggles dormant <-> awakened; the client refuses the key at 0 charge. Charge 0 -> dormant.
- Dormant hit: -1 nutrient. A hit at >= 90 % attack strength ignores hurt immunity time and has a 1/12 chance of Bleed
  (20 s). A killing hit adds 5 charge.
- Awakened hit: -1 charge (no nutrient). Full-strength hit: 1/5 chance of Bleed (20 s) and, if the target's Bleed level
  is below II, a blood burst of 10 % of target max health (bypasses armor, magic and enchantments).
- Mining costs 1 nutrient per non-instant block in either working state (broken: free, speed 1). Mining speed: cobweb
  and leaves 15, wool 5, plants 1.5. Harvests cobweb and leaves. Shears shearable entities (Fortune applies). No sweep
  attack.
- Enchanting: weapon and Biomancy categories; Fire Aspect and Flame excluded; not damageable (no durability
  enchantments).

### 6.2 Weapons marked WIP or dev

- **Toxicus**: full-strength hit adds Armor Shred (80 t, stacking); critical hit adds Corrosive Acid I and Armor Shred
  II (80 t); rewrites the hit's death message to corrosive acid; replaces the sweep particles (no vanilla sweep visual).
- **Bile Spitter**: hold and release fires one corrosive projectile; no ammo, no cost, charge time ignored.
- **Arm Cannon**: right-click fires the selected projectile (radial menu); Power +0.6 damage per level, Punch adds
  knockback.

| Projectile | Damage | Speed | On hit |
|---|---|---|---|
| Sharp Tooth | 5 | 1.75 | knockback from Punch |
| Withershot | 8 | 0.8 | Wither II 800 t, heals shooter 5 on kill, explosion power 1 (mobGriefing) |
| Corrosive | 4 | 1.5 | Corrosive Acid 4 s + Armor Shred 7 s if not already corroded |
| Acid Blob / Falling Acid Blob | 2 | 1.2 / 0.1 | as Corrosive; on blocks places an **acid source** if the space is replaceable and the block below is sturdy or acid; removes flesh veins |
| Bloomberry | none | 1.25 | plants bloom, flesh or veins (11.2) |

Inaccuracy is converted twice, so these fire with inaccuracy 0.9 to 0.92 instead of 0.08 to 0.1 (`ModProjectiles`).

**Unregistered**: Tooth Gun (6 ammo, 3 Nutrient Paste per reload), Withershot gun, Control Staff, the living sword
class, generic claws, `MaxAmmo` and `QuickShot` enchantments, Fleshkin and Boomling mobs, voice box, neural interceptor,
ownable door and trapdoor.

## 7. Status effects

Nine are registered (`init/ModMobEffects.java`). Curable by milk: Drowsy only. Refs: `statuseffect/`, mixins in 12.1.

| Effect | Type | Behavior | Sources |
|---|---|---|---|
| Corrosive Acid | harmful | every 8 t: 2 x level damage (+0.5 wet), ignores hurt immunity, armor applies, armor durability loss x1.2; makes the entity water-sensitive; zombie -> skeleton, zombie horse -> skeleton horse with chance 10 % + 5 % x level (+15 % wet) per tick event | acid fluid, acid projectiles, Create open pipe, Withered Bone Marrow, Toxicus crit |
| Armor Shred | harmful | armor -1 per level; reapplying adds a level, max 20 | with acid, Withered Bone Marrow, Toxicus |
| Bleed | harmful | every 40 t: 1 x level damage, bypasses armor/magic/enchantments; sprinting +200 t per tick event, sneaking -200 t; removed by Regeneration or Instant Health; max II | Ravenous Claws |
| Fertility (`libido`) | neutral | adult animals: every 80 >> amplifier ticks, breeding age 0 and love mode | Breeding Stimulant |
| Drowsy | neutral | phantoms cannot attack the holder | Insomnia Cure |
| Despoil | beneficial | despoil loot level = amplifier + 1 | no source in the jar |
| [PH] Essence Anemia | harmful | blocks essence extraction | Bio-Extractor |
| Adrenaline Rush (no lang name) | beneficial | per level: +4 attack damage, +22.5 % speed, +17.5 % attack speed; on expiry Adrenal Fatigue II 3000 t | no source (serum unregistered) |
| Adrenal Fatigue (no lang name) | harmful | per level: -4 damage, -22.5 % speed, -12.5 % attack speed; every 20 t exhaustion 0.05 x level and +40 time since rest; eating `#biomancy:sugars` cuts (nutrition^2 / 2 + 4) s | expiry of Rush |

Stacking (`mixin/MobEffectInstanceMixin.java`): when Armor Shred or Bleed is applied over itself the new amplifier is
max(old, new) + 1, capped.

## 8. Enchantments

Ref: `init/ModEnchantments.java`, `enchantment/`. Neither overrides the vanilla flags: **not treasure, tradeable,
discoverable**, allowed on books -> enchanting table, librarian trades and random-enchant loot. Max-level books are in
the creative tab.

| Enchantment | Rarity | Max | Table cost (min to max) | Category (accepted items) | Slots | Incompatible |
|---|---|---|---|---|---|---|
| Despoil | rare | III | 15 + 9(l-1) to +50 | `biomancy_weapon`: swords, Biomancy claws, **all axes**, `#forge:tools/knives` | both hands | Silk Touch |
| Anesthetic Touch | rare | I | vanilla default (11 to 16) | `biomancy_syringe`: Bio-Injector, Bio-Extractor | main hand | none |

## 9. Food items

Ref: `init/ModFoods.java`, item classes in `item/`. Saturation = nutrition x modifier x 2. Stack size 64.

| Item | Nutrition / modifier | Flags | On eating |
|---|---|---|---|
| Nutrient Paste | 1 / 0.2 | | "cures effects" call that matches no vanilla or Biomancy effect (only effects that list the paste as curative) |
| Nutrient Bar | 9 / 1.8 | | same |
| Bloomberry | 1 / 0.2 | | applies **one random potion from the whole potion registry** (all mods) |
| Bile Gland | 1 / 0.2 | meat | - |
| Toxin Gland | 2 / 0.8 | meat, always edible | Poison II 1400 t; 80 % Nausea 150 t |
| Volatile Gland | 2 / 0.8 | meat, always edible, fast | explodes on the eater, power 3 - 1.5 x armor coverage (mobGriefing); then 0.5 + 2.5 x coverage damage; if the eater dies: 1 to 6 Flesh Bits and a cloud of its effects |
| Bone Marrow | 1 / 0.2 | drink, 40 t, ignores hunger bar | removes Hunger |
| Withered Bone Marrow | 1 / 0.2 | same | Corrosive Acid 40 t, Armor Shred 100 t; removes Hunger |

Flesh Bits and Living Flesh are not edible. There is no throwing use for the Volatile Gland.

## 10. Mobs

Refs: `entity/fleshblob/`, `entity/ai/goal/`, `init/ModEntityTypes.java`.

| Mob | Category | Max health | Armor | Attack (size n) | Class |
|---|---|---|---|---|---|
| Flesh Blob, Legacy Flesh Blob | creature | 10n | 0.5n | none | adulterated eater (identical behavior) |
| Hungry Flesh Blob | creature, enemy | 10n | 1.25n | n | adulterated hungry |
| Primordial Flesh Blob | monster | 15n | n | none | primordial eater |
| Primordial Hungry Flesh Blob | monster, enemy | 20n | 2n | 2n | primordial hungry |

Speed 0.2 + 0.01n; size 1 to 10; scale 0.5 + 0.25n; XP = size. Eggs and other `finalizeSpawn` spawns start at size 1.
Cradle spawns skip `finalizeSpawn` and size update, so until they grow or reload they keep base attributes (hungry
attack 2, primordial hungry attack 4).

Common: never despawn (also persist in Peaceful), no spawn placements or natural spawns, hop movement, can be petted
with an empty hand, dance near a playing jukebox until hurt, panic when burning or freezing, `#biomancy:fleshkin`.

**Eating and growth** (`EaterFleshBlob`, `EatFoodItemGoal`): picks up item entities only on every 100th tick (vanilla
mob pickup, so `mobGriefing` applies) or takes food by right-click. Holds one food; eats it with the per-tick chance
below, running the item's own eat effect. If hurt it heals nutrition x 1.25 (meat) or x 0.75; at full health it grows
one size (full heal) with chance 0.4 + nutrition x 0.05 (meat) or x 0.025. Held food always drops.

| Mob | Eat chance | Attacks | Avoids | Item search |
|---|---|---|---|---|
| Flesh / Legacy | 0.01 | - | players (6), villagers (16), primordial blobs (16) | edible, 8 |
| Hungry | 0.1 | attacker, primordial blobs, players, animals, villagers | golems | edible, 8 |
| Primordial | 0.05 | - | golems | meat or tribute items, 12 |
| Primordial Hungry | 0.25 | attacker, non-primordial blobs, players, **every non-primordial mob** | golems | meat or tribute items, 12 |

**Cradle use** (primordial blobs, `UsePrimordialCradleGoal`): they put Living Flesh, Exotic Flesh Mix, rotten flesh or
spider eyes (whole stack) in the off hand, walk to a non-full cradle (24 horizontal, 8 vertical), insert it and then,
if still not full, **add 5 free Exotic Flesh Mix**.

**Death** (primordial blobs only, `remove` on kill, not when burning or freezing): places on its block, else on the
first horizontal neighbor that accepts: veins with charge 2 x size (extra spread chance size/10); on existing veins,
spread all faces and +1 neighbor charge, or if none can spread, replace with a Malignant slab (size < 5) or block; a
half slab becomes a full block.

**Drops** (`data/biomancy/loot_tables/entities/`): base table = 1 Living Flesh (+0 to 1 per Looting) plus a player-kill
pool of uniform -4 to 1 (about 10 % for one more, before Looting); sizes 2 to 10 add size - 1 Living Flesh. All five
types use the same values.

## 11. Blocks with behavior

### 11.1 Flesh materials

Flesh blocks: hardness/blast 3/3, packed 6/12, bony (pillar, chiseled, ornate, spike, ladder, gate) 4/6; mined with a
hoe. Blocks built on these properties allow mob spawning **only for `#biomancy:fleshkin`**. Full flesh blocks and the
orifice sustain only Biomancy's flesh plant type (`init/ModBlocks.java`, `block/FleshBlock.java`).

### 11.2 Spread (M1 to M5)

Refs: `block/veins/FleshVeinsBlock.java`, `MalignantFleshSpreaderConfig.java`, `world/PrimordialEcosystem.java`,
`block/bloom/BloomBlock.java`, `block/SpreadingMembraneBlock.java`. "Replaceable" = replaceable material or
`#biomancy:flesh_replaceable` (clay, sand, gravel, snow, leaves, natural logs, dirt tag, path, farmland, moss, vine,
melon, pumpkin, flowers).

**Malignant veins** (M1). Charge 0 to 15; random ticks only while charged, and each tick acts with 50 %.

- Feeding: meat item entities inside add nutrition per item, as many items as needed to reach 15.
- Charge below 2: takes 1 energy from a covering cradle mound.
- Charge 2 or more: converts with chance charge/20 + (vein neighbors/6) x 0.5.
  - One face, outside chambers: with 3+ vein neighbors the covered block, if replaceable, -> Malignant Flesh (already
    flesh -> Primal Flesh one block deeper). Natural logs -> bone block or Primal Flesh at any neighbor count. If
    nothing converted and 3+ neighbors: the vein may become a Malignant slab (cell border) or a Primal Bloom (cell core,
    light > 5, no bloom within 4, 8 clear blocks, chance up to 30 %).
  - 2 or 3 faces -> Malignant stairs; 4+ -> Malignant block (blocked within 2 of a bloom).
  - Inside a mound chamber: destroys replaceable blocks (+15 energy) and wrong pillar material (+30), builds
    decorations, membranes between chambers, Bloomlights where light < 5, and a flesh layer 2 blocks out.
- Spread: charge > 4 spreads from all faces (cost 2 per vein placed); else one random spread (cost 2). Slabs and stairs
  upgrade to full blocks with 25 %. No placement with 4+ vein neighbors within 2.
- Charge sharing to veins in the 26 neighbors; in a mound it also draws energy to charge neighbors.
- Bug: charge transfer **sets** the neighbor's charge to the transferred amount instead of adding it
  (`increaseCharge`).
- Attach to any full face plus path, farmland, vine; never to bloom or primal membrane. Drop themselves (faces) only
  with shears or Silk Touch. Water and acid can occupy or replace them.

**Primal Bloom** (M2). Ages 0 to 7 (5 visual stages). Needs a non-solid block in front and flesh support. Grows with
chance 1 / (27 - veins in the 26 neighbors); 6 -> 7 every random tick. At 7 the next random tick resets it and fires a
Bloomberry toward a point 8 blocks ahead, +-6 sideways. Impact: slab/stairs -> Malignant block; on primal/malignant
flesh 70 % a new bloom (none within 4); else veins -> Primal Flesh or converted, or new veins with charge 15. Harvest
at age 6 (1 berry) or 7 (1 to 2): empty hand, 1 damage, reset. Light 10 / 12 at ages 6 / 7. **Breaking drops nothing.**
Crop growth events fire.

**Primal membrane** (M3). Random tick, 50 %: picks a random adjacent-cube position that is air, veins or replaceable
inside a covering mound and outside every chamber; for 4 energy places membrane (2+ chamber neighbors) or Malignant
Flesh plus charged veins. It builds walls around chambers; it does not fill them.

**Blob death** (M4): section 10. **Cradle** (M5): section 4.3.

### 11.3 Membranes

`block/MembraneBlock.java`. Fall damage x0.2; pathfinding treats them like honey; skylight passes; tagged
`impermeable` (no fluid drips) and Create `windmill_sails`.

| Membrane | Passes |
|---|---|
| Impermeable | nothing |
| Baby-permeable | baby living entities |
| Adult-permeable | non-baby living entities, players included |
| Primal (spreading) | living, not undead, not golem |
| Undead-permeable | undead |

Item entities collide with all of them.

### 11.4 Acid fluid, bucket and orifice (A1)

Refs: `fluid/AcidFluid.java`, `init/ModFluids.java`, `block/orifice/OrificeBlock.java`.

- Density and viscosity 1024, slope distance 2, level drop 2 per block. Bucket stacks to 1. Flows into and destroys
  veins.
- Every 5 ticks any living entity inside gets Corrosive Acid 4 s + Armor Shred 7 s (if not already corroded). No item
  damage.
- Random tick: 40 % chance of 3 attempts on nearby positions (ends at the first air block). Each, 90 %: weathering
  copper +1 stage, or destroy `#biomancy:acid_destructible` (leaves, moss block, vine, flowers), or erode grass block ->
  dirt, cobblestone -> gravel, stone bricks / deepslate bricks / deepslate tiles / polished blackstone bricks / nether
  bricks -> cracked; flowing level > 2 also removes veins. **Plain stone, deepslate and blackstone are not affected.**
- Contact: water -> calcite (acid source) or diorite; lava -> obsidian (source) or diorite.
- **Primal Orifice**: ages 0 to 2, advances on 33 % of random ticks. Full: 50 % of those ticks drips a falling acid
  blob if the space below is free (resets) -> new acid sources. A bucket on a full orifice returns an acid bucket.

### 11.5 Other blocks

| Block | Behavior | Ref |
|---|---|---|
| Flesh Spike | 1 to 3 per block, any face; contact damage = spikes (+0.5 unless moving along its facing), bypasses armor, slows; items unaffected. Upward spikes: fall damage on distance + 2, x(1 + 0.5 x spikes) | `block/fleshspike/` |
| Flesh Door, Wide Flesh Door | hand and redstone; 3 depth positions; wide version opens its pair; Quark double-door opt-out tag | `FleshDoorBlock`, `FullFleshDoorBlock` |
| Iris Door | 1 block, any axis, hand and redstone; climbable when open and vertical above a ladder or iris door | `IrisDoorBlock` |
| Fence, gate | fence connects to solid sides, gates and fleshy fences only | `FleshFenceBlock` |
| Slabs | six directions | `DirectionalSlabBlock` |
| Tendon Chain | climbable; placing on a chain extends it up to 7 blocks away | `FleshChainBlock`, `item/FleshChainBlockItem` |
| Bio-lanterns (3) | light 15, standing or hanging, waterloggable, broken by pistons | `FleshLanternBlock` |
| Bloomlight | light 15 | `ModBlocks` |
| Banner pattern | "mascot" item with 3 patterns | `init/ModBannerPatterns` |

### 11.6 Items acting on the world

- **Bio-Alchemical Fertilizer** (`item/FertilizerItem.java`), consumed per use: bonemealable with an age property ->
  max age at once; other bonemealables -> one bone meal action; dirt with air above -> grass block; chorus flower ->
  full plant; sugar cane and cactus -> 3 growth steps (max height 9); other plants with age -> max; other random-ticking
  plants -> scheduled tick. Calls blocks directly, without Forge's bone meal event.
- **Unstable Compound**: a dropped stack that hits the ground after falling > 1 block explodes, power 0.5 + 1.5 x
  count/64, doubled if destroyed by fire (fall condition still applies); `mobGriefing` controls block damage.
- **Gift Sac** (untabbed): overflow container created when a fixed-size inventory loads more entries than it has slots;
  right-click returns the items.
- **[WIP] Primordial Index** (guide book, untabbed): opens a Modonomicon book; without Modonomicon, the advancements
  screen.

## 12. Global changes

### 12.1 Mixins (`mixins.biomancy.json`: 18 common, 5 client)

| Mixin | Vanilla change |
|---|---|
| `LivingEntityMixin` | `isSensitiveToWater` true while corroded |
| `MobEffectInstanceMixin` | amplifier stacking, only for effects marked stacking (Biomancy's) |
| `PhantomMixin` (on `LivingEntity.canAttack`) | phantoms cannot attack Drowsy targets |
| `PlayerMixin` | corrosive damage wears armor x1.2; items implementing a sweep listener cancel `sweepAttack` |
| `ServerLevelMixin` | adds a per-dimension cellular noise field (vein patterns) |
| `AgeableMob`, `ArmorStand`, `Biome`, `DamageSource`, `IntegerProperty`, `LivingEntity`, `MobEffectInstance`, `Mob`, `Slime`, `SwordItem`, `Tadpole`, `TextureSlot`, `ZombieVillager` accessors | access only |
| client `ClientPackListenerMixin` | refresh Bio-Forge screen on recipe packets |
| client `ClientRecipeBookMixin` | only with `nerb`: rebuild recipe collections from Bio-Forge recipes (replaces the maps it writes) |
| client `PlayerRendererMixin` | custom arm poses |
| client `RecipeCollectionAccessor`, `ScreenMixin` | access; tooltip decoration |

### 12.2 Events (`event/`)

- Every living entity tick: acid-contact check.
- `CheckSpawn` (high priority): mound spawn denial (4.4).
- Item entity hits ground: Unstable Compound.
- Entity interaction with injector or extractor: item use replaces the entity's interaction (multipart parents too).
- Critical hit -> weapon callback. A knockback-cancel capability is attached to all living entities; nothing enables it.
- Registry remaps for old Biomancy ids (`init/MigrationHandler.java`).

### 12.3 Loot modifiers

Refs: `loot/`, `data/biomancy/loot_modifiers/`, `data/forge/loot_modifiers/global_loot_modifiers.json`.

**Despoil** (non-baby victim, player-kill condition): level = max of the Despoil level on either hand of the killer
entity and the Despoil effect. With **both hands empty**, 5 % for level 1. One weighted roll per level over the parts
the victim's tags allow: claw 150, fang 140, toxin gland 75, sinew 70, withered marrow 65, volatile gland 50, marrow 45,
bile gland 40 (at most once), nothing 15 (removed when a Despoil Sickle is held), and **Echo Shard 10 from the Warden**.
Counts: fang, claw, withered marrow 1 to 2 + Looting; sinew, toxin, volatile, marrow, echo shard 1 to 1 + Looting; bile
gland 1. Weights are JSON.

**Cat morning gift**: each gift entry except phantom membrane: black cats 25 % -> 1 to 2 claws or fangs; others 10 % ->
1 Flesh Bits, claw or fang. A string entry has 20 % to add Biotic Matter. No config.

### 12.4 Trades

`init/ModVillagerTrades.java`; added to the vanilla pools, price multiplier 0.05.

| Trader, level | Trade (max uses) |
|---|---|
| Butcher 1 | 12 emeralds -> fang (16); 10 -> claw (16) |
| Butcher 2 | 4 sinew -> 1 emerald (8); 2 bile gland -> 1 (8) |
| Butcher 3 | 4 marrow -> 1 (12) |
| Butcher 4 | 2 -> Flesh Bits (12); 2 -> Bone Fragments (12) |
| Butcher 5 | 20 -> withered marrow (8); volatile gland + 4 emeralds -> 4 gunpowder (8) |
| Cleric 3 | 4 vials -> 1 (12) |
| Cleric 4 | 1 bile -> 2 emeralds (12) |
| Cleric 5 | toxin gland + 4 emeralds -> 4 Toxin Extract (8) |
| Wanderer, generic | 2 -> 4 Exotic Dust (16); 2 -> Flesh Spike (16); 1 Nutrient Bar -> 2 emeralds (8) |
| Wanderer, rare | 10 -> Insomnia Cure (8); 10 -> Exotic Flesh Mix (5) |

### 12.5 Brewing, compost, dispensers, data

- Brewing (`init/ModRecipes.java`, exact drinkable potion NBT only): Awkward + Toxin Extract -> Poison; Mundane +
  Toxin Gland -> long Poison; Thick + Toxin Gland -> strong Poison; Poison (normal or strong) + Withering Ooze ->
  Harming (matching strength).
- Composter: Biotic Matter 25 %.
- Dispenser behaviors: Bio-Injector, Bio-Extractor.
- Tags added to vanilla/Forge: `forge:tools` (injector, extractor), `forge:tools/claws`, `forge:tools/swords` (sickle,
  Toxicus), `forge:chests`, `forge:shulker_boxes` (lists vanilla boxes), entity `forge:bosses` and `forge:golems`,
  vanilla block shape tags, `mineable/hoe`.
- Vanilla-namespace recipes: 12 stonecutting.
- Advancements: a Biomancy tree, recipe unlocks and a `biomancy:sacrificed_item` trigger (inert without advancements).

## 13. Integrations

| Mod | Behavior | In the pack's `mods/` |
|---|---|---|
| JEI | 4 categories (decomposing, digesting, bio-brewing, bio-forging) with catalysts and GUI click areas; recipe transfer for all but the Bio-Forge | yes |
| Create (>= 0.5.1) | open-ended pipe with acid: every 5 t acid effect to uncorroded entities, copper ages 5.7 % per block; contraption interaction for the 3 doors; 4 compacting recipes (flesh, packed x2, malignant from veins); movable-collider and sail tags | yes |
| GeckoLib | required (3.1.39 to < 4.0) | yes |
| Dramatic Doors | 2 conditional tall flesh door recipes | yes |
| `nerb` | recipe collection overwrite, progression ignored (section 1) | yes |
| Quark | `non_double_door` tag | yes |
| Pehkui | player and mob size serums | no |
| Modonomicon | guide book | no |
| Tetra | cradle refuses modular items; dragon sinew tribute | no |
| JER | empty plugin | - |

## 14. Unfinished, dev-only and unreachable content

| Content | State |
|---|---|
| Toxicus, Bile Spitter, Primordial Index | `[WIP]`, untabbed |
| Bio-Extractor, Essence, Essence Anemia | `[PH]`; items untabbed; extractor works if given by command |
| Arm Cannon | `[Dev Tool]`, untabbed |
| Fleshkin Chest `[TEST/other_owner]` variant | in the creative tab |
| Gift Sac | untabbed, internal |
| Despoil effect, Adrenaline Rush, Adrenal Fatigue | registered, no source |
| Unstable Compound | craftable, no recipe use (explodes when dropped) |
| Classes listed in 6.2 and 5.2 | unregistered |

Upstream quirks found: vein charge transfer overwrites (11.2); Decomposer result re-roll (2.2); projectile inaccuracy
converted twice (6.2); cradle-spawned blobs keep unscaled attributes (10); nutrient items "cure" nothing (9).

## 15. Merge relevance

| System | Biomancy behavior that touches or duplicates it |
|---|---|
| Acid | own fluid, bucket, effect and block erosion; unlimited new sources from orifices; Create pipe effect |
| Potions and effects | 5 brewing recipes (a second route to Poison and Harming); 9 effects; stacking mixin; random-potion berry draws from all mods' potions; cradle reads potion effects; serums are a separate non-brewing delivery system |
| Food | 8 edible items; any mod food is machine fuel (2 units) and Digester input; cradle and veins consume meat; blobs eat any dropped food; `#biomancy:sugars`, `raw_meats`, `cooked_meats` are own lists |
| Enchantments | 2 table/trade/loot enchantments; Despoil accepts all swords, axes and knives (Farmer's Delight tag) |
| Fuel | separate nutrient unit system (1/5/45/2), stored in machines and living tools; no Forge energy, no furnace fuel |
| Storage and logistics | Storage Sac (portable 15 slots), Fleshkin Chest (42, owner-locked, no automation), Maw Hopper, Tongue, Vial Holder |
| Ownership and protection | own owner/user permission system; explosion-proof chest; owner-only pressure sensor |
| Villagers and traders | butcher, cleric, wandering trader entries (config); cleric buys vials and bile |
| Loot and mobs | global despoil modifier on player kills (including 5 % bare-handed), Warden Echo Shards, cat gift replacement (no config) |
| Mob conversion and breeding | serums force baby/adult, permanent babies, instant zombie villager cure, repeat breeding; acid turns zombies into skeletons |
| Worldgen and spawns | no features, structures or natural spawns; cradle mounds suppress natural spawning; flesh blocks block non-fleshkin spawns; M1, M2, M4 spread without a cradle |
| Farming | fertilizer maxes crops in one use without the bone meal event |
| Recipes and advancements | 4 custom recipe types; recipe unlocks depend on advancements; `nerb` interaction |
