// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowlFoodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Timed fire transforms and the fixed burn kinds (item_physics.md 4 "Drinks and glass in fire", 9.6.1 R28, R31;
 * plan_item_physics_2.md P1 to P5, P9; TODO item-physics #16, #12).
 *
 * <p>An item with a fire transform is kept alive in fire (no damage) until its delay passes, then turns into its
 * products in place: one product stack replaces the entity's stack, more are dropped beside it. The timer lives in the
 * entity's persistent data and starts over when the item has been out of fire for {@link BurnMath#TIMER_GAP} ticks.
 * In lava the kinds in {@link #lavaDestroys} go at once with nothing left; diamond tools are salvaged.
 *
 * <p>Called from {@code ItemPhysicServerMixin} at the HEAD of {@code ItemPhysicServer.hurt} (server only) and from
 * {@link ItemPhysicSplit#burnDecision} (both sides).
 */
public final class ItemFireBurn {

	private ItemFireBurn() {}

	/** What kind of fire transform a stack has. */
	public enum Kind {
		NONE,
		/** Ash, dirty shards: survive fire, lava destroys them (P1). */
		END_PRODUCT,
		/** A drink: burns to its empty container. */
		DRINK,
		/** A splash or lingering potion: bursts with its effect. */
		BURST,
		/** A canned drink: pops with a hiss, nothing left. */
		POP,
		GLASS_BLOCK, GLASS_PANE, DIRTY_GLASS, DIRTY_PANE, SHARD,
		/** An empty glass container: 0 to 2 clear shards. */
		GLASS_CONTAINER,
		/** A stew or soup in a bowl: 1 to 2 ash (P9). */
		BOWL_FOOD,
		/** Living coral: its dead form (R31). */
		CORAL,
		/** A tool below diamond: its material by durability in fire, destroyed in lava. */
		TOOL_SALVAGE,
		/** A wooden tool: 25% ash in fire, destroyed in lava. */
		TOOL_WOOD,
		/** A diamond tool: survives fire, salvaged in lava. */
		TOOL_DIAMOND,
		/** A startup id or tag rule with a delay (wood -> ash, tankard -> ash). */
		RULE
	}

	private static final String DIRTY_GLASS = "quark:dirty_glass";
	private static final String DIRTY_PANE = "quark:dirty_glass_pane";
	private static final String DIRTY_SHARD = "quark:dirty_shard";
	private static final String CLEAR_SHARD = "quark:clear_shard";
	private static final String ASH = "supplementaries:ash";
	private static final ResourceLocation HISS = new ResourceLocation("pneumaticcraft", "short_hiss");

	private static final TagKey<Item> GLASS = itemTag("forge", "glass");
	private static final TagKey<Item> GLASS_PANES = itemTag("forge", "glass_panes");
	private static final TagKey<Item> SHARDS = itemTag("quark", "shards");
	private static final TagKey<Item> TO_ASH = itemTag(ItemPhysicSplit.TAG_NS, "burn/to_ash");

	private static final String START = "creativeatmosphere:burnStart";
	private static final String LAST = "creativeatmosphere:burnLast";

	/** Living coral item -> its dead form; a missing dead form maps to AIR. */
	private static final Map<Item, Item> DEAD_CORAL = new IdentityHashMap<>();

	// ------------------------------------------------------------------------------------------------------------
	// Classification

	static boolean enabled() {
		return AtmosphereConfig.SPEC.isLoaded() && AtmosphereConfig.ITEM_PHYSICS.timedBurn.get();
	}

	/** The fire transform kind of this stack (NONE when timed burns are off). */
	public static Kind kind(ItemStack stack) {
		if (stack == null || stack.isEmpty() || !enabled()) return Kind.NONE;
		AtmosphereConfig.ItemPhysics cfg = AtmosphereConfig.ITEM_PHYSICS;
		Item item = stack.getItem();
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
		if (id == null) return Kind.NONE;
		String sid = id.toString();
		if (IdList.of(cfg.endProducts.get()).matches(stack, id)) return Kind.END_PRODUCT;
		ItemBurnTransform.Rule idRule = ItemBurnTransform.idRuleFor(stack);
		if (idRule != null) return idRule.kind == ItemBurnTransform.Kind.POP ? Kind.POP : Kind.RULE;
		if (sid.equals(DIRTY_GLASS)) return Kind.DIRTY_GLASS;
		if (sid.equals(DIRTY_PANE)) return Kind.DIRTY_PANE;
		if (stack.is(SHARDS)) return Kind.SHARD;
		if (stack.is(GLASS_PANES)) return Kind.GLASS_PANE;
		if (stack.is(GLASS) && item instanceof BlockItem) return Kind.GLASS_BLOCK;
		if (IdList.of(cfg.glassContainers.get()).matches(stack, id)) return Kind.GLASS_CONTAINER;
		if (item instanceof ThrowablePotionItem) return Kind.BURST;
		if (item instanceof PotionItem) return Kind.DRINK;
		if (item instanceof BowlFoodItem || item instanceof SuspiciousStewItem
				|| (item.getCraftingRemainingItem() == Items.BOWL && stack.isEdible())) return Kind.BOWL_FOOD;
		if (stack.getUseAnimation() == UseAnim.DRINK) return Kind.DRINK;
		if (deadCoral(item, id) != null) return Kind.CORAL;
		if (cfg.toolSalvage.get()) {
			Kind tool = ToolSalvage.kind(stack, id);
			if (tool != Kind.NONE) return tool;
		}
		ItemBurnTransform.Rule rule = ItemBurnTransform.ruleFor(stack);
		if (rule != null && rule.kind == ItemBurnTransform.Kind.POP) return Kind.POP;
		if (rule != null && delayTicks(stack, Kind.RULE) > 0) return Kind.RULE;
		return Kind.NONE;
	}

	/** Drinks sink in water (with drinksSink on). */
	public static boolean drinkSinks(ItemStack stack) {
		if (stack == null || stack.isEmpty() || !AtmosphereConfig.SPEC.isLoaded() || !AtmosphereConfig.ITEM_PHYSICS.drinksSink.get()) return false;
		Item item = stack.getItem();
		return item instanceof PotionItem || stack.getUseAnimation() == UseAnim.DRINK;
	}

	/** Kinds lava destroys at once, leaving nothing (P2): drinks, glass, end products, coral, tools below diamond. */
	public static boolean lavaDestroys(Kind kind) {
		return kind != Kind.NONE && kind != Kind.TOOL_DIAMOND && kind != Kind.RULE && kind != Kind.BOWL_FOOD;
	}

	/**
	 * The fire decision of a kind: TRUE burns (after its delay), FALSE survives, null = no say (tags and rules
	 * decide).
	 */
	public static Boolean fireDecision(Kind kind) {
		if (kind == Kind.NONE || kind == Kind.RULE) return null;
		if (kind == Kind.END_PRODUCT || kind == Kind.TOOL_DIAMOND) return Boolean.FALSE;
		return Boolean.TRUE;
	}

	/** Fire delay in ticks: the config's fireDelays, then the startup API, then the kind's default. */
	public static int delayTicks(ItemStack stack, Kind kind) {
		AtmosphereConfig.ItemPhysics cfg = AtmosphereConfig.ITEM_PHYSICS;
		int d = DelayList.of(cfg.fireDelays.get()).ticksFor(stack);
		if (d >= 0) return d;
		d = ItemBurnTransform.delayFor(stack);
		if (d >= 0) return d;
		// if-chains, not enum switches: an enum switch compiles to a lazily loaded synthetic class (ItemPhysicSplit F1)
		double s;
		if (kind == Kind.DRINK || kind == Kind.BURST || kind == Kind.POP) s = cfg.drinkDelay.get();
		else if (isGlass(kind)) s = cfg.glassDelay.get();
		else if (kind == Kind.BOWL_FOOD || kind == Kind.TOOL_WOOD) s = cfg.woodDelay.get();
		else {
			ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
			s = (stack.is(TO_ASH) || IdList.of(cfg.woodenContainers.get()).matches(stack, id)) ? cfg.woodDelay.get() : 0.0;
		}
		return (int) Math.round(s * 20.0);
	}

	private static boolean isGlass(Kind kind) {
		return kind == Kind.GLASS_BLOCK || kind == Kind.GLASS_PANE || kind == Kind.DIRTY_GLASS || kind == Kind.DIRTY_PANE
				|| kind == Kind.SHARD || kind == Kind.GLASS_CONTAINER;
	}

	// ------------------------------------------------------------------------------------------------------------
	// The hurt hook

	/**
	 * HEAD of {@code ItemPhysicServer.hurt} for a fire source on the server: null lets ItemPhysic go on; otherwise the
	 * return value of {@code hurt} (FALSE: kept alive, no damage; TRUE: transformed or destroyed here).
	 */
	public static Boolean onHurt(ItemEntity item, DamageSource source, boolean burns, boolean lava) {
		if (!burns || !enabled()) return null;
		ItemStack stack = item.getItem();
		Kind kind = kind(stack);
		if (kind == Kind.NONE) return null;
		Level level = item.level;
		if (lava) {
			if (kind == Kind.TOOL_DIAMOND) {
				List<ItemStack> out = ToolSalvage.salvage(item, stack, level.random, false);
				finish(item, stack, out);
				return Boolean.TRUE;
			}
			if (lavaDestroys(kind)) {
				stack.onDestroyed(item);
				item.discard();
				return Boolean.TRUE;
			}
			return null;
		}
		if (kind == Kind.END_PRODUCT || kind == Kind.TOOL_DIAMOND) return null;
		if (!timerDone(item, delayTicks(stack, kind))) return Boolean.FALSE;
		List<ItemStack> out = products(item, stack.copy(), kind, level.random);
		finish(item, stack, out);
		return Boolean.TRUE;
	}

	private static boolean timerDone(ItemEntity item, int delay) {
		CompoundTag data = item.getPersistentData();
		long[] state = { data.contains(START) ? data.getLong(START) : -1L, data.contains(LAST) ? data.getLong(LAST) : -1L };
		boolean done = BurnMath.timerDone(state, item.level.getGameTime(), delay);
		data.putLong(START, state[0]);
		data.putLong(LAST, state[1]);
		return done;
	}

	/** First product in place of the stack (timer reset), the rest dropped beside it; no products: discarded. */
	private static void finish(ItemEntity item, ItemStack old, List<ItemStack> out) {
		out.removeIf(ItemStack::isEmpty);
		if (out.isEmpty()) {
			old.onDestroyed(item);
			item.discard();
			return;
		}
		CompoundTag data = item.getPersistentData();
		data.remove(START);
		data.remove(LAST);
		item.setItem(out.get(0));
		RandomSource rng = item.level.random;
		for (int n = 1; n < out.size(); n++) {
			ItemEntity drop = new ItemEntity(item.level, item.getX(), item.getY() + 0.1D, item.getZ(), out.get(n));
			drop.setDeltaMovement((rng.nextDouble() - 0.5D) * 0.1D, 0.2D, (rng.nextDouble() - 0.5D) * 0.1D);
			drop.setDefaultPickUpDelay();
			item.level.addFreshEntity(drop);
		}
	}

	private static List<ItemStack> products(ItemEntity item, ItemStack stack, Kind kind, RandomSource rng) {
		List<ItemStack> out = new ArrayList<>();
		int count = stack.getCount();
		AtmosphereConfig.ItemPhysics cfg = AtmosphereConfig.ITEM_PHYSICS;
		if (kind == Kind.DRINK) {
			ItemStack container = stack.getCraftingRemainingItem();
			if (container.isEmpty() && stack.getItem() instanceof PotionItem) container = new ItemStack(Items.GLASS_BOTTLE);
			if (!container.isEmpty()) out.add(copyWithCount(container, container.getCount() * count));
		} else if (kind == Kind.BURST) {
			for (int n = 0; n < count; n++) {
				ThrownPotion potion = new ThrownPotion(item.level, item.getX(), item.getY() + 0.2D, item.getZ());
				potion.setItem(copyWithCount(stack, 1));
				potion.setDeltaMovement(0.0D, -0.5D, 0.0D);   // hits the block below next tick and bursts there
				item.level.addFreshEntity(potion);
			}
		} else if (kind == Kind.POP) {
			hiss(item);
		} else if (kind == Kind.GLASS_BLOCK || kind == Kind.GLASS_PANE) {
			boolean pane = kind == Kind.GLASS_PANE;
			if (rng.nextDouble() < cfg.glassDirtyChance.get()) {
				out.add(stackOf(pane ? DIRTY_PANE : DIRTY_GLASS, count));
			} else {
				out.add(stackOf(shardFor(stack), pane ? roll(count, 0, 2, rng) : roll(count, 1, 4, rng)));
			}
		} else if (kind == Kind.DIRTY_GLASS) {
			out.add(stackOf(DIRTY_SHARD, roll(count, 1, 4, rng)));
		} else if (kind == Kind.DIRTY_PANE) {
			out.add(stackOf(DIRTY_SHARD, roll(count, 0, 2, rng)));
		} else if (kind == Kind.SHARD) {
			out.add(stackOf(DIRTY_SHARD, count));
		} else if (kind == Kind.GLASS_CONTAINER) {
			out.add(stackOf(CLEAR_SHARD, roll(count, 0, 2, rng)));
		} else if (kind == Kind.BOWL_FOOD) {
			out.add(stackOf(ASH, roll(count, 1, 2, rng)));
		} else if (kind == Kind.CORAL) {
			Item dead = deadCoral(stack.getItem(), ForgeRegistries.ITEMS.getKey(stack.getItem()));
			if (dead != null) out.add(new ItemStack(dead, count));
		} else if (kind == Kind.TOOL_SALVAGE) {
			out.addAll(ToolSalvage.salvage(item, stack, rng, true));
		} else if (kind == Kind.TOOL_WOOD) {
			int ash = 0;
			for (int n = 0; n < count; n++) if (rng.nextDouble() < cfg.woodToolAshChance.get()) ash++;
			out.add(stackOf(ASH, ash));
		} else if (kind == Kind.RULE) {
			ItemBurnTransform.Rule rule = ItemBurnTransform.idRuleFor(stack);
			if (rule == null) rule = ItemBurnTransform.ruleFor(stack);
			if (rule != null && rule.kind == ItemBurnTransform.Kind.REPLACE) out.add(ItemBurnTransform.replaceProduct(stack, rule, rng));
			else if (rule != null) ItemBurnTransform.apply(item, stack, rule);
		}
		return out;
	}

	/** The pop of a canned drink: PneumaticCraft's short hiss, vanilla's fire extinguish without it. */
	static void hiss(ItemEntity item) {
		SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(HISS);
		if (sound == null) sound = SoundEvents.FIRE_EXTINGUISH;
		item.level.playSound(null, item.getX(), item.getY(), item.getZ(), sound, SoundSource.BLOCKS, 0.8F,
				0.9F + item.level.random.nextFloat() * 0.2F);
	}

	/** Clear shard, or the colored shard of stained glass and panes. */
	private static String shardFor(ItemStack stack) {
		if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof BeaconBeamBlock beam) {
			String colored = "quark:" + beam.getColor().getName() + "_shard";
			if (ForgeRegistries.ITEMS.containsKey(new ResourceLocation(colored))) return colored;
		}
		return CLEAR_SHARD;
	}

	/** Dead form of a living coral item ({@code ns:x_coral...} -> {@code ns:dead_x_coral...}), or null. */
	private static Item deadCoral(Item item, ResourceLocation id) {
		synchronized (DEAD_CORAL) {
			Item dead = DEAD_CORAL.get(item);
			if (dead == null) {
				dead = Items.AIR;
				if (id != null && id.getPath().contains("coral") && !id.getPath().startsWith("dead_")) {
					ResourceLocation deadId = new ResourceLocation(id.getNamespace(), "dead_" + id.getPath());
					if (ForgeRegistries.ITEMS.containsKey(deadId)) dead = ForgeRegistries.ITEMS.getValue(deadId);
				}
				DEAD_CORAL.put(item, dead);
			}
			return dead == Items.AIR ? null : dead;
		}
	}

	private static int roll(int count, int min, int max, RandomSource rng) {
		return BurnMath.rollEach(count, min, max, (lo, hi) -> lo + rng.nextInt(hi - lo + 1));
	}

	static ItemStack stackOf(String id, int count) {
		if (count <= 0) return ItemStack.EMPTY;
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return (item == null || item == Items.AIR) ? ItemStack.EMPTY : new ItemStack(item, count);
	}

	private static ItemStack copyWithCount(ItemStack stack, int count) {
		ItemStack copy = stack.copy();
		copy.setCount(count);
		return copy;
	}

	private static TagKey<Item> itemTag(String ns, String path) {
		return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(ns, path));
	}

	// ------------------------------------------------------------------------------------------------------------
	// Config lists, parsed once per list instance

	/** Item ids, {@code #tags} and {@code namespace:*} from a config list. */
	static final class IdList {
		private static final Map<List<?>, IdList> CACHE = new IdentityHashMap<>();
		final Set<ResourceLocation> ids = new HashSet<>();
		final List<TagKey<Item>> tags = new ArrayList<>();
		final Set<String> namespaces = new HashSet<>();

		static IdList of(List<? extends String> list) {
			synchronized (CACHE) {
				IdList cached = CACHE.get(list);
				if (cached != null) return cached;
				if (CACHE.size() > 32) CACHE.clear();
				IdList parsed = new IdList();
				for (String s : list) {
					String v = s.trim();
					if (v.isEmpty()) continue;
					if (v.startsWith("#")) parsed.tags.add(itemTag(v.substring(1)));
					else if (v.endsWith(":*")) parsed.namespaces.add(v.substring(0, v.length() - 2));
					else {
						ResourceLocation rl = ResourceLocation.tryParse(v);
						if (rl != null) parsed.ids.add(rl);
					}
				}
				CACHE.put(list, parsed);
				return parsed;
			}
		}

		boolean matches(ItemStack stack, ResourceLocation id) {
			if (id != null && (ids.contains(id) || namespaces.contains(id.getNamespace()))) return true;
			for (TagKey<Item> t : tags) if (stack.is(t)) return true;
			return false;
		}

		private static TagKey<Item> itemTag(String id) {
			return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation(id));
		}
	}

	/** {@code id=seconds} / {@code #tag=seconds} entries of the fireDelays config list. */
	static final class DelayList {
		private static final Map<List<?>, DelayList> CACHE = new IdentityHashMap<>();
		final Map<ResourceLocation, Integer> ids = new HashMap<>();
		final Map<TagKey<Item>, Integer> tags = new java.util.LinkedHashMap<>();

		static DelayList of(List<? extends String> list) {
			synchronized (CACHE) {
				DelayList cached = CACHE.get(list);
				if (cached != null) return cached;
				if (CACHE.size() > 32) CACHE.clear();
				DelayList parsed = new DelayList();
				for (String s : list) {
					int eq = s.indexOf('=');
					if (eq <= 0) continue;
					String key = s.substring(0, eq).trim();
					int ticks;
					try {
						ticks = (int) Math.round(Math.max(0.0, Double.parseDouble(s.substring(eq + 1).trim())) * 20.0);
					} catch (NumberFormatException e) {
						continue;
					}
					ResourceLocation rl = ResourceLocation.tryParse(key.startsWith("#") ? key.substring(1) : key);
					if (rl == null) continue;
					if (key.startsWith("#")) parsed.tags.put(TagKey.create(Registry.ITEM_REGISTRY, rl), ticks);
					else parsed.ids.put(rl, ticks);
				}
				CACHE.put(list, parsed);
				return parsed;
			}
		}

		int ticksFor(ItemStack stack) {
			if (!ids.isEmpty()) {
				Integer d = ids.get(ForgeRegistries.ITEMS.getKey(stack.getItem()));
				if (d != null) return d;
			}
			for (Map.Entry<TagKey<Item>, Integer> e : tags.entrySet()) if (stack.is(e.getKey())) return e.getValue();
			return -1;
		}
	}
}
