// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

/**
 * The world temperature rules as pure functions (plan_cold_sweat.md 2.2 to 2.5; rows temperature #2 to #4). The
 * Minecraft side ({@link WorldTemperature}) only gathers the inputs (climate, season, height, weather, time, the chunk's
 * surface height, cave biome) and calls {@link #overworld}; the harness and the height graph (tools/temperature_test)
 * call the same methods, so the graph shows what the game computes.
 *
 * Overworld order (2.2): biome and season, then height, then weather, then time of day; below the underground line
 * a cave biome or the depth curve replaces all of them. Fluids and heat sources (later phases) come after.
 */
public final class TempCurves {

	private TempCurves() {}

	/** Height table rows (2.4). */
	public enum HeightRow { TEMPERATE, COLD, FROZEN, WARM }

	/** The pack's climate for a biome: Creative Calendar's season types, plus extreme cold and seasonless. */
	public enum Climate {
		TEMPERATE, COLD, TROPICAL, DRY, ARID, FROZEN, EXTREME_COLD, SEASONLESS,
		PERMANENT_SPRING, PERMANENT_SUMMER, PERMANENT_AUTUMN, PERMANENT_WINTER;

		public HeightRow row() {
			return switch (this) {
				case TEMPERATE, PERMANENT_SPRING, PERMANENT_AUTUMN -> HeightRow.TEMPERATE;
				case COLD -> HeightRow.COLD;
				case FROZEN, EXTREME_COLD, PERMANENT_WINTER -> HeightRow.FROZEN;
				default -> HeightRow.WARM;
			};
		}

		/** Warm, arid, dry and tropical biomes: thunder cools them 1 level, even without rain (2.3). */
		public boolean warmWeather() {
			return this == TROPICAL || this == DRY || this == ARID || this == PERMANENT_SUMMER;
		}
	}

	public enum Precip { NONE, RAIN, SNOW }

	// ── biome and season ────────────────────────────────────────────────

	/**
	 * The biome's temperature now. {@code sub} is the Serene Seasons sub-season ordinal (0 = Early Spring .. 11 = Late
	 * Winter), {@code tropical} its tropical season ordinal (0 = Early Dry .. 5 = Late Wet).
	 */
	public static double base(Climate c, int sub, int tropical, TempParams p) {
		return switch (c) {
			case TEMPERATE -> pick(p.temperate, sub);
			case COLD -> pick(p.cold, sub);
			case TROPICAL -> pick(p.tropical, tropical);
			case DRY -> pick(p.dry, tropical);
			case ARID -> p.arid;
			case FROZEN -> p.frozen;
			case EXTREME_COLD -> p.extremeCold;
			case SEASONLESS -> p.seasonless;
			case PERMANENT_SPRING -> p.permanentSpring;
			case PERMANENT_SUMMER -> p.permanentSummer;
			case PERMANENT_AUTUMN -> p.permanentAutumn;
			case PERMANENT_WINTER -> p.permanentWinter;
		};
	}

	/** The coldest the biome gets in a year (lets the snow check skip the season lookup). */
	public static double minBase(Climate c, TempParams p) {
		return switch (c) {
			case TEMPERATE -> min(p.temperate);
			case COLD -> min(p.cold);
			case TROPICAL -> min(p.tropical);
			case DRY -> min(p.dry);
			default -> base(c, 0, 0, p);
		};
	}

	private static double pick(double[] values, int i) {
		if (values.length == 0) return 50;
		return values[Math.floorMod(i, values.length)];
	}

	private static double min(double[] values) {
		double m = Double.MAX_VALUE;
		for (double v : values) m = Math.min(m, v);
		return values.length == 0 ? 50 : m;
	}

	// ── height (2.4) ────────────────────────────────────────────────────

	public static double[] heightPoints(HeightRow row, TempParams p) {
		return switch (row) {
			case TEMPERATE -> p.heightTemperate;
			case COLD -> p.heightCold;
			case FROZEN -> p.heightFrozen;
			case WARM -> p.heightWarm;
		};
	}

	/** Points the height takes off at {@code y}: 0 up to heightStartY, then linear through the row's points, held above. */
	public static double heightOffset(HeightRow row, double y, TempParams p) {
		if (y <= p.heightStartY) return 0;
		double[] pts = heightPoints(row, p);
		double y0 = p.heightStartY, v0 = 0;
		for (int i = 0; i + 1 < pts.length; i += 2) {
			double y1 = pts[i], v1 = pts[i + 1];
			if (y <= y1) return y1 <= y0 ? v1 : lerp(y, y0, v0, y1, v1);
			y0 = y1;
			v0 = v1;
		}
		return v0;
	}

