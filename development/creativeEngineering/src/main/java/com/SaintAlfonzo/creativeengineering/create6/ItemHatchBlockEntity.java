// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.utility.AngleHelper;
import com.simibubi.create.foundation.utility.VecHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Holds the filter of an item hatch (#223). From Create 6's ItemHatchBlockEntity and HatchFilterSlot (MIT). */
public final class ItemHatchBlockEntity extends SmartBlockEntity {

	ItemHatchBlockEntity(BlockPos pos, BlockState state) {
		super(Create6Parts.ITEM_HATCH_ENTITY.get(), pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(new FilteringBehaviour(this, new FilterSlot()));
	}

	/** On the slope of the door. */
	private static final class FilterSlot extends ValueBoxTransform {
		@Override
		public Vec3 getLocalOffset(BlockState state) {
			return VecHelper.rotateCentered(VecHelper.voxelSpace(8, 5.15, 9.5), angle(state), Direction.Axis.Y);
		}

		@Override
		public void rotate(BlockState state, PoseStack ms) {
			ms.mulPose(Vector3f.YP.rotationDegrees(angle(state)));
			ms.mulPose(Vector3f.XP.rotationDegrees(-45));
		}

		@Override
		public boolean testHit(BlockState state, Vec3 localHit) {
			return localHit.distanceTo(getLocalOffset(state).subtract(0, 0.125, 0)) < scale / 2;
		}

		@Override
		public float getScale() {
			return super.getScale() * 0.965F;
		}

		private static float angle(BlockState state) {
			return AngleHelper.horizontalAngle(state.getValue(ItemHatchBlock.FACING));
		}
	}
}
