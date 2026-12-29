# SPDX-License-Identifier: GPL-3.0-only
"""Shared by publish_pack.py and build_starter_zip.py: settings, the pinned AutoModpack jar, running it without Minecraft."""
import hashlib
import json
import os
import subprocess
import urllib.request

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


def amp_jar(home):
	"""The pinned AutoModpack jar; downloaded once, and its hash is checked on every use."""
	pin = settings()['automodpack']
	path = os.path.join(home, 'cache', pin['file'])
	if not os.path.isfile(path):
		os.makedirs(os.path.dirname(path), exist_ok=True)
		print(f'downloading {pin["file"]}...')
		request = urllib.request.Request(pin['url'], headers={'User-Agent': 'pack-publish-script'})
		with urllib.request.urlopen(request, timeout=60) as r, open(path + '.part', 'wb') as f:
			f.write(r.read())
		os.replace(path + '.part', path)
	have = file_hash(path, 'sha256')
	if have != pin['sha256']:
		raise Stop(f'{path} has sha256 {have}, settings.json pins {pin["sha256"]}: delete the file and check the download')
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
