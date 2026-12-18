#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1218 scope: Testing rows of the run's plans -> test ids, with ids already PASSed after the row's last change
dropped. Built on qbacklog.library / ids_for and qlatest's change-entry rules.

    python3 tools/scratch_query/batches/r1218/scope.py [--json OUT]

Writes perf/runs/r1218/scope.json: per TODO row its plan, tests field, change day, open tiers, and per id the
kind (server / client / owner / missing), file, section and newest verdict.
"""
import csv
import json
import os
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
SQ = HERE.parent.parent
INST = SQ.parent.parent
sys.path.insert(0, str(SQ))
sys.path.insert(0, str(SQ.parent))
import qbacklog  # noqa: E402
import qlatest  # noqa: E402

PLANS = ['plan_finish_off.md', 'plan_creative_atmosphere.md', 'plan_creative_oxidation.md', 'plan_pet_overhaul.md',
		 'plan_curios_inventory.md', 'plan_scratchpad_1214.md', 'plan_bug_session_1216.md', 'plan_dated_fixes.md',
		 'plan_scratch_fixes_1213.md', 'plan_scratch_fixes_1210.md']
# rows the r1218 build phase changes today (run doc section 1): never skipped as passed
BUILT_TODAY = {'temperature #110', 'temperature #132', 'temperature #166', 'temperature #167', 'temperature #168',
			   'misc-gameplay #18', 'mob-and-block-tweaks #17', 'mod-integration #242', 'mob-and-block-tweaks #20',
			   'mob-and-block-tweaks #15', 'mob-and-block-tweaks #16', 'jei-coverage #46', 'mod-integration #244',
			   'texture-tooling #8', 'mod-integration #245', 'pillagers #11'}
# writeup tests whose check already lives in an older row (r1218 row-writer agent, 2026-12-18)
ALIAS = {'CR-47': ['SQ-W3D-13'], 'VB-17': ['SQ-VB-51', 'SQ-VN-18'], 'VB-08': ['SQ-VB-45'], 'CR-34': ['SQ-CR-42'],
		 'OV-18': ['SQ-OV-02']}
# plan ruling ids of plan_creative_atmosphere.md that look like exposure.md / sticky_notes.md test ids
NOT_TESTS = {'EX-10', 'EX-13', 'EX-14', 'EX-16', 'SN-16', 'SN-19'}
OPEN_S, OPEN_C = {'S', 'S~'}, {'C', 'C~'}
LEGACY = re.compile(r'^(?:[A-Z][A-Z0-9-]*\d+[a-z]?[ ,]*)+$')


def change_entry(r):
	"""(day, stamp 'YYYY-MM-DD HH:MM' or '', newer entries text) of the row's newest code-change log entry."""
	ents = [e for e in qlatest.ENTRY.split(r['log']) if re.match(r'2026-\d\d-\d\d', e)]
	for n, e in enumerate(ents):   # newest first
		if not qlatest.RUN_ENTRY.search(e[11:40]) and qlatest.CHANGE.search(e):
			st = re.findall(r'\.(26\d{8})\b', e)
			stamp = max('20%s-%s-%s %s:%s' % (x[:2], x[2:4], x[4:6], x[6:8], x[8:10]) for x in st) if st else ''
			return e[:10], stamp, ' '.join(ents[:n])
	return '', '', ''


def verdicts():
	"""id -> sorted [(time, verdict, run)]."""
	out = {}
	import glob
	for v in glob.glob(str(INST / 'perf/runs/*/*_res/verdicts/*.json')):
		try:
			d = json.load(open(v))
		except (OSError, ValueError):
			continue
		i = (d.get('id') or os.path.basename(v)[:-5]).split()[0]
		t = d.get('ended_at') or d.get('started') or ''
		run = v.split('/perf/runs/')[1].split('/')[0]
		out.setdefault(i, []).append((t, d.get('verdict') or d.get('result') or '?', run))
	for k in out:
		out[k].sort()
	return out


