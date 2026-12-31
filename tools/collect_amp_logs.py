#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Saves the update pipeline's logs of one game folder (player instance or server) for a bug report.

  python3 collect_amp_logs.py <game folder> <label>      e.g. ~/ce2-server after-rollback

Writes ~/amp_logs/<time>_<label>.tar.gz. Run it after every step of a test: AutoModpack's helper and window logs are
overwritten at each run. Addresses, player names, ids, invite fingerprints, tokens and home folders are masked;
read the result through before sending it to anybody. On a server, "serverpack logs <label>" does the same (Logs.java: keep
the files and masks of both alike).
"""
import gzip
import io
import os
import re
import sys
import tarfile
import time

WANTED = ('logs/latest.log', 'logs/debug.log', 'logs/launcher_log.txt', 'logs/kubejs/startup.log', 'logs/kubejs/server.log',
		  'logs/kubejs/client.log', 'updater/launcher.log', 'updater/state.json', 'updater/status.json', 'updater/settings.properties',
		  'automodpack/server.toml', 'automodpack/client.toml', 'automodpack/helper/last-helper-run.log',
		  'automodpack/helper/last-gui-run.log')
NAMES = (r'Setting user: (\w{2,16})', r'UUID of player (\w{2,16}) is', r'\]: (\w{2,16}) joined the game',
		 r'(\w{2,16}) has not installed AutoModpack', r'\]: (\w{2,16})\[/',
		 r'command from (?!console:|game:)(\w{2,16}):')
MASKS = (
	(r'(--(?:accessToken|uuid|username|xuid|clientId)[= ,]+)[^ ,\]]+', r'\1***'),
	(r'((?:secret|token|password)["\']?\s*[=:]\s*["\']?)[^\s"\',}]+', r'\1***'),
	(r'[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}', '<uuid>'),
	(r'\b(amp[12]=)[0-9a-f]{64}', r'\1<fingerprint>'),
	(r'(/\[)[0-9a-fA-F:.%]+(\]:\d)', r'\1<address>\2'),
	(r'\b(?!127\.0\.0\.1\b)(?!0\.0\.0\.0\b)(?:\d{1,3}\.){3}\d{1,3}\b(?![-+\w])', '<address>'),
	(r'(/home/|/Users/|C:\\Users\\)[^/\\\s:"\']+', r'\1<user>'),
)


def read(path):
	opener = gzip.open if path.endswith('.gz') else open
	with opener(path, 'rt', encoding='utf8', errors='replace') as f:
		return f.read()


def main():
	if len(sys.argv) != 3 or not re.fullmatch(r'[\w.-]+', sys.argv[2]):
		sys.exit(__doc__)
	game, label = os.path.expanduser(sys.argv[1]), sys.argv[2]
	found = [p for p in WANTED if os.path.isfile(os.path.join(game, p))]
	for folder in ('logs', 'crash-reports'):
		base = os.path.join(game, folder)
		if os.path.isdir(base):      # the older runs of the last day
			found += [f'{folder}/{n}' for n in os.listdir(base) if n.endswith(('.log.gz', '.txt')) and f'{folder}/{n}' not in found
					  and time.time() - os.path.getmtime(os.path.join(base, n)) < 86400]
	if not found:
		sys.exit(f'no logs under {game}')
	texts = {p: read(os.path.join(game, p)) for p in found}
	names = {m for text in texts.values() for pattern in NAMES for m in re.findall(pattern, text)}
	out = os.path.expanduser(f'~/amp_logs/{time.strftime("%Y-%m-%d_%H%M%S")}_{label}.tar.gz')
	os.makedirs(os.path.dirname(out), mode=0o700, exist_ok=True)
	with tarfile.open(out, 'w:gz') as tar:
		for path, text in sorted(texts.items()):
			for pattern, repl in MASKS:
				text = re.sub(pattern, repl, text)
			for i, name in enumerate(sorted(names)):
				text = re.sub(rf'\b{re.escape(name)}\b', f'<player{i + 1}>', text)
			data = text.encode()
			info = tarfile.TarInfo(path.removesuffix('.gz'))
			info.size, info.mtime = len(data), int(time.time())
			tar.addfile(info, io.BytesIO(data))
	print(f'{out}: {len(texts)} files, {len(names)} player name(s) masked')


if __name__ == '__main__':
	main()
