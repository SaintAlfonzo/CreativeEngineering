# Creative Compat

Written 2026-11-01 (Creative Split wave 3, [creative_split.md](creative_split.md) 7.6; TODO `creativesplit/compat #5`).
Publishing as 1.0.0: [project page](project_pages/creative_compat.md),
[file changelog](project_pages/creative_compat_changelog_1_0_0.md), [plan_wave1_publish.md](plans_archive/plan_wave1_publish.md). The
page was checked against the `1.0.0+db212e956` jar on 2026-11-24.

Written for: the owner and agents working on the split. Own mod `creativecompat` (development/creativeCompat,
`creativecompat-1.0.0.jar`, side both): the pack's tweaks to third-party mods that have no wider system of their own,
plus the features moved from Creative Common and Raspberry Pie in wave 2 (section 1).

> **Moved to Creative Atmosphere (2026-12-06, row `creative-split #1`):** surface and pass-through (`surface/`), melting,
> item physics, gravity, shrapnel, the field of view part of Fleet Footed and the Snow! Real Magic code now live in
> [creative_elements.md](creative_elements.md) (`development/creativeAtmosphere`, config `creativeatmosphere-common.toml`,
> where [agent_notes/creative-elements-split.md](agent_notes/creative-elements-split.md) lists every path). Sections below
> that describe them under `creativecompat/` give the pre-split paths; ids keep the `creativecompat` namespace.

## 0. At a glance

## 1. What it holds

- **Distant Horizons 3.4** (hooks for `[3.4.1,3.5)`, installed 2026-12-27, not seen in game; [perf.md](perf.md) 21.1, [fixes_compat.md](fixes_compat.md)
  2.35): the Nether crash and portal hooks; no distant terrain and no generation in the Nether (`compat/DhDimensions`, 1.3); clouds at the vanilla
  height (the mod adds 100 to the build height); `[distant_horizons] serverGeneration` (default true, the pack sets false) turns the mod's
  generator off on a dedicated server, since 3.4 has one `generatorPlan` for singleplayer and servers (`compat/DhServerGeneration`).
- **Java** (`com.SaintAlfonzo.creativecompat`, same subpackages as in Creative Common): `compat/` (banner pattern atlas,
  botanist pot, Polymorph in Sophisticated / vanilla crafting, Supplementaries jar mixing, jar fluid pipes (JarFluidPipes, 2026-11-02), Handcrafted nightstands,
  plant box models, Quark safe sort, sack bundle and scroll, spout gun farmland, Supplementaries flower box, TrashSlot),
  `banners/` (Bedspreads and Customizable Elytra pattern textures built at load, 6.3), `itemphysic/` (split, burn transform, burn blast damage, Allurement curses),
  `block/` (MossTint, VineShearing), `mobs/MonsterBoxVault`, and the JEI world rows `compat/jei/BurnRows`. The campfire
  code (`campfire/`, `CampfireRainMixin`, `CampfireRows`, `[campfire]`) moved to Creative Delight on 2026-11-04
  (creative_split.md 7.9 step 1).
  Since 2026-11-01 also `cats/` (CatFeather, FeatherAttackGoal, CozyCats: Domestication Innovation's Feather on a
  Stick and Cozy's Improved Cats, [cozy_cats.md](cozy_cats.md) 10) with 5 more gated common mixins (DiFeatherEntity,
  FishingHookFeatherPull, CatCozyCommand, CozyHomeGoalFeather, CozyMessageGender) and a new `[cats]` config table
  (not carried from the old file).
- **Mixins:** `creativecompat.mixins.json`, 86 common + 62 client (counted from the jar's list 2026-11-22; SQ-CMP-01 compares the list to what applies instead of a typed count; per-change counts in the history; 2026-11-07: `XaeroAtlasColourMixin`, gated on `xaeroworldmap`, perf.md 18; 2026-11-04: the two client additions are `JetpackItemTooltipMixin`, gated on
  `create_dd`, and the ungated `FallingBlockWaterSplashMixin`, both from Common, member prefix `creativecompat$`), SRG names, `remap = false`, member prefixes still
  `creativeengineering$`. `compat/CompatMixinPlugin` (a `GatedMixinPlugin`) applies each only when its mod is loaded:
  an any-of table plus an all-of table (`NEEDS_ALL`) for the Polymorph pairs (with sophisticatedcore, IE, Pretty Pipes),
  Breezy with Supplementaries, and the Create breaker with Quark. Since 2026-11-22 (publish_readiness.md PR-CP-04 to
  -07): every gated mod has a tested version range in `MOD_RANGE` (installed jar up to its next minor; outside it the
  mod's mixins are skipped with one warning); the Breezy `@Overwrite` applies only at Supplementaries 1.19.2-2.4.20 and
  Breezy 1.0.8 exactly (`EXACT`); `CozyHomeGoalFeatherMixin` needs both Cozy's Improved Cats and Domestication
  Innovation. The 32 mixins that change vanilla with no mod to gate them each have an enable key in `[mixins]`
  (`compat/MixinSwitches`, all default true, read by the plugin as text at start, so a change needs a restart; owner
  ruling P3, 2026-11-22). Pass-through code checks its duck interfaces with `instanceof`, so any of those keys can be
  off without a crash. Hook faults in per-tick and per-frame mixins log once each (`compat/HookFaults`, PR-CP-09).
- **Config:** `config/creativecompat-common.toml` (`CompatConfig`). Since 2026-11-22 there is no carry-over from older
  files: the section copies from `creativeengineering-common.toml` and `creativecommon-common.toml`, the leaf pile
  migration and the pass-through table rewrite were dropped before the first public release (PR-CP-17; owner,
  2026-11-22). The one carry-over left (2026-11-23, PR-CP-11): the four old `[jei]` page switches
  (`seasoningCategory`, `canCategories`, `potionBucketCategory`, `tippedArrowCategory`) are read once into `[jei]
  pagesOff` and removed (`JeiPageKeys`, before the config is registered). Top-level tables in the spec (24, from
  `CompatConfig` 2026-11-25; `[giant_squid]` removed, ruling W17; `[nether_fog]` removed 2026-11-28, ruling N1):
  `[moss]`, `[vine_shearing]`, `[monster_box]`, `[trash_slot]`, `[cats]`,
  `[golems]`, `[boat_friction]`, `[paintings]`, `[shrapnel]`, `[surface]` (subtables `speed`, `sticky`, `camouflage`,
  `sinking`, `passthrough`, `wthit`), `[vein_undo]`, `[jei]`, `[gui_title]`, `[toasts]`, `[screens]`, `[tooltips]`,
  `[coaster]`, `[wthit]` (`state_lines`), `[immersive_portals]` (`fog`), `[portalgun]`, `[corpses]`, `[debug]`
  (`passthrough`), `[mixins]` (one key per ungated mixin, see Mixins). `[jei] pagesOff` (default empty) lists the
  grouped recipe page ids to leave off; the jars that add the pages ask `CompatConfig.JEI.pageOn(id)`: `seasoning`,
  `cans` (Creative Delight), `potion_buckets`, `tipped_arrows` (Creative Brewing). `[gui_title] logOverflow` defaults
  to false (PR-CP-16; the pack's own config file keeps its value).
- **Leaf piles (2026-11-15, pass-through phase 3, [plan_passthrough.md](plans_archive/plan_passthrough.md) 3.1):** `LeafPileSlowMixin`
  and `surface/LeafPileSlow` are gone; IW leaf piles and Twigs bamboo leaves are the `leaf_pile` pass-through tier,
  threshold `[surface.passthrough.leaf_pile] minLayers` (default 4). `surface/LeafPileMigration` moves an old
  `[leaf_piles] slowFromLayers` value there on boot (the old value wins unless it is the default 4 and `minLayers`
  exists) and drops the section (dropped 2026-11-22 with the other migrations). IW's `leaf_piles_slow` no longer sets the slowdown (the tier cancels IW's
  `makeStuckInBlock`), but it still gates IW's spruce thorn damage, which sits in the same branch: thorns need
  `leaf_piles_slow = true` and, with the mixin gone, IW's own 4+ layers (6+ for damage), whatever `minLayers` says.
- **Pass-through config (2026-11-15, [plan_passthrough.md](plans_archive/plan_passthrough.md), feature doc [blockrunner.md](blockrunner.md) 3.10):**

  | Table | Keys (default) | Side |
  |---|---|---|
  | `[surface.passthrough]` | `enabled` (true; false = every block back to its own slowdown), `arrowLifeTicks` (12000), `arrowLongLifeCap` (128) | common; the server's values are sent to clients on join and save |
  | `[surface.passthrough.<tier>]`, one per tier (`surface/PassTier`): `dense_crop`, `crop`, `wild_crop`, `vine`, `tall_plant`, `cane`, `rope`, `cobweb`, `bush`, `layers`, `grass` | `walk`, `fall`, `growth` (ANY / HALF / TALL_HALF), `neighbours` (NONE / SIDES / FACES; the old RING / CUBE still read as SIDES / FACES), `denseFrom`, `denseWalk`, `denseFall`, `denseResetsFall`, `surrounded` (NONE / WEB), `minLayers` (1-9, 9 = never), `walkOnlyMoving`, `items` (NONE / STICK), `itemStickChance`, `projectiles`, `depthStriderPasses`; defaults per tier in blockrunner.md 3.10 | common, synced |
  | `[surface.wthit] passThrough` | true: Walk Through / Fall Through / Neighbors lines | client |
  | `[debug.passthrough] timing` | false; true logs a `[passthrough-timing]` line per side every 200 ticks (`tools/perf/passthrough_timing.py` reads them) | both, applies on save |

- **Corpse decay (2026-11-18, [plan_corpses.md](old_plans_need_execute/plan_corpses.md) 3.1, TODO `corpses #1`, `corpses #6`):** `corpse/`
  (`CorpseDecay` stage rules, `CorpseState` synced flags, `CorpseRender` client draw) with `CorpseDecayMixin` (common) and
  `CorpseRendererMixin` (client), both gated on `corpse`. The Corpse mod's loaded-tick clock is switched off (its
  `skeleton_time` and empty `despawn.time` are ignored while `[corpses] enabled`; `force_time` still applies, on world
  time). Compat compares game time with the death and emptied times once a second, so unloaded corpses catch up on load.

  | Rule | Normal | Nether (`netherDimensions`) | End (`noDecayDimensions`) |
  |---|---|---|---|
  | Holds items | skeleton 7 days after death (`skeletonTime` 168000) | skeleton after 1 day, wither skeleton 1 day later (`netherSkeletonTime`, `netherWitherTime` 24000) | player model, never despawns |
  | Emptied | skeleton after 30 s (`emptySkeletonTime` 600), gone after 5 min (`emptyDespawnTime` 6000) | skeleton after 15 s, wither skeleton 30 s later, gone after 5 min | player model, gone after 5 min |

  A stage never goes back; putting items back into an emptied corpse resets its 5 min. The model wears only the armor,
  offhand and held item still inside (`followContents`; the client re-dresses its dummy each frame). The wither look
  is the vanilla `textures/entity/skeleton/wither_skeleton.png` on the normal skeleton model, read from its vanilla
  path (no copied file). State is saved in the entity compound `creativecompat:corpse` (`DeathTime`, `EmptiedAt`,
  `Stage`, `Ancient`, `Remains`); corpses from before the change take `DeathTime` = now minus the mod's loaded age.
  `Ancient` (skeleton from the start, "Ancient Corpse") and `Remains` (never decays or despawns, "Ancient Remains") are
  set by Creative Loot through that compound (`corpses #2`, `#7`); their names are Compat's own lang keys
  (`entity.creativecompat.ancient_corpse`, `ancient_remains`; moved from Creative Loot 2026-11-23, PR-CP-12).
  Skeletons sink (`skeletonsSink`, `sinkSpeed` 0.1 blocks a tick; ruling 27, TODO `corpses #9`): a skeleton-stage
  corpse (player, ancient or remains) in water or lava speeds down to `sinkSpeed` instead of the Corpse mod's upward
  drift (a `@ModifyArg` on the y of its one `setDeltaMovement` in `tick`); player-model corpses keep floating.
