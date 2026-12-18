package com.SaintAlfonzo.creativeatmosphere.surface;

import javax.annotation.Nullable;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Snow layers as walk-through blocks (plan_post_scratch_1115.md G7.4), {@code mixin/SnowLayerPassMixin}. A
 * living entity (plan_cold_sweat.md 6.1, {@code blockrunner #26}) is held in the whole pile of layers by
 * {@link SnowPileMotion}: half the pile without warm boots (at most 3 blocks under its top), on top with warm footwear,
 * as a light or a cold-adapted mob ({@link #standsOn}). The older full-layer rules ({@link #entersFull},
 * {@link #deepIn}, {@code snowFullEnterLayers}) are no longer used for collision.
 * <ul>
 *   <li><b>Full layer to snow block</b> ({@code snowFullBecomesBlock}, off: 8 layers stay a layer, SN-1): vanilla snow
 *       that reaches 8 layers becomes a snow block, on placement and on a random tick. {@link #fullToBlock} is the
 *       shared seam for any other code that stacks snow (falling layers merging).</li>
 *   <li><b>Mobs</b> (G11): light mobs stand on top, others sink in. A sunk mob climbs out when it walks
 *       into a block ({@link #mobMove}); path searches plan over the top (vanilla's view) unless the mob is already
 *       sunk, then through the layers ({@link #openForPath}).</li>
 * </ul>
 * Both sides: the client moves the local player with the server's values ({@link PassValues#of(boolean)}).
 */
public final class SnowLayers {

	private SnowLayers() {}

	/** Vanilla snow's most layers; a full layer is walk-through only from deep snow ({@code snowFullEnterLayers}). */
	public static final int FULL = 8;

	/**
	 * The collision shape of a walk-through snow layer for {@code ctx}, or null to keep vanilla's ({@code vanilla} is
	 * not read; the mixin passes the state and leaves the return value alone on null). A living
	 * entity is held in the whole pile by the deep snow rules ({@link SnowPileMotion}, plan_cold_sweat.md 6.1): half the
	 * pile without warm boots, on top with them.
	 */
	@Nullable
	public static VoxelShape collision(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		if (!(ctx instanceof EntityCollisionContext ec)) return null;
		Entity e = ec.getEntity();
		if (e == null && openForPath(state)) return Shapes.empty(); // a sunk mob's path search (floor heights)
		if (!(e instanceof LivingEntity le)) return null;
		PassValues values = PassValues.of(e.level.isClientSide);
		if (!walkThrough(state, values)) return null;
		if (SnowPiles.isCell(state) && !PassThrough.openLayers(state)) {
			VoxelShape pile = SnowPileMotion.collision(level, pos, le);
			if (pile != null) return pile;
		}
		VoxelShape top = state.getShape(level, pos);
		if (standsOn(e) && ctx.isAbove(top, pos, false) && !ctx.isDescending()) return top;
		return Shapes.empty();
	}

	/**
	 * A full snow layer at {@code pos} is open to {@code e} (plan_passthrough.md 2.1a): its box already
	 * reaches into the cell, or it is on the ground and deep in snow beside it ({@link #deepIn}). A mob in the air (a
	 * jump from the snow) does not enter: it lands on top when the jump clears the full height, else falls back.
	 */
	static boolean entersFull(LivingEntity e, BlockPos pos, PassValues values) {
		if (values.snowFullEnterLayers <= 0) return false;
		AABB box = e.getBoundingBox().deflate(INSIDE_EPS);
		if (box.intersects(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1)) return true;
		return e.isOnGround() && deepIn(e, values);
	}

	/** Box shrink for "already inside a cell": touching faces do not count. */
	static final double INSIDE_EPS = 1.0E-4;

	/**
	 * The entity's feet are below the top of a walk-through snow layer of at least {@code snowFullEnterLayers} layers,
	 * in any cell its box covers at feet height.
	 */
	public static boolean deepIn(LivingEntity e, PassValues values) {
		int need = values.snowFullEnterLayers;
		if (need <= 0) return false;
		AABB box = e.getBoundingBox().deflate(INSIDE_EPS, 0.0, INSIDE_EPS);
		double feet = box.minY;
		int y = Mth.floor(feet + INSIDE_EPS);
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int x = Mth.floor(box.minX); x <= Mth.floor(box.maxX); x++) {
			for (int z = Mth.floor(box.minZ); z <= Mth.floor(box.maxZ); z++) {
				BlockState s = e.level.getBlockState(p.set(x, y, z));
				if (!(s.getBlock() instanceof SnowLayerBlock) || !walkThrough(s, values)) continue;
				int layers = s.getValue(SnowLayerBlock.LAYERS);
				if (layers >= need && deepEnough(feet, y, layers, need)) return true;
			}
		}
		return false;
	}

	/** Pure rule of {@link #deepIn} for one cell (headless tests): enough layers and the feet below their top. */
	public static boolean deepEnough(double feet, int blockY, int layers, int need) {
		return need > 0 && layers >= need && below(feet, blockY, layers);
	}

	/**
	 * The state is a snow layer the walk-through rule covers: the system and {@code snowWalkThrough} on, a
	 * {@link SnowLayerBlock} in the layer tier (the leaf layers have no collision of their own), full layers included
	 * (part of a pile, plan_cold_sweat.md 6.1).
	 */
	public static boolean walkThrough(BlockState state, PassValues values) {
		if (!values.enabled || !values.snowWalkThrough) return false;
		return state.getBlock() instanceof SnowLayerBlock && PassThrough.tierOf(state) == PassTier.LAYERS;
	}

	/**
	 * Stands on snow layers and powder snow unless sneaking: anything wearing warm footwear (any item in
	 * {@code #minecraft:freeze_immune_wearables} in the feet slot, or boots that walk on powder snow; SN-16), a
	 * cold-adapted mob ({@code #minecraft:freeze_immune_entity_types}, SN-11), or a light mob ({@link #light}, G11).
	 * Vanilla's {@code #minecraft:powder_snow_walkable_mobs} no longer counts on its own: in this pack it holds tigers
	 * and bison.
	 */
	public static boolean standsOn(Entity e) {
		if (!(e instanceof LivingEntity le)) return false;
		if (warmFeet(le)) return true;
		if (!(e instanceof Player) && e.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) return true;
		return light(le) || com.SaintAlfonzo.creativeatmosphere.temperature.FrozenMobs.immune(le); // row temperature #140
	}

	/**
	 * Warm footwear in the feet slot (SN-16): freeze immune, or vanilla's powder snow boots. An MCA villager's clothing
	 * feet slot counts as well as its armor feet slot (mob-and-block-tweaks #11, D156).
	 */
	public static boolean warmFeet(LivingEntity le) {
		return warmBoots(le.getItemBySlot(EquipmentSlot.FEET), le)
				|| warmBoots(com.SaintAlfonzo.creativeatmosphere.temperature.VillagerOutfit.over(le, EquipmentSlot.FEET), le);
	}

	private static boolean warmBoots(net.minecraft.world.item.ItemStack feet, LivingEntity le) {
		if (feet.isEmpty()) return false;
		return feet.is(ItemTags.FREEZE_IMMUNE_WEARABLES) || feet.canWalkOnPowderedSnow(le);
	}

	/**
	 * A light mob (G11): never a player; in {@code #creativeatmosphere:snow_layer_light}, or a hitbox of at most
	 * {@code snowLightVolume} cubic blocks (width x width x height, so babies count at their own size).
	 */
	public static boolean light(LivingEntity e) {
		if (e instanceof Player) return false;
		if (e.getType().is(LIGHT)) return true;
		return lightByBox(e.getBbWidth(), e.getBbHeight(), lightVolume());
	}

	/** Width x width x height at most {@code max}; {@code max <= 0} = none by size. */
	public static boolean lightByBox(double width, double height, double max) {
		return max > 0.0 && width * width * height <= max;
	}

	public static final double DEFAULT_LIGHT_VOLUME = 0.3;

	/** {@code snowLightVolume}: this side's toml (not synced: the client moves only the player, who is never light). */
	static double lightVolume() {
		if (!AtmosphereConfig.SPEC.isLoaded()) return DEFAULT_LIGHT_VOLUME;
		return AtmosphereConfig.SURFACE.passthrough.snowLightVolume.get();
	}

	/** Entity tag of mobs that stand on snow layers whatever their size. */
	public static final TagKey<EntityType<?>> LIGHT =
			TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(CreativeAtmosphere.MOD_ID, "snow_layer_light"));

	// ---- sunk mobs: climbing out and pathing (G11) ----

	/** Feet below the layer's top by more than this = sunk in. */
	static final double SUNK_MARGIN = 0.05;

	/** Feet at {@code y} in a snow layer of {@code layers} at block height {@code blockY}: below its top. */
	public static boolean below(double y, int blockY, int layers) {
		return y < blockY + layers / (double) FULL - SUNK_MARGIN;
	}

	/** The entity's feet are inside a walk-through snow layer, below its top. */
	public static boolean sunkIn(LivingEntity e) {
		BlockState s = e.getFeetBlockState();
		if (!(s.getBlock() instanceof SnowLayerBlock)) return false;
		if (!walkThrough(s, PassValues.of(e.level.isClientSide))) return false;
		return below(e.getY(), e.getBlockY(), s.getValue(SnowLayerBlock.LAYERS));
	}

	/**
	 * The shape {@code MoveControl} checks to jump out of the block at {@code mob}'s feet ({@code mixin.MobLayerHopMixin}):
	 * empty for a layer the mob walks through ({@link #collision} rules it), else {@code shape}.
	 */
	public static VoxelShape hopShape(Mob mob, VoxelShape shape) {
		if (shape.isEmpty()) return shape;
		BlockPos feet = mob.blockPosition();
		BlockState state = mob.level.getBlockState(feet);
		if (!(state.getBlock() instanceof SnowLayerBlock)) return shape;
		return collision(state, mob.level, feet, CollisionContext.of(mob)) == null ? shape : Shapes.empty();
	}

	/**
	 * End of {@code handleRelativeFrictionAndCalculateMovement} for a mob ({@code mixin/SnowMobMixin}): a mob sunk in
	 * snow layers that walks into a block climbs at ladder speed ({@code snowMobClimb}); a sunk mob whose path still
	 * steps up onto a walk-through layer (planned before it sank) asks for a new path ({@code snowSunkPathing}).
	 * Null = keep {@code motion}.
	 */
	@Nullable
	public static Vec3 mobMove(LivingEntity e, Vec3 motion) {
		if (!(e instanceof Mob mob) || e.level.isClientSide || !AtmosphereConfig.SPEC.isLoaded()) return null;
		if (!sunkIn(mob)) return null;
		AtmosphereConfig.Surface.Passthrough c = AtmosphereConfig.SURFACE.passthrough;
		if (c.snowSunkPathing.get()) dropStalePath(mob);
		if (c.snowMobClimb.get() && mob.horizontalCollision) return new Vec3(motion.x, CLIMB_SPEED, motion.z);
		return null;
	}

	/** Vanilla's ladder and powder snow climb speed, blocks per tick. */
	public static final double CLIMB_SPEED = 0.2;

	private static void dropStalePath(Mob mob) {
		PathNavigation nav = mob.getNavigation();
		Path path = nav.getPath();
		if (path == null || path.isDone()) return;
		BlockPos next = path.getNextNodePos();
		if (next.getY() <= mob.getBlockY()) return;
		BlockState under = mob.level.getBlockState(next.below());
		if (walkThrough(under, PassValues.local())) nav.recomputePath();
	}

	/** True while a node evaluator plans for a mob that is sunk in snow layers (server thread; {@link #beginPath}). */
	private static final ThreadLocal<boolean[]> SUNK_PATH = ThreadLocal.withInitial(() -> new boolean[1]);

	/** The same for a mob in powder snow without warm boots. */
	private static final ThreadLocal<boolean[]> POWDER_PATH = ThreadLocal.withInitial(() -> new boolean[1]);

	/** Start of a path search ({@code mixin/SnowPathMixin}, NodeEvaluator.prepare): remembers whether the mob is sunk. */
	public static void beginPath(@Nullable Mob mob) {
		// in powder snow a mob without warm boots paths sideways through it (R13, row blockrunner #36)
		POWDER_PATH.get()[0] = mob != null && !mob.level.isClientSide
				&& mob.getFeetBlockState().is(net.minecraft.world.level.block.Blocks.POWDER_SNOW) && !standsOn(mob);
		boolean sunk = false;
		if (mob != null && !mob.level.isClientSide && AtmosphereConfig.SPEC.isLoaded()
				&& AtmosphereConfig.SURFACE.passthrough.snowSunkPathing.get()) {
			sunk = sunkIn(mob);
		}
		SUNK_PATH.get()[0] = sunk;
	}

	/** End of a path search (NodeEvaluator.done). */
	public static void endPath() {
		SUNK_PATH.get()[0] = false;
		POWDER_PATH.get()[0] = false;
	}

	/**
	 * For a sunk mob's path search: a walk-through snow layer is open air (the mob paths through it at the ground
	 * below). Other mobs keep vanilla's view, which plans over the top (1 to 4 layers open at the feet, 5 to 7 a block
	 * to stand on). {@code mixin/LeafPilePathMixin} and {@code McaLeafPilePathMixin} call it.
	 */
	public static boolean openForPath(BlockState state) {
		if (state.is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)) return POWDER_PATH.get()[0];
		if (!(state.getBlock() instanceof SnowLayerBlock) || !SUNK_PATH.get()[0]) return false;
		return walkThrough(state, PassValues.local());
	}

	/**
	 * The player sees a snow layer from on top (WTHIT shows the surface Run Speed line, not the walk-through line):
	 * it is walk-through, the player can stand on it and is not sneaking.
	 */
	public static boolean viewedFromTop(BlockState state, Entity viewer, PassValues values) {
		if (!walkThrough(state, values)) return false;
		return standsOn(viewer) && !viewer.isDescending();
	}

	/**
	 * {@code state} with a full vanilla snow layer (8) turned into a snow block when {@code snowFullBecomesBlock} is on;
	 * any other state unchanged. Only {@code minecraft:snow}: other {@link SnowLayerBlock}s (salt layers) stay.
	 */
	public static BlockState fullToBlock(BlockState state, PassValues values) {
		if (!values.snowFullBecomesBlock || !state.is(Blocks.SNOW)) return state;
		return state.getValue(SnowLayerBlock.LAYERS) >= FULL ? Blocks.SNOW_BLOCK.defaultBlockState() : state;
	}

	/** Random tick of a full snow layer already in the world: becomes a snow block. True = done (skip the rest). */
	public static boolean randomTick(BlockState state, ServerLevel level, BlockPos pos) {
		BlockState to = fullToBlock(state, PassValues.local());
		if (to == state) return false;
		level.setBlockAndUpdate(pos, to);
		return true;
	}
}
