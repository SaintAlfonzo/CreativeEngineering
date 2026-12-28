// SPDX-License-Identifier: GPL-3.0-only
// requires: miners_delight
// Miner's Delight item changes. Creative Delight startup script, loaded from the jar after the pack's startup_scripts,
// so global.item and global.removedItems exist here. Restart to apply.

// Takoyaki, Glow Ink Pasta and Moss are off until the cave update (plan_1.4.0_build.md B95): hidden in JEI, tags
// stripped, ids kept. Oceanic Delight's Takoyaki, Hostile Delight's Glowing Ink Pasta and vanilla moss stay. Their
// recipes are removed in data/creativedelight/kubejs/miners_delight/recipes.js.
global.removedItems.push(global.item.takoyaki, global.item.glow_ink_pasta, global.item.miners_delight_moss)
