// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Puts a sibling block (another color, the clean twin) in a block's place with its block entity's data, all parts of a
 * block at once (feature_writeup/dyeing.md 3.2). Server only.
 *
 * <ul>
 * <li><b>Same block entity type:</b> the very same block entity stays where it is and only learns its new block state.
 *     Nothing is copied, so nothing can be lost or doubled, and an open screen keeps working. For that the old block's
 *     removal code and the new block's placing code are skipped at these positions (mixin
 *     {@code BlockStateSwapMixin}, through {@link #skips}): the removal code is what spills a pot's items, deletes a
 *     sharestone or a trader and turns the other half into air.</li>
 * <li><b>Another type,</b> or a color the block entity keeps itself (banners, flags): the new block entity is first made
 *     on the side and loaded from the old one's data; only when it holds every tag of it is the block changed. The old
 *     one is then taken out without its removal code.</li>
 * </ul>
 * When a part does not qualify, nothing at all is changed.
 */
public final class BlockSwap {

	private static final Logger LOGGER = LogUtils.getLogger();

	/** To clients, no shape updates from the neighbors: the other half must not see half a change. */
	private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	private static Thread thread;
	private static BlockGetter level;
	private static Set<BlockPos> places = Set.of();

	private BlockSwap() {}

	/** True while {@code pos} is being changed here: its removal and placing code does not run. */
	public static boolean skips(BlockGetter at, BlockPos pos) {
		return level != null && at == level && Thread.currentThread() == thread && places.contains(pos);
	}

	/** One part's change, worked out before anything is touched. {@code data} null: the block entity stays. */
	private record Part(BlockPos pos, BlockState old, BlockState now, @Nullable BlockEntity entity, @Nullable CompoundTag data) {
	}

	/** Whether {@link #swap} would change the block at {@code pos}; safe on the client. */
	public static boolean fits(Level level, BlockPos pos, BlockState state, Block to) {
		return plan(level, pos, state, to) != null;
	}

	@Nullable
	private static List<Part> plan(Level level, BlockPos pos, BlockState state, Block to) {
		// a banner of more than one color keeps its look; the crafting table still takes it
		if (ownColor(to) && patterned(level.getBlockEntity(pos))) return null;
		List<Part> parts = new ArrayList<>();
		for (BlockPos at : BlockParts.of(level, pos, state)) {
			BlockState old = level.getBlockState(at);
			BlockState now = to.withPropertiesOf(old);
			BlockEntity entity = level.getBlockEntity(at);
			CompoundTag data = null;
			if (entity != null) {
				if (!now.hasBlockEntity() || !(to instanceof EntityBlock maker)) return null;
				BlockEntity made = maker.newBlockEntity(at, now);
				if (made == null) return null;
				if (made.getType() != entity.getType() || !entity.getType().isValid(now) || ownColor(to)) {
					data = entity.saveWithoutMetadata();
					if (!level.isClientSide && !takes(level, entity, made, data)) return null;
				}
			}
			parts.add(new Part(at, old, now, entity, data));
		}
		return parts;
	}

	/** The color is a field of the block entity, set when it is made. */
	private static boolean ownColor(Block block) {
		return block instanceof AbstractBannerBlock
				|| ForgeRegistries.BLOCKS.getKey(block).getPath().matches("(ceiling_banner|flag)_[a-z_]+");
	}

	private static boolean patterned(@Nullable BlockEntity banner) {
		return banner != null && !banner.saveWithoutMetadata().getList("Patterns", Tag.TAG_COMPOUND).isEmpty();
	}

	/**
	 * The one tag a change may lose: how long a campfire has burned, which Unlit Campfire adds to the vanilla block entity
	 * and Tinted Campfires' has no place for. A tinted campfire burns without end, and soap gives back a campfire with its
	 * full burn time.
	 */
	private static boolean mayGo(BlockEntity old, BlockEntity made, String key) {
		if (!key.equals("CampfireLitTime") || old.getType() != BlockEntityType.CAMPFIRE) return false;
		ResourceLocation type = ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(made.getType());
		return type != null && type.getNamespace().equals("tintedcampfires");
	}

	/** {@code made} holds everything in {@code data} after loading it, but for {@link #mayGo}. */
	private static boolean takes(Level level, BlockEntity old, BlockEntity made, CompoundTag data) {
		try {
			made.setLevel(level);
			made.load(data.copy());
			CompoundTag back = made.saveWithoutMetadata();
			for (String key : data.getAllKeys()) {
				Tag want = data.get(key);
				if (want != null && !want.equals(back.get(key)) && !mayGo(old, made, key)) {
					LOGGER.warn("[creativecompat] {} does not keep {}, the block stays as it is", made.getType(), key);
					return false;
				}
			}
			return true;
		} catch (RuntimeException e) {
			LOGGER.warn("[creativecompat] {} cannot take the data over, the block stays as it is", made.getType(), e);
			return false;
		}
	}

	/** Changes every part of the block at {@code pos} into {@code to}. False: nothing was changed. */
	public static boolean swap(Level world, BlockPos pos, BlockState state, Block to) {
		if (world.isClientSide || level != null) return false;
		List<Part> parts = plan(world, pos, state, to);
		if (parts == null) return false;
		if (parts.size() == 1 && parts.get(0).entity == null) {
			// a plain block: a change like any other
			Part only = parts.get(0);
			boolean ticking = ticks(world, only);
			if (!world.setBlock(only.pos, only.now, Block.UPDATE_ALL)) return false;
			if (ticking) world.scheduleTick(only.pos, only.now.getBlock(), 1);
			return true;
		}
		SwapExtras.Before before = SwapExtras.before(world, parts.get(0).entity, to);
		if (before == SwapExtras.Before.REFUSED) return false;
		Set<BlockPos> at = new HashSet<>();
		parts.forEach(p -> at.add(p.pos));
		List<Part> done = new ArrayList<>();
		boolean all = true;
		begin(world, at);
		try {
			for (Part p : parts) {
				if (!put(world, p)) {
					all = false;
					break;
				}
				done.add(p);
			}
			if (!all) done.forEach(p -> restore(world, p));
		} finally {
			end();
		}
		if (!all) return false;
		for (Part p : parts) {
			if (ticks(world, p)) world.scheduleTick(p.pos, p.now.getBlock(), 1);
			BlockEntity entity = world.getBlockEntity(p.pos);
			if (entity != null) entity.setChanged();
		}
		SwapExtras.after(world, parts.stream().map(Part::pos).toList(), before);
		for (Part p : parts) {
			world.blockUpdated(p.pos, p.now.getBlock());
			world.updateNeighbourForOutputSignal(p.pos, p.now.getBlock());
		}
		return true;
	}

	private static boolean put(Level world, Part p) {
		if (p.data != null) world.removeBlockEntity(p.pos);
		if (!world.setBlock(p.pos, p.now, QUIET)) {
			if (p.data != null) giveBack(world, p);
			return false;
		}
		if (p.data != null) {
			BlockEntity made = world.getBlockEntity(p.pos);
			if (made != null) made.load(p.data.copy());
		}
		return true;
	}

	private static void restore(Level world, Part p) {
		if (p.data != null) world.removeBlockEntity(p.pos);
		world.setBlock(p.pos, p.old, QUIET);
		if (p.data != null) giveBack(world, p);
	}

	private static void giveBack(Level world, Part p) {
		p.entity.clearRemoved();
		world.setBlockEntity(p.entity);
	}

	/** A waiting tick is kept per block (an open sack looks for its players this way), so the new block needs its own. */
	private static boolean ticks(Level world, Part p) {
		return world instanceof ServerLevel server && server.getBlockTicks().hasScheduledTick(p.pos, p.old.getBlock());
	}

	private static void begin(BlockGetter world, Set<BlockPos> at) {
		thread = Thread.currentThread();
		places = at;
		level = world;
	}

	private static void end() {
		level = null;
		places = Set.of();
		thread = null;
	}
}
