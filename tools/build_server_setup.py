#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""
build_server_setup.py - a new game server as a folder to carry to its machine (feature_writeup/design_server_updates.md):
an archive with a fresh Forge server, the launcher and its settings, AutoModpack's server.toml and the few mods no program
may download, plus setup.sh. Linux only (R88). The setup then has the launcher fetch the signed pack from the site.

    python3 tools/build_server_setup.py --home ~/ce_publish_test       signed by the throwaway key: the small test pack
    python3 tools/build_server_setup.py --home ~/ce_publish            the real pack

Publish first: the newest version on the site says which mods have to be carried along. Written to <home>/out/server_setup/.
It holds no world, key or eula.txt. The carried mods are for your own server only; do not pass the folder on.
"""
import argparse
import io
import json
import os
import shutil
import subprocess
import sys
import tarfile
import tempfile
import urllib.request

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'player_pack'))
sys.path.insert(1, os.path.dirname(os.path.abspath(__file__)))
import amp  # noqa: E402
import publish_pack as pp  # noqa: E402

ARCHIVE = 'ce2-server.tar.gz'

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

START_SH = '''#!/bin/sh
# Starts the launcher, which runs the game server. Settings: updater/settings.properties
cd "$(dirname "$0")" || exit 1
if [ -f updater/launcher-next.jar ]; then mv -f updater/launcher-next.jar updater/launcher.jar; fi
exec java -Xmx256m -jar updater/launcher.jar java @user_jvm_args.txt @libraries/net/minecraftforge/forge/%(minecraft)s-%(forge)s/unix_args.txt nogui
'''

# The always-on performance recording (server/perf/README.md); only for a pack that ships its settings.
RECORDING = '''-XX:FlightRecorderOptions=stackdepth=256,repository=perf/jfr-repo
-XX:StartFlightRecording=name=ce,settings=perf/ce-server.jfc,disk=true,maxage=30m,maxsize=512m,dumponexit=true,filename=perf/exit
'''

JAVA_OPTIONS = '''# Java options of the game, one per line. The memory is memory= in updater/settings.properties.
'''

SERVICE = '''# Runs the server as a system service on Debian and the like. setup.sh fills in the user and the folder.
#   sudo cp ce2-server.service /etc/systemd/system/ && sudo systemctl enable --now ce2-server
[Unit]
Description=Creative Engineering 2 server
Wants=network-online.target
After=network-online.target

[Service]
User=@user@
WorkingDirectory=@dir@
ExecStart=/bin/sh @dir@/start.sh
# 0: stopped by a command. 3: gave up after crashes. 1: settings are wrong. None of them gets better by trying again.
Restart=on-failure
RestartSec=15
RestartPreventExitStatus=1 3
SuccessExitStatus=143
# The game saves first.
KillMode=mixed
TimeoutStopSec=660

[Install]
WantedBy=multi-user.target
'''

README = '''Creative Engineering 2 server (Minecraft %(minecraft)s, Forge %(forge)s)

The machine needs Linux, Java 17 or 21 and internet. Copy this whole folder to it, then, naming a new empty folder:

  sh setup.sh ~/ce2-server

The script checks Java and the archive, unpacks it, asks about the Minecraft EULA and downloads the newest signed pack
from %(site)s.

Memory:   set memory= in updater/settings.properties. Other Java options go into user_jvm_args.txt.
Start:    sh start.sh. Players use TCP port 25565.
Service:  the new folder holds ce2-server.service; its first lines say how to install it.
Settings: updater/settings.properties (times for update checks and restarts, world backups, how long backups are kept).
Logs:     "serverpack logs <step>" saves them, names and addresses masked, to updater/logs/. With the server stopped:
          java -jar updater/launcher.jar --logs <step>
Commands: type "serverpack" in the console for the list. "serverpack update" installs a new version, with a backup
          before it; a version that crashes is taken back by itself.

Set the whitelist and server.properties before anyone joins. An existing world: copy it in before the first start.
'''

SETUP_SH = r'''#!/bin/sh
# Installs the server into a new folder: checks Java (17 or 21) and the archive, unpacks, downloads the signed pack.
#   sh setup.sh /path/to/new/server
set -u
here=$(cd "$(dirname "$0")" && pwd)
dir=${1:-}
[ -n "$dir" ] || { echo "usage: sh setup.sh /path/to/new/server"; exit 2; }
command -v java >/dev/null 2>&1 || { echo "Java is not installed: install Java 17 or 21 first."; exit 1; }
java -version 2>&1 | grep -qE 'version "(17|21)[."]' || { echo "Java 17 or 21 is needed; this machine has:"; java -version; exit 1; }
[ -e "$dir" ] && [ -n "$(ls -A "$dir" 2>/dev/null)" ] && { echo "$dir is not empty; name a new folder."; exit 1; }
echo "@sha256@  $here/@archive@" | sha256sum -c --quiet - || { echo "The archive is damaged: copy it again."; exit 1; }
mkdir -p "$dir" && tar -xzf "$here/@archive@" -C "$dir" || exit 1
cd "$dir" || exit 1
dir=$(pwd)
sed -i "s|@user@|$(id -un)|; s|@dir@|$dir|g" ce2-server.service
java -jar updater/launcher.jar --install || { echo "The pack is not installed. To try again: cd $dir && java -jar updater/launcher.jar --install"; exit 1; }
printf 'Do you accept the Minecraft EULA (https://aka.ms/MinecraftEULA)? [y/N] '
read -r answer
case "$answer" in
  y|Y) echo "eula=true" > eula.txt; echo "Done. Start it with: sh $dir/start.sh" ;;
  *) echo "Installed. Set eula=true in $dir/eula.txt before the server will run." ;;
esac
grep -q '^memory=.' updater/settings.properties || echo "First set the server's memory: memory= in $dir/updater/settings.properties, like memory=8G."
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


def published(site):
	"""{path: entry} of the newest version's server list."""
	local = pp.newest(site)
	if not pp.versions(site):
		raise amp.Stop('the site holds no version with a server list yet: publish one first')
	with open(os.path.join(site, 'objects', pp.pack_files(local)[pp.SERVER_LIST]), encoding='utf8') as f:
		return json.load(f)['files']


