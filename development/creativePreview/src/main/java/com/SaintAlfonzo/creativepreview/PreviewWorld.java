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

	/** A lake above sea level: blocks to its shore (negative inside) and the ground of its basin. */
	public record Lake(int level, Grid edge, Grid bed) {
	}

	/** Ten blocks of a river: both ends with the height of the water, half the width and the rise of the banks. */
	public record Piece(Kind kind, double x0, double z0, double l0, double h0, double s0, double x1, double z1, double l1, double h1,
						double s1, double join0, double join1) {
	}

	public final String name;
	public final long seed;
	public final Grid continents, ridges, erosion, lift, ground;
	public final String[] biomes;
	public final int lookX, lookZ, chunks, minX, minZ, sizeX, sizeZ;
	public final List<Lake> lakes = new ArrayList<>();
	private final byte[] biome, mask;
	private final int bx0, bz0, bw, bh, bstep;
	private final Map<Long, List<Piece>> pieces = new HashMap<>();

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
				lakes.add(new Lake(l.get("level").getAsInt(), grid(zip, f + "_edge", l), grid(zip, f + "_bed", l)));
			}
			for (var e : meta.getAsJsonArray("rivers")) river(e.getAsJsonObject());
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

	private void river(JsonObject o) {
		Kind kind = Kind.valueOf(o.get("kind").getAsString().toUpperCase(java.util.Locale.ROOT));
		JsonArray join = o.getAsJsonArray("join"), points = o.getAsJsonArray("points");
		double j0 = join.get(0).getAsDouble(), j1 = join.get(1).getAsDouble();
		double[] a = null;
		for (var e : points) {
			double[] p = new double[5];
			for (int i = 0; i < 5; i++) p[i] = e.getAsJsonArray().get(i).getAsDouble();
			if (a != null) {
				Piece s = new Piece(kind, a[0], a[1], a[2], a[3], a[4], p[0], p[1], p[2], p[3], p[4], j0, j1);
				double r = (kind == Kind.TUNNEL ? 4 : j1) + Math.max(a[3], p[3]);
				for (int cx = (int) Math.floor((Math.min(a[0], p[0]) - r) / 16); cx <= Math.floor((Math.max(a[0], p[0]) + r) / 16); cx++)
					for (int cz = (int) Math.floor((Math.min(a[1], p[1]) - r) / 16); cz <= Math.floor((Math.max(a[1], p[1]) + r) / 16); cz++)
						pieces.computeIfAbsent(ChunkPos.asLong(cx, cz), k -> new ArrayList<>()).add(s);
			}
			a = p;
		}
	}

	/** The river pieces that can change something in this chunk. */
	public List<Piece> pieces(ChunkPos pos) {
		return pieces.getOrDefault(pos.toLong(), List.of());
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
