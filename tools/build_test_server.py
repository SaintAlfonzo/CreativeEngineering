#!/usr/bin/env python3
"""
build_test_server.py - the server half of the small test pack (feature_writeup/plan_update_pipeline.md): a fresh
Forge server from Forge's installer, the listed "both" mods, AutoModpack and its server.toml, as one zip.

    python3 tools/build_test_server.py [--home ~/ce_publish_test] [--list tools/player_pack/test_pack.csv]

The zip is written to <home>/out/. It holds no world, key or eula.txt.
"""
import argparse
import os
import subprocess
import sys
import tempfile
import urllib.request
import zipfile

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'player_pack'))
sys.path.insert(1, os.path.dirname(os.path.abspath(__file__)))
import amp  # noqa: E402
import publish_pack as pp  # noqa: E402

ZIP_NAME = 'CreativeEngineering2-test-server.zip'

SERVER_TOML = '''modpack-host = false
generate-modpack-on-start = false
require-automodpack = true
self-updater = false

[network]
connection-mode = "HTTP"
advertised-host = "%(host)s"
advertised-port = 443

[secrets]
validate = false
'''

README = '''Creative Engineering 2: small test server (Minecraft %(minecraft)s, Forge %(forge)s)

For testing the pack transfer only. Needs Java 17.

1. Unzip into a new empty folder.
2. Start it once: run.sh (Linux) or run.bat (Windows). It stops and writes eula.txt.
3. Read the Minecraft EULA, set eula=true in eula.txt, start it again.
4. Open TCP port 25565 if the players are outside your network.

The mods come from %(site)s; this server only names that address. It has no signing key.
Do not run "/automodpack invite" here: it prints this server's own key, not the pack's.
'''

EXPECTED = 'modpack-host=false generate=false require=true self-updater=false mode=HTTP host=%s port=443 validate=false'


def installer(home, conf):
	"""Forge's installer, downloaded once; its hash is checked on every use."""
	name = f'forge-{conf["minecraft"]}-{conf["forge"]}-installer.jar'
	path = os.path.join(home, 'cache', name)
	if not os.path.isfile(path):
		os.makedirs(os.path.dirname(path), exist_ok=True)
		print(f'downloading {name}...')
		url = f'https://maven.minecraftforge.net/net/minecraftforge/forge/{conf["minecraft"]}-{conf["forge"]}/{name}'
		with urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'pack-publish-script'}), timeout=120) as r:
			data = r.read()
		with open(path + '.part', 'wb') as f:
			f.write(data)
		os.replace(path + '.part', path)
	if amp.file_hash(path, 'sha1') != conf['installer_sha1']:
		raise amp.Stop(f'{path} does not have the sha1 settings.json pins: delete it and check the download')
	return path


def build(home, listing):
	settings = amp.settings()
	conf, host = settings['test_server'], settings['site']['url'].split('//')[1]
	jars = [pp.listed_jar(row['file']) for row in pp.read_list(listing) if row['side'] == 'both']
	jars.append(amp.amp_jar(home))
	jar = installer(home, conf)
	out = os.path.join(home, 'out', ZIP_NAME)
	os.makedirs(os.path.dirname(out), exist_ok=True)
	with tempfile.TemporaryDirectory(prefix='ce-server-') as tmp:
		server = os.path.join(tmp, 'server')
		os.mkdir(server)
		print('installing the Forge server...')
		done = subprocess.run(['java', '-jar', jar, '--installServer', server], cwd=tmp, text=True,
							  stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
		if done.returncode or not os.path.isfile(os.path.join(server, 'run.sh')):
			raise amp.Stop('the Forge installer failed:\n' + done.stdout[-2000:])
		toml = os.path.join(tmp, 'server.toml')
		with open(toml, 'w', encoding='utf8') as f:
			f.write(SERVER_TOML % {'host': host})
		read = amp.tool(home, 'server-config', toml)   # a misspelled key would leave AutoModpack's default
		if read != EXPECTED % host:
			raise amp.Stop(f'AutoModpack reads server.toml as: {read}')
		with open(os.path.join(server, 'user_jvm_args.txt'), 'a', encoding='utf8') as f:
			f.write(f'\n-Xmx{conf["max_memory_mb"]}M\n')
		with open(os.path.join(server, 'README.txt'), 'w', encoding='utf8') as f:
			f.write(README % {**conf, 'site': settings['site']['url']})
		extra = {f'mods/{os.path.basename(p)}': p for p in jars}
		extra['automodpack/server.toml'] = toml
		with zipfile.ZipFile(out + '.part', 'w', zipfile.ZIP_DEFLATED) as z:
			for folder, _, names in os.walk(server):
				for name in names:
					path = os.path.join(folder, name)
					rel = os.path.relpath(path, server).replace(os.sep, '/')
					if not rel.endswith('.log'):
						z.write(path, rel)
			for rel, path in extra.items():
				z.write(path, rel)
	os.replace(out + '.part', out)
	return out


def main():
	ap = argparse.ArgumentParser(description='Build the small test server.')
	ap.add_argument('--home', default='~/ce_publish_test', help='publishing folder (default ~/ce_publish_test)')
	ap.add_argument('--list', default=os.path.join(amp.HERE, 'test_pack.csv'))
	args = ap.parse_args()
	try:
		out = build(amp.publish_home(args.home), args.list)
	except amp.Stop as e:
		sys.exit(f'ERROR: {e}')
	with zipfile.ZipFile(out) as z:
		mods = [n for n in z.namelist() if n.startswith('mods/')]
	print(f'{out}: {os.path.getsize(out) / 1e6:.0f} MB, {len(mods)} mods, sha256 {amp.file_hash(out, "sha256")}')


if __name__ == '__main__':
	main()
