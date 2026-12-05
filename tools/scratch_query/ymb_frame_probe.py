#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Scratch-only override of the Yuushya Text Block item model in a capture game dir (row CQ-YMB-07).

    ymb_frame_probe.py SRC_JSON GAME Z     writes GAME/kubejs/assets/yuushya/models/item/textblock.json with the
                                           display.fixed translation z set to Z (Z = "off" removes the override)
"""
import json, os, sys

src, game, z = sys.argv[1:4]
out = os.path.join(game, "kubejs/assets/yuushya/models/item/textblock.json")
if z == "off":
	if os.path.exists(out):
		os.remove(out)
	sys.exit(0)
d = json.load(open(src))
d["display"]["fixed"]["translation"][2] = float(z)
os.makedirs(os.path.dirname(out), exist_ok=True)
json.dump(d, open(out, "w"), indent=2)
print("fixed", d["display"]["fixed"])
