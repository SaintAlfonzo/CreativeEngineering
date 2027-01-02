// requires: creativedelight
// requires: oceanic_delight
// Sea grape stems are kelp (ocean_delight.md section 9, STP-237): every stem block broken gives one kelp, also those that
// fall because the one below is gone. The fruit keeps its own drop; the wild plant is one stem block with its grape.
// A rule of Creative Loot's drops engine (loot/09_drops.js).
global.LOOT.rules(function (L) {
	if (!global.CD || !global.CD.on('oceanic_delight')) return
	L.drop(['oceanic_delight:blocks/sea_grape_plant', 'oceanic_delight:blocks/wild_sea_grape'], global.item.kelp, {})
})
