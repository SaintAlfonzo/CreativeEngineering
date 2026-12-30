// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.voidair;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The numbers of void air (feature_writeup/void_air.md): the {@code [void_air] rules} lines and the air countdown. Plain
 * Java, so {@code tools/test_void_air.sh} runs it without the game.
 */
public final class VoidRules {

	private VoidRules() {}

	/** The shipped {@code [void_air] rules}. Vanilla: 15 s of air in water; Wither I takes half a heart every 2 s. */
	public static final List<String> DEFAULTS = List.of(
			"minecraft:the_nether; above 128; 30; 1; 2",
			"minecraft:overworld; below bottom; 30; 1; 2",
			"minecraft:the_end; all; 45; 2; 3");

	public enum Where { ALL, ABOVE, BELOW }

	/**
	 * One line: where there is no air and what that costs. {@code y} is NaN for the bottom of the world;
	 * {@code airTicks} from full to empty; {@code damage} in half hearts every {@code everyTicks} once empty.
	 */
	public record Rule(String dimension, Where where, double y, int airTicks, float damage, int everyTicks) {

		/** {@code bottom}: the lowest build height. {@code looping}: falling again after a fall out of the world. */
		public boolean covers(double feetY, int bottom, boolean looping) {
			double edge = Double.isNaN(y) ? bottom : y;
			return switch (where) {
				case ALL -> true;
				case ABOVE -> feetY >= edge;
				case BELOW -> feetY < edge || looping;
			};
		}
	}

	/** {@code dimension; all | above Y | below Y | below bottom; seconds of air; damage; seconds between damage}. */
	public static Rule parse(String line) {
		String[] part = line.split(";");
		if (part.length != 5) throw new IllegalArgumentException("5 parts separated by ; expected");
		String dimension = part[0].strip();
		if (!dimension.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) throw new IllegalArgumentException("no dimension id: " + dimension);
		String[] at = part[1].strip().split("\\s+");
		Where where = switch (at[0]) {
			case "all" -> Where.ALL;
			case "above" -> Where.ABOVE;
			case "below" -> Where.BELOW;
			default -> throw new IllegalArgumentException("all, above Y or below Y expected: " + part[1].strip());
		};
		if (at.length != (where == Where.ALL ? 1 : 2)) throw new IllegalArgumentException("all, above Y or below Y expected: " + part[1].strip());
		double y = where == Where.ALL || at[1].equals("bottom") ? Double.NaN : number(at[1], -Double.MAX_VALUE);
		return new Rule(dimension, where, y, ticks(part[2]), (float) number(part[3].strip(), 0.0), ticks(part[4]));
	}

	private static int ticks(String seconds) {
		return (int) Math.min(Integer.MAX_VALUE, Math.max(1L, Math.round(number(seconds.strip(), 0.0) * 20.0)));
	}

	private static double number(String s, double min) {
		double d = Double.parseDouble(s);
		if (!Double.isFinite(d) || d < min) throw new IllegalArgumentException("not a usable number: " + s);
		return d;
	}

	public static boolean valid(Object line) {
		if (!(line instanceof String s)) return false;
		try {
			parse(s);
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	/** The readable lines; each unreadable one is reported and left out. */
	public static List<Rule> parseAll(List<? extends String> lines, Consumer<String> problem) {
		List<Rule> out = new ArrayList<>();
		for (String line : lines) {
			try {
				out.add(parse(line));
			} catch (IllegalArgumentException e) {
				problem.accept("\"" + line + "\": " + e.getMessage());
			}
		}
		return out;
	}

	/** One player's countdown: air down evenly over the rule's time, then damage every interval. */
	public static final class Countdown {
		private int tick;
		private int empty;

		/** The air after one tick with nothing to breathe. {@code air} at or below 0 stays as it is. */
		public int drain(int air, int maxAir, Rule rule) {
			if (air <= 0) return air;
			long total = rule.airTicks();
			int now = (int) ((tick + 1L) * maxAir / total - (long) tick * maxAir / total);
			tick = (int) ((tick + 1L) % total);
			empty = 0;
			return Math.max(0, air - now);
		}

		/** Whether this tick hurts: one interval after the air ran out, then every interval. */
		public boolean hurts(int air, Rule rule) {
			if (air > 0) {
				empty = 0;
				return false;
			}
			if (++empty < rule.everyTicks()) return false;
			empty = 0;
			return true;
		}

		/** Breathing again (gear, water): the next damage waits a full interval. */
		public void rest() {
			empty = 0;
		}
	}

	/** Bubbles drawn for {@code air}, as vanilla's bar: whole ones, then the popping one. */
	public static int fullBubbles(int air, int maxAir) {
		return Math.max(0, (int) Math.ceil((air - 2) * 10.0 / maxAir));
	}

	public static int bubbles(int air, int maxAir) {
		return Math.max(0, (int) Math.ceil(air * 10.0 / maxAir));
	}
}
