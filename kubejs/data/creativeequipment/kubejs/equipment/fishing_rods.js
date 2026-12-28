// requires: creativeequipment
// requires: iron_fishing_rods
// Creative Equipment: Iron Fishing Rods' crafts, with the worn rod's enchantments and name kept on the better one
// (gear/tuning #4). The smithing route and the netherite rod keep the whole item already.

ServerEvents.recipes(e => {
global.CEQ.recipes(() => {

const R = global.NCH.forPack('creativeequipment')
var i = global.item

;[
	['iron', i.iron_fishing_rod, i.fishing_rod, i.ingot_iron],
	['gold', i.gold_fishing_rod, i.iron_fishing_rod, i.any_ingot_gold],
	['diamond', i.diamond_fishing_rod, i.gold_fishing_rod, i.diamond],
].forEach(row => {
	R.remove({ id: 'iron_fishing_rods:' + row[0] + '_fishing_rod_recipe' }, e)
	R.shaped(row[1], ['  M', ' M ', 'R  '], { M: row[3], R: row[2] }, e, null, null, null, row[2])
})

})
})
