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
- Check before a boot: javap every target (`javap -c -p -s`), pick the method the selector really matches, and count the
  INVOKE / FIELD targets in it. A scratchpad script that does this for a mixin source tree (mixin_audit.py, D6 session)
  found exactly this crash; nothing in `tools/` does it yet.
