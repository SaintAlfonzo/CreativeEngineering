package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativecommon.effect.SteadyRules;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Purely visual soul-sand-style sinking. Soul sand's real sink is its 14/16 collision box; this
 * leaves collision alone and draws the camera and entity models lower while they stand on a full
 * block in {@link #SINKING} (kubejs blocktags.js: BlockRunner's soft, dust, spongy and
 * very_sticky tiers). Movement, hitboxes, mob AI and spawning are untouched.
 *
 * <p>The depth is worked out at the entity's previous-tick and current-tick positions and blended
 * by partial tick, just like the rendered position itself. A real sink is part of the position, so
 * landing on, stepping onto or stepping off a sinking block eases in over one tick the same way.
 *
 * <p>The block that actually holds the feet decides, not just the one under the center, and a
 * sinking block with a real sink of its own (honey, mud) only adds what is left of the depth, so
 * walking from one sunken block to another keeps a steady eye height. Dropped items lie on top
 * at their real height unless the block is in {@link #HIDES_ITEMS}.
 *
 * <p>Surface layers ({@link SurfaceLayers}: sand, ash, salt, sawdust, fodder) sink the same depth at every layer
 * count, measured from the layer's top.
 *
 * <p>Framed / copycat blocks (full ones) sink like their camo, the newest one in a hybrid
 * ({@link CamoSpeed#camo}), when AtmosphereConfig {@code [surface.sinking] copyCamo} is on.
 *
 * <p>Used by {@code mixin/CameraSinkMixin} and {@code mixin/EntitySinkRenderMixin}. Riders sink
 * with their mount. A steady one ({@link SteadyRules}) does not sink; a client knows that only of its own player.
 */
public final class SinkingRender {

	private SinkingRender() {}

	public static final TagKey<Block> SINKING = BlockTags.create(
			new ResourceLocation(CreativeAtmosphere.MOD_ID, "sinking"));

	/**
	 * Blocks that swallow dropped items: an item lying on one of these sinks like any other entity.
	 * Everywhere else items are drawn on top of the block at their real position (the default), so
	 * ItemPhysic's flat-lying items stay visible. Only matters for blocks that also sink.
	 */
	public static final TagKey<Block> HIDES_ITEMS = BlockTags.create(
			new ResourceLocation(CreativeAtmosphere.MOD_ID, "sinking_hides_items"));

	/** Feet within this of a block's collision top count as standing on it. */
	private static final double EPS = 1.0E-3;

	/** How far to draw {@code entity} below its real position this frame, in blocks (0 = not sinking). */
	public static double depth(Entity entity, float partialTick) {
		if (entity == null) {
			return 0;
		}
		int pixels = AtmosphereConfig.SURFACE.sinking.depthPixels.get();
		if (pixels <= 0) {
			return 0;
		}
		double full = pixels / 16.0;
		boolean item = entity instanceof ItemEntity;
		Entity ground = entity.getRootVehicle();
		if (SteadyRules.isSteady(ground)) {
			return 0;
		}
		double half = ground.getBbWidth() / 2.0;
		double before = depthAt(ground.level, ground.xo, ground.yo, ground.zo, half, full, item);
		double now = depthAt(ground.level, ground.getX(), ground.getY(), ground.getZ(), half, full, item);
		return before == now ? now : Mth.lerp(partialTick, before, now);
	}

	/**
	 * Visual depth for feet at (x, y, z). The block under the center decides when it is the one
	 * holding the feet. When it isn't (the center is already over a lower block, a real-sink block
	 * like honey or mud the feet haven't dropped onto yet, or a gap), the blocks under the hitbox
	 * corners that do hold the feet decide instead. So the depth only changes once the next block
	 * really carries the entity, and crossing from one sunken block to another doesn't pop the
	 * camera up for a tick.
	 */
	private static double depthAt(Level level, double x, double y, double z, double half, double full,
			boolean item) {
		int by = Mth.floor(y - EPS);
		int cx = Mth.floor(x);
		int cz = Mth.floor(z);
		// cheap tag test first (publish_readiness.md PR-CP-15): no shape lookups or allocations under an entity that
		// stands on no sinking or camouflage block, which is nearly every entity on every frame
		if (!anyTagged(level, x, z, cx, by, cz, Math.max(0, half - EPS))) {
			return 0;
		}
		double centre = support(level, cx, by, cz, y, full, item);
		if (centre >= 0) {
			return centre;
		}
		double w = Math.max(0, half - EPS);
		double best = 0;
		long seen = BlockPos.asLong(cx, by, cz);
		long[] done = new long[4];
		int n = 0;
		for (int i = 0; i < 4; i++) {
			int bx = Mth.floor(x + ((i & 1) == 0 ? -w : w));
			int bz = Mth.floor(z + ((i & 2) == 0 ? -w : w));
			long key = BlockPos.asLong(bx, by, bz);
			if (key == seen || contains(done, n, key)) {
				continue;
			}
			done[n++] = key;
			best = Math.max(best, support(level, bx, by, bz, y, full, item));
		}
		return best;
	}

	private static final ThreadLocal<BlockPos.MutableBlockPos> PROBE = ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

	/** True when the block under the center or a hitbox corner is sinking or a camouflage block. */
	private static boolean anyTagged(Level level, double x, double z, int cx, int by, int cz, double w) {
		BlockPos.MutableBlockPos p = PROBE.get();
		if (tagged(level.getBlockState(p.set(cx, by, cz)))) {
			return true;
		}
		for (int i = 0; i < 4; i++) {
			int bx = Mth.floor(x + ((i & 1) == 0 ? -w : w));
			int bz = Mth.floor(z + ((i & 2) == 0 ? -w : w));
			if ((bx != cx || bz != cz) && tagged(level.getBlockState(p.set(bx, by, bz)))) {
				return true;
			}
		}
		return false;
	}

	private static boolean tagged(BlockState state) {
		return state.is(SINKING) || state.is(CamoSpeed.TAG);
	}

	private static boolean contains(long[] keys, int n, long key) {
		for (int i = 0; i < n; i++) {
			if (keys[i] == key) {
				return true;
			}
		}
		return false;
	}

	/**
	 * -1 if the block at (bx, by, bz) doesn't hold feet at height {@code y}; otherwise the extra
	 * visual depth it adds. A full sinking block adds {@code full}. A sinking block that already
	 * sinks for real by up to {@code full} (honey 1/16, mud 2/16) adds only the rest, so every
	 * sunken block looks equally deep and stepping between them keeps the same eye height.
	 */
	private static double support(Level level, int bx, int by, int bz, double y, double full, boolean item) {
		BlockPos pos = new BlockPos(bx, by, bz);
		BlockState state = level.getBlockState(pos);
		VoxelShape shape = state.getCollisionShape(level, pos);
		if (shape.isEmpty()) {
			return -1;
		}
		double top = shape.max(Direction.Axis.Y);
		boolean fullBlock = state.isCollisionShapeFullBlock(level, pos);
		if (Math.abs(y - (by + top)) > EPS) {
			return crossing(level, pos, state, fullBlock, top, y - by, full, item);
		}
		BlockState sinking = sinkingState(level, pos, state, fullBlock);
		if (sinking == null || (item && !sinking.is(HIDES_ITEMS) && !state.is(HIDES_ITEMS))) {
			return 0;
		}
		if (fullBlock) {
			return full;
		}
		if (SurfaceLayers.is(state)) {
			// a surface layer (sand, ash, salt, sawdust, fodder) sinks like a full block at every layer count; any real
			// sink of its own below its visible top only adds the rest
			double layerOwn = state.getShape(level, pos).max(Direction.Axis.Y) - top;
			return Math.max(0, full - Math.max(0, layerOwn));
		}
		// own real sink (honey, mud); slabs, sensors and other low blocks sink deeper than this and stay put
		double own = 1.0 - top;
		return own > EPS && own <= full + EPS ? Math.max(0, full - own) : 0;
	}

	/**
	 * Feet on their way between two sunken blocks of different height (wool to mud, honey to wool): lower than a full
	 * block's top and not yet on, or still inside, the block below. The depth then makes up exactly the rest, so the eye
	 * height stays the same through the step instead of rising for a tick. -1 for any other block or height.
	 */
	private static double crossing(Level level, BlockPos pos, BlockState state, boolean fullBlock, double top,
			double height, double full, boolean item) {
		double below = 1.0 - height;
		if (item || below < 0 || below > full || 1.0 - top > full + EPS || SurfaceLayers.is(state)
				|| sinkingState(level, pos, state, fullBlock) == null) {
			return -1;
		}
		return full - below;
	}

	/** The block whose sinking applies at {@code pos}: the block itself, its camo, or null (doesn't sink). */
	private static BlockState sinkingState(Level level, BlockPos pos, BlockState state, boolean fullBlock) {
		if (state.is(SINKING)) {
			return state;
		}
		// framed / copycat blocks: sink like their (newest) camo, if [surface.sinking] copyCamo is on;
		// only frames that are full blocks themselves
		if (fullBlock && state.is(CamoSpeed.TAG) && AtmosphereConfig.SURFACE.sinking.copyCamo.get()) {
			BlockState camo = CamoSpeed.camo(level.getBlockEntity(pos));
			if (camo != null && camo.is(SINKING)) {
				return camo;
			}
		}
		return null;
	}
}
