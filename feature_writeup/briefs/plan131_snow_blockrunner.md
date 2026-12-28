<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Brief: plan 1.3.1 snow, movement and view rows (E1 to E4, E32 to E35)

> The snow rows (E1 to E3, E34) are in [plan_cold_sweat.md](../plan_cold_sweat.md) section 6 since 2026-12-04. Do not build the E1 and E34 fixes
> below: newer rulings replace them.

Investigation 2026-12-01 (session role `plan`, nothing built). Rows: [plan_1.3.1.md](../plan_1.3.1.md) section 2
(E1 to E4, E32 to E35), section 3.2 CQ-RPI-94, section 9 CP-3. Status lives in the rows; this brief holds cause,
fix and test plan only. Writeups: [snow_real_magic.md](../snow_real_magic.md), [blockrunner.md](../blockrunner.md),
[creative_compat.md](../creative_compat.md), [raspberry_pie.md](../raspberry_pie.md) 12.2.

All code named here is in Creative Compat (`development/creativeCompat/src/main/java/com/SaintAlfonzo/creativecompat/`,
shortened to `cc/`). Note: blockrunner.md 3.4 and 3.8 still link `SinkingRender`, `RunSpeed` and `WthitRunSpeed` under
`development/creativeEngineering/`; they live in `cc/surface/` now (fix the links at the doc pass).

## 1. Per row

### E1 `mod-integration #59`: 8 snow layers turn into a snow block

- **Current:** off by ruling R5 (owner, 2026-11-25, snow_real_magic.md 5b). `config/creativecompat-common.toml:967`
  `[surface.passthrough.layers] snowFullBecomesBlock = false` (configs_edited copy line 966); the jar default is
  `true` (`cc/CompatConfig.java:784-786`). The rule itself is built: `cc/surface/SnowLayers.java:266-279`
  (`fullToBlock`, `randomTick`), hooked at `cc/mixin/SnowLayerPassMixin.java:44` (placement RETURN) and `:57` (random
  tick). Snow! Real Magic 6.5.4 has no such option of its own (no `snowFullBecomesBlock` in the jar; the toml has none).
- **Premise:** the note reverses R5. Today 8 layers stay a walk-through layer (`snowFullEnterLayers = 4`).
- **Fix:** config only, no jar: set `snowFullBecomesBlock = true` in `config/creativecompat-common.toml` and the
  `configs_edited/root_config/config/` copy. Side effect (old D6): storms pile layers on the new snow block, so snow
  towers grow in thunder-snowstorms (`WorldTickHandler` places a layer on any top block `canSnowSurvive` allows). Pair
  with `config/snowrealmagic-common.toml` `snowAccumulationMaxLayers = 7` (and its configs_edited copy), decision D1.
  `snowFullEnterLayers` then only matters for SRM's snowy-plant blocks (`fullToBlock` converts only `minecraft:snow`).
- **Tests:** rewrite SRM-11 (storm cap: piles to 7, never a block); new SRM-33 (placing the 8th layer by hand, a
  falling-snow merge onto 7 layers and a random tick on an existing 8-layer stack each give a snow block; snowy
  plants keep their layers). Related: `tooling/scratch-1115-follow-ups #23` layer tests (SQ-PS15B-24 climb-out uses
  7 layers, unaffected).
- **Changelog:** yes, family Snow ("8 snow layers now turn into a snow block").
- **Class:** config.

### E2 `mod-integration #60`: no snow overlay on full snow blocks

- **Current:** `cc/compat/SnowRealMagicClient.java:74-86` `dripUnder` skips air, any `SnowLayerBlock` and blocks with
  the `snowy` property, but not `minecraft:snow_block` (or powder snow). A layer on a snow block draws SRM's
  `block/overlay` drip sides on the snow block (`plainSnow`, `:88-103`; snowy plants via `render`, `:58-65`).
