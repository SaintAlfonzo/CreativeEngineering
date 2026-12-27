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

## Design

All three live in Creative Atmosphere, which owns the dropped-item physics (agent default, unconfirmed).
`creativeatmosphere-common.toml` gets `[itemPhysics] restingCheckTicks = 4` (1 = every tick, the old behavior) and
`collidableOnly = true` (agent default, unconfirmed).

**Resting item** (agent default, unconfirmed): speed close to zero and position unchanged since its last check.
Anything that moves it (water, a piston, an explosion, a throw) is checked again that tick. Checks are spread over
ticks by entity id. An item found stuck is checked every tick until it is free.

- **A, collidable entities only.** Keep, per level, the entities that can block an item: those whose class overrides
  `canBeCollidedWith` or `canCollideWith` (boats, shulkers, some modded ones), added on join and removed on leave.
  A dropped item's stuck check and movement test only those. The result of the stuck check follows the resting rule.
- **B, block check.** The same mixin on the `noCollision` call in `ItemEntity#tick`: a resting, unstuck item reuses
  its last answer for up to 4 ticks. Effect: a block placed on an item pushes it out up to 0.2 s later.
- **C, our own code.** Cache on the item entity what `ItemPhysicServerMixin` works out every tick (burn or not, float
  or sink, skim, curse levels), for up to 4 ticks or until the stack changes; look the two curse enchantments up once.
  The `hurt` hook and the movement physics (floating, skimming, weight) still run every tick. ItemPhysic's own fluid
  scan is not touched. Effect: a tag, name or enchantment change on a lying item, or lava reaching it, counts up to
  0.2 s later for the burn and float decision.

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 | `performance-and-server #61` (A), `performance-and-server #62` (B) | agent | no | not run | none |
| 2 | `performance-and-server #63` (C) | agent | no | not run | none |
| 3 | all three: rerun C12 and W18-tree of the performance plan `followup`, old jar against new | agent | no | not run | owner asks for a run |

Expected, from the profile and not measured: A up to 12 ms, B about 5 ms, C a few ms; 40 ms down to about 20 to 23 ms.

## Checks at build

Headless: a test of the resting rule (moved, stuck, age of the cached answer). In game: an item under a placed block
pops out; items in a boat and on a shulker behave as before; an item thrown into lava and fire burns or survives as
before; a floating item still floats.

## Running changes

- 2026-12-27: plan written; nothing built.
