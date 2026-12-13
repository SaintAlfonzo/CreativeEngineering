<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Shocked, electrified blocks and Faraday gear

Test prefix **ELB-**. Work and status: TODO `effects #29` to `#31`, `electrified-blocks #1` to `#11`. Owner rulings (R
numbers): [plan_shocked_electrified.md](old_plans_need_execute/plan_shocked_electrified.md). Open questions:
[plan_shocked_electrified_decisions.md](plan_shocked_electrified_decisions.md) (advanced mode:
[plan_energy_advanced_decisions.md](plan_energy_advanced_decisions.md)). Player page:
[shock_faraday.md](shock_faraday.md).

## 1. Where things are

| Part | Jar | Code | Config |
|---|---|---|---|
| Shocked effect, its sources, contact, random item use | Creative Common | `effect/Shocked*`, `effect/ShockRules`, `client/ShockedClient` | `creativecommon-common.toml` `[shocked]`; zoom in the client config |
| Push of Immersive Engineering and Power Grid wires, full Faraday set | Creative Compat | `mixin/IeWirePushMixin`, `PowerGridWirePushMixin`, `IeFaradaySetMixin` | |
| Rows, pylons, insulated blocks, WTHIT lines | Creative Engineering | `electrified/` | `creativeengineering-electrified.toml` |
| Faraday Gloves, worn model, armor stats | Creative Equipment | `faraday/`, `func/tune_armor.js` | `creativeequipment-common.toml` `[faraday_glove]`, `[armor_enchantability]` |
| Conducting blocks and the metal items insulated blocks are made from | pack scripts | `kubejs/data/creativeengineering/kubejs/tags/conductive_tags.js` | |
| Recipes | pack scripts | `engineering/electrified.js`, `equipment/faraday.js` | |

Create Crafts & Additions' own effect is remapped to Creative Common's, so the Tesla coil needs no code here.

## 2. How rows work

- A row is stored when the hammer hits a connector (`RowData`, saved per dimension) and removed when one of its blocks is
  broken. Opening a door only changes the circuit state.
- The connector blocks stay in the world. Embedding is logical, plus a look (built 2026-12-09, R73, R79): the connector
  is drawn sunk into the end block the way Immersive Engineering's Feedthrough draws its connector (`Embeds`,
  client `EmbedClient`, Creative Compat/Engineering `EnergyConnectorOffsetMixin`), and the wire end follows it. Rows of
  every shape (fence, bars, door, trapdoor, gate) get it. The look is rebuilt from the saved rows on relog and restart.
- Damage scales with what the sources hold (R58, R71): `damage` = 16, 40, 120 at LV, MV, HV when they hold the wire's
  full transfer rate, less for less energy. A shock drains what the sources hold, as Immersive Engineering's live wires
  do (R86, R95); the old `energyPerShock` key is removed. Wires, rows and pylons push by damage / 10, up to 12, as
  Immersive Engineering's wires do (R88, R95; `IeWirePushMixin`, `PowerGridWirePushMixin`, `Rows`). Advanced-mode drain
  and push strength are undetermined and pinned to the advanced build.
- Burn-out (R106): LV, MV and HV wire and row shocks never count toward the transfer on the wires to the source, so
  they never burn a wire out, unless the discharge drains the source to 0 (`WirePower.drain`, `ShockRules.burnsWires`).
- Conductivity (R77, R78): silver, copper, gold, aluminum, electrum, rose gold, brass and zinc 1.0, the other metals
  0.5 (`conductivity` list, `metal=value`); longest row = conductivity x `maxLength` (32), so 32 or 16 blocks.
- Holding the attack button on a live block keeps shocking, and the mining swing freezes halfway until the button is
  released (R74, R87, client).
