# banner-pattern-compat-fix

> Modded banner patterns render on Bedspreads beds and Customizable Elytra elytra, not only the bundled ones

Reference: [fixes_compat.md](../fixes_compat.md) 2.2 (both mods' lookups, atlas, mixins) and
[creative_compat.md](../creative_compat.md) 6.3 (textures built at load).

Read before touching code: a mixin handler's `static` must match the target method's, not the redirected call's, and
this only shows at launch ([creative-common-coremod](creative-common-coremod.md)).
