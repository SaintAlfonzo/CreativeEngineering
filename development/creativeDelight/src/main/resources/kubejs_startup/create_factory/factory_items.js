// requires: create_factory
// Create Factory item changes. Creative Delight startup script, loaded from the jar after the pack's startup_scripts,
// so global.item and global.removedItems exist here. Restart to apply.

// Cake Paste is out (TODO breads-and-dough #1): hidden in JEI, tags stripped. It only made the uncooked waffle, which any
// dough makes. Its mixing and its press are removed in data/creativedelight/kubejs/create/recipes.js.
global.removedItems.push(global.item.cake_paste)
