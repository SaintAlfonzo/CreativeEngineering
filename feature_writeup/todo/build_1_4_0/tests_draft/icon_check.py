#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Window icon of a running scratch client, read as text (draft row CQ-UI-05).

    icon_check.py pack | vanilla      run in the client's game directory, as qrun's `shell` lines are

Finds the java process whose working directory is this one, its X11 window (by _NET_WM_PID) and the window's
_NET_WM_ICON. `pack`: exactly the sizes 256, 128, 64 and 32, each with the pixels of Creative Common's PNG. `vanilla`: none of
the sizes 256, 128 and 64. Exit 0 as asked, 1 not so, 2 no client or no X11 window (batch fault).
"""
import os
import subprocess
import sys

from PIL import Image

SIZES = (256, 128, 64, 32)


def run(*cmd, display):
	return subprocess.run(cmd, capture_output=True, text=True, env={**os.environ, "DISPLAY": display}).stdout


def client():
	"""Pid and X display of the java process running in this directory."""
	for pid in filter(str.isdigit, os.listdir("/proc")):
		try:
			if open(f"/proc/{pid}/comm").read().strip() != "java" or os.readlink(f"/proc/{pid}/cwd") != os.getcwd():
				continue
			for entry in open(f"/proc/{pid}/environ", "rb").read().split(b"\0"):
				if entry.startswith(b"DISPLAY="):
					return int(pid), entry[8:].decode()
		except OSError:
			continue
	return None, None


def icons(window, display):
	"""{(w, h): [argb, ...]} of a window."""
	text = run("xprop", "-id", window, "-notype", "-len", "100000000", "-f", "_NET_WM_ICON", "32c", " = $0+\\n", "_NET_WM_ICON", display=display)
	if " = " not in text:
		return {}
	data = [int(v) & 0xFFFFFFFF for v in text.split(" = ", 1)[1].replace(",", " ").split()]
	out, i = {}, 0
	while i + 2 <= len(data):
		w, h = data[i], data[i + 1]
		out[w, h] = data[i + 2:i + 2 + w * h]
		i += 2 + w * h
	return out


def png(path):
	return [(a << 24 | r << 16 | g << 8 | b) if a else 0 for r, g, b, a in Image.open(path).convert("RGBA").getdata()]


def main():
	want = sys.argv[1]
	pid, display = client()
	if not pid:
		sys.exit(print("icon_check: no client with an X display runs here") or 2)
	tree = run("xwininfo", "-root", "-tree", display=display)
	found = {}
	for word in (line.split()[0] for line in tree.splitlines() if line.strip().startswith("0x")):
		if run("xprop", "-id", word, "-notype", "_NET_WM_PID", display=display).strip().endswith(f"= {pid}"):
			found = icons(word, display) or found
	if not found:
		sys.exit(print("icon_check: the client has no window with an icon on X11") or 2)
	print("icon_check: sizes", " ".join(f"{w}x{h}" for w, h in sorted(found, reverse=True)))
	if want == "vanilla":
		ok = not any((s, s) in found for s in (256, 128, 64))
	else:
		base = os.path.join(os.environ["INST"], "development/creativeCommon/src/main/resources/assets/creativecommon/textures/window")
		ok = set(found) == {(s, s) for s in SIZES}
		for s in SIZES:
			same = [v if v >> 24 else 0 for v in found.get((s, s), [])] == png(f"{base}/icon_{s}.png")
			print(f"icon_check: {s} pixels", "same" if same else "DIFFERENT")
			ok = ok and same
	print("icon_check:", want, "OK" if ok else "BAD")
	sys.exit(0 if ok else 1)


if __name__ == "__main__":
	main()
