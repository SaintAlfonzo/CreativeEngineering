// priority: 900
// phase: helpers
// JEI order helper — global.jeiOrder. The pack's order for JEI's ingredient list
// (feature_writeup/jei_ordering.md). One definition, set by startup_scripts/jei/order.js, feeds both sides:
//   server  server_scripts/tags/jei_order_tags.js makes the creativecompat:jei/<path> tags from it
//           (item, fluid, mob_effect) through global.tags;
//   client  Creative Compat client kubejs/jei_order.js hands it to Compat (compat/jei/PackIngredientOrder), which sorts
//           JEI's list by category path, then each node's sort chain.
// Loads after the dicts (Common pack) and before the
// definition (startup_scripts, default priority).
//
// Definition shape:
//   {
//     types:    [['item', 'multiblock', 'fluid', 'effect']],  // ingredient types in order; others go after, in JEI's
//                                                             // order. Types in an inner list share the tree `main` and
//                                                             // sort together; a type on its own has a tree of its name
//     modOrder: ['minecraft', 'create', ...],                 // shared mod order for the 'mod' sort
//     trees: { main: [ node, ... ] },                         // one category tree per entry of `types`
//     modHome:  { create: 'engineering/create', ... },        // mod id -> the node its ingredients go to when no tag, list
//                                                             // or rule places them: after the node's own content, by
//                                                             // modOrder. Never a conflict
//     typeHome: { effect: 'effects' },                        // the same for every ingredient of a type (before modHome)
//     facets: { color: ['white', ['pane', '*_pane'], ...] },  // a property read off an id's path, as an ordered list of
//                                                             // values: a word (anywhere in the path) or [name, globs...].
//                                                             // The longest match wins; no match goes last
//     groupings: { wood: { form: ['form', 'wood'], wood: ['wood', 'form'] } },
//                                                             // player option -> value -> facets in sort order. The
//                                                             // options are creativecompat-client.toml [jei]
//     packHidden: { fluid: [ids] },                           // left out of JEI on purpose (never added); the report
//                                                             // counts them as hidden by the pack
//   }
//   node: {
//     id:       'copper',                                     // path segment: lowercase a-z 0-9 _
//     children: [ node, ... ],                                // order here = the order in JEI
//     sort:     ['list', 'mod', 'creative'],                  // this node's own members; default ['mod', 'creative']
//                                                             //   list      position in `list` (unlisted after)
//                                                             //   mod       modOrder rank (unlisted mods after, by id)
//                                                             //   name      display name, A-Z
//                                                             //   creative  creative tab order
//                                                             //   potion    potion stacks: per effect (in the effects' own
//                                                             //             order) the ids in `list` order, each by level and
//                                                             //             length; Create's fluid as drink, splash, lingering
//                                                             //   enchantment  books and tomes: per enchantment, level 1 up
//                                                             //   facet:x   the facet x of the definition
//                                                             //   group:x   the facets of the player's choice for x
//     list:     [global.item.copper_sword, ...],              // exact ids: members (tagged too) and their order
//     from:     ['@mod', '#forge:tag', 'minecraft:*_boat'],   // more members, tag side only (global.tags.addMatching)
//     except:   [global.item.x, 'mod:*_part'],              // taken back out of `from` (ids, wildcards, '#tags'), e.g.
//                                                             //   ids another node lists, so they don't conflict
//     modOrder: [...],                                        // per-node override of the shared modOrder
//     nbt:      [{ Key: 'value', Flag: true }, ...],          // NBT variants placed here. An item stack
//                                                             //   whose tag holds every key and value of an entry sits
//                                                             //   at this node (most keys wins, then the first entry);
//                                                             //   order: the plain item's own place, then entry order.
//                                                             //   Values: string, number, boolean (a byte 0/1 tag).
//                                                             //   $id: only stacks of this id ('fluid:create:potion'
//                                                             //   for a fluid; without it any item)
//     follow:   { parentId: [ids] },                          // these ids are placed here, by their parent's own place,
//                                                             //   then in this order; wins over tags. No chains
//     atEnd:    true,                                         // this node and its children sort after every unplaced
//                                                             //   ingredient of the type (the end of the list)
//     besideParent: true,                                     // with nbt or follow: they sit right after their plain item
//                                                             //   or parent, in order, instead of at this node
//   }
// Entries of `list`, `from`, `except` and `follow` are items unless they carry a type: 'fluid:minecraft:water',
// 'fluid:@create', 'effect:minecraft:speed', 'multiblock:immersiveengineering:multiblocks/crusher'.
// A node holds its own members before its children's. Multiblocks have no registry: their nodes place by `list`
// only. An ingredient's deepest creativecompat:jei/... tag is its place; see the writeup for conflicts.
console.log('JEI order helper starting')

