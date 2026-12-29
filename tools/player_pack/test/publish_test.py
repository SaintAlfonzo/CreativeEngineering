# SPDX-License-Identifier: GPL-3.0-only
"""Offline checks of publish_pack.py and build_starter_zip.py: test keys, temp folders, a bare repository as GitHub.
Run through tools/test_publish_pack.sh. Uses only files AutoModpack never looks up on Modrinth or CurseForge."""
import contextlib
import io
import os
import shutil
import subprocess
import sys
import tempfile
import zipfile

TOOLS = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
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

	pp.staged_version = lambda version, folder: ({'resourcePackOrder': ['vanilla', 'file/A.zip'], 'stamps': {}}, dict(files))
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
	   set(pp.pack_files(site)) == set(files) | {'options.txt', pp.NOTICES})
	ok('site is signed by the key', amp.tool(home, 'verify', site) == fingerprint)
	ok('no plain key left', not plain_keys(home, site) and not in_memory())

	old = files['config/a.txt'][1]
	put('config/a.txt', 'two')
	answers[:], say[:] = [PASSWORD], ['publish 1.1.0']
	text = quiet(pp.publish, home, site, '1.1.0', True)
	ok('changes are counted', '0 new, 1 changed, 0 removed' in text)
	ok('old file stays one round', os.path.isfile(os.path.join(site, 'objects', old)))
	del files['pack_config/.hidden']
	answers[:], say[:] = [PASSWORD], ['publish 1.2.0']
	text = quiet(pp.publish, home, site, '1.2.0', True)
	ok('removed file is reported', '0 new, 0 changed, 1 removed' in text)
	ok('then the old file goes', not os.path.exists(os.path.join(site, 'objects', old)))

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
	refuses('another key', 'not by your key', pp.check_export, home, site, pp.pack_files(site))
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