- **Frozen corpses (2026-12-06, snow drifts `biomes #21`, [plan_cold_sweat.md](plan_cold_sweat.md) 2.8 and 6.6.4):**
  `corpse/FrozenCorpses` (look bits, rising), `FrozenCorpseRender` (client looks), `BareStray` with `StrayBareMixin`
  (common) and `StrayClothingBareMixin` (client), all gated on `corpse`. Creative Worldgen's drift feature sets
  `Frozen` (1 a disrobed stray, 2 a Frostbitten, 3 a Frostbitten with its frost layer) in the `creativecompat:corpse`
  compound; three synced flag bits carry it. Named "Frozen Corpse" (`entity.creativecompat.frozen_corpse`). Drawn on
  the corpse's dummy skeleton: the stray model and texture without clothes, its 26.4 frost split by armor (lower half
  of the leg frost while boots are in the corpse, upper half of the arm frost while a chestplate is); or the
  Frostbitten body (Frostbitten Backport's texture, arms down) with or without its whole frost layer. Existing textures
  only, read from their paths; without Frostbitten Backport a Frostbitten corpse draws and rises as the stray. Frozen
  corpses never decay or despawn. Once fully looted (Creative Loot's `creativeloot:corpse_loot` table rolled and every
  item taken) and `[corpses] frozenRiseTime` (1200 ticks, FC-1) later, it rises: a stray with no bow and no clothes
  (synced, saved `CreativeCompatBare` flag on the stray) or a Frostbitten, with no random gear; an item put back resets
  the wait. Any corpse whose loot table is still to roll now counts as holding items for the empty timers.
- **Corpse screen sections (round 1 of TODO `corpses #4`, [plan_corpses.md](old_plans_need_execute/plan_corpses.md) 3.6, rulings 10, 31, 32):**
  `corpse/CorpseSections` (layout, tags, the server slot view), `CorpseCurios` (the only Curios API caller) and
  `CorpseSectionsClient` (frames, tooltips, model). Cosmetic armor and curios stay in the Corpse mod's additional items
  (so a corpse holding only them is not empty) but show in their own slots: 4 cosmetic slots on the top row between the
  real armor and the offhand (helmet leftmost; the offhand slot moves from x 98 to x 152), and the curios in a
  Curios-style panel left of the window, one column of 12, a second column further left past 12, in slot type, cosmetic,
  index order. The Additional Items pages, their button and their auto-open leave those stacks out. A corpse with an
  empty main inventory opens on this sectioned screen, not on Additional Items, while a section holds a stack (since
  2026-11-25, creative-compat-publish #20). Section slots are
  take-only; taking (click, shift-click, hotbar swap, Transfer Items) strips the tags so the item stacks normally.
  Curio origin: a `LivingDropsEvent` listener at HIGHEST snapshots the dead player's curio and cosmetic curio stacks,
  one at LOW tags the matching drops `creativecompat:curio` {`Slot`, `Index`, `Cosmetic`} (Curios drops them at NORMAL,
  the Corpse mod collects at LOWEST). Transfer Items first puts each tagged curio back into that exact slot when it is
  empty, then the Corpse mod, Corpse Curios Compat (any free slot of the type) and Cosmetic Armor x Corpse Compat run as
  before. The slot count is the same on both sides from a second synced corpse value (`Cap`, plus the 4 cosmetic stacks
  for the model), since the client corpse holds no items. The corpse's player model wears its own cosmetic armor:
  Cosmetic Armor Reworked dresses any player by UUID, and the Corpse mod's dummy player carries the dead player's UUID,
  so the corpse showed the live player's current cosmetics; a `RenderPlayerEvent.Pre` listener at NORMAL (after that
  swap) writes the corpse's own stacks, the Post listener puts the real armor back. Config `[corpses]`:
  `sectionedScreen` (true), `curioCap` (24, 0 to 48; only the server's value counts). Mixins (gated on `corpse`):
  `CorpseInventoryContainerMixin` (`<init>` TAIL adds the slots; redirects of `isAdditionalInventoryEmpty` in
  `m_38946_` and of `NonNullList.isEmpty` in `transferItems`; `transferItems` RETURN strips the tags),
  `CorpseContainerBaseMixin` (`m_7648_` HEAD, shift-click), `CorpseAdditionalContainerMixin` (`<init>` TAIL, filtered
  view and `setSlots(0)`), `CorpseGuisMixin` (redirect in `lambda$openCorpseGUI$1`, the button flag),
  `CorpseTransferMessageMixin` (`executeServerSide` before `transferItems`; also gated on `curios`) and the client
  `CorpseScreenMixin` (`ScreenBase.m_7286_` TAIL).
- **Corpse models (round 2 of TODO `corpses #4`, [plan_corpses.md](old_plans_need_execute/plan_corpses.md) 3.6, rulings 4, 10, 35):** both
  corpse models show the dead player's curios and cosmetic armor, following the contents. The synced section tag also
  carries `Curios` (each curio-tagged stack still in the corpse: slot, index, cosmetic, `Hidden` when the player had its
  render toggled off; recorded at death by `CorpseCurios`), rebuilt once a second. Player model: the Corpse mod's dummy
  player is a client player with a Curios handler that is never synced; `CorpseCuriosClient.fill` (from the
  `RenderPlayerEvent.Pre` listener) builds its slot types from the list, so Curios' own layer and Elytra Slot's layer
  draw curios and a back-slot elytra as on the player. Skeleton (plain and wither look): `CorpseSkeletonLayer`, added
  to the vanilla skeleton renderer (mod-bus `EntityRenderersEvent.AddLayers`) and to the wither look, acts only on the
  Corpse mod's `DummySkeleton` while its corpse draws: each shown curio (cosmetic over real, one per slot index) through
  its `ICurioRenderer` (a renderer that throws is skipped with one log warning), and an elytra in a curio slot with no
  curio renderer through a vanilla elytra layer (vanilla wings texture); since 2026-11-22 a Customizable Elytra elytra
  goes through that mod's own layer instead, so its dye colors and banner patterns show (`corpse/CorpseCustomElytra`;
  owner ruling M2, 2026-11-22). The skeleton is dressed with the cosmetic armor
  over its real armor (`CorpseSectionsClient.withCosmetics`). Curios API calls only in `CorpseCurios` and
  `CorpseCuriosClient`.
- **Item Trash Can screen (2026-11-23, [plan_ready_now_1123.md](old_plans_need_execute/plan_ready_now_1123.md) 8, ruling R1, TODO
  `storage-and-item-loss #17`):** Trash Cans 1.0.18. A plain right-click on `trashcans:item_trash_can` opens a
  three-row chest screen ("Trash Can", `container.creativecompat.trash_can`; "(deleted on close)" dropped from the title 2026-11-25, creative-compat-publish #23) over a fresh 27-slot
  container that is never saved and is cleared when the screen closes, as FTB Essentials' trash can; shift-click from
  the inventory works (vanilla ChestMenu), a stack still on the cursor at close goes back to the inventory. A sneak
  right-click with an empty hand opens the mod's own filter screen (vanilla only calls block use while sneaking when
  both hands are empty). The Liquid, Energy and Ultimate Trash Cans share the block class and are unchanged; hopper and
  pipe insertion still deletes through the block entity. `TrashCansItemCanUseMixin` (HEAD of Core Lib's
  `BaseBlock.interact` on `TrashCanBlock`, `remap = false`, gated on `trashcans` in `[1.0.18,1.1)`) and
  `compat/TrashCanScreen`; compiles against `trashcans` and `supermartijn642corelib` in Creative Common's `libs/`.
- **Resources in the jar** (some paths and ids keep the `creativeengineering` namespace): moss tinted models and texture,
  flower box models, `tags/items/physics/`, 136
  lang keys (counted 2026-11-23: MCA eyes, monster box, pass-through and WTHIT lines, falling layer, ancient corpse names), no banner pattern textures (since 2026-11-06 the Bedspreads and Customizable
  Elytra set is built at load from the installed jars, `banners/BannerPatternPack`, 6.3), no painting art (since 2026-11-05 the Immersive Paintings set
  is built at load from the installed jars, `paintings/PaintingPack`, 6.2), the monster box reward loot table. The
  weathered cardboard box left for Creative Engineering on 2026-11-24 (ruling W16, `creative-compat-publish #8`;
  [creative_engineering.md](creative_engineering.md) 4.2).
- **Scripts:** startup `kubejs_startup/creativecompat/` (`item_physics.js`); server `kubejs/data/creativecompat/kubejs/` (physics tags, and the Compat rows of curios, block
  and misc tags). Botany Pots growth (`botany_pots.js`), the flower recipes (`flowers.js`) and the flower tags' item side
  (`flower_tags.js`) moved to the pack's `kubejs/server_scripts/` on 2026-11-25 (`creative-compat-publish #13`). The pack balance (Starter Kit, feature ports, misc mods, dead recipe removal, coin, feature-port tags)
  moved to the pack's `kubejs/server_scripts/` on 2026-11-22 (publish_readiness.md D1: Compat publishes compatibility
  fixes only); recipe ids keep the `creativecompat` namespace. The Botany Pots crop recipes and the two dimension tags
  (`kubejs/data/creativecompat/recipes/`, `tags/`, written by `tools/gen_botany_crops.py`) are copied into the jar since
  2026-11-22 (PR-CP-10); client
  `kubejs/assets/creativecompat/kubejs/` (flower pot names, the Misc Mods, Quark, Supplementaries and flower pot tooltips; framed
  and copycat lines moved to [creative_frames.md](creative_frames.md) 2026-12-28). Each tree opens with `_compat_core.js`. The Compat tooltips call the pack's tooltip helpers
  through `global.tooltips` (published by `client_scripts/tooltips.js`), at event time.

- **Wave 2 carve from Creative Common (2026-11-24; [plan_wave2_publish.md](old_plans_need_execute/plan_wave2_publish.md), TODO `creative-common-publish #17`, `raspberry-pie-publish #25`):**
  - Melting ([melting.md](melting.md)): `melting/` (Melting, MeltTags, SaltableTooltip), mixins `MeltingBlockStateMixin`, `BiomeMeltMixin`, `VanillaLightMeltMixin`, `RareIceNoInsertMixin` (no hand insertion into ice, Rare Ice from world generation only), `RareIceLightMeltMixin` (rare_ice) and `EndFireMixin`; `[melting]` in `creativecompat-common.toml` (all keys, `endNoFire` included); tags `creativeatmosphere:melting/*`; lang key `creativecompat.tooltip.saltable`; enable keys `[mixins] meltingBlockState`, `biomeMelt`, `vanillaLightMelt`, `endFire`. Creative Delight's salt code calls `creativecompat.melting.Melting`.
  - Glass shards ([glass_shards.md](glass_shards.md)): `loot/GlassShardsModifier`, serializer `creativecompat:glass_shards`, definition, Forge list entry (replace false) and the `glm_entries.json` fragment (Common ships none).
  - Sack sneak pick-up ([storage_audit.md](storage_audit.md) 7): `storage/SneakPickup`, tag `#creativecompat:sneak_pickup`, script `tags/sneak_pickup_tags.js`.
  - Low gravity (`gravity/LowGravity`, `LowGravity*` mixins): Creative Atmosphere's since 2026-12-06, End only; Create: Gravity
    and everything that targeted it are removed (2026-12-29).
  - Fleet-Footed ([raspberry_pie.md](raspberry_pie.md) 12.2; from Raspberry Pie): `FleetFootedMixin` (alexsmobs [1.21.1,1.22) plus the member check, in `CompatMixinPlugin`) and `mobs/FleetFootedFov`; client `[fleet_footed] fov` (0.25, 0 to 1). Raspberry Pie alone has no Fleet-Footed fix (W2-3).
  - Carry-over (`MovedKeys`, runs before the config registers): `[melting]` from `creativecommon-common.toml` (whole section copied when Compat's file is new, merged when it lacks `[melting]`; one WARN when nothing was copied and Common's file still has it); `fleetFootedFov` from `solraspberrypie-client.toml` `[effects]` into `[fleet_footed] fov`. Log lines `[swaps] config sections [melting] carried over|merged`, `[swaps] config [effects] fleetFootedFov = X carried over`. No registered ids moved, so no swap entries. Optional mods.toml rows added: alexsmobs, rare_ice. Since 2026-12-06 (`creative-split #1`) both carries, `[melting]` and `[fleet_footed] fov` are Creative Atmosphere's (`creativeatmosphere-common.toml`); `FleetFootedMixin` stays here.

- **Inventory screens and worn items (2026-12-15, [plan_curios_inventory.md](plan_curios_inventory.md)):**
  - `client/WoodPanel`: the Engineer's wood panel of the Curios screen ([curios_slots.md](curios_slots.md) 3) and L2 Library's
    Attributes screen (`L2TextScreenPanelMixin`, `L2AttributeScreenMixin`, which also adds the hover descriptions, lang
    `creativecompat.attribute.desc.<namespace>.<path>`).
  - `client/InventoryButtons` (`[screens] hideLightmansButtons`, `curiosCosmeticButtons`): Lightman's Currency's Team Manager and
    notification buttons are off both inventories. Its button was the only way into the Team Manager, so a key opens it (Alt+T);
    the ejected-items button stays. The Curios screen has a Cosmetic Armor button and the reverse.
  - `CosArmorQuickMoveMixin`: shift-click on the Cosmetic Armor screen fills the cosmetic slot first.
  - **Cosmetic fit** (`compat/CosmeticFit`, `CosmeticFitRules`, `client/CosmeticFitLayer`): items in `#creativecompat:cosmetic_curios` (Simple
    Hats, Botania's cosmetics, Wardrobe's scarves, book hats, lanterns on a stick and aprons) fit Cosmetic Armor's slots and armor
    stands, never the real armor slots. The place follows the Curios slot tag: head, eyes, mouth -> head; body, back,
    necklace, hands -> chest; belt -> legs; feet -> feet; curio -> head or chest. An armor stand takes the topmost free place that
    fits. The item's own Curios renderer draws it; Simple Hats have none and are drawn by vanilla's head layer
    (`CustomHeadCosmeticMixin` keeps that layer off the others). `tools/test_cosmetic_fit.sh`.
  - **Worn elytra** (`compat/ElytraOwnSlot`, `ElytraSlotCanEquipMixin`, `CustomizableElytraCanEquipMixin`): an elytra in the back slot no longer counts
    itself as a second one, which threw it out on every load. `CustomizableElytraRenderToggleMixin` makes the slot's eye button
    hide Customizable Elytra; it hooks `tryFindElytra`, because flight also uses `getCurioElytra`.
  - **Corpse** (`corpse/CorpseCurios`, `CorpseContainerBaseMixin`, `CorpseCuriosCompatLayoutMixin`): Transfer Items puts each curio back in its own slot,
    then in a free slot of its type, opening the belt's slots in the same click; shift-click puts one curio back on; carried
    curios stay in the inventory. `[corpses] debugCurios` logs each move.
  - **Backpack arrows** (`compat/BackpackSteps`, `client/BackpackArrows`, `[screens] backpackArrows`): arrows left and right of the hotbar on an open
    Sophisticated Backpacks backpack step through the carried ones (inventory, offhand, armor, Curios); a held item first goes
    back to the slot it came from, moved by the server only. Vanilla's recipe book arrows; nothing copied from the mod.

- **Small mob and wash additions (2026-12-16, [plan_scratchpad_1214.md](plan_scratchpad_1214.md)):**
  - `mobs/ChickenFeathers` (`mob-and-block-tweaks #12`, `[chickens]`): a killed grown chicken pops 2 to 4 feathers, each in its
    own direction, with a soft poof; they replace the loot table's 0 to 2. Looting adds up to its level. Chicks drop none.
  - `mobs/CrowWires`, `mobs/CrowShocks`, `compat/WthitCrow` (`new-blocks #3`, `[crows]`): Alex's Mobs crows fly to Immersive
    Engineering wires, ropes and cables and sit on them where the sag is no steeper than `maxSlope`, about once per
    `wireInterval` ticks. They leave when a player comes near or the wire goes. Wires never shock or push a crow
    (`IeWirePushMixin`). One crow in 20 (`chargedChance`, fixed by its UUID) shows a made-up energy buffer in WTHIT.
  - `compat/SoapyAir`, `SoapyWashingType` (`dyeing #10`): a Create fan blowing through soapy water, and a Supplementaries
    bellows behind it, wash the dye off blocks, items and sheep in the stream ([dyeing.md](dyeing.md)).
  - `client/HotbarLines`, `client/FlowingSplash`: message placement above the hotbar, and Effective's splashes where water
    flows into water (client only).

### 1.1 Bug session additions (2026-12-17, [plan_bug_session_1216.md](plan_bug_session_1216.md) steps 2 and 4)

| Part | What it does | Row |
|---|---|---|
| `compat/SiegeFuse`, `SiegeUseFuseMixin`, `SiegeRedstoneFuseMixin` | Blocky Siege's cannon, mortar and giant cannon count the fuse down in a block tick they schedule themselves. World generation places them without that first tick, so the weapons of ships and camps burned and never fired. After the mod handles a click or a redstone signal, a lit weapon with no pending tick gets one. Proven: a generated cannon stayed unlit, then burned for 6 s with `tick=false` (SQ-BS-21b, run 1) | `mod-integration #215` |
| `revive/BleedOut`, `NumaReviveBleedOutMixin` | NuMa Revive kills a bleeding player with a plain `kill()`. The downing hit is kept and the bleed-out death repeats its type and attacker, so the mob's death message and kill credit return. A player who logs out bleeding and bleeds out after the login gets a plain "died" (agent default, 2026-12-17) | `mod-integration #40` |
| `compat/DoorRecipes` | Dramatic Doors writes door recipes in code, past every data file; each one for an absent door failed at every load. Once at load complete they leave the lists; the short blossom door is cut from Quark's blossom door | `performance-and-server #1` |
| `compat/ReadyChunks`, `ReadyChunkCollisionMixin`, `ReadyChunkPlayerTickMixin`, `ReadyChunkEntityTickMixin`, `ReadyChunkPositionMixin`, `CloudStorageSkySpawnMixin` | The server does not wait for land that is still generating under a player: collisions skip it, a new position does not load it (a Forge addition), and the player's tick pauses until it is there, as the client's own tick does. Cloud Storage's sky mob spawner skips such places. `hasChunk` is no help: it accepts a chunk that still generates. STRS-35 at 4 players: mean tick 74.8 -> 19.2 ms, time in ticks over 250 ms 70.5 -> 2.3 s of two minutes, ramp stop 4 -> 32 players (there MCA's villager queue waits, `performance-and-server #50`). The season lookup of Creative Atmosphere (`SeasonTypes.readable`) had the same wait. Only players skip it; mobs, boats and minecarts the server moves, and a player at a portal, still wait (agent default, 2026-12-17) | `performance-and-server #40` |
| `compat/jei/ArmorTrimsSmithing`, `ArmorTrimsJeiMixin`, `RemovedEffectsJEI`, `cycling/` | Armor Trims' own JEI call is canceled (its crash dropped the mod's pages from the second JEI start); pages for removed effects; recipe cycling pages for ivy, vial, sack dye and shader bags; lunchbox looks (`cycling/LunchboxSkins`) | `jei-coverage #40` to `#45` |
| `StateLines`, `WthitStateLines` | Pancake plates read the servings by the pancakes left: up to six pancakes "n / 6", a higher stack "n / 12" (agent default, 2026-12-17) | `wthit #23` |

