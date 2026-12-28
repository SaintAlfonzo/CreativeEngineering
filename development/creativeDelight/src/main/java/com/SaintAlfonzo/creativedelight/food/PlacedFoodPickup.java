// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.food;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.SaintAlfonzo.creativedelight.compat.DisplayDelightPickup;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Crouch-click pickup of placed food (placeable_food.md 3, row placeable-food #7).
 *
 * <p>A sneaking right click on a placed food takes it back into the inventory (dropped at the player when full), even
 * with an item in hand, before the block's own use and before Display Delight's sneak placement. Kinds:
 * <ul>
 * <li>{@link Kind#DISPLAY}: Display Delight dishes, drinks and plated foods, any state (their food item; a plate stays).
 * With an empty main hand Display Delight's own take-back runs instead (it already takes all while sneaking).</li>
 * <li>{@link Kind#FEAST}: a block with an int {@code servings} property (Farmer's Delight feasts and every subclass,
 * cheese wheels, pizzas, serving plates) or the Fiery Fondue Pot; only when full, as its block item.</li>
 * <li>{@link Kind#CAKE}: a block with an int {@code bites} property (vanilla and modded cakes, Farmer's Delight pies,
 * puddings); only with no bite taken, as its block item (a Supplementaries double cake gives two).</li>
 * <li>{@link Kind#STACK}: placed piles of food items (pancake stacks, wine and juice bottles, jam jars, mason jars),
 * any state, as what breaking it by hand would drop. The Hearth and Harvest waffle stack is not a pile here: its own
 * use gives one waffle per click, crouching or not (owner ruling, hearth-and-harvest #20).</li>
 * <li>{@link Kind#COASTER}: a Brewin' coaster with something on it: every item on it comes back and
 * the coaster stays (an invisible coaster goes with its last item, as Brewin's own take-back does).</li>
 * <li>{@link Kind#AGING}: unripe cheese wheels (Brewin', Hearth and Harvest), any age, as their block
 * item; the age (a block state, no block entity) rides along in {@code BlockStateTag}, which placing restores.</li>
 * </ul>
 * Anything else, and a feast or cake that is not full, keeps its normal behavior. The rule is by class and block state
 * property, so other mods' feasts and cakes are covered without a list; placeable_food.md 3.4 lists the pack's blocks.
 *
 * <p>The client cancels too (no predicted placement or bite); the server does the work, checks spawn protection and
 * adventure mode, plays the sound and swings the arm (a SUCCESS result).
 */
public final class PlacedFoodPickup {

	enum Kind { NONE, DISPLAY, FEAST, CAKE, STACK, COASTER, AGING }

	/** Placed piles: what a hand break drops, into the inventory. */
	private static final Set<String> STACK_CLASSES = Set.of(
		"com.SaintAlfonzo.creativedelight.rustic.content.PancakeStackBlock",
		"net.mehvahdjukaar.supplementaries.common.block.blocks.PancakeBlock",
		"net.ribs.vintagedelight.block.custom.MasonJarBlock",
		"dev.xkmc.fruitsdelight.content.block.JellyBottleBlock",
		"net.satisfy.vinery.core.block.WineBottleBlock");

	/** Ripening placed food: picked up at any age, the age kept on the item. */
	private static final Set<String> AGING_CLASSES = Set.of(
		"umpaz.brewinandchewin.common.block.UnripeCheeseWheelBlock",
		"com.SaintAlfonzo.creativedelight.hearth.block.UnripeCheeseWheelBlock");

	private static final String COASTER_CLASS = "umpaz.brewinandchewin.common.block.CoasterBlock";
	private static final Map<Class<?>, Method> GET_ITEMS = new ConcurrentHashMap<>();

	/** Not placed food although a property matches (cut from a placed melon or pumpkin, not put down as food). */
	private static final Set<String> EXCLUDED_CLASSES = Set.of(
		"net.brnbrd.delightful.common.block.SlicedMelonBlock",
		"net.brnbrd.delightful.common.block.SlicedMiniMelonBlock",
		"net.brnbrd.delightful.common.block.SlicedPumpkinBlock");

	/** Feast-like blocks whose fullness is another property (name, full at that property's max). */
	private static final Map<String, String> FEAST_PROPERTY = Map.of(
		"umpaz.brewinandchewin.common.block.FieryFonduePotBlock", "level");

	private static final String SUPPLEMENTARIES_DOUBLE_CAKE = "net.mehvahdjukaar.supplementaries.common.block.blocks.DoubleCakeBlock";

	private static final Map<Block, Kind> KINDS = new ConcurrentHashMap<>();
	private static final Map<Class<?>, Method> MAX_SERVINGS = new ConcurrentHashMap<>();
	private static final Method NO_METHOD;
	static {
		try {
			NO_METHOD = Object.class.getMethod("hashCode");
		} catch (NoSuchMethodException e) {
			throw new IllegalStateException(e);
		}
	}

	private static Boolean displayLoaded;

	private PlacedFoodPickup() {}

	private static boolean displayLoaded() {
		if (displayLoaded == null) displayLoaded = ModList.get().isLoaded("displaydelight");
		return displayLoaded;
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getHand() != InteractionHand.MAIN_HAND) return;
		Player player = event.getEntity();
		if (!player.isShiftKeyDown() || player.isSpectator()) return;
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		BlockState state = level.getBlockState(pos);
		Kind kind = kind(state.getBlock());
		if (kind == Kind.NONE) return;
		// Display Delight's own empty-hand take-back already takes the whole plate while sneaking
		if (kind == Kind.DISPLAY && player.getMainHandItem().isEmpty()) return;
		if (!isFull(kind, state)) return;
		if (!player.mayBuild() || !player.mayUseItemAt(pos, event.getFace(), player.getMainHandItem())) return;

		event.setCanceled(true);
		if (!(level instanceof ServerLevel server)) {
			event.setCancellationResult(InteractionResult.SUCCESS);
			return;
		}
		if (!server.mayInteract(player, pos)) {
			event.setCancellationResult(InteractionResult.FAIL);
			return;
		}
		List<ItemStack> taken = take(kind, state, server, pos, player);
		if (taken == null) {
			event.setCancellationResult(InteractionResult.FAIL);
			return;
		}
		server.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.3F, 0.9F + server.random.nextFloat() * 0.2F);
		for (ItemStack stack : taken) {
			if (!stack.isEmpty()) ItemHandlerHelper.giveItemToPlayer(player, stack);
		}
		event.setCancellationResult(InteractionResult.SUCCESS);
	}

	static Kind kind(Block block) {
		return KINDS.computeIfAbsent(block, PlacedFoodPickup::classify);
	}

	private static Kind classify(Block block) {
		String name = block.getClass().getName();
		if (EXCLUDED_CLASSES.contains(name)) return Kind.NONE;
		if (displayLoaded() && DisplayDelightPickup.isPlacedFood(block)) return Kind.DISPLAY;
		for (Class<?> c = block.getClass(); c != null && c != Block.class; c = c.getSuperclass()) {
			if (STACK_CLASSES.contains(c.getName())) return Kind.STACK;
			if (AGING_CLASSES.contains(c.getName())) return Kind.AGING;
			if (COASTER_CLASS.equals(c.getName())) return Kind.COASTER;
			if (FEAST_PROPERTY.containsKey(c.getName())) return Kind.FEAST;
		}
		if (intProperty(block, "servings") != null) return Kind.FEAST;
		if (intProperty(block, "bites") != null) return Kind.CAKE;
		return Kind.NONE;
	}

	private static IntegerProperty intProperty(Block block, String name) {
		Property<?> p = block.getStateDefinition().getProperty(name);
		return p instanceof IntegerProperty ip ? ip : null;
	}

	private static String feastPropertyName(Block block) {
		for (Class<?> c = block.getClass(); c != null && c != Block.class; c = c.getSuperclass()) {
			String n = FEAST_PROPERTY.get(c.getName());
			if (n != null) return n;
		}
		return "servings";
	}

	/** A feast with no serving taken, a cake with no bite; other kinds always. */
	static boolean isFull(Kind kind, BlockState state) {
		Block block = state.getBlock();
		switch (kind) {
			case FEAST: {
				IntegerProperty p = intProperty(block, feastPropertyName(block));
				if (p == null) return false;
				return state.getValue(p) >= maxServings(block, p);
			}
			case CAKE: {
				IntegerProperty p = intProperty(block, "bites");
				if (p == null) return false;
				return state.getValue(p) == p.getPossibleValues().stream().mapToInt(Integer::intValue).min().orElse(0);
			}
			case COASTER: {
				IntegerProperty p = intProperty(block, "size");
				return p != null && state.getValue(p) > 0;
			}
			default:
				return true;
		}
	}

	/** Farmer's Delight's {@code getMaxServings()} when the block has one, else the property's top value. */
	private static int maxServings(Block block, IntegerProperty p) {
		int top = p.getPossibleValues().stream().mapToInt(Integer::intValue).max().orElse(0);
		if (!"servings".equals(p.getName())) return top;
		Method m = MAX_SERVINGS.computeIfAbsent(block.getClass(), c -> {
			try {
				Method found = c.getMethod("getMaxServings");
				return found.getReturnType() == int.class ? found : NO_METHOD;
			} catch (NoSuchMethodException e) {
				return NO_METHOD;
			}
		});
		if (m == NO_METHOD) return top;
		try {
			return (Integer) m.invoke(block);
		} catch (ReflectiveOperationException | RuntimeException e) {
			return top;
		}
	}

	/** Removes the block and returns what it gives; null when it gives nothing (the block is then left). */
	private static List<ItemStack> take(Kind kind, BlockState state, ServerLevel level, BlockPos pos, Player player) {
		Block block = state.getBlock();
		List<ItemStack> out = new ArrayList<>();
		switch (kind) {
			case DISPLAY: {
				DisplayDelightPickup.Take t = DisplayDelightPickup.take(state);
				if (t == null) return null;
				level.setBlock(pos, t.after(), Block.UPDATE_ALL);
				out.add(t.stack());
				return out;
			}
			case FEAST:
			case CAKE: {
				ItemStack whole = block.getCloneItemStack(level, pos, state);
				if (whole.isEmpty()) whole = new ItemStack(block.asItem());
				if (whole.isEmpty()) return null;
				whole.setCount(1);
				if (SUPPLEMENTARIES_DOUBLE_CAKE.equals(block.getClass().getName())) whole.setCount(2);
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				out.add(whole);
				return out;
			}
			case STACK: {
				BlockEntity be = level.getBlockEntity(pos);
				out.addAll(Block.getDrops(state, level, pos, be, player, ItemStack.EMPTY));
				// a container block (Vinery's bottles) spills its contents on removal: collect those item entities
				AABB box = new AABB(pos).inflate(0.5);
				Set<ItemEntity> before = new HashSet<>(level.getEntitiesOfClass(ItemEntity.class, box));
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, box)) {
					if (before.contains(e) || !e.isAlive()) continue;
					out.add(e.getItem().copy());
					e.discard();
				}
				return out;
			}
			case AGING: {
				ItemStack wheel = block.getCloneItemStack(level, pos, state);
				if (wheel.isEmpty()) wheel = new ItemStack(block.asItem());
				if (wheel.isEmpty()) return null;
				wheel.setCount(1);
				IntegerProperty age = intProperty(block, "age");
				if (age != null && !state.getValue(age).equals(block.defaultBlockState().getValue(age))) {
					CompoundTag tag = new CompoundTag();
					tag.putString(age.getName(), age.getName(state.getValue(age)));
					wheel.getOrCreateTag().put(BlockItem.BLOCK_STATE_TAG, tag);
				}
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				out.add(wheel);
				return out;
			}
			case COASTER:
				return takeCoaster(state, level, pos);
			default:
				return null;
		}
	}

	/** Everything on a Brewin' coaster; the coaster stays (an invisible one is removed with its items). */
	@SuppressWarnings("unchecked")
	private static List<ItemStack> takeCoaster(BlockState state, ServerLevel level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		IntegerProperty size = intProperty(state.getBlock(), "size");
		if (be == null || size == null) return null;
		Method m = GET_ITEMS.computeIfAbsent(be.getClass(), c -> {
			try {
				return c.getMethod("getItems");
			} catch (NoSuchMethodException e) {
				return NO_METHOD;
			}
		});
		if (m == NO_METHOD) return null;
		List<ItemStack> items;
		try {
			items = (List<ItemStack>) m.invoke(be);
		} catch (ReflectiveOperationException | RuntimeException e) {
			return null;
		}
		List<ItemStack> out = new ArrayList<>();
		for (int i = 0; i < items.size(); i++) {
			if (!items.get(i).isEmpty()) out.add(items.get(i).copy());
			items.set(i, ItemStack.EMPTY);
		}
		be.setChanged();
		Property<?> invisible = state.getBlock().getStateDefinition().getProperty("invisible");
		boolean hidden = invisible instanceof BooleanProperty bp && state.getValue(bp);
		BlockState after = hidden ? Blocks.AIR.defaultBlockState() : state.setValue(size, 0);
		level.setBlock(pos, after, Block.UPDATE_ALL);
		if (!hidden) level.sendBlockUpdated(pos, state, after, Block.UPDATE_ALL);
		return out;
	}
}
