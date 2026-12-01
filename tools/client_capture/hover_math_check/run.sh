#!/usr/bin/env bash
# Harness for cdevcapture HoverMath (the hover step's anchor and effect forms): plain javac, no game.
set -e
INST="$(cd "$(dirname "$0")/../../.." && pwd)"
OUT="${TMPDIR:-/tmp}/hover_math_check.$$"
mkdir -p "$OUT"
javac -d "$OUT" "$INST/development/creativeDevtools/members/capture/src/main/java/com/SaintAlfonzo/cdevcapture/HoverMath.java" \
	"$INST/tools/client_capture/hover_math_check/HoverMathCheck.java"
java -cp "$OUT" com.SaintAlfonzo.cdevcapture.HoverMathCheck
rc=$?
rm -rf "$OUT"
exit $rc