Tests: SQ-BS-21 and SQ-BS-55 (siege weapons by hand, after a reload and generated with a ship), SQ-BS-50 (Dramatic Doors), STRS-35
(collision wait), CQ-BS-41 and CQ-BS-42 (Central Kitchen pages and the Miner's Cooking Guide), CQ-WL-14 (plate counts). Run 1 passed
SQ-BS-21b; SQ-BS-04 failed on the door lines before the fix. Run 2 (r1217b, 2026-12-17): SQ-BS-21, SQ-BS-55, SQ-BS-50 PASS (SQ-BS-55: whether the cannon keeps its ball is an owner check); SQ-BS-04 not rerun; the CQ-WL-14 plate counts PASS; STRS-35 retest, CQ-BS-41 and CQ-BS-42 still open.

### 1.2 Plan 5 additions (2026-12-17, [plan_scratchpad_1214.md](plan_scratchpad_1214.md) parts 4, 8 and 9)

| Part | What it does | Row |
|---|---|---|
| `afk/AfkTests`, `AfkPuzzle`, `AfkHold`, `client/AfkScreen`, mixins `AfkSkipPlayerMixin`, `IPAfkChunkLoaderMixin`, `AfkSleepStatusMixin` | The AFK test (below) | `misc-gameplay #11` |
| `portals/NetherPortalView`, `PortalLimits` | The client option `netherPortalView` closes the view through Nether portals ([immersive_portals.md](immersive_portals.md) 2.5) | `tnt-and-portal #42` |
| `villagers/`, `compat/VillagerAccess`, `compat/VillagerClothes`, `client/VillagerInventoryScreen`, `VillagerClothesRender`, mixins `McaVillagerAccessMixin`, `McaVillagerDropsMixin` | MCA villager inventory, armor and clothes ([design_mca_villager_inventory.md](design_mca_villager_inventory.md)) | `mob-and-block-tweaks #11` |
| `McaVillagerSleepPoseMixin` (client) | sleeping Minecraft Comes Alive villagers lie still: arms and legs straight, no baby wobble in bed ([briefs/mobs_tweaks.md](briefs/mobs_tweaks.md)) | `mobs/tweaks #2` |
| L2 Library attribute line | Enchanting Aptitude text on the Attributes screen ([nether_portal.md](nether_portal.md) 2.4) | `tnt-and-portal #44` |

**AFK test** (D113, D137, D138; R20, R74; server config `[afk]` in `config/creativecompat-common.toml`): `idleMinutes` 10 (0 = off) without
moving, looking or acting (`getLastActionTime` and keys) gives a survival or adventure player a 3 x 3 grid of vanilla item icons with the
line "click the boats" (boats of every wood and chest boats, minecarts of five kinds, or the bell), the world behind it blurred (vanilla
`shaders/post/blur.json`). A right answer ends it; a wrong one starts a new test, and after `maxFailures` 5 the player is let through.
Left for `ignoreSeconds` 60 the player is AFK: "[AFK]" in the tab list, counted as asleep for the sleep count but only while somebody
really sleeps (R20 and R74 contradict each other; this meets both), no experience orbs and no fishing catch. A death, a disconnect or a hit
by a player ends the test.

- **Mobs:** `LivingChangeTargetEvent` cancels new targets and the current ones are dropped once at the start.
- **Chunks** (`unloadChunks`, default on): while the test is open the chunks around the player unload. Two places, both needed:
  `ChunkMap.skipPlayer` answers true (`AfkSkipPlayerMixin`), and Immersive Portals' `ChunkVisibility.getBaseChunkLoaders`, which loads by
  its own list and cancels the game's, returns nothing (`IPAfkChunkLoaderMixin`). Other players' and forced chunks stay. **The player's own chunk
  stays loaded**: Immersive Portals adds no ticket for chunks it already sent and `skipPlayer` drops the game's player ticket, so
  `AfkHold` holds a radius 1 region ticket (the player's chunk ticking, the eight around loaded) while chunks are skipped.
- **Protocol:** `afk` channel; the start message carries id, word, 9 items and seconds left; the answer carries id and 9 bits, at most one a
  second, only for the open test's id. The right bits never leave the server.
- **Exempt:** bots and fake players (any subclass of `ServerPlayer`), creative and spectator players, clients without the channel; `/afktest
  start NAME` still works on anybody. Commands (permission 2): `/afktest start|status|timeout|answer NAME ...`; status prints
  `[afktest] NAME state=none|testing|afk failures=N`.
- **Ruled, not built:** R105 (2026-12-17) AFK rules are off in singleplayer; nothing checks for it yet (`misc-gameplay #11`).
- Captures on a dev client need `idleMinutes = 0`. Not tested: the blur with a shader pack, two real players (sleep with one AFK).

### 1.3 1.4.0 additions

Config keys are in `config/creativecompat-common.toml` unless named otherwise. Build records:
[step6_1](todo/build_1_4_0/step6_1_results.md) to [step6_3d](todo/build_1_4_0/step6_3d_results.md). Not tested in game.

| Part | What it does | Keys (default) | Row |
|---|---|---|---|
| `fog/BiomeFog`, `FogRules` | The Nether's own fog is the only fog there: full at 128 blocks (or the render distance if nearer), from 64 in basalt deltas and soul sand valley and from 96 in the other three biomes (blended at biome borders); colored by biome (wastes dark red `5A0C08`, basalt deltas black, crimson `C9552F`, warped `0C4F54`, soul sand valley `4B3826`) | `[fog] nether` (true), `netherStart` 96, `netherStartBiomes` (deltas and valley 64), `netherEnd` 128 (0 = the render distance) | `creative-compat-publish #49`, `#68` |
| `mixin/DhIgnoredDimensionMixin`, `compat/DhDimensions` | Distant Horizons leaves the Nether alone: it is one of the mod's ignored dimensions and nothing is generated for it, so no distant terrain is drawn there, whatever `[fog] nether` says | - | `creative-compat-publish #68` |
| `compat/DhDimensionView` | The End's distant terrain (client, Distant Horizons): drawn to 96 chunks instead of the player's distance, past the outer islands as seen from the center, with purple fog from 65 % of that distance to full at the edge | `[fog] endFarTerrain` 96 (0 = the mod's own settings) | `creative-compat-publish #69` |
| `compat/DhStoredTerrain`, `StoredTerrainRules`, `AnsweredSections`, `mixin/DhStoredTerrainMixin`, `DhServerPlayerStateMixin`, `DhRemoteAnswerMixin`, `DhRemoteQueueMixin` | A dedicated server with its generator off (`serverGeneration = false`) sends the distant terrain it has stored to players in the listed dimensions; nothing is generated, and a section with nothing stored is refused ([plan_server_world.md](plan_server_world.md) 1.1). The pack lists the End, to 96 chunks from 0, 0, so the server has to pregenerate it first ([RUNBOOK](../deploy/RUNBOOK.md) section 7). Distant Horizons 3.4.1 takes a point 8 chunks southeast for the middle of such an area; `centerChunk` corrects that on both sides. A game started straight onto a server with the launch argument `--server` has no server entry: Distant Horizons takes that session for a replay and ignores all terrain the server sends (join from the server list instead) | `[distant_horizons] sendStoredTerrain` `["minecraft:the_end=96"]` | `creative-compat-publish #69` |
| `storage/ShareTagContents`, `mixin/CreativeSlotContentsMixin`, `IeItemContentsMixin`, `WardrobeBackpackContentsMixin` | The two quivers, Immersive Engineering's items that hold things and Wardrobe's backpacks keep their contents when moved or copied in the creative menu on a server (as the lunchbox, [lunchboxes.md](lunchboxes.md) 3). Contents above 128 KiB are not sent with the item (a client disconnects at 2 MB): such an item loses them when moved in the creative menu and keeps them in survival | - | `storage-and-item-loss #23` |
| `client/title/`, `TitleCubeMapMixin` | A title panorama picked at random at each start, never the last one, from `assets/<modid>/textures/gui/title_panorama/<always, nether or end>/<name>/panorama_0.png` to `_5.png`; the Nether and End sets only after a visit, counted in `local/creativecompat/title_panorama.json` (worlds and servers as hashes). A player's own resource pack with a title panorama wins, and the Panorama mod shows its own `panorama.dat` over ours. The pack ships eight captures at 1024 px in `kubejs/assets/` | `[mixins] titleCubeMap` true | `interface #32` |
| `client/TipBook`, data `data/creativecompat/patchouli_books/book_of_tips/` | The Book of Tips: sets its page flags and reloads it ([loading_tips.md](loading_tips.md) 3); contents generated into `kubejs/assets/creativecompat/patchouli_books/`. Option `[tip_book] showDisabled` is in `creativecommon-client.toml` | - | `tooltips #29` |
| `death/EndDeath`, `KeepScope` | A death in the End before the first dragon kill keeps inventory, worn items, Curios, cosmetics, wallet and XP, with the line "Ancient dragon magic preserved your form after death"; after the kill a corpse as before | `[end_death] keepInventory`, `message` | `misc-gameplay #5` |
| `compat/WaystoneBreaking`, `mixin/WaystoneListHeightMixin` | Waystones and sharestones break only with a diamond or netherite pickaxe (creative mode free); the waystone list takes 85 % of the screen height | `[waystones] rightToolOnly` true, `listHeight` 0.85 | `structures/contents #10`, `structure-contents #2` |
| `block/MossTint` | Vines and cut vines take the biome's grass color | `[moss] vineGrassColor` | `misc-gameplay #16` |
| `claims/FtbClaims` | FTB Chunks claims show on Xaero's World Map; right-click or drag there claims and unclaims (up to 1024 chunks a selection). FTB Chunks' own minimap, waypoints, death points and force loading are off by the pack's defaults; FTB Essentials' warp, rtp, kickme, trashcan, enderchest, leaderboard, rec and nick are off (`mixin/FtbLeaderboardMixin` makes the leaderboard key count) | `[claims] onXaerosMap` | B32 |
| `compat/jei/EffectPages` | JEI effect page 135 px high; Dioxide and Collapsing sources in one cycling slot | `[jei] effectTextHeight` 135 | `ui/interface #28`, `ui/effects #10` |
| `client/VillagerInventoryScreen` | Villager box as a 1 px gold line, centered, even labels, frost, sweat and flames by temperature ([design_mca_villager_inventory.md](design_mca_villager_inventory.md)) | - | `mob-and-block-tweaks #21` |
| `mobs/FeederFood` | The hummingbird feeder also takes honey and every drink sweetener; bottles come back | - | `mobs/tweaks #20` |
| `commands/CcCommand` | `/cc nv` (operators): endless Night Vision on and off; a potion's is replaced | - | `misc-gameplay #2` |
| `client/SlimeNames` | "Slime Cube" and "Magma Cube" with eggs, subtitles and the bucket | `[names] slimes` | `names #16` |
| `compat/FuelTooltip` | "Smelts 8 items" on fuel | `[tooltips] smeltsItems` | `tooltips #23` |
| `compat/jei/ModShortcuts` | JEI `@create`, `@ie`, `@pc`, `@mca`, `@storage`, `@redstone`, `@engineering` find the whole family | - | `jei/jei-coverage #30` |
| `mobs/SquidSize` | Squid and glow squid 0.6 blocks (0.8 before), also existing ones on load; same value on server and clients | `[mobs] squidScale` 0.75 | `mob-and-block-tweaks #1` |
| `corpse/CorpseDecay` | 2 hits make an empty corpse a skeleton, 2 more break it, without drops; corpses with items, frozen ones, remains and unrolled loot cannot be hit | `[corpses] hitsPerStage` 2 | `creative-compat-publish #48` |
| `mixin/Wardrobe*` | Wardrobe's three backpacks are "Decorative ... Backpack": wear and place only; filled ones still open to take items out | - | `ui/names #11` |
| `compat/GoggleRules`, `GoggleLines` | Wire and kitchen station lines, energy and progress bars on engineering blocks only with goggles (fluid bars always) | `[wthit]` | `wthit #18` ([wthit_lines.md](wthit_lines.md)) |
| `mixin/OffhandMapMixin` | A map in the offhand keeps still and stays up | `[offhand_map] steady` | `misc-gameplay #15` |
| `compat/jei/PackOrderTree` | Potion and enchanted book sorting for the JEI order ([jei_ordering.md](jei_ordering.md) 14) | - | `jei/jei-ordering #15` |
| `pets/PetGuard`, `cats/` | Guard mode, pet beds for wandering ([pets.md](pets.md) 5a) | `[pets]` | `mod-integration #257` |
| `dyeing/` | Dye and soap on placed blocks ([dyeing.md](dyeing.md) 3) | - | `blocks/dyeing #1` |
| `swaps/rare_ice.json` | Rare Ice left the pack ([melting.md](melting.md)) | - | B27 |

## 2. Edges to Common and hooks for the jars above (Common never imports Compat)

Compat requires Common; Common names no Compat class. Since 2026-11-23 (PR-CP-12, owner ruling on
`creative-compat-publish #7`) Compat and Common hold no class name, lang key, namespace or config key of Creative
Delight, Creative Brewing or Creative Loot: each of those jars registers what Compat or Common needs from its own
constructor. `tools/design_rules_audit.py sideways` (DR-C7) checks it.

| Reader | Hook | Filled by |
|---|---|---|
| Common JEI world tabs (`WorldInteractionJEI`, now Compat's) | `WorldRows.provider(BURNING, ...)` | Compat's constructor when JEI is loaded (CAMPFIRE: Creative Delight) |
| `WthitCampfire` | `campfire/CampfireRainInfo` suppliers; `CampfireRainTicks` accessor (`creativecommon$getRainTicks`) in Common | Creative Delight |
| `WthitHolderContents` | `compat/JarContents` kinds / total hooks (fallback: per-slot list) | Compat |
| `WthitPotContents` | `compat/PottedPlantHolder`, implemented by the botanist pot block entity | Compat |
| `ItemBurnTransform` -> shrapnel | `util/BurnBursts` | the shrapnel side |
| `block/VineShearing` (no `fertile` state for vines with their own shears handling) | `VineShearing.keepOwnHandling(className)`; Quark's and Vinery's vines built in | Creative Delight (Hearth and Harvest hops vine) |
| `surface/StuckInBlock` (WTHIT speed line of untiered blocks) | `StuckInBlock.register(className, multiplier)` | Creative Delight (powdered sugar block, 0.9) |
| `compat/CompoundEffectTooltip` (parts under "When Applied:") | `CompoundEffectTooltip.addEffectSource(item -> effects)` | Creative Brewing (`WineTooltipEffects`, the Vinery port's wine table) |
| `compat/JarMixing` (mixed jar families) | `JarMixing.addFamilyNamespace(ns)`: `<ns>:jar_family/<name>` item tags | Creative Delight |
| `compat/jei/world/WorldTab.SAMPLE_SYRINGE` icon and catalyst | `WorldTab.addTool(tabId, itemOrTag)` (icons may be tags) | Creative Delight (`sample_syringe`) |
| `mixin/CorpseDecayMixin` names | Compat lang `entity.creativecompat.ancient_corpse` / `ancient_remains` | Creative Loot sets the `Ancient` / `Remains` flags |
| `[jei] pagesOff` | `CompatConfig.JEI.pageOn(id)` | Creative Delight (`seasoning`, `cans`), Creative Brewing (`potion_buckets`, `tipped_arrows`) |
| Common `perf/IdleTickRules` | `IdleTickRules.addModRule(line)`, applied with `[perf] idleRandomTickRules` | Creative Delight (treated-stick tomatoes) |
| Common `[effects]`, `[magic_resistance]` | `ConfigRename.carrySections` / `mergeSections` into `creativecommon-common.toml` | Creative Brewing, from its own old file |

## 3. Left in the pack folder or elsewhere on purpose

- Third-party asset overrides `kubejs/assets/{beautify,supplementaries,lightmanscurrency,wares,prettypipes}`: a mod jar
  cannot reliably sort above the target mod's own jar; they stay in the KubeJS resource pack until a top-position
  built-in pack is set up.
- TrinketCaseRules, its 4 mixins and `[botania]` (Creative Magic, wave 6); salt (Creative Delight, wave 4);
  `layered_obsidian` (Engineering); Botania tooltips; the Vinery flower box tooltip (Creative Brewing).
- Open question: the archery arrow tooltip list moved with Misc Mods; it may belong to Equipment.
- Pack tuning moved out of the jar (2026-11-25, `creative-compat-publish #13`, owner ruling 2026-11-25): Botany Pots
  growth x8 / flowers x2, fertilizer removal, Rich and Fertile soil speeds and the removed vine and root crops
  (`kubejs/server_scripts/other/botany_pots.js`); Bushier Flowers bushes, the Rich Hanging Pot recipe and the removed
  Floral Enchantment large pot (`other/flowers.js`); wild plants, Botania special flowers, the flower crown and azalea
  piles out of the flower tags (`tags/flower_tags.js`, next to `animal_tags.js`). Recipe ids keep the `creativecompat`
  namespace. The Nether fog color was Java behind `[nether_fog] enabled` (default false, the pack set true); removed
  2026-11-28 (`creative-compat-publish #26`, owner ruling N1, [plan_wave1_rebuild.md](old_plans_need_execute/plan_wave1_rebuild.md)): every Nether
  biome keeps its own fog color, through Immersive Portals portals too; the portal fog distances
  (`[immersive_portals.fog]`, `portals/PortalFog`) stay. Pack behavior unchanged otherwise.
- Moved into the jar (2026-11-28, `creative-compat-publish #27`, owner ruling N3): the BlockRunner surface tier tags (all
  28 tiers, the basic-tier wipe, the audit's whole-mod tiers, the SecurityCraft mirror, the overlap report),
  `#creativecompat:vein_undo_denied` and `forge:concrete` / `bricks` / `stone_bricks` left the pack's
  `server_scripts/tags/blocktags.js` for Compat's `data/creativecompat/kubejs/tags/blocktags.js`, so a standalone Compat
  fills them; ids of absent mods add nothing. The Cozy guide rewrite (`assets/creativecompat/kubejs/names.js`) and the
  Cozy fisherman trade removal (`CozyCats.onTrades`) apply only with Creative Delight loaded, whose item merge turns the
  ancient fish into vanilla fish; standalone, Cozy's guide and trades are its own. Nightstand storage
  (`compat/NightstandStorage`) has no item handler since 2026-11-28 (`decor-and-framed-blocks #3`, ruling N5): player
  access only, hoppers and pipes cannot reach it.
- Audit leftovers for the owner (not moved, `#13`): Distant Horizons Nether rules (no distant terrain,
  `compat/DhDimensions`, hard-coded, no switch, 1.3); the Curios hands and face slot tags (`tags/curiostags.js`:
  the slots are Creative Common's IMC, so the tags may belong with the jars); `misctags.js` chalk out of the dye tags,
  white-only blackboard and the cleared CB Microblocks tags; the 36 `[mixins]` keys and other sections, all on by
  default (a publish-neutral default would flip player-visible behavior unless the pack config sets each). Distant
  Horizons' cloud height follows vanilla's and carries no pack value, so it stays.

## 4. Tests

Scratch SQ-CMP-01 to -08 (`scratch_queue.md` (removed 2026-12-01)). In game: CMP-01 open a Supplementaries jar
with two potions and read the WTHIT line; CMP-02 (campfire) moved to SQ-CFR / CQ-CFR-01 with the code; CMP-03 TrashSlot
and Polymorph in a Sophisticated crafting upgrade; CMP-04 MCA comb eye colors and a Bedspreads / Elytra banner.
Item Trash Can screen (2026-11-23, queue section 6): SQ-CMP-34 (mixin applies, hopper insertion still deletes), -35
(boots without Trash Cans), CQ-CMP-36 (27 slots, shift-click, deleted on close), -37 (sneak opens the filter, other cans
unchanged).
Naming hooks (2026-11-23, queue section 5): SQ-CMP-27 (`[jei]` carry-over), -28 (vine shearing), -29 (idle tick
rule), CQ-CMP-30 (JEI pages), -31 (stuck-in-block line), -32 (wine tooltip), -33 (corpse names, jar families, syringe
tab). Corpse decay: SQ-CMP-10 to -13 and CQ-CMP-14 (queue section 3); sinking skeletons SQ-CMP-16; corpse screen sections
SQ-CMP-17 and CQ-CMP-18 (screenshot look-check), -19, -20.
Scratch run r1122cc (2026-11-22, [scratch_run_2026-11-22.md](testing/scratch_run_2026-11-22.md) 8, Compat 23c5050d): SQ-CMP-03 to -08, -11 to -13 PASS; SQ-CMP-01 BATCH-FAULT (typed mixin count; fixed 2026-11-22, `cmp_mixin_check.py`); sand-layer recipes without Immersive Weathering FAIL (SQ-CC-03, SQ-CC12-02, SQ-CPP-05, TODO `blockrunner #18`; guarded 2026-11-22, rerun after the Compat rebuild).
Scratch run r1123cx (2026-11-23, [scratch_run_2026-11-23.md](testing/scratch_run_2026-11-23.md) 10, Compat 2e68d8807, publish gate): 34 rows, PASS 30; SQ-CMP-01 (86 listed, 76 applied, 10 gated), -03 to -08, -11 to -13, -23 to -25, SQ-SMK-18 to -20, SQ-PA-01 to -04, SQ-MT-01, -02, SQ-BPT-01, CQ-BPT-01, -03 PASS; SQ-NS-01 FAIL (nightstand with a hopper below takes nothing, TODO `decor-and-framed-blocks #3`); SQ-SG-02, -03 FAIL (no grass spreads, controls included, TODO `creative-calendar #2`); CQ-TSL-02 shots for the owner.

Plan 5 (2026-12-17, [run doc](testing/scratch_run_2026-12-17.md) 13 to 18; rows `tools/scratch_query/batches/r1221a/`):

- [x] **AFK-01 Answers:** start the test with `/afktest start`, answer right -> no test; four wrong answers -> still testing; the fifth -> none. *2026-12-17 scratch server PASSED (r1221b, SQ-AFK-01).*
- [x] **AFK-02 Mobs:** a zombie beside a player in the test -> no damage while the test is open, damage within 15 s after it. *PASSED by reading (r1221c, SQ-AFK-02: the zombie hit 3 s after the answer).*
- [x] **AFK-03 Chunks:** a far chunk is loaded, unloaded in the test, loaded again; the player's own chunk is always loaded. *PASSED (r1221e, SQ-AFK-03, after the chunk hold).*
- [x] **AFK-04 Sleep:** an AFK player does not hold up the night and cannot end it alone -> still night after the first part, morning after the second. *PASSED (r1221b, SQ-AFK-04).*
- [ ] **AFK-05 Look:** `/afktest start` on a client, click two items and send, then answer right -> a 3 x 3 grid centered on a blurred world, one line naming one kind of item; still open after the wrong answer; closed after the right one. Owner look CQ-AFK-01 ([user_checks.md](testing/user_checks.md)).
- [ ] **AFK-06 Singleplayer:** play singleplayer idle for the configured time -> no test (R105; not built).
- [x] **CMP-70 Villager access:** a stranger's inventory, armor and sethome commands are refused; a creative player beside the villager gets the menu; the far command from a creative bot 40 blocks away is refused. *PASSED (r1221c, r1221g, SQ-CMP-70).*
- [x] **CMP-71 Villager armor and drops:** a villager with an iron chestplate in storage and leather boots as clothes, armor on, killed -> chestplate in the armor slot (marked as armor), boots in the feet clothing slot (data version 3), exactly one chestplate and one pair of boots on the ground. *PASSED by reading (r1221h, SQ-CMP-71).*
- [ ] **CMP-72 Villager screen:** open a villager's inventory with MCA's button as a creative player -> 27 storage, 4 armor and 4 clothes slots, the villager, its temperature, the armor setting; hover the empty helmet slot and the Clothes plaque for tooltips; the chestplate is drawn on the villager outside. Owner look CQ-CMP-70 (third round r1221oc; [design_mca_villager_inventory.md](design_mca_villager_inventory.md) 7).
- [ ] **CMP-73 Weather clothing:** a cold villager with a warm piece in storage, and one with it only in a home chest -> it changes within 10 s, one piece at a time, the old piece to storage. Not run.
- [ ] **CMP-74 Temperature from clothes and stand-in armor:** a villager with an iron chestplate and iron boots as armor and leather boots as clothes -> its temperature counts the chestplate for the chest (no clothes there) and the leather boots for the feet (clothing wins); rerun SQ-CSW-247 and CQ-ATM-03 with this rule (R109, row `mob-and-block-tweaks #20`, built 2026-12-18; server row SQ-CMP-72 in `tools/scratch_query/batches/r1218/compat_build.qb`).
- [ ] **CMP-75 Stand-in armor drawn dimmed:** the same villager's inventory -> the chestplate is drawn faded in the empty chest clothes slot, nothing in the filled feet clothes slot; shift-click and placing a piece into the faded slot work as on an empty slot (look CQ-CMP-71, row `mob-and-block-tweaks #20`).
- [ ] **CMP-77 /reload during another one:** a /reload whose datapack sync runs while KubeJS shows the empty tags of another one (`/cdevtest reloadrace` forces it) -> no "Empty array?" crash; an arc furnace still recycles an iron plate (SQ-CMP-77). Not run.

Frozen corpses (2026-12-06, `biomes #21`): **CMP-53** look: summon or find frozen corpses of each look (CWG-16) ->
a stray without clothes, frost on the legs only while boots are in it and on the upper arms only while a chestplate is
(taking a piece out takes its frost), a Frostbitten with and without the frost layer, all lying; WTHIT and the name say
"Frozen Corpse" (user_checks.md). **CMP-54** rising (rewritten 2026-12-14 for ruling R3, `temperature #114`): take
every item from a frozen corpse but its worn armor and held items -> about 1 minute later a clothless stray (it stays
bare after a rejoin) or a Frostbitten stands in its place, wearing and holding exactly what was left (an emptied
corpse: nothing; no bow, no spawn clothes), every piece dropping on death (drop chance over 1) and never despawning
(PersistenceRequired); an item left in the main inventory (not the held one), an additional item (Curios, elytra slot)
or loot not yet rolled keeps it a corpse; putting an item back first stops it; a frozen corpse never opened never
despawns. **CMP-55** risen stray with Supplementaries and Survivality loaded (both mix Stray): rising never crashes the
server (`corpses #10`), the stray is bare on a client, and after a server restart it is still there (never despawns)
and still bare. CMP-54 PASS in r1213b5 (2026-12-14); the restart part and CMP-55 stay owner and client checks.

Box move and squid (2026-11-24, `creative-compat-publish #8`, `#9`): SQ-CMP-09s and CQ-CMP-09 superseded by SQ-CEN-09 and
CQ-CEN-02 (the box is Creative Engineering's, [creative_engineering.md](creative_engineering.md) 4.2); squid and whales
SQ-MT-04 to -06 ([mob_block_tweaks.md](mob_block_tweaks.md) 2.10; SQ-PSM-08 superseded).

Neutral jar and mixin helper (2026-11-25, queue section 9, `creative-compat-publish #13`, `#25`): SQ-CMP-39 (moved
scripts still apply), -40 (no mixin-package helper class; since 2026-11-28 no `[nether_fog]` section and no fog class),
CQ-CMP-41 (each Nether biome its own fog, and a Nether portal view; rewritten 2026-11-28), -42 (Additional Items opens).

Jar-filled tags and pack-gated Cozy changes (2026-11-28, queue section 10, `creative-compat-publish #27`): SQ-CMP-43
(standalone tiers and deny tag), -44 (full pack counts against the last dump), -45 (Cozy trades with and without Creative
Delight; draft).

Wave 2 carve (2026-11-24, queue): SQ-MELT-21 and -22 (carry-over, merge and new file), -23 (new tag namespace), -24 (End no fire), CQ-MELT-02 (tooltip); SQ-GSH-10 to -12; SQ-SNP-06; SQ-CGE-17, -18; CQ-RPI-94 (fov carry-over, into Creative Atmosphere since 2026-12-06), CQ-RPI-95 (Fleet-Footed fix and fov; superseded 2026-11-30 by SQ-RPI-97, the fix with two perf bots, and CQ-RPI-94), SQ-RPI-96 (Raspberry Pie alone). Headless: `tools/test_melting.sh` 34/34.

Inventory screens and worn items (2026-12-15, [plan_curios_inventory.md](plan_curios_inventory.md); all in
[user_checks.md](testing/user_checks.md)): **CMP-56** elytra stay in the back slot after a rejoin. **CMP-57** the eye button hides
them. **CMP-58** corpse keeps the curios layout. **CMP-59** no Lightman's Currency buttons, Alt+T opens the Team Manager. **CMP-60**
Curios and Cosmetic Armor screens open each other. **CMP-61** shift-click armor to the cosmetic slots. **CMP-62** attribute
descriptions. **CMP-63** cosmetic curios in cosmetic armor slots. **CMP-64** cosmetic curios on armor stands. **CMP-65** backpack
arrows. **CMP-66** backpack arrows with a held item.

Small mob additions (2026-12-16): SQ-MOB-FEATHER-01 (feathers by count and direction), SQ-NB-03 (a crow lands on a live wire
and takes no shock), client looks CQ-MOB-FEATHER-02 and CQ-NB-04 ([user_checks.md](testing/user_checks.md)).

### 1.4.0 build tests (open)

Drafted rows, linted and dry-run only; none has run. Boot groups, setup and rigs: the
[draft READMEs](todo/build_1_4_0/tests_draft/README.md) of steps 1 to 6. Each line names its draft batch, which holds the setup.

- [ ] **SQ-CMP-81** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)): End death: 23 stacks in every kind of place, a filled backpack, Curse of Vanishing and 30 levels stay, twice in a row and over a relog. Action: a bot in the End with armor, offhand, 9 inventory stacks (one a filled backpack, one a filled shulker box), 5 curios with a wallet of coins and 4 cosmetic pieces, two of the stacks with Curse of Vanishing; `/kill` twice, all it has compared before and after with `/zcp same`; then logged out and in. Expected: `places=0 total=0 pack=true xp=true` after both deaths and the relog: each stack with its NBT in its place, no more and no fewer; no item on the ground, no corpse, no mark left.
- [ ] **SQ-CMP-82** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)): End death: stacks on the cursor and in a crafting grid go back into the inventory, or once to the ground when it is full. Action: a bot dies with 7 diamonds on the cursor and logs and sticks in the grid: in its own inventory, at a crafting table, and with all 36 slots full. Expected: `total=0` each time: nothing lost, nothing doubled. The first two leave nothing on the ground; with a full inventory the three stacks lie there and 36 stay.
- [ ] **SQ-CMP-83** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)): Controls: Overworld, Nether, a death elsewhere in the same tick, the Overworld after the End, and the switch off leave a corpse as before. Action: the 23 stacks of SQ-CMP-81 on four bots: a death in the Overworld, one in the Nether; one End and one Overworld death in the same tick in both orders; the End bot then dies in the Overworld; an End death with `[end_death] keepInventory` off in memory. Expected: each control: nothing kept, one corpse with 21 stacks (the two with Curse of Vanishing are gone), no levels; the End bot keeps all both times although another player drops in the same tick.
- [ ] **SQ-CMP-84** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)): End death: logged out while dead, and the dragon killed between death and respawn: both still keep everything. Action: a bot dies in the End and is logged out in the same tick, its saved player read at the next login, then a normal relog; another bot goes near the exit portal until the first dragon is there; the first bot and the dragon are killed in one tick, before the respawn. Expected: the saved dead player has all 23 stacks, 30 levels and the mark; the mark is gone after a login alive. With the dragon killed in between (`killed=true`) `places=0 total=0`, no corpse.
- [ ] **SQ-CMP-85** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)): End death after the first dragon kill: a corpse with everything, as before. Action: the same 23 stacks after SQ-CMP-84 killed the dragon; at the end `/end_island reset`, so the section can run again. Expected: `killed=true`; nothing kept, one corpse with 21 stacks, no levels; after the reset `killed=false`.
- [ ] **SQ-CMP-86** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)): Waystones and sharestones break only under a diamond or netherite pickaxe; portstones and warp plates keep their tool. Action: two waystones, two sharestones, a portstone and a warp plate placed by a bot; the share of each block broken per tick with a bare hand, an iron, a diamond and a netherite pickaxe; the waystone and a sharestone then mined with diamond. Expected: hand and iron: 0 or less for the four waystones and sharestones, above 0 for the other two; diamond and netherite: above 0 for all; the mined ones are gone and lie on the ground as items.
- [ ] **SQ-CMP-87** ([j_compat_server.qb](todo/build_1_4_0/tests_draft/j_compat_server.qb)): FTB defaults in a new world: home, back, spawn and tpa work, warp, rtp, kickme, trashcan, enderchest, leaderboard, recording and nickname are gone, for operators too; no chunk can be force loaded. Action: the world's two FTB files; which commands a player and an operator may use; sethome, home; a claim and a force load through FTB Chunks' own calls. Expected: both files hold the pack's values; the first seven commands yes, the others no at both levels; home brings the bot back; claim=true load=false limit=0 claims=500.
- [ ] **SQ-CMP-92** ([k_tweaks_server.qb](todo/build_1_4_0/tests_draft/k_tweaks_server.qb)): Wardrobe backpacks that hold items: nothing goes in, everything comes out, nothing is lost or doubled over use, place, open, pick up and break; empty ones do not open. Action: for each of the three backpacks, a bot with a filled one (cobblestone, a named worn sword, a filled shulker box, a potion, pearls and more): use; cursor click, drag, number key and shift-click into it; take two stacks out; place and pick up twice with a look inside; place and break. Then the same with an empty one. Expected: every step says equal=true (all items counted, those inside backpacks, block and ground too); put_in=0 with the item and the block; taken=65; the filled one opens, the empty one opens neither as item nor as block and can still be placed and picked up.
- [ ] **SQ-CMP-93** ([k_tweaks_server.qb](todo/build_1_4_0/tests_draft/k_tweaks_server.qb)): Hoppers and machines empty a placed Wardrobe backpack and put nothing into one, nor into the item. Action: a placed Travel Backpack with 30 items in five stacks, a hopper with sticks above it, a hopper and a chest below, a powered dropper with sticks beside it; the same without contents; sticks offered through the item handler of every side and to the item in hand. Expected: after 20 s the chest and the hopper below hold the 30 items, the backpack none; the hoppers above and both droppers keep their 5 sticks; taken=0 four times.
- [ ] **SQ-CMP-94** ([k_tweaks_server.qb](todo/build_1_4_0/tests_draft/k_tweaks_server.qb)): Hits on corpses: only empty ones wear down (2 hits a skeleton, 2 more gone); items anywhere in it, loot not yet rolled, frozen corpses and remains survive 8 hits. Action: summoned corpses: empty in the Overworld, Nether and End; empty Ancient; one stack in the main, armor, offhand and additional slots; loot table not yet rolled; frozen with and without items; remains; a bot hits each up to 8 times. One hit once, stocked for 3 s, emptied and hit again. One that takes 16 hits of no player. Expected: the three empty ones: player, skeleton, skeleton, gone; the ancient one gone at the second hit; the other eight unchanged after 8 hits with their stack; the restocked one starts over (player, then skeleton); no item on the ground.
- [ ] **SQ-CMP-95** ([k_tweaks_server.qb](todo/build_1_4_0/tests_draft/k_tweaks_server.qb)): Corpse of a player who died with nothing but Curios: 8 hits of another player leave it and its items; opened and emptied, it breaks. Action: a bot with a Travel Belt and a wallet with 12 gold coins as its only things is killed; a second bot hits the corpse 8 times; the first slots are emptied through the entity data and the corpse hit 4 times. Expected: the corpse holds the same number of stacks (1 or more) after all 8 hits; with the additional items removed it goes: player, skeleton, skeleton, gone.
- [ ] **SQ-CMP-96** ([k_tweaks_server.qb](todo/build_1_4_0/tests_draft/k_tweaks_server.qb)): Hummingbird feeder: sugar, powdered sugar and honey fill it once, honey and water give the bottle back, also with a full inventory; the bird drinks from it. Action: a survival bot uses 13 stacks on feeders set to empty, water, sweet and both; the drink sweeteners listed; a hummingbird 4 blocks from a full feeder for 60 s. Expected: each line as expected: one item used where the contents change, none where they do not, one bottle back for honey and water, on the ground when the inventory is full. LOOK: the bird.
- [ ] **SQ-CMP-97** ([k_tweaks_server.qb](todo/build_1_4_0/tests_draft/k_tweaks_server.qb)): /cc nv: endless Night Vision without particles, off with the second use, replaces a potion; operators only. Squid and Glow Squid are 0.6 blocks, also after a reload of their chunk. Action: the command run twice as a bot, then over a Night Vision of 100 s and once more; who may use it as a player and as an operator; the hitboxes of both squids and a cod; the squids again after their chunk was unloaded; both killed. Expected: ticks 2147483647 or a little under with particles=false icon=true, then 0; the same over the potion; cc=no for the player, yes for the operator; squid 0.60 x 0.60, eyes 0.30, cod 0.50 x 0.30; an ink sac and a glow ink sac on the ground.
- [ ] **CQ-CMP-88** ([j_client.qb](todo/build_1_4_0/tests_draft/j_client.qb)): End death on a real client: a stack on the cursor and one in the grid are kept, the line "Ancient dragon magic preserved your form after death" shows once. Action: in the End, survival, armor, a belt, 5 levels, the inventory open with 7 diamonds on the cursor and 3 logs in the grid; `/kill`, respawn, the hotbar line at about 1, 2, 3 and 6 s; then the inventory. Expected: text: 7 diamonds, 3 logs, the helmet, the belt and 5 levels are back, no corpse and no item left in the End. LOOK: the line above the hotbar in one of the first three shots, not in the last.
- [ ] **CQ-CMP-89** ([j_client.qb](todo/build_1_4_0/tests_draft/j_client.qb)): The waystone list fills 85 % of the screen's height: 14 of 15 waystones on the first page, the buttons still on the screen. Action: 16 waystones used once each, the last one again: the list, its second page, the search box. Expected: text: 14 waystone buttons on page 1 at a GUI height of 540 (1.3.0 showed 9), 1 on page 2; LOOK: nothing overlaps, the page buttons are inside the screen.
- [ ] **CQ-CMP-90** ([j_client.qb](todo/build_1_4_0/tests_draft/j_client.qb)): Vines on a wall have the color of the grass, not of the leaves; cave vines and the vine item are as before. Action: a wall of stone with vines beside a grass block wall and an oak leaves wall, cave vines under a stone roof, the vine item held (plains). Expected: LOOK: the vines have the green of the grass tops, not the darker green of the leaves; the held vine keeps the leaf color; cave vines without a tint.
- [ ] **CQ-CMP-91** ([j_client.qb](todo/build_1_4_0/tests_draft/j_client.qb)): Claimed chunks on Xaero's World Map: team color with an edge and tooltip, changes at once; the right-click menu offers Claim and Unclaim. Action: 9 chunks claimed with FTB Chunks' command, the world map open, the mouse on the chunk; the middle one unclaimed while the map is open; right-click on the free and on a claimed chunk; the map of the Nether from the Overworld is by hand. Expected: text: the claim and unclaim succeed; LOOK: 9 chunks in the team color with one outer edge, the team name in the tooltip; after the unclaim a hole with an edge; the menus with "Claim Chunks (1)" and "Unclaim Chunks (1)".
- [ ] **CQ-CMP-98** (row CMP-98 of [k_fog.qb](../tools/scratch_query/batches/r1231/k_fog.qb)): Nether fog with Distant Horizons installed: full at 8 chunks at render distance 12, from 4 chunks in basalt deltas and soul sand valley and from 6 in the other three; no distant terrain. Action: render distance 12, Distant Horizons on; a spectator in each of the five vanilla Nether biomes at the spot with the longest free view, one shot each. Expected: the game's fog reads 64 to 128 blocks in the first two and 96 to 128 in the others; LOOK: nothing shows past the fog.
- [ ] **CQ-CMP-99** ([k_client.qb](todo/build_1_4_0/tests_draft/k_client.qb)): JEI: seven search shortcuts find the whole family, @minecraft as before; "Smelts 8 items" on fuel; names of slimes and Wardrobe backpacks. Action: JEI searches with a word behind each shortcut that only a member of the family has; tooltips of charcoal, a stick, a lava bucket and stone; the spawn eggs, the bucket and the backpacks by their new names. Expected: text: every search finds its item, @ie nothing of Supplementaries, @minecraft no wrench; Smelts 8, 0.5 and 100 items, none on stone; the names found; no "Slots" line on the backpack. LOOK: the fuel line dark gray.
- [ ] **CQ-CMP-100** ([k_client.qb](todo/build_1_4_0/tests_draft/k_client.qb)): JEI effect pages: more text on a page, Dioxide and Collapsing with one slot that cycles, nothing overlaps. Action: the JEI pages of Dioxide and Collapsing, Dioxide again after 3 s, and of the two effects with the longest texts (Toxin 577 characters, Burning 416). Expected: LOOK: as the look line says.
- [ ] **CQ-CMP-101** ([k_client.qb](todo/build_1_4_0/tests_draft/k_client.qb)): Villager inventory: gold box, even labels, marks for cold and heat; also at the largest GUI scale (second run in the launch of section 3). Action: the inventory of a villager through its own button, in mild weather, in a Mid Winter night, and between lava and on fire. Expected: LOOK: as the look lines say.
- [ ] **CQ-CMP-102** ([k_client.qb](todo/build_1_4_0/tests_draft/k_client.qb)): WTHIT: bars of engineering blocks and the kitchen station lines only with goggles; a furnace always shows its progress. Action: a Create Fluid Tank with water, an LV capacitor, an ME Kitchen Station and a burning furnace, each looked at without and with Engineer's Goggles. Expected: LOOK: bare shots of the first three show name and mod only, goggles shots also the bar or the line; both furnace shots have the progress.
- [ ] **CQ-CMP-103** ([k_client.qb](todo/build_1_4_0/tests_draft/k_client.qb)): A map in the offhand stands still on the screen at its usual place, on foot and in a boat. Action: a map made by using an empty one, moved to the offhand, a sword in the main hand; one shot standing, one sitting in a boat. Expected: LOOK: the map upright and whole in both shots, the sword as always. Walking, jumping, being hurt and rowing are looked at in play, not here.
- [ ] **CQ-CMP-104** ([k_client.qb](todo/build_1_4_0/tests_draft/k_client.qb)): Squid and Glow Squid are smaller than a block, the model on its feet and as large as its hitbox. Action: both squids and a full block side by side. Expected: LOOK: as the look line says.
- [ ] **CQ-CMP-105** ([k_client.qb](todo/build_1_4_0/tests_draft/k_client.qb)): Wardrobe backpacks on a client: an empty one opens no screen, a filled one opens and only gives out; no ghost items. Action: use an empty and a filled Decorative Travel Backpack; in the screen put gold on a free slot and shift-click it, take the first stack out; close and look again. Expected: text: no screen for the empty one; the free slot stays empty and the gold with the player; the taken stack is gone from the backpack after a reopen.
- [ ] **CQ-CMP-106** ([k_client.qb](todo/build_1_4_0/tests_draft/k_client.qb)): [names] slimes = "SLIMES": Slime and Magma Slime. Action: JEI searches for the spawn eggs, the bucket's name. Expected: text: Magma Slime Spawn Egg and Slime Spawn Egg exist, no Slime Cube and no Magma Cube.

