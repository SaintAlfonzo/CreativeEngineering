#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Render a crafting recipe in the Engineer's GUI crafting table screen, or one item icon, as a PNG for review.

    python3 tools/render_recipe.py creativedelight:shaped/ancient_roll --pattern " A ,RCR,KKK" \\
        --key A=quark:ancient_fruit,R=farmersdelight:cooked_rice,C=minecraft:chorus_flower,K=minecraft:dried_kelp
    python3 tools/render_recipe.py --output roll_delight:ancient_roll      # every crafting recipe that makes it
    python3 tools/render_recipe.py --item roll_delight:ancient_roll --scale 8
    python3 tools/render_recipe.py ... --full                              # whole screen with the inventory

A render for review, not a texture: it only composes existing art and writes under feature_writeup/renders/
(-o to change). Nothing is written into any assets folder.

Recipe sources, first hit wins:
  1. kubejs/exported/food/recipes.json (/dumpfood): every recipe the game had loaded. Shaped rows carry w, h and grid
     since 2026-12-09; older dumps only list the non-blank ingredients, so a shaped recipe needs a fresh /dumpfood,
     --pattern/--key, or a recipe JSON (2).
  2. A recipe JSON in the data folders: kubejs/data, mod jars (bundled jars too), vanilla.
  3. --pattern and --key alone (no recipe id needed).
An ingredient that is a tag or a list shows its first item (tags from kubejs/exported/tags/item_tags.json);
--pick '#forge:nuggets/gold=minecraft:gold_nugget' overrides the choice.