def carried(files):
	"""{name: path} of the files that no program may download, from this instance."""
	out = {}
	for rel, entry in files.items():
		if entry.get('hand'):
			path = os.path.join(amp.ROOT, rel)
			if not os.path.isfile(path) or amp.file_hash(path) != entry['sha1']:
				raise amp.Stop(f'{rel} is not here in the published version')
			out[os.path.basename(rel)] = path
	return out


def build(home, site):
	settings = amp.settings()
	conf, url = settings['test_server'], settings['site']['url']
	fingerprint, files = pp.recorded_fingerprint(home), published(site)
	by_hand, recording = carried(files), 'perf/ce-server.jfc' in files
	jar = installer(home, conf)
	out = os.path.join(home, 'out', 'server_setup')
	shutil.rmtree(out, ignore_errors=True)
	os.makedirs(out)
	with tempfile.TemporaryDirectory(prefix='ce-server-') as tmp:
		server = os.path.join(tmp, 'server')
		os.mkdir(server)
		print('installing the Forge server...')
		done = subprocess.run(['java', '-jar', jar, '--installServer', server], cwd=tmp, text=True,
							  stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
		if done.returncode or not os.path.isfile(os.path.join(server, 'run.sh')):
			raise amp.Stop('the Forge installer failed:\n' + done.stdout[-2000:])
		for name in ('run.sh', 'run.bat', 'user_jvm_args.txt'):      # the first two would start the game without the launcher
			os.remove(os.path.join(server, name))
		toml, host = os.path.join(tmp, 'server.toml'), url.split('//')[1]
		with open(toml, 'w', encoding='utf8') as f:
			f.write(SERVER_TOML % {'host': host})      # --install adds the version's folder
		read = amp.tool(home, 'server-config', toml)   # a misspelled key would leave AutoModpack's default
		if read != EXPECTED % host:
			raise amp.Stop(f'AutoModpack reads server.toml as: {read}')
		put = {'automodpack/server.toml': toml, 'updater/launcher.jar': amp.launcher_jar(home),
				 **{f'updater/lib/{n}': p for n, p in amp.launcher_libs(home).items()},
				 **{f'updater/drop/{n}': p for n, p in by_hand.items()}}
		# The real pack's memory is the machine's own business (R84): empty until the owner fills it in.
		texts = {'start.sh': START_SH % conf, 'ce2-server.service': SERVICE, 'user_jvm_args.txt': JAVA_OPTIONS + (RECORDING if recording else ''),
				 'updater/settings.properties': amp.launcher_settings(site=url, fingerprint=fingerprint,
																	 memory='' if recording else f'{conf["max_memory_mb"]}M')}
		archive = os.path.join(out, ARCHIVE)
		with tarfile.open(archive, 'w:gz') as z:
			for name in sorted(os.listdir(server)):
				z.add(os.path.join(server, name), name, filter=lambda m: None if m.name.endswith('.log') else m)
			for rel, path in sorted(put.items()):
				z.add(path, rel)
			for rel, text in texts.items():
				info, data = tarfile.TarInfo(rel), text.encode()
				info.size, info.mode = len(data), 0o755 if rel.endswith('.sh') else 0o644
				z.addfile(info, io.BytesIO(data))
	values = {'archive': ARCHIVE, 'sha256': amp.file_hash(archive, 'sha256')}
	shutil.copyfile(os.path.join(amp.ROOT, 'tools', 'collect_amp_logs.py'), os.path.join(out, 'collect_amp_logs.py'))
	for name, body in (('setup.sh', SETUP_SH), ('README.txt', README % {**conf, 'site': url})):
		for key, value in values.items():
			body = body.replace(f'@{key}@', value)
		with open(os.path.join(out, name), 'w', encoding='utf8', newline='\n') as f:
			f.write(body)
	return out


def main():
	ap = argparse.ArgumentParser(description='Build the setup folder of a new game server.')
	ap.add_argument('--home', required=True, help='publishing folder whose key signs the pack (~/ce_publish_test or ~/ce_publish)')
	ap.add_argument('--site', default=pp.SITE_DEFAULT, help=f'site repository (default {pp.SITE_DEFAULT})')
	args = ap.parse_args()
	try:
		out = build(amp.publish_home(args.home), os.path.abspath(os.path.expanduser(args.site)))
	except amp.Stop as e:
		sys.exit(f'ERROR: {e}')
	print(out)
	for name in sorted(os.listdir(out)):
		print(f'  {name}  {os.path.getsize(os.path.join(out, name)):,} bytes')


if __name__ == '__main__':
	main()
