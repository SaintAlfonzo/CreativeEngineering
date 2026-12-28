<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Shield damage matrix and anomaly pass (`gear/shields #4`, 2026-12-27)

What each shield tier blocks per damage source, checked against the tier tables. Rules and tests: [shields.md](../shields.md);
task: [gear_shields.md](../briefs/gear_shields.md) `shields #4`. Investigation only: nothing was built.

- Data: [shields_matrix.csv](shields_matrix.csv), 153 rows, 137 message ids. Per tier and per value set (`code` = ruled in
  B74, `shipped` = today's config): percent blocked, or why nothing is blocked, and the damage left of a typical hit.
- Recompute after a tag or config change: `python3 tools/shield_check.py --matrix
  feature_writeup/investigations_1.4.0/shields_matrix.csv --write`. The first 8 columns are hand-made input.
- Sources: the shield and tag code; tag files in the installed Creative Common 1.3.0 jar, identical to source; a bytecode
  scan of all 427 jars in `mods/` (nested jars too) for damage sources built or used; 459 `[damage-tags] seen` lines
  in the instance's logs.

## 1. Result

- The percentages apply as the tier tables say. The rules in front of them (armor piercing, no position, gates, effect
  ticks) decide more: of 153 rows, 33 are never blocked because they pierce armor, 28 because they have no
  position, 5 because they are effect ticks, 2 because they are void damage.
- One plain bug (choice 1), one missed effect (choice 2), four tags that contradict a sibling source (choices 3 to 6).
- B74 is larger than its percentages look, because less than 1 damage left counts as a full block: section 3.

## 2. Matrix at the ruled (code) values

Shield raised toward the source. `-` = not blocked at all.

| Class | Copper | Gold | Iron | Diamond | Netherite | Echo | Felsic | Dragon | Sources (all ids: CSV) |
|---|---|---|---|---|---|---|---|---|---|
| Physical, from an attacker or projectile | 40 | 50 | 60 | 70 | 80 | 90 | 95 | 100 | mob and player melee, arrows, tridents, owned fireballs, wither skulls, creepers, IE bullets and Old Guns fired by a player or mob, trains |
| Thorn ticks (gated) | - | - | - | 70 | 80 | 90 | 95 | 100 | cactus, berry bush, wither roots, beanstalk thorns, barbed pane |
| Magic | - | 30 | - | 25 | 50 | 60 | 75 | 100 | Instant Damage, splash potions, dragon breath cloud, evoker fangs, thorns, warden boom, Farseer, Botania relic |
| Fire | - | 30 | 25 | 50 | 100 | 50 | 75 | 100 | lava, Create fan fire, flarestack, Dragon's Breath rounds, foxhound bite |
| Burn ticks (gated) | - | - | - | - | 100 | 50 | 75 | 100 | burning, fire, campfires, magma, stoves (1 damage: a full block from netherite up) |
| Electric | 50 | 30 | - | - | - | 50 | 75 | 100 | lightning, IE and Create tesla coils, live wires, rows and pylons, zapper |
| Cold | - | 30 | - | - | - | 50 | 75 | 100 | powder snow (`#3` moves it to echo and up), icicles |
| Chemical | - | 30 | - | - | - | 50 | 75 | 100 | etching acid, Power Grid acid, Toxin |
| Listed effect ticks | - | - | - | - | - | - | - | - | Poison, Wither, Copper Poisoning, Phasing, the Alex's Mobs effects |
| Physical, armor-piercing | - | - | - | - | - | - | - | - | Create saw, drill and crushing wheels, railgun, AP rounds, reinforced arrows, falls, suffocation, drowning, hunger, body temperature |
| Physical, no position | - | - | - | - | - | - | - | - | TNT lit by redstone, end crystals, beds, falling blocks, anvils, turret bullets, IE sawmill and crusher, spikes, barbed and razor wire |
| Void | - | - | - | - | - | - | - | - | void, `/kill`, drone overload |

By design, not anomalies: magic and elemental hits are blocked although most pierce armor (`ShieldGroup.honorsArmorBypass`
is false for them), and saws, drills and AP rounds ignore even the dragon shield (vanilla's rule, shields.md 4).

## 3. Size of the B74 change (shipped -> code)

| | Copper | Gold | Iron | Diamond | Netherite | Echo | Felsic | Dragon |
|---|---|---|---|---|---|---|---|---|
| Physical % | 20 -> 40 | 30 -> 50 | 40 -> 60 | 50 -> 70 | 60 -> 80 | 70 -> 90 | 80 -> 95 | 100 |
| Hits under this are blocked fully | 1.25 -> 1.67 | 1.43 -> 2 | 1.67 -> 2.5 | 2 -> 3.33 | 2.5 -> 5 | 3.33 -> 10 | 5 -> 20 | all |
| Hits under this do not push you | 1.25 -> 1.67 | 2.9 -> 4 | 5 -> 7.5 | 8 -> 13.3 | 12.5 -> 25 | 20 -> 60 | 35 -> 140 | all |
| Zombie (3), damage left | 2.4 -> 1.8 | 2.1 -> 1.5 | 1.8 -> 1.2 | 1.5 -> 0 | 1.2 -> 0 | 0 | 0 | 0 |
| Ghast fireball, 6 | 4.8 -> 3.6 | 4.2 -> 3 | 3.6 -> 2.4 | 3 -> 1.8 | 2.4 -> 1.2 | 1.8 -> 0 | 1.2 -> 0 | 0 |
| IE Casull round, 10 | 8 -> 6 | 7 -> 5 | 6 -> 4 | 5 -> 3 | 4 -> 2 | 3 -> 1 | 2 -> 0 | 0 |
| Vindicator (13) | 10.4 -> 7.8 | 9.1 -> 6.5 | 7.8 -> 5.2 | 6.5 -> 3.9 | 5.2 -> 2.6 | 3.9 -> 1.3 | 2.6 -> 0 | 0 |
| Warden melee (30) | 24 -> 18 | 21 -> 15 | 18 -> 12 | 15 -> 9 | 12 -> 6 | 9 -> 3 | 6 -> 1.5 | 0 |

Damage before armor. Elemental and magic values are the same in code and config, so B74 changes nothing there. Wear does
not change (it uses the incoming damage).

The B74 edit is 7 numbers in each of `config/creativeequipment-common.toml` (the `physical` line under each tier's
`reduction`: lines 767, 843, 919, 995, 1071, 1147, 1297) and `configs_edited/root_config/creativeequipment-common.toml`
(identical today), plus the note "the shipped toml has 20% -> 80%" in `ShieldTier.java` lines 43 to 44 and shields.md 2.1.

## 4. Anomalies and choices

Each choice stands alone. "Adds" is the work for the 1.4.0 build.

**1. Fire charges from a dispenser go through every shield, dragon too (bug).**
- An ownerless fireball uses the id `onFire` with the fire and projectile flags, and no armor bypass (vanilla
  `DamageSource.fireball`). [armor_piercing.json](../../development/creativeCommon/src/main/resources/data/creativecommon/damage_tags/armor_piercing.json)
  line 5 lists `onFire` for burning, so the fireball gets the tag too, and `ShieldBlocking.java` line 75 refuses it. A
  vanilla shield blocks it. The burning ticks do not need the line: their live flag gives the tag.
- a) Remove `onFire` from `armor_piercing.json` (**recommended**): 40 to 100 percent like an owned fireball. Adds: one line.
- b) Keep.

