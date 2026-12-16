// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Client half of the Snow! Real Magic fold-in (snow_real_magic.md 4c, rulings R11 and R19), called from
 * {@code mixin.SrmRenderMixin} inside SRM's render hook (its vanilla and Rubidium chunk paths both end there).
 * <ul>
 *   <li>R11, overlay always on: SRM draws its snow-drip sides ({@code snowrealmagic:block/overlay}, the author's
 *       texture) on the block under a snowy plant only after an empty-hand toggle click. Here every snowy plant draws
 *       them, and plain snow layers are routed through the same hook to draw them too. Plain snow is drawn in the
 *       solid pass as before; the drip sides go to the cutout-mipped pass, so plain snow is also put in that pass
 *       ({@link #setup}). No drip sides over another snow layer or over a block with SRM's {@code snowy} property
 *       (snowy grass already shows snow on its sides), the same blocks SRM's own toggle skips.</li>
 *   <li>R19, snowy look off: the held block drawn with its plain model, the snow layer kept, no snowy variant, drip
 *       sides or snow cap.</li>
 * </ul>
 * Every SRM type stays in this class, loaded only from SRM's own client classes.
 */
public final class SnowRealMagicClient {

	private SnowRealMagicClient() {}

	/** Plain snow layers also render in the cutout-mipped pass, where the drip sides are drawn. Client setup. */
	@SuppressWarnings("deprecation")
	public static void setup() {
		RenderType solid = RenderType.solid(), cutout = RenderType.cutoutMipped();
		ItemBlockRenderTypes.setRenderLayer(Blocks.SNOW, type -> type == solid || type == cutout);
	}

	/** Plain snow layers go through SRM's render hook (R11). */
	public static boolean drawsPlainSnow(BlockState state) {
		return state.getBlock() == Blocks.SNOW;
	}

	/** True: drawn, false: nothing drawn, null: SRM draws as it would. */
	@Nullable
	public static Boolean render(BlockAndTintGetter world, BlockPos pos, BlockState state, BlockState camo,
								 snownee.snow.block.entity.SnowBlockEntity.Options options, @Nullable RenderType layer,
								 Supplier<RandomSource> random, boolean cullSides, snownee.snow.client.RenderAPI api) {
		if (state.getBlock() == Blocks.SNOW) return plainSnow(world, pos, state, layer, random, cullSides, api);
		if (HELD_DRAW.get()) return null;
		if (snownee.snow.CoreModule.SLAB.is(state) && SrmHeldSnow.isTopSlab(world, pos, state)) {
			return topSlab(world, pos, state, camo, layer, random, cullSides, api);
		}
		if (options instanceof SrmLookFlag flag && flag.creativecompat$lookOff()) {
			return lookOff(world, pos, state, camo, options, layer, random, cullSides, api);
		}
		if (snownee.snow.CoreModule.STAIRS.is(state) && SrmHeldSnow.layers(world, pos, state) > 1) {
			return stairs(world, pos, state, camo, options, layer, random, cullSides, api);
		}
		if (snownee.snow.CoreModule.TILE_BLOCK.is(state)) {
			boolean drip = dripUnder(world, pos);
			if (options.renderOverlay != drip) {
				// the same render with the drip sides as R11 wants (a copy: the block entity keeps SRM's own flag)
				snownee.snow.block.entity.SnowBlockEntity.Options copy = new snownee.snow.block.entity.SnowBlockEntity.Options();
				copy.update(drip, options.renderBottom);
				return snownee.snow.client.SnowClient.renderHook(world, pos, state, camo, copy, layer, random, cullSides, api);
			}
		}
		return null;
	}

	/** Set while {@link #stairs} lets SRM draw its own part, so the hook leaves that call to SRM. */
	private static final ThreadLocal<Boolean> HELD_DRAW = ThreadLocal.withInitial(() -> false);
	/** Clipped snow models per held stairs state and layer count; rebuilt when the snow model changes (reload). */
	private static final java.util.Map<BlockState, ClippedModel[]> STAIRS_SNOW = new java.util.concurrent.ConcurrentHashMap<>();

	/**
	 * A top slab holding snow under it (CS-161): the top slab and a vanilla snow layer of that height on the floor; no
	 * drip sides or snow cap (the slab's top is bare).
	 */
	private static boolean topSlab(BlockAndTintGetter world, BlockPos pos, BlockState state, BlockState camo,
								   @Nullable RenderType layer, Supplier<RandomSource> random, boolean cullSides,
								   snownee.snow.client.RenderAPI api) {
		boolean drawn = false;
		if (!camo.isAir() && camo.getRenderShape() == RenderShape.MODEL) {
			drawn = api.translateYAndRender(world, camo, pos, layer, random, cullSides, model(camo), 0.0);
		}
		if (layer == null || layer == RenderType.solid()) {
			BlockState snow = snowState(SrmHeldSnow.layers(world, pos, state));
			if (snow != null) drawn |= api.translateYAndRender(world, snow, pos, layer, random, false, model(snow), 0.0);
		}
		return drawn;
	}

	/**
	 * Stairs holding 2 to 4 layers (CS-161): SRM draws the stairs and its snow cap (the drip look kept), then a vanilla
	 * snow layer of that height is drawn on the lower step, cut to the space the upper step leaves free.
	 */
	private static boolean stairs(BlockAndTintGetter world, BlockPos pos, BlockState state, BlockState camo,
								  snownee.snow.block.entity.SnowBlockEntity.Options options, @Nullable RenderType layer,
								  Supplier<RandomSource> random, boolean cullSides, snownee.snow.client.RenderAPI api) {
		boolean drawn;
		HELD_DRAW.set(true);
		try {
			drawn = snownee.snow.client.SnowClient.renderHook(world, pos, state, camo, options, layer, random, cullSides, api);
		} finally {
			HELD_DRAW.set(false);
		}
		if (layer == null || layer == RenderType.solid()) {
			int n = Math.min(SrmHeldSnow.layers(world, pos, state), SrmHeldSnow.STAIRS_MAX);
			BlockState snow = snowState(n);
			if (snow != null && !camo.isAir()) {
				BakedModel snowModel = model(snow);
				ClippedModel[] cached = STAIRS_SNOW.computeIfAbsent(camo, c -> new ClippedModel[SrmHeldSnow.STAIRS_MAX + 1]);
				ClippedModel clipped = cached[n];
				if (clipped == null || clipped.delegate != snowModel) {
					clipped = new ClippedModel(snowModel, freeAboveStep(camo));
					cached[n] = clipped;
				}
				drawn |= api.translateYAndRender(world, snow, pos, layer, random, false, clipped, 0.5);
			}
		}
		return drawn;
	}

	/** The top half the stairs leave free, moved down half a block (the snow model is drawn half a block up). */
	private static java.util.List<net.minecraft.world.phys.AABB> freeAboveStep(BlockState stairs) {
		net.minecraft.world.phys.shapes.VoxelShape shape = stairs.getShape(
				net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
		net.minecraft.world.phys.shapes.VoxelShape free = net.minecraft.world.phys.shapes.Shapes.join(
				net.minecraft.world.phys.shapes.Shapes.box(0, 0.5, 0, 1, 1, 1), shape,
				net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST);
		java.util.List<net.minecraft.world.phys.AABB> out = new java.util.ArrayList<>();
		for (net.minecraft.world.phys.AABB box : free.toAabbs()) out.add(box.move(0, -0.5, 0));
		return out;
	}

	@Nullable
	private static BlockState snowState(int layers) {
		if (layers <= 0) return null;
		return Blocks.SNOW.defaultBlockState().setValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS,
				Math.min(layers, net.minecraft.world.level.block.SnowLayerBlock.MAX_HEIGHT));
	}

	/**
	 * Blocks that never get drip sides under a snow layer (snow blocks, powder snow; {@code mod-integration #60},
	 * SNOW-D2): {@code #creativeatmosphere:no_snow_drip}, holding {@code #minecraft:snow}.
	 */
	public static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> NO_SNOW_DRIP =
			net.minecraft.tags.BlockTags.create(new net.minecraft.resources.ResourceLocation(
					com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere.MOD_ID, "no_snow_drip"));

	/**
	 * The drip sides belong on the block under a snow layer at {@code pos}, and one of its four sides can be seen (SRM
	 * draws the sides unculled, so flat snowfields would otherwise add hidden faces under every layer).
	 */
	static boolean dripUnder(BlockAndTintGetter world, BlockPos pos) {
		BlockPos under = pos.below();
		BlockState below = world.getBlockState(under);
		if (below.isAir() || below.getBlock() instanceof net.minecraft.world.level.block.SnowLayerBlock
				|| below.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.SNOWY)
				|| below.is(NO_SNOW_DRIP)) {
			return false;
		}
		for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
			BlockPos n = under.relative(side);
			if (!world.getBlockState(n).isSolidRender(world, n)) return true;
		}
		return false;
	}

	private static boolean plainSnow(BlockAndTintGetter world, BlockPos pos, BlockState state, @Nullable RenderType layer,
									 Supplier<RandomSource> random, boolean cullSides, snownee.snow.client.RenderAPI api) {
		boolean drawn = false;
		if (layer == null || layer == RenderType.solid()) {
			drawn = api.translateYAndRender(world, state, pos, layer, random, cullSides, model(state), 0.0);
		}
		if ((layer == null || layer == RenderType.cutoutMipped()) && dripUnder(world, pos)) {
			try {
				drawn |= api.translateYAndRender(world, snownee.snow.CoreModule.TILE_BLOCK.defaultBlockState(), pos.below(),
						layer, random, cullSides, overlayModel(), -1.0);
			} catch (Throwable t) {
				HookFaults.once("SnowRealMagicClient#drip", t);
			}
		}
		return drawn;
	}

	private static boolean lookOff(BlockAndTintGetter world, BlockPos pos, BlockState state, BlockState camo,
								   snownee.snow.block.entity.SnowBlockEntity.Options options, @Nullable RenderType layer,
								   Supplier<RandomSource> random, boolean cullSides, snownee.snow.client.RenderAPI api) {
		boolean solidPass = layer == null || layer == RenderType.solid();
		if (solidPass && state.getBlock() instanceof snownee.snow.block.WatcherSnowVariant watcher) {
			watcher.updateOptions(state, world, pos, options);
		}
		boolean drawn = false;
		if (!camo.isAir() && camo.getRenderShape() == RenderShape.MODEL) {
			double y = camo.is(snownee.snow.CoreModule.OFFSET_Y) ? 0.101 : 0.0;
			drawn = api.translateYAndRender(world, camo, pos, layer, random, cullSides, model(camo), y);
		}
		if (options.renderBottom && solidPass && state.getBlock() instanceof snownee.snow.block.SnowVariant variant) {
			BlockState snow = variant.getSnowState(state, world, pos);
			if (!snow.isAir()) {
				double y = snownee.snow.CoreModule.SLAB.is(state) ? 0.5 : 0.0;
				drawn |= api.translateYAndRender(world, snow, pos, layer, random, cullSides, model(snow), y);
			}
		}
		return drawn;
	}

	private static BakedModel model(BlockState state) {
		return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
	}

	private static BakedModel overlayModel() {
		BakedModel cached = snownee.snow.client.SnowClient.cachedOverlayModel;
		if (cached == null) {
			cached = Minecraft.getInstance().getModelManager().getModel(snownee.snow.client.SnowClient.OVERLAY_MODEL);
			snownee.snow.client.SnowClient.cachedOverlayModel = cached;
		}
		return cached;
	}
}
