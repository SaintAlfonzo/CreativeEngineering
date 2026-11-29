#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1129pf: share of server-thread CPU samples inside the pack's perf hooks, from a JFR file (jfr print).

    hook_samples.py REC.jfr     -> total server-thread samples, share with a perf frame, top perf frames
A sample counts when any frame is a creativecommon perf class or a `creativecommon$perf` mixin handler; the frame
listed is the outermost such frame (the hook that was entered).
"""
import collections
import re
import subprocess
import sys

out = subprocess.run(['jfr', 'print', '--events', 'jdk.ExecutionSample', '--stack-depth', '96', sys.argv[1]],
					 capture_output=True, text=True).stdout
total = hit = 0
top, inner = collections.Counter(), collections.Counter()
for ev in out.split('jdk.ExecutionSample')[1:]:
	if 'Server thread' not in ev:
		continue
	total += 1
	frames = re.findall(r'^\s+([\w.$]+\.[\w$<>]+)\(', ev, re.M)
	perf = [f for f in frames if '.perf.' in f and 'creativecommon' in f or 'creativecommon$perf' in f]
	if perf:
		hit += 1
		top[perf[-1]] += 1
		inner[perf[0]] += 1
print('server-thread samples %d, inside perf hooks %d (%.1f%%)' % (total, hit, 100.0 * hit / max(1, total)))
print('outermost perf frame:')
for f, n in top.most_common(12):
	print('  %5.1f%%  %s' % (100.0 * n / max(1, total), f))
print('innermost perf frame:')
for f, n in inner.most_common(12):
	print('  %5.1f%%  %s' % (100.0 * n / max(1, total), f))
