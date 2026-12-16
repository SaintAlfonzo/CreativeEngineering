// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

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

	/** The pack's climate for a biome: Creative Atmosphere's season types, plus extreme cold and seasonless. */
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

		/**
		 * Snow that comes from the season (blizzard rule, plan_cold_sweat.md 11.19): temperate, cold, and the permanent spring
		 * and autumn islands that snow in the world's winter.
		 */
		public boolean seasonalSnow() {
			return this == TEMPERATE || this == COLD || this == PERMANENT_SPRING || this == PERMANENT_AUTUMN;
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

	// ── season gradient, day fluctuation, snow line region (CS-48, CS-49, CS-138, CS-174) ──

	/** Temperate and cold: the 12 sub-season values the region applies to; null for other climates. */
	static double[] seasonal(Climate c, TempParams p) {
		return c == Climate.TEMPERATE ? p.temperate : c == Climate.COLD ? p.cold : null;
	}

	/** The values the gradient runs over: temperate and cold per sub-season, tropical and dry per tropical season. */
	static double[] gradientValues(Climate c, TempParams p) {
		return switch (c) {
			case TEMPERATE -> p.temperate;
			case COLD -> p.cold;
			case TROPICAL -> p.tropical;
			case DRY -> p.dry;
			default -> null;
		};
	}

	static boolean tropicalSeasons(Climate c) {
		return c == Climate.TROPICAL || c == Climate.DRY;
	}

	/** Serene Seasons' tropical season position for a sub-season position (SeasonTime: ((sub + 11) / 2 + 5) mod 6). */
	public static double tropicalPos(double subPos) {
		return ((subPos + 11) / 2 + 5) % 6;
	}

	/**
	 * A season value at {@code pos}, the position in the year in seasons (0 = start of the first, values.length = a full
	 * year), blended linearly over {@code width} seasons centered on each change (CS-49). Width 0 is one step.
	 */
	public static double blended(double[] values, double pos, double width) {
		int n = values.length;
		if (n == 0) return 50;
		double fl = Math.floor(pos);
		int i = Math.floorMod((int) fl, n);
		double frac = pos - fl;
		double h = Math.max(0, Math.min(1, width)) / 2;
		if (h > 0 && frac > 1 - h) return mid(values[i], values[(i + 1) % n], (frac - (1 - h)) / (2 * h));
		if (h > 0 && frac < h) return mid(values[Math.floorMod(i - 1, n)], values[i], (frac + h) / (2 * h));
		return values[i];
	}

	private static double mid(double a, double b, double t) {
		return a + (b - a) * t;
	}

	/** Once a day (CS-138): the sub-season position of the middle of the day {@code subPos} falls in. */
	public static double dayPos(double subPos, double subDays) {
		if (subDays <= 0) return subPos;
		return (Math.floor(subPos * subDays + 1e-9) + 0.5) / subDays;
	}

	/** The share of night at {@code dayTime}: the time offset over its midnight value (0 when night is 0). */
	public static double nightShare(long dayTime, TempParams p) {
		return p.night == 0 ? 0 : timeOffset(dayTime, p) / p.night;
	}

	/**
	 * First height snow line of a temperate or cold climate (CS-48, CS-138): the lowest y where its coldest season plus
	 * the height offset is cold or colder, at most regionTopY; heightStartY when its coldest season already is. NaN for
	 * other climates.
	 */
	public static double snowLine(Climate c, TempParams p) {
		double[] v = seasonal(c, p);
		if (v == null) return Double.NaN;
		fillRegion(p);
		return p.regionLines[c.ordinal()];
	}

	/** The region's height offset: the average of the height offset from regionY to the snow line (CS-48). */
	public static double regionOffset(Climate c, TempParams p) {
		if (seasonal(c, p) == null) return 0;
		fillRegion(p);
		return p.regionOffsets[c.ordinal()];
	}

	private static void fillRegion(TempParams p) {
		if (p.regionOffsets != null) return;
		int n = Climate.values().length;
		double[] lines = new double[n], offs = new double[n];
		for (Climate c : Climate.values()) {
			double[] v = seasonal(c, p);
			if (v == null) {
				lines[c.ordinal()] = Double.NaN;
				continue;
			}
			double coldest = min(v), top = p.edges[1];
			double line;
			if (coldest + heightOffset(c.row(), p.heightStartY, p) <= top) line = p.heightStartY;
			else {
				// the offset falls with height: bisect between heightStartY and a far ceiling
				double lo = p.heightStartY, hi = 4096;
				if (coldest + heightOffset(c.row(), hi, p) > top) line = hi;
				else {
					for (int k = 0; k < 40; k++) {
						double m = (lo + hi) / 2;
						if (coldest + heightOffset(c.row(), m, p) <= top) hi = m;
						else lo = m;
					}
					line = Math.round(hi * 1e6) / 1e6;
				}
			}
			line = Math.min(line, p.regionTopY);
			lines[c.ordinal()] = line;
			double from = p.regionY;
			if (line <= from) {
				offs[c.ordinal()] = heightOffset(c.row(), from, p);
				continue;
			}
			int steps = 256;
			double sum = 0;
			for (int k = 0; k < steps; k++) sum += heightOffset(c.row(), from + (line - from) * (k + 0.5) / steps, p);
			offs[c.ordinal()] = sum / steps;
		}
		p.regionLines = lines;
		p.regionOffsets = offs;
	}

	/** True when {@code y} is inside the climate's snow line region (CS-48). */
	public static boolean inRegion(Climate c, double y, TempParams p) {
		if (!p.snowRegion || seasonal(c, p) == null) return false;
		return y >= p.regionY && y < snowLine(c, p);
	}

	/** True when the snow season lowering applies at {@code y} (CS-138, CS-174: from regionY up, not only in the region). */
	public static boolean lowered(Climate c, double y, TempParams p) {
		return p.snowRegion && seasonal(c, p) != null && y >= p.regionY;
	}

	/** The coldest value a snow season reads from regionY up: at most regionSnowValue less the region's offset. */
	static double snowCap(Climate c, TempParams p) {
		return p.regionSnowValue - regionOffset(c, p);
	}

	/**
	 * The season values the snow season lowering reads (CS-48, CS-138): in the climate's snow season (its sub-seasons at
	 * the coldest value) lowered so value plus the region offset is at most regionSnowValue.
	 */
	static double[] regionValues(Climate c, TempParams p) {
		double[] v = seasonal(c, p);
		double coldest = min(v), cap = snowCap(c, p);
		double[] out = v.clone();
		for (int i = 0; i < out.length; i++) if (v[i] == coldest) out[i] = Math.min(v[i], cap);
		return out;
	}

	/** True when sub-season {@code i} is in the climate's snow season (its coldest value). */
	static boolean snowSeason(Climate c, int i, TempParams p) {
		double[] v = seasonal(c, p);
		return v != null && v.length > 0 && v[Math.floorMod(i, v.length)] == min(v);
	}

	/**
	 * Most a day fluctuation may move {@code value} (CS-138): fluctuationShare of the distance to the nearest neighboring
	 * season value ({@code prev}, {@code next}, ignored when equal) or the nearest other level middle.
	 */
	public static double fluctuationLimit(double value, double prev, double next, TempParams p) {
		double d = Double.MAX_VALUE;
		if (Math.abs(prev - value) > 1e-9) d = Math.abs(prev - value);
		if (Math.abs(next - value) > 1e-9) d = Math.min(d, Math.abs(next - value));
		for (TempScale.Level l : TempScale.Level.values()) {
			double m = TempScale.center(l, p);
			if (Math.abs(m - value) > 1e-9) d = Math.min(d, Math.abs(m - value));
		}
		return d == Double.MAX_VALUE ? 0 : p.fluctuationShare * d;
	}

	/** The pick for a half day (day from dayTime 0, night from 12000), -1 to 1; the same on server and client. */
	public static double fluctuationPick(long dayTime) {
		long half = Math.floorDiv(dayTime, 12000L);
		long z = half * 0x9E3779B97F4A7C15L + 0x632BE59BD9B4E019L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		z ^= z >>> 31;
		return ((z >>> 11) * 0x1.0p-53) * 2 - 1;
	}

	/**
	 * The biome-and-season value (gradient and day fluctuation included) at {@code in}: base of 2.2 for every climate,
	 * the gradient for temperate, cold, tropical and dry when the season position is known, temperate and cold lowered
	 * in their snow season when {@code lowered}.
	 */
	public static double seasonBase(Inputs in, boolean lowered, TempParams p) {
		double[] g = gradientValues(in.climate, p);
		boolean low = lowered && seasonal(in.climate, p) != null;
		double[] vals = g == null ? null : low ? regionValues(in.climate, p) : g;
		double b;
		int idx;
		if (vals == null) {
			b = base(in.climate, in.sub, in.tropical, p);
			idx = -1;
		} else if (Double.isNaN(in.subPos)) {
			idx = tropicalSeasons(in.climate) ? in.tropical : in.sub;
			b = pick(vals, idx);
		} else {
			boolean trop = tropicalSeasons(in.climate);
			double day = dayPos(in.subPos, in.subDays);
			double unitDays = in.subDays * (trop ? 2 : 1);
			double width = unitDays > 0 ? 2 * p.gradientDays / unitDays : 0;
			double pos = trop ? tropicalPos(day) : day;
			b = blended(vals, pos, width);
			idx = (int) Math.floor(pos);
			if (in.sky && in.y >= p.timeMinY && in.subDays > 0 && p.nightLeadDays > 0) {
				double ahead = day + p.nightLeadDays / in.subDays;
				double next = blended(vals, trop ? tropicalPos(ahead) : ahead, width);
				b += (next - b) * Math.max(0, Math.min(1, nightShare(in.dayTime, p)));
			}
		}
		if (in.steady || !p.dayFluctuation || p.fluctuationShare <= 0) return b;
		double prev = b, next = b;
		if (vals != null) {
			prev = pick(vals, idx - 1);
			next = pick(vals, idx + 1);
		}
		double f = fluctuationPick(in.dayTime) * fluctuationLimit(b, prev, next, p);
		if (low && snowSeason(in.climate, in.sub, p)) f = Math.min(f, Math.max(0, snowCap(in.climate, p) - b));
		return b + f;
	}

	/** Height offset at {@code y}: the region's average inside the region (CS-48), the height table elsewhere. */
	public static double heightAt(Climate c, double y, TempParams p) {
		return inRegion(c, y, p) ? regionOffset(c, p) : heightOffset(c.row(), y, p);
	}

	// ── precipitation (CS-197, row temperature #117) ─────────────────────

	/** The climate's fixed height snowline: from here up precipitation is always snow. */
	public static double heightSnowLine(Climate c, TempParams p) {
		return switch (c.row()) {
			case TEMPERATE -> p.snowLineTemperate;
			case COLD -> p.snowLineCold;
			case FROZEN -> p.snowLineFrozen;
			case WARM -> p.snowLineWarm;
		};
	}

	/**
	 * Rain (false) or snow (true) at {@code in} (CS-197): one bool from the biome's season type. A
	 * listed cave biome ({@code in.cave}) snows when its value is cold. Otherwise, below precipDecisionY the column's
	 * answer at precipDecisionY counts (pits); from the climate's height snowline up it always snows (a warm winter never
	 * removes it); below it the season value (gradient, day fluctuation, snow-season lowering) plus the time of day
	 * decides, snow under cold's top edge, the same boundary as the levels (25 reads chilly, so 25 rains). Height
	 * temperature never decides. A permanent spring or autumn island snows in the world's winter (its snowy quarter).
	 * Whether anything falls at all (the biome's declared precipitation, the season rain rule) is decided elsewhere.
	 */
	public static boolean precipSnows(Inputs in, TempParams p) {
		if (!Double.isNaN(in.cave)) return in.cave < p.edges[1];
		double y = Math.max(in.y, p.precipDecisionY);
		if (y >= heightSnowLine(in.climate, p)) return true;
		if ((in.climate == Climate.PERMANENT_SPRING || in.climate == Climate.PERMANENT_AUTUMN) && in.sub >= 9) return true;
		Inputs at = in.copy();
		at.y = y;
		at.sky = true;
		double t = seasonBase(at, lowered(in.climate, y, p), p);
		if (y >= p.timeMinY) t += timeOffset(in.dayTime, p);
		return t < p.edges[1];
	}

	/**
	 * A blizzard (snow with thunder) may happen in climate {@code c} in sub-season {@code sub} (0 = Early Spring .. 11
	 * = Late Winter): winter only, and only where the snow is seasonal (plan_cold_sweat.md 11.19). Elsewhere thunder snow is
	 * plain snowfall.
	 */
	public static boolean blizzardClimate(Climate c, int sub) {
		return c.seasonalSnow() && sub >= 9;
	}

	/**
	 * A cave column takes the surface season's rain-or-snow answer (CS-214) when it is open to the sky at
	 * precipDecisionY: its top block {@code top} (motion-blocking heightmap) is at or below that height, or below the
	 * position itself when higher.
	 */
	public static boolean caveOpen(int top, double y, TempParams p) {
		return top <= Math.max(y, Math.ceil(p.precipDecisionY));
	}

	/** True when rain or snow reaches {@code y} at all (pits: nothing below precipFloorY). */
	public static boolean precipReaches(double y, TempParams p) {
		return y >= p.precipFloorY;
	}

	/** True when snowfall may place a snow layer at {@code y} (not below snowLayerFloorY). */
	public static boolean snowLayerReaches(double y, TempParams p) {
		return y >= p.snowLayerFloorY;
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
		/** Position in the year in sub-seasons (0 = start of Early Spring), NaN when unknown (no blend, CS-49). */
		public double subPos = Double.NaN;
		/** Days in one sub-season (for the gradient width, the once-a-day step and the night lead). */
		public double subDays = 0;
		/** Indoors: no fluctuation from half day to half day (design_temperature_rooms.md D3). */
		public boolean steady;

		public Inputs copy() {
			Inputs c = new Inputs();
			c.climate = climate;
			c.sub = sub;
			c.tropical = tropical;
			c.y = y;
			c.surfaceY = surfaceY;
			c.sky = sky;
			c.rain = rain;
			c.thunder = thunder;
			c.precip = precip;
			c.dayTime = dayTime;
			c.cave = cave;
			c.subPos = subPos;
			c.subDays = subDays;
			c.steady = steady;
			return c;
		}
	}

	/** Each factor's share, for the /elementstemp readout and the harness. */
	public static final class Breakdown {
		public double base, height, weather, time, total;
		/** The pull of a roof or a room toward comfortable, and what the room's heaters and coolers add ({@link Rooms}). */
		public double roof, heat;
		/** The total before the scale clamp (NaN where none was computed: Nether, End); animals subtract time and height from it (CSW-54). */
		public double raw = Double.NaN;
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

	/**
	 * What lies outside a room's walls (design_temperature_rooms.md D3): no weather, time of day, daily fluctuation and
	 * depth; underground the value of the surface above.
	 */
	public static Inputs indoors(Inputs in, TempParams p) {
		Inputs c = in.copy();
		c.sky = false;
		c.steady = true;
		c.cave = Double.NaN;
		double line = undergroundLine(in.surfaceY, p);
		if (c.y < line) c.y = Double.isNaN(in.surfaceY) ? line : Math.max(line, in.surfaceY);
		return c;
	}

	/** The overworld temperature (2.2 factors 2 and 3). */
	public static Breakdown overworld(Inputs in, TempParams p) {
		Breakdown b = new Breakdown();
		b.base = seasonBase(in, lowered(in.climate, in.y, p), p);
		b.line = undergroundLine(in.surfaceY, p);
		if (in.y < b.line) {
			b.underground = true;
			if (!Double.isNaN(in.cave)) {
				b.source = "cave";
				b.raw = in.cave;
				b.total = TempScale.clamp(in.cave);
				return b;
			}
			if (in.y >= p.depthTopY) {
				// inside high ground above the depth curves: the biome and its height, no weather or time
				b.height = heightAt(in.climate, in.y, p);
				b.raw = b.base + b.height;
				b.total = TempScale.clamp(b.raw);
				return b;
			}
			b.source = "depth";
			b.raw = depth(in.y, b.base, p);
			b.total = TempScale.clamp(b.raw);
			return b;
		}
		b.height = heightAt(in.climate, in.y, p);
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
		b.raw = t;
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
