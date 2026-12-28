<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Creative Flesh: open decisions

**Type:** decisions doc for [plan_flesh_2.md](plan_flesh_2.md). Only questions still waiting on the owner.

Answer by id in chat ("H1 rec, H3 alt 1") or after `Answer:`; "rec" takes the recommended option. An answered item
becomes a ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Rows are `mod-integration` unless named. Steps are the plan's section 1.

## Answer first: these block steps 5 to 11

- **H1** (`#71`, step 5): Biomancy makes its flesh block from 2 Flesh Slices. If that block becomes Biomes O' Plenty Flesh,
  cutting it returns 4, so slices are free. Rec: remove the recipes that make the block; slabs, stairs and walls are
  crafted from Flesh. Alt: make the block cost 5 slices. Answer:
- **H2** (`#74`, step 5): Packed Flesh will store 9 Flesh Slices, but Biomancy also makes it from 4 slices and a Tough
  Fiber, so unpacking gives free slices. Rec: remove Biomancy's recipes; 9 slices is the only way to make it. Alt: keep
  them, and Packed Flesh cannot be unpacked. Answer:
- **H3** (`#77`, step 7): the acid becomes "Bile", but Biomancy already has an item named Bile (a crafting part and machine
  fuel). Rec: the fluid is Bile, the item becomes Bile Extract. Alt: the item stays Bile, the fluid gets another name;
  both are named Bile. Answer:
- **H4** (`#88`, step 11): the Primordial Cradle creates the Legacy Blob and both primordial blobs, which are being removed.
  Rec: it creates a Flesh Blob or Hungry Flesh Blob instead, chosen by the same hostility value. Alt: those results create
  nothing. Answer:
- **H5** (`#77`, `#78`, step 9): Bile turns flesh to Dead Flesh, so every natural Bile pool in the Heap would do so to the
  flesh around it. Rec: pools generate with a Dead Flesh rim. Alt: generated pools leave the flesh around them alone.
  Answer:
- **H6** (`#92`, step 11): no Bio-Forge recipe takes raw meat. These crafting table recipes take any raw meat: Bio-Forge,
  Decomposer, Primordial Cradle, Primal Flesh, Harvesting Sickle. The Primordial Core takes four specific meats. Which take
  Porous Flesh? Rec: the first five. Alt: only Bio-Forge and Decomposer; all six. Answer:
- **H7** (`#79`, `#98`, step 7): how much lifeforce does food dissolved in Bile give an incubator? Rec: 1 per hunger point (a
  steak gives 8; a killed zombified piglin gives 20). Alt: half that. Answer:
- **H8** (`#71`, `#74`, `#88`, steps 5 and 11): which palette recolors the Biomancy flesh shapes, Packed Flesh and the two
  blobs? Rec: the Biomes O' Plenty Flesh palette, even, as on the Flesh Slice (R18). Alt: name another. Answer:
- **H9** (`#66`, step 8): which art is used inside Entrails and for the scrolling overlay? Rec: the Entrails block texture
  for both. Alt: name another. Answer:
- **D10** (`#91`, step 11): which items besides Biotic Matter merge into Organic Mash
  ([sheet](flesh_that_hates/organic_matter_compare.png))? Rec: none. Alt: name them (Biomass and others on the sheet).
  Answer:

## Bile audit (D7, rows `#78` to `#80`, step 7)

What Bile does to each group. The number after the name is how many entries it covers in
[bile_audit.csv](flesh_that_hates/bile_audit.csv). Numbers match the old list in bile_audit.md; 4, 5 and 6 were answered by
FL50, FL49 and FL48. "D7 rec" accepts all.

- **D7.0**: the proposed readings in [bile_audit.md](flesh_that_hates/bile_audit.md) section 4. Rec: accept all. Alt: name
  the ones to change. Answer:
- **D7.1** Filled cauldrons (201). Rec: empty to a plain cauldron and add lifeforce. Alt: untouched; dissolve whole. Answer:
- **D7.2** Biomancy blocks in Bile (112), pinned by FL34. Rec: stay pinned, but the flesh slab, stairs and wall convert.
  Alt: pin those three too; decide building blocks now and pin only working blocks. Answer:
- **D7.3** Biomancy flesh builds on **lava** (blocks step 6). FL12 burns them all to Dead Flesh, which has only block, slab,
  vertical slab, wall and stairs. Rec: those shapes convert, other shapes are destroyed. Alt: all become a Dead Flesh
  shape; wait with the FL34 pin. Answer:
- **D7.7** Colored, SecurityCraft and wooden water buckets. Rec: become a Bile bucket; wooden ones empty. Alt: all empty;
  untouched. Answer:
- **D7.8** Buckets of squid, jellyfish, crab, slime and other non-fish (13). Rec: the mob dies and the bucket empties. Alt:
  untouched; only water animals die. Answer:
- **D7.9** Empty wooden buckets (2). Rec: immune. Alt: dissolve slowly, so wooden food buckets vanish too. Answer:
- **D7.10** Other organic blocks: eggs, sponge, honey, slime, froglights and others (89). Rec: eggs and sponges immune, the
  rest slow. Alt: all slow; all immune. Answer:
- **D7.11** Other organic items (52). Rec: animal parts slow, equipment immune. Alt: all slow; all left alone. Answer:
- **D7.12** Mob heads and skulls (5). Rec: all immune. Alt: only the skeleton skull is immune. Answer:
- **D7.13** Wardrobe clothing (44) and unmatched fiber items (55). Rec: worn gear immune, materials fast. Alt: all fast; all
  immune. Answer:
- **D7.14** Magic or part-metal fiber (6). Rec: immune. Alt: dissolve fast. Answer:
- **D7.15** Gold tickets and paper cartridges (22). Rec: tickets immune, cartridges fast. Alt: all immune; all fast. Answer:
- **D7.16** Mossy stones with no clean version (35). Rec: become the plain host shape. Alt: leave; break. Answer:
- **D7.17** Prismarine corals with no dead form (17). Rec: immune. Alt: break; become a vanilla dead coral. Answer:
- **D7.18** Engineer's Decor treated and old industrial wood (18). Rec: immune, as Immersive Engineering's (FL39). Alt:
  slow. Answer:
- **D7.19** Wooden windows (27). Rec: immune, as glass (FL30). Alt: become Deadwood windows where one exists. Answer:
- **D7.20** The bowl, tankard or stick of dissolved food. Rec: it drops, as plates do (FL38). Alt: it vanishes. Answer:

## After you play Biomancy (row `#30`, step 12)

FL6: you play it first, in the `CEPortTesting` instance. Each item is how Biomancy behaves now, read from its code. The
recommendation is from the [report](flesh_that_hates.md) section 10.6 where it had one.

- **B-a** A placed Primordial Cradle stops natural mob spawns around it. It also converts blocks and seeds veins. Rec: both
  only inside the Heap. Alt: keep; remove. Answer:
- **B-b** With `nerb` installed, as in the pack, Biomancy ignores its recipe unlocking. Check that the Bio-Forge offers its
  recipes. Rec: keep. Answer:
- **B-c** Enlargement and Shrinking serums do nothing to players and most mobs without the Pehkui mod. Rec: hide them. Alt:
  add Pehkui. Answer:
- **B-d** Serums make permanent baby mobs, cure zombie villagers at once and allow repeat breeding. Rec: decide after
  playing. Alt: keep or remove each. Answer:
- **B-e** Bloomberries give a random potion effect from every mod. Rec: decide after playing. Alt: keep; limit; remove.
  Answer:
- **B-f** Any modded food works as machine fuel and in the Digester. Rec: keep. Alt: restrict. Answer:
- **B-g** Flesh orifices make unlimited acid sources, and the Corrosive effect ignores hurt immunity and milk. Rec: decide
  after playing. Alt: keep; limit. Answer:
- **B-h** Villager trades and cat gifts include Biomancy items. Rec: both off. Alt: keep. Answer:
- **B-j** Flesh veins and Primal Blooms spread. Rec: neither spreads, and ripe blooms stay until harvested. Alt: spread
  inside the Heap only. Answer:
- **B-k** Biomancy blocks in the Heap. Rec: the malignant and primal set in its own patches, with veins, blooms, tendon
  chains and rare Cradle nests. Alt: patches, veins and tendon chains only. Answer:
- **B-l** Blobs that spawn naturally in the Heap (the report named the primordial ones, now removed). Rec: Flesh Blob and
  Hungry Flesh Blob, rare. Alt: none. Answer:
- **B-m** Unfinished, placeholder and developer items, and the spawn eggs. Rec: hide. Alt: keep the eggs. Answer:

Upstream bugs (B-i: vein charge, Decomposer re-roll, projectile spread, Cradle blob attributes) are fixed without a ruling.

## Small and not blocking

- **VEIN** (`#69`, step 9): "more veins" was read as twice as many. Rec: 2x. Alt: 3x. Answer:
- **EYE** (`worldgen/biomes #13`, step 3): how long does the Eyebulb hold its still frame? Rec: 3 seconds. Alt: name another.
  Answer:
- **ORD**: the plan's step order. Rec: accept. Answer:

## Asked in another doc

Both are in [plan_1.3.1_decisions.md](plan_1.3.1_decisions.md):

- **SR-D4** (`#51`): needs no answer. Its premise is wrong: the code gives flesh mobs no extra Harvesting roll. The parts
  come from their own loot table, as R37 rules, and the test expected none.
- **T-BF6** (`tooling/scratch-1115-follow-ups #16`): Heap flesh in the warped forest. r1204 counted 3168 blocks there.

Questions on pinned work are in the plan's section 6, and are asked when you unpin it.
