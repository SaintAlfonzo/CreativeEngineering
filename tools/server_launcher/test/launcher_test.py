# SPDX-License-Identifier: GPL-3.0-only
"""Runs the server launcher against a stand-in game (FakeGame.java) and a signed site on this machine; every case has its own
server folder and they run side by side. No Minecraft. Run: tools/test_server_launcher.sh [case ...]"""
import concurrent.futures
import datetime
import functools
import gzip
import hashlib
import http.server
import json
import os
import shutil
import signal
import subprocess
import sys
import tarfile
import tempfile
import threading
import time
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
TOOLS = os.path.dirname(os.path.dirname(HERE))
sys.path.insert(0, os.path.join(TOOLS, 'player_pack'))
import amp

HOME = amp.publish_home('~/ce_publish_test')
sha1 = lambda data: hashlib.sha1(data).hexdigest()


def read(*parts):
	with open(os.path.join(*parts), encoding='utf8') as f:
		return f.read()


def write(text, *parts):
	path = os.path.join(*parts)
	os.makedirs(os.path.dirname(path), exist_ok=True)
	with open(path, 'w', encoding='utf8') as f:
		f.write(text)


class Case:
	"""One server folder, its site and one launcher at a time."""

	def __init__(self, root, name, classes):
		self.name, self.failed, self.count, self.classes, self.process = name, [], 0, classes, None
		self.site, self.server = os.path.join(root, name, 'site'), os.path.join(root, name, 'server')
		os.makedirs(os.path.join(self.site, 'objects'))
		handler = functools.partial(type('Quiet', (http.server.SimpleHTTPRequestHandler,), {'log_message': lambda *a: None}),
									directory=self.site)
		self.web = http.server.ThreadingHTTPServer(('127.0.0.1', 0), handler)
		self.web.daemon_threads = True
		threading.Thread(target=self.web.serve_forever, daemon=True).start()
		self.versions = []
		self.signer = subprocess.Popen(['java', '-cp', classes, 'SignTool', os.path.join(root, name, 'key')], text=True,
									   stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)
		self.fingerprint = self.signer.stdout.readline().strip()

	def ok(self, what, condition):
		self.count += 1
		if not condition:
			self.failed.append(f'{self.name}: {what}')

	def publish(self, version, files, hand=()):
		number = len(self.versions) + 1
		entries = {}
		for path, text in files.items():
			data = text.encode()
			entries[path] = {'sha1': sha1(data), 'size': len(data)}
			if path in hand:
				entries[path]['hand'] = True
			else:
				write(text, self.site, 'objects', sha1(data))
		listing = json.dumps({'schema': 1, 'version': version, 'files': entries})
		write(listing, self.site, 'objects', sha1(listing.encode()))
		folder = f'{version}-{number}'
		write(json.dumps({'journalHead': number, 'policy': {'groups': {'main': {'files': {
			'kubejs/pack_server_files.json': {'sha1': sha1(listing.encode())}}}}}}), self.site, 'v', folder, 'head')
		write('journal', self.site, 'v', folder, 'journal')
		self.sign(folder)
		self.versions.insert(0, {'folder': folder, 'number': number, 'version': version})
		self.index()
		return folder

	def index(self):
		write(json.dumps({'versions': self.versions}), self.site, 'v', 'index.json')

	def sign(self, folder):
		self.signer.stdin.write(os.path.join(self.site, 'v', folder) + '\n')
		self.signer.stdin.flush()
		assert self.signer.stdout.readline().strip() == 'signed'

	def set_up(self, folder, files, **settings):
		"""A server that runs this version, as the setup script leaves it."""
		for path, text in files.items():
			write(text, self.server, path.replace('@world', 'world'))
		write('level-name=world\n', self.server, 'server.properties')
		write(f'[network]\nadvertised-host = "127.0.0.1"\nadvertised-documents-path = "/v/{folder}"\nadvertised-port = 443\n', self.server, 'automodpack', 'server.toml')
		write('played', self.server, 'world', 'region', 'r.0.0.mca')
		write('level', self.server, 'world', 'level.dat')
		lib = os.path.join(self.server, 'updater', 'lib')
		os.makedirs(lib)
		for name, path in amp.launcher_libs(HOME).items():
			os.symlink(path, os.path.join(lib, name))
		shutil.copyfile(amp.launcher_jar(HOME), os.path.join(self.server, 'updater', 'launcher.jar'))
		values = {'site': f'http://127.0.0.1:{self.web.server_port}', 'fingerprint': self.fingerprint, 'update.check': '',
				  'warn': '1s', 'start.timeout': '20s', 'healthy.after': '1s', 'watch': '4s', 'stop.timeout': '8s', 'hang': '4s', **settings}
		write(''.join(f'{k}={v}\n' for k, v in values.items()), self.server, 'updater', 'settings.properties')

	def start(self, options=('-Xmx64m',)):
		self.lines = []
		self.process = subprocess.Popen(['java', '-Xmx128m', '-Dlauncher.linger=2', '-jar', 'updater/launcher.jar', 'java', *options,
										 '-cp', self.classes, 'FakeGame'], cwd=self.server, text=True, stdin=subprocess.PIPE,
										stdout=subprocess.PIPE, stderr=subprocess.STDOUT)

		def pump(p=self.process, lines=self.lines):
			for line in p.stdout:
				lines.append(line.rstrip())
		threading.Thread(target=pump, daemon=True).start()

	def type(self, line):
		self.process.stdin.write(line + '\n')
		self.process.stdin.flush()

	def sees(self, text, seconds=40, times=1):
		"""Waits for a console line; the case fails when it does not come."""
		end = time.time() + seconds
		while time.time() < end:
			if sum(text in line for line in self.lines) >= times:
				self.count += 1
				return True
			time.sleep(0.05)
		self.failed.append(f'{self.name}: no "{text}" (x{times}) in:\n    ' + '\n    '.join(self.lines[-14:]))
		return False

	def exits(self, code, seconds=30):
		try:
			have = self.process.wait(seconds)
		except subprocess.TimeoutExpired:
			have = 'still running'
		self.ok(f'exit code {have}, not {code}', have == code)

	def state(self):
		return json.loads(read(self.server, 'updater', 'state.json'))

	def stop(self):
		if self.process and self.process.poll() is None:
			self.type('serverpack stop')
			self.exits(0)

	def close(self):
		if self.process and self.process.poll() is None:
			self.process.terminate()
			try:
				self.process.wait(20)
			except subprocess.TimeoutExpired:
				self.process.kill()
		self.signer.stdin.close()
		self.signer.wait()
		self.web.shutdown()


