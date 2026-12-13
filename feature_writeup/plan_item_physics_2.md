<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Item physics 2 plan (2026-12-04)

**Type:** plan ([layout.md](todo/layout.md) type b). The running record for building the item physics rulings of
2026-11-28 to 2026-12-04. Row status and text stay in `todo.csv`; how the feature works stays in
[item_physics.md](item_physics.md) (updated at plan finish).

Rows: `python3 tools/todo.py find --plan plan_item_physics_2.md --open`. Open decisions:
[plan_item_physics_2_decisions.md](plan_item_physics_2_decisions.md).

## 1. Order

| Step | Work | Rows | Who | Built | Run state | Blocker |
|---|---|---|---|---|---|---|
| A | Family rework and generator: lavaproof rename, storage forms, code fire-resistant items, coral, sculk, purpur, specials, per-mod families, lava survivors narrowed (P7), Botania tools (P5); then the long-tail proposal CSV | `item-physics #14`, `#15` | agent (tools, KubeJS tags) | 2026-12-04 | not run | none |
| B | Burn and motion in Creative Compat: timed transforms, drinks, glass paths, glint items, tool salvage, heavy lava survivors dip then rise, skim surfaces (R30); glass furnace recipes | `item-physics #16`, `#13`, `#12`, `#17` | agent (Java, KubeJS) | 2026-12-04 | not run | none |
| C | Lava movement in Creative Common: Lava Swimmer, base lava speed, lava mobs (P10) | `items/item-physics #7` | agent (Java) | 2026-12-04 | not run | none |
| D | Remove the D&D gilded rose tools and excavation drill (P6) | `item-physics #19` | agent (KubeJS) | 2026-12-04 | not run | none |
| E | Compat and Common rebuild, install, checks, commit | all | agent | 2026-12-04 | not run | A to D |
| F | Owner edits the long-tail CSV; overrides and a rerun | `item-physics #15` (left the plan 2026-12-09) | owner, then agent | proposals 2026-12-04 | not run | moved out (owner, 2026-12-09) to [plan_item_physics_3.md](plan_item_physics_3.md) |
| G | Writeup, tests, changelog bullet | all | agent | 2026-12-09 | not run | none |
| H | P11, P13, P16 to P24: `gem` family, lava walkers, item damage sources, glass recipes (furnace, smoker, kiln, washing), fan blasting count | `item-physics #13`, `#14`, `#17`, `items/item-physics #7` | agent (tools, Java, KubeJS) | 2026-12-09 | not run | none |

## 2. Rulings (owner, 2026-12-04, AskUserQuestion)

Earlier rulings R1 to R38 are in item_physics.md 9.6 and 9.6.1; where these differ, these win.

