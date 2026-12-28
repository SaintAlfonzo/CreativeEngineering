# Toxin effect icon: palette swap candidates (DF22)

Review renders for the owner's request (2026-12-09): "render me palette swaps of the vanilla poison icon into dark
greens and blacks/grays". Nothing here is installed; the chosen candidate is applied and recorded later.

- Source: vanilla 1.19.2 `assets/minecraft/textures/mob_effect/poison.png` (from the 1.19.2 client jar), copied as
  [poison_vanilla.png](poison_vanilla.png). Byte-identical to the current placeholder
  `development/creativeCommon/src/main/resources/assets/creativecommon/textures/mob_effect/toxin.png`.
- Tool: `textureswapper/palette_swap.py --even` (source shades ranked by brightness, spread evenly over the palette;
  source has 6 shades and each palette 6 colors, so one color per shade and every output keeps 6 colors). The default
  mapping merged two shades (5 colors); all outputs were regenerated with `--even` on 2026-12-09. Source alpha kept.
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
| g | deep emerald | #0e2a14 #14401c #1c5626 #246d31 #2f8a3e #4caa55 |
| h | dark moss | #1f2a10 #2c3c16 #3a501c #4a6624 #5c7e2e #7a9c44 |
| i | pine | #0f2218 #163224 #1f4531 #295a3f #36734f #4e9268 |
| j | swamp | #1a2614 #24361b #2f4823 #3c5c2c #4c7437 #69924c |
| k | bottle green | #082a1a #0d3a24 #134e30 #1a643e #23804f #3aa266 |
| l | dark jade | #0f2a22 #153b2f #1d503f #266750 #328265 #4ea284 |
| m | olive drab | #262c12 #343d18 #44511f #566728 #6b8034 #8aa04c |
| n | near-black green with a toxic highlight | #0a160c #122a16 #1a3e20 #24572b #33783a #6fc24f |

Command (from the instance root, `<key>` one of a to n):

    python3 textureswapper/palette_swap.py --even feature_writeup/renders/toxin_icon/poison_vanilla.png \
        feature_writeup/renders/toxin_icon/palettes/toxin_<key>.png feature_writeup/renders/toxin_icon/out/toxin_<key>.png

Equivalent without the swatch file: replace the palette argument with `colors:#hex,#hex,...` (the row's colors,
comma separated). To apply the pick: run the command with the output path set to the toxin.png above, then add a
`feature_writeup/texture_sources/sources.csv` row (source vanilla poison.png, tool palette_swap.py, the palette's
colors, use: Toxin effect icon) and rerun `python3 tools/texture_provenance.py --write`.
