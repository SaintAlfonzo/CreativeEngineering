// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

/**
 * The numbers behind Shocked (TODO effects #29, #30): plain Java with no game classes, checked by
 * {@code tools/test_shocked.sh}. Levels are 1 to 3 (I to III), 0 is not shocked.
 */
public final class ShockRules {

	/** Acting level from which a thing is blocked. */
	public static final int WALK = 1;
	public static final int LOOK = 2;
	public static final int USE = 3;

	public static final int MAX_LEVEL = 3;

	/** Ticks after a passed-on shock in which the receiver cannot pass one on itself. */
	public static final int PASS_COOLDOWN = 20;

	private ShockRules() {}

	/** Shocked acts one level lower while its target is in the air. */
	public static int acting(int level, boolean airborne) {
		return Math.max(0, Math.min(MAX_LEVEL, level) - (airborne ? 1 : 0));
	}

	/** The level a shocked entity gives on contact: III gives II, II gives I, I gives none. */
	public static int contactLevel(int from) {
		return Math.max(0, Math.min(MAX_LEVEL, from) - 1);
	}

	/** How long the level of {@link #contactLevel} lasts, in ticks. */
	public static int contactTicks(int given) {
		return given * 20;
	}

	/** True when a shock of level {@code given} is passed to a target whose own level is {@code target}. */
	public static boolean passes(int given, int target, long sinceReceived) {
		return given > 0 && given > target && sinceReceived >= PASS_COOLDOWN;
	}

	/** Immersive Engineering's shock source strength (0.5, 1.0, 1.5 for copper, electrum, steel wire) as a level. */
	public static int wireLevel(float strength) {
		return strength <= 0.5F ? 1 : strength <= 1.0F ? 2 : 3;
	}

	/** Random item use may change a block in place, but not fill an empty spot (a placement) or leave one (a break). */
	public static boolean changeAllowed(boolean wasReplaceable, boolean nowAir) {
		return !wasReplaceable && !nowAir;
	}

	/**
	 * Horizontal push direction: away from the source and back along the approach, as a unit vector. An approach of zero
	 * leaves "away" alone, and the reverse; both zero or canceling out gives no push.
	 */
	public static double[] pushDirection(double awayX, double awayZ, double approachX, double approachZ) {
		double[] away = unit(awayX, awayZ);
		double[] approach = unit(approachX, approachZ);
		double[] sum = unit(away[0] - approach[0], away[1] - approach[1]);
		return sum[0] == 0 && sum[1] == 0 ? away : sum;
	}

	// ---------------------------------------------------------------- immunity (R85)

	/** True while an immunity that ends at {@code until} (exclusive) still holds. */
	public static boolean immune(long until, long now) {
		return now < until;
	}

	/** Create: Power Grid wires carry no tier: the damage is the current through the body, 1.33 at 500 V. */
	public static int powerGridLevel(float damage) {
		return damage < 1.33F ? 2 : 3;
	}

	// ---------------------------------------------------------------- live wire hold (R70, R83, R87, R90, R91)

	/** Ticks without wire contact after which the next touch is a new contact (and rolls for a hold again). */
	public static final int CONTACT_GAP = 10;

	/** True when a touch {@code sinceLast} ticks after the previous one is a new contact. */
	public static boolean newContact(long sinceLast) {
		return sinceLast > CONTACT_GAP;
	}

	/** The hold chance of a wire of {@code tier} (1 LV, 2 MV, 3 HV) from the per-tier list; 0 when missing. */
	public static double holdChance(int tier, java.util.List<? extends Number> chances) {
		return tier < 1 || tier > chances.size() ? 0 : chances.get(tier - 1).doubleValue();
	}

	/** Faraday pieces against the hold: boots stop it at LV, boots and leggings up to MV, the full set at any tier. */
	public static boolean holdBlocked(int tier, boolean boots, boolean leggings, boolean fullSet) {
		return fullSet || boots && tier <= 1 || boots && leggings && tier <= 2;
	}

	/**
	 * Throw on release after {@code heldTicks}: from {@code base} at once up to {@code max} at {@code maxTicks} (R91), then
	 * no more.
	 */
	public static double throwStrength(long heldTicks, double base, double max, int maxTicks) {
		double part = maxTicks <= 0 ? 1 : Math.min(1, Math.max(0, heldTicks) / (double) maxTicks);
		return base + (max - base) * part;
	}

	/** True once a hold has lasted {@code maxTicks}: it throws at the maximum and immunity starts (R85, R91). */
	public static boolean holdMaxed(long heldTicks, int maxTicks) {
		return heldTicks >= maxTicks;
	}

	/** True when switching the selected item at acting level {@code acting} breaks a hold: blocked from II (R87). */
	public static boolean switchBreaksHold(int acting) {
		return acting < LOOK;
	}

	/** True when jumping or crouching breaks a hold of a source of {@code tier}: not at HV, which runs to the maximum throw (R94). */
	public static boolean jumpBreaksHold(int tier) {
		return tier < 3;
	}

