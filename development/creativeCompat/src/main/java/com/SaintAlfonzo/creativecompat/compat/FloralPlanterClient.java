// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.mojang.math.Transformation;
import com.mojang.math.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.data.ModelData;

/**
 * Draws the plants inside a {@link FloralPlanterBlock} the way Supplementaries' flower box does (FlowerBoxBakedModel): a
 * plant with a special flower box model ({@link PlantBoxModels#specialModel}) at full size, any other as its own block
 * model at {@link #SCALE}, {@link #SPACING} apart, standing on the planter's soil. Tint indices move up by 1000 for each
 * place and go to the plant's own color handler.
 */
final class FloralPlanterClient {

	private static final float SCALE = 0.625f;
	private static final float SPACING = 5 / 16f;
	/** Soil height in the models: {@code floral_planter} and {@code floral_planter_extended} (a plant on top). */
	private static final float SOIL = 14 / 16f;
	private static final float SOIL_EXTENDED = 1f;
	private static final int TINT_STEP = 1000;

	private FloralPlanterClient() {}

	static void onBakingCompleted(ModelEvent.BakingCompleted event) {
		Map<ResourceLocation, BakedModel> models = event.getModels();
		for (BlockState state : FloralPlanter.BLOCK.get().getStateDefinition().getPossibleStates()) {
			ResourceLocation location = BlockModelShaper.stateToModelLocation(state);
			BakedModel base = models.get(location);
			if (base == null || base instanceof Wrapped) continue;
			models.put(location, new Wrapped(base, state));
		}
	}

	static void onBlockColors(RegisterColorHandlersEvent.Block event) {
		event.register((state, level, pos, tint) -> {
			int place = tint / TINT_STEP - 1;
			if (place < 0 || place >= FloralPlanterBlock.PLACES || level == null || pos == null) return -1;
			if (!(level.getBlockEntity(pos) instanceof FloralPlanterBlockEntity planter)) return -1;
			List<Block> plants = planter.getModelData().get(FloralPlanterBlockEntity.PLANTS);
			Block plant = plants == null ? null : plants.get(place);
			return plant == null ? -1
					: Minecraft.getInstance().getBlockColors().getColor(plant.defaultBlockState(), level, pos, tint % TINT_STEP);
		}, FloralPlanter.BLOCK.get());
	}

	/** Where a place is along x and z, from the block's middle: place 0 is on the left of a planter facing north (west). */
	static float[] offset(Direction facing, int place) {
		float along = (place - 1) * SPACING;
		return switch (facing) {
			case EAST -> new float[]{0, along};
			case SOUTH -> new float[]{-along, 0};
			case WEST -> new float[]{0, -along};
			default -> new float[]{along, 0};
		};
	}

	private record Key(Block plant, int place, @Nullable RenderType renderType) {}

	private static final class Wrapped extends BakedModelWrapper<BakedModel> {

		private final Direction facing;
		private final float soil;
		private final Map<Key, List<BakedQuad>> cache = new ConcurrentHashMap<>();

		Wrapped(BakedModel base, BlockState state) {
			super(base);
			this.facing = state.getValue(FloralPlanterBlock.FACING);
			this.soil = state.getValue(BlockStateProperties.EXTENDED) ? SOIL_EXTENDED : SOIL;
		}

		@Override
		public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
			ChunkRenderTypeSet out = super.getRenderTypes(state, rand, data);
			List<Block> plants = data.get(FloralPlanterBlockEntity.PLANTS);
			if (plants == null) return out;
			for (Block plant : plants) {
				if (plant == null) continue;
				out = ChunkRenderTypeSet.union(out, model(plant).getRenderTypes(plant.defaultBlockState(), rand, ModelData.EMPTY));
			}
			return out;
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
				ModelData data, @Nullable RenderType renderType) {
			List<BakedQuad> own = super.getQuads(state, side, rand, data, renderType);
			List<Block> plants = side == null ? data.get(FloralPlanterBlockEntity.PLANTS) : null;
			if (plants == null) return own;
			List<BakedQuad> out = new ArrayList<>(own);
			for (int i = 0; i < plants.size(); i++) {
				if (plants.get(i) != null) out.addAll(cache.computeIfAbsent(new Key(plants.get(i), i, renderType), this::build));
			}
			return out;
		}

		private static BakedModel model(Block plant) {
			ResourceLocation special = PlantBoxModels.specialModel(plant.asItem());
			Minecraft mc = Minecraft.getInstance();
			return special != null ? mc.getModelManager().getModel(special)
					: mc.getBlockRenderer().getBlockModel(plant.defaultBlockState());
		}

		private List<BakedQuad> build(Key key) {
			BlockState plant = key.plant.defaultBlockState();
			BakedModel model = model(key.plant);
			RandomSource random = RandomSource.create(42L);
			if (key.renderType != null && !model.getRenderTypes(plant, random, ModelData.EMPTY).contains(key.renderType)) {
				return List.of();
			}
			float[] at = offset(facing, key.place);
			boolean special = PlantBoxModels.specialModel(key.plant.asItem()) != null;
			float edge = special ? 0 : (1 - SCALE) / 2;
			IQuadTransformer move = QuadTransformers.applying(new Transformation(new Vector3f(at[0] + edge, soil, at[1] + edge), null,
					special ? null : new Vector3f(SCALE, SCALE, SCALE), null));
			List<BakedQuad> out = new ArrayList<>();
			Direction[] sides = Direction.values();
			for (int i = 0; i <= sides.length; i++) {
				random.setSeed(42L);
				for (BakedQuad quad : model.getQuads(plant, i < sides.length ? sides[i] : null, random, ModelData.EMPTY, key.renderType)) {
					BakedQuad moved = move.process(quad);
					int tint = moved.getTintIndex() >= 0 ? moved.getTintIndex() + TINT_STEP * (key.place + 1) : -1;
					out.add(new BakedQuad(moved.getVertices(), tint, quad.getDirection(), moved.getSprite(), moved.isShade()));
				}
			}
			return List.copyOf(out);
		}
	}
}
