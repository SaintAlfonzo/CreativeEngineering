<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6b results: the Book of Tips (2026-12-29)

Built with `--offline`, not installed; nothing run in a game. Plan: [plan_1.4.0_leftovers.md](../../plan_1.4.0_leftovers.md).
Families and Patchouli facts: [tip_families.md](tip_families.md).

| Ruling | Row | State | What |
|---|---|---|---|
| L8, L12, L33 | `tooltips #29` | built | the loading screen tips as a Patchouli book: 17 families, "Tips by mod", "Disabled tips"; recipe, JEI entry, loot |
| L47 | `tooltips #29` | open | the tip texts still change: `python3 tools/gen_tip_book.py` writes the book again, and `check_all.py` (`tip_book`) fails until it is run |

## How it works

- **Generator:** `tools/gen_tip_book.py` reads the shipped `tips.json` files, `version_filter.json` and
  [tip_families.csv](tip_families.csv), and writes 182 files under `kubejs/assets/creativecompat/patchouli_books/`. A tip without a
  family stops it with the tip's id. `--check` compares, `--report` prints the counts.
- **Flags:** every page has a Patchouli flag, `tip_on_<id>` in its family and `tip_off_<id>` under Disabled tips. `TipBook.java`
  (Creative Compat) sets both from the loading screens' own check, once at login and then once a second, and loads the book again when one
  changed. That covers config edits, the first Nether or End visit and the operator level.
- **Open book:** Patchouli leaves an open book on the contents of the old load. `TipBook` opens it again at the same page after every load,
  Patchouli's own (`/reload`, F3+T) included.
- **Option:** `[tip_book] showDisabled` in `creativecommon-client.toml`, default on.
- **Item:** Patchouli's guide book with its own blue book model; no new art. JEI lists it through `jeichanges.js`.
- **Recipe** `creativecompat:shaped/book_of_tips`: the book in the middle, lapis top left and bottom right (one full diagonal), the diamond
  top right. The fourth end of the X stays empty, because the row names four items.

## Loot

Own pool in each table (`07_rules.js`), so nothing else gets rarer.

| Chance | Tables |
|---|---|
| 20 % | `minecraft:chests/stronghold_library`, `betterstrongholds:chests/grand_library`, `betterstrongholds:chests/library_md`, `betterdeserttemples:chests/library` |
| 30 % | `terralith:village/desert/library`, `terralith:village/fortified/library` (the forest ruins library is an alias of it), `mes:houses_books` |
| 2 % | `minecraft:chests/simple_dungeon`, every `betterdungeons:` table, every `philipsruins:chest/` table with "dungeon" in its name, `minecraft:chests/stronghold_corridor`, `minecraft:chests/stronghold_crossing`, `betterstrongholds:chests/common` |

Left out: `dustrial_decor:chests/dungeon` (its structures are village ones), librarian gifts (ruling L12).

## Counts

| State | In families | Tips by mod | Disabled tips |
|---|---|---|---|
| all visited, every switch on | 450 | 450 | 0 |
| new player | 393 (Nether 0, End 0) | 393 | 0 |
| all visited, every switch off | 397 | 397 | 53 |
| the same with `showDisabled` off | 397 | 397 | 0 |
| new player, every switch off | 344 | 344 | 49 |

- Pages per family: Basics 17, Travel 26, Seasons 22, Caves 29, Farming 27, Cooking 27, Potions 27, Animals 47, Monsters 20, Villages 10,
  Combat 28, Tools 19, Storage 15, Redstone 40, Building 39, Nether 29, End 28.
- The longest page has 12 of 16 lines, so none is split; 0 tips are missing. No state shows an empty category or an entry without its
  category. The line count is an estimate from font widths.

## Defaults taken, and where the build differs from tip_families.md

- `showDisabled` has its own section `[tip_book]`.
- Four names are shortened on the page, where the full one runs over the edge: Seasons and Weather, Tools and Magic, Storage and Labels,
  Building and Music. The full name is the first line of the category's text. "Spice of Life: Raspberry Pie" reads "SoL: Raspberry Pie".
- Page headings: the mod in a family, the family under "Tips by mod", "Switched off" under Disabled tips. Disabled entries are named
  "Off: <mod>"; the text starts with a red "Off:" and names the switch and its file.
- The first page of each entry is an empty page that never shows: Patchouli draws page 0 differently, and hidden neighbors would move it.
- Creative Compat outside the pack shows no empty book: Patchouli does not add the item itself, the pack's script does.
  So the book is in JEI but not in the creative menu.