Art, highest priority first (as the client stacks it): the file/ resource packs in options.txt order (last = top),
kubejs/assets, mod jars and their bundled jars, the *_upstream donor jars, vanilla. Item models are followed
through their parents: generated items draw their layers flat; block models draw their cuboid elements in the
inventory view from the model's display.gui rotation (vanilla block/block [30, 225, 0]: top, east face on the left,
north face on the right; top lit, left side 80 percent, right side 60 percent), without
element rotations, tints or builtin entity renderers (those fall back to the particle texture, flat).
Output is integer scale only (nearest neighbor).
"""
import argparse
import io
import json
import math
import re
import sys
import zipfile
from functools import lru_cache
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import pack_paths as P  # noqa: E402

ROOT = P.INSTANCE
OUT_DIR = ROOT / 'feature_writeup' / 'renders'
DUMP = ROOT / 'kubejs/exported/food/recipes.json'
ITEM_TAGS = ROOT / 'kubejs/exported/tags/item_tags.json'
GUI_PACK = 'Engineers_GUIs_1.18.2_v.01.0.zip'
GUI_TEX = 'assets/minecraft/textures/gui/container/crafting_table.png'
FONT_TEX = 'assets/minecraft/textures/font/ascii.png'

# crafting_table.png layout (vanilla CraftingScreen, which the pack keeps)
GUI_W, GUI_H, GUI_TOP_H = 176, 166, 83  # top part: down to the inventory plaque
GRID_X, GRID_Y, SLOT = 30, 17, 18
OUT_X, OUT_Y = 124, 35
TITLE_X, TITLE_Y = 28, 6
INV_X, INV_Y = 8, 72

notes = []
used = {}  # texture id -> source label, for --sources


def note(msg):
	if msg not in notes:
		notes.append(msg)


# ── asset sources ────────────────────────────────────────────────────────────

class Source:
	"""One zip or folder; get(path) -> bytes or None."""

	def __init__(self, label, zf=None, folder=None):
		self.label, self.zf, self.folder = label, zf, folder
		self.names = set(zf.namelist()) if zf else None

	def get(self, path):
		if self.zf is not None:
			return self.zf.read(path) if path in self.names else None
		p = self.folder / path
		return p.read_bytes() if p.is_file() else None


def _zip_source(path, label=None):
	try:
		return Source(label or path.name, zipfile.ZipFile(path))
	except (zipfile.BadZipFile, OSError):
		return None


def _jar_and_nested(path):
	out = []
	src = _zip_source(path)
	if not src:
		return out
	out.append(src)
	for n in sorted(src.names):
		if n.startswith('META-INF/jarjar/') and n.endswith('.jar'):
			try:
				out.append(Source(f'{path.name}!{n.rsplit("/", 1)[-1]}', zipfile.ZipFile(io.BytesIO(src.zf.read(n)))))
			except zipfile.BadZipFile:
				pass
	return out


@lru_cache(maxsize=None)
def sources():
	"""Every art and data source, highest priority first."""
	out = []
	m = re.search(r'^resourcePacks:(.*)$', (ROOT / 'options.txt').read_text(errors='replace'), re.M)
	packs = json.loads(m.group(1)) if m else []
	for name in reversed(packs):
		if name.startswith('file/'):
			p = ROOT / 'resourcepacks' / name[5:]
			s = _zip_source(p) if p.is_file() else (Source(p.name, folder=p) if p.is_dir() else None)
			if s:
				out.append(s)
	out.append(Source('kubejs', folder=ROOT / 'kubejs'))
	for j in sorted(P.MODS.glob('*.jar')):
		out += _jar_and_nested(j)
	# upstream/oceanic_delight: Creative Delight reads its art from there; the other jars in upstream/ hold blocks of newer versions
	for j in sorted(ROOT.glob('*_upstream/*.jar')) + sorted((ROOT / 'upstream').glob('oceanic_delight-*.jar')):
		out += _jar_and_nested(j)
	v = P.vanilla_jar()
	if v:
		s = _zip_source(v, 'vanilla')
		if s:
			out.append(s)
	return out


@lru_cache(maxsize=None)
def asset(path):
	for s in sources():
		b = s.get(path)
		if b is not None:
			return b, s.label
	return None, None


def res_path(rid, kind, ext):
	ns, _, p = rid.partition(':') if ':' in rid else ('minecraft', '', rid)
	return f'assets/{ns}/{kind}/{p}.{ext}'


@lru_cache(maxsize=None)
def texture(rid):
	b, label = asset(res_path(rid, 'textures', 'png'))
	used[rid if ':' in rid else 'minecraft:' + rid] = label or 'MISSING'
	if b is None:
		note(f'missing texture {rid} (drawn as a magenta check)')
		im = Image.new('RGBA', (16, 16), (0, 0, 0, 255))
		for y in range(16):
			for x in range(16):
				if (x // 8 + y // 8) % 2 == 0:
					im.putpixel((x, y), (248, 0, 248, 255))
		return im
	im = Image.open(io.BytesIO(b)).convert('RGBA')
	if im.height > im.width:  # animated strip: first frame
		im = im.crop((0, 0, im.width, im.width))
	return im


# ── models ───────────────────────────────────────────────────────────────────

def load_model(rid):
	"""(textures, elements, generated, chain, gui display) after following parents."""
	textures, elements, generated, chain, gui = {}, None, False, [], None
	cur = rid
	while cur and len(chain) < 20:
		cur = cur if ':' in cur else 'minecraft:' + cur
		chain.append(cur)
		if cur in ('minecraft:builtin/generated',):
			generated = True
			break
		if cur == 'minecraft:builtin/entity':
			note(f'{rid}: builtin entity renderer, drawn flat from its particle texture')
			break
		b, _ = asset(res_path(cur, 'models', 'json'))
		if b is None:
			note(f'missing model {cur}')
			break
		try:
			j = P.loads_lenient(b.decode('utf-8', 'replace'))
		except ValueError:
			note(f'unreadable model {cur}')
			break
		for k, v in (j.get('textures') or {}).items():
			textures.setdefault(k, v)
		if gui is None and (j.get('display') or {}).get('gui'):
			gui = j['display']['gui']
		if elements is None and j.get('elements'):
			elements = j['elements']
		if j.get('loader'):
			note(f'{rid}: custom model loader {j["loader"]} ignored')
		cur = j.get('parent')
	return textures, elements, generated, chain, gui or {}


def resolve_tex(textures, ref, depth=0):
	while isinstance(ref, str) and ref.startswith('#') and depth < 10:
		ref = textures.get(ref[1:])
		depth += 1
	return ref if isinstance(ref, str) and not ref.startswith('#') else None


def item_kind(item):
	_, elements, generated, _, _ = load_model(item_model_id(item))
	return 'flat' if generated or not elements else 'block'


def item_model_id(item):
	ns, _, p = item.partition(':')
	return f'{ns}:item/{p}'


def render_item(item, px):
	"""Icon of `item` as an RGBA image px x px (px = 16 * scale)."""
	textures, elements, generated, chain, gui = load_model(item_model_id(item))
	if generated or not elements:
		layers = []
		i = 0
		while f'layer{i}' in textures:
			t = resolve_tex(textures, textures[f'layer{i}'])
			if t:
				layers.append(t)
			i += 1
		if not layers:
			t = resolve_tex(textures, textures.get('particle', '')) if textures else None
			layers = [t] if t else []
		if not layers:
			note(f'{item}: no layers or elements found (model chain {" -> ".join(chain)})')
			layers = ['minecraft:missingno']
		out = Image.new('RGBA', (px, px))
		for t in layers:
			out.alpha_composite(texture(t).resize((px, px), Image.NEAREST))
		return out
	return render_block(textures, elements, gui, px)


def _rot(p, pitch, yaw):
	"""Model space (0..16) -> view space (x right, y up, z toward the viewer), as the gui display rotation
	[pitch, yaw, 0] turns it (ortho). Vanilla block/block is [30, 225, 0]: top, east face left, north face right."""
	x, y, z = p[0] - 8, p[1] - 8, p[2] - 8
	a = math.radians(yaw)  # Forge GUI: R = Rx(pitch) Ry(yaw), then y flipped for the screen
	xr = x * math.cos(a) + z * math.sin(a)
	zr = -x * math.sin(a) + z * math.cos(a)
	b = math.radians(pitch)
	yr = y * math.cos(b) - zr * math.sin(b)
	zz = y * math.sin(b) + zr * math.cos(b)
	return xr, yr, zz


NORMALS = {'up': (0, 1, 0), 'down': (0, -1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'west': (-1, 0, 0),
	'east': (1, 0, 0)}


def render_block(textures, elements, gui, px):
	ss = 4  # supersample, then shrink with nearest to keep the pixel look
	size = px * ss
	pitch, yaw = (gui.get('rotation') or [30, 225, 0])[:2]
	gscale = (gui.get('scale') or [0.625])[0]
	k = size / 16 * gscale  # vanilla gui display scale 0.625: a full block spans about 14 of the 16 px
	out = Image.new('RGBA', (size, size))

	def rot(p):
		return _rot(p, pitch, yaw)

	def scr(p):
		xr, yr, _ = rot(p)
		return (size / 2 + xr * k, size / 2 - yr * k)

	def light(fname):
		nx, ny, nz = rot([8 + v for v in NORMALS[fname]])  # rot() centers on 8, so this is the turned normal
		if nz <= 1e-6:
			return None  # faces away from the viewer
		if fname == 'up':
			return 1.0
		if fname == 'down':
			return 0.5
		return 0.8 if nx < 0 else 0.6

	order = sorted(elements, key=lambda e: rot([(e['from'][i] + e['to'][i]) / 2 for i in range(3)])[2])
	for e in order:
		if e.get('rotation') and e['rotation'].get('angle'):
			note('element rotations ignored')
		(x1, y1, z1), (x2, y2, z2) = e['from'], e['to']
		faces = e.get('faces') or {}
		# per face: (u0,v0) corner, +u corner, +v corner in model space, default uv (vanilla conventions)
		geo = {
			'up': ((x1, y2, z1), (x2, y2, z1), (x1, y2, z2), [x1, z1, x2, z2]),
			'down': ((x1, y1, z2), (x2, y1, z2), (x1, y1, z1), [x1, 16 - z2, x2, 16 - z1]),
			'north': ((x2, y2, z1), (x1, y2, z1), (x2, y1, z1), [16 - x2, 16 - y2, 16 - x1, 16 - y1]),
			'south': ((x1, y2, z2), (x2, y2, z2), (x1, y1, z2), [x1, 16 - y2, x2, 16 - y1]),
			'west': ((x1, y2, z1), (x1, y2, z2), (x1, y1, z1), [z1, 16 - y2, z2, 16 - y1]),
			'east': ((x2, y2, z2), (x2, y2, z1), (x2, y1, z2), [16 - z2, 16 - y2, 16 - z1, 16 - y1]),
		}
		for fname, f in faces.items():
			if fname not in geo or light(fname) is None:
				continue
			t = resolve_tex(textures, f.get('texture', ''))
			if not t:
				continue
			o, pu, pv, duv = geo[fname]
			uv = f.get('uv') or duv
			tex = texture(t)
			ts = tex.width / 16
			u1, v1, u2, v2 = [c * ts for c in uv]
			if f.get('rotation'):
				note('face uv rotations ignored')
			# crop the uv rect (flip if reversed)
			cu1, cu2, cv1, cv2 = min(u1, u2), max(u1, u2), min(v1, v2), max(v1, v2)
			crop = tex.crop((int(cu1), int(cv1), max(int(cu1) + 1, int(math.ceil(cu2))), max(int(cv1) + 1, int(math.ceil(cv2)))))
			if u2 < u1:
				crop = crop.transpose(Image.FLIP_LEFT_RIGHT)
			if v2 < v1:
				crop = crop.transpose(Image.FLIP_TOP_BOTTOM)
			shade = light(fname)
			if shade < 1:
				r, g, b, a = crop.split()
				r, g, b = (c.point(lambda v, l=shade: int(v * l)) for c in (r, g, b))
				crop = Image.merge('RGBA', (r, g, b, a))
			P0, PU, PV = scr(o), scr(pu), scr(pv)
			ax, ay = PU[0] - P0[0], PU[1] - P0[1]
			bx, by = PV[0] - P0[0], PV[1] - P0[1]
			det = ax * by - ay * bx
			if abs(det) < 1e-6:
				continue
			cw, ch = crop.size
			# dest (X,Y) -> (s,t) in 0..1 -> source (s*cw, t*ch)
			ia, ib, ic, id_ = by / det, -bx / det, -ay / det, ax / det
			data = (ia * cw, ib * cw, -(ia * P0[0] + ib * P0[1]) * cw,
				ic * ch, id_ * ch, -(ic * P0[0] + id_ * P0[1]) * ch)
			layer = crop.transform((size, size), Image.AFFINE, data, resample=Image.NEAREST)
			# transform samples outside the crop as clamped edges in some PIL builds: mask to the parallelogram
			mask = Image.new('L', (size, size))
			ImageDraw.Draw(mask).polygon([P0, PU, (PU[0] + bx, PU[1] + by), PV], fill=255)
			la = layer.split()[3]
			layer.putalpha(ImageChops.multiply(la, mask))
			out.alpha_composite(layer)
	return out.resize((px, px), Image.NEAREST)


# ── font (vanilla ascii.png) ─────────────────────────────────────────────────

@lru_cache(maxsize=None)
def font():
	b, _ = asset(FONT_TEX)
	return Image.open(io.BytesIO(b)).convert('RGBA') if b else None


def glyph(ch):
	f = font()
	c = ord(ch)
	if f is None or c > 255:
		return None, 6
	cw = f.width // 16
	g = f.crop(((c % 16) * cw, (c // 16) * cw, (c % 16 + 1) * cw, (c // 16 + 1) * cw))
	if ch == ' ':
		return None, 4
	cols = [x for x in range(cw) if any(g.getpixel((x, y))[3] for y in range(cw))]
	w = (max(cols) + 1) if cols else 0
	return g.crop((0, 0, max(w, 1), cw)), w + 1


def text_width(s):
	return sum(glyph(c)[1] for c in s) - 1


def draw_text(img, s, x, y, color, shadow=False):
	"""Draw s at gui pixel (x, y) on a 1x image."""
	for ch in s:
		g, adv = glyph(ch)
		if g is not None:
			for dx, col in ((1, tuple(int(c * 0.25) for c in color)),) if shadow else ():
				tinted = Image.new('RGBA', g.size, col + (255,))
				tinted.putalpha(g.split()[3])
				img.alpha_composite(tinted, (x + dx, y + dx))
			tinted = Image.new('RGBA', g.size, color + (255,))
			tinted.putalpha(g.split()[3])
			img.alpha_composite(tinted, (x, y))
		x += adv


# ── recipes ──────────────────────────────────────────────────────────────────

@lru_cache(maxsize=None)
def dump_rows():
	if not DUMP.is_file():
		return []
	return json.loads(DUMP.read_text())['recipes']


@lru_cache(maxsize=None)
def item_tags():
	return json.loads(ITEM_TAGS.read_text()) if ITEM_TAGS.is_file() else {}


def pick_item(ing, picks):
	"""Ingredient JSON (str or parsed) -> (item id or None, label for notes)."""
	if ing in ('', None):
		return None
	if isinstance(ing, str):
		s = ing.strip()
		if s.startswith('{') or s.startswith('['):
			ing = json.loads(s)
		elif s.startswith('#'):
			ing = {'tag': s[1:]}
		else:
			return picks.get(s, s)
	if isinstance(ing, list):
		return pick_item(ing[0], picks) if ing else None
	if 'children' in ing:
		return pick_item(ing['children'], picks)
	if 'item' in ing:
		return picks.get(ing['item'], ing['item'])
	if 'tag' in ing:
		t = ing['tag']
		if '#' + t in picks:
			return picks['#' + t]
		items = item_tags().get(t) or []
		if not items:
			note(f'tag #{t} has no items in the tag dump')
			return None
		first = next((i for i in items if i.startswith('minecraft:')), items[0])
		note(f'tag #{t} shown as {first} (--pick "#{t}=<item>" to change)')
		return first
	if 'base' in ing:  # forge:difference / intersection style
		return pick_item(ing['base'], picks)
	note(f'unknown ingredient {json.dumps(ing)[:80]}')
	return None


def data_recipe(rid):
	ns, _, p = rid.partition(':')
	path = f'data/{ns}/recipes/{p}.json'
	for s in [Source('kubejs', folder=ROOT / 'kubejs')] + list(sources()):
		b = s.get(path)
		if b is not None:
			return P.loads_lenient(b.decode('utf-8', 'replace'))
	return None


def grid_from_json(j, picks):
	"""Vanilla-format recipe JSON -> (cells[9], (output id, count), type)."""
	typ = j.get('type', '')
	res = j.get('result') or j.get('output') or {}
	out = (res, 1) if isinstance(res, str) else (res.get('item'), res.get('count', 1))
	cells = [None] * 9
	if 'pattern' in j:
		key = j.get('key', {})
		for r, row in enumerate(j['pattern']):
			for c, ch in enumerate(row):
				if ch != ' ':
					cells[r * 3 + c] = pick_item(key.get(ch), picks)
	else:
		for n, ing in enumerate((j.get('ingredients') or [])[:9]):
			cells[n] = pick_item(ing, picks)
	return cells, out, typ


def grid_from_dump(row, picks):
	cells = [None] * 9
	out = (row['out'][0]['id'], row['out'][0].get('n', 1)) if row.get('out') else (None, 1)
	if row.get('grid'):
		w = row.get('w', 3)
		for n, ing in enumerate(row['grid']):
			cells[(n // w) * 3 + n % w] = pick_item(ing, picks)
		return cells, out
	if 'shaped' in row['type'] and len(row['in']) < 9:
		return None, out  # positions lost in this dump
	for n, ing in enumerate(row['in'][:9]):
		cells[n] = pick_item(ing, picks)
	return cells, out


def grid_from_args(pattern, key, picks):
	keymap = dict(kv.split('=', 1) for kv in key.split(',')) if key else {}
	cells = [None] * 9
	for r, row in enumerate(pattern.split(',')[:3]):
		for c, ch in enumerate(row[:3]):
			if ch != ' ':
				if ch not in keymap:
					sys.exit(f'--pattern letter {ch!r} has no --key entry')
				cells[r * 3 + c] = pick_item(keymap[ch], picks)
	return cells


CRAFTING = re.compile(r'crafting_shaped|crafting_shapeless|shaped|shapeless')


def find_recipes(rid=None, output=None):
	rows = dump_rows()
	if rid:
		return [r for r in rows if r['id'] == rid]
	return [r for r in rows if CRAFTING.search(r['type']) and any(o['id'] == output for o in r.get('out', []))]


# ── composition ──────────────────────────────────────────────────────────────

def gui_texture():
	p = ROOT / 'resourcepacks' / GUI_PACK
	with zipfile.ZipFile(p) as z:
		return Image.open(io.BytesIO(z.read(GUI_TEX))).convert('RGBA')


def compose(cells, out, scale, full, title):
	gui = gui_texture().crop((0, 0, GUI_W, GUI_H if full else GUI_TOP_H))
	if title:
		draw_text(gui, title, TITLE_X, TITLE_Y, (0x40, 0x40, 0x40))
	draw_text(gui, 'Inventory', INV_X, INV_Y, (0x40, 0x40, 0x40))
	img = gui.resize((gui.width * scale, gui.height * scale), Image.NEAREST)
	px = 16 * scale
	slots = [(GRID_X + (n % 3) * SLOT, GRID_Y + (n // 3) * SLOT, cells[n]) for n in range(9)]
	slots.append((OUT_X, OUT_Y, out[0]))
	for x, y, item in slots:
		if item:
			img.alpha_composite(render_item(item, px), (x * scale, y * scale))
	if out[0] and out[1] and out[1] > 1:
		s = str(out[1])
		layer = Image.new('RGBA', (GUI_W, GUI_H if full else GUI_TOP_H))
		draw_text(layer, s, OUT_X + 17 - text_width(s) - 1, OUT_Y + 9, (255, 255, 255), shadow=True)
		img.alpha_composite(layer.resize(img.size, Image.NEAREST))
	return img


def safe_name(s):
	return re.sub(r'[^a-z0-9_.-]+', '_', s.lower()).strip('_')


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0],
		formatter_class=argparse.RawDescriptionHelpFormatter, epilog=__doc__.split('\n', 1)[1])
	ap.add_argument('recipe', nargs='?', help='recipe id, e.g. creativedelight:shaped/ancient_roll')
	ap.add_argument('--output', help='render every crafting recipe whose output is this item')
	ap.add_argument('--item', help='render only this item icon (no GUI)')
	ap.add_argument('--pattern', help='rows separated by commas, e.g. " A ,RCR,KKK" (overrides the recipe grid)')
	ap.add_argument('--key', help='letter=ingredient pairs, e.g. A=quark:ancient_fruit,K=#forge:crops/rice')
	ap.add_argument('--result', help='output item for --pattern without a recipe id; ITEM or ITEM*COUNT')
	ap.add_argument('--pick', action='append', default=[], help='"#tag=item" or "item=item" shown instead')
	ap.add_argument('--scale', type=int, default=4, help='integer scale (default 4; --item default 8)')
	ap.add_argument('--full', action='store_true', help='whole screen including the player inventory')
	ap.add_argument('--title', default='Crafting', help='title on the plaque (default "Crafting"; "" for none)')
	ap.add_argument('--sources', action='store_true', help='list each texture used and the pack or jar it came from')
	ap.add_argument('-o', '--out', help='output png path (default feature_writeup/renders/<name>.png)')
	a = ap.parse_args()
	picks = dict(p.split('=', 1) for p in a.pick)
	OUT_DIR.mkdir(parents=True, exist_ok=True)
	written = []

	if a.item:
		scale = a.scale if '--scale' in sys.argv else 8
		img = render_item(a.item, 16 * scale)
		dst = Path(a.out) if a.out else OUT_DIR / f'item_{safe_name(a.item)}_x{scale}.png'
		img.save(dst)
		written.append((dst, f'{item_kind(a.item)} item'))
	else:
		jobs = []  # (name, cells, out)
		if a.pattern:
			cells = grid_from_args(a.pattern, a.key, picks)
			out = (None, 1)
			if a.result:
				it, _, n = a.result.partition('*')
				out = (it, int(n or 1))
			elif a.recipe:
				rows = find_recipes(a.recipe)
				if rows and rows[0].get('out'):
					out = (rows[0]['out'][0]['id'], rows[0]['out'][0].get('n', 1))
			jobs.append((a.recipe or (out[0] or 'pattern'), cells, out))
		else:
			rows = find_recipes(a.recipe, a.output) if (a.recipe or a.output) else ap.error('give a recipe id, --output, --item or --pattern')
			ids = [r['id'] for r in rows]
			if a.recipe and not rows:
				ids = [a.recipe]
			if not ids:
				sys.exit(f'no crafting recipe found for {a.output}')
			for rid in ids:
				row = next((r for r in rows if r['id'] == rid), None)
				cells = out = None
				if row:
					cells, out = grid_from_dump(row, picks)
				if cells is None:
					j = data_recipe(rid)
					if j:
						cells, out, _ = grid_from_json(j, picks)
				if cells is None and not row:
					msg = f'{rid}: no such recipe in {DUMP.relative_to(ROOT)} or the data folders'
					if a.output:
						note(msg)
						continue
					sys.exit(msg)
				if cells is None:
					msg = (f'{rid}: shaped, but this dump has no grid positions; rerun /dumpfood (dump_food.js keeps the '
						'grid since 2026-12-09) or pass --pattern and --key')
					if a.output:
						note(msg)
						continue
					sys.exit(msg)
				jobs.append((rid, cells, out))
		for name, cells, out in jobs:
			img = compose(cells, out, a.scale, a.full, a.title)
			dst = OUT_DIR / f'recipe_{safe_name(name)}_x{a.scale}.png'
			if a.out:
				dst = Path(a.out) if len(jobs) == 1 else Path(a.out).with_name(f'{Path(a.out).stem}_{safe_name(name)}.png')
			img.save(dst)
			kinds = sorted({f'{c}: {item_kind(c)}' for c in cells + [out[0]] if c})
			written.append((dst, '; '.join(kinds)))
	for dst, what in written:
		try:
			rel = dst.resolve().relative_to(ROOT)
		except ValueError:
			rel = dst
		print(f'wrote {rel}  ({what})')
	if a.sources:
		for t, label in sorted(used.items()):
			print(f'texture {t}: {label}')
	for n in notes:
		print('note:', n)


if __name__ == '__main__':
	main()
