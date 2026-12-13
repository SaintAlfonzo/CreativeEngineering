#!/usr/bin/env bash
# Prints "pid cwd" for every java process that is not Gradle (game clients and servers). Reads only
# /proc/PID/cmdline through grep -q, so no argument (access token) is ever printed.
# The ATLauncher launcher itself (ATLauncher.jar) is skipped too: it is not a game JVM (r1123cc). Headless test
# harness JVMs (javac/java harness of check_all, any classpath entry under /tmp/tmp.* or a Python tempdir /tmp/tmpXXXX) are no games either (r1211w1);
# a process that exits while being read is skipped.
for p in $(pgrep -x java); do
  [ -r /proc/$p/cmdline ] || continue
  tr '\0' ' ' < /proc/$p/cmdline 2>/dev/null | grep -qiE 'gradle|kotlin-daemon|ATLauncher\.jar|(-cp|-classpath) ([^ ]*:)?/tmp/tmp' && continue
  # a single-file source launch (`java PerfParse.java ...`, another session's perf parse) is no game either (r1212L)
  tr '\0' ' ' < /proc/$p/cmdline 2>/dev/null | grep -qE '^[^ ]*java( -[^ ]+)* [^ -][^ ]*\.java( |$)' && continue
  [ -d /proc/$p ] || continue
  echo "$p $(readlink /proc/$p/cwd)"
done
