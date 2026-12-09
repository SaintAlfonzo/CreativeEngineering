# Cat morning gift: audit and proposal

TODO row `mob-and-block-tweaks #7`. Date: 2026-12-08. Nothing was built or changed. All findings come from files and
code reading; nothing was tested in game. Full list with biome ids: [proposed_gifts.csv](proposed_gifts.csv).
Cat whiskers are not a morning gift (owner, 2026-12-08) and are not listed.

## 1. When a gift happens

Cozy's Improved Cats swaps each vanilla cat for `cozys-improved-cats:improved_cat`. That class extends the vanilla cat,
registers the vanilla goals, and removes only the vanilla "tempt" goal. So the vanilla gift goal still runs on improved
cats.

All of these must hold:

- The cat is tamed and not ordered to sit. Cats converted from vanilla, and newly tamed cats, start sitting.
- The owner is asleep in a block tagged `minecraft:beds`, within 10 blocks of the cat.
- No other cat is already lying or settling by the same bed (so usually one cat per bed).
- The owner slept at least 100 ticks, and wakes while the time is in the early morning window (day time 23667 to 361).
- Then a 70% roll. The cat teleports up to 5 blocks sideways and drops the item.

Notes:

- The cat does not have to reach the bed for the roll to happen.
- Better Days replaces the sleep skip. It wakes players at the day change (day time about 0), inside the window. Not
  tested in game.
- Comforts sleeping bags and hammocks are not in `minecraft:beds` (tag dump), so they give no gifts. Tagged beds are
  vanilla, Fantasy Furniture and Bedspreads.
- Cats in Cozy's Stay, Wander or Guard mode with a home also qualify if they are not sitting and are within 10 blocks.
  Their home movement may pull against walking to the bed.

## 2. Current gifts

Base table: vanilla `data/minecraft/loot_tables/gameplay/cat_morning_gift.json`
(`libraries/net/minecraft/client/1.19.2-20220805.130853/...-extra.jar`). One roll, total weight 62. The pack's loot dump
(`kubejs/exported/loot_tables/minecraft.json`) matches it: no data pack overrides it.

Chances are per gift. Multiply by 0.7 for the chance per qualifying morning.

| Item | Weight | Vanilla | Pack, other cats | Pack, black cats |
|---|---|---|---|---|
| Rabbit Hide | 10 | 16.1% | 14.5% | 12.1% |
| Rabbit's Foot | 10 | 16.1% | 14.5% | 12.1% |
| Raw Chicken | 10 | 16.1% | 14.5% | 12.1% |
| Feather | 10 | 16.1% | 14.5% | 12.1% |
| Rotten Flesh | 10 | 16.1% | 14.5% | 12.1% |
| String | 10 | 16.1% | 14.5% | 12.1% |
| Phantom Membrane | 2 | 3.2% | 3.2% | 3.2% |
| Flesh Slice (`flesh_that_hates:flesh`) | - | - | 3.2% | - |
| Sharp Claw (`biomancy:mob_claw`) | - | - | 3.2% | 12.1% (1-2) |
| Sharp Fang (`biomancy:mob_fang`) | - | - | 3.2% | 12.1% (1-2) |
| Biotic Matter (`biomancy:organic_matter`), extra item | - | - | 3.2% | 3.2% |

## 3. Sources and conflicts

Changes to the morning gift:

- **Biomancy** global loot modifier (`mods/biomancy-forge-1.19.2-2.3.2.0.jar`, `CatMorningGiftLootModifier`). Any gift
  except Phantom Membrane is replaced: 10% (black cats, both black variants: 25%). A String roll adds Biotic Matter 20%
  of the time. It also affects any item added later.
- **Creative Flesh** keeps that modifier (`development/creativeFlesh/.../cfoverlay/biomancy/data/forge/loot_modifiers/`)
  and turns Flesh Bits into Flesh Slice (`BiomancyCatGiftMixin`; creative_flesh.md R26: kept).
  `flesh_that_hates.md` B9 had suggested turning it off; the later ruling stands.
- **LootJS:** only the pack-wide item merge swap (`item_merges.js`, matches every table). It adds nothing here.
- **No other jar** in `mods/` (nested jars included) was found to change this table. Just Enough Resources names it
  for display only. Nothing in `kubejs/` or `development/` adds to it.