**2. Toxin ticks are fully blocked by gold, echo, felsic and dragon; Poison never is.**
- `creativecommon.toxin` is in `chemical.json`, deals 1 (`ToxinEffect.java`), and the effect is missing from
  `unblockableEffectTicks` (`ShieldConfig.java` lines 49 to 51, config line 709). Gold's 30 percent becomes a full block by
  rounding, from any side. Poison, Wither and Copper Poisoning are on the list.
- a) Add `creativecommon:toxin` to the list, in code and config (**recommended**). Adds: one entry in 3 files, a line in
  `ShieldConfigTest`.
- b) Keep: gold and echo up protect from Toxin.

**3. The dragon-breathing fan ignores every shield; the Ender Dragon's own breath is blocked as magic.**
- The dragon's cloud hits with `indirectMagic` (seen in a log: area effect cloud, 6.0): 30 / 25 / 50 / 60 / 75 / 100 percent.
  The fans (ours and Dreams & Desires) use `dragonBreath`, armor-piercing, in no category tag, 4 damage: never blocked.
- a) Add `dragonBreath` to `magic.json` (**recommended**). Side effect: Magic Resistance also reduces it, as it reads the same
  tag (`MagicResistanceEffect.java` line 56). Adds: one line.
- b) Keep.

**4. A raised shield softens landing on an icicle, not landing on dripstone.**
- `icicle` is the landing damage of Immersive Weathering's icicle (fall flag, up to 6 in logs). It is in `cold.json`, so gold
  takes 30, echo 50, felsic 75, dragon 100 percent off a fall. `stalagmite`, the same act, is never blocked.
  `fallingIcicle` has the same split against `fallingStalactite`.
