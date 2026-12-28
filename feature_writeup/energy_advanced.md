# Energy (advanced mode): everything on Power Grid energy

Written 2026-11-12. **Speculative; nothing built.** Reference for the **advanced** electricity mode, used only if Create:
Power Grid ([power_grid.md](power_grid.md)) is ported and integrated. Basic mode is [energy_basic.md](energy_basic.md).
Mode is chosen **per world, at world creation**: advanced changes apply only to a world created as advanced. A world's mode
cannot be changed in play; an admin can force a switch, which is a destructive clean-up (section 5).

## 0. At a glance

## 1. Principle (owner decisions, 2026-11-12)

- **Order:** port Power Grid fully, in phases, **before** any integration with the pack or other mods starts.
- **Everything works on PG energy.** At the edge of every FE device sits a **PG-FE converter**; the device keeps using FE
  internally. WTHIT and GUI values are rewritten to show PG values (V, A, W), so **the player never sees FE**.
- Advanced uses **PG wires** (basic uses IE's). PG overrides name clashes. CC&A Electric Motor and Alternator are dropped;
  equipment, display and decor are merged with their PG equivalents, decor last and only non-overlapping pieces.
- If PG connectors cannot serve some IE machines, merge IE's models and functionality into PG connectors and wires.
- Overheating is on, with **no explosions and no block break**: an overheated component stops working and becomes an
  **Overheated Component** block (cracked overlay on the original texture, keeps all block data, drops the component only
  on a chance). **Burnt wires disappear.**

## 2. Phases

| Stage | Content | Notes |
|---|---|---|
| 1 | Phase 1 port: solver, wires, connectors, motors, generators, transformers, switches, gauges, FE Inverter, Device Connector, creative sources | [plan_power_grid.md](old_plans_need_execute/plan_power_grid.md) P0 to P4; no ponder |
| 2 | Ponder scenes | owner D12; plan P5, later phases bring their own scenes |
| 3 | Lights, heaters, fan, pump, solar, then equipment and display/control | plan P6 to P8 |
| 4 | Components and circuits (editor, boards), then decor | plan P9, P10; integration with other mods' circuits postponed until after basic integration |
| 4b | Evaluation of the bare port, keep/drop/merge table | plan P11 |
| 5 | Mode switch, per-world flag, converter layer, display rewrites | section 4 and 5 |
| 6 | Integration and balance | sections 3 and 7 |

## 3. Tier mapping: PG to IE (investigation, H7)

Numbers: IE from the server config (energy_basic.md 2); PG from the decompile (`WireItem` properties, `CElectricity`).
PG's FE inverter computes `fe = ceil(forgeEnergyPerWatt * power)`, read as FE per tick (not yet verified in game).

| PG fact | Value |
|---|---|
| Copper wire | 0.0015 ohm per item, max 80 A, 24 blocks |
| Iron wire | 0.005 ohm per item, max 160 A, 64 blocks |
| Golden wire | 0.003 ohm per item, max 160 A, 12 blocks |
| Electric Motor at 256 RPM | about 258 V, 10 A, 2.6 kW |
| Upstream `forgeEnergyPerWatt` | 10, so 2.6 kW is about 26 000 FE/t |
| IE LV connector | 256 FE/t; LV wire 2048 FE/t |

**Finding:** at the upstream rate, one PG motor draws about 100 times the energy of an IE LV connector and 13 times an IE LV
wire; one PG copper wire at 80 A and 258 V carries about 20 kW (about 200 000 FE/t). IE's tiers are two orders of magnitude
smaller. Mapping by power would make PG machines absurdly expensive to feed from IE sources.

**Decided (owner, 2026-11-13):**
1. **`forgeEnergyPerWatt` = 0.1 for the mapping for now**, so a motor at rated speed costs about 260 FE/t, the same as one IE LV
   connector. Check against IE generator outputs (Dynamo, diesel, thermoelectric) and CC&A rates after the first
   running build.
2. **LV / MV / HV bands are not fixed yet:** they are mapped to behavior observed in a **bare PG port** (PWG tests with no
   integration). The bands below are a starting guess only: LV about 12 to 48 V, MV about 120 to 260 V, HV above 500 V.
   PG has no tiers itself; wire current limits and device ratings are the real limits.
3. Machine sinks translate rated FE per tick into rated watts: `W = FE per tick / forgeEnergyPerWatt`. The converter
   gives the machine voltage in its band and draws the current that delivers that power.
4. Check overheat: a converter on an IE machine gets a thermal rating from the machine's rated power (power_grid.md N5).

## 4. The converter layer (H1)

- One converter per FE device: a capability adapter on the device's block entity (Creative Common), with terminals on the
  device's PG-visible face, using the allowlist of mods whose machines are converted.
- The converter owns the thermal model for the device (overheat rule of section 1) unless the device is exempt (N5).
- **Display:** WTHIT plugin, device GUIs and JEI energy bars and tooltips of every converted mod show V / A / W, never FE.
  This needs a per-mod list of FE displays; mods whose GUIs draw their own FE bar (IE, CC&A, PneumaticCraft) need a mixin
  or a resource override for the text.
- Internal FE buffers are fine: the converter wraps the FE capability and the display shows the equivalent PG value (owner, 2026-11-13). Only machines with no FE capability at all (AE2's AE units, PneumaticCraft air pressure) are outside the converter layer (power_grid.md N7).

## 5. Mode and world handling

- **The mode is a world creation value** (owner, 2026-11-16). A per-world flag holds it (power_grid.md N1); the global
  config only sets the default offered for new worlds. No setting, config change or reload changes an existing world's mode.
- A client joining a dedicated server checks the mode against the server (N2).
- **Forced switch (admins only).** An admin can force an upgrade (basic to advanced) or a downgrade (advanced to basic).
  Both are destructive clean-ups that remove inconsistencies:
  IE wires and connectors, CC&A Electric Motors and Alternators, PG blocks and items, converters, overheated components.
  A backup copy of the world is made first (N3). Item stacks and block entities that no longer exist are deleted, not
  converted; the exact removal list is built from the registry diff when the mode set is final.

## 6. Steps for the integration stage (advanced only)

| # | Step |
|---|---|
| A1 | Converter layer and its allowlist (section 4) |
| A2 | Display rewrites for every converted mod |
| A3 | Item merges and removals: PG overrides name clashes; IE copper wire, CE iron and gold wire, CC&A motor and alternator, PG zinc sheet and wires as chosen (power_grid.md D6 to D8) |
| A4 | Tags: `forge:cardboard` (Dustrial Decor `folded_cardboard`, N4 answered), trims of `forge:wires` and the coil tags |
| A5 | Test PG connectors against IE machine terminals; if they fall short, merge IE models and functionality into PG connectors (H2) |
| A6 | Equipment, display and control merges (D9, D10); decor last, non-overlapping only (D11) |
| A7 | Circuit integration with PneumaticCraft, IE, ProjectRed and Control Engineering (after basic integration; D5) |
| A8 | Balance pass (power_grid.md H10) with the tier mapping of section 3 |
| A9 | World upgrade / downgrade tool and mode flag (section 5) |
| A10 | Advanced shock and electrified mechanics (section 9, rulings R62 to R67; pinned here from plan_shocked_electrified.md, owner, 2026-12-05) |

## 7. Tests

Performance measuring for server and client is defined in the scratch queue: `SQ-PWG-01` to `SQ-PWG-08`, `CQ-PWG-01` to `CQ-PWG-04`
(`scratch_queue.md` (removed 2026-12-01)). Functional tests are PWG-01 to PWG-30 in power_grid.md 8.

## 8. P11 evaluation of the bare port (stage 4b)

Prepared 2026-11-13 for plan P11 ([plan_power_grid.md](old_plans_need_execute/plan_power_grid.md)). The owner plays the port (power_grid.md 8.1
hand list) and fills the **Owner** columns. Our facts come from power_grid.md 2.1 (overlap), 3.5 (bugs B5 to B34),
PORT_NOTES.md and the r1113 verdicts (`perf/runs/r1113/verdicts/pwg*.md`). Bug numbers are fixed in the port unless
marked "recorded".

### 8.1 Keep / drop / merge per content group

| Group | What it does | Overlap in the pack | Bugs found | Measured / perf notes | Owner: keep / drop / merge | Owner: notes |
|---|---|---|---|---|---|---|
| Wires and cords (copper, iron, golden, insulated wire; copper cord; cutters; connectors, socket, cord junction) | wire entities with resistance; the solver gives every node a voltage each tick | IE copper wire, CE iron and gold wire (D6, A3); IE wire cutter; IE connectors run a separate FE network | B5 (wire to ground ignored after the first solve) | copper drop matches 0.0015 ohm per item (SQ-PWG-16); burnt wire vanishes, no drop (-17); solver 0.11 ms per changed solve on a 1000-node ladder (offline harness) | | |
| Sources, gauges, meters (creative sources and resistor, voltage / current / power gauge, energy meter, thermometer, multimeter, debug item, `/powergrid`) | creative test parts and readouts | multimeter name with IE, ProjectRed, D&D (D7) | B8 (`performance get` NPE) | gauges read V / R within rounding (-14) | | |
| Overheated Component (port-only, D4) | an overheated device becomes a cracked block that keeps its data | none | none | drop chance 0 / 0.25 / 1 honored (-18) | | |
| Passive and switching (power resistor, fuse holder, LV / MV / HV switch, HV breaker, LV button, contactor, redstone converter, spark gap, carbon pile, grounding rod) | protection and control on the grid | IE breaker and redstone breaker (different network) | B6 (grounding rod damage grew with distance) | HV switch and breaker add 2 SU each; fuse cut (-30); carbon pile holds a generator within about 5 V under load (-44) | | |
| Transformers (core, small, medium, nether; winding; variac) | step voltage by turns ratio; nether pair across a portal | IE transformers (FE tiers, a different system) | B19 (winding recursion crashed the server) | 1:10 small transformer: secondary 91.6 V for 100 V (-8.4 %), primary current 10.01 x secondary (-26) | | |
| Storage (battery, potato battery) | simulated cell with EMF and internal resistance | CC&A accumulators, IE capacitors | none | battery 388 800 J (108 Wh) at 90 %, about 0.1 ohm internal, 11.52 V at 10.55 A (-31) | | |
| FE bridge (FE inverter, device connector) | FE to PG and PG to FE at `forgeEnergyPerWatt` | the only link to IE / CC&A FE (section 3, converter layer 4) | none | inverter: 15.78 W gave 158 FE/t = 10.03 FE/t per W at upstream 10 (N6, -27); device connector into an IE LV capacitor: 239 FE/t at 120 V (-32) | | |
| Magnet (electromagnet, magnet item, lightning) | magnetizes andesite alloy | Quark magnet (name, D7) | B7 (config comment said iron ingot) | lightning about 5 % per strike; electromagnet only when powered (-33) | | |
| Motors (Electric Motor, Constant Speed Motor, servo, rheostat) | electric power to Create rotation | CC&A Electric Motor (dropped in advanced, D8), D&D kinetic motor | B9 (servo target lost without power) | 258 V: 255 RPM, 0.52 A idle, 5.05 A with 4 presses, 10.07 A at 9 presses (overstressed), 2.6 kW full load (-38); AC 0.5 Hz follows within about one read (-37) | | |
| Generator set (clutch, induction rotors, commutators, housings, windings) | Create rotation to electric power with back-EMF | CC&A Alternator (dropped, D8), IE Kinetic Dynamo | B19 | 256 RPM: 175 V open circuit (10 ohm), 24.6 A into 1 ohm at 50.7 V EMF, rotor slows 183 RPM under the clutch (-39, -44); self-excited 252.8 V at 256 RPM (-42) | | |
| Heat (heating coil, basin heater) | fan blasting and smoking; basin, boiler, FD pot and skillet heat | Create blaze burner, Compressed Creativity heater, IE external heater; Dragon Breathing fan type coexists (-48) | none | heater 50 V: blasting 484 C, raw iron in about 100 ticks; basin heater 140 / 200 / 250 V = fading / kindled / seething (-48, -49) | | |
| Fan and pump (electric fan, electric pump) | electric Create fan and pump | Create's own (kinetic) | none | fan 20 / 40 / 80 V = 64 / 128 / 256 RPM; pump 120 V 64 RPM, 240 V 256 RPM (-50, -51) | | |
| Lights (bulbs, LV bulb, neon bulb, light fixture, factory light, growth lamp) | light level follows power; growth lamp ticks crops | IE light bulb and floodlight, Beautify bulb (name, D7) | B11 (growth lamp config comment) | fixture 120 V emission 15; LV bulb at 120 V burns out within 10 ticks (-52); growth lamp has no season gate but its ticks fire `CropGrowEvent.Pre` (-53, PWG-22) | | |
| Solar (solar panel, bearing, ceiling solar) | daylight power; panels merge; bearing turns with the sun | none electric in the pack | B10 (only the last biome override applied) | panel at noon 60 W into 7 ohm; 4-panel string 233.5 W (3.89 x); desert override lower (-54) | | |
| Equipment (portable battery, drill, saw, Electro-Baton, Electro-Zapper) | chest-slot battery powers tools; tools charge from it | IE Accumulator Backpack, drill, buzzsaw; SecurityCraft taser (D9, A6) | B13, B14, B20 (battery charge lost into an FE item) | battery 20 000 FE base + 20 000 per Capacity level; drill -25 charge per block, dig speed 6 to 16 (-58); zapper 500 per shot, chain 3 x 2.7 (-60) | | |
| Display and control (CRT and encased CRTs, modular display, plotter, punch card and reader, alarm bell, CC: Tweaked peripherals) | analog displays, recording, card sequencing, computer access | Control Engineering CRT and punched tape (D10, A6); Create display board | B15, B16, B17 | plotter 80 samples at 64 RPM (-65); peripheral `voltage` 12.0 = gauge (-66); modular display slot by hand open (owner item 12) | | |
| Circuits (28 board components, circuit board, design table, schematic, editor, acid, etching, assembly) | simulated components on boards designed in an editor | PneumaticCraft PCB and etching acid, IE logic circuit, ProjectRed, Control Engineering (D5, A7); capacitor name with CC&A (D7) | B18 (recorded), B21 to B27 (B27 recorded) | diode 0.62 V, BJT and tube curves match the harness (SQ-PWG-06); P9b to P9d gate rows wait for the fixed probes (r1113 pwg16) | | |
| Integrated Circuit and boost | boosts drill, saw, baton, zapper (faster, double draw, counted uses) | D&D integrated circuit (name, D7) | B28, B29 | boosted drill -50 per block (SQ-PWG-87, pwg16 LOOK, to judge) | | |
| Decor (copper plating with slab and stairs, ceiling tiles and attachments, string light cord) | decoration with working lamps, solar and wiring | Create Deco and IE sheet metal; Fairy Lights (D11) | B30 to B34 | string light 3.125 W per item at 120 V, burns out above 127 V (SQ-PWG-95, to run) | | |
| Ponder (81 scenes, 5 tags) | in-game guides | none | B12 (missing `zap.json` crashed clients) | 36 P2 to P4 scenes play (CQ-PWG-14); later scenes in boot C1 | | |

### 8.2 H7: tier mapping measured on the bare port

Method (no integration, `forgeEnergyPerWatt` kept at upstream 10 so the FE side reads as measured, then scaled to the
decided 0.1):
1. **FE per watt in game:** SQ-PWG-27 measured 10.03 FE/t per W at the upstream 10 (the rate is FE per tick per watt,
   N6 confirmed). At 0.1, one watt is 0.1 FE/t.
2. **Device operating points** from the gate rows (table 8.1): Electric Motor 258 V, up to 10 A (2.6 kW at full load,
   0.13 kW idle); generator set 175 V open, about 0.6 kW into 1 ohm (24.6 A at 24.6 V); heater, basin heater, fan, pump, lights and solar at
   the voltages above. For each, record the voltage band it works in and its rated power (the run log row numbers).
3. **IE side:** the FE/t of IE's LV, MV and HV connectors (256, 1024, 4096), of IE generators (from IE's server config,
   energy_basic.md 2) and of CC&A's motor and alternator, from the pack's config, not measured.
4. **Bands:** group the operating voltages: devices that work at 12 to 48 V (LV bulb, fan at 20 V, servo), 120 to 260 V
   (motors, pump, fixtures, basin heater), above 500 V (spark gap, CRT anode, long lines). Each band's typical power x
   0.1 gives FE/t to set beside IE's connector rates; a band whose FE/t lands far from the IE tier it maps to moves.
5. **Check row:** SQ-PWG-32 (device connector into an IE LV capacitor: 239 FE/t at 120 V) with the rate at 0.1 must
   stay under the LV connector's 256 FE/t, so a single connector fits LV; record it again with the rate changed.

Current reading (from the numbers above, not yet a decision): at 0.1 a motor at full load is about 260 FE/t (one IE LV
connector), a generator into a 1 ohm load about 60 FE/t, a solar panel 6 FE/t, a fixture about 15 FE/t. The MV and HV
bands have no measured device yet besides the motor and transformer rows.

### 8.3 D14 decision inputs (client mirror)

| Input | Row | Numbers | Status |
|---|---|---|---|
| Server cost of the solver, no players | SQ-PWG-01 to -05 (P11 boot P1) | mean / p99 tick delta for 50, 200, 1000 nodes and 20 x 50 nodes; NetSolve, JavaMNA counters | to run (perf session) |
| Generator and motor cost | SQ-PWG-07 | tick delta, rotor steadiness | to run |
| Server tick with 40 players near a grid | SQ-PWG-08 | tick with perfBot bots (no network use: bots have no client) | to run |
| Mirror on vs off, client side | CQ-PWG-01, -02, -04 | FPS next to and away from 200- and 1000-node grids, both settings | owner (8.1 item 1) |
| Gameplay cost of server-only values | CQ-PWG-03, -06, -16 | needle lag felt; light glow with mirror off | owner (8.1 items 1, 3, 10) |
| Offline baseline | solver harness | 9 ms first solve, 0.11 ms per changed solve, 0.015 ms unchanged (1000 nodes) | done |

Decision rule suggested for the owner: keep the mirror unless CQ-PWG-04 shows a visible FPS drop next to a 1000-node
grid or SQ-PWG-08 shows server tick above 50 ms; otherwise the server-only setting (`clientMirror = false`, already in
the port, H5) becomes the default.

## 9. Shock physics audit (S7, 2026-12-05)

Research for TODO `electrified-blocks #5` ([plan_shocked_electrified.md](old_plans_need_execute/plan_shocked_electrified.md)
S7): the audits asked by R58 (real-world LV, MV, HV) and R63 (which blocks insulate or conduct, by voltage), and a
realism review of the rest of the shock and Power Grid physics. **Nothing here is ruled:** every proposal is a question in
[plan_energy_advanced_decisions.md](plan_energy_advanced_decisions.md) (SE-5, SE-13 to SE-18, SE-20 to SE-23); SE-19,
which concerns the basic rows too, is in [plan_shocked_electrified_decisions.md](plan_shocked_electrified_decisions.md).

Sources: IEC 60479-1 (body impedance Table 1, current zones Figure 20), IEC 60038 and IEC 61140 (voltage bands), IEC
60364-4-41 (insulating floors), IEEE 80 (foot resistance, touch and step), ASTM D120 / IEC 60903 (rubber glove classes);
handbook resistivities (IACS). Values read from standard previews or secondary sources are marked "about"; the exact
breakpoints of the IEC fibrillation curves at 1 s were not found in an open source.

### 9.1 Real voltage bands (R58)

| Band | AC | DC | Real use | Touch hazard |
|---|---|---|---|---|
| ELV | up to 50 V | up to 120 V | bells, LED strips, 12 to 48 V tools | treated as safe to touch (IEC 61140) |
| LV | 50 V to 1 kV | 120 V to 1.5 kV | mains 120 / 230 / 400 V, motors | can kill; most electrocutions |
| MV | 1 to 35 kV | | distribution 11, 13.8, 22, 33 kV | lethal; burns |
| HV | above 35 kV | | transmission 66 to 765 kV | lethal; arcs across a gap without touching |

(IEC itself calls everything above 1 kV "high voltage"; utilities use MV for 1 to 35 kV.)

**Finding:** the pack's tier names sit one band below the real ones. Power Grid devices run at 12 to 260 V (real ELV and
LV), and section 3's guess (LV 12 to 48 V, MV 120 to 260 V, HV above 500 V) names real ELV "LV" and real mains "MV".
Immersive Engineering's own wires match the real names: copper household wire for LV, and aluminum plus steel (real
ACSR overhead line) for HV. Power Grid's values are real volts, so its physics only works with the real names. Proposed:
real IEC bands in advanced mode, and representative voltages for the IE tiers wherever a number is needed: LV 230 V, MV
11 kV, HV 110 kV (SE-13). Gameplay result: as on a real grid, power is carried at MV or HV and stepped down to use.