ONE = {'mods/behave.txt': 'ok', 'mods/old.jar': 'old', 'config/kept.toml': 'pack', 'config/changed.toml': 'one', 'config/gone.toml': 'gone',
	   '@world/serverconfig/s.toml': 'one'}


def two(**changes):
	files = {**ONE, 'mods/new.jar': 'new', 'config/changed.toml': 'two', '@world/serverconfig/s.toml': 'two',
			 'updater/launcher.jar': 'next launcher', **changes}
	del files['mods/old.jar'], files['config/gone.toml']
	return files


def update(c):
	c.set_up(c.publish('1.0', ONE), ONE)
	write('mine', c.server, 'mods', 'own.jar')
	write('edited here', c.server, 'config', 'kept.toml')
	c.start()
	c.sees('Done (')
	c.type('/serverpack check')
	c.sees('up to date: 1.0 (1.0-1)')
	folder = c.publish('1.1', two())
	c.type('serverpack check')
	c.sees('update available: 1.1')
	c.ok('a check changes nothing', os.path.exists(os.path.join(c.server, 'mods', 'old.jar')))
	c.type('serverpack update')
	c.sees('downloaded 1.1')
	c.sees('Done (', times=2)
	c.ok('closed while checking', os.path.exists(os.path.join(c.server, 'updater', 'closed')))
	c.sees('now running 1.1')
	c.ok('open afterwards', not os.path.exists(os.path.join(c.server, 'updater', 'closed')))
	c.sees('the update is finished')
	s = c.server
	c.ok('players were warned', 'console say Server update to 1.1 in 1 second' in read(s, 'world', 'log.txt'))
	c.ok('new mod in, old mod out', os.path.exists(os.path.join(s, 'mods', 'new.jar')) and not os.path.exists(os.path.join(s, 'mods', 'old.jar')))
	c.ok('the admin\'s own mod stays', read(s, 'mods', 'own.jar') == 'mine')
	c.ok('an edited config the pack did not change stays', read(s, 'config', 'kept.toml') == 'edited here')
	c.ok('a config the pack changed is replaced, a dropped one goes', read(s, 'config', 'changed.toml') == 'two'
		 and not os.path.exists(os.path.join(s, 'config', 'gone.toml')))
	c.ok('world config is updated', read(s, 'world', 'serverconfig', 's.toml') == 'two')
	c.ok('players are sent to the new folder', f'advertised-documents-path = "/v/{folder}"' in read(s, 'automodpack', 'server.toml'))
	c.ok('the launcher waits for its next start', read(s, 'updater', 'launcher-next.jar') == 'next launcher')
	saved = os.path.join(s, 'updater', 'backups', os.listdir(os.path.join(s, 'updater', 'backups'))[0])
	c.ok('the backup holds world and old files', read(saved, 'world', 'region', 'r.0.0.mca') == 'played' and read(saved, 'files', 'mods', 'old.jar') == 'old')
	c.type('serverpack rollback now')
	c.sees('the server is back on 1.0')
	c.ok('rollback: files and folder', read(s, 'mods', 'old.jar') == 'old' and not os.path.exists(os.path.join(s, 'mods', 'new.jar'))
		 and read(s, 'config', 'kept.toml') == 'edited here' and '/v/1.0-1"' in read(s, 'automodpack', 'server.toml'))
	c.stop()