- a) Remove both from `cold.json`; they stay in `piercing` (**recommended**): never blocked, like dripstone. Only shields read
  the cold tag. Adds: two lines and the tag's description.
- b) Remove `icicle` only. c) Keep.

**5. Barbed panes are blocked from diamond up; the other spikes never are.**
- `barb` and cactus are in `contact_tick.json`, which needs no position. `barbed_wire` (2), `ieRazorWire` (0.5 to 1.5),
  `supplementaries.bamboo_spikes` (1.5 or 3) and the Upgrade Aquatic guardian spines (2 or 3) have no position and no gate,
  so no tier blocks them.
- a) Add these five ids to `contact_tick.json` (**recommended**): not blocked below diamond, a full block from diamond up at the
  ruled values. The spines also go in `piercing.json`. Adds: about 7 lines; SH test for one of them.
- b) Keep.

**6. A bite or bullet that also burns skips the physical values.**
- Quark's foxhound (`mob` + fire), PneumaticCraft incendiary minigun ammo (`player` + fire) and IE's Dragon's Breath round count
  as fire: copper 0, iron 25, diamond 50 percent, against 40, 60, 70 for a wolf or a Casull round. Fireballs are already
  physical. `ShieldCategory.java` puts ELEMENTAL (line 40) before MELEE (line 41).
- a) Put MELEE above ELEMENTAL and add `ieRevolver_dragonsbreath` to `projectile.json` (**recommended**). Netherite drops from 100
  to 80 on these. The burning afterwards stays a burn tick. Adds: a two-line swap, one tag line, a Creative Equipment build.
- b) Keep.

**7. Upgrading a shield can lower a value.**

| Step | Loses |
|---|---|
| netherite -> echo -> felsic | fire 100 -> 50 -> 75 (lava 4: 0 -> 2 -> 1 damage) |
| gold -> diamond | magic 30 -> 25; cold, electric, chemical 30 -> 0 |
| gold -> netherite | cold, electric, chemical 30 -> 0 |
| copper -> gold / iron / diamond / netherite | electric 50 -> 30 / 0 / 0 / 0 |

- a) Give echo and felsic fire 100, the rest unchanged: breakdown `{100,50,50,50}` and `{100,75,75,75}`; keep gold and copper as
  they are (gold is the "magic metal" by design, per the brief) (**recommended**: only netherite -> echo reads as a mistake).
  Adds: 2 lines in `ShieldTier.java`, 8 config numbers in each config copy; tooltips follow.
- b) Keep all. c) Make every element rise with the tier (new values needed).

**8. With B74, echo and felsic act like dragon in most fights.**
- `ShieldBlockHandler.java` line 73 turns less than 1 left into a full block. At 90 percent that covers every hit under 10, at 95
  percent every hit under 20 (section 3), so a vindicator does nothing to felsic. The tooltip says 95.
- a) Keep (**recommended**): the top tiers are strong on purpose, and dragon keeps its effects and the hits of 20 and up.
- b) Round down only for hits of 2 or less, so ticks stay fully blocked and bigger hits follow the percentage: zombie on
  diamond 0.9, vindicator on felsic 0.65. Adds: one Java condition, SH-12 text.

**9. Dragon "Physical: 100%" does not stop redstone TNT, falling blocks, anvils or turret bullets.**
- These sources have no position, and physical facing is `REQUIRED` (vanilla's rule; `ShieldBlocking.java` lines 86 to 88).
  Player-lit TNT is blocked by facing the player who lit it, not the TNT: the source carries only that position.
- a) Keep vanilla's rule and add the TNT and turret cases to shields.md "Known limits" (**recommended**). Adds: docs.
- b) Set `[shields.facing] physical = "IF_POSITIONED"`: every non-piercing source without a position is blocked from any side,
  spikes included (this replaces choice 5 without the diamond gate).
