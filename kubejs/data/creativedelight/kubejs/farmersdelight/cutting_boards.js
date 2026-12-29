// requires: creativedelight
// requires: farmersdelight
// Extra cutting boards, registered by the repackedFarmers member (FDBackportRegistry). They work like FD's board (same
// block class and block entity). Recipe: FD's board shape (2 sticks, 4 of the material).
// - Stone (TODO cooking/kitchen #25; kitchen.md 2.8): granite, andesite, diorite; the polished stone for the planks.
//   Pickaxe.
// - Wood (TODO cooking/kitchen #38; kitchen.md 2.11): the 8 vanilla woods other than spruce and 9 modded ones, each with
//   its mod (plan_wood_kitchen.md R5); that wood's planks, any treated plank for treated wood. Axe.
//   FD's own board is the spruce one: its recipe takes #creativedelight:cutting_board_planks, every plank except the
//   woods with their own board (other modded and vertical planks included), instead of #minecraft:planks. Both sets get
//   the wooden board's counter-topper and hammer tags.
ServerEvents.tags('block', e => {
	if (!global.CD || !global.CD.on('farmersdelight')) return
	var t = global.tags
	var b = global.blocks
	var made = woodBoards().map(p => String(p[0])) // block and item ids are the same
	var wood = b.wood_cutting_boards.filter(x => made.indexOf(String(x)) >= 0)

	t.mineable(e, 'pickaxe', null, b.stone_cutting_boards)
	t.mineable(e, 'axe', null, wood)
	t.add(e, b.t_hammer_no_rotate, b.stone_cutting_boards.concat(wood))
	if (global.CD.on('cookingforblockheads')) {
		t.add(e, b.t_counter_toppers, b.stone_cutting_boards.concat(wood))
	}
})

ServerEvents.tags('item', e => {
	if (!global.CD || !global.CD.on('farmersdelight')) return
	var i = global.item
	global.tags.addMatching(e, i.t_cutting_board_planks, i.planks, { except: woodBoards().map(p => p[1]) })
})

ServerEvents.recipes(e => {
	if (!global.CD || !global.CD.on('farmersdelight')) return
	var i = global.item
	var R = global.NCH.forPack('creativedelight')

	global.CD.recipes(() => {
		;[[i.granite_cutting_board, i.polished_granite], [i.andesite_cutting_board, i.polished_andesite],
			[i.diorite_cutting_board, i.polished_diorite]].concat(woodBoards()).forEach(p => {
			R.shaped(p[0], ['/##', '/##'], { '/': i.stick, '#': p[1] }, e, String(p[0]).split(':')[1])
		})
		R.remove({ id: 'farmersdelight:cutting_board' }, e)
		R.shaped(i.cutting_board, ['/##', '/##'], { '/': i.stick, '#': i.t_cutting_board_planks }, e, 'cutting_board')
	})
})

// [board, planks] for each wood board whose wood is there
function woodBoards() {
	var i = global.item
	var boards = ['oak', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'crimson', 'warped',
		'ancient', 'azalea', 'blossom', 'twisted', 'driftwood'].map(w => [i[w + '_cutting_board'], i['planks_' + w]])
		.filter(p => global.has(p[1]))
	if (global.has('vinery')) boards.push([i.cherry_cutting_board, i.cherry_planks])
	if (global.has('quark')) boards.push([i.bamboo_cutting_board, i.bamboo_planks])
	if (global.has('botania')) boards.push([i.dreamwood_cutting_board, i.dreamwood_planks])
	// the treated plank tag is in the forge namespace, so its mod is asked
	if (global.has('immersiveengineering')) boards.push([i.treated_wood_cutting_board, i.t_treated_wood])
	return boards
}