def main(argv):
	todo = list(csv.DictReader(open(INST / 'feature_writeup/todo/todo.csv', encoding='utf-8')))
	lib, ver, cache = qbacklog.library(), verdicts(), {}
	titled = {}
	for key, (p, sec, r, m, good) in lib.items():
		if good:
			for tag in re.findall(r'([a-z][a-z0-9/-]+ #\d+)', r.get('title', '') or ''):
				titled.setdefault(tag, set()).add(key)
	out = []
	for r in todo:
		if r['status'] != 'Testing' or os.path.basename(r['plan']) not in PLANS:
			continue
		toks = set(r['tests'].replace(',', ' ').split())
		legacy = bool(r['tests'].strip()) and bool(LEGACY.match(r['tests'].strip())) and not (toks & {'S', 'C', 'P', 'T', 'M', 'S+', 'C+'})
		s_open = bool(toks & OPEN_S) or legacy
		c_open = bool(toks & OPEN_C) or legacy
		cday, cstamp, newer = ('2026-12-18', '', '') if r['id'] in BUILT_TODAY else change_entry(r)
		ids = {}
		want = qbacklog.ids_for(r, cache) | titled.get(r['id'], set()) | titled.get(qbacklog.short(r['id']), set())
		seen = set()
		while want:
			i = want.pop()
			if i in seen:
				continue
			seen.add(i)
			if i in NOT_TESTS:
				continue
			if i in ALIAS:
				want |= set(ALIAS[i])
				continue
			hit = lib.get(i) or lib.get('SQ-' + i) or lib.get('CQ-' + i)
			if not hit:
				ids[i] = {'kind': 'missing'}
				continue
			rid = hit[2]['id'].split()[0]
			sup = hit[3].get('superseded')
			if sup:
				want |= set(x for x in qbacklog.ID_RX.findall(str(sup)) if x != rid)
				if not hit[4]:
					continue
			if not hit[4]:
				ids[rid] = {'kind': 'draft', 'file': os.path.relpath(hit[0], INST), 'section': hit[1]['key']}
				continue
			m = hit[3]
			client = m.get('client') == 'true' or rid.startswith('CQ-') or (m.get('phase') or '').startswith('client')
			kind = 'owner' if m.get('owner') == 'true' else ('client' if client else 'server')
			hist = ver.get(rid, [])
			passes = [(t, run) for t, v, run in hist if v == 'PASS']
			last_pass, pass_run = max(passes) if passes else ('', '')
			same = bool(last_pass) and last_pass[:10] == cday
			# same day: after the build when the jar stamp is older than the pass, or a newer log entry names the run
			same_after = same and ((cstamp and last_pass[:16] > cstamp) or (pass_run and pass_run[:5] in newer))
			ids[rid] = {'kind': kind, 'file': os.path.relpath(hit[0], INST), 'section': hit[1]['key'],
						'phase': m.get('phase') or ('client' if client else 'server'), 'group': m.get('group') or '',
						'last': ('%s %s %s' % (hist[-1][0][:16], hist[-1][1], hist[-1][2])) if hist else '',
						'last_pass': last_pass[:16], 'pass_run': pass_run,
						'passed_after': bool(last_pass) and (last_pass[:10] > cday or bool(same_after)),
						'passed_sameday': same and not same_after}
		out.append({'row': r['id'], 'plan': os.path.basename(r['plan']), 'tests': r['tests'], 'legacy': legacy,
					's_open': s_open, 'c_open': c_open, 'change_day': cday, 'change_stamp': cstamp, 'writeup': r['writeup'], 'ids': ids})
	dest = Path(argv[argv.index('--json') + 1]) if '--json' in argv else INST / 'perf/runs/r1218/scope.json'
	dest.write_text(json.dumps(out, indent=1, sort_keys=True))
	print('%d rows -> %s' % (len(out), os.path.relpath(dest, INST)))


if __name__ == '__main__':
	main(sys.argv[1:])


DEF_RX = re.compile(r'^\s*[-*] \[([ x~xX/-])\] \*\*([A-Z][A-Z0-9]*-[A-Z]?\d+[a-z]?)\b(.*)$')


def writeup_tests():
	"""writeup test id -> (doc, box, text) from the checkbox lines of every feature_writeup doc (not run docs)."""
	idx = {}
	for p in sorted((INST / 'feature_writeup').rglob('*.md')):
		rel = os.path.relpath(p, INST)
		if '/testing/scratch_run' in rel or '/todo/' in rel:
			continue
		for n, line in enumerate(open(p, encoding='utf-8'), 1):
			m = DEF_RX.match(line)
			if m and m.group(2) not in idx:
				idx[m.group(2)] = (rel, n, m.group(1), m.group(3).strip()[:300])
	return idx
