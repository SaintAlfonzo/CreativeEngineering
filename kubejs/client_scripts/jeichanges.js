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
// Enchanted books: JEI lists Stockpile and Recovery at their highest level only (Nock Enough Arrows leaves the lower ones
// out of the creative search). Level below the highest, per enchantment (jei-coverage #48).
const BOOK_LEVELS_BELOW = { 'nock_enough_arrows:stockpile': 3, 'nock_enough_arrows:recovery': 2 };
function addBookLevels(e) {
	if (!Platform.isLoaded('nock_enough_arrows')) return;
	Object.keys(BOOK_LEVELS_BELOW).forEach(id => {
		for (let lvl = 1; lvl <= BOOK_LEVELS_BELOW[id]; lvl++) e.add(Item.of(global.item.enchanted_book).enchant(id, lvl));
	});
}

// Book of Tips (tooltips #29): its book.json makes no book item of its own, so Creative Compat without the pack's pages
// lists no empty book
// Dragon egg: no creative tab in 1.19.2, so JEI leaves it out (jei-coverage #34)
// Blueberry pie slice: Delightful gives it a tab only next to the mod the pie comes from there (baking/baked-goods #14)
JEIEvents.addItems(e => {
	e.add(global.item.dragon_egg);
	if (Item.exists(global.item.blueberry_pie_slice)) e.add(global.item.blueberry_pie_slice);
	addBookLevels(e);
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
