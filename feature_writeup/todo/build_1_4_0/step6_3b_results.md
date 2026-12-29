<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Step 6 part 3b results: End death, pets, waystones, vines, FTB, Rare Ice, fixes (2026-12-28)

Built, not installed, nothing run in game. Rulings and design: [plan](../../plan_1.4.0_build.md),
[step6_design.md](step6_design.md) sections 1 and 2, [step6_brief.md](step6_brief.md) 5.2 and 5.6. File list:
[step6_3b_files.csv](step6_3b_files.csv).
Short paths: CP, CA, CW = `development/creativeCompat`, `development/creativeAtmosphere`, `development/creativeWorldgen` (Java
package folders left out).

## 1. What was done

| Row or ruling | State | Main file |
|---|---|---|
| `misc-gameplay #5` End death, A16 | built | `CP death/EndDeath.java`, `KeepScope.java` |
| Pets: guard and marking (B100, B114, B116, A17) | built | `CP pets/PetGuard.java`, `GuardRules.java` |
| Pets: a bed before wandering (B158 pets, `mod-integration #257`) | built; it replaces "wander without a bed" of the task text | `CP pets/PetGuard.java`, `cats/CatModes.java` |
| Cozy cats in Follow stand still (found) | fixed | `CP mixin/CozyCatDiCommandMixin.java` |
| CT-231 | written with the new rule | `CP assets/creativecompat/loading_tips/tips.json` |
| CT-233, CT-261, CT-268 | held: the plan wants them confirmed in game. For CT-233 the code lets every player use the command (level 0) | - |
| A13 `structures/contents #10` waystones | tag and code built | `kubejs/data/creativecompat/kubejs/tags/blocktags.js`, `CP compat/WaystoneBreaking.java` |
| `structure-contents #2` waystone list | built, config | `CP mixin/WaystoneListHeightMixin.java` |
| `misc-gameplay #16` vines | built, config | `CP block/MossTint.java` |
| B32 FTB Essentials, FTB Chunks | defaults and the deploy tool's names built | `defaultconfigs/`, `tools/build_deploy.py` |
| B32 claims on Xaero's map | built: shown, claimed and unclaimed there | `CP claims/FtbClaims.java` |
| B27, B45, B81 Rare Ice | swap and lists done; jar moved to `disabledmods/` 2026-12-29 (section 3) | `CP data/creativecompat/swaps/rare_ice.json` |
| Razor wire for Steady and spiders | fixed | `CA mixin/IeRazorWireMixin.java` |
| Leaf thorns for Steady | fixed | `CA surface/LeafThorns.java` |
| Sky island height | fixed | `CW worldgen/SkyIslandStructure.java` |
| Hanging Cobweb lines | kept, not dead (section 6) | `kubejs/data/creativeatmosphere/kubejs/tags/passthrough_tags.js` |

## 2. Player-visible changes