- c) The same for explosions only. Adds: a facing override in Java.

**10. Lava eats shields at 100 durability a second.**
- Lava calls `hurt` every game tick; the shield check runs before the hurt cooldown, so each tick wears 1 + 4 = 5, not once per
  half second. Iron breaks in 3.4 s to save 25 percent, netherite in 20 s, dragon in 34 s. SH-11 expects "about 5 per lava tick".
- a) No wear for a hit without a position that the hurt cooldown would swallow (**recommended**): about 10 a second, netherite
  about 200 s. Adds: one condition in `ShieldBlockHandler.wear`, SH-11 text.
- b) Keep: lava is meant to be costly.

**11. Tag housekeeping, no change to any shield number.**
- In no tag, right result today: `matter_cannon`, `oldguns.firearm`, `oldguns.artillery` (firearm), `spinning_rotor` (blunt), the
  Biomancy spike and bite ids (piercing), `biomancy.bleed`, `biomancy.corrosive_acid`, `infection` and
  `brewinandchewin.cardiacArrest` (effects), the three `creativeatmosphere.*` ids (environmental).
- Tagged, but the mod (MineColonies) is gone: `slap`, `spear`, `Console`, `despawn`, `nether`, `Stuck-damage`, `Default`.
- a) Tag the first two groups as in brackets (firearm, blunt, piercing, environmental), leave the effect ids out, drop the
  MineColonies ids (**recommended**, low value). Adds: about 20 lines.
- b) Keep.
- Either way: never put heatstroke in `fire`, hypothermia in `cold` or the Biomancy acid in `chemical`. Body temperature and those
  effect ticks would become blockable.

Accepting every recommendation adds: lines in 6 tag files (more with choice 11), the Toxin entry and the echo and felsic
breakdowns in code and both config copies, small Java edits in `ShieldCategory`, `ShieldConfig`, `ShieldTier` and
`ShieldBlockHandler`, and one Creative Common and one Creative Equipment jar. No choice needs a new config key or item.

## 5. Notes for the build

- `gear/shields #3`: the freeze gate matches the id `freeze`, which the Dreams & Desires freezing fan (8 damage) and
  PneumaticCraft's cold heat sink also use. Below echo they pass too; today only gold reduces them there.
- Cold Sweat's own `cold_sweat:hot` would be blocked as fire, but its damage is 0 in `config/coldsweat/main.toml`.
- Iron and copper block no thorns damage (magic 0), where vanilla's shield blocks it. It is 1 to 4 damage and rarely meets a raised
  shield; left alone.
- Out of date: the brief names `config/creativeengineering-common.toml` (now `creativeequipment-common.toml`) and the
  `creativeengineering` tag folder (now `creativecommon`); [damage_types_findings.md](../../damage_types_findings.md) lacks the
  Biomancy, Old Guns, AE2, Power Grid, It Takes a Pillage, Upgrade Aquatic and Creative Atmosphere sources (all in the CSV).

## 6. Tool change

[tools/shield_check.py](../../tools/shield_check.py) still read the tags from the folder they left when the tags moved to
`creativecommon`, so its section 4 reported 0 ids without an error.

- It now reads every `damage_tags` folder of our mods, other namespaces included, and reports a problem when a category tag is
  missing. Section 4 shows 52 ids, one shared (`fireball`).
- New: `--matrix FILE` prints the table, `--write` saves it. Without these options the output has the same sections, and
  `tools/test_shields.sh` passes (32 checks).

## 7. Not verified

- Nothing was played or run on a server. The matrix is the code's logic redone in Python, not the mod's own classes.
- Choice 1 is read from vanilla bytecode and our tag code; no log shows an ownerless fireball.
- Choice 10's rates are computed, not measured.
- Mob damage in section 3 (zombie, vindicator, warden) is vanilla's Normal value from memory; other hits are from jar code, a
  config or a log. A blank `hit` in the CSV means no amount was looked up.
- `position` and `flags` were read per source class. Mods that build sources through a shared helper (Collective, PuzzlesLib)
  cannot be tied to an id, so a source could be missing.
- `ieAcid`, `cannon_damage_type` and `overloaded_machine` have no caller that was found; they may never occur.

## 8. Where each damage type goes (OB5, owner 2026-12-27: "sort the damage types")