- **Cause:** missing exclusion. E1 makes it common (every converted stack gets a layer on top in the next snowfall).
- **Fix:** in `dripUnder` also return false when `below.is(BlockTags.SNOW)` (snow, snow block, powder snow); recommended
  as a Compat block tag `creativecompat:no_snow_drip` holding `#minecraft:snow` so other snow-like blocks can join
  (decision D2). Build `:creativeCompat:`.
- **Tests:** new SRM-34 (client: a 1-layer snow on a snow block and on powder snow shows no drip sides; on stone it
  still does; SRM-25 unchanged). Also a `testing/user_checks.md` line (visual).
- **Changelog:** yes, Snow, past tense ("Snow layers no longer draw drip sides on snow blocks").
- **Class:** bug, client code.

### E3 `mod-integration #61`: snow layers on ice and packed ice

- **Current:** vanilla tag `#minecraft:snow_layer_cannot_survive_on` = barrier, ice, packed ice, SecurityCraft
  reinforced ice and reinforced packed ice (kubejs/exported/tags/block_tags.json, dump 2026-12-01). Vanilla
  `canSurvive` and SRM's `Hooks.canSnowSurvive` both read it, so placement, snowfall, storm piling and falling snow all
  refuse. Blue ice is already allowed (and its snow resists melting, `tooling/scratch-1115-follow-ups #20`).
- **Fix:** tag removal through the helper: add `block_dict.js` keys for ice, packed ice and the two SecurityCraft
  copies (Creative Common `_lib/`), then `global.tags.remove(event, 'minecraft:snow_layer_cannot_survive_on', [...])`
  in `kubejs/server_scripts/tags/blocktags.js`. Barrier stays. Dict edit needs a `:creativeCommon:` rebuild, install
  and restart.
- **Interactions:** natural snow now settles on frozen oceans, icebergs and ice roads in cold biomes; a snow layer on
  a boat road puts the boat on snow friction (`gameplay/blockrunner #12` boat ice speeds only apply on bare ice).
  Melting ice (season, light) leaves the layer unsupported, so it breaks or falls (`FallingLayers`). Decision D3.
- **Tests:** new SRM-35 (place layers on ice, packed ice, reinforced ice; snowfall at `randomTickSpeed` 100 settles on
  an ice patch; melting the ice under a layer removes the layer, no floating snow). Rerun `gameplay/blockrunner #12`
  boat check on a snow-free and a snowed road if D3 keeps natural snow.
- **Changelog:** yes, Snow ("Snow layers can be placed on ice and packed ice").
- **Class:** data (KubeJS tag) plus Common dict.

### E4 `creative-compat-publish #35` (with CP-3, CQ-RPI-94): Fleet-Footed fov 0.125 [0.25]

- **Current:** `config/creativecompat-common.toml:173` `[fleet_footed] fov = 0.25` (configs_edited line 172); jar
  default `cc/CompatConfig.java:310` 0.25; applied in `cc/mobs/FleetFootedFov.java:21-23`. Carry-over
  `cc/MovedKeys.java:66-88` copies Raspberry Pie's `[effects] fleetFootedFov` only when Compat's file has no
  `[fleet_footed]` yet; it copies the value verbatim. The pack's `config/solraspberrypie-client.toml` has no
  `fleetFootedFov` line now, so in this instance nothing carries.
- **Premise:** a player upgrading with an old Raspberry Pie client toml (0.25, the old default) and no Compat section
  would get 0.25 carried, undoing the halving. Decision D4.
- **Fix:** pack config and configs_edited copy to 0.125; jar default 0.125; in `carryFleetFooted` skip a value equal to
  the old default 0.25 (the new default applies) and log it. Build `:creativeCompat:`.
- **Tests:** CQ-RPI-94 has no writeup test (queue id only); new CMP-44 in creative_compat.md: Fleet-Footed sprint-jump
  widens the view by about an eighth of the vanilla amount; with a Raspberry Pie toml holding 0.25 and Compat's
  `[fleet_footed]` deleted, the log shows the skip line and the file gets 0.125; with 0.5 it carries 0.5. Closes
  CQ-RPI-94 / CP-3 by pointing them at CMP-44. User check line (view).
- **Changelog:** yes, family Alex's Mobs or Effects ("Fleet-Footed widens the view less (an eighth [a quarter] of
  vanilla)").
- **Class:** config plus small code.

### E32 `blockrunner #22`: lip between same-depth soft and sticky blocks (honey next to wool)

- **Current:** sinking is visual (`cc/surface/SinkingRender.java:156-184`): a full sinking block (wool) is drawn 2 px
  down; honey (collision top 15/16) and mud (14/16) sink for real and get only the rest drawn (`:181-183`), so eye
  and model heights match (BR-53, BR-54, CQ-SINK-02 seen good 2026-12-01). The collision still differs: wool's top is
  1.0, honey's 0.9375, mud's 0.875.
- **Cause (likely):** the "lip" is that real collision step (1 px honey to wool, 2 px mud to wool): vanilla step-up
  moves the hitbox and the block outline/ground contact show the seam even though the camera does not pop. Not
  confirmed in game; decision D5 settles what the owner saw before the build.
- **Fix (recommended):** for an entity whose feet are at or above the block's full top (EntityCollisionContext
  `isAbove`, the pattern of `SnowLayers.collision`), honey and mud in `#creativecompat:sinking` return a full-height
  top (honey keeps its 1/16 side inset so wall sliding still works); `SinkingRender.support` then treats them as full
  sinkers (2 px drawn). Honey jump and speed factors still read (feet block is air, so vanilla reads the block below).
  Soul sand is untiered and not in `#creativecompat:sinking`: unchanged. New mixin on `BlockBehaviour#getCollisionShape`
  for `HoneyBlock` and `MudBlock` (or one tag-driven `BlockStateBase` hook gated by a new
  `[surface.sinking] evenTops = true`). Build `:creativeCompat:`.
- **Tests:** new BR-95 (walk and sprint honey <-> wool <-> mud <-> slime: no step, F3 feet Y the same on all four;
  honey wall slide and honey jump unchanged; pigs on each sit at one height). Re-run BR-53, BR-54. Harness: none
  (collision needs the game).
- **Changelog:** yes, family Walk speed / BlockRunner, past tense.
- **Class:** bug, code (decision first).

### E33 `blockrunner #23`: unripe crops show their walk-through speed

- **Current:** growth rule by design: `crop` and `dense_crop` slow only from half grown (blockrunner.md 3.10 table).
  `cc/surface/PassThrough.java:285-292` `grown` fails, `cellAt` (`:300-304`, via `rule` `:313`) returns null, and
  `cc/surface/WthitRunSpeed.java:123` shows no line. BR-87 expects "wheat at age 2 (no line)".
- **Premise result:** the slowdown gap is intended; only the WTHIT line is missing. The row reads it as a WTHIT change.
- **Fix:** in `WthitRunSpeed` (around `:121-140`), when the block is in a non-inert tier but below its growth rule,
  show `Walk Through: 1.00×` with the note "(slows from half grown)" (new lang key in
  `assets/creativecompat/lang/en_us.json`); `hideNormal` does not hide it. Decision D6. Build `:creativeCompat:`.
- **Tests:** update BR-87 (age 2 wheat shows the note line); new BR-96 (unripe wheat, carrots, corn lower block at age
  3: line with the note; half grown: the slowed line). User check line (WTHIT).
- **Changelog:** yes, BlockRunner ("Unripe crops show their walk-through speed in WTHIT").
- **Class:** UI code.

### E34 `blockrunner #24`: one snow layer: walk speed and slowdown (premise)

