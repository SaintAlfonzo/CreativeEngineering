// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.world.level.ChunkPos;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * One world file of continents_src/world_export.py: the numbers that replace the land, range and erosion noises, the
 * biomes, the outline, and the lakes and rivers of one roll. Read once, never changed.
 */
public final class PreviewWorld {
	/** A grid of numbers; the value of a cell stands at its middle. */
	public record Grid(float[] v, double x0, double z0, int w, int h, double step) {
		public double at(double x, double z) {
			double a = Math.min(Math.max((x - x0) / step - .5, 0), w - 1.001), b = Math.min(Math.max((z - z0) / step - .5, 0), h - 1.001);
			int i = (int) b, j = (int) a, n = i * w + j;
			double u = b - i, t = a - j;
			return (v[n] * (1 - t) + v[n + 1] * t) * (1 - u) + (v[n + w] * (1 - t) + v[n + w + 1] * t) * u;
		}

		/**
		 * For a grid whose values jump between minus and plus without passing zero (the ranges: a value near zero is a river
		 * of the pack): the size is blended, the sign is that of the nearest value.
		 */
		public double signed(double x, double z) {
			double a = Math.min(Math.max((x - x0) / step - .5, 0), w - 1.001), b = Math.min(Math.max((z - z0) / step - .5, 0), h - 1.001);
			int i = (int) b, j = (int) a, n = i * w + j;
			double u = b - i, t = a - j;
			double size = (Math.abs(v[n]) * (1 - t) + Math.abs(v[n + 1]) * t) * (1 - u) + (Math.abs(v[n + w]) * (1 - t) + Math.abs(v[n + w + 1]) * t) * u;
			return v[n + (u >= .5 ? w : 0) + (t >= .5 ? 1 : 0)] < 0 ? -size : size;
		}

		public boolean has(double x, double z) {
			return x >= x0 && z >= z0 && x < x0 + w * step && z < z0 + h * step;
		}

		public double min() {
			double m = Double.MAX_VALUE;
			for (float f : v) m = Math.min(m, f);
			return m;
		}

		public double max() {
			double m = -Double.MAX_VALUE;
			for (float f : v) m = Math.max(m, f);
			return m;
		}
	}

	public enum Kind { VALLEY, TUNNEL, ELEVATED }

	/** A lake above sea level: blocks to its shore (negative inside), its depth in the middle, and whether ice covers it. */
	public record Lake(int level, Grid edge, double depth, boolean ice) {
	}

	/** One point of a river. {@code bend}: -1 to 1, which side is the outside of a curve; {@code lush}: how much grows in a tunnel. */
	public record Point(double x, double z, double level, double half, double depth, double valley, double roof, double bend, double lush, double speed) {
	}

	/** Ten blocks of a river. {@code falls}: it ends at a cliff and falls into the sea. */
	public record Piece(int river, Kind kind, boolean falls, Point a, Point b) {
	}

	public final String name;
	public final long seed;
	public final Grid continents, ridges, erosion, lift, ground, calm, plug;
	public final String[] biomes;
	public final int lookX, lookZ, chunks, minX, minZ, sizeX, sizeZ;
	public final List<Lake> lakes = new ArrayList<>();
	private final byte[] biome, mask;
	private final int bx0, bz0, bw, bh, bstep;
	private final Map<Long, List<Piece>> pieces = new HashMap<>();
	private final Map<Long, List<Lake>> near = new java.util.concurrent.ConcurrentHashMap<>();

	public PreviewWorld(Path file) throws IOException {
		try (ZipFile zip = new ZipFile(file.toFile())) {
			JsonObject meta = JsonParser.parseString(new String(read(zip, "meta.json"), StandardCharsets.UTF_8)).getAsJsonObject();
			name = meta.get("name").getAsString();
			seed = Long.parseLong(meta.get("seed").getAsString());
			JsonObject g = meta.getAsJsonObject("grid");
			continents = grid(zip, "continents", g);
			ridges = grid(zip, "ridges", g);
			erosion = grid(zip, "erosion", g);
			lift = grid(zip, "lift", g);
			ground = grid(zip, "ground", g);
			calm = grid(zip, "calm", g);
			plug = grid(zip, "plug", g);
			JsonObject b = meta.getAsJsonObject("biomes");
			bx0 = b.get("x0").getAsInt();
			bz0 = b.get("z0").getAsInt();
			bw = b.get("w").getAsInt();
			bh = b.get("h").getAsInt();
			bstep = b.get("step").getAsInt();
			biome = read(zip, "biomes");
			JsonArray names = b.getAsJsonArray("names");
			biomes = new String[names.size()];
			for (int i = 0; i < biomes.length; i++) biomes[i] = names.get(i).getAsString();
			JsonObject c = meta.getAsJsonObject("chunks");
			minX = c.get("x0").getAsInt();
			minZ = c.get("z0").getAsInt();
			sizeX = c.get("w").getAsInt();
			sizeZ = c.get("h").getAsInt();
			mask = read(zip, "mask");
			int n = 0;
			for (byte m : mask) n += m;
			chunks = n;
			JsonArray look = meta.getAsJsonArray("look");
			lookX = look.get(0).getAsInt();
			lookZ = look.get(1).getAsInt();
			for (var e : meta.getAsJsonArray("lakes")) {
				JsonObject l = e.getAsJsonObject();
				int size = l.get("n").getAsInt();
				l.addProperty("w", size);
				l.addProperty("h", size);
				String f = l.get("file").getAsString();
				lakes.add(new Lake(l.get("level").getAsInt(), grid(zip, f + "_edge", l), l.get("depth").getAsDouble(), l.get("ice").getAsBoolean()));
			}
			int k = 0;
			for (var e : meta.getAsJsonArray("rivers")) river(k++, e.getAsJsonObject());
		}
	}