def new_server(c):
	"""--install fills an empty server; the first update then knows what to remove."""
	c.publish('0.9', ONE)
	c.publish('1.0', {**ONE, 'mods/blocked.jar': 'blocked'}, hand=('mods/blocked.jar',))
	c.set_up('none', {})
	shutil.rmtree(os.path.join(c.server, 'world'))
	install = lambda: subprocess.run(['java', '-jar', 'updater/launcher.jar', '--install'], cwd=c.server, text=True, stdout=subprocess.PIPE).stdout
	c.ok('names the missing file', 'updater/drop/ first: blocked.jar' in install() and not os.path.exists(os.path.join(c.server, 'mods')))
	write('blocked', c.server, 'updater', 'drop', 'blocked.jar')
	c.ok('installs the newest version', 'installed 1.0 (1.0-2)' in install() and read(c.server, 'mods', 'blocked.jar') == 'blocked')
	c.ok('names its folder, makes no world', '/v/1.0-2"' in read(c.server, 'automodpack', 'server.toml') and not os.path.exists(os.path.join(c.server, 'world')))
	c.ok('only once', 'already installed' in install())
	c.publish('1.1', two())
	c.start()
	c.sees('Done (')
	c.type('serverpack update now')
	c.sees('now running 1.1')
	c.ok('the first update removes files', not os.path.exists(os.path.join(c.server, 'mods', 'old.jar')))
	c.stop()


def crash_on_start(c):
	c.set_up(c.publish('1.0', ONE), ONE)
	c.publish('1.1', two(**{'mods/behave.txt': 'crash-start'}))
	c.start()
	c.sees('Done (')
	write(json.dumps({'command': 'update now', 'by': 'Bob'}), c.server, 'updater', 'request.json')
	c.sees('command from Bob: update now')
	c.sees('1.1 (1.1-2) did not start')
	c.sees('the server is back on 1.0')
	c.ok('old files are back', read(c.server, 'mods', 'old.jar') == 'old' and read(c.server, 'config', 'changed.toml') == 'one')
	c.ok('the failed start left no trace in the world', 'crash-start' not in read(c.server, 'world', 'log.txt'))
	c.ok('no world set aside: nobody had joined', not os.listdir(os.path.join(c.server, 'updater', 'set_aside')))
	c.ok('marked bad', c.state()['bad'] == [2])
	c.type('serverpack check')
	c.sees('failed on this server before')
	c.publish('1.2', two())
	c.type('serverpack update now')
	c.sees('now running 1.2')
	c.stop()


def crash_after_join(c):
	c.set_up(c.publish('1.0', ONE), ONE, watch='30s')
	c.publish('1.1', two(**{'mods/behave.txt': 'crash-later'}))
	c.start()
	c.sees('Done (')
	c.type('serverpack update now')
	c.sees('now running 1.1')
	c.type('join')
	c.sees('crashed shortly after the update')
	c.sees('the server is back on 1.0')
	c.ok('the old world is back', 'console join' not in read(c.server, 'world', 'log.txt'))
	aside = os.listdir(os.path.join(c.server, 'updater', 'set_aside'))
	c.ok('the played world is set aside', len(aside) == 1 and 'console join' in read(c.server, 'updater', 'set_aside', aside[0], 'world', 'log.txt'))
	c.type('serverpack world list')
	c.sees('set aside: ' + aside[0])
	c.type(f'serverpack world restore {aside[0]} 5')
	c.sees('world in 5 minutes')
	c.type('serverpack cancel')
	c.sees('canceled')
	c.type(f'serverpack world restore {aside[0]} soon')
	c.sees('not a length of time')
	c.type(f'serverpack world restore {aside[0]} now')
	c.sees('world now')
	c.sees('restored the world of')
	c.sees('now running 1.0')
	c.ok('restored on command', 'console join' in read(c.server, 'world', 'log.txt'))
	c.stop()


