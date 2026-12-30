#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""
real_server.py - the server setup, the launcher and /serverpack with a real Forge server and the small test pack
(feature_writeup/design_server_updates.md). Starts a throwaway game server: only in a run the owner asked for, one game at
a time (skill scratch-test). Signs with a copy of the throwaway key, serves the site on this machine, pushes nothing.

    python3 tools/server_launcher/test/real_server.py <empty work folder outside the instance>

Steps: publish, setup.sh, start, commands from the game's own console, update (joins refused while it is checked),
an update that cannot start (rolled back), stop.
"""
import functools
import http.server
import json
import os
import shutil
import socket
import struct
import subprocess
import sys
import threading
import time
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
TOOLS = os.path.dirname(os.path.dirname(HERE))
sys.path[:0] = [TOOLS, os.path.join(TOOLS, 'player_pack')]
import amp  # noqa: E402
import build_server_setup as setup  # noqa: E402
import publish_pack as pp  # noqa: E402

LIST = os.path.join(TOOLS, 'player_pack', 'test_pack.csv')
PORT = 25585
REFUSED = 'checking an update'
failed = []


def ok(what, condition):
	print(('ok   ' if condition else 'FAIL ') + what, flush=True)
	if not condition:
		failed.append(what)


class Site:
	"""The site on this machine, published to with the real tools."""

	def __init__(self, work):
		self.home, self.folder, self.extra, self.got = os.path.join(work, 'home'), os.path.join(work, 'site'), {}, {}
		shutil.copytree(os.path.expanduser('~/ce_publish_test'), self.home, ignore=shutil.ignore_patterns('out'))
		os.makedirs(self.folder)
		pp.use_home(self.home)
		with open(os.path.join(self.home, 'throwaway-password.txt'), encoding='utf8') as f:
			password = f.read().strip()
		pp.ask_password = lambda prompt: password
		check, listed = pp.check_privacy, pp.listed_pack

		def keep(export, want, hosted):
			self.got = {'export': export, 'hosted': hosted}
			return check(export, want, hosted)

		def more(path):
			record, found = listed(path)
			for rel, source in self.extra.items():
				found[rel] = record['serverFiles'][rel] = (source, pp.file_hash(source))
				if rel.endswith('.jar'):
					record['stamps'][os.path.basename(rel)] = {'version': 'test'}      # counts as our own
			return record, found
		pp.check_privacy, pp.listed_pack = keep, more
		quiet = type('Quiet', (http.server.SimpleHTTPRequestHandler,), {'log_message': lambda *a: None})
		self.web = http.server.ThreadingHTTPServer(('127.0.0.1', 0), functools.partial(quiet, directory=self.folder))
		threading.Thread(target=self.web.serve_forever, daemon=True).start()
		read = amp.settings

		def local():
			values = read()
			values['site']['url'] = f'http://127.0.0.1:{self.web.server_port}'
			values['test_server']['max_memory_mb'] = 2048
			return values
		amp.settings = local

	def publish(self, version):
		pp.publish(self.home, self.folder, None, False, LIST)
		return pp.update_site(self.home, self.folder, self.got['export'], self.got['hosted'], version)


class Server:
	def __init__(self, folder):
		self.folder, self.lines = folder, []
		self.process = subprocess.Popen(['sh', 'start.sh'], cwd=folder, text=True, errors='replace', stdin=subprocess.PIPE,
										stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
		print(f'launcher pid {self.process.pid}', flush=True)
		threading.Thread(target=self.pump, daemon=True).start()

	def pump(self):
		with open(os.path.join(os.path.dirname(self.folder), 'console.log'), 'a', encoding='utf8') as log:
			for line in self.process.stdout:
				self.lines.append(line.rstrip())
				log.write(line)
				log.flush()

	def type(self, line):
		self.process.stdin.write(line + '\n')
		self.process.stdin.flush()

	def sees(self, text, seconds=60, since=0):
		end = time.time() + seconds
		while time.time() < end:
			if any(text in line for line in self.lines[since:]):
				ok(f'console: {text}', True)
				return True
			if self.process.poll() is not None:
				break
			time.sleep(0.2)
		ok(f'console: {text}', False)
		return False

	def path(self, *parts):
		return os.path.join(self.folder, *parts)

	def messages(self):
		with open(self.path('updater', 'status.json'), encoding='utf8') as f:
			return [m['text'] for m in json.load(f)['messages']]

	def says(self, text, seconds=60):
		"""A message for the admins, which the launcher writes for the game."""
		end = time.time() + seconds
		while time.time() < end:
			if os.path.exists(self.path('updater', 'status.json')) and any(text in m for m in self.messages()):
				ok(f'admins: {text}', True)
				return
			time.sleep(0.2)
		ok(f'admins: {text}', False)


def varint(n):
	out = b''
	while True:
		out, n = out + bytes([n & 127 | (128 if n > 127 else 0)]), n >> 7
		if not n:
			return out


def login(name='Tester'):
	"""What the server answers to the first login packet of a 1.19.2 Forge client; empty when it does not refuse."""
	text = lambda s: varint(len(s.encode())) + s.encode()
	packet = lambda body: varint(len(body)) + body
	with socket.create_connection(('127.0.0.1', PORT), 10) as s:
		s.settimeout(10)
		s.sendall(packet(b'\0' + varint(760) + text('localhost\0FML3\0') + struct.pack('>H', PORT) + b'\2')
				  + packet(b'\0' + text(name) + b'\0\0'))
		data = s.recv(4096)
	return data.decode('utf8', 'replace') if len(data) > 2 and data[1 if data[0] < 128 else 2] == 0 else ''


def broken_mod(path):
	"""A mod that asks for another one that does not exist: Forge refuses to start."""
	with zipfile.ZipFile(path, 'w') as z:
		z.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\n')
		z.writestr('pack.mcmeta', '{"pack":{"description":"","pack_format":9}}')
		z.writestr('META-INF/mods.toml', 'modLoader="lowcodefml"\nloaderVersion="[43,)"\nlicense="GPL-3.0-only"\n[[mods]]\nmodId="cebroken"\n'
				   'version="1"\n[[dependencies.cebroken]]\nmodId="not_there"\nmandatory=true\nversionRange="*"\nordering="NONE"\nside="BOTH"\n')


def main():
	work = os.path.abspath(sys.argv[1])
	if os.path.isdir(work) and os.listdir(work):
		sys.exit('the work folder is not empty')
	os.makedirs(work, exist_ok=True)
	with socket.socket() as s:
		if s.connect_ex(('127.0.0.1', PORT)) == 0:
			sys.exit(f'port {PORT} is in use')
	site = Site(work)
	site.publish('1.0')
	out = setup.build(site.home, site.folder)
	folder = os.path.join(work, 'server')
	done = subprocess.run(['sh', os.path.join(out, 'setup.sh'), folder], input='y\n', text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
	ok('setup.sh installs 1.0', done.returncode == 0 and 'installed test (1.0-' in done.stdout)
	if done.returncode:
		sys.exit(done.stdout[-3000:])
	with open(os.path.join(folder, 'server.properties'), 'w', encoding='utf8') as f:
		f.write(f'server-port={PORT}\nlevel-type=minecraft\\:flat\nview-distance=4\nsimulation-distance=4\nwhite-list=true\n')
	settings = os.path.join(folder, 'updater', 'settings.properties')
	with open(settings, encoding='utf8') as f:
		text = f.read()
	for old, new in (('warn=10m,5m,1m,10s', 'warn=5s'), ('healthy.after=2m', 'healthy.after=20s'), ('watch=30m', 'watch=20s'),
					 ('update.check=00:00', 'update.check=')):
		assert text.count(old) == 1, old
		text = text.replace(old, new)
	with open(settings, 'w', encoding='utf8') as f:
		f.write(text)

	server = Server(folder)
	try:
		if not server.sees('For help, type', 300):
			return
		ok('joins are open', REFUSED not in login())
		# "execute run" keeps the launcher from taking the line: this is the game's own command
		server.type('execute run serverpack check')
		server.sees('Asked the launcher')
		server.says('up to date')
		server.type('execute run serverpack world list')
		server.says('no world is set aside')
		time.sleep(6)
		ok('sign of life', time.time() - os.path.getmtime(server.path('updater', 'heartbeat')) < 8)

		site.extra['config/real_server_check.toml'] = os.path.join(work, 'check.toml')
		with open(os.path.join(work, 'check.toml'), 'w', encoding='utf8') as f:
			f.write('second = true\n')
		site.publish('1.1')
		mark = len(server.lines)
		server.type('execute run serverpack update now')
		if not server.sees('For help, type', 300, mark):
			return
		ok('joins are refused during the check', REFUSED in login())
		ok('the game is running the new file', os.path.exists(server.path('config', 'real_server_check.toml')))
		server.says('now running test (1.1-', 120)
		ok('joins are open again', REFUSED not in login())
		server.says('the update is finished', 120)
		with open(server.path('automodpack', 'server.toml'), encoding='utf8') as f:
			toml = f.read()
		ok('players are sent to the new folder', '/v/' + pp.versions(site.folder)[0]['folder'] + '"' in toml)

		broken_mod(os.path.join(work, 'broken.jar'))
		site.extra['mods/cebroken-1.jar'] = os.path.join(work, 'broken.jar')
		site.publish('1.2')
		mark = len(server.lines)
		server.type('execute run serverpack update now')
		server.says('test (1.2-', 60)
		server.says('did not start', 300)
		server.says('the server is back on test (1.1-', 300)
		ok('the broken mod is gone', not os.path.exists(server.path('mods', 'cebroken-1.jar')))
		ok('joins are open after the way back', REFUSED not in login())
		with open(server.path('automodpack', 'server.toml'), encoding='utf8') as f:
			ok('players are sent to the old folder again', f.read() == toml)
		server.type('execute run serverpack stop')
		ok('stops by command', server.process.wait(120) == 0)
	finally:
		if server.process.poll() is None:
			server.process.terminate()        # the launcher lets the game save first
			try:
				server.process.wait(120)
			except subprocess.TimeoutExpired:
				print(f'launcher {server.process.pid} still runs; end it by hand')
	print(f'real server: {"FAILED " + str(len(failed)) if failed else "all passed"}')
	sys.exit(bool(failed))


if __name__ == '__main__':
	main()
