#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""BR-113: compares a /dumpsurface export with the block speed outliers the owner marked.

    r1229_speed.py OUTLIERS_CSV SURFACE_AUDIT_JSON

Groups 1 to 9 of the CSV must have their new values (CHANGED), all others the values of the CSV. Exit 1 on a difference.
"""
import csv
import json
import sys

# group -> new values; a value left out stays as in the CSV
CHANGED = {
	"1": {"friction": 0.6}, "2": {"friction": 0.98}, "3": {"tier": "concrete"}, "4": {"friction": 0.98}, "5": {"friction": 0.6},
	"6": {"jumpFactor": 1.0, "speedFactor": 1.0}, "7": {"tier": "slippery"}, "8": {"tier": "slippery"}, "9": {"friction": 0.6},
}


def main():
	rows = list(csv.DictReader(open(sys.argv[1], encoding="utf-8")))
	now = {b["id"]: b for b in json.load(open(sys.argv[2], encoding="utf-8"))["blocks"]}
	bad = 0
	for row in rows:
		want = {"tier": row["tier"], "friction": float(row["friction"]), "jumpFactor": float(row["jump_factor"]),
				"speedFactor": float(row["native_speed_factor"]), **CHANGED.get(row["group"], {})}
		block = now.get(row["id"])
		diff = {"missing": True} if block is None else {
			k: (block[k], v) for k, v in want.items()
			if (abs(block[k] - v) > 0.001 if isinstance(v, float) else block[k] != v)}
		if diff:
			bad += 1
			print("BR-113", row["group"], row["id"], diff)
	print(f"BR-113: {len(rows)} blocks, {bad} different")
	sys.exit(1 if bad or not rows else 0)


main()
