# SPDX-License-Identifier: GPL-3.0-only
"""Shared by publish_pack.py and build_starter_zip.py: settings, the pinned AutoModpack jar, running it without Minecraft."""
import hashlib
import json
import os
import re
import shutil
import subprocess
import tempfile
import urllib.request
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
# What Minecraft 1.19.2 gives the mod and a run without Minecraft has to add: from the launcher's library folder.
LIBRARIES = os.path.expanduser('~/.local/share/atlauncher/libraries')
NETTY = '4.1.77.Final'
CLASSPATH = [
	'com/google/code/gson/gson/2.8.9/gson-2.8.9.jar',
	'org/apache/logging/log4j/log4j-api/2.17.0/log4j-api-2.17.0.jar',
	'org/apache/logging/log4j/log4j-core/2.17.0/log4j-core-2.17.0.jar',
	*(f'io/netty/{m}/{NETTY}/{m}-{NETTY}.jar' for m in (
		'netty-buffer', 'netty-codec', 'netty-common', 'netty-handler', 'netty-resolver', 'netty-transport',
		'netty-transport-classes-epoll', 'netty-transport-native-unix-common')),
]

# The game's side of the files it shares with the launcher, run by the tests.
LAUNCHER_LINK = os.path.join(ROOT, 'development/creativeCommon/src/main/java/com/SaintAlfonzo/creativecommon/serverpack/LauncherLink.java')
LAUNCHER_LIBS = ('automodpack.jar', 'gson.jar')      # in updater/lib/ on the server


class Stop(Exception):
	"""A problem the owner has to act on: printed without a traceback."""


def settings():
	with open(os.path.join(HERE, 'settings.json'), encoding='utf8') as f:
		return json.load(f)


def file_hash(path, algorithm='sha1'):
	h = hashlib.new(algorithm)
	with open(path, 'rb') as f:
		for block in iter(lambda: f.read(1 << 20), b''):
			h.update(block)
	return h.hexdigest()


def publish_home(arg=None):
	"""The publishing folder (key, work files, zip): outside the instance, readable by this user only."""
	home = os.path.abspath(os.path.expanduser(arg or os.environ.get('CE_PUBLISH_HOME') or '~/ce_publish'))
	if (home + os.sep).startswith(ROOT + os.sep):
		raise Stop(f'the publishing folder must be outside the instance: {home}')
	os.makedirs(home, mode=0o700, exist_ok=True)
	os.chmod(home, 0o700)
	return home


def pinned(home, name, url, sha256):
	"""A file in the publishing folder's cache; downloaded once, and its hash is checked on every use."""
	path = os.path.join(home, 'cache', name)
	if not os.path.isfile(path):
		os.makedirs(os.path.dirname(path), exist_ok=True)
		print(f'downloading {name}...')
		request = urllib.request.Request(url, headers={'User-Agent': 'pack-publish-script'})
		with urllib.request.urlopen(request, timeout=60) as r, open(path + '.part', 'wb') as f:
			f.write(r.read())
		os.replace(path + '.part', path)
	have = file_hash(path, 'sha256')
	if have != sha256:
		raise Stop(f'{path} has sha256 {have}, settings.json pins {sha256}: delete the file and check the download')
	return path


def amp_jar(home):
	"""The pinned official AutoModpack jar: publishing and the server use this one."""
	pin = settings()['automodpack']
	cached = os.path.join(home, 'cache', pin['file'])
	if not pin['url'] and not os.path.isfile(cached):      # a jar built here
		os.makedirs(os.path.dirname(cached), exist_ok=True)
		shutil.copyfile(os.path.join(ROOT, pin['local']), cached)
	return pinned(home, pin['file'], pin['url'], pin['sha256'])


FIX_NOTICE = '''This is a modified copy of AutoModpack {version} by Skidam, {source}
Changed for Creative Engineering 2: {names}
The full changed source and the patch are in this folder. Everything else is unchanged from {file} (sha256 {sha256}).
License of the changed files: LGPL-3.0-or-later, as the original (META-INF/licenses/automodpack/LICENSE.txt).
'''


