package com.SaintAlfonzo.creativecompat.compat.jei;

import com.SaintAlfonzo.creativecompat.CompatClientConfig;
import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Definition;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Entry;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Key;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Placements;
import com.SaintAlfonzo.creativecompat.compat.jei.PackOrderTree.Sorter;
import com.SaintAlfonzo.creativecompat.mixin.JeiIngredientFilterAccessor;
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
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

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
 * <p>{@link PackOrderTree} holds the definition, the placement rules and the sort key: types that share a tree sort
 * together (items, multiblocks, fluids and effects in the pack), then placed before unplaced, then the path (a node's
 * own members, its children in definition order, undefined children by name, then the members that only have a mod
 * home here), then the leaf's sort chain, then JEI's own order.
 *
 * <p>Sorted (by {@code mixin.JeiStarterMixin} / {@code JeiIngredientFilterMixin}) when JEI has finished starting,
 * which is after KubeJS's runtime adds and hides, and again when a mod adds ingredients later; JEI's own sort runs
 * first in both cases and stays as the fallback order. A changed player
 * option ({@link CompatClientConfig}: wood by form or type, colors by color or material) sorts again at once
 * ({@link #onOptionsChanged}). Off: {@code CompatConfig [jei] packOrder}.
 */
public final class PackIngredientOrder {

	private static final Logger LOGGER = LogUtils.getLogger();

	@Nullable private static String definitionJson;
	private static Definition definition = Definition.EMPTY;

	@Nullable private static IngredientFilter filter;
	/** JEI's own position of each element before the pack sort (the fallback order). */
	private static final Map<IListElement<?>, Integer> jeiIndex = new IdentityHashMap<>();
	private static final Map<IListElement<?>, Key> keys = new IdentityHashMap<>();
	/** The player options of the last sort. */
	private static Map<String, String> sortedWith = Map.of();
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
		if (CompatConfig.JEI.orderReport.get()) {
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

	/** The client config was reloaded: sort again when an order option changed. Client thread. */
	public static synchronized void onOptionsChanged() {
		if (starting || filter == null || options().equals(sortedWith)) return;
		keys.clear();
		resort(filter);
	}

	// ------------------------------------------------------------------------------------------------
	// Sorting
	// ------------------------------------------------------------------------------------------------

	private static void invalidate() {
		placements = null;
		keys.clear();
	}

	private static void resort(IngredientFilter target) {
		if (!CompatConfig.JEI.packOrder.get()) return;
		long start = System.nanoTime();
		try {
			IIngredientManager manager = accessor(target).creativecommon$getIngredientManager();
			Placements placed = placements();
			Map<String, String> options = options();
			if (!options.equals(sortedWith)) keys.clear();
			sortedWith = options;
			List<IListElement<?>> elements = new ArrayList<>(allElements(target));
			Sorter sorter = new Sorter(definition, placed, options);
			Map<IListElement<?>, Entry> entries = new IdentityHashMap<>();
			for (IListElement<?> element : elements) {
				Entry entry = entryOf(element, manager);
				entries.put(element, entry);
				sorter.add(entry);
			}
			for (IListElement<?> element : elements) {
				if (!keys.containsKey(element)) keys.put(element, sorter.keyOf(entries.get(element)));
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
		if (placements == null) placements = Placements.build(definition, PackIngredientOrder::clientTags);
		return placements;
	}

	static Definition definition() {
		return definition;
	}

	static boolean hasDefinition() {
		return definitionJson != null;
	}

	/** The player's choice per grouping of the definition, in lower case ({@code wood} -> {@code form}). */
	private static Map<String, String> options() {
		return Map.of(
				"wood", CompatClientConfig.JEI.woodGrouping.get().name().toLowerCase(Locale.ROOT),
				"color", CompatClientConfig.JEI.colorGrouping.get().name().toLowerCase(Locale.ROOT));
	}

	private static <V> Entry entryOf(IListElement<V> element, IIngredientManager manager) {
		ITypedIngredient<V> typed = element.getTypedIngredient();
		V ingredient = typed.getIngredient();
		IIngredientHelper<V> helper = manager.getIngredientHelper(typed.getType());
		ResourceLocation id = safeId(helper, ingredient);
		Integer jei = jeiIndex.get(element);
		CompoundTag tag = ingredient instanceof ItemStack stack ? stack.getTag() : ingredient instanceof FluidStack fluid ? fluid.getTag() : null;
		return new Entry(typeKey(typed.getType()), id, tag, id == null ? "" : safeModId(helper, ingredient, id), element.getCreatedIndex(),
				jei != null ? jei : (long) Integer.MAX_VALUE + element.getCreatedIndex(), () -> safeName(helper, ingredient), tag == null ? null : variantOf(tag));
	}

	/** The potion of a bottle, bundle, bucket, arrow or fluid, or the stored enchantments of a book. */
	@Nullable
	private static PackOrderTree.Variant variantOf(CompoundTag tag) {
		if (tag.contains("Potion", Tag.TAG_STRING)) {
			Potion potion = PotionUtils.getPotion(tag);
			List<MobEffectInstance> effects = potion.getEffects();
			if (effects.isEmpty()) return new PackOrderTree.Variant(PackOrderTree.POTION, tag.getString("Potion"), null, bottle(tag), 0, 0);
			MobEffectInstance first = effects.get(0);
			return new PackOrderTree.Variant(PackOrderTree.POTION,
					effects.stream().map(e -> String.valueOf(Registry.MOB_EFFECT.getKey(e.getEffect()))).collect(Collectors.joining(" ")),
					Registry.MOB_EFFECT.getKey(first.getEffect()), bottle(tag), first.getAmplifier(), first.getDuration());
		}
		ListTag stored = tag.getList(EnchantedBookItem.TAG_STORED_ENCHANTMENTS, Tag.TAG_COMPOUND);
		if (stored.isEmpty()) return null;
		String ids = stored.stream().map(e -> ((CompoundTag) e).getString("id")).collect(Collectors.joining(" "));
		return new PackOrderTree.Variant(PackOrderTree.ENCHANTMENT, ids, null, 0, stored.getCompound(0).getInt("lvl"), 0);
	}

	/** The form of Create's potion fluid. */
	private static int bottle(CompoundTag tag) {
		return switch (tag.getString("Bottle")) {
			case "SPLASH" -> 1;
			case "LINGERING" -> 2;
			default -> 0;
		};
	}

	/** The client's synced tags of a type's registry (multiblocks have none). */
	private static void clientTags(String type, BiConsumer<ResourceLocation, Collection<ResourceLocation>> action) {
		switch (type) {
			case "item" -> tagsOf(Registry.ITEM, action);
			case "fluid" -> tagsOf(Registry.FLUID, action);
			case "effect" -> tagsOf(Registry.MOB_EFFECT, action);
			default -> { }
		}
	}

	private static <T> void tagsOf(Registry<T> registry, BiConsumer<ResourceLocation, Collection<ResourceLocation>> action) {
		registry.getTags().forEach(pair -> {
			ResourceLocation tag = pair.getFirst().location();
			if (!tag.getNamespace().equals(PackOrderTree.TAG_NAMESPACE) || !tag.getPath().startsWith(PackOrderTree.TAG_PREFIX)) return;
			List<ResourceLocation> ids = new ArrayList<>();
			for (Holder<T> holder : pair.getSecond()) {
				ResourceLocation id = registry.getKey(holder.value());
				if (id != null) ids.add(id);
			}
			action.accept(tag, ids);
		});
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
}
