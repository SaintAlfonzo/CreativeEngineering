package com.SaintAlfonzo.creativecompat.compat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import com.SaintAlfonzo.creativecompat.CompatConfig;

import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Mixed Supplementaries jars. A jar normally holds one stack of one cookie kind in its single slot; with
 * {@code SupplementariesJarTileMixin} it has one slot per capacity point (12) holding one item each, filled bottom
 * to top, so different items can share a jar and each layer keeps its own item.
 *
 * <p>What may share a jar: two items mix when they are the same item, or when one
 * {@code #<namespace>:jar_family/<name>} tag holds both (cookies, candied berries ...), for a namespace a mod
 * registered with {@link #addFamilyNamespace}. A new item has to share one family with every item already inside.
 * Items in no family still go in a jar on their own, as before. What goes in a jar at all is still
 * {@code #supplementaries:cookies}. feature_writeup/mixed_jars.md.
 *
 * <p>Dusts ({@code #creativecompat:jar_dusts}, {@code items/jars #2}) share a layer: config [jars] dustsPerLayer of them
 * per slot (3, so 36 in a jar of 12), one kind per jar, drawn as a level ({@code client/JarDustRenderer}). A jar
 * with something of {@code #creativecompat:jar_glowing} in it gives a little light.
 *
 * <p>Everything here works on the jar as a plain {@link Container} so it runs on the tile, the client copy and the
 * dummy tile Supplementaries builds from a jar item in an inventory.
 */
public final class JarMixing {

	/** Namespaces whose {@code jar_family/} item tags are jar families ({@link #addFamilyNamespace}). */
	private static final Set<String> FAMILY_NAMESPACES = ConcurrentHashMap.newKeySet();
	private static final String FAMILY_PREFIX = "jar_family/";

	private static final TagKey<Item> DUSTS = TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativecompat", "jar_dusts"));
	private static final TagKey<Item> GLOWING = TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativecompat", "jar_glowing"));

	private JarMixing() {}

	/** Items like {@code stack} in one layer. */
	public static int perLayer(ItemStack stack) {
		return stack.is(DUSTS) ? CompatConfig.JARS.dustsPerLayer.get() : 1;
	}

	/** True when the jar holds dust, which is drawn as a level instead of layers. */
	public static boolean isDust(ItemStack stack) {
		return stack.is(DUSTS);
	}

	/** Most items one slot of the jar takes with what is inside: {@code perLayer} of the first item, 1 when empty. */
	public static int perSlot(Container jar) {
		for (int i = 0; i < jar.getContainerSize(); i++) {
			ItemStack s = jar.getItem(i);
			if (!s.isEmpty()) return perLayer(s);
		}
		return 1;
	}

	/** Items the jar holds when full, with what is inside. */
	public static int capacity(Container jar) {
		return JarLayers.capacity(jar.getContainerSize(), perSlot(jar));
	}

	/** Light of the jar's contents (config [jars] glow), 0 without a glowing item. */
	public static int light(Container jar) {
		for (int i = 0; i < jar.getContainerSize(); i++) {
			if (jar.getItem(i).is(GLOWING)) return CompatConfig.JARS.glow.get();
		}
		return 0;
	}

	/** The slot that takes one more {@code stack}: a layer of it with room, else the lowest empty one, else -1. */
	public static int roomSlot(Container jar, ItemStack stack) {
		int per = perLayer(stack);
		if (per > 1) {
			for (int i = 0; i < jar.getContainerSize(); i++) {
				ItemStack s = jar.getItem(i);
				if (!s.isEmpty() && s.getCount() < per && ItemStack.isSameItemSameTags(s, stack)) return i;
			}
		}
		return firstEmpty(jar);
	}

	/** True when one more {@code stack} fits by count (kinds: {@link #canMix}). */
	public static boolean hasRoom(Container jar, ItemStack stack) {
		return total(jar) < JarLayers.capacity(jar.getContainerSize(), perLayer(stack)) && roomSlot(jar, stack) >= 0;
	}

	/** Makes the {@code <namespace>:jar_family/<name>} item tags jar families. Call it from the mod's constructor. */
	public static void addFamilyNamespace(String namespace) {
		FAMILY_NAMESPACES.add(namespace);
	}

	/** The jar_family tags an item is in. */
	public static Set<TagKey<Item>> families(Item item) {
		return item.builtInRegistryHolder().tags()
				.filter(t -> FAMILY_NAMESPACES.contains(t.location().getNamespace())
						&& t.location().getPath().startsWith(FAMILY_PREFIX))
				.collect(Collectors.toSet());
	}

	/** True when {@code stack} may join what is in the jar: same item as all of it, or one family covering all. */
	public static boolean canMix(Container jar, ItemStack stack) {
		Item item = stack.getItem();
		List<Item> others = new ArrayList<>();
		for (int i = 0; i < jar.getContainerSize(); i++) {
			ItemStack s = jar.getItem(i);
			if (!s.isEmpty() && s.getItem() != item && !others.contains(s.getItem())) {
				others.add(s.getItem());
			}
		}
		if (others.isEmpty()) {
			return true;
		}
		for (TagKey<Item> family : families(item)) {
			if (others.stream().allMatch(o -> o.builtInRegistryHolder().is(family))) {
				return true;
			}
		}
		return false;
	}

	public static int total(Container jar) {
		int n = 0;
		for (int i = 0; i < jar.getContainerSize(); i++) {
			n += jar.getItem(i).getCount();
		}
		return n;
	}

	/** The lowest empty slot, or -1 when every slot is filled. */
	public static int firstEmpty(Container jar) {
		for (int i = 0; i < jar.getContainerSize(); i++) {
			if (jar.getItem(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	/** The highest filled slot (the top layer), or -1 when empty. */
	public static int top(Container jar) {
		for (int i = jar.getContainerSize() - 1; i >= 0; i--) {
			if (!jar.getItem(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * Puts the contents back into one item (dusts: {@link #perLayer}) per slot from the bottom, keeping their order:
	 * fills the gap an extraction from the middle left (Supplementaries' inventory tweak takes slot 0, item handlers any
	 * slot), and splits the one big stack of a jar saved before mixing ("Cookie x5" in slot 0). Nothing in the list is
	 * lost ({@link JarLayers#pack}).
	 */
	public static void normalize(NonNullList<ItemStack> slots) {
		List<JarLayers.Layer<ItemStack>> contents = new ArrayList<>();
		for (ItemStack s : slots) {
			if (!s.isEmpty()) contents.add(new JarLayers.Layer<>(s, s.getCount()));
		}
		List<JarLayers.Layer<ItemStack>> layers =
				JarLayers.pack(contents, ItemStack::isSameItemSameTags, JarMixing::perLayer, slots.size());
		for (int i = 0; i < slots.size(); i++) {
			ItemStack layer = ItemStack.EMPTY;
			if (i < layers.size()) {
				layer = layers.get(i).item().copy();
				layer.setCount(layers.get(i).count());
			}
			slots.set(i, layer);
		}
	}

	/** One stack per kind with its total, in order of the lowest layer of each kind (tooltip, WTHIT line). */
	public static List<ItemStack> kinds(Iterable<ItemStack> slots) {
		Map<Item, ItemStack> byItem = new LinkedHashMap<>();
		for (ItemStack s : slots) {
			if (s.isEmpty()) {
				continue;
			}
			ItemStack kind = byItem.get(s.getItem());
			if (kind == null) {
				byItem.put(s.getItem(), s.copy());
			} else {
				kind.grow(s.getCount());
			}
		}
		return new ArrayList<>(byItem.values());
	}
}
