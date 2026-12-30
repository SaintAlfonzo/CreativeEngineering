#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline check of the world-interaction JEI tabs (kubejs/assets/creativecommon/jei_world/, feature_writeup/jei_coverage.md 4):
# tools/jei_world/check.py. Reads kubejs/exported/, config/jei/, config/creativedelight-common.toml, the tab list and titles in
# development/creativeCompat/, soil_yield.json in development/creativeDelight/ and kubejs/data/creativedelight/.
set -euo pipefail
cd "$(dirname "$0")/.."
python3 tools/jei_world/check.py
