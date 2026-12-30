<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6 part 3c results: JEI, Nether fog, small tweaks, jungle rivers, fixes to part 3b (2026-12-28)

Built, not installed, nothing run in game. Rulings and design: [plan](../../plan_1.4.0_build.md),
[step6_brief.md](step6_brief.md) 5.3, 5.6 and 6, [audit F](../cooking_1_4_0/audit_F.md) BUILD 8. File list:
[step6_3c_files.csv](step6_3c_files.csv).
Short paths: CP, CD = `development/creativeCompat`, `development/creativeDelight` (Java package folders left out).

**Install before a world is opened:** the new `creativedelight` jar. Two placed features in `kubejs/data` use its new placement
type; with the installed older jar the world data does not load.

## 1. What was done

| Row or ruling | State | Main file |
|---|---|---|
| B17 `ui/interface #28`, `ui/effects #10` JEI effect page | built, config | `CP compat/jei/EffectPages.java` |
| B18 `mob-and-block-tweaks #21` villager inventory | built | `CP client/VillagerInventoryScreen.java` |
| B61 `creative-compat-publish #49` Nether fog | built, config; see section 7 | `CP fog/BiomeFog.java`, `FogRules.java` |
| Nether settings of Distant Horizons used in the Overworld with Immersive Portals (found) | fixed | `CP compat/DhDimensionView.java` |
| B62 `mobs/tweaks #20` hummingbird feeder | built | `CP mobs/FeederFood.java` |
| `misc-gameplay #2` night vision command | built | `CP commands/CcCommand.java` |
| `names #16` slime names | built, config | `CP client/SlimeNames.java`, `kubejs/assets/creativecompat/kubejs/names.js` |
| `tooltips #23` fuel tooltip | built, config | `CP compat/FuelTooltip.java` |
| `jei/jei-coverage #30` mod search shortcuts | built, config | `CP compat/jei/ModShortcuts.java` |
| `mob-and-block-tweaks #1` smaller squid | built, config | `CP mobs/SquidSize.java` |
| `creative-compat-publish #48` hitting empty corpses | built, config | `CP corpse/CorpseDecay.java` |
| `ui/names #11` Wardrobe backpacks | built | `CP mixin/WardrobeBackpackItemMixin.java` and five more |
| `wthit #18` engineering lines need goggles | built, config | `CP compat/GoggleRules.java`, `GoggleLines.java` |
| `misc-gameplay #15` map in the offhand | built, config | `CP mixin/OffhandMapMixin.java` |
| `jei/jei-ordering #15` potion and enchantment sorting | Java built; shows nothing until `order.js` uses it (step 7) | `CP compat/jei/PackOrderTree.java` |
| `jei/jei-ordering #11` | its Java was there since plan step 1 (the `technical` section with `atEnd`); only the fill is left (step 7) | - |
| `wild-crops #26` jungle rivers | built in Creative Delight, which places both plants | `CD crops/BiomeNearby.java`, `wild_crops.json` |

## 2. Player-visible changes

| What | Old | New |
|---|---|---|
| JEI effect page, text and slots | 90 px high | 135 px |
| Dioxide and Collapsing pages | up to 14 slots of sources | one slot that cycles through them |
| Villager inventory, villager box | slot-style frame, wide | 1 px gold line, 36 x 60, centered |
| Villager inventory, labels | uneven | Title, Armor, Clothes and level 18 px apart |
| Villager inventory, temperature | text only | frost or shivering when cold, sweat when warm, flames when burning |
| Nether fog | the game's own, or none with Distant Horizons | starts at 6 chunks, solid at 12 |
| Nether fog colors | vanilla | wastes dark red, basalt deltas black, crimson forest orange-red, warped forest teal, soul sand valley brown |
| Distant terrain in the Nether | 32 chunks | 12 chunks, without fog (fogged since, rulings B123 and `creative-compat-publish #66`) |
| Hummingbird feeder | sugar | also honey and every sweetener for drinks; bottles come back |
| `/cc nv` | - | operators: endless Night Vision on and off |
| Slime and Magma Cube | Slime, Magma Cube | Slime Cube, Magma Cube, with spawn eggs, subtitles and the bucket |
| Fuel tooltip | - | "Smelts 8 items" |
| JEI search `@create`, `@ie`, `@pc`, `@mca`, `@storage`, `@redstone`, `@engineering` | mods with the word in the name | the whole family of mods or items |
| Squid and glow squid | 0.8 blocks | 0.6 blocks, model and hitbox |
| Empty corpse | hits do nothing | 2 hits make it a skeleton, 2 more break it; no drops |
| Wardrobe's three backpacks | store items | "Decorative ... Backpack": wear and place only |
| WTHIT: wire and kitchen station lines; energy, fluid and progress bars on engineering blocks | always | only with goggles on |
| Map in the offhand | bobs, sways, tilts when hurt, drops while rowing | keeps still and stays up |
| Sugar Cane, rivers beside a jungle | 1 in 12 chunks | 1 in 6 |
| Rice, rivers beside a jungle | none | 1 in 6 chunks |

