#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Turns the throwaway client folder GAME into a "fresh install" between settings1.qb and settings2.qb, or sets the
# changed key before settings1.qb.   settings_fresh.sh GAME change|fresh
set -euo pipefail
cd "$1"; [ -d config/creativecommon ] && [ ! -f instance.json ]
key=key.keyboard.space; [ "$2" = change ] && key=key.keyboard.j
grep -v '^key_key.jump:' options.txt > options.new || true
echo "key_key.jump:$key" >> options.new; mv options.new options.txt
rm -f config/creativecommon/player_settings.csv
