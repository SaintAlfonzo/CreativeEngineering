// requires: creativedelight
// Stew by the bucket (Creative Delight farm/Stews): milked from a mooshroom or a moobloom, four bowls each. The bottle is
// drunk, and both pour into a Supplementaries jar (tools/gen_soup_soft_fluids.py). Suspicious stew keeps its effects:
// the bowls take the bucket's tag, so that recipe is by hand only (a Create copy of it would lose them).
ServerEvents.recipes(e => {
	if (!global.CD) return
	var i = global.item
	if (!i.mushroom_stew_bucket) return   // Creative Common older than the dict keys
	var R = global.NCH.forPack('creativedelight')
	global.CD.recipes(() => {
		var bowls = [i.bowl, i.bowl, i.bowl, i.bowl]
		R.shapeless(Item.of(i.mushroom_stew, 4), [i.mushroom_stew_bucket].concat(bowls), e, 'mushroom_stew_from_bucket')
		var stew = R.shapeless(Item.of(i.suspicious_stew, 4), [i.suspicious_stew_bucket].concat(bowls), e, 'suspicious_stew_from_bucket_manual_only')
		if (stew) stew.modifyResult((grid, result) => {
			var bucket = grid.find(Ingredient.of(i.suspicious_stew_bucket))
			var out = result.copy()
			var tag = bucket == null ? null : bucket.getNbt()   // KubeJS's names: getTag and hasTag() are not visible to scripts
			if (tag) out.setNbt(tag.copy())
			return out
		})
	})
})