- **Premise result: excluded on purpose, in two places.** `[surface.passthrough.layers] minLayers = 2`
  (`config/creativecompat-common.toml:914`, tier default `cc/surface/PassTier.java:43`, applied in `PassThrough.java:286-289`
  and `:331`) and `cc/surface/PassRule.java:77` (`layers < 2` returns 1.0). Documented as wanted in blockrunner.md
  3.10 ("1 layer 1.0"), 3.8 (1-2 layer snow shows the block below) and BR-91 ("1 snow layer stays unchanged"). But the
  owner's 2026-11-18 layer ruling (blockrunner.md 3.11: "no layer but leaves is exempt at one layer") already says
  snow should not be exempt; BR-91 and the code kept the older rule. The note now confirms the 2026-11-18 reading.
- **Fix:** split the rule by layer kind: snow (and any non-leaf walk-through layer) slows from 1 layer, leaf layers keep
  `minLayers = 2`. `PassRule.layerWalk` for closed layers: `1 - (1 - snowMaxSlow) * layers / h` (1 layer 0.925, 7 layers
  0.475, 8 layers 0.4 with `snowFullEnterLayers > 0`); if E1 is on, 8 layers are a block and h = 7 (1 layer about
  0.914, 7 layers 0.4). Rename or split the key (`snowMinLayers = 1`, `leafMinLayers = 2`). WTHIT then shows the
  Walk Through line on 1 layer. Decision D7 (the 1-layer value). Build `:creativeCompat:`.
- **Tests:** harness: extend `tools/passthrough_test/` (`PassThroughTest` or a new `PassLayers131Test`) for the new
  steps at h = 7 and h = 8. In game: update BR-91 (1 snow layer now slowed, leaf pile at 1 not); new BR-97 (1 snow
  layer: WTHIT "Walk Through" with "1 of 8 layers", a timed 20-block walk slower than on grass; leaf pile 1 layer
  unchanged); SRM-05 values change.
- **Changelog:** yes, BlockRunner or Snow ("One snow layer now slows walking").
- **Class:** premise (resolved: intended before, now changed) plus code.

### E35 `blockrunner #25`: surrounded cobweb horizontal speed

- **Current:** the walk value is a movement-speed attribute modifier (`PassThrough.java:755-768`, `setModifier`). In a
  surrounded web the entity hangs: `surroundedMotion` (`:745-753`, from `cc/mixin/LivingClimbMixin.java:27-29`) sets
  only the vertical speed and passes x and z through.
- **Cause:** a hanging entity is not on the ground, so vanilla moves it with `flyingSpeed` (0.02, sprint 0.026) and air
  drag 0.91, which ignore the speed attribute. Steady sideways speed is about 0.22 blocks per tick, full walking
  speed, against about 0.076 at the 0.35 dense value on the ground (5 or 6 neighbors with a floor). So the 0.35x
  sideways rule in blockrunner.md 3.10 never applies.
- **Fix:** while surrounded, scale the air input by the tier's `denseWalk`: a RETURN hook on
  `LivingEntity#getFrictionInfluencedSpeed` (`m_21330_`) that multiplies the result by `denseWalk` when
  `PassThrough` reports a surrounded cell and the entity is off the ground (gives about 0.078, matching the ground
  case). Pure math to `cc/surface/PassMath` (steady-speed helper) for the harness. Build `:creativeCompat:`.
- **Tests:** harness: steady speed in air with the factor equals the ground dense speed within 5 percent. In game: new
  BR-98 (3x3x3 web cube: walk across the center cell, F3 or a timed 3-block move matches the 5-neighbor edge cell;
  climb and sink speeds unchanged; spiders exempt). Re-run BR-75.
- **Changelog:** yes, BlockRunner, past tense ("Cobwebs on all sides slowed sideways movement less than intended").
- **Class:** bug, code.

### Related Testing rows (interactions only)

- `gameplay/blockrunner #12` (boat ice friction): E3 lets snow settle on ice roads; boats on a snowed road lose the ice
  speed. Covered by D3.