### 1.4.0 leftovers tests (open)

Rows of scratch run r1229 ([README](../tools/scratch_query/batches/r1229/README.md): boots and setup). Each line names its batch.

- [ ] **CMP-107:** ([k_fog.qb](../tools/scratch_query/batches/r1229/k_fog.qb); the batch reads the earlier distances, run CMP-98 of r1231 instead) Nether fog from 4 chunks in basalt deltas and soul sand valley and from 6 in the other three, full at 8 chunks; no distant terrain. Expected: the fog reads 64-128 in those two and 96-128 in the others; LOOK: a gradual thickening, nothing past the fog.
- [ ] **CMP-108:** ([k_title.qb](../tools/scratch_query/batches/r1229/k_title.qb)) Title picture, launch 1: a picture of the pack is picked, not the End one. Expected: one pick, not the one before, not the End one; LOOK: the shot.
- [ ] **CMP-109:** ([k_title.qb](../tools/scratch_query/batches/r1229/k_title.qb)) Title picture, launch 2: another one than at the last start. Expected: one pick, not the one before, not the End one; LOOK: the shot.
- [ ] **CMP-110:** ([k_title.qb](../tools/scratch_query/batches/r1229/k_title.qb)) Title picture, launch 3: another one again; then the End is visited. Expected: one pick, not the one before, not the End one; LOOK: the shot.
- [ ] **CMP-111:** ([k_title.qb](../tools/scratch_query/batches/r1229/k_title.qb)) Title picture, launch 4: another one again, the End one allowed. Expected: one pick, not the one before; LOOK: the shot.

