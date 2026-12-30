// SPDX-License-Identifier: GPL-3.0-only
// What canning.js reads of the game, for tools/test_bread_can.sh: the can types record and which mods are loaded.
// CAN_TYPES and ABSENT are written in front of this file by the test.
global.removedItems = global.removedItems || [];
global.CD.genMerge = function () { return CAN_TYPES };
Platform = { isLoaded: function (mod) { return ABSENT.indexOf(String(mod)) < 0 } };
global.has._cache = {};
// helpers canning.js calls that prelude.js does not record
['bulk', 'createDeploying', 'ieBlueprint', 'stonecutting'].forEach(function (m) { if (!global.NCH[m]) global.NCH[m] = function () {} });
