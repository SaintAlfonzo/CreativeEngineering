# SPDX-License-Identifier: GPL-3.0-only
"""csw.qb CSW-01 probe: every key the pack's edited Cold Sweat toml sets has the same values in the live toml.

Cold Sweat rewrites its files on load (adds defaults, reflows lists), so a byte compare always differs.
Usage: csw01_cmp.py EDITED LIVE -> prints `CSW01 <name> missing=N` and one line per differing key.
"""
import re
import sys


def load(path):
    keys, key = {}, None
    for line in open(path, encoding="utf-8"):
        s = line.strip()
        if not s or s.startswith("#"):
            continue
        m = re.match(r'("[^"]+"|[A-Za-z_]\w*)\s*=\s*(.*)', s)
        if re.match(r"\[[^\]\[=,]*\]$", s):
            key = None  # a [Section] header
        elif m:
            key = m.group(1)
            keys[key] = m.group(2)
        elif key:
            keys[key] += " " + s
    return keys


def toks(text):
    return re.findall(r'"[^"]*"|-?\d+(?:\.\d+)?|true|false', text)


edited, live = load(sys.argv[1]), load(sys.argv[2])
bad = [k for k, v in edited.items() if toks(v) != toks(live.get(k, ""))]
for k in bad:
    print("CSW01 differs key", k)
print("CSW01", sys.argv[1].rsplit("/", 1)[-1], "missing=%d" % len(bad), "keys=%d" % len(edited))
