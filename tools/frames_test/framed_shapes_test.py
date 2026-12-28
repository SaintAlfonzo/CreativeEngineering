#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Runs framed/ShapeRulesTest.java: the rows and double blocks of Creative Frames against every state of FramedBlocks' real blocks,
registered in a plain JVM (method of texturetools/core/framed_shapes.py). Needs the built mod jar. usage: framed_shapes_test.py [-v]"""
import os
import re
import shutil
import sys
import tempfile
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.dont_write_bytecode = True
sys.path.insert(0, str(ROOT / 'texturetools/core'))
import framed_shapes as shapes  # noqa: E402
import subprocess  # noqa: E402


def main():
	own = sorted((ROOT / 'development/creativeFrames/build/libs').glob('creativeFrames-*.jar'), key=lambda p: p.stat().st_mtime)
	framed = sorted((ROOT / 'mods').glob('FramedBlocks-*.jar'))
	if not own or not framed:
		print('SKIPPED: no built creativeFrames jar or no FramedBlocks jar')
		return 0
	patched, client, _, others = shapes._libraries()
	asm = os.pathsep.join(str(p) for p in others if '/asm/' in p.as_posix())
	with tempfile.TemporaryDirectory() as folder:
		work = Path(folder)
		classes, game = work / 'classes', work / 'game.jar'
		classes.mkdir()
		shapes._run(['javac', '-nowarn', '-proc:none', '-d', classes, '-cp', asm, shapes.SOURCES / 'Pub.java'], work)
		shapes._run(['java', '-cp', f'{classes}:{asm}', 'Pub', game, patched, client], work)
		with zipfile.ZipFile(framed[-1]) as mod:
			nested = [n for n in mod.namelist() if n.startswith('META-INF/jarjar/caffeine')]
			mod.extractall(work, nested)
		mods = [p for g in ('create-1.19.2-*.jar', 'copycats-*.jar') for p in (ROOT / 'mods').glob(g)]
		shutil.copy(own[-1], work / 'own.jar')   # a build beside this test replaces the jar
		path = ':'.join(map(str, [game, *others, framed[-1], work / 'own.jar', *(work / n for n in nested), *mods]))
		sources = [s for s in shapes.SOURCES.rglob('*.java') if s.name not in ('Pub.java', 'FramedDump.java')]
		shapes._run(['javac', '-nowarn', '-proc:none', '-d', classes, '-cp', path, *sources, ROOT / 'tools/frames_test/framed/ShapeRulesTest.java'], work)
		done = subprocess.run(['java', '-cp', f'{classes}:{path}', 'ShapeRulesTest', *sys.argv[1:]], cwd=work, capture_output=True, text=True, timeout=300)
	out = re.sub(r'\x1b\[[0-9;]*m', '', done.stdout)   # the game's logger can leave its color reset before our line
	lines = [l for l in out.splitlines() if l.startswith(('FAIL', 'ALL', 'info')) or l.endswith('FAILED')]
	print('\n'.join(lines) if lines else (done.stdout + done.stderr)[-2500:])
	return 0 if any(l.startswith('ALL ') for l in lines) else 1


if __name__ == '__main__':
	sys.exit(main())
