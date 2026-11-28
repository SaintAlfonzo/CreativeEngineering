# SPDX-License-Identifier: GPL-3.0-only
# Usage: python3 tools/scratch_query/replay_benign.py INST  (r1126q 7.3 fault 1 proof; tools-T1)
"""Replay failed reject-type checks of r1126q* RES dirs with and without qrun.benign (no boot)."""
import glob, json, os, re, sys
INST = sys.argv[1]
sys.path.insert(0, os.path.join(INST, 'tools/scratch_query'))
import qrun
REJ = ('reject', 'bootreject', 'kjsreject')
only, changed = [], []
for vf in sorted(glob.glob(f'{INST}/perf/runs/r1126q*/s*_res/verdicts/*.json')):
    v = json.load(open(vf)); res = os.path.dirname(os.path.dirname(vf)); step = res[:-4]
    bad = [c for c in v['checks'] if not c['ok']]
    if not bad: continue
    rid = v['id']; fs = qrun.fsid(rid)
    def lines(word, side):
        if word == 'reject':
            p = f'{res}/rows/{fs}.log'
        elif word == 'bootreject':
            p = f'{step}/srv/logs/latest.log'
        else:
            p = f'{step}/srv/logs/kubejs/server.log'
        return open(p, errors='replace').read().splitlines() if os.path.exists(p) else None
    cleared = []
    for c in bad:
        side, _, w = c['step'].rpartition(':')
        if w not in REJ: continue
        L = lines(w, side)
        if L is None: continue
        old = [l for l in L if re.search(c['arg'], l)]
        new = [l for l in old if not qrun.benign(l)]
        if old and not new: cleared.append(c)
        if old and len(new) < len(old):
            changed.append((os.path.relpath(res, INST), rid, w, len(old), len(new), 'cleared' if not new else 'still fails: ' + new[0].strip()[:90]))
    if cleared and len(cleared) == len(bad):
        only.append((os.path.relpath(res, INST), rid, v.get('result'), v.get('verdict')))
print('checks whose hits shrink:'); [print(' ', *x) for x in changed]
print('rows whose only failed checks clear:'); [print(' ', *x) for x in only]
