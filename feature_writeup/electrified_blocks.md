<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Shocked, electrified blocks and Faraday gear

Test prefix **ELB-**. Work and status: TODO `effects #29` to `#31`, `electrified-blocks #1` to `#7`. Owner rulings (R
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
- The connector blocks stay in the world; embedding is logical, without a merged model.
- Power is read at the end of the level tick. Immersive Engineering moves energy at the start of it, so its sources have
  refilled by then, as they have for its live wires.
- A pylon looks for rows on its open faces every 2 seconds. A row that ends at a pylon is not hammered.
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
- [ ] **ELB-09 Circuit:** put a copper door in the row and open it -> WTHIT shows broken, no shock; closing it makes the row live again.
- [ ] **ELB-10 Limits:** a row with one iron block among copper, and a 17-block iron row -> neither is electrified.
- [ ] **ELB-11 Taking apart:** break a row block; on a new row use the hammer on a connector -> the row is no longer electrified, and both connectors stay.
- [ ] **ELB-12 Pylon:** stack 9 LV pylons, with a powered LV connector on top -> a gap shows under the ninth, which is a pylon of its own.
- [ ] **ELB-13 Pylon rows and taps:** a copper row from a powered pylon to another connector, and a wired connector on the pylon's side -> the row is live, the side connector delivers energy.
- [ ] **ELB-14 Pylon rubber:** use rubber on a live face, touch it, then use an axe on it -> no shock; the axe drops the rubber. Breaking a covered pylon drops it too.
- [ ] **ELB-15 Insulated blocks:** craft all six shapes from metal ones plus rubber, and put one in a live row -> the models look right, the row is cut, nothing crafts them back.
- [ ] **ELB-16 Gloves:** wear Faraday Gloves and mine a live block, then walk into it -> mining is safe, walking into it shocks. Gloves show on both arms in third and first person.
- [ ] **ELB-17 Armor:** craft the four pieces, wear only the chestplate, then the full set -> recipes as in shock_faraday.md; the chestplate shows gloves and makes mining safe; the full set blocks every shock. Armor 2, 6, 5 and 2.
- [ ] **ELB-18 Recycling:** smelt the gloves and each armor piece -> 1 aluminum ingot each.
