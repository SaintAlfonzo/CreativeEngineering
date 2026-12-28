# SPDX-License-Identifier: GPL-3.0-only
"""Grid sheet and isometric render: synthetic assets in a temp dir. Cube face shading, tint, grid size."""

import json
import os
import shutil
import sys
import tempfile
from pathlib import Path

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, ROOT)

from texturetools.cli import grid_sheet as G  # noqa: E402
from texturetools.core import iso  # noqa: E402

results = [0, 0]


def check(ok, what):
	results[0 if ok else 1] += 1
	if not ok:
		print("FAIL:", what)


tmp = Path(tempfile.mkdtemp())
try:
	base = tmp / "assets" / "t"
	(base / "models" / "block").mkdir(parents=True)
	(base / "textures" / "block").mkdir(parents=True)
	Image.new("RGBA", (16, 16), (200, 200, 200, 255)).save(base / "textures" / "block" / "gray.png")
	faces = {f: {"texture": "#all", "tintindex": 0} for f in ("north", "south", "east", "west", "up", "down")}
	(base / "models" / "block" / "base.json").write_text(json.dumps(
		{"elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": faces}]}))
	(base / "models" / "block" / "cube.json").write_text(json.dumps(
		{"parent": "t:block/base", "textures": {"all": "t:block/gray"}}))
	assets = iso.Assets([tmp])

	image = iso.render(assets, [{"model": "t:block/cube"}], 8, (200, 220))
	shades = {c[1][:3] for c in image.getcolors(100000) if c[1][3]}
	check(shades == {(200, 200, 200), (160, 160, 160), (120, 120, 120)}, f"three face shades, got {shades}")
	tinted = iso.render(assets, [{"model": "t:block/cube", "tint": G.parse_tint("#ff0000")}], 8, (200, 220))
	check(all(c[1][1] == 0 for c in tinted.getcolors(100000) if c[1][3]), "red tint clears green")
	check(G.parse_tint("stem:7") == (224, 199, 28), "vanilla grown stem color")

	floor = G.tile_image({"source": "model:t:block/cube", "ground": "t:block/cube", "view": "90"}, assets, 8, (200, 220))
	box = floor.getbbox()
	check(box[2] - box[0] > 190 and floor.size == (200, 220), f"a 3x3 floor is fitted to the tile, got {box}")

	rows = [{"row": "a", "label": "x", "source": "model:t:block/cube"},
			{"row": "a", "label": "y", "source": str(base / "textures" / "block" / "gray.png")},
			{"row": "b", "label": "z", "source": "model:t:block/cube", "y": "90"}]
	sheet = G.build_sheet(rows, assets, 8, (200, 220))
	check(sheet.size == (216 * 2, 248 * 2), f"grid size, got {sheet.size}")
finally:
	shutil.rmtree(tmp)

print(f"{results[0]} passed, {results[1]} failed")
sys.exit(1 if results[1] else 0)
