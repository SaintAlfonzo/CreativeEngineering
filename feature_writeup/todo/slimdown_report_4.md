# Process slim-down: session 4 report (user checks, texture sources)

Date: 2026-12-01. Prompt: [prompt_process_slimdown.md](prompt_process_slimdown.md), "Session 4" and "Hand-over". Run
unattended (owner, 2026-12-01): textures whose source was not found are kept and listed below, no source guessed.

| Measure | Before | After |
|---|---|---|
| UI and tooltip checks in one doc | 0 (spread over writeups, briefs and 3920 `.qb` rows) | 1052 in [user_checks.md](../testing/user_checks.md), 101 family headings |
| Writeup and brief test lines read / UI or tooltip | 3452 / 787 | - |
| Old `.qb` rows read (git `819129056^`) / client or owner rows on UI or tooltips | 3920 / 369 | - |
| Checks dropped: duplicates (same text, or a writeup test a queue row quotes) | - | 72 |
| Checks dropped: removed or superseded features (`@superseded`, struck, "removed" sections) | - | 18 |
| Checks dropped: harness self-tests (`run_captures.py`, `qrun.py`, `assert_screen` rows) | - | 8 |
| Checks not carried: no TODO row and no writeup to link (git history only) | - | 6: CQ-PRI-01, -03, -04, CQ-PTH-04, CQ-CAT-02, CQ-JB-01 |
| Checks under "Unsorted" (writeup link, no TODO family found) | - | 12 |
| scratch-test skill: queue-row steps | Part A (5 steps), queue plan, write-back | removed; Part A = tests and run batches; 336 lines (373) |
| `sources.csv` rows | 75 | 315 (240 backfilled) |
| Own textures with no row that are not pixel copies (backlog) | 333 | 0 open, 93 listed in [source_unknown.csv](../texture_sources/source_unknown.csv) |
| Texture commit check | none | `texture_provenance.py --commits`, check_all `texture_rows` (fast, git only) |
| CLAUDE.md | 109 lines | 117 (process note, 5 lines; texture pointer in "Done means") |

## What changed

- [user_checks.md](../testing/user_checks.md): one line per check (what to open or hover `->` expected result | row id
  or writeup link), grouped by TODO family in `todo.csv` order with the category in brackets. Run results inside
  the source text (`PASSED 2026-..`, `[never run]`, struck parentheses) were cut. Collector: a one-off script (not
  kept); rules: UI words (tooltip, hover, JEI, GUI, screen, menu, WTHIT, HUD, overlay, tab, ...) in writeup and brief
  test lines (`- [ ] **ID**`, plans and run docs skipped) and in client (`CQ-`) or `@owner` queue rows; row id from
  the TODO `queue` and `log` fields, else the writeup of the test prefix (test_prefix_index.md section 3).
- Skill `scratch-test`: no standing queue; a live check is a writeup test plus the row's `tests` tier (UI ones also in
  user_checks.md); batch rows are written only for an owner-asked run, under `tools/scratch_query/batches/`; write-back
  is `todo.py log`. The `doc-pass` agent text matches. `qplan.py` / `qrun.py playtest` still read the removed rows
  folder; the skill no longer calls them (not changed: runner code).
- `tools/texture_provenance.py`: `--commits [BASE]` FAILs on a texture added or changed after 819129056 (commits,
  working tree, untracked) without a `sources.csv` row, copies included; `--backlog` lists own textures with no row
  that are not pixel copies, from the ledger; `--write` and the check print both counts. Tested with a temporary copy
  under `kubejs/assets/` (FAIL), then removed (OK).
- Backfill rule (no texture changed): a row only when the ledger's pixel test (or a sibling's accepted source, same
  folder) is a recolour or light edit (consistency 0.85 or more) AND either the texture shares 30 percent or more of
  its pixels with the source, or the names match (same name, name ends with the source name, one part differs, or the
  item part of the name is in the source name; opaque squares only on same name or a shared last part), or the
  source is named in texture_sources.md section 5 (cornmeal, cucumber noodles). Origin and status stay as the ledger
  had them (mostly `unknown` / `confirm`); tool left empty, note "tool not recorded, owner to say (textures/tools #4)".
- Pixel copies (2222 own textures with no row) are not backfilled: the ledger names each one's upstream file. New
  copies need a row (commit check).
- [texture_sources.md](../texture_sources.md) section 1 and history; CLAUDE.md "Preferences" texture rule now says
  every new or altered texture (copies too).
- No TODO row added (sessions 1 to 3 added none for the slim-down) and no changelog bullet (dev-only).

## Textures with no source found (kept, owner to say)

All 93 are in [source_unknown.csv](../texture_sources/source_unknown.csv) with the pixel lead, if any.