def refused(c):
	"""Nothing unsigned, altered or out of bounds is ever installed."""
	c.set_up(c.publish('1.0', ONE), ONE)
	folder = c.publish('1.1', two())
	c.start()
	c.sees('Done (')
	head = os.path.join('v', folder, 'head')
	good = read(c.site, head)
	write(good + ' ', c.site, head)
	c.type('serverpack update now')
	c.sees('the signature does not cover these lists')
	write(good, c.site, head)
	listing = json.loads(good)['policy']['groups']['main']['files']['kubejs/pack_server_files.json']['sha1']
	text = read(c.site, 'objects', listing)
	write(text.replace('1.1', '6.6'), c.site, 'objects', listing)
	c.type('serverpack update now')
	c.sees('arrived damaged')
	write(text, c.site, 'objects', listing)
	new = sha1(b'new')
	write('evil', c.site, 'objects', new)
	c.type('serverpack update now')
	c.sees('wrong checksum from')
	key = c.fingerprint
	os.rename(os.path.join(c.site, '..', 'key'), os.path.join(c.site, '..', 'key-one'))
	other = subprocess.Popen(['java', '-cp', c.classes, 'SignTool', os.path.join(c.site, '..', 'key-two')], text=True, stdin=subprocess.PIPE,
							 stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)
	other.communicate(os.path.join(c.site, 'v', folder) + '\n')
	c.type('serverpack update now')
	c.sees('is signed by another key')
	for i, bad in enumerate(('../outside.txt', 'server.properties', 'automodpack/server.toml', 'mods/../../x', '/etc/x', '@world/level.dat', 'updater/state.json')):
		c.publish(f'2.{i}', two(**{bad: 'x'}))
		c.type('serverpack update now')
		c.sees(f'no update may write: {bad}')
	c.versions = c.versions[-1:]
	c.index()
	c.type('serverpack update now')
	c.sees('up to date')
	c.ok('still the first version', read(c.server, 'mods', 'old.jar') == 'old' and c.state()['installed']['number'] == 1 and key)
	c.ok('no backup was needed', not os.path.isdir(os.path.join(c.server, 'updater', 'backups')))
	c.stop()


def by_hand(c):
	c.set_up(c.publish('1.0', ONE), ONE)
	c.publish('1.1', two(**{'mods/blocked.jar': 'blocked'}), hand=('mods/blocked.jar',))
	c.start()
	c.sees('Done (')
	c.type('serverpack update now')
	c.sees('put them into updater/drop/ and update again: blocked.jar')
	c.ok('nothing changed', os.path.exists(os.path.join(c.server, 'mods', 'old.jar')))
	write('blocked', c.server, 'updater', 'drop', 'any name.jar')
	c.type('serverpack update now')
	c.sees('now running 1.1')
	c.ok('the file is in place', read(c.server, 'mods', 'blocked.jar') == 'blocked')
	c.stop()


def cut_off(c):
	"""The machine went down while files were being changed, then while a world was being put back."""
	c.set_up(c.publish('1.0', ONE), ONE)
	c.publish('1.1', two())
	c.start()
	c.sees('Done (')
	c.type('serverpack update now')
	c.sees('now running 1.1')
	c.stop()
	s = c.server
	state = c.state()
	state['phase'] = 'APPLYING'
	first = json.loads(read(s, 'updater', 'backups', state['backup'], 'info.json'))['installed']
	write(json.dumps({**state, 'installed': first}), s, 'updater', 'state.json')
	c.start()
	c.sees('putting the old files back')
	c.sees('Done (')
	c.ok('old files after a cut-off update', read(s, 'mods', 'old.jar') == 'old' and not os.path.exists(os.path.join(s, 'mods', 'new.jar')))
	c.stop()
	write(json.dumps({**state, 'phase': 'RESTORING'}), s, 'updater', 'state.json')
	os.rename(os.path.join(s, 'world'), os.path.join(s, 'world.restoring'))
	c.start()
	c.sees('doing it again')
	c.sees('the server is back on 1.0')
	c.ok('the world is there', read(s, 'world', 'region', 'r.0.0.mca') == 'played')
	c.stop()


