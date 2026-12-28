// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.tools;

import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

/** The two framed doors of Dramatic Doors; none when that mod is missing. */
public final class TallDoors {

	private TallDoors() {}

	public static Block[] blocks() {
		return Stream.of("tall_framed_door", "tall_framed_iron_door").map(name -> new ResourceLocation("dramaticdoors", name))
				.filter(ForgeRegistries.BLOCKS::containsKey).map(ForgeRegistries.BLOCKS::getValue).toArray(Block[]::new);
	}
}