| Folder | Files |
|---|---|
| CD member barbeques `barbequesdelight/textures/block` | acacia, birch, crimson, dark_oak, jungle, mangrove, oak, spruce, warped `_tray` (leads: Extra Delight crate bottoms, Every Compat sprites) |
| CD `creativedelight/textures/block/culture_block` | beef, cod, mutton, pork, poultry, rabbit, salmon `_culture_block` |
| CD `creativedelight/textures/item` | cake_pan, culture_beef, culture_cod, culture_mutton, culture_pork, culture_poultry, culture_rabbit, culture_salmon, frosting, powdered_sugar, sample_syringe, wooden_bucket |
| CE `creativeengineering/textures/block/dust_pile` | aluminum, brass, cast_iron, constantan, copper, diamond, electrum, gold, iron, lead, nickel, rose_gold, silver, steel, uranium, zinc `_dust_pile` (lead: IE metal_dust_electrum) |
| CE `creativeengineering/textures/block/plate_block` | aluminum, constantan, electrum, lead, netherite, nickel, silver, steel, uranium, zinc `_plate_block` |
| CE `creativeengineering/textures/item` | amethyst_dust, amethyst_lens, brass_grit, cast_iron_grit, zinc_grit (lead: IE fertilizer), creosote_soaked_sawdust, rose_gold_rod, wood_pellets |
| Creative Equipment `gui` | bone, dragon, echo, elementium, faraday, felsic, manasteel, manaweave, prismarine, slime, terrasteel, wither `_tint` |
| Creative Equipment `item` | air_brake, faraday_glove |
| Creative Magic `block` | dark_fire_0, dark_fire_1 |
| Exposure Backport extras `item` | camera_bag_dyable, camera_bag_outline_leather |
| `kubejs/assets/create_confectionery/textures/items` | gingerdough |
| `kubejs/assets/felsic_gear/textures/blocks` | felsic_block |
| `kubejs/assets/lightmanscurrency/textures/item` | coin_diamond, coin_emerald, coin_gold, coin_iron (leads: Create Numismatics coins) |
| `kubejs/assets/minecraft/textures/gui/title/background` | panorama_0 to panorama_5 |
| `kubejs/assets/vintagedelight/textures/block` | oat_stage0 |

## Checks

- `python3 tools/slimdown_check.py textures`: OK (240 backfill rows, each source found on disk; backlog 0 open, 93
  listed; 1052 checks, every row id in `todo.csv` and every link resolves; no queue-row step left in the skill).
  `slimdown_check.py rules`: OK (CLAUDE.md 117 lines).
- `python3 tools/texture_provenance.py --write`: see the hand-over for the result line.
- `python3 tools/check_all.py --fast`: see the hand-over.

## Spot-check sample (seed 20261201)

User checks:

| Check | Links to | Source |
|---|---|---|
| CQ-DRK-01 JEI the new teas and juices, hover the renamed drinks -> 14 sprites, new names | `food/drinks #8` | DRK.qb at 819129056^ |
| CQ-LTP-08 join the server -> bar on the connecting and terrain screens, same tip | `ui/loadingtips #1` | LT.qb at 819129056^ |
| CR-65 WTHIT "Crop progress" off -> the added lines go too | crops.md | crops.md test list |
| EF-22 drink a Beer -> Intoxication icon on the HUD and in the inventory | effects.md | effects.md test list |
| PL-10 tableware on a coaster -> own small 3D model each, right click takes them back | placeable_food.md | placeable_food.md test list |
| CQ-RPI-58 eat A, B, A; hover each grid cell -> contribution lines, struck older meal | `food-tuning #17` | RP.qb at 819129056^ |
| RC-56 cooked inputs: fried rice, baked cod stew, chicken soup, mushroom rice need cooked ingredients | recipes_cooking.md | recipes_cooking.md test list (run result cut) |
| CQ-SWL-01 open world `Workspace`, open a chest with a Reach or Phantom Bane potion -> no hang | `creativedelight/swappers #4` | SWL.qb at 819129056^ |
| EF-13 JEI fluid list -> Long Reach, Magic Resistance, Intimidation potion fluids | effects.md | effects.md test list |
| CQ-FF-04 JEI uses of potato slices and sliced sweet potato -> slots cycle both | `dishes/ingredients #28` | FF.qb at 819129056^ |

Backfilled texture rows (file <- source; why):

| File | Source | Why |
|---|---|---|
| CD `item/canned_glow_berry.png` | CannedGoods-1.19.2-3 `items/canned_glow_berries.png` | recolour, 62 percent shared pixels |
| `kubejs/assets/vintagedelight/textures/block/oat_stage7.png` | Fancy Crops v1.2 zip `block/wheat_stage7.png` | recolour, one name part differs |
| CD `item/mango_juice.png` | FarmersDelight-1.19.2-1.2.4 `item/melon_juice.png` | recolour, 58 percent shared |
| CD `item/canned_melon.png` | CannedGoods-1.19.2-3 `items/canned_melon.png` | recolour, 66 percent shared |
| CD `item/hawberry_juice.png` | FarmersDelight-1.19.2-1.2.4 `item/melon_juice.png` | recolour, 58 percent shared |
| CD `item/canned_strawberry.png` | CannedGoods-1.19.2-3 `items/canned_glow_berries.png` | edited (3 px off), 56 percent shared |
| CD `item/canned_pumpkin.png` | CannedGoods-1.19.2-3 `items/canned_melon.png` | recolour, 54 percent shared |
| CD `block/dough_block/cookie_dough_block.png` | create_compressed-2.0.0 jar `block/dough_block.png` | edited (7 px off), name ends with the source name |
| `kubejs/assets/vintagedelight/textures/block/oat_stage4.png` | vanilla (DecompiledMods/minecraft) `block/wheat_stage4.png` | recolour, one name part differs |
| `kubejs/assets/vintageimprovements/textures/item/constantan_spring.png` | vintageimprovements-1.19.2-0.2.0.3 jar `item/zinc_spring.png` | recolour, one name part differs |
