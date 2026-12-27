# Loot pile performance: open decisions

**Type:** decisions doc for [plan_item_piles.md](plan_item_piles.md). Only questions still waiting on the owner.

- **D1** (`performance-and-server #62`): a boat faster than about 8 blocks a second (ice) passes over a lying item without pushing
  it aside, because the item looks for boats only every 4th tick; at rowing speed and slower the overlap lasts 4 ticks or
  more (worked out, not run). Rec: accept. Alt: with `collidableOnly` on, resting items look for boats and shulkers
  every tick and only the block check waits; needs a new perf run. Answer:
