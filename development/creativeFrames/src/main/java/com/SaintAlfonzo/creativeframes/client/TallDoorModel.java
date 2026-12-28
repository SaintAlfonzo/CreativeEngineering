// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.CopycatRenderContext;
import com.copycatsplus.copycats.foundation.copycat.model.assembly.MutableCullFace;
import com.copycatsplus.copycats.foundation.copycat.model.forge.CopycatModelForge;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import xfacthd.framedblocks.api.util.FramedBlockData;

/**
 * A tall framed door of Dramatic Doors: framed while empty; once filled the inner block's border runs around the whole door
 * and not around each of its three parts, as on a copycat door (plan CF38).
 */
public final class TallDoorModel extends BakedModelWrapper<BakedModel> {

	private final BakedModel filled;

	public TallDoorModel(BakedModel framed) {
		super(framed);
		filled = CopycatModelCore.createModel(framed, new Filled());
	}

	/** The inner block, or null for none and for a fluid, which has no faces to join. */
	private static BlockState inner(ModelData data) {
		FramedBlockData frame = data.get(FramedBlockData.PROPERTY);
		BlockState camo = frame == null ? null : frame.getCamoState();
		return camo == null || camo.isAir() || camo.getBlock() instanceof LiquidBlock ? null : camo;
	}

	private static ModelData withInner(ModelData data, BlockState inner) {
		return data.derive().with(CopycatModelForge.MATERIALS_PROPERTY, Map.of(CopycatModelCore.MATERIAL_KEY, inner)).build();
	}

	@Override
	public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData blockEntity) {
		ModelData data = super.getModelData(level, pos, state, blockEntity);
		BlockState inner = inner(data);
		return inner == null ? data : withInner(data, inner);
	}

	@Override
	public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType layer) {
		BlockState inner = state == null || layer == null ? null : inner(data);
		if (inner == null) return super.getQuads(state, side, random, data, layer);
		return filled.getQuads(state, side, random, data.has(CopycatModelForge.MATERIALS_PROPERTY) ? data : withInner(data, inner), layer);
	}

	/** Joins the texture from its edges. Every part continues the pattern of the one below. */
	private static final class Filled extends CopycatModelCore {

		/** For each part from the bottom: start in the block, height, start in the texture. */
		private static final int[][] LOWER = {{0, 12, 0}, {12, 4, 4}}, MIDDLE = {{0, 4, 8}, {4, 8, 4}, {12, 4, 4}}, UPPER = {{0, 4, 8}, {4, 12, 4}};

		@Override
		public void emitCopycatQuads(String key, BlockState state, CopycatRenderContext context, BlockState material) {
			Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
			if (state.getValue(BlockStateProperties.OPEN)) {
				facing = state.getValue(BlockStateProperties.DOOR_HINGE) == DoorHingeSide.RIGHT ? facing.getCounterClockWise() : facing.getClockWise();
			}
			int turn = (int) facing.toYRot();
			int[][] strips = switch (third(state)) {
				case "lower" -> LOWER;
				case "middle" -> MIDDLE;
				default -> UPPER;
			};
			for (int i = 0; i < strips.length; i++) {
				int y = strips[i][0], height = strips[i][1], from = strips[i][2];
				// No faces between the strips and between the parts of the door
				int hidden = (i > 0 || strips != LOWER ? MutableCullFace.DOWN : 0) | (i < strips.length - 1 || strips != UPPER ? MutableCullFace.UP : 0);
				context.assemblePiece(t -> t.rotateY(turn), CopycatRenderContext.vec3(0, y, 0), CopycatRenderContext.aabb(16, height, 2).move(0, from, 0),
						CopycatRenderContext.cull(hidden | MutableCullFace.SOUTH));
				context.assemblePiece(t -> t.rotateY(turn), CopycatRenderContext.vec3(0, y, 2), CopycatRenderContext.aabb(16, height, 1).move(0, from, 15),
						CopycatRenderContext.cull(hidden | MutableCullFace.NORTH));
			}
		}

		/** Read by name: Dramatic Doors may be missing when this class loads. */
		private static String third(BlockState state) {
			Property<?> third = state.getBlock().getStateDefinition().getProperty("third");
			return third == null ? "upper" : state.getValue(third).toString();
		}
	}
}