	private static byte[] read(ZipFile zip, String entry) throws IOException {
		ZipEntry e = zip.getEntry(entry);
		if (e == null) throw new IOException(zip.getName() + " has no " + entry);
		try (var in = zip.getInputStream(e)) {
			return in.readAllBytes();
		}
	}

	private static Grid grid(ZipFile zip, String entry, JsonObject o) throws IOException {
		ByteBuffer b = ByteBuffer.wrap(read(zip, entry)).order(ByteOrder.LITTLE_ENDIAN);
		float[] v = new float[b.remaining() / 4];
		b.asFloatBuffer().get(v);
		return new Grid(v, o.get("x0").getAsDouble(), o.get("z0").getAsDouble(), o.get("w").getAsInt(), o.get("h").getAsInt(), o.get("step").getAsDouble());
	}

	private void river(int number, JsonObject o) {
		Kind kind = Kind.valueOf(o.get("kind").getAsString().toUpperCase(java.util.Locale.ROOT));
		boolean falls = o.get("falls").getAsBoolean();
		Point a = null;
		for (var e : o.getAsJsonArray("points")) {
			double[] v = new double[10];
			for (int i = 0; i < 10; i++) v[i] = e.getAsJsonArray().get(i).getAsDouble();
			Point p = new Point(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], v[9]);
			if (a != null) {
				Piece s = new Piece(number, kind, falls, a, p);
				// tunnels reach as far as the widest valley: it has to end where one begins
				double r = (kind == Kind.TUNNEL ? 175 : 12 + 1.5 * Math.max(a.valley, p.valley)) + 1.5 * Math.max(a.half, p.half);
				for (int cx = (int) Math.floor((Math.min(a.x, p.x) - r) / 16); cx <= Math.floor((Math.max(a.x, p.x) + r) / 16); cx++)
					for (int cz = (int) Math.floor((Math.min(a.z, p.z) - r) / 16); cz <= Math.floor((Math.max(a.z, p.z) + r) / 16); cz++)
						pieces.computeIfAbsent(ChunkPos.asLong(cx, cz), k -> new ArrayList<>()).add(s);
			}
			a = p;
		}
	}

	/** The river pieces that can change something in this chunk. */
	public List<Piece> pieces(ChunkPos pos) {
		return pieces.getOrDefault(pos.toLong(), List.of());
	}

	/** Lakes whose reshaped shore can touch the chunk of this block. */
	public List<Lake> lakesNear(int x, int z) {
		return near.computeIfAbsent(ChunkPos.asLong(x >> 4, z >> 4), k -> {
			int x0 = x >> 4 << 4, z0 = z >> 4 << 4;
			return lakes.stream().filter(l -> x0 + 15 >= l.edge.x0 && z0 + 15 >= l.edge.z0 && x0 < l.edge.x0 + l.edge.w * l.edge.step && z0 < l.edge.z0 + l.edge.h * l.edge.step).toList();
		});
	}

	/** Blocks to the nearest river or lake of the file, negative in the water, 99 when far; tunnels do not count. */
	public double water(double x, double z) {
		double d = 99;
		for (Lake l : lakesNear((int) Math.floor(x), (int) Math.floor(z))) if (l.edge.has(x, z)) d = Math.min(d, l.edge.at(x, z));
		Shaper.Near n = new Shaper.Near();
		for (Piece p : pieces.getOrDefault(ChunkPos.asLong((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4), List.of())) if (p.kind != Kind.TUNNEL) n.look(p, x, z, Shaper.wobble(x, z));
		return Math.min(d, n.d);
	}

	/** Is this chunk inside the outline; outside it nothing is generated. */
	public boolean inside(int cx, int cz) {
		int a = cx - minX, b = cz - minZ;
		return a >= 0 && b >= 0 && a < sizeX && b < sizeZ && mask[b * sizeX + a] != 0;
	}

	/** Index into {@link #biomes} at a block; the borders of the 20-block cells are bent a little so that no squares show. */
	public int biome(int x, int z) {
		double a = x + 7 * Math.sin(x * .061 + z * .117) + 5 * Math.sin(z * .23 - x * .09), b = z + 7 * Math.sin(z * .067 - x * .109) + 5 * Math.sin(x * .21 + z * .08);
		int i = Math.min(Math.max((int) Math.floor((b - bz0) / bstep), 0), bh - 1), j = Math.min(Math.max((int) Math.floor((a - bx0) / bstep), 0), bw - 1);
		return biome[i * bw + j] & 255;
	}

	/** Which biomes occur at all. */
	public boolean[] used() {
		boolean[] on = new boolean[biomes.length];
		for (byte b : biome) on[b & 255] = true;
		return on;
	}
}
