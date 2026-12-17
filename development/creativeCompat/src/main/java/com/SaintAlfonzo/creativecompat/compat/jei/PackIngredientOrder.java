package com.SaintAlfonzo.creativecompat.compat.jei;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecompat.mixin.JeiIngredientFilterAccessor;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.gui.ingredients.IListElement;
import mezz.jei.gui.ingredients.IngredientFilter;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The pack's own order for JEI's ingredient list (feature_writeup/jei_ordering.md). JEI 11.8.1 sorts its list
 * once, writes each element's position into {@code IListElement.setSortedIndex}, and from then on orders the list
 * (and every search result) by that index. This class rewrites those indices from the pack order, so JEI's own
 * comparator carries it everywhere; nothing else in JEI changes.
 *
 * <p>Inputs:
 * <ul>
 *   <li>the ordering definition, {@code global.jeiOrder} from kubejs/startup_scripts/jei/order.js, handed over as
 *       JSON by kubejs/assets/creativecompat/kubejs/jei_order.js through {@link #define};</li>
 *   <li>the {@code creativecompat:jei/<path>} item, fluid and mob_effect tags (made from the same definition
 *       by kubejs/server_scripts/tags/jei_order_tags.js), read from the client's synced registries. An
 *       ingredient's deepest jei tag is its place; a node's {@code list} places ids that carry no jei tag (that is
 *       how multiblocks, which have no registry, get placed).</li>
 * </ul>
 *
 * <p>Order: ingredient type (definition {@code types}), then placed before unplaced, then the path (defined nodes in
 * definition order, undefined path segments after them by name; a node's own members before its children's), then
 * the leaf's sort chain ({@code list}, {@code mod}, {@code name}, {@code creative}), then JEI's own order. Unplaced
 * ingredients keep JEI's own order (its {@code IngredientSortStages}), after every placed one of their type. A node
 * with {@code atEnd: true} (and everything under it) goes after the unplaced ones instead, at the end of the list.
 *
 * <p>NBT variants follow their item, except where a node's {@code nbt} entries name them: an item stack whose tag
 * holds every key and value of an entry sits at that node (the entry with the most keys wins; on a tie the first in
 * definition order). Inside the node: by the plain item's own place in the pack order, then the entry's position.
 * With {@code besideParent: true} on the node the variants sit right after their plain item instead, in entry order,
 * wherever that item is: they take its whole key and differ only in {@link Key#variant}. The definition's {@code follow}
 * map does the same for items with ids of their own (parent id -> ids after it). Creative Oxidation's staged copper
 * items and every copper family use these (jei_ordering.md 12.7).
 *
 * <p>Sorted (by {@code mixin.JeiStarterMixin} / {@code JeiIngredientFilterMixin}) when JEI has finished starting,
 * which is after KubeJS's runtime adds and hides, and again when a mod adds ingredients later; JEI's own sort runs
 * first in both cases and stays as the fallback order. Off: {@code CommonConfig [jei] packOrder}.
 */
public final class PackIngredientOrder {

	private static final Logger LOGGER = LogUtils.getLogger();
	public static final String TAG_NAMESPACE = CreativeCompat.MOD_ID;
	public static final String TAG_PREFIX = "jei/";
	private static final List<String> DEFAULT_SORT = List.of("mod", "creative");
	private static final Object[] NO_LEAF = new Object[0];

	@Nullable private static String definitionJson;
	private static Definition definition = Definition.EMPTY;

	@Nullable private static IngredientFilter filter;
	/** JEI's own position of each element before the pack sort (the fallback order). */
	private static final Map<IListElement<?>, Integer> jeiIndex = new IdentityHashMap<>();
	private static final Map<IListElement<?>, Key> keys = new IdentityHashMap<>();
	/** Item -> its NBT-less element, for placing NBT variants by their plain item (only while sorting). */
	private static final Map<net.minecraft.world.item.Item, IListElement<?>> plainItems = new IdentityHashMap<>();
	@Nullable private static Placements placements;
	private static boolean starting;
	/** The filter was built during the current start (JEI bails out early when there is no level). */
	private static boolean filterFromThisStart;

	private PackIngredientOrder() {}

	// ------------------------------------------------------------------------------------------------
	// Entry points (KubeJS client script, mixins)
	// ------------------------------------------------------------------------------------------------

	/**
	 * Called by kubejs/assets/creativecompat/kubejs/jei_order.js with {@code JSON.stringify(global.jeiOrder.definition())}.
	 * Re-sorts right away when JEI is already running (client script reload).
	 */
	public static synchronized void define(String json) {
		try {
			definition = Definition.parse(json);
			definitionJson = json;
			LOGGER.info("[jei order] definition: {} types, {} nodes", definition.types.size(), definition.nodeCount());
		} catch (RuntimeException e) {
			LOGGER.error("[jei order] bad definition from kubejs, using an empty one", e);
			definition = Definition.EMPTY;
			definitionJson = null;
		}
		invalidate();
		if (filter != null && !starting) resort(filter);
	}

	public static synchronized void onJeiStarting() {
		starting = true;
		filterFromThisStart = false;
		JeiIngredientChanges.clear();
		invalidate();
	}

	public static synchronized void onFilterCreated(IngredientFilter created) {
		filter = created;
		filterFromThisStart = true;
		jeiIndex.clear();
		keys.clear();
		for (IListElement<?> element : allElements(created)) {
			jeiIndex.put(element, element.getSortedIndex());
		}
	}

	public static synchronized void onJeiStarted() {
		starting = false;
		if (filter == null || !filterFromThisStart) return;
		resort(filter);
		if (com.SaintAlfonzo.creativecompat.CompatConfig.JEI.orderReport.get()) {
			try {
				PackOrderReport.write(filter, accessor(filter).creativecommon$getIngredientManager());
			} catch (RuntimeException e) {
				LOGGER.error("[jei order] report failed", e);
			}
		}
	}

	/** JEI stopped (logout, or a restart on /reload): drop the old list. */
	public static synchronized void onJeiStopped() {
		filter = null;
		jeiIndex.clear();
		invalidate();
	}

	public static synchronized void onIngredientsAdded(IngredientFilter changed) {
		if (!starting && changed == filter) resort(changed);
	}

	// ------------------------------------------------------------------------------------------------
	// Sorting
	// ------------------------------------------------------------------------------------------------

	private static void invalidate() {
		placements = null;
		keys.clear();
	}

	private static void resort(IngredientFilter target) {
		if (!com.SaintAlfonzo.creativecompat.CompatConfig.JEI.packOrder.get()) return;
		long start = System.nanoTime();
		try {
			IIngredientManager manager = accessor(target).creativecommon$getIngredientManager();
			Placements placed = placements();
			List<IListElement<?>> elements = new ArrayList<>(allElements(target));
			plainItems.clear();
			if (!placed.nbtRules.isEmpty() || !definition.follow.isEmpty()) {
				for (IListElement<?> element : elements) {
					if (element.getTypedIngredient().getIngredient() instanceof ItemStack stack && !stack.hasTag()) {
						plainItems.putIfAbsent(stack.getItem(), element);
					}
				}
			}
			for (IListElement<?> element : elements) {
				keys.computeIfAbsent(element, e -> keyOf(e, manager, placed));
			}
			elements.sort((a, b) -> keys.get(a).compareTo(keys.get(b)));
			for (int i = 0; i < elements.size(); i++) {
				elements.get(i).setSortedIndex(i);
			}
			target.invalidateCache();
			accessor(target).creativecommon$notifyListenersOfChange();
			LOGGER.info("[jei order] sorted {} ingredients in {} ms", elements.size(), (System.nanoTime() - start) / 1_000_000);
		} catch (RuntimeException e) {
			LOGGER.error("[jei order] sort failed, JEI keeps its own order", e);
		}
	}

	static Collection<IListElement<?>> allElements(IngredientFilter target) {
		return accessor(target).creativecommon$getElementSearch().getAllIngredients();
	}

	static JeiIngredientFilterAccessor accessor(IngredientFilter target) {
		return (JeiIngredientFilterAccessor) (Object) target;
	}

	static synchronized Placements placements() {
		if (placements == null) placements = Placements.build(definition);
		return placements;
	}

	static Definition definition() {
		return definition;
	}

	static boolean hasDefinition() {
		return definitionJson != null;
	}

	private static <V> Key keyOf(IListElement<V> element, IIngredientManager manager, Placements placed) {
		ITypedIngredient<V> typed = element.getTypedIngredient();
		IIngredientType<V> type = typed.getType();
		V ingredient = typed.getIngredient();
		IIngredientHelper<V> helper = manager.getIngredientHelper(type);
		String typeKey = typeKey(type);
		int typeRank = definition.typeRank(typeKey);
		Integer jei = jeiIndex.get(element);
		long fallback = jei != null ? jei : (long) Integer.MAX_VALUE + element.getCreatedIndex();

		ResourceLocation id = safeId(helper, ingredient);
		Follow follow = ingredient instanceof ItemStack && id != null ? definition.follow.get(id) : null;
		if (follow != null) {
			IListElement<?> parent = plainItems.get(Registry.ITEM.get(follow.parent));
			if (parent != null && parent != element) return baseKey(parent, manager, placed).beside(follow.variant, fallback);
		}
		if (ingredient instanceof ItemStack stack && stack.getTag() != null && !placed.nbtRules.isEmpty()) {
			NbtRule rule = placed.nbtRuleFor(stack.getTag());
			if (rule != null) {
				IListElement<?> plain = plainItems.get(stack.getItem());
				Key base = plain != null && plain != element ? baseKey(plain, manager, placed)
						: idKey(element, typeRank, fallback, helper, ingredient, id, placed, typeKey);
				if (rule.besideParent) return base.beside(rule.index + 1, fallback);
				return new Key(typeRank, rule.placement.atEnd, rule.placement.ranks, rule.placement.names, new Object[]{base, rule.index}, fallback);
			}
		}
		return idKey(element, typeRank, fallback, helper, ingredient, id, placed, typeKey);
	}

	/** The key of a plain (NBT-less) item another one is placed by. No recursion: no tag, no rule; a parent follows nobody. */
	private static Key baseKey(IListElement<?> plain, IIngredientManager manager, Placements placed) {
		Key base = keys.get(plain);
		if (base == null) {
			base = keyOf(plain, manager, placed);
			keys.put(plain, base);
		}
		return base;
	}

	/** The key from the ingredient's id alone (jei tags, then lists); NBT variants share it. */
	private static <V> Key idKey(IListElement<V> element, int typeRank, long fallback, IIngredientHelper<V> helper,
								 V ingredient, @Nullable ResourceLocation id, Placements placed, String typeKey) {
		Placement placement = id == null ? null : placed.get(typeKey, id);
		if (placement == null) return new Key(typeRank, false, null, null, NO_LEAF, fallback);

		Node node = placement.node;
		List<String> sort = node != null && node.sort != null ? node.sort : DEFAULT_SORT;
		Object[] leaf = new Object[sort.size() * 2];
		int n = 0;
		for (String mode : sort) {
			switch (mode) {
				case "list" -> {
					Integer at = node != null ? node.listIndex.get(id) : null;
					leaf[n++] = at != null ? at : Integer.MAX_VALUE;
				}
				case "mod" -> {
					String mod = safeModId(helper, ingredient, id);
					List<String> modOrder = node != null && node.modOrder != null ? node.modOrder : definition.modOrder;
					int at = modOrder.indexOf(mod);
					leaf[n++] = at >= 0 ? at : Integer.MAX_VALUE;
					leaf[n++] = mod;
				}
				case "name" -> leaf[n++] = safeName(helper, ingredient);
				case "creative" -> leaf[n++] = element.getCreatedIndex();
				default -> { }
			}
		}
		return new Key(typeRank, placement.atEnd, placement.ranks, placement.names, Arrays.copyOf(leaf, n), fallback);
	}

	// ------------------------------------------------------------------------------------------------
	// Ingredient identity
	// ------------------------------------------------------------------------------------------------

	/** "item", "fluid", "effect", "multiblock", or the ingredient class's simple name for any other type. */
	public static String typeKey(IIngredientType<?> type) {
		if (type == VanillaTypes.ITEM_STACK) return "item";
		if (type == ForgeTypes.FLUID_STACK) return "fluid";
		Class<?> cls = type.getIngredientClass();
		if (MobEffectInstance.class.isAssignableFrom(cls)) return "effect";
		// Just Enough Immersive Multiblocks: IE's MultiblockHandler.IMultiblock (no compile-time IE dependency)
		if (cls.getName().endsWith("MultiblockHandler$IMultiblock")) return "multiblock";
		return cls.getSimpleName().toLowerCase(Locale.ROOT);
	}

	@Nullable
	public static <V> ResourceLocation safeId(IIngredientHelper<V> helper, V ingredient) {
		try {
			return helper.getResourceLocation(ingredient);
		} catch (RuntimeException | LinkageError e) {
			return null;
		}
	}

	static <V> String safeModId(IIngredientHelper<V> helper, V ingredient, ResourceLocation id) {
		try {
			return helper.getDisplayModId(ingredient);
		} catch (RuntimeException | LinkageError e) {
			return id.getNamespace();
		}
	}

	static <V> String safeName(IIngredientHelper<V> helper, V ingredient) {
		try {
			return helper.getDisplayName(ingredient).toLowerCase(Locale.ROOT);
		} catch (RuntimeException | LinkageError e) {
			return "";
		}
	}

	// ------------------------------------------------------------------------------------------------
	// Sort key
	// ------------------------------------------------------------------------------------------------

	/**
	 * {@code variant}: 0 for an item in its own place, 1 and up for one that sits beside its parent and carries the
	 * parent's other fields; {@code own}: the element's own fallback, the last tie break between such elements.
	 */
	private record Key(int typeRank, boolean atEnd, @Nullable int[] ranks, @Nullable String[] names, Object[] leaf, long fallback,
					   int variant, long own) implements Comparable<Key> {

		Key(int typeRank, boolean atEnd, @Nullable int[] ranks, @Nullable String[] names, Object[] leaf, long fallback) {
			this(typeRank, atEnd, ranks, names, leaf, fallback, 0, fallback);
		}

		Key beside(int variant, long own) {
			return new Key(typeRank, atEnd, ranks, names, leaf, fallback, variant, own);
		}

		private int compareEnd(Key o) {
			int c = Long.compare(fallback, o.fallback);
			if (c == 0) c = Integer.compare(variant, o.variant);
			return c != 0 ? c : Long.compare(own, o.own);
		}

		@Override
		@SuppressWarnings({"unchecked", "rawtypes"})
		public int compareTo(Key o) {
			int c = Integer.compare(typeRank, o.typeRank);
			if (c != 0) return c;
			c = Boolean.compare(atEnd, o.atEnd); // atEnd nodes after the unplaced
			if (c != 0) return c;
			if (ranks == null || o.ranks == null) {
				if (ranks != o.ranks) return ranks == null ? 1 : -1; // placed first
				return compareEnd(o);
			}
			int len = Math.min(ranks.length, o.ranks.length);
			for (int i = 0; i < len; i++) {
				c = Integer.compare(ranks[i], o.ranks[i]);
				if (c != 0) return c;
				c = names[i].compareTo(o.names[i]);
				if (c != 0) return c;
			}
			c = Integer.compare(ranks.length, o.ranks.length); // a node's own members before its children's
			if (c != 0) return c;
			int leafLen = Math.min(leaf.length, o.leaf.length);
			for (int i = 0; i < leafLen; i++) {
				// a node mixing nbt entries with id members: different leaf shapes, kept apart by class
				c = leaf[i].getClass() == o.leaf[i].getClass() ? ((Comparable) leaf[i]).compareTo(o.leaf[i])
						: leaf[i].getClass().getName().compareTo(o.leaf[i].getClass().getName());
				if (c != 0) return c;
			}
			return compareEnd(o);
		}
	}

	// ------------------------------------------------------------------------------------------------
	// Definition
	// ------------------------------------------------------------------------------------------------

	/** One node of a type's category tree. The root of each type is a node with an empty path. */
	static final class Node {
		final String type;
		final List<String> path;
		@Nullable final List<String> sort;
		@Nullable final List<String> modOrder;
		final Map<ResourceLocation, Integer> listIndex = new LinkedHashMap<>();
		/** {@code nbt} entries: key -> wanted value (JSON string, number or boolean), in definition order. */
		final List<Map<String, JsonElement>> nbt = new ArrayList<>();
		/** {@code atEnd}: this node and its children sort after every unplaced ingredient of the type. */
		boolean atEnd;
		/** {@code besideParent}: the {@code nbt} variants sit right after their plain item, not at this node. */
		boolean besideParent;
		final Map<String, Node> children = new LinkedHashMap<>();

		Node(String type, List<String> path, @Nullable List<String> sort, @Nullable List<String> modOrder) {
			this.type = type;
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

	static final class Definition {
		static final Definition EMPTY = new Definition(List.of(), List.of(), Map.of(), Map.of(), Map.of());

		final List<String> types;
		final List<String> modOrder;
		/** type key -> root node. */
		final Map<String, Node> roots;
		/** type key -> ids the pack leaves out of JEI on purpose (never added, so not a runtime hide). */
		final Map<String, List<ResourceLocation>> packHidden;
		/** Item id -> the item it sits beside. A parent that itself follows another item is dropped (no chains). */
		final Map<ResourceLocation, Follow> follow;

		Definition(List<String> types, List<String> modOrder, Map<String, Node> roots,
				   Map<String, List<ResourceLocation>> packHidden, Map<ResourceLocation, Follow> follow) {
			this.types = types;
			this.modOrder = modOrder;
			this.roots = roots;
			this.packHidden = packHidden;
			this.follow = follow;
		}

		int typeRank(String typeKey) {
			int i = types.indexOf(typeKey);
			return i >= 0 ? i : types.size();
		}

		int nodeCount() {
			int[] n = {0};
			roots.values().forEach(r -> r.forEach(x -> n[0]++));
			return n[0] - roots.size();
		}

		static Definition parse(String json) {
			JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
			List<String> types = strings(obj.get("types"));
			List<String> modOrder = strings(obj.get("modOrder"));
			Map<String, Node> roots = new LinkedHashMap<>();
			JsonObject trees = obj.has("trees") ? obj.getAsJsonObject("trees") : new JsonObject();
			for (Map.Entry<String, JsonElement> tree : trees.entrySet()) {
				Node root = new Node(tree.getKey(), List.of(), null, null);
				addChildren(root, tree.getValue().getAsJsonArray());
				roots.put(tree.getKey(), root);
			}
			Map<String, List<ResourceLocation>> packHidden = new HashMap<>();
			if (obj.has("packHidden")) {
				for (Map.Entry<String, JsonElement> e : obj.getAsJsonObject("packHidden").entrySet()) {
					packHidden.put(e.getKey(), strings(e.getValue()).stream().map(ResourceLocation::new).toList());
				}
			}
			Map<ResourceLocation, Follow> follow = new HashMap<>();
			if (obj.has("follow") && obj.getAsJsonObject("follow").has("item")) {
				for (Map.Entry<String, JsonElement> e : obj.getAsJsonObject("follow").getAsJsonObject("item").entrySet()) {
					ResourceLocation parent = ResourceLocation.tryParse(e.getKey());
					if (parent == null) continue;
					int variant = 0;
					for (String child : strings(e.getValue())) {
						variant++;
						ResourceLocation rl = ResourceLocation.tryParse(child);
						if (rl != null && !rl.equals(parent)) follow.putIfAbsent(rl, new Follow(parent, variant));
					}
				}
				Set<ResourceLocation> followers = Set.copyOf(follow.keySet());
				follow.values().removeIf(f -> followers.contains(f.parent));
			}
			return new Definition(types, modOrder, roots, packHidden, follow);
		}

		private static void addChildren(Node parent, JsonArray children) {
			for (JsonElement el : children) {
				JsonObject o = el.getAsJsonObject();
				String id = o.get("id").getAsString();
				List<String> path = new ArrayList<>(parent.path);
				path.add(id);
				List<String> sort = o.has("sort") ? strings(o.get("sort")) : null;
				if (sort != null) sort = sort.stream().map(s -> s.equals("alphabetical") ? "name" : s).toList();
				Node node = new Node(parent.type, List.copyOf(path), sort, o.has("modOrder") ? strings(o.get("modOrder")) : null);
				for (String entry : strings(o.get("list"))) {
					ResourceLocation rl = ResourceLocation.tryParse(entry);
					if (rl != null) node.listIndex.putIfAbsent(rl, node.listIndex.size());
				}
				node.atEnd = o.has("atEnd") && o.get("atEnd").getAsBoolean();
				node.besideParent = o.has("besideParent") && o.get("besideParent").getAsBoolean();
				if (o.has("nbt") && o.get("nbt").isJsonArray()) {
					for (JsonElement entry : o.getAsJsonArray("nbt")) {
						if (!entry.isJsonObject() || entry.getAsJsonObject().size() == 0) continue;
						Map<String, JsonElement> match = new LinkedHashMap<>();
						entry.getAsJsonObject().entrySet().forEach(kv -> match.put(kv.getKey(), kv.getValue()));
						node.nbt.add(match);
					}
				}
				if (parent.children.putIfAbsent(id, node) != null) {
					LOGGER.warn("[jei order] duplicate node {}/{}, the first one is kept", parent.type, node.pathString());
					continue;
				}
				if (o.has("children")) addChildren(node, o.getAsJsonArray("children"));
			}
		}

		private static List<String> strings(@Nullable JsonElement el) {
			if (el == null || !el.isJsonArray()) return List.of();
			List<String> out = new ArrayList<>();
			el.getAsJsonArray().forEach(e -> out.add(e.getAsString()));
			return out;
		}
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
		final String source; // "tag" or "list"
		/** A node on the path has {@code atEnd}. */
		final boolean atEnd;

		Placement(List<String> segs, int[] ranks, String[] names, @Nullable Node node, String source, boolean atEnd) {
			this.atEnd = atEnd;
			this.segs = segs;
			this.ranks = ranks;
			this.names = names;
			this.node = node;
			this.source = source;
		}

		String pathString() {
			return String.join("/", segs);
		}

		boolean isUnder(Placement other) {
			return segs.size() >= other.segs.size() && segs.subList(0, other.segs.size()).equals(other.segs);
		}
	}

	/** All placements of one JEI start, plus what the report lists as problems. */
	static final class Placements {
		/** type key -> id -> placement. */
		final Map<String, Map<ResourceLocation, Placement>> byType = new HashMap<>();
		final List<String[]> conflicts = new ArrayList<>();          // type, id, kept path, other path
		final Set<String> undefinedPaths = new LinkedHashSet<>(); // "type:path" of tags/lists the definition lacks
		/** Item nodes' {@code nbt} entries, in definition order. */
		final List<NbtRule> nbtRules = new ArrayList<>();

		/** The entry with the most keys that this tag holds (first on a tie), or null. */
		@Nullable
		NbtRule nbtRuleFor(CompoundTag tag) {
			NbtRule best = null;
			for (NbtRule rule : nbtRules) {
				if ((best == null || rule.match.size() > best.match.size()) && rule.matches(tag)) best = rule;
			}
			return best;
		}

		@Nullable
		Placement get(String typeKey, ResourceLocation id) {
			Map<ResourceLocation, Placement> m = byType.get(typeKey);
			return m == null ? null : m.get(id);
		}

		static Placements build(Definition def) {
			Placements p = new Placements();
			p.scanTags("item", Registry.ITEM, def);
			p.scanTags("fluid", Registry.FLUID, def);
			p.scanTags("effect", Registry.MOB_EFFECT, def);
			// list entries place the ids no jei tag placed (multiblocks always come this way)
			Node items = def.roots.get("item");
			if (items != null) items.forEach(node -> {
				for (int i = 0; i < node.nbt.size(); i++) {
					p.nbtRules.add(new NbtRule(node.nbt.get(i), i, node.besideParent, p.placementFor(def, "item", node.path, "nbt")));
				}
			});
			def.roots.values().forEach(root -> root.forEach(node -> {
				for (ResourceLocation id : node.listIndex.keySet()) {
					Placement existing = p.get(node.type, id);
					if (existing == null) {
						p.byType.computeIfAbsent(node.type, k -> new HashMap<>()).put(id, p.placementFor(def, node.type, node.path, "list"));
					} else if (!existing.segs.equals(node.path)) {
						p.conflicts.add(new String[]{node.type, id.toString(), existing.pathString(), node.pathString() + " (list)"});
					}
				}
			}));
			return p;
		}

		private <T> void scanTags(String typeKey, Registry<T> registry, Definition def) {
			Map<ResourceLocation, Placement> byId = byType.computeIfAbsent(typeKey, k -> new HashMap<>());
			registry.getTags().forEach(pair -> {
				ResourceLocation tag = pair.getFirst().location();
				if (!tag.getNamespace().equals(TAG_NAMESPACE) || !tag.getPath().startsWith(TAG_PREFIX)) return;
				List<String> segs = List.of(tag.getPath().substring(TAG_PREFIX.length()).split("/"));
				Placement placement = placementFor(def, typeKey, segs, "tag");
				for (Holder<T> holder : pair.getSecond()) {
					ResourceLocation id = registry.getKey(holder.value());
					if (id == null) continue;
					Placement existing = byId.get(id);
					if (existing == null || placement.isUnder(existing)) {
						byId.put(id, placement); // deeper tag on the same branch wins
					} else if (!existing.isUnder(placement)) {
						// different branches: keep the one that sorts first, report both
						boolean newFirst = comparePaths(placement, existing) < 0;
						Placement kept = newFirst ? placement : existing;
						Placement other = newFirst ? existing : placement;
						byId.put(id, kept);
						conflicts.add(new String[]{typeKey, id.toString(), kept.pathString(), other.pathString()});
					}
				}
			});
		}

		private Placement placementFor(Definition def, String typeKey, List<String> segs, String source) {
			int[] ranks = new int[segs.size()];
			String[] names = new String[segs.size()];
			Node node = def.roots.get(typeKey);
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
			if (node == null) undefinedPaths.add(typeKey + ":" + String.join("/", segs));
			return new Placement(segs, ranks, names, node, source, atEnd);
		}

		private static int comparePaths(Placement a, Placement b) {
			int len = Math.min(a.ranks.length, b.ranks.length);
			for (int i = 0; i < len; i++) {
				int c = Integer.compare(a.ranks[i], b.ranks[i]);
				if (c != 0) return c;
				c = a.names[i].compareTo(b.names[i]);
				if (c != 0) return c;
			}
			return Integer.compare(a.ranks.length, b.ranks.length);
		}
	}

	/** One entry of the definition's {@code follow} map: the item to sit beside and the place after it, from 1. */
	record Follow(ResourceLocation parent, int variant) {}

	/** One {@code nbt} entry of an item node: the tag must hold each key with that value. */
	static final class NbtRule {
		final Map<String, JsonElement> match;
		final int index;
		final boolean besideParent;
		final Placement placement;

		NbtRule(Map<String, JsonElement> match, int index, boolean besideParent, Placement placement) {
			this.besideParent = besideParent;
			this.match = match;
			this.index = index;
			this.placement = placement;
		}

		boolean matches(CompoundTag tag) {
			for (Map.Entry<String, JsonElement> e : match.entrySet()) {
				if (!valueMatches(tag.get(e.getKey()), e.getValue())) return false;
			}
			return true;
		}

		/** Booleans match a numeric tag's 0 / non-0 (NBT booleans are bytes), numbers by value, strings by text. */
		static boolean valueMatches(@Nullable Tag tag, JsonElement want) {
			if (tag == null || !want.isJsonPrimitive()) return false;
			var p = want.getAsJsonPrimitive();
			if (p.isBoolean()) return tag instanceof NumericTag n && (n.getAsByte() != 0) == p.getAsBoolean();
			if (p.isNumber()) return tag instanceof NumericTag n && n.getAsDouble() == p.getAsDouble();
			return tag instanceof StringTag ? tag.getAsString().equals(p.getAsString()) : false;
		}
	}
}