- Hammering the connector end of a row that ends at a pylon frees the row; the pylon skips it until that connector is
  hammered again (R80, replaces R76's pylon-end rule). `RowRules` decides.
- Power is read at the end of the level tick. Immersive Engineering moves energy at the start of it, so its sources have
  refilled by then, as they have for its live wires.
- A pylon looks for rows on its open faces every 2 seconds. A pylon is placed upward or sideways (R69), carries power
  `pylonLength` blocks (default 8, up to 64, R81) and is lossless inside itself; a longer pillar starts a new pylon.
  The recipe makes 1 pylon (R60). A rubber-covered face shows the pylon side recolored in rubber (R68, one texture for
  all tiers). HV pylons cannot be insulated (R120, `electrified-blocks #16`): rubber does nothing on them, their tooltip
  says "Cannot be insulated with rubber", and an axe still scrapes off rubber already there.
- What counts as touching a row or pylon (R93, R97): mining it, using it (when that part of the row is live; the top
  needs both ends feeding it), placing a block against it (refused, the player shocked just before) and a fishing rod
  line. Aiming a bow or trident does not. A body against a live side is shocked and pushed, never held.
- Live holds (R70, R83, R87 to R96; `electrified-blocks #8`, Creative Common `effect/WireHold`, numbers in
  `ShockRules`): a mob or player that touches a live Immersive Engineering or Power Grid wire, on the ground or in the
  air, may be held in place, with a chance per contact (`[shocked] wireHoldChance` 0.1, 0.25, 0.5 for LV, MV, HV).
  Swinging, using or placing any item that is not in the tag `creativeengineering:insulated`, in either hand, at a live
  row or pylon block rolls the same chance (R89, R96); empty hands only shock. Gloves or a Faraday or Dragon Loot
  chestplate make mining and using safe, as before.
  - Faraday boots stop a hold at LV, boots and leggings up to MV, the full set at HV (R83).
  - A hold ends when the player jumps or crouches, in the air too, or switches items while Shocked is below level II
    (switching is blocked from II): they are thrown from the source with the throw built up so far, from
    `wireHoldThrowBase` 0.4 up to `wireHoldThrowMax` 2.0, reaching the maximum after `wireHoldMaxSeconds` 4 (R91). At HV
    jumping and crouching stop working: the hold runs to the maximum (R94). A throw lifts about a jump at LV, a Jump Boost
    I jump at MV, a Jump Boost II jump at HV (R96).
  - Mobs are held too, never break free, and are thrown at the maximum after 4 s (R92).
  - A hold ends without a throw when the source goes dead or the holder is moved away or dies.
- Shock immunity (R85; `effects #29`): only a hold that reaches its maximum throw gives it: the holder is thrown at the
  maximum and then, for `[shocked] immunitySeconds` (3), immune: no Shocked, no electric damage, no push, no hold, and
  Shocked ends when it starts. There is no immunity from long unbroken Shocked. Bosses are not exempt.
- Lines (R98 to R101, R103, R105, R108, R114 to R117; `electrified-blocks #8`, Creative Common `effect/LineShocks`,
  `LineRules`): a player's line touching live power. Kinds: a fishing rod or feather on a stick, a crossbow bolt with
  Allurement's Reeling, Alex's Mobs' squid grapple and vine lasso (before and after it ties a mob), and a lead a player
  holds.
  - Rod, feather, bolt and lasso before tying: at LV the line sticks to the power line and always holds the player
    (R115), with a zap each second; when the hold time is up the line breaks instead of a throw. At MV and HV
    the line breaks at once with an MV shock, no hold, no throw. Line zaps and MV shocks deal the touched source's damage
    scaled by what it holds; a slight shock is Shocked I for 1 s with no damage (R114).
  - A broken line costs the rod or crossbow 20 % of its durability. Jumping or crouching snaps the line and costs it
    too (R116); switching items is free and stops the shocks; a Faraday-protected LV hold leaves the hook stuck on the
    wire with no hold and no zap, and reeling in frees it at no cost (R117).
  - Squid grapple: the line is cut and the player zapped. Lead and tied lasso: burn out at LV (breaks, drops the item,
    slight shock to both ends) and are destroyed at MV and above (MV shock for the holder, slight for the mob).
  - Collisions: lines are straight segments (no sag) checked every 4 ticks, staggered by the end's id; power line sag is
    respected. A hook or bolt whose line crosses a live power line is pulled onto it, visibly stuck. Early outs: a line
    is checked only while an end is in a 16 x 16 x 16 section that may hold live power (then the whole line is tested);
    a lead only while a player holds it and an end moved a block; the rest only while a player uses the item; a squid
    grapple is tracked only when its launch has live power within 2 chunks. Without a source nothing is tracked.
  - A death from a line shock reads a message from the electric pool below; a fishing rod's or feather on a
    stick's also "went fishing for volts" (R108, R119, R123).
- Death messages (R107, R108, R112, R119; `electrified-blocks #10`, `#11`, `#14`, `ShockDeaths`): a death from any
  electric damage (damage tag `creativecommon:electric`: rows, pylons, Immersive Engineering, Create Crafts and
  Additions, Power Grid, SecurityCraft, lines) reads one message picked at random: "was electrocuted", "discovered the
  dangers of electricity", "completed the circuit", "acted as a conductor", "measured their electrical resistance";
  fishing-rod line deaths also draw "went fishing for volts". Each has a "while fighting" form. Lightning keeps
  vanilla's "was struck by lightning" (build default 2026-12-11). A death that can be blamed on a real shock (a row,
  wire, line or other source, a push, a hold or throw) while held, up to 5 s after it, or while still Shocked from it,
  reads "was shocked off a ledge" for a fall, and the same pattern for the void, lava, fire, drowning, spikes, a wall,
  flying into a wall and freezing. Shocked from a potion or `/effect` alone gives the generic message (owner,
  2026-12-11).
