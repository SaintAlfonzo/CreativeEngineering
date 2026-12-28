// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Mossy, overgrown, rusty, dirty, sooty, sandy, ashen, muddy and flowered blocks and their clean twins
 * (feature_writeup/dyeing.md 3.6, 3.7). The pairs are {@code data/creativecompat/dyeing/unclean_blocks.csv}, written by
 * {@code tools/gen_unclean_blocks.py}; a pair with a block that is not installed is left out.
 */
public final class UncleanBlocks {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String FILE = "/data/creativecompat/dyeing/unclean_blocks.csv";

	/** {@code tool}: "shears", "hoe" or empty, beside soap. */
	public record Pair(Block to, String state, String tool) {
	}

	private static volatile Map<Block, Pair> pairs;

	private UncleanBlocks() {}

	/** What soap leaves of {@code block}; null when it is clean. */
	@Nullable
	static Block soaped(Block block) {
		Pair pair = pairs().get(block);
		return pair == null ? null : pair.to;
	}

	/** What {@code tool} leaves of {@code block}; null when that tool does nothing here. */
	@Nullable
	static Block tooled(Block block, String tool) {
		Pair pair = pairs().get(block);
		return pair != null && pair.tool.equals(tool) ? pair.to : null;
	}

	public static Map<Block, Pair> pairs() {
		Map<Block, Pair> map = pairs;
		if (map == null) pairs = map = read();
		return map;
	}

	private static Map<Block, Pair> read() {
		Map<Block, Pair> out = new IdentityHashMap<>();
		try (InputStream in = UncleanBlocks.class.getResourceAsStream(FILE)) {
			if (in == null) throw new IOException(FILE + " is not in the jar");
			BufferedReader lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			lines.readLine();
			for (String line; (line = lines.readLine()) != null; ) {
				String[] cell = line.split(",", -1);
				if (cell.length < 4) continue;
				Block from = block(cell[0]);
				Block to = block(cell[1]);
				if (from != null && to != null) out.put(from, new Pair(to, cell[2], cell[3]));
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.error("[creativecompat] no soap or tool cleaning of mossy, rusty and dirty blocks", e);
		}
		return out;
	}

	@Nullable
	private static Block block(String id) {
		ResourceLocation key = new ResourceLocation(id);
		return ForgeRegistries.BLOCKS.containsKey(key) ? ForgeRegistries.BLOCKS.getValue(key) : null;
	}
}
