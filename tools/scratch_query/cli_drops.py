# SPDX-License-Identifier: GPL-3.0-only
"""Client drop list for a reduced-set client row: every jar in mods/ that a modset spec does not keep.

    python3 tools/scratch_query/cli_drops.py "SPEC" OUTFILE

SPEC is a qmodset spec (`rps only +"creativecommon-*" ...`, `cc_only alone`). OUTFILE gets `--drop` / glob line
pairs, read with `mapfile -t D < OUTFILE` and passed to `qrun.py pair` / `run_captures.py serve` as "${D[@]}".
Names with `[` or `]` become `?` globs (fnmatch reads brackets as a class; r1125pub). Written for r1128g
(scratch_run_2026-11-28.md); replaces the hand-made rps_drops.txt lists of r1125pub and r1126gp.
"""
import fnmatch
import os
import shlex
import subprocess
import sys

INST = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))


def main():
	if len(sys.argv) != 3:
		sys.exit(__doc__)
	spec, out = sys.argv[1], sys.argv[2]
	parts = shlex.split(spec)
	base = parts[:2] if len(parts) > 1 and not parts[1].startswith(('+', '-')) else parts[:1]
	extra = [p[1:] for p in parts[len(base):] if p.startswith('+')]
	r = subprocess.run([sys.executable, os.path.join(INST, 'tools/scratch_query/qmodset.py'), 'globs'] + base,
		capture_output=True, text=True)
	if r.returncode:
		sys.exit(r.stderr or r.stdout)
	keep = [g.strip() for g in r.stdout.splitlines() if g.strip()] + extra
	jars = sorted(j for j in os.listdir(os.path.join(INST, 'mods')) if j.endswith('.jar'))
	kept, lines = [], []
	for j in jars:
		if any(fnmatch.fnmatch(j, g) for g in keep):
			kept.append(j)
			continue
		lines += ['--drop', j.replace('[', '?').replace(']', '?')]
	with open(out, 'w') as f:
		f.write('\n'.join(lines) + '\n')
	print('%s: %d drops, kept %s' % (out, len(lines) // 2, ', '.join(kept)))


if __name__ == '__main__':
	main()
