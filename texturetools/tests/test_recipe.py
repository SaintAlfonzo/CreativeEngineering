# SPDX-License-Identifier: GPL-3.0-only
"""texturetools/core/recipe.py: chunk round trip, chaining, privacy refusal and the sources.csv rule."""
import os
import subprocess
import sys
import tempfile

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
from texturetools.core import recipe  # noqa: E402

HEAD = "pattern,origin,source,tool,used_for,status,note\n"


def png(path, color):
	os.makedirs(os.path.dirname(path), exist_ok=True)
	Image.new("RGBA", (4, 4), color).save(path)


def git(root, *args):
	subprocess.run(["git", "-c", "user.name=t", "-c", "user.email=t", *args], cwd=root, check=True,
				   capture_output=True)


def main():
	with tempfile.TemporaryDirectory() as d:
		a, b = os.path.join(d, "tex", "a.png"), os.path.join(d, "tex", "b.png")
		png(a, (200, 0, 0, 120))
		png(b, (0, 200, 0, 255))

		before = recipe.pixel_hash(a)
		recipe.write(a, recipe.build(a, source="vanilla x", tool="swap --mode even"))
		recipe.write(a, recipe.build(a, source="vanilla y", tool="swap"))
		assert recipe.read(a)["source"] == "vanilla y" and recipe.pixel_hash(a) == before
		with open(a, "rb") as f:
			assert f.read().count(b"iTXt") == 1
		print("ok round trip: one chunk, pixels unchanged")

		chained = recipe.build(b, tool="combine", inputs=["tex/a.png"], root=d)
		assert chained["inputs"][0]["recipe"]["source"] == "vanilla y"
		print("ok chaining nests the input's recipe")

		# split, so that the repo's privacy lint does not take the samples for real ones
		for bad in ("from /ho" "me/someone/x.png", "a" "@b.org", "~/x.png"):
			try:
				recipe.write(b, {"source": bad})
			except ValueError:
				continue
			raise AssertionError("accepted " + bad)
		assert recipe.read(b) is None
		print("ok machine paths and emails refused")

		csv_path = os.path.join(d, recipe.CSV_REL)
		os.makedirs(os.path.dirname(csv_path))
		with open(csv_path, "w") as f:
			f.write(HEAD + "tex/a.png,owned-tool,old,swap,x,ok,\n")
		git(d, "init", "-q")
		git(d, "add", "-A")
		git(d, "commit", "-qm", "base")
		with open(csv_path, "a") as f:
			f.write("tex/b.png,owned-tool,tex/a.png,swap,x,confirm,\n")
		assert recipe.sync(d, baseline="HEAD") == ([], [])
		print("ok unapproved and older rows are left alone")

		with open(csv_path) as f:
			text = f.read().replace("x,confirm", "x,ok")
		with open(csv_path, "w") as f:
			f.write(text)
		assert recipe.sync(d, baseline="HEAD") == (["tex/b.png"], []) and recipe.read(b) is None
		assert recipe.sync(d, True, baseline="HEAD") == (["tex/b.png"], [])
		assert recipe.sync(d, True, baseline="HEAD") == ([], [])
		assert recipe.read(b)["inputs"][0]["ref"] == "tex/a.png"
		print("ok approved row is written once, with its input chained")

		assert recipe.sync(d, include_old=True, baseline="HEAD")[0] == ["tex/a.png"]
		print("ok backfill includes older rows")


if __name__ == "__main__":
	main()
