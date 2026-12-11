#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Sum two Creative Devtools block-state range files (logs/cdev_block_state_ranges_server.txt, one line per block:
first state id, state count, registry name) for the block state cut tests (perf.md 11.4 PF-43, PF-124).

    state_ranges_sum.py OLD.txt NEW.txt

Prints key=value lines: total states and blocks of each file and the drop; Every Compat blocks and states; the rows of
the cut woods (every everycomp id of the cut woods, `cut_woods_left` in the new file); the D&D rose and Steam 'n' Rails
rose track rows (`rose_rows_old`, `rose_rows_new`, `rose_states_removed`).
"""
import re
import sys

CUT = re.compile(r'^everycomp:.*(upgrade_aquatic/river|domum_ornamentum/cactus|quark/bamboo|create_dd/rose|create_dd/rubber'
	r'|create_dd/spirit|myrtrees/rubberwood|botania/dreamwood|botania/livingwood)_')
ROSE = re.compile(r'^(create_dd:.*rose|railways:track_create_dd_rose)')


def load(path):
	rows = {}
	for line in open(path, encoding='utf-8'):
		p = line.split()
		if len(p) >= 3 and not line.startswith('#') and p[0].isdigit() and p[1].isdigit():
			rows[p[2]] = int(p[1])
	return rows


def main():
	old, new = load(sys.argv[1]), load(sys.argv[2])
	def tot(r, f=lambda k: True):
		ks = [k for k in r if f(k)]
		return len(ks), sum(r[k] for k in ks)
	ob, os_ = tot(old); nb, ns = tot(new)
	print(f'blocks_old={ob} blocks_new={nb} states_old={os_} states_new={ns} states_removed={os_ - ns}')
	eo, eso = tot(old, lambda k: k.startswith('everycomp:')); en, esn = tot(new, lambda k: k.startswith('everycomp:'))
	print(f'everycomp_blocks_old={eo} everycomp_blocks_new={en} everycomp_blocks_removed={eo - en} everycomp_states_removed={eso - esn}')
	co, cso = tot(old, lambda k: bool(CUT.match(k))); cn, _ = tot(new, lambda k: bool(CUT.match(k)))
	print(f'cut_woods_old={co} cut_woods_states_old={cso} cut_woods_left={cn}')
	ro, rso = tot(old, lambda k: bool(ROSE.match(k))); rn, rsn = tot(new, lambda k: bool(ROSE.match(k)))
	print(f'rose_rows_old={ro} rose_rows_new={rn} rose_states_removed={rso - rsn}')
	gone = sorted(set(old) - set(new)); added = sorted(set(new) - set(old))
	print(f'only_old={len(gone)} only_new={len(added)} only_new_ids={",".join(added[:40]) or "-"}')


if __name__ == '__main__':
	main()
