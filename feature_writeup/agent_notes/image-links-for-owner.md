# Image links for the owner

Rule (owner, 2026-12-08): ALWAYS give a clickable image link when presenting images to the owner, or when asking for a
decision about images. This applies to every agent and has no exceptions.

- **Covers** textures, renders, previews, mock-ups, icons, palettes and screenshots.
- **Form:** a markdown link relative to the instance root, e.g. `[pylon preview](feature_writeup/todo/pylon_preview.png)`.
  A bare path or a file name alone does not count, and neither does an image only the agent has opened.
- **Files outside the repo** (scratchpad, `/tmp`): copy them into the repo first (`feature_writeup/todo/` or the
  feature's folder), since the owner cannot open them from the editor. Prefer one small combined sheet.
- **Decisions:** the link goes in a message before the question, again each time it is asked. An AskUserQuestion dialog
  can hide earlier text, so also name the file and label each option as it is labeled in the image.
- **Real text block before every prompt** (owner, 2026-12-09): when a prompt (AskUserQuestion, plan approval) needs
  image or file links, write them as a visible reply text block before the tool call, with the links at its start.
  Links that appear only in thinking do not count: the VS Code extension shows such thinking as one short
  "· summary" row that cannot be opened, with the links gone (finding 2026-12-09: the turn went thinking ->
  AskUserQuestion with no text block). Check before calling the tool: if this turn has no text block with the
  links, write one first.
- **Every link, every time** (owner, 2026-12-10): any picture or doc link that comes up is printed in a real reply
  text block, not only in thinking, a tool call or result, a dialog or a subagent report. The final message repeats
  any link the owner still needs.
- **Questions carry their own evidence** (owner, 2026-12-10): the extension folds tool calls, results and thinking
  into summary rows, and an open dialog can hide all text above it. Each question states the finding it rests on,
  names the items, links its files and images, and each option says its concrete consequence (`preview` for values,
  code or tables). Evidence too long for a dialog: end the turn with a plain text message instead.
- **Hook** (owner, 2026-12-10): `tools/ask_hook.py` runs before every AskUserQuestion and blocks a dialog whose
  question, option or preview names an image or doc file without a markdown link, or links into `/tmp` or a
  scratchpad. Its message says to print the links in a reply text block before calling again.
- **Subagents:** their brief's return format ends with a `Links:` list of repo-relative paths (CLAUDE.md agent-to-agent
  rule); give those links in your own reply, since the owner does not see their reports.
