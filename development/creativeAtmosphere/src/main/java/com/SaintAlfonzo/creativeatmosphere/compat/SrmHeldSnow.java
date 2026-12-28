// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.compat;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/**
 * Snowlogged partial blocks (ruling CS-39, {@code mod-integration #163}, plan_cold_sweat.md section 12): Snow! Real
 * Magic's snow-holding fences ({@code fence}, {@code fence2}), gates, walls, slabs and stairs hold ordinary snow
 * layers, like waterlogging.
 * <ul>
 *   <li>Count: kept on SRM's render options in the block entity ({@link SrmHeldLayers}), saved and sent to clients
 *       with SRM's own data. 0 is SRM's own amount: one layer where snow can lie under the block.</li>
 *   <li>Most layers (CS-161): fences, gates and walls 8 (snow around the base); a bottom slab 4 (its snow lies on the
 *       slab's top half, 4 layers reach the block top); stairs 4 (on the lower step, clipped by the upper step; 1 is
 *       SRM's own snow cap); a top slab 4 under the slab (a top slab turns into SRM's slab holder holding the top slab
 *       when snow is put into it by hand, {@link #handPlace}).</li>
 *   <li>Collision (CS-161): snow on a bottom slab or stairs is walk-through until 4 layers, then solid at the height a
 *       full snow layer has (14 px); snow under a top slab the same (solid at 6 px from 4 layers).</li>
 *   <li>SRM's {@code layers()} answers the count ({@code mixin.SrmHeldLayersMixin}), so its collision, outline and
 *       render (a vanilla snow layer model of that height, {@code SnowClient.renderHook}) follow. The slab's shapes
 *       ignore {@code layers()} and are answered here ({@link #slabCollision}, {@link #slabOutline}).</li>
 *   <li>Storm snow, natural snowfall and falling snow add layers ({@link #place}); melting, the shovel and the sneak
 *       hand scoop take one layer at a time ({@link #takeOne}); salt takes 2 ({@link #melt}, CS-162).</li>
 *   <li>Breaking ({@link #onBreak}): a shovel mines the snow and leaves the block; any other tool or the hand breaks
 *       the block at 1 to 4 layers (the snow stays as a plain snow layer where it can) and the snow at 5 to 8.</li>
 * </ul>
 * Every SRM type stays in {@link Impl}, loaded only when SRM is.
 */
@Mod.EventBusSubscriber(modid = CreativeAtmosphere.MOD_ID)
public final class SrmHeldSnow {

	private SrmHeldSnow() {}

	/** Most layers per kind (CS-161). */
	public static final int MAX = 8, SLAB_MAX = 4, STAIRS_MAX = 4;
	/** Layers one salt melt takes from a snow-holding block (CS-162). */
	public static final int SALT_LAYERS = 2;
	/** At this many layers or more the snow buries the block: other tools mine the snow, not the block (CS-39). */
	public static final int BURIED = 5;
	/** Save and packet key of the count. */
	private static final String KEY = "CreativeElementsLayers";

	/** Snow on a bottom slab or stairs at 4 layers: solid at a full snow layer's collision height (CS-161). */
	private static final VoxelShape FULL_COLLISION = Block.box(0, 0, 0, 16, 14, 16);
	private static final VoxelShape[] SLAB_OUTLINE = new VoxelShape[SLAB_MAX + 1];
	private static final VoxelShape[] SNOW_OUTLINE = new VoxelShape[SLAB_MAX + 1];
	private static final VoxelShape TOP_SLAB = Block.box(0, 8, 0, 16, 16, 16);
	private static final VoxelShape[] TOP_COLLISION = new VoxelShape[SLAB_MAX + 1];
	private static final VoxelShape[] TOP_OUTLINE = new VoxelShape[SLAB_MAX + 1];
	/** Stairs shapes per held stairs state: outline at 0 to 4 layers, then the 4-layer collision. */
	private static final java.util.Map<BlockState, VoxelShape[]> STAIRS_SHAPES = new java.util.concurrent.ConcurrentHashMap<>();

	static {
		for (int n = 0; n <= SLAB_MAX; n++) {
			SLAB_OUTLINE[n] = Block.box(0, 0, 0, 16, 8 + 2 * Math.max(1, n), 16);
			SNOW_OUTLINE[n] = Block.box(0, 0, 0, 16, 8 + 2 * n, 16);
			// under a top slab: walk-through until 4 layers, then the snow collides one layer lower than it draws
			TOP_COLLISION[n] = n >= SLAB_MAX ? net.minecraft.world.phys.shapes.Shapes.or(TOP_SLAB,
					Block.box(0, 0, 0, 16, 2 * (n - 1), 16)) : TOP_SLAB;
			TOP_OUTLINE[n] = n <= 0 ? TOP_SLAB : net.minecraft.world.phys.shapes.Shapes.or(TOP_SLAB,
					Block.box(0, 0, 0, 16, 2 * n, 16));
		}
	}

	/** A snow-holding block of SRM (fence, wall, gate, slab, stairs), not its snowy plant. */
	public static boolean isHolder(BlockState state) {
		return SnowRealMagic.LOADED && Impl.isHolder(state);
	}

	/**
	 * A plain fence, gate, wall, bottom slab or bottom stairs SRM can turn into a snow holder: it blocks motion, so
	 * snowfall's heightmap stands on it and the snow goes into the block itself, not the cell above (SRM-40, SRM-41).
	 */
	public static boolean convertible(BlockState state) {
		return SnowRealMagic.LOADED && Impl.convertible(state);
	}

	/** Snow layers the block at {@code pos} holds; 0 when it holds none or is no snow-holding block. */
	public static int layers(BlockGetter level, BlockPos pos, BlockState state) {
		if (!isHolder(state)) return 0;
		return Impl.layers(level, pos, state);
	}

	/** Most layers {@code state} can hold. */
	public static int max(BlockState state) {
		return SnowRealMagic.LOADED ? Impl.max(state) : 0;
	}

	/**
	 * The block's snow as a snow pile counts it (surface/SnowPiles): its layers measured from the block's floor, so a
	 * slab's snow, which lies on its top half, counts 4 more.
	 */
	public static int pileLayers(BlockGetter level, BlockPos pos, BlockState state) {
		int n = layers(level, pos, state);
		if (n <= 0) return 0;
		if (Impl.isSlab(state)) return Impl.isTopSlab(state, level, pos) ? n : 4 + n;
		return Impl.isStairs(state) ? 4 + n : n;
	}

	/** True when {@code state} at {@code pos} is SRM's slab holder holding a top slab (snow under the slab). */
	public static boolean isTopSlab(BlockGetter level, BlockPos pos, BlockState state) {
		return isHolder(state) && Impl.isSlab(state) && Impl.isTopSlab(state, level, pos);
	}

	/** True when {@code state} is SRM's snow-holding stairs. */
	public static boolean isStairs(BlockState state) {
		return isHolder(state) && Impl.isStairs(state);
	}

	/**
	 * Melt {@code count} layers off a snow-holding block (heat 1, salt {@link #SALT_LAYERS}, CS-162); the last ones
	 * leave the bare block. False when the block holds no snow (the caller melts it its own way).
	 */
	public static boolean melt(Level level, BlockPos pos, BlockState state, int count) {
		int n = layers(level, pos, state);
		if (n <= 0) return false;
		if (n > count) set(level, pos, n - count);
		else level.setBlockAndUpdate(pos, Impl.raw(state, level, pos));
		return true;
	}

	/** SRM's {@code layers()} of a fence, gate, wall or slab ({@code mixin.SrmHeldLayersMixin}). */
	public static int blockLayers(BlockState state, BlockGetter level, BlockPos pos) {
		try {
			return Impl.layers(level, pos, state);
		} catch (Throwable t) {
			HookFaults.once("SrmHeldSnow#blockLayers", t);
			return 0;
		}
	}

	/** SRM's {@code onShovel} of a fence, gate, wall or slab (the shovel and the sneak hand scoop): one layer. */
	public static BlockState shovel(BlockState state, Level level, BlockPos pos) {
		int n = layers(level, pos, state);
		if (n > 1) {
			if (!level.isClientSide) set(level, pos, n - 1);
			return state;
		}
		return Impl.raw(state, level, pos);
	}

	/**
	 * SRM's random tick of a fence, gate, wall or slab: where SRM would melt all its snow at once, one layer melts.
	 * Returns true when handled (more than one layer); false leaves the tick to SRM (the last layer goes with it).
	 */
	public static boolean meltTick(BlockState state, ServerLevel level, BlockPos pos) {
		int n = layers(level, pos, state);
		if (n <= 1 || !Impl.shouldMelt(level, pos)) return false;
		set(level, pos, n - 1);
		return true;
	}

	/** One layer off the block at {@code pos}; the last one leaves the bare block. False when it holds none. */
	public static boolean takeOne(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		int n = layers(level, pos, state);
		if (n <= 0) return false;
		if (n > 1) set(level, pos, n - 1);
		else level.setBlockAndUpdate(pos, Impl.raw(state, level, pos));
		return true;
	}

	/** Sets the count of the block at {@code pos} (1 to its most) and sends it to clients. Server side. */
	static void set(Level level, BlockPos pos, int layers) {
		BlockEntity be = level.getBlockEntity(pos);
		if (!(Impl.counter(be) instanceof SrmHeldLayers held)) return;
		BlockState state = level.getBlockState(pos);
		int n = Math.max(1, Math.min(layers, Impl.max(state)));
		if (held.creativeatmosphere$heldLayers() == n) return;
		held.creativeatmosphere$setHeldLayers(n);
		be.setChanged();
		level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
	}

	/**
	 * HEAD of SRM's {@code Hooks.placeLayersOn} (storm piling, snowfall, falling snow, snow placed by hand): onto a
	 * snow-holding block the layers are added to its count, what does not fit goes on the cell above; a fence, gate,
	 * wall or slab SRM turns snowy takes all the layers at once (SRM gave it one). Returns the result, or null to leave
	 * the placement to SRM.
	 */
	@Nullable
	public static Boolean place(Level level, BlockPos pos, int layers, boolean canConvert) {
		if (!SnowRealMagic.LOADED || level.isClientSide) return null;
		BlockState state = level.getBlockState(pos);
		if (Impl.isHolder(state)) {
			int have = Impl.layers(level, pos, state);
			if (have <= 0) return null;
			int max = Impl.max(state);
			int add = Math.min(Math.max(1, layers), max - have);
			if (add > 0) set(level, pos, have + add);
			int rest = Math.max(1, layers) - add;
			// snow under a top slab never spills over the slab
			if (rest > 0 && !(Impl.isSlab(state) && Impl.isTopSlab(state, level, pos))) {
				BlockPos up = pos.above();
				BlockState above = level.getBlockState(up);
				if (above.isAir() || above.getBlock() instanceof SnowLayerBlock) {
					boolean placed = Impl.placeOn(level, up, rest, canConvert);
					return add > 0 || placed;
				}
			}
			return add > 0;
		}
		if (canConvert && Impl.isPlainTopSlab(state)) {
			return Impl.convertTopSlab(level, pos, state, Math.max(1, layers)) ? Boolean.TRUE : null;
		}
		if (layers > 1 && canConvert && Impl.convertsToHolder(state) && state.canSurvive(level, pos)) {
			if (!Impl.convert(level, pos, state)) return null;
			BlockState now = level.getBlockState(pos);
			if (Impl.isHolder(now) && Impl.layers(level, pos, now) > 0) set(level, pos, layers);
			return true;
		}
		return null;
	}

	/**
	 * HEAD of SRM's {@code Hooks.canSnowSurvive} (vanilla snow layers ask it too): snow lies on a snow-holding block
	 * whose snow reaches its top (a fence, gate or wall at 8 layers, a slab at 4), as on a full snow layer.
	 */
	public static boolean fullBelow(BlockGetter level, BlockPos pos) {
		BlockPos below = pos.below();
		BlockState state = level.getBlockState(below);
		if (!isHolder(state)) return false;
		// a top slab's top face is whole whatever lies under it
		if (Impl.isSlab(state) && Impl.isTopSlab(state, level, below)) return true;
		return Impl.layers(level, below, state) >= Impl.max(state);
	}

	/**
	 * Snow put by hand (a snow layer item, SRM's right-click hook, {@code SnowRealMagic.onUse}): into a plain top slab
	 * (it becomes SRM's slab holder with 1 layer under the slab) or one more layer into a slab or stairs holder below
	 * its most (CS-161). Null leaves the click to SRM.
	 */
	@Nullable
	public static net.minecraft.world.InteractionResult handPlace(Player player, Level level, BlockPos pos, BlockState state,
																  ItemStack stack) {
		if (!SnowRealMagic.LOADED || !stack.is(net.minecraft.world.item.Items.SNOW)) return null;
		boolean plainTop = Impl.isPlainTopSlab(state);
		boolean holder = Impl.isHolder(state) && (Impl.isSlab(state) || Impl.isStairs(state))
				&& Impl.layers(level, pos, state) > 0 && Impl.layers(level, pos, state) < Impl.max(state);
		if (!plainTop && !holder) return null;
		if (!level.isClientSide) {
			boolean done = plainTop ? Impl.convertTopSlab(level, pos, state, 1)
					: place(level, pos, 1, false) == Boolean.TRUE;
			if (!done) return null;
			net.minecraft.world.level.block.SoundType sound = Blocks.SNOW.defaultBlockState().getSoundType();
			level.playSound(null, pos, sound.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS,
					(sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
			if (!player.isCreative()) stack.shrink(1);
		}
		return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
	}

	// ---- shapes of SRM's slab (its collision and outline do not read layers()) ----

	/** {@code SnowSlabBlock.getCollisionShape}: the slab joined with its snow, or null for SRM's own. */
	@Nullable
	public static VoxelShape slabCollision(BlockGetter level, BlockPos pos, BlockState state) {
		int n = layers(level, pos, state);
		if (n > 0 && Impl.isTopSlab(state, level, pos)) return TOP_COLLISION[Math.min(n, SLAB_MAX)];
		// walk-through until 4 layers (SRM's own: the slab), then solid (CS-161)
		return n >= SLAB_MAX ? FULL_COLLISION : null;
	}

	/** {@code SnowSlabBlock.getShape}: the slab joined with its snow, or null for SRM's own. */
	@Nullable
	public static VoxelShape slabOutline(BlockGetter level, BlockPos pos, BlockState state) {
		int n = layers(level, pos, state);
		if (n > 0 && Impl.isTopSlab(state, level, pos)) return TOP_OUTLINE[Math.min(n, SLAB_MAX)];
		return n > 1 ? SLAB_OUTLINE[Math.min(n, SLAB_MAX)] : null;
	}

	// ---- shapes of SRM's stairs (mixin.SrmStairsMixin) ----

	/** {@code SnowStairsBlock.getCollisionShape}: walk-through until 4 layers, then solid (CS-161); null for SRM's. */
	@Nullable
	public static VoxelShape stairsCollision(BlockGetter level, BlockPos pos, BlockState state) {
		int n = layers(level, pos, state);
		return n >= STAIRS_MAX ? stairsShapes(level, pos, state)[STAIRS_MAX + 1] : null;
	}

	/** {@code SnowStairsBlock.getShape}: the stairs joined with the snow on the lower step; null for SRM's. */
	@Nullable
	public static VoxelShape stairsOutline(BlockGetter level, BlockPos pos, BlockState state) {
		int n = layers(level, pos, state);
		return n > 1 ? stairsShapes(level, pos, state)[Math.min(n, STAIRS_MAX)] : null;
	}

	private static VoxelShape[] stairsShapes(BlockGetter level, BlockPos pos, BlockState state) {
		return STAIRS_SHAPES.computeIfAbsent(state, s -> {
			BlockState raw = Impl.raw(s, level, pos);
			VoxelShape stairs = raw.isAir() ? net.minecraft.world.phys.shapes.Shapes.block()
					: raw.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
			VoxelShape[] out = new VoxelShape[STAIRS_MAX + 2];
			for (int n = 0; n <= STAIRS_MAX; n++)
				out[n] = net.minecraft.world.phys.shapes.Shapes.or(stairs, SNOW_OUTLINE[n]);
			out[STAIRS_MAX + 1] = net.minecraft.world.phys.shapes.Shapes.or(stairs, FULL_COLLISION);
			return out;
		});
	}

	// ---- save and sync (mixin.SrmLookSaveMixin) ----

	/** {@code saveState} tail: the count, when above SRM's own one layer. */
	public static void save(Object be, CompoundTag data) {
		if (!(Impl.counter(be) instanceof SrmHeldLayers held)) return;
		int n = held.creativeatmosphere$heldLayers();
		if (n > 1) data.putInt(KEY, n);
	}

	/** {@code loadState} tail: the count; a client that reads a changed count redraws the block. */
	public static void load(Object be, CompoundTag data) {
		if (!(Impl.counter(be) instanceof SrmHeldLayers held)) return;
		int n = data.getInt(KEY);
		if (n == held.creativeatmosphere$heldLayers()) return;
		held.creativeatmosphere$setHeldLayers(n);
		if (be instanceof BlockEntity entity && entity.getLevel() != null && entity.getLevel().isClientSide) {
			entity.requestModelDataUpdate();
			BlockState state = entity.getBlockState();
			entity.getLevel().sendBlockUpdated(entity.getBlockPos(), state, state, Block.UPDATE_IMMEDIATE);
		}
	}

	// ---- breaking (CS-39) ----

	/**
	 * A player breaks a snow-holding block that holds snow. A shovel, or any tool at {@link #BURIED} layers or more,
	 * mines the snow: the block stays bare and the snow drops what a snow layer of that height drops to that tool.
	 * Otherwise the block breaks with its own drops and its snow stays as a plain snow layer where one can lie.
	 */
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onBreak(BlockEvent.BreakEvent event) {
		if (event.isCanceled() || !SnowRealMagic.LOADED) return;
		if (!(event.getLevel() instanceof ServerLevel level)) return;
		BlockState state = event.getState();
		if (!Impl.isHolder(state)) return;
		try {
			BlockPos pos = event.getPos();
			int n = Impl.layers(level, pos, state);
			if (n <= 0) return;
			Player player = event.getPlayer();
			BlockState snow = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, n);
			BlockState raw = Impl.raw(state, level, pos);
			boolean shovel = player.hasCorrectToolForDrops(Blocks.SNOW.defaultBlockState());
			event.setCanceled(true);
			ItemStack tool = player.getMainHandItem();
			if (shovel || n >= BURIED) {
				level.setBlock(pos, raw, Block.UPDATE_ALL);
				level.levelEvent(2001, pos, Block.getId(snow));
				dropAndWear(level, pos, snow, player, tool);
			} else {
				BlockState left = snow.canSurvive(level, pos) ? snow : Blocks.AIR.defaultBlockState();
				level.setBlock(pos, left, Block.UPDATE_ALL);
				level.levelEvent(2001, pos, Block.getId(raw));
				dropAndWear(level, pos, raw, player, tool);
			}
		} catch (Throwable t) {
			HookFaults.once("SrmHeldSnow#onBreak", t);
		}
	}

	private static void dropAndWear(ServerLevel level, BlockPos pos, BlockState broken, Player player, ItemStack tool) {
		if (player.isCreative()) return;
		ItemStack used = tool.copy();
		tool.mineBlock(level, broken, pos, player);
		if (player.hasCorrectToolForDrops(broken)) Block.dropResources(broken, level, pos, null, player, used);
	}

	/** SRM types; loaded only when SRM is. */
	private static final class Impl {
		static boolean isHolder(BlockState state) {
			return state.getBlock() instanceof snownee.snow.block.SnowVariant && state.hasBlockEntity()
					&& !(state.getBlock() instanceof SnowLayerBlock);
		}

		static boolean convertible(BlockState state) {
			return !isHolder(state) && !(state.getBlock() instanceof SnowLayerBlock) && state.getMaterial().blocksMotion()
					&& snownee.snow.Hooks.canContainState(state);
		}

		static boolean isSlab(BlockState state) {
			return state.getBlock() instanceof snownee.snow.block.SnowSlabBlock;
		}

		static boolean isStairs(BlockState state) {
			return state.getBlock() instanceof snownee.snow.block.SnowStairsBlock;
		}

		/** SRM's slab holder holding a top slab. */
		static boolean isTopSlab(BlockState state, BlockGetter level, BlockPos pos) {
			if (!isSlab(state)) return false;
			BlockState raw = raw(state, level, pos);
			return raw.getBlock() instanceof net.minecraft.world.level.block.SlabBlock
					&& raw.getValue(net.minecraft.world.level.block.SlabBlock.TYPE)
					== net.minecraft.world.level.block.state.properties.SlabType.TOP;
		}

		/** A plain top slab of {@code #minecraft:slabs}, dry, while SRM puts snow into blocks. */
		static boolean isPlainTopSlab(BlockState state) {
			return state.getBlock() instanceof net.minecraft.world.level.block.SlabBlock
					&& !state.hasBlockEntity() && state.getFluidState().isEmpty()
					&& state.getValue(net.minecraft.world.level.block.SlabBlock.TYPE)
					== net.minecraft.world.level.block.state.properties.SlabType.TOP
					&& state.is(net.minecraft.tags.BlockTags.SLABS)
					&& snownee.snow.SnowCommonConfig.canPlaceSnowInBlock();
		}

		/** A plain top slab becomes SRM's slab holder holding it, with {@code layers} under the slab. */
		static boolean convertTopSlab(Level level, BlockPos pos, BlockState state, int layers) {
			level.setBlock(pos, snownee.snow.CoreModule.SLAB.defaultBlockState(), Block.UPDATE_ALL);
			if (!(level.getBlockEntity(pos) instanceof snownee.snow.block.entity.SnowBlockEntity be)) {
				level.setBlock(pos, state, Block.UPDATE_ALL);
				return false;
			}
			be.setState(state);
			be.options.update(false, true);
			set(level, pos, Math.min(layers, SLAB_MAX));
			be.setChanged();
			level.sendBlockUpdated(pos, state, level.getBlockState(pos), Block.UPDATE_ALL);
			return true;
		}

		static int max(BlockState state) {
			if (!isHolder(state)) return 0;
			return isStairs(state) ? STAIRS_MAX : isSlab(state) ? SLAB_MAX : MAX;
		}

		@Nullable
		static Object counter(@Nullable Object be) {
			return be instanceof snownee.snow.block.entity.SnowBlockEntity snow ? snow.options : null;
		}

		static int layers(BlockGetter level, BlockPos pos, BlockState state) {
			if (!(level.getBlockEntity(pos) instanceof snownee.snow.block.entity.SnowBlockEntity be)) return 0;
			int n = be.options instanceof SrmHeldLayers held ? held.creativeatmosphere$heldLayers() : 0;
			// stairs: SRM's snow cap is the first layer whatever its options say
			if (isStairs(state)) return n <= 0 ? 1 : Math.min(n, STAIRS_MAX);
			if (!be.options.renderBottom) return 0;
			return n <= 0 ? 1 : Math.min(n, max(state));
		}

		static BlockState raw(BlockState state, BlockGetter level, BlockPos pos) {
			return ((snownee.snow.block.SnowVariant) state.getBlock()).getRaw(state, level, pos);
		}

		static boolean shouldMelt(Level level, BlockPos pos) {
			return snownee.snow.SnowCommonConfig.retainOriginalBlocks || snownee.snow.ModUtil.shouldMelt(level, pos);
		}

		/** A plain fence, gate, wall, bottom slab or bottom stairs SRM would turn into its snow-holding copy. */
		static boolean convertsToHolder(BlockState state) {
			Block b = state.getBlock();
			boolean shape = b instanceof net.minecraft.world.level.block.FenceBlock
					|| b instanceof net.minecraft.world.level.block.FenceGateBlock
					|| b instanceof net.minecraft.world.level.block.WallBlock
					|| b instanceof net.minecraft.world.level.block.SlabBlock;
			return shape && snownee.snow.Hooks.canContainState(state);
		}

		static boolean convert(LevelAccessor level, BlockPos pos, BlockState state) {
			return snownee.snow.Hooks.convert(level, pos, state, 1, Block.UPDATE_ALL, true);
		}

		static boolean placeOn(Level level, BlockPos pos, int layers, boolean canConvert) {
			return snownee.snow.Hooks.placeLayersOn(level, pos, layers, false,
					new net.minecraft.world.item.context.DirectionalPlaceContext(level, pos,
							net.minecraft.core.Direction.DOWN, ItemStack.EMPTY, net.minecraft.core.Direction.UP),
					false, canConvert);
		}
	}
}
