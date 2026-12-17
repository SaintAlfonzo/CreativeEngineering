// SPDX-License-Identifier: GPL-3.0-only
// Derived from Create: Vibrant Vaults 0.2.0 block/entity/AbstractItemVaultBlockEntity and
// AbstractVerticalItemVaultBlockEntity (Copyright (c) 2024 ZLT, MIT; NOTICE-upstream-MIT.txt). Port changes
// (PORT_NOTES.md section 3): extends Create's ItemVaultBlockEntity, so Create's MountedStorage (contraptions, trains)
// takes it as a vault without upstream's mixin; overrides only what Create ties to its own vault block and type.
package net.zlt.create_vibrant_vaults.block;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;

/**
 * The block entity of every kind; each kind registers its own type of it, so ConnectivityHandler (which joins parts of
 * one type only) never joins two kinds. Inventory, NBT ("Controller", "Size", "Length", "Inventory"), ticking and the
 * connectivity search are Create's; this class replaces Create's lookups of {@code create:item_vault} with this
 * block entity's own type and axis.
 */
public class VaultBlockEntity extends ItemVaultBlockEntity {
	public VaultBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	/** Position of a part: {@code l} along the main axis, {@code a} and {@code b} across it (ConnectivityHandler's order). */
	static BlockPos partPos(BlockPos origin, Direction.Axis axis, int l, int a, int b) {
		return switch (axis) {
			case X -> origin.offset(l, a, b);
			case Y -> origin.offset(a, l, b);
			case Z -> origin.offset(a, b, l);
		};
	}

	@Override
	public void removeController(boolean keepContents) {
		if (level == null || level.isClientSide())
			return;
		updateConnectivity = true;
		controller = null;
		radius = 1;
		length = 1;
		BlockState state = getBlockState();
		// Create's version only resets "large" on create:item_vault
		if (state.getBlock() instanceof VaultBlock && state.getValue(VaultBlock.LARGE))
			level.setBlock(worldPosition, state.setValue(VaultBlock.LARGE, false), 22);
		itemCapability.invalidate();
		setChanged();
		sendData();
	}

	@Override
	public void notifyMultiUpdated() {
		BlockState state = getBlockState();
		if (level != null && state.getBlock() instanceof VaultBlock)
			level.setBlock(worldPosition, state.setValue(VaultBlock.LARGE, radius > 2), 6);
		itemCapability.invalidate();
		setChanged();
	}

	@Override
	protected void updateComparators() {
		if (level == null)
			return;
		ItemVaultBlockEntity controllerBE = getControllerBE();
		if (!(controllerBE instanceof VaultBlockEntity vault))
			return;
		level.blockEntityChanged(vault.worldPosition);
		Direction.Axis axis = vault.getMainConnectionAxis();
		for (int l = 0; l < vault.length; l++)
			for (int a = 0; a < vault.radius; a++)
				for (int b = 0; b < vault.radius; b++)
					level.updateNeighbourForOutputSignal(partPos(vault.worldPosition, axis, l, a, b), getBlockState().getBlock());
	}

	@Override
	public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
		// Create's initCapability is private and looks up parts of create:item_vault's type
		if (isItemHandlerCap(cap)) {
			initVaultCapability();
			return itemCapability.cast();
		}
		return super.getCapability(cap, side);
	}

	private void initVaultCapability() {
		if (itemCapability.isPresent())
			return;
		if (!isController()) {
			if (getControllerBE() instanceof VaultBlockEntity controllerBE) {
				controllerBE.initVaultCapability();
				itemCapability = controllerBE.itemCapability;
			}
			return;
		}
		if (level == null)
			return;
		Direction.Axis axis = getMainConnectionAxis();
		IItemHandlerModifiable[] invs = new IItemHandlerModifiable[length * radius * radius];
		for (int l = 0; l < length; l++)
			for (int a = 0; a < radius; a++)
				for (int b = 0; b < radius; b++) {
					VaultBlockEntity part = ConnectivityHandler.partAt(getType(), level, partPos(worldPosition, axis, l, a, b));
					invs[l * radius * radius + a * radius + b] = part != null ? part.inventory : new ItemStackHandler();
				}
		IItemHandler handler = new VersionedInventoryWrapper(new CombinedInvWrapper(invs));
		itemCapability = LazyOptional.of(() -> handler);
	}

	/** Lying: up to 3 wide and 3 times the width long; upright: the same with y as the long axis. */
	@Override
	public int getMaxLength(Direction.Axis longAxis, int width) {
		boolean upright = getMainConnectionAxis() == Direction.Axis.Y;
		return (longAxis == Direction.Axis.Y) == upright ? getMaxLength(width) : getMaxWidth();
	}
}
