// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.tools;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.MaterialItemStorage;
import com.copycatsplus.copycats.utility.BlockEntityUtils;
import com.simibubi.create.AllBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * One view on the two kinds of copycat data: blocks with one inner block (slot {@link #ONE}) and blocks with one per part
 * (slot = the part's name). Writes here are raw: nothing drops, no neighbor is asked for its texture; call {@link #sync}.
 */
public final class CopycatSlots {

	public static final String ONE = "";

	/** What one part holds: the inner block, the item paid for it (empty when another part paid), connected textures. */
	public record Slot(String name, BlockState material, ItemStack item, boolean connected) {

		public boolean filled() {
			return !AllBlocks.COPYCAT_BASE.has(material);
		}
	}

	private CopycatSlots() {}

	/** The parts that exist in this state, in a fixed order. */
	public static List<String> names(BlockState state, ICopycatBlockEntity be) {
		if (!(be instanceof IMultiStateCopycatBlockEntity) || !(state.getBlock() instanceof IMultiStateCopycatBlock block)) return List.of(ONE);
		return parts(state, block);
	}

	public static List<String> parts(BlockState state, IMultiStateCopycatBlock block) {
		return block.storageProperties().stream().filter(p -> block.partExists(state, p)).sorted().toList();
	}

	public static Slot get(ICopycatBlockEntity be, String name) {
		if (be instanceof IMultiStateCopycatBlockEntity multi && !name.equals(ONE)) {
			MaterialItemStorage.MaterialItem m = multi.getMaterialItemStorage().getMaterialItem(name);
			return m == null ? empty(name) : new Slot(name, m.material(), m.consumedItem(), m.enableCT());
		}
		return new Slot(name, be.getMaterial(), be.getConsumedItem(), be.isCTEnabled());
	}

	public static List<Slot> all(BlockState state, ICopycatBlockEntity be) {
		return names(state, be).stream().map(n -> get(be, n)).toList();
	}

	public static Slot empty(String name) {
		return new Slot(name, AllBlocks.COPYCAT_BASE.getDefaultState(), ItemStack.EMPTY, true);
	}

	public static void put(ICopycatBlockEntity be, Slot slot) {
		if (be instanceof IMultiStateCopycatBlockEntity multi && !slot.name().equals(ONE)) {
			multi.getMaterialItemStorage().storeMaterialItem(slot.name(),
					new MaterialItemStorage.MaterialItem(slot.material(), slot.item().copy(), slot.connected()));
			return;
		}
		be.setMaterialInternal(slot.material());
		be.setConsumedItemInternal(slot.item().copy());
		be.setCTEnabledInternal(slot.connected());
	}

	/** Takes everything out, items included, and returns it. The caller puts it back or hands it out. */
	public static List<Slot> takeAll(ICopycatBlockEntity be) {
		List<Slot> out = new ArrayList<>();
		List<String> names = be instanceof IMultiStateCopycatBlockEntity multi
				? List.copyOf(multi.getMaterialItemStorage().getAllProperties()) : List.of(ONE);
		for (String name : names) {
			out.add(get(be, name));
			put(be, empty(name));
		}
		return out;
	}

	/** Saves, sends to clients, redraws, relights. */
	public static void sync(ICopycatBlockEntity be) {
		be.notifyUpdate();
		BlockEntityUtils.redraw((BlockEntity) be);
	}

	/** The part under the click, or null when the click hit none. */
	public static String hit(BlockState state, Level level, BlockPos pos, BlockHitResult hit, ICopycatBlockEntity be) {
		if (!(be instanceof IMultiStateCopycatBlockEntity) || !(state.getBlock() instanceof IMultiStateCopycatBlock block)) return ONE;
		String name = block.getPropertyFromInteraction(state, level, pos, hit, true);
		return name != null && block.storageProperties().contains(name) && block.partExists(state, name) ? name : null;
	}
}
