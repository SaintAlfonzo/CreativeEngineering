<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Dated fixes: open decisions

**Type:** decisions doc for [plan_dated_fixes.md](plan_dated_fixes.md). Only questions still waiting on the owner.

Answer by id in chat ("DF1 rec, DF3 alt") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes. Every recommendation is an
agent proposal.

## Open (2026-12-11)

DF33 to DF35 answered 2026-12-10 (section 4.23 of the plan). Since then, from the build of the crop season rows
(2026-12-11, unattended: each default is built and testable; answer to keep or change it):

- **DF36** Grass in arid biomes (`crops #66`). The arid rule says every crop but warm dry and desert is off; grass
  (spread) is not a crop of the table. Default built: grass stays neutral in arid biomes (off in winter and frozen
  only, as ruled for grass 2026-11). Alt: grass off in arid biomes too.
- **DF37** Fungal season HUD color and sky (`seasons #4`). SeasonHUD colors come from its fixed season list. Default
  built: Autumn's color (orange-brown) for "Fungal"; the sky moves half way (`fungalSkyTint` 0.5) toward the average
  color of vanilla's mycelium top (0x6F6265), both in Calendar config `[seasons]`. Alt: another season's color, or other
  tint values.
- **DF38** Which biomes are fungal (`seasons #4`). `#forge:is_mushroom` also holds Terralith Mirage Isles (a grassy
  forest that rains) and the cave biomes Fungal Caves and Glimmering Weald. Default built: the fungal season list is
  Mushroom Fields only; mushroom colonies stay fertile in every `#forge:is_mushroom` biome as before. Alt: add Mirage
  Isles to the fungal list (no rain there).
- **DF39** Grapes in fungal biomes (`crops #66`). The grape chain has no fungal family. Default built: every grape is
  neutral there (the fungal rule: every crop but mushrooms neutral). Alt: count fungal as temperate.
- **DF40** Tooltip lines for the all-year climates (`crops #66`). Default built: "Arid" and "Fungal" join the fertile
  and offseason lists where those columns are fertile or off (wheat "Offseason: Winter, Arid", cactus "Fertile: Arid",
  mushroom colonies "Fertile: Fungal" in place of "Mushroom Fields, Spring"); frozen is not listed (it equals winter).
  Alt: leave arid out of the offseason lists to keep tooltips short.
- **DF41** Mini melon (`crops #65`, review row "missing"). The pack registers no mini melon block (Delightful's lang
  key only; the growth dump has no mini melon plant). Default: nothing typed. Alt: type it once
  `farming/crops #25` adds the plant.
- **DF42** Where the cut Every Compat blocks go in saves (`performance-and-server #42`, perf.md 11.4). Default built:
  every cut id moves to the same Every Compat block in a kept wood, so chests and drawers keep their block entity and
  contents. The kept wood is the nearest color first: rose to Vinery cherry, rubber to D&D smoked, spirit to
  Architects Palette twisted, dreamwood and livingwood to Quark ancient, cactus and bamboo to Quark azalea, river and
  rubberwood to Upgrade Aquatic driftwood. When that wood lacks the block, the next in a fixed order. The 9 placed
  ids in `Workspace` become cherry drawer, chest and ladders, an ancient cabinet and an azalea drawer (table in
  perf.md 11.4). Alt: other kept woods (edit `NEAREST` in `tools/gen_block_cuts.py`, rerun), or the base mod's oak
  block. That loses chest and drawer contents for Every Compat's own block entity types.
- **DF43** Every Compat cut by a code list, not its config (`performance-and-server #42`). Default built: the jar
  lists exactly the owner-marked ids. Making registration follow `everycomp-wood_types.toml` would also drop the
  entries already set false there (Lightman's Currency ones) that are not marked cut. Alt: follow the config.
- **DF44** Create: Dreams & Desires' own rose wood (13 blocks, about 410 states) is not cut in this pass
  (`performance-and-server #42`). Its Registrate entries are read again later (sliding door block entity,
  strippables, folding door model, recipes, tags), so it is a separate mixin set with its own boot test. Default:
  left registered until that build. That build is `performance-and-server #44` (DF45, perf.md 11.4).
- **DF45** Where Create: Dreams & Desires rose wood goes, and how far the cut reaches (`performance-and-server #44`,
  perf.md 11.4). Default built: the cut also takes the Steam 'n' Rails rose tracks (228 states; Railways would otherwise
  register them with no slab), and the rose ids other mods build from the wood type vanish with it. Saves swap each
  to the oak twin the pack already merged rose into (`removed_woods.js`, recipes_wood.md 2.6): vanilla oak blocks (the
  sliding door to the oak door: its block entity holds no items), Railways oak tracks, Supplementaries oak signs, oak
  bark. The Every Compat items follow DF42 (Vinery cherry, the drawer to Quark azalea), and Supplementaries Squared's
  shelf goes to its Vinery cherry shelf. None of these blocks is placed in `Workspace`. Alt: Vinery cherry for the D&D
  blocks too (DF42's color rule), or D&D smoked for the door (keeps the sliding door); edit `MOD_CUTS` in
  `tools/gen_block_cuts.py` and rerun.

## For you to do

- `process #11`: run `/dumpall` in your game; three tests compare against a list from 2026-11-17.
- Looks in game: section 3.2 of the plan.

## Asked in another doc

Only the owner looks B-1 to B-8 in [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md) are open there; REL-1, R4-3 to R4-6,
SR-D3, SR-D4, CR-D3, T-OJ6 and CR-D2 are answered (2026-12-05) and no longer listed in it.
