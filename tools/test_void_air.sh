#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of void air (feature_writeup/void_air.md, misc-gameplay #7) in Creative Atmosphere, against
# development/creativeAtmosphere/build/classes (run ./gradlew :creativeAtmosphere:compileJava --offline first):
# tools/void_air_test (rule lines, places, countdown, bubbles, the pack's config copy), then what the code hooks in other
# jars, read from mods/: each mixin's target (tools/mixin_audit.py), Forgiving Void's mark, Create's timer key. No game needed.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP="$CP:$ROOT/development/creativeAtmosphere/build/classes/java/main"
mkdir -p "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/out" $(find tools/void_air_test -name '*.java')
java -cp "$T/out:$CP" com.SaintAlfonzo.creativeatmosphere.voidair.VoidRulesTest "$ROOT" > "$T/java.txt" 2>&1 || true
grep -E '^(FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt"

python3 tools/mixin_audit.py creativeAtmosphere > "$T/audit.txt" 2>&1 || true
want() { [ "$(grep -c "^ok .*/$1.java" "$T/audit.txt")" = "$2" ] || { echo "FAIL mixin target of $1"; grep "$1" "$T/audit.txt"; exit 1; }; }
want CreateAirDisplayMixin 1; want VoidAirRefillMixin 1
python3 - <<'PY'
import glob, re, sys, zipfile
bad = 0
for jar, cls, text in (('mods/*orgiving*oid*.jar', r'.*ForgivingVoid\.class', b'ForgivingVoidIsFalling'),
		('mods/balm-forge-*.jar', r'.*/ForgeBalmHooks\.class', b'PlayerPersisted'),
		('mods/balm-forge-*.jar', r'.*/ForgeBalmHooks\.class', b'BalmData'),
		('mods/create-1.19.2-*.jar', r'.*/RemainingAirOverlay\.class', b'VisualBacktankAir'),
		('mods/create-1.19.2-*.jar', r'.*/DivingHelmetItem\.class', b'isWornBy'),
		('mods/create-1.19.2-*.jar', r'.*/BacktankUtil\.class', b'getAllWithAir')):
	hit = False
	for path in glob.glob(jar):
		z = zipfile.ZipFile(path)
		hit |= any(re.fullmatch(cls, n) and text in z.read(n) for n in z.namelist())
	if not hit:
		bad += 1
		print(f'FAIL {text.decode()} is not in {cls} of {jar}')
print('hooks into other jars OK' if not bad else f'{bad} FAILED')
sys.exit(bool(bad))
PY
