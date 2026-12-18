// SPDX-License-Identifier: GPL-3.0-only
// Derived from Create: Vibrant Vaults 0.2.0 block/AbstractItemVaultBlock and the 50 lying per-color blocks (by ZLT,
// MIT; NOTICE-upstream-MIT.txt). Port changes (PORT_NOTES.md section 3): extends Create's ItemVaultBlock, so
// Create's movement check (BlockMovementChecks: "instanceof ItemVaultBlock") and drop code cover it without upstream's
// mixins; one class for every kind.
package net.zlt.create_vibrant_vaults.block;

import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.zlt.create_vibrant_vaults.VaultKind;
import net.zlt.create_vibrant_vaults.VaultTurnContents;

import javax.annotation.Nullable;

/**
 * A lying colored item vault or (basic) shipping container: a Create item vault that joins only blocks of its own kind
 * (its own block entity type, {@link VaultBlocks#blockEntityType}). States: {@code axis} (x, z) and {@code large}, as
 * Create's vault. Upright kinds use {@link VerticalVaultBlock}.
 */
public class VaultBlock extends ItemVaultBlock {
	private final VaultKind kind;

	public VaultBlock(Properties properties, VaultKind kind) {
		super(properties);
		this.kind = kind;
	}

	public VaultKind kind() {
		return kind;
	}

	/** The axis the multiblock grows along: the state's horizontal axis; null when the state is not this block. */
	@Nullable
	public Direction.Axis vaultAxis(BlockState state) {
		return state.is(this) ? state.getValue(HORIZONTAL_AXIS) : null;
	}

	public boolean isLargeVault(BlockState state) {
		return state.is(this) && state.getValue(LARGE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		// As Create's vault: placed against the same block (same kind), take its axis unless sneaking.
		if (context.getPlayer() == null || !context.getPlayer().isShiftKeyDown()) {
			BlockState placedOn = context.getLevel().getBlockState(context.getClickedPos().relative(context.getClickedFace().getOpposite()));
			Direction.Axis preferred = vaultAxis(placedOn);
			if (preferred != null)
				return defaultBlockState().setValue(HORIZONTAL_AXIS, preferred);
		}
		return defaultBlockState().setValue(HORIZONTAL_AXIS, context.getHorizontalDirection().getAxis());
	}

	/**
	 * Wrench. A turn into another block (lying to upright or back) keeps this block's items: they go into the other
	 * blocks of the multiblock, the rest into the turned block (VaultTurnContents; mod-integration #245, R108/D133).
	 * The turn itself is {@link #turn}.
	 */
	@Override
	public final InteractionResult onWrenched(BlockState state, UseOnContext context) {
		if (getRotatedBlockState(state, context.getClickedFace()).getBlock() == state.getBlock())
			return turn(state, context);
		VaultTurnContents.Carried carried = VaultTurnContents.take(context.getLevel(), context.getClickedPos());
		InteractionResult result = turn(state, context);
		VaultTurnContents.giveBack(context.getLevel(), context.getClickedPos(), state.getBlock(), carried);
		return result;
	}

	/** The wrench turn as Create's vault does it. */
	protected InteractionResult turn(BlockState state, UseOnContext context) {
		return super.onWrenched(state, context);
	}

	/**
	 * Wrench, as upstream: on the top or bottom the axis turns (Create's vault does the same; ItemVaultBlock.onWrenched
	 * splits the multiblock first); on a long side the block becomes the upright one of its shape and color.
	 */
	@Override
	public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
		Direction.Axis axis = originalState.getValue(HORIZONTAL_AXIS);
		if (targetedFace.getAxis().isVertical())
			return originalState.setValue(HORIZONTAL_AXIS, axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
		if (targetedFace.getAxis() != axis)
			return VaultBlocks.block(kind.turned()).defaultBlockState();
		return originalState;
	}

	@Override
	public BlockEntityType<? extends ItemVaultBlockEntity> getBlockEntityType() {
		return VaultBlocks.blockEntityType(kind);
	}

	/** The block of {@code kind}, or Create's item vault for the lying undyed item vault (null kind). */
	static Block blockOrCreateVault(@Nullable VaultKind kind) {
		return kind == null ? com.simibubi.create.AllBlocks.ITEM_VAULT.get() : VaultBlocks.block(kind);
	}
}
