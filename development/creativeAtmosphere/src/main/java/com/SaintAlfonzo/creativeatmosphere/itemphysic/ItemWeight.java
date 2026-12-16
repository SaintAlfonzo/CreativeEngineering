// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import team.creative.itemphysic.server.ItemPhysicServer;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Weight of every dropped item (rows {@code item-physics #28}, {@code #29}, ruling CA-13): the table
 * creativeatmosphere/item_weights.csv (from feature_writeup/item_weights.csv; columns key, weight, sticky, bounce) and
 * then {@code [item_physics] weightOverrides}. A key is an item id ({@code *} allowed), {@code #an:item_tag} or
 * {@code family:name} (physics/family tags, one per item). The last matching id wins, then the last matching tag, then
 * the family, then medium. Motion runs on both sides, from {@code mixin/ItemPhysicServerMixin}.
 */
public final class ItemWeight {

	private ItemWeight() {}

	private static final String TABLE = "/creativeatmosphere/item_weights.csv";

	private record Pattern2(Pattern id, WeightRules.Entry entry) {}

	private record Tagged(TagKey<Item> tag, WeightRules.Entry entry) {}

	private static final class Table {
		final Map<ResourceLocation, WeightRules.Entry> ids = new HashMap<>();
		final List<Pattern2> patterns = new ArrayList<>();
		final List<Tagged> tags = new ArrayList<>();
		final List<Tagged> families = new ArrayList<>();
	}

	private static volatile Table table;
	private static final Map<Item, WeightRules.Entry> CACHE = new ConcurrentHashMap<>();
	/** The vertical speed the item moves with this tick, before its landing zeroes it. */
	private static final ThreadLocal<double[]> IMPACT = ThreadLocal.withInitial(() -> new double[1]);

	/** Tags reloaded or the config changed. */
	public static void clear() {
		table = null;
		CACHE.clear();
	}

	public static WeightRules.Entry of(ItemStack stack) {
		return CACHE.computeIfAbsent(stack.getItem(), i -> find(stack));
	}

	private static WeightRules.Entry find(ItemStack stack) {
		Table t = table;
		if (t == null) table = t = read();
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
		WeightRules.Entry e = t.ids.get(id);
		if (e != null) return e;
		String s = String.valueOf(id);
		for (int n = t.patterns.size() - 1; n >= 0; n--) if (t.patterns.get(n).id().matcher(s).matches()) return t.patterns.get(n).entry();
		for (int n = t.tags.size() - 1; n >= 0; n--) if (stack.is(t.tags.get(n).tag())) return t.tags.get(n).entry();
		for (Tagged f : t.families) if (stack.is(f.tag())) return f.entry();
		return WeightRules.DEFAULT;
	}

	private static Table read() {
		Table t = new Table();
		try (InputStream in = ItemWeight.class.getResourceAsStream(TABLE)) {
			if (in == null) CreativeAtmosphere.LOGGER.warn("[item weights] {} missing from the jar: every item is medium", TABLE);
			else {
				BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
				String line = r.readLine(); // header: key,weight,sticky,bounce,note
				while ((line = r.readLine()) != null) if (!line.isBlank()) add(t, line);
			}
		} catch (Exception e) {
			CreativeAtmosphere.LOGGER.warn("[item weights] reading {}: {}", TABLE, e.toString());
		}
		for (String s : AtmosphereConfig.ITEM_PHYSICS.weightOverrides.get()) add(t, s);
		return t;
	}

	private static void add(Table t, String line) {
		String[] f = line.split(",", -1);
		try {
			WeightRules.Weight w = WeightRules.Weight.valueOf(f[1].trim().toUpperCase(Locale.ROOT));
			boolean sticky = f.length > 2 && f[2].trim().equals("yes");
			double bounce = f.length > 3 && !f[3].isBlank() ? Double.parseDouble(f[3].trim()) : 1.0;
			WeightRules.Entry e = new WeightRules.Entry(w, sticky, bounce);
			String key = f[0].trim();
			if (key.startsWith("family:")) {
				t.families.add(0, new Tagged(tag(new ResourceLocation(ItemPhysicSplit.TAG_NS, "physics/family/" + key.substring(7))), e));
			} else if (key.startsWith("#")) {
				t.tags.add(new Tagged(tag(new ResourceLocation(key.substring(1))), e));
			} else if (key.indexOf('*') >= 0) {
				t.patterns.add(new Pattern2(Pattern.compile(Pattern.quote(key).replace("*", "\\E.*\\Q")), e));
			} else {
				t.ids.put(new ResourceLocation(key), e);
			}
		} catch (RuntimeException bad) {
			CreativeAtmosphere.LOGGER.warn("[item weights] skipped the row \"{}\": {}", line, bad.toString());
		}
	}

	private static TagKey<Item> tag(ResourceLocation id) {
		return TagKey.create(Registry.ITEM_REGISTRY, id);
	}

	private static boolean on() {
		return AtmosphereConfig.SPEC.isLoaded() && AtmosphereConfig.ITEM_PHYSICS.weights.get();
	}

	/** Falls slowly, rocking (client and server). */
	public static boolean drifting(ItemEntity item) {
		return on() && !item.isOnGround() && !item.isNoGravity() && !item.getItem().isEmpty()
				&& of(item.getItem()).drifts() && !item.isInWater() && !item.isInLava();
	}

	/** RETURN of {@code updatePre}, after {@link ItemSurfaceFloat#after}: drift, and the speed the item will land with. */
	public static void beforeMove(ItemEntity item) {
		Vec3 v = item.getDeltaMovement();
		if (v.y < -0.01 && ItemPhysicServer.fluid.get() == null && drifting(item)) {
			double s = WeightRules.sway(item.getId(), item.tickCount), h = WeightRules.heading(item.getId());
			v = new Vec3(v.x + s * Math.cos(h), WeightRules.driftFall(v.y), v.z + s * Math.sin(h));
			item.setDeltaMovement(v);
		}
		IMPACT.get()[0] = v.y;
	}

	/** RETURN of {@code update} (after the move and the block's friction): bounce and slide by weight. */
	public static void afterMove(ItemEntity item) {
		if (!item.isOnGround() || ItemPhysicServer.fluid.get() != null || !on() || item.isNoGravity()) return;
		ItemStack stack = item.getItem();
		if (stack.isEmpty()) return;
		Vec3 v = item.getDeltaMovement();
		double impact = IMPACT.get()[0];
		if (v.y > 0.0 || (impact > -WeightRules.MIN_IMPACT && v.x == 0.0 && v.z == 0.0)) return; // a slime block threw it up, or at rest
		WeightRules.Entry e = of(stack);
		double up = WeightRules.bounce(e, impact);
		double s = up > 0.0 ? 1.0 : WeightRules.slide(e);
		item.setDeltaMovement(v.x * s, up > 0.0 ? up : v.y, v.z * s);
	}
}
