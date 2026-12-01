# Wait loops that match themselves

A wait loop like `while pgrep -f 'PATTERN'; do sleep 5; done` (or `until ! pgrep -f ...`) matches its own `bash -c`
command line, which contains PATTERN. So it never ends, or ends only at its timeout. Seen twice on 2026-11-30: a
planner wait (590 s lost) and a Gradle wait (`pgrep -f GradleWrapperMain`, about 20 min lost).

- Wait on an effect instead: a file appearing, a log line, a pid you recorded (`while kill -0 $PID`), or the tool's
  own exit (run it in the background and get notified).
- If you must match a command line, use the bracket trick so the pattern does not match itself (`pgrep -f
  '[G]radleWrapperMain'`), and read only pids (never print game command lines raw: CLAUDE.md token rule).
- For game JVMs use `tools/scratch_query/game_jvms.sh`, which already handles this.
