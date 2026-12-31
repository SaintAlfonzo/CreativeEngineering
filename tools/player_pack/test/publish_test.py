# SPDX-License-Identifier: GPL-3.0-only
"""Offline checks of publish_pack.py and build_starter_zip.py: test keys, temp folders, a bare repository as GitHub.
Run through tools/test_publish_pack.sh. Uses only files AutoModpack never looks up on Modrinth or CurseForge."""
import contextlib
import functools
import http.server
import io
import json
import os
import shutil
import ssl
import subprocess
import sys
import tempfile
import threading
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
TOOLS = os.path.dirname(os.path.dirname(HERE))
sys.path[:0] = [TOOLS, os.path.join(TOOLS, 'player_pack')]
import amp
import build_starter_zip
import publish_pack as pp

PASSWORD = 'correct horse battery'
passed = 0


def ok(name, condition):
	global passed
	if not condition:
		sys.exit(f'FAIL {name}')
	passed += 1
	print(f'ok   {name}')


def refuses(name, text, call, *args):
	try:
		with contextlib.redirect_stdout(io.StringIO()):
			call(*args)
	except amp.Stop as e:
		ok(name, text in str(e))
	else:
		sys.exit(f'FAIL {name}: not refused')


def quiet(call, *args):
	out = io.StringIO()
	with contextlib.redirect_stdout(out):
		call(*args)
	return out.getvalue()


def git(*args):
	return subprocess.run(['git', *args], check=True, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT).stdout.strip()


def plain_keys(*folders):
	hits = []
	for folder in folders:
		for d, _, names in os.walk(folder):
			for n in names:
				path = os.path.join(d, n)
				if os.path.isfile(path) and os.stat(path).st_uid == os.getuid() and os.path.getsize(path) < 1 << 20:
					with open(path, 'rb') as f:
						if b'automodpack-signing-key' in f.read():
							hits.append(path)
	return hits


def in_memory():
	return [n for n in os.listdir(pp.SHM) if n.startswith(pp.SHM_PREFIX)]


@contextlib.contextmanager
def local_site(folder, t):
	"""The folder over https on this machine, under a throwaway certificate."""
	key, cert = os.path.join(t, 'web.key'), os.path.join(t, 'web.pem')
	if not os.path.exists(cert):
		subprocess.run(['openssl', 'req', '-x509', '-newkey', 'rsa:2048', '-nodes', '-keyout', key, '-out', cert, '-days', '2',
						'-subj', '/CN=localhost', '-addext', 'subjectAltName=DNS:localhost'], check=True, stderr=subprocess.DEVNULL)

	class Site(http.server.SimpleHTTPRequestHandler):
		protocol_version = 'HTTP/1.1'

		def __init__(self, *args):
			super().__init__(*args, directory=folder)

		def log_message(self, *args):
			pass

	server = http.server.ThreadingHTTPServer(('127.0.0.1', 0), Site)
	server.daemon_threads = True
	context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
	context.load_cert_chain(cert, key)
	server.socket = context.wrap_socket(server.socket, server_side=True)
	threading.Thread(target=server.serve_forever, daemon=True).start()
	try:
		yield server
	finally:
		server.shutdown()
		server.server_close()