State after build plan B74, B87 to B91, the sorting below and the owner's second answer (2026-12-27): "fireballs are half fire half
physical as well. gold should block 50 fire, diamond blocks 65. machines count as physical. biomancy spikes is physical, biomany
acid is acid." Percent blocked by a raised shield; a hit that leaves less than 1
is blocked in full (B91).

| Shield group | Damage | Copper | Gold | Iron | Diamond | Netherite | Echo | Felsic | Dragon |
|---|---|---|---|---|---|---|---|---|---|
| Physical, facing it | melee, arrows and thrown items, bullets, explosions, turret bullets, machines, Biomancy spikes and chest bite; falling blocks looking up; landing on dripstone or an icicle looking down | 40 | 50 | 60 | 70 | 80 | 90 | 95 | 100 |
| Spikes and thorny plants, any side | cactus, berry bush, wither roots, beanstalk, barbed pane, barbed wire, razor wire, bamboo spikes, guardian spines | 0 | 0 | 0 | 70 | 80 | 90 | 95 | 100 |
| Fire | flame and fire fan hits | 0 | 50 | 25 | 65 | 100 | 100 | 100 | 100 |
| Burning ticks | on fire, in fire, magma, stoves | 0 | 0 | 0 | 0 | 100 | 100 | 100 | 100 |
| Half fire, half physical | fireballs, foxhound bite, incendiary minigun, Dragon's Breath round | 20 | 50 | 42.5 | 67.5 | 90 | 95 | 97.5 | 100 |
| Magic | potions, thorns, sonic boom, dragon breath and its fan, life drain, relics | 0 | 30 | 0 | 25 | 50 | 60 | 75 | 100 |
| Electric | lightning, Tesla coil, live wires, taser | 50 | 30 | 0 | 0 | 0 | 50 | 75 | 100 |
| Cold | powder snow and freezing hits (`gear/shields #3`: from echo up only) | 0 | 0 | 0 | 0 | 0 | 50 | 75 | 100 |
| Chemical | acid, Biomancy acid included | 0 | 30 | 0 | 0 | 0 | 50 | 75 | 100 |
| Never blocked | lava; Poison, Wither, Toxin and Copper Poisoning ticks; ordinary falls, drowning, suffocation, hunger, void | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |

The half and half row is the average of the fire and physical rows (agent reading of B88).

Agent readings of the second answer, not the owner's words:

- Machines and Biomancy spikes carry no position today, so nothing blocks them. They are blocked by facing the block that hits;
  where the code cannot tell which block that is, from any side. Falling onto Biomancy spikes follows the look-down rule (B89).
- Machines are the ids of `cutting` plus the machine ids of `blunt` (crushers, roller, train, rotor), not the whole `machinery`
  tag: that one also holds `fall`, `flyIntoWall`, `cramming` and the anvil. The armor-piercing flag stays, so armor is unchanged.
- The Biomancy acid shot is acid instead of physical, so copper, iron, diamond and netherite stop blocking it. The lingering
  Corrosive ticks stay unblocked, like Toxin.

Where each id goes:

| Damage id | From | Goes to tag | On a shield |
|---|---|---|---|
| `matter_cannon` | AE2 matter cannon | firearm | physical, facing it |
| `oldguns.firearm`, `oldguns.artillery` | Old Guns bullets, cannon and rockets | firearm | physical, facing it |
| `spinning_rotor` | Power Grid generator rotor | blunt | physical |
| `biomancy.primordial_spikes`, `biomancy.chest_bite`, `biomancy.spike_fall_on`, `biomancy.spike_impale` | Biomancy spikes and chest bite | piercing | physical |
| `biomancy.corrosive_acid_projectile` | Biomancy acid shot | chemical | acid |
| `creativeatmosphere.hypothermia`, `.heatstroke`, `.spicy_burn` | body temperature, spicy food | environmental | never blocked |
| `infection`, `biomancy.bleed`, `biomancy.corrosive_acid`, `brewinandchewin.cardiacArrest` | effect ticks | none, on purpose | never blocked; a tag would make some of them blockable |
| `slap`, `spear`, `Console`, `despawn`, `nether`, `Stuck-damage`, `Default` | MineColonies, not in the pack | removed | nothing uses them; check `spear` against the other jars first |

Mob hits without a tag of their own (skirmisher, legioner, clay golem, archer, jellyfish) and the Biomancy tooth shot need
none: their live flags already make them melee or projectile.
