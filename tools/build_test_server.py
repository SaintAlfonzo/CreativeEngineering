#!/usr/bin/env python3
"""
build_test_server.py - the server half of the small test pack (feature_writeup/plan_update_pipeline.md), as a folder
to carry to a new machine on a flash drive: an archive with a fresh Forge server from Forge's installer, the listed
"both" mods, AutoModpack and its server.toml, plus setup.sh / setup.ps1 that install and verify it (no internet
needed on the new machine).

    python3 tools/build_test_server.py [--home ~/ce_publish_test] [--list tools/player_pack/test_pack.csv]

Written to <home>/out/flashdrive/. It holds no world, key or eula.txt.
"""
import argparse
import os
import subprocess
import sys
import tarfile
import tempfile
import urllib.request

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'player_pack'))
sys.path.insert(1, os.path.dirname(os.path.abspath(__file__)))
import amp  # noqa: E402
import publish_pack as pp  # noqa: E402

ARCHIVE = 'ce2-test-server.tar.gz'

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

For testing the pack transfer. The new machine needs Java 17 or 21 and no internet for the setup.

Copy this whole folder from the flash drive, then, naming a new empty folder for the server:

  Linux:    sh setup.sh ~/ce2-server
  Windows:  powershell -ExecutionPolicy Bypass -File setup.ps1 C:\\ce2-server

The script checks Java and the archive, unpacks it, checks every mod and asks about the Minecraft EULA.
Start the server with run.sh (Linux) or run.bat (Windows) in the new folder. Players use TCP port 25565.
The players' files come from %(site)s; this server only names that address.
'''

SETUP_SH = r'''#!/bin/sh
# Installs the test server into a new folder: checks Java (17 or 21) and the archive, unpacks, verifies every jar.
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
sha1sum -c --quiet verify/server.sha1 || { echo "DRIFT: a mod does not match."; exit 1; }
[ "$(ls mods/*.jar | wc -l)" -eq "$(wc -l < verify/server.sha1)" ] || { echo "DRIFT: extra jars in mods/."; exit 1; }
chmod +x run.sh
printf 'Do you accept the Minecraft EULA (https://aka.ms/MinecraftEULA)? [y/N] '
read -r answer
case "$answer" in
  y|Y) echo "eula=true" > eula.txt; echo "Done. Start it with: cd $dir && ./run.sh nogui" ;;
  *) echo "Installed. Set eula=true in $dir/eula.txt before the server will run." ;;
esac
'''

SETUP_PS1 = r'''# Installs the test server into a new folder: checks Java (17 or 21) and the archive, unpacks, verifies every jar.
#   powershell -ExecutionPolicy Bypass -File setup.ps1 C:\ce2-server
param([Parameter(Mandatory = $true)][string]$Dir)
$archive = Join-Path $PSScriptRoot '@archive@'
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { 'Java is not installed: install Java 17 or 21 first.'; exit 1 }
if (-not ((& java -version 2>&1 | Out-String) -match 'version "(17|21)[."]')) { 'Java 17 or 21 is needed.'; exit 1 }
if ((Test-Path -LiteralPath $Dir) -and (Get-ChildItem -LiteralPath $Dir -Force)) { "$Dir is not empty; name a new folder."; exit 1 }
if ((Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash.ToLower() -ne '@sha256@') { 'The archive is damaged: copy it again.'; exit 1 }
New-Item -ItemType Directory -Force -Path $Dir | Out-Null
tar -xzf $archive -C $Dir
if ($LASTEXITCODE -ne 0) { 'Unpacking failed.'; exit 1 }
$lines = Get-Content -LiteralPath (Join-Path $Dir 'verify/server.sha1')
foreach ($line in $lines) {
  $sum, $path = $line -split '  ', 2
  if ((Get-FileHash -LiteralPath (Join-Path $Dir $path) -Algorithm SHA1).Hash.ToLower() -ne $sum) { "DRIFT: $path"; exit 1 }
}
if ((Get-ChildItem -LiteralPath (Join-Path $Dir 'mods') -Filter *.jar).Count -ne $lines.Count) { 'DRIFT: extra jars in mods.'; exit 1 }
if ((Read-Host 'Do you accept the Minecraft EULA (https://aka.ms/MinecraftEULA)? [y/N]') -eq 'y') {
  Set-Content -LiteralPath (Join-Path $Dir 'eula.txt') -Value 'eula=true'
  "Done. Start it with run.bat nogui in $Dir"
} else { "Installed. Set eula=true in $Dir\eula.txt before the server will run." }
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
	out = os.path.join(home, 'out', 'flashdrive')
	os.makedirs(out, exist_ok=True)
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
		os.makedirs(os.path.join(server, 'verify'))
		with open(os.path.join(server, 'verify', 'server.sha1'), 'w', encoding='utf8', newline='\n') as f:
			f.write(''.join(f'{amp.file_hash(p)}  mods/{os.path.basename(p)}\n' for p in sorted(jars)))
		extra = {f'mods/{os.path.basename(p)}': p for p in jars}
		extra['automodpack/server.toml'] = toml
		archive = os.path.join(out, ARCHIVE)
		with tarfile.open(archive + '.part', 'w:gz') as z:
			for name in sorted(os.listdir(server)):
				z.add(os.path.join(server, name), name, filter=lambda m: None if m.name.endswith('.log') else m)
			for rel, path in sorted(extra.items()):
				z.add(path, rel)
	os.replace(archive + '.part', archive)
	values = {'archive': ARCHIVE, 'sha256': amp.file_hash(archive, 'sha256')}
	for name, body, newline in (('setup.sh', SETUP_SH, '\n'), ('setup.ps1', SETUP_PS1, '\r\n'),
								('README.txt', README % {**conf, 'site': settings['site']['url']}, '\r\n')):
		for key, value in values.items():
			body = body.replace(f'@{key}@', value)
		with open(os.path.join(out, name), 'w', encoding='utf8', newline=newline) as f:
			f.write(body)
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
	print(out)
	for name in sorted(os.listdir(out)):
		print(f'  {name}  {os.path.getsize(os.path.join(out, name)):,} bytes')


if __name__ == '__main__':
	main()
