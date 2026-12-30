<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Server world: open decisions

**Type:** decisions doc for [plan_server_world.md](plan_server_world.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

## SW-D1: may players receive the pregenerated distant terrain?

Today Distant Horizons' generator is off on servers (`serverGeneration = false`). With that setting the server also refuses to hand out distant
terrain it already has, so a pregeneration would be invisible to players (plan section 1; read in the code, not run).

- **a (rec):** generator on for the final world, limited to the pregenerated area. Players get the whole area; nothing new is generated.
- **b:** stays off. No cost, and players see far terrain only where they have been; Distant Horizons' pregeneration is then skipped.

Answer:

## SW-D2: where is the world border?

Time and size grow with the square (plan section 5, estimates from the laptop): 2,000 blocks from the center 1.7 h and 0.4 GB; 5,000 blocks 11 h
and 2.4 GB; 10,000 blocks 43 h and 9.4 GB.

- **a (rec):** 5,000, decided for good after the trial shows the real server's speed.
- **b:** 10,000.
- **c:** another number.

Answer:

## SW-D3: how many seeds go into the trial, and how large?

With the preview tool most seeds are sorted out by picture, so the trial only needs the finalists.

- **a (rec):** 4 dimensions, 1,000 blocks from the center: about 26 minutes each on the laptop's speed.
- **b:** 8 dimensions, 1,000 blocks: about 3.5 hours together.
- **c:** 4 dimensions, 2,000 blocks: about 7 hours together.

Answer:

## SW-D4: whole or changed-files-only world backups?

Simple Backups copies the whole world every 2 hours now. A pregenerated world is large from the first day, and most of it never changes.

- **a (rec):** only changed files, with a whole copy once a week. Small and quick; restoring needs the last whole copy and the ones after it.
- **b:** whole copies as now, with fewer kept or more space. Each one can be restored alone; at 5,000 blocks each is a few GB.

Answer:
