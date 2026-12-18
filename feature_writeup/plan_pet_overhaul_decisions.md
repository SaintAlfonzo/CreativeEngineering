# Pet overhaul: open decisions

**Type:** decisions doc for [plan_pet_overhaul.md](plan_pet_overhaul.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

D1 to D5 and D7 were answered 2026-12-15 (PET-47 to PET-54); D6 and D8 on 2026-12-15 (PET-56, PET-57).

### Part B: cats

No open questions from the first build.

### Part C: leftover rows (PET-58, PET-59)

Written 2026-12-17 with the [build brief](briefs/pets_2026-12-17.md). The owner was away: each default is built unless an
answer comes first, and all are (agent default, 2026-12-17). None is hard to undo.

| # | Row | Question | Default |
|---|---|---|---|
| D9 | `mod-integration #6` | What does an empty-hand click on an own cat with a Pet Bed do? Today it only sits and stands | Sit -> Follow -> Wander -> Guard -> Sit, with a hotbar line. Cozy's Stay (goes home and stays) is only in the bed menu (agent default, 2026-12-17) |
| D10 | `mod-integration #6` | And a cat without a bed? Wander and Guard need a home | Sit <-> Follow, with a hint to link a Pet Bed (agent default, 2026-12-17) |
| D11 | `mod-integration #6` | Gender was switched off on 2026-11-01 and asked for again on 2026-11-22. Which holds? | The later one: gender on, shown in stats and tooltips (agent default, 2026-12-17) |
| D12 | `mod-integration #6` | "Asexual reproduction": any two cats, or one cat alone? | Any two tame cats, whatever their gender. One cat alone is not built (agent default, 2026-12-17) |
| D13 | `mod-integration #6` | Which raw foods do cats refuse? | Fugu slice, lionfish, pufferfish, Flesh That Hates flesh, mint chops. "Cave carrot meats" is read as Miner's Delight's raw meats: accepted, with squid, bat wing and spider leg (agent default, 2026-12-17) |
| D14 | `mod-integration #6` | Totem reroll: on? It costs the totem and 50 to 100 % of affinity and bond | On, only while sneaking, so a plain click cannot do it (agent default, 2026-12-17) |
| D15 | `mob-and-block-tweaks #9`, `#10` | Which cats play with items, and how often? | Tame, awake, standing cats, about every 3 minutes; off with `mobGriefing` off or the config key at 0 (agent default, 2026-12-17) |
| D16 | `mob-and-block-tweaks #9`, `#10` | Which items are safe from cats? | Food, items younger than 10 s, items meant for one player, display items, thrown Yarn Balls, a tag for more. Never toward lava, fire, cactus or the void (agent default, 2026-12-17) |
| D17 | `mod-integration #133` | Shift + T also locks the food bar and the trash slot, and Quark shares items with it | On a filled slot it shares, anywhere else it locks as today. Ours replaces Quark's sharing; Quark's item icons in chat stay (agent default, 2026-12-17) |
| D18 | `mod-integration #133` | What does a shared wild mob show on hover? | Name, type and health; a pet shows its full card (agent default, 2026-12-17) |
| D19 | `mod-integration #6` | How long is the new Cat Care Guide? It has 102 pages now | 12 to 16 pages, own text, only what works in this pack (agent default, 2026-12-17) |
| D20 | `mod-integration #133` | Range and cooldown of sharing | Mobs up to 16 blocks and in view; one share per 5 seconds, items and mobs together (agent default, 2026-12-17) |
| D21 | `mod-integration #133` | Sneaking + T in the world opens chat today | With a mob in view it shares the mob, otherwise it opens chat as before (agent default, 2026-12-17) |
| D22 | `mod-integration #133` | Can items in JEI's list and other players be shared? | No: only items in slots, and mobs (agent default, 2026-12-17) |
| D23 | `mod-integration #133` | Can items of the creative tabs be shared? The server does not know the tabs, so the client has to send the stack | Yes, from players in Creative only, who can make any item anyway; everyone else can share slots only (agent default, 2026-12-17) |
| D24 | `mob-and-block-tweaks #9`, `#10` | May cats take items a player dropped with Q? Every such item has a thrower, so "no thrower" would leave only mob and block drops | Yes, after 10 s on the ground; items reserved for one player stay theirs. A cat plays near its owner or inside its home, and one in Stay not at all (agent default, 2026-12-17) |
| D25 | `mod-integration #6` | What does a click do to a cat in Cozy's Stay, which is not in the click cycle? | It follows, as a sitting cat does; Guard goes on to Sit (agent default, 2026-12-17) |

## Agent defaults of the unattended run r1218 (agent default, 2026-12-18)

Taken to build PET-61 (row `mob-and-block-tweaks #17`) without the owner; each stands unless the owner says otherwise.

- **D26** (agent default, 2026-12-18): "bottles" is the empty Glass Bottle only. Potions, drinks, wines, honey and milk
  bottles are left out (most are food or drink). Alternative: every bottle item.
- **D27** (agent default, 2026-12-18): "earth items" are the dirt tag (dirt, coarse and rooted dirt, grass block, podzol,
  mycelium, mud, moss block), the Forge stone, cobblestone and gravel tags, sand, clay balls and the Twigs and Botania
  pebbles. Flowers are the small and tall flower tags (not flowering azalea or mangrove propagules); sticks and twigs are
  the stick, the wooden rod tag (Immersive Engineering's treated stick), the Twigs twig and Botania's livingwood and
  dreamwood twigs.
- **D28** (agent default, 2026-12-18): the "config tag" is the item tag `creativecompat:cat_toys` itself (datapacks and
  KubeJS add to it), no new config key; `creativecompat:cat_ignored` still takes items out of it.

Answer:
