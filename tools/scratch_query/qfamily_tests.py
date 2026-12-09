#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Offline tests of the test family tags (qfamily.py, plan_test_families.md). No game."""
import os
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import qfamily  # noqa: E402
import qrows  # noqa: E402
import qrun  # noqa: E402

FAILS = []


def ok(cond, name):
	print('%s  %s' % ('ok  ' if cond else 'FAIL', name))
	if not cond:
		FAILS.append(name)


BATCH = """# test batch
@@section 1
@@title Two rows, [raspberry_pie.md](../../raspberry_pie.md)
@@family server/player/food
@@feature raspberry_pie
@@table

## SQ-ZZT-01 | eat a pie
@group A
> pbot spawn qa 0 -60 0
> pbot eat qa minecraft:pumpkin_pie
expect done=1

## SQ-ZZT-02 | pie recipe
@family server/data/food
> cdevtest recipes minecraft:pumpkin_pie
expect done=1

@@section 2
@@title Untagged

## SQ-ZZT-03 | place a crop
> setblock 0 -60 0 minecraft:wheat
> cdevtest randomtick 0 -60 0 0 -60 0 20
expect done=1

## CQ-ZZT-04 | JEI page of the pie
@client true
look the JEI page shows the pie

## SQ-ZZT-05 | gone
@superseded by SQ-ZZT-01
"""


def main():
	# tree
	ok(qfamily.valid('server/player/food') == '', 'valid: server/player/food')
	ok(qfamily.valid('server/worldgen/structures') == '', 'valid: worldgen leaf')
	ok(qfamily.valid('server/nether/player') == '', 'valid: dimension then method')
	ok(qfamily.valid('server/perf') == '', 'valid: perf has no third level')
	ok(qfamily.valid('server/player') != '', 'invalid: player needs a domain')
	ok(qfamily.valid('server/worldgen/food') != '', 'invalid: worldgen takes leaves, not domains')
	ok(qfamily.valid('server/perf/food') != '', 'invalid: perf takes no third level')
	ok(qfamily.valid('lan/data/food') != '', 'invalid: side')
	ok(qfamily.valid('server/data/food/extra') != '', 'invalid: four levels')
	# matching
	ok(qfamily.matches('server/player/food', 'server/player'), 'match: path prefix')
	ok(not qfamily.matches('server/playerx/food', 'server/player'), 'match: no partial word')
	ok(qfamily.matches('client/jei/food', '*/*/food'), 'match: glob')
	ok(qfamily.matches('server/perf', 'server/*'), 'match: glob one level')
	ok(not qfamily.matches('server/data/food', 'client'), 'match: other side')
	with tempfile.TemporaryDirectory() as d:
		p = os.path.join(d, 'ZZT.qb')
		Path(p).write_text(BATCH)
		rows = {r['id']: r for r in qrun.parse(p)}
		ok(rows['SQ-ZZT-01']['meta'].get('family') == 'server/player/food', 'parse: section family')
		ok(rows['SQ-ZZT-02']['meta'].get('family') == 'server/data/food', 'parse: row override')
		ok(rows['SQ-ZZT-02']['meta'].get('feature') == 'raspberry_pie', 'parse: section feature kept')
		ok(not rows['SQ-ZZT-03']['meta'].get('family'), 'parse: new section resets tags')
		ok(qfamily.row_matches(rows['SQ-ZZT-01']['meta'], 'server/player', 'raspberry_pie'), 'select: family and feature')
		ok(not qfamily.row_matches(rows['SQ-ZZT-02']['meta'], 'server/player'), 'select: override wins')
		ok(not qfamily.row_matches(rows['SQ-ZZT-05']['meta']), 'select: superseded never')
		f = qrows.load(p)
		eff = {r['id']: qrows.effective(sec, r) for sec in f['sections'] for k, r in sec['items'] if k == 'row'}
		ok(eff['SQ-ZZT-01'].get('family') == 'server/player/food', 'qrows: section default')
		ok(eff['SQ-ZZT-02'].get('family') == 'server/data/food', 'qrows: row override')
		lint = qfamily.lint_rows(list(rows.values()))
		codes = {(x[2], x[0], x[1]) for x in lint}
		ok(('SQ-ZZT-03', 'E', 'family') in codes, 'lint: untagged row is E')
		ok(not any(x[2] == 'SQ-ZZT-05' for x in lint), 'lint: superseded row skipped')
		ok(not any(x[2] in ('SQ-ZZT-01', 'SQ-ZZT-02') for x in lint), 'lint: tagged rows clean')
		# suggest and fill
		sc = {r['id']: r for r in qfamily.scan(p)}
		ok(qfamily.suggest(sc['SQ-ZZT-03'])[0] == 'server/blocks/farming', 'suggest: placed crop -> blocks/farming')
		ok(qfamily.suggest(sc['CQ-ZZT-04'])[0].startswith('client/jei/'), 'suggest: client JEI row')
		edits = qfamily.plan_fill(p, {})
		ok(all(t in ('SQ-ZZT-03', 'CQ-ZZT-04', '2') for _, _, _, t in edits), 'fill: only untagged rows and sections')
		qfamily.apply_edits(p, edits)
		after = {r['id']: r for r in qrun.parse(p)}
		ok(after['SQ-ZZT-03']['meta'].get('family') and after['CQ-ZZT-04']['meta'].get('family'), 'fill: rows tagged')
		ok(after['SQ-ZZT-01']['meta'].get('family') == 'server/player/food', 'fill: existing tags kept')
		ok(not any(x[0] == 'E' for x in qfamily.lint_rows(list(after.values()))), 'fill: lint clean after')
		ok(qfamily.plan_fill(p, {}) == [], 'fill: second run adds nothing')
		ok(len(qrun.parse(p)) == 5, 'fill: rows unchanged in number')
	print('qfamily tests: %d failed' % len(FAILS))
	return 1 if FAILS else 0


if __name__ == '__main__':
	sys.exit(main())
