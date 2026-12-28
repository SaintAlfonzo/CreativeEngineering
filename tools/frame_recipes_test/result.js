// SPDX-License-Identifier: GPL-3.0-only
// Runs the collected recipe event and prints what it did (tools/frame_recipes_check.py reads it).
__fns.forEach(function (fn) { fn(__E) });
JSON.stringify({ recipes: __out, removed: __removed, errors: __errors, absent: global.NCH._absentCounts })