| # | Ruling |
|---|---|
| P1 | The last product of a timed burn (ash, dirty shards) survives fire; lava still destroys it. `item-physics #18` closed as not a bug |
| P2 | Lava destroys glass blocks and panes outright, like drinks and glass containers |
| P3 | A burning glass pane gives 0 to 2 shards (a glass block 1 to 4) |
| P4 | Replaces R32: items with the enchanted glint (enchanted gear and books, enchanted golden apple, bottle o' enchanting, any foil item) are lavaproof and float or skim (lava skim; heavy blocks dip then rise, P8). Anvil-renamed items are fireproof only (survive fire, burn in lava). "Gilded food" = glint only |
| P5 | Tool salvage (R28): a 1-unit tool below full durability goes straight to the nugget step. Botania tools (manasteel, elementium, their knives) are lavaproof and exempt. Biomancy toxicus, Power Grid portable drill and the other tier-3 tools act like iron |
| P6 | The D&D gilded rose tools and excavation drill leave the pack |
| P7 | In lava only obsidian (and crying obsidian), nether stone (netherrack, basalt, blackstone, nether bricks, quartz blocks), end stone and its bricks, and purpur survive among the stony and mineral blocks; overworld stone, cobblestone, deepslate, masonry, gem blocks and metal blocks are destroyed. Narrows R5, R17, R29. Items fire resistant by their own code (netherite block) still survive (F5) |
| P8 | Heavy blocks that survive lava sink a short way, then rise and rest on the surface (replaces "heavy blocks sink in lava", R17, R29) |
| P9 | Bowl foods (stews, soups) burn to 1 to 2 ash (not a bowl). Wooden containers burn after 1 s, drinks after 3 s (replaces 5 s for drinks) |
| P10 | Fire-immune mobs move through lava like water (no base slow); light ones (small magma cube) stand on lava as a surface |
| P11 (Q1) | Gems in lava (amends P7) | Gem items and gem blocks do not burn: items skim, blocks float. The agent lists every gem and crystal this covers for the owner to confirm (owner, 2026-12-06) |
| P12 (Q2) | Bowl foods in water | They keep the food family (float) (owner, 2026-12-06) |
| P13 (Q3) | Lava mobs (P10) | Entity tag `creativecommon:lava_walkers`; blazes walk, rest on lava and treat it as full blocks; small magma cube by width; striders already walk. Other fire-immune mobs swim at water speed. The agent lists other fire and flame mobs that could walk on lava (owner, 2026-12-06) |
| P14 (Q4) | R29 literal | All reinforced blocks (SecurityCraft) are lavaproof and float for now; Simple Hats skim instead of floating (owner, 2026-12-06) |
| P15 (Q5) | Relics and stones | As the reading (scoria and scorchia lavaproof, Delightful fire knives lavaproof, living knife wood, AE2 quartz glass lavaproof), except small relics skim instead of float (owner, 2026-12-06) |
| P16 (Q6) | Glint and renamed items | As the reading; glint grants fire and lava resistance. Vanilla destruction methods such as cactus are disabled; the agent verifies this (owner, 2026-12-06) |
| P17 (Q7) | Tool salvage scope | Every digger or sword below tier 4 that is not diamond, no stick-handle check (owner, 2026-12-06) |
| P18 (Q8) | Glass paths | Dirty or shard path rolled once per stack; Clayworks' clean glass recipe removed along with Quark's. The agent lists the recipe removals and the dirty-to-clean options that remain, and ensures a washing recipe exists for dirty shards and dirty glass (owner, 2026-12-06) |
| P19 | Furnace glass (amends `item-physics #17`, IP-45) | Furnace, smelter and blast furnace all take only the dirty route: glass -> dirty glass (same count) -> dirty shards in fire amounts (block 1 to 4, pane 0 to 2), never the clear-shard branch; no furnace makes clear shards, fire still can (owner, 2026-12-06) |
| P20 (Q1 list) | Gems in lava, scope | The 82 core entries in [gem_list_p11.csv](todo/item_physics/gem_list_p11.csv) (diamond, emerald, lapis, amethyst, echo, certus and fluix, mana diamond, dragonstone, ruby, sapphire, peridot, rose quartz, celestite, wrappist: shards, clusters, buds, storage and budding blocks) are family `gem`. Prismarine items and prismarine decor stay fire immune and burn in lava (crystal); nether geode crystals and amethyst decor stay crystal (owner, 2026-12-09) |
| P21 (Q3 list) | Lava walkers | Tag `creativecommon:lava_walkers`: blaze, small magma cube (by width), AM warped toad, straddler, stradpole, soul vulture, crimson mosquito, warped mosco; striders walk by vanilla code. Every other fire-immune mob (ghast included) swims at water speed (owner, 2026-12-09) |
| P22 (Q6 check) | Item destruction | Checked 2026-12-09: cactus was not disabled (ItemPhysic's undestroyable list holds only the nether star, bedrock and obsidian; Survivality's `safe_cactus` covers cactus items only). Ruling: only fire, lava, explosions, lightning and the void hurt dropped items; cactus and every other source are ignored (owner, 2026-12-09) |
| P23 (Q8 audit) | Glass cleaning | Removed: Quark's furnace clean glass, Clayworks' kiln copy. Left: Supplementaries soap (dirty shard -> clear shard, dirty glass -> glass, dirty pane -> pane), kept. Added: Create washing for the same three (owner, 2026-12-09) |
| P24 | Glass in furnaces (replaces P19) | Furnace and blast furnace (blasting mirrors smelting exactly): clear and stained glass, their panes, dirty glass and pane, clear and colored shards -> 1 dirty shard. Create fan blasting gives about 0.75 of the input's shard content (glass block 4 -> 3, pane 1.5 -> 1 or 2, shard 1 -> 1). The Clayworks kiln only (no smoker recipe; owner, 2026-12-09 follow-up): glass and stained glass -> dirty glass, panes -> dirty pane, clear and colored shards -> dirty shard. Create fan smoking runs every kiln recipe (all `clayworks:baking` recipes, not only glass). No machine makes clear or colored shards (owner, 2026-12-09) |

Agent readings: none open ([plan_item_physics_2_decisions.md](plan_item_physics_2_decisions.md) is empty).

## 3. Interfaces between the steps

- Step A owns `tools/item_physics_audit.py`, `tools/item_physics_overrides.csv`, the generated tags under
  `kubejs/data/creativecompat/tags/items/physics/`, `item_physics_tags.js`, `item_physics_leftovers.csv`.
- Step B owns `development/creativeCompat/.../itemphysic/`, `ItemPhysicServerMixin`, `CompatConfig [item_physics]`,
  the startup `item_physics.js`, and the glass recipe script.
- Tags step B reads: `physics/lavaproof`, `physics/lava_sinks` (now: heavy lava survivors that dip then rise, P8),
  `physics/floats`, `physics/skims`, `physics/sinks`, `physics/fireproof`, `burn/to_ash`, `burn/explosive`; new from A:
  `physics/family/lavaproof` (was `refractory`), `burn/to_dead_coral` is not a tag (B maps ids in Java or startup).
- Step C owns Creative Common only.

## 4. Log

- 2026-12-04: plan written; rulings P1 to P10 asked and recorded; rows set to this plan.
- 2026-12-04: paused by the owner. Step A mid-way: generator reworked (families `lavaproof`, `lavaproof_float`,
  `stone`, `coral`, `sculk`; R29 rung, P7 pass, `MOD_RULINGS`, `follow_contents`), overrides converted, tags
  regenerated (`refractory.json` gone). Not consistent yet: item_physics_tags.js still maps the old families, so do
  not `/reload` or build Compat from this state. Resume A: (1) `follow_contents` skips R27 for `machine` / `metal`
  (misfires: cccbridge target block, steel plate block, manure block), rerun; (2) update `PHYSICS_FAMILIES` in
  item_physics_tags.js (lavaproof: lavaproof, lavaproof_float, nether_wood; floats + lavaproof_float, sculk; fireproof +
  stone, sculk; header for P8); (3) `--check`, `check_all --fast --changed`; (4) `#15` proposals. Readings to confirm
  from A: relics that floated go to `lavaproof_float`; scoria and scorchia count as nether stone; Delightful fire
  knives lavaproof; R29 literal (290 Simple Hats float instead of skim, 446 SecurityCraft reinforced blocks lavaproof).
- 2026-12-04: steps C and D written, `:creativeCommon:build` passes; not installed. C: `LavaMovement`,
  `LivingEntityLavaTravelMixin`, `[lava]` config (lavaSpeed 0.25, lavaSwimmerSpeed 1.0, fireImmuneSpeed 1.0,
  lavaWalkerMaxWidth 0.6), tag `creativecommon:lava_walkers` (magma cube; only small ones stand), Lava Swimmer lang in
  effect_names.js. D: 6 ids in removed_items.js, recipes removed in dreams_desires.js, JEI order lines dropped. Resume:
  `check_all --fast --changed` (interrupted). Left: step A must drop the 6 D&D ids from its outputs; the Raspberry Pie
  tagline still says "See clearly in lava"; the Common jar holds `mixin/ServerGamePacketListenerShockedMixin$1.class`
  (an extra class in the mixin package can crash at load; predates this plan, check before installing).
- 2026-12-04: step B paused, Java written, not compile-verified (the last compile failed only in
  `PowerGridWirePushMixin` on a backportedPowerGrid jar another build was rewriting). New `BurnMath`, `ItemFireBurn`,
  `ToolSalvage`; `ItemBurnTransform` (POP kind, delays), `ItemPhysicSplit` (glint, renamed, lavaRises), mixin HEAD on
  `hurt`, `ItemSurfaceFloat` (lavaRise P8, skimSurfaces R30); `[item_physics]` keys lavaRise, skimSurfaces, timedBurn,
  wood/drink/glassDelay, fireDelays, wooden/glassContainers, endProducts, glassDirtyChance, drinksSink, glintLavaproof,
  renamedFireproof, toolSalvage, salvageAshChance, woodToolAshChance, salvageExempt. Resume B: (1) rerun
  `:creativeCompat:compileJava`, fix; (2) startup item_physics.js: burnDelay / burnPop API, drop the three glass
  burnReplace rules (Java owns glass), tankard -> ash, burnPop for the canned sodas; (3) `#17` in
  kubejs/server_scripts/other/misc_mods.js (Quark section, NCH): drop quark clean_glass (and likely the Clayworks
  mirror, ask), smelting and blasting rules; (4) `check_all --fast --changed`, a javac harness on BurnMath. Readings
  to confirm from B: glint changes lava only (water unchanged), potions not glint; renamed drinks and glass survive
  fire; salvage covers any digger or sword tier <= 3 but diamond, no stick check; the glass path rolls once per stack;
  JEI rows for the new built-in transforms not built.
- 2026-12-04 20:55: steps A to E done. Creative Compat and Creative Common installed with `-PskipChecks` (the 4 check
  failures are other sessions' docs: comment_dates in tools/scratch_query/qrows.py, spelling in
  scratch_run_2026-12-03b.md, test_lines and test_prefix_lint in archery.md, armor_effects.md, briefs). Fixed on the way:
  the Shocked mixin's enum switch (synthetic `$1` in the mixin package) is an if-chain; LavaMovement checks
  `isLoaded("alexsmobs")`. `#17` also removes Clayworks' clean glass recipe. Startup: `canned_goods:mini_fizz` has
  no item_dict entry, so it does not pop yet. Not built: JEI rows for the built-in burn transforms. Restart needed.
- 2026-12-09: the four deliverables of 2026-12-06 asked and answered (P20 to P24); decisions file empty. Step H opened.
- 2026-12-09 18:50: step H built and installed (Creative Common, Creative Elements; `-PskipChecks`: the check_all
  failures are other sessions' files: a memory file's date, plan_cold_sweat.md test lines, perf timing under load,
  the remainder-buffer harness). New: `gem` family and 82 overrides, `lava_walkers` P21 list, item damage filter
  (`onlyHazardDamage`), glass recipes in misc_mods.js (NCH `kilnBaking`), `FanGlass` with the Create fan blasting and
  smoking mixins (`fanShardFactor`). JEI does not list kiln recipes under fan smoking. Restart needed. Left: step G.
- 2026-12-09 19:05: plan close-out (owner, AskUserQuestion): `item-physics #15` left the plan (stays for the owner's
  CSV edit); the changelog bullet goes in now; fan smoking keeps every kiln recipe (sand -> glass included). Built and
  installed: JEI Burning tab rows for the built-in transforms (`item-physics #21`), mini fizz pops, the Lava Swimmer
  tagline. Writeup item_physics.md, tests IP-51 to IP-57, user checks and the changelog bullet done. Build complete;
  the plan is archived when its rows close (all Testing, nothing run in game).
