// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

/**
 * Where the body drifts to (plan_cold_sweat.md section 9, CS-107, CS-61, CS-108, CS-59; families design table
 * cold_sweat_clothing_families.md section 3; rows temperature #54, #58, #70, #90, #18, #19): the armor families, the
 * insulation layer, Warmth and Frigidness, acclimation and food. Calculation order, outside in: environment and
 * blocks (the {@code world} value given in), armor, insulation, effects, foods (foods are added later, in
 * {@link BodyTemperature#felt}). Pure Java, no Minecraft classes; tested by tools/test_temperature.sh. The game side
 * is {@link Clothing}, {@link Acclimation} and {@link FoodTemp}.
 */
public final class ClothingRules {

	private ClothingRules() {}

	/**
	 * The armor family of one worn piece (families doc section 3). NONE = empty slot or not armor, PLAIN = armor in
	 * no family (no temperature effect; logged at start, row temperature #50). Values are full-set levels, each piece a
	 * {@link TempParams#slotShares} share, so partial sets act per piece (CS-61).
	 */
	public enum Family {
		NONE, PLAIN, METAL, NETHERITE, EPIC, DRAGON, BONE, DIAMOND, PRISMARINE, WOODEN, CARDBOARD, SLIME,
		COMFORTABLE, WARM_CHILLY, WARM_COLD, COOL, SUN_HAT, SHELL, HATS, ELYTRA;

		/** The item tag path under the family tag prefix ({@code creativeatmosphere:clothing/<path>}). */
		public String path() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}

		/** Worn armor of any kind (counts as a piece for the drift speed). */
		public boolean worn() {
			return this != NONE;
		}

		/**
		 * Warming clothing: slows the drift more (EX-11, CS-52 "warm clothing piece 15%"). Leather is warm clothing for
		 * chilly weather again (CS-194); comfortable equipment is not warming.
		 */
		public boolean warming() {
			return this == WARM_CHILLY || this == WARM_COLD;
		}

		/** No temperature effect at all; the tooltip says so (cardboard, hats, elytra). */
		public boolean noEffect() {
			return this == CARDBOARD || this == HATS || this == ELYTRA;
		}

