#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-only
# Offline tests of the batch row checks (tools/scratch_query/qprecheck.py, qlint.py, qrehearse.py, qrowlint.py). No game.
set -euo pipefail
cd "$(dirname "$0")/.."
python3 tools/scratch_query/qprecheck_tests.py
