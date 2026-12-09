# Cat gift candidates: notes

TODO row `mob-and-block-tweaks #7`. Date: 2026-12-09. Read-only research; nothing built or tested.
List: [candidates.csv](candidates.csv) (143 rows). Items already in [proposed_gifts.csv](proposed_gifts.csv) are not repeated,
except Fish Bones and Cave Centipede Leg (re-listed as the owner asked for underground gifts).
Excluded by the owner: Flesh Slice, Biotic Matter.

## Groups

- `biome_signature` (85): item tied to a biome family, by terrain or by a mob that spawns there.
- `trinket` (36): general finds a cat could drag home: bones, nuggets, coins, seeds, shells, teeth, tokens.
- `brewing` (9): potion bases not in Cozy's hardcoded Witchling list (that list already has nether wart, spider eye,
  ghast tear, sugar, glowstone, redstone, blaze powder, fermented eye, glow ink).
- `underground` (5): cave-only (centipede leg, cobweb, rock salt, geode shards).
- `fish` (8): raw sea or river items not already proposed; water type is in `biome_or_condition`.

## Columns

- `biome_or_condition`: family names below, or real biome ids where the spawn dump gave them (`m:` omitted, Terralith
  ids carry the `terralith:` prefix). Families are not expanded; a generator would map each family to biome ids.
- `suggested_weight`: same scale as proposed_gifts.csv (vanilla entries are 10 each; 1 = about 1.6% of a vanilla roll).
- `rarity`: common 4 and up, uncommon 2-3, rare 1. `strong=yes` means it touches progression or the economy.
- `evidence`: spawn dump (`spawns.json`) or item-dump presence. Every id is present in `kubejs/exported/items_by_mod/`.

## Biome families used

- mushroom: mushroom_fields, terralith:mirage_isles (mungus and bunfungus spawn only here).
- volcanic / ash: terralith volcanic_crater, volcanic_peaks, caldera, basalt_cliffs, ashen_savanna, yellowstone.
- jungle: jungle, sparse_jungle, bamboo_jungle, terralith tropical_jungle, rocky_jungle, jungle_mountains, amethyst_*.
- taiga and snowy: taiga family, snowy_plains, ice_spikes, frozen_peaks, snowy_slopes, wintry_*, glacial_chasm.
- ocean shore: beach, snowy_beach, gravel_beach, stony_shore. Ocean: cold, lukewarm, warm, deep variants.
- swamp: swamp, mangrove_swamp, terralith orchid_swamp, ice_marsh. River: river, frozen_river, warm_river.
- desert and badlands, savanna, mountains (stony_peaks, jagged_peaks, terralith cliffs), flower/meadow, cherry-like
  (terralith sakura_grove, sakura_valley; vanilla 1.19.2 has no cherry grove), lush caves, dripstone caves, deep dark.
- No Terralith items exist; its biomes only help as conditions. The Nether-like Terralith biomes are overworld ones
  (volcanic and warped_mesa), so Nether items there (magma cream, fungus) are rare.

## Surprising or uncertain

- Create items (nuggets, Cinder Flour, Sculk Flour) exist in the dump and are marked strong; skip them unless the owner
  wants Create progress shortcuts. Same for raw ores, Echo Shard, geode gems, Name Tag, Heartstone.
- Lightman's Currency coins are real currency (iron, gold marked strong); chocolate coins and ticket stubs are the
  safe, non-economic picks.
- Heartstone (`heartstone:heartstone`) was not inspected; its effect is unknown.
- Four-Leaf Clover effect is unverified.
- Cosmic Cod is End-only; weight 0, listed only so it is not proposed by mistake.
- Oceanic Delight shrimp, squid tentacles and fish eggs: item ids exist, but which mob or loot table drops them was not
  verified. Shrimp matched to mantis shrimp spawns (warm ocean, mangrove swamp) by name only.
- Cave Centipede (`centipede_head`) spawns in 132 overworld biomes, so its leg fits "underground, anywhere".
- Alex's Mobs devils_hole_pupfish spawns in 145 biomes (underground water); no raw pupfish item exists.
- Blobfish and Lost Tentacle only fit deep ocean, which a bed-side cat will almost never be in (see audit.md section 4).
- Several rare mob drops (horns, antlers, scutes) are rare by design; weight 1 keeps them as occasional treats.
- Item ids for Biomancy and Cozy Witchling gifts were already covered; no new Witchling entries are proposed because
  its list is hardcoded and needs a mixin.