### 9.2 Current through the body -> Shocked and damage (R62, R65)

Body impedance, hand to hand, dry, 50 % of people (IEC 60479-1 Table 1): 25 V 3250 ohm, 50 V about 2500, 100 V about
1725, 225 to 230 V about 1225, about 1 kV and above about 1000 falling toward 750. IEEE 80 uses a flat 1000 ohm. Wet skin
lowers the values at low voltage.

Current zones (IEC 60479-1, AC 15 to 100 Hz, left hand to feet), and the proposed Shocked level (SE-13):

| IEC zone | Current (long contact) | Effect | Proposed |
|---|---|---|---|
| 1 | under 0.5 mA | perception at most | nothing |
| 2 | 0.5 mA to let-go (about 10 mA) | involuntary contraction, no harm | sparks only |
| 3 | about 10 mA to curve c1 (about 40 to 60 mA at 1 s) | cannot let go, breathing hard | Shocked I |
| 4 (c1 to c3) | about 50 mA to a few hundred mA | ventricular fibrillation 5 % to 50 % | Shocked II, damage |
| 4 (above c3) | above about 200 mA | fibrillation likely; burns from about 1 A | Shocked III, damage |

DC has no let-go clamping and higher thresholds (about 2 to 4 times); proposed: DC thresholds x2.4, the ratio of the ELV
limits (120 V / 50 V).

