// requires: creativedelight
// requires: vintagedelight
// requires: morejs
// Vintage Delight Wandering Trader stock (ports/vintageport #6): the magic peanut as a rare offer, priced like the Pale and
// Dark bell pepper seeds (rusticdelight/trades.js). Pools and helper as economy/wandering_trades.js.
MoreJSEvents.wandererTrades(e => {
	if (!global.CD || !global.CD.on('vintagedelight')) return
	var i = global.item
	var t = global.trades
	t.sell(e, t.RARE, [i.magic_peanut], { emeralds: 48, maxUses: 3 })
})
