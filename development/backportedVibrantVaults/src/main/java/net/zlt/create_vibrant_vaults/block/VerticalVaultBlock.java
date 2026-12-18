// SPDX-License-Identifier: GPL-3.0-only
// Derived from Create: Vibrant Vaults 0.2.0 block/AbstractVerticalItemVaultBlock and the 51 upright blocks (by ZLT,
// MIT; NOTICE-upstream-MIT.txt). Port changes: PORT_NOTES.md section 3.
package net.zlt.create_vibrant_vaults.block;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.zlt.create_vibrant_vaults.VaultKind;

import javax.annotation.Nullable;

/** An upright vault or container: grows along y; one state property, {@code large}. */
public class VerticalVaultBlock extends VaultBlock {
	public VerticalVaultBlock(Properties properties, VaultKind kind) {
		super(properties, kind);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		// Only "large": no axis (ItemVaultBlock adds both; upstream's upright blocks skip it the same way).
		builder.add(LARGE);
	}

	@Nullable
	@Override
	public Direction.Axis vaultAxis(BlockState state) {
		return state.is(this) ? Direction.Axis.Y : null;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState();
	}

	/**
	 * Wrench on a side face: split the multiblock and become the lying block of the same shape and color (axis across
	 * the clicked face, as upstream). On the top or bottom nothing happens. The items stay ({@link VaultBlock#onWrenched}).
	 */
	@Override
	protected InteractionResult turn(BlockState state, UseOnContext context) {
		if (context.getClickedFace().getAxis().isVertical())
			return InteractionResult.PASS;
		if (context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ItemVaultBlockEntity vault) {
			ConnectivityHandler.splitMulti(vault);
			vault.removeController(true);
		}
		// ItemVaultBlock.onWrenched only acts on vertical faces, then runs IWrenchable's default with getRotatedBlockState.
		return super.turn(state.setValue(LARGE, false), context);
	}

	@Override
	public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
		Direction.Axis clicked = targetedFace.getAxis();
		if (clicked.isVertical())
			return originalState;
		BlockState lying = blockOrCreateVault(kind().turned()).defaultBlockState();
		return lying.hasProperty(HORIZONTAL_AXIS)
				? lying.setValue(HORIZONTAL_AXIS, clicked == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X)
				: lying;
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state;
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state;
	}
}