- Forge global loot modifiers with no table condition (Twigs, Allurement, Lightman's Currency and others) filter in
  their own code. Their code was not checked one by one.

Other ways cats give items (not the morning gift):

- **Cozy, Witchling class** (20% of male and 25% of female cats by config): each tick, a 1 in 6000 chance, with no
  cooldown (about one item per 5 minutes) while tamed, not sitting and within 25 blocks of the owner. The item goes
  straight into the owner's inventory. The list is hardcoded: rarity weights Legendary 1 (Fermented Spider Eye, Nether
  Wart, Blaze Powder), Rare 4 (Glow Ink Sac, Ghast Tear, Lapis Lazuli, Redstone Dust, Glowstone Dust), Uncommon 7
  (Potion with no potion set, Spider Eye, Rotten Flesh, Sugar, Paper), Common 10 (Red Dye, Lily of the Valley, Blue
  Orchid, Pumpkin Seeds, Sweet Berries). Higher affinity rolls more times and keeps the rarest.
- **Cozy, Dreamer class:** Bottles o' Enchanting after a long charge.
- **Cozy, Lucky class:** gives the Luck effect, no item. Luck does not change the gift table.
- **Cozy, fetch:** returns thrown items. **Cozy, ancient fish:** adds to cod and salmon drops, not gifts.
- **Domestication Innovation:** changes cat commands (follow, sit, wander; sit blocks gifts). No morning gift and no cat
  item-giving found.

Looks wrong or worth a look:

- Witchling hands out Blaze Powder, Nether Wart and Ghast Tear without a Nether trip, far more often than a morning
  gift happens.
- Dreamer code: with a full inventory it drops 1 bottle instead of the full count.

## 4. Proposed additions

Spawn biomes come from the pack's runtime spawn dump (`kubejs/exported/spawns.json`, 2026-12-02), which includes mob
spawn configs and biome modifiers. Biome counts include Terralith. A listed spawn biome does not prove the mob is
common there.

The seven vanilla entries keep their weights.

### 4.1 Everywhere

| Item | Weight | Basis |
|---|---|---|
| Maggot | 3 | flies spawn almost everywhere |
| Cockroach Wing Fragment | 3 | cockroaches spawn almost everywhere |

### 4.2 Biome-dependent

| Item | Weight | Vanilla biomes (full list in the CSV) | All biomes |
|---|---|---|---|
| Roadrunner Feather | 8 | desert, badlands, eroded and wooded badlands | 16 |
| Emu Feather | 8 | savanna (3 kinds), badlands (3 kinds) | 16 |
| Duck Feather | 6 | most grassy, forest, river and swamp biomes | 84 |
| Crow Feather | 4 | forest, birch (2), dark and flower forest (crow nests) | 8 |
| Raccoon Tail | 2 | forests, taigas, plains, meadow | 41 |
| Hair of Bear | 2 | forests, taigas, grove | 35 |
| Bison Fur | 3 | plains, sunflower and snowy plains, meadow | 10 |
| Kangaroo Hide | 3 | savannas, badlands | 16 |
| Rattlesnake Rattle | 3 | desert, badlands | 16 |
| Shed Snake Skin | 3 | swamp, mangrove swamp | 7 |
| Tattered Tarantula Hawk Wing | 2 | desert | 8 |
| Banana Slug Slime | 3 | old growth pine and spruce taiga | 6 |
| Raw Salmon | 6 | river, frozen river, cold and frozen oceans | 6 |
| Raw Pike | 5 | river, swamp, mangrove swamp | 5 |
| Raw Catfish | 5 | river, swamp | 5 |
| Raw Perch | 6 | swamp | 1 |
| Raw Cod | 6 | oceans, plus Terralith skylands | 11 |
| Tropical Fish | 4 | warm and lukewarm oceans, mangrove swamp, lush caves | 8 |
| Pufferfish | 1 | warm and lukewarm oceans | 3 |
| Raw Lionfish | 2 | warm ocean | 1 |
| Flying Fish | 4 | ocean, lukewarm ocean | 2 |
| Lobster Tail | 2 | beach, snowy beach, stony shore | 4 |
| Raw Crab Leg | 3 | beach, snowy beach | 3 |

Optional, not placed: Fish Bones (no fish biome basis), Cave Centipede Leg (poor fit for cat prey).

