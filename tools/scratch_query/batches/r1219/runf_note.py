#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""r1219 runner F: append one run note (section 7 of scratch_run_2026-12-18.md, before section 8).
    runf_note.py "TEXT"   (text after the time; the line gets '- YYYY-MM-DD HH:MM runner F: ' and is wrapped at 120)"""
import datetime, sys, textwrap
p = 'feature_writeup/testing/scratch_run_2026-12-18.md'
s = open(p).read()
head = '- %s runner F: ' % datetime.datetime.now().strftime('%Y-%m-%d %H:%M')
text = '\n'.join(textwrap.wrap(head + sys.argv[1], 120, subsequent_indent='  ', break_on_hyphens=False, break_long_words=False))
mark = '\n## 8. Final verdicts'
i = s.index(mark)
s = s[:i].rstrip('\n') + '\n' + text + '\n' + s[i:]
open(p, 'w').write(s)