- `tooling/scratch-1115-follow-ups #23` (layers): E1 turns 8-layer stacks into blocks, E34 changes 1-layer speed;
  its open layer tests (SQ-PS15B-24, -25) use 7 layers and stay valid. The `snowFullEnterLayers` tests become
  SRM-plant only.
- `tooling/scratch-1115-follow-ups #20` (melting): E3 adds snow on ice and packed ice; only blue ice and permafrost
  shield snow from melting, so snow on plain ice melts normally. When the ice melts, the layer goes with it.
- `blockrunner #21` (fall damage in layers): untouched; E34 does not change fall damage.

## 2. Ordered build steps

1. **Config only (no build; restart after editing, the SRM toml is read at boot):**
   E1 `snowFullBecomesBlock = true` plus SRM `snowAccumulationMaxLayers = 7` (D1); E4 `fov = 0.125`. Both files and
   their `configs_edited/root_config/config/` copies.
2. **Creative Common (`:creativeCommon:build`, `installToMods`, restart):** E3 `block_dict.js` keys for ice, packed ice,
   SecurityCraft reinforced ice and reinforced packed ice. Then `kubejs/server_scripts/tags/blocktags.js` tag removal
   (pack file).
3. **Creative Compat (`:creativeCompat:build`, `installToMods`, restart), one jar for all:** E2 `dripUnder` plus tag;
   E4 jar default and carry-over skip; E34 layer split and formula (harness first); E35 surrounded air speed (harness
   first); E33 WTHIT note line plus lang; E32 even tops (after D5).
4. **Checks:** `python3 tools/check_all.py --fast --changed`; passthrough harness in `tools/passthrough_test/`.
5. **Docs at plan finish:** snow_real_magic.md (R5 reversed, SRM-11 rewrite, SRM-33 to -35), blockrunner.md (3.4,
   3.8, 3.10, 3.11, BR-87, BR-91 updates, BR-95 to -98, stale paths), creative_compat.md CMP-44, user_checks.md
   lines (E2, E4, E33, E34 WTHIT), one changelog bullet per family.

## 3. Decisions (recommended first)

| Id | Row | Question | Recommended | Alternatives |
|---|---|---|---|---|
| D1 | E1 | Storm piling once 8 layers become a block | SRM `snowAccumulationMaxLayers = 7`: storms never make blocks or towers; hand placing and falling snow still do | keep 8 and accept towers in long storms; storms off (`snowAccumulationDuringSnowstorm = false`) |
| D2 | E2 | Which blocks skip the drip sides | Compat tag `creativecompat:no_snow_drip` = `#minecraft:snow` (snow block, powder snow, snow) | hard-code `BlockTags.SNOW`; snow block only |
| D3 | E3 | Natural snow on ice too, or only placed layers | everywhere (tag removal: placement, snowfall, falling snow; boat roads in cold biomes get snowed over) | placed by players only (Compat mixin on the survive check, natural snowfall still refuses ice) |
| D4 | E4 | Carry-over of an old Raspberry Pie value | skip a carried 0.25 (old default), carry any other value verbatim | carry verbatim; halve any carried value |
| D5 | E32 | What the "lip" is, and the fix | the 1 to 2 px real collision step; full-height tops for honey and mud seen from above, 2 px drawn sink | lower full sinking blocks to 14/16 for real (reverses the 2026-09-26 visual-only ruling); smooth only the camera; leave as is |
| D6 | E33 | What the unripe crop line says | `Walk Through: 1.00×` with "(slows from half grown)" | the speed it will have when grown, grayed; slow unripe crops too (changes the growth rule) |
| D7 | E34 | One snow layer value | equal steps from 1 layer to `snowMaxSlow` (about 0.92 at 1 layer); leaf layers stay exempt at 1 | owner gives a 1-layer value; snow surface tier 0.75 at 1 layer |
