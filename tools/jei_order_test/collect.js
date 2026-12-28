// The definition as the client gets it, and the raw add / remove calls of the server's tag event, per registry type
(function () {
	var out = { definition: JSON.parse(global.jeiOrder.toJson()), tags: {}, warnings: warnings, framesHidden: global.jeiFrames.hidden }
	;['item', 'fluid', 'effect'].forEach(function (type) {
		var calls = out.tags[type] = []
		global.jeiOrder.tag({
			add: function (tag, id) { calls.push(['add', String(tag), String(id)]) },
			remove: function (tag, id) { calls.push(['remove', String(tag), String(id)]) },
		}, type)
	})
	return JSON.stringify(out)
})()
