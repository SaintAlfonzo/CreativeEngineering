#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""PreToolUse hook for AskUserQuestion: block a dialog the owner cannot evaluate.

The VS Code extension can hide every text block above an open dialog, so a question must carry its own links
(feature_writeup/agent_notes/image-links-for-owner.md, owner 2026-12-10). Blocks (exit 2, reason on stderr) when:
  - a question, header or option text names an image or doc file without a markdown link to it;
  - any link (previews included) points into /tmp or a scratchpad, which the owner cannot open from the repo.
Previews are not checked for bare names: they hold code and tables where file names are data.

Self-test: python3 tools/ask_hook.py --test
"""
import json
import re
import sys

EXT = r"(?:png|jpe?g|gif|webp|svg|md|csv|pdf|txt|html)"
LINK = re.compile(r"\[[^\]]*\]\(([^)\s]+)[^)]*\)")
BARE = re.compile(r"(?<![\w/.-])([\w./~-]*[\w-]\." + EXT + r")\b", re.I)
BAD_TARGET = re.compile(r"^(?:file://)?(?:/tmp/|/var/tmp/)|scratchpad", re.I)

ADVICE = ("Print the links in a real reply text block first, then call AskUserQuestion again with "
          "[name](repo/relative/path) links inside the question or option text. Files outside the repo: copy them "
          "into the repo (feature_writeup/todo/ or the feature's folder) first. Rule: "
          "feature_writeup/agent_notes/image-links-for-owner.md")


def problems(tool_input):
    found = []
    for qi, q in enumerate(tool_input.get("questions") or [], 1):
        texts = [q.get("question", ""), q.get("header", "")]
        previews = []
        for o in q.get("options") or []:
            texts += [o.get("label", ""), o.get("description", "")]
            previews.append(o.get("preview", "") or "")
        for t in texts + previews:
            for target in LINK.findall(t or ""):
                if BAD_TARGET.search(target):
                    found.append(f"question {qi}: link into /tmp or a scratchpad: {target}")
        for t in texts:
            rest = LINK.sub(" ", t or "").replace("`", " ")
            for name in BARE.findall(rest):
                found.append(f"question {qi}: '{name}' is named without a markdown link")
    return sorted(set(found))


def main():
    try:
        data = json.load(sys.stdin)
    except ValueError:
        return 0
    if data.get("tool_name") != "AskUserQuestion":
        return 0
    found = problems(data.get("tool_input") or {})
    if not found:
        return 0
    print("AskUserQuestion blocked: the owner may see only the dialog.\n- " + "\n- ".join(found) + "\n" + ADVICE,
          file=sys.stderr)
    return 2


def selftest():
    def q(text, desc="d", preview=None):
        o = {"label": "A", "description": desc}
        if preview is not None:
            o["preview"] = preview
        return {"questions": [{"question": text, "header": "h", "options": [o, {"label": "B", "description": "d"}]}]}
    cases = [
        (q("Pick a palette for pylon.png?"), True),
        (q("Pick a palette for [pylon](feature_writeup/todo/pylon.png)?"), False),
        (q("See [sheet](/tmp/x/scratchpad/sheet.png)?"), True),
        (q("Which?", preview="[a](/tmp/a.png)"), True),
        (q("Which?", preview="reads item_dict.js and todo.csv"), False),
        (q("Update the notes?", desc="Edit `CLAUDE.md` rules"), True),
        (q("Edit the rule in CLAUDE.md?"), True),
        (q("Version 1.19.2 or 2.0?"), False),
        (q("Use [CLAUDE.md](CLAUDE.md) as is?"), False),
    ]
    bad = [(i, c) for i, (c, want) in enumerate(cases) if bool(problems(c)) != want]
    for i, c in bad:
        print("FAIL case", i, problems(c))
    print("ask_hook selftest:", "FAIL" if bad else "ok", f"({len(cases)} cases)")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(selftest() if "--test" in sys.argv else main())