- The two tips with a config number in their text show their fallback text.
- Flags are checked once a second, not by events.
- The two void air tips: "There is no air above the Nether roof" is in Travel and Maps (it is not held back until a Nether visit),
  "The End has no air" in The End.

## Files

- New: `tools/gen_tip_book.py`; `development/creativeCompat/`: `client/TipBook.java`,
  `data/creativecompat/patchouli_books/book_of_tips/book.json`; generated `kubejs/assets/creativecompat/patchouli_books/`;
  `tools/scratch_query/batches/r1229/`: `c_book_cans.qb`, `k_book.qb`
- Creative Common: `loadingtips/Tip.java` (`switchedOff`), `loadingtips/ClientTipReader.java` (`get`), `CommonClientConfig.java`
- Creative Compat: `CreativeCompat.java`
- Scripts: `kubejs/server_scripts/other/misc_mods.js`, `kubejs/client_scripts/jeichanges.js`, `kubejs/data/creativeloot/kubejs/loot/07_rules.js`
- `config/creativecommon-client.toml` (no copy of this file is kept in `configs_edited/`)
- Tools: `loading_tips_md.py`, `check_all.py`, `optional_ref_audit.py` (allowlist row for `book.json`), `generators.json`,
  `loading_tips_test/.../LoadingTipsTest.java`
- Docs: `feature_writeup/loading_tips_list.md` (generated again: 450 tips), `tip_families.md`, `tip_families.csv` (switches dropped, two tips
  added)
- Run r1229: `README.md` (steps 5d and 6b filled in), `o_old_before.qb`, `o_old_after.qb`, and `a_mixins.qb`: VOID-13 sent
  `/cdevreload creativeatmosphere`, which does not exist; it now sends `/cdevreload elements`

**Jars to install:** Creative Common, Creative Compat and Creative Loot, together; then a full restart.
**Before that:** `create_gravity-1.19.2-1.2.0-all.jar` is out of `mods/` but still in `server_mods/`; a server with the new Creative
Atmosphere refuses to start beside it.

## Tests

Headless, passed 2026-12-29: `gen_tip_book.py --check`, `test_loading_tips.sh` (2718), `tools/loot_tuning_sim.js` on six of the tables.
`check_all.py --fast --changed --code`: 129 run, 0 failed (its first run failed `optional_ref_audit` on `book.json`; Patchouli alone
reads that file, so it has an allowlist row now). The slow `test_frames`, `test_publish_pack` and `test_queue_rows` passed on their own,
`check_all.py --docs`: 7 run, 0 failed.

Written for run r1229, not run. All batches pass `qrun.py lint` with 0 errors.

| Test | Row | Boot |
|---|---|---|
| Recipe | LTP-63 | A3 |
| Loot | LTP-64 | A3 |
| JEI | LTP-65 | K0 |
| Landing page, Family, First visit | LTP-66 | K0 |
| Disabled tips, showDisabled | LTP-67 | K0 |
| Reload | LTP-68 | K0 |
| Step 5d: start, End pull, falls | ATM-83 to ATM-85 | A3 |
| Step 5d: bread cans; JEI; old cans | CP-37, CP-38; CP-39; SWP-39, SWP-40 | A3; K0; O1, O2 |
| Step 5d: refusal beside Create: Gravity | by hand, README | Z |

## Writeup lines to change

- `loading_tips.md`: a section on the book (families, flags, option, generator); the file belongs to another session now
- `creative_compat.md`: `TipBook`, the book's data folder; `creative_common.md`: `[tip_book] showDisabled`
- `creative_loot.md`: the three pools and their chances
- Test lists: LTP-63 to LTP-68, ATM-83 to ATM-85, CP-37 to CP-39, SWP-39 and SWP-40 in their owners;
  `testing/user_checks.md`: the look of the book

## Changelog values

- New: Book of Tips, every loading screen tip sorted by topic or by mod. Nether and End tips show after the first visit.
- Recipe: 1 book, 2 lapis lazuli, 1 diamond. Chests: 20 % in libraries, 30 % in librarian houses, 2 % in dungeons.
- Tips of switched off features are under Disabled tips; a client option hides them.

## Not verified

- Nothing ran in a game: the book opening, the reload with the book open, the look of the landing page at the pack's GUI scale, the JEI
  entry, the chests.
- The text height is an estimate, not a measurement on the screen.
- On a dedicated server the client reads its own copy of a common config, as the loading screens do; the server's switch can differ.
