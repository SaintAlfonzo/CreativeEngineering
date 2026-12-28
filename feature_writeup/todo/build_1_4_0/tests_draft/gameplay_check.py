# SPDX-License-Identifier: GPL-3.0-only
"""Numbers of h_engineering_server.qb. Reads logs/latest.log of the working folder (the server).

  gameplay_check.py ages LOW HIGH            the last two `cdevtest ages` means: the first (Y 47) over the second (Y 48)
  gameplay_check.py spiders X0               /zpth watches pt31*: ticks from X0+3 to X0+8, the web in between
"""
import re
import sys

LOG = open('logs/latest.log', encoding='utf-8', errors='replace').read()
bad = []


def check(ok, text):
    print(('ok   ' if ok else 'BAD  ') + text)
    if not ok:
        bad.append(text)


def ages(low, high):
    deep, up = [float(m) for m in re.findall(r'verb=ages .*?\bmean=([\d.]+)', LOG)][-2:]
    check(deep > 0 and up > .3, f'both grow: {deep} at Y 47, {up} at Y 48')
    if up:
        check(low <= deep / up <= high, f'ratio {deep / up:.2f}, wanted {low} to {high}')


def spiders(x0):
    first = {}
    for m in re.finditer(r'\[zpth\] w (pt31\w+) t=(\d+) .*? pos=(-?[\d.]+) ', LOG):
        tag, t, x = m[1], int(m[2]), float(m[3])
        for name, at in (('in', x0 + 3), ('out', x0 + 8)):
            if x > at:
                first.setdefault((tag, name), t)
    took = {tag: first[tag, 'out'] - t for (tag, name), t in first.items() if name == 'in' and (tag, 'out') in first}
    print(took)
    open_ = took.get('pt31sopen')
    check(open_ is not None, 'the spider in the open corridor gets through')
    for tag in ('pt31sweb', 'pt31srein', 'pt31sbarb', 'pt31srazor', 'pt31cweb', 'pt31crazor', 'pt31pweb', 'pt31prazor'):
        check(tag in took, f'{tag} gets through')
        if tag in took and open_ is not None:
            line = f'{tag}: {took[tag]} ticks, open corridor {open_}'
            if 'razor' in tag:
                print('look ' + line)
            else:
                check(took[tag] <= 1.5 * open_ + 10, line)
    check('pt31zopen' in took, 'the zombie in the open corridor gets through')
    check('pt31zrazor' not in took, 'the zombie at the razor wire does not')


mode, args = sys.argv[1], [float(a) for a in sys.argv[2:]]
{'ages': ages, 'spiders': spiders}[mode](*args)
sys.exit(1 if bad else 0)