- Open hinged blocks (R102, R104): a row bakes a model of its makeup when it is created and on any block update in it.
  At an open door or trapdoor the row splits: the hinge side stays live, the far side is cut; a door can be part of two
  rows and updates both when toggled. A fence gate parallel to the row is part of it; a gate across it stops the row from
  forming. A fence gate or a center-folding door shocks only when both sides are live (`RowRules`).
- Insulated tag (R89, R109, R110, R111, R113): `creativeengineering:insulated` holds the six insulated block items,
  rubber and the Faraday glove, the materials in `kubejs/generation_scripts/electrified/insulated_materials.csv`
  (rubber, ersatz leather, plastic, glass and ceramics, slag glass, insulating glass, duroplast, hempcrete, nether
  bricks; not glass bottles, clay bricks, hemp fabric, fiber or insulated wire coils), what the recipe scan found crafted
  from them (`insulated_scan.csv`, written by `tools/gen_insulated_scan.py`, rerun after a mod or recipe change) and the
  `insulated_overrides.csv` (add or remove; a remove wins over the scan). Built in `conductive_tags.js`.
- Dragon armor (R110): Dragon Loot armor counts as Faraday armor: the full set blocks every electric source, boots and
  leggings stop holds as above, and the plain and upgraded chestplates give the glove effect (safe mining and using).
- Knockback of a wire, row side or pylon follows the change of position over the last ticks, not the look direction
  (R75; `effects #30`).
- One full block between two connectors stays Immersive Engineering's Feedthrough.

`tools/test_shocked.sh` and `tools/test_electrified.sh` check the rules without the game.

## 3. Tests

