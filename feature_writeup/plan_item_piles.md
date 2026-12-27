# Loot pile performance plan (2026-12-27)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of this batch of changes; any agent working on it
adds to it. Row status and row text stay in `todo.csv`: link row ids.

Rows: `python3 tools/todo.py find --plan plan_item_piles.md --open`. Open decisions:
[plan_item_piles_decisions.md](plan_item_piles_decisions.md) (none open).

## Why

About 2,000 item stacks on the ground add about 40 ms to every tick (fu1 C12, 2026-12-27;
[scratch_run_2026-12-26.md](testing/scratch_run_2026-12-26.md) 3f). Item tick samples: stuck-in-entity check 31%,
water and lava checks with ItemPhysic's hooks (ours included) 22%, movement 21%, stuck-in-block check 18%, rest 8%.

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| R1 | "fix a, b, c (slow down the checks)" | Build all three; all three run their checks less often, A included | 2026-12-27 | AskUserQuestion |
| R2 | wait between checks | A resting item waits at most 4 ticks (0.2 s) | 2026-12-27 | AskUserQuestion |
| R3 | "build it, queue a perf test with the before and after of these fixes, and build config switches to enable/disable these" | One switch per fix; before and after measured on one jar by the switches | 2026-12-27 | chat |
| R4 | "keep c off by default" | `cachedRules` defaults to false; the switch stays | 2026-12-27 | chat |
| R5 | ".2 second fluid delay is ok" | Resting items look for water and lava every 4 ticks too (fix D) | 2026-12-27 | chat |
| R6 | "dont add any of the new suggested item bundling logic" | None of the four forms below is built, sleeping items included | 2026-12-27 | chat |
| R7 | "fast boot is ok" (D1, the fast boat) | A boat faster than about 8 blocks a second may pass over a lying item without pushing it; nothing is changed | 2026-12-27 | chat |

## Design

All three live in Creative Atmosphere, which owns the dropped-item physics. Switches, defaults and code:
[item_physics.md](item_physics.md) 11 (`[perf.loot_piles]` `collidableOnly` = A, `restingChecks` = B and the wait of A's
stuck check, `cachedRules` = C, `checkTicks` = 4).

**Resting item:** position unchanged since its last check (speed is not asked: gravity gives a lying item some each tick).
Anything that moves it (water, a piston, an explosion, a throw) is checked again that tick. Checks are spread over
ticks by entity id. An item found stuck is checked every tick until it is free.

- **A, collidable entities only.** Once per tick, list per level the entities that can block an item: those whose class
  overrides `canBeCollidedWith` (boats, shulkers, some modded ones).
  A dropped item's stuck check and movement test only those. The result of the stuck check follows the resting rule.
- **B, block check.** The same mixin on the `noCollision` call in `ItemEntity#tick`: a resting, unstuck item reuses
  its last answer for up to 4 ticks. Effect: a block placed on an item pushes it out up to 0.2 s later.
- **C, our own code.** Cache on the item entity what `ItemPhysicServerMixin` works out every tick (burn or not, float
  or sink, skim, curse levels), for up to 4 ticks or until the stack changes; look the two curse enchantments up once.
  The `hurt` hook and the movement physics (floating, skimming, weight) still run every tick. ItemPhysic's own fluid
  scan is not touched. Effect: a tag, name or enchantment change on a lying item, or lava reaching it, counts up to
  0.2 s later for the burn and float decision.
- **D, fluids.** An item found dry that has not moved skips the fluid lookups for up to 4 ticks: vanilla's scan (twice per
  tick), ItemPhysic's lookup and the lava look of the burn rules. Effect: water or lava reaching it acts up to 0.2 s later.

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `performance-and-server #61` (A), `performance-and-server #62` (B) | agent | 2026-12-27 | r1227lp2 passed; the fast boat case is accepted (R7) | none |
| 2 | `performance-and-server #63` (C) | agent | 2026-12-27 | r1227lp2 passed | none |
| 3 | `performance-and-server #64` (D) | agent | 2026-12-27 | perf run ip2 and r1227lp2 passed 2026-12-27 | none |
| 4 | A to C: perf suite plan `lootpiles` ([perf_suite.md](perf_suite.md) 5.2), then IP-66 to IP-70 | agent | plan ready | ip1 done 2026-12-27; IP-66 to IP-70 run 2026-12-27 ([results](testing/scratch_run_2026-12-26.md) section 5) | none |

Expected, from the profile and not measured: A up to 12 ms, B about 5 ms, C a few ms; 40 ms down to about 20 to 23 ms.

## Result (run ip1, 2026-12-27, 17 windows, no failure)

Mean tick time in ms, one jar, switches off and on; the empty scene takes 11.3. "Pile cost" is the mean minus the empty scene
(harvest and trees: the quiet window after the work minus the one before it).

