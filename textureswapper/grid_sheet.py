# SPDX-License-Identifier: GPL-3.0-only
"""Shim for texturetools/cli/grid_sheet.py, beside the other texture tools."""
import os
import sys

_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
if _ROOT not in sys.path:
	sys.path.append(_ROOT)

from texturetools.cli import grid_sheet as _cli  # noqa: E402

if __name__ == "__main__":
	sys.exit(_cli.main())