### 1.4.0 leftovers 2 tests (open)

Rows of scratch run r1231 ([run doc](testing/scratch_run_2026-12-31.md): boots and setup). Each line names its batch.

- [ ] **CMP-113:** ([p_pair.qb](../tools/scratch_query/batches/r1231/p_pair.qb)) 15 filled items moved one hotbar slot in the creative menu on a dedicated server keep what they hold. Expected: the same 8 and 7 items with the same contents, none lost, none doubled, no CEContents key in any stack.
- [ ] **CMP-114:** ([p_pair.qb](../tools/scratch_query/batches/r1231/p_pair.qb)) 15 filled items copied with the middle button and dropped from the creative menu: each copy holds the same, the originals stay. Expected: the dropped copies are the same 8 and 7 items with the same contents, the inventory still holds the originals, and the last copy too; no CEContents key.
- [ ] **CMP-115:** ([p_pair.qb](../tools/scratch_query/batches/r1231/p_pair.qb)) Survival: the same 15 filled items moved in the inventory, into a chest and back are unchanged and never doubled. Expected: the same 8 and 7 items with the same contents after the move, in the chest and back; the chest is empty at the end and the inventory while they are in the chest.
- [x] **CMP-116:** ([e_end.qb](../tools/scratch_query/batches/r1231/e_end.qb)) Dedicated server with Distant Horizons starts without a mixin error, its generation off, and says that it sends the End. Expected: both lines of Creative Compat are there; no failed Creative Compat mixin, no missing Distant Horizons class. *2026-12-31 PASS (r1231).*
- [ ] **CMP-117:** ([a_server.qb](../tools/scratch_query/batches/r1231/a_server.qb)) Dedicated server without Distant Horizons starts without a mixin error or a missing class. Expected: no Distant Horizons jar in mods; no failed Creative Compat mixin, no missing Distant Horizons class, no line about its generation or terrain.
- [x] **CMP-118:** ([e_end.qb](../tools/scratch_query/batches/r1231/e_end.qb)) The End made to 32 chunks: Chunky, then Distant Horizons, each timed; files, database and heap before and after. Expected: both jobs end; the End database holds sections past 12 chunks, the overworld one too. Numbers are kept and printed: seconds and chunks a second of each job, MB of the End folder and its database, live heap after a full collection. *2026-12-31 PASS (r1231).*
- [x] **CMP-119:** ([e_pair.qb](../tools/scratch_query/batches/r1231/e_pair.qb)) Control, sendStoredTerrain = []: in the End nothing arrives but the chunks around the player. Expected: at most 4 stored sections farther than 12 chunks from both places; the server log names no dimension; its End files did not grow. *2026-12-31 PASS (r1231).*
- [x] **CMP-120:** ([e_pair.qb](../tools/scratch_query/batches/r1231/e_pair.qb)) A player who logs in inside the End gets its stored terrain to 24 chunks, once; the server generates nothing. Expected: 90 % or more of the sections within 24 chunks of both the player and the center, none past 24 chunks; at most 3 refusals in the client log; the same chunks and sections on the server as after the pregeneration. *2026-12-31 PASS (r1231).*
- [x] **CMP-121:** ([e_pair.qb](../tools/scratch_query/batches/r1231/e_pair.qb)) End to Overworld: no far terrain is asked for there; back in the End the rest arrives without a new login. Expected: at most 4 overworld sections past 12 chunks; in the End 90 % or more of the sections that were out of reach from the west side. *2026-12-31 PASS (r1231).*
- [x] **CMP-122:** ([e_pair.qb](../tools/scratch_query/batches/r1231/e_pair.qb)) Ten trips between the End and the Overworld: no crash, the player is still there. Expected: the server lists one player in the End; no crash report on either side; at most 10 refusals. *2026-12-31 PASS (r1231).*
- [ ] **CMP-123:** ([e_pair.qb](../tools/scratch_query/batches/r1231/e_pair.qb)) LOOK: the End from its center in four directions and from the edge, purple fog closing at 24 chunks. Expected: LOOK: the four towers on each side fade with distance (12 chunks clear, 16 hardly, 20 half, 23 nearly gone), the fog has the End's dark purple, no hard edge, no hole between near and distant terrain. The server's files as before.
- [ ] **CMP-124:** ([k_fog.qb](../tools/scratch_query/batches/r1231/k_fog.qb)) Ten trips Overworld -> Nether -> Overworld: no crash; the Overworld has its distant terrain and its fog back each time. Expected: no crash report; the Nether's fog still ends at 128; LOOK: the two overworld shots show the same distant terrain to the same distance, no Nether fog.
- [ ] **CMP-125:** ([k_client.qb](../tools/scratch_query/batches/r1231/k_client.qb)) A client without Distant Horizons starts, and the Nether has the same fog: full at 8 chunks at render distance 12. Expected: the log has no failed Creative Compat mixin and no missing Distant Horizons class; the fog ends at 128 blocks and starts between 64 and 96; LOOK: fully fogged at 8 chunks, colors as in CMP-98.
- [x] **CMP-126:** ([e_end.qb](../tools/scratch_query/batches/r1231/e_end.qb)) The End made to 100 chunks as the runbook says, timed; stops under 8 GB free. Expected: both jobs end with 8 GB or more free; the same numbers as CMP-118, for the runbook. *2026-12-31 PASS (r1231).*
- [ ] **CMP-127:** ([e_pair.qb](../tools/scratch_query/batches/r1231/e_pair.qb)) As shipped: a login in the End gets the stored terrain to 96 chunks; LOOK: the outer islands from the center. Expected: 80 % or more of the sections within 96 chunks, none past them; at most 3 refusals; the server's files as after CMP-126; live heap of the server printed. LOOK: outer islands on the horizon in the four directions, fading into purple from about 62 chunks on.
- [x] **CMP-128:** ([k_ui.qb](../tools/scratch_query/batches/r0101/k_ui.qb)) Fleet-Footed widens the view by an eighth of its speed bonus: the new default 0.125. Expected: the file of a fresh client says 0.125; the widening at 0.125 is 0.12 to 0.13 of the widening at 1, so the view follows the setting. (TODO `creative-compat-publish #35`) *2027-01-01 scratch client PASSED (r0101, CMP-128).*
- [ ] **CMP-129:** ([k_ui.qb](../tools/scratch_query/batches/r0101/k_ui.qb)) An empty corpse wears down under hits and is gone after four. Expected: Stage 1 (a skeleton) after two hits, gone after four, no item left; LOOK: the player shape, then the skeleton. (TODO `creative-compat-publish #48`)
- [ ] **CMP-130:** ([p_ui.qb](../tools/scratch_query/batches/r0101/p_ui.qb)) Empty corpse hit by a client on a dedicated server: skeleton after two hits, gone after four on both sides. Expected: Stage 1 on the server after two; after four the client aims at no corpse and the server has none. (TODO `creative-compat-publish #48`)

