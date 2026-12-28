// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.swap;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Block entities of cut blocks (perf.md 11.4, TODO {@code performance-and-server #53}). Every Compat gives its Quark chests,
 * Storage Drawers and Handcrafted furniture block entity types of their own ({@code everycomp:q_chest}). A cut chest loads as
 * the oak chest, but {@code BlockEntity.loadStatic} builds the type named in the save without looking at the block, so the
 * oak chest would not find its contents. An id alias cannot help: the woods that stay still use the type.
 *
 * <p>For a saved type in the swap lists' {@code block_entities} ({@link SwapLists#blockEntities()}) that does not fit the
 * block it sits on, while the listed target does, the tag loads as the target type. Everything else loads as saved. The
 * tag handed in is never changed.
 */
public final class BlockEntityRetype {
	private static final Logger LOGGER = LogUtils.getLogger();
	/** Saved types already named in the log, one line each. */
	private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

	private BlockEntityRetype() {}

	/** The tag {@code BlockEntity.loadStatic} should read: {@code tag} itself, or a copy of it with the target type's id. */
	public static CompoundTag onLoad(BlockPos pos, BlockState state, CompoundTag tag) {
		return onLoad(pos, state, tag, SwapLists.get().blockEntities());
	}

	static CompoundTag onLoad(BlockPos pos, BlockState state, CompoundTag tag, Map<String, String> table) {
		if (tag == null || state == null || table.isEmpty()) return tag;
		CompoundTag out = retype(tag, table, id -> fits(id, pos, state));
		if (out != tag && LOGGED.add(tag.getString("id")))
			LOGGER.info("[swaps] saved block entity {} on {} loads as {} (first at {})", tag.getString("id"),
					Registry.BLOCK.getKey(state.getBlock()), out.getString("id"), pos.toShortString());
		return out;
	}

	/**
	 * A copy of {@code tag} with the listed target as its {@code id} when the saved type is listed, does not fit the block and
	 * the target does; otherwise {@code tag} itself. {@code fits} says whether a block entity type id belongs to the block.
	 */
	static CompoundTag retype(CompoundTag tag, Map<String, String> table, Predicate<String> fits) {
		if (!tag.contains("id", Tag.TAG_STRING)) return tag;
		String saved = tag.getString("id");
		String target = table.get(saved);
		if (target == null || fits.test(saved) || !fits.test(target)) return tag;
		CompoundTag out = tag.copy();
		out.putString("id", target);
		return out;
	}

	/**
	 * True when the type lists the block as valid, or when the block itself makes this type. The second half matters:
	 * Handcrafted 2.0.6 registers {@code handcrafted:storage} with its cupboards only, though its drawers use it too.
	 */
	private static boolean fits(String id, BlockPos pos, BlockState state) {
		ResourceLocation key = ResourceLocation.tryParse(id);
		BlockEntityType<?> type = key == null ? null : Registry.BLOCK_ENTITY_TYPE.getOptional(key).orElse(null);
		if (type == null) return false;
		if (type.isValid(state)) return true;
		if (!(state.getBlock() instanceof EntityBlock block)) return false;
		try {
			BlockEntity own = block.newBlockEntity(pos, state);
			return own != null && own.getType() == type;
		} catch (RuntimeException e) {
			LOGGER.warn("[swaps] {} could not make its block entity, type check skipped: {}", state, e.toString());
			return false;
		}
	}
}
