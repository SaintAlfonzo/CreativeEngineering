# Pack layout

Moved out of CLAUDE.md 2026-12-01 (process slim-down session 1). Read before working in an unfamiliar part of the repo.

- `kubejs/startup_scripts/` (items, rules), `server_scripts/` (recipes, `_lib/` dump commands), `client_scripts/`.
  `generation_scripts/` = generated data, `exported/` = game dumps (large; grep, never read whole). `data/` =
  datapack files.
- `development/` = in-tree mods: `creativeCommon` (the shared core, mod id `creativecommon`), `creativeEngineering`
  (machines and engineering, mod id `creativeengineering`), `creativeEquipment`, `creativeMagic`, `creativeLabels`,
  `exposureBackport`, the carved Creative jars (`creativeCompat`, `creativeAtmosphere` (world physics and
  temperature, split from Compat; [creative-elements-split](creative-elements-split.md)), `creativeAtmosphere`,
  `creativeDevtools`), and three bundles: `creativeWorldgen` (worldgen and fauna; members More Mooblooms and Baby Mobs), `creativeDelight` (food;
  its ports and repacks, Veggies, Vintage, Fungi, Miner's and Display included, are members in `members/`) and
  `creativeBrewing` (brewing, alcohol, potions; nests the Vinery and Brewin' ports, `members/vinery`,
  `members/brewin`). Root `settings.gradle` + `build-logic/` build them all.
- Shared helpers (`neoCraftHelper.js`, `tag_helper.js`, `compost.js`, `trade_helper.js`) and the dicts
  (`_lib/item_dict.js` and siblings) live in Creative Common's jar (`src/main/resources/kubejs_startup/creativecommon/`,
  loaded before `startup_scripts/`); its server and client helpers are in `kubejs/data/creativecommon/kubejs/_lib/`
  and `kubejs/assets/creativecommon/kubejs/_lib/`, copied into the jar.
- `tools/*.py` = generators, listed in `tools/generators.json` and run in game with `/cdevgen`. `/dumpall` refreshes
  the dumps they read. `build_deploy.py` stages releases into `deploy/`.
- `mod_sides.md` = client/server side of every jar (add a row for each new mod). `configs_edited/` = backup of every
  hand-edited config. `feature_writeup/` = feature docs; `feature_writeup/agent_notes/` = subsystem notes (table of
  contents: [README.md](README.md)).
- Debugging an in-game symptom: grep `logs/latest.log` first (`Error occurred while handling event`, the mod or
  feature name) before reasoning from code. It is the real log of the owner's play.
- **Data pack order (Forge 43.3.9, lowest first; read it from `DataPacks` in a world's `level.dat`):** `vanilla`, one
  `mod:<id>` pack per jar (nested members included) in mod load order, then the built-in packs our jars add, by id
  (`creativedelight:mods/<mod>`, `miners_upstream_data`, `vinery_upstream_data`), then `kubejs/data`. So a jar's own
  `data/` never beats a port's `*_upstream_data` pack: a file moved from `kubejs/data` into a jar must also be left out
  of the port's translator. To beat a member's own copy use Creative Delight's `packs/mods/<member id>/`.