## 5. History

- 2026-12-23: `IeArcRecyclingTagsMixin`: a /reload started inside another one crashed the server with "Empty array?" (`engineering-recipes #6`). From the start of a /reload to the end of its recipe event KubeJS shows every item tag as empty; the datapack sync of the first /reload, where Immersive Engineering fills its arc recycling recipes from the other recipes' outputs, fell in that time. The calculation now reads the loaded tags. It is not put off: the recipes go to the clients right after the sync, and an unfilled recycling list throws there.
- 2026-12-17: plan 5: AFK test, closed Nether portal view option, villager inventory screen, access guard, clothes and armor slots (1.2; `misc-gameplay #11`, `tnt-and-portal #42`, `mob-and-block-tweaks #11`).
- 2026-12-17: siege fuse, bleed-out attacker, Dramatic Doors recipes, ready-chunk skips, Armor Trims and cycling JEI pages (1.1).
- 2026-12-16: chicken feathers, crows on wires, soapy air, hotbar lines, flowing splashes (section 1, last entry).
- 2026-12-15: inventory screens and worn items (section 1, last entry; plan_curios_inventory.md steps 3 and 5 to 8).
- 2026-11-28: the one-color Nether fog removed (`NetherFogColour`, `[nether_fog]`; `#26`, N1); the surface tier and vein
  undo deny tags filled by the jar, the Cozy guide and trade changes gated on Creative Delight (`#27`, N3); the nightstand
  item handler removed (`decor-and-framed-blocks #3`, N5). Plan: [plan_wave1_rebuild.md](old_plans_need_execute/plan_wave1_rebuild.md).
- 2026-11-25: `CorpseAdditionalContainerMixin$Loose` (a nested class in the mixin package, IllegalClassLoadError on the
  first Additional Items menu) moved to `corpse/LooseAdditionalItems`; the other mixins hold no nested or anonymous class
  (`creative-compat-publish #25`). Pack tuning to the pack folder and the `[nether_fog]` switch (`#13`, section 3);
  mods.toml description and URLs.
- 2026-11-01: carved (wave 3). Creative Common 1.1.06 loses the classes, mixins, sections and resources; Calendar,
  Devtools, Creative Delight and Creative Brewing require `creativecompat`. Added ModList gates that were missing for
  the spout gun farmland, nightstands, sack scroll, banner atlas and monster box listeners.
- 2026-11-22: publish pass (publish_readiness.md section 4, TODO `creative-compat-publish #1` to `#6`): pack balance
  out of the jar, description corrected, `[mixins]` enable keys, version ranges for every gated mod, exact Breezy gate,
  Cozy feather gate, Create copycat holder (`surface/CreateCamo`), sinking render tag test first, hook faults logged
  once, config migrations dropped, `logOverflow` off by default, crop recipes and dimension tags in the jar; corpse
  skeletons draw Customizable Elytra. Sections 1 to 5 checked against the code and corrected 2026-11-23 (PR-CP-18: 24 top-level config tables, 86 common + 62 client mixins, 32 with an enable key, 11 pass-through tiers, hooks table).
- 2026-11-04: campfire rain, Comfort, the Campfire Rules JEI rows and `[campfire]` moved to Creative Delight
  (creative_split.md 7.9 step 1); Compat 33 -> 32 common mixins. Tests SQ-CFR.
- 2026-11-04 (creative_split.md 7.14): from Creative Common, the Create: Dreams & Desires jetpack tooltip null-level
  guard (`JetpackItemTooltipMixin`) and the falling-block water splash (`FallingBlockWaterSplashMixin`): third-party
  and vanilla behavior fixes, not interface or perf. Common keeps its interface, API and engine/perf rows (2.4).
- 2026-11-14 to 2026-11-15: pass-through blocks (blockrunner.md 3.10): `surface/Pass*`, 13 new mixins (`WallSlideMixin`
  renamed `InsideBlocksMixin`), `[surface.passthrough]`, `[surface.wthit] passThrough`, `[debug.passthrough]`; the
  tier tags `kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js` ship in the jar from the 2026-11-15 00:40
  build; `[leaf_piles]` and `LeafPileSlowMixin` removed (migration above). Built, not installed.

- 2026-11-17: the flower tags' item side (removal of wild plants, Botania special flowers, the flower crown and the azalea piles from the flower tags, with the floating, planter box and flower box tags that keep them) moved from the pack folder's `animal_tags.js` into Compat's `kubejs/data/creativecompat/kubejs/tags/flower_tags.js`: one handler reads the members, adds them straight and removes them, so the order is inside Compat (plan_rules_fixes_followup.md F7; closes plan_rules_fixes.md owner item 3). Same tag content (SQ-RFX-30, -31). Built, not installed until the next Compat install.

Lines moved out of code comments (2026-11-17, plan_rules_fixes.md section 17):

