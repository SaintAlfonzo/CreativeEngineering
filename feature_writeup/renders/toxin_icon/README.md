# Toxin effect icon: palette swap candidates (DF22)

Review renders for the owner's request (2026-12-09): "render me palette swaps of the vanilla poison icon into dark
greens and blacks/grays". Nothing here is installed; the chosen candidate is applied and recorded later.

- Source: vanilla 1.19.2 `assets/minecraft/textures/mob_effect/poison.png` (from the 1.19.2 client jar), copied as
  [poison_vanilla.png](poison_vanilla.png). Byte-identical to the current placeholder
  `development/creativeCommon/src/main/resources/assets/creativecommon/textures/mob_effect/toxin.png`.
- Tool: `textureswapper/palette_swap.py`, default mapping (rank by brightness; source has 6 shades, each palette has
  6 colors, so one color per shade, no blending). Source alpha kept.
- Palettes: [palettes.csv](palettes.csv) (dark to light hex), each also a 6x1 swatch strip in `palettes/`.
- Comparison sheet (8x nearest neighbor, on the inventory gray and on a dark background):
  [toxin_icon_sheet_x8.png](toxin_icon_sheet_x8.png). Per-candidate 1x output `out/toxin_<key>.png`, 8x preview
  `out/toxin_<key>_x8.png`. The sheet and 8x previews are review renders, not textures.

| key | label | colors (dark to light) |
|---|---|---|
| a | dark forest green to black | #0b120c #14241a #1d3a22 #2a5530 #3d7341 #5c9455 |
| b | dark green to charcoal gray | #1a1c1c #2b2f2e #2f4a33 #3b6040 #4f7a50 #7a9a78 |
| c | murky olive to slate | #262b30 #38404a #4a5236 #5d6638 #76803f #949c5c |
| d | deep teal-green to near-black | #070d0d #0f1f1e #163330 #1d4a42 #2a6656 #46876f |
| e | green-black two-tone | #050705 #0d120d #111a11 #2f5a2a #3f7a36 #5fa04a |
| f | desaturated dark green to gray | #1e211f #2e3430 #3f4842 #525e55 #66756a #86948a |

Command (from the instance root, `<key>` one of a to f):

    python3 textureswapper/palette_swap.py feature_writeup/renders/toxin_icon/poison_vanilla.png \
        feature_writeup/renders/toxin_icon/palettes/toxin_<key>.png feature_writeup/renders/toxin_icon/out/toxin_<key>.png

Equivalent without the swatch file: replace the palette argument with `colors:#hex,#hex,...` (the row's colors,
comma separated). To apply the pick: run the command with the output path set to the toxin.png above, then add a
`feature_writeup/texture_sources/sources.csv` row (source vanilla poison.png, tool palette_swap.py, the palette's
colors, use: Toxin effect icon) and rerun `python3 tools/texture_provenance.py --write`.
