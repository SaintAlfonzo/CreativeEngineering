#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline tests of the test family tags (tools/scratch_query/qfamily.py, families.csv, family_maps.csv; plan_test_families.md). No game.
set -euo pipefail
cd "$(dirname "$0")/.."
python3 tools/scratch_query/qfamily_tests.py
