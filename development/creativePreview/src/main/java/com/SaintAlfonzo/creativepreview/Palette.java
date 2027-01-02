// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The blocks of beds, waterlines, shores and banks (palettes.csv), laid in patches; and softer borders in the land's own ground. */
public final class Palette {
	/** One mix; a missing block means: keep what is there. */
	private record Mix(List<BlockState> blocks, List<Integer> weights, int sum) {
		BlockState pick(double v) {
			int k = (int) (v * sum);
			for (int i = 0; i < blocks.size(); i++) if ((k -= weights.get(i)) < 0) return blocks.get(i);
			return null;
		}
	}

	private static Map<String, Mix> mixes;

	private Palette() {
	}

	private static synchronized Map<String, Mix> mixes() {
		if (mixes != null) return mixes;
		Map<String, Mix> m = new HashMap<>();
		try (BufferedReader r = new BufferedReader(new InputStreamReader(Palette.class.getResourceAsStream("/creativepreview/palettes.csv"), StandardCharsets.UTF_8))) {
			for (String l; (l = r.readLine()) != null; ) {
				String[] c = l.split(",");
				if (l.startsWith("#") || c.length != 3 || c[0].equals("land")) continue;
				List<BlockState> blocks = new ArrayList<>();
				List<Integer> weights = new ArrayList<>();
				int sum = 0;
				for (String e : c[2].split(" ")) {
					int at = e.lastIndexOf(':'), w = Integer.parseInt(e.substring(at + 1));
					String id = e.substring(0, at);
					Block b = id.equals("keep") ? null : Registry.BLOCK.getOptional(new ResourceLocation(id)).orElse(null);
					if (b == null && !id.equals("keep")) {
						CreativePreview.LOG.warn("palettes: {} is not in this instance", id);
						continue;
					}
					blocks.add(b == null ? null : b.defaultBlockState());
					weights.add(w);
					sum += w;
				}
				m.put(c[0] + " " + c[1], new Mix(blocks, weights, sum));
			}
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
		return mixes = m;
	}

	/** The family of a biome, the same names as in flows.py, with cold land, beaches and badlands of their own. */
	public static String family(String biome) {
		String n = biome.substring(biome.indexOf(':') + 1);
		if (has(n, "beach", "ocean")) return "beach";
		if (has(n, "badlands", "mesa", "bryce", "painted")) return "badlands";
		if (has(n, "swamp", "marsh", "mangrove")) return "swamp";
		if (has(n, "jungle", "rainforest")) return "jungle";
		if (has(n, "cliff", "peak", "stony", "spire", "rocky", "mountain", "jagged", "volcan", "canyon", "chasm", "slopes", "caldera", "yosemite", "shield")) return "stone";
		if (has(n, "snowy", "frozen", "ice", "wintry", "siberian", "cold", "alpine")) return "cold";
		if (has(n, "desert", "sands", "savanna", "brushland", "shrubland", "oasis", "steppe")) return "dry";
		if (has(n, "highland", "windswept", "hills", "plateau", "grove")) return "hills";
		if (has(n, "forest", "taiga", "wood")) return "forest";
		return "plains";
	}

	static boolean has(String n, String... keys) {
		for (String k : keys) if (n.contains(k)) return true;
		return false;
	}

	/** One block for a place: mostly the same within a patch of about 5 blocks, a fifth of them mixed freely. */
	static BlockState pick(String biome, String family, String band, int x, int y, int z) {
		Map<String, Mix> all = mixes();
		Mix m = all.get(biome + " " + band);
		if (m == null) m = all.get(family + " " + band);
		if (m == null) m = all.get("any " + band);
		if (m == null || m.sum == 0) return null;
		double a = x + 2.4 * Noise.at(x, z, 6, 61), b = z + 2.4 * Noise.at(x, z, 6, 62);
		return m.pick(Noise.unit(x, z, 63 + y) < .2 ? Noise.unit(x, z, 64 + 31 * y) : Noise.unit((int) Math.floor(a / 5), (int) Math.floor(b / 5), 65 + Math.floorDiv(y, 4) + band.hashCode()));
	}

	private static String band(Shaper.Columns c, int n, double x, double z, boolean wet) {
		double d = c.d[n] + .9 * Noise.at(x, z, 5, 66);
		if (!c.lake[n] && c.fall[n] > .12 && d < 1.5) return "drop";
		if (!c.lake[n] && c.bend[n] < -.35 && d > -c.half[n] * .5 && d < 4) return "inside";
		if (!c.lake[n] && c.bend[n] > .5 && !wet && d < 3) return "steep";
		if (wet) return c.lake[n] ? d < -7 ? "lake_deep" : "lake_shallow" : d < -3 ? "deep" : "shallow";
		double w = 1.8 + 1.3 * Noise.at(x, z, 21, 67);
		return d < 1.2 ? "edge" : d < 1.2 + w ? "shore" : d < 5.5 + w ? "top" : null;
	}

	private static boolean ground(BlockState s) {
		return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.TERRACOTTA) || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY) || s.is(Blocks.CALCITE)
				|| s.is(Blocks.SANDSTONE) || s.is(Blocks.RED_SANDSTONE) || s.is(Blocks.COBBLESTONE) || s.is(Blocks.MOSSY_COBBLESTONE) || s.is(Blocks.SNOW_BLOCK);
	}

	/** After the land's own grass and sand. */
	static void lay(PreviewWorld w, ChunkAccess chunk, Shaper.Columns c) {
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		Heightmap h = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
		int[] top = new int[256];
		BlockState[][] was = new BlockState[256][3];
		for (int n = 0; n < 256; n++) {
			top[n] = h.getFirstAvailable(n & 15, n >> 4) - 1;
			for (int k = 0; k < 3; k++) was[n][k] = chunk.getBlockState(p.set(x0 + (n & 15), top[n] - k, z0 + (n >> 4)));
		}
		for (int n = 0; n < 256; n++) {
			int i = n & 15, j = n >> 4, x = x0 + i, z = z0 + j, t = top[n];
			if (t < -50) continue;
			String biome = w.biomes[w.biome(x, z)], family = family(biome);
			if (t > Shaper.SEA) {
				// hard borders between two grounds get frayed (RIV-157)
				int a = Math.min(Math.max(i + (int) Math.round(2.6 * (Noise.unit(x, z, 71) - .5) + 1.6 * Noise.at(x, z, 4, 72)), 0), 15), b = Math.min(Math.max(j + (int) Math.round(2.6 * (Noise.unit(x, z, 73) - .5) + 1.6 * Noise.at(x, z, 4, 74)), 0), 15), m = b * 16 + a;
				if (m != n && Math.abs(top[m] - t) <= 3 && was[m][0] != was[n][0] && ground(was[m][0]) && ground(was[n][0]))
					for (int k = 0; k < 3; k++) if (ground(was[m][k]) && ground(was[n][k])) chunk.setBlockState(p.set(x, t - k, z), was[m][k], false);
				// no grass and earth smeared down a steep face (RIV-147)
				int low = t;
				for (int k = 0; k < 4; k++) {
					int u = i + (k == 0 ? 1 : k == 1 ? -1 : 0), v = j + (k == 2 ? 1 : k == 3 ? -1 : 0);
					if (u >= 0 && v >= 0 && u < 16 && v < 16) low = Math.min(low, top[v * 16 + u]);
				}
				if (t - low >= 4) {
					BlockState rock = null;
					for (int y = t - 1; y > t - 9 && rock == null; y--) {
						BlockState s = chunk.getBlockState(p.set(x, y, z));
						if (!s.isAir() && !s.is(BlockTags.DIRT) && s.getFluidState().isEmpty()) rock = s;
					}
					if (rock != null) for (int y = t - 1; y > low && y > t - 9; y--) if (chunk.getBlockState(p.set(x, y, z)).is(BlockTags.DIRT)) chunk.setBlockState(p, rock, false);
				}
			}
			if (!c.any || c.top[n] == Shaper.NONE || c.roof[n] != Shaper.NONE || c.amount[n] == 0 || c.d[n] > 12) continue;
			boolean wet = c.water[n] != Shaper.NONE;
			String band = band(c, n, x, z, wet);
			if (band == null || !wet && t <= Shaper.SEA - 1) continue;
			for (int k = 0; k < (wet ? 3 : 2); k++) {
				BlockState s = pick(biome, family, band, x, 0, z);
				if (s == null || !wet && k > 0 && band.equals("top")) break;
				p.set(x, t - k, z);
				if (!chunk.getBlockState(p).isAir() && chunk.getBlockState(p).getFluidState().isEmpty()) chunk.setBlockState(p, s, false);
			}
		}
	}
}
