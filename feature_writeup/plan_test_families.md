# Test families plan (2026-12-08)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record of the scratch test family tags; any agent
working on it adds to it. Row status and row text stay in `todo.csv`: link row ids. Row text stays in the `.qb`
batches. Driver and row rewrite work stays in [plan_scratch_testing.md](plan_scratch_testing.md).

Rows: `python3 tools/todo.py find --plan plan_test_families.md --open`. Open decisions:
[plan_test_families_decisions.md](plan_test_families_decisions.md).

## Owner rulings

| # | Item (owner's words) | Ruling | Date | Source |
|---|---|---|---|---|
| TF-1 | "organize and mark tests into a new set of 'test family' tree-like tags: top row is client/server" | Every scratch row in use (not superseded) gets one family path, `client/...` or `server/...` first | 2026-12-08 | chat 2026-12-08 |
| TF-2 | "families should be grouped by similarity of tests, not similarity of concepts" | Branches below the domain level group rows that run alike (setup, world, verbs, checks); the owner's category list is an illustration | 2026-12-08 | chat 2026-12-08 |
| TF-3 | Family + feature tags | One `family` path per row for batching, plus one or more `feature` tags for "run the X tests" prompts | 2026-12-08 | chat 2026-12-08 |
| TF-4 | Tags in the .qb rows | `@@family` / `@@feature` on the section, `@family` / `@feature` on a row to override; the tree and its descriptions in one file in `tools/scratch_query/` | 2026-12-08 | chat 2026-12-08 |
| TF-5 | Review the tree first | The proposed tree, with counts and examples, goes to the owner before any row is tagged | 2026-12-08 | chat 2026-12-08 |
| TF-6 | "build the tags needed for them, and pass them to the running agent to update" | Rows in batches a live run owns: tags written to a file and sent to that runner, which applies them at its step boundaries | 2026-12-08 | chat 2026-12-08 |
| TF-7 | "automatically added to when a test is written" | Lint requires a known family on new sections; the scratch-test skill's row format names the fields | 2026-12-08 | chat 2026-12-08 |
| TF-8 | "write tests for items that are just drafts" (excluding the food, farming and Raspberry Pie rows of r1208fr) | Draft rows get steps; drafts for unbuilt features stay drafts with the reason | 2026-12-08 | chat 2026-12-08 |
| TF-9 | D1: method, then domain | Level 2 is how the rows test (`data`, `load`, `blocks`, `player`, `entities`, `jarsets`, `worldgen`; client `jei`, `tooltips`, `world`, `screens`, `input`, `load`), level 3 the domain | 2026-12-08 | chat 2026-12-08 |
| TF-10 | D2: Nether and End their own branches | `server/nether/<method>`, `server/end/<method>` | 2026-12-08 | chat 2026-12-08 |
| TF-11 | D3: `server/setup` | Helper rows are tagged `server/setup` | 2026-12-08 | chat 2026-12-08 |
| TF-12 | D4: feature tags optional | Writeup doc names; lint warns when a row has none | 2026-12-08 | chat 2026-12-08 |
| TF-13 | D5: "recc" | SQ-MND-59 is an absence check (no cup ids, no recipes) | 2026-12-08 | chat 2026-12-08 |
| TF-14 | D7: "pregenerate 1536" | SQ-WG30-C02 pregen radius 1536 blocks (was 1000, DF13); census radius stays 96 chunks. The census builds starts itself, so counts do not depend on the pregen | 2026-12-08 | chat 2026-12-08 |
| TF-15 | D8: "keep code" | Camera Stand control ends out of reach and 100 blocks is the shot range; writeup, EX-18 and CQ-EX-05 reworded. The remote camera stand idea is `exposure-port #1` | 2026-12-08 | chat 2026-12-08 |
| TF-16 | D6: "id like di beds to handle cat revival, but all the cat effects from cozy cats death and revival should be ported to di as well" | `bedRevivalEnabled` stays false; cozy_cats D1 and D10 changed; SQ-CIC-02 is a draft until the port (`mod-integration #6`) is built | 2026-12-08 | chat 2026-12-08 |

## Order

