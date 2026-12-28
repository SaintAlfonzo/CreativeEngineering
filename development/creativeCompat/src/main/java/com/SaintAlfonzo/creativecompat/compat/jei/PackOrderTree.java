package com.SaintAlfonzo.creativecompat.compat.jei;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The pack's JEI order without JEI: the parsed definition, where each ingredient sits, and the sort key
 * (feature_writeup/jei_ordering.md 14). {@link PackIngredientOrder} feeds it JEI's elements and the client's tags;
 * {@code tools/test_jei_order.sh} feeds it the pack's dumps.
 *
 * <p>Ingredient types that share a tree (the definition's nested {@code types} group) sort together, so a fluid or a
 * multiblock sits inside an item section. An ingredient's place is the first of:
 * <ol>
 *   <li>a node's {@code follow} entry (ids that follow another id, e.g. the copper stages);</li>
 *   <li>a node's {@code nbt} entry its tag matches (items and fluids);</li>
 *   <li>its deepest {@code creativecompat:jei/<path>} tag;</li>
 *   <li>a node's {@code list};</li>
 *   <li>its home: {@code typeHome} of its type, else {@code modHome} of its id's namespace. Home members come after
 *       everything a section places itself, by mod order, and are never a conflict.</li>
 * </ol>
 */
final class PackOrderTree {

	private static final Logger LOGGER = LogUtils.getLogger();
	static final String TAG_NAMESPACE = "creativecompat";
	static final String TAG_PREFIX = "jei/";
	/** The tree of the ingredient types that sort together. A type on its own has a tree of its own name. */
	static final String SHARED_TREE = "main";
	private static final Set<String> ENTRY_TYPES = Set.of("item", "fluid", "effect", "multiblock");
	private static final List<String> DEFAULT_SORT = List.of("mod", "creative");
	/** Path segment of home members: after every defined child (its rank) and every undefined one (its name). */
	private static final String HOME_SEGMENT = "~home";

	private PackOrderTree() {}

	/** An ingredient id with its type key: a fluid and an item can share an id. */
	record TypedId(String type, ResourceLocation id) {

		/** {@code minecraft:stone} (an item), {@code fluid:minecraft:water}, {@code multiblock:mod:multiblocks/x}; null when malformed. */
		@Nullable
		static TypedId parse(String entry) {
			int colon = entry.indexOf(':');
			String type = "item";
			String id = entry;
			if (colon > 0 && ENTRY_TYPES.contains(entry.substring(0, colon)) && entry.indexOf(':', colon + 1) > 0) {
				type = entry.substring(0, colon);
				id = entry.substring(colon + 1);
			}
			ResourceLocation rl = ResourceLocation.tryParse(id);
			return rl == null ? null : new TypedId(type, rl);
		}

		@Override
		public String toString() {
			return type.equals("item") ? id.toString() : type + ":" + id;
		}
	}

	/**
	 * One ingredient to sort. {@code mod}: the mod JEI shows for it; {@code created}: JEI's registration order;
	 * {@code fallback}: its position in JEI's own order; {@code variant}: what the sorts {@code potion} and
	 * {@code enchantment} read, null for any other stack.
	 */
	record Entry(String type, @Nullable ResourceLocation id, @Nullable CompoundTag tag, String mod, int created,
				 long fallback, Supplier<String> name, @Nullable Variant variant) {}

	/**
	 * One stack among those of an id that differ by their potion or their stored enchantment.
	 *
	 * @param sort   the sort mode it is for, {@link #POTION} or {@link #ENCHANTMENT}
	 * @param group  what keeps together: the ids of all effects or enchantments; a potion without effects by its own id
	 * @param effect the first effect of a potion; its place among the effects is the group's place
	 * @param form   Create's potion fluid is one id with three forms: 0 drink, 1 splash, 2 lingering
	 * @param level  effect or enchantment level
	 * @param length ticks of a potion
	 */
	record Variant(String sort, String group, @Nullable ResourceLocation effect, int form, int level, int length) {}

	static final String POTION = "potion";
	static final String ENCHANTMENT = "enchantment";

	/** The jei tags of one registry: calls back with each tag id and its members. */
	interface TagSource {
		void forEach(String type, BiConsumer<ResourceLocation, Collection<ResourceLocation>> action);
	}

	// ------------------------------------------------------------------------------------------------
	// Definition
	// ------------------------------------------------------------------------------------------------

	/** One node of a category tree. The root of each tree is a node with an empty path. */
	static final class Node {
		final String tree;
		final List<String> path;
		@Nullable final List<String> sort;
		@Nullable final List<String> modOrder;
		final Map<TypedId, Integer> listIndex = new LinkedHashMap<>();
		final List<NbtMatch> nbt = new ArrayList<>();
		/** Parent id -> the ids that come after it, in order. */
		final Map<TypedId, List<TypedId>> follow = new LinkedHashMap<>();
		/** This node and its children sort after every unplaced ingredient. */
		boolean atEnd;
		/** The {@code nbt} variants and {@code follow} ids sit right after their plain item or parent, not at this node. */
		boolean besideParent;
		final Map<String, Node> children = new LinkedHashMap<>();

		Node(String tree, List<String> path, @Nullable List<String> sort, @Nullable List<String> modOrder) {
			this.tree = tree;
			this.path = path;
			this.sort = sort;
			this.modOrder = modOrder;
		}

		String pathString() {
			return String.join("/", path);
		}

		int rankOf(String childId) {
			int i = 0;
			for (String id : children.keySet()) {
				if (id.equals(childId)) return i;
				i++;
			}
			return Integer.MAX_VALUE;
		}

		void forEach(Consumer<Node> action) {
			action.accept(this);
			children.values().forEach(c -> c.forEach(action));
		}
	}

	/** One {@code nbt} entry: an item or fluid stack (of {@code id} when given) whose tag holds each key with that value. */
	static final class NbtMatch {
		final String type;
		@Nullable final ResourceLocation id;
		final Map<String, JsonElement> values;

		NbtMatch(String type, @Nullable ResourceLocation id, Map<String, JsonElement> values) {
			this.type = type;
			this.id = id;
			this.values = values;
		}

		int weight() {
			return values.size() + (id != null ? 1 : 0);
		}

		boolean matches(TypedId of, CompoundTag tag) {
			if (!type.equals(of.type) || (id != null && !id.equals(of.id))) return false;
			for (Map.Entry<String, JsonElement> e : values.entrySet()) {
				if (!valueMatches(tag.get(e.getKey()), e.getValue())) return false;
			}
			return true;
		}

		/** Booleans match a numeric tag's 0 / non-0 (NBT booleans are bytes), numbers by value, strings by text. */
		static boolean valueMatches(@Nullable Tag tag, JsonElement want) {
			if (tag == null || !want.isJsonPrimitive()) return false;
			JsonPrimitive p = want.getAsJsonPrimitive();
			if (p.isBoolean()) return tag instanceof NumericTag n && (n.getAsByte() != 0) == p.getAsBoolean();
			if (p.isNumber()) return tag instanceof NumericTag n && n.getAsDouble() == p.getAsDouble();
			return tag instanceof StringTag && tag.getAsString().equals(p.getAsString());
		}
	}

	/**
	 * A property read off an id's path, e.g. the wood type or the color: the position of the value it matches. The
	 * longest match wins ({@code dark_oak} over {@code oak}), then the first in order; no match goes last.
	 */
	static final class Facet {
		private record Value(int rank, int weight, Pattern pattern) {}

		private final List<Value> values = new ArrayList<>();
		private final Map<String, Integer> cache = new HashMap<>();

		static Facet parse(JsonArray array) {
			Facet facet = new Facet();
			int rank = 0;
			for (JsonElement el : array) {
				JsonObject o = el.getAsJsonObject();
				List<String> match = strings(o.get("match"));
				if (match.isEmpty()) {
					// a bare value: the word anywhere in the path
					String word = o.get("id").getAsString();
					facet.values.add(new Value(rank, word.length(), Pattern.compile("(?:^|.*[_/])" + Pattern.quote(word) + "(?:$|[_/].*)")));
				}
				for (String glob : match) {
					String rx = Arrays.stream(glob.split("\\*", -1)).map(Pattern::quote).collect(Collectors.joining(".*"));
					facet.values.add(new Value(rank, glob.replace("*", "").length(), Pattern.compile(rx)));
				}
				rank++;
			}
			return facet;
		}

		int rankOf(ResourceLocation id) {
			return cache.computeIfAbsent(id.getPath(), path -> {
				Value best = null;
				for (Value v : values) {
					if ((best == null || v.weight > best.weight) && v.pattern.matcher(path).matches()) best = v;
				}
				return best == null ? Integer.MAX_VALUE : best.rank;
			});
		}
	}

	static final class Definition {
		static final Definition EMPTY = new Definition();

		/** Every ingredient type the definition names, in order. */
		final List<String> types = new ArrayList<>();
		/** Type key -> tree name; and the trees' own order. */
		final Map<String, String> treeOf = new HashMap<>();
		final List<String> treeOrder = new ArrayList<>();
		final List<String> modOrder = new ArrayList<>();
		/** Tree name -> root node. */
		final Map<String, Node> roots = new LinkedHashMap<>();
		/** Type key -> ids the pack leaves out of JEI on purpose (never added, so not a runtime hide). */
		final Map<String, List<ResourceLocation>> packHidden = new HashMap<>();
		/** Mod id -> path of the node its unplaced ingredients go to. */
		final Map<String, List<String>> modHome = new HashMap<>();
		/** Type key -> path, for types whose unplaced ingredients all go to one node. */
		final Map<String, List<String>> typeHome = new HashMap<>();
		final Map<String, Facet> facets = new HashMap<>();
		/** Grouping name -> player option value -> the facets to sort by, in order. */
		final Map<String, Map<String, List<String>>> groupings = new HashMap<>();

		/** Position of the type's tree; types the definition lacks come after all of them. */
		int treeRank(String type) {
			String tree = treeOf.get(type);
			return tree == null ? treeOrder.size() : treeOrder.indexOf(tree);
		}

		int typeRank(String type) {
			int i = types.indexOf(type);
			return i >= 0 ? i : types.size();
		}

		int modRank(@Nullable List<String> own, String mod) {
			int at = (own != null ? own : modOrder).indexOf(mod);
			return at >= 0 ? at : Integer.MAX_VALUE;
		}

		@Nullable
		Node root(String type) {
			String tree = treeOf.get(type);
			return tree == null ? null : roots.get(tree);
		}

		int nodeCount() {
			int[] n = {0};
			roots.values().forEach(r -> r.forEach(x -> n[0]++));
			return n[0] - roots.size();
		}

		static Definition parse(String json) {
			JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
			Definition def = new Definition();
			if (obj.has("types")) {
				for (JsonElement el : obj.getAsJsonArray("types")) {
					String tree = el.isJsonArray() ? SHARED_TREE : el.getAsString();
					def.treeOrder.add(tree);
					for (String type : el.isJsonArray() ? strings(el) : List.of(tree)) {
						def.types.add(type);
						def.treeOf.put(type, tree);
					}
				}
			}
			def.modOrder.addAll(strings(obj.get("modOrder")));
			for (Map.Entry<String, JsonElement> tree : members(obj, "trees")) {
				Node root = new Node(tree.getKey(), List.of(), null, null);
				addChildren(root, tree.getValue().getAsJsonArray());
				def.roots.put(tree.getKey(), root);
			}
			for (Map.Entry<String, JsonElement> e : members(obj, "packHidden")) {
				def.packHidden.put(e.getKey(), strings(e.getValue()).stream().map(ResourceLocation::new).toList());
			}
			for (Map.Entry<String, JsonElement> e : members(obj, "modHome")) def.modHome.put(e.getKey(), path(e.getValue()));
			for (Map.Entry<String, JsonElement> e : members(obj, "typeHome")) def.typeHome.put(e.getKey(), path(e.getValue()));
			for (Map.Entry<String, JsonElement> e : members(obj, "facets")) def.facets.put(e.getKey(), Facet.parse(e.getValue().getAsJsonArray()));
			for (Map.Entry<String, JsonElement> e : members(obj, "groupings")) {
				Map<String, List<String>> byOption = new LinkedHashMap<>();
				e.getValue().getAsJsonObject().entrySet().forEach(o -> byOption.put(o.getKey(), strings(o.getValue())));
				def.groupings.put(e.getKey(), byOption);
			}
			return def;
		}

		private static void addChildren(Node parent, JsonArray children) {
			for (JsonElement el : children) {
				JsonObject o = el.getAsJsonObject();
				String id = o.get("id").getAsString();
				List<String> path = new ArrayList<>(parent.path);
				path.add(id);
				List<String> sort = o.has("sort") ? strings(o.get("sort")) : null;
				if (sort != null) sort = sort.stream().map(s -> s.equals("alphabetical") ? "name" : s).toList();
				Node node = new Node(parent.tree, List.copyOf(path), sort, o.has("modOrder") ? strings(o.get("modOrder")) : null);
				for (String entry : strings(o.get("list"))) {
					TypedId typed = TypedId.parse(entry);
					if (typed != null) node.listIndex.putIfAbsent(typed, node.listIndex.size());
				}
				node.atEnd = o.has("atEnd") && o.get("atEnd").getAsBoolean();
				node.besideParent = o.has("besideParent") && o.get("besideParent").getAsBoolean();
				if (o.has("nbt")) {
					for (JsonElement entry : o.getAsJsonArray("nbt")) {
						JsonObject e = entry.getAsJsonObject();
						Map<String, JsonElement> values = new LinkedHashMap<>();
						members(e, "values").forEach(kv -> values.put(kv.getKey(), kv.getValue()));
						if (values.isEmpty()) continue;
						ResourceLocation of = e.has("id") ? ResourceLocation.tryParse(e.get("id").getAsString()) : null;
						node.nbt.add(new NbtMatch(e.has("type") ? e.get("type").getAsString() : "item", of, values));
					}
				}
				for (Map.Entry<String, JsonElement> e : members(o, "follow")) {
					TypedId followed = TypedId.parse(e.getKey());
					if (followed == null) continue;
					List<TypedId> ids = new ArrayList<>();
					for (String child : strings(e.getValue())) {
						TypedId typed = TypedId.parse(child);
						if (typed != null && !typed.equals(followed)) ids.add(typed);
					}
					node.follow.put(followed, ids);
				}
				if (parent.children.putIfAbsent(id, node) != null) {
					LOGGER.warn("[jei order] duplicate node {}/{}, the first one is kept", parent.tree, node.pathString());
					continue;
				}
				if (o.has("children")) addChildren(node, o.getAsJsonArray("children"));
			}
		}
	}

	private static Set<Map.Entry<String, JsonElement>> members(JsonObject o, String key) {
		return o.has(key) ? o.getAsJsonObject(key).entrySet() : Set.of();
	}

	private static List<String> path(JsonElement el) {
		return List.of(el.getAsString().split("/"));
	}

	private static List<String> strings(@Nullable JsonElement el) {
		if (el == null || !el.isJsonArray()) return List.of();
		List<String> out = new ArrayList<>();
		el.getAsJsonArray().forEach(e -> out.add(e.getAsString()));
		return out;
	}

	// ------------------------------------------------------------------------------------------------
	// Placement
	// ------------------------------------------------------------------------------------------------

	/** Where one ingredient id sits: its path (with ranks for sorting) and the defined node at it, if any. */
	static final class Placement {
		final List<String> segs;
		final int[] ranks;
		final String[] names;
		@Nullable final Node node;
		final String source; // "tag", "list", "nbt", "follow" or "home"
		/** A node on the path has {@code atEnd}. */
		final boolean atEnd;

		Placement(List<String> segs, int[] ranks, String[] names, @Nullable Node node, String source, boolean atEnd) {
			this.segs = segs;
			this.ranks = ranks;
			this.names = names;
			this.node = node;
			this.source = source;
			this.atEnd = atEnd;
		}

		boolean isHome() {
			return source.equals("home");
		}

		String pathString() {
			return String.join("/", segs);
		}

		boolean isUnder(Placement other) {
			return segs.size() >= other.segs.size() && segs.subList(0, other.segs.size()).equals(other.segs);
		}
	}

	/** One {@code nbt} entry with its node's place; {@code index}: its position in the node. */
	record NbtRule(NbtMatch match, int index, boolean besideParent, Placement placement) {}

	/** One id of a {@code follow} map; {@code index}: its position after the parent, from 0. */
	record Follow(TypedId parent, int index, boolean besideParent, Placement placement) {}

	/** All placements of one JEI start, plus what the report lists as problems. */
	static final class Placements {
		private final Definition def;
		private final Map<TypedId, Placement> byId = new HashMap<>();
		private final Map<TypedId, Follow> follow = new HashMap<>();
		private final List<NbtRule> nbtRules = new ArrayList<>();
		private final Map<String, Placement> homes = new HashMap<>(); // "type path" -> placement
		final List<String[]> conflicts = new ArrayList<>();       // type, id, kept path, other path
		final Set<String> undefinedPaths = new LinkedHashSet<>(); // "tree:path" of tags and homes the definition lacks

		private Placements(Definition def) {
			this.def = def;
		}

		static Placements build(Definition def, TagSource tags) {
			Placements p = new Placements(def);
			for (String type : def.types) tags.forEach(type, (tag, ids) -> p.addTag(type, tag, ids));
			def.roots.values().forEach(root -> root.forEach(node -> {
				for (int i = 0; i < node.nbt.size(); i++) {
					NbtMatch match = node.nbt.get(i);
					p.nbtRules.add(new NbtRule(match, i, node.besideParent, p.placementFor(root, node.path, "nbt")));
				}
				node.follow.forEach((parent, ids) -> {
					for (int i = 0; i < ids.size(); i++) {
						p.follow.putIfAbsent(ids.get(i), new Follow(parent, i, node.besideParent, p.placementFor(root, node.path, "follow")));
					}
				});
				// list entries place the ids no jei tag placed (multiblocks always come this way)
				for (TypedId id : node.listIndex.keySet()) {
					Placement existing = p.byId.get(id);
					if (existing == null) {
						p.byId.put(id, p.placementFor(root, node.path, "list"));
					} else if (!existing.segs.equals(node.path)) {
						p.conflicts.add(new String[]{id.type, id.id.toString(), existing.pathString(), node.pathString() + " (list)"});
					}
				}
			}));
			// no chains: a parent that itself follows another id is dropped
			Set<TypedId> followers = Set.copyOf(p.follow.keySet());
			p.follow.values().removeIf(f -> followers.contains(f.parent));
			return p;
		}

		private void addTag(String type, ResourceLocation tag, Collection<ResourceLocation> ids) {
			if (!tag.getNamespace().equals(TAG_NAMESPACE) || !tag.getPath().startsWith(TAG_PREFIX)) return;
			Placement placement = placementFor(def.root(type), List.of(tag.getPath().substring(TAG_PREFIX.length()).split("/")), "tag");
			for (ResourceLocation rl : ids) {
				TypedId id = new TypedId(type, rl);
				Placement existing = byId.get(id);
				if (existing == null || placement.isUnder(existing)) {
					byId.put(id, placement); // deeper tag on the same branch wins
				} else if (!existing.isUnder(placement)) {
					// different branches: keep the one that sorts first, report both
					boolean newFirst = comparePaths(placement.ranks, placement.names, existing.ranks, existing.names) < 0;
					Placement kept = newFirst ? placement : existing;
					Placement other = newFirst ? existing : placement;
					byId.put(id, kept);
					conflicts.add(new String[]{type, rl.toString(), kept.pathString(), other.pathString()});
				}
			}
		}

		/** The place of an id without NBT: follow, tag, list, then home. Null: unplaced. */
		@Nullable
		Placement placeOf(TypedId id) {
			Follow f = follow.get(id);
			if (f != null && !f.besideParent) return f.placement;
			return ownPlace(id);
		}

		@Nullable
		private Placement ownPlace(TypedId id) {
			Placement placement = byId.get(id);
			return placement != null ? placement : home(id);
		}

		@Nullable
		private Placement home(TypedId id) {
			Node root = def.root(id.type);
			List<String> path = def.typeHome.getOrDefault(id.type, def.modHome.get(id.id.getNamespace()));
			if (root == null || path == null) return null;
			return homes.computeIfAbsent(root.tree + " " + String.join("/", path), k -> {
				Placement at = placementFor(root, path, "home");
				int n = path.size();
				int[] ranks = Arrays.copyOf(at.ranks, n + 1);
				String[] names = Arrays.copyOf(at.names, n + 1);
				ranks[n] = Integer.MAX_VALUE;
				names[n] = HOME_SEGMENT;
				return new Placement(path, ranks, names, at.node, "home", at.atEnd);
			});
		}

		/** The entry with the most keys that this stack's tag holds (first on a tie), or null. */
		@Nullable
		private NbtRule nbtRuleFor(TypedId id, CompoundTag tag) {
			NbtRule best = null;
			for (NbtRule rule : nbtRules) {
				if ((best == null || rule.match.weight() > best.match.weight()) && rule.match.matches(id, tag)) best = rule;
			}
			return best;
		}

		private Placement placementFor(@Nullable Node root, List<String> segs, String source) {
			int[] ranks = new int[segs.size()];
			String[] names = new String[segs.size()];
			Node node = root;
			boolean atEnd = false;
			for (int i = 0; i < segs.size(); i++) {
				names[i] = segs.get(i);
				if (node != null) {
					ranks[i] = node.rankOf(segs.get(i));
					node = node.children.get(segs.get(i));
					if (node != null && node.atEnd) atEnd = true;
				} else {
					ranks[i] = Integer.MAX_VALUE;
				}
			}
			if (node == null) undefinedPaths.add((root == null ? "?" : root.tree) + ":" + String.join("/", segs));
			return new Placement(segs, ranks, names, node, source, atEnd);
		}
	}

	private static int comparePaths(int[] ranks, String[] names, int[] otherRanks, String[] otherNames) {
		int len = Math.min(ranks.length, otherRanks.length);
		for (int i = 0; i < len; i++) {
			int c = Integer.compare(ranks[i], otherRanks[i]);
			if (c != 0) return c;
			c = names[i].compareTo(otherNames[i]);
			if (c != 0) return c;
		}
		return Integer.compare(ranks.length, otherRanks.length); // a node's own members before its children's
	}

	// ------------------------------------------------------------------------------------------------
	// Sort key
	// ------------------------------------------------------------------------------------------------

	/**
	 * {@code ranks} null: unplaced, after the placed ones of its tree. {@code variant}: 0 for an ingredient in its own
	 * place, 1 and up for one that sits beside its parent and carries the parent's other fields; {@code own}: the
	 * element's own fallback, the last tie break between such elements.
	 */
	record Key(int treeRank, boolean atEnd, @Nullable int[] ranks, @Nullable String[] names, Object[] leaf, long fallback,
			   int variant, long own) implements Comparable<Key> {

		private Key beside(int variant, long own) {
			return new Key(treeRank, atEnd, ranks, names, leaf, fallback, variant, own);
		}

		private int compareEnd(Key o) {
			int c = Long.compare(fallback, o.fallback);
			if (c == 0) c = Integer.compare(variant, o.variant);
			return c != 0 ? c : Long.compare(own, o.own);
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public int compareTo(Key o) {
			int c = Integer.compare(treeRank, o.treeRank);
			if (c != 0) return c;
			c = Boolean.compare(atEnd, o.atEnd); // atEnd nodes after the unplaced
			if (c != 0) return c;
			if (ranks == null || o.ranks == null) {
				if (ranks != o.ranks) return ranks == null ? 1 : -1; // placed first
				return compareEnd(o);
			}
			c = comparePaths(ranks, names, o.ranks, o.names);
			if (c != 0) return c;
			int leafLen = Math.min(leaf.length, o.leaf.length);
			for (int i = 0; i < leafLen; i++) {
				// a node mixing nbt or follow entries with id members: different leaf shapes, kept apart by class
				c = leaf[i].getClass() == o.leaf[i].getClass() ? ((Comparable) leaf[i]).compareTo(o.leaf[i])
						: leaf[i].getClass().getName().compareTo(o.leaf[i].getClass().getName());
				if (c != 0) return c;
			}
			return compareEnd(o);
		}
	}

	/** Makes the keys of one sort. Add every element through {@link #add} before the first key. */
	static final class Sorter {
		private final Definition def;
		private final Placements placed;
		/** Grouping name -> the player's choice ({@code wood} -> {@code form}). */
		private final Map<String, String> options;
		private final Map<TypedId, Entry> plain = new HashMap<>();
		private final Map<TypedId, Key> plainKeys = new HashMap<>();
		private final Map<List<String>, List<String>> chains = new HashMap<>();
		/** Variant sort and group -> the registration order of its first stack. */
		private final Map<String, Integer> groupCreated = new HashMap<>();

		Sorter(Definition def, Placements placed, Map<String, String> options) {
			this.def = def;
			this.placed = placed;
			this.options = options;
		}

		void add(Entry e) {
			if (e.id != null && e.tag == null) plain.putIfAbsent(new TypedId(e.type, e.id), e);
			if (e.variant != null) groupCreated.merge(e.variant.sort + " " + e.variant.group, e.created, Math::min);
		}

		Key keyOf(Entry e) {
			if (e.id == null) return unplaced(e);
			TypedId id = new TypedId(e.type, e.id);
			Follow f = placed.follow.get(id);
			if (f != null) {
				Key parent = plainKey(f.parent);
				if (parent != null && f.besideParent) return parent.beside(f.index + 1, e.fallback);
				if (!f.besideParent) return at(f.placement, e, new Object[]{parent != null ? parent : idKey(e, id), f.index});
			}
			if (e.tag != null) {
				NbtRule rule = placed.nbtRuleFor(id, e.tag);
				if (rule != null) {
					Key base = plainKey(id);
					if (base == null) base = idKey(e, id);
					if (rule.besideParent) return base.beside(rule.index + 1, e.fallback);
					return at(rule.placement, e, new Object[]{base, rule.index});
				}
			}
			return idKey(e, id);
		}

		/** The key of the NBT-less element of an id, from its own place (its follow entry not counted); null when JEI lacks it. */
		@Nullable
		private Key plainKey(TypedId id) {
			Entry e = plain.get(id);
			return e == null ? null : plainKeys.computeIfAbsent(id, k -> idKey(e, k));
		}

		private Key unplaced(Entry e) {
			return new Key(def.treeRank(e.type), false, null, null, new Object[0], e.fallback, 0, e.fallback);
		}

		private Key at(Placement p, Entry e, Object[] leaf) {
			return new Key(def.treeRank(e.type), p.atEnd, p.ranks, p.names, leaf, e.fallback, 0, e.fallback);
		}

		/** The key from the id; NBT variants share it, except under the sorts {@code potion} and {@code enchantment}. */
		private Key idKey(Entry e, TypedId id) {
			Placement placement = placed.ownPlace(id);
			if (placement == null) return unplaced(e);
			if (placement.isHome()) {
				String mod = e.id.getNamespace();
				return at(placement, e, new Object[]{def.modRank(null, mod), mod, def.typeRank(e.type)});
			}
			Node node = placement.node;
			List<Object> leaf = new ArrayList<>();
			for (String mode : chain(node != null && node.sort != null ? node.sort : DEFAULT_SORT)) {
				switch (mode) {
					case "list" -> leaf.add(node != null ? node.listIndex.getOrDefault(id, Integer.MAX_VALUE) : Integer.MAX_VALUE);
					case "mod" -> {
						leaf.add(def.modRank(node != null ? node.modOrder : null, e.mod));
						leaf.add(e.mod);
					}
					case "name" -> leaf.add(e.name.get().toLowerCase(Locale.ROOT));
					case "creative" -> leaf.add(e.created);
					case POTION, ENCHANTMENT -> addVariant(leaf, mode, e, node != null ? node.listIndex.getOrDefault(id, Integer.MAX_VALUE) : 0);
					default -> {
						Facet facet = mode.startsWith("facet:") ? def.facets.get(mode.substring(6)) : null;
						if (facet != null) leaf.add(facet.rankOf(e.id));
					}
				}
			}
			return at(placement, e, leaf.toArray());
		}

		/**
		 * Potions: per effect, in the order the effects themselves have, the forms in the node's {@code list} order, each
		 * by level and length. Potions without effects come first, then those of effects JEI lacks. Enchantments: each
		 * from its lowest level up, in the order JEI met them. Stacks with neither go last.
		 */
		private void addVariant(List<Object> leaf, String mode, Entry e, int listed) {
			Variant v = e.variant != null && e.variant.sort.equals(mode) ? e.variant : null;
			if (v == null) {
				leaf.add(3);
				return;
			}
			Key effect = v.effect == null ? null : plainKey(new TypedId("effect", v.effect));
			leaf.add(v.effect == null ? 0 : effect != null ? 1 : 2);
			leaf.add(effect != null ? effect : groupCreated.getOrDefault(mode + " " + v.group, e.created));
			leaf.add(v.group);
			leaf.add(listed);
			leaf.add(v.form);
			leaf.add(v.level);
			leaf.add(v.length);
		}

		/** A sort chain with each {@code group:<name>} replaced by the facets of the player's choice (else the first one). */
		private List<String> chain(List<String> sort) {
			return chains.computeIfAbsent(sort, s -> {
				List<String> out = new ArrayList<>();
				for (String mode : s) {
					Map<String, List<String>> byOption = mode.startsWith("group:") ? def.groupings.get(mode.substring(6)) : null;
					if (byOption == null || byOption.isEmpty()) {
						out.add(mode);
						continue;
					}
					List<String> facets = byOption.get(options.get(mode.substring(6)));
					if (facets == null) facets = byOption.values().iterator().next();
					facets.forEach(facet -> out.add("facet:" + facet));
				}
				return out;
			});
		}
	}
}
