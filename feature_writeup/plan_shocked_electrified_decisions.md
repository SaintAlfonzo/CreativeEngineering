<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Shocked and electrified blocks: open decisions

**Type:** decisions doc for [plan_shocked_electrified.md](old_plans_need_execute/plan_shocked_electrified.md). Only
questions still waiting on the owner. Advanced mode questions: [plan_energy_advanced_decisions.md](plan_energy_advanced_decisions.md).

Answer by id in chat ("SE-24 rec, SE-25 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. Every recommendation is an agent proposal.

## Basic mode

SE-19, SE-26 and SE-29 were answered 2026-12-09 (R78 to R80 in the plan). SE-31 to SE-33 answered 2026-12-09 (R100 to R105 in the plan). SE-34 answered 2026-12-10 (R119 in the plan). SE-35 to SE-38 opened 2026-12-11 as build defaults. The SE-31 breakdown below stays as
the build reference for the line collisions; the file stays for questions from testing and fixes.

### SE-35 to SE-38: build defaults of `electrified-blocks #11`, `#14`, `#16` (2026-12-11, unattended build)

Built with the default; answer "rec" to keep it, or the alternative to rebuild.

- **SE-35 Lightning deaths (`#11`, R119).** Lightning is in damage tag `creativecommon:electric`, but the row lists
  rows, pylons, wires, lines and falls. **Default (built):** lightning keeps vanilla's "was struck by lightning".
  **Alt:** lightning deaths draw from the electric pool too.
- **SE-36 Feather on a stick (`#11`).** Its line runs as a fishing rod's (`FeatherEntity` is a fishing hook).
  **Default (built):** only the vanilla fishing rod adds "went fishing for volts"; the feather draws the plain pool.
  **Alt:** the feather also adds it.
- **SE-37 Rubber on an HV pylon (`#16`, R120).** **Default (built):** nothing happens and the rubber stays in hand; the
  tooltip and JEI info page explain. **Alt:** also an action-bar line "HV pylons cannot be insulated".
- **SE-38 "Still Shocked" after a real shock (`#14`, R121).** **Default (built):** a death counts while Shocked only up
  to the end of the Shocked the real shock gave (later potion Shocked does not extend it), plus 5 s after the shock;
  Shocked passed on by touching a shocked entity counts as a real shock (it is one). **Alt:** passed-on Shocked counts
  only when the giver's own Shocked came from a real shock.

### SE-31 line collisions: breakdown

What counts as a line, and its two ends (server side; the client only draws the sag):

| Line | Server object | Ends | Holder that gets shocked |
|---|---|---|---|
| Fishing rod | vanilla `FishingHook` | rod hand -> hook | the fishing player |
| Feather on a stick | `domesticationinnovation` `FeatherEntity` | hand -> feather | the player |
| Reeling bolt | crossbow arrow with `allurement:reeling` | flight path, then shooter -> bolt while it pulls | the shooter (the crossbow takes the 20 %) |
| Squid grapple | `alexsmobs` `EntitySquidGrapple` | hand -> grapple | the player |
| Vine lasso | `alexsmobs` `EntityVineLasso`, then `VineLassoUtil` data on the mob | hand -> lassoed mob | player and mob |
| Lead | `Mob.getLeashHolder()` | holder (player or fence knot) -> mob | the mob, and the player if a player holds it |

Collision test, per line, per check:
1. Approximate the line as a straight segment between its ends (the drawn sag is ignored; **alt:** 4-point sag curve).
2. Walk the segment cell by cell (voxel traversal, Amanatides-Woo), at most the line's real reach (rod about 32
   blocks, lead 10, grapple and lasso their mods' ranges).
3. In each cell three O(1) lookups: our `RowData` live-block index (a live row or pylon block there); IE's
   `WireCollisionData.getCollisionInfo(cell)` (the IE wire segments crossing that cell, then an exact segment-to-segment
   distance under 0.1 block); Power Grid wires: one `getEntitiesOfClass` over the segment's box per check, not per cell.
4. First hit wins: tier from the wire or row; then the R98 effect (LV hold and zap, MV/HV break and MV shock).

Performance:
- Lines are tracked, not searched: a set filled on entity join and leash change, emptied on removal; no per-tick scan
  of all entities.
- Checks every 4 ticks per line (the hook moves at most a few blocks per check), staggered by entity id.
- Early outs before any walk: the level has no live rows and no wire in the line's chunks (one lookup per chunk).
- Leads between a fence knot and a mob that has not moved: the last result is kept until either end moves a block.
- Cost estimate: 10 to 40 cell lookups per line per check; 20 lines in a loaded area is under 200 lookups per tick
  window, well below a single mob's pathfinding. A `/perf` hook (tools/perf) times it, as the item physics hooks do.

**rec:** as above (straight segment, every 4 ticks, R98 effects for every line, a lead breaking drops the lead item, a
lasso breaking frees the mob, a grapple breaking drops the player as its line is cut). **alt:** sag curve, or every
tick for hooks in flight only. Answer:
