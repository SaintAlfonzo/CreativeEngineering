# Caves and Chasms: open decisions

**Type:** decisions doc for [plan_caves_and_chasms.md](plan_caves_and_chasms.md). Only questions still waiting on the owner.

Answer by id in chat or after `Answer:`; "rec" takes the recommended option. An answered item becomes a ruling in the
plan and leaves this file. When it is empty it stays, with a note saying so, for reuse by testing and fixes.

Settled this session: D25 to D30, the tinplate part of D26, the D24 scope, and D31's texture route (R45 to R75).

- **D22** (`caverns-and-chasms-port #6`): review the apple effect lists in [bejeweled_apple_effects.md](caves_and_chasms/bejeweled_apple_effects.md) after your drops (61 include, 103 exclude); mark any to move. Answer:
- **D24** (`creative-abnormal #1`): per-mod inventory for the eight loaded Abnormals mods (R69): I generate it, you mark keep or strip for each item and recipe. Not generated yet; say "generate D24". Answer:
- **D31** (`ports/cavesandchasmsport #2`, `#3`; R71, R73, R74): approve or edit the extracted color lists. Nickel (9 tin colors): `#353535 #444135 #594b3c #776c61 #918568 #8a8e77 #ad9d8c #c1b99b #efd8c2`. Silver (9): `#2f3944 #4d4c51 #6a6977 #777891 #8d91a6 #9eadcc #c7d8e6 #ccddf7 #f7f7f7`. Soul silver ore body is C&C's art unchanged. Options per palette: approve as is, hue shift with an amount, or your own hex list. Previews of the pack-wide recolor: nickel and silver sheets in the session scratchpad (`ie/nickel_preview.png`, `ie/silver_preview.png`); the recolored nickel plate and storage block came out busier and warmer than the current pale IE art. Answer:
- **D32** (`caverns-and-chasms-port #3`, R75): Everything Copper equipment swap needs tweaks, mostly on tool handles and sword hilts. The per-stage line-up (`ec/weathered_lineup2.png`, scratchpad) shows the handles taking palette colors. Options: leave handle and hilt browns untouched with `--keep-source` (you name the source colors), map them to a fixed brown from the stage palette, or you give a hex list for handles. Also say which look to keep for the head and armor body: the 12 to 18 colors per stage as extracted. Answer:
- **D33** (`caverns-and-chasms-port #3`): what the copper swap covers beyond the 11 item textures: the worn armor layers (C&C has four stages as `copper_layer_1` and `copper_layer_2`; Everything Copper's jar has none in its item textures), the horse-armor entity texture, and chains, lanterns, buckets, cauldron, hopper, doors, minecarts and shears (shears and horse armor borrowed the tool and armor palette in the preview). Answer:
