// requires: delightful
// Delightful hand-written compost rows (tools/gen_compost_values.py skips the items listed here): the Mini Pumpkin as the
// pumpkin and the mini melon. The mini seeds follow the seed rule (creativedelight/compost_rules.js). Startup script in
// the CD jar: an edit needs a CD rebuild and restart.
;(function () {
	var i = global.item

	global.compost.values('crops', [
		[i.mini_pumpkin, 0.65],
	])
})()
