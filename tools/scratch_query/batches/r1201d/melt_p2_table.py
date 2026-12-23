#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""SQ-MELT-P2's result: melt_p2_table.py WINDOW=<6 snow counts, 6 ice counts, 3 tick times> ... (comma separated).

Counts are 10 s apart from the moment the heat was placed. Prints them, the loss over the first 10 s per minute, and the
mean tick time. Exit 0 when G8 melts snow plus ice at least 3x as fast as CTL and costs at most CTL + 0.5 ms and less than B."""
import sys

rows = {}
for arg in sys.argv[1:]:
    name, vals = arg.split("=", 1)
    v = [float(x) for x in vals.split(",")]
    if len(v) != 15:
        sys.exit(f"{name}: {len(v)} values, 15 expected")
    snow, ice, tick = v[:6], v[6:12], sum(v[12:]) / 3
    rate = 6 * ((snow[0] - snow[1]) + (ice[0] - ice[1]))
    rows[name] = (rate, tick)
    print(f"MELTP2 {name}: snow {[int(x) for x in snow]} ice {[int(x) for x in ice]} "
          f"melts/min (first 10 s) {rate:.0f}, mean tick {tick:.2f} ms")
g8, ctl, b = rows["G8"], rows["CTL"], rows["B"]
speed = g8[0] > 0 and g8[0] >= 3 * max(ctl[0], 0)
cost = g8[1] <= ctl[1] + 0.5 and g8[1] < b[1]
print(f"MELTP2 speed {'ok' if speed else 'short'}, cost {'ok' if cost else 'high'}")
sys.exit(0 if speed and cost else 1)
