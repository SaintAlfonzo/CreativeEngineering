<!-- SPDX-License-Identifier: GPL-3.0-only -->
# 1.4.0 leftovers: open decisions

**Type:** decisions doc for [plan_1.4.0_leftovers.md](plan_1.4.0_leftovers.md). Only questions still waiting on the
owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

No open questions (2026-12-29): every question is a ruling L2 to L52 in the plan. This file stays for reuse.

## Agent defaults (unconfirmed)

Taken in step 6b (Book of Tips, 2026-12-29); say so to change one:

- **LA1** The book is in JEI but not in the creative menu.
- **LA2** Recipe layout: the book in the middle, lapis top left and bottom right, the diamond top right.
- **LA3** Four family names are shortened on the page: Seasons and Weather, Tools and Magic, Storage and Labels, Building and Music.
- **LA4** Tips of switched off features are listed under "Disabled tips"; the client option `[tip_book] showDisabled` (default on) hides them.

Taken in step 8 (test runs, 2026-12-29):

- **LA5** Cold lowers void air damage as it lowers drowning and most other damage: 5 % at chilly, 10 % at cold, 60 % at freezing. In the End a hit is
  therefore 1.8 to 2 instead of always 2.
- **LA6** Honey cans and other healing or curing cans can only be eaten below full hunger, like ordinary food (powdered milk always). A vanilla honey bottle can
  be drunk at any time.

Taken for the owner's notes on the pictures (2026-12-30, L51 and L52):

- **LA7** "The end of render distance" of the Nether fog is the end of what is drawn: 12 chunks with Distant Horizons (its Nether distance in the pack), else the
  render distance. With Distant Horizons and render distance 8 the fog is therefore full at 12 chunks as before, not at 8.
- **LA8** Tips by mod is sorted by topic, with each topic in bold above its tips, since several topics now share a page.
- **LA9** The wild crop count (CR-132) changed no rate. Wild rice is about as common as carrots (ruling: four times as common), and morels, inky caps and
  mushroom colonies stand about once in 3000 chunks. Say if rice or the mushrooms should be raised (`wild-crops #27`).
