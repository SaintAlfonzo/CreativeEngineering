#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Digest scratch-run JFR recordings into one CSV row each, then delete the raw recording.

Tick data is not kept: a recording is parsed with tools/perf/perf_report.py, its key numbers go into
feature_writeup/testing/perf_digest.csv, and the raw .jfr (or JFR repository chunk folder) is deleted once its row
is on disk. A recording is KEPT (not deleted) when it is flagged: parse failed, or the tick numbers pass a
FLAG threshold below. Flagged ones are for a person or agent to look at (perf_report.py --stacks), then rerun
with --delete-flagged-ok after the writeup names them.

  python3 tools/perf/digest_jfr.py [RUN ...] [--dry-run] [--jobs N] [--min-age-min M] [--no-delete]

With no RUN, every perf/runs/<run> is scanned. Recordings younger than --min-age-min (default 180) and runs with a
live java process in them are skipped, so a running drive is never touched. Idempotent: a recording whose id is
already in the CSV is not parsed again (deleted if it is not flagged).
"""
import argparse
import csv
import glob
import json
import os
import re
import shutil
import subprocess
import sys
import threading
import time
from concurrent.futures import ThreadPoolExecutor

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
CSV = os.path.join(ROOT, 'feature_writeup/testing/perf_digest.csv')
HDR = ['id', 'run', 'step', 'kind', 'recorded', 'window_s', 'samples', 'tick_median_ms', 'tick_p95_ms',
       'tick_max_ms', 'ticks', 'ticks_over50', 'longest_tick_ms', 'top_mods', 'top_phases', 'top_thread',
       'worst_tick', 'jfr_mb', 'notes', 'flag', 'deleted']
# anomaly thresholds (absolute; chosen before the data was seen). They fill the `notes` column only: scratch tests
# generate chunks and run heavy commands on purpose, so a slow tick there is not by itself a defect. Only a parse
# failure or missing tick data keeps a recording.
FLAG_P95_MS = 50.0       # a typical tick window already over the 50 ms budget
FLAG_OVER50_FRAC = 0.01  # 1% of single ticks over 50 ms
FLAG_LONGEST_MS = 2000.0  # a multi-second stall
lock = threading.Lock()


def live_run_dirs():
    out = set()
    try:
        pids = subprocess.run(['pgrep', '-x', 'java'], capture_output=True, text=True).stdout.split()
    except Exception:
        return out
    for p in pids:
        try:
            out.add(os.readlink('/proc/%s/cwd' % p))
        except OSError:
            pass
    return out


def units(run_dir, min_age_s):
    """(id, path, kind, step) per recording unit: an exit .jfr, or a repository folder with chunk files."""
    now = time.time()
    res = []
    for srv in sorted(glob.glob(os.path.join(run_dir, '*', 'srv'))):
        step = os.path.basename(os.path.dirname(srv))
        for f in sorted(glob.glob(os.path.join(srv, 'perf', 'exit', '*.jfr'))):
            if now - os.path.getmtime(f) >= min_age_s:
                res.append((os.path.relpath(f, ROOT), f, 'exit', step))
        for d in sorted(glob.glob(os.path.join(srv, 'perf', 'jfr-repo', '*'))):
            chunks = glob.glob(os.path.join(d, '**', '*.jfr'), recursive=True)
            if chunks and all(now - os.path.getmtime(c) >= min_age_s for c in chunks):
                res.append((os.path.relpath(d, ROOT), d, 'repo', step))
    return res


def size_mb(p):
    if os.path.isfile(p):
        return os.path.getsize(p) / 1e6
    t = 0
    for dp, _, fs in os.walk(p):
        t += sum(os.path.getsize(os.path.join(dp, f)) for f in fs)
    return t / 1e6


def f2(v):
    return '%.2f' % v if isinstance(v, (int, float)) else ''


def top(d, n):
    items = sorted(((k, v) for k, v in (d or {}).items() if isinstance(v, (int, float))), key=lambda kv: -kv[1])[:n]
    return '; '.join('%s %.0f%%' % (k, v) for k, v in items)


def parse_one(uid, path, kind, step, run, jobs_tag):
    name = 'zzdigest_%s' % jobs_tag
    srv = os.path.dirname(os.path.dirname(os.path.dirname(path)))
    mods = os.path.join(srv, 'mods')
    if not os.path.isdir(mods):  # step's mods dir already cleaned: use a sibling step of the same run
        sib = sorted(glob.glob(os.path.join(os.path.dirname(os.path.dirname(srv)), '*', 'srv', 'mods')))
        mods = sib[0] if sib else ''
    cmd = ['nice', '-n', '10', sys.executable, os.path.join(ROOT, 'tools/perf/perf_report.py'), path,
           '--no-html', '--name', name]
    if mods:
        cmd += ['--mods', mods]
    row = {'id': uid, 'run': run, 'step': step, 'kind': kind, 'jfr_mb': '%.1f' % size_mb(path)}
    try:
        env = dict(os.environ, PERF_MODINDEX_CACHE=os.path.join(ROOT, 'perf/.cache/modindex_%s.json' % jobs_tag))
        r = subprocess.run(cmd, capture_output=True, text=True, timeout=900, cwd=ROOT, env=env)
        sj = os.path.join(ROOT, 'perf/reports', name + '.summary.json')
        md = os.path.join(ROOT, 'perf/reports', name + '.md')
        if r.returncode != 0 or not os.path.exists(sj):
            row['flag'] = 'PARSE-FAIL: ' + (r.stderr.strip().splitlines() or r.stdout.strip().splitlines() or ['?'])[-1][:120]
            return row
        s = json.load(open(sj))
        t = s.get('tick') or {}
        w = s.get('window') or {}
        row.update(recorded=time.strftime('%Y-%m-%d %H:%M', time.localtime((w.get('start_ms') or 0) / 1000)),
                   window_s='%.0f' % (w.get('seconds') or 0), samples=t.get('samples', ''),
                   tick_median_ms=f2(t.get('median')), tick_p95_ms=f2(t.get('p95')), tick_max_ms=f2(t.get('max')),
                   top_mods=top(s.get('server_mods'), 3), top_phases=top(s.get('server_phases'), 2),
                   top_thread=top(s.get('groups'), 1))
        txt = open(md, errors='ignore').read() if os.path.exists(md) else ''
        m = re.search(r'longest ([\d.]+) ms, (\d+) of (\d+) over 50 ms', txt)
        longest = over = ticks = 0
        if m:
            longest, over, ticks = float(m.group(1)), int(m.group(2)), int(m.group(3))
        row.update(ticks=ticks or '', ticks_over50=over if m else '', longest_tick_ms=longest if m else '')
        wt = re.search(r'^## Slow ticks.*?\n\|---.*?\n\| (\S+) \| \d+ \| (\d+) \| (.*?) \| .*? \| (.*?)\|?$', txt, re.M | re.S)
        if wt:
            row['worst_tick'] = ('%s ms at %s: %s; %s' % (wt.group(2), wt.group(1), wt.group(3), wt.group(4)))[:240]
        flags = []
        if (t.get('p95') or 0) > FLAG_P95_MS:
            flags.append('p95>%d' % FLAG_P95_MS)
        if ticks and over / ticks > FLAG_OVER50_FRAC:
            flags.append('over50>%.0f%%' % (FLAG_OVER50_FRAC * 100))
        if longest > FLAG_LONGEST_MS:
            flags.append('stall>%dms' % FLAG_LONGEST_MS)
        if not t or t.get('median') is None:
            flags.append('no-tick-data')
        row['notes'] = ','.join(f for f in flags if f != 'no-tick-data')
        row['flag'] = 'no-tick-data' if (not t or t.get('median') is None) else ''
    except subprocess.TimeoutExpired:
        row['flag'] = 'PARSE-TIMEOUT'
    except Exception as e:  # keep the recording, record why
        row['flag'] = 'DIGEST-ERROR: %s %s' % (type(e).__name__, str(e)[:100])
    finally:
        for p in (os.path.join(ROOT, 'perf/reports', name + e) for e in ('.md', '.html', '.summary.json')):
            if os.path.exists(p):
                os.remove(p)
        shutil.rmtree(os.path.join(ROOT, 'perf/parsed', name), ignore_errors=True)
        # modindex_<tag>.json cache files stay until the whole pass ends (main removes them)
    return row


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('runs', nargs='*')
    ap.add_argument('--dry-run', action='store_true')
    ap.add_argument('--jobs', type=int, default=3)
    ap.add_argument('--min-age-min', type=int, default=180)
    ap.add_argument('--no-delete', action='store_true')
    ap.add_argument('--delete-flagged-ok', action='store_true',
                    help='delete the raw files of rows already in the CSV that are flagged (after they were looked at)')
    a = ap.parse_args()
    done = {}
    if os.path.exists(CSV):
        for r in csv.DictReader(open(CSV, newline='', encoding='utf-8')):
            done[r['id']] = r
    live = live_run_dirs()
    runs = a.runs or sorted(d for d in os.listdir(os.path.join(ROOT, 'perf/runs'))
                            if os.path.isdir(os.path.join(ROOT, 'perf/runs', d)))
    todo = []
    for run in runs:
        rd = os.path.join(ROOT, 'perf/runs', os.path.basename(run))
        if any(l.startswith(rd + os.sep) or l == rd for l in live):
            print('skip live run', run)
            continue
        for u in units(rd, a.min_age_min * 60):
            todo.append(u + (run,))
    print('%d recording units in %d runs' % (len(todo), len(runs)))
    if a.dry_run:
        print('dry run: nothing parsed or deleted; total %.1f GB' % (sum(size_mb(t[1]) for t in todo) / 1000))
        return
    new = not os.path.exists(CSV)
    fh = open(CSV, 'a', newline='', encoding='utf-8')
    wr = csv.DictWriter(fh, HDR, extrasaction='ignore')
    if new:
        wr.writeheader()
    counter = [0]

    def work(t):
        uid, path, kind, step, run = t
        prev = done.get(uid)
        if prev is None:
            tag = '%d_%d' % (os.getpid(), threading.get_ident() % 100000)  # one modindex cache per worker
            row = parse_one(uid, path, kind, step, run, tag)
            row['deleted'] = ''
            ok = not row.get('flag')
            if ok and not a.no_delete:
                shutil.rmtree(path) if os.path.isdir(path) else os.remove(path)
                row['deleted'] = 'yes'
            with lock:
                wr.writerow(row)
                fh.flush()
        else:
            if (not prev.get('flag') or a.delete_flagged_ok) and not a.no_delete and os.path.exists(path):
                shutil.rmtree(path) if os.path.isdir(path) else os.remove(path)
                print('deleted (already digested)', uid)
            row = prev
        return row

    with ThreadPoolExecutor(a.jobs) as ex:
        n = 0
        for row in ex.map(work, todo):
            n += 1
            if n % 25 == 0 or row.get('flag'):
                print('%d/%d %s %s' % (n, len(todo), row['id'][-60:], row.get('flag', '')), flush=True)
    fh.close()
    for f in glob.glob(os.path.join(ROOT, 'perf/.cache/modindex_*.json')):
        os.remove(f)


if __name__ == '__main__':
    main()
