<!-- SPDX-License-Identifier: GPL-3.0-only -->
# creative-frames

> Creative Frames (FramedBlocks + Create copycats addon): conversion loss risks, mixin limits, gotchas of both mods

How it works and tests `FRM-`: [creative_frames.md](../creative_frames.md). Plan: [plan_creative_frames.md](../plan_creative_frames.md);
the premise check with line references: [step6b_premises.md](../todo/build_1_4_0/step6b_premises.md).

Read before touching code.

## Ids and tables

- `creative_frames_blocks.csv` is the source; `tools/gen_frame_table.py` writes `blocks.json`, `tools/gen_frame_jei.py`
  writes `jei/frames.js`. Never hand-edit either. The CSV's `survivor_id` can hold text or two ids and is not unique
  (Layer): take ids from the JSON.
- One `[mixins]` key per mixin (`FramesSwitches`); a class without a row is off. The plugin reads the toml as text,
  before Forge loads configs.

- Text and models are generated too: `tools/gen_frame_text.py` (names, tooltips, lang) and `tools/gen_frame_models.py`.
  check_all has `frame_table`, `frame_models`, `frame_recipes`, `test_frames`, `test_frame_text`.

## Saw, models, stacks

- FramedBlocks' saw refuses results of other mods and the client sends the list index, not the recipe: both sides need the
  same switches and a sort with no equal pair (`saw/FrameSaw`).
- Overriding `create:block/copycat_base` covers placed blocks only; 92 Copycats+ models name the zinc texture directly,
  so item icons have own models. `FrameModels` sets models after the other mods have, above resource packs.
- A dropped entity or cart cannot take a doubled count over one stack: those old stacks stay until a player takes them.

## Ways to lose a block or item

- FramedBlocks deletes an inner block it does not accept at the next chunk load; copycats accept more. Test first
  (`GameEnv.framed`).
- Replacing a copycat block drops its stored item: read the data, clear the item, then set the block (`CopycatSlots.takeAll`).
- A multi-part copycat stores an item only in the first part of a material. A copy or paste takes one item per piece.
- Door halves each have their own block entity: convert both or neither.
- `onSneakWrenched` calls `onWrenched` for refunds: never make `onWrenched` rotate.
- Create's wrench rotation runs a neighbor update and copycat doors revert silently: compute the state, set it, then
  `transform` the block entity.
- `requiresCorrectToolForDrops` loses a door and its inner block when broken by hand.

## Conversion

- `ChunkDataEvent.Load` of a full chunk: main thread, sections built, block entities not yet made. Rewrite the tag entries
  in place (the block entity `id` too) and write to the section; light is redone at `ChunkEvent.Load`.
- `FrameConverter.convert` is pure (old state, saved tag) -> result or a reason; tested by `tools/test_frames.sh` without the game.
- Old ids never go into an `ItemMerges` merge list (it would drop data); they are stack rules (`convert/FrameStacks`,
  [item_merges.md](../item_merges.md) 6).
- Turn conversion off with `Conversion.READY` or `[conversion]`; it must stay off while blocks would lose support.

## The two mods

- Copycats+ is all rights reserved: call or extend, never copy. FramedBlocks is LGPL, but its door, trapdoor and gate
  classes have private constructors: own classes with `IFramedBlock` and `IBlockType`.
- Copycats add four of their injected methods with a mixin of default priority: ours runs later (1500).
- Extra values of copycats (reinforced, glow, walk-through, lock) live in Forge `persistentData`. Copycats+ turns every
  other top-level key of multi-part data into a part.
- FramedBlocks turns a sloped side's texture in a static interface method no mixin can reach: done in a click listener.
- The Engineer's Hammer is in the wrench tag: every wrench path has to except it.
- An empty framed block takes the click of any block it cannot hold.
- Create prints inner block data only for the namespace `framedblocks`, and drops the upper half of a framed door: both
  are mixins here. Dramatic Doors fills 2 of 3 tall door parts and previews 2 of 3.
- FTB Chunks' claim check and our listeners are both at priority HIGH; ours register later, so claims win. HIGHEST would
  work inside claims.
- Mixin 0.8.5: no injection into interface default or static methods.
