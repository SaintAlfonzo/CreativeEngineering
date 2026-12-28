# shields

> bytecode-verified shield block path, every mod touching shields; 7 tier shields + iron fold

Reference: [shields.md](../shields.md). Code is in Creative Equipment (`shield/`), the damage tags in Creative Common.

Read before touching code:

- Other mods' behavior around the block path, and how to add a damage category: [shields.md](../shields.md) 3.2.
- A mixin `@Inject` on a vanilla class that fails to apply is a boot crash (`InvalidInjectionException` /
  `MixinApplyError` in `logs/latest.log`).
- The live toml wins over the `ShieldTier` defaults ([shields.md](../shields.md) section 0).
- Armor Trims' netherite template rule and its broken JEI plugin (don't call its upgrade recipe maker): F8 there.

See also [armor-tool-effects](armor-tool-effects.md), [magic-resistance-effect](magic-resistance-effect.md),
[damage-types](damage-types.md), [creative-common-coremod](creative-common-coremod.md).
