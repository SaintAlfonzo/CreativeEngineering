#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Acceptance checks of the process slim-down (feature_writeup/todo/prompt_process_slimdown.md).

Usage: python3 tools/slimdown_check.py rules
  rules  CLAUDE.md length, every link in CLAUDE.md resolves, every agent note is linked from the table of contents
         (feature_writeup/agent_notes/README.md), and no skill or agent file names a CLAUDE.md section that is gone.
Exit 0 when every check passes, 1 otherwise.
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CLAUDE = ROOT / 'CLAUDE.md'
NOTES = ROOT / 'feature_writeup' / 'agent_notes'
TOC = NOTES / 'README.md'
MAX_CLAUDE_LINES = 120
LINK = re.compile(r'\[[^\]]*\]\(([^)\s]+)\)')


def slug(text):
	text = re.sub(r'[`*_]', '', text.strip().lower())
	return re.sub(r'\s+', '-', re.sub(r'[^\w\s-]', '', text))


def links(path):
	"""(line number, target) of every relative markdown link in a file."""
	out = []
	for n, line in enumerate(path.read_text(encoding='utf-8').splitlines(), 1):
		for target in LINK.findall(line):
			if not re.match(r'[a-z]+:', target):
				out.append((n, target))
	return out


def resolve(src, target):
	"""(path, anchor) of a relative link, or None when the file is missing."""
	file_part, _, anchor = target.partition('#')
	path = (src.parent / file_part).resolve() if file_part else src.resolve()
	return (path, anchor) if path.exists() else None


def anchors(path):
	return {slug(m.group(1)) for m in re.finditer(r'^#+\s+(.*)$', path.read_text(encoding='utf-8'), re.M)}


def claude_sections():
	"""Headings and bold labels of CLAUDE.md, lower case: the names other files may cite."""
	text = CLAUDE.read_text(encoding='utf-8')
	names = {m.group(1).strip().lower() for m in re.finditer(r'^#+\s+(.*)$', text, re.M)}
	names |= {m.group(1).strip(' .').lower() for m in re.finditer(r'\*\*([^*]+)\*\*', text)}
	return names


def check_rules():
	errors = []
	lines = CLAUDE.read_text(encoding='utf-8').splitlines()
	if len(lines) > MAX_CLAUDE_LINES:
		errors.append('CLAUDE.md has %d lines (limit %d)' % (len(lines), MAX_CLAUDE_LINES))
	for src in (CLAUDE, TOC):
		for n, target in links(src):
			hit = resolve(src, target)
			if hit is None:
				errors.append('%s:%d: link does not resolve: %s' % (src.relative_to(ROOT), n, target))
			elif hit[1] and hit[0].suffix == '.md' and hit[1] not in anchors(hit[0]):
				errors.append('%s:%d: anchor not found: %s' % (src.relative_to(ROOT), n, target))
	if not any(resolve(CLAUDE, t) and resolve(CLAUDE, t)[0] == TOC.resolve() for _, t in links(CLAUDE)):
		errors.append('CLAUDE.md does not link the table of contents %s' % TOC.relative_to(ROOT))
	linked = {resolve(TOC, t)[0] for _, t in links(TOC) if resolve(TOC, t)}
	for note in sorted(NOTES.glob('*.md')):
		if note.name != 'README.md' and note.resolve() not in linked:
			errors.append('note not reachable from the table of contents: %s' % note.relative_to(ROOT))
	sections = claude_sections()
	cite = re.compile(r'CLAUDE\.md[^"\n]{0,3}"([^"]+)"|CLAUDE\.md#([\w-]+)')
	claude_anchors = anchors(CLAUDE)
	for md in sorted((ROOT / '.claude').rglob('*.md')):
		for n, line in enumerate(md.read_text(encoding='utf-8').splitlines(), 1):
			for name, anchor in cite.findall(line):
				if name and name.strip(' .').lower() not in sections:
					errors.append('%s:%d: cites a CLAUDE.md section that is gone: "%s"' % (md.relative_to(ROOT), n, name))
				if anchor and anchor not in claude_anchors:
					errors.append('%s:%d: CLAUDE.md anchor not found: #%s' % (md.relative_to(ROOT), n, anchor))
			for target in LINK.findall(line):
				if 'CLAUDE.md' in target or 'agent_notes/README.md' in target:
					if resolve(md, target) is None:
						errors.append('%s:%d: link does not resolve: %s' % (md.relative_to(ROOT), n, target))
	print('rules: CLAUDE.md %d lines, %d notes, %d linked from the table of contents'
		% (len(lines), len(list(NOTES.glob('*.md'))) - 1, len(linked)))
	return errors


def main(argv):
	checks = {'rules': check_rules}
	if len(argv) != 2 or argv[1] not in checks:
		print(__doc__.strip())
		return 2
	errors = checks[argv[1]]()
	for e in errors:
		print('FAIL ' + e)
	print('%s: %s' % (argv[1], 'FAIL (%d)' % len(errors) if errors else 'OK'))
	return 1 if errors else 0


if __name__ == '__main__':
	sys.exit(main(sys.argv))
