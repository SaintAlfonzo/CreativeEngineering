#!/bin/bash
# SPDX-License-Identifier: GPL-3.0-only
# Soak loop, feature selector and bundle of the perf suite, without a server (feature_writeup/perf_suite.md 2.1).
cd "$(dirname "$0")/.." && exec python3 tools/perf/suite/selftest/soak_selftest.py
