# SPDX-License-Identifier: GPL-3.0-only
"""Compares Steady with no Steady for e_steady_after_step6.qb. Reads logs/latest.log of the working folder (the server).

  steady_check.py lanes S P Z0 STEP          bots S (Steady) and P walked one lane each per STEP blocks of z from Z0
  steady_check.py values WHO V1 V2 ...       the last answers of /attribute ... movement_speed get, in order
  steady_check.py jump S P MIN RATIO         highest point of the last /zpth watch of tags S and P above its first line:
                                             S at least MIN blocks, P at most RATIO of S ("-" = P only printed)
  steady_check.py falls                      last /zpth mod lines of ef61<surface><s|p>
"""
import re
import sys

LOG = open('logs/latest.log', encoding='utf-8', errors='replace').read()
bad = []


def check(ok, text):
    print(('ok   ' if ok else 'BAD  ') + text)
    if not ok:
        bad.append(text)


# lane: least steady speed as a share of the steady grass lane, highest plain speed as a share of the steady one in this
# lane; None = print only
LANES = [
    ('grass', 1.0, None), ('soul sand', .88, .75), ('honey', .88, .65), ('slime', .88, .75), ('mud', .88, .80),
    ('sand', .88, .95), ('flesh', .88, .80), ('entrails', .88, .70), ('soap', None, None), ('cobweb', .88, .70),
    ('corn', .88, .95), ('sweet berry bush', .88, .70), ('raspberry bush', .88, .70), ('snow, 7 layers', .88, .85),
    ('leaf pile, 8 layers', .88, .85), ('powder snow', .85, .70), ('powdered sugar', .85, .90),
    ('reinforced cobweb', .88, .70), ('barbed wire', .88, .70), ('bamboo spikes', None, None),
    ('sticky basket', None, None), ('honey fluid', None, .95), ('rice in water', None, .97), ('water', None, None),
]


def lanes(s, p, z0, step):
    got = {}
    for m in re.finditer(r'verb=pbot\.moveto bot=(\S+) end=(\S+) .*?speed_bpt=([\d.]+).*? z=([\d.]+)', LOG):
        got[m[1], int((float(m[4]) - z0) // step)] = (float(m[3]), m[2])
    base = got[s, 0][0]
    check(base > .19, f'steady on grass {base:.3f} blocks a tick')
    for i, (name, low, high) in enumerate(LANES):
        if (s, i) not in got or (p, i) not in got:
            check(False, f'{name}: no walk line')
            continue
        (a, ea), (b, eb) = got[s, i], got[p, i]
        line = f'{name}: steady {a:.3f} {ea} ({a / base:.2f} of grass), plain {b:.3f} {eb} ({b / a if a else 0:.2f} of steady)'
        ok = (low is None or a >= low * base) and (high is None or b <= high * a)
        if name == 'grass':
            ok = abs(a - b) < .01
        if name == 'water':
            ok = abs(a - b) <= .1 * a
        if low is None and high is None and name not in ('grass', 'water'):
            print('look ' + line)
        else:
            check(ok, line)


def values(who, want):
    seen = [float(v) for v in re.findall(r'attribute .*? for entity ' + re.escape(who) + r' is (-?[\d.]+(?:E-?\d+)?)', LOG, re.I)]
    seen = seen[-len(want):]
    check(len(seen) == len(want), f'{len(seen)} answers of {len(want)}')
    for i, (a, b) in enumerate(zip(seen, want), 1):
        check(abs(a - b) < .004, f'answer {i}: {a:.4f}, expected {b:.4f}')


def rise(tag):
    part = LOG[LOG.rindex(f'[zpth] watch start {tag} '):]
    ys = [float(y) for y in re.findall(r'\[zpth\] w ' + tag + r' t=\d+ .*? pos=\S+ (-?[\d.]+) ', part)]
    return max(ys) - ys[0]


def jump(s, p, low, ratio):
    a, b = rise(s), rise(p)
    check(a >= float(low) and (ratio == '-' or b <= float(ratio) * a), f'steady rises {a:.2f}, plain {b:.2f}')


def falls():
    hp = {}
    for m in re.finditer(r'\[zpth\] mod (ef61\w+) .*? hp=([\d.]+)', LOG):
        hp[m[1]] = float(m[2])
    print(hp)
    for kind in ('stone', 'leaf', 'snow'):
        s, p = hp[f'ef61{kind}s'], hp[f'ef61{kind}p']
        check(abs(s - p) <= .6, f'{kind}: steady {s}, plain {p}')
        check((s < 15) if kind == 'stone' else s > hp['ef61stones'] + 1, f'{kind}: ' + ('hurts' if kind == 'stone' else 'cushions'))


mode, args = sys.argv[1], sys.argv[2:]
if mode == 'lanes':
    lanes(args[0], args[1], float(args[2]), float(args[3]))
elif mode == 'values':
    values(args[0], [float(v) for v in args[1:]])
elif mode == 'jump':
    jump(*args)
elif mode == 'falls':
    falls()
else:
    sys.exit(__doc__)
sys.exit(1 if bad else 0)
