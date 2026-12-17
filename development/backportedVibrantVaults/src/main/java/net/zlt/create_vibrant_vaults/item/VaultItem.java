// SPDX-License-Identifier: GPL-3.0-only
// Derived from Create: Vibrant Vaults 0.2.0 item/AbstractItemVaultItem and AbstractVerticalItemVaultItem (Copyright (c)
// 2024 ZLT, MIT; NOTICE-upstream-MIT.txt), themselves Create's ItemVaultItem. Port changes: one class for both
// orientations; the container tooltip (R94).
package net.zlt.create_vibrant_vaults.item;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.utility.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.zlt.create_vibrant_vaults.block.VaultBlock;
import net.zlt.create_vibrant_vaults.block.VaultBlockEntity;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Places a vault; placed against the end of a wider multiblock of the same kind it fills the whole cross-section, as
 * Create's vault item. Containers say "Acts as a Create vault" in their tooltip.
 */
public class VaultItem extends BlockItem {
	public static final String TOOLTIP_KEY = "tooltip.create_vibrant_vaults.acts_as_vault";

	public VaultItem(Block block, Properties properties) {
		super(block, properties);
	}

	private VaultBlock vault() {
		return (VaultBlock) getBlock();
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		if (vault().kind().shape().isContainer())
			tooltip.add(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
	}

	@Override
	public InteractionResult place(BlockPlaceContext context) {
		InteractionResult result = super.place(context);
		if (result.consumesAction())
			tryMultiPlace(context);
		return result;
	}

	@Override
	protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
		if (level.getServer() == null)
			return false;
		CompoundTag nbt = stack.getTagElement("BlockEntityTag");
		if (nbt != null) {
			nbt.remove("Length");
			nbt.remove("Size");
			nbt.remove("Controller");
			nbt.remove("LastKnownPos");
		}
		return super.updateCustomBlockEntityTag(pos, level, player, stack, state);
	}

	private void tryMultiPlace(BlockPlaceContext context) {
		Player player = context.getPlayer();
		if (player == null || player.isShiftKeyDown())
			return;
		Direction face = context.getClickedFace();
		ItemStack stack = context.getItemInHand();
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockPos placedOnPos = pos.relative(face.getOpposite());
		BlockState placedOn = level.getBlockState(placedOnPos);
		Direction.Axis axis = vault().vaultAxis(placedOn);
		if (axis == null || face.getAxis() != axis)
			return;
		VaultBlockEntity part = ConnectivityHandler.partAt(vault().getBlockEntityType(), level, placedOnPos);
		if (part == null)
			return;
		ItemVaultBlockEntity controller = part.getControllerBE();
		if (controller == null)
			return;
		int width = controller.getWidth();
		if (width == 1)
			return;

		Direction facing = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
		BlockPos start = face == facing.getOpposite()
				? controller.getBlockPos().relative(facing.getOpposite())
				: controller.getBlockPos().relative(facing, controller.getHeight());
		if (VecHelper.getCoordinate(start, axis) != VecHelper.getCoordinate(pos, axis))
			return;

		int toPlace = 0;
		for (int a = 0; a < width; a++)
			for (int b = 0; b < width; b++) {
				BlockState there = level.getBlockState(crossPos(start, axis, a, b));
				if (there.is(getBlock()))
					continue;
				if (!there.getMaterial().isReplaceable())
					return;
				toPlace++;
			}
		if (!player.isCreative() && stack.getCount() < toPlace)
			return;

		for (int a = 0; a < width; a++)
			for (int b = 0; b < width; b++) {
				BlockPos at = crossPos(start, axis, a, b);
				if (level.getBlockState(at).is(getBlock()))
					continue;
				player.getPersistentData().putBoolean("SilenceVaultSound", true);
				super.place(BlockPlaceContext.at(context, at, face));
				player.getPersistentData().remove("SilenceVaultSound");
			}
	}

	/** A position in the cross-section at {@code start}, as Create's vault item (x: y-z plane, z: x-y plane, y: x-z plane). */
	private static BlockPos crossPos(BlockPos start, Direction.Axis axis, int a, int b) {
		return switch (axis) {
			case X -> start.offset(0, a, b);
			case Z -> start.offset(a, b, 0);
			case Y -> start.offset(a, 0, b);
		};
	}
}
