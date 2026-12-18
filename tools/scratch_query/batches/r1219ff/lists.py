#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1219ff: perf/runs/r1219ff/scope.json (scope.py) -> id lists and the client lists.

    python3 tools/scratch_query/batches/r1219ff/scope.py && python3 tools/scratch_query/batches/r1219ff/lists.py

Writes perf/runs/r1219ff/: ids_server.txt, ids_client.txt, ids_owner.txt, ids_deferred.txt (with reasons),
client_list.txt (client_chunks.py lines; F3+T rows last, alone), client_pair_list.txt (qrun.py pair lines), and copies
them to tools/scratch_query/batches/r1219ff/. Reasons for deferral are kept in DEFER below (hand-checked 2026-12-18).
"""
import json
import shutil
from pathlib import Path

HERE = Path(__file__).resolve().parent
INST = HERE.parents[3]
RUN = INST / 'perf/runs/r1219ff'
RETIRED_HH = ('retired 2026-11-14 (H&H block removed): the live copy in r1201d/rows/HH.qb is @superseded by %s, but its '
			  '`##` header has no ` | `, so qfamily keys it "SQ-HH-NNNN (retired ...)" and the stale raw copy in '
			  'r1111/hh_gear_raw.qb (old format, retired zq/zhh5 probes) counts as the newest')
DEFER = {
	'SQ-HH-1542': RETIRED_HH % 'SQ-HH-1546, -1546b, -1546c', 'SQ-HH-1543': RETIRED_HH % 'SQ-HH-1546, -1546b, -1546c',
	'SQ-HH-1544': RETIRED_HH % 'SQ-HH-1546, -1546b, -1546c', 'SQ-HH-1545': RETIRED_HH % 'SQ-HH-1546, -1546b, -1546c',
	'SQ-HH-1547': RETIRED_HH % 'SQ-HOP-07 to -11', 'SQ-HH-1548': RETIRED_HH % 'SQ-HOP-07 to -11',
	'SQ-HH-1549': RETIRED_HH % 'SQ-HOP-07 to -11', 'SQ-HH-1551': RETIRED_HH % 'SQ-HOP-07 to -11',
	'SQ-HH-1552': RETIRED_HH % 'SQ-HOP-07 to -11', 'SQ-HH-1554': RETIRED_HH % 'SQ-HOP-07 to -11',
	'SQ-HH-1557': RETIRED_HH % 'SQ-HOP-07 to -11',
	'SQ-PO-05': '@draft: needs a `/zsa mix` verb in cc_seqasm_probe.js (IE MixerRecipe.findRecipe on the generated '
				'potion list); a new probe verb is a tool change, not a run step (r1205/S2_g5_merges_jars.qb)',
	'CSW-53': '@draft: needs a server reader of the keg temperature and speed (KegBlockEntity keeps them only in the '
			  'client update tag); r1206cs/csw.qb is also an r1218 batch file (one owner per file); WTHIT half is CQ-CSW-53b',
}
PAIR = ('pair', 'rejoin')
LAST = {'CQ-POT-02'}   # F3+T: last and alone (r1209ff 2026-12-09)
OWNER = {}             # @owner rows and hand-only looks: none in scope


def main():
	sc = json.load(open(RUN / 'scope.json'))
	srv = [x for x in sc if x['side'] == 'server' and x['id'] not in DEFER and not x['r1218']]
	cli = [x for x in sc if x['side'] == 'client' and x['id'] not in DEFER and not x['r1218']]
	left = [x['id'] for x in sc if x['id'] not in DEFER and (x['draft'] or x['superseded'])]
	if left:
		raise SystemExit('draft or superseded ids without a DEFER reason: %s' % ', '.join(left))
	(RUN / 'ids_server.txt').write_text('# r1219ff server ids (never-run food/farming, newest copy); file after the id\n' +
										''.join('%s  # %s\n' % (x['id'], x['file']) for x in srv))
	(RUN / 'ids_client.txt').write_text('# r1219ff client ids (never-run food/farming, newest copy); file after the id\n' +
										''.join('%s  # %s\n' % (x['id'], x['file']) for x in cli))
	(RUN / 'ids_owner.txt').write_text('# r1219ff owner ids (@owner rows or hand-only looks with no driver steps)\n' +
									   ''.join('%s  # %s\n' % kv for kv in sorted(OWNER.items())))
	(RUN / 'ids_deferred.txt').write_text('# r1219ff deferred ids and why\n' +
										  ''.join('%s  # %s\n' % (i, DEFER[i]) for i in sorted(DEFER)))
	byf = {}
	for x in cli:
		byf.setdefault(x['file'], []).append(x['id'])
	out, last, pair = [], [], []
	for f, ids in sorted(byf.items()):
		if any(p in f for p in PAIR):
			pair.append('%s %s' % (f, ','.join(ids)))
			continue
		rest = [i for i in ids if i not in LAST]
		if rest:
			out.append('%s %s' % (f, ','.join(rest)))
		last += ['%s %s' % (f, i) for i in ids if i in LAST]
	(RUN / 'client_list.txt').write_text('\n'.join(out + last) + '\n')
	(RUN / 'client_pair_list.txt').write_text('\n'.join(pair) + '\n')
	for f in ('ids_server.txt', 'ids_client.txt', 'ids_owner.txt', 'ids_deferred.txt', 'client_list.txt',
			  'client_pair_list.txt'):
		shutil.copy(RUN / f, HERE / f)
	print('server %d, client %d (capture lines %d, pair lines %d), owner %d, deferred %d' % (
		len(srv), len(cli), len(out) + len(last), len(pair), len(OWNER), len(DEFER)))


if __name__ == '__main__':
	main()
