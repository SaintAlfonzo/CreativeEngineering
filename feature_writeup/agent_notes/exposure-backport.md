# exposure-backport

> development/exposureBackport: 1.9.19 feasibility, the mod, login-packet null kick, addon refmap crash

Reference: [exposure.md](../exposure.md) and the port's [README.md](../../development/exposureBackport/README.md)
(layout, backport layer, porting tools, deviations). Jar check: `python3 development/exposureBackport/tools/check_jar.py`.

Read before touching code: [exposure.md](../exposure.md) "Traps when changing the port" (client classes on servers,
widget focus, null-free synced JSON, refmaps). See also [camera-bag-design](camera-bag-design.md),
[root-gradle-build](root-gradle-build.md), [recipe-book-type-desync](recipe-book-type-desync.md).

## Feasibility study (superseded by the full 1.9.19 port; kept for the 1.21 -> 1.19 gaps)

Assessment (2026-09-30). **Superseded in scope on 2026-10-01:** the user chose a full 1.9.19 port with all addons in one jar, with no 1.6.0 compatibility. The per-feature notes below still describe the 1.21 -> 1.19 gaps. The user dropped four 1.21.1 jars, extracted as **.class only** (not source), into
`DecompiledMods/`: exposure-neoforge-1.21.1-1.9.19, exposure_catalog 1.1.2, exposure_expanded 1.0.1,
exposure_polaroid 1.1.6. All MIT. Decompile with ForgeFlower:
`~/.gradle/caches/forge_gradle/maven_downloader/net/minecraftforge/forgeflower/1.5.605.9/forgeflower-1.5.605.9.jar`
(zip the class dir, then `java -jar ff.jar -dgs=1 -rsy=1 in.jar outdir/`). The output went to the session scratchpad, so it is gone now.

**Base verdict:** 1.9.19 is NOT "roughly the same" as 1.6.0. It is a rewrite (data components, datapack registries for
lens/filter/color_palette, camera abstraction with Attachment/Shutter/CameraHolder) and adds Camera Stand (~3.3k lines),
Photograph Frames 1-3 size/glass/glow (~860), Interplanar Projector (URL/file image), high-sensitivity films, FilmStyle
(contrast/levels/HSB/color balance/noise, ~950 lines of pure pixel math), color palettes + dithering (~570), self-timer,
rename menu, 12 new advancements, and loot injection. 1.9.19 REMOVED bare-photograph wall hanging (1.6.0 PhotographEntity),
which matters for existing worlds. None of the addons can drop in: every one depends on 1.9.x internals.