	/**
	 * Height snow (2.4, replaces the snow line): true when the biome's season temperature plus the height offset is cold
	 * or colder at {@code y}. Below heightStartY height never decides (the season's own snow rules do).
	 */
	public static boolean heightSnows(Climate c, int sub, int tropical, double y, TempParams p) {
		if (y <= p.heightStartY) return false;
		double off = heightOffset(c.row(), y, p);
		double coldTop = p.edges[1];
		if (minBase(c, p) + off > coldTop) return false;
		return base(c, sub, tropical, p) + off <= coldTop;
	}

	// ── weather (2.3) ───────────────────────────────────────────────────

	/** {@code t} moved by {@code offset}, but not below {@code floor} (and never raised by the floor). */
	static double withFloor(double t, double offset, double floor) {
		return Math.max(t + offset, Math.min(t, floor));
	}

	/**
	 * Weather, only with sky access (the caller passes 0 levels without it). {@code rain} and {@code thunder} are the
	 * level's rain and thunder strength (0 to 1, so the change fades in and out with the weather); {@code precip} is what
	 * actually falls on this column now. The coldest applicable rule wins; they do not add up.
	 */
	public static double weather(double t, Climate c, double rain, double thunder, Precip precip, TempParams p) {
		double out = t;
		if (rain > 0 && precip == Precip.RAIN) out = Math.min(out, withFloor(t, p.rain * rain, p.rainFloor));
		if (rain > 0 && precip == Precip.SNOW) out = Math.min(out, withFloor(t, p.snow * rain, p.snowFloor));
		if (thunder > 0) {
			if (c.warmWeather()) out = Math.min(out, t + p.thunderWarm * thunder);
			else if (precip == Precip.SNOW) out = Math.min(out, withFloor(t, p.blizzard * thunder, p.blizzardFloor));
			else out = Math.min(out, withFloor(t, p.thunderCold * thunder, p.thunderColdFloor));
		}
		return out;
	}

	// ── time of day (2.3) ───────────────────────────────────────────────

	/** Offset for the day time (ticks; 6000 noon, 18000 midnight): 0 around noon, {@code night} around midnight. */
	public static double timeOffset(long dayTime, TempParams p) {
		double d = Math.floorMod(dayTime, 24000L);
		double fromNoon = Math.abs(d - 6000);
		if (fromNoon > 12000) fromNoon = 24000 - fromNoon;
		double flat = Math.max(0, Math.min(6000, p.flatTicks));
		if (fromNoon <= flat) return 0;
		if (fromNoon >= 12000 - flat) return p.night;
		double f = (fromNoon - flat) / (12000 - 2 * flat);
		return p.night * (1 - Math.cos(Math.PI * f)) / 2;
	}

	// ── underground (2.5) ───────────────────────────────────────────────

	/** Underground starts below this y. {@code surfaceY} is the chunk's saved surface, NaN when unknown. */
	public static double undergroundLine(double surfaceY, TempParams p) {
		if (p.fromSurface && !Double.isNaN(surfaceY)) return surfaceY - p.surfaceDepth;
		return p.lineY;
	}

	/**
	 * The depth curve from depthTopY down, for a column whose biome-and-season temperature is {@code surface}: warmer
	 * than comfortable goes to the warm edge of comfortable at joinY; colder goes to the cold edge; comfortable dips to
	 * the middle of chilly at dipY and comes back to the cold edge at joinY; then every column follows the shared points.
	 */
	public static double depth(double y, double surface, TempParams p) {
		if (y >= p.depthTopY) return surface;
		boolean warm = surface >= p.edges[3];
		boolean coolish = surface < p.edges[2];
		double join = warm ? p.warmJoin : p.coolJoin;
		if (y >= p.joinY) {
			if (warm || coolish) return lerp(y, p.depthTopY, surface, p.joinY, join);
			if (y >= p.dipY) return lerp(y, p.depthTopY, surface, p.dipY, p.dipValue);
			return lerp(y, p.dipY, p.dipValue, p.joinY, p.coolJoin);
		}
		double y0 = p.joinY, v0 = join;
		double[] pts = p.depthShared;
		for (int i = 0; i + 1 < pts.length; i += 2) {
			double y1 = pts[i], v1 = pts[i + 1];
			if (y >= y1) return y1 >= y0 ? v1 : lerp(y, y0, v0, y1, v1);
			y0 = y1;
			v0 = v1;
		}
		return v0;
	}

