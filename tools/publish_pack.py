#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Sign a pack version on this machine and publish it to the players' download site
(feature_writeup/plan_update_pipeline.md R33 to R39, releases #11).

  python3 tools/publish_pack.py init                      once: create the signing key, protected by your password
  python3 tools/publish_pack.py publish --version 1.4.0   build, sign, show the changes, ask, push
  python3 tools/publish_pack.py publish --working-tree --no-push    the same on the current files, never pushed
  python3 tools/publish_pack.py --home ~/ce_publish_test publish --list tools/player_pack/test_pack.csv
                                                          a small test pack, signed by a throwaway key
  python3 tools/publish_pack.py --home ~/ce_publish_test --key-home ~/ce_publish publish --list tools/player_pack/test_pack.csv
                                                          the test pack and its history, signed by the real key
  python3 tools/publish_pack.py verify                    check the live site, 10 minutes after a publish
  python3 tools/publish_pack.py check-key                 does the password open the key, and does the key sign?
  python3 tools/publish_pack.py backup <folder>           copy the encrypted key and the version history, e.g. to a USB stick
  python3 tools/publish_pack.py restore <backup folder>   put a backup into an empty publishing folder (a new machine)
  python3 tools/publish_pack.py invite <server address>   the address players add (last step of server setup)

init, publish and check-key ask for the password: run them yourself in a terminal. The password is never an argument.

The files are those of a version staged by tools/build_deploy.py: every path and sha1 comes from
deploy/history/<version>.json. One publish holds both halves: the signed pack is the players' half, and one of its files
(kubejs/pack_server_files.json) lists the server's half for tools/server_launcher (design_server_updates.md 3.1).
The site keeps the newest 3 versions, each in v/<version>-<number>/; the game server names the one it runs. The unmodified AutoModpack jar runs without
Minecraft, signs the pack and writes a static export; before anything is pushed the export is checked against that list
and its signature against the recorded fingerprint. The plain key exists only in /dev/shm while the jar runs.

Publishing folder (~/ce_publish, or --home / CE_PUBLISH_HOME): signing-key.gpg (keep a copy elsewhere), fingerprint.txt,
work/ (AutoModpack's version journal: "backup" copies it), data/, cache/, out/.
"""
import argparse
import contextlib
import csv
import fcntl
import fnmatch
import getpass
import gzip
import hashlib
import json
import os
import re
import shutil
import signal
import subprocess
import sys
import tempfile
import time
import urllib.parse
import urllib.request
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'player_pack'))
import amp
from amp import ROOT, Stop, file_hash

SHM = '/dev/shm'
SHM_PREFIX = 'ce_publish.'       # use_home() adds the publishing folder's own mark
NOTICES = 'licenses/resource_packs.txt'    # in the pack: license texts of the edited packs we hand out ourselves
SITE_DEFAULT = '~/pages/SaintAlfonzo.github.io'
DOCUMENTS = ('head', 'journal', 'head.sig')
VERSIONS = 'v'                             # on the site: v/<version>-<number>/ holds the documents of one version
INDEX = 'v/index.json'                     # the versions on the site, newest first; not signed, only says where to look
BACKUP_CONFIG = 'simplebackups-common.toml'
KEEP_VERSIONS = 3                          # R81
SERVER_LIST = 'kubejs/pack_server_files.json'    # in the pack: the server's half, so the pack's signature covers it
MIN_PASSWORD = 12
TEST_FILES = os.path.join(amp.HERE, 'test_files')      # extra files of the small test pack, laid out like the game folder
HISTORY = ('instance-id', 'server/journal.jsonl', 'server/current-projection.json')    # of work/automodpack
BACKUP_LIST = 'sha256.txt'
FILE_LIMIT = 100 * 1000 * 1000    # GitHub refuses larger files
SITE_LIMIT = 950 * 1000 * 1000    # GitHub Pages: 1 GB per site
LINK_FROM = 1 << 20               # larger files are hard-linked into the work folder, smaller ones copied
NOREPLY = re.compile(r'@users\.noreply\.github\.com$')
HEX64 = re.compile(r'^[0-9a-f]{64}$')

SERVER_TOML = '''modpack-host = false
generate-modpack-on-start = true
self-updater = false
advertise-versions-to-sync = false

[modpack]
name = %(name)s
auto-exclude-server-side-mods = "DISABLED"
exclude = []
editable = ["options.txt"]
merge = ["options.txt"]

[groups.main]
selection = "REQUIRED"

[network]
connection-mode = "HTTP"
bind-address = "127.0.0.1"
bind-port = 25599
fallback-downloads = false

[secrets]
validate = false

[export-http]
directory = "export"
'''


# ── password and key ─────────────────────────────────────────────────────────

def use_home(arg):
	"""The publishing folder; folders in memory carry its mark, so a run only ever cleans up after its own folder."""
	global SHM_PREFIX
	home = amp.publish_home(arg)
	SHM_PREFIX = f'ce_publish.{hashlib.sha1(home.encode()).hexdigest()[:10]}.'
	return home


def ask_password(prompt):
	if not sys.stdin.isatty():
		raise Stop('this step asks for your password: run it yourself in a terminal')
	return getpass.getpass(prompt)


def gpg(args, password, data=None):
	"""gpg with its own empty home (no keyring, no cached password); the password goes through a pipe."""
	home = tempfile.mkdtemp(prefix=SHM_PREFIX, dir=SHM)
	read, write = os.pipe()
	try:
		os.write(write, password.encode() + b'\n')
		os.close(write)
		return subprocess.run(['gpg', '--homedir', home, '--batch', '--quiet', '--no-symkey-cache', '--pinentry-mode', 'loopback',
							   '--passphrase-fd', str(read), *args], input=data, stdout=subprocess.PIPE,
							  stderr=subprocess.PIPE, pass_fds=(read,))
	finally:
		os.close(read)
		subprocess.run(['gpgconf', '--homedir', home, '--kill', 'gpg-agent'], stderr=subprocess.DEVNULL)
		shutil.rmtree(home, ignore_errors=True)


def encrypt(plain, password, path):
	done = gpg(['--symmetric', '--cipher-algo', 'AES256', '--s2k-mode', '3', '--s2k-digest-algo', 'SHA512',
				'--s2k-count', '65011712', '--output', '-'], password, plain)
	if done.returncode:
		raise Stop('gpg could not encrypt the key: ' + done.stderr.decode(errors='replace').strip())
	with open(os.open(path + '.part', os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600), 'wb') as f:
		f.write(done.stdout)
		f.flush()
		os.fsync(f.fileno())
	os.replace(path + '.part', path)


def decrypt(path, password):
	done = gpg(['--decrypt', path], password)
	if done.returncode:
		raise Stop('wrong password, or the key file is damaged')
	return done.stdout


@contextlib.contextmanager
def memory_folder():
	"""A private folder in memory, removed on every way out except a hard kill (the next run removes that one)."""
	folder = tempfile.mkdtemp(prefix=SHM_PREFIX, dir=SHM)
	try:
		yield folder
	finally:
		shutil.rmtree(folder, ignore_errors=True)


def remove_leftovers():
	for name in os.listdir(SHM):
		path = os.path.join(SHM, name)
		if name.startswith(SHM_PREFIX) and os.stat(path, follow_symlinks=False).st_uid == os.getuid():
			shutil.rmtree(path, ignore_errors=True)
			print(f'removed {path}, left by a run that was killed')


KEY_HOME = {}    # publishing folder -> the folder whose key signs for it (--key-home)


def key_paths(home):
	home = KEY_HOME.get(home, home)
	return os.path.join(home, 'signing-key.gpg'), os.path.join(home, 'fingerprint.txt')


def recorded_fingerprint(home):
	path = key_paths(home)[1]
	if not os.path.isfile(path):
		raise Stop('no signing key yet: run "publish_pack.py init" first')
	with open(path, encoding='utf8') as f:
		value = f.read().strip()
	if not HEX64.match(value):
		raise Stop(f'{path} does not hold a fingerprint')
	return value


def init(home):
	key, fingerprint_file = key_paths(home)
	if os.path.exists(key) or os.path.exists(fingerprint_file):
		raise Stop(f'{home} already has a signing key. A new one would lock out every player who has the invite.')
	password = ask_password(f'New password for the signing key (at least {MIN_PASSWORD} characters): ')
	if len(password) < MIN_PASSWORD:
		raise Stop('too short; nothing was created')
	if ask_password('Again: ') != password:
		raise Stop('the two passwords differ; nothing was created')
	with memory_folder() as folder:
		plain = os.path.join(folder, 'signing-key')
		fingerprint = amp.tool(home, 'new-key', plain)
		if not HEX64.match(fingerprint):
			raise Stop(f'unexpected answer from AutoModpack: {fingerprint}')
		with open(plain, 'rb') as f:
			data = f.read()
		encrypt(data, password, key)
		if decrypt(key, password) != data:
			os.remove(key)
			raise Stop('the encrypted key did not read back; nothing was kept')
	with open(fingerprint_file, 'w', encoding='utf8') as f:
		f.write(fingerprint + '\n')
	print(f'signing key: {key}\nfingerprint: {fingerprint}\n'
		  'Copy signing-key.gpg to a USB stick now. Without the file or the password every player needs a new invite.')


def check_key(home):
	"""Opens the key with the password and signs a one-file pack in a temporary folder; the real history is not touched."""
	fingerprint = recorded_fingerprint(home)
	password = ask_password('Password for the signing key: ')
	with tempfile.TemporaryDirectory(prefix='ce-check-') as trial:
		os.makedirs(os.path.join(home, 'cache'), exist_ok=True)
		os.symlink(os.path.join(home, 'cache'), os.path.join(trial, 'cache'))
		KEY_HOME[trial] = KEY_HOME.get(home, home)
		try:
			want = stage(trial, {}, '', 'key check', '{}\n')
			check_export(trial, sign(trial, password), want)
		finally:
			del KEY_HOME[trial]
	print(f'the key opens and signs; fingerprint {fingerprint}')


def backup(home, target):
	"""Copies the encrypted key, the fingerprint and the version history into a new dated folder, then reads them back."""
	recorded_fingerprint(home)
	target = os.path.abspath(os.path.expanduser(target))
	if not os.path.isdir(target):
		raise Stop(f'no such folder: {target}')
	if (target + os.sep).startswith((ROOT + os.sep, home + os.sep)):
		raise Stop('the backup belongs on another disk, not in the instance or the publishing folder')
	files = {os.path.basename(p): p for p in key_paths(home)}
	missing = [n for n, p in files.items() if not os.path.isfile(p)]
	if missing:
		raise Stop(f'missing in the publishing folder: {", ".join(missing)}')
	for rel in HISTORY:
		path = os.path.join(home, 'work', 'automodpack', rel)
		if os.path.isfile(path):
			files['history/' + rel] = path
	folder = os.path.join(target, time.strftime('ce_publish_backup_%Y-%m-%d_%H%M%S'))
	os.mkdir(folder, 0o700)
	sums = {}
	for name, source in files.items():
		path = os.path.join(folder, name)
		os.makedirs(os.path.dirname(path), exist_ok=True)
		shutil.copyfile(source, path)
		with open(path, 'rb') as f:
			os.fsync(f.fileno())
		sums[name] = file_hash(path, 'sha256')
		if sums[name] != file_hash(source, 'sha256'):
			raise Stop(f'{path} does not read back the same: do not trust this disk')
	with open(os.path.join(folder, BACKUP_LIST), 'w', encoding='utf8') as f:
		f.write(''.join(f'{sha}  {name}\n' for name, sha in sums.items()))
	print(f'backup: {folder}\n  key and fingerprint' + (', version history' if len(files) > 2 else '; nothing published yet, so no version history')
		  + '\n  The key in it is still encrypted: the password is not in the backup.')
	return folder


def restore(home, folder):
	"""A backup into a publishing folder that has neither key nor history."""
	folder = os.path.abspath(os.path.expanduser(folder))
	work = os.path.join(home, 'work', 'automodpack')
	if any(map(os.path.exists, key_paths(home))) or os.path.exists(os.path.join(work, HISTORY[1])):
		raise Stop(f'{home} already has a key or a version history: restore only into an empty publishing folder')
	try:
		with open(os.path.join(folder, BACKUP_LIST), encoding='utf8') as f:
			sums = {name: sha for sha, name in (line.rstrip('\n').split('  ', 1) for line in f)}
	except (OSError, ValueError):
		raise Stop(f'{folder} is not a backup made by this script') from None
	names = [os.path.basename(p) for p in key_paths(home)]
	allowed = {*names, *('history/' + rel for rel in HISTORY)}
	if not set(names) <= sums.keys() <= allowed:
		raise Stop(f'{folder}: the file list is not that of a backup')
	for name, sha in sums.items():
		if not os.path.isfile(os.path.join(folder, name)) or file_hash(os.path.join(folder, name), 'sha256') != sha:
			raise Stop(f'{name} in the backup is missing or damaged; nothing was restored')
	for name in sums:
		path = os.path.join(home, name) if name in names else os.path.join(work, name[len('history/'):])
		os.makedirs(os.path.dirname(path), mode=0o700, exist_ok=True)
		with open(os.path.join(folder, name), 'rb') as a, open(os.open(path, os.O_WRONLY | os.O_CREAT, 0o600), 'wb') as b:
			shutil.copyfileobj(a, b)
	print(f'restored {len(sums)} files into {home}; fingerprint {recorded_fingerprint(home)}\nNow run "check-key".')


# ── the pack's files ─────────────────────────────────────────────────────────

def client_files(record):
	"""{path in the game folder: (category, path in the category, sha1)} of a version record's client half.

	Shader packs and switched-off resource packs stay out (R3)."""
	import build_deploy as bd
	left_out = amp.settings()['leave_out']
	enabled = {p[len('file/'):] for p in record['resourcePackOrder'] if p.startswith('file/')}
	out = {}
	for category, files in record['files'].items():
		targets, folder = (bd.CATEGORIES.get(category) or bd.RETIRED_CATEGORIES[category])
		if 'client' not in targets or category == 'shaderpacks':
			continue
		for rel, sha in files.items():
			if category == 'resourcepacks' and rel.split('/')[0] not in enabled:
				continue
			if f'{folder}/{rel}' not in left_out:
				out[f'{folder}/{rel}'] = (category, rel, sha)
	return out


def server_files(record):
	"""The same for the server half, without what only a player's game reads. "@world/" stands for the server's world folder."""
	import build_deploy as bd
	unused = amp.settings()['server_leave_out']

	def needed(category, rel, path):
		if category == 'kubejs' and next((c for pattern, c in bd.KUBEJS_CLASSES if fnmatch.fnmatch(rel, pattern)), '') == 'client':
			return False
		return path not in left_out and not any(fnmatch.fnmatch(path, pattern) for pattern in unused)
	left_out = amp.settings()['leave_out']
	out = {}
	for category, files in record['files'].items():
		targets, folder = (bd.CATEGORIES.get(category) or bd.RETIRED_CATEGORIES[category])
		if 'server' in targets:
			out.update({path: (category, rel, sha) for rel, sha in files.items()
						for path in [f'{folder}/{rel}' if folder else rel] if needed(category, rel, path)})
	for name, rel in bd.world_configs({rel: rel for rel in record['files'].get('defaultconfigs', {})}).items():
		out[f'@world/serverconfig/{name}'] = ('defaultconfigs', rel, record['files']['defaultconfigs'][rel])
	# Straight into config/, where the launcher sets the server's own backup times: Creative Common would put the pack's back.
	backups = out.pop(f'pack_config/{BACKUP_CONFIG}', None)
	if backups:
		out[f'config/{BACKUP_CONFIG}'] = backups
	return out


def places(category, rel, extra):
	"""Where a staged file can be found again, best first."""
	import build_deploy as bd
	if category in ('mods', 'client_mods'):
		yield os.path.join(ROOT, 'mods', rel)
	elif category == 'pack_config':
		yield os.path.join(ROOT, 'config', rel)
	else:
		if category == 'defaultconfigs':
			yield os.path.join(bd.SERVER_CONFIG_EDITS, rel)
		yield os.path.join(ROOT, category, rel)
	yield os.path.join(bd.OUT, category, rel)
	if (category, rel) in extra:
		yield extra[category, rel]


def generated_files(version, folder):
	"""The files build_deploy.py writes while staging, made again: they never sit in the instance."""
	import build_deploy as bd
	files = {'kubejs': {}, 'pack_config': {}}
	with contextlib.redirect_stdout(None):
		bd.stage_pack_version(files, version, folder)
		bd.stage_pack_config(files, folder)
	return {(category, rel): path for category, paths in files.items() for rel, path in paths.items()}


def staged_version(version, folder):
	"""(record, {path: (source, sha1)}) of a version build_deploy.py staged; every file is found by its sha1."""
	import build_deploy as bd
	if not re.fullmatch(r'\d+(\.\d+)+', version):
		raise Stop(f'not a version: {version}')
	if not os.path.isfile(bd.history_path(version)):
		raise Stop(f'{version} is not staged: run "python3 tools/build_deploy.py --version {version}" first')
	with open(bd.history_path(version), encoding='utf8') as f:
		record = json.load(f)
	extra = generated_files(version, folder)
	known, lost = {}, []

	def find(half):
		found = {}
		for target, (category, rel, sha) in sorted(half.items()):
			if (category, rel) not in known:
				known[category, rel] = next((p for p in places(category, rel, extra) if os.path.isfile(p) and file_hash(p) == sha), None)
			if known[category, rel]:
				found[target] = (known[category, rel], sha)
			else:
				lost.append(target)
		return found
	found, record['serverFiles'] = find(client_files(record)), find(server_files(record))
	if lost:
		raise Stop(f'{len(lost)} file(s) changed since {version} was staged, so players would not match the server:\n  '
				   + '\n  '.join(lost[:15]) + ('\n  ...' if len(lost) > 15 else '')
				   + '\nStage a new version with build_deploy.py and publish that one.')
	return record, found


def working_tree(folder):
	"""The same for the instance as it is now: for trials, never pushed."""
	import build_deploy as bd
	pre = bd.Preflight()
	files, mods = bd.collect(pre, config_mode='split', pack_version='0.0.0')
	bd.stage_pack_version(files, '0.0.0', folder)
	bd.stage_pack_config(files, folder)
	for text in pre.warnings + pre.errors:
		print('build_deploy: ' + text)
	enabled, _ = bd.enabled_resource_packs()
	record = {'resourcePackOrder': enabled, 'stamps': bd.jar_stamps(files),
			  'files': {c: {rel: None for rel in paths} for c, paths in files.items()}}
	hashes = {}

	def find(half):
		for _, (c, rel, _) in half.items():
			if (c, rel) not in hashes:
				hashes[c, rel] = file_hash(files[c][rel])
		return {t: (files[c][rel], hashes[c, rel]) for t, (c, rel, _) in half.items()}
	record['serverFiles'] = find(server_files(record))
	return record, find(client_files(record))


def read_list(path):
	"""Rows of a mod list such as test_pack.csv: file (a jar in mods/ or client_mods/), side (both, client), group."""
	with open(path, encoding='utf8', newline='') as f:
		rows = list(csv.DictReader(f))
	bad = [r for r in rows if r.get('side') not in ('both', 'client') or os.path.basename(r.get('file') or '') != r.get('file')]
	if bad or not rows:
		raise Stop(f'{path}: every row needs a jar file name and side "both" or "client"; bad: {bad[:3]}')
	return rows


def listed_jar(name):
	for folder in ('mods', 'client_mods'):
		path = os.path.join(ROOT, folder, name)
		if os.path.isfile(path):
			return path
	raise Stop(f'{name} is in the list but in neither mods/ nor client_mods/')


def listed_pack(path):
	"""A small test pack: the listed mods, the switched-on resource packs and the files of test_files/."""
	import build_deploy as bd
	rows = read_list(path)
	mods = {row['file']: listed_jar(row['file']) for row in rows}
	enabled, _ = bd.enabled_resource_packs()
	changes = amp.settings().get('test_pack', {})
	enabled = [p for p in enabled if p[len('file/'):] not in changes.get('drop_packs', [])]
	enabled += [f'file/{name}' for name in changes.get('add_packs', []) if f'file/{name}' not in enabled]
	found = {f'mods/{name}': (source, file_hash(source)) for name, source in mods.items()}
	for entry in enabled:
		if entry.startswith('file/') and not bd.players_own_pack(entry):
			source = os.path.join(ROOT, 'resourcepacks', entry[len('file/'):])
			if os.path.isdir(source):
				raise Stop(f'{source}: a resource pack that is a folder; only zip files can go in the pack')
			if not os.path.isfile(source):   # the game ignores a missing pack too
				print(f'switched on in options.txt but not in resourcepacks/, left out: {entry[len("file/"):]}')
				enabled = [p for p in enabled if p != entry]
				continue
			target = f'resourcepacks/{entry[len("file/"):]}'
			if target not in amp.settings()['leave_out']:
				found[target] = (source, file_hash(source))
	for d, _, names in os.walk(TEST_FILES):
		for n in names:
			source = os.path.join(d, n)
			found[os.path.relpath(source, TEST_FILES).replace(os.sep, '/')] = (source, file_hash(source))
	# keybinds.txt of test_files/ is not a file of its own: its lines join the ones options_txt() writes.
	extra, keys = found.pop('keybinds.txt', None), ''
	if extra:
		with open(extra[0], encoding='utf8') as f:
			keys = f.read()
	server = {f'mods/{row["file"]}': found[f'mods/{row["file"]}'] for row in rows if row['side'] == 'both'}
	server.update({path: found[path] for path in found
				   if path.startswith(('kubejs/server_scripts/', 'kubejs/startup_scripts/'))})
	return {'optionsExtra': keys, 'resourcePackOrder': enabled, 'stamps': bd.jar_stamps({'mods': mods}), 'serverFiles': server}, found


def broken_mod(path):
	"""A mod that asks for another one that does not exist, on servers only: the server does not start, players' games do."""
	with zipfile.ZipFile(path, 'w') as z:
		for name, text in (('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\n'), ('pack.mcmeta', '{"pack":{"description":"","pack_format":9}}'),
						   ('META-INF/mods.toml', 'modLoader="lowcodefml"\nloaderVersion="[43,)"\nlicense="GPL-3.0-only"\n[[mods]]\nmodId="cebroken"\n'
							'version="1"\ndisplayName="Rollback test"\ndisplayTest="IGNORE_ALL_VERSION"\n[[dependencies.cebroken]]\nmodId="not_there"\n'
							'mandatory=true\nversionRange="*"\nordering="NONE"\nside="SERVER"\n')):
			z.writestr(zipfile.ZipInfo(name, (1980, 1, 1, 0, 0, 0)), text)
	return path


def add_broken(home, record, found):
	"""For the rollback test: the small test pack with a mod no server starts with."""
	name = 'cebroken-1.jar'
	source = broken_mod(os.path.join(home, 'cache', name))
	found[f'mods/{name}'] = record['serverFiles'][f'mods/{name}'] = (source, file_hash(source))
	record['stamps'][name] = {'version': 'test'}      # counts as our own


def download_links():
	"""{sha1: address} of the files other sites hand out: the pack manifest's mods and the donor jars."""
	links = {}
	with open(os.path.join(ROOT, 'pack', 'manifest.json'), encoding='utf8') as f:
		mods = json.load(f)['mods']
	for mod in mods:
		source = mod.get('source')
		if not isinstance(source, dict):
			continue
		if (source.get('modrinth') or {}).get('download'):
			links[mod['sha1']] = source['modrinth']['download']
		elif source.get('curseforge'):
			number = source['curseforge']['fileId']
			links[mod['sha1']] = (f'https://mediafilez.forgecdn.net/files/{number // 1000}/{number % 1000}/'
								  + urllib.parse.quote(mod['file']))
	with open(os.path.join(ROOT, 'tools', 'donor_fetch', 'donors.csv'), encoding='utf8', newline='') as f:
		links.update({row['sha1']: row['url'] for row in csv.DictReader(f) if row['method'] == 'direct'})
	return links


def browser_only():
	"""Names of the files whose authors allow no download by a program: the settings' mods and such donor jars."""
	with open(os.path.join(ROOT, 'tools', 'donor_fetch', 'donors.csv'), encoding='utf8', newline='') as f:
		return set(amp.settings()['browser_only']) | {row['file'] for row in csv.DictReader(f) if row['method'] == 'browser'}


def server_list(home, record, label):
	"""(text of SERVER_LIST, {path: (source, sha1)} of the files the site itself must carry for the server).

	A file is fetched from "url", from the site when it has none, or put in place by the owner ("hand": its author
	allows no other downloads, R76)."""
	conf = amp.settings()
	by_hand, links = browser_only(), download_links()
	files, hosted, foreign = {}, {}, []
	pin = conf['automodpack']
	jar, launcher = amp.amp_jar(home), amp.launcher_jar(home)
	if pin['url']:
		links[file_hash(jar)] = pin['url']
	extra = {f'mods/{pin["file"]}': (jar, file_hash(jar)), 'updater/launcher.jar': (launcher, file_hash(launcher))}
	for path, (source, sha) in sorted({**record.get('serverFiles', {}), **extra}.items()):
		entry = files[path] = {'sha1': sha, 'size': os.path.getsize(source)}
		if os.path.basename(path) in by_hand:
			entry['hand'] = True
		elif sha in links:
			entry['url'] = links[sha]
		else:
			hosted[path] = (source, sha)
			if path.endswith(('.jar', '.zip')) and path not in extra and os.path.basename(path) not in (record.get('stamps') or ()):
				foreign.append(path)
	if foreign:
		raise Stop('no download address in pack/manifest.json, and not our own jar, so the public site would have to carry it:\n  '
				   + '\n  '.join(foreign))
	return json.dumps({'schema': 1, 'version': label, 'minecraft': conf['test_server']['minecraft'],
					   'forge': conf['test_server']['forge'], 'files': files}, indent=0, ensure_ascii=False) + '\n', hosted


def options_txt(record):
	"""Partial options.txt that switches the pack's resource packs on; merged into the player's own file."""
	import build_deploy as bd
	packs = [p for p in record['resourcePackOrder'] if p.startswith('file/') and not bd.players_own_pack(p)]
	flagged = bd.enabled_resource_packs()[1]
	return ''.join(f'{key}:{json.dumps(["...", *values], ensure_ascii=False)}\n' for key, values in (
		('resourcePacks', packs), ('incompatibleResourcePacks', [p for p in packs if p in flagged])) if values)


def stage(home, found, options, label, server_text):
	"""Writes AutoModpack's input folder; returns {path: sha1} of what the published pack must contain."""
	work = os.path.join(home, 'work')
	group = os.path.join(work, 'automodpack', 'host-modpack', 'main')
	shutil.rmtree(group, ignore_errors=True)
	want = {}
	for target, (source, sha) in found.items():
		path = os.path.join(group, target)
		os.makedirs(os.path.dirname(path), exist_ok=True)
		if os.path.getsize(source) >= LINK_FROM:
			try:
				os.link(source, path)
			except OSError:
				shutil.copyfile(source, path)
		else:
			shutil.copyfile(source, path)
		want[target] = sha
	if options:
		os.makedirs(group, exist_ok=True)
		path = os.path.join(group, 'options.txt')
		with open(path, 'w', encoding='utf8') as f:
			f.write(options)
		want['options.txt'] = file_hash(path)
	path = os.path.join(group, SERVER_LIST)
	os.makedirs(os.path.dirname(path), exist_ok=True)
	with open(path, 'w', encoding='utf8') as f:
		f.write(server_text)
	want[SERVER_LIST] = file_hash(path)
	path = os.path.join(group, NOTICES)
	os.makedirs(os.path.dirname(path), exist_ok=True)
	shutil.copyfile(os.path.join(amp.HERE, 'resource_pack_notices.txt'), path)
	want[NOTICES] = file_hash(path)
	with open(os.path.join(work, 'automodpack', 'server.toml'), 'w', encoding='utf8') as f:
		f.write(SERVER_TOML % {'name': json.dumps(amp.settings()['pack_name'])})
	with open(os.path.join(work, 'automodpack', 'host-modpack', 'patch-notes.md'), 'w', encoding='utf8') as f:
		f.write(f'Version {label}\n')
	return want


# ── signing and checks ───────────────────────────────────────────────────────

def pack_files(export):
	"""{path: sha1} the exported pack gives players."""
	with open(os.path.join(export, 'head'), encoding='utf8') as f:
		groups = json.load(f)['policy']['groups']
	return {path: entry['sha1'] for group in groups.values() for kind in ('files', 'merges')
			for path, entry in (group.get(kind) or {}).items()}


def sign(home, password):
	"""Runs AutoModpack once with the key in memory; returns (export folder, log)."""
	work = os.path.join(home, 'work')
	export = os.path.join(work, 'export')
	shutil.rmtree(export, ignore_errors=True)
	link = os.path.join(work, 'automodpack', 'credentials', 'signing-key')
	os.makedirs(os.path.dirname(link), mode=0o700, exist_ok=True)
	with memory_folder() as folder:
		plain = os.path.join(folder, 'signing-key')
		with open(os.open(plain, os.O_WRONLY | os.O_CREAT, 0o600), 'wb') as f:
			f.write(decrypt(key_paths(home)[0], password))
		if amp.tool(home, 'fingerprint', plain) != recorded_fingerprint(home):
			raise Stop('the key file does not belong to fingerprint.txt')
		with contextlib.suppress(FileNotFoundError):
			os.remove(link)
		os.symlink(plain, link)
		try:
			# Hosting is off, so the jar publishes, exports, then stops with "Modpack host failed to start".
			# The exit code says nothing; check_export() decides.
			done = amp.java(home, '-Dorg.apache.logging.log4j.level=INFO', 'pl.skidam.automodpack_core.Server', cwd=work)
		finally:
			os.remove(link)
	log = os.path.join(home, 'last_run.log')
	with open(log, 'w', encoding='utf8') as f:
		f.write(done.stdout)
	if not all(os.path.isfile(os.path.join(export, d)) for d in DOCUMENTS):
		problems = [line for line in done.stdout.splitlines() if re.search(r'\b(WARN|ERROR)\b', line)
					and 'host failed to start' not in line]
		raise Stop(f'AutoModpack made no signed export (whole log: {log}):\n  ' + '\n  '.join(problems[-8:] or ['no reason given']))
	return export


def check_export(home, export, want):
	"""The signature is ours and the pack holds exactly the files asked for."""
	signer = amp.tool(home, 'verify', export)
	if signer != recorded_fingerprint(home):
		raise Stop(f'the export is signed by {signer}, not by your key')
	have = pack_files(export)
	if have != want:
		odd = sorted(set(have.items()) ^ set(want.items()))
		raise Stop('the signed pack is not the staged one:\n  ' + '\n  '.join(sorted({p for p, _ in odd})[:15]))
	objects = os.path.join(export, 'objects')
	hosted = {name: os.path.getsize(os.path.join(objects, name)) for name in os.listdir(objects)}
	for name, size in hosted.items():
		if file_hash(os.path.join(objects, name)) != name:
			raise Stop(f'exported file {name} is damaged')
		if size >= FILE_LIMIT:
			raise Stop(f'exported file {name} is {size / 1e6:.0f} MB; GitHub refuses files of 100 MB and more')
	return hosted


def add_server_files(home, export, hosted, for_server, record):
	"""The server's own files join the export; and no mod counts as downloadable that opens in a player's browser."""
	with open(os.path.join(home, 'last_run.log'), encoding='utf8') as f:
		browser = {os.path.basename(p) for p in re.findall(r'Players will download (.+?) in their browser', f.read())}
	new = sorted(browser & {os.path.basename(p) for p in record.get('serverFiles', {})} - browser_only())
	if new:
		raise Stop('these mods allow no downloads by programs; add them to "browser_only" in tools/player_pack/settings.json:\n  '
				   + '\n  '.join(new))
	for path, (source, sha) in for_server.items():
		target = os.path.join(export, 'objects', sha)
		if not os.path.isfile(target):
			shutil.copyfile(source, target)
			if file_hash(target) != sha:
				raise Stop(f'{path} changed while publishing')
		hosted[sha] = os.path.getsize(target)


def privacy_patterns():
	"""The owner's private terms (untracked .privacy_terms) and home folder paths."""
	path = os.path.join(ROOT, '.privacy_terms')
	if not os.path.isfile(path):
		raise Stop('.privacy_terms is missing, so the public files cannot be checked for private data')
	with open(path, encoding='utf8') as f:
		terms = [line.strip() for line in f if line.strip() and not line.startswith('#')]
	return re.compile('|'.join([*map(re.escape, terms), r'/home/[a-z]', r'[a-z]:\\\\?users\\']).encode(), re.I)


def check_privacy(export, want, hosted):
	"""No file the public site would carry holds private data. Jars, images and sounds are not looked into."""
	pattern, hits = privacy_patterns(), []
	for path, sha in sorted(want.items()):
		if sha not in hosted or path.lower().endswith(('.jar', '.png', '.ogg')):
			continue
		with open(os.path.join(export, 'objects', sha), 'rb') as f:
			data = f.read()
		if path.endswith('.gz'):
			data = gzip.decompress(data)
		if pattern.search(path.encode()) or pattern.search(data):
			hits.append(path)
	if hits:
		raise Stop('private data (a .privacy_terms entry or a home folder path) in files the public site would carry:\n  '
				   + '\n  '.join(hits[:20]))


def report(before, want, hosted, record, home):
	"""Prints what players will get; the full list goes to last_changes.txt."""
	lines = [f'+ {p}' for p in sorted(want.keys() - before.keys())]
	lines += [f'~ {p}' for p in sorted(p for p in want.keys() & before.keys() if want[p] != before[p])]
	lines += [f'- {p}' for p in sorted(before.keys() - want.keys())]
	path = os.path.join(home, 'last_changes.txt')
	with open(path, 'w', encoding='utf8') as f:
		f.write('\n'.join(lines) + '\n')
	print(f'\n{len(want)} files in the pack: ' + ', '.join(
		f'{sum(line[0] == mark for line in lines)} {word}' for mark, word in (('+', 'new'), ('~', 'changed'), ('-', 'removed'))))
	jars = [line for line in lines if line.endswith('.jar')]
	for line in jars[:40]:
		print('  ' + line)
	if len(jars) > 40:
		print(f'  ... {len(jars) - 40} more jars')
	print(f'  whole list: {path}')
	print(f'{len(hosted)} files, {sum(hosted.values()) / 1e6:.0f} MB, come from the public site; the rest from Modrinth and CurseForge')
	with open(os.path.join(home, 'last_run.log'), encoding='utf8') as f:
		browser = sorted(set(re.findall(r'Players will download (.+?) in their browser', f.read())))
	if browser:
		print(f'{len(browser)} open in the player\'s browser (the author blocks other downloads): '
			  + ', '.join(os.path.basename(p) for p in browser))
	own, cleared = set(record.get('stamps') or ()), amp.settings()['may_share']
	foreign = sorted(p for p, sha in want.items() if sha in hosted and p.endswith(('.jar', '.zip'))
					 and os.path.basename(p) not in own and p not in cleared)
	if foreign:
		print('Not on Modrinth or CurseForge and without our jar stamp, so the PUBLIC site would carry them. Check that you may share each:')
		for p in foreign:
			print('  ' + p)


# ── the site repository ──────────────────────────────────────────────────────

def git(site, *args, check=True):
	done = subprocess.run(['git', '-C', site, *args], text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
	if check and done.returncode:
		raise Stop(f'git {" ".join(args[:2])} failed in {site}:\n  {done.stdout.strip()}')
	return done.stdout.strip()


def check_site(site, remote):
	if not os.path.isdir(os.path.join(site, '.git')):
		raise Stop(f'no site repository at {site} (--site)')
	if git(site, 'remote', 'get-url', 'origin') != remote:
		raise Stop(f'{site} does not push to {remote}')
	if git(site, 'branch', '--show-current') != 'main':
		raise Stop(f'{site} is not on branch main')
	if git(site, 'status', '--porcelain'):
		raise Stop(f'{site} has uncommitted changes')
	if not NOREPLY.search(git(site, 'config', 'user.email', check=False)):
		raise Stop(f'{site}: git user.email is not a GitHub noreply address, and commits there are public')
	git(site, 'fetch', '--quiet', 'origin', 'main')
	if git(site, 'rev-parse', 'HEAD') != git(site, 'rev-parse', 'origin/main'):
		raise Stop(f'{site} and GitHub differ: push or pull there first')


def versions(site):
	"""The versions on the site, newest first: [{"folder", "number", "version"}]."""
	path = os.path.join(site, INDEX)
	if not os.path.isfile(path):
		return []
	with open(path, encoding='utf8') as f:
		return json.load(f)['versions']


def newest(site):
	"""The folder with the newest version's documents: None on an empty site, the site itself in the layout before folders."""
	listed = versions(site)
	if listed:
		return os.path.join(site, VERSIONS, listed[0]['folder'])
	return site if os.path.isfile(os.path.join(site, 'head')) else None


def check_history(site, export):
	"""The live journal must be the start of the new one, or players' games would see a different pack."""
	live = newest(site)
	if not live:
		return
	with open(os.path.join(live, 'journal'), 'rb') as a, open(os.path.join(export, 'journal'), 'rb') as b:
		if not b.read().startswith(a.read()):
			raise Stop('the version journal in the publishing folder does not continue the published one: '
					   'restore work/ from a backup (or from the machine that published last)')


def objects_of(folder, objects):
	"""Names in objects/ that the version in this folder needs: the pack's files, its policy, the server's files."""
	with open(os.path.join(folder, 'head'), encoding='utf8') as f:
		names = {json.load(f)['policySha1']}
	pack = pack_files(folder)
	names |= set(pack.values())
	listing = os.path.join(objects, pack.get(SERVER_LIST, '-'))
	if os.path.isfile(listing):
		with open(listing, encoding='utf8') as f:
			names |= {entry['sha1'] for entry in json.load(f)['files'].values()}
	return names


def update_site(home, site, export, hosted, label):
	"""Adds the export as the newest version, drops versions past KEEP_VERSIONS and the files only they used."""
	objects = os.path.join(site, 'objects')
	os.makedirs(objects, exist_ok=True)
	for name in hosted:
		if not os.path.isfile(os.path.join(objects, name)):
			shutil.copyfile(os.path.join(export, 'objects', name), os.path.join(objects, name))
	with open(os.path.join(export, 'head'), encoding='utf8') as f:
		number = json.load(f)['journalHead']
	entry = {'folder': f'{label}-{number}', 'number': number, 'version': label}
	listed = [entry, *(v for v in versions(site) if v['number'] != number)][:KEEP_VERSIONS]
	folder = os.path.join(site, VERSIONS, entry['folder'])
	os.makedirs(folder, exist_ok=True)
	for name in DOCUMENTS:
		shutil.copyfile(os.path.join(export, name), os.path.join(folder, name))
		with contextlib.suppress(FileNotFoundError):    # the layout before folders
			os.remove(os.path.join(site, name))
	with open(os.path.join(site, INDEX), 'w', encoding='utf8') as f:
		json.dump({'schema': 1, 'versions': listed}, f, indent=1)
		f.write('\n')
	needed = set()
	for name in os.listdir(os.path.join(site, VERSIONS)):
		path = os.path.join(site, VERSIONS, name)
		if name in {v['folder'] for v in listed}:
			needed |= objects_of(path, objects)
		elif os.path.isdir(path):
			shutil.rmtree(path)
	for name in os.listdir(objects):
		if name not in needed:
			os.remove(os.path.join(objects, name))
	open(os.path.join(site, '.nojekyll'), 'a').close()
	total = sum(os.path.getsize(os.path.join(d, f)) for d, _, names in os.walk(site) if '.git' not in d.split(os.sep) for f in names)
	if total > SITE_LIMIT:
		git(site, 'reset', '--hard', '--quiet')
		git(site, 'clean', '-fdq', 'objects', VERSIONS)
		raise Stop(f'the site would be {total / 1e6:.0f} MB; GitHub Pages allows 1 GB. Nothing was pushed.')
	return entry['folder']


def publish(home, site, version, push, listing=None, broken=False):
	remote = amp.settings()['site']['remote']
	if listing and push and home == os.path.abspath(os.path.expanduser('~/ce_publish')):
		raise Stop('a test pack must not start the real version history: use --home ~/ce_publish_test')
	if home in KEY_HOME and not listing:
		raise Stop('--key-home is for the small test pack (--list) only')
	label = 'test' if listing else version or 'trial'
	recorded_fingerprint(home)
	if push:
		check_site(site, remote)
	with tempfile.TemporaryDirectory(prefix='ce-pack-') as folder:
		print('collecting the files...')
		if listing:
			record, found = listed_pack(listing)
			if broken:
				add_broken(home, record, found)
		else:
			record, found = staged_version(version, folder) if version else working_tree(folder)
		text, for_server = server_list(home, record, label)
		want = stage(home, found, options_txt(record) + record.get('optionsExtra', ''), label, text)
	password = ask_password('Password for the signing key: ')
	print('building and signing (looks every mod up on Modrinth and CurseForge)...')
	export = sign(home, password)
	del password
	hosted = check_export(home, export, want)
	add_server_files(home, export, hosted, for_server, record)
	check_privacy(export, {**{path: sha for path, (_, sha) in for_server.items()}, **want}, hosted)
	before = pack_files(newest(site)) if newest(site) else {}
	report(before, want, hosted, record, home)
	if not push:
		print(f'\nNot pushed. The signed export is in {export}')
		return
	check_history(site, export)
	answer = f'publish {label}'
	if input(f'\nEveryone with the invite gets this. Type "{answer}" to push it, anything else to stop: ').strip() != answer:
		raise Stop('stopped; nothing was pushed')
	folder = update_site(home, site, export, hosted, label)
	git(site, 'add', '-A', '--', '.')
	git(site, 'commit', '--quiet', '-m', f'Pack {label}')
	git(site, 'push', '--quiet', 'origin', 'main')
	print('Back up the new version history now: publish_pack.py backup <folder on another disk>')
	print(f'pushed {label} as {VERSIONS}/{folder}. GitHub keeps old copies for 10 minutes: then run "publish_pack.py verify". '
		  'Servers with the launcher find it at their next check, or with "serverpack update".')


def fetch(url):
	request = urllib.request.Request(url, headers={'User-Agent': 'pack-publish-script'})
	with urllib.request.urlopen(request, timeout=60) as r:
		return r.read()


def verify(home, site):
	"""The live documents are the ones pushed, signed by our key, and the site's jars can be downloaded."""
	url, local = amp.settings()['site']['url'], newest(site)
	if not local:
		raise Stop('nothing is published')
	where = os.path.relpath(local, site).replace(os.sep, '/').lstrip('.')
	with tempfile.TemporaryDirectory() as folder:
		for rel, own in [(f'{where}/{name}'.lstrip('/'), os.path.join(local, name)) for name in DOCUMENTS] + (
				[(INDEX, os.path.join(site, INDEX))] if where else []):
			path = os.path.join(folder, os.path.basename(rel))
			with open(path, 'wb') as f:
				f.write(fetch(f'{url}/{rel}'))
			if file_hash(path) != file_hash(own):
				raise Stop(f'{url}/{rel} is not the pushed one yet: wait and try again')
		if amp.tool(home, 'verify', folder) != recorded_fingerprint(home):
			raise Stop('the live site is NOT signed by your key')
		jars = {sha: path for path, sha in pack_files(folder).items() if path.endswith('.jar') or path == SERVER_LIST}
	hosted = [sha for sha in jars if os.path.isfile(os.path.join(site, 'objects', sha))]
	with tempfile.TemporaryDirectory() as folder:
		for sha in hosted:
			path = os.path.join(folder, 'object')
			with open(path, 'wb') as f:
				f.write(fetch(f'{url}/objects/{sha}'))
			if file_hash(path) != sha:
				raise Stop(f'{jars[sha]} arrives damaged from the site')
	print(f'live site {where or "/"}: signed by your key, same as pushed, {len(hosted)} file(s) downloaded and checked')


def main():
	ap = argparse.ArgumentParser(description='Sign a pack version and publish it to the download site.')
	ap.add_argument('--home', help='publishing folder (default ~/ce_publish)')
	ap.add_argument('--key-home', help='sign and check with the key of this publishing folder (small test pack only)')
	ap.add_argument('--site', default=SITE_DEFAULT, help=f'site repository (default {SITE_DEFAULT})')
	sub = ap.add_subparsers(dest='command', required=True)
	sub.add_parser('init', help='create the signing key')
	p = sub.add_parser('publish', help='build, sign, show, ask, push')
	p.add_argument('--version', help='a version staged with build_deploy.py')
	p.add_argument('--working-tree', action='store_true', help='the current files instead; needs --no-push')
	p.add_argument('--list', help='a small test pack: the mods of this CSV list and the resource packs')
	p.add_argument('--broken', action='store_true', help='with --list: add a mod no server starts with (rollback test)')
	p.add_argument('--no-push', action='store_true', help='stop after the signed export')
	sub.add_parser('verify', help='check the live site')
	sub.add_parser('check-key', help='test the password and the key without publishing')
	p = sub.add_parser('backup', help='copy the encrypted key and the version history to another disk')
	p.add_argument('folder')
	p = sub.add_parser('restore', help='put a backup into an empty publishing folder')
	p.add_argument('folder')
	p = sub.add_parser('invite', help='the address players add')
	p.add_argument('address')
	args = ap.parse_args()
	if args.command == 'publish' and sum(map(bool, (args.version, args.working_tree, args.list))) != 1:
		ap.error('publish needs one of --version, --list, or --working-tree with --no-push')
	if args.command == 'publish' and args.broken and not args.list:
		ap.error('--broken is for the small test pack (--list) only')
	if args.command == 'publish' and args.working_tree and not args.no_push:
		ap.error('--working-tree is for trials only: add --no-push')

	def stop(*_):
		raise Stop('interrupted')
	for s in (signal.SIGTERM, signal.SIGHUP):
		signal.signal(s, stop)
	try:
		home = use_home(args.home)
		if args.key_home:
			if args.command not in ('publish', 'verify', 'invite', 'check-key'):
				raise Stop(f'--key-home does not go with {args.command}')
			KEY_HOME[home] = os.path.abspath(os.path.expanduser(args.key_home))
		site = os.path.abspath(os.path.expanduser(args.site))
		with open(os.path.join(home, '.lock'), 'w') as lock:
			try:
				fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
			except OSError:
				raise Stop('another publish_pack.py is running') from None
			remove_leftovers()
			if args.command == 'init':
				init(home)
			elif args.command == 'publish':
				publish(home, site, args.version, not args.no_push, args.list, args.broken)
			elif args.command == 'verify':
				verify(home, site)
			elif args.command == 'check-key':
				check_key(home)
			elif args.command == 'backup':
				backup(home, args.folder)
			elif args.command == 'restore':
				restore(home, args.folder)
			else:
				if not re.fullmatch(r'[A-Za-z0-9.\-]+(:\d{1,5})?', args.address):
					raise Stop(f'not a server address: {args.address}')
				print(f'{args.address}#amp2={recorded_fingerprint(home)}')
	except (Stop, KeyboardInterrupt) as e:
		sys.exit(f'ERROR: {e or "interrupted"}')


if __name__ == '__main__':
	main()