**Per-mod verdicts:**
- **Expanded (easy, best value):** the 2 lenses (telescopic 200-300mm, panoramic 10-18mm, within 1.6.0's 10-300mm limit) and 16 filters need no Java (items, lens and filter JSON files, tags).
  - The hicap (32-frame) and hires (640px) films only need film items carrying `FrameCount` / `FrameSize` NBT.
  - The Game Boy/NES/C64/CGA palette films are medium: about 4 mixins plus a palette loader. Port 1.9.19's `client/capture/palettizer`.
  - Its 26 post + 65 program shaders are redundant on 1.19.2.
  - Its Create sequenced-assembly recipes are covered by 1.6.0's spout-developing config.
  - Loot goes through LootJS ([loot-system](loot-system.md)). The 6 instant slides only make sense with Polaroid.
- **Polaroid (medium, ~1750 lines upstream):**
  - Instant Camera = a Creative Common `CameraItem` subclass with one slide slot and no attachments menu. Its stats: built-in flash, 20-40mm, 240px, crop 0.75, 40-tick cooldown; it prints a photo into the inventory (merging into stacked photos) and consumes a slide.
  - The slides need a film-style capture component: contrast 0.2, levels (0,135,255,25,255), HSB (0,0.05,0.05), color balance (0.03,0.01,-0.01); the high-sensitivity slides add sensitivity 2.0 and noise 0.05.
  - Slides must be blocked from the normal camera's film slot and from Create spout developing.
  - The custom viewfinder (exposure slider, slide counter) is optional and needs mixins, because 1.6.0's viewfinder is static.
  - Skip the 3D in-hand poses and camera-stand support.
- **Catalog (~3200 lines):**
  - Server side is medium: a cache and 54px thumbnails, plus query, delete and close packets. Needs a delete added to the 1.6.0 storage (the file and the DimensionDataStorage cache).
  - `CatalogScreen` (1230 lines, 1.20+ GUI APIs) is a full rewrite.
  - A cheaper alternative is op commands (`/exposure list`, `/exposure delete`).

**Other 1.9.19 base features:**
- Easy: film styles and high-sensitivity films (shared with Polaroid); loot.
- Medium: palettes (shared with Expanded); the Interplanar Projector (1.6.0 already has `/exposure load <size> <path> <id>` for files; URL loading needs a domain allowlist); Photograph Frames (start from 1.6.0's `PhotographEntity`); self-timer.
- Advancements: most can use 1.6.0's FILM_FRAME_EXPOSED trigger with its entities-in-frame predicate; the "printed", Enderman and projector ones need new triggers.
- Camera Stand: hard, not recommended.

**Suggested order (from before the full-port decision):**
1. Expanded lenses, filters, hicap and hires films via KubeJS (item_dict/NCH/global.tags, see CLAUDE.md Preferences).
2. The film-style capture component in Creative Common.
3. Exact palettes.
4. The Instant Camera.
5. Frames and the projector, if wanted.
6. Catalog last, or as commands.

**1.6.0 hook points (verified in source):**
- `CameraItem.createCapture(Player, ItemStack, String, boolean)` (protected) builds the components and converter for every shot. Inject here for palette/film-style/sensitivity.
- `ICaptureComponent.modifyImage/modifyPixel`; `Capture.setConverter(IImageToMapColorsConverter)`, `setSize`, `cropFactor`.
- Pixels are map-color bytes. The byte -> color lookup is `MaterialColor.getColorFromPackedId` at `ExposureImage.getPixelABGR`, `ExposureExporter` (~l.136) and `ChromaticSheetItem` (~l.167). `ExposureSavedData.properties` (CompoundTag) round-trips client<->server, so it can store a palette id.
- Map palette approximates retro palettes poorly (CGA max err 87, NES 105), so exact palettes need the properties + redirect approach.
- `IFilmItem` already honors NBT `FrameCount` / `FrameSize` (1-2048), so hicap/hires films need no mixin.
- Lenses: `data/exposure/lenses/*.json` `{item, focal_range}`. Filters: CLIENT `assets/exposure/filters/*.json` `{item, shader}`. Both loaders accept ONLY namespace `exposure`. Slots gate on `#exposure:lenses` / `#exposure:filters`. Expanded's 16 filters use vanilla post shaders that exist byte-identical in 1.19.2.
- Camera attachments store the full ItemStack (count kept), so a 12-slide Instant Camera magazine works. A photograph = `exposure:photograph` with tag = frame compound (LightroomBlockEntity ~l.526).
- Almost all checks are `instanceof CameraItem`. Only `ItemRendererMixin` (GUI model) and the `camera_state` ItemProperties registration are id-specific.
- Server storage has `getAllIds()`/`getOrQuery()`/`put()`, but no delete. Catalog needs that, and a 1.19.2 GUI rewrite (1.21 GuiGraphics/sprites/Tooltip).
- KubeJS 1902 has `StartupEvents.registry(...).createCustom(id, supplier)`, so Java-class items can be registered from JS.

Subclassing Exposure classes from Creative Common hits the SRG/Mojmap libs split (see [creative-common-coremod](creative-common-coremod.md)); consider
`fg.deobf` for the exposure jar.
