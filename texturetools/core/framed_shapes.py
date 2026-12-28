# SPDX-License-Identifier: GPL-3.0-only
"""
FramedBlocks geometry for the isometric preview (iso.py). The mod builds its shapes in Java, so nothing is copied
by hand here: framed_dump/FramedDump.java runs the mod's own model classes outside the game, on an empty frame, and
writes their quads. The first use after a jar change compiles and runs it (under a minute, needs a JDK and the
launcher's libraries); the result is kept in the cache folder.

Each block has its default placed state (doors with both halves, panes and bars joined north and south) and, where the mod names one, the state its
inventory item shows. The second half of a double block uses the alternate frame texture, as an empty one does in
the game. The run stubs the mod's client config, its model cache, its server config and Forge's reflection helper
(framed_dump/stub), which need a running game.
"""

import glob
import hashlib
import json
import os
import subprocess
import zipfile
from functools import lru_cache
from pathlib import Path

SOURCES = Path(__file__).with_name("framed_dump")
INSTANCE = Path(__file__).resolve().parents[2]
CACHE = Path(os.environ.get("XDG_CACHE_HOME") or Path.home() / ".cache") / "ce-tools" / "framed_dump"
PROBE = "assets/framedblocks/blockstates/framed_cube.json"


def _libraries():
	"""(patched client, client, client assets, other jars) of the instance's Forge version."""
	info = json.loads((INSTANCE / "instance.json").read_text(encoding="utf-8"))
	root = INSTANCE.parents[1] / "libraries"
	forge = info["launcher"]["loaderVersion"]["rawVersion"]
	client = Path(sorted(glob.glob(str(root / "net/minecraft/client" / f"{info['id']}-*" / "*-srg.jar")))[-1])
	forge_dir = root / "net/minecraftforge/forge" / forge
	extra = client.with_name(client.name.replace("-srg.jar", "-extra.jar"))
	others = [forge_dir / f"forge-{forge}-universal.jar", extra]
	for name in ("fmlcore", "javafmllanguage", "mclanguage", "lowcodelanguage"):
		others += sorted((root / "net/minecraftforge" / name / forge).glob("*.jar"))
	for library in info["libraries"]:
		path = library.get("downloads", {}).get("artifact", {}).get("path")
		if path and "natives" not in path and (root / path).is_file():
			others.append(root / path)
	return forge_dir / f"forge-{forge}-client.jar", client, extra, others


def _run(command, cwd):
	done = subprocess.run([str(c) for c in command], cwd=cwd, capture_output=True, text=True, timeout=300)
	if done.returncode:
		raise RuntimeError(f"framed dump failed: {(done.stdout + done.stderr)[-2000:]}")


@lru_cache(maxsize=4)
def dump(jar):
	"""{block name: {"default": quads, "item": quads, "state": ..., "error": ...}} of one FramedBlocks jar."""
	jar = Path(jar).resolve()
	sources = sorted(SOURCES.rglob("*.java"))
	key = hashlib.sha256(jar.read_bytes() + b"".join(s.read_bytes() for s in sources)).hexdigest()[:16]
	work = CACHE / key
	result = work / "dump.json"
	if not result.is_file():
		classes = work / "classes"
		classes.mkdir(parents=True, exist_ok=True)
		patched, client, extra, others = _libraries()
		asm = os.pathsep.join(str(p) for p in others if "/asm/" in p.as_posix())
		_run(["javac", "-nowarn", "-proc:none", "-d", classes, "-cp", asm, SOURCES / "Pub.java"], work)
		game = work / "game.jar"
		_run(["java", "-cp", f"{classes}{os.pathsep}{asm}", "Pub", game, patched, client], work)
		with zipfile.ZipFile(jar) as mod:  # its one bundled library that the model code needs
			nested = [n for n in mod.namelist() if n.startswith("META-INF/jarjar/caffeine")]
			mod.extractall(work, nested)
		classpath = os.pathsep.join(map(str, [game, *others, jar, *(work / n for n in nested)]))
		_run(["javac", "-nowarn", "-proc:none", "-d", classes, "-cp", classpath,
			  *(s for s in sources if s.name != "Pub.java")], work)
		_run(["java", "-cp", f"{classes}{os.pathsep}{classpath}", "FramedDump", work / "dump.tmp", jar, extra], work)
		(work / "dump.tmp").replace(result)
		game.unlink()
	return json.loads(result.read_text(encoding="utf-8"))


def quads(jar, name, item=True):
	"""
	Quads of one framed block for iso.py: vertices (top left, bottom left, bottom right, top right as seen from
	outside; x y z in model units, then u v in 0..16) and texture. `item` takes the inventory state where there is one.
	"""
	entry = dump(str(jar)).get(name.rpartition(":")[2])
	if entry is None:
		raise ValueError(f"{name}: no such framed block")
	if "error" in entry:
		raise ValueError(f"{name}: the mod's model code failed: {entry['error'].splitlines()[0]}")
	found = (item and entry.get("item")) or entry.get("default")
	return [{"vertices": [([c * 16 for c in v[:3]], [c * 16 for c in v[3:]]) for v in q["v"]],
			 "texture": q["texture"], "shade": q["shade"]} for q in found or []]