Proposed current path (advanced): `I = V / (Zbody(V) + Rfeet + Rshoes)`, with `Rfeet = 1.5 x rho` of the block underfoot
(IEEE 80: one foot is a 0.08 m disc, `3 rho`; two feet in parallel). The source caps it: the shock cannot draw more power
than the source has, `I <= sqrt(Pavailable / Z)`, which ties R55's energy per shock to the physics.

Worked numbers, barefoot, dry skin:

| Touch | On soil (rho 100) | On stone (rho 3000) | On dry planks |
|---|---|---|---|
| 50 V | 19 mA: I | 7 mA: none | none |
| 120 V | 66 mA: II | 21 mA: I | none |
| 230 V | 167 mA: II | 40 mA: I | none |
| 400 V | about 350 mA: III | about 75 mA: II | none |
| 11 kV (MV) | amps: III | about 2 A: III | none while dry |

Damage (R62): Power Grid deals `I / 0.1 A` per hit above 0.1 A. Proposed: the same formula with the threshold at curve c1
(0.05 A), so 230 V on soil deals about 3.3 per hit.

### 9.3 Path to ground by block (R63)

A side or bottom touch shocks only through a path to ground (R63). The block under the feet sets `Rfeet`. Classes
(resistivity rho in ohm m; `Rfeet = 1.5 rho`):

