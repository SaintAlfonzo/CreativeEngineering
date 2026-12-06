<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-34 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Raised by phase 0 (`creative-split #1`, 2026-12-06) under EX-4: each was built with its safe default, which stands
until answered.

CS-34. **Namespace of the moved ids.** The moved code keeps reading and registering `creativecompat:` ids: the
falling layer and shrapnel entities, the full bamboo leaves block, the `pass_counts` chunk capability, every tag
(`creativecompat:passthrough/*`, `melting/*`, `physics/*`, `falling_layers`, ...), lang keys and NBT keys. Only the
network channel and the WTHIT plugin and option ids became `creativeelements:` (players' WTHIT toggles for the run
speed and snowy lines reset to on once). The pack rule is that ids follow the owning jar.
- a) Keep `creativecompat:` for these ids (built; no swap list, no script or dict edits).
- b) Rename them to `creativeelements:` in a later step: swap lists for the entities, block and capability, every tag
  script, Creative Common's `block_dict.js` (a Common rebuild), Creative Delight's salt hook, the tools and the docs.
- Recommended: b, as its own row after phase 2, when no other session has the item physics and surface scripts open.

CS-35. **Parts not moved.** Shocked and electrified blocks (Creative Common `effect/Shock*`, the
`IeWirePush` / `IeFaradaySet` / `PowerGridWirePush` mixins in Compat) and Create fan processing (Creative
Engineering) stay where they are.
- a) Leave them (built).
- b) Move them into Creative Elements once plan_shocked_electrified is finished.
- Recommended: a; they are machine and effect code, not world physics.

CS-36. **Rare Ice.** Section 5 says Rare Ice leaves melting (worldgen to Creative Worldgen, loot to Creative Loot).
Phase 0 moved `RareIceLightMeltMixin` with melting (it calls `melting/Melting`) and left `RareIceNoInsertMixin` in
Compat; nothing went to Worldgen or Loot.
- a) Keep it so until the Rare Ice row is written (built).
- b) Write a row now for the Worldgen and Loot move.
- Recommended: b, a row in the Cold Sweat plan, built after phase 7.

CS-37. **Creative Delight requires Creative Elements.** Salt melting (`SaltLayerMelt`, The Salt's melt hook) and the
powdered sugar slowdown call Elements classes, so Delight's mods.toml now lists `creativeelements` as mandatory.
- a) Mandatory (built; same as Calendar and Loot).
- b) Optional, with each call behind a loaded check.
- Recommended: a; the pack always ships both.

Raised by snow steps S1 to S4 (2026-12-06) under EX-4: each was built with its safe default, which stands until
answered.

CS-38. **Why plain rain made no snow in r1204 (SQ-SRM-13).** Reading Snow! Real Magic's tick found no fault in the
pack's hooks; the likely cause is that its cold check answered "too warm" on that server, but that is not proven.
The tick is now the pack's own (`[snow] ownSnowfall`), with the same cold check.
- a) Keep the pack's tick and judge it in the end-of-plan scratch run (built).
- b) Also add a debug line that logs each refused column and why.
- Recommended: a; add b only if SQ-SRM-13 fails again.
