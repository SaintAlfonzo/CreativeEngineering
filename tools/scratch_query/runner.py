#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Claim, update or release feature_writeup/testing/RUNNER.md from the shell (skill scratch-test B1, B7).

    runner.py claim RUN "session name" "phase" [ETA]   refuses when another run holds a live claim
    runner.py phase "text" [ETA]                       new phase, Updated = now
    runner.py release "one-line summary"               State: idle; the run goes to the Previous list
"""
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import qdrive  # noqa: E402
import table_io  # noqa: E402  (qdrive puts tools/ on the path)


def main(a):
	if a[:1] == ['claim'] and len(a) >= 4:
		with table_io.locked(qdrive.RUNNER):
			st, text = qdrive.runner_state()
			if st not in (None, 'idle') and not re.search(r'^Run: %s\b' % re.escape(a[1]), text, re.M):
				sys.exit('RUNNER.md is claimed (State: %s)' % st)
			old = re.search(r'^Run: (.*)$', text, re.M)
			if old and st == 'idle' and not old.group(1).startswith(a[1]):
				text = re.sub(r'^Run: .*$', 'Run: -\nPrevious: ' + old.group(1).replace('\\', '\\\\'), text, count=1, flags=re.M)
				table_io.replace_text(qdrive.RUNNER, text)
			qdrive.runner_write({'State': 'running', 'Updated': qdrive.now(), 'Runner': a[2], 'Phase': a[3],
								 'ETA': a[4] if len(a) > 4 else '-', 'Run': a[1]})
	elif a[:1] == ['phase'] and len(a) >= 2:
		qdrive.runner_write(dict({'Updated': qdrive.now(), 'Phase': a[1]}, **({'ETA': a[2]} if len(a) > 2 else {})))
	elif a[:1] == ['release'] and len(a) == 2:
		_, text = qdrive.runner_state()
		run = re.search(r'^Run: (\S+)', text, re.M).group(1)
		qdrive.runner_write({'State': 'idle', 'Updated': qdrive.now(), 'Phase': 'done', 'ETA': '-', 'Runner': '-',
							 'Run': '%s finished %s: %s' % (run, qdrive.now(), a[1])})
	else:
		sys.exit(__doc__)
	return 0


if __name__ == '__main__':
	sys.exit(main(sys.argv[1:]))
