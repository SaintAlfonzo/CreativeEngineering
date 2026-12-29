#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Build the starter zip players import into ATLauncher (feature_writeup/plan_update_pipeline.md, releases #10).

  python3 tools/build_starter_zip.py [--home DIR] [--out FILE]

MultiMC format: Minecraft and Forge versions, the instance's name, icon, memory and Java arguments, the pinned
AutoModpack jar (with the client fix while settings.json has one) and its client presets. No server address, no launch commands, nothing else. Values come from
tools/player_pack/settings.json; those still null or marked as placeholders are listed at the end of the run.
Same settings = same zip, byte for byte.
"""
import argparse
import json
import os
import sys
import tempfile
import zipfile

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'player_pack'))
import amp

ICON = 'creative_engineering_2'
# R35: updates apply at game start. The rest closes what a server could otherwise change (automodpack_audit.md).
CLIENT_TOML = '''update-selected-modpack-on-launch = true
self-updater = false
sync-automodpack-version = false
sync-versions = false
share-generated-modpack = false
'''
CLIENT_READ = ('update-selected-modpack-on-launch=true self-updater=false sync-automodpack-version=false sync-versions=false '
			   'share-generated-modpack=false')


AMP_NOTICE = '''AutoModpack {version}, by Skidam
  https://modrinth.com/mod/automodpack
  Source: https://github.com/Skidamek/AutoModpack/tree/v{version}
  File: mods/{file}, {state}
  License: LGPL-3.0-or-later; the text is in the file, under META-INF/licenses/automodpack

'''


def properties(values):
	"""A Java .properties text (ATLauncher reads instance.cfg with Properties.load)."""
	def escape(v):
		return str(v).replace('\\', '\\\\').replace('\n', '\\n').replace('\r', '')
	return ''.join(f'{k}={escape(v)}\n' for k, v in values.items())


def instance_cfg(starter):
	cfg = {'InstanceType': 'OneSix', 'name': starter['instance_name'], 'iconKey': ICON}
	if starter['max_memory_mb'] is not None:
		cfg.update(OverrideMemory='true', MaxMemAlloc=int(starter['max_memory_mb']))
	if starter['jvm_args'] is not None:
		cfg.update(OverrideJavaArgs='true', JvmArgs=starter['jvm_args'], JVMArgs=starter['jvm_args'])
	return properties(cfg)


def build(home, out):
	conf = amp.settings()
	starter = conf['starter']
	with open(os.path.join(amp.ROOT, 'pack', 'manifest.json'), encoding='utf8') as f:
		pack = json.load(f)
	if pack['loader']['type'] != 'Forge':
		raise amp.Stop(f'pack/manifest.json names loader {pack["loader"]}, expected Forge')
	components = [{'important': True, 'uid': 'net.minecraft', 'version': pack['minecraft']},
				  {'uid': 'net.minecraftforge', 'version': pack['loader']['version']}]
	jar = amp.client_jar(home)
	name = os.path.basename(jar)
	state = 'modified for this pack: META-INF/ce-modified in it holds the change and its source' if name != conf['automodpack']['file'] else 'unmodified'
	icon = os.path.join(amp.ROOT, starter['icon'])
	with open(icon, 'rb') as f:
		icon_bytes = f.read()
	with open(os.path.join(amp.HERE, 'resource_pack_notices.txt'), 'rb') as f:   # the card holds Engineers GUIs art
		notices = AMP_NOTICE.format(version=conf['automodpack']['version'], file=name, state=state).encode() + f.read()
	with open(jar, 'rb') as f:
		jar_bytes = f.read()
	with tempfile.TemporaryDirectory() as tmp:   # the jar itself reads the presets, so a renamed key is caught here
		preset = os.path.join(tmp, 'client.toml')
		with open(preset, 'w', encoding='utf8') as f:
			f.write(CLIENT_TOML)
		read = amp.tool(home, 'client-config', preset)
	if read != CLIENT_READ:
		raise amp.Stop(f'AutoModpack reads the client presets as: {read}')
	entries = {
		'mmc-pack.json': json.dumps({'components': components, 'formatVersion': 1}, indent=1).encode() + b'\n',
		'instance.cfg': instance_cfg(starter).encode('latin-1'),
		f'{ICON}.png': icon_bytes,
		'licenses.txt': notices,
		f'.minecraft/mods/{name}': jar_bytes,
		'.minecraft/automodpack/client.toml': CLIENT_TOML.encode(),
	}
	os.makedirs(os.path.dirname(out), exist_ok=True)
	with zipfile.ZipFile(out + '.part', 'w') as z:
		for name, data in entries.items():
			info = zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0))
			info.external_attr = 0o644 << 16
			info.compress_type = zipfile.ZIP_DEFLATED
			z.writestr(info, data)
	os.replace(out + '.part', out)
	left = [text for text, is_left in (
		(f'icon: stand-in {starter["icon"]}; ATLauncher shows a 300x150 card', starter['icon_is_placeholder']),
		('memory: not set, players get ATLauncher\'s own default (releases #12)', starter['max_memory_mb'] is None),
		('Java arguments: not set', starter['jvm_args'] is None)) if is_left]
	return entries, left


def main():
	ap = argparse.ArgumentParser(description='Build the starter zip players import into ATLauncher.')
	ap.add_argument('--home', help='publishing folder (default ~/ce_publish)')
	ap.add_argument('--out', help='zip to write (default <home>/out/<zip_name>)')
	args = ap.parse_args()
	try:
		home = amp.publish_home(args.home)
		out = os.path.abspath(args.out or os.path.join(home, 'out', amp.settings()['starter']['zip_name']))
		entries, left = build(home, out)
	except amp.Stop as e:
		sys.exit(f'ERROR: {e}')
	print(f'{out}: {os.path.getsize(out) / 1e6:.1f} MB, sha256 {amp.file_hash(out, "sha256")}')
	for name in entries:
		print('  ' + name)
	for text in left:
		print('PLACEHOLDER ' + text)


if __name__ == '__main__':
	main()