	/**
	 * Upward speed of a throw from a source of {@code tier} (R96): a jump at LV, a Jump Boost I jump at MV, a Jump Boost II
	 * jump at HV (vanilla jump power 0.42 plus 0.1 per Jump Boost level).
	 */
	public static double throwLift(int tier) {
		return 0.42 + 0.1 * (Math.max(1, Math.min(3, tier)) - 1);
	}

	/** Push of a live wire, row or pylon, as Immersive Engineering's live wires: a tenth of the damage, up to 12 (R95). */
	public static double wirePush(double damage) {
		return Math.min(12, Math.max(0, damage) / 10);
	}

	/** True when a held player's move to height {@code y} from {@code heldY} is a jump. */
	public static boolean jumped(double heldY, double y) {
		return y > heldY + 0.05;
	}

	/** True when a held player's step ({@code dx}, {@code dy}, {@code dz}) leaves the spot, in any direction (R90). */
	public static boolean leavesHold(double dx, double dy, double dz) {
		return dx * dx + dz * dz > 1.0E-4 || Math.abs(dy) > 1.0E-3;
	}

	/**
	 * True when a shock's discharge counts toward the transfer on the wires to its source, which can burn them out: only
	 * when it drained the source to 0 ({@code leftAfter}, what the source still holds), R106.
	 */
	public static boolean burnsWires(int leftAfter) {
		return leftAfter <= 0;
	}

	// ---------------------------------------------------------------- death messages (R107)

	/** Ticks after the last shock, push, hold or throw in which a death can still be blamed on it. */
	public static final int BLAME_TICKS = 100;

	/** No real shock recorded: {@link #blamed}'s {@code markAt} and {@code shockUntil} for an entity never shocked. */
	public static final long NEVER = Long.MIN_VALUE;

	/**
	 * True when a death at {@code now} can be blamed on a shock: held by a live wire, or after a real shock (a row, wire,
	 * line or other source that went through {@code Shocked.shock}, a push, a hold) last recorded at {@code markAt}: at
	 * most 5 s after it, or while still Shocked ({@code shocked}) from a shock that lasts until {@code shockUntil}.
	 * Shocked from a potion or command alone never counts (R121).
	 */
	public static boolean blamed(boolean held, boolean shocked, long now, long markAt, long shockUntil) {
		if (held) return true;
		if (markAt == NEVER) return false;
		long since = now - markAt;
		return since >= 0 && since <= BLAME_TICKS || shocked && shockUntil != NEVER && now <= shockUntil;
	}

	// ---------------------------------------------------------------- electric death pool (R119)

	/** The death messages of every electric cause, one picked at random per death (R119); each has a ".player" form. */
	public static final String[] ELECTRIC_DEATHS = {
			"death.creativecommon.electric.electrocuted",
			"death.creativecommon.electric.dangers",
			"death.creativecommon.electric.circuit",
			"death.creativecommon.electric.conductor",
			"death.creativecommon.electric.resistance",
	};
	/** Only fishing rod and feather on a stick line deaths also draw this one (R119, R123). */
	public static final String FISHING_DEATH = "death.creativecommon.electric.fishing";
	/** Blame keys ({@code ShockDeaths.blame}) that stand for a pick from the pool, not one message. */
	public static final String POOL = "pool:electric";
	public static final String POOL_FISHING = "pool:fishing";

	/** The pool message for a random {@code roll} (any int); a fishing rod or feather line adds {@link #FISHING_DEATH}. */
	public static String electricKey(int roll, boolean fishing) {
		int i = Math.floorMod(roll, ELECTRIC_DEATHS.length + (fishing ? 1 : 0));
		return i < ELECTRIC_DEATHS.length ? ELECTRIC_DEATHS[i] : FISHING_DEATH;
	}

	/**
	 * True when a death by damage {@code msgId} draws from the electric pool: every electric damage (damage tag
	 * creativecommon:electric, {@code electricTag}) except lightning, which keeps vanilla's "was struck by lightning"
	 * (build default SE-35, plan_shocked_electrified_decisions.md).
	 */
	public static boolean pooled(boolean electricTag, String msgId) {
		return electricTag && !"lightningBolt".equals(msgId);
	}

	/**
	 * The death message a shock takes the blame for, by the killing damage's id (vanilla's message ids), as
	 * {@code death.creativecommon.shocked.<suffix>}; null for a death the shock does not explain (an attack, electricity
	 * itself, starving, magic).
	 */
	public static String blameKey(String msgId) {
		String suffix = switch (msgId) {
			case "fall" -> "fall";
			case "outOfWorld" -> "void";
			case "lava" -> "lava";
			case "inFire", "onFire", "hotFloor" -> "fire";
			case "drown" -> "drown";
			case "cactus", "sweetBerryBush", "stalagmite" -> "spikes";
			case "inWall", "cramming" -> "wall";
			case "flyIntoWall" -> "fly_into_wall";
			case "freeze" -> "freeze";
			default -> null;
		};
		return suffix == null ? null : "death.creativecommon.shocked." + suffix;
	}

	private static double[] unit(double x, double z) {
		double length = Math.sqrt(x * x + z * z);
		return length < 1.0E-4 ? new double[] {0, 0} : new double[] {x / length, z / length};
	}
}
