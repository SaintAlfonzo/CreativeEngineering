# SPDX-License-Identifier: GPL-3.0-only
"""Driver of tools/test_recolor_pack.sh: compares the sprites Creative Common and Creative Engineering make while the game
loads with the ones textureswapper/palette_swap.py makes from the same installed files, pixel by pixel, and checks that the
rose gold blocks' files only name files that exist. Argument: the Java classpath. Writes only into a temporary folder."""
import contextlib
import glob
import io
import json
import re
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT))
from texturetools.cli import palette_swap  # noqa: E402

MAIN = 'com.SaintAlfonzo.creativeengineering.decor.RecolorTest'
RECOLOR = (ROOT / 'development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/recolor/RecolorPack.java').read_text()
DECOR = (ROOT / 'development/creativeEngineering/src/main/java/com/SaintAlfonzo/creativeengineering/decor/RoseGoldDecor.java').read_text()
LANG = json.loads((ROOT / 'development/creativeEngineering/src/main/resources/assets/creativeengineering/lang/en_us.json').read_text())
IE = 'assets/immersiveengineering/textures/item/metal_ingot_%s.png'
PHILIPS = 'assets/philipsruins/textures/block/%s.png'
failed = skipped = passed = 0


def result(ok, name, why=''):
	global failed, passed
	if ok:
		passed += 1
	else:
		failed += 1
		print('FAIL', name, why)


def archive(pattern):
	"""The installed jar or pack, or None."""
	found = sorted(glob.glob(str(ROOT / pattern)))
	return zipfile.ZipFile(found[0]) if found else None


def tool(source, palette, out, *args):
	argv, sys.argv = sys.argv, ['palette_swap.py', str(source), str(palette), str(out), *args]
	try:
		with contextlib.redirect_stdout(io.StringIO()):
			palette_swap.main(None, None)
	finally:
		sys.argv = argv


def same(a, b):
	a, b = (np.array(Image.open(p).convert('RGBA')).astype(int) for p in (a, b))
	if a.shape != b.shape:
		return f'size {a.shape} and {b.shape}'
	shown = (a[..., 3] > 0) | (b[..., 3] > 0)
	wrong = int((np.abs(a - b).max(axis=2) * shown > 0).sum())
	return f'{wrong} of {int(shown.sum())} pixels differ' if wrong else ''


def listed(name, tmp):
	"""A color list of RecolorPack as a strip image."""
	colors = re.findall(r'0x([0-9a-f]{6})', re.search(name + r' = \{(.*?)\}', RECOLOR).group(1))
	path = tmp / f'{name}.png'
	Image.fromarray(np.array([[[int(c[i:i + 2], 16) for i in (0, 2, 4)] + [255] for c in colors]], np.uint8)).save(path)
	return path


def member(zipped, name, tmp):
	if zipped is None or name not in zipped.namelist():
		return None
	path = tmp / name.replace('/', '_')
	path.write_bytes(zipped.read(name))
	return path


def looks(cp, tmp):
	global skipped
	ue, red, philips = archive('resourcepacks/Updated_Engineering*.zip'), archive('mods/ProjectRed-*-core.jar'), archive('mods/PhilipsRuins*.jar')
	for name, shape, palette, drop, preserve in (
			('red ingot', member(ue, IE % 'electrum', tmp), member(red, 'assets/projectred_core/textures/item/red_ingot.png', tmp), 0, 0),
			('silver ingot', member(ue, IE % 'silver', tmp), listed('SILVER', tmp), 2, 0),
			('nickel ingot', member(ue, IE % 'nickel', tmp), listed('NICKEL', tmp), 2, 0),
			('chiseled bone bricks', member(philips, PHILIPS % 'chiseled_bone_bricks', tmp), member(philips, PHILIPS % 'fractured_bone_bricks', tmp), 0, 0.25)):
		if shape is None or palette is None:
			skipped += 1
			print('skipped', name + ': its source is not installed')
			continue
		ours, theirs = tmp / 'java.png', tmp / 'tool.png'
		subprocess.run(['java', '-cp', cp, MAIN, 'swap', shape, palette, str(drop), str(preserve), ours], check=True)
		tool(shape, palette, theirs, '--drop-darkest', str(drop), '--preserve', str(preserve))
		why = same(ours, theirs)
		result(not why, name, why)


def rose_gold(cp, tmp):
	global skipped
	deco, mca = archive('mods/createdeco-*.jar'), archive('mods/minecraft-comes-alive-*.jar')
	if deco is None or mca is None:
		skipped += 1
		print('skipped rose gold: Create Deco or MCA Reborn is not installed')
		return
	ids = re.findall(r'block\("(rose_gold_\w+)"', DECOR) + [c + '_rose_gold_lamp' for c in re.findall(r'lamp\("(\w+)"\)', DECOR)]
	result(len(ids) == 15, 'rose gold block ids', f'{len(ids)} found: {ids}')
	out = tmp / 'rose'
	run = subprocess.run(['java', '-cp', cp, MAIN, 'rose', deco.filename, mca.filename, out, *ids], check=True, capture_output=True, text=True)
	result(not run.stdout, 'rose gold sources', run.stdout.strip())
	palette = member(mca, 'assets/mca/textures/block/rose_gold_block.png', tmp)
	assets = out / 'assets/creativeengineering'
	in_jar = set(deco.namelist())
	for block in ids:
		for file in (assets / f'blockstates/{block}.json', assets / f'models/item/{block}.json', out / f'data/creativeengineering/loot_tables/blocks/{block}.json'):
			result(file.is_file(), f'{file.relative_to(out)}', 'not made')
		result(f'block.creativeengineering.{block}' in LANG, block, 'has no name in en_us.json')
	for file in sorted(out.rglob('*.json')):
		text = file.read_text()
		json.loads(text)
		for mod, path in re.findall(r'"(createdeco|creativeengineering):([^"]+)"', text):
			if 'loot_tables' in file.parts:
				result(mod == 'creativeengineering' and path in ids, file.name, f'drops {mod}:{path}')
				continue
			kind = f'textures/{path}.png' if path.startswith('block/palettes/') else f'models/{path}.json'
			ok = (assets / kind).is_file() if mod == 'creativeengineering' else 'gold' not in path and f'assets/createdeco/{kind}' in in_jar
			result(ok, file.name, f'asks for {mod}:{path}')
	sprites = sorted(out.rglob('*.png'))
	result(len(sprites) == 14, 'rose gold sprites', f'{len(sprites)} made')
	for sprite in sprites:
		source = member(deco, 'assets/createdeco/' + str(sprite.relative_to(assets)).replace('rose_gold', 'gold'), tmp)
		tool(source, palette, tmp / 'tool.png')
		why = same(sprite, tmp / 'tool.png')
		result(not why, sprite.name, why)


with tempfile.TemporaryDirectory() as folder:
	looks(sys.argv[1], Path(folder))
	rose_gold(sys.argv[1], Path(folder))
print(f'{failed} FAILED' if failed else f'ALL {passed} OK', f'({skipped} skipped)' if skipped else '')
sys.exit(1 if failed else 0)
