# Loading perf hooks: gotchas (T5, perf.md 3.9)

Found 2026-11-29 building the T5 loading events in Creative Common `perf/PerfLoad`.

- **A canceling RETURN inject hides later RETURN injects.** Steam 'n' Rails' `NbtUtilsMixin` injects at RETURN of
  `NbtUtils.update` (m_129218_) with `cir.setReturnValue`; Mixin's generated `if (cir.isCancelled()) return` then skips
  every RETURN callback applied after it. To time such a method, time it around the call in its callers (a pass-through
  `@ModifyArg` starts, an INVOKE `shift = AFTER` inject stops: `DataFixCallerPerfMixin`).
- **`@MixinMerged` (runtime retention) names who hooks a method.** Mixin puts it on every merged handler, with the mixin
  class; reflect on the target's declared methods and filter by parameter types. It cannot be written in source
  (`annotation type not applicable`): the headless test builds such a class with ASM.
- **Stride per key, not one shared counter.** JEI calls its search prefixes in a fixed order per element; a shared
  "time one call in 4" counter times the same prefixes every time. Keep a counter per prefix.
- **Loading hooks cannot use PerfT2's flags.** They refresh once a second at a server tick end; loading runs before.
  Ask `EventType.isEnabled()` per call (a field read).
- **Java 17 does not expand `%t` / `%p` in `-XX:StartFlightRecording` filename**: the file is named literally. A
  from-launch recording uses one fixed name; `sp.sh report` renames it.