def hangs(c):
	c.set_up(c.publish('1.0', {**ONE, 'mods/behave.txt': 'no-exit'}), {**ONE, 'mods/behave.txt': 'no-exit'}, **{'start.timeout': '4s'})
	c.publish('1.1', two(**{'mods/behave.txt': 'hang-start'}))
	c.start()
	c.sees('Done (')
	c.type('serverpack update now')
	c.sees('it has finished but does not end')
	c.sees('it did not start within 4 seconds')
	c.sees('the server is back on 1.0')
	c.publish('1.2', two(**{'mods/behave.txt': 'deaf'}))
	c.type('serverpack update now')
	c.sees('it started but does not answer')
	c.sees('the server is back on 1.0', times=2)
	write('beat', c.server, 'updater', 'heartbeat')
	c.sees('it has not answered for 4 seconds')
	c.sees('the game crashed; starting it again')
	c.stop()


def in_game(c):
	"""Commands from chat, answers to the admins, joins and the sign of life, with the class the game uses."""
	linked = {**ONE, 'mods/behave.txt': 'linked'}
	c.set_up(c.publish('1.0', linked), linked)
	c.start()
	c.sees('[admin joins] nothing (open)')
	c.type('chat check')
	c.sees('[admins] up to date')
	c.type('chat world list')
	c.sees('[admins] no world is set aside')
	c.publish('1.1', two(**{'mods/behave.txt': 'linked'}))
	c.type('chat update now')
	c.sees('(closed)')
	c.sees('[joins] open')
	c.sees('[admins] now running 1.1')
	c.type('freeze')
	c.sees('it has not answered for 4 seconds')
	c.sees('[admin joins]', times=3)
	c.type('chat stop')
	c.exits(0)


def logs(c):
	"""serverpack logs: from chat, during a check, and with the server stopped; nothing private stays, same as the script for players."""
	linked = {**ONE, 'mods/behave.txt': 'linked'}
	c.set_up(c.publish('1.0', linked), linked)
	private = ('[12:00:00] [Server thread/INFO]: Alice_9 joined the game\n[12:00:01] [Server thread/INFO]: Alice_9[/203.0.113.7:5000] logged in\n'
			   '[12:00:02] [Server thread/INFO]: Carol[/[2001:db8::7]:5000] logged in, local 127.0.0.1:25565, jei-11.8.1.1034.jar\n'
			   'token = "abcdef123" --accessToken xyz987 12345678-1234-1234-1234-123456789abc /ho' 'me/somebody/ce2 amp2=' + 'ab' * 32 + '\n')
	secret = ('Alice_9', 'Carol', 'Bob', '203.0.113.7', '2001:db8', 'abcdef123', 'xyz987', '123456789abc', 'somebody', 'ab' * 32)
	write(private, c.server, 'logs', 'latest.log')
	os.makedirs(os.path.join(c.server, 'crash-reports'))
	for name, age in (('today.log.gz', 3600), ('old.log.gz', 3 * 86400)):
		path = os.path.join(c.server, 'logs', name)
		with gzip.open(path, 'wb') as f:
			f.write(private.encode() + b'broken \xff text\r\nno line end')
		os.utime(path, (time.time() - age,) * 2)
	folder = os.path.join(c.server, 'updater', 'logs')

	def saved(label):
		names = [n for n in (os.listdir(folder) if os.path.isdir(folder) else []) if n.endswith(f'_{label}.zip')]
		c.ok(f'one zip for {label}', len(names) == 1)
		with zipfile.ZipFile(os.path.join(folder, names[0])) as z:
			return {n: z.read(n).decode() for n in z.namelist()}
	c.start()
	c.sees('Done (')
	c.type('chat logs from-chat')
	c.sees('[admins] logs saved on the server: updater/logs/')
	have = saved('from-chat')
	c.ok('the files of the last day', {'logs/latest.log', 'logs/today.log', 'updater/launcher.log', 'automodpack/server.toml'} <= set(have)
		 and 'logs/old.log' not in have)
	c.ok('nothing private is left', not [s for s in secret for text in have.values() if s in text])
	c.ok('the rest stays readable', '<player1> joined the game' in have['logs/latest.log'] and 'local 127.0.0.1:25565, jei-11.8.1.1034.jar' in have['logs/latest.log'])
	c.type('serverpack logs ../../out')
	c.sees('has only letters')
	c.type('serverpack logs')
	c.sees('logs saved on the server', times=3)      # console and admins say the first one
	c.stop()
	done = subprocess.run(['java', '-Xmx64m', '-jar', 'updater/launcher.jar', '--logs', 'stopped'], cwd=c.server, text=True, stdout=subprocess.PIPE)
	c.ok('works with the server stopped', done.returncode == 0 and '_stopped.zip' in done.stdout)
	have, home = saved('stopped'), os.path.join(os.path.dirname(c.server), 'home')
	os.makedirs(home)
	subprocess.run([sys.executable, os.path.join(TOOLS, 'collect_amp_logs.py'), c.server, 'x'], env={**os.environ, 'HOME': home}, check=True, stdout=subprocess.DEVNULL)
	with tarfile.open(os.path.join(home, 'amp_logs', os.listdir(os.path.join(home, 'amp_logs'))[0])) as tar:
		script = {m.name: tar.extractfile(m).read().decode() for m in tar.getmembers()}
	c.ok('same files as the script', set(script) == set(have))
	c.ok('same text as the script', all(script[n].rstrip('\n') == have.get(n, '').rstrip('\n') for n in script))


def crash_loop(c):
	files = {**ONE, 'mods/behave.txt': 'crash-after'}
	c.set_up(c.publish('1.0', files), files)
	c.start()
	c.sees('Done (', times=3)
	c.sees('GIVING UP: 3 crashes')
	c.exits(3)


def nothing_runs(c):
	"""The old version fails too after the way back: stop, do not loop."""
	c.set_up(c.publish('1.0', ONE), ONE)
	c.publish('1.1', two(**{'mods/behave.txt': 'crash-start'}))
	c.start()
	c.sees('Done (')
	write('crash-start', c.server, 'mods', 'behave.txt')
	c.type('serverpack update now')
	c.sees('did not start')
	c.sees('GIVING UP: the version from before')
	c.exits(3)


def early(c):
	"""The last minute of a countdown sends joiners to the new version; canceling sends them back."""
	old = c.publish('1.0', ONE)
	c.set_up(old, ONE, warn='8s')
	c.start()
	c.sees('Done (')
	new = c.publish('1.1', two())
	s = c.server
	address = lambda folder: f'advertised-documents-path = "/v/{folder}"' in read(s, 'automodpack', 'server.toml')
	closed = os.path.join(s, 'updater', 'closed')
	said = lambda line: line in read(s, 'world', 'log.txt')
	c.type('serverpack update')
	c.sees('update in 8 seconds')
	time.sleep(1.5)
	c.ok('joiners are sent to the new version', address(new) and 'download it now' in read(closed))
	c.ok('the game reloads the address and says so', said('console automodpack config reload')
		 and said('console say server updating in 8 seconds, leave and rejoin now to predownload update'))
	c.type('serverpack cancel')
	c.sees('canceled')
	time.sleep(0.5)
	c.ok('canceled: old address, joins open', address(old) and not os.path.exists(closed))
	c.stop()


def schedule(c):
	soon = lambda s: (datetime.datetime.now() + datetime.timedelta(seconds=s)).strftime('%H:%M:%S')
	folder = c.publish('1.0', ONE)
	c.publish('1.1', two())
	c.set_up(folder, ONE, **{'update.check': soon(6), 'restart.at': soon(16)})
	c.start()
	c.sees('now running 1.1')
	c.sees('restart in 1 second')
	c.sees('Done (', times=3)
	c.type('serverpack restart 5')
	c.sees('restart in 5 minutes')
	c.type('serverpack restart now')
	c.sees('already planned')
	c.type('serverpack cancel')
	c.sees('canceled')
	c.type('ingame-stop')
	c.sees('stopped by a command')
	c.exits(0)


def terminated(c):
	"""The system stops the service: the game still saves."""
	c.set_up(c.publish('1.0', ONE), ONE)
	c.start()
	c.sees('Done (')
	c.process.send_signal(signal.SIGTERM)
	c.process.wait(20)
	c.ok('the game was asked to stop', read(c.server, 'world', 'log.txt').endswith('console stop\n'))


