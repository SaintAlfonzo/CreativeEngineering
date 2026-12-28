# camo-walk-speed

> Framed/copycat blocks walk like their camo (CEConfig [surface.camouflage] copyCamo); multi-material blocks use the newest-inserted material; BlockRunner tooltip line rewritten

Reference and tests BR-14 to BR-21: [blockrunner.md](../blockrunner.md) 3.3.

Read before touching code:

- `copyCamo` must match on server and client; with it false every frame reads "1.0, no matter its camo".
- Copycats+ turns every top-level key into a part: extra data goes inside a part's compound.
- The hybrid tooltip wording is the owner's; camo sinking must never be mentioned in a tooltip.

See also [blockrunner-speed-tiers](blockrunner-speed-tiers.md), [creative-common-coremod](creative-common-coremod.md).