| Scene | Off | On | Pile cost off | Pile cost on | Change |
|---|---|---|---|---|---|
| IP01 2,048 resting stacks over 64 x 64 | 30.1 (repeat 30.1) | 24.0 | 18.8 | 12.7 | -33% |
| IP02 1,024 stacks in 8 x 4 blocks | 26.5 | 16.9 | 15.2 | 5.6 | -63% |
| IP03 512 stacks in water | 16.9 | 14.5 | 5.6 | 3.2 | -42% |
| IP04 2,048 stacks, 48 boats, 16 shulkers | 34.4 | 25.7 | 23.1 | 14.4 | -38% |
| IP05 hoe harvest of 4,096 wheat | 38.9 | 29.6 | 39.0 | 26.7 | -31% |
| IP06 50 trees felled | 20.2 | 18.1 | 14.7 | 10.6 | -28% |

- Harvest: 18.8 -> 20 ticks per second, ticks over 50 ms 401 -> 13.
- Each switch alone on IP01: A -4.1 ms, B -4.0 ms, C -0.4 ms. A and B overlap (B also spares the entity half).
- Less than expected: the estimate was 40 -> 20 to 23 ms after a harvest, measured 39 -> 27.
- What is left with all on (profile of IP05, about): water and lava checks with ItemPhysic 8 ms, movement 5, stuck check 2.7.

## Result with the fluid wait (run ip2, 2026-12-27, 21 windows, no failure)

Pile cost in ms, worked out as above; the empty scene takes 11.2. Defaults = A, B and D on, C off.

| Scene | All off | A and B | Defaults | Change off -> defaults |
|---|---|---|---|---|
| IP01 2,048 resting stacks | 20.2 (repeat 20.3) | 15.1 | 13.5 | -33% |
| IP02 1,024 stacks in 8 x 4 blocks | 18.4 | 6.9 | 5.9 | -68% |
| IP03 512 stacks in water | 6.2 | 4.6 | 4.7 | -25% |
| IP04 boats and shulkers | not usable | not usable | not usable | other work on the machine (load 5 to 8, 12:36 to 12:42) |
| IP05 hoe harvest | 44.0 | 30.2 | 25.7 | -42% |
| IP06 50 trees felled | 16.1 | 12.2 | 11.5 | -28% |

- D saves 4.6 ms after a harvest, 1.7 on IP01, 1.0 on IP02, 0.6 after the trees, nothing on items in water (they look every
  tick by design). Profiles agree: water and lava checks 4.3 -> 0.7 ms a tick on IP05, 2.8 -> 0.7 on IP01.
- Harvest: 18.2 -> 20 ticks per second, ticks over 50 ms 673 -> 9.
- C on top of the defaults on IP01: -1.3 ms (ip1 alone: -0.4). One window each, load 3.9 at the start of the defaults
  window, so not a firm gain; it stays off (R4).
- ip2 ran 1 to 5 ms slower than ip1 with all switches off, so compare columns inside a run, not between runs.
- Left after a harvest with the defaults (IP05 profile, about 17 ms of item ticks averaged over the scene): movement 5.8, stuck
  check 2.5, merging 1.0, fluids 0.7, ItemPhysic's rules and the rest 7.5.

## Bundling items in the same space (investigation, 2026-12-27; not built)

Question: "can items in the same space be combined for certain checks?" Numbers are estimates from the ip1 profiles.

| Form | What it does | Gain | Trade-off |
|---|---|---|---|
| Shared answers per block | items in one block ask once for "any block or fluid here" | dense pile about 2 of 4 ms left after D; spread pile or harvest (about one stack per block) none, the lookup costs as much as it saves | none for the player; more code |
| One leader moves the bundle | the others copy its movement | dense pile about 1 ms more | items differ in float, sink, weight, bounce and burn; pickup, hoppers, fans and magnets take single items, so bundles split all the time |
| One entity holds many stacks | a real loot bag | largest, clients too | every mod that looks for item entities misses the stacks inside |
| Sleeping items | a resting item stops its own checks until a block or fluid next to it changes, something pushes it, or a slow safety check (1 s) runs | any pile: about 5 to 6 of 8 to 9 ms left after D | hooks on block changes; a missed wake-up leaves an item hanging for up to 1 s |

Declined by the owner (R6).

## Running changes

- 2026-12-27: plan written; nothing built.
- 2026-12-27: A, B, C and their switches built and installed (Creative Atmosphere, Creative Devtools); perf plan `lootpiles` written and
  dry-run. Not booted yet.
- 2026-12-27 11:28 to 11:57: perf run ip1 (first boot with the fixes: no mixin or script error from them). Results above.
- 2026-12-27: `cachedRules` off by default; D (`restingFluids`) built and installed, not booted. Plan `lootpiles` now measures off, A+B
  and the defaults.
- 2026-12-27 12:18 to 12:56: perf run ip2 (first boot of D: no mixin error). Results above; bundling declined (R6).
- 2026-12-27 15:07 to 15:13: behavior runs r1227lp and r1227lp2, 88 of 91 comparisons pass; a fast boat passes over a lying item (D1).
