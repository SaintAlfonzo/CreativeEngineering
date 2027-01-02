#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Fills a stripped instance for looking at preview worlds (feature_writeup/plan_rivers.md section 8).

    python3 tools/preview_instance.py GAME_DIR [--worlds DIR] [--save DIR] [--windowed]

GAME_DIR   folder of a Minecraft 1.19.2 instance with Forge 43.3.9 and no mods of its own
--worlds   world files of world_export.py (default ~/.cache/ce_preview/worlds)
--save     a save with these worlds, copied under its own name when GAME_DIR has none of that name yet
           (default ~/.cache/ce_preview/save/*, the newest; commands are switched on in the copy)

Mods: terrain (Tectonic, Terralith), blocks of the river beds (Immersive Weathering, Twigs), viewing (Rubidium, Distant Horizons, Xaero's maps) and Creative Preview. Configs
are the pack's, except that Distant Horizons only shows chunks that exist. Run again after a rebuild or a new world
file: mods and world files are replaced (world files that are not in DIR go to creativepreview/old, a later version
cannot read them), saves and options.txt stay. Refuses while a game runs in GAME_DIR.
"""
import argparse
import glob
import gzip
import os
import re
import shutil
import sys

INST = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
CACHE = os.path.expanduser("~/.cache/ce_preview")
MODS = ("tectonic-forge-*", "Terralith_*", "rubidium-mc*", "DistantHorizons-*", "xaerominimap-forge-*", "xaeroworldmap-forge-*", "immersive_weathering-*", "moonlight-*", "twigs-forge-*")
OWN = os.path.join(INST, "development/creativePreview/build/libs/creativePreview-*.jar")
CONFIGS = ("tectonic.json", "DistantHorizons.toml", "rubidium-options.json", "xaero")
DH = {"generatorPlan": '"CHUNKS_ONLY"', "chunkGeneratorMode": '"PRE_EXISTING_ONLY"', "lodChunkRenderDistanceRadius": "128"}


def one(pattern):
	found = sorted(glob.glob(pattern), key=os.path.getmtime)
	if not found:
		sys.exit("not found: " + os.path.relpath(pattern, INST))
	return found[-1]


def running(game):
	for p in glob.glob("/proc/[0-9]*/cwd"):
		try:
			if os.path.realpath(p) == os.path.realpath(game) and "java" in open(p[:-3] + "comm").read():
				return True
		except OSError:
			pass
	return False


def main():
	a = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
	a.add_argument("game")
	a.add_argument("--worlds", default=CACHE + "/worlds")
	a.add_argument("--save", default=None)
	a.add_argument("--windowed", action="store_true")
	a = a.parse_args()
	game = os.path.abspath(a.game)
	if not os.path.isdir(game):
		sys.exit("no such folder")
	if os.path.exists(os.path.join(game, "kubejs")):
		sys.exit("this is a pack instance (it has kubejs/), not a stripped one")
	if running(game):
		sys.exit("the game runs in this folder: close it first")
	mods = os.path.join(game, "mods")
	os.makedirs(mods, exist_ok=True)
	jars = [one(os.path.join(INST, "mods", m + ".jar")) for m in MODS] + [one(OWN)]
	for m in MODS + ("creativePreview-*",):
		for old in glob.glob(os.path.join(mods, m + ".jar")):
			os.remove(old)
	for j in jars:
		shutil.copy2(j, mods)
	conf = os.path.join(game, "config")
	os.makedirs(conf, exist_ok=True)
	for c in CONFIGS:
		src, dst = os.path.join(INST, "config", c), os.path.join(conf, c)
		if os.path.exists(dst) or not os.path.exists(src):
			continue
		(shutil.copytree if os.path.isdir(src) else shutil.copy2)(src, dst)
		if c == "DistantHorizons.toml":
			t = open(dst).read()
			for k, v in DH.items():
				t, n = re.subn(rf"(?m)^(\s*{k} = ).*$", lambda m: m[1] + v, t)
				if n != 1:
					sys.exit(f"DistantHorizons.toml: {k} found {n} times")
			open(dst, "w").write(t)
	opts = os.path.join(game, "options.txt")
	if not os.path.exists(opts) or a.windowed:
		drop = ("resourcePacks:", "incompatibleResourcePacks:", "lastServer:")
		lines = [x for x in open(os.path.join(INST, "options.txt")) if not x.startswith(drop)]
		over = {"pauseOnLostFocus": "false"}      # a paused game does not generate
		if a.windowed:
			over.update(fullscreen="false", overrideWidth="1280", overrideHeight="720")
		lines = [x for x in lines if x.split(":", 1)[0] not in over] + [f"{k}:{v}\n" for k, v in over.items()]
		open(opts, "w").writelines(lines)
	to = os.path.join(game, "creativepreview")
	os.makedirs(to, exist_ok=True)
	worlds = sorted(glob.glob(os.path.join(a.worlds, "*.zip")))
	names = {os.path.basename(w) for w in worlds}
	for old in glob.glob(os.path.join(to, "*.zip")):
		if os.path.basename(old) not in names:
			os.makedirs(os.path.join(to, "old"), exist_ok=True)
			os.replace(old, os.path.join(to, "old", os.path.basename(old)))
	for w in worlds:
		shutil.copy2(w, to)
	a.save = os.path.abspath(a.save or one(CACHE + "/save/*"))
	save = os.path.join(game, "saves", os.path.basename(a.save))
	if os.path.isdir(a.save) and not os.path.exists(os.path.join(save, "level.dat")):
		shutil.copytree(a.save, save, ignore=shutil.ignore_patterns("session.lock", "playerdata"), dirs_exist_ok=True)
		p = os.path.join(save, "level.dat")
		d = gzip.open(p).read()
		key = b"\x01\x00\x0dallowCommands"
		if d.count(key) != 1:
			sys.exit("level.dat: no allowCommands")
		i = d.index(key) + len(key)
		with gzip.open(p, "wb") as f:
			f.write(d[:i] + b"\x01" + d[i + 1:])
	there = os.path.exists(os.path.join(save, "level.dat"))
	print(f"{len(jars)} mods, {len(worlds)} world files, save {os.path.basename(a.save)} {'there' if there else 'missing'}")


if __name__ == "__main__":
	main()
