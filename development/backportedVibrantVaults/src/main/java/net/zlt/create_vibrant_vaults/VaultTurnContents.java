// SPDX-License-Identifier: GPL-3.0-only
// Port addition (mod-integration #245, ruling R108/D133 in plan_scratchpad_1214.md): a wrench turn keeps the vault's items.
package net.zlt.create_vibrant_vaults;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Each block of a Create vault multiblock holds its own share of the items ({@code getInventoryOfBlock}); the controller
 * only wraps them. A wrench turn that changes the block (lying to upright or back) runs {@code ItemVaultBlock.onRemove},
 * which drops that block's share. {@link #take} empties the share first and lists the other blocks of the multiblock;
 * {@link #giveBack} puts the items into those blocks, then into the turned block itself, and only what still does not
 * fit (nothing, as the turned block has the same room) onto the ground. Server side only.
 */
public final class VaultTurnContents {
	private VaultTurnContents() {}

	/** The items taken out of the turned block and the other blocks of its multiblock. */
	public record Carried(List<ItemStack> items, List<BlockPos> others) {}

	/** Empties the block at {@code pos}; null on the client, without a vault there, or when it holds nothing. */
	@Nullable
	public static Carried take(Level level, BlockPos pos) {
		if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof ItemVaultBlockEntity vault))
			return null;
		ItemStackHandler inv = vault.getInventoryOfBlock();
		List<ItemStack> items = new ArrayList<>();
		for (int slot = 0; slot < inv.getSlots(); slot++) {
			ItemStack stack = inv.getStackInSlot(slot);
			if (stack.isEmpty())
				continue;
			items.add(stack.copy());
			inv.setStackInSlot(slot, ItemStack.EMPTY);
		}
		if (items.isEmpty())
			return null;
		vault.setChanged();
		return new Carried(items, otherParts(level, pos, vault));
	}

	/**
	 * After the turn: into the other blocks first, then the block at {@code pos} (the turned one, or the old one when the
	 * turn did not happen: then everything goes back there, {@code before} still being the block).
	 */
	public static void giveBack(Level level, BlockPos pos, Block before, @Nullable Carried carried) {
		if (carried == null)
			return;
		List<ItemStack> left = carried.items();
		if (level.getBlockState(pos).getBlock() != before)
			for (BlockPos other : carried.others())
				left = insert(level, other, left);
		left = insert(level, pos, left);
		for (ItemStack stack : left)
			Block.popResource(level, pos, stack);
	}

	private static List<ItemStack> insert(Level level, BlockPos pos, List<ItemStack> items) {
		if (items.isEmpty() || !(level.getBlockEntity(pos) instanceof ItemVaultBlockEntity vault))
			return items;
		ItemStackHandler inv = vault.getInventoryOfBlock();
		List<ItemStack> left = new ArrayList<>();
		for (ItemStack stack : items) {
			ItemStack rest = ItemHandlerHelper.insertItemStacked(inv, stack, false);
			if (!rest.isEmpty())
				left.add(rest);
		}
		vault.setChanged();
		return left;
	}

	/** Every other block of the multiblock {@code vault} belongs to, walked as Create's ConnectivityHandler does. */
	private static List<BlockPos> otherParts(Level level, BlockPos pos, ItemVaultBlockEntity vault) {
		List<BlockPos> parts = new ArrayList<>();
		ItemVaultBlockEntity controller = vault.getControllerBE();
		if (controller == null)
			return parts;
		BlockPos origin = controller.getBlockPos();
		Direction.Axis axis = controller.getMainConnectionAxis();
		int height = controller.getHeight(), width = controller.getWidth();
		for (int y = 0; y < height; y++)
			for (int x = 0; x < width; x++)
				for (int z = 0; z < width; z++) {
					BlockPos at = switch (axis) {
						case X -> origin.offset(y, x, z);
						case Y -> origin.offset(x, y, z);
						case Z -> origin.offset(x, z, y);
					};
					if (at.equals(pos) || !(level.getBlockEntity(at) instanceof ItemVaultBlockEntity part)
							|| part.getType() != vault.getType() || !origin.equals(part.getController()))
						continue;
					parts.add(at);
				}
		return parts;
	}
}
