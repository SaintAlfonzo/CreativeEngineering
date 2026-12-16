// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import java.util.List;
import java.util.Optional;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Create fan hooks for glass and the kiln (plan_item_physics_2.md P24, item-physics #17):
 * <ul>
 *   <li>Fan blasting a glass form into dirty shards gives {@code fanShardFactor} x its shard content (glass block 4,
 *       pane 1.5, shard 1), rounded at random, at least 1; the furnace and blast furnace recipes give 1.</li>
 *   <li>Fan smoking runs every Clayworks kiln recipe ({@code clayworks:baking}) when no smoking recipe matches.</li>
 * </ul>
 */
public final class FanGlass {

	private static final ResourceLocation DIRTY_SHARD = new ResourceLocation("quark", "dirty_shard");
	private static final ResourceLocation BAKING = new ResourceLocation("clayworks", "baking");
	private static final RecipeWrapper WRAPPER = new RecipeWrapper(new ItemStackHandler(1));
	private static RecipeType<?> baking;
	private static boolean bakingResolved;

	private FanGlass() {}

	/** Shard content of a glass form: a pane (IronBarsBlock covers glass panes) 1.5, other blocks 4, items 1. */
	static double shardContent(ItemStack input) {
		if (input.getItem() instanceof BlockItem bi) return bi.getBlock() instanceof IronBarsBlock ? 1.5 : 4.0;
		return 1.0;
	}

	/** Random rounding with a floor of 1 (pure, for the javac harness). */
	static int roll(double content, double factor, double r) {
		double want = content * factor;
		int n = (int) Math.floor(want);
		if (r < want - n) n++;
		return Math.max(1, n);
	}

	/** Rerolls the dirty shard count of a fan blasting result, per input item. */
	public static void blasted(ItemStack input, List<ItemStack> out, RandomSource random) {
		if (out == null || out.isEmpty()) return;
		double factor = AtmosphereConfig.ITEM_PHYSICS.fanShardFactor.get();
		double content = shardContent(input);
		for (ItemStack s : out) {
			if (!DIRTY_SHARD.equals(ForgeRegistries.ITEMS.getKey(s.getItem()))) continue;
			int per = s.getCount() / Math.max(1, input.getCount());
			if (per != 1) continue;   // not the 1-shard glass recipe
			int total = 0;
			for (int k = 0; k < input.getCount(); k++) total += roll(content, factor, random.nextDouble());
			s.setCount(total);
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static Optional<Recipe<?>> bakingRecipe(ItemStack stack, Level level) {
		if (!bakingResolved) {
			baking = ForgeRegistries.RECIPE_TYPES.getValue(BAKING);
			bakingResolved = true;
		}
		if (baking == null) return Optional.empty();
		WRAPPER.setItem(0, stack);
		return (Optional) level.getRecipeManager().getRecipeFor((RecipeType) baking, WRAPPER, level);
	}

	public static boolean canBake(ItemStack stack, Level level) {
		return bakingRecipe(stack, level).isPresent();
	}

	public static List<ItemStack> bake(ItemStack stack, Level level) {
		return bakingRecipe(stack, level).map(r -> RecipeApplier.applyRecipeOn(stack, r)).orElse(null);
	}
}
