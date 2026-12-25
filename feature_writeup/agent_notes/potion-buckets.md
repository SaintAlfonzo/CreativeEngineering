# potion-buckets

> AoE lingering potion bucket items (global.potionArea); Java dispenser forwards to potion_area.js

Reference: [potion_buckets.md](../potion_buckets.md) (section 3 has the Rhino workarounds).

Read before touching code:

- All cloud tuning is in `global.potionArea` (`potion_area.js`, a startup script); Java only registers the dispenser
  behavior and calls back into it. Use the same shape for any hook KubeJS can't register.
- Mixin lessons from the abandoned spherical cloud (`@At` owner class, `@Redirect` receiver parameter):
  [creative-common-coremod](creative-common-coremod.md).
