// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirtPathBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Snow on a dirt path or farmland (CS-170, row mod-integration #128; plan_cold_sweat.md 11.7), client, at model bake:
 * those blocks are 15/16 high, so a snow layer above them would float 1/16 over the ground. The single snow layer model
 * (only 1 layer, CS-213) gets a second layer drawn 1 layer (2/16) lower, filling the gap: it renders as 2, one at normal height
 * and one reaching down into the path's missing pixel. The snow's own bottom face is dropped there (the filler's bottom
 * stands in). The block, its shape and what breaking it leaves are unchanged; no new art.
 */
@Mod.EventBusSubscriber(modid = CreativeAtmosphere.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SnowGapModels {

	static final ModelProperty<Boolean> GAP = new ModelProperty<>();
	/** One snow layer, blocks. */
	static final float DROP = 2.0F / 16.0F;

	private SnowGapModels() {}

	@SubscribeEvent
	public static void onBakingCompleted(ModelEvent.BakingCompleted event) {
		Map<ResourceLocation, BakedModel> models = event.getModels();
		BlockState first = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1);
		BakedModel one = models.get(BlockModelShaper.stateToModelLocation(first));
		if (one == null) return;
		List<BakedQuad> filler = new ArrayList<>();
		RandomSource rand = RandomSource.create(42L);
		for (Direction d : Direction.values()) add(filler, one.getQuads(first, d, rand, ModelData.EMPTY, null));
		add(filler, one.getQuads(first, null, rand, ModelData.EMPTY, null));
		for (BlockState state : Blocks.SNOW.getStateDefinition().getPossibleStates()) {
			if (state.getValue(SnowLayerBlock.LAYERS) != 1) continue; // the filler goes under a single layer only (CS-213)
			ResourceLocation location = BlockModelShaper.stateToModelLocation(state);
			BakedModel base = models.get(location);
			if (base == null || base instanceof Gap) continue;
			models.put(location, new Gap(base, filler));
		}
	}

	private static void add(List<BakedQuad> to, List<BakedQuad> quads) {
		for (BakedQuad q : quads) {
			if (q.getDirection() != Direction.UP) to.add(lowered(q));
		}
	}

	/** The quad moved {@link #DROP} down. */
	static BakedQuad lowered(BakedQuad quad) {
		int[] v = quad.getVertices().clone();
		for (int i = 0; i < 4; i++) {
			int at = i * IQuadTransformer.STRIDE + IQuadTransformer.POSITION + 1;
			v[at] = Float.floatToRawIntBits(Float.intBitsToFloat(v[at]) - DROP);
		}
		return new BakedQuad(v, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
	}

	/** Snow resting on a 15/16 block: a dirt path or farmland (modded subclasses too). */
	static boolean onShortBlock(BlockState below) {
		Block b = below.getBlock();
		return b instanceof DirtPathBlock || b instanceof FarmBlock;
	}

	private static final class Gap extends BakedModelWrapper<BakedModel> {
		private final List<BakedQuad> filler;

		Gap(BakedModel base, List<BakedQuad> filler) {
			super(base);
			this.filler = filler;
		}

		@Override
		public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
			ModelData d = super.getModelData(level, pos, state, data);
			if (!onShortBlock(level.getBlockState(pos.below()))) return d;
			return d.derive().with(GAP, Boolean.TRUE).build();
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data,
				@Nullable RenderType renderType) {
			List<BakedQuad> base = super.getQuads(state, side, rand, data, renderType);
			if (!Boolean.TRUE.equals(data.get(GAP))) return base;
			if (side == Direction.DOWN) return List.of();
			if (side != null) return base;
			List<BakedQuad> out = new ArrayList<>(base.size() + filler.size());
			for (BakedQuad q : base) {
				if (q.getDirection() != Direction.DOWN) out.add(q);
			}
			out.addAll(filler);
			return out;
		}
	}
}
