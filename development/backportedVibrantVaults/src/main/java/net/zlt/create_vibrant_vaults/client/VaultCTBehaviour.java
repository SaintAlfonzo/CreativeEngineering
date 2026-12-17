// SPDX-License-Identifier: GPL-3.0-only
// Derived from Create: Vibrant Vaults 0.2.0 ct/AbstractItemVaultCTBehaviour, AbstractVerticalItemVaultCTBehaviour and
// AllSpriteShifts (Copyright (c) 2024 ZLT, MIT; NOTICE-upstream-MIT.txt), themselves Create's ItemVaultCTBehaviour.
// Port change: one class for every kind, sprite shifts made per kind from VaultKind.sprite (same paths). Client only.
package net.zlt.create_vibrant_vaults.client;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.utility.Couple;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.zlt.create_vibrant_vaults.CreateVibrantVaults;
import net.zlt.create_vibrant_vaults.VaultKind;
import net.zlt.create_vibrant_vaults.block.VaultBlock;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

/** Connected textures of one kind: small sprites alone, medium (up to 2 wide) or large (3 wide) in a multiblock. */
public class VaultCTBehaviour extends ConnectedTextureBehaviour.Base {
	private final boolean vertical;
	private final Map<String, Couple<CTSpriteShiftEntry>> shifts = new HashMap<>();

	public VaultCTBehaviour(VaultKind kind) {
		this.vertical = kind.vertical();
		for (String face : kind.faces())
			shifts.put(face, Couple.createWithContext(medium -> CTSpriteShifter.getCT(AllCTTypes.RECTANGLE,
					CreateVibrantVaults.asResource(kind.sprite(face, "small")),
					CreateVibrantVaults.asResource(kind.sprite(face, medium ? "medium" : "large")))));
	}

	@Nullable
	private static Direction.Axis axis(BlockState state) {
		return state.getBlock() instanceof VaultBlock vault ? vault.vaultAxis(state) : null;
	}

	@Override
	public CTSpriteShiftEntry getShift(BlockState state, Direction direction, @Nullable TextureAtlasSprite sprite) {
		Direction.Axis axis = axis(state);
		if (axis == null)
			return null;
		boolean small = !((VaultBlock) state.getBlock()).isLargeVault(state);
		String face;
		if (vertical)
			face = direction.getAxis().isVertical() ? "top" : "side";
		else if (direction.getAxis() == axis)
			face = "front";
		else if (direction == Direction.UP)
			face = "top";
		else
			face = direction == Direction.DOWN ? "bottom" : "side";
		return shifts.get(face).get(small);
	}

	@Override
	protected Direction getUpDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
		if (vertical)
			return face.getAxis().isVertical() ? Direction.NORTH : Direction.UP;
		Direction.Axis axis = axis(state);
		boolean alongX = axis == Direction.Axis.X;
		if (face.getAxis().isVertical() && alongX)
			return super.getUpDirection(reader, pos, state, face).getClockWise();
		if (face.getAxis() == axis || face.getAxis().isVertical())
			return super.getUpDirection(reader, pos, state, face);
		return Direction.fromAxisAndDirection(axis, alongX ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
	}

	@Override
	protected Direction getRightDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
		if (vertical)
			return face.getAxis() == Direction.Axis.X ? Direction.SOUTH : Direction.WEST;
		Direction.Axis axis = axis(state);
		if (face.getAxis().isVertical() && axis == Direction.Axis.X)
			return super.getRightDirection(reader, pos, state, face).getClockWise();
		if (face.getAxis() == axis || face.getAxis().isVertical())
			return super.getRightDirection(reader, pos, state, face);
		return Direction.fromAxisAndDirection(Direction.Axis.Y, face.getAxisDirection());
	}

	@Override
	public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos, BlockPos otherPos, Direction face) {
		return state == other && ConnectivityHandler.isConnected(reader, pos, otherPos);
	}
}
