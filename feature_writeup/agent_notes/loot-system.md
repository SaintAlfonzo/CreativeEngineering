# loot-system

> LootJS 2.9.1 scaffold (global.LOOT), pre-roll 05_tuning/07_rules, loot_catalog via loot_breakdown.py

Reference: [loot.md](../loot.md); script API and LootJS 2.x cheatsheet:
[readme.md](../../kubejs/data/creativeloot/kubejs/loot/readme.md); catalog: [loot_catalog/](../loot_catalog/README.md).

Read before touching code:

- Pre-roll (`05_tuning.js`, `07_rules.js`) first; LootJS only for what it can't reach (owner preference).
- LootJS is post-roll: it never changes a weight. Filter on loot type, not path.
- Overriding a vanilla table (jar or `kubejs/data`) silently kills other mods' code injections into it;
  `genericLootTables` edits don't.
- `modify` on an unknown id creates an empty table and forces the type to `minecraft:generic`.
- Re-run `gen_loot_config.py` (and `loot_breakdown.py`) after mod changes. Other traps: [loot.md](../loot.md) 3.9.
- Goal behind the catalog: the owner wants own loot tables replacing every naturally spawning container's table
  ([loot.md](../loot.md) section 7).

See also [structure-gen-framework](structure-gen-framework.md) (same generator -> editable JSON -> apply pattern).
