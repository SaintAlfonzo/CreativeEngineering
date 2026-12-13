<!-- SPDX-License-Identifier: GPL-3.0-only -->
# Cold Sweat and snow: open decisions

**Type:** decisions doc for [plan_cold_sweat.md](plan_cold_sweat.md). Only questions still waiting on the owner.

Answer by id in chat ("CS-34 rec") or after `Answer:`; "rec" takes the recommended option. An answered item becomes a
ruling in the plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and
fixes. Every recommendation is an agent proposal.

Status 2026-12-12 (later): CS-182 (body cue defaults, row `temperature #96`) is an agent default, built, unconfirmed. Status 2026-12-12: CS-176 (villager clothing pool rates) answered, a ruling in plan 11.4; CS-177 to CS-179, CS-181 answered 2026-12-12 (plan 11.4); CS-180 answered 2026-12-12 (fletcher's belt dropped, plan 11.4). No question open. Status 2026-12-11: CS-122 to CS-128 are build defaults of phase R1 and CS-129 to CS-137 of phase R2, CS-138 to CS-142 of phase R3, CS-143 of R4, CS-144 to CS-146, CS-147 to CS-148 and CS-149 to CS-150 of R5, CS-151 to CS-155 of R6, CS-156 to CS-158 of R7, CS-159 of R8, CS-160 of the loot update, CS-161 to CS-162 of `mod-integration #163` (plan section 12), CS-163 to CS-170 of the r1211w2b fix pass (owner questions from scratch results, and three fix defaults). Status 2026-12-10 (second round): the GUI notes, CS-67 to CS-103 and CS-118, CS-119 were answered and are rulings in
plan section 11. Open: CS-121 (waits on a render the owner asked for). CS-120 answered 2026-12-11 (plan 11.4).

Earlier: CS-34 to CS-66, CS-83, CS-104 to CS-117 are rulings in plan sections 9 and 10.

CS-121. **Mob armor drop renders (plan 11.4).** Render each standard pillager type, the evoker, the illusioner and the
witch beside the armor pieces it may drop (leather dyed its cloth color, robe pieces), for the owner to review the
slots and colors. The render is client check CSW-98 in testing/user_checks.md (row `temperature #80` built with the CS-150
defaults, 2026-12-11).
- Answer: after the render. Owner 2026-12-11: wants the picture (CSW-98); built as a PNG sheet (no game capture): [sheet.png](cold_sweat/cs121/sheet.png), from tools/cs121_mob_render.py. Owner 2026-12-11: slots and colors on the right track; follow-ups are rows temperature #93 to #96.

CS-122. **Which biomes CS-104 tags temperate (agent default 2026-12-11, built, unconfirmed).** Built as: the 24
untagged overworld land biomes (plains, sunflower plains, forest, flower, dark and birch forests, meadow and 17
Terralith ones, base temperature 0.4 to 0.8) are listed in `season_types.json` under temperate; the three cave biomes
stay untagged (caves set their own temperature). Rows `temperature #39`, `#60`; per-biome result in
[weather_by_biome.md](weather_by_biome.md).
- a: as built (rec)
- b: a code rule instead: every untagged land biome takes temperate or tropical from its base temperature
- Answer:

CS-123. **Cold Sweat's own sleep check (agent default 2026-12-11, built, unconfirmed).** Cold Sweat's "Check Sleeping
Conditions" (world.toml `[Misc]`) is turned off: it read Cold Sweat's world value and refused sleep at chilly; the
pack's check (no sleep at hot, burning, cold, freezing body) stays the only one. Row `temperature #42`.
- a: as built (rec)
- Answer:

CS-124. **Cold equipment warm piece (agent default 2026-12-11, built, unconfirmed).** The loot table's warm piece came
from `#minecraft:freeze_immune_wearables` expanded at weight 3 per item (41 items: Pneumatic armor, the ice pendant,
horse armor and the Create backtank among them), which swamped leather boots (12 of 200 rolls). Now a fixed list, one
piece a roll: leather boots 8, the other leather pieces 2 each, Cold Sweat goat fur, Wardrobe snowy and taiga and
Immersive Armors robe pieces 1 each, Alex's Mobs frontier cap 1 (boots in about 2 rolls of 5). Row `corpses #11`.
- a: as built (rec)
- b: a curated item tag instead, so other packs' warm wear joins by tag
- Answer:

CS-125. **Cold sources never warm (agent default 2026-12-11, built, unconfirmed).** A block source under comfortable
(packed ice and powder snow 17.5, ice 25) pulled a colder place up toward its value, so a bare player on frozen peaks
stalled at cold. Now a source under comfortable only cools; heat sources and soul fire are unchanged. Row
`temperature #47`.
- a: as built (rec)
- Answer:

CS-126. **Deep snow slowdown stacks frost (agent reading 2026-12-11).** In piles of 8 layers and more a bare player
also freezes (SN-7), and vanilla's frozen slowdown (down to half) stacks on the pile's walk value: 8 layers 0.41x and
16 layers 0.31x of ground walking once fully frozen (the BR-99 test now expects that). The second stacked slowdown,
BlockRunner's Snow tier read from the lower cell of a 16-layer pile, is removed. Row `blockrunner #33`.
- a: as built (rec)
- b: the frozen slowdown does not apply in snow piles (the walk table holds as written)
- Answer:

CS-127. **Thunder in winter (agent default 2026-12-11, built, unconfirmed).** Serene Seasons ends every thunder storm
in winter (`change_weather_frequency`, on in the pack), so storm snow piling (SN-H10) and falling snow (R13) never ran
in winter; run r1206cs5 SRM-26 and SRM-36 saw rain-height piles only. Built: a new `[snow] winterThunder` (default true)
keeps winter thunder; Serene Seasons' other weather changes stay. Row `mod-integration #128`.
- a: as built (rec)
- b: no thunder in winter (storm snow only in the other seasons, in always-cold biomes)
- Answer:

CS-128. **Snowfield rate and shallow plains piles (agent reading 2026-12-11, nothing changed).** Run r1206cs6 CWG-12:
0.66 to 0.69 of snowy plains, grove, slopes and jagged peaks chunks hold drift snow, 0.10 in snowy taiga; 146 of 162
snowy-plains shapes peak under 8 layers, so they carry no debug glass (a snowfield is FLAT: it rises at most a block,
so a center under 8 layers never makes a full cell). Reading: these are the 6.6.2 snowfields (center 4 to 16 layers,
1 per 8 chunks, 16 to 32 wide, so one spans several chunks and the chunk share is not the rate). Kept as built. Row
`biomes #23`.
- a: as built (rec)
- b: rarer snowfields (say 1 in 16 chunks)
- c: deeper snowfields (center 8 to 16 layers, so each shows full cells)
- Answer:

CS-129. **Armor family readings (agent defaults 2026-12-11, built, unconfirmed).** Where the families table
([cold_sweat_clothing_families.md](cold_sweat_clothing_families.md) section 3) leaves a gap: fewer than 4 dragon pieces
act as epic per piece (only the full set is immune); warm-weather clothes ("cools in any place, more the hotter") cool
the full 1.5 levels at or above comfortable's middle and half of that below it; metal's "x0.35 on radiant heat from lava
and fire" scales the warming of every heat source block (furnaces, campfires, lava) by 1 - share x 0.65, cold sources
untouched; ranges are read on the surroundings before armor, families apply in table order. Rows `temperature #54`,
`#70`.
- a: as built (rec)
- b: partial dragon pieces do nothing; warm clothes cool 1.5 everywhere; metal scales only fire and lava blocks
- Answer:

CS-130. **Drift speed in fire, lava and powder snow (agent defaults 2026-12-11, built, unconfirmed).** Row
`temperature #59` asked for burning "very fast" in fire, "extremely fast" in lava and freezing "fast but slower than
fire": the drift speed is x6 on fire, x12 in lava, x3 in powder snow (in place of the x1.5 snow or fluid factor), on top
of the CS-52 factors; `[temperature.body] fireFactor`, `lavaFactor`, `powderFactor`. The cool clothing piece factor is
gone: every armor piece slows 10%, a leather or fur piece 15% (CS-52). Rows `temperature #67`, `#59`.
- a: as built (rec)
- b: other factors (say fire x4, lava x8, powder snow x2)
- Answer:

CS-131. **Armor not named in the families table (agent defaults 2026-12-11, built, unconfirmed).** Witch Mobility's
witch suit is diamond and its four witch hats are hats; Old Guns' horseman's pot helm is metal and musketeer hat a hat;
Quark's forgotten hat and backpack are hats (no effect); Create D&D miner visor and jetpack, the beam reactor helmet
and the iron, chainmail and gold backtanks are metal; Vinery's apron, leggings and boots are chilly-weather clothes;
Wardrobe's fox hat is cold-weather clothing; Simple Hats' summer hat joins the sun hats with the sombrero and straw
hat. Power Grid's portable battery (no item dict key) stays untagged and shows in the start-up warning. Row
`temperature #54`.
- a: as built (rec)
- b: a different family for some of them (name them)
- Answer:

CS-132. **Dragon-scale pieces and partial sets (agent default 2026-12-11, built, unconfirmed).** A piece insulated with
dragon scales counts as a dragon piece: four dragon pieces (armor or scales, mixed) keep the body at comfortable's
middle; fewer pull toward the middle like a partial dragon set (epic levels times their share). Row `temperature #55`.
- a: as built (rec)
- b: one dragon-scale piece makes the wearer fully immune
- Answer:

CS-133. **Where the insulation kinds live (agent default 2026-12-11, built, unconfirmed).** The kinds table (side, set
bonus, insulator items or tags, the armor made of the kind, the unsew return) is one config list,
`[temperature.clothing] insulationKinds` in creativeelements-common.toml, not item tags; Cold Sweat's own insulators and
insulating armor lists are emptied (its curios still count, as points). Armor sewn under Cold Sweat's old system keeps
its old data but gives nothing now. Only armor items (not elytra, curios or blocks) can be insulated; a sewn piece's
tooltip names what it was sewn with. Rows `temperature #55`, `#56`.
- a: as built (rec)
- b: item tags per kind through the tag helper
- Answer:

CS-134. **Sewing table flow details (agent default 2026-12-11, built, unconfirmed).** The pack's menu replaces Cold
Sweat's on its sewing table block (same background texture, same slot places). Sewing takes 2 (chestplate 4) from the
insulator stack; an insulated piece put into the empty result slot shows its parts on the left, taking either part
splits it, taking the piece back cancels; shift-click works the same way. Sneak-clicking with an item in hand places
blocks as usual. Row `temperature #56`.
- a: as built (rec)
- b: change a detail (name it)
- Answer:

CS-135. **Tooltip forms the families doc left open (agent default 2026-12-11, built, unconfirmed).** Section 5 gives
four exact forms; the rest were filled in: cool clothing, metal and diamond read `[-x body temp while warmer than y]`,
warm clothing and cold insulation the mirror `[+x body temp while colder than y]`; slime `[+x to +y body temp, more the
warmer it is, up to y]`; wooden `[x toward y when colder than a or warmer than b]`; prismarine `[25% less effect from
water and rain]` per piece; a Felsic piece adds `[full set: body never colder than y]`; insulator items say "Sewn into
armor, per piece: [...]" and food "When eaten: [...]" (Spicy: its offset and that heat slows nothing, until row
`temperature #71`). Degrees are a piece's 25% share in the player's display unit, rounded to 0.1. Untagged armor shows
no line. Simple style uses raises, lowers, keeps comfortable, immune and no effect. Row `temperature #57`.
- a: as built (rec)
- b: change a form (name it)
- Answer:

CS-136. **Level effect swap details (agent default 2026-12-11, built, unconfirmed).** The body still drifts once a
second; a level change swaps the effect when 5 s passed since the last swap, otherwise the first evaluation after the
cooldown applies the level wanted then (one queued evaluation). Join, respawn, gamemode switch and `/reload` evaluate
at once, past the cooldown; death drops the state and the respawn evaluates fresh. The safety check (every minute)
puts back an effect that `/effect clear` or another mod took off. `/effect give` of a level sets the body so the felt
value (food and acclimation in) sits in that level's middle, and a timed effect given that way becomes the permanent
one. Both times are config (`[temperature.effects] swapCooldown`, `safetyCheck`). Row `temperature #52`.
- a: as built (rec)
- b: the cooldown also holds the event evaluations
- Answer:

CS-137. **Inventory widget hover causes (agent default 2026-12-11, built, unconfirmed).** The level effects no longer
show in the vanilla effect lists (inventory and top-right HUD). The widget hover adds "Affected by:" with armor (a
worn piece in a family with an effect), insulation, Warmed, Chilled, Spicy, Warmth, Frigidness, acclimation, and "heat
or cold nearby" when the target differs from the surroundings with no armor or insulation worn. Wetness and exact
shares stay with the Thermometer lines. Row `temperature #53`.
- a: as built (rec)
- b: list each family and source by name
- Answer:

CS-138. **Snow line region and season blend numbers (agent default 2026-12-11, built, unconfirmed).** CS-48 region: the
"first height snow line" is the lowest y where the coldest season plus height is cold (temperate y128; cold already
snows at y64, so its region is y48 to y64 with no offset); the region reads the average height offset over it
(temperate about -3); the "snow season" is the sub-seasons at the climate's coldest value (temperate winter, cold Late
Autumn to Early Spring), where the region is capped at 25 (cold's top edge, which snows). Region snow uses the time of
day, so edge sub-seasons snow at night only near the change. CS-49 blend: 3 days centered on each change, nights 1 day
ahead; temperate and cold only (tropical and dry keep steps). Fluctuation: off, plus or minus 2 over 5 days. All in
`[temperature.season]`. Rows `temperature #65`, `#66`.
- a: as built (rec)
- b: other numbers (name them)
- Answer:

CS-139. **Machine heat values (agent default 2026-12-11, built, unconfirmed).** CS-68 machines (11.9): Immersive
Engineering coke oven 75, blast furnace and alloy smelter 82.5 (block rules, while `active`), advanced blast furnace
82.5 and arc furnace 90 (`[temperature.sources] machineHeat`, master block entity only, while running); PneumaticCraft
heat blocks by their own temperature once 10 K off ambient (`pneumaticMinDelta`), the side furthest from ambient
counting; lit cooking blocks at 75: Creative Delight and Handcrafted ovens, Ender's Delight endstone stove, Quark and
SecurityCraft keypad furnaces and smokers (keypad blast furnace 82.5), Engineer's Decor lab and electrical furnaces.
Kegs are not heat sources (a keg over heat is warmed, it does not give heat). Row `temperature #91`.
- a: as built (rec)
- b: other values or blocks (name them)
- Answer:

CS-140. **Soul fire overlay and damage (agent default 2026-12-11, built, unconfirmed).** The overlay is vanilla's
`soul_fire_1` sprite drawn like the fire overlay and 0.3 screen lower (a draw offset standing in for LowOnFire's
lowered texture; a lowered soul fire texture is owner art, EX-3). Damage is vanilla's hot floor (2 per hit in the
block, fire type: Fire Resistance and Heat Immunity stop it). Row `temperature #73`.
- a: as built (rec)
- b: a lowered soul fire texture from the owner's tools, offset removed
- Answer:

CS-141. **Supercooled water details (agent default 2026-12-11, built, unconfirmed).** Supercooled = a filled waterskin
whose water is below 0 C (25 on the scale). "Frost" is Frostbitten Backport's Freezing effect (10 s), not given and
taken off while the body is warm or above. The fridge is Cooking for Blockheads': opening it stamps the skins inside,
and a skin stamped 5 minutes (6000 ticks) before a later opening is cooled to 17.5 (about -6 C); a skin carried in a
player's inventory loses its stamp. Drinking and pouring both soak with freezing water (5). Row `temperature #88`.
- a: as built (rec)
- b: a ticking fridge check (cools without reopening), other numbers
- Answer:

CS-142. **Keg and Vinery heat reads (agent default 2026-12-11, built, unconfirmed).** A fermenting keg keeps both its
step (which recipes it accepts) and its speed from the last read, not only the speed; WTHIT's heat line stays live.
A keg that is not fermenting follows the heat every 4 s as before. Vinery's cold and warm spots now come from the pack
heat scale (keg steps 1 and 2 cold, 4 and 5 warm) when Creative Elements is present; storage blocks check their
bottles every 5 s and a bottle re-reads its spot on the first check of a new aging day. The "takes time" line is on
the keg item and on the wine storage blocks' tooltips. Row `temperature #75`.
- a: as built (rec)
- b: the step stays live (a keg can stop a recipe between reads); the line also on the wine bottles
- Answer:

CS-143. **HUD and Thermometer widget details (agent default 2026-12-11, built, unconfirmed).** The HUD icons draw at
16 px (the art stays 24 px, scaled), the body icon centered on the hearts row in the 20 px gap, the surroundings icon
17 px above it; the hudOffsetX/Y options still move both. Cold Sweat's heat vignette starts at hot (Cold Sweat value
40) and its heat fog at burning (70). The widget is the pack's own drawing of Cold Sweat's world_temp_gauge.png in
Cold Sweat's place (Cold Sweat's own gauge stays off), a whole number without a unit sign in Cold Sweat's readout
colors, on/off with the client option thermometerGauge; it reads the surroundings value. The pack ships
creativeelements-client.toml with only gaugeUnit = FAHRENHEIT (the rest fills in at defaults). Rows
`temperature #68`, `#69`.
- a: as built (rec)
- b: other sizes, vignette and fog thresholds, a unit sign on the number
- Answer:

CS-144. **Mob level effects and the frozen kind (agent default 2026-12-11, built, unconfirmed).** Animals, water mobs,
villagers and raiders, skeletons, zombies, generic mobs, frozen mobs and creepers get the player's level effect (its
slowness, speed trade-off, attack speed and damage, low jump, slow bow, no sprint, damage reduction) at the levels
they are outside their range; the fire, heat, flesh, slime, magma cube and bug tables of 2.8 stay as written. Frost or
heat damage at freezing and burning (1 heart every 10 s) for all of those but pets, large animals and water mobs (none
took damage before). Frozen mobs (stray, snow golem, Frostbitten) read on a temperate range so the mapping is exactly
CS-74. Water mobs in water read comfortable unless the water is heated. The 28 "no natural spawns" mobs keep
temperate; the audit with suggested ranges is
[no_spawn_mob_audit.csv](cold_sweat/no_spawn_mob_audit.csv). Rows `temperature #76`, `#78`.
- a: as built (rec)
- b: apply the audit's suggested ranges (leafcutter ant, chimpanzee, plantain spider, flare warm; badloon, bloviator,
  great thrasher cold)
- c: large animals and water mobs also take damage at freezing and burning
- Answer:

CS-145. **Mob clothing and acclimation (agent default 2026-12-11, built, unconfirmed).** Caps: animals and water mobs
45, villagers and traders 30, raiders and witches 30. Villagers and traders in dry, arid and permanent-summer biomes
get Wardrobe desert clothes, in tropical biomes savanna clothes, with the same slot rolls as the cold leather (boots
90%, then chestplate, leggings or both; no helmet); each cooling piece (clothing_warm family or sun hat) counts 7.5
points on the hot side, as leather does on the cold side. Raider gear waits for `temperature #80`. Row
`temperature #79`.
- a: as built (rec)
- b: other biomes or slot rolls for the hot clothes; the desert helmet too
- Answer:

CS-146. **Mob reading interval and conversions (agent default 2026-12-11, built, unconfirmed).** "Near extreme
temperatures" reads as: a heat or cold source changed the cell's reading by 1 point or more, the mob is in heated
water, stands in or on snow, is 2 or more levels outside its range, or is being hurt, turning or splitting; then every
3 s (intervalNear 60), else every 15 s (intervalCalm 300). The chunk itself is not scanned for lava, fire or snow.
Conversions count time at the level: 1 minute cold or hot, 10 s freezing or burning (mixed time adds up), reset when
the mob leaves that side; the random 5% a minute is gone. A hot skeleton turns into `frostbittenbackport:parched`
(config parchedId), skipped until that entity exists (`creative-split #7`). Rows `temperature #82`, `#83`.
- a: as built (rec)
- b: scan the chunk's sections for lava, fire and snow instead (costlier)
- Answer:

CS-147. **Witch hat materials (agent default 2026-12-11, built, unconfirmed).** The ruling gives defense, magic cut and
enchantability only. Durability: apprentice 55 (a leather helmet's), master 165 (an iron helmet's); repair: apprentice
with leather, master hats with their own addition (gold ingot, amethyst shard, diamond); toughness and knockback
resistance 0; equip sound leather. The magic cut applies to every `isMagic` hit (potions, evoker fangs, Poison and
Wither ticks) on the wearer, mobs included. Witch Mobility's broom bonuses are dropped. Row `temperature #81`.
- a: as built (rec)
- b: other durability or repair items (name them)
- Answer:

CS-148. **Witch hat drops and chest odds (agent default 2026-12-11, built, unconfirmed).** "Semi-commonly": a witch
drops the apprentice hat at 8% (+2% per Looting level); "rarely": each master hat 1% (+0.5% per level). Chests:
YUNG's witch hut chest and Villages & Pillages' witch village attic and personal chests, apprentice 2% of a roll, each
master hat 0.5% (`kubejs/data/creativeelements/kubejs/witch_hats.js`). No crafting recipe (Witch Mobility's left with
the mod); old worlds' Witch Mobility hats load as the new ones (`swaps/witch_hats.json`). Row `temperature #81`.
- a: as built (rec)
- b: other odds or tables (name them)
- Answer:

CS-149. **Pack icicle weapon numbers (agent default 2026-12-11, built, unconfirmed).** The ruling gives +2.5 attack
damage and 8 durability; attack speed is -2.0 (the Sharp Icicle's, knife-like; 3.5 damage at speed 2). A used-up icicle
breaks one off the stack (damage is per stack, so a damaged stack does not merge with fresh icicles). "40% of
Frostbitten": the ice ball roll (25%) comes first, so Frostbitten Backport's `icicleChance` is 0.5333 in the pack
(0.75 x 0.5333 = 40% of all). Frostbitten Backport alone keeps its Sharp Icicle (new key `icicleItem`); the pack points
it at Immersive Weathering's icicle and merges Sharp Icicle stacks into it. Strays: only those passing a natural spawn
check roll (5%). Row `temperature #85`.
- a: as built (rec)
- b: other speed or chance (name them)
- Answer:

CS-150. **Pillager and witch cold gear (agent default 2026-12-11, built, unconfirmed).** Only in cold climates (the same
test as villagers' leather); every cloth slot is worn (no rolls), each drops at the vanilla 8.5%. Slots and dye colors
are the median of the vanilla texture region: pillager boots #4F2B19, chestplate #391E1E, leggings #1E2A2A; vindicator
chestplate #3B3734, leggings #255557 (no boots: its legs are trousers to the ground); evoker and illusioner Immersive
Armors robe chestplate and leggings (undyed); witch boots, chestplate, leggings #30174D (its robe). "Standard pillager
types" read as vanilla pillager and vindicator; modded illagers get nothing. Hot biomes give raiders nothing new.
Illager and witch models have no armor layer, so none of it is drawn. Renders for the owner: CS-121 (now client check
CSW-98). Row `temperature #80`.
- a: as built (rec)
- b: other slots, colors or biomes (name them)
- Answer:

CS-151. **Freezing on water random ticks (agent default 2026-12-11, built, unconfirmed).** Water sources random tick
(flowing water does not); each tick checks by 25% (one block about every 4.6 min at randomTickSpeed 3, the old ice-face
spread was about 27 min a neighbor). "Sky access" = the water is its column's top motion-blocking block, so leaves and
glass count as a roof; water under deeper water never freezes. No gap between freezing and thawing (the ruling's
"melts above"; the steady temperature has no day or night swing). Thawing stays on ice touching a water source, in
places whose coldest season could freeze (player ice elsewhere untouched); oceans stay vanilla's with the slow warm
patches; waterlogged blocks never freeze. Config keys `freezeAt`, `thawAt`, `minGap`, `seedOneIn`, `seedDepth` replaced
by `openAt` (25) and `coveredAt` (10). Row `temperature #84`.
- a: as built (rec)
- b: other rate, or freeze oceans and waterlogged blocks too (name them)
- Answer:

CS-152. **Thick icicle base (agent default 2026-12-11, built, unconfirmed).** "1/3 of thick columns" uses the thin
icicle's rule with share 1/3: only columns of 4 and longer (the thin baseMinLength), picked by the first segment's
seed (`[icicles] thickBaseMinLength` 4, `thickBaseShare` 0.3333 in creativecompat). The art is Frostbitten Backport's
26.4 collar (its `icicle_side` and `icicle_top` textures, referenced, not copied) around Immersive Weathering's thick
cross; a standing column shows it turned over (`x` 180) like the thin one. No new texture. Row `temperature #87`.
- a: as built (rec)
- b: other length or share, or own collar art (name it)
- Answer:

CS-153. **Crevasse air gap and thin ice that holds water (agent default 2026-12-11, built, unconfirmed).** The air gap is
drawn once per crevasse (uniform 0 to 3) and the water is one flat level under the lowest lid, so neighboring columns
never spill into each other; the gap shrinks so the highest lid has at most 3 blocks of air (lids more than 3 apart:
gap 0 under the lowest, more air under the highest). The non-leak mixin stops water spreading out of any Immersive
Weathering thin ice block anywhere (sideways too), not only crevasse lids; broken thin ice still turns to water. Brittle
ice was already removed in the pack (`removed_items.js`). Row `biomes #26`.
- a: as built (rec)
- b: per-column gaps, or only downward spills stopped (name it)
- Answer:

CS-154. **Ice cave bands as a feature (agent default 2026-12-11, built, unconfirmed).** 26.4's band rule (calcite and
packed ice by a 3D gradient noise) is a surface rule there; 1.19.2's surface rules have no 3D noise condition and their
context is not public, so Frostbitten Backport places the same bands with a first-step feature of the ice caves biome
(`frostbittenbackport:ice_cave_bands`): stone and deepslate in ice caves cells turn calcite or packed ice by 26.4's
thresholds and noise (`ice_cave_gradient`, first octave -4, amplitudes 1, 0, 1, which equals 26.4's base amplitude
1.18). It runs after carving, so cave walls are banded the same; ore veins of the noise step keep their blocks. Row
`creative-split #8`.
- a: as built (rec)
- b: a surface rule through an access transformer and a mixin into the overworld's noise settings
- Answer:

CS-155. **Ice caves placed by extending the overworld's multi-noise source (agent default 2026-12-11, built,
unconfirmed).** "Own biome source" (CS-93) is built as a runtime extension, not a new saved biome source type: before
the levels load, with `[iceCaves] generate` on, the overworld's multi-noise source answers from its own biome points
plus 26.4's ice caves point (nearest point wins, as in 26.4), and the biome joins its possible biomes. The world's
saved settings keep the plain source, so a world made with it on still loads without the jar (chunks already made keep
the biome id). A non-multi-noise overworld (flat, single biome, another mod's source) gets no ice caves; a source that
already lists `frostbittenbackport:ice_caves` is left alone. Jar default on (26.4), pack config off. Row
`creative-split #8`.
- a: as built (rec)
- b: a saved biome source type (`frostbittenbackport:ice_caves` wrapping the overworld's) through a world preset
- Answer:

CS-156. **Drift fixes read from CS-112, CS-97 to CS-99 (agent reading 2026-12-11, built, unconfirmed).** Each shape
of a biome group rolls on its own (forests: patch 1 in 12 and ball 1 in 20; mountains: ball 1 in 8 and mound 1 in 20),
so a chunk may get two drifts and they merge (a later drift never lowers snow an earlier one wrote). "At most a
1-block rise" caps every column's snow surface at 1 block over its own ground, buried balls' filled hollows included;
the mound keeps its planned 1 or 2 block rise. "Layer counts vary like generated snow" is read as a random change of
the top by up to 1 layer (rim) or 2 layers (columns of 8 layers or more), then the wall cap again. Ice that can be
carved: `minecraft:ice`, `packed_ice`, `blue_ice` (not frosted ice), only when no fluid is under it. A plant column
(Snow! Real Magic snowy plant) keeps at most 3 layers and nothing above. The CWG-12 rate in run r1206cs counted 3+
layer piles that were mostly natural accumulated snow, so no rate constant changed. Rows `biomes #25`, `#27`.
- a: as built (rec)
- b: other jitter amplitude, or the mound also capped at 1 block
- Answer:

CS-157. **D&D freezing: layer -> snow block at 1 in 8 (agent default 2026-12-11, built, owner to confirm).** CS-44 asks
for 8 snowballs -> 1 snow block. A Create fan recipe takes one item at a time, and D&D's own snowball -> layer
freezing recipe uses the snowball (one input, one recipe), so the block comes from the layer: each snow layer frozen
gives a snow block 1 time in 8 and is used up otherwise (a layer and a snowball are worth the same, SN-15). Helper
`global.NCH.ddFreezing` (Creative Common), recipe in Creative Elements' `snow_recipes.js`. Row `mod-integration #165`.
- a: as built (rec)
- b: snowball -> snow block at 1 in 8, dropping D&D's snowball -> layer
- Answer:

CS-158. **Frozen corpse kit amounts (agent reading of CS-101, 2026-12-11, built, unconfirmed).** Food: 1 to 3 of one
poor vanilla food (bread 3 in 8, potato 2 in 8, beetroot, dried kelp, apple 1 in 8 each). Torches 2 to 6. Tools: 1 to 5
distinct kinds (pickaxe, axe, shovel, sword, hoe), each more tool half as likely (1: 52 percent, 5: 3 percent), each
wood, stone or copper as likely, 10 to 90 percent worn. Wood: the first of dark_oak, mangrove, jungle, acacia, birch,
cherry, spruce, oak named in the biome id, else spruce; 2 to 6 logs and 1 to 3 saplings. One waterskin at about -6 C
(the fridge's supercooled water). Offhand: shield 70 percent (copper, iron 15 percent of those), torches 15, food 15;
a tool in the main hand half the time. Constants in Creative Worldgen `FrozenCorpse`, no config keys. The cold
equipment table in cold villages, ruins and loot structures is built with `loot-tables #6` (CS-101 "with CS-111's later
loot update"). Row `corpses #13`.
- a: as built (rec)
- b: other amounts, or config keys for them
- Answer:

CS-159. **Rare Ice hooks read as an audit (agent reading of CS-36, 2026-12-11, unconfirmed).** Every hook into Rare
Ice already loads only with it: melting (Elements' `RareIceLightMeltMixin` and Compat's `RareIceNoInsertMixin` through
the mixin plugins' `rare_ice` rows; `melting_tags.js` behind `global.has`), loot (Creative Loot's `loot_config.json`
and `loot_index.json` key `rare-ice:chests/rare_ice` by id, inert without the jar), worldgen (Rare Ice's own biome
modifier; the pack's ice features place and carve only vanilla ice, so rare ice is never carved). Nothing moved,
nothing new built; the row closes on the CSW-102 load check. Row `mod-integration #162`.
- a: as read (rec)
- b: also let the pack's ice features (crevasse, ice caves, freezing water) place rare ice at Rare Ice's chance
- Answer:

CS-160. **Clothing loot: "scaled by difficulty" read as the structure's difficulty (agent reading of CS-111, 2026-12-11,
built, owner to confirm).** One extra pool per chest: cold structures roll the cold equipment table (snowy and taiga
village houses, Simply Houses taiga chests 15%; igloo, Snowy Tents, the woodcutter treasure 30%); hot structures roll
one worn warm-weather clothing piece (weight 3) or sun hat (weight 2) from Creative Elements' tags (desert and savanna
village houses, Terralith's desert generic chest 15%; desert pyramid, jungle temple, Better Desert Temples storage,
Better Jungle Temples campsite, Philip's Ruins desert pyramid 30%; the Better Desert Temples wardrobe 60%). Biomes
between (temperate) get no clothing pool. Script only (Creative Loot `07_rules.js`, `L.addPool`). Row `loot-tables #6`.
- a: as built (rec)
- b: world difficulty instead: a LootJS step drops the clothing at easy (and peaceful) half the time, keeps it at
  normal, and adds a second roll at hard
- Answer:

CS-161. **Snowlogged partial blocks: layers per shape (agent reading of CS-39, 2026-12-11, built, owner to confirm).**
Snow! Real Magic's fences, gates and walls hold 1 to 8 layers around their base. Its slab holds 1 to 4: SRM draws a
slab's snow on the slab's top half, so 4 layers reach the block top. Its stairs keep SRM's snow cap on the steps,
counted as 1 layer and never deeper: deeper snow would need a stairs-shaped snow model (the snow layer model's sides
lie on the steps' faces). Snow piles count a slab's snow from the block floor (4 more). Fresh snow lies on a fence,
gate or wall at 8 layers and on a slab at 4. Movement keeps the block's snow solid: walk-through and sinking apply only
to plain snow layers, not to snow in these blocks. Classes `SrmHeldSnow`, `SrmHeldLayersMixin`, `SrmSlabShapeMixin`.
Row `mod-integration #163`.
- a: as built (rec)
- b: stairs hold up to 4 layers drawn by a new snow model shaped to the steps (owner art or model)
- c: plain-snow walk-through and sinking for these blocks' snow as well
- Answer:

CS-162. **Snowlogged partial blocks: what breaking leaves (agent reading of CS-39, 2026-12-11, built, owner to
confirm).** A shovel, or any tool or the hand at 5 to 8 layers, mines all of the block's snow at once. The block stays
bare, and the snow drops what a plain snow layer of that height drops to that tool. At 1 to 4 layers any other tool or
the hand breaks the block, which drops its own items. The snow stays as a plain snow layer of the same height where one
can lie. Breaking takes as long as breaking the block (SRM's speed). Right-click with a shovel takes 2 layers; the sneak
hand scoop takes 1 layer. Melting takes 1 layer per melting tick. Class `SrmHeldSnow`. Row `mod-integration #163`.
- a: as built (rec)
- b: breaking the snow takes one layer per break, like a plain snow layer
- c: breaking the snow at 5 to 8 layers takes the time of breaking snow, not the block
- Answer:

CS-163. **Heated water values (scratch r1211w2b CSW-86, row `temperature #77`, owner question 2026-12-11).** A cod in
water touching a magma block read 87.0 (the row expected burning, 90 or more); one in a pool 1 block over lava read
91.25 (expected hot, 75 to 90). HeatRules.heatedWater gives burning, hot and warm the middle of their level, then
HeatRules.inFluid blends it with the surroundings by how deep the mob is in. Code and run: `perf/runs/r1211w2bs/s06_res/rows/CSW-86.log`.
- a: as built: the step value blended with the surroundings (rec; the readings are a test expectation to widen)
- b: a mob in heated water feels the step value itself, no blend
- c: another rule (say which)
- Answer:

CS-164. **Honey on top of the slime effect (CSW-87, row `temperature #74`, owner question 2026-12-11).** Touching or
swimming in a sticky fluid gives the slime clothing effect; honey also adds its own fluid heat, so the readings were a
67.75, b 57.5, c 89.99, d 65.0, e 76.75 where the row expected a = b, c = d, e = d.
- a: the slime effect only; a sticky fluid's own temperature is ignored (rec, matches the row)
- b: as built: fluid heat plus the slime effect
- Answer:

CS-165. **Plastic insulation at the middle (CSW-73, row `temperature #55`, owner question 2026-12-11).** Plastic cools
1.75 levels, but a hot body with it read 50.0 (the comfortable middle), not 41.25: the cooling stops at the middle.
- a: as built: cooling insulation never takes the target past the comfortable middle (rec)
- b: the full 1.75 levels, down to 41.25
- Answer:

CS-166. **Iron in the cold below 10 (CSW-36, rows `temperature #8`, `#54`, owner question 2026-12-11).** The old
clothing table said iron cools about 22 below bare in the cold "but not below 10"; with the armor families
(`temperature #54`) a bare 5.6 in the snowy plains at night read 0.0 for iron (netherite 30.0, leather 22.5, Felsic
45.0). Judged PASS on the families' rule.
- a: as built: the metal family has no floor (rec)
- b: keep the old floor of 10 for metal in the cold
- Answer:

CS-167. **Untagged armor (CSW-70, row `temperature #50`, owner question 2026-12-11).** The start-up warning lists 30
armor ids in no temperature family (IE earmuffs, the farmer's hat and the glider among them); they count as plain
armor. Full list: `perf/runs/r1211w2bs/s07_res/rows/CSW-70.shell.txt`.
- a: leave them plain; tag only items the owner names (rec)
- b: an agent sorts all 30 into families by material, for review
- Answer:

CS-168. **A given or picked-up sharp icicle (agent default 2026-12-11, built, unconfirmed; CSW-97, row
`temperature #85`).** The swap list rewrites saved stacks only, so a `/give` of `frostbittenbackport:sharp_icicle`
stayed one. Frostbitten Backport's SharpIcicleItem now turns itself into its `icicleItem` setting (the pack: the
Immersive Weathering icicle) on its first inventory tick in a player's inventory, count and damage kept; with the
default setting (the sharp icicle) nothing changes. Containers and dropped items still go through the swap list.
- a: as built (rec)
- b: also convert in any container on open (Creative Common's swap code)
- Answer:

CS-169. **Prismarine cuts the rain line (agent reading of `temperature #54`, 2026-12-11, built, unconfirmed; CSW-69).**
"Reduces the effect of water and rain" is read as: the rain cooling inside the world value (its weather share when
rain falls there) is cut like the water and wetness steps, by the prismarine share (a full set removes it). Before,
only the water and wetness steps were cut, so a full set in rain read 20.0 against 35.0 dry.
- a: as built (rec)
- b: rain wetness only, not the rain line of the world value
- Answer:

CS-170. **Snow on dirt paths (agent default 2026-12-11, built, unconfirmed; SRM-36, row `mod-integration #128`).** A
dirt path is 15/16 high, so snow could not lie on it and storms piled nothing on paths. Creative Elements adds
`minecraft:dirt_path` to `#minecraft:snow_layer_can_survive_on`, so snow lies on paths from any snowfall (not only
storms), as on farmland.
- a: as built (rec)
- b: storm piles only, plain snowfall leaves paths bare (needs a placement hook)
- Answer:

CS-171. **Debugify's MC-214147 fix off (agent default 2026-12-11, config, unconfirmed; FBB-05, row `temperature #37`).**
Debugify wraps the skeleton's stray conversion start in `canFreeze()`, but vanilla `Skeleton.canFreeze()` always
returns false, so no skeleton in powder snow ever turned stray. `config/debugify.json` sets `MC-214147` false (and the
`configs_edited` copy); Frostbitten Backport's SkeletonFreezeMixin already keeps a skeleton in freeze-immune armor
(leather) from turning, which is what MC-214147 was meant to fix.
- a: as set (rec)
- b: keep Debugify's fix and drop skeleton -> stray conversion
- Answer:

CS-172. **Ice crystals on stone in Terralith's ice caves (agent default 2026-12-11, built, unconfirmed; FBB-13, row
`temperature #43`). Owner look wanted.** Terralith 2.3.12's ice caves have no ice floors in this pack (its surface
rules never name the biome; a census of 49 chunks: stone, deepslate, tuff, calcite, no packed ice, ice or snow), so the
26.4 crystal placement, which looks down for packed ice, ice, blue ice or snow block, never found a floor: 0 crystals
in 441 chunks. The placement now also takes overworld stone (`#minecraft:base_stone_overworld`) and calcite as the
floor, so the crystals stand on cave stone there.
- a: as built (rec)
- b: no crystals in Terralith's ice caves (remove the placed feature from the biome modifier)
- c: lay packed ice patches on those floors first (a new feature), crystals only on them
- Answer:

CS-173. **Hearth and Icebox setups in tests (agent reading 2026-12-11, test change only; CSW-04, CSW-40, CSW-67, rows
`temperature #41`, `#58`).** Cold Sweat 2.4.5 reads the Hearth's top (a smokestack piece) and the Icebox's smokestack
only on the block entity's first tick, and a smokestack chain is a pipe that lets the air out at its far end. The rows
placed the Hearth bottom before its top (no air paths ever: fuel never drained, `lit=false`) and ran smokestacks
through the roof (air outside); the Icebox had no smokestack. Rows now place the top first, no roof smokestacks, one
smokestack on the Icebox. Upstream behavior is kept: a player-placed Hearth gets its top in the same tick.
- a: keep upstream (rec)
- b: a pack hook that rechecks the smokestack when a neighbor changes
- Answer:

CS-174. **CSW-21 tests the shipped snow line region (agent reading 2026-12-11, test change only).** The row ran with
`snowRegion false` and expected no winter snow on the plains at y112, but with the region off the column falls back to
Serene Seasons' own winter cooling of temperate biomes (up to 0.8), which snows at any height. With the region on (the
default, CS-48) plains snow from y48 up in mid winter (as CSW-81); the row now expects snow on both winter tops and
keeps the spring half (snow at y300, none at y260). Readouts in rain read lower than the dry value snow follows.
- a: as changed (rec)
- b: make plains winter snow start higher (a product change to the region numbers)
- Answer:

CS-182. **Body cue numbers and particles (agent default 2026-12-12, built, unconfirmed; CSW-110, CSW-H39, CSW-H40, row
`temperature #96`).** Other players (and you in third person) see temperature on players and mobs. Drops: falling water
drips from knees to shoulders while wet, one every 24 / 10 / 4 ticks at a little wet (wetness 0.05 to 0.35) / wet (to
0.7) / soaked, size 0.6 / 0.8 / 1.0; mobs have no wetness, so a mob drips for 15 s after leaving water and a little
while in rain. Sweat: at warm / hot / burning (not when spicy food cancels sweating) a falling water drip tinted white
on the upper body, falling slowly for 8 to 14 ticks, every 30 / 12 / 6 ticks, size 0.5 / 0.7 / 0.9 (drips draw opaque
in 1.19.2, so size stands in for opacity). Breath: at chilly / cold / freezing 2 / 3 / 4 white cloud puffs (the smoke
sprites, translucent) from the mouth in the facing direction, drifting forward and up, fading in about 1 s, every 80 /
50 / 30 ticks at opacity 0.3 / 0.5 / 0.75. Who: players in survival or adventure; mobs of kind animal, villager,
generic and heat, never undead or golems (skeletons, zombies, fire, slimes, frozen, bugs, flesh, creepers and water
mobs show neither). Skipped: invisible entities, spectators, you in first person (your existing face puff and head
drips stay), past `bodyCueRange` 24 blocks; client `bodyCues` turns all off, Particles Decreased halves the rates,
Minimal turns them off. Sync: one byte per entity on change (level and wet bucket), to it and its trackers.
- a: as built (rec)
- b: other numbers (say which: rates, sizes, opacity, range)
- c: breath with gray smoke (the smoke particle itself, opaque, no opacity scaling) instead of white cloud puffs
- d: also breath and sweat on undead, golems or other kinds (say which)
- Answer:
