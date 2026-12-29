// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

/** What a click on an own pet does about the wander and guard modes. No game types: tools/pets_test runs it. */
public final class GuardRules {

	/** How a pet's mod counts its modes. {@code last} is the command before 0 in the click's cycle. */
	public enum Scheme {
		/** Domestication Innovation, Citadel's own: 0 wander, 1 stay, 2 follow. */
		CITADEL,
		/** Alex's Mobs: 0 wander, 1 follow, 2 stay, and for a few a fourth one. */
		ALEX,
		/** Sits or stands, no more. */
		SIT,
		/** A click never changes a mode. */
		NONE;

		public boolean commands() {
			return this == CITADEL || this == ALEX;
		}
	}

	public enum Click {
		/** Not ours. */
		PASS,
		/** The pet's own click, sent past wander: the pet never slept in a bed. */
		SKIP_WANDER,
		/** Starts to guard; the pet's own click does not run. */
		GUARD,
		/** Stops guarding, and the pet's own click goes on to its next mode. */
		RELEASE,
		/** Stops guarding; the pet's own click does not run. */
		RELEASE_ONLY
	}

	private GuardRules() {}

	/** Free to walk about: the state a guard starts from and lives in. */
	public static boolean free(Scheme scheme, int command, boolean sitting) {
		return scheme.commands() ? command == 0 : !sitting;
	}

	/**
	 * @param last      the command whose next one is 0
	 * @param modeClick this click changes the pet's mode, not something else the pet does
	 */
	public static Click click(Scheme scheme, int command, int last, boolean sitting, boolean slept, boolean guarding,
							  boolean enabled, boolean modeClick) {
		if (scheme.commands() && !slept && command == last && last > 0) return Click.SKIP_WANDER;
		if (!modeClick) return Click.PASS;
		if (guarding) return scheme == Scheme.NONE ? Click.RELEASE_ONLY : Click.RELEASE;
		return enabled && slept && free(scheme, command, sitting) ? Click.GUARD : Click.PASS;
	}

	/** Checked now and then: a guard ends when something else changed the pet's mode, or took its bed. */
	public static boolean ends(Scheme scheme, int command, boolean sitting, boolean slept, boolean sameDimension, boolean enabled) {
		return !enabled || !slept || !sameDimension || !free(scheme, command, sitting);
	}

	/**
	 * Around which point and how far a guard looks for hostile mobs. With its owner near it watches its post, without
	 * only what comes right up to it (owner).
	 */
	public record Watch(boolean fromPost, double radius) {}

	public static Watch watch(boolean ownerNear, int guardRadius, int aloneRange) {
		return ownerNear ? new Watch(true, guardRadius) : new Watch(false, aloneRange);
	}

	/** @param toPet, toPost the owner's distances squared; negative when the owner is not in this dimension */
	public static boolean ownerNear(double toPet, double toPost, int range) {
		return range == 0 || Math.min(toPet, toPost) >= 0 && Math.min(toPet, toPost) <= (double) range * range;
	}

	/** Whether a fight goes on: inside the leash around the post, or without the owner close to the pet. */
	public static boolean holds(boolean ownerNear, double mobToPost, double petToPost, double mobToPet, int leash, int aloneRange) {
		double alone = aloneRange * 2.0;
		return (ownerNear || mobToPet <= alone * alone) && mobToPost <= (double) leash * leash && petToPost <= leash * leash * 1.5;
	}

	/** The command of a new pet: stay when its taming made it sit, else follow. */
	public static int first(Scheme scheme, boolean sitting) {
		return scheme == Scheme.CITADEL == sitting ? 1 : 2;
	}

	/** A pet that never slept in a bed is not sent wandering by a Command Drum. */
	public static boolean drum(int command, boolean slept) {
		return command != 0 || slept;
	}
}