with tempfile.TemporaryDirectory() as t:
	home = pp.use_home(os.path.join(t, 'home'))
	real = os.path.expanduser('~/ce_publish/cache')
	if os.path.isdir(real):
		shutil.copytree(real, os.path.join(home, 'cache'))
	remote, site, src = (os.path.join(t, n) for n in ('remote.git', 'site', 'src'))
	git('init', '-q', '--bare', '-b', 'main', remote)
	git('clone', '-q', remote, site)
	git('-C', site, 'checkout', '-q', '-B', 'main')
	git('-C', site, 'config', 'user.name', 'test')
	git('-C', site, 'config', 'user.email', '1+test@users.noreply.github.com')
	with open(os.path.join(site, 'index.html'), 'w') as f:
		f.write('landing')
	git('-C', site, 'add', '.')
	git('-C', site, 'commit', '-qm', 'landing')
	git('-C', site, 'push', '-q', 'origin', 'main')
	settings = amp.settings()
	settings['site']['remote'] = remote
	amp.settings = lambda: settings
	files = {}

	def put(rel, text):
		path = os.path.join(src, rel)
		os.makedirs(os.path.dirname(path), exist_ok=True)
		with open(path, 'w') as f:
			f.write(text)
		files[rel] = (path, amp.file_hash(path))

	for_server = lambda: {p: f for p, f in files.items() if not p.startswith('pack_config/')}
	pp.staged_version = lambda version, folder: ({'resourcePackOrder': ['vanilla', 'file/A.zip'], 'stamps': {}, 'serverFiles': for_server()}, dict(files))
	shipped = lambda: git('-C', remote, 'log', '--format=%s', 'main').splitlines()

	refuses('no terminal: no password prompt', 'terminal', pp.ask_password, '')
	answers = []
	pp.ask_password = lambda prompt: answers.pop(0)
	answers[:] = ['short']
	refuses('short password', 'too short', pp.init, home)
	answers[:] = [PASSWORD, PASSWORD + 'x']
	refuses('two different passwords', 'differ', pp.init, home)
	ok('nothing created by refused runs', not os.path.exists(pp.key_paths(home)[0]))
	answers[:] = [PASSWORD, PASSWORD]
	quiet(pp.init, home)
	fingerprint = pp.recorded_fingerprint(home)
	ok('key file: private, encrypted', os.stat(pp.key_paths(home)[0]).st_mode & 0o777 == 0o600 and not plain_keys(home))
	refuses('second init', 'already has', pp.init, home)

	put('config/a.txt', 'one')
	put('kubejs/server_scripts/s.js', '// server script')
	put('pack_config/.hidden', 'dot file')
	say = []
	pp.input = lambda prompt: say.pop(0)
	answers[:] = ['wrong password']
	refuses('wrong password', 'wrong password', pp.publish, home, site, '1.0.0', True)
	answers[:], say[:] = [PASSWORD], ['yes']
	refuses('unclear answer pushes nothing', 'stopped', pp.publish, home, site, '1.0.0', True)
	ok('site unchanged after the refusal', shipped() == ['landing'] and not git('-C', site, 'status', '--porcelain'))
	answers[:], say[:] = [PASSWORD], ['publish 1.0.0']
	quiet(pp.publish, home, site, '1.0.0', True)
	ok('first version pushed', shipped() == ['Pack 1.0.0', 'landing'])
	ok('landing page kept', open(os.path.join(site, 'index.html')).read() == 'landing')
	ok('pack holds every file, server scripts and dot files too',
	   set(pp.pack_files(pp.newest(site))) == set(files) | {'options.txt', pp.NOTICES, pp.SERVER_LIST})
	ok('site is signed by the key', amp.tool(home, 'verify', pp.newest(site)) == fingerprint)
	ok('no plain key left', not plain_keys(home, site) and not in_memory())

	old = files['config/a.txt'][1]
	put('config/a.txt', 'two')
	answers[:], say[:] = [PASSWORD], ['publish 1.1.0']
	text = quiet(pp.publish, home, site, '1.1.0', True)
	ok('changes are counted', '0 new, 2 changed, 0 removed' in text)
	ok('the older version stays complete', os.path.isfile(os.path.join(site, 'objects', old)) and len(pp.versions(site)) == 2)
	del files['pack_config/.hidden']
	answers[:], say[:] = [PASSWORD], ['publish 1.2.0']
	text = quiet(pp.publish, home, site, '1.2.0', True)
	ok('removed file is reported', '0 new, 1 changed, 1 removed' in text)
	ok('three versions stay', [v['version'] for v in pp.versions(site)] == ['1.2.0', '1.1.0', '1.0.0'] and os.path.isfile(os.path.join(site, 'objects', old)))
	put('config/b.txt', 'b')
	answers[:], say[:] = [PASSWORD], ['publish 1.2.0']
	quiet(pp.publish, home, site, '1.2.0', True)
	ok('the fourth one keeps the oldest and its files', [v['version'] for v in pp.versions(site)] == ['1.2.0', '1.2.0', '1.1.0', '1.0.0']
	   and os.path.isfile(os.path.join(site, 'objects', old)) and len(os.listdir(os.path.join(site, 'v'))) == 5)
	ok('every version on the site has all its files', all(
		sha in os.listdir(os.path.join(site, 'objects')) for v in pp.versions(site)
		for sha in set(pp.pack_files(os.path.join(site, 'v', v['folder'])).values())))

	# What a player's game makes of a signed pack: the pinned jar's own client code against a local copy of the site.
	classes = os.path.join(t, 'classes')
	done = subprocess.run(['javac', '-proc:none', '-cp', amp.classpath(home), '-d', classes, os.path.join(HERE, 'ClientCheck.java')],
						  text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
	ok('client check compiles' + ('' if not done.returncode else ':\n' + done.stdout), not done.returncode)
	client = lambda *args: amp.java(home, 'ClientCheck', *args, timeout=60, classes=os.pathsep.join([classes, amp.client_jar(home), ''])).stdout
	serve = os.path.join(t, 'serve')
	with open(os.path.join(pp.newest(site), 'head'), encoding='utf8') as f:
		pack_id = json.load(f)['policy']['modpackId']
	other_home = os.path.join(t, 'other')
	os.makedirs(other_home)
	shutil.copytree(os.path.join(home, 'cache'), os.path.join(other_home, 'cache'))
	answers[:] = [PASSWORD, PASSWORD]
	quiet(pp.init, other_home)
	other_print = pp.recorded_fingerprint(other_home)

	def joins(name, saved=fingerprint, number=0):
		out = client(os.path.join(t, 'game-' + name), str(web.server_port), '/v/' + pp.versions(serve)[number]['folder'], pack_id, saved)
		return next((line for line in out.splitlines() if line.startswith('RESULT ')), out[-600:])

	def served(**changes):
		shutil.rmtree(serve, ignore_errors=True)
		shutil.copytree(site, serve, ignore=shutil.ignore_patterns('.git'))
		for doc, change in changes.items():
			path = os.path.join(pp.newest(serve), doc.replace('_', '.'))
			with open(path, 'rb') as f:
				data = f.read()
			os.remove(path)
			if change:
				with open(path, 'wb') as f:
					f.write(change(data))

	with local_site(serve, t) as web:
		served()
		ok('game: takes the pack signed by the saved key', joins('good') .startswith('RESULT accepted'))
		ok('game: another saved key is an identity mismatch', joins('foreign', other_print) == f'RESULT identity mismatch, presented {fingerprint}')
		served(head_sig=None)
		ok('game: refuses an unsigned pack', joins('unsigned').startswith('RESULT identity mismatch, presented null'))
		served(head_sig=lambda b: b[:200] + bytes([b[200] ^ 1]) + b[201:])
		ok('game: refuses a damaged signature', 'accepted' not in joins('damaged'))
		served(head=lambda b: b.replace(b'config/a.txt', b'config/b.txt'))
		ok('game: refuses a changed file list under the old signature', 'accepted' not in joins('changed'))

	# Key check, backup and restore, the test pack signed with another folder's key.
	before = pp.file_hash(os.path.join(home, 'work', 'automodpack', 'server', 'journal.jsonl'))
	answers[:] = [PASSWORD]
	ok('check-key signs without touching the history', fingerprint in quiet(pp.check_key, home)
	   and before == pp.file_hash(os.path.join(home, 'work', 'automodpack', 'server', 'journal.jsonl')))
	answers[:] = ['wrong password']
	refuses('check-key with a wrong password', 'wrong password', pp.check_key, home)
	disk = os.path.join(t, 'usb')
	os.mkdir(disk)
	refuses('a backup inside the publishing folder', 'another disk', pp.backup, home, os.path.join(home, 'cache'))
	quiet(pp.backup, home, disk)
	saved = os.path.join(disk, os.listdir(disk)[0])
	ok('the backup holds no plain key', not plain_keys(disk))
	refuses('restore over a key', 'already has', pp.restore, home, saved)
	new_home = os.path.join(t, 'new-machine')
	os.makedirs(new_home)
	shutil.copytree(saved, saved + '-bad')
	with open(os.path.join(saved + '-bad', 'signing-key.gpg'), 'ab') as f:
		f.write(b'x')
	refuses('a damaged backup', 'nothing was restored', pp.restore, new_home, saved + '-bad')
	quiet(pp.restore, new_home, saved)
	shutil.copytree(os.path.join(home, 'cache'), os.path.join(new_home, 'cache'))
	answers[:], say[:] = [PASSWORD], ['publish 1.2.1']
	quiet(pp.publish, new_home, site, '1.2.1', True)
	ok('a restored machine continues the history', shipped()[0] == 'Pack 1.2.1' and amp.tool(home, 'verify', pp.newest(site)) == fingerprint)
	shutil.rmtree(os.path.join(home, 'work'))
	shutil.copytree(os.path.join(new_home, 'work'), os.path.join(home, 'work'))
	pp.KEY_HOME[home] = other_home
	refuses('--key-home without --list', 'test pack', pp.publish, home, site, '1.2.2', True)
	real_list, pp.listed_pack = pp.listed_pack, lambda listing: ({'resourcePackOrder': [], 'stamps': {}, 'serverFiles': for_server()}, dict(files))
	answers[:], say[:] = [PASSWORD], ['publish test']
	quiet(pp.publish, home, site, None, True, 'list')
	ok('the test pack goes on under the other key', amp.tool(home, 'verify', pp.newest(site)) == other_print)
	pp.listed_pack = real_list
	del pp.KEY_HOME[home]
	with local_site(serve, t) as web:
		served()
		ok('game: a new key is refused under the old pin', joins('rekey') == f'RESULT identity mismatch, presented {other_print}')
		ok('game: the new pinned address is accepted', joins('repin', other_print) .startswith('RESULT accepted'))
	put('config/a.txt', 'three')
	answers[:], say[:] = [PASSWORD], ['publish 1.2.2']
	quiet(pp.publish, home, site, '1.2.2', True)
	# The game server names the version's folder at each join, so it picks the version, back to an older one too.
	served()
	token = lambda number: json.load(open(os.path.join(serve, 'v', pp.versions(serve)[number]['folder'], 'head'), encoding='utf8'))['contentToken']
	with local_site(serve, t) as web:
		seen = [joins('moved', number=n) for n in (2, 0, 2)]
		ok('game: takes the version of the folder it is sent to' + f': {seen}', token(0) != token(2)
		   and seen == ['RESULT accepted ' + token(n) for n in (2, 0, 2)])
	with open(os.path.join(site, 'objects', pp.pack_files(pp.newest(site))[pp.SERVER_LIST]), encoding='utf8') as f:
		listing = json.load(f)['files']
	ok('server list: the server\'s half, our AutoModpack build and the launcher from the site',
	   {'config/a.txt', 'kubejs/server_scripts/s.js', 'updater/launcher.jar'} <= set(listing) and not any(p.startswith('pack_config/') for p in listing)
	   and 'url' not in listing[f'mods/{settings["automodpack"]["file"]}']
	   and os.path.isfile(os.path.join(site, 'objects', listing[f'mods/{settings["automodpack"]["file"]}']['sha1']))
	   and os.path.isfile(os.path.join(site, 'objects', listing['updater/launcher.jar']['sha1'])))
	record = {'files': {'mods': {'a.jar': 1}, 'client_mods': {'c.jar': 1}, 'server': {'LaunchServer.sh': 1, 'LaunchServer.bat': 1, 'perf/dump.sh': 1, 'perf/dump.ps1': 1},
						'kubejs': {'assets/x/lang/en_us.json': 1, 'client_scripts/c.js': 1, 'server_scripts/s.js': 1, 'data/x/tags/items/t.json': 1,
								   'assets/creativetips/loading_tips/tips.json': 1},
						'pack_config': {pp.BACKUP_CONFIG: 1, 'other.toml': 1}}}
	ok('server list: no client files, no Windows or unused scripts, backup settings straight in config/',
	   set(pp.server_files(record)) == {'mods/a.jar', 'perf/dump.sh', 'kubejs/server_scripts/s.js', 'kubejs/data/x/tags/items/t.json',
										'kubejs/assets/creativetips/loading_tips/tips.json', f'config/{pp.BACKUP_CONFIG}', 'pack_config/other.toml'})
	# The real launcher reads this real publish (its own cases: tools/test_server_launcher.sh).
	server = os.path.join(t, 'server')
	os.makedirs(os.path.join(server, 'updater', 'lib'))
	os.makedirs(os.path.join(server, 'automodpack'))
	os.makedirs(os.path.join(server, 'mods'))
	with open(os.path.join(server, 'mods', 'behave.txt'), 'w') as f:
		f.write('ok')
	shutil.copyfile(amp.launcher_jar(home), os.path.join(server, 'updater', 'launcher.jar'))
	for name, path in amp.launcher_libs(home).items():
		shutil.copyfile(path, os.path.join(server, 'updater', 'lib', name))
	subprocess.run(['javac', '-proc:none', '-cp', amp.classpath(home), '-d', classes, os.path.join(TOOLS, 'server_launcher', 'test', 'FakeGame.java'),
					amp.LAUNCHER_LINK], check=True)
	web = http.server.ThreadingHTTPServer(('127.0.0.1', 0), functools.partial(http.server.SimpleHTTPRequestHandler, directory=serve))
	threading.Thread(target=web.serve_forever, daemon=True).start()
	with open(os.path.join(server, 'updater', 'settings.properties'), 'w') as f:
		f.write(f'site=http://127.0.0.1:{web.server_port}\nfingerprint={fingerprint}\nwarn=1s\nupdate.check=\n')
	with open(os.path.join(server, 'automodpack', 'server.toml'), 'w') as f:
		f.write(f'advertised-host = "127.0.0.1"\nadvertised-documents-path = "/v/{pp.versions(serve)[2]["folder"]}"\n')
	run = subprocess.Popen(['java', '-jar', 'updater/launcher.jar', 'java', '-Xmx64m', '-cp', os.pathsep.join([classes, amp.classpath(home)]), 'FakeGame'], cwd=server, text=True,
						   stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
	threading.Timer(40, run.kill).start()
	run.stdin.write('serverpack check\n')
	run.stdin.flush()
	last = ''
	for last in run.stdout:
		if 'update available' in last or 'check failed' in last or 'up to date' in last or 'unknown which' in last:
			break
	run.stdin.write('serverpack stop\n')
	run.stdin.flush()
	run.communicate(timeout=30)
	web.shutdown()
	ok(f'launcher: finds the newest version of this publish: {last.strip()}', 'update available: 1.2.2' in last)

	put('config/a.txt', 'log written to /home/' + 'somebody/x')
	answers[:], say[:] = [PASSWORD], ['publish 1.2.1']
	refuses('home folder path in a public file', 'private data', pp.publish, home, site, '1.2.1', True)
	put('config/a.txt', 'two')

	export = os.path.join(home, 'work', 'export')
	refuses('a file that was not asked for', 'not the staged one', pp.check_export, home, export, {'config/a.txt': 'x'})
	with open(os.path.join(export, 'head'), 'a') as f:
		f.write(' ')
	refuses('changed head', 'does not cover this head', pp.check_export, home, export, {})
	with open(pp.key_paths(home)[1], 'w') as f:
		f.write('0' * 64)
	refuses('another key', 'not by your key', pp.check_export, home, pp.newest(site), {})
	with open(pp.key_paths(home)[1], 'w') as f:
		f.write(fingerprint)

	shutil.rmtree(os.path.join(home, 'work'))
	shutil.rmtree(os.path.join(home, 'data'))
	answers[:], say[:] = [PASSWORD], ['publish 1.3.0']
	refuses('lost version journal', 'does not continue', pp.publish, home, site, '1.3.0', True)
	with open(os.path.join(site, 'stray'), 'w') as f:
		f.write('x')
	refuses('dirty site folder', 'uncommitted', pp.check_site, site, remote)
	os.remove(os.path.join(site, 'stray'))
	git('-C', site, 'config', 'user.email', 'someone@example.com')
	refuses('public email address', 'noreply', pp.check_site, site, remote)
	ok('no plain key left after all runs', not plain_keys(home, site) and not in_memory())

	os.mkdir(os.path.join(pp.SHM, pp.SHM_PREFIX + 'killed'))
	other = tempfile.mkdtemp(prefix='ce_publish.other.', dir=pp.SHM)
	quiet(pp.remove_leftovers)
	ok('a killed run is cleaned up, another folder\'s run is not', not in_memory() and os.path.isdir(other))
	os.rmdir(other)

	with open(os.path.join(amp.HERE, 'resource_pack_notices.txt'), encoding='utf8') as f:
		notices = f.read()
	ok('every shared pack has its license notice', all(p in notices for p in settings['may_share']))

	record, found = {'serverFiles': {}, 'stamps': {}}, {}
	pp.add_broken(home, record, found)
	first = found['mods/cebroken-1.jar']
	pp.add_broken(home, record, found)
	ok('the rollback test adds one server mod, the same each time', found['mods/cebroken-1.jar'] == first == record['serverFiles']['mods/cebroken-1.jar']
	   and list(found) == ['mods/cebroken-1.jar'])
	rows = pp.read_list(os.path.join(amp.HERE, 'test_pack.csv'))
	ok('test list has both sides and no file twice', {r['side'] for r in rows} == {'both', 'client'}
	   and len({r['file'] for r in rows}) == len(rows))
	refuses('a listed jar that is not there', 'neither', pp.listed_jar, 'no-such.jar')
	listing = os.path.join(t, 'list.csv')
	with open(listing, 'w') as f:
		f.write('file,side,group\n../x.jar,both,x\n')
	refuses('a path in the list', 'every row needs', pp.read_list, listing)
	refuses('a test pack with the real key', 'real version history', pp.publish,
			os.path.abspath(os.path.expanduser('~/ce_publish')), site, None, True, listing) if os.path.isfile(
				pp.key_paths(os.path.expanduser('~/ce_publish'))[1]) else None

	out = os.path.join(t, 'starter.zip')
	build_starter_zip.build(home, out)
	first = amp.file_hash(out)
	build_starter_zip.build(home, out)
	ok('starter zip is reproducible', amp.file_hash(out) == first)
	with zipfile.ZipFile(out) as z:
		cfg = z.read('instance.cfg').decode()
		ok('starter zip holds only the six files', sorted(z.namelist()) == sorted((
			'mmc-pack.json', 'instance.cfg', f'{build_starter_zip.ICON}.png', 'licenses.txt',
			f'.minecraft/mods/{os.path.basename(amp.client_jar(home))}', '.minecraft/automodpack/client.toml')))
		notice = z.read('licenses.txt').decode()
		ok('licenses.txt says whether AutoModpack is modified',
		   ('modified for this pack' if settings['automodpack'].get('client_fix') else ', unmodified') in notice)
	ok('no launch commands', 'Command' not in cfg)
	ok('no memory value while it is a placeholder', settings['starter']['max_memory_mb'] is not None or 'Mem' not in cfg)
print(f'publish_pack: {passed} checks passed')