- [ ] **ELB-01 Levels:** `/effect give @s creativecommon:shocked 10 0`, then 1, then 2 -> I: no walking or crouching; II: also no looking or item switching; III: also no item use, and an open inventory closes. The zoom grows with each level. Jumping and chat work.
- [ ] **ELB-02 Sources:** get hit by lightning, by a revolver with Amplifier Electron Tubes, and touch LV, MV and HV wires -> Shocked III for 5 s, II for 3 s, and I, II and III for 2 s.
- [ ] **ELB-03 Tesla coil:** stand next to an active coil -> Shocked from Creative Common; JEI and JEED list one Shocked effect.
- [ ] **ELB-04 Mobs:** give a zombie Shocked I, II and III -> no walking; also no head turning; also no attacking.
- [ ] **ELB-05 Contact:** touch a zombie that has Shocked III -> a small push and Shocked II for 2 s.
- [ ] **ELB-06 Random use:** set `useItemsWhenShocked = true`, get shocked with an axe in hand next to a log -> the log can be stripped, no block is broken or placed.
- [ ] **ELB-07 Row:** 5 copper blocks between two LV connectors, one wired to a source, hammer on a connector -> "Row electrified"; WTHIT shows LV, live, conductivity 1.0 and 32 blocks; touching a side gives sparks, damage and a push.
- [ ] **ELB-08 Top:** wire the second connector too -> standing on the row gives Shocked I.
- [ ] **ELB-09 Circuit and doors:** put a copper door in the row and open it -> the hinge side stays live and the far side is cut (WTHIT per block); a trapdoor the same; closing it makes the whole row live again. A door that belongs to two rows cuts both when opened.
- [ ] **ELB-10 Limits:** a row with one iron block among copper, and a 17-block iron row -> neither is electrified.
- [ ] **ELB-11 Taking apart:** break a row block; on a new row use the hammer on a connector -> the row is no longer electrified, and both connectors stay.
- [ ] **ELB-12 Pylon:** stack 9 LV pylons, with a powered LV connector on top -> a gap shows under the ninth, which is a pylon of its own.
- [ ] **ELB-13 Pylon rows and taps:** a copper row from a powered pylon to another connector, and a wired connector on the pylon's side -> the row is live, the side connector delivers energy.
- [ ] **ELB-14 Pylon rubber:** use rubber on a live face, touch it, then use an axe on it -> no shock; the axe drops the rubber. Breaking a covered pylon drops it too.
- [ ] **ELB-15 Insulated blocks:** craft all six shapes from metal ones plus rubber, and put one in a live row -> the models look right, the row is cut, nothing crafts them back.
- [ ] **ELB-16 Gloves:** wear Faraday Gloves and mine a live block, then walk into it -> mining is safe, walking into it shocks. Gloves show on both arms in third and first person.
- [ ] **ELB-17 Armor:** craft the four pieces, wear only the chestplate, then the full set -> recipes as in shock_faraday.md; the chestplate shows gloves and makes mining safe; the full set blocks every shock. Armor 2, 6, 5 and 2.
- [ ] **ELB-18 Recycling:** smelt the gloves and each armor piece -> 1 aluminum ingot each.
- [ ] **ELB-19 Immunity:** with `wireHoldChance` 1.0 touch a live LV wire and stay held for 4 s -> you are thrown at the maximum, Shocked ends, and for 3 s the wire does no damage, no push, no new Shocked and no hold; afterwards it shocks again. Standing in a wire for 5 s without being held, lightning, a Tesla coil and a shocked mob give no immunity. A held zombie is thrown at the maximum after 4 s and then immune too. A boss is not exempt.
- [ ] **ELB-20 Wire hold:** with `wireHoldChance` 1.0 (then back to default) walk into a live IE LV wire on the ground, then touch one in the air -> held in place both times; jumping or crouching throws you from the wire, farther after a longer hold, and lifts about a jump; switching items breaks it at Shocked I but not at II (the hold then runs to its end). MV (Jump Boost I lift) holds the same; at HV jumping and crouching do nothing and the hold runs to the maximum throw (Jump Boost II lift). Power Grid wires hold too. Rows and pylon sides never hold a body.
- [ ] **ELB-21 Faraday pieces vs hold:** with chance 1.0, wear boots only -> no hold at LV, held at MV; boots and leggings -> no hold at LV or MV, held at HV; the full set -> never held (and no shock at all).
- [ ] **ELB-22 Knockback by approach:** touch a live side face walking in, backing in and sprinting past while looking elsewhere -> you are pushed back along the way you came, not along your look direction.
- [ ] **ELB-23 Weak source and push:** feed an LV row from a nearly empty source (a single small battery or a generator turned off) and touch it, then from a full source -> the weak one deals less damage and drains what it holds; the full one deals up to 16 (MV 40, HV 120). The push is damage / 10 (up to 12) as an IE wire's, for wires, rows and pylons alike. No energy-per-shock setting exists.
- [ ] **ELB-24 Sideways pylons:** place an LV pylon on its side and powered from one end -> it carries power 8 blocks, a gap shows after the eighth, no loss along it (WTHIT value equal at both ends); with `pylonLength` 64 a 64-block pillar is one pylon; rubber on a side face and a tap connector on a side work as on a vertical one. A copper row from a sideways pylon is live. The crafted recipe gives 1 pylon.
- [ ] **ELB-25 Rubber faces:** put rubber on a pylon face -> that whole side shows rubber colored for every tier; axe scrapes it off and drops the rubber.
- [ ] **ELB-26 Embed look:** a copper fence, bars, door, trapdoor and gate end each between two connectors, hammered -> the connectors look sunk into the end blocks like the Feedthrough, wires end at them; the same after relog and after a full restart.
- [ ] **ELB-27 Swing freeze:** hold the attack button on a live block -> shocking continues and the swing freezes halfway; release -> the swing resumes.
- [ ] **ELB-28 Hammer frees a pylon row:** a row from a powered pylon to a connector, hammer the connector end -> "row freed", the pylon no longer feeds it and the row is dead; hammer the connector again -> live again.
- [ ] **ELB-29 Conductivity in WTHIT:** look at a live row of copper, zinc, brass, iron and steel -> conductivity 1.0 for copper, zinc and brass (32 blocks) and 0.5 for iron and steel (16 blocks).
- [ ] **ELB-30 Item hold:** with chance 1.0, swing an iron sword at a live row side, in the air too, with the sword in the off hand, and place a block against the row -> held each time (the placement is refused, you are shocked just before); aiming a bow at the row does nothing. The same with a rubber item, an insulated block or a Dragon Loot item in hand -> shocked but not held. Empty hands only shock. Faraday boots, leggings and full set stop it as in ELB-21; gloves or a Faraday or Dragon Loot chestplate make mining and using safe.
- [ ] **ELB-31 Rod line LV:** cast a fishing rod and a feather on a stick so the line crosses a live LV wire, then a live LV row -> the hook is pulled onto the wire and sticks; you are held and zapped once a second and cannot walk off; after 4 s the line breaks and the rod loses 20 % durability. Jump or crouch -> the line snaps with the same cost; switch items -> it breaks free and the shocks stop with no durability loss.
- [ ] **ELB-32 Rod line MV and HV:** the same line across a live MV wire, then HV -> the line breaks at once, an MV shock, no hold, no throw, 20 % durability.
- [ ] **ELB-33 Lead:** hold a lead to a mob and run the lead across a live LV wire -> the lead burns out, drops its item and both of you get a slight shock (Shocked I for 1 s, no damage); across MV or HV -> the lead is destroyed (no drop), you get an MV shock, the mob a slight one. A lead held by a fence knot is not checked.
- [ ] **ELB-34 Vine lasso:** throw the lasso (Alex's Mobs) across a live LV wire before it ties anything -> rod rules (ELB-31). Tie a mob, then cross the wire with the line -> lead rules (ELB-33), the lasso takes durability.
- [ ] **ELB-35 Squid grapple:** fire the grapple so its line crosses a live wire -> the line is cut and you are zapped; no early checks when no live power is within 2 chunks of the launch.
- [ ] **ELB-36 Reeling bolt:** shoot a crossbow with Reeling so the bolt's line crosses a live LV wire -> the bolt sticks to it and the shooter is held; the crossbow takes the 20 % durability when the line breaks. MV and HV break it at once.
- [ ] **ELB-37 Faraday and lines:** repeat ELB-31 in Faraday boots -> the hook stays stuck on the LV wire with no hold and no zap; reeling in frees it at no durability cost. The full set gives no shock at all.
- [ ] **ELB-38 Switching free:** in every line test hold the line, then switch hotbar items -> the line breaks (or frees) with no durability loss and the shocks stop; at Shocked II or III switching is blocked and the hold runs on.
- [ ] **ELB-39 Line damage (R114):** touch a live LV, MV and HV source through a line with a full and then a nearly empty source -> zaps and the MV shock scale with the energy it holds; a slight shock is Shocked I for 1 s and no damage.
- [ ] **ELB-40 Doors, trapdoors and gates in a row:** a copper row with a door open on its hinge side, closed, and a double-width case (a center-folding door or fence gate open) -> hinge side live and far side cut when open; the center-folding door and the fence gate shock only when both sides are live. A fence gate across the row stops it from forming (hammering says so); a gate parallel to it is part of the row.
- [ ] **ELB-41 Insulated items:** with chance 1.0 swing rubber, glass, terracotta, a nether brick, plastic, duroplast and a Dragon Loot sword at a live row -> never held; clay brick, a glass bottle, hemp fabric and an insulated wire coil -> held. A new modded item crafted from rubber is insulated after the tag is rebuilt; an entry in `insulated_overrides.csv` with `remove` takes an item out, `add` puts one in.
- [ ] **ELB-42 Dragon armor:** wear the full Dragon Loot set (plain, then upgraded chestplate) -> no shock from any source; boots and leggings alone stop holds at LV and MV; only the chestplate -> mining and using a live block is safe, walking into it shocks.
- [ ] **ELB-43 Death messages:** die several times on a live row, a pylon and an IE wire -> each death reads one of "was electrocuted", "discovered the dangers of electricity", "completed the circuit", "acted as a conductor", "measured their electrical resistance" (and "... while fighting <name>" with a mob nearby), varying between deaths; die from lightning -> "was struck by lightning". Fall to death within 5 s of a row shock, or while still Shocked from it -> "was shocked off a ledge"; the same for lava, the void, fire and drowning. Give Shocked with `/effect` only (no shock), then fall, burn, enter lava, the void and water -> vanilla's messages. Die from a shock through a lead or grapple line -> a pool message, never "went fishing for volts"; through a fishing rod line, several deaths -> "went fishing for volts" among them; the same through a feather on a stick line (R123).
- [ ] **ELB-44 Burn-out:** put a copper IE wire on an LV source, shock a mob or yourself on a row or wire many times with a source that stays above 0 -> the wire never burns out; drain a small source to 0 with one shock -> that discharge counts toward the wire's transfer and may burn it out.
- [ ] **ELB-45 HV pylon rubber:** use rubber on each side face of an HV pylon -> the action bar reads "HV cannot be insulated", nothing else happens, the rubber stays in hand (R124); the same on LV and MV -> covered as in ELB-14. HV pylon item tooltip -> "Cannot be insulated with rubber"; LV and MV show no such line. The JEI info page of pylons says HV pylons cannot be insulated.
