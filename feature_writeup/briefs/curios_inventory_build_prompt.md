<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Build prompt: Curios and inventory screens (2026-12-14)

Disposable brief (layout.md type c) for [plan_curios_inventory.md](../plan_curios_inventory.md). Paste the text under
"Prompt" into an `impl` session (or a `general-purpose` agent).

## Prompt

You are an agent building the Curios and inventory screen batch of the Creative Engineering pack (Forge 1.19.2). Your
task is plan [plan_curios_inventory.md](../plan_curios_inventory.md): read it first (rulings R1 to R12 and the step
table), then the pointers below. Run `python3 tools/session_role.py impl` first. Follow CLAUDE.md: helpers not hand-written
recipe or tag events, ids once in `global.item` and the dicts, no emoji, GPL-3.0-only headers, textures only by the owner's
tools (`textureswapper/` scripts) with a `sources.csv` row each, hand-edited configs copied to `configs_edited/`.

**Goal:** build steps 1 to 8 of the plan in order, one jar step at a time, each ending with
`./gradlew :<mod>:build --offline` and `:<mod>:installToMods`. The game may be running: follow the install dialog rule in
CLAUDE.md, never swap a jar any other way. Do not start a game or a scratch run; headless harness tests are fine and
expected for pure logic (see `tools/test_curios_columns.sh` and `tools/test_quiver_slot.sh` as the pattern). Commit at the
end of each step to `agent_staging` as CLAUDE.md says.

**Pointers (do not retype them):**

- Rows: `python3 tools/todo.py find --plan plan_curios_inventory.md --open`, then `show` each. Statuses and logs are written
  only through `tools/todo.py`: `log` what you built, `set ... status=Testing` when built.
- Causes, files and fix steps for `creative-compat-publish #36` to `#47`: [plan131_creative_compat.md](plan131_creative_compat.md)
  (E18 to E29; re-verify each file:line, the code moved since 2026-12-01). Brief D-ids are settled: see plan R1.
- Slots, quiver pattern, columns layout: [curios_slots.md](../curios_slots.md) sections 0 to 3. Code:
  `development/creativeEquipment/` `compat/CuriosSlots`, `QuiverSlot`, `QuiverSlotRules`, `CuriosColumns`,
  `mixin/CuriosContainerColumnsMixin`, `CuriosScreenColumnsMixin`, `CuriosQuiverQuickMoveMixin`.
- Panel design (R10) and art scripts: [plan131_creative_compat.md](plan131_creative_compat.md) "E26 built and approved
  design", `textureswapper/packart/engineers_gui/build_curios_gui.py`, preview
  [curios_columns_preview.png](../creative_compat_gui/curios_columns_preview.png). Misalignment shot to reproduce and fix:
  [2026-12-14_17.48.13.png](../../screenshots/2026-12-14_17.48.13.png).
- Item and tag dumps: `kubejs/exported/tags/item_tags.json`; tag scripts
  `kubejs/data/creativeequipment/kubejs/tags/curiostags.js` and Creative Compat's `tags/curiostags.js`.
- Test prefixes: [test_prefix_index.md](../testing/test_prefix_index.md); UI checks go in
  [user_checks.md](../testing/user_checks.md). Existing ids: CS-01 to CS-10, CQ-CMP up to 42, CSW-108 and CSW-109.

**Steps and what the owner decided (details in the plan; do not re-ask these):**

1. Config and tags: `#37` (Simple Hats `keepHatOnDeath = false`), `#41` (all five MCA rings in `curios:ring`; a new item key
   in `item_dict.js` means a `:creativeCommon:` rebuild).
2. Slots, `:creativeEquipment:`: Face becomes Eyes (every mask and Create goggles) and Mouth (Cob Pipe, smoking pipe,
   chalk stick), both wearable together, and a hat in an old Face slot must not vanish (move it on login); a compass
   slot (normal, recovery, soul, explorer's, nature's), toggle covers slot and HUD, on by default; a spyglass slot a belt
   opens, shift-click order spyglass slot then belt slot (copy the quiver code); Botania sashes add 2 charm slots, and
   open the quiver and spyglass slots; `#40` slot names and a drawn Falconry Glove; `#50` a dump command listing every
   slot and its items, tag items that fit, disable slots nothing fits; `interface #39` remove the cosmetic head slot so
   columns are narrow, returning a hat in it to the inventory.
3. Panel: draw the Curios panel in code to the approved design (18 px pitch, 2 px dividers, 3 px wood margin, Engineer's
   wood) for `interface #40` and `#44`, plus the Attributes panel. Take a client capture
   (`tools/client_capture/run_captures.py`, client_capture.md) and show the owner before polishing: this is a look-check.
4. Compass HUD: the whole compass item and its distance, one slot left of the hotbar, one more slot left while the
   offhand box shows. Look-check shot first.
5. Item loss: `#38` and `#39` (elytra), `#36` (corpse keeps the exact curios layout, no inventory dump, no ring dupes;
   add the `debugCurios` log to settle the two unconfirmed causes).
6. Buttons: `#45` with `#51` (remove Lightman's Currency buttons from both inventories; list other Team Manager entry
   points and add a key-bound opener only if none), `#46` (Cosmetic Armor and Curios buttons toggle between the screens),
   `#43` (shift-click armor fills cosmetic slots), `#47` (Attributes: collapsed with a one-line description, shift for the
   full list; draft the descriptions for the owner).
7. Cosmetic fit: cosmetic Curios items fit cosmetic armor slots and armor stands, never the real armor slots.
8. Backpack arrows (`storage-and-item-loss #19`): arrows beside the main inventory step through the carried backpacks; a
   held item returns to its slot on switch, no dupes. Sophisticated Backpacks is All Rights Reserved: your own code,
   mixins only, nothing copied. First check the jar can be extended that way; if not, stop the step, log the finding on the
   row and report it instead of forcing it.

**Not in scope:** everything under "Out of this plan" in the plan. `interface #24` and `raspberry-pie-publish #52` need no
build. If a step turns out larger than a session, stop at a clean point, log it, and say so.

**Return format (the caller prints your links for the owner, who never sees agent reports):** per step one line: rows built,
jar installed or pending (`python3 tools/jarstamp.py pending`), tests added (ids), anything that failed, any new decision
you need. Then the exact test ids to run in game, and whether a changelog bullet was added (one bullet for the plan at
finish, `python3 tools/changelog_lint.py` after). End with a `Links:` list of repo-relative paths of every image and doc
the report names (copy files from outside the repo in first).

## History

- 2026-12-14: written with the plan (owner request).
