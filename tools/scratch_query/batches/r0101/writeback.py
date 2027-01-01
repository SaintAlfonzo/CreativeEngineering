#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Run r0101: verdict files -> TODO rows, through tools/todo.py.

    writeback.py TIER RES [RES ...]          show what would be written (TIER S or C; pair rows count as C)
    writeback.py TIER RES [RES ...] --apply  write it

Rows and tests: map_ui.csv, map_food.csv and BUILD below. The newest RES that ran a test decides. A tier gets its + only when every
test of the row passed and none of them is a look; a row whose looks wait keeps the tier open and the log says which.
"""
import csv, json, os, re, subprocess, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *['..'] * 4))
BUILD = [('potions/enchanting #7', 'S', 'POT-21', 'check'), ('potions/enchanting #7', 'C', 'CQ-POT-16', 'look'),
         ('decor-and-framed-blocks #8', 'S', 'HUL-01', 'check'), ('decor-and-framed-blocks #8', 'C', 'CQ-HUL-01', 'look'),
         ('decor-and-framed-blocks #9', 'S', 'HUL-02', 'check'), ('mobs/spawns #6', 'C', 'CQ-WGE-18', 'look')]


def verdict(res, test):
    for r in reversed(res):
        p = os.path.join(r, 'verdicts', test + '.json')
        if os.path.exists(p):
            d = json.load(open(p))
            return d.get('result') or d.get('verdict') or '?', os.path.basename(r.rstrip('/'))
    return 'NOT RUN', '-'


def main():
    a = [x for x in sys.argv[1:] if x != '--apply']; apply = '--apply' in sys.argv; tier, res = a[0], a[1:]
    rows = list(BUILD)
    for f in ('map_ui.csv', 'map_food.csv'):
        rows += [(r['todo_id'], r['tier'], r['test_id'], r['kind']) for r in csv.DictReader(open(os.path.join(HERE, f)))]
    todo = {r['id']: r for r in csv.DictReader(open(os.path.join(ROOT, 'feature_writeup/todo/todo.csv')))}
    by = {}
    for i, t, test, kind in rows:
        if t == tier or (t == 'P' and tier == 'C'):
            by.setdefault(i, {}).setdefault(test, set()).add(kind)
    for i, tests in by.items():
        v = {t: verdict(res, t) for t in tests}
        bad = [t for t in tests if v[t][0] not in ('PASS', 'LOOK')]
        looks = [t for t in tests if 'look' in tests[t] or v[t][0] == 'LOOK']
        text = f"r0101 {'server' if tier == 'S' else 'client'}: " + ', '.join(f"{t} {'checks PASS' if v[t][0] == 'LOOK' else v[t][0]}" for t in tests)
        if looks: text += '; looks for the owner: ' + ', '.join(looks)
        old = todo[i]['tests']; new = old
        if not bad and not looks: new = re.sub(rf'(?<![\w-]){tier}~?(?![\w+-])', tier + '+', old)
        print(('BAD  ' if bad else 'look ' if looks else 'pass ') + f'{i} | {old} -> {new} | {text}')
        if apply and not all(v[t][0] == 'NOT RUN' for t in tests):
            fam, n = i.rsplit(' ', 1)
            for c in ([['set', fam, n, 'tests=' + new]] if new != old else []) + [['log', fam, n, text]]:
                r = subprocess.run([sys.executable, 'tools/todo.py', *c], cwd=ROOT, capture_output=True, text=True)
                if r.returncode: print('  FAILED', r.stderr.strip()[-200:])


main()
