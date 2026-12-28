// Creative Common: interchangeable grass plants for recipes (1.4.0 ruling B13). Two separate tags, short and tall, so the
// recipes that tell them apart (duck nest, goose nest) keep different patterns.
ServerEvents.tags('item', e => {
	var i = global.item
	var t = global.tags
	t.add(e, i.t_grass_like, [i.grass, i.fern])
	t.add(e, i.t_tall_grass_like, [i.tall_grass, i.large_fern])
})
