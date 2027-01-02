# Effects: every mob effect in the pack, by mod, with its brewing, arrows, JEI and food coverage

The level caps (section 3) ship in Creative Common 1.3.0 ([creative_engineering.md](creative_engineering.md) 7.6).

## 0. At a glance

| Part | Status |
|---|---|
| Effect table (2.1): 151 effects from vanilla and 29 mods, with brewing, tipped arrow, JEI potion fluid, JEI description, fruit or crop, level scaling and max level, superset, subset effects, overlaps, brief and detailed descriptions | reference, written 2026-10-19 from code (decompiled jars and the two ports), the `/dumppotions` and `/dumpfood` exports, and every lang table the client loads |
| `tools/effect_audit.py`: offline check of names, JEED descriptions, placeholders and potion / arrow names | BUILT 2026-10-19 |
| Findings F1 to F13 (section 4): 3 effects or arrows with no name, 11 effects with no real description, 11 wrong or incomplete descriptions, 12 total-overlap groups, a duplicate Luck brew | F3, F4, F7, F11, F13 done 2026-10-20; F2 down to 10 `TODO`s (kept, your call), 12 since Hostile Delight (2026-10-23) added Dioxide and Collapsing placeholders (TODO `ui/effects #1`); 11 since Magic Resistance got its text (checked 2026-10-31); F5 and F12 need your call |
| JEI item lists for every effect (3, [jeed_providers.js](../kubejs/server_scripts/other/jeed_providers.js)): mobs, blocks, gear, code-applied food, brews, wines, potion carriers | BUILT 2026-10-20, server half scratch server PASSED 2026-10-22 (SQ-OM-00, SQ-OM-16); not seen in game (EF-15, EF-16) |
| Update 2026-10-22: Rustic Delight's five coffees (Coffee, Milk, Honey, Chocolate, Dark) give Farmer's Respite's Caffeinated instead of Speed + Haste (food_values.js, [item_merges.md](item_merges.md) 2.8); the Speed, Haste and Caffeinated food-source cells in 2.1 predate this | reference note |
| Description fixes (3): 16 wrong, partial or misspelt JEED texts replaced, Travel Fatigue ported from Effect Insights, 7 stale placeholders gone | BUILT 2026-10-20, not seen in game (EF-17) |
| Category audit (2.4): all 140 effects checked for red / blue; 6 overridden in CEConfig `[effects]` | BUILT 2026-10-20 (Creative Common 1.1.01, rebuilt and installed), not seen in game (EF-18) |
| HUD icons (2.5), swaps and removals (2.6), compound effects and Jellie Wine (2.7), copper poisoning (2.8), Double Jump with Jump Boost (2.7) | BUILT 2026-10-31 (Creative Common 1.1.04 installed 00:44, backportedVinery -06, backportedBrewin -04, Creative Delight 1.0.0, all in `mods/`); scratch server PASSED r1031 (2026-10-31, SQ-EFX-01 to -11: mixins, Magic Resistance, swaps and removals, Caffeinated, copper poisoning, Jellie Wine, crab shell brew); SQ-EFX-12 to -14 not run (client block); EF-22 to EF-31 in game. Phantom Bane one-player skip fixed 2026-11-02 (CB, not in `mods/`, EF-32, TODO `potions/effects #13`). Open: pipe tea Haste and more pipe fluids (2.5, `#15`, `#16`) |
| Level caps (3, 2.1 Max lv): the 87 effects that do the same at every level held at level I from every source, tooltips included (`[effects] levelCaps`) | BUILT 2026-11-19, not seen in game (EF-33, SQ-EFX-15 to -17) |

- **Pending:** EF-01 to EF-20 have never been run. The 2026-10-20 work (providers, description fixes, category
  overrides) is built but not seen in game. The exports were refreshed by the client `/dumpall` of 2026-10-30 00:40 (with the ports).
- **Files to open:** the table below; [potions.md](potions.md) for how potions are brewed on every machine;
  [armor_effects.md](armor_effects.md) for effects given by gear; [alcohol.md](alcohol.md) for the Brewin and Vinery
  drinks.
- **Knobs:** CEConfig `[effects] categoryOverrides` (2.4), `forceHudIcon` (2.5), `remap` and `removed` (2.6);
  `[copper_poisoning]` (2.8). JEED's `config/jeed-client.toml` (`hidden_effects`), the
  Vinery wine table (`config/vinery-common.toml` `effects`), Fruits Delight aura ranges
  (`config/fruitsdelight-common.toml`).
- **How to look:** JEI -> the effect list (JEED adds one entry per effect) -> click for its description and the items
  that give it. `python3 tools/effect_audit.py` for the name, description and JEI-source gaps.

## 1. Overview

A mob effect is the timed status (Speed, Poison, Tipsy...) shown in the inventory and HUD. Effects reach the player
through:

- **Potions:** a potion is a registry entry carrying one or more effects. Every potion is drinkable, splash, lingering
  and a tipped arrow (vanilla's crafting recipe works for any potion), and in this pack also a `create:potion` fluid on
  every machine ([potions.md](potions.md)). Tipped arrows give 1/8 of the duration.
- **Food and drink:** `FoodProperties` effects (most foods), or code in the item (wines, Builder's Tea, chocolate).
- **Mobs, blocks, gear:** stings, auras, beacons, conduits, armor set bonuses.

JEI shows effects through Just Enough Effect Descriptions (JEED): one ingredient per effect, with a description from
the lang key `effect.<mod>.<id>.description`. JEED ships text for vanilla and the mods it knows. The pack fills the
rest with `tools/gen_effect_descriptions.py`, which writes `TODO` placeholders into
`kubejs/assets/creativeengineering/lang/en_us.json` until someone writes real text.

## 2. Reference

### 2.1 Effect table

Columns:

- **Brew:** a brewing-stand recipe makes a potion with this effect (pack, mod or vanilla). `Brewery` = only Botania's
  Botanical Brewery.
- **Arrow:** the potion's tipped arrow has its own name (not the raw `item.minecraft.tipped_arrow.effect.*` key). `-`
  when there is no potion.
- **Fluid:** JEI's ingredient list has a `create:potion` fluid for it (one per potion, [fluid_jei.js](../kubejs/client_scripts/fluid_jei.js)).
- **Desc:** JEED description: `Y` complete and right, `N` missing or a `TODO` placeholder, `Partial` right but leaves
  out part of what it does, `Wrong` says something the code doesn't do. For anything but `Y`, **Detailed** gives
  replacement text, marked PROPOSED.
- **Fruit:** the fruit or single crop whose foods carry this effect: Fruits Delight jam and jello effects (the fruit's
  own association, [fruit.md](fruit.md) 3), plus other fruits and crops whose foods mostly give it (raw-only or
  single-mod links in brackets). Blank if none.
- **Leveled:** `Y` when the numbers or behavior change with the effect's level, `N` when every level does the same.
- **Max lv:** the highest level any pack source gives (potion, food, aged wine up to VI, mob, beacon, gear or a
  stacking mechanic), with that source from II up. `I` when only level-I sources were found. `I (capped)`: every
  `Leveled N` effect is held at level I by `[effects] levelCaps` (section 3), whatever the source gives.
- **Level desc:** how the effect scales, in numbers per level, with the level where it stops changing. From the code
  (vanilla 1.19.2, mod jars, the ports' sources and pack mixins), checked 2026-11-19.
- **Super:** the effect only works as other effects put together, or is a vanilla effect with something added. The
  parts are in **Subset**.
- **Overlaps:** other effects that do the same job, `total` (one fully covers the other) or `slight` (part of it).
  Opposites and cures aren't listed.

Mods are in alphabetical order after vanilla. Numbers are per level unless stated.

| Effect | Mod | Brew | Arrow | Fluid | Desc | Fruit | Leveled | Max lv | Level desc | Super | Subset | Overlaps | Brief | Detailed (JEI description) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Speed `minecraft:speed` | Minecraft | Y | Y | Y | Y | Pineapple | Y | III (potion) | +20% walk speed per level (of base); wider FOV | N |  | Sugar Rush: slight; Caffeinated: slight; Fleet-Footed: slight | +20% walk speed. | Increases walking speed; higher levels make the user faster and increase their field of view. |
| Slowness `minecraft:slowness` | Minecraft | Y | Y | Y | Y |  | Y | VI (Strong Turtle Master) | -15% walk speed per level (of base); -90% at VI; no walking from VII | N |  | Sticky: total; Flashed: slight; Overencumbered: slight; Frosty Armor: slight | -15% walk speed. | Decreases walking speed; higher levels make the user slower and decrease their field of view. |
| Haste `minecraft:haste` | Minecraft | Y (Rustic Delight) | Y | Y | Y | Lemon | Y | II (potion) | +20% mining speed and +10% attack speed per level | N |  | Conduit Power: total underwater; Caffeinated, Raging, Orca's Might: slight (attack speed) | +20% mining speed, +10% attack speed. | Increases mining and attack speed; higher levels increase both stats further. |
| Mining Fatigue `minecraft:mining_fatigue` | Minecraft | Y (pack) | Y | Y | Y |  | Y | III (Pond Water) | Mining speed x0.3 (I) / x0.09 (II) / x0.0027 (III) / x0.00081 (IV and up); -10% attack speed per level | N |  |  | Mining speed x0.3 per level, -10% attack speed. | Decreases mining and attack speed; higher levels decrease both stats further. |
| Strength `minecraft:strength` | Minecraft | Y | Y | Y | Y | Lychee; Mango | Y | VI (aged wine) | +3 melee damage per level | N |  | Berserking: slight; Frosty Armor: slight | +3 melee damage. | Increases melee damage; higher levels increase the damage boost power. |
| Instant Health `minecraft:instant_health` | Minecraft | Y | Y | Y | Y |  | Y | II (potion) | Heals 4 HP at I; doubles per level (8 at II; 16 at III); hurts undead 6 doubling per level | N |  | Heal Aura: total | Heals 4 HP (doubling per level); hurts undead. | Heals living entities, damages undead; higher levels increase the effect potency. |
| Instant Damage `minecraft:instant_damage` | Minecraft | Y | Y | Y | Y |  | Y | II (potion) | 6 damage at I; doubles per level (12 at II); heals undead 4 doubling per level | N |  | Copper Poisoning: total; Explosion (Vinery): slight | 6 damage (doubling per level); heals undead. | Damages living entities, heals undead; higher levels increase the effect potency. |
| Jump Boost `minecraft:jump_boost` | Minecraft | Y | Y | Y | Y |  | Y | VI (aged wine) | +0.1 jump velocity per level (about +0.5 block at I); fall damage starts 1 block later per level | N |  | Double Jump: total | Jump higher, take less fall damage. | Increases jump height and reduces fall damage; higher levels increase both effects. |
| Nausea `minecraft:nausea` | Minecraft | Y (pack) | Y | Y | Y |  | N | I (capped) |  | N |  | Tipsy, Trippy, Earthquake: slight | Screen wobble. | Wobbles and warps the screen. |
| Regeneration `minecraft:regeneration` | Minecraft | Y | Y | Y | Y | Melon; Orange | Y | VI (aged wine) | 1 HP every 2.5 s at I; interval halves per level (1.25 s at II; 0.6 s at III); every tick from VII | N |  | Jellie: total; Comfort, Sweet Heart: slight | 1 HP every 2.5 s (halved per level). | Regenerates health over time; higher levels make health regenerate quicker. |
| Resistance `minecraft:resistance` | Minecraft | Y (pack) | Y | Y | Y | Cantaloupe (Delightful) | Y | VI (aged wine) | -20% damage taken per level; immune at V | N |  | Magic Resistance, Armor (Vinery), Berserking: slight | -20% damage taken. | Provides 20% damage reduction per level. |
| Fire Immunity (was Fire Resistance) `minecraft:fire_resistance` | Minecraft | Y | Y | Y | Y |  | N | I (capped) |  | N |  | Anti-Fire (IP): slight | Immune to fire and lava damage; with Creative Atmosphere the body stays at mid warm or cooler (2026-12-17, `temperature #130`). | Grants immunity to fire damage as well as damage from lava. |
| Water Breathing `minecraft:water_breathing` | Minecraft | Y | Y | Y | Y | Salmonberries; Sea Grapes (juice) | N | I (capped) |  | N |  | Conduit Power: total | No drowning. | Prevents drowning and allows to breathe underwater. |
| Invisibility `minecraft:invisibility` | Minecraft | Y | Y | Y | Y |  | N | I (capped) |  (the 0.07 detection multiplier ignores level) | N |  |  | Invisible; mobs see you from closer. | Grants invisibility, making the user invisible and reducing its detection range. Held or worn items will still be visible. Higher levels further decrease the detection range |
| Blindness `minecraft:blindness` | Minecraft | Y (pack) | Y | Y | Y |  | N | I (capped) |  | N |  | Darkness, Flashed: slight | Short view, no sprint or crits. | Impairs vision and disables the ability to sprint and critical hit. |
| Night Vision `minecraft:night_vision` | Minecraft | Y | Y | Y | Y | Blueberry; Glow Berries (juice) | N | I (capped) |  | N |  | Conduit Power: total underwater; Lava Vision: slight | See in the dark and underwater. | Improves vision in dark areas and underwater. |
| Hunger `minecraft:hunger` | Minecraft | Y (pack) | Y | Y | Y |  | Y | III (Pufferfish) | +0.1 exhaustion per second per level (1 hunger point per 40 s at I) | N |  | Intoxication: slight | Food drains faster. | Increases food exhaustion; higher levels cause to starve quicker. |
| Weakness `minecraft:weakness` | Minecraft | Y | Y | Y | Y |  | Y | III (Pond Water) | -4 melee damage per level | N |  |  | -4 melee damage. | Decreases melee damage; higher levels decrease damage dealt further. |
| Poison `minecraft:poison` | Minecraft | Y | Y | Y | Y |  | Y | IV (Canned Raw Lionfish) | 1 damage every 1.25 s at I; interval halves per level (0.6 s at II; 0.3 s at III); every tick from VI; stops at 1 HP | N |  | Debilitating Sting, Exsanguination, Wither: slight | 1 damage every 1.25 s (halved per level), never kills. | Inflicts non lethal damage over time; higher levels do more damage per second. Does not affect undeads. |
| Wither `minecraft:wither` | Minecraft | Y (pack) | Y | Y | Y | Coffee Berries (raw; 80%) | Y | II (potion) | 1 damage every 2 s at I; interval halves per level (1 s at II; 0.5 s at III); every tick from VII; can kill | N |  | Exsanguination: slight | 1 damage every 2 s (halved per level), can kill. | Inflicts lethal damage over time; higher levels do more damage per second. |
| Health Boost `minecraft:health_boost` | Minecraft | Y (pack) | Y | Y | Y (pack) | Cantaloupe (Fruits Delight) | Y | VI (aged wine) | +4 max health (2 hearts) per level | N |  | Absorption: slight | +4 max health. Also the Vinery banner (II). | Increases maximum health; higher levels give more additional hearts. |
| Absorption `minecraft:absorption` | Minecraft | Y (pack) | Y | Y | Y (pack) | Apple | Y | VI (aged wine) | 4 absorption HP (2 hearts) per level | N |  | Jellie: total; Health Boost: slight | 4 absorption health that doesn't regenerate. | Adds some damage-absorbing hearts (which can't be regenerated); higher levels give more absorption. |
| Satiated (was Saturation) `minecraft:saturation` | Minecraft | Y (pack, 5 ticks) | Y | Y | Y |  | Y | I | Every tick: +1 hunger and +2 saturation per level | N |  | Nourishment, Digesting: slight | Instant food and saturation. | Keeps the player fed. |
| Glowing `minecraft:glowing` | Minecraft | Y (pack) | Y | Y | Y | Glow Berries | N | I (capped) |  | N |  |  | Outline visible through walls. | Marks affected entities with an outline glow, allowing them to be seen through blocks. |
| Levitation `minecraft:levitation` | Minecraft | Y (pack) | Y | Y | Y |  | Y | III (Canned Stuffed Shulker) | Rises at 1 block/s per level (0.05 blocks/tick); negative levels sink | N |  |  | Float upwards. | Make affected entities float upwards. |
| Luck `minecraft:luck` | Minecraft | Y (Buzzier Bees) | Y | Y | Y | Blueberry (juice; wine) | Y | II (potion) | +1 luck per level (loot table and fishing quality) | N |  |  | +1 luck (better loot and fishing). | Can increase chances of high-quality and more loot; higher levels increase the chances of better loot. |
| Bad Luck `minecraft:unluck` | Minecraft | Y (Buzzier Bees, pack) | Y | Y | Y |  | Y | II (potion) | -1 luck per level | N |  |  | -1 luck. | Can reduce chances of high-quality and more loot; higher levels reduce the chance of good loot. |
| Slow Falling `minecraft:slow_falling` | Minecraft | Y | Y | Y | Y |  | N | I (capped) |  | N |  | Sunbird's Blessing: total; Feather Feet: slight | Fall slowly, no fall damage. | Decreases falling speed and negates fall damage. |
| Conduit Power `minecraft:conduit_power` | Minecraft | N | - | N | Y |  | Y | I | +20% mining speed per level (shares Haste's formula; the higher of the two counts); water breathing and night vision  | Y | Water Breathing, Night Vision, Haste (underwater only) | Water Breathing: total; Night Vision, Haste: total underwater | From an active conduit. | Increases underwater visibility and mining speed, prevents drowning. |
| Dolphin's Grace `minecraft:dolphins_grace` | Minecraft | N | - | N | Y |  | N | I (capped) |  | N |  | Oiled: slight | Much faster swimming; swim near a dolphin. | Greatly increases swimming speed. Applied by sprint swimming near a dolphin, and refreshed while you keep swimming with it. |
| Bad Omen `minecraft:bad_omen` | Minecraft | N | - | N | Y |  | Y | V (raid captain kills stack) | Raid level = effect level (max V); II and up add one bonus wave; higher levels raise raider enchant chance; Hero of the Village after the raid has the same level | N |  | Thief: slight | Starts a raid when you enter a village. | Causes an illager raid to start upon entering a village; higher levels increase the raid difficulty. |
| Hero of the Village `minecraft:hero_of_the_village` | Minecraft | N | - | N | Y |  | Y | V (raid at Bad Omen V) | Trade prices -30% of base at I; another -6.25% of base per level above I (min price 1) | N |  |  | Trade discounts and gifts after a raid. | Gives discounts on trades with villagers, and makes villagers throw items at the player depending on their profession. |
| Darkness `minecraft:darkness` | Minecraft | Y (pack) | Y | Y | Y |  | N | I (capped) |  | N |  | Blindness: slight | Pulsing darkness. | Causes vision to temporarily deteriorate. |
| Bug Pheromones `alexsmobs:bug_pheromones` | Alex's Mobs | Y | Y | Y | Y |  | N | I (capped) |  | N |  | Harmony, Intimidation: slight | Arthropods don't target you unless you hit them. | Make hostile arthropods neutral to the user. |
| Clinging `alexsmobs:clinging` | Alex's Mobs | Y | Y | Y | Y |  | N | I (capped) |  | N |  | Climbing (Vinery), Agility: slight | Walk upside down on ceilings; sneak to drop. | Allows walking upside-down on ceilings. |
| Debilitating Sting `alexsmobs:debilitating_sting` | Alex's Mobs | N | - | N | Y |  | Y | II (bred Tarantula Hawk) | Others: 1 magic damage per tick while above half health at every level. Arthropods: paralyzed; 30 damage per level when it ends; II and up also hatch a baby Tarantula Hawk | N |  | Poison: slight; Scared Still: slight (arthropods) | Tarantula Hawk sting. Others take magic damage down to half health; arthropods are paralyzed, then take 30 damage per level (level II hatches a tarantula hawk). | An Effect which poisons the victim but paralyzes arthropods. It will stop if the victim is at half health and is not an arthropod. Inflicted by a Tarantula Hawk. |
| Earthquake `alexsmobs:earthquake` | Alex's Mobs | N | - | N | Y |  | N | I (capped) |  (shake follows time left) | N |  | Nausea: slight | Camera shake; from Rocky Rollers. | Shakes the user violently. |
| Ender Flu `alexsmobs:ender_flu` | Alex's Mobs | N | - | N | Y |  | Y | V (Enderiophage; each infection +1) | When it runs out: 10 damage and one Enderiophage per level (stacks to V) | N |  |  | When it runs out: 10 damage per level and one Enderiophage per level. | After the effect runs out naturally, the user takes massive damage and an Enderiophage will spawn. Inflicted by an Enderiophage. |
| Exsanguination `alexsmobs:exsanguination` | Alex's Mobs | N | - | N | Y |  | Y | III (Frilled Shark; Shield of the Deep) | Each second: magic damage = level; never more than the seconds left (III for 3 s = 3+2+1) | N |  | Wither, Poison: slight | Each second: magic damage = level, never more than the seconds left; can kill. Frilled Shark bite. | Gradually drains health. |
| Scared Still `alexsmobs:fear` | Alex's Mobs | N | - | N | Y |  | N | I (capped) |  (no walking or jumping at I) | N |  | Power Outage: total; Shocked: total; Concrete Feet: slight | Can't move or jump; a Tiger revealing itself. | Makes the target unable to move. Effect applied when a Tiger reveals itself to the user. |
| Fleet-Footed `alexsmobs:fleet_footed` | Alex's Mobs | Y (pack) | Y | N | Y |  | N | I (capped) | Y | Feather Feet (applied, hidden; HeldEffectParts) |  | Speed: slight | +0.2 speed (about 3x walk) while sprinting in the air; from Jerboas. | Increases player speed whilst jumping and sprinting. |
| Knockback Resistance `alexsmobs:knockback_resistance` | Alex's Mobs | Y | Y | Y | Y (pack) |  | Y | II (potion) | +50% knockback resistance per level; immune at II | N |  | Resilience (Quark): total | +50% knockback resistance; level II ignores knockback. | Gives 50% knockback resistance per level; at level II and above you ignore knockback entirely. |
| Lava Vision `alexsmobs:lava_vision` | Alex's Mobs | Y | Y | Y | Y |  | N | I (capped) |  | N |  | Night Vision: slight | See through lava. | Allows seeing through lava. |
| Oiled `alexsmobs:oiled` | Alex's Mobs | N | - | N | Y |  | N | I (capped) |  | N |  | Water Walker: total; Dolphin's Grace: slight | Float up in water and rain; sneak to sink. | Oil floats on water. Cover yourself in oil to float on the surface of water and outside in the rain. |
| Orca's Might `alexsmobs:orcas_might` | Alex's Mobs | N | - | N | Y |  | Y | I | +3 attack speed per level | N |  | Haste, Raging, Caffeinated: slight | +3 attack speed; from swimming with an orca. | Grants increased attack speed. Effect may be applied when swimming with an Orca. |
| Poison Immunity (was Poison Resistance) `alexsmobs:poison_resistance` | Alex's Mobs | Y | Y | Y | Y |  | N | I (capped) |  | N |  | Recovering: total | Clears Poison every tick. | Grants immunity to poison. |
| Power Outage `alexsmobs:power_down` | Alex's Mobs | N | - | - | Y (pack) |  | N | I (capped) |  (no walking at I) | N |  | Scared Still: total | Removed from the pack and hidden from JEI. | None (removed effect). |
| Soulsteal `alexsmobs:soulsteal` | Alex's Mobs | Y | Y | Y | Y |  | Y | II (potion) | On hit: 50% chance at I; +25% per level (always from III); heals damage x level / 2; at most 2 + 2 x level HP | N |  | Soul Cross: slight | On hit: (25 + 25 x level)% chance to heal half the damage x level, at most 2 + 2 x level. | Grants the user attacks some life-steal. |
| Sunbird's Blessing `alexsmobs:sunbird_blessing` | Alex's Mobs | N | - | N | Y |  | N | I (capped) |  | Y | Slow Falling (plus elytra lift) | Slow Falling: total; Feather Feet: slight | Slow fall, no fall damage, lift while gliding upward; near a Sunbird. | Decreases fall speed, prevents fall damage and makes it easier to fly with an Elytra or Tarantula Hawk Elytra. Effect is applied when near a Sunbird. |
| Sunbird's Curse `alexsmobs:sunbird_curse` | Alex's Mobs | N | - | N | Y |  | N | I (capped) |  | N |  |  | Pulled down faster, elytra stops; from attacking a Sunbird. | Increases fall speed, causing the user to hit the ground quicker. This effectively impedes the use of an Elytra. Effect is applied when attacking a Sunbird. |
| Tiger's Blessing `alexsmobs:tigers_blessing` | Alex's Mobs | N | - | N | Y |  | N | I (capped) |  | N |  |  | Tigers within 32 blocks attack whatever you attack. | Tigers near the user will be neutral and will protect them from hostile foes. The effect will go away early when attacking a Tiger. Applied by feeding a Tiger chicken or pork chops. |
| Long Reach `better_beacons:long_reach` | Better Beacons | Y (pack) | Y | Y | N |  | Y | V (netherite beacon) | +3 blocks reach per level | N |  |  | +3 block reach (blocks only, not attacks). Also felsic and dragon armor. | PROPOSED: Extends your block reach by 3 blocks per level, for placing, breaking and using blocks. Attack range is unchanged. |
| Patrol Nullifier `better_beacons:patrol_nullifier` | Better Beacons | N | - | N | N |  | N | I (capped) |  | N |  |  | No pillager patrols spawn around you; beacon only. | PROPOSED: Pillager patrols don't spawn around you while this is active. |
| Phantom Bane `better_beacons:phantom_bane` | Better Beacons | Y (pack) | Y | Y | N |  | N | I (capped) |  | N |  | Caffeinated: total (phantom spawns); Restfulness, Rest, Sunny: slight | No phantoms spawn for you. Also the echo armor set. | PROPOSED: Phantoms don't spawn for you while this is active, however long you've gone without sleep. |
| Allure `botania:allure` | Botania | Brewery | - | N | Y |  | N | I (capped) |  | N |  |  | Fishing rod ticks twice as often (double fishing speed). | The affected player will have their Fishing Rod update twice as often, effectively doubling fishing speed |
| Bloodthirst `botania:bloodthirst` | Botania | Brewery | - | N | Y |  | N | I (capped) |  | N |  |  | Monsters spawn within 64 blocks whatever the light. | Allows hostile monsters to spawn within a 64 block radius of the user, regardless of light level or other spawning conditions. This includes allowing Slimes to spawn outside of Slime Chunks |
| Absolution `botania:clear` | Botania | Brewery | - | N | Y |  | N | I (capped) |  | N |  | Vanilla Scent: slight | Instant: removes every effect (like milk). | Clears all status effects |
| Emptiness `botania:emptiness` | Botania | Brewery | - | N | Y (pack) |  | N | I (capped) |  | N |  | Phantom Bane, Patrol Nullifier: slight | No natural mob spawns within 128 blocks. | Prevents natural mob spawning in a 128 block radius around the affected entity. |
| Feather Feet `botania:feather_feet` | Botania | Brewery | - | N | Y (pack) |  | N | I (capped) |  | N |  | Slow Falling, Sunbird's Blessing: slight | No fall damage. Also the dragon armor set. | Negates damage caused by falling. This effect doesn't prevent fall damage from other causes like Ender Pearls. |
| Soul Cross `botania:soul_cross` | Botania | Brewery | - | N | Y (pack) |  | N | I (capped) |  (heals 5% of the victim's max health) | N |  | Soulsteal: slight | Heal 5% of a killed creature's max health. | When you kill a creature, heals you by 5% of that creature's maximum health. |
| Intoxication `brewinandchewin:intoxication` | Brewin' & Chewin' (port) | N | - | N | Y |  | N | I (capped) |  | N |  | Hunger: slight | Food gives no saturation; hidden, comes with every alcoholic drink. | Makes the player unable to gain Saturation from food. |
| Raging `brewinandchewin:raging` | Brewin' & Chewin' (port) | N | - | N | Y |  | Y | I | Each melee hit adds a stack (max 4); each stack +5% attack speed at I and +2.5% more per level; total capped at +80% (reached at VII) | N |  | Haste, Orca's Might, Caffeinated: slight | +5% attack speed per melee hit, stacks 4 times. | Allows you to gain a 5% attack speed boost upon dealing melee damage to entities. This stacks up to 4 times. |
| Sweet Heart `brewinandchewin:sweet_heart` | Brewin' & Chewin' (port) | N | - | N | Y |  | Y | I | Spends 1 saturation to heal 1 HP every 1 s at I; interval halves per level (0.5 s at II); every tick from V | N |  | Regeneration, Comfort: slight | Spends saturation to heal 1 HP per second (faster per level) at any hunger. | Allows for extra saturation based healing at any hunger level on top of the existing saturation healing. |
| Tipsy `brewinandchewin:tipsy` | Brewin' & Chewin' (port) | N | - | N | Y |  | Y | X (each drink adds a level) | No wobble at I; wobble grows per level; mouse drift from III; chat and sign scramble from IV; holds back damage (2 HP at I-II; 4 at III; +2 per level after; 16 at X) and deals it 10 s + 1 s per level later | N |  | Nausea, Trippy: slight | Screen wobble; mouse drag at III, scrambled chat at IV; delays damage. | Provides the screen with a wobble effect. At level III or higher, your mouse will have drag to it. At level IV or higher, chat sent by you, other player's chat on your end and signs will be scrambled. May delay damage, notated by orange Tipsy hearts. |
| Sunny `buzzier_bees:sunny` | Buzzier Bees | N | - | N | Y (hidden in JEI) |  | N | I (capped) |  | N |  | Phantom Bane: slight | Acts as sunlight: undead burn, bees stay awake, phantoms leave you alone. Buttercup stew (12 s), mooblooms: both gone in this pack, and More Mooblooms denies the effect (F7). | Simulates sunlight. Phantoms won't attack mobs that have the effect, bees won't sleep if they have the effect, undead that have the effect will burn |
| Rest `create_confectionery:rest` | Create Confectionery | N | - | N | Y |  | N | I (capped) |  | N |  | Phantom Bane: slight | Removes phantoms within 4 blocks every tick. Listed as harmful. | Makes phantoms disappear. |
| Stimulation `create_confectionery:stimulation` | Create Confectionery | N | - | N | Y |  | N | I (capped) |  | Y | Refreshing, Sweetening (Fruits Delight) | Refreshing: total; Sweetening: total | Clears Slowness and Mining Fatigue every tick. | Removes mining fatigue and slowness |
| Shocked `creativecommon:shocked` | Creative Common | N | - | N | Y (pack) |  | N | III |  (I no walking, II no looking or item switching, III no item use) | N |  | Scared Still: total | Blocks more actions per level; [electrified_blocks.md](electrified_blocks.md). | The pack's text (Creative Common lang). |
| Magic Resistance `creativecommon:magic_resistance` | Creative Common | Y (pack) | Y | Y | N |  | Y | II (potion) | -20% magic damage per level; immune at V; cancels Poison and Wither ticks at or below its own level | N |  | Resistance: slight | -20% magic damage, immune at level V. Also felsic and dragon armor. | PROPOSED: Cuts damage from magic (Poison, Harming, evoker fangs, guardian beams, dragon's breath) by 20% per level; level V and above blocks it. |
| Wither Immunity `creativecommon:wither_immunity` | Creative Common | N | - | N | Y |  | N | I | Wither not applicable while active; an existing Wither deals no damage (2026-11-22, TODO `food-tuning #47`, ruling P7) | N |  | Magic Resistance (Wither ticks): partial | Wither cannot be applied, and a Wither already present deals no damage. | Wither cannot be applied, and a Wither already present deals no damage. |
| Ender Phasing `endersdelight:phasing` | Ender's Delight | N | - | N | Y |  | N | I (capped) |  | N |  | Chorus, Teleport (Vinery): slight | Rain and water hurt you; you teleport away when hit. | Imitates Endermen. (Water deals damage and teleports the user to a nearby location after taking damage) |
| Copper Poisoning `everythingcopper:copper_poisoning` (no name) | Everything Copper | N | - | N | N |  | Y | II (Copper Nugget) | Poison I for 4 s per level | N |  | Instant Damage: total (weaker) | Instant 2 damage, doubling per level. | PROPOSED: Poisons you (Poison I) for 4 seconds per level. Oxidized copper gear that you wear or keep in your hotbar or off hand can also poison you from time to time. |
| Comfort `farmersdelight:comfort` | Farmer's Delight | N | - | N | Y (pack) | Broccoli | N | I (capped) |  | N |  | Regeneration, Sweet Heart: slight | Heals 1 HP every 4 s while saturation is empty and you have no Regeneration. | Heals half a heart every 4 seconds while your saturation is empty and you don't have Regeneration. |
| Nourishment `farmersdelight:nourishment` | Farmer's Delight | N | - | N | Y |  | N | I (capped) |  | N |  | Saturation: slight | Hunger doesn't drain, except to heal from a nearly full bar. | Prevents players from losing hunger or saturation from any other source other than replenishing health points. |
| Caffeinated `farmersrespite:caffeinated` | Farmer's Respite | N | - | N | Y (pack) | Coffee Berries | Y | III (Coffee) | +10% walk speed and +20% attack speed per level; phantom part  | N |  | Phantom Bane: total (phantom spawns); Restfulness: total; Speed, Haste: slight | +10% walk speed, +20% attack speed, keeps resetting time since rest. | Increases walk speed by 10% and attack speed by 20%, and keeps resetting the time since you last slept, so phantoms don't come. |
| Alienating `fruitsdelight:alienating` | Fruits Delight | N | - | N | Y | Durian | N | I (capped) |  | Y | Weakness, Disgusted (on others) |  | Every second, mobs within 12 blocks get Weakness and Disgusted. | Apply disgusted and weakness effect to surrounding entities without this effect |
| Appetizing `fruitsdelight:appetizing` | Fruits Delight | N | - | N | Y | Hawberry | N | I (capped) |  | N |  |  | Eat when full. | Eat and drink even when you are full. |
| Steady (was Astringent) `fruitsdelight:astringent` | Fruits Delight | N | - | N | Y | Persimmon | N | I (capped) |  | N |  |  | No slipping, no slowdowns but Slowness; does not trigger plates, tripwires or dripleaf (2.10). | Grant more friction when walking on low-friction blocks, such as ice. |
| Brightening `fruitsdelight:brightening` | Fruits Delight | N | - | N | Y | Blueberry | N | I (capped) |  | N |  |  | Immune to Blindness and Darkness. | Make player immune to blindness and darkness |
| Chorus `fruitsdelight:chorus` | Fruits Delight | N | - | N | Y |  | N | I (capped) | ; the pack remaps it to Teleport (Vinery) | N |  | Teleport (Vinery): total | One random chorus-fruit teleport. | Teleport player randomly |
| Cycling `fruitsdelight:cycling` | Fruits Delight | N | - | N | Y | Kiwi | Y | I | Drops 1 level as XP every 1 s at I; interval doubles per level (2 s at II; 4 s at III) | N |  |  | Drops 1 level as XP orbs every second (slower per level). | Player will drop 1 level of experience as orbs every second |
| Digesting `fruitsdelight:digesting` | Fruits Delight | N | - | N | Y | Fig | N | I (capped) |  | N |  | Saturation: slight | Food over a full bar becomes saturation. | Overflowing nutrition becomes saturation. |
| Disgusted `fruitsdelight:disgusted` | Fruits Delight | N | - | N | Y |  | N | I (capped) |  | N |  |  | Can't breed; from Alienating. | Entity with this effect will not breed |
| Heal Aura `fruitsdelight:heal_aura` | Fruits Delight | N | - | N | Y | Peach | Y | I | Every 3 s gives Instant Health of its own level to you and every mob within 6 blocks: heals 4 HP at I; doubles per level | Y | Instant Health (you and everything within 6 blocks) | Instant Health: total | Every 3 s, Instant Health to you and every mob within 6 blocks (hurts undead). | Apply instant health to mobs around you |
| Leaf Piercing `fruitsdelight:leaf_piercing` | Fruits Delight | N | - | N | Y | Bayberry | N | I (capped) |  | N |  |  | Your projectiles pass through leaves. | Projectiles player shot will go through leaves |
| Lozenge `fruitsdelight:lozenge` | Fruits Delight | N | - | N | Y | Pear | Y | I | Eating and drinking time x1/2 at I; halves again per level (x1/4 at II; x1/8 at III) | N |  |  | Eat and drink twice as fast (more per level). | Eat and drink faster. |
| Rage Aura `fruitsdelight:rage_aura` | Fruits Delight | N | - | N | Y | Mango | N | I (capped) |  | N |  |  | Idle mobs within 24 blocks target you. | Mobs around you will be hostile to you |
| Recovering `fruitsdelight:recovering` | Fruits Delight | N | - | N | Y | Orange | N | I (capped) |  | N |  | Poison Resistance: total | Immune to Poison and Wither. | Make player immune to poison and wither |
| Refreshing `fruitsdelight:refreshing` | Fruits Delight | N | - | N | Y | Lemon | N | I (capped) |  | N |  | Stimulation: total | Immune to Mining Fatigue. | Make player immune to mining fatigue |
| Shrinking `fruitsdelight:shrinking` | Fruits Delight | N | - | N | Y | Cranberry | N | I (capped) |  | N |  |  | Half size while sneaking; crawl through 1-block gaps. | You can crawl into 1-block space when sneaking. |
| Sliding `fruitsdelight:sliding` | Fruits Delight | N | - | N | Y | Mangosteen | N | I (capped) |  | N |  |  | Boats slide on land like on ice. | Reduce friction between your boat and blocks. |
| Suspicious Smell (removed, 2.6) `fruitsdelight:suspicious_smell` | Fruits Delight | N | - | N | Y | Durian | N | I (capped) |  | N |  |  | See suspicious stew effects; spot suspicious sand. | You can see effects in suspicious stew and find suspicious sand easily |
| Sweetening `fruitsdelight:sweetening` | Fruits Delight | N | - | N | Y | Pineapple | N | I (capped) |  | N |  | Stimulation: total | Immune to Slowness. | Make player immune to slowness |
| Burrowing `fungidelight:burrowing` | Fungi's Delight | Y | Y | Y | Y |  | Y | II (potion) | +50% mining speed per level on shovel blocks | N |  | Haste: slight | +50% mining speed on shovel blocks. | +50% Mining Speed on soil (level I), +100% (level II): blocks a shovel mines. |
| Weak Stomach `fungidelight:weak_stomach` | Fungi's Delight | N | - | N | Y |  | N | I (capped) |  | N |  | Intoxication: slight | Drinking alcohol or a potion gives Nausea I, Poison II and Weakness II for 10 s. | Drinking alcohol or any potion other than water while it lasts gives Nausea I, Poison II and Weakness II for 10 seconds. |
| Clarity `hearthandharvest:clarity` | Hearth & Harvest | N | - | N | Y | Glow Berries (wine) | N | I (capped) |  | N |  |  | Removes and blocks Blindness and Darkness. | Removes Blindness and Darkness and stops them from being applied. |
| Horse Boost `hearthandharvest:horse_boost` | Hearth & Harvest | N | - | N | Y |  | Y | I | +25% speed and +25% jump strength per level | N |  | Speed, Jump Boost: slight | +25% speed and jump (horses). | Hidden horse effect: +25% speed and jump. |
| Pinned `hearthandharvest:pinned` | Hearth & Harvest | N | - | N | Y |  | N | I (capped) |  (no walking or jumping at I) | N |  | Sticky: slight; Slowness: slight | No walking or jumping. | Movement and jumping are stopped. |
| Prickly `hearthandharvest:prickly` | Hearth & Harvest | N | - | N | Y | Raspberry | Y | I | 1 damage every 0.5 s to touching mobs at I; +1 damage per level | N |  |  | 1 damage every 0.5 s to mobs touching you; tamed animals spared. | Anything touching you takes damage every half second. Tamed animals are spared. |
| Pungent `hearthandharvest:pungent` | Hearth & Harvest | Y | Y | Y | Y |  | Y | II (potion) | Mobs within 8 blocks flee at I; +4 blocks per level | N |  | Intimidation: slight | Mobs within 8 blocks flee; villagers and piglins ignore it. | Mobs within 8 blocks flee from you (12 at level II). Brain-driven mobs such as villagers and piglins ignore it. |
| Tempting `hearthandharvest:tempting` | Hearth & Harvest | Y | Y | Y | Y | Sweet Berries | Y | II (potion) | Animals within 8 blocks walk to you at I; +4 blocks per level | N |  |  | Animals within 8 blocks walk to you. | Animals within 8 blocks walk toward you (12 at level II). |
| Collapsing `hostiledelight:collapsing` | Hostile Delight | N | - | N | N |  | N | I (capped) |  | N |  |  | Each hit taken removes 3 more HP, ignoring armor. No source in the pack. | PROPOSED: Every time you take damage, you lose 3 more health, ignoring armor. |
| Dioxide `hostiledelight:dioxide` | Hostile Delight | Y | Y | Y | N |  | N | I (capped) |  | N |  |  | Air bar held at 2 of 300: no damage on land, drowning within about a second under water, stopped by Water Breathing. Brewed from an Awkward Potion and a Fugu Slice. | PROPOSED: Keeps your air bar almost empty, so you can't hold your breath underwater. |
| Concrete Feet `immersiveengineering:concrete_feet` | Immersive Engineering | N | - | N | Y |  | N | I (capped) |  (no walking or jumping at I) | N |  | Scared Still: slight | Can't move while standing on IE concrete; ends when you leave it. | Makes the target unable to move or jump. The effect immediately ends when the user is no longer standing on Concrete |
| Conductive `immersiveengineering:conductive` | Immersive Engineering | N | - | N | Y |  | Y | II (Redstone Acid; Chemthrower) | Electric damage taken x1.5 at I; x2 at II; x3.5 at III; x6 at IV (x1.5 + 0.5 x (level-1) squared) | N |  |  | Electric damage taken x1.5 (I), x2 (II), x3.5 (III). | Affected entities take extra damage from electric or 'flux' damage, such as Redstone Arsenal weapons or electrified Razor Wire |
| Flammable `immersiveengineering:flammable` | Immersive Engineering | N | - | N | Y |  | Y | II (Biodiesel; Chemthrower) | Fire damage taken x1.5 at I; x2 at II; x3.5 at III; x6 at IV (x1.5 + 0.5 x (level-1) squared) | N |  |  | Fire damage taken x1.5 (I), x2 (II), x3.5 (III). | Increases fire damage taken |
| Flashed `immersiveengineering:flashed` | Immersive Engineering | N | - | N | Y (pack) |  | Y | II (shield flash upgrade) | -15% walk speed per level (no walking from VII); white fade lasts 4 s + 2 s per level above I | N |  | Blindness, Slowness: slight | White screen, -15% walk speed. | Players affected by it will have their screen flash white, rendering them temporarily blind, and walk 15% slower. |
| Slippery `immersiveengineering:slippery` | Immersive Engineering | N | - | N | Y |  | N | I (capped) |  | N |  | Slipping: slight | Slide forward on the ground, sometimes drop a held item. | Affected entities will slowly slide forward when on the ground, and each tick have a 1/300 chance (roughly 6.5% chance each second) of dropping either their held item or their offhand item |
| Sticky `immersiveengineering:sticky` | Immersive Engineering | N | - | N | Y (pack) |  | Y | II (Phenolic Resin; Chemthrower) | -20% walk speed per level (no walking from V); jump velocity -0.2 per level (no jumping from III) | N |  | Slowness: total | -20% walk speed. | Heavily slows down the target and impedes jumping. |
| Stunned `immersiveengineering:stunned` | Immersive Engineering | N | - | N | Y |  | N | I (capped) |  | N |  |  | Endermen can't teleport. | Endermen affected by this effect are unable to teleport |
| Anti-Fire `immersivepetroleum:anti_fire` (no name) | Immersive Petroleum | N | - | N | N |  | N | I (capped) |  | N |  | Fire Resistance: slight | Hidden, 1 tick: puts your fire out once after you step off a fireproof motorboat onto lava. | PROPOSED: Hidden. Given for one tick when you leave a fireproof motorboat over lava, so the first burn is put out. |
| Thief `monobank:thief` | Monobank | N | - | N | Y |  | Y | III (Monobank heavy offense) | Iron golems attack within 16 blocks at I; +8 blocks per level (48 at V); trade ban  | N |  | Bad Omen: slight | From robbing a Monobank: iron golems within 16 blocks (more per level) attack, no trading. | Prevents the user from trading with villagers and calls the police on them (Iron Golems will be aggressive). |
| Agility `neapolitan:agility` | Neapolitan | N | - | N | Y | Banana | N | I (capped) | ; the pack remaps it to Climbing (Vinery) | N |  | Climbing (Vinery): total; Clinging: slight | Climb any wall like a ladder. | Allows to climb over any block as if they're ladders. |
| Berserking `neapolitan:berserking` | Neapolitan | N | - | N | Y | Mint | Y | X (each kill adds a level) | +1 armor and +0.5 attack damage per level | N |  | Strength, Resistance, Armor (Vinery): slight | +1 armor and +0.5 attack damage; each kill adds a level. | Killing mobs raises the effect by 1 level each time, each level adds strength and defense. |
| Harmony `neapolitan:harmony` | Neapolitan | N | - | N | Y | Adzuki Beans | N | I (capped) |  | N |  | Bug Pheromones, Intimidation: slight | Most hostile mobs within 12 blocks run from you. | Makes most hostile mobs run from the user. |
| Slipping `neapolitan:slipping` | Neapolitan | N | - | N | Y |  | N | I (capped) |  | N |  | Slippery: slight | Random sideways shoves on the ground. | Makes the user move across the ground in random directions. |
| Sugar Rush `neapolitan:sugar_rush` | Neapolitan | N | - | N | Y | Cocoa (chocolate) | Y | III (Chocolate Ice Cream) | First 2/3 of the duration: +10% / +30% / +60% / +100% speed (I-IV); last 1/3: -25% (I) / -75% (II) speed; no walking from III | Y | Speed, then Slowness | Speed, Slowness: slight | +10% speed for the first two thirds, then -25%. | Gives speed for the first three quarters of the effect duration, slowness for the last one. |
| Vanilla Scent `neapolitan:vanilla_scent` | Neapolitan | N | - | N | Y | Vanilla | N | I (capped) |  | N |  | Absolution: slight | No new effect can be applied. | Blocks incoming effects. |
| Instant Breath `oceanic_delight:instant_breath` | Oceanic Delight | N | - | N | N | Sea Grapes | N | I (capped) |  | N |  | Water Breathing: slight | Refills air to full at once. | PROPOSED: Instantly refills your air. |
| Resilience `quark:resilience` | Quark | Y (crab shell) | Y ("Arrow of Stability") | Y | Y (pack) |  | Y | II (potion) | +50% knockback resistance per level; immune at II; the pack remaps it to Knockback Resistance (Alex's Mobs) | N |  | Knockback Resistance (AM): total | +50% knockback resistance; level II ignores knockback. Potions are named "Stability". | Gives 50% knockback resistance per level; at level II and above you ignore knockback entirely. |
| Overencumbered `supplementaries:overencumbered` | Supplementaries | N | - | N | Y |  | Y | XII (filled sacks; estimate) | I: no sprinting; II: also lower jumps; III and up: also -15% walk speed per level above II (no walking from IX) | N |  | Slowness: slight | No sprinting; lower jumps from II; -15% walk speed per level from III; from carrying too many sacks. | Prevents sprinting. Further levels reduce jump height hinder walking speed respectively |
| Intimidation `untitledduckmod:intimidation` | Untitled Duck Mod | Y (goose foot) | N (raw key) | Y | Y |  | N | I (capped) |  | N |  | Harmony: slight | Illagers flee from you. | Makes illagers afraid of the target. |
| Insomnia `upgrade_aquatic:insomnia` | Upgrade Aquatic | Y | Y | Y | Y |  | Y | II (potion) | +1 day to time since rest per level | N |  |  | Instant: +1 day since rest per level (phantoms sooner); phantoms become flares. | Increases the insomnia timer by 1 day worth per effect level, causing phantoms to spawn. If given to Phantoms will turn them into Flares, if given to Flares it will instantly kill them. |
| Repellence `upgrade_aquatic:repellence` | Upgrade Aquatic | Y | Y | Y | Y |  | Y | II (potion) | Mobs touching you get Poison one level above it (Poison II at I) | Y | Poison (on whatever touches you) |  | Mobs touching you get Poison one level higher. | Inflicts poison on mobs that physically touch the user; higher levels increase the given poison effect level. |
| Restfulness `upgrade_aquatic:restfulness` | Upgrade Aquatic | Y | Y | Y | Y |  | Y | II (potion) | -1 day from time since rest per level | N |  | Caffeinated: total; Phantom Bane: slight | Instant: -1 day since rest per level; kills phantoms. | Decreases the insomnia timer by 1 day worth per effect level, decreasing Phantoms spawn chance. If given to Flares will turn them into Phantoms, if given to Phantoms it will instantly kill them. |
| Vibing `upgrade_aquatic:vibing` | Upgrade Aquatic | Y | Y | Y | Y |  | Y | II (potion) | Mobs touching you get Regeneration one level above it (Regeneration II at I) | Y | Regeneration (on whatever touches you) |  | Mobs touching you get Regeneration one level higher. | Inflicts regeneration on mobs that physically touch the user; higher levels increase the given regeneration effect level. |
| Travel Fatigue `via_romana:travellers_fatigue` | Via Romana | N | - | N | Y (ported) |  | N | I (capped) |  | N |  |  | Cooldown after fast travel along a road. | Prevents fast travel. (Effect Insights 26.3.1) |
| Armor `vinery:armor_effect` | Vinery (port) | N | - | N | Y |  | Y | VI (Aegis Wine aged) | +2 armor and +3 armor toughness per level | N |  | Resistance, Frosty Armor, Berserking: slight | +2 armor, +3 armor toughness. | Increases Armor and Armor Toughness. |
| Climbing `vinery:climbing_effect` | Vinery (port) | Y (pack) | Y | N | Y | Banana (raw and most foods) | N | I (capped) |  | N |  | Agility: total; Clinging: slight | Walk into a wall to climb it. | Allows climbing Walls. |
| Explosion `vinery:creeper_effect` | Vinery (port) | N | - | N | Y |  | Y | I | Explosion power 1 per level (a creeper is 3); self damage 50 at every level | N |  | Instant Damage: slight | You explode (power = level) and take 50 damage. | Causes the player to explode after a few seconds. Kaboom! |
| Double Jump `vinery:double_jump` | Vinery (port) | N | - | N | Y (pack) |  | Y | VI (Clark Wine aged) | +0.1 jump velocity per level (as Jump Boost); fall damage -1 block and the mid-air jump  | Y | Jump Boost (plus a mid-air jump) | Jump Boost: total | Jump Boost's height and less fall damage, plus a second jump in mid-air. | Jump as high as Jump Boost of the same level, take a little less fall damage, and press jump again in mid-air to jump a second time. |
| Experience `vinery:experience_effect` | Vinery (port) | Y (pack) | Y | N | Y |  | Y | VI (Mojang Noir aged) | +50% XP from orbs per level (rounded down) | N |  |  | +50% XP from orbs. | Increases Experience gained. |
| Frosty Armor `vinery:frosty_armor` | Vinery (port) | N | - | N | Y (pack) |  | Y | VI (Eiswein aged) | +4 armor; +2 attack damage; -5% speed per level; freezes 1 tick faster per level above I (full freeze 7 s at I; 3.5 s at II) | N |  | Armor (Vinery), Strength, Slowness: slight | +4 armor, +2 attack damage, -5% speed; freezes you (full freeze in 7 s at I). | Gives +4 armor and +2 attack damage per level, but you walk 5% slower per level and start to freeze; higher levels freeze you faster. |
| Better than Golden Apples! `vinery:jellie` | Vinery (port) | N | - | N | Y |  | - | - | Unregistered (2.7) | Y | Regeneration, Absorption | Regeneration: total; Absorption: total | Regeneration's healing rate plus 4 absorption per level. | Provides the same but greater benefits than Golden Apples. |
| Lava Walker `vinery:lava_walker` | Vinery (port) | Y (pack) | Y | N | Y |  | N | I (capped) |  | N |  | Fire Resistance: slight | Walk on lava (no fire protection); standing on lava burns like a magma block without Fire Resistance (pack change 2026-11-12, raspberry_pie.md 4). | Allows walking on Lava. |
| Magnet `vinery:magnet` | Vinery (port) | Y (pack) | Y | N | Y |  | Y | VI (Magnetic Wine aged) | Pull box 5 blocks + 1 per level; with a full inventory pull speed +0.1 per level | N |  |  | Items within 5 blocks (+1 per level) picked up at once, or pulled to you when full; sneak to pause. | Attracts Items within a small radius to the Player. |
| Partystarter `vinery:party_effect` | Vinery (port) | N | - | N | Y |  | N | I (capped) |  | N |  |  | Each hit sets off a firework at the target. | Triggers Fireworks that deal Damage when hitting Entities. |
| Teleport `vinery:teleport` | Vinery (port) | N | - | N | Y (pack) | Chorus Fruit | N | I (capped) |  | N |  | Chorus: total | Random teleport to a safe spot up to 8 blocks away. | Teleports you to a random safe spot up to 8 blocks away. |
| Trippy `vinery:trippy` (no name) | Vinery (port) | N | - | N | Y |  | N | I (capped) |  | N |  | Nausea, Tipsy: slight | Random screen shader; from the echo tools' discombobulate. | Your view keeps switching to a strange screen filter (inverted, pixelated, blurred, wobbling...) until the effect wears off. |
| Water Walker `vinery:water_walker` | Vinery (port) | Y (pack) | Y | N | Y |  | N | I (capped) |  | N |  | Oiled: total | Walk on water. | Allows Walking on Water. |
| No Cave Maps `xaerominimap:no_cave_maps` | Xaero's Minimap | N | - | N | Y |  | N | I (capped) |  | N |  | No Cave Maps (harmful): total | Server switch: minimap cave mode off. | Disables and hides cave maps on Xaero's Minimap. |
| No Cave Maps `xaerominimap:no_cave_maps_harmful` | Xaero's Minimap | N | - | N | Y |  | N | I (capped) |  | N |  | No Cave Maps: total | Same, harmful category. | Disables and hides cave maps on Xaero's Minimap. |
| No Entity Radar `xaerominimap:no_entity_radar` | Xaero's Minimap | N | - | N | Y |  | N | I (capped) |  | N |  | No Entity Radar (harmful): total | Server switch: radar off. | Disables and hides entities on Xaero's Minimap. |
| No Entity Radar `xaerominimap:no_entity_radar_harmful` | Xaero's Minimap | N | - | N | Y |  | N | I (capped) |  | N |  | No Entity Radar: total | Same, harmful category. | Disables and hides entities on Xaero's Minimap. |
| No Minimap `xaerominimap:no_minimap` | Xaero's Minimap | N | - | N | Y |  | N | I (capped) |  | N |  | No Minimap (harmful): total | Server switch: minimap off. | Disables and hides Xaero's Minimap. |
| No Minimap `xaerominimap:no_minimap_harmful` | Xaero's Minimap | N | - | N | Y |  | N | I (capped) |  | N |  | No Minimap: total | Same, harmful category. | Disables and hides Xaero's Minimap. |
| No Waypoints `xaerominimap:no_waypoints` | Xaero's Minimap | N | - | N | Y |  | N | I (capped) |  | N |  | No Waypoints (harmful): total | Server switch: waypoints off. | Disables and hides waypoints on Xaero's Minimap. |
| No Waypoints `xaerominimap:no_waypoints_harmful` | Xaero's Minimap | N | - | N | Y |  | N | I (capped) |  | N |  | No Waypoints: total | Same, harmful category. | Disables and hides waypoints on Xaero's Minimap. |
| No WM Cave Maps `xaeroworldmap:no_cave_maps` | Xaero's World Map | N | - | N | N |  | N | I (capped) |  | N |  | No WM Cave Maps (harmful): total | Server switch: world map cave mode off. | PROPOSED: Disables and hides cave maps on Xaero's World Map. |
| No WM Cave Maps `xaeroworldmap:no_cave_maps_harmful` | Xaero's World Map | N | - | N | N |  | N | I (capped) |  | N |  | No WM Cave Maps: total | Same, harmful category. | PROPOSED: Disables and hides cave maps on Xaero's World Map. |
| No World Map `xaeroworldmap:no_world_map` | Xaero's World Map | N | - | N | N |  | N | I (capped) |  | N |  | No World Map (harmful): total | Server switch: world map off. | PROPOSED: Disables and hides Xaero's World Map. |
| No World Map `xaeroworldmap:no_world_map_harmful` | Xaero's World Map | N | - | N | N |  | N | I (capped) |  | N |  | No World Map: total | Same, harmful category. | PROPOSED: Disables and hides Xaero's World Map. |

Creative Atmosphere's effects (`creativeatmosphere:*`: Warmed, Chilled, the level effects, Spicy, Frost Immunity) are not in
the table; they are described in [cold_sweat.md](cold_sweat.md) and [creative_atmosphere.md](creative_atmosphere.md) 3.2.
2026-12-17 (`temperature #130`): **Frost Immunity** (beneficial, Cold Sweat's Ice Resistance icon) replaces Cold Sweat's Ice
Resistance (effect and both potions are no longer registered): no freezing or frost damage, body held at mid chilly or
warmer, rising 1 level per 2 s. **Heat Immunity** is removed; running ones become Fire Resistance (shown as Fire Immunity),
which now also holds the body at mid warm or cooler. **Spicy** burns half a heart per 3 s for 30 s and stops fire and heat damage meanwhile.

Not in the table: `vinery:health_effect`, `vinery:luck_effect` and `vinery:resistance_effect`. The Vinery port
dropped them (alcohol_part_b.md 7.3); its wines give vanilla Health Boost, Luck and Resistance instead. Botania's brews also
carry vanilla effects; only the six Botania effects are listed under Botania.

### 2.2 Counts

| Mod | Effects | Brewable | JEED description complete |
|---|---|---|---|
| Minecraft | 33 | 29 | 33 |
| Alex's Mobs | 18 | 6 | 16 (2 partial) |
| Better Beacons | 3 | 2 (pack) | 0 |
| Botania | 6 | 6 (Brewery only) | 5 (1 wrong) |
| Brewin' & Chewin' (port) | 4 | 0 | 4 |
| Buzzier Bees | 1 | 0 | 1 (hidden in JEI) |
| Create Confectionery | 2 | 0 | 2 |
| Create Crafts & Additions | 1 | 0 | 0 (partial) |
| Creative Common | 1 | 1 | 0 |
| Ender's Delight | 1 | 0 | 1 |
| Everything Copper | 1 | 0 | 0 |
| Farmer's Delight | 2 | 0 | 1 (1 wrong) |
| Farmer's Respite | 1 | 0 | 0 (partial) |
| Fruits Delight | 18 | 0 | 18 |
| Fungi's Delight | 2 | 1 | 2 |
| Hearth & Harvest | 6 | 2 | 6 |
| Hostile Delight | 2 | 1 | 0 |
| Immersive Engineering | 7 | 0 | 6 (1 partial) |
| Immersive Petroleum | 1 | 0 | 0 |
| Monobank | 1 | 0 | 1 |
| Neapolitan | 6 | 0 | 6 |
| Oceanic Delight | 1 | 0 | 0 |
| Quark | 1 | 1 | 0 (partial) |
| Supplementaries | 1 | 0 | 1 |
| Untitled Duck Mod | 1 | 1 | 1 |
| Upgrade Aquatic | 4 | 4 | 4 |
| Via Romana | 1 | 0 | 0 |
| Vinery (port) | 13 | 0 | 10 (2 partial, 1 wrong) |
| Xaero's Minimap / World Map | 12 | 0 | 8 |
| **Total** | **151** (150 registered + Jellie) | **54** (6 of them Brewery only) | **126** |

### 2.3 Overlap groups

The `total` overlaps, grouped. Each is two ways to get the same result.

| Group | Effects | How they differ |
|---|---|---|
| Knockback resistance | Knockback Resistance (AM), Resilience (Quark) | Identical (+0.5 per level). Both brewable: two potion lines for one stat; Quark's is named "Stability" |
| No phantoms | Phantom Bane, Caffeinated, Restfulness | Phantom Bane blocks the spawn check. Caffeinated keeps resetting time since rest every tick, so the result is the same while it lasts. Restfulness resets it once |
| Wall climbing | Agility (Neapolitan), Climbing (Vinery) | Both make any wall a ladder |
| Random teleport | Chorus (Fruits Delight), Teleport (Vinery) | Both one random hop within 8 blocks |
| Immobile | Scared Still, Power Outage, Shocked | All three zero your speed; Power Outage only exists on April Fools |
| Status immunity | Stimulation = Refreshing + Sweetening | Stimulation clears both Slowness and Mining Fatigue |
| Poison immunity | Poison Resistance (AM) inside Recovering (Fruits Delight) | Recovering also covers Wither |
| Golden apple | Jellie = Regeneration + Absorption | Same healing rate and the same 4 absorption per level |
| Jump | Double Jump contains Jump Boost | Same jump height, plus the mid-air jump |
| Floating on water | Oiled (AM), Water Walker (Vinery) | Oiled also floats you in rain; Water Walker stands you on the surface |
| Underwater | Conduit Power contains Water Breathing, Night Vision, Haste | Vanilla |
| Xaero switches | each `*_harmful` and its neutral twin | Same switch, different category |

### 2.4 Category audit (harmful / helpful coloring)

Every effect has a category: BENEFICIAL, HARMFUL or NEUTRAL. Tooltips color the effect's name by it: potion and
tipped-arrow tooltips, food tooltips (Farmer's Delight, Quark), the pack's gear lines. HARMFUL is red; BENEFICIAL
and NEUTRAL are both blue. AppleSkin, Quark's saturation word and `isBeneficial()` read the category too.

The audit (2026-10-20) asked one question per effect: does the color match what the effect does to whoever has
it?

- Six didn't. CEConfig `[effects] categoryOverrides` changes them (Creative Common `MobEffectCategoryMixin`).
- Mixed effects keep their mod's category; the Note column says why.
- Vanilla keeps vanilla's choices.
- NEUTRAL and BENEFICIAL show the same blue, so nothing was moved between them.
- Own category is from `/dumppotions` 2026-10-18, and the ports' sources for Vinery and Brewin'.

| Effect | Mod | Own category | Color | Pack | Note |
|---|---|---|---|---|---|
| Speed `minecraft:speed` | Minecraft | BENEFICIAL | blue | |  |
| Slowness `minecraft:slowness` | Minecraft | HARMFUL | red | |  |
| Haste `minecraft:haste` | Minecraft | BENEFICIAL | blue | |  |
| Mining Fatigue `minecraft:mining_fatigue` | Minecraft | HARMFUL | red | |  |
| Strength `minecraft:strength` | Minecraft | BENEFICIAL | blue | |  |
| Instant Health `minecraft:instant_health` | Minecraft | BENEFICIAL | blue | |  |
| Instant Damage `minecraft:instant_damage` | Minecraft | HARMFUL | red | |  |
| Jump Boost `minecraft:jump_boost` | Minecraft | BENEFICIAL | blue | |  |
| Nausea `minecraft:nausea` | Minecraft | HARMFUL | red | |  |
| Regeneration `minecraft:regeneration` | Minecraft | BENEFICIAL | blue | |  |
| Resistance `minecraft:resistance` | Minecraft | BENEFICIAL | blue | |  |
| Fire Immunity (was Fire Resistance) `minecraft:fire_resistance` | Minecraft | BENEFICIAL | blue | |  |
| Water Breathing `minecraft:water_breathing` | Minecraft | BENEFICIAL | blue | |  |
| Invisibility `minecraft:invisibility` | Minecraft | BENEFICIAL | blue | |  |
| Blindness `minecraft:blindness` | Minecraft | HARMFUL | red | |  |
| Night Vision `minecraft:night_vision` | Minecraft | BENEFICIAL | blue | |  |
| Hunger `minecraft:hunger` | Minecraft | HARMFUL | red | |  |
| Weakness `minecraft:weakness` | Minecraft | HARMFUL | red | |  |
| Poison `minecraft:poison` | Minecraft | HARMFUL | red | |  |
| Wither `minecraft:wither` | Minecraft | HARMFUL | red | |  |
| Health Boost `minecraft:health_boost` | Minecraft | BENEFICIAL | blue | |  |
| Absorption `minecraft:absorption` | Minecraft | BENEFICIAL | blue | |  |
| Saturation `minecraft:saturation` | Minecraft | BENEFICIAL | blue | |  |
| Glowing `minecraft:glowing` | Minecraft | NEUTRAL | blue | | Vanilla; kept as vanilla has it |
| Levitation `minecraft:levitation` | Minecraft | HARMFUL | red | | Vanilla; kept |
| Luck `minecraft:luck` | Minecraft | BENEFICIAL | blue | |  |
| Bad Luck `minecraft:unluck` | Minecraft | HARMFUL | red | |  |
| Slow Falling `minecraft:slow_falling` | Minecraft | BENEFICIAL | blue | |  |
| Conduit Power `minecraft:conduit_power` | Minecraft | BENEFICIAL | blue | |  |
| Dolphin's Grace `minecraft:dolphins_grace` | Minecraft | BENEFICIAL | blue | |  |
| Bad Omen `minecraft:bad_omen` | Minecraft | NEUTRAL | blue | | Vanilla; kept |
| Hero of the Village `minecraft:hero_of_the_village` | Minecraft | BENEFICIAL | blue | |  |
| Darkness `minecraft:darkness` | Minecraft | HARMFUL | red | |  |
| Bug Pheromones `alexsmobs:bug_pheromones` | Alex's Mobs | BENEFICIAL | blue | |  |
| Clinging `alexsmobs:clinging` | Alex's Mobs | BENEFICIAL | blue | |  |
| Debilitating Sting `alexsmobs:debilitating_sting` | Alex's Mobs | NEUTRAL | blue | **HARMFUL** (red) | Magic damage down to half health; paralyses arthropods |
| Earthquake `alexsmobs:earthquake` | Alex's Mobs | HARMFUL | red | |  |
| Ender Flu `alexsmobs:ender_flu` | Alex's Mobs | HARMFUL | red | |  |
| Exsanguination `alexsmobs:exsanguination` | Alex's Mobs | HARMFUL | red | |  |
| Scared Still `alexsmobs:fear` | Alex's Mobs | NEUTRAL | blue | **HARMFUL** (red) | You can't move or jump (a Tiger, the dragon shovel) |
| Fleet-Footed `alexsmobs:fleet_footed` | Alex's Mobs | BENEFICIAL | blue | |  |
| Knockback Resistance `alexsmobs:knockback_resistance` | Alex's Mobs | BENEFICIAL | blue | |  |
| Lava Vision `alexsmobs:lava_vision` | Alex's Mobs | BENEFICIAL | blue | |  |
| Oiled `alexsmobs:oiled` | Alex's Mobs | BENEFICIAL | blue | |  |
| Orca's Might `alexsmobs:orcas_might` | Alex's Mobs | BENEFICIAL | blue | |  |
| Poison Immunity (was Poison Resistance) `alexsmobs:poison_resistance` | Alex's Mobs | BENEFICIAL | blue | |  |
| Power Outage `alexsmobs:power_down` | Alex's Mobs | NEUTRAL | blue | **HARMFUL** (red) | You can't move or jump |
| Soulsteal `alexsmobs:soulsteal` | Alex's Mobs | BENEFICIAL | blue | |  |
| Sunbird's Blessing `alexsmobs:sunbird_blessing` | Alex's Mobs | BENEFICIAL | blue | |  |
| Sunbird's Curse `alexsmobs:sunbird_curse` | Alex's Mobs | HARMFUL | red | |  |
| Tiger's Blessing `alexsmobs:tigers_blessing` | Alex's Mobs | BENEFICIAL | blue | |  |
| Long Reach `better_beacons:long_reach` | Better Beacons | BENEFICIAL | blue | |  |
| Patrol Nullifier `better_beacons:patrol_nullifier` | Better Beacons | BENEFICIAL | blue | |  |
| Phantom Bane `better_beacons:phantom_bane` | Better Beacons | BENEFICIAL | blue | |  |
| Allure `botania:allure` | Botania | BENEFICIAL | blue | |  |
| Bloodthirst `botania:bloodthirst` | Botania | BENEFICIAL | blue | | Mixed: monsters spawn in any light; you brew it on purpose (mob farms). Kept blue |
| Absolution `botania:clear` | Botania | NEUTRAL | blue | | Removes every effect, good and bad |
| Emptiness `botania:emptiness` | Botania | BENEFICIAL | blue | |  |
| Feather Feet `botania:feather_feet` | Botania | BENEFICIAL | blue | |  |
| Soul Cross `botania:soul_cross` | Botania | BENEFICIAL | blue | |  |
| Intoxication `brewinandchewin:intoxication` | Brewin' & Chewin' (port) | HARMFUL | red | | Hidden; AppleSkin and the Intoxicating Drink line rely on it being harmful |
| Raging `brewinandchewin:raging` | Brewin' & Chewin' (port) | BENEFICIAL | blue | |  |
| Sweet Heart `brewinandchewin:sweet_heart` | Brewin' & Chewin' (port) | BENEFICIAL | blue | |  |
| Tipsy `brewinandchewin:tipsy` | Brewin' & Chewin' (port) | NEUTRAL | blue | | Mixed: impairs you but delays damage taken. Kept blue |
| Sunny `buzzier_bees:sunny` | Buzzier Bees | BENEFICIAL | blue | | Hidden in JEI |
| Rest `create_confectionery:rest` | Create Confectionery | HARMFUL | red | **BENEFICIAL** (blue) | Only clears phantoms near you; nothing bad about it |
| Stimulation `create_confectionery:stimulation` | Create Confectionery | BENEFICIAL | blue | |  |
| Shocked `creativecommon:shocked` | Creative Common | HARMFUL | red | |  |
| Magic Resistance `creativeengineering:magic_resistance` | Creative Engineering (pack) | BENEFICIAL | blue | |  |
| Ender Phasing `endersdelight:phasing` | Ender's Delight | BENEFICIAL | blue | | Mixed: water hurts you, you dodge hits by teleporting. Kept blue |
| Copper Poisoning `everythingcopper:copper_poisoning` (no name) | Everything Copper | HARMFUL | red | |  |
| Comfort `farmersdelight:comfort` | Farmer's Delight | BENEFICIAL | blue | |  |
| Nourishment `farmersdelight:nourishment` | Farmer's Delight | BENEFICIAL | blue | |  |
| Caffeinated `farmersrespite:caffeinated` | Farmer's Respite | BENEFICIAL | blue | |  |
| Alienating `fruitsdelight:alienating` | Fruits Delight | BENEFICIAL | blue | |  |
| Appetizing `fruitsdelight:appetizing` | Fruits Delight | BENEFICIAL | blue | |  |
| Steady (was Astringent) `fruitsdelight:astringent` | Fruits Delight | NEUTRAL | blue | | Mixed: no sliding on ice or slime |
| Brightening `fruitsdelight:brightening` | Fruits Delight | BENEFICIAL | blue | |  |
| Chorus `fruitsdelight:chorus` | Fruits Delight | NEUTRAL | blue | | Random hop |
| Cycling `fruitsdelight:cycling` | Fruits Delight | BENEFICIAL | blue | | Mixed: turns levels into orbs (Mending). Kept blue |
| Digesting `fruitsdelight:digesting` | Fruits Delight | BENEFICIAL | blue | |  |
| Disgusted `fruitsdelight:disgusted` | Fruits Delight | HARMFUL | red | | Put on mobs by Alienating |
| Heal Aura `fruitsdelight:heal_aura` | Fruits Delight | BENEFICIAL | blue | |  |
| Leaf Piercing `fruitsdelight:leaf_piercing` | Fruits Delight | BENEFICIAL | blue | |  |
| Lozenge `fruitsdelight:lozenge` | Fruits Delight | BENEFICIAL | blue | |  |
| Rage Aura `fruitsdelight:rage_aura` | Fruits Delight | NEUTRAL | blue | | Mixed: pulls idle mobs to you (taunt). Kept blue |
| Recovering `fruitsdelight:recovering` | Fruits Delight | BENEFICIAL | blue | |  |
| Refreshing `fruitsdelight:refreshing` | Fruits Delight | BENEFICIAL | blue | |  |
| Shrinking `fruitsdelight:shrinking` | Fruits Delight | BENEFICIAL | blue | |  |
| Sliding `fruitsdelight:sliding` | Fruits Delight | NEUTRAL | blue | | Boats slide on land |
| Suspicious Smell `fruitsdelight:suspicious_smell` | Fruits Delight | BENEFICIAL | blue | |  |
| Sweetening `fruitsdelight:sweetening` | Fruits Delight | BENEFICIAL | blue | |  |
| Concrete Feet `immersiveengineering:concrete_feet` | Immersive Engineering | HARMFUL | red | |  |
| Conductive `immersiveengineering:conductive` | Immersive Engineering | HARMFUL | red | | Drawback on copper / iron / gold armor sets |
| Flammable `immersiveengineering:flammable` | Immersive Engineering | HARMFUL | red | | Drawback on wooden armor |
| Flashed `immersiveengineering:flashed` | Immersive Engineering | HARMFUL | red | |  |
| Slippery `immersiveengineering:slippery` | Immersive Engineering | HARMFUL | red | |  |
| Sticky `immersiveengineering:sticky` | Immersive Engineering | HARMFUL | red | |  |
| Stunned `immersiveengineering:stunned` | Immersive Engineering | HARMFUL | red | | Put on endermen |
| Anti-Fire `immersivepetroleum:anti_fire` (no name) | Immersive Petroleum | BENEFICIAL | blue | |  |
| Thief `monobank:thief` | Monobank | HARMFUL | red | |  |
| Agility `neapolitan:agility` | Neapolitan | NEUTRAL | blue | | Climb walls (Climbing is blue too) |
| Berserking `neapolitan:berserking` | Neapolitan | BENEFICIAL | blue | |  |
| Harmony `neapolitan:harmony` | Neapolitan | BENEFICIAL | blue | |  |
| Slipping `neapolitan:slipping` | Neapolitan | NEUTRAL | blue | **HARMFUL** (red) | Random shoves; from banana peels, Bananarrows, Plantain Spiders |
| Sugar Rush `neapolitan:sugar_rush` | Neapolitan | NEUTRAL | blue | | Mixed: faster, then slower |
| Vanilla Scent `neapolitan:vanilla_scent` | Neapolitan | BENEFICIAL | blue | |  |
| Resilience `quark:resilience` | Quark | BENEFICIAL | blue | |  |
| Overencumbered `supplementaries:overencumbered` | Supplementaries | HARMFUL | red | |  |
| Intimidation `untitledduckmod:intimidation` | Untitled Duck Mod | BENEFICIAL | blue | |  |
| Insomnia `upgrade_aquatic:insomnia` | Upgrade Aquatic | HARMFUL | red | | Brings phantoms sooner |
| Repellence `upgrade_aquatic:repellence` | Upgrade Aquatic | NEUTRAL | blue | | Poisons mobs that touch you |
| Restfulness `upgrade_aquatic:restfulness` | Upgrade Aquatic | BENEFICIAL | blue | |  |
| Vibing `upgrade_aquatic:vibing` | Upgrade Aquatic | NEUTRAL | blue | | Heals mobs that touch you (for pets) |
| Travel Fatigue `via_romana:travellers_fatigue` | Via Romana | HARMFUL | red | | Fast-travel cooldown |
| Armor `vinery:armor_effect` | Vinery (port) | BENEFICIAL | blue | |  |
| Climbing `vinery:climbing_effect` | Vinery (port) | BENEFICIAL | blue | |  |
| Explosion `vinery:creeper_effect` | Vinery (port) | HARMFUL | red | | You explode |
| Double Jump `vinery:double_jump` | Vinery (port) | BENEFICIAL | blue | |  |
| Experience `vinery:experience_effect` | Vinery (port) | BENEFICIAL | blue | |  |
| Frosty Armor `vinery:frosty_armor` | Vinery (port) | NEUTRAL | blue | | Mixed: armor and damage, slower, freezing |
| Better than Golden Apples! `vinery:jellie` | Vinery (port) | BENEFICIAL | blue | |  |
| Lava Walker `vinery:lava_walker` | Vinery (port) | BENEFICIAL | blue | |  |
| Magnet `vinery:magnet` | Vinery (port) | BENEFICIAL | blue | |  |
| Partystarter `vinery:party_effect` | Vinery (port) | BENEFICIAL | blue | |  |
| Teleport `vinery:teleport` | Vinery (port) | BENEFICIAL | blue | | Random safe hop |
| Trippy `vinery:trippy` (no name) | Vinery (port) | BENEFICIAL | blue | **HARMFUL** (red) | Screen filter only, inflicted by the dragon shovel; Nausea is red too |
| Water Walker `vinery:water_walker` | Vinery (port) | BENEFICIAL | blue | |  |
| No Cave Maps `xaerominimap:no_cave_maps` | Xaero's Minimap | NEUTRAL | blue | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No Cave Maps `xaerominimap:no_cave_maps_harmful` | Xaero's Minimap | HARMFUL | red | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No Entity Radar `xaerominimap:no_entity_radar` | Xaero's Minimap | NEUTRAL | blue | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No Entity Radar `xaerominimap:no_entity_radar_harmful` | Xaero's Minimap | HARMFUL | red | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No Minimap `xaerominimap:no_minimap` | Xaero's Minimap | NEUTRAL | blue | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No Minimap `xaerominimap:no_minimap_harmful` | Xaero's Minimap | HARMFUL | red | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No Waypoints `xaerominimap:no_waypoints` | Xaero's Minimap | NEUTRAL | blue | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No Waypoints `xaerominimap:no_waypoints_harmful` | Xaero's Minimap | HARMFUL | red | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No WM Cave Maps `xaeroworldmap:no_cave_maps` | Xaero's World Map | NEUTRAL | blue | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No WM Cave Maps `xaeroworldmap:no_cave_maps_harmful` | Xaero's World Map | HARMFUL | red | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No World Map `xaeroworldmap:no_world_map` | Xaero's World Map | NEUTRAL | blue | | Server switch; Xaero ships a neutral and a harmful twin on purpose |
| No World Map `xaeroworldmap:no_world_map_harmful` | Xaero's World Map | HARMFUL | red | | Server switch; Xaero ships a neutral and a harmful twin on purpose |

### 2.4b Inventory list: permanent column (2026-11-20, plan_diet_books_r2.md B2, `interface #24`)

The inventory's effect list (wide mode) draws timed effects in the first column and permanent ones in a second
column 120 px to its right, each column with vanilla's row spacing for its own count (Creative Common
`mixin/EffectColumnsMixin`: redirects of `renderBackgrounds`, `renderIcons`, `renderLabels` inside `renderEffects`;
the `getActiveEffects` call stays Raspberry Pie's filter). One column (vanilla) when the list is compact, when less
than 240 px is free, or when every effect is timed or every effect is permanent.

Permanent (`client/PermanentEffects.isPermanent`): ambient instances (beacon, conduit); gear effects: the armor and
held-tool scripts (`kubejs/data/creativecommon/kubejs/effects/armor_effects.js`, `tool_effects.js`) call
`effect/GearEffectMarks.mark(entity, effect)` after each refresh, the server compares each player's set at the end of
the tick and sends `creativecommon:gear_effects` only when it changed; an instance of a marked effect with at most
100 ticks left counts (a longer potion of the same effect stays timed); sources added with
`PermanentEffects.addSource(Predicate)` (Raspberry Pie: diet flat buffs and slot effects). No charm rows exist yet, so
charms mark nothing. Taking gear off: its effect shows as timed for up to 2 s until it runs out. Just Enough Effect
Descriptions hovers work in both columns; JEI's exclusion area covers only the first column.

### 2.5 HUD icons: auto-hidden effects (audit 2026-10-31, TODO `potions/effects #8`)

How the game decides (Forge 43.3.9, decompiled): the HUD (`Gui#renderEffects`) draws an icon only when
`IClientMobEffectExtensions#isVisibleInGui` and `MobEffectInstance#showIcon()` are true. The inventory list checks only
`isVisibleInInventory`, never `showIcon`, so every effect below already showed in the inventory. The five-argument
`MobEffectInstance(effect, ticks, level, ambient, visible)` sets `showIcon = visible`, so a mod that only wanted to drop
particles also hid the icon.

Fix: CEConfig `[effects] forceHudIcon` (client, read live; `mixin/GuiEffectIconMixin`) forces the icon for listed effects
from any source; CEConfig `[effects] forceHudIconItems` (server; `mixin/LivingEntityUseItemIconMixin` marks the item in
`LivingEntity#completeUsingItem`) turns the icon on for every effect added while one of the listed items is finished, so
the same effect from armor stays hidden; pack-owned foods use the six-argument constructor (no particles, icon on).

Compound parts (`mob-and-block-tweaks #13`, 2026-12-16): the hidden parts a compound really applies (Caffeinated's Phantom
Bane, the `HeldEffectParts` ones) show nowhere but in the compound's own text. `HeldEffectParts.addPart` switches the item
rule above off (the `farmersrespite` entry had turned Phantom Bane's HUD icon on for every coffee), and
`mixin/InventoryHiddenPartsMixin` leaves them out of the inventory list while the compound is active
(`CompoundEffects.isHiddenPart`). A visible Phantom Bane (potion, beacon) still shows.

| Effect | Source | Hidden how | Decision |
|---|---|---|---|
| Intoxication | every alcoholic drink (backportedBrewin `BnCFoods`, `alcohol_drinks.js`) | 5-arg, visible false | **shown** (`forceHudIcon`) |
| Travel Fatigue | Via Romana | 5-arg | **shown** (`forceHudIcon`) |
| Thief | Monobank | 5-arg | **shown** (`forceHudIcon`) |
| Sweet Heart, Nourishment, Speed | Mead, Pale Jane, Saccharine Rum, the Brewin' dishes, Cocoa Fudge (`BnCFoods`) | 5-arg | **shown** (6-arg, backportedBrewin -04) |
| Haste | Baklava (Creative Delight `DelightfulBackportFoods`) | 5-arg | **shown** (6-arg) |
| Armor `piece` / `set` / `mount` and dragon tool `held` effects | `armor_effects.js`, `tool_effects.js` | 5-arg, `visible: false` | hidden: refreshed every tick, the tooltip is the indicator |
| Echo set Night Vision + Phantom Bane, D&D visor, PneumaticCraft and SecurityCraft night vision, Felsic regeneration | gear | hidden | hidden: gear-sustained |
| Spice of Life (Apple Pie) milestone benefits | SoL | 5-arg, permanent | hidden (decided 2026-10-31): permanent icons |
| Completionist banner, raid Glowing, camera flash, Quark held chicken, Sophisticated Backpacks slowness, Create Misc gear, mob-side effects | various | hidden | hidden: auras, mobs, short marks |
| Builder's Tea Haste (Create), Canned Pufferfish (Canned Goods), Farmer's Respite foods, Immersive Weathering foods | third-party | 5- or 6-arg, hidden | **shown** (`forceHudIconItems`, 2026-10-31); Builder's Tea from an open-ended pipe: `mixin/CreateTeaPipeIconMixin` |
| Anti-Fire (Immersive Petroleum) | `isVisibleInGui` / `isVisibleInInventory` false | client extension | hidden: internal marker |

Builder's Tea spilling out of an open-ended pipe gives Haste for `[effects] pipeTeaHasteSeconds` (20;
`potions/effects #15`, `development/creativeEngineering` `CreateTeaPipeIconMixin`). Open: more fluids drinkable from an
open-ended pipe (the pack's drink fluids, `OpenEndedPipe.registerEffectHandler`; TODO `potions/effects #16`).

### 2.6 Swaps and removals (TODO `potions/effects #9`, built 2026-10-31)

CEConfig `[effects] remap` and `removed` (server, read live; `potion/EffectRules`, `mixin/LivingEntityEffectRemapMixin` on
`LivingEntity#addEffect`) swap or refuse an effect from every source: foods, cakes, potions already brewed, commands,
mob code. `mixin/FruitsDelightEffectFuncMixin` does the swap inside Fruits Delight's `EffectFunc` so jam and jelly
tooltips name the new effect; `global.foodEffectSwaps` (`food_values.js`) does it for plain food tooltips.

| Change | How |
|---|---|
| Agility (Neapolitan) -> Climbing (Vinery), same durations | remap; food tooltips: bananas, banana bread, dried banana, banana ice cream and milkshake, strawberry banana smoothie, adzuki curry |
| Chorus (Fruits Delight) -> Teleport (Vinery) | remap + `EffectFunc` mixin. Teleport is players only, no dismount, no Forge chorus event |
| Resilience (Quark) -> Knockback Resistance (Alex's Mobs) | remap (Quark Delight's crab gives it by command); Resilience mixes removed (`potions.js` REMOVED_POTIONS); new mix Awkward + Crab Shell -> Knockback Resistance (no crab claw exists; decided 2026-10-31) |
| Restfulness and Insomnia (Upgrade Aquatic) removed, with the Flare | removed; their 4 potions' mixes removed; the Flare only came from Insomnia on a Phantom (no natural spawn); `removed_mobs.js` refuses it joining a level; spawn egg in `global.removedItems` |
| Power Outage (Alex's Mobs) removed | removed (only source: the April Fools grizzly bear AI) |
| Suspicious Smell (Fruits Delight) removed (1.4.0) | registered but no longer applied (`[effects] removed`), hidden in JEED; running ones end by themselves |
| Rustic Delight and Miner's Delight Haste potion ids (1.4.0) | potion ids remapped to Creative Common's Haste potions (2.10) |

All six old effects are in JEED's `hidden_effects` (`config/jeed-client.toml`). The effects stay registered (other mods'
code names them).

### 2.7 Compound effects (TODO `potions/effects #10`, built 2026-10-31)

`potion/CompoundEffects` holds the part list; the parts are listed under "When Applied:" in item tooltips
(Creative Compat `compat/CompoundEffectTooltip`: potions, foods, Vinery wines, Botania brews through
`BotaniaBrewEffects`), the JEED hover (`mixin/JeedEffectRendererMixin`) and the
JEED page text ("Compound of: ...", `mixin/JeedEffectInfoMixin`). Text only, except Caffeinated's Phantom Bane.

| Compound | Parts | Notes |
|---|---|---|
| Caffeinated (Farmer's Respite) | Phantom Bane | Its +10% speed and +20% attack speed show as its own modifiers. Phantom Bane is really applied, hidden, same time (Creative Delight `CaffeinatedPhantomBane`); Caffeinated's own tick (Time Since Rest set to -24000 every tick, phantoms gone for days after) is canceled (`CaffeinatedEffectMixin`). Decided 2026-10-31 |
| Stimulation (Create Confectionery) | Refreshing, Sweetening | Same result: clears Slowness and Mining Fatigue each tick (the parts refuse them) |
| Recovering (Fruits Delight) | Poison Resistance, Wither Immunity (text) | |
| Double Jump (Vinery) | Jump Boost (same level), One Mid-Air Jump (text) | With Jump Boost on too, the higher jump power counts (fixed 2026-10-31, backportedVinery -06; upstream replaced Jump Boost's) |
| Flashed (Immersive Engineering) | Slowness, Screen Flash (text) | -15% speed is exactly Slowness I |
| Sunbird's Blessing (Alex's Mobs) | Slow Falling, Elytra Lift (text) | |
| Cat's Grace (`creativecommon:cats_grace`) | Speed II, Jump Boost II, Fleet-Footed, Feather Feet, Invisibility while Still (text) | Brewed from Swiftness II + Cat Whisker (90 s, 4 min). `HeldEffectParts` applies the four, hidden. `effect/CatsGrace`: after 3 s without moving a hidden Invisibility is added; movement, an attack, an item or block use or an opened container removes it, looking around does not. An Invisibility from a potion or beacon is visible in the HUD and left alone (PET-41, PET-55, PET-57) |

Not compounds: Sugar Rush (Speed then Slowness, in sequence), the auras (Heal Aura, Alienating, Vibing, Repellence give
effects to others), Frosty Armor, Armor, Berserking, Brightening (no existing parts).

**Phantom Bane ending** (any source) resets the player's Time Since Rest to 0, as after sleeping (decided 2026-10-31).
Finding: Better Beacons' spawner check returns from the whole phantom spawn pass, so one player with Phantom Bane skips
phantom spawns for every player after them in the list (TODO `potions/effects #13`). FIXED 2026-11-02 (Creative Brewing,
not yet in `mods/`): `mixin/better_beacons/PhantomSpawnerBaneSkipMixin` hands the spawner's player loop
(`level.players()` in `PhantomSpawner.tick`) a list without the Phantom Bane players, so Better Beacons' check never
meets one and only those players are skipped. Test EF-32.

**Golden apple wine:** Jellie Wine gives Regeneration + Absorption + Resistance + Fire Resistance at the wine's level (the
enchanted golden apple set); the "Better than Golden Apples!" effect (`vinery:jellie`) is unregistered (decided
2026-10-31). Vinery wine entries take several effects: `wine|a+b+c|level|ticks` (`WineEffects`, backportedVinery -06).

### 2.8 Copper poisoning (TODO `potions/effects #11`, built 2026-10-31)

Everything Copper's Copper Poisoning is instant and only came from eating a Copper Nugget (level II, 4 damage through its
own sources). Its tick now gives Poison I for `effectPoisonSeconds` (4) per level instead (`CopperPoisoningEffectMixin`).

Gear: every player has a next roll time (persistent data `ce_copper_poison_roll`, game time), `intervalSeconds` (300)
+- `jitterSeconds` (120) apart. At a roll the four armor slots, the hotbar and the offhand are scanned for Everything
Copper items whose `state` NBT is `oxidized` (waxed or not). Each piece poisons with `chancePerPiece` (0.15), so n pieces
give 1 - 0.85^n (4 pieces: 48%). A hit: Poison I for `baseSeconds` (4) + `secondsPerExtraPiece` (2) per piece after the
first, capped at `maxSeconds` (20). Creative and spectator players are skipped. All CEConfig `[copper_poisoning]`.
Cost: one game-time compare per player per second; the 14-stack scan only at a roll. Chance numbers are first guesses.

### 2.9 Toxin (TODO `ocean-foods #1`, `#2`, built 2026-12-09)

`creativecommon:toxin` (Creative Common, Java `effect/Toxin`): Wither's damage (1 every `40 >> amplifier` ticks, through
armor, can kill) under its own damage source `creativecommon.toxin` (death messages "succumbed to toxin"; damage tag
`creativecommon:chemical`), with Slowness II, Weakness II and Nausea as hidden held parts (`HeldEffectParts`, listed as
compound parts in tooltips and JEED; ruling DF22). Hearts draw as vanilla's poisoned hearts (`ToxinHeartsMixin`). Undead
are immune. Milk does not cure it: Toxin has no curative items, and its hidden parts take the holder's (none), so milk
leaves the slowness, weakness and warp on too; the description says so. Magic Resistance stops its damage ticks the way
it stops Poison's (a tick deals nothing while Toxin's level is at most Magic Resistance's, above it the per-level cut):
`MagicResistanceEffect` counts Toxin as listed in `[magic_resistance].negatedEffectTicks` whatever the config says.
Icon: a palette swap of vanilla Poison's, palette E (owner, 2026-12-09; DF22).

Hidden parts leave at the end of the tick in which their holder was removed (`HeldEffectParts.dropLater`), never inside the
removal event: milk and `/effect clear` post it while they walk the effect map, and a second removal there stops the server
(`effects #33`).

Food (rulings OC1, DF22): eating an item in `#creativecommon:toxin/raw` gives Toxin I for 30 s at 25%, one in
`#creativecommon:toxin/cooked` at 0.5%; the food's own effects stay. Creative Delight fills the tags
(`creativedelight/toxin_tags.js`): raw Pufferfish, Fugu Slice, Lionfish, Blobfish and their raw cans; Cooked Lionfish and
its can, Fugu Roll, Pufferfish Broth and its can, Plate of Stuffed Pufferfish. Foods that take a generic fish tag are not
covered.

Mobs (rulings DF26, DF27; audit `toxin_mob_audit.csv`): Toxin is always level I. Poison from a mob in
`#creativecommon:toxin/strong` (Alex's Mobs komodo dragon, centipede head, mimic octopus; Upgrade Aquatic box jellyfish)
becomes Toxin I for 30 s, from one in `#creativecommon:toxin/weak` (pufferfish; Upgrade Aquatic lionfish; Alex's Mobs
rattlesnake) Toxin I for 15 s, whatever level, length or difficulty the mob used. The Poison is replaced, not added to
(agent reading of "apply Toxin": the owner picked these mobs as Toxin sources). The mimic octopus only poisons while it
mimics a pufferfish, so only that attack gives Toxin. Tag entries are optional (a removed mod drops out); other
poisoners (cave spider, bee, witch, platypus) keep Poison. Targets immune to Poison stay immune to this Toxin: undead, the
mobs that refuse Poison themselves (komodo dragon, rattlesnake), and spiders and cave spiders (they ask the event, so the
handler skips them). How (`Toxin.onMobPoison`, low priority on
`MobEffectEvent.Applicable`, so a Poison another handler refused stays refused): the mods call `addEffect` with no source
entity, so the poisoner is the target's last attacker (`getLastHurtByMob`) when that hit was at most 10 ticks ago. Each
of these mobs hurts the target just before poisoning it; 10 ticks also covers a bite the target's hurt cooldown swallowed
(the rattlesnake and mimic octopus poison even then), as the earlier hit's attacker stays recorded. Limit: Poison from
another source (a witch's splash, a tipped arrow) within 10 ticks of such a mob's hit also becomes Toxin; and a bite
swallowed by the cooldown of another attacker's hit keeps the mob's Poison.

Potions (ruling DF23; Creative Common `effect/CommonPotions`, mixes in Creative Brewing's `potions.js`
`TOXIN_POTION_MIXES`): Potion of Toxin (`creativecommon:toxin`, Toxin I for 30 s) = Potion of Poison II + Fugu Slice
(with Ocean's Delight). Antidote (`creativecommon:antidote`) = Potion of Toxin + Fermented Spider Eye (with Ocean's
Delight), or Awkward Potion + raw Lionfish (with Upgrade Aquatic). No long or strong forms. The Antidote holds the
instant effect `creativecommon:antidote` (`effect/AntidoteEffect`, pale green `#C8E6B4`), which removes Toxin (and its
parts) and Poison; splash, lingering and tipped-arrow forms come from the vanilla container mixes like every potion, and
the mixes are item-agnostic, so Create's Automatic Brewing, the Mechanical Mixer and the IE Mixer brew them too. The
Antidote effect has no icon texture yet (an instant effect never shows in the HUD; JEED's page shows a missing sprite).
Tests EF-35 to EF-43.

### 2.10 Steady, Haste, potions and worn effects (1.4.0)

**Steady** (`fruitsdelight:astringent`, row `food-tuning #68`): no slipping, no plate, tripwire or dripleaf triggers, and
nothing slows the holder but the Slowness effect. Canceled: soul sand and honey speed and jump factors; slime, flesh, soap
and entrails brakes; webs, bushes, powder snow, bamboo spikes, sticky basket, razor wire; every speed modifier below zero
from any mod (the modifiers stay but do not count); wading, falling, climbing and air drag in snow, leaf layers and thick
webs; weak jumps; sinking into soft ground; sprint lock while freezing. Leaf thorns do not prick a Steady walker (sprinting
still does). Kept: Slowness, Pinned, Shocked and wire holds, slow falls (wall and honey slides, Slow Falling), water, lava,
sneaking, item use and fall cushioning. Code: Creative Common `effect/SteadyRules`, Creative Atmosphere `surface/`.

**One Haste potion** (`potions/effects #17`): Creative Common's `haste`, `long_haste`, `strong_haste`. Rustic Delight's and
Miner's Delight's old potion ids are remapped to them (`swaps/effects_potions.json`), so old bottles still work. Haste +
fermented spider eye gives Miner's Delight's Mining Fatigue (3 min); Creative Common's own Mining Fatigue (prismarine
crystals, 1.5 min) stays. Haste is also given by held Felsic (I) and Dragon (II) tools ([armor_effects.md](armor_effects.md)).

**New potions** (`potions/potions #7`): Potion of Fleet-Footed (Swiftness II + roadrunner feather) and Potion of Climbing
(Leaping + dried banana; with Jump Boost I for the same time). 3 min, 8 min with redstone, no strong form. Fleet-Footed
widens the view by 12.5 % (was 25 %).

**Vinery potions** (1.4.0): Water Walker (awkward + lily pad), Lava Walker (Water Walker + fermented spider eye; the long
one gives the long one), Magnet (thick + iron block, because awkward + iron block is Resistance) and Experience (awkward +
bottle o' enchanting). 3 min, 8 min with redstone; Magnet and Experience II with glowstone for 1:30, the walkers have no
strong form. Splash, lingering, arrows, buckets and mixers follow as for any potion. Allure has none. Water Walker's
effect color is water blue (`0x3296E6`), Lava Walker's orange-red.

**Worn armor effects** run `[effects] armorEffectSeconds` (40) and are given again at `armorEffectRenewSeconds` (10) left
([armor_effects.md](armor_effects.md), `effects #23`).

**Mango:** Mango Jello, Jelly, Milkshake, Salad and Tea and the Orange Mango, Peach Mango and Mango Pineapple Smoothies no
longer give Rage Aura (`fruit #5`); a raw ghost pepper gives it for 10 s.

### 2.11 Phantoms (`mob-and-block-tweaks #14`)

Creative Common, `[phantoms]` in `creativecommon-common.toml`: phantoms attack only players with more than
`sleeplessNights` (5) nights in a row without sleep, counted at sunrise (`onlySleepless`, true). A slept night starts again.
A phantom flees a player with Phantom Bane within `baneFleeRange` (16) blocks and is gone after `baneDespawnSeconds` (10),
without drops; a named or persistent one flees but stays. Phantom Bane ending still resets the time without sleep.
Code: `effect/PhantomRules`, `effect/PhantomFear`.

## 3. What the pack changes

- **Potions for effects that had none** ([potions.md](potions.md) 2.1, 2.2): 12 vanilla effects (`kubejs:*`), Long Reach,
  Phantom Bane and Magic Resistance (`creativeengineering:*`), Haste from Rustic Delight, Luck and Bad Luck mixes. Those
  give the Brew, Arrow and Fluid columns their `Y (pack)` entries.
- **Effect potions on every machine** ([potions.md](potions.md)): any potion above is a `create:potion` fluid, bottled,
  splashed, lingered and tipped by machine.
- **Magic Resistance** ([armor_effects.md](armor_effects.md) 2.5): the pack's one own effect, registered in
  [magic_resistance.js](../kubejs/startup_scripts/magic/magic_resistance.js); the damage cut is Creative Common's
  `MagicResistanceEffect`. Its JEED provider (JEI page) is written by Creative Equipment's `jeed_gear_effects.js` from the gear effect rows (2026-11-23, `effect-text #1`): the Felsic set and the Dragon set (both chestplates).
- **Effect descriptions, one place:** every pack-side effect text is in
  [creativeengineering/lang/en_us.json](../kubejs/assets/creativeengineering/lang/en_us.json). The KubeJS pack sits
  above the mod jars, JEED's bundle and the Vinery donor jar, so a key there wins. It holds three kinds of line:
  - **Placeholders:** [gen_effect_descriptions.py](../tools/gen_effect_descriptions.py) writes
    `TODO: write a description for X` for a registered effect with no description anywhere. 10 are left (F2). The
    PROPOSED texts in 2.1 are there to replace them once you approve them.
  - **Ported:** before a placeholder is written, the script uses a `PORTED` text if there is one, taken from another
    effect-description mod. `--sources` lists what each mod says about the effects still on a placeholder. The
    sources checked on 2026-10-20 (jars in the git-ignored `tools/.cache/effect_desc_sources/`):
    - JEED 1.16.5-1.6, 1.19.2-1.18, 1.20-2.2.5 and 1.21-2.3.5;
    - MEED 8.1.0, Effect Insights 26.3.1, Effect Descriptions 8.0.2 and Potion Descriptions 1.8.
    Only Travel Fatigue was found ("Prevents fast travel.", Effect Insights).
  - **Fixes:** hand-written replacements for wrong, partial or misspelt texts (F3). The script leaves these alone.
  The ports' own effects (Vinery from the 1.5.5 donor jar, `trippy` from the port's lang, Brewin' from 4.5.0) already
  had right texts, except Teleport, Double Jump and Frosty Armor, which are fixed here too (TODO `ui/effects #3`).
- **JEED item lists** ([jeed_providers.js](../kubejs/server_scripts/other/jeed_providers.js)): one
  `jeed:effect_provider` recipe per effect, through `R.jeedProvider`.
  - **What JEED finds by itself** (`EffectInfo.buildStaticCache`): every food's `FoodProperties` effects (KubeJS food
    edits included), suspicious stew per flower, the beacon for vanilla beacon effects, every potion through its
    `jeed:potion_provider`, and its own 20 vanilla recipes (spawn eggs, conduit, turtle helmet, totem).
  - **What the file adds**, in the same kinds:
    - spawn eggs of mobs that inflict an effect (vanilla, Alex's Mobs, UA, Quark, Neapolitan);
    - blocks, fluids and gear: IE fluid buckets and the chemthrower, tesla coils, the beacon for Better Beacons, the
      Monobank, signs for Via Romana;
    - food and drink that applies its effect in code: Create Confectionery chocolate, Gambler's and Builder's Tea,
      chocolate coins, Abnormals Delight drinks, Fish Oil, Supplementaries candy and pancakes;
    - the pack's gear, read from `global.armorEffects` / `global.toolEffects`, plus the echo armor set;
    - Botania brews (vial, flask, incense stick, blood pendant, by `brewKey` NBT);
    - Vinery wines (moved here from `alcohol.js`) and the Vinery standard banner's configured effect;
    - the command block for the 12 Xaero's switches, only when Xaero's mods are loaded (fixed 2026-10-22, scratch
      run: they are client-only, so every dedicated server boot logged 12 `[NCH] jeedProvider failed` errors).
  - **Potion carriers:** a `jeed:potion_provider` for the potion buckets, potion bundles, the IE potion bullet and
    PneumaticCraft gun ammo, so each appears filled with every potion of the effect.
  - **Coverage:** every effect but hidden Sunny now has at least one item on its JEI page. 83 provider recipes; the
    rest are covered by JEED itself. `effect_audit.py` reports any that lose them.
  - **Helper:** `R.jeedProvider` now takes NBT items, drops ids that don't exist (one bad id makes JEED drop the whole
    recipe) and skips unregistered effects. `R.jeedPotionProvider` is new.
- **Level caps** (`[effects] levelCaps` in `creativecommon-common.toml`, built 2026-11-19): `namespace:effect=LEVEL`;
  the defaults hold the 87 `Leveled N` effects of 2.1 at level I. Creative Common's `MobEffectInstanceLevelCapMixin`
  caps `getAmplifier()`, so food, drink, potion and JEED tooltips, the inventory list, the client sync and the
  effect's own code all read the cap, and caps both stored levels before `update()` merges two instances (vanilla
  compares the raw fields, so an uncapped III with a short duration would otherwise replace a longer I). Vinery's
  wine tooltip reads its level through an instance for the same cap; an aging wine of a capped effect gains only
  duration. Client and server, read live.
- **Category overrides** (2.4): CEConfig `[effects] categoryOverrides`, Creative Common `potion/EffectCategories` +
  `mixin/MobEffectCategoryMixin` (`getCategory()` and `isBeneficial()`). It is a common config, read live.
- **Shocked** (built 2026-12-09 and 2026-12-10, rulings in [plan_shocked_electrified.md](old_plans_need_execute/plan_shocked_electrified.md); full
  description in [electrified_blocks.md](electrified_blocks.md)): `[shocked]` in `creativecommon-common.toml` has
  `immunitySeconds` 3 (R85: only a live hold that reaches its maximum throw, after `wireHoldMaxSeconds` 4, throws at the
  maximum and gives 3 s of immunity to electricity, and Shocked ends; no immunity from long Shocked),
  `wireHoldChance` 0.1, 0.25, 0.5 with `wireHoldThrowBase` 0.4 and `wireHoldThrowMax` 2.0 (R70, R83, R87 to R96: wires,
  and items swung at live rows and pylons, hold mobs and players in the air too; jump or crouch breaks a hold except at
  HV; switching items breaks it below Shocked II; the throw lifts by tier; Faraday boots stop it at LV, boots and
  leggings up to MV, the full set at HV; `WireHold`), line holds and breaks for rods, leads, bolts, grapples and lassos
  (R98 to R105, R114 to R117; `LineShocks`, `LineRules`), IE-matched push (damage / 10, up to 12) and drain (R88, R95,
  R106: no burn-out unless the source is drained to 0), Dragon Loot armor as Faraday armor (R110), and death messages
  ("was electrocuted", shock-blamed deaths, "discovered the dangers of electricity" for lines; R107, R108, R112,
  `ShockDeaths`). The push of a wire or row follows the change of position, not the look direction (R75). Shock damage
  defaults 16, 40, 120 at full power; the energy per shock setting is gone. Tests ELB-19 to ELB-44, EF-43.
- **Effects on gear:** [armor_effects.md](armor_effects.md) (set bonuses, Night Vision + Phantom Bane on echo armor,
  dragon gear).

## 4. Limits and decisions

### Findings (2026-10-19)

- **F1. Three things show a raw lang key in game.**
  - `vinery:trippy`: the port kept the effect (D3) but not its name. "Sensory Perception" only existed in the 1.3.10
    jar, and neither the 1.5.5 donor jar nor the port's `vinerybackport` lang has `effect.vinery.trippy`. Add it to
    the port's lang.
  - `everythingcopper:copper_poisoning`: the mod ships no name. Add `effect.everythingcopper.copper_poisoning` to the
    KubeJS lang.
  - Untitled Duck Mod's Intimidation tipped arrow (base and long): no `item.minecraft.tipped_arrow.effect.intimidation`.
    The potion, splash and lingering names exist. Add "Arrow of Intimidation".
  - (`immersivepetroleum:anti_fire` has an empty name too, but it's hidden from the HUD and inventory, so nobody sees
    it.)
- **F2.** 2026-10-20: 10 left on `TODO`, kept as placeholders (your call). No other effect-description mod describes
  them, except Travel Fatigue, now ported (section 3). Copper Poisoning has a placeholder now (`EXTRA_EFFECTS`).
  **11 effects have no real JEI description:** Long Reach, Patrol Nullifier, Phantom Bane, Magic Resistance,
  Anti-Fire, Travel Fatigue, the 4 Xaero World Map switches (all `TODO` placeholders) and Copper Poisoning (nothing at
  all: with no name key the generator can't see it). PROPOSED text for each is in 2.1.
  Checked 2026-10-31: 11 `TODO` placeholders in the overlay: Long Reach, Patrol Nullifier, Phantom Bane, Copper
  Poisoning, Anti-Fire, the 4 Xaero switches, Dioxide, Collapsing. Magic Resistance now has its text (Poison and Wither
  immunity, magic damage cut). Copper Poisoning's text must describe its new tick (Poison I per level, 2.8).
- **F3.** FIXED 2026-10-20: all 11 plus the 5 typo lines (Sticky too) replaced in the pack's lang overlay, with the
  2.1 texts. **11 descriptions are wrong or incomplete:**
  - Wrong: Comfort (JEED describes an older Farmer's Delight that cleared Slowness/Hunger/Weakness; 1.2.4 only heals
    slowly), Soul Cross (5% of the killed mob's health, not yours), Teleport (random direction, not "forward").
  - Partial: Knockback Resistance and Resilience (level II is full immunity), Power Outage (joke text), Shocked (full
    stop, not "reduced"), Flashed (leaves out the slow), Caffeinated (leaves out the phantom reset), Double Jump
    (leaves out the Jump Boost part), Frosty Armor (leaves out the freezing).
  - Typos in JEED's own text: "hearths" (Absorption, Health Boost), "Negated damaged cause by falling" (Feather Feet),
    "slows do" (Sticky), "mob natural mob spawning" (Emptiness). Overriding a JEED text is one lang key in the pack's
    overlay.
- **F4.** FIXED 2026-10-20: `gen_effect_descriptions.py` writes and keeps placeholders only for registered effects
  (`mob_effects.json`), so the 7 stale ones are gone. **Placeholder bookkeeping is stale.** The overlay has 17 `TODO` rows: 10 for live effects (F2) and 7 for effects
  that don't exist (`essence:wet`, `warbrode:wet`, four `xaerominimap:*_beneficial`,
  `xaeroworldmap:no_world_map_beneficial`). The generator keeps those because some jar still names them. The old TODO.md said
  47 left, todo.txt about 70; [TODO](todo/todo.csv) `ui/effects #1` now carries the 17.
- **F5. 12 total-overlap groups (2.3). Your call** which to keep. The two that cost something: Resilience and Knockback
  Resistance are two brewable potion lines for one stat (drop Quark's crab brew or AM's bear-fur brew), and Caffeinated
  gives the whole of Phantom Bane for free from tea and coffee, which undercuts the Phantom Bane potion and the echo
  armor set bonus. Both settled 2026-10-31 (2.6, 2.7): Resilience is remapped to Knockback Resistance and its brews
  removed (crab shell now brews Knockback Resistance); Caffeinated is a compound that applies Phantom Bane. The other
  10 groups are still open (TODO `potions/potions #8`).
- **F6.** FIXED 2026-10-23 (user: remove Buzzier Bees' luck brews, keep the pack's; TODO `potions/potions #5`):
  `potions.js` removes every `Mix` whose output is a luck or bad luck potion, then adds the pack's six rows (clover and
  silverfish bottle, then redstone and glowstone on each; `potions.js` 88-94). Strong luck / bad luck brew with glowstone;
  only the fermented spider eye corruption is gone. DEPLOYED with 1.1.03.
  **Luck is brewed twice.** Buzzier Bees 5.0.1 already registers awkward + four-leaf clover -> Luck, Luck + redstone
  -> long, + glowstone -> strong, + fermented spider eye -> Bad Luck, and Bad Luck + redstone -> long, + glowstone -> strong
  (`BBMobEffects.registerRecipes`, all real `PotionBrewing.Mix` entries via Blueprint `DataUtil.addMix`; checked
  against the 5.0.1 jar 2026-10-21). The pack's `LUCK_POTION_MIXES` rows 1, 2 and 4 in `potions.js` add three of
  those again, which probably shows twice in JEI's brewing and Automatic Brewing pages (EF-05). potions.md 2.3 says
  "Luck had no brew"; that's out of date. Only the silverfish bottle -> Bad Luck row (row 3) is new.
- **F7.** DECIDED 2026-10-20: keep it hidden (your call: "hide sunny"). The setting is in both `config/` and
  `configs_edited/root_config/`. Correction 2026-10-21: it no longer shows anywhere. More Mooblooms (in the pack since
  1.0.6) removes Buzzier Bees' moobloom and strips the buttercup from every tag (no Sunny stew), and its
  `disableSunny = true` (`config/moremooblooms-common.toml` + configs_edited) denies the effect outright, `/effect give`
  included ([mooblooms.md](mooblooms.md) 4.11, MB-82 passed on a scratch server). That is the "purge sunny" item in
  section 7, done. **Sunny is hidden from JEI. Your call.** `config/jeed-client.toml` `hidden_effects = ["buzzier_bees:sunny"]`. If
  that was deliberate (it's a mob-side effect), fine; otherwise remove it.
- **F8.** FIXED 2026-10-23: the nectar, Cherry Cream Soda, Dune Platter and Yucca Gateau Slice are in `removedItems`
  (D1 of the brief: all four); the soda is no longer a Slow Falling provider. DECIDED 2026-10-20: remove it. Passion fruit isn't in the game, and the drink is already hidden in JEI
  (TODO `ui/effects #6`). **Passion Aloe Nectar does nothing.** It gives Atmospheric's Relief effect, and Atmospheric isn't installed.
  (Corrected 2026-10-21 from the Abnormals Delight 4.1.2 jar: it has no food value either, so it does nothing at all; it is out
  of JEI because `NectarItem` only gets a creative tab when `atmospheric` is loaded; its one recipe needs `atmospheric`.
  Plan: [briefs/ui_effects.md](briefs/ui_effects.md).)
- **F9.** FIXED 2026-10-19 (header now points at `MagicResistancePotions` and `CB_POTION_MIXES`). **Stale comment:** [magic_resistance.js](../kubejs/startup_scripts/magic/magic_resistance.js) lines 19-23 say
  Magic Resistance has no potion; Creative Common's `MagicResistancePotions` added base, long and strong.
- **F10. Exports predate the ports.** `mob_effects.json`, `potions.json` and `foods.json` were from 2026-10-18 18:30; the
  Vinery and Brewin ports went into `mods/` at 2026-10-19 00:50. The table uses the port sources for those two mods
  and `effect_audit.py` drops the three removed Vinery effects (`EFFECT_OVERRIDES`). Dumps refreshed 2026-10-30 00:40
  (client `/dumpall`): the three effects are absent there. FIXED 2026-12-25: the overrides are gone and
  `effect_audit.py` takes a name it cannot find in a lang file from the dump.
- **F11.** FIXED 2026-10-20, and the finding was partly wrong. JEED does list every `FoodProperties` food by itself
  (`EffectInfo.buildStaticCache`). What it missed were code-applied foods, mobs, blocks, gear and brews; section 3
  adds them all. **Food sources are partial in JEI.** JEED lists items that give an effect only for vanilla effects (its own 20
  provider recipes) and the Vinery wines. The Food column here has the rest (from `/dumpfood`); a generated
  `jeed:effect_provider` set from `foods.json` would put them in JEI too.
- **F12. Unbrewable beneficial effects. Your call** whether any should get a potion: Fleet-Footed, Orca's Might, Oiled,
  Agility/Climbing, Water Walker, Lava Walker, Magnet, Experience, Allure. The 18 Fruits Delight effects, Neapolitan and
  Vinery are food-only by design. Water Walker, Lava Walker, Magnet and Experience have potions since 1.4.0 (2.10);
  Allure gets none. Agility is remapped to Climbing since 2026-10-31 (2.6), so only Climbing is left of
  that pair. Fleet-Footed and Climbing have potions since 1.4.0 (2.10).
- **F13.** FIXED 2026-10-20: CEConfig `[effects]` makes it BENEFICIAL (blue), with 5 more recolours from the 2.4
  audit. **Rest is filed as harmful.** Create Confectionery registers it `HARMFUL`, so it shows red, although all it does
  is remove nearby phantoms. Cosmetic.

### Known limits

- **Provider sources were read from the effect-owning mods' code** (the 25 mods in 2.1), plus vanilla and the
  code-applied foods a bytecode scan of every jar found (`finishUsingItem` / `affectConsumer` calling `addEffect`).
  Other mods' mobs that inflict vanilla effects aren't listed (e.g. a mod's venomous spider giving Poison).
- **Botania's brew table is copied** from `BotaniaBrews.registerBrews` (440.2), not read at runtime; a Botania update
  that adds a brew needs a row.
- **Category overrides change the color everywhere the category is read**, including AppleSkin and Quark's
  saturation word on foods that give them (none of the six comes from a food).

- **Values are read from code at these versions.** A mod update can change any of them; `effect_audit.py` only checks
  names and descriptions, not behaviour.
- **Suspicious stew effects** (flowers) and mob-applied effects aren't in the Food column.
- **Botania's Brewery** brews vanilla effects too; the Brew column only counts the brewing stand for those.
- **Code-applied drinks:** Gambler's Tea, Builder's Tea, the Abnormals Delight drinks and the Create Confectionery
  chocolate apply their effects in code, so `/dumpfood` misses them; they were added to the Food column by hand.

### Rejected options

- **One table per mod:** easier to read, but you asked for one table with the mod as a column, and one table sorts and
  searches as a whole.
- **Generating the table:** the behavior, overlap and description columns are judgement, not data. The mechanical
  columns are checked by `effect_audit.py` instead.

### Planned from the scratchpad (2026-10-24)

Brief: [briefs/ui_effects.md](briefs/ui_effects.md). Nothing here is built.

- [TODO](todo/todo.csv) `ui/effects #9` (bug): the three Potion Bundles items do not render on the JEI effect provider pages although they are in
  the `potion_carriers` provider list ([jeed_providers.js](../kubejs/server_scripts/other/jeed_providers.js)). FIXED 2026-10-26
  (server script, `/reload`): Potion Bundles 1.6's base item model has no texture and draws only through its `uses`
  1 to 3 overrides (`PotionBundleUtils` `Uses` key); JEED copies each provider stack and adds only `Potion`, so the
  stacks had no `Uses` and drew nothing. The three bundles are now given as `{Uses:3}` stacks (a `forge:partial_nbt`
  provider; JEED keeps the NBT, `EffectInfo` copies and calls `PotionUtils.setPotion`). EF-21.
- [TODO](todo/todo.csv) `ui/effects #10`: the "Hostile Mobs" effect's provider page collapses to one grouped entry and gets descriptions. Open: which
  effect this is (no effect of that name in the dump or the Hostile Delight lang), and whether JEED's provider recipe accepts a
  tag as one entry (else a stand-in item).
- [TODO](todo/todo.csv) `ui/effects #11`: Weak Stomach (`fungidelight:weak_stomach`) gets a provider listing the cap foods; the cause (foods in
  `fungidelight:alcohol_reaction`) and the trigger (alcohol or any non-water potion) are worded separately.

### One Haste effect (2026-11-01, `potions/effects #17`)

No mod in the pack registers a second Haste effect; the overlap was two potion lines with the same effect. Built in 1.4.0
as one potion line (2.10).

## 5. File map

- [tools/effect_audit.py](../tools/effect_audit.py): names, descriptions, placeholders, potion and arrow names, JEI sources.
- [tools/gen_effect_descriptions.py](../tools/gen_effect_descriptions.py): writes the `TODO` placeholders and `PORTED` texts; `--sources` searches other description mods (`tools/.cache/effect_desc_sources/`, git-ignored).
- [kubejs/assets/creativeengineering/lang/en_us.json](../kubejs/assets/creativeengineering/lang/en_us.json): description overlay (placeholders, ported and fixed text).
- [kubejs/server_scripts/other/jeed_providers.js](../kubejs/server_scripts/other/jeed_providers.js): every `jeed:effect_provider` / `jeed:potion_provider` recipe.
- [neoCraftHelper.js](../kubejs/startup_scripts/func/neoCraftHelper.js) `jeedProvider`, `jeedPotionProvider`: the recipe helpers.
- [EffectCategories.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/potion/EffectCategories.java), [MobEffectCategoryMixin.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/MobEffectCategoryMixin.java), CEConfig `[effects]`: category overrides.
- [kubejs/assets/kubejs/lang/en_us.json](../kubejs/assets/kubejs/lang/en_us.json): potion and arrow names for the `kubejs:*` and `creativeengineering:*` potions.
- [kubejs/startup_scripts/cooking/potions.js](../kubejs/startup_scripts/cooking/potions.js): pack potions and brewing mixes.
- [kubejs/startup_scripts/magic/magic_resistance.js](../kubejs/startup_scripts/magic/magic_resistance.js): the pack's effect.
- [kubejs/server_scripts/_lib/dump_potions.js](../kubejs/server_scripts/_lib/dump_potions.js) (`/dumppotions`) -> `kubejs/exported/mob_effects.json`, `potions.json`.
- [kubejs/server_scripts/_lib/dump_food.js](../kubejs/server_scripts/_lib/dump_food.js) (`/dumpfood`) -> `kubejs/exported/food/foods.json`.
- [config/vinery-common.toml](../config/vinery-common.toml) `effects`: wine -> effect table.
- `config/jeed-client.toml`: `hidden_effects`.
- Port sources: [MobEffectRegistry.java](../development/backportedVinery/src/main/java/net/satisfy/vinery/core/registry/MobEffectRegistry.java), [BnCEffects.java](../development/backportedBrewin/src/main/java/umpaz/brewinandchewin/common/registry/BnCEffects.java).

## 6. Offline checks

- `python3 tools/effect_audit.py`: 140 effects, 44 carried by a potion, 120 potions. 23 problems on 2026-10-19 (F1,
  F2, F4); 15 on 2026-10-20: the 10 kept placeholders and the F1 names and arrows. Each fix should take its line off
  the list.
  - **`no JEI source`** (new 2026-10-20) flags an effect with no item on its JEI page. It counts:
    - food (`foods.json`), potions and the vanilla beacon effects;
    - JEED's own recipes, the effect ids written in `jeed_providers.js`;
    - the gear registries and the Vinery wine config.
    Hidden effects are exempt. None on 2026-10-20.
  - `--json` prints the per-effect table: name, category, description and source, potions with their four item names,
    `jei_sources`, `hidden_in_jei`.
- `python3 tools/gen_effect_descriptions.py --sources`: what the other effect-description mods say about each effect
  still on a placeholder. Writes nothing.
- After a boot: `/dumppotions` then the audit.

## 7. Changes

- add intimidation arrow name
- describe soul cross more
- examine 2 luck brews, overlap is ok if both ingredients unique/very similar
- fold resilience into kb resistance
- caffinated adds speed too?
  - if not, add. caffinated and phantom bane coexist, caffinated is superset of speed and phantom bane
    - implement phantom bane in caffinated same way as beacon/armor phantom bane, if that is better for performance 
    - purge sunny from game (w/o patching the mod itself, license) (done: More Mooblooms `disableSunny`, F7)
    - include the unbrewable effects in the writeup, but keep the brewing limited to the wine until the effect shuffle (replaced for Water Walker, Lava Walker, Magnet and Experience: they have potions since 1.4.0, 2.10)

## 8. In-game test suite

Creative, `/effect give @s <id> 60 <amp>` for effects without an item. JEI: the effect list is under the JEED
ingredient type.

- [ ] **EF-01 Raw names (F1):** `/effect give @s vinery:trippy` and `everythingcopper:copper_poisoning` -> the HUD shows
  the raw `effect.*` key. Search JEI for "Arrow of" -> the Intimidation arrows show a raw key. All three show a name
  once F1 is fixed.
- [ ] **EF-02 JEED placeholders (F2):** JEI -> Long Reach -> the page shows Long Reach's written description, no "TODO: write a description" text (superseded by EF-47, [brief](briefs/ui_effects.md)).
- [ ] **EF-03 Comfort (F3):** survival, saturation empty (AppleSkin), hurt, no Regeneration, eat Beef Stew -> half a
  heart every 4 s; no Slowness/Hunger/Weakness removal (`/effect give @s slowness` first, it stays).
- [ ] **EF-04 Soul Cross (F3):** with Soul Cross, kill a cow (10 HP) -> heal 0.5 HP; kill an iron golem (100 HP) -> heal 5.
- [ ] **EF-05 Luck once (F6, after the 2026-10-23 fix):** JEI -> Potion of Luck -> R: one awkward + four-leaf clover
  recipe on the brewing page and one per bottle type on Automatic Brewing; strong Luck only from Luck + a Hearth and
  Harvest horseshoe enchanted with Fortune (any level; DF7 in plan_serious_fixes.md), glowstone on Luck gives nothing;
  Luck + fermented spider eye gives nothing. Awkward + silverfish bottle -> Bad Luck, + redstone -> long Bad Luck.
- [ ] **EF-06 Resilience = Knockback Resistance (F5):** drink Potion of Stability, get hit by a zombie -> half knockback;
  add Knockback Resistance (AM) -> none. Strong Stability alone -> none.
- [ ] **EF-07 Caffeinated vs phantoms (F5):** stay awake 3+ nights drinking Black Tea before each night -> no phantoms.
- [ ] **EF-08 Shocked:** stand next to an active Tesla coil -> you can't walk while Shocked. Levels and other sources: ELB-01 to ELB-06.
- [ ] **EF-09 Teleport direction (F3):** drink Chorus Wine five times on a flat field -> you land in random directions,
  within 8 blocks.
- [ ] **EF-10 Double Jump:** drink Clark Wine -> jump height as with Jump Boost I; press jump in mid-air -> second jump.
- [ ] **EF-11 Sunny in JEI (F7):** search JEI for "Sunny" -> no effect entry.
- [ ] **EF-12 Passion Aloe Nectar (F8):** `/give @s abnormals_delight:passion_aloe_nectar` -> the item shows the red
  REMOVED line (`removedItems` doesn't unregister it); JEI search "nectar" / "Passion" -> no Abnormals Delight
  entries; latest.log `[jeiRemove]` lists no recipe for it. Same for Cherry Cream Soda, Dune Platter, Yucca Gateau
  Slice.
- [ ] **EF-21 Potion bundles on provider pages (2026-10-26):** `/reload`, JEI -> Regeneration effect page: the three
  potion bundles show, drawn full (3 bottles) in the potion's color, hover names the Regeneration bundle.
- [ ] **EF-20 Slow Falling sources:** JEI -> Slow Falling effect page -> Red Wine and the potions, no Cherry Cream Soda.
- [ ] **EF-13 Pack effect potions as fluid:** JEI fluid list -> "Potion of Long Reach", "Potion of Magic Resistance" and
  "Potion of Intimidation" `create:potion` stacks exist.
- [ ] **EF-14 Heal Aura hits undead:** eat Peach Jam near a zombie -> the zombie takes damage every 3 s. *2026-12-04 scratch server (r1204, SQ-W3G-06): the recipe, tag, data or server half only passed; the rest needs the game.*
- [ ] **EF-15 JEI item lists:** *Server half: scratch server PASSED 2026-10-22 (SQ-OM-00 the 83 line, no warning after the Xaero skip; SQ-OM-16 no empty ingredient, Health Boost lists the Vinery standard, Solaris and Stal Wine, Sunny none; Cherry Cream Soda still has no recipe, its bug stays open).* check `logs/latest.log` for `jeed_providers.js: 88 effect provider recipes` (singleplayer; a dedicated server logs 76, the client-only map switches absent) and no
  `jeedProvider` warnings. Then open these pages in JEI:
  - Rest: four Create Confectionery chocolates.
  - Allure: a brew vial, flask, incense stick and blood pendant, all of Allure.
  - Shocked: the Create Crafts & Additions tesla coil.
  - Flammable: the IE and IP fuel buckets, the chemthrower and the four wooden armor pieces.
  - Phantom Bane: the beacon and the four echo armor pieces.
  - Health Boost: the Vinery standard (banner), Solaris and Stal Wine.
  - No Minimap: a command block.
- [ ] **EF-16 Potion carriers:** JEI -> Regeneration. The potion bucket (three kinds), potion bundles (three kinds),
  the IE potion bullet and PneumaticCraft gun ammo each show filled with a Regeneration potion.
- [ ] **EF-17 Fixed descriptions:** JEI -> Comfort reads "Heals half a heart every 4 seconds..."; Absorption says
  "hearts", not "hearths"; Teleport says "random safe spot"; Travel Fatigue reads "Prevents fast travel."
- [ ] **EF-18 Category colours:** `/give @s create_confectionery:bar_of_white_chocolate`, hover it -> Rest is blue.
  Hover the dragon shovel -> Sensory Perception and Scared Still are red. In `config/creativeengineering-common.toml`,
  delete the `create_confectionery:rest` line under `[effects]` and save -> Rest goes red again with no restart.
- [ ] **EF-19 Sunny stays hidden:** search JEI for "Sunny" -> no effect entry (same as EF-11, after the config was
  confirmed).

- [ ] **EF-22 Intoxication icon:** drink a Beer -> Intoxication's icon is on the HUD (top right) as well as in the inventory.
- [ ] **EF-23 Food icons:** eat Cocoa Fudge and a Baklava slice -> Speed and Haste icons on the HUD, no particles. Drink
  Builder's Tea, a Farmer's Respite tea, eat Canned Pufferfish and an Immersive Weathering food -> their effect icons show;
  with the dragon set on, its Fire Resistance stays without an icon. Stand under an open-ended pipe spilling Builder's
  Tea -> Haste icon on the HUD. Scratch: SQ-EFX-13 (food icons), SQ-EFX-18 (dragon set Fire Resistance stays hidden).
- [ ] **EF-24 Compound tooltip:** hover a Coffee -> "When Applied:" lists Phantom Bane above the speed lines; a Stimulation
  chocolate bar lists Refreshing and Sweetening; Clark Wine lists Jump Boost and One Mid-Air Jump.
- [ ] **EF-25 JEED page:** JEI -> Caffeinated effect -> text ends "Compound of: Phantom Bane."; hover the icon -> Phantom Bane
  under "When Applied:".
- [ ] **EF-26 Swaps in tooltips:** hover a banana -> Climbing (not Agility); a chorus jelly -> Teleport.
- [ ] **EF-27 Removed effects hidden:** JEI search "Resilience", "Restfulness", "Insomnia", "Power Outage", "Agility" ->
  no effect entries; Flare spawn egg absent.
- [ ] **EF-28 Phantoms after coffee:** drink Coffee, skip sleep 4 nights -> no phantoms while Caffeinated lasts; after it
  ends, Statistics -> Time Since Rest restarted from 0.
- [ ] **EF-29 Jellie Wine:** hover -> four effect lines (Regeneration, Absorption, Resistance, Fire Resistance); drink -> all four.
- [ ] **EF-31 Double Jump with Jump Boost:** drink Clark Wine, then `/effect give @s minecraft:jump_boost 60 1` -> jumps
  as high as Jump Boost II alone, and the mid-air jump still works.
- [ ] **EF-30 Oxidized copper:** wear four oxidized copper pieces for 20 min -> poisoned at least once; tooltip-free, Poison
  icon only.
- [ ] **EF-32 Phantom Bane skips one player only:** two players (or a bot) awake 4+ days at night in the open, the first
  in the player list with `/effect give <p1> better_beacons:phantom_bane 600`; within a few spawn passes phantoms come
  for the second player, none for the first.
- [ ] **EF-33 Level caps:** hover Pond Water, an Ice Sickle and an aged Cristel Wine -> Blindness, Fire Resistance and
  Water Breathing show no level number (level I); a Strong Swiftness potion still shows Speed II. Drink the wine ->
  inventory list shows Water Breathing with no level number.
- [ ] **EF-34 Description edits (2026-11-29):** after a restart, the JEI effect pages read: Dolphin's Grace names sprint
  swimming near a dolphin; Shocked says it is applied after Tesla coil electric damage; Horse Boost names no item;
  Power Outage has no page.
- [ ] **EF-35 Toxin effect (`ocean-foods #1`, `#2`):** survival, full armor, `/effect give @s creativecommon:toxin 20 0`
  -> hearts turn poison green, 1 damage every 2 s through the armor, no Slowness, Weakness or Nausea icon but walking is
  slower (Slowness II), a punch does less damage (Weakness II) and the screen warps; at 1 HP it keeps hurting and kills,
  the death message reads "<name> succumbed to toxin". A zombie given Toxin keeps no effect.
- [ ] **EF-36 Toxin JEI page and tooltip:** JEI -> Toxin effect page -> the description says milk does not cure it and an
  Antidote does, then "Damage over Time, like Wither", Slowness II, Weakness II and Nausea as its parts; the icon is
  vanilla Poison's. The Antidote effect page reads "Instantly cures Toxin and Poison."
- [ ] **EF-37 Toxin from raw fish (`ocean-foods #2`):** eat 20 raw Pufferfish (or Lionfish, Fugu Slice, Blobfish) with
  `/effect clear @s` between -> about 5 give Toxin (30 s) besides the fish's own effects. Eat 20 Cooked Lionfish or Fugu
  Rolls -> no Toxin (0.5% each). `/kubejs hand` holding a Pufferfish lists `#creativecommon:toxin/raw`; holding a
  Fugu Roll, `#creativecommon:toxin/cooked`.
- [ ] **EF-38 Milk and Magic Resistance against Toxin (DF22):** `/effect give @s creativecommon:toxin 30 0`, drink milk
  -> Toxin, the slowness and the warp stay. `/effect give @s creativecommon:magic_resistance 60 0`, then Toxin I again ->
  no damage ticks (no hurt flash) while both last; Toxin II (`... toxin 30 1`) under Magic Resistance I -> ticks hurt
  for less (20% cut).
- [ ] **EF-39 Toxin and Antidote brewing (DF23):** brewing stand: Potion of Poison II + Fugu Slice -> Potion of Toxin;
  Potion of Toxin + Fermented Spider Eye -> Antidote (pale green); Awkward Potion + raw Lionfish -> Antidote. Gunpowder
  and Dragon's Breath give Splash and Lingering forms of both. JEI lists the same brews in Create's Automatic Brewing.
  Drink a Potion of Toxin -> Toxin I for 30 s.
- [ ] **EF-40 Antidote cures (DF23):** with Toxin (`/effect give @s creativecommon:toxin 30 0`) and Poison
  (`/effect give @s minecraft:poison 30 0`), drink an Antidote -> both gone, and the slowness, weakness and warp with them.
  Throw a Splash Antidote at a poisoned villager -> its Poison is gone. A Lingering Antidote cloud cures a player who
  walks in.
- [ ] **EF-41 Toxin from strong mobs (DF26, DF27):** survival, Normal difficulty, no armor. Let a komodo dragon, a
  centipede (Alex's Mobs, in caves), a box jellyfish and a mimic octopus mimicking a pufferfish (scare it with a fish-eater
  nearby, or wait for it to puff) each hit you, with `/effect clear @s` between -> each gives Toxin I for 30 s (inventory
  shows "Toxin" with no level number, 0:30) and no Poison. On Hard the length stays 30 s.
- [ ] **EF-42 Toxin from weak mobs and the rest (DF26, DF27):** touch a puffed pufferfish, get stung by a lionfish (in
  water) and bitten by a rattlesnake, `/effect clear @s` between -> each gives Toxin I for 15 s and no Poison (the
  rattlesnake's Poison III is gone). A cave spider and a bee still give vanilla Poison. A zombie in water next to a
  pufferfish (puffed) gets neither. A villager next to a puffed pufferfish gets Toxin, not Poison
  (`/data get entity @e[type=villager,limit=1,sort=nearest] ActiveEffects` lists `creativecommon:toxin`, 300 ticks).
- [ ] **EF-43 Shocked immunity, holds and lines (R75, R85 to R117):** hold a live LV wire for 4 s (chance 1.0) -> thrown at the maximum, Shocked ends, 3 s of immunity; jump out of a hold early -> a smaller throw, no immunity; lightning and a Tesla coil never start immunity. Walk into a live side face backward -> pushed back along the approach, not the look direction. A fishing line across a live LV wire holds and zaps, breaks after 4 s. Full list: ELB-19 to ELB-44.
- [ ] **EF-44 Brightening and the Saturation brew gone (potions/potions #8):** `/effect give @s fruitsdelight:brightening`
  -> no effect (`[effects] removed`); eat a blueberry food -> no Brightening; JEI and JEED list no Brightening; JEI has no
  brewing recipe thick potion + golden carrot -> Potion of Saturation (SQ-EFX-19).
- [ ] **EF-45 Oiled and Clinging hold their parts (potions/potions #8):** `/effect give @s alexsmobs:oiled 30` -> Water
  Walker comes with it, hidden, for the same time, and goes when Oiled is milked off; `/effect give @s
  alexsmobs:clinging 30` -> Climbing the same; both show the part under "When Applied:" on the potion or food tooltip and
  in the JEED page (SQ-EFX-20).
- [ ] **EF-46 JEED descriptions for the 11 placeholders (ui/effects #1):** the JEED pages of Long Reach, Patrol
  Nullifier, Phantom Bane, Copper Poisoning, Collapsing, Dioxide, Anti-Fire and the four Xaero switches show the 2.1
  texts (no "TODO", no "From ..." sentence); Copper Poisoning says Poison I for 4 seconds per level (SQ-EFX-21 for the
  lang file; the page look is a hand check in user_checks.md).

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **EF-53:** ([c_gameplay.qb](todo/build_1_4_0/tests_draft/c_gameplay.qb)) Phantoms: none after 4 sleepless nights, some after 5, a slept night starts the count again (B117). Action: a bot on a platform at y 70 at midnight; `time add 24000` with a pause, four times, `/zph 100`; a fifth time, `/zph 100`; a night in a bed; `/zph 100`. Expected: the count reads 4: 100 spawner passes make no phantom; 5: they make some; after the bed 0 and none again.
- [ ] **EF-54:** ([c_gameplay.qb](todo/build_1_4_0/tests_draft/c_gameplay.qb)) A phantom leaves a player with 4 sleepless nights alone and attacks one with 5. Action: a vulnerable bot at midnight with 4 nights; a phantom summoned 12 blocks above it, hits on the bot listed for 40 s; one more night, the same again. Expected: no hit at 4 nights; at least one phantom hit at 5.
- [ ] **EF-55:** ([c_gameplay.qb](todo/build_1_4_0/tests_draft/c_gameplay.qb)) Phantom Bane: phantoms fly away and are gone after 10 s without drops; a named one stays. Action: a bot with Phantom Bane on a platform; one plain phantom and one named, 8 blocks away; distances after 6 s, count after 14 s; `/zph 50` with 5 nights. Expected: after 6 s neither is within 14 blocks; after 14 s the plain one is gone and no membrane lies there; the named one still exists; no phantom spawns for the bot.
- [ ] **EF-56:** ([c_gameplay.qb](todo/build_1_4_0/tests_draft/c_gameplay.qb)) Durian foods no longer give Suspicious Smell. Action: `/cdevtest food` on baked durian, durian pie, jello and jelly; a bot eats jelly bread with durian jelly; `effect give` of the effect. Expected: no food lists `fruitsdelight:suspicious_smell`; the bot does not get it from the bread nor from the command.
- [ ] **EF-57:** ([e_steady_after_step6.qb](todo/build_1_4_0/tests_draft/e_steady_after_step6.qb)) Steady: cobwebs, soul sand and honey do not slow its holder; without it they do. Action: two pigs fall through 14 layers of cobweb, one with Steady; two bots walk 14 blocks of soul sand, one with Steady. Expected: the Steady pig stands on the ground after 4 s with 10 health, the other still hangs in the webs; the Steady bot walks at normal speed (about 0.2 blocks a tick), the other clearly slower.
- [ ] **EF-58:** ([e_steady_after_step6.qb](todo/build_1_4_0/tests_draft/e_steady_after_step6.qb)) Steady walks every slowing block at the speed of grass; without it each of them slows. Action: two bots, one with Steady, walk 24 lanes of 16 blocks side by side; `steady_check.py lanes` compares the speeds. Expected: Steady: at least 0.88 of its grass speed in every lane on dry ground (0.85 in powder snow and powdered sugar); the plain bot is slower than it in each; water slows both alike, honey fluid and rice slow only the plain one.
- [ ] **EF-59:** ([e_steady_after_step6.qb](todo/build_1_4_0/tests_draft/e_steady_after_step6.qb)) Steady starts and ends without a step; gains, Slowness and holds still count; sprint while freezing. Action: a bot standing still: the speed attribute on grass, in a web, with Steady, cleared again, with a foreign loss, gain and hold, with Slowness; then a sprint while freezing, with and without Steady. Expected: speeds in order 0.1, 0.05, 0.1, 0.05, 0.1 (loss of 40 % ignored), 0.12 (gain of 20 % kept), 0 (hold kept), 0.085 (Slowness I kept), 0.05 at the end; freezing: sprints at 0.26 or more with Steady, 0.22 or less without.
- [ ] **EF-60:** ([e_steady_after_step6.qb](todo/build_1_4_0/tests_draft/e_steady_after_step6.qb)) Steady jumps full height from honey, snow, powder snow, with Sticky and freezing, and climbs a thick web at ladder speed. Action: two bots jump side by side on each surface, `/zpth watch` every tick; `steady_check.py jump` compares the highest points. Expected: Steady rises at least 1.15 blocks everywhere (grass jump: 1.25); without it honey, 6 snow layers, powder snow and Sticky give at most 0.85 of that; in a web of 5 x 5 x 8 Steady climbs at least 2.5 blocks in 30 ticks, the plain bot at most 0.7 of it.
- [ ] **EF-61:** ([e_steady_after_step6.qb](todo/build_1_4_0/tests_draft/e_steady_after_step6.qb)) Steady keeps the fall cushion of leaf and snow piles, is not locked in snow, and Slow Falling still slows. Action: husks fall 14 blocks onto stone, a full leaf pile and a 3 block snow pile, each with and without Steady; one pushed sideways deep in the snow pile; one Steady husk with Slow Falling. Expected: each pair ends with the same health; stone hurts (under 15 of 20), leaves and snow hurt less; the push moves only the Steady husk; Slow Falling: still in the air after 2 s.
- [ ] **EF-62:** ([e_steady_after_step6.qb](todo/build_1_4_0/tests_draft/e_steady_after_step6.qb)) Steady in razor wire and in a 6 layer leaf pile: the wire hurts but does not slow, a walk is not pricked, a sprint is (fixed in step 6 part 3b). Action: bots with and without Steady walk 14 blocks of razor wire; a vulnerable bot walks 10 times through 22 blocks of 6 layer oak leaves, without and then with Steady, and then sprints through them 10 times with Steady. Expected: in razor wire the Steady bot walks at 0.19 blocks a tick or more and loses health, the other one is far slower; a walker in 6 layers keeps full health with Steady as without it; the sprinter with Steady loses some.
- [ ] **EF-63:** ([h_engineering_server.qb](todo/build_1_4_0/tests_draft/h_engineering_server.qb)) Builder's Tea spilling from an open pipe gives Haste for 20 s, not 1 s. Action: a Fluid Tank of tea, a Mechanical Pump on a creative motor and one open pipe; a bot stands in the outflow; its effect read. Expected: Haste with 300 to 400 ticks left (20 s, given again while the tea flows); it was 21.
- [ ] **CQ-EF-64** ([h_client.qb](todo/build_1_4_0/tests_draft/h_client.qb)): Steady: effect page, ladder line, WTHIT without a slowdown, not sunk into mud. Action: the JEED page of Steady; the ladder text in the language file; WTHIT on corn and a third person view on mud, each without and with Steady. Expected: text: the ladder line as built; LOOK: as the look lines say.

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [x] **EF-65:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Magnet reaches 5 blocks, 6 at level II. Expected: level I leaves it, level II brings it into the inventory. *2026-12-29 scratch server PASSED (r1229).*
- [x] **EF-66:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Experience effect: a 10-point orb gives 10, 15 and 20 points. Expected: total 10, 25, 45. *2026-12-30 scratch server PASSED (r1229).*
- [ ] **EF-67:** ([k_client.qb](../tools/scratch_query/batches/r1229/k_client.qb)) JEED: the hazard cans are listed under Poison. Expected: LOOK: the can is on the Poison page.

### 1.4.0 leftovers 2 tests (open)

Rows of scratch run r1231 ([run doc](testing/scratch_run_2026-12-31.md): boots and setup). Each line names its batch.

- [ ] **EF-70:** ([k_client.qb](../tools/scratch_query/batches/r1231/k_client.qb)) Armor from Frosty Armor shows as frost icons on the armor bar. Expected: armor reads 4, 19 and 24, then 20; LOOK: frost icons only while the effect lasts.

## 9. History

- 2026-12-18 (run r1219): Brightening removed (`[effects] removed`, JEED hidden), Saturation brew dropped, Oiled holds Water Walker and Clinging holds Climbing (CompoundEffects, HeldEffectParts; `potions/potions #8`); the 11 placeholder JEED descriptions written from 2.1 (`ui/effects #1`). Tests EF-44 to EF-46.
- 2026-11-23: Magic Resistance JEED provider from the armor effect rows, listing the Felsic and Dragon armor (`effect-text #1`; Equipment `jeed_gear_effects.js`).
- 2026-11-19: 2.1 reworked: Food column dropped; Fruit, Leveled, Max lv and Level desc added (scaling read from
  the code); Super moved next to Subset; 11 missing effects added (Fungi's Delight, Hearth & Harvest, Hostile
  Delight, Oceanic Delight); Magic Resistance id now `creativecommon:`.
- 2026-11-06 (plan_cb_polish.md 1, 2): the frameworks, rules, categories, compound lines, Magic Resistance and every
  Creative potion moved from Creative Brewing to Creative Common (`creativecommon:` ids, config `[effects]` and
  `[magic_resistance]` in `creativecommon-common.toml`); gear rows and copper poisoning to Creative Equipment;
  `jeed_providers.js`' gear block to Equipment's `gear_jeed.js`. Paths in this writeup older than this line name the
  old places.
- 2026-10-19: this writeup: table of all 140 effects (vanilla, 25 mods, the pack), counts, overlap groups, findings
  F1 to F13, tests EF-01 to EF-14; `tools/effect_audit.py`. Behavior read from decompiled jars and the Vinery and Brewin
  port sources. No game code changed.
- 2026-10-19: F9 fixed (magic_resistance.js header).
- 2026-10-20: the ui/effects TODO rows.
  - JEI item lists for every effect (`jeed_providers.js`; the Vinery wine providers moved there from `alcohol.js`).
  - 16 description fixes, Travel Fatigue ported, stale placeholders gone (F2, F3, F4).
  - Sunny kept hidden (F7).
  - Category audit of all 140 effects with 6 overrides (2.4, F13), in Creative Common 1.1.01, rebuilt.
  - F11 corrected: JEED already lists `FoodProperties` foods.
  - Tests EF-15 to EF-19.
  - F8: Passion Aloe Nectar marked for removal (passion fruit isn't in the game).
- 2026-10-22 (second bulk run): `jeed_providers.js` skips Xaero's map effects when the mod is not loaded (12
  `[NCH] jeedProvider failed` errors on every dedicated server boot); SQ-OM-00 and SQ-OM-16 then PASS on the scratch
  server. EF-15's JEI pages and EF-16 stay in game.
- 2026-10-23: F6 fixed (Buzzier Bees' luck mixes removed, the pack's kept) and F8 fixed (nectar and three more
  Atmospheric / Environmental items removed, soda out of the Slow Falling providers). EF-05 and EF-12 reworded, EF-20
  added. Not run in game.
- 2026-10-24: planned from the scratchpad: potion bundles in provider pages, Hostile Mobs and Weak Stomach providers (`ui/effects #9` to `#11`). No code changed.
- 2026-10-31: TODO `potions/effects #8, #9, #10, #11` built (2.5 to 2.8): HUD icon audit and `forceHudIcon`, effect
  remap / removal, compound effects text and Caffeinated's Phantom Bane, Jellie Wine set, copper poisoning. Tests EF-22
  to EF-30, scratch SQ-EFX-01 to -11.
- 2026-10-31: `forceHudIconItems` (Builder's Tea, Canned Pufferfish, Farmer's Respite, Immersive Weathering); Double Jump
  and Jump Boost together (`potions/effects #14`).
- 2026-11-01: `potions/effects #17` checked (4, One Haste effect): every Haste source already gives vanilla
  `minecraft:haste`; the open question is the duplicate Rustic and Miner's potion lines (MND-40). Nothing built.

## Owner notes (scratchpad 2026-11-07)

- Harmony effect: add to a lit or signal campfire, more sources (owner). Row `potions/effects #20`; Neapolitan's Harmony exists.
- Copper gear: ensure it is waxable, waxing prevents copper poisoning; warning tooltip on oxidized gear is `ui/tooltips #14`. Row `potions/effects #21`.
