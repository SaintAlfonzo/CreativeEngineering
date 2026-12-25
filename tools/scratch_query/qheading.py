#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""The heading of a batch row, `## ID | title`, split the same way by qrun.py and qrows.py."""
import re

# older queue headings: `SQ-WG30-E01 **PASS 2026-10-30**: ...`, the verdict after the id. A bracket after the id stays part of
# it (`SQ-X-01 (rerun)` is its own row)
BARE = re.compile(r'([A-Z]+(?:-[A-Za-z0-9.]+)+)\s+(\*\*.*)')


def split_heading(text):
	"""(id, title) of the text after `## `."""
	rid, _, title = text.partition('|')
	m = BARE.fullmatch(text.strip())
	return (m.group(1), m.group(2).strip()) if m else (rid.strip(), title.strip())
