// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.SaintAlfonzo.creativeatmosphere.temperature.ClothingRules.Family;
import com.SaintAlfonzo.creativeatmosphere.temperature.InsulationKinds.Kind;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Unit;

/**
 * Temperature tooltip lines (plan_cold_sweat.md section 9, CS-117; families doc cold_sweat_clothing_families.md section
 * 5; row temperature #57) for armor, insulation and food. Two styles by the server option
 * {@code [temperature.clothing] tooltipStyle}: exact ({@code [-12°F while warmer than 10.4°F]},
 * {@code [6 toward 68°F]}) or simple words ({@code [lowers body temp]}). Degrees are the piece's own slot share of the
 * family's full-set levels, one level being {@link TempParams#levelPoints} points (CS-117), shown as a difference in the
 * player's display unit. Pure Java: the game side is {@link TempTooltip}; tested by tools/test_temperature.sh.
 */
public final class TempTooltips {

	private TempTooltips() {}

	public enum Style {
		EXACT, SIMPLE;

		public static Style of(String s) {
			return "simple".equalsIgnoreCase(s == null ? "" : s.trim()) ? SIMPLE : EXACT;
		}

		public String id() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * One line: a lang key under {@code tooltip.creativeatmosphere.temp.}, its arguments, and the level whose color each
	 * argument takes ({@link TempColors}); null or missing = plain.
	 */
	public record Line(String key, List<String> args, List<Level> tones) {
		static Line of(String key, String... args) {
			return new Line(PREFIX + key, List.of(args), List.of());
		}

		Line tones(Level... tones) {
			return new Line(key, args, java.util.Collections.unmodifiableList(java.util.Arrays.asList(tones)));
		}

		@org.jetbrains.annotations.Nullable
		public Level tone(int arg) {
			return arg < tones.size() ? tones.get(arg) : null;
		}
	}

	public static final String PREFIX = "tooltip.creativeatmosphere.temp.";

	/** A piece's share of a full set: the slot's share, 25% for anything not in an armor slot. */
	static double share(int slot, TempParams p) {
		return slot >= 0 && slot < p.slotShares.length ? p.slotShares[slot] : 0.25;
	}

	/** A signed difference of {@code levels} temperature levels as shown: "+12°F", "-6". */
	static String delta(double levels, Unit unit, TempParams p) {
		// rounded on the magnitude, so -3.75 shows as -3.8 like +3.75 shows +3.8
		String s = TempScale.formatDelta(Math.abs(levels) * p.levelPoints, unit, p);
		return levels < 0 && s.startsWith("+") ? "-" + s.substring(1) : s;
	}

	/** An unsigned amount of {@code levels} levels as shown ("toward" lines). */
	static String amount(double levels, Unit unit, TempParams p) {
		String s = delta(Math.abs(levels), unit, p);
		return s.startsWith("+") ? s.substring(1) : s;
	}

	static String at(double t, Unit unit, TempParams p) {
		return TempScale.format(t, unit, p);
	}

	/** Lowers the body (exact: by {@code levels}, only while warmer than {@code floor}; NaN floor: always). */
	static Line lowers(double levels, double floor, Style style, Unit unit, TempParams p) {
		if (style == Style.SIMPLE) return Line.of("lowers");
		if (Double.isNaN(floor)) return Line.of("flat", delta(-levels, unit, p)).tones(Level.CHILLY);
		return Line.of("while_warmer", delta(-levels, unit, p), at(floor, unit, p)).tones(Level.CHILLY, TempScale.levelOf(floor, p));
	}

	/** Raises the body (exact: by {@code levels}, only while colder than {@code cap}). */
	static Line raises(double levels, double cap, Style style, Unit unit, TempParams p) {
		if (style == Style.SIMPLE) return Line.of("raises");
		if (Double.isNaN(cap)) return Line.of("flat", delta(levels, unit, p)).tones(Level.WARM);
		return Line.of("while_colder", delta(levels, unit, p), at(cap, unit, p)).tones(Level.WARM, TempScale.levelOf(cap, p));
	}

	/** Pulls the body toward comfortable's middle by {@code levels}. */
	static Line toward(double levels, Style style, Unit unit, TempParams p) {
		if (style == Style.SIMPLE) return Line.of("comfortable");
		return Line.of("toward", amount(levels, unit, p), at(TempScale.comfortableCenter(p), unit, p)).tones(null, Level.COMFORTABLE);
	}

