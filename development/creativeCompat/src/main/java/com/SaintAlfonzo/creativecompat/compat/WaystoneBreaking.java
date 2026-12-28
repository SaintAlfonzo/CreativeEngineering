// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * A waystone or sharestone does not break under a tool that is too weak ({@code [waystones] rightToolOnly}). Vanilla only
 * slows such a tool down and drops nothing, which would lose the waystone and everybody's way to it.
 */
public final class WaystoneBreaking {

	private static final TagKey<Block> WAYSTONES = tag("waystones");
	private static final TagKey<Block> SHARESTONES = tag("sharestones");

	private WaystoneBreaking() {}

	private static TagKey<Block> tag(String name) {
		return TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation("waystones", name));
	}

	/** Both sides: the client shows no cracks, the server takes no block. */
	public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
		BlockState state = event.getState();
		if ((state.is(WAYSTONES) || state.is(SHARESTONES)) && CompatConfig.WAYSTONES.rightToolOnly.get()
				&& !event.getEntity().hasCorrectToolForDrops(state)) {
			event.setCanceled(true);
		}
	}
}
