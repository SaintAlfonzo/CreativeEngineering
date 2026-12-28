// ============================================================
// JEI hide
// ============================================================
function hideRemovedItems(e) {
	global.removedItems.forEach(id => e.hide(id));
}

// Waxed copper (jei-ordering #12): the clean and aged ones stand for it, and waxing has its own JEI page. Waxed iron
// stays listed. Creative Oxidation hides its own waxed blocks ([items] jei).
function hideWaxedCopper(e) {
	(global.copperFamilies || []).forEach(c => c.waxed.forEach(id => e.hide(id)));
}

JEIEvents.hideItems(e => {
	hideRemovedItems(e);
	hideWaxedCopper(e);
});

// ============================================================
// Tooltip flag
// ============================================================
function tagRemovedItems(e) {
	global.removedItems.forEach(id => {
		e.add(id, global.tooltips.buildTooltipLine(['REMOVED ITEM: DO NOT USE', global.tooltips.col.removed, { bold: true }]));
	});
}

ItemEvents.tooltip(e => {
	tagRemovedItems(e);
});

// Unwanted enchanted books (the three Nock Enough Arrows enchantments): Creative Magic (assets/creativemagic/kubejs/jei.js).

console.log('Hello! The jei event has finished!')