| Class | Blocks (proposed) | rho | Rfeet | LV 230 V | MV 11 kV | HV 110 kV |
|---|---|---|---|---|---|---|
| A wet ground | water, any waterlogged block, mud, clay, moist farmland, slime | 10 to 100 | 15 to 150 ohm | II | III | III |
| B soil | dirt, grass, podzol, mycelium, rooted dirt, moss, soul soil, leaves and plants, magma (molten rock conducts) | 100 to 300 | 150 to 450 ohm | II | III | III |
| C rock and masonry | stone family, cobblestone, deepslate, basalt, blackstone, netherrack, end stone, bedrock, bricks, concrete, terracotta, dry sand and gravel, coal block | 1000 to 10 000 (3000 as in IEEE 80's crushed rock) | about 4.5 kohm | I | III | III |
| D poor conductors | ice, packed and blue ice, snow block, powder snow, snow layer | 1e5 to 1e7 | 150 kohm and up | none | II | III |
| E insulators | wood (logs, planks, slabs, stairs, doors), wool, carpet, hay, glass, quartz, obsidian, amethyst, diamond and emerald blocks, the rubber insulated set | 1e9 and up dry | over 1 Gohm | none | none | none, unless wet |
| M metal | metal blocks and shapes | about 0 | that of the block it rests on | passes through to the block below (bonded), as the grounding rod's scan |

Voltage and weather rules (proposed):
- **Wet:** rain on the entity, or a waterlogged block, turns E into C and halves `Zbody` below 100 V (IEC wet values).
- **Thin layers** (carpet, snow layer, pressure plate) on top of another block: insulate at LV and MV, fail at HV.
  Insulating floors are trusted in practice only up to 1 kV (IEC 60364-4-41: at least 50 kohm up to 500 V, 100 kohm above).
- **Air gap:** dry air breaks down at about 3 kV per mm in a uniform field, but at a real electrode about 0.5 to 1 m per
  100 kV. Proposed: at HV a live block shocks an entity within 1 block without touching it (a "flashover"); none at LV or MV.
- **Footwear:** leather boots add about 100 kohm while dry (none when wet); metal boots add nothing; mobs are barefoot.
- **Airborne:** no path to ground, so a one-point touch gives no current (advanced; R45's "one level lower" stays for basic).
- **Redstone block:** not a real material; proposed as metal (the game's conductor), owner's call.

### 9.4 Standing on top (R64 review)

R64 keeps the basic rule because "the two feet see a potential difference". Numerically they do not: a copper row is a
1 m2 conductor, so 0.3 m between the feet is about 5e-9 ohm, and even 1000 A gives about 5 microvolts. Thin iron bars (about
4 cm2) give about 75 mV at 1000 A, still far under perception. Standing on a live row and touching nothing else is safe, as for a
bird on a wire or a live-line worker bonded to the line. The real hazards are stepping on or off with one foot still on
the ground (a step path, `Zbody + 6 rho`, IEEE 80), and touching anything at another potential. At MV and HV the body's
own capacitance (about 100 to 200 pF) also gives a small zap when it first touches. Proposed rule: SE-14.

### 9.5 Contact with a shocked entity (R54, R57 review)

Touching a person who is still in contact with a live source puts you in the circuit, a real hazard. A person who is no
longer touching the source carries no charge worth noting: their capacitance empties in microseconds. Passing Shocked on
after the source is gone is therefore not physical. Proposed rule: SE-15.

### 9.6 Push (R37, R54 review)

An electric shock pushes nothing. A throw comes from the victim's own muscles jolting: at power-line frequency LV the
muscles usually clamp (the "cannot let go" of zone 3), while DC make and break and MV and HV jolts throw. An arc blast at
MV and HV does push. Proposed: SE-16.

### 9.7 Faraday gear (R38, R39 review)

- **Full set blocks everything: realistic.** Live-line workers in conductive Faraday suits are kept at the line's
  potential, and a closed metal shell (a car, a cage) carries lightning around the person inside.
- **Gloves:** real insulating gloves are rated by class (ASTM D120 / IEC 60903 maximum use voltage): 00 500 V, 0 1 kV, 1
  7.5 kV, 2 17 kV, 3 26.5 kV, 4 36 kV. No glove covers HV; work there uses hot sticks or the bare-hand method in a
  Faraday suit. The gloves' recipe (one rubber layer with leather) is a class 0 or 1 glove. Proposed: SE-17.

### 9.8 Shock sources (R1, R32 review)

| Source | Built | Real | Verdict |
|---|---|---|---|
| Lightning | Shocked III, 5 s | keraunoparalysis: limbs paralyzed for minutes to hours after a strike; about 90 % of people survive | realistic (shorter for play) |
| Revolver with Amplifier Electron Tubes | II, 3 s | a taser's 5 s cycle locks the muscles (neuromuscular incapacitation) | realistic |
| Tesla coil (Create Crafts & Additions) | Shocked | output above about 10 kHz barely triggers nerves, so no muscle lock; it burns instead | unrealistic: damage, no Shocked (SE-18, low priority) |
| Wires | level by tier | current through the body (9.2) | advanced: from current (R65) |

### 9.9 Electrified rows and pylons

**The resistance of a block row is negligible.** A 32-block copper row of 1 m2 cross-section is about 0.5 microohm; an
iron-bar row a few milliohm. A row is effectively one node at one voltage, so the row length limit (R46) and the
conductivity factor (R48) are gameplay rules, not physics. The same holds for a pylon: R66's resistance from the
connector to the pylon node is microohms for a solid metal pillar; the IE loss averaged over the pylon (R50) is gameplay.

Conductivity table (`creativeengineering-electrified.toml`) against real values (% IACS, copper = 100):

| Metal | Config | Real | Note |
|---|---|---|---|
| silver | 0.5 | 105 | best conductor of all; wrong direction |
| copper | 1.0 | 100 | |
| gold | 1.0 | 70 | |
| aluminum | 1.0 | 61 | |
| electrum (gold-silver alloy) | 1.0 | about 15 to 25 (estimate) | alloys conduct far worse than either metal |
| rose gold (gold-copper alloy) | 0.5 | about 10 to 20 (estimate) | |
| brass, zinc | 0.5 | 28 | |
| nickel | 0.5 | 22 | |
| iron | 0.5 | 17 | |
| steel | 0.5 | 3 to 15 | |
| lead | 0.5 | 8 | |
| uranium | 0.5 | 6 | |
| constantan | 0.5 | 3.5 | made as a resistance alloy |
| cast iron | 0.5 | 2 to 3 | |
| netherite, andesite alloy, industrial iron | 0.5 | not real | |

Proposed: SE-19.

**Energy per shock (R55):** a real shock takes little energy. 230 V through about 1.4 kohm for 1 s is about 38 J, which at
0.1 FE per tick per W is about 4 FE per tick. The config's 256, 1024 and 4096 FE per shock are gameplay. Advanced: `I^2 Z`
per tick from 9.2 (SE-13).

### 9.10 Power Grid physics review

| Part | Power Grid now | Real | Verdict |
|---|---|---|---|
| Body | 5000 ohm per wire contact plus 5000 ohm to ground (`entityResistance`): 10 kohm hand to feet | 1.2 to 3.3 kohm body plus `1.5 rho` feet | 4 to 8 times too high: 230 V gives 23 mA, under the damage threshold, and the first damage comes at about 1 kV. SE-20 |
| Damage threshold | 0.1 A, damage `I / 0.1` per hit | harm from curve c1 (about 0.05 A) | SE-13 |
| Body current | sum of the currents in both wire legs and the ground leg | the current through the body | **bug (upstream):** with both ends of a wire feeding the body, the ground current is counted again, doubling the damage. SE-21 |
| Grounded | `isOnGround()`: any block | depends on the block | R63 table (9.3) |
| Grounding rod | counts any redstone-conducting block (stone, wood planks, wool) as earth; 5000 ohm down to 1 ohm by conductive blocks | a single rod is about 25 to 100 ohm in soil (NEC target 25 ohm); 1 ohm needs a ground grid; wood and wool are not earth | resistance from the 9.3 classes, highest about 200 ohm. Its 48 V danger potential matches the 50 V touch limit, and its `1/r^2` falloff has the shape of real step voltage. The danger radius uses the rod resistance where soil resistivity belongs (minor). SE-22 |
| Wire current limits | copper 80 A, insulated copper 70 A, iron 160 A, gold 160 A | from each wire's resistance per meter: copper about 22 mm2 (80 A realistic), iron about 39 mm2 (about 70 A), gold about 16 mm2 (about 90 A) | copper realistic; iron and gold about 2 times too high. SE-23 |
| Wire spans | iron 64, copper 24, gold 12 blocks | span follows tensile strength | realistic |
| Ambient temperature | `13.65 x biome temperature + 7.1`: plains 18 C, desert 34 C, snowy 0 C | | realistic |
| Potato battery | 0.5 to 0.9 V, at least 430 ohm internal | 0.5 to 0.9 V, kohm | realistic |
| Battery block | 12 V, 108 Wh, about 0.1 ohm | a 1 m3 lead-acid bank holds tens of kWh, milliohms | about 100 times low; gameplay, note only |
| Solar panel | 60 W per block at noon | 150 to 220 W per m2 | about 3 times low; gameplay, note only |
| Small transformer | 8.4 % drop under load | 5 to 10 % for small units | realistic |
| Electric Motor | 2.6 kW at 256 RPM, 258 V, 10 A (about 97 N m) | | plausible |
| Magnet from lightning | 5 % per strike | lodestones are thought to be magnetized by lightning | realistic |
| FE scale (`forgeEnergyPerWatt` 0.1) | IE LV connector 256 FE/t = 2.6 kW; MV 10 kW; HV 41 kW | one 230 V 16 A circuit is 3.7 kW; MV and HV lines carry MW | LV realistic; MV and HV far below real but gameplay. A side effect: at HV the source's power cap (9.2), not the body, limits a shock |

### 9.11 Proposed advanced rule set (after the rulings)

1. Real IEC bands; tier from the actual voltage (Power Grid) or the representative voltage (IE): SE-13.
2. Body current from `Zbody(V)`, the block underfoot, footwear, wetness and the source's power cap (9.2, 9.3).
3. Shocked level and damage from that current, the same for every source (R65); DC thresholds x2.4.
4. Touch shocks only through a path to ground or to another potential; airborne and on-top-only contact give none (SE-14).
5. A row and a pylon are each one node (R66); length and conductivity limits stay as gameplay (SE-19).
6. Power Grid body, double count, grounding rod and wire limits fixed in the port (SE-20 to SE-23).

## 10. History

- 2026-12-05: section 9, the S7 shock physics audit (R58, R63) and a realism review of Power Grid; questions SE-13 to
  SE-23; the advanced ones pinned to the advanced mode build (plan_energy_advanced_decisions.md).
- 2026-11-16: owner ruling: the mode is a world creation value, not changeable in play; admins can force a switch
  with the destructive clean-up (sections 0 intro and 5). Recorded from plan_process_overhaul.md Phase 3 (D15).
- 2026-11-13: section 8 (P11 evaluation scaffolding): keep / drop / merge table with our facts, H7 method on the bare
  port, D14 inputs.

- 2026-11-12: written from the owner's answers to power_grid.md H1 to H7; tier mapping investigated (section 3).