## 3. Fixes to part 3b

| Fix | What was wrong | Now | Checked by |
|---|---|---|---|
| Line after a death in the End | remembered by entity id, which changes at the respawn: never shown | by UUID, cleared at logout and server stop | `EndDeathLineTest`, with an id change |
| Waystones | every tool and a bare hand still broke them | the held stack itself is asked; both halves, waystones and sharestones; creative mode stays free | `WaystoneBreakingTest` |
| `/leaderboard` | FTB Essentials has the key `misc.leaderboard.enabled` but registers the command without reading it | `CP mixin/FtbLeaderboardMixin.java` makes the key count, so the default file line stays | mixin applied outside the game |
| Command Drum and the guard of a goose | true: the hook reached only pets with command modes | every pet in the drum's reach ends its guard | mixin applied outside the game |

Sections 2, 4 and 6 of [step6_3b_results.md](step6_3b_results.md) are corrected.

## 4. Existing worlds and clients

- Wardrobe backpacks that hold items still open so the items can be taken out; nothing can be put in, by hand or by machine.
- Squid already in the world take the new size when they are loaded again. `squidScale` must be the same on server and clients.
- Jungle river plants grow in new chunks only.
- Hits on a corpse are not saved; a corpse that gets items again starts over. Corpses with items, frozen ones, remains and those with loot
  not yet rolled cannot be hit.
- `creativecompat-common.toml` (both copies) was written again by Forge's own code from the new settings list. That also added keys of
  earlier 1.4.0 parts the file did not have yet, each at its default. If the game starts with the old jar first, Forge drops the new
  keys from `config/`; the copy in `configs_edited/` keeps them.

## 5. Tests

Headless, all passed: `tools/test_compat_rules.sh` (new, 85 checks: fog, search shortcuts, fuel line, corpse hits, End line, waystones,
goggles), `tools/test_jei_order.sh` (new potion and book cases), `tools/test_crop_placement.sh` (new: the jungle search and its two
placed features), `tools/test_wild_crops.sh`, `tools/test_pets.sh`, `tools/test_end_death.sh`, `tools/test_pack_config.sh`. The new mixins
were applied outside the game to the patched classes, with the other mods' mixins on the same classes where there are any: none failed.
`check_all.py --fast --changed --code`, last run: 108 run, 0 failed, 1 skipped (`test_queue_rows`, slow). Its first run failed two checks on files of part 3b, both fixed here:
`guard_pets.json` was indented with spaces, and `optional_ref_audit` did not know the Rare Ice data pack is off now that the jar has left `mods/`.

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| Effect page | JEI | open Dioxide, Collapsing and an effect with a long text | one cycling slot; more text per page, nothing overlaps | client |
| Villager screen | normal and Engineers GUI pack; villager in snow, desert, on fire | open the inventory | gold line, even labels, frost, sweat, flames | client |
| Nether fog | each of the 5 biomes, with and without Distant Horizons | stand and look far | section 2's distances and colors; one screenshot per biome | client |
| Distant terrain | Nether, render distance 8 | look between 8 and 12 chunks | how much the unfogged terrain stands out (section 7) | client |
| Overworld after the Nether | Immersive Portals | go to the Nether and back, look through a portal | Overworld distance and fog unchanged | client |
| Feeder | feeder with water | honey bottle, sugar, a bottled sweetener | filled, bottle back; second one refused; hummingbirds come | server |
| `/cc nv` | operator, player | run twice | on, off; unknown to the player | server |
| Slime names | - | egg, subtitle, bucket; `slimes = "SLIMES"`, F3+T | both pairs of names | client |
| Fuel line | - | hover coal, a stick, lava bucket, stone | "Smelts 8 items", 0.5, 100, no line | client |
| Search shortcuts | JEI | `@create`, `@storage`, `@engineering`, `@minecraft` | the families; the last as before | client |
| Squid | - | spawn both squid | smaller, hitbox fits, still swim and drop | client and server |
| Corpse | empty, filled, frozen and End corpse | hit each 4 times | skeleton, then gone; the filled and frozen ones unchanged | server |
| Backpacks | empty one, one filled in 1.3.0 | use, place, hopper in and out | does not open; opens and only gives out; sneak and empty hand picks it up | client and server |
| Goggles | connector, kitchen station, a Create tank, a furnace | look with and without goggles | lines and bars only with them; the furnace always | client |
| Offhand map | map in the offhand | walk, jump, get hurt, row | still, stays up; the main hand moves as before | client |
| Jungle river | new chunks, river in a jungle and in plains | count sugar cane and rice | about 167 and 167 per 1000 chunks; plains 83 and none | server |
| End line, waystone, leaderboard, drum | part 3b's test lines | the same | as written there | server |

