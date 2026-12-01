# mod-pack-overlay-route

> Replacing another mod's texture, recipe or other resource from our jar: serve it from that mod's own pack (Creative Flesh `cfoverlay/`), never ship the same path

Written 2026-11-29 (Creative Flesh D3, creative_flesh.md 7.1).

Forge 1.19.2 serves one copy of a resource path that two mod jars ship (agent memory forge-shared-asset-path): which
one depends on jar order, so a texture or recipe of ours under `assets/<othermod>/` or `data/<othermod>/` may silently
lose. The route that does not depend on order: a mixin on `ResourcePackLoader.createPackForMod` (RETURN, `remap = false`)
returns a `PathPackResources` subclass for the target mod's file, and that pack answers first from our jar.

- Creative Flesh: `pack/OverlayPackResources` (base). A file at `cfoverlay/<modid>/<assets|data>/<namespace>/<path>` in
  the Creative Flesh jar replaces or adds that resource of `<modid>`'s pack; `visible()` hides and `transform()` rewrites
  the mod's own files (FthPackResources: tags, recipes, lang; BiomancyPackResources: id swaps in every recipe).
  `cfoverlay/` sits at the jar root, so no pack reads it directly.
- `getResources` must list the overlay files too (new recipes are found by listing); `getNamespaces` adds overlay
  namespaces.
- A data file to switch off: overlay it with `{"type": ..., "conditions": [{"type": "forge:false"}]}`.
- Only one mixin should claim a given mod's pack (each injector sets the return value): Creative Worldgen claims
  Biomes O' Plenty (HeapPackResources), Creative Flesh claims Flesh That Hates, Biomancy and Alex's Mobs. A second
  claimer of the same mod would replace the first wrapper; wrap the earlier return value instead if that is ever needed.