Entries that do not fit the biome are left out of the roll, so the other chances rise to fill it. Example totals with
everything above: desert 81, plains 79, river 90, swamp 93. In a desert, Roadrunner Feather is 8/81 = 9.9% per gift
before the Biomancy replacement, and each vanilla 10-weight item falls from 16.1% to 12.3%.

**Ocean fish will almost never appear.** The roll uses the biome where the cat stands, next to the bed. A house on the
coast is usually in `beach`, which has no cod, tropical fish, pufferfish or flying fish spawns.

## 5. How it could be built

- The gift roll has a position and the cat in its loot context (`origin`, `this`), so `minecraft:location_check` works.
  The position is the cat's, after its short teleport.
- Vanilla 1.19.2 location predicates take **one biome id, no biome tags**. A biome list is a `minecraft:alternative`
  of one `location_check` per biome. The Upgrade Aquatic fishing entries already use this form.
- **Recommended:** one override table at `data/minecraft/loot_tables/gameplay/cat_morning_gift.json` (pack `kubejs/data`
  or an own jar), written by a small generator from `spawns.json` and the CSV, so biome lists are not typed by hand.
  Weighted entries stay exact, and Biomancy still applies on top. Creative Common's loot mixin drops entries of absent
  mods.
- Alternative: LootJS (`anyBiome` accepts biome tags). It is easier to write but adds or replaces items after the roll,
  so one shared weighted pool is harder.
- Other conditions available with no code: time, weather, cat variant or other entity data, dimension, random chance.
- The pack's `global.NCH` helper has no loot-table entry function that fits; `global.tags` only helps the LootJS route.
- Witchling's list is hardcoded. Changing it needs a mixin.

## 6. Owner rulings (2026-12-09, chat and AskUserQuestion)

| # | Ruling |
|---|---|
| G1 | Flesh Slice and Biotic Matter are removed from cat gifts. Sharp Claw and Sharp Fang stay (Biomancy replacement 10%, black cats 25%). |
| G2 | A cat looks for the nearest water within 48 blocks and picks a fish that lives in that water (beaches included, so ocean fish work for coastal homes). No water in range: no fish. The search runs once when the cat sleeps in its bed and is cached. Needs Java. |
| G3 | Fish Bones joins every fish roll at a 40% chance (an extra item with the fish). |
| G4 | Every biome is in a biome list, Terralith included; players can live anywhere with a cat. |
| G5 | When a cat sleeps in its bed it remembers the bed's biome and rolls that biome's whole pool until it sleeps in a different bed (not a fixed subset). |
| G6 | Biome families dominate the pool with signature items: mushroom biomes (mushrooms), volcanic biomes (Cockroach Wing Fragment, charcoal, sticks, dead bush). Other families get their own signature items. |
| G7 | More biome-specific and general trinkets, artifacts and materials are added: candidate list [candidates.csv](candidates.csv), notes [candidates_notes.md](candidates_notes.md). |
| G8 | Witch cats (Witchling class): 50% of morning gifts are common brewing ingredients. The 5-minute Witchling inventory gifts are removed (needs a mixin). |
| G9 | Sleeping bags and hammocks do not count as beds for gifts (no change). |
| G10 | Cave Centipede Leg is an underground gift (bed below the surface with no sky access; exact rule to settle at build time). |
| G11 | Vanilla weights and Terralith inclusion follow the proposal above unless changed; weights are tuned at build time. |
| G12 | Dropped from the candidates (2026-12-09): Magma Cream, Cinder Flour, Elastic Tendon, Mosquito Larva and Proboscis, Sculk Flour, every Botania, Geode, Lightman's Currency, Buzzier Bees and Fungi Delight item, Heartstone, golden food (Golden Carrot), Cosmic Cod, Blobfish, Truffle. Wither Rose also dropped (Nether item). Nether items (Crimson Fungus, Warped Fungus, Soul Sand) roll only in the Nether; End items only in the End. Amethyst Shard stays (vanilla, not a Geode-mod item). |
| G13 | Also dropped: Glistering Melon Slice, Ancient Fish Eggs, Thrasher Tooth, Guardian Spine. Morel and Inky Cap Mushroom are added back, for mushroom biomes only (G12's Fungi Delight drop otherwise stands). The rest of the candidate list is approved (owner, 2026-12-09). |

Open: nothing; [candidates.csv](candidates.csv) is pruned (112 rows). Weights and the underground rule are set at build time.
