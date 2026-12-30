#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Reads one row's part of logs/latest.log for the r1229_tips batches (run by a qrun.py `shell` step in the server folder).

    ltp_check.py MARK REGEX EXPR

MARK: the text of the row's last `say MARK begin`. REGEX: group 1 of every later match goes into the list `v`, as a number
where it is one. EXPR: a Python expression over `v`; exit 0 when it is true. The list is printed for the judge.
"""
import re
import sys


def number(text):
    try:
        return float(re.sub(r"(?<=\d)[bsfdL]$", "", text))
    except ValueError:
        return text


def main():
    mark, regex, expr = sys.argv[1:4]
    lines = open("logs/latest.log", encoding="utf-8", errors="replace").read().splitlines()
    starts = [n for n, line in enumerate(lines) if line.endswith(mark + " begin")]
    if not starts:
        sys.exit(f"no marker {mark} begin in the log")
    v = [number(m.group(1)) for line in lines[starts[-1] + 1:] for m in re.finditer(regex, line)]
    names = {"v": v, "all": all, "any": any, "len": len, "sum": sum, "zip": zip, "set": set, "min": min, "max": max}
    ok = bool(v) and bool(eval(expr, {"__builtins__": {}}, names))  # a batch file's own expression
    print(f"{mark}: v={v[:60]} {expr} -> {ok}")
    sys.exit(0 if ok else 1)


main()
