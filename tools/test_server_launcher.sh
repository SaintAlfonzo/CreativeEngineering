#!/usr/bin/env bash
# Offline checks of tools/server_launcher: updates, rollbacks, crashes, hangs and refusals against a stand-in game and a
# signed site on this machine. No game, no real key. Needs the ATLauncher library folder.
set -euo pipefail
cd "$(dirname "$0")/.."
exec python3 tools/server_launcher/test/launcher_test.py "$@"
