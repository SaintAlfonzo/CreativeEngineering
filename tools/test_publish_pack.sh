#!/usr/bin/env bash
# Offline checks of the player pack tools (publish_pack.py, build_starter_zip.py): signing, password, refusals, push to a
# local bare repository, starter zip. No game, no server, no real key. Needs the ATLauncher library folder.
set -euo pipefail
cd "$(dirname "$0")/.."
exec python3 tools/player_pack/test/publish_test.py