	// ── all together ────────────────────────────────────────────────────

	/** What the Minecraft side gathers for one position. */
	public static final class Inputs {
		public Climate climate = Climate.SEASONLESS;
		public int sub, tropical;
		public double y;
		/** The chunk's saved surface height; NaN when unknown. */
		public double surfaceY = Double.NaN;
		public boolean sky;
		public double rain, thunder;
		public Precip precip = Precip.NONE;
		public long dayTime = 6000;
		/** Value of the cave biome at the position (already looked up), or NaN when it is not a listed cave biome. */
		public double cave = Double.NaN;
	}

	/** Each factor's share, for the /elementstemp readout and the harness. */
	public static final class Breakdown {
		public double base, height, weather, time, total;
		public boolean underground;
		public double line;
		/** "surface", "cave" or "depth". */
		public String source = "surface";

		@Override
		public String toString() {
			return String.format(java.util.Locale.ROOT, "%s total=%.2f base=%.2f height=%.2f weather=%.2f time=%.2f line=%.1f",
					source, total, base, height, weather, time, line);
		}
	}

	/** The overworld temperature (2.2 factors 2 and 3). */
	public static Breakdown overworld(Inputs in, TempParams p) {
		Breakdown b = new Breakdown();
		b.base = base(in.climate, in.sub, in.tropical, p);
		b.line = undergroundLine(in.surfaceY, p);
		if (in.y < b.line) {
			b.underground = true;
			if (!Double.isNaN(in.cave)) {
				b.source = "cave";
				b.total = TempScale.clamp(in.cave);
				return b;
			}
			if (in.y >= p.depthTopY) {
				// inside high ground above the depth curves: the biome and its height, no weather or time
				b.height = heightOffset(in.climate.row(), in.y, p);
				b.total = TempScale.clamp(b.base + b.height);
				return b;
			}
			b.source = "depth";
			b.total = TempScale.clamp(depth(in.y, b.base, p));
			return b;
		}
		b.height = heightOffset(in.climate.row(), in.y, p);
		double t = b.base + b.height;
		if (in.sky) {
			double w = weather(t, in.climate, in.rain, in.thunder, in.precip, p);
			b.weather = w - t;
			t = w;
			if (in.y >= p.timeMinY) {
				b.time = timeOffset(in.dayTime, p);
				t += b.time;
			}
		}
		b.total = TempScale.clamp(t);
		return b;
	}

	static double lerp(double x, double x0, double v0, double x1, double v1) {
		if (x1 == x0) return v1;
		return v0 + (v1 - v0) * (x - x0) / (x1 - x0);
	}

	// ── body drift (EX-11) ──────────────────────────────────────────────

	/** Speed share for the body drift: 1 = 1 level per 15 s; {@code pieces} worn, {@code warm} of them warming clothing. */
	public static double driftFactor(boolean inSnow, boolean sky, int pieces, int warm, TempParams p) {
		return driftFactor(inSnow, false, false, false, sky, pieces, warm, p);
	}

	/**
	 * The drift speed share (EX-11, CS-52, row temperature #67): 1.5x standing in snow or a fluid (powder snow faster,
	 * fire and lava much faster: row temperature #59), 1.25x with sky access, 1.25x with no armor; each worn piece
	 * slows it by armorPiece, a warming clothing piece by warmPiece instead.
	 */
	public static double driftFactor(boolean inSnowOrFluid, boolean powder, boolean fire, boolean lava, boolean sky,
			int pieces, int warm, TempParams p) {
		double f = 1;
		if (powder) f *= p.powderFactor;
		else if (inSnowOrFluid) f *= p.snowFactor;
		if (lava) f *= p.lavaFactor;
		else if (fire) f *= p.fireFactor;
		if (sky) f *= p.skyFactor;
		if (pieces == 0) f *= p.bareFactor;
		else f *= Math.max(p.minFactor, 1 - (pieces - warm) * p.armorPiece - warm * p.warmPiece);
		return f;
	}

	/** Body temperature after {@code seconds} drifting toward {@code world} at {@code factor}; never overshoots. */
	public static double drift(double body, double world, double seconds, double factor, TempParams p) {
		double step = p.bodyPerSecond * factor * seconds;
		if (Math.abs(world - body) <= step) return world;
		return body + Math.signum(world - body) * step;
	}
}