- 2026-09-09: if-chain, not a switch: an enum switch compiles to a synthetic ItemPhysicSplit$1 that loads lazily and was missing at runtime (NoClassDefFoundError, crashes 2026-09-09 and 2026-09-17) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/itemphysic/ItemPhysicSplit.java)
- 2026-10-05: <p><b>Which recipes need a template.</b> Armor Trims' table ({@code SmithingMenuNew#createResult}, bytecode-read 2026-10-05) refuses a template-less recipe when the material is in a tag listed in {@code ArmortrimsApi.upgradeBaseBlockedConditions} whose condition is on - by default {@code #forge:ingots/netherite}, switched by {@code "Disable Vanilla Netherite Upgrading"} in {@code config/armor_trims.toml} (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/jei/ArmorTrimsSmithing.java)
- 2026-10-05: JEI 11.8 matches on both, throws "no recipe category registered" on the first {@code addRecipes}, and both pages stay empty (seen in logs/latest.log 2026-10-05) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/jei/ArmorTrimsSmithing.java)
- 2026-10-20: Which blocks qualify is {@link BlockModelIcons#verdict} (any namespace since 2026-10-20; {@code [wthit] iconExclude} opts out) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/WthitBlockModelIcon.java)
- 2026-10-20: Starter Kit port (feature_writeup/feature_porting.md 1, Starter Kit 7.0 + Collective gear functions, jar retired 2026-10-20) (kubejs/data/creativecompat/kubejs/other/starter_kit.js)
- 2026-10-20: The jars are in disabledmods/ (2026-10-20) (kubejs/data/creativecompat/kubejs/other/feature_ports.js)
- 2026-10-20: A block with no pick item (the 2026-10-20 audit found 272: 70 Display Delight plates, Colored Water's 64 cauldrons, Immersive Posts' 30 post parts, Delightful's and Central Kitchen's pies, Create belt funnels...) leaves the icon empty, and an item whose model is missing shows the purple/black cube (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/WthitBlockModelIcon.java)
- 2026-11-01: Creative Compat: item tags for the flower box, planter box, chalk and microblock tweaks; moved from kubejs/server_scripts/tags/misctags.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/tags/misctags.js)
- 2026-11-01: Creative Compat (feature_writeup/creative_compat.md): the pack's tweaks to third-party mods that have no wider system of their own, carved out of Creative Common on 2026-11-01 (creative_split.md 7.5, 7.6) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-01: Creative Compat; moved from kubejs/server_scripts/other/starter_kit.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/other/starter_kit.js)
- 2026-11-01: Creative Compat: tags of the ported tier-1 mods (feature_writeup/feature_porting.md 1; recipes in other/feature_ports.js); moved from kubejs/server_scripts/tags/feature_port_tags.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/tags/feature_port_tags.js)
- 2026-11-01: Creative Compat; moved from kubejs/server_scripts/tags/item_physics_tags.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/tags/item_physics_tags.js)
- 2026-11-01: Creative Compat; moved from kubejs/server_scripts/other/flowers.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/other/flowers.js)
- 2026-11-01: Creative Compat; moved from kubejs/server_scripts/other/feature_ports.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/other/feature_ports.js)
- 2026-11-01: Creative Compat: decor blocks with no system of their own (feature_writeup/creative_split.md 7.6); moved from kubejs/startup_scripts/items/decor_blocks.js on 2026-11-01 (development/creativeCompat/src/main/resources/kubejs_startup/creativecompat/decor_blocks.js)
- 2026-11-19: corpse screen sections: cosmetic armor and curio slots, curio origin at death, Transfer Items to the exact curio slot, the corpse model's own cosmetic armor (plan_corpses.md 3.6, TODO `corpses #4` round 1; SQ-CMP-17, CQ-CMP-18 to -20) (corpse/CorpseSections, CorpseCurios, CorpseSectionsClient, six Corpse*Mixin, CompatConfig.Corpses)
- 2026-11-18: skeleton corpses sink in water and lava (`[corpses] skeletonsSink`, `sinkSpeed`; TODO `corpses #9`; SQ-CMP-16); the sealed mark is gone (ruling 24)
- 2026-11-18: corpse decay on world time with Nether and End rules, armor shown follows contents, wither skeleton look (plan_corpses.md 3.1, TODO `corpses #1`, `corpses #6`; SQ-CMP-10 to -13, CQ-CMP-14) (corpse/, CorpseDecayMixin, CorpseRendererMixin, CompatConfig.Corpses)
- 2026-11-01: Creative Compat: Curios slot membership for the pack's own slots (data: kubejs/data/creativeengineering/curios/; feature_writeup/curios_slots.md); moved from kubejs/server_scripts/tags/curiostags.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/tags/curiostags.js)
- 2026-11-01: cropSeasons, cropOutOfSeason: creativecalendar-common.toml [wthit] (Creative Calendar, 2026-11-01) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-01: Creative Compat; moved from kubejs/server_scripts/economy/coin.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/economy/coin.js)
- 2026-11-01: Creative Compat; moved from kubejs/server_scripts/other/dead_recipe_removal.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/other/dead_recipe_removal.js)
- 2026-11-01: The sections moved out of Creative Common's creativeengineering-common.toml on 2026-11-01 with keys, comments and defaults unchanged; the first boot with Compat copies a player's values over ({@code swap.ConfigRename.carrySections}, called from {@link CreativeCompat}). {@code [shrapnel]}, {@code [surface]} and {@code [vein_undo]} came from Creative Engineering's file (same name, creativeengineering-common.toml) on 2026-11-06 with the TNT shrapnel, walk speed and Ore Excavation undo code; keys, comments and defaults unchanged, carried or merged the same way ({@link #ENGINEERING_SECTIONS}) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-01: Creative Compat: display names; moved from kubejs/client_scripts/namechanges.js on 2026-11-01 (kubejs/assets/creativecompat/kubejs/names.js)
- 2026-11-01: Creative Compat: block tags for the mod tweaks; moved from kubejs/server_scripts/tags/blocktags.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/tags/blocktags.js)
- 2026-11-01: Creative Compat startup script (loaded from the Compat jar by the startup loader); moved from kubejs/startup_scripts/func/item_physics.js on 2026-11-01 (development/creativeCompat/src/main/resources/kubejs_startup/creativecompat/item_physics.js)
- 2026-11-01: creativeCompat: Creative Compat (mod id creativecompat, feature_writeup/creative_compat.md), carved out of Creative Common on 2026-11-01 (creative_split.md 7.5, 7.6) (development/creativeCompat/build.gradle)
- 2026-11-01: Creative Compat; moved from kubejs/server_scripts/other/misc_mods.js on 2026-11-01 (kubejs/data/creativecompat/kubejs/other/misc_mods.js)
- 2026-11-01: Creative Compat: item tooltips for the mod tweaks (misc mods, Quark, Supplementaries, Framed and copycat blocks, flower pots); moved from kubejs/client_scripts/tooltips.js on 2026-11-01, rows unchanged (kubejs/assets/creativecompat/kubejs/tooltips.js)
- 2026-11-01: The toml tables carried over from creativeengineering-common.toml, in order. {@code [cats]} (added 2026-11-01, after the carve) and {@code [giant_squid]} (2026-11-02) are new in this file and are not carried. {@code [campfire]} moved on to Creative Delight's file on 2026-11-04 (creative_split.md 7.9 step 1), which carries it from here. {@code [leaf_piles]} has no spec since 2026-11-15: carried from an old file, {@code surface.LeafPileMigration} then moves its value to {@code [surface.passthrough.leaf_pile] minLayers} and drops it (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-04: JEI World Interactions: Burning rows (Campfire Rules moved to Creative Delight 2026-11-04) (WorldRows is JEI-free; JEI loads its plugin later) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-04: Create: Dreams & Desires jetpack tooltip null-level guard (moved from Creative Common 2026-11-04) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/CompatMixinPlugin.java)
- 2026-11-06: Walking on blocks (surface/, from Creative Engineering 2026-11-06; [surface]) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-06: c: tag -> forge: tag of this pack (checked against kubejs/exported/tags, 2026-11-06) (development/backportedTempad/src/main/java/earth/terrarium/tempad/forge/UpstreamTranslator.java)
- 2026-11-06: The TNT shrapnel entity (shrapnel/, from Creative Engineering 2026-11-06, id creativecompat:shrapnel): fired on primed-TNT-entity detonation, and for the itemphysic.ItemBurnTransform burn-explosion rule through Common's util.BurnBursts (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-06: [shrapnel], [surface] and [vein_undo] came from Creative Engineering's file of the same name (2026-11-06), after this file's first release: carried into a new file, or merged into an existing one (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-06: The tables that came from Creative Engineering's creativeengineering-common.toml on 2026-11-06 (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-06: From Creative Engineering 2026-11-06: Ore Excavation undo rules (excavation/) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/CompatMixinPlugin.java)
- 2026-11-07: from creativecommon-common.toml (interface carve, 2026-11-07) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-07: Distant Horizons' FEATURES generator hands features smaller regions than vanilla's 3x3, so every basalt column it generates in the Nether warns: 440,000 lines in 15 minutes on 2026-11-07 (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/LogSpamFilter.java)
- 2026-11-07: Tested version range of the interface mods (moved with their mixins from Creative Common's CommonMixinPlugin, 2026-11-07): outside it the mod's mixins are skipped with one warning instead of crashing the boot (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/CompatMixinPlugin.java)
- 2026-11-07: - no nested members (Tempad was one until 2026-11-07; now its own jar, development/backportedTempad), so Compat needs no donor jar (development/creativeCompat/build.gradle)
- 2026-11-07: One fog color for the whole Nether, a deep red ({@link #RGB}), instead of each biome's own (perf.md 19.3, owner 2026-11-07) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/NetherFogColour.java)
- 2026-11-07: In Creative Compat since 2026-11-07 (was Common func/) (development/creativeCompat/src/main/resources/kubejs_startup/creativecompat/func/jei_order.js)
- 2026-11-07: interface mixins from Creative Common (JEI, tooltips, GUI titles, toasts, effect icons; 2026-11-07) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/CompatMixinPlugin.java)
- 2026-11-07: --- interface carve from Creative Common, 2026-11-07 --- WTHIT plugins: state lines, holder and pot contents, hives, campfires, coasters, tanks, remainder buffer, silk touch, sheared, operator blocks, block model icons (development/creativeCompat/src/main/resources/META-INF/mods.toml)
- 2026-11-07: [jei], [gui_title], [toasts], [tooltips], [coaster], [wthit] came from Creative Common's file with the interface code (2026-11-07); before the 2026-11-04 swap they were in patcherMod's creativeengineering-common.toml (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-07: The saved per-portal flag (IP default on) is ignored, so the wrong values saved on Portal Gun portals since 2026-11-07 are harmless (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/mixin/IPExitLiftMixin.java)
- 2026-11-07: Sections taken over from Creative Common's creativecommon-common.toml (interface carve, 2026-11-07) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-07: Immersive Portals and the Portal Gun (feature_writeup/old_plans_need_execute/plan_portal_changes.md, 2026-11-07) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-07: Nether terrain under the roof is mostly hidden by fog anyway, and its generation (basalt deltas especially) was a large part of DH's world-gen thread time on 2026-11-07 (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/DhDimensions.java)
- 2026-11-07: Vanilla measures and draws every line of every sign in block entity range on every frame: 1.8% of the render thread on 2026-11-07 (perf.md 19.3), mostly line widths and glyphs, for text too small to read (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/mixin/SignTextDistanceMixin.java)
- 2026-11-10: Ids follow the owner (feature_writeup/namespace_move.md): the shrapnel entity, the botanist pot block entity, the cardboard box, models, textures, tags and loot tables use this mod's namespace ({@link #NS}); until 2026-11-10 they were {@code creativeengineering}, and data/creativecompat/swaps/owner_namespace.json carries old saves (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-10: The pack's generated paintings moved from {@code creativeengineering:paintings/...} to {@code creativecompat:paintings/...} on 2026-11-10 (feature_writeup/namespace_move.md, D-PAINT); a painting saved before that is pointed at the new id when it loads, so it keeps its picture and saves under the new id (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/mixin/ImmersivePaintingMotiveAliasMixin.java)
- 2026-11-10: Each variant {@code ns:path} becomes {@code data/creativecompat/paintings/<ns>/<path>.png} + .json (until 2026-11-10 under creativeengineering; mixin/ImmersivePaintingMotiveAliasMixin moves placed paintings that still name the old id) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/paintings/PaintingArt.java)
- 2026-11-10: The namespace of every id this mod uses (was creativeengineering until the 2026-11-10 namespace move) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-14: Supplementaries flax is out (owner, 2026-11-14) (kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js)
- 2026-11-14: Left out on purpose (they keep their own slowdown, owner 2026-11-14): Floral Enchantment bushes, Farmer's Respite wither roots, Neapolitan beanstalk thorns, Upgrade Aquatic pickerelweed (kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js)
- 2026-11-14: Was WallSlideMixin until the pass-through phase 1 (2026-11-14) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/mixin/InsideBlocksMixin.java)
- 2026-11-15: Two more hooks in {@code Entity#move} ({@code m_6478_}, scratch fixes 2026-11-15): at HEAD an item or orb held in a web skips the whole move ({@link PassItems#heldMove}: only its web is checked), and the fast-fall reset clip ({@code Level#clip}, {@code m_45547_}) leaves out webs whose fall factor applies ({@link PassThrough#fallResetClip}); {@code require = 0} so another mod's redirect of the same call wins quietly (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/mixin/InsideBlocksMixin.java)
- 2026-11-15: developer switches (plan_passthrough.md 7.3, 2026-11-15) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-15: other blocks that slow you from inside, display only (owner, 2026-11-15) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/StuckInBlock.java)
- 2026-11-15: [leaf_piles] slowFromLayers -> [surface.passthrough.leaf_pile] minLayers (plan_passthrough.md 3.1, 2026-11-15), then the neighbor model and the layer tier (plan_post_scratch_1115b.md C1, D: surface/PassConfigMigration) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CreativeCompat.java)
- 2026-11-15: Channel {@code creativecompat:surface}, message 1 (format {@link PassValues#FORMAT}, 2026-11-15; message 0 was the first layout and is no longer registered, so an older client drops the new message and keeps its own values, and a newer reader of another format switches the system off on the client); a side without the channel is accepted (the client then uses its own values) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassSync.java)
- 2026-11-15: <p>Since pass-through phase 5 (2026-11-15) only untiered blocks are listed: cobwebs, barbed wire, berry bushes, propelplant, leaf piles and bamboo leaves moved to the tiers (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/StuckInBlock.java)
- 2026-11-15: Botania flowers and mushrooms (owner, 2026-11-15); floating flowers are solid, left out (kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js)
- 2026-11-15: <p>Was: neighbor counts of the current tick, per block position (plan_passthrough.md 7.2 fallback, scratch fixes 2026-11-15): a herd in a field or a crowd in a web block shares cells, so the second entity in a cell reads the count instead of doing the 8 or 26 block lookups again (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassCountCache.java)
- 2026-11-15: One-time config move (plan_passthrough.md 3.1): the old {@code [leaf_piles] slowFromLayers} (the Immersive Weathering leaf pile mixin, removed 2026-11-15) becomes {@code [surface.passthrough.leaf_pile] minLayers}, shared by IW leaf piles and Twigs bamboo leaves (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/LeafPileMigration.java)
- 2026-11-15: Gives every block state the pass-through tier slot ({@link PassTierSlot}, plan_passthrough.md 7.2 fallback, scratch fixes 2026-11-15) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/mixin/BlockStatePassMixin.java)
- 2026-11-15: <p>Why (E1, 2026-11-15): Forge's watcher is night-config 3.6.7's {@code FileWatcher}, which only acts on an {@code ENTRY_MODIFY} event whose count is 1 (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfigReload.java)
- 2026-11-15: razor wire: owner 2026-11-15 (kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js)
- 2026-11-15: One-time config move to the 2026-11-15 pass-through model (plan_post_scratch_1115b.md C1 and D), on the toml text before Forge loads the file (like {@link LeafPileMigration}, which runs first): <ul> (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassConfigMigration.java)
- 2026-11-15: salmonberry, cranberry: owner 2026-11-15 (kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js)
- 2026-11-15: The {@code Level#clip} in {@code Entity#move} ({@code mixin/InsideBlocksMixin}, scratch fixes 2026-11-15, SQ-PTH-03): moving a block or more in one tick with some fall distance, vanilla resets it when the path crosses a {@code #minecraft:fall_damage_resetting} block (cobweb, sweet berry bush, climbables) or water (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassThrough.java)
- 2026-11-15: Layer height blocks (plan_post_scratch_1115b.md D1, 2026-11-15): one rule by height for every stacked-layer block (kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js)
- 2026-11-15: HEAD of {@code Entity#move} for a stuck item or orb (scratch fixes 2026-11-15, SQ-PTH-28 PT04: the zero-length moves of 500 held items cost about 3 ms a tick in entity collision queries) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassItems.java)
- 2026-11-15: Superseded 2026-11-15 by the counts baked into the chunk ({@link PassCounts}, plan_post_scratch_1115b.md C2): movement no longer reads this table (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassCountCache.java)
- 2026-11-15: The toml tables carried over from creativeengineering-common.toml, in order. {@code [cats]} and {@code [giant_squid]} are new in this file and are not carried. {@code [campfire]} moved on to Creative Delight's file (creative_split.md 7.9 step 1), which carries it from here. {@code [leaf_piles]} has no spec since 2026-11-15: carried from an old file, {@code surface.LeafPileMigration} then moves its value to {@code [surface.passthrough.leaf_pile] minLayers} and drops it (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-15: owner ruling 2026-11-15: bushes never cancel fall damage (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassThrough.java)
- 2026-11-15: The block's tier scales the fall distance itself (fall below 1.0) and the block is not dense with {@code denseResetsFall} (that one resets anyway), or it is a bush (owner ruling 2026-11-15: no reset, sweet berry bush included): vanilla's fast-fall reset must not fire on it (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassThrough.java)
- 2026-11-16: No per-block overrides by default (leaf layers use the passthrough_layers_open tag, owner 2026-11-16) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassValues.java)
- 2026-11-16: golem farm cooldown and boat ice friction (plan_small_fixes_1116.md R2, R3; 2026-11-16) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/CompatConfig.java)
- 2026-11-16: Layer height blocks (owner, 2026-11-16): snow layers, every Immersive Weathering leaf pile (azalea flower pile included) and Twigs bamboo leaves (kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js)
- 2026-11-16: Layer blocks that never act whole (leaf piles, bamboo leaves; owner 2026-11-16) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassThrough.java)
- 2026-11-16: Leaf layers never act whole (owner, 2026-11-16): no solidBelowFull for them (kubejs/data/creativecompat/kubejs/tags/passthrough_tags.js)
- 2026-11-16: Layer height blocks (plan_post_scratch_1115b.md D, owner 2026-11-16): snow layers, leaf piles, bamboo leaves (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/surface/PassTier.java)
- 2026-11-17: Tempad was a Compat nested member until 2026-11-07, now its own jar (development/backportedTempad); the Vinery taiga grape bush entry of StuckInBlock was dropped (no entityInside in the port) (build.gradle, StuckInBlock)
- 2026-11-18: Weathered Cardboard Box renders its own model again: KubeJS generated a cube_all model at `block/weathered_cardboard_box` that outranked the jar's JSON (the whole sheet on every face). The model ships as `block/weathered_cardboard_box_wrapped` (Design and Decor's `cardboard_box/block.json` geometry) and `decor_blocks.js` sets the blockstate (`x: 90`, Design and Decor's facing-north box); the shadowed blockstate and item model left the jar (plan_bugfix_1117 A3, TODO `textures/merges #11`; CQ-CMP-09) (development/creativeCompat/src/main/resources/kubejs_startup/creativecompat/decor_blocks.js)

Lines moved out of code comments (2026-11-22, plan_rules_fixes.md section 17):

- 2026-11-21: How much taller the second pot is than the first (owner 2026-11-21: 2 px) (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/compat/DoublePot.java)
- 2026-11-23: Compat and Common stop naming the jars above them (plan_ready_now_1123.md 4, PR-CP-11, PR-CP-12,
  PR-CC-27, PR-CC-28): the four `[jei]` page switches became `[jei] pagesOff` (carried over once); VineShearing,
  StuckInBlock, CompoundEffectTooltip, JarMixing and the Sample Syringe world tab take their Delight and Brewing
  entries from registrations (section 2); the ancient corpse names moved to Compat's lang; Common's idle tick rule for
  treated-stick tomatoes and its `[effects]` carry-over from Brewing's file moved to those jars; Common's mixin members
  and the campfire rain accessor are `creativecommon$`, its potion log tag `[creativecommon potions]`.
- 2026-11-24: Weathered Cardboard Box moved back to Creative Engineering (ruling W16, `creative-compat-publish #8`):
  startup script, model, texture, axe tag and the Design n' Decor notice left this jar; its swap list no longer maps the
  box. Squid and whales (ruling W17, `#9`): `mobs/SquidsAndWhales`, `AmGiantSquidAvoidWhalesMixin` now cancels the
  giant squid's flee goal; `[giant_squid]` removed.
- 2026-11-24: wave 2 carve (section 1, TODO `creative-common-publish #17`, `raspberry-pie-publish #25`): melting, glass shards, sack sneak pick-up and Create: Gravity low gravity from Creative Common; Fleet-Footed fix and view setting from Raspberry Pie. Ruling P1 of `creative-common-publish #12` (Forge list entry in Common) is superseded: the entry ships in Compat.
- 2026-11-23: Item Trash Can screen (plan_ready_now_1123.md 8, R1, TODO `storage-and-item-loss #17`): right-click
  opens a 27-slot delete-on-close chest screen, sneak keeps the filter (`TrashCansItemCanUseMixin`, `TrashCanScreen`;
  section 1).

Lines moved out of code comments (2026-11-25, plan_rules_fixes.md section 17):

- 2026-11-25: Simulated (2026-11-25): from a 3-block drop a skimmer dips about 0.14 below the surface, a damped floater 0.52 (ItemPhysic's float: 2.8, then a 0.35 bob for good); a lavaproof item from 2 blocks onto lava 0.2 (development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/itemphysic/ItemSurfaceFloat.java)




## 6. License audit (2026-11-04, plan_cb_publish.md Step 2)

Audit of `creativecompat-1.0.0.jar` (23:34). Summary row in [creative_brewing.md](creative_brewing.md) 9.2. mods.toml
`GPL-3.0-only`, `creativecompat-LICENSE.txt` present, no NOTICE.

The 950 painting files (475 PNG + 475 JSON from `gen_immersive_paintings.py`; removed 2026-11-05, 6.2): every PNG is another mod's or vanilla's
art upscaled (474 exact after downscaling, one stretched). None is own art; each JSON names the artist.

| Part | Source license | Verdict |
|---|---|---|
| paintings `rebirth_paintings` (250) | Academic Free License 3.0 (GPL-incompatible per FSF) | fix (notice) or out of the jar |
| paintings `toomanypaintings` (65) | MIT | fix (notice) |
| paintings `darkpaintings` (30) | LGPL 2.1 | fix (notice + license text) |
| paintings `alexsmobs` (2), `cccbridge` (1, Apache-2.0), `create_things_and_misc` (1, AFL 3.0) | as named | fix (notice) |
| paintings `paintings_pack1` (49) | CC BY-NC 3.0 | remove |
| paintings `handcrafted` (28) | Terrarium License | remove |
| paintings `minecraft_style_paintings` (12) | none stated (ARR) | remove |
| paintings `supplementaries` (1) | ARR | remove |
| paintings `buzzier_bees`, `clayworks`, `neapolitan`, `upgrade_aquatic` (6) | Abnormals license (URL only, not read) | remove unless it allows |
| paintings `minecraft` (30) | Mojang | remove |
| elytra banner and bedspread textures (73) | derived from Botania, IE (Blu's), Alex's Mobs (LGPL), Buzzier Bees banner patterns | built 2026-11-06: built at load from the installed jars, none ship (6.3) |
| MineColonies banner textures (25) | MineColonies not in the pack; leftover output | removed 2026-11-06 (6.3) |
| `weathered_cardboard_box.png` + models | Design and Decor (MIT) recolor | moved to Creative Engineering with its notice 2026-11-24 |
| `moss_block_tinted.png` | Mojang `moss_block` greyscaled | low ([creative_brewing.md](creative_brewing.md) 9.3) |
| flower box models (3) | reference Beautify / Quark textures, none copied | OK |
| Java, 79 classes (45 mixins), scripts, lang, tags, loot | own | OK |
| `TrashSlotGuiHandlerMixin` `@Overwrite onScreenInit` (about 33 lines) | follows TrashSlot's ARR method | built 2026-11-06: four redirects and one inject, no overwrite (6.4) |
| `SupplementariesBreezyCompatMixin` `@Overwrite` (4 lines) | own formula | OK |

Fixes: TODO `licence/compat #1` (paintings), `#2` (banner textures, MineColonies leftovers), `#3` (cardboard notice,
moss, TrashSlot overwrite).

2026-11-05: `NOTICE-thirdparty.txt` added (in the jar as `creativecompat-NOTICE-thirdparty.txt`): credit and license for
every painting source and banner-pattern source, the Design and Decor MIT notice, and the full MIT, Apache 2.0, AFL 3.0,
LGPL 2.1 and LGPL 3 texts. Credit does not grant redistribution: the remove rows above stand (`licence/compat #1`, `#2`).


### 6.1 Painting options (2026-11-05, for the owner's pick; TODO `licence/compat #1`)

Immersive Paintings reads `data/<ns>/paintings/*.png` as **server data** and sends the images to clients, so whatever
route is picked runs where the datapacks load (the dedicated server, or the integrated server in single player). Every
source mod is installed on both sides ("both" in mod_sides.md), and each jar carries its own `textures/painting/` art, so
Compat can build the set in memory at load from the installed jars (the same idea as CD 40.1, as a data pack). The
dedicated server jar has no vanilla textures, so vanilla paintings can't be read there.

| Source | Paintings | License | Ship in a datapack | Build from the installed jar |
|---|---|---|---|---|
| rebirth_paintings | 250 | Academic Free License 3.0 | yes, with notice; keep out of the GPL jar (AFL is GPL-incompatible) | yes |
| toomanypaintings | 65 | MIT | yes, with notice | yes |
| darkpaintings | 30 | LGPL 2.1 | yes, with notice and license text | yes |
| alexsmobs | 2 | LGPL | yes, with notice | yes |
| cccbridge | 1 | Apache 2.0 | yes, with notice | yes |
| create_things_and_misc | 1 | Academic Free License 3.0 | yes, with notice (not in the GPL jar) | yes |
| paintings_pack1 | 49 | CC BY-NC 3.0 | only non-commercial with credit; CurseForge rewards make it doubtful | yes |
| handcrafted | 28 | Terrarium License | no | yes |
| minecraft_style_paintings | 12 | none stated | no | yes |
| supplementaries | 1 | ARR | no | yes |
| buzzier_bees 1, clayworks 1, neapolitan 3, upgrade_aquatic 1 | 6 | Abnormals license (not read) | no until read | yes |
| minecraft | 30 | Mojang | pack-folder datapack only (low, 9.3 of creative_brewing.md), never a published jar | single player only (no textures in the server jar) |

Totals: 349 can ship with notices; 96 can't ship (49 of them NC-doubtful); all 445 modded ones can be built from the
installed jars, which needs no notices and no license reading. Vanilla's 30: drop from the set, or keep in a pack-folder
datapack.

### 6.2 Owner pick (2026-11-05; TODO `licence/compat #1`)

Status: **built 2026-11-05, NOT installed** (details and tests in [immersive_paintings.md](immersive_paintings.md)).

- **Modded paintings: built from the installed jars.** No modded painting PNG ships in the Compat jar or the pack.
  At load, Compat scans each installed mod jar's `assets/<ns>/textures/painting/` for registered variants and serves
  them to Immersive Paintings as an in-memory data pack (`data/<ns>/paintings/<id>.png` + json), doing what
  `gen_immersive_paintings.py` does now: upscale to 32 px per block, sizes from the registry, authors from lang /
  DarkPaintings credits / mod name.
- **Extra sources by config.** A list in `creativecompat-common.toml` names more jars or zips to read painting art
  from: painting mods and other jars (for example a resource pack that retextures paintings, or a painting jar not
  installed as a mod). Same layout rule (`assets/<ns>/textures/painting/`); later entries win, as resource packs do.
- **Vanilla's 30: a pack-folder datapack.** Generated pack-side (the generator limited to the `minecraft`
  namespace), never inside a published jar. The dedicated server has no vanilla textures, so it can't be built there.
- Done with it: the 950 files left the Compat jar; `NOTICE-thirdparty.txt` lost the painting credits and the MIT
  (Too Many Paintings), Apache, AFL and LGPL 2.1 texts (only paintings needed them); scratch rows SQ-PA-01 to -04,
  CQ-PA-01, -02. A config-listed source can override art but can't add variants (those need the mod's registry entry).

### 6.3 Banner pattern textures built at load (2026-11-06; TODO `licence/compat #2`)

Status: **built 2026-11-06 13:17, NOT installed** (`creativecompat-1.0.0.jar` in build/libs). Owner pick 2026-11-05
(plan_cb_publish.md 13, N2).

- **What:** Bedspreads and Customizable Elytra draw banner patterns from their own bundled, re-placed copies; for
  patterns they lack, Compat used to ship 73 generated textures (Botania 15/13, IE 9/9, Alex's Mobs 0/1, Buzzier Bees
  1/1, bed/elytra; the elytra ones twice, full and `_low`) plus 25 MineColonies leftovers. All 98 left the jar.
- **Now:** `banners/BannerPatternArt` (pure Java) does what `gen_bedspreads_pattern_compat.py` and
  `gen_elytra_pattern_compat.py` did: first glyph of each `assets/<ns>/textures/entity/banner/<id>.png`, placed on each
  mod's canvas, Lanczos over premultiplied alpha with Pillow's fixed-point rounding. `banners/BannerPatternPack` serves
  the result as the hidden client resource pack `creativecompat_banner_patterns` (bottom of the stack, built once on the
  first resource load) from every installed mod jar (file name order, Minecraft last, first wins), only on the client
  and only with Bedspreads or Customizable Elytra installed. Paths stay `creativeengineering:textures/entity/...`, so
  `BannerPatternAtlasCompat` and the two mixins are unchanged. No config (nothing to choose; resource packs can still
  override any path). Log: `[banner_patterns] <n> Bedspreads and <m> Customizable Elytra pattern textures built`.
- **Offline check:** against `mods/` the builder reproduces all 73 old files pixel for pixel, and adds 4 for Neapolitan
  (`chimpanzee`, `mca_chimpanzee`; installed after the generators last ran): 27 bed and 25 elytra patterns.
- **Generators retired:** both scripts deleted from `tools/` and from `tools/generators.json`'s hand-run note.
- **Notice:** `NOTICE-thirdparty-various.txt` says no banner art ships and credits the pattern sources (Botania, IE, Alex's Mobs,
  Buzzier Bees and Neapolitan) and the layouts measured from Bedspreads and Customizable Elytra.
- Tests: CQ-BPT-01 to -03, SQ-BPT-01 (scratch_queue.md).

### 6.4 TrashSlot screen setup without an overwrite (2026-11-06; TODO `licence/compat #3`)

Status: **built 2026-11-06 13:17, NOT installed.** `TrashSlotGuiHandlerMixin` no longer overwrites `onScreenInit`
(which restated TrashSlot 12.1.0's all-rights-reserved method). TrashSlot's own body runs, with:

| Change | How |
|---|---|
| Settings from `TrashSlotCompat.settingsFor` | `@Redirect` of `TrashSlotSaveState.getSettings` |
| Creative inventory screen gets a slot | `@Redirect` of the second `event.getScreen()` (its only use is the `instanceof CreativeModeInventoryScreen` skip) to `null` |
| Survival inventory of a creative player gets a slot | `@Redirect` of the `Abilities.instabuild` read to `false` |
| Spectator: previous screen's slot cleared | `@Redirect` of `Player.isSpectator()`, clears when true |
| Server without TrashSlot (first screen): previous slot cleared | `@Inject` at the `sentMissingMessage` write |

Behavior is the same as the overwrite. The one path that differs in principle: TrashSlot builds the slot component only
when the settings are not `NONE`, the overwrite always did; `settingsFor` never returns `NONE`, so the outcome is equal.
The `onMouseClick`, `runKeyBindings` and `onScreenDrawn` redirects are unchanged. Tests: CQ-TSL-01, -02 (with the
[trashslot.md](trashslot.md) 7 list).
