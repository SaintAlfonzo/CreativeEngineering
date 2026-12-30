# Potions and brewing: custom potions, one potion fluid for every machine, splash/lingering parity, JEI

## 0. At a glance

| Part | Status |
|---|---|
| 12 `kubejs:*` potions from vanilla effects (resistance, health boost, absorption, glowing, saturation, wither, levitation, mining fatigue, hunger, nausea, blindness, darkness) with base / long / strong brews | DEPLOYED (in the 2026-09-27 initial commit; shipped since 1.0.3, live in 1.0.6); no test ids before this writeup |
| Java-registered potions for modded effects: Long Reach, Phantom Bane (Better Beacons), Magic Resistance (pack) | DEPLOYED; Magic Resistance reagent is a placeholder |
| Brewing mixes as item-agnostic `PotionBrewing.Mix` (MoreJS): one list drives the brewing stand, Create Automatic Brewing, the Create mixer and the IE Mixer | DEPLOYED |
| Alex's Mobs fixes (modifier steps on splash/lingering, poison resistance re-based, lava vision base on both mixers) and Rustic Delight haste made item-agnostic; duplicate-recipe trim (`PotionMixDedup`) | DEPLOYED (built 2026-09-06 to 2026-09-08), in-game check never recorded |
| Create Automatic Brewing rebuilt at load so the pack's potions are in it; item dragon's breath removed; dragon's breath **fluid** turns splash into lingering (heated mixer) | DEPLOYED |
| IE Mixer on Create's `create:potion` fluid (1500 mB), with splash and lingering parity, thick/mundane bases allowed | DEPLOYED |
| IE Refinery "Lingerification": regular or splash + 250 mB dragon's breath fluid -> lingering | DEPLOYED |
| IE Bottling Machine fills bottles from `create:potion` (IE's own potion bottling removed); IE fluid inputs by id and by NBT subset (`FluidTagInputMixin`) | DEPLOYED |
| JEI: Automated Potion Mixing and Lingerification pages, potion name and effects on IE fluid slots, every fluid in the ingredient list, Potion Bundles fixes for the Spout and Item Drain pages | DEPLOYED |
| Potion Bundles drain whole (3 charges, right bottle type) | DEPLOYED; a per-drain `TEMP diagnostic` log line is still in |

- **Pending:** nothing built and unshipped. PO-01 to PO-26 have never been run; the September in-game checklist was
  never recorded either ([todo.txt](todo/todo.txt) "Recently built, never explicitly closed out"). Findings F1 to F8
  (section 4) are open; F1 and F2 need your call.
- **Files to open:** [potions.js](../kubejs/startup_scripts/cooking/potions.js) (all potions and mixes),
  [PotionRecipeGeneratorsMixin.java](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/PotionRecipeGeneratorsMixin.java) (IE Mixer),
  [fluidbrewing/](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/fluidbrewing/) (dragon's breath, Lingerification, dedup),
  [potion_bottling.js](../kubejs/data/creativeengineering/kubejs/engineering/potion_bottling.js).
- **Knobs:** none in the toml. Potions, reagents and durations are code in `potions.js` (restart). Batch sizes and
  energy are constants in the Java classes (rebuild). Create's own `allowBrewingInMixer` (world server config) also
  gates the dragon's breath fluid brew.
- **How to look:** JEI -> any potion -> R. The log at load prints `[CE potions] added N item-agnostic potion mixes`,
  `Automatic Brewing: rebuilt N recipes`, `IE Mixer: +N splash/lingering potion recipes`, `Lingerification: generated N
  refinery recipes`, `potion mixer dedup: hid N BrewingRecipe(s)`.

## 1. Overview

Out of the box in 1.19.2 (Forge 43.3.9, Create 0.5.1.i, IE 9.2.4):

- **Brewing stand:** vanilla `PotionBrewing` mixes plus Forge `BrewingRecipe`s that mods register. Mods often lock
  theirs to the regular potion item and exact NBT, so a splash or lingering version can't be lengthened.
- **Create:** one potion fluid, `create:potion`, carrying `Potion` and `Bottle` (REGULAR / SPLASH / LINGERING) NBT.
  Automatic Brewing (Mechanical Mixer over a basin) is generated from the brewing lists at 1000 mB; the Spout fills
  bottles at 250 mB; the Item Drain empties them.
- **IE:** its own `immersiveengineering:potion` fluid. The Mixer gets regular-potion recipes generated from the
  brewing lists (no splash or lingering, and nothing from a thick or mundane base); the Bottling Machine has a
  generated potion bottling list.
- **Dragon's breath:** a vanilla item used to turn splash into lingering; Create: Central Kitchen adds a
  `create_central_kitchen:dragon_breath` fluid.

The pack picks `create:potion` as the one potion fluid, routes every IE machine onto it, makes every brew work for
every bottle type on every machine, and adds potions for effects that had none.

## 2. Reference

### 2.1 Pack potions (`kubejs:*`, from vanilla effects)

Lengthen is always redstone, amplify always glowstone dust. Times are base / long / strong (amplifier).

Registered as `creativecommon:<name>` by Creative Common (`kubejs_startup/creativecommon/effects/potions.js`). Their item
names (potion, splash, lingering, tipped arrow; base, long, strong: 120 keys, Wither as "Decay", Saturation as "Satiated")
are in the Common jar's `assets/creativecommon/lang/en_us.json` since 2026-11-28, moved from the pack's
`kubejs/assets/kubejs/lang/en_us.json` so a standalone Common names them (`creative-common-publish #24`; test CQ-CC13-05).

| Potion | Base | Reagent | Base | Long | Strong |
|---|---|---|---|---|---|
| Resistance | awkward | iron block | 3:00 | 8:00 | 1:30 II |
| Health Boost | thick | golden apple | 3:00 | 8:00 | 1:30 II |
| Absorption | mundane | golden apple | 2:00 | 5:00 | 2:00 II |
| Glowing | awkward | glow ink sac | 1:30 | 4:00 | |
| Saturation | thick | golden carrot | 5 ticks | | |
| Wither | mundane | wither rose | 0:40 | 1:30 | 0:20 II |
| Levitation | awkward | shulker meat slice (End's Delight, CD member; shulker shell if missing; was Ender's shulker filet, merged into the slice, and a boot without Ender's 1.2.2 stopped: SQ-ENM-03, 2026-11-03) | 0:40 | 1:30 | 0:20 II |
| Mining Fatigue | awkward | prismarine crystals | 1:30 | 4:00 | 0:30 II |
| Hunger | thick | rotten flesh | 0:30 | 1:00 | 0:15 II |
| Nausea | thick | pufferfish | 0:30 | 1:00 | |
| Blindness | mundane | ink sac | 0:30 | 1:00 | |
| Darkness | mundane | echo shard | 0:30 | 1:00 | |

No haste here: Rustic Delight already has one (2.3).

### 2.2 Java-registered potions (`creativeengineering:*`)

KubeJS's potion registry runs before any mod's mob effects exist, so potions for modded effects are a Forge
`DeferredRegister<Potion>` in Creative Common. All are 3:00, and 8:00 with redstone; those with levels (the first three, Magnet,
Experience) add 1:30 II with glowstone. The first three brew from thick.

| Potion | Effect | Reagent | Class |
|---|---|---|---|
| Long Reach | `better_beacons:long_reach` | wrappist shard (Geode+) | `CommonPotions` |
| Phantom Bane | `better_beacons:phantom_bane` | celestite shard (Geode+) | `CommonPotions` (must be Better Beacons' real effect object: its phantom-spawn check compares by identity) |
| Magic Resistance | `creativeengineering:magic_resistance` | amethyst shard (**placeholder**) | `CommonPotions` ([armor_effects.md](armor_effects.md) 2.5) |
| Water Walker | `vinery:water_walker` | lily pad, on awkward | `CommonPotions` (no strong form) |
| Lava Walker | `vinery:lava_walker` | fermented spider eye, on Water Walker (long on long) | `CommonPotions` (no strong form) |
| Magnet | `vinery:magnet` | iron block, on thick (awkward + iron block stays Resistance) | `CommonPotions` |
| Experience | `vinery:experience_effect` | bottle o' enchanting, on awkward | `CommonPotions` |

Creative Atmosphere's **Frost Immunity** (`creativeatmosphere:frost_immunity`, `long_frost_immunity`, 3:00 and 6:00;
registered with Cold Sweat loaded, in place of Cold Sweat's Ice Resistance since 2026-12-17, `temperature #130`) is brewed from
the mixes in `potions.js` (`FROST_POTION_MIXES`, Creative Brewing): Mundane Potion + mint leaves, + redstone for the long one;
without Neapolitan, Fire Resistance + fermented spider eye (long from long Fire Resistance). The soul sprout recipe is gone;
old Ice Resistance bottles load as Frost Immunity. Test: CSW-13 ([cold_sweat.md](cold_sweat.md)).

### 2.3 Other mods' potions made to work everywhere

| Source | Steps re-added as item-agnostic mixes | Why |
|---|---|---|
| Alex's Mobs | lengthen: knockback resistance, lava vision, bug pheromones, soulsteal, clinging; komodo spit -> long poison resistance; amplify: knockback resistance, soulsteal; gazelle horn + Swiftness II -> Speed III | AM locks them to the regular potion item; splash/lingering couldn't be modified and the mixers couldn't see them |
| Alex's Mobs | centipede leg + Poison II -> Poison Resistance | AM brews it from a poison-bottle item, which no mixer can use; AM's own stand recipe still works too |
| Alex's Mobs | Lava Vision base: Create mixer 1000 mB lava + bone serpent tooth, heated ([lava_vision.js](../kubejs/server_scripts/magic/lava_vision.js)); IE Mixer 1500 mB lava + tooth (`PotionRecipeGeneratorsMixin`) | AM brews it from a lava-bottle item |
| Rustic Delight | golden coffee beans + awkward -> Haste; redstone, glowstone steps | RD's own `IBrewingRecipe` class is invisible to both mixers |
| Fungi Delight (port, 2026-10-23) | truffle + awkward -> Burrowing 3:00; redstone -> 8:00; glowstone -> Burrowing II 1:30. Registered in the port's Java as vanilla `PotionBrewing` mixes, not Forge brewing recipes, so the stand, Create Automatic Brewing, both mixers, bottling, splash / lingering, the potion buckets and tipped arrows all see them. Burrowing: shovel-mineable blocks break 1.5x (I) / 2x (II) faster. Weak Stomach (harmful, from inky caps and durian) has no potion | upstream used `BrewingRecipeRegistry`, which the mixers miss ([fungi_delight.md](fungi_delight.md) 5.1.4) |
| Buzzier Bees / vanilla | four-leaf clover + awkward -> Luck, redstone -> long; silverfish bottle + awkward -> Unluck, redstone -> long | Luck had no brew. Reagent marked "TODO: better/magic ingredient" (`potions.js` line 86). Out of date: Buzzier Bees already brews Luck from the clover and lengthens Bad Luck, so rows 1, 2 and 4 are duplicates; only silverfish -> Bad Luck is new ([effects.md](effects.md) F6) |

Alex's Mobs was the only mod found whose potions couldn't be modified as splash or lingering (audit of every brew):
Quark, Buzzier Bees and PuzzlesLib mods use `PotionBrewing` mixes, Geode Plus's `IBrewingRecipe` keeps the bottle type,
and SecurityCraft, Botania's Brewery and MineColonies potions are not stand brewing. Create's mixer also reads Forge
recipes, but only `instanceof BrewingRecipe` (Alex's Mobs' are, Geode Plus's are not).

### 2.4 Machines

| Machine | What it does | Batch | Set up by |
|---|---|---|---|
| Brewing stand | every mix above, every bottle type | 1 to 3 bottles | MoreJS `registerPotionBrewing` |
| Create Automatic Brewing (Mechanical Mixer + basin) | every mix and container conversion, rebuilt after MoreJS adds the pack's | 1000 mB | `potions.js` part 3 (postInit) |
| Create mixer, dragon's breath | splash + 250 mB dragon's breath fluid -> lingering, **heated**; the item dragon's breath recipe is removed | 1000 mB | `DragonBreathBrewing` + `MechanicalMixerBlockEntityMixin` |
| IE Mixer | every mix in REGULAR, SPLASH and LINGERING; per potion REGULAR + gunpowder -> SPLASH and SPLASH + dragon's breath item -> LINGERING; thick/mundane bases | 1500 mB (into lingering: 1000 mB) | `PotionRecipeGeneratorsMixin`, `PotionHelperMixin` |
| IE Refinery, Lingerification | REGULAR or SPLASH + 250 mB `#forge:fluid/dragon_breath` -> LINGERING, 120 RF/t | 1000 mB | `Lingerification` + `data/creativeengineering/recipes/lingerification_list.json` |
| IE Bottling Machine | 250 mB `create:potion` + glass bottle -> potion / splash / lingering item, per potion | 250 mB | [potion_bottling.js](../kubejs/data/creativeengineering/kubejs/engineering/potion_bottling.js) |
| Create Spout / Item Drain | Create's own bottle fill and empty | 250 mB | Create |

`#forge:fluid/potion` is only `create:potion` (IE's potion fluid is taken out of it, [fluidtags.js](../kubejs/data/creativeengineering/kubejs/tags/fluidtags.js)
line 66). Potion buckets and tipped arrows on these machines: [potion_buckets.md](potion_buckets.md).

### 2.5 JEI

- **Automated Potion Mixing** (catalyst: IE Mixer): every IE Mixer recipe that outputs `create:potion`, moved off
  IE's Mixer page. Same layout as the Mixer page.
- **Lingerification** (catalyst: IE Refinery): the refinery recipes that output lingering `create:potion`, moved off
  IE's Refinery page.
- Both fall back to IE's own pages if the category fails to build (logged as "JEI category disabled").
- **Potion lines on fluid slots:** IE's Mixer, Bottling Machine, Refinery, Squeezer and Fermenter pages show the
  potion's name and effect lines on any fluid slot with a `Potion` tag, like Create's own pages.
- **Fluid list:** [fluid_jei.js](../kubejs/client_scripts/fluid_jei.js) adds every still fluid (not `flowing_*`, not
  the dead placeholders) to JEI's ingredient list, and one regular `create:potion` stack per potion.
- **Create's Automatic Brewing page** shows the dragon's breath fluid brews (re-added after the rebuild clears the
  list).

### 2.6 Potion Bundles (Potion Bundles 1.6)

- Item Drain or hose pulley on a bundle: the whole bundle, `Uses` × 250 mB (750 mB full), in the right bottle type
  (splash and lingering bundles aren't Create's splash/lingering items, so Create read them as regular), plus that
  many glass bottles (`PotionFluidHandlerMixin`).
- JEI: no fake "Spout fills a bundle" recipe (`SpoutCategoryMixin`); the Item Drain page shows the full amount
  (`ItemDrainCategoryMixin`; its bottle count still shows 1).

## 3. What the pack changes

- **One file for potions:** [potions.js](../kubejs/startup_scripts/cooking/potions.js) registers the `kubejs:*` potions,
  adds every mix, and rebuilds Automatic Brewing. A mix whose potion isn't registered logs `[CE potions] mix skipped`.
- **Why `Mix`, not `BrewingRecipe`:** Create's and IE's generators read `PotionBrewing.POTION_MIXES` for every bottle
  type; a Forge `BrewingRecipe` is item-specific. One list then feeds every machine.
- **Automatic Brewing rebuild:** Create fills `PotionMixingRecipes.ALL` / `BY_ITEM` in a static block during mod setup,
  before MoreJS adds the pack's mixes. At postInit the script calls the private `createRecipes()` /
  `sortRecipesByItem()` again by reflection and swaps the lists in, re-adds `DragonBreathBrewing.FLUID_BREWING`
  (which the clear wiped), and removes every recipe with a dragon's breath item ingredient.
- **Dedup:** Alex's Mobs steps exist both as AM's `BrewingRecipe` and as the pack's `Mix`, so both generators made
  each one twice. `PotionMixingRecipesMixin` (Create) and `PotionHelperMixin` (IE) redirect
  `BrewingRecipeRegistry.getRecipes()` to `PotionMixDedup.withoutMixDuplicates`, which drops a `BrewingRecipe` whose
  from -> to pair a `Mix` already covers.
- **IE Mixer on `create:potion`:** `PotionRecipeGeneratorsMixin` redirects the input and output fluids of
  `registerPotionRecipe` to `create:potion` (water stays plain water), skips recipes with an `EMPTY` input (AM's
  bottle bases), and at the end of `initPotionRecipes` appends the splash and lingering copies, the container
  conversions and the lava vision base. `PotionHelperMixin` turns IE's `== MUNDANE` / `== THICK` skips into no-ops.
- **IE fluid inputs:** `FluidTagInputMixin` lets an IE recipe JSON name a fluid by id (`"fluid": "create:potion"`), and
  matches recipe NBT as a subset of the stack's NBT instead of exact equality (so extra keys such as
  `CustomPotionColor` don't break a match). It applies to every IE recipe with a fluid input: strictly more
  permissive.
- **Bottling:** `potion_bottling.js` removes `immersiveengineering:potion_bottling_list` (the only way to remove its
  generated sub-recipes) and writes one bottling recipe per potion × bottle type.
- **Create mixer and fluid reagents:** the mixer only looks up item reagents (`BY_ITEM`), so
  `MechanicalMixerBlockEntityMixin` appends any `FLUID_BREWING` recipe that matches the basin to
  `getMatchingRecipes()`.
- **Lingerification:** registered as an IE generated-list generator (`creativeengineering:lingerification_list`)
  pulled in by a one-line datapack recipe, so the sub-recipes are real `RefineryRecipe`s the Refinery and JEI see.
- **JEI categories:** registered in `DragonBreathingJEI` (the pack's JEI plugin); each swaps its IE parent's private
  `type` field by reflection. `JEIHelperMixin` filters the same recipes out of IE's own pages.

### 3.1 Traps when changing these mixins and scripts

- **kubejs-immersive-engineering intercepts every `immersiveengineering:*` recipe,** raw JSON included. A by-id
  `"fluid"` input throws and the recipe silently fails to register, so KubeJS recipes use fluid tags (the by-id form
  of `FluidTagInputMixin` is for jar data). Unknown keys and `nbt` sub-keys survive, but the mixer schema strips NBT
  off a fluid `result`: such recipes are built in Java (the IE Mixer's lava vision). IE reads a fluid result's `tag` as
  an SNBT string.
- **`JEIHelperMixin` redirects:** the slice needs `ordinal = 0`, or it also catches IE's later `getFiltered` calls, the
  cast throws and every IE JEI page after the Refinery disappears. The handler is non-static (like its target) and
  keeps the `JEIHelper` receiver parameter; otherwise the required mixin config fails and the game crashes at JEI setup.
- **IE fluid slot tooltips:** the Refinery's two input slots have no `addTooltipCallback`, so that mixin redirects
  `addIngredients` for them; the other categories redirect `addTooltipCallback`.
- **IE Refinery inputs** match in either tank order.
- `immersiveengineering:potion` fluid is neither produced nor consumed; IE's chemthrower potion spray and potion bullets
  still work (shared fluid tag, items).
- If the log says `Automatic Brewing: rebuild FAILED` (reflection blocked), the fallback is a Creative Common
  `@Invoker` on `createRecipes` / `sortRecipesByItem`.
- **No refmap in Creative Common:** `@Accessor` on a Minecraft field fails the annotation processor; read
  `POTION_MIXES` / `CONTAINER_MIXES` by reflection with the SRG name.
- **Rhino in `potions.js`:** a Java class object is `X.__javaObject__`, not `X.class`, and a `const` inside a `try`
  throws "redeclaration of var" (use a function-scoped `var`). Either one silently kills the whole `postInit` block.

## 4. Limits and decisions

- **Without MoreJS** (a minimal instance): `potions.js` part 2 skips the brewing mixes with a warning instead of a
  `MoreJSEvents is not defined` startup error (2026-11-06); the potions themselves still register. Without Create,
  part 3 (the Automatic Brewing rebuild) is skipped the same way.

### Findings (2026-10-18)

- **F1. Batch sizes differ between machines.** DECIDED 2026-10-29 (owner, `potions/potions #2`): one lingering rate
  everywhere, 1000 mB per 250 mB of dragon's breath or per dragon's breath item: Create mixer, IE Mixer's step into
  lingering, Lingerification. The IE Mixer keeps 1500 mB for regular and splash brewing.
- **F2. Lingering from regular, only on the Refinery.** DECIDED 2026-10-29 (owner): keep the Refinery shortcut (TODO `potions/potions #3`, no change). Lingerification takes regular or splash; the Create
  mixer and the IE Mixer only convert splash (vanilla's rule). Keep the Refinery as the shortcut, or drop its
  regular -> lingering recipes.
- **F3. Placeholder reagents:** Magic Resistance (amethyst shard, `potions.js` line 72) and Luck (four-leaf clover,
  line 86). In [TODO](todo/todo.csv) `potions/potions #4`.
- **F4. `TEMP diagnostic` log on every bundle drain** (`PotionFluidHandlerMixin` line 62). One INFO line per bundle
  emptied. In [TODO](todo/todo.csv) `tooling/patchermod-cleanup #1`; delete it.
- **F5.** FIXED 2026-10-19 (javadoc names `potions.js` part 3). **Stale doc:** `DragonBreathBrewing`'s javadoc says the item dragon's breath mixes are stripped by
  `kubejs/startup_scripts/changes/dragon_breath.js`; there is no such file, it's `potions.js` part 3.
- **F6.** FIXED 2026-10-27 ([pack_hygiene.md](pack_hygiene.md) 3.3 finding 13, TODO `tooling/conventions #1`, PH-07). **Raw `e.custom` in `potion_bottling.js`.** Bottling, filling and emptying are hand-written JSON, against the
  NCH-helper rule in CLAUDE.md. `NCH.ieBottling` already exists (use it with an NBT fluid), `NCH.createFilling`
  covers the Spout and `NCH.createEmptying` the Item Drain (`neoCraftHelper.js` line 1449, added in 1.0.8). One gap:
  `ieBottling` writes its results through `_itemJson`, which drops item NBT, so it needs `_nbtItemJson` before the
  potion results can move onto it (also used by [potion_buckets.md](potion_buckets.md); TODO `tooling/conventions #1`).
- **F7. A bottling recipe for every potion, including ones no machine can fill.** The loop skips only
  `minecraft:empty`; `minecraft:water` gets `create:potion{Potion:water}` recipes, but Create stores water bottles
  as plain water, so those never run. Harmless, they only add JEI entries.
- **F8. Saturation is 5 ticks** with no long or strong version, so it's a small instant top-up of food. Drink one while hungry
  to see how much it restores, and say if it should be stronger.

### Known limits

- **Automatic Brewing isn't rebuilt on `/reload`:** brewing lists are startup data; any change needs a restart.
- **Item-locked mod brews:** a mod brew not re-added as a `Mix` (2.3) only works on the brewing stand with the exact
  item it was written for.
- **Fluid list shows regular only:** splash and lingering `create:potion` stacks look the same and aren't added.
- **Potion Bundles' JEI drain entry still shows 1 bottle** back; the real drain gives one per charge.

### Rejected options

- **Per-potion KubeJS recipes for each machine:** hundreds of recipes per machine and per bottle type, and every new
  potion would need its own. The generators already walk the brewing lists; the mixins point them at one fluid.
- **Keeping IE's potion fluid:** two incompatible potion fluids; Create's has the bottle type, IE's doesn't.
- **Dragon's breath item in Create's mixer:** removed for the fluid version (CCK makes the fluid; the mixer can't hold
  250 mB of an item).

## 5. File map

- [startup_scripts/cooking/potions.js](../kubejs/startup_scripts/cooking/potions.js): potions, mixes, Automatic Brewing rebuild.
- [server_scripts/engineering/potion_bottling.js](../kubejs/data/creativeengineering/kubejs/engineering/potion_bottling.js): IE bottling per potion (and bucket recipes, see potion_buckets.md).
- [server_scripts/magic/lava_vision.js](../kubejs/server_scripts/magic/lava_vision.js): Create mixer lava vision base.
- [client_scripts/fluid_jei.js](../kubejs/client_scripts/fluid_jei.js): fluids in JEI's list.
- [server_scripts/tags/fluidtags.js](../kubejs/data/creativeengineering/kubejs/tags/fluidtags.js): `#forge:fluid/potion`, `#forge:fluid/dragon_breath`.
- patcherMod [fluidbrewing/](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/fluidbrewing/): `DragonBreathBrewing`, `Lingerification`, `PotionMixDedup`; run from common setup (`CreativeEngineering.java` lines 287-288).
- patcherMod [potion/](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/potion/): `CommonPotions` (one `DeferredRegister<Potion>` over a row table: effect, optional required mod, base / long / strong trio; Better Beacons rows skipped without the mod; registered in `CreativeEngineering.java`).
- Mixins: [PotionRecipeGeneratorsMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/PotionRecipeGeneratorsMixin.java), [PotionHelperMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/PotionHelperMixin.java), [PotionMixingRecipesMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/PotionMixingRecipesMixin.java), [MechanicalMixerBlockEntityMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/MechanicalMixerBlockEntityMixin.java), [FluidTagInputMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/FluidTagInputMixin.java), [PotionFluidHandlerMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/PotionFluidHandlerMixin.java), [SpoutCategoryMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/SpoutCategoryMixin.java), [ItemDrainCategoryMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/ItemDrainCategoryMixin.java), [JEIHelperMixin](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/mixin/JEIHelperMixin.java), and the IE category tooltip mixins (Mixer, BottlingMachine, Refinery, Squeezer, Fermenter `...RecipeCategoryMixin`).
- JEI: [compat/DragonBreathingJEI.java](../development/creativeEngineering/src/main/java/com/SaintAlfonzo/creativeengineering/compat/DragonBreathingJEI.java) (registers both pages), [AutomatedPotionMixingCategory](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/compat/AutomatedPotionMixingCategory.java), [LingerificationCategory](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/compat/LingerificationCategory.java), [PotionFluidTooltip](../development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/compat/PotionFluidTooltip.java); lang keys in patcherMod `assets/creativeengineering/lang/en_us.json`.
- Not here: the dragon-breathing fan type (backlog row 6), potion buckets and machine-tipped arrows ([potion_buckets.md](potion_buckets.md)), effects on gear ([armor_effects.md](armor_effects.md)).

## 6. Offline checks

None scripted. The log lines in section 0 are the quickest check after a boot: each count should be non-zero, and
there should be no `[CE potions] mix skipped` or `Automatic Brewing rebuild FAILED` line. All mixin targets are
`remap = false` against Create, IE and Potion Bundles jars that aren't in the repo; only a boot proves them.

## 7. In-game test suite

Creative for setup, survival-like for the machines. Use JEI (R / U) and F3+H.

- [x] **PO-01 Load log:** after a boot, `logs/latest.log` has non-zero counts for all five lines in section 0 and no
  `mix skipped` or `FAILED` line. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-01).*
- [x] **PO-02 Pack potion, stand:** brewing stand, awkward potion + iron block -> Potion of Resistance; + redstone ->
  8:00; + glowstone -> Resistance II 1:30. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-04).*
- [x] **PO-03 Thick and mundane bases:** thick + golden apple -> Health Boost; mundane + echo shard -> Darkness. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-04).*
- [x] **PO-04 Modded effect potions:** thick + wrappist shard -> Long Reach; thick + celestite shard -> Phantom Bane;
  drink Phantom Bane and skip three nights -> no phantoms. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-04).*
- [x] **PO-05 Splash modifiers (AM):** splash Potion of Knockback Resistance + redstone in a brewing stand -> long
  splash version (failed before the fix). *2026-12-04 scratch server PASSED (r1204, SQ-W2D-04).*
- [x] **PO-06 Poison resistance re-base:** Potion of Poison II + centipede leg -> Poison Resistance; AM's poison bottle
  route still works. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-04).*
- [x] **PO-07 Haste:** awkward + golden coffee beans -> Haste, in the brewing stand and in the Create mixer. *2026-12-04 scratch server PASSED (r1204, SQ-W2D-04).*
- [ ] **PO-08 Automatic Brewing has pack potions:** JEI Automatic Brewing page shows awkward + iron block ->
  Resistance. A heated basin with 1000 mB awkward potion + an iron block under a Mechanical Mixer brews it.
- [ ] **PO-09 No duplicate AM recipes:** JEI Automatic Brewing for long lava vision -> exactly one recipe per bottle type.
- [x] **PO-10 Dragon's breath item gone from Create:** JEI shows no Automatic Brewing recipe with a dragon's breath item. *2026-12-04 scratch server PASSED (r1204, SQ-W3D-08).*
- [ ] **PO-11 Dragon's breath fluid, Create:** heated basin, 1000 mB splash Swiftness + 250 mB dragon's breath fluid,
  mixer -> 1000 mB lingering Swiftness. Unheated -> nothing. JEI Automatic Brewing lists the recipe.
- [ ] **PO-12 IE Mixer regular:** IE Mixer with 1500 mB awkward `create:potion` + iron block -> 1500 mB Resistance
  `create:potion`.
- [ ] **PO-13 IE Mixer splash parity:** 1500 mB splash Resistance + redstone -> long splash Resistance.
- [ ] **PO-14 IE Mixer container conversions:** 1500 mB regular + gunpowder -> splash; 1000 mB splash + dragon's breath
  item -> 1000 mB lingering.
- [ ] **PO-15 IE Mixer thick base:** 1500 mB thick + golden apple -> Health Boost (blocked before `PotionHelperMixin`).
- [ ] **PO-16 IE Mixer lava vision:** 1500 mB lava + bone serpent tooth -> Lava Vision. Create mixer: 1000 mB lava +
  tooth, heated -> Lava Vision.
- [ ] **PO-17 Lingerification:** IE Refinery, 1000 mB regular Resistance + 250 mB dragon's breath fluid -> 1000 mB
  lingering Resistance; same from splash.
- [x] **PO-18 IE Bottling:** Bottling Machine, `create:potion` Resistance + glass bottles -> Potions of Resistance
  (250 mB each). Splash and lingering fluids give splash and lingering bottles. IE's own `immersiveengineering:potion`
  bottling recipes are gone from JEI. *2026-12-04 scratch server PASSED (r1204, SQ-W3D-08).*
- [ ] **PO-19 JEI pages:** JEI shows "Automated Potion Mixing" with the IE Mixer as catalyst and "Lingerification" with
  the Refinery; IE's own Mixer and Refinery pages have no potion recipes.
- [ ] **PO-20 JEI fluid tooltips:** hover the fluid slots on Automated Potion Mixing, Lingerification and the Bottling
  Machine page -> potion name and effect lines (e.g. "Resistance (3:00)"), not just "Potion 1500 mB".
- [ ] **PO-21 JEI fluid list:** search `@create` or "Potion of" in the ingredient list -> `create:potion` stacks per
  potion; dragon's breath fluid present; no `flowing_*` entries.
- [ ] **PO-22 Bundle drain:** a full splash potion bundle into an Item Drain -> 750 mB splash `create:potion` + 3 glass
  bottles; the bundle is used up.
- [ ] **PO-23 Bundle JEI:** the Spout page has no recipe that fills a potion bundle; the Item Drain page shows 750 mB
  for a full bundle.
- [x] **PO-24 Strong Magic Resistance:** thick + amethyst shard -> Magic Resistance; + glowstone -> Magic Resistance II. *2026-12-04 scratch server PASSED (r1204, SQ-W3D-08).*
- [x] **PO-25 Luck:** awkward + four-leaf clover -> Potion of Luck; + redstone -> long Luck. *2026-12-04 scratch server PASSED (r1204, SQ-W3D-08).*
- [x] **PO-26 Speed III:** Swiftness II + gazelle horn -> Speed III (AM), on the brewing stand and in the Create mixer. *2026-12-04 scratch server PASSED (r1204, SQ-W3D-08).*
- [ ] **PO-27 Burrowing:** awkward + truffle -> Burrowing, + redstone -> long, + glowstone -> Burrowing II, on the brewing stand, in the Create mixer and the IE Mixer; JEED shows the Burrowing and Weak Stomach descriptions (= FGD-18, FGD-37).
- [ ] **PO-32 Lingerification rate:** IE Refinery, 1000 mB splash Resistance + 250 mB dragon's breath -> 1000 mB lingering
  Resistance, as the Create mixer and the IE Mixer.

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **PO-39:** ([c_gameplay.qb](todo/build_1_4_0/tests_draft/c_gameplay.qb)) One Haste potion: brewing in the stand. Action: `/cdevtest potion` for the brewing steps, also with a splash bottle; one brewing stand with golden coffee beans. Expected: Awkward + golden coffee beans = creativecommon:haste, redstone long, glowstone strong, fermented spider eye Miner's Delight Mining Fatigue; the splash bottle keeps its kind; Awkward + Copper Carrot = Night Vision; Awkward + prismarine crystals = Creative Common's Mining Fatigue; the stand makes it.
- [ ] **PO-40:** ([c_gameplay.qb](todo/build_1_4_0/tests_draft/c_gameplay.qb)) Old Haste bottles of Rustic Delight and Miner's Delight work as the new one. Action: a bot drinks a bottle of `rusticdelight:strong_haste`, then, cleared, one of `miners_delight:haste` and one of `miners_delight:long_haste`. Expected: Haste II for 90 s; Haste I for 3 min; Haste I for 8 min.
- [ ] **PO-41:** ([h_brewing_server.qb](todo/build_1_4_0/tests_draft/h_brewing_server.qb)) Potions of Fleet-Footed and Climbing: the brewing steps, 3 and 8 minutes, no strong form. Action: `potion` with each ingredient; six brewing stands; a bot drinks all four. Expected: Swiftness II + roadrunner feather, Leaping + dried banana, redstone on both, gunpowder on Climbing; glowstone does nothing; 3600 and 9600 ticks, Climbing with Jump Boost I for the same time.
- [ ] **CQ-PO-42** ([h_client.qb](todo/build_1_4_0/tests_draft/h_client.qb)): Names and times of the Fleet-Footed and Climbing potions, all four bottle kinds; their JEI brewing pages. Action: tooltip texts of the drinkable, splash and lingering bottle and the arrow, short and long; the JEI uses of the roadrunner feather and the dried banana. Expected: text: eight names without a raw key, 3:00 and 8:00, Climbing lists Jump Boost; LOOK: the brewing pages.

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [x] **PO-43:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Water Walker, Lava Walker, Magnet and Experience: every mix, no strong walkers, Resistance keeps its mix. Expected: each mix gives the potion of the table; Awkward + iron block stays Resistance; glowstone gives nothing on the walkers and no strong walker is registered; no skipped mix in the boot log. *2026-12-29 scratch server PASSED (r1229).*
- [x] **PO-44:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Brewing stands: Magnet from a Thick Potion, long Lava Walker from long Water Walker, Splash Magnet, Water Walker. Expected: the four potions of the title. *2026-12-29 scratch server PASSED (r1229).*
- [x] **PO-45:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) All ten bottles drunk: 3, 8 and 1:30 minutes, level II on the two strong ones. Expected: 3600, 9600 and 1800 ticks. *2026-12-29 scratch server PASSED (r1229).*
- [x] **PO-46:** ([b_server.qb](../tools/scratch_query/batches/r1229/b_server.qb)) Create mixer: 1000 mB Thick Potion and an iron block give 1000 mB Magnet. Expected: the basin holds create:potion with creativecommon:magnet, 1000 mB, and no iron block. *2026-12-30 scratch server PASSED (r1229).*
- [ ] **PO-47:** ([k_client.qb](../tools/scratch_query/batches/r1229/k_client.qb)) Names and times of the four new potions, all bottle kinds; their JEI brewing pages. Expected: no raw key; 3:00, 8:00, level II 1:30; LOOK: the brewing pages.
- [ ] **PO-48:** ([k_client.qb](../tools/scratch_query/batches/r1229/k_client.qb)) Colors: Water Walker is blue, Lava Walker orange-red: bottles, splash, lingering, arrow, tank, particles. Expected: LOOK: blue 3296E6 against orange-red CC3300 everywhere.

## 8. History

- 2026-09-06 to 2026-09-08: potion fluid rework: IE Mixer, Bottler and Refinery on `create:potion`, splash/lingering parity,
  Lingerification, dedicated JEI pages, IE fluid tooltips, AM brewing fixes. Built and deployed; the in-game checklist
  was never recorded.
- By 2026-09-27 (initial git commit): all of the above plus the `kubejs:*` potions, Better Beacons and Magic Resistance
  potions, Rustic Delight haste, Luck; shipped with 1.0.3.
- 2026-10-18: this writeup; findings F1 to F8; tests PO-01 to PO-26. No code changed.
- 2026-10-19: F5 fixed (DragonBreathBrewing javadoc; source only, ships with the next Creative Common build).
- 2026-10-23: Fungi Delight port: Burrowing potions as `PotionBrewing` mixes (2.3), JEED text for Burrowing and Weak
  Stomach, PO-27. Built, scratch test queued.

## Owner ideas (scratchpad 2026-10-26)

- Every vanilla effect (luck, haste, ...) brewable through the pack's own systems, overriding other mods' routes: `potions/potions #10`. Luck in JEI is N-05.

## 9. Owner effect change list (scratchpad 2026-10-27)

TODO rows: `potions/effects` (last rows). BUILT 2026-10-31 except Oiled (`#12`): swaps and removals, compounds,
copper poisoning are in [effects.md](effects.md) 2.6 to 2.8. Decided 2026-10-31: Caffeinated uses Phantom Bane and
Phantom Bane ending resets Time Since Rest; the golden apple wine gives the enchanted golden apple set and its own
effect is removed; Crab Shell (no crab claw exists) brews Knockback Resistance; Restfulness went with Insomnia (the
Flare's only source).

- Knockback resistance: bear hair or crab claw can be brewed for it and drops Resilience.
- Agility / climbing: swap every Agility to Climbing, durations unchanged.
- Restful: drop it, and drop the flare mob and every reference to it.
- Caffeinated: make Phantom Bane a sub-effect. First determine which phantom prevention is better, then add a
  'Phantom Bane' line to the 'When applied:' tooltip. Extend the effect description system so compound effects list
  their parts accurately.
- Teleport: move every chorus effect to Teleport.
- Power Outage: remove.
- Stimulation: a compound of Refreshing and Sweetening; behavior unchanged.
- Recovering: compound; identify every other compound effect.
- Golden apple (wine): find a better 'best effect'; compound as is, updated if it changes; rename it if unchanged.
- Double jump: compound.
- Copper poisoning (new): from wearing or carrying fully oxidized copper gear for too long. Damage dealing is replaced by
  plain Poison. Every 5 minutes (+- 2 minutes random, configurable) while a fully oxidized piece is worn or in the
  hotbar or offhand, roll for the effect; more fully oxidized pieces raise the chance; the poison is short and its
  duration grows with the piece count. Analyze the performance cost of scanning for oxidized gear first.
- Oiled: remove it from fish oil; decide where the effect comes from (a chemical thrower without igniter?).
- 2026-10-31: scratchpad notes translated into TODO rows (`potions/enchanting #8`). No code changed.