		/** Families with a tag (everything but NONE and PLAIN), in lookup order: specific families first. */
		public static final Family[] TAGGED = {DRAGON, EPIC, NETHERITE, DIAMOND, METAL, PRISMARINE, BONE, SHELL, WOODEN,
				SLIME, WARM_COLD, WARM_CHILLY, COMFORTABLE, COOL, SUN_HAT, CARDBOARD, ELYTRA, HATS};
	}

	/**
	 * How well a clothing piece fits the weather for an MCA villager dressing itself (VillagerDressing, mob-and-block-tweaks
	 * #11): 2 right (warming in the cold; cool, sun hat or comfortable in the heat), 1 neither, 0 wrong.
	 */
	public static int villagerFit(Family family, boolean cold) {
		boolean warming = family.warming();
		boolean cooling = family == Family.COOL || family == Family.SUN_HAT || family == Family.COMFORTABLE;
		if (cold) return warming ? 2 : cooling ? 0 : 1;
		return cooling ? 2 : warming ? 0 : 1;
	}

	/**
	 * Whether the clothing piece (cosmetic slot, or an MCA villager's clothing slot) counts for temperature instead of
	 * the armor piece in the same slot: when it is filled. An empty one lets the armor piece stand in, for players and
	 * villagers alike (owner ruling R109, revises D156; row mob-and-block-tweaks #20).
	 */
	public static boolean counted(boolean clothingFilled) {
		return clothingFilled;
	}

	/** Slots in {@link TempParams#slotShares} order. */
	public static final int HEAD = 0, CHEST = 1, LEGS = 2, FEET = 3;

	/** Share of a full set the worn pieces of {@code family} make up (0 to 1). */
	public static double share(Family[] slots, TempParams p, Family family) {
		double s = 0;
		for (int i = 0; i < slots.length && i < p.slotShares.length; i++) if (slots[i] == family) s += p.slotShares[i];
		return s;
	}

	public static boolean fullSet(Family[] slots, Family family) {
		if (slots.length < 4) return false;
		for (Family f : slots) if (f != family) return false;
		return true;
	}

	/** Lower {@code t} by {@code amount}, never below {@code floor} (a value already below it stays). */
	static double down(double t, double amount, double floor) {
		if (amount <= 0 || t <= floor) return t;
		return Math.max(floor, t - amount);
	}

	/** Raise {@code t} by {@code amount}, never above {@code cap} (a value already above it stays). */
	static double up(double t, double amount, double cap) {
		if (amount <= 0 || t >= cap) return t;
		return Math.min(cap, t + amount);
	}

	/** Toward {@code c} by {@code amount} from either side, never past it. */
	static double pull(double t, double amount, double c) {
		if (t < c) return up(t, amount, c);
		if (t > c) return down(t, amount, c);
		return t;
	}

	/** Just under an edge: the top of the level below it. */
	static double below(double edge) {
		return edge - 0.01;
	}

	/** Slime's change in levels for incoming {@code x}: 1 from mid-cold, easing in 5 steps from mid-comfortable to 2 at warm's hot edge. */
	public static double slimeLevels(double x, TempParams p) {
		double c = TempScale.comfortableCenter(p), hotEdge = p.edges[4];
		if (x < TempScale.center(TempScale.Level.COLD, p)) return 0;
		if (x < c) return p.slimeLow;
		if (x >= hotEdge) return p.slimeHigh;
		double step = (hotEdge - c) / 5;
		int n = (int) Math.floor((x - c) / step);
		return p.slimeLow + (p.slimeHigh - p.slimeLow) * Math.min(5, n) / 5.0;
	}

	/**
	 * The armor step (CS-107): reads the incoming surroundings {@code x} (environment and blocks; it cannot change them),
	 * each family acting only while {@code x} is in its range and clamped by its cap in this step. Families apply in
	 * table order on the running value. A full dragon set is immune: comfortable's middle.
	 */
	public static double armor(double x, Family[] slots, TempParams p) {
		double c = TempScale.comfortableCenter(p), lv = p.levelPoints;
		double[] e = p.edges;
		if (fullSet(slots, Family.DRAGON)) return c;
		double hotMid = TempScale.center(TempScale.Level.HOT, p);
		double t = x, s;
		// metal: -1 from mid-hot down to almost freezing (the freezing edge), not past it; never below metalColdFloor
		// (10) by itself (CS-166)
		double metalFloor = Math.max(e[0], p.metalColdFloor);
		if ((s = share(slots, p, Family.METAL)) > 0 && x >= metalFloor && x <= hotMid) t = down(t, s * p.metalLevels * lv, metalFloor);
		// diamond: -2 from mid-hot down to the edge of freezing, not past it
		if ((s = share(slots, p, Family.DIAMOND)) > 0 && x >= e[0] && x <= hotMid) t = down(t, s * p.diamondLevels * lv, e[0]);
		// bone and shell: slightly cool everywhere
		if ((s = share(slots, p, Family.BONE)) > 0) t -= s * p.boneLevels * lv;
		if ((s = share(slots, p, Family.SHELL)) > 0) t -= s * p.shellLevels * lv;
		// netherite and epic: toward comfortable's middle from both sides (dragon pieces: dragonImmunity, CS-129)
		if ((s = share(slots, p, Family.NETHERITE)) > 0) t = pull(t, s * p.netheriteLevels * lv, c);
		if ((s = share(slots, p, Family.EPIC)) > 0) t = pull(t, s * p.epicLevels * lv, c);
		// wooden: from chilly's cold edge down and warm's hot edge up, toward the middle
		if ((s = share(slots, p, Family.WOODEN)) > 0 && (x <= e[1] || x >= e[4])) t = pull(t, s * p.woodenLevels * lv, c);
		// slime: warms from mid-cold, more the warmer it is; never into burning
		if ((s = share(slots, p, Family.SLIME)) > 0) t = up(t, s * slimeLevels(x, p) * lv, below(e[5]));
		// comfortable equipment (CS-194): toward comfortable's middle from either side, never past it
		if ((s = share(slots, p, Family.COMFORTABLE)) > 0) t = pull(t, s * p.comfortableLevels * lv, c);
		// warm clothing (temperature #106): up to warm's hot edge (chilly weather) or hot's burning edge (cold weather)
		if ((s = share(slots, p, Family.WARM_CHILLY)) > 0) t = up(t, s * p.chillyClothesLevels * lv, below(e[4]));
		if ((s = share(slots, p, Family.WARM_COLD)) > 0) t = up(t, s * p.coldClothesLevels * lv, below(e[5]));
		// cool clothing: cools anywhere, more the hotter (CS-129), down to chilly's cold edge
		if ((s = share(slots, p, Family.COOL)) > 0) {
			double f = x >= c ? 1 : p.warmClothesBelowShare;
			t = down(t, s * p.warmClothesLevels * f * lv, e[1]);
		}
		// sun hats (CS-43): heat protection only, down to comfortable's middle
		if ((s = share(slots, p, Family.SUN_HAT)) > 0 && x > c) t = down(t, s * p.warmClothesLevels * lv, c);
		return TempScale.clamp(t);
	}

	/** Cold Sweat insulation points (curios only since row temperature #55) as levels: 0.04 levels a point. */
	public static double pointsToLevels(double points, TempParams p) {
		return Math.max(0, points) * p.insulationPerPoint;
	}

	/**
	 * The insulation layer, after the armor (row temperature #55): {@code coldLv} levels toward comfortable's middle
	 * from below, {@code heatLv} from above (each capped at insulationMax), never past the middle. The kinds and their
	 * shares: {@link InsulationKinds#levels}.
	 */
	public static double insulate(double t, double coldLv, double heatLv, TempParams p) {
		double c = TempScale.comfortableCenter(p);
		if (t < c) return up(t, Math.min(Math.max(0, coldLv), p.insulationMax) * p.levelPoints, c);
		if (t > c) return down(t, Math.min(Math.max(0, heatLv), p.insulationMax) * p.levelPoints, c);
		return t;
	}

	/**
	 * Warmth and Frigidness (CS-108, row temperature #58): a flat {@link TempParams#thermalLevels} levels after armor
	 * and insulation, whatever the effect's strength; Warmth never pushes past warm (warm's hot edge), Frigidness
	 * never past chilly (chilly's cold edge).
	 */
	public static double thermal(double t, boolean warmth, boolean frigidness, TempParams p) {
		double a = p.thermalLevels * p.levelPoints;
		if (warmth) t = up(t, a, below(p.edges[4]));
		if (frigidness) t = down(t, a, p.edges[1]);
		return t;
	}

	/**
	 * The whole drift target from the surroundings {@code world}: armor, insulation, effects; then Felsic pieces keep
	 * out the cold below chilly's cold edge, 25% each (CS-135: per piece; a full set never falls past chilly, row
	 * temperature #90; {@code felsic} = the Felsic pieces' share of a full set). Last, dragon pieces scale the distance
	 * from comfortable's middle ({@link #dragonImmunity}); a piece insulated with dragon scales counts as a dragon piece
	 * (CS-132): {@code immune} is the share of such pieces.
	 */
	public static double target(double world, Family[] slots, double felsic, double coldLv, double heatLv,
			double immune, boolean warmth, boolean frigidness, TempParams p) {
		return target(world, slots, felsic, coldLv, heatLv, immune, warmth, frigidness, 0, p);
	}

	/**
	 * Sticky (CS-164, row temperature #74): the slime share of the Sticky effect, full sticky = 2 slime pieces
	 * (leggings and boots), half sticky = 1 (boots), none while in a sticky fluid (the fluid's own heat applies there).
	 */
	public static double stickyShare(int level, boolean inStickyFluid, TempParams p) {
		if (level <= StickyRules.NONE || inStickyFluid) return 0;
		if (p.slotShares.length < 4) return level >= StickyRules.FULL ? 0.5 : 0.25;
		return level >= StickyRules.FULL ? p.slotShares[2] + p.slotShares[3] : p.slotShares[3];
	}

	/**
	 * The slime effect a sticky fluid adds on top of the worn slime pieces, together never more than a full set
	 * (CS-71): the same warming as slime armor of that share.
	 */
	public static double sticky(double t, double x, Family[] slots, double stickyShare, TempParams p) {
		double add = Math.min(stickyShare, 1 - share(slots, p, Family.SLIME));
		if (add <= 0) return t;
		return up(t, add * slimeLevels(x, p) * p.levelPoints, below(p.edges[5]));
	}

	/** As {@link #target}, with the slime share of a sticky fluid touched or swum in ({@link #stickyShare}). */
	public static double target(double world, Family[] slots, double felsic, double coldLv, double heatLv,
			double immune, boolean warmth, boolean frigidness, double stickyShare, TempParams p) {
		double dragon = share(slots, p, Family.DRAGON) + immune;
		if (dragon >= 0.999) return TempScale.comfortableCenter(p);
		double t = armor(world, slots, p);
		t = sticky(t, world, slots, stickyShare, p);
		t = insulate(t, coldLv, heatLv, p);
		t = thermal(t, warmth, frigidness, p);
		t = felsic(t, felsic, p);
		return TempScale.clamp(dragonImmunity(t, dragon, p));
	}

	/**
	 * Dragon pieces (CS-129, CS-131, CS-132): each dragon piece, or piece sewn with dragon scales, is 25% temperature
	 * immunity: the distance of the target from comfortable's middle x 0.75, 0.5, 0.25, 0 for 1 to 4 pieces
	 * ({@code share} = their share of a full set).
	 */
	public static double dragonImmunity(double t, double share, TempParams p) {
		if (share <= 0) return t;
		double c = TempScale.comfortableCenter(p);
		return c + (t - c) * Math.max(0, 1 - share);
	}

	/**
	 * Felsic pieces (CS-135, row temperature #57): below chilly's cold edge the distance under it is cut by the Felsic
	 * share, x0.75, 0.5, 0.25, 0 for 1 to 4 pieces (the cold mirror of the dragon pieces); a full set never falls past
	 * chilly (row temperature #90).
	 */
	public static double felsic(double t, double share, TempParams p) {
		double edge = p.edges[1];
		if (share <= 0 || t >= edge) return t;
		return edge - (edge - t) * Math.max(0, 1 - share);
	}

	/** The body after a drift step: a full Felsic set never lets it below chilly's cold edge (row temperature #90). */
	public static double felsicFloor(double body, double felsicShare, TempParams p) {
		return felsicShare >= 0.999 ? Math.max(body, p.edges[1]) : body;
	}

	/**
	 * Prismarine (families doc: reduces the effect of water and rain by 25% per piece): the change {@code after - before}
	 * a water or rain step made, cut by the prismarine share.
	 */
	public static double prismarine(double before, double after, Family[] slots, TempParams p) {
		double s = Math.min(1, share(slots, p, Family.PRISMARINE) * p.prismarineWater);
		return after - (after - before) * s;
	}

	/**
	 * Metal reflects radiant heat (families doc: x0.35 on the heat from lava and fire for a full set; CS-129 reading:
	 * every heat source block's warming share): the warming {@code after - before} of the block-source step, scaled
	 * by 1 - metal share x (1 - metalRadiant). Cooling sources are untouched.
	 */
	public static double radiant(double before, double after, Family[] slots, TempParams p) {
		if (after <= before) return after;
		double s = share(slots, p, Family.METAL);
		return before + (after - before) * (1 - s * (1 - p.metalRadiant));
	}

	// ── acclimation (CS-59) ─────────────────────────────────────────────

	/** Where acclimation heads in surroundings {@code world}: a share of the distance from the middle, at most {@code max}. */
	public static double acclimationTarget(double world, double max, TempParams p) {
		double m = Math.max(0, max);
		double want = (world - TempScale.comfortableCenter(p)) * p.acclimationShare;
		return Math.max(-m, Math.min(m, want));
	}

	/** One step toward the target: from 0 to the most in acclimationDays in-game days (1200 s each). */
	public static double acclimationStep(double current, double target, double seconds, double max, TempParams p) {
		if (!p.acclimation || p.acclimationDays <= 0) return target;
		double rate = Math.max(0, max) / (p.acclimationDays * 1200.0) * seconds;
		if (Math.abs(target - current) <= rate) return target;
		return current + Math.signum(target - current) * rate;
	}

	/**
	 * The value levels are read from: the level edges move by the acclimation (+ = used to heat: every edge moves up),
	 * the same as reading {@code t - shift} on the unmoved edges.
	 */
	public static double felt(double t, double shift) {
		return t - shift;
	}

	// ── food (2.13) ─────────────────────────────────────────────────────

	/**
	 * Offset food adds to the body: warm food up to foodWarm but never past foodWarmCap, cold food down to foodCold but
	 * never past foodColdCap (temperature #174). A body already past the cap is left alone.
	 */
	public static double foodOffset(double body, boolean warmed, boolean chilled, TempParams p) {
		double t = body;
		if (warmed) {
			if (t < p.foodWarmCap) t = Math.min(p.foodWarmCap, t + p.foodWarm);
		}
		if (chilled) {
			if (t > p.foodColdCap) t = Math.max(p.foodColdCap, t - p.foodCold);
		}
		return TempScale.clamp(t) - body;
	}

	/**
	 * One second of Spicy (CA-15): the body rises in even steps to mid hot, reached as Spicy ends ({@code secondsLeft}
	 * counts this one); a warmer body stays.
	 */
	public static double spicyStep(double body, int secondsLeft, TempParams p) {
		double top = TempScale.center(TempScale.Level.HOT, p);
		return body >= top ? body : body + (top - body) / Math.max(1, secondsLeft);
	}

	/** The body after a drift step while Spicy runs: not cooled on its way up to mid hot (CA-15). */
	public static double spicyHold(double before, double after, TempParams p) {
		return before <= TempScale.center(TempScale.Level.HOT, p) ? Math.max(before, after) : after;
	}

	// ── Frost Immunity and Fire Resistance (CA-7, CA-17) ────────────────

	/**
	 * The body after a drift step from {@code before} to {@code after}: Frost Immunity never lets it fall below mid chilly,
	 * Fire Resistance never lets it rise above mid warm; already past it, it gets no further.
	 */
	public static double immunityHold(double before, double after, boolean frost, boolean fire, TempParams p) {
		if (frost) after = Math.max(after, Math.min(before, TempScale.center(TempScale.Level.CHILLY, p)));
		if (fire) after = Math.min(after, Math.max(before, TempScale.center(TempScale.Level.WARM, p)));
		return after;
	}

	/** One second of them past their limit: back toward it, one level per {@code immunitySeconds}, and no further. */
	public static double immunityStep(double body, boolean frost, boolean fire, TempParams p) {
		double step = p.levelPoints / Math.max(0.05, p.immunitySeconds);
		double low = TempScale.center(TempScale.Level.CHILLY, p), high = TempScale.center(TempScale.Level.WARM, p);
		if (frost && body < low) return Math.min(low, body + step);
		if (fire && body > high) return Math.max(high, body - step);
		return body;
	}

	/** The soul sprout (row temperature #102, CS-137): the body {@code points} toward warm's middle, never past it. */
	public static double soulSprout(double body, double points, TempParams p) {
		return pull(body, Math.max(0, points), TempScale.center(TempScale.Level.WARM, p));
	}

	/**
	 * One second of a timed soul sprout pull (CS-195): {@code remaining} points left over {@code secondsLeft} seconds
	 * (1 or less: all of it now), never negative.
	 */
	public static double soulSproutStep(double remaining, int secondsLeft) {
		double r = Math.max(0, remaining);
		return secondsLeft <= 1 ? r : r / secondsLeft;
	}

	/**
	 * The body in a drift step while a soul sprout pulls (CS-195): {@code drifted} is the body without the sprout's points
	 * after the step, {@code moved} the points the sprout has given so far (signed), put back on top. Those points never
	 * carry the body past warm's middle; the drift itself may.
	 */
	public static double soulSproutOver(double drifted, double moved, TempParams p) {
		double mid = TempScale.center(TempScale.Level.WARM, p), body = TempScale.clamp(drifted + moved);
		if (moved < 0) return Math.max(body, Math.min(drifted, mid));
		if (moved > 0) return Math.min(body, Math.max(drifted, mid));
		return drifted;
	}

	/** Cold Sweat body units (its -100 to 100 core) to points. */
	public static double fromColdSweatBody(double units, TempParams p) {
		return units * p.coldSweatBodyPoints;
	}
}