def client_jar(home):
	"""The jar players get: the pinned one, or with settings "client_fix" that jar with the patched classes rebuilt from source."""
	pin = settings()['automodpack']
	fix = pin.get('client_fix')
	official = amp_jar(home)
	if not fix:
		return official
	patch = os.path.join(ROOT, fix['patch'])
	path = os.path.join(home, 'cache', fix['file'])
	with tempfile.TemporaryDirectory(prefix='ce-amp-') as tmp:
		for name, sha256 in fix['sources'].items():
			source = pinned(home, f'{pin["version"]}-{os.path.basename(name)}', fix['source_url'] + name, sha256)
			os.makedirs(os.path.dirname(os.path.join(tmp, name)), exist_ok=True)
			shutil.copyfile(source, os.path.join(tmp, name))
		changed = [os.path.join(tmp, name) for name in fix['sources']]
		for call in (['patch', '--silent', '--fuzz=0', '--strip=1', '--directory', tmp, '--input', patch],
					 ['javac', '--release', '17', '-proc:none', '-nowarn', '-g:lines,source', '-cp', classpath(home),
					  '-d', os.path.join(tmp, 'classes'), *changed]):
			done = subprocess.run(call, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
			if done.returncode:
				raise Stop(f'{call[0]} failed on the AutoModpack client fix:\n{done.stdout}')
		classes = {}
		for d, _, names in os.walk(os.path.join(tmp, 'classes')):
			for n in names:
				with open(os.path.join(d, n), 'rb') as f:
					classes[os.path.relpath(os.path.join(d, n), os.path.join(tmp, 'classes')).replace(os.sep, '/')] = f.read()
		added = {'NOTICE.txt': FIX_NOTICE.format(**pin, names=', '.join(fix['sources'])).encode()}
		for p in (*changed, patch):
			with open(p, 'rb') as f:
				added[os.path.basename(p)] = f.read()
		with zipfile.ZipFile(official) as old, zipfile.ZipFile(path + '.part', 'w') as new:
			stems = tuple(name.split('/java/')[1][:-len('.java')] for name in fix['sources'])
			was = {n for n in old.namelist() if n.endswith('.class') and n[:-len('.class')].split('$')[0] in stems}
			if was != set(classes):
				raise Stop(f'the rebuilt classes are not the official ones: {sorted(was ^ set(classes))}')
			for info in old.infolist():
				new.writestr(info, classes.get(info.filename, None) or old.read(info))
			for name, data in added.items():
				info = zipfile.ZipInfo('META-INF/ce-modified/' + name, (1980, 1, 1, 0, 0, 0))
				info.external_attr, info.compress_type = 0o644 << 16, zipfile.ZIP_DEFLATED
				new.writestr(info, data)
	have = file_hash(path + '.part', 'sha256')
	if have != fix['sha256']:
		raise Stop(f'the patched client jar has sha256 {have}, settings.json pins {fix["sha256"]}: check the change, then update the pin')
	os.replace(path + '.part', path)
	return path


def classpath(home):
	libs = [os.path.join(LIBRARIES, p) for p in CLASSPATH]
	missing = [p for p in libs if not os.path.isfile(p)]
	if missing:
		raise Stop('library jars missing (start a 1.19.2 instance in ATLauncher once):\n  ' + '\n  '.join(missing))
	return os.pathsep.join([amp_jar(home), *libs])


def java(home, *args, cwd=None, timeout=1800, classes=''):
	"""Runs java on the pinned jar with its data kept in the publishing folder; the finished process, output as text."""
	env = dict(os.environ, AUTOMODPACK_DATA_ROOT=os.path.join(home, 'data'))
	return subprocess.run(['java', '-Xmx1g', '-Dfile.encoding=UTF-8', '-cp', classes + classpath(home), *args], cwd=cwd, env=env,
						  timeout=timeout, text=True, encoding='utf8', errors='replace',
						  stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)


def launcher_jar(home):
	"""tools/server_launcher compiled against the pinned jar, byte for byte the same each time; its libraries lie beside it in lib/."""
	src = os.path.join(ROOT, 'tools', 'server_launcher', 'src')
	sources = sorted(os.path.join(d, n) for d, _, names in os.walk(src) for n in names if n.endswith('.java'))
	digest = hashlib.sha256(settings()['automodpack']['sha256'].encode())
	for path in sources:
		digest.update(file_hash(path).encode())
	path = os.path.join(home, 'cache', f'launcher-{digest.hexdigest()[:16]}.jar')
	if os.path.isfile(path):
		return path
	with tempfile.TemporaryDirectory(prefix='ce-launcher-') as tmp:
		done = subprocess.run(['javac', '--release', '17', '-proc:none', '-Xlint:all', '-Werror', '-cp', classpath(home), '-d', tmp, *sources],
							  text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
		if done.returncode:
			raise Stop('the server launcher does not compile:\n' + done.stdout)
		manifest = ('Manifest-Version: 1.0\nMain-Class: com.SaintAlfonzo.serverlauncher.Launcher\nClass-Path: '
					+ ' '.join('lib/' + n for n in LAUNCHER_LIBS) + '\n\n')
		with zipfile.ZipFile(path + '.part', 'w', zipfile.ZIP_DEFLATED) as z:
			def add(name, data):
				z.writestr(zipfile.ZipInfo(name, (1980, 1, 1, 0, 0, 0)), data, zipfile.ZIP_DEFLATED)
			add('META-INF/MANIFEST.MF', manifest)
			for d, dirs, names in os.walk(tmp):
				dirs.sort()
				for n in sorted(names):
					with open(os.path.join(d, n), 'rb') as f:
						add(os.path.relpath(os.path.join(d, n), tmp).replace(os.sep, '/'), f.read())
	os.replace(path + '.part', path)
	return path


def launcher_settings(**values):
	"""The launcher's default settings text (Settings.java) with these values."""
	with open(os.path.join(ROOT, 'tools', 'server_launcher', 'src', 'com', 'SaintAlfonzo', 'serverlauncher', 'Settings.java'), encoding='utf8') as f:
		text = f.read().split('DEFAULTS = """', 1)[1].split('"""', 1)[0]
	text = ''.join(line.strip() + '\n' for line in text.splitlines()[1:])
	for key, value in values.items():
		text, found = re.subn(rf'^{key}=.*$', lambda _: f'{key}={value}', text, flags=re.M)
		if found != 1:
			raise Stop(f'Settings.java has no setting {key}')
	return text


def launcher_libs(home):
	"""{name in updater/lib/: path} the launcher needs: AutoModpack for the signature check, gson."""
	return dict(zip(LAUNCHER_LIBS, (amp_jar(home), os.path.join(LIBRARIES, CLASSPATH[0]))))


def tool_classes(home):
	"""AmpTool compiled against the pinned jar; compiled again when either changes."""
	source = os.path.join(HERE, 'AmpTool.java')
	stamp = f'{file_hash(source)[:12]}-{settings()["automodpack"]["sha256"][:12]}'
	folder = os.path.join(home, 'cache', 'tool-' + stamp)
	if not os.path.isfile(os.path.join(folder, 'AmpTool.class')):
		done = subprocess.run(['javac', '-proc:none', '-cp', classpath(home), '-d', folder, source], text=True,
							  stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
		if done.returncode:
			raise Stop('AmpTool.java does not compile against the pinned jar:\n' + done.stdout)
	return folder + os.pathsep


def tool(home, command, path):
	"""One AmpTool command; its last output line."""
	done = java(home, 'AmpTool', command, path, timeout=120, classes=tool_classes(home))
	lines = [line for line in done.stdout.splitlines() if line.strip()]
	if done.returncode:
		raise Stop(f'AutoModpack check "{command}" failed:\n  ' + '\n  '.join(lines[:6]))
	return lines[-1]
