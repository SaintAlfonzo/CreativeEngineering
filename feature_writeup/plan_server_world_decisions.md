<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Server world: open decisions

**Type:** decisions doc for [plan_server_world.md](plan_server_world.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

SWR-D1 to SWR-D4 are answered (SWR-6 to SWR-9).

## SWR-D5: does the world border grow from 5,000?

"need a 8-10k radius" (2026-12-30) came with the seed pictures, after "5k is a good radius" for the border. Pictures now show 10,000 blocks to each side; the
border stays at 5,000 until this is answered. Estimates at the laptop's speed, Overworld only, without Distant Horizons' files; ten whole backups have to fit
into 80 GB.

| Border | Pregeneration | World | Ten backups |
|---|---|---|---|
| 5,000 | 11 h | 2.4 GB | 25 GB |
| 8,000 | 28 h | 6 GB | 60 GB |
| 10,000 | 43 h | 9.4 GB | 94 GB, so the oldest are deleted early |

- **a (rec):** 8,000. Room for a whole continent, and ten backups fit.
- **b:** 10,000, with fewer backups kept or more space for them.
- **c:** 5,000 stays; the larger radius is only for the pictures.

Answer:
