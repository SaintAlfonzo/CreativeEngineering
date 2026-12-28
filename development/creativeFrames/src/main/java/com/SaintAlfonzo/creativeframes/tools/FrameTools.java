// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.tools;

import com.SaintAlfonzo.creativeframes.FramesConfig;
import com.copycatsplus.copycats.content.copycat.vertical_stairs.CopycatVerticalStairBlock;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.simibubi.create.AllItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.api.util.Utils;

/**
 * Which item does which job on framed blocks (plan CF23, CF48): the Create wrench takes over from the Framed Wrench, the
 * Engineer's Hammer from the Framed Hammer, the Engineer's Screwdriver from the Framed Screwdriver. The three old tools
 * keep working for whoever still has one.
 */
public final class FrameTools {

	private static final ResourceLocation HAMMER = new ResourceLocation("immersiveengineering", "hammer");
	private static final ResourceLocation SCREWDRIVER = new ResourceLocation("immersiveengineering", "screwdriver");

	private FrameTools() {}

	public static boolean on() {
		return FramesConfig.TOOLS.get();
	}

	private static boolean isId(ItemStack stack, ResourceLocation id) {
		return !stack.isEmpty() && id.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()));
	}

	public static boolean engineersHammer(ItemStack stack) {
		return isId(stack, HAMMER);
	}

	public static boolean engineersScrewdriver(ItemStack stack) {
		return isId(stack, SCREWDRIVER);
	}

	public static boolean hammer(ItemStack stack) {
		return engineersHammer(stack) || stack.is(Utils.FRAMED_HAMMER.get());
	}

	public static boolean screwdriver(ItemStack stack) {
		return engineersScrewdriver(stack) || stack.is(Utils.FRAMED_SCREWDRIVER.get());
	}

	/** Any wrench. The Engineer's Hammer is in the wrench tag as well, but takes the inner block out instead. */
	public static boolean wrench(ItemStack stack) {
		return stack.is(Utils.WRENCH) && !engineersHammer(stack);
	}

	/** The framed tool this item stands for, or the item itself. FramedBlocks' own tests for its tools go through this. */
	public static Item asFramed(ItemStack stack) {
		Item item = stack.getItem();
		if (!on()) return item;
		if (AllItems.WRENCH.isIn(stack)) return Utils.FRAMED_WRENCH.get();
		if (engineersHammer(stack)) return Utils.FRAMED_HAMMER.get();
		if (engineersScrewdriver(stack)) return Utils.FRAMED_SCREWDRIVER.get();
		return item;
	}

	/** {@code stack.is(item)}, true as well for the tool that took the item over. */
	public static boolean is(ItemStack stack, Item item) {
		return stack.is(item) || asFramed(stack) == item;
	}

	/** Copycat shapes that change with their neighbors, so the Framed Key can lock them. */
	public static boolean lockable(Block block) {
		return block instanceof ICopycatBlock && (connects(block) || block instanceof StairBlock || block instanceof CopycatVerticalStairBlock);
	}

	/** Fence, wall and pane: their state is nothing but connections. */
	static boolean connects(Block block) {
		return block instanceof FenceBlock || block instanceof WallBlock || block instanceof IronBarsBlock;
	}

	/** A pickaxe that can mine obsidian takes a Framed Reinforcement off, as in FramedBlocks. */
	static boolean takesReinforcement(ItemStack stack) {
		return stack.canPerformAction(ToolActions.PICKAXE_DIG) && stack.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState());
	}
}