| What | Old | New |
|---|---|---|
| Death in the End before the first dragon kill | items dropped or in a corpse, XP lost | inventory, worn items and XP kept; line "Ancient dragon magic preserved your form after death" (the line never came with this part's jar; fixed in [part 3c](step6_3c_results.md)) |
| Click order of a pet that slept in a pet bed | stay, follow, wander | one mode more: guard |
| Guarding pets that fight | - | attack hostile mobs within 10 blocks of the bed, let go at 16; "PETNAME has marked a hostile" |
| Guarding pets that do not fight, axolotls and frogs | - | the hostile mob glows for 3 s, same line, at most every 10 s |
| Pet that never slept in a pet bed | could wander | stays or follows; "Sleeping at a pet bed unlocks more modes" |
| Newly tamed pet | wanders | sits if taming made it sit, else follows |
| Command Drum, wander | every pet | only pets that slept in a pet bed |
| Command Drum, any command | - | ends a guard; for pets without command modes (goose, Alex's Mobs) only since part 3c |
| Cozy cats in Follow | stood still | follow and teleport to the owner |
| Cozy cat on guard, its line | "%s spotted a nearby threat: %s." | "%s has marked a hostile" |
| Cat without a bed, Follow line | "%s follows you. Link a Pet Bed for more modes" | "%s follows you", then the bed line |
| Waystones and sharestones | any pickaxe | diamond or netherite pickaxe; other tools and a bare hand do not break them (this part's jar still let every tool through; fixed in part 3c) |
| Waystone list | 60 % of the screen's height | 85 % |
| Vines | foliage color of the biome | grass color of the biome |
| FTB Essentials: warp, rtp, kickme, trashcan, enderchest, leaderboard, rec, nick | on | off, for operators too (leaderboard only since part 3c: the mod ignored that key) |
| FTB Chunks | 25 force-loaded chunks, own minimap, waypoints and death points | none; claims stay at 500 |
| Claims | FTB Chunks' own map | also on Xaero's World Map; right-click or drag there to claim and unclaim |
| Rare Ice | in ice caves | removed; placed blocks become ice, items frozen inside are lost |
| Razor wire | slows Steady players and spiders | only hurts them |
| Steady player walking in 6 or 7 leaf layers | pricked | not pricked, sprinting still is |
| Sky island, lowest layer | y 149 to 229 | y 150 to 230 |

`unreleased.md` line 125 still says rare ice forms only in ice caves: that half goes.

## 3. Rare Ice: the two commands

With the game closed, together with the install of the new Creative Compat jar (without its swap list the placed blocks turn to air):

```
mv mods/rare-ice-0.5.1.jar disabledmods/ && rm config/rare-ice.properties
python3 tools/gen_pack_manifest.py
```

The `mod_sides.md` row and `configs_edited/root_config/rare-ice.properties` are gone already, so the deploy preflight complains until
the jar moves. Its total (line 14) is a dated recount and was left. The gated mixins, the ice cave data pack and the dictionary key
stay: they do nothing without the mod and serve if it returns. `loot_config.json`, `loot_index.json` and `loot_census.md` name its
chest table until the next dump. Tests CSW-240 and FBB-39 are obsolete.

## 4. An existing server, world or client

Default files only reach new worlds. In each existing world, server stopped:

| File | Edit |
|---|---|
| `<world>/serverconfig/ftbessentials.snbt` | `enabled: false` in `teleportation.warp`, `teleportation.rtp`, and in `misc`: `kickme`, `trashcan`, `rec`, `nick`, `enderchest`, `leaderboard` (the last one counts only with the Creative Compat jar of part 3c) |
| `<world>/serverconfig/ftbchunks-world.snbt` | `max_force_loaded_chunks: 0`, `force_disable_minimap: true` |
| `local/ftbchunks/client-config.snbt` on each client | `in_world_waypoints: false`, `death_waypoints: false` |

A deploy's `world_serverconfig/` now holds the first two under the names the mods read. The limit does not touch chunks that are force
loaded already: run `/ftbchunks admin unload_everything` once (syntax read in the code, not run). New keys of
`creativecompat-common.toml` get their defaults by themselves.

## 5. Tests

Headless, all passed: `tools/test_end_death.sh` (76 checks), `tools/test_pets.sh` (164, new: `PetGuardTest` 30, `ClaimStoreTest`
16). All 13 classes with a new mixin were transformed outside the game with every injection required: 13 applied, 0 failed.

`check_all.py --fast --changed --code`, last run: 101 run, 0 failed, 7 skipped (6 wait for a compile of Creative Equipment, 1 is slow). The
run before it failed `test_perf_gen`, a timing check, while a second check_all shared the CPU; alone and in the last run it passed.

| Test | Setup | Action | Expected | Side |
|---|---|---|---|---|
| End death keeps | new world, no dragon killed; full inventory, armor, offhand, Curios, cosmetic armor, wallet, filled backpack, 30 levels | count, die in the End, respawn, count | the same counts, no drops, no corpse, line once | server, then client |
| End death, held stack | an item on the cursor and in the crafting grid | die with the inventory open | both kept, once | client |
| End death, vanishing | item with Curse of Vanishing | die in the End | kept | server |
| End death after the kill | dragon killed once | die in the End | corpse with everything, nothing kept | server |
| Death elsewhere | no dragon killed | die in the Overworld and Nether | corpse as before | server |
| End death off | `[end_death] keepInventory = false` | die in the End | corpse as before | server |
| Pet without a bed | tamed wolf, grizzly bear and crow that never slept | click through the modes | never wanders; bed line each time wander is skipped | server |
| Feeding while following | the same wolf in follow | feed it | still follows | server |
| New pet | tame a wolf and an Alex's Mobs pet | - | wolf sits, the other follows | server |
| Drum | one wolf with a bed, one without | drum on wander | only the first wanders | server |
| Wolf on guard | slept, bed 5 blocks away | click to guard; zombie at 8 blocks, then one at 20 | kills the first, line, ignores the second, stays when the owner leaves | server |
| Marking | sugar glider, axolotl and frog on guard | zombie at 8 blocks | glows, one line, no damage; next line after 10 s | server |
| Neutral mobs | wolf on guard | calm enderman and iron golem near | left alone | server |
| Guard ends | wolf on guard | click; drum; Poisonous Potato | next mode; the drum's mode; bed forgotten | server |
| Guard is saved | wolf on guard | leave the area and return; restart | still guards | server |
| Mounts | elephant and grizzly bear that slept | click, then sneak and click | mounts; guards | client |
| Goose and gorilla | slept | click through | stand, guard, sit; the gorilla's own sitting ends no guard | server |
| Cozy cat | without a bed, then with one | click to follow and walk off; click through | follows; the bed gives wander and guard | server |
| Cat on guard | zombie near, then a mob hooked with the feather | - | marks the first, attacks only the second | server |
| Waystone, wrong tool | waystone, sharestone | hand, iron pickaxe | no cracks, stays, still on the list | client and server |
| Waystone, right tool | - | diamond pickaxe; creative mode | breaks and drops; breaks | server |
| Waystone list | 15 waystones, GUI scale 2 | open the list | more per page than 1.3.0, buttons on the screen | client |
| Vines | swamp, jungle, plains | look at vines and cut vines | color of the grass, cave vines unchanged | client |
| FTB commands | new world, a player without permissions | tab-complete and run each | home, sethome, delhome, back, spawn, tpa work; the 8 are unknown | server |
| Claims on the map | FTB Chunks, two teams | claim by right-click and by drag; unclaim; look at the other dimension | color with an edge, tooltip with the team, change shows at once; other dimension refused | client |
| Force loading | - | force load a chunk | refused | server |
| Rare Ice gone | 1.3.0 world with placed rare ice and a stack | open it with the jar moved | both are ice, no missing-block warning | server |
| Razor wire | Steady player, spider, zombie | walk through | the first two at full speed and hurt, the zombie slowed | server |
| Thorns | Steady player, 6 leaf layers | walk 30 s, then sprint | no prick; pricks | server |
| Sky island | new chunks or `/locate` | read the lowest block | y 150 or higher | server |

## 6. Defaults taken

- **B158 pets over the task text:** no pet wanders without a bed, cats included. Cozy cats need a linked bed, as Cozy has it.
- Pets that wander already keep it until the next click. Pets born tame and pets tamed without vanilla's taming call (foxes, rabbits,
  axolotls, frogs) start in their mod's mode.
- Horses and their kin and chested elephants have no guard mode: every click on them does something else.
- Sneak and click for the guard mode where a plain click mounts: elephant, grizzly bear, saddled komodo dragon.
- The gingerbread man marks: it has no attack of its own, so it left the design's attack list.
- Only monsters count as hostile, neutral ones (Enderman) once angry. With the owner offline, pets on guard leave Creepers and Ghasts.
- The guard state is in Citadel's synced data, not in the persistent data of the design, so client and server read a click alike.
- End death has no `[mixins]` keys: one of its four mixins without the others would lose items. `[end_death] keepInventory` is the switch.
- Portstones and warp plates keep their tool.
- FTB Essentials' `leaderboard.enabled` stays in the default file: the key is the mod's own, and since part 3c Creative Compat makes the
  mod follow it.
- Force-loaded chunks look like claimed ones on Xaero's map. A selection may hold 1024 chunks.
- The razor wire fix is in Creative Atmosphere, not Common or Engineering: the list of mobs that pass webs is there.
- Hanging Cobweb: Creative Worldgen's `HeapAllowlist` keeps Biomes O' Plenty from registering it, so the part 2 change does nothing in
  the pack. The lines stay, because Creative Atmosphere with Biomes O' Plenty but without Creative Worldgen has the block.

## 7. Not verified

- Everything in game: no client or server was run. Drops of other mods at an End death were read from the code of the pack's jars only.
- Guarding of flying and swimming pets, patrol feel, and each Alex's Mobs pet's own idle goals against the guard goal.
- The look of claims on the map (strength of fill and edge) and of the vines.
- Whether Xaero's minimap redraws at once after a claim.

## 8. What later steps owe

| Step | What |
|---|---|
| 3c | unchanged: B17, B18, B61 to B64, the rest of audit F BUILD 8, JEI potion sorting, `wild-crops #26` |
| 7 | after the dump: Rare Ice out of the loot index, census and exports; tips CT-233, CT-261, CT-268 once seen in game |
| Release | jars: creativecompat, creativeatmosphere, creativeworldgen; Rare Ice out of the server's `mods/` too |
| Writeups | `pets.md`, `cozy_cats.md` (names the removed `clearDiCommand`), PETS-15, `melting.md` (Rare Ice), `structure_tuning.md` (island height) |
| Compile | `development/creativeCompat/libs/` (git-ignored) now holds FTB Chunks, FTB Teams, Architectury, Xaero's World Map and its library |
