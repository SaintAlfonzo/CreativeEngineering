# SPDX-License-Identifier: GPL-3.0-only
"""Read and write texture recipes in PNG metadata (engine: texturetools/core/recipe.py).

	recipe_tex show FILE...
	recipe_tex set FILE [--source TEXT] [--tool TEXT] [--note TEXT] [--input PNG]...
	recipe_tex sync [--write] [--all]     apply approved sources.csv rows; --all includes rows older than the rule
"""
import argparse
import json
import sys

from ..core import provenance, recipe


def main(argv=None):
	ap = argparse.ArgumentParser(prog="recipe_tex", description="Texture recipes in PNG metadata.")
	sub = ap.add_subparsers(dest="command", required=True)
	sub.add_parser("show").add_argument("files", nargs="+")
	put = sub.add_parser("set")
	put.add_argument("file")
	for name in ("source", "tool", "note"):
		put.add_argument("--" + name, default="")
	put.add_argument("--input", action="append", default=[], help="input image; its recipe is nested")
	syn = sub.add_parser("sync")
	syn.add_argument("--write", action="store_true", help="write (default: list only)")
	syn.add_argument("--all", action="store_true", help="also rows older than the automatic rule (backfill)")
	args = ap.parse_args(argv)
	try:
		if args.command == "show":
			for path in args.files:
				print(path)
				print(json.dumps(recipe.read(path), indent=2, sort_keys=True, ensure_ascii=False))
		elif args.command == "set":
			recipe.write(args.file, recipe.build(args.file, args.source, args.tool, args.note, args.input))
			print("Saved:   " + args.file)
		else:
			root = provenance.find_repo_root(".")
			if root is None:
				print("Error: sync needs the pack repo (no sources.csv at or above this folder)", file=sys.stderr)
				return 1
			changed, errors = recipe.sync(root, write_files=args.write, include_old=args.all)
			for path in changed:
				print(("wrote   " if args.write else "missing ") + path)
			for line in errors:
				print("Error: " + line, file=sys.stderr)
			print("%d file(s) %s, %d error(s)" % (len(changed), "written" if args.write else "to write", len(errors)))
			return 1 if errors else 0
	except (OSError, ValueError) as e:
		print("Error: {0}".format(e), file=sys.stderr)
		return 1
	return 0
