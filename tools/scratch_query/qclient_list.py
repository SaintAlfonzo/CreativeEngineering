#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Run a list of client batches on one serving client, one `qrun.py client` per line (r1209ff client pass).
    qclient_list.py LIST GAME RESDIR [--skip-pair] [--from N] [--pid PID]
        LIST: lines `BATCH_PATH ID,ID,...` (paths relative to the instance), as qfamily-built client plans write them.
        Each line runs `qrun.py client GAME BATCH RESDIR/<batch stem>_res --rows IDS`, in order, logging to
        RESDIR/qclient_list.log. A batch whose name has `pair` (rows that need the client's own server) is skipped
        with --skip-pair. --from N starts at line N (1-based), for a resume. The client must already serve
        (tools/client_capture/run_captures.py serve); the run stops when GAME/cdev_channel is gone, when the client
        PID (--pid) is dead, or when qrun reports the driver not serving (the channel dir outlives a crashed client:
        r1209ff ran 35 lines into a dead client before this check).
        Own-launch rows: a row whose @group says "own launch" (IP-64: a world without cheats, served with --world-src)
        cannot run on the shared capture world, so its id is dropped from the line and logged `skipped (own launch)`;
        run it alone on its own serve (2026-12-14, r1213b8 judged IP-64 FAIL on the cheats-on capture world).
"""
import os
import subprocess
import sys
import time
from pathlib import Path

INST = Path(__file__).resolve().parents[2]


def own_launch_ids(batch):
	"""Ids of the batch's rows whose @group says "own launch" (they need their own client serve)."""
	sys.path.insert(0, str(INST / 'tools/scratch_query'))
	import qrows
	out = set()
	try:
		qb = qrows.load(INST / batch, errors=[])
	except Exception:
		return out
	for sec in qb['sections']:
		for kind, r in sec['items']:
			if kind == 'row' and 'own launch' in r['meta'].get('group', '').lower():
				out.add(r['id'])
	return out


def main(argv):
	if len(argv) < 3:
		sys.exit(__doc__)
	lst, game, resdir = Path(argv[0]), Path(argv[1]), Path(argv[2])
	start = int(argv[argv.index('--from') + 1]) if '--from' in argv else 1
	resdir.mkdir(parents=True, exist_ok=True)
	log = open(resdir / 'qclient_list.log', 'a')
	lines = [l.split() for l in lst.read_text().splitlines() if l.strip() and not l.startswith('#')]
	for n, (batch, ids) in enumerate(lines, 1):
		if n < start:
			continue
		stem = Path(batch).stem
		if '--skip-pair' in argv and 'pair' in stem:
			log.write('%s line %d %s skipped (pair)\n' % (time.strftime('%H:%M:%S'), n, batch))
			log.flush()
			continue
		own = own_launch_ids(batch)
		if own and own & set(ids.split(',')):
			kept = [i for i in ids.split(',') if i not in own]
			log.write('%s line %d %s skipped (own launch): %s\n' % (time.strftime('%H:%M:%S'), n, batch,
				','.join(i for i in ids.split(',') if i in own)))
			log.flush()
			if not kept:
				continue
			ids = ','.join(kept)
		pid = int(argv[argv.index('--pid') + 1]) if '--pid' in argv else 0
		alive = True
		if pid:
			try:
				os.kill(pid, 0)
			except OSError:
				alive = False
		if not alive or not (game / 'cdev_channel').exists():
			log.write('%s line %d: no cdev_channel, client gone; stop (resume --from %d)\n' % (time.strftime('%H:%M:%S'), n, n))
			return 1
		res = resdir / ('%s_%s_res' % (Path(batch).parent.name, stem))
		cmd = [sys.executable, str(INST / 'tools/scratch_query/qrun.py'), 'client', str(game), str(INST / batch), str(res),
			   '--rows', ids]
		log.write('%s line %d start %s (%d rows)\n' % (time.strftime('%H:%M:%S'), n, batch, len(ids.split(','))))
		log.flush()
		out = subprocess.run(cmd, cwd=str(INST), stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
		log.write(out.stdout)
		log.write('%s line %d end rc=%d\n' % (time.strftime('%H:%M:%S'), n, out.returncode))
		log.flush()
		if 'capture driver not serving' in out.stdout:
			log.write('%s line %d: driver not serving; stop (resume --from %d)\n' % (time.strftime('%H:%M:%S'), n, n))
			return 1
	log.write('%s all lines done\n' % time.strftime('%H:%M:%S'))
	return 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
