// requires: creativedelight
// requires: hostiledelight
// Hostile Delight display names (TODO dishes/ingredients #30, largecontent/mod-additions #46, #48). Ids stay.
// renameItem, not e.add(key, value): the 2-arg add writes the key into the minecraft namespace's lang file, which
// Hostile Delight's own hostiledelight lang file can override (hostile-delight #8, ocean-foods #4, CQ-HTD-04).
ClientEvents.lang('en_us', e => {
	if (!global.CD) return
	var i = global.item
	e.renameItem(i.refinedgelatin, 'Gelatin')
	// largecontent/mod-additions #48 (R2) and #46 (R5): renames only, ids and sprites stay
	e.renameItem(i.suspiciousbaconandaggs, 'Green Eggs and Ham')
	e.renameItem(i.magmabrownie, 'Magma Gummy')
	e.renameItem(i.slimebrownie, 'Slime Gummy')
	// largecontent/mod-additions #45
	e.renameItem(i.ardentsauce, 'Blazing Sauce')
	e.renameItem(i.blazecookie, 'Blazing Cookie')
	// largecontent/mod-additions #6
	e.renameItem(i.magicalbutter, 'Ender Cream')
	e.renameItem(i.magicbuttercookie, 'Ender Cream Cookie')
})
