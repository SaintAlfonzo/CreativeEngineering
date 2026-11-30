# Pylon textures: sources and steps

Owner-chosen art for the electrified pylons (LV, MV, HV), picked over the 2026-11-29 preview rounds of
[plan_shocked_electrified.md](plan_shocked_electrified.md). Texture rule: [texture_sources.md](../texture_sources.md).
Rebuild everything with `python3 feature_writeup/texture_sources/pylon/build_pylon_textures.py` (run from the instance
root; it reproduces the six files pixel for pixel, checked 2026-11-29).

## Output

| File (`development/creativeEngineering/src/main/resources/assets/creativeengineering/textures/block/pylon/`) | Use |
|---|---|
| `pylon_lv_side.png`, `pylon_mv_side.png`, `pylon_hv_side.png` | side of the LV, MV and HV pylon |
| `pylon_lv_top.png`, `pylon_mv_top.png`, `pylon_hv_top.png` | top and bottom of the same pylons |

Metals: LV copper, MV electrum, HV steel. No pylon block is registered yet; the names are provisional.

## Sources

| Role | Source (jar or pack, version) | Path inside | Origin |
|---|---|---|---|
| Side base | Architect's Palette 1.19.2-1.3.5 | `assets/architects_palette/textures/block/nether_brass_pillar.png` | upstream |
| Top base | Immersive Engineering 1.19.2-9.2.4-170 | `assets/immersiveengineering/textures/block/metal_decoration/coil_mv_top.png` | upstream |
| Top center | Immersive Engineering (same) | `.../block/metal_device/capacitor_lv_down_in.png` | upstream |
| Rubber palette | Create: Dreams & Desires 1.19.2-1.2c Beta Mid-Dev | `assets/create_dd/textures/item/rubber.png` | upstream |
| Rubber border shape | Quark 3.4-418 | `assets/quark/textures/block/mud_pillar_top.png` | upstream |
| LV, MV metal palette | resource pack `Updated_Engineering_v1.7` | `assets/immersiveengineering/textures/item/wirecoil_copper.png`, `wirecoil_electrum.png` | upstream (pack art) |
| HV metal palette | Immersive Engineering (same as above) | `.../textures/item/wirecoil_steel.png` | upstream |

Picked by the owner from contact sheets: the side base (pillar 36) and its metal palettes, the 3 px mud strip as the
rubber side, the IE coil top as the end texture, the LV capacitor face for the center, the IE steel coil (not the pack's)
for HV.

## Steps

All palette swaps use `textureswapper/palette_swap.py` with its default mode; overlays use `textureswapper/combine_tex.py`
(alpha mode).

1. **Rubber recolor of the mud top.** `palette_swap.py mud_pillar_top.png rubber.png mud_rub.png`.
2. **Metal palettes.** Each palette image is the wire coil of the metal with the wooden spool colors left out
   (`--palette-exclude <hex list> --palette-tol 0`). The excluded colors are the ones all three coils of the same source
   (the pack, or the IE jar) share, which is the spool.
3. **Side border overlay.** A 16x16 overlay holds the rubber pixels: columns 0 to 2 take `mud_rub` column x at row
   `4 + (y mod 8)` (the middle rows of the mud strip, repeated every 8 rows so the rhythm is even and the pattern does not
   fade at block corners); columns 13 to 15 are the mirror image (`mud_rub` column 15 minus x).
4. **Side, swap trimmed to the visible part.** The base with columns 0 to 2 and 13 to 15 made transparent is palette
   swapped with the metal coil (step 2), then the overlay (step 3) is combined on top.
5. **Top center.** The 6x6 center (x and y 5 to 10) of the LV capacitor face; its outer ring (the blue port pixels and the
   dark gray ring) is replaced by the brown frame pixel next to it (copied from x or y 4 or 11). The same center is used on
   all three tiers.
6. **Top ring overlay.** Overlay of the outer 3 px perimeter of `mud_rub`.
7. **Top, swap on everything outside the center.** The coil top with the 6x6 center made transparent is palette swapped
   with the metal coil, the 6x6 center from step 5 is put in, then the ring overlay is combined on top.

## Steps outside the owner's tools

Building the overlays (steps 3, 5, 6), making the swap source transparent where the overlay goes (4, 7) and inserting the
center (5, 7) are done with a few lines of Pillow in the build script: copying pixels between textures by position, no new
pixel is invented. The script is kept in this folder so the owner can check each step.

## Licenses and open items

- Every source is upstream art of other mods or of the resource pack; the licenses of Immersive Engineering, Architect's
  Palette, Quark, Create: Dreams & Desires and the `Updated_Engineering_v1.7` pack are to be confirmed before a release
  that ships these textures (CLAUDE.md privacy and texture rules).
- The insulated metal set and the Faraday Gloves have their own steps, not recorded here: the glove is
  [faraday_glove.png](../../development/creativeEquipment/src/main/resources/assets/creativeequipment/textures/item/faraday_glove.png)
  (its row in `sources.csv`); the insulated set is still at the preview stage.
