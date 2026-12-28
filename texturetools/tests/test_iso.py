# SPDX-License-Identifier: GPL-3.0-only
"""texturetools/core/iso.py against small synthetic models: light, overlays, blending, culling, tints, frames."""
import json
import os
import sys
import tempfile
import zipfile
from pathlib import Path

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
from texturetools.core import framed_shapes, iso  # noqa: E402

SIDES = ("north", "south", "east", "west", "up", "down")
LEFT, RIGHT, TOP, MID = (70, 115), (130, 115), (100, 60), (100, 100)


def cube(texture, a=(0, 0, 0), b=(16, 16, 16), sides=SIDES, **face):
	return {"from": a, "to": b, "faces": {s: dict({"texture": texture}, **face) for s in sides}}


def main():
	with tempfile.TemporaryDirectory() as d:
		root = Path(d) / "assets" / "minecraft"

		def model(name, elements=None, **rest):
			path = root / "models" / (name + ".json")
			path.parent.mkdir(parents=True, exist_ok=True)
			path.write_text(json.dumps(dict(rest, **({"elements": elements} if elements else {}))))

		def texture(name, image, meta=None):
			path = root / "textures" / (name + ".png")
			path.parent.mkdir(parents=True, exist_ok=True)
			image.save(path)
			if meta is not None:
				Path(str(path) + ".mcmeta").write_text(json.dumps(meta))

		def solid(*color):
			return Image.new("RGBA", (16, 16), color)

		def shot(name, view=0, **part):
			return np.asarray(iso.render(iso.Assets([d]), [dict({"model": name}, **part)], 6, (200, 200), view)).astype(int)

		def at(image, point):
			return tuple(image[point[1], point[0]])

		texture("block/white", solid(200, 200, 200, 255))
		texture("block/red", solid(200, 0, 0, 255))
		texture("block/ghost", solid(0, 0, 200, 128))
		model("block/plain", [cube("block/white")])
		for turned in (dict(y=90), dict(view=90), dict(y=180, view=90)):
			image = shot("block/plain", **turned)
			assert (at(image, LEFT)[0], at(image, RIGHT)[0], at(image, TOP)[0]) == (160, 120, 200), turned
		print("ok light follows the turned face")

		model("block/overlay", [cube("block/white"), cube("block/red", sides=("south",))])
		assert at(shot("block/overlay"), LEFT) == (160, 0, 0, 255)
		print("ok a later surface in the same place wins")

		model("block/ghost", [cube("block/ghost"), cube("block/red", (4, 4, 4), (12, 12, 12))])
		model("block/ice", parent="block/ghost")
		model("block/typed", parent="block/ghost", render_type="minecraft:translucent")
		assert at(shot("block/ghost"), TOP) == (0, 0, 200, 255)
		for clear in (shot("block/ghost", layer="translucent"), shot("block/ice"), shot("block/typed")):
			r, g, b, a = at(clear, MID)
			assert a == 255 and r > 40 and b > 40 and g == 0
			assert 120 <= at(clear, (100, 30))[3] <= 136
		texture("block/faint", solid(0, 200, 0, 10))
		model("block/faint", [cube("block/faint")])
		assert not shot("block/faint")[..., 3].any() and at(shot("block/faint", layer="solid"), TOP) == (0, 200, 0, 255)
		try:
			shot("block/ghost", layer="glassy")
		except ValueError as error:
			assert "unknown layer" in str(error)
		else:
			raise AssertionError("an unknown layer was accepted")
		print("ok only translucent blocks blend; cutout and solid draw full color")

		model("block/inside", [cube("block/white", sides=("north", "west", "down"))])
		assert not shot("block/inside")[..., 3].any()
		print("ok faces turned away are not drawn")

		model("block/oak_leaves", [cube("block/white", tintindex=0)])
		assert at(shot("block/oak_leaves"), TOP)[:3] == (93, 134, 37)
		assert at(shot("block/oak_leaves", tint=False), TOP)[:3] == (200, 200, 200)
		assert at(shot("block/oak_leaves", tint=(255, 0, 0)), TOP)[:3] == (200, 0, 0)
		print("ok default, no and given tint")

		texture("block/water_still", solid(200, 200, 200, 255))
		model("block/water")
		texture("entity/chest/normal", Image.new("RGBA", (64, 64), (150, 100, 50, 255)))
		model("block/chest")
		texture("entity/signs/oak", Image.new("RGBA", (64, 32), (90, 90, 90, 255)))
		texture("entity/bed/red", Image.new("RGBA", (64, 64), (90, 90, 90, 255)))
		texture("entity/banner_base", Image.new("RGBA", (64, 64), (200, 200, 200, 255)))
		texture("entity/banner/base", Image.new("RGBA", (64, 64), (255, 255, 255, 255)))
		assert shot("block/oak_sign")[..., 3].any() and shot("block/red_bed")[..., 3].any()  # a bed has no model file
		cloth = shot("block/red_banner")[..., :3]
		assert (cloth[..., 0] > 2 * cloth[..., 1] + 60).sum() > 500
		assert shot("block/water")[..., 3].any() and shot("block/chest")[..., 3].any()
		model("block/portal")
		try:
			shot("block/portal")
		except ValueError as error:
			assert "nothing to draw" in str(error)
		else:
			raise AssertionError("a model without a shape was accepted")
		print("ok built-in shapes, and a clear error for the rest")

		model("block/loop", [cube("#a")], parent="block/loop", textures={"a": "#b", "b": "#a"})
		assert at(shot("block/loop"), TOP)[1] == 0
		print("ok self-referring texture keys and parents end")

		texture("item/thing", solid(10, 20, 30, 255))
		model("item/thing", parent="builtin/generated", textures={"layer0": "item/thing"})
		assert at(shot("item/thing"), (100, 100)) == (10, 20, 30, 255)
		print("ok item models show their layers")

		# framed: models take free quads from the mod dump; stand in for it with one sloped quad (a slope facing north)
		(Path(d) / "framed.jar").parent.mkdir(exist_ok=True)
		with zipfile.ZipFile(Path(d) / "framed.jar", "w") as jar:
			jar.writestr(framed_shapes.PROBE, "{}")
		slope = [{"vertices": [([16, 16, 16], [0, 0]), ([16, 0, 0], [0, 16]), ([0, 0, 0], [16, 16]), ([0, 16, 16], [16, 0])],
				  "texture": "minecraft:block/white", "shade": True}]
		real, framed_shapes.quads = framed_shapes.quads, lambda jar, name: [dict(q) for q in slope]
		try:
			roots = iso.Assets([d, Path(d) / "framed.jar"])
			seen = np.asarray(iso.render(roots, [{"model": "framed:slope"}], 6, (200, 200), 180)).astype(int)
			back = np.asarray(iso.render(roots, [{"model": "framed:slope"}], 6, (200, 200), 0))
		finally:
			framed_shapes.quads = real
		# halfway between the top (1.0) and the north side (0.8)
		assert at(seen, MID)[3] == 255 and abs(at(seen, MID)[0] - 180) <= 2, at(seen, MID)
		assert not back[..., 3].any()
		print("ok sloped quads: drawn from the front only, lit between their two sides")

		strip = Image.new("RGBA", (16, 32), (1, 1, 1, 255))
		texture("block/tall", strip)
		texture("block/moving", strip, {"animation": {}})
		assets = iso.Assets([d])
		assert assets.texture("block/tall").shape[:2] == (32, 16) and assets.texture("block/moving").shape[:2] == (16, 16)
		print("ok only animated textures are cut to a frame")


if __name__ == "__main__":
	main()
