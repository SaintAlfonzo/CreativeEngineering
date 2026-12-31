#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""The Book of Tips' pages (TODO tooltips #29), from the loading screen tips.

    python3 tools/gen_tip_book.py            write kubejs/assets/creativecompat/patchouli_books/book_of_tips/en_us/
    python3 tools/gen_tip_book.py --check    write nothing; exit 1 when a file is out of date or a rule below is broken
    python3 tools/gen_tip_book.py --report   also print the tips per family and in each state

Texts, switches and dimensions come from the shipped tips.json files and version_filter.json (tools/loading_tips_md.py reads
them by the loader's rules); a tip's source mod and family from feature_writeup/todo/leftovers_1_4_0/tip_families.csv. A tip
without a row there stops the run with its id. After any tip edit a rerun is enough.

The book: one category per family (one entry per mod), "Tips by mod" with the same tips, one entry per mod with the topics as
headings, and "Disabled tips" with every tip that has a config switch. An entry's page list has one item per tip, of the type
creativecompat:tip (client/TipPage.java): the game puts as many whole tips on a page as fit, since only it knows which show.
A tip shows while its flag is set: tip_on_<id>, or tip_off_<id> under Disabled tips. Creative Compat's client/TipBook.java
sets them from the loading screens' own check. An entry and a category carry all flags of their tips, so none shows empty, and
no entry outlives its category (Patchouli stops loading a book there). book.json is in Creative Compat's jar
(data/creativecompat/patchouli_books/).
"""
import argparse
import csv
import json
import re
import sys

import loading_tips_md
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
FAMILY_CSV = ROOT / 'feature_writeup/todo/leftovers_1_4_0/tip_families.csv'
OUT = ROOT / 'kubejs/assets/creativecompat/patchouli_books/book_of_tips/en_us'
BOOK_NS = 'creativecompat'

# family (tip_families.csv), icon, shorter heading where the name is wider than a page
FAMILIES = [
	('Basics and Interface', 'minecraft:crafting_table', None),
	('Travel and Maps', 'minecraft:filled_map', None),
	('Seasons, Weather and Temperature', 'minecraft:snowball', 'Seasons and Weather'),
	('Caves and Oceans', 'minecraft:amethyst_shard', None),
	('Farming and Plants', 'minecraft:wheat', None),
	('Cooking and Food', 'minecraft:bread', None),
	('Potions and Brewing', 'minecraft:brewing_stand', None),
	('Animals and Pets', 'minecraft:lead', None),
	('Monsters and Raids', 'minecraft:rotten_flesh', None),
	('Villages and Trading', 'minecraft:emerald', None),
	('Combat and Armor', 'minecraft:iron_chestplate', None),
	('Tools, Enchanting and Magic', 'minecraft:enchanting_table', 'Tools and Magic'),
	('Storage, Jars and Labels', 'minecraft:chest', 'Storage and Labels'),
	('Redstone and Machines', 'minecraft:redstone', None),
	('Building, Decoration and Music', 'minecraft:bricks', 'Building and Music'),
	('The Nether', 'minecraft:netherrack', None),
	('The End', 'minecraft:end_stone', None),
]
BY_MOD = ('Tips by mod', 'minecraft:bookshelf')
BESIDE = ('Beside tooltips', 'minecraft:spyglass')
FEATURE_CSV = ROOT / 'feature_writeup/todo/leftovers_1_4_0/tip_features.csv'
DISABLED = ('Disabled tips', 'minecraft:barrier')
LANDING_BUTTONS = 20	# five rows of four; a sixth row runs off the page (GuiBookLanding.addCategoryButton)

# vanilla items only, so an absent mod cannot break the load; a source not listed gets paper
SOURCE_ICONS = {
	'Vanilla': 'grass_block', 'Another Furniture': 'oak_stairs', 'Applied Cooking': 'smoker', "Barbeque's Delight": 'cooked_beef',
	'Botania': 'allium', 'Comforts': 'white_wool', 'Cooking for Blockheads': 'furnace', 'Create': 'piston',
	'Creative Atmosphere': 'clock', 'Creative Brewing': 'glass_bottle', 'Creative Common': 'book', 'Creative Compat': 'chain',
	'Creative Delight': 'pumpkin_pie', 'Creative Engineering': 'iron_block', 'Creative Equipment': 'iron_sword',
	'Creative Flesh': 'beef', 'Creative Frames': 'item_frame', 'Creative Labels': 'name_tag', 'Creative Loot': 'chest',
	'Creative Magic': 'ender_eye', 'Creative Oxidation': 'copper_block', 'Creative Worldgen': 'oak_sapling',
	'Domestication Innovation': 'bone', 'Etched': 'jukebox', 'Exposure': 'spyglass', "Farmer's Delight": 'carrot',
	'Farming for Blockheads': 'wheat_seeds', 'Forgiving Void': 'ender_pearl', 'Hearth and Harvest': 'egg',
	'Immersive Engineering': 'lightning_rod', 'Immersive Weathering': 'vine', 'Just Enough Items': 'crafting_table',
	'Large Meals': 'cake', 'Minecraft Comes Alive': 'poppy', 'More Mooblooms': 'dandelion', "Nature's Compass": 'compass',
	'Neapolitan': 'cocoa_beans', 'Oceanic Delight': 'cod', 'Quark': 'redstone', 'Roll Delight': 'dried_kelp',
	'Spice of Life: Apple Pie': 'apple', 'Spice of Life: Raspberry Pie': 'sweet_berries', 'Supplementaries': 'lantern',
	'Twigs': 'stick', 'Vintage Delight': 'cooked_porkchop', 'Waystones': 'lodestone',
}
SHORT_SOURCES = {'Spice of Life: Raspberry Pie': 'SoL: Raspberry Pie'}

# Pixel advance of the characters 32 to 126, from the 1.19.2 client jar: the default font (font/ascii.png, headings) and the
# uniform font (font/glyph_sizes.bin, all other text of a Patchouli book)
DEFAULT_FONT = '42466662444626266666666666225656766666666466666666666666666464663666665662653666666646666664247'
UNIFORM_FONT = '41344441224424244344444444223434444444444344444444444444444242442444443443343444444434444442124'
PAGE_WIDTH, LINE_HEIGHT, PAGE_HEIGHT = 116, 9, 156		# GuiBook
TITLE_HEIGHT = 12										# TipPage.FIRST_LINE
PAGE_LINES = (PAGE_HEIGHT - TITLE_HEIGHT) // LINE_HEIGHT - 1			# TipPage.BOTTOM
HEADING_WIDTH = 126										# a centered heading may reach 5 px past both ends of the text
LIST_WIDTH = PAGE_WIDTH - 12 + 4						# GuiButtonEntry: the icon; 4 px of the margin are free
KEY_WIDTH = 60											# room for a key's name, as "Left Control"
BULLET, BULLET_WIDTH = '$(li)', 14						# the indent, the dot and its space, rounded up


def fail(message):
	sys.exit(f'gen_tip_book: {message}')


def slug(name):
	return re.sub(r'[^a-z0-9]+', '_', name.lower().replace("'", '')).strip('_')


def width(text, font):
	return sum(int(font[ord(c) - 32]) if 32 <= ord(c) < 127 else 9 for c in text)


# ---- texts

def tip_text(tip):
	"""The tip as Patchouli text: key names as $(k:...), the fallback text where a config value would stand."""
	text = tip['text']
	if tip.get('values'):
		text = tip.get('fallback') or fail(f"{tip['id']} shows a config value and has no fallback text")
	for bad in ('$(', '/$', '<br>'):
		if bad in text:
			fail(f"{tip['id']}: '{bad}' is a Patchouli command")
	if ' ' not in text:
		fail(f"{tip['id']}: the text looks like a lang key, which the book cannot show")
	return re.sub(r'\{key:([^{}\s]+)}', r'$(k:\1)', text)


def switches(tip):
	config = tip.get('config', [])
	return [config] if isinstance(config, str) else config


def off_text(tip):
	names = []
	for key in switches(tip):
		file, path = key.split(':', 1)
		section, _, name = path.rpartition('.')
		names.append(f"$(o){f'[{section}] ' if section else ''}{name}$() in {file}.toml")
	return (f"$(#a00)Off:$() {tip_text(tip)}$(br)" + ('Its switch: ' if len(names) == 1 else 'Needs all of these on:$(br)')
			+ '$(br)'.join(names))


def lines(text):
	"""How many lines the text takes in the book (TextLayouter): breaks after spaces and hyphens, long words cut."""
	count = 0
	for paragraph in text.replace('$(br2)', '\n\n').replace('$(br)', '\n').split('\n'):
		paragraph = re.sub(r'\$\(k:[^)]*\)', '\0', paragraph).replace(BULLET, '\1')
		paragraph = re.sub(r'\$\([^)]*\)', '', paragraph)
		used, count = 0, count + 1
		for word in re.findall(r'[^ -]*[ -]*', paragraph):
			size = lambda part: sum({'\0': KEY_WIDTH, '\1': BULLET_WIDTH}.get(c) or width(c, UNIFORM_FONT) for c in part)
			if used and used + size(word.rstrip()) > PAGE_WIDTH:
				used, count = 0, count + 1
			used += size(word)
			while used - size(word) + size(word.rstrip()) > PAGE_WIDTH:
				used, count = used - PAGE_WIDTH, count + 1
	return count


# ---- book

def pages(tip, state, title, topic):
	"""The tip as an item of an entry's page list."""
	text = BULLET + (off_text(tip) if state == 'off' else tip_text(tip))
	if lines(text) + bool(topic) > PAGE_LINES:
		fail(f"{tip['id']}: {lines(text)} lines, a page has {PAGE_LINES}: shorten the tip")
	return [{'type': f'{BOOK_NS}:tip', 'flag': f"tip_{state}_{tip['id']}", 'title': title, **({'topic': topic} if topic else {}), 'text': text}]


def any_flag(all_pages):
	flags = list(dict.fromkeys(f for p in all_pages for f in p['flag'].lstrip('|').split(',')))
	return flags[0] if len(flags) == 1 else '|' + ','.join(flags)


def build(tips, families, things):
	"""{path below en_us: json object}"""
	out = {}

	def category(name, heading, icon, order, description, entries):
		"""entries: [(name, slug, icon, order, pages)]"""
		folder = slug(name)
		if width(heading, DEFAULT_FONT) > HEADING_WIDTH:
			fail(f"heading '{heading}' is {width(heading, DEFAULT_FONT)} px wide, over {HEADING_WIDTH}: give it a shorter one")
		out[f'categories/{folder}.json'] = {'name': heading, 'description': description, 'icon': icon, 'sortnum': order,
				'flag': any_flag([p for e in entries for p in e[4]])}
		for title, file, item, number, content in entries:
			if width(title, UNIFORM_FONT) > LIST_WIDTH:
				fail(f"entry '{title}' is {width(title, UNIFORM_FONT)} px wide, over {LIST_WIDTH}: add it to SHORT_SOURCES")
			for page in content:
				if width(page['title'], DEFAULT_FONT) > HEADING_WIDTH:
					fail(f"page heading '{page['title']}' is wider than {HEADING_WIDTH} px: add a shorter one")
			out[f'entries/{folder}/{file}.json'] = {'name': title, 'icon': item, 'category': f'{BOOK_NS}:{folder}',
					'sortnum': number, 'read_by_default': True, 'flag': any_flag(content),
					'pages': content}

	def by_source(selected, state, title, topic=lambda tip: ''):
		"""One entry per mod: Vanilla first, then by name."""
		found = {}
		for tip in selected:
			found.setdefault(families[tip['id']]['source'], []).extend(pages(tip, state, title(tip), topic(tip)))
		return [(('Off: ' if state == 'off' else '') + SHORT_SOURCES.get(s, s), slug(s), f"minecraft:{SOURCE_ICONS.get(s, 'paper')}",
				 0 if s == 'Vanilla' else 1, content) for s, content in sorted(found.items())]

	source = lambda tip: SHORT_SOURCES.get(families[tip['id']]['source'], families[tip['id']]['source'])
	heading = {name: short or name for name, _, short in FAMILIES}
	order_of = {name: number for number, (name, _, _) in enumerate(FAMILIES)}
	for order, (name, icon, _) in enumerate(FAMILIES):
		selected = [t for t in tips if families[t['id']]['family'] == name]
		if not selected:
			fail(f"family '{name}' has no tip left: remove it from FAMILIES")
		category(name, heading[name], icon, order, f'{name}.$(br2)One chapter per mod.', by_source(selected, 'on', source))
	category(BY_MOD[0], BY_MOD[0], BY_MOD[1], len(FAMILIES), 'Every tip again, one chapter per mod, sorted by topic.',
			 by_source(sorted(tips, key=lambda tip: order_of[families[tip['id']]['family']]), 'on', source,
					   lambda tip: heading[families[tip['id']]['family']]))
	beside = []
	for name, icon, short in FAMILIES:
		features = {}
		for tip in tips:
			if families[tip['id']]['family'] == name:
				feature = families[tip['id']].get('feature') or fail(f"{tip['id']}: no feature in {FAMILY_CSV.name}")
				features.setdefault(feature, []).append(tip)
		content = []
		for feature, selected in sorted(features.items()):
			topic = feature[0].upper() + feature[1:]
			own = [p for tip in selected for p in pages(tip, 'on', heading[name], topic)]
			flag = any_flag(own)
			content += own + [{'type': f'{BOOK_NS}:tip', 'flag': flag, 'title': heading[name], 'topic': topic,
							   'beside': ref, 'text': ref} for ref in things.get(feature, [])]
		beside.append((heading[name], slug(name), icon, order_of[name], content))
	category(BESIDE[0], BESIDE[0], BESIDE[1], len(FAMILIES) + 2,
			 'The tips of each feature, with the tooltips and descriptions the game shows for its things.', beside)
	category(DISABLED[0], DISABLED[0], DISABLED[1], len(FAMILIES) + 1,
			 'Tips of features that are off in the configs, each with its switch.$(br2)To leave them out of the book, set '
			 '$(o)[tip_book] showDisabled$() to false in creativecommon-client.toml.',
			 by_source([t for t in tips if switches(t)], 'off', lambda tip: 'Switched off'))
	if len(FAMILIES) + 3 > LANDING_BUTTONS:
		fail(f'{len(FAMILIES)} families: the first page has room for {LANDING_BUTTONS - 3}')
	return out


# ---- the book as Patchouli shows it

def shown(book, flags):
	"""[(category file, tip id, state)] of the pages Patchouli shows with these flags set; fails where it would stop."""
	def on(expression):
		return any(f in flags for f in expression.lstrip('|').split(','))
	categories = {f'{BOOK_NS}:{Path(p).stem}' for p, c in book.items() if p.startswith('categories/') and on(c['flag'])}
	filled, out = set(), []
	for path, entry in book.items():
		if not path.startswith('entries/') or not on(entry['flag']):
			continue
		if entry['category'] not in categories:
			fail(f"{path} shows while its category does not: Patchouli would stop loading the book")
		visible = [p for p in entry['pages'] if 'beside' not in p and on(p['flag'])]
		if not visible:
			fail(f'{path} shows without a page')
		filled.add(entry['category'])
		for flag in dict.fromkeys(f for p in visible for f in p['flag'].lstrip('|').split(',') if f in flags):
			state, tid = re.fullmatch(r'tip_(on|off)_(.*)', flag).groups()
			if entry['category'] != f'{BOOK_NS}:{slug(BESIDE[0])}':
				out.append((entry['category'].split(':')[1], tid, state))
	if categories - filled:
		fail(f'empty categories: {sorted(categories - filled)}')
	return out


STATES = [	# name, dimensions visited, switches on, showDisabled
	('new player', False, True, True),
	('Nether and End visited', True, True, True),
	('every switch off', True, False, True),
	('every switch off, showDisabled off', True, False, False),
	('every switch off, new player', False, False, True),
]


def check_states(book, tips):
	"""Every tip in its family and under its mod while on, once under Disabled tips while off, nowhere before the visit."""
	result = []
	for name, visited, switched_on, show_disabled in STATES:
		flags, expected = set(), 0
		for tip in tips:
			if tip.get('dimension') and not visited:
				continue
			if switches(tip) and not switched_on:
				if show_disabled:
					flags.add(f"tip_off_{tip['id']}")
					expected += 1
			else:
				flags.add(f"tip_on_{tip['id']}")
				expected += 2
		found = shown(book, flags)
		if len(found) != expected or len(set(found)) != expected:
			fail(f'{name}: {len(found)} tips shown, {expected} expected')
		result.append((name, found))
	return result


def main():
	ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
	ap.add_argument('--check', action='store_true')
	ap.add_argument('--report', action='store_true')
	args = ap.parse_args()
	files = [f for _, _, pack in loading_tips_md.load_packs() for f in pack]
	tips = list(loading_tips_md.effective_tips(files).values())
	with open(FAMILY_CSV, encoding='utf-8', newline='') as fh:
		families = {row['id']: row for row in csv.DictReader(fh)}
	missing = [t['id'] for t in tips if t['id'] not in families]
	if missing:
		fail(f'no family in {FAMILY_CSV.relative_to(ROOT)} for: ' + ', '.join(missing))
	known = {name for name, _, _ in FAMILIES}
	for tip in tips:
		if families[tip['id']]['family'] not in known:
			fail(f"{tip['id']}: unknown family '{families[tip['id']]['family']}'")
		if re.search(r'[,&|]', tip['id']):
			fail(f"{tip['id']}: , & and | have a meaning in Patchouli flags")
	unused = sorted(set(families) - {t['id'] for t in tips})
	if unused:
		print(f'note: {len(unused)} rows without a tip: ' + ', '.join(unused))

	things, kinds = {}, ('item', 'effect', 'enchantment')
	with open(FEATURE_CSV, encoding='utf-8', newline='') as fh:
		for row in csv.DictReader(fh):
			if row['kind'] not in kinds:
				fail(f"{FEATURE_CSV.name}: unknown kind '{row['kind']}'")
			things.setdefault(row['feature'], []).append(f"{row['kind']}:{row['id']}")
	stray = sorted(set(things) - {families[t['id']].get('feature') for t in tips})
	if stray:
		fail(f"{FEATURE_CSV.name}: features without a tip: " + ', '.join(stray))
	book = build(tips, families, things)
	states = check_states(book, tips)
	texts = {OUT / path: json.dumps(content, indent='\t', ensure_ascii=False) + '\n' for path, content in book.items()}
	extra = sorted(set(OUT.rglob('*.json')) - set(texts))
	stale = [p for p, text in texts.items() if not p.is_file() or p.read_text(encoding='utf-8') != text]
	if args.report:
		all_pages = [p for path, e in book.items() if path.startswith('entries/') for p in e['pages'] if p['type'] == f'{BOOK_NS}:tip']
		print(f'{len(tips)} tips, {len(all_pages)} times in {sum(p.startswith("entries/") for p in book)} entries; longest '
			  f'{max(lines(p["text"]) for p in all_pages)} of {PAGE_LINES} lines, {sum(lines(p["text"]) for p in all_pages) / len(all_pages):.1f} on average')
		for name, found in states:
			count = {}
			for folder, _, _ in found:
				count[folder] = count.get(folder, 0) + 1
			print(f'{name}: ' + ', '.join(f'{slug(f)} {count.get(slug(f), 0)}' for f in [*(f[0] for f in FAMILIES), BY_MOD[0], DISABLED[0]]))
	if args.check:
		if stale or extra:
			fail(f'{len(stale)} files out of date, {len(extra)} left over (first: {(stale + extra)[0].relative_to(ROOT)}); '
				 'run python3 tools/gen_tip_book.py')
		print(f'ok: {len(tips)} tips, {len(texts)} files')
		return
	for path in extra:
		path.unlink()
	for path in stale:
		path.parent.mkdir(parents=True, exist_ok=True)
		path.write_text(texts[path], encoding='utf-8')
	print(f'{len(tips)} tips in {len(texts)} files: {len(stale)} written, {len(extra)} removed')


if __name__ == '__main__':
	main()
