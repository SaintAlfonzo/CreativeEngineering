// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.convert;

import com.SaintAlfonzo.creativecommon.swap.ItemMergeCore.StackRule;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * Stacks of old framed and copycat items (Creative Common's swap/ItemMerges finds them). A plain stack gets the new id; one
 * that carries a block entity goes through {@link FrameConverter}, and stays where the new block's slot is only known once it
 * is placed. A double slab or panel is two of the new slabs.
 */
public final class FrameStacks {

	private static final String BLOCK_ENTITY = "BlockEntityTag";
	private static final Set<String> DOUBLE = Set.of("framedblocks:framed_double_slab", "framedblocks:framed_double_panel");
	/** Several slots, or two blocks from one item: a carried block entity has no certain place. */
	private static final Set<String> NO_DATA = Set.of("copycats:copycat_slab", "copycats:copycat_board", "copycats:copycat_byte",
			"copycats:copycat_door", "framedblocks:framed_iron_door");

	private FrameStacks() {}

	/** @param known item ids that exist; a pair with an unknown side gets no rule */
	public static Map<String, StackRule> rules(Map<String, String> converts, Predicate<String> known, FrameConverter.Env env, BooleanSupplier on) {
		Map<String, StackRule> out = new HashMap<>();
		converts.forEach((from, to) -> {
			if (known.test(from) && known.test(to)) out.put(from, new Rule(from, to, env, on));
		});
		return out;
	}

	private record Rule(String from, String to, FrameConverter.Env env, BooleanSupplier on) implements StackRule {

		@Override
		public CompoundTag convert(CompoundTag stack) {
			if (!on.getAsBoolean()) return null;
			CompoundTag tag = stack.getCompound("tag");
			if (tag.contains("BlockStateTag")) return null;
			if (tag.contains(BLOCK_ENTITY, Tag.TAG_COMPOUND)) {
				if (NO_DATA.contains(to)) return null;
				CompoundTag data = tag.getCompound(BLOCK_ENTITY);
				Map<String, String> placed = from.equals("framedblocks:framed_vertical_stairs") ? Map.of("type", "vertical") : Map.of();
				FrameConverter.Result r = FrameConverter.convert(from, placed, data, env);
				if (!r.converted()) return null;
				CompoundTag out = r.data().copy();
				if (!data.contains("id")) out.remove("id");
				tag.put(BLOCK_ENTITY, out);
			}
			stack.putString("id", to);
			return stack;
		}

		@Override
		public int factor() {
			return DOUBLE.contains(from) ? 2 : 1;
		}
	}
}
