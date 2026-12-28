// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * A waystone or sharestone does not break under a tool that is too weak ({@code [waystones] rightToolOnly}). The tool
 * tags alone do nothing here: Waystones' blocks ask for no tool, so a bare hand would take them too.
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
		if (tooWeak(event.getEntity().getMainHandItem(), event.getState()) && CompatConfig.WAYSTONES.rightToolOnly.get()) {
			event.setCanceled(true);
		}
	}

	/** Asks the held stack; {@code Player.hasCorrectToolForDrops} is always true for a block that asks for no tool. */
	static boolean tooWeak(ItemStack held, BlockState state) {
		return (state.is(WAYSTONES) || state.is(SHARESTONES)) && !held.isCorrectToolForDrops(state);
	}
}
