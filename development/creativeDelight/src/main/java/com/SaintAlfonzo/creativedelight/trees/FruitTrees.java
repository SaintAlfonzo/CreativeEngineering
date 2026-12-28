// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.trees;

import com.SaintAlfonzo.creativedelight.CDConfig;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The fruit trees that can keep growing (alcohol/vineryport #28; {@code [fruit_tree_growth]}): config key, leaves and
 * log of each. The switches are read once per server start: a chunk section counts its randomly ticking states when they
 * are set and when they go, so the answer of {@link #ticks} must not change while a leaf sits in a loaded chunk.
 */
public final class FruitTrees {

	/** One tree: its key under {@code [fruit_tree_growth.trees]}, its leaves and its log. */
	public record Tree(String key, Block leaves, Block log, int index) {}

	/** Config key -> {leaves id, log id}. */
	private static final Map<String, String[]> TABLE = new LinkedHashMap<>();

	static {
		TABLE.put("apple", new String[] {"vinery:apple_leaves", "vinery:apple_log"});
		TABLE.put("cherry", new String[] {"vinery:cherry_leaves", "vinery:cherry_log"});
		// Fruits Delight's trees stand on vanilla logs (FDTrees)
		fruitsDelight("bayberry", "spruce_log");
		fruitsDelight("durian", "jungle_log");
		fruitsDelight("fig", "oak_log");
		fruitsDelight("hawberry", "spruce_log");
		fruitsDelight("kiwi", "jungle_log");
		fruitsDelight("lychee", "jungle_log");
		fruitsDelight("mango", "jungle_log");
		fruitsDelight("mangosteen", "oak_log");
		fruitsDelight("orange", "oak_log");
		fruitsDelight("peach", "jungle_log");
		fruitsDelight("pear", "birch_log");
		fruitsDelight("persimmon", "spruce_log");
	}

	private static void fruitsDelight(String name, String log) {
		TABLE.put(name, new String[] {"fruitsdelight:" + name + "_leaves", "minecraft:" + log});
	}

	/** Leaves -> tree, the switched-on trees only; null until the first lookup after the config has loaded. */
	@Nullable
	private static volatile Map<Block, Tree> on;

	private FruitTrees() {}

	public static Iterable<String> keys() {
		return TABLE.keySet();
	}

	/** The switches apply from the next server start (also a world opened again in the same session). */
	public static void onServerAboutToStart(ServerAboutToStartEvent event) {
		on = null;
	}

	/** The switched-on tree these leaves belong to, or null. */
	@Nullable
	public static Tree of(Block leaves) {
		Map<Block, Tree> map = on;
		if (map == null) {
			if (!CDConfig.SPEC.isLoaded()) return null;
			on = map = build();
		}
		return map.get(leaves);
	}

	/** Natural leaves of a switched-on tree take random ticks, whatever their fruit state. */
	public static boolean ticks(BlockState state) {
		return !state.getValue(LeavesBlock.PERSISTENT) && of(state.getBlock()) != null;
	}

	private static Map<Block, Tree> build() {
		Map<Block, Tree> map = new IdentityHashMap<>();
		int i = 0;
		for (Map.Entry<String, String[]> e : TABLE.entrySet()) {
			i++;
			if (!CDConfig.FRUIT_TREES.on(e.getKey())) continue;
			Block leaves = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(e.getValue()[0]));
			Block log = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(e.getValue()[1]));
			if (leaves instanceof LeavesBlock && log != null && log != Blocks.AIR) {
				map.put(leaves, new Tree(e.getKey(), leaves, log, i));
			}
		}
		return map;
	}
}