| Step | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|
| 1 Plan, decisions doc, TODO row | `generators-and-tests #55` | agent | 2026-12-08 | none | none |
| 2 Proposed tree from the rows | `generators-and-tests #55` | agent | 2026-12-08 | approved (TF-9 to TF-12) | none |
| 3 Format, tree file, lint, qrun filter, skill text | `generators-and-tests #55` | agent (impl) | 2026-12-08 | offline tests pass (qfamily 35, queue rows 29/29, qprecheck) | none |
| 4 Tag every row; tags for r1208fr to its runner | `generators-and-tests #55` | agent, r1208fr runner | 2026-12-08 | `qfamily.py check`: 4,786 live rows, 0 without a family | none |
| 5 Steps for the drafts | `generators-and-tests #55`, `generators-and-tests #56` | agents (3, by file) | 2026-12-08 | lint 0 E in every edited file; no row run yet | D5 to D8 |
| 6 Docs, commit | `generators-and-tests #55` | agent | 2026-12-08 | none | none |

## Family tree (TF-9 to TF-12)

Built from the 4,786 rows in use (latest copy of each id, superseded left out) by reading each row's steps, not its
section. Counts are from the first automatic pass; rows are placed one by one when they are tagged.

How a row is placed: side from the id (`SQ-` server, `CQ-` client). Server rows: helper rows -> `setup`; perf rows ->
`perf`; rows run in the Nether or End -> that dimension, then method; fresh-world rows -> `worldgen`, then what they
check; every other row -> its method, then its domain. Client rows: what is looked at, then domain.

| Level 2 | How the rows test | Rows | Level 3 |
|---|---|---|---|
| `server/data` | Reads only: recipes, tags, registry, loot tables, item NBT; no world needed | 673 | domain |
| `server/load` | Boot and script log lines only | 498 | domain |
| `server/blocks` | Placed blocks on the superflat, block states, tick warp, random ticks | 655 | domain |
| `server/player` | perfBot uses, eats, breaks, attacks, holds; inventory and hunger reads | 781 | domain |
| `server/entities` | Summoned mobs and items in the world, drops, kills, AI | 328 | domain |
| `server/jarsets` | Mod sets, restarts, multi-boot, old saves, config carry-over | 350 | domain |
| `server/worldgen` | Fresh normal worlds: locate, pregen, census, layer dumps | 584 | `structures` 228, `features` 241, `weather` 79, `biomes` 36 |
| `server/nether` | Runs in the Nether | 73 | method |
| `server/end` | Runs in the End | 47 | method |
| `server/perf` | Tick and load cost; run alone | 76 | none |
| `server/setup` | Helper rows (gamerules, forceloads, bots), not tests | 73 | none |
| `client/jei` | JEI pages, search, recipe screens | 150 | domain |
| `client/tooltips` | Tooltips, WTHIT lines, names | 137 | domain |
| `client/world` | Placed blocks, held items, models, renders, ponders | 211 | domain |
| `client/screens` | GUIs, menus, HUD, config screens, toasts | 86 | domain |
| `client/input` | Keys and player movement | 32 | domain |
| `client/load` | Client boot, world join, client jar sets | 32 | domain |

Domains (level 3): `food` (cooking, eating, jars, cans, drinks, food processing), `farming` (growing, in-world plant
and animal husbandry, nests, composting), `effects`, `gear`, `mobs`, `gameplay` (movement, item physics, melting,
temperature, portals, storage, corpses, trash slot), `tech`, `loot`, `worldgen`, `interface`, `pack` (splits,
namespaces, devtools, publish).

Selecting: a path or a glob, so both axes work: `--family server/player` (every perfBot row), `--family '*/*/food'`
(every food row, server and client), `--feature raspberry_pie`.

Feature tags: the writeup doc names (`raspberry_pie`, `hearth_and_harvest`, ...), 151 in use, taken from the
section's sources and links, else the most common one of the code. 209 rows have none (mixed wave batches, setup rows).

## Draft rows (step 5)

