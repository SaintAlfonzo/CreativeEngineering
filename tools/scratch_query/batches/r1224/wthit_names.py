# SPDX-License-Identifier: GPL-3.0-only
"""CQ-WL-01: every pack WTHIT plugin the log initializes has a name (config.waila.plugin_<id>) in a jar's or the
KubeJS en_us.json. Run in the game folder. Prints id = name; exit 1 when one is missing or none was found."""
import glob
import io
import json
import re
import sys
import zipfile

NS = "creativecompat|creativedelight|creativeatmosphere|creativeengineering|brewinandchewin|vinery"
ids = sorted(set(re.findall(r"Initializing (?:client |common )?plugin ((?:%s):[a-z_]+)" % NS, open("logs/latest.log", errors="replace").read())))
names = {}
jars = glob.glob("mods/*.jar")
for jar in jars:
	try:
		z = zipfile.ZipFile(jar)
	except (OSError, zipfile.BadZipFile):
		continue
	for n in z.namelist():
		if n.startswith("META-INF/jarjar/") and n.endswith(".jar"):
			jars.append(io.BytesIO(z.read(n)))
		if re.fullmatch(r"assets/[^/]+/lang/en_us\.json", n):
			try:
				d = json.loads(z.read(n).decode("utf-8-sig"), strict=False)
			except ValueError:
				continue
			names.update({k: v for k, v in d.items() if k.startswith("config.waila.plugin_")})
missing = []
for i in ids:
	ns, path = i.split(":")
	key = next((k for k in ("config.waila.plugin_%s.%s" % (ns, path), "config.waila.plugin_%s" % path,
							"config.waila.plugin_%s:%s" % (ns, path)) if k in names), None)
	print(i, "=", names[key] if key else "MISSING")
	if not key:
		missing.append(i)
print("plugins", len(ids), "missing", len(missing))
sys.exit(1 if missing or not ids else 0)
