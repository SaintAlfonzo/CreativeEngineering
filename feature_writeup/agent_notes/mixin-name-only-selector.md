# mixin-name-only-selector

> A name-only mixin `method = "execute"` matches only the FIRST method of that name; MCreator procedures have two `execute` overloads

Written 2026-11-29 (Creative Flesh D6 fix; crash in perf run r1129cmr s09).

- Mixin 0.8.5: a selector without a descriptor has a max match count of 1, so it takes the first method of that name in
  class-file order. `name*` (the `*` is a quantifier, not a glob) takes every method of that name; `name(desc)` takes one.
- MCreator procedures that subscribe to an event have `public static execute(...)` (a wrapper, first in the class) and
  `private static execute(Event, ...)` (the body, called by the `@SubscribeEvent` handler). A name-only @Redirect on them
  scans the wrapper only: `Critical injection failure ... (0/1) succeeded. Scanned 1 target(s)` at load (FthNoFillMixin
  on MobAngerProcedure). A name-only HEAD cancel applies cleanly but cancels only the wrapper, so the event path keeps
  running, with no error (FthCancelProceduresMixin on MobDiesWithInfectionProcedure, PlayerScrapsLogsProcedure).
- "Using refmap mixin.refmap.json" in that message is Mixin's default text when the config names no refmap; with
  `remap = false` no refmap is read, so it is not the cause.
- Check before a boot: `python3 tools/mixin_audit.py [mod]` (check_all `mixin_audit`, Creative Flesh; since D7,
  2026-11-29) javaps every target in the pack's jars (Forge client, SRG Minecraft, mods/), picks the methods each selector
  really matches and counts the INVOKE / FIELD targets in them; it found exactly this crash. Add a mod by its folder name.
- Lambda bodies (MCreator `queueServerWork(n, () -> ...)`) are synthetic `lambda$execute$N` methods: a regex selector
  `method = "/^lambda\\$execute\\$\\d+$/"` takes them all (Mixin 0.8.7 `TargetSelector` sends a string ending in `/` to
  `MemberMatcher`; bare `/.../` is the name). FthPaidSummonsMixin (D7) uses it; the audit understands it.