## 6. Defaults taken

- Fog colors: `5A0C08`, `000000`, `C9552F`, `0C4F54`, `4B3826`, one shade per color name of the ruling.
- `/cc` needs permission level 2. A Night Vision from a potion is replaced, not kept.
- Squid at 0.75 of vanilla; 2 hits per corpse stage, by any player.
- Wardrobe: no config switch. The title inside a filled backpack is the mod's own.
- Goggles: Creative Compat hides the lines centrally, so Engineering and Atmosphere need no change. Left visible, to decide:
  block heat, mob temperature and thermometer (Creative Atmosphere), leftover slots of cooking pots, the harvest line, SecurityCraft, Tempad.
  Item lists stay visible too.
- Slimes: tips that say "Slimes" were left.
- "Beside a jungle" is any biome of `#minecraft:is_jungle` within 32 blocks. Cold rivers have neither plant.
- `crops_by_biome.md` lists both but leaves them out of the totals per 1000 chunks: the area of jungle rivers is not measured.

## 7. For the owner

The ruling of 2026-12-02 keeps fog off distant terrain. With the Nether's fog now ending at 12 chunks, terrain between the render distance (8)
and 12 chunks has no fog and will stand out against the fogged ground. `[fog] netherFarTerrainFog = true` puts the same fog on it and is
recommended. It is off, as ruled.

## 8. Not verified

- Everything in game: no client or server was run. The looks (fog, villager marks, effect page, map, squid) were not seen; the
  [villager previews](../../renders/villager_inventory/engineers.png) come from the preview tool.
- Whether shaders or Distant Horizons change the fog colors on screen.
- The jungle river rates in a generated world.
- `/leaderboard` and the drum fix as commands and clicks.

## 9. What later steps owe

| Step | What |
|---|---|
| 3d | block dyeing |
| 7 | `order.js`: `sort: ['potion', ...]` on the potions node (forms in the order of its list), `sort: ['enchantment', 'list']` on the books node, the fill of `technical` |
| Tests | CQ-CMP-41 (new fog) and SQ-CMP-40 (it looks for `[nether_fog]`) need new text; new rows for the corpse hits |
| Writeups | `creative_compat.md` (fog, new keys), `perf.md` (distant terrain in the Nether, 32 to 12), `wthit_lines.md` (goggles), `jei_ordering.md` 14 (new sorts), `crops.md` 2.8 and `plan_food_farming.md` 4.22 (jungle rivers), the villager writeup, changelog bullets |
| Release | jars: creativecompat, creativedelight, in one go |
| Compile | `development/creativeCompat/libs/` (git-ignored) now also holds FTB Essentials and Wardrobe |
