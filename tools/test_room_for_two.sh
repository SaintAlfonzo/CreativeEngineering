#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline checks of the Room For Two fork (feature_writeup/plan_performance.md, rows room-for-two-fork #2 to #5):
# SleepingHitboxTest (the sleeping-villager hitbox against upstream 0.2.0's numbers and the slot render offsets) and
# BedRulesTest (bed slots and the face-up roll, couples' nights, the 48-block rule).
# Needs development/roomForTwo/build/classes (./gradlew :roomForTwo:compileJava --offline first). No game.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
L="$HOME/.local/share/atlauncher/libraries"
C="$HOME/.gradle/caches/modules-2/files-2.1"
source "$ROOT/tools/java_test_cp.sh"
CP="$ROOT/development/roomForTwo/build/classes/java/main:$CP"
javac -proc:none -nowarn -cp "$CP" -d "$T" "$ROOT"/tools/room_for_two_test/sircow/roomfortwo/*.java
java -cp "$T:$CP" sircow.roomfortwo.SleepingHitboxTest | grep -v "^ok"
java -cp "$T:$CP" sircow.roomfortwo.BedRulesTest
