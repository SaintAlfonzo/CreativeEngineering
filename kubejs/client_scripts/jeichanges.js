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

// Creative Frames: old framed and copycat items another block took over, and the dropped tools (startup jei/frames.js).
// They keep working and carry no "removed item" tooltip, so they are not in global.removedItems.
function hideOldFrames(e) {
	if (!Platform.isLoaded('creativeframes')) return;
	global.jeiFrames.hidden.forEach(id => { if (Item.exists(id)) e.hide(id); });
}

JEIEvents.hideItems(e => {
	hideRemovedItems(e);
	hideWaxedCopper(e);
	hideOldFrames(e);
});

// ============================================================
// JEI add
// ============================================================
// Book of Tips (tooltips #29): its book.json makes no book item of its own, so Creative Compat without the pack's pages
// lists no empty book
// Dragon egg: no creative tab in 1.19.2, so JEI leaves it out (jei-coverage #34; owner, 2026-11-22: list every obtainable item)
// Blueberry pie slice: Delightful gives it a tab only next to the mod the pie comes from there (baking/baked-goods #14)
JEIEvents.addItems(e => {
	e.add(global.item.dragon_egg);
	if (Item.exists(global.item.blueberry_pie_slice)) e.add(global.item.blueberry_pie_slice);
	if (Platform.isLoaded('patchouli')) e.add(Item.of(global.item.guide_book, 1, { 'patchouli:book': 'creativecompat:book_of_tips' }));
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