def settings_file(c):
	"""Memory, Java options and world backups; changes count from the next start of the game."""
	c.set_up(c.publish('1.0', ONE), ONE, **{'world.backups.every': '90m', 'world.backups.keep': '4', 'world.backups.space': '5 GB'})
	conf = lambda: read(c.server, 'config', 'simplebackups-common.toml')
	write('enabled = true\n#Interval\nfullBackupTimer = 525960\nbackupsToKeep = 10\ntimer = 120\nmaxDiskSize = "25 GB"\n', c.server, 'config', 'simplebackups-common.toml')
	write('# options\n-Dkept=yes\n', c.server, 'user_jvm_args.txt')
	for n in range(5):
		write(str(n), c.server, 'perf', 'exit', f'{n}.jfr')
		os.utime(os.path.join(c.server, 'perf', 'exit', f'{n}.jfr'), (n, n))
	settings = os.path.join(c.server, 'updater', 'settings.properties')
	own = read(settings)
	options = lambda: [l for l in read(c.server, 'world', 'log.txt').splitlines() if l.startswith('options ')][-1]
	c.start(['@user_jvm_args.txt'])
	c.sees('no memory is set')
	c.exits(1)
	c.ok('nothing ran without a memory setting', not os.path.exists(os.path.join(c.server, 'world', 'log.txt')))
	write('# options\n-Dkept=yes\n-Xmx70m\n', c.server, 'user_jvm_args.txt')
	c.start(['@user_jvm_args.txt'])
	c.sees('Done (')
	c.ok('memory from the Java options', '-Dkept=yes' in options() and options().count('-Xmx') == 1)
	c.ok('world backups set', 'backupsToKeep = 4\ntimer = 90\nmaxDiskSize = "5 GB"' in conf() and 'fullBackupTimer = 525960' in conf())
	c.ok('three recordings stay', sorted(os.listdir(os.path.join(c.server, 'perf', 'exit'))) == ['2.jfr', '3.jfr', '4.jfr'])
	write(own + 'memory=80m\nworld.backups.every=3h\nworld.backups.keep=\n', settings)
	c.type('serverpack restart now')
	c.sees('Done (', times=2)
	c.ok('the memory setting comes last and counts', options().rfind('-Xmx80m') > options().rfind('-Xmx70m') > 0)
	c.ok('new backup time, the emptied one stays as it is', 'backupsToKeep = 4\ntimer = 180\n' in conf())
	write(own + 'memory=80m\nworld.backups.every=often\n', settings)
	c.type('serverpack restart now')
	c.sees('the settings from before stay')
	c.sees('Done (', times=3)
	c.ok('a mistake changes nothing', 'timer = 180\n' in conf() and '-Xmx80m' in options())
	c.stop()


CASES = [settings_file, update, new_server, crash_on_start, crash_after_join, refused, by_hand, cut_off, hangs, in_game, logs, early, crash_loop, nothing_runs, schedule, terminated]


def run(root, classes, case):
	c = Case(root, case.__name__, classes)
	try:
		case(c)
	except Exception as e:
		c.failed.append(f'{c.name}: {type(e).__name__}: {e}')
	finally:
		c.close()
	return c


def main():
	wanted = [c for c in CASES if len(sys.argv) < 2 or c.__name__ in sys.argv[1:]]
	amp.launcher_jar(HOME)
	with tempfile.TemporaryDirectory(prefix='ce-launcher-test-') as root:
		classes = os.path.join(root, 'classes')
		subprocess.run(['javac', '-proc:none', '-cp', amp.classpath(HOME), '-d', classes, os.path.join(HERE, 'FakeGame.java'),
						os.path.join(HERE, 'SignTool.java'), amp.LAUNCHER_LINK], check=True)
		classes += os.pathsep + amp.classpath(HOME)
		with concurrent.futures.ThreadPoolExecutor(len(CASES)) as pool:
			done = list(pool.map(lambda case: run(root, classes, case), wanted))
	for c in done:
		print(f'{"FAIL" if c.failed else "ok  "} {c.name} ({c.count})')
	failed = [f for c in done for f in c.failed]
	if failed:
		sys.exit('\n'.join(failed))
	print(f'server launcher: {sum(c.count for c in done)} checks passed')


if __name__ == '__main__':
	main()
