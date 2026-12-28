#!/usr/bin/env bash
# Offline checks for the train map (mod-integration #218; development/creativeEngineering, create6/trainmap): the packet's entries and
# how the client glides between them, who gets an answer and when, the pixels of straight, diagonal, curved and crossing
# tracks, the carriage pieces and the map's coordinates. Compiles those classes itself. No game, no Create code runs.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
cd "$ROOT"
source "$ROOT/tools/java_test_cp.sh"
CP2="$CP:$ROOT/development/creativeCommon/libs/create-1.19.2-0.5.1.i.jar:$(find "$C/org.jetbrains/annotations" -name "annotations-2*.jar" ! -name "*sources*" | sort | tail -1)"
SRC=development/creativeEngineering/src/main/java/com/SaintAlfonzo/creativeengineering/create6/trainmap
mkdir -p "$T/stub" "$T/out"
javac -proc:none -nowarn -cp "$CP" -d "$T/stub" tools/structure_groups_test/net/minecraftforge/fml/loading/FMLEnvironment.java
javac -proc:none -nowarn -cp "$CP2" -d "$T/out" "$SRC"/{TrainMapEntry,TrainMapRequests,TrainMapPixels,TrainMapColor,TrackPainter,TrackCurve,CarriageSprite,MapView}.java \
	tools/train_map_test/com/SaintAlfonzo/creativeengineering/create6/trainmap/TrainMapTest.java
java -cp "$T/stub:$T/out:$CP2" com.SaintAlfonzo.creativeengineering.create6.trainmap.TrainMapTest > "$T/java.txt" 2>&1 || true
grep -E '^(ok|FAIL|ALL|[0-9]+ FAILED)|Exception|Error|^	at ' "$T/java.txt" || true
grep -q '^ALL [0-9]* OK' "$T/java.txt" # a FAIL line or a crash fails the script