global.jeiOrder = {

	TAG_ROOT: 'creativecompat:jei/',
	// definition type key -> tag registry (null: no registry, placed by `list` only)
	TAG_REGISTRY: { item: 'item', fluid: 'fluid', effect: 'mob_effect', multiblock: null },
	SORT_MODES: ['list', 'mod', 'name', 'alphabetical', 'creative', 'potion', 'enchantment'],
	SHARED_TREE: 'main',

	_def: { types: [], modOrder: [], trees: {}, packHidden: {} },

	// set the definition (startup_scripts/jei/order.js); checks it and keeps a plain copy
	define(def) {
		const out = {
			types: (def.types || []).map(t => Array.isArray(t) ? this._strings(t) : String(t)),
			modOrder: this._strings(def.modOrder),
			trees: {},
			modHome: this._plain(def.modHome),
			typeHome: this._plain(def.typeHome),
			facets: {},
			groupings: {},
			packHidden: {},
		}
		if (out.types.filter(t => Array.isArray(t)).length > 1) console.warn('global.jeiOrder: only one group of types can share the tree "' + this.SHARED_TREE + '"')
		out.types.forEach(t => (Array.isArray(t) ? t : [t]).forEach(type => {
			if (!(type in this.TAG_REGISTRY)) console.warn('global.jeiOrder: unknown type "' + type + '" (tags only for ' + Object.keys(this.TAG_REGISTRY) + ')')
		}))
		const facets = def.facets || {}
		Object.keys(facets).forEach(name => {
			out.facets[name] = facets[name].map(v => Array.isArray(v) ? { id: String(v[0]), match: this._strings(v.slice(1)) } : { id: String(v) })
		})
		const groupings = def.groupings || {}
		Object.keys(groupings).forEach(name => {
			out.groupings[name] = {}
			Object.keys(groupings[name]).forEach(option => {
				out.groupings[name][option] = this._strings(groupings[name][option])
				out.groupings[name][option].forEach(f => { if (!out.facets[f]) console.warn('global.jeiOrder: grouping "' + name + '" uses unknown facet "' + f + '"') })
			})
		})
		this._checking = out
		const trees = def.trees || {}
		Object.keys(trees).forEach(tree => {
			if (this._typesOf(out, tree).length === 0) console.warn('global.jeiOrder: tree "' + tree + '" has no type in `types`')
			out.trees[tree] = this._nodes(tree, trees[tree], [])
		})
		const hidden = def.packHidden || {}
		Object.keys(hidden).forEach(type => { out.packHidden[type] = this._strings(hidden[type]) })
		this._def = out
		const paths = {}
		let n = 0
		Object.keys(out.trees).forEach(tree => this.walk(tree, (node, path) => { paths[path] = true; n++ }))
		;[out.modHome, out.typeHome].forEach(homes => Object.keys(homes).forEach(key => {
			if (!paths[homes[key]]) console.warn('global.jeiOrder: home "' + homes[key] + '" of "' + key + '" is not a node')
		}))
		console.log('[jeiOrder] defined ' + n + ' nodes over ' + Object.keys(out.trees).length + ' trees')
		return out
	},

	definition() { return this._def },

	// what Creative Compat client kubejs/jei_order.js hands to Java
	toJson() { return JSON.stringify(this._def) },

	// 'equipment/tools/copper' -> 'creativecompat:jei/equipment/tools/copper'
	tagId(path) { return this.TAG_ROOT + path },

	// fn(node, path) for every node of a tree, parents before children
	walk(tree, fn) {
		const visit = (nodes, prefix) => nodes.forEach(node => {
			const path = prefix ? prefix + '/' + node.id : node.id
			fn(node, path)
			visit(node.children || [], path)
		})
		visit(this._def.trees[tree] || [], '')
	},

	// server side: one jei tag per node with members (`from` + `list`), for a ServerEvents.tags event
	// ServerEvents.tags('item', e => global.jeiOrder.tag(e, 'item'))
	tag(event, type) {
		if (!this.TAG_REGISTRY[type]) return
		let tags = 0
		const own = entries => (entries || []).map(e => this._entry(e)).filter(e => e.type === type).map(e => e.id)
		Object.keys(this._def.trees).filter(tree => this._typesOf(this._def, tree).indexOf(type) >= 0).forEach(tree => this.walk(tree, (node, path) => {
			const entries = own(node.from).concat(own(node.list))
			if (entries.length === 0) return
			const except = own(node.except)
			global.tags.addMatching(event, this.tagId(path), entries, except.length > 0 ? { except: except } : undefined)
			tags++
		}))
		console.log('[jeiOrder] ' + type + ': ' + tags + ' jei tags')
	},

	// ids a type leaves out of JEI on purpose (Creative Common client _lib/fluid_jei.js skips these fluids)
	packHidden(type) { return this._def.packHidden[type] || [] },

	// the ingredient types of a tree
	_typesOf(def, tree) {
		const out = []
		def.types.forEach(t => {
			if (Array.isArray(t)) { if (tree === this.SHARED_TREE) t.forEach(x => out.push(x)) }
			else if (t === tree) out.push(t)
		})
		return out
	},

	// 'fluid:minecraft:water' -> { type: 'fluid', id: 'minecraft:water' }; no type: an item
	_entry(entry) {
		const m = /^(item|fluid|effect|multiblock):(?=[@#\/]|[^:]+:)(.+)$/.exec(entry)
		return m ? { type: m[1], id: m[2] } : { type: 'item', id: entry }
	},

	_nodes(type, nodes, prefix) {
		const seen = {}
		return (nodes || []).map(node => {
			const id = String(node.id)
			const path = prefix.concat([id]).join('/')
			if (!/^[a-z0-9_]+$/.test(id)) console.warn('global.jeiOrder: ' + type + ' node "' + path + '" should be lowercase a-z 0-9 _ (it is a tag path)')
			if (seen[id]) console.warn('global.jeiOrder: duplicate ' + type + ' node "' + path + '", the first one is kept')
			seen[id] = true
			const out = { id: id }
			if (node.sort) {
				out.sort = this._strings(node.sort)
				out.sort.forEach(m => { if (this.SORT_MODES.indexOf(m) < 0 && !this._isFacetSort(m)) console.warn('global.jeiOrder: ' + type + ' node "' + path + '" has unknown sort "' + m + '"') })
			}
			if (node.modOrder) out.modOrder = this._strings(node.modOrder)
			if (node.list) {
				out.list = this._strings(node.list)
				out.list.forEach(e => { if (/^[#@\/]|[*?]/.test(this._entry(e).id)) console.warn('global.jeiOrder: ' + type + ' node "' + path + '" list entry "' + e + '" is not an exact id (put patterns in `from`)') })
			}
			if (node.nbt) {
				out.nbt = []
				;(Array.isArray(node.nbt) ? node.nbt : [node.nbt]).forEach((entry, idx) => {
					const values = {}
					let n = 0
					Object.keys(entry || {}).forEach(k => {
						const v = entry[k]
						if (v == null || k === '$id') return
						values[String(k)] = typeof v === 'boolean' || typeof v === 'number' ? v : String(v)
						n++
					})
					if (n === 0) { console.warn('global.jeiOrder: ' + type + ' node "' + path + '" nbt entry ' + idx + ' is empty'); return }
					const rule = { type: 'item', values: values }
					if (entry.$id != null) {
						const of = this._entry(String(entry.$id))
						rule.type = of.type
						rule.id = of.id
					}
					out.nbt.push(rule)
				})
			}
			if (node.follow) {
				out.follow = {}
				Object.keys(node.follow).forEach(parent => { out.follow[String(parent)] = this._strings(node.follow[parent]) })
			}
			if (node.atEnd) out.atEnd = true
			if (node.besideParent) {
				out.besideParent = true
				if (!node.nbt && !node.follow) console.warn('global.jeiOrder: ' + type + ' node "' + path + '" has `besideParent` but no `nbt` or `follow`')
			}
			if (node.from) out.from = this._strings(node.from)
			if (node.except) out.except = this._strings(node.except)
			if (node.except && !node.from) console.warn('global.jeiOrder: ' + type + ' node "' + path + '" has `except` but no `from`')
			;(out.from || []).forEach(e => { if (!this.TAG_REGISTRY[this._entry(e).type]) console.warn('global.jeiOrder: ' + type + ' node "' + path + '" has "' + e + '" in `from`, but that type has no tags (use `list`)') })
			if (node.children) out.children = this._nodes(type, node.children, prefix.concat([id]))
			return out
		})
	},

	_isFacetSort(mode) {
		const m = /^(facet|group):(.+)$/.exec(mode)
		return m !== null && (m[1] === 'facet' ? this._checking.facets : this._checking.groupings)[m[2]] !== undefined
	},

	// { key: 'string' } copy
	_plain(v) {
		const out = {}
		Object.keys(v || {}).forEach(k => { out[String(k)] = String(v[k]) })
		return out
	},

	// plain JS strings (dict values can be Java strings; undefined entries are a missing dict key)
	_strings(v) {
		const arr = v == null ? [] : (Array.isArray(v) ? v : [v])
		const out = []
		arr.forEach((s, idx) => {
			if (s == null) { console.warn('global.jeiOrder: entry ' + idx + ' is undefined (missing dict key?)'); return }
			out.push(String(s))
		})
		return out
	},
}
