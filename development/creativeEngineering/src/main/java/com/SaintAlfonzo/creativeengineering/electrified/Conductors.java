// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.HashMap;
import java.util.Map;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Which blocks conduct, by the tags {@code creativeengineering:conductive/<metal>} (kubejs tags/conductive_tags.js). */
final class Conductors {

	private static final Map<String, TagKey<Block>> TAGS = new HashMap<>();

	private Conductors() {}

	/** The metal of a conducting block, or null. */
	static String metal(BlockState state) {
		if (state.isAir()) return null;
		for (String entry : ElectrifiedConfig.CONDUCTIVITY.get()) {
			String metal = entry.substring(0, entry.indexOf('='));
			if (state.is(TAGS.computeIfAbsent(metal, m -> TagKey.create(Registry.BLOCK_REGISTRY,
					new ResourceLocation(CreativeEngineering.MODID, "conductive/" + m))))) return metal;
		}
		return null;
	}

	/** False for an open door, trapdoor or gate, which interrupts a row. */
	static boolean closed(BlockState state) {
		return !state.hasProperty(BlockStateProperties.OPEN) || !state.getValue(BlockStateProperties.OPEN);
	}
}