72 drafts outside r1208fr's files: 46 written (steps untested: expect text fixes on their first run; each agent listed
what a first run must confirm in its report, summarized in the batch rows' own text), 3 turned owner rows (CQ-ST-14,
CQ-CWG-12; CQ-LO-01 stays a draft: needs owner), 1 retired (SQ-WG30-D03, `@superseded` by the accepted-flooding ruling
in [plan_dated_fixes.md](plan_dated_fixes.md) 2.1). 25 stay drafts with a one-line reason; the verbs they need are
`generators-and-tests #56`:

| Missing piece | Rows |
|---|---|
| Give a mob a walk target | SQ-MT-15, SQ-MT-16 |
| A bot that fishes, or a loot roll with luck and player context | SQ-FP-03 |
| A bot takes a villager trade | SQ-FX-02 |
| Set a backpack upgrade tab | SQ-FX-03 |
| A bot answers the `shocked_use` channel | SQ-ELB-06 |
| Read a powered wire row / the IE wire network | SQ-ELB-13 |
| Fill a Cosmetic Armor slot | CSW-37 |
| Read the keg's client update tag | CSW-53 |
| IE mixer recipe lookup (`/zsa mix`) | SQ-PO-05 |
| Pair-mode server restart with a client rejoin | CQ-EX-06 |
| Hover a JEI recipe slot or tank | CQ-TT-13 |
| Click a plugin toggle entry, or relaunch the client in a batch | CQ-WL-02 |
| Hold a mod key mapping | CQ-STL-06 |
| Create schematic deploy and load | CQ-TT-17 |
| A scratch Creative Common jar without the two chat mixins | CQ-TPF-60, CQ-TPF-61 |
| Fixtures to work out per screen first | CQ-TT-14, CQ-TT-15 |
| A normal-world client section (one-biome void world) | CQ-WE-01, CQ-WE-03 |
| Owner: Distant Horizons far LODs | CQ-LO-01 |
| Owner ruling (D5) | SQ-MND-59 |
| Not built (G7.1 proposal methods) | none: SQ-MELT-P2 was written, the two methods are config keys now |

## Running changes

- 2026-12-08: replaces the earlier scratch-sets grouping of the same day (its CSV deleted, never committed). Plan
  written; step 2 started.
- 2026-12-08: step 2: proposed tree above; 4,786 rows in use (822 of them only in the older batch files without
  sections, which the queue loader skips). Waiting on D1 to D4.
- 2026-12-08: D1 to D4 answered with the recommendation (TF-9 to TF-12); step 3 started.
- 2026-12-08: step 3 built: `@@family` / `@@feature` in qrows.py and qrun.parse, `tools/scratch_query/qfamily.py`
  (tree, select, suggest, fill, check), `families.csv`, `family_maps.csv`, lint `family` (E) and `feature` (W),
  `qrun.py run|client --family --feature`, check_all `family_tags`, tools/test_families.sh, scratch-test skill part A
  and B2. `select --open` reads verdict files at two depths only (qplan.history walks every world: 3 min -> under 1 min).
- 2026-12-08: step 4: `qfamily.py fill --apply` on 819 files; the 24 files of r1208fr went to its runner as
  [briefs/test_families_r1208fr_tags.csv](briefs/test_families_r1208fr_tags.csv) (TF-6) and it applied them.
  The runner's live drive stopped once at a step start ("unknown section field @@family": its driver had loaded the
  old qrows.py); resumed, gotcha in the scratch-test skill's gotchas.md. A tag edit under a live drive needs
  `drive stop` at a row boundary, the edit, then `drive resume`.
- 2026-12-08: step 5 started: 72 drafts outside r1208fr's files (1 draft in its files left to it), split by file
  over three agents.
- 2026-12-08: step 5 done: 46 drafts written, 25 left (table above), 3 owner rows, 1 retired; lint 0 E in all 23 edited
  files (MELT.qb keeps 420 older dead-id E on rows outside this work). Open questions D5 to D8. `qfamily.py check`: 4,785
  live rows, 0 without a family.
- 2026-12-08: D5, D7, D8 answered and applied (TF-13 to TF-15); D6 stays open (the answer was tentative and does not
  match the records).
- 2026-12-08: D6 answered (TF-16); no open decisions.