	/**
	 * The lines of one armor piece in {@code family} worn in {@code slot} (0 head to 3 feet); {@code felsic}: the piece
	 * is in the Felsic tag (each piece keeps out its share of the cold below chilly, CS-135). PLAIN and NONE give nothing.
	 */
	public static List<Line> armor(Family family, int slot, boolean felsic, Style style, Unit unit, TempParams p) {
		List<Line> out = new ArrayList<>();
		double s = share(slot, p);
		double[] e = p.edges;
		switch (family) {
			case METAL -> out.add(lowers(s * p.metalLevels, e[0], style, unit, p));
			case DIAMOND -> out.add(lowers(s * p.diamondLevels, e[0], style, unit, p));
			case BONE -> out.add(lowers(s * p.boneLevels, Double.NaN, style, unit, p));
			case SHELL -> out.add(lowers(s * p.shellLevels, Double.NaN, style, unit, p));
			case COOL -> out.add(lowers(s * p.warmClothesLevels, e[1], style, unit, p));
			case SUN_HAT -> out.add(lowers(s * p.warmClothesLevels, TempScale.comfortableCenter(p), style, unit, p));
			case COMFORTABLE -> out.add(toward(s * p.comfortableLevels, style, unit, p));
			case WARM_CHILLY -> out.add(raises(s * p.chillyClothesLevels, e[4], style, unit, p));
			case WARM_COLD -> out.add(raises(s * p.coldClothesLevels, e[5], style, unit, p));
			case SLIME -> out.add(style == Style.SIMPLE ? Line.of("raises")
					: Line.of("range", delta(s * p.slimeLow, unit, p), delta(s * p.slimeHigh, unit, p), at(e[5], unit, p))
							.tones(Level.WARM, Level.HOT, TempScale.levelOf(e[5], p)));
			case NETHERITE -> out.add(toward(s * p.netheriteLevels, style, unit, p));
			case EPIC -> out.add(toward(s * p.epicLevels, style, unit, p));
			case WOODEN -> out.add(style == Style.SIMPLE ? Line.of("comfortable")
					: Line.of("toward_outside", amount(s * p.woodenLevels, unit, p),
							at(TempScale.comfortableCenter(p), unit, p), at(e[1], unit, p), at(e[4], unit, p))
							.tones(null, Level.COMFORTABLE, TempScale.levelOf(e[1], p), TempScale.levelOf(e[4], p)));
			case PRISMARINE -> out.add(style == Style.SIMPLE ? Line.of("water_simple")
					: Line.of("water", TempScale.trim(Math.min(1, s * p.prismarineWater) * 100)));
			case DRAGON -> out.add(Line.of("immune"));
			case CARDBOARD, HATS, ELYTRA -> out.add(Line.of("none"));
			default -> {}
		}
		// Felsic per piece (CS-135): its share of the cold below chilly kept out, worded like the other families
		if (felsic) out.add(style == Style.SIMPLE ? Line.of("felsic_simple")
				: Line.of("felsic", TempScale.trim(Math.min(1, s) * 100), at(e[1], unit, p)).tones(null, TempScale.levelOf(e[1], p)));
		return out;
	}

	/**
	 * The line of one piece insulated with {@code kind} in {@code slot}: its share of the kind's set bonus toward
	 * comfortable's middle, from below (cold insulation), above (heat) or both; dragon scales: immune.
	 */
	public static Line insulation(Kind kind, int slot, Style style, Unit unit, TempParams p) {
		double lv = share(slot, p) * Math.min(kind.levels(), p.insulationMax);
		double c = TempScale.comfortableCenter(p);
		return switch (kind.side()) {
			case IMMUNE -> Line.of("immune");
			case COLD -> raises(lv, c, style, unit, p);
			case HEAT -> lowers(lv, c, style, unit, p);
			case BOTH -> toward(lv, style, unit, p);
		};
	}

	/** Food lines: Warmed ("+15, up to 65, 3:00"), Chilled ("-15, down to 35, 3:00") and Spicy (temperature #174, CA-15). */
	public static List<Line> food(boolean warm, boolean cold, boolean spicy, Style style, Unit unit, TempParams p) {
		List<Line> out = new ArrayList<>();
		double lv = p.levelPoints;
		String time = clock(p.foodTicks);
		if (warm) out.add(style == Style.SIMPLE ? Line.of("food_warm_simple", time)
				: Line.of("food_warm", delta(p.foodWarm / lv, unit, p), at(p.foodWarmCap, unit, p), time)
						.tones(Level.WARM, TempScale.levelOf(p.foodWarmCap, p)));
		if (cold) out.add(style == Style.SIMPLE ? Line.of("food_cold_simple", time)
				: Line.of("food_cold", delta(-p.foodCold / lv, unit, p), at(p.foodColdCap, unit, p), time)
						.tones(Level.CHILLY, TempScale.levelOf(p.foodColdCap, p)));
		// Spicy (row temperature #130, CA-15, CA-16): time and hearts lost
		if (spicy) out.add(style == Style.SIMPLE ? Line.of("spicy_simple")
				: Line.of("spicy", duration(p.spicyTicks), hearts(p)));
		return out;
	}

	/** Cold Sweat's size of a soul sprout, in its body units (its default food entry). */
	private static final double SOUL_SPROUT_UNITS = 20;

	/** The soul sprout's pull toward warm's middle from either side: "+/-10 body temp toward 67.5 (0:15)" (CS-195, temperature #174). */
	public static Line soulSprout(Style style, Unit unit, TempParams p) {
		String time = clock(p.soulSproutSeconds * 20);
		if (style == Style.SIMPLE) return Line.of("soul_sprout_simple", time);
		double mid = TempScale.center(Level.WARM, p), points = ClothingRules.fromColdSweatBody(SOUL_SPROUT_UNITS, p);
		return Line.of("soul_sprout", amount(points / p.levelPoints, unit, p), at(mid, unit, p), time).tones(null, Level.WARM);
	}

	/** Hearts one Spicy costs: "5", "2.5". */
	private static String hearts(TempParams p) {
		double h = p.spicyTicks / Math.max(1, p.spicyDamageTicks) * p.spicyDamage / 2;
		return h == Math.rint(h) ? String.valueOf((long) h) : String.format(java.util.Locale.ROOT, "%.1f", h);
	}

	/** Ticks as effect times show: "3:00". */
	static String clock(int ticks) {
		int sec = Math.round(ticks / 20f);
		return sec / 60 + ":" + (sec % 60 < 10 ? "0" : "") + sec % 60;
	}

	/** Ticks as "30 s" or "3 min". */
	static String duration(int ticks) {
		int sec = Math.round(ticks / 20f);
		return sec >= 60 && sec % 60 == 0 ? sec / 60 + " min" : sec + " s";
	}
}
